package app.morphe.extension.shared;

public final class Logger {
    @FunctionalInterface
    public interface LogMessage {
        String buildMessageString();
    }

    public static void printInfo(LogMessage msg) {}
    public static void printDebug(LogMessage msg) {}
    public static void printException(LogMessage msg) {}
    public static void printException(LogMessage msg, Throwable t) {}
}
