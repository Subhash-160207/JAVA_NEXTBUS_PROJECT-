import java.sql.*;
import java.util.Scanner;

public class BookingModule {

    static Scanner sc = new Scanner(System.in);

    // ================= BOOK SEAT =================
    public static void bookSeat(String username) {

        System.out.print("Enter Bus Number: ");
        String busNo = sc.nextLine();

        try (Connection con = DBConnection.getConnection()) {

            // Check if bus exists and get total seats
            String busSql = "SELECT total_seats FROM buses WHERE bus_number=?";
            PreparedStatement busPs = con.prepareStatement(busSql);
            busPs.setString(1, busNo);
            ResultSet busRs = busPs.executeQuery();

            if (!busRs.next()) {
                System.out.println("Bus Not Found!");
                return;
            }

            int totalSeats = busRs.getInt("total_seats");
            int bookedCount = BusModule.getBookedCount(con, busNo);
            int available = totalSeats - bookedCount;

            if (available <= 0) {
                System.out.println("Sorry! No seats available. Bus is fully booked.");
                return;
            }

            // Get booked seats into a set
            String checkSql = "SELECT seat_number FROM bookings WHERE bus_number=?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setString(1, busNo);
            ResultSet checkRs = checkPs.executeQuery();

            java.util.HashSet<Integer> bookedSeats = new java.util.HashSet<>();
            while (checkRs.next()) {
                bookedSeats.add(checkRs.getInt("seat_number"));
            }

            // Display seat map
            System.out.println("\n========== SEAT MAP ==========");
            System.out.println("Total: " + totalSeats + " | Booked: " + bookedCount + " | Available: " + available);
            System.out.println("[XX] = Booked  |  [Number] = Available");
            System.out.println("------------------------------");

            for (int i = 1; i <= totalSeats; i++) {
                if (bookedSeats.contains(i)) {
                    System.out.printf("[XX] ");
                } else {
                    System.out.printf("[%02d] ", i);
                }
                if (i % 5 == 0) System.out.println();
            }
            if (totalSeats % 5 != 0) System.out.println();
            System.out.println("==============================");

            // Ask for seat number
            System.out.print("Enter Seat Number to Book: ");
            int seatNo = sc.nextInt();
            sc.nextLine();

            // Validate seat number
            if (seatNo < 1 || seatNo > totalSeats) {
                System.out.println("Invalid Seat Number! Must be between 1 and " + totalSeats);
                return;
            }

            // Check if seat is already booked
            if (bookedSeats.contains(seatNo)) {
                System.out.println("Seat " + seatNo + " is already booked! Choose another seat.");
                return;
            }

            // Book the seat
            String insertSql = "INSERT INTO bookings(username, bus_number, seat_number) VALUES (?, ?, ?)";
            PreparedStatement insertPs = con.prepareStatement(insertSql);
            insertPs.setString(1, username);
            insertPs.setString(2, busNo);
            insertPs.setInt(3, seatNo);

            insertPs.executeUpdate();
            System.out.println("Seat " + seatNo + " Booked Successfully on Bus " + busNo + "!");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= MY BOOKINGS (Booking History) =================
    public static void myBookings(String username) {

        String sql = "SELECT b.id, b.bus_number, b.seat_number, b.booking_date, " +
                     "bs.source, bs.destination, bs.timing " +
                     "FROM bookings b JOIN buses bs ON b.bus_number = bs.bus_number " +
                     "WHERE b.username=? ORDER BY b.booking_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            boolean found = false;

            System.out.println("\n--- Your Bookings ---");

            while (rs.next()) {
                found = true;
                System.out.println("------------------------------");
                System.out.println("Booking ID : " + rs.getInt("id"));
                System.out.println("Bus No     : " + rs.getString("bus_number"));
                System.out.println("Seat No    : " + rs.getInt("seat_number"));
                System.out.println("From       : " + rs.getString("source"));
                System.out.println("To         : " + rs.getString("destination"));
                System.out.println("Timing     : " + rs.getString("timing"));
                System.out.println("Booked On  : " + rs.getTimestamp("booking_date"));
            }

            if (!found) {
                System.out.println("No Bookings Found!");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= CANCEL BOOKING =================
    public static void cancel(String username) {

        // Show user's bookings first
        myBookings(username);

        System.out.print("\nEnter Booking ID to Cancel: ");
        int bookingId = sc.nextInt();
        sc.nextLine();

        String sql = "DELETE FROM bookings WHERE id=? AND username=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.setString(2, username);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Booking Cancelled Successfully!");
            } else {
                System.out.println("Booking Not Found or Not Yours!");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= VIEW ALL BOOKINGS (Admin) =================
    public static void viewAllBookings() {

        String sql = "SELECT b.id, b.username, b.bus_number, b.seat_number, b.booking_date, " +
                     "bs.source, bs.destination " +
                     "FROM bookings b JOIN buses bs ON b.bus_number = bs.bus_number " +
                     "ORDER BY b.booking_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n--- All Bookings (Admin View) ---");

            while (rs.next()) {
                found = true;
                System.out.println("------------------------------");
                System.out.println("Booking ID : " + rs.getInt("id"));
                System.out.println("User       : " + rs.getString("username"));
                System.out.println("Bus No     : " + rs.getString("bus_number"));
                System.out.println("Seat No    : " + rs.getInt("seat_number"));
                System.out.println("From       : " + rs.getString("source"));
                System.out.println("To         : " + rs.getString("destination"));
                System.out.println("Booked On  : " + rs.getTimestamp("booking_date"));
            }

            if (!found) {
                System.out.println("No Bookings Found!");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
