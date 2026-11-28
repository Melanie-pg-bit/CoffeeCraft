package coffeecraft.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/** Ventana "Acerca de": descripción del proyecto, integrantes y temas del curso aplicados. */
public class DialogoAcercaDe extends JDialog {

    DialogoAcercaDe(Window padre) {
        super(padre, "Acerca de CoffeeCraft", ModalityType.APPLICATION_MODAL);

        // NORTH: título
        JLabel titulo = new JLabel("CoffeeCraft", SwingConstants.CENTER);
        titulo.setFont(Estilo.fuente(Font.BOLD, 26));
        titulo.setForeground(Estilo.MARRON_OSCURO);

        // CENTER: texto de varias líneas (JTextArea)
        JTextArea descripcion = new JTextArea(
                "Sistema de personalización de café: el cliente diseña su bebida eligiendo grano, "
                + "tamaño, temperatura y agregados, y el sistema calcula al instante el precio final "
                + "y el tiempo estimado de entrega.\n\n"
                + "Temas del curso aplicados:\n"
                + " - Clases, objetos, constructores y toString\n"
                + " - Herencia, polimorfismo e interfaces\n"
                + " - ArrayList, HashMap y arreglos\n"
                + " - Interfaz gráfica (FlowLayout, BorderLayout, GridLayout, JPanel anidados)\n"
                + " - Archivos de texto, binarios y de objetos\n"
                + " - Base de datos con JDBC (siguiente avance)");
        descripcion.setEditable(false);
        descripcion.setLineWrap(true);
        descripcion.setWrapStyleWord(true);
        descripcion.setFont(Estilo.fuente(Font.PLAIN, 13));
        descripcion.setForeground(Estilo.TEXTO);
        descripcion.setBackground(Estilo.BLANCO);
        descripcion.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JScrollPane scroll = new JScrollPane(descripcion);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));

        // Integrantes en una grilla de 1 columna (GridLayout)
        JPanel integrantes = new JPanel(new GridLayout(0, 1, 0, 2));
        integrantes.setOpaque(false);
        integrantes.add(nombre("Morales Yapu, Hillary Fernanda"));
        integrantes.add(nombre("Gomez Huaman, Melany Yaritza"));
        integrantes.add(nombre("Paredes Gonzales, Melanie Grace"));

        JButton cerrar = Estilo.boton("Cerrar", Estilo.MARRON);
        cerrar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        botones.setOpaque(false);
        botones.add(cerrar);

        JPanel sur = new JPanel(new BorderLayout(0, 10));
        sur.setOpaque(false);
        sur.add(integrantes, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(Estilo.CREMA);
        contenido.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        contenido.add(titulo, BorderLayout.NORTH);
        contenido.add(scroll, BorderLayout.CENTER);
        contenido.add(sur, BorderLayout.SOUTH);
        setContentPane(contenido);
        setSize(520, 470);
        setLocationRelativeTo(padre);
    }

    private static JLabel nombre(String texto) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setForeground(Estilo.TEXTO_SUAVE);
        return l;
    }

    public static void mostrar(Window padre) {
        new DialogoAcercaDe(padre).setVisible(true);
    }
}
