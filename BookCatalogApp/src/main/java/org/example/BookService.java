package org.example;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class BookService {
    private BookRepository repository;
    private Scanner scanner;

    public BookService() {
        this.repository = new BookRepository();
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        System.out.println("=== УПРАВЛЕНИЕ КАТАЛОГОМ КНИГ ===");

        // Проверяем подключение
        if (!repository.testConnection()) {
            System.out.println("Не удалось подключиться к базе данных.");
            return;
        }

        boolean exit = false;

        while (!exit) {
            printMenu();

            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();
                scanner.nextLine(); // очистка буфера

                try {
                    switch (choice) {
                        case 1 -> showAllBooks();
                        case 2 -> searchBooks();
                        case 3 -> addBook();
                        case 4 -> updateBook();
                        case 5 -> deleteBook();
                        case 6 -> showStatistics();
                        case 0 -> exit = true;
                        default -> System.out.println("Неверный выбор. Попробуйте снова.");
                    }
                } catch (SQLException e) {
                    System.err.println("Ошибка базы данных: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("Ошибка: " + e.getMessage());
                }
            } else {
                System.out.println("Неверный ввод. Пожалуйста, введите число.");
                scanner.next();
            }

            System.out.println("\nНажмите Enter для продолжения...");
            scanner.nextLine();
        }

        scanner.close();
        System.out.println("Программа завершена.");
    }

    private void printMenu() {
        System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
        System.out.println("1. Показать все книги");
        System.out.println("2. Найти книгу по названию");
        System.out.println("3. Добавить новую книгу");
        System.out.println("4. Редактировать книгу");
        System.out.println("5. Удалить книгу");
        System.out.println("6. Показать статистику");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private void showAllBooks() throws SQLException {
        List<Book> books = repository.getAllBooks();

        if (books.isEmpty()) {
            System.out.println("Каталог книг пуст.");
            return;
        }

        System.out.println("\n=== ВСЕ КНИГИ (" + books.size() + ") ===");
        System.out.printf("%-4s %-30s %-20s %-15s %-6s %-10s %-5s%n",
                "ID", "Название", "Автор", "Жанр", "Год", "Цена", "Наличие");
        System.out.println("-".repeat(100));

        for (Book book : books) {
            String inStock = book.isInStock() ? "✓" : "✗";
            System.out.printf("%-4d %-30.30s %-20.20s %-15.15s %-6d %8.2f ₽ %-5s%n",
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getGenre() != null ? book.getGenre() : "-",
                    book.getPublicationYear() != null ? book.getPublicationYear() : 0,
                    book.getPrice() != null ? book.getPrice().doubleValue() : 0.0,
                    inStock);
        }
    }

    private void searchBooks() throws SQLException {
        System.out.print("Введите ключевое слово для поиска: ");
        String keyword = scanner.nextLine();

        List<Book> books = repository.searchBooksByTitle(keyword);

        if (books.isEmpty()) {
            System.out.println("Книги не найдены.");
            return;
        }

        System.out.println("\n=== РЕЗУЛЬТАТЫ ПОИСКА (" + books.size() + ") ===");
        for (Book book : books) {
            System.out.println(book);
        }
    }

    private void addBook() throws SQLException {
        System.out.println("\n=== ДОБАВЛЕНИЕ НОВОЙ КНИГИ ===");

        Book book = new Book();

        System.out.print("Название: ");
        book.setTitle(scanner.nextLine());

        System.out.print("Автор: ");
        book.setAuthor(scanner.nextLine());

        System.out.print("ISBN: ");
        book.setIsbn(scanner.nextLine());

        System.out.print("Год издания (Enter для пропуска): ");
        String yearInput = scanner.nextLine();
        if (!yearInput.isEmpty()) {
            book.setPublicationYear(Integer.parseInt(yearInput));
        }

        System.out.print("Жанр (Enter для пропуска): ");
        String genre = scanner.nextLine();
        if (!genre.isEmpty()) {
            book.setGenre(genre);
        }

        System.out.print("Количество страниц (Enter для пропуска): ");
        String pagesInput = scanner.nextLine();
        if (!pagesInput.isEmpty()) {
            book.setPages(Integer.parseInt(pagesInput));
        }

        System.out.print("Цена (Enter для пропуска): ");
        String priceInput = scanner.nextLine();
        if (!priceInput.isEmpty()) {
            book.setPrice(new BigDecimal(priceInput));
        }

        System.out.print("В наличии (1 - да, 0 - нет): ");
        book.setInStock(scanner.nextInt() == 1);
        scanner.nextLine();

        if (repository.addBook(book)) {
            System.out.println("Книга успешно добавлена!");
        } else {
            System.out.println("Ошибка при добавлении книги.");
        }
    }

    private void updateBook() throws SQLException {
        System.out.print("Введите ID книги для редактирования: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        Book book = repository.getBookById(id);
        if (book == null) {
            System.out.println("Книга с ID=" + id + " не найдена.");
            return;
        }

        System.out.println("\n=== РЕДАКТИРОВАНИЕ КНИГИ ===");
        System.out.println("Текущие данные: " + book);
        System.out.println("(Оставьте поле пустым, чтобы не изменять)");

        System.out.print("Новое название: ");
        String title = scanner.nextLine();
        if (!title.isEmpty()) book.setTitle(title);

        System.out.print("Новый автор: ");
        String author = scanner.nextLine();
        if (!author.isEmpty()) book.setAuthor(author);

        System.out.print("Новый ISBN: ");
        String isbn = scanner.nextLine();
        if (!isbn.isEmpty()) book.setIsbn(isbn);

        System.out.print("Новый год издания: ");
        String yearInput = scanner.nextLine();
        if (!yearInput.isEmpty()) {
            book.setPublicationYear(Integer.parseInt(yearInput));
        }

        System.out.print("Новый жанр: ");
        String genre = scanner.nextLine();
        if (!genre.isEmpty()) book.setGenre(genre);

        System.out.print("Новое количество страниц: ");
        String pagesInput = scanner.nextLine();
        if (!pagesInput.isEmpty()) {
            book.setPages(Integer.parseInt(pagesInput));
        }

        System.out.print("Новая цена: ");
        String priceInput = scanner.nextLine();
        if (!priceInput.isEmpty()) {
            book.setPrice(new BigDecimal(priceInput));
        }

        System.out.print("В наличии (1 - да, 0 - нет, Enter - не изменять): ");
        String stockInput = scanner.nextLine();
        if (!stockInput.isEmpty()) {
            book.setInStock(stockInput.equals("1"));
        }

        if (repository.updateBook(book)) {
            System.out.println("Книга успешно обновлена!");
        } else {
            System.out.println("Ошибка при обновлении книги.");
        }
    }

    private void deleteBook() throws SQLException {
        System.out.print("Введите ID книги для удаления: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Вы уверены? (y/n): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("y")) {
            if (repository.deleteBook(id)) {
                System.out.println("Книга успешно удалена!");
            } else {
                System.out.println("Книга не найдена или ошибка при удалении.");
            }
        }
    }

    private void showStatistics() throws SQLException {
        repository.printStatistics();
    }

    private void testConnection() {
        if (repository.testConnection()) {
            System.out.println("Подключение активно!");
        }
    }
}
