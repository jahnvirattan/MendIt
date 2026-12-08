
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.*;
import java.util.*;

public class ComplaintCSVHandler {

    public void exportComplaints(HttpExchange exchange) throws IOException {

        File file = null;

        try {
            // Read filters from the URL
            Map<String, String> filters = getFilters(exchange);

            String type = filters.getOrDefault("type", "all");
            String status = filters.getOrDefault("status", "");
            String priority = filters.getOrDefault("priority", "");
            String search = filters.getOrDefault("search", "").trim();

            // SQL query
            StringBuilder sql = new StringBuilder("""
                    SELECT c.*, u.full_name AS student_name
                    FROM complaints c
                    LEFT JOIN users u ON c.student_id = u.user_id
                    WHERE 1=1
                    """);

            List<String> values = new ArrayList<>();

            // Apply filters only for Export Filtered
            if (type.equals("filtered")) {

                if (!status.isEmpty() && !status.equals("ALL")) {
                    sql.append(" AND c.status = ?");
                    values.add(status);
                }

                if (!priority.isEmpty() && !priority.equals("ALL")) {
                    sql.append(" AND c.priority = ?");
                    values.add(priority);
                }

                if (!search.isEmpty()) {
                    sql.append("""
                             AND (
                                CAST(c.complaint_id AS CHAR) LIKE ?
                                OR c.title LIKE ?
                                OR u.full_name LIKE ?
                                OR c.category LIKE ?
                                OR c.building LIKE ?
                            )
                            """);

                    String searchValue = "%" + search + "%";

                    for (int i = 0; i < 5; i++) {
                        values.add(searchValue);
                    }
                }
            }

            sql.append(" ORDER BY c.submitted_at DESC");

            // Create a temporary CSV file
            file = Files.createTempFile("complaints-", ".csv").toFile();

            try (
                    Connection con = DBConnection.getConnection();
                    PreparedStatement ps = con.prepareStatement(sql.toString());
                    BufferedWriter writer = new BufferedWriter(
                            new FileWriter(file, StandardCharsets.UTF_8))
            ) {

                // Add filter values to the query
                for (int i = 0; i < values.size(); i++) {
                    ps.setString(i + 1, values.get(i));
                }

                // CSV headings
                writer.write("Complaint ID,Student ID,Student Name,Title,Description,Category,Building,Room/Area,Floor,Priority,Status,Admin Note,Photo Path,Submitted At");
                writer.newLine();

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        String[] row = {
                                rs.getString("complaint_id"),
                                rs.getString("student_id"),
                                rs.getString("student_name"),
                                rs.getString("title"),
                                rs.getString("description"),
                                rs.getString("category"),
                                rs.getString("building"),
                                rs.getString("room_or_area"),
                                rs.getString("floor"),
                                rs.getString("priority"),
                                rs.getString("status"),
                                rs.getString("admin_note"),
                                rs.getString("photo_path"),
                                rs.getString("submitted_at")
                        };

                        // Write each complaint as one CSV row
                        for (int i = 0; i < row.length; i++) {
                            if (i > 0) {
                                writer.write(",");
                            }

                            String value = row[i] == null ? "" : row[i];

                            // Escape quotes and commas correctly
                            writer.write("\"" + value.replace("\"", "\"\"") + "\"");
                        }

                        writer.newLine();
                    }
                }
            }

            // Send CSV file to the browser
            exchange.getResponseHeaders().set(
                    "Content-Type", "text/csv; charset=UTF-8");

            exchange.getResponseHeaders().set(
                    "Content-Disposition",
                    "attachment; filename=\"complaints.csv\"");

            exchange.sendResponseHeaders(200, file.length());

            try (
                    InputStream input = new FileInputStream(file);
                    OutputStream output = exchange.getResponseBody()
            ) {
                input.transferTo(output);
            }

        } catch (SQLException e) {
            sendError(exchange, 500, "Could not export complaints.");
            System.out.println("CSV Error: " + e.getMessage());

        } finally {
            if (file != null) {
                Files.deleteIfExists(file.toPath());
            }
        }
    }

    // Read URL filters
    private Map<String, String> getFilters(HttpExchange exchange) {

        Map<String, String> filters = new HashMap<>();

        String query = exchange.getRequestURI().getRawQuery();

        if (query != null) {
            for (String parameter : query.split("&")) {

                String[] parts = parameter.split("=", 2);

                String key = URLDecoder.decode(
                        parts[0], StandardCharsets.UTF_8);

                String value = parts.length > 1
                        ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                        : "";

                filters.put(key, value);
            }
        }

        return filters;
    }

    // Send error response
    private void sendError(
            HttpExchange exchange, int status, String message)
            throws IOException {

        byte[] response = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "text/plain; charset=UTF-8");

        exchange.sendResponseHeaders(status, response.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}