package library;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

public class ReturnBook {

    static String url = "jdbc:mysql://localhost:3306/library_management";
    static String dbUser = "root";
    static String dbPassword = "1206";

    public static void returnBook() {

        Scanner sc = new Scanner(System.in);

        try (Connection con = DriverManager.getConnection(url, dbUser, dbPassword)) {

            System.out.print("Enter User ID: ");
            int userId = sc.nextInt();

            System.out.print("Enter Book ID: ");
            int bookId = sc.nextInt();

            // 🔹 Get issue details
            String query = "SELECT u.role, i.issue_datetime, i.due_date " +
                    "FROM issued_books i " +
                    "JOIN user u ON i.user_id = u.id " +
                    "WHERE i.user_id=? AND i.book_id=? AND i.return_datetime IS NULL";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, userId);
            ps.setInt(2, bookId);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.out.println("No active issue record found!");
                return;
            }

            String role = rs.getString("role");

            LocalDateTime dueDate =
                    rs.getTimestamp("due_date").toLocalDateTime();

            LocalDateTime returnDate = LocalDateTime.now();

            long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);

            double fine = 0;

            if (daysLate > 0) {
                if (role.equalsIgnoreCase("staff")) {
                    fine = daysLate * 10;   // ₹10 per day
                } else if (role.equalsIgnoreCase("student")) {
                    fine = daysLate * 20;   // ₹20 per day
                }
            }

            // 🔹 Update issued_books
            String updateIssue =
                    "UPDATE issued_books SET return_datetime=?, fine_amount=? " +
                    "WHERE user_id=? AND book_id=? AND return_datetime IS NULL";

            PreparedStatement psUpdate = con.prepareStatement(updateIssue);
            psUpdate.setObject(1, returnDate);
            psUpdate.setDouble(2, fine);
            psUpdate.setInt(3, userId);
            psUpdate.setInt(4, bookId);
            psUpdate.executeUpdate();

            // 🔹 Increase book quantity
            String updateBook =
                    "UPDATE books SET quantity = quantity + 1 WHERE book_id=?";

            PreparedStatement psBook = con.prepareStatement(updateBook);
            psBook.setInt(1, bookId);
            psBook.executeUpdate();

            System.out.println("\nBook Returned Successfully!");
            System.out.println("Role        : " + role);
            System.out.println("Days Late   : " + (daysLate > 0 ? daysLate : 0));
            System.out.println("Fine Amount : ₹" + fine);

        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}