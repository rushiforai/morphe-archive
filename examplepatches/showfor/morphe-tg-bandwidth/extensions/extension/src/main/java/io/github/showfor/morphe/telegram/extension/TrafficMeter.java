package io.github.showfor.morphe.telegram.extension;

import android.net.TrafficStats;
import android.os.Process;
import android.os.SystemClock;
import java.util.Locale;

/**
 * Dual-source real-time traffic & buffer telemetry:
 * 1) Hooked FileLoadOperation chunk bytes (exact Telegram payload)
 * 2) OS-kernel TrafficStats.getUidRxBytes(myUid) (ground-truth network interface bytes, 0 on cache hit)
 */
public final class TrafficMeter {
    private static final int BUCKETS = 10; // 10 x 200ms = 2.0s sliding window
    private static final long BUCKET_MS = 200L;

    // Hooked chunk ring buffer
    private static final long[] chunkTime = new long[BUCKETS];
    private static final long[] chunkBytes = new long[BUCKETS];

    // Kernel TrafficStats ring buffer
    private static final long[] uidTime = new long[BUCKETS];
    private static final long[] uidBytes = new long[BUCKETS];
    private static long lastUidRxBytes = -1L;

    private static volatile long sessionTotalBytes = 0L;
    private static volatile long activeVideoBytes = 0L;
    private static volatile long activeVideoUidStartBytes = -1L;
    private static volatile long activeVideoStartMs = 0L;

    private static volatile long bufferedDurationUs = 0L;
    private static volatile long lastBufferUpdateMs = 0L;
    private static volatile long lastStreamReadMs = 0L;
    private static volatile long streamReadEvents = 0L;

    private TrafficMeter() {}

    public static synchronized void sampleKernelStats() {
        try {
            long rx = TrafficStats.getUidRxBytes(Process.myUid());
            if (rx < 0L) return;
            if (lastUidRxBytes < 0L) {
                lastUidRxBytes = rx;
                if (activeVideoUidStartBytes < 0L) activeVideoUidStartBytes = rx;
                return;
            }
            long delta = rx - lastUidRxBytes;
            lastUidRxBytes = rx;
            if (delta <= 0L) return;
            long nowSlot = SystemClock.elapsedRealtime() / BUCKET_MS;
            int idx = (int) (nowSlot % BUCKETS);
            if (uidTime[idx] != nowSlot) {
                uidTime[idx] = nowSlot;
                uidBytes[idx] = delta;
            } else {
                uidBytes[idx] += delta;
            }
        } catch (Throwable ignored) {}
    }

    public static synchronized void recordBytes(int bytes, boolean isVideoStream) {
        if (bytes <= 0) return;
        sampleKernelStats();
        sessionTotalBytes += bytes;
        if (isVideoStream) {
            activeVideoBytes += bytes;
        }
        long nowSlot = SystemClock.elapsedRealtime() / BUCKET_MS;
        int idx = (int) (nowSlot % BUCKETS);
        if (chunkTime[idx] != nowSlot) {
            chunkTime[idx] = nowSlot;
            chunkBytes[idx] = bytes;
        } else {
            chunkBytes[idx] += bytes;
        }
    }

    public static synchronized long getHookedSpeedBps() {
        long nowSlot = SystemClock.elapsedRealtime() / BUCKET_MS;
        long total = 0L;
        for (int i = 0; i < BUCKETS; i++) {
            long age = nowSlot - chunkTime[i];
            if (age >= 0 && age < BUCKETS) {
                total += chunkBytes[i];
            }
        }
        return (total * 1000L) / (BUCKETS * BUCKET_MS);
    }

    public static synchronized long getKernelSpeedBps() {
        sampleKernelStats();
        long nowSlot = SystemClock.elapsedRealtime() / BUCKET_MS;
        long total = 0L;
        for (int i = 0; i < BUCKETS; i++) {
            long age = nowSlot - uidTime[i];
            if (age >= 0 && age < BUCKETS) {
                total += uidBytes[i];
            }
        }
        return (total * 1000L) / (BUCKETS * BUCKET_MS);
    }

    /**
     * Returns real network download speed (B/s). Prefers hooked chunk speed,
     * falls back to kernel TrafficStats so CDN/HLS/alternate paths never show false 0.
     */
    public static long getCurrentSpeedBps() {
        long hooked = getHookedSpeedBps();
        long kernel = getKernelSpeedBps();
        return Math.max(hooked, kernel);
    }

    public static void setBufferedDurationUs(long us) {
        if (us >= 0L) {
            bufferedDurationUs = us;
            lastBufferUpdateMs = SystemClock.elapsedRealtime();
        }
    }

    public static void markStreamRead() {
        lastStreamReadMs = SystemClock.elapsedRealtime();
        streamReadEvents++;
    }

    public static long getBufferedDurationUs() {
        return bufferedDurationUs;
    }

    public static double getBufferedSeconds() {
        return bufferedDurationUs / 1_000_000.0;
    }

    public static long getBufferAgeMs() {
        long ts = lastBufferUpdateMs;
        return ts == 0L ? Long.MAX_VALUE : Math.max(0L, SystemClock.elapsedRealtime() - ts);
    }

    public static long getSessionTotalBytes() {
        return sessionTotalBytes;
    }

    public static long getActiveVideoBytes() {
        if (activeVideoBytes > 0L) return activeVideoBytes;
        try {
            if (activeVideoUidStartBytes >= 0L) {
                long rx = TrafficStats.getUidRxBytes(Process.myUid());
                if (rx > activeVideoUidStartBytes) {
                    return rx - activeVideoUidStartBytes;
                }
            }
        } catch (Throwable ignored) {}
        return 0L;
    }

    public static long getActiveVideoAgeMs() {
        long start = activeVideoStartMs;
        return start == 0L ? 0L : Math.max(0L, SystemClock.elapsedRealtime() - start);
    }

    /**
     * Detects locally cached video playback: actively playing & reading with negligible network bytes.
     */
    public static boolean isLikelyCachedVideo(boolean isPlaying) {
        if (!isPlaying) return false;
        long age = getActiveVideoAgeMs();
        if (age < 1500L) return false;
        return getCurrentSpeedBps() < 4096L
                && getActiveVideoBytes() < 64L * 1024L
                && (getBufferedSeconds() > 1.0 || streamReadEvents > 2);
    }

    public static synchronized void resetActiveVideo() {
        activeVideoBytes = 0L;
        bufferedDurationUs = 0L;
        lastBufferUpdateMs = 0L;
        lastStreamReadMs = 0L;
        streamReadEvents = 0L;
        activeVideoStartMs = SystemClock.elapsedRealtime();
        try {
            long rx = TrafficStats.getUidRxBytes(Process.myUid());
            activeVideoUidStartBytes = rx >= 0L ? rx : -1L;
            if (rx >= 0L) lastUidRxBytes = rx;
        } catch (Throwable ignored) {
            activeVideoUidStartBytes = -1L;
        }
    }

    public static synchronized void clearBufferOnly() {
        bufferedDurationUs = 0L;
        lastBufferUpdateMs = 0L;
    }

    public static void resetSessionStats() {
        sessionTotalBytes = 0L;
        activeVideoBytes = 0L;
    }

    public static String formatSpeed(long bps) {
        if (bps < 1024L) {
            return bps + " B/s";
        } else if (bps < 1024L * 1024L) {
            return String.format(Locale.US, "%.0f KB/s", bps / 1024.0);
        } else {
            return String.format(Locale.US, "%.2f MB/s", bps / (1024.0 * 1024.0));
        }
    }

    public static String formatBytes(long bytes) {
        if (bytes < 1024L) {
            return bytes + " B";
        } else if (bytes < 1024L * 1024L) {
            return String.format(Locale.US, "%.0f KB", bytes / 1024.0);
        } else {
            return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        }
    }
}
