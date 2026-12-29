import javax.swing.*;
import java.util.List;

public class CheckoutTest {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            List<Product> samples = List.of(
                    new Product(1, "Notebook", 45.0, 20),
                    new Product(2, "Pen", 15.0, 4));

            JFrame frame = new JFrame("Checkout test");
            frame.add(new CheckoutPanel(() -> samples,
                    items -> System.out.println("Items sold: " + items.size())));
            frame.setSize(750, 450);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}