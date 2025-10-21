import java.sql.*;
import java.util.Scanner;

public class LibraryManagementSystem {
    // Database credentials
    static final String URL = "jdbc:mysql://localhost:3306/librarydb";
    static final String USER = "root";
    static final String PASS = "Urv@2509"; // <-- Replace with your actual password

    private Connection conn;
    private Scanner sc;

    public LibraryManagementSystem() {
        sc = new Scanner(System.in); // Always initialize Scanner
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Explicitly load driver
            conn = DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            System.err.println("Database connection failed. Please check credentials and DB status.");
            e.printStackTrace();
            System.exit(1); // Exit if DB connection fails
        }
    }

    // Add a new book
    public void addBook() {
        System.out.print("Enter book title: ");
        String title = sc.nextLine();
        System.out.print("Enter author name: ");
        String author = sc.nextLine();

        String sql = "INSERT INTO books (title, author) VALUES (?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, title);
            pst.setString(2, author);
            pst.executeUpdate();
            System.out.println("✅ Book added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View all books
    public void viewBooks() {
        String sql = "SELECT * FROM books";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n📚 Available Books:");
            System.out.println("ID | Title | Author | Issued");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s\n",
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getBoolean("isIssued") ? "Yes" : "No");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Issue a book
    public void issueBook() {
        System.out.print("Enter book ID to issue: ");
        int id = sc.nextInt();
        sc.nextLine();

        String check = "SELECT * FROM books WHERE id=? AND isIssued=FALSE";
        String update = "UPDATE books SET isIssued=TRUE WHERE id=?";

        try (PreparedStatement pstCheck = conn.prepareStatement(check);
             PreparedStatement pstUpdate = conn.prepareStatement(update)) {
            pstCheck.setInt(1, id);
            ResultSet rs = pstCheck.executeQuery();
            if (rs.next()) {
                pstUpdate.setInt(1, id);
                pstUpdate.executeUpdate();
                System.out.println("✅ Book issued successfully!");
            } else {
                System.out.println("⚠️ Book not available or already issued.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Return a book
    public void returnBook() {
        System.out.print("Enter book ID to return: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE books SET isIssued=FALSE WHERE id=?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            int rows = pst.executeUpdate();
            if (rows > 0)
                System.out.println("✅ Book returned successfully!");
            else
                System.out.println("⚠️ Book ID not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Main menu
    public void menu() {
        int choice;
        do {
            System.out.println("\n===== 📖 Library Management System =====");
            System.out.println("1. Add Book");
            System.out.println("2. View Books");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: addBook(); break;
                case 2: viewBooks(); break;
                case 3: issueBook(); break;
                case 4: returnBook(); break;
                case 5: System.out.println("👋 Exiting..."); break;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 5);
    }

    public static void main(String[] args) {
        LibraryManagementSystem lib = new LibraryManagementSystem();
        lib.menu();
    }
}
