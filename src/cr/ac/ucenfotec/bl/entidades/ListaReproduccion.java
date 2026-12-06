package cr.ac.ucenfotec.bl.entidades;

import cr.ac.ucenfotec.bl.interfaces.Reproducible;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

public class ListaReproduccion implements Reproducible {

    // Atributos
    private int id;
    private String nombre;
    private LocalDate fechaCreacion;
    private ArrayList<Cancion> canciones;

    // Constructores
    public ListaReproduccion(String nombre) {
        this(0, nombre, LocalDate.now());
    }

    public ListaReproduccion(int id,
                             String nombre,
                             LocalDate fechaCreacion) {

        this.id = id;
        this.nombre = nombre;
        this.fechaCreacion = fechaCreacion == null ? LocalDate.now() : fechaCreacion;
        this.canciones = new ArrayList<>();
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    public ArrayList<Cancion> getCanciones() {
        return canciones;
    }

    public double getCalificacion() {

        if (canciones.isEmpty()) {
            return 0.0;
        }

        double suma = 0.0;

        for (Cancion cancion : canciones) {
            suma += cancion.getCalificacion();
        }

        return suma / canciones.size();
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    // Agrega una canción a la lista
    public boolean agregarCancion(Cancion cancion) {

        if (cancion == null || contieneCancion(cancion)) {
            return false;
        }

        canciones.add(cancion);

        cancion.registrarAgregadaALista();

        return true;
    }

    // Elimina una canción de la lista
    public boolean eliminarCancion(Cancion cancion) {

        if (cancion == null) {
            return false;
        }

        if (canciones.remove(cancion)) {

            cancion.registrarEliminadaDeLista();

            return true;
        }

        return false;
    }

    // Verifica si una canción está en la lista
    public boolean contieneCancion(Cancion cancion) {
        return canciones.contains(cancion);
    }

    @Override
    public ArrayList<Cancion> obtenerCanciones() {
        return canciones;
    }

    // Muestra las canciones de la lista
    public void mostrarCanciones() {

        if (canciones.isEmpty()) {

            System.out.println(
                    "La lista de reproducción está vacía."
            );

            return;
        }

        for (Cancion cancion : canciones) {
            System.out.println(cancion);
        }
    }

    // Muestra la información principal de la lista
    @Override
    public String toString() {

        return "Lista: "
                + nombre
                + "\nFecha de creación: "
                + fechaCreacion
                + "\nCantidad de canciones: "
                + canciones.size()
                + "\nCalificación promedio: "
                + String.format(Locale.US, "%.1f", getCalificacion());
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof ListaReproduccion)) {
            return false;
        }

        ListaReproduccion otra = (ListaReproduccion) objeto;

        if (id > 0 && otra.id > 0) {
            return id == otra.id;
        }

        return nombre != null && nombre.equalsIgnoreCase(otra.nombre);
    }

    @Override
    public int hashCode() {
        return id > 0
                ? Objects.hash(id)
                : Objects.hash(nombre == null ? null : nombre.toLowerCase());
    }
}
