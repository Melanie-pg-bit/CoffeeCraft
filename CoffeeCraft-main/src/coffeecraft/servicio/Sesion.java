package coffeecraft.servicio;

import coffeecraft.modelo.Rol;

/** Quién inició sesión, con qué rol y en qué turno. No cambia una vez creada. */
public class Sesion {
    private final String usuario;
    private final Rol rol;
    private final String turno;

    public Sesion(String usuario, Rol rol, String turno) {
        this.usuario = usuario;
        this.rol = rol;
        this.turno = turno;
    }

    public String getUsuario() {
        return usuario;
    }

    public Rol getRol() {
        return rol;
    }

    public String getTurno() {
        return turno;
    }

    public boolean esAdministrador() {
        return rol.puedeAdministrar();
    }

    @Override
    public String toString() {
        return usuario + " (" + rol + ", turno " + turno + ")";
    }
}
