package com.twigaretails.view;

import com.twigaretails.config.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.*;
import java.text.DecimalFormat;

public class SalesHistoryPanel extends JPanel {

    private JTable salesTable;
    private DefaultTableModel tableModel;

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    public SalesHistoryPanel() {

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 250));

        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Sales History");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadSales());

        JButton detailsButton = new JButton("View Sale Details");
        detailsButton.addActionListener(e -> viewSaleDetails());

        JButton receiptButton = new JButton("View / Print Receipt");
        receiptButton.addActionListener(e -> showReceipt());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);

        buttons.add(detailsButton);
        buttons.add(receiptButton);
        buttons.add(refreshButton);

        header.add(title, BorderLayout.WEST);
        header.add(buttons, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Sales table
        tableModel = new DefaultTableModel(
                new String[]{
                    "Sale ID",
                    "Transaction Number",
                    "Date",
                    "Cashier",
                    "Total Amount",
                    "Payment Method",
                    "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        salesTable = new JTable(tableModel);
        salesTable.setRowHeight(28);
        salesTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        add(new JScrollPane(salesTable), BorderLayout.CENTER);

        loadSales();
    }

    // Load sales from database
    private void loadSales() {

        tableModel.setRowCount(0);

        String sql = """
                SELECT
                    s.sale_id,
                    s.transaction_number,
                    s.sale_date,
                    COALESCE(u.full_name, 'Unassigned') AS cashier,
                    s.total_amount,
                    COALESCE(p.payment_method, 'Unknown') AS payment_method,
                    s.status
                FROM sales s
                LEFT JOIN users u ON s.user_id = u.user_id
                LEFT JOIN payments p ON s.sale_id = p.sale_id
                ORDER BY s.sale_date DESC
                LIMIT 200
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                tableModel.addRow(new Object[]{
                    rs.getLong("sale_id"),
                    rs.getString("transaction_number"),
                    rs.getTimestamp("sale_date"),
                    rs.getString("cashier"),
                    "KSh " + moneyFormat.format(
                            rs.getBigDecimal("total_amount")
                    ),
                    rs.getString("payment_method"),
                    rs.getString("status")
                });
            }

        } catch (SQLException e) {

            showError("Could not load sales history.", e);
        }
    }

    // View products included in a transaction
    private void viewSaleDetails() {

        int selectedRow = getSelectedSaleRow();

        if (selectedRow == -1) {
            return;
        }

        long saleId = (long) tableModel.getValueAt(selectedRow, 0);

        String sql = """
                SELECT
                    p.product_name,
                    si.quantity,
                    si.unit_price,
                    si.subtotal
                FROM sale_items si
                JOIN products p ON si.product_id = p.product_id
                WHERE si.sale_id = ?
                ORDER BY p.product_name
                """;

        DefaultTableModel detailsModel = new DefaultTableModel(
                new String[]{
                    "Product",
                    "Quantity",
                    "Unit Price",
                    "Subtotal"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, saleId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    detailsModel.addRow(new Object[]{
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        "KSh " + moneyFormat.format(
                                rs.getBigDecimal("unit_price")
                        ),
                        "KSh " + moneyFormat.format(
                                rs.getBigDecimal("subtotal")
                        )
                    });
                }
            }

            JTable detailsTable = new JTable(detailsModel);
            detailsTable.setRowHeight(25);

            JScrollPane scrollPane = new JScrollPane(detailsTable);
            scrollPane.setPreferredSize(new Dimension(550, 250));

            JOptionPane.showMessageDialog(
                    this,
                    scrollPane,
                    "Transaction Details",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException e) {

            showError("Could not load transaction details.", e);
        }
    }

    // Get selected sale
    private int getSelectedSaleRow() {

        int selectedRow = salesTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a transaction first."
            );

            return -1;
        }

        return salesTable.convertRowIndexToModel(selectedRow);
    }

    // Generate receipt preview
    private void showReceipt() {

        int selectedRow = getSelectedSaleRow();

        if (selectedRow == -1) {
            return;
        }

        long saleId = (long) tableModel.getValueAt(selectedRow, 0);

        JTextArea receiptArea = generateReceipt(saleId);

        if (receiptArea == null) {
            return;
        }

        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receiptArea.setBackground(Color.WHITE);
        receiptArea.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setPreferredSize(new Dimension(480, 550));

        int choice = JOptionPane.showOptionDialog(
                this,
                scrollPane,
                "Receipt Preview",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                new String[]{"Print Receipt", "Close"},
                "Print Receipt"
        );

        if (choice == 0) {

            try {

                boolean printed = receiptArea.print();

                if (printed) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Receipt sent to printer."
                    );
                }

            } catch (PrinterException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not print receipt:\n" + e.getMessage(),
                        "Printing Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // Retrieve transaction and build receipt
    private JTextArea generateReceipt(long saleId) {

        StringBuilder receipt = new StringBuilder();

        String saleSql = """
                SELECT
                    s.transaction_number,
                    s.sale_date,
                    s.total_amount,
                    s.status,
                    COALESCE(u.full_name, 'Unassigned') AS cashier,
                    COALESCE(p.payment_method, 'Unknown') AS payment_method,
                    COALESCE(p.reference_number, '') AS reference_number,
                    COALESCE(p.amount_tendered, 0) AS amount_tendered,
                    COALESCE(p.change_given, 0) AS change_given
                FROM sales s
                LEFT JOIN users u ON s.user_id = u.user_id
                LEFT JOIN payments p ON s.sale_id = p.sale_id
                WHERE s.sale_id = ?
                """;

        String itemsSql = """
                SELECT
                    p.product_name,
                    si.quantity,
                    si.unit_price,
                    si.subtotal
                FROM sale_items si
                JOIN products p ON si.product_id = p.product_id
                WHERE si.sale_id = ?
                ORDER BY p.product_name
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement saleStmt = conn.prepareStatement(saleSql);
             PreparedStatement itemsStmt = conn.prepareStatement(itemsSql)) {

            saleStmt.setLong(1, saleId);

            try (ResultSet rs = saleStmt.executeQuery()) {

                if (!rs.next()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Transaction not found."
                    );

                    return null;
                }

                receipt.append("------------------------------------------\n");
                receipt.append("              TWIGARETAILS\n");
                receipt.append("          SUPERMARKET RECEIPT\n");
                receipt.append("------------------------------------------\n");

                receipt.append("Transaction: ")
                        .append(rs.getString("transaction_number"))
                        .append("\n");

                receipt.append("Date: ")
                        .append(rs.getTimestamp("sale_date"))
                        .append("\n");

                receipt.append("Cashier: ")
                        .append(rs.getString("cashier"))
                        .append("\n");

                receipt.append("Status: ")
                        .append(rs.getString("status"))
                        .append("\n");

                receipt.append("------------------------------------------\n");

                receipt.append(String.format(
                        "%-20s %4s %7s %8s%n",
                        "PRODUCT",
                        "QTY",
                        "PRICE",
                        "TOTAL"
                ));

                receipt.append("------------------------------------------\n");

                // Load purchased products
                itemsStmt.setLong(1, saleId);

                try (ResultSet items = itemsStmt.executeQuery()) {

                    while (items.next()) {

                        String productName =
                                items.getString("product_name");

                        if (productName.length() > 20) {
                            productName = productName.substring(0, 20);
                        }

                        receipt.append(String.format(
                                "%-20s %4d %7s %8s%n",
                                productName,
                                items.getInt("quantity"),
                                moneyFormat.format(
                                        items.getBigDecimal("unit_price")
                                ),
                                moneyFormat.format(
                                        items.getBigDecimal("subtotal")
                                )
                        ));
                    }
                }

                receipt.append("------------------------------------------\n");

                receipt.append(String.format(
                        "%-25s KSh %10s%n",
                        "TOTAL:",
                        moneyFormat.format(
                                rs.getBigDecimal("total_amount")
                        )
                ));

                receipt.append("\n");

                receipt.append("Payment Method: ")
                        .append(rs.getString("payment_method"))
                        .append("\n");

                receipt.append(String.format(
                        "%-25s KSh %10s%n",
                        "Amount Tendered:",
                        moneyFormat.format(
                                rs.getBigDecimal("amount_tendered")
                        )
                ));

                receipt.append(String.format(
                        "%-25s KSh %10s%n",
                        "Change:",
                        moneyFormat.format(
                                rs.getBigDecimal("change_given")
                        )
                ));

                String reference =
                        rs.getString("reference_number");

                if (reference != null && !reference.isBlank()) {

                    receipt.append("Reference: ")
                            .append(reference)
                            .append("\n");
                }

                receipt.append("------------------------------------------\n");
                receipt.append("        THANK YOU FOR SHOPPING!\n");
                receipt.append("             COME AGAIN!\n");
                receipt.append("------------------------------------------\n");
            }

        } catch (SQLException e) {

            showError("Could not generate receipt.", e);
            return null;
        }

        return new JTextArea(receipt.toString());
    }

    private void showError(String message, SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                message + "\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}