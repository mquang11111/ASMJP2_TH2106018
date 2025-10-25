package org.example;

import java.sql.Date;

public class Book {
    private int bookId;
    private String title;
    private String author;
    private Date releaseDate; // java.sql.Date
    private String content;

    public Book() {}

    public Book(int bookId, String title, String author, Date releaseDate, String content) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.releaseDate = releaseDate;
        this.content = content;
    }

    public Book(String title, String author, Date releaseDate, String content) {
        this.title = title;
        this.author = author;
        this.releaseDate = releaseDate;
        this.content = content;
    }

    // getters / setters
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public Date getReleaseDate() { return releaseDate; }
    public void setReleaseDate(Date releaseDate) { this.releaseDate = releaseDate; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
