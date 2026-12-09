package app.patchlab.music.aidj;

import android.media.AudioTrack;
import android.media.MediaPlayer;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;

/**
 * Independent software audio mixer and smooth cosine ducker for YouTube Music.
 * Covers BOTH streaming Media3/ExoPlayer AudioTracks (DefaultAudioSink / Ltov) AND local
 * MediaPlayer playback (Lyqu) without modifying Android's global system volume, pausing music,
 * or capturing/re-encoding protected media streams.
 * Guarantees automatic volume restoration to 1.0f on finish, cancel, error, or disable.
 */
public final class DjAudioMixer {
    private static final int RAMP_STEP_MS = 20;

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
    private final Object rampLock = new Object();
    private volatile float currentMultiplier = 1.0f;
    private volatile long duckStartedMs = 0L;

    public float getCurrentMultiplier() {
        return currentMultiplier;
    }

    public boolean isDucking() {
        return currentMultiplier < 0.98f;
    }

    public int getActiveTrackCount() {
        pruneDeadRefs();
        return musicTracks.size() + mediaPlayers.size();
    }

    public void registerMusicTrack(AudioTrack track) {
        if (track == null || DjAudioEngine.isOwnAudioTrack(track)) return;
        pruneDeadRefs();
        for (TrackedAudio tm : musicTracks) {
            if (tm.ref.get() == track) {
                if (currentMultiplier < 0.999f) {
                    applyTrackGainSafely(track, tm.baseVolume * currentMultiplier);
                }
                return;
            }
        }
        TrackedAudio added = new TrackedAudio(track, 1.0f);
        musicTracks.add(added);
        if (currentMultiplier < 0.999f) {
            applyTrackGainSafely(track, added.baseVolume * currentMultiplier);
        }
    }

    public void registerMediaPlayer(MediaPlayer mp) {
        if (mp == null) return;
        pruneDeadRefs();
        for (TrackedMediaPlayer tm : mediaPlayers) {
            if (tm.ref.get() == mp) {
                if (currentMultiplier < 0.999f) {
                    applyPlayerGainSafely(mp, tm.baseLeft * currentMultiplier, tm.baseRight * currentMultiplier);
                }
                return;
            }
        }
        TrackedMediaPlayer added = new TrackedMediaPlayer(mp, 1.0f, 1.0f);
        mediaPlayers.add(added);
        if (currentMultiplier < 0.999f) {
            applyPlayerGainSafely(mp, currentMultiplier, currentMultiplier);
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
        checkWatchdog();
        return clamp(base * currentMultiplier, 0.0f, 1.0f);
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
        checkWatchdog();
        return clamp(base * currentMultiplier, 0.0f, 1.0f);
    }

    private void checkWatchdog() {
        if (currentMultiplier < 0.999f && duckStartedMs > 0 && (System.currentTimeMillis() - duckStartedMs) > 40_000L) {
            restoreImmediately();
        }
    }

    public void duckForSpeech(float targetLevel, int fadeInMs, BooleanSupplier isCancelled) {
        float target = clamp(targetLevel, 0.05f, 0.95f);
        synchronized (rampLock) {
            duckStartedMs = System.currentTimeMillis();
            rampMultiplier(currentMultiplier, target, fadeInMs, isCancelled);
        }
    }

    public void restoreAfterSpeech(int fadeOutMs) {
        synchronized (rampLock) {
            try {
                rampMultiplier(currentMultiplier, 1.0f, fadeOutMs, () -> false);
            } finally {
                currentMultiplier = 1.0f;
                duckStartedMs = 0L;
                applyMultiplierToAll(1.0f);
            }
        }
    }

    public void restoreImmediately() {
        currentMultiplier = 1.0f;
        duckStartedMs = 0L;
        applyMultiplierToAll(1.0f);
    }

    /**
     * Smoothly modulates music gain during speech for dynamic sidechain breathing:
     * lowers music to baseDuck while vocal energy is active, and lifts gently (+14%)
     * during brief natural pauses between phrases. Safe no-op if not currently ducking.
     */
    public void applySidechainDuckLevel(float targetMultiplier) {
        if (duckStartedMs == 0L) return;
        float safeTarget = clamp(targetMultiplier, 0.08f, 0.85f);
        // Exponential smoothing (alpha=0.35) prevents abrupt pumping/clicks
        float smoothed = currentMultiplier + (safeTarget - currentMultiplier) * 0.35f;
        currentMultiplier = smoothed;
        applyMultiplierToAll(smoothed);
    }

    public static float computeCosineRamp(float from, float to, float progress) {
        float t = clamp(progress, 0.0f, 1.0f);
        float eased = (float) (0.5 * (1.0 - Math.cos(Math.PI * t)));
        return from + (to - from) * eased;
    }

    private void rampMultiplier(float from, float to, int durationMs, BooleanSupplier isCancelled) {
        int steps = Math.max(1, durationMs / RAMP_STEP_MS);
        for (int i = 1; i <= steps; i++) {
            if (isCancelled != null && isCancelled.getAsBoolean()) {
                return;
            }
            float progress = (float) i / (float) steps;
            float next = computeCosineRamp(from, to, progress);
            currentMultiplier = next;
            applyMultiplierToAll(next);
            try {
                Thread.sleep(RAMP_STEP_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        currentMultiplier = to;
        applyMultiplierToAll(to);
    }

    private void applyMultiplierToAll(float mult) {
        pruneDeadRefs();
        for (TrackedAudio tm : musicTracks) {
            AudioTrack track = tm.ref.get();
            if (track != null) {
                applyTrackGainSafely(track, tm.baseVolume * mult);
            }
        }
        for (TrackedMediaPlayer tm : mediaPlayers) {
            MediaPlayer mp = tm.ref.get();
            if (mp != null) {
                applyPlayerGainSafely(mp, tm.baseLeft * mult, tm.baseRight * mult);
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
