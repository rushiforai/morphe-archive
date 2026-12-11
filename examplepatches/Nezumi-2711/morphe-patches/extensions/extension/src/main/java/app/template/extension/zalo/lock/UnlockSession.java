package app.template.extension.zalo.lock;

import java.util.HashSet;
import java.util.Set;

/**
 * Which locked chats were authenticated in this run. Everything is locked again once the app has been
 * out of sight (background or screen off) for longer than the grace period; a grace of 0 relocks on
 * every return. Time is passed in, so the logic is unit tested on the JVM. Not thread safe: callers
 * synchronize.
 */
public final class UnlockSession {
    private final Set<String> unlocked = new HashSet<>();
    /** When the app went out of sight, or -1 while it is in front. */
    private long leftAt = -1;

    /** Grace period setting values in minutes. */
    public static final int[] GRACE_MINUTES = { 0, 1, 5 };

    /** Millis of a grace setting; anything but a known option counts as 0. */
    public static long graceMillis(int minutes) {
        for (int option : GRACE_MINUTES) {
            if (option == minutes) return option * 60_000L;
        }
        return 0;
    }

    public void unlock(String id) {
        if (id != null && !id.isEmpty()) unlocked.add(id);
    }

    /** True when {@code id} was authenticated and the grace period has not run out. */
    public boolean isUnlocked(String id, long now, long graceMillis) {
        expire(now, graceMillis);
        return id != null && unlocked.contains(id);
    }

    public void lock(String id) {
        unlocked.remove(id);
    }

    public void lockAll() {
        unlocked.clear();
    }

    /** The app left the screen (last activity stopped, or the screen turned off). The first call of an absence counts. */
    public void onLeave(long now) {
        if (leftAt < 0) leftAt = now;
    }

    /** The app is in front again: relocks everything when it was away for longer than the grace period. */
    public void onReturn(long now, long graceMillis) {
        expire(now, graceMillis);
        leftAt = -1;
    }

    private void expire(long now, long graceMillis) {
        if (leftAt >= 0 && (graceMillis <= 0 || now - leftAt > graceMillis)) unlocked.clear();
    }
}
