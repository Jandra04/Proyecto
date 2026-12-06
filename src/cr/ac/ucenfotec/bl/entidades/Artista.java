package cr.ac.ucenfotec.bl.entidades;

import java.util.Objects;

public class Artista {

    // Atributos
    private int id;
    private String nombre;
    private TipoArtista tipo;

    // Constructores
    public Artista(String nombre) {
        this(0, nombre, TipoArtista.SOLISTA);
    }

    public Artista(String nombre, TipoArtista tipo) {
        this(0, nombre, tipo);
    }

    public Artista(int id, String nombre, TipoArtista tipo) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo == null ? TipoArtista.SOLISTA : tipo;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoArtista getTipo() {
        return tipo;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setTipo(TipoArtista tipo) {
        this.tipo = tipo;
    }

    // Muestra la información del artista
    @Override
    public String toString() {
        return "Artista: " + nombre + " (" + tipo + ")";
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Artista)) {
            return false;
        }

        Artista otro = (Artista) objeto;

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
