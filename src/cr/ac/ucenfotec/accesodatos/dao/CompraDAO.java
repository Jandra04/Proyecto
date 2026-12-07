package cr.ac.ucenfotec.accesodatos.dao;

import cr.ac.ucenfotec.accesodatos.dto.CompraRegistro;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;

import java.util.ArrayList;

public interface CompraDAO {

    int guardar(int usuarioId,
                int cancionId,
                double precio,
                double saldoActual)
            throws PersistenciaException;

    ArrayList<CompraRegistro> listarPorUsuario(int usuarioId)
            throws PersistenciaException;

    boolean existe(int usuarioId, int cancionId) throws PersistenciaException;
}
