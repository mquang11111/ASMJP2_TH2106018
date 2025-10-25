package org.example;

import java.io.File;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final BookService service = new BookService();

    public static void main(String[] args) {
        int choice;
        do {
            printMenu();
            choice = readInt("👉 Enter choice: ");
            try {
                switch (choice) {
                    case 1 -> addBook();
                    case 2 -> viewBookById();
                    case 3 -> searchBooksByName();
                    case 4 -> viewAllBooks();
                    case 5 -> updateBook();
                    case 6 -> deleteBook();
                    case 7 -> exportSingleBook();
                    case 8 -> exportAllBooks();
                    case 9 -> autoScrollExportedFile();
                    case 0 -> System.out.println("👋 Goodbye!");
                    default -> System.out.println("⚠️ Invalid choice!");
                }
            } catch (SQLException | IOException | InterruptedException e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        } while (choice != 0);
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n===== 📚 BOOK MANAGEMENT SYSTEM =====");
        System.out.println("1. Add new book");
        System.out.println("2. View book by ID");
        System.out.println("3. Search books by title");
        System.out.println("4. Display all books");
        System.out.println("5. Update book");
        System.out.println("6. Delete book");
        System.out.println("7. Export single book (.txt)");
        System.out.println("8. Export all books (.txt)");
        System.out.println("9. Auto-scroll read exported file");
        System.out.println("0. Exit");
    }

    // === 1. Add new book ===
    private static void addBook() throws SQLException {
        System.out.println("\n--- Add New Book ---");
        String title = readLine("Title: ");
        String author = readLine("Author: ");
        String dateStr = readLine("Release date (yyyy-MM-dd) or leave blank: ");
        Date rd = dateStr.isBlank() ? null : Date.valueOf(LocalDate.parse(dateStr));

        System.out.println("Enter content (end with empty line):");
        StringBuilder sb = new StringBuilder();
        while (true) {
            String line = sc.nextLine();
            if (line.isEmpty()) break;
            sb.append(line).append(System.lineSeparator());
        }

        Book b = new Book(title, author, rd, sb.toString());
        service.addBook(b);
        System.out.println("✅ Book added successfully!");
    }

    // === 2. View book by ID ===
    private static void viewBookById() throws SQLException {
        int id = readInt("Enter Book ID: ");
        Book b = service.getBookById(id);
        if (b == null) {
            System.out.println("⚠️ Book not found!");
            return;
        }
        printBookDetail(b);
    }

    // === 3. Search by title ===
    private static void searchBooksByName() throws SQLException {
        String kw = readLine("Enter title keyword: ");
        List<Book> found = service.searchBooksByTitle(kw);
        if (found.isEmpty()) {
            System.out.println("⚠️ No books found!");
            return;
        }
        printBookTableHeader();
        for (Book b : found) printBookRow(b);
        printBookTableFooter();
    }

    // === 4. Display all ===
    private static void viewAllBooks() throws SQLException {
        List<Book> all = service.getAllBooks();
        if (all.isEmpty()) {
            System.out.println("⚠️ No books in database!");
            return;
        }
        printBookTableHeader();
        for (Book b : all) printBookRow(b);
        printBookTableFooter();
    }

    // === 5. Update book ===
    private static void updateBook() throws SQLException {
        int id = readInt("Enter Book ID to update: ");
        Book existing = service.getBookById(id);
        if (existing == null) {
            System.out.println("⚠️ Book not found!");
            return;
        }

        System.out.println("Leave blank to keep current value.");
        String title = readLine("Title [" + existing.getTitle() + "]: ");
        String author = readLine("Author [" + existing.getAuthor() + "]: ");
        String dateStr = readLine("Release date (yyyy-MM-dd) [" +
                (existing.getReleaseDate() != null ? existing.getReleaseDate().toString() : "") + "]: ");
        Date rd = dateStr.isBlank() ? existing.getReleaseDate() : Date.valueOf(LocalDate.parse(dateStr));

        System.out.println("Enter new content (end with empty line, leave empty to keep current):");
        StringBuilder sb = new StringBuilder();
        while (true) {
            String line = sc.nextLine();
            if (line.isEmpty()) break;
            sb.append(line).append(System.lineSeparator());
        }
        String content = sb.length() == 0 ? existing.getContent() : sb.toString();

        Book updated = new Book(id,
                title.isBlank() ? existing.getTitle() : title,
                author.isBlank() ? existing.getAuthor() : author,
                rd,
                content);
        boolean ok = service.updateBook(updated);
        System.out.println(ok ? "✅ Updated successfully!" : "❌ Update failed!");
    }

    // === 6. Delete book ===
    private static void deleteBook() throws SQLException {
        int id = readInt("Enter Book ID to delete: ");
        boolean ok = service.deleteBook(id);
        System.out.println(ok ? "🗑️ Deleted successfully!" : "⚠️ Not found!");
    }

    // === 7. Export single ===
    private static void exportSingleBook() throws SQLException, IOException {
        int id = readInt("Enter Book ID to export: ");
        File f = service.exportBookToTxt(id);
        if (f == null) System.out.println("⚠️ Book not found!");
        else System.out.println("📁 Exported to: " + f.getAbsolutePath());
    }

    // === 8. Export all ===
    private static void exportAllBooks() throws SQLException, IOException {
        List<File> files = service.exportAllBooksToTxt();
        System.out.println("📦 Exported " + files.size() + " file(s) to: " + service.getExportDir());
    }

    // === 9. Auto-scroll file ===
    private static void autoScrollExportedFile() throws IOException, InterruptedException {
        String folder = service.getExportDir();
        System.out.println("Exports folder: " + folder);
        String fname = readLine("Enter exported filename (e.g. 1_Lập Trình C.txt): ");
        File f = new File(folder, fname);
        if (!f.exists()) {
            System.out.println("⚠️ File not found!");
            return;
        }
        long delay = readLong("Enter delay per character (ms): ");
        System.out.println("\n--- Start Auto Scroll ---\n");
        service.autoScrollFile(f, delay);
        System.out.println("\n--- End ---\n");
    }

    // === Helpers ===
    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("⚠️ Invalid number, try again!");
            }
        }
    }

    private static long readLong(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Long.parseLong(sc.nextLine());
            } catch (Exception e) {
                System.out.println("⚠️ Invalid number, try again!");
            }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }

    // === Table printing ===
    private static void printBookTableHeader() {
        System.out.println("+-------+---------------------------+----------------------+--------------+");
        System.out.printf("| %-5s | %-25s | %-20s | %-12s |\n", "ID", "Title", "Author", "Release Date");
        System.out.println("+-------+---------------------------+----------------------+--------------+");
    }

    private static void printBookRow(Book b) {
        System.out.printf("| %-5d | %-25s | %-20s | %-12s |\n",
                b.getBookId(),
                truncate(b.getTitle(), 25),
                truncate(b.getAuthor(), 20),
                (b.getReleaseDate() != null ? b.getReleaseDate().toString() : ""));
    }

    private static void printBookTableFooter() {
        System.out.println("+-------+---------------------------+----------------------+--------------+");
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() > maxLen ? text.substring(0, maxLen - 3) + "..." : text;
    }

    // === Detailed print ===
    private static void printBookDetail(Book b) {
        System.out.println("\n--- Book Detail ---");
        System.out.println("ID: " + b.getBookId());
        System.out.println("Title: " + b.getTitle());
        System.out.println("Author: " + b.getAuthor());
        System.out.println("Release Date: " +
                (b.getReleaseDate() != null ? b.getReleaseDate().toString() : ""));
        System.out.println("Content:\n" + b.getContent());
    }
}
