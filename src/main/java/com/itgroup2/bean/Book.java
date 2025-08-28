package com.itgroup2.bean;

public class Book {
    private int bookId;
    private String title;
    private String author;
    private String publisher;
    private int stock;

    public Book() {}
    public Book(int bookId, String title, String author, String publisher, int stock) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.stock = stock;
    }

    public int getBookId() {return bookId;}

    public void setBookId(int bookId) {this.bookId = bookId;}

    public String getTitle() {return title;}

    public void setTitle(String title) {this.title = title;}

    public String getAuthor() {return author;}

    public void setAuthor(String author) {this.author = author;}

    public String getPublisher() {return publisher;}

    public void setPublisher(String publisher) {this.publisher = publisher;}

    public int getStock() {return stock;}

    public void setStock(int stock) {this.stock = stock;}

    @Override
    public String toString() {
        return String.format("#%d | %s | %s | %s | 재고:%d",
                bookId, title, author == null ? "-" : author,
                publisher == null ? "-" : publisher, stock);
    }
//
//    @Override
//    public String toString() {
//        return "Book{" +
//                "bookId=" + bookId +
//                ", title='" + title + '\'' +
//                ", author='" + author + '\'' +
//                ", publisher='" + publisher + '\'' +
//                ", stock=" + stock +
//                '}';
//    }
}
