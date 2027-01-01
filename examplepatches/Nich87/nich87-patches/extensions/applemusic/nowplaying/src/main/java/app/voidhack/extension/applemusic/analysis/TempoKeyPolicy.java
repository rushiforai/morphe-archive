package app.voidhack.extension.applemusic.analysis;

import java.util.List;

/** Decisions shared by the session observer, lookup callbacks and Now Playing label. */
final class TempoKeyPolicy {
    private TempoKeyPolicy() {}

    interface Session {
        boolean eligible();
        boolean playing();
    }

    // Registration order breaks ties. Metadata notifications never change that order.
    static <T extends Session> T activeSession(List<T> sessions) {
        T paused = null;
        for (int i = sessions.size() - 1; i >= 0; i--) {
            T candidate = sessions.get(i);
            if (!candidate.eligible()) continue;
            if (candidate.playing()) return candidate;
            if (paused == null) paused = candidate;
        }
        return paused;
    }

    // Only the main thread changes the request. Workers may check their generation.
    static final class Lookup {
        private static final long[] RETRY_MS = {15_000, 45_000};
        private volatile long generation;
        private int retryCount;

        long start() {
            retryCount = 0;
            return ++generation;
        }

        boolean current(long reqGen) {
            return reqGen == generation;
        }

        long retryDelay(long reqGen) {
            if (!current(reqGen) || retryCount >= RETRY_MS.length) return 0;
            return RETRY_MS[retryCount];
        }

        long retry(long reqGen) {
            if (retryDelay(reqGen) == 0) throw new IllegalStateException("No pending retry");
            retryCount++;
            return ++generation;
        }
    }

    // Reserve 2dp above play/pause and at least 1dp below the badge.
    static float labelGap(float room, float height, float density) {
        float gap = Math.min(3 * density, room - height - 2 * density);
        return gap >= density ? gap : -1;
    }
}
