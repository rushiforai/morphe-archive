package app.template.extension.phaseai;

import java.util.EnumMap;
import java.util.Map;

/** Bounded numeric diagnostics. No free-form messages, identifiers, or payloads are retained. */
public final class PhaseAiDiagnostics {
    public enum Counter {
        FLAG_READER,
        TELEMETRY,
        SESSION_REPLAY,
        SETTINGS,
        BACKUP,
        PAUSE,
        ACCOUNTS
    }

    private static final Map<Counter, long[]> COUNTERS = new EnumMap<>(Counter.class);

    private PhaseAiDiagnostics() {
    }

    public static synchronized void invoked(Counter counter) {
        increment(counter, 0);
    }

    public static synchronized void suppressed(Counter counter) {
        increment(counter, 1);
    }

    public static synchronized void error(Counter counter) {
        increment(counter, 2);
    }

    private static void increment(Counter counter, int index) {
        if (counter == null) throw new IllegalArgumentException("counter == null");
        long[] values = COUNTERS.computeIfAbsent(counter, ignored -> new long[3]);
        if (values[index] < Long.MAX_VALUE) values[index]++;
    }

    public static synchronized Map<Counter, long[]> snapshot() {
        Map<Counter, long[]> copy = new EnumMap<>(Counter.class);
        for (Map.Entry<Counter, long[]> entry : COUNTERS.entrySet()) {
            copy.put(entry.getKey(), entry.getValue().clone());
        }
        return copy;
    }

    public static synchronized void reset() {
        COUNTERS.clear();
    }
}
