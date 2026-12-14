
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ComplaintSubmissionDAO {

    public int saveComplaint(StudentComplaint complaint)
            throws SQLException {

        if (complaint == null) {
            throw new IllegalArgumentException(
                    "Complaint details are required."
            );
        }

        String sql = """
                INSERT INTO complaints (
                    student_id,
                    title,
                    description,
                    category,
                    building,
                    floor,
                    room_or_area,
                    photo_path,
                    priority,
                    status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        complaint.setPriority("MEDIUM");
        complaint.setStatus("SUBMITTED");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            statement.setInt(1, complaint.getStudentId());
            statement.setString(2, complaint.getTitle());
            statement.setString(3, complaint.getDescription());
            statement.setString(4, complaint.getCategory());
            statement.setString(5, complaint.getBuilding());
            statement.setString(6, complaint.getFloor());
            statement.setString(7, complaint.getRoomOrArea());
            statement.setString(8, complaint.getPhotoPath());
            statement.setString(9, complaint.getPriority());
            statement.setString(10, complaint.getStatus());

            int rowsInserted = statement.executeUpdate();

            if (rowsInserted != 1) {
                throw new SQLException("Complaint was not saved.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException(
                            "Complaint ID was not generated."
                    );
                }

                int complaintId = generatedKeys.getInt(1);
                complaint.setComplaintId(complaintId);
                return complaintId;
            }
        }
    }

    // Fetch complaints from OTHER students for similarity detection
    public List<StudentComplaint> getExistingComplaints(
            String category,
            String building,
            int studentId
    ) throws SQLException {

        List<StudentComplaint> complaints = new ArrayList<>();

        String sql = """
                SELECT complaint_id, student_id, title, description,
                       category, building, floor, room_or_area,
                       photo_path, priority, status
                FROM complaints
                WHERE category = ?
                  AND building = ?
                  AND status NOT IN ('RESOLVED', 'REJECTED')
                  AND student_id != ?
                ORDER BY submitted_at DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, category);
            statement.setString(2, building);
            statement.setInt(3, studentId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    StudentComplaint complaint = new StudentComplaint(
                            rs.getInt("student_id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getString("category"),
                            rs.getString("building"),
                            rs.getString("floor"),
                            rs.getString("room_or_area"),
                            rs.getString("photo_path")
                    );

                    complaint.setComplaintId(
                            rs.getInt("complaint_id"));

                    complaint.setPriority(rs.getString("priority"));
                    complaint.setStatus(rs.getString("status"));

                    complaints.add(complaint);
                }
            }
        }

        return complaints;
    }

    // NEW: Fetch complaints previously submitted by the SAME student
    public List<StudentComplaint> getStudentExistingComplaints(
            String category,
            String building,
            int studentId
    ) throws SQLException {

        List<StudentComplaint> complaints = new ArrayList<>();

        String sql = """
                SELECT complaint_id, student_id, title, description,
                       category, building, floor, room_or_area,
                       photo_path, priority, status
                FROM complaints
                WHERE category = ?
                  AND building = ?
                  AND student_id = ?
                ORDER BY submitted_at DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, category);
            statement.setString(2, building);
            statement.setInt(3, studentId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    StudentComplaint complaint = new StudentComplaint(
                            rs.getInt("student_id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getString("category"),
                            rs.getString("building"),
                            rs.getString("floor"),
                            rs.getString("room_or_area"),
                            rs.getString("photo_path")
                    );

                    complaint.setComplaintId(
                            rs.getInt("complaint_id"));

                    complaint.setPriority(rs.getString("priority"));
                    complaint.setStatus(rs.getString("status"));

                    complaints.add(complaint);
                }
            }
        }

        return complaints;
    }
}
