package com.example.library;

import java.util.Date;

public class Reservation {
    private String id;
    private String readerLogin;
    private String bookTitle;
    private String bookAuthor;
    private Date dueDate;
    private boolean extended;

    // Конструкторы
    public Reservation() {}

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getReaderLogin() { return readerLogin; }
    public void setReaderLogin(String readerLogin) { this.readerLogin = readerLogin; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getBookAuthor() { return bookAuthor; }
    public void setBookAuthor(String bookAuthor) { this.bookAuthor = bookAuthor; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public boolean isExtended() { return extended; }
    public void setExtended(boolean extended) { this.extended = extended; }
}