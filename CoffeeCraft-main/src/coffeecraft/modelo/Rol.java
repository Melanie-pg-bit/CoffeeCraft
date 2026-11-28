package coffeecraft.modelo;

/** Rol de quien usa el sistema: el administrador puede todo; el barista solo atiende pedidos. */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    BARISTA("Barista");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean puedeAdministrar() {
        return this == ADMINISTRADOR;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
