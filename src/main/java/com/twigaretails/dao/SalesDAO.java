package com.twigaretails.dao;

import com.twigaretails.model.Sale;
import java.sql.SQLException;

public interface SalesDAO {
    Sale completeSale(Sale sale) throws SQLException;
}