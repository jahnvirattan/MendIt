
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ComplaintUpvoteDAO {

    // Add an upvote for a complaint
    public boolean addUpvote(int complaintId, int studentId)
            throws SQLException {

        String sql = """
                INSERT INTO complaint_upvotes
                (complaint_id, student_id)
                VALUES (?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, complaintId);
            ps.setInt(2, studentId);

            return ps.executeUpdate() == 1;
        }
    }

    // Get total upvotes for a complaint
    public int getUpvoteCount(int complaintId)
            throws SQLException {

        String sql = """
                SELECT COUNT(*) AS total
                FROM complaint_upvotes
                WHERE complaint_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, complaintId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }

        return 0;
    }
}
