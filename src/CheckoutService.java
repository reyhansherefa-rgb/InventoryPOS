import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Saves a sale to the database: either every item is saved or none. */
public class CheckoutService {
    private static final int LOW_STOCK_LIMIT = 5;

    /** Returns a warning line for each sold product now below the limit. */
    public List<String> checkout(List<CartItem> cart) throws SQLException {
        if (cart == null || cart.isEmpty()) {
            throw new SQLException("The cart is empty.");
        }
        // "stock_quantity >= ?" stops the stock from ever going negative
        String sql = "UPDATE products SET stock_quantity = stock_quantity - ? "
                   + "WHERE id = ? AND stock_quantity >= ?";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false); // start the transaction
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    for (CartItem item : cart) {
                        if (item.getQuantity() <= 0) {
                            throw new SQLException("Quantity must be above zero.");
                        }
                        ps.setInt(1, item.getQuantity());
                        ps.setInt(2, item.getProductId());
                        ps.setInt(3, item.getQuantity());
                        if (ps.executeUpdate() != 1) {
                            throw new SQLException("Not enough stock for "
                                    + item.getName());
                        }
                    }
                }
                List<String> warnings = findLowStock(conn, cart);
                conn.commit(); // keep all changes
                return warnings;
            } catch (SQLException | RuntimeException e) {
                conn.rollback(); // undo all changes
                throw e;
            }
        }
    }

    private List<String> findLowStock(Connection conn, List<CartItem> cart) throws SQLException {
        Set<Integer> ids = new LinkedHashSet<>(); // each product only once
        for (CartItem item : cart) {
            ids.add(item.getProductId());
        }
        List<String> warnings = new ArrayList<>();
        String sql = "SELECT name, stock_quantity FROM products WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int id : ids) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt("stock_quantity") < LOW_STOCK_LIMIT) {
                        warnings.add(rs.getString("name") + ": only "
                                + rs.getInt("stock_quantity") + " left");
                    }
                }
            }
        }
        return warnings;
    }
}
