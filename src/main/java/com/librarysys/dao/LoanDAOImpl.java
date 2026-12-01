package com.librarysys.dao;

import com.librarysys.model.Loan;
import com.librarysys.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link LoanDAO}.
 */
public class LoanDAOImpl implements LoanDAO {

    // Uses the caller's connection (for transactions); does NOT close it
    @Override
    public void createLoan(int bookId, int memberId, LocalDate issueDate, LocalDate dueDate, Connection conn) throws SQLException {
        String sql = "INSERT INTO loans (book_id, member_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, 'ISSUED')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ps.setInt(2, memberId);
            ps.setDate(3, Date.valueOf(issueDate));
            ps.setDate(4, Date.valueOf(dueDate));
            ps.executeUpdate();
        }
    }

    // Uses the caller's connection (for transactions); does NOT close it
    @Override
    public Loan getById(int loanId, Connection conn) throws SQLException {
        String sql = "SELECT * FROM loans WHERE loan_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // Uses the caller's connection (for transactions); does NOT close it
    @Override
    public void markReturned(int loanId, LocalDate returnDate, Connection conn) throws SQLException {
        String sql = "UPDATE loans SET return_date = ?, status = 'RETURNED' WHERE loan_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(returnDate));
            ps.setInt(2, loanId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Loan> getByMemberId(int memberId) throws SQLException {
        String sql = "SELECT * FROM loans WHERE member_id = ? ORDER BY issue_date DESC, loan_id DESC";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapRow(rs));
                }
            }
        }
        return loans;
    }

    @Override
    public List<Loan> getOverdueLoans() throws SQLException {
        String sql = "SELECT * FROM loans WHERE status = 'ISSUED' AND due_date < CURDATE() ORDER BY due_date";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                loans.add(mapRow(rs));
            }
        }
        return loans;
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Loan l = new Loan();
        l.setLoanId(rs.getInt("loan_id"));
        l.setBookId(rs.getInt("book_id"));
        l.setMemberId(rs.getInt("member_id"));
        l.setIssueDate(rs.getDate("issue_date").toLocalDate());
        l.setDueDate(rs.getDate("due_date").toLocalDate());
        Date ret = rs.getDate("return_date");
        l.setReturnDate(ret != null ? ret.toLocalDate() : null);
        l.setStatus(rs.getString("status"));
        return l;
    }
}
