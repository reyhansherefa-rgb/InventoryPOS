import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public void addProduct(Product product) {
        String sql = "INSERT INTO products (name, price, stock_quantity) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, product.getName());
            statement.setDouble(2, product.getPrice());
            statement.setInt(3, product.getStockQuantity());
            statement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Could not add the product: " + e.getMessage());
        }
    }
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {

            while (rows.next()) {
                products.add(new Product(
                        rows.getInt("id"),
                        rows.getString("name"),
                        rows.getDouble("price"),
                        rows.getInt("stock_quantity")));
            }

        } catch (SQLException e) {
            System.out.println("Could not read the products: " + e.getMessage());
        }
        return products;
    }
    public void updateProduct(Product product) {
        String sql = "UPDATE products SET name = ?, price = ?, stock_quantity = ? WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, product.getName());
            statement.setDouble(2, product.getPrice());
            statement.setInt(3, product.getStockQuantity());
            statement.setInt(4, product.getId());
            statement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Could not update the product: " + e.getMessage());
        }
    }
    public void deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Could not delete the product: " + e.getMessage());
        }
    }
    public List<Product> searchByName(String text) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE name LIKE ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, "%" + text + "%");

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    products.add(new Product(
                            rows.getInt("id"),
                            rows.getString("name"),
                            rows.getDouble("price"),
                            rows.getInt("stock_quantity")));
                }
            }

        } catch (SQLException e) {
            System.out.println("Could not search: " + e.getMessage());
        }
        return products;
    }
    public Product getProductById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) {
                    return new Product(
                            rows.getInt("id"),
                            rows.getString("name"),
                            rows.getDouble("price"),
                            rows.getInt("stock_quantity"));
                }
            }

        } catch (SQLException e) {
            System.out.println("Could not find the product: " + e.getMessage());
        }
        return null;
    }
}
