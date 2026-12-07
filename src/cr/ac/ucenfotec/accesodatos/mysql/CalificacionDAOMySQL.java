package cr.ac.ucenfotec.accesodatos.mysql;

import cr.ac.ucenfotec.accesodatos.ConexionBD;
import cr.ac.ucenfotec.accesodatos.dao.CalificacionDAO;
import cr.ac.ucenfotec.accesodatos.dto.CalificacionRegistro;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CalificacionDAOMySQL implements CalificacionDAO {

    @Override
    public void guardar(int usuarioId, int cancionId, double valor)
            throws PersistenciaException {

        String sql = "INSERT INTO calificacion "
                + "(usuario_id, cancion_id, valor, fecha) "
                + "VALUES (?, ?, ?, CURDATE()) "
                + "ON DUPLICATE KEY UPDATE valor = VALUES(valor), fecha = CURDATE()";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, usuarioId);
            sentencia.setInt(2, cancionId);
            sentencia.setDouble(3, valor);
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo guardar la calificación.",
                    e
            );
        }
    }

    @Override
    public ArrayList<CalificacionRegistro> listarTodas()
            throws PersistenciaException {

        return listar("SELECT id, usuario_id, cancion_id, valor, fecha "
                + "FROM calificacion ORDER BY id");
    }

    @Override
    public ArrayList<CalificacionRegistro> listarPorCancion(int cancionId)
            throws PersistenciaException {

        String sql = "SELECT id, usuario_id, cancion_id, valor, fecha "
                + "FROM calificacion WHERE cancion_id = ? ORDER BY id";

        ArrayList<CalificacionRegistro> calificaciones = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, cancionId);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    calificaciones.add(mapear(resultado));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron cargar las calificaciones.",
                    e
            );
        }

        return calificaciones;
    }

    private ArrayList<CalificacionRegistro> listar(String sql)
            throws PersistenciaException {

        ArrayList<CalificacionRegistro> calificaciones = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                calificaciones.add(mapear(resultado));
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron cargar las calificaciones.",
                    e
            );
        }

        return calificaciones;
    }

    private CalificacionRegistro mapear(ResultSet resultado)
            throws SQLException {

        return new CalificacionRegistro(
                resultado.getInt("id"),
                resultado.getInt("usuario_id"),
                resultado.getInt("cancion_id"),
                resultado.getDouble("valor"),
                resultado.getDate("fecha").toLocalDate()
        );
    }
}
