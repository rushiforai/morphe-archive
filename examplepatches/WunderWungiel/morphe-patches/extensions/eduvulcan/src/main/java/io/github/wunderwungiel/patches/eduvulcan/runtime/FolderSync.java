package io.github.wunderwungiel.patches.eduvulcan.runtime;

import androidx.annotation.Nullable;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.wunderwungiel.patches.eduvulcan.runtime.SessionException.Reason;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.LongSupplier;

/**
 * Compares a whole web folder with the messages stored in the app and returns only the missing and changed ones. The app
 * keeps everything that an answer does not mention, so a short answer never removes a message. What is left out because
 * the time is over is still missing in the app at the next sync, which then returns it.
 */
public final class FolderSync {
    private static final int PARALLEL = 4;

    public interface Source {
        /** @param cursor the last seen row, which the web repeats, or 0 for the newest rows */
        JsonArray page(long cursor, int size) throws Exception;
        /** Builds the app's message. Called on several threads. */
        JsonObject message(JsonObject row) throws Exception;
    }

    /** What the app currently shows of one message. */
    public static final class Stored {
        final int folder;
        final boolean read;
        final boolean important;
        final boolean withdrawn;
        final int readers;
        final int receivers;
        final boolean senderKnown;

        public Stored(int folder, boolean read, boolean important, boolean withdrawn, int readers, int receivers, boolean senderKnown) {
            this.folder = folder;
            this.read = read;
            this.important = important;
            this.withdrawn = withdrawn;
            this.readers = readers;
            this.receivers = receivers;
            this.senderKnown = senderKnown;
        }

        boolean matches(JsonObject row, int wanted) {
            if (folder != wanted || read != MessageMapper.flag(row, "przeczytana") || important != MessageMapper.flag(row, "wazna") ||
                withdrawn != MessageMapper.flag(row, "wycofana")) return false;
            if (wanted == 1) return withdrawn || senderKnown;
            if (wanted != 2) return true;
            // Unread recipients, then read ones.
            JsonElement counts = row.get("nieprzeczytanePrzeczytanePrzez");
            return counts != null && counts.isJsonPrimitive() && counts.getAsString().equals((receivers - readers) + "/" + readers);
        }
    }

    public static final class Result {
        public final JsonArray messages = new JsonArray();
        /** False when something was left for the next run. */
        public boolean complete = true;
        /** Where the next run should go on, or 0 for a whole new pass. */
        public long resume;

        private void stop(long cursor) {
            resume = cursor;
            complete = false;
        }
    }

    private FolderSync() { }

    /**
     * Answers in time with what is finished. A message that cannot be shown is left out, and a failed request only
     * leaves its message or page for a later run. The run fails if that leaves nothing to return, so that the app soon
     * tries again. A message that fails repeatedly is no reason for that.
     * @param resume where an earlier run ended, or 0. The sync goes on there as soon as a page brings nothing new.
     * @param failing the keys of messages whose requests failed in earlier runs, which this run updates
     */
    public static Result run(Source source, int folder, Map<String, Stored> stored, LongSupplier clock, long deadline, long resume,
        Set<String> failing) throws Exception {
        Result result = new Result();
        ExecutorService pool = Executors.newFixedThreadPool(PARALLEL, task -> {
            Thread thread = new Thread(task, "eduvulcan-sync");
            thread.setDaemon(true);
            return thread;
        });
        AtomicBoolean stopped = new AtomicBoolean();
        Exception failure = null;
        boolean unchanged = false; // a stored message was seen again
        boolean unreadable = false;
        boolean late = false; // a message is missing in the answer because the time was over
        long cursor = 0;
        try {
            while (true) {
                long start = cursor;
                JsonArray page = null;
                try {
                    page = await(pool.submit(() -> source.page(start, WebFolder.PAGE)), clock, deadline);
                } catch (IOException | SessionException ex) {
                    failure = temporary(ex);
                }
                if (page == null) {
                    result.stop(start);
                    break;
                }
                long last = start;
                int before = result.messages.size();
                List<String> keys = new ArrayList<>();
                List<Future<JsonObject>> pending = new ArrayList<>();
                for (JsonElement item : page) {
                    JsonObject row = item.getAsJsonObject();
                    long id = row.get("id").getAsLong();
                    if (id <= 0 || last != 0 && id > last) throw new SessionException(Reason.UNAVAILABLE);
                    if (id == last) continue;
                    last = id;
                    String key = MessageMapper.text(row, "apiGlobalKey");
                    Stored known = stored.get(key);
                    if (known != null && known.matches(row, folder)) {
                        unchanged = true;
                        continue;
                    }
                    keys.add(key);
                    pending.add(pool.submit(() -> !stopped.get() && clock.getAsLong() < deadline ? source.message(row) : null));
                }
                for (int i = 0; i < pending.size(); i++) {
                    try {
                        JsonObject message = await(pending.get(i), clock, deadline);
                        if (message == null) {
                            late = true;
                            continue;
                        }
                        result.messages.add(message);
                        failing.remove(keys.get(i));
                    } catch (IOException | SessionException ex) {
                        // Not a place to go on from: a message that always fails would hold up everything behind it.
                        Exception reason = temporary(ex);
                        if (failing.add(keys.get(i))) failure = reason;
                        result.complete = false;
                    } catch (RuntimeException ex) {
                        unreadable = true;
                    }
                }
                if (late) result.stop(start);
                if (late || page.size() < WebFolder.PAGE) break;
                if (last == start) throw new SessionException(Reason.UNAVAILABLE);
                boolean jump = result.messages.size() == before && resume > 0 && resume < last;
                cursor = jump ? resume : last;
                if (clock.getAsLong() >= deadline) {
                    result.stop(cursor);
                    break;
                }
            }
        } finally {
            // Not shutdownNow: an interrupt could keep a running login from being recorded.
            stopped.set(true);
            pool.shutdown();
        }
        if (result.messages.size() == 0) {
            // Without any progress the app must not believe that it is up to date.
            if (failure != null) throw failure;
            // Getting further through a large folder is progress too, if the caller learns where to go on.
            boolean stuck = late && (result.resume == 0 || result.resume == resume);
            if (stuck || !unchanged && (unreadable || !result.complete)) throw new SessionException(Reason.UNAVAILABLE);
        }
        return result;
    }

    /** Problems with the account end the run at once. */
    private static Exception temporary(Exception ex) throws SessionException {
        if (ex instanceof SessionException && ((SessionException) ex).reason != Reason.UNAVAILABLE) throw (SessionException) ex;
        return ex;
    }

    /** @return the result, or null when the time is over */
    @Nullable
    private static <T> T await(Future<T> future, LongSupplier clock, long deadline) throws Exception {
        try {
            return future.get(Math.max(0, deadline - clock.getAsLong()), TimeUnit.NANOSECONDS);
        } catch (TimeoutException ex) {
            return null;
        } catch (ExecutionException ex) {
            if (ex.getCause() instanceof Exception) throw (Exception) ex.getCause();
            throw ex;
        }
    }
}
