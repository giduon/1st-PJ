package com.itgroup2.dao;

import com.itgroup2.SuperDao;
import com.itgroup2.bean.Book;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDao extends SuperDao {

    private int nextVal(Connection c, String seq) throws SQLException{
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT " + seq + ".NEXTVAL FROM dual")){
            rs.next();
            return rs.getInt(1);
        }
    }
    // 단독 사용
    public int insert(Book b) throws Exception {
        try (Connection c = getConnection()) {
            return insert(c, b);
        }
    }

    // 트랜잭션용(공용 커넥션)
    public int insert(Connection c, Book b) throws Exception {
        int id = nextVal(c, "seq_books");
        String sql = "INSERT INTO booklist(book_id, title, author, publisher, stock) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, b.getTitle());
            ps.setString(3, b.getAuthor());
            ps.setString(4, b.getPublisher());
            ps.setInt(5, b.getStock());
            ps.executeUpdate();
        }
        return id;
    }

    public List<Book> findAll() throws Exception {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT book_id, title, author, publisher, stock FROM booklist ORDER BY book_id";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("publisher"),
                        rs.getInt("stock")));
            }
        }
        return list;
    }

    public boolean updateStock(Connection c, int bookId, int delta) throws Exception {
        String sql = "UPDATE bookList SET stock = stock + ? WHERE book_id=? AND stock + ? >= 0";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, bookId);
            ps.setInt(3, delta);
            return ps.executeUpdate() == 1;
        }
    }
}
