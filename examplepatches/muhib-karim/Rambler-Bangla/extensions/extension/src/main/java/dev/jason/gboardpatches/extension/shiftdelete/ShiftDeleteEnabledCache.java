package dev.jason.gboardpatches.extension.shiftdelete;

import java.util.function.Supplier;

public final class ShiftDeleteEnabledCache {
    static final long RETRY_MS = 1_000L;
    private volatile Boolean value;
    private boolean attempted;
    private long lastAttemptMs;

    public boolean get(long nowMs, Supplier<Boolean> reader) {
        Boolean existing = value; return existing != null ? existing : getSlow(nowMs, reader);
    }

    private synchronized boolean getSlow(long nowMs, Supplier<Boolean> reader) {
        if (value != null) return value;
        if (attempted && nowMs - lastAttemptMs < RETRY_MS) return false;
        attempted = true; lastAttemptMs = nowMs; value = reader.get(); return Boolean.TRUE.equals(value);
    }

    public Boolean cached() { return value; }
}
