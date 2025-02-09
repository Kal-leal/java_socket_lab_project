package server;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ServerLogger {
    private static final String LOG_FILE = "logs/server_log.txt";

    /**
     * Logs a transaction with timestamp, user, and details.
     *
     * @param user     The user involved in the transaction.
     * @param action   The action performed (e.g., "LOGIN", "ADD_SPICE").
     * @param details  Additional information about the transaction.
     */
    public static synchronized void log(String user, String action, String details) {
        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             PrintWriter pw = new PrintWriter(fw)) {

            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            String logEntry = String.format("[%s] User: %s | Action: %s | Details: %s", timestamp, user, action, details);

            pw.println(logEntry);
            System.out.println("LOG: " + logEntry);  // Optional: Display log in the console

        } catch (IOException e) {
            System.err.println("Logging error: " + e.getMessage());
        }
    }
}

