import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Handles system logging operations with precise timestamp formatting.
 * Each call to {@link #writeLog} adds one line to the end of the log file, so the file
 * keeps a running history of activity across every run of the program.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 2.3
 * @since November 14, 2026
 */
public class Log {
    /** The name of the file that log entries are written to */
    private final String logFileName;

    /** The format used for each entry's timestamp, for example "14:05:33 11/29/26" */
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss MM/dd/yy");

    /**
     * Constructs a Log that writes to the given file. The file is created the first time
     * an entry is written if it does not already exist.
     *
     * @param logFileName the name of the file to write log entries to
     */
    public Log(String logFileName) {
        this.logFileName = logFileName;
    }

    /**
     * Returns the name of the log file.
     *
     * @return the name of the file that log entries are written to
     */
    public String getLogFileName() {
        return logFileName;
    }

    /**
     * Writes a structured log entry to the end of the log file, in the form
     * "timestamp - username action", prints an error message if the file cannot be written
     *
     * @param username the user performing the action (or "System" / "Guest")
     * @param action   description of the action
     */
    public void writeLog(String username, String action) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String logEntry = timestamp + " - " + username + " " + action;

        // true = append mode, so new entries are added after the existing ones instead of replacing the file
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(logFileName, true))) {
            bw.write(logEntry);
            bw.newLine();
        } catch (IOException e) {
            // Logging problems should never crash the dealership system, so just report them
            System.out.println("Error writing to log file: " + e.getMessage());
        }
    }
}
