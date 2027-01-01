import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

/** Form for adding, editing and deleting products. */
public class InventoryPanel extends JPanel {
    final JTextField nameField = new JTextField(16);
    final JTextField priceField = new JTextField(16);
    final JTextField stockField = new JTextField(16);
    final JButton addButton = UIStyle.button("Add product", UIStyle.PRIMARY);
    private final JButton updateButton = UIStyle.button("Save changes", UIStyle.PRIMARY);
    private final JButton deleteButton = UIStyle.button("Delete product", UIStyle.DANGER);
    private final JButton clearButton = UIStyle.button("Clear form", UIStyle.NEUTRAL);
    private final JLabel status = new JLabel(" ");

    private final ProductDAO dao;
    private final Runnable onChange;
    private int selectedId = -1;   // -1 means no product is selected

    public InventoryPanel(ProductDAO dao, Runnable onChange) {
        this.dao = dao;
        this.onChange = onChange;
        setLayout(new GridBagLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 0, 3, 0);
        addField("Product name", nameField, c);
        addField("Price", priceField, c);
        addField("Stock quantity", stockField, c);
        for (JComponent part : new JComponent[] {addButton, updateButton, deleteButton, clearButton, status}) {
            add(part, c);
        }

        // Event handling: each button is an event source with its own listener
        addButton.addActionListener(e -> save(false));
        updateButton.addActionListener(e -> save(true));
        deleteButton.addActionListener(e -> delete());
        clearButton.addActionListener(e -> clearForm());
        clearForm();
    }

    private void addField(String text, JTextField field, GridBagConstraints c) {
        JLabel label = new JLabel(text);
        label.setFont(UIStyle.TEXT);
        label.setLabelFor(field);
        field.setFont(UIStyle.TEXT);
        add(label, c);
        add(field, c);
    }

    /** Called when a row is clicked in the product table. */
    public void fillForm(Product p) {
        selectedId = p.getId();
        nameField.setText(p.getName());
        priceField.setText(String.valueOf(p.getPrice()));
        stockField.setText(String.valueOf(p.getStockQuantity()));
        updateButton.setEnabled(true);
        deleteButton.setEnabled(true);
        status.setText("Selected: " + p.getName());
    }

    private void clearForm() {
        selectedId = -1;
        nameField.setText("");
        priceField.setText("");
        stockField.setText("");
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        status.setText(" ");
        nameField.requestFocusInWindow();
    }

    private void save(boolean update) {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            warn("Enter a product name.");
            return;
        }
        double price;
        int stock;
        try {
            price = Double.parseDouble(priceField.getText().trim());
            stock = Integer.parseInt(stockField.getText().trim());
        } catch (NumberFormatException ex) {
            warn("Price must be a number and stock must be a whole number.");
            return;
        }
        if (!Double.isFinite(price) || price < 0 || stock < 0) {
            warn("Price and stock cannot be negative or invalid.");
            return;
        }
        try {
            if (update) {
                dao.updateProduct(new Product(selectedId, name, price, stock));
            } else {
                dao.addProduct(new Product(0, name, price, stock));
            }
            finish(update ? "Changes saved." : "Product added.");
        } catch (SQLException ex) {
            warn("Could not save the product: " + ex.getMessage());
        }
    }

    private void delete() {
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + nameField.getText() + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.deleteProduct(selectedId);
            finish("Product deleted.");
        } catch (SQLException ex) {
            warn("Could not delete the product: " + ex.getMessage());
        }
    }

    private void finish(String message) {
        clearForm();
        onChange.run();          // refresh the table immediately
        status.setText(message);
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Check your input", JOptionPane.WARNING_MESSAGE);
    }
}
