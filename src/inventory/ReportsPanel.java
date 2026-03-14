package inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Reports: filters (Category, Vendor, Status), Generate Report, Export CSV, results table.
 */
public class ReportsPanel extends JPanel {
    private JComboBox<String> categoryFilter;
    private JComboBox<String> vendorFilter;
    private JComboBox<String> statusFilter;
    private JTable resultsTable;

    public ReportsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(AppColors.BACKGROUND);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(AppColors.BACKGROUND);
        JLabel title = new JLabel("Reports");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(AppColors.TEXT);
        top.add(title);
        add(top, BorderLayout.NORTH);

        JPanel filtersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        filtersPanel.setBackground(AppColors.PANEL_BG);
        filtersPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            new EmptyBorder(16, 16, 16, 16)
        ));
        filtersPanel.add(new JLabel("Category:"));
        categoryFilter = new JComboBox<>(new String[] { "-- All --" });
        filtersPanel.add(categoryFilter);
        filtersPanel.add(new JLabel("Vendor:"));
        vendorFilter = new JComboBox<>(new String[] { "-- All --" });
        filtersPanel.add(vendorFilter);
        filtersPanel.add(new JLabel("Status:"));
        statusFilter = new JComboBox<>(new String[] { "-- All --", "Available", "Assigned", "Maintenance" });
        filtersPanel.add(statusFilter);
        JButton generateBtn = new JButton("Generate Report");
        generateBtn.setBackground(AppColors.PRIMARY);
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setFocusPainted(false);
        JButton exportBtn = new JButton("Export CSV");
        exportBtn.setFocusPainted(false);
        filtersPanel.add(generateBtn);
        filtersPanel.add(exportBtn);
        add(filtersPanel, BorderLayout.CENTER);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(AppColors.PANEL_BG);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            new EmptyBorder(12, 12, 12, 12)
        ));
        String[] columns = { "ID", "Serial Number", "Product Type", "Category", "Vendor", "Status" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        resultsTable = new JTable(model);
        resultsTable.setSelectionBackground(AppColors.PRIMARY);
        resultsTable.setSelectionForeground(Color.WHITE);
        resultsTable.setGridColor(AppColors.BORDER);
        resultsTable.setShowGrid(true);
        tablePanel.add(new JScrollPane(resultsTable), BorderLayout.CENTER);
        add(tablePanel, BorderLayout.SOUTH);
    }
}
