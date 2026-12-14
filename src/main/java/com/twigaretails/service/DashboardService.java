package com.twigaretails.service;

import com.twigaretails.dao.DashboardDAO;
import com.twigaretails.dao.impl.DashboardDAOImpl;

import java.sql.SQLException;
import java.util.List;

public class DashboardService {

    private final DashboardDAO dashboardDAO;

    public DashboardService() {
        this.dashboardDAO = new DashboardDAOImpl();
    }

    public DashboardDAO.DashboardSummary getSummary()
            throws SQLException {
        return dashboardDAO.getSummary();
    }

    public List<DashboardDAO.StockRow> getStockOverview(int limit)
            throws SQLException {
        return dashboardDAO.getStockOverview(limit);
    }

    public List<DashboardDAO.RecentSale> getRecentSales(int limit)
            throws SQLException {
        return dashboardDAO.getRecentSales(limit);
    }

    public List<DashboardDAO.TopProduct> getTopSellingProducts(int limit)
            throws SQLException {
        return dashboardDAO.getTopSellingProducts(limit);
    }
}