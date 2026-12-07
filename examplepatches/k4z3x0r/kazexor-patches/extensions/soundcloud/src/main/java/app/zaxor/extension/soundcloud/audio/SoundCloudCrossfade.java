// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudCrossfade.java
// Java / Android API 26+ / Smooth end-of-track fade-out and next-track fade-in transitions
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.sleeptimer.SleepTimerEngine;

/**
 * Smooth volume crossfade controller (fade-out at end of track + fade-in at start of next track).
 * Coordinates cleanly with {@link SleepTimerEngine} so sleep fade-out always has priority.
 */
@SuppressWarnings("unused")
public final class SoundCloudCrossfade {

    private static final long MIN_TRACK_DURATION_MS = 20_000L;
    private static volatile boolean fadingOut;
    private static volatile boolean fadingIn;
    private static volatile float lastAppliedVolume = 1f;

    private SoundCloudCrossfade() {
    }

    public static void onNewTrack(boolean newTrack) {
        if (!newTrack) return;
        if (SleepTimerEngine.isFading()) return;
        if (!SoundCloudSettings.isActive("smooth_crossfade")) {
            resetIfNeeded();
            return;
        }
        int sec = SoundCloudSettings.getCrossfadeSeconds();
        if (sec <= 0) {
            resetIfNeeded();
            return;
        }
        fadingOut = false;
        fadingIn = true;
        applyVolume(0.08f);
    }

    public static void onProgress(long positionMs, long durationMs) {
        if (SleepTimerEngine.isFading()) return;
        if (!SoundCloudSettings.isActive("smooth_crossfade")) {
            resetIfNeeded();
            return;
        }
        int sec = SoundCloudSettings.getCrossfadeSeconds();
        if (sec <= 0 || durationMs < MIN_TRACK_DURATION_MS) {
            resetIfNeeded();
            return;
        }
        long fadeMs = sec * 1000L;
        float target = computeFadeGain(positionMs, durationMs, fadeMs, fadingIn);
        if (positionMs >= fadeMs) {
            fadingIn = false;
        }
        fadingOut = (durationMs - positionMs) <= fadeMs && positionMs < durationMs;
        if (Math.abs(target - lastAppliedVolume) >= 0.02f) {
            applyVolume(target);
        }
    }

    /** Pure math helper (tested in JVM unit tests). Returns smooth cubic S-curve gain in [0.05, 1.0]. */
    public static float computeFadeGain(long positionMs, long durationMs, long fadeMs, boolean allowFadeIn) {
        if (fadeMs <= 0 || durationMs < MIN_TRACK_DURATION_MS) return 1f;
        long pos = Math.max(0L, positionMs);
        long rem = Math.max(0L, durationMs - pos);
        if (allowFadeIn && pos < fadeMs) {
            float t = pos / (float) fadeMs;
            return Math.max(0.05f, smoothStep(t));
        }
        if (rem < fadeMs) {
            float t = rem / (float) fadeMs;
            return Math.max(0.05f, smoothStep(t));
        }
        return 1f;
    }

    private static float smoothStep(float t) {
        float c = Math.max(0f, Math.min(1f, t));
        return c * c * (3f - 2f * c);
    }

    private static void resetIfNeeded() {
        if (fadingIn || fadingOut || lastAppliedVolume < 0.99f) {
            fadingIn = false;
            fadingOut = false;
            applyVolume(1f);
        }
    }

    private static void applyVolume(float volume) {
        lastAppliedVolume = volume;
        SoundCloudPlaybackSpeed.setDirectPlayerVolume(volume);
    }

    public static void resetForTesting() {
        fadingOut = false;
        fadingIn = false;
        lastAppliedVolume = 1f;
    }
}
