package cr.ac.ucenfotec.bl.entidades;

import java.util.Objects;

public class Album {

    public static final String RUTA_CARATULA_POR_DEFECTO =
            "assets/imagenes/default_cover.png";

    // Atributos
    private int id;
    private String nombre;
    private String rutaCaratula;

    // Constructores
    public Album(String nombre) {
        this(0, nombre, RUTA_CARATULA_POR_DEFECTO);
    }

    public Album(int id, String nombre, String rutaCaratula) {
        this.id = id;
        this.nombre = nombre;
        this.rutaCaratula = rutaCaratula;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRutaCaratula() {
        return rutaCaratula;
    }

    public String getRutaCaratulaEfectiva() {

        if (rutaCaratula == null || rutaCaratula.isBlank()) {
            return RUTA_CARATULA_POR_DEFECTO;
        }

        return rutaCaratula;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setRutaCaratula(String rutaCaratula) {
        this.rutaCaratula = rutaCaratula;
    }

    // Muestra la información del álbum
    @Override
    public String toString() {
        return "Álbum: " + nombre;
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Album)) {
            return false;
        }

        Album otro = (Album) objeto;

        if (id > 0 && otro.id > 0) {
            return id == otro.id;
        }

        return nombre != null && nombre.equalsIgnoreCase(otro.nombre);
    }

    @Override
    public int hashCode() {
        return id > 0
                ? Objects.hash(id)
                : Objects.hash(nombre == null ? null : nombre.toLowerCase());
    }
}
