package com.twigaretails.view;

import com.twigaretails.config.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportsPanel extends JPanel {

    private JLabel todaySalesLabel;
    private JLabel monthlySalesLabel;
    private JLabel transactionsLabel;
    private JLabel unitsSoldLabel;

    private DefaultTableModel paymentModel;
    private DefaultTableModel productsModel;

    public ReportsPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Business Reports");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadReports());

        header.add(title, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Summary cards
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 12, 12));
        summaryPanel.setOpaque(false);

        todaySalesLabel = new JLabel("KSh 0.00");
        monthlySalesLabel = new JLabel("KSh 0.00");
        transactionsLabel = new JLabel("0");
        unitsSoldLabel = new JLabel("0");

        summaryPanel.add(createCard("Today's Sales", todaySalesLabel));
        summaryPanel.add(createCard("This Month", monthlySalesLabel));
        summaryPanel.add(createCard("Transactions Today", transactionsLabel));
        summaryPanel.add(createCard("Units Sold Today", unitsSoldLabel));

        // Tables
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 15, 15));
        tablesPanel.setOpaque(false);

        paymentModel = new DefaultTableModel(
                new String[]{"Payment Method", "Transactions", "Amount"},
                0
        );

        productsModel = new DefaultTableModel(
                new String[]{"Product", "Units Sold", "Revenue"},
                0
        );

        JTable paymentTable = new JTable(paymentModel);
        JTable productsTable = new JTable(productsModel);

        paymentTable.setRowHeight(27);
        productsTable.setRowHeight(27);

        JPanel paymentPanel = new JPanel(new BorderLayout(5, 5));
        paymentPanel.setBackground(Color.WHITE);
        paymentPanel.setBorder(
                BorderFactory.createTitledBorder("Payment Summary Today")
        );
        paymentPanel.add(new JScrollPane(paymentTable));

        JPanel productsPanel = new JPanel(new BorderLayout(5, 5));
        productsPanel.setBackground(Color.WHITE);
        productsPanel.setBorder(
                BorderFactory.createTitledBorder("Best-Selling Products Today")
        );
        productsPanel.add(new JScrollPane(productsTable));

        tablesPanel.add(paymentPanel);
        tablesPanel.add(productsPanel);

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);

        centerPanel.add(summaryPanel, BorderLayout.NORTH);
        centerPanel.add(tablesPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        loadReports();
    }

    private JPanel createCard(String title, JLabel valueLabel) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 235)
                        ),
                        BorderFactory.createEmptyBorder(20, 15, 20, 15)
                )
        );

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.PLAIN, 13));
        heading.setForeground(Color.GRAY);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 19));
        valueLabel.setForeground(new Color(0, 150, 136));

        card.add(heading);
        card.add(Box.createVerticalStrut(12));
        card.add(valueLabel);

        return card;
    }

    private void loadReports() {

        loadSummary();
        loadPaymentSummary();
        loadBestSellingProducts();
    }

    // Today's and monthly sales statistics
    private void loadSummary() {

        String sql = """
                SELECT
                    COALESCE(SUM(total_amount)
                        FILTER (WHERE sale_date::date = CURRENT_DATE), 0)
                        AS today_sales,

                    COALESCE(SUM(total_amount)
                        FILTER (
                            WHERE sale_date >= DATE_TRUNC('month', CURRENT_DATE)
                        ), 0)
                        AS monthly_sales,

                    COUNT(*) FILTER (
                        WHERE sale_date::date = CURRENT_DATE
                    ) AS transactions_today

                FROM sales
                WHERE status = 'completed'
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {

                todaySalesLabel.setText(
                        "KSh " + rs.getBigDecimal("today_sales")
                );

                monthlySalesLabel.setText(
                        "KSh " + rs.getBigDecimal("monthly_sales")
                );

                transactionsLabel.setText(
                        String.valueOf(rs.getLong("transactions_today"))
                );
            }

        } catch (SQLException e) {

            showError(e);
        }

        // Units sold today
        String unitsSql = """
                SELECT COALESCE(SUM(si.quantity), 0) AS units_sold
                FROM sale_items si
                JOIN sales s ON si.sale_id = s.sale_id
                WHERE s.status = 'completed'
                AND s.sale_date::date = CURRENT_DATE
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(unitsSql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                unitsSoldLabel.setText(
                        String.valueOf(rs.getLong("units_sold"))
                );
            }

        } catch (SQLException e) {

            showError(e);
        }
    }

    // Payment methods used today
    private void loadPaymentSummary() {

        paymentModel.setRowCount(0);

        String sql = """
                SELECT
                    p.payment_method,
                    COUNT(*) AS transactions,
                    SUM(p.amount_paid) AS total_amount
                FROM payments p
                JOIN sales s ON p.sale_id = s.sale_id
                WHERE s.status = 'completed'
                AND s.sale_date::date = CURRENT_DATE
                GROUP BY p.payment_method
                ORDER BY total_amount DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                paymentModel.addRow(new Object[]{
                    rs.getString("payment_method"),
                    rs.getLong("transactions"),
                    "KSh " + rs.getBigDecimal("total_amount")
                });
            }

        } catch (SQLException e) {

            showError(e);
        }
    }

    // Best-selling products today
    private void loadBestSellingProducts() {

        productsModel.setRowCount(0);

        String sql = """
                SELECT
                    p.product_name,
                    SUM(si.quantity) AS units_sold,
                    SUM(si.subtotal) AS revenue
                FROM sale_items si
                JOIN sales s ON si.sale_id = s.sale_id
                JOIN products p ON si.product_id = p.product_id
                WHERE s.status = 'completed'
                AND s.sale_date::date = CURRENT_DATE
                GROUP BY p.product_id, p.product_name
                ORDER BY units_sold DESC
                LIMIT 10
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                productsModel.addRow(new Object[]{
                    rs.getString("product_name"),
                    rs.getLong("units_sold"),
                    "KSh " + rs.getBigDecimal("revenue")
                });
            }

        } catch (SQLException e) {

            showError(e);
        }
    }

    private void showError(SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Could not load report data:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}