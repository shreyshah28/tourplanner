import java.sql.*;
import java.util.*;

class TravelModeS {
    Scanner sc = new Scanner(System.in);
    HashMap<Integer, TravelMode> travelModeMap = new HashMap<>();
    Connection con;
    int modeIdCounter = 1;

    TravelModeS(Connection con) throws Exception {
        this.con = con;
    }

    public void addtravelmode() throws SQLException {

        System.out.print("Enter Travel Mode Name: ");
        String name = sc.next();

        System.out.print("Enter Description: ");
        String desc = sc.next();

        // Insert travel mode into the table
        String insertSql = "INSERT INTO travel_modes (mode_name, description) VALUES (?, ?)";
        PreparedStatement insertPst = con.prepareStatement(insertSql);
        insertPst.setString(1, name);
        insertPst.setString(2, desc);
        int rows = insertPst.executeUpdate();

        if (rows > 0) {
            System.out.println("Added successfully");
        }
    }

    public void viewtravelmode() throws Exception {
        String sql = "SELECT * FROM travel_modes";
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        travelModeMap.clear();

        List<TravelMode> travelModes = new ArrayList<>(); // Fixed variable name
        System.out.println("\n--- Available Travel Modes ---");

        while (rs.next()) {
            int id = rs.getInt("mode_id");
            String name = rs.getString("mode_name");
            String desc = rs.getString("description");
            TravelMode mode = new TravelMode(id, name, desc);
            travelModeMap.put(id, mode);
            travelModes.add(mode);
        }

        // Sort by mode name - make sure TravelMode class has getModeName() method
        Collections.sort(travelModes, Comparator.comparing(TravelMode::getModeName));

        System.out.println("\n---- Available Travel Modes (Sorted) ----");
        for (TravelMode mode : travelModes) {
            System.out.println(mode); // This will print each travel mode
        }
    }

    // REMOVE this method - it doesn't belong here!
    // public String getModeName() {
    //     return getModeName; // This was causing error
    // }

    public void updateTravelMode() throws SQLException {
        System.out.print("Enter Travel Mode ID to update: ");
        int id = sc.nextInt();
        TravelMode existing = travelModeMap.get(id);
        if (existing == null) {
            System.out.println(" Travel mode with ID " + id + " not found.");
            return;
        }
        System.out.print("Enter new Mode Name : ");
        String newName = sc.next();
        System.out.print("Enter new Description : ");
        String newDesc = sc.next();

        // Fix the empty check logic
        if (newName.isEmpty()) {
            newName = existing.getModeName(); // Use existing name if empty
        }
        if (newDesc.isEmpty()) {
            newDesc = existing.getDescription(); // Use existing description if empty
        }

        String sql = "UPDATE travel_modes SET mode_name = ?, description = ? WHERE mode_id = ?";
        PreparedStatement pst = con.prepareStatement(sql);
        pst.setString(1, newName);
        pst.setString(2, newDesc);
        pst.setInt(3, id);
        int r = pst.executeUpdate();
        System.out.println((r > 0) ? "updated successfully" : "not updated");
    }


}
// REMOVE the extra closing brace that was here