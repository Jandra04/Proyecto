package cr.ac.ucenfotec.accesodatos;

import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Conexión JDBC a MySQL/MariaDB.
 * Lee config/config.properties y permite sobreescribir con propiedades del sistema.
 */
public class ConexionBD {

    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3306/musica_app"
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static final String USUARIO_POR_DEFECTO = "root";
    private static final String CONTRASENIA_POR_DEFECTO = "";

    private static final String RUTA_CONFIG = "config/config.properties";

    private ConexionBD() {
    }

    public static Connection getConnection() throws PersistenciaException {

        Properties propiedades = cargarPropiedades();

        String url = System.getProperty(
                "db.url",
                propiedades.getProperty("db.url", URL_POR_DEFECTO)
        );

        String usuario = System.getProperty(
                "db.user",
                propiedades.getProperty("db.user", USUARIO_POR_DEFECTO)
        );

        String contrasenia = System.getProperty(
                "db.password",
                propiedades.getProperty("db.password", CONTRASENIA_POR_DEFECTO)
        );

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(
                    url,
                    usuario,
                    contrasenia
            );

        } catch (ClassNotFoundException e) {

            throw new PersistenciaException(
                    "No se encontró el driver de MySQL. "
                            + "Agregue lib/mysql-connector-j-9.5.0.jar al proyecto.",
                    e
            );

        } catch (SQLException e) {

            throw new PersistenciaException(
                    "No se pudo conectar a la base de datos: " + e.getMessage(),
                    e
            );
        }
    }

    private static Properties cargarPropiedades() {

        Properties propiedades = new Properties();
        File archivo = new File(RUTA_CONFIG);

        if (!archivo.exists()) {
            return propiedades;
        }

        try (FileInputStream entrada = new FileInputStream(archivo)) {
            propiedades.load(entrada);
        } catch (IOException e) {
            // Se usan los valores por defecto.
        }

        return propiedades;
    }
}
