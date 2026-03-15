package inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Categories: conectado a category (id, name). Alta y eliminar.
 */
public class CategoriesPanel extends JPanel {
    private JTextField categoryNameField;
    private JTable categoriesTable;
    private DefaultTableModel tableModel;

    public CategoriesPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(AppColors.BACKGROUND);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(AppColors.BACKGROUND);
        JLabel title = new JLabel("Categorías");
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
        formPanel.add(new JLabel("Nombre de la categoría:"));
        categoryNameField = new JTextField(25);
        formPanel.add(categoryNameField);
        JButton addBtn = UIHelper.primaryButton("Agregar categoría");
        addBtn.setBackground(AppColors.PRIMARY);
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(e -> addCategory());
        JButton deleteBtn = UIHelper.secondaryButton("Eliminar categoría");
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
        tableModel = new DefaultTableModel(new String[] { "ID", "Nombre" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        categoriesTable = new JTable(tableModel);
        categoriesTable.setSelectionBackground(AppColors.PRIMARY);
        categoriesTable.setSelectionForeground(Color.WHITE);
        categoriesTable.setGridColor(AppColors.BORDER);
        categoriesTable.setShowGrid(true);
        tablePanel.add(new JScrollPane(categoriesTable), BorderLayout.CENTER);
        add(tablePanel, BorderLayout.SOUTH);

        loadCategories();
    }

    private void loadCategories() {
        tableModel.setRowCount(0);
        try {
            for (Map<String, Object> r : DataService.getCategories()) {
                tableModel.addRow(new Object[]{ intVal(r.get("id")), r.get("name") });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar categorías: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addCategory() {
        String name = categoryNameField.getText() != null ? categoryNameField.getText().trim() : "";
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa el nombre de la categoría.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            DataService.addCategory(name);
            categoryNameField.setText("");
            loadCategories();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int row = categoriesTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una fila para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar categoría #" + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        try {
            DataService.deleteCategory(id);
            loadCategories();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static int intVal(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(String.valueOf(o));
    }
}
