package coffeecraft.gui;

import coffeecraft.persistencia.DatosApp;
import coffeecraft.persistencia.RespaldoObjetos;
import coffeecraft.persistencia.ResumenBinario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;

/** Copias de seguridad (archivos de objetos) y resumen de ventas en archivo binario. */
public class PanelRespaldos extends JPanel implements Actualizable {
    private final Contexto ctx;
    private final RespaldoObjetos respaldos = new RespaldoObjetos(new File("respaldos"));
    private final ModeloRespaldos modelo = new ModeloRespaldos();
    final JTable tabla = new JTable(modelo);
    private final JLabel lblInfo = new JLabel();

    public PanelRespaldos(Contexto ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.CREMA);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel arriba = new JPanel(new BorderLayout(0, 14));
        arriba.setOpaque(false);
        arriba.add(Estilo.encabezado("Respaldos", "Copias de seguridad y resumen de ventas en archivos binarios"),
                BorderLayout.NORTH);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        JButton btnCrear = Estilo.boton("Crear respaldo", Estilo.VERDE);
        JButton btnRestaurar = Estilo.boton("Restaurar seleccionado", Estilo.AZUL);
        JButton btnExportar = Estilo.boton("Exportar resumen (.bin)", Estilo.MARRON);
        JButton btnVer = Estilo.boton("Ver resumen (.bin)", Estilo.MARRON);
        btnCrear.setToolTipText("Guarda todos los datos como objetos en la carpeta respaldos");
        btnRestaurar.setToolTipText("Reemplaza los datos actuales por los del respaldo elegido");
        btnExportar.setToolTipText("Guarda un resumen compacto con DataOutputStream");
        btnVer.setToolTipText("Lee un resumen .bin con DataInputStream y lo muestra");
        botones.add(btnCrear);
        botones.add(btnRestaurar);
        botones.add(btnExportar);
        botones.add(btnVer);
        arriba.add(botones, BorderLayout.CENTER);
        add(arriba, BorderLayout.NORTH);

        Estilo.tabla(tabla);
        int[] anchos = {320, 200, 100};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        add(Estilo.scrollTabla(tabla), BorderLayout.CENTER);

        lblInfo.setForeground(Estilo.TEXTO_SUAVE);
        add(lblInfo, BorderLayout.SOUTH);

        btnCrear.addActionListener(e -> crear());
        btnRestaurar.addActionListener(e -> restaurar());
        btnExportar.addActionListener(e -> exportarResumen());
        btnVer.addActionListener(e -> verResumen());

        actualizar();
    }

    @Override
    public void actualizar() {
        modelo.setArchivos(respaldos.listar());
        lblInfo.setText(modelo.getRowCount() + " respaldo(s) en la carpeta \""
                + respaldos.getCarpeta().getName() + "\"");
    }

    private java.awt.Window ventana() {
        return SwingUtilities.getWindowAncestor(this);
    }

    void crear() {
        try {
            File f = respaldos.crear(ctx.getDatos());
            ctx.anotar("Respaldo creado: " + f.getName());
            actualizar();
            Dialogos.info(this, "Respaldo creado:\n" + f.getName());
        } catch (IOException e) {
            Dialogos.error(this, "No se pudo crear el respaldo:\n" + e.getMessage());
        }
    }

    void restaurar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Dialogos.aviso(this, "Selecciona un respaldo de la tabla.");
            return;
        }
        File elegido = modelo.getArchivo(fila);
        if (!Dialogos.confirmar(this, "Se reemplazarán los datos actuales por los de\n" + elegido.getName()
                + "\n(antes se guardará un respaldo de seguridad de los datos actuales).\n¿Continuar?")) {
            return;
        }
        try {
            DatosApp leidos = respaldos.leer(elegido); // si falla, no se toca nada
            respaldos.crear(ctx.getDatos());
            ctx.getDatos().getUsuarios().clear();
            ctx.getDatos().getUsuarios().addAll(leidos.getUsuarios());
            ctx.getDatos().sincronizarContadores();
            ctx.guardar();
            ctx.anotar("Datos restaurados desde " + elegido.getName());
            ctx.actualizarTodo();
            Dialogos.info(this, "Datos restaurados: " + leidos.getUsuarios().size() + " cliente(s).");
        } catch (IOException | ClassNotFoundException e) {
            Dialogos.error(this, "No se pudo leer el respaldo:\n" + e.getMessage());
        }
    }

    private void exportarResumen() {
        File archivo = Dialogos.elegirParaGuardar(this, "resumen_ventas.bin", "Resumen binario", "bin");
        if (archivo == null) {
            return;
        }
        try {
            ResumenBinario.guardar(ctx.getDatos().getUsuarios(), archivo);
            ctx.anotar("Resumen binario exportado: " + archivo.getName());
            Dialogos.info(this, "Resumen guardado (" + archivo.length() + " bytes):\n" + archivo.getAbsolutePath());
        } catch (IOException e) {
            Dialogos.error(this, "No se pudo escribir el archivo:\n" + e.getMessage());
        }
    }

    private void verResumen() {
        File archivo = Dialogos.elegirParaAbrir(this, "Resumen binario", "bin");
        if (archivo == null) {
            return;
        }
        try {
            ResumenBinario.Resumen r = ResumenBinario.leer(archivo);
            DialogoTexto.mostrar(ventana(), "Resumen: " + archivo.getName(),
                    ResumenBinario.comoTexto(r, archivo.length()));
        } catch (IOException e) {
            Dialogos.error(this, "No se pudo leer el archivo:\n" + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ modelo

    private static class ModeloRespaldos extends AbstractTableModel {
        private final String[] columnas = {"Archivo", "Fecha", "Tamaño"};
        private File[] archivos = new File[0];

        void setArchivos(File[] archivos) {
            this.archivos = archivos;
            fireTableDataChanged();
        }

        File getArchivo(int fila) {
            return archivos[fila];
        }

        @Override
        public int getRowCount() {
            return archivos.length;
        }

        @Override
        public int getColumnCount() {
            return columnas.length;
        }

        @Override
        public String getColumnName(int c) {
            return columnas[c];
        }

        @Override
        public Object getValueAt(int fila, int c) {
            File f = archivos[fila];
            switch (c) {
                case 0:
                    return f.getName();
                case 1:
                    return new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date(f.lastModified()));
                default:
                    return String.format("%.1f KB", f.length() / 1024.0);
            }
        }
    }
}