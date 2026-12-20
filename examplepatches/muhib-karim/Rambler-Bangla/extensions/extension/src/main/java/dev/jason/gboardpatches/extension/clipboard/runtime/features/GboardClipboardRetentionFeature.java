package dev.jason.gboardpatches.extension.clipboard;

import android.database.Cursor;
import java.util.List;

final class GboardClipboardRetentionFeature {
    private final GboardClipboardRuntimeSupport support;
    GboardClipboardRetentionFeature(GboardClipboardRuntimeSupport support) { this.support = support; }

    long effectiveVisibleCutoff(long now, long ttlMs, long lastVisibleTimestamp) {
        long fallbackBase = ttlMs < 0L ? 0L : now - GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_TTL_MS;
        return support.runSafely("compute clipboard retention cutoff", () ->
                Math.max(ttlMs < 0L ? 0L : now - ttlMs, lastVisibleTimestamp), Math.max(fallbackBase, lastVisibleTimestamp));
    }

    long remainingMs(long clipTimestamp, long ttlMs) {
        return support.runSafely("compute clipboard remaining time", () ->
                ttlMs < 0L ? Long.MAX_VALUE : (clipTimestamp + ttlMs) - System.currentTimeMillis(), Long.MAX_VALUE);
    }

    void collectExpiredUnpinnedIds(GboardClipboardRuntimeSupport.ReflectionHandles handles, Object dataHandler,
            Cursor cursor, long overrideCutoff, long primaryTimestamp, List<Long> out) {
        support.runSafely("collect expired clipboard ids", () -> {
            if (cursor == null || cursor.isClosed() || cursor.getCount() == 0) return;
            int idCol = cursor.getColumnIndexOrThrow("_id"), tsCol = cursor.getColumnIndexOrThrow("timestamp");
            for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()) {
                long ts = cursor.getLong(tsCol);
                if (ts < overrideCutoff && ts != primaryTimestamp) {
                    handles.dataHandlerCleanupCursorMethod.invoke(dataHandler, cursor);
                    out.add(cursor.getLong(idCol));
                }
            }
        });
    }
}
