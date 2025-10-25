package org.example;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookService {

    // === CRUD ===
    public void addBook(Book b) throws SQLException {
        String sql = "INSERT INTO Book (Title, Author, ReleaseDate, Content) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setDate(3, b.getReleaseDate());
            ps.setString(4, b.getContent());
            ps.executeUpdate();
        }
    }

    public Book getBookById(int id) throws SQLException {
        String sql = "SELECT * FROM Book WHERE BookId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToBook(rs);
                else return null;
            }
        }
    }

    public List<Book> searchBooksByTitle(String keyword) throws SQLException {
        String sql = "SELECT * FROM Book WHERE Title LIKE ?";
        List<Book> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowToBook(rs));
            }
        }
        return list;
    }

    public List<Book> getAllBooks() throws SQLException {
        String sql = "SELECT * FROM Book";
        List<Book> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRowToBook(rs));
        }
        return list;
    }

    public boolean updateBook(Book b) throws SQLException {
        String sql = "UPDATE Book SET Title=?, Author=?, ReleaseDate=?, Content=? WHERE BookId=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setDate(3, b.getReleaseDate());
            ps.setString(4, b.getContent());
            ps.setInt(5, b.getBookId());
            int rows = ps.executeUpdate();
            return rows > 0;
        }
    }

    public boolean deleteBook(int id) throws SQLException {
        String sql = "DELETE FROM Book WHERE BookId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Book mapRowToBook(ResultSet rs) throws SQLException {
        int id = rs.getInt("BookId");
        String title = rs.getString("Title");
        String author = rs.getString("Author");
        Date rd = rs.getDate("ReleaseDate");
        String content = rs.getString("Content");
        return new Book(id, title, author, rd, content);
    }

    // === Export functions ===
    // default folder for exports
    //save exported file in exports/
    private final String EXPORT_DIR = System.getProperty("user.dir") + File.separator + "exports";

    public File exportBookToTxt(int bookId) throws SQLException, IOException {
        Book b = getBookById(bookId);
        if (b == null) return null;
        File dir = new File(EXPORT_DIR);
        if (!dir.exists()) dir.mkdirs();

        // sanitize filename
        String safeTitle = b.getTitle().replaceAll("[\\\\/:*?\"<>|]", "_");
        File out = new File(dir, String.format("%d_%s.txt", b.getBookId(), safeTitle));
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(out), "UTF-8"))) {
            writer.write("Title: " + b.getTitle() + "\n");
            writer.write("Author: " + b.getAuthor() + "\n");
            writer.write("ReleaseDate: " + (b.getReleaseDate() != null ? b.getReleaseDate().toString() : "") + "\n");
            writer.write("\n--- Content ---\n");
            writer.write(b.getContent() == null ? "" : b.getContent());
        }
        return out;
    }

    public List<File> exportAllBooksToTxt() throws SQLException, IOException {
        List<Book> books = getAllBooks();
        List<File> files = new ArrayList<>();
        File dir = new File(EXPORT_DIR);
        if (!dir.exists()) dir.mkdirs();

        for (Book b : books) {
            String safeTitle = b.getTitle().replaceAll("[\\\\/:*?\"<>|]", "_");
            File out = new File(dir, String.format("%d_%s.txt", b.getBookId(), safeTitle));
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(out), "UTF-8"))) {
                writer.write("Title: " + b.getTitle() + "\n");
                writer.write("Author: " + b.getAuthor() + "\n");
                writer.write("ReleaseDate: " + (b.getReleaseDate() != null ? b.getReleaseDate().toString() : "") + "\n");
                writer.write("\n--- Content ---\n");
                writer.write(b.getContent() == null ? "" : b.getContent());
            }
            files.add(out);
        }
        return files;
    }

    // === Auto scroll reader ===
    // Prints file content char-by-char with delayMillis (ms)
    public void autoScrollFile(File file, long delayMillis) throws IOException, InterruptedException {
        if (!file.exists()) {
            System.out.println("File not found: " + file.getAbsolutePath());
            return;
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            int ch;
            while ((ch = br.read()) != -1) {
                System.out.print((char) ch);
                Thread.sleep(delayMillis);
            }
            System.out.println();
        }
    }

    // helper to get export dir path
    public String getExportDir() {
        return EXPORT_DIR;
    }
}
