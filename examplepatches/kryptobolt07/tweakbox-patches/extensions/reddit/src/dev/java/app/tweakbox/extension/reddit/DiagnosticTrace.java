package app.tweakbox.extension.reddit;

import java.util.ArrayDeque;

/** Process-local, bounded, with elapsed times only. Callers supply fixed labels and aggregates. */
final class DiagnosticTrace {
    private final ArrayDeque<String> entries = new ArrayDeque<>();
    private volatile boolean active;
    private long start;
    private int discarded;

    boolean active() { return active; }

    synchronized void record(boolean enabled, long now) {
        entries.clear();
        discarded = 0;
        start = now;
        active = enabled;
    }

    synchronized void add(long now, String event) {
        if (!active || now < start) return;
        if (entries.size() == 180) {
            entries.removeFirst();
            discarded++;
        }
        entries.addLast("+" + (now - start) + "ms " + event.substring(0, Math.min(220, event.length())));
    }

    synchronized String report() {
        if (!active) return "";
        return "Events (older entries dropped: " + discarded + ")\n" + String.join("\n", entries);
    }
}
