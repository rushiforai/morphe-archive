package app.morphe.extension.shared;

import static app.morphe.extension.shared.settings.BaseSettings.DEBUG;
import static app.morphe.extension.shared.settings.BaseSettings.DEBUG_STACKTRACE;
import static app.morphe.extension.shared.settings.BaseSettings.DEBUG_TOAST_ON_ERROR;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.PrintWriter;
import java.io.StringWriter;

import app.morphe.extension.shared.diagnostics.DiagnosticRedactor;
import app.morphe.extension.shared.diagnostics.SafeLog;
import app.morphe.extension.shared.diagnostics.SessionLogManager;
import app.morphe.extension.shared.settings.preference.LogBufferManager;

/**
 * Thread-safe Morphe logger routed to Android Logcat, {@link LogBufferManager}, and {@link SessionLogManager}.
 */
public class Logger {
    @FunctionalInterface
    public interface LogMessage {
        @NonNull String buildMessageString();
    }

    private enum LogLevel { DEBUG, INFO, ERROR }

    private static final String MORPHE_LOG_TAG_PREFIX = "morphe: ";
    private static final String LOGGER_CLASS_NAME = Logger.class.getName();

    private static String getOuterClassSimpleName(Object obj) {
        Class<?> cls = obj.getClass();
        String full = cls.getName();
        int dollar = full.indexOf('$');
        return dollar < 0 ? cls.getSimpleName() : full.substring(full.lastIndexOf('.') + 1, dollar);
    }

    private static void logInternal(LogLevel level, LogMessage message, @Nullable Throwable ex,
                                    boolean includeStackTrace, boolean showToast) {
        String className = getOuterClassSimpleName(message);
        StringBuilder sb = new StringBuilder(message.buildMessageString());
        if (ex != null && ex.getMessage() != null) sb.append("\nException: ").append(ex.getMessage());
        if (includeStackTrace) {
            StringWriter sw = new StringWriter();
            new Throwable().printStackTrace(new PrintWriter(sw));
            String st = sw.toString();
            int idx = st.lastIndexOf(LOGGER_CLASS_NAME);
            int nl = idx >= 0 ? st.indexOf('\n', idx) : -1;
            if (nl >= 0) sb.append(st.substring(nl));
        }
        if (ex != null) {
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            sb.append('\n').append(sw);
        }

        String safeText = DiagnosticRedactor.sanitize(sb.toString());
        String formatted = className + ": " + safeText;
        LogBufferManager.appendToLogBuffer(formatted);
        try { SessionLogManager.appendLog(className, level.name(), safeText, null); } catch (Throwable ignored) {}

        String tag = MORPHE_LOG_TAG_PREFIX + className;
        if (level == LogLevel.DEBUG) SafeLog.d(tag, safeText);
        else if (level == LogLevel.INFO) SafeLog.i(tag, safeText);
        else SafeLog.e(tag, safeText);

        if (showToast) Utils.showToastLong(formatted);
    }

    private static boolean includeStackTrace() {
        return Utils.context != null && DEBUG_STACKTRACE.get();
    }

    public static void printDebug(LogMessage message) { printDebug(message, null); }
    public static void printDebug(LogMessage message, @Nullable Exception ex) {
        if (Utils.context == null || DEBUG.get()) {
            logInternal(LogLevel.DEBUG, message, ex, includeStackTrace(), false);
        }
    }

    public static void printInfo(LogMessage message) { printInfo(message, null); }
    public static void printInfo(LogMessage message, @Nullable Exception ex) {
        logInternal(LogLevel.INFO, message, ex, includeStackTrace(), false);
    }

    public static void printException(LogMessage message) { printException(message, null); }
    public static void printException(LogMessage message, @Nullable Throwable ex) {
        boolean toast = Utils.context != null && DEBUG_TOAST_ON_ERROR.get();
        logInternal(LogLevel.ERROR, message, ex, includeStackTrace(), toast);
    }
}
