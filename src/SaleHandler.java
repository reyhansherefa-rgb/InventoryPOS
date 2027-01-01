import javax.swing.JOptionPane;
import java.io.File;
import java.util.List;

/** Runs when Checkout is clicked: saves the sale, warns on low stock, makes the PDF. */
public class SaleHandler implements CheckoutPanel.CheckoutHandler {

    @Override
    public void checkout(List<CartItem> items) throws Exception {
        // If saving fails, the error goes to CheckoutPanel, which shows it
        List<String> lowStock = new CheckoutService().checkout(items);

        if (!lowStock.isEmpty()) {
            JOptionPane.showMessageDialog(null, String.join("\n", lowStock),
                    "Low stock", JOptionPane.WARNING_MESSAGE);
        }

        // The sale is already saved, so a PDF problem must not count as a failed sale
        try {
            File file = new File("receipt_" + System.currentTimeMillis() + ".pdf");
            new ReceiptExporter().export(items, file);
            JOptionPane.showMessageDialog(null, "Receipt saved:\n" + file.getAbsolutePath());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Sale saved, but the PDF failed: " + e.getMessage());
        }
    }
}
