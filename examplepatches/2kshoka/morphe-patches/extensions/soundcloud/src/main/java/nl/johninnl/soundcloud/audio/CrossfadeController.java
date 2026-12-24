package nl.johninnl.soundcloud.audio;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * True overlapping Dual-ExoPlayer Crossfade controller (automatic track-end + faster manual skip).
 */
public final class CrossfadeController {

    private static final long FADE_IN_WAIT_TTL_MS = 2500L;
    private static final long MANUAL_MIN_FADE_MS = 500L;
    private static final long MANUAL_MAX_FADE_MS = 2500L;

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Object, Object> PLAYER_OVERRIDES = new WeakHashMap<>();

    private static WeakReference<Object> activeBaseExoRef = new WeakReference<>(null);
    private static WeakReference<Object> activeItemRef = new WeakReference<>(null);
    private static boolean isPlaying;
    private static boolean triggeredForCurrentItem;
    private static boolean emittingSyntheticEnd;

    private static long lastProgressPosMs = -1L;
    private static long lastProgressAtMs;
    private static long lastPauseOrStopAtMs;

    private static Object fadingOutExo;
    private static AudioDspProcessor fadingOutDsp;
    private static Runnable fadingOutTimer;
    private static long fadingStartMs;
    private static long fadingDurationMs;

    private static volatile boolean pendingFadeIn;
    private static volatile long pendingFadeInMs;
    private static volatile long pendingFadeInSetAtMs;
    private static volatile AudioDspProcessor activeDsp;

    private static final Runnable MONITOR_TASK = CrossfadeController::checkTrigger;

    private CrossfadeController() {
    }

    public static Object getExoPlayerOverride(Object baseExoPlayer) {
        if (baseExoPlayer == null) return null;
        synchronized (LOCK) {
            return PLAYER_OVERRIDES.get(baseExoPlayer);
        }
    }

    public static long consumePendingFadeInIfActive() {
        if (!pendingFadeIn) return 0L;
        if (SystemClock.uptimeMillis() - pendingFadeInSetAtMs > FADE_IN_WAIT_TTL_MS) {
            pendingFadeIn = false;
            return 0L;
        }
        return pendingFadeInMs;
    }

    /**
     * Called from PlaybackBridge.onPlay() BEFORE notifyNewTrackAll() / onTrackChanged() so that:
     * - We inspect the outgoing track's crossfade & A-B Loop state (not the new track's).
     * - The outgoing DSP enters DECK_FADE_OUT before notifyNewTrackAll() runs, preserving its reverb/LUFS.
     */
    public static boolean prepareManualCrossfadeIfNeeded(Object baseExoPlayer, Object prevItem, Object newItem) {
        if (baseExoPlayer == null || prevItem == null || newItem == null) return false;

        // If an automatic track-end crossfade is already pending, keep its full duration untouched.
        if (pendingFadeIn && (SystemClock.uptimeMillis() - pendingFadeInSetAtMs) <= FADE_IN_WAIT_TTL_MS) {
            return false;
        }

        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        if (s.crossfadeSeconds <= 0 || s.isAbLoopActive() || AudioProfileStore.isAbBypass()) {
            return false;
        }
        if (PlaybackBridge.isAdItem(prevItem) || PlaybackBridge.isAdItem(newItem)) {
            return false;
        }

        synchronized (LOCK) {
            if (!isPlaying || activeBaseExoRef.get() != baseExoPlayer) {
                return false;
            }
        }

        Object oldExo = PlaybackBridge.getExoPlayerFromBase(baseExoPlayer);
        if (oldExo == null || PlaybackBridge.getExoPlaybackState(oldExo) != 3) {
            return false;
        }

        long manualFadeMs = computeManualFadeMs(s.crossfadeSeconds);
        return startManualOverlap(baseExoPlayer, oldExo, manualFadeMs);
    }

    private static long computeManualFadeMs(int crossfadeSeconds) {
        long fullMs = crossfadeSeconds * 1000L;
        long thirdMs = fullMs / 3L;
        return Math.min(fullMs, Math.max(MANUAL_MIN_FADE_MS, Math.min(MANUAL_MAX_FADE_MS, thirdMs)));
    }

    public static void onPlay(Object baseExoPlayer, Object playbackItem) {
        MAIN.removeCallbacks(MONITOR_TASK);
        boolean activePending = pendingFadeIn
                && (SystemClock.uptimeMillis() - pendingFadeInSetAtMs) <= FADE_IN_WAIT_TTL_MS;
        if (!activePending) {
            pendingFadeIn = false;
            cancelFadingOutFast(0L);
            AudioDspProcessor.clearFadeInAllExcept(fadingOutDsp);
        }
        synchronized (LOCK) {
            activeBaseExoRef = new WeakReference<>(baseExoPlayer);
            activeItemRef = new WeakReference<>(playbackItem);
            triggeredForCurrentItem = false;
            isPlaying = true;
            lastProgressPosMs = -1L;
            lastProgressAtMs = 0L;
        }
        scheduleMonitor(180L);
    }

    public static void onAfterPlay(Object baseExoPlayer) {
        if (pendingFadeIn) {
            boolean fresh = (SystemClock.uptimeMillis() - pendingFadeInSetAtMs) <= FADE_IN_WAIT_TTL_MS;
            long fadeMs = pendingFadeInMs;
            pendingFadeIn = false;
            if (fresh && fadeMs > 0L) {
                AudioDspProcessor.startFadeInOnAllExcept(fadingOutDsp, fadeMs);
            }
        }
    }

    public static void onStateChanged(Object baseExoPlayer, boolean playWhenReady, int state) {
        if (emittingSyntheticEnd) return;

        synchronized (LOCK) {
            Object cur = activeBaseExoRef.get();
            if (cur == baseExoPlayer || cur == null) {
                activeBaseExoRef = new WeakReference<>(baseExoPlayer);
                isPlaying = playWhenReady && state == 3;
            } else {
                return;
            }
        }
        if (playWhenReady && state == 3) {
            scheduleMonitor(120L);
        } else {
            MAIN.removeCallbacks(MONITOR_TASK);
            if (state == 4 || state == 1) {
                cancelFadingOutFast(0L);
            }
        }
    }

    public static void onProgress(long posMs, long durMs) {
        long now = SystemClock.uptimeMillis();
        boolean playingNow;
        synchronized (LOCK) {
            if (!isPlaying && !triggeredForCurrentItem && activeBaseExoRef.get() != null
                    && (now - lastPauseOrStopAtMs) > 600L
                    && posMs > 0L && lastProgressPosMs >= 0L
                    && posMs > lastProgressPosMs && (posMs - lastProgressPosMs) < 2500L
                    && (now - lastProgressAtMs) < 1500L) {
                isPlaying = true;
            }
            lastProgressPosMs = posMs;
            lastProgressAtMs = now;
            playingNow = isPlaying;
        }
        if (playingNow) {
            checkAt(posMs, durMs);
        }
    }

    public static void onSeek(Object baseExoPlayer) {
        synchronized (LOCK) {
            Object cur = activeBaseExoRef.get();
            if (cur != null && cur != baseExoPlayer) return;
            triggeredForCurrentItem = false;
            lastProgressPosMs = -1L;
        }
        cancelFadingOutFast(0L);
        scheduleMonitor(220L);
    }

    public static void onPause(Object baseExoPlayer) {
        synchronized (LOCK) {
            Object cur = activeBaseExoRef.get();
            if (cur != null && cur != baseExoPlayer) return;
            isPlaying = false;
            lastProgressPosMs = -1L;
            lastPauseOrStopAtMs = SystemClock.uptimeMillis();
        }
        pendingFadeIn = false;
        MAIN.removeCallbacks(MONITOR_TASK);
        cancelFadingOutFast(0L);
        AudioDspProcessor.clearFadeInAllExcept(null);
    }

    public static void onResume(Object baseExoPlayer) {
        synchronized (LOCK) {
            Object cur = activeBaseExoRef.get();
            if (cur != null && cur != baseExoPlayer) return;
            activeBaseExoRef = new WeakReference<>(baseExoPlayer);
            isPlaying = true;
        }
        scheduleMonitor(120L);
    }

    public static void onStop(Object baseExoPlayer) {
        synchronized (LOCK) {
            Object cur = activeBaseExoRef.get();
            if (cur != null && cur != baseExoPlayer) return;
            isPlaying = false;
            lastProgressPosMs = -1L;
            lastPauseOrStopAtMs = SystemClock.uptimeMillis();
        }
        pendingFadeIn = false;
        MAIN.removeCallbacks(MONITOR_TASK);
        cancelFadingOutFast(0L);
        AudioDspProcessor.clearFadeInAllExcept(null);
    }

    public static void onDestroy(Object baseExoPlayer) {
        Object override;
        boolean wasActive;
        synchronized (LOCK) {
            override = PLAYER_OVERRIDES.remove(baseExoPlayer);
            wasActive = (activeBaseExoRef.get() == baseExoPlayer);
            if (wasActive) {
                activeBaseExoRef.clear();
                activeItemRef.clear();
                isPlaying = false;
            }
        }
        if (wasActive) {
            pendingFadeIn = false;
            MAIN.removeCallbacks(MONITOR_TASK);
            cancelFadingOutFast(0L);
        }
        if (override != null) {
            try {
                PlaybackBridge.stopAndReleaseExo(override);
            } catch (Throwable ignored) {
            }
        }
    }

    public static void onSettingsChanged() {
        if (isPlaying) {
            scheduleMonitor(60L);
        }
    }

    public static void bindActiveDsp(AudioDspProcessor dsp) {
        activeDsp = dsp;
    }

    private static void scheduleMonitor(long delayMs) {
        MAIN.removeCallbacks(MONITOR_TASK);
        MAIN.postDelayed(MONITOR_TASK, Math.max(25L, delayMs));
    }

    private static void checkTrigger() {
        Object base;
        synchronized (LOCK) {
            if (!isPlaying || triggeredForCurrentItem) return;
            base = activeBaseExoRef.get();
        }
        if (base == null) return;
        Object exo = PlaybackBridge.getExoPlayerFromBase(base);
        if (exo == null) return;

        long pos = PlaybackBridge.getExoPosition(exo);
        long dur = PlaybackBridge.getExoDuration(exo);
        if (dur <= 0L) {
            Object item = activeItemRef.get();
            if (item != null) dur = PlaybackBridge.extractItemDuration(item);
        }
        checkAt(pos, dur);
    }

    private static void checkAt(long posMs, long durMs) {
        if (AbLoopController.shouldSuppressTrackCrossfade(posMs, durMs)) {
            return;
        }
        int sec = AudioProfileStore.getActiveSettings().crossfadeSeconds;
        if (sec <= 0) return;

        Object base;
        Object item;
        synchronized (LOCK) {
            if (!isPlaying || triggeredForCurrentItem) return;
            base = activeBaseExoRef.get();
            item = activeItemRef.get();
        }
        if (base == null || item == null || durMs <= 0L) return;

        if (PlaybackBridge.isAdItem(item) || PlaybackBridge.hasItemBuiltInFade(item)) return;

        float speed = Math.max(0.25f, AudioProfileStore.getActiveSettings().speed);
        long fadeMs = sec * 1000L;
        long wallDurationMs = (long) (durMs / speed);
        if (wallDurationMs < Math.max(10_000L, fadeMs + 4_000L)) {
            return;
        }

        long remMediaMs = Math.max(0L, durMs - posMs);
        long remWallMs = (long) (remMediaMs / speed);

        if (remWallMs > fadeMs + 40L) {
            long untilCrossfade = remWallMs - fadeMs;
            scheduleMonitor(Math.min(1500L, Math.max(30L, untilCrossfade - 35L)));
            return;
        }

        if (!PlaybackBridge.hasNextInQueue()) {
            return;
        }

        triggerOverlap(base, fadeMs);
    }

    private static boolean startManualOverlap(final Object base, final Object oldExo, final long fadeMs) {
        MAIN.removeCallbacks(MONITOR_TASK);
        cancelFadingOutFast(0L);

        AudioDspProcessor oldDsp = AudioDspProcessor.getLastActiveNormalDsp();
        if (oldDsp == null) oldDsp = activeDsp;
        AudioDspProcessor.clearLastCreatedMarker();

        Object newExo = PlaybackBridge.createNewExoPlayer(base);
        AudioDspProcessor newDsp = AudioDspProcessor.takeLastCreated();

        if (newExo == null || newExo == oldExo) {
            return false;
        }

        // Release any stale override held by AbLoopController without killing oldExo.
        AbLoopController.detachOverrideWithoutRelease(base);
        PlaybackBridge.detachBaseListener(base, oldExo);

        synchronized (LOCK) {
            PLAYER_OVERRIDES.put(base, newExo);
            fadingOutExo = oldExo;
            fadingOutDsp = oldDsp;
            fadingStartMs = SystemClock.uptimeMillis();
            fadingDurationMs = fadeMs;
        }

        if (newDsp != null && newDsp != oldDsp) {
            activeDsp = newDsp;
        }
        if (oldDsp != null) {
            oldDsp.configureFadeOut(fadeMs);
        }
        pendingFadeInMs = fadeMs;
        pendingFadeInSetAtMs = SystemClock.uptimeMillis();
        pendingFadeIn = true;

        startFadeOutWatchdog(oldExo, oldDsp, fadeMs);
        return true;
    }

    private static void triggerOverlap(final Object base, final long fadeMs) {
        Object oldExo = PlaybackBridge.getExoPlayerFromBase(base);
        if (oldExo == null) return;

        synchronized (LOCK) {
            if (triggeredForCurrentItem) return;
            triggeredForCurrentItem = true;
        }
        MAIN.removeCallbacks(MONITOR_TASK);

        cancelFadingOutFast(0L);

        AudioDspProcessor oldDsp = AudioDspProcessor.getLastActiveNormalDsp();
        if (oldDsp == null) oldDsp = activeDsp;
        AudioDspProcessor.clearLastCreatedMarker();

        Object newExo = PlaybackBridge.createNewExoPlayer(base);
        AudioDspProcessor newDsp = AudioDspProcessor.takeLastCreated();

        if (newExo == null || newExo == oldExo) {
            return;
        }

        PlaybackBridge.detachBaseListener(base, oldExo);

        synchronized (LOCK) {
            PLAYER_OVERRIDES.put(base, newExo);
            fadingOutExo = oldExo;
            fadingOutDsp = oldDsp;
            fadingStartMs = SystemClock.uptimeMillis();
            fadingDurationMs = fadeMs;
        }

        if (newDsp != null && newDsp != oldDsp) {
            activeDsp = newDsp;
        }
        if (oldDsp != null) {
            oldDsp.configureFadeOut(fadeMs);
        }
        pendingFadeInMs = fadeMs;
        pendingFadeInSetAtMs = SystemClock.uptimeMillis();
        pendingFadeIn = true;

        startFadeOutWatchdog(oldExo, oldDsp, fadeMs);

        emittingSyntheticEnd = true;
        try {
            PlaybackBridge.emitPlaybackEnded(base);
        } finally {
            emittingSyntheticEnd = false;
        }
    }

    private static void startFadeOutWatchdog(final Object exoToRelease, final AudioDspProcessor oldDsp, final long fadeMs) {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                Object currentFading;
                long elapsed;
                long dur;
                synchronized (LOCK) {
                    currentFading = fadingOutExo;
                    elapsed = SystemClock.uptimeMillis() - fadingStartMs;
                    dur = fadingDurationMs;
                }
                if (currentFading != exoToRelease) return;

                double t = dur > 0 ? Math.min(1.0, (double) elapsed / dur) : 1.0;
                if (oldDsp == null) {
                    float vol = (float) Math.cos(t * (Math.PI * 0.5));
                    try {
                        PlaybackBridge.setExoVolume(exoToRelease, Math.max(0f, vol));
                    } catch (Throwable ignored) {
                    }
                }

                if (elapsed >= dur + 220L) {
                    synchronized (LOCK) {
                        if (fadingOutExo == exoToRelease) {
                            fadingOutExo = null;
                            fadingOutDsp = null;
                            fadingOutTimer = null;
                        }
                    }
                    try {
                        PlaybackBridge.stopAndReleaseExo(exoToRelease);
                    } catch (Throwable ignored) {
                    }
                } else {
                    MAIN.postDelayed(this, 24L);
                }
            }
        };
        synchronized (LOCK) {
            fadingOutTimer = task;
        }
        MAIN.postDelayed(task, 24L);
    }

    private static void cancelFadingOutFast(long fastMs) {
        final Object oldExo;
        final AudioDspProcessor oldDsp;
        final Runnable oldTask;
        synchronized (LOCK) {
            oldExo = fadingOutExo;
            oldDsp = fadingOutDsp;
            oldTask = fadingOutTimer;
            fadingOutExo = null;
            fadingOutDsp = null;
            fadingOutTimer = null;
        }
        if (oldTask != null) {
            MAIN.removeCallbacks(oldTask);
        }
        if (oldExo == null) return;

        if (fastMs <= 0L) {
            try {
                PlaybackBridge.stopAndReleaseExo(oldExo);
            } catch (Throwable ignored) {
            }
            return;
        }

        if (oldDsp != null) {
            oldDsp.configureFadeOut(fastMs);
        }
        MAIN.postDelayed(() -> {
            try {
                PlaybackBridge.stopAndReleaseExo(oldExo);
            } catch (Throwable ignored) {
            }
        }, fastMs + 30L);
    }
}