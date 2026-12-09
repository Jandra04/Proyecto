package cr.ac.ucenfotec.accesodatos.dao;

import cr.ac.ucenfotec.accesodatos.dto.CalificacionRegistro;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;

import java.util.ArrayList;

public interface CalificacionDAO {

    void guardar(int usuarioId, int cancionId, double valor)
            throws PersistenciaException;

    ArrayList<CalificacionRegistro> listarTodas()
            throws PersistenciaException;

    ArrayList<CalificacionRegistro> listarPorCancion(int cancionId)
            throws PersistenciaException;
}
