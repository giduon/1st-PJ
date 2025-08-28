package com.itgroup2.dao;

import com.itgroup2.SuperDao;
import com.itgroup2.bean.Book;
import com.itgroup2.bean.Loan;

import java.sql.Connection;
import java.sql.Date;
import java.util.List;
import java.util.Optional;

public class DataManager extends SuperDao {
    private final BookDao bookDao = new BookDao();
    private final LoanDao loanDao = new LoanDao();

    public int addBook(String title, String author, String publisher, int stock) throws Exception {
        if (title == null || title.trim().isEmpty())
            throw new IllegalArgumentException("제목은 필수입니다.");
        if (stock < 0)
            throw new IllegalArgumentException("재고는 0 이상이어야 합니다.");

        try (Connection c = getConnection()) {
            c.setAutoCommit(true);
            return bookDao.insert(c, new Book(0, title, author, publisher, stock));
        }
    }

    public List<Book> listBooks() throws Exception { return bookDao.findAll(); }
    public List<Loan> listActiveLoans() throws Exception { return loanDao.findActiveLoans(); }
    public List<Loan> listOverdues() throws Exception { return loanDao.findOverdues(); }

    public int loanBook(int bookId, String memberName, Date loanDate, Date dueDate) throws Exception {
        if (memberName == null || memberName.trim().isEmpty())
            throw new IllegalArgumentException("대출자 이름은 필수입니다.");
        if (loanDate == null || dueDate == null)
            throw new IllegalArgumentException("대여일/반납예정일은 필수입니다.");
        if (dueDate.before(loanDate))
            throw new IllegalArgumentException("반납예정일은 대여일 이후여야 합니다.");

        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                int loanId = loanDao.insert(c, bookId, memberName, loanDate, dueDate);
                boolean ok = bookDao.updateStock(c, bookId, -1);
                if (!ok) throw new RuntimeException("재고 부족/갱신 실패");
                c.commit();
                return loanId;
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    public boolean returnBook(int loanId) throws Exception {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                Optional<Integer> bookId = loanDao.findActiveLoanBookId(c, loanId);
                if (!bookId.isPresent()) return false;
                boolean marked = loanDao.markReturned(c, loanId);
                boolean restored = bookDao.updateStock(c, bookId.get(), +1);
                if (!marked || !restored) throw new RuntimeException("반납 처리 실패");
                c.commit();
                return true;
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }
}
