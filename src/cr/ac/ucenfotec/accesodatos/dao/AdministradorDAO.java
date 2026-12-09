package cr.ac.ucenfotec.accesodatos.dao;

import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.bl.entidades.Administrador;

public interface AdministradorDAO {

    boolean existe() throws PersistenciaException;

    void guardar(Administrador administrador) throws PersistenciaException;

    Administrador buscar() throws PersistenciaException;

    Administrador buscarPorNombreUsuario(String nombreUsuario) throws PersistenciaException;

    void actualizarContrasenia(int id, String contrasenia) throws PersistenciaException;
}
