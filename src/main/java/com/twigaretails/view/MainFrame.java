package com.twigaretails.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class MainFrame extends JFrame {

    private final Color NAVY = new Color(20, 33, 51);
    private final Color TEAL = new Color(0, 150, 136);
    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color WHITE = Color.WHITE;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private DashboardPanel dashboardPanel;

    public MainFrame() {

        setTitle("TwigaRetails | Point of Sale System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        createSidebar();
        createContentArea();

        // Automatically resize fonts when the application window changes size
        addComponentListener(new ComponentAdapter() {

            @Override
            public void componentResized(ComponentEvent e) {
                updateInterfaceScale();
            }
        });

        // Apply initial font scaling
        SwingUtilities.invokeLater(this::updateInterfaceScale);
    }

    // Automatically calculate the interface scaling factor
    private void updateInterfaceScale() {

        double widthScale = getWidth() / 1200.0;
        double heightScale = getHeight() / 750.0;

        double scale = Math.min(widthScale, heightScale);

        // Prevent text from becoming too small or excessively large
        scale = Math.max(0.90, Math.min(scale, 1.50));

        applyFontScaling(getContentPane(), (float) scale);

        revalidate();
        repaint();
    }

    // Apply scaling to all components recursively
    private void applyFontScaling(Component component, float scale) {

        if (component instanceof JComponent) {

            JComponent swingComponent = (JComponent) component;

            // Preserve the original font to avoid repeated scaling
            Font originalFont = (Font) swingComponent.getClientProperty(
                    "twiga.originalFont"
            );

            if (originalFont == null) {

                originalFont = swingComponent.getFont();

                swingComponent.putClientProperty(
                        "twiga.originalFont",
                        originalFont
                );
            }

            if (originalFont != null) {

                float newSize = Math.max(
                        9.0f,
                        originalFont.getSize2D() * scale
                );

                swingComponent.setFont(
                        originalFont.deriveFont(newSize)
                );
            }
        }

        // Also scale table row heights
        if (component instanceof JTable) {

            JTable table = (JTable) component;

            Integer originalHeight = (Integer) table.getClientProperty(
                    "twiga.originalRowHeight"
            );

            if (originalHeight == null) {

                originalHeight = table.getRowHeight();

                table.putClientProperty(
                        "twiga.originalRowHeight",
                        originalHeight
                );
            }

            table.setRowHeight(
                    Math.max(24, Math.round(originalHeight * scale))
            );
        }

        // Apply scaling to child components
        if (component instanceof Container) {

            Container container = (Container) component;

            for (Component child : container.getComponents()) {

                applyFontScaling(child, scale);
            }
        }
    }

    // Sidebar navigation
    private void createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(NAVY);
        sidebar.setLayout(new BorderLayout());

        // Application branding
        JPanel branding = new JPanel();
        branding.setBackground(NAVY);

        branding.setBorder(
                BorderFactory.createEmptyBorder(30, 15, 30, 15)
        );

        branding.setLayout(
                new BoxLayout(branding, BoxLayout.Y_AXIS)
        );

        JLabel logo = new JLabel("TWIGA");
        logo.setFont(new Font("SansSerif", Font.BOLD, 27));
        logo.setForeground(WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("RETAILS POS");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(170, 190, 205));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        branding.add(logo);
        branding.add(Box.createVerticalStrut(5));
        branding.add(subtitle);

        sidebar.add(branding, BorderLayout.NORTH);

        // Navigation buttons
        JPanel navigation = new JPanel();

        navigation.setBackground(NAVY);
        navigation.setLayout(new GridLayout(0, 1, 0, 8));

        navigation.setBorder(
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        );

        addNavigationButton(navigation, "Dashboard", "dashboard");

        addNavigationButton(
                navigation,
                "Products and Inventory",
                "products"
        );

        addNavigationButton(
                navigation,
                "Point of Sale",
                "pos"
        );

        addNavigationButton(
                navigation,
                "Sales History",
                "transactions"
        );

        addNavigationButton(
                navigation,
                "Reports",
                "reports"
        );

        sidebar.add(navigation, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("  TwigaRetails v1.0");

        footer.setForeground(new Color(170, 190, 205));

        footer.setBorder(
                BorderFactory.createEmptyBorder(15, 5, 20, 5)
        );

        sidebar.add(footer, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
    }

    // Create navigation buttons
    private void addNavigationButton(
            JPanel navigation,
            String title,
            String page
    ) {

        JButton button = new JButton(title);

        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setForeground(WHITE);
        button.setBackground(NAVY);
        button.setFocusPainted(false);

        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setBorder(
                BorderFactory.createEmptyBorder(13, 18, 13, 10)
        );

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.addActionListener(e -> showPage(page));

        navigation.add(button);
    }

    // Main application content
    private void createContentArea() {

        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(BACKGROUND);

        // Top header
        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(WHITE);

        header.setBorder(
                BorderFactory.createEmptyBorder(18, 25, 18, 25)
        );

        JLabel heading = new JLabel("Retail Management System");

        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        heading.setForeground(NAVY);

        JLabel user = new JLabel("Administrator");

        user.setFont(new Font("SansSerif", Font.PLAIN, 14));
        user.setForeground(TEAL);

        header.add(heading, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);

        mainArea.add(header, BorderLayout.NORTH);

        // Main content cards
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BACKGROUND);

        // Dashboard
        dashboardPanel = new DashboardPanel();

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(new ProductPanel(), "products");
        contentPanel.add(new POSPanel(), "pos");
        contentPanel.add(new SalesHistoryPanel(), "transactions");
        contentPanel.add(new ReportsPanel(), "reports");

        mainArea.add(contentPanel, BorderLayout.CENTER);

        add(mainArea, BorderLayout.CENTER);
    }

    // Temporary placeholder for pages not yet implemented
    private JPanel createPlaceholder(String title) {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(BACKGROUND);

        JLabel label = new JLabel(
                title + " - Coming soon"
        );

        label.setFont(new Font("SansSerif", Font.BOLD, 22));
        label.setForeground(NAVY);

        panel.add(label);

        return panel;
    }

    // Switch between application pages
    private void showPage(String page) {

        cardLayout.show(contentPanel, page);

        // Refresh dashboard whenever it is opened
        if ("dashboard".equals(page) && dashboardPanel != null) {
            dashboardPanel.refreshDashboard();
        }
    }

    // Application entry point
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}