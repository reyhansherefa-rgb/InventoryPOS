import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:shop.db");
    }

    public static void createTable() {
        try (Connection conn = getConnection();
             Statement statement = conn.createStatement()) {

            statement.execute("CREATE TABLE IF NOT EXISTS products ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "name TEXT, "
                    + "price REAL, "
                    + "stock_quantity INTEGER)");

        } catch (SQLException e) {
            System.out.println("Could not create the table: " + e.getMessage());
        }
    }
}
