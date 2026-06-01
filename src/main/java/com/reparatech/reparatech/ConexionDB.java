package com.reparatech.reparatech;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gestiona la conexion a SQL Server.
 * Se leen desde el archivo "db.properties" en el classpath.
 *
 * Para usar localmente:
 *   1. Copia "db.properties" a src/main/resources/
 *   2. Agrega "db.properties" a tu .gitignore
 */
public class ConexionDB {

    private static Properties config;

    static {
        config = new Properties();
        // Busca el archivo primero en el directorio de trabajo, luego en el classpath
        try (InputStream is = ConexionDB.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (is != null) {
                config.load(is);
            } else {
                System.err.println("[ConexionDB] ADVERTENCIA: db.properties no encontrado en classpath.");
            }
        } catch (IOException e) {
            System.err.println("[ConexionDB] Error al leer db.properties: " + e.getMessage());
        }
    }

    public static Connection obtenerConexion() {
        String server = config.getProperty("db.server", "localhost");
        String port   = config.getProperty("db.port",   "1433");
        String dbName = config.getProperty("db.name",   "ReparaTechDB");
        String user   = config.getProperty("db.user");
        String pass   = config.getProperty("db.password");
        String encrypt    = config.getProperty("db.encrypt",   "true");
        String trustCert  = config.getProperty("db.trustCert", "true");

        if (user == null || pass == null) {
            System.err.println("[ConexionDB] ERROR: db.user o db.password no configurados en db.properties");
            return null;
        }

        String url = "jdbc:sqlserver://" + server + ":" + port + ";"
                + "databaseName=" + dbName + ";"
                + "user=" + user + ";"
                + "password=" + pass + ";"
                + "encrypt=" + encrypt + ";"
                + "trustServerCertificate=" + trustCert + ";";

        try {
            Connection con = DriverManager.getConnection(url);
            return con;
        } catch (SQLException e) {
            System.err.println("[ConexionDB] Error de conexion: " + e.getMessage());
            return null;
        }
    }
}