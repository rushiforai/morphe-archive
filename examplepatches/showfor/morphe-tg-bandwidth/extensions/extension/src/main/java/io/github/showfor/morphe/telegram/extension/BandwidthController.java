package io.github.showfor.morphe.telegram.extension;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public final class BandwidthController {
    public static final String TAG = "MorpheTG-BW";
    private static final int FILE_TYPE_PHOTO = 16777216; // ConnectionsManager.FileTypePhoto (ALWAYS exempt!)
    private static final int FILE_TYPE_VIDEO = 33554432; // ConnectionsManager.FileTypeVideo

    private static volatile boolean initialized = false;
    private static volatile boolean playbackPlaying = true;
    private static volatile boolean bufferGateClosed = false;
    private static volatile long nextTokenAvailableMs = 0L;
    private static volatile long lastLogMs = 0L;
    private static volatile boolean currentlyDeferring = false;
    private static volatile String lastDeferReason = null;

    // Cached Method handle for FileLoadOperation.startDownloadRequest(int)
    private static volatile Method cachedStartMethod = null;
    private static volatile String cachedStartMethodName = null;

    private static final Map<Object, StreamState> streamStates =
            Collections.synchronizedMap(new WeakHashMap<Object, StreamState>());

    private static final Map<Object, PendingRetry> pendingRetries =
            Collections.synchronizedMap(new WeakHashMap<Object, PendingRetry>());

    // Tracks video operations whose viewer was closed so Telegram stops background-downloading them!
    private static final Map<Object, Boolean> exitedVideoOps =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());

    private static final class StreamState {
        volatile long totalSize;
        volatile long readOffset;
        volatile long downloadedSinceOpen;
        volatile long openTimeMs;
        volatile boolean isVideo;
    }

    private static final class PendingRetry {
        final Handler handler;
        final Runnable runnable;

        PendingRetry(Handler h, Runnable r) {
            this.handler = h;
            this.runnable = r;
        }
    }

    private BandwidthController() {}

    public static void init(Context context) {
        if (context == null) return;
        try {
            if (android.os.Process.isIsolated()) return;
        } catch (Throwable ignored) {}
        BandwidthPrefs.init(context);
        NetworkWatcher.init(context);
        TrafficMeter.sampleKernelStats();
        if (!initialized) {
            initialized = true;
            Log.i(TAG, "BandwidthController initialized. net=" + NetworkWatcher.networkLabel()
                    + " mode=" + BandwidthPrefs.modeLabel(getEffectiveMode()));
        }
    }

    public static int getEffectiveMode() {
        if (!BandwidthPrefs.isMasterEnabled()) {
            return BandwidthPrefs.MODE_DEFAULT;
        }
        int override = BandwidthPrefs.getSessionOverrideMode();
        if (override >= BandwidthPrefs.MODE_SAVER && override <= BandwidthPrefs.MODE_BOOST) {
            return override;
        }
        return NetworkWatcher.isWifi() ? BandwidthPrefs.getWifiMode() : BandwidthPrefs.getCellMode();
    }

    public static int getActiveSpeedLimitKbps() {
        return NetworkWatcher.isWifi() ? BandwidthPrefs.getWifiSpeedKbps() : BandwidthPrefs.getCellSpeedKbps();
    }

    public static int getActiveMaxBufferSec() {
        return NetworkWatcher.isWifi() ? BandwidthPrefs.getWifiBufferSec() : BandwidthPrefs.getCellBufferSec();
    }

    public static boolean isOperationControlled(Object op, int currentType, boolean hasStream) {
        if (!BandwidthPrefs.isMasterEnabled()) return false;
        // Always exempt photos, avatars, thumbnails, stickers so images auto-load at full speed!
        if (!hasStream && currentType == FILE_TYPE_PHOTO) return false;
        if (BandwidthPrefs.isApplyToAllFiles()) return true;
        if (hasStream || currentType == FILE_TYPE_VIDEO) return true;
        return op != null && streamStates.containsKey(op);
    }

    /**
     * Pure time-based full-speed startup window (NO MB cap!).
     * For the first N seconds (default 10s, user-configurable), video loads at unrestricted full speed.
     */
    public static boolean isInStartupBurst(Object op) {
        int burstSec = BandwidthPrefs.getStartupBurstSec();
        if (burstSec <= 0) return false;
        if (BandwidthPrefs.isPreloadFrozen()) return false;
        if (getEffectiveMode() != BandwidthPrefs.MODE_SAVER) return false;
        StreamState st = op != null ? streamStates.get(op) : null;
        if (st == null || !st.isVideo) return false;
        long elapsed = SystemClock.elapsedRealtime() - st.openTimeMs;
        return elapsed < (burstSec * 1000L);
    }

    public static boolean isAnyVideoInStartupBurst() {
        int burstSec = BandwidthPrefs.getStartupBurstSec();
        if (burstSec <= 0 || getEffectiveMode() != BandwidthPrefs.MODE_SAVER) {
            return false;
        }
        long age = TrafficMeter.getActiveVideoAgeMs();
        return age > 0L && age < (burstSec * 1000L) && playbackPlaying && !BandwidthPrefs.isPreloadFrozen();
    }

    public static int adjustChunkSize(Object op, int originalChunkSize, int currentType, boolean hasStream) {
        if (!isOperationControlled(op, currentType, hasStream)) return originalChunkSize;
        int mode = getEffectiveMode();
        if (mode == BandwidthPrefs.MODE_BOOST) {
            return 1048576; // 1 MB chunk (matches speed-boost plugins)
        }
        if (mode == BandwidthPrefs.MODE_SAVER) {
            int limitKbps = getActiveSpeedLimitKbps();
            if (isInStartupBurst(op) || limitKbps <= 0) {
                return 1048576; // 1 MB full-speed burst!
            }
            if (limitKbps <= 512) return 65536;
            if (limitKbps <= 2048) return 131072;
            if (limitKbps <= 5120) return 262144;
            return 524288;
        }
        return originalChunkSize;
    }

    public static int calcMaxCdnParts(int chunkSize) {
        if (chunkSize <= 0) chunkSize = 131072;
        return (int) (2097152000L / (long) chunkSize);
    }

    public static int adjustMaxDownloadRequests(Object op, int originalMax, int currentType, boolean hasStream) {
        if (!isOperationControlled(op, currentType, hasStream)) return originalMax;
        int mode = getEffectiveMode();
        if (mode == BandwidthPrefs.MODE_BOOST) {
            return 12; // 1 MB x 12 concurrent requests (full boost!)
        }
        if (mode == BandwidthPrefs.MODE_SAVER) {
            int limitKbps = getActiveSpeedLimitKbps();
            int maxBufSec = getActiveMaxBufferSec();
            double curBufSec = TrafficMeter.getBufferedSeconds();

            if (isInStartupBurst(op) || limitKbps <= 0) {
                // 1 MB x 12 full-speed burst when buffer is low; taper cleanly near ceiling to prevent overshoot!
                if (maxBufSec > 0) {
                    if (curBufSec >= maxBufSec * 0.80) return 1;
                    if (curBufSec >= maxBufSec * 0.50) return 2;
                }
                return 12;
            }
            if (limitKbps <= 512) return 1;
            if (limitKbps <= 2048) return 2;
            if (limitKbps <= 5120) return 4;
            return 8;
        }
        return originalMax;
    }

    public static void onStreamOpen(Object fileLoadOp, long docSize, String mimeType, long startOffset) {
        if (fileLoadOp == null) return;
        // Re-opening the same video clears any previous exit-stop mark
        exitedVideoOps.remove(fileLoadOp);
        boolean isVideo = mimeType == null || mimeType.startsWith("video");
        StreamState st = new StreamState();
        st.totalSize = docSize;
        st.readOffset = startOffset;
        st.openTimeMs = SystemClock.elapsedRealtime();
        st.isVideo = isVideo;
        streamStates.put(fileLoadOp, st);
        if (isVideo) {
            TrafficMeter.resetActiveVideo();
            BandwidthPrefs.clearSessionOverrides();
            nextTokenAvailableMs = 0L;
            bufferGateClosed = false;
            currentlyDeferring = false;
            lastDeferReason = null;
            playbackPlaying = true;
            Log.i(TAG, "Stream open: size=" + TrafficMeter.formatBytes(docSize)
                    + " mode=" + BandwidthPrefs.modeLabel(getEffectiveMode())
                    + " limit=" + getActiveSpeedLimitKbps() + "KB/s buf=" + getActiveMaxBufferSec() + "s"
                    + " burst=" + BandwidthPrefs.getStartupBurstSec() + "s(no-MB-cap)");
        }
    }

    public static void onStreamRead(Object fileLoadOp, long currentOffset) {
        TrafficMeter.markStreamRead();
        if (fileLoadOp == null) return;
        StreamState st = streamStates.get(fileLoadOp);
        if (st != null) {
            st.readOffset = currentOffset;
        }
    }

    public static void onStreamClose(Object fileLoadOp) {
        if (fileLoadOp == null) return;
        streamStates.remove(fileLoadOp);
        cancelPendingRetry(fileLoadOp);
        if (BandwidthPrefs.isMasterEnabled() && BandwidthPrefs.isStopOnExit()) {
            // Hard-stop any background download chunks for this exited video!
            exitedVideoOps.put(fileLoadOp, Boolean.TRUE);
        }
        BandwidthPrefs.clearSessionOverrides();
        TrafficMeter.clearBufferOnly();
        currentlyDeferring = false;
        lastDeferReason = null;
        Log.i(TAG, "Stream close (stopOnExit=" + BandwidthPrefs.isStopOnExit()
                + "): activeVideoDownloaded=" + TrafficMeter.formatBytes(TrafficMeter.getActiveVideoBytes()));
    }

    public static void setPlaybackPlaying(boolean playing) {
        boolean prev = playbackPlaying;
        playbackPlaying = playing;
        if (!prev && playing) {
            currentlyDeferring = false;
            wakeAllDeferredOperations();
        }
    }

    public static boolean isPlaybackPlaying() {
        return playbackPlaying;
    }

    public static boolean isCurrentlyPausedStopped() {
        return currentlyDeferring && ("paused".equals(lastDeferReason) || "buffer_cap".equals(lastDeferReason));
    }

    public static String getLastDeferReason() {
        return lastDeferReason;
    }

    public static boolean isBufferGateClosed() {
        return bufferGateClosed;
    }

    public static void onChunkBytesReceived(int bytesReceived) {
        onChunkReceived(null, bytesReceived);
    }

    public static void onChunkReceived(Object fileLoadOp, int bytesReceived) {
        if (bytesReceived <= 0) return;
        StreamState st = fileLoadOp != null ? streamStates.get(fileLoadOp) : null;
        boolean isStream = st != null || !streamStates.isEmpty();
        if (st != null) {
            st.downloadedSinceOpen += bytesReceived;
        }
        TrafficMeter.recordBytes(bytesReceived, isStream);

        int mode = getEffectiveMode();
        int limitKbps = getActiveSpeedLimitKbps();
        // Only engage token-bucket speed cap when user explicitly chose a non-zero speed limit (> 0)
        // and the pure time-based startup burst window has elapsed.
        if (mode == BandwidthPrefs.MODE_SAVER
                && limitKbps > 0
                && (isStream || BandwidthPrefs.isApplyToAllFiles())
                && !isInStartupBurst(fileLoadOp)
                && !isAnyVideoInStartupBurst()) {
            long speedBps = Math.max(64L * 1024L, limitKbps * 1024L);
            long chunkDurationMs = Math.max(10L, (bytesReceived * 1000L) / speedBps);
            long now = SystemClock.elapsedRealtime();
            synchronized (BandwidthController.class) {
                long base = Math.max(now, nextTokenAvailableMs);
                nextTokenAvailableMs = Math.min(now + 1500L, base + chunkDurationMs);
            }
        }
        maybeLogTelemetry();
    }

    public static boolean shouldDeferStart(
            Object fileLoadOp,
            String startMethodName,
            int currentType,
            boolean hasStream,
            long downloadedBytes,
            long totalBytes
    ) {
        if (fileLoadOp == null) return false;
        // Hard-stop exited video background download immediately (no retry scheduled!)
        if (!hasStream && BandwidthPrefs.isMasterEnabled() && BandwidthPrefs.isStopOnExit()
                && Boolean.TRUE.equals(exitedVideoOps.get(fileLoadOp))) {
            cancelPendingRetry(fileLoadOp);
            maybeLogDefer("video_exited_hard_stop", 0L);
            return true;
        }
        if (!isOperationControlled(fileLoadOp, currentType, hasStream)) return false;

        StreamState st = streamStates.get(fileLoadOp);
        boolean activeStream = hasStream || st != null;
        int mode = getEffectiveMode();

        long delayMs = 0L;
        String reason = null;

        if (activeStream && BandwidthPrefs.isPreloadFrozen()) {
            delayMs = 350L;
            reason = "frozen";
        } else if (activeStream && BandwidthPrefs.isStopOnPause() && !playbackPlaying) {
            long ahead = st != null ? Math.max(0L, downloadedBytes - st.readOffset) : downloadedBytes;
            if (ahead >= 256L * 1024L || TrafficMeter.getBufferedDurationUs() >= 1_500_000L) {
                delayMs = 350L;
                reason = "paused";
            }
        } else if (mode == BandwidthPrefs.MODE_SAVER) {
            if (activeStream) {
                int maxBufSec = getActiveMaxBufferSec();
                long maxBufUs = maxBufSec * 1_000_000L;
                long curBufUs = TrafficMeter.getBufferedDurationUs();
                if (maxBufSec > 0) {
                    // Hysteresis buffer gate ALWAYS enforced (even during startup) so fast networks never over-download whole videos!
                    long reopenUs = Math.max(2_000_000L, maxBufUs - 2_500_000L);
                    if (curBufUs >= maxBufUs) {
                        bufferGateClosed = true;
                    } else if (curBufUs <= reopenUs) {
                        bufferGateClosed = false;
                    }
                    if (bufferGateClosed) {
                        delayMs = 250L;
                        reason = "buffer_cap";
                    }
                }
            }
            // Optional speed cap is bypassed during the pure time-based startup burst window (no MB cap)
            if (delayMs == 0L && getActiveSpeedLimitKbps() > 0 && !isInStartupBurst(fileLoadOp)) {
                long now = SystemClock.elapsedRealtime();
                long wait = nextTokenAvailableMs - now;
                if (wait > 15L) {
                    delayMs = Math.min(wait, 1000L);
                    reason = "rate_limit";
                }
            }
        }

        if (delayMs <= 0L) {
            currentlyDeferring = false;
            lastDeferReason = null;
            cancelPendingRetry(fileLoadOp);
            return false;
        }

        currentlyDeferring = true;
        lastDeferReason = reason;
        scheduleRetry(fileLoadOp, startMethodName, delayMs);
        maybeLogDefer(reason, delayMs);
        return true;
    }

    public static boolean allowExoContinueLoading(long bufferedDurationUs) {
        TrafficMeter.setBufferedDurationUs(bufferedDurationUs);
        if (!BandwidthPrefs.isMasterEnabled()) return true;
        if (BandwidthPrefs.isPreloadFrozen()) return false;
        if (BandwidthPrefs.isStopOnPause() && !playbackPlaying && bufferedDurationUs >= 1_500_000L) {
            return false;
        }
        int mode = getEffectiveMode();
        if (mode == BandwidthPrefs.MODE_SAVER) {
            int maxSec = getActiveMaxBufferSec();
            if (maxSec > 0) {
                long maxUs = maxSec * 1_000_000L;
                long reopenUs = Math.max(2_000_000L, maxUs - 2_500_000L);
                if (bufferedDurationUs >= maxUs) {
                    bufferGateClosed = true;
                    return false;
                }
                if (bufferedDurationUs <= reopenUs) {
                    bufferGateClosed = false;
                }
                if (bufferGateClosed) {
                    return false;
                }
            }
        }
        return true;
    }

    public static void wakeAllDeferredOperations() {
        nextTokenAvailableMs = 0L;
        bufferGateClosed = false;
        currentlyDeferring = false;
        lastDeferReason = null;
        synchronized (pendingRetries) {
            for (PendingRetry pr : pendingRetries.values()) {
                if (pr != null) {
                    pr.handler.removeCallbacks(pr.runnable);
                    pr.handler.post(pr.runnable);
                }
            }
        }
    }

    private static void cancelPendingRetry(Object op) {
        PendingRetry prev = pendingRetries.remove(op);
        if (prev != null) {
            prev.handler.removeCallbacks(prev.runnable);
        }
    }

    private static void scheduleRetry(final Object op, final String methodName, long delayMs) {
        Looper looper = Looper.myLooper();
        if (looper == null) return;
        cancelPendingRetry(op);
        Handler handler = new Handler(looper);
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                pendingRetries.remove(op);
                try {
                    Method m = resolveStartMethod(op.getClass(), methodName);
                    if (m != null) {
                        m.invoke(op, -1);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "Retry startDownloadRequest failed: " + t.getMessage());
                }
            }
        };
        pendingRetries.put(op, new PendingRetry(handler, runnable));
        handler.postDelayed(runnable, delayMs);
    }

    private static Method resolveStartMethod(Class<?> clazz, String methodName) {
        Method m = cachedStartMethod;
        if (m != null && methodName.equals(cachedStartMethodName) && m.getDeclaringClass().isAssignableFrom(clazz)) {
            return m;
        }
        try {
            Method found = clazz.getDeclaredMethod(methodName, int.class);
            found.setAccessible(true);
            cachedStartMethod = found;
            cachedStartMethodName = methodName;
            return found;
        } catch (Throwable t) {
            Log.e(TAG, "Cannot resolve startDownloadRequest(" + methodName + "): " + t.getMessage());
            return null;
        }
    }

    private static void maybeLogTelemetry() {
        long now = SystemClock.elapsedRealtime();
        if (now - lastLogMs >= 2000L) {
            lastLogMs = now;
            Log.i(TAG, "speed=" + TrafficMeter.formatSpeed(TrafficMeter.getCurrentSpeedBps())
                    + " (hook=" + TrafficMeter.formatSpeed(TrafficMeter.getHookedSpeedBps())
                    + " uid=" + TrafficMeter.formatSpeed(TrafficMeter.getKernelSpeedBps()) + ")"
                    + " buf=" + String.format(java.util.Locale.US, "%.1fs", TrafficMeter.getBufferedSeconds())
                    + " video=" + TrafficMeter.formatBytes(TrafficMeter.getActiveVideoBytes())
                    + " mode=" + BandwidthPrefs.modeLabel(getEffectiveMode()));
        }
    }

    private static void maybeLogDefer(String reason, long delayMs) {
        long now = SystemClock.elapsedRealtime();
        if (now - lastLogMs >= 2000L) {
            lastLogMs = now;
            Log.i(TAG, "defer=" + reason + " (" + delayMs + "ms)"
                    + " speed=" + TrafficMeter.formatSpeed(TrafficMeter.getCurrentSpeedBps())
                    + " buf=" + String.format(java.util.Locale.US, "%.1fs", TrafficMeter.getBufferedSeconds())
                    + " video=" + TrafficMeter.formatBytes(TrafficMeter.getActiveVideoBytes()));
        }
    }
}
