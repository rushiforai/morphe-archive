package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.media.AudioManager;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Autoplay, after Ruxery's desktop {@code autoplay.js}: when Spotify opens, it resumes the last song.
 * <p>
 * Only on a fresh app start: the core's first start, in a process just made, with Spotify on screen,
 * so a start in the background never plays. Never while something plays, here or in another app, and
 * the resume is for this device only, so it never starts playback on another one.
 */
final class Autoplay extends Port {
    static final String ID = "autoplay";
    /** A process this young is still starting; the core connects within seconds of it. */
    private static final long FRESH_MILLIS = 30_000;
    /** Spotify Connect's word of another device can trail the restored song, so the first look waits this long. */
    // ponytail: a fixed wait, not a handshake; ask Connect's service instead if a phone shows it arriving later
    private static final long SETTLE_MILLIS = 2000;
    /** Then the wait for Spotify to be on screen with the last song loaded: 20 more checks, 500 ms apart. */
    private static final int CHECKS = 20;
    private static final long CHECK_MILLIS = 500;

    private final AtomicBoolean started = new AtomicBoolean();
    private final PlayerBridge.StateListener keepAlive = state -> {};

    Autoplay() {
        super(ID, "Ruxery/spicetify-autoplay/autoplay.js", "Autoplay",
                "Plays your last song when you open Spotify, unless something is already playing.");
    }

    /** The core's start calls this on the bridge thread; the settings switch, on the main thread, does nothing. */
    @Override
    void onSwitch(Context context, boolean on) {
        if (!on || Looper.getMainLooper().isCurrentThread()
                || SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime() > FRESH_MILLIS
                || !started.compareAndSet(false, true)) {
            return;
        }
        PlayerBridge.addStateListener(keepAlive);
        Context app = context.getApplicationContext();
        PlayerBridge.postDelayed(() -> check(app, CHECKS), SETTLE_MILLIS);
    }

    private void check(Context app, int checks) {
        try {
            Esperanto.PlayerState state = PlayerBridge.lastState();
            boolean ready = state != null && state.trackUri != null && ActivityTracker.resumed() != null;
            if (!ready && checks > 0) {
                PlayerBridge.postDelayed(() -> check(app, checks - 1), CHECK_MILLIS);
                return;
            }
            PlayerBridge.removeStateListener(keepAlive);
            if (!ready || !Extensions.isOn(app, ID)) return;
            AudioManager audio = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
            if (state.playing && !state.paused || audio.isMusicActive()) {
                Extensions.status(ID, "Left it alone: something was already playing");
                return;
            }
            PlayerCommand.send(app, ID, "Resume", Esperanto.resumeHere(), "Couldn't start your last song",
                    () -> RandomSong.tell(app, ID, "Autoplay: playing your last song"));
        } catch (Throwable e) {
            Log.w("Spicetify", "Autoplay failed", e);
            Extensions.status(ID, "Autoplay failed: " + e);
        }
    }
}
