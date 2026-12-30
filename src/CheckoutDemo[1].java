import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Opens the Checkout screen with the real database, for testing. */
public class CheckoutDemo {
    public static void main(String[] args) {
        DatabaseManager.createTable();
        ProductDAO dao = new ProductDAO();
        if (dao.getAllProducts().isEmpty()) {
            dao.addProduct(new Product(0, "Bread", 20, 8));
            dao.addProduct(new Product(0, "Milk", 60, 10));
        }
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Checkout");
            frame.add(new CheckoutPanel(dao::getAllProducts, new SaleHandler()));
            frame.setSize(750, 450);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
