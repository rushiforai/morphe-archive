package me.rukh.ytm.cardj;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Bridge into YouTube Music's MusicPlaybackQueueOperationsManager.
 *
 * Supports:
 *  - Live Now Playing + up to 20 upcoming queue tracks snapshot (lane 0 + lane 1 autoplay)
 *  - FIFO front-of-queue insertion: inserts via PLAY_NEXT (cur + 1), then natively moves the
 *    inserted track to (cur + 1 + insertOffset) so passenger requests always play ahead of
 *    non-requested queue tracks in exact arrival order.
 */
public final class CarDjBridge {

    public static final String TAG = "RukhCarDJ";
    private static final int MAX_UP_NEXT = 20;

    /** Implemented directly by YouTube Music's MusicPlaybackQueueOperationsManager via bytecode patch. */
    public interface QueueAccess {
        void patch_carDjEnqueue(byte[] commandBytes);
        Executor patch_carDjExecutor();
        Object[] patch_carDjLaneItems(int lane);
        int patch_carDjCurrentIndex();
        String patch_carDjVideoId(Object item);
        String patch_carDjTitle(Object item);
        String patch_carDjArtist(Object item);
        String patch_carDjThumbnailUrl(Object item);
        void patch_carDjMoveLane(int lane, int from, int to);
        void patch_carDjNotifyMove(Object item, Object predecessor);
        void patch_carDjRemoveItem(Object item);
    }

    /** Implemented by YouTube Music's Dagger SingletonComponent for headless Android Auto queue resolution. */
    public interface QueueResolver {
        Object patch_carDjResolveQueue();
    }

    private static volatile QueueAccess queueRef = null;
    private static volatile QueueResolver resolverRef = null;
    private static volatile boolean lastHasActiveQueue = false;

    private CarDjBridge() {}

    /** Injection point called at the end of MusicPlaybackQueueOperationsManager.<init>. */
    public static void capture(QueueAccess access) {
        if (access == null) return;
        queueRef = access;
        Log.i(TAG, "Captured MusicPlaybackQueueOperationsManager (" + access.getClass().getName() + ")");
    }

    /** Injection point called at the end of SingletonComponent.<init> for headless AA startup. */
    public static void captureResolver(QueueResolver resolver) {
        if (resolver == null) return;
        resolverRef = resolver;
        Log.i(TAG, "Captured YTM SingletonComponent queue resolver (" + resolver.getClass().getName() + ")");
    }

    private static QueueAccess ensureQueueAccess() {
        QueueAccess existing = queueRef;
        if (existing != null) return existing;
        QueueResolver resolver = resolverRef;
        if (resolver == null) return null;
        try {
            Object resolved;
            if (Looper.myLooper() == Looper.getMainLooper()) {
                resolved = resolver.patch_carDjResolveQueue();
            } else {
                FutureTask<Object> task = new FutureTask<>(new ResolveQueueTask(resolver));
                new Handler(Looper.getMainLooper()).post(task);
                resolved = task.get(5, TimeUnit.SECONDS);
            }
            if (resolved instanceof QueueAccess) {
                QueueAccess qa = (QueueAccess) resolved;
                queueRef = qa;
                Log.i(TAG, "Lazily resolved MusicPlaybackQueueOperationsManager headlessly (" + qa.getClass().getName() + ")");
                return qa;
            }
        } catch (Throwable t) {
            Log.w(TAG, "Headless QueueAccess resolution failed: " + t.getMessage(), t);
        }
        return queueRef;
    }

    private static final class ResolveQueueTask implements Callable<Object> {
        private final QueueResolver resolver;

        ResolveQueueTask(QueueResolver resolver) {
            this.resolver = resolver;
        }

        @Override
        public Object call() {
            return resolver.patch_carDjResolveQueue();
        }
    }

    public static boolean isReady() {
        return queueRef != null && lastHasActiveQueue;
    }

    /**
     * Captures the live Now Playing track and next up to 20 tracks from YouTube Music's active queue
     * (primary queue lane 0, topped up from autoplay lane 1 if fewer than 20 remain).
     */
    public static JSONObject snapshot() {
        QueueAccess access = ensureQueueAccess();
        if (access == null) {
            lastHasActiveQueue = false;
            return null;
        }
        JSONObject snap = runOnExecutor(access, () -> buildSnapshotLocked(access), 4);
        if (snap != null) {
            int primaryCount = snap.optInt("primaryCount", 0);
            JSONArray upNext = snap.optJSONArray("upNext");
            boolean hasNowPlaying = snap.optJSONObject("nowPlaying") != null;
            lastHasActiveQueue = hasNowPlaying || primaryCount > 0 || (upNext != null && upNext.length() > 0);
        } else {
            lastHasActiveQueue = false;
        }
        return snap;
    }

    private static JSONObject buildSnapshotLocked(QueueAccess access) throws Exception {
        int currentIdx = access.patch_carDjCurrentIndex();
        Object[] primary = access.patch_carDjLaneItems(0);
        Object[] autoplay = access.patch_carDjLaneItems(1);

        JSONObject result = new JSONObject();
        result.put("currentIndex", currentIdx);
        result.put("primaryCount", primary != null ? primary.length : 0);

        if (primary != null && currentIdx >= 0 && currentIdx < primary.length) {
            JSONObject np = serializeItem(access, primary[currentIdx], "current");
            if (np != null) {
                result.put("nowPlaying", np);
            }
        }

        JSONArray upNext = new JSONArray();
        List<Object> upcoming = new ArrayList<>(MAX_UP_NEXT);
        if (primary != null) {
            int start = currentIdx >= 0 ? currentIdx + 1 : 0;
            for (int i = start; i < primary.length && upcoming.size() < MAX_UP_NEXT; i++) {
                if (primary[i] != null) upcoming.add(primary[i]);
            }
        }
        int primaryUpcomingCount = upcoming.size();
        if (autoplay != null && upcoming.size() < MAX_UP_NEXT) {
            for (int i = 0; i < autoplay.length && upcoming.size() < MAX_UP_NEXT; i++) {
                if (autoplay[i] != null) upcoming.add(autoplay[i]);
            }
        }

        for (int i = 0; i < upcoming.size(); i++) {
            String source = i < primaryUpcomingCount ? "queue" : "autoplay";
            JSONObject row = serializeItem(access, upcoming.get(i), source);
            if (row != null) upNext.put(row);
        }
        result.put("upNext", upNext);
        return result;
    }

    private static JSONObject serializeItem(QueueAccess access, Object item, String source) {
        if (item == null) return null;
        try {
            String videoId = safe(access.patch_carDjVideoId(item));
            String title = safe(access.patch_carDjTitle(item));
            String artist = safe(access.patch_carDjArtist(item));
            String thumb = safe(access.patch_carDjThumbnailUrl(item));
            if (thumb.isEmpty() && CarDjProto.isValidVideoId(videoId)) {
                thumb = "https://i.ytimg.com/vi/" + videoId + "/hqdefault.jpg";
            }
            if (videoId.isEmpty() && title.isEmpty()) return null;

            JSONObject obj = new JSONObject();
            obj.put("videoId", videoId);
            obj.put("title", title.isEmpty() ? "Unknown Track" : title);
            obj.put("artist", artist);
            obj.put("thumbnail", thumb);
            obj.put("source", source);
            return obj;
        } catch (Throwable t) {
            Log.w(TAG, "serializeItem failed: " + t.getMessage());
            return null;
        }
    }

    private static String safe(String s) {
        return s != null ? s.trim() : "";
    }

    /**
     * Enqueues [videoId] into YouTube Music's live playback queue.
     *
     * When [insertOffset] >= 0:
     *   1. Inserts at the front via PLAY_NEXT (currentIndex + 1).
     *   2. Waits up to 4.5s for YouTube Music's async queue callback to materialize the item.
     *   3. If [insertOffset] > 0, moves the newly inserted item from (cur + 1) to
     *      (cur + 1 + insertOffset) so passenger requests play in exact FIFO order ahead of
     *      all non-requested tracks.
     *
     * @return null on success, or an error string on failure.
     */
    public static String enqueue(String videoId, boolean playNext, int insertOffset) {
        if (!CarDjProto.isValidVideoId(videoId)) {
            return "Invalid video_id (must be 11-character YouTube ID)";
        }

        QueueAccess access = ensureQueueAccess();
        if (access == null) {
            return "YouTube Music queue not ready yet";
        }

        final boolean usePlayNext = playNext || insertOffset >= 0;
        final byte[] commandBytes;
        try {
            commandBytes = CarDjProto.encodeQueueAdd(videoId, usePlayNext);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to encode QueueAddEndpoint for " + videoId, t);
            return "Encode error: " + t.getMessage();
        }

        // Record pre-insert count of matching videoId right after currentIndex so duplicate tracks still detect cleanly
        Integer beforeMatches = runOnExecutor(access, () -> countAfterCurrent(access, videoId), 4);
        int preCount = beforeMatches != null ? beforeMatches : 0;

        try {
            runOnExecutorThrowing(access, () -> {
                access.patch_carDjEnqueue(commandBytes);
                return null;
            }, 6);
        } catch (TimeoutException e) {
            Log.e(TAG, "Timed out enqueuing " + videoId, e);
            return "Timed out waiting for YouTube Music queue";
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            Log.e(TAG, "Native enqueue threw for " + videoId, cause);
            return "Native enqueue failed: " + cause.getClass().getSimpleName() + ": " + cause.getMessage();
        } catch (Throwable t) {
            Log.e(TAG, "Unexpected enqueue error for " + videoId, t);
            return "Unexpected error: " + t.getMessage();
        }

        // Wait briefly for the async MusicQueueCallback to insert the item, then move if insertOffset > 0
        if (insertOffset >= 0) {
            long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(4500);
            boolean landed = false;
            while (System.nanoTime() < deadline) {
                try {
                    Thread.sleep(130);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
                Boolean positioned = runOnExecutor(access, () -> {
                    int cur = access.patch_carDjCurrentIndex();
                    Object[] primary = access.patch_carDjLaneItems(0);
                    if (primary == null || primary.length == 0) return false;
                    int afterCur = cur >= 0 ? cur + 1 : 0;
                    if (afterCur >= primary.length) return false;

                    int nowCount = countAfterCurrent(access, videoId);
                    String atFront = safe(access.patch_carDjVideoId(primary[afterCur]));
                    if (!videoId.equals(atFront) && nowCount <= preCount) {
                        return false;
                    }

                    // Locate the inserted track at or right after currentIndex
                    int fromIdx = videoId.equals(atFront) ? afterCur : findIndexAfterCurrent(access, primary, afterCur, videoId);
                    if (fromIdx < 0) return false;

                    if (insertOffset > 0) {
                        int desiredIdx = Math.min(afterCur + insertOffset, primary.length - 1);
                        if (desiredIdx != fromIdx) {
                            access.patch_carDjMoveLane(0, fromIdx, desiredIdx);
                            Object[] reordered = access.patch_carDjLaneItems(0);
                            if (reordered != null && desiredIdx < reordered.length) {
                                Object movedItem = reordered[desiredIdx];
                                Object predecessor = desiredIdx == 0 ? null : reordered[desiredIdx - 1];
                                access.patch_carDjNotifyMove(movedItem, predecessor);
                            }
                            Log.i(TAG, "Positioned " + videoId + " from=" + fromIdx + " to=" + desiredIdx + " (offset=" + insertOffset + ")");
                        }
                    }
                    return true;
                }, 4);

                if (Boolean.TRUE.equals(positioned)) {
                    landed = true;
                    break;
                }
            }
            Log.i(TAG, "FIFO enqueue videoId=" + videoId + " offset=" + insertOffset + " landed=" + landed);
        } else {
            Log.i(TAG, "Enqueued videoId=" + videoId + " playNext=" + usePlayNext);
        }
        return null;
    }

    /**
     * Removes the first upcoming occurrence of [videoId] after the currently playing track
     * in YouTube Music's primary queue (lane 0).
     *
     * @return null on success, or an error string if not found / queue unavailable.
     */
    public static String removeFromQueue(String videoId) {
        if (!CarDjProto.isValidVideoId(videoId)) {
            return "Invalid video_id";
        }
        QueueAccess access = ensureQueueAccess();
        if (access == null) {
            return "YouTube Music queue not ready";
        }
        try {
            String err = runOnExecutorThrowing(access, () -> {
                int cur = access.patch_carDjCurrentIndex();
                Object[] primary = access.patch_carDjLaneItems(0);
                if (primary == null || primary.length == 0) {
                    return "Queue is empty";
                }
                int start = cur >= 0 ? cur + 1 : 0;
                for (int i = start; i < primary.length; i++) {
                    Object item = primary[i];
                    if (item != null && videoId.equals(safe(access.patch_carDjVideoId(item)))) {
                        access.patch_carDjRemoveItem(item);
                        Log.i(TAG, "Removed videoId=" + videoId + " at primary index=" + i);
                        return null;
                    }
                }
                return "Track no longer in upcoming queue";
            }, 5);
            return err;
        } catch (Throwable t) {
            Log.e(TAG, "Failed removing videoId=" + videoId, t);
            return "Remove failed: " + t.getMessage();
        }
    }

    private static int countAfterCurrent(QueueAccess access, String videoId) {
        int cur = access.patch_carDjCurrentIndex();
        Object[] primary = access.patch_carDjLaneItems(0);
        if (primary == null) return 0;
        int start = cur >= 0 ? cur + 1 : 0;
        int count = 0;
        for (int i = start; i < primary.length; i++) {
            if (primary[i] != null && videoId.equals(safe(access.patch_carDjVideoId(primary[i])))) {
                count++;
            }
        }
        return count;
    }

    private static int findIndexAfterCurrent(QueueAccess access, Object[] primary, int start, String videoId) {
        for (int i = start; i < primary.length; i++) {
            if (primary[i] != null && videoId.equals(safe(access.patch_carDjVideoId(primary[i])))) {
                return i;
            }
        }
        return -1;
    }

    private static <T> T runOnExecutor(QueueAccess access, Callable<T> fn, int timeoutSeconds) {
        try {
            return runOnExecutorThrowing(access, fn, timeoutSeconds);
        } catch (Throwable t) {
            Log.w(TAG, "Executor op failed: " + t.getMessage());
            return null;
        }
    }

    private static <T> T runOnExecutorThrowing(QueueAccess access, Callable<T> fn, int timeoutSeconds)
            throws Exception {
        Executor executor = access.patch_carDjExecutor();
        if (executor == null) {
            throw new IllegalStateException("YouTube Music queue executor is null");
        }
        FutureTask<T> task = new FutureTask<>(fn);
        executor.execute(task);
        try {
            return task.get(timeoutSeconds, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            task.cancel(false);
            throw e;
        }
    }
}
