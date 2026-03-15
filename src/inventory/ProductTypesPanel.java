package inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Product Types: conectado a product_type (id, name). Alta y eliminar.
 */
public class ProductTypesPanel extends JPanel {
    private JTextField typeNameField;
    private JTable typesTable;
    private DefaultTableModel tableModel;

    public ProductTypesPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(AppColors.BACKGROUND);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(AppColors.BACKGROUND);
        JLabel title = new JLabel("Tipos de producto");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(AppColors.TEXT);
        top.add(title);
        add(top, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        formPanel.setBackground(AppColors.PANEL_BG);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            new EmptyBorder(16, 16, 16, 16)
        ));
        formPanel.add(new JLabel("Nombre del tipo:"));
        typeNameField = new JTextField(25);
        formPanel.add(typeNameField);
        JButton addBtn = UIHelper.primaryButton("Agregar tipo");
        addBtn.setBackground(AppColors.PRIMARY);
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(e -> addType());
        JButton deleteBtn = UIHelper.secondaryButton("Eliminar tipo");
        deleteBtn.setFocusPainted(false);
        deleteBtn.addActionListener(e -> deleteSelected());
        formPanel.add(addBtn);
        formPanel.add(deleteBtn);
        add(formPanel, BorderLayout.CENTER);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(AppColors.PANEL_BG);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            new EmptyBorder(12, 12, 12, 12)
        ));
        tableModel = new DefaultTableModel(new String[] { "ID", "Nombre del tipo" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        typesTable = new JTable(tableModel);
        typesTable.setSelectionBackground(AppColors.PRIMARY);
        typesTable.setSelectionForeground(Color.WHITE);
        typesTable.setGridColor(AppColors.BORDER);
        typesTable.setShowGrid(true);
        tablePanel.add(new JScrollPane(typesTable), BorderLayout.CENTER);
        add(tablePanel, BorderLayout.SOUTH);

        loadTypes();
    }

    private void loadTypes() {
        tableModel.setRowCount(0);
        try {
            List<Map<String, Object>> list = DataService.getProductTypes();
            for (Map<String, Object> r : list) {
                tableModel.addRow(new Object[]{ intVal(r.get("id")), r.get("name") });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar tipos: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addType() {
        String name = typeNameField.getText() != null ? typeNameField.getText().trim() : "";
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa el nombre del tipo.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            DataService.addProductType(name);
            typeNameField.setText("");
            loadTypes();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int row = typesTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una fila para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar tipo #" + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        try {
            DataService.deleteProductType(id);
            loadTypes();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static int intVal(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(String.valueOf(o));
    }
}
