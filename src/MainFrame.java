import java.awt.*;
import javax.swing.*;

/** Main window: menu bar that switches between the two screens. */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);
    private final JLabel title = new JLabel();

    public MainFrame() {
        super("Retail Inventory & POS System");
        ProductDAO dao = new ProductDAO();

        ProductTablePanel table = new ProductTablePanel(dao);
        CheckoutPanel checkout = new CheckoutPanel(dao::getAllProducts, items -> {
            new SaleHandler().checkout(items);   // save sale, warn, make receipt
            table.refresh();
        });
        InventoryPanel form = new InventoryPanel(dao, table::refresh);
        table.setSelectionHandler(form::fillForm);   // clicked row fills the form

        JPanel inventory = new JPanel(new BorderLayout(10, 0));
        inventory.add(form, BorderLayout.WEST);
        inventory.add(table, BorderLayout.CENTER);

        screens.add(inventory, "inventory");
        screens.add(checkout, "checkout");

        title.setFont(UIStyle.TITLE);
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setBackground(UIStyle.PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JMenu menu = new JMenu("Menu");
        menu.setMnemonic('M');
        menu.add(item("Inventory Management", () -> {
            table.refresh();
            show("inventory", "Inventory Management");
        }));
        menu.add(item("Checkout POS", () -> {
            checkout.refreshProducts();
            show("checkout", "Checkout POS");
        }));
        menu.addSeparator();
        menu.add(item("Exit", this::dispose));
        JMenuBar bar = new JMenuBar();
        bar.add(menu);
        setJMenuBar(bar);

        add(title, BorderLayout.NORTH);
        add(screens, BorderLayout.CENTER);
        show("inventory", "Inventory Management");

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(950, 560);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
    }

    private JMenuItem item(String text, Runnable action) {
        JMenuItem i = new JMenuItem(text);
        i.addActionListener(e -> action.run());
        return i;
    }

    private void show(String card, String heading) {
        cards.show(screens, card);
        title.setText(heading);
    }

    public static void main(String[] args) {
        DatabaseManager.createTable();   // creates the table on first run
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Could not set look and feel: " + e.getMessage());
            }
            new MainFrame().setVisible(true);
        });
    }
}
