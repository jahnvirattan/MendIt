public class NotificationTest {

    public static void main(String[] args) {

        ComplaintTransactionDAO dao =
                new ComplaintTransactionDAO();

        boolean result = dao.updateComplaintAndNotify(
                2,
                "IN_PROGRESS",
                "HIGH",
                "Admin has started working on this issue.",
                "Your projector complaint is now in progress."
        );

        System.out.println("Result: " + result);
    }
}