package app.morphe.extension.shared.settings.preference;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BaseSettings;

/**
 * Thread-safe bounded ring buffer for debug and backup diagnostics logs (sub-1MB Binder safe).
 */
public final class LogBufferManager {
    private static final int BUFFER_MAX_BYTES = 900_000;
    private static final int BUFFER_MAX_SIZE = 10_000;

    private static final Deque<String> logBuffer = new ConcurrentLinkedDeque<>();
    private static final AtomicInteger logBufferByteSize = new AtomicInteger();

    public static void appendToLogBuffer(String message) {
        Objects.requireNonNull(message);
        logBuffer.addLast(message);
        int newSize = logBufferByteSize.addAndGet(message.length());
        while (newSize > BUFFER_MAX_BYTES || logBuffer.size() > BUFFER_MAX_SIZE) {
            String removed = logBuffer.pollFirst();
            if (removed == null) return;
            newSize = logBufferByteSize.addAndGet(-removed.length());
        }
    }

    public static void exportToClipboard() {
        try {
            if (!BaseSettings.DEBUG.get()) {
                Utils.showToastShort("Debug logs are disabled");
                return;
            }
            if (logBuffer.isEmpty()) {
                Utils.showToastShort("No debug logs found");
                clearLogBufferData();
                return;
            }
            StringBuilder joined = new StringBuilder();
            for (String line : logBuffer) {
                if (joined.length() > 0) joined.append('\n');
                joined.append(line);
            }
            Utils.showToastShort("Debug logs copied to clipboard");
            Utils.setClipboard(joined.toString());
        } catch (Exception ex) {
            String msg = "Failed to export logs: " + ex.getMessage();
            Utils.showToastLong(msg);
            Logger.printDebug(() -> msg, ex);
        }
    }

    private static void clearLogBufferData() {
        while (!logBuffer.isEmpty()) {
            String removed = logBuffer.pollFirst();
            if (removed != null) logBufferByteSize.addAndGet(-removed.length());
        }
    }

    public static List<String> snapshot() {
        return Collections.unmodifiableList(new ArrayList<>(logBuffer));
    }

    public static void clearLogBuffer() {
        if (!BaseSettings.DEBUG.get()) {
            Utils.showToastShort("Debug logs are disabled");
            return;
        }
        Utils.showToastShort("Debug logs cleared");
        clearLogBufferData();
    }
}
