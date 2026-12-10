
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.CountDownLatch;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Server {

    public static void main(String[] args) {
        // To manage background overdue tasks, we can use a ScheduledExecutorService to periodically refresh overdue flags. -a
        ScheduledExecutorService overdueScheduler =
                Executors.newSingleThreadScheduledExecutor();


        try {
            HttpServer server = HttpServer.create(
                    new InetSocketAddress(8080), 0);

            server.createContext("/api", new Api());
                    server.createContext(
                    "/uploads/complaints/",
                    new ComplaintPhotoHandler()
            );

            server.setExecutor(null);

            server.start();

            // DAO to check overdue flags and update them in the database. This will ensure that the overdue status of complaints is always up-to-date, even if the server is running for a long time without any new requests.
            ComplaintDAO complaintDAO = new ComplaintDAO();

            // To run overdue checks in the background
            Runnable overdueTask = () -> {
                try {
                    complaintDAO.refreshOverdueFlags();
                } catch (SQLException e) {
                    System.err.println(
                            "Overdue check failed: " + e.getMessage()
                    );
                }
            };

            // First check immediately, then every 1 minute.
            overdueScheduler.scheduleWithFixedDelay(
                    overdueTask,
                    0,
                    1,
                    TimeUnit.MINUTES
            );

            System.out.println("================================");
            System.out.println("       MENDIT BACKEND STARTED");
            System.out.println("================================");
            System.out.println("Server running at: http://localhost:8080");
            System.out.println("API available at: http://localhost:8080/api");
            System.out.println("================================");

            // Keep the Java application alive.
            new CountDownLatch(1).await();

        } catch (IOException e) {
            System.out.println("Could not start MendIt server.");
            e.printStackTrace();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("MendIt server was interrupted.");
        }finally {
            // Will stop the overdue scheduler when the server is shutting down. This ensures that no new overdue checks are started after the server is stopped.
            overdueScheduler.shutdownNow();
        }
    }
}
