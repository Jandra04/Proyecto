package cr.ac.ucenfotec.accesodatos.mysql;

import cr.ac.ucenfotec.accesodatos.ConexionBD;
import cr.ac.ucenfotec.accesodatos.dao.AdministradorDAO;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.bl.entidades.Administrador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AdministradorDAOMySQL implements AdministradorDAO {

    @Override
    public boolean existe() throws PersistenciaException {

        String sql = "SELECT COUNT(*) FROM administrador";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            return resultado.next() && resultado.getInt(1) > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo verificar el administrador.",
                    e
            );
        }
    }

    @Override
    public void guardar(Administrador administrador) throws PersistenciaException {

        if (administrador == null) {
            throw new PersistenciaException("El administrador es obligatorio.");
        }

        if (administrador.getId() > 0) {
            actualizar(administrador);
            return;
        }

        String sql = "INSERT INTO administrador "
                + "(correo_electronico, nombre_usuario, contrasenia) "
                + "VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            sentencia.setString(1, administrador.getCorreoElectronico());
            sentencia.setString(2, administrador.getNombreUsuario());
            sentencia.setString(3, administrador.getContrasenia());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {

                if (llaves.next()) {
                    administrador.setId(llaves.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo guardar el administrador: " + e.getMessage(),
                    e
            );
        }
    }

    private void actualizar(Administrador administrador)
            throws PersistenciaException {

        String sql = "UPDATE administrador SET "
                + "correo_electronico = ?, "
                + "nombre_usuario = ?, "
                + "contrasenia = ? "
                + "WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, administrador.getCorreoElectronico());
            sentencia.setString(2, administrador.getNombreUsuario());
            sentencia.setString(3, administrador.getContrasenia());
            sentencia.setInt(4, administrador.getId());
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar el administrador.",
                    e
            );
        }
    }

    @Override
    public Administrador buscar() throws PersistenciaException {

        String sql = "SELECT id, correo_electronico, nombre_usuario, contrasenia "
                + "FROM administrador ORDER BY id LIMIT 1";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            if (resultado.next()) {
                return mapear(resultado);
            }

            return null;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo cargar el administrador.",
                    e
            );
        }
    }

    @Override
    public Administrador buscarPorNombreUsuario(String nombreUsuario)
            throws PersistenciaException {

        String sql = "SELECT id, correo_electronico, nombre_usuario, contrasenia "
                + "FROM administrador WHERE nombre_usuario = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nombreUsuario);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return mapear(resultado);
                }

                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo buscar el administrador.",
                    e
            );
        }
    }

    @Override
    public void actualizarContrasenia(int id, String contrasenia)
            throws PersistenciaException {

        String sql = "UPDATE administrador SET contrasenia = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, contrasenia);
            sentencia.setInt(2, id);
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar la contraseña del administrador.",
                    e
            );
        }
    }

    private Administrador mapear(ResultSet resultado) throws SQLException {

        return new Administrador(
                resultado.getInt("id"),
                resultado.getString("correo_electronico"),
                resultado.getString("nombre_usuario"),
                resultado.getString("contrasenia")
        );
    }
}
