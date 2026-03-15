package inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Helpers para un diseño consistente: tarjetas, etiquetas, fuentes.
 */
public final class UIHelper {

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    /** Tarjeta con padding y borde sutil. */
    public static JPanel card(Component content) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppColors.CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER_LIGHT, 1),
                new EmptyBorder(20, 20, 20, 20)
        ));
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    /** Label con estilo de "badge" para estado. */
    public static JLabel statusBadge(String text) {
        JLabel l = new JLabel(" " + text + " ");
        l.setFont(FONT_SMALL);
        l.setOpaque(true);
        String t = text == null ? "" : text.trim();
        switch (t) {
            case "Disponible":
                l.setBackground(AppColors.STATUS_AVAILABLE_BG);
                l.setForeground(AppColors.STATUS_AVAILABLE);
                break;
            case "Asignado":
                l.setBackground(AppColors.STATUS_ASSIGNED_BG);
                l.setForeground(AppColors.STATUS_ASSIGNED);
                break;
            case "Mantenimiento":
                l.setBackground(AppColors.STATUS_MAINTENANCE_BG);
                l.setForeground(AppColors.STATUS_MAINTENANCE);
                break;
            default:
                l.setBackground(AppColors.BORDER_LIGHT);
                l.setForeground(AppColors.TEXT_MUTED);
        }
        return l;
    }

    /** Botón primario (azul). */
    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBackground(AppColors.PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_LABEL);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
        return b;
    }

    /** Botón secundario (gris). */
    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBackground(AppColors.BTN_SECONDARY_BG);
        b.setForeground(AppColors.BTN_SECONDARY_FG);
        b.setFont(FONT_LABEL);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
        return b;
    }

    private UIHelper() {}
}
