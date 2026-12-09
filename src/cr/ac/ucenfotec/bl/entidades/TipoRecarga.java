package cr.ac.ucenfotec.bl.entidades;

public enum TipoRecarga {

    RECARGA("Recarga"),
    BONO_BIENVENIDA("Bono de bienvenida");

    private final String nombre;

    TipoRecarga(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
