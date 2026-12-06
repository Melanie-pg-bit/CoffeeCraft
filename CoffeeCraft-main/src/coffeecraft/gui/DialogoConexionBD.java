package coffeecraft.gui;

import coffeecraft.persistencia.ConexionBD;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

/** Formulario para elegir el motor (PostgreSQL o MySQL), la URL, el usuario y la clave de la base de datos. */
public class DialogoConexionBD extends JDialog {
    private final JRadioButton optPostgres = new JRadioButton("PostgreSQL");
    private final JRadioButton optMysql = new JRadioButton("MySQL");
    private final JTextField txtUrl = Estilo.campo(26);
    private final JTextField txtUsuario = Estilo.campo(26);
    private final JPasswordField txtClave = new JPasswordField(26);
    private ConexionBD resultado;

    DialogoConexionBD(Window padre, ConexionBD actual) {
        super(padre, "Configurar conexión", ModalityType.APPLICATION_MODAL);

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(optPostgres);
        grupo.add(optMysql);
        optPostgres.setOpaque(false);
        optMysql.setOpaque(false);
        JPanel motores = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        motores.setOpaque(false);
        motores.add(optPostgres);
        motores.add(optMysql);

        JPanel formulario = new JPanel(new GridLayout(4, 2, 10, 12));
        formulario.setOpaque(false);
        formulario.add(new JLabel("Motor:"));
        formulario.add(motores);
        formulario.add(new JLabel("URL:"));
        formulario.add(txtUrl);
        formulario.add(new JLabel("Usuario:"));
        formulario.add(txtUsuario);
        formulario.add(new JLabel("Contraseña:"));
        formulario.add(txtClave);

        JLabel ayuda = new JLabel("<html><span style='color:#8C7B6B'>Antes debes crear la base de datos "
                + "\"coffeecraft\" y agregar el driver .jar al proyecto.</span></html>");

        JButton btnProbar = Estilo.boton("Probar", Estilo.AZUL);
        JButton btnGuardar = Estilo.boton("Guardar", Estilo.VERDE);
        JButton btnCancelar = Estilo.boton("Cancelar", Estilo.MARRON);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnProbar);
        botones.add(btnCancelar);
        botones.add(btnGuardar);

        JPanel sur = new JPanel(new BorderLayout(0, 12));
        sur.setOpaque(false);
        sur.add(ayuda, BorderLayout.NORTH);
        sur.add(botones, BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setBackground(Estilo.CREMA);
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));
        contenido.add(formulario, BorderLayout.CENTER);
        contenido.add(sur, BorderLayout.SOUTH);
        setContentPane(contenido);

        txtUrl.setText(actual.getUrl());
        txtUsuario.setText(actual.getUsuario());
        txtClave.setText(actual.getClave());
        optPostgres.setSelected(!"MySQL".equals(actual.motor()));
        optMysql.setSelected("MySQL".equals(actual.motor()));

        // Al cambiar de motor se propone la URL típica de ese motor
        optPostgres.addActionListener(e -> {
            txtUrl.setText("jdbc:postgresql://localhost:5432/coffeecraft");
            txtUsuario.setText("postgres");
        });
        optMysql.addActionListener(e -> {
            txtUrl.setText("jdbc:mysql://localhost:3306/coffeecraft");
            txtUsuario.setText("root");
        });
        btnProbar.addActionListener(e -> probar());
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnGuardar);

        pack();
        setResizable(false);
        setLocationRelativeTo(padre);
    }

    private ConexionBD desdeFormulario() {
        return new ConexionBD(txtUrl.getText().trim(), txtUsuario.getText().trim(),
                new String(txtClave.getPassword()));
    }

    private void probar() {
        try {
            String version = desdeFormulario().probar();
            Dialogos.info(this, "Conexión exitosa:\n" + version);
        } catch (SQLException e) {
            Dialogos.error(this, "No se pudo conectar:\n" + e.getMessage());
        }
    }

    private void guardar() {
        ConexionBD nueva = desdeFormulario();
        if (nueva.getUrl().isEmpty()) {
            Dialogos.aviso(this, "Escribe la URL de la base de datos.");
            return;
        }
        try {
            nueva.guardarConfig(new File(ConexionBD.ARCHIVO));
        } catch (IOException e) {
            Dialogos.error(this, "No se pudo guardar " + ConexionBD.ARCHIVO + ":\n" + e.getMessage());
            return;
        }
        resultado = nueva;
        dispose();
    }

    /** Muestra el formulario y devuelve la conexión guardada, o null si se canceló. */
    public static ConexionBD mostrar(Window padre, ConexionBD actual) {
        DialogoConexionBD d = new DialogoConexionBD(padre, actual);
        d.setVisible(true);
        return d.resultado;
    }
}