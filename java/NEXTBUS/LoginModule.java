import java.sql.*;
import java.util.Scanner;

public class LoginModule {

    static Scanner sc = new Scanner(System.in);
    public static String loggedInUser = "";

    public static void register() {
        try {
            Connection con = DBConnection.getConnection();

            // --- Input Validation: Username ---
            System.out.print("Enter Username: ");
            String username = sc.nextLine().trim();
            if (username.isEmpty()) {
                System.out.println("Error: Username cannot be empty!");
                con.close();
                return;
            }

            // --- Duplicate Username Check ---
            String checkSql = "SELECT COUNT(*) FROM users WHERE username=?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setString(1, username);
            ResultSet checkRs = checkPs.executeQuery();
            checkRs.next();
            if (checkRs.getInt(1) > 0) {
                System.out.println("Error: Username '" + username + "' already exists! Please choose a different one.");
                checkRs.close();
                checkPs.close();
                con.close();
                return;
            }
            checkRs.close();
            checkPs.close();

            // --- Input Validation: Password ---
            System.out.print("Enter Password: ");
            String password = sc.nextLine().trim();
            if (password.isEmpty()) {
                System.out.println("Error: Password cannot be empty!");
                con.close();
                return;
            }
            if (password.length() < 4) {
                System.out.println("Error: Password must be at least 4 characters long!");
                con.close();
                return;
            }

            // --- Role Validation: Only ADMIN or USER allowed ---
            System.out.print("Enter Role (ADMIN/USER): ");
            String role = sc.nextLine().trim().toUpperCase();
            if (!role.equals("ADMIN") && !role.equals("USER")) {
                System.out.println("Error: Invalid role '" + role + "'! Only ADMIN or USER allowed.");
                con.close();
                return;
            }

            // --- Insert New User ---
            String sql = "INSERT INTO users(username, password, role) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);

            ps.executeUpdate();
            System.out.println("Registration Successful! Role assigned: " + role);

            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static String login() {
        try {
            Connection con = DBConnection.getConnection();

            // --- Input Validation: Username ---
            System.out.print("Enter Username: ");
            String username = sc.nextLine().trim();
            if (username.isEmpty()) {
                System.out.println("Error: Username cannot be empty!");
                con.close();
                return null;
            }

            // --- Input Validation: Password ---
            System.out.print("Enter Password: ");
            String password = sc.nextLine().trim();
            if (password.isEmpty()) {
                System.out.println("Error: Password cannot be empty!");
                con.close();
                return null;
            }

            String sql = "SELECT role FROM users WHERE username=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                loggedInUser = username;
                System.out.println("Login Successful! Role: " + role);
                rs.close();
                ps.close();
                con.close();
                return role;
            } else {
                System.out.println("Invalid Credentials!");
                rs.close();
                ps.close();
                con.close();
                return null;
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }
}
