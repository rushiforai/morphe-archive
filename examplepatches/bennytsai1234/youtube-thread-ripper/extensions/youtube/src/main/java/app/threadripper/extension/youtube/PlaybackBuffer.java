package app.threadripper.extension.youtube;

import android.os.SystemClock;

import java.util.Map;
import java.util.WeakHashMap;

/** Progress of the media actually being played, including ranges handled by the native loader. */
public final class PlaybackBuffer {
    private static final int BUFFERING = 2;
    private static final int READY = 3;
    private static final Map<Object, PlaybackBuffer> players = new WeakHashMap<>();

    private long endUs;
    private long aheadUs;
    private long sampledAt = -1;
    private long unchangedSince;
    private long lastDrain = -1;

    /** ExoPlayerImplInternal.doSomeWork calls this even while a load is stuck. */
    @SuppressWarnings("unused")
    public static void update(Object player, long endUs, long aheadUs, float speed, boolean playing,
                              boolean loading, int state, boolean rebuffering) {
        if (Warp.requested()) {
            update(player, endUs, aheadUs, speed, playing, loading, state, rebuffering, SystemClock.elapsedRealtime());
        }
    }

    static synchronized void update(Object player, long endUs, long aheadUs, float speed, boolean playing,
                                    boolean loading, int state, boolean rebuffering, long now) {
        if (!playing || !loading || (state != READY && !(state == BUFFERING && rebuffering))
                || endUs < 0 || aheadUs < 0 || !(speed > 0) || !Float.isFinite(speed)
                || aheadUs > PathHealth.NORMAL_WAIT_MS * 1000 * speed) {
            players.remove(player);
            return;
        }
        players.computeIfAbsent(player, ignored -> new PlaybackBuffer())
                .sample(now, endUs, aheadUs, speed, state == BUFFERING);
    }

    private void sample(long now, long end, long ahead, float speed, boolean rebuffering) {
        long elapsed = now - sampledAt;
        long consumed = aheadUs - ahead;
        // A moving download head, discontinuity or stale sample starts a new observation.
        // Do not combine progress from two players, such as a preview and the main video.
        if (sampledAt < 0 || elapsed < 0 || elapsed >= PathHealth.BLOCKED_MS || end != endUs
                || consumed < 0 || consumed > (elapsed + 1000) * 1000 * speed) {
            unchangedSince = now;
            lastDrain = -1;
        } else if (consumed > 0 || rebuffering) {
            lastDrain = now;
        }
        endUs = end;
        aheadUs = ahead;
        sampledAt = now;
    }

    static boolean playbackBlocked() {
        return playbackBlocked(SystemClock.elapsedRealtime());
    }

    static synchronized boolean playbackBlocked(long now) {
        for (PlaybackBuffer player : players.values()) {
            if (player.lastDrain >= 0 && now >= player.sampledAt
                    && now - player.lastDrain < PathHealth.BLOCKED_MS
                    && now - player.unchangedSince >= PathHealth.BLOCKED_MS) return true;
        }
        return false;
    }
}
