package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.ByteBudget;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The opening and ending song of the episode that is PLAYING, matched on the audio the listener already
 * heard (no new episode bytes). One daemon thread per playing file runs {@link ThemeLive} over the
 * listener's head and tail windows: never the listener's worker. Anime only (a Kitsu id, or the MAL id
 * the intro-skip lookup chose for this episode), only a type that
 * no source has given yet, only while the listener has heard audio.
 *
 * <p>The stage acts ONLY on a VERIFIED match whose window trust rule passes ({@link ThemeLive#trust(ThemeLive.Out)}),
 * trimmed like the next-episode theme backup (2 s inward). Everything else stores nothing. The range goes to
 * the {@link Sink}; the bridge keeps it through the PlayingMemo (a range arriving less than 3 s ahead of the
 * playhead is button-only, see {@link #remember}).
 *
 * <p>A result is kept in memory per video id for this process, not in the one-ahead result store: a stored
 * theme-only result would count as "has a result" and stop the full detector job for that file.
 */
public final class ThemeLiveStage {
    private ThemeLiveStage() {
    }

    public static final String OP = "OP", CREDITS = "credits";
    /** Songs tried per type: each one is a live matcher, and the TV has four slow cores. */
    public static final int MAX_LIVE_CANDS = 2;
    /** The song prefix is searched every chunk (4 s) on the device. */
    public static final double LOCATE_EVERY_S = ThemeLive.LOCATE_STEP_S;
    public static final long POLL_MS = 500L;
    /** SP-143: the shortest wait between two rounds: a whole chunk of heard sound is already waiting. */
    public static final long BACKLOG_POLL_MS = 40L;
    /** SP-143: a listener hearing this many seconds of sound per second or more is catching up (playback is 1). */
    public static final double FAST_HEAR_RATE = 1.5;

    /**
     * SP-143: the wait between two rounds of the stage thread. {@code untilChunkS} = seconds of sound still
     * missing before an opening matcher can take its next whole chunk (zero or less: one is waiting now;
     * Double.MAX_VALUE: no feed took sound in the round just made); {@code rate} = seconds of sound the listener
     * heard per second since the round before (0 = unknown). A waiting chunk is taken at once; while the
     * listener is catching up the wait is the time it needs to deliver the rest of the chunk; otherwise, and
     * always after a round that took nothing, the old half second. Before, the half second came after every
     * round, and during the first seconds of an episode the matcher ran 12-16 s of sound behind the listener
     * (round ZTq).
     */
    static long pollWaitMs(double untilChunkS, double rate) {
        if (!(untilChunkS < Double.MAX_VALUE)) return POLL_MS;
        if (untilChunkS <= 0) return BACKLOG_POLL_MS;
        if (!(rate >= FAST_HEAR_RATE)) return POLL_MS;
        double ms = Math.ceil(untilChunkS / rate * 1000.0);
        return ms >= POLL_MS ? POLL_MS : Math.max(BACKLOG_POLL_MS, (long) ms);
    }
    /** A type with no heard audio this long after the stage started (tail: after its window opens) is given up. */
    public static final long NO_AUDIO_MS = 180_000L;
    /** The bridge's tick must come at least this often, else the player is gone. */
    public static final long GONE_MS = 10_000L;
    /** Nothing is worth finding with less than this left of the episode. */
    public static final double END_MARGIN_S = 20.0;
    /** The tail instance waits for the listener to near the tail window: it opens this long before it. */
    public static final double TAIL_LEAD_S = 150.0;
    /** A range ending this close to the playhead (or before it) is not delivered. */
    public static final double MIN_LEFT_S = 2.0;
    /**
     * SP-326: the part (s) of a clip's trimmed silent tail an opening's whole-song end may keep: the 2 s edge trim
     * ({@link OneAheadThemeMatcher#TRIM_S}) every delivered range takes off its end, so a delivered end never passes the
     * song core's last sample. A tail up to this long changes nothing (AnimeThemes clips carry about 2 s); a longer one
     * (The Last of Us 13.9 s, The Expanse 6.5 s, The Office 4.3 s) no longer carries the skip into the story.
     */
    static final double CORE_TAIL_KEEP_S = OneAheadThemeMatcher.TRIM_S;
    /** SP-326: the open early piece is made longer only while the playhead is at least this far (s) before it. */
    static final double EARLY_ENTRY_MARGIN_S = 1.5;
    /** SP-326: ... and only by at least one matcher hop (s) at a time. */
    static final double EARLY_GROW_MIN_S = OneAheadThemeMatcher.HOP_S;
    /**
     * SP-270: an ending song that ends more than this before the file's end is never skipped automatically (the
     * Next-episode button stays): an insert song with the ending melody must leave room after it for the real ending
     * and its preview, at least 120 s. Measured 12-11 on 134 real anime endings of 81 shows (TV extracts): the gap from
     * the song's end to the file's end has 95th percentile 76 s and maximum 157 s; 2 of 134 exceed 120 s.
     */
    static final double ENDING_END_GAP_S = 120.0;

    /**
     * SP-354 (TV 12-18, Band of Brothers S1E3: 8.04-134.9 verified, 62.0-86.7 on disk): the verified whole song of the
     * playing file goes to its stored results, keyed by the file's identity (the bridge's noted probe, else one small
     * head read). The store's lock and precedence decide; returns its decision line. Never throws.
     */
    static String sp354PersistSong(File storeDir, String vid, String url, double durSec, double start, double end) {
        try {
            long[] id = OneAheadTrigger.playingIdentity(vid, url);
            if (id == null) {
                id = OneAheadTrigger.probeIdentity(storeDir, url);
            }
            if (id == null || id[0] <= 0L || id[1] == 0L) return "sp354 store skipped why=no-identity";
            return new OneAheadStores.ResultStore(new File(storeDir, "results")).saveSongIntro(vid, id[0], id[1], durSec, start, end);
        } catch (Throwable bad) {
            return "sp354 store skipped why=" + bad.getClass().getSimpleName();
        }
    }

    /** SP-270 / SP-275: an ending song that ends this far before the file's end is not skipped (live side and ahead read). */
    static boolean endsFarFromFileEnd(double durSec, double endS) {
        return durSec > 0 && durSec - endS > ENDING_END_GAP_S;
    }
    static final long LOAD_CAP_BYTES = 80_000_000L;
    /** A stored result the bridge no longer holds (a later source's memo replaced it) is handed over again after this. */
    static final long REDELIVER_MS = 10_000L;
    /** Deliver an early prefix-verified opening once the playhead is within this many seconds of its start (or inside it). */
    public static final double EARLY_PREFIX_LEAD_S = 6.0;
    /**
     * SP-338: the end probe reads the playing file from this far (s) before a located song's predicted end (the
     * mid-song lock needs 20 s of the song and six windows of it) to this far past it.
     */
    static final double PROBE_BACK_S = 24.0, PROBE_FWD_S = 4.0;
    /** SP-338: no probe when the predicted end lies under this far (s) past the heard edge, or the listener will hear it this soon (s). */
    static final double PROBE_MIN_AHEAD_S = 12.0, PROBE_SOON_S = 4.0;
    /** SP-338: the probe's song start must agree with the lock's within this (s). */
    static final double PROBE_LAG_TOL_S = 0.5;
    static final int PROBE_PASS = 0, PROBE_HOLD = 1, PROBE_FIRED = 2;
    /**
     * SP-200: a playhead that has never moved and stands within this many seconds of the file's start = the
     * picture is not there yet. A CONFIRMED head start may give its early piece then, so the skip before the
     * first picture can fire (TV 12-06: song located 1 s before the first picture, piece published 1-2 s after
     * it, because an early piece needed a playhead that had moved). A playhead standing anywhere else (a pause,
     * a start at a saved position) keeps the old rule: it waits for the whole verified range.
     */
    static final double SP200_START_S = 1.0;

    /** Receives a verified, trusted range of the playing file (label "OP" or "credits"); stage thread. */
    public interface Sink {
        void range(String vid, String label, double start, double end);
        default void update(String vid, String label, double start, double end, boolean provisional, boolean allowSeek) {
            if (allowSeek && Double.isFinite(start) && Double.isFinite(end)) range(vid, label, start, end);
        }
    }

    /** One-line log; the default writes to the app log. */
    public interface Logger {
        void line(String msg);
    }

    /** The songs of a show, decoded and prepared, best-ranked first (empty when there are none). */
    public interface Clips {
        List<ThemeLive.Clip> load(String vid, boolean intro);
    }

    /** Receives clips one by one as they finish loading; returns false once loading is no longer needed. */
    public interface ClipSink {
        /** Pass null to probe whether loading should continue. */
        boolean onClip(ThemeLive.Clip clip);
    }

    /** Optional asynchronous clip loader: delivers clips one by one without blocking the first windows. */
    public interface StreamClips extends Clips {
        void start(String vid, boolean intro, ClipSink sink, Runnable onDone);
    }

    /** The listener's heard audio of the playing file: head (opening) or tail (ending); null when none. */
    public interface Heard {
        ThemeLiveFeed.Source source(boolean tail);
    }

    /** SP-145: the listener as a head-start round (the player's gate is shut) sees it: not there. */
    private static final Heard NO_LISTENER = new Heard() {
        @Override public ThemeLiveFeed.Source source(boolean tail) { return null; }
    };

    /** One contiguous ahead file window [fromSec, toSec): backed by a ranged episode read. */
    public interface Ahead {
        ThemeLiveFeed.Source read(double fromSec, double toSec);
        /** SP-338: the same read for the opening's end probe (a reader may pace it by another rule and ends it once {@code gone} says so). */
        default ThemeLiveFeed.Source readOp(double fromSec, double toSec, Cancel gone) { return read(fromSec, toSec); }
        /**
         * SP-359: the playing file's sound around the end {@code ask} names (asked again until it is known; the file is opened meanwhile),
         * within {@link #END_CHECK_BYTES}. Null = not read, {@code note[0]} says why.
         */
        default ThemeLiveFeed.Source readEnd(EndAsk ask, Cancel gone, String[] note) { note[0] = "no-reader"; return null; }
        default void close() { }
    }

    /** SP-359: where a copy's opening would end on the playing file's clock (after the 2 s trim); NaN = the copy is not lined up yet. */
    public interface EndAsk {
        double endS();
        /** SP-361: {from, to} the end lies in on that clock while the offset is still being measured; null = not known. */
        default double[] between() { return null; }
        /** SP-366: made after the jump, with the larger allowance, when nothing else wants the link. */
        default boolean late() { return false; }
    }

    /** SP-359: most bytes the planner may put into the stretch read around the end; and all of the check's reads with the file's index. */
    static final long END_CHECK_BYTES = 8_000_000L, END_CHECK_CAP_BYTES = 12_000_000L;
    /** SP-366: all of a check that did not fit there and is made after the jump (The Glory S1E2: 16.57 MB for its 1.25 s). */
    static final long END_CHECK_LATE_BYTES = 24_000_000L;
    /** SP-359: the ten seconds around the end are read only when planned within this many seconds (they also show WHERE a shorter song stops). */
    static final double END_CHECK_WIDE_S = 2.0;

    /**
     * SP-359: the stretch to read around the end {@code e}: from 4 s before it to 6 s after it (6 s before to 4 s after the song's own end) when
     * the planner puts that within END_CHECK_BYTES and END_CHECK_WIDE_S; else (a heavy Matroska file) the soonest read 1.25 s
     * that begin 0.75 s before the end to 1 s after it (still 1 s inside the song). {from, to, bytes}, null = over the budget. Pure.

     */
    static double[] endStretch(double e, java.util.function.BiFunction<Double, Double, double[]> plan) {
        double from = Math.max(0.0, e - 4.0);
        double[] p = plan.apply(from, e + 6.0);
        if (p != null && p[0] <= END_CHECK_BYTES && p[1] <= END_CHECK_WIDE_S) return new double[]{from, e + 6.0, p[0]};
        return soonestStretch(e - 0.75, e + 1.0 - 0.2, END_CHECK_BYTES, plan); // to 0.5 s past the end at least: a cut before it is then half of the last second compared
    }

    /** The 1.25 s that begin in [first, last] and come soonest within {@code most} bytes. */
    private static double[] soonestStretch(double first, double last, long most, java.util.function.BiFunction<Double, Double, double[]> plan) {
        double soonest = Double.MAX_VALUE;
        double[] p, best = null;
        for (double a = Math.max(0.0, first); a <= last; a += 0.2) {
            p = plan.apply(a, a + 1.25);
            if (p != null && p[0] <= most && p[1] < soonest) {
                soonest = p[1];
                best = new double[]{a, a + 1.25, p[0]};
            }
        }
        return best;
    }

    /** SP-361: the stretch that holds an end anywhere in {@code r}, to be read before the offset is known; null = over the budget or slow: it is waited for. Pure. */
    static double[] endStretch(double[] r, java.util.function.BiFunction<Double, Double, double[]> plan) {
        double from = Math.max(0.0, r[0] - 1.75), to = r[1] + 0.75; // a whole second of music at least: many a song ends 1 s before its lock says
        double[] p = plan.apply(from, to);
        return p != null && p[0] <= END_CHECK_BYTES && p[1] <= END_EARLY_MAX_S ? new double[]{from, to, p[0]} : null;
    }

    static final double END_EARLY_MAX_S = 6.0;

    /** SP-359: one check of a copy's opening end on the playing file itself, on its own thread; the stage judges the sound. */
    static final class EndCheck {
        static final int RUNNING = 0, READ = 1, NONE = 2, SAME = 3;
        final long startMs = System.currentTimeMillis();
        /** The end on the copy's clock (untrimmed); on the playing file's, trimmed, once the copy is lined up. */
        double copyEndS;
        volatile double endS = Double.NaN;
        /** SP-361: where that end can lie before the copy is lined up. */
        volatile double[] between;
        volatile int state = RUNNING;
        volatile ThemeLiveFeed.Source src;
        volatile String why = "";
        volatile long tookMs = -1;
        volatile boolean cancelled;
        /** SP-361: asked for by a song verified whole (false: by its lock). */
        boolean whole;
        double stopS = Double.POSITIVE_INFINITY, provenFromS, provenS, heldAt = -1;

        /** SP-364: the playing file was found to have the copy's sound at {@code e}, or to lose it before. */
        boolean shows(double e) { return state == SAME && (stopS < e || e >= provenFromS - 1.0 && e <= provenS); }

        /** SP-364: it can still say something. */
        boolean open() { return !cancelled && (state == RUNNING || state == READ); }

        /** SP-366: made after the jump, because it was refused for its bytes before. */
        boolean late;

        boolean overBudget() { return !cancelled && !late && state == NONE && why.startsWith("budget"); }
    }

    /** SP-338: asked by a reader between its requests: the work it reads for is no longer wanted. */
    public interface Cancel {
        boolean cancelled();
    }

    /** Facts of one bridge tick. */
    public static final class In {
        public String vid = "";
        public boolean enabled, hasOp, hasCredits, governorOpen;
        public double posSec = -1, durSec;
        /** Process-wide count of media resets of the bridge: a stored result is shown again once per generation. */
        public int gen;
        /** {@link #fileKey} of the playing file: a stored result belongs to one file, never to the video id alone. */
        public String fileKey = "";
        public File storeDir;
        /** MAL id the intro-skip lookup chose for this episode (0 = none known); filled by onTick. */
        public int malId;
        /** The listener item's link string: keys the stored-intro deposit the AUTO end policy reads. */
        public String streamKey = "";
        /** Episode number within that MAL entry, for theme ranking (0 = use the video id's). */
        public int themeEp;
        /** The show is proven anime but no MAL id is known yet: refuse as no-anime-id-yet and retry. */
        public boolean awaitingId;
        public String url = "", audioLang = "";
        public int audioChannels, audioTracks;
        public boolean workerActive, detectorOpen = true;
        /** CR-3: length of the held credits when the detector alone gave them, else 0. */
        public double heldCreditsS;
    }

    /**
     * The identity of the playing file that needs no read: its duration to the second and its link's path. A
     * different release of the same episode differs in at least one of them (the 16 KB head hash of the
     * stored results needs a network read, which this stage never makes).
     */
    public static String fileKey(double durSec, String uriPath) {
        return Math.round(durSec) + "|" + (uriPath == null ? "" : uriPath);
    }

    /** SP-145: two matchers of one song that differ by more than this in its start do not mean the same lock. */
    static final double PRE_SAME_START_S = 1.5;
    /** SP-145: a listener matcher this many seconds past the head-start matcher's place and still searching has missed the song. */
    static final double PRE_MISSED_S = 8.0;
    /** SP-145c: a head-start matcher whose track was never confirmed is let go once the listener has heard this much. */
    static final double PRE_UNCONFIRMED_RETIRE_S = 20.0;
    /** SP-145: the head-start reader goes on this far past a located song's end (the end must be heard to be judged). */
    static final double PRE_PAST_END_S = 6.0;
    /** SP-145: this much head-start sound must be in hand before a job may start while the player's gate is shut. */
    static final double PRE_MIN_S = ThemeLive.EARLY_MIN_HEARD_S;

    /**
     * SP-145: sound of this file was read ahead of the player (ThemeLivePrelisten) and no opening is known yet: a
     * job may start although the gate is shut. It then polls only its head-start feeds, never the listener.
     */
    static boolean preReady(In in) {
        try {
            if (in.hasOp || in.url == null || in.url.isEmpty()) return false;
            ThemeLivePrelisten.Window w = ThemeLivePrelisten.windowFor(in.vid, in.url);
            return w != null && !w.discarded() && w.edgeS() >= PRE_MIN_S;
        } catch (Throwable bad) {
            return false;
        }
    }

    /** Null = start now; else the reason word for the log. Cheapest and most common first. */
    public static String admit(In in) {
        if (in == null || in.vid == null || in.vid.isEmpty()) return "no-vid";
        if (!in.enabled) return "setting-off";
        if (OneAheadThemes.episodeOf(in.vid) <= 0) return "no-episode";
        if (!(in.durSec > 0)) return "no-duration";
        if (in.hasOp && in.hasCredits) return "nothing-missing";
        if (!in.governorOpen && !preReady(in)) return "governor"; // SP-145
        if (in.durSec - Math.max(0.0, in.posSec) < 3 * END_MARGIN_S) return "near-end";
        if (OneAheadThemes.kitsuOf(PlayingChecks.metaIdOf(in.vid), in.vid).isEmpty() && in.malId <= 0) {
            if (in.awaitingId) return "no-anime-id-yet";
            // SP-20: the stored clip is an opening only, so an episode whose
            // credits are the missing type is refused; anime credits use the song path.
            if (in.hasOp) return "not-anime";
            if (!OneAheadStoredClip.cachedFileReady(in.storeDir, in.vid)
                    && !OneAheadSp75.sp309LiveReady(in.storeDir, in.vid)) return "not-anime";
        }
        return null;
    }

    /**
     * The PlayingMemo decision for a theme range of the playing file: locked once shown or within 30 s,
     * button-only when it arrives less than 3 s ahead of the playhead. {@code found} false = no such range.
     */
    public static PlayingMemo.Result remember(PlayingMemo memo, String vid, String label, boolean found,
                                              double start, double end, double posSec, PlayingMemo.Env env) {
        boolean prov;
        synchronized (LOCK) { prov = found && provKeys.contains(vid + "|" + label); }
        return remember(memo, vid, label, found, start, end, posSec, env, prov);
    }

    public static PlayingMemo.Result remember(PlayingMemo memo, String vid, String label, boolean found,
                                              double start, double end, double posSec, PlayingMemo.Env env,
                                              boolean provisional) {
        return memo.apply(vid, "theme|" + label, label, found, start, end, true, provisional, Double.NaN, "none", posSec, env);
    }

    // ---------------------------------------------------------------- one run for one playing file

    /** Ahead ending windows: Range 1 covers the ED, Range 2 the fallback before it. */
    static List<double[]> aheadRanges(double durSec) {
        List<double[]> out = new ArrayList<double[]>();
        double r1from = Math.max(0.40 * durSec, durSec - 300.0);
        if (durSec - r1from >= ThemeLive.PREFIX_S) out.add(new double[]{r1from, durSec});
        double r2from = Math.max(0.40 * durSec, durSec - 540.0);
        double r2to = Math.max(0.40 * durSec, durSec - 300.0);
        if (r2to - r2from >= ThemeLive.PREFIX_S) out.add(new double[]{r2from, r2to});
        return out;
    }

    /**
     * SP-331: seconds of sound per second coming in at a source's edge, over the last 1-2.5 s of polls. NaN until
     * measured; a jump of the edge backwards or more than {@link #JUMP_S} forwards (a seek) starts over.
     */
    static final class EdgeRate {
        static final double JUMP_S = 15.0;
        private long t0 = -1;
        private double e0, last = -1, rate = Double.NaN;

        void sample(long ms, double edge) {
            if (!(edge >= 0)) return;
            if (t0 < 0 || edge < last - 0.5 || edge > last + JUMP_S) { t0 = ms; e0 = edge; last = edge; rate = Double.NaN; return; }
            last = edge;
            long dt = ms - t0;
            if (dt >= 1000L) rate = (edge - e0) * 1000.0 / dt;
            if (dt >= 2500L) { t0 = ms; e0 = edge; }
        }

        double rate() { return rate; }
    }

    /**
     * SP-338: one targeted read of the playing file around a located song's predicted end, matched on its own
     * thread by a matcher of its own (a mid-song lock on the song's last seconds). One per opening, whichever song
     * file's matcher asked first. The stage thread reads {@link #state} and then the result fields.
     */
    static final class Probe {
        static final int RUNNING = 0, HIT = 1, MISS = 2;
        final ThemeLiveFeed feed;
        final double fromS, toS, coreStartS, coreEndS, speed;
        final long startMs;
        volatile int state = RUNNING;
        volatile double tailEndS = Double.NaN;
        volatile String why = "";
        volatile long tookMs = -1;
        volatile ThemeLiveFeed own;
        volatile boolean cancelled;
        boolean used, fired, released, said, broke;
        String song; // SP-347b: the song the probe is for

        Probe(ThemeLiveFeed feed, double fromS, double toS, double coreStartS, double coreEndS, double speed, long startMs) {
            this.feed = feed; this.fromS = fromS; this.toS = toS; this.coreStartS = coreStartS; this.coreEndS = coreEndS;
            this.speed = speed; this.startMs = startMs;
        }
    }

    private static final class Kind {
        final String label;
        final boolean tail;
        List<ThemeLiveFeed> feeds;
        final List<ThemeLive.Clip> pending = new ArrayList<ThemeLive.Clip>();
        Map<ThemeLiveFeed, String> ids = new HashMap<ThemeLiveFeed, String>();
        Map<ThemeLiveFeed, String> logged = new HashMap<ThemeLiveFeed, String>();
        /** SP-130: restarts of each feed already written to the log. */
        final Map<ThemeLiveFeed, Integer> restartsSeen = new HashMap<ThemeLiveFeed, Integer>();
        final Set<String> prepLogged = new HashSet<String>();
        volatile boolean done, loadDone;
        boolean heard, clipsLogged;
        boolean aheadDone, aheadAttempted;
        long sinceMs = -1, loadStartMs;
        int loadedCount;
        String lastReject = "no-clips";
        /**
         * SP-28 AUTO end state (openings since SP-28a, endings since SP-28b): unanimous stored
         * TV-edit length (-1 = none deposited yet, first sighting), jumps fired (at most
         * a partial + one follow-up), first jump end and last delivered end (-1 = none).
         * Later extensions only update the saved timestamp (memo lock).
         */
        double storedLenS = -1;
        int jumps;
        double firstEnd = Double.NaN, deliveredEnd = -1;
        /** SP-326: start the player got for the open early piece (after SP-198), and the untrimmed start it was cut from. */
        double sinkStartS = Double.NaN, earlyFromS = Double.NaN;
        /** SP-326: the last autoFireAt only made the open early piece longer (not a skip decision of its own). */
        boolean grewOnly;
        boolean provOpen;
        ThemeLiveFeed provFeed;
        /** SP-145 (review 3): provFeed took the open provisional over from a retired head-start matcher and has not
         * located the song itself yet: its SEARCHING is not a retraction (a rejection, a disagreeing start, the
         * type's end and the run's end still take the provisional back). */
        boolean provInherited;
        /** SP-145c (review): the open provisional piece came from a head-start matcher (it may have a listener heir by now). */
        boolean provFromPre;
        /** SP-145 (review 4): songs whose listener matcher got PRE_MISSED_S past the head-start matcher's place with
         * nothing. Latched: the reader that is let go for it must not be stopped again when its matcher moves on. */
        final Set<String> preMissed = new HashSet<String>();
        /** SP-138: the range the last acceptTrust call judged (NaN = none): what a VERIFIED episode adds to the memory. */
        double lastTe0 = Double.NaN, lastTe1 = Double.NaN;
        /** SP-138: the whole opening went out from the season memory; the wait for a backlog was logged. */
        boolean memFired, memWaitLogged, memOutLogged, sp263Held;
        /** SP-266: while an opening's final range is judged: clean start/end bounds (NaN = none) and whether it is button only. */
        double cleanFrom = Double.NaN, cleanTo = Double.NaN;
        boolean buttonOnly;
        /** SP-138: what the memory said per song (asked once), null entries = nothing usable. */
        final Map<ThemeLiveFeed, double[]> memSeen = new HashMap<ThemeLiveFeed, double[]>();
        /** SP-138: the speed each answer in memSeen was asked for (a PAL copy is another ruler). */
        final Map<ThemeLiveFeed, Double> memSpeed = new HashMap<ThemeLiveFeed, Double>();

        /** SP-145: feeds that read a window of their own (the head-start reader's) instead of the listener. */
        final Map<ThemeLiveFeed, ThemeLiveFeed.Source> own = new HashMap<ThemeLiveFeed, ThemeLiveFeed.Source>();
        /** SP-145: confirmed head-start locks by song, kept after their matcher was retired (the agreement rule needs them). */
        final Map<String, ThemeLive.Out> preLocks = new HashMap<String, ThemeLive.Out>();
        /** SP-145: head-start feeds whose window has ended and that have taken all of it: retired at their next turn. */
        final Set<ThemeLiveFeed> preDrained = new HashSet<ThemeLiveFeed>();
        /** SP-145: where the listener's sound ended in the round being made (-1 = it has none, or the gate is shut). */
        double liveEdgeS = -1;
        /** SP-145: songs whose head-start matcher came ready-made from the pre-matcher. */
        final Set<String> preIds = new HashSet<String>();
        /** SP-331: how fast the listener's and the head start's sound come in; a first jump is being held (from playhead). */
        final EdgeRate earRate = new EdgeRate(), preRate = new EdgeRate();
        boolean holdOn, holdSaid;
        double holdAt = Double.NaN;
        ThemeLiveFeed holdFeed;
        /** SP-338: this opening's one end probe (null = none started; stop() reads it from another thread), and the
         * matchers that were told why they start none. */
        volatile Probe probe;
        final Set<ThemeLiveFeed> probeNo = new HashSet<ThemeLiveFeed>();

        Kind(String label, boolean tail) {
            this.label = label;
            this.tail = tail;
        }
    }

    /** One playing file. {@link #poll} is the whole logic (tests call it directly); {@link #run} loops it. */
    public static final class Job implements Runnable {
        public final String vid;
        private final double durSec;
        private final Clips clips;
        private final Heard heard;
        private final Sink sink;
        private final Logger log;
        private final List<Kind> kinds = new ArrayList<Kind>();
        private volatile boolean stopped;
        private volatile double posSec;
        private volatile long tickMs;
        private volatile boolean finished;
        /** {@link #fileKey} of the file this job runs for (set by onTick before the thread starts). */
        volatile String fileKey = "";
        int gen;
        /** {@link In#streamKey} of the file this job runs for (set by onTick, default "" = no deposit). */
        volatile String streamKey = "";
        /** SP-138: folder of the season's song-end memory (set by onTick; null = no memory, nothing read or written). */
        volatile File memDir;
        /** SP-354: the playing link (set by onTick; "" = none): the stored results are keyed by its file identity. */
        volatile String playUrl = "";

        /** SP-354: hands a verified whole song to the stored results of the playing file, on a thread of its own. */
        private void sp354Persist(final double start, final double end) {
            final File dir = memDir;
            final String u = playUrl;
            if (pre != null && pre.standIn() && end == lateEndS && !lateStored) return; // SP-364: once its end check is back
            if (dir == null || u == null || u.isEmpty()) return;
            try {
                Thread th = new Thread(() -> {
                    String line = sp354PersistSong(dir, vid, u, durSec, start, end);
                    try { log.line("theme-live vid=" + vid + " " + line); } catch (Throwable ignored) { }
                }, "sp354-store");
                th.setDaemon(true);
                th.setPriority(Thread.MIN_PRIORITY);
                storing = th;
                th.start();
            } catch (Throwable ignored) { /* the song still went to the player */ }
        }
        /** Last polled playhead and when it last moved: the SP-28 policy fires partials only for
         * live playback (a frozen playhead waits for the full verify at zero cost). */
        private double lastPos = Double.NaN;
        private long lastMoveMs = -1;
        /** SP-197 (review 2): the job runs on an anime (an id is known), not on a show with a stored opening clip only. */
        volatile boolean anime;
        /** The player's gate (buffering, seek windows): while closed nothing is polled. SP-145: the one exception is
         * a head-start round (poll with preOnly), which reads its own window and never the listener or the player. */
        volatile boolean gateOpen = true;
        volatile Ahead ahead;
        volatile boolean workerActive, detectorOpen = true;
        volatile boolean hasOp, hasCredits;
        /** CR-3: length of the held detector credits that are short of an ending song (0 = none): only a whole song may replace them. */
        volatile double shortCreditsS;
        volatile String audioLang = "";
        volatile int audioChannels;
        volatile ThemeLiveFeed aheadFeed;
        /** SP-338: the clock of the poll being made; test seam: the end probe runs inside the poll that starts it. */
        private long pollNowMs;
        volatile boolean probeInline;
        /** SP-145: this file's head-start window (set by onTick before the thread starts; null = none). */
        volatile ThemeLivePrelisten.Window pre;

        public Job(String vid, double durSec, boolean wantOp, boolean wantCredits, Clips clips, Heard heard,
                   Sink sink, Logger log) {
            this.vid = vid;
            this.durSec = durSec;
            this.clips = clips;
            this.heard = heard;
            this.sink = sink;
            this.log = log;
            if (wantOp) kinds.add(new Kind(OP, false));
            if (wantCredits) kinds.add(new Kind(CREDITS, true));
        }

        public void setAhead(Ahead a) { ahead = a; }

        void state(boolean hasOpIn, boolean hasCreditsIn, boolean workerActiveIn, boolean detectorOpenIn,
                   String audioLangIn, int audioChannelsIn) {
            hasOp = hasOpIn;
            hasCredits = hasCreditsIn;
            workerActive = workerActiveIn;
            detectorOpen = detectorOpenIn;
            audioLang = audioLangIn == null ? "" : audioLangIn;
            audioChannels = audioChannelsIn;
        }

        /** Opening work settled and no :oneahead job for this vid: the ahead read may start. */
        boolean opDone() {
            if (workerActive) return false;
            for (Kind k : kinds) if (!k.tail && !k.done) return false;
            return true;
        }

        public boolean finished() { return finished; }

        public void stop() {
            stopped = true;
            waitOver(false, System.currentTimeMillis()); // VLC-3
            try {
                lateTail(posSec, true); // SP-363
                ThemeLivePrelisten.Window w = pre;
                if (w != null) {
                    w.stop("job-stop");
                    w.tail.cancel(); // SP-360
                    ThemeLivePrelisten.release(w);
                }
            } catch (Throwable ignored) { }
            for (Kind k : kinds) {
                cancelProbe(k); // SP-338
                List<ThemeLiveFeed> fs = k.feeds; // finish() clears it on the stage thread
                if (fs != null) for (ThemeLiveFeed f : new ArrayList<ThemeLiveFeed>(fs)) f.cancel();
            }
            try {
                ThemeLiveFeed af = aheadFeed;
                if (af != null) af.cancel();
            } catch (Throwable ignored) { }
            try {
                StandInAheadProbe p = standInAheadProbe;
                if (p != null) p.cancelled = true;
                standInAheadProbe = null;
            } catch (Throwable ignored) { }
            try {
                Ahead a = ahead;
                if (a != null) a.close();
            } catch (Throwable ignored) { }
        }

        void tick(double pos, long nowMs) {
            synchronized (waitLock) {
                waitOver(true, nowMs);
                posSec = pos;
                tickMs = nowMs;
            }
        }

        /** VLC-3: a player with no length yet is waited for this long after the last tick; its poll must be this fresh. */
        private static final long NO_LENGTH_WAIT_MS = 30_000L, NO_LENGTH_FRESH_MS = 3_000L;
        private volatile long noLengthMs;
        private volatile String noLengthPlayer;
        /** Its own lock: the job's monitor is held around work that must not meet the stage's LOCK. */
        private final Object waitLock = new Object();
        private boolean waitedForLength, waitLogged;

        /**
         * No tick for GONE_MS, and no player still coming up without a length (VLC-3: the backup player, 11-14 s).
         * Deliberate: any player of this episode with no duration yet is waited for, ExoPlayer too.
         */
        boolean playerGone(long now) {
            synchronized (waitLock) {
                long quiet = now - tickMs;
                if (quiet <= GONE_MS) return false;
                if (quiet > NO_LENGTH_WAIT_MS || now - noLengthMs > NO_LENGTH_FRESH_MS) {
                    waitOver(false, now);
                    return true;
                }
                waitedForLength = true;
                return false;
            }
        }

        /** One line per job that used the extra wait: whether a duration arrived in it. */
        void waitOver(boolean arrived, long now) {
            synchronized (waitLock) {
                if (!waitedForLength || waitLogged) return;
                waitLogged = true;
                log.line("theme stage " + (arrived ? "waited" : "gave up waiting") + " for duration player="
                        + noLengthPlayer + " waited_ms=" + (now - tickMs));
            }
        }

        /** True when no kind ever heard audio and no ahead read ran: the job starved, so a later tick may start it again. */
        public boolean starved() {
            for (Kind k : kinds) if (k.heard || k.aheadAttempted) return false;
            return true;
        }

        boolean incomplete() {
            for (Kind k : kinds) if (!k.done) return true;
            return false;
        }

        private void addFeed(Kind k, ThemeLive.Clip c) {
            ThemeLiveFeed f = new ThemeLiveFeed(c, LOCATE_EVERY_S);
            if (!k.tail) f.capHeadTo(OneAheadThemeMatcher.HEAD_S);
            // SP-28b: the tail instance scans with the early start lock on (like head);
            // the tail window gate + lockConfirmed + sane + tailStart gates stay in autoFireEd.
            else f.floorTailTo(Math.max(0, durSec - OneAheadPlanner.tailSec(durSec))).earlyLock(true);
            k.feeds.add(f);
            k.ids.put(f, c.id);
            // SP-145: the same song once more, on the sound the head-start reader has. A matcher of its own: the
            // two sources are never joined, so no seam between two decoders can weaken a window.
            ThemeLivePrelisten.Window w = pre;
            if (!k.tail && w != null && !k.preIds.contains(c.id)) { // unless the pre-matcher's one was taken over
                ThemeLiveFeed pf = new ThemeLiveFeed(c, LOCATE_EVERY_S);
                pf.capHeadTo(OneAheadThemeMatcher.HEAD_S);
                pf.shiftBy(preShiftS, preEndCutS); // SP-355
                k.feeds.add(0, pf);
                k.ids.put(pf, c.id);
                k.own.put(pf, w);
            }
        }

        /**
         * SP-145: takes over the matchers that worked on the head-start window before this job existed (the
         * pre-matcher's thread has ended by then, see ThemeLivePrelisten.Window.handOver). They read the window,
         * never the listener, and are handled like any feed of the type from here on.
         */
        private void adoptPre(Kind k) {
            ThemeLivePrelisten.Window w = pre;
            if (w == null) return;
            try {
                String state = "";
                for (Map.Entry<String, ThemeLiveFeed> e : w.handOver().entrySet()) {
                    ThemeLiveFeed f = e.getValue();
                    k.feeds.add(f);
                    k.ids.put(f, e.getKey());
                    k.own.put(f, w);
                    k.preIds.add(e.getKey());
                    ThemeLive.Out o = f.last();
                    state += " " + e.getKey() + "=" + (o == null ? "-" : o.phase + "/" + round(o.heardS));
                }
                if (!k.preIds.isEmpty()) log.line("theme-live vid=" + vid + " " + k.label + " prelisten matchers taken:" + state);
            } catch (Throwable ignored) {
                // the job makes its own
            }
        }

        private void drainPending(Kind k) {
            List<ThemeLive.Clip> arrived = null;
            synchronized (k.pending) {
                if (!k.pending.isEmpty()) {
                    arrived = new ArrayList<ThemeLive.Clip>(k.pending);
                    k.pending.clear();
                }
            }
            if (arrived != null && k.feeds != null) {
                for (ThemeLive.Clip c : arrived) addFeed(k, c);
            }
        }

        private boolean pendingEmpty(Kind k) {
            synchronized (k.pending) { return k.pending.isEmpty(); }
        }

        /**
         * Loads the kind's songs once (network fetch and decode). A {@link StreamClips} loader runs
         * asynchronously and delivers clips one by one without blocking the first heard windows; a plain
         * {@link Clips} loader runs synchronously here. False when there are no songs (the kind is finished).
         */
        private boolean ensureFeeds(final Kind k) {
            if (k.feeds != null) {
                boolean done = k.loadDone;
                drainPending(k);
                if (done && !k.clipsLogged) {
                    k.clipsLogged = true;
                    log.line("theme-live vid=" + vid + " " + k.label + " clips=" + k.loadedCount
                            + " loadMs=" + (System.currentTimeMillis() - k.loadStartMs));
                }
                if (done && k.feeds.isEmpty()) { finish(k, k.loadedCount == 0 ? "no-clips" : k.lastReject); return false; }
                return !stopped;
            }
            k.loadStartMs = System.currentTimeMillis();
            k.feeds = new ArrayList<ThemeLiveFeed>();
            if (!k.tail) adoptPre(k); // SP-145: the matchers that already worked on the head-start window
            if (clips instanceof StreamClips) {
                ((StreamClips) clips).start(vid, !k.tail, new ClipSink() {
                    @Override public boolean onClip(ThemeLive.Clip c) {
                        synchronized (k.pending) {
                            if (stopped || k.done) return false;
                            if (c != null) { k.pending.add(c); k.loadedCount++; }
                            return true;
                        }
                    }
                }, new Runnable() {
                    @Override public void run() { k.loadDone = true; }
                });
                boolean done = k.loadDone;
                drainPending(k);
                if (done && !k.clipsLogged) {
                    k.clipsLogged = true;
                    log.line("theme-live vid=" + vid + " " + k.label + " clips=" + k.loadedCount
                            + " loadMs=" + (System.currentTimeMillis() - k.loadStartMs));
                }
                if (done && k.feeds.isEmpty()) { finish(k, "no-clips"); return false; }
                return !stopped;
            }
            for (ThemeLive.Clip c : clips.load(vid, !k.tail)) {
                addFeed(k, c);
                k.loadedCount++;
            }
            k.loadDone = true;
            if (!k.clipsLogged) {
                k.clipsLogged = true;
                log.line("theme-live vid=" + vid + " " + k.label + " clips=" + k.feeds.size()
                        + " loadMs=" + (System.currentTimeMillis() - k.loadStartMs));
            }
            if (k.feeds.isEmpty()) { finish(k, "no-clips"); return false; }
            return !stopped;
        }

        /** SP-143: the heard edge at the last round that took sound, and when; for the listener's pace. */
        private double paceEdgeS = -1;
        private long paceAtMs;
        /** SP-143: where the feeds stood (their read positions added up) when the wait was last asked. */
        private double paceTakenS = Double.NaN;

        /**
         * SP-143: the wait before the next round, asked right after a round (stage thread only). Reads the
         * listener's spans once more per open opening type and asks each feed how far its next chunk is.
         * A short wait needs a feed that moved since the last question: a feed the round did not poll cannot
         * keep the thread turning. It also needs that no feed is between its two standing-still polls (see
         * ThemeLiveFeed.stallPending). Never throws; anything unexpected is the normal wait.
         */
        long nextWaitMs(long nowMs) {
            try {
                double until = Double.MAX_VALUE, edge = -1, taken = 0;
                boolean stalled = false;
                for (Kind k : kinds) {
                    if (k.done) continue;
                    List<ThemeLiveFeed> fs = k.feeds;
                    if (fs == null || fs.isEmpty()) continue;
                    if (k.tail) { // SP-143 (review): an ending feed between its two standing-still polls holds the wait too
                        for (ThemeLiveFeed f : fs) if (f.stallPending()) stalled = true;
                        continue;
                    }
                    boolean open = gateOpen; // SP-145: while the gate is shut the listener is not read, not even its spans
                    ThemeLiveFeed.Source src = open ? heard.source(false) : null;
                    List<double[]> sp = src == null ? null : src.spans();
                    for (ThemeLiveFeed f : fs) {
                        ThemeLiveFeed.Source own = k.own.get(f); // SP-145: a head-start feed is asked about its own window
                        if (own == null && !open) continue;
                        double[] a = f.ahead(own != null ? own.spans() : sp);
                        // a head-start window is one span: nothing can take over, its standing still holds nobody
                        if (own == null && f.stallPending()) stalled = true;
                        if (a == null) continue;
                        until = Math.min(until, a[0]);
                        edge = Math.max(edge, a[1]);
                        taken += a[2];
                    }
                }
                double rate = 0;
                if (edge >= 0 && paceEdgeS >= 0 && edge >= paceEdgeS && nowMs - paceAtMs >= 20L) {
                    rate = (edge - paceEdgeS) * 1000.0 / (nowMs - paceAtMs);
                }
                paceEdgeS = edge;
                paceAtMs = nowMs;
                boolean moved = taken != paceTakenS;
                paceTakenS = taken;
                return pollWaitMs(moved && !stalled ? until : Double.MAX_VALUE, rate);
            } catch (Throwable bad) {
                return POLL_MS;
            }
        }

        /** SP-145: the confirmed lock of a head-start matcher of this song (a living matcher's newest result, else what a retired one left), or null. */
        private ThemeLive.Out preLock(Kind k, String songId) {
            for (ThemeLiveFeed f : k.feeds) {
                if (!k.own.containsKey(f) || !songId.equals(k.ids.get(f))) continue;
                ThemeLive.Out o = f.last();
                if (o != null && o.lockConfirmed && (o.phase == ThemeLive.Phase.LOCATED || o.phase == ThemeLive.Phase.VERIFIED)) return o;
            }
            return k.preLocks.get(songId);
        }

        /** SP-145: the listener's matcher of this song, or null (not loaded yet, dropped, rejected). */
        private ThemeLiveFeed listenerOf(Kind k, String songId) {
            for (ThemeLiveFeed f : k.feeds) if (!k.own.containsKey(f) && songId.equals(k.ids.get(f))) return f;
            return null;
        }

        /**
         * SP-145: how long the head-start reader goes on. Before the listener has sound it reads freely. Once the
         * player loads sound itself the two share the link.
         * No song located for good: the reader goes on to twice what it had at that moment (a lock that far is
         * found sooner this way; beyond, the listener alone is sooner) and ends when the listener has more.
         * A confirmed lock: the reader may be needed to the song's end (plus {@link #PRE_PAST_END_S}). It is ENDED
         * only by a measured fact: the listener's own matcher of the song has located it at the same place AND has
         * matched past everything the reader read. A forecast decides only who has the link meanwhile: reading on
         * (sharing the link with the player) the reader is first when its lead is more than half of what is left;
         * otherwise it WAITS, paused, and reads on again when there is no listener matcher of the song (not
         * loaded, rejected, or dropped by the agreement rule in poll() for locating the song elsewhere) or when
         * that matcher is {@link #PRE_MISSED_S} past the head-start matcher and still has nothing.
         * History. Ended by the forecast: round ZTw, Mushi-Shi S1E3, the listener's matcher then locked a repeat
         * and was dropped, nobody finished, 73 s of the opening were shown. Never waiting: round ZUb, Dragon Ball
         * Super S1E4, reader and player shared the link, whole opening 17.2 s after the first picture (13.0 s
         * waiting, round ZTy; 14.0 s without a head start).
         */
        private void steerPre(Kind k, ThemeLiveFeed.Source liveSrc, double pos) {
            ThemeLivePrelisten.Window w = pre;
            if (w == null || w.stopped() || liveSrc == null) return;
            try {
                // SP-347: started over on another copy or track, no sound yet: not 'overtaken' (a copy may reach 240 s)
                // (review 10) restarted before this job saw it; SP-359: or a copy that has just begun (TV 12-22 The Glory S1E2: 1.0 s of it
                // read when the listener had 1.9 s: ended as 'overtaken', two jumps)
                if (!preCatchSeen) { preCatchSeen = true; preCatching = w.gen > 0 || w.standIn(); }
                if (w.switching()) {
                    preCatching = true;
                    if (pos > ThemeLivePrelisten.STANDIN_MAX_S) w.stop("not-from-start");
                    else if (w.switchingTooLong(System.currentTimeMillis())) w.stop("switch-timeout"); // SP-347c (review 1): never waits for ever
                    return;
                }
                if (pos > w.maxS()) { w.stop("not-from-start"); return; } // SP-347: a copy's window reaches further
                List<double[]> sp = liveSrc.spans();
                if (sp.isEmpty()) return;
                double live = sp.get(0)[1];
                String song = null;
                ThemeLive.Out lock = null;
                for (ThemeLiveFeed f : k.feeds) {
                    if (!k.own.containsKey(f)) continue;
                    ThemeLive.Out o = f.last();
                    if (o != null && o.lockConfirmed && o.phase == ThemeLive.Phase.LOCATED) { lock = o; song = k.ids.get(f); break; }
                }
                // SP-347 (review 9): a window that started over reads from 0 behind the listener: it is not 'overtaken' (nor
                // limited; SP-355: nor 'listener-faster') until it has passed the listener or PRE_CATCHUP_MS after its first sound
                if (preCatching) {
                    long fs = w.firstSoundMs; // (review 10) -1 = no sound yet: still catching up
                    if (w.edgeS() + preShiftS > live || (fs >= 0 && System.currentTimeMillis() - fs > PRE_CATCHUP_MS)) preCatching = false;
                }
                if (lock == null || song == null) {
                    w.pause(false);
                    if (preCatching) return;
                    if (!w.limited() && !w.light()) w.limitTo(2.0 * w.edgeS()); // SP-359: a light one reads on: an opening after a cold open is known before it starts
                    if (live >= w.edgeS()) w.stop("overtaken");
                    return;
                }
                if (pos >= lock.endS - MIN_LEFT_S) { w.stop("past-lock"); return; } // (review 3) a start at a saved position behind the song
                w.setLimit(lock.endS - preShiftS + PRE_PAST_END_S); // SP-355: the limit is on the copy's clock
                ThemeLiveFeed lf = listenerOf(k, song);
                ThemeLive.Out lo = lf == null ? null : lf.last();
                boolean agrees = lo != null && (lo.phase == ThemeLive.Phase.LOCATED || lo.phase == ThemeLive.Phase.VERIFIED)
                        && Math.abs(lo.startS - lock.startS) <= PRE_SAME_START_S;
                // ended by a fact only: the same lock, and matched past everything the reader read
                if (agrees && lo.heardS >= w.edgeS() + preShiftS && !preCatching) { w.stop("listener-faster"); return; }
                // Who has the link meanwhile. What the listener hears is what the player loads, and reader and player
                // share one link: reading on, the reader is at the song's end before the listener alone would be only
                // when its lead is more than half of what is left. Otherwise it waits (its connection closed) ...
                boolean first = leads(w.edgeS() + preShiftS, lock.endS, live);
                // ... unless the listener's matcher got well past where the song was found and had nothing: only the reader
                // can finish. Latched (review 4): judged against the head-start matcher's place, which moves on as soon as
                // the reader reads again; unlatched, the reader was stopped and let go every few seconds.
                if (agrees) k.preMissed.remove(song);
                else if (lo != null && lo.phase == ThemeLive.Phase.SEARCHING && lo.heardS > lock.heardS + PRE_MISSED_S) k.preMissed.add(song);
                boolean missed = k.preMissed.contains(song);
                // SP-355: another, light copy is not the playing file: it takes next to nothing of the link and never waits (TV 12-21 The
                // Glory S1E2: 28.7 s read, then paused; ended 'unconfirmed' 1.4 s before the line-up; two jumps)
                w.pause(!(lf == null || first || missed || w.light()));
            } catch (Throwable ignored) {
                // the reader's own caps end it
            }
        }

        /** SP-145c: the head start's track is known to be the playing one (asked again every round). */
        private boolean preTrackOk;
        /** SP-347b: the playing file is heavy by the SP-347 rule: no song-end probe (it cannot answer in time). */
        private boolean heavyFile;
        /** SP-347 (review 9): the head-start window was seen starting over (switching): it catches up before the overtaken rule. */
        private boolean preCatching, preCatchSeen;
        static final long PRE_CATCHUP_MS = 5000L;

        /**
         * SP-145c: the head start must have read the audio track that is playing. Another track of the same file can
         * carry the song differently (round ZUd: the file's default track against the Japanese one that played; the
         * stored range ended 8 s inside the story). Until the playing track is named AND the reader has chosen its
         * own there is no verdict, and poll() acts on nothing a head-start matcher says. The same language (and, when
         * the file has several tracks of that language, the same channels): confirmed. Anything else, an untagged
         * reader track included: everything from the head start goes (its matchers, the locks kept from retired ones,
         * a provisional piece it gave, whoever holds it now) and the listener works alone, as without a head start.
         * Asked every round, so a track the viewer switches to later is judged too.
         * (review 2) Where the file has SEVERAL tracks of the playing language only the channels tell them apart:
         * both counts must be known and equal. The reader's is final once it has chosen (unknown = dropped); the
         * player's can come a moment after its language: until then nothing is confirmed and nothing dropped.
         * AFTER a confirmation nothing is waited for: a playing track that loses its name (the viewer chose an
         * untagged track) is no longer provably the track that was read: dropped like any other difference.
         * SP-197 (TV 12-06, round ZVp1: the reader had 62-75 s of sound at the first picture and it was thrown away,
         * 'read=jpn/2 playing=jpn/6' and 'read=-/2 playing=-/0'; the skip came 6-8 s later from the listener alone):
         * (1) the LANGUAGE alone confirms. Tracks of one language in one file carry the song at the same time (a
         * stereo and a 5.1 track of the same sound), and the reader takes the cheapest of them, so the channel
         * count no longer tells tracks apart; what review 2 asked for above is given up for that. Another language
         * is dropped as before (round ZUd). (2) A file with ONE audio track: what plays from it is the track that
         * was read. Confirmed at once, tagged or not, without waiting for the player to name its track; a player
         * that names another language than the reader saw contradicts the one-track list and is judged by (1).
         */
        private void checkPreTrack() {
            ThemeLivePrelisten.Window w = pre;
            if (w != null && w.heavy()) heavyFile = true; // SP-347b: kept after the head start is let go
            if (w == null) return;
            try {
                String playing = ThemeLivePrelisten.normLang(audioLang);
                if (!w.trackChosen()) return; // no verdict yet: the reader has not chosen its track
                // SP-220: sound of another copy: no verdict before the playing file's own sound has lined the two up,
                // and (review) no confirmation given before the window turned out to be another copy holds
                if (w.standIn() && lineUp == 0) { preTrackOk = false; return; }
                String read = w.readLang();
                // no verdict yet: the player has never named a track. ((review 3) An UNTAGGED reader track can never be
                // confirmed, so it does not wait for the player: it falls through to the drop.)
                // SP-197: the file has ONE audio track and the player does not contradict it: the same track
                boolean sole = !w.standIn() && w.readTotal() == 1 && (playing.isEmpty() || playing.equals(read));
                // On Compose builds without LiveEar/track-lang reporting (playing=""), stand-in
                // waveform line-up via AheadReader already proved acoustic match against the playing file.
                boolean aheadOk = w.standIn() && lineUp > 0 && standInAlignedViaAhead && playing.isEmpty() && !read.isEmpty();
                if (lineUp >= 0 && !sole && !aheadOk && !preTrackOk && playing.isEmpty() && !read.isEmpty()) return;
                // SP-197: the language alone (the channels are logged, no longer asked)
                boolean same = (w.standIn() ? lineUp > 0 : lineUp >= 0) && (sole || aheadOk || (!read.isEmpty() && playing.equals(read)));
                String dropWhy = lineUp < 0 ? "line-up" : "track-differs";
                if (same) {
                    if (!preTrackOk) {
                        log.line("theme-live vid=" + vid + " head start confirmed why=" + (sole ? "sole-track" : aheadOk ? "ahead-lineup" : "language") + " read="
                                + (read.isEmpty() ? "-" : read) + "/" + w.readChannels() + " playing=" + (playing.isEmpty() ? "-" : playing)
                                + "/" + audioChannels);
                    }
                    preTrackOk = true;
                    return;
                }
                preTrackOk = false;
                log.line("theme-live vid=" + vid + " head start dropped why=" + dropWhy + " read=" + (read.isEmpty() ? "-" : read) + "/"
                        + w.readChannels() + " playing=" + (playing.isEmpty() ? "-" : playing) + "/" + audioChannels);
                for (Kind k : kinds) {
                    if (k.tail) continue;
                    if (k.provOpen && k.provFromPre) retractProvisional(k, dropWhy);
                    if (k.feeds != null) {
                        for (Iterator<ThemeLiveFeed> it = k.feeds.iterator(); it.hasNext(); ) {
                            ThemeLiveFeed f = it.next();
                            if (!k.own.containsKey(f)) continue;
                            if (k.provFeed == f) retractProvisional(k, dropWhy);
                            f.cancel();
                            it.remove();
                        }
                    }
                    k.own.clear();
                    k.preDrained.clear();
                    k.preLocks.clear();
                    k.preMissed.clear();
                }
                pre = null;
                w.tail.cancel();
                w.discard(dropWhy);
                ThemeLivePrelisten.release(w);
            } catch (Throwable ignored) {
                // asked again next round
            }
        }

        /**
         * SP-278: the stand-in's line-up stretch may start at most this far into the song (the first picture came 2.4-3.1 s
         * into the file in the TV extracts of 12-11). Further in, the play joined mid-song and the listener's own matcher
         * decides, as before (SP-244); a later stretch would also be more exposed to a repeated chorus.
         */
        static final double LINEUP_LATE_S = 10.0;
        /** SP-355: the listener may hear this much (s) past the compared stretch before its own matcher must have the song. */
        static final double OFFSET_WAIT_S = 20.0;
        /**
         * SP-278 (review) / SP-290: a line-up counts only at this peak or above, from the song's first second or a later
         * stretch. Real line-ups in the TV extracts of 12-11: 6, peaks 0.97-1.0. Review probe: a voice over the playing
         * file's song 0.66, a cut with 2 / 4 s more story before a shorter song intro 0.85 / 0.65 (first second; story cut
         * 0.50 / 2.50 / 9.50 s on the main line) or 0.91 / 0.73 (later stretch): all refused, the listener alone cuts 0 s.
         */
        static final double LINEUP_PEAK = 0.95;
        /** SP-278 (review): a stand-in lined up on a later stretch: nothing of it before this second was compared (0 = none). */
        private double lineUpFrom;
        /** SP-278 (review): this round acts on a head-start feed's result (its ranges start no earlier than lineUpFrom). */
        private boolean actingOnPre;

        /** SP-220: the line-up of a head start read from another copy: 0 = not judged yet, 1 = lined up, -1 = refused. */
        private int lineUp;
        /** SP-220: the listener second the pending line-up waits for (0 = none): the unconfirmed head start is kept until then. */
        private double lineUpTo;
        /** SP-355: seconds the copy's sound runs earlier than the playing file (playing = copy + this); 0 = the same clock. */
        private double preShiftS;
        /** SP-359: how much earlier than the copy says its song's end is taken ({@link #placesVerdict}). */
        private double preEndCutS;

        /**
         * SP-359: a copy may also be lined up at TWO places of the song, at least {@link #PLACE_APART_S} apart. Never on one
         * comparison under {@link #LINEUP_PEAK}: both must reach {@link #PLACE_PEAK} and give the same offset within PLACE_SAME_S.
         * Measured 12-22 on the scoreboard's sound (8 s windows as here): the same song in the next episode, another encode, 169
         * pairs: peaks 1 in 20 under 0.853, 1 in 10 under 0.890, half over 0.974; both places at 0.90 or more 139 of 169 (at 0.95
         * only 100); the two offsets never more than 0.001 s apart. The same windows against other sound, 1204 pairs: 999 in 1000
         * peaks at or under 0.736, the two offsets never agreed. 0.90, not lower: a playing file with 2 s more story before a
         * shorter song intro scores 0.85 at the song's start (SP-290); under about 1.3 s, inside the 2 s trim, it scores 0.90.
         */
        static final double PLACE_NEAR_S = 1.0;
        static final double PLACE_APART_S = 20.0, PLACE_PEAK = 0.90, PLACE_SAME_S = 0.15;
        /** SP-359: the most sound (s) the copy may hold after the song's start that the playing file does not account for; the end is taken that much earlier. */
        static final double PLACE_LONGER_MAX_S = 1.0;
        /** SP-359: the listener may hear this much (s) past the second place before the pending measurement is given up. */
        static final double PLACE_WAIT_S = 40.0;
        /** SP-359: the line-up at the song's start, kept while the second place is waited for (null = none yet). */
        private OneAheadThemeConfirm.Lock place1;
        /** The shift and the end cut the copy's results get when it is lined up: known from the first place on. */
        private double place1From, place1Song, place1Cut, place1Shift;
        /**
         * SP-364: a sign of another cut: the copy holds more sound after the song's start than the playing file, and the end was not taken that much earlier for it (a copy
         * lined up at one place only: nobody asked before). A shorter copy is none (The Last of Us, 1.7 s). Then the copy's end is used only where
         * the playing file was found to have the copy's sound. (Two places that disagree, and an end check that did, drop the copy anyway.)
         */
        private boolean cutSign;
        /** SP-359: the first second of the first place that carries the copy's sound, and where the second place was (0 = not lined up so). */
        private int place1Foreign;
        private double place2From, place2Offset;

        /**
         * SP-359: for each whole second of {@code t} (the playing file from {@code from}): does the copy's sound {@code p} (from {@code pFrom}) stand
         * there at this offset ({@code drift} seconds more for each second on)? The score of a whole stretch hides a second or two of
         * story at a cut; each second is scored by itself, so quiet story counts like loud. Measured 12-22 on 138 true pairs of
         * whole songs: in 133 no second is under 0.6 (other sound stays under 0.1). Pure.
         */
        static boolean[] sameSound(float[] t, double from, float[] p, double pFrom, double offset, double drift) {
            int sr = ThemeLiveFeed.RAW_SR;
            boolean[] same = new boolean[t.length / sr];
            float[] a = Track.prep(t), b = Track.prep(p);
            for (int s = 0; s < same.length; s++) {
                int lag = (int) Math.round((from - (offset + drift * (s + 0.5)) - pFrom) * sr);
                same[s] = quiet(t, s * sr, sr) && quiet(p, s * sr + lag, sr); // a pause in both: nothing to compare
                for (int l = lag - 8; l <= lag + 8 && !same[s]; l++) { // 2 ms: the offsets are known to a millisecond
                    double ab = 0, aa = 1e-9, bb = 1e-9;
                    for (int i = s * sr; i < (s + 1) * sr; i++) {
                        float y = i + l >= 0 && i + l < b.length ? b[i + l] : 0f;
                        ab += a[i] * y; aa += a[i] * a[i]; bb += y * y;
                    }
                    same[s] = ab / Math.sqrt(aa * bb) >= SECOND_PEAK;
                }
            }
            return same;
        }

        /** Under about -60 dB over {@code n} samples; false outside the array. */
        private static boolean quiet(float[] x, int at, int n) {
            if (at < 0 || at + n > x.length) return false;
            double e = 0;
            for (int i = at; i < at + n; i++) e += x[i] * x[i];
            return e < 1e-6 * n;
        }

        /** SP-359: the whole seconds up to the last one that is not the copy's sound; the next one may hold the cut, so it is left out too. Pure. */
        static int foreignS(boolean[] same) {
            for (int s = same.length - 1; s >= 0; s--) if (!same[s]) return s + 2;
            return 0;
        }

        /**
         * SP-359: a range of a copy lined up at two places ends where the playing file, as far as the listener has heard it, stops being the
         * copy's sound: never later than {@code e}, and the {@code whole} opening's end where the end check says ({@link #endHolds}). What was not heard yet stands on the copy's matched song, the offset and the end cut.
         */
        private double copyEnd(double e, boolean whole) {
            ThemeLivePrelisten.Window w = pre;
            if (!actingOnPre || w == null || !w.standIn() || place1 == null) return e; // the playing file's own sound: its end was heard there
            EndCheck c = endCheck;
            if (!whole) { } // an early piece ends inside what the copy matched so far
            else if (c != null && c.state == EndCheck.SAME && (c.stopS < e || e >= c.provenFromS - 1.0 && e <= c.provenS)) e = Math.min(e, c.stopS);
            else endUnverified(c == null ? "not-asked" : c.state == EndCheck.SAME ? "other-end" : c.why.isEmpty() ? "late" : c.why, e);
            boolean piece = !whole && cutSign; // SP-364: ends inside the whole seconds of the playing file compared here
            if (!piece && !(place2From > place1From)) return e;
            double seen = 0;
            ThemeLiveFeed.Source live = heard.source(false);
            if (live != null) for (double[] span : live.spans()) {
                double from = Math.max(span[0], place1From + place1Foreign), to = Math.min(Math.min(e, span[1]), w.edgeS() + place1.offset - 1.0); // and as far as the copy was read
                if (!(to - from >= 1.0)) continue;
                float[] t = new float[(int) Math.floor(to - from) * ThemeLiveFeed.RAW_SR];
                if (live.read(from, t, t.length) < t.length) continue;
                boolean[] same = sameAt(w, t, from);
                for (int s = 0; s < same.length; s++) if (!same[s]) {
                    log.line("theme-live vid=" + vid + " sp359 other sound at=" + round(from + s) + " end=" + round(e) + " heard=" + round(to));
                    return from + s - 1; // the cut may lie inside the last second that still matched
                }
                seen = Math.max(seen, from + same.length);
            }
            return piece ? Math.min(e, seen) : e;
        }

        /** SP-360: the playing file has the copy's sound at this end. */
        private boolean endProven(double e) {
            EndCheck c = endCheck;
            return place1 != null && c != null && c.state == EndCheck.SAME && c.stopS >= e && e >= c.provenFromS - 1.0 && e <= c.provenS;
        }

        static final double SECOND_PEAK = 0.6;

        static final double END_HOLD_S = ThemeLiveAuto.HOLD_MAX_S - 2.0;

        /** SP-359: the one end check of this job's copy (null = none started). */
        private EndCheck endCheck;
        private boolean endSaid;

        /**
         * SP-359: the copy's whole song is verified: the playing file is opened now, and read around the song's end once the offset is known.
         * SP-361: already when the copy's song is located: its end is where the song says, and between the two lengths' difference and none
         * the offset hardly matters: the stretch is read at once when that is cheap. TV 12-22: The Glory's check began 7 s after the lock and came
         * too late; The Last of Us waited 4.4 s for it.
         */
        private void startEndCheck(ThemeLive.Out o) {
            final Ahead a = ahead;
            boolean whole = o.phase == ThemeLive.Phase.VERIFIED;
            ThemeLive.Trust t = whole ? coreCap(o.midVerified ? ThemeLive.trustMid(o) : ThemeLive.trust(o), o) : null;
            double end = whole ? t == null || t.rejected() || !(t.endS > t.startS) ? Double.NaN : t.endS : Math.min(o.endS, ThemeTail.songEnd(o) + CORE_TAIL_KEEP_S);
            if (a == null || Double.isNaN(end) || !whole && !o.lockConfirmed) return;
            end += preEndCutS - preShiftS;
            EndCheck was = endCheck;
            // asked for another end than the song turned out to have: once more
            if (was != null && (!whole || was.whole || Math.abs(was.copyEndS - end) <= END_SAME_S)) {
                if (whole && !was.whole && Double.isNaN(was.endS)) was.copyEndS = end; // not asked for yet: as verified (the first song that is: it is the one that is taken)
                was.whole |= whole;
                return;
            }
            if (was != null) was.cancelled = true;
            final EndCheck c = endCheck = new EndCheck();
            c.whole = whole;
            c.copyEndS = end;
            double d = durSec - pre.standInDurS(), e = end - OneAheadThemeMatcher.TRIM_S;
            if (durSec > 0 && Math.abs(d) <= OneAheadProxy.DURATION_GATE_S && lineUp == 0 && place1 == null) c.between = new double[]{e + Math.min(0, d) - 0.3, e + Math.max(0, d) + 0.3};
            runEndCheck(a, c);
        }

        /**
         * SP-366: a job of the worker runs or waits, whichever episode it is for: a check that nobody waits for lets it go first. The playing episode's too: the next one is
         * prepared once ITS result is stored (TV 12-22: queued 28.6 s after the jump instead of 23.0, 11 MB of this check read on the same link meanwhile).
         */
        static boolean workBusy() {
            java.util.function.BooleanSupplier t = workBusyForTest;
            return t != null ? t.getAsBoolean() : OneAheadTrigger.workerBusy();
        }

        static volatile java.util.function.BooleanSupplier workBusyForTest;
        static long lateSkipWaitMs = 60_000L;

        /** SP-366: waits until the skip was made: the playhead leaves for its end in one step. False: gone, or not {@link #lateSkipWaitMs} after the playhead came to its start. */
        private boolean skipped(EndCheck c, double startS, double was, Cancel gone) throws InterruptedException {
            for (long dueMs = 0; !gone.cancelled() && (dueMs == 0 || System.currentTimeMillis() - dueMs < lateSkipWaitMs); Thread.sleep(50)) {
                double p = posSec;
                if (p >= c.endS - 1.0 && p - was > 5.0) return true; // ticks come about every 2 s
                if (dueMs == 0 && p >= startS) dueMs = System.currentTimeMillis();
                was = p;
            }
            return false;
        }

        private void runEndCheck(final Ahead a, final EndCheck c) {
            final double startS = lateStartS, atS = lateFromS;
            final Cancel gone = new Cancel() { @Override public boolean cancelled() { return stopped || c.cancelled; } };
            Thread th = new Thread(new Runnable() { @Override public void run() {
                String[] note = {"no-source"};
                ThemeLiveFeed.Source s = null;
                try {
                    try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
                    boolean go = true;
                    if (c.late) {
                        go = skipped(c, startS, atS, gone);
                        if (!go) note[0] = "no-skip";
                        while (go && workBusy() && !gone.cancelled()) Thread.sleep(100);
                        go &= !gone.cancelled();
                        if (go) log.line("theme-live vid=" + vid + " sp364 late check start why=budget cap_mb=" + END_CHECK_LATE_BYTES / 1e6 + " end=" + round(c.endS)
                                + " waited_ms=" + (System.currentTimeMillis() - c.startMs));
                    }
                    s = !go ? null : a.readEnd(new EndAsk() {
                        @Override public boolean late() { return c.late; }
                        @Override public double endS() { return c.endS; }
                        @Override public double[] between() { return c.between; }
                    }, gone, note);
                } catch (Throwable bad) { note[0] = "error-" + bad.getClass().getSimpleName(); }
                c.tookMs = System.currentTimeMillis() - c.startMs;
                c.why = note[0];
                c.src = s;
                c.state = s == null ? EndCheck.NONE : EndCheck.READ;
            } }, "sp359-end-check");
            th.setDaemon(true);
            th.start();
        }

        /** The end to read around, once the first place has the offset; asked once. */
        private void askEnd() {
            EndCheck c = endCheck;
            ThemeLivePrelisten.Window w = pre;
            if (c == null || !Double.isNaN(c.endS) || place1 == null || !place1.ok || !(place1.peak >= PLACE_PEAK) || w == null || !tailLate && w.tail.pending(w)) return;
            double e = c.copyEndS - OneAheadThemeMatcher.TRIM_S, on = tailLate ? Double.NaN : w.tail.endFor(e); // SP-360: where the titles end, not the song
            e = (Double.isNaN(on) ? e : on) + place1Shift - place1Cut;
            double[] r = c.between;
            if (r != null && (e < r[0] - 1.0 || e > r[1] + 0.2)) { // the stretch read ahead does not hold it
                EndCheck n = new EndCheck();
                n.whole = c.whole;
                n.copyEndS = c.copyEndS;
                n.endS = e;
                c.cancelled = true;
                runEndCheck(ahead, endCheck = n);
                return;
            }
            c.endS = e;
        }

        /** SP-361: the end the song turned out to have is the one asked for within this (the check covers a second before what it read). */
        static final double END_SAME_S = 1.5;

        /** SP-360: the trimmed end {@code e} of a head-start song, or where the titles go on to after it; the same clock. */
        private double tailEnd(double e) {
            ThemeLivePrelisten.Window w = pre;
            double by = preShiftS - preEndCutS, on = w == null || !actingOnPre ? Double.NaN : w.tail.endFor(e - by);
            return Double.isNaN(on) || !(on + by > e) ? e : on + by;
        }

        /** SP-363: the comparison after the song may hold the jump this long past the moment it would go, and only once both sounds are in hand. */
        static final long TAIL_HOLD_MS = 2000L;
        private long tailDueMs = -1;
        private double tailDueS;
        private boolean tailLate;

        /**
         * SP-360: true while the comparison after the song is still out and costs the viewer nothing: up to the skip's own start. SP-363: past it only for the
         * last step, two seconds at most (TV 12-22: held for 6.5 s, and the answer came 0.8 s after the jump). Late = the next play has it.
         */
        private boolean tailHolds(ThemeLive.Out o, double pos) {
            ThemeLivePrelisten.Window w = pre;
            if (w == null || lineUp < 0 || tailLate || !w.tail.pending(w)) return false;
            double start = Math.max(0.0, o.startS) + OneAheadThemeMatcher.TRIM_S;
            if (start > OneAheadThemeMatcher.TRIM_S + SP198_HEAD_S && pos < start - 0.5) return true; // else it is skipped from second 0, before the first picture
            if (tailDueMs < 0) { tailDueMs = pollNowMs; tailDueS = pos; }
            if (w.tail.comparing && pollNowMs - tailDueMs <= TAIL_HOLD_MS && pos - tailDueS <= TAIL_HOLD_MS / 1000.0) return true;
            tailLate = true;
            log.line("theme-live vid=" + vid + " sp363 titles' end not waited for: at=" + round(pos) + " held_ms=" + (pollNowMs - tailDueMs));
            return false;
        }

        /** SP-363: the season remembers this song's end, and whether the titles go on after it is still being heard: by then the song is verified whole. */
        private boolean memoryWaits(Kind k, ThemeLiveFeed f, ThemeLive.Out o, double pos) {
            return !k.memFired && memDir != null && recallMemory(k, f, o) != null && tailHolds(o, pos); // the memory first: a hold given up is given up for good
        }

        /** SP-363: the head start whose comparison came too late for the jump goes on without the opening's side; the playing file's own range, or NaN. */
        private ThemeLivePrelisten.Window late;
        private double lateStartS = Double.NaN, lateEndS = Double.NaN;
        private boolean lateWhole = true;
        /** SP-366: that check waits for other work, so the opening is stored at the jump and only a finding changes it. */
        private boolean lateStored;
        /** The playhead when that range was given to the player. */
        private double lateFromS;
        private volatile Thread storing;
        private EndCheck keepCheck;

        /**
         * SP-363: what came too late for this play is kept for the next one, once the playhead is past it (or the player goes): nothing stored now can
         * make a second jump.
         */
        private void lateTail(double pos, boolean leaving) {
            ThemeLivePrelisten.Window w;
            EndCheck c;
            double on;
            synchronized (this) {
                w = late;
                c = keepCheck;
                if (w == null || !leaving && (w.tail.pending(w) || c != null && c.state == EndCheck.RUNNING)) return;
                on = w.standIn() ? Double.NaN : w.tail.endFor(lateEndS); // the window's clock is the playing file's
                if (!leaving && on > lateEndS && !(pos >= on)) return;
                late = null;
            }
            w.stop("op-late");
            w.tail.cancel();
            boolean copy = w.standIn();
            if (copy ? c == null : !(on > lateEndS)) return;
            if (copy) on = lateCheck(w, c, leaving); // SP-364
            if (copy && lateStored) { // SP-366
                if (on == lateEndS) return;
                try { // what the jump stored is on disk first (a small read of the link comes before it)
                    if (storing != null) storing.join(10_000L);
                } catch (InterruptedException stop) { Thread.currentThread().interrupt(); }
                OneAheadStores.dropSong(memDir, vid);
            }
            if (!(on > lateStartS) || !OneAheadShow.sane(new OneAheadShow.Seg(OP, lateStartS, on), durSec)) {
                if (copy) unstore(vid, OP, fileKey);
                return;
            }
            if (!copy) log.line("theme-live vid=" + vid + " OP sp363 late end stored=" + round(lateStartS) + "-" + round(on) + " was=" + round(lateEndS) + " playhead=" + round(pos));
            if (!fileKey.isEmpty()) store(vid, OP, fileKey, gen, lateStartS, on); // the playback keeps the song it was given as its whole song
            if (lateWhole) sp354Persist(lateStartS, on);
        }

        /**
         * SP-364: the jump went to a copy's end that could not be checked in time; the check has come back since. Did the playing file's song end before the place the jump
         * went to? Then that is counted (one loud line), the file's stored opening gets the true end (none, when it lies before what was read) and this copy
         * is not used for this episode again. The end to store; NaN = none.
         */
        private double lateCheck(ThemeLivePrelisten.Window w, EndCheck c, boolean leaving) {
            c.cancelled = true;
            double on = lateEndS;
            String tag = "theme-live vid=" + vid + " sp364 ";
            if (leaving || c.state != EndCheck.READ) log.line(tag + "late check none why=" + (leaving ? "player-gone" : c.why) + " end=" + round(on));
            else {
                double[] sp = c.src.spans().get(0);
                double a = sp[0], b = Math.min(sp[1], w.edgeS() + place1.offset - 1.0);
                float[] t = new float[Math.max(0, (int) Math.floor(b - a + 1e-6)) * ThemeLiveFeed.RAW_SR];
                boolean[] same = t.length == 0 || c.src.read(a, t, t.length) < t.length ? new boolean[0] : sameAt(w, t, a);
                int n = 0;
                while (n < same.length && same[n]) n++;
                String at = " at=" + round(a) + "-" + round(b) + " same_s=" + n + "/" + same.length + " " + c.why;
                // a whole second of other sound before that place (one that reaches past it may be the fade: false alarms in 9 of 87 late checks of the
                // harness); where one second is all that was read, a good part of it
                boolean over = n < same.length && (same.length == 1 ? on - a >= 0.25 : a + n + 1 <= on);
                if (!over && n > 0) w.markCopy("okcopy"); // SP-366
                if (!over) log.line(tag + (n > 0 ? "late check agrees" : "late check none why=" + (same.length == 0 ? "copy-short" : "unclear")) + " end=" + round(on) + at);
                else {
                    double end = n == 0 ? Double.NaN : a + n - 1; // the cut may lie inside the last second that still matched
                    log.line(tag + "overrun seen by late check s=" + round(on - (n == 0 ? a : end)) + (n == 0 ? " or more" : "") + " copy=" + round(on) + " file=" + round(end) + at);
                    w.markCopy("badcopy");
                    on = end;
                }
            }
            return on;
        }

        private void endUnverified(String why, double e) {
            if (endSaid) return; // once
            endSaid = true;
            log.line("theme-live vid=" + vid + " sp359 end unverified why=" + why + " end=" + round(e));
        }

        /**
         * SP-359: true while the copy's verified opening waits for the check of its end: until it is back, at most {@link #END_HOLD_S} into the song:
         * two seconds (a round or two) before the holds of the first jump end, so that no early piece gets ahead of the whole opening. The sound read is judged here, second by second.
         */
        private boolean endHolds(ThemeLive.Out o, double pos) {
            EndCheck c = endCheck;
            ThemeLivePrelisten.Window w = pre;
            if (lineUp < 0) return true; // refused just now: the next round lets the copy go
            if (c == null || c.cancelled || w == null || !w.standIn() || c.state == EndCheck.SAME) return false;
            if (c.state == EndCheck.NONE) return cutSign && unproven(c);
            double from = Math.max(0.0, o.startS);
            if (c.state == EndCheck.RUNNING) {
                if (pos - from > END_HOLD_S) {
                    endUnverified("late", c.endS);
                    if (!cutSign) return false; // SP-364: it goes on beside the jump (lateCheck); else the listener's matcher goes on alone until it is back
                }
                if (c.heldAt < 0) c.heldAt = Math.max(pos, from + OneAheadThemeMatcher.TRIM_S);
                return true;
            }
            if (Double.isNaN(c.endS)) return true; // SP-364: read ahead of the offset: askEnd says in the next round whether it holds the end
            double[] sp = c.src.spans().get(0);
            double a = sp[0], b = Math.min(sp[1], w.edgeS() + place1.offset - 1.0);
            float[] t = new float[Math.max(0, (int) Math.floor(b - a + 1e-6)) * ThemeLiveFeed.RAW_SR];
            if ((t.length == 0 || b < Math.min(sp[1], c.endS + 0.5)) && !w.stopped() && !w.full() && pos - from <= END_HOLD_S) return true; // the copy is still being read there
            if (t.length == 0 || c.src.read(a, t, t.length) < t.length) { c.why = "copy-short"; c.state = EndCheck.NONE; return cutSign && unproven(c); }
            boolean[] same = sameAt(w, t, a);
            int n = 0;
            while (n < same.length && same[n]) n++;
            boolean last = n == same.length && b - a - n < 0.05;
            if (n == same.length && !last) { // the stretch's last second overlaps the one before it
                float[] z = new float[ThemeLiveFeed.RAW_SR];
                last = c.src.read(b - 1.0, z, z.length) == z.length && sameAt(w, z, b - 1.0)[0];
            }
            log.line("theme-live vid=" + vid + " sp359 end check at=" + round(a) + "-" + round(b) + " same_s=" + n + "/" + same.length + (last || n < same.length ? "" : " last=other") + " end=" + round(c.endS)
                    + " " + c.why + " ms=" + c.tookMs + " held_s=" + round(c.heldAt < 0 ? 0 : Math.max(0, pos - c.heldAt)) + " playhead=" + round(pos));
            if (n == 0) { lineUp(-1, "end-elsewhere"); return true; } // the playing file has other sound there: nothing of the copy is used
            if (last && b < Math.min(sp[1], c.endS + 0.5)) { c.why = "copy-short"; c.state = EndCheck.NONE; return cutSign && unproven(c); } // the hold is over and the copy was not read past the end
            c.provenFromS = a;
            c.provenS = last ? b : a + n;
            if (!last) c.stopS = a + n - 1; // the cut may lie inside the last second that still matched
            c.state = EndCheck.SAME;
            return false;
        }

        /** SP-364: a copy with a sign of another cut, whose end was not found on the playing file, sets no skip. */
        private boolean unproven(EndCheck c) {
            endUnverified(c.why, c.endS);
            lineUp(-1, "end-unverified");
            return true;
        }

        /** SP-359: {@link #sameSound} of the playing file's {@code t} from {@code from} on, against the copy at the offset measured at the two places. */
        private boolean[] sameAt(ThemeLivePrelisten.Window w, float[] t, double from) {
            double drift = place2From > place1From ? (place2Offset - place1.offset) / (place2From - place1From) : 0;
            double ctx = Math.max(0.0, from - OneAheadThemeConfirm.SEARCH_S);
            float[] p = new float[t.length + (int) (2 * OneAheadThemeConfirm.SEARCH_S) * ThemeLiveFeed.RAW_SR];
            int got = w.read(ctx, p, p.length);
            return sameSound(t, from, java.util.Arrays.copyOf(p, Math.max(0, got)), ctx, place1.offset + drift * (from - place1From), drift);
        }

        /**
         * SP-359: null = the copy carries the song at the constant offset {@code (o1 + o2) / 2}; else the refusal. {@code unexplained}
         * as in {@link #offsetVerdict}. The listener's own matcher, once it has the song, must not have it elsewhere. Pure.
         */
        static String placesVerdict(double o1, double p1, double o2, double p2, double unexplained, double copyStartS, ThemeLive.Out own) {
            if (!(p1 >= PLACE_PEAK && p2 >= PLACE_PEAK)) return "second-place peak=" + round(Math.min(p1, p2));
            if (!(Math.abs(o1 - o2) <= PLACE_SAME_S)) return "second-place offset=" + round(o1) + "/" + round(o2);
            double o = (o1 + o2) / 2;
            if (!(Math.abs(o) <= OneAheadProxy.DURATION_GATE_S)) return "offset=" + round(o);
            if (!(unexplained <= PLACE_LONGER_MAX_S)) return "offset=" + round(o) + " copy-longer";
            return "song-elsewhere".equals(offsetVerdict(o, 0, copyStartS, own)) ? "offset=" + round(o) + " song-elsewhere" : null;
        }

        /**
         * SP-355: a copy that carries the song at a CONSTANT offset (The Last of Us S1E3, 18.6 GB: its 337 MB copy starts 0.68 s
         * later; on 10 plays the head start had the whole song at the first picture and it was thrown away). The offset is
         * applied, never a tolerance widened: null = apply; "wait" = the listener has not located the song yet; else the
         * refusal. All of: the usual peak (the caller's); at most DURATION_GATE_S; the listener's OWN matcher found the
         * song where the moved copy says it is, within CONST_TOL_S; and the copy holds no more sound after the song's
         * start than the playing file ({@code unexplained} = copy + offset - playing: a playing file with a shorter cut would
         * end its opening earlier than the copy says). Pure.
         */
        static String offsetVerdict(double offset, double unexplained, double copyStartS, ThemeLive.Out own) {
            if (!(Math.abs(offset) <= OneAheadProxy.DURATION_GATE_S)) return "offset";
            if (!(unexplained <= OneAheadProxy.CONST_TOL_S)) return "copy-longer";
            if (own == null || !own.lockConfirmed || (own.phase != ThemeLive.Phase.LOCATED && own.phase != ThemeLive.Phase.VERIFIED)) return "wait";
            return Math.abs(own.startS - (copyStartS + offset)) <= OneAheadProxy.CONST_TOL_S && own.midOff == 0 ? null : "song-elsewhere";
        }

        /**
         * SP-220: the head start read another copy of the episode (the playing one was priced over the cap). Nothing of
         * it is used before the playing file's own sound says the copy carries the song at the same place: the stand-in
         * check of the comparison path (SP-33, {@link OneAheadThemeConfirm#alignConfirm}) on the listener's
         * {@link OneAheadThemeConfirm#CONFIRM_LEN_SEC} at the song's start, as the reader's matcher located it, against
         * the copy's sound around it. Lined up: the two differ by at most {@link OneAheadProxy#CONST_TOL_S}. Refused:
         * a stated length more than {@link OneAheadProxy#DURATION_GATE_S} from the playing file's (another cut, a logo
         * in front, another speed), no lock, or any other offset (a constant offset is not applied in this version).
         * Judged once, in a round that asks the listener.
         */
        private void judgeStandIn() {
            ThemeLivePrelisten.Window w = pre;
            if (w == null || !w.standIn() || lineUp != 0) return;
            try {
                if (!(durSec > 0) || Math.abs(w.standInDurS() - durSec) > OneAheadProxy.DURATION_GATE_S) {
                    lineUp(-1, "duration dur_diff=" + round(w.standInDurS() - durSec));
                    return;
                }
                ThemeLive.Out lock = null, own = null;
                for (Kind k : kinds) {
                    if (k.tail || k.feeds == null || lock != null) continue;
                    for (ThemeLiveFeed f : k.feeds) {
                        ThemeLive.Out o = k.own.containsKey(f) ? f.last() : null;
                        if (o != null && o.lockConfirmed && (o.phase == ThemeLive.Phase.LOCATED || o.phase == ThemeLive.Phase.VERIFIED)) {
                            lock = o;
                            ThemeLiveFeed lf = listenerOf(k, k.ids.get(f)); // SP-355
                            own = lf == null ? null : lf.last();
                            break;
                        }
                    }
                }
                if (lock == null) { standInWaits("no-lock"); return; } // the copy's song is not located yet: nothing to line up
                double songFrom = Math.max(0.0, lock.startS), len = OneAheadThemeConfirm.CONFIRM_LEN_SEC, from = songFrom;
                ThemeLiveFeed.Source live = heard.source(false);
                boolean liveHasSpans = live != null && !live.spans().isEmpty();
                boolean usingAhead = false;
                if (!liveHasSpans && ahead != null) {
                    boolean anyLiveHeard = false;
                    for (Kind k : kinds) if (k.heard) { anyLiveHeard = true; break; }
                    if (standInNoLiveSinceMs < 0) standInNoLiveSinceMs = pollNowMs > 0 ? pollNowMs : System.currentTimeMillis();
                    long waitedMs = (pollNowMs > 0 ? pollNowMs : System.currentTimeMillis()) - standInNoLiveSinceMs;
                    if (!anyLiveHeard && (posSec >= 2.0 || waitedMs >= 2500L) && songFrom + len <= lock.endS) {
                        StandInAheadProbe pr = standInAheadProbe;
                        if (pr != null && Math.abs(pr.from - songFrom) > PLACE_SAME_S) {
                            pr.cancelled = true;
                            pr = null;
                        }
                        if (pr == null) {
                            final double pFrom = songFrom;
                            final double pTo = Math.min(durSec > 0 ? durSec : lock.endS, songFrom + len + 0.5);
                            final StandInAheadProbe np = new StandInAheadProbe(pFrom);
                            standInAheadProbe = np;
                            final Ahead aRef = ahead;
                            Runnable task = () -> {
                                try {
                                    try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { }
                                    np.src = aRef.readOp(pFrom, pTo, () -> stopped || np.cancelled || lineUp != 0);
                                } catch (Throwable ignored) {
                                    np.src = null;
                                } finally {
                                    np.done = true;
                                }
                            };
                            if (probeInline) task.run();
                            else {
                                Thread th = new Thread(task, "theme-live-standin-ahead");
                                th.setDaemon(true);
                                th.setPriority(Thread.MIN_PRIORITY);
                                th.start();
                            }
                            pr = np;
                        }
                        if (!pr.done) {
                            standInWaits("ahead-reading");
                            return;
                        }
                        if (pr.src != null && !pr.src.spans().isEmpty()) {
                            live = pr.src;
                            usingAhead = true;
                        } else {
                            lineUp(-1, "ahead-failed");
                            return;
                        }
                    }
                }
                boolean covered = false;
                // SP-278: the first CONFIRM_LEN_SEC the listener heard without a break INSIDE the song, not only the song's
                // first seconds. A play whose first picture comes a few seconds in never hears those (TV 12-11, Apothecary
                // S3E7, first frame at 2.63-2.68 s): the copy was never lined up, its whole-song VERIFIED range was retired
                // unused and the opening went in two jumps, 6.54-24.54 then 33.07-87.98. The same test, a later stretch;
                // a stretch starting more than LINEUP_LATE_S into the song (a play joined mid-song) is not taken: as before.
                if (live != null) for (double[] s : live.spans()) {
                    double a = s[0] <= songFrom + 0.05 ? songFrom : s[0];
                    if (s[1] <= a) continue; // heard before the song only
                    if (a > songFrom + LINEUP_LATE_S) break;
                    from = a;
                    if (s[1] >= a + len) { covered = true; break; }
                }
                covered &= from + len <= lock.endS; // the stretch lies inside the located song
                double to = from + len;
                lineUpTo = to;
                String at = from > songFrom + 1e-6 ? " from=" + round(from) : "";
                // SP-361: the same place of the same song (a lock moves by 0.02 s when its song is verified): one comparison
                Place q = placeRun;
                if (q != null && !(Math.abs(q.from - from) <= PLACE_SAME_S && Math.abs(q.song - lock.startS) <= PLACE_SAME_S)) q = null;
                if (q != null) { from = q.from; to = from + len; }
                float[] t = new float[(int) Math.round((to - from) * ThemeLiveFeed.RAW_SR)];
                // the listener has not heard that stretch yet
                if (!covered || live.read(from, t, t.length) < t.length) { standInWaits("listener-not-covered"); return; }
                // (review) the copy's sound around it is still being read: wait; a window that stopped short is judged on what it has
                double need = Math.min(to + OneAheadThemeConfirm.SEARCH_S, Math.min(w.maxS(), w.standInDurS())); // SP-347
                if (w.edgeS() < need && !w.stopped() && !w.full()) { standInWaits("window-short"); return; }
                double ctxFrom = Math.max(0.0, from - OneAheadThemeConfirm.SEARCH_S);
                float[] p = new float[(int) Math.round((to + OneAheadThemeConfirm.SEARCH_S - ctxFrom) * ThemeLiveFeed.RAW_SR)];
                // SP-359: compared once; kept while the second place, or the listener's own lock, is waited for
                OneAheadThemeConfirm.Lock l = q != null && place1From == q.from && place1Song == q.song ? place1 : null;
                if (l == null) {
                    if (q == null)
                        (placeRun = q = new Place(from, lock.startS)).run(besides, t, java.util.Arrays.copyOf(p, Math.max(0, w.read(ctxFrom, p, p.length))), ctxFrom);
                    l = q.lock;
                    if (l == null) {
                        lineUpTo = to + OFFSET_WAIT_S;
                        standInWaits("comparing");
                        return;
                    }
                    place1 = l;
                    place1From = from;
                    place1Song = q.song;
                    place1Foreign = q.foreign;
                }
                boolean low = l.ok && l.peak < LINEUP_PEAK; // SP-278 (review) / SP-290: every line-up needs a clear match
                // SP-347: log only: the two lengths against the offset found at the song (playing = copy + offset)
                double unexplained = w.standInDurS() - durSec + l.offset;
                boolean moved = l.ok && !low && Math.abs(l.offset) > OneAheadProxy.CONST_TOL_S; // SP-355
                String no = moved
                        ? (usingAhead && Math.abs(l.offset) <= OneAheadProxy.DURATION_GATE_S
                                && unexplained <= OneAheadProxy.CONST_TOL_S ? null
                                : offsetVerdict(l.offset, unexplained, lock.startS, own))
                        : null;
                // SP-359: an offset, or a peak from 0.90 to 0.95: a second place of the song decides. A song too short for one: as before.
                boolean second = !usingAhead && l.ok && l.peak >= PLACE_PEAK && (low || moved && !"song-elsewhere".equals(no)) && Math.abs(l.offset) <= OneAheadProxy.DURATION_GATE_S
                        && unexplained <= PLACE_LONGER_MAX_S && from + PLACE_APART_S + len <= lock.coreEndS + l.offset
                        && (w.edgeS() + l.offset >= from + PLACE_APART_S + len || !w.stopped() && !w.full());
                place1Cut = second && unexplained > OneAheadProxy.CONST_TOL_S ? unexplained : 0; // the end cut secondPlace will make
                cutSign = unexplained - place1Cut > OneAheadProxy.CONST_TOL_S; // SP-364
                place1Shift = moved || second ? l.offset : 0;
                askEnd();
                if (second) {
                    secondPlace(w, live, lock, own, from, len, at, unexplained);
                    return;
                }
                if ("wait".equals(no)) {
                    lineUpTo = to + OFFSET_WAIT_S;
                    standInWaits("listener-lock offset=" + round(l.offset));
                    return;
                }
                if (l.ok) log.line("theme-live vid=" + vid + " sp347 dur-check play=" + round(durSec) + " copy=" + round(w.standInDurS())
                        + " offset=" + round(l.offset) + " unexplained=" + round(unexplained));
                if (moved && no == null) {
                    preShiftS = l.offset;
                    for (Kind k : kinds) if (!k.tail) for (ThemeLiveFeed f : k.own.keySet()) f.shiftBy(preShiftS);
                    if (!at.isEmpty()) lineUpFrom = from;
                    if (usingAhead) standInAlignedViaAhead = true;
                    lineUp(1, "sp355 offset applied=" + round(l.offset) + " peak=" + round(l.peak) + (usingAhead ? " via=ahead" : "") + at);
                } else if (l.ok && !moved && (!low || (usingAhead && l.peak >= PLACE_PEAK && unexplained <= OneAheadProxy.CONST_TOL_S))) {
                    if (!at.isEmpty()) lineUpFrom = from; // SP-278 (review): only what was compared is used
                    if (usingAhead) standInAlignedViaAhead = true;
                    lineUp(1, "offset=" + round(l.offset) + " peak=" + round(l.peak) + (usingAhead ? " via=ahead" : "") + at);
                } else lineUp(-1, (low ? "peak=" + round(l.peak) : l.ok ? "offset=" + round(l.offset) + " " + no : "no-lock") + at);
            } catch (Throwable ignored) {
                // judged again next round
            }
        }

        /** Fallback playing-file 6 s read for stand-in line-up when LiveEar tap is unavailable (Compose 2.5.0+/1.12.0+). */
        private long standInNoLiveSinceMs = -1L;
        private volatile boolean standInAlignedViaAhead;
        private volatile StandInAheadProbe standInAheadProbe;

        private static final class StandInAheadProbe {
            final double from;
            volatile boolean done;
            volatile boolean cancelled;
            volatile ThemeLiveFeed.Source src;

            StandInAheadProbe(double from) { this.from = from; }
        }

        /** SP-361: true in the app: the comparison at the song's start runs on a thread of its own (TV 12-22: 2.6 s of a round of The Glory, its song's matcher standing still). */
        private boolean besides;
        private Place placeRun;

        /** SP-361: one comparison at the song's start. */
        private static final class Place {
            final double from, song;
            int foreign;
            volatile OneAheadThemeConfirm.Lock lock;

            Place(double from, double song) { this.from = from; this.song = song; }

            void run(boolean beside, final float[] t, final float[] p, final double ctxFrom) {
                Runnable r = new Runnable() { @Override public void run() {
                    OneAheadThemeConfirm.Lock l = new OneAheadThemeConfirm.Lock(false, 0, 0);
                    try {
                        l = OneAheadThemeConfirm.alignConfirm(new Correlator(), t, from, p, ctxFrom);
                        foreign = l.ok ? foreignS(sameSound(t, from, p, ctxFrom, l.offset, 0)) : 0;
                    } catch (Throwable bad) {
                        l = new OneAheadThemeConfirm.Lock(false, 0, 0);
                    } finally {
                        lock = l;
                    }
                } };
                if (!beside) { r.run(); return; }
                Thread th = new Thread(r, "sp361-line-up");
                th.setDaemon(true);
                th.setPriority(Thread.MIN_PRIORITY);
                th.start();
            }
        }

        /**
         * SP-361: the copy's song is a comparison or an end check away from the jump: the listener's matcher of it, which has located it too
         * (its place is still judged), rests meanwhile: its windows took 0.7 to 1.6 s of every round on the TV.
         */
        private boolean copyDue(Kind k, ThemeLiveFeed f, double pos) {
            ThemeLivePrelisten.Window w = pre;
            ThemeLive.Out o = f.last();
            if (k.tail || w == null || !w.standIn() || lineUp < 0 || place1 == null || !place1.ok || !(place1.peak >= PLACE_PEAK) || k.provFeed == f
                    || o == null || !o.lockConfirmed || o.phase != ThemeLive.Phase.LOCATED || !(pos - o.startS <= END_HOLD_S)) return false;
            for (ThemeLiveFeed x : k.own.keySet()) { // a matcher of the copy that goes on or has the whole song (one with nothing left to hear is retired)
                ThemeLive.Out own = k.ids.get(f).equals(k.ids.get(x)) ? x.last() : null;
                if (own != null && own.lockConfirmed && (own.phase == ThemeLive.Phase.LOCATED || own.phase == ThemeLive.Phase.VERIFIED)) return true;
            }
            return false;
        }

        /** SP-359: the same comparison {@link #PLACE_APART_S} or more further into the song; both together are the verdict. */
        private void secondPlace(ThemeLivePrelisten.Window w, ThemeLiveFeed.Source live, ThemeLive.Out lock, ThemeLive.Out own,
                                 double from, double len, String at, double unexplained1) {
            OneAheadThemeConfirm.Lock l1 = place1;
            double from2 = -1;
            for (double[] s : live.spans()) {
                double a = Math.max(s[0], from + PLACE_APART_S);
                if (a + len <= Math.min(s[1], lock.coreEndS + l1.offset)) { from2 = a; break; }
            }
            lineUpTo = Math.max(from2, from + PLACE_APART_S) + len + PLACE_WAIT_S; // a copy being measured is not retired as never confirmed
            float[] t = new float[(int) Math.round(len * ThemeLiveFeed.RAW_SR)];
            if (from2 < 0 || live.read(from2, t, t.length) < t.length) {
                standInWaits("second-place offset=" + round(l1.offset) + " peak=" + round(l1.peak));
                return;
            }
            // SP-361: only around the first place's offset, which it has to repeat: a fifth of the work
            double to2 = from2 + len, ctx = Math.max(0.0, from2 - l1.offset - PLACE_NEAR_S);
            if (w.edgeS() < Math.min(to2 - l1.offset + PLACE_NEAR_S, Math.min(w.maxS(), w.standInDurS())) && !w.stopped() && !w.full()) {
                standInWaits("window-short");
                return;
            }
            float[] p = new float[(int) Math.round((to2 - l1.offset + PLACE_NEAR_S - ctx) * ThemeLiveFeed.RAW_SR)];
            int got = w.read(ctx, p, p.length);
            OneAheadThemeConfirm.Lock l2 = OneAheadThemeConfirm.alignConfirm(new Correlator(), t, from2, java.util.Arrays.copyOf(p, Math.max(0, got)), ctx);
            double offset = (l1.offset + l2.offset) / 2, unexplained = unexplained1 + offset - l1.offset;
            String no = placesVerdict(l1.offset, l1.peak, l2.offset, l2.ok ? l2.peak : 0, unexplained, lock.startS, own);
            log.line("theme-live vid=" + vid + " sp359 two places at=" + round(from) + "," + round(from2) + " offset=" + round(l1.offset) + "," + round(l2.offset)
                    + " peak=" + round(l1.peak) + "," + round(l2.peak) + " unexplained=" + round(unexplained) + " play=" + round(durSec) + " copy=" + round(w.standInDurS()));
            if (no != null) { lineUp(-1, no + at); return; }
            preShiftS = offset;
            preEndCutS = place1Cut; // one decision, at the first place: the end asked for is the end used
            for (Kind k : kinds) if (!k.tail) for (ThemeLiveFeed f : k.own.keySet()) f.shiftBy(preShiftS, preEndCutS);
            place2From = from2;
            place2Offset = l2.offset;
            // under the clear peak less than half of the first second may still be other sound: it is left out as well
            if (place1Foreign == 0 && l1.peak < LINEUP_PEAK) place1Foreign = 1;
            // only what was compared, second by second, is used; a copy with more in front was compared from later than its song's start
            if (!at.isEmpty() || place1Foreign > 0 || offset < -OneAheadProxy.CONST_TOL_S) lineUpFrom = from + place1Foreign;
            lineUp(1, "sp355 offset applied=" + round(preShiftS) + " end_cut=" + round(preEndCutS) + " peak=" + round(Math.min(l1.peak, l2.peak)) + at
                    + (place1Foreign > 0 ? " foreign_s=" + place1Foreign : ""));
        }

        /** SP-220 (review): why a stand-in has no verdict yet, said once per window and reason (one head-start window per job). */
        private final java.util.Set<String> standInWaitSaid = new java.util.HashSet<String>();

        private void standInWaits(String why) {
            if (standInWaitSaid.add(why)) log.line("theme-live vid=" + vid + " head start stand-in waiting why=" + why);
        }

        private void lineUp(int verdict, String why) {
            lineUp = verdict;
            // SP-359: a matcher marked to go as never confirmed, in the round before this one, stays (TV 12-22 The Last of Us S1E3: lined up,
            // and its whole verified song retired in the same millisecond)
            if (verdict > 0) for (Kind k : kinds) if (!k.tail) k.preDrained.clear();
            if (verdict < 0 && endCheck != null) endCheck.cancelled = true;
            log.line("theme-live vid=" + vid + " head start stand-in " + (verdict > 0 ? "lined up " : "refused why=") + why);
        }

        /**
         * SP-145c (review 3): the head start was stopped as never confirmed and its last matcher has gone: the window
         * is released and forgotten, so no later song attaches a matcher to it, no round is run for it while the
         * player's gate is shut, and a later track switch logs no drop of a head start that is long gone.
         */
        private void releaseUnconfirmedPre() {
            ThemeLivePrelisten.Window w = pre;
            if (w == null || preTrackOk) return;
            // SP-220 (review): a stand-in that read all it was asked for before it was retired unconfirmed goes too
            String why = w.stopWhy();
            if (!"unconfirmed".equals(why) && !(w.standIn() && ("done".equals(why) || "full".equals(why)))) return;
            for (Kind k : kinds) if (!k.tail && !k.own.isEmpty()) return;
            pre = null;
            if (endCheck != null) endCheck.cancelled = true; // SP-359
            w.tail.cancel();
            ThemeLivePrelisten.release(w);
        }

        /** SP-145: an opening is still open and this job has a head-start window: its feeds are worth a round. */
        private boolean preOpen() {
            if (pre == null) return false;
            for (Kind k : kinds) if (!k.tail && !k.done) return true;
            return false;
        }

        /** One round over every type still open. Returns true when all are finished. */
        public boolean poll(double pos, long nowMs) {
            return poll(pos, nowMs, false);
        }

        /**
         * SP-145: {@code preOnly} = the player's gate is shut: only the head-start feeds of the opening are polled;
         * the listener, the endings and the ahead read are left alone, as they were while no job ran at all.
         */
        boolean poll(double pos, long nowMs, boolean preOnly) {
            pollNowMs = nowMs; // SP-338
            lateTail(pos, false); // SP-363
            if (!preOnly) judgeStandIn(); // SP-220: another copy's sound is lined up with the playing file's first
            checkPreTrack(); // SP-145c: before anything of the head start is used in this round
            if (pos >= 0 && Double.isFinite(lastPos) && Math.abs(pos - lastPos) > 0.05) lastMoveMs = nowMs;
            lastPos = pos;
            // Live playback (playhead moved within 4 s): partials are for a viewer entering the
            // song; a frozen playhead waits for the full verify, and the trust path is unaffected.
            boolean posLive = lastMoveMs >= 0 && nowMs - lastMoveMs <= 4000L;
            boolean preStart = lastMoveMs < 0 && pos >= 0 && pos <= SP200_START_S; // SP-200: no picture yet
            for (Kind k : kinds) {
                if (k.done || stopped) continue;
                if (preOnly && k.tail) continue; // SP-145
                if (!k.tail && hasOp) { finish(k, "has-op"); continue; }
                // SP-28b CFX: a provisional credits SEEK (Jump #1 open) is not "has credits"
                // for CR-18's kill switch — never retract Jump #1 just because credits marked.
                if (k.tail && hasCredits && !k.provOpen) { finish(k, "has-credits"); continue; }
                if (k.tail && !k.aheadDone && ahead != null && opDone() && detectorOpen) {
                    pollAhead(k, pos);
                    if (k.done || stopped) continue;
                }
                if (k.tail && durSec - pos > OneAheadPlanner.tailSec(durSec) + TAIL_LEAD_S) continue; // not near the tail yet
                if (k.sinceMs < 0 && !preOnly) k.sinceMs = nowMs; // the no-audio clock is the listener's
                if (!ensureFeeds(k)) { if (stopped) return true; continue; }
                final Heard heard = preOnly ? NO_LISTENER : this.heard; // SP-145: gate shut = the listener is not asked at all
                ThemeLiveFeed.Source src = heard.source(k.tail);
                boolean live = src != null && !src.spans().isEmpty();
                if (!live) {
                    if (!preOnly && nowMs - k.sinceMs > NO_AUDIO_MS) { finish(k, "no-audio"); continue; }
                    if (k.own.isEmpty()) continue; // SP-145: head-start feeds are polled without the listener
                } else {
                    k.heard = true;
                }
                k.liveEdgeS = -1;
                if (live) for (double[] s : src.spans()) k.liveEdgeS = Math.max(k.liveEdgeS, s[1]);
                if (!k.tail) { // SP-331: how fast the sound comes in
                    if (live) k.earRate.sample(nowMs, k.liveEdgeS);
                    ThemeLivePrelisten.Window pw = pre;
                    if (pw != null && pw.edgeS() > 0) k.preRate.sample(nowMs, pw.edgeS()); // SP-355: not from before its first sound
                }
                if (k.feeds.isEmpty()) continue; // background clip loader still fetching candidate 0
                if (!k.tail && live) steerPre(k, src, pos);
                List<ThemeLiveFeed> again = null; // SP-269: ending feeds started again after a refused song
                for (Iterator<ThemeLiveFeed> it = k.feeds.iterator(); it.hasNext() && !stopped && !k.done; ) {
                    ThemeLiveFeed f = it.next();
                    ThemeLiveFeed.Source fs = k.own.get(f); // SP-145: a head-start feed reads its own window
                    if (fs == null) {
                        if (!live || copyDue(k, f, pos)) continue; // SP-361
                        fs = src;
                    } else if (k.preDrained.contains(f)) {
                        // SP-145 (review): its window has ended and it took all of it at its last turn: it can never
                        // move again. Left in the list it would keep the type open for the whole episode (no ending
                        // read-ahead, a provisional never retracted). Its confirmed lock stays for the agreement rule.
                        ThemeLive.Out lo = f.last();
                        // SP-145c: only a matcher of the confirmed track leaves its lock behind to judge the listener's
                        if (preTrackOk && lo != null && lo.lockConfirmed && lo.phase == ThemeLive.Phase.LOCATED) k.preLocks.put(k.ids.get(f), lo);
                        log.line("theme-live vid=" + vid + " " + k.label + " song=" + k.ids.get(f) + " head-start matcher retired phase="
                                + (lo == null ? "-" : String.valueOf(lo.phase)) + " heard=" + (lo == null ? "-" : round(lo.heardS)));
                        if (k.provFeed == f) { // (review) its open provisional passes to the listener's matcher of the song, else it is taken back
                            ThemeLiveFeed heir = listenerOf(k, k.ids.get(f));
                            if (heir != null) {
                                ThemeLive.Out hl = heir.last();
                                k.provFeed = heir;
                                k.provInherited = hl == null || hl.phase == ThemeLive.Phase.SEARCHING;
                            }
                            else retractProvisional(k, "pre-retired");
                        }
                        f.cancel();
                        k.own.remove(f);
                        k.preDrained.remove(f);
                        it.remove();
                        releaseUnconfirmedPre();
                        if (k.feeds.isEmpty() && k.loadDone && pendingEmpty(k)) finish(k, k.lastReject);
                        continue;
                    }
                    ThemeLive.Out o = f.poll(fs);
                    actingOnPre = fs != src; // SP-278 (review): set for every feed this round acts on, cleared after the loop
                    if (o != null && o.phase != ThemeLive.Phase.SEARCHING && k.provFeed == f) k.provInherited = false;
                    if (fs != src && o != null && o.lockConfirmed && lineUp >= 0 && pre != null) {
                        pre.tail.round(pre, ThemeTail.songEnd(o) - preShiftS + preEndCutS, vid, memDir, log); // SP-360
                        if (pre.standIn()) { startEndCheck(o); askEnd(); } // SP-359
                    }
                    if (fs != src) {
                        ThemeLivePrelisten.Window hw = pre;
                        // a job that worked on head-start sound did not starve ((review 2) sound of the confirmed track only;
                        // (review 3) also sound it worked on before the confirmation came)
                        if (preTrackOk && (o != null || f.last() != null)) k.heard = true;
                        // (review) not in a gate-shut round and not while the playhead stands: its first piece is given
                        // only to a moving playhead, and a retired matcher gives nothing any more
                        // SP-145c: and not before its track is confirmed (it has given nothing yet). (review 2) Never
                        // confirmed and the listener has heard this much: the head start is of no use any more: its
                        // reader stops and the matcher goes now, whatever is left in its window.
                        // SP-355: not while another copy is still being read or opened: its line-up is what confirms it, in the
                        // round after its sound is there (steerPre ends one that stays behind)
                        boolean copyComing = hw != null && hw.standIn() && lineUp == 0 && !hw.stopped() && !hw.paused();
                        if (!preOnly && posLive && !preTrackOk && !copyComing && k.liveEdgeS > Math.max(PRE_UNCONFIRMED_RETIRE_S, lineUpTo)) {
                            if (hw != null && !hw.stopped()) hw.stop("unconfirmed");
                            k.preDrained.add(f);
                        } else if (!preOnly && posLive && preTrackOk && hw != null && hw.stopped() && f.ahead(hw.spans()) == null) {
                            k.preDrained.add(f);
                        }
                    }
                    // SP-145: two matchers of one song must agree where it starts. The head-start matcher heard the file
                    // from its first second; a listener that lost its first second can lock a repeat of the opening
                    // bars a few seconds later (round ZTu: 5.88 s for 0.64 s) and would close the type with a short range.
                    if (o != null && (o.phase == ThemeLive.Phase.LOCATED || o.phase == ThemeLive.Phase.VERIFIED)
                            && !k.tail && !k.own.containsKey(f)) {
                        ThemeLive.Out lock = preTrackOk ? preLock(k, k.ids.get(f)) : null; // SP-145c: an unconfirmed track judges nobody
                        if (lock != null && Math.abs(o.startS - lock.startS) > PRE_SAME_START_S) {
                            log.line("theme-live vid=" + vid + " " + k.label + " song=" + k.ids.get(f) + " listener matcher dropped"
                                    + " why=start-disagrees at=" + round(o.startS) + " head-start=" + round(lock.startS));
                            if (k.provFeed == f) retractProvisional(k, "start-disagrees");
                            f.cancel();
                            it.remove();
                            ThemeLivePrelisten.Window pw = pre; // the head-start matcher must now finish alone
                            if (pw != null) {
                                pw.setLimit(lock.endS - preShiftS + PRE_PAST_END_S);
                                pw.pause(false);
                                if (pw.stopped()) log.line("theme-live vid=" + vid + " " + k.label + " head-start reader already ended why=" + pw.stopWhy());
                            }
                            continue;
                        }
                    }
                    notePrep(k, f);
                    if (o == null) continue;
                    note(k, f, o, pos);
                    boolean beforeFloor = o.startS < Math.max(0, durSec - OneAheadPlanner.tailSec(durSec));
                    // SP-270: the song's end (at LOCATED the template's length, so before any early jump) is too far
                    // from the file's end for an ending; an unknown length never gets here (admit: no-duration).
                    // SP-273: at VERIFIED the end is the one the range would be stored with (the heard song), so a
                    // template longer than the song as played cannot carry an insert past this check.
                    double endS = o.endS;
                    if (k.tail && o.phase == ThemeLive.Phase.VERIFIED) {
                        ThemeLive.Trust vt = o.midVerified ? ThemeLive.trustMid(o) : ThemeLive.trust(o);
                        if (vt.endS > vt.startS) endS = vt.endS;
                    }
                    boolean farFromEnd = endsFarFromFileEnd(durSec, endS);
                    // SP-274: a song that starts before the floor but ends near the file's end is the ending (a short
                    // episode's window is shorter than its ending plus preview); one that ends far from it is refused.
                    if (k.tail && (o.phase == ThemeLive.Phase.LOCATED || o.phase == ThemeLive.Phase.VERIFIED)
                            && farFromEnd) {
                        // SP-269: a song that began before the ending window's floor is never skipped: heard only from
                        // the floor on, an insert song with the ending melody looks like a mid-song lock and its rest is
                        // story. The type stays open: the same song is searched again from that song's end on.
                        log.line("theme-live vid=" + vid + " " + k.label + " song=" + k.ids.get(f)
                                + " refused why=ends-far-from-file-end before-floor=" + (beforeFloor ? "yes" : "no")
                                + " at=" + round(o.startS) + "-" + round(endS));
                        if (k.provFeed == f) retractProvisional(k, "ends-far-from-file-end");
                        f.cancel();
                        it.remove();
                        ThemeLiveFeed nf = new ThemeLiveFeed(f.clip(), LOCATE_EVERY_S).floorTailTo(Math.max(Math.max(0, durSec - OneAheadPlanner.tailSec(durSec)), endS)).earlyLock(true);
                        k.ids.put(nf, k.ids.get(f));
                        if (again == null) again = new ArrayList<ThemeLiveFeed>();
                        again.add(nf);
                        continue;
                    }
                    // SP-145c (review): nothing a head-start matcher says is acted upon before its track is confirmed as
                    // the playing one: no verdict, no memory answer, no piece, no rejection. It goes on matching, and its
                    // newest result is judged in the first round after the verdict.
                    if (k.own.containsKey(f) && !preTrackOk) continue;
                    if (!k.tail) noteSongSoon(k, f, o, nowMs); // SP-355
                    if (o.phase == ThemeLive.Phase.VERIFIED) {
                        if (k.own.containsKey(f) && (tailHolds(o, pos) || endHolds(o, pos))) { k.preDrained.remove(f); continue; } // SP-359, SP-360
                        boolean took = accept(k, o, pos);
                        rememberVerified(k, f, o); // SP-138: a verified episode teaches the season memory
                        if (took) finish(k, "stored");
                        else {
                            if (k.provFeed == f) retractProvisional(k, "not-trusted");
                            it.remove(); k.lastReject = "not-trusted";
                        }
                        if (!k.done && k.feeds.isEmpty() && k.loadDone && pendingEmpty(k)) finish(k, "not-trusted");
                    } else if (!k.tail && o.phase == ThemeLive.Phase.LOCATED && o.prefixVerified
                            && (o.lastWin < ThemeLive.GOOD_ABS
                                || o.heardS >= OneAheadThemeMatcher.HEAD_S - ThemeLive.CHUNK_S)
                            && pos >= o.prefixStartS - EARLY_PREFIX_LEAD_S
                            && pos < o.prefixEndS - OneAheadThemeMatcher.TRIM_S - MIN_LEFT_S) {
                        if (acceptCap(k, ThemeLive.trustPrefix(o), pos, o)) {
                            // SP-138: a TV-size opening (the song from its first second up to a heard drop-off) is a
                            // measured episode too, and the usual one: Mushi-Shi plays 80 s of a 100 s song.
                            rememberVerified(k, f, o);
                            finish(k, "stored");
                        }
                    } else if (!k.tail && o.phase == ThemeLive.Phase.LOCATED && o.midVerified
                            && (o.lastWin < ThemeLive.GOOD_ABS
                                || o.heardS >= OneAheadThemeMatcher.HEAD_S - ThemeLive.CHUNK_S)
                            && pos >= o.midStartS - EARLY_PREFIX_LEAD_S
                            && pos < o.midEndS - OneAheadThemeMatcher.TRIM_S - MIN_LEFT_S) {
                        if (acceptMid(k, o, pos)) finish(k, "stored");
                    } else if (!k.tail && o.phase == ThemeLive.Phase.LOCATED && !o.midVerified && o.lockConfirmed
                            && (memoryWaits(k, f, o, pos) || memoryFire(k, f, o, pos))) {
                        // SP-138: the whole opening from the season memory, at the lock. Not tied to a moving
                        // playhead: it is a whole range, not a partial for a viewer entering the song.
                        if (k.memFired) finish(k, "stored");
                    } else if (!k.tail && o.phase == ThemeLive.Phase.LOCATED && o.lockConfirmed
                            // SP-244: a mid-song lock fires early only after its 6-window check passed (zero story cut)
                            && (o.midOff == 0 ? !o.midVerified : o.midVerified)
                            && (posLive || (preStart && sp200Before(k, f, o))) && autoFire(k, f, o, pos)) { // SP-200
                        if (k.probe != null && k.probe.fired && !k.done) finish(k, "stored"); // SP-338: the probe's jump is the whole opening
                        // SP-28a early AUTO (openings only; provisional partial replaced by verified range).
                    } else if (k.tail && shortCreditsS <= 0 // CR-3: beside held credits no provisional piece, the whole song only
                            && o.phase == ThemeLive.Phase.LOCATED && !o.midVerified && o.lockConfirmed
                            && posLive && autoFireEd(k, f, o, pos)) {
                        // SP-28b early AUTO (endings; provisional SEEK Jump #1, one extending Jump #2).
                    } else if (o.phase == ThemeLive.Phase.REJECTED) {
                        if (k.provFeed == f) retractProvisional(k, o.why);
                        it.remove();
                        k.lastReject = o.why;
                        if (k.feeds.isEmpty() && k.loadDone && pendingEmpty(k)) finish(k, o.why);
                    } else if (o.phase == ThemeLive.Phase.SEARCHING && k.provFeed == f && !k.provInherited) {
                        retractProvisional(k, "searching");
                    }
                }
                actingOnPre = false;
                if (again != null && !k.done && k.feeds != null) k.feeds.addAll(again);
            }
            boolean all = true;
            for (Kind k : kinds) all &= k.done;
            return all && late == null || stopped;
        }

        private void finish(Kind k, String why) {
            if (!"stored".equals(why)) retractProvisional(k, why);
            k.done = true;
            if (!k.tail) songDueMs = "stored".equals(why) ? pollNowMs + 1000L : 0L; // SP-355: a stored song is on its way to the player
            cancelProbe(k); // SP-338
            k.probeNo.clear();
            k.preMissed.clear();
            if (k.feeds != null) for (ThemeLiveFeed f : k.feeds) f.cancel();
            k.feeds = null; // the songs and matcher buffers of a finished type are not kept until the whole job ends
            synchronized (k.pending) { k.pending.clear(); }
            k.ids.clear();
            k.logged.clear();
            k.restartsSeen.clear();
            k.memSeen.clear();
            k.memSpeed.clear();
            k.own.clear();
            k.preLocks.clear();
            k.preDrained.clear();
            if (!k.tail) {
                ThemeLivePrelisten.Window w = pre; // SP-145: the opening is settled: the head-start reader ends, its sound is let go
                if (w != null) {
                    boolean on, check = w.standIn() && Double.isFinite(lateEndS);
                    synchronized (this) { // against stop() on another thread
                        on = "stored".equals(why) && (w.tail.pending(w) || check);
                        pre = null; // before `late` can be taken: sp354Persist waits only while the opening is still here
                        if (on) late = w;
                        if (on && check) { // SP-364: it goes on, for lateCheck
                            double asked = endCheck.endS;
                            double[] r = endCheck.between;
                            if (lateStored || r != null && (lateEndS < r[0] || lateEndS > r[1] + 0.2)
                                    || !Double.isNaN(asked) && (lateEndS < asked - 0.3 || lateEndS > asked + END_SAME_S)) { // a part of the song, the titles' end
                                endCheck.cancelled = true;
                                endCheck = new EndCheck();
                                endCheck.endS = lateEndS;
                                endCheck.late = lateStored;
                                runEndCheck(ahead, endCheck);
                            } else if (Double.isNaN(asked)) endCheck.endS = lateEndS;
                            keepCheck = endCheck;
                        }
                    }
                    if (on) w.setLimit(w.edgeS()); // SP-363: heard on to the titles' end (Window.full asks ThemeTail.wants), no further
                    else {
                        w.stop("op-" + why);
                        w.tail.cancel(); // SP-360
                    }
                    ThemeLivePrelisten.release(w);
                    if (stopped) lateTail(posSec, true); // stop() on the other thread found nothing yet
                }
                if (endCheck != null && endCheck != keepCheck) endCheck.cancelled = true; // SP-359
            }
            log.line("theme-live vid=" + vid + " " + k.label + " done why=" + why);
        }

        /** SP-120: one log line per full-core prep this run paid for (a first sighting, or a clip from the core cache). */
        private void notePrep(Kind k, ThemeLiveFeed f) {
            try {
                ThemeLive.Clip c = f.clip();
                for (int s = 0; s < 2; s++) {
                    long ms = c.fullPrepMs(s);
                    if (ms >= 0 && k.prepLogged.add(k.ids.get(f) + "|" + s)) {
                        log.line("theme-live vid=" + vid + " " + k.label + " clip full-prep song=" + k.ids.get(f)
                                + " k=" + s + " ms=" + ms // k: 0 = the song's own speed, 1 = the PAL copy
                                + (s == 0 && c.sp181WaitMs() >= 0 ? " warm=yes waited_ms=" + c.sp181WaitMs() : "")); // SP-181
                    }
                }
            } catch (Throwable ignored) {
                // a log line only
            }
        }

        /** One log line per state change of an instance. Lead = heard audio minus playhead at lock. */
        private void note(Kind k, ThemeLiveFeed f, ThemeLive.Out o, double pos) {
            // SP-130: a restart (a jump back, or a gap) keeps the phase SEARCHING, so it gets a line of its own.
            int rs = f.restarts();
            Integer seen = k.restartsSeen.get(f);
            if (rs > 0 && (seen == null || seen.intValue() != rs)) {
                k.restartsSeen.put(f, rs);
                log.line("theme-live vid=" + vid + " " + k.label + " song=" + k.ids.get(f) + " restart n=" + rs
                        + " why=" + f.lastRestart() + " from=" + round(f.beganS()) + " playhead=" + round(pos));
            }
            String key = o.phase + "|" + o.why;
            if (key.equals(k.logged.get(f))) return;
            k.logged.put(f, key);
            log.line("theme-live vid=" + vid + " " + k.label + " song=" + k.ids.get(f)
                    + (k.own.containsKey(f) ? " src=prelisten" : "")
                    + " phase=" + o.phase + " why=" + o.why
                    + (o.phase == ThemeLive.Phase.SEARCHING && o.total <= 0 ? ""
                        : " loc=" + round(o.locNcc) + " at=" + round(o.startS) + "-" + round(o.endS)
                        + " windows=" + o.done + "/" + o.total)
                    + (o.phase == ThemeLive.Phase.SEARCHING && o.total > 0
                        ? " lag=" + round(o.lagNcc) + " med=" + round(o.median) + " hi=" + o.hi : "")
                    + (o.phase == ThemeLive.Phase.LOCATED
                        ? " sp27d locate core lag=" + round(o.locLagS) + " conf=" + round(o.locConf)
                            + " ms=" + (Math.round(o.locMs * 10.0) / 10.0) + " spd=" + (Math.round(o.speed * 10000.0) / 10000.0) : "")
                    + " heard=" + round(o.heardS) + " playhead=" + round(pos)
                    + " lead=" + round(o.heardS - pos));
        }

        /** VERIFIED and trusted only; trimmed like the theme backup. True when the range went to the sink. */
        private boolean accept(Kind k, ThemeLive.Out o, double pos) {
            if (o.midVerified) return acceptMid(k, o, pos);
            return acceptCap(k, ThemeLive.trust(o), pos, o);
        }

        /** SP-264: every opening range's stored-length cap counts from the song's start (o.startS), not the heard edge. */
        private boolean acceptCap(Kind k, ThemeLive.Trust t, double pos, ThemeLive.Out o) {
            // SP-266: an opening's final range starts no earlier than its first clean run when two or more windows before
            // that run are not clean (a voice); one low window at the head is a lead-in (device case: 2 s before the song).
            // With no clean run at all it is the button only.
            // SP-339: not for a song VERIFIED WHOLE (every window, in order, on the clip's own timeline; not a prefix or
            // mid-song verdict): its range is the whole trusted span, ended by SP-326/SP-330. The clean-run floor read a
            // TelevisionTunes mix as a voice: The Last of Us S1E3 on the TV (ZYa) verified 28/28, minWin 0.42, and stored
            // 9.53-20.02 of a song to 72.56; over 643 replays x 3 speeds it moved no skip outside a hand label. The early
            // piece, before the verdict, keeps the floor (autoFireAt / holdFirst).
            boolean whole = !k.tail && o.phase == ThemeLive.Phase.VERIFIED && !o.midVerified && t != null
                    && ("all-good".equals(t.kase) || "trimmed".equals(t.kase));
            double[] clean = k.tail ? null : ThemeLiveAuto.cleanRange(o);
            if (whole) {
                if (clean == null || clean[0] > Math.max(o.startS, o.coreStartS) + 2.0 * ThemeCoarse.HOP / ThemeLive.SR + 1e-9 || ThemeLiveAuto.voicedAfterClean(o))
                    log.line("theme-live vid=" + vid + " " + k.label + " sp339 whole song: no clean-run trim"
                            + (clean == null ? " (no clean run)" : " (clean " + round(clean[0]) + "-" + round(clean[1]) + ")"));
                clean = null;
            }
            double rawStart = Math.max(o.startS, o.coreStartS) + 2.0 * ThemeCoarse.HOP / ThemeLive.SR;
            boolean voicedHead = clean != null && clean[0] > rawStart + 1e-9
                    && clean[0] >= o.coreStartS + (o.midOff + (o.midOff == 0 ? 3 : 2)) * OneAheadThemeMatcher.HOP_S - 1e-9;
            k.cleanFrom = voicedHead ? clean[0] + OneAheadThemeMatcher.TRIM_S : Double.NaN;
            k.cleanTo = (clean != null && ThemeLiveAuto.voicedAfterClean(o)) ? clean[1] : Double.NaN;
            // SP-317b: a song verified by its consistency (ThemeLive.consistent: every window held near the median, none over
            // 0.65, a TelevisionTunes song under the episode mix) has no clean run by construction; it skips by itself.
            k.buttonOnly = !k.tail && clean == null && !o.consist && !whole;
            if (!k.tail && clean == null && o.consist) log.line("theme-live vid=" + vid + " " + k.label + " sp317b consistent song: automatic, no clean window");
            if (!k.tail) {
                ThemeLive.Trust c = coreCap(t, o);
                if (c != t) {
                    log.line("theme-live vid=" + vid + " " + k.label + " sp326 core-cap end=" + round(c.endS) + " was=" + round(t.endS)
                            + " trail=" + round(t.endS - c.endS) + " match=" + round(o.matchEndS) + " core=" + round(o.coreEndS));
                    t = c;
                }
            }
            try {
                return acceptTrust(k, t, pos, Math.max(0, durSec - OneAheadPlanner.tailSec(durSec)), o.startS);
            } finally {
                k.cleanFrom = Double.NaN;
                k.cleanTo = Double.NaN;
                k.buttonOnly = false;
            }
        }

        /**
         * SP-326: an opening's delivered range ends at the song core's last sample at most. The whole-song edge
         * ({@link ThemeLive.Out#endS}) adds the clip's trimmed trailing silence, which no window ever heard: a
         * TelevisionTunes MP3's 13.9 s fade made The Last of Us S1E03-E05 skip 10.5-12.0 s of story (eval sp326).
         * Only {@link #CORE_TAIL_KEEP_S} of the tail is kept (the edge trim takes it off again). The same trust otherwise;
         * a rejected trust or one that already ends before that is returned as is.
         */
        static ThemeLive.Trust coreCap(ThemeLive.Trust t, ThemeLive.Out o) {
            if (t == null || t.rejected() || o == null || !(o.coreEndS > o.coreStartS)) return t; // unknown core: unchanged
            double end = o.coreEndS;
            if (o.matchEndS < end) end = o.matchEndS; // SP-330: where the episode stops matching the song (NaN: unknown)
            double cap = end + CORE_TAIL_KEEP_S;
            if (!(t.endS > cap) || !(cap > t.startS)) return t;
            return new ThemeLive.Trust(t.kase, t.startS, cap, t.minWin, t.blockWins, t.wins);
        }

        /** SP-262: a mid-song range's stored-length cap counts from the song's start, not from where it was heard. */
        private boolean acceptMid(Kind k, ThemeLive.Out o, double pos) {
            return acceptCap(k, ThemeLive.trustMid(o), pos, o);
        }

        private boolean acceptTrust(Kind k, ThemeLive.Trust t, double pos) {
            double tailStart = Math.max(0, durSec - OneAheadPlanner.tailSec(durSec));
            return acceptTrust(k, t, pos, tailStart, Double.NaN);
        }

        private boolean acceptTrust(Kind k, ThemeLive.Trust t, double pos, double from, double capFrom) {
            k.lastTe0 = Double.NaN;
            k.lastTe1 = Double.NaN;
            String tag = "theme-live vid=" + vid + " " + k.label + " trust=" + t.kase + " minWin=" + round(t.minWin)
                    + " block=" + t.blockWins + "/" + t.wins;
            if (t.rejected()) { log.line(tag + " no-trusted-span"); return false; }
            if (k.tail && shortCreditsS > 0 && !"all-good".equals(t.kase)) { log.line(tag + " refused why=not-whole"); return false; } // CR-3
            double[] te = OneAheadThemeMatcher.trimmed(Math.max(0.0, t.startS), Math.min(durSec, t.endS));
            if (te == null) { log.line(tag + " dropped-after-trim"); return false; }
            double[] origTe = te;
            boolean btnOnly = !k.tail && k.buttonOnly, voiceTrimmed = false;
            if (!k.tail && k.cleanFrom > te[0]) { te = new double[]{k.cleanFrom, te[1]}; voiceTrimmed = true; } // SP-266: not before the first clean run
            if (!k.tail && k.cleanTo < te[1]) { te = new double[]{te[0], k.cleanTo}; voiceTrimmed = true; } // SP-266 (review): not past sustained voiced audio
            if (!k.tail && Double.isFinite(k.cleanTo) && (!(te[1] > te[0]) || !OneAheadShow.sane(new OneAheadShow.Seg(k.label, te[0], te[1]), durSec))) {
                btnOnly = true;
                te = origTe;
            }
            if (!(te[1] > te[0])) { log.line(tag + " dropped-after-trim"); return false; }
            if (!k.tail && actingOnPre && lineUpFrom > te[0]) te = new double[]{lineUpFrom, te[1]}; // SP-278 (review)
            double on = k.tail ? 0 : tailEnd(te[1]); // SP-360: 0 = the song's end; a copy's only when its end check, asked for there, holds
            if (!(on > te[1]) || voiceTrimmed || !"all-good".equals(t.kase) || !OneAheadShow.sane(new OneAheadShow.Seg(k.label, te[0], on), durSec) || pre.standIn() && !endProven(on) || copyEnd(on, true) < on) on = 0;
            boolean copy = !k.tail && actingOnPre && pre != null && pre.standIn() && endCheck != null;
            if (copy && cutSign && on == 0 && !endCheck.shows(te[1])) { endUnverified("other-end", te[1]); return false; } // SP-364: a part of the song, or another file of it, too
            if (!k.tail && actingOnPre && on == 0) te = new double[]{te[0], copyEnd(te[1], true)}; // SP-359
            if (!k.tail && te[0] >= OneAheadThemeMatcher.HEAD_S) { log.line(tag + " beyond-head start=" + round(te[0])); return false; }
            if (k.tail) {
                double tailStart = Math.max(0, durSec - OneAheadPlanner.tailSec(durSec));
                if (!(te[0] >= tailStart)) { log.line(tag + " before-tail start=" + round(te[0]) + " tailStart=" + round(tailStart)); return false; }
                if (!(te[0] + ThemeLiveFeed.HOLE_S >= from)) { log.line(tag + " before-range start=" + round(te[0])); return false; }
            }
            if (!OneAheadShow.sane(new OneAheadShow.Seg(k.label, te[0], te[1]), durSec)) { log.line(tag + " insane edges=" + round(te[0]) + "-" + round(te[1])); return false; }
            if (ThemeLiveAuto.hasStoredLen(k.storedLenS)) {
                double capEnd = ThemeLiveAuto.storedEnd(Math.max(0.0, Double.isFinite(capFrom) ? capFrom : t.startS), k.storedLenS);
                if (capEnd < te[1]) {
                    on = 0; // SP-360
                    te = new double[]{te[0], Math.round(capEnd * 1000.0) / 1000.0};
                    if (!(te[1] > te[0])) { log.line(tag + " dropped-after-trim"); return false; }
                }
            }
            // SP-354: a verified whole song (all windows good, neither edge cut) also goes to the file's stored results
            boolean whole = !k.tail && !voiceTrimmed && te[0] == origTe[0] && te[1] == origTe[1] && "all-good".equals(t.kase);
            if (k.tail && "all-good".equals(t.kase)) synchronized (LOCK) { // CR-3
                wholeEndings.add(vid + "|" + te[0] + "|" + te[1]);
                if (wholeEndings.size() > 24) wholeEndings.remove(wholeEndings.iterator().next());
            }
            boolean hadPartial = k.provOpen || k.jumps > 0;
            if (btnOnly) { // SP-266 (review): never store, never teach ThemeEndMemory, never auto-seek
                if (pos >= te[1] - MIN_LEFT_S && !hadPartial) { log.line(tag + " too-late edges=" + round(te[0]) + "-" + round(te[1])); return false; }
                k.provOpen = false; k.provFeed = null; k.provInherited = false; k.provFromPre = false; markProvisional(vid, k.label, false);
                double outBtn = sp198Start(k, te[0]);
                log.line(tag + " button-only edges=" + round(te[0]) + "-" + round(te[1]) + " why=no-clean-window");
                sink.update(vid, k.label, outBtn, te[1], false, false);
                return true;
            }
            if (k.tail || !voiceTrimmed) {
                k.lastTe0 = te[0];
                k.lastTe1 = te[1];
            }
            if (on > 0) { // SP-360 (the season's memory above keeps the song's own end)
                log.line(tag + " sp360 titles go on end=" + round(on) + " song=" + round(te[1]));
                te = new double[]{te[0], on};
            }
            else if (whole && actingOnPre && pre != null && !pre.standIn()) { lateStartS = sp198Start(k, te[0]); lateEndS = te[1]; } // SP-363: should it still come
            boolean after = copy && endCheck.overBudget() && !pre.marked("okcopy", pre.copy); // SP-366
            if (copy && (endCheck.open() || after) && (hadPartial || pos < te[1] - MIN_LEFT_S)) { lateStartS = sp198Start(k, te[0]); lateEndS = te[1]; lateWhole = whole; lateStored = after; lateFromS = pos; } // SP-364: lateCheck has the last word on it
            if (whole) noteWholeSong(vid, fileKey, gen, te[0], te[1]); // SP-355
            if (pos >= te[1] - MIN_LEFT_S) {
                if (!hadPartial) { log.line(tag + " too-late edges=" + round(te[0]) + "-" + round(te[1])); return false; }
                return finishCovered(k, tag, te[0], te[1], pos, whole);
            }
            if (k.jumps > 0) {
                double prevTrimEnd = k.deliveredEnd - OneAheadThemeMatcher.TRIM_S;
                if (k.jumps >= ThemeLiveAuto.MAX_JUMPS || te[1] <= prevTrimEnd + 4.0
                        || (pos >= te[0] - 1.0 && te[1] - pos < ThemeLiveAuto.FOLLOW_MIN_LEFT_S)) {
                    return finishCovered(k, tag, te[0], te[1], pos, whole);
                }
                k.jumps++;
            }
            boolean edFollow = k.tail && k.jumps > 0;
            k.provOpen = false; k.provFeed = null; k.provInherited = false; k.provFromPre = false; markProvisional(vid, k.label, false);
            double out0 = sp198Start(k, te[0]); // SP-198
            if (!fileKey.isEmpty()) store(vid, k.label, fileKey, gen, out0, te[1]);
            if (whole) sp354Persist(out0, te[1]);
            if (k.holdOn) { // SP-331: the held first jump goes to the whole song
                k.holdOn = false;
                log.line("theme-live vid=" + vid + " " + k.label + " sp331 hold ended whole-song held_s=" + round(pos - k.holdAt));
            }
            log.line(tag + " store edges=" + round(te[0]) + "-" + round(te[1]) + " playhead=" + round(pos));
            if (edFollow) log.line("sp28b ed-follow jump to=" + round(te[1]) + " why=verified");
            sink.update(vid, k.label, out0, te[1], false, true);
            return true;
        }

        /**
         * SP-198: an opening whose song starts with the file is skipped from second 0. The trim puts a skip's start
         * 2 s inside the located song (OneAheadThemeMatcher.TRIM_S), so a song at 0-1.5 s of the file gave a skip
         * from 2.0-3.5 s: its first seconds always played before the jump, and the skip before the first picture
         * (PreSkip: the playhead must be within 0.5 s of the start) never fired for an opening found by sound
         * (the app's diary 12-06: 17 of 60 such openings start at 2.0-3.5 s). Only the song's own first seconds
         * and at most {@link #SP198_HEAD_S} of whatever stands before it are added. The start is changed only on
         * the range that LEAVES the job (the store and the sink): the jump logic, the provisional pieces' own
         * bookkeeping and the song-end memory keep the trimmed start, so an episode whose song starts later is
         * never moved by it. Never for the ending.
         */
        static final double SP198_HEAD_S = 1.5;

        private double sp198Start(Kind k, double s) {
            // SP-278 (review): every opening range of a head-start feed lined up on a later stretch (trust, early piece,
            // memory, covered) starts no earlier than that stretch: what lies before it was never compared
            if (!k.tail && actingOnPre && lineUpFrom > 0) return Math.max(s, lineUpFrom);
            if (k.tail || !(s <= OneAheadThemeMatcher.TRIM_S + SP198_HEAD_S) || !(s > 0.0)) return s;
            log.line("theme-live vid=" + vid + " " + k.label + " sp198 start=0.0 was=" + round(s) + " (the song starts with the file)");
            return 0.0;
        }

        private boolean finishCovered(Kind k, String tag, double s, double e, double pos, boolean whole) {
            // SP-331: an open piece the playhead has not reached was never jumped: the range that covers it keeps the
            // jump (before, it went out without one and the opening played: a piece given at the song's start, then the
            // whole song a round later). One tick from the piece the player may have jumped already: no further than it.
            boolean unreached = !k.tail && k.provOpen && Double.isFinite(k.sinkStartS) && pos >= 0 && pos < k.sinkStartS;
            double seekEnd = e;
            if (unreached && !(pos < k.sinkStartS - EARLY_ENTRY_MARGIN_S)) {
                seekEnd = Math.min(e, Math.max(s, k.deliveredEnd - OneAheadThemeMatcher.TRIM_S));
            }
            if (unreached && !(seekEnd > pos + MIN_LEFT_S)) unreached = false; // (review) nothing left to jump to
            k.provOpen = false; k.provFeed = null; k.provInherited = false; k.provFromPre = false; markProvisional(vid, k.label, false);
            double out0 = sp198Start(k, s); // SP-198
            if (!fileKey.isEmpty()) store(vid, k.label, fileKey, gen, out0, e);
            if (whole) sp354Persist(out0, e);
            log.line(tag + " early-covered edges=" + round(s) + "-" + round(e) + (unreached ? " sp331 unreached seek_end=" + round(seekEnd) : ""));
            sink.update(vid, k.label, out0, unreached ? seekEnd : e, false, unreached);
            return true;
        }

        /**
         * CR-18 ahead ending read: one contiguous ahead range at a time, gated by opDone()
         * so the theme-live thread is never blocked while the opening still verifies. Each
         * range is one bounded Ahead.read; Range 2 runs only if Range 1 misses.
         */
        private void pollAhead(Kind k, double pos) {
            List<ThemeLive.Clip> cands;
            try {
                if (clips instanceof Loader) cands = ((Loader) clips).loadStored(vid, false);
                else cands = clips.load(vid, false);
            } catch (Throwable bad) { cands = null; }
            if (cands == null || cands.isEmpty()) {
                log.line("theme-live vid=" + vid + " credits ahead skip why=no-ed-clip");
                k.aheadDone = true;
                return;
            }
            if (cands.size() > MAX_LIVE_CANDS) cands = new ArrayList<ThemeLive.Clip>(cands.subList(0, MAX_LIVE_CANDS));
            final double held = shortCreditsS; // CR-3
            double songS = 0;
            for (ThemeLive.Clip c : cands) songS = Math.max(songS, c.songS());
            if (held > 0 && !OneAheadThemes.cr3Short(held, songS)) {
                log.line("theme-live vid=" + vid + " credits ahead skip why=not-short held=" + round(held) + " song=" + round(songS));
                k.aheadDone = true;
                finish(k, "has-credits");
                return;
            }
            k.aheadAttempted = true;
            List<double[]> ranges = aheadRanges(durSec);
            long t0 = System.currentTimeMillis();
            String doneResult = "none";
            for (int ri = 0; ri < ranges.size() && !k.done && !stopped; ri++) {
                double from = ranges.get(ri)[0], to = ranges.get(ri)[1];
                log.line("cr18 ahead-start vid=" + vid + " from=" + round(from) + " to=" + round(to));
                ThemeLiveFeed.Source src;
                try {
                    src = ahead.read(from, to);
                } catch (Throwable bad) {
                    log.line("theme-live vid=" + vid + " credits ahead range=" + round(from) + "-" + round(to) + " why=read-fail");
                    continue;
                }
                if (src == null || src.spans() == null || src.spans().isEmpty()) {
                    log.line("theme-live vid=" + vid + " credits ahead range=" + round(from) + "-" + round(to) + " why=no-source");
                    continue;
                }
                List<double[]> sp = src.spans();
                boolean single = sp.size() == 1;
                boolean okSpan = single && sp.get(0)[0] <= from + ThemeLiveFeed.HOLE_S
                        && sp.get(0)[1] - sp.get(0)[0] >= ThemeLive.PREFIX_S
                        && sp.get(0)[1] >= to - ThemeLiveFeed.HOLE_S;
                if (!okSpan) {
                    log.line("theme-live vid=" + vid + " credits ahead range=" + round(from) + "-" + round(to) + " why=gap");
                    continue;
                }
                for (ThemeLive.Clip c : cands) {
                  double floorAt = from; // SP-275: raised past each refused song, so the range is searched on
                  for (int pass = 0; pass < 4 && !k.done && !stopped; pass++) {
                    ThemeLiveFeed f = new ThemeLiveFeed(c, LOCATE_EVERY_S);
                    f.floorTailTo(floorAt).earlyLock(false);
                    aheadFeed = f;
                    ThemeLive.Out o = null;
                    for (int i = 0; i < 64 && !stopped && !k.done; i++) {
                        ThemeLive.Out cur = f.poll(src);
                        if (cur != null) o = cur;
                        if (cur != null && (cur.phase == ThemeLive.Phase.VERIFIED || cur.phase == ThemeLive.Phase.REJECTED)) break;
                        if (cur == null) break;
                    }
                    try { o = f.flush(src); } catch (Throwable ignored) { }
                    aheadFeed = null;
                    if (o == null) break;
                    note(k, f, o, pos);
                    if (o.phase != ThemeLive.Phase.VERIFIED) break;
                    ThemeLive.Trust t = ThemeLive.trust(o);
                    if (t.endS > t.startS && endsFarFromFileEnd(durSec, t.endS)) { // SP-275: the live side's rule
                        log.line("theme-live vid=" + vid + " credits ahead song=" + c.id + " refused why=ends-far-from-file-end at="
                                + round(t.startS) + "-" + round(t.endS));
                        f.cancel();
                        floorAt = Math.max(floorAt, t.endS);
                        continue;
                    }
                    if (acceptTrust(k, t, pos, from, Double.NaN)) {
                        doneResult = "credits " + round(t.startS) + "-" + round(t.endS);
                        double[] te = OneAheadThemeMatcher.trimmed(Math.max(0.0, t.startS), Math.min(durSec, t.endS));
                        if (te != null) doneResult = "credits " + round(te[0]) + "-" + round(te[1]);
                        finish(k, "stored");
                        break;
                    }
                    f.cancel();
                    break;
                  }
                  if (k.done || stopped) break;
                }
                if (k.done) break;
            }
            k.aheadDone = true;
            aheadFeed = null;
            long ms = Math.max(0L, System.currentTimeMillis() - t0);
            log.line("cr18 ahead-done vid=" + vid + " ms=" + ms + " bytes=0 result=" + doneResult);
        }

        private void retractProvisional(Kind k, String why) {
            if (!k.provOpen) return;
            k.provOpen = false; k.provFeed = null; k.provInherited = false; k.provFromPre = false; k.jumps = 0; k.firstEnd = Double.NaN; k.deliveredEnd = -1;
            k.sinkStartS = Double.NaN; k.earlyFromS = Double.NaN; // SP-326
            markProvisional(vid, k.label, false);
            if (!fileKey.isEmpty()) unstore(vid, k.label, fileKey);
            if (k.tail) log.line("sp28b ed-retract why=" + why);
            sink.update(vid, k.label, Double.NaN, Double.NaN, true, false);
        }

        /**
         * SP-138: an opening that was matched from the song's first second and judged by what was HEARD (VERIFIED to
         * the song's end, or the prefix rule: up to a heard drop-off, the TV-size cut) adds this episode to the
         * season's song-end memory: where the judged range started and ended, in seconds after the song's start.
         * An opening delivered FROM the memory never gets here (it is finished before either), so the memory holds
         * measured episodes only. Never throws.
         */
        private void rememberVerified(Kind k, ThemeLiveFeed f, ThemeLive.Out o) {
            try {
                double a = k.lastTe0, b = k.lastTe1;
                k.lastTe0 = Double.NaN;
                k.lastTe1 = Double.NaN;
                File dir = memDir;
                if (k.tail || dir == null || o == null || o.midVerified || o.midOff != 0) return;
                if (!Double.isFinite(a) || !Double.isFinite(b) || !Double.isFinite(o.startS)) return;
                String id = k.ids.get(f);
                if (id == null || id.isEmpty()) return;
                double speed = o.speed > 0 ? o.speed : 1.0;
                if (ThemeEndMemory.remember(dir, id, vid, a - o.startS, b - o.startS, speed, System.currentTimeMillis())) {
                    log.line("theme-live vid=" + vid + " " + k.label + " memory saved song=" + id
                            + " rel=" + round(a - o.startS) + "-" + round(b - o.startS));
                }
            } catch (Throwable ignored) {
                // the memory is optional
            }
        }

        /** SP-138: what the season memory says about this feed's song (read once per feed, one log line). */
        private double[] recallMemory(Kind k, ThemeLiveFeed f, ThemeLive.Out o) {
            double speed = o.speed > 0 ? o.speed : 1.0;
            Double asked = k.memSpeed.get(f);
            if (asked != null && Math.abs(asked - speed) <= ThemeEndMemory.SPEED_TOL && k.memSeen.containsKey(f)) return k.memSeen.get(f);
            double[] m = null;
            String id = k.ids.get(f);
            try {
                if (id != null && !id.isEmpty()) m = ThemeEndMemory.recall(memDir, id, vid, speed);
            } catch (Throwable ignored) {
                m = null;
            }
            k.memSeen.put(f, m);
            k.memSpeed.put(f, speed);
            log.line("theme-live vid=" + vid + " " + k.label + " memory song=" + id
                    + (m == null ? " none" : " rel=" + round(m[0]) + "-" + round(m[1]) + " episodes=" + (int) m[2]));
            return m;
        }

        /**
         * SP-138: the whole opening from the season memory at a confirmed lock ({@link ThemeLiveAuto#memoryRange}).
         * A final range like a verified one (it replaces an open partial), with the same head / sane / too-late
         * guards; the edges are already trimmed, so nothing is trimmed again. True when it went to the sink.
         */
        /**
         * SP-200: may this feed give its early piece although the playhead has not moved yet? Only a head-start
         * matcher whose track is confirmed, only a song that starts with the file (the piece then starts at 0,
         * SP-198, which is what the skip before the first picture needs), and only when the season memory has
         * nothing for the song: with a memory the WHOLE opening goes out at the lock (memoryFire, which never
         * needed a moving playhead), and a partial piece must not get ahead of it.
         */
        private boolean sp200Before(Kind k, ThemeLiveFeed f, ThemeLive.Out o) {
            if (k.tail || !preTrackOk || !k.own.containsKey(f)) return false;
            double start = ThemeLiveAuto.safeStartS(o);
            if (!Double.isFinite(start) || start > SP198_HEAD_S) return false;
            return memDir == null || recallMemory(k, f, o) == null;
        }

        private boolean memoryFire(Kind k, ThemeLiveFeed f, ThemeLive.Out o, double pos) {
            if (k.memFired || memDir == null || k.jumps >= ThemeLiveAuto.MAX_JUMPS) return false;
            // SP-145 (review): a head-start matcher judges only what its window holds. Once playback or the listener
            // is past that, the listener's own matcher has heard more (a song that ended early, a start elsewhere)
            // and decides by the rules of SP-138, as on a build without the head start.
            if (k.own.containsKey(f) && (pos > o.heardS || k.liveEdgeS > o.heardS + ThemeLiveFeed.MARGIN_S)) return false;
            double[] mem = recallMemory(k, f, o);
            if (mem == null) return false;
            if (f.behind()) {
                // The matcher has not been given all the heard sound yet (a backlog after a late start or a jump
                // back): the song may already have ended in the part it has not seen. The next polls catch up.
                if (!k.memWaitLogged) {
                    k.memWaitLogged = true;
                    log.line("theme-live vid=" + vid + " " + k.label + " memory waits song=" + k.ids.get(f)
                            + " why=backlog heard=" + round(o.heardS));
                }
                return false;
            }
            if (!ThemeLiveAuto.startProven(f.beganS(), o.startS)) {
                // The song's first second is not inside what was heard (a start at a saved position, a late bind):
                // the lock may be a later, similar phrase. The heard sound decides, as before.
                if (!k.memOutLogged) {
                    k.memOutLogged = true;
                    log.line("theme-live vid=" + vid + " " + k.label + " memory out song=" + k.ids.get(f)
                            + " why=start-not-heard heardFrom=" + round(f.beganS()) + " songStart=" + round(o.startS));
                }
                return false;
            }
            if (k.storedLenS <= 0) {
                k.storedLenS = ListenerSource.storedThemeLen(ListenerSource.neighboursFor(vid, streamKey));
            }
            double safeStart = ThemeLiveAuto.safeStartS(o);
            double matched = ThemeLiveAuto.matchedEndS(o);
            if (!Double.isFinite(safeStart) || !Double.isFinite(matched)) return false;
            double songEnd = o.coreEndS > o.coreStartS ? Math.min(o.endS, o.coreEndS + CORE_TAIL_KEEP_S) : o.endS; // SP-326
            double[] te = ThemeLiveAuto.memoryRange(mem, o.startS, songEnd, o.midOff, safeStart, matched,
                    ThemeLiveAuto.dropOffSeen(o) || ThemeLiveAuto.weakHeard(o) || ThemeLiveAuto.voicedHeard(o), pos, k.storedLenS); // SP-266
            if (te == null) return false;
            double s = Math.max(0.0, te[0]), e = Math.min(durSec, te[1]);
            if (actingOnPre && lineUpFrom > s) s = lineUpFrom; // SP-278 (review)
            if (actingOnPre) e = copyEnd(e, true); // SP-359
            if (!(e > s) || s >= OneAheadThemeMatcher.HEAD_S) return false;
            if (!OneAheadShow.sane(new OneAheadShow.Seg(k.label, s, e), durSec)) return false;
            if (pos >= e - MIN_LEFT_S) return false;
            if (k.jumps > 0 && !(e > k.deliveredEnd + 4.0)) return false;
            if (k.jumps > 0 && pos >= s - 1.0 && e - pos < ThemeLiveAuto.FOLLOW_MIN_LEFT_S) {
                // Like acceptTrust (review of SP-138): a partial was already skipped and under 10 s of the opening
                // are left: the range is recorded and shown as covered, with no second jump.
                k.memFired = true;
                return finishCovered(k, "theme-live vid=" + vid + " " + k.label + " memory song=" + k.ids.get(f)
                        + " episodes=" + (int) mem[2], s, e, pos, false);
            }
            log.line("theme-live vid=" + vid + " " + k.label + " memory store edges=" + round(s) + "-" + round(e)
                    + " playhead=" + round(pos) + " song=" + k.ids.get(f) + " episodes=" + (int) mem[2]
                    + " heard=" + round(o.heardS));
            k.provOpen = false;
            k.provFeed = null;
            k.provInherited = false;
            k.provFromPre = false;
            markProvisional(vid, k.label, false);
            double out0 = sp198Start(k, s); // SP-198
            if (!fileKey.isEmpty()) store(vid, k.label, fileKey, gen, out0, e);
            sink.update(vid, k.label, out0, e, false, true);
            if (k.jumps <= 0) k.firstEnd = e;
            k.jumps = ThemeLiveAuto.MAX_JUMPS;
            k.deliveredEnd = e;
            k.memFired = true;
            return true;
        }

        /**
         * SP-28a early AUTO for a confirmed start lock (never mid-song remainder, never an
         * unconfirmed short-template alias), openings only (endings use autoFireEd since SP-28b).
         * Episodes 2+ (stored unanimous length): stored end once matched audio reaches near it
         * or drops off, with story-safe early partials capped to it meanwhile. First sighting:
         * partial up to the furthest contiguously matched point from 10-15 s on, at most one
         * follow-up once the real end is confirmed with 10 s remaining, never a third.
         * True when a range went to the sink.
         */
        /** SP-263: one decision line per start-lock early skip (fired, or held back once by the peak-share rule). */
        private boolean autoFire(Kind k, ThemeLiveFeed f, ThemeLive.Out o, double pos) {
            k.grewOnly = false;
            boolean fired = autoFireAt(k, f, o, pos);
            if (k.grewOnly) return fired; // SP-326: a longer piece has its own line; the start decision was logged once
            double s0 = ThemeLiveAuto.safeStartS(o, 0), s1 = ThemeLiveAuto.safeStartS(o);
            if (o.midOff != 0 || o.wins == null || !(fired ? k.jumps == 1 : k.jumps <= 0 && !k.sp263Held && s1 > s0 + 1e-6)) return fired;
            if (!fired) k.sp263Held = true;
            StringBuilder w = new StringBuilder(); double pk = 0;
            for (int i = 0; i < o.wins.length && o.wins[i] >= ThemeLive.GOOD_ABS; i++) pk = Math.max(pk, o.wins[i]);
            for (int i = 0; i < Math.min(12, o.wins.length); i++) w.append(i == 0 ? "" : ",").append(String.format(java.util.Locale.ROOT, "%.2f", o.wins[i]));
            log.line("theme-live vid=" + vid + " " + k.label + " early start-lock wins=" + w + " best=" + round(pk) + " thr=" + round(ThemeLiveAuto.EDGE_PEAK_REL * pk)
                    + " start=" + round(s0 + OneAheadThemeMatcher.TRIM_S) + "->" + round(s1 + OneAheadThemeMatcher.TRIM_S) + (fired ? " fired" : " waits"));
            return fired;
        }

        /**
         * SP-326: true while the playhead has not reached the open early piece yet (by more than
         * {@link #EARLY_ENTRY_MARGIN_S}, the playhead the job sees may be one tick old): the player has not skipped
         * anything of it, so a longer piece is one jump, not two.
         */
        private boolean beforeEntry(Kind k, double pos) {
            return k.provOpen && !k.tail && Double.isFinite(k.sinkStartS) && pos >= 0 && pos < k.sinkStartS - EARLY_ENTRY_MARGIN_S;
        }

        private boolean autoFireAt(Kind k, ThemeLiveFeed f, ThemeLive.Out o, double pos) {
            if (!k.tail && k.storedLenS <= 0) {
                // The listener worker deposits the season's stored detector intros with its match;
                // the unanimous TV-edit length is OP-only (credits have no deposit here).
                k.storedLenS = ListenerSource.storedThemeLen(ListenerSource.neighboursFor(vid, streamKey));
            }
            double[] clean = ThemeLiveAuto.cleanRange(o); // SP-266: the early skip stays inside the first clean run
            if (clean == null) return false;
            double safeStart = Math.max(ThemeLiveAuto.safeStartS(o), clean[0]);
            if (!Double.isFinite(safeStart)) return false;
            double matched = Math.min(ThemeLiveAuto.matchedEndS(o), clean[1]);
            if (!Double.isFinite(matched)) return false;
            if (o.midOff > 0) matched = Math.min(matched, o.midEndS); // SP-244: never past the end the check confirmed
            // SP-244: a mid-song skip starts at the block the check verified; SP-262: its stored cap counts from the song start
            double from = o.midOff > 0 ? Math.max(safeStart, o.midStartS) : safeStart;
            double songAnchor = Math.max(0.0, o.startS); // SP-262/SP-264: the stored cap counts from the song's start
            boolean dropOff = ThemeLiveAuto.dropOffSeen(o);
            if (k.jumps <= 0 && copyHold(k, o, from, dropOff, pos)) return false; // SP-355
            if (!ThemeLiveAuto.hasStoredLen(k.storedLenS) && k.jumps < ThemeLiveAuto.MAX_JUMPS) { // SP-338
                // the song as heard so far is whole: no end heard, no stop of the match, clean up to the matched edge
                boolean intact = !dropOff && !(o.matchEndS < o.coreEndS) && clean[1] >= ThemeLiveAuto.matchedEndS(o) - 1e-6;
                int pr = probe(k, f, o, from, pos, intact);
                if (pr == PROBE_FIRED) return true;
                if (pr == PROBE_HOLD) return false;
            }
            if (ThemeLiveAuto.hasStoredLen(k.storedLenS)) {
                double target = ThemeLiveAuto.storedJumpEnd(songAnchor, k.storedLenS, matched, dropOff);
                if (Double.isFinite(target) && target > k.deliveredEnd + 1.0) {
                    if (k.jumps <= 0) return deliverEarly(k, f, from, target, pos, true, false);
                    if (k.jumps < ThemeLiveAuto.MAX_JUMPS && target > k.deliveredEnd + 4.0
                            && target - pos >= ThemeLiveAuto.FOLLOW_MIN_LEFT_S) {
                        return deliverEarly(k, f, from, target, pos, true, false);
                    }
                    return false;
                }
            }
            double effMatched = ThemeLiveAuto.hasStoredLen(k.storedLenS)
                    ? Math.min(matched, ThemeLiveAuto.storedEnd(songAnchor, k.storedLenS)) : matched;
            double target = Double.NaN;
            if (k.jumps <= 0) {
                target = ThemeLiveAuto.firstJumpEnd(from, effMatched, dropOff, pos, EARLY_PREFIX_LEAD_S);
                if (!Double.isFinite(target)) {
                    target = ThemeLiveAuto.earlyLockEnd(from, -1, effMatched, dropOff, pos); // effMatched holds the stored cap
                }
            } else if (k.jumps == 1) {
                if (clean[1] < ThemeLiveAuto.matchedEndS(o) - 1e-6) return false;
                if (k.provFeed == f && beforeEntry(k, pos) && effMatched > k.deliveredEnd + EARLY_GROW_MIN_S) {
                    // SP-326: nothing was skipped yet, so the piece the player holds is only made longer by the matcher
                    // that made it (same rule as the first piece: the furthest contiguously matched point, no jump of its own)
                    double from2 = Math.max(from, k.earlyFromS), was = k.deliveredEnd;
                    k.grewOnly = true;
                    if (!deliverEarly(k, f, from2, effMatched, pos, false, true)) return false;
                    k.firstEnd = effMatched;
                    log.line("theme-live vid=" + vid + " " + k.label + " sp326 early grow end=" + round(effMatched)
                            + " was=" + round(was) + " playhead=" + round(pos) + " starts=" + round(k.sinkStartS));
                    return true;
                }
                target = ThemeLiveAuto.followUpEnd(k.jumps, k.firstEnd, effMatched, dropOff, pos);
            } else {
                return false; // never a third jump in one opening
            }
            if (!Double.isFinite(target) || target <= k.deliveredEnd + 1.0) return false;
            if (k.jumps <= 0 && holdFirst(k, f, o, from, target, songAnchor, pos)) return false; // SP-331
            return deliverEarly(k, f, from, target, pos, true, true);
        }

        /**
         * SP-355: seconds until the head start's light copy has heard this song to its end (0 = it has, the verdict is a round
         * or two away), NaN = it will not. A copy still being opened counts as {@link #COPY_OPEN_S}.
         */
        private double copyHearsIn(Kind k, ThemeLive.Out o) {
            ThemeLivePrelisten.Window w = pre;
            if (w == null || lineUp < 0 || !(o.coreEndS > o.coreStartS)) return Double.NaN;
            if (w.switching()) return COPY_OPEN_S;
            if (!w.standIn() && !w.far()) return Double.NaN; // SP-359: or the playing file's sound alone, as light
            boolean works = false; // a matcher of the copy that can still give the whole song
            for (ThemeLiveFeed f : k.own.keySet()) {
                ThemeLive.Out x = f.last();
                works |= x == null || x.phase != ThemeLive.Phase.REJECTED;
            }
            if (!works) return Double.NaN;
            double need = o.coreEndS + OneAheadThemeMatcher.HOP_S - (w.edgeS() + preShiftS), rate = k.preRate.rate();
            if (need <= 0) return 0.0;
            if (w.stopped()) return Double.NaN;
            return Double.isNaN(rate) ? COPY_OPEN_S : rate > ThemeLiveAuto.HOLD_MIN_RATE ? need / rate : Double.NaN;
        }

        /** SP-145: the head start's lead (all on the playing file's clock) is more than half of what is left of the song. Pure. */
        static boolean leads(double edgeS, double songEndS, double liveS) { return edgeS > (songEndS + liveS) / 2.0; }

        /** SP-355: the smaller of two forecasts, NaN = none. Pure. */
        static double sooner(double a, double b) { return Double.isNaN(a) ? b : Double.isNaN(b) ? a : Math.min(a, b); }

        /** SP-355: until this clock the whole song's verdict is expected ({@link #songSoon}); since when it has been expected. */
        volatile long songDueMs;
        private long songDueSinceMs = -1;

        /** SP-355: a song located from its first second and still going on, whose end will be heard within SONG_SOON_S: noted. */
        private void noteSongSoon(Kind k, ThemeLiveFeed f, ThemeLive.Out o, long nowMs) {
            if (o.phase != ThemeLive.Phase.LOCATED || !o.lockConfirmed || o.midOff != 0 || ThemeLiveAuto.dropOffSeen(o)) return;
            double in = copyHearsIn(k, o), rate = k.earRate.rate();
            if (!k.own.containsKey(f) && k.liveEdgeS >= 0) {
                double need = o.coreEndS + OneAheadThemeMatcher.HOP_S - k.liveEdgeS;
                double ear = need <= 0 ? 0.0 : rate > ThemeLiveAuto.HOLD_MIN_RATE ? need / rate : Double.NaN;
                in = sooner(in, ear);
            }
            if (!(in <= SONG_SOON_S)) return;
            if (songDueSinceMs < 0) songDueSinceMs = nowMs;
            songDueMs = Math.min(nowMs + (long) (in * 1000.0) + 2000L, songDueSinceMs + SONG_WAIT_MS);
        }

        static final double SONG_SOON_S = 10.0;
        /** SP-355: the longest the player ever waits for the song, whatever the forecasts say. */
        static final long SONG_WAIT_MS = 12_000L;
        static final double COPY_OPEN_S = 4.0;
        private boolean copyHoldOn, copyHoldSaid;

        /**
         * SP-355: the first jump waits for the light copy the head start is reading: the copy is read many times faster than it
         * plays (TV: 7-52 s of sound per second) and gives the whole song, so a partial piece now would only make two jumps.
         * Waits at most to {@link ThemeLiveAuto#HOLD_MAX_S} into the opening; a song whose end was heard is not held.
         */
        private boolean copyHold(Kind k, ThemeLive.Out o, double from, boolean ended, double pos) {
            double in = ended || !(pos >= 0) ? Double.NaN : copyHearsIn(k, o);
            boolean hold = in >= 0 && pos + in - from <= ThemeLiveAuto.HOLD_MAX_S;
            if (hold != copyHoldOn && !(copyHoldSaid && !copyHoldOn)) {
                copyHoldSaid = true;
                boolean own = pre != null && pre.far();
                log.line("theme-live vid=" + vid + " " + k.label + (hold ? own ? " sp359 hold first jump for the file's own sound" : " sp355 hold first jump for the light copy" : " sp355 copy hold released")
                        + " in=" + (Double.isNaN(in) ? "-" : String.valueOf(round(in))) + " song_end=" + round(o.coreEndS) + " playhead=" + round(pos));
            }
            copyHoldOn = hold;
            return hold;
        }

        /** SP-338: lets this opening's end probe go (its type is finished, or the job stops). Never throws. */
        private void cancelProbe(Kind k) {
            try {
                Probe p = k.probe;
                if (p == null) return;
                p.cancelled = true; // the reader asks it between its requests
                ThemeLiveFeed pf = p.own;
                if (pf != null) pf.cancel();
            } catch (Throwable ignored) { }
        }

        /** SP-338: test accessor: the opening's probe state (-1 = none). */
        int probeState() {
            for (Kind k : kinds) if (!k.tail) { Probe p = k.probe; return p == null ? -1 : p.state; }
            return -1;
        }

        /** Where the sound this matcher reads ends (its own head-start window, else the listener's), -1 = unknown. */
        private double heardEdge(Kind k, ThemeLiveFeed f) {
            ThemeLiveFeed.Source own = k.own.get(f);
            if (own == null) return k.liveEdgeS;
            double edge = -1;
            for (double[] sp : own.spans()) edge = Math.max(edge, sp[1]);
            return edge;
        }

        /** SP-338: this matcher's lock is the one the probe was asked for: same song start, same speed (NaN = no). */
        /** SP-347b: a matcher of this song is still at work with the probe's lock (the one that asked may have been retired). Pure. */
        static boolean songLives(List<ThemeLiveFeed> feeds, Map<ThemeLiveFeed, String> ids, String song,
                                 java.util.function.Predicate<ThemeLiveFeed> sameLocked) {
            if (song == null || feeds == null || ids == null) return false;
            for (ThemeLiveFeed x : feeds) if (song.equals(ids.get(x)) && sameLocked.test(x)) return true;
            return false;
        }

        private static boolean sameLock(ThemeLive.Out o, Probe p) {
            return Math.abs(o.coreStartS - p.coreStartS) <= PROBE_LAG_TOL_S && Math.abs(o.speed - p.speed) <= 1e-6;
        }

        /**
         * SP-338: null = start the end probe now; "wait" = not known yet, ask again; anything else = never for this
         * matcher. Only a lock from the song's first second, on a song that is whole as far as it was heard
         * ({@code intact}), whose predicted end lies inside the file and far from being heard: a short song and an end
         * the listener reaches within seconds need no probe.
         */
        private String probeAdmit(Kind k, ThemeLiveFeed f, ThemeLive.Out o, boolean intact) {
            if (ahead == null) return "no-reader";
            ThemeLivePrelisten.Window w0 = pre;
            if (w0 != null && w0.heavy()) heavyFile = true;
            if (heavyFile) return "heavy-file"; // SP-347b: a 28 s read of a heavy file never answered in time on the TV (2160p, 12-18)
            if (!(durSec > 0)) return "no-duration"; // (review 2) NaN or unknown: no range can be made
            if (o.midOff != 0 || o.midVerified) return "mid-lock";
            if (!Double.isFinite(o.coreStartS) || !Double.isFinite(o.coreEndS) || !(o.speed > 0)) return "wait";
            if (!intact) return "song-broke";
            if (o.coreEndS - Math.max(0.0, o.coreStartS) < PROBE_BACK_S + OneAheadThemeMatcher.HOP_S) return "short-song";
            if (Math.min(durSec, o.coreEndS + PROBE_FWD_S) - Math.max(0.0, o.coreEndS - PROBE_BACK_S) < PROBE_BACK_S + 1.0) return "past-file";
            double edge = heardEdge(k, f);
            if (edge >= 0) {
                double need = o.coreEndS + OneAheadThemeMatcher.HOP_S - edge;
                if (need < PROBE_MIN_AHEAD_S) return "end-near";
                double rate = (k.own.containsKey(f) ? k.preRate : k.earRate).rate();
                // the listener is about to hear the end by itself; a burst of sound may pass, so this is asked again
                if (!Double.isNaN(rate) && rate > ThemeLiveAuto.HOLD_MIN_RATE && need / rate <= PROBE_SOON_S) return "wait";
            }
            return null;
        }

        /**
         * SP-338: a first-sighting opening whose song end is not loaded yet went in two jumps, or its last part was
         * never skipped (TV round ZYa 12-18: Band of Brothers S1E3 11.5->41.4 then 54.6->135.0; Bungo S2E2 294->312
         * and the last 59 s played). A lock from the song's start says where the song must end (the lock plus the
         * clip's length), but the episode may play a shorter cut, so the place is only where to LOOK: one ranged read
         * of the playing file around it (Ahead.readOp), matched by a matcher of its own. When that matcher locks the
         * song's last seconds at the same start and speed, the opening's end is known (never past the song's core or
         * where the episode stops matching, SP-326/SP-330) and the opening goes in one jump, stored. The answer is
         * used only while the song is whole as far as the listener heard it ({@code intact}): a break, a voice or
         * an end heard meanwhile leaves the opening to the rules for heard sound. The first jump waits for the answer
         * for at most {@link ThemeLiveAuto#PROBE_MAX_MS}; an answer that comes later is the follow-up jump. A miss
         * (another cut, no reader, a gap, a slow file) changes nothing. One probe per opening, whichever matcher asks
         * first: a matcher with the same lock uses the answer, matchers of other files of the song wait for the
         * asking one as long as it lives (the two-file fault of SP-331).
         */
        private int probe(Kind k, ThemeLiveFeed f, ThemeLive.Out o, double from, double pos, boolean intact) {
            String tag = "theme-live vid=" + vid + " " + k.label + " sp338 ";
            Probe p = k.probe;
            if (p == null) {
                if (k.jumps > 0 || k.probeNo.contains(f)) return PROBE_PASS;
                String no = probeAdmit(k, f, o, intact);
                if ("wait".equals(no)) return PROBE_PASS;
                if (no != null) {
                    k.probeNo.add(f);
                    if (!"no-reader".equals(no)) log.line(tag + "no probe why=" + no + " song=" + k.ids.get(f));
                    return PROBE_PASS;
                }
                double pFrom = Math.max(0.0, o.coreEndS - PROBE_BACK_S), pTo = Math.min(durSec, o.coreEndS + PROBE_FWD_S);
                p = new Probe(f, pFrom, pTo, o.coreStartS, o.coreEndS, o.speed, pollNowMs);
                p.song = k.ids.get(f);
                k.probe = p;
                log.line(tag + "probe start song=" + k.ids.get(f) + " range=" + round(pFrom) + "-" + round(pTo)
                        + " pred_end=" + round(o.coreEndS) + " heard=" + round(heardEdge(k, f)) + " playhead=" + round(pos));
                startProbe(p, f.clip());
            }
            if (!intact && !p.broke) {
                // (review 2) heard by ANY matcher of this opening: the answer is never used, by this matcher or another
                // file's, and a read still under way is let go
                p.broke = true;
                cancelProbe(k);
            }
            long waited = pollNowMs - p.startMs;
            boolean asker = p.feed == f || sameLock(o, p);
            // SP-347b: the asker is any live matcher of the probe's song (TV ZYe Band of Brothers: the head-start matcher handed over
            // to the listener's matcher of the same song and the hold was released as 'asker-gone')
            final Probe pp = p;
            boolean askerLives = asker || (k.feeds != null && (k.feeds.contains(p.feed) || songLives(k.feeds, k.ids, p.song, x -> {
                ThemeLive.Out lo = x.last(); // (review 1) only a matcher that can use the answer: located there, same start and speed
                return lo != null && (lo.phase == ThemeLive.Phase.LOCATED || lo.phase == ThemeLive.Phase.VERIFIED) && sameLock(lo, pp);
            })));
            if (p.state == Probe.RUNNING) {
                String why = p.broke ? "song-broke" : !askerLives ? "asker-gone" : ThemeLiveAuto.probeHold(waited, from, pos, k.jumps);
                if (why == null) return PROBE_HOLD;
                if (!p.released) {
                    p.released = true;
                    log.line(tag + "probe hold released why=" + why + " playhead=" + round(pos));
                }
                return PROBE_PASS;
            }
            if (p.state == Probe.HIT) {
                if (p.used) return PROBE_PASS;
                if (!sameLock(o, p)) {
                    if (p.feed != f) { // another file of the song: the asking matcher fires; this one waits like a hold
                        return !p.broke && askerLives && ThemeLiveAuto.probeHold(waited, from, pos, k.jumps) == null ? PROBE_HOLD : PROBE_PASS;
                    }
                    p.used = true;
                    log.line(tag + "probe unused why=lock-moved end=" + round(p.tailEndS));
                    return PROBE_PASS;
                }
                boolean first = k.jumps <= 0;
                double end = p.tailEndS;
                String no = null;
                if (p.broke) no = "song-broke";
                else if (!(end > Math.max(k.deliveredEnd, from) + (first ? 1.0 : 4.0))) no = "no-gain";
                else if (!first && !(end - pos >= ThemeLiveAuto.FOLLOW_MIN_LEFT_S)) no = "little-left";
                if (no == null) {
                    if (deliverEarly(k, f, from, end, pos, true, false)) {
                        p.used = true;
                        p.fired = true;
                        log.line(tag + (first ? "one jump" : "follow jump") + " to=" + round(end) + " playhead=" + round(pos)
                                + " waited_ms=" + waited + " read_ms=" + p.tookMs);
                        return PROBE_FIRED;
                    }
                    no = "not-delivered"; // trimmed away, past the head, not sane or too late: final for this range
                }
                p.used = true;
                log.line(tag + "probe unused why=" + no + " end=" + round(end));
                return PROBE_PASS;
            }
            if (!p.said) {
                p.said = true;
                log.line(tag + "probe miss why=" + p.why + " read_ms=" + p.tookMs);
            }
            return PROBE_PASS;
        }

        private void startProbe(final Probe p, final ThemeLive.Clip clip) {
            final Ahead a = ahead;
            if (a == null || clip == null) { p.why = "no-reader"; p.state = Probe.MISS; return; }
            Runnable r = new Runnable() { @Override public void run() { runProbe(p, a, clip); } };
            if (probeInline) { r.run(); return; }
            try {
                Thread t = new Thread(r, "sp338-end-probe");
                t.setDaemon(true);
                t.start();
            } catch (Throwable bad) {
                p.why = "no-thread";
                p.state = Probe.MISS;
            }
        }

        /** SP-338: the probe's own thread: the read, the match, the verdict (state is written last). Never throws. */
        private void runProbe(final Probe p, Ahead a, ThemeLive.Clip clip) {
            String why = "error";
            double end = Double.NaN;
            long t0 = System.currentTimeMillis();
            try {
                try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
                Cancel gone = new Cancel() { @Override public boolean cancelled() { return stopped || p.cancelled; } };
                ThemeLiveFeed.Source src = a.readOp(p.fromS, p.toS, gone);
                List<double[]> sp = src == null ? null : src.spans();
                if (gone.cancelled()) why = "cancelled";
                else if (sp == null || sp.isEmpty()) why = "no-source";
                else if (sp.size() != 1 || sp.get(0)[0] > p.fromS + ThemeLiveFeed.HOLE_S || sp.get(0)[1] < p.toS - 1.0) why = "gap";
                else {
                    ThemeLiveFeed pf = new ThemeLiveFeed(clip, LOCATE_EVERY_S).earlyLock(false);
                    p.own = pf;
                    ThemeLive.Out po = null;
                    for (int i = 0; i < 64 && !gone.cancelled(); i++) {
                        ThemeLive.Out cur = pf.poll(src);
                        if (cur == null) break;
                        po = cur;
                        if (cur.phase == ThemeLive.Phase.VERIFIED || cur.phase == ThemeLive.Phase.REJECTED) break;
                    }
                    if (!gone.cancelled()) {
                        try {
                            ThemeLive.Out fl = pf.flush(src);
                            if (fl != null) po = fl;
                        } catch (Throwable ignored) { }
                    }
                    pf.cancel();
                    if (gone.cancelled()) why = "cancelled";
                    else if (po == null) why = "no-result";
                    else {
                        // SP-326/SP-330: never past the song's core, never past where the episode stops matching it
                        ThemeLive.Trust t = coreCap(ThemeLive.trustMid(po), po);
                        if (po.midOff <= 0 || t == null || t.rejected() || !(t.endS > t.startS)) why = "no-tail";
                        else if (!(Math.abs(po.coreStartS - p.coreStartS) <= PROBE_LAG_TOL_S) || !(Math.abs(po.speed - p.speed) <= 1e-6)) why = "other-place";
                        else if (!(t.endS <= p.coreEndS + CORE_TAIL_KEEP_S + PROBE_LAG_TOL_S)) why = "past-song";
                        else { end = t.endS; why = "hit"; }
                    }
                }
            } catch (Throwable bad) {
                why = "error-" + bad.getClass().getSimpleName();
            }
            p.why = why;
            p.tailEndS = end;
            p.tookMs = Math.max(0L, System.currentTimeMillis() - t0);
            p.state = Double.isFinite(end) ? Probe.HIT : Probe.MISS;
        }

        /**
         * SP-331: true while the first, partial jump of a first sighting waits for the whole song (ThemeLiveAuto#holdFirstJump):
         * the song's expected end is the core's last sample, or where the episode stopped matching it (SP-330), or the
         * season's stored length; the sound edge and its rate are those of the source the deciding matcher reads.
         */
        private boolean holdFirst(Kind k, ThemeLiveFeed f, ThemeLive.Out o, double from, double pieceEnd, double songAnchor, double pos) {
            double songEnd = o.coreEndS;
            if (o.matchEndS < songEnd) songEnd = o.matchEndS;
            if (ThemeLiveAuto.hasStoredLen(k.storedLenS)) songEnd = Math.min(songEnd, ThemeLiveAuto.storedEnd(songAnchor, k.storedLenS));
            double[] clean = ThemeLiveAuto.cleanRange(o);
            double hop = OneAheadThemeMatcher.HOP_S;
            boolean atFrontier = clean != null && o.wins != null && o.wins.length > 0
                    && clean[1] >= o.coreStartS + (o.midOff + o.wins.length - 1) * hop + (OneAheadThemeMatcher.WIN_S - hop) - 1e-6;
            ThemeLiveFeed.Source own = k.own.get(f);
            double edge = k.liveEdgeS;
            if (own != null) { edge = -1; for (double[] sp : own.spans()) edge = Math.max(edge, sp[1]); }
            double rate = (own != null ? k.preRate : k.earRate).rate();
            boolean holding = k.holdOn && k.holdFeed == f; // (review) a hold belongs to the matcher that started it
            String why = ThemeLiveAuto.holdFirstJump(from, pieceEnd, songEnd, atFrontier, ThemeLiveAuto.dropOffSeen(o), holding, edge, rate, pos);
            String at = " piece=" + round(from) + "-" + round(pieceEnd) + " song_end=" + round(songEnd) + " heard=" + round(edge)
                    + " rate=" + (Double.isNaN(rate) ? "-" : String.valueOf(round(rate))) + " playhead=" + round(pos);
            if (why == null) {
                if (!holding) {
                    log.line("theme-live vid=" + vid + " " + k.label + " sp331 hold first jump" + at);
                    k.holdAt = pos;
                    k.holdFeed = f;
                }
                k.holdOn = true;
                k.holdSaid = true;
                return true;
            }
            if (holding) log.line("theme-live vid=" + vid + " " + k.label + " sp331 hold released why=" + why + " held_s=" + round(pos - k.holdAt) + at);
            else if (!k.holdSaid) log.line("theme-live vid=" + vid + " " + k.label + " sp331 no hold why=" + why + at); // once
            if (holding) k.holdOn = false; // (review 2) another candidate song never ends this matcher hold
            k.holdSaid = true;
            return false;
        }

        /**
         * SP-28b early AUTO for a confirmed ending start lock (same shape as the opening
         * branch: tail window already gated by the caller, plus posLive + lockConfirmed).
         * Jump #1 is a PROVISIONAL SEEK at 10-15 s bounded to the matched song (never the
         * clip length, never past the episode end, min with a stored cap only when one
         * exists — today there is none for endings, so the song itself bounds it).
         * Jump #2 extends once to the confirmed song end (drop-off or EOF-confirm).
         * True when a range went to the sink.
         */
        private boolean autoFireEd(Kind k, ThemeLiveFeed f, ThemeLive.Out o, double pos) {
            // ZERO story cut: clean-song gate (openings' LOOSE_HI_NCC). A song fading in under
            // final-scene dialogue (0.35-0.62) or a weak tail BGM reprise never fires early;
            // it waits for VERIFIED's full-song edgeRef trim. Clean songs score ~0.75-0.95.
            if (o.wins == null || o.wins.length < 2
                    || o.firstWin < ThemeLive.LOOSE_HI_NCC
                    || o.wins[1] < ThemeLive.LOOSE_HI_NCC) return false;
            double safeStart = ThemeLiveAuto.safeStartS(o);
            if (!Double.isFinite(safeStart)) return false;
            double tailStart = Math.max(0, durSec - OneAheadPlanner.tailSec(durSec));
            if (!(safeStart >= tailStart)) return false; // start before the tail window: never the song
            double matched = ThemeLiveAuto.matchedEndS(o);
            if (!Double.isFinite(matched)) return false;
            boolean dropOff = ThemeLiveAuto.dropOffSeen(o);
            boolean eof = ThemeLiveAuto.eofConfirmed(o.heardS, durSec, o.lastWin);
            double effMatched = ThemeLiveAuto.hasStoredLen(k.storedLenS)
                    ? Math.min(matched, ThemeLiveAuto.storedEnd(safeStart, k.storedLenS)) : matched;
            if (k.jumps <= 0) {
                double target = ThemeLiveAuto.edEarlyEnd(safeStart, k.storedLenS, matched, dropOff, pos,
                        EARLY_PREFIX_LEAD_S);
                double bounded = Math.min(target, Math.min(effMatched, durSec));
                if (!Double.isFinite(bounded) || bounded <= k.deliveredEnd + 1.0) return false;
                if (deliverEarly(k, f, safeStart, bounded, pos, true, true)) {
                    log.line("sp28b ed-early jump at=" + round(safeStart) + " to=" + round(bounded)
                            + " heard=" + round(o.heardS));
                    return true;
                }
                return false;
            } else if (k.jumps == 1) {
                double target = ThemeLiveAuto.edFollowEnd(k.jumps, k.firstEnd, effMatched, dropOff, eof, pos);
                double bounded = Math.min(target, Math.min(effMatched, durSec));
                if (!Double.isFinite(bounded) || bounded <= k.deliveredEnd + 1.0) return false;
                if (deliverEarly(k, f, safeStart, bounded, pos, true, true)) {
                    log.line("sp28b ed-follow jump to=" + round(bounded) + " why=" + (dropOff ? "dropoff" : "eof"));
                    return true;
                }
                return false;
            }
            return false; // never a third jump in one ending
        }

        /** Same trim/sane/too-late guards as the trust path; records jump state on delivery. */
        private boolean deliverEarly(Kind k, ThemeLiveFeed f, double startS, double targetEnd, double pos,
                                     boolean countJump, boolean provisional) {
            String tag = "theme-live vid=" + vid + " " + k.label + " early";
            double[] te = OneAheadThemeMatcher.trimmed(Math.max(0.0, startS), Math.min(durSec, targetEnd));
            if (te == null) { log.line(tag + " dropped-after-trim"); return false; }
            if (!k.tail && actingOnPre && lineUpFrom > te[0]) te = new double[]{lineUpFrom, te[1]}; // SP-278 (review)
            if (!k.tail && actingOnPre) { // SP-359
                double end = copyEnd(te[1], false);
                targetEnd -= te[1] - end;
                te = new double[]{te[0], end};
            }
            if (!(te[1] > te[0])) { log.line(tag + " dropped-after-trim"); return false; }
            if (!k.tail && te[0] >= OneAheadThemeMatcher.HEAD_S) { log.line(tag + " beyond-head start=" + round(te[0])); return false; }
            if (k.tail) {
                double tailStart = Math.max(0, durSec - OneAheadPlanner.tailSec(durSec));
                if (!(te[0] >= tailStart)) { log.line(tag + " before-tail start=" + round(te[0]) + " tailStart=" + round(tailStart)); return false; }
            }
            if (!OneAheadShow.sane(new OneAheadShow.Seg(k.label, te[0], te[1]), durSec)) { log.line(tag + " insane edges=" + round(te[0]) + "-" + round(te[1])); return false; }
            if (pos >= te[1] - MIN_LEFT_S) { log.line(tag + " too-late edges=" + round(te[0]) + "-" + round(te[1])); return false; }
            log.line(tag + " store edges=" + round(te[0]) + "-" + round(te[1]) + " playhead=" + round(pos));
            k.provOpen = provisional;
            k.provFeed = provisional ? f : null;
            k.provInherited = false;
            k.provFromPre = provisional && k.own.containsKey(f);
            markProvisional(vid, k.label, provisional);
            double out0 = sp198Start(k, te[0]); // SP-198
            if (!provisional && !fileKey.isEmpty()) store(vid, k.label, fileKey, gen, out0, te[1]);
            sink.update(vid, k.label, out0, te[1], provisional, true);
            if (countJump) k.holdOn = false; // SP-331 (review): a jump went out, no hold is open any more
            if (provisional && !k.tail) { // SP-326
                k.sinkStartS = out0;
                if (countJump) k.earlyFromS = startS;
            }
            if (countJump) {
                if (k.jumps <= 0) k.firstEnd = targetEnd;
                k.jumps++;
            }
            k.deliveredEnd = targetEnd;
            return true;
        }

        @Override
        public void run() {
            try {
                try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
                besides = true; // SP-361
                // Fetch the head songs now, ungated: the fetch overlaps the governor window and the wait
                // for heard audio instead of starting only after both (the 68 s serial wait on the device).
                checkPreTrack(); // SP-145c (review): a head start already known to be another track is not taken over first
                for (Kind k : kinds) if (!k.tail && !stopped) ensureFeeds(k);
                while (!stopped) {
                    long now = System.currentTimeMillis();
                    if (playerGone(now)) { log.line("theme-live vid=" + vid + " stop why=player-gone"); break; }
                    // SP-28b: a tail run with an open provisional (or exactly one jump) continues
                    // past END_MARGIN_S down to MIN_LEFT_S so Jump #2 is not stranded at the margin.
                    boolean tailOpen = false;
                    for (Kind k : kinds) if (!k.done && k.tail && (k.provOpen || k.jumps == 1)) { tailOpen = true; break; }
                    if (durSec - posSec < (tailOpen ? MIN_LEFT_S : END_MARGIN_S)) { log.line("theme-live vid=" + vid + " stop why=near-end"); break; }
                    final boolean gateOpen = this.gateOpen; // one read a turn
                    // SP-145: while the gate is shut only the head-start feeds are matched (a pre-only round);
                    // the listener's round below is gated exactly as before.
                    final boolean preRound = !gateOpen && preOpen();
                    if (preRound && poll(posSec, now, true)) break;
                    if (gateOpen && poll(posSec, now)) break;
                    Thread.sleep(gateOpen || preRound ? nextWaitMs(System.currentTimeMillis()) : POLL_MS);
                }
            } catch (InterruptedException ignored) {
                // stopped
            } catch (Throwable bad) {
                log.line("theme-live vid=" + vid + " stop why=" + bad.getClass().getSimpleName());
            } finally {
                // SP-28b: an END_MARGIN/MIN_LEFT exit never strands or leaks a provisional seek.
                for (Kind k : kinds) if (k.provOpen) retractProvisional(k, "run-exit");
                stop();
                finished = true;
                synchronized (LOCK) {
                    if (incomplete()) tried.remove(vid + "|" + fileKey);
                    if (job == this) job = null; // a finished job graph is not pinned after Back
                }
            }
        }
    }

    static double round(double v) { return Math.round(v * 100.0) / 100.0; }

    // ---------------------------------------------------------------- the app's entry (bridge tick)

    private static final Object LOCK = new Object();
    private static Job job;
    private static String lastVid = "";
    private static int lastMalId, lastThemeEp;
    private static final Set<String> tried = new HashSet<String>();
    private static final Set<String> provKeys = new HashSet<String>();

    /** SP-355: the opening song verified whole in the running playback {start, end}, and whose it is. */
    private static double[] whole;
    private static String wholeVid = "", wholeFile = "";
    private static int wholeGen;

    static void noteWholeSong(String vid, String fileKey, int gen, double start, double end) {
        synchronized (LOCK) { wholeVid = vid; wholeFile = fileKey; wholeGen = gen; whole = new double[]{start, end}; }
    }

    /** SP-355: the opening song of this playback, verified whole (every window), or null. */
    public static double[] wholeSong(String vid, int gen) {
        synchronized (LOCK) { return whole != null && gen == wholeGen && wholeVid.equals(vid) ? whole.clone() : null; }
    }

    /** SP-355: of the {@link #held} ranges of one file, the opening verified whole {start, end}, or null (a shorter piece, another video or file). */
    static double[] wholeOf(String vid, double durSec, String uriPath, List<OneAheadShow.Seg> held) {
        synchronized (LOCK) {
            if (whole == null || held == null || !wholeVid.equals(vid)) return null;
            boolean file = false;
            for (int d = -1; d <= 1; d++) file |= wholeFile.equals(fileKey(durSec + d, uriPath)); // as held()
            if (!file) return null;
            for (OneAheadShow.Seg s : held) if (OP.equals(s.label) && s.end >= whole[1] - 0.05) return new double[]{whole[0], Math.max(whole[1], s.end)}; // SP-363: or on to the titles' end
            return null;
        }
    }

    /**
     * SP-355: the theme song of this episode is located and its end is expected within seconds: an opening the worker found
     * with ONE neighbour waits for it (TV 12-21 Band of Brothers S1E3: 9.4-102.8 from one neighbour was skipped 6 s before
     * the whole song, 8-134.9, was verified). At most {@link Job#SONG_WAIT_MS} per playback.
     */
    public static boolean songSoon(String vid) {
        Job j;
        synchronized (LOCK) { j = job; }
        return j != null && !j.finished && j.vid.equals(vid) && System.currentTimeMillis() < j.songDueMs;
    }

    static void markProvisional(String vid, String label, boolean provisional) {
        synchronized (LOCK) {
            if (provisional) provKeys.add(vid + "|" + label);
            else provKeys.remove(vid + "|" + label);
        }
    }

    // ---- SP-188: the first opening song is in the caches before the first picture ----

    /** SP-196 (review 2): the episode/item whose stream list is on screen, or that the player has opened since. */
    static volatile String sp196Cur = "";

    public static void sp196Mark(String vid) {
        sp196Cur = vid == null ? "" : vid;
    }

    public static void sp196Leave(String vid) {
        if (vid != null && vid.equals(sp196Cur)) sp196Cur = "";
    }

    public static boolean sp196Fresh(String vid) {
        return vid != null && !vid.isEmpty() && vid.equals(sp196Cur);
    }

    /** SP-188 test seam: null = the debug property decides. */
    static volatile Boolean sp188ForTest;
    /** Video ids a prewarm was started for in this process: one per id. */
    private static final Set<String> sp188Tried = new HashSet<String>();
    /** The video id the running prewarm works for; "" ends it at its next check (sp188Cancel, sp188Tick, a
     * prewarm call for another episode). */
    static volatile String sp188Vid = "";
    /** That id once the stage's tick has seen it playing: from then the prewarm yields to the player's gate. */
    static volatile String sp188PlayingVid = "";
    /** The running prewarm's thread and its start (under LOCK): interrupted when its episode is let go, so a
     * wait between two lookups ends at once. */
    private static Thread sp188Thread;
    static long sp188StartedAt;

    /** Under LOCK: lets the running prewarm go. */
    private static void sp188CancelLocked() {
        sp188Vid = "";
        sp188PlayingVid = "";
        Thread t = sp188Thread;
        sp188Thread = null;
        if (t != null) {
            try { t.interrupt(); } catch (Throwable ignored) { /* it ends at its next check */ }
        }
    }

    /** SP-188 (review 12-06): the viewer left this episode's player: its prewarm ends. Another episode's is not touched. */
    public static void sp188Cancel(String vid) {
        try {
            synchronized (LOCK) {
                if (vid != null && !vid.isEmpty() && vid.equals(sp188Vid)) sp188CancelLocked();
            }
        } catch (Throwable ignored) {
            // It ends by itself.
        }
    }

    /**
     * SP-188 (review 12-06), from onTick under LOCK. The prewarm's own episode plays: from now it yields to the
     * player's gate; its opening is already known: it ends. Another episode has been playing for more than 5 s
     * since the prewarm began (an old player's last tick right after the start does not count): it ends.
     */
    static void sp188Tick(String vid, boolean hasOp, long nowMs) {
        if (sp188Vid.isEmpty()) return;
        if (vid != null && vid.equals(sp188Vid)) {
            if (hasOp) sp188CancelLocked();
            else sp188PlayingVid = vid;
        } else if (nowMs - sp188StartedAt > 5_000L) {
            sp188CancelLocked();
        }
    }

    /** Pure: the prewarm pauses once its episode plays and the gate for head-first work is shut (buffering, a
     * seek, a shallow buffer). Before the first picture it never pauses: that time is its head start. */
    static boolean sp188ShouldPause(boolean playingThis, boolean headFirstOpen) {
        return playingThis && !headFirstOpen;
    }

    /** The guard's pause question of the prewarm for this episode. False on any problem. */
    static boolean sp188Yield(String vid) {
        try {
            if (vid == null || !vid.equals(sp188PlayingVid)) return false;
            return sp188ShouldPause(true, PlaybackGovernor.shared().mayRun(PlaybackGovernor.Kind.HEAD_FIRST));
        } catch (Throwable bad) {
            return false;
        }
    }

    /**
     * SP-188. TV 12-05/06, nine anime seen for the first time: the stage starts 1-3 s after the first picture and
     * its first song then costs 11-19 s (lookup 2, download 3.4-7.0, decode 4.1-9.7), so the skip is ready 20-35 s
     * after the first picture. The bridge knows the episode 8-9 s before the first picture. With this the lookup,
     * the download and the decode of the FIRST opening song of the ranking run from then, once per video id and
     * process, into the store's own caches only: no clip is kept, nothing is matched, nothing is shown. The stage
     * starts as before and finds the song in the core cache, or waits for this very download while it is still in
     * the air (SP-180). Off: debug system property debug.oneahead.sp188 = 0 (for a TV A/B).
     */
    public static boolean sp188On() {
        Boolean t = sp188ForTest;
        if (t != null) return t;
        try {
            Object v = Class.forName("android.os.SystemProperties").getMethod("get", String.class)
                    .invoke(null, "debug.oneahead.sp188");
            return !"0".equals(String.valueOf(v).trim());
        } catch (Throwable notAndroid) {
            return true;
        }
    }

    /** Null = prewarm now; else the reason word. Pure. */
    static String sp188Admit(boolean on, boolean hasStore, String vid, int malId, boolean kitsu, boolean tried,
            boolean stageRuns) {
        if (!on) return "off";
        if (!hasStore) return "no-store";
        if (vid == null || vid.isEmpty() || OneAheadThemes.episodeOf(vid) <= 0) return "no-episode";
        if (malId <= 0 && !kitsu) return "no-id";
        if (stageRuns) return "stage-running";
        return tried ? "tried" : null;
    }

    /**
     * The first song of the opening ranking for episode {@code ep}, fetched and decoded into the store's caches by
     * the same clip() call the stage makes. 1 = that song is in the caches now, 0 = the show lists no opening (or
     * the guard had already ended the work). {@code device} false = no network source (tests use the fetch seam).
     */
    static int sp188WarmFirst(OneAheadThemeStore store, String slug, List<OneAheadThemeStore.Entry> entries, int ep,
            PlaybackGuard guard, ByteBudget bb, boolean device) throws Exception {
        List<OneAheadThemeMatcher.Theme> themes = new ArrayList<OneAheadThemeMatcher.Theme>();
        for (OneAheadThemeStore.Entry e : entries) themes.add(e.theme());
        for (OneAheadThemeMatcher.Theme t : OneAheadThemeMatcher.rank(themes, ep, "OP")) {
            if (guard.isCancelled()) return 0;
            OneAheadThemeStore.Entry entry = OneAheadThemeStore.entryFor(t, entries);
            if (entry == null || entry.audio == null || entry.audio.isEmpty()) continue;
            long pace = OneAheadThemeStore.sp179ClipPace(OneAheadThemeStore.SP179_FAST_FETCH, OneAheadPlanner.PACE_INTERNAL_BPS);
            long per = OneAheadThemes.perPace(entry, pace);
            store.clip(slug, entry, device ? OneAheadAndroid.source(entry.audio, guard, bb, per) : null, bb, guard, false, pace);
            return 1;
        }
        return 0;
    }

    /** Called by the bridge the moment the episode's anime id is known (any thread). True = a prewarm thread started. */
    public static boolean sp188Prewarm(final File storeDir, final String vid, final int malId, final int themeEp) {
        try {
            final boolean kitsu = vid != null && !OneAheadThemes.kitsuOf(PlayingChecks.metaIdOf(vid), vid).isEmpty();
            String why;
            synchronized (LOCK) {
                // (review 12-06) a call for another episode ends the running prewarm whether or not a new one starts
                if (vid == null || !vid.equals(sp188Vid)) sp188CancelLocked();
                boolean stageRuns = job != null && vid != null && vid.equals(job.vid) && !job.stopped;
                why = sp188Admit(sp188On(), storeDir != null, vid, malId, kitsu,
                        vid != null && sp188Tried.contains(vid), stageRuns);
                if (why == null) {
                    if (sp188Tried.size() >= 64) sp188Tried.clear();
                    sp188Tried.add(vid);
                    sp188Vid = vid;
                    sp188PlayingVid = "";
                    sp188StartedAt = System.currentTimeMillis();
                }
            }
            if (why != null) return false;
            final long s0 = System.currentTimeMillis();
            appLog().line("theme-prewarm vid=" + vid + " start mal=" + malId + " ep=" + themeEp);
            Thread t = new Thread(new Runnable() {
                @Override public void run() {
                    String end = "done";
                    int songs = 0;
                    Loader ld = new Loader(storeDir, malId, themeEp);
                    try {
                        try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
                        songs = ld.sp188Prewarm(vid);
                    } catch (Throwable bad) {
                        end = "ended:" + bad.getClass().getSimpleName();
                    }
                    appLog().line("theme-prewarm vid=" + vid + " " + end + " songs=" + songs + " how=" + ld.sp188How
                            + " ms=" + (System.currentTimeMillis() - s0) + " lookup_ms=" + ld.sp188LookupMs
                            + " fetch_ms=" + ld.sp188FetchMs + " decode_ms=" + ld.sp188DecodeMs);
                    synchronized (LOCK) { // the work is over: nothing left to cancel or to yield
                        if (sp188Thread == Thread.currentThread()) sp188Thread = null;
                        if (vid.equals(sp188Vid)) { sp188Vid = ""; sp188PlayingVid = ""; }
                    }
                }
            }, "theme-prewarm");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            synchronized (LOCK) {
                if (!vid.equals(sp188Vid)) return false; // (review 2) cancelled, or superseded, before it began
                sp188Thread = t;
            }
            t.start();
            return true;
        } catch (Throwable bad) {
            return false;
        }
    }

    // ---- SP-197: first sight of a show: the head-start reader uses the track last played on any anime ----

    /** SP-197: the played-language store's key for "any anime" (beside the per-show keys). */
    static final String SP197_ANY = "anime.any";
    /** SP-197: the normalized language last confirmed under that key in this process. */
    private static volatile String sp197Saved = "";
    private static volatile Thread sp197Thread;

    static void sp197ResetForTest() {
        sp197Saved = "";
        sp197Thread = null;
    }

    static Thread sp197LastThreadForTest() {
        return sp197Thread;
    }

    static void sp197AwaitForTest() throws InterruptedException {
        Thread t = sp197Thread;
        if (t != null) t.join(3000L);
    }

    /** SP-197 (review 2): true when the stage job runs on an anime (not a non-anime show admitted by a stored clip). */
    static boolean sp197IsAnime(int malId, String vid) {
        return malId > 0 || (vid != null && !OneAheadThemes.kitsuOf(PlayingChecks.metaIdOf(vid), vid).isEmpty());
    }

    /**
     * SP-197 (TV ZVt1): true when the playing file has only ONE audio track, so the viewer/player had no language
     * choice. Uses the player's track count when known (> 0), otherwise the head-start reader's container count.
     */
    static boolean sp197SoleTrack(int playerTracks, ThemeLivePrelisten.Window pre) {
        return playerTracks == 1 || (playerTracks <= 0 && pre != null && pre.readTotal() == 1);
    }

    static void sp197Remember(final File storeDir, final String lang) {
        sp197Remember(storeDir, lang, false);
    }

    /**
     * SP-197: remembers the audio language the player is playing on this anime as the one last played on any
     * anime. ThemeLivePrelisten reads it when a show has no played language of its own (the first episode ever
     * played of a show), where it used to give up ('no-played-track', 28 of 30 TV rows on 12-06). Written once
     * per language and process, off the calling thread. Only for a job on an anime (review 2: non-anime stored-clip
     * jobs and undetermined tags like 'und' must not land here). When {@code soleTrack} is true (TV ZVt1: a 1-track
     * English dub like Dragon Ball S1E2), fills an empty store on first install only and never overwrites an existing
     * language ('jpn'). Never throws.
     */
    static void sp197Remember(final File storeDir, final String lang, final boolean soleTrack) {
        try {
            final String norm = ThemeLivePrelisten.normLang(lang);
            if (storeDir == null || norm.isEmpty() || norm.equals(sp197Saved)) return;
            if (soleTrack && !sp197Saved.isEmpty()) return;
            if (!soleTrack) sp197Saved = norm;
            Thread t = new Thread(new Runnable() {
                @Override
                public void run() {
                    String kept = ThemeLivePrelisten.sp197Write(storeDir, SP197_ANY, norm, 0, soleTrack);
                    if (soleTrack && !kept.isEmpty() && sp197Saved.isEmpty()) sp197Saved = kept;
                }
            }, "sp197-lang");
            t.setDaemon(true);
            sp197Thread = t;
            t.start();
        } catch (Throwable ignored) {
            // optional
        }
    }

    /** Last resolved {malId, themeEp} for this video id in the listening stage, or null. */
    public static int[] themeIdsFor(String vid) {
        if (vid == null || vid.isEmpty()) return null;
        synchronized (LOCK) {
            if (!vid.equals(lastVid) || lastMalId <= 0) return null;
            return new int[]{lastMalId, lastThemeEp > 0 ? lastThemeEp : OneAheadThemes.episodeOf(vid)};
        }
    }
    /**
     * SP-276b: the background job's "two copies of the ending song near the end" verdict is binding for the file. It
     * closes the ending side as a credits range does (In.hasCredits: the tail kind finishes "has-credits" before the
     * ahead read and the live matcher run), so neither delivers or stores an automatic credits skip after it.
     */
    static void foldJobVerdict(In in, String fk) {
        if (in.hasCredits || !OneAheadThemes.endingHeld(in.storeDir, in.vid, in.durSec)) return;
        in.hasCredits = true;
        if (shouldLogSkip(in.vid, fk, "job-two-copies")) appLog().line("theme-live vid=" + in.vid + " credits closed why=job-two-copies");
    }

    /** vid|fileKey|why already logged as a skip: one line per episode and file, never one per tick. */
    private static final java.util.LinkedHashSet<String> skipLogged = new java.util.LinkedHashSet<String>();

    /** True the first time this (vid, file, reason) is refused: the caller logs one skip line then. */
    static boolean shouldLogSkip(String vid, String fileKey, String why) {
        synchronized (LOCK) {
            boolean fresh = skipLogged.add(vid + "|" + (fileKey == null ? "" : fileKey) + "|" + why);
            while (skipLogged.size() > 128) skipLogged.remove(skipLogged.iterator().next());
            return fresh;
        }
    }

    /** Warm-build attempts per playing file (vid|fileKey): dedupes the off-thread stored-clip build. */
    private static final Set<String> warmTried = new HashSet<>();
    /** Last HeapGate-deferred warm attempt: heap retries wait out a cooldown, governor retries next tick. */
    private static volatile long lastWarmDeferMs;
    /** Heap-deferred warm attempts retry after this (a fits() miss runs System.gc()). */
    private static final long WARM_HEAP_RETRY_MS = 30_000L;

    /**
     * Enqueues one off-thread validated stored-clip build for a non-anime episode the
     * cheap gates already passed but the cache does not exist yet. Called with LOCK
     * held: the dedup is O(1) (set add + field peeks). No heap peek here (a fits() miss
     * runs System.gc() and must never run on the UI thread under the stage lock): the
     * heap peek runs first inside the warm thread, which unpoisons and defers on a miss.
     * A latched pause/heap abort mid-build unpoisons the key in the warm finally (heap
     * trips also set the deferral); genuine failures stay tried. True when a build was
     * started. Never throws.
     */
    static boolean maybeWarmStoredClip(In in, String fk) {
        String key = null;
        try {
            if (in == null || in.storeDir == null || in.vid == null || in.vid.isEmpty()) return false;
            if (in.hasOp) return false; // credits-only episodes never use the stored opening
            if (!in.governorOpen) return false; // deferred, retried next tick: never poisoned
            if (System.currentTimeMillis() - lastWarmDeferMs < WARM_HEAP_RETRY_MS) return false;
            key = in.vid + "|" + (fk == null ? "" : fk);
            synchronized (LOCK) {
                if (warmTried.contains(key)) return false;
                if (warmTried.size() >= 256) warmTried.clear();
                warmTried.add(key);
            }
            final File storeDir = in.storeDir;
            final String vid = in.vid;
            final String fkey = key;
            Thread t = new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
                        if (!HeapGate.fits(HeapGate.DETECT_BYTES)) {
                            OneAheadStoredClip.noteHeapAbort();
                            return;
                        }
                        PlaybackGuard guard = new PlaybackGuard() {
                            @Override public boolean shouldPause() {
                                return !PlaybackGovernor.shared().mayRun(PlaybackGovernor.Kind.HEAD_FIRST);
                            }
                            @Override public boolean isCancelled() {
                                return !PlaybackGovernor.shared().mayRun(PlaybackGovernor.Kind.HEAD_FIRST);
                            }
                        };
                        OneAheadStoredClip.load(storeDir, vid, guard);
                    } catch (Throwable ignored) {
                        // The cache is optional.
                    } finally {
                        boolean abort = false, heap = false;
                        try { abort = OneAheadStoredClip.aborted(); heap = OneAheadStoredClip.heapAborted(); }
                        catch (Throwable ignored) { }
                        if (abort) {
                            synchronized (LOCK) { warmTried.remove(fkey); }
                            if (heap) lastWarmDeferMs = System.currentTimeMillis();
                        }
                        try { OneAheadStoredClip.clearAbort(); } catch (Throwable ignored) { }
                    }
                }
            }, "stored-clip-warm");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
            return true;
        } catch (Throwable bad) {
            if (key != null) {
                synchronized (LOCK) { try { warmTried.remove(key); } catch (Throwable ignored) { } }
            }
            return false;
        }
    }

    static String skipLogLine(String vid, String why) {
        return "theme-live vid=" + vid + " skip why=" + why;
    }
    /** vid|label|fileKey to {start, end, generation last shown, time last handed to the sink (ms)}. */
    private static final Map<String, double[]> results = new LinkedHashMap<String, double[]>();

    static Logger appLog() {
        return new Logger() {
            @Override public void line(String msg) {
                try { android.util.Log.i("OneAhead", msg); } catch (Throwable ignored) { /* PC tests have no Log */ }
            }
        };
    }

    /** VLC-3: the bridge's poll saw a player that reports no length yet ({@code engine}: its class name). */
    public static void noteNoLength(String vid, String engine) {
        synchronized (LOCK) {
            Job j = job;
            if (j == null || engine == null || vid == null || vid.isEmpty() || !vid.equals(j.vid)) return;
            j.noLengthPlayer = engine.substring(engine.lastIndexOf('.') + 1);
            j.noLengthMs = System.currentTimeMillis();
        }
    }

    /**
     * Called by the bridge about every 2 s on the main thread: cheap. Shows a result of this file again after a
     * media reset, ends the run of another file, and starts at most one run per video id and process.
     */
    public static void onTick(In in, Sink sink) {
        try {
            if (in == null || in.vid == null) return;
            in.governorOpen = PlaybackGovernor.shared().mayRun(PlaybackGovernor.Kind.HEAD_FIRST); // buffering, seek, first 5 s
            try { in.detectorOpen = PlaybackGovernor.shared().mayRun(PlaybackGovernor.Kind.DETECTOR); }
            catch (Throwable ignored) { in.detectorOpen = true; }
            final String fk = in.fileKey == null ? "" : in.fileKey;
            final boolean cr3 = in.hasCredits && OneAheadThemes.cr3Short(in.heldCreditsS, OneAheadThemes.CR3_TV_ED_S);
            if (cr3) in.hasCredits = false; // CR-3: short detector credits do not close the ending side
            foldJobVerdict(in, fk); // SP-276b
            synchronized (LOCK) {
                sp188Tick(in.vid, in.hasOp, System.currentTimeMillis()); // SP-188 (review 12-06)
                long now = System.currentTimeMillis();
                for (String label : new String[]{OP, CREDITS}) {
                    double[] r = results.get(in.vid + "|" + label + "|" + fk); // this file's result only
                    if (r == null || (label.equals(OP) ? in.hasOp : in.hasCredits)) continue;
                    boolean dropped = now - (long) r[3] > REDELIVER_MS && in.posSec < r[1] - MIN_LEFT_S;
                    if ((int) r[2] == in.gen && !dropped) continue; // once per media generation, again when the bridge lost it
                    r[2] = in.gen;
                    r[3] = now;
                    sink.range(in.vid, label, r[0], r[1]);
                }
                if (results.containsKey(in.vid + "|" + CREDITS + "|" + fk)) in.hasCredits = true;
                if (results.containsKey(in.vid + "|" + OP + "|" + fk)) in.hasOp = true;
                if (in.hasOp) ThemeLivePrelisten.stop(in.vid, "has-op"); // SP-145: another source has the opening
                ThemeLivePrelisten.notePlayerLang(in.vid, in.url, in.audioLang); // SP-347: the head start reads what the player plays
                if (job != null && job.finished()) {
                    // A run that never heard audio (the listener had not re-identified this episode yet)
                    // must not burn the one run per file: the next tick starts it again.
                    if (job.starved()) tried.remove(job.vid + "|" + job.fileKey);
                    else if (job.incomplete()) tried.remove(job.vid + "|" + job.fileKey);
                    job = null;
                }
                if (job != null) {
                    if (job.vid.equals(in.vid) && job.fileKey.equals(fk)) {
                        job.tick(in.posSec, System.currentTimeMillis());
                        job.gateOpen = in.governorOpen;
                        job.shortCreditsS = cr3 ? in.heldCreditsS : 0;
                        job.state(in.hasOp, in.hasCredits, in.workerActive, in.detectorOpen, in.audioLang, in.audioChannels);
                        if (job.anime) sp197Remember(in.storeDir, in.audioLang, sp197SoleTrack(in.audioTracks, job.pre)); // SP-197 (review 2)
                        return;
                    }
                    if (job.incomplete()) tried.remove(job.vid + "|" + job.fileKey);
                    if (job.vid.equals(in.vid)) job.waitOver(true, System.currentTimeMillis()); // VLC-3: its length came
                    job.stop();
                    job = null;
                }
                if (tried.contains(in.vid + "|" + fk)) return;
                // The intro-skip lookup's chosen MAL id (its cache only; no search here):
                // it lands about a second after the episode opens, and a refusal below
                // never enters `tried`, so the next tick re-checks and admits then.
                if (in.storeDir != null) OneAheadThemes.setThemeIdDir(new File(in.storeDir, "themes"));
                int[] themeIds = OneAheadThemes.themeIdsOf(PlayingChecks.metaIdOf(in.vid), in.vid);
                if (in.malId <= 0) in.malId = themeIds == null || themeIds.length < 1 ? 0 : themeIds[0];
                if (in.themeEp <= 0) in.themeEp = themeIds == null || themeIds.length < 2 ? 0 : themeIds[1];
                if (in.malId > 0) {
                    lastVid = in.vid;
                    lastMalId = in.malId;
                    lastThemeEp = in.themeEp > 0 ? in.themeEp : OneAheadThemes.episodeOf(in.vid);
                }
                if (in.malId <= 0) {
                    try {
                        in.awaitingId = app.tikkamasalla.stremio.introskip.IntroSkipBridge.themeAnimeKnown(PlayingChecks.metaIdOf(in.vid));
                    } catch (Throwable ignored) {
                        in.awaitingId = false;
                    }
                }
                String why = admit(in);
                if (why != null) {
                    if (shouldLogSkip(in.vid, fk, why)) appLog().line(skipLogLine(in.vid, why));
                    // No validated stored clip yet: build it off-thread so the next tick admits.
                    if ("not-anime".equals(why)) maybeWarmStoredClip(in, fk);
                    // SP-145: a refusal that will not change ends the head-start reader of this video.
                    if (!"governor".equals(why) && !"no-duration".equals(why) && !"no-anime-id-yet".equals(why)) {
                        ThemeLivePrelisten.stop(in.vid, "skip-" + why);
                    }
                    return;
                }
                tried.add(in.vid + "|" + fk);
                final String vid = in.vid;
                final int gen = in.gen;
                Sink keep = new Sink() {
                    @Override public void range(String v, String label, double start, double end) {
                        store(v, label, fk, gen, start, end);
                        sink.range(v, label, start, end);
                    }
                    @Override public void update(String v, String label, double start, double end, boolean provisional, boolean allowSeek) {
                        if (!Double.isFinite(start) || !Double.isFinite(end)) unstore(v, label, fk);
                        else if (!provisional) store(v, label, fk, gen, start, end);
                        sink.update(v, label, start, end, provisional, allowSeek);
                    }
                };
                Job j = new Job(vid, in.durSec, !in.hasOp, !in.hasCredits, new Loader(in.storeDir, in.malId, in.themeEp), new LiveHeard(vid),
                        keep, appLog());
                j.fileKey = fk;
                j.gen = gen;
                j.streamKey = in.streamKey == null ? "" : in.streamKey;
                j.memDir = in.storeDir; // SP-138
                j.playUrl = in.url == null ? "" : in.url; // SP-354
                j.anime = sp197IsAnime(in.malId, vid); // SP-197
                j.gateOpen = in.governorOpen; // SP-145: a job may now start while the gate is shut
                ThemeLivePrelisten.Window pw = in.hasOp ? null : ThemeLivePrelisten.windowFor(vid, in.url);
                if (pw != null && (pw.discarded() || (pw.stopped() && pw.edgeS() <= 0))) pw = null; // given up, or ended with nothing
                if (pw != null) {
                    pw.adopt();
                    j.pre = pw;
                    appLog().line("theme-live vid=" + vid + " prelisten adopted sound=" + round(pw.edgeS())
                            + " gate=" + in.governorOpen);
                }
                j.tick(in.posSec, System.currentTimeMillis());
                j.shortCreditsS = cr3 ? in.heldCreditsS : 0;
                j.state(in.hasOp, in.hasCredits, in.workerActive, in.detectorOpen, in.audioLang, in.audioChannels);
                if (j.anime) sp197Remember(in.storeDir, in.audioLang, sp197SoleTrack(in.audioTracks, j.pre)); // SP-197
                try {
                    if (in.url != null && !in.url.isEmpty() && OneAheadGate.isDirectHttp(in.url)) {
                        j.setAhead(new AheadReader(in.storeDir, in.url, vid, in.durSec, j, appLog(), in.audioLang, in.audioChannels));
                    }
                } catch (Throwable ignored) { }
                appLog().line("theme-live vid=" + vid + " start op=" + !in.hasOp + " credits=" + !in.hasCredits);
                Thread t = new Thread(j, "theme-live");
                t.setDaemon(true);
                t.setPriority(Thread.MIN_PRIORITY);
                job = j;
                t.start();
            }
        } catch (Throwable ignored) {
            // The stage is optional.
        }
    }

    /** CR-3: the endings VERIFIED WHOLE in this process (as many as {@code results} keeps): only those replace credits the bridge holds. */
    private static final java.util.LinkedHashSet<String> wholeEndings = new java.util.LinkedHashSet<String>();

    public static boolean isWholeEnding(String vid, double start, double end) {
        synchronized (LOCK) { return wholeEndings.contains(vid + "|" + start + "|" + end); }
    }

    /** Keeps a verified range for this file (vid, label, file key) for the process; shown at generation gen. */
    static void store(String vid, String label, String fileKey, int gen, double start, double end) {
        synchronized (LOCK) {
            results.put(vid + "|" + label + "|" + fileKey, new double[]{start, end, gen, System.currentTimeMillis()});
            while (results.size() > 24) results.remove(results.keySet().iterator().next());
        }
    }

    /** VIMU-1: the ranges kept for this file (verified ones only, see the callers of store), its length to 1 s. */
    static List<OneAheadShow.Seg> held(String vid, double durSec, String uriPath) {
        List<OneAheadShow.Seg> out = new ArrayList<>();
        synchronized (LOCK) {
            for (String label : new String[]{"OP", CREDITS}) {
                double[] r = null;
                for (int d = -1; r == null && d <= 1; d++) r = results.get(vid + "|" + label + "|" + fileKey(durSec + d, uriPath));
                if (r != null) out.add(new OneAheadShow.Seg(label, r[0], r[1], OneAheadResult.THEME));
            }
        }
        return out;
    }

    static void unstore(String vid, String label, String fileKey) {
        synchronized (LOCK) { results.remove(vid + "|" + label + "|" + fileKey); }
    }

    /**
     * SP-120, the waiting rule of the deferred prepared-cache write (pure, tested on the PC). Writes items
     * 0..n-1 in order once {@code settled} says this type is done for the episode, or after maxWaitMs;
     * waits out a pause of up to maxPauseMs before each write; stops for good the moment {@code gone} is
     * true (the viewer left: checked in every poll and before every write). Returns how many writes ran.
     */
    static int cacheWhenSettled(java.util.function.BooleanSupplier gone, java.util.function.BooleanSupplier settled,
                                java.util.function.BooleanSupplier paused, int n, java.util.function.IntConsumer write,
                                long maxWaitMs, long maxPauseMs, long pollMs) throws InterruptedException {
        long t0 = System.currentTimeMillis();
        while (System.currentTimeMillis() - t0 < maxWaitMs) {
            if (gone.getAsBoolean()) return 0;
            if (settled.getAsBoolean()) break;
            Thread.sleep(pollMs);
        }
        int wrote = 0;
        for (int i = 0; i < n; i++) {
            long p0 = System.currentTimeMillis();
            while (paused.getAsBoolean()) {
                if (gone.getAsBoolean() || System.currentTimeMillis() - p0 > maxPauseMs) return wrote;
                Thread.sleep(pollMs);
            }
            if (gone.getAsBoolean()) return wrote;
            write.accept(i);
            wrote++;
        }
        return wrote;
    }

    /** The listener's windows of this file as the feed's source (re-read each poll: the target can change). */
    private static final class LiveHeard implements Heard {
        final String vid;

        LiveHeard(String vid) { this.vid = vid; }

        @Override
        public ThemeLiveFeed.Source source(final boolean tail) {
            final app.tikkamasalla.stremio.liveear.LiveEarWindows w = app.tikkamasalla.stremio.liveear.LiveEar.heardWindows(vid);
            if (w == null) return null;
            return new ThemeLiveFeed.Source() {
                @Override public List<double[]> spans() { return tail ? w.tailSpans() : w.headSpans(); }
                @Override public int read(double fromSec, float[] dst, int len) { return w.copyRaw(tail, fromSec, dst, len); }
            };
        }
    }

    /** SP-145: this episode's opening songs through the stage's own loader (its cache first), for the pre-matcher. */
    static List<ThemeLive.Clip> headClips(File storeDir, String vid, ThemeLivePrelisten.Window w) {
        int[] ids = OneAheadThemes.themeIdsOf(PlayingChecks.metaIdOf(vid), vid);
        int mal = ids == null || ids.length < 1 ? 0 : ids[0], ep = ids == null || ids.length < 2 ? 0 : ids[1];
        Loader l = new Loader(storeDir, mal, ep);
        l.preFor = w;
        return l.load(vid, true);
    }

    /** Show lookup, song fetch and decode through the theme store the next-episode backup uses (same cache). */
    private static final class Loader implements StreamClips {
        final File storeDir;
        /** MAL entry point admitted with (0 with a Kitsu id); themeEp = episode in that entry (0 = video id's). */
        final int malId, themeEp;

        /** SP-145: this loader works for the head-start pre-matcher of that window (no job exists yet); null = for a job. */
        volatile ThemeLivePrelisten.Window preFor;

        Loader(File storeDir, int malId, int themeEp) {
            this.storeDir = storeDir; this.malId = malId; this.themeEp = themeEp;
        }

        /** SP-188: how the last prewarm of this loader ended (log only). */
        volatile String sp188How = "-";
        volatile long sp188LookupMs = -1, sp188FetchMs = -1, sp188DecodeMs = -1;

        /**
         * SP-188: the show lookup and the first opening song's download + decode, into the caches only. Before
         * the first picture it does not wait for the player's gate (that time is its head start, as SP-145's
         * loads); once its episode plays it pauses while the gate for head-first work is shut. It ends when its
         * episode is let go (sp188Cancel, sp188Tick, a prewarm call for another episode).
         */
        int sp188Prewarm(final String vid) throws Exception {
            if (storeDir == null || !HeapGate.fits(HeapGate.DETECT_BYTES)) { sp188How = "low-heap"; return 0; }
            final PlaybackGuard guard = new PlaybackGuard() {
                @Override public boolean shouldPause() { return sp188Yield(vid); } // (review 12-06) once its episode plays
                @Override public boolean isCancelled() { return !vid.equals(sp188Vid); }
            };
            final long s0 = System.currentTimeMillis();
            ByteBudget bb = new ByteBudget(OneAheadThemeStore.SONG_CAP); // (review 12-06) one song, not the stage's whole load
            OneAheadThemeStore store = new OneAheadThemeStore(new File(storeDir, "themes"));
            String kitsu = OneAheadThemes.kitsuOf(PlayingChecks.metaIdOf(vid), vid);
            if (kitsu.isEmpty() && malId <= 0) { sp188How = "no-id"; return 0; }
            String slug = kitsu.isEmpty() ? store.resolveShowFromMal(malId, guard, bb) : store.resolveShow(kitsu, guard, bb);
            if (slug.isEmpty()) { sp188How = "no-show"; return 0; }
            OneAheadThemeStore.Show show = store.show(slug, guard, bb);
            sp188LookupMs = System.currentTimeMillis() - s0;
            int ep = themeEp > 0 ? themeEp : OneAheadThemes.episodeOf(vid);
            int n = sp188WarmFirst(store, slug, show.themes, ep, guard, bb, true);
            sp188How = n > 0 ? store.lastClipHow : "no-opening";
            sp188FetchMs = store.lastFetchMs;
            sp188DecodeMs = store.lastDecodeMs;
            return n;
        }

        @Override
        public List<ThemeLive.Clip> load(final String vid, boolean intro) {
            final List<ThemeLive.Clip> out = new ArrayList<ThemeLive.Clip>();
            List<Object[]> later = new ArrayList<Object[]>();
            stream(vid, intro, new ClipSink() {
                @Override public boolean onClip(ThemeLive.Clip clip) {
                    if (clip != null) out.add(clip);
                    return true;
                }
            }, later);
            // The synchronous caller has its clips in hand: write the prepared cache now, as before SP-120.
            if (preFor != null) return out; // SP-145: not the pre-matcher; the job's own load writes it
            for (Object[] e : later) {
                synchronized (LOCK) { if (job == null || !job.vid.equals(vid) || job.stopped) break; }
                writePrepared(vid, intro, e, 0L);
            }
            return out;
        }

        /** How long the deferred prepared-cache write waits for the opening to settle before it writes anyway. */
        static final long CACHE_LATER_MAX_MS = 600_000L;
        /** How long it waits out a governor pause (buffering, seek) before giving up for this episode. */
        static final long CACHE_PAUSE_MAX_MS = 120_000L;

        /** One prepared-cache (.tfp) write for a delivered clip: e = {store, slug, entry, clip}. Best effort. */
        private static void writePrepared(final String vid, boolean intro, Object[] e, long waitedMs) {
            try {
                OneAheadThemeStore store = (OneAheadThemeStore) e[0];
                ThemeLive.Clip c = (ThemeLive.Clip) e[3];
                long t0 = System.currentTimeMillis();
                boolean prepared = c.fullyPrepared();
                // Asked before each prep step and before the write: a viewer who left stops the work there.
                boolean wrote = store.cacheClip((String) e[1], (OneAheadThemeStore.Entry) e[2], c,
                        new java.util.function.BooleanSupplier() {
                            @Override public boolean getAsBoolean() {
                                synchronized (LOCK) { return job == null || !job.vid.equals(vid) || job.stopped; }
                            }
                        });
                appLog().line("theme-live vid=" + vid + " " + (intro ? OP : CREDITS) + " clip cache song=" + c.id
                        + " ms=" + (System.currentTimeMillis() - t0) + " waited_ms=" + waitedMs
                        + " prep=" + (prepared ? "done-before" : "here") + " wrote=" + (wrote ? "yes" : "no"));
            } catch (Throwable ignored) {
                // the cache is optional
            }
        }

        /**
         * SP-120: the prepared cache needs both speeds' full-core preps (two 2^20 transforms: about 36 s on
         * the TV beside the neighbour search). It used to run right after the download, on this thread, holding
         * the clip's only lock while the matcher waited for its first step. Now it runs once this type is
         * settled for the episode (the sink refuses further clips), or after CACHE_LATER_MAX_MS, never during a
         * governor pause, and not at all once the viewer left: the decoded core is already on disk, so the
         * next episode needs no download or decode either way.
         */
        private void cacheLater(final String vid, final boolean intro, final ClipSink sink, final List<Object[]> later) {
            if (later.isEmpty()) return;
            try {
                final long t0 = System.currentTimeMillis();
                cacheWhenSettled(
                        new java.util.function.BooleanSupplier() {
                            @Override public boolean getAsBoolean() {
                                synchronized (LOCK) { return job == null || !job.vid.equals(vid) || job.stopped; }
                            }
                        },
                        new java.util.function.BooleanSupplier() {
                            @Override public boolean getAsBoolean() { return !sink.onClip(null); }
                        },
                        new java.util.function.BooleanSupplier() {
                            @Override public boolean getAsBoolean() {
                                return !PlaybackGovernor.shared().mayRun(PlaybackGovernor.Kind.HEAD_FIRST);
                            }
                        },
                        later.size(),
                        new java.util.function.IntConsumer() {
                            @Override public void accept(int i) {
                                writePrepared(vid, intro, later.get(i), System.currentTimeMillis() - t0);
                            }
                        },
                        CACHE_LATER_MAX_MS, CACHE_PAUSE_MAX_MS, POLL_MS);
            } catch (InterruptedException stop) {
                Thread.currentThread().interrupt();
            } catch (Throwable ignored) {
                // the cache is optional
            }
        }

        /** Pure-Java local ED lookup: ids.json + manifest + cached .tfp/.f32, no network. */
        List<ThemeLive.Clip> loadStored(String vid, boolean intro) {
            List<ThemeLive.Clip> out = new ArrayList<ThemeLive.Clip>();
            try {
                if (storeDir == null || intro) return out;
                File themesDir = new File(storeDir, "themes");
                String kitsu = OneAheadThemes.kitsuOf(PlayingChecks.metaIdOf(vid), vid);
                String slug = "";
                if (!kitsu.isEmpty()) slug = cachedSlug(themesDir, "kitsu:" + kitsu);
                if (slug.isEmpty() && malId > 0) slug = cachedSlug(themesDir, "mal:" + malId);
                if (slug.isEmpty()) return out;
                File mf = new File(themesDir, slug + ".manifest.json");
                if (!mf.isFile()) return out;
                String s = new String(java.nio.file.Files.readAllBytes(mf.toPath()), "UTF-8");
                int tKey = s.indexOf("\"themes\""), a0 = tKey < 0 ? -1 : s.indexOf('[', tKey);
                int a1 = a0 < 0 ? -1 : s.lastIndexOf(']');
                if (a0 < 0 || a1 <= a0) return out;
                List<OneAheadThemeStore.Entry> entries = new ArrayList<OneAheadThemeStore.Entry>();
                List<OneAheadThemeMatcher.Theme> themes = new ArrayList<OneAheadThemeMatcher.Theme>();
                for (int i = a0 + 1; ; ) {
                    int o0 = s.indexOf('{', i), o1 = o0 < 0 ? -1 : s.indexOf('}', o0);
                    if (o0 < 0 || o1 < 0 || o1 > a1) break;
                    String obj = s.substring(o0, o1 + 1);
                    String type = jsonVal(obj, "type"), eslug = jsonVal(obj, "slug"), audio = jsonVal(obj, "audio");
                    String eps = jsonVal(obj, "episodes");
                    int seq = jsonInt(obj, "sequence", Integer.MIN_VALUE);
                    OneAheadThemeStore.Entry e = new OneAheadThemeStore.Entry(
                            type == null ? "" : type, seq == Integer.MIN_VALUE ? null : Integer.valueOf(seq),
                            eslug == null ? "" : eslug, eps, audio == null ? "" : audio);
                    entries.add(e);
                    themes.add(e.theme());
                    i = o1 + 1;
                }
                int ep = themeEp > 0 ? themeEp : OneAheadThemes.episodeOf(vid);
                java.util.Set<String> heard = new java.util.HashSet<String>();
                for (OneAheadThemeMatcher.Theme t : OneAheadThemeMatcher.rank(themes, ep, "ED")) {
                    if (out.size() >= MAX_LIVE_CANDS) break;
                    OneAheadThemeStore.Entry entry = OneAheadThemeStore.entryFor(t, entries);
                    if (entry == null || !heard.add(entry.audio)) continue;
                    try {
                        ThemeLive.Clip c = OneAheadThemes.cachedClip(themesDir, slug, entry);
                        if (c == null) {
                            OneAheadThemeStore.Core core = OneAheadThemes.cachedCore(themesDir, slug, entry);
                            if (core != null) c = ThemeLive.Clip.lazy(slug + "-" + entry.slug, core.pcm, core.lead, core.trail);
                        }
                        if (c != null) out.add(c);
                    } catch (Throwable ignored) { }
                }
            } catch (Throwable ignored) { }
            return out;
        }

        private static String jsonVal(String s, String key) {
            if (s == null) return null;
            int k = s.indexOf("\"" + key + "\"");
            if (k < 0) return null;
            int c = s.indexOf(':', k + key.length() + 2);
            if (c < 0) return null;
            int i = c + 1;
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
            if (i >= s.length() || s.charAt(i) != '"') {
                int j = i;
                while (j < s.length() && s.charAt(j) != ',' && s.charAt(j) != '}') j++;
                String v = s.substring(i, j).trim();
                return v.isEmpty() ? null : v;
            }
            StringBuilder sb = new StringBuilder();
            for (i = i + 1; i < s.length(); i++) {
                char ch = s.charAt(i);
                if (ch == '\\' && i + 1 < s.length()) { sb.append(s.charAt(i + 1)); i++; }
                else if (ch == '"') return sb.toString();
                else sb.append(ch);
            }
            return null;
        }

        private static int jsonInt(String s, String key, int def) {
            String v = jsonVal(s, key);
            if (v == null) return def;
            try { return Integer.parseInt(v.trim()); } catch (RuntimeException bad) { return def; }
        }

        private static String cachedSlug(File themesDir, String key) {
            try {
                File f = new File(themesDir, "ids.json");
                if (!f.isFile()) return "";
                String s = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
                int k = s.indexOf("\"" + key + "\""), b0 = k < 0 ? -1 : s.indexOf('{', k);
                int b1 = b0 < 0 ? -1 : s.indexOf('}', b0);
                String slug = b1 < 0 ? null : jsonVal(s.substring(b0, b1 + 1), "slug");
                return slug == null ? "" : slug;
            } catch (Throwable bad) { return ""; }
        }

        @Override
        public void start(final String vid, final boolean intro, final ClipSink sink, final Runnable onDone) {
            Thread t = new Thread(new Runnable() {
                @Override public void run() {
                    final List<Object[]> later = new ArrayList<Object[]>();
                    try {
                        try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
                        stream(vid, intro, sink, later);
                    } finally {
                        onDone.run();
                    }
                    cacheLater(vid, intro, sink, later);
                }
            }, "theme-live-load");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        }

        /** Delivers the songs one by one; every network or core-cache clip is added to {@code later} for the prepared-cache write. */
        private void stream(final String vid, boolean intro, final ClipSink sink, List<Object[]> later) {
            final long s0 = System.currentTimeMillis();
            try {
                if (storeDir == null || !HeapGate.fits(HeapGate.DETECT_BYTES)) return;
                final PlaybackGuard guard = new PlaybackGuard() {
                    @Override public boolean shouldPause() {
                        if (preFor != null) return false; // SP-145: the wait before the first picture is its time
                        return !PlaybackGovernor.shared().mayRun(PlaybackGovernor.Kind.HEAD_FIRST);
                    }
                    @Override public boolean isCancelled() {
                        if (!sink.onClip(null)) return true;
                        // SP-145 (review): the pre-matcher loads before any job exists; 'no job' ended every load at once.
                        ThemeLivePrelisten.Window pw = preFor;
                        if (pw != null) return pw.handed() || pw.discarded();
                        synchronized (LOCK) { return job == null || !job.vid.equals(vid) || job.stopped; }
                    }
                };
                ByteBudget bb = new ByteBudget(LOAD_CAP_BYTES);
                OneAheadThemeStore store = new OneAheadThemeStore(new File(storeDir, "themes"));
                String kitsu = OneAheadThemes.kitsuOf(PlayingChecks.metaIdOf(vid), vid);
                if (kitsu.isEmpty() && malId <= 0) {
                    // SP-20: no anime ids: match the clip cut from the season's stored
                    // intros instead of the network song library. Never throws past this.
                    if (!intro) return; // the stored clip is an opening, never an ED candidate
                    try {
                        ThemeLive.Clip c = OneAheadStoredClip.load(storeDir, vid, guard);
                        if (c != null && !guard.isCancelled()
                                && HeapGate.fits(HeapGate.DETECT_BYTES)) {
                            sink.onClip(c);
                        } else if (c == null && !guard.isCancelled()
                                && HeapGate.fits(HeapGate.DETECT_BYTES)) {
                            List<ThemeLive.Clip> liveTvt = OneAheadSp75.sp309LoadLiveClips(
                                    storeDir, vid, guard, MAX_LIVE_CANDS);
                            for (int li = 0; li < liveTvt.size(); li++) {
                                if (guard.isCancelled() || !HeapGate.fits(HeapGate.DETECT_BYTES)) break;
                                sink.onClip(liveTvt.get(li));
                            }
                        }
                    } catch (Throwable bad) {
                        // no clip, no stage
                    }
                    return;
                }
                String slug = kitsu.isEmpty() ? store.resolveShowFromMal(malId, guard, bb) : store.resolveShow(kitsu, guard, bb);
                if (slug.isEmpty()) return;
                OneAheadThemeStore.Show show = store.show(slug, guard, bb);
                Set<String> heard = new HashSet<String>();
                int ep = themeEp > 0 ? themeEp : OneAheadThemes.episodeOf(vid);
                final long lookupMs = System.currentTimeMillis() - s0;
                // SP-322b: the entry a release group's season numbering points at, when it is another one: its songs
                // are listened for too (the main entry keeps the first place) and the heard song decides.
                int[] alt = kitsu.isEmpty() ? sp322bAlt(vid, malId) : null;
                int delivered = deliver(vid, intro, store, slug, show, ep, alt != null ? MAX_LIVE_CANDS - 1 : MAX_LIVE_CANDS,
                        0, heard, sink, later, guard, bb, s0, lookupMs);
                if (alt != null && delivered >= 0 && !guard.isCancelled()) {
                    String altSlug = store.resolveShowFromMal(alt[0], guard, bb);
                    if (!altSlug.isEmpty() && !altSlug.equals(slug)) {
                        appLog().line("theme-live vid=" + vid + " " + (intro ? OP : CREDITS) + " release-order show mal=" + alt[0]
                                + " ep=" + alt[1]);
                        deliver(vid, intro, store, altSlug, store.show(altSlug, guard, bb), alt[1], MAX_LIVE_CANDS, delivered,
                                heard, sink, later, guard, bb, s0, lookupMs);
                    } else { // no other show on AnimeThemes: the main show's next song takes the place, as before
                        deliver(vid, intro, store, slug, show, ep, MAX_LIVE_CANDS, delivered, heard, sink, later, guard, bb, s0, lookupMs);
                    }
                }
            } catch (Throwable bad) {
                // no songs, no stage
            }
        }
    }

    /**
     * SP-322b: songs of one show, ranked for episode {@code ep}, to the sink until {@code cap} are delivered in all
     * (counting {@code delivered} before). Returns the new count, or -1 when the sink wants no more.
     */
    private static int deliver(String vid, boolean intro, OneAheadThemeStore store, String slug, OneAheadThemeStore.Show show,
                               int ep, int cap, int delivered, Set<String> heard, ClipSink sink, List<Object[]> later,
                               PlaybackGuard guard, ByteBudget bb, long s0, long lookupMs) {
        List<OneAheadThemeMatcher.Theme> themes = new ArrayList<OneAheadThemeMatcher.Theme>();
        for (OneAheadThemeStore.Entry e : show.themes) themes.add(e.theme());
        for (OneAheadThemeMatcher.Theme t : OneAheadThemeMatcher.rank(themes, ep, intro ? "OP" : "ED")) {
            if (delivered >= cap || guard.isCancelled() || !HeapGate.fits(HeapGate.DETECT_BYTES)) break;
            OneAheadThemeStore.Entry entry = OneAheadThemeStore.entryFor(t, show.themes);
            if (entry == null || !heard.add(entry.audio)) continue;
            try {
                long pace179 = OneAheadThemeStore.sp179ClipPace(OneAheadThemeStore.SP179_FAST_FETCH, OneAheadPlanner.PACE_INTERNAL_BPS); // SP-179
                long per = OneAheadThemes.perPace(entry, pace179);
                // SP-181: the first song of an opening's ranking starts its full-core prep beside its prefix
                ThemeLive.Clip c = store.clip(slug, entry, OneAheadAndroid.source(entry.audio, guard, bb, per), bb, guard, false, pace179,
                        sp181WarmFirst(intro, delivered));
                delivered++;
                // SP-120: the moment a song is usable by the matcher, and where its time went.
                appLog().line("theme-live vid=" + vid + " " + (intro ? OP : CREDITS) + " clip ready song=" + c.id
                        + " how=" + store.lastClipHow + " ms=" + (System.currentTimeMillis() - s0)
                        + " lookup_ms=" + lookupMs + " fetch_ms=" + store.lastFetchMs
                        + " decode_ms=" + store.lastDecodeMs + " prefix_ms=" + store.lastPrefixMs
                        + " paused_ms=" + store.lastDecodePausedMs + " prio="
                        + (OneAheadThemeStore.sp179LastPrio == OneAheadThemeStore.SP179_NONE ? "-" : String.valueOf(OneAheadThemeStore.sp179LastPrio))
                        + " dec=" + (OneAheadThemeStore.sp179LastDecoder.isEmpty() ? "-" : OneAheadThemeStore.sp179LastDecoder)
                        + " down_ms=" + OneAheadThemeStore.sp179LastDownMs); // SP-179
                if (!"prepared-cache".equals(store.lastClipHow)) later.add(new Object[]{store, slug, entry, c});
                if (!sink.onClip(c)) return -1;
            } catch (Exception bad) {
                // next song
            }
        }
        return delivered;
    }

    /** SP-322b: {mal, episode} of the release-order entry of this video id when it differs from {@code malId}, else null. */
    static int[] sp322bAlt(String vid, int malId) {
        try {
            int[] alt = app.tikkamasalla.stremio.introskip.IntroSkipBridge.releaseOrderThemeIds(
                    PlayingChecks.metaIdOf(vid), OneAheadThemes.seasonOf(vid), OneAheadThemes.episodeOf(vid));
            return alt == null || alt[0] <= 0 || alt[0] == malId ? null : alt;
        } catch (Throwable bad) {
            return null;
        }
    }

    /**
     * SP-181: which song clip starts its full-core prep at once: the first song of an OPENING's ranking only.
     * Further candidates are rarely the song, and the credits song is not needed for many minutes: for those the
     * seconds of processor work stay on demand.
     */
    static boolean sp181WarmFirst(boolean intro, int delivered) {
        return ThemeLive.Clip.SP181_ENABLED && intro && delivered == 0;
    }

    /** 4 kHz PCM window decoded from the episode file; each sample sits at its true
     * file time (anchored to ptsUs, not to fromSec). Holes <= 0.5 s stay silence in the
     * buffer; any jump over 0.5 s (leading, interior, forward or backward) flags gap.
     * Timestamp quantisation within 25 ms is treated as contiguous (symmetric jitter). */
    static final class AheadWin implements app.tikkamasalla.stremio.oneahead.demux.PcmSink {
        final double fromSec;
        final int maxLen;
        float[] pcm;
        int len;
        boolean gap;
        long nextPtsUs = Long.MIN_VALUE;
        AheadWin(double fromSec, double toSec) {
            this.fromSec = fromSec;
            this.maxLen = Math.max(0, (int) Math.round((toSec - fromSec) * ThemeLiveFeed.RAW_SR));
            pcm = new float[maxLen + 8];
        }
        void ensure(int need) {
            if (need > pcm.length) pcm = java.util.Arrays.copyOf(pcm, Math.max(need, pcm.length * 2));
        }
        @Override public void onPcm(short[] mono, int count, int sampleRate, long ptsUs) {
            try {
                if (sampleRate != ThemeLiveFeed.RAW_SR || count <= 0) return;
                long startUs = Math.round(fromSec * 1_000_000.0);
                if (nextPtsUs == Long.MIN_VALUE) {
                    if (ptsUs - startUs > 500_000L || startUs - ptsUs > 500_000L) gap = true;
                } else {
                    long dUs = ptsUs - nextPtsUs;
                    if (dUs > 500_000L || dUs < -500_000L) gap = true;
                }
                int at = (int) Math.round((ptsUs / 1_000_000.0 - fromSec) * ThemeLiveFeed.RAW_SR);
                if (nextPtsUs != Long.MIN_VALUE) {
                    long driftUs = (long) (at - len) * 1_000_000L / ThemeLiveFeed.RAW_SR;
                    if (driftUs > -25_000L && driftUs < 25_000L) at = len;
                }
                int off = 0;
                if (at < 0) { off = Math.min(count, -at); at = 0; }
                for (int i = off; i < count; i++) {
                    int j = at + i - off;
                    if (j >= maxLen) break;
                    ensure(j + 1);
                    pcm[j] = mono[i] / 32768f;
                    if (j + 1 > len) len = j + 1;
                }
                long endUs = ptsUs + count * 1_000_000L / Math.max(1, sampleRate);
                if (endUs > nextPtsUs) nextPtsUs = endUs;
            } catch (Throwable ignored) { }
        }
    }

    /** Ranged episode read for one ahead window; only the first 120 s of Range 1 stays in RAM. */
    static final class AheadReader implements Ahead {
        final File storeDir;
        final String url, vid;
        final double durSec;
        final Job job;
        final Logger log;
        final String audioLang;
        final int audioChannels;
        volatile app.tikkamasalla.stremio.oneahead.demux.RangeSource source;
        /** SP-338: the end probe's source (its own thread; the credits read may run after it was let go). */
        volatile app.tikkamasalla.stremio.oneahead.demux.RangeSource opSource, endSource;
        float[] r1Cache;
        double r1From, r1To;

        AheadReader(File storeDir, String url, String vid, double durSec, Job job, Logger log,
                    String audioLang, int audioChannels) {
            this.storeDir = storeDir; this.url = url; this.vid = vid; this.durSec = durSec;
            this.job = job; this.log = log;
            this.audioLang = audioLang == null ? "" : audioLang; this.audioChannels = audioChannels;
        }

        /**
         * Resolves the audio-track request for ahead reads of the playing file.
         * When the player did not report a language (e.g. Stremio Compose 2.5.0/2.7.1),
         * fall back to the stand-in's verified language (job.pre.readLang()), then the
         * show's remembered language in PlayedLangStore so multi-track files pick the
         * matching language track instead of an arbitrary foreign voiceover track.
         */
        app.tikkamasalla.stremio.oneahead.demux.TrackChooser.Request effectiveTrackRequest() {
            String lang = audioLang;
            int ch = audioChannels;
            if (lang == null || lang.length() == 0) {
                ch = 0;
                ThemeLivePrelisten.Window w = job != null ? job.pre : null;
                if (w != null) {
                    try {
                        String preLang = w.readLang();
                        if (preLang != null && preLang.length() > 0) lang = preLang;
                    } catch (Throwable ignored) { }
                }
                if ((lang == null || lang.length() == 0) && storeDir != null && vid != null) {
                    try {
                        int colon = vid.indexOf(':');
                        String show = colon > 0 ? vid.substring(0, colon) : "";
                        if (show.length() > 0) {
                            OneAheadStores.PlayedLangStore.Entry e =
                                    new OneAheadStores.PlayedLangStore(storeDir).loadEntry(show);
                            if (e != null && e.lang != null && e.lang.length() > 0) {
                                lang = e.lang;
                                ch = e.channels;
                            }
                        }
                    } catch (Throwable ignored) { }
                }
            }
            return new app.tikkamasalla.stremio.oneahead.demux.TrackChooser.Request(
                    lang == null ? "" : lang, ch);
        }

        @Override public ThemeLiveFeed.Source read(double fromSec, double toSec) { return read(fromSec, toSec, false, null); }

        /**
         * SP-338: the opening's end probe. Paced by the playing-episode rule (a fresh, deep enough buffer lets it run):
         * the detector rule holds every read for the first 15 s of a play, which is when the probe is needed.
         */
        @Override public ThemeLiveFeed.Source readOp(double fromSec, double toSec, Cancel gone) { return read(fromSec, toSec, true, gone); }

        /** SP-359: as the end probe's read (its pacing, guard, gate and heap rules), a stretch of {@link ThemeLiveStage#endStretch} only. */
        @Override public ThemeLiveFeed.Source readEnd(EndAsk ask, Cancel gone, String[] note) {
            if (!HeapGate.fits(HeapGate.FETCH_BYTES)) { note[0] = "heap"; return null; }
            final boolean late = ask.late();
            final app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard g0 = guard(true, gone), idle = guard(false, gone);
            final app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard g = !late ? g0 : new app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard() { // SP-366
                @Override public boolean shouldPause() { return idle.shouldPause() || Job.workBusy(); }
                @Override public boolean isCancelled() { return g0.isCancelled(); }
            };
            app.tikkamasalla.stremio.oneahead.demux.DemuxLog dlog = new app.tikkamasalla.stremio.oneahead.demux.DemuxLog() {
                @Override public void log(String m) { }
            };
            app.tikkamasalla.stremio.oneahead.demux.ByteBudget bb = new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(late ? END_CHECK_LATE_BYTES : END_CHECK_CAP_BYTES);
            app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader reader = null;
            app.tikkamasalla.stremio.oneahead.demux.RangeSource src = null;
            note[0] = "open-fail";
            try {
                app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource hs = OneAheadAndroid.source(url, g, bb, OneAheadPlanner.PACE_INTERNAL_BPS);
                hs.sp67bTarget = !late; // SP-361: the playing file's place at the link gate (TV 12-22, The Last of Us: 5.5 s behind the neighbours' reads)
                synchronized (this) { // a check that was replaced goes; one replaced before it got here never touches its successor
                    if (g.isCancelled()) { note[0] = "late"; src = hs; return null; }
                    app.tikkamasalla.stremio.oneahead.demux.RangeSource old = endSource;
                    if (old != null) old.abort();
                    endSource = src = hs;
                }
                reader = new app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader(src, OneAheadAndroid.decoders(dlog), g,
                        new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(Long.MAX_VALUE), ThemeLiveFeed.RAW_SR, dlog);
                reader.setFastDecimation(true);
                reader.tracks();
                reader.prepare(effectiveTrackRequest());
                src.idle(); // no connection stays open meanwhile
                final app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader r = reader;
                double[] early = ask.between(), s = early == null || !Double.isNaN(ask.endS()) ? null : endStretch(early, (x, y) -> r.plannedRead(x, y)); // SP-361
                if (s == null) {
                    while (Double.isNaN(ask.endS()) && !g.isCancelled()) Thread.sleep(30);
                    if (g.isCancelled()) { note[0] = "late"; return null; }
                    double e = ask.endS();
                    if (r.plannedRead(Math.max(0.0, e - 1.0), e) == null) { note[0] = "no-index"; return null; }
                    // SP-366: the second before the place the jump went to says whether the song was still on
                    s = late ? soonestStretch(e - 1.0, e - 0.25, END_CHECK_LATE_BYTES - src.bytesFetched(), (x, y) -> r.plannedRead(x, y)) : endStretch(e, (x, y) -> r.plannedRead(x, y));
                }
                if (s == null) {
                    double[] np = Double.isNaN(ask.endS()) ? null : r.plannedRead(ask.endS(), ask.endS() + 1.25);
                    note[0] = "budget mb=" + (np == null ? "-" : String.valueOf(round(np[0] / 1e6)));
                    return null;
                }
                note[0] = "read-fail";
                AheadWin win = new AheadWin(s[0], s[1]);
                long t0 = System.currentTimeMillis(), index = src.bytesFetched();
                r.read(s[0], s[1], win);
                final double f0 = s[0], end = s[0] + win.len / (double) ThemeLiveFeed.RAW_SR;
                if (win.gap || end < s[1] - 0.1) return null;
                final float[] pcm = win.pcm;
                note[0] = "mb=" + round(src.bytesFetched() / 1e6) + " index_mb=" + round(index / 1e6) + " planned_mb=" + round(s[2] / 1e6) + " reqs=" + src.requests() + " read_ms=" + (System.currentTimeMillis() - t0);
                return new ThemeLiveFeed.Source() {
                    @Override public List<double[]> spans() { return java.util.Collections.singletonList(new double[]{f0, end}); }
                    @Override public int read(double fs, float[] dst, int len) {
                        int at = (int) Math.round((fs - f0) * ThemeLiveFeed.RAW_SR), n = Math.min(len, win.len - at);
                        if (at < 0 || n <= 0) return 0;
                        System.arraycopy(pcm, at, dst, 0, n);
                        return n;
                    }
                };
            } catch (Throwable bad) {
                if (bad instanceof app.tikkamasalla.stremio.oneahead.demux.DemuxException) note[0] += "-" + ((app.tikkamasalla.stremio.oneahead.demux.DemuxException) bad).kind;
                return null;
            } finally {
                synchronized (this) { if (endSource == src) endSource = null; }
                if (reader == null && src != null) src.abort();
                if (reader != null) try { reader.release(); } catch (Throwable ignored) { }
            }
        }

        private app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard(final boolean op, final Cancel gone) {
            if (storeDir != null) {
                try {
                    app.tikkamasalla.stremio.oneahead.demux.SoftwareDecoders.setGuardDir(OneAheadAndroid.guardDir(storeDir));
                } catch (Throwable ignored) { }
            }
            final Job j = job;
            return new app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard() {
                @Override public boolean shouldPause() {
                    try { return !PlaybackGovernor.shared().mayRun(op ? PlaybackGovernor.Kind.PLAYING_INTRO : PlaybackGovernor.Kind.DETECTOR); }
                    catch (Throwable bad) { return false; }
                }
                @Override public boolean isCancelled() {
                    try {
                        if (j.stopped || (op ? gone != null && gone.cancelled() : j.hasCredits)) return true;
                        if (j.playerGone(System.currentTimeMillis())) return true;
                    } catch (Throwable ignored) { }
                    try { if (HeapGate.belowFloor()) return true; } catch (Throwable ignored) { }
                    return false;
                }
            };
        }

        private ThemeLiveFeed.Source read(double fromSec, double toSec, final boolean op, final Cancel gone) {
            if (!HeapGate.fits(HeapGate.FETCH_BYTES)) return null;
            app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard = guard(op, gone);
            app.tikkamasalla.stremio.oneahead.demux.DemuxLog dlog = new app.tikkamasalla.stremio.oneahead.demux.DemuxLog() {
                @Override public void log(String m) { try { log.line(m); } catch (Throwable ignored) { } }
            };
            app.tikkamasalla.stremio.oneahead.demux.ByteBudget bb =
                    new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(LOAD_CAP_BYTES);
            long t0 = System.currentTimeMillis();
            app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader reader = null;
            try {
                app.tikkamasalla.stremio.oneahead.demux.RangeSource src =
                        OneAheadAndroid.source(url, guard, bb, OneAheadPlanner.PACE_INTERNAL_BPS);
                if (op) opSource = src; else source = src;
                if (op && guard.isCancelled()) { // SP-338: let go while the source was being made
                    try { src.abort(); } catch (Throwable ignored) { }
                    return null;
                }
                reader = new app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader(
                        src, OneAheadAndroid.decoders(dlog), guard, bb, ThemeLiveFeed.RAW_SR, dlog);
                reader.setOverlap(true);
                reader.setFastDecimation(true);
                reader.tracks();
                try {
                    reader.prepare(effectiveTrackRequest());
                } catch (Throwable bad) { return null; }
                double toC = toSec;
                try {
                    double stated = reader.statedDurationSec();
                    if (stated > 0 && toC > stated) toC = stated;
                } catch (Throwable ignored) { }
                AheadWin win = new AheadWin(fromSec, toC);
                app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader.SliceResult r;
                try {
                    r = reader.read(fromSec, toC, win);
                } catch (Throwable bad) { return null; }
                long ms = Math.max(0L, System.currentTimeMillis() - t0);
                double mb = 0;
                int reqs = 0;
                try { mb = src.bytesFetched() / 1048576.0; reqs = src.requests(); } catch (Throwable ignored) { }
                try {
                    log.line("theme-live vid=" + vid + (op ? " sp338 probe read range=" : " credits ahead range=") + round(fromSec) + "-" + round(toSec)
                            + " read_mb=" + round(mb) + " reqs=" + reqs + " ms=" + ms);
                } catch (Throwable ignored) { }
                try { log.line(reader.timingLine(vid, (toC - fromSec))); } catch (Throwable ignored) { }
                boolean eof = false;
                try { eof = r != null && r.demux != null && r.demux.endOfStream && r.ok(); } catch (Throwable ignored) { }
                double rawEnd = fromSec + win.len / (double) ThemeLiveFeed.RAW_SR;
                boolean isR1 = !op && fromSec >= durSec - 300.0 - 1.0;
                boolean reachedEnd = isR1
                        ? (rawEnd >= toC - ThemeLiveFeed.HOLE_S || (eof && rawEnd >= toC - 5.0))
                        : (rawEnd >= toSec - ThemeLiveFeed.HOLE_S);
                boolean ok = false;
                try { ok = r != null && r.ok() && !win.gap && reachedEnd; } catch (Throwable ignored) { }
                if (!ok) {
                    // Gapped/failed/short: split spans so pollAhead rejects with why=gap.
                    final double f0 = fromSec, t1 = toSec;
                    return new ThemeLiveFeed.Source() {
                        @Override public List<double[]> spans() {
                            List<double[]> s = new ArrayList<double[]>();
                            double mid = (f0 + t1) / 2.0;
                            s.add(new double[]{f0, mid}); s.add(new double[]{mid + 10.0, t1});
                            return s;
                        }
                        @Override public int read(double fs, float[] dst, int len) { return 0; }
                    };
                }
                if (isR1) {
                    int keep = (int) Math.min(win.len, 120.0 * ThemeLiveFeed.RAW_SR);
                    r1Cache = java.util.Arrays.copyOf(win.pcm, keep);
                    r1From = fromSec; r1To = fromSec + keep / (double) ThemeLiveFeed.RAW_SR;
                }
                final double f0 = fromSec;
                final boolean useCache = !op && r1Cache != null && !isR1;
                // R1 audio starts at r1From on the R2 clock: never splice it directly
                // after R2's last sample. No join unless the two meet within HOLE_S.
                final int joinAt = (int) Math.round((r1From - fromSec) * ThemeLiveFeed.RAW_SR);
                final boolean seamOk = useCache && joinAt > 0
                        && joinAt - win.len <= (int) (ThemeLiveFeed.HOLE_S * ThemeLiveFeed.RAW_SR);
                final float[] pcm = java.util.Arrays.copyOf(win.pcm, seamOk ? joinAt : win.len);
                final float[] extra = seamOk ? r1Cache : null;
                final int n0 = pcm.length, nx = extra == null ? 0 : extra.length;
                final double actualEnd = f0 + (n0 + nx) / (double) ThemeLiveFeed.RAW_SR;
                // Only a clean EOF with real audio may extend the span to toSec; a short
                // non-EOF read reports exactly the audio really decoded, so the pollAhead
                // span check (end >= to - HOLE_S) still guards it via reachedEnd above.
                final double spanEnd = (eof && actualEnd >= f0 + ThemeLive.PREFIX_S)
                        ? Math.max(actualEnd, toSec) : actualEnd;
                return new ThemeLiveFeed.Source() {
                    @Override public List<double[]> spans() {
                        List<double[]> s = new ArrayList<double[]>();
                        s.add(new double[]{f0, Math.max(f0 + ThemeLive.PREFIX_S, spanEnd)});
                        return s;
                    }
                    @Override public int read(double fs, float[] dst, int len) {
                        int at = (int) Math.round((fs - f0) * ThemeLiveFeed.RAW_SR);
                        if (at < 0) { int skip = Math.min(-at, len); for (int i = 0; i < skip; i++) dst[i] = 0f; return skip; }
                        int total = n0 + nx;
                        if (at >= total) return 0;
                        int n = Math.min(len, total - at);
                        for (int i = 0; i < n; i++) {
                            float v = at + i < n0 ? pcm[at + i] : extra[at + i - n0];
                            dst[i] = v;
                        }
                        return n;
                    }
                };
            } catch (Throwable bad) { return null; }
            finally {
                try { if (reader != null) reader.release(); } catch (Throwable ignored) { }
            }
        }

        @Override public void close() {
            r1Cache = null;
            try {
                app.tikkamasalla.stremio.oneahead.demux.RangeSource s = source;
                if (s != null) s.abort();
            } catch (Throwable ignored) { }
            try {
                app.tikkamasalla.stremio.oneahead.demux.RangeSource s = opSource; // SP-338
                if (s != null) s.abort();
            } catch (Throwable ignored) { }
            try {
                app.tikkamasalla.stremio.oneahead.demux.RangeSource s = endSource; // SP-359
                if (s != null) s.abort();
            } catch (Throwable ignored) { }
        }
    }
}
