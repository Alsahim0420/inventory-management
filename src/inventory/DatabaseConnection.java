package inventory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC connection to SQL database. Used by all panels for CRUD operations.
 * Configure URL, user and password for your database.
 */
public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/inventario";
    private static final String USER = "root";
    private static final String PASSWORD = "12345678";  // Cambia por la contraseña de tu MySQL

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-j to classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
