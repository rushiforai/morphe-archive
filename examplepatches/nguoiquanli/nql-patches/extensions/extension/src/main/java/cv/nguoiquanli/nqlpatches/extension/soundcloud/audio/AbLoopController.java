package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Seamless A-B Loop engine with pre-buffered dual-ExoPlayer equal-power crossfade,
 * loudness state handoff, strict seek clamping in A-B Only mode, and waveform sync.
 */
public final class AbLoopController {

    public interface UiListener {
        void onAbLoopChanged(AudioSettingsSnapshot snapshot, long durationMs);
    }

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Object, Object> PLAYER_OVERRIDES = new WeakHashMap<>();
    private static final List<UiListener> UI_LISTENERS = new ArrayList<>();

    private static final long PREPREPARE_LEAD_MS = 2800L;
    private static final long MICRO_FADE_MS = 12L;

    private static WeakReference<Object> activeBaseExoRef = new WeakReference<>(null);
    private static WeakReference<Object> activeItemRef = new WeakReference<>(null);

    private static volatile boolean isPlaying;
    private static volatile long trackDurationMs;
    private static volatile long lastPosMs;
    private static volatile long lastPosAtMs;

    private static volatile int completedPasses;
    private static volatile boolean skippedInCurrentPlay;
    private static volatile boolean swapping;

    // Pre-buffered second ExoPlayer positioned at point A
    private static Object preppedExo;
    private static AudioDspProcessor preppedDsp;
    private static long preppedForAMs = -1L;
    private static Object preppedForItem;

    // Outgoing fading ExoPlayer
    private static Object fadingOutExo;
    private static AudioDspProcessor fadingOutDsp;
    private static Runnable fadingWatchdog;
    private static long fadingStartMs;
    private static long fadingDurationMs;

    private static final Runnable MONITOR_TASK = AbLoopController::monitorTick;

    private AbLoopController() {
    }

    // ------------------------------------------------------------ UI observers

    public static void addUiListener(UiListener l) {
        if (l == null) return;
        synchronized (UI_LISTENERS) {
            if (!UI_LISTENERS.contains(l)) UI_LISTENERS.add(l);
        }
    }

    public static void removeUiListener(UiListener l) {
        synchronized (UI_LISTENERS) {
            UI_LISTENERS.remove(l);
        }
    }

    private static void notifyUi() {
        final AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        final long dur = trackDurationMs;
        MAIN.post(() -> {
            List<UiListener> copy;
            synchronized (UI_LISTENERS) {
                copy = new ArrayList<>(UI_LISTENERS);
            }
            for (UiListener l : copy) {
                l.onAbLoopChanged(s, dur);
            }
            AbLoopWaveformOverlay.refreshAll();
        });
    }

    // ------------------------------------------------------------ Public getters for UI / Overlay / Crossfade

    public static Object getExoPlayerOverride(Object baseExoPlayer) {
        if (baseExoPlayer == null) return null;
        synchronized (LOCK) {
            return PLAYER_OVERRIDES.get(baseExoPlayer);
        }
    }

  /** Transfers ownership of an overridden ExoPlayer to CrossfadeController without releasing it. */
    static Object detachOverrideWithoutRelease(Object baseExoPlayer) {
        if (baseExoPlayer == null) return null;
        synchronized (LOCK) {
            return PLAYER_OVERRIDES.remove(baseExoPlayer);
        }
    }

    public static long getDurationMs() {
        return trackDurationMs;
    }

    public static boolean isLoopOnlyGrayMaskActive() {
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        return s.isAbLoopActive() && s.abLoopOnly && trackDurationMs > 0L;
    }

    public static boolean shouldSuppressTrackCrossfade(long posMs, long durMs) {
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        if (!s.isAbLoopActive()) return false;
        if (s.abLoopOnly) return true;
        if (s.abPasses == AudioSettingsSnapshot.AB_PASSES_INFINITE && posMs <= s.abPointBMs + 1000L) {
            return true;
        }
        return s.abPasses > 0 && completedPasses < s.abPasses && posMs <= s.abPointBMs + 500L;
    }

    // ------------------------------------------------------------ Mutations (UI + Waveform)

    public static void setPointA(long rawMs) {
        long ms = clampToDuration(rawMs);
        AudioSettingsSnapshot cur = AudioProfileStore.getActiveSettings();
        AudioSettingsSnapshot.Builder b = cur.toBuilder();
        b.abPointAMs = ms;
        if (b.abPointBMs >= 0L && b.abPointBMs < b.abPointAMs) {
            long tmp = b.abPointAMs;
            b.abPointAMs = b.abPointBMs;
            b.abPointBMs = tmp;
        }
        if (b.abPointAMs >= 0L && b.abPointBMs > b.abPointAMs) {
            b.abLoopEnabled = true;
        }
        applySettingsChange(b.build(), true);
    }

    public static void setPointB(long rawMs) {
        long ms = clampToDuration(rawMs);
        AudioSettingsSnapshot cur = AudioProfileStore.getActiveSettings();
        AudioSettingsSnapshot.Builder b = cur.toBuilder();
        b.abPointBMs = ms;
        if (b.abPointAMs >= 0L && b.abPointBMs < b.abPointAMs) {
            long tmp = b.abPointAMs;
            b.abPointAMs = b.abPointBMs;
            b.abPointBMs = tmp;
        }
        if (b.abPointAMs >= 0L && b.abPointBMs > b.abPointAMs) {
            b.abLoopEnabled = true;
        }
        applySettingsChange(b.build(), true);
    }

    public static void setPoints(long rawAMs, long rawBMs) {
        long a = clampToDuration(rawAMs);
        long bVal = clampToDuration(rawBMs);
        if (bVal < a) {
            long t = a;
            a = bVal;
            bVal = t;
        }
        AudioSettingsSnapshot cur = AudioProfileStore.getActiveSettings();
        AudioSettingsSnapshot.Builder b = cur.toBuilder();
        b.abPointAMs = a;
        b.abPointBMs = bVal;
        if (bVal > a) {
            b.abLoopEnabled = true;
        }
        applySettingsChange(b.build(), true);
    }

    public static void clearPointA() {
        AudioSettingsSnapshot.Builder b = AudioProfileStore.getActiveSettings().toBuilder();
        b.abPointAMs = -1L;
        b.abLoopEnabled = false;
        applySettingsChange(b.build(), true);
    }

    public static void clearPointB() {
        AudioSettingsSnapshot.Builder b = AudioProfileStore.getActiveSettings().toBuilder();
        b.abPointBMs = -1L;
        b.abLoopEnabled = false;
        applySettingsChange(b.build(), true);
    }

    public static void setEnabled(boolean enabled) {
        AudioSettingsSnapshot.Builder b = AudioProfileStore.getActiveSettings().toBuilder();
        b.abLoopEnabled = enabled;
        applySettingsChange(b.build(), true);
    }

    public static void setLoopOnly(boolean loopOnly) {
        AudioSettingsSnapshot.Builder b = AudioProfileStore.getActiveSettings().toBuilder();
        b.abLoopOnly = loopOnly;
        if (loopOnly && b.abPasses == AudioSettingsSnapshot.AB_PASSES_SKIP) {
            b.abPasses = 1;
        }
        applySettingsChange(b.build(), true);
    }

    public static void setCrossfadeSec(float sec) {
        AudioSettingsSnapshot.Builder b = AudioProfileStore.getActiveSettings().toBuilder();
        b.abCrossfadeSec = sec;
        applySettingsChange(b.build(), false);
    }

    public static void setPasses(int passes) {
        AudioSettingsSnapshot.Builder b = AudioProfileStore.getActiveSettings().toBuilder();
        b.abPasses = passes;
        applySettingsChange(b.build(), true);
    }

    private static void applySettingsChange(AudioSettingsSnapshot next, boolean resetCounters) {
        AudioSettingsSnapshot prev = AudioProfileStore.getActiveSettings();
        boolean aChanged = prev.abPointAMs != next.abPointAMs;
        if (aChanged || !next.isAbLoopActive()) {
            releasePreppedExo();
        }
        if (resetCounters) {
            completedPasses = 0;
            skippedInCurrentPlay = false;
        }
        AudioProfileStore.updateLiveSettings(next, false);
        notifyUi();
        if (isPlaying && next.isAbLoopActive()) {
            scheduleMonitor(30L);
        } else {
            MAIN.removeCallbacks(MONITOR_TASK);
            if (!next.isAbLoopActive()) {
                releaseFadingOutNow();
            }
        }
    }

    // ------------------------------------------------------------ Playback hooks

    public static void onPlay(Object baseExoPlayer, Object playbackItem) {
        MAIN.removeCallbacks(MONITOR_TASK);
        releasePreppedExo();
        releaseFadingOutNow();
        long dur = playbackItem != null ? PlaybackBridge.extractItemDuration(playbackItem) : 0L;
        synchronized (LOCK) {
            activeBaseExoRef = new WeakReference<>(baseExoPlayer);
            activeItemRef = new WeakReference<>(playbackItem);
            if (dur > 0L) trackDurationMs = dur;
            completedPasses = 0;
            skippedInCurrentPlay = false;
            lastPosMs = 0L;
            lastPosAtMs = SystemClock.uptimeMillis();
            isPlaying = true;
        }
        notifyUi();
        scheduleMonitor(100L);
    }

    public static void onTrackDurationKnown(long durMs) {
        if (durMs > 0L && Math.abs(durMs - trackDurationMs) > 250L) {
            trackDurationMs = durMs;
            notifyUi();
        }
    }

    public static void onSettingsChanged(AudioSettingsSnapshot s) {
        if (s == null || !s.isAbLoopActive()) {
            MAIN.removeCallbacks(MONITOR_TASK);
            releasePreppedExo();
        } else if (isPlaying) {
            scheduleMonitor(40L);
        }
        notifyUi();
    }

    public static void onStateChanged(Object baseExoPlayer, boolean playWhenReady, int state) {
        if (swapping) return;
        synchronized (LOCK) {
            Object cur = activeBaseExoRef.get();
            if (cur != null && cur != baseExoPlayer) return;
            activeBaseExoRef = new WeakReference<>(baseExoPlayer);
            isPlaying = playWhenReady && state == 3;
        }
        if (playWhenReady && state == 3) {
            scheduleMonitor(60L);
        } else {
            MAIN.removeCallbacks(MONITOR_TASK);
            if (state == 4 || state == 1) {
                releaseFadingOutNow();
            }
        }
    }

    public static void onProgress(long posMs, long durMs) {
        if (swapping) return;
        if (durMs > 0L) trackDurationMs = durMs;
        lastPosMs = posMs;
        lastPosAtMs = SystemClock.uptimeMillis();
        if (isPlaying && AudioProfileStore.getActiveSettings().isAbLoopActive()) {
            checkLoopAt(posMs);
        }
    }

    /** Clamps manual seek targets strictly inside [A, B - 80ms] when A-B Only mode is active. */
    public static long clampAndNotifySeek(Object baseExoPlayer, long targetPosMs) {
        synchronized (LOCK) {
            Object cur = activeBaseExoRef.get();
            if (cur != null && cur != baseExoPlayer) return targetPosMs;
        }
        releaseFadingOutNow();
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        if (!s.isAbLoopActive()) {
            scheduleMonitor(60L);
            return targetPosMs;
        }
        if (s.abLoopOnly) {
            long minPos = s.abPointAMs;
            long maxPos = Math.max(minPos, s.abPointBMs - 80L);
            long clamped = Math.max(minPos, Math.min(maxPos, targetPosMs));
            completedPasses = 0;
            scheduleMonitor(60L);
            return clamped;
        }
        if (targetPosMs < s.abPointAMs) {
            completedPasses = 0;
            skippedInCurrentPlay = false;
        }
        scheduleMonitor(60L);
        return targetPosMs;
    }

    public static void onPause(Object baseExoPlayer) {
        synchronized (LOCK) {
            Object cur = activeBaseExoRef.get();
            if (cur != null && cur != baseExoPlayer) return;
            isPlaying = false;
        }
        MAIN.removeCallbacks(MONITOR_TASK);
        releaseFadingOutNow();
    }

    public static void onResume(Object baseExoPlayer) {
        synchronized (LOCK) {
            Object cur = activeBaseExoRef.get();
            if (cur != null && cur != baseExoPlayer) return;
            activeBaseExoRef = new WeakReference<>(baseExoPlayer);
            isPlaying = true;
        }
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        if (s.isAbLoopActive()) {
            scheduleMonitor(50L);
        }
    }

    public static void onStop(Object baseExoPlayer) {
        synchronized (LOCK) {
            Object cur = activeBaseExoRef.get();
            if (cur != null && cur != baseExoPlayer) return;
            isPlaying = false;
        }
        MAIN.removeCallbacks(MONITOR_TASK);
        releaseFadingOutNow();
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
            MAIN.removeCallbacks(MONITOR_TASK);
            releasePreppedExo();
            releaseFadingOutNow();
        }
        if (override != null) {
            try {
                PlaybackBridge.stopAndReleaseExo(override);
            } catch (Throwable ignored) {
            }
        }
    }

    // ------------------------------------------------------------ Core Loop Timing & Pre-Buffered Swap

    private static void scheduleMonitor(long delayMs) {
        MAIN.removeCallbacks(MONITOR_TASK);
        MAIN.postDelayed(MONITOR_TASK, Math.max(16L, delayMs));
    }

    private static void monitorTick() {
        if (!isPlaying || swapping) return;
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        if (!s.isAbLoopActive()) return;

        Object base = activeBaseExoRef.get();
        if (base == null) return;
        Object exo = PlaybackBridge.getExoPlayerFromBase(base);
        if (exo == null) return;

        long dur = PlaybackBridge.getExoDuration(exo);
        if (dur > 0L && Math.abs(dur - trackDurationMs) > 250L) {
            trackDurationMs = dur;
            notifyUi();
        }
        long pos = PlaybackBridge.getExoPosition(exo);
        lastPosMs = pos;
        lastPosAtMs = SystemClock.uptimeMillis();
        checkLoopAt(pos);
    }

    private static void checkLoopAt(long posMs) {
        if (!isPlaying || swapping) return;
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        if (!s.isAbLoopActive()) return;

        long a = s.abPointAMs;
        long b = s.abPointBMs;
        long loopLen = b - a;
        if (loopLen < 80L) return;

        float speed = Math.max(0.25f, s.speed);

        // 1. Whole-track Skip mode (passes == 0): jump [A..B] once when playhead enters A.
        if (!s.abLoopOnly && s.abPasses == AudioSettingsSnapshot.AB_PASSES_SKIP) {
            if (!skippedInCurrentPlay && posMs >= a - 30L && posMs < b - 40L) {
                skippedInCurrentPlay = true;
                performDirectSeek(b);
                return;
            }
            if (!skippedInCurrentPlay && posMs < a) {
                long remWall = (long) ((a - posMs) / speed);
                scheduleMonitor(Math.min(500L, Math.max(18L, remWall - 25L)));
            }
            return;
        }

        // 2. A-B Only mode: snap back inside [A, B] if playhead is outside.
        if (s.abLoopOnly && (posMs < a - 60L || posMs > b + 150L)) {
            performDirectSeek(a);
            return;
        }

        // 3. Determine whether another pass is required after the current one hits B.
        boolean infinite = (s.abPasses == AudioSettingsSnapshot.AB_PASSES_INFINITE);
        boolean shouldLoopAgain = infinite || (completedPasses + 1 < s.abPasses);
        if (!shouldLoopAgain) {
            if (s.abLoopOnly) {
                long remWall = (long) (Math.max(0L, b - posMs) / speed);
                if (posMs >= b - 35L) {
                    completedPasses = 0;
                    Object base = activeBaseExoRef.get();
                    if (base != null) {
                        Object exo = PlaybackBridge.getExoPlayerFromBase(base);
                        if (exo != null) {
                            isPlaying = false;
                            PlaybackBridge.setExoPlayWhenReady(exo, false);
                            performDirectSeek(a);
                        }
                    }
                    return;
                }
                scheduleMonitor(Math.min(400L, Math.max(18L, remWall - 20L)));
            }
            return;
        }

        // 4. Equal-power crossfade clamped to <= 45% of loop length.
        long requestedFadeWallMs = Math.round(s.abCrossfadeSec * 1000f);
        long maxFadeWallMs = (long) ((loopLen * 0.45) / speed);
        long fadeWallMs = requestedFadeWallMs > 0L
                ? Math.min(requestedFadeWallMs, Math.max(0L, maxFadeWallMs))
                : 0L;
        long triggerOffsetMediaMs = fadeWallMs > 0L ? Math.round(fadeWallMs * speed) : 0L;
        long triggerMediaMs = Math.max(a + 20L, b - triggerOffsetMediaMs);

        long remMediaMs = triggerMediaMs - posMs;
        long remWallMs = (long) (remMediaMs / speed);

        if (remWallMs <= PREPREPARE_LEAD_MS && posMs >= a - 100L && posMs < b) {
            ensurePreppedAtA(a);
        }

        if (remMediaMs <= 28L && posMs >= a) {
            completedPasses++;
            long actualFadeMs = fadeWallMs > 0L ? fadeWallMs : MICRO_FADE_MS;
            if (!performSeamlessSwapToPrepped(a, actualFadeMs)) {
                performDirectSeek(a);
            }
            scheduleMonitor(Math.max(80L, (long) (Math.min(400L, loopLen * 0.25) / speed)));
            return;
        }

        if (posMs > b + 450L && !s.abLoopOnly) {
            return;
        }

        long nextDelay = remWallMs > 500L ? Math.min(500L, remWallMs - 300L) : Math.max(16L, remWallMs - 12L);
        scheduleMonitor(nextDelay);
    }

    private static void ensurePreppedAtA(long pointAMs) {
        Object base = activeBaseExoRef.get();
        Object item = activeItemRef.get();
        if (base == null || item == null) return;
        if (preppedExo != null && preppedForAMs == pointAMs && preppedForItem == item) {
            return;
        }
        releasePreppedExo();

        Object oldExo = PlaybackBridge.getExoPlayerFromBase(base);
        if (oldExo == null) return;
        Object mediaItem = PlaybackBridge.getCurrentMediaItem(oldExo);
        if (mediaItem == null) return;

        AudioDspProcessor.clearLastCreatedMarker();
        Object nextExo = PlaybackBridge.createDetachedExoPlayer(base);
        AudioDspProcessor nextDsp = AudioDspProcessor.takeLastCreated();
        if (nextExo == null || nextExo == oldExo) return;

        boolean ok = PlaybackBridge.prepareExoAt(nextExo, mediaItem, pointAMs, false);
        if (!ok) {
            try {
                PlaybackBridge.stopAndReleaseExo(nextExo);
            } catch (Throwable ignored) {
            }
            return;
        }
        preppedExo = nextExo;
        preppedDsp = nextDsp;
        preppedForAMs = pointAMs;
        preppedForItem = item;
    }

    private static boolean performSeamlessSwapToPrepped(long pointAMs, long fadeWallMs) {
        Object base = activeBaseExoRef.get();
        Object item = activeItemRef.get();
        if (base == null || item == null) return false;
        Object oldExo = PlaybackBridge.getExoPlayerFromBase(base);
        if (oldExo == null) return false;

        if (preppedExo == null || preppedForAMs != pointAMs || preppedForItem != item) {
            return false;
        }
        // Only swap seamlessly if pre-buffered player is truly STATE_READY (3),
        // otherwise fall back to direct seek so waveform/position never flash back to 0:00.
        if (PlaybackBridge.getExoPlaybackState(preppedExo) != 3) {
            return false;
        }
        long newPos = PlaybackBridge.getExoPosition(preppedExo);
        if (Math.abs(newPos - pointAMs) > 1500L) {
            return false;
        }

        final Object newExo = preppedExo;
        final AudioDspProcessor newDsp = preppedDsp;
        preppedExo = null;
        preppedDsp = null;
        preppedForAMs = -1L;
        preppedForItem = null;

        AudioDspProcessor oldDsp = AudioDspProcessor.getLastActiveNormalDsp();

        releaseFadingOutNow();
        swapping = true;
        try {
            if (newDsp != null && oldDsp != null && newDsp != oldDsp) {
                newDsp.copyLoudnessStateFrom(oldDsp);
            }
            if (oldDsp != null) {
                oldDsp.configureFadeOut(fadeWallMs);
            }
            if (newDsp != null) {
                newDsp.configureFadeIn(fadeWallMs);
            }

            PlaybackBridge.detachBaseListener(base, oldExo);
            PlaybackBridge.attachBaseListener(base, newExo);
            PlaybackBridge.applySpeedAndPitchToExoNow(newExo);

            synchronized (LOCK) {
                PLAYER_OVERRIDES.put(base, newExo);
                fadingOutExo = oldExo;
                fadingOutDsp = oldDsp;
                fadingStartMs = SystemClock.uptimeMillis();
                fadingDurationMs = fadeWallMs;
            }

            PlaybackBridge.setExoPlayWhenReady(newExo, true);
            // Immediately notify SoundCloud's ProgressController / WaveformViewController of the jump to A.
            PlaybackBridge.emitPlayerReady(base);
            AbLoopWaveformOverlay.notifyLoopJumpedTo(pointAMs);
            startFadeOutWatchdog(oldExo, oldDsp, fadeWallMs);
            return true;
        } finally {
            swapping = false;
        }
    }

    private static void performDirectSeek(long targetMs) {
        Object base = activeBaseExoRef.get();
        if (base == null) return;
        Object exo = PlaybackBridge.getExoPlayerFromBase(base);
        if (exo == null) return;
        PlaybackBridge.seekExo(exo, Math.max(0L, targetMs));
        PlaybackBridge.emitPlayerReady(base);
        AbLoopWaveformOverlay.notifyLoopJumpedTo(Math.max(0L, targetMs));
    }

    private static void startFadeOutWatchdog(final Object exoToRelease, final AudioDspProcessor oldDsp, final long fadeMs) {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                Object cur;
                long elapsed;
                long dur;
                synchronized (LOCK) {
                    cur = fadingOutExo;
                    elapsed = SystemClock.uptimeMillis() - fadingStartMs;
                    dur = fadingDurationMs;
                }
                if (cur != exoToRelease) return;

                double t = dur > 0 ? Math.min(1.0, (double) elapsed / dur) : 1.0;
                if (oldDsp == null) {
                    float vol = (float) Math.cos(t * (Math.PI * 0.5));
                    try {
                        PlaybackBridge.setExoVolume(exoToRelease, Math.max(0f, vol));
                    } catch (Throwable ignored) {
                    }
                }
                if (elapsed >= dur + 160L) {
                    synchronized (LOCK) {
                        if (fadingOutExo == exoToRelease) {
                            fadingOutExo = null;
                            fadingOutDsp = null;
                            fadingWatchdog = null;
                        }
                    }
                    try {
                        PlaybackBridge.stopAndReleaseExo(exoToRelease);
                    } catch (Throwable ignored) {
                    }
                } else {
                    MAIN.postDelayed(this, 20L);
                }
            }
        };
        synchronized (LOCK) {
            fadingWatchdog = task;
        }
        MAIN.postDelayed(task, 20L);
    }

    private static void releasePreppedExo() {
        Object old = preppedExo;
        preppedExo = null;
        preppedDsp = null;
        preppedForAMs = -1L;
        preppedForItem = null;
        if (old != null) {
            try {
                PlaybackBridge.stopAndReleaseExo(old);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void releaseFadingOutNow() {
        final Object oldExo;
        final Runnable oldTask;
        synchronized (LOCK) {
            oldExo = fadingOutExo;
            oldTask = fadingWatchdog;
            fadingOutExo = null;
            fadingOutDsp = null;
            fadingWatchdog = null;
        }
        if (oldTask != null) MAIN.removeCallbacks(oldTask);
        if (oldExo != null) {
            try {
                PlaybackBridge.stopAndReleaseExo(oldExo);
            } catch (Throwable ignored) {
            }
        }
    }

    private static long clampToDuration(long ms) {
        long clamped = Math.max(0L, ms);
        long d = trackDurationMs;
        return d > 0L ? Math.min(d, clamped) : clamped;
    }
}