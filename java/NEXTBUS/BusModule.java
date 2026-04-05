import java.sql.*;
import java.util.Scanner;

public class BusModule {

    static Scanner sc = new Scanner(System.in);

    // ================= ADD BUS (with total_seats) =================
    public static void addBus() {

        System.out.print("Bus Number: ");
        String busNumber = sc.nextLine();

        System.out.print("Source: ");
        String source = sc.nextLine();

        System.out.print("Destination: ");
        String destination = sc.nextLine();

        System.out.print("Route: ");
        String route = sc.nextLine();

        System.out.print("Timing: ");
        String timing = sc.nextLine();

        System.out.print("Total Seats: ");
        int totalSeats = sc.nextInt();
        sc.nextLine();

        String sql = "INSERT INTO buses(bus_number, source, destination, route, timing, total_seats) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, busNumber);
            ps.setString(2, source);
            ps.setString(3, destination);
            ps.setString(4, route);
            ps.setString(5, timing);
            ps.setInt(6, totalSeats);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Bus Added Successfully!");
            } else {
                System.out.println("Failed to Add Bus!");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= VIEW BUS (with available seats) =================
    public static void viewBus() {

        String sql = "SELECT * FROM buses";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;

                String busNo = rs.getString("bus_number");
                int totalSeats = rs.getInt("total_seats");
                int booked = getBookedCount(con, busNo);
                int available = totalSeats - booked;

                System.out.println("------------------------------");
                System.out.println("Bus No     : " + busNo);
                System.out.println("Source     : " + rs.getString("source"));
                System.out.println("Destination: " + rs.getString("destination"));
                System.out.println("Route      : " + rs.getString("route"));
                System.out.println("Timing     : " + rs.getString("timing"));
                System.out.println("Seats      : " + available + " / " + totalSeats + " available");
            }

            if (!found) {
                System.out.println("No Buses Available!");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= DELETE BUS =================
    public static void deleteBus() {

        System.out.print("Enter Bus Number to Delete: ");
        String busNumber = sc.nextLine();

        String delBookings = "DELETE FROM bookings WHERE bus_number=?";
        String delBus = "DELETE FROM buses WHERE bus_number=?";

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps1 = con.prepareStatement(delBookings);
            ps1.setString(1, busNumber);
            ps1.executeUpdate();

            PreparedStatement ps2 = con.prepareStatement(delBus);
            ps2.setString(1, busNumber);
            int rows = ps2.executeUpdate();

            if (rows > 0) {
                System.out.println("Bus Deleted Successfully!");
            } else {
                System.out.println("Bus Not Found!");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= SEARCH BUS =================
    public static void searchBus() {

        System.out.print("Enter Bus Number / Route / Destination: ");
        String keyword = sc.nextLine();

        String sql = "SELECT * FROM buses WHERE bus_number=? OR route LIKE ? OR destination LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, keyword);
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    String busNo = rs.getString("bus_number");
                    int totalSeats = rs.getInt("total_seats");
                    int booked = getBookedCount(con, busNo);
                    int available = totalSeats - booked;

                    System.out.println("------------------------------");
                    System.out.println("Bus No     : " + busNo);
                    System.out.println("Source     : " + rs.getString("source"));
                    System.out.println("Destination: " + rs.getString("destination"));
                    System.out.println("Route      : " + rs.getString("route"));
                    System.out.println("Timing     : " + rs.getString("timing"));
                    System.out.println("Seats      : " + available + " / " + totalSeats + " available");
                }

                if (!found) {
                    System.out.println("Sorry, Bus is not available currently!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= HELPER: Get booked seat count =================
    public static int getBookedCount(Connection con, String busNumber) throws Exception {

        String sql = "SELECT COUNT(*) FROM bookings WHERE bus_number=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, busNumber);

        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getInt(1);

        return 0;
    }
}