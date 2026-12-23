package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.PaceRate;

import java.util.Locale;

/**
 * The read pace of the next-episode job, between a floor and a ceiling, from the player's health.
 * Pure logic over a clock and a {@link Health} (no player call, no IO), so a test drives it with a
 * simulated clock. The bytes read never change, only how fast: HttpRangeSource keeps its
 * bytes-over-elapsed rule and asks here for the rate that prices the next bytes.
 *
 * <p>Rate rules (first match wins):
 * <ul>
 * <li>an external player is playing: the floor. A blind engine while playing is judged by its
 *     advancing position (below), and while paused by the paused rule (below);</li>
 * <li>no live player session (menus, nothing playing): the ceiling, nothing to disturb (the viewer
 *     yield in the guard still stops the reads while the menus are in use);</li>
 * <li>a rebuffer, a dropped-frame burst, a stalled playhead or one advancing under
 *     {@link #POS_WINDOW_MIN_RATIO}x over {@link #POS_WINDOW_MS}: the floor for {@link #HOLD_MS},
 *     logged, counted;</li>
 * <li>at least {@link #HEALTHY_BUFFER_MS} buffered ahead (when the engine reports it): the ceiling;</li>
 * <li>the engine cannot report buffering (blind) and no position crosses either: the floor.
 *     A blind engine whose position crosses is judged by that position (next rule);</li>
 * <li>playing: the floor until {@link #HEALTHY_MS} passed with no buffering, seek, session start or
 *     hold, then +{@link #STEP_BPS} every {@link #STEP_MS} up to the ceiling (a resume after a long
 *     pause starts that count again). For a blind engine the healthy time is the playhead advancing
 *     at about 1x without a stall;</li>
 * <li>paused or stopped: the same ramp for {@link #PAUSE_SETTLE_MS}, then the ceiling once the
 *     {@link #HEALTHY_MS} of quiet are behind. This applies even when the engine cannot report
 *     buffering: a paused player consumes nothing, so the invisible rebuffer signal is not needed
 *     here; on resume the playing rule below returns the rate to the floor at once.</li>
 * </ul>
 * The Port player reports BUFFERING only before its duration is known, so its rebuffer signal never
 * crosses; its position does (once a second with the player state), and a playhead that stops
 * advancing while playing stands in for the missing rebuffer. The live metrics ride the same
 * once-a-second state bundle whenever the app reports them (-1 while it does not, and the quiet
 * time since the last event stands in then).
 * The quiet-start window is not here: the guard's governor hold stops every read in the first 15 s
 * and after a buffering or a seek, and the rate stays at the floor for the first minute as well.
 *
 * <p>Measured mode: unpaced probe requests (the reader runs them via {@link #wantsProbe()})
 * estimate the link's real throughput; the healthy ceiling then is that estimate minus a
 * reserve of twice the playing file's bitrate, hard-capped, reached after 10 s of health.
 * Without an estimate every rate above is exactly the fixed 4-to-10 MB/s behaviour.
 */
public final class AdaptivePace implements PaceRate {
    public static final long FLOOR_BPS = OneAheadPlanner.PACE_INTERNAL_BPS;
    public static final long CEILING_BPS = OneAheadPlanner.PACE_CEILING_BPS;
    public static final long STEP_BPS = 1_000_000L;
    public static final long STEP_MS = 10_000L;
    /** Playing this long with no buffering event before the rate leaves the floor. */
    public static final long HEALTHY_MS = 60_000L;
    /** Floor time after a rebuffer or a dropped-frame burst. */
    public static final long HOLD_MS = 60_000L;
    /** A pause must have lasted this long (the player fills its buffer meanwhile) before the ceiling. */
    public static final long PAUSE_SETTLE_MS = 10_000L;
    /** This many dropped frames inside {@link #DROP_WINDOW_MS} is a burst. */
    public static final long DROP_BURST = 5;
    public static final long DROP_WINDOW_MS = 10_000L;
    /** Buffered ahead this much (when reported) is healthy: the ceiling without the minute of quiet. */
    public static final long HEALTHY_BUFFER_MS = 30_000L;
    /** The playhead not advancing this long while playing is a stall (the missing rebuffer event). */
    public static final long STALL_MS = 2_000L;
    /** A position step counts as advancing only past this much media (report jitter is smaller). */
    static final long POS_ADVANCE_MS = 200L;
    /** Advance speed (media per wall time) accepted as playing; outside it the position jumped. */
    static final double POS_MIN_RATIO = 0.4, POS_MAX_RATIO = 2.5;
    /** Window over which the mean advance speed is judged too, so a stutter no single step condemns still floors. */
    static final long POS_WINDOW_MS = 8_000L;
    /** Mean advance over {@link #POS_WINDOW_MS} under this is a stuttering playhead, not healthy playback. */
    static final double POS_WINDOW_MIN_RATIO = 0.75;
    /** Guard against a wild throughput estimate, however fast one probe looked. */
    public static final long HARD_CEILING_BPS = 40_000_000L;
    /** Playback bitrate assumed when the playing file's size and duration are unknown. */
    static final long ASSUMED_BITRATE_BPS = 4_000_000L;
    /** An unpaced probe runs until this many bytes have crossed, then it becomes one sample. */
    static final long PROBE_BYTES = 4_000_000L;
    /** A throughput sample older than this no longer prices the limit: probe again. */
    static final long PROBE_STALE_MS = 300_000L;
    /** The first samples of a job are taken close together: a first probe on a new connection reads low
     * (slow start; device 2026-11-20: 5.0 MB/s, then 10.6 and 14.3), so one sample must not price five minutes. */
    static final int EARLY_SAMPLES = 3;
    /** Throughput samples kept; the estimate is their median. */
    static final int SAMPLES_KEPT = 5;
    /** With a measured estimate, this much healthy playback leaves the floor (60 s without one). */
    static final long MEASURED_HEALTHY_MS = 10_000L;
    /** Buffered-ahead loss past this inside {@link #BUFFER_SHRINK_WINDOW_MS} while above the floor floors. */
    static final long BUFFER_SHRINK_MS = 5_000L;
    static final long BUFFER_SHRINK_WINDOW_MS = 10_000L;
    /**
     * SP-67a1: while the player reports this much buffered-ahead media, bulk reads run
     * uncapped (the 4/10 MB/s static limit cost 62-130 s of pace-waits per round-XX job
     * while buffers sat at 27-103 s; only Merlin dipped, to 5.9 s). Centre of the
     * 15-20 s band, 8.7 s below the lowest non-dip round sample (Mindhunter 26.8 s).
     */
    public static final long SP67A1_UNCAPPED_MS = 18_000L;
    /**
     * SP-67a1: at or below this much buffered-ahead, reads drop to the existing floor
     * (cf {@link PlaybackGovernor#LOW_BUFFER_MS}). Centre of the 5-8 s band, ~1.1 s
     * above Merlin's 5.9 s round-XX dip, ~20 s below every other job's minimum.
     * The 11 s gap to {@link #SP67A1_UNCAPPED_MS} is the hysteresis band (no flapping).
     */
    public static final long SP67A1_FLOOR_MS = 7_000L;
    /** A buffer sample older than this (or dated in the future) never arms: the 1 Hz
     * poll owns the sample, and a stalled poll must not pin yesterday's high water. */
    static final long SP67A1_STALE_MS = 3_000L;
    /** After a guard wait aborts a probe, no new unpaced probe starts for this long (playback was fragile). */
    public static final long GUARD_PROBE_COOLDOWN_MS = 30_000L;

    /** The player facts the pace needs. Worker process: the once-a-second state from the app. */
    public interface Health {
        /** A fresh player report exists (a session is running). */
        boolean live(long nowMs);

        /** An external player is playing. */
        boolean externalPlaying();

        /** The engine cannot report buffering mid-playback (Port player): no health, so the floor. */
        boolean blind();

        /** Media3 numbering. */
        int state();

        /** isPlaying: ready and playWhenReady. */
        boolean playing();

        long sessionStartMs();

        long lastSeekMs();

        long bufStartMs();

        long bufEndMs();

        /** Cumulative dropped video frames of the session, or -1 when not reported. */
        long droppedFrames();

        /** Playhead position in ms, or -1 when it does not cross. It crosses for every engine. */
        default long positionMs() { return -1L; }

        /** Buffered-ahead media in ms, or -1 when not reported (no SkipPlayer accessor today). */
        default long bufferedMs() { return -1L; }

        /** Wall time of the last valid bufferedMs sample (0 = none / unknown age). */
        default long bufferedAtMs() { return -1L; }

        /** The playing file's own bitrate (its size over its duration), or -1 when unknown. */
        default long playbackBitrateBps() { return -1L; }

        /** SP-91: true while an early-start job waits for the player to open (blocks unpaced probes and floors rate). */
        default boolean opening() { return false; }
    }

    private final PlaybackGovernor.Clock clock;
    private final Health health;
    private final PlaybackGovernor.Sink sink;

    private boolean started, wasBuffering, wasPaused;
    private long seenBufStart, lastDropped = -1, dropWinStart, dropWinBase;
    private long holdUntil, lastEventMs, pausedSince, playingSince, lastRate;
    // Playhead tracking (worker state arrives once a second; pace samples read the latest copy).
    // Wall times use -1 as "unset": 0 is a real clock reading (the fake clock of the self-test starts there).
    private long lastPosMs = -1, lastPosWallMs = -1, lastAdvanceWallMs = -1, healthySinceMs = -1, posQuietMs;
    private long prevPosMs = -1, prevPosWallMs = -1; // the previous sample, for the single-interval jump test
    private long winPosMs = -1, winWallMs = -1; // the start of the mean-advance window
    // Per-file statistics (reset by beginFile).
    private long statBytes, statIntroBytes, statSp67a1Bytes, statMin, statMax, heldMs, dropsToFloor, lastSample;
    private double statWeighted;
    private boolean heldNow;
    // Measured link throughput: the last unpaced samples and their median (never persisted to disk).
    // lastKnownEstimateBps seeds cross-job fastPass step-0 admission on this box without polluting
    // per-job estimateBps (per-chunk bytesPerSec still requires this job's own fresh probe + settle).
    private static volatile long lastKnownEstimateBps;
    private final long[] samples = new long[SAMPLES_KEPT];
    private int sampleCount, sampleNext;
    private long estimateBps, lastSampleAtMs = -1, maxSampleBps;
    private boolean probing;
    private long probeBytes, probeNetNs;
    /** Paced bytes since the last sample: an early re-probe waits for one probe's worth of normal traffic. */
    private long pacedSinceSample;
    // Buffered-ahead baseline for the shrink reaction (reset with the position tracker).
    private long bufBaseMs = -1, bufBaseWallMs = -1, lastShrinkIgnoreWallMs = -1;
    /** A guard wait aborted the in-flight probe at this wall time (0: none): no new probe until the cooldown passes. */
    private long noProbeUntilMs;
    /** Intro-search bypass: armed per read by the runner while searching for the PLAYING episode's intro. */
    private boolean introSearch;
    /** Diagnostic label for the currently armed intro-search phase (target-head, proxy-head, ref-head-1/2, align-20s). */
    private String introPhase = "target-head";
    /** Expected intro end in ms (playhead positionMs units), or -1 when unknown: unknown fails safe (stays paced). */
    private long introExpectedEndMs = -1L;
    /** The unlimited line was already logged for the current file (one line per file, not per 64 KB chunk). */
    private boolean introSearchLogged;
    /**
     * Unpaced byte budget for the whole job (one budget per job: filled once on the first
     * qualifying arm via {@code introEverArmed}, never refilled on a later arm or {@link #beginFile},
     * so spent budget genuinely survives the disarm between the fastPass and target-head arms).
     * 16 probe samples (~64 MB at PROBE_BYTES=4 MB): far below a head fetch, far above one probe.
     * When {@code bufferedMs < 0} while playing (no buffer-shrink feedback), capped tighter at
     * {@link #INTRO_UNKNOWN_BUF_BUDGET_BYTES} (1/4 = 16 MB). Time-boxed beside it by
     * {@link #INTRO_ARM_MAX_MS} per qualifying arm so a thin link cannot saturate in wall time.
     */
    static final long INTRO_BUDGET_BYTES = PROBE_BYTES * 16;
    /** Tighter per-job byte cap while playing with unknown buffer (no shrink feedback). */
    static final long INTRO_UNKNOWN_BUF_BUDGET_BYTES = INTRO_BUDGET_BYTES / 4;
    /** Unpaced bytes left in this job's intro budget (<= 0: the bypass stays paced). */
    private long introBudgetLeft;
    /** Unpaced bytes already spent while playing with unknown buffer (capped at INTRO_UNKNOWN_BUF_BUDGET_BYTES). */
    private long introUnknownBufSpent;
    /** True once the first qualifying arm filled {@link #introBudgetLeft} (prevents 2x per-job refill). */
    private boolean introEverArmed;
    /** Wall time of the current arm (clock.now(), -1 = never armed/disarmed): the bypass also closes this long after the arm. */
    private long introArmMs = -1L;
    /** Per-job latch: once playback proves fragile from above the floor (event()), the intro burst stays off. */
    private boolean introKilled;
    /** True iff the last bytesPerSec call returned 0 via the intro-search bypass (feeds trackBufferShrink). */
    private boolean lastIntroUnpaced;
    /** True iff the last bytesPerSec call returned 0 via the SP-67a1 buffer arm (feeds trackBufferShrink). */
    private boolean lastSp67a1Unpaced;
    /**
     * SP-67a1 sticky arm across the hysteresis band: "uncapped" once buf reached
     * {@link #SP67A1_UNCAPPED_MS}, "floor" once buf fell to {@link #SP67A1_FLOOR_MS},
     * "" until either arm latches. Job-scoped (the pace is built per job).
     */
    private String sp67a1Sticky = "";
    /** SP-67a1 arm of the last logged `sp67a1 pace arm=` line ("": none yet). */
    private String sp67a1Emitted = "";
    /** Intro-unpaced bytes not yet excluded from pacedSinceSample in noteRequest(..., unpaced=false). */
    private long introUnpacedPending;
    /** Wall cap per arm beside the byte cap (estimate): the 45 s first-step fetch, so a ~1 MB/s
     * link saturates at most ~45 s (not ~64 s for the whole byte budget) while playing. */
    static final long INTRO_ARM_MAX_MS = 45_000L;

    public AdaptivePace(PlaybackGovernor.Clock clock, Health health, PlaybackGovernor.Sink sink) {
        this.clock = clock;
        this.health = health;
        this.sink = sink;
    }

    /** Clears the cross-job seeded link estimate (self-tests only). */
    static void resetLastKnownEstimateForTest() {
        lastKnownEstimateBps = 0L;
    }

    /** A new file starts: its statistics line covers only its own bytes. */
    public synchronized void beginFile() {
        statBytes = 0;
        statIntroBytes = 0;
        statSp67a1Bytes = 0;
        statWeighted = 0;
        statMin = Long.MAX_VALUE;
        statMax = 0;
        heldMs = 0;
        dropsToFloor = 0;
        lastSample = 0;
        probing = false;
        probeBytes = 0;
        probeNetNs = 0;
        if (!lastIntroUnpaced && !lastSp67a1Unpaced) {
            bufBaseMs = -1;
            bufBaseWallMs = -1;
        }
        introSearchLogged = false;
        introUnpacedPending = 0;
    }

    /**
     * Arms the intro-search bypass for the next reads (playing-episode target head only).
     * The bypass itself lives in {@link #bytesPerSec}: while armed, with a healthy buffer
     * (see {@link #probeBlocked}) and the playhead still before the expected intro end,
     * the read runs unpaced (returns 0, never sleeps) with one
     * {@code pace=unlimited why=intro-search} line per file. Off by default: every
     * existing rate is byte-identical.
     */
    public synchronized void setIntroSearch(boolean active) {
        setIntroSearch(active, -1L);
    }

    /** Same bypass with the expected intro end in ms (positionMs units); -1 keeps it unknown. */
    public synchronized void setIntroSearch(boolean active, long expectedEndMs) {
        setIntroSearchInternal(active, expectedEndMs, "target-head", false);
    }

    /** SP-41w: same bypass with a phase label, logging the numbered pace arm decision once per arm. */
    public synchronized void setIntroSearch(boolean active, long expectedEndMs, String phase) {
        setIntroSearchInternal(active, expectedEndMs, phase == null || phase.isEmpty() ? "target-head" : phase, true);
    }

    private void setIntroSearchInternal(boolean active, long expectedEndMs, String phase, boolean logDecision) {
        introSearch = active;
        introExpectedEndMs = expectedEndMs;
        introPhase = active ? phase : "target-head";
        if (!active) {
            introSearchLogged = false;
            introUnpacedPending = 0;
        }
        // One byte budget per job: filled once on the first qualifying arm (active with a known
        // end, before any from-above fragility event latched introKilled). Later qualifying arms
        // refresh introArmMs without refilling introBudgetLeft, so spent budget survives the
        // fastPass/head disarm between arms.
        if (active && expectedEndMs >= 0 && !introKilled) {
            if (!introEverArmed) {
                introBudgetLeft = INTRO_BUDGET_BYTES;
                introEverArmed = true;
            }
            introArmMs = clock.now();
        } else {
            introArmMs = -1L;
        }
        if (active && logDecision && sink != null) {
            long now = clock.now();
            long rate = rateAt(now);
            boolean elig = introSearchEligible(now, false);
            long buf = -1L, pos = -1L;
            try { buf = health.bufferedMs(); } catch (RuntimeException ignored) { buf = -1L; }
            try { pos = health.positionMs(); } catch (RuntimeException ignored) { pos = -1L; }
            sink.line(String.format(Locale.ROOT,
                    "oneahead pace decision=intro-arm phase=%s eligible=%s bufMs=%d posMs=%d expectedMs=%d budgetKB=%d est=%.1f limit=%.1f",
                    introPhase, elig, buf, pos, introExpectedEndMs, effectiveIntroBudgetLeft() / 1024L,
                    estimateBps / 1e6, rate / 1e6));
        }
    }

    synchronized boolean introSearchArmed() {
        return introSearch;
    }

    /** Unpaced bytes left in this job's intro budget. */
    synchronized long introBudgetLeft() {
        return introBudgetLeft;
    }

    /** SP-39: latest playhead position in ms, or -1 when it does not cross.
     * Small accessor over Health.positionMs(); null/startup fails closed in the caller. */
    public synchronized long playheadMs() {
        try { return health.positionMs(); } catch (RuntimeException ignored) { return -1L; }
    }

    /** Atomic snapshot of per-chunk eligibility, step-0 admission eligibility, remaining effective budget,
     * current adaptive limit, and measured/seeded link estimate. */
    static final class IntroPeek {
        final boolean eligible;
        final boolean admissionEligible;
        final long budgetLeft;
        final long limitBps;
        final long estimateBps;

        IntroPeek(boolean eligible, boolean admissionEligible, long budgetLeft, long limitBps, long estimateBps) {
            this.eligible = eligible;
            this.admissionEligible = admissionEligible;
            this.budgetLeft = budgetLeft;
            this.limitBps = limitBps;
            this.estimateBps = estimateBps;
        }
    }

    /** Effective unpaced bytes still available under the current health state (unknown-buffer cap when playing blind). */
    private long effectiveIntroBudgetLeft() {
        long left = Math.max(0L, introBudgetLeft);
        if (left <= 0) return 0L;
        try {
            boolean playing = health.playing();
            long buf = health.bufferedMs();
            if (playing && buf < 0) {
                return Math.min(left, Math.max(0L, INTRO_UNKNOWN_BUF_BUDGET_BYTES - introUnknownBufSpent));
            }
            return left;
        } catch (RuntimeException ignored) {
            return 0L;
        }
    }

    /** Non-charging eligibility check on the pace's injected clock (refreshes pause/hold state first). */
    synchronized boolean introSearchEligible() {
        long now = clock.now();
        rateAt(now);
        return introSearchEligible(now, false);
    }

    /** Atomic snapshot on the pace's injected clock: refreshes pause/hold state, then reads per-chunk
     * eligibility, admission eligibility (deferring only the unknown-buffer measured/settle clause),
     * effective remaining budget, current effective adaptive limit, and measured (or cross-job seeded) link estimate. */
    synchronized IntroPeek introPeek() {
        long now = clock.now();
        long rate = rateAt(now);
        boolean eligible = introSearchEligible(now, false);
        boolean admissionEligible = introSearchEligible(now, true);
        long peekEst = estimateBps > 0 ? estimateBps : lastKnownEstimateBps;
        long limit = (peekEst > 0 && peekEst < rate) ? peekEst : rate;
        return new IntroPeek(eligible, admissionEligible, effectiveIntroBudgetLeft(), limit, peekEst);
    }

    /**
     * True while the reader should run unpaced so the link shows its real speed: no sample yet,
     * a probe already running, or the last sample is stale. Calling this starts the probe.
     * Never unpaced while playback needs the floor (buffering, inside a hold, external player).
     */
    @Override
    public synchronized boolean wantsProbe() {
        long now = clock.now();
        if (probeBlocked(now)) return false;
        if (now < noProbeUntilMs) return false; // a guard wait aborted the last probe: let playback settle first
        if (probing) return true;
        if (lastSampleAtMs >= 0) {
            if (sampleCount < EARLY_SAMPLES) {
                if (pacedSinceSample < PROBE_BYTES) return false; // not back to back: let paced traffic through first
            } else if (now - lastSampleAtMs <= PROBE_STALE_MS) {
                return false;
            }
        }
        probing = true;
        probeBytes = 0;
        probeNetNs = 0;
        return true;
    }

    /** A probe never runs unpaced while playback needs the floor: buffering, inside a hold
     * (every drop that raises {@code dropsToFloor} arms {@code holdUntil}), an external player,
     * or playing short of buffer ({@code bufferedMs} known and below healthy). Unknown buffer
     * (-1, as prod reports today) never blocks; an idle/paused player is safe to probe. */
    private boolean probeBlocked(long now) {
        try {
            if (health.opening()
                    || health.externalPlaying()
                    || health.state() == PlaybackGovernor.STATE_BUFFERING
                    || now < holdUntil) return true;
            long buf = health.bufferedMs();
            return health.playing() && buf >= 0 && buf < HEALTHY_BUFFER_MS;
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    // ---- SP-134: our own read brake against a player that is already safe ----------------------------
    // TV round ZTf, Darker Than Black S1E2: 4 s after the first picture the player held 26.9 s of media and was
    // gaining about 10 s per second, and the quick search's first read of the small stand-in copy (6.3 MB) took
    // 7.0 s: "sp67a1 pace arm=hold bufMs=26946 why=first15", and the intro-search lift was closed because it shared
    // the probes' 30 s buffer floor ("eligible=false bufMs=13225" on Shadows House). The next 27 MB came at 2.4-3.5
    // MB/s; seconds later the same link did 5.4 MB/s uncapped. 19 of the 41 s from the stream pick to the delivered
    // opening were this brake. Both rules protect the player's first fill; neither is needed once the player
    // holds a known buffer and plays.
    /** Buffered-ahead from which the intro-search lift may run (the probes keep HEALTHY_BUFFER_MS). Above the
     * SP-67a1 floor mark, so the lift ends before bulk reads would drop to the floor; a shrinking buffer still
     * ends it for the job (trackBufferShrink -> event). */
    static final long INTRO_MIN_BUFFER_MS = 10_000L;

    /** The intro-search lift's own block: probeBlocked with the lift's buffer floor. Fails closed. */
    private boolean introBlocked(long now) {
        try {
            if (health.opening()
                    || health.externalPlaying()
                    || health.state() == PlaybackGovernor.STATE_BUFFERING
                    || now < holdUntil) return true;
            long buf = health.bufferedMs();
            return health.playing() && buf >= 0 && buf < INTRO_MIN_BUFFER_MS;
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    /** True when the first-15 s hold of the SP-67a1 arm gives way: the player is playing past position 0 with a
     * known buffer at or above the uncapped mark, so its first fill is over. Fails closed. */
    private boolean firstWindowYields(long buf) {
        try {
            return buf >= SP67A1_UNCAPPED_MS && health.playing() && health.positionMs() > 0;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    /**
     * The one intro-search rule: armed by the runner for the PLAYING episode's own target-head
     * read only, while that episode still has no intro answer. Unpaced only with a healthy
     * buffer ({@link #probeBlocked} false wins), a live session past its seek quiet, a known
     * expected intro end with the playhead past 0 and still before it, a settled player (playing
     * with known healthy buffer, OR with unknown buffer only after measured spare above a known
     * playback-bitrate reserve AND {@link #MEASURED_HEALTHY_MS} of steady playhead advance; or
     * paused long enough that the player has filled its buffer — never at pos 0, where the first
     * fill owns the link), and byte + wall budget left in the arm. Unknown expected stays paced;
     * any health-feed exception fails closed. Probe bytes are never charged here (the probing
     * branch in {@link #bytesPerSec} prices first), and intro-unpaced burst bytes are excluded
     * from {@code pacedSinceSample} in {@link #noteRequest} so they do not trigger extra early
     * probes. Any fragility {@link #event} latches {@code introKilled} for the rest of the job so
     * even a later arm never refills.
     */
    synchronized boolean introSearchEligible(long now) {
        return introSearchEligible(now, false);
    }

    private boolean introSearchEligible(long now, boolean forAdmission) {
        if (!introSearch) return false;
        if (introKilled) return false;
        if (introBlocked(now)) return false;
        if (now < noProbeUntilMs) return false; // a guard wait aborted the last probe: let playback settle first
        if (introExpectedEndMs < 0) return false; // unknown end: fail safe, stay paced
        if (introBudgetLeft <= 0) return false; // budget spent: the remainder of the read paces
        if (introArmMs < 0 || now < introArmMs || now - introArmMs > INTRO_ARM_MAX_MS) return false; // wall cap beside the byte cap
        try {
            if (!health.live(now)) return false;
            long lastSeek = health.lastSeekMs();
            if (lastSeek > 0 && now - lastSeek < PlaybackGovernor.SEEK_QUIET_MS) return false;
            long pos = health.positionMs();
            if (pos < 0 || pos >= introExpectedEndMs) return false;
            if (pos == 0) return false; // first fill owns the link (preparing or just-started playing)
            boolean playing = health.playing();
            if (playing) {
                long buf = health.bufferedMs();
                if (buf < 0) {
                    if (introUnknownBufSpent >= INTRO_UNKNOWN_BUF_BUDGET_BYTES) return false;
                    if (!forAdmission && (estimateBps <= reserveBps() || health.playbackBitrateBps() <= 0
                            || healthySinceMs < 0 || now - healthySinceMs < MEASURED_HEALTHY_MS
                            || lastSampleAtMs < 0 || now < lastSampleAtMs
                            || now - lastSampleAtMs > PROBE_STALE_MS)) return false;
                }
            } else {
                // Paused/stopped: only a settled pause (the player filled its buffer meanwhile)
                // may burst; a fresh pause competes with the resume fill. wasPaused/pausedSince
                // are maintained by rateAt, which bytesPerSec and introPeek run before this check.
                if (!(wasPaused && now - pausedSince >= PAUSE_SETTLE_MS)) return false;
            }
            return true;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    /** Charging bypass: the eligibility predicate above, then one chunk off the budget. */
    private boolean introSearchUnlimited(long now, int n) {
        if (!introSearchEligible(now, false)) return false;
        int c = Math.max(0, n);
        introBudgetLeft = Math.max(0L, introBudgetLeft - c); // overshoot is at most one chunk (64 KB); clamp at 0
        introUnpacedPending += c;
        try {
            boolean playing = health.playing();
            long buf = health.bufferedMs();
            if (playing && buf < 0) introUnknownBufSpent += c;
        } catch (RuntimeException ignored) {
            introUnknownBufSpent += c;
        }
        return true;
    }

    /**
     * SP-67a1 buffer arm: bulk reads run uncapped while the player's buffered-ahead
     * is at or above {@link #SP67A1_UNCAPPED_MS} and drop to the floor at or below
     * {@link #SP67A1_FLOOR_MS}, with hysteresis between the arms (the middle band
     * keeps whichever arm latched last). Every governor-equivalent hold still wins:
     * a buffering player, an {@link #event} hold latch ({@code holdUntil}), the
     * first-15 s quiet window, the seek quiet window, and the post-buffering
     * recovery window each emit {@code hold} and fall through (the normal path
     * already floors there), and every hold clears the sticky latch so the middle
     * band restarts unlatched after it. A stale buffer sample (older than
     * {@link #SP67A1_STALE_MS}, or dated in the future, or the unknown age of a
     * {@code -1} report mapped to 0 by the bundle) never arms and clears the
     * sticky latch: a dead poll must not pin yesterday's high water.
     * A blind player ({@code bufferedMs < 0}), an external player,
     * or no live session is untouched: no arm latches, no line logs, today's behaviour
     * byte-identical. One
     * {@code sp67a1 pace arm=} line is logged per arm transition (no URL/id/name).
     *
     * @return 1 while reads run uncapped, -1 while they drop to the floor, 0 to fall
     *     through to today's logic (unknown/stale buffer, external/idle, holds, or the middle
     *     band with neither arm latched yet).
     */
    private int sp67a1Arm(long now) {
        long buf;
        try {
            buf = health.bufferedMs();
        } catch (RuntimeException ignored) {
            return 0;
        }
        if (buf < 0) { sp67a1Sticky = ""; return 0; } // unknown buffer: today's static behaviour, unchanged; a stale uncapped arm must not survive it
        long bufAt;
        try {
            bufAt = health.bufferedAtMs();
        } catch (RuntimeException ignored) {
            return 0;
        }
        if (bufAt >= 0 && (now < bufAt || now - bufAt > SP67A1_STALE_MS)) {
            sp67a1Sticky = ""; // stale (or future-dated): never price it, never keep the latch
            return 0;
        }
        boolean liveNow, ext, opening;
        try {
            liveNow = health.live(now);
            ext = health.externalPlaying();
            opening = health.opening();
        } catch (RuntimeException ignored) {
            return 0;
        }
        if (!liveNow || ext || opening) {
            sp67a1Sticky = ""; // no live session, external player, or opening stream: today's fixed pace, no arm
            return 0;
        }
        // Every governor-equivalent hold wins over the uncapped arm (cf rateAt, which
        // already floors on holdUntil/buffering, and PlaybackGovernor.holdStandard).
        // A session start dated in the future is clock skew, not the first 15 s.
        boolean held;
        String why;
        try {
            if (health.state() == PlaybackGovernor.STATE_BUFFERING) {
                held = true;
                why = "buffering";
            } else if (now < holdUntil) {
                held = true;
                why = "hold";
            } else if (inSp67a1FirstWindow(now) && !firstWindowYields(buf)) { // SP-134
                held = true;
                why = "first15";
            } else if (inSp67a1SeekQuiet(now)) {
                held = true;
                why = "seek";
            } else if (inSp67a1RecoverQuiet(now)) {
                held = true;
                why = "recover";
            } else {
                held = false;
                why = null;
            }
        } catch (RuntimeException ignored) {
            return 0;
        }
        if (held) {
            sp67a1Sticky = ""; // every hold wins: the latch restarts unlatched after it
            sp67a1Emit("hold", buf, why);
            return 0;
        }
        if (buf >= SP67A1_UNCAPPED_MS) {
            sp67a1Sticky = "uncapped";
            sp67a1Emit("uncapped", buf, "buf-high");
            return 1;
        }
        if (buf <= SP67A1_FLOOR_MS) {
            sp67a1Sticky = "floor";
            sp67a1Emit("floor", buf, "buf-low");
            return -1;
        }
        if ("uncapped".equals(sp67a1Sticky)) {
            sp67a1Emit("uncapped", buf, "hysteresis");
            return 1;
        }
        if ("floor".equals(sp67a1Sticky)) {
            sp67a1Emit("floor", buf, "hysteresis");
            return -1;
        }
        return 0; // middle band, never latched: today's behaviour
    }

    /** True while playback is still inside its first 15 s. A session start dated in
     * the future is clock skew (cf the Cfx5 backward-step pin), not the first 15 s. */
    private boolean inSp67a1FirstWindow(long now) {
        long s = health.sessionStartMs();
        return s > 0 && now >= s && now - s < PlaybackGovernor.FIRST_QUIET_MS;
    }

    /** True while playback is still inside the seek quiet window. */
    private boolean inSp67a1SeekQuiet(long now) {
        long lastSeek = health.lastSeekMs();
        return lastSeek > 0 && now - lastSeek < PlaybackGovernor.SEEK_QUIET_MS;
    }

    /** True while playback is still inside the post-buffering recovery window. */
    private boolean inSp67a1RecoverQuiet(long now) {
        long bufEnd = health.bufEndMs();
        return bufEnd > 0 && now - bufEnd < PlaybackGovernor.BUFFER_RECOVER_MS;
    }

    /** Logs one `sp67a1 pace arm=` line per arm transition (no URL, id or name). */
    private void sp67a1Emit(String arm, long bufMs, String why) {
        if (arm.equals(sp67a1Emitted)) return;
        sp67a1Emitted = arm;
        if (sink != null) {
            sink.line("sp67a1 pace arm=" + arm + " bufMs=" + bufMs + " why=" + why);
        }
    }

    /** One finished request: an unpaced one feeds the estimate once a whole probe has crossed. */
    @Override
    public synchronized void noteRequest(long bytes, long netNanos, boolean unpaced) {
        if (bytes <= 0) return;
        if (!unpaced) {
            long skip = Math.min(bytes, introUnpacedPending);
            introUnpacedPending -= skip;
            pacedSinceSample += bytes - skip;
            return;
        }
        probing = true; // a request the reader ran unpaced is probe bytes, asked or not
        probeBytes += bytes;
        probeNetNs += Math.max(0L, netNanos);
        if (probeBytes < PROBE_BYTES || probeNetNs <= 0) return;
        long sample = probeBytes * 1_000_000_000L / probeNetNs;
        probing = false;
        probeBytes = 0;
        probeNetNs = 0;
        if (sample <= 0) return;
        if (sample > maxSampleBps) maxSampleBps = sample;
        samples[sampleNext] = sample;
        sampleNext = (sampleNext + 1) % SAMPLES_KEPT;
        if (sampleCount < SAMPLES_KEPT) sampleCount++;
        long[] sorted = new long[sampleCount];
        System.arraycopy(samples, 0, sorted, 0, sampleCount);
        java.util.Arrays.sort(sorted);
        estimateBps = sorted[sampleCount / 2];
        lastKnownEstimateBps = estimateBps;
        lastSampleAtMs = clock.now();
        pacedSinceSample = 0;
        introUnpacedPending = 0;
    }

    /** A guard or backoff wait cut into the current request: the partial probe is discarded and
     * no new probe starts until the cooldown passes, so the bytes after the wait are priced, not
     * unpaced. A wait with no probe in flight changes nothing (it must not stall link estimation). */
    @Override
    public synchronized void noteGuardWait() {
        if (!probing) return;
        probing = false;
        probeBytes = 0;
        probeNetNs = 0;
        noProbeUntilMs = clock.now() + GUARD_PROBE_COOLDOWN_MS;
    }

    /** The measured link throughput in bytes/s, or 0 while no probe has completed. */
    synchronized long estimateBps() {
        return estimateBps;
    }

    /** What playback keeps for itself: twice its bitrate (4 MB/s assumed), at least 1 MB/s. */
    synchronized long reserveBps() {
        long bitrate = health.playbackBitrateBps();
        if (bitrate <= 0) bitrate = ASSUMED_BITRATE_BPS;
        return Math.max(2L * bitrate, 1_000_000L);
    }

    /** The healthy-playing limit: the estimate minus the reserve, floored, hard-capped. */
    synchronized long healthyLimitBps() {
        if (estimateBps <= 0) return CEILING_BPS;
        if (health.playbackBitrateBps() <= 0) return CEILING_BPS; // unknown: old fixed ceiling, not assumed 4 MB/s
        return Math.max(FLOOR_BPS, Math.min(estimateBps - reserveBps(), HARD_CEILING_BPS));
    }

    /** The limit while nothing plays: the whole estimate, hard-capped. */
    synchronized long idleLimitBps() {
        if (estimateBps <= 0) return CEILING_BPS;
        return Math.min(estimateBps, HARD_CEILING_BPS);
    }

    /** SPEED-1: the rate behind a running probe: the probe covers 4 MB, the read being planned goes on without it. */
    @Override
    public synchronized long planBps() {
        boolean was = probing;
        probing = false;
        try {
            return bytesPerSec(0);
        } finally {
            probing = was;
        }
    }

    @Override
    public synchronized long bytesPerSec(int n) {
        long now = clock.now();
        long rate = rateAt(now);
        if (probing && !probeBlocked(now)) {
            lastIntroUnpaced = false;
            lastSp67a1Unpaced = false;
            lastRate = rate;
            return 0L;
        } // unpaced probe bytes are not priced and not pace statistics
        // One clear rule: while the PLAYING episode has no intro answer yet and the playhead is
        // past 0 and before the expected intro, the read that looks for its intro runs unpaced up
        // to the per-arm byte and wall caps. Buffering, a hold, an external player, a low reported
        // buffer, unknown buffer without measured spare + known bitrate + healthy settle, or any
        // prior fragility event stays paced.
        if (introSearchUnlimited(now, n)) {
            if (!introSearchLogged) {
                long pos = -1L, buf = -1L;
                try { pos = health.positionMs(); } catch (RuntimeException ignored) { pos = -1L; }
                try { buf = health.bufferedMs(); } catch (RuntimeException ignored) { buf = -1L; }
                if (sink != null) {
                    sink.line(String.format(Locale.ROOT,
                            "oneahead pace=unlimited why=intro-search posMs=%d expectedMs=%d phase=%s bufMs=%d budgetKB=%d est=%.1f limit=%.1f",
                            pos, introExpectedEndMs, introPhase, buf, introBudgetLeft / 1024L,
                            estimateBps / 1e6, rate / 1e6));
                }
                introSearchLogged = true;
            }
            lastIntroUnpaced = true;
            if (bufBaseWallMs < 0) {
                long buf = -1L;
                try { buf = health.bufferedMs(); } catch (RuntimeException ignored) { buf = -1L; }
                if (buf >= 0) {
                    bufBaseMs = buf;
                    bufBaseWallMs = now;
                }
            }
            if (n > 0) statIntroBytes += n;
            if (lastSample > 0 && heldNow) heldMs += Math.min(now - lastSample, 1000L);
            lastSample = now;
            lastRate = 0L;
            return 0L;
        }
        // SP-67a1: bulk reads run uncapped on a healthy buffer, at the floor on a low
        // one, with hysteresis between. Runs after the probe and intro-search bypasses
        // (both keep priority) and only when the buffer is actually reported. The floor
        // arm prices the existing floor itself, so a long-quiet low buffer cannot ramp
        // back up; holds fall through (the normal path already floors there).
        // The intro bypass above may have left lastIntroUnpaced set; the arm below is
        // a different bypass, so reset it first (a stale true would mis-trip the
        // shrink guard at the floor and mis-log from=intro-unpaced).
        lastIntroUnpaced = false;
        int sp67a1 = sp67a1Arm(now);
        if (sp67a1 > 0) {
            if (bufBaseWallMs < 0) {
                long buf = -1L;
                try { buf = health.bufferedMs(); } catch (RuntimeException ignored) { buf = -1L; }
                if (buf >= 0) {
                    bufBaseMs = buf;
                    bufBaseWallMs = now;
                }
            }
            if (n > 0) statSp67a1Bytes += n;
            lastSample = now;
            lastRate = 0L;
            lastSp67a1Unpaced = true;
            return 0L;
        }
        if (sp67a1 < 0) {
            if (n > 0) {
                statBytes += n;
                statWeighted += (double) n * FLOOR_BPS;
                if (FLOOR_BPS < statMin) statMin = FLOOR_BPS;
                if (FLOOR_BPS > statMax) statMax = FLOOR_BPS;
            }
            if (lastSample > 0 && heldNow) heldMs += Math.min(now - lastSample, 1000L);
            lastSample = now;
            lastRate = FLOOR_BPS;
            lastSp67a1Unpaced = false;
            return FLOOR_BPS;
        }
        lastSp67a1Unpaced = false;
        lastIntroUnpaced = false;
        if (n > 0) {
            statBytes += n;
            statWeighted += (double) n * rate;
            if (rate < statMin) statMin = rate;
            if (rate > statMax) statMax = rate;
        }
        // Only gaps up to a second count: a guard wait between two reads is not hold time.
        if (lastSample > 0 && heldNow) heldMs += Math.min(now - lastSample, 1000L);
        lastSample = now;
        lastRate = rate;
        return rate;
    }

    /** The statistics of the file since beginFile (min, max and avg are byte-weighted, in MB/s of 10^6 bytes). */
    @Override
    public synchronized String statsLine(String file) {
        if (statBytes <= 0 && statIntroBytes <= 0 && statSp67a1Bytes <= 0) return null;
        String line = statBytes > 0
                ? String.format(Locale.ROOT, "oneahead pace file=%s min=%.1f max=%.1f avg=%.1f heldMs=%d dropsToFloor=%d",
                        file, statMin / 1e6, statMax / 1e6, statWeighted / statBytes / 1e6, heldMs, dropsToFloor)
                : String.format(Locale.ROOT, "oneahead pace file=%s min=0.0 max=0.0 avg=0.0 heldMs=%d dropsToFloor=%d",
                        file, heldMs, dropsToFloor);
        if (statIntroBytes > 0) {
            line += " introBytes=" + statIntroBytes;
        }
        if (statSp67a1Bytes > 0) {
            line += " sp67a1Bytes=" + statSp67a1Bytes;
        }
        // The measured pricing rides the same line once a probe has priced it; without an
        // estimate the line stays byte-identical to the fixed-ceiling one.
        if (estimateBps > 0) {
            long maxSingle = maxSampleBps;
            for (int i = 0; i < sampleCount; i++) if (samples[i] > maxSingle) maxSingle = samples[i];
            line += String.format(Locale.ROOT, " samples=%d maxSample=%.1f est=%.1f reserve=%.1f limit=%.1f",
                    sampleCount, maxSingle / 1e6, estimateBps / 1e6, reserveBps() / 1e6, healthyLimitBps() / 1e6);
        }
        return line;
    }

    /** The rate at this moment, ignoring statistics. Visible to the self-test. */
    synchronized long rateAt(long now) {
        Health h = health;
        heldNow = false;
        if (h.externalPlaying() || h.opening()) {
            sp67a1Sticky = ""; // an external player or opening stream: floor rate, latch restarts after it
            resetTracker(); // the playhead is not ours to judge; the return must not look like a stall
            return FLOOR_BPS;
        }
        if (!h.live(now)) {
            sp67a1Sticky = ""; // the session is gone: the next session starts unlatched
            resetTracker(); // a later session starts its health from nothing
            wasPaused = false;
            pausedSince = 0;
            return idleLimitBps();
        }
        int state = h.state();
        long bufStart = h.bufStartMs();
        boolean buffering = state == PlaybackGovernor.STATE_BUFFERING;
        if (!started) {
            started = true; // Facts from before the job count through the quiet time, not as new events.
            seenBufStart = bufStart;
            wasBuffering = buffering; // buffering already at the start is old news: the buffering test below holds the floor
        }
        if ((bufStart != seenBufStart && bufStart != 0) || (buffering && !wasBuffering)) event("buffering", now);
        seenBufStart = bufStart;
        wasBuffering = buffering;
        long dropped = h.droppedFrames();
        if (dropped >= 0) {
            if (lastDropped < 0 || now - dropWinStart > DROP_WINDOW_MS) {
                dropWinStart = now;
                dropWinBase = dropped;
            } else if (dropped - dropWinBase >= DROP_BURST) {
                event("dropped-frames", now);
                dropWinStart = now;
                dropWinBase = dropped;
            }
            lastDropped = dropped;
        }
        trackPosition(h, now, buffering);
        trackBufferShrink(h, now);
        if (now < holdUntil || buffering) {
            heldNow = true;
            return FLOOR_BPS;
        }
        long quiet = Math.max(Math.max(h.sessionStartMs(), h.lastSeekMs()),
                Math.max(Math.max(h.bufStartMs(), h.bufEndMs()), Math.max(lastEventMs, posQuietMs)));
        // Pause bookkeeping before every early return below: the buffered-ahead lane must neither
        // hide a pause that happens above it nor leave a finished one to reset the ramp much later.
        if (h.playing()) {
            if (h.blind() || (wasPaused && now - pausedSince >= PAUSE_SETTLE_MS)) playingSince = now; // the ceiling ends with the pause; blind play anchors the ramp too
            wasPaused = false;
            pausedSince = 0;
        } else if (!wasPaused) {
            wasPaused = true;
            pausedSince = now;
        }
        if (h.blind()) {
            if (!h.playing()) {
                // Blind and paused: a paused player consumes nothing, so the paused rule applies
                // even without a rebuffer signal (int 62f78f5); before that, nothing to trust.
                if (now - pausedSince >= PAUSE_SETTLE_MS && now - quiet >= HEALTHY_MS) return idleLimitBps();
                return FLOOR_BPS;
            }
            if (h.bufferedMs() >= HEALTHY_BUFFER_MS && now - quiet >= PAUSE_SETTLE_MS) return healthyLimitBps();
            if (h.positionMs() < 0) return FLOOR_BPS;
            return rampDyn(now - Math.max(quiet, healthySinceMs >= 0 ? healthySinceMs : now));
        }
        if (h.bufferedMs() >= HEALTHY_BUFFER_MS && now - quiet >= PAUSE_SETTLE_MS) return healthyLimitBps();
        if (h.playing()) return rampDyn(now - Math.max(quiet, playingSince));
        if (now - pausedSince >= PAUSE_SETTLE_MS && now - quiet >= HEALTHY_MS) return idleLimitBps();
        return rampDyn(now - Math.max(quiet, playingSince));
    }

    /**
     * Judges the playhead: advancing at about 1x anchors {@link #healthySinceMs} (the anchor is kept
     * until it is 500 ms old, so samples between the once-a-second positions still judge one full
     * step); a jump (seek, our own skip, a new file) restarts it without a hold; a mean advance
     * under {@link #POS_WINDOW_MIN_RATIO}x over {@link #POS_WINDOW_MS} holds the floor like a stall;
     * no advance for {@link #STALL_MS} while playing
     * is a stall and holds the floor like a rebuffer. Paused or unreported positions reset the tracker,
     * so a resume re-anchors instead of stalling; buffering samples reset it too, so the end of a
     * rebuffer does not fire a stall for the playhead that was still all through it.
     */
    private void resetTracker() {
        bufBaseMs = -1;
        bufBaseWallMs = -1;
        lastShrinkIgnoreWallMs = -1;
        lastPosMs = -1;
        lastPosWallMs = -1;
        lastAdvanceWallMs = -1;
        healthySinceMs = -1;
        prevPosMs = -1;
        prevPosWallMs = -1;
        winPosMs = -1;
        winWallMs = -1;
    }

    private void trackPosition(Health h, long now, boolean buffering) {
        if (buffering) {
            resetTracker(); // the still playhead of a rebuffer is the buffering event's business, not a stall
            return;
        }
        long pos = h.playing() ? h.positionMs() : -1L;
        if (pos < 0) {
            resetTracker();
            return;
        }
        if (lastPosMs < 0) {
            lastPosMs = pos;
            lastPosWallMs = now;
            lastAdvanceWallMs = now;
            prevPosMs = pos;
            prevPosWallMs = now;
            winPosMs = pos;
            winWallMs = now;
            return;
        }
        // One sample interval past the max ratio is a jump however the longer anchor window averages
        // it (a 1 s freeze followed by a 4.5 s advance in one second averages 2.25x over the anchor).
        long dStep = pos - prevPosMs, dStepWall = now - prevPosWallMs;
        prevPosMs = pos;
        prevPosWallMs = now;
        if (dStepWall >= 500L && dStep >= POS_ADVANCE_MS
                && (double) dStep / (double) dStepWall > POS_MAX_RATIO) {
            healthySinceMs = -1;
            posQuietMs = now;
            lastPosMs = pos;
            lastPosWallMs = now;
            lastAdvanceWallMs = now;
            winPosMs = pos;
            winWallMs = now;
            return;
        }
        long dPos = pos - lastPosMs;
        if (dPos >= POS_ADVANCE_MS) {
            long dWall = now - lastPosWallMs;
            if (dWall >= 500L) {
                double ratio = (double) dPos / (double) Math.max(1L, dWall);
                if (ratio < POS_MIN_RATIO || ratio > POS_MAX_RATIO) {
                    healthySinceMs = -1;
                    posQuietMs = now;
                    winPosMs = pos;
                    winWallMs = now;
                } else if (healthySinceMs < 0) {
                    healthySinceMs = lastPosWallMs;
                }
            } else if (dPos > (long) (POS_MAX_RATIO * 500L)) {
                // Too soon for the ratio window, but already past it for a full window: a jump.
                healthySinceMs = -1;
                posQuietMs = now;
                winPosMs = pos;
                winWallMs = now;
            } else {
                return; // too soon to judge: keep the anchor so the step is judged once it is 500 ms old
            }
            lastPosMs = pos;
            lastPosWallMs = now;
            lastAdvanceWallMs = now;
            // The mean over the window as well: alternating 1 s freezes and 1 s of play, or a steady
            // 0.4x crawl, pass every single-step test yet advance at half speed or less. The position
            // crosses once a second and may lag a second of media, so healthy 1x stays above 0.875
            // over 8 s; 0.75 leaves margin and still catches both patterns. Playback held under
            // 0.75x for a whole window is treated as starving: the floor, the safe direction.
            if (winWallMs >= 0 && now - winWallMs >= POS_WINDOW_MS) {
                double winRatio = (double) (pos - winPosMs) / (double) (now - winWallMs);
                winPosMs = pos;
                winWallMs = now;
                if (winRatio < POS_WINDOW_MIN_RATIO) {
                    healthySinceMs = -1;
                    event("slow-playhead", now);
                }
            }
            return;
        }
        if (dPos < 0) {
            healthySinceMs = -1;
            posQuietMs = now;
            lastPosMs = pos;
            lastPosWallMs = now;
            lastAdvanceWallMs = now;
            winPosMs = pos;
            winWallMs = now;
            return;
        }
        if (lastAdvanceWallMs >= 0 && now - lastAdvanceWallMs >= STALL_MS) {
            healthySinceMs = -1;
            event("stall", now);
            // Re-anchor at the stall: the first advancing step after it is then judged over its own
            // interval, not over the whole frozen span (which would read as a crawl a second late).
            lastPosMs = pos;
            lastPosWallMs = now;
            lastAdvanceWallMs = now; // one event per 2 s of stall; the 60 s hold covers the rest
            winPosMs = pos;
            winWallMs = now;
        }
    }

    private static long ramp(long healthyMs) {
        if (healthyMs < HEALTHY_MS) return FLOOR_BPS;
        long steps = 1 + (healthyMs - HEALTHY_MS) / STEP_MS;
        return Math.min(CEILING_BPS, FLOOR_BPS + steps * STEP_BPS);
    }

    /** The healthy ramp: with a measured estimate, 10 s of health prices the computed limit. */
    private long rampDyn(long healthyMs) {
        if (estimateBps <= 0) return ramp(healthyMs);
        if (health.playbackBitrateBps() <= 0) return ramp(healthyMs); // unknown: old fixed ramp, not assumed 4 MB/s
        if (healthyMs < MEASURED_HEALTHY_MS) return FLOOR_BPS;
        return healthyLimitBps();
    }

    /**
     * The direct symptom of taking too much: the player's buffered-ahead time collapses while
     * the worker runs above the floor. Only the measured mode arms it (without an estimate the
     * pace behaves exactly as before), and only where the engine reports a buffer at all.
     * SP-67a1-uncapped bytes arm it too (a collapse during uncapped reads is the same symptom).
     */
    private void trackBufferShrink(Health h, long now) {
        long buf = h.bufferedMs();
        if (buf < 0 || (estimateBps <= 0 && !lastIntroUnpaced && !lastSp67a1Unpaced)) {
            bufBaseMs = -1;
            bufBaseWallMs = -1;
            return;
        }
        if (bufBaseWallMs < 0 || now - bufBaseWallMs > BUFFER_SHRINK_WINDOW_MS) {
            bufBaseMs = buf;
            bufBaseWallMs = now;
            return;
        }
        if (buf > bufBaseMs) {
            bufBaseMs = buf;
            bufBaseWallMs = now;
            return;
        }
        if (h.playing() && (lastRate > FLOOR_BPS || lastIntroUnpaced || lastSp67a1Unpaced) && bufBaseMs - buf > BUFFER_SHRINK_MS) {
            // SP-41w: normal buffer sawtooth while still >= HEALTHY_BUFFER_MS is not starvation;
            // keep bufBaseMs intact so a sustained drain that crosses below HEALTHY_BUFFER_MS still
            // trips immediately without falsely locking at the 4 MB/s floor for 60 s.
            if (buf >= HEALTHY_BUFFER_MS) {
                if (sink != null && (lastShrinkIgnoreWallMs < 0 || now - lastShrinkIgnoreWallMs >= BUFFER_SHRINK_WINDOW_MS)) {
                    lastShrinkIgnoreWallMs = now;
                    sink.line(String.format(Locale.ROOT,
                            "oneahead pace decision=shrink-ignored bufMs=%d baseMs=%d dropMs=%d healthyMs=%d from=%s",
                            buf, bufBaseMs, bufBaseMs - buf, HEALTHY_BUFFER_MS,
                            lastIntroUnpaced ? "intro-unpaced"
                                    : lastSp67a1Unpaced ? "uncapped"
                                    : String.format(Locale.ROOT, "%.1f", lastRate / 1e6)));
                }
                return;
            }
            event("buffer-shrink", now);
            bufBaseMs = buf;
            bufBaseWallMs = now;
        }
    }

    private void event(String reason, long now) {
        boolean wasIntro = lastIntroUnpaced;
        boolean wasSp67a1 = lastSp67a1Unpaced;
        boolean fromAbove = lastRate > FLOOR_BPS || wasIntro || wasSp67a1;
        holdUntil = now + HOLD_MS;
        lastEventMs = now;
        // Playback proved fragile while above the floor (or during an intro burst): latch the
        // intro burst off for the rest of this job. At-floor events (fromAbove == false, e.g.
        // startup buffering during the first paced read) still hold for HOLD_MS without killing
        // a later arm's remaining budget.
        if (fromAbove) {
            introKilled = true;
            introBudgetLeft = 0;
        }
        lastIntroUnpaced = false;
        lastSp67a1Unpaced = false;
        sp67a1Sticky = ""; // fragility latches the burst off: the hysteresis latch restarts with it
        if (fromAbove) dropsToFloor++;
        if (sink != null && fromAbove) {
            if (wasIntro) {
                sink.line(String.format(Locale.ROOT, "oneahead pace drop reason=%s from=intro-unpaced holdMs=%d",
                        reason, HOLD_MS));
            } else if (wasSp67a1) {
                sink.line(String.format(Locale.ROOT, "oneahead pace drop reason=%s from=uncapped holdMs=%d",
                        reason, HOLD_MS));
            } else {
                sink.line(String.format(Locale.ROOT, "oneahead pace drop reason=%s from=%.1f holdMs=%d",
                        reason, lastRate / 1e6, HOLD_MS));
            }
        }
    }
}
