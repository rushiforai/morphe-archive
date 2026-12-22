package android.util;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Captures the extension's actual log lines without a device. */
public final class Log {
    public static final List<String> lines = new CopyOnWriteArrayList<>();

    private Log() {
    }

    public static int i(String tag, String message) {
        lines.add(message);
        return 0;
    }

    public static int e(String tag, String message, Throwable error) {
        lines.add(message + " " + error);
        return 0;
    }
}
