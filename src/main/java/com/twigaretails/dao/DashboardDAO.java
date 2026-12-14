package com.twigaretails.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public interface DashboardDAO {

    DashboardSummary getSummary() throws SQLException;

    List<StockRow> getStockOverview(int limit) throws SQLException;

    List<RecentSale> getRecentSales(int limit) throws SQLException;

    List<TopProduct> getTopSellingProducts(int limit) throws SQLException;

    record DashboardSummary(
            BigDecimal salesToday,
            long transactionsToday,
            long totalProducts,
            BigDecimal stockValue,
            long lowStockCount,
            long outOfStockCount
    ) {}

    record StockRow(
            String productName,
            String barcode,
            BigDecimal sellingPrice,
            int quantity,
            int minimumStock,
            String status
    ) {}

    record RecentSale(
            String transactionNumber,
            LocalDateTime saleDate,
            String cashier,
            BigDecimal totalAmount,
            String paymentMethod
    ) {}

    record TopProduct(
            String productName,
            long unitsSold,
            BigDecimal revenue
    ) {}
}