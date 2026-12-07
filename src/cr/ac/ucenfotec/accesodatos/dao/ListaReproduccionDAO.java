package cr.ac.ucenfotec.accesodatos.dao;

import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.ListaReproduccion;

import java.util.ArrayList;
import java.util.Map;

public interface ListaReproduccionDAO {

    void guardar(int usuarioId, ListaReproduccion lista) throws PersistenciaException;

    ArrayList<ListaReproduccion> listarPorUsuario(int usuarioId,
                                                   Map<Integer, Cancion> catalogo)
            throws PersistenciaException;

    void agregarCancion(int listaId, int cancionId) throws PersistenciaException;

    void eliminarCancion(int listaId, int cancionId) throws PersistenciaException;

    boolean eliminar(int listaId) throws PersistenciaException;
}
