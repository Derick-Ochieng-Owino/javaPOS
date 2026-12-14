package com.twigaretails.view;

import com.twigaretails.dao.DashboardDAO;
import com.twigaretails.service.DashboardService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class DashboardPanel extends JPanel {

    private final Color NAVY = new Color(20, 33, 51);
    private final Color TEAL = new Color(0, 150, 136);
    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color WHITE = Color.WHITE;

    private final DashboardService dashboardService =
            new DashboardService();

    private final JLabel salesTodayValue = new JLabel("Loading...");
    private final JLabel transactionsValue = new JLabel("Loading...");
    private final JLabel productsValue = new JLabel("Loading...");
    private final JLabel stockValue = new JLabel("Loading...");
    private final JLabel lowStockValue = new JLabel("Loading...");
    private final JLabel outOfStockValue = new JLabel("Loading...");

    private final JLabel lastUpdatedLabel =
            new JLabel("Loading dashboard data...");

    private final JButton refreshButton =
            new JButton("Refresh");

    private final DefaultTableModel stockModel =
            createTableModel(new String[]{
                    "Product",
                    "Barcode",
                    "Selling Price",
                    "Stock",
                    "Minimum",
                    "Status"
            });

    private final DefaultTableModel salesModel =
            createTableModel(new String[]{
                    "Transaction",
                    "Date / Time",
                    "Cashier",
                    "Total",
                    "Payment"
            });

    private final DefaultTableModel topProductsModel =
            createTableModel(new String[]{
                    "Product",
                    "Units Sold",
                    "Revenue"
            });

    private JTable stockTable;
    private JTable salesTable;
    private JTable topProductsTable;

    private boolean loading = false;

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public DashboardPanel() {

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        createHeader();
        createDashboardContent();

        refreshButton.addActionListener(e -> refreshDashboard());

        // Refresh dashboard every 30 seconds.
        Timer refreshTimer = new Timer(
                30000,
                e -> refreshDashboard()
        );

        refreshTimer.start();

        refreshDashboard();
    }

    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(BACKGROUND);

        header.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 25, 15, 25
                )
        );

        JLabel title = new JLabel("Dashboard Overview");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 24)
        );

        title.setForeground(NAVY);

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        right.setOpaque(false);

        refreshButton.setBackground(TEAL);
        refreshButton.setForeground(WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        lastUpdatedLabel.setForeground(Color.GRAY);

        right.add(lastUpdatedLabel);
        right.add(refreshButton);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void createDashboardContent() {

        JPanel body = new JPanel();

        body.setLayout(
                new BoxLayout(body, BoxLayout.Y_AXIS)
        );

        body.setBackground(BACKGROUND);

        body.setBorder(
                BorderFactory.createEmptyBorder(
                        5, 25, 25, 25
                )
        );

        // Summary cards
        JPanel cards = new JPanel(
                new GridLayout(2, 3, 15, 15)
        );

        cards.setOpaque(false);

        cards.add(createMetricCard(
                "Sales Today",
                salesTodayValue
        ));

        cards.add(createMetricCard(
                "Transactions Today",
                transactionsValue
        ));

        cards.add(createMetricCard(
                "Total Products",
                productsValue
        ));

        cards.add(createMetricCard(
                "Inventory Value",
                stockValue
        ));

        cards.add(createMetricCard(
                "Low Stock Items",
                lowStockValue
        ));

        cards.add(createMetricCard(
                "Out of Stock",
                outOfStockValue
        ));

        body.add(cards);
        body.add(Box.createVerticalStrut(20));

        // Recent sales and stock overview
        JPanel middle = new JPanel(
                new GridLayout(1, 2, 15, 0)
        );

        middle.setOpaque(false);

        salesTable = createTable(salesModel);
        stockTable = createTable(stockModel);

        middle.add(createTablePanel(
                "Recent Transactions",
                salesTable
        ));

        middle.add(createTablePanel(
                "Current Stock Overview",
                stockTable
        ));

        body.add(middle);
        body.add(Box.createVerticalStrut(20));

        // Best-selling products
        topProductsTable = createTable(topProductsModel);

        body.add(createTablePanel(
                "Best-Selling Products",
                topProductsTable
        ));

        JScrollPane scrollPane = new JScrollPane(body);

        scrollPane.setBorder(null);

        scrollPane.getVerticalScrollBar().setUnitIncrement(18);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createMetricCard(
            String title,
            JLabel value
    ) {

        JPanel card = new JPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 235)
                        ),
                        BorderFactory.createEmptyBorder(
                                20, 20, 20, 20
                        )
                )
        );

        JLabel heading = new JLabel(title);

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        heading.setForeground(NAVY);

        value.setFont(
                new Font("SansSerif", Font.BOLD, 23)
        );

        value.setForeground(TEAL);

        card.add(heading);
        card.add(Box.createVerticalStrut(15));
        card.add(value);

        return card;
    }

    private JPanel createTablePanel(
            String title,
            JTable table
    ) {

        JPanel panel = new JPanel(new BorderLayout(0, 10));

        panel.setBackground(WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 235)
                        ),
                        BorderFactory.createEmptyBorder(
                                15, 15, 15, 15
                        )
                )
        );

        JLabel heading = new JLabel(title);

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 16)
        );

        heading.setForeground(NAVY);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setPreferredSize(
                new Dimension(450, 230)
        );

        panel.add(heading, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JTable createTable(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setRowHeight(27);

        table.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.setAutoCreateRowSorter(true);

        return table;
    }

    private static DefaultTableModel createTableModel(
            String[] columns
    ) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column
            ) {
                return false;
            }
        };
    }

    // ---------------- REFRESH DASHBOARD ----------------

    public void refreshDashboard() {

        if (loading) {
            return;
        }

        loading = true;

        refreshButton.setEnabled(false);

        lastUpdatedLabel.setText("Updating...");

        SwingWorker<DashboardData, Void> worker =
                new SwingWorker<>() {

            @Override
            protected DashboardData doInBackground()
                    throws Exception {

                DashboardDAO.DashboardSummary summary =
                        dashboardService.getSummary();

                List<DashboardDAO.RecentSale> recentSales =
                        dashboardService.getRecentSales(10);

                List<DashboardDAO.StockRow> stock =
                        dashboardService.getStockOverview(10);

                List<DashboardDAO.TopProduct> topProducts =
                        dashboardService.getTopSellingProducts(5);

                return new DashboardData(
                        summary,
                        recentSales,
                        stock,
                        topProducts
                );
            }

            @Override
            protected void done() {

                loading = false;

                refreshButton.setEnabled(true);

                try {

                    DashboardData data = get();

                    updateSummary(data.summary());

                    updateRecentSales(data.recentSales());

                    updateStock(data.stock());

                    updateTopProducts(data.topProducts());

                    lastUpdatedLabel.setText(
                            "Last updated: "
                                    + LocalDateTime.now()
                                    .format(dateFormatter)
                    );

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    showError("Dashboard refresh was interrupted.");

                } catch (ExecutionException e) {

                    Throwable cause = e.getCause();

                    showError(
                            "Could not load dashboard data: "
                                    + cause.getMessage()
                    );
                }
            }
        };

        worker.execute();
    }

    private void updateSummary(
            DashboardDAO.DashboardSummary summary
    ) {

        salesTodayValue.setText(
                "KSh " + formatMoney(summary.salesToday())
        );

        transactionsValue.setText(
                String.valueOf(summary.transactionsToday())
        );

        productsValue.setText(
                String.valueOf(summary.totalProducts())
        );

        stockValue.setText(
                "KSh " + formatMoney(summary.stockValue())
        );

        lowStockValue.setText(
                String.valueOf(summary.lowStockCount())
        );

        outOfStockValue.setText(
                String.valueOf(summary.outOfStockCount())
        );
    }

    private void updateRecentSales(
            List<DashboardDAO.RecentSale> sales
    ) {

        salesModel.setRowCount(0);

        for (DashboardDAO.RecentSale sale : sales) {

            String date = sale.saleDate() == null
                    ? ""
                    : sale.saleDate().format(dateFormatter);

            salesModel.addRow(new Object[]{
                    sale.transactionNumber(),
                    date,
                    sale.cashier(),
                    "KSh " + formatMoney(sale.totalAmount()),
                    sale.paymentMethod().toUpperCase()
            });
        }
    }

    private void updateStock(
            List<DashboardDAO.StockRow> products
    ) {

        stockModel.setRowCount(0);

        for (DashboardDAO.StockRow product : products) {

            stockModel.addRow(new Object[]{
                    product.productName(),
                    product.barcode(),
                    "KSh " + formatMoney(product.sellingPrice()),
                    product.quantity(),
                    product.minimumStock(),
                    product.status()
            });
        }
    }

    private void updateTopProducts(
            List<DashboardDAO.TopProduct> products
    ) {

        topProductsModel.setRowCount(0);

        for (DashboardDAO.TopProduct product : products) {

            topProductsModel.addRow(new Object[]{
                    product.productName(),
                    product.unitsSold(),
                    "KSh " + formatMoney(product.revenue())
            });
        }
    }

    private String formatMoney(java.math.BigDecimal amount) {

        if (amount == null) {
            return "0.00";
        }

        return moneyFormat.format(amount);
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Dashboard Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private record DashboardData(
            DashboardDAO.DashboardSummary summary,
            List<DashboardDAO.RecentSale> recentSales,
            List<DashboardDAO.StockRow> stock,
            List<DashboardDAO.TopProduct> topProducts
    ) {}
}