
package data;

import java.sql.*;

public class DbConnection {

    private String driver = "com.mysql.cj.jdbc.Driver";

    private String host;
    private String port;
    private String user;
    private String password;
    private String db;

    private Connection conn = null;

    public DbConnection() {

        // registramos el driver JDBC
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("No se encontró el driver MySQL", e);
        }

        // detectamos si estamos utilizando una configuración remota
        String remoteHost = System.getenv("DB_HOST");

        if (remoteHost != null && !remoteHost.isBlank()) {
            // configuración de produccion
            host = remoteHost;
            port = getRequiredEnv("DB_PORT", "3306");
            user = getRequiredEnv("DB_USER", null);
            password = getRequiredEnv("DB_PASSWORD", null);
            db = getRequiredEnv("DB_NAME", null);

        } else {
            // configuración de desarrollo
            host = "localhost";
            port = "3306";
            user = "java";
            password = "himitsu";
            db = "javaMuseoUTN";

        }
    }

    
    
    // metodo auxiliar para obtener una variable de entorno obligatoria
    private String getRequiredEnv(String name, String defaultValue) {

        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            if (defaultValue != null) {
                return defaultValue;
            }
            throw new IllegalStateException( "Falta configurar la variable de entorno: " + name );
        }
        return value;
    }

    
    
    
    // abrir la conexión
    public Connection getConnection() throws SQLException {

        try {
            if (conn == null || conn.isClosed()) {
                String url = "jdbc:mysql://" + host + ":" + port + "/" + db + "?useUnicode=true&characterEncoding=UTF-8";
                conn = DriverManager.getConnection(url, user, password);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al conectar con MySQL:");
            e.printStackTrace();
            throw e;
        }
        return conn;
    }

    
    
    // liberar la conexión
    public void releaseConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
            
        } catch (SQLException e) {
            System.err.println("Error al cerrar la conexión MySQL:");
            e.printStackTrace();
        }
    }
}
