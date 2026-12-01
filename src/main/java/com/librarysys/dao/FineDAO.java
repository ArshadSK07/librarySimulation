package com.librarysys.dao;

import com.librarysys.model.Fine;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access operations for the {@code fines} table.
 */
public interface FineDAO {
    void insert(int loanId, double amount, Connection conn) throws SQLException;
    List<Fine> getUnpaidFines() throws SQLException;
    boolean markPaid(int fineId) throws SQLException;
}
