package coffeecraft.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Ventana genérica de solo lectura para mostrar un texto largo (resúmenes, reportes...). */
public class DialogoTexto extends JDialog {

    DialogoTexto(Window padre, String titulo, String texto) {
        super(padre, titulo, ModalityType.APPLICATION_MODAL);

        JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setForeground(Estilo.TEXTO);
        area.setBackground(Estilo.BLANCO);
        area.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        area.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));

        JButton cerrar = Estilo.boton("Cerrar", Estilo.MARRON);
        cerrar.addActionListener(e -> dispose());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pie.setOpaque(false);
        pie.add(cerrar);

        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(Estilo.CREMA);
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        contenido.add(scroll, BorderLayout.CENTER);
        contenido.add(pie, BorderLayout.SOUTH);
        setContentPane(contenido);
        setSize(720, 480);
        setLocationRelativeTo(padre);
    }

    public static void mostrar(Window padre, String titulo, String texto) {
        new DialogoTexto(padre, titulo, texto).setVisible(true);
    }
}