package com.librarysys.service;

import com.librarysys.dao.BookDAO;
import com.librarysys.dao.BookDAOImpl;
import com.librarysys.dao.FineDAO;
import com.librarysys.dao.FineDAOImpl;
import com.librarysys.dao.LoanDAO;
import com.librarysys.dao.LoanDAOImpl;
import com.librarysys.dao.MemberDAO;
import com.librarysys.dao.MemberDAOImpl;
import com.librarysys.exception.BookNotAvailableException;
import com.librarysys.exception.MemberNotFoundException;
import com.librarysys.model.Book;
import com.librarysys.model.Loan;
import com.librarysys.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Coordinates multi-step library workflows inside database transactions.
 */
public class LibraryService {
    private final BookDAO bookDAO = new BookDAOImpl();
    private final MemberDAO memberDAO = new MemberDAOImpl();
    private final LoanDAO loanDAO = new LoanDAOImpl();
    private final FineDAO fineDAO = new FineDAOImpl();

    private static final double FINE_PER_DAY = 5.0;
    private static final int LOAN_DAYS = 14;

    /**
     * Issues a book to a member atomically: validates member and copy availability,
     * inserts a loan record, and decrements {@code available_copies}.
     */
    public void issueBook(int bookId, int memberId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (memberDAO.getById(memberId, conn) == null) {
                    throw new MemberNotFoundException("No member with ID " + memberId);
                }
                Book book = bookDAO.getById(bookId, conn);
                if (book == null || book.getAvailableCopies() <= 0) {
                    throw new BookNotAvailableException("No copies available for book " + bookId);
                }

                LocalDate today = LocalDate.now();
                loanDAO.createLoan(bookId, memberId, today, today.plusDays(LOAN_DAYS), conn);
                bookDAO.updateAvailableCopies(bookId, -1, conn);

                conn.commit();
            } catch (Exception e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            }
        }
    }

    /**
     * Marks a loan returned, restores book availability, and records a fine if overdue.
     */
    public void returnBook(int loanId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Loan loan = loanDAO.getById(loanId, conn);
                if (loan == null || "RETURNED".equals(loan.getStatus())) {
                    throw new IllegalArgumentException("Loan " + loanId + " not found or already returned");
                }

                LocalDate today = LocalDate.now();
                loanDAO.markReturned(loanId, today, conn);
                bookDAO.updateAvailableCopies(loan.getBookId(), 1, conn);

                long daysLate = ChronoUnit.DAYS.between(loan.getDueDate(), today);
                if (daysLate > 0) {
                    fineDAO.insert(loanId, daysLate * FINE_PER_DAY, conn);
                }

                conn.commit();
            } catch (Exception e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            }
        }
    }
}
