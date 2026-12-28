package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Dual-ExoPlayer Crossfade & True Gapless Seamless Transition engine:
 * - Preloads the next queue track 7 seconds early into a detached ExoPlayer (STATE_READY) without touching UI/queue.
 * - On handoff: instant 0 ms swap + LUFS carryover + skips redundant setMediaItem/prepare/seek in BaseExoPlayer.g().
 * - Supports independent manual skip crossfade (0..5 s) and end-of-track crossfade (0..15 s).
 */
public final class CrossfadeController {

    private static final long FADE_IN_WAIT_TTL_MS = 2500L;
    private static final long PRELOAD_LEAD_MS = 7000L;
    private static final long SEAMLESS_TRIGGER_LEAD_MS = 65L;
    private static final long SEAMLESS_MICRO_FADE_MS = 50L;
    private static final long HANDOFF_TTL_MS = 3500L;

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Object, Object> PLAYER_OVERRIDES = new WeakHashMap<>();

    private static WeakReference<Object> activeBaseExoRef = new WeakReference<>(null);
    private static WeakReference<Object> activeItemRef = new WeakReference<>(null);
    private static boolean isPlaying;
    private static long previousPosition = -1;
    private static long previousSampleMs;
    private static boolean advancing;
    private static void resetProgress() {
        previousPosition = -1;
        advancing = false;
    }
    private static boolean triggeredForCurrentItem;
    private static boolean emittingSyntheticEnd;

    private static long lastProgressPosMs = -1L;
    private static long lastProgressAtMs;
    private static long lastPauseOrStopAtMs;

    // Pre-buffered next track (detached ExoPlayer warmed to STATE_READY)
    private static Object preloadAttemptedForItem;
    private static Object preppedNextExo;
    private static AudioDspProcessor preppedNextDsp;
    private static Object preppedNextItem;
    private static String preppedNextUrn;
    private static Object preppedForCurrentItem;

    // Active seamless handoff waiting to be consumed by BaseExoPlayer.g(track2)
    private static WeakReference<Object> handoffBaseRef = new WeakReference<>(null);
    private static String handoffUrn;
    private static long handoffAtMs;

    // Outgoing fading deck
    private static Object fadingOutExo;
    private static AudioDspProcessor fadingOutDsp;
    private static Runnable fadingOutTimer;
    private static long fadingStartMs;
    private static long fadingDurationMs;

    private static volatile boolean pendingFadeIn;
    private static volatile long pendingFadeInMs;
    private static volatile boolean pendingCopyLoudness;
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
            pendingCopyLoudness = false;
            return 0L;
        }
        return pendingFadeInMs;
    }

    /**
     * Returns true if BaseExoPlayer.g(track2) should skip redundant setMediaItem/prepare/seek
     * because preppedNextExo is ALREADY playing track2 seamlessly.
     */
    public static boolean consumeSeamlessHandoff(Object baseExoPlayer, Object playbackItem, String urn) {
        boolean matched;
        synchronized (LOCK) {
            boolean fresh = (SystemClock.uptimeMillis() - handoffAtMs) <= HANDOFF_TTL_MS;
            matched = fresh && handoffBaseRef.get() == baseExoPlayer
                    && handoffUrn != null && handoffUrn.equals(urn);
            handoffBaseRef.clear();
            handoffUrn = null;
            handoffAtMs = 0L;
            if (matched) {
                activeBaseExoRef = new WeakReference<>(baseExoPlayer);
                activeItemRef = new WeakReference<>(playbackItem);
                triggeredForCurrentItem = false;
                preloadAttemptedForItem = null;
                isPlaying = true;
                lastProgressPosMs = -1L;
                lastProgressAtMs = 0L;
            }
        }
        if (matched) {
            pendingFadeIn = false;
            pendingCopyLoudness = false;
            scheduleMonitor(180L);
        }
        return matched;
    }

    public static boolean prepareManualCrossfadeIfNeeded(Object baseExoPlayer, Object prevItem, Object newItem) {
        if (baseExoPlayer == null || prevItem == null || newItem == null) return false;
        releasePreppedNext();

        if (pendingFadeIn && (SystemClock.uptimeMillis() - pendingFadeInSetAtMs) <= FADE_IN_WAIT_TTL_MS) {
            return false;
        }

        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        if (s.manualCrossfadeSeconds < 0.05f || s.isAbLoopActive() || AudioProfileStore.isAbBypass()) {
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

        long manualFadeMs = Math.max(50L, Math.min(5000L, Math.round(s.manualCrossfadeSeconds * 1000f)));
        return startManualOverlap(baseExoPlayer, oldExo, manualFadeMs, s.seamlessTransitionEnabled);
    }

    public static void onPlay(Object baseExoPlayer, Object playbackItem) {
        MAIN.removeCallbacks(MONITOR_TASK);
        releasePreppedNext();
        boolean activePending = pendingFadeIn
                && (SystemClock.uptimeMillis() - pendingFadeInSetAtMs) <= FADE_IN_WAIT_TTL_MS;
        if (!activePending) {
            pendingFadeIn = false;
            pendingCopyLoudness = false;
            cancelFadingOutFast(0L);
            AudioDspProcessor.clearFadeInAllExcept(fadingOutDsp);
        }
        synchronized (LOCK) {
            activeBaseExoRef = new WeakReference<>(baseExoPlayer);
            activeItemRef = new WeakReference<>(playbackItem);
            triggeredForCurrentItem = false;
            preloadAttemptedForItem = null;
            isPlaying = true;
            resetProgress();
            lastProgressPosMs = -1L;
            lastProgressAtMs = 0L;
        }
        scheduleMonitor(180L);
    }

    public static void onAfterPlay(Object baseExoPlayer) {
        if (pendingFadeIn) {
            boolean fresh = (SystemClock.uptimeMillis() - pendingFadeInSetAtMs) <= FADE_IN_WAIT_TTL_MS;
            long fadeMs = pendingFadeInMs;
            boolean copyLoudness = pendingCopyLoudness;
            pendingFadeIn = false;
            pendingCopyLoudness = false;
            if (fresh && fadeMs > 0L) {
                AudioDspProcessor.startFadeInOnAllExcept(fadingOutDsp, fadeMs, copyLoudness);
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
        // Progress events can belong to the previous item during queue restoration.
        // Only the current ExoPlayer may drive a synthetic transition.
        if (durMs > 0 && durMs-posMs < 21000L && android.os.Build.VERSION.SDK_INT >= 29 && !MAIN.hasCallbacks(MONITOR_TASK))
            scheduleMonitor(60L);
    }

    public static void onSeek(Object baseExoPlayer) {
        resetProgress();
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
        pendingCopyLoudness = false;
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
            resetProgress();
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
        pendingCopyLoudness = false;
        MAIN.removeCallbacks(MONITOR_TASK);
        releasePreppedNext();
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
            pendingCopyLoudness = false;
            MAIN.removeCallbacks(MONITOR_TASK);
            releasePreppedNext();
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
        MAIN.postDelayed(MONITOR_TASK, Math.max(20L, delayMs));
    }

    private static void checkTrigger() {
        AudioSettingsSnapshot cfg = AudioProfileStore.getActiveSettings();
        if (!cfg.seamlessTransitionEnabled && cfg.crossfadeSeconds <= 0) return;
        Object base;
        synchronized (LOCK) {
            if (!isPlaying || triggeredForCurrentItem) return;
            base = activeBaseExoRef.get();
        }
        if (base == null) return;
        Object exo = PlaybackBridge.getExoPlayerFromBase(base);
        if (exo == null) return;

        if (PlaybackBridge.getExoPlaybackState(exo) != 3) {
            resetProgress();
            scheduleMonitor(250L);
            return;
        }
        long pos = PlaybackBridge.getExoPosition(exo);
        long dur = PlaybackBridge.getExoDuration(exo);
        if (dur <= 0L) {
            Object item = activeItemRef.get();
            if (item != null) dur = PlaybackBridge.extractItemDuration(item);
        }
        long now = SystemClock.uptimeMillis();
        long elapsed = now-previousSampleMs;
        long delta = pos-previousPosition;
        if (previousPosition<0 || delta<=0 || delta>elapsed*5+250 || elapsed>3000) advancing=false;
        else if (delta>0 && elapsed>=15) advancing=true;
        previousPosition=pos;
        previousSampleMs=now;
        if (!advancing || pos<0 || dur<=0 || pos>=dur) {
            scheduleMonitor(150L);
            return;
        }
        checkAt(pos, dur);
    }

    private static void checkAt(long posMs, long durMs) {
        if (AbLoopController.shouldSuppressTrackCrossfade(posMs, durMs)) {
            return;
        }
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        boolean seamless = s.seamlessTransitionEnabled;
        boolean hasAutoCrossfade = s.crossfadeSeconds > 0;
        if (!hasAutoCrossfade && !seamless) return;

        Object base;
        Object item;
        synchronized (LOCK) {
            if (!isPlaying || triggeredForCurrentItem) return;
            base = activeBaseExoRef.get();
            item = activeItemRef.get();
        }
        if (base == null || item == null || durMs <= 0L) return;
        if (PlaybackBridge.isAdItem(item) || PlaybackBridge.hasItemBuiltInFade(item)) return;

        float speed = Math.max(0.25f, s.speed);
        long fadeMs = hasAutoCrossfade ? s.crossfadeSeconds * 1000L : SEAMLESS_MICRO_FADE_MS;
        long triggerLeadMs = hasAutoCrossfade ? fadeMs : SEAMLESS_TRIGGER_LEAD_MS;
        long wallDurationMs = (long) (durMs / speed);
        if (wallDurationMs < Math.max(10_000L, triggerLeadMs + 4_000L)) {
            return;
        }

        long remMediaMs = Math.max(0L, durMs - posMs);
        long remWallMs = (long) (remMediaMs / speed);

        // Preload next track silently ~7s before track end (or fadeMs + 5s for long crossfades).
        if (seamless) {
            long preloadThreshold = Math.max(PRELOAD_LEAD_MS, triggerLeadMs + 5000L);
            if (remWallMs <= preloadThreshold && preloadAttemptedForItem != item) {
                maybeStartPreloadNext(base, item);
            }
        }

        if (remWallMs > triggerLeadMs + 25L) {
            long preloadThreshold = Math.max(PRELOAD_LEAD_MS, triggerLeadMs + 5000L);
            long nextEventMs = (seamless && preloadAttemptedForItem != item)
                    ? (remWallMs - preloadThreshold)
                    : (remWallMs - triggerLeadMs);
            scheduleMonitor(Math.min(1200L, Math.max(20L, nextEventMs - 20L)));
            return;
        }

        if (base!=PlaybackBridge.getActiveBaseExo() || item!=PlaybackBridge.getActivePlaybackItem()
                || !PlaybackBridge.queueMatches(item)) {
            releasePreppedNext();
            return;
        }
        if (!PlaybackBridge.hasNextInQueue()) {
            return;
        }

        if (seamless && performPreppedSeamlessSwap(base, item, fadeMs)) {
            return;
        }

        triggerOverlap(base, fadeMs, seamless);
    }

    private static void maybeStartPreloadNext(final Object base, final Object curItem) {
        final Object nextUrnObj = PlaybackBridge.getNextTrackUrnInQueue();
        if (nextUrnObj == null) return;
        final String nextUrnStr = nextUrnObj.toString();
        final Object sourceInfo = PlaybackBridge.extractItemSourceInfo(curItem);
        if (sourceInfo == null) return;

        preloadAttemptedForItem = curItem;

        new Thread(() -> {
            final Object nextItem = PlaybackBridge.resolvePlaybackItemForUrn(nextUrnObj, sourceInfo);
            if (nextItem == null) return;
            MAIN.post(() -> {
                synchronized (LOCK) {
                    if (activeItemRef.get() != curItem || triggeredForCurrentItem) return;
                }
                Object latestNextUrn = PlaybackBridge.getNextTrackUrnInQueue();
                if (latestNextUrn == null || !nextUrnStr.equals(latestNextUrn.toString())) return;

                releasePreppedNext();
                AudioDspProcessor.clearLastCreatedMarker();
                Object nextExo = PlaybackBridge.createDetachedExoPlayer(base);
                AudioDspProcessor nextDsp = AudioDspProcessor.takeLastCreated();
                if (nextExo == null) return;

                boolean ok;
                try {
                    ok = PlaybackBridge.prepareExoWithPlaybackItem(base, nextExo, nextItem);
                } catch (Throwable ignored) {
                    ok = false;
                }
                if (!ok) {
                    try {
                        PlaybackBridge.stopAndReleaseExo(nextExo);
                    } catch (Throwable ignored) {
                    }
                    return;
                }
                preppedNextExo = nextExo;
                preppedNextDsp = nextDsp;
                preppedNextItem = nextItem;
                preppedNextUrn = nextUrnStr;
                preppedForCurrentItem = curItem;
            });
        }, "morphe-seamless-preload").start();
    }

    private static boolean performPreppedSeamlessSwap(final Object base, final Object curItem, final long fadeMs) {
        if (preppedNextExo == null || preppedForCurrentItem != curItem || preppedNextUrn == null) {
            return false;
        }
        Object currentNextUrn = PlaybackBridge.getNextTrackUrnInQueue();
        if (currentNextUrn == null || !preppedNextUrn.equals(currentNextUrn.toString())) {
            releasePreppedNext();
            return false;
        }
        // Only perform instant 0-ms swap if the preloaded player has already decoded frame 0 (STATE_READY).
        if (PlaybackBridge.getExoPlaybackState(preppedNextExo) != 3) {
            return false;
        }

        Object oldExo = PlaybackBridge.getExoPlayerFromBase(base);
        if (oldExo == null) return false;

        final Object newExo = preppedNextExo;
        final AudioDspProcessor newDsp = preppedNextDsp;
        final String targetUrn = preppedNextUrn;
        preppedNextExo = null;
        preppedNextDsp = null;
        preppedNextItem = null;
        preppedNextUrn = null;
        preppedForCurrentItem = null;

        synchronized (LOCK) {
            if (triggeredForCurrentItem) {
                try { PlaybackBridge.stopAndReleaseExo(newExo); } catch (Throwable ignored) {}
                return false;
            }
            triggeredForCurrentItem = true;
        }
        MAIN.removeCallbacks(MONITOR_TASK);
        cancelFadingOutFast(0L);

        AudioDspProcessor oldDsp = AudioDspProcessor.getLastActiveNormalDsp();
        if (oldDsp == null) oldDsp = activeDsp;

        PlaybackBridge.detachBaseListener(base, oldExo);
        PlaybackBridge.attachBaseListener(base, newExo);
        PlaybackBridge.applySpeedAndPitchToExoNow(newExo);

        if (newDsp != null && oldDsp != null && newDsp != oldDsp) {
            newDsp.copyLoudnessStateFrom(oldDsp);
        }
        if (oldDsp != null) oldDsp.configureFadeOut(fadeMs);
        if (newDsp != null) {
            newDsp.configureFadeIn(fadeMs);
            activeDsp = newDsp;
        }

        synchronized (LOCK) {
            PLAYER_OVERRIDES.put(base, newExo);
            fadingOutExo = oldExo;
            fadingOutDsp = oldDsp;
            fadingStartMs = SystemClock.uptimeMillis();
            fadingDurationMs = fadeMs;
            handoffBaseRef = new WeakReference<>(base);
            handoffUrn = targetUrn;
            handoffAtMs = SystemClock.uptimeMillis();
        }

        // Instant 0-ms start of pre-buffered track 2 before notifying SoundCloud to advance UI/queue.
        PlaybackBridge.setExoPlayWhenReady(newExo, true);
        startFadeOutWatchdog(oldExo, oldDsp, fadeMs);

        emittingSyntheticEnd = true;
        try {
            PlaybackBridge.emitPlaybackEnded(base);
        } finally {
            emittingSyntheticEnd = false;
        }
        return true;
    }

    private static boolean startManualOverlap(
            final Object base, final Object oldExo, final long fadeMs, final boolean copyLoudness
    ) {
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
        pendingCopyLoudness = copyLoudness;
        pendingFadeInSetAtMs = SystemClock.uptimeMillis();
        pendingFadeIn = true;

        startFadeOutWatchdog(oldExo, oldDsp, fadeMs);
        return true;
    }

    private static void triggerOverlap(final Object base, final long fadeMs, final boolean copyLoudness) {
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
        pendingCopyLoudness = copyLoudness;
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

    private static void releasePreppedNext() {
        Object old = preppedNextExo;
        preppedNextExo = null;
        preppedNextDsp = null;
        preppedNextItem = null;
        preppedNextUrn = null;
        preppedForCurrentItem = null;
        if (old != null) {
            try {
                PlaybackBridge.stopAndReleaseExo(old);
            } catch (Throwable ignored) {
            }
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