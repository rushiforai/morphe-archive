package app.zen.extension.tv;

import android.os.SystemClock;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

/**
 * Короткий журнал решений TV mode (плеер, вкладки, разрешения). На телевизоре logcat обычно недоступен,
 * поэтому журнал можно открыть долгим нажатием ОК (1,5 с) на боковой панели и сфотографировать.
 */
final class TvLog {
    private static final int MAX = 80;
    private static final ArrayDeque<String> LINES = new ArrayDeque<>();
    private static String lastLine;
    private static long lastAt;

    private TvLog() {}

    static void add(String line) {
        try {
            Log.i(TvMode.TAG, line);
            long now = SystemClock.uptimeMillis();
            synchronized (LINES) {
                if (line.equals(lastLine) && now - lastAt < 2000) return; // без повторов подряд
                lastLine = line;
                lastAt = now;
                LINES.addLast(new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date()) + "  " + line);
                while (LINES.size() > MAX) LINES.removeFirst();
            }
        } catch (Throwable ignored) {
        }
    }

    static String dump() {
        StringBuilder sb = new StringBuilder();
        synchronized (LINES) {
            for (String l : LINES) sb.append(l).append('\n');
        }
        return sb.length() == 0 ? "Журнал пуст" : sb.toString();
    }
}
