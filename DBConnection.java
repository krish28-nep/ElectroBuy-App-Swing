import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/electrobuydb";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "password";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        // Creates a fresh JDBC connection whenever the application needs database access.
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
