package inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Vendors: conectado a vendor (id, name, contact, phone). Alta y eliminar.
 */
public class VendorsPanel extends JPanel {
    private JTextField vendorNameField;
    private JTextField contactPersonField;
    private JTextField phoneField;
    private JTable vendorsTable;
    private DefaultTableModel tableModel;

    public VendorsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(AppColors.BACKGROUND);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(AppColors.BACKGROUND);
        JLabel title = new JLabel("Proveedores");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(AppColors.TEXT);
        top.add(title);
        add(top, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 3, 12, 12));
        formPanel.setBackground(AppColors.PANEL_BG);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            new EmptyBorder(16, 16, 16, 16)
        ));
        formPanel.add(new JLabel("Nombre del proveedor:"));
        vendorNameField = new JTextField(20);
        formPanel.add(vendorNameField);
        formPanel.add(new JPanel());
        formPanel.add(new JLabel("Persona de contacto:"));
        contactPersonField = new JTextField(20);
        formPanel.add(contactPersonField);
        formPanel.add(new JLabel("Teléfono:"));
        phoneField = new JTextField(20);
        formPanel.add(phoneField);
        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formButtons.setBackground(AppColors.BACKGROUND);
        JButton saveBtn = UIHelper.primaryButton("Guardar proveedor");
        saveBtn.setBackground(AppColors.PRIMARY);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(e -> saveVendor());
        JButton deleteBtn = UIHelper.secondaryButton("Eliminar proveedor");
        deleteBtn.setFocusPainted(false);
        deleteBtn.addActionListener(e -> deleteSelected());

        formButtons.add(saveBtn);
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
            new String[] { "ID", "Nombre", "Contacto", "Teléfono" }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        vendorsTable = new JTable(tableModel);
        vendorsTable.setSelectionBackground(AppColors.PRIMARY);
        vendorsTable.setSelectionForeground(Color.WHITE);
        vendorsTable.setGridColor(AppColors.BORDER);
        vendorsTable.setShowGrid(true);
        tablePanel.add(new JScrollPane(vendorsTable), BorderLayout.CENTER);
        add(tablePanel, BorderLayout.SOUTH);

        loadVendors();
    }

    private void loadVendors() {
        tableModel.setRowCount(0);
        try {
            for (Map<String, Object> r : DataService.getVendors()) {
                tableModel.addRow(new Object[]{
                    intVal(r.get("id")),
                    str(r.get("name")),
                    str(r.get("contact")),
                    str(r.get("phone"))
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar proveedores: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveVendor() {
        String name = vendorNameField.getText() != null ? vendorNameField.getText().trim() : "";
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa el nombre del proveedor.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String contact = contactPersonField.getText() != null ? contactPersonField.getText().trim() : "";
        String phone = phoneField.getText() != null ? phoneField.getText().trim() : "";
        try {
            DataService.addVendor(name, contact, phone);
            vendorNameField.setText("");
            contactPersonField.setText("");
            phoneField.setText("");
            loadVendors();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int row = vendorsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una fila para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar proveedor #" + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        try {
            DataService.deleteVendor(id);
            loadVendors();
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
