package inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Ventana principal: header, barra lateral con ítem activo y área de contenido.
 */
public class InventoryManagementApp extends JFrame {
    private static final int SIDEBAR_WIDTH = 220;
    private static final int HEADER_HEIGHT = 60;

    private final JPanel contentPanel;
    private final CardLayout cardLayout;
    private final JButton[] navButtons;
    private int activeNavIndex = 0;

    public InventoryManagementApp() {
        setTitle("Sistema de Gestión de Inventario");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        getContentPane().setBackground(AppColors.BACKGROUND);

        setLayout(new BorderLayout(0, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppColors.HEADER_BG);
        header.setPreferredSize(new Dimension(getWidth(), HEADER_HEIGHT));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x33, 0x44, 0x55)));

        JLabel titleLabel = new JLabel("  Sistema de Gestión de Inventario");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        header.add(titleLabel, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(AppColors.BACKGROUND);

        navButtons = new JButton[7];
        JPanel sidebar = createSidebar();
        center.add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppColors.BACKGROUND);
        contentPanel.setBorder(new EmptyBorder(24, 24, 24, 24));

        contentPanel.add(new DashboardPanel(), "DASHBOARD");
        contentPanel.add(new ProductsPanel(), "PRODUCTS");
        contentPanel.add(new ProductTypesPanel(), "PRODUCT_TYPES");
        contentPanel.add(new CategoriesPanel(), "CATEGORIES");
        contentPanel.add(new VendorsPanel(), "VENDORS");
        contentPanel.add(new PurchasesPanel(), "PURCHASES");
        contentPanel.add(new ReportsPanel(), "REPORTS");

        center.add(contentPanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        setNavActive(0);
        cardLayout.show(contentPanel, "DASHBOARD");
        setLocationRelativeTo(null);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(SIDEBAR_WIDTH, Integer.MAX_VALUE));
        sidebar.setBackground(AppColors.SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0x33, 0x44, 0x55)));

        String[] items = { "Panel", "Productos", "Tipos de producto", "Categorías", "Proveedores", "Compras", "Reportes" };
        String[] cards = { "DASHBOARD", "PRODUCTS", "PRODUCT_TYPES", "CATEGORIES", "VENDORS", "PURCHASES", "REPORTS" };

        JPanel buttonsPanel = new JPanel(new GridLayout(items.length, 1, 0, 2));
        buttonsPanel.setBackground(AppColors.SIDEBAR_BG);
        buttonsPanel.setBorder(new EmptyBorder(16, 12, 16, 12));

        for (int i = 0; i < items.length; i++) {
            final int index = i;
            final String card = cards[i];
            JButton btn = new JButton("  " + items[i]);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setOpaque(true);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            btn.setBackground(AppColors.SIDEBAR_BG);
            btn.setForeground(AppColors.SIDEBAR_TEXT);
            btn.setBorder(new EmptyBorder(12, 16, 12, 16));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(true);
            btn.addActionListener(e -> {
                setNavActive(index);
                cardLayout.show(contentPanel, card);
            });
            navButtons[i] = btn;
            buttonsPanel.add(btn);
        }

        sidebar.add(buttonsPanel, BorderLayout.NORTH);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        userPanel.setBackground(AppColors.SIDEBAR_BG);
        userPanel.setBorder(new EmptyBorder(0, 12, 20, 12));
        JLabel userLabel = new JLabel("Usuario");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(AppColors.SIDEBAR_TEXT);
        userPanel.add(userLabel);
        sidebar.add(userPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private void setNavActive(int index) {
        activeNavIndex = index;
        for (int i = 0; i < navButtons.length; i++) {
            JButton b = navButtons[i];
            if (i == index) {
                b.setBackground(AppColors.SIDEBAR_ACTIVE);
                b.setForeground(AppColors.SIDEBAR_ACTIVE_TEXT);
            } else {
                b.setBackground(AppColors.SIDEBAR_BG);
                b.setForeground(AppColors.SIDEBAR_TEXT);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            InventoryManagementApp app = new InventoryManagementApp();
            app.setVisible(true);
        });
    }
}
