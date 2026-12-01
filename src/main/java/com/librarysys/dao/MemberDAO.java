package com.librarysys.dao;

import com.librarysys.model.Member;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access operations for the {@code members} table.
 */
public interface MemberDAO {
    Member getById(int memberId) throws SQLException;
    Member getById(int memberId, Connection conn) throws SQLException;
    List<Member> getAll() throws SQLException;
    void add(Member member) throws SQLException;
}
