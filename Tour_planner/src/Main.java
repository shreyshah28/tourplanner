import java.sql.*;
import java.util.HashMap;
import java.util.Scanner;
class main {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/tour_planner", "root", "");
        System.out.println((connection != null) ? "  Connected Successfully." : " Connection Failed.");

        Reg registration = new Reg(connection);
        Destination destination = new Destination(connection);
        TravelModeS travelModeS = new TravelModeS(connection);
        Booking booking = new Booking(connection);
        availbaleTrip availbaleTrip = new availbaleTrip();
        HashMap<Integer, Booking> bookingHashMap = new HashMap<>();
        Payment payment = new Payment(connection);
        Statement statement;
        int choice = -1;
        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. User Registration & Booking");
            System.out.println("2. Admin Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            if (sc.hasNextInt()) {
                choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        String name = registration.userRegistration();

                        System.out.println("\n--- Enter Tour Choice ---");
                        System.out.println("1. Customize Your Trip");
                        System.out.println("2. Default Trip");

                        int select = -1;
                        while (true) {
                            System.out.print("Enter your choice: ");
                            if (sc.hasNextInt()) {
                                select = sc.nextInt();
                                if (select == 1 || select == 2) break;
                                else System.out.println("Please enter only 1 or 2.");
                            } else {
                                System.out.println("Invalid input! Please enter a number (1 or 2).");
                                sc.next();
                            }
                        }

                        switch (select) {
                            case 1:
                                System.out.println("\n Enter the Details Below");
                                destination.customizeTrip();
                                break;

                            case 2:
                                System.out.println("\n Available Trip packages Are:");
                                booking.d_createbookig();
                                break;
                        }
                        break;

                    case 2:
                        registration.adminLogin();
                        break;

                    case 3:
                        System.out.println("Thank you for using Travel Planner!");
                        return;

                    default:
                        System.out.println("Invalid choice! Try again.");
                }
            } else {
                System.out.println("Invalid input! Please enter a number (1, 2, or 3).");
                sc.next();
            }
        }
    }
}