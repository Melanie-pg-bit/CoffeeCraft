package coffeecraft.persistencia;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

/**
 * Bitácora de actividad en un archivo de texto. Cada acción se AÑADE al final (modo append)
 * con el formato:  fecha hora | usuario | acción
 */
public class Bitacora {
     public static final String FORMATO_FECHA = "yyyy-MM-dd HH:mm:ss";

    private final File archivo;

    public Bitacora(File archivo) {
        this.archivo = archivo;
    }

    public File getArchivo() {
        return archivo;
    }

    /** Añade una línea al final del archivo sin borrar lo anterior (FileOutputStream con append = true). */
    public void registrar(String usuario, String accion) {
        String fecha = new SimpleDateFormat(FORMATO_FECHA).format(new Date());
        try (PrintWriter salida = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(archivo, true), StandardCharsets.UTF_8))) {
            salida.println(fecha + " | " + usuario + " | " + accion);
        } catch (IOException e) {
            System.out.println("No se pudo escribir en la bitácora: " + e.getMessage());
        }
    }

    /** Lee todas las líneas con Scanner. Si el archivo aún no existe devuelve una lista vacía. */
    public List<String> leer() {
        List<String> lineas = new ArrayList<>();
        if (!archivo.exists()) {
            return lineas;
        }
        try (Scanner entrada = new Scanner(archivo, "UTF-8")) {
            while (entrada.hasNextLine()) {
                String linea = entrada.nextLine();
                if (!linea.trim().isEmpty()) {
                    lineas.add(linea);
                }
            }
        } catch (IOException e) {
            System.out.println("No se pudo leer la bitácora: " + e.getMessage());
        }
        return lineas;
    }

    /** Vacía el archivo (abrirlo sin modo append borra su contenido). */
    public void limpiar() throws IOException {
        new PrintWriter(archivo, "UTF-8").close();
    }
}
