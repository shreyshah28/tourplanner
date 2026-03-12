import java.sql.*;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

class Reg {
    Scanner sc = new Scanner(System.in);
    String ADMIN_ID = "admin";
    String ADMIN_PASS = "admin001";
    LinkedList uselist = new LinkedList();
    int failedAttempts = 0;
    Connection con;
    Destination destination;
    private String name;
    Booking booking;

    public Reg(Connection con) throws Exception {
        this.con = con;
        this.booking= new Booking(con);
    }

    // ================= ADMIN LOGIN ==================

    void adminLogin() throws Exception {
        while (true) {  // keep asking until login successful
            System.out.print("Enter Admin ID: ");
            String id = sc.next().trim();
            System.out.print("Enter Password: ");
            String pass = sc.next().trim();

            if (id.equals(ADMIN_ID) && pass.equals(ADMIN_PASS)) {
                failedAttempts = 0;
                System.out.println("Login successful.");

                int choice1 = -1;
                do {
                    System.out.println("\n---- Admin Panel ----");
                    System.out.println("1. Show user data");
                    System.out.println("2. Remove user");
                    System.out.println("3. Update travel modes");
                    System.out.println("4. show available trip");
                    System.out.println("5. Remove available trip");
                    System.out.println("6. Add new trip");
                    System.out.println("7. all payment record");
                    System.out.println("8. view all reciept");
                    System.out.println("9.update available seats");
                    System.out.println("10. Exit");

                    try {
                        System.out.print("Enter your choice: ");
                        choice1 = sc.nextInt();
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid input! Please enter a number only.");
                        sc.nextLine();
                        continue;
                    }

                    switch (choice1) {
                        case 1:
                            try {
                                String q1 = "SELECT * FROM User";
                                PreparedStatement pst = con.prepareStatement(q1);
                                ResultSet rs = pst.executeQuery();
                                while (rs.next()) {
                                    System.out.println("User ID: " + rs.getInt(1) +
                                            " | Name: " + rs.getString(2) +
                                            " | Email: " + rs.getString(4));
                                }
                            } catch (SQLException e) {
                                System.out.println("Error fetching data: " + e.getMessage());
                            }
                            break;

                        case 2:
                            System.out.println("\n---- Remove User----");
                            removeUserById();
                            break;

                        case 3:
                            TravelModeS travelModeS = new TravelModeS(con);
                            while (true) {
                                System.out.println("1. Add travel mode");
                                System.out.println("2. Update travel mode");
                                int ch1;
                                try {
                                    System.out.print("Enter choice: ");
                                    ch1 = sc.nextInt();
                                } catch (InputMismatchException e) {
                                    System.out.println("Invalid input! Enter number only.");

                                    continue;
                                }

                                if (ch1 == 1) {
                                    travelModeS.addtravelmode();
                                    break;
                                } else if (ch1 == 2) {
                                    travelModeS.updateTravelMode();
                                    break;
                                } else {
                                    System.out.println("Invalid option. Try again.");
                                }
                            }
                            break;
                        case 4:
                            try {
                                Statement statement = con.createStatement();
                                ResultSet resultSet = statement.executeQuery("SELECT * FROM available_trip");
                                System.out.printf("%-8s %-12s %-15s %-12s %-15s %-15s %-10s %-15s%n",
                                        "Trip ID", "Source", "Destination", "Mode", "Departure", "Return", "Price", "Seats Available");
                                System.out.println("------------------------------------------------------------------------------------------------");
                                while (resultSet.next()) {
                                    System.out.printf("%-8d %-12s %-15s %-12s %-15s %-15s %-10.2f %-15d%n",
                                            resultSet.getInt("trip_id"),
                                            resultSet.getString("source"),
                                            resultSet.getString("destination"),
                                            resultSet.getString("travel_mode"),
                                            resultSet.getDate("departure_date"),
                                            resultSet.getDate("return_date"),
                                            resultSet.getDouble("price"),
                                            resultSet.getInt("seats_available"));
                                }
                            } catch (Exception e) {
                                System.out.println("Error showing trips: " + e.getMessage());
                            }
                            break;

                        case 5:
                            removeAvailableTrip();
                            break;
                        case 6:
                            addNewTrip();
                            break;
                        case 7:
                            try {
                                Statement statement = con.createStatement();
                                ResultSet resultSet = statement.executeQuery("SELECT * FROM payment");
                                System.out.printf("%-12s %-12s %-15s %-15s%n",
                                        "Booking ID", "Amount", "Mode", "Payment Date");
                                System.out.println("----------------------------------------------------------");
                                while (resultSet.next()) {
                                    System.out.printf("%-12d %-12.2f %-15s %-15s%n",
                                            resultSet.getInt("booking_id"),
                                            resultSet.getDouble("amount"),
                                            resultSet.getString("payment_mode"),
                                            resultSet.getDate("payment_date"));
                                }
                            } catch (Exception e) {
                                System.out.println("Error showing payments: " + e.getMessage());
                            }
                            break;
                        case 8:
                        {
                            Booking tempbooking=new Booking(con);
                            tempbooking.viewAllReceiptsInDatabase();
                            break;
                        }



                        case 9:
                            int sum;
                            System.out.println("enter Trip id");
                            int id1=sc.nextInt();
                            String q1="Select seats_available from available_trip where trip_id=?";
                            PreparedStatement preparedStatement = con.prepareStatement(q1);
                            preparedStatement.setInt(1,id1);
                            ResultSet resultSet = preparedStatement.executeQuery();
                            if(resultSet.next()){
                             int seats= resultSet.getInt(1);
                             while(true){
                                System.out.println("enter seats you want to reserved");
                                int rb=sc.nextInt();
                                 sum=seats-rb;
                                if(sum>0){
                                    break;
                                }
                             }
                             String q2="call update_seats_available(?,?)";
                             CallableStatement callableStatement = con.prepareCall(q2);
                             callableStatement.setInt(1,id1);
                             callableStatement.setInt(2,sum);
                             int r=callableStatement.executeUpdate();
                                System.out.println((r>0)?"updated":"failed");

                            }
                     break;

                        default:
                            System.out.println("Invalid choice! Please select 1-9.");
                            break;

                    }
                } while (choice1 != 11);

            } else {
                failedAttempts++;
                System.out.println("Invalid Admin ID or Password! (" + failedAttempts + " attempt(s))");

                // Immediately wait 5 seconds before retry
                System.out.println("Please wait 5 seconds before trying again...");
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    System.out.println("Interrupted exception");
                }
                // Loop continues asking for login again
            }
        }
    }

    // ================= REMOVE USER ==================
    // ================= REMOVE USER ==================
    public void removeUserById() {
        try {
            System.out.print("Enter the User ID to remove: ");
            int userId = sc.nextInt();

            if (userId <= 0) {
                System.out.println("Invalid User ID!");
                return;
            }
            String getPhone="SELECT uphone FROM user WHERE uid = ?";
            PreparedStatement pst1 = con.prepareStatement(getPhone);
            pst1.setInt(1, userId);
            ResultSet rs= pst1.executeQuery();
            long deletephone=0;
            if (rs.next())
            {
                deletephone=rs.getLong(1);
            }

            String query = "DELETE FROM user WHERE uid = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, userId);

            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("User with ID " + userId + " deleted successfully.");
                uselist.deleteValue(deletephone);
            } else {
                System.out.println("User ID not found.");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input! Please enter numeric User ID.");
            sc.nextLine();
        } catch (SQLException e) {
            System.out.println("Error deleting user: " + e.getMessage());
        }
    }
    // ================= ADD NEW TRIP ==================
    public void addNewTrip() {
        try {
            System.out.println("Enter trip details:");
            System.out.println("enter trip id");
            int tid=sc.nextInt();

            System.out.print("Enter source name: ");
            String source = sc.next().trim();
            if (source.isEmpty()) {
                System.out.println("Source cannot be empty!");
                return;
            }

            System.out.print("Enter destination name: ");
            String destination = sc.next().trim();
            if (destination.isEmpty()) {
                System.out.println("Destination cannot be empty!");
                return;
            }

            System.out.print("Enter travel mode: ");
            String travel_mode = sc.next().trim();
            if (travel_mode.isEmpty()) {
                System.out.println("Travel mode cannot be empty!");
                return;
            }

            System.out.print("Enter start Date (YYYY-MM-DD): ");
            Date departure_date;
            try {
                departure_date = Date.valueOf(sc.next());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid date format!");
                return;
            }

            System.out.print("Enter return Date (YYYY-MM-DD): ");
            Date return_date;
            try {
                return_date = Date.valueOf(sc.next());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid date format!");
                return;
            }

            System.out.print("Enter Cost per Person: ");
            double price = sc.nextDouble();
            if (price <= 0) {
                System.out.println("Price must be greater than 0!");
                return;
            }

            System.out.print("Enter Available Seats: ");
            int seats = sc.nextInt();
            if (seats <= 0) {
                System.out.println("Seats must be greater than 0!");
                return;
            }
            sc.nextLine();
            String sql="call insert_available_trip(?,?,?,?,?,?,?,?)";
            CallableStatement callableStatement = con.prepareCall(sql);
            callableStatement.setString(1,source);
            callableStatement.setString(2,destination);
            callableStatement.setString(3,travel_mode);
            callableStatement.setDate(4,departure_date);
            callableStatement.setDate(5,return_date);
            callableStatement.setDouble(6,price);
            callableStatement.setInt(7,seats);
            callableStatement.setInt(8,tid);
            int result=callableStatement.executeUpdate();
            System.out.println((result>0)? "success" : "failed");

//            String sql = "INSERT INTO available_trip ( source,destination,travel_mode,departure_date,return_date,price,seats_available,trip_id)" +
//                    " VALUES (?, ?, ?, ?, ?, ?, ?,?)";
//            PreparedStatement pst = con.prepareStatement(sql);
//            pst.setString(1, source);
//            pst.setString(2, destination);
//            pst.setString(3, travel_mode);
//            pst.setDate(4, departure_date);
//            pst.setDate(5, return_date);
//            pst.setDouble(6, price);
//            pst.setInt(7, seats);
//            pst.setInt(8,tid);


//            int result = pst.executeUpdate();
//            if (result > 0) {
//                System.out.println("Trip added successfully.");
//            } else {
//                System.out.println("Failed to add trip.");
//            }

        } catch (InputMismatchException e) {
            System.out.println("Invalid input! Enter correct values.");
            sc.nextLine();
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        }
    }

    // ================= REMOVE TRIP ==================
    void removeAvailableTrip() {
        try {
            System.out.println("\n==== Available trips ===");
            Statement statement = con.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT * FROM available_trip");
            System.out.printf("%-8s %-12s %-15s %-12s %-15s %-15s %-10s %-15s%n",
                    "Trip ID", "Source", "Destination", "Mode", "Departure", "Return", "Price", "Seats Available");
            System.out.println("------------------------------------------------------------------------------------------------");

            while (resultSet.next()) {
                System.out.printf("%-8d %-12s %-15s %-12s %-15s %-15s %-10.2f %-15d%n",
                        resultSet.getInt("trip_id"),
                        resultSet.getString("source"),
                        resultSet.getString("destination"),
                        resultSet.getString("travel_mode"),
                        resultSet.getDate("departure_date"),
                        resultSet.getDate("return_date"),
                        resultSet.getDouble("price"),
                        resultSet.getInt("seats_available"));
            }

            System.out.print("Enter Trip ID to remove: ");
            int trip = sc.nextInt();

            if (trip <= 0) {
                System.out.println("Invalid Trip ID!");
                return;
            }

            String sql = "DELETE FROM available_trip WHERE trip_id= ?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, trip);

            int r = pst.executeUpdate();
            if (r > 0) {
                System.out.println("Trip removed successfully.");
            } else {
                System.out.println("Trip Not Found. No Deletion Performed.");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input! Enter numeric Trip ID.");
            sc.nextLine();
        } catch (SQLException e) {
            System.out.println("Error!! " + e.getMessage());
        }
    }

    // ================= USER REGISTRATION ==================
    public String userRegistration() throws SQLException {
        try {
            con.setAutoCommit(false);

            System.out.print("Enter Name: ");
            name = sc.next().trim();
            if (name.isEmpty()) {
                System.out.println("Name cannot be empty!");
                return null;
            }

            long phone;
            while (true) {
                try {
                    System.out.print("Enter Phone Number (10 digits): ");
                    phone = sc.nextLong();
                    if (String.valueOf(phone).length() == 10) {
                        break;
                    } else {
                        System.out.println("Invalid phone number. Must be 10 digits.");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input! Enter digits only.");
                    sc.nextLine();
                }
            }

            String email = name + (int) (Math.random() * 1000) + "@gmail.com";
            System.out.println("Generating email...\nPlease wait...");
            Thread.sleep(1000);
            System.out.println("Generated Email: " + email);

            User user = new User(name, phone, email);
            uselist.insertFirst(user);

            String sql = "INSERT INTO User(uname, uphone, uemail) VALUES (?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, name);
            pst.setLong(2, phone);
            pst.setString(3, email);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("Registration successful!");
                con.commit();
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            con.rollback();
        } catch (InterruptedException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return name;
    }

}