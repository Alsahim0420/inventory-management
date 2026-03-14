package inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Panel que muestra la distribución de estados (Disponible, Asignado, Mantenimiento)
 * como barras horizontales con porcentajes.
 */
public class StatusDistributionPanel extends JPanel {
    private int available, assigned, maintenance, total;

    public StatusDistributionPanel() {
        setBackground(AppColors.CARD_BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));
    }

    public void setCounts(int available, int assigned, int maintenance) {
        this.available = available;
        this.assigned = assigned;
        this.maintenance = maintenance;
        this.total = available + assigned + maintenance;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(280, 110);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (total == 0) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth() - 32;
        int barHeight = 12;
        int gap = 20;
        int y = 10;

        drawBar(g2, 20, y, w, barHeight, "Disponible", available, AppColors.STATUS_AVAILABLE);
        y += barHeight + gap;
        drawBar(g2, 20, y, w, barHeight, "Asignado", assigned, AppColors.STATUS_ASSIGNED);
        y += barHeight + gap;
        drawBar(g2, 20, y, w, barHeight, "Mantenimiento", maintenance, AppColors.STATUS_MAINTENANCE);
    }

    private void drawBar(Graphics2D g2, int x, int y, int maxW, int h, String label, int value, Color color) {
        int pct = total == 0 ? 0 : (value * maxW / total);
        g2.setColor(AppColors.BORDER_LIGHT);
        g2.fillRoundRect(x, y, maxW, h, 6, 6);
        g2.setColor(color);
        g2.fillRoundRect(x, y, Math.max(0, pct), h, 6, 6);
        g2.setColor(AppColors.TEXT);
        g2.setFont(UIHelper.FONT_SMALL);
        String text = label + " — " + value + (total > 0 ? " (" + (value * 100 / total) + "%)" : "");
        g2.drawString(text, x, y + h + 14);
    }
}
