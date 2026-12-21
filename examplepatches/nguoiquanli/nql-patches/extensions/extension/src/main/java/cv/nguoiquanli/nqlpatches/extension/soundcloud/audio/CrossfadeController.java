package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * True overlapping Dual-ExoPlayer Crossfade controller.
 *
 * Track A keeps playing and fading out smoothly via cos(t * pi/2) on its detached ExoPlayer
 * while Track B starts on a fresh ExoPlayer and fades in parallel via sin(t * pi/2).
 */
public final class CrossfadeController {

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Object, Object> PLAYER_OVERRIDES = new WeakHashMap<>();

    private static WeakReference<Object> activeBaseExoRef = new WeakReference<>(null);
    private static WeakReference<Object> activeItemRef = new WeakReference<>(null);
    private static boolean isPlaying;
    private static boolean triggeredForCurrentItem;
    private static boolean emittingSyntheticEnd;

    private static Object fadingOutExo;
    private static AudioDspProcessor fadingOutDsp;
    private static Runnable fadingOutTimer;
    private static long fadingStartMs;
    private static long fadingDurationMs;

    private static volatile boolean pendingFadeIn;
    private static volatile long pendingFadeInMs;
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

    public static void onPlay(Object baseExoPlayer, Object playbackItem) {
        MAIN.removeCallbacks(MONITOR_TASK);
        // If user manually switched tracks while an overlap was running, smoothly duck the old track
        if (!pendingFadeIn) {
            cancelFadingOutFast(180L);
        }
        synchronized (LOCK) {
            activeBaseExoRef = new WeakReference<>(baseExoPlayer);
            activeItemRef = new WeakReference<>(playbackItem);
            triggeredForCurrentItem = false;
            isPlaying = true;
        }
        scheduleMonitor(180L);
    }

    public static void onAfterPlay(Object baseExoPlayer) {
        if (pendingFadeIn) {
            pendingFadeIn = false;
            long fadeMs = pendingFadeInMs;
            if (fadeMs > 0L) {
                AudioDspProcessor.startFadeInOnAllExcept(fadingOutDsp, fadeMs);
            }
        }
    }

    public static void onStateChanged(Object baseExoPlayer, boolean playWhenReady, int state) {
        // Ignore the synthetic STATE_ENDED we emitted ourselves to start Track B!
        if (emittingSyntheticEnd) return;

        synchronized (LOCK) {
            if (activeBaseExoRef.get() == baseExoPlayer || activeBaseExoRef.get() == null) {
                activeBaseExoRef = new WeakReference<>(baseExoPlayer);
                isPlaying = playWhenReady && state == 3;
            }
        }
        if (playWhenReady && state == 3) {
            scheduleMonitor(120L);
        } else {
            MAIN.removeCallbacks(MONITOR_TASK);
            if (state == 4 || state == 1) {
                cancelFadingOutFast(120L);
            }
        }
    }

    public static void onProgress(long posMs, long durMs) {
        if (isPlaying) {
            checkAt(posMs, durMs);
        }
    }

    public static void onSeek() {
        cancelFadingOutFast(100L);
        synchronized (LOCK) {
            triggeredForCurrentItem = false;
        }
        scheduleMonitor(220L);
    }

    public static void onPause() {
        synchronized (LOCK) {
            isPlaying = false;
        }
        MAIN.removeCallbacks(MONITOR_TASK);
        cancelFadingOutFast(140L);
    }

    public static void onResume() {
        synchronized (LOCK) {
            isPlaying = true;
        }
        scheduleMonitor(120L);
    }

    public static void onStop(Object baseExoPlayer) {
        synchronized (LOCK) {
            if (activeBaseExoRef.get() == baseExoPlayer) {
                isPlaying = false;
            }
        }
        MAIN.removeCallbacks(MONITOR_TASK);
    }

    public static void onDestroy(Object baseExoPlayer) {
        MAIN.removeCallbacks(MONITOR_TASK);
        Object override;
        synchronized (LOCK) {
            override = PLAYER_OVERRIDES.remove(baseExoPlayer);
            if (activeBaseExoRef.get() == baseExoPlayer) {
                activeBaseExoRef.clear();
                activeItemRef.clear();
                isPlaying = false;
            }
        }
        if (override != null) {
            try {
                PlaybackBridge.stopAndReleaseExo(override);
            } catch (Throwable ignored) {
            }
        }
        cancelFadingOutFast(0L);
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

    private static void triggerOverlap(final Object base, final long fadeMs) {
        Object oldExo = PlaybackBridge.getExoPlayerFromBase(base);
        if (oldExo == null) return;

        synchronized (LOCK) {
            if (triggeredForCurrentItem) return;
            triggeredForCurrentItem = true;
        }
        MAIN.removeCallbacks(MONITOR_TASK);

        cancelFadingOutFast(0L);

        AudioDspProcessor oldDsp = activeDsp;
        AudioDspProcessor.clearLastCreatedMarker();

        Object newExo = PlaybackBridge.createNewExoPlayer(base);
        AudioDspProcessor newDsp = AudioDspProcessor.takeLastCreated();

        if (newExo == null || newExo == oldExo || newDsp == null || newDsp == oldDsp) {
            if (newExo != null && newExo != oldExo) {
                try {
                    PlaybackBridge.stopAndReleaseExo(newExo);
                } catch (Throwable ignored) {
                }
            }
            return;
        }

        PlaybackBridge.detachBaseListener(base, oldExo);

        synchronized (LOCK) {
            PLAYER_OVERRIDES.put(base, newExo);
            fadingOutExo = oldExo;
            fadingOutDsp = oldDsp;
            fadingStartMs = android.os.SystemClock.uptimeMillis();
            fadingDurationMs = fadeMs;
        }

        activeDsp = newDsp;
        if (oldDsp != null) {
            oldDsp.configureFadeOut(fadeMs);
        }
        pendingFadeIn = true;
        pendingFadeInMs = fadeMs;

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
                    elapsed = android.os.SystemClock.uptimeMillis() - fadingStartMs;
                    dur = fadingDurationMs;
                }
                if (currentFading != exoToRelease) return;

                double t = dur > 0 ? Math.min(1.0, (double) elapsed / dur) : 1.0;
                // Only apply ExoPlayer volume ramp if DSP fade-out isn't handling it (avoids cos^2 dip)
                if (oldDsp == null) {
                    float vol = (float) Math.cos(t * (Math.PI * 0.5));
                    try {
                        PlaybackBridge.setExoVolume(exoToRelease, Math.max(0f, vol));
                    } catch (Throwable ignored) {
                    }
                }

                // Wait extra ~220ms after 0.0 so kernel AudioTrack tail drains cleanly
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