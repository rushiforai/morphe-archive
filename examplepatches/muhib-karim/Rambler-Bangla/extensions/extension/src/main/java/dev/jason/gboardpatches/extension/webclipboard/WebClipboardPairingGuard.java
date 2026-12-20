package dev.jason.gboardpatches.extension.webclipboard;

import java.net.InetAddress;
import java.util.*;

public final class WebClipboardPairingGuard {
    public static final int MAX_FAILED_ATTEMPTS = 5, MAX_TRACKED_SOURCES = 256;
    public static final long BLOCK_DURATION_MS = 60_000L, FAILURE_MEMORY_MS = 10L * 60_000L;
    private static final String UNKNOWN = "unknown";

    public interface Clock { long monotonicMs(); long wallMs(); }
    public interface BlockListener { void onSourceBlocked(String source, long blockedAtWallMs); }
    public enum Verdict { AUTHORIZED, REJECTED, BLOCKED }

    public static final class Decision {
        private static final Decision AUTHORIZED = new Decision(Verdict.AUTHORIZED, 0L), REJECTED = new Decision(Verdict.REJECTED, 0L);
        public final Verdict verdict; public final long retryAfterMs;
        private Decision(Verdict v, long r) { verdict = v; retryAfterMs = r; }
        public boolean isAuthorized() { return verdict == Verdict.AUTHORIZED; }
        public boolean isBlocked() { return verdict == Verdict.BLOCKED; }
        public int retryAfterSeconds() { return toSeconds(retryAfterMs); }
    }

    public static final class ActiveBlock {
        public final String source; public final long remainingMs;
        private ActiveBlock(String s, long r) { source = s; remainingMs = r; }
        public int remainingSeconds() { return toSeconds(remainingMs); }
    }

    private static final class SourceState { final Set<String> wrongAttempts = new HashSet<>(); boolean blocked; long blockedUntilMs, lastFailureMs; }
    private static final Clock SYSTEM_CLOCK = new Clock() {
        @Override public long monotonicMs() { return System.nanoTime() / 1_000_000L; }
        @Override public long wallMs() { return System.currentTimeMillis(); }
    };

    private final Object lock = new Object();
    private final Clock clock;
    private final Map<String, SourceState> sources = new LinkedHashMap<>();
    private final SourceState overflow = new SourceState();
    private volatile BlockListener blockListener;

    public WebClipboardPairingGuard() { this(SYSTEM_CLOCK); }
    public WebClipboardPairingGuard(Clock clock) { this.clock = clock == null ? SYSTEM_CLOCK : clock; }
    public void setBlockListener(BlockListener listener) { blockListener = listener; }

    public Decision authorize(InetAddress address, String expectedCode, String suppliedCode) {
        String source = sourceKey(address), supplied = suppliedCode == null ? "" : suppliedCode.trim();
        long blockedAtWallMs;
        synchronized (lock) {
            long now = clock.monotonicMs();
            SourceState state = sources.get(source);
            if (state == null && !hasRoom(now)) state = overflow;
            long rem = remainingBlockMs(state, now);
            if (rem > 0L) return new Decision(Verdict.BLOCKED, rem);
            if (supplied.isEmpty()) return Decision.REJECTED;
            if (WebClipboardPairingCodePolicy.matches(expectedCode, supplied)) return Decision.AUTHORIZED;
            forgetStale(state, now);
            if (state == null) state = admit(source, now);
            state.wrongAttempts.add(WebClipboardPairingCodePolicy.attemptIdentity(supplied));
            state.lastFailureMs = now;
            if (state.wrongAttempts.size() < MAX_FAILED_ATTEMPTS) return Decision.REJECTED;
            state.wrongAttempts.clear(); state.blocked = true; state.blockedUntilMs = now + BLOCK_DURATION_MS;
            blockedAtWallMs = clock.wallMs();
        }
        BlockListener l = blockListener;
        if (l != null) try { l.onSourceBlocked(source, blockedAtWallMs); } catch (Throwable ignored) {}
        return new Decision(Verdict.BLOCKED, BLOCK_DURATION_MS);
    }

    public List<ActiveBlock> activeBlocks() {
        List<ActiveBlock> blocks = new ArrayList<>();
        synchronized (lock) {
            long now = clock.monotonicMs();
            for (Map.Entry<String, SourceState> e : sources.entrySet()) {
                long rem = remainingBlockMs(e.getValue(), now);
                if (rem > 0L) blocks.add(new ActiveBlock(e.getKey(), rem));
            }
        }
        return Collections.unmodifiableList(blocks);
    }

    public static String sourceKey(InetAddress address) {
        byte[] b = address == null ? null : address.getAddress();
        if (b == null) return UNKNOWN;
        if (b.length == 4) return quad(b, 0);
        if (b.length != 16) return UNKNOWN;
        boolean mapped = true;
        for (int i = 0; i < 10; i++) if (b[i] != 0) { mapped = false; break; }
        if (mapped && (b[10] & 0xFF) == 0xFF && (b[11] & 0xFF) == 0xFF) return quad(b, 12);
        StringBuilder sb = new StringBuilder(24);
        for (int g = 0; g < 4; g++) sb.append(Integer.toHexString(((b[g * 2] & 0xFF) << 8) | (b[g * 2 + 1] & 0xFF))).append(':');
        return sb.append(":/64").toString();
    }

    private long remainingBlockMs(SourceState s, long now) {
        if (s == null || !s.blocked) return 0L;
        long rem = s.blockedUntilMs - now;
        if (rem <= 0L) { s.blocked = false; s.blockedUntilMs = 0L; return 0L; }
        if (rem > BLOCK_DURATION_MS) { s.blockedUntilMs = now + BLOCK_DURATION_MS; return BLOCK_DURATION_MS; }
        return rem;
    }

    private boolean hasRoom(long now) {
        if (sources.size() < MAX_TRACKED_SOURCES) return true;
        for (SourceState s : sources.values()) if (isDroppable(s, now)) return true;
        return false;
    }

    private SourceState admit(String source, long now) {
        if (sources.size() >= MAX_TRACKED_SOURCES) {
            for (Iterator<SourceState> it = sources.values().iterator(); it.hasNext(); ) if (isDroppable(it.next(), now)) { it.remove(); break; }
        }
        SourceState s = new SourceState(); sources.put(source, s); return s;
    }

    private boolean isDroppable(SourceState s, long now) {
        if (remainingBlockMs(s, now) > 0L) return false;
        forgetStale(s, now); return s.wrongAttempts.isEmpty();
    }

    private void forgetStale(SourceState s, long now) {
        if (s == null || s.wrongAttempts.isEmpty()) return;
        long idle = now - s.lastFailureMs;
        if (idle < 0L) s.lastFailureMs = now; else if (idle >= FAILURE_MEMORY_MS) s.wrongAttempts.clear();
    }

    private static String quad(byte[] b, int o) { return (b[o] & 0xFF) + "." + (b[o + 1] & 0xFF) + "." + (b[o + 2] & 0xFF) + "." + (b[o + 3] & 0xFF); }
    private static int toSeconds(long ms) { return ms <= 0L ? 0 : (int) Math.min(Integer.MAX_VALUE, (ms + 999L) / 1_000L); }
}
