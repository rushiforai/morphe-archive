package dev.jason.gboardpatches.extension.webclipboard;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

final class WebClipboardEchoSuppressor {
    private static final int DEFAULT_MAX_PENDING_ECHOES = 32;
    private final long suppressionWindowMs;
    private final int maxPendingEchoes;
    private final List<PendingEcho> pendingEchoes = new ArrayList<>();

    WebClipboardEchoSuppressor(long suppressionWindowMs) {
        this(suppressionWindowMs, DEFAULT_MAX_PENDING_ECHOES);
    }

    WebClipboardEchoSuppressor(long suppressionWindowMs, int maxPendingEchoes) {
        this.suppressionWindowMs = Math.max(0L, suppressionWindowMs);
        this.maxPendingEchoes = Math.max(1, maxPendingEchoes);
    }

    synchronized void markWebApplied(String text, long nowMs) {
        if (text == null || text.isEmpty()) return;
        long ts = Math.max(0L, nowMs);
        pruneExpired(ts);
        for (Iterator<PendingEcho> it = pendingEchoes.iterator(); it.hasNext(); ) {
            if (it.next().text.equals(text)) it.remove();
        }
        pendingEchoes.add(new PendingEcho(text, ts));
        while (pendingEchoes.size() > maxPendingEchoes) pendingEchoes.remove(0);
    }

    synchronized void clearWebApplied() { pendingEchoes.clear(); }

    synchronized boolean shouldSuppressClipboardEvent(String text, long nowMs) {
        if (text == null || text.isEmpty()) return false;
        pruneExpired(Math.max(0L, nowMs));
        for (Iterator<PendingEcho> it = pendingEchoes.iterator(); it.hasNext(); ) {
            if (it.next().text.equals(text)) { it.remove(); return true; }
        }
        return false;
    }

    private void pruneExpired(long nowMs) {
        for (Iterator<PendingEcho> it = pendingEchoes.iterator(); it.hasNext(); ) {
            if (nowMs - it.next().appliedAtMs > suppressionWindowMs) it.remove();
        }
    }

    private static final class PendingEcho {
        final String text;
        final long appliedAtMs;
        PendingEcho(String text, long appliedAtMs) { this.text = text; this.appliedAtMs = appliedAtMs; }
    }
}
