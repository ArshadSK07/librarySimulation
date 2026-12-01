package com.librarysys.dao;

import com.librarysys.model.Loan;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Data access operations for the {@code loans} table.
 */
public interface LoanDAO {
    void createLoan(int bookId, int memberId, LocalDate issueDate, LocalDate dueDate, Connection conn) throws SQLException;
    Loan getById(int loanId, Connection conn) throws SQLException;
    void markReturned(int loanId, LocalDate returnDate, Connection conn) throws SQLException;
    List<Loan> getByMemberId(int memberId) throws SQLException;
    List<Loan> getOverdueLoans() throws SQLException;
}
