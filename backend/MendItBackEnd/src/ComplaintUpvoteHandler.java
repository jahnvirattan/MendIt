import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Map;

public class ComplaintUpvoteHandler {

    private final ComplaintUpvoteDAO upvoteDAO = new ComplaintUpvoteDAO();
    private final ObjectMapper mapper = new ObjectMapper();

    public void handleUpvote(HttpExchange exchange) throws IOException {

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405,
                    Map.of("success", false, "message", "Method not allowed."));
            return;
        }

        try {
            JsonNode data = mapper.readTree(exchange.getRequestBody());

            int complaintId = data.path("complaintId").asInt();
            int studentId = data.path("studentId").asInt();

            if (complaintId <= 0 || studentId <= 0) {
                sendResponse(exchange, 400,
                        Map.of("success", false, "message",
                                "Valid complaint and student IDs are required."));
                return;
            }

            boolean added = upvoteDAO.addUpvote(complaintId, studentId);

            if (added) {
                int totalUpvotes = upvoteDAO.getUpvoteCount(complaintId);

                sendResponse(exchange, 200,
                        Map.of(
                                "success", true,
                                "message", "Complaint upvoted successfully.",
                                "upvotes", totalUpvotes
                        ));
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            sendResponse(exchange, 409,
                    Map.of("success", false,
                            "message", "You have already upvoted this complaint or the IDs are invalid."));

        } catch (SQLException e) {
            e.printStackTrace();
            sendResponse(exchange, 500,
                    Map.of("success", false,
                            "message", "Unable to save upvote."));

        } catch (Exception e) {
            sendResponse(exchange, 400,
                    Map.of("success", false,
                            "message", "Invalid request data."));
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode,
                              Object response) throws IOException {

        byte[] responseBytes = mapper.writeValueAsString(response)
                .getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json"
        );

        exchange.sendResponseHeaders(statusCode, responseBytes.length);

        exchange.getResponseBody().write(responseBytes);
        exchange.getResponseBody().close();
    }
}