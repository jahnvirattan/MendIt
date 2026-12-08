
import java.sql.*;
import java.util.*;

public class NotificationDAO {

    // Fetch all notifications for a student
    public List<Map<String, Object>> getNotifications(int studentId)
            throws SQLException {

        List<Map<String, Object>> notifications = new ArrayList<>();

        String sql = """
                SELECT notification_id, complaint_id, message,
                       is_read, created_at
                FROM notifications
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> notification = new HashMap<>();

                    notification.put("notificationId",
                            rs.getInt("notification_id"));

                    notification.put("complaintId",
                            rs.getInt("complaint_id"));

                    notification.put("message",
                            rs.getString("message"));

                    notification.put("isRead",
                            rs.getBoolean("is_read"));

                    notification.put("createdAt",
                            rs.getString("created_at"));

                    notifications.add(notification);
                }
            }
        }

        return notifications;
    }

    // Mark a notification as read
    public boolean markAsRead(int notificationId, int studentId)
            throws SQLException {

        String sql = """
                UPDATE notifications
                SET is_read = TRUE
                WHERE notification_id = ?
                AND user_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, notificationId);
            ps.setInt(2, studentId);

            return ps.executeUpdate() == 1;
        }
    }
}