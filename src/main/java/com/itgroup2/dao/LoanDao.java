package com.itgroup2.dao;

import com.itgroup2.SuperDao;
import com.itgroup2.bean.Loan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDao extends SuperDao {

    private int nextVal(Connection c, String seq) throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT " + seq + ".NEXTVAL FROM dual")) {
            rs.next(); return rs.getInt(1);
        }
    }

    public int insert(Connection c, int bookId, String memberName, Date loanDate, Date dueDate) throws Exception {
        int id = nextVal(c, "seq_loans");
        String sql = "INSERT INTO loans(loan_id, book_id, member_name, loan_date, due_date) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, bookId);
            ps.setString(3, memberName);
            ps.setDate(4, loanDate);
            ps.setDate(5, dueDate);
            ps.executeUpdate();
        }
        return id;
    }

    public List<Loan> findActiveLoans() throws Exception {
        String sql = "SELECT loan_id, book_id, member_name, loan_date, due_date, return_date " +
                "FROM loans WHERE return_date IS NULL ORDER BY due_date";
        List<Loan> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Loan l = new Loan();
                l.setLoanId(rs.getInt("loan_id"));
                l.setBookId(rs.getInt("book_id"));
                l.setMemberName(rs.getString("member_name"));
                l.setLoanDate(rs.getDate("loan_date"));
                l.setDueDate(rs.getDate("due_date"));
                l.setReturnDate(rs.getDate("return_date"));
                list.add(l);
            }
        }
        return list;
    }

    public List<Loan> findOverdues() throws Exception {
        String sql = "SELECT loan_id, book_id, member_name, loan_date, due_date " +
                "FROM loans WHERE return_date IS NULL AND due_date < SYSDATE ORDER BY due_date";
        List<Loan> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Loan l = new Loan();
                l.setLoanId(rs.getInt("loan_id"));
                l.setBookId(rs.getInt("book_id"));
                l.setMemberName(rs.getString("member_name"));
                l.setLoanDate(rs.getDate("loan_date"));
                l.setDueDate(rs.getDate("due_date"));
                list.add(l);
            }
        }
        return list;
    }

    public Optional<Integer> findActiveLoanBookId(Connection c, int loanId) throws Exception {
        String sql = "SELECT book_id FROM loans WHERE loan_id=? AND return_date IS NULL";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(rs.getInt(1));
                return Optional.empty();
            }
        }
    }

    public boolean markReturned(Connection c, int loanId) throws Exception {
        String sql = "UPDATE loans SET return_date = SYSDATE WHERE loan_id=? AND return_date IS NULL";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            return ps.executeUpdate() == 1;
        }
    }
}
