
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ComplaintSimilarityService {

    private final ComplaintSubmissionDAO complaintDAO =
            new ComplaintSubmissionDAO();

    // Minimum similarity percentage required for a match
    private static final double SIMILARITY_THRESHOLD = 40.0;

    // NEW: Find duplicate complaints submitted by the SAME student
    public Map<String, Object> findDuplicateComplaint(
            StudentComplaint newComplaint) throws SQLException {

        List<StudentComplaint> existingComplaints =
                complaintDAO.getStudentExistingComplaints(
                        newComplaint.getCategory(),
                        newComplaint.getBuilding(),
                        newComplaint.getStudentId()
                );

        Map<String, Object> duplicateComplaint = null;
        double highestSimilarity = SIMILARITY_THRESHOLD;

        for (StudentComplaint existing : existingComplaints) {

            double similarity = calculateSimilarity(
                    newComplaint,
                    existing
            );

            if (similarity >= highestSimilarity) {

                highestSimilarity = similarity;

                duplicateComplaint = createComplaintResult(
                        existing,
                        similarity
                );
            }
        }

        return duplicateComplaint;
    }

    // Find similar complaints submitted by OTHER students
    public List<Map<String, Object>> findSimilarComplaints(
            StudentComplaint newComplaint) throws SQLException {

        List<StudentComplaint> existingComplaints =
                complaintDAO.getExistingComplaints(
                        newComplaint.getCategory(),
                        newComplaint.getBuilding(),
                        newComplaint.getStudentId()
                );

        List<Map<String, Object>> similarComplaints =
                new ArrayList<>();

        for (StudentComplaint existing : existingComplaints) {

            double similarity = calculateSimilarity(
                    newComplaint,
                    existing
            );

            if (similarity >= SIMILARITY_THRESHOLD) {

                similarComplaints.add(
                        createComplaintResult(existing, similarity)
                );
            }
        }

        // Sort complaints from highest to lowest similarity
        Collections.sort(similarComplaints, (first, second) ->
                Double.compare(
                        ((Number) second.get("similarity")).doubleValue(),
                        ((Number) first.get("similarity")).doubleValue()
                )
        );

        return similarComplaints;
    }

    // Create complaint details for the response
    private Map<String, Object> createComplaintResult(
            StudentComplaint existing,
            double similarity) {

        Map<String, Object> result = new HashMap<>();

        result.put("complaintId", existing.getComplaintId());
        result.put("title", existing.getTitle());
        result.put("description", existing.getDescription());
        result.put("category", existing.getCategory());
        result.put("building", existing.getBuilding());
        result.put("floor", existing.getFloor());
        result.put("roomOrArea", existing.getRoomOrArea());
        result.put("status", existing.getStatus());
        result.put("similarity", Math.round(similarity));

        return result;
    }

    // Calculate similarity using text and location
    private double calculateSimilarity(
            StudentComplaint first,
            StudentComplaint second) {

        String firstText = normalize(
                first.getTitle() + " " + first.getDescription()
        );

        String secondText = normalize(
                second.getTitle() + " " + second.getDescription()
        );

        double textSimilarity = calculateTextSimilarity(
                firstText,
                secondText
        );

        // Text contributes 70% to the similarity score
        double totalScore = textSimilarity * 0.70;
        double totalWeight = 0.70;

        // Compare floor when both complaints have floor details
        if (hasText(first.getFloor()) && hasText(second.getFloor())) {

            if (normalize(first.getFloor()).equals(
                    normalize(second.getFloor()))) {

                totalScore += 15;
            }

            totalWeight += 0.15;
        }

        // Compare room or area details
        if (hasText(first.getRoomOrArea())
                && hasText(second.getRoomOrArea())) {

            if (normalize(first.getRoomOrArea()).equals(
                    normalize(second.getRoomOrArea()))) {

                totalScore += 15;
            }

            totalWeight += 0.15;
        }

        return (totalScore / totalWeight) * 100;
    }

    // Calculate text similarity using word frequency
    private double calculateTextSimilarity(
            String firstText,
            String secondText) {

        String[] firstWords = firstText.split("\\s+");
        String[] secondWords = secondText.split("\\s+");

        Map<String, Integer> wordFrequency = new HashMap<>();

        // Store word frequencies from the first complaint
        for (String word : firstWords) {

            if (!word.isBlank()) {
                wordFrequency.put(
                        word,
                        wordFrequency.getOrDefault(word, 0) + 1
                );
            }
        }

        int commonWords = 0;

        // Compare words with the second complaint
        for (String word : secondWords) {

            if (!word.isBlank()
                    && wordFrequency.getOrDefault(word, 0) > 0) {

                commonWords++;

                wordFrequency.put(
                        word,
                        wordFrequency.get(word) - 1
                );
            }
        }

        int totalWords = Math.max(
                firstWords.length,
                secondWords.length
        );

        if (totalWords == 0) {
            return 0;
        }

        return (commonWords * 100.0) / totalWords;
    }

    // Normalize text before comparison
    private String normalize(String text) {

        return text.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    // Check whether a location field contains text
    private boolean hasText(String text) {
        return text != null && !text.isBlank();
    }
}
