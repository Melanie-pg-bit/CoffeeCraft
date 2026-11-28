package coffeecraft.servicio;

import coffeecraft.modelo.Rol;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Valida usuario y contraseña. Las cuentas están fijas en el código porque es un proyecto
 * académico: no es un sistema de seguridad real.
 */
public class Autenticador {
    private final Map<String, String> claves = new LinkedHashMap<>();
    private final Map<String, Rol> roles = new LinkedHashMap<>();

    public Autenticador() {
        agregar("admin", "admin123", Rol.ADMINISTRADOR);
        agregar("barista", "cafe123", Rol.BARISTA);
    }

    private void agregar(String usuario, String clave, Rol rol) {
        claves.put(usuario, clave);
        roles.put(usuario, rol);
    }

    public String[] usuarios() {
        return claves.keySet().toArray(new String[0]);
    }

    /** Devuelve el rol si los datos son correctos, o null si no lo son. */
    public Rol validar(String usuario, char[] clave) {
        String esperada = claves.get(usuario);
        if (esperada == null || clave == null || !esperada.equals(new String(clave))) {
            return null;
        }
        return roles.get(usuario);
    }
}
