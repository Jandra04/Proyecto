package cr.ac.ucenfotec.accesodatos.mysql;

import cr.ac.ucenfotec.accesodatos.ConexionBD;
import cr.ac.ucenfotec.accesodatos.dao.CompraDAO;
import cr.ac.ucenfotec.accesodatos.dto.CompraRegistro;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

public class CompraDAOMySQL implements CompraDAO {

    @Override
    public int guardar(int usuarioId,
                       int cancionId,
                       double precio,
                       double saldoActual)
            throws PersistenciaException {

        String sqlCompra = "INSERT INTO compra "
                + "(usuario_id, cancion_id, precio, fecha) "
                + "VALUES (?, ?, ?, ?)";

        String sqlSaldo = "UPDATE usuario SET saldo = ? WHERE id = ?";

        String sqlContador = "UPDATE cancion "
                + "SET veces_comprada = veces_comprada + 1 "
                + "WHERE id = ?";

        Connection conexion = null;

        try {

            conexion = ConexionBD.getConnection();
            conexion.setAutoCommit(false);

            int idCompra;

            try (PreparedStatement sentencia = conexion.prepareStatement(
                    sqlCompra,
                    Statement.RETURN_GENERATED_KEYS
            )) {

                sentencia.setInt(1, usuarioId);
                sentencia.setInt(2, cancionId);
                sentencia.setDouble(3, precio);
                sentencia.setDate(4, Date.valueOf(LocalDate.now()));
                sentencia.executeUpdate();

                try (ResultSet llaves = sentencia.getGeneratedKeys()) {

                    if (!llaves.next()) {
                        throw new SQLException("No se obtuvo el ID de la compra.");
                    }

                    idCompra = llaves.getInt(1);
                }
            }

            try (PreparedStatement sentencia = conexion.prepareStatement(sqlSaldo)) {
                sentencia.setDouble(1, saldoActual);
                sentencia.setInt(2, usuarioId);
                sentencia.executeUpdate();
            }

            try (PreparedStatement sentencia = conexion.prepareStatement(sqlContador)) {
                sentencia.setInt(1, cancionId);
                sentencia.executeUpdate();
            }

            conexion.commit();

            return idCompra;

        } catch (SQLException e) {

            if (conexion != null) {
                try {
                    conexion.rollback();
                } catch (SQLException ignored) {
                    // Se conserva la excepción original.
                }
            }

            throw new PersistenciaException(
                    "No se pudo registrar la compra: " + e.getMessage(),
                    e
            );

        } finally {

            if (conexion != null) {
                try {
                    conexion.setAutoCommit(true);
                    conexion.close();
                } catch (SQLException ignored) {
                    // Cierre best-effort.
                }
            }
        }
    }

    @Override
    public ArrayList<CompraRegistro> listarPorUsuario(int usuarioId)
            throws PersistenciaException {

        ArrayList<CompraRegistro> compras = new ArrayList<>();
        String sql = "SELECT id, usuario_id, cancion_id, precio, fecha "
                + "FROM compra WHERE usuario_id = ? ORDER BY id";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, usuarioId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {

                    compras.add(new CompraRegistro(
                            resultado.getInt("id"),
                            resultado.getInt("usuario_id"),
                            resultado.getInt("cancion_id"),
                            resultado.getDouble("precio"),
                            resultado.getDate("fecha").toLocalDate()
                    ));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron cargar las compras.",
                    e
            );
        }

        return compras;
    }

    @Override
    public boolean existe(int usuarioId, int cancionId)
            throws PersistenciaException {

        String sql = "SELECT COUNT(*) FROM compra "
                + "WHERE usuario_id = ? AND cancion_id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, usuarioId);
            sentencia.setInt(2, cancionId);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo verificar la compra.",
                    e
            );
        }
    }
}
