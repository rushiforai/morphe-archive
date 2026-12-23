package io.github.jordanwoodson.extension.shared.kick;

import android.os.SystemClock;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.SocketException;
import java.net.UnknownHostException;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Network;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Reconnect after an outage. Media3 tries a failed request again every few seconds, but ends playback when the player
 * runs out of video after the fourth failure in a row: about ten seconds without a network. Kick then shows "There was
 * an error loading the stream", with nothing but a Close button, also once the network is back. While the switch is on
 * the player waits for the network instead, and plays on when a request succeeds. Only failures of the network wait: a
 * refusal by the server ends playback as before.
 *
 * <p>A live stream has moved on by then, and the part to play next is often no longer offered. Media3 stops with "behind
 * live window" and leaves the return to the live edge to the app. Kick has none, and its picture stays frozen.
 */
@SuppressWarnings("unused")
public final class KickReconnect {
    static final String KEY = "reconnect_after_outage";
    /** The longest wait in one outage. After it Kick's error shows. */
    static final long GIVE_UP_MS = 5 * 60 * 1000;
    /**
     * How long to go on failing with a network. Media3's next attempt is up to five seconds away when the network comes
     * back, and the first ones can still fail.
     */
    static final long GRACE_MS = 15 * 1000;
    /** After this long without a failure, the next one starts a new outage. The player asks at least once a second. */
    private static final long OVER_MS = 10 * 1000;
    private static final long CHECK_MS = 500;

    private static long startedAt;
    private static long seenAt;
    /** When the network was last seen gone, or the outage's start. */
    private static long goneAt;
    private static long checkedAt;
    private static boolean gone;
    /** When a player was last sent to the live edge. */
    private static long liveAt;

    private KickReconnect() {
    }

    /**
     * Injection point: Media3's Loader.LoadTask.maybeThrowError(int), which the player calls on its own thread while it
     * has nothing left to play. Returns how many failures in a row to allow: the caller's number, or no limit.
     */
    public static int failuresAllowed(IOException error, int wanted) {
        if (error == null) return wanted;
        try {
            return Settings.isEnabled(KEY) && waits(error, SystemClock.elapsedRealtime()) ? Integer.MAX_VALUE : wanted;
        } catch (RuntimeException e) {
            Logger.d("reconnect: " + e);
            return wanted;
        }
    }

    private static synchronized boolean waits(IOException error, long now) {
        if (!ofNetwork(error)) return false;
        if (seenAt == 0 || now - seenAt > OVER_MS) {
            startedAt = goneAt = now;
            Logger.d("reconnect: waiting for the network");
        }
        seenAt = now;
        if (checkedAt == 0 || now - checkedAt >= CHECK_MS) {
            checkedAt = now;
            gone = Network.isGone(Settings.appContext());
        }
        if (gone) goneAt = now;
        return now - goneAt < GRACE_MS && now - startedAt < GIVE_UP_MS;
    }

    /**
     * Injection point: the start of onPlayerErrorChanged of Kick's player listener, on the main thread. True when the
     * player goes on at the live edge, so Kick doesn't hear of the error. A second one right after is Kick's.
     */
    public static boolean onError(Object player, Object error) {
        try {
            if (error == null || !Settings.isEnabled(KEY) || !behindLive(error)) return false;
            long now = SystemClock.elapsedRealtime();
            if (liveAt != 0 && now - liveAt < OVER_MS) return false;
            liveAt = now;
            toLiveEdge(player);
            Logger.d("reconnect: fell behind the live stream, back to its edge");
            return true;
        } catch (RuntimeException e) {
            Logger.d("reconnect: " + e);
            return false;
        }
    }

    /** Bridged at patch time: whether Media3's PlaybackException is ERROR_CODE_BEHIND_LIVE_WINDOW. */
    private static boolean behindLive(Object error) {
        return false;
    }

    /** Bridged at patch time: seekToDefaultPosition() and prepare() on the ExoPlayer of Kick's player. */
    private static void toLiveEdge(Object player) {
    }

    /** Whether a request failed on the way, rather than by its answer. */
    private static boolean ofNetwork(Throwable error) {
        for (int depth = 0; error != null && depth < 8; depth++, error = error.getCause()) {
            if (error instanceof UnknownHostException || error instanceof SocketException
                    || error instanceof InterruptedIOException) {
                return true;
            }
        }
        return false;
    }
}
