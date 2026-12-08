
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class ComplaintReports {

    // Category-wise complaint count
    public List<Map<String, Object>> getCategoryReports()
            throws SQLException {

        List<Map<String, Object>> reports = new ArrayList<>();

        Connection con = DBConnection.getConnection();

        String sql = "SELECT category, COUNT(*) AS total " +
                "FROM complaints GROUP BY category";

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {

            Map<String, Object> report = new HashMap<>();

            report.put("name", rs.getString("category"));
            report.put("count", rs.getInt("total"));

            reports.add(report);
        }

        con.close();

        return reports;
    }

    // Status-wise complaint count
    public List<Map<String, Object>> getStatusReports()
            throws SQLException {

        List<Map<String, Object>> reports = new ArrayList<>();

        Connection con = DBConnection.getConnection();

        String sql = "SELECT status, COUNT(*) AS total " +
                "FROM complaints GROUP BY status";

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {

            Map<String, Object> report = new HashMap<>();

            report.put("status", rs.getString("status"));
            report.put("count", rs.getInt("total"));

            reports.add(report);
        }

        con.close();

        return reports;
    }

    // Building-wise complaint analytics
    public List<Map<String, Object>> getBuildingReports() {

        ComplaintDAO dao = new ComplaintDAO();

        Map<String, Long> buildingCounts = dao.getAllComplaints()
                .stream()
                .filter(c -> c.get("building") != null)
                .collect(Collectors.groupingBy(
                        c -> c.get("building").toString(),
                        Collectors.counting()));

        return buildingCounts.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue()
                        .reversed())
                .map(entry -> {
                    Map<String, Object> report = new HashMap<>();
                    report.put("name", entry.getKey());
                    report.put("count", entry.getValue());
                    return report;
                })
                .collect(Collectors.toList());
    }

    // Recurring problems based on category and building
    public List<Map<String, Object>> getRecurringProblemReports() {

        ComplaintDAO dao = new ComplaintDAO();

        Map<String, Long> problemCounts = dao.getAllComplaints()
                .stream()
                .filter(c -> c.get("category") != null
                        && c.get("building") != null)
                .collect(Collectors.groupingBy(
                        c -> c.get("category").toString().trim().toUpperCase()
                                + " - "
                                + c.get("building").toString().trim(),
                        Collectors.counting()));

        return problemCounts.entrySet()
                .stream()
                .filter(entry -> entry.getValue() > 1)
                .sorted(Map.Entry.<String, Long>comparingByValue()
                        .reversed())
                .map(entry -> {
                    Map<String, Object> report = new HashMap<>();
                    report.put("name", entry.getKey());
                    report.put("count", entry.getValue());
                    return report;
                })
                .collect(Collectors.toList());
    }

}