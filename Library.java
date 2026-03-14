package library;

import java.sql.*;
import java.util.Scanner;

public class Library {

    static String url = "jdbc:mysql://localhost:3306/library_management";
    static String dbUser = "root";
    static String dbPassword = "1206";

    // ================= DATABASE CONNECTION =================
    static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, dbUser, dbPassword);
    }

    // ================= START MENU =================
    public void start(String role) {

        try (Connection con = getConnection()) {

            Scanner sc = new Scanner(System.in);

            while (true) {

                // ================= ADMIN MENU =================
                if (role.equalsIgnoreCase("admin")) {

                    System.out.println("\n===== ADMIN MENU =====");
                    System.out.println("1. Add Book");
                    System.out.println("2. View Books");
                    System.out.println("3. Search Books");
                    System.out.println("4. Update Book Quantity");
                    System.out.println("5. Delete Book");
                    System.out.println("0. Logout");
                    System.out.print("Enter choice: ");

                    int ch = sc.nextInt();

                    switch (ch) {
                        case 1:
                            addBook(con, sc);
                            break;
                        case 2:
                            viewBooks(con);
                            break;
                        case 3:
                        	searchBook(con, sc);;
                        	break;
                        case 4:
                            updateBook(con, sc);
                            break;
                        case 5:
                            deleteBook(con, sc);
                            break;
                        case 0:
                            System.out.println("Logging out...");
                            return;
                        default:
                            System.out.println("Invalid choice!");
                    }
                }

                // ================= USER MENU =================
                else {

                    System.out.println("\n===== USER MENU =====");
                    System.out.println("1. View Books");
                    System.out.println("2. Issue Book");
                    System.out.println("3. Return Book");
                    System.out.println("4. Search Book");
                    System.out.println("0. Logout");
                    System.out.print("Enter choice: ");

                    int ch = sc.nextInt();

                    switch (ch) {
                        case 1:
                            viewBooks(con);
                            break;
                        case 2:
                            IssueBook.issueBook();
                            break;
                        case 3:
                            ReturnBook.returnBook();
                            break;
                        case 4:
                        	searchBook(con, sc);
                        	break;
                        case 0:
                            System.out.println("Logging out...");
                            return;
                        default:
                            System.out.println("Invalid choice!");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void searchBook(Connection con, Scanner sc) throws SQLException {
		
        sc.nextLine(); // clear buffer

        System.out.print("Enter Title or Author: ");
        String keyword = sc.nextLine();

        String sql = "SELECT * FROM books WHERE title LIKE ? OR  author LIKE ?";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, "%" + keyword + "%");
        ps.setString(2, "%" + keyword + "%");

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        System.out.println("\n----- SEARCH RESULT -----");

        while (rs.next()) {
            found = true;

            System.out.println(
                    rs.getInt("book_id") + " | " +
                    rs.getString("title") + " | " +
                    rs.getString("author") + " | " +
                   " | Qty: " + rs.getInt("quantity")
            );
        }

        if (!found) {
            System.out.println("No Book Found!");
        }
    }
		
	

	// ================= ADD BOOK =================
    void addBook(Connection con, Scanner sc) throws SQLException {

        sc.nextLine(); // clear buffer

        System.out.print("Enter Title: ");
        String title = sc.nextLine();

        System.out.print("Enter Author: ");
        String author = sc.nextLine();

        System.out.print("Enter Quantity: ");
        int qty = sc.nextInt();

        String sql = "INSERT INTO books (title, author, quantity) VALUES (?,?,?)";

        PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS);

        ps.setString(1, title);
        ps.setString(2, author);
        ps.setInt(3, qty);

        ps.executeUpdate();

        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) {
            System.out.println("Book Added Successfully!");
            System.out.println("Generated Book ID: " + rs.getInt(1));
        }
    }

    // ================= VIEW BOOKS =================
    void viewBooks(Connection con) throws SQLException {

        String sql = "SELECT * FROM books";
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        System.out.println("\n----- BOOK LIST -----");

        while (rs.next()) {
            System.out.println(
                    rs.getInt("book_id") + " | " +
                    rs.getString("title") + " | " +
                    rs.getString("author") + " | Qty: " +
                    rs.getInt("quantity")
            );
        }
    }

    // ================= UPDATE BOOK =================
    void updateBook(Connection con, Scanner sc) throws SQLException {

        System.out.print("Enter Book ID to Update: ");
        int id = sc.nextInt();

        System.out.print("Enter New Quantity: ");
        int qty = sc.nextInt();

        String sql = "UPDATE books SET quantity=? WHERE book_id=?";
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, qty);
        ps.setInt(2, id);

        int rows = ps.executeUpdate();

        if (rows > 0)
            System.out.println("Book Updated Successfully!");
        else
            System.out.println("Book Not Found!");
    }

    // ================= DELETE BOOK =================
    void deleteBook(Connection con, Scanner sc) throws SQLException {

        System.out.print("Enter Book ID to Delete: ");
        int id = sc.nextInt();

        String sql = "DELETE FROM books WHERE book_id=?";
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, id);

        try {
            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Book Deleted Successfully!");
            else
                System.out.println("Book Not Found!");

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Cannot delete book. It is already issued!");
        }
    }
}