package com.skillswap.exchange.util;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility class for application logging.
 * Logs to both console and file.
 */
public class LoggerUtil {
    private static final String LOG_FILE = "skillswap.log";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static void log(String level, String message) {
        String timestamp = DATE_FORMAT.format(new Date());
        String logEntry = String.format("[%s] [%s] %s", timestamp, level, message);

        System.out.println(logEntry);

        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(logEntry);
        } catch (IOException e) {
            System.err.println("Logging failed: " + e.getMessage());
        }
    }

    public static void info(String message) { log("INFO", message); }
    public static void warn(String message) { log("WARN", message); }
    public static void error(String message) { log("ERROR", message); }
    public static void debug(String message) { log("DEBUG", message); }

    public static void error(String message, Throwable t) {
        log("ERROR", message + " - " + t.getMessage());
    }

    // Compatibility wrappers (for existing service calls)
    public static void logInfo(String message) {
        info(message);
    }

    public static void logError(String message) {
        error(message);
    }
}
