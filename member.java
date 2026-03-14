package library;

import java.sql.*;
import java.util.Scanner;

public class member {

    static Connection getConnection() throws Exception {
        String url = "jdbc:mysql://localhost:3306/library_management"; 
        String user = "root";
        String password = "1206";
        return DriverManager.getConnection(url, user, password);
    }

    //  REGISTER METHOD
    public void register() {

        Scanner sc = new Scanner(System.in);

        try (Connection con = getConnection()) {

            System.out.print("Enter Username: ");
            String username = sc.nextLine();

            System.out.print("Enter Password: ");
            String pwd = sc.nextLine();

            System.out.print("Enter Role (student/staff/admin): ");
            String role = sc.nextLine();

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO user (username, password, role) VALUES (?,?,?)",
                    Statement. RETURN_GENERATED_KEYS);

            ps.setString(1, username);
            ps.setString(2, pwd);
            ps.setString(3, role);

            ps.executeUpdate();

            // 🔹 Show Generated ID
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                System.out.println("✅ Registration Successful!");
                System.out.println("Your User ID is: " + id);
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // 🔹 LOGIN METHOD
    public String login() {

        Scanner sc = new Scanner(System.in);

        try (Connection con = getConnection()) {

            System.out.print("Enter User ID: ");
            int id = sc.nextInt();
            sc.nextLine(); // clear buffer

            System.out.print("Enter Password: ");
            String pwd = sc.nextLine();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM user WHERE id=? AND password=?");

            ps.setInt(1, id);
            ps.setString(2, pwd);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String role = rs.getString("role");
                String username = rs.getString("username");

                System.out.println("✅ Login Successful!");
                System.out.println("Welcome " + username);
                System.out.println("User Role " +role);

                return role;  // important for Library class
            } else {
                System.out.println("❌ Invalid ID or Password");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        return null;
    }
}