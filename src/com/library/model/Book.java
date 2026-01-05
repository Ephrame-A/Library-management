package com.library.model;

public class Book {
    private int id;
    private String isbn;
    private String title;
    private String author;
    private String category;
    private int quantity;
    private double price;

    public Book(int id, String isbn, String title, String author, String category, int quantity, double price) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { 
        if (quantity >= 0) {
            this.quantity = quantity; 
        }
    }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
