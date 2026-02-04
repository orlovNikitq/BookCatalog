package org.example;
import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("ЗАПУСК ПРИЛОЖЕНИЯ КАТАЛОГ КНИГ");
        System.out.println("==============================");
        BookService bookService = new BookService();
        bookService.run();
    }
}
