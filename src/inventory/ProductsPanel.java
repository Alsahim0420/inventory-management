package inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Products Management: formulario y tabla de productos.
 */
public class ProductsPanel extends JPanel {
    private JTextField serialNumberField;
    private JComboBox<ComboItem> productTypeCombo;
    private JComboBox<ComboItem> categoryCombo;
    private JComboBox<ComboItem> vendorCombo;
    private JTextField purchaseIdField;
    private JComboBox<String> statusCombo;
    private JTable productsTable;
    private DefaultTableModel tableModel;
    private JLabel totalStockLabel;
    private JLabel showingLabel;

    private static class ComboItem {
        final int id;
        final String label;
        ComboItem(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    public ProductsPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(AppColors.BACKGROUND);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        // --- Título, botón modal y descripción ---
        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setBackground(AppColors.BACKGROUND);
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleRow.setBackground(AppColors.BACKGROUND);
        JLabel title = new JLabel("Gestión de productos");
        title.setFont(UIHelper.FONT_TITLE);
        title.setForeground(AppColors.TEXT);
        JButton openModalBtn = UIHelper.primaryButton("Crear producto");
        openModalBtn.addActionListener(e -> openCreateProductModal());
        titleRow.add(title);
        titleRow.add(openModalBtn);
        header.add(titleRow, BorderLayout.NORTH);
        JLabel subtitle = new JLabel("Registra nuevos productos o gestiona el inventario. Los cambios se sincronizan con la base de datos.");
        subtitle.setFont(UIHelper.FONT_SUBTITLE);
        subtitle.setForeground(AppColors.TEXT_MUTED);
        header.add(subtitle, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        JPanel main = new JPanel(new BorderLayout(0, 20));
        main.setBackground(AppColors.BACKGROUND);

        // --- Tarjeta Total Stock ---
        totalStockLabel = new JLabel("0");
        totalStockLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        totalStockLabel.setForeground(AppColors.PRIMARY);
        JPanel stockCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        stockCard.setBackground(AppColors.CARD_BG);
        stockCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
                new EmptyBorder(16, 20, 16, 24)
        ));
        JLabel stockTitle = new JLabel("TOTAL STOCK");
        stockTitle.setFont(UIHelper.FONT_SMALL);
        stockTitle.setForeground(AppColors.TEXT_MUTED);
        JPanel stockContent = new JPanel(new BorderLayout(0, 4));
        stockContent.setBackground(AppColors.CARD_BG);
        stockContent.add(stockTitle, BorderLayout.NORTH);
        stockContent.add(totalStockLabel, BorderLayout.CENTER);
        stockCard.add(stockContent);
        main.add(stockCard, BorderLayout.NORTH);

        // --- Formulario "Register New Product" ---
        JPanel formCard = new JPanel(new BorderLayout(0, 16));
        formCard.setBackground(AppColors.CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel formTitleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        formTitleRow.setBackground(AppColors.CARD_BG);
        JLabel formTitle = new JLabel("Agregar producto");
        formTitle.setFont(UIHelper.FONT_SECTION);
        formTitle.setForeground(AppColors.TEXT);
        JLabel formHint = new JLabel("  — Número de serie y estado son obligatorios.");
        formHint.setFont(UIHelper.FONT_SMALL);
        formHint.setForeground(AppColors.TEXT_MUTED);
        formTitleRow.add(formTitle);
        formTitleRow.add(formHint);
        formCard.add(formTitleRow, BorderLayout.NORTH);

        JPanel formGrid = new JPanel(new GridLayout(2, 3, 16, 16));
        formGrid.setBackground(AppColors.CARD_BG);

        serialNumberField = addFormRow(formGrid, "Número de serie *", "ej. SN-90210");
        productTypeCombo = new JComboBox<>();
        productTypeCombo.addItem(new ComboItem(0, "Seleccionar tipo"));
        addFormRow(formGrid, "Tipo de producto", productTypeCombo);
        categoryCombo = new JComboBox<>();
        categoryCombo.addItem(new ComboItem(0, "Seleccionar categoría"));
        addFormRow(formGrid, "Categoría", categoryCombo);
        vendorCombo = new JComboBox<>();
        vendorCombo.addItem(new ComboItem(0, "Seleccionar proveedor"));
        addFormRow(formGrid, "Proveedor", vendorCombo);
        purchaseIdField = addFormRow(formGrid, "ID compra (opcional)", "ej. PO-001");
        statusCombo = new JComboBox<>(new String[] { "Disponible", "Asignado", "Mantenimiento" });
        addFormRow(formGrid, "Estado *", statusCombo);

        formCard.add(formGrid, BorderLayout.CENTER);

        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        formButtons.setBackground(AppColors.CARD_BG);
        JButton clearBtn = UIHelper.secondaryButton("Limpiar");
        clearBtn.addActionListener(e -> clearForm());
        JButton saveBtn = UIHelper.primaryButton("Agregar producto");
        saveBtn.addActionListener(e -> saveProduct());
        formButtons.add(clearBtn);
        formButtons.add(saveBtn);
        formCard.add(formButtons, BorderLayout.SOUTH);

        main.add(formCard, BorderLayout.CENTER);

        // --- Tabla de productos ---
        JPanel tableSection = new JPanel(new BorderLayout(0, 12));
        tableSection.setBackground(AppColors.BACKGROUND);

        JPanel tableToolbar = new JPanel(new BorderLayout(8, 8));
        tableToolbar.setBackground(AppColors.BACKGROUND);
        showingLabel = new JLabel("0 unidades");
        showingLabel.setFont(UIHelper.FONT_SMALL);
        showingLabel.setForeground(AppColors.TEXT_MUTED);
        tableToolbar.add(showingLabel, BorderLayout.WEST);
        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightButtons.setBackground(AppColors.BACKGROUND);
        JButton crearProductoBtn = UIHelper.primaryButton("Crear producto");
        crearProductoBtn.setOpaque(true);
        crearProductoBtn.setContentAreaFilled(true);
        crearProductoBtn.setBackground(AppColors.PRIMARY);
        crearProductoBtn.setForeground(Color.WHITE);
        crearProductoBtn.addActionListener(e -> openCreateProductModal());
        JButton refreshBtn = UIHelper.secondaryButton("Actualizar");
        refreshBtn.addActionListener(e -> loadProducts());
        JButton deleteBtn = UIHelper.secondaryButton("Eliminar seleccionado");
        deleteBtn.addActionListener(e -> deleteSelected());
        rightButtons.add(crearProductoBtn);
        rightButtons.add(refreshBtn);
        rightButtons.add(deleteBtn);
        tableToolbar.add(rightButtons, BorderLayout.EAST);
        tableSection.add(tableToolbar, BorderLayout.NORTH);

        String[] columns = { "ID", "N.º de serie", "Tipo", "Categoría", "Proveedor", "Estado" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        productsTable = new JTable(tableModel);
        productsTable.setRowHeight(36);
        productsTable.setShowGrid(true);
        productsTable.setGridColor(AppColors.BORDER_LIGHT);
        productsTable.getTableHeader().setFont(UIHelper.FONT_LABEL);
        productsTable.getTableHeader().setBackground(AppColors.BORDER_LIGHT);
        productsTable.getTableHeader().setForeground(AppColors.TEXT_MUTED);
        productsTable.setBackground(AppColors.PANEL_BG);
        productsTable.setSelectionBackground(new Color(0xEB, 0xF4, 0xFF));
        productsTable.setSelectionForeground(AppColors.TEXT);
        productsTable.setFont(UIHelper.FONT_LABEL);
        productsTable.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        JScrollPane scroll = new JScrollPane(productsTable);
        scroll.setBorder(BorderFactory.createLineBorder(AppColors.BORDER_LIGHT));
        scroll.getViewport().setBackground(AppColors.PANEL_BG);
        tableSection.add(scroll, BorderLayout.CENTER);

        main.add(tableSection, BorderLayout.SOUTH);

        add(main, BorderLayout.CENTER);

        loadCombos();
        loadProducts();
    }

    private JTextField addFormRow(JPanel parent, String labelText, String placeholder) {
        JPanel col = new JPanel(new BorderLayout(0, 6));
        col.setBackground(AppColors.CARD_BG);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UIHelper.FONT_SMALL);
        lbl.setForeground(AppColors.TEXT_MUTED);
        JTextField tf = new JTextField(20);
        if (placeholder != null && !placeholder.isEmpty()) {
            tf.setToolTipText(placeholder);
        }
        tf.setFont(UIHelper.FONT_LABEL);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER),
                new EmptyBorder(8, 10, 8, 10)
        ));
        col.add(lbl, BorderLayout.NORTH);
        col.add(tf, BorderLayout.CENTER);
        parent.add(col);
        return tf;
    }

    private void addFormRow(JPanel parent, String labelText, JComboBox<?> combo) {
        JPanel col = new JPanel(new BorderLayout(0, 6));
        col.setBackground(AppColors.CARD_BG);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UIHelper.FONT_SMALL);
        lbl.setForeground(AppColors.TEXT_MUTED);
        combo.setFont(UIHelper.FONT_LABEL);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER),
                new EmptyBorder(4, 8, 4, 8)
        ));
        col.add(lbl, BorderLayout.NORTH);
        col.add(combo, BorderLayout.CENTER);
        parent.add(col);
    }

    private void loadCombos() {
        try {
            productTypeCombo.removeAllItems();
            productTypeCombo.addItem(new ComboItem(0, "Seleccionar tipo"));
            for (Map<String, Object> r : DataService.getProductTypes())
                productTypeCombo.addItem(new ComboItem(intVal(r.get("id")), str(r.get("name"))));

            categoryCombo.removeAllItems();
            categoryCombo.addItem(new ComboItem(0, "Seleccionar categoría"));
            for (Map<String, Object> r : DataService.getCategories())
                categoryCombo.addItem(new ComboItem(intVal(r.get("id")), str(r.get("name"))));

            vendorCombo.removeAllItems();
            vendorCombo.addItem(new ComboItem(0, "Seleccionar proveedor"));
            for (Map<String, Object> r : DataService.getVendors())
                vendorCombo.addItem(new ComboItem(intVal(r.get("id")), str(r.get("name"))));
        } catch (Exception e) {
            showError("Error al cargar listas: " + e.getMessage());
        }
    }

    private void loadProducts() {
        tableModel.setRowCount(0);
        try {
            List<Map<String, Object>> list = DataService.getProducts();
            int count = 0;
            for (Map<String, Object> r : list) {
                tableModel.addRow(new Object[]{
                    intVal(r.get("id")),
                    str(r.get("serialNumber")),
                    str(r.get("productTypeName")),
                    str(r.get("categoryName")),
                    str(r.get("vendorName")),
                    str(r.get("statusType"))
                });
                count++;
            }
            totalStockLabel.setText(String.valueOf(count));
            showingLabel.setText(count + " unidad" + (count != 1 ? "es" : ""));
        } catch (Exception e) {
            showError("Error al cargar productos: " + e.getMessage());
        }
    }

    private void deleteSelected() {
        int row = productsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una fila para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar producto #" + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        try {
            DataService.deleteProduct(id);
            loadProducts();
        } catch (Exception e) {
            showError("Error al eliminar: " + e.getMessage());
        }
    }

    private void saveProduct() {
        String serial = serialNumberField.getText() != null ? serialNumberField.getText().trim() : "";
        if (serial.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa el número de serie.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String status = statusCombo.getSelectedItem() != null ? statusCombo.getSelectedItem().toString() : "";
        int typeId = productTypeCombo.getSelectedItem() instanceof ComboItem ? ((ComboItem) productTypeCombo.getSelectedItem()).id : 0;
        int categoryId = categoryCombo.getSelectedItem() instanceof ComboItem ? ((ComboItem) categoryCombo.getSelectedItem()).id : 0;
        int vendorId = vendorCombo.getSelectedItem() instanceof ComboItem ? ((ComboItem) vendorCombo.getSelectedItem()).id : 0;
        int purchaseId = parsePurchaseId(purchaseIdField.getText());
        try {
            DataService.addProduct(serial, status, typeId, categoryId, vendorId, purchaseId);
            JOptionPane.showMessageDialog(this, "Producto agregado correctamente.");
            clearForm();
            loadProducts();
        } catch (Exception e) {
            showError("Error al guardar: " + e.getMessage());
        }
    }

    private static int parsePurchaseId(String text) {
        if (text == null || text.trim().isEmpty()) return 0;
        try { return Integer.parseInt(text.trim()); } catch (NumberFormatException e) { return 0; }
    }

    private static int intVal(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        return o != null ? Integer.parseInt(String.valueOf(o)) : 0;
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    /**
     * Abre un modal para crear un producto. Incluye al menos 6 componentes GUI:
     * JTextField (x2), JComboBox (x2), JCheckBox (x1), JButton (x2).
     */
    private void openCreateProductModal() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        CreateProductDialog dialog = new CreateProductDialog(owner, this);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    void onProductCreatedFromModal() {
        loadProducts();
        loadCombos();
    }

    private void clearForm() {
        serialNumberField.setText("");
        productTypeCombo.setSelectedIndex(0);
        categoryCombo.setSelectedIndex(0);
        vendorCombo.setSelectedIndex(0);
        purchaseIdField.setText("");
        statusCombo.setSelectedIndex(0);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Modal para crear producto. Mínimo 6 componentes GUI: 2 JTextField, 2 JComboBox, 1 JCheckBox, 2 JButton.
     */
    private static class CreateProductDialog extends JDialog {
        private final JTextField serialNumberField;
        private final JTextField purchaseIdField;
        private final JComboBox<ComboItem> typeCombo;
        private final JComboBox<ComboItem> categoryCombo;
        private final JComboBox<ComboItem> vendorCombo;
        private final JComboBox<String> statusCombo;
        private final JCheckBox disponibleInmediatoCheck;
        private final JButton guardarBtn;
        private final JButton cancelarBtn;
        private final ProductsPanel parentPanel;

        CreateProductDialog(Frame owner, ProductsPanel parentPanel) {
            super(owner, "Crear producto", true);
            this.parentPanel = parentPanel;
            setLayout(new BorderLayout(20, 20));
            getContentPane().setBackground(AppColors.CARD_BG);
            ((JPanel) getContentPane()).setBorder(new EmptyBorder(24, 24, 24, 24));

            JPanel form = new JPanel(new GridBagLayout());
            form.setBackground(AppColors.CARD_BG);
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(6, 8, 6, 8);
            c.anchor = GridBagConstraints.WEST;
            c.fill = GridBagConstraints.HORIZONTAL;

            c.gridx = 0; c.gridy = 0;
            form.add(new JLabel("Número de serie *"), c);
            c.gridx = 1;
            serialNumberField = new JTextField(22);
            serialNumberField.setFont(UIHelper.FONT_LABEL);
            form.add(serialNumberField, c);

            c.gridx = 0; c.gridy = 1;
            form.add(new JLabel("ID compra (opcional)"), c);
            c.gridx = 1;
            purchaseIdField = new JTextField(22);
            purchaseIdField.setFont(UIHelper.FONT_LABEL);
            form.add(purchaseIdField, c);

            c.gridx = 0; c.gridy = 2;
            form.add(new JLabel("Tipo de producto"), c);
            c.gridx = 1;
            typeCombo = new JComboBox<>();
            typeCombo.addItem(new ComboItem(0, "Seleccionar tipo"));
            try {
                for (Map<String, Object> r : DataService.getProductTypes())
                    typeCombo.addItem(new ComboItem(intVal(r.get("id")), str(r.get("name"))));
            } catch (Exception ignored) {}
            typeCombo.setFont(UIHelper.FONT_LABEL);
            form.add(typeCombo, c);

            c.gridx = 0; c.gridy = 3;
            form.add(new JLabel("Categoría"), c);
            c.gridx = 1;
            categoryCombo = new JComboBox<>();
            categoryCombo.addItem(new ComboItem(0, "Seleccionar categoría"));
            try {
                for (Map<String, Object> r : DataService.getCategories())
                    categoryCombo.addItem(new ComboItem(intVal(r.get("id")), str(r.get("name"))));
            } catch (Exception ignored) {}
            categoryCombo.setFont(UIHelper.FONT_LABEL);
            form.add(categoryCombo, c);

            c.gridx = 0; c.gridy = 4;
            form.add(new JLabel("Proveedor"), c);
            c.gridx = 1;
            vendorCombo = new JComboBox<>();
            vendorCombo.addItem(new ComboItem(0, "Seleccionar proveedor"));
            try {
                for (Map<String, Object> r : DataService.getVendors())
                    vendorCombo.addItem(new ComboItem(intVal(r.get("id")), str(r.get("name"))));
            } catch (Exception ignored) {}
            vendorCombo.setFont(UIHelper.FONT_LABEL);
            form.add(vendorCombo, c);

            c.gridx = 0; c.gridy = 5;
            form.add(new JLabel("Estado *"), c);
            c.gridx = 1;
            statusCombo = new JComboBox<>(new String[] { "Disponible", "Asignado", "Mantenimiento" });
            statusCombo.setFont(UIHelper.FONT_LABEL);
            form.add(statusCombo, c);

            c.gridx = 0; c.gridy = 6; c.gridwidth = 2;
            disponibleInmediatoCheck = new JCheckBox("Disponible para asignación inmediata");
            disponibleInmediatoCheck.setBackground(AppColors.CARD_BG);
            disponibleInmediatoCheck.setSelected(true);
            disponibleInmediatoCheck.addActionListener(e -> {
                if (disponibleInmediatoCheck.isSelected()) statusCombo.setSelectedItem("Disponible");
            });
            form.add(disponibleInmediatoCheck, c);
            c.gridwidth = 1;

            add(form, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
            buttons.setBackground(AppColors.CARD_BG);
            cancelarBtn = UIHelper.secondaryButton("Cancelar");
            cancelarBtn.addActionListener(e -> setVisible(false));
            guardarBtn = UIHelper.primaryButton("Guardar");
            guardarBtn.addActionListener(e -> guardarDesdeModal());
            buttons.add(cancelarBtn);
            buttons.add(guardarBtn);
            add(buttons, BorderLayout.SOUTH);

            pack();
            setResizable(false);
        }

        private void guardarDesdeModal() {
            String serial = serialNumberField.getText() != null ? serialNumberField.getText().trim() : "";
            if (serial.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingresa el número de serie.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String status = statusCombo.getSelectedItem() != null ? statusCombo.getSelectedItem().toString() : "Disponible";
            int typeId = typeCombo.getSelectedItem() instanceof ComboItem ? ((ComboItem) typeCombo.getSelectedItem()).id : 0;
            int categoryId = categoryCombo.getSelectedItem() instanceof ComboItem ? ((ComboItem) categoryCombo.getSelectedItem()).id : 0;
            int vendorId = vendorCombo.getSelectedItem() instanceof ComboItem ? ((ComboItem) vendorCombo.getSelectedItem()).id : 0;
            int purchaseId = parsePurchaseId(purchaseIdField.getText());
            try {
                DataService.addProduct(serial, status, typeId, categoryId, vendorId, purchaseId);
                JOptionPane.showMessageDialog(this, "Producto creado correctamente.");
                setVisible(false);
                parentPanel.onProductCreatedFromModal();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
