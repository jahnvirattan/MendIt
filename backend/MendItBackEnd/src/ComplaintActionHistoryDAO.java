import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ComplaintActionHistoryDAO {

    public void addAction(
            Connection connection,
            int complaintId,
            String actionType,
            String oldValue,
            String newValue,
            String actorRole,
            Integer actorId) throws SQLException {

        String sql = """
                INSERT INTO complaint_action_history
                    (complaint_id, action_type, old_value, new_value,
                     actor_role, actor_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, complaintId);
            statement.setString(2, actionType);
            statement.setString(3, oldValue);
            statement.setString(4, newValue);
            statement.setString(5, actorRole);

            if (actorId == null) {
                statement.setNull(6, Types.INTEGER);
            } else {
                statement.setInt(6, actorId);
            }

            statement.executeUpdate();
        }
    }

    public List<Map<String, Object>> getHistory(int complaintId)
            throws SQLException {

        List<Map<String, Object>> history = new ArrayList<>();

        String sql = """
                SELECT history_id, complaint_id, action_type,
                       old_value, new_value, actor_role, actor_id, created_at
                FROM complaint_action_history
                WHERE complaint_id = ?
                ORDER BY created_at DESC
                """;

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, complaintId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Map<String, Object> item = new HashMap<>();

                    item.put("historyId", result.getInt("history_id"));
                    item.put("complaintId", result.getInt("complaint_id"));
                    item.put("actionType", result.getString("action_type"));
                    item.put("oldValue", result.getString("old_value"));
                    item.put("newValue", result.getString("new_value"));
                    item.put("actorRole", result.getString("actor_role"));
                    item.put("actorId", result.getObject("actor_id"));
                    item.put("createdAt",
                            result.getTimestamp("created_at").toString());

                    history.add(item);
                }
            }
        }

        return history;
    }
}