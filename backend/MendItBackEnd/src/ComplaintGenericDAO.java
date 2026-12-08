
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ComplaintGenericDAO {

    private final GenericDAO<Map<String, Object>> genericDAO = new GenericDAO<>(rs -> {

        Map<String, Object> complaint = new HashMap<>();

        complaint.put("complaintId",
                rs.getInt("complaint_id"));
        complaint.put("title",
                rs.getString("title"));
        complaint.put("category",
                rs.getString("category"));
        complaint.put("building",
                rs.getString("building"));
        complaint.put("status",
                rs.getString("status"));

        return complaint;
    });

    // Get complaints based on their status
    public List<Map<String, Object>> getComplaintsByStatus(
            String status) throws SQLException {

        String sql = """
                SELECT complaint_id, title, category, building, status
                FROM complaints
                WHERE status = ?
                """;

        return genericDAO.executeQuery(sql, status);
    }
}
