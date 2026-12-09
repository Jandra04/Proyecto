package cr.ac.ucenfotec.bl.entidades;

public enum TipoArtista {

    SOLISTA("Solista"),
    BANDA("Banda");

    private final String nombre;

    TipoArtista(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public static TipoArtista fromString(String valor) {

        if (valor == null) {
            return SOLISTA;
        }

        String texto = valor.trim();

        for (TipoArtista tipo : values()) {

            if (tipo.nombre.equalsIgnoreCase(texto)
                    || tipo.name().equalsIgnoreCase(texto)) {

                return tipo;
            }
        }

        return SOLISTA;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
