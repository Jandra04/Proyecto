package cr.ac.ucenfotec.bl.interfaces;

import cr.ac.ucenfotec.bl.entidades.Cancion;

import java.util.ArrayList;

/**
 * Elemento que puede agregarse a una cola de reproducción.
 * Permite que la cola acepte canciones y listas de reproducción.
 */
public interface Reproducible {

    String getNombre();

    ArrayList<Cancion> obtenerCanciones();
}
