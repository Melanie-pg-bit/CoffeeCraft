package coffeecraft.gui;

import coffeecraft.modelo.TipoBebida;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JComponent;

/**
 * Foto de una bebida. Busca el archivo imagenes/<tipo>.png (o .jpg), por ejemplo
 * imagenes/espresso.png, imagenes/latte.jpg. Si no existe, la tarjeta usa el dibujo IconoTaza.
 */
public class ImagenBebida extends JComponent {
    public static final String CARPETA = "imagenes";
    private final BufferedImage imagen;

    private ImagenBebida(BufferedImage imagen) {
        this.imagen = imagen;
        setPreferredSize(new Dimension(200, 130));
        setOpaque(false);
    }

    /** Devuelve la imagen del tipo de bebida, o null si no hay archivo (o no se puede leer). */
    public static ImagenBebida de(TipoBebida tipo) {
        String base = tipo.name().toLowerCase(); // espresso, latte, cappuccino, americano, frappe
        for (String ext : new String[]{".png", ".jpg", ".jpeg"}) {
            File f = new File(CARPETA, base + ext);
            if (f.isFile()) {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) {
                        return new ImagenBebida(img);
                    }
                } catch (IOException e) {
                    System.out.println("No se pudo leer " + f + ": " + e.getMessage());
                }
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 16, 16));
        g2.setColor(new Color(0xF6E7D8));
        g2.fillRect(0, 0, w, h);
        // "cubrir": la foto llena el recuadro y se recorta lo que sobra, sin deformarse
        double escala = Math.max((double) w / imagen.getWidth(), (double) h / imagen.getHeight());
        int iw = (int) Math.round(imagen.getWidth() * escala);
        int ih = (int) Math.round(imagen.getHeight() * escala);
        g2.drawImage(imagen, (w - iw) / 2, (h - ih) / 2, iw, ih, null);
        g2.dispose();
    }
}