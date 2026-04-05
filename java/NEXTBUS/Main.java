import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n===== NEXT BUS SYSTEM =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");

            int choice = sc.nextInt();
            sc.nextLine();
            
            if (choice == 1) {
                LoginModule.register();
            } 
            else if (choice == 2) {

                String role = LoginModule.login();

                if (role == null) continue;

                while (true) {

                    if (role.equals("ADMIN")) {
                        System.out.println("\n--- ADMIN MENU ---");
                        System.out.println("1. Add Bus");
                        System.out.println("2. View Bus");
                        System.out.println("3. Delete Bus");
                        System.out.println("4. Search Bus");
                        System.out.println("5. View All Bookings");
                        System.out.println("6. Logout");

                        int ch = sc.nextInt();
                        sc.nextLine();

                        if (ch == 1) BusModule.addBus();
                        else if (ch == 2) BusModule.viewBus();
                        else if (ch == 3) BusModule.deleteBus();
                        else if (ch == 4) BusModule.searchBus();
                        else if (ch == 5) BookingModule.viewAllBookings();
                        else break;
                    } 
                    else {

                        System.out.println("\n--- USER MENU ---");
                        System.out.println("1. View Bus");
                        System.out.println("2. Search Bus");
                        System.out.println("3. Book Seat");
                        System.out.println("4. My Bookings");
                        System.out.println("5. Cancel Booking");
                        System.out.println("6. Logout");

                        int ch = sc.nextInt();
                        sc.nextLine();

                        if (ch == 1) BusModule.viewBus();
                        else if (ch == 2) BusModule.searchBus();
                        else if (ch == 3) BookingModule.bookSeat(LoginModule.loggedInUser);
                        else if (ch == 4) BookingModule.myBookings(LoginModule.loggedInUser);
                        else if (ch == 5) BookingModule.cancel(LoginModule.loggedInUser);
                        else break;
                    }
                }
            } 
            else {
                System.out.println("Thank You!");
                break;
            }
        }

        sc.close();   
    }
}






