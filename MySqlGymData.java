import java.util.List;
import java.util.ArrayList;
// Shahad: added this import so we can connect to the database and run SQL queries
import java.sql.*;

/** STUDENT WORKSPACE: implement each operation using your MySQL schema and JDBC.
 * Do not modify the provided UI or the GymData interface.
 * The methods return display-oriented rows in the column order documented in README.
 */
public class MySqlGymData implements GymData {
    // TODO: create a JDBC connection using DatabaseConnection.open().
    // TODO: implement SELECT/JOIN/aggregation queries for each page.
    /** Return the six UI page tables in the exact display-column order specified in IMPLEMENTATION_GUIDE.md; never return null. */
    @Override public List<String[]> rows(String page) {
        String sql;

        switch (page) {
            case "Trainers":
                sql = "SELECT Name, Specialty, Contact, TrainerID " +
                    "FROM Trainer " +
                    "ORDER BY TrainerID";
                break;

            case "Classes":
                sql = "SELECT Class.ClassName, Trainer.Name, Class.Schedule, " +
                    "Class.Capacity, COUNT(Enrollment.EnrollmentID) AS Enrolled, Class.ClassID " +
                    "FROM Class " +
                    "JOIN Trainer ON Class.TrainerID = Trainer.TrainerID " +
                    "LEFT JOIN Enrollment ON Class.ClassID = Enrollment.ClassID " +
                    "AND Enrollment.Status = 'Confirmed' " +
                    "GROUP BY Class.ClassID, Class.ClassName, Trainer.Name, " +
                    "Class.Schedule, Class.Capacity " +
                    "ORDER BY Class.ClassID";
                break;

            case "Members":
                sql = "SELECT m.Name, m.Email, " +
                    "COALESCE(p.PlanName, 'None') AS CurrentPlan, " +
                    "COALESCE(s.Status, 'None') AS Status, m.MemberID " +
                    "FROM Member m " +
                    "LEFT JOIN Subscription s ON s.SubscriptionID = (" +
                    "SELECT s2.SubscriptionID FROM Subscription s2 " +
                    "WHERE s2.MemberID = m.MemberID " +
                    "ORDER BY s2.StartDate DESC, s2.SubscriptionID DESC LIMIT 1) " +
                    "LEFT JOIN MembershipPlan p ON p.PlanID = s.PlanID " +
                    "ORDER BY m.MemberID";
                break;

            case "Enrollments":
                sql = "SELECT m.Name, c.ClassName, e.EnrollmentDate, e.Status, e.MemberID, e.ClassID " +
                    "FROM Enrollment e " +
                    "JOIN Member m ON e.MemberID = m.MemberID " +
                    "JOIN Class c ON e.ClassID = c.ClassID " +
                    "ORDER BY e.EnrollmentID";
                break;

            case "Memberships":
                sql = "SELECT PlanName, Duration, " +
                    "TRIM(TRAILING '.' FROM TRIM(TRAILING '0' FROM Price)) AS Price, Benefits " +
                    "FROM MembershipPlan " +
                    "ORDER BY PlanID";
                break;

            case "Payments":
                sql = "SELECT m.Name, mp.PlanName, s.StartDate, " +
                    "TRIM(TRAILING '.' FROM TRIM(TRAILING '0' FROM p.Amount)) AS Amount, " +
                    "p.PaymentDate, p.Method " +
                    "FROM Payment p " +
                    "JOIN Subscription s ON p.SubscriptionID = s.SubscriptionID " +
                    "JOIN Member m ON s.MemberID = m.MemberID " +
                    "JOIN MembershipPlan mp ON s.PlanID = mp.PlanID " +
                    "ORDER BY p.PaymentID";
                break;

            default:
                throw new IllegalArgumentException("Unknown page: " + page);
        }
        List<String[]> rows = new ArrayList<>();

        try (Connection conn = DatabaseConnection.open();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet result = pstmt.executeQuery()) {

            int columnCount = result.getMetaData().getColumnCount();

            while (result.next()) {
                String[] row = new String[columnCount];

                for (int i = 0; i < columnCount; i++) {
                    row[i] = result.getString(i + 1);
                }

                rows.add(row);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load page: " + page, e);
        }

        return rows;
    }
    /** Return only confirmed/current registered member display names for this class; cancelled enrollments are excluded. */
    @Override public List<String> registeredMembers(String className) {
        String sql = "SELECT Member.Name " +
             "FROM Member " +
             "JOIN Enrollment ON Member.MemberID = Enrollment.MemberID " +
             "JOIN Class ON Enrollment.ClassID = Class.ClassID " +
             "WHERE Class.ClassID = ? " +
             "AND Enrollment.Status = 'Confirmed' " +
             "ORDER BY Enrollment.EnrollmentID";
        List<String> members = new ArrayList<>();

        try (Connection conn = DatabaseConnection.open();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, className);

            try (ResultSet result = pstmt.executeQuery()) {
                while (result.next()) {
                    members.add(result.getString("Name"));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load registered members.", e);
        }

        return members;
    }
    /** Return readable subscription history lines for the selected member; the UI displays each item on a new line. */
    @Override public List<String> subscriptionHistory(String memberName) {
        String sql = "SELECT MembershipPlan.PlanName, Subscription.StartDate, " +
             "Subscription.EndDate, Subscription.Status " +
             "FROM Subscription " +
             "JOIN Member ON Subscription.MemberID = Member.MemberID " +
             "JOIN MembershipPlan ON Subscription.PlanID = MembershipPlan.PlanID " +
             "WHERE Member.MemberID = ? " +
             "ORDER BY Subscription.StartDate, Subscription.SubscriptionID";
        List<String> history = new ArrayList<>();

        try (Connection conn = DatabaseConnection.open();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, memberName);

            try (ResultSet result = pstmt.executeQuery()) {
                while (result.next()) {
                    String planName = result.getString("PlanName");
                    String startDate = result.getString("StartDate");
                    String endDate = result.getString("EndDate");
                    String status = result.getString("Status");

                    history.add(planName + " | " + startDate + " to " + endDate + " | " + status);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load subscription history.", e);
        }

        return history;
    }
    /** Return readable class-assignment lines for the selected trainer. */
    @Override public List<String> trainerClasses(String trainerName) {
        String sql = "SELECT Class.ClassName, Class.Schedule " +
             "FROM Class " +
             "JOIN Trainer ON Class.TrainerID = Trainer.TrainerID " +
             "WHERE Trainer.TrainerID = ? " +
             "ORDER BY Class.ClassID";
        List<String> classes = new ArrayList<>();

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, trainerName);

            try (ResultSet result = pstmt.executeQuery()) {
                while (result.next()) {
                    String className = result.getString("ClassName");
                    String schedule = result.getString("Schedule");
                    classes.add(className + " (" + schedule + ")");
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load trainer classes.", e);
        }

        return classes;
    }
    /** Attempt enrollment, reject an active duplicate and full class, preserve appropriate history, and return a user-facing result message. */
    // Shahad: enroll a member in a class
    // first we check the member and class exist, then we make sure the member
    // is not already enrolled and the class is not full, then we add the enrollment
    @Override public String enroll(String memberName, String className) {
        try (Connection conn = DatabaseConnection.open()) {

            // Question 1: do the member and the class exist?
            int memberId = -1;
            PreparedStatement ps1 = conn.prepareStatement(
                    "SELECT MemberID FROM Member WHERE MemberID = ?");
            ps1.setString(1, memberName);
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) {
                memberId = rs1.getInt("MemberID");
            }

            int classId = -1;
            int capacity = 0;
            PreparedStatement ps2 = conn.prepareStatement(
                    "SELECT ClassID, Capacity FROM Class WHERE ClassID = ?");
            ps2.setString(1, className);
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) {
                classId  = rs2.getInt("ClassID");
                capacity = rs2.getInt("Capacity");
            }

            if (memberId == -1 || classId == -1) {
                return "Invalid member or class.";
            }

            // Question 2: is the member already enrolled (Confirmed) in this class?
            PreparedStatement ps3 = conn.prepareStatement(
                    "SELECT COUNT(*) FROM Enrollment "
                  + "WHERE MemberID = ? AND ClassID = ? AND Status = 'Confirmed'");
            ps3.setInt(1, memberId);
            ps3.setInt(2, classId);
            ResultSet rs3 = ps3.executeQuery();
            rs3.next();
            if (rs3.getInt(1) > 0) {
                return "This member is already enrolled in this class.";
            }

            // Question 3: is the class full?
            PreparedStatement ps4 = conn.prepareStatement(
                    "SELECT COUNT(*) FROM Enrollment "
                  + "WHERE ClassID = ? AND Status = 'Confirmed'");
            ps4.setInt(1, classId);
            ResultSet rs4 = ps4.executeQuery();
            rs4.next();
            if (rs4.getInt(1) >= capacity) {
                return "This class is full.";
            }

            // All checks passed: add the enrollment
            PreparedStatement ps5 = conn.prepareStatement(
                    "INSERT INTO Enrollment (MemberID, ClassID, EnrollmentDate, Status) "
                  + "VALUES (?, ?, CURDATE(), 'Confirmed')");
            ps5.setInt(1, memberId);
            ps5.setInt(2, classId);
            ps5.executeUpdate();
            return "Enrollment added successfully.";

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
    /** Cancel the selected enrollment without deleting history; return a user-facing result message. */
    // Shahad: cancel an enrollment
    // we don't delete it, we just change the status to Cancelled to keep the history
    @Override public String cancel(String memberName, String className) {
        String sql = "UPDATE Enrollment SET Status = 'Cancelled' "
                   + "WHERE Status = 'Confirmed' "
                   + "AND MemberID = ? "
                   + "AND ClassID  = ?";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, memberName);
            ps.setString(2, className);

            int changed = ps.executeUpdate();

            if (changed == 0) {
                return "This enrollment is already cancelled or was not found.";
            }
            return "Enrollment cancelled successfully.";

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}