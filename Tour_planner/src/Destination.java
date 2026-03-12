// ---- Destination.java ----
import java.sql.Date;
import java.util.*;
import java.sql.*;

class Destination {
    Scanner sc = new Scanner(System.in);
    Connection con;
    Booking booking ;
    Payment p;
    long phone;


    public Destination(Connection con) throws Exception {
        this.con = con;
        this.booking = new Booking(con);
        this.p=new Payment(con);
    }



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

    void customizeTrip() throws Exception {
        Statement stmt = con.createStatement();
        String choice;
        int Trip_id;
        while (true) {
            System.out.print("\nDo you want to customize our selected trip? (yes/no): ");
            choice = sc.next().trim().toLowerCase();
            if (choice.equals("yes") || choice.equals("no")) {
                if (choice.equals("yes")) {

                    Booking b = new Booking(con);

                    Trip_id = booking.createBooking();
                    Date edate = booking.edate;

                    String sql2 = "select * from available_trip where trip_id=?";
                    PreparedStatement pst2 = con.prepareStatement(sql2);
                    pst2.setInt(1, Trip_id);
                    ResultSet rs2 = pst2.executeQuery();
                    String source = null, dest = null;
                    if (rs2.next()) {
                        source = rs2.getString(2);
                        dest = rs2.getString(3);
                    } else {
                        System.out.println(" No trip found with id: " + Trip_id);
                        return; // stop method if not found
                    }
                    Date sdate = null;
                    int people = 0;


                    CustomizedTrip ct = new CustomizedTrip(con);
                    String sql1 = "select * from booking";
                    PreparedStatement pst = con.prepareStatement(sql1);
                    ResultSet rs1 = pst.executeQuery();
                    if (rs1.next()) {
                        sdate = rs1.getDate(5);
                        people = rs1.getInt(6);
                    }
                    ct.insertCustomizedTrip(Trip_id, source, dest, sdate, edate, people);
                    phone = getValidPhone(sc);

                    p.makePayment(phone);
                    booking.generateReceipt(booking.bookingId);
                    break;
                }



            }

            if (choice.equals("no")) {
                System.out.println("\n --------- Enter Customized Trip Details ---------");
                String source, dest;
                booking.setUserId();
                while (true) {
                    System.out.print("Enter source: ");
                    source = sc.next();
                    if (isAlpha(source)) break;
                    System.out.println("Invalid! Source must contain only letters.");
                }
                while (true) {
                    System.out.print("Enter destination: ");
                    dest = sc.next();
                    if (isAlpha(dest)) break;
                    System.out.println("Invalid! Destination must contain only letters.");
                }
                booking.selectTravelMode();
                booking.destinationId=0;

                Date startdate = null, enddate = null;
                while (true) {
                    try {
                        System.out.print("Enter the prefer date you want to go (yyyy-mm-dd): ");
                        startdate = Date.valueOf(sc.next());
                        break;
                    } catch (IllegalArgumentException e) {
                        System.out.println("Invalid date format! Please use yyyy-mm-dd.");
                    }
                }
                while (true) {
                    try {
                        System.out.print("Enter end date (yyyy-mm-dd): ");
                        enddate = Date.valueOf(sc.next());
                        if (enddate.after(startdate)) break;
                        else System.out.println("End date must be after start date.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Invalid date format! Please use yyyy-mm-dd.");
                    }
                }

                int people;
                while (true) {
                    System.out.print("Enter number of people: ");
                    if (sc.hasNextInt()) {
                        people = sc.nextInt();
                        if (people > 0) break;
                        else System.out.println("Number of people must be greater than 0.");
                    } else {
                        System.out.println("Invalid input! Enter a number.");
                        sc.next();
                    }
                }



                CustomizedTrip ct = new CustomizedTrip(con);
                ct.insertCustomizedTrip(booking.bookingId, source, dest, startdate, enddate, people);

                System.out.println("Thank you for Trip Informtion ");
                System.out.println("We give other details of related your Trip in Few days");
                System.out.println();
                System.out.println("Thank you");
                break;
            }
            System.out.println("Invalid input! Please type 'yes' or 'no'.");
            System.out.print("Enter the Destination ID you want to customize: ");

        }
    }

    private boolean isAlpha(String str) {
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            if (!Character.isLetter(ch)) {
                return false;
            }
        }
        return true;
    }
}
