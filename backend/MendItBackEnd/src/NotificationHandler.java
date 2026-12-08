
import com.sun.net.httpserver.HttpExchange;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.sql.SQLException;
import java.util.*;

public class NotificationHandler {

    private NotificationDAO dao = new NotificationDAO();
    private ObjectMapper mapper = new ObjectMapper();

// Get student notifications
public void handleGetNotifications(HttpExchange exchange)
        throws IOException {

    if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
        sendResponse(exchange, 405, Map.of("message", "Wrong request method."));
        return;
    }

    String query = exchange.getRequestURI().getQuery();

    if (query == null) {
        sendResponse(exchange, 400, Map.of("message", "Student ID is required."));
        return;
    }

    try {
        String studentIdValue = null;

        // Extract studentId from query parameters
        String[] parameters = query.split("&");

        for (String parameter : parameters) {
            if (parameter.startsWith("studentId=")) {
                studentIdValue = parameter.substring("studentId=".length());
                break;
            }
        }

        if (studentIdValue == null || studentIdValue.isEmpty()) {
            sendResponse(exchange, 400, Map.of("message", "Student ID is required."));
            return;
        }

        int studentId = Integer.parseInt(studentIdValue);

        if (studentId <= 0) {
            sendResponse(exchange, 400, Map.of("message", "Invalid student ID."));
            return;
        }

        List<Map<String, Object>> notifications =
                dao.getNotifications(studentId);

        sendResponse(exchange, 200, Map.of(
                "success", true,
                "notifications", notifications
        ));

    } catch (NumberFormatException e) {
        sendResponse(exchange, 400, Map.of("message", "Invalid student ID."));
    } catch (SQLException e) {
        sendResponse(exchange, 500, Map.of("message", "Could not load notifications."));
    }
}

    // Mark notification as read
    public void handleMarkAsRead(HttpExchange exchange)
            throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendResponse(exchange, 405, Map.of("message", "Wrong request method."));
            return;
        }

        try {
            Map request = mapper.readValue(exchange.getRequestBody(), Map.class);

            int studentId = Integer.parseInt(request.get("studentId").toString());
            int notificationId = Integer.parseInt(request.get("notificationId").toString());

            if (studentId <= 0 || notificationId <= 0) {
                sendResponse(exchange, 400, Map.of("message", "Invalid IDs."));
                return;
            }

            boolean updated = dao.markAsRead(notificationId, studentId);

            if (updated) {
                sendResponse(exchange, 200, Map.of(
                        "success", true,
                        "message", "Notification marked as read."
                ));
            } else {
                sendResponse(exchange, 404, Map.of("message", "Notification not found."));
            }

        } catch (NumberFormatException | NullPointerException e) {
            sendResponse(exchange, 400, Map.of("message", "Invalid or missing IDs."));
        } catch (SQLException e) {
            sendResponse(exchange, 500, Map.of("message", "Could not update notification."));
        }
    }

    // Send response to frontend
    private void sendResponse(HttpExchange exchange, int status, Map data)
            throws IOException {

        byte[] result = mapper.writeValueAsBytes(data);

        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, result.length);

        OutputStream out = exchange.getResponseBody();
        out.write(result);
        out.close();
    }
}