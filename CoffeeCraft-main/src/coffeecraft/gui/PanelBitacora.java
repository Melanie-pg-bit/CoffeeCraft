package coffeecraft.gui;

import coffeecraft.persistencia.GeneradorHTML;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Muestra la bitácora (archivo de texto) con filtros y permite generar el reporte de ventas en HTML. */
public class PanelBitacora extends JPanel implements Actualizable {
    private final Contexto ctx;
    final JTextArea area = new JTextArea();
    final JTextField txtBuscar = Estilo.campo(16);
    final JCheckBox chkHoy = new JCheckBox("Solo hoy");
    private final JLabel lblConteo = new JLabel();

    public PanelBitacora(Contexto ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.CREMA);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel arriba = new JPanel(new BorderLayout(0, 14));
        arriba.setOpaque(false);
        arriba.add(Estilo.encabezado("Bitácora", "Registro de lo que se hace en el sistema (archivo bitacora.log)"),
                BorderLayout.NORTH);

        JPanel herramientas = new JPanel(new BorderLayout());
        herramientas.setOpaque(false);
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        izquierda.setOpaque(false);
        chkHoy.setOpaque(false);
        izquierda.add(new JLabel("Buscar:"));
        izquierda.add(txtBuscar);
        izquierda.add(chkHoy);
        herramientas.add(izquierda, BorderLayout.WEST);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derecha.setOpaque(false);
        JButton btnHtml = Estilo.boton("Reporte HTML", Estilo.AZUL);
        JButton btnLimpiar = Estilo.boton("Vaciar bitácora", Estilo.ROJO);
        btnHtml.setToolTipText("Genera una página web con el resumen de ventas");
        btnLimpiar.setToolTipText("Borra todo el contenido del archivo bitacora.log");
        derecha.add(btnHtml);
        derecha.add(btnLimpiar);
        herramientas.add(derecha, BorderLayout.EAST);
        arriba.add(herramientas, BorderLayout.CENTER);
        add(arriba, BorderLayout.NORTH);

        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setForeground(Estilo.TEXTO);
        area.setBackground(Estilo.BLANCO);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        add(scroll, BorderLayout.CENTER);

        lblConteo.setForeground(Estilo.TEXTO_SUAVE);
        add(lblConteo, BorderLayout.SOUTH);

        Estilo.alCambiar(txtBuscar, this::actualizar);
        chkHoy.addActionListener(e -> actualizar());
        btnHtml.addActionListener(e -> reporteHtml());
        btnLimpiar.addActionListener(e -> vaciar());

        actualizar();
    }

    /** Lee el archivo y muestra solo las líneas que cumplen los filtros. */
    @Override
    public void actualizar() {
        List<String> lineas = ctx.getBitacora().leer();
        String texto = txtBuscar.getText().trim().toLowerCase();
        String hoy = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        StringBuilder sb = new StringBuilder();
        int mostradas = 0;
        for (int i = lineas.size() - 1; i >= 0; i--) { // lo más reciente arriba
            String l = lineas.get(i);
            boolean porTexto = texto.isEmpty() || l.toLowerCase().contains(texto);
            boolean porDia = !chkHoy.isSelected() || l.startsWith(hoy);
            if (porTexto && porDia) {
                sb.append(l).append('\n');
                mostradas++;
            }
        }
        area.setText(sb.toString());
        area.setCaretPosition(0);
        lblConteo.setText("Mostrando " + mostradas + " de " + lineas.size() + " registro(s)");
    }

    private void reporteHtml() {
        File archivo = Dialogos.elegirParaGuardar(this, "reporte_ventas.html", "Páginas HTML", "html");
        if (archivo == null) {
            return;
        }
        try {
            GeneradorHTML.guardar(ctx.getDatos().getUsuarios(), ctx.getSesion().getUsuario(), archivo);
            ctx.anotar("Reporte HTML generado: " + archivo.getName());
            actualizar();
            Dialogos.info(this, "Reporte guardado en:\n" + archivo.getAbsolutePath()
                    + "\n\nÁbrelo con tu navegador para verlo.");
        } catch (IOException e) {
            Dialogos.error(this, "No se pudo escribir el archivo:\n" + e.getMessage());
        }
    }

    private void vaciar() {
        if (!Dialogos.confirmar(this, "Se borrarán todos los registros de la bitácora.\n¿Deseas continuar?")) {
            return;
        }
        try {
            ctx.getBitacora().limpiar();
            ctx.anotar("Bitácora vaciada");
            actualizar();
        } catch (IOException e) {
            Dialogos.error(this, "No se pudo vaciar la bitácora:\n" + e.getMessage());
        }
    }
}