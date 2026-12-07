package cr.ac.ucenfotec.accesodatos.dao;

import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.bl.entidades.Recarga;

import java.util.ArrayList;

public interface RecargaDAO {

    void guardar(int usuarioId, Recarga recarga) throws PersistenciaException;

    ArrayList<Recarga> listarPorUsuario(int usuarioId) throws PersistenciaException;
}
