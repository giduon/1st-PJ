package com.itgroup2.bean;

import java.util.Date;

public class Loan {
    private int loanId;
    private int bookId;
    private String memberName;
    private Date loanDate;
    private Date dueDate;
    private Date returnDate;

    public Loan() {}

    public int getLoanId() {return loanId;}

    public void setLoanId(int loanId) {this.loanId = loanId;}

    public int getBookId() {return bookId;}

    public void setBookId(int bookId) {this.bookId = bookId;}

    public String getMemberName() {return memberName;}

    public void setMemberName(String memberName) {this.memberName = memberName;}

    public Date getLoanDate() {return loanDate;}

    public void setLoanDate(Date loanDate) {this.loanDate = loanDate;}

    public Date getDueDate() {return dueDate;}

    public void setDueDate(Date dueDate) {this.dueDate = dueDate;}

    public Date getReturnDate() {return returnDate;}

    public void setReturnDate(Date returnDate) {this.returnDate = returnDate;}
}
