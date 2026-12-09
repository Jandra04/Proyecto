package cr.ac.ucenfotec.accesodatos.mysql;

import cr.ac.ucenfotec.accesodatos.ConexionBD;
import cr.ac.ucenfotec.accesodatos.dao.ListaReproduccionDAO;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.ListaReproduccion;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Map;

public class ListaReproduccionDAOMySQL implements ListaReproduccionDAO {

    @Override
    public void guardar(int usuarioId, ListaReproduccion lista)
            throws PersistenciaException {

        if (lista == null) {
            throw new PersistenciaException("La lista es obligatoria.");
        }

        if (lista.getId() > 0) {
            actualizar(lista);
            return;
        }

        String sql = "INSERT INTO lista_reproduccion "
                + "(usuario_id, nombre, fecha_creacion) "
                + "VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            sentencia.setInt(1, usuarioId);
            sentencia.setString(2, lista.getNombre());
            sentencia.setDate(3, Date.valueOf(lista.getFechaCreacion()));
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {

                if (llaves.next()) {
                    lista.setId(llaves.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo guardar la lista: " + e.getMessage(),
                    e
            );
        }
    }

    private void actualizar(ListaReproduccion lista)
            throws PersistenciaException {

        String sql = "UPDATE lista_reproduccion SET "
                + "nombre = ?, fecha_creacion = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, lista.getNombre());
            sentencia.setDate(2, Date.valueOf(lista.getFechaCreacion()));
            sentencia.setInt(3, lista.getId());
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar la lista.",
                    e
            );
        }
    }

    @Override
    public ArrayList<ListaReproduccion> listarPorUsuario(
            int usuarioId,
            Map<Integer, Cancion> catalogo)
            throws PersistenciaException {

        ArrayList<ListaReproduccion> listas = new ArrayList<>();

        String sqlListas = "SELECT id, nombre, fecha_creacion "
                + "FROM lista_reproduccion WHERE usuario_id = ? ORDER BY id";

        String sqlCanciones = "SELECT cancion_id FROM lista_cancion "
                + "WHERE lista_id = ? ORDER BY cancion_id";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentenciaListas = conexion.prepareStatement(sqlListas)) {

            sentenciaListas.setInt(1, usuarioId);

            try (ResultSet resultadoListas = sentenciaListas.executeQuery()) {

                while (resultadoListas.next()) {

                    ListaReproduccion lista = new ListaReproduccion(
                            resultadoListas.getInt("id"),
                            resultadoListas.getString("nombre"),
                            resultadoListas.getDate("fecha_creacion").toLocalDate()
                    );

                    try (PreparedStatement sentenciaCanciones =
                                 conexion.prepareStatement(sqlCanciones)) {

                        sentenciaCanciones.setInt(1, lista.getId());

                        try (ResultSet resultadoCanciones =
                                     sentenciaCanciones.executeQuery()) {

                            while (resultadoCanciones.next()) {

                                Cancion cancion = catalogo.get(
                                        resultadoCanciones.getInt("cancion_id")
                                );

                                if (cancion != null) {
                                    lista.getCanciones().add(cancion);
                                }
                            }
                        }
                    }

                    listas.add(lista);
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron cargar las listas de reproducción.",
                    e
            );
        }

        return listas;
    }

    @Override
    public void agregarCancion(int listaId, int cancionId)
            throws PersistenciaException {

        Connection conexion = null;

        try {

            conexion = ConexionBD.getConnection();
            conexion.setAutoCommit(false);

            String sqlInsertar = "INSERT IGNORE INTO lista_cancion "
                    + "(lista_id, cancion_id) VALUES (?, ?)";

            int filas;

            try (PreparedStatement sentencia = conexion.prepareStatement(sqlInsertar)) {
                sentencia.setInt(1, listaId);
                sentencia.setInt(2, cancionId);
                filas = sentencia.executeUpdate();
            }

            if (filas > 0) {

                String sqlContador = "UPDATE cancion "
                        + "SET veces_agregada = veces_agregada + 1 "
                        + "WHERE id = ?";

                try (PreparedStatement sentencia = conexion.prepareStatement(sqlContador)) {
                    sentencia.setInt(1, cancionId);
                    sentencia.executeUpdate();
                }
            }

            conexion.commit();

        } catch (SQLException e) {

            if (conexion != null) {
                try {
                    conexion.rollback();
                } catch (SQLException ignored) {
                    // Se conserva la excepción original.
                }
            }

            throw new PersistenciaException(
                    "No se pudo agregar la canción a la lista.",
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
    public void eliminarCancion(int listaId, int cancionId)
            throws PersistenciaException {

        Connection conexion = null;

        try {

            conexion = ConexionBD.getConnection();
            conexion.setAutoCommit(false);

            String sqlEliminar = "DELETE FROM lista_cancion "
                    + "WHERE lista_id = ? AND cancion_id = ?";

            int filas;

            try (PreparedStatement sentencia = conexion.prepareStatement(sqlEliminar)) {
                sentencia.setInt(1, listaId);
                sentencia.setInt(2, cancionId);
                filas = sentencia.executeUpdate();
            }

            if (filas > 0) {

                String sqlContador = "UPDATE cancion "
                        + "SET veces_agregada = GREATEST(veces_agregada - 1, 0) "
                        + "WHERE id = ?";

                try (PreparedStatement sentencia = conexion.prepareStatement(sqlContador)) {
                    sentencia.setInt(1, cancionId);
                    sentencia.executeUpdate();
                }
            }

            conexion.commit();

        } catch (SQLException e) {

            if (conexion != null) {
                try {
                    conexion.rollback();
                } catch (SQLException ignored) {
                    // Se conserva la excepción original.
                }
            }

            throw new PersistenciaException(
                    "No se pudo eliminar la canción de la lista.",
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
    public boolean eliminar(int listaId) throws PersistenciaException {

        String sql = "DELETE FROM lista_reproduccion WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, listaId);
            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo eliminar la lista.",
                    e
            );
        }
    }
}
