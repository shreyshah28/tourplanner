import java.sql.*;

class availbaleTrip
{
    void availableTrip() throws SQLException
    {
        Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/tour_planner", "root", "");
        Statement statement= connection.createStatement();
        String sql = "SELECT * FROM available_trip";

        ResultSet resultSet = statement.executeQuery(sql);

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
    }
}

class CustomizedTrip {
    private Connection connection;

    public CustomizedTrip(Connection connection) {
        this.connection = connection;
    }

    public void insertCustomizedTrip(int bookingId, String source, String dest,
                                     Date startDate, Date endDate, int people) throws SQLException {
        String sql = "INSERT INTO customized_trip VALUES (?,?,?,?,?,?)";
        PreparedStatement pst = connection.prepareStatement(sql);
        pst.setInt(1, bookingId);
        pst.setString(2, source);
        pst.setString(3, dest);
        pst.setDate(4, startDate);
        pst.setDate(5, endDate);
        pst.setInt(6, people);
        pst.executeUpdate();

        System.out.println(" Customized trip inserted successfully!");
    }
}
class LinkedList{
    Node head;
    void insertFirst(User data)
    {
        Node newnode=new Node(data);
        if (head==null)
        {
            head=newnode;
        }
        else
        {
            newnode.next=head;
            head=newnode;
        }
    }

    void deleteValue(long deltephone)
    {
        if (head==null)
        {
            System.out.println("List is empty");
        }
        else if (head.next==null && head.data.phone==deltephone)
        {
            System.out.println(head.data+" is deleted");
            head=null;
        }
        else {
            Node temp = head;
            while (temp.next!= null && temp.next.data.phone != deltephone) {
                temp = temp.next;
            }
            if (temp.next.data.phone == deltephone) {
                System.out.println(temp.next.data+" is deleted");
                temp.next = temp.next.next;
            } else {
                System.out.println("No such data found");
            }
        }
    }
}
class Node{
    User data;
    Node next;
    public Node(User data) {
        this.data = data;
        this.next = null;
    }
}