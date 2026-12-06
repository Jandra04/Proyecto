package cr.ac.ucenfotec.bl.entidades;

import cr.ac.ucenfotec.bl.interfaces.Reproducible;

import java.util.ArrayList;

/**
 * Cola dinámica de reproducción. Acepta canciones y listas de reproducción.
 */
public class ColaReproduccion {

    // Elementos pendientes de reproducir
    private ArrayList<Reproducible> elementos;

    // Constructor
    public ColaReproduccion() {
        this.elementos = new ArrayList<>();
    }

    // Getter
    public ArrayList<Reproducible> getElementos() {
        return elementos;
    }

    // Agrega un elemento al final de la cola
    public boolean agregar(Reproducible elemento) {

        if (elemento == null) {
            return false;
        }

        elementos.add(elemento);

        System.out.println(
                elemento.getNombre()
                        + " se agregó a la cola."
        );

        return true;
    }

    // Mantiene compatibilidad con el primer avance
    public boolean agregarCancion(Cancion cancion) {
        return agregar(cancion);
    }

    // Obtiene y elimina el siguiente elemento
    public Reproducible obtenerSiguiente() {

        if (elementos.isEmpty()) {
            return null;
        }

        return elementos.remove(0);
    }

    // Elimina un elemento de la cola
    public boolean eliminar(Reproducible elemento) {

        if (elemento == null) {
            return false;
        }

        if (!elementos.remove(elemento)) {

            System.out.println(
                    "El elemento no está en la cola."
            );

            return false;
        }

        System.out.println(
                elemento.getNombre()
                        + " se eliminó de la cola."
        );

        return true;
    }

    // Mantiene compatibilidad con el primer avance
    public boolean eliminarCancion(Cancion cancion) {
        return eliminar(cancion);
    }

    // Verifica si la cola está vacía
    public boolean estaVacia() {
        return elementos.isEmpty();
    }

    // Vacía la cola
    public void vaciarCola() {
        elementos.clear();
    }

    // Muestra los elementos de la cola
    public void mostrarCola() {

        if (elementos.isEmpty()) {
            System.out.println("La cola de reproducción está vacía.");
            return;
        }

        for (Reproducible elemento : elementos) {
            System.out.println(elemento.getNombre());
        }
    }

    // Muestra la cantidad de elementos en la cola
    @Override
    public String toString() {

        return "La cola tiene "
                + elementos.size()
                + " elementos.";
    }
}
