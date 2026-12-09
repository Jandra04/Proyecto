package cr.ac.ucenfotec.accesodatos.mysql;

import cr.ac.ucenfotec.accesodatos.ConexionBD;
import cr.ac.ucenfotec.accesodatos.dao.UsuarioDAO;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.bl.entidades.Nacionalidad;
import cr.ac.ucenfotec.bl.entidades.Usuario;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class UsuarioDAOMySQL implements UsuarioDAO {

    private static final String COLUMNAS =
            "id, correo_electronico, nombre_usuario, contrasenia, "
                    + "nombre_completo, fecha_nacimiento, nacionalidad, "
                    + "cedula, avatar, saldo";

    @Override
    public void guardar(Usuario usuario) throws PersistenciaException {

        if (usuario == null) {
            throw new PersistenciaException("El usuario es obligatorio.");
        }

        if (usuario.getId() > 0) {
            actualizar(usuario);
            return;
        }

        String sql = "INSERT INTO usuario "
                + "(correo_electronico, nombre_usuario, contrasenia, "
                + "nombre_completo, fecha_nacimiento, nacionalidad, "
                + "cedula, avatar, saldo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            sentencia.setString(1, usuario.getCorreoElectronico());
            sentencia.setString(2, usuario.getNombreUsuario());
            sentencia.setString(3, usuario.getContrasenia());
            sentencia.setString(4, usuario.getNombreCompleto());
            sentencia.setDate(5, Date.valueOf(usuario.getFechaNacimiento()));
            sentencia.setString(6, usuario.getNacionalidad() == null
                    ? null
                    : usuario.getNacionalidad().getNombre());
            sentencia.setString(7, usuario.getCedula());
            sentencia.setString(8, usuario.getAvatar());
            sentencia.setDouble(9, usuario.getSaldo());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {

                if (llaves.next()) {
                    usuario.setId(llaves.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo guardar el usuario: " + e.getMessage(),
                    e
            );
        }
    }

    @Override
    public void actualizar(Usuario usuario) throws PersistenciaException {

        String sql = "UPDATE usuario SET "
                + "correo_electronico = ?, "
                + "nombre_usuario = ?, "
                + "contrasenia = ?, "
                + "nombre_completo = ?, "
                + "fecha_nacimiento = ?, "
                + "nacionalidad = ?, "
                + "cedula = ?, "
                + "avatar = ?, "
                + "saldo = ? "
                + "WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, usuario.getCorreoElectronico());
            sentencia.setString(2, usuario.getNombreUsuario());
            sentencia.setString(3, usuario.getContrasenia());
            sentencia.setString(4, usuario.getNombreCompleto());
            sentencia.setDate(5, Date.valueOf(usuario.getFechaNacimiento()));
            sentencia.setString(6, usuario.getNacionalidad() == null
                    ? null
                    : usuario.getNacionalidad().getNombre());
            sentencia.setString(7, usuario.getCedula());
            sentencia.setString(8, usuario.getAvatar());
            sentencia.setDouble(9, usuario.getSaldo());
            sentencia.setInt(10, usuario.getId());
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar el usuario: " + e.getMessage(),
                    e
            );
        }
    }

    @Override
    public void actualizarSaldo(int id, double saldo)
            throws PersistenciaException {

        String sql = "UPDATE usuario SET saldo = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setDouble(1, saldo);
            sentencia.setInt(2, id);
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar el saldo.",
                    e
            );
        }
    }

    @Override
    public void actualizarContrasenia(int id, String contrasenia)
            throws PersistenciaException {

        String sql = "UPDATE usuario SET contrasenia = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, contrasenia);
            sentencia.setInt(2, id);
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar la contraseña del usuario.",
                    e
            );
        }
    }

    @Override
    public Usuario buscarPorId(int id) throws PersistenciaException {

        String sql = "SELECT " + COLUMNAS + " FROM usuario WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo buscar el usuario.",
                    e
            );
        }
    }

    @Override
    public Usuario buscarPorNombreUsuario(String nombreUsuario)
            throws PersistenciaException {

        String sql = "SELECT " + COLUMNAS + " FROM usuario WHERE nombre_usuario = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nombreUsuario);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo buscar el usuario.",
                    e
            );
        }
    }

    @Override
    public ArrayList<Usuario> listar() throws PersistenciaException {

        ArrayList<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT " + COLUMNAS + " FROM usuario ORDER BY id";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                usuarios.add(mapear(resultado));
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron cargar los usuarios.",
                    e
            );
        }

        return usuarios;
    }

    private Usuario mapear(ResultSet resultado) throws SQLException {

        Usuario usuario = new Usuario(
                resultado.getInt("id"),
                resultado.getString("correo_electronico"),
                resultado.getString("nombre_usuario"),
                resultado.getString("contrasenia"),
                resultado.getString("nombre_completo"),
                resultado.getDate("fecha_nacimiento").toLocalDate(),
                Nacionalidad.fromString(resultado.getString("nacionalidad")),
                resultado.getString("cedula"),
                resultado.getString("avatar")
        );

        usuario.getHistorial().setSaldo(resultado.getDouble("saldo"));

        return usuario;
    }
}
