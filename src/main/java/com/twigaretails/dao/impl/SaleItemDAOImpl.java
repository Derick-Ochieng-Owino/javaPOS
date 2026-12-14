package com.twigaretails.dao.impl;

import com.twigaretails.config.DatabaseConnection;
import com.twigaretails.dao.SaleItemDAO;
import com.twigaretails.model.SaleItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleItemDAOImpl implements SaleItemDAO {

    @Override
    public boolean addSaleItem(SaleItem item) throws SQLException {

        String sql = """
                INSERT INTO sale_items
                (sale_id, product_id, quantity, unit_price)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, item.getSaleId());
            statement.setLong(2, item.getProductId());
            statement.setInt(3, item.getQuantity());
            statement.setBigDecimal(4, item.getUnitPrice());

            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public List<SaleItem> getItemsBySaleId(long saleId)
            throws SQLException {

        List<SaleItem> items = new ArrayList<>();

        String sql = """
                SELECT si.sale_item_id, si.sale_id,
                       si.product_id, p.product_name,
                       si.quantity, si.unit_price, si.subtotal
                FROM sale_items si
                JOIN products p ON si.product_id = p.product_id
                WHERE si.sale_id = ?
                ORDER BY si.sale_item_id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, saleId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    SaleItem item = new SaleItem();

                    item.setSaleItemId(rs.getLong("sale_item_id"));
                    item.setSaleId(rs.getLong("sale_id"));
                    item.setProductId(rs.getLong("product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    item.setSubtotal(rs.getBigDecimal("subtotal"));

                    items.add(item);
                }
            }
        }

        return items;
    }
}