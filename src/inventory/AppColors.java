package inventory;

import java.awt.Color;

/**
 * Paleta de colores para una UI moderna y limpia.
 */
public final class AppColors {
    // Primarios
    public static final Color PRIMARY = new Color(0x25, 0x65, 0xE8);
    public static final Color PRIMARY_HOVER = new Color(0x1D, 0x4E, 0xD8);
    public static final Color BACKGROUND = new Color(0xF8, 0xFA, 0xFC);
    public static final Color PANEL_BG = Color.WHITE;
    public static final Color CARD_BG = Color.WHITE;
    public static final Color TEXT = new Color(0x1E, 0x29, 0x3B);
    public static final Color TEXT_MUTED = new Color(0x64, 0x75, 0x8B);
    public static final Color BORDER = new Color(0xE2, 0xE8, 0xF0);
    public static final Color BORDER_LIGHT = new Color(0xF1, 0xF5, 0xF9);

    // Sidebar
    public static final Color SIDEBAR_BG = new Color(0x1E, 0x29, 0x3B);
    public static final Color SIDEBAR_TEXT = new Color(0x94, 0xA3, 0xB8);
    public static final Color SIDEBAR_ACTIVE = new Color(0x25, 0x65, 0xE8);
    public static final Color SIDEBAR_ACTIVE_TEXT = Color.WHITE;
    public static final Color SIDEBAR_HOVER = new Color(0x33, 0x44, 0x55);
    public static final Color HEADER_BG = new Color(0x1E, 0x29, 0x3B);

    // Estados (badges)
    public static final Color STATUS_AVAILABLE = new Color(0x22, 0xC5, 0x55);
    public static final Color STATUS_AVAILABLE_BG = new Color(0xDC, 0xFC, 0xE7);
    public static final Color STATUS_ASSIGNED = new Color(0xF9, 0x73, 0x16);
    public static final Color STATUS_ASSIGNED_BG = new Color(0xFF, 0xED, 0xD5);
    public static final Color STATUS_MAINTENANCE = new Color(0xEF, 0x44, 0x44);
    public static final Color STATUS_MAINTENANCE_BG = new Color(0xFE, 0xE2, 0xE2);

    // Botones secundarios
    public static final Color BTN_SECONDARY_BG = new Color(0xF1, 0xF5, 0xF9);
    public static final Color BTN_SECONDARY_FG = new Color(0x47, 0x5A, 0x69);

    private AppColors() {}
}
