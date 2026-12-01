package com.librarysys.dao;

import com.librarysys.model.Fine;
import com.librarysys.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link FineDAO}.
 */
public class FineDAOImpl implements FineDAO {

    // Uses the caller's connection (for transactions); does NOT close it
    @Override
    public void insert(int loanId, double amount, Connection conn) throws SQLException {
        String sql = "INSERT INTO fines (loan_id, amount) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            ps.setDouble(2, amount);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Fine> getUnpaidFines() throws SQLException {
        String sql = "SELECT * FROM fines WHERE paid = FALSE ORDER BY fine_id";
        List<Fine> fines = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Fine f = new Fine();
                f.setFineId(rs.getInt("fine_id"));
                f.setLoanId(rs.getInt("loan_id"));
                f.setAmount(rs.getDouble("amount"));
                f.setPaid(rs.getBoolean("paid"));
                fines.add(f);
            }
        }
        return fines;
    }

    @Override
    public boolean markPaid(int fineId) throws SQLException {
        String sql = "UPDATE fines SET paid = TRUE WHERE fine_id = ? AND paid = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fineId);
            return ps.executeUpdate() > 0;
        }
    }
}
