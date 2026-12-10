package app.morphed.extension.twitch.unlock;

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
}
