import java.util.Objects;
import java.sql.*;

public class ComplaintTransactionDAO {

    public boolean updateComplaintAndNotify(
            int complaintId,
            String status,
            String priority,
            String adminNote,
            String notificationMessage) {

    String findStudentSQL = """
            SELECT student_id, status, priority, admin_note
            FROM complaints
            WHERE complaint_id=?
            """;

        String updateSQL = """
                UPDATE complaints
                SET status=?, priority=?, admin_note=?
                WHERE complaint_id=?
                """;

        String notificationSQL = """
                INSERT INTO notifications
                (user_id, complaint_id, message)
                VALUES (?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection()) {

            // Start transaction
            con.setAutoCommit(false);

            try {
                int studentId;
                String oldStatus;
                String oldPriority;
                String oldAdminNote;

                // 1. Find the student who submitted the complaint
                try (PreparedStatement ps =
                             con.prepareStatement(findStudentSQL)) {

                    ps.setInt(1, complaintId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Complaint not found");
                        }

                        studentId = rs.getInt("student_id");
                        oldStatus = rs.getString("status");
                        oldPriority = rs.getString("priority");
                        oldAdminNote = rs.getString("admin_note");
                    }
                }

                // 2. Update complaint details
                try (PreparedStatement ps =
                             con.prepareStatement(updateSQL)) {

                    ps.setString(1, status);
                    ps.setString(2, priority);
                    ps.setString(3, adminNote);
                    ps.setInt(4, complaintId);

                    int rows = ps.executeUpdate();

                    if (rows != 1) {
                        throw new SQLException(
                                "Complaint update failed");
                    }
                }
                ComplaintActionHistoryDAO historyDAO =
        new ComplaintActionHistoryDAO();

if (!Objects.equals(oldStatus, status)) {
    historyDAO.addAction(
            con, complaintId, "STATUS_CHANGED",
            oldStatus, status, "ADMIN", null
    );
}

if (!Objects.equals(oldPriority, priority)) {
    historyDAO.addAction(
            con, complaintId, "PRIORITY_CHANGED",
            oldPriority, priority, "ADMIN", null
    );
}

if (adminNote != null
        && !adminNote.isBlank()
        && !Objects.equals(oldAdminNote, adminNote)) {
    historyDAO.addAction(
            con, complaintId, "REMARK_ADDED",
            oldAdminNote, adminNote, "ADMIN", null
    );
}

                // 3. Insert student notification
                try (PreparedStatement ps =
                             con.prepareStatement(notificationSQL)) {

                    ps.setInt(1, studentId);
                    ps.setInt(2, complaintId);
                    ps.setString(3, notificationMessage);

                    int rows = ps.executeUpdate();

                    if (rows != 1) {
                        throw new SQLException(
                                "Notification insertion failed");
                    }
                }

                // 4. Save all changes permanently
                con.commit();

                System.out.println("Transaction successful!");
                return true;

            } catch (SQLException e) {

                // Undo all changes if something fails
                con.rollback();

                System.out.println(
                        "Transaction rolled back: " + e.getMessage());

                return false;

            } finally {

                // Restore default connection setting
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Database error: " + e.getMessage());

            return false;
        }
    }
}