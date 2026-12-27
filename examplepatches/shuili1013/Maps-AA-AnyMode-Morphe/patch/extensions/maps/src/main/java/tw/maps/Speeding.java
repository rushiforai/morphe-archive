package tw.maps;

import java.util.HashSet;
import java.util.Set;

/** Decides when the tone for going too fast at a camera sounds, and for how long. No Android in here. */
final class Speeding {
    /** For how long: not at all, so many seconds, or until no longer too fast. */
    static final long OFF = 0, UNTIL_SLOWER = Long.MAX_VALUE, DEFAULT_MS = 5000;
    /** Without news for this long, nobody knows any more whether it is still too fast. */
    static final long STALE_MS = 3000;
    /** Between two of them, so that going up and down around the limit does not ring all the time. */
    static final long PAUSE_MS = 10_000;
    /** The same after a camera has been passed, which is heard in between. */
    static final long PASSED_MS = 2000;

    /** The places it has sounded for since the limit was last kept. */
    private final Set<Long> done = new HashSet<>();
    private long place, started = -1, notBefore, news;
    private boolean following;

    /** What the setting says; anything unknown is as if there were none. */
    static long lasting(String setting) {
        if ("off".equals(setting)) return OFF;
        if ("until_slower".equals(setting)) return UNTIL_SLOWER;
        try {
            long seconds = Long.parseLong(setting);
            if (seconds > 0 && seconds <= 60) return seconds * 1000;
        } catch (NumberFormatException e) {
            // Also null, from a manager that does not have it yet.
        }
        return DEFAULT_MS;
    }

    /**
     * About once a second: the camera or zone ([at], 0 for none, a zone below 0) whose [limit] applies, and [speed] in m/s or NaN.
     * Begins only when clearly too fast, and ends when the limit is kept.
     */
    synchronized void update(long at, int limit, double speed, long now) {
        news = now;
        following = at != 0 && limit > 0;
        double kmh = speed * 3.6;
        if (kmh <= limit) done.clear();
        if (!following || !(kmh > limit)) {
            stop(now + (following ? PAUSE_MS : PASSED_MS));
            return;
        }
        if (at != place) {
            if (started >= 0) {
                // From one camera to the next, the first has been passed. A zone and a camera in it are one alert.
                if (at > 0 && place > 0) stop(now + PASSED_MS); else done.add(at);
            }
            place = at;
        }
        if (started >= 0 || done.contains(at) || kmh <= limit + SpeedCameraAlerter.MARGIN_KMH || now < notBefore) return;
        done.add(at);
        started = now;
    }

    /** Whether it is to sound now, for [lasting] ms from when it began. */
    synchronized boolean sounds(long lasting, long now) {
        if (started < 0) return false;
        if (lasting == OFF || now - news > STALE_MS || now - started >= lasting) stop(now + PAUSE_MS);
        return started >= 0;
    }

    /** Whether it knows of a limit here, so that nobody else needs to say that it is too fast. */
    synchronized boolean follows(long now) { return following && now - news <= STALE_MS; }

    private void stop(long until) {
        if (started >= 0) notBefore = until;
        started = -1;
    }
}
