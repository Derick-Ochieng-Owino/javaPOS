package com.twigaretails.dao.impl;

import com.twigaretails.config.DatabaseConnection;
import com.twigaretails.dao.DashboardDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;

public class DashboardDAOImpl implements DashboardDAO {

    @Override
    public DashboardSummary getSummary() throws SQLException {

        String sql = """
            SELECT
                COALESCE((
                    SELECT SUM(total_amount)
                    FROM sales
                    WHERE status = 'completed'
                    AND sale_date >= CURRENT_DATE
                    AND sale_date < CURRENT_DATE + INTERVAL '1 day'
                ), 0) AS sales_today,

                (
                    SELECT COUNT(*)
                    FROM sales
                    WHERE status = 'completed'
                    AND sale_date >= CURRENT_DATE
                    AND sale_date < CURRENT_DATE + INTERVAL '1 day'
                ) AS transactions_today,

                COUNT(*) AS total_products,

                COALESCE(
                    SUM(quantity * buying_price), 0
                ) AS stock_value,

                COUNT(*) FILTER (
                    WHERE quantity > 0
                    AND quantity <= minimum_stock
                ) AS low_stock_count,

                COUNT(*) FILTER (
                    WHERE quantity = 0
                ) AS out_of_stock_count

            FROM products
            WHERE active = TRUE
            """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {

                return new DashboardSummary(
                        rs.getBigDecimal("sales_today"),
                        rs.getLong("transactions_today"),
                        rs.getLong("total_products"),
                        rs.getBigDecimal("stock_value"),
                        rs.getLong("low_stock_count"),
                        rs.getLong("out_of_stock_count")
                );
            }
        }

        throw new SQLException("Could not retrieve dashboard summary.");
    }

    @Override
    public List<StockRow> getStockOverview(int limit)
            throws SQLException {

        List<StockRow> products = new ArrayList<>();

        String sql = """
            SELECT
                product_name,
                barcode,
                selling_price,
                quantity,
                minimum_stock,

                CASE
                    WHEN quantity = 0 THEN 'OUT OF STOCK'
                    WHEN quantity <= minimum_stock THEN 'LOW STOCK'
                    ELSE 'IN STOCK'
                END AS stock_status

            FROM products
            WHERE active = TRUE

            ORDER BY
                CASE
                    WHEN quantity = 0 THEN 0
                    WHEN quantity <= minimum_stock THEN 1
                    ELSE 2
                END,
                product_name

            LIMIT ?
            """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, limit);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    products.add(new StockRow(
                            rs.getString("product_name"),
                            rs.getString("barcode"),
                            rs.getBigDecimal("selling_price"),
                            rs.getInt("quantity"),
                            rs.getInt("minimum_stock"),
                            rs.getString("stock_status")
                    ));
                }
            }
        }

        return products;
    }

    @Override
    public List<RecentSale> getRecentSales(int limit)
            throws SQLException {

        List<RecentSale> sales = new ArrayList<>();

        String sql = """
            SELECT
                s.transaction_number,
                s.sale_date,
                COALESCE(u.full_name, 'Unassigned') AS cashier,
                s.total_amount,
                COALESCE(p.payment_method, 'Unknown') AS payment_method

            FROM sales s

            LEFT JOIN users u
                ON s.user_id = u.user_id

            LEFT JOIN payments p
                ON s.sale_id = p.sale_id

            WHERE s.status = 'completed'

            ORDER BY s.sale_date DESC

            LIMIT ?
            """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, limit);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    Timestamp timestamp =
                            rs.getTimestamp("sale_date");

                    sales.add(new RecentSale(
                            rs.getString("transaction_number"),
                            timestamp == null
                                    ? null
                                    : timestamp.toLocalDateTime(),
                            rs.getString("cashier"),
                            rs.getBigDecimal("total_amount"),
                            rs.getString("payment_method")
                    ));
                }
            }
        }

        return sales;
    }

    @Override
    public List<TopProduct> getTopSellingProducts(int limit)
            throws SQLException {

        List<TopProduct> products = new ArrayList<>();

        String sql = """
            SELECT
                p.product_name,
                SUM(si.quantity) AS units_sold,
                SUM(si.subtotal) AS revenue

            FROM sale_items si

            JOIN sales s
                ON si.sale_id = s.sale_id

            JOIN products p
                ON si.product_id = p.product_id

            WHERE s.status = 'completed'

            GROUP BY p.product_id, p.product_name

            ORDER BY units_sold DESC

            LIMIT ?
            """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, limit);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    products.add(new TopProduct(
                            rs.getString("product_name"),
                            rs.getLong("units_sold"),
                            rs.getBigDecimal("revenue")
                    ));
                }
            }
        }

        return products;
    }
}