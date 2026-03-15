package inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Dashboard: tarjetas de resumen, distribución, tabla de productos recientes, actividad e inventory health.
 */
public class DashboardPanel extends JPanel {
    private final JTable recentProductsTable;
    private final DefaultTableModel recentModel;
    private final JLabel totalProductsVal;
    private final JLabel availableVal;
    private final JLabel assignedVal;
    private final JLabel maintenanceVal;
    private final JLabel totalVendorsVal;
    private final StatusDistributionPanel distributionPanel;
    private final JPanel activityPanel;
    private final JLabel storageLabel;
    private final JProgressBar storageBar;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 24));
        setBackground(AppColors.BACKGROUND);
        setBorder(new EmptyBorder(0, 0, 0, 0));

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setBackground(AppColors.BACKGROUND);
        JLabel title = new JLabel("Panel");
        title.setFont(UIHelper.FONT_TITLE);
        title.setForeground(AppColors.TEXT);
        header.add(title, BorderLayout.NORTH);
        JLabel subtitle = new JLabel("Resumen del inventario, distribución por estado y últimos productos registrados.");
        subtitle.setFont(UIHelper.FONT_SUBTITLE);
        subtitle.setForeground(AppColors.TEXT_MUTED);
        header.add(subtitle, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        JPanel mainRow = new JPanel(new BorderLayout(0, 20));
        mainRow.setBackground(AppColors.BACKGROUND);

        // --- Contenido central (tarjetas + distribución + tabla) ---
        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setBackground(AppColors.BACKGROUND);

        totalProductsVal = new JLabel("0");
        availableVal = new JLabel("0");
        assignedVal = new JLabel("0");
        maintenanceVal = new JLabel("0");
        totalVendorsVal = new JLabel("0");

        JPanel cardsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        cardsPanel.setBackground(AppColors.BACKGROUND);
        cardsPanel.add(createSummaryCard("Total productos", totalProductsVal, AppColors.PRIMARY));
        cardsPanel.add(createSummaryCard("Disponibles", availableVal, AppColors.STATUS_AVAILABLE));
        cardsPanel.add(createSummaryCard("Asignados", assignedVal, AppColors.STATUS_ASSIGNED));
        cardsPanel.add(createSummaryCard("Mantenimiento", maintenanceVal, AppColors.STATUS_MAINTENANCE));
        cardsPanel.add(createSummaryCard("Proveedores", totalVendorsVal, new Color(0x63, 0x66, 0xF1)));
        center.add(cardsPanel, BorderLayout.NORTH);

        // --- Distribución por estado (gráfico de barras) ---
        distributionPanel = new StatusDistributionPanel();
        JPanel distCard = new JPanel(new BorderLayout(0, 8));
        distCard.setBackground(AppColors.CARD_BG);
        distCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
                new EmptyBorder(16, 16, 16, 16)
        ));
        JLabel distTitle = new JLabel("Distribución por estado");
        distTitle.setFont(UIHelper.FONT_SECTION);
        distTitle.setForeground(AppColors.TEXT);
        distCard.add(distTitle, BorderLayout.NORTH);
        distCard.add(distributionPanel, BorderLayout.CENTER);
        center.add(distCard, BorderLayout.CENTER);

        // --- Tabla de productos recientes ---
        JPanel tableCard = new JPanel(new BorderLayout(0, 12));
        tableCard.setBackground(AppColors.CARD_BG);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel tableTitle = new JLabel("Productos agregados recientemente");
        tableTitle.setFont(UIHelper.FONT_SECTION);
        tableTitle.setForeground(AppColors.TEXT);
        tableCard.add(tableTitle, BorderLayout.NORTH);

        String[] columns = { "ID", "N.º de serie", "Tipo", "Categoría", "Proveedor", "Estado" };
        recentModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        recentProductsTable = new JTable(recentModel);
        recentProductsTable.setRowHeight(36);
        recentProductsTable.setShowGrid(true);
        recentProductsTable.setGridColor(AppColors.BORDER_LIGHT);
        recentProductsTable.getTableHeader().setFont(UIHelper.FONT_LABEL);
        recentProductsTable.getTableHeader().setBackground(AppColors.BORDER_LIGHT);
        recentProductsTable.getTableHeader().setForeground(AppColors.TEXT_MUTED);
        recentProductsTable.setBackground(AppColors.PANEL_BG);
        recentProductsTable.setSelectionBackground(new Color(0xEB, 0xF4, 0xFF));
        recentProductsTable.setSelectionForeground(AppColors.TEXT);
        recentProductsTable.setFont(UIHelper.FONT_LABEL);
        recentProductsTable.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        JScrollPane scroll = new JScrollPane(recentProductsTable);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(AppColors.PANEL_BG);
        tableCard.add(scroll, BorderLayout.CENTER);

        center.add(tableCard, BorderLayout.SOUTH);

        mainRow.add(center, BorderLayout.CENTER);

        // --- Panel derecho: Actividad + Salud del inventario (cada uno con scroll propio) ---
        JPanel rightSidebar = new JPanel(new BorderLayout(0, 16));
        rightSidebar.setPreferredSize(new Dimension(280, 0));
        rightSidebar.setBackground(AppColors.BACKGROUND);

        activityPanel = new JPanel();
        activityPanel.setLayout(new BoxLayout(activityPanel, BoxLayout.Y_AXIS));
        activityPanel.setBackground(AppColors.CARD_BG);
        JPanel activityCard = new JPanel(new BorderLayout(0, 12));
        activityCard.setBackground(AppColors.CARD_BG);
        activityCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
                new EmptyBorder(16, 16, 16, 16)
        ));
        JLabel actTitle = new JLabel("AUDITORÍA DE ACTIVIDAD");
        actTitle.setFont(UIHelper.FONT_SMALL);
        actTitle.setForeground(AppColors.TEXT_MUTED);
        activityCard.add(actTitle, BorderLayout.NORTH);
        JScrollPane actScroll = new JScrollPane(activityPanel);
        actScroll.setBorder(null);
        actScroll.getViewport().setBackground(AppColors.CARD_BG);
        actScroll.setPreferredSize(new Dimension(260, 200));
        actScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        actScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        activityCard.add(actScroll, BorderLayout.CENTER);

        JPanel storageCard = new JPanel(new BorderLayout(0, 12));
        storageCard.setBackground(AppColors.CARD_BG);
        storageCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
                new EmptyBorder(16, 16, 16, 16)
        ));
        JLabel storageTitle = new JLabel("ESTADO DEL INVENTARIO");
        storageTitle.setFont(UIHelper.FONT_SMALL);
        storageTitle.setForeground(AppColors.TEXT_MUTED);
        storageLabel = new JLabel("—");
        storageLabel.setFont(UIHelper.FONT_LABEL);
        storageLabel.setForeground(AppColors.TEXT);
        storageBar = new JProgressBar(0, 100);
        storageBar.setValue(0);
        storageBar.setStringPainted(false);
        storageBar.setForeground(AppColors.STATUS_AVAILABLE);
        storageBar.setBackground(AppColors.BORDER_LIGHT);
        storageCard.add(storageTitle, BorderLayout.NORTH);
        JPanel storageContent = new JPanel(new BorderLayout(0, 8));
        storageContent.setBackground(AppColors.CARD_BG);
        storageContent.add(storageBar, BorderLayout.CENTER);
        storageContent.add(storageLabel, BorderLayout.SOUTH);
        JScrollPane storageScroll = new JScrollPane(storageContent);
        storageScroll.setBorder(null);
        storageScroll.getViewport().setBackground(AppColors.CARD_BG);
        storageScroll.setPreferredSize(new Dimension(260, 100));
        storageScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        storageScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        storageCard.add(storageScroll, BorderLayout.CENTER);

        JPanel rightContent = new JPanel(new BorderLayout(0, 16));
        rightContent.setBackground(AppColors.BACKGROUND);
        rightContent.add(activityCard, BorderLayout.NORTH);
        rightContent.add(storageCard, BorderLayout.CENTER);

        JScrollPane rightScroll = new JScrollPane(rightContent);
        rightScroll.setBorder(null);
        rightScroll.getViewport().setBackground(AppColors.BACKGROUND);
        rightScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rightScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        mainRow.add(rightScroll, BorderLayout.EAST);

        add(mainRow, BorderLayout.CENTER);

        loadDashboard();
    }

    private JPanel createSummaryCard(String label, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setPreferredSize(new Dimension(160, 96));
        card.setBackground(AppColors.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                        BorderFactory.createLineBorder(AppColors.BORDER_LIGHT)
                ),
                new EmptyBorder(16, 16, 16, 16)
        ));
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIHelper.FONT_SMALL);
        lbl.setForeground(AppColors.TEXT_MUTED);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(AppColors.TEXT);
        card.add(lbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void updateActivityList(List<String> activities) {
        activityPanel.removeAll();
        for (String s : activities) {
            JLabel line = new JLabel(s);
            line.setFont(UIHelper.FONT_SMALL);
            line.setForeground(AppColors.TEXT_MUTED);
            line.setBorder(new EmptyBorder(4, 0, 4, 0));
            activityPanel.add(line);
        }
        activityPanel.add(Box.createVerticalGlue());
        activityPanel.revalidate();
        activityPanel.repaint();
    }

    private void updateStorageHealth(int total, int available) {
        if (total == 0) {
            storageLabel.setText("Sin productos aún.");
            storageBar.setValue(0);
            return;
        }
        int pctAvailable = (available * 100) / total;
        storageBar.setValue(pctAvailable);
        storageLabel.setText(pctAvailable + "% disponibles (" + available + "/" + total + ")");
    }

    public void loadDashboard() {
        try {
            Map<String, Object> counts = DataService.getDashboardCounts();
            int total = intVal(counts.get("totalProducts"));
            int avail = intVal(counts.get("available"));
            int assg = intVal(counts.get("assigned"));
            int mant = intVal(counts.get("maintenance"));
            totalProductsVal.setText(String.valueOf(total));
            availableVal.setText(String.valueOf(avail));
            assignedVal.setText(String.valueOf(assg));
            maintenanceVal.setText(String.valueOf(mant));
            totalVendorsVal.setText(String.valueOf(intVal(counts.get("totalVendors"))));
            distributionPanel.setCounts(avail, assg, mant);
            updateStorageHealth(total, avail);

            List<Map<String, Object>> recent = DataService.getDashboardRecent();
            recentModel.setRowCount(0);
            int limit = Math.min(20, recent.size());
            for (int i = 0; i < limit; i++) {
                Map<String, Object> r = recent.get(i);
                recentModel.addRow(new Object[]{
                    intVal(r.get("id")),
                    str(r.get("serialNumber")),
                    str(r.get("productTypeName")),
                    str(r.get("categoryName")),
                    str(r.get("vendorName")),
                    str(r.get("statusType"))
                });
            }

            List<String> activities = DataService.getDashboardActivity();
            if (activities.isEmpty()) activities.add("Sin actividad reciente.");
            updateActivityList(activities);

        } catch (Exception e) {
            totalProductsVal.setText("?");
            availableVal.setText("?");
            assignedVal.setText("?");
            maintenanceVal.setText("?");
            totalVendorsVal.setText("?");
            JOptionPane.showMessageDialog(this, "Error al cargar el dashboard: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static int intVal(Object o) {
        if (o == null) return 0;
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(String.valueOf(o));
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
}
