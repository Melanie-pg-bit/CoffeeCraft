package coffeecraft.gui;

import coffeecraft.modelo.Usuario;
import coffeecraft.persistencia.ConexionBD;
import coffeecraft.persistencia.ConsultasBD;
import coffeecraft.persistencia.SincronizadorBD;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.concurrent.Callable;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla de base de datos (solo administrador): conexión, copia de datos hacia/desde la BD
 * y una consola para ejecutar consultas SELECT con los ejemplos del curso.
 */
public class PanelBaseDatos extends JPanel implements Actualizable {
    private final Contexto ctx;
    private ConexionBD conexion = new ConexionBD();

    private final JLabel lblConexion = new JLabel();
    private final JComboBox<ConsultasBD.Consulta> cmbEjemplos = new JComboBox<>(ConsultasBD.EJEMPLOS);
    private final JLabel lblTecnica = new JLabel(" ");
    final JTextArea txtSql = new JTextArea(5, 40);
    private final DefaultTableModel modeloResultado = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JLabel lblEstado = new JLabel(" ");
    private final JButton[] botonesBD;

    public PanelBaseDatos(Contexto ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 14));
        setBackground(Estilo.CREMA);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(Estilo.encabezado("Base de datos", "Guarda y recupera los datos con SQL (JDBC) y consúltalos con SELECT"),
                BorderLayout.NORTH);

        // ---- Bloque 1: conexión y acciones
        JButton btnConfig = Estilo.boton("Configurar conexión", Estilo.MARRON);
        JButton btnProbar = Estilo.boton("Probar conexión", Estilo.AZUL);
        JButton btnCrear = Estilo.boton("Crear tablas", Estilo.AZUL);
        JButton btnGuardar = Estilo.boton("Guardar en la BD", Estilo.VERDE);
        JButton btnCargar = Estilo.boton("Cargar desde la BD", Estilo.VERDE);
        JButton btnEstado = Estilo.boton("Ver tablas", Estilo.MARRON);
        btnCrear.setToolTipText("CREATE TABLE IF NOT EXISTS: no borra datos");
        btnGuardar.setToolTipText("Reemplaza el contenido de la base de datos por los datos de la aplicación");
        btnCargar.setToolTipText("Reemplaza los datos de la aplicación por los de la base de datos");
        botonesBD = new JButton[]{btnProbar, btnCrear, btnGuardar, btnCargar, btnEstado};

        lblConexion.setFont(Estilo.fuente(Font.PLAIN, 12));
        lblConexion.setForeground(Estilo.TEXTO_SUAVE);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(btnConfig);
        acciones.add(btnProbar);
        acciones.add(btnCrear);
        acciones.add(btnGuardar);
        acciones.add(btnCargar);
        acciones.add(btnEstado);
        Estilo.Tarjeta bloqueConexion = new Estilo.Tarjeta(new BorderLayout(0, 10));
        bloqueConexion.add(lblConexion, BorderLayout.NORTH);
        bloqueConexion.add(acciones, BorderLayout.CENTER);

        // ---- Bloque 2: consola SQL
        txtSql.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtSql.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        txtSql.setLineWrap(true);
        JScrollPane scrollSql = new JScrollPane(txtSql);
        scrollSql.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        scrollSql.setPreferredSize(new java.awt.Dimension(100, 120));
        JButton btnEjecutar = Estilo.boton("Ejecutar consulta", Estilo.VERDE);
        lblTecnica.setForeground(Estilo.TEXTO_SUAVE);

        JPanel barraConsulta = new JPanel(new BorderLayout(10, 0));
        barraConsulta.setOpaque(false);
        barraConsulta.add(cmbEjemplos, BorderLayout.CENTER);
        barraConsulta.add(btnEjecutar, BorderLayout.EAST);

        Estilo.Tarjeta bloqueSql = new Estilo.Tarjeta(new BorderLayout(0, 8));
        JPanel cabeceraSql = new JPanel(new BorderLayout(0, 8));
        cabeceraSql.setOpaque(false);
        cabeceraSql.add(Estilo.seccion("Consola SQL (solo SELECT)"), BorderLayout.NORTH);
        cabeceraSql.add(barraConsulta, BorderLayout.CENTER);
        cabeceraSql.add(lblTecnica, BorderLayout.SOUTH);
        bloqueSql.add(cabeceraSql, BorderLayout.NORTH);
        bloqueSql.add(scrollSql, BorderLayout.CENTER);

        // ---- Bloque 3: resultado
        JTable tablaResultado = new JTable(modeloResultado);
        Estilo.tabla(tablaResultado);
        tablaResultado.setAutoCreateRowSorter(true);
        lblEstado.setForeground(Estilo.TEXTO_SUAVE);
        JPanel bloqueResultado = new JPanel(new BorderLayout(0, 6));
        bloqueResultado.setOpaque(false);
        bloqueResultado.add(Estilo.scrollTabla(tablaResultado), BorderLayout.CENTER);
        bloqueResultado.add(lblEstado, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 14, 0);
        c.gridy = 0;
        centro.add(bloqueConexion, c);
        c.gridy = 1;
        centro.add(bloqueSql, c);
        c.gridy = 2;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 0);
        centro.add(bloqueResultado, c);
        add(centro, BorderLayout.CENTER);

        // ---- eventos
        cmbEjemplos.addActionListener(e -> elegirEjemplo());
        btnConfig.addActionListener(e -> configurar());
        btnProbar.addActionListener(e -> probar());
        btnCrear.addActionListener(e -> crearTablas());
        btnGuardar.addActionListener(e -> guardarEnBD());
        btnCargar.addActionListener(e -> cargarDesdeBD());
        btnEstado.addActionListener(e -> verTablas());
        btnEjecutar.addActionListener(e -> ejecutarConsulta());

        elegirEjemplo();
        actualizar();
    }

    @Override
    public void actualizar() {
        lblConexion.setText("Motor: " + conexion.motor() + "   ·   " + conexion.getUrl()
                + "   ·   usuario: " + conexion.getUsuario());
    }

    private java.awt.Window ventana() {
        return SwingUtilities.getWindowAncestor(this);
    }

    private void elegirEjemplo() {
        ConsultasBD.Consulta q = (ConsultasBD.Consulta) cmbEjemplos.getSelectedItem();
        if (q != null) {
            txtSql.setText(q.sql);
            txtSql.setCaretPosition(0);
            lblTecnica.setText("Técnica: " + q.tecnica);
        }
    }

    // ------------------------------------------------------------------ trabajo en segundo plano

    /**
     * Ejecuta una operación de base de datos fuera del hilo de la ventana, para que la pantalla
     * no se congele si el servidor tarda en responder. Al terminar muestra el resultado o el error.
     */
    private <T> void enSegundoPlano(String mensaje, final Callable<T> trabajo, final java.util.function.Consumer<T> alTerminar) {
        lblEstado.setText(mensaje + "...");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        for (JButton b : botonesBD) {
            b.setEnabled(false);
        }
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return trabajo.call();
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                for (JButton b : botonesBD) {
                    b.setEnabled(true);
                }
                try {
                    alTerminar.accept(get());
                } catch (Exception e) {
                    Throwable causa = e.getCause() != null ? e.getCause() : e;
                    lblEstado.setText("Error");
                    Dialogos.error(PanelBaseDatos.this, "No se pudo completar la operación:\n" + causa.getMessage());
                }
            }
        }.execute();
    }

    // ------------------------------------------------------------------ acciones

    private void configurar() {
        ConexionBD nueva = DialogoConexionBD.mostrar(ventana(), conexion);
        if (nueva != null) {
            conexion = nueva;
            ctx.anotar("Conexión a la BD configurada: " + conexion.motor());
            actualizar();
        }
    }

    private void probar() {
        enSegundoPlano("Probando conexión", conexion::probar, version -> {
            lblEstado.setText("Conectado a " + version);
            Dialogos.info(this, "Conexión exitosa:\n" + version);
        });
    }

    private void crearTablas() {
        enSegundoPlano("Creando tablas", () -> {
            new SincronizadorBD(conexion).crearTablas();
            return Boolean.TRUE;
        }, ok -> {
            lblEstado.setText("Tablas listas");
            ctx.anotar("Tablas de la BD creadas");
            Dialogos.info(this, "Las tablas están creadas (las que ya existían no se tocaron).");
        });
    }

    private void guardarEnBD() {
        if (!Dialogos.confirmar(this, "Se reemplazará el contenido de la base de datos por los datos\n"
                + "actuales de la aplicación.\n¿Deseas continuar?")) {
            return;
        }
        final List<Usuario> copia = new java.util.ArrayList<>(ctx.getDatos().getUsuarios());
        enSegundoPlano("Guardando en la base de datos",
                () -> new SincronizadorBD(conexion).guardarTodo(copia, ctx.getCatalogo()),
                mensaje -> {
                    lblEstado.setText(mensaje);
                    ctx.anotar("Datos guardados en la BD");
                    Dialogos.info(this, mensaje);
                });
    }

    private void cargarDesdeBD() {
        if (!Dialogos.confirmar(this, "Se reemplazarán los datos de la aplicación por los de la base de datos.\n"
                + "(Haz antes un respaldo si quieres conservar lo actual.)\n¿Deseas continuar?")) {
            return;
        }
        enSegundoPlano("Cargando desde la base de datos",
                () -> new SincronizadorBD(conexion).cargarTodo(ctx.getCatalogo()),
                leidos -> {
                    if (leidos.isEmpty()) {
                        Dialogos.aviso(this, "La base de datos no tiene clientes; no se cambió nada.");
                        return;
                    }
                    ctx.getDatos().getUsuarios().clear();
                    ctx.getDatos().getUsuarios().addAll(leidos);
                    ctx.getDatos().sincronizarContadores();
                    ctx.guardar();
                    ctx.anotar("Datos cargados desde la BD: " + leidos.size() + " cliente(s)");
                    ctx.actualizarTodo();
                    lblEstado.setText(leidos.size() + " cliente(s) cargados");
                    Dialogos.info(this, leidos.size() + " cliente(s) cargados desde la base de datos.");
                });
    }

    private void verTablas() {
        enSegundoPlano("Consultando tablas", () -> new SincronizadorBD(conexion).resumen(), texto -> {
            lblEstado.setText(" ");
            DialogoTexto.mostrar(ventana(), "Tablas de la base de datos", texto);
        });
    }

    private void ejecutarConsulta() {
        final String sql = txtSql.getText();
        if (!ConsultasBD.esSoloLectura(sql)) {
            Dialogos.aviso(this, "Solo se permiten consultas SELECT, de una sola sentencia.");
            return;
        }
        enSegundoPlano("Ejecutando consulta", () -> ConsultasBD.ejecutar(conexion, sql), r -> {
            modeloResultado.setDataVector(r.filas.toArray(new Object[0][]), r.columnas);
            String extra = r.filas.size() >= ConsultasBD.MAXIMO_FILAS ? " (límite de " + ConsultasBD.MAXIMO_FILAS + ")" : "";
            lblEstado.setText(r.filas.size() + " fila(s)" + extra);
            ctx.anotar("Consulta SQL ejecutada (" + r.filas.size() + " fila(s))");
        });
    }
}