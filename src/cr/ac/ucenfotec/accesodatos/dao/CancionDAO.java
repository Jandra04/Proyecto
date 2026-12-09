package cr.ac.ucenfotec.accesodatos.dao;

import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.bl.entidades.Cancion;

import java.util.ArrayList;

public interface CancionDAO {

    void guardar(Cancion cancion) throws PersistenciaException;

    void actualizar(Cancion cancion) throws PersistenciaException;

    boolean eliminar(int id) throws PersistenciaException;

    Cancion buscarPorId(int id) throws PersistenciaException;

    ArrayList<Cancion> listar() throws PersistenciaException;

    ArrayList<Cancion> buscarPorNombre(String nombre) throws PersistenciaException;

    ArrayList<Cancion> buscarPorGenero(String genero) throws PersistenciaException;

    ArrayList<Cancion> buscarPorArtista(String artista) throws PersistenciaException;

    void incrementarCompra(int id) throws PersistenciaException;

    void incrementarAgregadaALista(int id) throws PersistenciaException;

    void decrementarAgregadaALista(int id) throws PersistenciaException;
}
