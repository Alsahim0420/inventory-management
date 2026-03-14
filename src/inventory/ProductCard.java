package inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Tarjeta que muestra los mismos datos que la tabla: ID, Serial, Type, Category, Vendor, Status.
 */
public class ProductCard extends JPanel {
    private final int productId;

    public ProductCard(int id, String serialNumber, String type, String category, String vendor, String status, boolean withDeleteButton, Runnable onDelete) {
        this.productId = id;
        setLayout(new BorderLayout(0, 8));
        setBackground(AppColors.CARD_BG);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
                new EmptyBorder(12, 12, 12, 12)
        ));
        setPreferredSize(new Dimension(280, 160));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setBackground(AppColors.CARD_BG);
        JLabel idLabel = new JLabel("ID " + id);
        idLabel.setFont(UIHelper.FONT_SMALL);
        idLabel.setForeground(AppColors.TEXT_MUTED);
        top.add(idLabel);
        if (withDeleteButton && onDelete != null) {
            top.add(Box.createHorizontalStrut(8));
            JButton delBtn = new JButton("Eliminar");
            delBtn.setFont(UIHelper.FONT_SMALL);
            delBtn.setForeground(AppColors.STATUS_MAINTENANCE);
            delBtn.setBackground(AppColors.CARD_BG);
            delBtn.setBorderPainted(false);
            delBtn.setFocusPainted(false);
            delBtn.setContentAreaFilled(false);
            delBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            delBtn.addActionListener(e -> onDelete.run());
            top.add(delBtn);
        }
        add(top, BorderLayout.NORTH);

        // Mismos datos que la tabla: Serial, Type, Category, Vendor, Status
        JPanel data = new JPanel(new GridLayout(5, 1, 0, 4));
        data.setBackground(AppColors.CARD_BG);
        data.add(row("Serial Number", serialNumber));
        data.add(row("Type", type));
        data.add(row("Category", category));
        data.add(row("Vendor", vendor));
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statusRow.setBackground(AppColors.CARD_BG);
        statusRow.add(new JLabel("Status "));
        statusRow.add(statusBadge(status));
        data.add(statusRow);
        add(data, BorderLayout.CENTER);
    }

    /** Card para dashboard: mismos datos + enlace "Ver en Products" si onView != null. */
    public ProductCard(int id, String serialNumber, String type, String category, String vendor, String status, Runnable onView) {
        this(id, serialNumber, type, category, vendor, status, false, null);
        if (onView != null) {
            JButton verBtn = new JButton("Ver en Products →");
            verBtn.setFont(UIHelper.FONT_SMALL);
            verBtn.setForeground(AppColors.PRIMARY);
            verBtn.setBackground(AppColors.CARD_BG);
            verBtn.setBorderPainted(false);
            verBtn.setFocusPainted(false);
            verBtn.setContentAreaFilled(false);
            verBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            verBtn.addActionListener(e -> onView.run());
            JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            south.setBackground(AppColors.CARD_BG);
            south.add(verBtn);
            add(south, BorderLayout.SOUTH);
        }
    }

    private JLabel row(String label, String value) {
        String v = (value == null || value.isEmpty()) ? "—" : value;
        JLabel l = new JLabel(label + ": " + v);
        l.setFont(UIHelper.FONT_SMALL);
        l.setForeground(AppColors.TEXT);
        l.setBackground(AppColors.CARD_BG);
        return l;
    }

    private JLabel statusBadge(String status) {
        JLabel statusBadge = new JLabel(" " + (status != null ? status : "—") + " ");
        statusBadge.setFont(UIHelper.FONT_SMALL);
        statusBadge.setOpaque(true);
        if (status != null && !status.isEmpty()) {
            switch (status.trim()) {
                case "Disponible":
                    statusBadge.setBackground(AppColors.STATUS_AVAILABLE_BG);
                    statusBadge.setForeground(AppColors.STATUS_AVAILABLE);
                    break;
                case "Asignado":
                    statusBadge.setBackground(AppColors.STATUS_ASSIGNED_BG);
                    statusBadge.setForeground(AppColors.STATUS_ASSIGNED);
                    break;
                case "Mantenimiento":
                    statusBadge.setBackground(AppColors.STATUS_MAINTENANCE_BG);
                    statusBadge.setForeground(AppColors.STATUS_MAINTENANCE);
                    break;
                default:
                    statusBadge.setBackground(AppColors.BORDER_LIGHT);
                    statusBadge.setForeground(AppColors.TEXT_MUTED);
            }
        } else {
            statusBadge.setBackground(AppColors.BORDER_LIGHT);
            statusBadge.setForeground(AppColors.TEXT_MUTED);
        }
        return statusBadge;
    }

    /** Card mínima (solo id, serial, status) para listados simples. */
    public ProductCard(int id, String serialNumber, String status) {
        this(id, serialNumber, "", "", "", status, false, null);
    }

    public int getProductId() { return productId; }
}
