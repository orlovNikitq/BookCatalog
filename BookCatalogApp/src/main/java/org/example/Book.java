package org.example;
import java.math.BigDecimal;

public class Book {
    private int id;
    private String title;
    private String author;
    private String isbn;
    private Integer publicationYear;
    private String genre;
    private Integer pages;
    private BigDecimal price;
    private boolean inStock;

    public Book() {}

    public Book(int id, String title, String author, String isbn,
                Integer publicationYear, String genre, Integer pages,
                BigDecimal price, boolean inStock) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publicationYear = publicationYear;
        this.genre = genre;
        this.pages = pages;
        this.price = price;
        this.inStock = inStock;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public Integer getPublicationYear() { return publicationYear; }
    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public Integer getPages() { return pages; }
    public void setPages(Integer pages) { this.pages = pages; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public boolean isInStock() { return inStock; }
    public void setInStock(boolean inStock) { this.inStock = inStock; }

    @Override
    public String toString() {
        return String.format("Книга [ID: %d, Название: %s, Автор: %s, ISBN: %s, Год: %d, " +
                        "Жанр: %s, Страниц: %d, Цена: %.2f ₽, В наличии: %s]",
                id, title, author, isbn,
                publicationYear != null ? publicationYear : 0,
                genre != null ? genre : "не указан",
                pages != null ? pages : 0,
                price != null ? price.doubleValue() : 0.0,
                inStock ? "да" : "нет");
    }
}
