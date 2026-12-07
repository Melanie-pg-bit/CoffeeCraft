package coffeecraft.gui;

import coffeecraft.modelo.TipoBebida;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.TexturePaint;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JComponent;

/**
 * Foto de una bebida. Busca el archivo imagenes/<tipo>.png (o .jpg / .jpeg),
 * por ejemplo imagenes/espresso.jpg, imagenes/latte.png.
 * Si no existe, la tarjeta usa el dibujo IconoTaza.
 *
 * Mejoras: busca la carpeta en varias rutas, guarda cada foto en una caché,
 * la reescala una sola vez (no en cada repintado) y dibuja las esquinas
 * redondeadas con antialiasing.
 */
public class ImagenBebida extends JComponent {
    /** Carpetas donde se busca, en este orden (relativas a donde se ejecuta el programa). */
    private static final String[] CARPETAS = {"imagenes", "../imagenes", "CoffeeCraft/imagenes"};
    private static final String[] EXTENSIONES = {".png", ".jpg", ".jpeg"};

    private static final int ANCHO = 200;
    private static final int ALTO = 130;
    private static final int ESCALA = 2; // se guarda al doble para que se vea nítida

    private static final Map<TipoBebida, BufferedImage> CACHE = new EnumMap<>(TipoBebida.class);
    private static boolean avisado = false;

    private final BufferedImage imagen;

    private ImagenBebida(BufferedImage imagen) {
        this.imagen = imagen;
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setOpaque(false);
    }

    /** Devuelve la imagen del tipo de bebida, o null si no hay archivo (o no se puede leer). */
    public static ImagenBebida de(TipoBebida tipo) {
        BufferedImage img = CACHE.get(tipo);
        if (img == null) {
            img = cargar(tipo);
            if (img != null) {
                CACHE.put(tipo, img);
            }
        }
        if (img == null) {
            avisarUnaVez();
            return null;
        }
        return new ImagenBebida(img);
    }

    private static BufferedImage cargar(TipoBebida tipo) {
        String base = tipo.name().toLowerCase(); // espresso, latte, cappuccino, americano, frappe
        for (String carpeta : CARPETAS) {
            for (String ext : EXTENSIONES) {
                File f = new File(carpeta, base + ext);
                if (!f.isFile()) {
                    continue;
                }
                try {
                    BufferedImage original = ImageIO.read(f);
                    if (original != null) {
                        return preparar(original);
                    }
                } catch (IOException e) {
                    System.out.println("No se pudo leer " + f + ": " + e.getMessage());
                }
            }
        }
        return null;
    }

    /** Reescala una sola vez la foto al tamaño del recuadro (x2) recortando el centro, sin deformar. */
    private static BufferedImage preparar(BufferedImage original) {
        int w = ANCHO * ESCALA;
        int h = ALTO * ESCALA;
        double k = Math.max((double) w / original.getWidth(), (double) h / original.getHeight());
        int iw = (int) Math.round(original.getWidth() * k);
        int ih = (int) Math.round(original.getHeight() * k);
        BufferedImage grande = escalar(original, iw, ih);

        BufferedImage recorte = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = recorte.createGraphics();
        g.drawImage(grande, -(iw - w) / 2, -(ih - h) / 2, null);
        g.dispose();
        return recorte;
    }

    /** Reduce por mitades (más nítido que un solo salto grande) y ajusta al tamaño final. */
    private static BufferedImage escalar(BufferedImage origen, int w, int h) {
        BufferedImage actual = origen;
        int cw = origen.getWidth();
        int ch = origen.getHeight();
        while (cw / 2 >= w && ch / 2 >= h) {
            cw /= 2;
            ch /= 2;
            actual = dibujar(actual, cw, ch);
        }
        return dibujar(actual, w, h);
    }

    private static BufferedImage dibujar(BufferedImage origen, int w, int h) {
        BufferedImage destino = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = destino.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(origen, 0, 0, w, h, null);
        g.dispose();
        return destino;
    }

    private static void avisarUnaVez() {
        if (avisado) {
            return;
        }
        avisado = true;
        System.out.println("Aviso: no se encontraron fotos de bebidas. Se busco en "
                + String.join(", ", CARPETAS) + " desde " + new File(".").getAbsoluteFile().getParent()
                + ". Se usaran los dibujos.");
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int w = getWidth();
        int h = getHeight();
        // "cubrir": la foto llena el recuadro y se recorta lo que sobra, sin deformarse
        double k = Math.max((double) w / imagen.getWidth(), (double) h / imagen.getHeight());
        double iw = imagen.getWidth() * k;
        double ih = imagen.getHeight() * k;
        double x = (w - iw) / 2;
        double y = (h - ih) / 2;
        g2.setPaint(new TexturePaint(imagen, new Rectangle2D.Double(x, y, iw, ih)));
        // al rellenar la forma (en vez de usar setClip) las esquinas redondeadas salen suaves
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));
        g2.dispose();
    }
}