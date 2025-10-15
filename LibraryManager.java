import java.sql.*;
import java.util.Scanner;

public class LibraryManager {
    static final String DB_URL = "jdbc:mysql://localhost:3306/library2";
    static final String USER = "root"; // your MySQL username
    static final String PASS = "8789064038Aa#"; // your MySQL password

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("=== LIBRARY MANAGEMENT SYSTEM ===");

            while (true) {
                System.out.println("\n1. Add Book");
                System.out.println("2. Add Member");
                System.out.println("3. Issue Book");
                System.out.println("4. Return Book");
                System.out.println("5. View All Books");
                System.out.println("6. Exit");
                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1 -> addBook(conn, sc);
                    case 2 -> addMember(conn, sc);
                    case 3 -> issueBook(conn, sc);
                    case 4 -> returnBook(conn, sc);
                    case 5 -> viewBooks(conn);
                    case 6 -> {
                        System.out.println("Exiting... Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again!");                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Add a new book
    static void addBook(Connection conn, Scanner sc) throws SQLException {
        sc.nextLine(); // consume newline
        System.out.print("Enter book title: ");
        String title = sc.nextLine();
        System.out.print("Enter author name: ");
        String author = sc.nextLine();
        System.out.print("Enter number of copies available: ");
        int available = sc.nextInt();

        String sql = "INSERT INTO books (title, author, available) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setInt(3, available);
            stmt.executeUpdate();
            System.out.println("✅ Book added successfully!");
        }
    }

    // Add a new member
    static void addMember(Connection conn, Scanner sc) throws SQLException {
        sc.nextLine(); // consume newline
        System.out.print("Enter member name: ");
        String name = sc.nextLine();
        System.out.print("Enter member email: ");
        String email = sc.nextLine();

        String sql = "INSERT INTO members (name, email) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.executeUpdate();
            System.out.println("✅ Member added successfully!");
        }
    }

    // Issue a book
    static void issueBook(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter Book ID: ");
        int bookId = sc.nextInt();
        System.out.print("Enter Member ID: ");
        int memberId = sc.nextInt();

        String checkSql = "SELECT available FROM books WHERE id = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, bookId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next() && rs.getInt("available") > 0) {
                String issueSql = "INSERT INTO issued_books (book_id, member_id, issue_date) VALUES (?, ?, CURDATE())";
                try (PreparedStatement issueStmt = conn.prepareStatement(issueSql)) {
                    issueStmt.setInt(1, bookId);
                    issueStmt.setInt(2, memberId);
                    issueStmt.executeUpdate();
                }
                String updateSql = "UPDATE books SET available = available - 1 WHERE id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setInt(1, bookId);
                    updateStmt.executeUpdate();
                }
                System.out.println("✅ Book issued successfully!");
            } else {
                System.out.println("❌ Book not available or invalid Book ID.");
            }
        }
    }

    // Return a book
    static void returnBook(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter Book ID: ");
        int bookId = sc.nextInt();
        System.out.print("Enter Member ID: ");
        int memberId = sc.nextInt();

        String returnSql = "UPDATE issued_books SET return_date = CURDATE() WHERE book_id = ? AND member_id = ? AND return_date IS NULL";
        try (PreparedStatement returnStmt = conn.prepareStatement(returnSql)) {
            returnStmt.setInt(1, bookId);
            returnStmt.setInt(2, memberId);
            int affected = returnStmt.executeUpdate();

            if (affected > 0) {
                String updateSql = "UPDATE books SET available = available + 1 WHERE id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setInt(1, bookId);
                    updateStmt.executeUpdate();
                }
                System.out.println("✅ Book returned successfully!");
            } else {
                System.out.println("❌ No issued record found for this member/book.");
            }
        }
    }

    // View all books
    static void viewBooks(Connection conn) throws SQLException {
        String sql = "SELECT * FROM books";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n--- BOOK LIST ---");
            System.out.printf("%-5s %-30s %-20s %-10s%n", "ID", "Title", "Author", "Available");

            while (rs.next()) {
                System.out.printf("%-5d %-30s %-20s %-10d%n",
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("available"));
            }
        }
    }
}
