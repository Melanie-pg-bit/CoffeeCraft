package coffeecraft.persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/** Recuerda pequeñas preferencias (último usuario y turno) en un archivo de texto clave=valor. */
public class Preferencias {
    private final File archivo;
    private final Properties valores = new Properties();

    public Preferencias(File archivo) {
        this.archivo = archivo;
        if (archivo.exists()) {
            try (FileInputStream in = new FileInputStream(archivo)) {
                valores.load(in);
            } catch (IOException e) {
                System.out.println("No se pudieron leer las preferencias: " + e.getMessage());
            }
        }
    }

    public String get(String clave, String porDefecto) {
        return valores.getProperty(clave, porDefecto);
    }

    public void set(String clave, String valor) {
        valores.setProperty(clave, valor);
    }

    public void quitar(String clave) {
        valores.remove(clave);
    }

    public void guardar() {
        try (FileOutputStream out = new FileOutputStream(archivo)) {
            valores.store(out, "Preferencias de CoffeeCraft");
        } catch (IOException e) {
            System.out.println("No se pudieron guardar las preferencias: " + e.getMessage());
        }
    }
}
