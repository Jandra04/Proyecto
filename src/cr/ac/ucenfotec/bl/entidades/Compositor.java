package cr.ac.ucenfotec.bl.entidades;

import java.util.Objects;

public class Compositor {

    // Atributos
    private int id;
    private String nombre;

    // Constructores
    public Compositor(String nombre) {
        this(0, nombre);
    }

    public Compositor(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Muestra la información del compositor
    @Override
    public String toString() {
        return "Compositor: " + nombre;
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Compositor)) {
            return false;
        }

        Compositor otro = (Compositor) objeto;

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
