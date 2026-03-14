package library;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Scanner;

public class IssueBook {

    static String url = "jdbc:mysql://localhost:3306/library_management";
    static String dbUser = "root";
    static String dbPassword = "1206";

    public static void issueBook() {

        Scanner sc = new Scanner(System.in);

        try (Connection con = DriverManager.getConnection(url, dbUser, dbPassword)) {

            int userId;
            String username = "";
            String role = "";

            // 🔹 CHECK VALID USER
            while (true) {

                System.out.print("Enter User ID: ");
                userId = sc.nextInt();

                String userQuery = "SELECT username, role FROM user WHERE id = ?";
                PreparedStatement psUser = con.prepareStatement(userQuery);
                psUser.setInt(1, userId);

                ResultSet rsUser = psUser.executeQuery();

                if (!rsUser.next()) {
                    System.out.println("Invalid User ID! Try again.");
                } else {

                    username = rsUser.getString("username");
                    role = rsUser.getString("role");

                    if (role.equalsIgnoreCase("admin")) {
                        System.out.println("Admin cannot issue books!");
                        continue;
                    }
                    break;
                }
            }

            int bookId;
            int quantity;

            // 🔹 CHECK VALID BOOK
            while (true) {

                System.out.print("Enter Book ID: ");
                bookId = sc.nextInt();

                String bookQuery = "SELECT quantity FROM books WHERE book_id = ?";
                PreparedStatement psBook = con.prepareStatement(bookQuery);
                psBook.setInt(1, bookId);

                ResultSet rsBook = psBook.executeQuery();

                if (!rsBook.next()) {
                    System.out.println("Invalid Book ID! Try again.");
                } else {

                    quantity = rsBook.getInt("quantity");

                    if (quantity <= 0) {
                        System.out.println("Book Out of Stock!");
                        return;
                    }
                    break;
                }
            }

            // 🔹 Reduce Quantity
            String updateQuery = "UPDATE books SET quantity = quantity - 1 WHERE book_id = ?";
            PreparedStatement psUpdate = con.prepareStatement(updateQuery);
            psUpdate.setInt(1, bookId);
            psUpdate.executeUpdate();

            // 🔹 Issue Date & Due Date
            LocalDateTime issueTime = LocalDateTime.now();
            LocalDateTime dueDate = issueTime.plusDays(7);

            String insertQuery = "INSERT INTO issued_books (user_id, book_id, issue_datetime, due_date) VALUES (?, ?, ?, ?)";
            PreparedStatement psInsert = con.prepareStatement(insertQuery);

            psInsert.setInt(1, userId);
            psInsert.setInt(2, bookId);
            psInsert.setObject(3, issueTime);
            psInsert.setObject(4, dueDate);

            psInsert.executeUpdate();

            System.out.println("\nBook Issued Successfully!");
            System.out.println("Issued To : " + username);
            System.out.println("Role      : " + role);
            System.out.println("Book ID   : " + bookId);
            System.out.println("Issue Date: " + issueTime);
            System.out.println("Due Date  : " + dueDate);

        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}