package co.edu.sena.inventario.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Administra la conexión JDBC a la base de datos.
 * Lee los parámetros desde el archivo {@code db.properties}.
 */
public final class ConexionBD {

    private static final String ARCHIVO_PROPIEDADES = "db.properties";
    private static final Properties PROPIEDADES = cargarPropiedades();

    private ConexionBD() {
    }

    private static Properties cargarPropiedades() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getClassLoader()
                .getResourceAsStream(ARCHIVO_PROPIEDADES)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró " + ARCHIVO_PROPIEDADES);
            }
            propiedades.load(entrada);
        } catch (IOException e) {
            throw new IllegalStateException("Error leyendo " + ARCHIVO_PROPIEDADES, e);
        }
        return propiedades;
    }

    /**
     * Abre una nueva conexión. Quien la solicita debe cerrarla (try-with-resources).
     *
     * @return conexión activa a la base de datos
     * @throws SQLException si no es posible conectarse
     */
    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName(PROPIEDADES.getProperty("db.driver"));
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver JDBC no encontrado en el classpath", e);
        }
        return DriverManager.getConnection(
                PROPIEDADES.getProperty("db.url"),
                PROPIEDADES.getProperty("db.user"),
                PROPIEDADES.getProperty("db.password"));
    }
}
