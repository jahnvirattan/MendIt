
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import io.github.cdimascio.dotenv.Dotenv;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/mendit_db";

    public static Connection getConnection() throws SQLException {

        Path currentDirectory = Paths.get("").toAbsolutePath();

        Path envPath = currentDirectory.resolve(".env");

        if (!Files.exists(envPath)) {
            envPath = currentDirectory
                    .resolve("backend")
                    .resolve("MendItBackEnd")
                    .resolve(".env");
        }

        if (!Files.exists(envPath)) {
            throw new SQLException(
                    ".env file not found. Checked: "
                            + currentDirectory);
        }

        Dotenv dotenv = Dotenv.configure()
                .directory(envPath.getParent().toString())
                .ignoreIfMissing()
                .load();

        String user = dotenv.get("DB_USER");
        String password = dotenv.get("DB_PASSWORD");

        if (user == null || password == null) {
            throw new SQLException(
                    "Database credentials are not configured in .env");
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC driver not found.", e);
        }

        return DriverManager.getConnection(URL, user, password);
    }
}
