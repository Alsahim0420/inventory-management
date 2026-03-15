package inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Purchases: conectado a purchase (id, vendor_id, purchase_date, description). Combo de vendors desde BD.
 */
public class PurchasesPanel extends JPanel {
    private JComboBox<ComboItem> vendorCombo;
    private JTextField dateField;
    private JTextField descriptionField;
    private JTable purchasesTable;
    private DefaultTableModel tableModel;

    private static class ComboItem {
        final int id;
        final String label;
        ComboItem(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    public PurchasesPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(AppColors.BACKGROUND);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(AppColors.BACKGROUND);
        JLabel title = new JLabel("Compras");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(AppColors.TEXT);
        top.add(title);
        add(top, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 12, 12));
        formPanel.setBackground(AppColors.PANEL_BG);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            new EmptyBorder(16, 16, 16, 16)
        ));
        formPanel.add(new JLabel("Proveedor:"));
        vendorCombo = new JComboBox<>();
        vendorCombo.addItem(new ComboItem(0, "-- Seleccionar --"));
        formPanel.add(vendorCombo);
        formPanel.add(new JLabel("Fecha (AAAA-MM-DD):"));
        dateField = new JTextField(20);
        formPanel.add(dateField);
        formPanel.add(new JLabel("Descripción:"));
        descriptionField = new JTextField(20);
        formPanel.add(descriptionField);
        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formButtons.setBackground(AppColors.BACKGROUND);
        JButton saveBtn = UIHelper.primaryButton("Guardar compra");
        saveBtn.setBackground(AppColors.PRIMARY);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(e -> savePurchase());
        JButton clearBtn = UIHelper.secondaryButton("Limpiar");
        clearBtn.setFocusPainted(false);
        clearBtn.addActionListener(e -> clearForm());
        JButton deleteBtn = UIHelper.secondaryButton("Eliminar seleccionado");
        deleteBtn.setFocusPainted(false);
        deleteBtn.addActionListener(e -> deleteSelected());
        formButtons.add(saveBtn);
        formButtons.add(clearBtn);
        formButtons.add(deleteBtn);

        JPanel formSection = new JPanel(new BorderLayout(0, 8));
        formSection.setBackground(AppColors.BACKGROUND);
        formSection.add(formPanel, BorderLayout.NORTH);
        formSection.add(formButtons, BorderLayout.CENTER);
        add(formSection, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(AppColors.PANEL_BG);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            new EmptyBorder(12, 12, 12, 12)
        ));
        tableModel = new DefaultTableModel(
            new String[] { "ID", "Proveedor", "Fecha", "Descripción" }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        purchasesTable = new JTable(tableModel);
        purchasesTable.setSelectionBackground(AppColors.PRIMARY);
        purchasesTable.setSelectionForeground(Color.WHITE);
        purchasesTable.setGridColor(AppColors.BORDER);
        purchasesTable.setShowGrid(true);
        tablePanel.add(new JScrollPane(purchasesTable), BorderLayout.CENTER);
        add(tablePanel, BorderLayout.SOUTH);

        loadVendors();
        loadPurchases();
    }

    private void loadVendors() {
        vendorCombo.removeAllItems();
        vendorCombo.addItem(new ComboItem(0, "-- Seleccionar --"));
        try {
            for (Map<String, Object> r : DataService.getVendors()) {
                vendorCombo.addItem(new ComboItem(intVal(r.get("id")), str(r.get("name"))));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar proveedores: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadPurchases() {
        tableModel.setRowCount(0);
        try {
            for (Map<String, Object> r : DataService.getPurchases()) {
                tableModel.addRow(new Object[]{
                    intVal(r.get("id")),
                    str(r.get("vendorName")),
                    str(r.get("purchaseDate")),
                    str(r.get("description"))
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar compras: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void savePurchase() {
        ComboItem v = (ComboItem) vendorCombo.getSelectedItem();
        int vendorId = v != null ? v.id : 0;
        if (vendorId == 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un proveedor.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String dateStr = dateField.getText() != null ? dateField.getText().trim() : "";
        if (dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa la fecha (YYYY-MM-DD).", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String description = descriptionField.getText() != null ? descriptionField.getText().trim() : "";
        try {
            DataService.addPurchase(vendorId, dateStr, description);
            clearForm();
            loadPurchases();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        vendorCombo.setSelectedIndex(0);
        dateField.setText("");
        descriptionField.setText("");
    }

    private void deleteSelected() {
        int row = purchasesTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una fila para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar compra #" + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        try {
            DataService.deletePurchase(id);
            loadPurchases();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static int intVal(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        return o != null ? Integer.parseInt(String.valueOf(o)) : 0;
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
}
