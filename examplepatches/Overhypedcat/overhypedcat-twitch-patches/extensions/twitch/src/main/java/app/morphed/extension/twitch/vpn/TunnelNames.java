package app.morphed.extension.twitch.vpn;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import app.morphed.extension.twitch.patches.DebugLog;

/**
 * The addresses of host names for connections through one VPN server. A name is asked of the sources in their
 * order, each for a short while, until one answers. An answer for the VPN's place is kept as long as it says it
 * holds, for that server (the same name has other addresses elsewhere) and for the tunnels opened to it later too;
 * an answer from elsewhere (the phone's DNS: a last resort) is kept for this tunnel only. A source that failed is
 * left out for a while, so the names that follow don't each wait for it. An answer whose addresses all failed is
 * dropped, so the name is asked anew.
 */
final class TunnelNames {
    /** Somewhere to ask a name's addresses, for timeoutMs at most. */
    interface Source {
        IpStack.Dns.Answer ask(String host, int timeoutMs) throws IOException;
    }

    /** A source and what it's called in messages and the debug log. */
    static final class Named {
        final String name;
        final Source source;
        /** Whether its answers are the ones for the VPN's place (asked through the tunnel). */
        final boolean forPlace;

        Named(String name, boolean forPlace, Source source) {
            this.name = name;
            this.forPlace = forPlace;
            this.source = source;
        }
    }

    interface Clock {
        long now();
    }

    /** The longest one source is waited for: it is left behind when it takes longer, whatever it is doing. */
    static final int SOURCE_MS = 2000;
    /** With less time than this left, no further source is asked. */
    static final int MIN_MS = 200;
    /** A source that failed, with its whole time to answer in, is left out this long. */
    static final long REST_MS = 60_000;
    static final int MIN_TTL_S = 30, MAX_TTL_S = 600;

    private static final class Kept {
        final List<byte[]> addresses; // the one to try first at the front
        final long until;
        final boolean forPlace;
        final int failed; // how many of them failed since it was kept (they are the last ones)

        Kept(List<byte[]> addresses, long until, boolean forPlace, int failed) {
            this.addresses = addresses;
            this.until = until;
            this.forPlace = forPlace;
            this.failed = failed;
        }
    }

    /** The answers for a server's place, by server and host name: for every tunnel to it. */
    private static final Map<String, Kept> KEPT = new ConcurrentHashMap<>();

    private final String place;
    private final List<Named> sources;
    private final Clock clock;
    /** The answers from elsewhere, by host name: for this tunnel only. */
    private final Map<String, Kept> own = new ConcurrentHashMap<>();
    private final Map<String, Long> restUntil = new HashMap<>();

    TunnelNames(String place, List<Named> sources, Clock clock) {
        this.place = place;
        this.sources = sources;
        this.clock = clock;
    }

    private String key(String host) {
        return place + "|" + host.toLowerCase(Locale.ROOT);
    }

    /**
     * The host's IPv4 addresses, the one to try first at the front; IOException saying what each source said when
     * none gave any within timeoutMs.
     */
    List<byte[]> addresses(String host, int timeoutMs) throws IOException {
        byte[] literal = WgConfig.ipv4(host);
        if (literal != null) return Collections.singletonList(literal);
        String key = key(host);
        long started = clock.now();
        for (Map<String, Kept> map : Arrays.asList(KEPT, own)) {
            Kept kept = map.get(key);
            if (kept != null && kept.until > started) return kept.addresses;
        }
        long deadline = started + timeoutMs;
        StringBuilder why = new StringBuilder();
        for (Named named : toAsk(started)) {
            long asked = clock.now();
            int left = (int) Math.min(Integer.MAX_VALUE, deadline - asked);
            if (left < MIN_MS) {
                why.append(why.length() > 0 ? "; " : "").append("no time was left for ").append(named.name);
                break;
            }
            int share = Math.min(SOURCE_MS, left);
            String problem;
            try {
                IpStack.Dns.Answer answer = within(named, host, share);
                if (!answer.addresses.isEmpty()) {
                    List<byte[]> addresses = Collections.unmodifiableList(new ArrayList<>(answer.addresses));
                    long now = clock.now();
                    long until = now + Math.max(MIN_TTL_S, Math.min(answer.ttl, MAX_TTL_S)) * 1000L;
                    (named.forPlace ? KEPT : own).put(key, new Kept(addresses, until, named.forPlace, 0));
                    if (DebugLog.isOn()) DebugLog.log("VPN: " + host + " is " + text(addresses) + " (" + named.name + ", "
                            + (now - asked) + " ms)");
                    return addresses;
                }
                problem = "it has no IPv4 address"; // (the source answered: it isn't left out)
            } catch (IOException e) {
                problem = e.getMessage();
                // Left out only when it had its whole time: cut short by the little the caller had left, it may
                // well be fine, and leaving it out would send the next names to the sources after it.
                if (share >= SOURCE_MS) {
                    synchronized (restUntil) {
                        restUntil.put(named.name, clock.now() + REST_MS);
                    }
                }
            }
            if (DebugLog.isOn()) DebugLog.log("VPN: " + named.name + " gave no address of " + host + " after "
                    + (clock.now() - asked) + " ms of " + share + ": " + problem);
            why.append(why.length() > 0 ? "; " : "").append(named.name).append(": ").append(problem);
        }
        throw new IOException(host + " couldn't be looked up (" + why + ")");
    }

    /**
     * The source's answer, waited for at most timeoutMs: a source's own limits are for each of its steps (connecting,
     * each read), so one that keeps getting a little can take several times as long. It is left behind then.
     */
    private static IpStack.Dns.Answer within(Named named, String host, int timeoutMs) throws IOException {
        FutureTask<IpStack.Dns.Answer> task = new FutureTask<>(() -> named.source.ask(host, timeoutMs));
        Thread thread = new Thread(task, "TwitchMorphed-tunnel-dns");
        thread.setDaemon(true);
        thread.start();
        try {
            return task.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            task.cancel(true); // (its waits end when interrupted)
            throw new IOException("no answer in " + timeoutMs + " ms");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof IOException) throw (IOException) cause;
            throw new IOException(String.valueOf(cause), cause);
        } catch (InterruptedException e) {
            task.cancel(true);
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted");
        }
    }

    /** The sources not left out now, in their order; all of them when every one is (something has to be asked). */
    private List<Named> toAsk(long now) {
        List<Named> out = new ArrayList<>();
        synchronized (restUntil) {
            for (Named named : sources) {
                Long until = restUntil.get(named.name);
                if (until == null || until <= now) out.add(named);
            }
        }
        return out.isEmpty() ? sources : out;
    }

    /**
     * A connection to this address of the host failed: its other addresses are tried before it from now on. Once
     * every one of them failed the answer is dropped, so the name is asked anew; when that answer wasn't one for
     * the VPN's place, of every source again (those for its place too, though they failed a moment ago).
     */
    void failed(String host, byte[] address) {
        String key = key(host);
        for (Map<String, Kept> map : Arrays.asList(KEPT, own)) {
            boolean[] dropped = new boolean[1], elsewhere = new boolean[1];
            map.computeIfPresent(key, (k, kept) -> {
                List<byte[]> reordered = new ArrayList<>();
                boolean had = false;
                for (byte[] other : kept.addresses) {
                    if (Arrays.equals(other, address)) had = true;
                    else reordered.add(other);
                }
                if (!had) return kept;
                if (kept.failed + 1 >= kept.addresses.size()) {
                    dropped[0] = true;
                    elsewhere[0] = !kept.forPlace;
                    return null;
                }
                reordered.add(address);
                return new Kept(Collections.unmodifiableList(reordered), kept.until, kept.forPlace, kept.failed + 1);
            });
            if (dropped[0] && DebugLog.isOn()) DebugLog.log("VPN: every address of " + host + " failed, it is looked up anew");
            if (elsewhere[0]) {
                synchronized (restUntil) {
                    restUntil.clear();
                }
            }
        }
    }

    /** Every kept answer for a server's place forgotten (for tests: they are kept for the whole process). */
    static void forgetAll() {
        KEPT.clear();
    }

    static String text(byte[] address) {
        return (address[0] & 0xff) + "." + (address[1] & 0xff) + "." + (address[2] & 0xff) + "." + (address[3] & 0xff);
    }

    static String text(List<byte[]> addresses) {
        StringBuilder out = new StringBuilder();
        for (byte[] address : addresses) out.append(out.length() > 0 ? ", " : "").append(text(address));
        return out.toString();
    }
}
