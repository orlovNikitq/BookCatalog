package org.example;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class BookRepository {
    // Параметры подключения
    private static final String URL =
            "jdbc:sqlserver://localhost\\HOMESERVER;" +
                    "databaseName=BookCatalog;" +
                    "encrypt=false;" +
                    "trustServerCertificate=true";

    private static final String USERNAME = "java_user4";
    private static final String PASSWORD = "JavaPass123";

    // Проверка подключения
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Ошибка подключения: " + e.getMessage());
            return false;
        }
    }

    // Получить все книги
    public List<Book> getAllBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM Book ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Book book = mapResultSetToBook(rs);
                books.add(book);
            }
        }
        return books;
    }

    // Получить книгу по ID
    public Book getBookById(int id) throws SQLException {
        String sql = "SELECT * FROM Book WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBook(rs);
                }
            }
        }
        return null;
    }

    // Добавить новую книгу
    public boolean addBook(Book book) throws SQLException {
        String sql = "INSERT INTO Book (title, author, isbn, publication_year, " +
                "genre, pages, price, in_stock) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setString(3, book.getIsbn());

            if (book.getPublicationYear() != null) {
                pstmt.setInt(4, book.getPublicationYear());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }

            pstmt.setString(5, book.getGenre());

            if (book.getPages() != null) {
                pstmt.setInt(6, book.getPages());
            } else {
                pstmt.setNull(6, Types.INTEGER);
            }

            if (book.getPrice() != null) {
                pstmt.setBigDecimal(7, book.getPrice());
            } else {
                pstmt.setNull(7, Types.DECIMAL);
            }

            pstmt.setBoolean(8, book.isInStock());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    // Обновить книгу
    public boolean updateBook(Book book) throws SQLException {
        String sql = "UPDATE Book SET title = ?, author = ?, isbn = ?, " +
                "publication_year = ?, genre = ?, pages = ?, " +
                "price = ?, in_stock = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setString(3, book.getIsbn());

            if (book.getPublicationYear() != null) {
                pstmt.setInt(4, book.getPublicationYear());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }

            pstmt.setString(5, book.getGenre());

            if (book.getPages() != null) {
                pstmt.setInt(6, book.getPages());
            } else {
                pstmt.setNull(6, Types.INTEGER);
            }

            if (book.getPrice() != null) {
                pstmt.setBigDecimal(7, book.getPrice());
            } else {
                pstmt.setNull(7, Types.DECIMAL);
            }

            pstmt.setBoolean(8, book.isInStock());
            pstmt.setInt(9, book.getId());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    // Удалить книгу
    public boolean deleteBook(int id) throws SQLException {
        String sql = "DELETE FROM Book WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    // Поиск книг по названию
    public List<Book> searchBooksByTitle(String keyword) throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM Book WHERE title LIKE ? ORDER BY title";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Book book = mapResultSetToBook(rs);
                    books.add(book);
                }
            }
        }
        return books;
    }

    // Получить статистику
    public void printStatistics() throws SQLException {
        String sql = "SELECT " +
                "COUNT(*) as total_books, " +
                "SUM(CASE WHEN in_stock = 1 THEN 1 ELSE 0 END) as in_stock, " +
                "AVG(price) as avg_price, " +
                "SUM(pages) as total_pages, " +
                "MIN(publication_year) as oldest_year, " +
                "MAX(publication_year) as newest_year " +
                "FROM Book";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                System.out.println("\n=== СТАТИСТИКА КАТАЛОГА ===");
                System.out.printf("Всего книг: %d%n", rs.getInt("total_books"));
                System.out.printf("Книг в наличии: %d%n", rs.getInt("in_stock"));
                System.out.printf("Средняя цена: %.2f ₽%n", rs.getDouble("avg_price"));
                System.out.printf("Общее количество страниц: %d%n", rs.getInt("total_pages"));
                System.out.printf("Самый старый год издания: %d%n", rs.getInt("oldest_year"));
                System.out.printf("Самый новый год издания: %d%n", rs.getInt("newest_year"));
            }
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setIsbn(rs.getString("isbn"));
        book.setPublicationYear(rs.getInt("publication_year"));
        if (rs.wasNull()) book.setPublicationYear(null);

        book.setGenre(rs.getString("genre"));
        book.setPages(rs.getInt("pages"));
        if (rs.wasNull()) book.setPages(null);

        book.setPrice(rs.getBigDecimal("price"));
        book.setInStock(rs.getBoolean("in_stock"));

        return book;
    }
}
