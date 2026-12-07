// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudPreviewSkipper.java
// Java / Android API 26+ / Auto-skip 30-second snipped preview tracks

package app.zaxor.extension.soundcloud.audio;

import android.os.SystemClock;

import java.lang.reflect.Method;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudPreviewSkipper {

    private static final long PREVIEW_MAX_MS = 31_500L;
    private static final long SKIP_COOLDOWN_MS = 1500L;

    private static volatile String lastSkippedUrn;
    private static volatile long lastSkipWallMs;

    private SoundCloudPreviewSkipper() {
    }

    public static void onPlay(String urn, Object playbackItem) {
        if (!SoundCloudSettings.isActive("auto_skip_previews") || playbackItem == null) return;
        if (isSnippedItem(playbackItem)) {
            triggerSkip(urn);
        }
    }

    public static void onProgress(String urn, long positionMs, long durationMs) {
        if (!SoundCloudSettings.isActive("auto_skip_previews")) return;
        if (isPreviewDuration(durationMs) && positionMs >= 300L) {
            triggerSkip(urn);
        }
    }

    public static boolean isPreviewDuration(long durationMs) {
        // SoundCloud Go+ snipped previews are strictly ~30s; narrow window avoids skipping 15-28s skits/interludes.
        return durationMs >= 29_000L && durationMs <= 31_000L;
    }

    static boolean isSnippedItem(Object playbackItem) {
        if (playbackItem == null) return false;
        for (String methodName : new String[]{"isSnipped", "getSnipped", "isPreview"}) {
            try {
                Method m = playbackItem.getClass().getMethod(methodName);
                Object v = m.invoke(playbackItem);
                if (v instanceof Boolean && (Boolean) v) {
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            Method m = playbackItem.getClass().getMethod("getPolicy");
            Object policy = m.invoke(playbackItem);
            if (policy != null && "SNIP".equalsIgnoreCase(policy.toString())) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void triggerSkip(String urn) {
        long now = SystemClock.elapsedRealtime();
        if (urn != null && urn.equals(lastSkippedUrn) && (now - lastSkipWallMs) < 5000L) {
            return;
        }
        if ((now - lastSkipWallMs) < SKIP_COOLDOWN_MS) {
            return;
        }
        lastSkippedUrn = urn;
        lastSkipWallMs = now;
        SoundCloudLogger.info("Auto-skipping 30s preview track: " + urn);
        SoundCloudPlaybackSpeed.skipToNext();
    }

    public static void resetForTesting() {
        lastSkippedUrn = null;
        lastSkipWallMs = 0L;
    }
}
