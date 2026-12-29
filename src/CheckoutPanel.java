import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CheckoutPanel extends JPanel {

    // Connects this screen to the database code
    public interface ProductSource {
        List<Product> load() throws Exception;
    }

    public interface CheckoutHandler {
        void checkout(List<CartItem> items) throws Exception;
    }

    private final ProductSource productSource;
    private final CheckoutHandler checkoutHandler;
    private final List<CartItem> cart = new ArrayList<>();

    private final JComboBox<Product> productBox = new JComboBox<>();
    private final JTextField quantityField = new JTextField("1", 6);
    private final JLabel totalLabel = new JLabel("Total: 0.00");

    private final DefaultTableModel cartModel = new DefaultTableModel(
            new String[]{"Product", "Price", "Quantity", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable cartTable = new JTable(cartModel);

    public CheckoutPanel(ProductSource productSource, CheckoutHandler checkoutHandler) {
        this.productSource = productSource;
        this.checkoutHandler = checkoutHandler;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        productBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                if (value instanceof Product) {
                    Product p = (Product) value;
                    setText(String.format("%s - %.2f (%d in stock)",
                            p.getName(), p.getPrice(), p.getStockQuantity()));
                }
                return this;
            }
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add to cart");
        top.add(new JLabel("Product:"));
        top.add(productBox);
        top.add(new JLabel("Quantity:"));
        top.add(quantityField);
        top.add(addButton);

        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.getTableHeader().setReorderingAllowed(false);

        JButton removeButton = new JButton("Remove item");
        JButton checkoutButton = new JButton("Checkout");
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 18f));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(removeButton);
        buttons.add(checkoutButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(totalLabel, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(cartTable), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addToCart());
        quantityField.addActionListener(e -> addToCart());
        removeButton.addActionListener(e -> removeSelected());
        checkoutButton.addActionListener(e -> checkout());

        refreshProducts();
    }

    // Call this whenever the Checkout screen is opened
    public void refreshProducts() {
        try {
            List<Product> products = productSource.load();
            productBox.removeAllItems();
            for (Product p : products) {
                productBox.addItem(p);
            }
        } catch (Exception ex) {
            showError("Could not load products: " + ex.getMessage());
        }
    }

    private void addToCart() {
        Product product = (Product) productBox.getSelectedItem();
        if (product == null) {
            showError("Select a product first.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Quantity must be a whole number.");
            return;
        }
        if (quantity <= 0) {
            showError("Quantity must be greater than zero.");
            return;
        }

        CartItem existing = findInCart(product.getId());
        int inCart = existing == null ? 0 : existing.getQuantity();
        int available = product.getStockQuantity() - inCart;
        if (quantity > available) {
            showError("Only " + Math.max(available, 0) + " more available.");
            return;
        }

        if (existing == null) {
            cart.add(new CartItem(product.getId(), product.getName(),
                    product.getPrice(), quantity));
        } else {
            existing.addQuantity(quantity);
        }
        quantityField.setText("1");
        updateCartTable();
    }

    private CartItem findInCart(int productId) {
        for (CartItem item : cart) {
            if (item.getProductId() == productId) {
                return item;
            }
        }
        return null;
    }

    private void removeSelected() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            showError("Select a cart item to remove.");
            return;
        }
        cart.remove(row);
        updateCartTable();
    }

    private void updateCartTable() {
        cartModel.setRowCount(0);
        double total = 0;
        for (CartItem item : cart) {
            cartModel.addRow(new Object[]{
                    item.getName(),
                    String.format("%.2f", item.getPrice()),
                    item.getQuantity(),
                    String.format("%.2f", item.getSubtotal())
            });
            total += item.getSubtotal();
        }
        totalLabel.setText(String.format("Total: %.2f", total));
    }

    private void checkout() {
        if (cart.isEmpty()) {
            showError("The cart is empty.");
            return;
        }
        try {
            // Stock may have changed since the items were added
            List<Product> latest = productSource.load();
            for (CartItem item : cart) {
                boolean enough = latest.stream().anyMatch(p ->
                        p.getId() == item.getProductId()
                                && p.getStockQuantity() >= item.getQuantity());
                if (!enough) {
                    showError("Not enough stock for " + item.getName()
                            + ". Remove it and add it again.");
                    refreshProducts();
                    return;
                }
            }

            checkoutHandler.checkout(new ArrayList<>(cart));

            cart.clear();
            updateCartTable();
            refreshProducts();
            JOptionPane.showMessageDialog(this, "Sale completed.");
        } catch (Exception ex) {
            showError("Checkout failed: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Checkout",
                JOptionPane.WARNING_MESSAGE);
    }
}