package coffeecraft.persistencia;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;

/**
 * Copias de seguridad con archivos de objetos (ObjectOutputStream / ObjectInputStream).
 * Cada respaldo es el objeto DatosApp completo guardado como coffeecraft_AAAAMMDD_HHMMSS.dat
 */
public class RespaldoObjetos {
    private final File carpeta;

    public RespaldoObjetos(File carpeta) {
        this.carpeta = carpeta;
    }

    public File getCarpeta() {
        return carpeta;
    }

    /** Crea la carpeta si hace falta y guarda un respaldo con la fecha y hora actuales. */
    public File crear(DatosApp datos) throws IOException {
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + carpeta.getPath());
        }
        String marca = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File destino = new File(carpeta, "coffeecraft_" + marca + ".dat");
        int n = 1;
        while (destino.exists()) { // dos respaldos en el mismo segundo
            destino = new File(carpeta, "coffeecraft_" + marca + "_" + n++ + ".dat");
        }
        RepositorioBinario.guardar(datos, destino);
        return destino;
    }

    /** Respaldos existentes, el más reciente primero. */
    public File[] listar() {
        File[] archivos = carpeta.listFiles((dir, nombre) -> nombre.endsWith(".dat"));
        if (archivos == null) {
            return new File[0];
        }
        Arrays.sort(archivos, new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return Long.compare(b.lastModified(), a.lastModified());
            }
        });
        return archivos;
    }

    /** Lee un respaldo y devuelve los datos que contiene (no modifica los datos en uso). */
    public DatosApp leer(File respaldo) throws IOException, ClassNotFoundException {
        return RepositorioBinario.cargar(respaldo);
    }
}