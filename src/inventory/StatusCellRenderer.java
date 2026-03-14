package inventory;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

/**
 * Renderer para la columna Status: muestra un badge de color según el valor.
 */
public class StatusCellRenderer extends JLabel implements TableCellRenderer {

    public StatusCellRenderer() {
        setOpaque(true);
        setFont(UIHelper.FONT_SMALL);
        setHorizontalAlignment(SwingConstants.CENTER);
        setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus, int row, int column) {
        String text = value == null ? "" : value.toString().trim();
        setText(" " + text + " ");

        if (isSelected) {
            setBackground(table.getSelectionBackground());
            setForeground(table.getSelectionForeground());
        } else {
            switch (text) {
                case "Disponible":
                    setBackground(AppColors.STATUS_AVAILABLE_BG);
                    setForeground(AppColors.STATUS_AVAILABLE);
                    break;
                case "Asignado":
                    setBackground(AppColors.STATUS_ASSIGNED_BG);
                    setForeground(AppColors.STATUS_ASSIGNED);
                    break;
                case "Mantenimiento":
                    setBackground(AppColors.STATUS_MAINTENANCE_BG);
                    setForeground(AppColors.STATUS_MAINTENANCE);
                    break;
                default:
                    setBackground(table.getBackground());
                    setForeground(AppColors.TEXT_MUTED);
            }
        }
        return this;
    }
}
