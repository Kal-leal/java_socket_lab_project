package common;

import java.sql.Timestamp;

public class Logger {
    private final String name;

    public Logger(String name) {
        this.name = name;
    }

    public void info(String message) {
        log(message, "INFO");
    }

    public void warning(String message) {
        log(message, "WARNING");
    }

    public void error(String message) {
        log(message, "ERROR");
    }

    private void log(String message, String logLevel) {
        System.out.printf("%s %s [%s] %s \n", getTimestamp(), name, logLevel, message);

    }

    public static Timestamp getTimestamp() {
        return new Timestamp(System.currentTimeMillis());
    }

    public void error(Exception e) {
        System.out.printf("%s %s [%s] %s \n", getTimestamp(), name, "ERROR", e);
        System.out.println(e);
    }

}
