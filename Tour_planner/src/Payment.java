import java.awt.print.Book;
import java.sql.*;
import java.util.Scanner;

class Payment {
    Scanner sc = new Scanner(System.in);
    Connection con;
    double amount;
    int people;

    public Payment(Connection con) {
        this.con = con;
    }

    // Get latest booking ID by phone number
    public int getBookingIdByPhone(long phone) {
        int bookingId = -1; // -1 means not found
        try {
            String sql = "SELECT b.booking_id FROM booking b " +
                    "JOIN user u ON b.user_id = u.uid " +
                    "WHERE u.uphone = ? " +
                    "ORDER BY b.booking_id DESC LIMIT 1";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, String.valueOf(phone));

            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                bookingId = rs.getInt("booking_id");
                System.out.println("Booking id:"+bookingId);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching booking: " + e.getMessage());
        }
        return bookingId;
    }

    // Calculate total payment amount
    public double countPayment(int bookingId) {
        double total = 0.0;
        try {
            String sql = "SELECT b.people, a.price " +
                    "FROM booking b " +
                    "JOIN available_trip a ON b.trip_id = a.trip_id " +
                    "WHERE b.booking_id = ?";

            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, bookingId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                people = rs.getInt("people");
                System.out.println("people :"+people);
                double price = rs.getDouble("price");
                System.out.println("price :"+price);
                total = people * price;
            }
        } catch (SQLException e) {
            System.out.println("Error calculating payment: " );
        }
        System.out.println("total amoun is:"+total);
        return total;
    }

    // Make payment for latest booking linked to phone number
    public void makePayment(long phone) {
        try {
            int bookingId = getBookingIdByPhone(phone);
            if (bookingId == -1) {
                System.out.println("No booking found for this phone number.");
                return;
            }

            double amount = countPayment(bookingId);
            if (amount <= 0) {
                System.out.println("Unable to calculate amount.");
                return;
            }

            System.out.println("Amount to be paid: ₹" + amount);
            System.out.print("Enter Payment Mode (Cash/Card/UPI): ");
            String paymentMode = sc.nextLine();
            Date paymentDate = new Date(System.currentTimeMillis());

            String sql = "INSERT INTO payment (payment_id,booking_id, amount, payment_mode, payment_date) VALUES (?,?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);
            pst.setInt(1, generatePaymentId());
            pst.setInt(2, bookingId);
            pst.setDouble(3,amount);
            pst.setString(4, paymentMode);
            pst.setDate(5, paymentDate);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("Payment of ₹" + amount + " successful!");
                ResultSet rs= pst.getGeneratedKeys();
                if(rs.next())
                {
                    int payId=rs.getInt(1);
                    System.out.println("payment Id"+payId);
                }
            } else {
                System.out.println("Payment failed.");
            }
        } catch (SQLException e) {
            System.out.println("Error: ");
        }
    }

    // View all payments
    public void viewPayments() {
        try {
            String sql = "SELECT * FROM payment";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n--- All Payment Records ---");
            while (rs.next()) {
                System.out.println("Payment ID: " + rs.getInt("payment_id"));
                System.out.println("Booking ID: " + rs.getInt("booking_id"));
                System.out.println("Amount: ₹" + rs.getDouble("amount"));
                System.out.println("Mode: " + rs.getString("payment_mode"));
                System.out.println("Date: " + rs.getDate("payment_date"));
                System.out.println("-----------------------------------------");
            }
        } catch (SQLException e) {
            System.out.println("Error fetching payments:------------------------- ");
        }
    }
    private int generatePaymentId() throws SQLException {
        String sql = "SELECT MAX(payment_id) FROM payment";
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        if (rs.next()) {
            return rs.getInt(1) + 1;
        }
        return 1; // First payment
    }
}
