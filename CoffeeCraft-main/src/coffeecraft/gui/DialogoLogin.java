package coffeecraft.gui;

import coffeecraft.modelo.Rol;
import coffeecraft.persistencia.Preferencias;
import coffeecraft.servicio.Autenticador;
import coffeecraft.servicio.Sesion;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;

/**
 * Pantalla de inicio de sesión. Combina varios layouts: BorderLayout para la estructura,
 * GridLayout para el formulario y FlowLayout para las filas de opciones y botones.
 */
public class DialogoLogin extends JDialog {
    private static final String[] TURNOS = {"Mañana", "Tarde", "Noche"};

    private final Autenticador autenticador = new Autenticador();
    private final Preferencias preferencias = new Preferencias(new File("coffeecraft.cfg"));

    final JComboBox<String> cmbUsuario = new JComboBox<>(autenticador.usuarios());
    final JPasswordField txtClave = new JPasswordField(14);
    final JRadioButton[] turnos = new JRadioButton[TURNOS.length];
    final JCheckBox chkMostrar = new JCheckBox("Mostrar contraseña");
    final JCheckBox chkRecordar = new JCheckBox("Recordar usuario");
    final JButton btnIngresar = Estilo.boton("Ingresar", Estilo.VERDE);
    private final JLabel lblError = new JLabel(" ", SwingConstants.CENTER);
    private Sesion resultado;

    DialogoLogin() {
        super((java.awt.Frame) null, "CoffeeCraft - Iniciar sesión", true);

        // NORTH: título
        JLabel titulo = new JLabel("CoffeeCraft", SwingConstants.CENTER);
        titulo.setFont(Estilo.fuente(Font.BOLD, 28));
        titulo.setForeground(Estilo.MARRON_OSCURO);
        JLabel lema = new JLabel("Inicia sesión para continuar", SwingConstants.CENTER);
        lema.setForeground(Estilo.TEXTO_SUAVE);
        JPanel cabecera = new JPanel(new GridLayout(2, 1));
        cabecera.setOpaque(false);
        cabecera.add(titulo);
        cabecera.add(lema);

        // Turnos: JRadioButton (solo uno a la vez gracias al ButtonGroup)
        JPanel panelTurnos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelTurnos.setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();
        String turnoGuardado = preferencias.get("turno", TURNOS[0]);
        for (int i = 0; i < TURNOS.length; i++) {
            turnos[i] = new JRadioButton(TURNOS[i], TURNOS[i].equals(turnoGuardado));
            turnos[i].setOpaque(false);
            grupo.add(turnos[i]);
            panelTurnos.add(turnos[i]);
        }
        if (grupo.getSelection() == null) {
            turnos[0].setSelected(true);
        }

        // Formulario: GridLayout de 3 filas x 2 columnas
        JPanel formulario = new JPanel(new GridLayout(3, 2, 10, 12));
        formulario.setOpaque(false);
        formulario.add(new JLabel("Usuario:"));
        formulario.add(cmbUsuario);
        formulario.add(new JLabel("Contraseña:"));
        formulario.add(txtClave);
        formulario.add(new JLabel("Turno:"));
        formulario.add(panelTurnos);

        // Opciones: JCheckBox
        chkMostrar.setOpaque(false);
        chkRecordar.setOpaque(false);
        JPanel opciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        opciones.setOpaque(false);
        opciones.add(chkMostrar);
        opciones.add(chkRecordar);

        lblError.setForeground(Estilo.ROJO);
        lblError.setFont(Estilo.fuente(Font.BOLD, 12));

        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);
        centro.add(formulario, BorderLayout.NORTH);
        centro.add(opciones, BorderLayout.CENTER);
        centro.add(lblError, BorderLayout.SOUTH);

        JButton btnCancelar = Estilo.boton("Salir", Estilo.MARRON);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnCancelar);
        botones.add(btnIngresar);

        JPanel contenido = new JPanel(new BorderLayout(0, 18));
        contenido.setBackground(Estilo.CREMA);
        contenido.setBorder(BorderFactory.createEmptyBorder(24, 30, 20, 30));
        contenido.add(cabecera, BorderLayout.NORTH);
        contenido.add(centro, BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);
        setContentPane(contenido);

        String recordado = preferencias.get("usuario", "");
        if (!recordado.isEmpty()) {
            cmbUsuario.setSelectedItem(recordado);
            chkRecordar.setSelected(true);
        }

        // Eventos
        final char eco = txtClave.getEchoChar();
        chkMostrar.addActionListener(e -> txtClave.setEchoChar(chkMostrar.isSelected() ? (char) 0 : eco));
        btnIngresar.addActionListener(e -> intentarIngreso());
        btnCancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnIngresar); // Enter = Ingresar

        cmbUsuario.setToolTipText("admin: puede todo · barista: solo atiende pedidos");
        txtClave.setToolTipText("Contraseñas de prueba: admin123 / cafe123");

        pack();
        setSize(Math.max(getWidth(), 400), getHeight());
        setResizable(false);
        setLocationRelativeTo(null);
    }

    String turnoElegido() {
        for (int i = 0; i < turnos.length; i++) {
            if (turnos[i].isSelected()) {
                return TURNOS[i];
            }
        }
        return TURNOS[0];
    }

    void intentarIngreso() {
        String usuario = (String) cmbUsuario.getSelectedItem();
        Rol rol = autenticador.validar(usuario, txtClave.getPassword());
        if (rol == null) {
            lblError.setText("Usuario o contraseña incorrectos");
            txtClave.setText("");
            txtClave.requestFocusInWindow();
            return;
        }
        if (chkRecordar.isSelected()) {
            preferencias.set("usuario", usuario);
        } else {
            preferencias.quitar("usuario");
        }
        preferencias.set("turno", turnoElegido());
        preferencias.guardar();
        resultado = new Sesion(usuario, rol, turnoElegido());
        dispose();
    }

    /** Muestra el diálogo y devuelve la sesión iniciada, o null si la persona decidió salir. */
    public static Sesion mostrar() {
        DialogoLogin dialogo = new DialogoLogin();
        dialogo.setVisible(true);
        return dialogo.resultado;
    }
}