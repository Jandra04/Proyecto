package cr.ac.ucenfotec.accesodatos.mysql;

import cr.ac.ucenfotec.accesodatos.ConexionBD;
import cr.ac.ucenfotec.accesodatos.dao.CancionDAO;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.bl.entidades.Album;
import cr.ac.ucenfotec.bl.entidades.Artista;
import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.Compositor;
import cr.ac.ucenfotec.bl.entidades.Genero;
import cr.ac.ucenfotec.bl.entidades.TipoArtista;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;

public class CancionDAOMySQL implements CancionDAO {

    private static final String SELECT_BASE =
            "SELECT c.id, c.nombre, c.fecha_lanzamiento, c.precio, "
                    + "c.ruta_audio, c.genero_id, c.artista_id, "
                    + "c.compositor_id, c.album_id, c.veces_comprada, "
                    + "c.veces_agregada, "
                    + "g.nombre AS genero_nombre, "
                    + "a.nombre AS artista_nombre, "
                    + "a.tipo AS artista_tipo, "
                    + "co.nombre AS compositor_nombre, "
                    + "al.nombre AS album_nombre, "
                    + "al.ruta_caratula AS album_caratula "
                    + "FROM cancion c "
                    + "JOIN genero g ON g.id = c.genero_id "
                    + "JOIN artista a ON a.id = c.artista_id "
                    + "JOIN compositor co ON co.id = c.compositor_id "
                    + "LEFT JOIN album al ON al.id = c.album_id ";

    @Override
    public void guardar(Cancion cancion) throws PersistenciaException {

        if (cancion == null) {
            throw new PersistenciaException("La canción es obligatoria.");
        }

        if (cancion.getGenero() == null
                || cancion.getArtista() == null
                || cancion.getCompositor() == null) {

            throw new PersistenciaException(
                    "La canción debe tener género, artista y compositor."
            );
        }

        Connection conexion = null;

        try {

            conexion = ConexionBD.getConnection();
            conexion.setAutoCommit(false);

            int generoId = obtenerOCrearGenero(
                    conexion,
                    cancion.getGenero().getNombre()
            );

            int artistaId = obtenerOCrearArtista(
                    conexion,
                    cancion.getArtista().getNombre(),
                    cancion.getArtista().getTipo()
            );

            int compositorId = obtenerOCrearCompositor(
                    conexion,
                    cancion.getCompositor().getNombre()
            );

            int albumId = 0;

            if (cancion.getAlbum() != null) {
                albumId = obtenerOCrearAlbum(conexion, cancion.getAlbum());
                cancion.getAlbum().setId(albumId);
            }

            cancion.getGenero().setId(generoId);
            cancion.getArtista().setId(artistaId);
            cancion.getCompositor().setId(compositorId);

            if (cancion.getId() > 0) {
                actualizar(conexion, cancion, generoId, artistaId, compositorId, albumId);
            } else {
                insertar(conexion, cancion, generoId, artistaId, compositorId, albumId);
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
                    "No se pudo guardar la canción: " + e.getMessage(),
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

    private void insertar(Connection conexion,
                          Cancion cancion,
                          int generoId,
                          int artistaId,
                          int compositorId,
                          int albumId)
            throws SQLException {

        String sql = "INSERT INTO cancion "
                + "(nombre, fecha_lanzamiento, precio, ruta_audio, "
                + "genero_id, artista_id, compositor_id, album_id, "
                + "veces_comprada, veces_agregada) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(
                sql,
                Statement.RETURN_GENERATED_KEYS
        )) {

            sentencia.setString(1, cancion.getNombre());
            sentencia.setDate(2, Date.valueOf(cancion.getFechaLanzamiento()));
            sentencia.setDouble(3, cancion.getPrecio());
            sentencia.setString(4, cancion.getRutaAudio());
            sentencia.setInt(5, generoId);
            sentencia.setInt(6, artistaId);
            sentencia.setInt(7, compositorId);

            if (albumId > 0) {
                sentencia.setInt(8, albumId);
            } else {
                sentencia.setNull(8, Types.INTEGER);
            }

            sentencia.setInt(9, cancion.getVecesComprada());
            sentencia.setInt(10, cancion.getVecesAgregadaAListas());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {

                if (llaves.next()) {
                    cancion.setId(llaves.getInt(1));
                }
            }
        }
    }

    private void actualizar(Connection conexion,
                            Cancion cancion,
                            int generoId,
                            int artistaId,
                            int compositorId,
                            int albumId)
            throws SQLException {

        String sql = "UPDATE cancion SET "
                + "nombre = ?, "
                + "fecha_lanzamiento = ?, "
                + "precio = ?, "
                + "ruta_audio = ?, "
                + "genero_id = ?, "
                + "artista_id = ?, "
                + "compositor_id = ?, "
                + "album_id = ?, "
                + "veces_comprada = ?, "
                + "veces_agregada = ? "
                + "WHERE id = ?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, cancion.getNombre());
            sentencia.setDate(2, Date.valueOf(cancion.getFechaLanzamiento()));
            sentencia.setDouble(3, cancion.getPrecio());
            sentencia.setString(4, cancion.getRutaAudio());
            sentencia.setInt(5, generoId);
            sentencia.setInt(6, artistaId);
            sentencia.setInt(7, compositorId);

            if (albumId > 0) {
                sentencia.setInt(8, albumId);
            } else {
                sentencia.setNull(8, Types.INTEGER);
            }

            sentencia.setInt(9, cancion.getVecesComprada());
            sentencia.setInt(10, cancion.getVecesAgregadaAListas());
            sentencia.setInt(11, cancion.getId());
            sentencia.executeUpdate();
        }
    }

    @Override
    public void actualizar(Cancion cancion) throws PersistenciaException {
        guardar(cancion);
    }

    @Override
    public boolean eliminar(int id) throws PersistenciaException {

        String sql = "DELETE FROM cancion WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);
            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo eliminar la canción. "
                            + "Puede tener compras o listas asociadas.",
                    e
            );
        }
    }

    @Override
    public Cancion buscarPorId(int id) throws PersistenciaException {

        String sql = SELECT_BASE + "WHERE c.id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo buscar la canción.",
                    e
            );
        }
    }

    @Override
    public ArrayList<Cancion> listar() throws PersistenciaException {
        return consultar(SELECT_BASE + "ORDER BY c.id");
    }

    @Override
    public ArrayList<Cancion> buscarPorNombre(String nombre)
            throws PersistenciaException {

        return consultar(
                SELECT_BASE + "WHERE c.nombre LIKE ? ORDER BY c.nombre",
                "%" + nombre + "%"
        );
    }

    @Override
    public ArrayList<Cancion> buscarPorGenero(String genero)
            throws PersistenciaException {

        return consultar(
                SELECT_BASE + "WHERE g.nombre LIKE ? ORDER BY c.nombre",
                "%" + genero + "%"
        );
    }

    @Override
    public ArrayList<Cancion> buscarPorArtista(String artista)
            throws PersistenciaException {

        return consultar(
                SELECT_BASE + "WHERE a.nombre LIKE ? ORDER BY c.nombre",
                "%" + artista + "%"
        );
    }

    private ArrayList<Cancion> consultar(String sql, String... parametros)
            throws PersistenciaException {

        ArrayList<Cancion> canciones = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {
                sentencia.setString(i + 1, parametros[i]);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    canciones.add(mapear(resultado));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron cargar las canciones.",
                    e
            );
        }

        return canciones;
    }

    @Override
    public void incrementarCompra(int id) throws PersistenciaException {

        ejecutarContador(
                "UPDATE cancion SET veces_comprada = veces_comprada + 1 WHERE id = ?",
                id
        );
    }

    @Override
    public void incrementarAgregadaALista(int id) throws PersistenciaException {

        ejecutarContador(
                "UPDATE cancion SET veces_agregada = veces_agregada + 1 WHERE id = ?",
                id
        );
    }

    @Override
    public void decrementarAgregadaALista(int id) throws PersistenciaException {

        ejecutarContador(
                "UPDATE cancion SET veces_agregada = GREATEST(veces_agregada - 1, 0) "
                        + "WHERE id = ?",
                id
        );
    }

    private void ejecutarContador(String sql, int id)
            throws PersistenciaException {

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar el contador de la canción.",
                    e
            );
        }
    }

    private Cancion mapear(ResultSet resultado) throws SQLException {

        int albumId = resultado.getInt("album_id");
        Album album = null;

        if (!resultado.wasNull()) {
            album = new Album(
                    albumId,
                    resultado.getString("album_nombre"),
                    resultado.getString("album_caratula")
            );
        }

        Cancion cancion = new Cancion(
                resultado.getInt("id"),
                resultado.getString("nombre"),
                resultado.getDate("fecha_lanzamiento").toLocalDate(),
                resultado.getDouble("precio"),
                resultado.getString("ruta_audio"),
                new Genero(
                        resultado.getInt("genero_id"),
                        resultado.getString("genero_nombre")
                ),
                new Artista(
                        resultado.getInt("artista_id"),
                        resultado.getString("artista_nombre"),
                        TipoArtista.fromString(resultado.getString("artista_tipo"))
                ),
                new Compositor(
                        resultado.getInt("compositor_id"),
                        resultado.getString("compositor_nombre")
                ),
                album
        );

        cancion.setVecesComprada(resultado.getInt("veces_comprada"));
        cancion.setVecesAgregadaAListas(resultado.getInt("veces_agregada"));

        return cancion;
    }

    private int obtenerOCrearGenero(Connection conexion, String nombre)
            throws SQLException {

        String sqlBuscar = "SELECT id FROM genero WHERE nombre = ?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sqlBuscar)) {

            sentencia.setString(1, nombre);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt("id");
                }
            }
        }

        String sqlInsertar = "INSERT INTO genero (nombre) VALUES (?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(
                sqlInsertar,
                Statement.RETURN_GENERATED_KEYS
        )) {

            sentencia.setString(1, nombre);
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {

                if (llaves.next()) {
                    return llaves.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo crear el género.");
    }

    private int obtenerOCrearArtista(Connection conexion,
                                     String nombre,
                                     TipoArtista tipo)
            throws SQLException {

        String sqlBuscar = "SELECT id FROM artista WHERE nombre = ? AND tipo = ?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sqlBuscar)) {

            sentencia.setString(1, nombre);
            sentencia.setString(2, tipo.name());

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt("id");
                }
            }
        }

        String sqlInsertar = "INSERT INTO artista (nombre, tipo) VALUES (?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(
                sqlInsertar,
                Statement.RETURN_GENERATED_KEYS
        )) {

            sentencia.setString(1, nombre);
            sentencia.setString(2, tipo.name());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {

                if (llaves.next()) {
                    return llaves.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo crear el artista.");
    }

    private int obtenerOCrearCompositor(Connection conexion, String nombre)
            throws SQLException {

        String sqlBuscar = "SELECT id FROM compositor WHERE nombre = ?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sqlBuscar)) {

            sentencia.setString(1, nombre);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt("id");
                }
            }
        }

        String sqlInsertar = "INSERT INTO compositor (nombre) VALUES (?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(
                sqlInsertar,
                Statement.RETURN_GENERATED_KEYS
        )) {

            sentencia.setString(1, nombre);
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {

                if (llaves.next()) {
                    return llaves.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo crear el compositor.");
    }

    private int obtenerOCrearAlbum(Connection conexion, Album album)
            throws SQLException {

        String sqlBuscar = "SELECT id FROM album WHERE nombre = ?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sqlBuscar)) {

            sentencia.setString(1, album.getNombre());

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt("id");
                }
            }
        }

        String sqlInsertar = "INSERT INTO album (nombre, ruta_caratula) VALUES (?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(
                sqlInsertar,
                Statement.RETURN_GENERATED_KEYS
        )) {

            sentencia.setString(1, album.getNombre());
            sentencia.setString(2, album.getRutaCaratula());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {

                if (llaves.next()) {
                    return llaves.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo crear el álbum.");
    }
}
