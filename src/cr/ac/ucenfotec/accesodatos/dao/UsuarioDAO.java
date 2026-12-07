package cr.ac.ucenfotec.accesodatos.dao;

import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.bl.entidades.Usuario;

import java.util.ArrayList;

public interface UsuarioDAO {

    void guardar(Usuario usuario) throws PersistenciaException;

    void actualizar(Usuario usuario) throws PersistenciaException;

    void actualizarSaldo(int id, double saldo) throws PersistenciaException;

    void actualizarContrasenia(int id, String contrasenia) throws PersistenciaException;

    Usuario buscarPorId(int id) throws PersistenciaException;

    Usuario buscarPorNombreUsuario(String nombreUsuario) throws PersistenciaException;

    ArrayList<Usuario> listar() throws PersistenciaException;
}
