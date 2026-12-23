package app.tikkamasalla.stremio.oneahead;

import android.util.Log;

/**
 * One answer to "may this background work run right now": the mod's background jobs (detector
 * job, text scan, listener decode, next-episode prepare, subtitle prefetch, head-first fetch)
 * share one device (4 slow cores, 32-bit process, one network link carried by the video
 * stream), so all of them ask here instead of each keeping its own start-up rule.
 *
 * <p>Pure logic over a clock and the player signals the bridge already reports (no player call,
 * no IO). The signals live in {@link Signals}: the app process writes them from the bridge poll
 * (OneAheadTrigger.notePlayer / noteSeek / notePlayerGone) and the :oneahead process receives
 * the same fields in the once-a-second player-state message (OneAheadTrigger.applyPlayerState),
 * so there is no extra channel between the processes.
 *
 * <p>Quiet windows (reason order buffering, seek, first15; first match is the reason logged; the listener has no first15):
 * <ul>
 * <li>buffering: while the player is BUFFERING and for {@link #BUFFER_RECOVER_MS} after it left it;</li>
 * <li>seek: {@link #SEEK_QUIET_MS} after a seek landed;</li>
 * <li>first15: {@link #FIRST_QUIET_MS} after the session (the item) started.</li>
 * </ul>
 * No live session (menus, external player, nothing playing) means no window. Playback speed is
 * not reported by the bridge, so it is not an input.
 *
 * <p>Kinds that are not delayed:
 * <ul>
 * <li>{@link Kind#DB_LOOKUP} and {@link Kind#CHAPTERS}: not background work; an early intro
 *     cannot be skipped without them, and they are a few KB of network.</li>
 * <li>{@link Kind#LISTENER}: its decode must keep up with the head of the file (an intro check needs
 *     the audio up to the intro's end plus a few seconds decoded before the playhead reaches the
 *     intro's start). It keeps its own 3 s warm-up and pace rule, is never slowed by first15, and is
 *     held to the paced rate ({@link #pacedOnly}) only while buffering (plus 5 s after) and for 3 s
 *     after a seek; it is never stopped by the governor.</li>
 * </ul>
 * {@link Kind#HEAD_FIRST} (the head-only fetch of the head-first work) is buffer-gated,
 * not time-gated: it is admitted as soon as the player's buffered-ahead reaches
 * {@link #LOW_BUFFER_MS} (fresh sample, age-adjusted), and pauses at once while the
 * player is buffering, inside the seek quiet window, or while the fresh buffer sits
 * below it (reason lowBuffer). Blind/stale/unknown buffer keeps the old
 * {@link #HEAD_FIRST_QUIET_MS} fail-safe window so an engine that never reports
 * buffering can never hammer the first fill.
 *
 * <p>Held work pauses at its own next safe point (it is never killed): the audio and text jobs
 * poll their PlaybackGuard before every range read and between decode windows or frames, the
 * listener between samples, NextPrep before its next step. Held work asks again; there is no queue.
 */
public final class PlaybackGovernor {
    private static final String TAG = "Governor";

    /** First seconds of a session: the player is still opening, the stream owns CPU and link. */
    public static final long FIRST_QUIET_MS = 15_000L;
    /** The head-first fetch may start this long after the session began (not while buffering). */
    public static final long HEAD_FIRST_QUIET_MS = 5_000L;
    /** A buffering player gets this long after it recovered before background work resumes. */
    public static final long BUFFER_RECOVER_MS = 5_000L;
    /** Quiet after a seek landed. */
    public static final long SEEK_QUIET_MS = 3_000L;
    /** A player report older than this means no live session. */
    public static final long STALE_MS = 10_000L;
    /** Playing-episode intro search treats buffered-ahead below this as genuinely low (distinct from AdaptivePace.HEALTHY_BUFFER_MS = 30 s). */
    public static final long LOW_BUFFER_MS = 5_000L;
    /** Media3 numbering (SkipPlayer.STATE_IDLE). */
    public static final int STATE_IDLE = 1;
    /** Media3 numbering (SkipPlayer.STATE_BUFFERING). */
    public static final int STATE_BUFFERING = 2;

    public static final String BUFFERING = "buffering";
    public static final String SEEK = "seek";
    public static final String FIRST15 = "first15";
    public static final String LOW_BUFFER = "lowBuffer";

    public enum Kind {
        /** One-ahead audio detector job (worker process): CPU, network, audio decoder. */
        DETECTOR("detector", false),
        /** Credits text scan (worker process): CPU, network, video decoder, ONNX. */
        TEXT_SCAN("textScan", false),
        /** Look-ahead listener decode (app process): CPU, audio decoder. Paced, not paused. */
        LISTENER("listener", false),
        /** NextPrep stream resolve and 64 KB link warm-up (app process): network. */
        NEXT_PREP("nextPrep", false),
        /** Next episode's subtitle list and top file (app process, inside the NextPrep worker): network. */
        SUB_PREFETCH("subPrefetch", false),
        /** Head-only fetch of the head-first work (earlier release than the others). */
        HEAD_FIRST("headFirst", false),
        /** Skip database lookups: exempt. */
        DB_LOOKUP("dbLookup", true),
        /** Embedded chapter reads: exempt. */
        CHAPTERS("chapters", true),
        /** Playing-episode intro search: early-release-only on fresh buffer >= LOW_BUFFER_MS (never later than DETECTOR). */
        PLAYING_INTRO("playingIntro", false);

        public final String label;
        final boolean exempt;

        Kind(String label, boolean exempt) {
            this.label = label;
            this.exempt = exempt;
        }
    }

    public interface Clock {
        long now();
    }

    public interface Sink {
        void line(String text);
    }

    /** The player facts the governor needs. Volatile: written on the main/poll thread, read anywhere. */
    public static final class Signals {
        public volatile boolean active;
        public volatile int state;
        public volatile boolean playing;
        public volatile long playerAtMs, sessionStartMs, lastSeekMs;
        /** When the player last entered BUFFERING, and when it last left it (0 while it still buffers or never did). */
        public volatile long bufStartMs, bufEndMs;
        /** Live health for the adaptive pace: buffered-ahead media (ms), cumulative dropped frames, playing-file bitrate (bps). -1 when not reported. */
        public volatile long bufferedMs = -1L, droppedFrames = -1L, playbackBitrateBps = -1L;
        /** Wall time of the last valid bufferedMs sample (0 = none), and stable anchor for the current low-buffer stretch. */
        public volatile long bufferedAtMs, lowBufStartMs;

        /** App process, once per bridge poll: the player state now. */
        public synchronized void onPlayer(int newState, long nowMs) {
            onPlayer(newState, newState != STATE_BUFFERING, nowMs);
        }

        /** App process, once per bridge poll: the player state and playing flag now. */
        public synchronized void onPlayer(int newState, boolean isPlaying, long nowMs) {
            if (sessionStartMs == 0) sessionStartMs = nowMs;
            if (newState == STATE_BUFFERING && state != STATE_BUFFERING) {
                bufStartMs = nowMs;
                bufEndMs = 0;
            } else if (newState != STATE_BUFFERING && state == STATE_BUFFERING) {
                bufEndMs = nowMs;
            }
            state = newState;
            playing = isPlaying;
            playerAtMs = nowMs;
            active = true;
        }

        public void onSeek(long nowMs) {
            lastSeekMs = nowMs;
        }

        /** The session is gone: the next one is a new item with a new start. */
        public synchronized void onGone() {
            active = false;
            sessionStartMs = 0;
            state = 0;
            playing = false;
            bufStartMs = 0;
            bufEndMs = 0;
            bufferedMs = -1L;
            bufferedAtMs = 0;
            lowBufStartMs = 0;
            droppedFrames = -1L;
            playbackBitrateBps = -1L;
        }

        /** Live metrics for the adaptive pace (once-a-second poll). -1 for any value not reported. Ignored while no session is active, so a late poll cannot restore the previous stream's values after onGone(). */
        public synchronized void applyMetrics(long bufferedMs, long droppedFrames, long bitrateBps) {
            applyMetrics(bufferedMs, droppedFrames, bitrateBps, playerAtMs);
        }

        /** Live metrics with explicit sample wall time (used for staleness and post-seek checks). */
        public synchronized void applyMetrics(long bufferedMs, long droppedFrames, long bitrateBps, long atMs) {
            if (!active) return;
            if (bufferedMs >= 0) {
                this.bufferedMs = bufferedMs;
                this.bufferedAtMs = atMs;
                if (bufferedMs < LOW_BUFFER_MS) {
                    if (lowBufStartMs == 0) lowBufStartMs = atMs > 0 ? atMs : playerAtMs;
                } else {
                    lowBufStartMs = 0;
                }
            }
            this.droppedFrames = droppedFrames;
            this.playbackBitrateBps = bitrateBps;
        }

        /** :oneahead process: the same fields as the app process sent them (metrics unknown: -1). */
        public synchronized void applyRemote(boolean activeNow, int stateNow, long at, long session,
                                             long seek, long bufStart, long bufEnd) {
            applyRemote(activeNow, stateNow, at, session, seek, bufStart, bufEnd, -1L, -1L, -1L);
        }

        /** :oneahead process: the same fields as the app process sent them, live metrics included. An inactive report clears all three, so the prior stream never leaks into the next episode. */
        public synchronized void applyRemote(boolean activeNow, int stateNow, long at, long session,
                                             long seek, long bufStart, long bufEnd,
                                             long bufferedNow, long droppedNow, long bitrateNow) {
            applyRemote(activeNow, stateNow, at, session, seek, bufStart, bufEnd,
                    bufferedNow, droppedNow, bitrateNow, stateNow != STATE_BUFFERING, bufferedNow >= 0 ? at : 0L);
        }

        /** :oneahead process: full state snapshot including playing flag and buffer sample wall time. */
        public synchronized void applyRemote(boolean activeNow, int stateNow, long at, long session,
                                             long seek, long bufStart, long bufEnd,
                                             long bufferedNow, long droppedNow, long bitrateNow,
                                             boolean playingNow, long bufferedAtNow) {
            active = activeNow;
            state = stateNow;
            playing = activeNow && playingNow;
            playerAtMs = at;
            sessionStartMs = session;
            lastSeekMs = seek;
            bufStartMs = bufStart;
            bufEndMs = bufEnd;
            if (!activeNow) {
                bufferedNow = -1L;
                droppedNow = -1L;
                bitrateNow = -1L;
                bufferedAtNow = 0L;
            }
            this.bufferedMs = bufferedNow;
            this.bufferedAtMs = bufferedNow >= 0 ? bufferedAtNow : 0L;
            if (bufferedNow >= 0 && bufferedNow < LOW_BUFFER_MS) {
                if (lowBufStartMs == 0) lowBufStartMs = this.bufferedAtMs > 0 ? this.bufferedAtMs : at;
            } else {
                lowBufStartMs = 0;
            }
            this.droppedFrames = droppedNow;
            this.playbackBitrateBps = bitrateNow;
        }
    }

    private static final PlaybackGovernor SHARED = new PlaybackGovernor(new Clock() {
        @Override public long now() {
            return System.currentTimeMillis();
        }
    }, new Signals());

    /** The process-wide governor (each process has its own, fed as described above). */
    public static PlaybackGovernor shared() {
        return SHARED;
    }

    private final Clock clock;
    private final Signals signals;
    private volatile Sink sink;
    // Window key last logged per kind (reason + anchor time): one hold line per window per kind.
    private final String[] logged = new String[Kind.values().length];

    public PlaybackGovernor(Clock clock, Signals signals) {
        this.clock = clock;
        this.signals = signals;
    }

    public Signals signals() {
        return signals;
    }

    /** Test seam: where hold lines go (null: the Android log). */
    public void setSink(Sink s) {
        sink = s;
    }

    /** True while playback is still inside its first 15 s. Unknown start (0 or less) counts as settled. */
    public static boolean inFirstWindow(long nowMs, long sessionStartMs) {
        return sessionStartMs > 0 && nowMs - sessionStartMs < FIRST_QUIET_MS;
    }

    /** The hold reason for the kind now, or null when it may run. Pure; no logging. */
    public String holdReason(Kind kind) {
        return holdReason(kind, clock.now());
    }

    String holdReason(Kind kind, long now) {
        long[] h = hold(kind, now);
        return h == null ? null : reasonOf(h[0]);
    }

    private static String reasonOf(long code) {
        return code == 1 ? BUFFERING : code == 2 ? SEEK : code == 4 ? LOW_BUFFER : FIRST15;
    }

    /**
     * {code, anchorMs, minRemainingMs} of the window holding this kind, or null. Code 1 buffering,
     * 2 seek, 3 first15, 4 lowBuffer. An exempt kind reports null; the listener is reported for buffering and seek only (it is paced, see pacedOnly).
     */
    private long[] hold(Kind kind, long now) {
        if (kind.exempt) return null;
        Signals s = signals;
        if (!s.active || now - s.playerAtMs > STALE_MS) return null;
        if (kind == Kind.PLAYING_INTRO) return holdPlayingIntro(s, now);
        return holdStandard(kind, s, now);
    }

    /**
     * Early-release-only rule for the playing-episode intro search: never holds later than DETECTOR.
     * Actively buffering holds with no recovery tail; a paused non-buffering player never holds;
     * blind/stale/unknown buffer keeps HEAD_FIRST windows; fresh post-seek buffer releases at
     * >= LOW_BUFFER_MS and holds with reason=lowBuffer (stable anchor) below it.
     */
    private long[] holdPlayingIntro(Signals s, long now) {
        if (holdStandard(Kind.DETECTOR, s, now) == null) return null;
        if (s.state == STATE_BUFFERING) return new long[]{1, s.bufStartMs, 0L};
        if (s.state == STATE_IDLE) return new long[]{1, s.sessionStartMs > 0 ? s.sessionStartMs : now, 0L};
        if (!s.playing) return null;
        long ageMs = s.bufferedAtMs > 0 ? now - s.bufferedAtMs : Long.MAX_VALUE;
        boolean freshBuf = s.bufferedMs >= 0 && ageMs >= 0 && ageMs <= 2_000L;
        if (!freshBuf) return holdStandard(Kind.HEAD_FIRST, s, now);
        if (s.lastSeekMs > 0 && now - s.lastSeekMs < SEEK_QUIET_MS && s.bufferedAtMs <= s.lastSeekMs) {
            return new long[]{2, s.lastSeekMs, SEEK_QUIET_MS - (now - s.lastSeekMs)};
        }
        if (s.bufferedMs - ageMs >= LOW_BUFFER_MS) return null;
        long anchor = s.lowBufStartMs > 0 ? s.lowBufStartMs : s.sessionStartMs;
        return new long[]{4, anchor, LOW_BUFFER_MS - Math.max(0L, s.bufferedMs - ageMs)};
    }

    private long[] holdStandard(Kind kind, Signals s, long now) {
        boolean head = kind == Kind.HEAD_FIRST;
        long recover = head ? 0L : BUFFER_RECOVER_MS;
        if (s.state == STATE_BUFFERING) return new long[]{1, s.bufStartMs, recover};
        if (s.bufEndMs > 0 && recover > 0 && now - s.bufEndMs < recover) {
            return new long[]{1, s.bufStartMs, recover - (now - s.bufEndMs)};
        }
        if (s.lastSeekMs > 0 && now - s.lastSeekMs < SEEK_QUIET_MS) {
            return new long[]{2, s.lastSeekMs, SEEK_QUIET_MS - (now - s.lastSeekMs)};
        }
        // The listener is not slowed by the session start: an intro check needs the audio up to the intro's
        // end decoded before the playhead reaches its start, so it keeps its own 3 s warm-up and pace rule.
        if (kind == Kind.LISTENER) return null;
        if (head) return holdHeadFirst(s, now);
        if (s.sessionStartMs > 0 && now - s.sessionStartMs < FIRST_QUIET_MS) {
            return new long[]{3, s.sessionStartMs, FIRST_QUIET_MS - (now - s.sessionStartMs)};
        }
        return null;
    }

    /**
     * SP-77g buffer rule for neighbour (reference) reads: a fresh buffered-ahead sample
     * (<= 2 s old, the once-a-second poll owns it) admits at once once its age-adjusted
     * level reaches {@link #LOW_BUFFER_MS} — including at 0 ms after the session start —
     * and holds with reason lowBuffer (stable anchor) while it sits below it, so a dip
     * pauses within one poll tick. Buffering and the seek quiet above still win. A
     * blind/stale/unknown sample keeps the old {@link #HEAD_FIRST_QUIET_MS} fail-safe
     * window instead of inventing a level (a dead poll must not pin yesterday's water).
     */
    private long[] holdHeadFirst(Signals s, long now) {
        long ageMs = s.bufferedAtMs > 0 ? now - s.bufferedAtMs : Long.MAX_VALUE;
        boolean freshBuf = s.bufferedMs >= 0 && ageMs >= 0 && ageMs <= 2_000L;
        if (freshBuf) {
            if (s.bufferedMs - ageMs >= LOW_BUFFER_MS) return null;
            long anchor = s.lowBufStartMs > 0 ? s.lowBufStartMs : s.sessionStartMs;
            return new long[]{4, anchor, LOW_BUFFER_MS - Math.max(0L, s.bufferedMs - ageMs)};
        }
        if (s.sessionStartMs > 0 && now - s.sessionStartMs < HEAD_FIRST_QUIET_MS) {
            return new long[]{3, s.sessionStartMs, HEAD_FIRST_QUIET_MS - (now - s.sessionStartMs)};
        }
        return null;
    }

    /**
     * True when the kind may run now. The listener always may (see {@link #pacedOnly}). A delay
     * logs {@code governor hold kind=<k> reason=<r> ms=<n>} once per window per kind, n being the
     * least time the hold still has to last (an open-ended buffering reports the recovery tail).
     */
    public boolean mayRun(Kind kind) {
        long now = clock.now();
        long[] h = hold(kind, now);
        if (h == null) return true;
        noteHold(kind, reasonOf(h[0]), h[1], h[2]);
        return kind == Kind.LISTENER;
    }

    /** True when the kind may run only at its paced rate: the listener while buffering (plus 5 s) and 3 s after a seek, never for first15. */
    public boolean pacedOnly(Kind kind) {
        if (kind != Kind.LISTENER) return false;
        long now = clock.now();
        long[] h = hold(kind, now);
        if (h == null) return false;
        noteHold(kind, reasonOf(h[0]), h[1], h[2]);
        return true;
    }

    /**
     * Logs a hold decided elsewhere (a caller that keeps its own start rule, e.g. the text scan's
     * first-15-s check) under the same once-per-window rule.
     */
    public void noteHold(Kind kind, String reason, long anchorMs, long ms) {
        String key = reason + ":" + anchorMs;
        synchronized (logged) {
            if (key.equals(logged[kind.ordinal()])) return;
            logged[kind.ordinal()] = key;
        }
        String line = "governor hold kind=" + kind.label + " reason=" + reason + " ms=" + ms;
        Sink s = sink;
        if (s != null) {
            s.line(line);
            return;
        }
        try {
            Log.i(TAG, line);
        } catch (Throwable ignored) {
            // Diagnostics only (PC runs without the Android log).
        }
    }

    /**
     * Blocks the calling worker thread (never the main thread) while the kind is held, up to
     * maxWaitMs, polling every 250 ms. True when it may run, false when the wait ran out or the
     * thread was interrupted (flag kept): the caller then goes on without the work or tries later.
     */
    public boolean awaitMayRun(Kind kind, long maxWaitMs) {
        long end = clock.now() + maxWaitMs;
        while (!mayRun(kind)) {
            if (clock.now() >= end) return false;
            try {
                Thread.sleep(250L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return true;
    }
}
