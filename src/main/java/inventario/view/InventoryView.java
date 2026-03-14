package inventario.view;

import inventario.dao.CategoryDAO;
import inventario.dao.ProductDAO;
import inventario.dao.ProductTypeDAO;
import inventario.dao.VendorDAO;
import inventario.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Main Swing UI - Inventory Management System.
 * MVC: this is the View; uses DAOs for data.
 */
public class InventoryView extends JFrame {
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final VendorDAO vendorDAO = new VendorDAO();
    private final ProductTypeDAO productTypeDAO = new ProductTypeDAO();

    private JTextField serialNumberField;
    private JComboBox<ProductType> productTypeCombo;
    private JComboBox<Category> categoryCombo;
    private JComboBox<Vendor> vendorCombo;
    private JComboBox<String> statusCombo;
    private JTable table;
    private DefaultTableModel tableModel;

    private static final String[] STATUS_OPTIONS = { "Available", "Assigned", "Maintenance", "Retired", "" };

    public InventoryView() {
        setTitle("Inventory Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        main.add(buildFormPanel(), BorderLayout.NORTH);
        main.add(buildTablePanel(), BorderLayout.CENTER);
        main.add(buildButtonPanel(), BorderLayout.SOUTH);

        setContentPane(main);
        loadComboBoxes();
    }

    private JPanel buildFormPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        p.setBorder(BorderFactory.createTitledBorder("Product"));

        p.add(new JLabel("Serial Number:"));
        serialNumberField = new JTextField(15);
        p.add(serialNumberField);

        p.add(new JLabel("Product Type:"));
        productTypeCombo = new JComboBox<>();
        productTypeCombo.setPreferredSize(new Dimension(150, 25));
        p.add(productTypeCombo);

        p.add(new JLabel("Category:"));
        categoryCombo = new JComboBox<>();
        categoryCombo.setPreferredSize(new Dimension(150, 25));
        p.add(categoryCombo);

        p.add(new JLabel("Vendor:"));
        vendorCombo = new JComboBox<>();
        vendorCombo.setPreferredSize(new Dimension(150, 25));
        p.add(vendorCombo);

        p.add(new JLabel("Status:"));
        statusCombo = new JComboBox<>(STATUS_OPTIONS);
        statusCombo.setPreferredSize(new Dimension(120, 25));
        p.add(statusCombo);

        return p;
    }

    private JPanel buildTablePanel() {
        String[] columns = { "ID", "Serial Number", "Product Type", "Category", "Vendor", "Status" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Products"));
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildButtonPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        JButton saveBtn = new JButton("Save Product");
        saveBtn.addActionListener(e -> saveProduct());

        JButton clearBtn = new JButton("Clear Form");
        clearBtn.addActionListener(e -> clearForm());

        JButton loadBtn = new JButton("Load Products");
        loadBtn.addActionListener(e -> loadProducts());

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.addActionListener(e -> deleteSelected());

        p.add(saveBtn);
        p.add(clearBtn);
        p.add(loadBtn);
        p.add(deleteBtn);
        return p;
    }

    private void loadComboBoxes() {
        try {
            List<ProductType> types = productTypeDAO.getAllProductTypes();
            productTypeCombo.removeAllItems();
            productTypeCombo.addItem(new ProductType(0, "-- Select --"));
            for (ProductType pt : types) productTypeCombo.addItem(pt);

            List<Category> categories = categoryDAO.getAllCategories();
            categoryCombo.removeAllItems();
            categoryCombo.addItem(new Category(0, "-- Select --"));
            for (Category c : categories) categoryCombo.addItem(c);

            List<Vendor> vendors = vendorDAO.getAllVendors();
            vendorCombo.removeAllItems();
            vendorCombo.addItem(new Vendor(0, "-- Select --", "", ""));
            for (Vendor v : vendors) vendorCombo.addItem(v);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading combos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveProduct() {
        String serial = serialNumberField.getText() != null ? serialNumberField.getText().trim() : "";
        if (serial.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Serial Number.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ProductType pt = (ProductType) productTypeCombo.getSelectedItem();
        Category cat = (Category) categoryCombo.getSelectedItem();
        Vendor ven = (Vendor) vendorCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();
        if (status == null) status = "";

        int typeId = pt != null ? pt.getId() : 0;
        int catId = cat != null ? cat.getId() : 0;
        int venId = ven != null ? ven.getId() : 0;

        Product p = new Product();
        p.setSerialNumber(serial);
        p.setProductTypeId(typeId);
        p.setCategoryId(catId);
        p.setVendorId(venId);
        p.setPurchaseId(0);
        p.setStatusType(status);

        try {
            productDAO.insertProduct(p);
            JOptionPane.showMessageDialog(this, "Product saved.");
            clearForm();
            loadProducts();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error saving: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        serialNumberField.setText("");
        productTypeCombo.setSelectedIndex(0);
        categoryCombo.setSelectedIndex(0);
        vendorCombo.setSelectedIndex(0);
        statusCombo.setSelectedItem("");
    }

    private void loadProducts() {
        try {
            List<ProductRow> rows = productDAO.getAllProducts();
            tableModel.setRowCount(0);
            for (ProductRow r : rows) {
                tableModel.addRow(new Object[]{
                        r.getId(),
                        r.getSerialNumber(),
                        r.getProductTypeName(),
                        r.getCategoryName(),
                        r.getVendorName(),
                        r.getStatusType()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete product ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        try {
            productDAO.deleteProduct(id);
            loadProducts();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            InventoryView frame = new InventoryView();
            frame.setVisible(true);
        });
    }
}
