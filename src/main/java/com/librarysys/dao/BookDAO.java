package com.librarysys.dao;

import com.librarysys.model.Book;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access operations for the {@code books} table.
 */
public interface BookDAO {
    Book getById(int bookId) throws SQLException;
    Book getById(int bookId, Connection conn) throws SQLException;
    List<Book> getAll() throws SQLException;
    List<Book> search(String keyword) throws SQLException;
    void add(Book book) throws SQLException;
    void addBatch(List<Book> books) throws SQLException;
    void updateAvailableCopies(int bookId, int delta, Connection conn) throws SQLException;
}
