package app.morphed.extension.twitch.unlock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.morphed.extension.twitch.vpn.WgConfig;

/**
 * The VPN servers the stream kept running out of video through, left alone for a while: a free server's speed changes
 * with how busy it is (one a stream froze on was fast an hour later).
 */
final class SlowServers {
    static final long KEPT_MS = 10 * 60_000;

    private final Map<String, Long> until = new HashMap<>();

    synchronized void mark(String name, long now) {
        until.put(name, now + KEPT_MS);
    }

    synchronized boolean isSlow(String name, long now) {
        Long end = until.get(name);
        if (end == null) return false;
        if (end > now) return true;
        until.remove(name);
        return false;
    }

    synchronized void forget(String name) {
        until.remove(name);
    }

    synchronized void clear() {
        until.clear();
    }

    /** The configs not marked slow, in their order. */
    List<WgConfig> usable(List<WgConfig> configs, long now) {
        List<WgConfig> out = new ArrayList<>();
        for (WgConfig config : configs) if (!isSlow(config.name, now)) out.add(config);
        return out;
    }

    /** How long until the first slow server is tried again (0: none is slow). */
    synchronized long leftMs(long now) {
        long least = Long.MAX_VALUE;
        for (long end : until.values()) if (end > now) least = Math.min(least, end - now);
        return least == Long.MAX_VALUE ? 0 : least;
    }
}
