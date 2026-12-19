package app.morphed.extension.twitch.unlock;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Each stream's unlock decision: through the VPN (unlocked: held as long as the stream is), or not. A "not" is held
 * a while only, so a stream started again later is asked again: NOTHING_MS when the VPN offered nothing more (the
 * streamer may turn Enhanced Broadcasting on), FAILED_MS when it couldn't be asked (a server or the network down).
 */
final class UnlockMemo {
    static final long NOTHING_MS = 5 * 60_000;
    static final long FAILED_MS = 60_000;

    private static final class Decision {
        final boolean unlocked;
        final long until; // (Long.MAX_VALUE: as long as the stream)

        Decision(boolean unlocked, long until) {
            this.unlocked = unlocked;
            this.until = until;
        }
    }

    private final Map<String, Decision> decided = new ConcurrentHashMap<>();

    /** The stream plays through the VPN. */
    void unlocked(String channel) {
        decided.put(channel, new Decision(true, Long.MAX_VALUE));
    }

    /** The stream plays direct: nothing more to unlock (failed false), or the VPN couldn't be asked; held so long. */
    void direct(String channel, boolean failed, long now) {
        decided.put(channel, new Decision(false, now + (failed ? FAILED_MS : NOTHING_MS)));
    }

    /** Direct for this long (the servers rest after none answered). */
    void directFor(String channel, long ms, long now) {
        decided.put(channel, new Decision(false, now + ms));
    }

    /** The decision held for this stream now: true (VPN), false (direct), or null (none: ask). */
    Boolean get(String channel, long now) {
        Decision decision = decided.get(channel);
        if (decision == null) return null;
        if (now >= decision.until) {
            decided.remove(channel, decision);
            return null;
        }
        return decision.unlocked;
    }

    void forget(String channel) {
        decided.remove(channel);
    }

    /** Only this stream's decision kept (another stream was opened). */
    void keepOnly(String channel) {
        decided.keySet().removeIf(other -> !other.equals(channel));
    }

    /** The streams that went through the VPN asked again (its tunnel closed); "direct" decisions stay. */
    void forgetUnlocked() {
        decided.values().removeIf(decision -> decision.unlocked);
    }

    void clear() {
        decided.clear();
    }

    boolean isEmpty() {
        return decided.isEmpty();
    }

    /**
     * The playlist a stream that plays on was decided with, kept for the load of it that follows (so that load
     * doesn't ask the VPN again): one stream's, for keptMs, given once.
     */
    static final class Ahead {
        static final class Kept {
            final String channel;
            final List<String> extra;
            final String master;
            final long at;

            Kept(String channel, List<String> extra, String master, long at) {
                this.channel = channel;
                this.extra = extra;
                this.master = master;
                this.at = at;
            }
        }

        private final long keptMs;
        private Kept kept;

        Ahead(long keptMs) {
            this.keptMs = keptMs;
        }

        synchronized void put(String channel, List<String> extra, String master, long now) {
            kept = new Kept(channel, extra, master, now);
        }

        /** Whether this stream's playlist is kept now. */
        synchronized boolean has(String channel, long now) {
            return kept != null && kept.channel.equals(channel) && now - kept.at < keptMs;
        }

        /** This stream's kept playlist, given once; null when there is none (or it is too old). */
        synchronized Kept take(String channel, long now) {
            if (!has(channel, now)) return null;
            Kept given = kept;
            kept = null;
            return given;
        }

        synchronized void clear() {
            kept = null;
        }
    }

    /** Who has the VPN's playlist after channel was given one (throughVpn) or Twitch's own, when served had. */
    static String servedAfter(String served, String channel, boolean throughVpn) {
        if (throughVpn) return channel;
        return channel.equals(served) ? null : served;
    }
}
