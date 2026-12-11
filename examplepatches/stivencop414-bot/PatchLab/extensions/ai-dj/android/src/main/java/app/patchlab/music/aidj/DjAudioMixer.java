package app.patchlab.music.aidj;

import android.media.AudioTrack;
import android.media.MediaPlayer;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;

/**
 * Studio-grade dual-bus software audio mixer for YouTube Music.
 * Covers BOTH streaming Media3/ExoPlayer AudioTracks AND local MediaPlayer playback without
 * touching Android's global system volume, pausing playback, or capturing protected audio.
 *
 * Key upgrades:
 * - Dual independent gain buses (speechMultiplier * transitionMultiplier): allows the DJ voice
 *   to duck smoothly RIGHT ACROSS a track fade-out -> skip -> fade-in transition without fighting.
 * - Perceptual dB/cosine fade curves (15ms steps): loudness drops and returns evenly to human ears.
 * - Attack / Hold / Release sidechain envelope: eliminates choppy syllable-to-syllable pumping
 *   by holding steadily through natural word pauses (340ms hold) and gently breathing only on real pauses.
 * - Automatic watchdogs guaranteeing volume restoration to 1.0f on finish, cancel, error, or disable.
 */
public final class DjAudioMixer {
    private static final int RAMP_STEP_MS = 15;
    private static final float DB_FLOOR = -32.0f;
    private static final float GAIN_FLOOR = 0.025f;
    private static final long SIDECHAIN_HOLD_MS = 340L;
    private static final float VOCAL_ACTIVE_THRESHOLD = 0.08f;

    private static final class TrackedAudio {
        final WeakReference<AudioTrack> ref;
        volatile float baseVolume = 1.0f;

        TrackedAudio(AudioTrack track, float baseVolume) {
            this.ref = new WeakReference<>(track);
            this.baseVolume = clamp(baseVolume, 0.0f, 1.0f);
        }
    }

    private static final class TrackedMediaPlayer {
        final WeakReference<MediaPlayer> ref;
        volatile float baseLeft = 1.0f;
        volatile float baseRight = 1.0f;

        TrackedMediaPlayer(MediaPlayer mp, float left, float right) {
            this.ref = new WeakReference<>(mp);
            this.baseLeft = clamp(left, 0.0f, 1.0f);
            this.baseRight = clamp(right, 0.0f, 1.0f);
        }
    }

    private final CopyOnWriteArrayList<TrackedAudio> musicTracks = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<TrackedMediaPlayer> mediaPlayers = new CopyOnWriteArrayList<>();
    private final Object speechRampLock = new Object();
    private final Object transitionRampLock = new Object();

    private volatile float speechMultiplier = 1.0f;
    private volatile float transitionMultiplier = 1.0f;
    private volatile long duckStartedMs = 0L;
    private volatile long transitionFadeStartedMs = 0L;
    private volatile long lastVocalActiveMs = 0L;

    public float getCurrentMultiplier() {
        return clamp(speechMultiplier * transitionMultiplier, 0.0f, 1.0f);
    }

    public float getSpeechMultiplier() {
        return speechMultiplier;
    }

    public float getTransitionMultiplier() {
        return transitionMultiplier;
    }

    public boolean isDucking() {
        return getCurrentMultiplier() < 0.98f;
    }

    public int getActiveTrackCount() {
        pruneDeadRefs();
        return musicTracks.size() + mediaPlayers.size();
    }

    public void registerMusicTrack(AudioTrack track) {
        if (track == null || DjAudioEngine.isOwnAudioTrack(track)) return;
        pruneDeadRefs();
        float mult = getCurrentMultiplier();
        for (TrackedAudio tm : musicTracks) {
            if (tm.ref.get() == track) {
                if (mult < 0.999f) {
                    applyTrackGainSafely(track, tm.baseVolume * mult);
                }
                return;
            }
        }
        TrackedAudio added = new TrackedAudio(track, 1.0f);
        musicTracks.add(added);
        if (mult < 0.999f) {
            applyTrackGainSafely(track, added.baseVolume * mult);
        }
    }

    public void registerMediaPlayer(MediaPlayer mp) {
        if (mp == null) return;
        pruneDeadRefs();
        float mult = getCurrentMultiplier();
        for (TrackedMediaPlayer tm : mediaPlayers) {
            if (tm.ref.get() == mp) {
                if (mult < 0.999f) {
                    applyPlayerGainSafely(mp, tm.baseLeft * mult, tm.baseRight * mult);
                }
                return;
            }
        }
        TrackedMediaPlayer added = new TrackedMediaPlayer(mp, 1.0f, 1.0f);
        mediaPlayers.add(added);
        if (mult < 0.999f) {
            applyPlayerGainSafely(mp, mult, mult);
        }
    }

    public float onMusicTrackSetVolume(AudioTrack track, float requestedVolume) {
        if (track == null || DjAudioEngine.isOwnAudioTrack(track)) return requestedVolume;
        float base = clamp(requestedVolume, 0.0f, 1.0f);
        boolean found = false;
        for (TrackedAudio tm : musicTracks) {
            if (tm.ref.get() == track) {
                tm.baseVolume = base;
                found = true;
                break;
            }
        }
        if (!found) {
            pruneDeadRefs();
            musicTracks.add(new TrackedAudio(track, base));
        }
        checkWatchdogs();
        return clamp(base * getCurrentMultiplier(), 0.0f, 1.0f);
    }

    public float onMediaPlayerSetVolume(MediaPlayer mp, float requestedVolume) {
        if (mp == null) return requestedVolume;
        float base = clamp(requestedVolume, 0.0f, 1.0f);
        boolean found = false;
        for (TrackedMediaPlayer tm : mediaPlayers) {
            if (tm.ref.get() == mp) {
                tm.baseLeft = base;
                tm.baseRight = base;
                found = true;
                break;
            }
        }
        if (!found) {
            pruneDeadRefs();
            mediaPlayers.add(new TrackedMediaPlayer(mp, base, base));
        }
        checkWatchdogs();
        return clamp(base * getCurrentMultiplier(), 0.0f, 1.0f);
    }

    private void checkWatchdogs() {
        long now = System.currentTimeMillis();
        boolean changed = false;
        if (speechMultiplier < 0.999f && duckStartedMs > 0 && (now - duckStartedMs) > 40_000L) {
            speechMultiplier = 1.0f;
            duckStartedMs = 0L;
            lastVocalActiveMs = 0L;
            changed = true;
        }
        if (transitionMultiplier < 0.999f && transitionFadeStartedMs > 0 && (now - transitionFadeStartedMs) > 8_000L) {
            transitionMultiplier = 1.0f;
            transitionFadeStartedMs = 0L;
            changed = true;
        }
        if (changed) {
            applyMultiplierToAll(getCurrentMultiplier());
        }
    }

    public void duckForSpeech(float targetLevel, int fadeInMs, BooleanSupplier isCancelled) {
        float target = clamp(targetLevel, 0.06f, 0.92f);
        synchronized (speechRampLock) {
            long now = System.currentTimeMillis();
            duckStartedMs = now;
            lastVocalActiveMs = now;
            rampSpeechMultiplier(speechMultiplier, target, Math.max(120, fadeInMs), isCancelled);
        }
    }

    public void restoreAfterSpeech(int fadeOutMs) {
        synchronized (speechRampLock) {
            try {
                rampSpeechMultiplier(speechMultiplier, 1.0f, Math.max(160, fadeOutMs), () -> false);
            } finally {
                speechMultiplier = 1.0f;
                duckStartedMs = 0L;
                lastVocalActiveMs = 0L;
                applyMultiplierToAll(getCurrentMultiplier());
            }
        }
    }

    /**
     * Smoothly fades the outgoing track down before advancing to the next song,
     * eliminating jarring hard-cuts between tracks.
     */
    public void fadeOutForTrackTransition(int fadeMs, BooleanSupplier isCancelled) {
        synchronized (transitionRampLock) {
            transitionFadeStartedMs = System.currentTimeMillis();
            rampTransitionMultiplier(transitionMultiplier, 0.05f, Math.max(140, Math.min(1800, fadeMs)), isCancelled);
        }
    }

    /**
     * Smoothly fades the incoming track up after skipping to the next song.
     * Respects any active DJ speech ducking automatically because both buses multiply cleanly.
     */
    public void fadeInAfterTrackTransition(int fadeMs, BooleanSupplier isCancelled) {
        synchronized (transitionRampLock) {
            try {
                rampTransitionMultiplier(transitionMultiplier, 1.0f, Math.max(140, Math.min(1800, fadeMs)), isCancelled);
            } finally {
                transitionMultiplier = 1.0f;
                transitionFadeStartedMs = 0L;
                applyMultiplierToAll(getCurrentMultiplier());
            }
        }
    }

    public void restoreImmediately() {
        speechMultiplier = 1.0f;
        transitionMultiplier = 1.0f;
        duckStartedMs = 0L;
        transitionFadeStartedMs = 0L;
        lastVocalActiveMs = 0L;
        applyMultiplierToAll(1.0f);
    }

    /**
     * Broadcast Attack / Hold / Release sidechain envelope driven by real-time vocal RMS (0..1).
     * - Fast smooth attack (~55ms) whenever voice energy is active.
     * - 340ms hold window so music stays rock-steady across brief syllable/comma gaps (ZERO pumping!).
     * - Gentle slow release (~450ms) lifting only +9% above baseDuck during longer breath pauses.
     */
    public void updateSidechainFromVocalRms(float normalizedRms, float baseDuckLevel) {
        updateSidechainFromVocalRmsAt(normalizedRms, baseDuckLevel, System.currentTimeMillis());
    }

    /** Package-visible deterministic overload for unit testing. */
    void updateSidechainFromVocalRmsAt(float normalizedRms, float baseDuckLevel, long nowMs) {
        if (duckStartedMs == 0L) return;
        float safeBase = clamp(baseDuckLevel, 0.08f, 0.78f);
        boolean activeVoice = normalizedRms >= VOCAL_ACTIVE_THRESHOLD;
        if (activeVoice) {
            lastVocalActiveMs = nowMs;
        }
        boolean inHold = (nowMs - lastVocalActiveMs) < SIDECHAIN_HOLD_MS;

        float target;
        float alpha;
        if (activeVoice || inHold) {
            target = safeBase;
            alpha = 0.38f; // smooth fast attack (~55ms)
        } else {
            // Subtle breathing lift on true phrase pauses only
            target = Math.min(0.76f, safeBase + 0.09f);
            alpha = 0.09f; // smooth slow release (~450ms)
        }
        float next = speechMultiplier + (target - speechMultiplier) * alpha;
        speechMultiplier = clamp(next, 0.06f, 0.92f);
        applyMultiplierToAll(getCurrentMultiplier());
    }

    /** Backward-compatible smooth modulation helper. */
    public void applySidechainDuckLevel(float targetMultiplier) {
        if (duckStartedMs == 0L) return;
        float safeTarget = clamp(targetMultiplier, 0.08f, 0.82f);
        float smoothed = speechMultiplier + (safeTarget - speechMultiplier) * 0.24f;
        speechMultiplier = smoothed;
        applyMultiplierToAll(getCurrentMultiplier());
    }

    /**
     * Perceptually smooth dB-domain cosine ramp: loudness fades evenly to human ears
     * instead of hovering loud and dropping suddenly near the end.
     */
    public static float computePerceptualRamp(float from, float to, float progress) {
        float t = clamp(progress, 0.0f, 1.0f);
        if (t <= 0.0f) return clamp(from, 0.0f, 1.0f);
        if (t >= 1.0f) return clamp(to, 0.0f, 1.0f);
        float eased = (float) (0.5 * (1.0 - Math.cos(Math.PI * t)));
        float fromDb = gainToDb(from);
        float toDb = gainToDb(to);
        float interpDb = fromDb + (toDb - fromDb) * eased;
        return clamp(dbToGain(interpDb), 0.0f, 1.0f);
    }

    /** Preserved for backward compatibility. */
    public static float computeCosineRamp(float from, float to, float progress) {
        float t = clamp(progress, 0.0f, 1.0f);
        float eased = (float) (0.5 * (1.0 - Math.cos(Math.PI * t)));
        return from + (to - from) * eased;
    }

    private static float gainToDb(float gain) {
        float g = Math.max(GAIN_FLOOR, Math.min(1.0f, gain));
        float db = (float) (20.0 * Math.log10(g));
        return Math.max(DB_FLOOR, Math.min(0.0f, db));
    }

    private static float dbToGain(float db) {
        if (db <= DB_FLOOR + 0.05f) return GAIN_FLOOR;
        if (db >= -0.01f) return 1.0f;
        return (float) Math.pow(10.0, db / 20.0);
    }

    private void rampSpeechMultiplier(float from, float to, int durationMs, BooleanSupplier isCancelled) {
        int steps = Math.max(1, durationMs / RAMP_STEP_MS);
        for (int i = 1; i <= steps; i++) {
            if (isCancelled != null && isCancelled.getAsBoolean()) {
                return;
            }
            float progress = (float) i / (float) steps;
            float next = computePerceptualRamp(from, to, progress);
            speechMultiplier = next;
            applyMultiplierToAll(getCurrentMultiplier());
            try {
                Thread.sleep(RAMP_STEP_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        speechMultiplier = to;
        applyMultiplierToAll(getCurrentMultiplier());
    }

    private void rampTransitionMultiplier(float from, float to, int durationMs, BooleanSupplier isCancelled) {
        int steps = Math.max(1, durationMs / RAMP_STEP_MS);
        for (int i = 1; i <= steps; i++) {
            if (isCancelled != null && isCancelled.getAsBoolean()) {
                return;
            }
            float progress = (float) i / (float) steps;
            float next = computePerceptualRamp(from, to, progress);
            transitionMultiplier = next;
            applyMultiplierToAll(getCurrentMultiplier());
            try {
                Thread.sleep(RAMP_STEP_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        transitionMultiplier = to;
        applyMultiplierToAll(getCurrentMultiplier());
    }

    private void applyMultiplierToAll(float mult) {
        pruneDeadRefs();
        float safeMult = clamp(mult, 0.0f, 1.0f);
        for (TrackedAudio tm : musicTracks) {
            AudioTrack track = tm.ref.get();
            if (track != null) {
                applyTrackGainSafely(track, tm.baseVolume * safeMult);
            }
        }
        for (TrackedMediaPlayer tm : mediaPlayers) {
            MediaPlayer mp = tm.ref.get();
            if (mp != null) {
                applyPlayerGainSafely(mp, tm.baseLeft * safeMult, tm.baseRight * safeMult);
            }
        }
    }

    private static void applyTrackGainSafely(AudioTrack track, float gain) {
        try {
            if (track.getState() == AudioTrack.STATE_INITIALIZED) {
                track.setVolume(clamp(gain, 0.0f, 1.0f));
            }
        } catch (Throwable ignored) {}
    }

    private static void applyPlayerGainSafely(MediaPlayer mp, float left, float right) {
        try {
            mp.setVolume(clamp(left, 0.0f, 1.0f), clamp(right, 0.0f, 1.0f));
        } catch (Throwable ignored) {}
    }

    private void pruneDeadRefs() {
        for (Iterator<TrackedAudio> it = musicTracks.iterator(); it.hasNext(); ) {
            TrackedAudio tm = it.next();
            AudioTrack t = tm.ref.get();
            if (t == null) {
                musicTracks.remove(tm);
            } else {
                try {
                    if (t.getState() == AudioTrack.STATE_UNINITIALIZED) musicTracks.remove(tm);
                } catch (Throwable ignored) {
                    musicTracks.remove(tm);
                }
            }
        }
        for (Iterator<TrackedMediaPlayer> it = mediaPlayers.iterator(); it.hasNext(); ) {
            TrackedMediaPlayer tm = it.next();
            if (tm.ref.get() == null) {
                mediaPlayers.remove(tm);
            }
        }
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
