package cr.ac.ucenfotec.bl.entidades;

import java.util.ArrayList;

/**
 * Territorios en los que se ofrece el servicio.
 */
public enum Nacionalidad {

    COSTA_RICA("Costa Rica"),
    PANAMA("Panamá"),
    NICARAGUA("Nicaragua"),
    HONDURAS("Honduras"),
    EL_SALVADOR("El Salvador"),
    GUATEMALA("Guatemala"),
    MEXICO("México"),
    COLOMBIA("Colombia"),
    REPUBLICA_DOMINICANA("República Dominicana"),
    ECUADOR("Ecuador");

    private final String nombre;

    Nacionalidad(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public static Nacionalidad fromString(String valor) {

        if (valor == null) {
            return null;
        }

        String texto = valor.trim();

        for (Nacionalidad nacionalidad : values()) {

            if (nacionalidad.nombre.equalsIgnoreCase(texto)
                    || nacionalidad.name().equalsIgnoreCase(texto)) {

                return nacionalidad;
            }
        }

        return null;
    }

    public static ArrayList<String> nombres() {

        ArrayList<String> nombres = new ArrayList<>();

        for (Nacionalidad nacionalidad : values()) {
            nombres.add(nacionalidad.nombre);
        }

        return nombres;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
