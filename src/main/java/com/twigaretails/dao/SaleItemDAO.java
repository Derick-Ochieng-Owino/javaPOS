package com.twigaretails.dao;

import com.twigaretails.model.SaleItem;
import java.sql.SQLException;
import java.util.List;

public interface SaleItemDAO {

    boolean addSaleItem(SaleItem saleItem) throws SQLException;

    List<SaleItem> getItemsBySaleId(long saleId) throws SQLException;
}