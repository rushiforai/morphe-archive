/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.camera;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

/**
 * Follows Locket's own upload queue. Every stage change builds a new queued upload ({@code Ly3e;}),
 * so its constructor tells the current stage of an upload and when a Locket has really been
 * published or has failed.
 */
public final class LocketUploadStage {

    /** Told once, off the main thread, how the upload ended. */
    public interface Listener {
        void onFinished(boolean published);
    }

    private static final String TAG = "LocketUploadStage";
    /**
     * Automatic attempt budget of one Locket upload. WorkManager runs the send worker up to six
     * times (attempt 0..5); after that the row stays RETRY_WAIT in the outbox, and Locket's
     * startup recovery resumes it on every app launch, producing one upload attempt per launch
     * forever. Past this budget the upload is paused for a manual Retry instead.
     */
    static final int MAX_AUTO_ATTEMPTS = 6;

    private static final Map<String, Listener> WAITING = new ConcurrentHashMap<>();
    private static final Map<String, StageTrace> STAGES = new ConcurrentHashMap<>();
    private static final long STAGE_TRACE_LIMIT = 200L;

    private static final class StageTrace {
        final String stage;
        final long startedAtMs;
        long changedAtMs;

        StageTrace(String stage, long nowMs) {
            this.stage = stage;
            this.startedAtMs = nowMs;
            this.changedAtMs = nowMs;
        }
    }

    private LocketUploadStage() {}

    public static void watch(UUID draftId, Listener listener) {
        WAITING.put(draftId.toString(), listener);
    }

    public static void forget(UUID draftId) {
        if (draftId != null) {
            WAITING.remove(draftId.toString());
        }
    }

    /**
     * Hook at the start of Locket's queued upload constructor. The arguments after the stage are
     * the constructor parameters p15..p19 (resume stage, object path, uploaded URL, failure and
     * attempts), passed only because the smali range invoke cannot skip them.
     */
    public static Object limitRetriesFromConstructor(Object stage, Object resumeStage, String objectPath,
            String uploadedUrl, Object failure, int attempts) {
        try {
            return limitRetries(stage, attempts);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Upload retry limit unavailable", error);
            return stage;
        }
    }

    /**
     * Ends the automatic retry chain once its budget is spent: RETRY_WAIT is resumed by Locket on
     * every app start, so a permanently failing upload would otherwise repeat once per launch
     * forever. PAUSED_AUTH is a terminal stage with the normal failure notification and Retry
     * button; tapping Retry still sends the upload again.
     */
    static Object limitRetries(Object stage, int attempts) {
        if (!(stage instanceof Enum)) {
            return stage;
        }
        String name = ((Enum<?>) stage).name();
        if ("OUTCOME_UNKNOWN".equals(name)) {
            // The publish outcome is unknown, not failed: retry (the server deduplicates the
            // same queued upload) until the automatic budget is spent, then leave a Retry button.
            return replaceStage(stage, attempts >= MAX_AUTO_ATTEMPTS ? "PAUSED_AUTH" : "RETRY_WAIT");
        }
        if (attempts < MAX_AUTO_ATTEMPTS || !"RETRY_WAIT".equals(name)) {
            return stage;
        }
        return replaceStage(stage, "PAUSED_AUTH");
    }

    private static Object replaceStage(Object stage, String name) {
        Object replacement = Reflect.enumConstantByName(stage.getClass(), name);
        return replacement != null ? replacement : stage;
    }

    /**
     * Hook right after Locket reads a queued upload from the outbox on launch. Rows saved by an
     * older build can still hold OUTCOME_UNKNOWN (shown as a never-ending "Uploading..." row) or
     * an exhausted RETRY_WAIT; normalize them so they retry or offer Retry.
     */
    public static Object normalizeRecoveredUpload(Object upload) {
        try {
            if (upload == null) {
                return null;
            }
            Object stage = read(upload, "m");
            Object attempts = read(upload, "r");
            int count = attempts instanceof Integer ? (Integer) attempts : 0;
            Object next = limitRetries(stage, count);
            if (next != stage) {
                Reflect.declaredField(upload.getClass(), "m").set(upload, next);
                String id = shortDraftId(String.valueOf(read(upload, "a")));
                LocketLogger.i(TAG, "Upload " + id + " recovered " + nameOf(stage)
                        + " -> " + nameOf(next));
            }
            return upload;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Upload recovery normalization unavailable", error);
            return upload;
        }
    }

    private static String nameOf(Object stage) {
        return stage instanceof Enum ? ((Enum<?>) stage).name() : String.valueOf(stage);
    }

    /**
     * Replacement for the {@code maybePublished} check in Locket's startup outbox recovery. Rows
     * left in UPLOADING or another auto-resumed stage by a killed worker would otherwise be
     * resumed on every launch forever; once the attempt budget is spent they pause like a
     * maybe-published upload instead.
     */
    public static boolean shouldPauseRecovery(Object upload) {
        try {
            if (Boolean.TRUE.equals(read(upload, "H"))) {
                return true;
            }
            Object attempts = read(upload, "r");
            return attempts instanceof Integer && ((Integer) attempts) >= MAX_AUTO_ATTEMPTS;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Upload recovery check unavailable", error);
            return false;
        }
    }

    /** Hook at the end of the queued upload constructor: a = draft id, m = stage. */
    public static void onUpload(Object upload) {
        if (upload == null) {
            return;
        }
        try {
            Object id = read(upload, "a");
            Object stage = read(upload, "m");
            if (!(stage instanceof Enum) || id == null) {
                return;
            }
            String draftId = id.toString();
            String name = ((Enum<?>) stage).name();
            logStage(draftId, name);
            Listener listener = WAITING.get(draftId);
            if (listener == null) {
                return;
            }
            Boolean published = outcome(name);
            if (published != null && WAITING.remove(draftId, listener)) {
                listener.onFinished(published);
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Upload stage unavailable", error);
        }
    }

    /**
     * Logs every stage transition of an upload (uploading -> media uploaded -> publishing ->
     * published/failed) with the waiting time in the previous stage. Locket's own "Uploading..."
     * row has no timeout of its own: when the publish call is blocked (offline, server, App Check)
     * the stage stays PUBLISHING until the outbox lease expires. This trace is what makes that
     * stopping point visible in locket-extra.log.
     */
    private static void logStage(String draftId, String stage) {
        long nowMs = System.currentTimeMillis();
        String shortId = shortDraftId(draftId);
        StageTrace trace = STAGES.get(draftId);
        if (trace == null) {
            if (STAGES.size() >= STAGE_TRACE_LIMIT) {
                STAGES.clear();
            }
            trace = new StageTrace(stage, nowMs);
            STAGES.put(draftId, trace);
            LocketLogger.i(TAG, "Upload " + shortId + " -> " + stage);
        } else if (!trace.stage.equals(stage)) {
            long totalMs = Math.max(0L, nowMs - trace.startedAtMs);
            long spentMs = Math.max(0L, nowMs - trace.changedAtMs);
            LocketLogger.i(TAG, "Upload " + shortId + " " + trace.stage + " -> " + stage
                    + " after " + formatSeconds(spentMs) + "s (total " + totalMs + " ms)");
            StageTrace next = new StageTrace(stage, trace.startedAtMs);
            next.changedAtMs = nowMs;
            trace = next;
            STAGES.put(draftId, trace);
        } else {
            return;
        }
        Boolean published = outcome(stage);
        if (published == null) {
            return;
        }
        STAGES.remove(draftId);
        if (!published) {
            long elapsedMs = Math.max(0L, nowMs - trace.startedAtMs);
            LocketLogger.w(TAG, "Upload " + shortId + " failed at " + stage
                    + " after " + formatSeconds(elapsedMs) + "s");
        }
    }

    static String shortDraftId(String draftId) {
        if (draftId == null) {
            return "?";
        }
        return draftId.length() > 8 ? draftId.substring(0, 8) : draftId;
    }

    private static long formatSeconds(long elapsedMs) {
        return Math.max(0L, elapsedMs) / 1000L;
    }

    /** Null while Locket is still working on it, including its own retries. */
    static Boolean outcome(String stage) {
        switch (stage) {
            case "PUBLISHED":
                return Boolean.TRUE;
            case "REJECTED":
            case "FAILED":
            case "CANCELLED":
            case "PAUSED_AUTH":
            case "OUTCOME_UNKNOWN":
                return Boolean.FALSE;
            default:
                return null;
        }
    }

    private static Object read(Object target, String name) throws ReflectiveOperationException {
        ReflectField field = Reflect.declaredField(target.getClass(), name);
        return field.get(target);
    }

    static void resetForTest() {
        WAITING.clear();
        STAGES.clear();
    }
}
