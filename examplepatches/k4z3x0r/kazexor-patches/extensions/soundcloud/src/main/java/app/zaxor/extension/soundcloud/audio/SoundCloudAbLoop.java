// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudAbLoop.java
// Java / Android API 26+ / Pure-JVM testable A-B loop state machine for SoundCloud playback

package app.zaxor.extension.soundcloud.audio;

import android.os.SystemClock;

import java.util.Locale;

import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudAbLoop {

    private static final Object LOCK = new Object();
    private static String loopUrn;
    private static long pointAMs = -1L;
    private static long pointBMs = -1L;
    private static long lastPosMs;
    private static long lastDurMs;
    private static long lastSeekWallMs;

    private SoundCloudAbLoop() {
    }

    public static void onTrackChanged(String urn) {
        synchronized (LOCK) {
            if (urn == null || !urn.equals(loopUrn)) {
                loopUrn = urn;
                pointAMs = -1L;
                pointBMs = -1L;
                lastPosMs = 0L;
                lastDurMs = 0L;
            }
        }
    }

    public static void onProgress(long positionMs, long durationMs) {
        long targetSeek = -1L;
        synchronized (LOCK) {
            lastPosMs = Math.max(0L, positionMs);
            if (durationMs > 0L) lastDurMs = durationMs;
            if (!SoundCloudSettings.isActive("ab_loop")) return;
            if (pointAMs >= 0L && pointBMs > pointAMs + 500L && positionMs >= pointBMs) {
                long now = SystemClock.elapsedRealtime();
                if (now - lastSeekWallMs >= 350L) {
                    lastSeekWallMs = now;
                    targetSeek = pointAMs;
                }
            }
        }
        if (targetSeek >= 0L) {
            SoundCloudPlaybackSpeed.seekTo(targetSeek);
        }
    }

    public static long setPointA() {
        synchronized (LOCK) {
            pointAMs = lastPosMs;
            if (pointBMs >= 0L && pointBMs <= pointAMs + 500L) {
                pointBMs = -1L;
            }
            return pointAMs;
        }
    }

    public static long setPointB() {
        synchronized (LOCK) {
            if (pointAMs < 0L) {
                pointAMs = 0L;
            }
            if (lastPosMs > pointAMs + 500L) {
                pointBMs = lastPosMs;
            }
            return pointBMs;
        }
    }

    public static void setLoopRangeForTesting(String urn, long aMs, long bMs) {
        synchronized (LOCK) {
            loopUrn = urn;
            pointAMs = aMs;
            pointBMs = bMs;
            lastSeekWallMs = 0L;
        }
    }

    public static boolean shouldSeekOnProgress(long positionMs) {
        synchronized (LOCK) {
            return SoundCloudSettings.isActive("ab_loop")
                    && pointAMs >= 0L
                    && pointBMs > pointAMs + 500L
                    && positionMs >= pointBMs;
        }
    }

    public static void clear() {
        synchronized (LOCK) {
            pointAMs = -1L;
            pointBMs = -1L;
        }
    }

    public static long getPointAMs() {
        synchronized (LOCK) {
            return pointAMs;
        }
    }

    public static long getPointBMs() {
        synchronized (LOCK) {
            return pointBMs;
        }
    }

    public static boolean hasPointA() {
        synchronized (LOCK) {
            return pointAMs >= 0L;
        }
    }

    public static boolean isActive() {
        synchronized (LOCK) {
            return pointAMs >= 0L && pointBMs > pointAMs + 500L;
        }
    }

    public static String getStatusSummary() {
        long a;
        long b;
        synchronized (LOCK) {
            a = pointAMs;
            b = pointBMs;
        }
        if (a < 0L && b < 0L) {
            return SoundCloudI18n.t("Off", "Tắt");
        }
        String aStr = a >= 0L ? formatMs(a) : "--:--";
        String bStr = b >= 0L ? formatMs(b) : "--:--";
        return aStr + " → " + bStr;
    }

    private static String formatMs(long ms) {
        long totalSec = Math.max(0L, ms / 1000L);
        return String.format(Locale.ROOT, "%d:%02d", totalSec / 60L, totalSec % 60L);
    }

    public static void resetForTesting() {
        synchronized (LOCK) {
            loopUrn = null;
            pointAMs = -1L;
            pointBMs = -1L;
            lastPosMs = 0L;
            lastDurMs = 0L;
            lastSeekWallMs = 0L;
        }
    }
}
