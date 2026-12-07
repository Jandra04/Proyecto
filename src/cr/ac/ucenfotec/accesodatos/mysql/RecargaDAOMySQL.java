package cr.ac.ucenfotec.accesodatos.mysql;

import cr.ac.ucenfotec.accesodatos.ConexionBD;
import cr.ac.ucenfotec.accesodatos.dao.RecargaDAO;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.bl.entidades.Recarga;
import cr.ac.ucenfotec.bl.entidades.TipoRecarga;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class RecargaDAOMySQL implements RecargaDAO {

    @Override
    public void guardar(int usuarioId, Recarga recarga)
            throws PersistenciaException {

        if (recarga == null) {
            throw new PersistenciaException("La recarga es obligatoria.");
        }

        String sql = "INSERT INTO recarga "
                + "(usuario_id, monto, fecha, tipo) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            sentencia.setInt(1, usuarioId);
            sentencia.setDouble(2, recarga.getMonto());
            sentencia.setDate(3, Date.valueOf(recarga.getFecha()));
            sentencia.setString(4, recarga.getTipo().name());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {

                if (llaves.next()) {
                    recarga.setId(llaves.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo guardar la recarga.",
                    e
            );
        }
    }

    @Override
    public ArrayList<Recarga> listarPorUsuario(int usuarioId)
            throws PersistenciaException {

        ArrayList<Recarga> recargas = new ArrayList<>();
        String sql = "SELECT id, monto, fecha, tipo "
                + "FROM recarga WHERE usuario_id = ? ORDER BY id";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, usuarioId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {

                    TipoRecarga tipo;

                    try {
                        tipo = TipoRecarga.valueOf(resultado.getString("tipo"));
                    } catch (IllegalArgumentException e) {
                        tipo = TipoRecarga.RECARGA;
                    }

                    recargas.add(new Recarga(
                            resultado.getInt("id"),
                            resultado.getDouble("monto"),
                            resultado.getDate("fecha").toLocalDate(),
                            tipo
                    ));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron cargar las recargas.",
                    e
            );
        }

        return recargas;
    }
}
