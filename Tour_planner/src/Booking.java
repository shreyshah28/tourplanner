import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;


class Booking extends BaseBooking {
    int destinationId;
    int travelModeId;
    long phone;
    double cost;
    HashMap<Integer, Booking> bookingHashMap;
    Date edate;
    static int Trip_id;
    Payment p;

    public Booking(Connection connection) {
        super(connection);
        this.bookingHashMap = new HashMap<>();
        this.p = new Payment(connection);
    }

    void selectuser(String name) throws SQLException {
        String sql = "select uid from User where uname= ?";
        PreparedStatement pst = connection.prepareStatement(sql);
        pst.setString(1, name);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            userId = rs.getInt(1);
        }
    }
    // for select the destination
    void selectDestination() throws SQLException {
        Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery("SELECT * FROM destinations");

        System.out.println("AVAILABLE DESTINATION LIST IS:");
        Set<Integer> validIds = new HashSet<>();

        while (rs.next()) {
            int id = rs.getInt("d_id");
            String name = rs.getString("dname");
            validIds.add(id);
            System.out.println(id + " " + name);
        }

        while (true) {
            System.out.print("Enter Destination Id: ");
            if (sc.hasNextInt()) {
                int inputId = sc.nextInt();
                if (validIds.contains(inputId)) {
                    destinationId = inputId;
                    break;
                } else {
                    System.out.println("Invalid destination id! Please choose from the list above.");
                }
            } else {
                System.out.println("Invalid input! Please enter digits only.");
                sc.next();
            }
        }
    }
    // select the   default booking  travel mode
    void selectTravelMode() throws SQLException {
        Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery("SELECT * FROM travel_modes");

        System.out.println("Available Travel Modes:");
        Set<Integer> validModeIds = new HashSet<>();

        while (rs.next()) {
            int id = rs.getInt("mode_id");
            String name = rs.getString("mode_name");
            validModeIds.add(id);
            System.out.println(id + " " + name);
        }

        while (true) {
            System.out.print("Enter Travel Mode Id: ");
            if (sc.hasNextInt()) {
                int inputId = sc.nextInt();
                if (validModeIds.contains(inputId)) {
                    travelModeId = inputId;
                    break;
                } else {
                    System.out.println("Invalid travel mode id! Please choose from the list above.");
                }
            } else {
                System.out.println("Invalid input! Please enter numbers only.");
                sc.next();
            }
        }
    }
    //  insert the dates
    void askTravelDates() {
        while (true) {
            System.out.print("Enter Travel Start Date (YYYY-MM-DD): ");
            travelDate = sc.next();

            System.out.print("Enter Travel End Date (YYYY-MM-DD): ");
            String endInput = sc.next();

            if (!isValidFormat(travelDate) || !isValidFormat(endInput)) {
                System.out.println(" Dates must contain only digits and '-' (e.g., 2025-08-20).");
                continue;
            }

            try {
                LocalDate today = LocalDate.now();
                LocalDate startDate = LocalDate.parse(travelDate);
                LocalDate endDate = LocalDate.parse(endInput);

                if (startDate.isBefore(today)) {
                    System.out.println(" Start date cannot be in the past.");
                    continue;
                }

                if (startDate.isEqual(endDate)) {
                    System.out.println(" Start date and End date must be different.");
                    continue;
                }

                if (endDate.isBefore(startDate)) {
                    System.out.println(" End date must be after Start date.");
                    continue;
                }

                travelDate = startDate.toString();
                edate = Date.valueOf(endDate);
                System.out.println("✔ Dates saved successfully!");
                break;

            } catch (DateTimeParseException e) {
                System.out.println(" Invalid date format! Use YYYY-MM-DD.");
            }
        }
    }

// validation
    boolean isValidFormat(String input) {
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            if (!(Character.isDigit(ch) || ch == '-')) {
                return false;
            }
        }
        return true;
    }
   // for customized trip
    public void enterTravelDetails() {
        while (true) {
            System.out.print("Enter Travel Start Date (YYYY-MM-DD): ");
            String dateInput = sc.next();
            System.out.print("Enter Travel End Date (YYYY-MM-DD): ");
            edate = Date.valueOf(sc.next());

            boolean valid = true;
            for (int i = 0; i < dateInput.length(); i++) {
                char ch = dateInput.charAt(i);
                if (!(Character.isDigit(ch) || ch == '-')) {
                    valid = false;
                    break;
                }
            }

            if (valid) {
                travelDate = dateInput;
                break;
            } else {
                System.out.println("Please enter date using only digits and '-' (like 2025-08-18)");
            }
        }

        while (true) {
            System.out.print("Enter Number of People: ");
            if (sc.hasNextInt()) {
                people = sc.nextInt();
                if (people > 0) {
                    break;
                } else {
                    System.out.println(" Number of people must be greater than 0.");
                }
            } else {
                System.out.println(" Enter only numbers!");
                sc.next();
            }
        }
    }
    // calculate the default trip calculate the amount
    int defaultpeople() {
        while (true) {
            System.out.print("Enter Number of People to calculate Amount: ");
            if (sc.hasNextInt()) {
                people = sc.nextInt();
                if (people > 0) {
                    break;
                } else {
                    System.out.println(" Number of people must be greater than 0.");
                }
            } else {
                System.out.println(" Enter only numbers!");
                sc.next();
            }
        }
        return people;
    }
         // verify the name and userId
    public void setUserId() throws SQLException {
        while (true) {
            System.out.print("Enter your Name To verify: ");
            String name = sc.next();

            boolean valid = true;
            for (char c : name.toCharArray()) {
                if (!Character.isLetter(c)) {
                    valid = false;
                    break;
                }
            }
            if (!valid) {
                System.out.println("Invalid name! Please use only alphabets (A-Z or a-z).");
                continue;
            }

            String q1 = "SELECT uid FROM User WHERE uname = ?";
            PreparedStatement pst = connection.prepareStatement(q1);
            pst.setString(1, name);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                userId = rs.getInt(1);
                bookingId = userId;
                System.out.println(" User found. UserId = " + userId);
                break;
            } else {
                System.out.println(" No user found with this name. Please try again.");
            }
        }
    }
    // all the details customized trip set
    int createBooking() throws Exception {
        setUserId();
        Trip_id = setBookingId();
        selectDestination();
        selectTravelMode();
        enterTravelDetails();
        confirmBooking();
        printDetails();
        return Trip_id;
    }
    // for the create booking from the date
    int createBooking(String startDate, String endDate) throws Exception {
        setUserId();
        Trip_id = setBookingId();
        selectDestination();
        selectTravelMode();
        this.travelDate = startDate;
        this.edate = Date.valueOf(endDate);

        while (true) {
            System.out.println("enter no of people");
            if (sc.hasNextInt()) {
                people = sc.nextInt();
                if (people > 0) {
                    break;
                } else {
                    System.out.println("number of people must be greater than 0");
                }
            } else {
                System.out.println("enter numbers");
                sc.next();
            }
        }
        confirmBooking();
        printDetails();
        return Trip_id;
    }
     // upadte seats after the customized booking
    private void updateSeats(int tripId, int people) throws SQLException {
        String sql = "UPDATE available_trip SET seats_available = seats_available - ? WHERE trip_id = ?";
        try (PreparedStatement updateSeatsStmt = connection.prepareStatement(sql)) {
            updateSeatsStmt.setInt(1, people);
            updateSeatsStmt.setInt(2, tripId);
            updateSeatsStmt.executeUpdate();
        }
    }
    //  for the facthing the BookingID's
    int setBookingId() throws Exception {
        Statement stmt = connection.createStatement();
        System.out.println("\n--- Available Trip Packages ---");

        String sql = "SELECT * FROM available_trip";
        ResultSet rs = stmt.executeQuery(sql);
        Set<Integer> validDestIds = new HashSet<>();

        System.out.printf("%-8s %-12s %-15s %-12s %-15s %-15s %-10s %-15s%n",
                "Trip ID", "Source", "Destination", "Mode", "Departure", "Return", "Price", "Seats Available");


        System.out.println("------------------------------------------------------------------------------------------------");

        while (rs.next()) {
            int tripId = rs.getInt("trip_id");
            validDestIds.add(tripId);
            System.out.printf("%-8d %-12s %-15s %-12s %-15s %-15s %-10.2f %-15d%n",
                    rs.getInt("trip_id"),
                    rs.getString("source"),
                    rs.getString("destination"),
                    rs.getString("travel_mode"),
                    rs.getDate("departure_date"),
                    rs.getDate("return_date"),
                    rs.getDouble("price"),
                    rs.getInt("seats_available"));
        }

        while (true) {
            System.out.print("Enter Trip id :");
            Trip_id = sc.nextInt();
            if (validDestIds.contains(Trip_id)) {
                break;
            } else {
                System.out.println(" Invalid Trip ID! Please enter a valid one from the list above.");
            }
        }
        System.out.println("Selected Trip id is:" + Trip_id);
        return Trip_id;
    }
  //    for creating the default trip booking
    void d_createbookig() throws Exception {
        try {
            // Check auto-commit status first
            boolean autoCommit = connection.getAutoCommit();
            System.out.println("Auto-commit status: " + autoCommit);

            Trip_id = setBookingId();
            setUserId();
            bookingId = generateUniqueBookingId();

            askTravelDates();

            String sql2 = "select * from available_trip where trip_id=?";
            PreparedStatement pst2 = connection.prepareStatement(sql2);
            pst2.setInt(1, Trip_id);
            ResultSet rs2 = pst2.executeQuery();

            if (rs2.next()) {
                String dName = rs2.getString("destination");
                destinationId = Trip_id;
            } else {
                System.out.println(" No trip found with id: " + Trip_id);
                return;
            }

            selectTravelMode();
            people = defaultpeople();

            String sql = "INSERT INTO booking(booking_id, destination_id, people, status, travel_date, travel_mode_id, user_id, trip_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement bookingStmt = connection.prepareStatement(sql);

            // Set parameters in correct order
            bookingStmt.setInt(1, bookingId);
            bookingStmt.setInt(2, destinationId);
            bookingStmt.setInt(3, people);
            bookingStmt.setString(4, "confirmed");
            bookingStmt.setString(5, travelDate);
            bookingStmt.setInt(6, travelModeId);
            bookingStmt.setInt(7, userId);
            bookingStmt.setInt(8, Trip_id);
            int r = bookingStmt.executeUpdate();

            if (r > 0) {
                System.out.println("Booking inserted successfully into database!");

                if (!autoCommit) {
                    connection.commit();
                    System.out.println("Transaction committed to database");
                }

                d_print();
                phone = getValidPhone(sc);
                p.makePayment(phone);
                d_generateReceipt(bookingId);
                uploadReceiptToDatabase(bookingId);
            } else {
                System.out.println("Booking insertion failed - no rows affected");
                if (!autoCommit) {
                    connection.rollback();
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error in d_createbookig: " + e.getMessage());
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Error Code: " + e.getErrorCode());

            if (!connection.getAutoCommit()) {
                connection.rollback();
                System.out.println("Transaction rolled back due to error");
            }
            throw e;
        }
    }
    // Add this method to generate unique booking IDs
    private int generateUniqueBookingId() throws SQLException {
        String sql = "SELECT MAX(booking_id) FROM booking";
        PreparedStatement pst = connection.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) + 1;
        }
        return 1;
    }
    // in the default trip show the destination
    private  int getDestinatioIDByN(String destinationName)  throws Exception
    {
        String sql="SELECT d_id FROM destinations WHERE dname= ?";
        PreparedStatement pst1=connection.prepareStatement(sql);
        pst1.setString(1,destinationName);
        ResultSet resultSet = pst1.executeQuery();
        if(resultSet.next())
        {
            return resultSet.getInt("d_id");
        }
        return -1;
    }
       // validation of the phone
    private static long getValidPhone(Scanner sc) {
        long phone;
        while (true) {
            System.out.print("Please Confirm With Your Number: ");
            if (sc.hasNextLong()) {
                phone = sc.nextLong();
                break;
            } else {
                System.out.println("Invalid phone number! Please enter digits only.");
                sc.next();
            }
        }
        return phone;
    }
      // entry in the database
    void confirmBooking() throws Exception {
        try {
            connection.setAutoCommit(false);

            String sql = "INSERT INTO booking(booking_id,destination_id,people,status,travel_date,travel_mode_id,user_id,trip_id) VALUES (?, ?, ?, ?, ?, ?, ?,?)";
            PreparedStatement bookingStmt = connection.prepareStatement(sql);
            bookingStmt.setInt(1, bookingId);
            bookingStmt.setInt(7, userId);
            bookingStmt.setInt(2, destinationId);
            bookingStmt.setInt(6, travelModeId);
            bookingStmt.setString(5, travelDate);
            bookingStmt.setInt(8, Trip_id);

            bookingStmt.setInt(3, people);
            bookingStmt.setString(4, "confirmed");
            bookingStmt.executeUpdate();

            updateSeats(Trip_id, people);
            connection.commit();
            System.out.println("Booking confirmed successfully!");
            bookingHashMap.put(bookingId, this);

        } catch (SQLException e) {
            connection.rollback();
            throw new Exception("Booking confirmation failed: " + e.getMessage());
        } finally {
            connection.setAutoCommit(true);
        }
    }
    //  generate the receipt name
    void generateReceipt(int bookingId) {
        try {
            String sql = "SELECT b.*, u.uname, u.uphone, u.uemail, " +
                    "d.dname, t.mode_name, at.price " +
                    "FROM booking b " +
                    "JOIN User u ON b.user_id = u.uid " +
                    "JOIN destinations d ON b.destination_id = d.d_id " +
                    "JOIN travel_modes t ON b.travel_mode_id = t.mode_id " +
                    "JOIN available_trip at ON b.trip_id = at.trip_id " +
                    "WHERE b.booking_id = ?";
            PreparedStatement pst = connection.prepareStatement(sql);
            pst.setInt(1, bookingId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String fileName = "Receipt_" + bookingId + ".txt";
                createReceiptFile(fileName, rs);


                System.out.println("✓ Receipt file created: " + fileName);
                uploadReceiptToDatabase(bookingId);
            }
        } catch (Exception e) {
            System.out.println("Error generating receipt---------------------------------: ");
        }
    }
     //   create the recpipt for the .txt file and database upload
    private void createReceiptFile(String fileName, ResultSet rs) throws SQLException, IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            bw.write("====================================");
            bw.newLine();
            bw.write("         TRAVEL BOOKING RECEIPT     ");
            bw.newLine();
            bw.write("====================================");
            bw.newLine();
            bw.newLine();

            bw.write("Booking ID: " + rs.getInt("booking_id"));
            bw.newLine();
            bw.write("Date: " + new Date(System.currentTimeMillis()));
            bw.newLine();
            bw.newLine();

            bw.write("---------- CUSTOMER DETAILS ----------");
            bw.newLine();
            bw.write("Name: " + rs.getString("uname"));
            bw.newLine();
            bw.write("Phone: " + rs.getLong("uphone"));
            bw.newLine();
            bw.write("Email: " + rs.getString("uemail"));
            bw.newLine();
            bw.newLine();

            bw.write("---------- TRAVEL DETAILS -----------");
            bw.newLine();
            bw.write("Destination: " + rs.getString("dname"));
            bw.newLine();
            bw.write("Travel Mode: " + rs.getString("mode_name"));
            bw.newLine();
            bw.write("Travel Date: " + rs.getDate("travel_date"));
            bw.newLine();
            bw.write("Number of People: " + rs.getInt("people"));
            bw.newLine();
            bw.newLine();

            bw.write("---------- PAYMENT DETAILS -----------");
            bw.newLine();
            double price = rs.getDouble("price");
            int people = rs.getInt("people");
            bw.write("Price per Person: ₹" + price);
            bw.newLine();
            bw.write("Total Amount: ₹" + (price * people));
            bw.newLine();
            bw.newLine();

            bw.write("====================================");
            bw.newLine();
            bw.write("    Thank you for your booking!     ");
            bw.newLine();
            bw.write("        Have a safe journey!        ");
            bw.newLine();
            bw.write("====================================");
            bw.newLine();
        }
    }
     // upload receipt file to the dataabse
    public void uploadReceiptToDatabase(int bookingId) {
        try {
            // 1. First check database connection
            if (connection == null || connection.isClosed()) {
                System.out.println(" Database connection is not available.");
                return;
            }

            String fileName = "Receipt_" + bookingId + ".txt";
            File receiptFile = new File(fileName);

            // 2. Check if receipt file exists
            if (!receiptFile.exists()) {
                System.out.println(" Receipt file not found: " + fileName);
                System.out.println(" File path: " + receiptFile.getAbsolutePath());
                return;
            }

            System.out.println("✓ File found: " + fileName + " (" + receiptFile.length() + " bytes)");

            // 3. Find the latest payment for this booking
            String paymentIdSql = "SELECT payment_id FROM payment WHERE booking_id = ? ORDER BY payment_id DESC LIMIT 1";

            try (PreparedStatement paymentStmt = connection.prepareStatement(paymentIdSql)) {
                paymentStmt.setInt(1, bookingId);

                try (ResultSet paymentRs = paymentStmt.executeQuery()) {
                    if (paymentRs.next()) {
                        int paymentId = paymentRs.getInt("payment_id");
                        System.out.println("✓ Found payment ID: " + paymentId + " for booking: " + bookingId);

                        // 4. Update payment record with receipt
                        String updateSql = "UPDATE payment SET receipt_blob = ?, receipt_filename = ? WHERE payment_id = ?";

                        try (FileInputStream fis = new FileInputStream(receiptFile);
                             PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {

                            updateStmt.setBinaryStream(1, fis, (int) receiptFile.length());
                            updateStmt.setString(2, fileName);
                            updateStmt.setInt(3, paymentId);

                            int rowsUpdated = updateStmt.executeUpdate();
                            if (rowsUpdated > 0) {
                                System.out.println(" Receipt uploaded to database successfully!");
                                System.out.println(" Payment ID updated: " + paymentId);
                                System.out.println(" File stored in database: " + fileName);
                            } else {
                                System.out.println(" Failed to update receipt in database. No rows affected.");
                            }
                        }
                    } else {
                        System.out.println(" No payment record found for booking ID: " + bookingId);
                        System.out.println(" Make sure payment is completed before uploading receipt.");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println(" Database error uploading receipt: " + e.getMessage());
            if (e.getMessage().contains("Unknown column")) {
                System.out.println(" Check if receipt_blob and receipt_filename columns exist in payment table");
            }
            e.printStackTrace();
        } catch (FileNotFoundException e) {
            System.out.println(" File error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println(" Unexpected error uploading receipt: " + e.getMessage());
            e.printStackTrace();
        }
    }
      // download the receipt from the database
    public void downloadReceiptFromDatabase(int paymentId, String outputFileName) {
        try {
            String sql = "SELECT receipt_blob, receipt_filename FROM payment WHERE payment_id = ?";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, paymentId);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Blob receiptBlob = rs.getBlob("receipt_blob");
                String originalFileName = rs.getString("receipt_filename");

                if (receiptBlob != null) {
                    try (InputStream is = receiptBlob.getBinaryStream();
                         FileOutputStream fos = new FileOutputStream(outputFileName)) {

                        byte[] buffer = new byte[1024];
                        int bytesRead;

                        while ((bytesRead = is.read(buffer)) != -1) {
                            fos.write(buffer, 0, bytesRead);
                        }

                        System.out.println("✓ Receipt downloaded: " + outputFileName);
                        System.out.println("Original filename: " + originalFileName);
                    }
                } else {
                    System.out.println("No receipt found in database for payment ID: " + paymentId);
                }
            }
        } catch (Exception e) {
            System.out.println("Error downloading receipt: " + e.getMessage());
        }
    }
     // view all receipt from the database to show in the admin panel method
    public void viewAllReceiptsInDatabase() throws SQLException {
        String sql = "SELECT p.payment_id, p.booking_id, u.uname, p.amount, p.payment_date, p.receipt_filename " +
                "FROM payment p " +
                "JOIN booking b ON p.booking_id = b.booking_id " +
                "JOIN User u ON b.user_id = u.uid " +
                "WHERE p.receipt_blob IS NOT NULL " +
                "ORDER BY p.payment_date DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n=== ALL RECEIPTS IN DATABASE ===");
            System.out.printf("%-10s %-10s %-20s %-10s %-15s %-20s%n",
                    "Payment ID", "Booking ID", "Customer Name", "Amount", "Date", "Filename");
            System.out.println("---------------------------------------------------------------------------------------------");

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-10d %-10d %-20s ₹%-9.2f %-15s %-20s%n",
                        rs.getInt("payment_id"),
                        rs.getInt("booking_id"),
                        rs.getString("uname"),
                        rs.getDouble("amount"),
                        rs.getDate("payment_date").toString(),
                        rs.getString("receipt_filename"));
            }

            if (!found) {
                System.out.println("No receipts found in database.");
            }
        }
    }
//   generate the receipt for the default trip
    void d_generateReceipt(int bookingId) {
        // Keep your existing implementation
        try {
            String sql = "SELECT b.*, u.uname, u.uphone, u.uemail, " +
                    " t.mode_name, at.price " +
                    "FROM booking b " +
                    "JOIN User u ON b.user_id = u.uid " +
                    "JOIN travel_modes t ON b.travel_mode_id = t.mode_id " +
                    "JOIN available_trip at ON b.trip_id = at.trip_id " +
                    "WHERE b.booking_id = ?";
            PreparedStatement pst = connection.prepareStatement(sql);
            pst.setInt(1, bookingId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String fileName = "Receipt_" + bookingId + ".txt";
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
                    bw.write("====================================");
                    bw.newLine();
                    bw.write("         TRAVEL BOOKING RECEIPT     ");
                    bw.newLine();
                    bw.write("====================================");
                    bw.newLine();

                    bw.write("Booking ID: " + rs.getInt("booking_id"));
                    bw.newLine();
                    bw.write("Date: " + new Date(System.currentTimeMillis()));
                    bw.newLine();

                    bw.write("---------- CUSTOMER DETAILS ----------");
                    bw.newLine();
                    bw.write("Name: " + rs.getString("uname"));
                    bw.newLine();
                    bw.write("Phone: " + rs.getLong("uphone"));
                    bw.newLine();
                    bw.write("Email: " + rs.getString("uemail"));
                    bw.newLine();

                    bw.write("---------- TRAVEL DETAILS -----------");
                    bw.newLine();
                    bw.write("Travel Mode: " + rs.getString("mode_name"));
                    bw.newLine();
                    bw.write("Travel Date: " + rs.getDate("travel_date"));
                    bw.newLine();
                    bw.write("Number of People: " + rs.getInt("people"));
                    bw.newLine();

                    bw.write("---------- PAYMENT DETAILS -----------");
                    bw.newLine();
                    bw.write("Price per Person: ₹" + rs.getDouble("price"));
                    bw.newLine();
                    bw.write("Total Amount: ₹" + (rs.getDouble("price") * rs.getInt("people")));
                    bw.newLine();

                    bw.write("====================================");
                    bw.newLine();
                    bw.write("    Thank you for your booking!     ");
                    bw.newLine();
                    bw.write("        Have a safe journey!        ");
                    bw.newLine();
                    bw.write("====================================");
                    bw.newLine();

                    System.out.println("Receipt generated as: " + fileName);
                }
            }
        } catch (Exception e) {
            System.out.println("Error generating receipt--------------: ");
        }
    }



    void printDetails() {
        System.out.println("\n--- Booking Summary ---");
        printBasicDetails();
        System.out.println("Destination Id : " + destinationId);
        System.out.println("Travel Mode Id : " + travelModeId);
        System.out.println("Trip Id :" + Trip_id);
    }

    void d_print() {
        System.out.println("\n--- Booking Summary ---");
        System.out.println("Booking Id     : " + bookingId);
        System.out.println("User Id        : " + userId);
        System.out.println("Travel Mode Id : " + travelModeId);
        System.out.println("Travel Date    : " + travelDate);
        System.out.println("People         : " + people);
        System.out.println("Trip Id :" + Trip_id);
    }
}
class BaseBooking {
    protected int bookingId;
    protected int userId;
    protected int people;
    protected String travelDate;
    protected Connection connection;
    protected Scanner sc;

    public BaseBooking(Connection connection) {
        this.connection = connection;
        this.sc = new Scanner(System.in);
    }

    // Common method for all booking types
    public void setUserId() throws SQLException {
        while (true) {
            System.out.print("Enter your Name To verify: ");
            String name = sc.next();

            boolean valid = true;
            for (char c : name.toCharArray()) {
                if (!Character.isLetter(c)) {
                    valid = false;
                    break;
                }
            }
            if (!valid) {
                System.out.println("Invalid name! Please use only alphabets (A-Z or a-z).");
                continue;
            }

            String q1 = "SELECT uid FROM User WHERE uname = ?";
            PreparedStatement pst = connection.prepareStatement(q1);
            pst.setString(1, name);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                userId = rs.getInt(1);

                System.out.println(" User found. UserId = " + userId);
                break;
            } else {
                System.out.println(" No user found with this name. Please try again.");
            }
        }
    }

    // Common method for entering travel details
    public void enterTravelDetails() {
        while (true) {
            System.out.print("Enter Travel Start Date (YYYY-MM-DD): ");
            String dateInput = sc.next();

            boolean valid = true;
            for (int i = 0; i < dateInput.length(); i++) {
                char ch = dateInput.charAt(i);
                if (!(Character.isDigit(ch) || ch == '-')) {
                    valid = false;
                    break;
                }
            }

            if (valid) {
                travelDate = dateInput;
                break;
            } else {
                System.out.println("Please enter date using only digits and '-' (like 2025-08-18)");
            }
        }

        while (true) {
            System.out.print("Enter Number of People: ");
            if (sc.hasNextInt()) {
                people = sc.nextInt();
                if (people > 0) {
                    break;
                } else {
                    System.out.println(" Number of people must be greater than 0.");
                }
            } else {
                System.out.println(" Enter only numbers!");
                sc.next();
            }
        }
    }
    // Common print method
    public void printBasicDetails() {
        System.out.println("Booking Id     : " + bookingId);
        System.out.println("User Id        : " + userId);
        System.out.println("Travel Date    : " + travelDate);
        System.out.println("People         : " + people);
    }
}