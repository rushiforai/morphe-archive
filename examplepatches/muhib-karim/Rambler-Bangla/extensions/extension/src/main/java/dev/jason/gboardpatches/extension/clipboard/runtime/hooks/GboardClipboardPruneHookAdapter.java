package dev.jason.gboardpatches.extension.clipboard;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

final class GboardClipboardPruneHookAdapter {
    private final GboardClipboardRuntimeSupport support;
    private final GboardClipboardRetentionFeature retentionFeature;
    private final GboardClipboardMaxCountFeature maxCountFeature;

    GboardClipboardPruneHookAdapter(GboardClipboardRuntimeSupport support,
            GboardClipboardRetentionFeature retentionFeature, GboardClipboardMaxCountFeature maxCountFeature) {
        this.support = support; this.retentionFeature = retentionFeature; this.maxCountFeature = maxCountFeature;
    }

    boolean handleCustomPrune(Object receiver) {
        return support.runSafely("run custom clipboard prune", () -> {
            if (receiver == null) return Boolean.FALSE;
            support.registerContextFromReceiver(receiver);
            if (!support.isClipboardEnabled()) return Boolean.FALSE;
            runCustomPrune(receiver);
            return Boolean.TRUE;
        }, Boolean.FALSE);
    }

    private void runCustomPrune(Object receiver) throws Throwable {
        GboardClipboardRuntimeSupport.ReflectionHandles handles = support.reflectionHandles(receiver.getClass().getClassLoader());
        Object dataHandler = receiver;
        Context context = support.pruneContext(handles, receiver);
        if (context == null || dataHandler == null) throw new IllegalStateException("Clipboard prune context is unavailable");
        if (handles.dataHandlerDisabledField.getBoolean(dataHandler)) return;
        GboardClipboardRuntimeSupport.RuntimeSettings settings = support.runtimeSettings();
        Uri clipboardUri = support.createClipboardUri(handles, context);
        if (clipboardUri == null) return;

        boolean debug = Log.isLoggable(GboardClipboardRuntimeSupport.TAG, Log.DEBUG);
        int pinnedCount = support.queryItemTypeCount(handles, dataHandler, clipboardUri, 1);
        long primaryTimestamp = support.readPrimaryTimestamp(handles, context), now = System.currentTimeMillis();
        long overrideCutoff = settings.clipboardTtlMs < 0L ? -1L : now - settings.clipboardTtlMs;

        int totalBefore = 0, unpinnedBefore = 0, specialBefore = 0; long stockCutoff = 0L; String preview = null;
        if (debug) {
            totalBefore = support.queryCursorCount(context, clipboardUri, null, null);
            unpinnedBefore = support.queryItemTypeCount(handles, dataHandler, clipboardUri, 0);
            specialBefore = Math.max(0, totalBefore - pinnedCount - unpinnedBefore);
            stockCutoff = now - GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_TTL_MS;
            preview = describeCursorRows(support.queryCursor(context, clipboardUri, GboardClipboardRuntimeSupport.CURSOR_COUNT_PROJECTION,
                    "item_type = ?", new String[] { "0" }, GboardClipboardRuntimeSupport.SORT_TIMESTAMP_DESC), 3);
        }

        List<Long> expiredIds = new ArrayList<>(), overflowIds = new ArrayList<>();
        Cursor cursor = null;
        try {
            cursor = support.queryItemTypeCursor(handles, dataHandler, clipboardUri, 0);
            if (settings.clipboardTtlMs >= 0L) retentionFeature.collectExpiredUnpinnedIds(handles, dataHandler, cursor, overrideCutoff, primaryTimestamp, expiredIds);
            if (!expiredIds.isEmpty()) handles.deleteClipsMethod.invoke(null, context, expiredIds);
        } finally { support.closeQuietly(cursor); }

        cursor = null;
        try {
            cursor = support.queryItemTypeCursor(handles, dataHandler, clipboardUri, 0);
            int retainCount = maxCountFeature.computeRetainedUnpinnedCount(settings.clipboardMaxCount, pinnedCount, support.safeCursorCount(cursor));
            collectOverflowUnpinnedIds(handles, dataHandler, cursor, retainCount, primaryTimestamp, overflowIds);
            if (!overflowIds.isEmpty()) handles.deleteClipsMethod.invoke(null, context, overflowIds);
        } finally { support.closeQuietly(cursor); }

        int totalAfter = support.queryCursorCount(context, clipboardUri, null, null);
        Object countField = handles.dataHandlerCountField.get(dataHandler);
        if (countField instanceof AtomicInteger atomic) atomic.set(totalAfter);

        int invocation = support.pruneInvocationCount.incrementAndGet();
        if (debug) {
            int unpinnedAfter = support.queryItemTypeCount(handles, dataHandler, clipboardUri, 0);
            support.logInfo(GboardClipboardRuntimeSupport.LOG_PREFIX + " prune#" + invocation
                    + " stockTrigger=" + GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_PRUNE_TRIGGER
                    + ", stockRetainMax=" + GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_MAX_COUNT
                    + ", stockTtlMs=" + GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_TTL_MS
                    + ", stockCutoff=" + stockCutoff + ", overrideTtlMs=" + settings.clipboardTtlMs
                    + ", overrideCutoff=" + overrideCutoff + ", overrideRetainMax=" + settings.clipboardMaxCount
                    + ", dbTotalBefore=" + totalBefore + ", dbPinnedBefore=" + pinnedCount
                    + ", dbUnpinnedBefore=" + unpinnedBefore + ", dbSpecialBefore=" + specialBefore
                    + ", primaryTimestamp=" + primaryTimestamp + ", expiredCandidateCount=" + expiredIds.size()
                    + ", overflowCandidateCount=" + overflowIds.size() + ", dbTotalAfter=" + totalAfter
                    + ", dbUnpinnedAfter=" + unpinnedAfter);
            support.logInfo(GboardClipboardRuntimeSupport.LOG_PREFIX + " prune#" + invocation
                    + " unpinnedBeforeSample=" + preview
                    + ", expiredIds=" + (expiredIds.size() > 5 ? expiredIds.subList(0, 5) : expiredIds)
                    + ", overflowIds=" + (overflowIds.size() > 5 ? overflowIds.subList(0, 5) : overflowIds));
        }
    }

    private void collectOverflowUnpinnedIds(GboardClipboardRuntimeSupport.ReflectionHandles handles, Object dataHandler,
            Cursor cursor, int retainCount, long primaryTimestamp, List<Long> out) throws Throwable {
        if (cursor == null || cursor.isClosed() || cursor.getCount() == 0) return;
        int idCol = cursor.getColumnIndexOrThrow("_id"), tsCol = cursor.getColumnIndexOrThrow("timestamp"), kept = 0;
        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()) {
            if (kept < retainCount || cursor.getLong(tsCol) == primaryTimestamp) kept++;
            else { handles.dataHandlerCleanupCursorMethod.invoke(dataHandler, cursor); out.add(cursor.getLong(idCol)); }
        }
    }

    private String describeCursorRows(Cursor cursor, int limit) {
        if (cursor == null) return "[]";
        try {
            if (cursor.isClosed() || cursor.getCount() == 0) return "[]";
            int idCol = cursor.getColumnIndexOrThrow("_id"), tsCol = cursor.getColumnIndexOrThrow("timestamp"), typeCol = cursor.getColumnIndexOrThrow("item_type");
            List<String> rows = new ArrayList<>();
            for (cursor.moveToFirst(); !cursor.isAfterLast() && rows.size() < limit; cursor.moveToNext()) {
                rows.add("{id=" + cursor.getLong(idCol) + ", ts=" + cursor.getLong(tsCol) + ", itemType=" + cursor.getInt(typeCol) + "}");
            }
            return rows.toString();
        } catch (Throwable throwable) { return "[<error:" + throwable.getClass().getSimpleName() + ">]"; }
        finally { support.closeQuietly(cursor); }
    }
}
