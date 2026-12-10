
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.net.URLDecoder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class Api implements HttpHandler {

    // Student authentication
    private final StudentAuthHandler studentAuthHandler = new StudentAuthHandler();

    // Admin authentication
    private final AdminAuthHandler adminAuthHandler = new AdminAuthHandler();

    // Student dashboard
    private final StudentDashboardHandler studentDashboardHandler = new StudentDashboardHandler();

    // Student complaint submission and history
    private final StudentComplaintHandler studentComplaintHandler = new StudentComplaintHandler();

    // Admin dashboard
    private final AdminDashboard adminDashboard = new AdminDashboard();

    // Complaint reports
    private final ComplaintReports complaintReports = new ComplaintReports();

    // Admin complaint management
    private final ComplaintHandler complaintHandler = new ComplaintHandler();

    private final ComplaintGenericDAO complaintGenericDAO = new ComplaintGenericDAO();

    // Complaint upvote handler
    private final ComplaintUpvoteHandler complaintUpvoteHandler = new ComplaintUpvoteHandler();

    // Admin profile
    private final AdminProfileHandler adminProfileHandler = new AdminProfileHandler();

    // Feedback
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();

    // Notification management
    private final NotificationHandler notificationHandler = new NotificationHandler();

    // CSV export
    private final ComplaintCSVHandler csvHandler = new ComplaintCSVHandler();

    // Convert Java data into JSON
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        // CORS settings
        String origin = exchange.getRequestHeaders().getFirst("Origin");

        if ("http://localhost:5173".equals(origin)
                || "http://localhost:5174".equals(origin)) {

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Origin", origin);
        }

        exchange.getResponseHeaders().set("Vary", "Origin");

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS");

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers", "Content-Type");

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Credentials", "true");

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // CORS preflight
        if (method.equalsIgnoreCase("OPTIONS")) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        // STUDENT REGISTRATION
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/auth/register")) {
            studentAuthHandler.handleStudentRegistration(exchange);
            return;
        }

        // STUDENT LOGIN
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/auth/login")) {
            studentAuthHandler.handleStudentLogin(exchange);
            return;
        }

        // ADMIN REGISTRATION
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/admin/register")) {
            adminAuthHandler.handleAdminRegistration(exchange);
            return;
        }

        // ADMIN LOGIN
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/admin/login")) {
            adminAuthHandler.handleAdminLogin(exchange);
            return;
        }

        // STUDENT DASHBOARD
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/student/dashboard")) {
            studentDashboardHandler.handleDashboard(exchange);
            return;
        }

        // STUDENT PROFILE UPDATE
        if (method.equalsIgnoreCase("PUT")
                && path.equals("/api/student/profile")) {
            studentDashboardHandler.handleUpdateProfile(exchange);
            return;
        }

        // ADMIN PROFILE - FETCH DETAILS
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/admin/profile")) {
            adminProfileHandler.handleGetProfile(exchange);
            return;
        }

        // ADMIN PROFILE - UPDATE DETAILS
        if (method.equalsIgnoreCase("PUT")
                && path.equals("/api/admin/profile")) {
            adminProfileHandler.handleUpdateProfile(exchange);
            return;
        }

        // STUDENT COMPLAINT SUBMISSION
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/student/complaints")) {
            studentComplaintHandler.handleSubmit(exchange);
            return;
        }

        // STUDENT COMPLAINT HISTORY
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/student/complaints")) {
            studentComplaintHandler.handleStudentComplaints(exchange);
            return;
        }

        // STUDENT FEEDBACK
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/student/feedback")) {
            studentComplaintHandler.handleFeedbackSubmit(exchange);
            return;
        }
        // STUDENT COMPLAINT UPVOTE
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/student/complaints/upvote")) {

            // Handle the upvote request
            complaintUpvoteHandler.handleUpvote(exchange);
            return;
        }
        // STUDENT COMPLAINT SIMILARITY CHECK
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/student/complaints/check-similarity")) {

            // Check for existing similar complaints
            studentComplaintHandler.handleSimilarityCheck(exchange);
            return;
        }

        // GET STUDENT NOTIFICATIONS
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/student/notifications")) {
            notificationHandler.handleGetNotifications(exchange);
            return;
        }

        // MARK NOTIFICATION AS READ
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/student/notifications/read")) {
            notificationHandler.handleMarkAsRead(exchange);
            return;
        }

        // ADMIN DASHBOARD STATISTICS
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/admin/dashboard")) {

            try {
                Map<String, Object> response = new HashMap<>();

                response.put("success", true);
                response.put("data", adminDashboard.getStatistics());

                sendJson(exchange, 200, response);

            } catch (SQLException e) {
                e.printStackTrace();
                sendError(exchange);
            }

            return;
        }

        // RECENT COMPLAINTS
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/admin/recent-complaints")) {

            try {
                Map<String, Object> response = new HashMap<>();

                response.put("success", true);
                response.put("data", adminDashboard.getRecentComplaints());

                sendJson(exchange, 200, response);

            } catch (SQLException e) {
                e.printStackTrace();
                sendError(exchange);
            }

            return;
        }

        // CATEGORY REPORTS
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/admin/reports/categories")) {

            try {
                Map<String, Object> response = new HashMap<>();

                response.put("success", true);
                response.put("data", complaintReports.getCategoryReports());

                sendJson(exchange, 200, response);

            } catch (SQLException e) {
                e.printStackTrace();
                sendError(exchange);
            }

            return;
        }

        // STATUS REPORTS
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/admin/reports/status")) {

            try {
                Map<String, Object> response = new HashMap<>();

                response.put("success", true);
                response.put("data", complaintReports.getStatusReports());

                sendJson(exchange, 200, response);

            } catch (SQLException e) {
                e.printStackTrace();
                sendError(exchange);
            }

            return;
        }

        // BUILDING-WISE COMPLAINT REPORTS
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/admin/reports/buildings")) {

            try {
                Map<String, Object> response = new HashMap<>();

                response.put("success", true);
                response.put("data",
                        complaintReports.getBuildingReports());

                sendJson(exchange, 200, response);

            } catch (Exception e) {
                e.printStackTrace();
                sendError(exchange);
            }

            return;
        }

        // RECURRING PROBLEM REPORTS
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/admin/reports/recurring")) {

            try {
                Map<String, Object> response = new HashMap<>();

                response.put("success", true);
                response.put("data",
                        complaintReports.getRecurringProblemReports());

                sendJson(exchange, 200, response);

            } catch (Exception e) {
                e.printStackTrace();
                sendError(exchange);
            }

            return;
        }

        // ADMIN - GET FEEDBACK FOR A COMPLAINT
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/admin/complaints/feedback")) {

            try {
                String query = exchange.getRequestURI().getQuery();

                if (query == null || !query.startsWith("complaintId=")) {
                    sendResponse(exchange, 400,
                            "{\"success\":false,\"message\":\"Complaint ID is required.\"}");
                    return;
                }

                int complaintId = Integer.parseInt(
                        query.substring("complaintId=".length()));

                Map<String, Object> response = new HashMap<>();

                response.put("success", true);
                response.put("data",
                        feedbackDAO.getFeedbackByComplaintId(complaintId));

                sendJson(exchange, 200, response);

            } catch (NumberFormatException e) {
                sendResponse(exchange, 400,
                        "{\"success\":false,\"message\":\"Invalid complaint ID.\"}");

            } catch (SQLException e) {
                e.printStackTrace();
                sendError(exchange);
            }

            return;
        }

        // ADMIN COMPLAINT MANAGEMENT

        // EXPORT COMPLAINTS AS CSV
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/admin/complaints/export")) {
            csvHandler.exportComplaints(exchange);
            return;
        }

        // =====================================
        // GET COMPLAINTS BY STATUS USING GENERIC DAO
        // =====================================
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/admin/complaints/by-status")) {

            try {
                String query = exchange.getRequestURI().getQuery();

                if (query == null || !query.startsWith("status=")) {
                    sendResponse(exchange, 400,
                            "{\"success\":false,\"message\":\"Status is required.\"}");
                    return;
                }

                String status = null;

                for (String parameter : query.split("&")) {
                    String[] parts = parameter.split("=", 2);

                    if (parts.length == 2 && parts[0].equals("status")) {
                        status = URLDecoder.decode(
                                parts[1], StandardCharsets.UTF_8);
                        break;
                    }
                }

                if (status == null || status.isBlank()) {
                    sendResponse(exchange, 400,
                            "{\"success\":false,\"message\":\"Status is required.\"}");
                    return;
                }

                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("data",
                        complaintGenericDAO.getComplaintsByStatus(status));

                sendJson(exchange, 200, response);

            } catch (SQLException e) {
                e.printStackTrace();
                sendError(exchange);
            }

            return;
        }
        if (method.equalsIgnoreCase("GET")
            && path.equals("/api/admin/complaints/history")) {
        complaintHandler.getComplaintHistory(exchange);
        return;
}
        // GET ALL STUDENT COMPLAINTS
        if (method.equalsIgnoreCase("GET")
                && path.equals("/api/admin/complaints")) {
            complaintHandler.getAllComplaints(exchange);
            return;
        }

        // UPDATE COMPLAINT STATUS
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/admin/complaints/status")) {
            complaintHandler.updateStatus(exchange);
            return;
        }

        // UPDATE COMPLAINT PRIORITY
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/admin/complaints/priority")) {
            complaintHandler.updatePriority(exchange);
            return;
        }

        // ADD ADMIN NOTE
        if (method.equalsIgnoreCase("POST")
                && path.equals("/api/admin/complaints/note")) {
            complaintHandler.addAdminNote(exchange);
            return;
        }

        // DEFAULT RESPONSE
        if (method.equalsIgnoreCase("GET")) {

            String response = """
                    {
                        "success": true,
                        "message": "Welcome to MendIt API!"
                    }
                    """;

            sendResponse(exchange, 200, response);

        } else {

            String response = """
                    {
                        "success": false,
                        "message": "This API request is not supported yet."
                    }
                    """;

            sendResponse(exchange, 405, response);
        }
    }

    // Send Java objects as JSON
    private void sendJson(
            HttpExchange exchange,
            int statusCode,
            Object data) throws IOException {

        byte[] responseBytes = mapper.writeValueAsBytes(data);

        exchange.sendResponseHeaders(
                statusCode, responseBytes.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(responseBytes);
        }
    }

    // Send database error
    private void sendError(HttpExchange exchange)
            throws IOException {

        Map<String, Object> response = new HashMap<>();

        response.put("success", false);
        response.put("message", "Unable to fetch dashboard data.");

        sendJson(exchange, 500, response);
    }

    // Send normal text response
    private void sendResponse(
            HttpExchange exchange,
            int statusCode,
            String response) throws IOException {

        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(
                statusCode, responseBytes.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(responseBytes);
        }
    }
}