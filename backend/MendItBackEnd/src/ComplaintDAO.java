
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ComplaintDAO {

    // Get all student complaints with actual student names
    public List<Map<String, Object>> getAllComplaints() {

        List<Map<String, Object>> complaints = new ArrayList<>();

        String sql = """
                SELECT c.*, u.full_name AS student_name,
                        COALESCE(uv.upvotes, 0) AS upvotes
                 FROM complaints c
                 LEFT JOIN users u ON c.student_id = u.user_id
                 LEFT JOIN (
                     SELECT complaint_id, COUNT(*) AS upvotes
                     FROM complaint_upvotes
                     GROUP BY complaint_id
                 ) uv ON c.complaint_id = uv.complaint_id
                 ORDER BY c.submitted_at DESC
                 """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> complaint = new HashMap<>();

                complaint.put("complaintId", rs.getInt("complaint_id"));
                complaint.put("studentId", rs.getInt("student_id"));
                complaint.put("studentName", rs.getString("student_name"));
                complaint.put("title", rs.getString("title"));
                complaint.put("description", rs.getString("description"));
                complaint.put("category", rs.getString("category"));
                complaint.put("building", rs.getString("building"));
                complaint.put("room", rs.getString("room_or_area"));
                complaint.put("priority", rs.getString("priority"));
                complaint.put("status", rs.getString("status"));
                complaint.put("upvotes", rs.getInt("upvotes"));
                complaint.put("adminNote", rs.getString("admin_note"));
                complaint.put("floor", rs.getString("floor"));
                complaint.put("photo_path", rs.getString("photo_path"));
                complaint.put("submitted_at",
                        rs.getTimestamp("submitted_at").toString());
                complaint.put("isOverdue", rs.getBoolean("is_overdue"));

                complaints.add(complaint);
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }

        return complaints;
    }

    // Update complaint status
    public boolean updateStatus(int complaintId, String status) {

        String selectSql = "SELECT status FROM complaints WHERE complaint_id = ?";

        String updateSql = "UPDATE complaints SET status = ? WHERE complaint_id = ?";

        String historySql = """
                INSERT INTO complaint_action_history
                (complaint_id, action_type, old_value, new_value, created_at)
                VALUES (?, 'STATUS_CHANGED', ?, ?, CURRENT_TIMESTAMP)
                """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                String oldStatus;

                try (PreparedStatement select = con.prepareStatement(selectSql)) {

                    select.setInt(1, complaintId);

                    try (ResultSet rs = select.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        oldStatus = rs.getString("status");
                    }
                }

                try (PreparedStatement update = con.prepareStatement(updateSql)) {

                    update.setString(1, status);
                    update.setInt(2, complaintId);

                    if (update.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement history = con.prepareStatement(historySql)) {

                    history.setInt(1, complaintId);
                    history.setString(2, oldStatus);
                    history.setString(3, status);

                    history.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Status update error: " + e.getMessage());
            return false;
        }
    }

    // Update complaint priority
    public boolean updatePriority(int complaintId, String priority) {

        String sql = """
                UPDATE complaints
                SET priority = ?
                WHERE complaint_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, priority);
            ps.setInt(2, complaintId);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Priority update error: " + e.getMessage());
            return false;
        }
    }

    // Add or update admin note
    public boolean addAdminNote(int complaintId, String note) {

        String sql = """
                UPDATE complaints
                SET admin_note = ?
                WHERE complaint_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, note);
            ps.setInt(2, complaintId);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Admin note update error: " + e.getMessage());
            return false;
        }
    }

    // Automatically refresh overdue complaint flags
    public void refreshOverdueFlags() throws SQLException {

        String sql = """
                UPDATE complaints c
                SET is_overdue =
                    CASE
                        WHEN c.status = 'SUBMITTED'
                            AND TIMESTAMPDIFF(
                                HOUR,
                                COALESCE(
                                    (
                                        SELECT MAX(h.created_at)
                                        FROM complaint_action_history h
                                        WHERE h.complaint_id = c.complaint_id
                                        AND h.action_type = 'STATUS_CHANGED'
                                    ),
                                    c.submitted_at
                                ),
                                CURRENT_TIMESTAMP
                            ) >= 24
                        THEN TRUE

                        WHEN c.status = 'UNDER_REVIEW'
                            AND TIMESTAMPDIFF(
                                HOUR,
                                COALESCE(
                                    (
                                        SELECT MAX(h.created_at)
                                        FROM complaint_action_history h
                                        WHERE h.complaint_id = c.complaint_id
                                        AND h.action_type = 'STATUS_CHANGED'
                                    ),
                                    c.submitted_at
                                ),
                                CURRENT_TIMESTAMP
                            ) >= 48
                        THEN TRUE

                        WHEN c.status = 'IN_PROGRESS'
                            AND TIMESTAMPDIFF(
                                HOUR,
                                COALESCE(
                                    (
                                        SELECT MAX(h.created_at)
                                        FROM complaint_action_history h
                                        WHERE h.complaint_id = c.complaint_id
                                        AND h.action_type = 'STATUS_CHANGED'
                                    ),
                                    c.submitted_at
                                ),
                                CURRENT_TIMESTAMP
                            ) >= 72
                        THEN TRUE

                        ELSE FALSE
                    END
                """;

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            int updatedRows = statement.executeUpdate();

        }
    }
}
