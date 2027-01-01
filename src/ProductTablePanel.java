import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

/** Product table with live search and low-stock colours. Author: Tsion */
public class ProductTablePanel extends JPanel {

    public static final int LOW_STOCK_LIMIT = 5;
    private static final int ID_COLUMN = 0;
    private static final int STOCK_COLUMN = 3;

    private final ProductDAO productDAO;
    private final JTextField searchField = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Price", "Stock"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // editing is done in the inventory form
        }

        @Override
        public Class<?> getColumnClass(int column) {
            // makes number columns sort as numbers, not as text
            if (column == ID_COLUMN || column == STOCK_COLUMN) return Integer.class;
            if (column == 2) return Double.class;
            return String.class;
        }
    };

    private final JTable table = new JTable(model);

    public ProductTablePanel(ProductDAO productDAO) {
        this.productDAO = productDAO;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.add(new JLabel("Search by name:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);

        LowStockRenderer renderer = new LowStockRenderer();
        table.setDefaultRenderer(String.class, renderer);
        table.setDefaultRenderer(Integer.class, renderer);
        table.setDefaultRenderer(Double.class, renderer);

        add(searchPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // search again every time the text changes
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refresh(); }

            @Override
            public void removeUpdate(DocumentEvent e) { refresh(); }

            @Override
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });

        refresh();
    }

    /** Reloads the table. Call this after every add, update, delete or sale. */
    public void refresh() {
        int selectedId = getSelectedProductId();
        String keyword = searchField.getText().trim();
        try {
            List<Product> products = keyword.isEmpty()
                    ? productDAO.getAllProducts()
                    : productDAO.searchByName(keyword);

            model.setRowCount(0);
            for (Product p : products) {
                model.addRow(new Object[]{
                        p.getId(), p.getName(), p.getPrice(), p.getStockQuantity()});
            }
            selectById(selectedId);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Could not load products: " + e.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** ID of the selected product, or -1 if nothing is selected. */
    public int getSelectedProductId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return -1;
        int modelRow = table.convertRowIndexToModel(viewRow);
        return (Integer) model.getValueAt(modelRow, ID_COLUMN);
    }

    /** Sends the clicked product to another panel, such as the inventory form. */
    public void setSelectionHandler(Consumer<Product> handler) {
        table.getSelectionModel().addListSelectionListener(e -> {
            int id = getSelectedProductId();
            if (!e.getValueIsAdjusting() && id >= 0) {
                Product product = productDAO.getProductById(id);
                if (product != null) handler.accept(product);
            }
        });
    }

    private void selectById(int id) {
        for (int row = 0; row < model.getRowCount(); row++) {
            if ((Integer) model.getValueAt(row, ID_COLUMN) == id) {
                int viewRow = table.convertRowIndexToView(row);
                table.setRowSelectionInterval(viewRow, viewRow);
                return;
            }
        }
    }

    /** Colours the whole row red when stock is below the limit. */
    private class LowStockRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);

            int modelRow = t.convertRowIndexToModel(row);
            int stock = (Integer) model.getValueAt(modelRow, STOCK_COLUMN);

            if (stock < LOW_STOCK_LIMIT) {
                setBackground(isSelected ? new Color(170, 30, 30) : new Color(255, 190, 190));
                setForeground(isSelected ? Color.WHITE : Color.BLACK);
            } else {
                setBackground(isSelected ? t.getSelectionBackground() : t.getBackground());
                setForeground(isSelected ? t.getSelectionForeground() : t.getForeground());
            }

            if (value instanceof Double) {
                setText(String.format("%.2f", (Double) value));
            }
            setHorizontalAlignment(value instanceof Number ? RIGHT : LEFT);
            return this;
        }
    }
}
