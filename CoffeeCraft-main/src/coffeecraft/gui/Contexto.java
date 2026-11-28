package coffeecraft.gui;

import coffeecraft.modelo.Catalogo;
import coffeecraft.persistencia.Bitacora;
import coffeecraft.persistencia.DatosApp;
import coffeecraft.persistencia.RepositorioBinario;
import coffeecraft.servicio.Sesion;
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Datos compartidos por todas las pantallas: los clientes con sus pedidos, el catálogo,
 * el archivo binario donde se guarda todo, la bitácora y la sesión de quien está usando el sistema.
 * Avisa a las pantallas cuando algo cambia.
 */
public class Contexto {
    private final DatosApp datos;
    private final Catalogo catalogo;
    private final File archivo;
    private final Bitacora bitacora = new Bitacora(new File("bitacora.log"));
    private final ArrayList<Actualizable> vistas = new ArrayList<>();
    private Component ventana;
    private Sesion sesion = new Sesion("sistema", coffeecraft.modelo.Rol.ADMINISTRADOR, "-");

    public Contexto(DatosApp datos, Catalogo catalogo, File archivo) {
        this.datos = datos;
        this.catalogo = catalogo;
        this.archivo = archivo;
    }

    public DatosApp getDatos() {
        return datos;
    }

    public Catalogo getCatalogo() {
        return catalogo;
    }

    public File getArchivo() {
        return archivo;
    }

    public Bitacora getBitacora() {
        return bitacora;
    }

    public Sesion getSesion() {
        return sesion;
    }

    public void setSesion(Sesion sesion) {
        this.sesion = sesion;
    }

    public boolean esAdministrador() {
        return sesion.esAdministrador();
    }

    /** Anota una acción en la bitácora a nombre de quien tiene la sesión abierta. */
    public void anotar(String accion) {
        bitacora.registrar(sesion.getUsuario(), accion);
    }

    public void setVentana(Component ventana) {
        this.ventana = ventana;
    }

    public void registrar(Actualizable vista) {
        vistas.add(vista);
    }

    /** Olvida las pantallas registradas (se usa al cerrar sesión y abrir una ventana nueva). */
    public void olvidarVistas() {
        vistas.clear();
    }

    /** Pide a todas las pantallas que se redibujen con los datos actuales. */
    public void actualizarTodo() {
        for (Actualizable v : vistas) {
            v.actualizar();
        }
    }

    /** Guarda todo en el archivo binario. Devuelve false (y avisa) si falla. */
    public boolean guardar() {
        try {
            RepositorioBinario.guardar(datos, archivo);
            return true;
        } catch (IOException e) {
            Dialogos.error(ventana, "No se pudo guardar " + archivo.getName() + ":\n" + e.getMessage());
            return false;
        }
    }
}