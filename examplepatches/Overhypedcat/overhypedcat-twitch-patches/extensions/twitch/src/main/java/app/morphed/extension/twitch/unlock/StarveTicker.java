package app.morphed.extension.twitch.unlock;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import com.amazonaws.ivs.player.Player;

import app.morphed.extension.twitch.patches.DebugLog;
import app.morphed.extension.twitch.patches.PlayerRefresher;
import app.morphed.extension.twitch.patches.StreamAdsPatch;
import app.morphed.extension.twitch.patches.Watching;

/**
 * Looks at the player twice a second while a stream plays through the VPN ({@link StarveWatch}), on the main thread
 * where the app uses its players. Stops by itself once no stream goes through the tunnel.
 */
final class StarveTicker {
    static final long LOOK_MS = 500;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final StarveWatch WATCH = new StarveWatch();
    private static boolean running; // main thread only

    private StarveTicker() {
    }

    /** A stream is unlocked: watched from now on (once: a running watch goes on). */
    static void start() {
        MAIN.post(() -> {
            if (running) return;
            running = true;
            MAIN.postDelayed(StarveTicker::look, LOOK_MS);
        });
    }

    private static void look() {
        try {
            String channel = QualityUnlock.tunneledChannel();
            if (channel == null) {
                running = false;
                WATCH.reset();
                return;
            }
            String url = Watching.watchedUrl();
            Player player = url == null ? null : PlayerRefresher.shownPlayer();
            if (player == null || !channel.equals(QualityUnlock.channelOf(url))) {
                WATCH.reset(); // (another stream on screen, or none: not the tunnel's to answer for)
            } else {
                Player.State state = player.getState();
                // (a load is the player and the address it loaded: the player's own reload starts afresh)
                long starved = WATCH.sample(System.identityHashCode(player) + " " + url, state == Player.State.PLAYING,
                        state == Player.State.BUFFERING, StreamAdsPatch.inBreak(), SystemClock.elapsedRealtime());
                if (starved > 0) QualityUnlock.starved(channel, starved);
            }
        } catch (Throwable t) {
            DebugLog.log("Quality unlock: looking at the player failed: " + t);
            WATCH.reset();
        }
        MAIN.postDelayed(StarveTicker::look, LOOK_MS);
    }
}
