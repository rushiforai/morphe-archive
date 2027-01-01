package app.voidhack.extension.applemusic.library;

import android.content.Context;
import android.media.AudioTrack;
import android.media.VolumeShaper;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.util.Map;
import java.util.WeakHashMap;

/** Ramps the volume down before the player pauses its AudioTrack, and up when it plays again. */
public final class PlaybackFade {
    private static final int FADE_MS = 500;
    private static final Map<AudioTrack, VolumeShaper> SHAPERS = new WeakHashMap<>();
    private static final Map<AudioTrack, Runnable> PENDING = new WeakHashMap<>();
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static Context app;
    /** The last pause faded out, so the next play fades in. */
    private static boolean faded;
    private static final Map<AudioTrack, Suppression> SUPPRESSED = new WeakHashMap<>();
    private static final int SUPPRESS_MS = 400;

    private PlaybackFade() {}

    /** Called at the start of Application.onCreate. */
    public static void init(Context context) {
        app = context;
    }

    /**
     * Marks the track's very next pause, and the play that follows it, as a reconfigure
     * rather than a real pause/resume (such as a new playback speed taking effect), so
     * neither one ramps the volume. Call this right before whatever triggers that reconfigure.
     */
    public static void skipNextTransition(AudioTrack track) {
        if (app == null) return;
        Suppression suppression = new Suppression();
        suppression.remaining = 2;
        suppression.deadline = SystemClock.uptimeMillis() + SUPPRESS_MS;
        synchronized (SUPPRESSED) {
            SUPPRESSED.put(track, suppression);
        }
    }

    /** True once for each of the pause and play a skipNextTransition() call expects. */
    private static boolean consumeSuppression(AudioTrack track) {
        synchronized (SUPPRESSED) {
            Suppression suppression = SUPPRESSED.get(track);
            if (suppression == null) return false;
            if (SystemClock.uptimeMillis() > suppression.deadline) {
                SUPPRESSED.remove(track);
                return false;
            }
            if (--suppression.remaining <= 0) SUPPRESSED.remove(track);
            return true;
        }
    }

    private static final class Suppression {
        int remaining;
        long deadline;
    }

    /**
     * Replaces AudioTrack.pause() in the player's audio sink. It never blocks: the real pause
     * follows after the fade. A seek flushes right after pausing, which pauses the same track a
     * second time, so that second call pauses at once and seeking stays instant.
     */
    public static void pause(AudioTrack track) {
        if (consumeSuppression(track)) {
            track.pause();
            return;
        }
        if (cancel(track)) {
            track.pause();
            release(track);
            faded = false;
            return;
        }
        if (Build.VERSION.SDK_INT >= 26 && app != null
                && track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING
                && ramp(track, 1f, 0f)) {
            faded = true;
            // A changed playback speed can stretch or shorten the ramp, so wait for the
            // volume to actually reach silence instead of assuming it took FADE_MS.
            long deadline = SystemClock.uptimeMillis() + FADE_MS * 3;
            Runnable finish = new Runnable() {
                @Override public void run() {
                    synchronized (PENDING) {
                        if (PENDING.get(track) != this) return;
                    }
                    if (volume(track) > 0.01f && SystemClock.uptimeMillis() < deadline) {
                        HANDLER.postDelayed(this, 20);
                        return;
                    }
                    if (!cancel(track)) return;
                    try {
                        track.pause();
                    } catch (IllegalStateException released) {
                        // The player dropped this track during the fade.
                    }
                }
            };
            synchronized (PENDING) {
                PENDING.put(track, finish);
            }
            HANDLER.postDelayed(finish, 100);
            return;
        }
        track.pause();
    }

    /** Replaces AudioTrack.play() in the player's audio sink. */
    public static void play(AudioTrack track) {
        if (consumeSuppression(track)) {
            track.play();
            return;
        }
        boolean resumedMidFade = cancel(track);
        if (Build.VERSION.SDK_INT >= 26 && app != null) {
            VolumeShaper current;
            synchronized (SHAPERS) {
                current = SHAPERS.get(track);
            }
            if (faded || current != null) {
                faded = false;
                float from = resumedMidFade && current != null ? current.getVolume() : 0f;
                // Replace the faded-out shaper.
                if (!ramp(track, from, 1f)) release(track);
            }
        }
        track.play();
    }

    /** Fade length for outputs that shape their own samples, or 0 when the patch is not applied. */
    public static int fadeMillis() {
        Context context = app;
        return context != null ? FADE_MS : 0;
    }

    /** Current ramp volume, or 0 once the shaper is gone. */
    private static float volume(AudioTrack track) {
        VolumeShaper shaper;
        synchronized (SHAPERS) {
            shaper = SHAPERS.get(track);
        }
        try {
            return shaper == null ? 0f : shaper.getVolume();
        } catch (RuntimeException released) {
            return 0f;
        }
    }

    private static boolean cancel(AudioTrack track) {
        Runnable pending;
        synchronized (PENDING) {
            pending = PENDING.remove(track);
        }
        if (pending == null) return false;
        HANDLER.removeCallbacks(pending);
        return true;
    }

    private static boolean ramp(AudioTrack track, float from, float to) {
        try {
            VolumeShaper shaper = track.createVolumeShaper(new VolumeShaper.Configuration.Builder()
                    .setDuration(FADE_MS)
                    .setCurve(new float[] {0f, 1f}, new float[] {from, to})
                    .setInterpolatorType(VolumeShaper.Configuration.INTERPOLATOR_TYPE_LINEAR)
                    .build());
            shaper.apply(VolumeShaper.Operation.PLAY);
            VolumeShaper old;
            synchronized (SHAPERS) {
                old = SHAPERS.put(track, shaper);
            }
            // Closed after the new one applies, so the volume never jumps in between.
            if (old != null) old.close();
            return true;
        } catch (RuntimeException unsupported) {
            // Offloaded and direct outputs cannot be shaped.
            return false;
        }
    }

    private static void release(AudioTrack track) {
        VolumeShaper old;
        synchronized (SHAPERS) {
            old = SHAPERS.remove(track);
        }
        if (old != null) old.close();
    }
}
