package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard;
import app.tikkamasalla.stremio.creditstext.CreditsTextGate;
import app.tikkamasalla.stremio.creditstext.CreditsTextScan;
import app.tikkamasalla.stremio.creditstext.CreditsTextStore;
import app.tikkamasalla.stremio.oneahead.demux.ByteBudget;
import app.tikkamasalla.stremio.oneahead.demux.DemuxException;
import app.tikkamasalla.stremio.liveear.LiveEarMatcher;
import app.tikkamasalla.stremio.liveear.LiveEarTemplate;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;
import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Executes a plan on one background thread. Every failure — refusal, budget, codec,
 * playback conflict, corrupt cache — ends as NO_TIMES, never a crash. One file gets
 * at most 2 tries per day: a try that failed for a temporary reason (network or IO
 * error, link expired, rate limited, worker died, cancelled) may run once more, a
 * finished try (done or no-segments) or a second try never runs again that day.
 * The mark is written first, so a job that kills the process keeps its try.
 * Features already in the cache are reused, so a resume re-fetches only the files it lacks.
 */
public final class OneAheadRunner {
    /** Fetches and decodes one file's plan slices into features. Implemented over demux. */
    public interface FeatureFetcher {
        EpisodeFeatures fetch(OneAheadPlanner.FilePlan fp, ByteBudget budget, PlaybackGuard guard) throws DemuxException;
        /**
         * Same fetch with an expected stated duration: a fetcher that can read the container header first
         * refuses with DURATION_GATE before any slice when it is more than gateSec off. The default has no
         * header-first step (the runner's own duration check after the fetch still applies).
         */
        default EpisodeFeatures fetch(OneAheadPlanner.FilePlan fp, ByteBudget budget, PlaybackGuard guard,
                                      double expectDurSec, double gateSec) throws DemuxException {
            return fetch(fp, budget, guard);
        }
    }
    /** SP-307: optional hook for fetchers that support zero-reconnect mid-stream Wave-1 head snapshots. */
    public interface MidProbeAware {
        void setMidProbe(Sp307MidProbe probe);
    }
    /** Short PCM reads of the big file for proxy alignment (20 s windows, never cached). */
    public interface WindowFetcher {
        float[] fetchWindow(OneAheadPlanner.FileRef ref, double startSec, double lenSec,
                            ByteBudget budget, PlaybackGuard guard) throws DemuxException;
    }
    public interface DetectorFactory { Detector create(boolean sparse); }
    /**
     * The credits-text scan that runs after the audio detector for the target episode
     * (null disables it). Implemented on the Android side (DemuxVideoEyes + ORT need the
     * device); the runner only gates, paces and stores. Runs synchronously in the single
     * worker thread, so the one-job-at-a-time rule needs no extra lock.
     */
    public interface TextScan {
        /** The "Read credits text" setting (worker: from the job bundle, prefs do not cross processes). */
        boolean enabled();

        /** True when the pinned model files verify in the app files dir. */
        boolean modelsReady();

        /** Worker-synced player session start in ms, 0 when unknown (counts as settled). */
        long sessionStartMs();

        /**
         * Device memory for the native gate: null when unknown (PC fakes pass), else
         * [availBytes, lowMemory 0/1]. Implemented on Android via ActivityManager.
         */
        default long[] deviceMemory() { return null; }

        /** The app build, so crash counts start again after an update; "" when unknown. */
        default String buildId() { return ""; }

        /** The retry after a native crash of this scan: fewer boxes, narrower batches, one thread. */
        default void setSafeMode(boolean on) { }

        /** One tail-window scan of the target file under the given slice budget and guard. */
        CreditsTextScan.Result run(OneAheadPlanner.FileRef target, boolean korean, double durationSec,
                                    ByteBudget slice, PlaybackGuard guard) throws Exception;
    }
    /** Detector with the measured config (at least 2 supplied, at least 2 agreeing). */
    public static DetectorFactory defaultDetectors() {
        return sparse -> {
            Detector.Config c = new Detector.Config();
            c.minRefs = 2;
            c.anchorLags = true;
            return new Detector(c);
        };
    }
    public interface Clock { String today(); }

    public enum Status { DONE, NO_TIMES, REFUSED }
    public static final class Outcome {
        public final Status status;
        public final String reason; // refusal/reason word, hash-safe, never a URL
        public final OneAheadResult result;
        public final long bytesFetched;
        public final int requests;
        Outcome(Status s, String r, OneAheadResult res, long b, int q) {
            status = s; reason = r; result = res; bytesFetched = b; requests = q;
        }
    }

    private final OneAheadPlanner planner = new OneAheadPlanner();
    private final File storeDir;
    private final OneAheadStores.FeatureStore features;
    private final OneAheadStores.ResultStore results;
    private final OneAheadStores.AttemptLog attempts;
    private final OneAheadStores.DetectorLangStore detectorLangs;
    /** SP-312: compact (~4 KB) per-episode dual-edge audio anchor store for cross-release alignment. */
    private final AudioAnchor.Store anchors;
    private CreditsTextStore.Store textStore;
    private TextScan textScan;
    /** Skip reason of the last text scan (null when it ran or was suppressed); tests read this. */
    private String lastTextSkip;
    private OneAheadPlanner.FileRef pendingTextTarget;
    private double pendingTextDur;
    /** When true, runOnce defers the post-audio text scan to runPendingTextScan; default runs it inline. */
    private boolean deferTextScan;
    /** Opt-in: report the audio outcome first, then run the text scan via runPendingTextScan(). */
    public void setDeferTextScan(boolean defer) { deferTextScan = defer; }
    private boolean cr19DeferForEndingTheme, cr19TextRan;
    private String cr19ScanWhy = "post-audio";
    /** CR-19: shows with a stored ending-song clip keep post-audio text-scan order. */
    public void setCr19DeferForEndingTheme(boolean defer) { cr19DeferForEndingTheme = defer; }
    /** CR-19: pure gate for running the playing episode's credits text scan on its own. */
    public static boolean cr19RunAloneNow(boolean playingEpisode, boolean hasEndingTheme,
                                          boolean nextQueued, boolean cancelled) {
        return playingEpisode && !hasEndingTheme && !nextQueued && !cancelled;
    }
    /** Set while the playing episode's scan runs: its result is stored mark-only (never auto-skipped). */
    private boolean textMarkOnly;
    /** The feature-idle line logs once per process (reruns short-circuit before the scan anyway). */
    private static boolean textIdleLogged;
    private final FeatureFetcher fetcher;
    private final DetectorFactory detectors;
    private final PlaybackGuard guard;
    private final Clock clock;
    private volatile Thread worker;
    private volatile Outcome last;
    private List<OneAheadResult.Segment> borrowed = new ArrayList<>();
    private boolean borrowedIntroWeak;
    private double borrowedDuration;
    private long borrowedBytes;
    /** Bytes one borrowing run may read, under the day's cap. */
    private static final long BORROW_CAP = 2_000_000_000L;
    /** Proxy copies tried per run when the header probe refuses one: smallest first. */
    static final int MAX_PROXY_TRIES = 3;
    /** Late stand-ins arriving after the fast probe cap (SP-31): merged at tryProxy entry, cut off there. */
    private volatile OneAheadProxyProbe.Late lateProbes;
    /** Late handle for the current run (Trigger sets before runOnce, null when no background). */
    public void setLateProbes(OneAheadProxyProbe.Late late) { lateProbes = late; }
    /** SP-76s: stand-in probe Result (shared with lateProbes) carrying observed PAL/NTSC evidence. */
    private volatile OneAheadProxyProbe.Result sp76ProbeResult;
    /** Attaches the stand-in probe Result for SP-76s gate (a) evidence. */
    public void setSp76ProbeResult(OneAheadProxyProbe.Result res) { sp76ProbeResult = res; }
    /** Candidate sizes already logged this run: the same size is never logged twice. */
    private final java.util.Set<Long> proxyLoggedSizes = new java.util.HashSet<>();
    /** Reference keys that failed in tryProxy this run: skipped by the main pass of the same job. */
    private final java.util.Set<String> failedProxyRefs =
            java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    /** SP-62: truncated stand-in urlHashes dropped this run (same episode): never chosen again. */
    private final java.util.Set<Long> sp62DroppedStandins = new java.util.HashSet<>();
    /** SP-62 fix: episode the drop list belongs to; it survives a re-run for the same episode. */
    private String sp62DroppedEpisodeId;
    /** Reason logged for the last proxy candidate refusal in tryProxy (tests inspect this). */
    String lastProxyCandidateReason;
    /** Last published detect-early log line in this run (tests inspect this). */
    String lastEarlyPublishLog;
    /** SP-90: last targeted window-cut extension line in this run (TV proof the new path ran). */
    String lastSp90Line;
    /** SP-90b: every targeted-extend line of this run's stand-in path, in order (tests read them). */
    final List<String> sp90bLines = java.util.Collections.synchronizedList(new ArrayList<String>());
    /** SP-41p: last bounded playing-file fallback log line from this run, or null. */
    String lastPlayingFallbackLog;
    /** Last fast-intro target-only line when a slow target fell through with no stand-in (tests inspect this). */
    String lastFastTargetOnly;
    private boolean cancelSeen;
    /** SP-54b: prompt restart cancel — a cancelled old job stops between refs and never stores. */
    private boolean sp54bCancelled() {
        if (cancelSeen) return true;
        if (guard != null && guard.isCancelled()) cancelSeen = true;
        return cancelSeen;
    }
    private long bytesLogged;
    private static final String TAG = "OneAhead";
    private String lastRefFailure = "none";
    private WindowFetcher windows;

    /** Short-window reader for proxy alignment; null disables the proxy path. */
    public void setWindowFetcher(WindowFetcher w) { windows = w; }

    /** Notified once when a playing-episode job stores its early (heads-only) intro. */
    public interface EarlyIntroSink { void onEarlyIntro(String videoId); }
    /**
     * SP-41h5: notified once when a playing-episode job's heads-first phase ends, intro or not.
     * The trigger turns it into the settled signal that starts N+1's preparation within ~2 min
     * on a first-time show (no intro need have been found).
     */
    public interface HeadsDoneSink { void onHeadsDone(String videoId, boolean introFound); }
    /** Notified once when the target file's audio track language is chosen for the run. */
    public interface RunLangSink { void onRunLang(String lang); }
    private boolean playingEpisode;
    private EarlyIntroSink earlyIntroSink;
    private HeadsDoneSink headsDoneSink;
    private RunLangSink runLangSink;

    /** Playing-episode job: read every head first and deliver the intro before any tail is read. */
    public void setPlayingEpisode(boolean on) { playingEpisode = on; }
    public void setEarlyIntroSink(EarlyIntroSink s) { earlyIntroSink = s; }
    public void setHeadsDoneSink(HeadsDoneSink s) { headsDoneSink = s; }
    /** CR-27: called when the text scan of an episode whose credits are soon was stored, while the audio job goes on. */
    private Runnable textStoredSink;
    public void setTextStoredSink(Runnable r) { textStoredSink = r; }
    public void setRunLangSink(RunLangSink s) { runLangSink = s; }
    /** SP-41h5: wall ms at runOnce entry (the heads-done after_ms base), 0 when no run yet. */
    private long runStartMs;
    /** SP-41h5: the heads-done signal fired this run (exactly once). */
    private boolean headsDoneFired;
    /** SP-202: the settle signal already went out at the end of the first head window this run. */
    private boolean sp202WindowSignalled;

    /** When the viewer picked the playing stream (wall ms, 0 = unknown): the fast pass's at_ms base. */
    private long streamPickMs;
    /** The fast pass's delivered intro: the full detect replaces or confirms it like an early intro. */
    private Detector.Segment fastSeg;
    /** Source tag of {@link #fastSeg} (detector or theme). */
    private String fastSegSource = OneAheadResult.SOURCE;
    /** True when fastPass delivered via progressive detect-early (suppresses a second early publish). */
    private boolean fastEarlyDelivered;
    /** True when this run wrote an early result / wrote a final result to {@link #results}. */
    private boolean earlyStoredThisRun;
    private boolean finalStoredThisRun;
    /** SP-211 (review B2): the early store of this run was made by a stand-in early publish (publishProxyEarly*). */
    private boolean proxyEarlyStoredThisRun;
    /** SP-54b: true when the latest {@link #storeEarlyIntro} call actually stored (sinks fire only then). */
    private boolean lastEarlyStored;
    /** SP-45: extra reference episodes planned this run (a dead reference funds at most 2). */
    private int sp45ExtrasUsed;
    /**
     * SP-45: plans and resolves one more reference episode (query + pick + head probe).
     * Set by the trigger (which owns the season list and the stream queries); null in tests,
     * where the extra-ref hook is a complete no-op. Never throws.
     */
    public interface Sp45ExtraRef {
        /** Nearest unused same-season episode not in hand, or null (see OneAheadSmallRef.planExtraRef). */
        String planExtra(java.util.List<String> refIds, java.util.Set<String> deadIds, int extrasUsed);
        /** Query, pick (same-family first) and head-probe one episode; null when none answers. TorBox-gated. */
        OneAheadPlanner.FileRef resolve(String episodeId);
    }
    private Sp45ExtraRef sp45Extra;
    /** Sets the SP-45 extra-episode resolver (null disables the hook). */
    public void setSp45ExtraRef(Sp45ExtraRef x) { sp45Extra = x; }
    /** SP-69a: replacement episodes planned this run (dropped refs fund at most 2). */
    int sp69aExtrasUsed;
    /**
     * SP-69a: plans and resolves one replacement reference episode when drops leave
     * fewer than 2 usable. Same shape as SP-45, but the resolve allows a heavy copy
     * the size rule refused (bounded 240 s head read downstream). Set by the trigger;
     * null in tests, where the hook is a no-op. Never throws.
     */
    public interface Sp69aReplaceRef {
        /** Nearest unused same-season episode not in hand, or null (see OneAheadSmallRef.sp69aPlanReplace). */
        String planExtra(java.util.List<String> refIds, java.util.Set<String> droppedIds, int extrasUsed);
        /** Query, pick (full-episode only, SP-66 nets apply) and head-probe one episode; null when none answers. TorBox-gated. */
        OneAheadPlanner.FileRef resolve(String episodeId);
    }
    private Sp69aReplaceRef sp69aReplace;
    /** Sets the SP-69a replacement resolver (null disables the hook). */
    public void setSp69aReplaceRef(Sp69aReplaceRef x) { sp69aReplace = x; }
    /** SP-87: replacement copies asked for this run (at most OneAheadSmallRef.SP87_MAX_REPLACE). */
    int sp87ReplaceUsed;
    /** SP-287: episode ids already evaluated by SP-87 in this job (prevents duplicate own-group/resolve calls across early+post-loop passes). */
    private final java.util.Set<String> sp87TriedIds = new java.util.HashSet<>();
    /** SP-205b: neighbours in another language than the run reads that were replaced in the round of their own. */
    static final int SP205_MAX_CROSS = 3;
    int sp205CrossUsed;
    /** SP-205b: true while {@link #sp87ReplaceDeadCopies} runs that round (runner thread only). */
    private boolean sp205CrossRound;
    /** SP-87: the last repick log line of this run (tests read it). */
    String lastSp87Line;
    /** SP-87: every sp87 log line of this run, in order (tests read them). */
    final List<String> sp87Lines = new ArrayList<>();
    /**
     * SP-87 slice 1: resolves a copy of one neighbour episode from another release family than
     * the copy that was read (query, pick, head probe; the dead copy is named by its url hash).
     * Set by the trigger; null in tests, where the hook is a complete no-op. Never throws.
     */
    public interface Sp87ReplaceCopy {
        /** True when the copy that was read carries the playing file's own release group (it is
         * then never replaced). Answered from the rows already in hand, never by a stream-list
         * question; not known is false. */
        boolean ownGroup(String episodeId, long deadUrlHash);
        /** Another family's copy of this episode, or null when none answers. TorBox-gated. */
        OneAheadPlanner.FileRef resolve(String episodeId, long deadUrlHash);
        /**
         * SP-204b: as {@link #resolve}, for a copy that could not be READ at all (no usable track, too heavy, an
         * unreadable container). The own-group rule does not apply here: it keeps a copy of the playing file's own
         * release group that read cleanly; a copy that cannot be read is no neighbour, whatever its group. The
         * chain behind the new copy is short. Default: {@link #resolve} (tests).
         */
        default OneAheadPlanner.FileRef resolveUnreadable(String episodeId, long deadUrlHash) {
            return resolve(episodeId, deadUrlHash);
        }
        /** SP-205: {@link #resolve} with the run's decoded audio language ("" when unknown: the job's own language
         * order applies). The replacement is picked for the language the run actually reads, not for what the
         * player happens to play. Default: the two-argument question (tests, older resolvers). */
        default OneAheadPlanner.FileRef resolve(String episodeId, long deadUrlHash, String wantLang) {
            return resolve(episodeId, deadUrlHash);
        }
        /** SP-205: {@link #resolveUnreadable} with the run's language. Default: the read-failure door without the
         * language (a resolver that knows that door keeps its rules; the trigger overrides all four). */
        default OneAheadPlanner.FileRef resolveUnreadable(String episodeId, long deadUrlHash, String wantLang) {
            return resolveUnreadable(episodeId, deadUrlHash);
        }
    }
    private Sp87ReplaceCopy sp87Replace;
    /** Sets the SP-87 replacement-copy resolver (null disables the hook). */
    public void setSp87ReplaceCopy(Sp87ReplaceCopy x) { sp87Replace = x; }
    /** SP-204b: how many neighbour episodes of one run may ask for a copy of another release family after a read failure. */
    static final int SP204_MAX_OTHER_FAMILY = 3;
    /** SP-204b: other-family questions asked in this run. */
    private final java.util.concurrent.atomic.AtomicInteger sp204OtherUsed = new java.util.concurrent.atomic.AtomicInteger();
    /** SP-204b: the episodes already asked in this run (one question per episode). */
    private final java.util.Set<String> sp204Asked =
            java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<String, Boolean>());
    /** SP-204b: one question at a time (neighbour reads run side by side). */
    private final Object sp204Lock = new Object();
    /** SP-204b: true while SP-87 reads its own replacement copy (that read keeps SP-87's rules; no second question). */
    private volatile boolean sp204Hold;
    /** SP-207: one copy of a neighbour episode that the length band refused in this run, with the length it states. */
    private static final class Sp207Copy {
        final OneAheadPlanner.FileRef ref;
        final double stated;
        Sp207Copy(OneAheadPlanner.FileRef ref, double stated) { this.ref = ref; this.stated = stated; }
    }
    /** SP-207: two copies state "the same length" within this many seconds, or this share of the length if that is more. */
    static final double SP207_SAME_S = 1.5, SP207_SAME_SHARE = 0.0015;
    /** SP-207: the longest neighbour taken at its own length, as a multiple of the playing episode (a double episode is 2). */
    static final double SP207_MAX_TIMES = 2.5;
    /** SP-207: per episode, the copies the length band refused in this run. */
    private final java.util.Map<String, List<Sp207Copy>> sp207Refused = new java.util.concurrent.ConcurrentHashMap<>();
    /** SP-207: the episodes taken at their own length in this run (once per episode). */
    private final java.util.Set<String> sp207Taken =
            java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<String, Boolean>());
    /** SP-207: every sp207 log line of this run, in order (tests read them). */
    final List<String> sp207Lines = java.util.Collections.synchronizedList(new ArrayList<String>());
    /** SP-204b: every sp204 log line of this run, in order (tests read them). */
    final List<String> sp204Lines = java.util.Collections.synchronizedList(new ArrayList<String>());
    /** SP-69a: dropped-reference counts this run (clip via SP-66, truncated via SP-62, dead links). */
    int sp69aClipDrops, sp69aTruncDrops, sp69aDeadDrops;
    /** SP-69a: episode ids of heavy replacements this run (bounded 240 s head-only: no
     * extension past 240 s, no tail read, no cacheMerged, no heavy smallRef fallback). */
    java.util.Set<String> sp69aHeavyKeys = new java.util.HashSet<>();
    /** SP-42: run line already out (pair + summary lines log on every no-intro detect). */
    private boolean sp42RunLogged;
    /** The run ended because the file has no references at all: a fast-pass hit is then the result. */
    private boolean noRefsExit;
    /** The fast pass stored a hit (template or theme match) in this run. */
    private boolean fastHitStoredThisRun;
    /** Stored record before this run (null when none or for another file); restored when no final lands. */
    private OneAheadResult runSnapshot;
    /** Target head decoded by fastPass (null for proxy or failure), reused by the first head window. */
    private EpisodeFeatures fastHead;
    private boolean fastHeadFromLiveHead;
    private String fastHeadWant = "";
    private int fastHeadChannels;
    /** SP-292: opening end (s) and duration gap (s) from a refused stand-in in this run, capping playing-file fallback reads. */
    private double sp292ProxyIntroEndSec = -1.0;
    private double sp292ProxyDurDiffSec = 0.0;
    /** Stand-in head decoded by fastPass (null for target, failure or another stand-in), reused by tryProxy's first head window. */
    private EpisodeFeatures fastProxyHead;
    private String fastProxyHeadWant = "";
    private int fastProxyHeadChannels;
    private long fastProxyHeadUrlHash;
    /** True when the last extendFast kept the previous head prefix bit-identical (via concatHead). */
    private boolean fastPrefixKept;
    /** SP-32: prior probe head retained (even when cancelled/finished without delivery) so the
     * step loop reuses its decoded-audio time range instead of re-downloading it. */
    EpisodeFeatures fastPriorFeat;
    /** Guard override while the fast pass reads (null: the job guard, as everywhere else). */
    private volatile PlaybackGuard fastGuard;
    /** Guard for playing-episode heads-first intro reads only (null: the job guard). */
    private volatile PlaybackGuard introGuard;
    /** True only while a playing-episode heads-first intro phase is running (never tails or text). */
    private boolean playingHeadsPhase;
    /** SP-39: clipped flag of the last headsDetect call (set inside headsDetect so the
     * oi loops at ~1058-1066/~1713-1721 stay untouched; the post-loop trigger reads it). */
    private volatile boolean lastHeadsClipped;
    /** SP-39 CFX2: clipped notes of the last headsDetect call (copy; the ext-step
     * break reads the E-flagged members to tell target-side from reference-side clips). */
    private volatile java.util.List<String> lastHeadsNotes = new java.util.ArrayList<>();
    /** SP-53b: limiter ids already read further this job (never re-extended). */
    private final java.util.Set<String> sp53DivertedIds = new java.util.HashSet<>();
    /** SP-53b/69: the one job extension budget (SP39_EXT_JOB_CAP). */
    private ByteBudget sp53JobExt;

    /** Sets the relaxed guard used only for HEAD plans during playing-episode heads-first intro phases. */
    public void setIntroGuard(PlaybackGuard g) { introGuard = g; }

    private PlaybackGuard fetchGuardFor(OneAheadPlanner.FilePlan fp) {
        if (fastGuard != null) return fastGuard;
        if (playingHeadsPhase && introGuard != null && fp != null && fp.mode == OneAheadPlanner.Mode.HEAD) {
            return introGuard;
        }
        return guard;
    }
    /** Why the last proxy-clock mapping refused (duration-gate, align). */
    private String fastMapWhy = "align";
    /** Optional test seam for fast-pass theme clip loading and per-step wait window (ms). */
    OneAheadThemes.Cands fastThemeFeed;
    /** SP-25: bounded fast-pass wait for a still-loading clip (total, not per step). */
    static final long THEME_WAIT_MS = 10_000L;
    // Production default: prior never blocks on clips (pollReady); step loop waits up to
    // THEME_WAIT_MS total, only for cand 0. Explicit 0L = no wait; explicit >0L (tests)
    // keeps the legacy wait on every candidate.
    long fastThemeWaitMs = -1L;
    long fastPriorBudgetMs = 5000L;
    private volatile OneAheadThemes.IntroLoader lastThemeLoader;
    /** Monotonic id for job-scoped fast-pass theme state, plus last state for test inspection. */
    private long fastThemeJobSeq;
    FastIntro.FastThemeState lastFastThemeState;
    /** Read pace the job was given (bytes/s), used by fastPass to skip slow target-only reads. */
    private long readPaceBps = OneAheadPlanner.PACE_INTERNAL_BPS;
    /** Last fast-pass skip log line (null when none logged this run; tests inspect this). */
    String lastFastSkip;
    /** Which gate ended a no-match fast-pass search this run (null when it matched or skipped earlier; tests inspect this). */
    String lastFastNoMatchGate;
    /** SP-344: the copy whose theme search the fast pass ended "steps-exhausted", and its song loader (null: none this run). */
    private OneAheadPlanner.FileRef sp344Src;
    private OneAheadThemes.IntroLoader sp344Loader;
    /** Last fast-pass start log line and delay from stream open (tests inspect these). */
    String lastFastStart;
    long lastFastStartDelayMs = -1L;
    /** Last SP-31c pre-start probe-wait line (tests inspect this). */
    String lastSp31cStart;
    /** Fast-pass source choice log lines emitted in the last run (tests inspect this). */
    final List<String> fastSourceLogs = new ArrayList<>();
    /** SP-77f: prefix early-check log lines emitted in the last run (tests inspect this). */
    final List<String> sp77fLogs = new ArrayList<>();
    /** SP-95: stand-in prefix log lines emitted in the last run (tests inspect this). */
    final List<String> sp95Logs = new ArrayList<>();

    /** Maximum estimated paced read time (seconds) for fastPass's first step when reading the target itself. */
    static final double FAST_TARGET_MAX_EST_SEC = 15.0;

    public void setReadPaceBps(long bps) {
        if (bps > 0) readPaceBps = bps;
    }

    /** The shared adaptive pace of this job (null for external/fixed pace): the runner arms its
     * intro-search bypass around the PLAYING episode's own target-head reads only. */
    private volatile AdaptivePace introPace;

    public void setAdaptivePace(AdaptivePace p) {
        introPace = p;
    }

    private void setIntroSearch(boolean on, long expectedEndMs) {
        AdaptivePace p = introPace;
        if (p != null) p.setIntroSearch(on, expectedEndMs);
    }

    private void setIntroSearch(boolean on, long expectedEndMs, String phase) {
        AdaptivePace p = introPace;
        if (p != null) p.setIntroSearch(on, expectedEndMs, phase);
    }

    /** SP-261b: true only when a CONFIRMED (non-provisional) intro segment is stored. */
    private static boolean hasIntroSegment(OneAheadResult r) {
        if (r == null || r.segments == null) return false;
        for (OneAheadResult.Segment s : r.segments) {
            if (s != null && "intro".equals(s.type) && !s.provisional) return true;
        }
        return false;
    }

    /** True when any intro segment (including provisional) is present in {@code r}. */
    private static boolean hasAnyIntroSegment(OneAheadResult r) {
        if (r == null || r.segments == null) return false;
        for (OneAheadResult.Segment s : r.segments) {
            if (s != null && "intro".equals(s.type)) return true;
        }
        return false;
    }

    /** True when a stored audio result (or this run's initial snapshot) already answers this file's intro. */
    private boolean hasIntroAnswer(OneAheadPlanner.FileRef target) {
        if (target == null) return false;
        OneAheadResult snap = runSnapshot;
        if (snap != null && snap.fileSize == target.fileSize && snap.headHash == target.headHash
                && (target.videoId == null ? snap.videoId == null : target.videoId.equals(snap.videoId))
                && hasIntroSegment(snap)) {
            return true;
        }
        try {
            return hasIntroSegment(results.load(target.videoId, target.fileSize, target.headHash));
        } catch (RuntimeException ignored) {
            return true; // unknown store: stay paced (fail closed)
        }
    }

    /** Expected intro end for the bypass (ms, positionMs units), -1 when none stored, -2 on storage error. */
    private long expectedIntroEndMs(OneAheadPlanner.FileRef target, String lang) {
        try {
            return expectedIntroEndMs(seasonStoredMaxEndOrErr(target, lang));
        } catch (RuntimeException ignored) {
            return -2L;
        }
    }

    private static long expectedIntroEndMs(double m) {
        if (m == -2.0) return -2L;
        if (!(m > 0) || !Double.isFinite(m)) return -1L;
        return (long) (m * 1000.0);
    }

    /** Clamps a season-derived expected intro end to the armed read window (ms), substitutes the window when unknown (-1), or returns -1 on storage error (-2) / invalid window. */
    static long clampIntroEndMs(long seasonMs, long windowMs) {
        if (seasonMs == -2L || windowMs <= 0) return -1L;
        if (seasonMs <= 0) return windowMs;
        return Math.min(seasonMs, windowMs);
    }

    /** SP-41w: expected intro end (ms) for arming intro-search pace on playing-episode heads and align reads. */
    private long playingIntroExpMs(double windowSec, double seasonMax) {
        long winMs = windowSec > 0 && Double.isFinite(windowSec) ? (long) (windowSec * 1000.0) : -1L;
        return clampIntroEndMs(expectedIntroEndMs(seasonMax), winMs);
    }

    /** SP-41w/SP-41o: true when a reference is within the 40 MB/min light-copy ceiling for intro-search arming. */
    private static boolean isLightRef(OneAheadPlanner.FileRef ref) {
        return ref != null && !OneAheadSmallRef.exceedsCeiling(ref.fileSize, ref.durationSec);
    }

    /** Estimated paced read time (seconds) of the unread span [fromSec, min(toSec, duration)), or 0 when unpriceable. */
    static double fastStepEstSec(OneAheadPlanner.FileRef ref, double fromSec, double toSec, long paceBps) {
        if (ref == null || ref.fileSize <= 0 || !(ref.durationSec > 0)
                || !Double.isFinite(ref.durationSec) || paceBps <= 0
                || !Double.isFinite(fromSec) || !Double.isFinite(toSec)) return 0.0;
        double lo = Math.max(0.0, fromSec);
        double hi = Math.min(toSec, ref.durationSec);
        if (!(hi > lo)) return 0.0;
        return ((double) ref.fileSize / ref.durationSec) * (hi - lo) / (double) paceBps;
    }

    /** Estimated paced read time (seconds) of fastPass's first step for a file, or 0 when unpriceable. */
    static double fastFirstStepEstSec(OneAheadPlanner.FileRef ref, long paceBps) {
        return fastStepEstSec(ref, 0.0, FastIntro.STEP_SEC[0], paceBps);
    }

    /**
     * Whether fastPass may read the target's unread step [fromSec, min(toSec, duration)) at
     * {@code paceBps} (capped by the adaptive pace's current limit). Unpriceable inputs fail
     * closed up front. A fast-enough paced step admits outright; a slow step admits only when
     * the bypass is currently eligible and the unpaced prefix (priced at measured link rate
     * {@code peekEstimateBps}, or {@code paceBps} when unmeasured) plus the paced tail fits
     * {@link #FAST_TARGET_MAX_EST_SEC}. Package-private for unit tests. Estimated sizing only.
     */
    static boolean fastTargetAdmitStep(OneAheadPlanner.FileRef ref, double fromSec, double toSec,
                                       long paceBps, boolean introEligible, long introBudgetLeft,
                                       long peekEstimateBps) {
        if (ref == null || ref.fileSize <= 0 || !(ref.durationSec > 0)
                || !Double.isFinite(ref.durationSec) || paceBps <= 0
                || !Double.isFinite(fromSec) || !Double.isFinite(toSec)) return false;
        double lo = Math.max(0.0, fromSec);
        double hi = Math.min(toSec, ref.durationSec);
        if (!(hi > lo)) return true;
        double stepBytesD = ((double) ref.fileSize / ref.durationSec) * (hi - lo);
        double estSec = stepBytesD / (double) paceBps;
        if (!(estSec > FAST_TARGET_MAX_EST_SEC)) return true;
        if (!introEligible) return false;
        long stepBytes = stepBytesD >= (double) Long.MAX_VALUE ? Long.MAX_VALUE : (long) stepBytesD;
        long unpaced = Math.min(stepBytes, Math.max(0L, introBudgetLeft));
        long unpacedRate = peekEstimateBps > 0 ? peekEstimateBps : paceBps;
        return (double) unpaced / (double) unpacedRate
                + (double) (stepBytes - unpaced) / (double) paceBps <= FAST_TARGET_MAX_EST_SEC;
    }

    /** Unmeasured-link overload (no unpaced credit when link speed is unknown). */
    static boolean fastTargetAdmitStep(OneAheadPlanner.FileRef ref, double fromSec, double toSec,
                                       long paceBps, boolean introEligible, long introBudgetLeft) {
        return fastTargetAdmitStep(ref, fromSec, toSec, paceBps, introEligible, introBudgetLeft, 0L);
    }

    /** Step-0 shorthand for {@link #fastTargetAdmitStep} (0 -> FastIntro.STEP_SEC[0], unmeasured). */
    static boolean fastTargetAdmit(OneAheadPlanner.FileRef ref, long paceBps,
                                   boolean introEligible, long introBudgetLeft) {
        return fastTargetAdmitStep(ref, 0.0, FastIntro.STEP_SEC[0], paceBps, introEligible, introBudgetLeft, 0L);
    }

    /** Atomic fastPass admit check for unread target step [fromSec, toSec); returns skip line on reject, else null.
     * SP-32: the estimate uses the pace the intro search will actually get. A fast-enough
     * paced step admits outright; otherwise, when the SP-14 bypass is eligible, the unpaced
     * budget prefix is priced at the measured link rate and the paced tail is priced at the
     * burst the read gets (measured, ceiling only caps it), never above it. Measured slow
     * links refuse before any fetch; unmeasured links admit step-0 exactly when the lift
     * fits so its PROBE_BYTES measure the link, larger steps fail closed until measured. */
    private String fastTargetSlowSkip(OneAheadPlanner.FileRef target, double fromSec, double toSec) {
        if (target != null && target.fileSize > 0 && target.durationSec > 0
                && Double.isFinite(target.durationSec) && readPaceBps > 0
                && Double.isFinite(fromSec) && Double.isFinite(toSec)
                && fastStepEstSec(target, fromSec, toSec, readPaceBps) <= FAST_TARGET_MAX_EST_SEC) {
            return null;
        }
        AdaptivePace ap = introPace;
        AdaptivePace.IntroPeek peek = ap != null ? ap.introPeek() : null;
        boolean eligible = peek != null && peek.admissionEligible;
        long budgetLeft = peek != null ? peek.budgetLeft : 0L;
        long estBps = peek != null ? peek.estimateBps : 0L;
        long paceBps;
        if (eligible) {
            if (estBps > 0) {
                // Measured link prices at the measured rate, ceiling only caps it.
                paceBps = Math.min(AdaptivePace.CEILING_BPS, estBps);
            } else {
                // Unmeasured: keep HEAD's ceiling pricing so the step-0 probe is admitted
                // exactly when even the lift fits (1.44GB d1e probes with 1 fetch, 4GB/E20
                // fail closed with 0 fetches, preserving B1). The first admitted fetch's
                // PROBE_BYTES then measures the link; si>0 gates use the measured rate.
                // Never assume infinity (B1 free-credit stays deleted).
                paceBps = Math.max(readPaceBps, AdaptivePace.CEILING_BPS);
            }
        } else {
            paceBps = peek != null && peek.limitBps > 0
                    ? Math.min(readPaceBps, peek.limitBps) : readPaceBps;
        }
        if (fastTargetAdmitStep(target, fromSec, toSec, paceBps, eligible, budgetLeft, estBps)) return null;
        return fastTargetTooSlowLine(fastStepEstSec(target, fromSec, toSec, paceBps));
    }

    static String fastTargetTooSlowLine(double estSec) {
        return FastIntro.skipLine("target-too-slow") + " est_s=" + Math.round(estSec);
    }

    /** SP-31h band: 1.92-2.88 GB 24-min targets whose si=1 whole price (0..to) blocks
     * while the unread span (prevEnd..to) admits at the lifted pace. Only this band
     * prices incremental without fastPrefixKept; other sizes/durations keep the
     * pinned SP-32 whole-price contract (d1e, m4-step1, d3b, d4b). */
    static boolean isSp31hBand(OneAheadPlanner.FileRef r) {
        if (r == null || !(r.durationSec > 1300.0 && r.durationSec < 1600.0)) return false;
        return r.fileSize >= 1_920_000_000L && r.fileSize <= 2_880_000_000L;
    }

    boolean fastThemeThreadAlive() {
        OneAheadThemes.IntroLoader l = lastThemeLoader;
        return l != null && l.isAlive();
    }

    public void setStreamPickMs(long ms) { streamPickMs = ms; }

    /** The post-audio text scan (null disables it); set once before the run. */
    public void setTextScan(TextScan t) {
        textScan = t;
        // A marker left by a worker that was ended together with the app is not a crash: drop it, so
        // it can never be counted against a later death in a job that never scanned.
        try {
            String orphan = t == null ? null : crashGuard(t).clearOrphan();
            if (orphan != null) safeLogText("credits-text marker cleared vid=" + orphan + " reason=worker-ended");
        } catch (RuntimeException ignored) {
            // Optional bookkeeping.
        }
    }

    private CreditsTextCrashGuard crashGuard(TextScan t) {
        return new CreditsTextCrashGuard(storeDir, t.buildId());
    }

    /** The text result store (same store dir, subdir "text", beside the audio results). */
    public CreditsTextStore.Store texts() {
        if (textStore == null) textStore = new CreditsTextStore.Store(storeDir);
        return textStore;
    }

    /** Skip reason of the last text scan, or null when it ran (or was suppressed). */
    String lastTextSkip() { return lastTextSkip; }

    /** Language of the last NO_TRACK failure (a known language the file does not have), or null. */
    private String lastNoTrackWant;
    /** Run language chosen by the target's track (normalized, "" = target had no tag: references free). */
    private String runLang = "";
    /** SP-52: urlHash -> original addon URL for this job (set by the trigger owner; null = unknown).
     * Used only to probe ResolvedUrlCache via its existing get(url) lookup without resolving. */
    private volatile java.util.Map<Long, String> sp52UrlByHash;
    /** SP-52: wires the trigger's urlByHash map (same map the SourceFactory reads). Never logs a URL. */
    public void setSp52UrlByHash(java.util.Map<Long, String> m) { sp52UrlByHash = m; }
    /** Reference episodes whose first release is a small copy (set before the run; see OneAheadSmallRef). */
    private final java.util.Map<String, OneAheadSmallRef.Entry> smallRefs = new java.util.concurrent.ConcurrentHashMap<>();
    /** Maximum reference head reads in flight (2-at-a-time, SP-41e2; default serial). */
    public static final int REF_FETCH_CONCURRENCY = 2;
    /** Reference head reads in flight (1 = serial, as before; 2 = paired prefetch).
     * The Trigger owner (SP-41g) wires the TV value; tests opt in explicitly. */
    private int refFetchConcurrency = 1;

    /** Sets how many reference heads may be read at once (clamped to [1, REF_FETCH_CONCURRENCY]). */
    public void setRefFetchConcurrency(int maxConcurrent) {
        refFetchConcurrency = Math.max(1, Math.min(REF_FETCH_CONCURRENCY, maxConcurrent));
    }
    public int refFetchConcurrency() { return refFetchConcurrency; }
    /** SP-300: opt-in 3-way Wave-1 overlap (target + ref #1 + ref #2 on the 6-wide read lane, heap-gated). */
    boolean sp300OverlapRef2;
    public void setSp300OverlapRef2(boolean on) { sp300OverlapRef2 = on; }
    /** Stated duration of the target's file (or its proxy copy) once it is read, 0 = none yet. */
    private double runTargetDur;
    /** SP-298: sane season plan runtime (s) for RATE_GATE & reference-anchor fallback on corrupt headers; 0 = unset. */
    private volatile double planRuntimeSec;

    /** SP-298: sets the sane season plan runtime (s) from OneAheadGate.planRuntimeSec; 0 clears. */
    public void setPlanRuntimeSec(double sec) {
        this.planRuntimeSec = (sec > 0 && Double.isFinite(sec)) ? sec : 0.0;
    }
    /** Episode id of the target of the current runOnce (same-episode proxies share it; references do not). */
    private String runTargetEpisodeId;
    /** SP-76s: gate (a) ratio (25/23.976 or 23.976/25) resolved after lateProbes + cutOffAndCopy, or 0. */
    double sp76Evidence;
    /** SP-76s: the playing target of this run (stand-in clock check in sp76RetryHeads), null until gate (a). */
    OneAheadPlanner.FileRef sp76Target;
    /** Test seam: resampled re-detects executed by the SP-76s retry in this runner. */
    int sp76RunsForTest;
    /** SP-167: kill switch (the test runs the same job with it off: main's order). */
    static volatile boolean SP167_ENABLED = true;
    /** SP-167: neighbours a compare must hold before the one early blind retry of a run. */
    static final int SP167_FULL_REFS = 3;
    /** SP-167: this run's one early blind retry has run. */
    private volatile boolean sp167BlindRan;
    /** SP-167: a blind retry of this run FOUND an opening: the other speed is shown, later retries do not wait. */
    private volatile boolean sp167Proven;
    /** SP-167: the run is at its final compare: a blind retry that waited runs now. */
    private volatile boolean sp167LastChance;
    /** SP-167: blind retries that waited in this run, and the last line logged for one. */
    volatile int sp167Waits;
    volatile String sp167LineForTest;
    /** SP-76 memory guard test seams: the heap check for a retry, a hook run before its resample, the last skip line. */
    java.util.function.LongPredicate sp76HeapFits = HeapGate::fits;
    Runnable sp76RetryHookForTest;
    String sp76SkipForTest;
    /** SP-76s: per-run resampled head cache (Track identity -> [R_SLOW, R_FAST]) + retry cache. */
    private final java.util.IdentityHashMap<Track, EpisodeFeatures[]> sp76Resampled = new java.util.IdentityHashMap<>();
    private final List<Sp76RetryEntry> sp76HeadRetryCache = new ArrayList<>();
    private static final class Sp76RetryEntry {
        final Track[] tracks; final String meta; final Detector.Result result;
        Sp76RetryEntry(EpisodeFeatures ht, List<EpisodeFeatures> hr, String meta, Detector.Result result) {
            Track[] tr = new Track[1 + hr.size()]; tr[0] = ht.head;
            for (int i = 0; i < hr.size(); i++) tr[i + 1] = hr.get(i).head;
            this.tracks = tr; this.meta = meta; this.result = result;
        }
        boolean matches(EpisodeFeatures ht, List<EpisodeFeatures> hr, String metaKey) {
            if (!meta.equals(metaKey) || tracks.length != 1 + hr.size() || tracks[0] != ht.head) return false;
            for (int i = 0; i < hr.size(); i++) if (tracks[i + 1] != hr.get(i).head) return false;
            return true;
        }
    }
    /** Stated durations of the references read so far in this run. */
    private final List<Double> readRefDur = new ArrayList<>();
    /**
     * SP-41e: first reads kept for the run. A HEAD-window fetch is never saved to the feature
     * store on its own (the cache format holds both windows), so a second request for the same
     * head window in the same run (proxy pass then main pass, extension, retry) used to pay for
     * the same head bytes twice. Each fetched head window is retained by file identity
     * (episodeId+size+hash, language-agnostic like the cached-lang rule below) and the second
     * request for a covered window reuses it. Cleared per runOnce.
     */
    private final java.util.Map<String, java.util.List<EpisodeFeatures>> sp41eHeads = new java.util.HashMap<>();
    /** SP-284: kill switch; the single this run published without its confirm (null when none). */
    static volatile boolean SP284_ENABLED = true;
    private Detector.Segment sp284Early;
    /** SP-285: kill switch (off = main's head-stage blind speed retry); head compares that skipped it this run. */
    static volatile boolean SP285_ENABLED = true;
    int sp285SkipsForTest;

    /**
     * SP-67a2: ordered ref #1 read beside the playing target head. The start (before the
     * target read) and the join (at the heads-loop top) are the only additions to the
     * serial order; bytes are identical either way. While {@code sp67a2OverlapActive} is
     * true, sp41e2Prefetch (and its proxy-path pairing) is held so it can never add a
     * 3rd read. Cleared per runOnce with sp41eHeads.
     */
    private Thread sp67a2RefThread;
    private Thread sp67a2Ref2Thread;
    private String sp67a2Ref2Key;
    private boolean sp301WaveSlotHeld;
    private long sp67a2Ref2StartMs;
    private volatile java.util.concurrent.atomic.AtomicBoolean sp67a2Ref2Cancel;
    private List<OneAheadPlanner.FilePlan> sp67a2Ordered;
    private boolean sp67a2OrderedDeduped;
    private long sp67a2StartMs;
    private volatile boolean sp67a2OverlapActive;
    /**
     * SP-67a2 fix D2: single-atomic per-overlap cancel. Holds the cancelled overlap
     * generation (== sp67a2Gen of the overlap being cancelled; SP-79: monotonic,
     * never reset, -1 only before the first overlap). The overlap's fetch guard
     * reports cancelled when it reaches the overlap's own generation or later,
     * so no store-ordering window can mark the run cancelled.
     */
    private volatile long sp67a2CancelGen = -1;
    /** SP-67a2 fix D: overlap generation (main thread only). */
    private long sp67a2Gen;
    /** SP-67a2 fix D: bounded wait for the ref-1 thread on every cancel/join path. */
    private static final long SP67A2_JOIN_MS = 30_000L;
    /** SP-67a2 fix B: sp41eHeadKey of the overlap ref #1 that failed, per run (null when none). */
    private String sp67a2FailedKey;
    /** SP-67a2 fix B: its failure in obtain's lastRefFailure format (null when none). */
    private String sp67a2FailedFailure;

    /**
     * SP-77b2: neighbour heads beside the stand-in wait (started only when the SP-31d
     * wait blocks; sequential, one in flight; same lanes/stash, own budgets; the
     * heads-phase guard, named by the helper itself; one copy per neighbour; loops
     * adopt its in-flight fetch; a loop start, the beside-target overlap or the run
     * end stops new early reads). Never touches the late handle, proxy rows/decision,
     * target/stand-in head, detection, publishing.
     */
    private volatile Thread sp77b2Thread;
    private final Object sp77b2Lock = new Object();
    private long sp77b2Gen; // guarded by sp77b2Lock: stale helpers never mutate state
    private String sp77b2Flying; // guarded: in-flight head key (sp77b2Key), null when idle
    private Thread sp77b2FlyingThread; // guarded: its fetch thread
    private int sp77b2Kept; // guarded: early reads that kept an opening (the stash itself says which)
    private volatile long sp77b2ListMs = -1; // reference-list-known time (run clock)
    private volatile long sp77b2FirstMs = -1; // first early fetch start (run clock)
    private volatile boolean sp77b2Takeover; // written under sp77b2Lock: no new early reads
    private boolean sp77b2StopLogged; // guarded: one takeover line per run
    private Sp77b2Spent sp77b2Spent; // guarded: this run's helper byte ledger (null: no helper)
    /** SP-77b2: last refs-start log line emitted this run (tests inspect this). */
    String lastSp77b2Line;
    /** SP-77b2: last takeover log line emitted this run (tests inspect this). */
    volatile String lastSp77b2Takeover;

    /** SP-77b2: one helper's own budget tree. It belongs to the helper, not to the run, so a
     * helper that outlives its run still adds every byte to the day total exactly once. */
    private static final class Sp77b2Spent {
        final ByteBudget day;
        final List<ByteBudget> files = new ArrayList<>(); // guarded by sp77b2Lock
        long logged; // guarded by sp77b2Lock: bytes already added to attempts
        Sp77b2Spent(ByteBudget day) { this.day = day; }
    }

    /** Identity key of one file's kept head (no language: any decoded language is accepted). */
    static String sp41eHeadKey(OneAheadPlanner.FileRef ref) {
        if (ref == null) return "";
        return OneAheadStores.key(ref.episodeId, ref.fileSize, ref.headHash);
    }

    // SP-41n CFX: single-entry hint cache (structured key: Track identity + full meta) + retry memo, both per runOnce.
    private static final class HintEntry {
        final java.lang.ref.WeakReference<Track>[] tracks;
        final String metaKey;
        final java.util.Map<String, double[]> val;
        @SuppressWarnings("unchecked")
        HintEntry(EpisodeFeatures t, List<EpisodeFeatures> refs, String metaKey,
                java.util.Map<String, double[]> val) {
            int n = 1 + (refs == null ? 0 : refs.size());
            java.lang.ref.WeakReference<Track>[] tr = new java.lang.ref.WeakReference[n];
            tr[0] = t == null || t.head == null ? null : new java.lang.ref.WeakReference<>(t.head);
            for (int i = 1; i < n; i++) {
                EpisodeFeatures r = refs.get(i - 1);
                tr[i] = r == null || r.head == null ? null : new java.lang.ref.WeakReference<>(r.head);
            }
            this.tracks = tr;
            this.metaKey = metaKey;
            this.val = val;
        }
        boolean matches(EpisodeFeatures t, List<EpisodeFeatures> refs, String meta) {
            if (!metaKey.equals(meta)) return false;
            int n = 1 + (refs == null ? 0 : refs.size());
            if (tracks.length != n) return false;
            Track th = t == null ? null : t.head;
            if ((tracks[0] == null ? null : tracks[0].get()) != th) return false;
            for (int i = 1; i < n; i++) {
                EpisodeFeatures r = refs.get(i - 1);
                Track rh = r == null ? null : r.head;
                if ((tracks[i] == null ? null : tracks[i].get()) != rh) return false;
            }
            return true;
        }
    }
    private HintEntry hintCache; private boolean lastHintHit;
    /**
     * SP-105: the hint pass (a full detect of the earliest episode against the others, for the
     * premiere-context replay veto) runs when the detector first reads the hints, not before
     * every compare. The detector reads them in two places only (Detector.isReplay and
     * isSelfReplay), and only for a candidate group that already passed its gates, so a compare
     * that finds no such group never needs them. Round ZL: 380 s of compares over nine episodes,
     * nearly all answering "no"; on the 114 stored episodes the pass was 38% of all compare time
     * and run on demand all 366 compares gave identical answers (segments and notes) in 19% less
     * time, 24 to 32% less for a "no" on two or three neighbours. Off: the pass runs up front.
     */
    static volatile boolean SP105_LAZY_HINT = true;
    /** SP-105: hint passes asked for and actually run in this run (tests read them). */
    int sp105HintAsked, sp105HintRan;
    /** SP-105: the hint word of the last logged compare: hit, miss or skip (tests read it). */
    String sp105LastWord;
    private Detector.RetryMemo retryForRun;
    /** SP-58: fingerprint + result of the last guarded detect (skip identical re-detects). */
    private String sp58LastFp; private Detector.Result sp58LastRes;

    /** Marks a reference episode as read from a small copy: its duration check and the next releases to try when it is refused. */
    public void setSmallRef(String episodeId, OneAheadSmallRef.Entry entry) {
        if (episodeId != null && entry != null) smallRefs.put(episodeId, entry);
    }

    public OneAheadRunner(File storeDir, FeatureFetcher fetcher, DetectorFactory detectors,
                          PlaybackGuard guard, Clock clock) {
        this.storeDir = storeDir;
        this.sp41xDir = Sp41xHeard.dir(storeDir);
        this.features = new OneAheadStores.FeatureStore(new File(storeDir, "features"));
        this.results = new OneAheadStores.ResultStore(new File(storeDir, "results"));
        this.anchors = new AudioAnchor.Store(new File(storeDir, "anchors"));
        this.attempts = new OneAheadStores.AttemptLog(storeDir);
        this.detectorLangs = new OneAheadStores.DetectorLangStore(storeDir);
        this.fetcher = fetcher; this.detectors = detectors;
        this.guard = guard == null ? PlaybackGuard.NONE : guard;
        this.clock = clock == null ? () -> LocalDate.now().toString() : clock;
    }

    public OneAheadStores.FeatureStore features() { return features; }
    public OneAheadStores.ResultStore results() { return results; }
    public OneAheadStores.DetectorLangStore detectorLangs() { return detectorLangs; }
    public boolean attemptedToday(String episodeId) { return attempts.attemptedToday(episodeId, clock.today()); }
    /** True when this exact file may not start another try today: finished or already tried twice. */
    public boolean attemptedToday(String episodeId, long size, long hash) {
        return attempts.blockedToday(OneAheadStores.key(episodeId, size, hash), clock.today());
    }
    public Outcome last() { return last; }

    /** Types already proved from another release: they replace what the audio run finds for them. */
    void setBorrowed(List<OneAheadResult.Segment> segments, boolean weakIntro, double fileDuration) {
        borrowed = segments;
        borrowedIntroWeak = weakIntro;
        borrowedDuration = fileDuration;
    }

    /** False when borrowing already ran today for this episode; otherwise notes that it runs now. */
    boolean startBorrow(String episodeId) {
        String day = clock.today();
        if (attempts.attemptedToday("b:" + episodeId, day)) return false;
        attempts.mark("b:" + episodeId, "", day);
        return true;
    }

    ByteBudget borrowBudget() {
        return new ByteBudget(BORROW_CAP, 0, new ByteBudget(OneAheadPlanner.DAY_CAP, attempts.bytesToday(clock.today()), null));
    }

    /** One theme job reads episode windows plus a few songs, under the day's cap. */
    // 3 GB: the theme step estimates head (360 s) + tail (300 s) up front and refuses when that
    // exceeds this cap; at 500 MB every file above about 6 Mbit/s was refused before a byte was read.
    static final long THEME_CAP = 3_000_000_000L;

    ByteBudget themeBudget() {
        return new ByteBudget(THEME_CAP, 0, new ByteBudget(OneAheadPlanner.DAY_CAP, attempts.bytesToday(clock.today()), null));
    }

    void borrowSpent(long bytes) {
        borrowedBytes = bytes;
        attempts.addBytes(clock.today(), bytes);
    }

    void themeSpent(long bytes) {
        attempts.addBytes(clock.today(), bytes);
    }

    /** Records the file attempt for a theme run on a file the planner refused. */
    void markThemed(String episodeId, long size, long hash, String showId) {
        String day = clock.today();
        String key = OneAheadStores.key(episodeId, size, hash);
        attempts.mark(key, showId == null ? "" : showId.trim(), day);
    }

    /** Borrowed times alone are the result: nothing is left for the audio run to find. */
    Outcome keepBorrowed(String videoId, String showId, long size, long hash) throws IOException {
        OneAheadResult r = new OneAheadResult(videoId, size, hash, OneAheadResult.DETECTOR_VERSION);
        r.fileDurationSec = borrowedDuration;
        for (OneAheadResult.Segment s : borrowed) {
            // A weak intro stands only with the detector's intro behind it: without an audio
            // run there is nothing to agree with, so it is dropped here, never kept alone.
            if ("intro".equals(s.type) && borrowedIntroWeak) continue;
            r.segments.add(s);
        }
        if (r.segments.isEmpty()) return new Outcome(Status.NO_TIMES, "borrow-empty", null, borrowedBytes, 0);
        results.saveMerged(r);
        String day = clock.today();
        String key = OneAheadStores.key(videoId, size, hash);
        attempts.mark(key, showId == null ? "" : showId.trim(), day);
        attempts.markDone(key, day);
        return new Outcome(Status.DONE, "ok", r, borrowedBytes, 0);
    }

    /** Starts the single background worker; a second call while running is ignored. */
    public synchronized void start(final OneAheadPlanner.FileRef target,
                                   final List<OneAheadPlanner.FileRef> refs, final String showId) {
        if (worker != null && worker.isAlive()) return;
        worker = new Thread(() -> { last = runOnce(target, refs, showId); }, "one-ahead");
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.setDaemon(true);
        worker.start();
    }
    public void join() throws InterruptedException { Thread w = worker; if (w != null) w.join(); }

    /** Synchronous execution (the worker and tests call this directly). Never throws. */
    public Outcome runOnce(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> candidates, String showId) {
        return runOnce(target, candidates, showId, null);
    }

    /** Same run with same-episode proxy candidates (debrid-cached FileRefs, probed identity). Null disables proxy. */
    public Outcome runOnce(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> candidates,
                           String showId, List<OneAheadPlanner.FileRef> proxyRows) {
        if (target == null) return new Outcome(Status.REFUSED, OneAheadPlanner.Refusal.INVALID_TARGET.name(), null, 0, 0);
        showId = showId == null ? "" : showId.trim();
        String day = clock.today();
        String attemptKey = OneAheadStores.key(target.episodeId, target.fileSize, target.headHash);
        cancelSeen = false;
        playingHeadsPhase = false;
        lastHeadsClipped = false;
        lastHeadsNotes = new java.util.ArrayList<>();
        sp53DivertedIds.clear();
        sp53JobExt = null;
        bytesLogged = 0;
        synchronized (sp41eHeads) { sp41eHeads.clear(); } // first reads never leak into the next run (another target)
        sp284Early = null;
        sp301ReleaseWaveSlot(); sp67a2RefThread = null; sp67a2Ref2Thread = null; sp67a2Ref2Key = null; sp67a2Ref2Cancel = null; sp67a2Ordered = null; sp67a2OrderedDeduped = false; sp67a2OverlapActive = false; // SP-67a2 / SP-300: no overlap carries over
        sp67a2FailedKey = null; sp67a2FailedFailure = null; // SP-79: CancelGen stays monotonic across runs (no -1 reset)
        synchronized (sp77b2Lock) { // SP-77b2: no early prefetch carries over; the generation retires strays
            sp77b2Gen++;
            sp77b2Flying = null;
            sp77b2FlyingThread = null;
            sp77b2Kept = 0;
            sp77b2Spent = null; // a stray helper keeps its own ledger and merges it itself
            sp77b2Takeover = false;
            sp77b2StopLogged = false;
        }
        sp162PrefixOverride = sp162ReadSwitch(); // SP-162: one read per run
        if (sp162PrefixOverride > 0) safeLog("sp162 prefix switch sec=" + (int) Math.round(sp162PrefixSec()));
        sp77b2Thread = null;
        sp77b2ListMs = -1; sp77b2FirstMs = -1;
        lastSp77b2Line = null; lastSp77b2Takeover = null;
        setIntroSearch(false, -1L); // a previous run must never leave the bypass armed
        hintCache = null; lastHintHit = false;
        sp105HintAsked = 0; sp105HintRan = 0;
        sp58LastFp = null; sp58LastRes = null;
        retryForRun = new Detector.RetryMemo();
        sp178Target = null; sp178Gen++; // SP-178: per run
        runTargetEpisodeId = target.episodeId;
        sp76Evidence = 0;
        sp76Target = null;
        sp76RunsForTest = 0; sp285SkipsForTest = 0;
        sp167BlindRan = false; sp167Proven = false; sp167LastChance = false; sp167Waits = 0; sp167LineForTest = null;
        sp76Resampled.clear();
        sp76HeadRetryCache.clear();
        fastSeg = null;
        fastSegSource = OneAheadResult.SOURCE;
        sp344Src = null; // SP-344 (review): per run
        sp344Loader = null;
        fastEarlyDelivered = false;
        earlyStoredThisRun = false;
        proxyEarlyStoredThisRun = false;
        finalStoredThisRun = false;
        sp45ExtrasUsed = 0;
        sp69aExtrasUsed = 0;
        sp87ReplaceUsed = 0; lastSp87Line = null; sp87Lines.clear();
        sp87TriedIds.clear();
        sp205CrossUsed = 0; sp205CrossRound = false;
        sp204OtherUsed.set(0); sp204Asked.clear(); sp204Lines.clear(); sp204Hold = false;
        sp207Refused.clear(); sp207Taken.clear(); sp207Lines.clear();
        sp69aClipDrops = 0;
        sp69aTruncDrops = 0;
        sp69aDeadDrops = 0;
        sp69aHeavyKeys.clear();
        sp77fLogs.clear();
        sp95Logs.clear();
        sp42RunLogged = false;
        noRefsExit = false;
        fastHitStoredThisRun = false;
        sp280Song = null;
        fastHead = null;
        fastHeadFromLiveHead = false;
        fastHeadWant = "";
        fastHeadChannels = 0;
        sp292ProxyIntroEndSec = -1.0; sp292ProxyDurDiffSec = 0.0;
        fastPrefixKept = false;
        clearFastProxyHead();
        lastRefFailure = "none";
        failedProxyRefs.clear();
        sp201ResetLiveEarSeed();
        // SP-62 fix: the drop list survives a re-run for the same episode; a new episode clears it.
        String sp62Ep = target.episodeId;
        if (sp62DroppedEpisodeId == null ? sp62Ep != null : !sp62DroppedEpisodeId.equals(sp62Ep)) {
            sp62DroppedStandins.clear();
            sp62DroppedEpisodeId = sp62Ep;
        }
        lastProxyCandidateReason = null;
        lastEarlyPublishLog = null;
        lastSp90Line = null;
        sp90bLines.clear();
        lastPlayingFallbackLog = null;
        lastOverlapHeadLog = null;
        sp41xHeardWindows = 0; sp41xNetWindows = 0; sp41xLines.clear(); sp113Nom = Double.NaN; sp164Nom = Double.NaN;
        lastFastStart = null;
        lastFastStartDelayMs = -1L;
        lastFastTargetOnly = null;
        clearRunLang();
        pendingTextTarget = null;
        pendingTextDur = 0;
        cr19TextRan = false;
        runStartMs = System.currentTimeMillis();
        headsDoneFired = false;
        sp202WindowSignalled = false;
        runSnapshot = null;
        if (fetcher instanceof DemuxFeatureFetcher) {
            ((DemuxFeatureFetcher) fetcher).setPlanRuntimeSec(planRuntimeSec);
            if (target != null && target.fileSize > 0L) {
                ((DemuxFeatureFetcher) fetcher).setDirectTarget(target.fileSize, target.headHash);
            }
        }
        if (windows instanceof DemuxFeatureFetcher && windows != fetcher) {
            ((DemuxFeatureFetcher) windows).setPlanRuntimeSec(planRuntimeSec);
            if (target != null && target.fileSize > 0L) {
                ((DemuxFeatureFetcher) windows).setDirectTarget(target.fileSize, target.headHash);
            }
        }
        try {
            OneAheadResult loaded = results.load(target.videoId, target.fileSize, target.headHash);
            if (loaded != null) {
                OneAheadResult copy = new OneAheadResult(loaded.videoId, loaded.fileSize,
                        loaded.headHash, loaded.detectorVersion);
                copy.fileDurationSec = loaded.fileDurationSec;
                copy.introTight = loaded.introTight; // SP-354
                for (OneAheadResult.Segment s : loaded.segments) {
                    copy.segments.add(new OneAheadResult.Segment(s.type, s.start, s.end,
                            s.eofAgree, s.source, s.refCount, s.startTrough, s.provisional));
                }
                runSnapshot = copy;
            }
        } catch (RuntimeException ignored) {
            runSnapshot = null;
        }
        try {
            OneAheadPlanner.Usage usage = new OneAheadPlanner.Usage();
            usage.targetAttemptsToday = attempts.attemptsToday(attemptKey, day);
            usage.targetFinishedToday = attempts.finishedToday(attemptKey, day);
            usage.targetAttemptedToday = usage.targetFinishedToday || usage.targetAttemptsToday >= 2;
            // SP-323: the playing episode's own intro search after a finished run without an opening (once).
            if (usage.targetFinishedToday
                    && OneAheadGate.introSearchReopensToday(playingEpisode, runSnapshot, usage.targetAttemptsToday)) {
                usage.targetFinishedToday = false;
                usage.targetAttemptedToday = false;
                safeLog("sp323 intro search reopens today attempts=" + usage.targetAttemptsToday);
            }
            usage.showEpisodesToday = attempts.showEpisodesToday(showId == null ? "" : showId, day);
            usage.bytesToday = attempts.bytesToday(day);
            // SP-312: if a compact (~4 KB) audio anchor exists for another release of this episode,
            // try dual-edge audio-proof alignment on one target head read (or LiveHeadCache) with 0 neighbor reads.
            Outcome anchorOut = sp312TryAnchorAlign(target, showId, usage, day, attemptKey);
            if (anchorOut != null) return anchorOut;
            boolean needIntro = false;
            double fastSeasonMax = Double.NaN;
            if (playingEpisode) {
                // Fast pass first: a stored season template against a short progressive
                // head read, before the proxy and reference reads. A non-null outcome is
                // a cancel during that read; anything else leaves today's job untouched.
                // SP-14: the PLAYING episode's own intro search runs unpaced while its
                // opening is still unknown and the playhead is before the expected intro
                // (buffer health still wins inside the pace). Background reads stay paced.
                // Unknown season substitutes the fast-step window (240 s: FastIntro.STEP_SEC caps
                // there), never a flat 480 s and never inside seasonStoredMaxEnd (whose result
                // also sizes real read windows). Storage errors return -2 and fail closed (-1).
                // SP-31: fastPass uses the fast snapshot only (late rows serve tryProxy only).
                needIntro = !hasIntroAnswer(target);
                long rawExpMs = -1L;
                if (needIntro) {
                    fastSeasonMax = seasonStoredMaxEndOrErr(target,
                            target.language == null ? "" : target.language);
                    rawExpMs = expectedIntroEndMs(fastSeasonMax);
                }
                long fastWinMs = target.durationSec > 0 && Double.isFinite(target.durationSec)
                        ? Math.min(240_000L, (long) (target.durationSec * 1000.0)) : -1L;
                long expMs = clampIntroEndMs(rawExpMs, fastWinMs);
                setIntroSearch(needIntro, needIntro ? expMs : -1L);
                List<OneAheadPlanner.FileRef> fastProxy = proxyRows;
                List<OneAheadPlanner.FileRef> fastLive = proxyRows;
                try {
                    if (proxyRows != null) synchronized (proxyRows) { fastProxy = new ArrayList<>(proxyRows); }
                } catch (Throwable ignored) { fastProxy = proxyRows; }
                Outcome fastCancel;
                try {
                    fastCancel = fastPass(target, candidates, usage, fastProxy, fastLive, day);
                } finally {
                    // Unconditional: proxy/ref/tail reads below stay paced. The later
                    // target-head block re-derives need, so the conditional clear is redundant.
                    setIntroSearch(false, -1L);
                }
                if (fastCancel != null) return fastCancel;
                usage.bytesToday = attempts.bytesToday(day);
            }
            if (cr27CreditsSoon(target)) { // CR-27: the credits come before the opening nobody waits for
                bytesLogged = 0;
                cr19RunTextNow(target, target.durationSec, day, new ArrayList<ByteBudget>(),
                        new ByteBudget(OneAheadPlanner.DAY_CAP, attempts.bytesToday(day), null));
                if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", new ArrayList<ByteBudget>());
                bytesLogged = 0;
                usage.bytesToday = attempts.bytesToday(day);
            }
            // SP-31d: when fastPass never started (e.g. no-template) the background had no
            // read time to deliver: wait for it so tryProxy keeps its full probe window.
            // Fast jobs already overlapped probing with their reads, so no extra wait.
            // SP-77b2: neighbour heads start as soon as the reference list is known, beside
            // this wait; the target/stand-in head below still waits for the decision.
            if (playingEpisode && lastFastStart == null && lateProbes != null && !cancelSeen
                    && !guard.isCancelled()) {
                sp77b2StartEarly(target, candidates, usage, day, fastSeasonMax);
            }
            if (lastFastStart == null && lateProbes != null && !cancelSeen) {
                try {
                    OneAheadProxyProbe.Late lateW = lateProbes;
                    if (lateW != null && !lateW.done) lateW.await(OneAheadProxyProbe.PROBE_CAP_MS);
                } catch (Throwable ignored) { }
            }
            sp77b2AfterWait(day, usage);
            // SP-31: one locked snapshot for the whole proxy section (cut off the late
            // background first): the gate and tryProxy decide on the same rows and never
            // iterate the live list the background still appends to.
            List<OneAheadPlanner.FileRef> merged = cutOffAndCopy(proxyRows);
            // SP-76s gate (a): resolve evidence AFTER lateProbes awaited & cut off and proxyRows snapshotted.
            sp76Evidence = sp76ResolveEvidence(target, merged, sp76ProbeResult, lateProbes);
            sp76Target = target;
            sp280NextThemeFirst(target, merged, day); // SP-280: next job on a stand-in, cached song: the real head first
            if (usage != null) usage.bytesToday = attempts.bytesToday(day);
            if (!playingEpisode && cancelSeen) return noTimes("cancelled", new ArrayList<ByteBudget>());
            String earlySkip = OneAheadProxy.skipReason(target, merged, windows != null);
            // SP-50: a longer copy the 3 s gate refuses still proceeds when it fits the cap: the
            // two-window check in tryProxy decides. The pinned 3 s line above stays untouched.
            if (earlySkip != null && OneAheadProxy.skipReason(target, merged, windows != null,
                    OneAheadProxy.durationCapSec(target.durationSec)) != null) {
                proxySkipLog(earlySkip, merged, target);
            } else {
                Outcome px = tryProxy(target, candidates, showId, merged, usage, day, attemptKey);
                // The proxy logged what it read under its own budget list: later lists start from zero.
                bytesLogged = 0;
                if (px != null) {
                    if (px.status == Status.DONE && !cancelSeen) {
                        // The proxy answer is a detector answer like any other: the text scan follows it.
                        double dur = px.result != null && px.result.fileDurationSec > 0
                                ? px.result.fileDurationSec : target.durationSec;
                        if (deferTextScan) { cr19DeferPending(target, dur); return px; }
                        List<ByteBudget> tb = new ArrayList<>();
                        maybeTextScan(target, dur, day, tb,
                                new ByteBudget(OneAheadPlanner.DAY_CAP, attempts.bytesToday(day), null));
                        return new Outcome(px.status, px.reason, px.result, px.bytesFetched + used(tb), px.requests);
                    }
                    if (sp284Early != null && proxyEarlyStoredThisRun && earlyStoredThisRun && !finalStoredThisRun) {
                        sp211TakeBackProxyEarly(target);
                        sp284Early = null;
                    }
                    return px;
                }
                // SP-211 (review B2): the stand-in step ended without its final store, so what ITS early publish
                // stored this run is taken back and the direct pass starts clean (SP-206 and SP-211 publishes).
                if (proxyEarlyStoredThisRun && earlyStoredThisRun && !finalStoredThisRun) sp211TakeBackProxyEarly(target);
                clearRunLang();
                sp58Clear();
                sp201ResetLiveEarSeed();
                if (cancelSeen) return noTimes("cancelled", new ArrayList<>());
                usage.bytesToday = attempts.bytesToday(day);
            }
            // SP-41p: when no stand-in answered (or every tried stand-in failed) on a playing episode,
            // read one bounded, paced opening window of the playing file directly instead of stalling
            // up to 60 s in AsyncRefs with 0 bytes read. Stashed in fastHead so obtainPlayingTargetHead
            // reuses it with zero duplicate bytes once references arrive.
            long fallbackBytes = 0L;
            boolean refsKnownShort = OneAheadTrigger.refsReady(candidates)
                    && sp201ViableDirectRefEpisodes(candidates, target) < OneAheadPlanner.MIN_REFS;
            boolean fallbackEligible = playingEpisode && proxyRows != null && OneAheadProxy.eligible(target)
                    && !"setting".equals(earlySkip) && !hasIntroAnswer(target) && !refsKnownShort
                    && fastHead == null && !cancelSeen;
            if (fallbackEligible) {
                fallbackBytes = readPlayingFallbackOpening(target, usage, day, candidates);
                if (cancelSeen) return noTimes("cancelled", new ArrayList<ByteBudget>());
            }
            // SP-41w: when AsyncRefs is still running and no fallback ran, start reading the playing
            // target's first head window immediately instead of stalling on candidates.await().
            if (playingEpisode && !OneAheadTrigger.refsReady(candidates) && !fallbackEligible
                    && fastHead == null && !cancelSeen && !hasIntroAnswer(target)
                    && planner.targetOnlyRefusal(target, usage) == null) {
                fallbackBytes += preReadPlayingTargetHead(target, fastSeasonMax, usage, day);
                if (cancelSeen) return noTimes("cancelled", new ArrayList<ByteBudget>());
            }
            List<OneAheadPlanner.FileRef> initialCands = playingEpisode
                    ? OneAheadTrigger.awaitMinRefs(candidates, OneAheadPlanner.MIN_REFS) : candidates;
            initialCands = sp201FilterFailedProxyCands(initialCands);
            OneAheadPlanner.Outcome planned = planner.plan(target, initialCands, usage);
            if (!planned.ok()) {
                // Audio cannot help (too few references, or its own per-target, per-show, day or
                // request limits): the text scan has its own tries and slice, so it still gets its turn.
                // Only a target with no measured identity has nothing to key a text result to.
                long refused = fallbackBytes;
                if (planned.refusal != OneAheadPlanner.Refusal.INVALID_TARGET) {
                    if (deferTextScan && planned.refusal == OneAheadPlanner.Refusal.NO_REFS && !cr19CanRunAlone(target)) {
                        // Defer so the caller's theme-song step runs before the slow text scan.
                        pendingTextTarget = target;
                        pendingTextDur = target.durationSec;
                    } else {
                        bytesLogged = 0;
                        List<ByteBudget> tb = new ArrayList<>();
                        cr19ScanWhy = planned.refusal == OneAheadPlanner.Refusal.NO_REFS ? "no-refs" : "post-audio";
                        try {
                            textFallback(target, target.durationSec, day, tb,
                                    new ByteBudget(OneAheadPlanner.DAY_CAP, usage.bytesToday, null));
                        } finally {
                            cr19ScanWhy = "post-audio";
                        }
                        refused += used(tb);
                    }
                }
                noRefsExit = planned.refusal == OneAheadPlanner.Refusal.NO_REFS;
                return new Outcome(Status.REFUSED, planned.refusal.name(), null, refused, 0);
            }
            OneAheadPlanner.Plan plan = planned.plan;
            ByteBudget dayBudget = new ByteBudget(OneAheadPlanner.DAY_CAP, usage.bytesToday, null);
            // Per-file budgets under the shared day cap: each file may fetch up to FILE_CAP.
            List<ByteBudget> fileBudgets = new ArrayList<>();
            List<String> pins = new ArrayList<>();
            try {
                // A playing-episode job reads the target's head first (its tail follows in the heads phase).
                // A next-episode job with enough already-stored references also reads the target's full
                // head first (headSec, then mergeTail after early detection) so the opening is stored
                // before any tail byte is fetched.
                // The first window is season-sized when the same season already stored intro
                // results (max(240, latest+30), capped at 480; 240 fallback keeps old jobs identical).
                double seasonMax = !playingEpisode ? -1
                        : !Double.isNaN(fastSeasonMax) ? fastSeasonMax
                        : seasonStoredMaxEndOrErr(target,
                                target.language == null ? "" : target.language);
                double seasonMaxWin = seasonMax == -2.0 ? -1 : seasonMax;
                double fullTargetWindow = playingEpisode ? OneAheadPlanner.seasonFirstHeadSec(
                        plan.target.ref.durationSec, seasonMaxWin) : OneAheadPlanner.headSec(plan.target.ref.durationSec);
                double targetWindow = playingEpisode && !(seasonMaxWin > 0)
                        ? sp292FallbackHeadCap(fullTargetWindow, sp292ProxyIntroEndSec, sp292ProxyDurDiffSec)
                        : fullTargetWindow;
                boolean nextHeadsFirst = !playingEpisode && countStoredRefs(plan.refs) >= EARLY_PUBLISH_MIN_REFS;
                // SP-14: keep the intro-search bypass armed for the target head while its opening
                // is still unknown (fast pass may have delivered it just above); refs below stay paced.
                // Unknown season substitutes the actual read-window end (targetWindow, already
                // computed above: firstHeadSec for no stored intro, e.g. 150 s on a 600 s episode),
                // never a flat 480 s (which would fire for pos in [240 s, 480 s) past everything the
                // armed read can find) and never inside seasonStoredMaxEnd (whose result also sizes
                // real read windows).
                if (playingEpisode && needIntro && !earlyStoredThisRun && !fastEarlyDelivered && fastSeg == null) {
                    long headWinMs = targetWindow > 0 && Double.isFinite(targetWindow)
                            ? (long) (targetWindow * 1000.0) : -1L;
                    long seasonMs = expectedIntroEndMs(seasonMax);
                    long expMs = clampIntroEndMs(seasonMs, headWinMs);
                    setIntroSearch(true, expMs);
                } else if (playingEpisode) {
                    setIntroSearch(false, -1L);
                }
                EpisodeFeatures t;
                final Sp307MidProbe[] sp307DirectProbe = new Sp307MidProbe[1];
                if (playingEpisode) {
                    // SP-22: heads-phase guard for the playing-intro governor (int/p56 side).
                    // SP-67a2: start ordered ref #1 beside the target head read below.
                    // SP-307: zero-reconnect mid-stream 135 s check on unbroken 240 s Wave-1 streams.
                    final String sp307Pin = pinnedBefore(plan, plan.target.ref.episodeId);
                    playingHeadsPhase = true;
                    try {
                        sp67a2BeginTargetOverlap(plan, plan.target.ref, plan.target.ref.episodeId, seasonMaxWin,
                                fastEarlyDelivered, dayBudget, fileBudgets, true,
                                sp307DirectProbe,
                                mp -> sp307RunDirectCheck(mp, target, sp307Pin),
                                targetWindow);
                        t = obtainPlayingTargetHead(plan.target, targetWindow, fileBudgets, dayBudget, pins);
                        if (t != null && sp307DirectProbe[0] != null && !sp307DirectProbe[0].isChecked()
                                && !cancelSeen && !guard.isCancelled() && !sp54bCancelled()) {
                            sp307DirectProbe[0].offerBuilt(0, Sp307MidProbe.sliceHead(t, sp307DirectProbe[0].midSec));
                            if (sp307DirectProbe[0].hasSlot(0) && sp307DirectProbe[0].awaitBothRefsOrFinished(guard)) {
                                sp307DirectProbe[0].tryRunCheckOnMainThread(guard);
                            }
                        }
                    } finally {
                        sp307SetFetcherProbe(null);
                        playingHeadsPhase = false;
                        // SP-14: background reads (tails, references) stay paced even on a playing job.
                        if (playingEpisode) setIntroSearch(false, -1L);
                    }
                } else {
                    t = nextHeadsFirst
                            ? obtain(OneAheadPlanner.seasonHeadPlan(plan.target, targetWindow),
                                    newFileBudget(dayBudget, fileBudgets), pins)
                            : obtain(plan.target, newFileBudget(dayBudget, fileBudgets), pins);
                }
                fastHead = null;
                fastHeadFromLiveHead = false;
                logBytes(day, fileBudgets);
                if (t == null) {
                    // The reason was never logged (device 2026-11-21: two shows ended here with no trace).
                    safeLog("target read failed why=" + lastRefFailure + " vid=" + target.videoId);
                    Outcome o = noTimes("target-unavailable", fileBudgets);
                    if (!cancelSeen) {
                        attempts.mark(attemptKey, showId, day);
                        finishIfDone(attemptKey, day, o);
                        textFallback(plan.target.ref, plan.target.ref.durationSec, day, fileBudgets, dayBudget);
                    }
                    return o;
                }
                startRunLang(t);
                List<EpisodeFeatures> refs = new ArrayList<>();
                boolean refTempSeen = false;
                // Every planned reference (up to MAX_REFS = 5, already priced against the day cap).
                // The detector's composite, replay and edge guards were validated at five references;
                // at three they fall silent (bench, 5 rotations of 3: 370 s of story cut on tuned
                // shows, Mouse replays and the Mandalorian echo return; 0 s at five).
                // References already in the feature cache cost no download, so they load first
                // (storedFirst keeps the planner order inside each group). Once the cached ones
                // are in hand, and after every further reference is read, the detector runs on
                // what is available: a confirmed answer (shouldStopEarly) ends fetching, so the
                // stored episodes save whole downloads.
                // Stored upgrades first, then the premiere pin, then downloads lightest-first:
                // the pin still precedes every download, so publishing after one neighbour
                // still has it in hand (pinnedInHand) while free cached heads cost no fetch.
                String pinnedEp = pinnedBefore(plan, plan.target.ref.episodeId);
                String sp77aInitPin = pinnedEp;
                boolean sp77aPinCleared = false;
                // SP-67a2: the beside-target overlap's early order when it started, else today's order.
                boolean sp67cS1AlreadyDeduped = sp67a2Ordered != null && !sp67a2Ordered.isEmpty()
                        && sp67a2OrderedDeduped;
                List<OneAheadPlanner.FilePlan> ordered = sp67a2TakeOrdered(plan, pinnedEp, plan.target.ref.episodeId);
                // SP-67c S1: smallest good copy per neighbour (reorder only, never drops an episode).
                if (!sp67cS1AlreadyDeduped) ordered = sp67cS1DedupOrdered(ordered, plan.target.ref);
                // SP-77a: a deduped-away pin re-pins (hoisted) or clears, never holds on a dead pin.
                java.util.Set<String> sp77aDropped = new java.util.HashSet<>();
                if (pinnedEp != null
                        && !sp77aHasViableCopy(ordered, -1, refs, pinnedEp, plan.target.ref)) {
                    pinnedEp = sp77aOnDrop(pinnedEp, pinnedEp, "dedup", ordered, -1, refs, plan.target.ref, sp77aDropped);
                    sp77aPinCleared = sp77aInitPin != null && pinnedEp == null;
                }
                long sp67cS1StartMs = System.currentTimeMillis();
                Detector stopDetector = detectors.create(false);
                // One memo for the whole run: the checks, their hint passes and the final run compare the same pairs.
                Detector.PairMemo pairMemo = new Detector.PairMemo();
                stopDetector.pairMemo = pairMemo;
                stopDetector.retryMemo = retryForRun;
                Detector.Result stopFull = null;
                int cachedUsed = 0, savedFetches = 0;
                int headOi = 0; // ordered entries the heads-first phase already consumed (playing jobs only)
                final boolean sp307DirectPub = sp307DirectProbe[0] != null && sp307DirectProbe[0].isPublished();
                Detector.Segment earlyIntro = sp307DirectPub ? sp307DirectProbe[0].publishedIntro() : fastSeg; // the fast pass or SP-307 mid-probe stands until replaced below
                String earlySource = fastSeg != null ? fastSegSource : OneAheadResult.SOURCE;
                EpisodeFeatures[] preloaded = null;
                boolean sp63Stop = false; // SP-63 stop-not-yield: hopeless intro ends after credits work
                String sp63Why = null;
                boolean sp63ExtSpent = false; // SP-63: per-job extension byte cap spent (read after the ext loop)
                if (playingEpisode) {
                    // Heads first, progressive: read the first head window of every file, run the
                    // intro detection on heads alone and store + deliver a tight intro that ends
                    // clear of the window end at once. Anything else extends every head in hand to
                    // the extended window (only the unread part is fetched) and detects again;
                    // then read the tails and merge, so the loop below and the final detect see
                    // complete features with whatever head length was read.
                    List<OneAheadPlanner.FilePlan> headPlans = new ArrayList<>();
                    // SP-67c S1: true once the 2-prefix phase has grown (or had no prefixes).
                    boolean sp67cS1Extended = false;
                    playingHeadsPhase = true;
                    try {
                    double headWinEnd = t.head == null ? 0 : t.head.end();
                    lastHeadsClipped = false;
                    lastHeadsNotes = new java.util.ArrayList<>();
                    Detector.Segment lastHeadIntro = null;
                    Detector.Segment lastHeadPrev = null;
                    Detector.Segment prevSeenIntro = null;
                    boolean headExtend = false, headDecided = false;
                    // The fast pass already stored and delivered the opening from stored references:
                    // nothing is detected on heads here, but the references are still read the same
                    // way (first window, then tails), so stored first-window features are reused
                    // instead of being fetched again in full by the loop below.
                    if (fastEarlyDelivered) safeLog(headWindowLine(headWinEnd, earlyIntro, false, "none"));
                    sp77b2Stop("loop"); // SP-77b2: the loop adopts from here; no new early reads
                    sp178SetTarget(t); // SP-178
                    Thread pre = null; // SP-41e2: the partner head fetching beside this loop (or null)
                    int preOi = -1; // which ordered index the outstanding prefetch is for
                    int lightIntroRefsArmed = 0; // SP-41w: arm intro-search for first 2 light ref heads while healthy
                    long refIntroExpMs = playingIntroExpMs(targetWindow, seasonMax);
                    try {
                    for (int oi = 0; oi < ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS; oi++) {
                        // SP-67a2: join the beside-target ref #1 fetch here (the obtain below
                        // reuses its stash); a refused fetch stashes nothing and retries serially.
                        if (oi == 0 && sp67a2RefThread != null
                                && sp67a2JoinHead0(fileBudgets)) return noTimes("cancelled", fileBudgets);
                        boolean sp300Joined2 = false;
                        if (sp67a2Ref2Thread != null && sp67a2Ref2Key != null
                                && ordered.get(oi) != null && ordered.get(oi).ref != null
                                && sp67a2Ref2Key.equals(sp41eHeadKey(ordered.get(oi).ref))) {
                            sp300Joined2 = true;
                            if (sp67a2JoinHead2(fileBudgets)) return noTimes("cancelled", fileBudgets);
                        }
                        if (pre != null && preOi == oi) {
                            // SP-176: this neighbour's read is still in flight: the next neighbour's read starts now, beside
                            // it, not after it (two reads at a time as the pair rule allows; one reader sat idle here).
                            int[] sp176Oi = {-1};
                            Thread sp176Next = sp176StartNext(pre, ordered, oi, refs, fastEarlyDelivered, sp67cS1Extended,
                                    seasonMaxWin, dayBudget, fileBudgets, sp176Oi);
                            // The partner already stashed its head; the join only orders the reuse.
                            try { pre.join(); } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();
                                return noTimes("cancelled", fileBudgets);
                            }
                            pre = sp176Next;
                            preOi = sp176Oi[0];
                        }
                        // SP-67c S1: grow the first 2 usable 120 s prefixes to 240 s before reading
                        // neighbour #3. Break only when published or touches-end; otherwise continue
                        // the loop so neighbours #3..#5 read at 0-240 exactly as before slice 1
                        // (keeping SP-47, SP-39 guard 2, and failed-first-ref growth reachable).
                        if (!headDecided && !sp67cS1Extended && refs.size() >= SP67CS1_PREFIX_REFS
                                && !fastEarlyDelivered && earlyIntro == null
                                && !fastHitStoredThisRun && !sp54bCancelled()) {
                            sp67cS1Extended = true;
                            if (sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2) {
                                Sp67cS1GrowthOut go = sp67cS1GrowAndRedetect(target, t, refs, headPlans, pinnedEp, sp77aPinCleared,
                                        pairMemo, plan.target.ref, fileBudgets, dayBudget, pins, day,
                                        seasonMaxWin, headWinEnd, sp67cS1StartMs, lastHeadIntro, prevSeenIntro,
                                        oi < ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                                if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                                lastHeadIntro = go.lastIntro;
                                prevSeenIntro = go.prevIntro;
                                if (go.published != null) {
                                    earlyIntro = go.published;
                                    earlySource = go.publishedSource;
                                    headDecided = true;
                                    break;
                                }
                                if (go.extendNow) {
                                    headExtend = canExtendHead(t);
                                    safeLog(headWindowLine(headWinEnd, lastHeadIntro, headExtend, "touches-end"));
                                    headDecided = true;
                                    break;
                                }
                            }
                        }
                        headOi = oi + 1;
                        OneAheadPlanner.FilePlan rp = ordered.get(oi);
                        if (isFailedProxyRef(rp.ref)) {
                            safeLog("ref ep=" + rp.ref.episodeId + " bytes=0 secs=0 reason=proxy-failed cont="
                                    + rp.ref.container + " size=" + rp.ref.fileSize);
                            sp69aDeadDrops++;
                            drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                    oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                            if (sp54bCancelled() || cancelSeen) return noTimes("cancelled", fileBudgets);
                            String sp77aPrev = pinnedEp;
                            pinnedEp = sp77aOnDrop(pinnedEp, rp.ref.episodeId, "proxy-failed", ordered, oi, refs, plan.target.ref, sp77aDropped);
                            sp77aPinCleared = sp77aInitPin != null && pinnedEp == null;
                            Detector.Segment sp77aPub = earlyIntro == null && !headDecided && !fastEarlyDelivered && !fastHitStoredThisRun
                                    ? sp77aHeldAfterDrop(sp77aPrev, pinnedEp, sp77aPinCleared, lastHeadIntro, lastHeadPrev, refs, headWinEnd, pairMemo, plan.target.ref, target, t, headPlans, fileBudgets, dayBudget, pins, day, true, true) : null;
                            if (sp77aPub != null) { earlyIntro = lastHeadIntro = prevSeenIntro = sp77aPub; earlySource = OneAheadResult.SOURCE; headDecided = true; break; }
                            continue;
                        }
                        boolean wasCached = isCached(rp);
                        double sp67cS1FullWindow = OneAheadPlanner.seasonFirstHeadSec(rp.ref.durationSec, seasonMaxWin);
                        double refWindow = !sp67cS1Extended
                                ? sp67cS1PrefixSecs(refs.size(), sp67cS1FullWindow) : sp67cS1FullWindow;
                        boolean sp67cS1CurPrefix = sp67cS1IsPrefix(refWindow, sp67cS1FullWindow);
                        OneAheadPlanner.FilePlan sp67a2Probe0 =
                                oi == 0 ? sp67a2Ref1Plan(rp, refWindow) : null;
                        // SP-67a2 fix B1: the overlap already fetched this exact ref and failed:
                        // a non-retryable failure is reused with NO 2nd request (marked failed
                        // below); only a gate refusal/cancel retries once through obtain.
                        if (oi == 0 && sp67a2FailedKey != null && sp67a2Probe0 != null
                                && sp67a2FailedKey.equals(sp41eHeadKey(sp67a2Probe0.ref))) {
                            if (!sp67a2StashCovers(sp67a2Probe0, refWindow)
                                    && !sp67a2FailureRetryable(sp67a2FailedFailure)) {
                                lastRefFailure = sp67a2FailedFailure;
                                recordFailedProxyRef(rp.ref);
                                sp67a2FailedKey = null;
                                sp67a2FailedFailure = null;
                                if (lastRefFailure != null && lastRefFailure.contains("sp66")) sp69aClipDrops++;
                                else sp69aDeadDrops++;
                                drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                        oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                                if (sp54bCancelled() || cancelSeen) return noTimes("cancelled", fileBudgets);
                                String sp77aPrev = pinnedEp;
                                pinnedEp = sp77aOnDrop(pinnedEp, rp.ref.episodeId, lastRefFailure != null && lastRefFailure.contains("sp66") ? "sp66" : "dead", ordered, oi, refs, plan.target.ref, sp77aDropped);
                                sp77aPinCleared = sp77aInitPin != null && pinnedEp == null;
                                Detector.Segment sp77aPub = earlyIntro == null && !headDecided && !fastEarlyDelivered && !fastHitStoredThisRun
                                        ? sp77aHeldAfterDrop(sp77aPrev, pinnedEp, sp77aPinCleared, lastHeadIntro, lastHeadPrev, refs, headWinEnd, pairMemo, plan.target.ref, target, t, headPlans, fileBudgets, dayBudget, pins, day, true, true) : null;
                                if (sp77aPub != null) { earlyIntro = lastHeadIntro = prevSeenIntro = sp77aPub; earlySource = OneAheadResult.SOURCE; headDecided = true; break; }
                                continue;
                            }
                            sp67a2FailedKey = null;
                            sp67a2FailedFailure = null;
                        }
                        // SP-67a2 fix B3: oi==0 already covered by the stash needs no partner:
                        // oi==0 checks early-at-one without touching ref #2, so oi==1 genuinely
                        // pairs ref #2 + ref #3 (next-episode jobs never overlap: unchanged).
                        boolean sp67a2Covered0 = oi == 0 && playingEpisode && sp67a2Probe0 != null
                                && sp67a2StashCovers(sp67a2Probe0, refWindow);
                        // SP-41e2: read two references at a time: start the partner head BEFORE
                        // this read so both fetch at once; the next obtain reuses it from the run map.
                        int pj = sp67a2Covered0 ? -1 : sp41e2Partner(ordered, oi, refs.size(), fastEarlyDelivered);
                        // SP-300: ref #2 already covered by stash needs no partner (lets refs=2 detect cleanly before ref #3).
                        if (sp300Joined2 && playingEpisode && sp67a2StashCovers(sp67a2Ref1Plan(rp, refWindow), refWindow)) pj = -1;
                        // SP-67c S1: no 0-240 prefetch of ref #3 while the 2 leading prefixes are
                        // still being read or detected (only prefetch within the 2 prefixes
                        // until the 120->240 growth above has run).
                        boolean sp67cS1PrefetchHold = !sp67cS1Extended
                                && (refs.size() + 1 >= SP67CS1_PREFIX_REFS)
                                && (sp67cS1CurPrefix
                                        || sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2);
                        // SP-77b2 S5: a neighbour the helper flies or holds is free at its own
                        // index, so the pair takes the one after it; no partner at all while the
                        // helper flies another neighbour (its read is the second read already).
                        pj = sp77b2Partner(ordered, oi, pj);
                        if (pre == null && pj >= 0 && !sp67cS1PrefetchHold) {
                            OneAheadPlanner.FilePlan pr = ordered.get(pj);
                            double sp67cS1PjFull = OneAheadPlanner.seasonFirstHeadSec(pr.ref.durationSec, seasonMaxWin);
                            double sp67cS1PjWin = !sp67cS1Extended
                                    ? sp67cS1PrefixSecs(refs.size() + 1, sp67cS1PjFull) : sp67cS1PjFull;
                            pre = sp41e2Prefetch(pr,
                                    sp67cS1PjWin,
                                    newFileBudget(dayBudget, fileBudgets));
                            preOi = pj;
                        }
                        // SP-77b2 S1: only now wait for the helper's own fetch of this head (the
                        // partner above already reads beside it); the obtain below reuses its
                        // stash, and a failed early fetch stashed nothing: serial retry.
                        if (sp77b2JoinFlying(rp)) return noTimes("cancelled", fileBudgets);
                        boolean armRef = !wasCached && lightIntroRefsArmed < 2 && needIntro
                                && !earlyStoredThisRun && !fastEarlyDelivered && fastSeg == null
                                && isLightRef(rp.ref);
                        if (armRef) {
                            lightIntroRefsArmed++;
                            setIntroSearch(true, refIntroExpMs, "ref-head-" + lightIntroRefsArmed);
                        }
                        EpisodeFeatures r;
                        try {
                            OneAheadPlanner.FilePlan sp67cS1Plan = sp67cS1CurPrefix
                                    ? sp67cS1PrefixPlan(rp, refWindow)
                                    : OneAheadPlanner.seasonHeadPlan(rp, refWindow);
                            r = obtain(sp67cS1Plan,
                                    newFileBudget(dayBudget, fileBudgets), pins);
                        } finally {
                            if (armRef) setIntroSearch(false, -1L);
                        }
                        logBytes(day, fileBudgets);
                        if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                        if (r == null) {
                            if (lastRefFailure != null && lastRefFailure.contains("sp66")) sp69aClipDrops++;
                            else sp69aDeadDrops++;
                            drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                    oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                            if (sp54bCancelled() || cancelSeen) return noTimes("cancelled", fileBudgets);
                            String sp77aPrev = pinnedEp;
                            pinnedEp = sp77aOnDrop(pinnedEp, rp.ref.episodeId, lastRefFailure != null && lastRefFailure.contains("sp66") ? "sp66" : "dead", ordered, oi, refs, plan.target.ref, sp77aDropped);
                            sp77aPinCleared = sp77aInitPin != null && pinnedEp == null;
                            Detector.Segment sp77aPub = earlyIntro == null && !headDecided && !fastEarlyDelivered && !fastHitStoredThisRun
                                    ? sp77aHeldAfterDrop(sp77aPrev, pinnedEp, sp77aPinCleared, lastHeadIntro, lastHeadPrev, refs, headWinEnd, pairMemo, plan.target.ref, target, t, headPlans, fileBudgets, dayBudget, pins, day, true, true) : null;
                            if (sp77aPub != null) { earlyIntro = lastHeadIntro = prevSeenIntro = sp77aPub; earlySource = OneAheadResult.SOURCE; headDecided = true; break; }
                            continue;
                        }
                        if (sp62Truncated(r, t == null ? 0 : t.duration)) {
                            safeLog(String.format(java.util.Locale.US, "sp62 truncated role=ref:%d audio_end=%.1f stated=%.1f action=drop", refs.size(), r.audioEnd, r.duration));
                            sp69aTruncDrops++;
                            drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                    oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                            if (sp54bCancelled() || cancelSeen) return noTimes("cancelled", fileBudgets);
                            String sp77aPrev = pinnedEp;
                            pinnedEp = sp77aOnDrop(pinnedEp, rp.ref.episodeId, "sp62", ordered, oi, refs, plan.target.ref, sp77aDropped);
                            sp77aPinCleared = sp77aInitPin != null && pinnedEp == null;
                            Detector.Segment sp77aPub = earlyIntro == null && !headDecided && !fastEarlyDelivered && !fastHitStoredThisRun
                                    ? sp77aHeldAfterDrop(sp77aPrev, pinnedEp, sp77aPinCleared, lastHeadIntro, lastHeadPrev, refs, headWinEnd, pairMemo, plan.target.ref, target, t, headPlans, fileBudgets, dayBudget, pins, day, true, true) : null;
                            if (sp77aPub != null) { earlyIntro = lastHeadIntro = prevSeenIntro = sp77aPub; earlySource = OneAheadResult.SOURCE; headDecided = true; break; }
                            continue;
                        }
                        refs.add(r);
                        headPlans.add(rp);
                        if (wasCached) cachedUsed++;
                        if (refs.size() < EARLY_PUBLISH_MIN_REFS) {
                            drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                    oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                            continue;
                        }
                        if (fastEarlyDelivered || (sp307DirectPub && refs.size() >= EARLY_PUBLISH_MIN_REFS)) {
                            if (sp307DirectPub && !fastEarlyDelivered) safeLog(headWindowLine(headWinEnd, earlyIntro, false, "none"));
                            headDecided = true;
                            break;
                        }
                        // SP-67c S1: both 120 s prefixes in hand before the first prefix detect,
                        // so the two first reads stay 0-120 in parallel (never a 0-240 + 0-360 mix).
                        if (!sp67cS1Extended && refs.size() < SP67CS1_PREFIX_REFS
                                && sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2) {
                            drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                    oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                            // SP-77f: check 1st neighbour prefix on arrival (always waits on 1 ref; never buttons).
                            sp77fTryEarlyPrefix(target, t, refs, true,
                                    oi + 1 < ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS,
                                    pinnedInHand(refs, pinnedEp), null, headWinEnd);
                            continue;
                        }
                        // SP-301: ref #2 is already fetching/stashed beside target+ref#1 from Wave 1:
                        // skip the redundant refs=1 detect and join ref #2 immediately for refs=2.
                        if (refs.size() == 1 && sp67a2Ref2Thread != null && oi + 1 < ordered.size()) {
                            safeLog("sp301 defer-ref1-detect ep=" + rp.ref.episodeId);
                            drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                    oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                            continue;
                        }
                        // SP-54b: prompt restart cancels between reference detections.
                        if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                        long eh0 = System.currentTimeMillis();
                        String sp58FpArr = sp58Fingerprint(true, t, refs);
                        Detector.Result headRes = sp58Cached(sp58FpArr, "ext-direct");
                        if (headRes == null) { headRes = headsDetect(t, refs, pairMemo); sp58Store(sp58FpArr, headRes); }
                        // SP-54b: a cancel during headsDetect stores nothing below.
                        if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                        Detector.Segment intro = introOf(headRes);
                        lastHeadIntro = intro;
                        if (intro == null) {
                            // SP-49: one good neighbour is not outvoted by a silent neighbour.
                            if (refs.size() >= 2) {
                                List<Detector.Segment> singles = new ArrayList<>();
                                for (EpisodeFeatures sr : refs)
                                    singles.add(introOf(headsDetect(t,
                                            java.util.Collections.singletonList(sr), pairMemo)));
                                Sp49Decision sp49 = sp49Decide(headRes, singles, headWinEnd,
                                        refs, pinnedEp, java.util.Collections.<Detector.Segment>emptyList());
                                if (sp49.publish) {
                                    // The strict picture would publish: re-verify every
                                    // other neighbour with the base bounds before trusting
                                    // its silence (a short/loose/hash-only or truncated
                                    // match still counts as disagreeing).
                                    List<Detector.Segment> wide = new ArrayList<>();
                                    for (EpisodeFeatures sr : refs)
                                        wide.add(singleBaseBound(t, sr, pairMemo));
                                    sp49 = sp49Decide(headRes, singles, headWinEnd, refs, pinnedEp, wide);
                                }
                                safeLog(sp49Line(sp49.ref, sp49.span, sp49.action));
                                // SP-67c S1: single publish gate refuses any prefix-edge span.
                                // SP-77a fix 1: a cleared pin vetoes the single-good-neighbour promotion.
                                if (!sp77aPinCleared && sp49.publish && sp67cS1AllowPublish(sp49.span, refs)) {
                                    earlyIntro = sp49.span;
                                    earlySource = OneAheadResult.SOURCE;
                                    storeEarlyIntro(target, t, sp49.span);
                                    String line = detectEarlyLine(sp49.span,
                                            System.currentTimeMillis() - eh0, refs.size(), false);
                                    lastEarlyPublishLog = line;
                                    safeLog(line);
                                    safeLog(headWindowLine(headWinEnd, sp49.span, false, "none"));
                                    headDecided = true;
                                    if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                                    break;
                                }
                            }
                            // SP-77f: early identical-opening check only when intro == null and SP-49 did not publish.
                            Detector.Segment sp77fSeg = sp77fTryEarlyPrefix(target, t, refs,
                                    sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2 || canExtendHead(t),
                                    oi + 1 < ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS,
                                    pinnedInHand(refs, pinnedEp), headRes, headWinEnd);
                            if (sp77fSeg != null) {
                                earlyIntro = sp77fSeg;
                                earlySource = PrefixMatcher.SOURCE;
                                headDecided = true;
                                // SP-77fC3 Blocker 3a: the early skip is already stored (no delay),
                                // but the 120 s neighbour prefixes still grow to firstHeadSec so the
                                // final detect and the :1848 publish gate see real intros past 120 s.
                                try {
                                    if (sp67cS1GrowPrefixHeads(refs, headPlans, fileBudgets, dayBudget, pins, seasonMaxWin))
                                        sp67cS1Extended = true;
                                    logBytes(day, fileBudgets);
                                } catch (RuntimeException ignored) { }
                                break;
                            }
                            // SP-41e2: the match already runs on every arrival (headsDetect
                            // above); this line is its evidence while nothing is trusted yet.
                            safeLog(sp41e2DetectLine(refs.size(), "no-match"));
                            logSp42(headRes);
                            // SP-287: two dead neighbours suffice to replace them early without reading remaining dead copies first.
                            if (earlyIntro == null
                                    && refs.size() >= OneAheadSmallRef.SP87_EARLY_DEAD_MIN
                                    && sp87ReplaceUsed < OneAheadSmallRef.SP87_MAX_REPLACE
                                    && (sp67cS1Extended || sp67cS1RefPrefixEdge(refs) >= Double.POSITIVE_INFINITY / 2)
                                    && sp87ReplaceDeadCopies(t, refs, ordered, headPlans,
                                            plan.target.ref, pairMemo, fileBudgets, dayBudget, pins, day)) {
                                if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                                eh0 = System.currentTimeMillis();
                                headRes = headsDetect(t, refs, pairMemo);
                                if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                                intro = introOf(headRes);
                                lastHeadIntro = intro;
                            }
                            if (intro == null) {
                                drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                        oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                                continue;
                            }
                        }
                        Sp206EarlyGate sp206Gate = sp206DecideEarly(intro, t, refs, headPlans, pinnedEp,
                                sp77aPinCleared, pairMemo, plan.target.ref, fileBudgets, dayBudget,
                                pins, day, headWinEnd, eh0, true, lastHeadIntro, prevSeenIntro);
                        lastHeadIntro = sp206Gate.lastHeadIntro;
                        lastHeadPrev = sp206Gate.lastHeadPrev;
                        prevSeenIntro = sp206Gate.prevSeenIntro;
                        if (sp206Gate.publish) {
                            earlyIntro = sp206Gate.intro;
                            earlySource = OneAheadResult.SOURCE;
                            storeEarlyIntro(target, t, sp206Gate.intro);
                            String line = detectEarlyLine(sp206Gate.intro, System.currentTimeMillis() - eh0,
                                    refs.size(), sp206Gate.inner);
                            lastEarlyPublishLog = line;
                            safeLog(line);
                            safeLog(headWindowLine(headWinEnd, sp206Gate.intro, false, "none"));
                            headDecided = true;
                            if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                            break;
                        }
                        if (sp206Gate.touchesEndOrPrefix) {
                            // SP-67c S1: a prefix-edge span never jumps straight to the 480 ext;
                            // hold and let the 120->240 growth uncut it first.
                            if (!sp206Gate.sp67cS1Allow && !sp67cS1Extended) {
                                safeLog("detect-early intro=" + sp206Gate.span + " ms=" + (System.currentTimeMillis() - eh0)
                                        + " refs=" + refs.size() + " held=touches-end");
                                drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                        oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                                continue;
                            }
                            // Against the window end: it may be cut, and more first-window
                            // references cannot uncut it. Extend once HEAD_EXTEND_MIN_REFS are in hand.
                            if (refs.size() < HEAD_EXTEND_MIN_REFS) {
                                safeLog("detect-early intro=" + sp206Gate.span + " ms=" + (System.currentTimeMillis() - eh0)
                                        + " refs=" + refs.size() + " held=touches-end");
                                drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                        oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                                continue;
                            }
                            headExtend = canExtendHead(t);
                            safeLog(headWindowLine(headWinEnd, sp206Gate.intro, headExtend, "touches-end"));
                            headDecided = true;
                            break;
                        }
                        drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                    }
                    } finally { sp67a2CancelRef2IfAlive(); }
                    // SP-67c S1: post-loop 120->240 growth when the loop ended with <=2 refs still as prefixes.
                    if (!headDecided && !sp67cS1Extended && !fastEarlyDelivered && earlyIntro == null
                            && !fastHitStoredThisRun && !sp54bCancelled() && refs.size() >= 1
                            && sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2) {
                        sp67cS1Extended = true;
                        Sp67cS1GrowthOut go = sp67cS1GrowAndRedetect(target, t, refs, headPlans, pinnedEp, sp77aPinCleared,
                                pairMemo, plan.target.ref, fileBudgets, dayBudget, pins, day,
                                seasonMaxWin, headWinEnd, sp67cS1StartMs, lastHeadIntro, prevSeenIntro, false);
                        if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                        lastHeadIntro = go.lastIntro;
                        prevSeenIntro = go.prevIntro;
                        if (go.published != null) {
                            earlyIntro = go.published;
                            earlySource = go.publishedSource;
                            headDecided = true;
                        }
                    }
                    if (!headDecided && !fastEarlyDelivered && earlyIntro == null && !fastHitStoredThisRun) {
                        // SP-69a: dropped refs (clip/truncated/dead) that leave fewer than 2 usable
                        // fund replacement full-episode refs before the extension decision.
                        int sp69aBefore = refs.size();
                        boolean sp206Recovered = false;
                        long sp206Eh0 = System.currentTimeMillis();
                        sp69aFillRefs(refs, ordered, headPlans, plan.target.ref, fileBudgets, dayBudget, pins, day);
                        if (refs.size() >= OneAheadPlanner.MIN_REFS && refs.size() > sp69aBefore) {
                            // The fill may have unblocked detection: re-run it so a fresh
                            // null does not force a head extension for an intro inside 0-240 s.
                            sp206Eh0 = System.currentTimeMillis();
                            lastHeadIntro = introOf(headsDetect(t, refs, pairMemo));
                            sp206Recovered = true;
                        }
                        // SP-87: every neighbour in hand shares nothing with the playing episode:
                        // read them again from another release family before the extension decision.
                        if (lastHeadIntro == null && sp87ReplaceDeadCopies(t, refs, ordered, headPlans,
                                plan.target.ref, pairMemo, fileBudgets, dayBudget, pins, day)) {
                            if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                            sp206Eh0 = System.currentTimeMillis();
                            lastHeadIntro = introOf(headsDetect(t, refs, pairMemo));
                            sp206Recovered = true;
                        }
                        // SP-205b: neighbours still in another language are replaced each by itself.
                        if (lastHeadIntro == null && sp205ReplaceCrossDead(t, refs, ordered, headPlans,
                                plan.target.ref, pairMemo, fileBudgets, dayBudget, pins, day)) {
                            if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                            sp206Eh0 = System.currentTimeMillis();
                            lastHeadIntro = introOf(headsDetect(t, refs, pairMemo));
                            sp206Recovered = true;
                        }
                        if (sp206Recovered && sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                        if (sp206Recovered && lastHeadIntro != null) {
                            Sp206EarlyGate sp206Gate = sp206DecideEarly(lastHeadIntro, t, refs, headPlans,
                                    pinnedEp, sp77aPinCleared, pairMemo, plan.target.ref, fileBudgets,
                                    dayBudget, pins, day, headWinEnd, sp206Eh0, true, lastHeadIntro, prevSeenIntro);
                            lastHeadIntro = sp206Gate.lastHeadIntro;
                            lastHeadPrev = sp206Gate.lastHeadPrev;
                            prevSeenIntro = sp206Gate.prevSeenIntro;
                            if (sp206Gate.publish) {
                                earlyIntro = sp206Gate.intro;
                                earlySource = OneAheadResult.SOURCE;
                                storeEarlyIntro(target, t, sp206Gate.intro);
                                String line = detectEarlyLine(sp206Gate.intro,
                                        System.currentTimeMillis() - sp206Eh0, refs.size(), sp206Gate.inner);
                                lastEarlyPublishLog = line;
                                safeLog(line);
                                safeLog(headWindowLine(headWinEnd, sp206Gate.intro, false, "none"));
                                headDecided = true;
                                if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                            }
                        }
                        sp201SeedLiveEar(target, refs);
                        // SP-292 safety top-up (review F1/F2): when the playing-file head was capped below
                        // fullTargetWindow (240 s) and did not publish an early intro (including loose or refs<2),
                        // top up cleanly to fullTargetWindow before evaluating wantExtend / sp69 / headExtend.
                        if (!headDecided && playingEpisode && earlyIntro == null
                                && !fastEarlyDelivered && !fastHitStoredThisRun
                                && t != null && t.head != null
                                && t.head.end() < fullTargetWindow - 1.0
                                && (t.duration <= 0 || t.head.end() < t.duration - 1.0)) {
                            double topFrom = t.head.end();
                            double topTo = t.duration > 0 ? Math.min(fullTargetWindow, t.duration) : fullTargetWindow;
                            if (topTo > topFrom + 0.5) {
                                long topH0 = System.currentTimeMillis();
                                EpisodeFeatures xfTop = obtain(OneAheadPlanner.headExtendPlan(plan.target, topFrom, topTo),
                                        newFileBudget(dayBudget, fileBudgets), pins);
                                logBytes(day, fileBudgets);
                                if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                                if (xfTop != null && xfTop.head != null && xfTop.fileSize == t.fileSize
                                        && xfTop.headHash == t.headHash && sameDecodedTrack(t, xfTop)) {
                                    Track joinedTop = concatHead(t.head, xfTop.head);
                                    if (joinedTop != null && joinedTop.end() > topFrom + 0.5) {
                                        t = new EpisodeFeatures(t.id, t.fileSize, t.headHash, t.language,
                                                t.duration, t.audioEnd, plan.target.ref.finale, joinedTop,
                                                t.tail != null ? t.tail : xfTop.tail, t.langRule);
                                        headWinEnd = t.head.end();
                                        safeLog(String.format(java.util.Locale.US,
                                                "sp292 fallback-topup from_s=%.1f to_s=%.1f", topFrom, headWinEnd));
                                        Detector.Result topRes = headsDetect(t, refs, pairMemo);
                                        if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                                        Detector.Segment topIntro = introOf(topRes);
                                        if (topIntro != null) {
                                            Sp206EarlyGate topGate = sp206DecideEarly(topIntro, t, refs, headPlans,
                                                    pinnedEp, sp77aPinCleared, pairMemo, plan.target.ref, fileBudgets,
                                                    dayBudget, pins, day, headWinEnd, topH0, true, lastHeadIntro, prevSeenIntro);
                                            lastHeadIntro = topGate.lastHeadIntro;
                                            lastHeadPrev = topGate.lastHeadPrev;
                                            prevSeenIntro = topGate.prevSeenIntro;
                                            if (topGate.publish) {
                                                earlyIntro = topGate.intro;
                                                earlySource = OneAheadResult.SOURCE;
                                                storeEarlyIntro(target, t, topGate.intro);
                                                String topLine = detectEarlyLine(topGate.intro,
                                                        System.currentTimeMillis() - topH0, refs.size(), topGate.inner);
                                                lastEarlyPublishLog = topLine;
                                                safeLog(topLine);
                                                safeLog(headWindowLine(headWinEnd, topGate.intro, false, "none"));
                                                headDecided = true;
                                                if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                                            }
                                        } else {
                                            lastHeadIntro = null;
                                        }
                                    }
                                }
                            }
                        }
                        if (!headDecided) {
                            // Nothing settled in the first window extends only for none or touches-end
                            // (a loose span clear of the window end does not trigger an extension).
                            // SP-39 guard 2 lives in the oi loop above (never breaks at refs>=2 on
                            // plain none: the loop always fetches the 3rd reference) and in
                            // Detector.Result.clipped. The post-loop trigger stays today's, so an
                            // exhausted loop (all fetchable refs attempted, incl. failures) extends
                            // as before. A fast-pass stored intro (earlyIntro/fastHitStoredThisRun)
                            // is never overwritten here.
                            boolean wantExtend = shouldExtendHead(lastHeadIntro, headWinEnd)
                                    || (lastHeadIntro != null && !sp67cS1AllowPublish(lastHeadIntro, refs));
                            // SP-69b: a strong single rejected only by the window forces a bounded
                            // extension even with fewer than HEAD_EXTEND_MIN_REFS in hand (the seed
                            // makes the step refs-only, so only the cut refs grow).
                            boolean sp69 = lastHeadIntro == null && sp69SeedWindowCut(t, refs, pairMemo);
                            headExtend = wantExtend && (refs.size() >= HEAD_EXTEND_MIN_REFS && canExtendHead(t)
                                    || sp69 && !refs.isEmpty());
                            boolean sp348b = headExtend && sp348CrossOnly(refs, lastHeadIntro); // SP-348 (B)
                            if (sp348b) headExtend = false;
                            String why = sp348b ? "cross-lang-only" : headExtend
                                    ? (lastHeadIntro == null ? (lastHeadsClipped ? "clipped" : "none") : "touches-end")
                                    : !wantExtend ? "loose"
                                            : refs.size() < HEAD_EXTEND_MIN_REFS && !sp69 ? "refs<2" : "no-room";
                            safeLog(headWindowLine(headWinEnd, lastHeadIntro, headExtend, why));
                        }
                    }
                    sp202FirstWindowDone(target, earlyIntro != null || fastEarlyDelivered || fastHitStoredThisRun, headExtend);
                    ByteBudget extBudget = sp53JobBudget(dayBudget);
                    // SP-90: on a window-cut attempt, probe the lightest cut neighbour
                    // (only that neighbour, up to 360 s; the playing episode is never
                    // widened) before the full steps; a settled edge publishes below,
                    // otherwise the steps run unchanged from the grown heads.
                    if (headExtend) {
                        long sp90h0 = System.currentTimeMillis();
                        Sp90Out sp90 = sp90Attempt(t, refs, headPlans, plan.target.ref, pinnedEp, sp77aPinCleared,
                                pairMemo, lastHeadIntro, fileBudgets, dayBudget, extBudget, pins, day);
                        if (sp54bCancelled() || cancelSeen || guard.isCancelled())
                            return noTimes("cancelled", fileBudgets);
                        if (sp90 != null && sp90.span != null) {
                            t = sp90.target;
                            lastHeadIntro = sp90.headIntro;
                            Detector.Segment sp90in = sp90.span;
                            boolean sp90tight = tightIntro(sp90in);
                            boolean sp90inner = !sp90tight && innerIntro(sp90in, null);
                            String sp90span = String.format(java.util.Locale.US, "%.1f-%.1f",
                                    sp90in.start, sp90in.end);
                            if (!pinnedInHand(refs, pinnedEp)
                                    || !sp77aClearedOk(sp77aPinCleared, refs, sp90in, sp90tight, sp90inner)) {
                                safeLog("detect-early intro=" + sp90span + " ms="
                                        + (System.currentTimeMillis() - sp90h0)
                                        + " refs=" + refs.size() + " held=pinned");
                            } else {
                                earlyIntro = sp90in;
                                earlySource = OneAheadResult.SOURCE;
                                storeEarlyIntro(target, t, sp90in);
                                String sp90line = detectEarlyLine(sp90in,
                                        System.currentTimeMillis() - sp90h0, refs.size(), sp90inner);
                                lastEarlyPublishLog = sp90line;
                                safeLog(sp90line);
                                if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                            }
                            headExtend = false;
                        }
                    }
                    for (int extStep = 0; extStep < 2 && headExtend; extStep++) {
                        double prevEnd = t.head == null ? 0 : t.head.end();
                        boolean allowLate = OneAheadPlanner.nextHeadSec(t.duration, prevEnd)
                                > OneAheadPlanner.HEAD_EXTENDED_SEC;
                        if (!sp39StepGate(t, plan.target.ref, headPlans, prevEnd, dayBudget)) { headExtend = false; break; }
                        // SP-56: a reference-side-only clip never uncuts by growing the target
                        // (a heavy same-copy target skips, then the plain-none break fires): skip
                        // the target read and extend only the clip-cut references, then re-detect.
                        boolean sp56RefsOnly = lastHeadsClipped && sp39RefSideClipOnly(lastHeadIntro, lastHeadsNotes,
                                t.head == null ? 0 : t.head.end());
                        safeLog(sp56Line(lastHeadsNotes, sp56RefsOnly ? "refs-only" : "normal"));
                        // SP-106: the first neighbour's read runs beside the playing file's read (2 at a time).
                        if (!sp56RefsOnly) sp106Pair(plan.target, t, sp39HasLightRef(refs), -1, refs, headPlans, null, allowLate, fileBudgets, dayBudget, extBudget);
                        if (!sp56RefsOnly) t = extendHead(plan.target, t, allowLate, "target", sp39HasLightRef(refs), fileBudgets, dayBudget, extBudget, pins);
                        logBytes(day, fileBudgets);
                        if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                        if (!sp56RefsOnly && t.head != null && !(t.head.end() > prevEnd + 0.5)
                                && lastHeadIntro == null && !lastHeadsClipped) break;
                        // CFX2: touches-end / target-side-clipped failures break too.
                        if (!sp56RefsOnly && t.head != null && !(t.head.end() > prevEnd + 0.5)
                                && !sp39RefSideClipOnly(lastHeadIntro, lastHeadsNotes, t.head.end())) break;
                        boolean refGrew = false;
                        java.util.Set<Integer> sp56Only = sp56RefsOnly ? sp56ClipIndices(lastHeadsNotes, refs.size()) : null;
                        for (int i = 0; i < refs.size(); i++) {
                            sp106Turn(i, refs, headPlans, sp56Only, allowLate, fileBudgets, dayBudget, extBudget, pins); // SP-106
                            if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                            if (sp56Only != null && !sp56Only.contains(i)) continue;
                            double before = refs.get(i) == null || refs.get(i).head == null ? 0 : refs.get(i).head.end();
                            refs.set(i, extendHead(headPlans.get(i), refs.get(i), allowLate, "ref:" + i, false, fileBudgets, dayBudget, extBudget, pins));
                            sp106Recharge(); // SP-106
                            double after = refs.get(i) == null || refs.get(i).head == null ? 0 : refs.get(i).head.end();
                            if (after > before + 0.5) refGrew = true;
                            logBytes(day, fileBudgets);
                        }
                        if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                        if (sp56RefsOnly && !refGrew) break;
                        headExtend = false;
                        if (refs.size() >= HEAD_EXTEND_MIN_REFS) {
                            long eh0 = System.currentTimeMillis();
                            String sp58Fp = sp58Fingerprint(true, t, refs);
                            Detector.Result headRes = sp58Cached(sp58Fp, "ext-direct");
                            if (headRes == null) { headRes = headsDetect(t, refs, pairMemo); sp58Store(sp58Fp, headRes); }
                            // SP-54b: a cancel during headsDetect stores nothing below.
                            if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                            Detector.Segment intro = introOf(headRes);
                            lastHeadIntro = intro;
                            double extWinEnd = t.head == null ? 0 : t.head.end();
                            // SP-67c S1: extension-phase log (240->480 as today; 120->240 logged above).
                            safeLog(sp67cS1PrefixLine(target.videoId, refs.size(),
                                    (int) Math.round(extWinEnd), intro,
                                    System.currentTimeMillis() - sp67cS1StartMs));
                            if (intro == null) {
                                logSp42(headRes);
                                // SP-47/49 parity: an extended-head none faces the same SP-49
                                // decision as a normal early detect — the extended headRes notes,
                                // per-ref 1-ref singles, base-bounds re-verification, and the
                                // carried prevSeenIntro upstream (the ext loop never resets it).
                                if (refs.size() >= 2) {
                                    List<Detector.Segment> singles = new ArrayList<>();
                                    for (EpisodeFeatures sr : refs)
                                        singles.add(introOf(headsDetect(t,
                                                java.util.Collections.singletonList(sr), pairMemo)));
                                    Sp49Decision sp49 = sp49Decide(headRes, singles, extWinEnd,
                                            refs, pinnedEp, java.util.Collections.<Detector.Segment>emptyList());
                                    if (sp49.publish) {
                                        List<Detector.Segment> wide = new ArrayList<>();
                                        for (EpisodeFeatures sr : refs)
                                            wide.add(singleBaseBound(t, sr, pairMemo));
                                        sp49 = sp49Decide(headRes, singles, extWinEnd, refs, pinnedEp, wide);
                                    }
                                    safeLog(sp49Line(sp49.ref, sp49.span, sp49.action));
                                    // SP-77a fix 1: a cleared pin vetoes the single-good-neighbour promotion.
                                    if (!sp77aPinCleared && sp49.publish && sp67cS1AllowPublish(sp49.span, refs)) {
                                        earlyIntro = sp49.span;
                                        earlySource = OneAheadResult.SOURCE;
                                        storeEarlyIntro(target, t, sp49.span);
                                        String line = detectEarlyLine(sp49.span,
                                                System.currentTimeMillis() - eh0, refs.size(), false);
                                        lastEarlyPublishLog = line;
                                        safeLog(line);
                                        safeLog(headWindowLine(extWinEnd, sp49.span, false, "none"));
                                        if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                                        break; // published: no further extension, like headDecided + break up-loop.
                                    }
                                }
                                // SP-77f: re-check identical opening after 240->480 extension only when intro == null and SP-49 did not publish.
                                Detector.Segment sp77fSegExt = sp77fTryEarlyPrefix(target, t, refs,
                                        sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2 || (extStep == 0 && canExtendHead(t)),
                                        headOi < ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS,
                                        pinnedInHand(refs, pinnedEp), headRes, extWinEnd);
                                if (sp77fSegExt != null) {
                                    earlyIntro = sp77fSegExt;
                                    earlySource = PrefixMatcher.SOURCE;
                                    break;
                                }
                            }
                            // SP-53b: re-check the limiting neighbour first (held skips every publish;
                            // same publish eligibility as D1/P1: an ineligible span diverts nothing).
                            Sp53Divert sp53dv = null;
                            if (intro != null && (tightIntro(intro) || innerIntro(intro, null))
                                    && !touchesHeadEnd(intro, extWinEnd)
                                    && sp67cS1AllowPublish(intro, refs)
                                    && pinnedInHand(refs, pinnedEp)
                                    && sp77aClearedOk(sp77aPinCleared, refs, intro, tightIntro(intro), innerIntro(intro, null)))
                                sp53dv = sp53DivertRecheck(t, refs, headPlans, intro, extWinEnd,
                                        pinnedEp, null, pairMemo, plan.target.ref,
                                        fileBudgets, dayBudget, extBudget, pins, day);
                            boolean sp53held = sp53dv != null && sp53dv.diverted && sp53dv.span == null;
                            if (sp53dv != null && sp53dv.diverted && sp53dv.span != null) intro = sp53dv.span;
                            if (sp53held) {
                                sp53LogHold(intro, refs.size(), eh0);
                            } else {
                            boolean tight = tightIntro(intro);
                            boolean inner = !tight && innerIntro(intro, null);
                            boolean sp67cS1AllowExt = sp67cS1AllowPublish(intro, refs);
                            boolean settled = intro != null && (tight || inner) && !touchesHeadEnd(intro, extWinEnd)
                                    && sp67cS1AllowExt;
                            if (settled) {
                                String span = String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
                                if (!pinnedInHand(refs, pinnedEp)
                                        || !sp77aClearedOk(sp77aPinCleared, refs, intro, tight, inner)) {
                                    safeLog("detect-early intro=" + span + " ms=" + (System.currentTimeMillis() - eh0)
                                            + " refs=" + refs.size() + " held=pinned");
                                } else {
                                    earlyIntro = intro;
                                    earlySource = OneAheadResult.SOURCE;
                                    storeEarlyIntro(target, t, intro);
                                    String line = detectEarlyLine(intro, System.currentTimeMillis() - eh0, refs.size(), inner);
                                    lastEarlyPublishLog = line;
                                    safeLog(line);
                                    if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                                }
                            } else if (!sp77aPinCleared && intro != null && sp47Decide(intro, extWinEnd,
                                    pinnedInHand(refs, pinnedEp), refs.size(), prevSeenIntro)
                                    && sp67cS1AllowExt) {
                                // SP-47/49 parity: an extended-head loose span faces the same SP-47
                                // rule as a normal early detect — same carried prevSeenIntro, so the
                                // stability gate agrees; inner is false here exactly as there.
                                safeLog(sp47LooseLine(intro, true));
                                earlyIntro = intro;
                                earlySource = OneAheadResult.SOURCE;
                                storeEarlyIntro(target, t, intro);
                                String line = detectEarlyLine(intro, System.currentTimeMillis() - eh0, refs.size(), inner);
                                lastEarlyPublishLog = line;
                                safeLog(line);
                                safeLog(headWindowLine(extWinEnd, intro, false, "none"));
                                if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                            } else if (extStep == 0 && (extWinEnd > prevEnd + 0.5
                                    || (sp56RefsOnly && refGrew
                                            && !sp39RefSideClipOnly(intro, lastHeadsNotes, extWinEnd)))
                                    && canExtendHead(t)
                                    && (shouldExtendHead(intro, extWinEnd) || (intro != null && !sp67cS1AllowExt))) {
                                headExtend = true;
                                String why = intro == null
                                        ? (headRes != null && headRes.clipped ? "clipped" : "none") : "touches-end";
                                safeLog(headWindowLine(extWinEnd, intro, true, why));
                            } else if (intro != null) {
                                String span = String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
                                if (extStep == 0 && extWinEnd > prevEnd + 0.5 && canExtendHead(t)
                                        && !shouldExtendHead(intro, extWinEnd) && sp67cS1AllowExt) {
                                    safeLog(headWindowLine(extWinEnd, intro, false, "loose"));
                                }
                                // Still loose, or against the extended end: held, never stored.
                                safeLog("detect-early intro=" + span + " ms=" + (System.currentTimeMillis() - eh0)
                                        + " refs=" + refs.size() + " held=button-only");
                            }
                            }
                        }
                    }
                    // SP-344: the theme matcher on the playing file's head the compare read past the fast pass's last step
                    if (earlyIntro == null && !fastEarlyDelivered && !fastHitStoredThisRun && !earlyStoredThisRun
                            && lastHeadIntro == null
                            && sp344SecondWindow(target, plan.target.ref, t, false, fileBudgets, dayBudget, day)) {
                        earlyIntro = fastSeg; // as when the fast pass delivers: the final keeps or drops it by the same rules
                        earlySource = fastSegSource;
                    }
                    if (cancelSeen) return noTimes("cancelled", fileBudgets);
                    // SP-211: a loose opening every head window held goes out now (SP-206's store call) when the
                    // final pass's intro-side rules already pass on what is in hand; else it stays held as before.
                    if (earlyIntro == null && !fastEarlyDelivered && !fastHitStoredThisRun && !earlyStoredThisRun) {
                        long sp211h0 = System.currentTimeMillis();
                        Detector.Segment sp211 = sp211HeldEarly(t, refs, lastHeadIntro, pinnedEp, sp77aPinCleared,
                                pairMemo, plan.target.ref, candidates, ordered, headOi, false);
                        if (sp211 != null && !sp54bCancelled() && !cancelSeen && !guard.isCancelled()) {
                            storeEarlyIntro(target, t, sp211);
                            long sp211Ph = sp211PlayheadMs();
                            safeLog(sp211Line(sp211, lastEarlyStored ? "publish" : "hold", lastEarlyStored ? "ok" : "store",
                                    sp211Ph < 0 ? Double.NaN : sp211.start - sp211Ph / 1000.0));
                            if (lastEarlyStored) {
                                earlyIntro = sp211;
                                earlySource = OneAheadResult.SOURCE;
                                lastEarlyPublishLog = detectEarlyLine(sp211, System.currentTimeMillis() - sp211h0, refs.size(), false);
                                safeLog(lastEarlyPublishLog);
                                if (earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                            }
                        }
                    }
                    sp63ExtSpent = extBudget.remaining() <= 0L;
                    } finally {
                        sp106Drop(); // SP-106: every exit of the steps (break, return, throw) ends a partner read
                        playingHeadsPhase = false;
                    }
                    sp201SeedLiveEar(target, refs);
                    fireHeadsDone(target, earlyIntro);
                    cr19RunTextNow(plan.target.ref, t.duration > 0 ? t.duration : target.durationSec, day, fileBudgets, dayBudget);
                    t = mergeTail(plan.target, t, fileBudgets, dayBudget, pins);
                    logBytes(day, fileBudgets);
                    for (int i = 0; i < refs.size(); i++) {
                        refs.set(i, mergeTail(headPlans.get(i), refs.get(i), fileBudgets, dayBudget, pins));
                        logBytes(day, fileBudgets);
                    }
                    // SP-54b: a cancel during tail/credits work stores nothing below.
                    if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                    drainIncrementalRefs(plan.target.ref, candidates, ordered, true);
                    // SP-63 stop-not-yield: a hopeless intro search ends after credits work, so the
                    // queued same-show next job runs at once. The step gate is only asked when the
                    // geometry still allows (no double log in the hopeless case).
                    double sp63HeadEnd = t.head == null ? 0 : t.head.end();
                    boolean sp63CanExtend = canExtendHead(t);
                    boolean sp63GateAllows = !sp63CanExtend
                            || sp39StepGate(t, plan.target.ref, headPlans, sp63HeadEnd, dayBudget);
                    long sp63Ph = -1L;
                    try { AdaptivePace ap63 = introPace; sp63Ph = ap63 == null ? -1L : ap63.playheadMs(); } catch (RuntimeException ignored) { }
                    sp63Why = sp63HopelessWhy(sp63CanExtend, sp63GateAllows,
                            sp63ExtSpent,
                            sp63Ph, streamPickMs, System.currentTimeMillis(),
                            t.duration, sp63HeadEnd, OneAheadTrigger.refsReady(candidates));
                    sp63Stop = sp63Why != null && refs.size() >= 2 && !cancelSeen && !guard.isCancelled()
                            && OneAheadTrigger.sp63NextQueued(target.videoId);
                    // Both types already agreed by two references: fetching the rest cannot be required.
                    if (!sp63Stop && refs.size() >= EARLY_STOP_MIN_REFS && refs.size() < OneAheadPlanner.MAX_REFS
                            && headOi < ordered.size()) {
                        long d0 = System.currentTimeMillis();
                        int[] m0 = memoMarks(pairMemo);
                        String sp58Fp = sp58Fingerprint(false, t, refs);
                        stopFull = sp58Cached(sp58Fp, "check-direct");
                        if (stopFull == null) { stopFull = sp76StopDetect(stopDetector, t, refs, hintPass(t, refs, pairMemo), pairMemo); sp58Store(sp58Fp, stopFull); }
                        safeLog("detect-check refs=" + refs.size() + " ms=" + (System.currentTimeMillis() - d0)
                                + memoLine(pairMemo, m0));
                        if (introOf(stopFull) == null) logSp42(stopFull); else sp190LogFound(stopFull);
                        if (shouldStopCheap(refs.size(), isCached(ordered.get(headOi)), stopFull)) {
                            for (int j = headOi; j < ordered.size(); j++)
                                if (!isCached(ordered.get(j))) savedFetches++;
                            safeLog("early-stop refs=" + refs.size() + " cached=" + cachedUsed
                                    + " saved_fetches=" + savedFetches);
                            headOi = ordered.size();
                        }
                    }
                } else if (nextHeadsFirst) {
                    preloaded = new EpisodeFeatures[ordered.size()];
                    earlyIntro = tryNextEarlyDetect(target, t, ordered, pinnedEp, pairMemo, pins, preloaded,
                            fileBudgets, dayBudget, day);
                    if (earlyIntro != null) earlySource = OneAheadResult.SOURCE;
                    if (!cancelSeen) {
                        t = mergeTail(plan.target, t, fileBudgets, dayBudget, pins);
                        logBytes(day, fileBudgets);
                    }
                    if (cancelSeen) return noTimes("cancelled", fileBudgets);
                }
                for (int oi = 0; !sp63Stop && oi < ordered.size(); oi++) {
                    if (refs.size() >= OneAheadPlanner.MAX_REFS) break;
                    OneAheadPlanner.FilePlan rp = ordered.get(oi);
                    if (oi < headOi) continue; // already read (and merged) by the heads-first phase
                    // SP-69a: never re-add a ref already in hand (the replacement extra).
                    if (rp != null && rp.ref != null && sp53RefsContainId(refs, rp.ref.episodeId)) continue;
                    if (isFailedProxyRef(rp.ref)) {
                        safeLog("ref ep=" + rp.ref.episodeId + " bytes=0 secs=0 reason=proxy-failed cont="
                                + rp.ref.container + " size=" + rp.ref.fileSize);
                        continue;
                    }
                    long b0 = used(fileBudgets);
                    long t0 = System.currentTimeMillis();
                    boolean wasCached = isCached(rp);
                    EpisodeFeatures r = preloaded != null && preloaded[oi] != null
                            ? noteDuration(preloaded[oi])
                            : obtain(rp, newFileBudget(dayBudget, fileBudgets), pins);
                    if (r == null && lastNoTrackWant != null)
                        safeLog(refSkipLine(lastNoTrackWant, rp.ref.episodeId));
                    logBytes(day, fileBudgets);
                    long secs = (System.currentTimeMillis() - t0) / 1000L;
                    String why = r != null ? "ok" : lastRefFailure;
                    if (r == null && lastRefTemporary()) refTempSeen = true;
                    safeLog("ref ep=" + rp.ref.episodeId + " bytes=" + (used(fileBudgets) - b0)
                            + " secs=" + secs + " reason=" + why + " cont=" + rp.ref.container
                            + " size=" + rp.ref.fileSize);
                    // SP-54b: prompt restart cancels between reference detections.
                    if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                    if (r == null) continue;
                    if (sp62Truncated(r, t == null ? 0 : t.duration)) {
                        safeLog(String.format(java.util.Locale.US, "sp62 truncated role=ref:%d audio_end=%.1f stated=%.1f action=drop", refs.size(), r.audioEnd, r.duration));
                        continue;
                    }
                    refs.add(r);
                    if (wasCached) cachedUsed++;
                    if (refs.size() < EARLY_STOP_MIN_REFS && refs.size() < OneAheadPlanner.MAX_REFS
                            && oi + 1 < ordered.size()) {
                        // SP-41e2: match after EACH reference (was: only from EARLY_STOP_MIN_REFS).
                        // The stop rule below is unchanged, so every trust rule still holds.
                        long sd0 = System.currentTimeMillis();
                        int[] sm0 = memoMarks(pairMemo);
                        Detector.Result early = sp76StopDetect(stopDetector, t, refs, hintPass(t, refs, pairMemo), pairMemo);
                        safeLog(sp41e2DetectLine(refs.size(), sp41e2Result(early, false))
                                + " ms=" + (System.currentTimeMillis() - sd0) + memoLine(pairMemo, sm0));
                        if (introOf(early) == null) logSp42(early); else sp190LogFound(early);
                    }
                    if (refs.size() < EARLY_STOP_MIN_REFS || refs.size() >= OneAheadPlanner.MAX_REFS
                            || oi + 1 >= ordered.size()) continue;
                    long d0 = System.currentTimeMillis();
                    int[] m0 = memoMarks(pairMemo);
                    String sp58FpLoop = sp58Fingerprint(false, t, refs);
                    stopFull = sp58Cached(sp58FpLoop, "check-direct");
                    if (stopFull == null) { stopFull = sp76StopDetect(stopDetector, t, refs, hintPass(t, refs, pairMemo), pairMemo); sp58Store(sp58FpLoop, stopFull); }
                    safeLog("detect-check refs=" + refs.size() + " ms=" + (System.currentTimeMillis() - d0)
                            + memoLine(pairMemo, m0));
                    if (shouldStopCheap(refs.size(), isCached(ordered.get(oi + 1)), stopFull)) {
                        for (int j = oi + 1; j < ordered.size(); j++)
                            if (!isCached(ordered.get(j))) savedFetches++;
                        safeLog("early-stop refs=" + refs.size() + " cached=" + cachedUsed
                                + " saved_fetches=" + savedFetches);
                        safeLog(sp41e2DetectLine(refs.size(), sp41e2Result(stopFull, true)));
                        break;
                    }
                }
                if (refs.size() < 2) {
                    Outcome o = noTimes("refs-lost:" + lastRefFailure, fileBudgets);
                    attempts.mark(attemptKey, showId, day);
                    if (!refTempSeen) finishIfDone(attemptKey, day, o);
                    // Fewer than two references: no audio answer, the text scan still gets its turn.
                    if (!cancelSeen) textFallback(plan.target.ref, t.duration, day, fileBudgets, dayBudget);
                    return o;
                }
                awaitPlayback();
                if (guard.isCancelled() || !HeapGate.fits(HeapGate.DETECT_BYTES)) return noTimes("cancelled", fileBudgets);
                long dFinal0 = System.currentTimeMillis();
                int[] mFinal0 = memoMarks(pairMemo);
                int[] rmFinal0 = new int[]{retryForRun.hits, retryForRun.misses};
                java.util.Map<String, double[]> hints = hintPass(t, refs, pairMemo);
                boolean hhFinal = lastHintHit;
                Detector finalDetector = detectors.create(false);
                finalDetector.pairMemo = pairMemo;
                finalDetector.retryMemo = retryForRun;
                String sp58Fp = sp58Fingerprint(false, t, refs);
                sp167LastChance = true; // SP-167: a blind speed retry that waited runs at the final compare
                Detector.Result found = sp58Cached(sp58Fp, "final-direct");
                if (found == null) { found = sp76StopDetect(finalDetector, t, refs, hints, pairMemo); sp58Store(sp58Fp, found); }
                else if (sp167Waits > 0) found = sp76StopRetry(found, finalDetector, t, refs, pairMemo);
                sp41nLog(System.currentTimeMillis() - dFinal0, hintWord(hints, hhFinal), retryForRun, rmFinal0);
                safeLog("detect-final refs=" + refs.size() + " ms=" + (System.currentTimeMillis() - dFinal0)
                        + memoLine(pairMemo, mFinal0)
                        + " computed=" + (pairMemo.misses - mFinal0[1]) + " reused=" + (pairMemo.hits - mFinal0[0])
                        + " cands=" + pairMemo.candCount() + missingReasons(found));
                // SP-45: a dead reference (zero shared stretch) funds one more episode instead of
                // using up its slot: the premiere stays, at most 2 extras, within MAX_REFS and the
                // TorBox budget. No-op without a resolver (tests) or with an intro in hand.
                found = sp45ExtraRefs(target, t, refs, ordered, found, finalDetector, pairMemo,
                        fileBudgets, dayBudget, pins, day);
                if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                        if (introOf(found) == null) logSp42(found); else sp190LogFound(found);
                pairMemo.clear(); retryForRun.clear(); // the later steps (text scan) do not hold the pair candidates
                // The full result replaces the early (heads-only) intro only when it moves an edge
                // by more than a second (or finds none); within a second the early span stands.
                boolean keepEarly = false;
                if (earlyIntro != null) {
                    Detector.Segment fi = introOf(found);
                    // Within a second the early span stands — but never when it is longer than the full one.
                    keepEarly = fi != null && Math.abs(fi.start - earlyIntro.start) <= 1.0
                            && Math.abs(fi.end - earlyIntro.end) <= 1.0
                            && earlyIntro.start >= fi.start && earlyIntro.end <= fi.end;
                    if (!keepEarly)
                        safeLog(String.format(java.util.Locale.US, "detect-early replaced early=%.1f-%.1f final=%s",
                                earlyIntro.start, earlyIntro.end,
                                fi == null ? "none" : String.format(java.util.Locale.US, "%.1f-%.1f", fi.start, fi.end)));
                }
                OneAheadResult result = OneAheadResult.fromDetector(target.videoId, t, found);
                if (keepEarly) {
                    result.segments.removeIf(s -> "intro".equals(s.type));
                    result.segments.add(new OneAheadResult.Segment("intro", earlyIntro.start, earlyIntro.end,
                            false, OneAheadResult.SOURCE, earlyIntro.refCount,
                            earlyIntro.gates.contains("start_trough") || earlyIntro.gates.contains("start_at_trough")));
                }
                // A progressive (playing) job already offered this intro the extension: one that
                // still ends against the read head window may be window-cut, so it is held
                // (button-only: not stored, as with a loose early intro), never delivered as final.
                // The margined early intro stands instead only when it agrees with that cut.
                if (playingEpisode && t.head != null) {
                    OneAheadResult.Segment cut = null;
                    for (OneAheadResult.Segment s : result.segments)
                        if ("intro".equals(s.type)
                                && (s.end > t.head.end() - OneAheadPlanner.HEAD_END_MARGIN_SEC
                                        || !sp67cS1AllowPublish(s.end, refs))) cut = s;
                    if (cut != null) {
                        result.segments.remove(cut);
                        safeLog(String.format(java.util.Locale.US,
                                "detect-final intro=%.1f-%.1f held=button-only why=touches-end", cut.start, cut.end));
                        if (earlyIntro != null && !keepEarly && earlyAgrees(cut, earlyIntro)
                                && sp67cS1AllowPublish(earlyIntro, refs))
                            result.segments.add(new OneAheadResult.Segment("intro", earlyIntro.start, earlyIntro.end,
                                    false, earlySource, earlyIntro.refCount,
                                    earlyIntro.gates.contains("start_trough") || earlyIntro.gates.contains("start_at_trough")));
                    }
                }
                for (OneAheadResult.Segment b : borrowed) {
                    // A weak intro replaces the detector's only when they agree: without the
                    // detector's intro behind it the weak name is dropped, never kept alone.
                    if ("intro".equals(b.type) && borrowedIntroWeak && !detectorAgrees(result.segments, b)) continue;
                    result.segments.removeIf(s -> s.type.equals(b.type));
                    result.segments.add(b);
                }
                safeLog(prefixKnown(result) ? "one-ahead prefix: skipped, intro already known (prefix is last resort)"
                        : applyPrefix(result, t, refs, found));
                if (sp63Stop) {
                    boolean sp63Credits = false;
                    for (OneAheadResult.Segment s : result.segments)
                        if (s != null && "credits".equals(s.type)) { sp63Credits = true; break; }
                    safeLog("sp63 stop intro=hopeless why=" + sp63Why + " next_queued=yes credits=" + (sp63Credits ? "saved" : "none"));
                }
                if (result.segments.isEmpty()) {
                    // Finished-empty marker: the zero-range result is still saved where DONE
                    // results are written, so a later load (resultsFor/hand-off) sees
                    // HAS_RESULT, and the day is marked done; but the status is
                    // NO_TIMES/no-segments (the module contract: an empty run is not DONE).
                    // SP-54b: a cancelled old job never stores (prompt restart for the new file).
                    if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                    attempts.mark(attemptKey, showId, day);
                    results.save(finalMerged(result));
                    finalStoredThisRun = true;
                    attempts.markDone(attemptKey, day);
                    if (deferTextScan) cr19DeferPending(plan.target.ref, t.duration);
                    else maybeTextScan(plan.target.ref, t.duration, day, fileBudgets, dayBudget);
                    return noTimes("no-segments", fileBudgets);
                }
                // SP-54b: a cancelled old job never stores (prompt restart for the new file).
                if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                attempts.mark(attemptKey, showId, day);
                OneAheadResult sp354Fin = finalMerged(result);
                sp354Fin.introTight = sp354Tight(sp354Fin, sp353AnchorSource(keepEarly, earlyIntro, introOf(found)));
                sp354Fin.creditsTight = sp354Tight(sp354Fin, creditsOf(found)); // CR-3
                results.save(sp354Fin);
                finalStoredThisRun = true;
                attempts.markDone(attemptKey, day);
                rememberDetectorLang(showId, target, t.language);
                sp312SaveIntroAnchor(target.videoId, t.head, result, t.duration, sp353AnchorSource(keepEarly, earlyIntro, introOf(found))); // SP-353
                if (deferTextScan) cr19DeferPending(plan.target.ref, t.duration);
                else maybeTextScan(plan.target.ref, t.duration, day, fileBudgets, dayBudget);
                return new Outcome(Status.DONE, "ok", result, used(fileBudgets), 0);
            } finally {
                logBytes(day, fileBudgets);
                for (String k : pins) features.unpin(k);
            }
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            Outcome o = new Outcome(Status.NO_TIMES, e.getClass().getSimpleName(), null, 0, 0);
            if (!cancelSeen) {
                attempts.mark(attemptKey, showId, day);
                if (!(e instanceof IOException)) attempts.markDone(attemptKey, day);
            }
            // The audio run failed: the text scan does not depend on it.
            if (!(e instanceof OutOfMemoryError) && !cancelSeen) {
                // The audio run's bytes were logged as it went; the text scan counts on a fresh list.
                bytesLogged = 0;
                List<ByteBudget> tb = new ArrayList<>();
                textFallback(target, target.durationSec, day, tb,
                        new ByteBudget(OneAheadPlanner.DAY_CAP, attempts.bytesToday(day), null));
                if (used(tb) > 0) o = new Outcome(o.status, o.reason, null, used(tb), 0);
            }
            return o;
        } finally {
            sp77b2Stop("end"); // SP-77b2 B3: a run that ends before a heads loop starts no further early read
            sp67a2CancelAndJoin(); // fix B: an overlap that never reached oi==0 is cancelled + joined here, never orphaned
            sp76Resampled.clear();
            sp76HeadRetryCache.clear();
            sp76ProbeResult = null;
            if (fetcher instanceof DemuxFeatureFetcher) {
                ((DemuxFeatureFetcher) fetcher).setDirectTarget(0L, 0L);
                ((DemuxFeatureFetcher) fetcher).setStandInTarget(0L, 0L);
                ((DemuxFeatureFetcher) fetcher).setPlanRuntimeSec(0.0);
            }
            if (windows instanceof DemuxFeatureFetcher && windows != fetcher) {
                ((DemuxFeatureFetcher) windows).setDirectTarget(0L, 0L);
                ((DemuxFeatureFetcher) windows).setStandInTarget(0L, 0L);
                ((DemuxFeatureFetcher) windows).setPlanRuntimeSec(0.0);
            }
            // A fast-pass hit on a file without references has no later comparison to wait for: it stays stored.
            // Every other exit without a final result still clears a provisional early result.
            // SP-54b: the clear is skipped only for a cancel while the viewer is still on that
            // same file (a cancel from anywhere else still deletes, so a later open re-runs).
            if (earlyStoredThisRun && !finalStoredThisRun && !(fastHitStoredThisRun && noRefsExit)
                    && !(sp284Early == null && cancelSeen && OneAheadTrigger.sp54bViewerOnFile(target.videoId, target.urlHash))) {
                try {
                    String why = cancelSeen ? "cancelled" : "no-final";
                    if (runSnapshot == null) {
                        boolean gone = results.delete(target.videoId);
                        if (gone) {
                            safeLog("detect-early cleared vid=" + target.videoId + " why=" + why + " restored=0");
                        }
                    } else {
                        results.save(runSnapshot);
                        safeLog("detect-early cleared vid=" + target.videoId + " why=" + why
                                + " restored=" + runSnapshot.segments.size());
                    }
                } catch (IOException | RuntimeException ignored) {
                    // Best-effort cleanup.
                } finally {
                    runSnapshot = null;
                }
            } else {
                runSnapshot = null;
            }
        }
    }

    /**
     * The single proxy-row snapshot for a run (SP-31): cuts off the late background first so
     * arrivals after this point are dropped, then copies under the list monitor. The gate and
     * tryProxy share this copy, so they always decide on the same rows and never iterate the
     * live list the background still appends to. Never throws.
     */
    private List<OneAheadPlanner.FileRef> cutOffAndCopy(List<OneAheadPlanner.FileRef> proxyRows) {
        try {
            OneAheadProxyProbe.Late late = lateProbes;
            if (late != null) late.cutoff = true;
        } catch (Throwable ignored) { }
        if (proxyRows == null) return null;
        try {
            synchronized (proxyRows) { return new ArrayList<>(proxyRows); }
        } catch (Throwable ignored) { return proxyRows; }
    }

    /**
     * Proxy path: detect on the small copy P, align two 20 s windows of T, map edges to T.
     * Returns null to fall back to today's path (no proxy, gate fail, align failed, P unusable).
     * DONE, finished-empty (NO_TIMES/no-segments, marker saved) and cancelled return non-null. Never throws.
     * @param proxyRows runOnce's {@link #cutOffAndCopy} snapshot (never the live list).
     */
    private boolean hasStoredProxy(OneAheadPlanner.FileRef r) {
        if (r == null) return false;
        try {
            return features.has(storedKeyFor(r)) || features.has(featureKey(r));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private Outcome tryProxy(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> candidates,
                             String showId, List<OneAheadPlanner.FileRef> proxyRows,
                             OneAheadPlanner.Usage usage, String day, String attemptKey) {
        // SP-31: proxyRows is the gate's snapshot (background already cut off there); arrivals
        // after the gate are ignored. The list is thread-confined: never the live list.
        List<OneAheadPlanner.FileRef> mergedRows = proxyRows;
        List<OneAheadPlanner.FileRef> proxies;
        try {
            if (!OneAheadProxy.eligible(target)) {
                proxySkipLog("not-eligible", mergedRows, target);
                return null;
            }
            proxies = OneAheadProxy.pickOrdered(target, mergedRows, this::hasStoredProxy,
                    OneAheadProxy.durationCapSec(target.durationSec));
            if (proxies.isEmpty()) {
                String why = OneAheadProxy.skipReason(target, mergedRows, windows != null,
                        OneAheadProxy.durationCapSec(target.durationSec));
                proxySkipLog(why == null ? "pick-null" : why, mergedRows, target);
                return null;
            }
            if (proxies.size() > MAX_PROXY_TRIES) proxies = new ArrayList<>(proxies.subList(0, MAX_PROXY_TRIES));
        } catch (RuntimeException bad) {
            proxySkipLog(bad.getClass().getSimpleName(), proxyRows, target);
            return null;
        }
        ByteBudget dayBudget = new ByteBudget(OneAheadPlanner.DAY_CAP, usage.bytesToday, null);
        List<ByteBudget> fileBudgets = new ArrayList<>();
        List<String> pins = new ArrayList<>();
        long bytesBefore = 0;
        String exhaustReason = null;
        try {
            bytesBefore = used(fileBudgets);
        boolean sp53ConfirmUsed = false; // SP-53: the confirm-fetch runs at most ONCE per job.
        for (int ci = 0; ci < proxies.size(); ci++) {
            sp58Clear();
            OneAheadPlanner.FileRef proxy = proxies.get(ci);
            boolean lastProxy = ci + 1 >= proxies.size();
            if (proxy != null && sp62DroppedStandins.contains(proxy.urlHash)) {
                exhaustReason = "truncated";
                if (!lastProxy) continue;
                clearRunLang();
                proxySkipLog("truncated", proxyRows, target);
                return null;
            }
        // The proxy row carries no duration (proxyRefs stamps 0: the head probe measures size and
        // hash, never a runtime), but it is the same episode as the target: plan and fetch it with
        // the target's runtime. The measured proxy duration is still gated after the fetch (3 s),
        // and the pick's half-size, saved-bytes and floor rules already ran above.
        OneAheadPlanner.FileRef planProxy = proxy;
        if (proxy.durationSec <= 0 && target.durationSec > 0) {
            planProxy = new OneAheadPlanner.FileRef(proxy.episodeId, proxy.videoId, proxy.urlHash,
                    proxy.fileSize, proxy.headHash, target.durationSec, proxy.container,
                    proxy.finale, proxy.cached, proxy.language, proxy.channels(),
                    proxy.estimatedFullBytes, proxy.playedLang, proxy.remembered,
                    proxy.detectorLang, proxy.profileLang)
                    .withStandInLang(proxy.otherLang, proxy.probedLang);
        }
        double seasonMaxErr = playingEpisode ? seasonStoredMaxEndOrErr(target,
                target.language == null ? "" : target.language) : -1;
        double seasonMax = seasonMaxErr == -2.0 ? -1 : seasonMaxErr;
        double proxyWindow = playingEpisode ? OneAheadPlanner.seasonFirstHeadSec(
                planProxy.durationSec, seasonMax) : OneAheadPlanner.headSec(planProxy.durationSec);
        boolean proxyNeedIntro = playingEpisode && !hasIntroAnswer(target)
                && !earlyStoredThisRun && !fastEarlyDelivered && fastSeg == null;
        long proxyIntroExpMs = proxyNeedIntro ? playingIntroExpMs(proxyWindow, seasonMaxErr) : -1L;
        // SP-41w: when AsyncRefs is still probing in the background, start reading the chosen
        // stand-in's head immediately instead of stalling 4-27 s on candidates.await().
        EpisodeFeatures pFeat = null;
        if (playingEpisode && !OneAheadTrigger.refsReady(candidates) && !cancelSeen) {
            OneAheadPlanner.Refusal tRef = planner.targetOnlyRefusal(planProxy, usage);
            if (tRef != null) {
                String pWhy = tRef.name();
                if (!lastProxy && (tRef == OneAheadPlanner.Refusal.REQUEST_BUDGET
                        || tRef == OneAheadPlanner.Refusal.EPISODE_BUDGET)) {
                    proxyCandidateLog(proxy, pWhy);
                    exhaustReason = pWhy;
                    clearRunLang();
                    continue;
                }
                proxySkipLog(pWhy, proxyRows, target);
                return null;
            }
            long ovT0 = System.currentTimeMillis();
            long ovB0 = used(fileBudgets);
            OneAheadPlanner.FilePlan preHeadPlan = OneAheadPlanner.seasonHeadPlan(
                    OneAheadPlanner.price(planProxy, OneAheadPlanner.Mode.FULL), proxyWindow);
            markStandIn(proxy); // SP-41z: the overlap pre-read is a proxy switch too: stand-in ceiling applies.
            playingHeadsPhase = true;
            if (proxyNeedIntro) setIntroSearch(true, proxyIntroExpMs, "proxy-head");
            try {
                pFeat = obtainProxyHead(preHeadPlan, proxyWindow, dayBudget, fileBudgets, pins, target);
            } finally {
                playingHeadsPhase = false;
                if (proxyNeedIntro) setIntroSearch(false, -1L);
            }
            clearFastProxyHead();
            logBytes(day, fileBudgets);
            if (pFeat == null) {
                if (cancelSeen) return noTimes("cancelled", fileBudgets);
                String whyN = classifyProxyReadFailure();
                proxyCandidateLog(proxy, whyN);
                exhaustReason = whyN;
                if (!lastProxy) {
                    clearRunLang();
                    continue;
                }
                proxySkipLog(whyN, proxyRows, target);
                return null;
            }
            // SP-50 CFX: fail closed when the listing promises a capped gap but nothing measured
            // it: an unmeasured duration must not take the single-window path for a capped copy.
            boolean cappedUnmeasured = OneAheadProxy.isCappedGap(proxy.durationSec, target.durationSec)
                    && !(pFeat.duration > 0);
            if (cappedUnmeasured
                    || (pFeat.duration > 0 && target.durationSec > 0
                    && Math.abs(pFeat.duration - target.durationSec) > OneAheadProxy.DURATION_GATE_S
                    && !sp50Capped(proxy.durationSec, pFeat.duration, target.durationSec))) {
                proxyCandidateLog(proxy, "duration-gate");
                exhaustReason = "duration-gate";
                if (!lastProxy) { clearRunLang(); continue; }
                proxySkipLog("duration-gate", proxyRows, target);
                return null;
            }
            lastOverlapHeadLog = "sp41w overlap-head src=proxy ms=" + (System.currentTimeMillis() - ovT0)
                    + " bytes=" + (used(fileBudgets) - ovB0)
                    + " refsReady=" + OneAheadTrigger.refsReady(candidates);
            safeLog(lastOverlapHeadLog);
            usage.bytesToday = attempts.bytesToday(day);
        }
        List<OneAheadPlanner.FileRef> initialCands = playingEpisode
                ? OneAheadTrigger.awaitMinRefs(candidates, OneAheadPlanner.MIN_REFS) : candidates;
        OneAheadPlanner.Outcome pp = planner.plan(planProxy, initialCands, usage);
        if (!pp.ok()) {
            String pWhy = pp.refusal == null ? "plan-null" : pp.refusal.name();
            if (!lastProxy && (pp.refusal == OneAheadPlanner.Refusal.REQUEST_BUDGET
                    || pp.refusal == OneAheadPlanner.Refusal.EPISODE_BUDGET)) {
                proxyCandidateLog(proxy, pWhy);
                exhaustReason = pWhy;
                clearRunLang();
                continue;
            }
            proxySkipLog(pWhy, proxyRows, target);
            return null;
        }
        OneAheadPlanner.Plan plan = pp.plan;
            double sp312ProxyWin = proxyWindow;
            if (playingEpisode && target.videoId != null && !hasIntroAnswer(target)) {
                AudioAnchor.Anchor pxAnc = anchors.load(target.videoId);
                if (pxAnc != null && pxAnc.introEndSec + 25.0 > sp312ProxyWin) {
                    double capDur = proxy.durationSec > 0 ? proxy.durationSec : 600.0;
                    sp312ProxyWin = Math.min(capDur, Math.min(600.0, pxAnc.introEndSec + 25.0));
                }
            }
            OneAheadPlanner.FilePlan proxyTargetPlan = playingEpisode
                    ? OneAheadPlanner.seasonHeadPlan(plan.target, sp312ProxyWin)
                    : plan.target;
            // The duration gate runs on the stated header duration before any slice is read (same comparison as below).
            markStandIn(proxy);
            final OneAheadProxy.Lock[] earlyLock = new OneAheadProxy.Lock[1];
            final double[] earlyNom = new double[]{-1};
            final Detector.Segment[] proxyEarly = new Detector.Segment[1];
            final Sp307MidProbe[] sp307ProxyProbe = new Sp307MidProbe[1];
            if (pFeat == null) {
                if (playingEpisode) {
                    final String sp307Pin = pinnedBefore(plan, plan.target.ref.episodeId);
                    final double sp307ListedDur = proxy.durationSec;
                    playingHeadsPhase = true;
                    if (proxyNeedIntro) setIntroSearch(true, proxyIntroExpMs, "proxy-head");
                    // SP-67a2: start ordered ref #1 beside the proxy target head read below
                    // (inside the heads phase so its guard matches the loop's ref reads).
                    // SP-307: zero-reconnect mid-stream 135 s check on unbroken 240 s Wave-1 streams.
                    // SP-312b: skip speculative neighbor overlap when a ~4 KB cross-release anchor is already on disk
                    // so anchor alignment finishes with 0 neighbor reads (normal loop below runs on anchor miss).
                    if (target.videoId == null || anchors.load(target.videoId) == null) {
                        sp67a2BeginTargetOverlap(plan, proxyTargetPlan.ref, plan.target.ref.episodeId, seasonMax,
                                fastEarlyDelivered, dayBudget, fileBudgets, true,
                                sp307ProxyProbe,
                                mp -> sp307RunProxyCheck(mp, target, sp307Pin, sp307ListedDur,
                                        fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly),
                                proxyWindow);
                    }
                    try {
                        pFeat = obtainProxyHead(proxyTargetPlan, sp312ProxyWin,
                                dayBudget, fileBudgets, pins, target);
                        if (pFeat != null && sp307ProxyProbe[0] != null && !sp307ProxyProbe[0].isChecked()
                                && !cancelSeen && !guard.isCancelled() && !sp54bCancelled()) {
                            sp307ProxyProbe[0].offerBuilt(0, Sp307MidProbe.sliceHead(pFeat, sp307ProxyProbe[0].midSec));
                            if (sp307ProxyProbe[0].hasSlot(0) && sp307ProxyProbe[0].awaitBothRefsOrFinished(guard)) {
                                sp307ProxyProbe[0].tryRunCheckOnMainThread(guard);
                            }
                        }
                    } finally {
                        sp307SetFetcherProbe(null);
                        playingHeadsPhase = false;
                        if (proxyNeedIntro) setIntroSearch(false, -1L);
                    }
                } else {
                    pFeat = obtainProxyHead(proxyTargetPlan, proxyWindow,
                            dayBudget, fileBudgets, pins, target);
                }
                clearFastProxyHead();
                logBytes(day, fileBudgets);
                if (pFeat == null) {
                    if (cancelSeen) return noTimes("cancelled", fileBudgets);
                    if (sp307ProxyProbe[0] != null && sp307ProxyProbe[0].isPublished()) sp211TakeBackProxyEarly(target);
                    String whyN = classifyProxyReadFailure();
                    proxyCandidateLog(proxy, whyN);
                    exhaustReason = whyN;
                    if (!lastProxy) {
                        clearRunLang();
                        continue;
                    }
                    proxySkipLog(whyN, proxyRows, target);
                    return null;
                }
            }
            // SP-312b: if a ~4 KB cross-release anchor exists for this episode, lock onto the tiny
            // stand-in head and map to the playing file via sp41x/window alignment with 0 neighbor reads.
            Outcome pxAncOut = sp312TryProxyAnchorAlign(target, pFeat, showId, usage, day, attemptKey,
                    fileBudgets, dayBudget);
            if (pxAncOut != null) return pxAncOut;
            // Cross-language: a proxy copy in another language is used as is. Its times are only
            // published when the target-window lock below holds (unchanged).
            // SP-62 fix: truncation is checked before the run language is set, so a dropped
            // cross-language stand-in never leaks its language into the direct-target fallback.
            if (sp62Truncated(pFeat, target.durationSec)) {
                if (sp307ProxyProbe[0] != null && sp307ProxyProbe[0].isPublished()) sp211TakeBackProxyEarly(target);
                safeLog(String.format(java.util.Locale.US, "sp62 truncated role=standin audio_end=%.1f stated=%.1f action=drop", pFeat.audioEnd, pFeat.duration));
                if (proxy != null) sp62DroppedStandins.add(proxy.urlHash);
                exhaustReason = "truncated";
                if (!lastProxy) continue;
                clearRunLang();
                proxySkipLog("truncated", proxyRows, target);
                return null;
            }
            startRunLang(pFeat);
            // SP-50 CFX: fail closed when the listing promises a capped gap but nothing measured
            // it: an unmeasured duration must not take the single-window path for a capped copy.
            boolean cappedUnmeasured = OneAheadProxy.isCappedGap(proxy.durationSec, target.durationSec)
                    && !(pFeat.duration > 0);
            if (cappedUnmeasured
                    || (pFeat.duration > 0 && target.durationSec > 0
                    && Math.abs(pFeat.duration - target.durationSec) > OneAheadProxy.DURATION_GATE_S
                    && !sp50Capped(proxy.durationSec, pFeat.duration, target.durationSec))) {
                if (sp307ProxyProbe[0] != null && sp307ProxyProbe[0].isPublished()) sp211TakeBackProxyEarly(target);
                proxyCandidateLog(proxy, "duration-gate");
                exhaustReason = "duration-gate";
                if (!lastProxy) {
                    clearRunLang();
                    continue;
                }
                proxySkipLog("duration-gate", proxyRows, target);
                return null;
            }
            List<EpisodeFeatures> refs = new ArrayList<>();
            String pinnedEp = pinnedBefore(plan, plan.target.ref.episodeId);
            String sp77aInitPin = pinnedEp;
            boolean sp77aPinCleared = false;
            // SP-67a2: the beside-target overlap's early order when it started, else today's order.
            boolean sp67cS1AlreadyDeduped = sp67a2Ordered != null && !sp67a2Ordered.isEmpty()
                    && sp67a2OrderedDeduped;
            List<OneAheadPlanner.FilePlan> ordered = sp67a2TakeOrdered(plan, pinnedEp, plan.target.ref.episodeId);
            // SP-95: smallest good copy per neighbour on playing jobs (reorder only, never drops an episode).
            if (playingEpisode && !sp67cS1AlreadyDeduped) ordered = sp67cS1DedupOrdered(ordered, plan.target.ref);
            // SP-77a: a deduped-away pin re-pins (hoisted) or clears, never holds on a dead pin.
            java.util.Set<String> sp77aDropped = new java.util.HashSet<>();
            if (pinnedEp != null
                    && !sp77aHasViableCopy(ordered, -1, refs, pinnedEp, plan.target.ref)) {
                pinnedEp = sp77aOnDrop(pinnedEp, pinnedEp, "dedup", ordered, -1, refs, plan.target.ref, sp77aDropped);
                sp77aPinCleared = sp77aInitPin != null && pinnedEp == null;
            }
            Detector stopDetector = detectors.create(false);
            Detector.PairMemo pairMemo = new Detector.PairMemo(); // as in the main path: the checks and the final run share pairs
            stopDetector.pairMemo = pairMemo;
            stopDetector.retryMemo = retryForRun;
            int headOi = 0;
            boolean sp63Stop = false; // SP-63 stop-not-yield: hopeless intro ends after credits work
            String sp63Why = null;
            boolean sp63ExtSpent = false; // SP-63: per-job extension byte cap spent (read after the ext loop)
            double tDur = target.durationSec > 0 ? target.durationSec : pFeat.duration;
            final boolean sp307ProxyPub = sp307ProxyProbe[0] != null && sp307ProxyProbe[0].isPublished();
            Detector.Segment sp211Carry = null; // SP-211 (D3): the hook's held-opening input, published after P's tail
            Detector.Segment sp292HeadIntro = null; // SP-292: settled head-phase intro carried to SP-171 refusal exit
            float[] sp211TTail = null; // SP-211 (D3): T's tail window, read after P's tail at sp211TNom; the final reuses it
            double sp211TNom = Double.NaN;
            sp171Geom = null; sp171GeomHeadEnd = Double.NaN; sp171LineForTest = null; // SP-171: per stand-in
            if (playingEpisode) {
                List<OneAheadPlanner.FilePlan> headPlans = new ArrayList<>();
                // SP-95: true once the 2-prefix phase has grown (or had no prefixes).
                boolean sp67cS1Extended = false;
                int sp95PrefixSec = (int) Math.round(sp162PrefixSec());
                playingHeadsPhase = true;
                try {
                double headWinEnd = pFeat.head == null ? 0 : pFeat.head.end();
                lastHeadsClipped = false;
                lastHeadsNotes = new java.util.ArrayList<>();
                Detector.Segment lastHeadIntro = null;
                Detector.Segment lastHeadPrev = null;
                Detector.Segment prevSeenIntro = null;
                boolean headExtend = false, headDecided = false;
                if (fastEarlyDelivered) safeLog(headWindowLine(headWinEnd, fastSeg, false, "none"));
                sp77b2Stop("loop"); // SP-77b2: the loop adopts from here; no new early reads
                sp178SetTarget(pFeat); // SP-178
                Thread pre = null; // SP-41e2: the partner head fetching beside this loop (or null)
                int preOi = -1; // which ordered index the outstanding prefetch is for
                int lightIntroRefsArmed = 0; // SP-41w: arm intro-search for first 2 light ref heads while healthy
                try {
                for (int oi = 0; oi < ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS; oi++) {
                    // SP-67a2: join the beside-target ref #1 fetch here (the obtain below
                    // reuses its stash); a refused fetch stashes nothing and retries serially.
                    if (oi == 0 && sp67a2RefThread != null
                            && sp67a2JoinHead0(fileBudgets)) return noTimes("cancelled", fileBudgets);
                    boolean sp300Joined2 = false;
                    if (sp67a2Ref2Thread != null && sp67a2Ref2Key != null
                            && ordered.get(oi) != null && ordered.get(oi).ref != null
                            && sp67a2Ref2Key.equals(sp41eHeadKey(ordered.get(oi).ref))) {
                        sp300Joined2 = true;
                        if (sp67a2JoinHead2(fileBudgets)) return noTimes("cancelled", fileBudgets);
                    }
                    if (pre != null && preOi == oi) {
                        // SP-176: this neighbour's read is still in flight: the next neighbour's read starts now, beside
                        // it, not after it (two reads at a time as the pair rule allows; one reader sat idle here).
                        int[] sp176Oi = {-1};
                        Thread sp176Next = sp176StartNext(pre, ordered, oi, refs, fastEarlyDelivered, sp67cS1Extended,
                                seasonMax, dayBudget, fileBudgets, sp176Oi);
                        // The partner already stashed its head; the join only orders the reuse.
                        try { pre.join(); } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            return noTimes("cancelled", fileBudgets);
                        }
                        pre = sp176Next;
                        preOi = sp176Oi[0];
                    }
                    // SP-95: grow the first 2 usable prefix heads (default 120 s) to 240 s before reading
                    // neighbour #3. Break only when decided or touches-end; otherwise continue the loop
                    // so neighbours #3..#5 read at 0-240 exactly as before.
                    if (!headDecided && !sp67cS1Extended && refs.size() >= SP67CS1_PREFIX_REFS
                            && !fastEarlyDelivered && proxyEarly[0] == null && fastSeg == null
                            && !fastHitStoredThisRun && !sp54bCancelled()) {
                        sp67cS1Extended = true;
                        if (sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2) {
                            Sp67cS1GrowthOut go = sp95ProxyGrowAndRedetect(target, pFeat, refs, headPlans, pinnedEp,
                                    sp77aPinCleared, pairMemo, plan.target.ref, fileBudgets, dayBudget, pins, day,
                                    seasonMax, headWinEnd, tDur, earlyLock, earlyNom, proxyEarly, proxy.durationSec,
                                    lastHeadIntro, prevSeenIntro);
                            if (cancelSeen || sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                            if (go.lastIntro != null) lastHeadPrev = prevSeenIntro;
                            lastHeadIntro = go.lastIntro;
                            prevSeenIntro = go.prevIntro;
                            if (go.published != null) {
                                headDecided = true;
                                break;
                            }
                            if (go.extendNow) {
                                headExtend = canExtendHead(pFeat);
                                safeLog(headWindowLine(headWinEnd, lastHeadIntro, headExtend, "touches-end"));
                                headDecided = true;
                                break;
                            }
                        }
                    }
                    headOi = oi + 1;
                    OneAheadPlanner.FilePlan rp = ordered.get(oi);
                    if (isFailedProxyRef(rp.ref)) {
                        safeLog("ref ep=" + rp.ref.episodeId + " bytes=0 secs=0 reason=proxy-failed cont="
                                + rp.ref.container + " size=" + rp.ref.fileSize);
                        sp69aDeadDrops++;
                        drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                        if (sp54bCancelled() || cancelSeen) return noTimes("cancelled", fileBudgets);
                        long sp77aDropMs = System.currentTimeMillis();
                        String sp77aPrev = pinnedEp;
                        pinnedEp = sp77aOnDrop(pinnedEp, rp.ref.episodeId, "proxy-failed", ordered, oi, refs, plan.target.ref, sp77aDropped);
                        sp77aPinCleared = sp77aInitPin != null && pinnedEp == null;
                        Detector.Segment sp77aPub = proxyEarly[0] == null && !headDecided && !fastEarlyDelivered
                                ? sp77aHeldAfterDrop(sp77aPrev, pinnedEp, sp77aPinCleared, lastHeadIntro, lastHeadPrev, refs, headWinEnd, pairMemo, plan.target.ref, target, pFeat, headPlans, fileBudgets, dayBudget, pins, day, false, false) : null;
                        if (sp77aPub != null) {
                            boolean published = publishProxyEarly(target, pFeat, sp77aPub, tDur, refs.size(), sp77aDropMs,
                                    !tightIntro(sp77aPub) && innerIntro(sp77aPub, lastHeadPrev),
                                    fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                            if (cancelSeen) return noTimes("cancelled", fileBudgets);
                            if (!sp67cS1Extended && sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2)
                                logSp95(target.videoId, sp95PrefixSec, sp77aPub);
                            safeLog(headWindowLine(headWinEnd, sp77aPub, false, published ? "none" : "proxy-map"));
                            lastHeadIntro = prevSeenIntro = sp77aPub; headDecided = true; break;
                        }
                        continue;
                    }
                    boolean wasCached = isCached(rp);
                    double sp67cS1FullWindow = OneAheadPlanner.seasonFirstHeadSec(rp.ref.durationSec, seasonMax);
                    double refWindow = !sp67cS1Extended
                            ? sp67cS1PrefixSecs(refs.size(), sp67cS1FullWindow) : sp67cS1FullWindow;
                    boolean sp67cS1CurPrefix = sp67cS1IsPrefix(refWindow, sp67cS1FullWindow);
                    OneAheadPlanner.FilePlan sp67a2Probe0 =
                            oi == 0 ? sp67a2Ref1Plan(rp, refWindow) : null;
                    // SP-67a2 fix B1: the overlap already fetched this exact ref and failed:
                    // a non-retryable failure is reused with NO 2nd request (marked failed
                    // below); only a gate refusal/cancel retries once through obtain.
                    if (oi == 0 && sp67a2FailedKey != null && sp67a2Probe0 != null
                            && sp67a2FailedKey.equals(sp41eHeadKey(sp67a2Probe0.ref))) {
                        if (!sp67a2StashCovers(sp67a2Probe0, refWindow)
                                && !sp67a2FailureRetryable(sp67a2FailedFailure)) {
                            lastRefFailure = sp67a2FailedFailure;
                            recordFailedProxyRef(rp.ref);
                            sp67a2FailedKey = null;
                            sp67a2FailedFailure = null;
                            if (lastRefFailure != null && lastRefFailure.contains("sp66")) sp69aClipDrops++;
                            else sp69aDeadDrops++;
                            drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                    oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                            if (sp54bCancelled() || cancelSeen) return noTimes("cancelled", fileBudgets);
                            long sp77aDropMs = System.currentTimeMillis();
                            String sp77aPrev = pinnedEp;
                            pinnedEp = sp77aOnDrop(pinnedEp, rp.ref.episodeId, lastRefFailure != null && lastRefFailure.contains("sp66") ? "sp66" : "dead", ordered, oi, refs, plan.target.ref, sp77aDropped);
                            sp77aPinCleared = sp77aInitPin != null && pinnedEp == null;
                            Detector.Segment sp77aPub = proxyEarly[0] == null && !headDecided && !fastEarlyDelivered
                                    ? sp77aHeldAfterDrop(sp77aPrev, pinnedEp, sp77aPinCleared, lastHeadIntro, lastHeadPrev, refs, headWinEnd, pairMemo, plan.target.ref, target, pFeat, headPlans, fileBudgets, dayBudget, pins, day, false, false) : null;
                            if (sp77aPub != null) {
                                boolean published = publishProxyEarly(target, pFeat, sp77aPub, tDur, refs.size(), sp77aDropMs,
                                        !tightIntro(sp77aPub) && innerIntro(sp77aPub, lastHeadPrev),
                                        fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                                if (cancelSeen) return noTimes("cancelled", fileBudgets);
                                if (!sp67cS1Extended && sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2)
                                    logSp95(target.videoId, sp95PrefixSec, sp77aPub);
                                safeLog(headWindowLine(headWinEnd, sp77aPub, false, published ? "none" : "proxy-map"));
                                lastHeadIntro = prevSeenIntro = sp77aPub; headDecided = true; break;
                            }
                            continue;
                        }
                        sp67a2FailedKey = null;
                        sp67a2FailedFailure = null;
                    }
                    // SP-67a2 fix B3: oi==0 already covered by the stash needs no partner:
                    // oi==0 checks early-at-one without touching ref #2, so oi==1 genuinely
                    // pairs ref #2 + ref #3 (next-episode jobs never overlap: unchanged).
                    boolean sp67a2Covered0 = oi == 0 && playingEpisode && sp67a2Probe0 != null
                            && sp67a2StashCovers(sp67a2Probe0, refWindow);
                    // SP-41e2: read two references at a time: start the partner head BEFORE
                    // this read so both fetch at once; the next obtain reuses it from the run map.
                    int pj = sp67a2Covered0 ? -1 : sp41e2Partner(ordered, oi, refs.size(), fastEarlyDelivered);
                    // SP-300: ref #2 already covered by stash needs no partner (lets refs=2 detect cleanly before ref #3).
                    if (sp300Joined2 && playingEpisode && sp67a2StashCovers(sp67a2Ref1Plan(rp, refWindow), refWindow)) pj = -1;
                    // SP-77b2 S5: a neighbour the helper flies or holds is free at its own
                    // index, so the pair takes the one after it; no partner at all while the
                    // helper flies another neighbour (its read is the second read already).
                    pj = sp77b2Partner(ordered, oi, pj);
                    // SP-95: no 0-240 prefetch of ref #3 while the 2 leading prefixes are
                    // still being read or detected (only prefetch within the 2 prefixes
                    // until the 120->240 growth above has run).
                    boolean sp67cS1PrefetchHold = !sp67cS1Extended
                            && (refs.size() + 1 >= SP67CS1_PREFIX_REFS)
                            && (sp67cS1CurPrefix
                                    || sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2);
                    if (pre == null && pj >= 0 && !sp67cS1PrefetchHold) {
                        OneAheadPlanner.FilePlan pr = ordered.get(pj);
                        double sp67cS1PjFull = OneAheadPlanner.seasonFirstHeadSec(pr.ref.durationSec, seasonMax);
                        double sp67cS1PjWin = !sp67cS1Extended
                                ? sp67cS1PrefixSecs(refs.size() + 1, sp67cS1PjFull) : sp67cS1PjFull;
                        pre = sp41e2Prefetch(pr,
                                sp67cS1PjWin,
                                newFileBudget(dayBudget, fileBudgets));
                        preOi = pj;
                    }
                    // SP-77b2 S1: only now wait for the helper's own fetch of this head (the
                    // partner above already reads beside it); the obtain below reuses its
                    // stash, and a failed early fetch stashed nothing: serial retry.
                    if (sp77b2JoinFlying(rp)) return noTimes("cancelled", fileBudgets);
                    boolean armRef = !wasCached && lightIntroRefsArmed < 2 && proxyNeedIntro
                            && !earlyStoredThisRun && !fastEarlyDelivered && fastSeg == null
                            && isLightRef(rp.ref);
                    if (armRef) {
                        lightIntroRefsArmed++;
                        setIntroSearch(true, proxyIntroExpMs, "ref-head-" + lightIntroRefsArmed);
                    }
                    EpisodeFeatures r;
                    try {
                        OneAheadPlanner.FilePlan sp67cS1Plan = sp67cS1CurPrefix
                                ? sp67cS1PrefixPlan(rp, refWindow)
                                : OneAheadPlanner.seasonHeadPlan(rp, refWindow);
                        r = obtain(sp67cS1Plan,
                                newFileBudget(dayBudget, fileBudgets), pins);
                    } finally {
                        if (armRef) setIntroSearch(false, -1L);
                    }
                    logBytes(day, fileBudgets);
                    if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                    if (r == null) {
                        safeLog("ref ep=" + rp.ref.episodeId + " bytes=0 secs=0 reason=" + lastRefFailure
                                + " cont=" + rp.ref.container + " size=" + rp.ref.fileSize);
                        recordFailedProxyRef(rp.ref);
                        if (lastRefFailure != null && lastRefFailure.contains("sp66")) sp69aClipDrops++;
                        else sp69aDeadDrops++;
                        drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                        if (sp54bCancelled() || cancelSeen) return noTimes("cancelled", fileBudgets);
                        long sp77aDropMs = System.currentTimeMillis();
                        String sp77aPrev = pinnedEp;
                        pinnedEp = sp77aOnDrop(pinnedEp, rp.ref.episodeId, lastRefFailure != null && lastRefFailure.contains("sp66") ? "sp66" : "dead", ordered, oi, refs, plan.target.ref, sp77aDropped);
                        sp77aPinCleared = sp77aInitPin != null && pinnedEp == null;
                        Detector.Segment sp77aPub = proxyEarly[0] == null && !headDecided && !fastEarlyDelivered
                                ? sp77aHeldAfterDrop(sp77aPrev, pinnedEp, sp77aPinCleared, lastHeadIntro, lastHeadPrev, refs, headWinEnd, pairMemo, plan.target.ref, target, pFeat, headPlans, fileBudgets, dayBudget, pins, day, false, false) : null;
                        if (sp77aPub != null) {
                            boolean published = publishProxyEarly(target, pFeat, sp77aPub, tDur, refs.size(), sp77aDropMs,
                                    !tightIntro(sp77aPub) && innerIntro(sp77aPub, lastHeadPrev),
                                    fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                            if (cancelSeen) return noTimes("cancelled", fileBudgets);
                            if (!sp67cS1Extended && sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2)
                                logSp95(target.videoId, sp95PrefixSec, sp77aPub);
                            safeLog(headWindowLine(headWinEnd, sp77aPub, false, published ? "none" : "proxy-map"));
                            lastHeadIntro = prevSeenIntro = sp77aPub; headDecided = true; break;
                        }
                        continue;
                    }
                    if (sp62Truncated(r, tDur)) {
                        safeLog(String.format(java.util.Locale.US, "sp62 truncated role=ref:%d audio_end=%.1f stated=%.1f action=drop", refs.size(), r.audioEnd, r.duration));
                        recordFailedProxyRef(rp.ref);
                        sp69aTruncDrops++;
                        drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                        if (sp54bCancelled() || cancelSeen) return noTimes("cancelled", fileBudgets);
                        long sp77aDropMs = System.currentTimeMillis();
                        String sp77aPrev = pinnedEp;
                        pinnedEp = sp77aOnDrop(pinnedEp, rp.ref.episodeId, "sp62", ordered, oi, refs, plan.target.ref, sp77aDropped);
                        sp77aPinCleared = sp77aInitPin != null && pinnedEp == null;
                        Detector.Segment sp77aPub = proxyEarly[0] == null && !headDecided && !fastEarlyDelivered
                                ? sp77aHeldAfterDrop(sp77aPrev, pinnedEp, sp77aPinCleared, lastHeadIntro, lastHeadPrev, refs, headWinEnd, pairMemo, plan.target.ref, target, pFeat, headPlans, fileBudgets, dayBudget, pins, day, false, false) : null;
                        if (sp77aPub != null) {
                            boolean published = publishProxyEarly(target, pFeat, sp77aPub, tDur, refs.size(), sp77aDropMs,
                                    !tightIntro(sp77aPub) && innerIntro(sp77aPub, lastHeadPrev),
                                    fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                            if (cancelSeen) return noTimes("cancelled", fileBudgets);
                            if (!sp67cS1Extended && sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2)
                                logSp95(target.videoId, sp95PrefixSec, sp77aPub);
                            safeLog(headWindowLine(headWinEnd, sp77aPub, false, published ? "none" : "proxy-map"));
                            lastHeadIntro = prevSeenIntro = sp77aPub; headDecided = true; break;
                        }
                        continue;
                    }
                    refs.add(r);
                    headPlans.add(rp);
                    if (refs.size() < EARLY_PUBLISH_MIN_REFS) {
                        drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                        continue;
                    }
                    if (fastEarlyDelivered || (sp307ProxyPub && refs.size() >= EARLY_PUBLISH_MIN_REFS)) {
                        if (sp307ProxyPub && !fastEarlyDelivered) {
                            lastHeadIntro = prevSeenIntro = sp307ProxyProbe[0].publishedIntro();
                            safeLog(headWindowLine(headWinEnd, lastHeadIntro, false, "none"));
                        }
                        headDecided = true;
                        break;
                    }
                    // SP-95: both leading prefix heads in hand before the first prefix detect,
                    // so the two first reads stay at SP67CS1_PREFIX_SEC in parallel.
                    if (!sp67cS1Extended && refs.size() < SP67CS1_PREFIX_REFS
                            && sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2) {
                        drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                        continue;
                    }
                    // SP-301: ref #2 is already fetching/stashed beside target+ref#1 from Wave 1:
                    // skip the redundant refs=1 detect and join ref #2 immediately for refs=2.
                    if (refs.size() == 1 && sp67a2Ref2Thread != null && oi + 1 < ordered.size()) {
                        safeLog("sp301 defer-ref1-detect ep=" + rp.ref.episodeId);
                        drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                        continue;
                    }
                    long eh0 = System.currentTimeMillis();
                    String sp58FpArr = sp58Fingerprint(true, pFeat, refs);
                    Detector.Result headRes = sp58Cached(sp58FpArr, "ext-proxy");
                    if (headRes == null) { headRes = headsDetect(pFeat, refs, pairMemo); sp58Store(sp58FpArr, headRes); }
                    // SP-54b: a cancel during headsDetect stores nothing below.
                    if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                    Detector.Segment intro = introOf(headRes);
                    lastHeadIntro = intro;
                    if (intro == null) {
                        // SP-53: same gate on every path — one shared lazy canonical sp49.
                        Sp49Decision sp53d = sp53LazyDecide(pFeat, refs, headRes, headWinEnd,
                                pinnedEp, pairMemo);
                        if (refs.size() >= 2) safeLog(sp49Line(sp53d.ref, sp53d.span, sp53d.action));
                        // SP-77a fix 1: a cleared pin vetoes the SP-53 single-good-neighbour promotion.
                        if (!sp77aPinCleared && sp53d.publish && sp53SupClear(refs, sp53d.ref, sp53d.span)
                                && sp67cS1AllowPublish(sp53d.span, refs)) {
                            boolean sp53pub = publishProxyEarly(target, pFeat, sp53d.span, tDur,
                                    refs.size(), eh0, false, fileBudgets, dayBudget, day,
                                    earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                            if (cancelSeen) return noTimes("cancelled", fileBudgets);
                            if (!sp67cS1Extended && sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2)
                                logSp95(target.videoId, sp95PrefixSec, sp53d.span);
                            safeLog(headWindowLine(headWinEnd, sp53d.span, false, sp53pub ? "none" : "proxy-map"));
                            headDecided = true;
                            break;
                        }
                        if (sp53NeedsConfirm(sp53d, refs, pinnedEp, headWinEnd)) {
                            safeLog(sp53Line(sp53d.ref, sp53d.span, "confirm-fetch"));
                            // SP-284: the single publishes now; the next neighbours still confirm (final replaces).
                            if (sp284Publish(sp53d, refs, pinnedEp, headWinEnd, pFeat, pairMemo, sp77aPinCleared,
                                    proxyEarly)) {
                                publishProxyEarly(target, pFeat, sp53d.span, tDur, refs.size(), eh0, false, fileBudgets,
                                        dayBudget, day, earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                                if (cancelSeen) return noTimes("cancelled", fileBudgets);
                                sp284Done(sp53d, proxyEarly);
                            }
                        }
                        // SP-41e2: the match already runs on every arrival (headsDetect
                        // above); this line is its evidence while nothing is trusted yet.
                        safeLog(sp41e2DetectLine(refs.size(), "no-match"));
                        logSp42(headRes);
                        // SP-287: two dead neighbours suffice to replace them early without reading remaining dead copies first.
                        if (proxyEarly[0] == null
                                && refs.size() >= OneAheadSmallRef.SP87_EARLY_DEAD_MIN
                                && sp87ReplaceUsed < OneAheadSmallRef.SP87_MAX_REPLACE
                                && (sp67cS1Extended || sp67cS1RefPrefixEdge(refs) >= Double.POSITIVE_INFINITY / 2)
                                && sp87ReplaceDeadCopies(pFeat, refs, ordered, headPlans,
                                        plan.target.ref, pairMemo, fileBudgets, dayBudget, pins, day)) {
                            if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                            eh0 = System.currentTimeMillis();
                            headRes = headsDetect(pFeat, refs, pairMemo);
                            if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                            intro = introOf(headRes);
                            lastHeadIntro = intro;
                        }
                        if (intro == null) {
                            drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                    oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                            continue;
                        }
                    }
                    Sp206EarlyGate sp206Gate = sp206DecideEarly(intro, pFeat, refs, headPlans, pinnedEp,
                            sp77aPinCleared, pairMemo, plan.target.ref, fileBudgets, dayBudget,
                            pins, day, headWinEnd, eh0, false, lastHeadIntro, prevSeenIntro);
                    lastHeadIntro = sp206Gate.lastHeadIntro;
                    lastHeadPrev = sp206Gate.lastHeadPrev;
                    prevSeenIntro = sp206Gate.prevSeenIntro;
                    if (sp206Gate.publish) {
                        boolean published = publishProxyEarly(target, pFeat, sp206Gate.intro, tDur, refs.size(), eh0, sp206Gate.inner,
                                fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                        if (cancelSeen) return noTimes("cancelled", fileBudgets);
                        if (!sp67cS1Extended && sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2)
                            logSp95(target.videoId, sp95PrefixSec, sp206Gate.intro);
                        safeLog(headWindowLine(headWinEnd, sp206Gate.intro, false, published ? "none" : "proxy-map"));
                        headDecided = true;
                        break;
                    }
                    if (sp206Gate.touchesEndOrPrefix) {
                        // SP-95: a prefix-edge span never jumps straight to the 480 ext;
                        // hold and let the 120->240 growth uncut it first.
                        if (!sp206Gate.sp67cS1Allow && !sp67cS1Extended) {
                            safeLog("detect-early intro=" + sp206Gate.span + " ms=" + (System.currentTimeMillis() - eh0)
                                    + " refs=" + refs.size() + " held=touches-end");
                            drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                    oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                            continue;
                        }
                        if (refs.size() < HEAD_EXTEND_MIN_REFS) {
                            safeLog("detect-early intro=" + sp206Gate.span + " ms=" + (System.currentTimeMillis() - eh0)
                                    + " refs=" + refs.size() + " held=touches-end");
                            drainIncrementalRefs(plan.target.ref, candidates, ordered,
                                    oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                            continue;
                        }
                        headExtend = canExtendHead(pFeat);
                        safeLog(headWindowLine(headWinEnd, sp206Gate.intro, headExtend, "touches-end"));
                        headDecided = true;
                        break;
                    }
                    drainIncrementalRefs(plan.target.ref, candidates, ordered,
                            oi + 1 >= ordered.size() && refs.size() < OneAheadPlanner.MAX_REFS);
                }
                } finally { sp67a2CancelRef2IfAlive(); }
                // SP-95: post-loop 120->240 growth when the loop ended with <=2 refs still as prefixes.
                if (!headDecided && !sp67cS1Extended && !fastEarlyDelivered && proxyEarly[0] == null
                        && fastSeg == null && !fastHitStoredThisRun && !sp54bCancelled() && refs.size() >= 1
                        && sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2) {
                    sp67cS1Extended = true;
                    Sp67cS1GrowthOut go = sp95ProxyGrowAndRedetect(target, pFeat, refs, headPlans, pinnedEp,
                            sp77aPinCleared, pairMemo, plan.target.ref, fileBudgets, dayBudget, pins, day,
                            seasonMax, headWinEnd, tDur, earlyLock, earlyNom, proxyEarly, proxy.durationSec,
                            lastHeadIntro, prevSeenIntro);
                    if (cancelSeen || sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                    if (go.lastIntro != null) lastHeadPrev = prevSeenIntro;
                    lastHeadIntro = go.lastIntro;
                    prevSeenIntro = go.prevIntro;
                    if (go.published != null) headDecided = true;
                }
                if (!headDecided && !fastEarlyDelivered && fastSeg == null && !fastHitStoredThisRun) {
                    // SP-69a: dropped refs (clip/truncated/dead) that leave fewer than 2 usable
                    // fund replacement full-episode refs before the extension decision.
                    int sp69aBefore = refs.size();
                    boolean sp206Recovered = false;
                    long sp206Eh0 = System.currentTimeMillis();
                    sp69aFillRefs(refs, ordered, headPlans, plan.target.ref, fileBudgets, dayBudget, pins, day);
                    if (refs.size() >= OneAheadPlanner.MIN_REFS && refs.size() > sp69aBefore) {
                        // The fill may have unblocked detection: re-run it so a fresh
                        // null does not force a head extension for an intro inside 0-240 s.
                        sp206Eh0 = System.currentTimeMillis();
                        lastHeadIntro = introOf(headsDetect(pFeat, refs, pairMemo));
                        sp206Recovered = true;
                    }
                    // SP-87: every neighbour in hand shares nothing with the stand-in:
                    // read them again from another release family before the extension decision.
                    if (lastHeadIntro == null && sp87ReplaceDeadCopies(pFeat, refs, ordered, headPlans,
                            plan.target.ref, pairMemo, fileBudgets, dayBudget, pins, day)) {
                        if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                        sp206Eh0 = System.currentTimeMillis();
                        lastHeadIntro = introOf(headsDetect(pFeat, refs, pairMemo));
                        sp206Recovered = true;
                    }
                    // SP-205b: neighbours still in another language are replaced each by itself.
                    if (lastHeadIntro == null && sp205ReplaceCrossDead(pFeat, refs, ordered, headPlans,
                            plan.target.ref, pairMemo, fileBudgets, dayBudget, pins, day)) {
                        if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                        sp206Eh0 = System.currentTimeMillis();
                        lastHeadIntro = introOf(headsDetect(pFeat, refs, pairMemo));
                        sp206Recovered = true;
                    }
                    if (sp206Recovered && sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                    if (sp206Recovered && lastHeadIntro != null) {
                        Sp206EarlyGate sp206Gate = sp206DecideEarly(lastHeadIntro, pFeat, refs, headPlans,
                                pinnedEp, sp77aPinCleared, pairMemo, plan.target.ref, fileBudgets,
                                dayBudget, pins, day, headWinEnd, sp206Eh0, false, lastHeadIntro, prevSeenIntro);
                        lastHeadIntro = sp206Gate.lastHeadIntro;
                        lastHeadPrev = sp206Gate.lastHeadPrev;
                        prevSeenIntro = sp206Gate.prevSeenIntro;
                        if (sp206Gate.publish) {
                            boolean published = publishProxyEarly(target, pFeat, sp206Gate.intro, tDur,
                                    refs.size(), sp206Eh0, sp206Gate.inner, fileBudgets, dayBudget, day,
                                    earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                            if (cancelSeen) return noTimes("cancelled", fileBudgets);
                            if (!sp67cS1Extended && sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2)
                                logSp95(target.videoId, sp95PrefixSec, sp206Gate.intro);
                            safeLog(headWindowLine(headWinEnd, sp206Gate.intro, false, published ? "none" : "proxy-map"));
                            headDecided = true;
                        }
                    }
                    sp201SeedLiveEar(target, refs);
                    if (!headDecided) {
                        boolean wantExtend = shouldExtendHead(lastHeadIntro, headWinEnd)
                                || (lastHeadIntro != null && !sp67cS1AllowPublish(lastHeadIntro, refs));
                        // SP-69b: a strong single rejected only by the window forces a bounded
                        // extension even with fewer than HEAD_EXTEND_MIN_REFS in hand (the seed
                        // makes the step refs-only, so only the cut refs grow).
                        boolean sp69 = lastHeadIntro == null && sp69SeedWindowCut(pFeat, refs, pairMemo);
                        headExtend = wantExtend && (refs.size() >= HEAD_EXTEND_MIN_REFS && canExtendHead(pFeat)
                                || sp69 && !refs.isEmpty());
                        boolean sp348b = headExtend && sp348CrossOnly(refs, lastHeadIntro); // SP-348 (B)
                        if (sp348b) headExtend = false;
                        String why = sp348b ? "cross-lang-only" : headExtend
                                ? (lastHeadIntro == null ? (lastHeadsClipped ? "clipped" : "none") : "touches-end")
                                : !wantExtend ? "loose"
                                        : refs.size() < HEAD_EXTEND_MIN_REFS && !sp69 ? "refs<2" : "no-room";
                        safeLog(headWindowLine(headWinEnd, lastHeadIntro, headExtend, why));
                    }
                }
                sp202FirstWindowDone(target, proxyEarly[0] != null || fastSeg != null || fastEarlyDelivered || fastHitStoredThisRun, headExtend);
                ByteBudget extBudget = sp53JobBudget(dayBudget);
                // SP-90b: the targeted read on the stand-in path. A cut on a neighbour's side
                // reads that one neighbour to where the match must end; a cut at the stand-in's
                // own window end reads the stand-in alone to 360 s. A settled edge publishes
                // here; otherwise the steps below run from the grown heads.
                boolean sp90bStandinGrew = false;
                if (headExtend) {
                    long sp90h0 = System.currentTimeMillis();
                    double sp90bEnd0 = pFeat.head == null ? 0 : pFeat.head.end();
                    Sp90Out sp90 = sp90bAttempt(pFeat, plan.target, refs, headPlans, pinnedEp, sp77aPinCleared,
                            pairMemo, lastHeadIntro, fileBudgets, dayBudget, extBudget, pins, day);
                    if (sp90 != null && sp90.target != null) {
                        pFeat = sp90.target;
                        sp90bStandinGrew = pFeat.head != null && pFeat.head.end() > sp90bEnd0 + 0.5;
                    }
                    if (sp54bCancelled() || cancelSeen || guard.isCancelled())
                        return noTimes("cancelled", fileBudgets);
                    if (sp90 != null) lastHeadIntro = sp90.headIntro;
                    if (sp90 != null && sp90.span != null) {
                        Detector.Segment sp90in = sp90.span;
                        boolean sp90tight = tightIntro(sp90in);
                        boolean sp90inner = !sp90tight && innerIntro(sp90in, null);
                        if (!pinnedInHand(refs, pinnedEp)
                                || !sp77aClearedOk(sp77aPinCleared, refs, sp90in, sp90tight, sp90inner)) {
                            safeLog("detect-early intro=" + String.format(java.util.Locale.US, "%.1f-%.1f",
                                    sp90in.start, sp90in.end) + " ms=" + (System.currentTimeMillis() - sp90h0)
                                    + " refs=" + refs.size() + " held=pinned");
                        } else {
                            publishProxyEarly(target, pFeat, sp90in, tDur, refs.size(), sp90h0, sp90inner,
                                    fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                            if (cancelSeen) return noTimes("cancelled", fileBudgets);
                        }
                        headExtend = false;
                    }
                }
                for (int extStep = 0; extStep < 2 && headExtend; extStep++) {
                    double prevEnd = pFeat.head == null ? 0 : pFeat.head.end();
                    boolean allowLate = OneAheadPlanner.nextHeadSec(pFeat.duration, prevEnd)
                            > OneAheadPlanner.HEAD_EXTENDED_SEC;
                    if (!sp39StepGate(pFeat, plan.target.ref, headPlans, prevEnd, dayBudget)) { headExtend = false; break; }
                    // SP-56: reference-side-only clip (same order as the playing-target step):
                    // skip the stand-in read and extend only the clip-cut references, then re-detect.
                    // SP-90b: after an unsettled stand-in probe the first step is a normal one
                    // (stand-in on to 480 s, every neighbour), so it ends where today's ends.
                    boolean sp56RefsOnly = !(extStep == 0 && sp90bStandinGrew)
                            && lastHeadsClipped && sp39RefSideClipOnly(lastHeadIntro, lastHeadsNotes,
                            pFeat.head == null ? 0 : pFeat.head.end());
                    safeLog(sp56Line(lastHeadsNotes, sp56RefsOnly ? "refs-only" : "normal"));
                    // SP-106: the first neighbour's read runs beside the stand-in's read (2 at a time).
                    if (!sp56RefsOnly) sp106Pair(plan.target, pFeat, false, -1, refs, headPlans, null, allowLate, fileBudgets, dayBudget, extBudget);
                    if (!sp56RefsOnly) pFeat = extendHead(plan.target, pFeat, allowLate, "standin", false, fileBudgets, dayBudget, extBudget, pins);
                    logBytes(day, fileBudgets);
                    if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                    if (!sp56RefsOnly && pFeat.head != null && !(pFeat.head.end() > prevEnd + 0.5)
                            && lastHeadIntro == null && !lastHeadsClipped) break;
                    // CFX2: touches-end / target-side-clipped failures break too.
                    if (!sp56RefsOnly && pFeat.head != null && !(pFeat.head.end() > prevEnd + 0.5)
                            && !sp39RefSideClipOnly(lastHeadIntro, lastHeadsNotes, pFeat.head.end())) break;
                    boolean refGrew = false;
                    java.util.Set<Integer> sp56Only = sp56RefsOnly ? sp56ClipIndices(lastHeadsNotes, refs.size()) : null;
                    for (int i = 0; i < refs.size(); i++) {
                        sp106Turn(i, refs, headPlans, sp56Only, allowLate, fileBudgets, dayBudget, extBudget, pins); // SP-106
                        if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                        if (sp56Only != null && !sp56Only.contains(i)) continue;
                        double before = refs.get(i) == null || refs.get(i).head == null ? 0 : refs.get(i).head.end();
                        refs.set(i, extendHead(headPlans.get(i), refs.get(i), allowLate, "ref:" + i, false, fileBudgets, dayBudget, extBudget, pins));
                        sp106Recharge(); // SP-106
                        double after = refs.get(i) == null || refs.get(i).head == null ? 0 : refs.get(i).head.end();
                        if (after > before + 0.5) refGrew = true;
                        logBytes(day, fileBudgets);
                    }
                    if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                    if (sp56RefsOnly && !refGrew) break;
                    headExtend = false;
                    if (refs.size() >= HEAD_EXTEND_MIN_REFS) {
                        long eh0 = System.currentTimeMillis();
                        String sp58Fp = sp58Fingerprint(true, pFeat, refs);
                        Detector.Result headRes = sp58Cached(sp58Fp, "ext-proxy");
                        if (headRes == null) { headRes = headsDetect(pFeat, refs, pairMemo); sp58Store(sp58Fp, headRes); }
                        Detector.Segment intro = introOf(headRes);
                        lastHeadIntro = intro;
                        double extWinEnd = pFeat.head == null ? 0 : pFeat.head.end();
                        if (intro == null) {
                            // SP-53: same gate on every path — one shared lazy canonical sp49.
                            Sp49Decision sp53d = sp53LazyDecide(pFeat, refs, headRes, extWinEnd,
                                    pinnedEp, pairMemo);
                            safeLog(sp49Line(sp53d.ref, sp53d.span, sp53d.action));
                            // SP-77a fix 1: a cleared pin vetoes the SP-53 single-good-neighbour promotion.
                            if (!sp77aPinCleared && sp53d.publish && sp53SupClear(refs, sp53d.ref, sp53d.span)
                                    && sp67cS1AllowPublish(sp53d.span, refs)) {
                                boolean sp53pub = publishProxyEarly(target, pFeat, sp53d.span, tDur,
                                        refs.size(), eh0, false, fileBudgets, dayBudget, day,
                                        earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                                if (cancelSeen) return noTimes("cancelled", fileBudgets);
                                safeLog(headWindowLine(extWinEnd, sp53d.span, false, sp53pub ? "none" : "proxy-map"));
                                break;
                            } else {
                                logSp42(headRes);
                                // SP-53: hold only on the pin — fetch one more neighbour and
                                // re-run the normal detection (no new publish rule).
                                if (!sp53ConfirmUsed
                                        && sp53NeedsConfirm(sp53d, refs, pinnedEp, extWinEnd)) {
                                    sp53ConfirmUsed = true;
                                    safeLog(sp53Line(sp53d.ref, sp53d.span, "confirm-fetch"));
                                    // SP-284: the single publishes now; the confirm below still runs (it replaces).
                                    if (sp284Publish(sp53d, refs, pinnedEp, extWinEnd, pFeat, pairMemo, sp77aPinCleared,
                                            proxyEarly)) {
                                        publishProxyEarly(target, pFeat, sp53d.span, tDur, refs.size(), eh0, false,
                                                fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                                        if (cancelSeen) return noTimes("cancelled", fileBudgets);
                                        sp284Done(sp53d, proxyEarly);
                                    }
                                    drainIncrementalRefs(plan.target.ref, candidates, ordered, false);
                                    OneAheadPlanner.FilePlan sp53Next =
                                            sp53NextPlan(ordered, refs, pinnedEp, 0);
                                    EpisodeFeatures sp53Extra = null;
                                    boolean sp53BackedOff = true;
                                    try {
                                        sp53BackedOff = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff();
                                    } catch (RuntimeException ignored) { sp53BackedOff = true; }
                                    if (sp53Next != null && refs.size() < OneAheadPlanner.MAX_REFS
                                            && !sp53BackedOff && !isFailedProxyRef(sp53Next.ref)
                                            && !sp53RefsContainId(refs, sp53Next.ref.episodeId)) {
                                        double sp53W = Math.max(extWinEnd,
                                                OneAheadPlanner.seasonFirstHeadSec(
                                                        sp53Next.ref.durationSec, seasonMax));
                                        sp53Extra = obtain(OneAheadPlanner.seasonHeadPlan(sp53Next, sp53W),
                                                newFileBudget(dayBudget, fileBudgets), pins);
                                        logBytes(day, fileBudgets);
                                        if (cancelSeen || guard.isCancelled()) return noTimes("cancelled", fileBudgets);
                                    }
                                    if (sp53Extra != null && sp53Extra.head != null
                                            && !sp53RefsContainId(refs, sp53Extra.id)) {
                                        refs.add(sp53Extra);
                                        headPlans.add(sp53Next);
                                        Detector.Result sp53After = headsDetect(pFeat, refs, pairMemo);
                                        Detector.Segment sp53Intro = introOf(sp53After);
                                        if (sp53Intro != null && sp53SupClear(refs, refs.size() - 1, sp53Intro)
                                                && sp53ConfirmPublish(sp53Intro, extWinEnd, refs, pinnedEp, prevSeenIntro)) {
                                            // SP-53b: the confirm may shrink the single it was fetched
                                            // for — extend the limiting neighbour and re-check first.
                                            Sp53Divert sp53dv = sp53DivertRecheck(pFeat, refs, headPlans, sp53Intro,
                                                    extWinEnd, pinnedEp, prevSeenIntro, pairMemo, plan.target.ref,
                                                    fileBudgets, dayBudget, extBudget, pins, day);
                                            Detector.Segment sp53s = sp53dv.span;
                                            Detector.Segment sp53eff = sp53Intro;
                                            String sp53how = "confirmed";
                                            boolean sp53hold = false;
                                            if (sp53dv.diverted) {
                                                if (sp53s == null || !sp53SupClear(refs, refs.size() - 1, sp53s)
                                                        || !sp53ConfirmPublish(sp53s, extWinEnd, refs, pinnedEp,
                                                                prevSeenIntro)) {
                                                    safeLog(sp53Line(sp53d.ref, sp53d.span, "held"));
                                                    sp53hold = true;
                                                } else {
                                                    sp53eff = sp53dv.span;
                                                    sp53how = "extended-confirm";
                                                }
                                            }
                                            if (!sp53hold && sp67cS1AllowPublish(sp53eff, refs)
                                                    && sp77aClearedOk(sp77aPinCleared, refs, sp53eff, tightIntro(sp53eff), innerIntro(sp53eff, null))) {
                                                boolean sp53pub2 = publishProxyEarly(target, pFeat, sp53eff, tDur,
                                                        refs.size(), eh0, false, fileBudgets, dayBudget, day,
                                                        earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                                                if (cancelSeen) return noTimes("cancelled", fileBudgets);
                                                safeLog(sp53Line(sp53d.ref, sp53d.span, sp53how));
                                                safeLog(headWindowLine(extWinEnd, sp53eff, false,
                                                        sp53pub2 ? "none" : "proxy-map"));
                                                break;
                                            } else if (!sp53hold) {
                                                safeLog(sp53Line(sp53d.ref, sp53d.span, "held"));
                                            }
                                        } else {
                                            if (sp53Intro == null && sp284Early != null && proxyEarlyStoredThisRun && earlyStoredThisRun) {
                                                sp211TakeBackProxyEarly(target);
                                                proxyEarly[0] = null;
                                                sp284Early = null;
                                            }
                                            safeLog(sp53Line(sp53d.ref, sp53d.span, "held"));
                                            logSp42(sp53After);
                                        }
                                    } else {
                                        if (sp53Next != null && sp53Extra == null) {
                                            recordFailedProxyRef(sp53Next.ref);
                                        }
                                        safeLog(sp53Line(sp53d.ref, sp53d.span, "held"));
                                    }
                                }
                            }
                        }
                        // SP-53b: re-check the limiting neighbour first (held skips the publish;
                        // same publish eligibility as D1/P1: an ineligible span diverts nothing).
                        Sp53Divert sp53dv = null;
                        if (intro != null && (tightIntro(intro) || innerIntro(intro, null))
                                && !touchesHeadEnd(intro, extWinEnd)
                                && sp67cS1AllowPublish(intro, refs) && pinnedInHand(refs, pinnedEp)
                                && sp77aClearedOk(sp77aPinCleared, refs, intro, tightIntro(intro), innerIntro(intro, null)))
                            sp53dv = sp53DivertRecheck(pFeat, refs, headPlans, intro, extWinEnd,
                                    pinnedEp, null, pairMemo, plan.target.ref,
                                    fileBudgets, dayBudget, extBudget, pins, day);
                        boolean sp53held = sp53dv != null && sp53dv.diverted && sp53dv.span == null;
                        if (sp53dv != null && sp53dv.diverted && sp53dv.span != null) intro = sp53dv.span;
                        if (sp53held) {
                            sp53LogHold(intro, refs.size(), eh0);
                        } else {
                        boolean tight = tightIntro(intro);
                        boolean inner = !tight && innerIntro(intro, null);
                        boolean sp67cS1AllowPxExt = sp67cS1AllowPublish(intro, refs);
                        boolean settled = intro != null && (tight || inner) && !touchesHeadEnd(intro, extWinEnd)
                                && sp67cS1AllowPxExt;
                        if (settled) {
                            String span = String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
                            if (!pinnedInHand(refs, pinnedEp)
                                    || !sp77aClearedOk(sp77aPinCleared, refs, intro, tight, inner)) {
                                safeLog("detect-early intro=" + span + " ms=" + (System.currentTimeMillis() - eh0)
                                        + " refs=" + refs.size() + " held=pinned");
                            } else {
                                publishProxyEarly(target, pFeat, intro, tDur, refs.size(), eh0, inner,
                                        fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                                if (cancelSeen) return noTimes("cancelled", fileBudgets);
                            }
                        } else if (extStep == 0 && (extWinEnd > prevEnd + 0.5
                                || (sp56RefsOnly && refGrew
                                        && !sp39RefSideClipOnly(intro, lastHeadsNotes, extWinEnd)))
                                && canExtendHead(pFeat)
                                && (shouldExtendHead(intro, extWinEnd) || (intro != null && !sp67cS1AllowPxExt))) {
                            headExtend = true;
                            String why = intro == null
                                    ? (headRes != null && headRes.clipped ? "clipped" : "none") : "touches-end";
                            safeLog(headWindowLine(extWinEnd, intro, true, why));
                        } else if (intro != null) {
                            String span = String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
                            if (extStep == 0 && extWinEnd > prevEnd + 0.5 && canExtendHead(pFeat)
                                    && !shouldExtendHead(intro, extWinEnd)) {
                                safeLog(headWindowLine(extWinEnd, intro, false, "loose"));
                            }
                            safeLog("detect-early intro=" + span + " ms=" + (System.currentTimeMillis() - eh0)
                                    + " refs=" + refs.size() + " held=button-only");
                        }
                        }
                    }
                }
                // SP-344: the theme matcher on the stand-in's head the compare read past the fast pass's last step
                if (proxyEarly[0] == null && fastSeg == null && !fastEarlyDelivered && !fastHitStoredThisRun
                        && !earlyStoredThisRun && lastHeadIntro == null)
                    sp344SecondWindow(target, plan.target.ref, pFeat, true, fileBudgets, dayBudget, day);
                if (cancelSeen) return noTimes("cancelled", fileBudgets);
                // SP-211: as on the direct path, through SP-206's stand-in publish call (head line-up + map).
                if (proxyEarly[0] == null && fastSeg == null && !fastEarlyDelivered && !fastHitStoredThisRun
                        && !earlyStoredThisRun) {
                    long sp211h0 = System.currentTimeMillis();
                    Detector.Segment sp211 = sp211HeldEarly(pFeat, refs, lastHeadIntro, pinnedEp, sp77aPinCleared,
                            pairMemo, plan.target.ref, candidates, ordered, headOi, true);
                    if (sp211 != null && !sp54bCancelled() && !cancelSeen && !guard.isCancelled()) {
                        // (review D3) a same-length copy is published only after P's own tail, with the final's own
                        // head+tail agreement (below); a capped copy maps here with its two intro windows at one shift.
                        if (!sp50Capped(proxy.durationSec, pFeat.duration, target.durationSec)) {
                            sp211Carry = lastHeadIntro;
                            safeLog(sp211Line(sp211, "hold", "wait-tail", Double.NaN));
                        } else sp211PublishStandIn(target, pFeat, sp211, tDur, refs.size(), sp211h0, fileBudgets, dayBudget,
                                day, earlyLock, earlyNom, proxyEarly, proxy.durationSec, null);
                        if (cancelSeen) return noTimes("cancelled", fileBudgets);
                    }
                }
                sp63ExtSpent = extBudget.remaining() <= 0L;
                sp292HeadIntro = lastHeadIntro;
                } finally {
                    sp106Drop(); // SP-106: every exit of the steps (break, return, throw) ends a partner read
                    playingHeadsPhase = false;
                }
                if (sp54bCancelled()) return noTimes("cancelled", fileBudgets); // (review) a cancelled job ends as cancelled
                sp201SeedLiveEar(target, refs);
                // SP-201: when < 2 viable neighbour episodes remain after the head pass, abort before spending
                // 30-60 s / 80+ MB reading stand-in and neighbour tails only to refuse at refs.size() < 2 below.
                if (refs.size() < 2 && refs.size() + sp201RemainingViable(ordered, headOi, refs) < 2) {
                    drainIncrementalRefs(plan.target.ref, candidates, ordered, true);
                    if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                    if (refs.size() + sp201RemainingViable(ordered, headOi, refs) < 2) {
                        if (cancelSeen) return noTimes("cancelled", fileBudgets);
                        proxySkipLog("proxy-refs", proxyRows, target);
                        return null;
                    }
                }
                // SP-171: the full step is already known to drop this stand-in (it reuses the failed early head
                // lock, or computes the same window places from the same span): no tails are read for it.
                // TV 12-03: four tail reads took 63.6 and 65.0 s before the same refusal came again.
                String sp171 = !SP171_ENABLED || proxyEarly[0] != null || pFeat == null ? null
                        : sp171DoomedWhy(sp50Capped(proxy.durationSec, pFeat.duration, target.durationSec),
                                sp171GeomNow(sp171Geom, pFeat.head == null ? Double.NaN : pFeat.head.end(), sp171GeomHeadEnd),
                                earlyLock[0] != null, earlyLock[0] != null && earlyLock[0].ok, earlyNom[0],
                                sp171HeadNom(pFeat.head), sp113Nom);
                if (sp171 != null) {
                    sp171LineForTest = "sp171 stand-in dropped before the tails why=" + sp171;
                    safeLog(sp171LineForTest);
                    if (playingEpisode && !cancelSeen && !guard.isCancelled()) {
                        sp292NoteProxyIntro(sp292HeadIntro, pFeat, tDur, proxy.durationSec);
                    }
                    if ("head-lock".equals(sp171)) proxySkipLog("duration-gate", proxyRows, target); // the full step's own line
                    return null;
                }
                cr19RunTextNow(target, tDur > 0 ? tDur : target.durationSec, day, fileBudgets, dayBudget);
                EpisodeFeatures sp211PHead = pFeat; // the hook's inputs (its cached head result is keyed on them)
                pFeat = mergeTail(plan.target, pFeat, fileBudgets, dayBudget, pins);
                logBytes(day, fileBudgets);
                // SP-211 (review D3): the held loose opening goes out only now, after P's own tail and before the
                // neighbour tails, when the final's own head+tail line-up agrees. T's tail window is read HERE at
                // the final's place and kept: the final uses it instead of reading it (moved, not added).
                double[] n211 = sp211Carry == null || windows == null ? null : OneAheadProxy.nominals(pFeat, tDur);
                if (n211 != null) {
                    try {
                        sp211TTail = fetchTargetWindow(target, n211[1], OneAheadProxy.WIN_S,
                                newFileBudget(dayBudget, fileBudgets), guard);
                        sp211TNom = n211[1];
                        logBytes(day, fileBudgets);
                    } catch (DemuxException e) {
                        if (e.kind == DemuxException.Kind.CANCELLED) return noTimes("cancelled", fileBudgets);
                    }
                }
                Detector.Segment sp211Late = sp211Carry == null || proxyEarly[0] != null || fastSeg != null
                        || fastEarlyDelivered || fastHitStoredThisRun || earlyStoredThisRun ? null
                        : sp211HeldEarly(sp211PHead, refs, sp211Carry, pinnedEp, sp77aPinCleared, pairMemo,
                                plan.target.ref, candidates, ordered, headOi, true);
                if (sp211Late != null && !sp54bCancelled() && !cancelSeen && !guard.isCancelled()) {
                    Sp211Tail tl = sp211TTail == null ? null : new Sp211Tail(OneAheadProxy.alignOne(new Correlator(),
                            sp211TTail, n211[1], OneAheadProxy.slice(pFeat.tail, n211[1] - OneAheadProxy.SEARCH_S,
                                    OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S), n211[1] - OneAheadProxy.SEARCH_S),
                            n211[0], n211[1]);
                    if (tl == null) safeLog(sp211Line(sp211Late, "hold", "tail", Double.NaN));
                    else sp211PublishStandIn(target, pFeat, sp211Late, tDur, refs.size(), System.currentTimeMillis(),
                            fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, proxy.durationSec, tl);
                    if (cancelSeen) return noTimes("cancelled", fileBudgets);
                }
                for (int i = 0; i < refs.size(); i++) {
                    refs.set(i, mergeTail(headPlans.get(i), refs.get(i), fileBudgets, dayBudget, pins));
                    logBytes(day, fileBudgets);
                }
                if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                drainIncrementalRefs(plan.target.ref, candidates, ordered, true);
                // SP-63 stop-not-yield: a hopeless intro search ends after credits work, so the
                // queued same-show next job runs at once. The step gate is only asked when the
                // geometry still allows (no double log in the hopeless case).
                double sp63HeadEnd = pFeat.head == null ? 0 : pFeat.head.end();
                boolean sp63CanExtend = canExtendHead(pFeat);
                boolean sp63GateAllows = !sp63CanExtend
                        || sp39StepGate(pFeat, plan.target.ref, headPlans, sp63HeadEnd, dayBudget);
                long sp63Ph = -1L;
                try { AdaptivePace ap63 = introPace; sp63Ph = ap63 == null ? -1L : ap63.playheadMs(); } catch (RuntimeException ignored) { }
                sp63Why = sp63HopelessWhy(sp63CanExtend, sp63GateAllows,
                        sp63ExtSpent,
                        sp63Ph, streamPickMs, System.currentTimeMillis(),
                        pFeat.duration, sp63HeadEnd, OneAheadTrigger.refsReady(candidates));
                sp63Stop = sp63Why != null && refs.size() >= 2 && !cancelSeen && !guard.isCancelled()
                        && OneAheadTrigger.sp63NextQueued(target.videoId);
                if (!sp63Stop && refs.size() >= EARLY_STOP_MIN_REFS && refs.size() < OneAheadPlanner.MAX_REFS
                        && headOi < ordered.size()) {
                    String sp58Fp = sp58Fingerprint(false, pFeat, refs);
                    Detector.Result full = sp58Cached(sp58Fp, "check-proxy");
                    if (full == null) { full = sp76StopDetect(stopDetector, pFeat, refs, hintPass(pFeat, refs, pairMemo), pairMemo); sp58Store(sp58Fp, full); }
                    List<EpisodeFeatures> fewer = refs.subList(0, refs.size() - 1);
                    Detector.Result prev = sp76StopDetect(stopDetector, pFeat, fewer, hintPass(pFeat, fewer, pairMemo), pairMemo);
                    if (introOf(full) == null) logSp42(full); else sp190LogFound(full);
                    if (shouldStopEarly(refs.size(), isCached(ordered.get(headOi)), full, prev)) headOi = ordered.size();
                }
            }
            Detector.Segment sp261Prev = null; // SP-261: the opening the loop's previous check found (inner stability)
            for (int oi = headOi; !sp63Stop && oi < ordered.size(); oi++) {
                if (refs.size() >= OneAheadPlanner.MAX_REFS) break;
                OneAheadPlanner.FilePlan rp = ordered.get(oi);
                // SP-53: never re-add a ref already in hand (the confirm extra).
                if (rp != null && rp.ref != null && sp53RefsContainId(refs, rp.ref.episodeId)) continue;
                EpisodeFeatures r = obtain(rp, newFileBudget(dayBudget, fileBudgets), pins);
                logBytes(day, fileBudgets);
                if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
                if (r == null) {
                    if (rp != null && rp.ref != null) {
                        safeLog("ref ep=" + rp.ref.episodeId + " bytes=0 secs=0 reason=" + lastRefFailure
                                + " cont=" + rp.ref.container + " size=" + rp.ref.fileSize);
                    }
                    recordFailedProxyRef(rp == null ? null : rp.ref);
                    continue;
                }
                if (sp62Truncated(r, tDur)) {
                    safeLog(String.format(java.util.Locale.US, "sp62 truncated role=ref:%d audio_end=%.1f stated=%.1f action=drop", refs.size(), r.audioEnd, r.duration));
                    recordFailedProxyRef(rp.ref);
                    continue;
                }
                refs.add(r);
                if (refs.size() < EARLY_STOP_MIN_REFS && refs.size() < OneAheadPlanner.MAX_REFS
                        && oi + 1 < ordered.size()) {
                    // SP-41e2: match after EACH reference (was: only from EARLY_STOP_MIN_REFS).
                    // The stop rule below is unchanged, so every trust rule still holds.
                    long sd0 = System.currentTimeMillis();
                    int[] sm0 = memoMarks(pairMemo);
                    Detector.Result early = sp76StopDetect(stopDetector, pFeat, refs, hintPass(pFeat, refs, pairMemo), pairMemo);
                    safeLog(sp41e2DetectLine(refs.size(), sp41e2Result(early, false))
                            + " ms=" + (System.currentTimeMillis() - sd0) + memoLine(pairMemo, sm0));
                    if (introOf(early) == null) logSp42(early); else sp190LogFound(early);
                    sp261NextStandInEarly(target, pFeat, early, refs, pinnedEp, sp77aPinCleared, sp261Prev, tDur, sd0,
                            fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, proxy.durationSec);
                    if (!playingEpisode && cancelSeen) return noTimes("cancelled", fileBudgets);
                    if (introOf(early) != null) sp261Prev = introOf(early);
                }
                if (refs.size() < EARLY_STOP_MIN_REFS || refs.size() >= OneAheadPlanner.MAX_REFS
                        || oi + 1 >= ordered.size()) continue;
                String sp58FpLoop = sp58Fingerprint(false, pFeat, refs);
                Detector.Result full = sp58Cached(sp58FpLoop, "check-proxy");
                if (full == null) { full = sp76StopDetect(stopDetector, pFeat, refs, hintPass(pFeat, refs, pairMemo), pairMemo); sp58Store(sp58FpLoop, full); }
                List<EpisodeFeatures> fewer = refs.subList(0, refs.size() - 1);
                Detector.Result prev = sp76StopDetect(stopDetector, pFeat, fewer, hintPass(pFeat, fewer, pairMemo), pairMemo);
                if (introOf(full) == null) logSp42(full); else sp190LogFound(full);
                sp261NextStandInEarly(target, pFeat, full, refs, pinnedEp, sp77aPinCleared, sp261Prev, tDur,
                        System.currentTimeMillis(), fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly,
                        proxy.durationSec);
                if (!playingEpisode && cancelSeen) return noTimes("cancelled", fileBudgets);
                if (introOf(full) != null) sp261Prev = introOf(full);
                if (shouldStopEarly(refs.size(), isCached(ordered.get(oi + 1)), full, prev)) {
                    safeLog(sp41e2DetectLine(refs.size(), sp41e2Result(full, true)));
                    break;
                }
            }
            if (refs.size() < 2) {
                if (cancelSeen) return noTimes("cancelled", fileBudgets);
                proxySkipLog("proxy-refs", proxyRows, target);
                return null;
            }
            awaitPlayback();
            if (guard.isCancelled() || !HeapGate.fits(HeapGate.DETECT_BYTES)) return noTimes("cancelled", fileBudgets);
            long pFinal0 = System.currentTimeMillis();
            int[] rmP0 = new int[]{retryForRun.hits, retryForRun.misses};
            java.util.Map<String, double[]> hints = hintPass(pFeat, refs, pairMemo);
            boolean hhP = lastHintHit;
            Detector finalDetector = detectors.create(false);
            finalDetector.pairMemo = pairMemo;
            finalDetector.retryMemo = retryForRun;
            String sp58Fp = sp58Fingerprint(false, pFeat, refs);
            sp167LastChance = true; // SP-167: a blind speed retry that waited runs at the final compare
            Detector.Result found;
            try {
                found = sp58Cached(sp58Fp, "final-proxy");
                if (found == null) { found = sp76StopDetect(finalDetector, pFeat, refs, hints, pairMemo); sp58Store(sp58Fp, found); }
                else if (sp167Waits > 0) found = sp76StopRetry(found, finalDetector, pFeat, refs, pairMemo);
            } finally {
                sp167LastChance = false; // (review) a direct run after a failed stand-in starts without it
            }
            sp41nLog(System.currentTimeMillis() - pFinal0, hintWord(hints, hhP), retryForRun, rmP0);
            if (introOf(found) == null) logSp42(found);
            else {
                sp190LogFound(found);
                if (playingEpisode && !cancelSeen && !guard.isCancelled()) {
                    sp292NoteProxyIntro(introOf(found), pFeat, tDur, proxy.durationSec);
                }
            }
            sp170EarShadow(target, refs, introOf(found)); // SP-170: measurement only, behind a switch
            pairMemo.clear(); retryForRun.clear();
            // SP-50: a corroborated capped gap takes the two clamped intro-anchored windows with a
            // constant shift and publishes INTRO only; every other copy keeps today's path verbatim.
            boolean capped = sp50Capped(proxy.durationSec, pFeat.duration, target.durationSec);
            OneAheadProxy.Align a;
            OneAheadResult mapped = new OneAheadResult(target.videoId, target.fileSize, target.headHash,
                    OneAheadResult.DETECTOR_VERSION);
            mapped.fileDurationSec = tDur;
            if (capped) {
                a = mapProxyCapped(target, pFeat, found, refs, tDur, mapped,
                        earlyLock, earlyNom, dayBudget, fileBudgets, day, proxyRows);
                if (a == null) return null;
            } else {
            double[] noms = OneAheadProxy.nominals(pFeat, tDur);
            if (noms == null || windows == null) {
                if (windows == null) proxySkipLog("setting", proxyRows, target);
                else proxySkipLog("duration-gate", proxyRows, target);
                return null;
            }
            boolean reuseHead = earlyLock[0] != null && (Math.abs(noms[0] - earlyNom[0]) < 1e-6
                    || Math.abs(sp113Nom - earlyNom[0]) < 1e-6
                    || (earlyLock[0].ok && Math.abs(sp164Nom - earlyNom[0]) < 1e-6)); // review 12-03: only a lock that held
            if (reuseHead && !earlyLock[0].ok) {
                proxySkipLog("duration-gate", proxyRows, target);
                return null;
            }
            double headNomUsed = reuseHead ? earlyNom[0] : noms[0];
            int heard0 = sp41xHeardWindows;
            float[] tHead = null, tTail;
            try {
                if (!reuseHead) {
                    tHead = fetchTargetWindow(target, noms[0], OneAheadProxy.WIN_S,
                            newFileBudget(dayBudget, fileBudgets), guard);
                    logBytes(day, fileBudgets);
                }
                if (sp211TTail != null && sp211TNom == noms[1]) tTail = sp211TTail; // SP-211 (D3): already read
                else {
                    tTail = fetchTargetWindow(target, noms[1], OneAheadProxy.WIN_S,
                            newFileBudget(dayBudget, fileBudgets), guard);
                    logBytes(day, fileBudgets);
                }
            } catch (DemuxException e) {
                if (e.kind == DemuxException.Kind.CANCELLED) return noTimes("cancelled", fileBudgets);
                proxySkipLog(e.getClass().getSimpleName(), proxyRows, target);
                return null;
            }
            if ((!reuseHead && tHead == null) || tTail == null) {
                proxySkipLog("window-null", proxyRows, target);
                return null;
            }
            Correlator corr = new Correlator();
            OneAheadProxy.Lock h;
            if (reuseHead) {
                h = earlyLock[0];
            } else {
                float[] pSearchHead = OneAheadProxy.slice(pFeat.head, noms[0] - OneAheadProxy.SEARCH_S,
                        OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S);
                h = OneAheadProxy.alignOne(corr, tHead, noms[0], pSearchHead, noms[0] - OneAheadProxy.SEARCH_S);
                if (!h.ok && sp41xHeardWindows > heard0) { // SP-113: a failed heard lock is no verdict
                    double[] rn = {noms[0]};
                    OneAheadProxy.Lock r = sp113Retry(target, pFeat, introOf(found), dayBudget, fileBudgets,
                            guard, false, rn);
                    if (cancelSeen) return noTimes("cancelled", fileBudgets); // SP-113 review: a cancel during the retry read ends the job
                    if (r != null) { h = r; headNomUsed = rn[0]; tHead = sp113Win; }
                }
            }
            float[] pSearchTail = OneAheadProxy.slice(pFeat.tail, noms[1] - OneAheadProxy.SEARCH_S,
                    OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S);
            OneAheadProxy.Lock t = OneAheadProxy.alignOne(corr, tTail, noms[1], pSearchTail, noms[1] - OneAheadProxy.SEARCH_S);
            a = OneAheadProxy.decide(h, t, headNomUsed + OneAheadProxy.WIN_S / 2, noms[1] + OneAheadProxy.WIN_S / 2);
            if (a == null) {
                proxySkipLog("duration-gate", proxyRows, target);
                return null;
            }
            for (Detector.Segment s : found.segments) {
                if ("intro".equals(s.type) && !sp67cS1AllowPublish(s.end, refs)) continue;
                double ms = OneAheadProxy.map(s.start, a, tDur), me = OneAheadProxy.map(s.end, a, tDur);
                if (me > ms && "intro".equals(s.type) && !sp331bInside(target, pFeat, s.start, s.end, a, new double[]{headNomUsed, noms[1]},
                        new float[][]{reuseHead ? sp331bEarlyWin : tHead, tTail}, fileBudgets, dayBudget, guard)) {
                    if (cancelSeen) return noTimes("cancelled", fileBudgets);
                    continue;
                }
                if (me > ms) mapped.segments.add(new OneAheadResult.Segment(s.type, ms, me,
                        s.gates.contains("eof_agree"), OneAheadResult.SOURCE));
            }
            }
            Detector.Segment earlyProxy = proxyEarly[0] != null ? proxyEarly[0] : fastSeg;
            if (earlyProxy != null) {
                OneAheadResult.Segment fi = null;
                for (OneAheadResult.Segment s : mapped.segments) if ("intro".equals(s.type)) { fi = s; break; }
                boolean keep = fi != null && Math.abs(fi.start - earlyProxy.start) <= 1.0
                        && Math.abs(fi.end - earlyProxy.end) <= 1.0
                        && earlyProxy.start >= fi.start && earlyProxy.end <= fi.end;
                if (!keep)
                    safeLog(String.format(java.util.Locale.US, "detect-early replaced early=%.1f-%.1f final=%s",
                            earlyProxy.start, earlyProxy.end,
                            fi == null ? "none" : String.format(java.util.Locale.US, "%.1f-%.1f", fi.start, fi.end)));
                if (!keep && sp284Early != null && earlyProxy == proxyEarly[0])
                    safeLog(String.format(java.util.Locale.US, "sp284 early single contradicted by confirm early=%.1f-%.1f final=%s",
                            sp284Early.start, sp284Early.end,
                            fi == null ? "none" : String.format(java.util.Locale.US, "%.1f-%.1f", fi.start, fi.end)));
            }
            for (OneAheadResult.Segment b : borrowed) {
                if ("intro".equals(b.type) && borrowedIntroWeak && !detectorAgrees(mapped.segments, b)) continue;
                mapped.segments.removeIf(s -> s.type.equals(b.type));
                mapped.segments.add(b);
            }
            long proxyBytes = used(fileBudgets) - bytesBefore;
            long savedEst = OneAheadPlanner.estimate(target, OneAheadPlanner.Mode.FULL);
            safeLog(String.format(java.util.Locale.US,
                    "proxy target bytes=%d saved_est=%d shift=%.3f drift=%.3f",
                    proxyBytes, savedEst, a.shift, a.drift));
            // SP-50 MINOR: a capped copy that mapped nothing (credits were dropped) falls back to
            // the target for credits instead of saving a finished-empty result.
            if (capped && mapped.segments.isEmpty()) return null;
            // SP-54b: a cancelled old job never stores (prompt restart for the new file).
            if (sp54bCancelled()) return noTimes("cancelled", fileBudgets);
            attempts.mark(attemptKey, showId == null ? "" : showId, day);
            OneAheadResult sp354Fin = finalMerged(mapped);
            sp354Fin.introTight = sp354Tight(sp354Fin, introOf(found));
            sp354Fin.creditsTight = sp354Tight(sp354Fin, creditsOf(found)); // CR-3
            results.save(sp354Fin);
            finalStoredThisRun = true;
            attempts.markDone(attemptKey, day);
            if (!mapped.segments.isEmpty()) {
                rememberDetectorLang(showId, target, pFeat.language);
                sp312SaveProxyAnchor(target.videoId, pFeat, mapped, found);
            }
            if (sp63Stop) {
                boolean sp63Credits = false;
                for (OneAheadResult.Segment s : mapped.segments)
                    if (s != null && "credits".equals(s.type)) { sp63Credits = true; break; }
                safeLog("sp63 stop intro=hopeless why=" + sp63Why + " next_queued=yes credits=" + (sp63Credits ? "saved" : "none"));
            }
            if (mapped.segments.isEmpty()) return noTimes("no-segments", fileBudgets);
            return new Outcome(Status.DONE, "ok", mapped, used(fileBudgets), 0);
        } // end for (each proxy candidate; refused header-only copies continue above)
            proxySkipLog(exhaustReason != null ? exhaustReason : "pick-null", proxyRows, target);
            return null;
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            proxySkipLog(e.getClass().getSimpleName(), proxyRows, target);
            return null;
        } finally {
            // SP-67a2 fix D: every proxy exit (including an early return null before oi==0
            // that falls back to the direct pass) cancels the overlap fetch and joins the
            // ref-1 thread, so no overlap outlives the proxy pass and its cancel can never
            // poison the run-wide flag the direct fallback depends on. Idempotent after oi==0.
            sp67a2CancelAndJoin();
            clearFastProxyHead();
            clearStandIn();
            logBytes(day, fileBudgets);
            for (String k : pins) features.unpin(k);
        }
    }

    private static final class Sp206EarlyGate {
        final Detector.Segment intro;
        final String span;
        final boolean inner;
        final boolean sp67cS1Allow;
        final boolean publish;
        final boolean touchesEndOrPrefix;
        final Detector.Segment lastHeadIntro;
        final Detector.Segment lastHeadPrev;
        final Detector.Segment prevSeenIntro;
        Sp206EarlyGate(Detector.Segment intro, String span, boolean inner, boolean sp67cS1Allow,
                       boolean publish, boolean touchesEndOrPrefix, Detector.Segment lastHeadIntro,
                       Detector.Segment lastHeadPrev, Detector.Segment prevSeenIntro) {
            this.intro = intro;
            this.span = span;
            this.inner = inner;
            this.sp67cS1Allow = sp67cS1Allow;
            this.publish = publish;
            this.touchesEndOrPrefix = touchesEndOrPrefix;
            this.lastHeadIntro = lastHeadIntro;
            this.lastHeadPrev = lastHeadPrev;
            this.prevSeenIntro = prevSeenIntro;
        }
    }

    /** SP-211: an opening that starts within this of the playhead is not published early (already reached). */
    static final double SP211_MIN_LEAD_SEC = 5.0;

    /**
     * SP-211 gate (pure): "publish", or the first rule word that holds a loose head opening. Every final-pass rule
     * on the intro side is either run here on what is in hand, or its missing data holds the opening: behind (the
     * playhead is past it), not-loose (tight/inner have their own SP-206 rules), refs (the final needs 2 neighbours
     * and a 2-member group), pinned (premiere vote), touches-end (final cut rule), borrowed (a borrowed opening
     * replaces the detector's), more-refs (a neighbour may still join), dup-tail (a tail may still drop a neighbour:
     * dupRatio = largest head one-lag share / dupHeadConfirm, from the head detect's memo).
     */
    static String sp211Decide(Detector.Segment intro, double winEnd, int refsInHand, boolean pinned,
            boolean prefixAllow, boolean borrowedIntro, boolean refsFinal, double dupRatio, long playheadMs) {
        if (intro == null) return "none";
        if (sp211Behind(intro.start, playheadMs)) return "behind";
        if (tightIntro(intro) || innerIntro(intro, null)) return "not-loose";
        if (refsInHand < OneAheadPlanner.MIN_REFS || intro.refCount < OneAheadPlanner.MIN_REFS) return "refs";
        if (!pinned) return "pinned";
        if (touchesHeadEnd(intro, winEnd) || !prefixAllow) return "touches-end";
        if (borrowedIntro) return "borrowed";
        if (!refsFinal) return "more-refs";
        return dupRatio < 1.0 ? "publish" : "dup-tail";
    }

    /** SP-211: an opening starting at startSec (on the playhead's clock) is behind a known playhead (pure). */
    static boolean sp211Behind(double startSec, long playheadMs) {
        return playheadMs >= 0 && startSec - SP211_MIN_LEAD_SEC <= playheadMs / 1000.0;
    }

    /** SP-211 (review minor 3, pure): an unknown playhead falls back to wall time since the stream pick, as
     * sp39PlayheadAllows does; no pick time stays unknown (-1). */
    static long sp211PlayheadOr(long playheadMs, long streamPickMs, long nowMs) {
        if (playheadMs >= 0) return playheadMs;
        return streamPickMs > 0 ? Math.max(0L, nowMs - streamPickMs) : -1L;
    }

    /** SP-211: the playing file's playhead in ms (with the stream-pick fallback), -1 when unknown. */
    private long sp211PlayheadMs() {
        long ph;
        try { AdaptivePace ap = introPace; ph = ap == null ? -1L : ap.playheadMs(); } catch (RuntimeException ignored) { ph = -1L; }
        return sp211PlayheadOr(ph, streamPickMs, System.currentTimeMillis());
    }

    /** SP-211 (review B2): takes back this run's stand-in early store after the stand-in step ended without its final
     * store: the run's snapshot (what another run stored) is written back as found, or the file is deleted when there
     * was none. The flags clear only when that worked, so a failed take-back still blocks a second early store and the
     * run's own end clears it as before. Never throws. */
    private void sp211TakeBackProxyEarly(OneAheadPlanner.FileRef target) {
        try {
            OneAheadResult snap = runSnapshot;
            if (snap != null) results.save(snap);
            else if (!results.delete(target.videoId)
                    && hasAnyIntroSegment(results.load(target.videoId, target.fileSize, target.headHash))) return;
            earlyStoredThisRun = false;
            proxyEarlyStoredThisRun = false;
            if (sp284Early != null) safeLog(String.format(java.util.Locale.US,
                    "sp284 early single contradicted by confirm early=%.1f-%.1f final=none why=stand-in-refused",
                    sp284Early.start, sp284Early.end));
            safeLog("detect-early cleared vid=" + target.videoId + " why=stand-in-refused restored="
                    + (snap == null ? 0 : snap.segments.size()));
        } catch (IOException | RuntimeException ignored) {
            // the run's own end clears it (runOnce finally)
        }
    }

    /** SP-211 (review D3): the final's own tail lock and window places for a stand-in early map. */
    static final class Sp211Tail {
        final OneAheadProxy.Lock lock;
        final double headNom, tailNom;
        boolean refused;
        Sp211Tail(OneAheadProxy.Lock lock, double headNom, double tailNom) {
            this.lock = lock; this.headNom = headNom; this.tailNom = tailNom;
        }
    }

    /** SP-211: the stand-in publish of a held loose opening and its one log line. behind is decided on the MAPPED
     * range (the playing file's clock) with the playhead at the store (review B1); a store that stored nothing is no
     * publish (minor 2); tail (null for a capped copy) makes the map need the final's head+tail agreement (D3). */
    private boolean sp211PublishStandIn(OneAheadPlanner.FileRef target, EpisodeFeatures pFeat, Detector.Segment intro,
            double tDur, int refCount, long h0, List<ByteBudget> fileBudgets, ByteBudget dayBudget, String day,
            OneAheadProxy.Lock[] earlyLock, double[] earlyNom, Detector.Segment[] proxyEarly, double listedDurSec,
            Sp211Tail tail) {
        final String[] why = {"proxy-map"};
        final double[] lead = {Double.NaN};
        final Detector.Segment[] seg = {intro};
        boolean pub = publishProxyEarly(target, pFeat, intro, tDur, refCount, h0, false, fileBudgets, dayBudget, day,
                earlyLock, earlyNom, proxyEarly, listedDurSec, m -> {
                    long ph = sp211PlayheadMs();
                    seg[0] = m;
                    lead[0] = ph < 0 ? Double.NaN : m.start - ph / 1000.0;
                    why[0] = sp211Behind(m.start, ph) ? "behind" : "store";
                    return "store".equals(why[0]);
                }, tail);
        if (tail != null && tail.refused) why[0] = "tail";
        safeLog(sp211Line(seg[0], pub ? "publish" : "hold", pub ? "ok" : why[0], lead[0]));
        return pub;
    }

    /** SP-211 log line: numbers and rule words only. */
    static String sp211Line(Detector.Segment intro, String action, String why, double leadSec) {
        return String.format(java.util.Locale.US, "sp211 held-opening intro=%.1f-%.1f lead=%s action=%s why=%s",
                intro.start, intro.end, Double.isNaN(leadSec) ? "na" : String.format(java.util.Locale.US, "%.1f", leadSec),
                action, why);
    }

    /** SP-211 (duplicate rule, tail clause): largest head one-lag share of any neighbour over dupHeadConfirm, read
     * from the pair memo the head detect filled (no correlation; hit counters restored). The tail clause can drop
     * a neighbour only at a ratio >= 1. +inf (hold) on any memo miss or a config where the tail alone decides. */
    static double sp211HeadDupRatio(EpisodeFeatures t, List<EpisodeFeatures> refs, Detector.PairMemo memo, Detector d) {
        if (t == null || t.head == null || refs == null || memo == null || d == null || d.pairSource != null
                || d.cfg == null || !d.cfg.dupOneLag || d.cfg.probeEvery > 0 || !(d.cfg.dupHeadConfirm > 0))
            return Double.POSITIVE_INFINITY;
        int h0 = memo.hits, m0 = memo.misses;
        double max = 0.0;
        try {
            for (EpisodeFeatures r : refs) {
                double[] frac = new double[2];
                if (r == null || r.head == null || memo.get(t.head, r.head, true, 1, d.cfg, t.fileEnd(), r.fileEnd(),
                        0, frac) == null) return Double.POSITIVE_INFINITY;
                max = Math.max(max, frac[0]);
            }
        } finally {
            memo.hits = h0;
            memo.misses = m0;
        }
        return max / d.cfg.dupHeadConfirm;
    }

    /** SP-211: no neighbour can join before the final compare: the list is full, or the query is finished, every
     * listed file not yet tried is in hand or failed, and the final blocking drain would list nothing new. */
    private boolean sp211RefsFinal(OneAheadPlanner.FileRef planTarget, List<OneAheadPlanner.FileRef> candidates,
            List<OneAheadPlanner.FilePlan> ordered, int headOi, List<EpisodeFeatures> refs) {
        if (refs.size() >= OneAheadPlanner.MAX_REFS) return true;
        if (!OneAheadTrigger.refsReady(candidates) || ordered == null) return false;
        java.util.Set<String> listed = new java.util.HashSet<>();
        for (int j = 0; j < ordered.size(); j++) {
            OneAheadPlanner.FilePlan p = ordered.get(j);
            if (p == null || p.ref == null) continue;
            listed.add(p.ref.episodeId);
            if (j >= headOi && !sp53RefsContainId(refs, p.ref.episodeId) && !isFailedProxyRef(p.ref)) return false;
        }
        if (OneAheadTrigger.isIncrementalRefs(candidates) && ordered.size() < OneAheadPlanner.MAX_REFS)
            for (OneAheadPlanner.FileRef c : new ArrayList<>(candidates))
                if (c != null && !c.finale && c.durationSec > 0 && !c.sameFile(planTarget)
                        && (c.episodeId == null || !listed.contains(c.episodeId))) return false;
        return true;
    }

    /** SP-211: the held opening of the last head detect over exactly these inputs (the SP-58 result) when
     * sp211Decide passes; else null and one hold line. Reads no byte; the memo look-up runs only after every
     * other rule passed (so not for an opening already behind the playhead). standIn: t is the stand-in, whose clock
     * is not the playhead's, so behind is left to the publish call, on the mapped range (review B1). */
    private Detector.Segment sp211HeldEarly(EpisodeFeatures t, List<EpisodeFeatures> refs, Detector.Segment lastHeadIntro,
            String pinnedEp, boolean pinCleared, Detector.PairMemo memo, OneAheadPlanner.FileRef planTarget,
            List<OneAheadPlanner.FileRef> candidates, List<OneAheadPlanner.FilePlan> ordered, int headOi,
            boolean standIn) {
        if (!playingEpisode || lastHeadIntro == null || t == null || t.head == null || refs == null) return null;
        long ph = standIn ? -1L : sp211PlayheadMs();
        Detector.Result hr = sp58Fingerprint(true, t, refs).equals(sp58LastFp) ? sp58LastRes : null;
        Detector.Segment intro = hr == null ? lastHeadIntro : introOf(hr);
        if (intro == null) return null;
        boolean borrowedIntro = false;
        for (OneAheadResult.Segment b : borrowed) if (b != null && "intro".equals(b.type)) borrowedIntro = true;
        boolean pinned = pinnedInHand(refs, pinnedEp) && !pinCleared;
        boolean allow = sp67cS1AllowPublish(intro, refs);
        boolean fin = sp211RefsFinal(planTarget, candidates, ordered, headOi, refs);
        String why = sp211Decide(intro, t.head.end(), refs.size(), pinned, allow, borrowedIntro, fin, 0.0, ph);
        if ("publish".equals(why) && hr == null) why = "no-cache";
        if ("publish".equals(why)) why = sp211Decide(intro, t.head.end(), refs.size(), pinned, allow, borrowedIntro, fin,
                sp211HeadDupRatio(t, refs, memo, detectors.create(false)), ph);
        if ("publish".equals(why)) return intro;
        safeLog(sp211Line(intro, "hold", why, ph < 0 ? Double.NaN : intro.start - ph / 1000.0));
        return null;
    }

    /** SP-206: shared early-publish gate for both the main heads loops and post-recovery re-detects. */
    private Sp206EarlyGate sp206DecideEarly(Detector.Segment intro, EpisodeFeatures feat,
            List<EpisodeFeatures> refs, List<OneAheadPlanner.FilePlan> headPlans,
            String pinnedEp, boolean sp77aPinCleared, Detector.PairMemo pairMemo,
            OneAheadPlanner.FileRef targetRef, List<ByteBudget> fileBudgets,
            ByteBudget dayBudget, List<String> pins, String day,
            double headWinEnd, long eh0, boolean allowSp47,
            Detector.Segment lastHeadIntro, Detector.Segment prevSeenIntro) {
        String span = String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
        boolean tight = tightIntro(intro);
        Detector.Segment prevIntro = prevSeenIntro;
        Detector.Segment lastHeadPrev = prevIntro;
        boolean inner = !tight && innerIntro(intro, prevIntro);
        // SP-53b: shrink divert instead of a read-limited overlap.
        Sp53Divert sp53dv = null;
        if ((tight || inner) && !touchesHeadEnd(intro, headWinEnd)
                && sp67cS1AllowPublish(intro, refs)
                && pinnedInHand(refs, pinnedEp)
                && sp77aClearedOk(sp77aPinCleared, refs, intro, tight, inner))
            sp53dv = sp53DivertRecheck(feat, refs, headPlans, intro, headWinEnd,
                    pinnedEp, prevIntro, pairMemo, targetRef,
                    fileBudgets, dayBudget, sp53JobBudget(dayBudget), pins, day);
        if (sp53dv != null && sp53dv.diverted && sp53dv.span == null) {
            sp53LogHold(intro, refs.size(), eh0);
            return new Sp206EarlyGate(intro, span, inner, false, false, false, lastHeadIntro, lastHeadPrev, prevSeenIntro);
        }
        if (sp53dv != null && sp53dv.diverted) {
            intro = sp53dv.span;
            lastHeadIntro = intro;
            span = String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
            tight = tightIntro(intro);
            inner = !tight && innerIntro(intro, prevIntro);
        }
        // SP-67c S1: recompute single publish gate AFTER sp53DivertRecheck.
        boolean sp67cS1Allow = sp67cS1AllowPublish(intro, refs);
        if (sp67cS1Allow) prevSeenIntro = intro;
        if ((tight || inner) && !touchesHeadEnd(intro, headWinEnd) && sp67cS1Allow) {
            if (!pinnedInHand(refs, pinnedEp)
                    || !sp77aClearedOk(sp77aPinCleared, refs, intro, tight, inner)) {
                // Qualifies on stored heads alone, but the premiere vote is missing:
                // hold (never stored) and keep fetching it instead of publishing.
                safeLog("detect-early intro=" + span + " ms=" + (System.currentTimeMillis() - eh0)
                        + " refs=" + refs.size() + " held=pinned");
                return new Sp206EarlyGate(intro, span, inner, sp67cS1Allow, false, false, lastHeadIntro, lastHeadPrev, prevSeenIntro);
            }
            return new Sp206EarlyGate(intro, span, inner, sp67cS1Allow, true, false, lastHeadIntro, lastHeadPrev, prevSeenIntro);
        }
        if (tight || inner) {
            return new Sp206EarlyGate(intro, span, inner, sp67cS1Allow, false, true, lastHeadIntro, lastHeadPrev, prevSeenIntro);
        }
        if (allowSp47) {
            // SP-47: publish an in-doubt (loose agreement) span early when P1 holds,
            // exactly like a normal early publish; a span that fails P1 stays held.
            // The touches-end, pinned, and single prefix publish gates all apply.
            // SP-77a fix 1: a cleared pin blocks the loose publish.
            boolean sp47Publish = !sp77aPinCleared && sp47Decide(intro, headWinEnd, pinnedInHand(refs, pinnedEp), refs.size(),
                    prevIntro) && sp67cS1Allow;
            safeLog(sp47LooseLine(intro, sp47Publish));
            if (sp47Publish) {
                return new Sp206EarlyGate(intro, span, inner, sp67cS1Allow, true, false, lastHeadIntro, lastHeadPrev, prevSeenIntro);
            }
        }
        // In doubt (loose agreement, or a duplicate the tail clause would drop):
        // logged only, never stored — more references may still tighten it.
        safeLog("detect-early intro=" + span + " ms=" + (System.currentTimeMillis() - eh0)
                + " refs=" + refs.size() + " held=button-only");
        return new Sp206EarlyGate(intro, span, inner, sp67cS1Allow, false, false, lastHeadIntro, lastHeadPrev, prevSeenIntro);
    }

    private volatile int sp201LiveEarSeededRefs;
    private volatile double sp201LiveEarSeededEnd;
    private volatile int sp201LiveEarTriedTier;
    private volatile double sp201LiveEarTriedEnd;
    private volatile long sp201SeedGen;
    private final java.util.concurrent.atomic.AtomicBoolean sp201SeedRunning =
            new java.util.concurrent.atomic.AtomicBoolean(false);

    private void sp201ResetLiveEarSeed() {
        sp201SeedGen++;
        sp201LiveEarSeededRefs = 0;
        sp201LiveEarSeededEnd = 0.0;
        sp201LiveEarTriedTier = 0;
        sp201LiveEarTriedEnd = 0.0;
    }

    private void sp201SeedLiveEar(OneAheadPlanner.FileRef target, List<EpisodeFeatures> refs) {
        if (!playingEpisode || storeDir == null || target == null
                || target.videoId == null || target.videoId.isEmpty()
                || refs == null || refs.size() < 2) return;
        if (sp54bCancelled() || cancelSeen || (guard != null && guard.isCancelled())
                || !HeapGate.fits(HeapGate.DETECT_BYTES)) return;
        final List<EpisodeFeatures> fullList = new ArrayList<>(refs.size());
        double maxEnd = 0.0;
        for (EpisodeFeatures r : refs) {
            if (r != null && r.head != null && !sp67cS1IsShortHead(r)) {
                fullList.add(r);
                if (r.head.end() > maxEnd) maxEnd = r.head.end();
            }
        }
        final int tier = fullList.size() >= 3 ? 3 : (fullList.size() >= 2 ? 2 : 0);
        if (tier == 0) return;
        if (tier <= sp201LiveEarSeededRefs && maxEnd <= sp201LiveEarSeededEnd + 0.5) return;
        if (tier == sp201LiveEarTriedTier && maxEnd <= sp201LiveEarTriedEnd + 0.5) return;
        String viewerLang = effectiveWant(target);
        final String seedLang = (viewerLang != null && !viewerLang.isEmpty()) ? viewerLang : runLang;
        final File featDir = new File(storeDir, "features");
        final String vid = target.videoId;
        final double snapMaxEnd = maxEnd;
        final long myGen = sp201SeedGen;
        if (!sp201SeedRunning.compareAndSet(false, true)) return;
        try {
            Thread t = new Thread(() -> {
                try {
                    if (myGen != sp201SeedGen || sp54bCancelled() || cancelSeen
                            || (guard != null && guard.isCancelled())) return;
                    int slot = app.tikkamasalla.stremio.liveear.LiveEarMatch.seedFromInMemoryHeads(
                            featDir, vid, seedLang, fullList);
                    if (myGen == sp201SeedGen) {
                        if (slot >= 0) {
                            sp201LiveEarSeededRefs = tier;
                            sp201LiveEarSeededEnd = snapMaxEnd;
                        } else {
                            sp201LiveEarTriedTier = tier;
                            sp201LiveEarTriedEnd = snapMaxEnd;
                        }
                    }
                } finally {
                    sp201SeedRunning.set(false);
                }
            }, "sp201-seed-live-ear");
            t.setPriority(Thread.MIN_PRIORITY);
            t.setDaemon(true);
            t.start();
        } catch (Throwable failedStart) {
            sp201SeedRunning.set(false);
        }
    }

    private int sp201RemainingViable(List<OneAheadPlanner.FilePlan> ordered, int fromIdx,
                                     List<EpisodeFeatures> refs) {
        if (ordered == null || fromIdx >= ordered.size()) return 0;
        java.util.Set<String> rem = new java.util.HashSet<>();
        for (int remOi = Math.max(0, fromIdx); remOi < ordered.size(); remOi++) {
            OneAheadPlanner.FilePlan remFp = ordered.get(remOi);
            if (remFp == null || remFp.ref == null || remFp.ref.episodeId == null) continue;
            if (sp53RefsContainId(refs, remFp.ref.episodeId) || isFailedProxyRef(remFp.ref)) continue;
            rem.add(remFp.ref.episodeId);
        }
        return rem.size();
    }

    private int sp201ViableDirectRefEpisodes(List<OneAheadPlanner.FileRef> cands, OneAheadPlanner.FileRef target) {
        if (cands == null || cands.isEmpty()) return 0;
        java.util.Set<String> eps = new java.util.HashSet<>();
        for (OneAheadPlanner.FileRef c : cands) {
            if (c == null || c.finale || !(c.durationSec > 0) || c.sameFile(target) || isFailedProxyRef(c)) continue;
            if (c.episodeId != null && !c.episodeId.isEmpty()) eps.add(c.episodeId);
        }
        return eps.size();
    }

    private List<OneAheadPlanner.FileRef> sp201FilterFailedProxyCands(List<OneAheadPlanner.FileRef> cands) {
        if (cands == null || failedProxyRefs.isEmpty()) return cands;
        List<OneAheadPlanner.FileRef> out = new ArrayList<>(cands.size());
        for (OneAheadPlanner.FileRef c : cands) {
            if (c != null && !isFailedProxyRef(c)) out.add(c);
        }
        return out;
    }

    private void recordFailedProxyRef(OneAheadPlanner.FileRef ref) {
        if (ref == null) return;
        failedProxyRefs.add(keyFor(ref));
        if (lastNoTrackWant == null) {
            failedProxyRefs.add(OneAheadStores.key(ref.episodeId, ref.fileSize, ref.headHash));
        }
        if (ref.episodeId != null) {
            OneAheadSmallRef.Entry se = smallRefs.get(ref.episodeId);
            if (se != null && se.resolved != null && se.resolved.ref != null && se.resolved.ref != ref) {
                OneAheadPlanner.FileRef rr = se.resolved.ref;
                failedProxyRefs.add(keyFor(rr));
                if (lastNoTrackWant == null) {
                    failedProxyRefs.add(OneAheadStores.key(rr.episodeId, rr.fileSize, rr.headHash));
                }
            }
        }
    }

    /** Package-visible for self-tests: last sp41w overlap-head log line emitted this run. */
    String lastOverlapHeadLog;

    /**
     * SP-41x: where the listener leaves the playing file's own sound, already decoded by the
     * player, as small files (see {@link Sp41xHeard}). Null switches the reuse off.
     */
    private File sp41xDir;
    /** SP-41x: line-up windows of this run taken from heard sound, and read from the network. */
    int sp41xHeardWindows, sp41xNetWindows;
    /** SP-41x: every window line of this run, in order (tests read them). */
    final List<String> sp41xLines = java.util.Collections.synchronizedList(new ArrayList<String>());
    /** Sets the folder the heard-sound files are read from (null: always read the network). */
    public void setSp41xHeardDir(File dir) { sp41xDir = dir; }

    /** SP-41w: classifies a null return from obtainProxyHead without duplicating failure handling. */
    private String classifyProxyReadFailure() {
        if (lastRefFailure != null && lastRefFailure.startsWith("DURATION_GATE")) {
            lastRefFailure = "none";
            DemuxFeatureFetcher.GateInfo gi = fetcher instanceof DemuxFeatureFetcher
                    ? ((DemuxFeatureFetcher) fetcher).takeGate() : null;
            startRunLang(gi == null ? "" : gi.language, gi == null ? 0 : gi.rule);
            return "duration-gate";
        }
        String whyN;
        if (lastNoTrackWant != null) {
            whyN = "no-lang-track";
        } else {
            String fail = lastRefFailure;
            if (fail == null || fail.isEmpty() || "none".equals(fail)) {
                whyN = "no-proxy-features";
            } else {
                int sep = fail.indexOf("://");
                if (sep >= 0) {
                    int colon = fail.indexOf(':');
                    fail = colon > 0 && colon < sep ? fail.substring(0, colon) : "redacted";
                }
                whyN = "no-proxy-features:" + fail;
            }
        }
        lastRefFailure = "none";
        lastProxyCandidateReason = whyN;
        return whyN;
    }

    /** SP-41w: reads the playing target's first head window immediately while AsyncRefs runs in parallel,
     * stashing it in fastHead so obtainPlayingTargetHead reuses it with zero duplicate bytes. */
    private long preReadPlayingTargetHead(OneAheadPlanner.FileRef target, double fastSeasonMax,
                                          OneAheadPlanner.Usage usage, String day) {
        double sm = !Double.isNaN(fastSeasonMax) ? fastSeasonMax
                : seasonStoredMaxEndOrErr(target, target.language == null ? "" : target.language);
        double win = OneAheadPlanner.seasonFirstHeadSec(target.durationSec, sm == -2.0 ? -1 : sm);
        OneAheadPlanner.FilePlan hp = OneAheadPlanner.seasonHeadPlan(
                OneAheadPlanner.price(target, OneAheadPlanner.Mode.FULL), win);
        ByteBudget ovDay = new ByteBudget(OneAheadPlanner.DAY_CAP, usage.bytesToday, null);
        List<ByteBudget> ovBudgets = new ArrayList<>();
        List<String> ovPins = new ArrayList<>();
        long t0 = System.currentTimeMillis();
        long expMs = playingIntroExpMs(win, sm);
        playingHeadsPhase = true;
        if (expMs >= 0) setIntroSearch(true, expMs, "target-head");
        EpisodeFeatures feat;
        boolean preFromLiveHead = false;
        try {
            feat = sp308ObtainWithLiveHead(hp, win, ovBudgets, ovDay, ovPins);
            if (feat != null) {
                preFromLiveHead = true;
            } else if (!cancelSeen) {
                feat = obtain(hp, newFileBudget(ovDay, ovBudgets), ovPins);
            }
        } finally {
            playingHeadsPhase = false;
            if (expMs >= 0) setIntroSearch(false, -1L);
            for (String k : ovPins) features.unpin(k);
        }
        long usedBytes = used(ovBudgets);
        if (usedBytes > 0) {
            attempts.addBytes(day, usedBytes);
            usage.bytesToday = attempts.bytesToday(day);
        }
        if (feat != null && feat.head != null) {
            fastHead = feat;
            fastHeadFromLiveHead = preFromLiveHead;
            fastHeadWant = wantFor(target);
            fastHeadChannels = target.channels();
        }
        lastOverlapHeadLog = "sp41w overlap-head src=target ms=" + (System.currentTimeMillis() - t0)
                + " bytes=" + usedBytes + " ok=" + (feat != null && feat.head != null);
        safeLog(lastOverlapHeadLog);
        return usedBytes;
    }

    /** SP-41w: drains newly arrived incremental references from AsyncRefs into {@code ordered} up to MAX_REFS. */
    private void drainIncrementalRefs(OneAheadPlanner.FileRef planTarget, List<OneAheadPlanner.FileRef> candidates,
                                      List<OneAheadPlanner.FilePlan> ordered, boolean blocking) {
        if (!OneAheadTrigger.isIncrementalRefs(candidates) || ordered == null
                || ordered.size() >= OneAheadPlanner.MAX_REFS) return;
        List<OneAheadPlanner.FileRef> cur = blocking
                ? new ArrayList<>(candidates) : OneAheadTrigger.pollReadyRefs(candidates);
        if (cur == null || cur.isEmpty()) return;
        java.util.Set<String> seenEps = new java.util.HashSet<>();
        for (OneAheadPlanner.FilePlan fp : ordered) {
            if (fp != null && fp.ref != null && fp.ref.episodeId != null) seenEps.add(fp.ref.episodeId);
        }
        for (OneAheadPlanner.FileRef c : cur) {
            if (ordered.size() >= OneAheadPlanner.MAX_REFS) break;
            if (c == null || c.finale || c.durationSec <= 0 || c.sameFile(planTarget)) continue;
            if (c.episodeId != null && !seenEps.add(c.episodeId)) continue;
            OneAheadPlanner.FilePlan rp = c.cached
                    ? new OneAheadPlanner.FilePlan(c, OneAheadPlanner.Mode.FULL,
                            OneAheadPlanner.slices(c.durationSec, OneAheadPlanner.Mode.FULL), 0, 0)
                    : OneAheadPlanner.price(c, OneAheadPlanner.Mode.FULL);
            if (!c.cached && rp.estimatedBytes > OneAheadPlanner.FILE_CAP) continue;
            ordered.add(rp);
        }
    }

    /** Same head alignment nominal as {@link OneAheadProxy#nominals} (head track only, before tail read). */
    private static double proxyHeadNominal(Track head) {
        if (head == null) return -1;
        double headLen = head.n / (double) Track.SR;
        if (headLen < OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S) return -1;
        double nom = head.offset + OneAheadProxy.HEAD_FRAC * headLen;
        nom = Math.max(head.offset + OneAheadProxy.SEARCH_S,
                Math.min(nom, head.end() - OneAheadProxy.WIN_S - OneAheadProxy.SEARCH_S));
        if (windowRms(OneAheadProxy.slice(head, nom, OneAheadProxy.WIN_S)) > OneAheadProxy.RMS_FLOOR) return nom;
        for (double d : new double[]{-10, 10, -20, 20}) {
            double cand = nom + d;
            if (cand < head.offset + OneAheadProxy.SEARCH_S
                    || cand + OneAheadProxy.WIN_S + OneAheadProxy.SEARCH_S > head.end()) continue;
            if (windowRms(OneAheadProxy.slice(head, cand, OneAheadProxy.WIN_S)) > OneAheadProxy.RMS_FLOOR) return cand;
        }
        return nom;
    }

    /** SP-164: the moved place of this run's early head lock (NaN: not moved); lets the full step reuse that lock. */
    private volatile double sp164Nom = Double.NaN;

    /** SP-164: kill switch (the test runs the same job with it off as today's baseline). */
    static volatile boolean SP164_ENABLED = true;
    /** SP-164: no line-up window starts before this (clear of logos and of a lead-in of another length). */
    static final double SP164_MIN_START_SEC = 40.0;
    /** SP-304: earliest heard line-up window allowed ONLY when fully inside the detected intro (+2 s cushion). */
    static final double SP304_INTRO_MIN_START_SEC = 20.0;
    /** SP-164: step between the places tried, going back from the usual one (the listener's files are 10 s long). */
    static final double SP164_STEP_SEC = 10.0;

    /**
     * SP-164: where the early head line-up window sits. The usual place (35 % of the head) when the player has
     * decoded it or when nothing earlier qualifies; else the latest earlier place, in SP164_STEP_SEC steps, that
     * starts at or after SP164_MIN_START_SEC, fits the search margins, carries sound in the stand-in and was
     * heard whole. Looks at the listener's files only (no network, no counter, one log line when it moves).
     * The lock that follows is the same code on the same kind of sound. Never throws.
     */
    /** SP-164: the first earlier place tried: the largest multiple of the step below the usual place, so every
     * window ends on the edge of a 10 s heard file (the usual place, 84 s, ends 4 s into one). Pure. */
    static double sp164FirstCand(double nom) {
        return Math.floor((nom - 1e-6) / SP164_STEP_SEC) * SP164_STEP_SEC;
    }

    private double sp164HeardNominal(OneAheadPlanner.FileRef target, Track head, double nom, Detector.Segment intro) {
        sp164Nom = Double.NaN; // review 12-03: a second stand-in that does not move must not keep the first one's place
        if (!SP164_ENABLED || !playingEpisode || sp41xDir == null || target == null || head == null) return nom;
        try {
            Sp41xHeard.Read r0 = Sp41xHeard.window(sp41xDir, target.videoId, target.urlHash, target.durationSec, nom,
                    OneAheadProxy.WIN_S);
            // heard, or missing for a reason that holds for the whole stream: the earlier places cannot differ
            if (r0.pcm != null || "no-info".equals(r0.why) || "other-length".equals(r0.why)) return nom;
            for (double cand = sp164FirstCand(nom); cand >= SP164_MIN_START_SEC; cand -= SP164_STEP_SEC) {
                if (cand < head.offset + OneAheadProxy.SEARCH_S) break;
                if (windowRms(OneAheadProxy.slice(head, cand, OneAheadProxy.WIN_S)) <= OneAheadProxy.RMS_FLOOR) continue;
                if (Sp41xHeard.window(sp41xDir, target.videoId, target.urlHash, target.durationSec, cand,
                        OneAheadProxy.WIN_S).pcm == null) continue;
                String line = String.format(java.util.Locale.US, "sp164 line-up window from=%.1f to=%.1f why=heard", nom, cand);
                sp41xLines.add(line);
                safeLog(line);
                sp164Nom = cand;
                return cand;
            }
            // SP-304: when faster detection finishes before live-ear reaches 60 s, allow 30..50 s or 20..40 s
            // ONLY when the whole 20 s window sits inside the detected intro (+2 s cushion on both edges),
            // staying clear of studio logos / cold-open lead-ins outside the intro.
            if (intro != null && Double.isFinite(intro.start) && Double.isFinite(intro.end)) {
                double firstInside = Math.min(sp164FirstCand(nom), SP164_MIN_START_SEC - SP164_STEP_SEC);
                for (double cand = firstInside; cand >= SP304_INTRO_MIN_START_SEC; cand -= SP164_STEP_SEC) {
                    if (cand < head.offset + OneAheadProxy.SEARCH_S) break;
                    if (cand < intro.start + 2.0 || cand + OneAheadProxy.WIN_S > intro.end - 2.0) continue;
                    if (windowRms(OneAheadProxy.slice(head, cand, OneAheadProxy.WIN_S)) <= OneAheadProxy.RMS_FLOOR) continue;
                    if (Sp41xHeard.window(sp41xDir, target.videoId, target.urlHash, target.durationSec, cand,
                            OneAheadProxy.WIN_S).pcm == null) continue;
                    String line = String.format(java.util.Locale.US, "sp164 line-up window from=%.1f to=%.1f why=heard", nom, cand);
                    sp41xLines.add(line);
                    safeLog(line);
                    sp164Nom = cand;
                    return cand;
                }
            }
        } catch (Throwable ignored) {
            // the usual place, as before
        }
        return nom;
    }

    private static double windowRms(float[] x) {
        if (x == null || x.length == 0) return 0;
        double s = 0;
        for (float v : x) s += (double) v * v;
        return Math.sqrt(s / x.length);
    }

    /**
     * SP-50: the two-window intro-only path needs a corroborated capped gap: the header's stated
     * duration and the measured duration must both land over 3 s and within the cap. Rows with an
     * unknown listed duration keep today's 3 s gate (a long measurement alone may be a different
     * cut). Pure; package-visible for the self test.
     */
    static boolean sp50Capped(double listedDurSec, double measuredDurSec, double targetDurSec) {
        return OneAheadProxy.isCappedGap(listedDurSec, targetDurSec)
                && OneAheadProxy.isCappedGap(measuredDurSec, targetDurSec);
    }

    /**
     * Maps a heads-only proxy intro onto the target's clock via the same head alignment window
     * the final proxy step reuses, then stores and delivers it through the early-intro path.
     * Returns true when published; false when mapping refused (nothing stored, pass continues).
     * SP-50: a corroborated capped gap (listedDurSec) uses the two clamped intro-anchored
     * windows with a constant shift and publishes INTRO only; every other copy keeps today's
     * single head-window path.
     */
    private boolean publishProxyEarly(OneAheadPlanner.FileRef target, EpisodeFeatures pFeat,
                                      Detector.Segment intro, double tDur, int refCount, long eh0, boolean inner,
                                      List<ByteBudget> fileBudgets, ByteBudget dayBudget, String day,
                                      OneAheadProxy.Lock[] lockOut, double[] nomOut, Detector.Segment[] publishedOut,
                                      double listedDurSec) {
        return publishProxyEarly(target, pFeat, intro, tDur, refCount, eh0, inner, fileBudgets, dayBudget, day,
                lockOut, nomOut, publishedOut, listedDurSec, null, null);
    }

    /** storeGate (SP-211; null for every other caller): asked with the mapped range right before the store; false
     * refuses (nothing stored). With a gate, a store that stored nothing returns false (no publish, no out value).
     * tail (SP-211 D3; null keeps the head-only map): the map needs the final's own agreement, decide(h, t). */
    private boolean publishProxyEarly(OneAheadPlanner.FileRef target, EpisodeFeatures pFeat,
                                      Detector.Segment intro, double tDur, int refCount, long eh0, boolean inner,
                                      List<ByteBudget> fileBudgets, ByteBudget dayBudget, String day,
                                      OneAheadProxy.Lock[] lockOut, double[] nomOut, Detector.Segment[] publishedOut,
                                      double listedDurSec, java.util.function.Predicate<Detector.Segment> storeGate,
                                      Sp211Tail tail) {
        if (windows == null || pFeat == null || pFeat.head == null || intro == null) return false;
        // SP-50 CFX: fail closed when the listing promises a capped gap but nothing measured it.
        if (OneAheadProxy.isCappedGap(listedDurSec, target.durationSec) && !(pFeat.duration > 0)) return false;
        boolean capped = sp50Capped(listedDurSec, pFeat.duration, target.durationSec);
        double measuredDiff = (pFeat.duration > 0 && tDur > 0) ? Math.abs(pFeat.duration - tDur) : 0;
        if (measuredDiff > OneAheadProxy.DURATION_GATE_S && !capped) return false;
        if (capped) {
            return publishProxyEarlyCapped(target, pFeat, intro, tDur, refCount, eh0, inner,
                    fileBudgets, dayBudget, day, lockOut, nomOut, publishedOut, storeGate);
        }
        double headNom = proxyHeadNominal(pFeat.head);
        if (headNom < 0) return false;
        headNom = sp164HeardNominal(target, pFeat.head, headNom, intro); // SP-164 / SP-304: sound already decoded first
        // SP-41w: keep intro-search armed for the 20 s playing-file align read while buffer is healthy.
        boolean armAlign = playingEpisode && playingHeadsPhase && !earlyStoredThisRun && !fastEarlyDelivered;
        if (armAlign) {
            double sm = seasonStoredMaxEndOrErr(target, target.language == null ? "" : target.language);
            long alignExpMs = playingIntroExpMs(pFeat.head.end(), sm);
            setIntroSearch(true, alignExpMs, "align-20s");
        }
        float[] tHead;
        int heard0 = sp41xHeardWindows;
        try {
            PlaybackGuard winGuard = (playingHeadsPhase && introGuard != null) ? introGuard : guard;
            tHead = fetchTargetWindow(target, headNom, OneAheadProxy.WIN_S,
                    newFileBudget(dayBudget, fileBudgets), winGuard);
            logBytes(day, fileBudgets);
        } catch (DemuxException e) {
            logBytes(day, fileBudgets);
            if (e.kind == DemuxException.Kind.CANCELLED) cancelSeen = true;
            return false;
        } finally {
            if (armAlign) setIntroSearch(false, -1L);
        }
        if (tHead == null) return false;
        float[] pSearchHead = OneAheadProxy.slice(pFeat.head, headNom - OneAheadProxy.SEARCH_S,
                OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S);
        OneAheadProxy.Lock h = OneAheadProxy.alignOne(new Correlator(), tHead, headNom,
                pSearchHead, headNom - OneAheadProxy.SEARCH_S);
        if ((h == null || !h.ok) && sp41xHeardWindows > heard0) { // SP-113: a failed heard lock is no verdict
            double[] rn = {headNom};
            OneAheadProxy.Lock r = sp113Retry(target, pFeat, intro, dayBudget, fileBudgets,
                    (playingHeadsPhase && introGuard != null) ? introGuard : guard, armAlign, rn);
            if (r != null) { h = r; headNom = rn[0]; tHead = sp113Win; }
        }
        lockOut[0] = h;
        nomOut[0] = headNom;
        sp331bEarlyWin = tHead; // SP-331b: a final map that reuses this lock compares this window, no new read
        if (h == null || !h.ok) return false;
        double anchor = headNom + OneAheadProxy.WIN_S / 2;
        OneAheadProxy.Align a;
        if (tail == null) a = OneAheadProxy.decide(h, h, anchor, anchor);
        else { // the final reuses this head lock only at these places (reuseHead), then needs decide(h, t)
            boolean reuse = Math.abs(tail.headNom - headNom) < 1e-6 || Math.abs(sp113Nom - headNom) < 1e-6
                    || Math.abs(sp164Nom - headNom) < 1e-6;
            a = reuse ? OneAheadProxy.decide(h, tail.lock, anchor, tail.tailNom + OneAheadProxy.WIN_S / 2) : null;
            tail.refused = a == null;
        }
        if (a == null) return false;
        double ms = OneAheadProxy.map(intro.start, a, tDur);
        double me = OneAheadProxy.map(intro.end, a, tDur);
        if (me <= ms) return false;
        if (!sp331bInside(target, pFeat, intro.start, intro.end, a, new double[]{headNom}, new float[][]{tHead}, fileBudgets, dayBudget, (playingHeadsPhase && introGuard != null) ? introGuard : guard)) return false;
        Detector.Segment mapped = new Detector.Segment();
        mapped.type = "intro";
        mapped.start = ms;
        mapped.end = me;
        mapped.refCount = intro.refCount;
        mapped.confidence = intro.confidence;
        mapped.spreadStart = intro.spreadStart;
        mapped.spreadEnd = intro.spreadEnd;
        mapped.gates.addAll(intro.gates);
        if (storeGate != null && !storeGate.test(mapped)) return false;
        EpisodeFeatures storeFeat = new EpisodeFeatures(target.episodeId, target.fileSize, target.headHash,
                pFeat.language, tDur, pFeat.audioEnd, target.finale, pFeat.head, pFeat.tail, pFeat.langRule);
        storeEarlyIntro(target, storeFeat, mapped);
        if (lastEarlyStored) proxyEarlyStoredThisRun = true;
        else if (storeGate != null) return false;
        if (publishedOut != null && publishedOut.length > 0) publishedOut[0] = mapped;
        String line = detectEarlyLine(mapped, System.currentTimeMillis() - eh0, refCount, inner);
        lastEarlyPublishLog = line;
        safeLog(line);
        if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
        sp170AfterPublish(target, intro); // SP-170: measurement only, after the player was told
        return true;
    }

    /**
     * SP-50 early publish for a corroborated capped copy: two clamped intro-anchored windows
     * (W1 over the intro start, W2 past the intro end) must both fit without padding and align
     * at one constant shift; the intro is published, credits never are. Both alignment reads go
     * through the same window path and per-job budgets as today's single read (binding guard 5).
     * Returns true when published; false when refused (nothing stored, pass continues).
     */
    /** SP-171: kill switch (the test runs the same job with it off: main's order). */
    static volatile boolean SP171_ENABLED = true;
    /** SP-171: why this stand-in's another-cut early mapping was refused on geometry alone ("windows", "search"), else null. */
    private volatile String sp171Geom;
    /** SP-171 (review): the head's end when that refusal was made. */
    private volatile double sp171GeomHeadEnd = Double.NaN;

    /** SP-171 (review, pure): a geometry refusal made on a shorter head does not stand for a longer one. */
    static String sp171GeomNow(String geom, double headEndNow, double headEndAtRefusal) {
        if (geom == null) return null;
        return !Double.isNaN(headEndAtRefusal) && headEndNow > headEndAtRefusal + 1e-6 ? null : geom;
    }
    /** SP-171: the line logged for a stand-in dropped before the tails in this run (tests). */
    volatile String sp171LineForTest;

    /** SP-171: the head line-up place the full step will use (the head part of OneAheadProxy.nominals); NaN when
     * the head is too short for one. Pure. */
    static double sp171HeadNom(Track head) {
        if (head == null) return Double.NaN;
        double headLen = head.n / (double) Track.SR;
        if (headLen < OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S) return Double.NaN;
        double nom = head.offset + OneAheadProxy.HEAD_FRAC * headLen;
        return Math.max(head.offset + OneAheadProxy.SEARCH_S, Math.min(nom, head.end() - OneAheadProxy.WIN_S - OneAheadProxy.SEARCH_S));
    }

    /**
     * SP-171: why the full step is already known to drop this stand-in, or null when it may still map.
     * Another-cut copy (capped): the early mapping was refused on geometry alone, which the full step computes
     * the same way from the same span. Same-length copy: an early head lock exists, failed, and sits at the place
     * the full step reuses (the usual place of this head, or the song-start retry's place). Pure.
     */
    static String sp171DoomedWhy(boolean capped, String cappedGeom, boolean hasLock, boolean lockOk,
                                 double earlyNom, double headNom, double songNom) {
        if (capped) return cappedGeom;
        if (!hasLock || lockOk) return null;
        return Math.abs(headNom - earlyNom) < 1e-6 || Math.abs(songNom - earlyNom) < 1e-6 ? "head-lock" : null;
    }

    private boolean publishProxyEarlyCapped(OneAheadPlanner.FileRef target, EpisodeFeatures pFeat,
                                            Detector.Segment intro, double tDur, int refCount, long eh0,
                                            boolean inner, List<ByteBudget> fileBudgets, ByteBudget dayBudget,
                                            String day, OneAheadProxy.Lock[] lockOut, double[] nomOut,
                                            Detector.Segment[] publishedOut,
                                            java.util.function.Predicate<Detector.Segment> storeGate) {
        double[] wins = OneAheadProxy.introWindows(intro.start, intro.end);
        if (wins == null) return false;
        double w1 = wins[0], w2 = wins[1];
        double headEnd = pFeat.head.end();
        double durDiff = Math.abs(pFeat.duration - tDur);
        sp171Geom = null; sp171GeomHeadEnd = Double.NaN; // (review) each early attempt decides afresh
        boolean f1 = w1 >= 0, f2 = OneAheadProxy.sp50WindowsFit(w1, w2, headEnd);
        if (!f1 || !f2) {
            safeLog(OneAheadProxy.sp50Line(durDiff, f1, f2, Double.NaN, "refuse:windows"));
            sp171Geom = "windows"; sp171GeomHeadEnd = headEnd;
            return false;
        }
        // SP-171: geometry alone decides this; it was checked only after both windows had been fetched
        if (SP171_ENABLED && (!OneAheadProxy.sp50SearchFit(w1, pFeat.head) || !OneAheadProxy.sp50SearchFit(w2, pFeat.head))) {
            safeLog(OneAheadProxy.sp50Line(durDiff, false, false, Double.NaN, "refuse:search"));
            sp171Geom = "search"; sp171GeomHeadEnd = headEnd;
            return false;
        }
        // SP-41w: keep intro-search armed for the playing-file align reads while buffer is healthy.
        boolean armAlign = playingEpisode && playingHeadsPhase && !earlyStoredThisRun && !fastEarlyDelivered;
        if (armAlign) {
            double sm = seasonStoredMaxEndOrErr(target, target.language == null ? "" : target.language);
            long alignExpMs = playingIntroExpMs(pFeat.head.end(), sm);
            setIntroSearch(true, alignExpMs, "align-20s");
        }
        OneAheadProxy.Lock h, t;
        float[] keepW1 = null, keepW2 = null; // SP-331b: what of the intro they hold is compared without a new read
        try {
            PlaybackGuard winGuard = (playingHeadsPhase && introGuard != null) ? introGuard : guard;
            float[] tW1, tW2;
            try {
                tW1 = fetchTargetWindow(target, w1, OneAheadProxy.WIN_S,
                        newFileBudget(dayBudget, fileBudgets), winGuard);
                tW2 = fetchTargetWindow(target, w2, OneAheadProxy.WIN_S,
                        newFileBudget(dayBudget, fileBudgets), winGuard);
                keepW1 = tW1;
                keepW2 = tW2;
                logBytes(day, fileBudgets);
            } catch (DemuxException e) {
                logBytes(day, fileBudgets);
                if (e.kind == DemuxException.Kind.CANCELLED) cancelSeen = true;
                return false;
            }
            if (tW1 == null || tW2 == null) return false;
            if (!OneAheadProxy.sp50SearchFit(w1, pFeat.head) || !OneAheadProxy.sp50SearchFit(w2, pFeat.head)) {
                safeLog(OneAheadProxy.sp50Line(durDiff, false, false, Double.NaN, "refuse:search"));
                return false;
            }
            float[] pSearch1 = OneAheadProxy.slice(pFeat.head, w1 - OneAheadProxy.SEARCH_S,
                    OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S);
            float[] pSearch2 = OneAheadProxy.slice(pFeat.head, w2 - OneAheadProxy.SEARCH_S,
                    OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S);
            Correlator corr = new Correlator();
            h = OneAheadProxy.alignOne(corr, tW1, w1, pSearch1, w1 - OneAheadProxy.SEARCH_S);
            t = OneAheadProxy.alignOne(corr, tW2, w2, pSearch2, w2 - OneAheadProxy.SEARCH_S);
        } finally {
            if (armAlign) setIntroSearch(false, -1L);
        }
        lockOut[0] = h;
        nomOut[0] = w1;
        OneAheadProxy.Align a = OneAheadProxy.sp50Decide(h, t, w1 + OneAheadProxy.WIN_S / 2,
                w2 + OneAheadProxy.WIN_S / 2);
        if (a == null) {
            safeLog(OneAheadProxy.sp50Line(durDiff, true, true, Double.NaN, "refuse:align"));
            return false;
        }
        double ms = OneAheadProxy.map(intro.start, a, tDur);
        double me = OneAheadProxy.map(intro.end, a, tDur);
        if (me <= ms) {
            safeLog(OneAheadProxy.sp50Line(durDiff, true, true, a.shift, "refuse:empty"));
            return false;
        }
        if (!sp331bInside(target, pFeat, intro.start, intro.end, a, new double[]{w1, w2}, new float[][]{keepW1, keepW2}, fileBudgets, dayBudget, (playingHeadsPhase && introGuard != null) ? introGuard : guard)) return false;
        Detector.Segment mapped = new Detector.Segment();
        mapped.type = "intro";
        mapped.start = ms;
        mapped.end = me;
        mapped.refCount = intro.refCount;
        mapped.confidence = intro.confidence;
        mapped.spreadStart = intro.spreadStart;
        mapped.spreadEnd = intro.spreadEnd;
        mapped.gates.addAll(intro.gates);
        if (storeGate != null && !storeGate.test(mapped)) return false;
        EpisodeFeatures storeFeat = new EpisodeFeatures(target.episodeId, target.fileSize, target.headHash,
                pFeat.language, tDur, pFeat.audioEnd, target.finale, pFeat.head, pFeat.tail, pFeat.langRule);
        storeEarlyIntro(target, storeFeat, mapped);
        if (lastEarlyStored) proxyEarlyStoredThisRun = true;
        else if (storeGate != null) return false;
        if (publishedOut != null && publishedOut.length > 0) publishedOut[0] = mapped;
        safeLog(OneAheadProxy.sp50Line(durDiff, true, true, a.shift, "use-intro-only"));
        String line2 = detectEarlyLine(mapped, System.currentTimeMillis() - eh0, refCount, inner);
        lastEarlyPublishLog = line2;
        safeLog(line2);
        if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
        sp170AfterPublish(target, intro); // SP-170: measurement only, after the player was told
        return true;
    }

    /**
     * SP-50 final map for a corroborated capped copy: the two clamped intro-anchored windows
     * (W1 over the intro start, W2 past the intro end) must both fit without padding and align
     * at one constant shift; only INTRO segments are mapped (credits keep the 3 s rule). Both
     * alignment reads go through the same window path and per-job budgets as today's reads
     * (binding guard 5). Returns the alignment, or null when refused (the caller falls back).
     */
    private OneAheadProxy.Align mapProxyCapped(OneAheadPlanner.FileRef target, EpisodeFeatures pFeat,
                                               Detector.Result found, List<EpisodeFeatures> refs,
                                               double tDur, OneAheadResult mapped,
                                               OneAheadProxy.Lock[] earlyLock, double[] earlyNom,
                                               ByteBudget dayBudget, List<ByteBudget> fileBudgets,
                                               String day, List<OneAheadPlanner.FileRef> proxyRows) {
        double durDiff = Math.abs(pFeat.duration - tDur);
        Detector.Segment fi = introOf(found);
        if (fi == null || windows == null) {
            if (windows == null) proxySkipLog("setting", proxyRows, target);
            safeLog(OneAheadProxy.sp50Line(durDiff, false, false, Double.NaN, "refuse:no-intro"));
            return null;
        }
        double[] wins = OneAheadProxy.introWindows(fi.start, fi.end);
        if (wins == null) {
            safeLog(OneAheadProxy.sp50Line(durDiff, false, false, Double.NaN, "refuse:no-intro"));
            return null;
        }
        double w1 = wins[0], w2 = wins[1];
        boolean f1 = w1 >= 0, f2 = OneAheadProxy.sp50WindowsFit(w1, w2, pFeat.head.end());
        if (!f1 || !f2) {
            safeLog(OneAheadProxy.sp50Line(durDiff, f1, f2, Double.NaN, "refuse:windows"));
            return null;
        }
        // SP-171: geometry alone decides this; it was checked only after both windows had been fetched
        if (SP171_ENABLED && (!OneAheadProxy.sp50SearchFit(w1, pFeat.head) || !OneAheadProxy.sp50SearchFit(w2, pFeat.head))) {
            safeLog(OneAheadProxy.sp50Line(durDiff, false, false, Double.NaN, "refuse:search"));
            return null;
        }
        boolean reuseHead = earlyLock[0] != null && Math.abs(earlyNom[0] - w1) < 1e-6;
        if (reuseHead && !earlyLock[0].ok) {
            safeLog(OneAheadProxy.sp50Line(durDiff, true, false, Double.NaN, "refuse:align"));
            return null;
        }
        float[] tW1 = null, tW2;
        try {
            if (!reuseHead) {
                tW1 = fetchTargetWindow(target, w1, OneAheadProxy.WIN_S,
                        newFileBudget(dayBudget, fileBudgets), guard);
                logBytes(day, fileBudgets);
            }
            tW2 = fetchTargetWindow(target, w2, OneAheadProxy.WIN_S,
                    newFileBudget(dayBudget, fileBudgets), guard);
            logBytes(day, fileBudgets);
        } catch (DemuxException e) {
            if (e.kind == DemuxException.Kind.CANCELLED) cancelSeen = true;
            safeLog(OneAheadProxy.sp50Line(durDiff, true, true, Double.NaN, "refuse:window-null"));
            return null;
        }
        if ((!reuseHead && tW1 == null) || tW2 == null) {
            safeLog(OneAheadProxy.sp50Line(durDiff, true, true, Double.NaN, "refuse:window-null"));
            return null;
        }
        if (!OneAheadProxy.sp50SearchFit(w1, pFeat.head) || !OneAheadProxy.sp50SearchFit(w2, pFeat.head)) {
            safeLog(OneAheadProxy.sp50Line(durDiff, false, false, Double.NaN, "refuse:search"));
            return null;
        }
        Correlator corr = new Correlator();
        OneAheadProxy.Lock h;
        if (reuseHead) {
            h = earlyLock[0];
        } else {
            float[] pSearch1 = OneAheadProxy.slice(pFeat.head, w1 - OneAheadProxy.SEARCH_S,
                    OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S);
            h = OneAheadProxy.alignOne(corr, tW1, w1, pSearch1, w1 - OneAheadProxy.SEARCH_S);
        }
        float[] pSearch2 = OneAheadProxy.slice(pFeat.head, w2 - OneAheadProxy.SEARCH_S,
                OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S);
        OneAheadProxy.Lock t = OneAheadProxy.alignOne(corr, tW2, w2, pSearch2, w2 - OneAheadProxy.SEARCH_S);
        OneAheadProxy.Align a = OneAheadProxy.sp50Decide(h, t, w1 + OneAheadProxy.WIN_S / 2,
                w2 + OneAheadProxy.WIN_S / 2);
        if (a == null) {
            safeLog(OneAheadProxy.sp50Line(durDiff, true, true, Double.NaN, "refuse:align"));
            return null;
        }
        for (Detector.Segment s : found.segments) {
            if (!OneAheadProxy.sp50KeepSegment(true, s)) continue;
            if ("intro".equals(s.type) && !sp67cS1AllowPublish(s.end, refs)) continue;
            double ms = OneAheadProxy.map(s.start, a, tDur), me = OneAheadProxy.map(s.end, a, tDur);
            if (me > ms && "intro".equals(s.type) && !sp331bInside(target, pFeat, s.start, s.end, a, new double[]{w1, w2},
                    new float[][]{tW1, tW2}, fileBudgets, dayBudget, guard)) {
                if (cancelSeen) return null;
                continue;
            }
            if (me > ms) mapped.segments.add(new OneAheadResult.Segment(s.type, ms, me,
                    s.gates.contains("eof_agree"), OneAheadResult.SOURCE));
        }
        safeLog(OneAheadProxy.sp50Line(durDiff, true, true, a.shift, "use-intro-only"));
        return a;
    }

    private boolean isFailedProxyRef(OneAheadPlanner.FileRef ref) {
        return ref != null && !failedProxyRefs.isEmpty() && (failedProxyRefs.contains(keyFor(ref))
                || failedProxyRefs.contains(OneAheadStores.key(ref.episodeId, ref.fileSize, ref.headHash)));
    }

    /** One line per refused copy: its size and the refusal word (header probe only). */
    private void proxyCandidateLog(OneAheadPlanner.FileRef proxy, String reason) {
        try {
            long sz = proxy == null ? 0 : proxy.fileSize;
            if (!proxyLoggedSizes.add(sz)) return;
            safeLog("proxy candidate size=" + sz
                    + " reason=" + reason);
        } catch (Throwable ignored) {
            // Logging only.
        }
    }

    /** Exactly one proxy line per run: the skip reason with the same-episode row and cached counts. */
    private void proxySkipLog(String reason, List<OneAheadPlanner.FileRef> rows, OneAheadPlanner.FileRef target) {
        try {
            int n = rows == null ? 0 : rows.size();
            int cached = 0;
            if (rows != null) {
                for (OneAheadPlanner.FileRef r : rows) {
                    if (r != null && r.cached && r.fileSize > 0) cached++;
                }
            }
            safeLog("proxy skip reason=" + reason + " rows=" + n + " cached=" + cached
                    + " target_gb=" + OneAheadProxy.targetGb(target));
        } catch (Throwable ignored) {
            // Logging only.
        }
    }

    /** Remembers the language that worked for the show (detector store, rule 2b). */
    private void rememberDetectorLang(String showId, OneAheadPlanner.FileRef target, String lang) {
        try {
            String norm = TrackChooser.normalize(lang);
            if (norm.isEmpty() || target == null) return;
            String show = app.tikkamasalla.stremio.introskip.TrackMemory.showKey(target.episodeId);
            if (show.isEmpty()) show = app.tikkamasalla.stremio.introskip.TrackMemory.showKey(showId);
            if (show.isEmpty()) show = showId == null ? "" : showId.trim();
            if (show.isEmpty()) return;
            detectorLangs.save(show, norm);
        } catch (Throwable ignored) {
            // Remembering is optional.
        }
    }

    /** A finished try blocks any retry today; a temporary failure leaves its one retry. */
    private void finishIfDone(String attemptKey, String day, Outcome o) {
        if (o == null || o.status != Status.NO_TIMES) return;
        if ("no-segments".equals(o.reason)) { attempts.markDone(attemptKey, day); return; }
        if (!isTemporary(o.reason)) attempts.markDone(attemptKey, day);
    }

    private boolean isTemporary(String reason) {
        if (reason == null) return false;
        if ("cancelled".equals(reason)) return true;
        if ("target-unavailable".equals(reason)) return lastRefTemporary();
        if (reason.startsWith("refs-lost:")) return lastRefTemporary();
        if ("IOException".equals(reason)) return true;
        return reason.endsWith("Exception") && (reason.contains("Socket")
                || reason.contains("Timeout") || reason.contains("Connect") || reason.contains("Host"));
    }

    private boolean lastRefTemporary() {
        if (lastRefFailure == null) return false;
        return lastRefFailure.startsWith("IO:") || lastRefFailure.startsWith("LINK_EXPIRED:")
                || lastRefFailure.startsWith("RATE_LIMITED:") || lastRefFailure.startsWith("CANCELLED:")
                || "IOException".equals(lastRefFailure) || lastRefFailure.contains("Socket")
                || lastRefFailure.contains("Timeout") || lastRefFailure.contains("Connect")
                || lastRefFailure.contains("Host");
    }

    /** True when the result already holds an intro from any source: the identical-opening scan is
     * lowest priority and fires only when no other source did ({@link PrefixMatcher#LOW_PRIORITY},
     * {@link PrefixMatcher#ONLY_IF_NO_OTHER_SOURCE}), so with an intro in hand the scan would only
     * re-log "used=no" and is skipped instead of re-run. Credits alone do not count. */
    static boolean prefixKnown(OneAheadResult result) {
        if (!PrefixMatcher.LOW_PRIORITY || !PrefixMatcher.ONLY_IF_NO_OTHER_SOURCE) return false;
        if (result == null) return false;
        for (OneAheadResult.Segment s : result.segments) if ("intro".equals(s.type)) return true;
        return false;
    }

    /** The detector's intro within 15 s at both edges: what a weak borrowed intro needs behind it. */
    /**
     * The identical-opening matcher on the heads this job already holds (target and references, no extra read). Its
     * answer is an intro of last resort: it is stored (source {@link PrefixMatcher#SOURCE}, refCount 2) only when the
     * result has no intro, and only as a two-neighbour skip; against an intro already there it is only compared and
     * logged. Never throws. Returns the one log line.
     */
    static String applyPrefix(OneAheadResult result, EpisodeFeatures target, List<EpisodeFeatures> refs) {
        return applyPrefix(result, target, refs, null);
    }

    static String applyPrefix(OneAheadResult result, EpisodeFeatures target, List<EpisodeFeatures> refs,
                              Detector.Result detRes) {
        final String head = "one-ahead prefix: ";
        try {
            List<EpisodeFeatures> near = new ArrayList<>();
            for (EpisodeFeatures r : refs)
                if (hasPrefixHead(r) && !r.sameFileAs(target) && !PrefixMatcher.sameFileInList(near, r)) near.add(r);
            int files = near.size() + (hasPrefixHead(target) ? 1 : 0);
            if (!hasPrefixHead(target) || near.size() < PrefixMatcher.NEIGHBOURS)
                return head + "skipped, only " + files + " of " + (PrefixMatcher.NEIGHBOURS + 1)
                        + " files have " + (int) PrefixMatcher.ANALYSE_S + " s of head audio";
            final int[] te = Detector.epOrder(target.id);
            near.sort((x, y) -> Long.compare(episodeDistance(te, Detector.epOrder(x.id)), episodeDistance(te, Detector.epOrder(y.id))));
            PrefixMatcher.Result r = PrefixMatcher.decide(target, near);
            PrefixMatcher.EarlyDecision extDec = null;
            if (r.kind == PrefixMatcher.NONE && target.head.end() > PrefixMatcher.ANALYSE_S + 0.5) {
                extDec = PrefixMatcher.decideEarly(
                        target, near, sp67cS1RefPrefixEdge(near), false, false, true, detRes);
                if (extDec.publish()) {
                    r = new PrefixMatcher.Result(PrefixMatcher.SKIP, extDec.start, extDec.end,
                            extDec.usable, extDec.supporters, extDec.end - extDec.start + PrefixMatcher.TRIM_S,
                            0.0, "two neighbours agree (extended head)");
                }
            }
            if (r.kind == PrefixMatcher.NONE)
                return head + "found nothing neighbours=" + r.usable + " supporters=" + r.supporters + " reason=" + r.reason;
            String facts = "start=" + Math.round(r.start * 100) / 100.0 + " end=" + Math.round(r.end * 100) / 100.0
                    + " neighbours=" + r.usable + " supporters=" + r.supporters + " run=" + Math.round(r.runLen * 10) / 10.0
                    + " spread=" + Math.round(r.endSpread * 100) / 100.0 + " source=" + PrefixMatcher.TAG;
            if (!r.autoSkip()) return head + "found " + facts + " used=no (one neighbour: button only, not stored)";
            OneAheadResult.Segment have = null;
            for (OneAheadResult.Segment s : result.segments) if ("intro".equals(s.type)) { have = s; break; }
            if (have == null) {
                if (detRes != null && introOf(detRes) != null)
                    return head + "found " + facts + " used=no (detector intro held)";
                if (!sp67cS1AllowPublish(r.end, near))
                    return head + "found " + facts + " used=no (touches prefix read edge)";
                if (detRes != null) {
                    // SP-77fC3 Blocker 1: reuse the decideEarly result when it already ran above,
                    // and store its guard span (5.1 centreStopEnd trim + multi-ref intersection),
                    // never the wider decide() span.
                    PrefixMatcher.EarlyDecision guard = extDec != null ? extDec : PrefixMatcher.decideEarly(
                            target, near, sp67cS1RefPrefixEdge(near), false, false, true, detRes);
                    if (!guard.publish())
                        return head + "found " + facts + " used=no (refused: " + guard.reason + ")";
                    String gfacts = "start=" + Math.round(guard.start * 100) / 100.0 + " end=" + Math.round(guard.end * 100) / 100.0
                            + " neighbours=" + guard.usable + " supporters=" + guard.supporters + " run=" + Math.round((guard.end - guard.start + PrefixMatcher.TRIM_S) * 10) / 10.0
                            + " spread=0.0 source=" + PrefixMatcher.TAG;
                    result.segments.add(new OneAheadResult.Segment("intro", guard.start, guard.end, false,
                            PrefixMatcher.SOURCE, guard.supporters, false));
                    return head + "found " + gfacts + " used=yes (no other intro)";
                }
                result.segments.add(new OneAheadResult.Segment("intro", r.start, r.end, false,
                        PrefixMatcher.SOURCE, r.supporters, false));
                return head + "found " + facts + " used=yes (no other intro)";
            }
            double overlap = Math.min(have.end, r.end) - Math.max(have.start, r.start);
            boolean agree = overlap >= 0.5 * (r.end - r.start);
            return head + "found " + facts + " used=no (intro from " + have.source + " "
                    + Math.round(have.start * 100) / 100.0 + "-" + Math.round(have.end * 100) / 100.0 + ") "
                    + (agree ? "agree" : "disagree");
        } catch (RuntimeException | OutOfMemoryError e) {
            return head + "failed " + e.getClass().getSimpleName();
        }
    }

    /** True when the file's head track starts at 0:00 and covers the matcher's analysed seconds. */
    private static boolean hasPrefixHead(EpisodeFeatures e) {
        return e != null && e.head != null && e.head.offset == 0.0 && e.head.end() >= PrefixMatcher.ANALYSE_S - 0.5;
    }

    /** Nearest episode first: the same season by episode gap, other seasons after it, unknown order last. */
    private static long episodeDistance(int[] target, int[] other) {
        if (target[0] == Integer.MAX_VALUE || other[0] == Integer.MAX_VALUE) return Long.MAX_VALUE;
        return Math.abs((long) target[0] - other[0]) * 100_000L + Math.abs((long) target[1] - other[1]);
    }

    private static boolean detectorAgrees(List<OneAheadResult.Segment> found, OneAheadResult.Segment borrowed) {
        for (OneAheadResult.Segment s : found) {
            if ("intro".equals(s.type) && Math.abs(s.start - borrowed.start) <= OneAheadBorrow.DETECTOR_AGREE_S
                    && Math.abs(s.end - borrowed.end) <= OneAheadBorrow.DETECTOR_AGREE_S) return true;
        }
        return false;
    }

    /** The intro segment of a detector result, or null. */
    static Detector.Segment introOf(Detector.Result r) {
        if (r != null) for (Detector.Segment s : r.segments) if ("intro".equals(s.type)) return s;
        return null;
    }

    static Detector.Segment creditsOf(Detector.Result r) {
        if (r != null) for (Detector.Segment s : r.segments) if ("credits".equals(s.type)) return s;
        return null;
    }

    /** Head-window view of the same features (same head Track, so pair-memo entries are shared). */
    static EpisodeFeatures headOnly(EpisodeFeatures e) {
        if (e == null || e.tail == null) return e;
        return new EpisodeFeatures(e.id, e.fileSize, e.headHash, e.language, e.duration, e.audioEnd,
                e.finale, e.head, null, e.langRule, e.eof);
    }

    /** Tight enough to deliver early: at least EARLY_PUBLISH_MIN_REFS references, both edges within the tight tolerance. */
    static boolean tightIntro(Detector.Segment s) {
        return s != null && s.refCount >= EARLY_PUBLISH_MIN_REFS
                && s.spreadStart <= EARLY_STOP_EDGE_TOL && s.spreadEnd <= EARLY_STOP_EDGE_TOL;
    }

    /** Multi-ref loose-spread fallback: fails tightIntro only on edge spread, backed by 2+ refs,
     * at least EARLY_INNER_MIN_LEN_SEC long, and within EARLY_INNER_STABLE_TOL_SEC of any earlier
     * span seen in the same loop (Detector.edgesOf takes innermost edges, so it never over-cuts). */
    static boolean innerIntro(Detector.Segment s, Detector.Segment prev) {
        if (s == null || tightIntro(s) || s.refCount < 2) return false;
        if (s.end - s.start < EARLY_INNER_MIN_LEN_SEC) return false;
        return prev == null
                || (Math.abs(s.start - prev.start) <= EARLY_INNER_STABLE_TOL_SEC
                        && Math.abs(s.end - prev.end) <= EARLY_INNER_STABLE_TOL_SEC);
    }

    /** SP-47 measured rule: publish a held-loose span early when at least 3 refs are
     * in hand (call-site refs.size()) and the Detector group carries at least 2 of
     * them (Segment.refCount), both edge spreads within 2.0 s, and length within the
     * Detector intro bounds (Config.introMin = 10, Config.introMax = 240). */
    static final int SP47_LOOSE_MIN_REFCOUNT = 2;
    static final int SP47_LOOSE_MIN_IN_HAND = 3;
    static final double SP47_LOOSE_MAX_SPREAD_SEC = 2.0;
    static final double SP47_LOOSE_MIN_LEN_SEC = 10.0;
    static final double SP47_LOOSE_MAX_LEN_SEC = 240.0;

    static boolean sp47LoosePublishable(Detector.Segment s, int refsInHand) {
        if (s == null || refsInHand < SP47_LOOSE_MIN_IN_HAND) return false;
        if (s.refCount < SP47_LOOSE_MIN_REFCOUNT) return false;
        if (s.spreadStart > SP47_LOOSE_MAX_SPREAD_SEC || s.spreadEnd > SP47_LOOSE_MAX_SPREAD_SEC) return false;
        double len = s.end - s.start;
        return len >= SP47_LOOSE_MIN_LEN_SEC && len <= SP47_LOOSE_MAX_LEN_SEC;
    }

    /** Legacy arity (inHand = refCount): kept for the untouched SP-49 self-test. */
    static boolean sp47LoosePublishable(Detector.Segment s) {
        return sp47LoosePublishable(s, s == null ? 0 : s.refCount);
    }

    /** SP-47 measured rule with the inner edge-stability gate: a span the inner rule
     * rejected for jumping edges never publishes through the loose branch. Fail closed:
     * with no earlier loop span (null) or with the span passed as its own prev (the
     * pre-CFX2 call-site shape), hold; otherwise both edges must agree within
     * EARLY_INNER_STABLE_TOL_SEC, exactly like innerIntro. */
    static boolean sp47LoosePublishable(Detector.Segment s, int refsInHand, Detector.Segment prev) {
        if (!sp47LoosePublishable(s, refsInHand)) return false;
        if (prev == null || prev == s) return false;
        if (Math.abs(s.start - prev.start) > EARLY_INNER_STABLE_TOL_SEC
                || Math.abs(s.end - prev.end) > EARLY_INNER_STABLE_TOL_SEC) return false;
        return true;
    }

    /** SP-47 one line per loose early-publish decision (no URL, id or show name). */
    static String sp47LooseLine(Detector.Segment s, boolean publish) {
        double len = s.end - s.start;
        return String.format(java.util.Locale.US, "sp47 loose refs=%d spreadS=%.2f spreadE=%.2f len=%.1f action=%s",
                s.refCount, s.spreadStart, s.spreadEnd, len, publish ? "publish" : "hold");
    }

    /** SP-47 full loose-branch gate: measured rule holds, the span clears the window
     * end, and the premiere vote is in hand. Production and the Sp47LooseMeasure
     * harness call this same static method. */
    static boolean sp47Decide(Detector.Segment s, double winEnd, boolean pinned, int refsInHand) {
        return sp47LoosePublishable(s, refsInHand) && !touchesHeadEnd(s, winEnd) && pinned;
    }

    /** Legacy arity (see above): kept for the untouched SP-49 self-test. */
    static boolean sp47Decide(Detector.Segment s, double winEnd, boolean pinned) {
        return sp47Decide(s, winEnd, pinned, s == null ? 0 : s.refCount);
    }

    /** SP-47 full loose-branch gate with the inner edge-stability gate: measured rule
     * holds, the earlier loop span agrees on both edges (fail closed with no earlier
     * span), the span clears the window end, and the premiere vote is in hand.
     * Production and the Sp47LooseMeasure harness call this same 5-arg shape. */
    static boolean sp47Decide(Detector.Segment s, double winEnd, boolean pinned, int refsInHand,
            Detector.Segment prev) {
        return sp47LoosePublishable(s, refsInHand, prev) && !touchesHeadEnd(s, winEnd) && pinned;
    }

    /** SP-49 R: one good neighbour is not outvoted by a silent neighbour. The base
     * detect failed, and its ONLY failure notes are the minRefs-2 ref-count rejection
     * ("intro group S-E: only N reference", Detector.gate), and exactly one reference
     * alone passes the one-neighbour config (tight), while every other reference has
     * no candidate anywhere near that span (silent). Production and the Sp49RuleMeasure
     * harness call {@link #sp49Decide} (same static method), not a copy. */
    static final class Sp49Decision {
        final boolean publish;
        final int ref;
        final Detector.Segment span;
        final String action;
        Sp49Decision(boolean publish, int ref, Detector.Segment span, String action) {
            this.publish = publish;
            this.ref = ref;
            this.span = span;
            this.action = action;
        }
    }

    /** SP-69b: a below-floor multi-ref agreement (": length" or "too short after ..."
     * under the inner floor) can never authorize a publish, so it must not erase a
     * strong single. All other verdicts still block. Pure. */
    static boolean sp49VetoedShortNote(String n) {
        if (n == null || !n.startsWith("intro group")) return false;
        int at = n.indexOf(": ");
        if (at < 0) return false;
        String v = n.substring(at + 2);
        if (!(v.equals("length") || v.contains("too short after"))) return false;
        double[] se = sp49GroupRange(n);
        return se != null && se[1] - se[0] < EARLY_INNER_MIN_LEN_SEC;
    }

    /** True when the base failure is ref-count only (no intro; every "intro group" note
     * is the ": only N reference" rejection; below-floor vetoed-short notes ignored). */
    static boolean sp49OnlyRefCountNotes(Detector.Result base) {
        if (base == null || introOf(base) != null) return false;
        boolean any = false;
        for (String n : base.notes) {
            if (!n.startsWith("intro group")) continue;
            if (sp49VetoedShortNote(n)) continue;
            any = true;
            if (!n.matches(".*: only \\d+ reference")) return false;
        }
        return any;
    }

    /** SP-49 full gate: base ref-count-only failure, exactly one tight single with all
     * others silent, clear of the window end, with the premiere vote in hand.
     * Legacy arity (premiere vote as a boolean): kept for the untouched SP-49 self-test. */
    static Sp49Decision sp49Decide(Detector.Result base, java.util.List<Detector.Segment> singles,
            double winEnd, boolean pinned) {
        if (base == null || introOf(base) != null)
            return new Sp49Decision(false, -1, null, "skip:base-pub");
        if (!sp49OnlyRefCountNotes(base))
            return new Sp49Decision(false, -1, null, "skip:notes");
        if (singles == null || singles.isEmpty())
            return new Sp49Decision(false, -1, null, "skip:no-single");
        int found = -1;
        for (int i = 0; i < singles.size(); i++) {
            if (tightIntro(singles.get(i))) {
                if (found >= 0)
                    return new Sp49Decision(false, -1, null, "skip:two-singles");
                found = i;
            }
        }
        if (found < 0) return new Sp49Decision(false, -1, null, "skip:no-single");
        Detector.Segment span = singles.get(found);
        for (int i = 0; i < singles.size(); i++) {
            if (i != found && singles.get(i) != null)
                return new Sp49Decision(false, found, span, "skip:disagree");
        }
        if (touchesHeadEnd(span, winEnd))
            return new Sp49Decision(false, found, span, "skip:touches-end");
        if (!pinned) return new Sp49Decision(false, found, span, "skip:pinned");
        return new Sp49Decision(true, found, span, "publish");
    }

    /** Start-end range of one "intro group S-E: ..." base note, or null when unparsable. */
    static double[] sp49GroupRange(String note) {
        if (note == null) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "intro group ([0-9]+(?:\\.[0-9]+)?)-([0-9]+(?:\\.[0-9]+)?):").matcher(note);
        if (!m.find()) return null;
        try {
            return new double[]{Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2))};
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /** SP-49 canonical gate (production + Sp49RuleMeasure call this, not a copy): the
     * legacy boolean vote is replaced by the premiere check on the references
     * themselves — a silent premiere never authorizes a lone non-premiere single, and
     * a premiere target (no pinned episode) never publishes — and every neighbour the
     * strict 1-ref config calls silent is re-verified with the base bounds
     * (wideSingles, same order as refs/singles): a short, loose/hash-only, or
     * window-truncated match still counts as disagreeing. Every intro-group note must
     * also overlap the published span (disjoint groups fail), and any "dropped:"
     * duplicate note blocks (below-floor vetoed-short notes ignored in both checks).
     * A null wideSingles blocks (silence unverified); an empty list verifies
     * vacuously. Callers use the empty-list first call as a cheap pre-check and
     * re-call with the verified list before acting on a publish (production does
     * exactly this, so full-tier 1-ref detects run only when the strict picture
     * would otherwise publish). */
    static Sp49Decision sp49Decide(Detector.Result base, java.util.List<Detector.Segment> singles,
            double winEnd, java.util.List<EpisodeFeatures> refs, String pinnedEp,
            java.util.List<Detector.Segment> wideSingles) {
        if (base == null || introOf(base) != null)
            return new Sp49Decision(false, -1, null, "skip:base-pub");
        if (!sp49OnlyRefCountNotes(base))
            return new Sp49Decision(false, -1, null, "skip:notes");
        for (String n : base.notes) {
            if (n != null && n.contains("dropped:"))
                return new Sp49Decision(false, -1, null, "skip:notes");
        }
        if (singles == null || singles.isEmpty())
            return new Sp49Decision(false, -1, null, "skip:no-single");
        int found = -1;
        for (int i = 0; i < singles.size(); i++) {
            if (tightIntro(singles.get(i))) {
                if (found >= 0)
                    return new Sp49Decision(false, -1, null, "skip:two-singles");
                found = i;
            }
        }
        if (found < 0) return new Sp49Decision(false, -1, null, "skip:no-single");
        Detector.Segment span = singles.get(found);
        for (int i = 0; i < singles.size(); i++) {
            if (i != found && singles.get(i) != null)
                return new Sp49Decision(false, found, span, "skip:disagree");
        }
        if (wideSingles != null) {
            for (int i = 0; i < wideSingles.size(); i++) {
                if (i != found && wideSingles.get(i) != null)
                    return new Sp49Decision(false, found, span, "skip:disagree");
            }
        } else {
            return new Sp49Decision(false, found, span, "skip:disagree");
        }
        for (String n : base.notes) {
            if (n != null && n.startsWith("intro group") && !sp49VetoedShortNote(n)) {
                double[] se = sp49GroupRange(n);
                if (se == null || !(se[0] < span.end && span.start < se[1]))
                    return new Sp49Decision(false, found, span, "skip:notes");
            }
        }
        if (touchesHeadEnd(span, winEnd))
            return new Sp49Decision(false, found, span, "skip:touches-end");
        if (pinnedEp == null) return new Sp49Decision(false, found, span, "skip:pinned");
        if (refs == null || found >= refs.size() || refs.get(found) == null
                || !pinnedEp.equals(refs.get(found).id))
            return new Sp49Decision(false, found, span, "skip:pinned");
        return new Sp49Decision(true, found, span, "publish");
    }

    /** SP-49 one line per one-good-neighbour decision (no URL, id or show name). */
    static String sp49Line(int ref, Detector.Segment span, String action) {
        String s = span == null ? "-"
                : String.format(java.util.Locale.US, "%.1f-%.1f", span.start, span.end);
        return "sp49 one-good-neighbour ref=" + (ref < 0 ? "-" : Integer.toString(ref))
                + " span=" + s + " others=silent action=" + action;
    }

    /** SP-53: one tight single inside the current head window: length 20-240 s,
     * both edges tight (spreads within the early tolerance), ncc at or above the
     * Detector floor, clear of the window end. Pure; package-visible for the self-test. */
    static boolean sp53TightSingle(Detector.Segment s, double winEnd) {
        if (s == null) return false;
        double len = s.end - s.start;
        if (!(len >= 20.0 && len <= 240.0)) return false;
        if (!tightIntro(s)) return false;
        double floor = new Detector.Config().nccMin;
        if (!(s.nccMin >= floor)) return false;
        return !touchesHeadEnd(s, winEnd);
    }

    /** SP-53: index of the single tight single (exactly one), or -1. Pure.
     * REMOVED: the extension skip is gone (it blocked legitimate late intros);
     * kept as a comment so the ~3111-3137 range stays deleted per the fix brief. */

    /** SP-284: shortest single published without its confirm. The 7 misses it wins have 57.1 and 89.6 s spans; of 61
     * would-fire singles in all extracts only 4 (two openings, 30.0 and 31.2 s) fall below, all matched or unknown. */
    static final double SP284_MIN_LEN_S = 55.0;

    /** SP-284 (owner ruling 12-12: a cut of a few seconds, rarely, is acceptable for a real gain): in the SP-53 confirm
     * case one tight neighbour may publish at once when its strict span is at least SP284_MIN_LEN_S long and agrees with
     * the same neighbour's base-bound match within 1 s at both edges. Everything else of the confirm case (tight, clear
     * of the window end, premiere in hand and silent, every other neighbour silent under the base bounds, no dropped or
     * disjoint note) is sp53NeedsConfirm on the canonical decision. Pure. */
    static boolean sp284EarlyAuto(Sp49Decision d, java.util.List<EpisodeFeatures> refs, String pinnedEp,
                                  double winEnd, Detector.Segment wide) {
        if (!SP284_ENABLED || wide == null || !sp53NeedsConfirm(d, refs, pinnedEp, winEnd)) return false;
        if (d.span.end - d.span.start < SP284_MIN_LEN_S) return false;
        return Math.abs(wide.start - d.span.start) <= 1.0 && Math.abs(wide.end - d.span.end) <= 1.0;
    }

    /** SP-284: the site check: playing episode, nothing published yet, the SP-49 publish's own extra gates. */
    private boolean sp284Publish(Sp49Decision d, java.util.List<EpisodeFeatures> refs, String pinnedEp, double winEnd,
                                 EpisodeFeatures t, Detector.PairMemo memo, boolean pinCleared, Detector.Segment[] early) {
        if (!playingEpisode || pinCleared || early[0] != null || sp284Early != null
                || earlyStoredThisRun || proxyEarlyStoredThisRun || fastEarlyDelivered || fastHitStoredThisRun || fastSeg != null
                || d == null || d.span == null
                || d.ref < 0 || d.ref >= refs.size() || !sp53SupClear(refs, d.ref, d.span)
                || !sp67cS1AllowPublish(d.span, refs)) return false;
        return sp284EarlyAuto(d, refs, pinnedEp, winEnd, singleBaseBound(t, refs.get(d.ref), memo));
    }

    /** SP-284: one line per early single (the confirm keeps running). */
    private void sp284Done(Sp49Decision d, Detector.Segment[] early) {
        sp284Early = early[0] != null ? d.span : null;
        safeLog(String.format(java.util.Locale.US, "sp284 early single ref=%d span=%.1f-%.1f published=%s confirm=runs",
                d.ref, d.span.start, d.span.end, early[0] != null ? "yes" : "no"));
    }

    /** SP-53: true when the canonical decision holds ONLY on the premiere-pin vote:
     * exactly one tight single from a non-premiere neighbour, the premiere in hand
     * and silent, everything else passed. Pure; package-visible for the self-test. */
    static boolean sp53NeedsConfirm(Sp49Decision dec, java.util.List<EpisodeFeatures> refs,
            String pinnedEp, double winEnd) {
        if (dec == null || !"skip:pinned".equals(dec.action)) return false;
        if (pinnedEp == null || dec.span == null || dec.ref < 0) return false;
        if (!sp53TightSingle(dec.span, winEnd)) return false;
        if (refs == null || dec.ref >= refs.size()) return false;
        EpisodeFeatures found = refs.get(dec.ref);
        if (found == null || pinnedEp.equals(found.id)) return false;
        return pinnedInHand(refs, pinnedEp);
    }

    /** SP-53: normal-rules publish check for the confirming reference: the re-run
     * detect tightened (tight or inner) with the premiere vote and clear of the end,
     * backed by at least 2 refs. No new publish rule: two agreeing refs through
     * the existing gates. Pure. */
    static boolean sp53ConfirmPublish(Detector.Segment after, double winEnd,
            java.util.List<EpisodeFeatures> allRefs, String pinnedEp, Detector.Segment prev) {
        if (after == null) return false;
        if (after.refCount < 2) return false;
        boolean ok = tightIntro(after) || innerIntro(after, prev);
        if (!ok) return false;
        if (touchesHeadEnd(after, winEnd)) return false;
        return pinnedInHand(allRefs, pinnedEp);
    }

    /** SP-53 one line per confirm step (no URL, id or show name). */
    static String sp53Line(int ref, Detector.Segment span, String action) {
        String s = span == null ? "-"
                : String.format(java.util.Locale.US, "%.1f-%.1f", span.start, span.end);
        return "sp53 single ref=" + (ref < 0 ? "-" : Integer.toString(ref))
                + " span=" + s + " action=" + action;
    }

    /** SP-53: next unread non-premiere episode in plan order, or null. Pure: no fetch,
     * no budget; the caller reads it through the normal obtain path. Package-visible. */
    static OneAheadPlanner.FilePlan sp53NextPlan(java.util.List<OneAheadPlanner.FilePlan> ordered,
            java.util.List<EpisodeFeatures> refs, String pinnedEp, int startOi) {
        if (ordered == null || ordered.isEmpty()) return null;
        java.util.Set<String> seen = new java.util.HashSet<>();
        if (refs != null) for (EpisodeFeatures r : refs) if (r != null && r.id != null) seen.add(r.id);
        int from = Math.max(0, startOi);
        for (int i = from; i < ordered.size(); i++) {
            OneAheadPlanner.FilePlan rp = ordered.get(i);
            if (rp == null || rp.ref == null || rp.ref.episodeId == null) continue;
            if (pinnedEp != null && pinnedEp.equals(rp.ref.episodeId)) continue;
            if (seen.contains(rp.ref.episodeId)) continue;
            return rp;
        }
        return null;
    }

    /** SP-53b: true when a multi-ref span C shrinks a tight single S on start
     * agreement instead of confirming it: S is a tight single clear of the window,
     * C is long enough to be evidence (>= inner floor) and clear of the window
     * end (a C against the window end is target-cut, not ref-limited), both
     * edges agree on the start within the early tolerance, and C ends more than
     * the tolerance short of S. Pure. */
    static boolean sp53ShrinkDivert(Detector.Segment single, Detector.Segment confirm, double winEnd) {
        if (!sp53TightSingle(single, winEnd)) return false;
        if (confirm == null || confirm.end - confirm.start < EARLY_INNER_MIN_LEN_SEC) return false;
        if (touchesHeadEnd(confirm, winEnd)) return false;
        if (Math.abs(confirm.start - single.start) > EARLY_STOP_EDGE_TOL) return false;
        return single.end - confirm.end > EARLY_STOP_EDGE_TOL;
    }

    /** SP-296: max end shortfall (seconds) and min coverage accepted AFTER every limiting
     * neighbour has been extended and re-detected (proving it is not read-limited). Minor
     * episode-to-episode fade-out differences (e.g. Succession S1E2: 112.9-198.2 vs
     * 112.8-202.9 = 4.7 s on a 90 s theme) publish the innermost multi-ref span immediately
     * (end moves inward only -> zero story cut), while true short-arrangement mismatches
     * (e.g. Dexter 64 s vs 96 s = 32 s) stay held. Pure. */
    static final double SP296_CONFIRMED_END_TOL_SEC = 6.0;
    static final double SP296_CONFIRMED_MIN_COVERAGE = 0.85;

    static boolean sp296ConfirmedEndOk(Detector.Segment single, Detector.Segment confirm) {
        if (single == null || confirm == null) return false;
        double gap = single.end - confirm.end;
        if (gap <= EARLY_STOP_EDGE_TOL) return true;
        if (confirm.refCount < 2) return false;
        double singleLen = single.end - single.start;
        double confirmLen = confirm.end - confirm.start;
        if (!(singleLen > 0.0) || confirmLen < EARLY_INNER_MIN_LEN_SEC) return false;
        return gap <= SP296_CONFIRMED_END_TOL_SEC && confirmLen >= singleLen * SP296_CONFIRMED_MIN_COVERAGE;
    }

    /** SP-53b: index of the start-agreeing single that limits C's end (the
     * confirming neighbour whose read stops before the single's end): among the
     * strict singles agreeing with S on the start, the one ending nearest C's
     * end (within the inner stability tolerance). -1 when no ref limits C (an
     * audio-gated end: today's publish stands). Pure. */
    static int sp53ShortLimiter(java.util.List<Detector.Segment> strictSingles,
            Detector.Segment single, Detector.Segment confirm) {
        if (strictSingles == null || single == null || confirm == null) return -1;
        int best = -1;
        double bestGap = Double.POSITIVE_INFINITY;
        for (int i = 0; i < strictSingles.size(); i++) {
            Detector.Segment s = strictSingles.get(i);
            if (s == null) continue;
            if (Math.abs(s.start - single.start) > EARLY_STOP_EDGE_TOL) continue;
            if (s.end > confirm.end + EARLY_INNER_STABLE_TOL_SEC) continue;
            double gap = Math.abs(s.end - confirm.end);
            if (gap < bestGap) { bestGap = gap; best = i; }
        }
        return bestGap <= EARLY_INNER_STABLE_TOL_SEC ? best : -1;
    }

    /** SP-53b round 3: every start-agreeing strict single (other than the
     * shrinking one) whose end sits at the confirm end: the read-limited
     * limiters. Pure; package-visible for the self-test. */
    static java.util.Set<Integer> sp53LimiterSet(java.util.List<Detector.Segment> strictSingles,
            Detector.Segment single, int singleIdx, Detector.Segment confirm) {
        java.util.Set<Integer> out = new java.util.HashSet<>();
        if (strictSingles == null || single == null || confirm == null) return out;
        for (int i = 0; i < strictSingles.size(); i++) {
            if (i == singleIdx) continue;
            Detector.Segment s = strictSingles.get(i);
            if (s == null) continue;
            if (Math.abs(s.start - single.start) > EARLY_STOP_EDGE_TOL) continue;
            if (Math.abs(s.end - confirm.end) <= EARLY_INNER_STABLE_TOL_SEC) out.add(i);
        }
        return out;
    }

    /** SP-53b round 3: the head plan for a limiter by episode id (the P3-confirm
     * path appends out of lockstep, so a positional index is not enough). Pure;
     * null when no plan carries that id. Package-visible for the self-test. */
    static OneAheadPlanner.FilePlan sp53PlanFor(java.util.List<OneAheadPlanner.FilePlan> headPlans,
            String episodeId) {
        if (headPlans == null || episodeId == null) return null;
        for (OneAheadPlanner.FilePlan rp : headPlans) {
            if (rp != null && rp.ref != null && episodeId.equals(rp.ref.episodeId)) return rp;
        }
        return null;
    }

    /** SP-53b verdict of the shrink re-check: diverted=false republishes C as
     * today; diverted=true publishes span (null = hold: the extension still
     * disagrees, a real disagreement wins). Pure carrier; filled by
     * {@link #sp53DivertRecheck}. */
    static final class Sp53Divert {
        final boolean diverted;
        final Detector.Segment span;
        Sp53Divert(boolean diverted, Detector.Segment span) {
            this.diverted = diverted;
            this.span = span;
        }
    }

    /** SP-69b: longest window-cut intro-group span in 1-ref notes that is otherwise
     * evidence: len at least the inner floor (strict-tier floors already gated
     * membership, so the window is the only rejection). Null when none. Pure. */
    static double[] sp69ClippedSpan(java.util.List<String> notes) {
        if (notes == null) return null;
        double[] best = null;
        for (String n : notes) {
            if (n == null || !n.startsWith("intro group ") || !n.contains(": clipped")) continue;
            double[] se = sp49GroupRange(n);
            if (se == null || !(se[1] - se[0] >= EARLY_INNER_MIN_LEN_SEC)) continue;
            if (best == null || se[1] - se[0] > best[1] - best[0]) best = se;
        }
        return best;
    }

    /** True when the head window should extend: nothing found, or the span touches the window end. */
    static boolean shouldExtendHead(Detector.Segment s, double winEnd) {
        return s == null || touchesHeadEnd(s, winEnd);
    }

    /** Log line for a published early intro (tight omits inner=1; loose-spread inner appends inner=1). */
    static String detectEarlyLine(Detector.Segment intro, long ms, int refs, boolean inner) {
        String span = String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
        return "detect-early intro=" + span + " ms=" + ms + " refs=" + refs + (inner ? " inner=1" : "");
    }

    /** SP-41e2: one evidence line per per-arrival match (matching runs on every reference). */
    static String sp41e2DetectLine(int refs, String result) {
        return "sp41e2 detect-early refs=" + refs + " result=" + result;
    }

    /** SP-41e2: the per-arrival match outcome: stop (a trusted match ends fetching),
     * the intro found so far (kept fetching: a trust rule still needs more), or no-match. */
    static String sp41e2Result(Detector.Result full, boolean stop) {
        if (stop) return "stop";
        Detector.Segment intro = introOf(full);
        return intro == null ? "no-match"
                : String.format(java.util.Locale.US, "intro=%.1f-%.1f", intro.start, intro.end);
    }

    /** SP-58 fingerprint of detect inputs: h: (heads-only) vs f: (full) prefix, then target
     * first and sorted refs, each id|fileSize|headHash|language|finale|fileEnd|head.offset|head.n|
     * tail.offset|tail.n. A heads-only (ext-*) result never satisfies a check-* or final-* detect. Pure. */
    static String sp58Fingerprint(boolean headsOnly, EpisodeFeatures t, List<EpisodeFeatures> refs) {
        StringBuilder b = new StringBuilder(headsOnly ? "h:" : "f:");
        sp58One(b, t);
        java.util.Map<String, EpisodeFeatures> byId = new java.util.HashMap<>();
        if (refs != null) for (EpisodeFeatures r : refs) if (r != null && r.id != null) byId.put(r.id, r);
        List<String> ids = new ArrayList<>(byId.keySet());
        java.util.Collections.sort(ids);
        for (String id : ids) {
            b.append("|");
            sp58One(b, byId.get(id));
        }
        return b.toString();
    }

    /** One file's identity for {@link #sp58Fingerprint}: no URL, id or name beyond the episode id. */
    private static void sp58One(StringBuilder b, EpisodeFeatures e) {
        if (e == null) { b.append("t:-"); return; }
        b.append("t:").append(e.id == null ? "" : e.id).append(",").append(e.fileSize).append(",").append(e.headHash)
                .append(",").append(e.language == null ? "" : e.language).append(",").append(e.finale ? "1" : "0")
                .append(",").append(Double.doubleToLongBits(e.fileEnd()));
        if (e.head == null) b.append(",h-");
        else b.append(",h").append(Double.doubleToLongBits(e.head.offset)).append("/").append(e.head.n);
        if (e.tail == null) b.append(",t-");
        else b.append(",t").append(Double.doubleToLongBits(e.tail.offset)).append("/").append(e.tail.n);
    }

    /** SP-58: the previous guarded result when the fingerprint is unchanged (logs the skip); null otherwise. */
    Detector.Result sp58Cached(String fp, String site) {
        if (fp != null && fp.equals(sp58LastFp) && sp58LastRes != null) {
            safeLog("sp58 skip-identical site=" + site);
            return sp58LastRes;
        }
        return null;
    }

    /** SP-58: forgets the last guarded result (proxy fallback / candidate change). */
    void sp58Clear() {
        sp58LastFp = null;
        sp58LastRes = null;
    }

    /** SP-58: remembers a guarded detect's inputs and result. */
    void sp58Store(String fp, Detector.Result r) {
        sp58LastFp = fp;
        sp58LastRes = r;
    }

    /**
     * SP-45: ids of in-hand references that left no candidate at all against the target in the
     * detect that just ran (zero shared stretch). Reads only the Detector's per-reference result
     * already in the pair memo (zero extra correlation): the same (target, reference) tracks,
     * both windows the detect ran, every pass its config ran. Mirrors window()'s skips (null
     * track, finale tail) and detect()'s usable filter (same file, other language with crossLang
     * off), so duplicates and cross-language supporters never count as dead. Fail-soft to empty;
     * the memo's hit counters are restored so evidence lines never move.
     */
    static List<String> sp45DeadRefs(EpisodeFeatures target, List<EpisodeFeatures> refs,
                                     Detector.PairMemo memo, Detector detector) {
        List<String> dead = new ArrayList<>();
        try {
            if (target == null || refs == null || refs.isEmpty() || memo == null || detector == null
                    || detector.pairSource != null) return dead;
            Detector.Config cfg = detector.cfg;
            if (cfg == null) return dead;
            int h0 = memo.hits, m0 = memo.misses;
            try {
                int[] passes = cfg.probeEvery > 0 ? new int[]{0, 1} : new int[]{1};
                for (EpisodeFeatures r : refs) {
                    if (r == null || r.id == null) continue;
                    if (r.sameFileAs(target)) continue;
                    boolean other = target.language != null && r.language != null
                            && !target.language.equals(r.language);
                    if (other && !cfg.crossLang) continue;
                    boolean any = false;
                    if (target.head != null && r.head != null) {
                        for (int p : passes) {
                            List<Detector.Cand> c = memo.get(target.head, r.head, true, p, cfg,
                                    target.fileEnd(), r.fileEnd(), 0, new double[2]);
                            if (c != null && !c.isEmpty()) { any = true; break; }
                        }
                    }
                    if (!any && target.tail != null && r.tail != null && !r.finale) {
                        for (int p : passes) {
                            List<Detector.Cand> c = memo.get(target.tail, r.tail, false, p, cfg,
                                    target.fileEnd(), r.fileEnd(), 0, new double[2]);
                            if (c != null && !c.isEmpty()) { any = true; break; }
                        }
                    }
                    if (!any) dead.add(r.id);
                }
            } finally {
                memo.hits = h0;
                memo.misses = m0;
            }
        } catch (Throwable ignored) {
            dead.clear();
        }
        return dead;
    }

    /**
     * SP-45: after a final detect with no intro, fetch at most 2 extra reference episodes for
     * dead references (zero shared stretch), within MAX_REFS and the TorBox budget. The premiere
     * and every reference in hand stay (add-only); the extra is the nearest unused same-season
     * episode (the trigger's resolver names it from the season list). Each extra is read through
     * the run's budgets and priced like a drained incremental reference; a found intro ends the
     * loop at once. Returns the (possibly replaced) result. Fail-soft: any failure keeps the
     * original result, and with no resolver set (tests) this is a complete no-op.
     */
    private Detector.Result sp45ExtraRefs(OneAheadPlanner.FileRef target, EpisodeFeatures t,
                                          List<EpisodeFeatures> refs, List<OneAheadPlanner.FilePlan> ordered,
                                          Detector.Result found, Detector detector, Detector.PairMemo memo,
                                          List<ByteBudget> fileBudgets, ByteBudget dayBudget,
                                          List<String> pins, String day) {
        try {
            if (found == null || introOf(found) != null || sp45Extra == null || guard.isCancelled()) return found;
            while (sp45ExtrasUsed < OneAheadSmallRef.SP45_MAX_EXTRA) {
                boolean backedOff;
                try {
                    backedOff = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff();
                } catch (Throwable ignored) {
                    backedOff = true;
                }
                List<String> dead = sp45DeadRefs(t, refs, memo, detector);
                if (dead.size() <= sp45ExtrasUsed) return found;
                if (!OneAheadSmallRef.extraRefAllowed(ordered.size(), sp45ExtrasUsed, !backedOff)) return found;
                List<String> ids = new ArrayList<>();
                for (EpisodeFeatures r : refs) if (r != null && r.id != null) ids.add(r.id);
                String extra = null;
                try {
                    extra = sp45Extra.planExtra(ids, new java.util.HashSet<>(dead), sp45ExtrasUsed);
                } catch (Throwable ignored) {
                    extra = null;
                }
                if (extra == null || extra.isEmpty()) return found;
                OneAheadPlanner.FileRef fr = null;
                try {
                    fr = sp45Extra.resolve(extra);
                } catch (Throwable ignored) {
                    fr = null;
                }
                sp45ExtrasUsed++;
                if (fr == null || fr.durationSec <= 0 || fr.sameFile(target)) return found;
                OneAheadPlanner.FilePlan rp = fr.cached
                        ? new OneAheadPlanner.FilePlan(fr, OneAheadPlanner.Mode.FULL,
                                OneAheadPlanner.slices(fr.durationSec, OneAheadPlanner.Mode.FULL), 0, 0)
                        : OneAheadPlanner.price(fr, OneAheadPlanner.Mode.FULL);
                if (!fr.cached && rp.estimatedBytes > OneAheadPlanner.FILE_CAP) return found;
                EpisodeFeatures r = null;
                try {
                    r = obtain(rp, newFileBudget(dayBudget, fileBudgets), pins);
                } catch (Throwable ignored) {
                    r = null;
                }
                logBytes(day, fileBudgets);
                if (cancelSeen || guard.isCancelled()) return found;
                if (r == null) return found;
                refs.add(r);
                ordered.add(rp);
                safeLog(OneAheadSmallRef.sp45ExtraRefLine(extra, ordered.size()));
                if (guard.isCancelled() || !HeapGate.fits(HeapGate.DETECT_BYTES)) return found;
                found = sp76StopDetect(detector, t, refs, hintPass(t, refs, memo), memo);
                if (introOf(found) != null) return found;
            }
            return found;
        } catch (Throwable ignored) {
            return found;
        }
    }

    /** SP-69a: true when another replacement may be planned (fewer than 2 usable, cap open, gate ok). Pure. */
    static boolean sp69aShouldFill(int usableNow, int extrasUsed, boolean gateOk) {
        return OneAheadSmallRef.sp69aExtraAllowed(usableNow, extrasUsed, gateOk);
    }

    /** SP-69a: true when this file is a heavy replacement of this run (240 s head-only). */
    boolean sp69aHeavy(String episodeId) {
        return episodeId != null && sp69aHeavyKeys.contains(episodeId);
    }

    /** SP-69a: true when this plan reads a heavy replacement of this run (240 s head-only). */
    private boolean sp69aHeavyPlan(OneAheadPlanner.FilePlan fp) {
        return fp != null && fp.ref != null && sp69aHeavy(fp.ref.episodeId);
    }

    /**
     * SP-69a: plan replacement full-episode refs when drops left fewer than 2 usable while
     * the search is still open. Add-only (the earliest and every ref in hand stay); other
     * episodes first via {@link OneAheadSmallRef#sp69aPlanReplace}; full-episode copies only
     * (SP-66 nets already applied upstream and in {@link #obtain}); a heavy copy the size
     * rule refused is allowed with a bounded 240 s head read, never a full-file read. Each
     * resolve goes through DebridLinkGate (shared max-2 gate via probe/obtain) one at a
     * time (sequential loop, no burst). One log line per replacement. Fail-soft.
     */
    void sp69aFillRefs(List<EpisodeFeatures> refs, List<OneAheadPlanner.FilePlan> ordered,
                       List<OneAheadPlanner.FilePlan> headPlans, OneAheadPlanner.FileRef target,
                       List<ByteBudget> fileBudgets, ByteBudget dayBudget,
                       List<String> pins, String day) {
        try {
            if (sp69aReplace == null || guard.isCancelled()) return;
            if (refs == null || ordered == null || target == null) return;
            if (!OneAheadSmallRef.sp69aNeedReplace(refs.size())) return;
            int dropped = sp69aClipDrops + sp69aTruncDrops + sp69aDeadDrops;
            if (dropped <= 0) return;
            String reason = OneAheadSmallRef.sp69aDropReason(sp69aClipDrops, sp69aTruncDrops, sp69aDeadDrops);
            java.util.Set<String> tried = new java.util.HashSet<>();
            while (sp69aShouldFill(refs.size(), sp69aExtrasUsed, !sp69aBackedOff())) {
                java.util.Set<String> inHand = new java.util.HashSet<>(tried);
                for (EpisodeFeatures r : refs) if (r != null && r.id != null) inHand.add(r.id);
                for (OneAheadPlanner.FilePlan rp : ordered) {
                    if (rp != null && rp.ref != null && rp.ref.episodeId != null) inHand.add(rp.ref.episodeId);
                }
                List<String> ids = new ArrayList<>(inHand);
                java.util.Set<String> droppedIds = new java.util.HashSet<>(tried);
                for (OneAheadPlanner.FilePlan rp : ordered) {
                    if (rp != null && rp.ref != null && rp.ref.episodeId != null) {
                        boolean usable = false;
                        for (EpisodeFeatures r : refs) if (r != null && rp.ref.episodeId.equals(r.id)) { usable = true; break; }
                        if (!usable) droppedIds.add(rp.ref.episodeId);
                    }
                }
                // Fund the extra from observed drops when the planned set has no gap (all
                // planned fetched but dropped after the read): the target funds one slot.
                if (droppedIds.isEmpty()) droppedIds.add(target.episodeId + ":dropped");
                String extra = null;
                try {
                    extra = sp69aReplace.planExtra(ids, droppedIds, sp69aExtrasUsed);
                } catch (Throwable ignored) {
                    extra = null;
                }
                if (extra == null || extra.isEmpty() || inHand.contains(extra)) return;
                tried.add(extra);
                OneAheadPlanner.FileRef fr = null;
                try {
                    fr = sp69aReplace.resolve(extra);
                } catch (Throwable ignored) {
                    fr = null;
                }
                sp69aExtrasUsed++;
                if (fr == null || !(fr.durationSec > 0) || fr.sameFile(target)) {
                    sp69aDeadDrops++;
                    continue;
                }
                boolean heavy = OneAheadSmallRef.sp69aIsHeavy(fr.fileSize, fr.durationSec);
                if (heavy) sp69aHeavyKeys.add(extra);
                OneAheadPlanner.FilePlan rp;
                if (fr.cached) {
                    rp = new OneAheadPlanner.FilePlan(fr, OneAheadPlanner.Mode.FULL,
                            OneAheadPlanner.slices(fr.durationSec, OneAheadPlanner.Mode.FULL), 0, 0);
                } else if (heavy) {
                    double win = OneAheadSmallRef.sp69aHeadSec(fr.durationSec);
                    rp = OneAheadPlanner.seasonHeadPlan(OneAheadPlanner.price(fr, OneAheadPlanner.Mode.FULL), win);
                } else {
                    rp = OneAheadPlanner.price(fr, OneAheadPlanner.Mode.FULL);
                }
                if (!fr.cached && rp.estimatedBytes > OneAheadPlanner.FILE_CAP) {
                    continue;
                }
                EpisodeFeatures r = null;
                DemuxFeatureFetcher heavyMark = heavy && fetcher instanceof DemuxFeatureFetcher
                        ? (DemuxFeatureFetcher) fetcher : null;
                if (heavyMark != null) heavyMark.setSp69aHeavyRef(fr.fileSize, fr.headHash);
                try {
                    r = obtain(rp, newFileBudget(dayBudget, fileBudgets), pins);
                } catch (Throwable ignored) {
                    r = null;
                } finally {
                    if (heavyMark != null) heavyMark.setSp69aHeavyRef(0, 0);
                }
                logBytes(day, fileBudgets);
                if (cancelSeen || guard.isCancelled()) return;
                if (r == null) {
                    if (lastRefFailure != null && lastRefFailure.contains("sp66")) sp69aClipDrops++;
                    else sp69aDeadDrops++;
                    continue;
                }
                if (sp62Truncated(r, target.durationSec)) {
                    sp69aTruncDrops++;
                    continue;
                }
                refs.add(r);
                ordered.add(rp);
                if (headPlans != null) headPlans.add(rp);
                safeLog(OneAheadSmallRef.sp69aReplaceLine(dropped, reason, extra, fr.fileSize, heavy));
                if (guard.isCancelled() || !HeapGate.fits(HeapGate.DETECT_BYTES)) return;
            }
        } catch (Throwable ignored) {
            // Fail-soft: the search continues with what is in hand.
        }
    }

    /**
     * SP-87 slice 1: when every neighbour in hand shares nothing with the playing episode (each
     * head compare was recorded with no candidate at all), the copies may be the cause and not
     * the episodes: a release family that holds another cut, or runs at another speed, does so
     * on every episode of the season. One such neighbour is read again from another release
     * family, in place: the episode keeps its position and its one vote, so no rule sees a new
     * kind of evidence. That one compare then decides. The new copy shares something: the
     * copies were the cause, and a second neighbour may be replaced too. It shares nothing
     * either: they were not (an intro that starts after the first window looks exactly the
     * same), so the original copy goes back with its plan and its small-copy chain, and
     * nothing more is replaced in this job. A copy of the playing file's own release group is
     * never replaced, and no stream list is asked for it. At most
     * {@link OneAheadSmallRef#SP87_MAX_REPLACE} per job, one resolve at a time through the
     * TorBox gate, the same first window as the copy it replaces. Returns true when a copy was
     * replaced and kept (the caller re-runs the heads detect). Fail-soft; a complete no-op
     * without a resolver (tests) and with a pair source the dead test cannot read.
     */
    boolean sp87ReplaceDeadCopies(EpisodeFeatures t, List<EpisodeFeatures> refs,
                                  List<OneAheadPlanner.FilePlan> ordered,
                                  List<OneAheadPlanner.FilePlan> headPlans,
                                  OneAheadPlanner.FileRef target, Detector.PairMemo memo,
                                  List<ByteBudget> fileBudgets, ByteBudget dayBudget,
                                  List<String> pins, String day) {
        boolean replaced = false;
        try {
            if (sp87Replace == null || t == null || refs == null || refs.isEmpty() || target == null
                    || cancelSeen || guard.isCancelled()) return false;
            List<String> dead = sp87DeadHeads(t, refs, memo);
            // SP-205b: the round for neighbours in another language (see sp205ReplaceCrossDead) has its own count
            // and judges each neighbour by itself; SP-87's own round needs every neighbour dead, as before.
            final boolean cross = sp205CrossRound;
            if (cross) {
                if (dead.isEmpty() || sp205CrossUsed >= SP205_MAX_CROSS || sp69aBackedOff()) return false;
            } else if (!OneAheadSmallRef.sp87ShouldReplace(refs.size(), dead.size(), sp87ReplaceUsed,
                    !sp69aBackedOff())) return false;
            for (int i = 0; i < refs.size(); i++) {
                if ((cross ? sp205CrossUsed >= SP205_MAX_CROSS : sp87ReplaceUsed >= OneAheadSmallRef.SP87_MAX_REPLACE)
                        || sp69aBackedOff()) break;
                if (cancelSeen || guard.isCancelled()) break;
                EpisodeFeatures old = refs.get(i);
                if (old == null || old.id == null || !dead.contains(old.id)) continue;
                // Other-language neighbours are replaced in the round of their own, same-language ones in SP-87's.
                if (cross == Lang.same(t.language, old.language)) continue;
                if (!cross && sp87TriedIds.contains(old.id)) continue;
                if (!cross) sp87TriedIds.add(old.id);
                int hp = sp87PlanIndex(headPlans, old, i);
                OneAheadPlanner.FilePlan oldPlan = hp < 0 ? null : headPlans.get(hp);
                long deadHash = sp87ReadUrlHash(old, oldPlan);
                // The playing file's own release group is the nearest copy there is: it is
                // never replaced. Decided from what is in hand, before any stream-list question.
                boolean own;
                try {
                    own = sp87Replace.ownGroup(old.id, deadHash);
                } catch (Throwable ignored) {
                    own = false;
                }
                if (own) {
                    sp87Log(OneAheadSmallRef.sp87RepickLine(old.id, old.fileSize, 0, "own-group"));
                    continue;
                }
                // The resolver installs the new copy's small-copy chain for this episode: the
                // one in place now goes back whenever the new copy is not kept.
                OneAheadSmallRef.Entry chainBefore = smallRefs.get(old.id);
                OneAheadPlanner.FileRef fr = null;
                String wantLang = !runLang.isEmpty() ? runLang
                        : (t.language == null ? "" : TrackChooser.normalize(t.language));
                try {
                    if (wantLang.isEmpty()) fr = sp87Replace.resolve(old.id, deadHash);
                    else fr = sp87Replace.resolve(old.id, deadHash, wantLang);
                } catch (Throwable ignored) {
                    fr = null;
                }
                if (cross) sp205CrossUsed++;
                else sp87ReplaceUsed++;
                String refused = null;
                OneAheadPlanner.FilePlan rp = null;
                EpisodeFeatures r = null;
                if (fr == null || !(fr.durationSec > 0) || fr.sameFile(target)
                        || (fr.fileSize == old.fileSize && fr.headHash == old.headHash)) {
                    refused = "no-other-family";
                } else {
                    rp = fr.cached
                            ? new OneAheadPlanner.FilePlan(fr, OneAheadPlanner.Mode.FULL,
                                    OneAheadPlanner.slices(fr.durationSec, OneAheadPlanner.Mode.FULL), 0, 0)
                            : OneAheadPlanner.price(fr, OneAheadPlanner.Mode.FULL);
                    if (!fr.cached && rp.estimatedBytes > OneAheadPlanner.FILE_CAP) refused = "too-big";
                }
                if (refused == null) {
                    // The same first window as the copy it replaces (a 120 s prefix stays a prefix).
                    double win = old.head == null ? 0 : old.head.end();
                    if (!(win > 0)) win = OneAheadPlanner.firstHeadSec(fr.durationSec);
                    sp204Hold = true;
                    try {
                        r = obtain(fr.cached ? rp : OneAheadPlanner.seasonHeadPlan(rp, win),
                                newFileBudget(dayBudget, fileBudgets), pins);
                    } catch (Throwable ignored) {
                        r = null;
                    } finally {
                        sp204Hold = false;
                    }
                    logBytes(day, fileBudgets);
                    if (cancelSeen || guard.isCancelled()) {
                        sp87PutBack(old.id, chainBefore, r);
                        return replaced;
                    }
                    if (r == null || r.head == null || r.sameFileAs(old) || sp62Truncated(r, t.duration)) {
                        refused = "read-failed";
                    } else if (cross && !Lang.same(t.language, r.language)) {
                        refused = "other-language"; // SP-205b: the new copy is in another language too: no gain
                    }
                }
                if (refused != null) {
                    sp87PutBack(old.id, chainBefore, r);
                    sp87Log(OneAheadSmallRef.sp87RepickLine(old.id, old.fileSize, 0, refused));
                    continue;
                }
                sp87Log(OneAheadSmallRef.sp87RepickLine(old.id, old.fileSize, r.fileSize, "other-family"));
                // The new copy's own compare says whether the copies were the cause.
                int shared = sp87SharedAfter(t, r, memo);
                sp87Log(OneAheadSmallRef.sp87AfterLine(old.id, shared));
                if (shared == 0 && !cross) {
                    // It shares nothing either: the original stays in its place, and no further
                    // copy is replaced in this job. (SP-205b: in the other-language round the new copy is
                    // kept all the same: a same-language neighbour can still match in a later window, the
                    // other-language one never can.)
                    sp87PutBack(old.id, chainBefore, r);
                    sp87ReplaceUsed = OneAheadSmallRef.SP87_MAX_REPLACE;
                    break;
                }
                refs.set(i, r);
                if (hp >= 0) headPlans.set(hp, rp);
                if (ordered != null && oldPlan != null) {
                    int oi = ordered.indexOf(oldPlan);
                    if (oi >= 0) ordered.set(oi, rp);
                }
                replaced = true;
                if (cross) continue; // SP-205b: each other-language neighbour is judged by itself
                if (shared != 1) break; // not known to share: the copy stays, a second is not justified
            }
        } catch (Throwable ignored) {
            // Fail-soft: the search continues with what is in hand.
        }
        return replaced;
    }

    /**
     * SP-205b: after SP-87's own step, a neighbour that is STILL in another language than the run reads and shares
     * nothing that passes the cross-language bar is replaced by a copy in the run's language, each such neighbour
     * by itself (at most {@link #SP205_MAX_CROSS} a run, beside SP-87's own two). The Rings of Power S1E2 on the
     * TV, 12-11: SP-87 replaced two of three Russian neighbours; one English copy matched the opening, the other
     * was the premiere (no opening there), the third stayed Russian: "only 1 reference". A neighbour in another
     * language can never vote, so replacing it is not a guess. Same mechanics, guards and log lines as SP-87
     * (the resolver, the gate, the same first window); the new copy is kept only when it is in the run's
     * language. Returns true when a copy was replaced (the caller runs the heads detect again).
     */
    boolean sp205ReplaceCrossDead(EpisodeFeatures t, List<EpisodeFeatures> refs,
                                  List<OneAheadPlanner.FilePlan> ordered,
                                  List<OneAheadPlanner.FilePlan> headPlans,
                                  OneAheadPlanner.FileRef target, Detector.PairMemo memo,
                                  List<ByteBudget> fileBudgets, ByteBudget dayBudget,
                                  List<String> pins, String day) {
        sp205CrossRound = true;
        try {
            return sp87ReplaceDeadCopies(t, refs, ordered, headPlans, target, memo, fileBudgets, dayBudget, pins, day);
        } finally {
            sp205CrossRound = false;
        }
    }

    /**
     * SP-87: the new copy is not kept: the episode's small-copy chain as it was before the
     * resolver ran is restored (none before: none again), and the stated length of the copy
     * that was read leaves the list the length gate reads. The neighbour itself, its plan and
     * its place were never changed. Never throws.
     */
    private void sp87PutBack(String episodeId, OneAheadSmallRef.Entry chainBefore, EpisodeFeatures readCopy) {
        try {
            if (episodeId != null) {
                if (chainBefore != null) smallRefs.put(episodeId, chainBefore);
                else smallRefs.remove(episodeId);
            }
            if (readCopy != null && readCopy.duration > 0) readRefDur.remove(Double.valueOf(readCopy.duration));
        } catch (Throwable ignored) {
            // The job goes on with what is in hand.
        }
    }

    /**
     * SP-87: what the pair memo holds about each neighbour's head compare against the playing
     * episode: 1 when a stretch is shared (a candidate was recorded), 0 when the compare was
     * recorded with no candidate at all. A neighbour is absent when its compare is unknown:
     * stricter than the SP-45 test, a compare the memo does not hold is never read as dead, so
     * an evicted entry or one stored under another key can never cause a replacement. Both
     * configs the heads detect runs under are read: the multi-neighbour one and the
     * lone-neighbour one of {@link #headsDetect} (one and the same key under the default
     * factory). Mirrors the detector's usable filter (same file, other language with crossLang
     * off). The memo's hit counters are restored so evidence lines never move. Fail-soft to empty.
     */
    private java.util.Map<String, Integer> sp87SharedStates(EpisodeFeatures t, List<EpisodeFeatures> refs,
                                                            Detector.PairMemo memo) {
        java.util.Map<String, Integer> state = new java.util.HashMap<>();
        try {
            if (t == null || t.head == null || refs == null || memo == null) return state;
            Detector base = detectors.create(false);
            if (base == null || base.cfg == null || base.pairSource != null) return state;
            Detector.Config lone = new Detector.Config();
            lone.minRefs = 1;
            lone.anchorLags = true;
            lone.looseTier = false;
            lone.hashTier = false;
            lone.introMin = EARLY_INNER_MIN_LEN_SEC;
            Detector.Config[] cfgs = {base.cfg, lone};
            int h0 = memo.hits, m0 = memo.misses;
            try {
                for (EpisodeFeatures r : refs) {
                    if (r == null || r.id == null || r.head == null || r.sameFileAs(t)) continue;
                    boolean other = !Lang.same(t.language, r.language);
                    if (other && !base.cfg.crossLang) continue;
                    boolean any = false, recorded = false;
                    for (Detector.Config cfg : cfgs) {
                        int[] passes = cfg.probeEvery > 0 ? new int[]{0, 1} : new int[]{1};
                        for (int p : passes) {
                            List<Detector.Cand> c = memo.get(t.head, r.head, true, p, cfg,
                                    t.fileEnd(), r.fileEnd(), 0, new double[2]);
                            if (c == null) continue; // not recorded under this key: unknown
                            recorded = true;
                            if (!other) {
                                if (!c.isEmpty()) any = true;
                            } else {
                                for (Detector.Cand cand : c) {
                                    if (cand == null || cand.len() < cfg.crossLen) continue;
                                    boolean music = cand.hash ? (cand.mel >= cfg.crossMel && cand.hcov >= cfg.crossCov)
                                            : (cand.ncc >= cfg.nccMin && cand.density >= cfg.densityMin);
                                    if (music) { any = true; break; }
                                }
                            }
                        }
                    }
                    if (recorded) state.put(r.id, any ? 1 : 0);
                }
            } finally {
                memo.hits = h0;
                memo.misses = m0;
            }
        } catch (Throwable ignored) {
            state.clear();
        }
        return state;
    }

    /** SP-87: ids of the neighbours in hand whose compare was recorded with no candidate at all. */
    private List<String> sp87DeadHeads(EpisodeFeatures t, List<EpisodeFeatures> refs, Detector.PairMemo memo) {
        List<String> dead = new ArrayList<>();
        for (java.util.Map.Entry<String, Integer> e : sp87SharedStates(t, refs, memo).entrySet()) {
            if (e.getValue() != null && e.getValue() == 0) dead.add(e.getKey());
        }
        return dead;
    }

    /**
     * SP-87: compares one freshly read copy alone with the playing episode (the strict
     * lone-neighbour compare of the heads detect, which leaves the clip notes of the last full
     * detect alone) and reads the result back from the pair memo: 1 it shares a stretch, 0 it
     * shares nothing, -1 not known. Fail-soft to -1.
     */
    private int sp87SharedAfter(EpisodeFeatures t, EpisodeFeatures copy, Detector.PairMemo memo) {
        try {
            if (t == null || copy == null || copy.id == null || memo == null) return -1;
            sp53StrictSingle(t, copy, memo);
            Integer s = sp87SharedStates(t, java.util.Collections.singletonList(copy), memo).get(copy.id);
            return s == null ? -1 : s;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** SP-87: index of the plan a neighbour in hand was read under (same position first, else by episode). */
    private static int sp87PlanIndex(List<OneAheadPlanner.FilePlan> plans, EpisodeFeatures ref, int at) {
        if (plans == null || ref == null || ref.id == null) return -1;
        if (at >= 0 && at < plans.size() && plans.get(at) != null && plans.get(at).ref != null
                && ref.id.equals(plans.get(at).ref.episodeId)) return at;
        for (int j = 0; j < plans.size(); j++) {
            OneAheadPlanner.FilePlan p = plans.get(j);
            if (p != null && p.ref != null && ref.id.equals(p.ref.episodeId)) return j;
        }
        return -1;
    }

    /** SP-87: url hash of the copy a neighbour's head was read from (the small-copy chain may have
     * moved past the planned one). 0 when unknown. */
    private long sp87ReadUrlHash(EpisodeFeatures ref, OneAheadPlanner.FilePlan plan) {
        try {
            OneAheadSmallRef.Entry e = ref == null || ref.id == null ? null : smallRefs.get(ref.id);
            if (e != null && e.resolved != null && e.resolved.ref != null) return e.resolved.ref.urlHash;
        } catch (Throwable ignored) {
            // Fall through to the planned copy.
        }
        return plan == null || plan.ref == null ? 0L : plan.ref.urlHash;
    }

    private void sp87Log(String line) {
        lastSp87Line = line;
        sp87Lines.add(line);
        safeLog(line);
    }

    /** SP-69a: TorBox backoff for the replacement loop (fail-closed on lookup error). */
    private static boolean sp69aBackedOff() {
        try {
            return app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff();
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** SP-42: log the detector's no-intro explanation (worker threads via safeLog, never the UI
     * thread). Pair + summary lines on every no-intro detect; the run line only once per run. */
    /** SP-190: the last found opening whose assembly was logged (one log per distinct result). */
    private String sp190LastFound;

    /** SP-190 (logging only): how an accepted opening was assembled: the result, one line per neighbour stretch of
     * its group (index, lag, span, score; 's'/'e' = the stretch runs into the start/end of what was read) and the
     * detector's own intro notes. Numbers only: never an id, link or name. */
    private void sp190LogFound(Detector.Result r) {
        Detector.Segment in = introOf(r);
        if (in == null) return;
        List<String> lines = sp190Lines(r, in);
        String sig = lines.toString();
        if (sig.equals(sp190LastFound)) return;
        sp190LastFound = sig;
        for (String l : lines) safeLog(l);
    }

    /** The lines of {@link #sp190LogFound} (pure; at most 1 + 10 + 30 lines). */
    static List<String> sp190Lines(Detector.Result r, Detector.Segment in) {
        List<String> lines = new ArrayList<>();
        lines.add(String.format(java.util.Locale.US, "sp190 found intro=%.1f-%.1f refs=%d gates=%s",
                in.start, in.end, in.refCount, in.gates));
        int m = 0;
        if (in.group != null) for (Detector.Cand c : in.group) {
            if (c == null || m++ >= 10) continue;
            lines.add(String.format(java.util.Locale.US,
                    "sp190 member ref=%d lag=%+.1f span=%.1f-%.1f len=%.1f ncc=%.3f dens=%.3f clip=%s%s",
                    c.ref, c.off, c.start, c.end, c.len(), c.ncc, c.density, c.clipStart ? "s" : "-", c.clipEnd ? "e" : "-"));
        }
        int n = 0;
        if (r != null) for (String s : r.notes) {
            if (s == null || !(s.startsWith("intro group ") || s.startsWith("intro narrowed ") || s.startsWith("intro: "))) continue;
            if (s.contains(" absent from ")) continue; // (review 3) that note names an episode: numbers only here
            if (n++ >= 30) break;
            lines.add("sp190 note " + (s.length() > 200 ? s.substring(0, 200) : s));
        }
        return lines;
    }

    private void logSp42(Detector.Result r) {
        if (r == null || r.sp42 == null) return;
        for (String l : r.sp42) {
            if (l == null || (l.startsWith("sp42 run ") && sp42RunLogged)) continue;
            if (l.startsWith("sp42 run ")) sp42RunLogged = true;
            safeLog(l);
        }
    }

    /** True when the intro ends within the safety margin of the read head window's end (it may be cut). */
    static boolean touchesHeadEnd(Detector.Segment s, double winEnd) {
        return s != null && s.end > winEnd - OneAheadPlanner.HEAD_END_MARGIN_SEC;
    }

    /** True when an early opening agrees with a dropped final cut within the detector edge tolerance. */
    static boolean earlyAgrees(OneAheadResult.Segment cut, Detector.Segment early) {
        return cut != null && early != null
                && Math.abs(cut.start - early.start) <= EARLY_STOP_AGREE_TOL
                && Math.abs(cut.end - early.end) <= EARLY_STOP_AGREE_TOL;
    }

    /**
     * Latest stored detector intro end of the target's season (-1 when none).
     * Same gather the fast pass uses (stored detector intros of other season
     * episodes, playing track language): in production only earlier episodes
     * are stored yet, so the window grows causally; never throws.
     */
    private double seasonStoredMaxEnd(OneAheadPlanner.FileRef target, String lang) {
        double m = seasonStoredMaxEndOrErr(target, lang);
        return m == -2.0 ? -1 : m;
    }

    /** Same lookup as {@link #seasonStoredMaxEnd}, returning -2.0 on storage RuntimeException for fail-closed arming. */
    private double seasonStoredMaxEndOrErr(OneAheadPlanner.FileRef target, String lang) {
        try {
            if (target == null || target.videoId == null) return -1;
            java.util.List<double[]> ns = FastIntro.neighbourIntros(new File(storeDir, "features"),
                    target.videoId, lang == null ? "" : lang);
            double m = -1;
            if (ns != null) for (double[] se : ns)
                if (se != null && se.length >= 2 && se[1] > m) m = se[1];
            return m;
        } catch (RuntimeException bad) {
            return -2.0;
        }
    }

    /** True when extending this file's head still buys room beyond the safety margin. */
    static boolean canExtendHead(EpisodeFeatures e) {
        return e != null && e.head != null
                && OneAheadPlanner.extendedHeadSec(e.duration)
                        > e.head.end() + OneAheadPlanner.HEAD_END_MARGIN_SEC;
    }

    /**
     * SP-39 extension trigger (live-action): touches-end extends as today; a clipped-only
     * failure extends with refs>=2; a plain none-found extends only with all planned refs
     * in hand (never instead of fetching the 3rd reference). Non-live jobs keep
     * {@link #shouldExtendHead} (called by the two post-loop sites when not live).
     */
    static boolean sp39ShouldExtend(Detector.Segment intro, boolean clipped,
                                    int refsInHand, int plannedCount, double winEnd) {
        if (intro != null) return touchesHeadEnd(intro, winEnd);
        if (clipped) return refsInHand >= HEAD_EXTEND_MIN_REFS;
        return plannedCount >= HEAD_EXTEND_MIN_REFS && refsInHand >= plannedCount;
    }

    /** SP-39: real MB per minute of episode, or -1 when unpriceable. */
    static double sp39RealMbPerMin(long fileSize, double durationSec) {
        return OneAheadSmallRef.realMbPerMin(fileSize, durationSec);
    }

    /** SP-39: true when the file's real rate exceeds the 40 MB/min ceiling (remux guard). */
    static boolean sp39DirectHeavy(long fileSize, double durationSec) {
        return OneAheadSmallRef.exceedsCeiling(fileSize, durationSec);
    }

    /**
     * SP-39 playhead gate (pure): extend to newWinEnd only while playback is safely behind.
     * With a live playhead (ms>=0) require playhead < newWinEnd-15s. Otherwise fall back to
     * elapsed wall time since streamPickMs; streamPickMs<=0 counts as elapsed 0 (allows).
     */
    static boolean sp39PlayheadAllows(long playheadMs, long streamPickMs, long nowMs, double newWinEnd) {
        double need = newWinEnd - SP39_PLAYHEAD_SAFETY_SEC;
        if (!(need > 0)) return false;
        if (playheadMs >= 0) return playheadMs < (long) (need * 1000.0);
        long elapsed = streamPickMs > 0 ? nowMs - streamPickMs : 0L;
        if (elapsed < 0) elapsed = 0L;
        return elapsed < (long) (need * 1000.0);
    }

    /** SP-39: resolve gate (pure): stop a step when remaining permits cover fewer than
     * refs+2 (one per file plus headroom for a cache-miss resolve). Kept for the pinned test. */
    static boolean sp39ResolveAllows(int budgetLeft, int refsInHand) {
        return budgetLeft >= refsInHand + 2;
    }

    /** SP-52: link-budget gate (pure): allow when the uncached-resolve budget covers
     * every NOT-cached link plus one spare re-resolve (401/403/404/410). */
    static boolean sp52ResolveAllows(int budgetLeft, int needUncached) {
        // SP-175: every link of the step is in hand: the read asks for no resolve, so an empty budget is no
        // reason to refuse it. A link that dies mid-read gets no re-resolve from the gate (it charges the
        // same budget), and that one file's read fails as a lost neighbour does.
        if (SP175_ENABLED && needUncached <= 0) return true;
        return budgetLeft >= needUncached + 1;
    }

    /** SP-175: kill switch (tests). */
    static volatile boolean SP175_ENABLED = true;

    /** SP-52: per-step link line (numbers only: never a URL, id or name). */
    static String sp52ExtLinksLine(int need, int cached, int budgetLeft, boolean allow) {
        return "sp52 ext-links need=" + need + " cached=" + cached + " budget_left=" + budgetLeft
                + " action=" + (allow ? "read" : "skip");
    }

    /** SP-52: true when no new resolve is needed: urlHash 0, loopback, or the link is
     * still in ResolvedUrlCache via the existing get(url) lookup (no resolve). */
    static boolean sp52LinkCached(OneAheadPlanner.FileRef ref, java.util.Map<Long, String> urlByHash,
                                  app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache cache) {
        if (ref == null || ref.urlHash == 0) return true;
        String url = urlByHash == null ? null : urlByHash.get(ref.urlHash);
        if (url == null || url.isEmpty()) return false;
        try {
            if (app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.isLoopbackUrl(url)) return true;
            app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache c = cache != null ? cache
                    : app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache.shared();
            return c.get(url) != null;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    /** SP-52: count of the step's files whose resolved link is NOT currently cached. */
    static int sp52Need(java.util.List<OneAheadPlanner.FileRef> files, java.util.Map<Long, String> urlByHash,
                        app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache cache) {
        if (files == null || files.isEmpty()) return 0;
        int n = 0;
        for (OneAheadPlanner.FileRef r : files) if (!sp52LinkCached(r, urlByHash, cache)) n++;
        return n;
    }

    /** SP-52b: the ref the extension gate counts for one plan: the fallback release when a
     * small-ref entry resolved to one during the first head read, else the planned ref. Pure. */
    static OneAheadPlanner.FileRef sp52bGateRef(OneAheadPlanner.FilePlan rp,
                                                java.util.Map<String, OneAheadSmallRef.Entry> smallRefs) {
        if (rp == null || rp.ref == null) return null;
        OneAheadSmallRef.Entry se = smallRefs == null ? null : smallRefs.get(rp.ref.episodeId);
        return se != null && se.resolved != null && se.resolved.ref != null ? se.resolved.ref : rp.ref;
    }

    /** SP-39: byte gate (pure): the step's estimate must fit the remaining budget. */
    static boolean sp39BytesAllow(long estBytes, long budgetLeft) {
        return estBytes >= 0 && estBytes <= budgetLeft;
    }

    /** SP-39: true when the in-hand copy is the same file as planned and its real rate
     * exceeds the 40 MB/min ceiling (same-copy heavy files are never extended). */
    static boolean sp39SkipHeavyCopy(long featSize, long featHash, long refSize, long refHash,
                                     double durationSec) {
        boolean sameCopy = featSize == refSize && (refHash == 0 || featHash == refHash);
        return sameCopy && sp39DirectHeavy(featSize, durationSec);
    }

    /** SP-39: estimated bytes of the [from,to) head step at the file's own rate. */
    static long sp39EstBytes(long fileSize, double durationSec, double fromSec, double toSec) {
        if (fileSize <= 0 || !(durationSec > 0) || !(toSec > fromSec)) return 0L;
        double hi = Math.min(toSec, durationSec), lo = Math.max(0.0, fromSec);
        if (!(hi > lo)) return 0L;
        return (long) ((double) fileSize * (hi - lo) / durationSec);
    }

    /** SP-39: true when at least one in-hand reference is under the 40 MB/min ceiling
     * (the light alternative a heavy direct target yields to). Pure. */
    static boolean sp39HasLightRef(List<EpisodeFeatures> refs) {
        if (refs == null) return false;
        for (EpisodeFeatures r : refs) {
            if (r == null) continue;
            if (!sp39DirectHeavy(r.fileSize, r.duration)) return true;
        }
        return false;
    }

    /** SP-39 CFX2: true only when the references may still extend after the target
     * failed to: clipped-only (any intro, touches-end or stale, is target-side) with
     * every member of every clipped intro group ending clear of the target window
     * end (a reference-side clip: the reads end before refHead-lag while the intro
     * sits inside the target head), still requiring at least one E-flagged member.
     * A clip at the target window, or anything unparseable, returns false
     * (break: fail closed). Pure. */
    static boolean sp39RefSideClipOnly(Detector.Segment intro, java.util.List<String> notes, double targetEnd) {
        if (intro != null || !(targetEnd > 0) || notes == null) return false;
        boolean saw = false;
        for (String n : notes) {
            if (n == null || !n.startsWith("intro group ") || !n.contains(": clipped")) continue;
            saw = true;
            int i = 0;
            boolean e = false;
            while ((i = n.indexOf("[r", i)) >= 0) {
                int j = n.indexOf(']', i);
                if (j < 0) return false;
                String m = n.substring(i + 2, j);
                int d = m.indexOf('-');
                if (d < 0) return false;
                boolean isE = m.endsWith("E");
                if (isE) e = true;
                String num = m.substring(d + 1);
                while (num.endsWith("S") || num.endsWith("E")) num = num.substring(0, num.length() - 1);
                double ce;
                try {
                    ce = Double.parseDouble(num);
                } catch (RuntimeException bad) { return false; }
                if (!(ce > 0) || ce > targetEnd - OneAheadPlanner.HEAD_END_MARGIN_SEC) return false;
                i = j + 1;
            }
            if (!e) return false;
        }
        return saw;
    }

    /** SP-56: E-flagged (clip-cut) reference indices in clipped intro-group notes.
     * Null when the notes carry a "reference ... dropped:" line (indices may be
     * shifted) or hold no parseable E member (callers keep all refs). Pure. */
    static java.util.Set<Integer> sp56ClipIndices(java.util.List<String> notes, int refCount) {
        if (notes == null || refCount <= 0) return null;
        for (String n : notes) {
            if (n != null && n.contains("dropped:")) return null;
        }
        java.util.Set<Integer> out = new java.util.HashSet<>();
        for (String n : notes) {
            if (n == null || !n.startsWith("intro group ") || !n.contains(": clipped")) continue;
            int i = 0;
            while ((i = n.indexOf("[r", i)) >= 0) {
                int j = n.indexOf(']', i);
                if (j < 0) return null;
                String m = n.substring(i + 2, j);
                if (m.endsWith("E")) {
                    int sp = m.indexOf(' ');
                    int d = m.indexOf('-');
                    if (d < 0) return null;
                    String idxStr = sp >= 0 ? m.substring(0, sp) : m.substring(0, d);
                    try {
                        int idx = Integer.parseInt(idxStr.trim());
                        if (idx >= 0 && idx < refCount) out.add(idx);
                    } catch (RuntimeException bad) { return null; }
                }
                i = j + 1;
            }
        }
        return out.isEmpty() ? null : out;
    }

    /** SP-56: evidence line for the extension-step clip-side decision (numbers only:
     * never a URL, id or name). clip counts the window-cut (E-flagged) members in the
     * multi-ref snapshot notes; target_end_max is their greatest candidate end. */
    static String sp56Line(java.util.List<String> notes, String action) {
        int clip = 0;
        double max = -1.0;
        if (notes != null) for (String n : notes) {
            if (n == null || !n.startsWith("intro group ") || !n.contains(": clipped")) continue;
            int i = 0;
            while ((i = n.indexOf("[r", i)) >= 0) {
                int j = n.indexOf(']', i);
                if (j < 0) break;
                String m = n.substring(i + 2, j);
                if (m.endsWith("E")) {
                    int d = m.indexOf('-');
                    try {
                        double ce = Double.parseDouble(m.substring(d + 1,
                                m.length() - (m.endsWith("SE") ? 2 : 1)));
                        if (ce > 0) {
                            clip++;
                            if (ce > max) max = ce;
                        }
                    } catch (RuntimeException bad) { /* evidence only: skip */ }
                }
                i = j + 1;
            }
        }
        return "sp56 refside clip=" + clip + " target_end_max="
                + String.format(java.util.Locale.US, "%.1f", max) + " action=" + action;
    }

    /** SP-39 per-extra-read line (numbers and roles only: never a URL, id or name). */
    static String sp39ExtendLine(double stepSec, String who, long bytesMb, long leftMb, String action) {
        return "sp39 extend step=" + Math.round(stepSec) + " who=" + who
                + " bytes=" + bytesMb + " budget_left=" + leftMb + " action=" + action;
    }

    /** SP-39: true when the merged head exceeds the cacheable headSec cap (slice/skip in cacheMerged only). */
    static boolean sp39CacheNeedsSlice(double headEnd, double durationSec) {
        return headEnd > OneAheadPlanner.headSec(durationSec) + 0.5;
    }

    /** SP-39: playhead safety margin (HEAD_END_MARGIN 10 s + 5 s decode) gating each step on the target window. */
    static final double SP39_PLAYHEAD_SAFETY_SEC = OneAheadPlanner.HEAD_END_MARGIN_SEC + 5.0;
    /** SP-39: longest live head step (S3). */
    static final double SP39_STEP_S3 = 600.0;
    /** SP-39 CFX: per-job extension byte cap (under the day budget): the whole
     * extension phase (all steps x all files) stays within ~2 GB, about two full
     * 240 s steps of six files at the 40 MB/min ceiling. Heavy same-copy files
     * skip, so only light copies spend it. */
    static final long SP39_EXT_JOB_CAP = 2_000_000_000L;

    /** SP-39 CFX: end of the next extension read past {@code fromSec} (the window
     * extendHead will actually read: 480 first, then the long-episode tail step).
     * Shared by the step gate and the reader so the two never disagree. */
    static double sp39ReadLimit(double durationSec, double fromSec, boolean allowLate) {
        double limit = allowLate ? OneAheadPlanner.extendedHeadSec(durationSec)
                : Math.min(OneAheadPlanner.extendedHeadSec(durationSec), OneAheadPlanner.HEAD_EXTENDED_SEC);
        return Math.min(limit, durationSec);
    }

    /** SP-90: margin past the matched span end the targeted read covers (10 s). */
    static final double SP90_MARGIN_SEC = 10.0;
    /** SP-90: single-vs-estimate edge agreement (Detector refLoose, fail closed). */
    static final double SP90_AGREE_TOL_SEC = 3.0;
    /** SP-90: kill switch; tests run the same job with it off as today's baseline. */
    static volatile boolean SP90_ENABLED = true;

    /** SP-90: outcome of the targeted window-cut attempt. A null span falls back
     * to today's extension (the probed neighbour stays grown; the pre-probe
     * detect state is restored so the loop resumes exactly like today). */
    static final class Sp90Out {
        final EpisodeFeatures target;
        final Detector.Segment span;
        final Detector.Segment headIntro;
        Sp90Out(EpisodeFeatures t, Detector.Segment s, Detector.Segment h) {
            target = t; span = s; headIntro = h;
        }
    }

    /** SP-90: estimated end of the window-cut span: the longest clipped
     * intro-group span, else the latest-clipped group range. Null when the
     * notes carry no parseable estimate (fail closed). Pure. */
    static double[] sp90EstSpan(java.util.List<String> notes) {
        double[] best = sp69ClippedSpan(notes);
        if (best != null && best[1] > 0) return best;
        if (notes == null) return null;
        double[] any = null;
        for (String n : notes) {
            if (n == null || !n.startsWith("intro group ") || !n.contains(": clipped")) continue;
            double[] se = sp49GroupRange(n);
            if (se == null || !(se[1] > 0)) continue;
            if (any == null || se[1] > any[1]) any = se;
        }
        return any;
    }

    /** SP-90: index of the lightest edge-hitting reference (smallest fileSize, the
     * cheapest read), restricted to {@code only} when non-null. Skips files that
     * cannot grow. -1 when no candidate (fail closed). Pure. */
    static int sp90PickRef(java.util.List<EpisodeFeatures> refs, java.util.Set<Integer> only) {
        if (refs == null) return -1;
        int best = -1;
        long bestSize = Long.MAX_VALUE;
        for (int i = 0; i < refs.size(); i++) {
            if (only != null && !only.contains(i)) continue;
            EpisodeFeatures r = refs.get(i);
            if (r == null || r.head == null || r.fileSize <= 0 || !canExtendHead(r)) continue;
            if (r.fileSize < bestSize) { bestSize = r.fileSize; best = i; }
        }
        return best;
    }

    /** SP-90: one evidence line per targeted attempt (roles and numbers only:
     * never a URL, id or name). */
    static String sp90Line(int refIdx, double fromSec, double toSec, long bytes, boolean settled) {
        return "sp90 targeted-extend who=ref:" + refIdx + " from=" + Math.round(fromSec)
                + " to=" + Math.round(toSec) + " bytes=" + bytes + " settled=" + (settled ? "1" : "0");
    }

    /** SP-90b: the same evidence line for the stand-in's own read (who=standin). */
    static String sp90bStandinLine(double fromSec, double toSec, long bytes, boolean settled) {
        return "sp90 targeted-extend who=standin from=" + Math.round(fromSec)
                + " to=" + Math.round(toSec) + " bytes=" + bytes + " settled=" + (settled ? "1" : "0");
    }

    /** SP-90: neighbour-clock read reach for the picked E-flagged reference.
     * Parses the clipped intro-group notes (same format as {@link #sp56ClipIndices}):
     * inside the clipped group holding {@code r<pick>...E}, any unclipped member
     * (no {@code E} suffix) witnesses the target-clock end, so the remaining length
     * is {@code witnessEnd - memberEnd} and the reach is {@code from + remaining + 10 s}.
     * When every member is cut (or no unclipped witness extends past {@code memberEnd}),
     * the remainder is unknown and the reach is {@code HEAD_SEC} (360 s, the bench rule).
     * Always capped at {@code HEAD_SEC}. Returns {@code NaN} when {@code pick} has no
     * parseable E-flagged entry (fail closed). Pure. */
    static double sp90Reach(java.util.List<String> notes, int pick, double fromSec) {
        if (notes == null || pick < 0 || !(fromSec >= 0)) return Double.NaN;
        for (String n : notes) {
            if (n != null && n.contains("dropped:")) return Double.NaN;
        }
        double bestLen = -1.0, bestEnd = -1.0;
        boolean bestLong = false;
        double bestPickEnd = Double.NaN, bestWitnessEnd = Double.NaN;
        for (String n : notes) {
            if (n == null || !n.startsWith("intro group ") || !n.contains(": clipped")) continue;
            double pickEnd = Double.NaN, unclippedMax = Double.NaN;
            double minS = Double.POSITIVE_INFINITY, maxE = Double.NEGATIVE_INFINITY;
            boolean bad = false;
            int i = 0;
            while ((i = n.indexOf("[r", i)) >= 0) {
                int j = n.indexOf(']', i);
                if (j < 0) { bad = true; break; }
                String m = n.substring(i + 2, j);
                int sp = m.indexOf(' ');
                int d = m.indexOf('-');
                if (sp < 0 || d < sp) { bad = true; break; }
                boolean isE = m.endsWith("E");
                String eStr = m.substring(d + 1);
                while (eStr.endsWith("S") || eStr.endsWith("E")) eStr = eStr.substring(0, eStr.length() - 1);
                int idx;
                double cs, ce;
                try {
                    idx = Integer.parseInt(m.substring(0, sp).trim());
                    cs = Double.parseDouble(m.substring(sp + 1, d).trim());
                    ce = Double.parseDouble(eStr.trim());
                } catch (RuntimeException ex) { bad = true; break; }
                if (!(ce > 0) || cs < 0) { bad = true; break; }
                if (cs < minS) minS = cs;
                if (ce > maxE) maxE = ce;
                if (idx == pick && isE && (Double.isNaN(pickEnd) || ce > pickEnd)) pickEnd = ce;
                if (!isE && (Double.isNaN(unclippedMax) || ce > unclippedMax)) unclippedMax = ce;
                i = j + 1;
            }
            if (bad || Double.isNaN(pickEnd)) continue;
            double len = maxE - minS;
            boolean isLong = len >= EARLY_INNER_MIN_LEN_SEC;
            boolean better = Double.isNaN(bestPickEnd)
                    || (isLong && !bestLong)
                    || (isLong == bestLong && (isLong ? len > bestLen : maxE > bestEnd));
            if (better) {
                bestLong = isLong;
                bestLen = len;
                bestEnd = maxE;
                bestPickEnd = pickEnd;
                bestWitnessEnd = unclippedMax;
            }
        }
        if (Double.isNaN(bestPickEnd)) return Double.NaN;
        double remaining = !Double.isNaN(bestWitnessEnd) ? bestWitnessEnd - bestPickEnd : 0.0;
        double reach = remaining > 0.0 ? fromSec + remaining + SP90_MARGIN_SEC : OneAheadPlanner.HEAD_SEC;
        return Math.min(OneAheadPlanner.HEAD_SEC, reach);
    }

    /** SP-90: today's publish eligibility for a settled span (at least
     * HEAD_EXTEND_MIN_REFS in hand matching the extension loop, tight/inner,
     * clear of the window end by the same margin, prefix-edge, pinned and
     * cleared-pin gates). */
    static boolean sp90Publishable(Detector.Segment intro, EpisodeFeatures t,
            java.util.List<EpisodeFeatures> refs, String pinnedEp, boolean sp77aPinCleared) {
        if (intro == null || t == null || t.head == null
                || refs == null || refs.size() < HEAD_EXTEND_MIN_REFS) return false;
        boolean tight = tightIntro(intro);
        boolean inner = !tight && innerIntro(intro, null);
        if (!tight && !inner) return false;
        if (touchesHeadEnd(intro, t.head.end())) return false;
        if (!sp67cS1AllowPublish(intro, refs)) return false;
        if (!pinnedInHand(refs, pinnedEp)) return false;
        return sp77aClearedOk(sp77aPinCleared, refs, intro, tight, inner);
    }

    /**
     * SP-90: targeted window-cut attempt for the playing path. On a window-cut
     * detect attempt (no intro, but clipped intro groups: the detect
     * reason=window-cut) probe-reads the ONE lightest edge-hitting (E-flagged)
     * neighbour over [its window end, neighbour-mapped span end + 10 s]
     * (capped at 360 s; 360 s when every member is cut), then re-detects. The
     * playing episode is never read: the target is neither probed nor bounded.
     * When the probe confirms the edge under today's settle rules (tight/inner,
     * clear of the window end, prefix-edge, pinned, cleared-pin, limiter re-check)
     * the span publishes; otherwise the caller runs today's extension from the
     * grown heads with the pre-probe detect state restored. Returns null when no
     * attempt applies (not window-cut, gated, unparseable, backed off, skipped
     * read, or cancelled: the caller re-checks cancel). Every attempted probe
     * logs one sp90 targeted-extend line with the measured (not estimated) bytes
     * (also saved to {@link #lastSp90Line}). Never throws.
     */
    private Sp90Out sp90Attempt(EpisodeFeatures t,
            java.util.List<EpisodeFeatures> refs, java.util.List<OneAheadPlanner.FilePlan> headPlans,
            OneAheadPlanner.FileRef targetRef,
            String pinnedEp, boolean sp77aPinCleared, Detector.PairMemo memo, Detector.Segment headIntro,
            java.util.List<ByteBudget> fileBudgets, ByteBudget dayBudget, ByteBudget extBudget,
            java.util.List<String> pins, String day) {
        boolean savedClip = lastHeadsClipped;
        java.util.List<String> savedNotes = new java.util.ArrayList<>(lastHeadsNotes);
        try {
            if (SP90_ENABLED && (cancelSeen || guard.isCancelled() || sp54bCancelled())) return null;
            if (!SP90_ENABLED) return null;
            if (t == null || t.head == null
                    || refs == null || refs.size() < HEAD_EXTEND_MIN_REFS || headPlans == null) return null;
            Detector.Segment cur = headIntro;
            // Window-cut only: no intro, but clipped intro groups (the detect
            // reason=window-cut). A found touching span is not estimated here.
            if (cur != null || !lastHeadsClipped) return null;
            double[] est = sp90EstSpan(lastHeadsNotes);
            if (est == null || !(est[1] > 0)) return null;
            java.util.Set<Integer> clip = sp56ClipIndices(lastHeadsNotes, refs.size());
            if (clip == null) return null;
            int pick = sp90PickRef(refs, clip);
            if (pick < 0 || pick >= refs.size() || pick >= headPlans.size()) return null;
            EpisodeFeatures pr = refs.get(pick);
            if (pr == null || pr.head == null) return null;
            double from = pr.head.end();
            boolean allowLate = OneAheadPlanner.nextHeadSec(t.duration, t.head.end())
                    > OneAheadPlanner.HEAD_EXTENDED_SEC;
            // Neighbour-clock reach: from + (witnessEnd - memberEnd) + 10 s when
            // an unclipped witness gives the remaining length, else 360 s (every
            // member cut, remainder unknown); always capped at 360 s (HEAD_SEC).
            double capTo = sp90Reach(lastHeadsNotes, pick, from);
            if (Double.isNaN(capTo)) return null;
            double probeTo = Math.min(capTo, sp39ReadLimit(pr.duration, from, allowLate));
            if (!(probeTo > from + 0.5)) return null;
            if (est[1] + OneAheadPlanner.HEAD_END_MARGIN_SEC > OneAheadPlanner.HEAD_SEC) return null;
            // SP-52 resolve budget for the single probe read, counted exactly
            // like the step gate. The playing episode is never read here.
            java.util.List<OneAheadPlanner.FileRef> needFiles = new java.util.ArrayList<>();
            if (pick >= 0 && pick < headPlans.size()) {
                OneAheadPlanner.FilePlan hp = headPlans.get(pick);
                if (hp != null) needFiles.add(sp52bGateRef(hp, smallRefs));
            }
            boolean backedOff = true;
            try {
                backedOff = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff();
            } catch (RuntimeException ignored) { backedOff = true; }
            if (backedOff) return null;
            int need;
            try {
                need = sp52Need(needFiles, sp52UrlByHash,
                        app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache.shared());
            } catch (RuntimeException bad) { need = needFiles.size(); }
            int cached = Math.max(0, needFiles.size() - need);
            int left = 0;
            try {
                left = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().budgetLeft();
            } catch (RuntimeException ignored) { left = 0; }
            try { safeLog(sp52ExtLinksLine(need, cached, left, sp52ResolveAllows(left, need))); }
            catch (RuntimeException ignored) { }
            if (!sp52ResolveAllows(left, need)) return null;
            long ph = -1L;
            try {
                AdaptivePace ap = introPace;
                ph = ap == null ? -1L : ap.playheadMs();
            } catch (RuntimeException ignored) { ph = -1L; }
            if (!sp39PlayheadAllows(ph, streamPickMs, System.currentTimeMillis(), probeTo)) return null;
            // Probe: the one neighbour, never the playing episode.
            long b0 = used(fileBudgets);
            EpisodeFeatures after = extendHeadCapped(headPlans.get(pick), pr, allowLate, "ref:" + pick, false,
                    fileBudgets, dayBudget, extBudget, pins, capTo);
            logBytes(day, fileBudgets);
            if (cancelSeen || guard.isCancelled() || sp54bCancelled()) {
                lastHeadsClipped = savedClip;
                lastHeadsNotes = new java.util.ArrayList<>(savedNotes);
                return null;
            }
            boolean grew = after != null && after.head != null && after.head.end() > from + 0.5;
            // A skipped read (backoff, budget, cache-only) leaves the inputs
            // unchanged: no re-detect and no evidence line on stale heads.
            if (!grew) return null;
            refs.set(pick, after);
            Detector.Result again = headsDetect(t, refs, memo);
            if (cancelSeen || guard.isCancelled() || sp54bCancelled()) {
                lastHeadsClipped = savedClip;
                lastHeadsNotes = new java.util.ArrayList<>(savedNotes);
                return null;
            }
            Detector.Segment na = introOf(again);
            cur = na;
            long bytes = used(fileBudgets) - b0;
            if (!sp90Publishable(na, t, refs, pinnedEp, sp77aPinCleared)) {
                lastHeadsClipped = savedClip;
                lastHeadsNotes = new java.util.ArrayList<>(savedNotes);
                lastSp90Line = sp90Line(pick, from, probeTo, bytes, false);
                safeLog(lastSp90Line);
                return new Sp90Out(t, null, headIntro);
            }
            Detector.Segment span0 = na;
            // Same limiter re-check as the extension step: a held edge never publishes.
            Sp53Divert dv = null;
            try {
                dv = sp53DivertRecheck(t, refs, headPlans, span0, t.head.end(), pinnedEp, null, memo,
                        targetRef, fileBudgets, dayBudget, extBudget, pins, day);
            } catch (RuntimeException bad) { dv = null; }
            if (cancelSeen || guard.isCancelled() || sp54bCancelled()) {
                lastHeadsClipped = savedClip;
                lastHeadsNotes = new java.util.ArrayList<>(savedNotes);
                return null;
            }
            if (dv != null && dv.diverted && dv.span == null) {
                lastHeadsClipped = savedClip;
                lastHeadsNotes = new java.util.ArrayList<>(savedNotes);
                lastSp90Line = sp90Line(pick, from, probeTo, bytes, false);
                safeLog(lastSp90Line);
                return new Sp90Out(t, null, headIntro);
            }
            Detector.Segment span = (dv != null && dv.diverted && dv.span != null) ? dv.span : span0;
            // A diverted span replaces the edge: it publishes only under the
            // same settle rules as every other publish path.
            if (dv != null && dv.diverted && dv.span != null
                    && !sp90Publishable(span, t, refs, pinnedEp, sp77aPinCleared)) {
                lastHeadsClipped = savedClip;
                lastHeadsNotes = new java.util.ArrayList<>(savedNotes);
                lastSp90Line = sp90Line(pick, from, probeTo, bytes, false);
                safeLog(lastSp90Line);
                return new Sp90Out(t, null, headIntro);
            }
            lastSp90Line = sp90Line(pick, from, probeTo, bytes, true);
            safeLog(lastSp90Line);
            return new Sp90Out(t, span, cur);
        } catch (RuntimeException bad) {
            try {
                lastHeadsClipped = savedClip;
                lastHeadsNotes = new java.util.ArrayList<>(savedNotes);
            } catch (RuntimeException ignored) { }
            return null;
        }
    }

    /**
     * SP-90b: true when the window-cut span runs into the detect target's own window end.
     * Growing a neighbour cannot settle such a span (a publish needs it clear of that end);
     * only more of the target itself can. {@code est} is {@link #sp90EstSpan}'s span. Pure.
     */
    static boolean sp90bTargetSideCut(double[] est, double targetEnd) {
        return est != null && est.length >= 2 && targetEnd > 0
                && est[1] > targetEnd - OneAheadPlanner.HEAD_END_MARGIN_SEC;
    }

    /**
     * SP-90b: the settle rules of the extension step for a re-detected span: publishable
     * ({@link #sp90Publishable}), then the limiter re-check, and a span the re-check replaced
     * must be publishable again. Returns the span to publish, or null (nothing settled, or the
     * limiter holds it). The caller re-checks cancel.
     */
    private Detector.Segment sp90bSettle(EpisodeFeatures t, List<EpisodeFeatures> refs,
            List<OneAheadPlanner.FilePlan> headPlans, Detector.Segment found, String pinnedEp,
            boolean sp77aPinCleared, Detector.PairMemo memo, OneAheadPlanner.FileRef targetRef,
            List<ByteBudget> fileBudgets, ByteBudget dayBudget, ByteBudget extBudget,
            List<String> pins, String day) {
        if (!sp90Publishable(found, t, refs, pinnedEp, sp77aPinCleared)) return null;
        Sp53Divert dv = null;
        try {
            dv = sp53DivertRecheck(t, refs, headPlans, found, t.head.end(), pinnedEp, null, memo,
                    targetRef, fileBudgets, dayBudget, extBudget, pins, day);
        } catch (RuntimeException bad) { dv = null; }
        if (dv == null || !dv.diverted) return found;
        if (dv.span == null) return null;
        return sp90Publishable(dv.span, t, refs, pinnedEp, sp77aPinCleared) ? dv.span : null;
    }

    /**
     * SP-90b: the SP-90 targeted read on the stand-in path. There a smaller copy of the
     * playing episode stands in for it, so the episode side of the compare is itself a cheap
     * file. Two shapes, both seen on the TV (round ZJ):
     * <ul>
     * <li>The intro sits inside the stand-in's window and a neighbour's read ended while the
     * match was still going (one neighbour re-read 240 to 480 s: 101 MB, 30 s). That is
     * SP-90's neighbour probe, unchanged: {@link #sp90Attempt} with the stand-in as target.</li>
     * <li>The intro runs into the stand-in's own window end (the stand-in and three neighbours
     * re-read to 480 s: 36 s). No neighbour read can settle that. The stand-in alone is read
     * on to 360 s (how much is missing is unknown: the rule of an all-cut group), then the
     * same re-detect and the same settle rules. When that leaves a cut on a neighbour's side
     * only, the neighbour probe follows once.</li>
     * </ul>
     * A span publishes only under the settle rules of the extension step. When nothing settles
     * the caller runs today's steps from the grown heads; after a stand-in probe the first of
     * them is a normal step (stand-in on to 480 s, every neighbour), so it ends where today's
     * first step ends. The playing file itself is never read here. Returns null when the
     * stand-in was not read and no neighbour probe applied. One sp90 targeted-extend line per
     * read (who=standin for the stand-in), kept in {@link #sp90bLines}. Never throws.
     */
    private Sp90Out sp90bAttempt(EpisodeFeatures p, OneAheadPlanner.FilePlan standinPlan,
            List<EpisodeFeatures> refs, List<OneAheadPlanner.FilePlan> headPlans,
            String pinnedEp, boolean sp77aPinCleared, Detector.PairMemo memo, Detector.Segment headIntro,
            List<ByteBudget> fileBudgets, ByteBudget dayBudget, ByteBudget extBudget,
            List<String> pins, String day) {
        EpisodeFeatures cur = p;
        Detector.Segment curIntro = headIntro;
        try {
            if (!SP90_ENABLED || standinPlan == null || standinPlan.ref == null) return null;
            if (cancelSeen || guard.isCancelled() || sp54bCancelled()) return null;
            if (p == null || p.head == null
                    || refs == null || refs.size() < HEAD_EXTEND_MIN_REFS || headPlans == null) return null;
            OneAheadPlanner.FileRef standinRef = standinPlan.ref;
            String mark = lastSp90Line;
            boolean targetSide = headIntro == null && lastHeadsClipped
                    && sp90bTargetSideCut(sp90EstSpan(lastHeadsNotes), p.head.end());
            if (!targetSide) {
                Sp90Out nb = sp90Attempt(p, refs, headPlans, standinRef, pinnedEp, sp77aPinCleared, memo,
                        headIntro, fileBudgets, dayBudget, extBudget, pins, day);
                if (lastSp90Line != null && lastSp90Line != mark) sp90bLines.add(lastSp90Line);
                return nb;
            }
            // The stand-in's own read: from its window end to 360 s, never further.
            double from = p.head.end();
            boolean allowLate = OneAheadPlanner.nextHeadSec(p.duration, from) > OneAheadPlanner.HEAD_EXTENDED_SEC;
            double probeTo = Math.min(OneAheadPlanner.HEAD_SEC, sp39ReadLimit(p.duration, from, allowLate));
            if (!(probeTo > from + 0.5)) return null;
            boolean backedOff = true;
            try {
                backedOff = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff();
            } catch (RuntimeException ignored) { backedOff = true; }
            if (backedOff) return null;
            // SP-52 resolve budget for the one read, counted like the step gate counts its target.
            java.util.List<OneAheadPlanner.FileRef> needFiles = new java.util.ArrayList<>();
            needFiles.add(standinRef);
            int need;
            try {
                need = sp52Need(needFiles, sp52UrlByHash,
                        app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache.shared());
            } catch (RuntimeException bad) { need = needFiles.size(); }
            int cached = Math.max(0, needFiles.size() - need);
            int left = 0;
            try {
                left = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().budgetLeft();
            } catch (RuntimeException ignored) { left = 0; }
            try { safeLog(sp52ExtLinksLine(need, cached, left, sp52ResolveAllows(left, need))); }
            catch (RuntimeException ignored) { }
            if (!sp52ResolveAllows(left, need)) return null;
            long ph = -1L;
            try {
                AdaptivePace ap = introPace;
                ph = ap == null ? -1L : ap.playheadMs();
            } catch (RuntimeException ignored) { ph = -1L; }
            if (!sp39PlayheadAllows(ph, streamPickMs, System.currentTimeMillis(), probeTo)) return null;
            long b0 = used(fileBudgets);
            EpisodeFeatures grown = extendHeadCapped(standinPlan, p, allowLate, "standin", false,
                    fileBudgets, dayBudget, extBudget, pins, OneAheadPlanner.HEAD_SEC);
            logBytes(day, fileBudgets);
            if (cancelSeen || guard.isCancelled() || sp54bCancelled()) return null;
            // A skipped read (backoff, budget, cache-only) changed nothing: today's steps run.
            if (grown == null || grown.head == null || !(grown.head.end() > from + 0.5)) return null;
            cur = grown;
            Detector.Result again = headsDetect(grown, refs, memo);
            if (cancelSeen || guard.isCancelled() || sp54bCancelled()) return new Sp90Out(cur, null, curIntro);
            Detector.Segment na = introOf(again);
            curIntro = na;
            Detector.Segment span = sp90bSettle(grown, refs, headPlans, na, pinnedEp, sp77aPinCleared, memo,
                    standinRef, fileBudgets, dayBudget, extBudget, pins, day);
            if (cancelSeen || guard.isCancelled() || sp54bCancelled()) return new Sp90Out(cur, null, curIntro);
            String line = sp90bStandinLine(from, grown.head.end(), used(fileBudgets) - b0, span != null);
            lastSp90Line = line;
            sp90bLines.add(line);
            safeLog(line);
            if (span != null) return new Sp90Out(grown, span, na);
            // Nothing settled. A cut that is now on a neighbour's side only: the neighbour probe, once.
            if (na == null && lastHeadsClipped
                    && !sp90bTargetSideCut(sp90EstSpan(lastHeadsNotes), grown.head.end())) {
                Sp90Out nb = sp90Attempt(grown, refs, headPlans, standinRef, pinnedEp, sp77aPinCleared, memo,
                        null, fileBudgets, dayBudget, extBudget, pins, day);
                if (lastSp90Line != null && lastSp90Line != line) sp90bLines.add(lastSp90Line);
                if (nb != null && nb.span != null) return new Sp90Out(grown, nb.span, nb.headIntro);
            }
            return new Sp90Out(grown, null, na);
        } catch (RuntimeException bad) {
            // A grown stand-in is kept: today's steps read on from it.
            return cur != p ? new Sp90Out(cur, null, curIntro) : null;
        }
    }

    /** SP-39 per-step gate (backoff + playhead + resolve budget). SP-52: the resolve gate
     * counts only NOT-cached links (via ResolvedUrlCache.get) plus one spare, and logs one
     * sp52 ext-links line per step (no URL). Fail-closed. Returns true to proceed. */
    private boolean sp39StepGate(EpisodeFeatures targetFeat, OneAheadPlanner.FileRef targetRef,
                                 java.util.List<OneAheadPlanner.FilePlan> refPlans, double prevEnd,
                                 ByteBudget dayBudget) {
        double dur = targetFeat == null ? 0 : targetFeat.duration;
        boolean allowLate = OneAheadPlanner.nextHeadSec(dur, prevEnd) > OneAheadPlanner.HEAD_EXTENDED_SEC;
        double stepTo = sp39ReadLimit(dur, prevEnd, allowLate);
        long leftMb0 = 0L;
        try { leftMb0 = dayBudget == null ? 0L : Math.max(0L, dayBudget.remaining() / 1_000_000L); }
        catch (RuntimeException ignored) { leftMb0 = 0L; }
        if (!(stepTo > prevEnd + 0.5)) {
            safeLog(sp39ExtendLine(prevEnd, "target", 0L, leftMb0, "skip:no-room"));
            return false;
        }
        boolean backedOff = true;
        try {
            backedOff = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff();
        } catch (RuntimeException ignored) { backedOff = true; }
        if (backedOff) {
            safeLog(sp39ExtendLine(stepTo, "target", 0L, leftMb0, "skip:backoff"));
            return false;
        }
        long ph = -1L;
        try {
            AdaptivePace p = introPace;
            ph = p == null ? -1L : p.playheadMs();
        } catch (RuntimeException ignored) { ph = -1L; }
        long now = System.currentTimeMillis();
        long sp = streamPickMs;
        long leftMb = 0L;
        try { leftMb = dayBudget == null ? 0L : Math.max(0L, dayBudget.remaining() / 1_000_000L); }
        catch (RuntimeException ignored) { leftMb = 0L; }
        if (!sp39PlayheadAllows(ph, sp, now, stepTo)) {
            safeLog(sp39ExtendLine(stepTo, "target", 0L, leftMb, "skip:playhead"));
            return false;
        }
        int left = 0;
        try {
            left = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().budgetLeft();
        } catch (RuntimeException ignored) { left = 0; }
        java.util.List<OneAheadPlanner.FileRef> sp52Files = new java.util.ArrayList<>();
        if (targetRef != null) sp52Files.add(targetRef);
        if (refPlans != null) for (OneAheadPlanner.FilePlan rp : refPlans) if (rp != null && rp.ref != null) sp52Files.add(sp52bGateRef(rp, smallRefs));
        int need;
        try {
            need = sp52Need(sp52Files, sp52UrlByHash, app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache.shared());
        } catch (RuntimeException ignored) { need = sp52Files.size(); }
        int cached = Math.max(0, sp52Files.size() - need);
        boolean sp52Allow = sp52ResolveAllows(left, need);
        try { safeLog(sp52ExtLinksLine(need, cached, left, sp52Allow)); } catch (RuntimeException ignored) { }
        if (!sp52Allow) {
            safeLog(sp39ExtendLine(stepTo, "target", 0L, leftMb, "skip:resolve-budget"));
            return false;
        }
        return true;
    }

    /** The one decision line of the progressive head read (why=none: delivered, or nothing was
     * found; refs&lt;2: too few references in hand to look; no-room: the window cannot grow). */
    static String headWindowLine(double winEnd, Detector.Segment intro, boolean extend, String why) {
        return String.format(java.util.Locale.US, "head-window first=%d found=%s extend=%s why=%s",
                Math.round(winEnd),
                intro == null ? "none" : String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end),
                extend ? "yes" : "no", why);
    }

    /** SP-76s gate (a): speed ratio from same-episode rows, synchronized on rows. */
    static double sp76RowEvidence(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> rows) {
        if (target == null || target.episodeId == null || !(target.durationSec > 0) || rows == null) return 0;
        List<Double> same = new ArrayList<>();
        try {
            synchronized (rows) {
                for (OneAheadPlanner.FileRef row : rows)
                    if (row != null && target.episodeId.equals(row.episodeId) && row.durationSec > 0)
                        same.add(Double.valueOf(row.durationSec));
            }
        } catch (RuntimeException bad) { return 0; }
        return Sp76SpeedRetry.evidenceRatio(target.durationSec, same);
    }

    /** SP-76s gate (a): combine stand-in probe Result, Late handle, and snapshotted proxyRows. */
    static double sp76ResolveEvidence(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> mergedRows,
            OneAheadProxyProbe.Result probeResult, OneAheadProxyProbe.Late late) {
        if (probeResult != null && probeResult.sp76SpeedRatio != 0) return probeResult.sp76SpeedRatio;
        double lr = late == null ? 0 : late.sp76SpeedRatio();
        return lr != 0 ? lr : sp76RowEvidence(target, mergedRows);
    }

    /** SP-76s / SP-214: memoized resampled head-only ref keyed by original Track identity and ratio slot. */
    private EpisodeFeatures sp76Resampled(EpisodeFeatures x, double dir) {
        if (x == null || x.head == null) return x;
        double scale = 1.0 / dir;
        int slot = Sp76SpeedRetry.ratioSlot(dir);
        if (slot < 0) return Sp76SpeedRetry.resampledRef(x, scale);
        EpisodeFeatures[] slots = sp76Resampled.get(x.head);
        if (slots == null) { slots = new EpisodeFeatures[Sp76SpeedRetry.RATIO_SLOTS]; sp76Resampled.put(x.head, slots); }
        EpisodeFeatures cached = slots[slot];
        if (cached != null) {
            double dur = x.duration > 0 ? x.duration * scale : x.duration;
            double end = x.audioEnd > 0 ? x.audioEnd * scale : x.audioEnd;
            if (Double.doubleToLongBits(cached.duration) == Double.doubleToLongBits(dur)
                    && Double.doubleToLongBits(cached.audioEnd) == Double.doubleToLongBits(end)
                    && cached.eof == x.eof) return cached;
            return new EpisodeFeatures(x.id, x.fileSize, x.headHash, x.language, dur, end,
                    x.finale, cached.head, null, x.langRule, x.eof);
        }
        return slots[slot] = Sp76SpeedRetry.resampledRef(x, scale);
    }

    /** SP-214: drop failed resampled heads for a ratio slot so secondary/blind retries do not hold RAM. */
    private void sp76EvictSlot(List<EpisodeFeatures> hr, double dir) {
        int slot = Sp76SpeedRetry.ratioSlot(dir);
        if (slot < 0 || hr == null) return;
        for (EpisodeFeatures x : hr) {
            if (x == null || x.head == null) continue;
            EpisodeFeatures[] slots = sp76Resampled.get(x.head);
            if (slots != null && slot < slots.length) slots[slot] = null;
        }
    }

    /** SP-76s: ordered key for sp76HeadRetryCache (preserves ref indices for clip notes). */
    private static String sp76RetryKey(EpisodeFeatures ht, List<EpisodeFeatures> hr, Detector d, double evidence) {
        StringBuilder b = new StringBuilder();
        sp58One(b, ht);
        for (EpisodeFeatures x : hr) { b.append('|'); sp58One(b, x); }
        Detector.Config c = d.cfg;
        return b.append('|').append(Double.doubleToLongBits(evidence)).append('|')
                .append(c.minRefs).append(',').append(c.topLags).append(',').append(c.probeEvery)
                .append(',').append(c.anchorLags ? 1 : 0).append(c.looseTier ? 1 : 0).append(c.hashTier ? 1 : 0)
                .append(',').append(Double.doubleToLongBits(c.introMin)).append(',')
                .append(Double.doubleToLongBits(c.introMax)).append('|')
                .append(d.pairSource == null ? 0 : System.identityHashCode(d.pairSource)).toString();
    }

    /** SP-76s: merge a head-only retry intro into base without mutating inputs or wiping credits. */
    static Detector.Result sp76MergeIntro(Detector.Result base, Detector.Result headAlt) {
        Detector.Segment altIntro = introOf(headAlt);
        if (altIntro == null) return base;
        if (base == null) return headAlt;
        Detector.Result merged = new Detector.Result();
        merged.segments.add(altIntro);
        for (Detector.Segment s : base.segments) if (!"intro".equals(s.type)) merged.segments.add(s);
        if (headAlt.notes != null) merged.notes.addAll(headAlt.notes);
        if (base.notes != null) for (String n : base.notes) if (n != null && !n.startsWith("intro")) merged.notes.add(n);
        if (headAlt.sp42 != null) merged.sp42.addAll(headAlt.sp42);
        merged.clipped = headAlt.clipped;
        return merged;
    }

    /** SP-76 / SP-214 memory guard: bytes one direction adds for refs that will be resampled. */
    private long sp76RetryBytes(List<EpisodeFeatures> hr, double dir, boolean[] keepNormal) {
        long kept = 0, buf = 0;
        int slot = Sp76SpeedRetry.ratioSlot(dir);
        for (int i = 0; i < hr.size(); i++) {
            if (keepNormal != null && i < keepNormal.length && keepNormal[i]) continue;
            EpisodeFeatures x = hr.get(i);
            EpisodeFeatures[] slots = sp76Resampled.get(x.head);
            if (slots != null && slot >= 0 && slot < slots.length && slots[slot] != null) continue;
            long m = Math.round(x.head.n / dir);
            kept += m * (x.head.bits() / 8);
            buf = Math.max(buf, m * 4);
        }
        return kept + buf;
    }

    /** SP-214: true when ref already matches target at 1.0x (strict single or base-bound single; memo hit). */
    private boolean sp214RefMatchesNormal(EpisodeFeatures ht, EpisodeFeatures ref, Detector.PairMemo memo) {
        try {
            Detector.Result sr = sp53StrictSingleResult(ht, ref, memo);
            if (sr != null && (introOf(sr) != null || sr.clipped)) return true;
        } catch (RuntimeException bad) { /* keep checking */ }
        try {
            return singleBaseBound(ht, ref, memo) != null;
        } catch (RuntimeException bad) { return false; }
    }

    /** SP-214: true when Detector explicitly vetoed an intro group as a cold-open replay. Pure. */
    private static boolean sp214ReplayVetoed(Detector.Result alt) {
        if (alt == null || alt.notes == null) return false;
        for (String n : alt.notes) if (n != null && n.contains(": replay of ")) return true;
        return false;
    }

    /** SP-214: secondary blind ratios (25/24, 24/23.976) skip heavy landmark hashTier while keeping all waveform+loose gates. */
    private Detector sp76DetectorFor(Detector d, String gate, double dir) {
        if (d == null || d.cfg == null || !d.cfg.hashTier
                || !"all-failed".equals(gate) || !Sp76SpeedRetry.isSecondaryBlind(dir)) {
            return d;
        }
        Detector.Config src = d.cfg;
        Detector.Config c = new Detector.Config();
        c.nccMin = src.nccMin; c.densityMin = src.densityMin; c.refLoose = src.refLoose;
        c.minRefs = src.minRefs; c.topLags = src.topLags;
        c.introMin = src.introMin; c.introMax = src.introMax;
        c.creditsMin = src.creditsMin; c.creditsMax = src.creditsMax;
        c.introAnchorBelow = src.introAnchorBelow;
        c.shortNeedsPremiere = src.shortNeedsPremiere; c.shortYields = src.shortYields;
        c.shortSameSpot = src.shortSameSpot; c.sameSpotStart = src.sameSpotStart; c.sameSpotLag = src.sameSpotLag;
        c.fallback = src.fallback; c.eofPool = src.eofPool;
        c.looseTier = src.looseTier; c.dropInner = src.dropInner;
        c.anchoredFloor = src.anchoredFloor; c.shortCreditsNeed3 = src.shortCreditsNeed3;
        c.shortIntroMax = src.shortIntroMax; c.shortBySupporters = src.shortBySupporters;
        c.dropInnerCredits = src.dropInnerCredits;
        c.stitchGap = src.stitchGap; c.dipDepth = src.dipDepth; c.stitchNcc = src.stitchNcc;
        c.nccLoose = src.nccLoose; c.densityLoose = src.densityLoose; c.looseMinRefs = src.looseMinRefs;
        c.looseInner = src.looseInner; c.looseAfterFail = src.looseAfterFail;
        c.hashTier = false;
        c.dupFrac = src.dupFrac; c.dupOneLag = src.dupOneLag; c.dupHeadConfirm = src.dupHeadConfirm;
        c.probeEvery = src.probeEvery; c.anchorLags = src.anchorLags;
        Detector fast = new Detector(c);
        fast.pairSource = d.pairSource;
        fast.pairMemo = d.pairMemo;
        fast.retryMemo = d.retryMemo;
        return fast;
    }

    /**
     * SP-76 zero story cut: a retry on a stand-in (a file other than the playing target) may publish only when the
     * stand-in's duration was measured and sits inside the proxy duration gate (3 s and 1% of the target); a
     * head-only lock carries no clock rate, so an unproven 4.17% speed gap would shift the span by seconds.
     */
    private boolean sp76StandInUnproven(EpisodeFeatures ht) {
        if (sp76Target == null || ht.fileSize == sp76Target.fileSize) return false;
        double td = sp76Target.durationSec, d = ht.duration;
        if (!(d > 0) || !(td > 0)) return true;
        double diff = Math.abs(d - td);
        return diff > OneAheadProxy.DURATION_GATE_S || diff > 0.01 * td;
    }

    /** SP-76 memory guard: skip the retry (no repeat this run), log one line, the normal result stands. */
    private Detector.Result sp76Skip(EpisodeFeatures ht, List<EpisodeFeatures> hr, String meta, String why) {
        sp76SkipForTest = "sp76 retry skipped why=" + why;
        safeLog(sp76SkipForTest);
        sp76HeadRetryCache.add(new Sp76RetryEntry(ht, hr, meta, null));
        return null;
    }

    /**
     * SP-167: why a blind speed retry (no evidence of another speed) waits, or null when it runs now: at the
     * run's final compare always; before that once, at the first failed compare with SP167_FULL_REFS
     * neighbours; and always once a blind retry of this run has found an opening (the other speed is shown,
     * and the stop rule compares the same heads again with one neighbour less). Pure.
     */
    static String sp167WaitWhy(boolean enabled, boolean lastChance, boolean blindRan, boolean proven, int refs) {
        if (!enabled || lastChance || proven) return null;
        if (refs < SP167_FULL_REFS) return "few-neighbours";
        return blindRan ? "ran-once" : null;
    }

    /** SP-76s: retry a failed unclipped multi-ref head compare at PAL/NTSC speed ratio with recomputed hints. */
    private Detector.Result sp76RetryHeads(EpisodeFeatures ht, List<EpisodeFeatures> hr,
            Detector d, Detector.PairMemo memo) {
        if (ht == null || ht.head == null || hr == null || hr.size() < 2 || d == null) return null;
        for (EpisodeFeatures x : hr) if (x == null || x.head == null) return null;
        double ratio = Sp76SpeedRetry.standInRatio(sp76Evidence, sp76Target, ht);
        String meta = sp76RetryKey(ht, hr, d, ratio);
        for (Sp76RetryEntry e : sp76HeadRetryCache) if (e.matches(ht, hr, meta)) return e.result;
        if (sp76StandInUnproven(ht)) { // a span from a stand-in is published only with its clock proven
            sp76SkipForTest = String.format(java.util.Locale.US, "sp76 retry dropped why=standin-clock-unproven dur=%.1f target=%.1f",
                    ht.duration, sp76Target.durationSec);
            safeLog(sp76SkipForTest);
            sp76HeadRetryCache.add(new Sp76RetryEntry(ht, hr, meta, null));
            return null;
        }
        if (sp54bCancelled()) return null;
        String gate = "evidence";
        double[] dirs;
        if (ratio != 0) {
            dirs = Sp76SpeedRetry.directionsFor(ratio);
        } else {
            // SP-167: without evidence this is a blind try of standard speed ratios. It runs once per run
            // when three neighbours are in hand, and at the final compare; anywhere else it waits, and
            // nothing is remembered so the last chance still asks.
            String wait167 = sp167WaitWhy(SP167_ENABLED, sp167LastChance, sp167BlindRan, sp167Proven, hr.size());
            if (wait167 != null) {
                sp167Waits++;
                String line167 = "sp167 speed-retry waits why=" + wait167 + " refs=" + hr.size();
                if (!line167.equals(sp167LineForTest)) { sp167LineForTest = line167; safeLog(line167); }
                return null;
            }
            gate = "all-failed";
            dirs = Sp76SpeedRetry.directionsFor(0);
        }
        // SP-214: detect refs that already match at 1.0x so mixed-speed sets keep those refs unscaled
        // instead of aborting on 1 matched ref (Doctor Who S1E4 / Office mixed) or breaking them.
        boolean[] keepNormal = new boolean[hr.size()];
        int normalMatched = 0;
        for (int i = 0; i < hr.size(); i++) {
            if (sp54bCancelled()) return null;
            if (sp214RefMatchesNormal(ht, hr.get(i), memo)) {
                keepNormal[i] = true;
                normalMatched++;
            }
        }
        if (normalMatched >= hr.size() || (ratio == 0 && normalMatched >= 2)) {
            sp76HeadRetryCache.add(new Sp76RetryEntry(ht, hr, meta, null));
            return null;
        }
        if (ratio == 0 && !sp167LastChance) sp167BlindRan = true; // SP-167: the one early blind retry of this run
        Detector.Result clippedFallback = null;
        for (double dir : dirs) {
            if (sp54bCancelled()) return null;
            long dirT0 = System.currentTimeMillis();
            Detector.Result alt;
            try {
                long need = sp76RetryBytes(hr, dir, keepNormal);
                if (!sp76HeapFits.test(need)) {
                    if (clippedFallback != null) {
                        sp76SkipForTest = "sp76 retry skipped why=heap need_mb=" + (need >> 20);
                        safeLog(sp76SkipForTest);
                        sp76HeadRetryCache.add(new Sp76RetryEntry(ht, hr, meta, clippedFallback));
                        return clippedFallback;
                    }
                    return sp76Skip(ht, hr, meta, "heap need_mb=" + (need >> 20));
                }
                if (sp76RetryHookForTest != null) sp76RetryHookForTest.run();
                List<EpisodeFeatures> rhr = new ArrayList<>(hr.size());
                for (int i = 0; i < hr.size(); i++) {
                    EpisodeFeatures x = hr.get(i);
                    rhr.add(keepNormal[i] ? x : sp76Resampled(x, dir));
                }
                Detector runDet = sp76DetectorFor(d, gate, dir);
                try {
                    alt = runDet.detect(ht, rhr, hintPass(ht, rhr, memo));
                    sp76RunsForTest++;
                } catch (RuntimeException bad) {
                    if ("all-failed".equals(gate) && Sp76SpeedRetry.isSecondaryBlind(dir)) sp76EvictSlot(hr, dir);
                    continue;
                }
            } catch (OutOfMemoryError oom) {
                sp76Resampled.clear(); // drop the resampled heads; the normal result stands
                return sp76Skip(ht, hr, meta, "oom");
            }
            Detector.Segment intro = introOf(alt);
            safeLog(Sp76SpeedRetry.logLine(ht.id, dir, gate, intro, System.currentTimeMillis() - dirT0));
            if (intro != null) {
                if ("all-failed".equals(gate)) sp167Proven = true; // SP-167: the other speed is shown for this run
                sp76HeadRetryCache.add(new Sp76RetryEntry(ht, hr, meta, alt));
                return alt;
            }
            if (alt != null && alt.clipped && clippedFallback == null) {
                clippedFallback = alt;
            } else {
                if ("all-failed".equals(gate) && Sp76SpeedRetry.isSecondaryBlind(dir)) {
                    sp76EvictSlot(hr, dir);
                }
                // SP-214 zero story cut (b4a): if Detector explicitly vetoed a candidate as a cold-open
                // replay at this speed ratio, stop here instead of trying a 0.10%-off ratio whose empty
                // hints would bypass isReplay.
                if (sp214ReplayVetoed(alt)) break;
            }
        }
        if (!sp54bCancelled()) sp76HeadRetryCache.add(new Sp76RetryEntry(ht, hr, meta, clippedFallback));
        return clippedFallback;
    }

    /** SP-76s: full-features compare with head-only PAL/NTSC retry preserving detected credits. */
    private Detector.Result sp76StopDetect(Detector stopDetector, EpisodeFeatures t,
            List<EpisodeFeatures> refs, java.util.Map<String, double[]> hints, Detector.PairMemo memo) {
        return sp76StopRetry(stopDetector.detect(t, refs, hints), stopDetector, t, refs, memo);
    }

    /** SP-76s retry half of sp76StopDetect (SP-167: the final compare also runs it over a remembered result). */
    private Detector.Result sp76StopRetry(Detector.Result r, Detector stopDetector, EpisodeFeatures t,
            List<EpisodeFeatures> refs, Detector.PairMemo memo) {
        if (r != null && introOf(r) == null && !r.clipped && refs != null && refs.size() >= 2) {
            Detector.Result alt = null;
            try {
                List<EpisodeFeatures> hr = new ArrayList<>(refs.size());
                for (EpisodeFeatures ref : refs) hr.add(headOnly(ref));
                alt = sp76RetryHeads(headOnly(t), hr, stopDetector, memo);
            } catch (RuntimeException bad) { alt = null; }
            if (alt != null && introOf(alt) != null) r = sp76MergeIntro(r, alt);
        }
        return r;
    }

    /**
     * Intro detection on head windows only: the same Detector over tail-null views, so the
     * duplicate rule uses its head clause alone (the tail clause is judged again by the full
     * detect, which may still replace the early intro). Credits are not attempted.
     */
    private Detector.Result headsDetect(EpisodeFeatures t, List<EpisodeFeatures> refs, Detector.PairMemo memo) {
        List<EpisodeFeatures> hr = new ArrayList<>();
        for (EpisodeFeatures r : refs) hr.add(headOnly(r));
        EpisodeFeatures ht = headOnly(t);
        Detector base = detectors.create(false);
        Detector d = base;
        if (hr.size() == 1 && EARLY_PUBLISH_MIN_REFS <= 1) {
            Detector.Config c = new Detector.Config();
            c.minRefs = 1;
            c.anchorLags = true;
            c.looseTier = false;
            c.hashTier = false;
            c.introMin = EARLY_INNER_MIN_LEN_SEC;
            d = new Detector(c);
            d.pairSource = base.pairSource;
        }
        d.pairMemo = memo;
        d.retryMemo = retryForRun;
        long t0 = System.nanoTime(); int[] rm0 = new int[]{retryForRun.hits, retryForRun.misses};
        java.util.Map<String, double[]> hints = hintPass(ht, hr, memo); boolean hh = lastHintHit;
        Detector.Result r = d.detect(ht, hr, hints);
        // SP-76s: a failed (unclipped) multi-ref neighbour compare is retried once with the
        // neighbours resampled at the PAL/NTSC ratio (same detector, rules, recomputed hints
        // and publish gate; the normal compare above always ran first). Retains clipped retry
        // results so SP-39/SP-56 lastHeadsClipped / lastHeadsNotes trigger ref-side extension.
        // SP-285: a BLIND retry (no speed evidence) waits for the final compare (sp76StopDetect / sp76StopRetry,
        // SP-167 last chance); one backed by evidence runs here as before (its clipped result drives SP-56).
        if (r != null && introOf(r) == null && !r.clipped && hr.size() >= 2) {
            if (SP285_ENABLED && Sp76SpeedRetry.standInRatio(sp76Evidence, sp76Target, ht) == 0) {
                sp285SkipsForTest++;
                safeLog("sp285 head speed-retry skipped refs=" + hr.size() + " evidence=none");
            } else {
                Detector.Result alt = sp76RetryHeads(ht, hr, d, memo);
                if (alt != null && (introOf(alt) != null || alt.clipped)) r = alt;
            }
        }
        // SP-56: snapshot only multi-ref results. The singleton probes (SP-49 minRefs=1
        // singles here and in the ext loop, plus any future SP-53 singles) run through
        // this same method and must not overwrite the clip decision the step reads.
        if (refs.size() >= 2) {
            lastHeadsClipped = r != null && r.clipped;
            lastHeadsNotes = r != null && r.notes != null
                    ? new java.util.ArrayList<>(r.notes) : new java.util.ArrayList<>();
        }
        sp41nLog((System.nanoTime() - t0) / 1000000L, hintWord(hints, hh), retryForRun, rm0);
        if (hr.size() >= 2) { sp170PendingRefs = hr; sp170PendingFor = sp76Target; } // SP-170: for the shadow after a publish
        return r;
    }

    /** One reference alone under the base bounds (1-ref Detector, base intro floor and
     * tiers): re-verifies a neighbour the strict 1-ref config of headsDetect calls
     * silent. A short, loose/hash-only, or head-window-truncated match still counts
     * as disagreeing, so it can never authorize a lone single. Same factory pair
     * source, memos and hints as headsDetect (a lone ref still draws empty hints). */
    private Detector.Segment singleBaseBound(EpisodeFeatures t, EpisodeFeatures ref, Detector.PairMemo memo) {
        Detector base = detectors.create(false);
        Detector.Config c = new Detector.Config();
        c.minRefs = 1;
        c.anchorLags = true;
        c.introMin = new Detector.Config().introMin;
        Detector d = new Detector(c);
        d.pairSource = base.pairSource;
        d.pairMemo = memo;
        d.retryMemo = retryForRun;
        EpisodeFeatures ht = headOnly(t);
        List<EpisodeFeatures> hr = java.util.Collections.singletonList(headOnly(ref));
        return introOf(d.detect(ht, hr, hintPass(ht, hr, memo)));
    }

    /** SP-53: full Result of one reference alone under the strict 1-ref heads config, without
     * touching {@code lastHeadsClipped}/{@code lastHeadsNotes}. Shared with SP-76s all-failed gate. */
    private Detector.Result sp53StrictSingleResult(EpisodeFeatures t, EpisodeFeatures ref,
            Detector.PairMemo memo) {
        Detector base = detectors.create(false);
        Detector.Config c = new Detector.Config();
        c.minRefs = 1;
        c.anchorLags = true;
        c.looseTier = false;
        c.hashTier = false;
        c.introMin = EARLY_INNER_MIN_LEN_SEC;
        Detector d = new Detector(c);
        d.pairSource = base.pairSource;
        d.pairMemo = memo;
        d.retryMemo = retryForRun;
        EpisodeFeatures ht = headOnly(t);
        List<EpisodeFeatures> hr = java.util.Collections.singletonList(headOnly(ref));
        return d.detect(ht, hr, hintPass(ht, hr, memo));
    }

    /** SP-53: one reference alone under the strict 1-ref heads config, without
     * touching {@code lastHeadsClipped}/{@code lastHeadsNotes}. Same config as
     * the single-ref branch of {@link #headsDetect} (minRefs 1, no loose/hash
     * tiers, inner floor); the direct {@code d.detect} path, as
     * {@link #singleBaseBound} does. */
    private Detector.Segment sp53StrictSingle(EpisodeFeatures t, EpisodeFeatures ref,
            Detector.PairMemo memo) {
        return introOf(sp53StrictSingleResult(t, ref, memo));
    }

    /** SP-53: true when the supporting ref itself is clear of its own head end
     * (a span touching the supporter's own window end is window-cut for that
     * supporter). Pure. */
    static boolean sp53SupClear(java.util.List<EpisodeFeatures> refs, int refIdx,
            Detector.Segment span) {
        if (span == null || refs == null || refIdx < 0 || refIdx >= refs.size()) return false;
        EpisodeFeatures sup = refs.get(refIdx);
        if (sup == null || sup.head == null) return false;
        return !touchesHeadEnd(span, sup.head.end())
                || (sup.duration > 0 && sup.head.end() >= sup.duration - 0.5);
    }

    /** SP-53: true when a ref with this episode id is already in hand. Pure. */
    static boolean sp53RefsContainId(java.util.List<EpisodeFeatures> refs, String episodeId) {
        if (refs == null || episodeId == null) return false;
        for (EpisodeFeatures r : refs) if (r != null && episodeId.equals(r.id)) return true;
        return false;
    }

    /** SP-53: one shared lazy canonical SP-49 decision for the proxy-heads,
     * proxy-ext and next-early sites (no drift). Guards {@code refs.size() >= 2},
     * builds strict singles via the side-effect-free path, pre-checks with an
     * empty wide list, then verifies with the base-bounds wide list both when
     * the pre-check would publish AND when it holds only on the pin
     * ({@code skip:pinned}: a short/loose/hash-only premiere match still counts
     * as disagreeing). Never touches {@code lastHeadsClipped}/{@code lastHeadsNotes}. */
    private Sp49Decision sp53LazyDecide(EpisodeFeatures t, java.util.List<EpisodeFeatures> refs,
            Detector.Result base, double winEnd, String pinnedEp, Detector.PairMemo memo) {
        if (refs == null || refs.size() < 2) {
            return new Sp49Decision(false, -1, null, "skip:notes");
        }
        List<Detector.Segment> singles = new ArrayList<>();
        for (EpisodeFeatures sr : refs) singles.add(sp53StrictSingle(t, sr, memo));
        Sp49Decision d = sp49Decide(base, singles, winEnd, refs, pinnedEp,
                java.util.Collections.<Detector.Segment>emptyList());
        if (d.publish || "skip:pinned".equals(d.action)) {
            List<Detector.Segment> wide = new ArrayList<>();
            for (EpisodeFeatures sr : refs) wide.add(singleBaseBound(t, sr, memo));
            d = sp49Decide(base, singles, winEnd, refs, pinnedEp, wide);
        }
        return d;
    }

    /** SP-69b: seed the window-cut extension from 1-ref evidence. When no intro is
     * in hand and no multi-ref clip was recorded, every in-hand reference that
     * can still grow gets one strict 1-ref detect; a strong span rejected only
     * by the window ({@link #sp69ClippedSpan}) seeds {@code lastHeadsClipped} and
     * a copy of its notes with the member index remapped to the ref's position,
     * so the existing SP-56 refs-only machinery extends exactly the cut refs
     * (and the target when the clip sits at the target head end, via the
     * existing {@code sp39RefSideClipOnly} read of the seeded notes). Returns
     * true when at least one ref was seeded. Never throws. */
    private boolean sp69SeedWindowCut(EpisodeFeatures t, java.util.List<EpisodeFeatures> refs,
            Detector.PairMemo memo) {
        // SP-53b/69b round 3: the singleton probes below must never leak 1-ref
        // state — restore the last multi-ref clip decision whenever no ref seeds
        // (and on any exception; the seeded path keeps its notes by design).
        boolean savedClip = lastHeadsClipped;
        java.util.List<String> savedNotes = lastHeadsNotes;
        boolean seeded = false;
        try {
            if (t == null || t.head == null || refs == null || refs.isEmpty() || memo == null) return false;
            if (lastHeadsClipped) return false;
            double seedS = -1, seedE = -1;
            List<String> seed = new ArrayList<>();
            for (int i = 0; i < refs.size(); i++) {
                EpisodeFeatures sr = refs.get(i);
                if (sr == null || sr.head == null || !canExtendHead(sr)) continue;
                Detector.Result one;
                try {
                    one = headsDetect(t, java.util.Collections.singletonList(sr), memo);
                } catch (RuntimeException bad) {
                    continue;
                }
                if (one == null || introOf(one) != null || one.notes == null) continue;
                double[] span = sp69ClippedSpan(one.notes);
                if (span == null) continue;
                for (String n : one.notes) {
                    if (n == null || !n.startsWith("intro group ") || !n.contains(": clipped")) continue;
                    double[] se = sp49GroupRange(n);
                    if (se == null || Math.abs(se[0] - span[0]) > 0.05
                            || Math.abs(se[1] - span[1]) > 0.05) continue;
                    seed.add(n.replace("[r0 ", "[r" + i + " "));
                    if (seedS < 0) { seedS = span[0]; seedE = span[1]; }
                }
            }
            if (seed.isEmpty()) return false;
            lastHeadsClipped = true;
            lastHeadsNotes = new ArrayList<>(seed);
            safeLog("sp69 window-cut refs=" + refs.size() + " span="
                    + String.format(java.util.Locale.US, "%.1f-%.1f", seedS, seedE)
                    + " action=force-extend");
            seeded = true;
            return true;
        } catch (RuntimeException bad) {
            return false;
        } finally {
            if (!seeded) { lastHeadsClipped = savedClip; lastHeadsNotes = savedNotes; }
        }
    }

    /** SP-53b/69: the job's one extension budget (SP39_EXT_JOB_CAP). */
    private ByteBudget sp53JobBudget(ByteBudget dayBudget) {
        if (sp53JobExt == null) sp53JobExt = new ByteBudget(SP39_EXT_JOB_CAP, 0, dayBudget);
        return sp53JobExt;
    }

    /** SP-53b: one hold line for every divert hold site (never stored). */
    private static void sp53LogHold(Detector.Segment intro, int refs, long eh0) {
        String s = intro == null ? "none" : String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
        safeLog("detect-early intro=" + s + " ms=" + (System.currentTimeMillis() - eh0) + " refs=" + refs + " held=divert");
    }

    /** SP-53b: extend the limiting neighbour(s) one bounded step and re-run the heads
     * detect. An already-diverted limiter is never re-extended (still disagreeing =
     * HOLD, zero extra reads). PASS publishes C as today; cover publishes. */
    private Sp53Divert sp53DivertRecheck(EpisodeFeatures t, java.util.List<EpisodeFeatures> refs,
            java.util.List<OneAheadPlanner.FilePlan> headPlans,
            Detector.Segment confirm, double winEnd, String pinnedEp, Detector.Segment prev,
            Detector.PairMemo memo, OneAheadPlanner.FileRef targetRef,
            java.util.List<ByteBudget> fileBudgets, ByteBudget dayBudget, ByteBudget extBudget,
            java.util.List<String> pins, String day) {
        Sp53Divert pass = new Sp53Divert(false, null);
        boolean grew = false, held = false;
        try {
            if (t == null || t.head == null || refs == null || refs.size() < 2 || memo == null) return pass;
            if (confirm == null) return pass;
            List<Detector.Segment> singles = new ArrayList<>();
            for (EpisodeFeatures sr : refs) {
                try {
                    singles.add(sp53StrictSingle(t, sr, memo));
                } catch (RuntimeException bad) {
                    singles.add(null);
                }
            }
            Detector.Segment single = null;
            int singleIdx = -1;
            for (int i = 0; i < singles.size(); i++) {
                Detector.Segment s = singles.get(i);
                if (!sp53TightSingle(s, winEnd)) continue;
                if (Math.abs(s.start - confirm.start) > EARLY_STOP_EDGE_TOL) continue;
                if (!(s.end > confirm.end + EARLY_STOP_EDGE_TOL)) continue;
                if (single == null || s.end > single.end) { single = s; singleIdx = i; }
            }
            if (single == null || !sp53ShrinkDivert(single, confirm, winEnd)) return pass;
            int first = sp53ShortLimiter(singles, single, confirm);
            java.util.Set<Integer> limiters = (first >= 0 && first != singleIdx)
                    ? sp53LimiterSet(singles, single, singleIdx, confirm)
                    : new java.util.HashSet<Integer>();
            if (limiters.isEmpty()) return pass;
            // SP-53b/69b round 3: a HOLD stays a hold. Already-diverted limiters
            // need zero reads, so they are scored before the step gate; the gate
            // applies only to limiters not yet diverted, and a cancel holds too.
            java.util.Set<Integer> fresh = new java.util.HashSet<>();
            for (int i : limiters) {
                if (i < 0 || i >= refs.size()) continue;
                EpisodeFeatures before = refs.get(i);
                if (before == null || before.head == null) continue;
                if (before.id != null && sp53DivertedIds.contains(before.id)) { held = true; continue; }
                fresh.add(i);
            }
            if (cancelSeen || guard.isCancelled()) return new Sp53Divert(true, null);
            if (!fresh.isEmpty() && headPlans != null && targetRef != null && dayBudget != null
                    && !sp39StepGate(t, targetRef, headPlans, t.head.end(), dayBudget))
                return held ? new Sp53Divert(true, null) : pass;
            for (int i : fresh) {
                if (cancelSeen || guard.isCancelled()) return new Sp53Divert(true, null);
                if (i < 0 || i >= refs.size()) continue;
                EpisodeFeatures before = refs.get(i);
                if (before == null || before.head == null) continue;
                if (before.id != null && sp53DivertedIds.contains(before.id)) { held = true; continue; }
                OneAheadPlanner.FilePlan rp = sp53PlanFor(headPlans, before.id);
                if (rp == null || rp.ref == null) continue;
                boolean allowLate = OneAheadPlanner.nextHeadSec(before.duration, before.head.end()) > OneAheadPlanner.HEAD_EXTENDED_SEC;
                EpisodeFeatures after = extendHead(rp, before, allowLate, "ref:" + i, false,
                        fileBudgets, dayBudget, extBudget, pins);
                if (after != null && after.head != null && after.head.end() > before.head.end() + 0.5) {
                    refs.set(i, after);
                    if (after.id != null) sp53DivertedIds.add(after.id);
                    grew = true;
                }
                logBytes(day, fileBudgets);
            }
            // SP-53b/69b round 4 blocker: a cancel landing DURING extendHead leaves
            // grew == false; hold before the !grew line so no caller sees pass.
            if (cancelSeen || guard.isCancelled()) return new Sp53Divert(true, null);
            if (!grew) {
                // SP-296: if every limiter was already extended earlier and the remaining
                // end shortfall is minor (<= 6 s, >= 85% coverage), do not keep holding.
                if (held && fresh.isEmpty() && sp296ConfirmedEndOk(single, confirm)) return pass;
                return held ? new Sp53Divert(true, null) : pass;
            }
            if (cancelSeen || guard.isCancelled()) return new Sp53Divert(true, null);
            Detector.Result again;
            try {
                again = headsDetect(t, refs, memo);
            } catch (RuntimeException bad) {
                return (held || grew) ? new Sp53Divert(true, null) : pass;
            }
            Detector.Segment n = introOf(again);
            boolean sp296StrictEnd = n != null && n.end >= single.end - EARLY_STOP_EDGE_TOL;
            boolean sp296MinorEnd = false;
            if (n != null && !sp296StrictEnd && sp296ConfirmedEndOk(single, n)) {
                // Verify every pre- and post-extension limiter was actually extended (PairMemo hits).
                boolean allConfirmed = true;
                for (int i : limiters) {
                    EpisodeFeatures rf = (i >= 0 && i < refs.size()) ? refs.get(i) : null;
                    if (rf == null || rf.id == null || !sp53DivertedIds.contains(rf.id)) {
                        allConfirmed = false;
                        break;
                    }
                }
                if (allConfirmed) {
                    List<Detector.Segment> postSingles = new ArrayList<>();
                    for (EpisodeFeatures sr : refs) {
                        try {
                            postSingles.add(sp53StrictSingle(t, sr, memo));
                        } catch (RuntimeException bad) {
                            postSingles.add(null);
                        }
                    }
                    java.util.Set<Integer> postLimiters = sp53LimiterSet(postSingles, single, singleIdx, n);
                    for (int i : postLimiters) {
                        EpisodeFeatures rf = (i >= 0 && i < refs.size()) ? refs.get(i) : null;
                        if (rf == null || rf.id == null || !sp53DivertedIds.contains(rf.id)) {
                            allConfirmed = false;
                            break;
                        }
                    }
                }
                sp296MinorEnd = allConfirmed;
            }
            boolean ok = n != null && (tightIntro(n) || innerIntro(n, prev))
                    && !touchesHeadEnd(n, winEnd) && pinnedInHand(refs, pinnedEp)
                    && Math.abs(n.start - single.start) <= EARLY_INNER_STABLE_TOL_SEC
                    && (sp296StrictEnd || sp296MinorEnd);
            if (ok && sp296MinorEnd) {
                safeLog(String.format(java.util.Locale.US,
                        "sp296 confirmed-end-accept span=%.1f-%.1f single_end=%.1f gap=%.1f refs=%d",
                        n.start, n.end, single.end, single.end - n.end, n.refCount));
            }
            if (!ok) logSp42(again);
            return new Sp53Divert(true, ok ? n : null);
        } catch (RuntimeException bad) {
            return (held || grew) ? new Sp53Divert(true, null) : pass;
        }
    }

    /** Stores the early intro alone (the final save overwrites the same result file). Never throws. */
    private void storeEarlyIntro(OneAheadPlanner.FileRef target, EpisodeFeatures t, Detector.Segment intro) {
        storeEarlyIntro(target, t, intro, OneAheadResult.SOURCE);
    }

    /** SP-77f: early identical-opening (0:00) prefix check inside the playing-episode heads phase. */
    private Detector.Segment sp77fTryEarlyPrefix(OneAheadPlanner.FileRef target, EpisodeFeatures t,
                                                 List<EpisodeFeatures> refs, boolean canGrowHeads,
                                                 boolean moreRefsPossible, boolean pinnedReady,
                                                 Detector.Result detRes, double winEnd) {
        if (!playingEpisode || fastSeg != null || fastEarlyDelivered || fastHitStoredThisRun
                || earlyStoredThisRun || sp54bCancelled()) return null;
        if (detRes != null && introOf(detRes) != null) return null;
        long eh0 = System.currentTimeMillis();
        double prefixEdgeSec = sp67cS1RefPrefixEdge(refs);
        PrefixMatcher.EarlyDecision dec = PrefixMatcher.decideEarly(
                t, refs, prefixEdgeSec, canGrowHeads, moreRefsPossible, pinnedReady, detRes);
        if (dec.publish() && !sp67cS1AllowPublish(dec.end, refs)) {
            dec = canGrowHeads ? PrefixMatcher.EarlyDecision.waitSpan(dec.start, dec.end, dec.usable, dec.supporters)
                    : PrefixMatcher.EarlyDecision.refuseSpan(dec.start, dec.end, dec.usable, dec.supporters, "touches-end");
        }
        String log = dec.logLine(target == null ? "-" : target.videoId, refs == null ? 0 : refs.size(), eh0 - runStartMs);
        sp77fLogs.add(log);
        safeLog(log);
        if (!dec.publish()) return null;
        Detector.Segment seg = dec.toSegment();
        if (!sp67cS1AllowPublish(seg, refs)) return null;
        storeEarlyIntro(target, t, seg, PrefixMatcher.SOURCE);
        String line = detectEarlyLine(seg, System.currentTimeMillis() - eh0, refs == null ? 0 : refs.size(), false);
        lastEarlyPublishLog = line;
        safeLog(line);
        safeLog(headWindowLine(winEnd, seg, false, "none"));
        if (lastEarlyStored && earlyIntroSink != null && target != null) earlyIntroSink.onEarlyIntro(target.videoId);
        return seg;
    }

    /**
     * SP-41h5: the playing job's heads-first phase ended (intro published or not). Signals once
     * so N+1's preparation starts within ~2 min on a first-time show, and logs the TV-timeable
     * line. Never throws; a cancelled run stays silent.
     */
    private void fireHeadsDone(OneAheadPlanner.FileRef target, Detector.Segment earlyIntro) {
        try {
            if (!playingEpisode || headsDoneFired || cancelSeen || target == null) return;
            headsDoneFired = true;
            boolean intro = earlyIntro != null;
            long afterMs = Math.max(0L, System.currentTimeMillis() - runStartMs);
            safeLog("sp41h2 heads-done vid=" + target.videoId + " after_ms=" + afterMs
                    + " intro=" + (intro ? "yes" : "no"));
            HeadsDoneSink s = headsDoneSink;
            if (s != null && !sp202WindowSignalled) s.onHeadsDone(target.videoId, intro);
        } catch (Throwable ignored) { /* the signal is scheduling-only */ }
    }

    /**
     * SP-202: the first head window of the playing job is decided (an opening is published, or
     * the search goes on to the extension reads and the tails). The settle signal goes out here,
     * once, so N+1's preparation is queued while this job still works: the queued job is what the
     * later optional steps yield to. The "sp41h2 heads-done" line keeps its place at the end of
     * the whole heads phase (it no longer sends the signal a second time). Never throws; a
     * cancelled run stays silent.
     */
    private void sp202FirstWindowDone(OneAheadPlanner.FileRef target, boolean intro, boolean extend) {
        try {
            if (!playingEpisode || sp202WindowSignalled || headsDoneFired || cancelSeen || target == null) return;
            if (sp54bCancelled() || (guard != null && guard.isCancelled())) return; // (review) a cancel not yet seen by a read
            sp202WindowSignalled = true;
            long afterMs = Math.max(0L, System.currentTimeMillis() - runStartMs);
            safeLog("sp202 first-window vid=" + target.videoId + " after_ms=" + afterMs
                    + " intro=" + (intro ? "yes" : "no") + " extend=" + (extend ? "yes" : "no"));
            HeadsDoneSink s = headsDoneSink;
            if (s != null) s.onHeadsDone(target.videoId, intro);
        } catch (Throwable ignored) { /* the signal is scheduling-only */ }
    }

    /**
     * Stores the early intro alone, setting {@link #lastEarlyStored} only when this call
     * actually stored (sinks fire only then). Never throws.
     */
    private void storeEarlyIntro(OneAheadPlanner.FileRef target, EpisodeFeatures t, Detector.Segment intro, String source) {
        lastEarlyStored = false;
        try {
            // SP-54b: a cancelled old job (prompt restart for the new file) never stores.
            if (sp54bCancelled()) return;
            // SP-39 CFX: a head-only detect never overwrites an intro already stored this
            // run (fast pass or an earlier head step); only the full final detect (with
            // tails, through the final save) may replace it.
            if (earlyStoredThisRun) return;
            if (runSnapshot != null) {
                for (OneAheadResult.Segment s : runSnapshot.segments) {
                    if ("intro".equals(s.type) && !s.provisional) return;
                }
            }
            OneAheadResult r = new OneAheadResult(target.videoId, t.fileSize, t.headHash, OneAheadResult.DETECTOR_VERSION);
            r.fileDurationSec = t.duration;
            r.segments.add(new OneAheadResult.Segment("intro", intro.start, intro.end,
                    intro.gates.contains("eof_agree"), source == null ? OneAheadResult.SOURCE : source, intro.refCount,
                    intro.gates.contains("start_trough") || intro.gates.contains("start_at_trough"), true));
            OneAheadResult toSave = r;
            if (runSnapshot != null) {
                OneAheadResult merged = new OneAheadResult(r.videoId, r.fileSize,
                        r.headHash, OneAheadResult.DETECTOR_VERSION);
                merged.fileDurationSec = r.fileDurationSec;
                for (OneAheadResult.Segment s : runSnapshot.segments) {
                    if (!"intro".equals(s.type)) {
                        merged.segments.add(new OneAheadResult.Segment(s.type, s.start, s.end,
                                s.eofAgree, s.source, s.refCount, s.startTrough, s.provisional));
                    }
                }
                for (OneAheadResult.Segment s : r.segments) {
                    merged.segments.add(new OneAheadResult.Segment(s.type, s.start, s.end,
                            s.eofAgree, s.source, s.refCount, s.startTrough, s.provisional));
                }
                toSave = merged;
            }
            results.save(toSave);
            earlyStoredThisRun = true;
            lastEarlyStored = true;
        } catch (IOException | RuntimeException ignored) {
            // Early delivery is optional; the final save still lands.
        }
    }

    /**
     * Final write merged with the run snapshot: every type present in the final replaces the
     * snapshot segment of that type, other snapshot types stay, except an opening this run
     * published early and the final then dropped is removed. Null snapshot returns the final.
     */
    OneAheadResult finalMerged(OneAheadResult fin) {
        return sp280KeepSong(mergeFinal(runSnapshot, fin, earlyStoredThisRun), sp280Song);
    }

    /** SP-280: the opening this run verified on the real file with the theme song stays the stored opening at the
     * final: the compare's range (set where neighbours agree) never replaces it, and a final without an opening does
     * not drop it. Null song returns the merge unchanged. Pure. */
    static OneAheadResult sp280KeepSong(OneAheadResult merged, OneAheadResult.Segment song) {
        if (merged == null || song == null) return merged;
        OneAheadResult.Segment had = null;
        for (OneAheadResult.Segment x : merged.segments) if ("intro".equals(x.type)) { had = x; break; }
        if (had != null && (had.end <= song.start || song.end <= had.start)) return merged;
        merged.segments.removeIf(x -> "intro".equals(x.type));
        merged.segments.add(new OneAheadResult.Segment("intro", song.start, song.end, false, OneAheadResult.THEME));
        safeLog(String.format(java.util.Locale.US, "sp280 final keeps song intro=%.1f-%.1f final=%s", song.start, song.end,
                had == null ? "none" : String.format(java.util.Locale.US, "%.1f-%.1f", had.start, had.end)));
        return merged;
    }

    /** SP-280: hard byte ceiling of the song-first step (its own budget under the day budget). */
    static final long SP280_CAP_BYTES = 250_000_000L;
    /** SP-280: the opening the song-first step stored this run (kept at the final), else null. */
    private OneAheadResult.Segment sp280Song;

    /**
     * SP-280: a next-episode job that would work on a stand-in, for a show whose opening song is stored on disk,
     * first matches that song on the next episode's OWN file head with the playing fast pass's reader, matcher and
     * trust: 45 s, then 120 s only while nothing verified, plus the one 20 s end window when the song runs past the
     * head (FastIntro.matchThemeStepNoLog, verifyThemeEnd, OneAheadThemeMatcher.trimmed). A verified range is stored
     * through storeEarlyIntro (SP-261's store and copy identity). Every read is charged to SP280_CAP_BYTES under the
     * day budget: past it the step ends and the job goes on as today. True when stored. Never throws.
     */
    boolean sp280NextThemeFirst(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> merged, String day) {
        if (playingEpisode || target == null || cancelSeen || guard.isCancelled() || !(target.durationSec > 0)
                || target.fileSize <= 0 || target.headHash == 0 || hasIntroAnswer(target)) return false;
        boolean standIn = OneAheadProxy.skipReason(target, merged, windows != null) == null
                || OneAheadProxy.skipReason(target, merged, windows != null, OneAheadProxy.durationCapSec(target.durationSec)) == null;
        String meta = PlayingChecks.metaIdOf(target.videoId);
        if (!standIn || !(fastThemeFeed != null || OneAheadThemes.hasStoredTheme(storeDir, meta, target.videoId))) return false;
        ByteBudget cap = new ByteBudget(SP280_CAP_BYTES, 0, new ByteBudget(OneAheadPlanner.DAY_CAP, attempts.bytesToday(day), null));
        List<ByteBudget> budgets = new ArrayList<>();
        List<String> pins = new ArrayList<>();
        boolean keptPrefix = fastPrefixKept;
        String prevRefFailure = lastRefFailure;
        long t0 = System.currentTimeMillis();
        OneAheadThemes.IntroLoader loader = null;
        EpisodeFeatures feat = null;
        FastIntro.ThemeFound tf = null;
        String why = "no-match";
        long[] sp280Logged = {0L};
        Runnable charge = () -> {
            long u = used(budgets);
            if (u > sp280Logged[0]) { attempts.addBytes(day, u - sp280Logged[0]); sp280Logged[0] = u; }
        };
        try {
            loader = new OneAheadThemes.IntroLoader(storeDir, meta, target.videoId, guard,
                    newFileBudget(cap, budgets), readPaceBps, fastThemeFeed).start();
            FastIntro.FastThemeState st = new FastIntro.FastThemeState(
                    target.episodeId + "|" + target.fileSize + "|" + target.headHash + "#sp280");
            OneAheadPlanner.FilePlan base = fastPlan(target, 0, FastIntro.STEP_SEC[0]);
            double lastEndFrom = Double.NaN, lastEndTo = Double.NaN;
            EpisodeFeatures lastEndFeat = null;
            int endReads = 0;
            for (int si = 0; si < 2 && tf == null; si++) {
                double to = Math.min(FastIntro.STEP_SEC[si], target.durationSec);
                feat = feat == null ? obtain(base, newFileBudget(cap, budgets), pins) : extendFast(base, feat, to, budgets, cap, pins);
                charge.run();
                if (cancelSeen || guard.isCancelled()) { why = "cancelled"; break; }
                if (feat == null || feat.head == null || feat.head.end() < to - 0.5) { why = cap.remaining() <= 0 || lastRefFailure.contains("BUDGET") ? "ceiling" : "unreadable"; break; }
                for (int ci = 0; ci < OneAheadThemeMatcher.MAX_CAND && tf == null; ci++) {
                    OneAheadThemes.Cand c = loader.candAt(ci, THEME_WAIT_MS, guard);
                    if (c == null) break;
                    FastIntro.ThemeFound f = FastIntro.matchThemeStepNoLog(st, java.util.Collections.singletonList(c),
                            loader.readyFrom(ci + 1, OneAheadThemeMatcher.MAX_CAND), feat.head, feat.duration);
                    if (f != null && f.needsEndWindow) {
                        double winTo = Math.min(feat.duration, Math.round(f.coreEnd * 10.0) / 10.0);
                        double winFrom = Math.max(0.0, winTo - FastIntro.THEME_END_WIN_SEC);
                        EpisodeFeatures endFeat = null;
                        if (winTo - winFrom >= OneAheadThemeMatcher.WIN_S) {
                            if (lastEndFeat != null && winFrom >= lastEndFrom - 0.5 && winTo <= lastEndTo + 0.5) {
                                endFeat = lastEndFeat;
                            } else if (endReads < 2 || (feat.head != null && feat.head.offset <= winFrom + 0.5 && feat.head.end() >= winTo - 0.5)) {
                                endFeat = obtainFastEndWindow(target, feat, winFrom, winTo, newFileBudget(cap, budgets), pins);
                                if (endFeat != feat) endReads++;
                                charge.run();
                                if (endFeat != null && endFeat.head != null
                                        && endFeat.head.offset <= winFrom + 0.5 && endFeat.head.end() >= winTo - 0.5) {
                                    lastEndFrom = winFrom;
                                    lastEndTo = winTo;
                                    lastEndFeat = endFeat;
                                }
                            }
                        }
                        Track endTrack = endFeat == null || endFeat.head == null ? null
                                : endFeat.head.offset < winFrom - 0.5
                                ? endFeat.head.slice(winFrom - endFeat.head.offset, winTo - endFeat.head.offset) : endFeat.head;
                        f = FastIntro.verifyThemeEnd(f, endTrack);
                    }
                    if (f != null && !f.needsEndWindow) tf = f;
                    if (tf == null && ci == 0) loader.requestUpTo(OneAheadThemeMatcher.MAX_CAND);
                }
                st.clearStepPrepared();
            }
            double[] edges = tf == null ? null : OneAheadThemeMatcher.trimmed(tf.start, tf.end);
            if (tf != null && (edges == null || edges[1] <= edges[0])) why = "trimmed-away";
            if (edges != null && edges[1] > edges[0] && !cancelSeen && !guard.isCancelled()) {
                Detector.Segment seg = new Detector.Segment();
                seg.type = "intro";
                seg.start = edges[0];
                seg.end = edges[1];
                seg.confidence = tf.lagNcc;
                storeEarlyIntro(target, feat, seg, OneAheadResult.THEME);
                why = lastEarlyStored ? "stored" : "not-stored";
                if (lastEarlyStored) {
                    sp280Song = new OneAheadResult.Segment("intro", edges[0], edges[1], false, OneAheadResult.THEME);
                    if (earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                }
            }
            safeLog(String.format(java.util.Locale.US, "sp280 next theme-first vid=%s %s read_to=%.0f bytes=%d ms=%d why=%s",
                    target.videoId, edges == null ? "intro=none" : String.format(java.util.Locale.US, "intro=%.1f-%.1f clip=%s",
                            edges[0], edges[1], tf.clip), feat == null || feat.head == null ? 0.0 : feat.head.end(),
                    used(budgets), System.currentTimeMillis() - t0, why));
            return sp280Song != null;
        } catch (RuntimeException bad) {
            safeLog("sp280 next theme-first vid=" + target.videoId + " intro=none why=" + bad.getClass().getSimpleName());
            return false;
        } finally {
            if (loader != null) loader.close();
            charge.run();
            lastRefFailure = prevRefFailure;
            fastPrefixKept = keptPrefix;
            for (String k : pins) features.unpin(k);
        }
    }

    /** Pure merge for tests: snapshot plus final with the early-drop rule. */
    static OneAheadResult mergeFinal(OneAheadResult snapshot, OneAheadResult fin, boolean earlyStored) {
        if (fin == null || snapshot == null) return fin;
        java.util.Set<String> types = new java.util.HashSet<String>();
        for (OneAheadResult.Segment s : fin.segments) types.add(s.type);
        boolean dropIntro = earlyStored && !types.contains("intro");
        OneAheadResult out = new OneAheadResult(fin.videoId, fin.fileSize,
                fin.headHash, OneAheadResult.DETECTOR_VERSION);
        out.fileDurationSec = fin.fileDurationSec;
        for (OneAheadResult.Segment s : snapshot.segments) {
            if (types.contains(s.type)) continue;
            if ((dropIntro || s.provisional) && "intro".equals(s.type)) continue;
            out.segments.add(new OneAheadResult.Segment(s.type, s.start, s.end,
                    s.eofAgree, s.source, s.refCount, s.startTrough, s.provisional));
        }
        for (OneAheadResult.Segment s : fin.segments) {
            out.segments.add(new OneAheadResult.Segment(s.type, s.start, s.end,
                    s.eofAgree, s.source, s.refCount, s.startTrough, false));
        }
        return out;
    }

    /** Count of planned references whose features are already stored on disk (no downloads). */
    private int countStoredRefs(List<OneAheadPlanner.FilePlan> plannedRefs) {
        if (plannedRefs == null || plannedRefs.isEmpty()) return 0;
        int n = 0;
        for (OneAheadPlanner.FilePlan rp : plannedRefs) {
            if (rp == null || rp.ref == null) continue;
            OneAheadPlanner.FileRef ref = rp.ref;
            OneAheadSmallRef.Entry small = smallRefs.get(ref.episodeId);
            if (small != null && small.resolved != null) ref = small.resolved.ref;
            String k = storedKeyFor(ref);
            if (features.has(k) || (wantFor(ref).isEmpty() && features.keyForEpisode(ref.episodeId) != null)) n++;
        }
        return n;
    }

    /**
     * Early intro detection for a next-episode job right after the target's head is read, using
     * only planned references already stored on disk (no downloads) under the same gates as
     * playing-episode jobs. Complete stored references are saved into {@code preloaded} so the
     * main loop reuses the same Track objects (and PairMemo entries) without re-reading disk.
     */
    private Detector.Segment tryNextEarlyDetect(OneAheadPlanner.FileRef target, EpisodeFeatures t,
                                                List<OneAheadPlanner.FilePlan> ordered, String pinnedEp,
                                                Detector.PairMemo pairMemo, List<String> pins,
                                                EpisodeFeatures[] preloaded,
                                                List<ByteBudget> fileBudgets, ByteBudget dayBudget, String day) {
        if (t == null || t.head == null || ordered == null) return null;
        List<EpisodeFeatures> earlyRefs = new ArrayList<>();
        List<Double> refDurs = new ArrayList<>();
        for (int oi = 0; oi < ordered.size() && earlyRefs.size() < OneAheadPlanner.MAX_REFS; oi++) {
            OneAheadPlanner.FilePlan rp = ordered.get(oi);
            if (rp == null || rp.ref == null) continue;
            OneAheadPlanner.FileRef ref = rp.ref;
            OneAheadSmallRef.Entry small = smallRefs.get(ref.episodeId);
            boolean gated = small != null;
            if (small != null && small.resolved != null) {
                ref = small.resolved.ref;
                gated = small.resolved.gated;
            }
            String want = wantFor(ref);
            String k = storedKeyFor(ref);
            if (!features.has(k)) {
                // Same fallback as countStoredRefs: with no wanted language, any stored copy of
                // this episode counts (the identity check below still compares size and hash).
                String any = want.isEmpty() ? features.keyForEpisode(ref.episodeId) : null;
                if (any == null) continue;
                k = any;
            }
            features.pin(k);
            pins.add(k);
            EpisodeFeatures cached = features.load(k);
            if (cached == null || cached.head == null || sp67cS1IsShortHead(cached)) continue;
            boolean identityOk = cached.fileSize == ref.fileSize
                    && (ref.headHash == 0 || cached.headHash == ref.headHash)
                    && cachedLangOk(cached, want, ref);
            if (!identityOk) continue;
            if (gated && !OneAheadSmallRef.accepts(cached.duration, runTargetDur, refDurs)) continue;
            if (sp66IsClip(cached, runTargetDur, "drop")) continue;
            if (cached.duration > 0 && runTargetDur > 0) refDurs.add(cached.duration);
            EpisodeFeatures loaded = withFinale(cached, ref);
            earlyRefs.add(loaded);
            if (headLengthOk(rp, loaded) && loaded.tail != null) preloaded[oi] = loaded;
        }
        if (earlyRefs.size() < EARLY_PUBLISH_MIN_REFS) return null;
        if (guard.isCancelled() || !HeapGate.fits(HeapGate.DETECT_BYTES)) return null;
        long eh0 = System.currentTimeMillis();
        Detector.Result earlyRes = headsDetect(t, earlyRefs, pairMemo);
        Detector.Segment intro = introOf(earlyRes);
        double headWinEnd0 = t.head.end();
        Sp49Decision sp53ConfBase = null;
        boolean sp53Confirmed = false;
        if (intro == null) {
            Sp49Decision sp53d = sp53LazyDecide(t, earlyRefs, earlyRes, headWinEnd0,
                    pinnedEp, pairMemo);
            if (earlyRefs.size() >= 2) safeLog(sp49Line(sp53d.ref, sp53d.span, sp53d.action));
            if (sp53d.publish && sp53SupClear(earlyRefs, sp53d.ref, sp53d.span)) {
                intro = sp53d.span;
            } else if (sp53NeedsConfirm(sp53d, earlyRefs, pinnedEp, headWinEnd0)) {
                safeLog(sp53Line(sp53d.ref, sp53d.span, "confirm-fetch"));
                OneAheadPlanner.FilePlan sp53Next = sp53NextPlan(ordered, earlyRefs, pinnedEp, 0);
                EpisodeFeatures sp53Extra = null;
                int sp53NextOi = -1;
                boolean sp53BackedOff = true;
                try {
                    sp53BackedOff = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff();
                } catch (RuntimeException ignored) { sp53BackedOff = true; }
                if (sp53Next != null && earlyRefs.size() < OneAheadPlanner.MAX_REFS && !sp53BackedOff
                        && !isFailedProxyRef(sp53Next.ref)
                        && !sp53RefsContainId(earlyRefs, sp53Next.ref.episodeId)
                        && fileBudgets != null && dayBudget != null) {
                    for (int qi = 0; qi < ordered.size(); qi++)
                        if (ordered.get(qi) == sp53Next) { sp53NextOi = qi; break; }
                    sp53Extra = obtain(sp53Next, newFileBudget(dayBudget, fileBudgets), pins);
                    logBytes(day, fileBudgets);
                    if (cancelSeen || guard.isCancelled()) {
                        cancelSeen = true;
                        return null;
                    }
                }
                if (sp53Extra != null && sp53Extra.head != null
                        && !sp53RefsContainId(earlyRefs, sp53Extra.id)) {
                    earlyRefs.add(sp53Extra);
                    if (sp53NextOi >= 0 && preloaded != null && sp53NextOi < preloaded.length
                            && headLengthOk(sp53Next, sp53Extra) && sp53Extra.tail != null)
                        preloaded[sp53NextOi] = sp53Extra;
                    Detector.Result sp53After = headsDetect(t, earlyRefs, pairMemo);
                    Detector.Segment ci = introOf(sp53After);
                    if (ci != null && sp53SupClear(earlyRefs, earlyRefs.size() - 1, ci)
                            && sp53ConfirmPublish(ci, headWinEnd0, earlyRefs, pinnedEp, null)) {
                        intro = ci;
                        sp53Confirmed = true;
                        sp53ConfBase = sp53d;
                    } else {
                        safeLog(sp53Line(sp53d.ref, sp53d.span, "held"));
                        logSp42(sp53After);
                        return null;
                    }
                } else {
                    safeLog(sp53Line(sp53d.ref, sp53d.span, "held"));
                    logSp42(earlyRes);
                    return null;
                }
            } else {
                logSp42(earlyRes);
                return null;
            }
        }
        String span = String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
        long ms = System.currentTimeMillis() - eh0;
        boolean inner = !tightIntro(intro) && innerIntro(intro, null);
        String held = nextEarlyHeldWhy(intro, earlyRefs, t.head.end(), pinnedEp, null);
        if (held != null) {
            if (sp53Confirmed) safeLog(sp53Line(sp53ConfBase.ref, sp53ConfBase.span, "held"));
            safeLog("detect-early next vid=" + target.videoId + " intro=" + span + " ms=" + ms
                    + " refs=" + earlyRefs.size() + " held=" + held);
            return null;
        }
        storeEarlyIntro(target, t, intro);
        String line = "detect-early next vid=" + target.videoId + " intro=" + span + " ms=" + ms
                + " refs=" + earlyRefs.size() + (inner ? " inner=1" : "");
        lastEarlyPublishLog = line;
        safeLog(line);
        if (sp53Confirmed) safeLog(sp53Line(sp53ConfBase.ref, sp53ConfBase.span, "confirmed"));
        if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
        return intro;
    }

    /** SP-261: the next-episode early publish gates (tryNextEarlyDetect's rule): null publishes, else the held word
     * ("button-only": not tight and not inner; "touches-end"; "pinned"). Pure. */
    static String nextEarlyHeldWhy(Detector.Segment intro, List<EpisodeFeatures> refs, double headWinEnd,
                                   String pinnedEp, Detector.Segment prev) {
        int refsClear = 0;
        for (EpisodeFeatures r : refs) {
            if (r == null || r.head == null) continue;
            if (!touchesHeadEnd(intro, r.head.end()) || (r.duration > 0 && r.head.end() >= r.duration - 0.5)) refsClear++;
        }
        boolean tight = tightIntro(intro);
        boolean inner = !tight && innerIntro(intro, prev);
        if (!tight && !inner) return "button-only";
        int clearNeed = inner ? 2 : EARLY_PUBLISH_MIN_REFS;
        if (touchesHeadEnd(intro, headWinEnd) || refsClear < clearNeed || !sp67cS1AllowPublish(intro, refs)) return "touches-end";
        if (!pinnedInHand(refs, pinnedEp)) return "pinned";
        return null;
    }

    /** SP-261: a next-episode job on a stand-in stores the opening when its reference loop first finds it (2+ refs)
     * under the next-episode gates, through publishProxyEarly (duration gate, playing-file head line-up, mapping,
     * store). The final save replaces or drops it; a stand-in step that ends without its store takes it back.
     * Playing jobs never publish here. True when stored. */
    private boolean sp261NextStandInEarly(OneAheadPlanner.FileRef target, EpisodeFeatures pFeat, Detector.Result res,
            List<EpisodeFeatures> refs, String pinnedEp, boolean pinCleared, Detector.Segment prev, double tDur,
            long eh0, List<ByteBudget> fileBudgets, ByteBudget dayBudget, String day, OneAheadProxy.Lock[] earlyLock,
            double[] earlyNom, Detector.Segment[] proxyEarly, double listedDurSec) {
        Detector.Segment intro = introOf(res);
        if (playingEpisode || intro == null || proxyEarly[0] != null || earlyStoredThisRun || refs.size() < 2
                || pFeat == null || pFeat.head == null || cancelSeen || sp54bCancelled() || guard.isCancelled()) return false;
        boolean tight = tightIntro(intro);
        boolean inner = !tight && innerIntro(intro, prev);
        String held = nextEarlyHeldWhy(intro, refs, pFeat.head.end(), pinnedEp, prev);
        if (held == null && !sp77aClearedOk(pinCleared, refs, intro, tight, inner)) held = "pinned";
        // An another-cut (SP-50 capped) copy keeps its final-only map: its early map reads other windows than the final.
        if (held == null && OneAheadProxy.isCappedGap(listedDurSec, target.durationSec)) held = "capped";
        boolean ok = held == null && publishProxyEarly(target, pFeat, intro, tDur, refs.size(), eh0, inner,
                fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, listedDurSec);
        Detector.Segment m = ok && proxyEarly[0] != null ? proxyEarly[0] : intro;
        String line = String.format(java.util.Locale.US, "detect-early next vid=%s intro=%.1f-%.1f refs=%d src=stand-in%s",
                target.videoId, m.start, m.end, refs.size(),
                ok ? (inner ? " inner=1" : "") : " held=" + (held != null ? held : "proxy-map"));
        if (ok) lastEarlyPublishLog = line;
        safeLog(line);
        return ok;
    }

    /**
     * The guard of the fast reads only: the job guard's cancellations, but the pause is
     * the head-first governor window without its first-seconds hold - the fast read is
     * wanted inside those seconds, while buffering and seeks still pause it. The reader
     * pace is the job's own, unchanged.
     */
    private PlaybackGuard fastGuard() {
        final PlaybackGuard base = guard;
        return new PlaybackGuard() {
            @Override public boolean shouldPause() {
                try {
                    String h = PlaybackGovernor.shared().holdReason(PlaybackGovernor.Kind.HEAD_FIRST);
                    return h != null && !PlaybackGovernor.FIRST15.equals(h);
                } catch (Throwable ignored) {
                    return false;
                }
            }
            @Override public boolean isCancelled() { return base.isCancelled(); }
        };
    }

    /** A HEAD plan of one explicit slice (the fetcher re-prices it from the real index). */
    private static OneAheadPlanner.FilePlan fastPlan(OneAheadPlanner.FileRef ref, double fromSec, double toSec) {
        List<double[]> s = new ArrayList<>();
        s.add(new double[]{fromSec, toSec});
        return OneAheadPlanner.filePlan(ref, OneAheadPlanner.Mode.HEAD, s);
    }

    /**
     * Reads the one out-of-order 20 s end window for a prefix theme hit. If the stored or current
     * head already covers [winFrom, winTo] up to winTo (no 5 s slack), reuses it directly; else
     * fetches the explicit [winFrom, winTo] slice so a stored 360 s head cannot short-circuit a
     * window that extends past 360 s.
     */
    private EpisodeFeatures obtainFastEndWindow(OneAheadPlanner.FileRef src, EpisodeFeatures cur,
                                                double winFrom, double winTo,
                                                ByteBudget budget, List<String> pins) {
        if (cur != null && cur.head != null && cur.head.offset <= winFrom + 0.5 && cur.head.end() >= winTo - 0.5) {
            return cur;
        }
        OneAheadPlanner.FilePlan fp = fastPlan(src, winFrom, winTo);
        EpisodeFeatures endFeat = obtain(fp, budget, pins);
        if (endFeat != null && endFeat.head != null
                && (endFeat.head.offset > winFrom + 0.5 || endFeat.head.end() < winTo - 0.5)) {
            try {
                PlaybackGuard fetchGuard = fastGuard != null ? fastGuard : guard;
                EpisodeFeatures fresh = fetcher.fetch(fp, budget, fetchGuard);
                return (fresh != null && fresh.head != null) ? fresh : null;
            } catch (DemuxException e) {
                if (e.kind == DemuxException.Kind.CANCELLED) cancelSeen = true;
                return null;
            }
        }
        return endFeat;
    }

    /**
     * Extends a fast head to {@code toSec} by reading only the part past it (the same
     * join as {@link #extendHead}); a part that cannot join re-reads the whole step,
     * and a failed read keeps the shorter head. Never throws into the caller.
     */
    private EpisodeFeatures extendFast(OneAheadPlanner.FilePlan base, EpisodeFeatures feat, double toSec,
                                       List<ByteBudget> budgets, ByteBudget dayBudget, List<String> pins) {
        fastPrefixKept = true;
        double from = feat.head.end();
        double upto = Math.min(toSec, feat.duration);
        if (upto <= from + 0.5) return feat;
        EpisodeFeatures xf = obtain(OneAheadPlanner.headExtendPlan(base, from, upto),
                newFileBudget(dayBudget, budgets), pins);
        if (xf == null || xf.head == null) return feat;
        if (xf.fileSize != feat.fileSize || xf.headHash != feat.headHash) return feat;
        Track head;
        if (xf.head.offset <= feat.head.offset && xf.head.end() >= upto - 0.5) {
            head = xf.head;
            fastPrefixKept = false;
        } else {
            head = concatHead(feat.head, xf.head);
            if (head != null) fastPrefixKept = true;
        }
        if (head == null) {
            EpisodeFeatures whole = obtain(fastPlan(base.ref, 0, upto), newFileBudget(dayBudget, budgets), pins);
            if (whole != null && whole.head != null) {
                fastPrefixKept = false;
                return whole;
            }
            return feat;
        }
        return new EpisodeFeatures(feat.id, feat.fileSize, feat.headHash, feat.language,
                feat.duration, feat.audioEnd, feat.finale, head, feat.tail, feat.langRule);
    }

    /**
     * SP-32 step reuse: builds the extension from the retained prior head plus only
     * the missing time ranges (decoded-audio granularity). Null when no usable overlap
     * (or the save is below PRIOR_REUSE_MIN_SAVE_SEC): caller falls back to the normal
     * read. Never stitches raw MKV bytes across a gap: each miss is fetched separately
     * and joined only when contiguous.
     */
    private EpisodeFeatures priorStepFeat(OneAheadPlanner.FileRef src, EpisodeFeatures feat, double toSec,
                                          List<ByteBudget> budgets, ByteBudget dayBudget, List<String> pins) {
        try {
            EpisodeFeatures prior = fastPriorFeat;
            if (prior == null || prior.head == null || src == null) return null;
            if (prior.fileSize != src.fileSize || prior.headHash != src.headHash) return null;
            double haveEnd = feat == null || feat.head == null ? 0.0 : feat.head.end();
            double dur = feat != null && feat.duration > 0 ? feat.duration : prior.duration;
            double upto = Math.min(toSec, dur > 0 ? dur : toSec);
            if (!(upto > haveEnd + 0.5)) return feat;
            double pFrom = prior.head.offset, pTo = prior.head.end();
            List<double[]> missing = FastIntro.priorMissingRanges(pFrom, pTo, haveEnd, upto);
            if (missing.size() == 1 && missing.get(0)[0] <= haveEnd + 1e-9 && missing.get(0)[1] >= upto - 1e-9) return null;
            if (missing.isEmpty()) return feat;
            List<Track> pieces = new ArrayList<>();
            if (feat != null && feat.head != null) pieces.add(feat.head);
            double cursor = haveEnd;
            EpisodeFeatures base = feat != null ? feat : prior;
            for (double[] m : missing) {
                if (cancelSeen || (fastGuard != null && fastGuard.isCancelled())) return null;
                if (m[0] > cursor + 1e-9) {
                    Track ps = sliceWindow(prior.head, cursor, Math.min(m[0], pTo));
                    if (ps == null || ps.n <= 0) return null;
                    pieces.add(ps);
                }
                EpisodeFeatures xf = obtainFastEndWindow(src, null, Math.max(m[0], cursor), m[1],
                        newFileBudget(dayBudget, budgets), pins);
                if (xf == null || xf.head == null) return null;
                if (xf.fileSize != src.fileSize || xf.headHash != src.headHash) return null;
                Track piece = sliceWindow(xf.head, Math.max(m[0], cursor), m[1]);
                if (piece == null || piece.n <= 0) return null;
                pieces.add(piece);
                cursor = Math.max(cursor, m[1]);
            }
            if (cursor < upto - 1e-9 && cursor >= pFrom - 1e-9 && cursor < pTo - 1e-9) {
                Track ps = sliceWindow(prior.head, cursor, Math.min(upto, pTo));
                if (ps == null || ps.n <= 0) return null;
                pieces.add(ps);
                cursor = Math.min(upto, pTo);
            }
            if (cursor < upto - 0.5) return null;
            Track built = pieces.get(0);
            for (int i = 1; i < pieces.size(); i++) {
                built = concatHead(built, pieces.get(i));
                if (built == null) return null;
            }
            if (built == null || built.end() < upto - 0.5) return null;
            fastPrefixKept = (feat != null && feat.head != null && built.offset == feat.head.offset);
            return new EpisodeFeatures(base.id, base.fileSize, base.headHash, base.language,
                    base.duration, base.audioEnd, base.finale, built, base.tail, base.langRule);
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * SP-33 interior confirmation: 8 s at introStart + min(15, len/3) on the
     * playing file, matched against the stand-in head already in hand. Runs at
     * the caller's pace (inside the fastPass intro-search arm, so lifted).
     * Returns the mapped {start, end, shift} on success, null to fall back to
     * the wider 20 s check (never publishes an unconfirmed edge).
     */
    private double[] tryThemeConfirm(OneAheadPlanner.FileRef target, EpisodeFeatures feat,
                                     FastIntro.Found found, double[] tr,
                                     List<ByteBudget> budgets, ByteBudget dayBudget) {
        try {
            if (target == null || feat == null || feat.head == null || found == null || tr == null) return null;
            if (!(found.end > found.start)) return null;
            double[] win = OneAheadThemeConfirm.confirmWindow(found.start, found.end);
            if (win == null) return null;
            double len = win[1] - win[0], pDur = feat.duration > 0 ? feat.duration : feat.head.end();
            double latestFrom = Math.min(found.end - len, feat.head.end() - OneAheadThemeConfirm.SEARCH_S - len);
            double earliestFrom = Math.max(found.start,
                    feat.head.offset <= 0.05 ? 0.0 : feat.head.offset + OneAheadThemeConfirm.SEARCH_S);
            double winFrom = Math.max(earliestFrom, Math.min(win[0], latestFrom)), winTo = winFrom + len;
            if (winFrom < found.start - 1e-9 || winTo > found.end + 1e-9) return null;
            double ctxFrom = Math.max(0.0, winFrom - OneAheadThemeConfirm.SEARCH_S);
            double ctxTo = Math.min(pDur, winTo + OneAheadThemeConfirm.SEARCH_S);
            if (feat.head.offset > ctxFrom + 0.5 || feat.head.end() < ctxTo - 0.5) return null;
            float[] tWin;
            try {
                tWin = fetchTargetWindow(target, winFrom, winTo - winFrom,
                        newFileBudget(dayBudget, budgets), fastGuard != null ? fastGuard : guard);
            } catch (DemuxException e) {
                if (e.kind == DemuxException.Kind.CANCELLED) cancelSeen = true;
                return null;
            }
            if (tWin == null) return null;
            float[] pSearch = OneAheadProxy.slice(feat.head, ctxFrom, ctxTo - ctxFrom);
            if (pSearch == null) return null;
            OneAheadThemeConfirm.Lock lock = OneAheadThemeConfirm.alignConfirm(
                    new Correlator(), tWin, winFrom, pSearch, ctxFrom);
            if (lock == null || !lock.ok) return null;
            double tDur = target.durationSec > 0 ? target.durationSec : feat.duration;
            double s = Math.max(0, Math.min(tr[0] + lock.offset, tDur));
            double e = Math.max(0, Math.min(tr[1] + lock.offset, tDur));
            return e > s ? new double[]{s, e, lock.offset} : null;
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * Maps a proxy-clock lock onto the target clock for delivery: the proxy pick's own
     * gates (stated duration within the gate, the job's language), then one head-window
     * alignment lock beside the match (the tail lock of the full proxy path guards the
     * credits drift, which a head span does not need). Returns {trimmedStart,
     * trimmedEnd, shift} on the target clock, or null with {@link #fastMapWhy} set.
     */
    private double[] mapProxyFast(OneAheadPlanner.FileRef target, EpisodeFeatures feat, FastIntro.Found found,
                                  List<ByteBudget> budgets, ByteBudget dayBudget) {
        return mapProxyFast(target, feat, found, FastIntro.trimmed(found), budgets, dayBudget);
    }

    private double[] mapProxyFast(OneAheadPlanner.FileRef target, EpisodeFeatures feat, FastIntro.Found found,
                                  double[] tr, List<ByteBudget> budgets, ByteBudget dayBudget) {
        fastMapWhy = "align";
        if (feat.duration > 0 && target.durationSec > 0
                && Math.abs(feat.duration - target.durationSec) > OneAheadProxy.DURATION_GATE_S) {
            fastMapWhy = "duration-gate";
            return null;
        }
        // Cross-language: the mapping windows sit on the songs, which survive a dub; only the lock below decides.
        if (windows == null || feat.head == null) return null;
        // SP-33: cheap interior confirmation first (8 s inside the song, ~31-42 MB
        // here): only the wider 20 s check below runs when this disagrees.
        double[] narrow = tryThemeConfirm(target, feat, found, tr, budgets, dayBudget);
        if (narrow != null) return narrow;
        double headStart = feat.head.offset;
        double headEnd = feat.head.end();
        if (headEnd - headStart < OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S) return null;
        double nom = Math.max(headStart + OneAheadProxy.SEARCH_S,
                Math.min(found.start, headEnd - OneAheadProxy.WIN_S - OneAheadProxy.SEARCH_S));
        float[] tWin;
        try {
            tWin = fetchTargetWindow(target, nom, OneAheadProxy.WIN_S,
                    newFileBudget(dayBudget, budgets), fastGuard != null ? fastGuard : guard);
        } catch (DemuxException e) {
            if (e.kind == DemuxException.Kind.CANCELLED) cancelSeen = true;
            return null;
        }
        if (tWin == null) return null;
        float[] pSearch = OneAheadProxy.slice(feat.head, nom - OneAheadProxy.SEARCH_S,
                OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S);
        OneAheadProxy.Lock lock = OneAheadProxy.alignOne(new Correlator(), tWin, nom,
                pSearch, nom - OneAheadProxy.SEARCH_S);
        if (lock == null || !lock.ok) return null;
        if (tr == null) {
            fastMapWhy = "trimmed-empty";
            return null;
        }
        if (!sp331bInside(target, feat, found.start, found.end, new OneAheadProxy.Align(lock.offset, lock.offset, 0, 0, true),
                new double[]{nom}, new float[][]{tWin}, budgets, dayBudget, fastGuard != null ? fastGuard : guard)) {
            fastMapWhy = "inside";
            return null;
        }
        double tDur = target.durationSec > 0 ? target.durationSec : feat.duration;
        double s = Math.max(0, Math.min(tr[0] + lock.offset, tDur));
        double e = Math.max(0, Math.min(tr[1] + lock.offset, tDur));
        return e > s ? new double[]{s, e, lock.offset} : null;
    }

    /** SP-331b: the inside span's shift may differ this much (s) from the one the line-up window found. */
    static final double SP331B_SHIFT_TOL_S = 1.0;
    /** SP-331b: the playing-file window the last SP-113 retry read, and the one the last early lock was taken on (null: none). */
    private volatile float[] sp113Win, sp331bEarlyWin;
    /** SP-331b: the last opening lined up inside {copy start, copy end, shift}, for the same copy file (size, head hash) and this video only. */
    private volatile double[] sp331bLinedUp;
    private volatile EpisodeFeatures sp331bLinedFeat;
    private volatile String sp331bLinedVid;
    private volatile long sp331bLinedUrl;

    /**
     * SP-331b (coordinator ruling 12-18): an opening found on another copy (stand-in) is mapped onto the playing file only
     * if the playing file's own sound INSIDE it lines up with the copy. A line-up window outside the opening proves only
     * that the two files share sound THERE: two releases with the same recap, cold open or bed but different episodes
     * passed, and the copy's opening went out over the playing file's story (Bungo Stray Dogs S2E2, TV 12-18: the
     * stand-in was another season's episode). True at once when a line-up window ({@code winsFrom}, 20 s each) lies
     * inside [pStart, pEnd]. Else 8 s of the span are compared at the shift the alignment found (SP-33's alignConfirm):
     * taken from a playing-file window already read when one holds 8 s of the span ({@code tWins}, no new read), else
     * one 8 s read at OneAheadThemeConfirm.confirmWindow (a failed heard window is retried from the network, SP-113).
     * Fails closed. Eval sp331-eval: 220 of 220 re-encoded copies of the same episode line up; 152 of 178 other
     * episodes with the opening elsewhere are refused. One log line per check.
     */
    private boolean sp331bInside(OneAheadPlanner.FileRef target, EpisodeFeatures pFeat, double pStart, double pEnd,
                                 OneAheadProxy.Align a, double[] winsFrom, float[][] tWins, List<ByteBudget> fileBudgets,
                                 ByteBudget dayBudget, PlaybackGuard g) {
        if (cancelSeen) return false;
        Track tr = pFeat == null ? null : pFeat.tail != null && pStart >= pFeat.tail.offset ? pFeat.tail : pFeat.head;
        // the shift (playing = copy + shift) at a copy-clock second; NaN when unknown
        // (Neon) the shift unclamped (map() clamps at 0), at the span's middle
        double shift = tr == null || a == null ? Double.NaN : sp331bShiftAt(a, (pStart + pEnd) / 2);
        // a 20 s line-up window (playing-clock start wf, copy clock wf - shift) that lies inside the opening: proven there
        for (double wf : winsFrom) {
            double c = wf - shift;
            if (c >= pStart - 1e-6 && c + OneAheadProxy.WIN_S <= pEnd + 1e-6) {
                safeLog(String.format(java.util.Locale.US, "sp331b inside-check span=%.1f-%.1f lined-up(window %.1f inside) shift=%.2f",
                        pStart, pEnd, wf, shift));
                return true;
            }
        }
        String why = "no-window";
        OneAheadThemeConfirm.Lock l = null;
        try {
            double[] m = sp331bLinedUp;
            boolean sameCopy = m != null && pFeat != null && sp331bLinedFeat != null && (pFeat.fileSize != 0 || pFeat.headHash != 0)
                    && pFeat.fileSize == sp331bLinedFeat.fileSize && pFeat.headHash == sp331bLinedFeat.headHash
                    && target != null && target.urlHash == sp331bLinedUrl && java.util.Objects.equals(target.videoId, sp331bLinedVid);
            // the copy's sound must cover the 8 s and their search context: an opening running past the cached sound is
            // compared where the sound is (and refused when none is left)
            // ... and where the playing file has that sound (from its own second 0 on)
            double[] w = tr == null || !Double.isFinite(shift) ? null : OneAheadThemeConfirm.confirmWindow(Math.max(pStart, -shift),
                    Math.min(pEnd, tr.end() - OneAheadThemeConfirm.SEARCH_S - 1.0));
            if (sameCopy && Math.abs(m[0] - pStart) <= 1.0 && Math.abs(m[1] - pEnd) <= 1.0 && Math.abs(m[2] - shift) <= SP331B_SHIFT_TOL_S) {
                why = "lined-up-before"; // this copy and this file were already compared inside this opening: no second read
            } else if (tr != null && Double.isFinite(shift) && w != null) {
                double len = OneAheadThemeConfirm.CONFIRM_LEN_SEC;
                int n = (int) Math.round(len * Track.SR);
                for (int i = 0; i < winsFrom.length && i < tWins.length && l == null; i++) { // 8 s of a window already read
                    float[] tw = tWins[i];
                    if (tw == null) continue;
                    double ta = Math.max(winsFrom[i], pStart + shift);
                    int off = (int) Math.round((ta - winsFrom[i]) * Track.SR);
                    if (ta + len > Math.min(winsFrom[i] + tw.length / (double) Track.SR, pEnd + shift) || off < 0 || off + n > tw.length) continue;
                    double sh = sp331bShiftAt(a, ta - shift);
                    OneAheadThemeConfirm.Lock c = lockAt(java.util.Arrays.copyOfRange(tw, off, off + n), ta, tr, sh);
                    if (c.ok && Math.abs(c.offset - sh) <= SP331B_SHIFT_TOL_S) l = c; // else the middle of the opening decides
                }
                if (l == null) { // one 8 s read inside the opening, at its local shift
                    double sh = sp331bShiftAt(a, w[0]), ta = w[0] + sh;
                    int heardBefore = sp41xHeardWindows;
                    float[] tWin = ta < 0 ? null : fetchTargetWindow(target, ta, w[1] - w[0], newFileBudget(dayBudget, fileBudgets), g);
                    OneAheadThemeConfirm.Lock h0 = tWin == null ? null : lockAt(tWin, ta, tr, sh);
                    if ((h0 == null || !h0.ok || Math.abs(h0.offset - sh) > SP331B_SHIFT_TOL_S) && ta >= 0
                            && sp41xHeardWindows > heardBefore) { // SP-113: a heard window that does not line up is no verdict
                        tWin = fetchTargetWindowNet(target, ta, w[1] - w[0], newFileBudget(dayBudget, fileBudgets), g);
                    }
                    if (tWin != null) {
                        l = lockAt(tWin, ta, tr, sh);
                        if (l.ok && Math.abs(l.offset - sh) > SP331B_SHIFT_TOL_S) why = "other-shift";
                    }
                }
                if (!"other-shift".equals(why)) why = l == null ? "no-sound" : !l.ok ? "no-lock" : "lined-up";
            }
        } catch (DemuxException e) {
            if (e.kind == DemuxException.Kind.CANCELLED) cancelSeen = true;
            why = "read-fail";
        } catch (RuntimeException e) {
            why = "error";
        }
        safeLog(String.format(java.util.Locale.US, "sp331b inside-check span=%.1f-%.1f %s shift=%.2f offset=%s peak=%s", pStart, pEnd,
                why, shift, l != null && l.ok ? String.format(java.util.Locale.US, "%.2f", l.offset) : "-",
                l != null && l.ok ? String.format(java.util.Locale.US, "%.2f", l.peak) : "-"));
        if ("lined-up".equals(why)) {
            sp331bLinedUp = new double[]{pStart, pEnd, shift};
            sp331bLinedFeat = pFeat;
            sp331bLinedVid = target.videoId;
            sp331bLinedUrl = target.urlHash;
        }
        return why.startsWith("lined-up");
    }

    /** SP-331b: OneAheadProxy.map's shift (playing = copy + shift) at copy second x, without its clamp to the file. */
    static double sp331bShiftAt(OneAheadProxy.Align a, double x) {
        return a.constant ? a.shift
                : a.headOff + (a.tailOff - a.headOff) * (x - a.headAnchor) / Math.max(1e-9, a.tailAnchor - a.headAnchor);
    }

    /** SP-331b: the playing file's window at {@code ta} against the copy's sound around ta - shift (SP-33's alignConfirm). */
    private static OneAheadThemeConfirm.Lock lockAt(float[] tWin, double ta, Track tr, double shift) {
        double len = tWin.length / (double) Track.SR;
        double ctxFrom = Math.max(tr.offset, ta - shift - OneAheadThemeConfirm.SEARCH_S);
        double ctxTo = Math.min(tr.end(), ta - shift + len + OneAheadThemeConfirm.SEARCH_S);
        float[] pSearch = ctxTo - ctxFrom > len + 1.0 ? OneAheadProxy.slice(tr, ctxFrom, ctxTo - ctxFrom) : null;
        return pSearch == null ? new OneAheadThemeConfirm.Lock(false, 0, 0)
                : OneAheadThemeConfirm.alignConfirm(new Correlator(), tWin, ta, pSearch, ctxFrom);
    }

    /** Stores a delivered fast intro through the early-intro path (sink fires only when stored). Never throws. */
    private void deliverFast(OneAheadPlanner.FileRef target, EpisodeFeatures feat, boolean proxy,
                             double tDur, double[] edges, FastIntro.Found found, String source) {
        try {
            String src = source == null ? OneAheadResult.SOURCE : source;
            Detector.Segment seg = new Detector.Segment();
            seg.type = "intro";
            seg.start = edges[0];
            seg.end = edges[1];
            seg.refCount = found.support;
            seg.confidence = found.conf;
            EpisodeFeatures storeFeat = proxy
                    ? new EpisodeFeatures(target.episodeId, target.fileSize, target.headHash, feat.language,
                            tDur, feat.audioEnd, target.finale, feat.head, feat.tail, feat.langRule)
                    : feat;
            storeEarlyIntro(target, storeFeat, seg, src);
            fastHitStoredThisRun = true;
            fastSeg = seg;
            fastSegSource = src;
            if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
        } catch (RuntimeException ignored) {
            // Fast delivery is optional; the full job still lands.
        }
    }

    /**
     * SP-344 (TV 12-18, Bungo Stray Dogs S2E2, opening 279-371 s): the playing episode's theme search ends at the fast
     * pass's last step (240 s, "steps-exhausted"); the head compare then reads the SAME copy on to 480 s for the
     * neighbours only, and the song in that sound was never matched. Once per run, when the fast pass ended so on this
     * copy and the head in hand reaches past its last step: the same matcher, songs and end-window rule on the sound in
     * hand only (an end window outside it is no match: nothing is read of the copy), an opening must start before
     * HEAD_S, then the fast pass's own publishing path (a stand-in through mapProxyFast: duration gate, SP-33 confirm,
     * the head line-up and SP-331b's inside check; deliverFast as One-ahead themes). True when stored. One log line.
     */
    private boolean sp344SecondWindow(OneAheadPlanner.FileRef target, OneAheadPlanner.FileRef copy, EpisodeFeatures feat,
                                      boolean proxy, List<ByteBudget> budgets, ByteBudget dayBudget, String day) {
        OneAheadPlanner.FileRef src = sp344Src;
        OneAheadThemes.IntroLoader loader = sp344Loader;
        double from = FastIntro.STEP_SEC[FastIntro.STEP_SEC.length - 1];
        // another copy (the stand-in path gave up and the playing file is read next) leaves the step to that copy
        if (!playingEpisode || src == null || loader == null || copy == null || target == null || feat == null
                || feat.head == null || src.urlHash != copy.urlHash || src.fileSize != copy.fileSize) return false;
        sp344Src = null; // once per run
        sp344Loader = null;
        if (feat.head.offset > 0.5 || !(feat.head.end() > from + OneAheadThemeMatcher.WIN_S)
                || cancelSeen || guard.isCancelled()) return false;
        List<OneAheadThemes.Cand> cands = loader.readyFrom(0, OneAheadThemeMatcher.MAX_CAND);
        if (cands.isEmpty()) return false;
        long t0 = System.currentTimeMillis();
        Track head = feat.head;
        FastIntro.FastThemeState st = new FastIntro.FastThemeState(
                target.episodeId + "|" + target.fileSize + "|" + target.headHash + "#sp344");
        FastIntro.ThemeFound tf = null;
        double lastStart = Math.min(OneAheadThemeMatcher.HEAD_S, feat.duration - OneAheadThemeMatcher.TAIL_S);
        boolean late = false;
        try {
            for (int ci = 0; ci < cands.size() && tf == null; ci++) {
                FastIntro.ThemeFound f = FastIntro.matchThemeStepNoLog(st, java.util.Collections.singletonList(cands.get(ci)),
                        cands.subList(ci + 1, cands.size()), head, feat.duration);
                if (f != null && f.needsEndWindow) {
                    double winTo = Math.min(feat.duration, Math.round(f.coreEnd * 10.0) / 10.0);
                    double winFrom = Math.max(0.0, winTo - FastIntro.THEME_END_WIN_SEC);
                    boolean inHand = winTo - winFrom >= OneAheadThemeMatcher.WIN_S
                            && head.offset <= winFrom + 0.5 && head.end() >= winTo - 0.5;
                    f = inHand ? FastIntro.verifyThemeEnd(f, head.slice(winFrom - head.offset, winTo - head.offset)) : null;
                }
                if (f != null && !f.needsEndWindow) {
                    if (f.start < lastStart) tf = f;
                    else late = true; // a song that starts this late is not an opening
                }
            }
        } finally {
            st.release();
        }
        String result = "none", why = tf != null ? "" : late ? "starts-after-head" : "no-match";
        boolean stored = false;
        if (tf != null) {
            double[] edges = OneAheadThemeMatcher.trimmed(tf.start, tf.end);
            double tDur = feat.duration;
            if (edges == null) why = "trimmed-away";
            else if (proxy) {
                double[] mapped = mapProxyFast(target, feat, new FastIntro.Found(tf.start, tf.end, tf.lagNcc, 2), edges,
                        budgets, dayBudget);
                logBytes(day, budgets);
                if (mapped == null) { edges = null; why = "map:" + fastMapWhy; }
                else { edges = new double[]{mapped[0], mapped[1]}; tDur = target.durationSec > 0 ? target.durationSec : feat.duration; }
            }
            if (edges != null && edges[1] > edges[0] && !cancelSeen && !guard.isCancelled()) {
                long atMs = Math.max(0, System.currentTimeMillis() - (streamPickMs > 0 ? streamPickMs : t0));
                safeLog(FastIntro.themeLine(tf.clip, edges[0], edges[1], tf.lagNcc, tf.median, tf.hiN, atMs));
                deliverFast(target, feat, proxy, tDur, edges, new FastIntro.Found(edges[0], edges[1], tf.lagNcc, 0),
                        OneAheadResult.THEME);
                stored = lastEarlyStored;
                result = String.format(java.util.Locale.US, "opening %.1f-%.1f", edges[0], edges[1]);
                if (!stored) why = "not-stored";
            } else if (edges != null && why.isEmpty()) why = cancelSeen || guard.isCancelled() ? "cancelled" : "empty";
        }
        safeLog(String.format(java.util.Locale.US, "sp344 theme second window vid=%s from=%d to=%d result=%s ms=%d%s",
                target.videoId, Math.round(from), Math.round(head.end()), result, System.currentTimeMillis() - t0,
                why.isEmpty() ? "" : " why=" + why));
        return stored;
    }

    /** True when fastPass's target head matches the file, format, language and track choice the normal job wants. */
    static boolean canReuseFastHead(EpisodeFeatures fastFeat, String fastWant, int fastChannels,
                                    OneAheadPlanner.FilePlan targetPlan, String normalWant) {
        if (fastFeat == null || fastFeat.head == null || fastFeat.head.n <= 0 || fastFeat.head.env == null) return false;
        if (targetPlan == null || targetPlan.ref == null) return false;
        if (Math.abs(fastFeat.head.offset) > 1.0 / Track.SR) return false;
        OneAheadPlanner.FileRef ref = targetPlan.ref;
        if (fastFeat.fileSize != ref.fileSize) return false;
        if (ref.headHash != 0 && fastFeat.headHash != ref.headHash) return false;
        if (fastChannels != ref.channels()) return false;
        String fw = TrackChooser.normalize(fastWant), nw = TrackChooser.normalize(normalWant);
        if (!fw.equals(nw)) return false;
        String got = TrackChooser.normalize(fastFeat.language);
        return nw.isEmpty() || got.equals(nw);
    }

    private static boolean sameDecodedTrack(EpisodeFeatures base, EpisodeFeatures ext) {
        String bl = TrackChooser.normalize(base.language), el = TrackChooser.normalize(ext.language);
        if (!bl.isEmpty() && !el.isEmpty() && !bl.equals(el)) return false;
        if (base.langRule > 0 && ext.langRule > 0 && base.langRule != ext.langRule) return false;
        return (base.head.cenv == null) == (ext.head.cenv == null);
    }

    static String headReuseLine(double haveSec, double needSec, double fetchedSec) {
        return String.format(java.util.Locale.US, "head reuse from=fast-pass have=%d need=%d fetched=%d",
                Math.round(haveSec), Math.round(needSec), Math.round(fetchedSec));
    }

    /** SP-41p: byte cap and window bounds for one bounded, paced playing-file opening fallback. */
    static final long PLAYING_FALLBACK_MAX_BYTES = 200_000_000L;
    static final double PLAYING_FALLBACK_MIN_SEC = 30.0;
    static final double PLAYING_FALLBACK_MAX_SEC = OneAheadPlanner.HEAD_FIRST_SEC;

    /** SP-41p: bounded opening window (s) for reading the playing file directly when no stand-in answered. */
    static double playingFallbackWindowSec(OneAheadPlanner.FileRef target) {
        if (target == null || !(target.durationSec > 0) || !Double.isFinite(target.durationSec)) return 0;
        double cap = Math.min(PLAYING_FALLBACK_MAX_SEC, target.durationSec);
        if (target.fileSize <= 0) return cap;
        double bps = (double) target.fileSize / target.durationSec;
        if (!(bps > 0) || !Double.isFinite(bps)) return cap;
        double bounded = (PLAYING_FALLBACK_MAX_BYTES * 0.80) / bps;
        double floor = Math.min(PLAYING_FALLBACK_MIN_SEC, cap);
        return Math.max(floor, Math.min(cap, bounded));
    }

    /**
     * SP-41p: one bounded, paced read of the playing file's opening when no stand-in answered.
     * Runs before planner.plan() so a slow/hung AsyncRefs does not starve the playing file,
     * and stashes the result in fastHead so obtainPlayingTargetHead reuses it cleanly.
     * SP-41z: stepped to 240 s of head in ~60 s steps under a hard 240*bps*1.3 byte budget,
     * running the existing progressive early detection on stored references after each step
     * and stopping as soon as it settles. Paced/paused like today; full slices only
     * (no audio-only range reads).
     */
    private long readPlayingFallbackOpening(OneAheadPlanner.FileRef target, OneAheadPlanner.Usage usage, String day) {
        return readPlayingFallbackOpening(target, usage, day, null);
    }

    /** SP-41z hard byte budget for the stepped playing-file fallback: 240 s of head at file rate plus 30 percent headroom. */
    static long fallbackHardBudget(OneAheadPlanner.FileRef target) {
        if (target == null || target.fileSize <= 0 || !(target.durationSec > 0) || !Double.isFinite(target.durationSec)) return 0L;
        double bps = (double) target.fileSize / target.durationSec;
        if (!(bps > 0) || !Double.isFinite(bps)) return 0L;
        return (long) (240.0 * bps * 1.3);
    }

    /** SP-41z step size (s) and head cap (s) for the playing-file fallback. Pure. */
    static final double FALLBACK_STEP_SEC = 60.0;
    static final double FALLBACK_MAX_HEAD_SEC = 240.0;
    /** SP-292: minimum margin (s), max shift-adjusted margin (s), and floor (s) when capping fallback from a refused stand-in. */
    static final double SP292_HINT_MARGIN_SEC = 25.0;
    static final double SP292_MAX_DIFF_MARGIN_SEC = 45.0;
    static final double SP292_MIN_CAP_SEC = 60.0;

    /** SP-292: records a confirmed stand-in opening end and duration gap on stand-in refusal (widest wins). */
    private void sp292NoteProxyIntro(Detector.Segment intro, EpisodeFeatures pFeat, double tDur, double listedDurSec) {
        if (intro == null || !(intro.end > 0) || !Double.isFinite(intro.end)) return;
        double pDur = pFeat != null && pFeat.duration > 0 ? pFeat.duration : listedDurSec;
        double diff = (pDur > 0 && tDur > 0 && Double.isFinite(pDur) && Double.isFinite(tDur))
                ? Math.abs(pDur - tDur) : 0.0;
        if (intro.end > sp292ProxyIntroEndSec) {
            sp292ProxyIntroEndSec = intro.end;
            sp292ProxyDurDiffSec = diff;
        } else if (diff > sp292ProxyDurDiffSec) {
            sp292ProxyDurDiffSec = diff;
        }
    }

    /**
     * SP-292: caps the playing-file fallback head read when a refused stand-in already located
     * the opening end ({@code hintEndSec}), avoiding reading all 240 s of a large playing file
     * when the opening ends much earlier (e.g. Tokyo Vice: 78.3 s -> ~103-115 s). Adds at least
     * 25 s margin (or |durDiff| + 15 s up to 45 s so a shifted opening clears HEAD_END_MARGIN_SEC),
     * clamped to [min(60 s, defaultCapSec), defaultCapSec]. Returns {@code defaultCapSec} unchanged
     * when no valid hint exists. Pure.
     */
    static double sp292FallbackHeadCap(double defaultCapSec, double hintEndSec, double durDiffSec) {
        if (!(defaultCapSec > 0) || !Double.isFinite(defaultCapSec)) return defaultCapSec;
        if (!(hintEndSec > 0) || !Double.isFinite(hintEndSec)) return defaultCapSec;
        double absDiff = Double.isFinite(durDiffSec) ? Math.abs(durDiffSec) : 0.0;
        double margin = Math.max(SP292_HINT_MARGIN_SEC, Math.min(SP292_MAX_DIFF_MARGIN_SEC, absDiff + 15.0));
        double want = hintEndSec + margin;
        double floor = Math.min(SP292_MIN_CAP_SEC, defaultCapSec);
        return Math.min(defaultCapSec, Math.max(floor, want));
    }

    /** SP-41z pure stop rule for one fallback step: settled detection, full 240 s head, or hard budget spent. */
    static boolean sp41zFallbackDone(boolean settled, double readEnd, double maxHead, long used, long cap) {
        if (settled) return true;
        if (readEnd >= maxHead - 0.5) return true;
        return used >= cap;
    }

    /** SP-308: minimum heard live-head length (s) worth reusing over a fresh HTTP read from 0 s. */
    static final double SP308_MIN_LIVE_HEAD_SEC = 40.0;

    /** SP-308: loads an already-decoded LiveEar head for this exact playing stream (0 network bytes), or null. */
    private EpisodeFeatures sp308LoadLiveHead(OneAheadPlanner.FileRef ref) {
        if (storeDir == null || ref == null || ref.videoId == null || ref.videoId.isEmpty() || ref.urlHash == 0L) {
            return null;
        }
        try {
            LiveHeadCache cache = new LiveHeadCache(new File(storeDir, "live-head"));
            String want = TrackChooser.normalize(wantFor(ref));
            LiveHeadCache.Entry le;
            if (!want.isEmpty()) {
                le = cache.loadEntry(ref.videoId, ref.urlHash, want);
                if (le == null) le = cache.loadEntry(ref.videoId, ref.urlHash, "");
            } else {
                le = cache.loadAnyForStream(ref.videoId, ref.urlHash);
            }
            if (le == null || le.track == null || le.track.n <= 0) return null;
            if (le.track.offset > 0.5 || le.track.end() < SP308_MIN_LIVE_HEAD_SEC) return null;
            if (ref.durationSec > 0 && le.durationSec > 0
                    && Math.abs(le.durationSec - ref.durationSec) > OneAheadProxy.DURATION_GATE_S) {
                return null;
            }
            String lang = !le.language.isEmpty() ? le.language : (!want.isEmpty() ? want : ref.language);
            double dur = le.durationSec > 0 ? le.durationSec : ref.durationSec;
            double audioEnd = dur > 0 ? dur : le.track.end();
            return new EpisodeFeatures(ref.episodeId, ref.fileSize, ref.headHash, lang,
                    dur, audioEnd, ref.finale, le.track, null, 0);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /** SP-308: language compatibility when stitching an HTTP extension onto a LiveEar head (LiveEar has no cenv). */
    private static boolean sp308LiveHeadLangOk(EpisodeFeatures base, EpisodeFeatures ext) {
        String bl = TrackChooser.normalize(base.language), el = TrackChooser.normalize(ext.language);
        return bl.isEmpty() || el.isEmpty() || bl.equals(el);
    }

    /** SP-308: obtains [0, targetWindow) of a playing target starting from LiveHeadCache when available. */
    private EpisodeFeatures sp308ObtainWithLiveHead(OneAheadPlanner.FilePlan targetPlan, double targetWindow,
                                                    List<ByteBudget> fileBudgets, ByteBudget dayBudget,
                                                    List<String> pins) {
        EpisodeFeatures lh = sp308LoadLiveHead(targetPlan == null ? null : targetPlan.ref);
        if (lh != null && lh.head != null) {
            double have = lh.head.end();
            double dur = lh.duration > 0 ? lh.duration : targetPlan.ref.durationSec;
            double need = dur > 0 ? Math.min(targetWindow, dur) : targetWindow;
            if (need <= have + 0.5 || (dur > 0 && have >= dur - 0.5)) {
                safeLog(String.format(java.util.Locale.US,
                        "sp308 live-head reuse have=%.0f need=%.0f fetched=0", have, need));
                return withFinale(lh, targetPlan.ref);
            }
            EpisodeFeatures xf = obtain(OneAheadPlanner.headExtendPlan(targetPlan, have, need),
                    newFileBudget(dayBudget, fileBudgets), pins);
            if (cancelSeen) return null;
            if (xf != null && xf.head != null
                    && (lh.fileSize <= 0 || xf.fileSize == lh.fileSize)
                    && (lh.headHash == 0 || xf.headHash == lh.headHash)
                    && sp308LiveHeadLangOk(lh, xf)) {
                Track head = (xf.head.offset <= lh.head.offset && xf.head.end() >= need - 0.5)
                        ? xf.head : concatHead(lh.head, xf.head);
                if (head != null) {
                    String mergedLang = (xf.language != null && !xf.language.isEmpty()) ? xf.language : lh.language;
                    EpisodeFeatures merged = new EpisodeFeatures(lh.id,
                            xf.fileSize > 0 ? xf.fileSize : lh.fileSize,
                            xf.headHash != 0 ? xf.headHash : lh.headHash,
                            mergedLang,
                            xf.duration > 0 ? xf.duration : lh.duration,
                            xf.audioEnd > 0 ? xf.audioEnd : lh.audioEnd,
                            targetPlan.ref.finale, head,
                            lh.tail != null ? lh.tail : xf.tail, xf.langRule);
                    safeLog(String.format(java.util.Locale.US,
                            "sp308 live-head reuse have=%.0f need=%.0f fetched=%.0f",
                            have, need, Math.max(0.0, merged.head.end() - have)));
                    return merged;
                }
            }
        }
        return null;
    }

    private long readPlayingFallbackOpening(OneAheadPlanner.FileRef target, OneAheadPlanner.Usage usage, String day,
                                            java.util.List<OneAheadPlanner.FileRef> candidates) {
        if (target == null || target.fileSize <= 0 || !(target.durationSec > 0) || target.headHash == 0) return 0L;
        if (usage != null && (usage.targetFinishedToday || usage.targetAttemptsToday >= 2
                || usage.targetAttemptedToday || usage.showEpisodesToday >= OneAheadPlanner.MAX_SHOW_EPS_PER_DAY)) {
            return 0L;
        }
        long dayUsed = usage == null ? 0L : usage.bytesToday;
        long dayLeft = OneAheadPlanner.DAY_CAP - dayUsed;
        if (dayLeft <= 0L) return 0L;
        double defaultCap = Math.min(FALLBACK_MAX_HEAD_SEC, target.durationSec);
        double maxHead = sp292FallbackHeadCap(defaultCap, sp292ProxyIntroEndSec, sp292ProxyDurDiffSec);
        boolean sp292Capped = maxHead < defaultCap - 0.5;
        if (sp292Capped) {
            safeLog(String.format(java.util.Locale.US,
                    "sp292 fallback-cap hint_end=%.1f dur_diff=%.1f cap_s=%.1f was_s=%.1f",
                    sp292ProxyIntroEndSec, sp292ProxyDurDiffSec, maxHead, defaultCap));
        }
        if (!(maxHead > 0)) return 0L;
        double fbDur = OneAheadGate.rateGuardDurationSec(planRuntimeSec, target.durationSec);
        long hard = (fbDur > 0 && fbDur != target.durationSec)
                ? (long) (240.0 * ((double) target.fileSize / fbDur) * 1.3)
                : fallbackHardBudget(target);
        if (hard <= 0L) return 0L;
        long capBytes = Math.min(hard, dayLeft);
        ByteBudget dayBudget = new ByteBudget(OneAheadPlanner.DAY_CAP, dayUsed, null);
        ByteBudget fb = new ByteBudget(capBytes, 0L, dayBudget);
        List<ByteBudget> budgets = java.util.Collections.singletonList(fb);
        List<String> pins = new ArrayList<>();
        Detector.PairMemo memo = new Detector.PairMemo();
        EpisodeFeatures feat = sp308LoadLiveHead(target);
        boolean featFromLiveHead = feat != null;
        boolean liveHeadRejected = false;
        if (featFromLiveHead) {
            safeLog(String.format(java.util.Locale.US,
                    "sp308 live-head seed have=%.0f need=%.0f", feat.head.end(), maxHead));
        }
        List<EpisodeFeatures> cachedProgRefs = null;
        String cachedProgPin = null;
        int cachedProgSize = -1;
        setIntroSearch(false, -1L); // paced fallback read
        try {
            while (true) {
                if (cancelSeen || guard.isCancelled()) break;
                if (app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff()) break;
                awaitPlayback();
                if (cancelSeen || guard.isCancelled()) break;
                double have = feat != null && feat.head != null ? feat.head.end() : 0.0;
                // SP-308: if LiveEar exported a longer heard head while we waited, adopt it with 0 bytes.
                if (!liveHeadRejected && have < maxHead - 0.5) {
                    EpisodeFeatures fresher = sp308LoadLiveHead(target);
                    if (fresher != null && fresher.head != null && fresher.head.end() > have + 10.0) {
                        feat = fresher;
                        featFromLiveHead = true;
                        have = feat.head.end();
                        safeLog(String.format(java.util.Locale.US,
                                "sp308 live-head advance have=%.0f need=%.0f", have, maxHead));
                    }
                }
                double nextTo = Math.min(maxHead, have + FALLBACK_STEP_SEC);
                if (sp292Capped && maxHead - nextTo > 0.5 && maxHead - nextTo <= 10.0) nextTo = maxHead;
                if (nextTo > have + 0.5) {
                    if (fb.remaining() <= 0L) break;
                    boolean retryFromZero = false;
                    playingHeadsPhase = true;
                    try {
                        if (feat == null) {
                            OneAheadPlanner.FilePlan fp = OneAheadPlanner.filePlan(target, OneAheadPlanner.Mode.HEAD,
                                    java.util.Collections.singletonList(new double[]{0.0, nextTo}));
                            feat = obtain(fp, fb, pins);
                        } else {
                            OneAheadPlanner.FilePlan fp = OneAheadPlanner.filePlan(target, OneAheadPlanner.Mode.HEAD,
                                    java.util.Collections.singletonList(new double[]{have, nextTo}));
                            EpisodeFeatures xf = obtain(fp, fb, pins);
                            if (xf == null || xf.head == null) break;
                            boolean idOk = (feat.fileSize <= 0 || xf.fileSize == feat.fileSize)
                                    && (feat.headHash == 0 || xf.headHash == feat.headHash);
                            boolean trackOk = featFromLiveHead
                                    ? sp308LiveHeadLangOk(feat, xf) : sameDecodedTrack(feat, xf);
                            if (!(idOk && trackOk)) {
                                if (featFromLiveHead) {
                                    feat = null;
                                    featFromLiveHead = false;
                                    liveHeadRejected = true;
                                    retryFromZero = true;
                                } else {
                                    break;
                                }
                            } else {
                                Track joined = (xf.head.offset <= feat.head.offset && xf.head.end() >= nextTo - 0.5)
                                        ? xf.head : concatHead(feat.head, xf.head);
                                if (joined == null) {
                                    if (featFromLiveHead) {
                                        feat = null;
                                        featFromLiveHead = false;
                                        liveHeadRejected = true;
                                        retryFromZero = true;
                                    } else {
                                        break;
                                    }
                                } else {
                                    String jLang = (xf.language != null && !xf.language.isEmpty()) ? xf.language : feat.language;
                                    int jRule = featFromLiveHead ? xf.langRule : feat.langRule;
                                    feat = new EpisodeFeatures(feat.id,
                                            xf.fileSize > 0 ? xf.fileSize : feat.fileSize,
                                            xf.headHash != 0 ? xf.headHash : feat.headHash,
                                            jLang,
                                            xf.duration > 0 ? xf.duration : feat.duration,
                                            xf.audioEnd > 0 ? xf.audioEnd : feat.audioEnd,
                                            target.finale, joined,
                                            feat.tail != null ? feat.tail : xf.tail, jRule);
                                    if (feat.head.end() <= have + 0.5) break;
                                }
                            }
                        }
                    } finally {
                        playingHeadsPhase = false;
                    }
                    if (cancelSeen) break;
                    if (retryFromZero) continue;
                } else if (!featFromLiveHead) {
                    break;
                }
                if (feat == null || feat.head == null) break;
                double readEnd = feat.head.end();
                List<EpisodeFeatures> progRefs = cachedProgRefs;
                String progPin = cachedProgPin;
                if (OneAheadTrigger.refsReady(candidates)) {
                    int curSize = candidates == null ? 0 : candidates.size();
                    if (cachedProgRefs == null || curSize > cachedProgSize) {
                        try {
                            String[] pinOut = new String[1];
                            cachedProgRefs = loadCachedRefsForFast(target, candidates, usage, feat, pins, pinOut);
                            cachedProgPin = pinOut[0];
                            cachedProgSize = curSize;
                        } catch (Throwable ignored) { cachedProgRefs = null; cachedProgPin = null; }
                        progRefs = cachedProgRefs;
                        progPin = cachedProgPin;
                    }
                }
                boolean settled = tryProgressiveEarlyDetect(target, feat, readEnd, progRefs, progPin, memo);
                safeLog("sp41z fallback-step to_s=" + Math.round(readEnd)
                        + " bytes=" + fb.used() / 1_000_000L + " settled=" + (settled ? "yes" : "no"));
                if (sp41zFallbackDone(settled, readEnd, maxHead, fb.used(), capBytes)) break;
            }
        } finally {
            for (String k : pins) features.unpin(k);
        }
        logBytes(day, budgets);
        bytesLogged = 0;
        if (usage != null) usage.bytesToday = attempts.bytesToday(day);
        boolean ok = feat != null && feat.head != null;
        if (ok) {
            fastHead = feat;
            fastHeadFromLiveHead = featFromLiveHead;
            fastHeadWant = wantFor(target);
            fastHeadChannels = target.channels();
        }
        double winSec = ok ? feat.head.end() : 0.0;
        lastPlayingFallbackLog = "sp41p playing-fallback vid=" + target.videoId + " win_s=" + Math.round(winSec)
                + " bytes=" + fb.used() + " result=" + (ok ? "ok" : (cancelSeen ? "cancelled" : "failed"));
        safeLog(lastPlayingFallbackLog);
        return fb.used();
    }

    /** Reuses fastPass's target head when compatible, fetching only what is missing past it. */
    private EpisodeFeatures obtainPlayingTargetHead(OneAheadPlanner.FilePlan targetPlan, double targetWindow,
                                                    List<ByteBudget> fileBudgets, ByteBudget dayBudget,
                                                    List<String> pins) {
        EpisodeFeatures fh = fastHead;
        if (canReuseFastHead(fh, fastHeadWant, fastHeadChannels, targetPlan, wantFor(targetPlan.ref))) {
            double have = fh.head.end();
            double dur = fh.duration > 0 ? fh.duration : targetPlan.ref.durationSec;
            double need = dur > 0 ? Math.min(targetWindow, dur) : targetWindow;
            if (need <= have + 0.5 || (fh.duration > 0 && have >= fh.duration - 0.5)) {
                safeLog(headReuseLine(have, need, 0));
                return withFinale(fh, targetPlan.ref);
            }
            EpisodeFeatures xf = obtain(OneAheadPlanner.headExtendPlan(targetPlan, have, need),
                    newFileBudget(dayBudget, fileBudgets), pins);
            if (cancelSeen) return null;
            boolean idOk = xf != null && xf.head != null
                    && (fh.fileSize <= 0 || xf.fileSize == fh.fileSize)
                    && (fh.headHash == 0 || xf.headHash == fh.headHash);
            boolean trackOk = idOk && (fastHeadFromLiveHead ? sp308LiveHeadLangOk(fh, xf) : sameDecodedTrack(fh, xf));
            if (trackOk) {
                Track head = (xf.head.offset <= fh.head.offset && xf.head.end() >= need - 0.5)
                        ? xf.head : concatHead(fh.head, xf.head);
                if (head != null) {
                    String mLang = (xf.language != null && !xf.language.isEmpty()) ? xf.language : fh.language;
                    EpisodeFeatures merged = new EpisodeFeatures(fh.id,
                            xf.fileSize > 0 ? xf.fileSize : fh.fileSize,
                            xf.headHash != 0 ? xf.headHash : fh.headHash, mLang,
                            xf.duration > 0 ? xf.duration : fh.duration,
                            xf.audioEnd > 0 ? xf.audioEnd : fh.audioEnd,
                            targetPlan.ref.finale, head,
                            fh.tail != null ? fh.tail : xf.tail,
                            fastHeadFromLiveHead ? xf.langRule : fh.langRule);
                    safeLog(headReuseLine(have, need, Math.max(0.0, merged.head.end() - have)));
                    return merged;
                }
            }
        }
        EpisodeFeatures liveMerged = sp308ObtainWithLiveHead(targetPlan, targetWindow, fileBudgets, dayBudget, pins);
        if (liveMerged != null || cancelSeen) return liveMerged;
        return obtain(OneAheadPlanner.seasonHeadPlan(targetPlan, targetWindow),
                newFileBudget(dayBudget, fileBudgets), pins);
    }

    /**
     * Reuses fastPass's stand-in head for tryProxy's first head window when it is the same
     * stream, file, track and language choice, its probed duration is known, and it covers
     * at least the window asked for. An unknown stream (urlHash 0 either side) or an unknown
     * probed duration never matches: the path reads as today. A shorter kept head is never
     * stitched: the path reads as today. One head-reuse line when used.
     */
    private EpisodeFeatures obtainProxyHead(OneAheadPlanner.FilePlan proxyTargetPlan, double proxyWindow,
                                            ByteBudget dayBudget, List<ByteBudget> fileBudgets,
                                            List<String> pins, OneAheadPlanner.FileRef target) {
        if (cancelSeen || guard.isCancelled()) {
            // As the fresh read below surfaces CANCELLED: hand nothing downstream so the
            // caller exits at once instead of continuing ref reads, detection and windows.
            cancelSeen = true;
            return null;
        }
        EpisodeFeatures fh = fastProxyHead;
        if (proxyTargetPlan != null && proxyTargetPlan.mode == OneAheadPlanner.Mode.HEAD
                && proxyTargetPlan.ref != null && proxyTargetPlan.ref.urlHash != 0
                && fastProxyHeadUrlHash != 0 && fastProxyHeadUrlHash == proxyTargetPlan.ref.urlHash
                && fh != null && fh.duration > 0
                && canReuseFastHead(fh, fastProxyHeadWant, fastProxyHeadChannels,
                        proxyTargetPlan, wantFor(proxyTargetPlan.ref))) {
            // Header duration gate (same 3 s rule as the fresh-read path below): a
            // wrong-cut stand-in whose stated duration differs from the playing
            // episode must not reuse the fast-pass head (ZERO story cut). Without
            // this, reuse would log "head reuse" and return the wrong file, leaving
            // only the later post-fetch gate at tryProxy to refuse it.
            if (target != null && target.durationSec > 0
                    && Math.abs(fh.duration - target.durationSec) > OneAheadProxy.DURATION_GATE_S) {
                lastRefFailure = "DURATION_GATE";
                return null;
            }
            double have = fh.head.end();
            double dur = fh.duration > 0 ? fh.duration : proxyTargetPlan.ref.durationSec;
            double need = dur > 0 ? Math.min(proxyWindow, dur) : proxyWindow;
            if (need <= have + 0.5 || (fh.duration > 0 && have >= fh.duration - 0.5)) {
                safeLog(headReuseLine(have, need, 0));
                return withFinale(fh, proxyTargetPlan.ref);
            }
        }
        return obtain(proxyTargetPlan, newFileBudget(dayBudget, fileBudgets), pins,
                target.durationSec > 0 ? target.durationSec : 0,
                Math.max(OneAheadProxy.DURATION_GATE_S,
                        OneAheadProxy.durationCapSec(target.durationSec > 0 ? target.durationSec : 0)));
    }

    /** Loads planned references already stored on disk (never downloads) for progressive early detection. */
    private List<EpisodeFeatures> loadCachedRefsForFast(OneAheadPlanner.FileRef target,
                                                        List<OneAheadPlanner.FileRef> candidates,
                                                        OneAheadPlanner.Usage usage,
                                                        EpisodeFeatures targetFeat,
                                                        List<String> pins, String[] pinOut) {
        List<EpisodeFeatures> out = new ArrayList<>();
        if (candidates == null || candidates.isEmpty() || targetFeat == null) return out;
        OneAheadPlanner.Outcome planned = planner.plan(target, candidates, usage);
        if (!planned.ok()) return out;
        OneAheadPlanner.Plan plan = planned.plan;
        pinOut[0] = pinnedBefore(plan, target.episodeId);
        String targetLang = TrackChooser.normalize(targetFeat.language);
        List<Double> refDurs = new ArrayList<>();
        for (OneAheadPlanner.FilePlan rp : plan.refs) {
            if (out.size() >= OneAheadPlanner.MAX_REFS) break;
            OneAheadPlanner.FileRef ref = rp.ref;
            OneAheadSmallRef.Entry small = smallRefs.get(ref.episodeId);
            boolean gated = small != null;
            if (small != null && small.resolved != null) {
                ref = small.resolved.ref;
                gated = small.resolved.gated;
            }
            String want = !targetLang.isEmpty() ? targetLang : effectiveWant(ref);
            String k = storedKeyFor(ref, targetLang);
            if (!features.has(k)) continue;
            features.pin(k);
            pins.add(k);
            EpisodeFeatures cached = features.load(k);
            if (cached == null || cached.head == null || sp67cS1IsShortHead(cached)) continue;
            boolean identityOk = cached.fileSize == ref.fileSize
                    && (ref.headHash == 0 || cached.headHash == ref.headHash)
                    && cachedLangOk(cached, want, ref);
            if (!identityOk) continue;
            double anchorDur = OneAheadGate.refAnchorDurationSec(planRuntimeSec, targetFeat.duration);
            if (gated && !OneAheadSmallRef.accepts(cached.duration, anchorDur, refDurs)) continue;
            if (sp66IsClip(cached, targetFeat.duration, "drop")) continue;
            if (cached.duration > 0 && anchorDur > 0) refDurs.add(cached.duration);
            out.add(withFinale(cached, ref));
        }
        return out;
    }

    /** SP-41e: reload the progressive detect-early references when the candidate list grew
     * after the first load (a later arrival may match where the first set found nothing).
     * Pure; lastSize is the count the current set was loaded at (-1 before the first load). */
    static boolean sp41eShouldReloadRefs(int lastSize, int curSize) {
        return curSize > lastSize;
    }

    /** Runs detect-early on the head in hand using already-stored references; delivers only when every gate holds. */
    private boolean tryProgressiveEarlyDetect(OneAheadPlanner.FileRef target, EpisodeFeatures feat,
                                              double readEnd, List<EpisodeFeatures> allRefs,
                                              String pinnedEp, Detector.PairMemo memo) {
        if (allRefs == null || allRefs.size() < EARLY_PUBLISH_MIN_REFS) return false;
        List<EpisodeFeatures> refs = new ArrayList<>(allRefs.size());
        for (EpisodeFeatures r : allRefs) {
            if (r == null || r.head == null) continue;
            double need = r.duration > 0 ? Math.min(readEnd, r.duration) : readEnd;
            if (r.head.end() >= need - 5.0 || (r.duration > 0 && r.head.end() >= r.duration - 0.5)) refs.add(r);
        }
        if (refs.size() < EARLY_PUBLISH_MIN_REFS || !pinnedInHand(refs, pinnedEp)) return false;
        if (guard.isCancelled() || !HeapGate.fits(HeapGate.DETECT_BYTES)) return false;
        long eh0 = System.currentTimeMillis();
        Detector.Segment intro = introOf(headsDetect(feat, refs, memo));
        if (intro == null) return false;
        String span = String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
        long ms = System.currentTimeMillis() - eh0, stepSec = Math.round(readEnd);
        boolean tight = tightIntro(intro);
        boolean inner = !tight && innerIntro(intro, null);
        if (!tight && !inner) {
            safeLog("detect-early step=" + stepSec + " intro=" + span + " ms=" + ms
                    + " refs=" + refs.size() + " held=button-only");
            return false;
        }
        if (touchesHeadEnd(intro, readEnd) || intro.end > readEnd - FastIntro.END_MARGIN_SEC
                || !sp67cS1AllowPublish(intro, refs)) {
            safeLog("detect-early step=" + stepSec + " intro=" + span + " ms=" + ms
                    + " refs=" + refs.size() + " held=end-outside");
            return false;
        }
        fastSeg = intro;
        fastSegSource = OneAheadResult.SOURCE;
        fastEarlyDelivered = true;
        storeEarlyIntro(target, feat, intro);
        String line = "detect-early step=" + stepSec + " intro=" + span + " ms=" + ms
                + " refs=" + refs.size() + (inner ? " inner=1" : "");
        lastEarlyPublishLog = line;
        safeLog(line);
        if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
        sp170AfterPublish(target, intro); // SP-170: measurement only, after the player was told
        return true;
    }

    private static Track sliceWindow(Track head, double from, double to) {
        if (head == null) return null;
        if (head.offset < from - 0.5 || head.end() > to + 0.5) {
            double s0 = Math.max(0.0, from - head.offset), s1 = Math.min(head.end() - head.offset, to - head.offset);
            // No overlap: the head is audio from a different file position, never the window.
            // All callers already handle a null track.
            if (s1 <= s0) return null;
            return head.slice(s0, s1);
        }
        return head;
    }

    private static EpisodeFeatures withHead(EpisodeFeatures f, Track h) {
        return new EpisodeFeatures(f.id, f.fileSize, f.headHash, f.language,
                f.duration, f.audioEnd, f.finale, h, f.tail, f.langRule, f.eof);
    }

    /** SP-32: keeps the widest prior head (by end) for step-loop reuse; never throws. */
    private void retainPrior(EpisodeFeatures f) {
        try {
            if (f == null || f.head == null) return;
            EpisodeFeatures cur = fastPriorFeat;
            if (cur == null || cur.head == null || f.head.end() > cur.head.end() + 0.5) fastPriorFeat = f;
        } catch (RuntimeException ignored) { }
    }

    /** Logs a prior-probe skip line and returns null (every silent prior exit goes through here). */
    private Outcome priorNull(String why, String detail) {
        safeLog(FastIntro.priorSkipLine(why, detail));
        return null;
    }

    /** Logs a prior-probe cancelled line and returns the cancelled outcome. */
    private Outcome priorCancelled(String stage, List<ByteBudget> budgets) {
        safeLog(FastIntro.priorSkipLine("cancelled", stage));
        return noTimes("cancelled", budgets);
    }

    /**
     * Prior-first theme probe: when stored results of other episodes of the show exist, reads the
     * spread window over their starts first and compares at once. A hit only decides where to
     * read next; delivery still requires strict prefix + end verification (and proxy alignment).
     */
    private Outcome tryFastPriorTheme(OneAheadPlanner.FileRef target, OneAheadPlanner.FileRef src,
                                      boolean proxy, OneAheadThemes.IntroLoader themeLoader,
                                      List<ByteBudget> budgets, ByteBudget dayBudget, List<String> pins,
                                      String day, long t00, boolean[] delivered, boolean[] themeEndRead) {
        List<Double> priorStarts = FastIntro.priorIntroStarts(new File(storeDir, "results"), target.videoId);
        if (priorStarts.isEmpty()) {
            return priorNull("no-prior", "vid=" + target.videoId + " n=0");
        }
        int priorMid = priorStarts.size() / 2;
        double priorStart = (priorStarts.size() & 1) == 1 ? priorStarts.get(priorMid)
                : 0.5 * (priorStarts.get(priorMid - 1) + priorStarts.get(priorMid));
        double priorDur = src.durationSec > 0 ? src.durationSec : target.durationSec;
        // SP-32 tight prior: stored start -5 s to stored start +25 s (~30 s of audio) around the
        // median, at the lifted pace from this first read. Falls back to the spread window only
        // when the tight one is out of range; the old 91 s spread (E23 45-136 s) can never recur.
        double[] win = FastIntro.priorTightWindowForStarts(priorStarts, priorDur);
        if (win == null) win = FastIntro.priorSpreadWindow(priorStarts, priorDur);
        if (win == null) {
            return priorNull("window", "vid=" + target.videoId + " n=" + priorStarts.size()
                    + " min=" + priorStarts.get(0) + " max=" + priorStarts.get(priorStarts.size() - 1)
                    + " dur=" + Math.round(priorDur));
        }
        // A probe window inside the first baseline step duplicates that step's read,
        // and its probe/prefix features cannot seed the step loop (non-zero-offset
        // heads), so on any miss it only delays the proven 0-45 s step. Let the
        // step loop handle short cold opens, with head reuse, exactly as before.
        if (win[1] <= FastIntro.STEP_SEC[0]) {
            return priorNull("window", "win=" + win[0] + "-" + win[1] + " step=" + FastIntro.STEP_SEC[0]);
        }
        // Target-only slow guard (SP-29 + SP-32): price the tight probe at the lifted pace
        // the read will actually get (burst, not the idle floor), so a 30 s probe on a big
        // target is skipped only when even lifted it exceeds the prior budget. Small targets
        // keep the deadline path (PriorC3 c3d2e pins probe-only on expiry); cached reads never skip.
        if (!proxy && !features.has(featureKey(src))
                && fastFirstStepEstSec(src, readPaceBps) > FAST_TARGET_MAX_EST_SEC) {
            double probeLenSec = win[1] - win[0];
            double probeEstSec = 0.0;
            if (src != null && src.fileSize > 0 && priorDur > 0 && readPaceBps > 0 && probeLenSec > 0) {
                long liftedBps = readPaceBps;
                try {
                    AdaptivePace ap0 = introPace;
                    AdaptivePace.IntroPeek pk0 = ap0 != null ? ap0.introPeek() : null;
                    if (pk0 != null && pk0.admissionEligible) {
                        if (pk0.estimateBps > 0) {
                            // Binding rule 3 (same as rule 1): measured probe prices at the
                            // measured rate, ceiling only caps it; never the 10MB/s ceiling
                            // on a 2MB/s link (would admit 50MB as <=5s, stalls 25s+).
                            liftedBps = Math.max(liftedBps,
                                    Math.min(AdaptivePace.CEILING_BPS, pk0.estimateBps));
                        }
                        // Unmeasured: keep the floor (fail closed); the step-0 probe
                        // measures first, the prior defers to it for large windows.
                    }
                } catch (RuntimeException ignored) { }
                probeEstSec = ((double) src.fileSize / priorDur) * probeLenSec / (double) liftedBps;
            }
            if (probeEstSec * 1000.0 > (double) fastPriorBudgetMs) {
                return priorNull("budget", "win=" + win[0] + "-" + win[1]
                        + " est_s=" + Math.round(probeEstSec));
            }
        }
        // Bounded prior: wall-clock deadline assigned immediately before the cand-0
        // fetch; every check below bounds the prior to deadline + one in-flight read
        // (an in-flight fetch is not interruptible). The step loop drives the loader
        // (candAt bumps wanted per index); the prior never calls requestUpTo.
        long priorDeadline = System.currentTimeMillis() + fastPriorBudgetMs;
        // Candidate 0 first: no probe read is spent when no theme clip exists yet.
        // (With the default no-wait poll the loop below would break at once on a null,
        // after the read and its delay/bytes were already paid.)
        OneAheadThemes.Cand first;
        if (fastThemeWaitMs <= 0L) {
            first = OneAheadThemes.pollReady(themeLoader, 0, fastGuard);
        } else {
            long wait0 = Math.min(fastThemeWaitMs, Math.max(0L, priorDeadline - System.currentTimeMillis()));
            first = themeLoader.candAt(0, wait0, fastGuard);
        }
        if (cancelSeen || fastGuard.isCancelled()) return priorCancelled("stage=cand-0", budgets);
        if (first == null) {
            return priorNull("first-null", "win=" + win[0] + "-" + win[1]);
        }
        long pr0 = System.currentTimeMillis(), pb0 = used(budgets);
        EpisodeFeatures probeFeat = obtainFastEndWindow(src, null, win[0], win[1], newFileBudget(dayBudget, budgets), pins);
        logBytes(day, budgets);
        safeLog(FastIntro.readLine(win[1], used(budgets) - pb0, System.currentTimeMillis() - pr0));
        // SP-32: keep the probe head even when the prior later cancels or misses, so the step
        // loop reuses its decoded-audio time range instead of re-downloading it (E23 wasted 9.9 s).
        retainPrior(probeFeat);
        if (cancelSeen) return priorCancelled("stage=probe win=" + win[0] + "-" + win[1], budgets);
        if (System.currentTimeMillis() > priorDeadline) {
            return priorNull("cancelled", "deadline stage=probe win=" + win[0] + "-" + win[1]);
        }
        Track probeTrack = probeFeat == null ? null : sliceWindow(probeFeat.head, win[0], win[1]);
        if (probeTrack == null || probeTrack.n <= 0) {
            return priorNull("probe-null", "win=" + win[0] + "-" + win[1]);
        }
        // Band-only locate on raw 8 kHz probe samples (no whole-probe prep FFT).
        float[] probeRaw = FastIntro.to8k(probeTrack);
        double probeOff = probeTrack.offset;
        long pm0 = System.currentTimeMillis();
        // Locate only across candidates (in-memory, no reads); then verify the located
        // hits in lagNcc order, bounded to 3 attempts, so one wrong-candidate or
        // wrong-speed short-probe locate does not abandon the prior path when the
        // next hit would pass strict verification (duplicates of one hit count once).
        List<FastIntro.ProbeHit> hits = new ArrayList<>();
        for (int ci = 0; ci < OneAheadThemeMatcher.MAX_CAND; ci++) {
            if (System.currentTimeMillis() > priorDeadline) {
                return priorNull("cancelled", "deadline stage=cands ci=" + ci);
            }
            OneAheadThemes.Cand cand;
            if (ci == 0) {
                cand = first;
            } else if (fastThemeWaitMs <= 0L || fastThemeWaitMs == THEME_WAIT_MS) {
                cand = OneAheadThemes.pollReady(themeLoader, ci, fastGuard);
            } else {
                long waitCi = Math.min(fastThemeWaitMs, Math.max(0L, priorDeadline - System.currentTimeMillis()));
                cand = themeLoader.candAt(ci, waitCi, fastGuard);
            }
            logBytes(day, budgets);
            if (cancelSeen || fastGuard.isCancelled()) return priorCancelled("stage=cands ci=" + ci, budgets);
            if (cand == null) break;
            FastIntro.ProbeHit hit = FastIntro.locateThemeInProbe(cand, probeRaw, probeOff, probeFeat.duration);
            if (hit != null) {
                boolean dup = false;
                for (FastIntro.ProbeHit h0 : hits) {
                    boolean sameCand = h0.cand == hit.cand
                            || (h0.cand != null && hit.cand != null && h0.cand.base != null
                            && h0.cand.base.equals(hit.cand.base));
                    if (sameCand && h0.speed == hit.speed && Math.abs(h0.coreStart - hit.coreStart) < 0.05) {
                        dup = true;
                        break;
                    }
                }
                if (!dup) hits.add(hit);
            }
        }
        if (hits.isEmpty()) {
            safeLog(FastIntro.priorLine(priorStart, win[0], win[1], false, System.currentTimeMillis() - pm0));
            return null;
        }
        safeLog(FastIntro.priorLine(priorStart, win[0], win[1], true, System.currentTimeMillis() - pm0));
        java.util.Collections.sort(hits, (a, b) -> Double.compare(b.lagNcc, a.lagNcc));
        // A failed prior attempt must not consume the job's single end-window verification:
        // the baseline steps below still verify their own theme candidates, and each
        // attempt below starts from the same end-read state as the job had on entry.
        boolean beforeEnd = themeEndRead[0];
        // Prior verify CPU (prefix + end + interior band verifies) is timed here and logged
        // from a finally block (delivery, deadline and cancel returns inside all log it);
        // priorLine ms covers the locate only, the step split covers the
        // windowed compare only (see FastIntro.splitLine).
        long priorVerifyMs = 0L;
        try {
        for (int hi2 = 0; hi2 < Math.min(3, hits.size()); hi2++) {
        if (System.currentTimeMillis() > priorDeadline) {
            themeEndRead[0] = beforeEnd;
            return priorNull("cancelled", "deadline stage=verify hi=" + hi2);
        }
        FastIntro.ProbeHit best = hits.get(hi2);
        themeEndRead[0] = beforeEnd;
        double prefFrom = Math.max(0.0, Math.floor(best.coreStart * 10.0) / 10.0);
        double prefTo = Math.min(probeFeat.duration, Math.min(best.coreEnd, prefFrom + FastIntro.PRIOR_PREFIX_SEC));
        EpisodeFeatures prefFeat = null;
        Track prefTrack = null;
        if (probeFeat.head.offset <= prefFrom + 0.05 && probeFeat.head.end() >= prefTo - 0.1) {
            prefFeat = probeFeat;
            prefTrack = sliceWindow(probeFeat.head, prefFrom, prefTo);
        } else if (probeTrack.offset <= prefFrom + 0.05 && probeTrack.end() > prefFrom + 1.0 && probeTrack.end() < prefTo - 0.1) {
            long xr0 = System.currentTimeMillis(), xb0 = used(budgets);
            EpisodeFeatures ext = obtainFastEndWindow(src, null, probeTrack.end(), prefTo, newFileBudget(dayBudget, budgets), pins);
            logBytes(day, budgets);
            safeLog(FastIntro.readLine(prefTo, used(budgets) - xb0, System.currentTimeMillis() - xr0));
            if (cancelSeen) return priorCancelled("stage=pref-ext hi=" + hi2, budgets);
            Track joined = ext == null || ext.head == null ? null
                    : (ext.head.offset <= probeTrack.offset && ext.head.end() >= prefTo - 0.5 ? ext.head : concatHead(probeTrack, ext.head));
            if (joined != null) { prefTrack = joined; prefFeat = withHead(probeFeat, joined); }
        }
        if (prefTrack == null) {
            long xr0 = System.currentTimeMillis(), xb0 = used(budgets);
            prefFeat = obtainFastEndWindow(src, probeFeat, prefFrom, prefTo, newFileBudget(dayBudget, budgets), pins);
            logBytes(day, budgets);
            safeLog(FastIntro.readLine(prefTo, used(budgets) - xb0, System.currentTimeMillis() - xr0));
            if (cancelSeen) return priorCancelled("stage=prefix hi=" + hi2, budgets);
            prefTrack = prefFeat == null ? null : sliceWindow(prefFeat.head, prefFrom, prefTo);
        }
        Track endTrack = null;
        long pv0 = System.currentTimeMillis();
        FastIntro.ThemeFound tf = FastIntro.verifyThemePrefixAt(best, prefTrack, probeFeat.duration);
        priorVerifyMs += System.currentTimeMillis() - pv0;
        if (tf != null && tf.needsEndWindow) {
            if (!themeEndRead[0]) {
                if (System.currentTimeMillis() > priorDeadline) {
                    themeEndRead[0] = beforeEnd;
                    return priorNull("cancelled", "deadline stage=end hi=" + hi2);
                }
                themeEndRead[0] = true;
                double winTo = Math.min(probeFeat.duration, Math.round(tf.coreEnd * 10.0) / 10.0);
                double winFrom = Math.max(0.0, winTo - FastIntro.THEME_END_WIN_SEC);
                if (winTo - winFrom >= OneAheadThemeMatcher.WIN_S) {
                    long er0 = System.currentTimeMillis(), eb0 = used(budgets);
                    EpisodeFeatures endFeat = obtainFastEndWindow(src, prefFeat, winFrom, winTo, newFileBudget(dayBudget, budgets), pins);
                    logBytes(day, budgets);
                    safeLog(FastIntro.readLine(winTo, used(budgets) - eb0, System.currentTimeMillis() - er0));
                    if (cancelSeen) return priorCancelled("stage=end hi=" + hi2, budgets);
                    endTrack = endFeat == null ? null : sliceWindow(endFeat.head, winFrom, winTo);
                    long ev0 = System.currentTimeMillis();
                    tf = FastIntro.verifyThemeEnd(tf, endTrack);
                    priorVerifyMs += System.currentTimeMillis() - ev0;
                } else tf = null;
            } else tf = null;
        }
        if (tf != null && !tf.needsEndWindow) {
            // The verified prefix (<= PRIOR_PREFIX_SEC) plus the verified end window
            // (THEME_END_WIN_SEC) must not be the only evidence for a longer span:
            // a head sting plus a tail reprise one theme-length apart would pass
            // both while the delivered skip swallows the story between them. Read
            // and verify interior windows tiling the gap before any delivery; on
            // failure this hit is dropped and the baseline steps decide. Tile to
            // actual verified edges (not planned): the gap starts at the prefix
            // track's real end and ends at the end track's real start.
            double endWinFrom = Math.max(tf.coreStart, endTrack != null ? endTrack.offset : tf.coreEnd);
            double gapFrom = prefTrack.end();
            while (tf != null && gapFrom < endWinFrom - 0.05) {
                if (System.currentTimeMillis() > priorDeadline) {
                    themeEndRead[0] = beforeEnd;
                    return priorNull("cancelled", "deadline stage=mid hi=" + hi2);
                }
                double wFrom = Math.max(tf.coreStart,
                        Math.min(gapFrom, endWinFrom - FastIntro.THEME_END_WIN_SEC));
                double wTo = Math.min(probeFeat.duration, wFrom + FastIntro.THEME_END_WIN_SEC);
                if (wTo - wFrom < OneAheadThemeMatcher.WIN_S || wTo <= gapFrom) { tf = null; break; }
                long mr0 = System.currentTimeMillis(), mb0 = used(budgets);
                EpisodeFeatures midFeat = obtainFastEndWindow(src, prefFeat, wFrom, wTo, newFileBudget(dayBudget, budgets), pins);
                logBytes(day, budgets);
                safeLog(FastIntro.readLine(wTo, used(budgets) - mb0, System.currentTimeMillis() - mr0));
                if (cancelSeen) return priorCancelled("stage=mid hi=" + hi2, budgets);
                Track midTrack = midFeat == null ? null : sliceWindow(midFeat.head, wFrom, wTo);
                if (midTrack == null || midTrack.offset > gapFrom + 0.05) { tf = null; break; }
                long mv0 = System.currentTimeMillis();
                boolean midOk = FastIntro.verifyThemeInterior(tf, midTrack);
                priorVerifyMs += System.currentTimeMillis() - mv0;
                if (!midOk) { tf = null; break; }
                double nextGap = Math.min(wTo, midTrack.end());
                if (!(nextGap > gapFrom + 1e-9)) { tf = null; break; }
                gapFrom = nextGap;
            }
        }
        if (tf != null && !tf.needsEndWindow) {
            long themeAtMs = Math.max(0, System.currentTimeMillis() - (streamPickMs > 0 ? streamPickMs : t00));
            double[] edges = OneAheadThemeMatcher.trimmed(tf.start, tf.end);
            double tDur = probeFeat.duration;
            if (edges != null && proxy) {
                EpisodeFeatures alignFeat = prefFeat != null ? prefFeat : probeFeat;
                double needSpan = OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S;
                double[] cWin = OneAheadThemeConfirm.confirmWindow(tf.start, tf.end);
                double needEnd = Math.max(alignFeat.head.offset + needSpan,
                        cWin != null ? cWin[1] + OneAheadThemeConfirm.SEARCH_S : 0.0);
                if (alignFeat.head.end() < Math.min(probeFeat.duration, needEnd) - 0.5) {
                    double aTo = Math.min(probeFeat.duration, needEnd);
                    double aFrom = aTo - alignFeat.head.offset < needSpan ? Math.max(0.0, aTo - needSpan) : alignFeat.head.offset;
                    EpisodeFeatures af = aFrom >= alignFeat.head.offset - 0.05 && aTo > alignFeat.head.end() + 0.1
                            ? obtainFastEndWindow(src, null, alignFeat.head.end(), aTo, newFileBudget(dayBudget, budgets), pins)
                            : obtainFastEndWindow(src, alignFeat, aFrom, aTo, newFileBudget(dayBudget, budgets), pins);
                    logBytes(day, budgets);
                    if (cancelSeen) return priorCancelled("stage=proxy-align", budgets);
                    if (af != null && af.head != null) {
                        Track j = af.head.offset >= alignFeat.head.end() - 0.5 ? concatHead(alignFeat.head, af.head) : af.head;
                        if (j != null) alignFeat = withHead(alignFeat, j);
                    }
                }
                if (System.currentTimeMillis() > priorDeadline) {
                    themeEndRead[0] = beforeEnd;
                    return priorNull("cancelled", "deadline stage=proxy-align");
                }
                double[] mapped = mapProxyFast(target, alignFeat, new FastIntro.Found(tf.start, tf.end, tf.lagNcc, 2), edges, budgets, dayBudget);
                logBytes(day, budgets);
                if (cancelSeen) return priorCancelled("stage=proxy-align mapped", budgets);
                edges = mapped != null ? new double[]{mapped[0], mapped[1]} : null;
                if (mapped != null && target.durationSec > 0) tDur = target.durationSec;
            }
            if (edges != null && edges[1] > edges[0]) {
                safeLog(FastIntro.themeLine(tf.clip, edges[0], edges[1], tf.lagNcc, tf.median, tf.hiN, themeAtMs));
                deliverFast(target, probeFeat, proxy, tDur, edges, new FastIntro.Found(edges[0], edges[1], tf.lagNcc, 0), OneAheadResult.THEME);
                delivered[0] = true;
                return null;
            }
        }
        // No delivery for this hit: hand its end-window read back, so the next hit
        // (and later the baseline steps) verifies exactly as without this attempt.
        themeEndRead[0] = beforeEnd;
        }
        } finally {
        if (!hits.isEmpty()) safeLog(FastIntro.priorVerifyLine(priorVerifyMs));
        }
        return priorNull("no-delivery", "hits=" + hits.size());
    }

    /**
     * Fast pass of a playing-episode job, before the proxy and the plan: match the
     * season's stored intro template against progressive head reads of the playing file
     * (its small proxy copy when the proxy rule picks one) and deliver a safe lock
     * through the early-intro store. When reading the target and template matching delivers
     * nothing at a step, runs the same early detector over already-stored references and
     * keeps the decoded target head for the normal job to reuse. Returns an outcome only
     * when the read was cancelled; null otherwise. Never throws.
     */
    private Outcome fastPass(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> candidates,
                             OneAheadPlanner.Usage usage, List<OneAheadPlanner.FileRef> proxyRows,
                             List<OneAheadPlanner.FileRef> liveRows, String day) {
        List<ByteBudget> budgets = new ArrayList<>();
        List<String> pins = new ArrayList<>();
        Detector.PairMemo fastMemo = new Detector.PairMemo();
        String fastThemeKey = (target == null ? "" : target.episodeId + "|" + target.fileSize + "|" + target.headHash)
                + "#" + (++fastThemeJobSeq);
        FastIntro.FastThemeState fastThemeState = new FastIntro.FastThemeState(fastThemeKey);
        lastFastThemeState = fastThemeState;
        OneAheadThemes.IntroLoader themeLoader = null;
        long t00 = System.currentTimeMillis();
        lastFastSkip = null;
        lastFastNoMatchGate = null;
        sp344Src = null;
        sp344Loader = null;
        fastPrefixKept = false;
        lastFastTargetOnly = null;
        lastSp31cStart = null;
        fastSourceLogs.clear();
        try {
            if (!(target.durationSec > 0) || !Double.isFinite(target.durationSec)
                    || target.fileSize <= 0 || target.headHash == 0) {
                lastFastSkip = FastIntro.skipLine("no-identity");
                safeLog(lastFastSkip);
                return null;
            }
            File featureDir = new File(storeDir, "features");
            List<LiveEarTemplate.Template> tpls = LiveEarTemplate.loadAll(featureDir,
                    LiveEarTemplate.seasonOf(target.videoId), LiveEarTemplate.TYPE_INTRO);
            boolean themeReady = fastThemeFeed != null
                    || OneAheadThemes.fastThemeReady(storeDir, PlayingChecks.metaIdOf(target.videoId), target.videoId, 0L);
            if (tpls.isEmpty() && !themeReady) {
                lastFastSkip = FastIntro.skipLine("no-template");
                safeLog(lastFastSkip);
                return null;
            }
            String audioSrc = fetcher instanceof DemuxFeatureFetcher
                    ? ((DemuxFeatureFetcher) fetcher).audioSource() : "";
            String wantLang = fastWantLang(target, audioSrc);
            List<OneAheadPlanner.FileRef> allProxies = windows != null
                    ? OneAheadProxy.pickOrdered(target, proxyRows, this::hasStoredProxy) : java.util.Collections.emptyList();
            // SP-21 (int/p56): split stand-ins by language; SP-14 (this side): adaptive gate + paced-proxy scope.
            List<OneAheadPlanner.FileRef> sameProxies = new ArrayList<>();
            List<OneAheadPlanner.FileRef> otherProxies = new ArrayList<>();
            for (OneAheadPlanner.FileRef r : allProxies) {
                if (isOtherLangStandIn(r, wantLang)) {
                    if (otherProxies.size() < MAX_PROXY_TRIES) otherProxies.add(r);
                } else {
                    if (sameProxies.size() < MAX_PROXY_TRIES) sameProxies.add(r);
                }
            }
            boolean targetCached = features.has(featureKey(target));
            double targetEstSec = targetCached ? 0.0 : fastFirstStepEstSec(target, readPaceBps);
            // SP-31c: the measured/lifted pace decides (SP-14 lift), not the 4 MB/s floor.
            // A lift-admitted target starts at once; only a truly-too-slow target waits.
            String liftSkip = targetCached ? null : fastTargetSlowSkip(target, 0.0, FastIntro.STEP_SEC[0]);
            boolean targetTooSlow = liftSkip != null;
            // SP-31d: when the target is refused the stand-in is the only path: wait for the
            // late background (up to the probe cap) for the first stand-in instead of skipping
            // at once. Admitted targets start at once (no wait). Keeps SP-31 locking/job-guard rules.
            // SP-31c: never wait idle when the lift admits the target; waited_ms is tracked for the log.
            long sp31cWaitStart = System.currentTimeMillis();
            boolean sp31cHadProxy = !sameProxies.isEmpty() || !otherProxies.isEmpty();
            boolean sp31cWaited = false;
            if (targetTooSlow && sameProxies.isEmpty() && otherProxies.isEmpty()
                    && windows != null && liveRows != null && lateProbes != null && introPace != null) {
                sp31cWaited = true;
                long waitEnd = System.currentTimeMillis() + OneAheadProxyProbe.PROBE_CAP_MS;
                while (System.currentTimeMillis() < waitEnd) {
                    if (guard.isCancelled()) break;
                    OneAheadProxyProbe.Late lateCk = lateProbes;
                    // SP-131: "the late probes are done" is read BEFORE the look at their rows and acted on only
                    // AFTER it. The probes hand over a row and then finish (done is set in their finally), usually
                    // inside one 50 ms sleep of this loop, so leaving on done first threw away the very stand-in
                    // the loop was waiting for: TV round ZTd, every file over about 2.5 GB (seven episodes) printed
                    // "proxy decision final ... reason=ok" and, the same second, "fast-intro skip
                    // why=target-too-slow", and the quick search (which finds a stored theme song whole, its
                    // end included, on the small copy) never ran.
                    boolean lateDone = lateCk != null && lateCk.done;
                    List<OneAheadPlanner.FileRef> fresh = null;
                    try {
                        if (liveRows != null) synchronized (liveRows) { fresh = new ArrayList<>(liveRows); }
                    } catch (Throwable ignored) { }
                    if (fresh != null && !fresh.isEmpty()) {
                        List<OneAheadPlanner.FileRef> ordered = OneAheadProxy.pickOrdered(target, fresh, this::hasStoredProxy);
                        List<OneAheadPlanner.FileRef> freshSame = new ArrayList<>();
                        List<OneAheadPlanner.FileRef> freshOther = new ArrayList<>();
                        for (OneAheadPlanner.FileRef r : ordered) {
                            if (isOtherLangStandIn(r, wantLang)) {
                                if (freshOther.size() < MAX_PROXY_TRIES) freshOther.add(r);
                            } else {
                                if (freshSame.size() < MAX_PROXY_TRIES) freshSame.add(r);
                            }
                        }
                        if (!freshSame.isEmpty() || !freshOther.isEmpty()) {
                            sameProxies = freshSame;
                            otherProxies = freshOther;
                            break;
                        }
                    }
                    if (lateDone) break;
                    try { Thread.sleep(50L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                }
            }
            List<OneAheadPlanner.FileRef> fastProxies;
            boolean usingOtherLang = false;
            String choiceWhy, choiceLang;
            if (!sameProxies.isEmpty()) {
                fastProxies = sameProxies;
                choiceWhy = wantLang.isEmpty() ? "stand-in" : "same-lang";
                choiceLang = !wantLang.isEmpty() ? wantLang : standInLang(sameProxies.get(0));
            } else if (!otherProxies.isEmpty() && targetTooSlow) {
                fastProxies = otherProxies;
                usingOtherLang = true;
                choiceWhy = "other-lang-only";
                choiceLang = standInLang(otherProxies.get(0));
            } else {
                if (targetTooSlow) {
                    // SP-14 + SP-29 merged: SP-14 paced gate keeps the final word
                    // when pacing is active (introPace != null: d1d/d1e slow/
                    // unmeasured must still skip); SP-29 target-only fall-through
                    // runs when the gate admits or when unpaced (null pace:
                    // SP-29 null-pace tests + ThemeNow Side A fall through).
                    // When falling through, log the SP-29 target-only line.
                    // SP-31c: liftSkip is the measured/lifted verdict computed above.
                    if (liftSkip != null && introPace != null) {
                        lastFastSkip = liftSkip;
                        safeLog(lastFastSkip);
                        return null;
                    }
                    String targetOnlyLine = FastIntro.targetOnlyLine(targetEstSec);
                    safeLog(targetOnlyLine);
                    lastFastTargetOnly = targetOnlyLine;
                }
                fastProxies = java.util.Collections.emptyList();
                choiceWhy = otherProxies.isEmpty() ? "no-stand-in" : "stand-in-other-lang";
                choiceLang = wantLang;
            }
            ByteBudget dayBudget = new ByteBudget(OneAheadPlanner.DAY_CAP, attempts.bytesToday(day), null);
            fastGuard = fastGuard();
            if (themeReady) {
                themeLoader = new OneAheadThemes.IntroLoader(
                        storeDir, PlayingChecks.metaIdOf(target.videoId), target.videoId,
                        fastGuard, newFileBudget(dayBudget, budgets), readPaceBps,
                        fastThemeFeed).start();
                lastThemeLoader = themeLoader;
            }
            List<LiveEarMatcher.Prepared> preps = FastIntro.prepare(tpls);
            int pass = 0;
            int proxyIdx = 0;
            OneAheadPlanner.FileRef proxy = fastProxies.isEmpty() ? null : fastProxies.get(0);
            // SP-32: the intro-search lift covers fastPass window reads on the target AND on the
            // stand-in (same critical path; X10 stand-in reads were pace-held 16.3 s at 4.0).
            // The outer arm (runOnce fastPass arm) stays on through fastPass; the finally after
            // fastPass + the target-head re-arm still bound it. Background tails/refs stay paced.
            // SP-14 C5/C6 (this side): per-step adaptive gate flag for the si > 0 loop below.
            // SP-32 C5: every speed/size gate in the loop prices the file the fast
            // pass actually reads (src: the stand-in when one is chosen, else the
            // playing file), never the playing file while its bytes are not read.
            // (E4: a 6.4 GB playing file priced ~133 s at 4 MB/s ended the search
            // after step 120; the 163 MB stand-in prices ~3 s and runs the 240 s
            // step the 117 s song needs. Link speed stays pace-shared: there is no
            // per-file measured speed, so size/duration is the operative change.)
            OneAheadPlanner.FileRef src = proxy != null ? proxy : target;
            if (proxy != null) markStandIn(proxy);
            boolean step0NeededBypass =
                    fastStepEstSec(src, 0.0, FastIntro.STEP_SEC[0], readPaceBps) > FAST_TARGET_MAX_EST_SEC;
            String choiceLine = FastIntro.sourceLine(proxy != null ? "stand-in" : "playing", choiceLang, choiceWhy);
            fastSourceLogs.add(choiceLine);
            safeLog(choiceLine);
            long startDelayMs = Math.max(0L, System.currentTimeMillis() - (streamPickMs > 0 ? streamPickMs : t00));
            lastFastStartDelayMs = startDelayMs;
            lastFastStart = FastIntro.startLine(target.videoId, proxy != null ? "proxy" : "target",
                    FastIntro.maxSupport(tpls), startDelayMs);
            safeLog(lastFastStart);
            // SP-31c: never wait idle for probes; report the pre-start probe wait.
            long sp31cWaitedMs = Math.max(0L, System.currentTimeMillis() - sp31cWaitStart);
            String sp31cWhy;
            if (sp31cHadProxy) sp31cWhy = "stand-in-ready";
            else if (!sp31cWaited) sp31cWhy = "no-stand-in-start-target";
            else if (proxy != null) sp31cWhy = "waited-stand-in-arrived";
            else sp31cWhy = "waited-no-stand-in";
            safeLog("sp31c fast-intro start src=" + (proxy != null ? "proxy" : "target")
                    + " waited_ms=" + sp31cWaitedMs + " why=" + sp31cWhy);
            lastSp31cStart = "sp31c fast-intro start src=" + (proxy != null ? "proxy" : "target")
                    + " waited_ms=" + sp31cWaitedMs + " why=" + sp31cWhy;
            fastPriorFeat = null; // SP-32: prior head retained per fastPass for step-loop reuse.
            OneAheadPlanner.FilePlan srcBase = fastPlan(src, 0, FastIntro.STEP_SEC[0]);
            EpisodeFeatures feat = null;
            List<double[]> neighbours = null;
            List<EpisodeFeatures> progRefs = null;
            boolean progLoaded = false;
            int progCandsSize = -1; // candidate count progRefs was loaded at (SP-41e retry below)
            boolean themeEndRead = false;
            String progPin = null;
            double sweepFrom = FastIntro.SWEEP_FROM_SEC;
            int themeNextCi = 0;
            // SP-25: first theme-block entry starts the bounded clip wait (up to
            // THEME_WAIT_MS total): the theme step runs the moment the clip arrives.
            // Shared with the prior probe so prior + steps stay within one total bound.
            long themeWaitStartMs = themeLoader != null ? System.currentTimeMillis() : -1L;
            if (themeLoader != null) {
                boolean[] priorDelivered = {false};
                boolean[] priorEndRead = {themeEndRead};
                Outcome priorCancel = tryFastPriorTheme(target, src, proxy != null, themeLoader,
                        budgets, dayBudget, pins, day, t00, priorDelivered, priorEndRead);
                themeEndRead = priorEndRead[0];
                if (priorCancel != null) return priorCancel;
                if (priorDelivered[0]) return null;
            }
            for (int si = 0; si < FastIntro.STEP_SEC.length; si++) {
                double to = FastIntro.STEP_SEC[si];
                // SP-31c CFX: a stand-in answering late takes over the remaining windows when
                // faster. Stand-in rows carry no duration (proxyRefs stamps 0: the head probe
                // measures size, never a runtime), so price them with the target's runtime
                // (same episode). When the target itself is blocked for this step, wait for
                // late probes up to the remaining probe cap before falling through.
                if (si > 0 && proxy == null && liveRows != null && windows != null) {
                    double cFrom = feat != null && feat.head != null ? feat.head.end() : 0.0;
                    double tUpto = Math.min(to, target.durationSec);
                    boolean targetStepBlocked = step0NeededBypass && introPace != null
                            && tUpto > cFrom + 0.5 && fastTargetSlowSkip(target, cFrom, tUpto) != null;
                    long stepWaitEnd = (targetStepBlocked && lateProbes != null)
                            ? sp31cWaitStart + OneAheadProxyProbe.PROBE_CAP_MS : 0L;
                    OneAheadPlanner.FileRef bestSame = null;
                    while (true) {
                        List<OneAheadPlanner.FileRef> fresh = null;
                        try { synchronized (liveRows) { fresh = new ArrayList<>(liveRows); } } catch (Throwable ignored) { }
                        if (fresh != null && !fresh.isEmpty()) {
                            for (OneAheadPlanner.FileRef r : OneAheadProxy.pickOrdered(target, fresh, this::hasStoredProxy)) {
                                if (!isOtherLangStandIn(r, wantLang)) { bestSame = r; break; }
                            }
                        }
                        if (bestSame != null || System.currentTimeMillis() >= stepWaitEnd || guard.isCancelled()) break;
                        OneAheadProxyProbe.Late lateCk = lateProbes;
                        if (lateCk == null || lateCk.done) break;
                        try { Thread.sleep(50L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                    }
                    if (bestSame != null) {
                        OneAheadPlanner.FileRef cand = bestSame.durationSec > 0 ? bestSame
                                : new OneAheadPlanner.FileRef(bestSame.episodeId, bestSame.videoId, bestSame.urlHash,
                                        bestSame.fileSize, bestSame.headHash, target.durationSec, bestSame.container,
                                        bestSame.finale, bestSame.cached, bestSame.language, bestSame.channels(),
                                        bestSame.estimatedFullBytes, bestSame.playedLang, bestSame.remembered,
                                        bestSame.detectorLang, bestSame.profileLang)
                                        .withStandInLang(bestSame.otherLang, bestSame.probedLang);
                        double pUpto = Math.min(to, cand.durationSec);
                        if (tUpto > cFrom + 0.5 && pUpto > cFrom + 0.5
                                && (targetStepBlocked
                                        || fastStepEstSec(cand, 0.0, pUpto, readPaceBps)
                                        < fastStepEstSec(target, cFrom, tUpto, readPaceBps))) {
                            proxy = cand;
                            src = proxy;
                            markStandIn(proxy); // SP-41z r2 B4: fastPass stand-in switch keeps the stand-in ceiling
                            srcBase = fastPlan(src, 0, FastIntro.STEP_SEC[0]);
                            step0NeededBypass = fastStepEstSec(src, 0.0, FastIntro.STEP_SEC[0], readPaceBps) > FAST_TARGET_MAX_EST_SEC;
                            fastProxies = java.util.Collections.singletonList(proxy);
                            proxyIdx = 0;
                            feat = null;
                            fastPrefixKept = false;
                            sweepFrom = FastIntro.SWEEP_FROM_SEC;
                            fastThemeState.reset();
                            safeLog("sp31c take-over src=proxy why=late-stand-in-faster");
                        }
                    }
                }
                double prevEnd = feat == null || feat.head == null ? -1 : feat.head.end();
                if (si > 0 && step0NeededBypass && introPace != null) {
                    // SP-14 + SP-29 merged: progressive gate only when pacing is
                    // active. Unpaced (null introPace) SP-29 target-only runs all
                    // steps (SP-29 null-pace tests); paced d1d/d1e/m4 still skip.
                    // SP-32 C1 + CFX c4: very large remux (>2.4GB) admitted at the lift
                    // stops after step 0 so the retained fastHead covers the rest via
                    // target-head; but only when the link is genuinely fast (step 0
                    // itself still fits at the now-measured rate). A measured slow
                    // link (step 0 slow at measured 2MB/s) falls through to the
                    // general gate below, which logs target-too-slow and aborts
                    // instead of breaking cleanly into unguarded reads.
                    // (Deviates from Carbon's ungated snippet: the >2.4GB gate is
                    // retained so 1.44GB d1e and 2.20GB m4-step1 keep their pinned
                    // skip contract; removing it flips those 2 passing tests to
                    // silent break. The 2.3GB cliff Carbon notes has no test; the
                    // measured-slow stall — the safety hole — is fixed here.)
                    // SP-32 C5: the size gate prices the file being read (src), kept
                    // for target reads. A large playing file with a small stand-in
                    // must not stop the stand-in search (E4: 6.4 GB vs 163 MB).
                    if (src != null && src.fileSize > 2_400_000_000L
                            && feat != null && feat.head != null
                            && fastTargetSlowSkip(src, 0.0, FastIntro.STEP_SEC[0]) == null) {
                    // SP-31h: same unread-span fix as the general gate below, scoped to
                    // the 1.92-2.88 GB 24-min band (other durations keep SP-32 pins).
                    double cFrom = (Double.isFinite(prevEnd) && prevEnd > 0
                            && (fastPrefixKept || isSp31hBand(src))) ? prevEnd : 0.0;
                        double cUpto = Math.min(to, src.durationSec);
                        if (cUpto > cFrom + 0.5 && fastTargetSlowSkip(src, cFrom, cUpto) != null) {
                            try {
                                AdaptivePace.IntroPeek pkC1 = introPace.introPeek();
                                // Exit step loop cleanly so fastHead is retained and
                                // target-head covers the rest without setting lastFastSkip.
                                if (pkC1 != null && pkC1.admissionEligible && feat != null && feat.head != null) {
                                    lastFastNoMatchGate = "large-target-stop";
                                    safeLog(FastIntro.skipLine("no-match") + " gate=" + lastFastNoMatchGate);
                                    break;
                                }
                            } catch (RuntimeException ignored) { }
                            // Slow but not eligible: fall through to the
                            // general gate below, which logs target-too-slow and returns.
                        }
                    }
                    // SP-31h: price the unread span for the 1.92-2.88 GB 24-min band
                    // (SP-32 C5 prices src, kept). si=0 reads via obtain (feat was
                    // null), so fastPrefixKept is still false here (only extendFast
                    // sets it); gating the admit price on it re-prices 0..to and
                    // aborts lift-admitted band targets at si=1. Other sizes and
                    // durations keep the pinned SP-32 whole-price contract.
                    double from = (Double.isFinite(prevEnd) && prevEnd > 0
                            && (fastPrefixKept || isSp31hBand(src))) ? prevEnd : 0.0;
                    double upto = Math.min(to, src.durationSec);
                    if (upto > from + 0.5) {
                        String slowSkip = fastTargetSlowSkip(src, from, upto);
                        if (slowSkip != null) {
                            lastFastSkip = slowSkip;
                            safeLog(lastFastSkip);
                            return null;
                        }
                    }
                }
                long r0 = System.currentTimeMillis(), b0 = used(budgets);
                // SP-32: reuse a retained prior head (58-88 fills 45-120) before any fresh read.
                EpisodeFeatures reused = priorStepFeat(src, feat, to, budgets, dayBudget, pins);
                feat = reused != null ? reused
                        : feat == null
                        ? obtain(fastPlan(src, 0, to), newFileBudget(dayBudget, budgets), pins)
                        : extendFast(srcBase, feat, to, budgets, dayBudget, pins);
                logBytes(day, budgets);
                double readEnd = feat == null || feat.head == null ? to : feat.head.end();
                safeLog(FastIntro.readLine(readEnd, used(budgets) - b0, System.currentTimeMillis() - r0));
                if (cancelSeen) return noTimes("cancelled", budgets);
                while ((feat == null || feat.head == null) && si == 0 && proxy != null
                        && proxyIdx + 1 < fastProxies.size()) {
                    proxy = fastProxies.get(++proxyIdx);
                    src = proxy;
                    markStandIn(proxy);
                    srcBase = fastPlan(src, 0, FastIntro.STEP_SEC[0]);
                    long r1 = System.currentTimeMillis(), b1 = used(budgets);
                    feat = obtain(fastPlan(src, 0, to), newFileBudget(dayBudget, budgets), pins);
                    logBytes(day, budgets);
                    readEnd = feat == null || feat.head == null ? to : feat.head.end();
                    safeLog(FastIntro.readLine(readEnd, used(budgets) - b1, System.currentTimeMillis() - r1));
                    if (cancelSeen) return noTimes("cancelled", budgets);
                }
                String fallthroughWhy = null;
                if (si == 0 && proxy != null && feat != null && feat.head != null
                        && !usingOtherLang && !wantLang.isEmpty()) {
                    String gotLang = TrackChooser.normalize(feat.language);
                    if (!gotLang.isEmpty() && !gotLang.equals(wantLang)) {
                        OneAheadPlanner.FileRef firstOtherProxy = proxy;
                        EpisodeFeatures firstOtherFeat = feat;
                        boolean matched = false;
                        while (proxyIdx + 1 < fastProxies.size()) {
                            proxy = fastProxies.get(++proxyIdx);
                            src = proxy;
                            markStandIn(proxy); // SP-41z r2 B4: fastPass stand-in switch keeps the stand-in ceiling
                            srcBase = fastPlan(src, 0, FastIntro.STEP_SEC[0]);
                            long r2 = System.currentTimeMillis(), b2 = used(budgets);
                            feat = obtain(fastPlan(src, 0, to), newFileBudget(dayBudget, budgets), pins);
                            logBytes(day, budgets);
                            readEnd = feat == null || feat.head == null ? to : feat.head.end();
                            safeLog(FastIntro.readLine(readEnd, used(budgets) - b2, System.currentTimeMillis() - r2));
                            if (cancelSeen) return noTimes("cancelled", budgets);
                            if (feat != null && feat.head != null) {
                                String gl = TrackChooser.normalize(feat.language);
                                if (gl.isEmpty() || gl.equals(wantLang)) { matched = true; break; }
                            }
                        }
                        if (!matched) {
                            if (!targetTooSlow && pass == 0) {
                                fallthroughWhy = "stand-in-other-lang";
                            } else {
                                proxy = firstOtherProxy;
                                src = proxy;
                                markStandIn(proxy); // SP-41z r2 B4: fastPass stand-in switch keeps the stand-in ceiling
                                srcBase = fastPlan(src, 0, FastIntro.STEP_SEC[0]);
                                feat = firstOtherFeat;
                                readEnd = feat.head.end();
                                usingOtherLang = true;
                            }
                        }
                    }
                }
                if (fallthroughWhy == null && (feat == null || feat.head == null)) {
                    if (usingOtherLang && pass == 0) {
                        fallthroughWhy = "other-lang-unreadable";
                    } else {
                        safeLog(FastIntro.skipLine("unreadable"));
                        return null;
                    }
                }
                if (fallthroughWhy == null) {
                if (proxy == null) {
                    fastHead = feat;
                    fastHeadFromLiveHead = false;
                    fastHeadWant = effectiveWant(target);
                    fastHeadChannels = target.channels();
                } else {
                    fastProxyHead = feat;
                    fastProxyHeadWant = effectiveWant(proxy);
                    fastProxyHeadChannels = proxy.channels();
                    fastProxyHeadUrlHash = proxy.urlHash;
                }
                if (prevEnd >= 0 && !fastPrefixKept) {
                    sweepFrom = FastIntro.SWEEP_FROM_SEC;
                    fastThemeState.reset();
                }
                boolean last = si + 1 >= FastIntro.STEP_SEC.length || readEnd >= feat.duration - 0.5;
                boolean grew = readEnd > prevEnd + 0.001;
                if (grew) themeNextCi = 0;
                FastIntro.Found found = grew ? FastIntro.matchPrepared(preps, feat.head, feat.duration, sweepFrom) : null;
                long atMs = Math.max(0, System.currentTimeMillis() - (streamPickMs > 0 ? streamPickMs : t00));
                boolean delivered = false, stopAfterStep = false, templatePending = false;
                if (found == null) {
                    if (grew) sweepFrom = FastIntro.nextSweepFrom(readEnd);
                } else if (!FastIntro.endInside(found, readEnd)) {
                    if (last) {
                        safeLog(FastIntro.matchLine(found, atMs, "none:end-outside"));
                        stopAfterStep = true;
                    } else {
                        if (neighbours == null)
                            neighbours = FastIntro.neighbourIntros(featureDir, target.videoId, feat.language);
                        templatePending = "deliver".equals(FastIntro.decision(found, neighbours));
                    }
                } else {
                    if (neighbours == null)
                        neighbours = FastIntro.neighbourIntros(featureDir, target.videoId, feat.language);
                    String dec = FastIntro.decision(found, neighbours);
                    FastIntro.Found shown = found;
                    double[] edges = null;
                    double tDur = feat.duration;
                    if ("deliver".equals(dec)) {
                        if (proxy == null) {
                            edges = FastIntro.trimmed(found);
                        } else {
                            double[] mapped = mapProxyFast(target, feat, found, budgets, dayBudget);
                            logBytes(day, budgets);
                            if (cancelSeen) return noTimes("cancelled", budgets);
                            if (mapped == null) {
                                dec = ("align".equals(fastMapWhy) && !last) ? null : "none:" + fastMapWhy;
                            } else {
                                edges = new double[]{mapped[0], mapped[1]};
                                tDur = target.durationSec > 0 ? target.durationSec : feat.duration;
                                shown = new FastIntro.Found(found.start + mapped[2], found.end + mapped[2],
                                        found.conf, found.support);
                            }
                        }
                    }
                    if (dec != null) {
                        safeLog(FastIntro.matchLine(shown, atMs, dec));
                        if ("deliver".equals(dec) && edges != null) {
                            deliverFast(target, feat, proxy != null, tDur, edges, found, OneAheadResult.SOURCE);
                            delivered = true;
                        }
                        stopAfterStep = true;
                    }
                }
                if (delivered) return null;
                if (!templatePending && themeLoader != null && (grew || themeLoader.hasPending(themeNextCi))) {
                    if (themeWaitStartMs < 0L) themeWaitStartMs = System.currentTimeMillis();
                    FastIntro.ThemeFound tf = null;
                    List<OneAheadThemes.Cand> oneCand = new ArrayList<>(1);
                    int themeCompared = 0;
                    long themeMs = 0L;
                    fastThemeState.resetSplit();
                    try {
                        for (int ci = themeNextCi; ci < OneAheadThemeMatcher.MAX_CAND; ci++) {
                            // SP-25 CFX: bounded wait for a still-loading clip (total THEME_WAIT_MS
                            // from the shared start); under the production default only cand 0
                            // blocks (later candidates use pollReady so step 0 never stalls
                            // downloading uncached fallbacks). Explicit >0L (tests) keeps the
                            // legacy wait on every candidate.
                            long effWait = fastThemeWaitMs < 0L ? THEME_WAIT_MS : fastThemeWaitMs;
                            boolean defaultWait = fastThemeWaitMs < 0L || fastThemeWaitMs == THEME_WAIT_MS;
                            boolean waitThisCand = effWait > 0L && (ci == 0 || !defaultWait);
                            long waitCi = !waitThisCand ? 0L : Math.min(effWait,
                                    Math.max(0L, themeWaitStartMs + THEME_WAIT_MS - System.currentTimeMillis()));
                            OneAheadThemes.Cand cand = waitCi <= 0L
                                    ? OneAheadThemes.pollReady(themeLoader, ci, fastGuard)
                                    : themeLoader.candAt(ci, waitCi, fastGuard);
                            logBytes(day, budgets);
                            if (cancelSeen || fastGuard.isCancelled()) return noTimes("cancelled", budgets);
                            if (cand == null) {
                                if (ci == 0) themeLoader.requestUpTo(OneAheadThemeMatcher.MAX_CAND);
                                break;
                            }
                            themeNextCi = ci + 1;
                            oneCand.clear();
                            oneCand.add(cand);
                            List<OneAheadThemes.Cand> readyLookahead = themeLoader.readyFrom(ci + 1, OneAheadThemeMatcher.MAX_CAND);
                            long tm0 = System.currentTimeMillis();
                            tf = FastIntro.matchThemeStepNoLog(fastThemeState, oneCand, readyLookahead, feat.head, feat.duration);
                            themeMs += System.currentTimeMillis() - tm0;
                            themeCompared++;
                            if (tf != null && tf.needsEndWindow) {
                                if (!themeEndRead) {
                                    themeEndRead = true;
                                    double winTo = Math.min(feat.duration, Math.round(tf.coreEnd * 10.0) / 10.0);
                                    double winFrom = Math.max(0.0, winTo - FastIntro.THEME_END_WIN_SEC);
                                    if (winTo - winFrom >= OneAheadThemeMatcher.WIN_S) {
                                        long er0 = System.currentTimeMillis(), eb0 = used(budgets);
                                        EpisodeFeatures endFeat = obtainFastEndWindow(src, feat, winFrom, winTo,
                                                newFileBudget(dayBudget, budgets), pins);
                                        logBytes(day, budgets);
                                        safeLog(FastIntro.readLine(winTo, used(budgets) - eb0, System.currentTimeMillis() - er0));
                                        if (cancelSeen) return noTimes("cancelled", budgets);
                                        Track endTrack = endFeat == null || endFeat.head == null ? null
                                                : (endFeat.head.offset < winFrom - 0.5
                                                        ? endFeat.head.slice(winFrom - endFeat.head.offset, winTo - endFeat.head.offset)
                                                        : endFeat.head);
                                        // End-window verify CPU belongs to the theme cost, not the
                                        // windowed-compare split parts (see FastIntro.splitLine).
                                        long ev0 = System.currentTimeMillis();
                                        tf = FastIntro.verifyThemeEnd(tf, endTrack);
                                        themeMs += System.currentTimeMillis() - ev0;
                                    } else {
                                        tf = null;
                                    }
                                } else {
                                    tf = null;
                                }
                            }
                            if (tf != null && !tf.needsEndWindow) break;
                            if (ci == 0) themeLoader.requestUpTo(OneAheadThemeMatcher.MAX_CAND);
                        }
                        if (themeCompared > 0) {
                            FastIntro.emitStepLog(readEnd, "theme", themeCompared, themeMs);
                            FastIntro.emitSplitLog(fastThemeState.split, themeMs);
                            fastThemeState.resetSplit();
                        }
                    } finally {
                        fastThemeState.clearStepPrepared();
                    }
                    if (tf != null && !tf.needsEndWindow) {
                        long themeAtMs = Math.max(0, System.currentTimeMillis() - (streamPickMs > 0 ? streamPickMs : t00));
                        double[] edges = OneAheadThemeMatcher.trimmed(tf.start, tf.end);
                        double tDur = feat.duration;
                        if (edges != null && proxy != null) {
                            double[] mapped = mapProxyFast(target, feat,
                                    new FastIntro.Found(tf.start, tf.end, tf.lagNcc, 2), edges, budgets, dayBudget);
                            logBytes(day, budgets);
                            if (cancelSeen) return noTimes("cancelled", budgets);
                            if (mapped != null) {
                                edges = new double[]{mapped[0], mapped[1]};
                                tDur = target.durationSec > 0 ? target.durationSec : feat.duration;
                            } else {
                                edges = null;
                            }
                        }
                        if (edges != null && edges[1] > edges[0]) {
                            safeLog(FastIntro.themeLine(tf.clip, edges[0], edges[1], tf.lagNcc, tf.median, tf.hiN, themeAtMs));
                            deliverFast(target, feat, proxy != null, tDur, edges,
                                    new FastIntro.Found(edges[0], edges[1], tf.lagNcc, 0), OneAheadResult.THEME);
                            return null;
                        }
                    }
                }
                if (proxy == null && grew) {
                    boolean isRetry = false;
                    if (OneAheadTrigger.refsReady(candidates)) {
                        int curSize = candidates == null ? 0 : candidates.size();
                        if (!progLoaded) {
                            progLoaded = true;
                            progCandsSize = curSize;
                            String[] pinOut = new String[1];
                            progRefs = loadCachedRefsForFast(target, candidates, usage, feat, pins, pinOut);
                            progPin = pinOut[0];
                        } else if (sp41eShouldReloadRefs(progCandsSize, curSize)) {
                            // SP-41e: the first reference that arrives may give detect-early no
                            // match; when the next reference arrives, reload and retry on the
                            // wider set instead of re-running the stale first set every step.
                            isRetry = true;
                            progCandsSize = curSize;
                            String[] pinOut = new String[1];
                            progRefs = loadCachedRefsForFast(target, candidates, usage, feat, pins, pinOut);
                            progPin = pinOut[0];
                        }
                    }
                    boolean published =
                            tryProgressiveEarlyDetect(target, feat, readEnd, progRefs, progPin, fastMemo);
                    if (isRetry) {
                        int n = progRefs == null ? 0 : progRefs.size();
                        safeLog("sp41e detect-early retry refs=" + n
                                + " result=" + (published ? "published" : "no-match"));
                    }
                    if (published) {
                        if (found == null)
                            for (String bl : FastIntro.bestLines(preps, feat.head, feat.duration)) safeLog(bl);
                        return null;
                    }
                    if (guard.isCancelled()) return noTimes("cancelled", budgets);
                }
                if (stopAfterStep || (last && usingOtherLang && pass == 0)) {
                    if (usingOtherLang && pass == 0) fallthroughWhy = "other-lang-no-match";
                    else return null;
                } else if (found == null && last) {
                    for (String bl : FastIntro.bestLines(preps, feat.head, feat.duration)) safeLog(bl);
                    // SP-32 C5: say which gate ended the search: all step windows
                    // read with no match, or the head hit the file's duration first.
                    String noMatchGate = si + 1 >= FastIntro.STEP_SEC.length
                            ? "steps-exhausted" : "duration-capped";
                    lastFastNoMatchGate = noMatchGate;
                    if ("steps-exhausted".equals(noMatchGate) && themeLoader != null) { sp344Src = src; sp344Loader = themeLoader; } // SP-344
                    safeLog(FastIntro.skipLine("no-match") + " gate=" + noMatchGate);
                    return null;
                }
                }
                if (fallthroughWhy != null && pass == 0) {
                    pass = 1;
                    proxy = null;
                    clearStandIn();
                    fastProxies = java.util.Collections.emptyList();
                    usingOtherLang = false;
                    src = target;
                    srcBase = fastPlan(src, 0, FastIntro.STEP_SEC[0]);
                    feat = null;
                    neighbours = null;
                    progRefs = null;
                    progLoaded = false;
                    progCandsSize = -1;
                    themeEndRead = false;
                    progPin = null;
                    sweepFrom = FastIntro.SWEEP_FROM_SEC;
                    themeNextCi = 0;
                    fastPrefixKept = false;
                    fastThemeState.reset();
                    choiceLine = FastIntro.sourceLine("playing", wantLang, fallthroughWhy);
                    fastSourceLogs.add(choiceLine);
                    safeLog(choiceLine);
                    safeLog(FastIntro.startLine(target.videoId, "target", FastIntro.maxSupport(tpls)));
                    si = -1;
                }
            }
            return null;
        } catch (RuntimeException | OutOfMemoryError bad) {
            safeLog(FastIntro.skipLine("error"));
            return null;
        } finally {
            clearStandIn();
            fastThemeState.release();
            if (themeLoader != null) themeLoader.close();
            fastMemo.clear();
            fastGuard = null;
            logBytes(day, budgets);
            bytesLogged = 0; // later budget lists start from zero, as after the proxy read
            for (String k : pins) features.unpin(k);
        }
    }

    /**
     * Reads the tail of a file whose head the heads-first phase already read, merges both windows
     * and caches the complete features. A failed tail read keeps the head-only features (the
     * final detect then votes on heads alone for this file).
     */
    private EpisodeFeatures mergeTail(OneAheadPlanner.FilePlan fp, EpisodeFeatures feat,
                                      List<ByteBudget> fileBudgets, ByteBudget dayBudget, List<String> pins) {
        if (feat == null || feat.tail != null) return feat;
        if (sp69aHeavyPlan(fp) || (feat.id != null && sp69aHeavy(feat.id))) return feat;
        EpisodeFeatures tf = obtain(OneAheadPlanner.tailPlan(fp), newFileBudget(dayBudget, fileBudgets), pins);
        if (tf == null || tf.tail == null) return feat;
        EpisodeFeatures merged = new EpisodeFeatures(feat.id, feat.fileSize, feat.headHash, feat.language,
                feat.duration, feat.audioEnd, feat.finale, feat.head, tf.tail, feat.langRule,
                feat.eof || tf.eof);
        cacheMerged(fp, merged, pins);
        return merged;
    }

    /** Caches complete (head+tail) merged features under the file's key. Never throws.
     * SP-39 guard (review blocker 1): the FeatureStore entry never holds a head longer than
     * headSec(dur) — an extended head is sliced back before save, else the save is skipped.
     * The run-local merged object keeps its full length into the final detect. */
    private void cacheMerged(OneAheadPlanner.FilePlan fp, EpisodeFeatures merged, List<String> pins) {
        try {
            if (merged == null || sp67cS1IsShortHead(merged)) return;
            if (merged.id != null && sp69aHeavy(merged.id)) return;
            EpisodeFeatures toSave = merged;
            if (merged != null && merged.head != null
                    && sp39CacheNeedsSlice(merged.head.end(), merged.duration)) {
                double cap = OneAheadPlanner.headSec(merged.duration);
                double rel = cap - merged.head.offset;
                if (!(rel > 0)) return;
                Track sliced = merged.head.slice(0, rel);
                if (sliced == null || sliced.end() < cap - 0.5) return;
                toSave = new EpisodeFeatures(merged.id, merged.fileSize, merged.headHash, merged.language,
                        merged.duration, merged.audioEnd, merged.finale, sliced, merged.tail, merged.langRule);
            }
            String heard = TrackChooser.normalize(toSave.language);
            // SP-204b (review): the plan still names the copy that was planned. When the episode moved to another
            // copy (the small-copy chain, SP-204, SP-204b: Entry.resolved) and these are that copy's features, they
            // are stored under THAT copy's key. Under the planned copy's key a later job found features of another
            // file there and refused them ('cache-mismatch').
            OneAheadPlanner.FileRef keyRef = fp.ref;
            OneAheadSmallRef.Entry moved = fp.ref.episodeId == null ? null : smallRefs.get(fp.ref.episodeId);
            if (moved != null && moved.resolved != null && moved.resolved.ref != null
                    && (toSave.fileSize != fp.ref.fileSize || toSave.headHash != fp.ref.headHash)
                    && moved.resolved.ref.fileSize == toSave.fileSize && moved.resolved.ref.headHash == toSave.headHash) {
                keyRef = moved.resolved.ref;
            }
            String sk = heard.isEmpty() ? OneAheadStores.key(keyRef.episodeId, keyRef.fileSize, keyRef.headHash)
                    : OneAheadStores.key(keyRef.episodeId, keyRef.fileSize, keyRef.headHash, heard);
            features.pin(sk);
            pins.add(sk);
            features.save(sk, toSave);
        } catch (IOException | RuntimeException ignored) {
            // Caching the merge is optional; the features are in hand.
        }
    }

    /**
     * Extends a file's head to the extended window by reading only the part past the head already
     * in hand and joining the two Tracks. A failed extension read keeps the shorter head (the
     * final detect then votes on it, and a window-cut intro stays held by the touches-end rule).
     * SP-39: urlHash==0 cache-only refs are skipped; a same-copy file above the 40 MB/min
     * ceiling is skipped only when the caller passes heavySkip (runOnce direct target with
     * a light reference in hand: the mixed heavy-target job yields to its light refs;
     * all-heavy jobs like the pinned 9.7 GB LateHeadStep case extend as today under the
     * budgets). If the target is skipped on a non-clipped plain none, the caller breaks
     * out instead of extending refs against a 240 s target. Stand-ins (different copy)
     * are never heavy-skipped.
     * Every attempt logs one sp39 extend line (no URL, id or name). The read window stays
     * today's (480 first, then the long-episode step via the shared sp39ReadLimit helper,
     * which the step gate uses too so gate and reader never disagree). The step also stops
     * on TorBox backoff (fail-closed) and on either the day or the per-job extension budget.
     */
    private EpisodeFeatures extendHead(OneAheadPlanner.FilePlan fp, EpisodeFeatures feat, boolean allowLate,
                                       String who, boolean heavySkip,
                                       List<ByteBudget> fileBudgets, ByteBudget dayBudget,
                                       ByteBudget extBudget,
                                       List<String> pins) {
        return extendHeadCapped(fp, feat, allowLate, who, heavySkip, fileBudgets, dayBudget, extBudget, pins,
                Double.NaN);
    }

    /** SP-106: one neighbour's extension read running beside the main thread's read of the same step. */
    private static final class ExtPrefetch {
        final int idx;
        final OneAheadPlanner.FilePlan cur;
        final double to;
        final OneAheadSmallRef.Entry se;
        final OneAheadSmallRef.Step step;
        final ByteBudget parent, fb;
        Thread thread;
        volatile EpisodeFeatures feat;
        volatile boolean dropped;
        ExtPrefetch(int idx, OneAheadPlanner.FilePlan cur, double to, OneAheadSmallRef.Entry se,
                    OneAheadSmallRef.Step step, ByteBudget parent, ByteBudget fb) {
            this.idx = idx; this.cur = cur; this.to = to; this.se = se; this.step = step; this.parent = parent; this.fb = fb;
        }
    }
    private ExtPrefetch sp106Task; // the step's partner read (main thread only)
    private ByteBudget sp106Lent; // the partner's bytes taken off the budgets while its neighbour's own read runs
    private long sp106LentBytes;

    /** SP-106: estimated bytes (>= 0) when extendHead will issue a read, or -1 when it would skip/no-op. */
    private long extReadyEstBytes(OneAheadPlanner.FilePlan fp, EpisodeFeatures feat, boolean allowLate,
                                  boolean heavySkip, ByteBudget dayBudget, ByteBudget extBudget) {
        if (feat == null || feat.head == null) return -1L;
        if (sp69aHeavyPlan(fp) || (feat.id != null && sp69aHeavy(feat.id))) return -1L;
        double from = feat.head.end();
        double to = sp39ReadLimit(feat.duration, from, allowLate);
        if (to <= from + 0.5) return -1L;
        long est = sp39EstBytes(feat.fileSize, feat.duration, from, to);
        if (fp != null && fp.ref != null && fp.ref.cached && fp.ref.urlHash == 0
                && !isSameEpisodeTarget(fp.ref)) return -1L;
        long refSize = fp != null && fp.ref != null ? fp.ref.fileSize : -1L;
        long refHash = fp != null && fp.ref != null ? fp.ref.headHash : 0L;
        if (heavySkip && sp39SkipHeavyCopy(feat.fileSize, feat.headHash, refSize, refHash, feat.duration)) return -1L;
        if (dayBudget != null && !sp39BytesAllow(est, dayBudget.remaining())) return -1L;
        if (extBudget != null && !sp39BytesAllow(est, extBudget.remaining())) return -1L;
        boolean backedOff = true;
        try {
            backedOff = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff();
        } catch (RuntimeException ignored) { backedOff = true; }
        return backedOff ? -1L : est;
    }

    /**
     * SP-106: starts the extension read of neighbour j (the next neighbour after i that the step reads) on a
     * daemon thread beside the main thread's read of (mainFp, mainFeat), when pairing is on (refFetchConcurrency
     * >= 2, heap for two reads), both reads are due and fit the day and job budgets together, and no stashed or
     * stored copy (nor a copy without a link) would answer j without a download. Plan, release and duration gate
     * are the ones obtain would use at j's turn; the bytes go to a file budget under the same parent as the
     * serial read (the sp41e2 rule). The thread writes no run state: j's turn (sp106Turn) decides what is used.
     * Main thread only. Never throws.
     */
    private void sp106Pair(OneAheadPlanner.FilePlan mainFp, EpisodeFeatures mainFeat, boolean heavySkip, int i,
                           List<EpisodeFeatures> refs, List<OneAheadPlanner.FilePlan> headPlans,
                           java.util.Set<Integer> only, boolean allowLate, List<ByteBudget> fileBudgets,
                           ByteBudget dayBudget, ByteBudget extBudget) {
        sp106Drop();
        try {
            if (!canPairReads() || cancelSeen || guard.isCancelled()) return;
            int j = i + 1;
            while (j < refs.size() && only != null && !only.contains(j)) j++;
            if (j >= refs.size() || j >= headPlans.size()) return;
            OneAheadPlanner.FilePlan fp = headPlans.get(j);
            EpisodeFeatures f = refs.get(j);
            long a = extReadyEstBytes(mainFp, mainFeat, allowLate, heavySkip, dayBudget, extBudget);
            long b = extReadyEstBytes(fp, f, allowLate, false, dayBudget, extBudget);
            if (a < 0 || b < 0 || fp == null || fp.ref == null || f.id == null || f.id.equals(mainFeat.id)) return;
            if ((dayBudget != null && !sp39BytesAllow(a + b, dayBudget.remaining()))
                    || (extBudget != null && !sp39BytesAllow(a + b, extBudget.remaining()))) return;
            double to = sp39ReadLimit(f.duration, f.head.end(), allowLate);
            OneAheadPlanner.FilePlan ext = OneAheadPlanner.headExtendPlan(fp, f.head.end(), to);
            OneAheadSmallRef.Entry se = smallRefs.get(fp.ref.episodeId);
            OneAheadSmallRef.Step step = se == null ? null : se.resolved;
            final OneAheadPlanner.FilePlan cur = step == null ? ext : new OneAheadPlanner.FilePlan(step.ref, ext.mode,
                    ext.slices, ext.estimatedBytes, ext.estimatedRequests);
            if (cur.ref.urlHash == 0 || sp67a2StashCovers(cur, to)) return;
            // (review M1) this copy's stash list is full (4 pieces: the other writers stop there too): the
            // partner's head could not be stashed at j's turn and j would be read a second time. No partner then.
            synchronized (sp41eHeads) {
                List<EpisodeFeatures> full = sp41eHeads.get(sp41eHeadKey(cur.ref));
                if (full != null && full.size() >= 4) return;
            }
            EpisodeFeatures st = features.load(storedKeyFor(cur.ref));
            if (st != null ? headLengthOk(cur, st) || st.fileSize != cur.ref.fileSize
                    || (cur.ref.headHash != 0 && st.headHash != cur.ref.headHash)
                    : features.keyForEpisode(cur.ref.episodeId) != null) return;
            final double[] g = se != null && (step == null || step.gated)
                    ? OneAheadSmallRef.expectGate(runTargetDur, readRefDur) : null;
            ByteBudget parent = extBudget != null ? extBudget : dayBudget;
            final ExtPrefetch k = new ExtPrefetch(j, cur, to, se, step, parent, newFileBudget(parent, fileBudgets));
            final PlaybackGuard base = fetchGuardFor(cur);
            final PlaybackGuard fg = new PlaybackGuard() {
                @Override public boolean shouldPause() {
                    try { return base != null && base.shouldPause(); } catch (RuntimeException e) { return false; }
                }
                @Override public boolean isCancelled() {
                    if (k.dropped) return true;
                    try { return base != null && base.isCancelled(); } catch (RuntimeException e) { return false; }
                }
            };
            k.thread = new Thread(() -> {
                try {
                    k.feat = g != null && g[0] > 0 ? fetcher.fetch(cur, k.fb, fg, g[0], g[1]) : fetcher.fetch(cur, k.fb, fg);
                } catch (Exception | OutOfMemoryError ignored) {
                    // Nothing is used: j's turn reads it serially through obtain (failure line, fallback copies).
                }
            }, "oneahead-ext-2");
            k.thread.setPriority(Thread.MIN_PRIORITY);
            k.thread.setDaemon(true);
            k.thread.start();
            sp106Task = k;
        } catch (RuntimeException | OutOfMemoryError ignored) {
            // The serial step.
        }
    }

    /**
     * SP-106, at the top of the ref loop for neighbour i (one the step reads). When i's read was started beside
     * the previous one: waits for it (bounded) and stashes the head only when obtain's consult will take it (same
     * release, duration gate, language, window, nothing stashed answers first) and the read is still due, judged
     * with its bytes taken off the budgets, which stay off until i's own extendHead returns (sp106Recharge), so
     * that read's checks and line see what the serial step saw; obtain then returns the head with no download,
     * exactly as it returns its own stashed reads. A failed, refused or late read stashes nothing and stays
     * counted: i's turn reads the file serially through obtain, with every side effect of today's read.
     * Otherwise starts the next neighbour's read beside i's. Never throws.
     */
    private void sp106Turn(int i, List<EpisodeFeatures> refs, List<OneAheadPlanner.FilePlan> headPlans,
                           java.util.Set<Integer> only, boolean allowLate, List<ByteBudget> fileBudgets,
                           ByteBudget dayBudget, ByteBudget extBudget, List<String> pins) {
        if (only != null && !only.contains(i)) return;
        ExtPrefetch k = sp106Task;
        if (k == null || k.idx != i) {
            sp106Pair(headPlans.get(i), refs.get(i), false, i, refs, headPlans, only, allowLate, fileBudgets,
                    dayBudget, extBudget);
            return;
        }
        sp106Task = null;
        boolean stashed = false;
        try {
            sp106Join(k);
            long u = k.fb.used();
            if (k.parent != null && u > 0) { k.parent.add(-u); sp106Lent = k.parent; sp106LentBytes = u; }
            EpisodeFeatures f = k.feat;
            OneAheadPlanner.FileRef c = k.cur.ref;
            if (f == null || f.head == null || f.tail != null || !(f.duration > 0) || k.dropped
                    || cancelSeen || guard.isCancelled()) return;
            if (extReadyEstBytes(headPlans.get(i), refs.get(i), allowLate, false, dayBudget, extBudget) < 0) return;
            OneAheadSmallRef.Entry se = smallRefs.get(headPlans.get(i).ref.episodeId);
            if (se != k.se || (se != null && se.resolved != k.step)) return;
            double[] g = se != null && (k.step == null || k.step.gated)
                    ? OneAheadSmallRef.expectGate(runTargetDur, readRefDur) : null;
            if (g != null && g[0] > 0 && Math.abs(f.duration - g[0]) > g[1]) return;
            if (f.fileSize != c.fileSize || (c.headHash != 0 && f.headHash != c.headHash)
                    || !cachedLangOk(f, wantFor(c), c) || Math.abs(f.head.offset - k.cur.slices.get(0)[0]) > 0.5
                    || !headLengthOk(k.cur, f) || sp67a2StashCovers(k.cur, k.to)) return;
            synchronized (sp41eHeads) {
                List<EpisodeFeatures> kept = sp41eHeads.get(sp41eHeadKey(c));
                if (kept == null) {
                    kept = new ArrayList<>(2);
                    sp41eHeads.put(sp41eHeadKey(c), kept);
                }
                if (kept.size() >= 4) return;
                kept.add(f);
            }
            stashed = true;
            // The consult answers before obtain's pins: the pins its own read would have added.
            String key = storedKeyFor(c), heard = TrackChooser.normalize(f.language);
            String sk = heard.isEmpty() ? OneAheadStores.key(c.episodeId, c.fileSize, c.headHash)
                    : OneAheadStores.key(c.episodeId, c.fileSize, c.headHash, heard);
            features.pin(key);
            pins.add(key);
            if (!sk.equals(key)) { features.pin(sk); pins.add(sk); }
        } catch (RuntimeException ignored) {
            // i's turn reads it serially.
        } finally {
            // An unused read stays counted while i is read serially (bytes really spent: the sp41e2 rule).
            if (!stashed) sp106Recharge();
        }
    }

    /** SP-106: waits for a partner read as the SP-67a2 join does (SP67A2_JOIN_MS, then cancel and one more bounded
     * wait); a partner still running is cancelled and never used. An interrupted wait marks the run cancelled. */
    private void sp106Join(ExtPrefetch k) {
        boolean interrupted = false;
        try { k.thread.join(SP67A2_JOIN_MS); } catch (InterruptedException ie) { interrupted = true; }
        if (k.thread.isAlive()) {
            k.dropped = true;
            k.thread.interrupt();
            try { k.thread.join(SP67A2_JOIN_MS); } catch (InterruptedException ie) { interrupted = true; }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
            cancelSeen = true;
        }
    }

    /** SP-106: ends the step's partner read, if any (cancelled, joined as above, never used), and counts again the
     * bytes taken off the budgets. Called on every exit of the extension steps (their finally). Never throws. */
    private void sp106Drop() {
        ExtPrefetch k = sp106Task;
        sp106Task = null;
        if (k != null) {
            k.dropped = true;
            k.thread.interrupt();
            sp106Join(k);
        }
        sp106Recharge();
    }

    /** SP-106: the partner's bytes taken off the budgets for its neighbour's own read count again. */
    private void sp106Recharge() {
        ByteBudget b = sp106Lent;
        sp106Lent = null;
        if (b != null) b.add(sp106LentBytes);
    }

    /**
     * SP-90: the same extension read with an explicit cap on the read end (NaN cap
     * means today's full step). The targeted probe and its bounded completion pass
     * the confirmed span end + 10 s; every other caller passes NaN (unchanged).
     */
    private EpisodeFeatures extendHeadCapped(OneAheadPlanner.FilePlan fp, EpisodeFeatures feat, boolean allowLate,
                                       String who, boolean heavySkip,
                                       List<ByteBudget> fileBudgets, ByteBudget dayBudget,
                                       ByteBudget extBudget,
                                       List<String> pins, double capTo) {
        if (feat == null || feat.head == null) return feat;
        // SP-69a: a heavy replacement is a bounded 240 s head read: never extend it.
        if (sp69aHeavyPlan(fp) || (feat.id != null && sp69aHeavy(feat.id))) return feat;
        double from = feat.head.end();
        double to = sp39ReadLimit(feat.duration, from, allowLate);
        // SP-90: a targeted probe never reads past 360 s (HEAD_SEC); the playing
        // episode is never widened by it. NaN caps are today's full steps.
        if (!Double.isNaN(capTo)) to = Math.min(to, Math.min(capTo, OneAheadPlanner.HEAD_SEC));
        if (to <= from + 0.5) return feat;
        String w = who == null || who.isEmpty() ? "ref:?" : who;
        long est = sp39EstBytes(feat.fileSize, feat.duration, from, to);
        long leftMb = dayBudget == null ? 0L : Math.max(0L, dayBudget.remaining() / 1_000_000L);
        long estMb = est / 1_000_000L;
        if (fp != null && fp.ref != null && fp.ref.cached && fp.ref.urlHash == 0
                && !isSameEpisodeTarget(fp.ref)) {
            safeLog(sp39ExtendLine(to, w, estMb, leftMb, "skip:cache-only"));
            return feat;
        }
        long refSize = fp != null && fp.ref != null ? fp.ref.fileSize : -1L;
        long refHash = fp != null && fp.ref != null ? fp.ref.headHash : 0L;
        if (heavySkip && sp39SkipHeavyCopy(feat.fileSize, feat.headHash, refSize, refHash, feat.duration)) {
            safeLog(sp39ExtendLine(to, w, estMb, leftMb, "skip:heavy-rate"));
            return feat;
        }
        if (dayBudget != null && !sp39BytesAllow(est, dayBudget.remaining())) {
            safeLog(sp39ExtendLine(to, w, estMb, leftMb, "skip:budget"));
            return feat;
        }
        if (extBudget != null && !sp39BytesAllow(est, extBudget.remaining())) {
            safeLog(sp39ExtendLine(to, w, estMb, leftMb, "skip:budget"));
            return feat;
        }
        boolean backedOff = true;
        try {
            backedOff = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff();
        } catch (RuntimeException ignored) { backedOff = true; }
        if (backedOff) {
            safeLog(sp39ExtendLine(to, w, estMb, leftMb, "skip:backoff"));
            return feat;
        }
        safeLog(sp39ExtendLine(to, w, estMb, leftMb, "read"));
        EpisodeFeatures xf = obtain(OneAheadPlanner.headExtendPlan(fp, from, to),
                newFileBudget(extBudget != null ? extBudget : dayBudget, fileBudgets), pins);
        if (xf == null || xf.head == null) return feat;
        // Never join two releases: a small-ref fallback inside obtain could answer from another copy.
        if (xf.fileSize != feat.fileSize || xf.headHash != feat.headHash) return feat;
        Track head;
        if (xf.head.offset <= feat.head.offset && xf.head.end() >= to - 0.5) head = xf.head; // cache already held the longer head
        else head = concatHead(feat.head, xf.head);
        if (head == null) return feat;
        EpisodeFeatures merged = new EpisodeFeatures(feat.id, feat.fileSize, feat.headHash, feat.language,
                feat.duration, feat.audioEnd, feat.finale, head,
                feat.tail != null ? feat.tail : xf.tail, feat.langRule, feat.eof || xf.eof);
        if (merged.tail != null) cacheMerged(fp, merged, pins);
        return merged;
    }

    /**
     * Joins two contiguous head Tracks (b starts where a ends) into one window. The parts were
     * built separately, so the join is exact in samples, levels and timing but the band-limit/AGC
     * of each part is its own; null when the parts do not line up (offset, bits or step differ).
     */
    static Track concatHead(Track a, Track b) {
        if (a == null || b == null) return null;
        if (Math.abs(b.offset - a.end()) > 1.0 / Track.SR) return null;
        if (a.bits() != b.bits() || a.step != b.step) return null;
        byte[] q8 = null;
        short[] q16 = null;
        float[] f = null;
        if (a.q8 != null) {
            q8 = new byte[a.n + b.n];
            System.arraycopy(a.q8, 0, q8, 0, a.n);
            System.arraycopy(b.q8, 0, q8, a.n, b.n);
        } else if (a.q16 != null) {
            q16 = new short[a.n + b.n];
            System.arraycopy(a.q16, 0, q16, 0, a.n);
            System.arraycopy(b.q16, 0, q16, a.n, b.n);
        } else {
            f = new float[a.n + b.n];
            System.arraycopy(a.f, 0, f, 0, a.n);
            System.arraycopy(b.f, 0, f, a.n, b.n);
        }
        byte[] env = new byte[a.env.length + b.env.length];
        System.arraycopy(a.env, 0, env, 0, a.env.length);
        System.arraycopy(b.env, 0, env, a.env.length, b.env.length);
        byte[] cenv = null;
        if (a.cenv != null && b.cenv != null) {
            cenv = new byte[a.cenv.length + b.cenv.length];
            System.arraycopy(a.cenv, 0, cenv, 0, a.cenv.length);
            System.arraycopy(b.cenv, 0, cenv, a.cenv.length, b.cenv.length);
        }
        return new Track(a.offset, a.n + b.n, q8, q16, f, a.step, env, cenv);
    }

    /** Pass 1 for the premiere-context replay veto: the earliest episode's intro, ranked by
     * refcount only. All features are already in memory; no fetching. Null when unknown. */
    private java.util.Map<String, double[]> hintPass(EpisodeFeatures t, List<EpisodeFeatures> refs) {
        return hintPass(t, refs, null);
    }

    /** The memo's counters now, to print one step's change later. */
    static int[] memoMarks(Detector.PairMemo m) {
        return new int[]{m.hits, m.misses, m.evictions};
    }

    /** " memo hits= misses= evictions=" for the step since the marks were taken (not the run's totals). */
    static String memoLine(Detector.PairMemo m, int[] from) {
        return " memo hits=" + (m.hits - from[0]) + " misses=" + (m.misses - from[1]) + " evictions=" + (m.evictions - from[2]);
    }

    /**
     * As above; a non-null memo is shared with the run's other detectors (same pairs, same answers).
     * SP-105: returns at once with hints that are computed when first read (see {@link LazyHints}).
     */
    private java.util.Map<String, double[]> hintPass(EpisodeFeatures t, List<EpisodeFeatures> refs, Detector.PairMemo memo) {
        sp105HintAsked++;
        if (!SP105_LAZY_HINT) {
            sp105HintRan++;
            return hintPassNow(t, refs, memo);
        }
        lastHintHit = false;
        return new LazyHints(t, refs, memo);
    }

    /**
     * SP-105: the hints of one compare, computed when the detector first reads them and then kept.
     * The same pass on the same inputs as before: {@link #hintPassNow} with this compare's episode
     * list (copied here, so a later change of the caller's list cannot reach it) and the run's
     * memos. Both memos return exactly what a fresh computation returns, so running the pass
     * inside the compare instead of in front of it cannot change an answer. Used by one thread.
     */
    private final class LazyHints extends java.util.AbstractMap<String, double[]> {
        private final EpisodeFeatures t;
        private final List<EpisodeFeatures> refs;
        private final Detector.PairMemo memo;
        private java.util.Map<String, double[]> real;
        private boolean cacheHit;

        LazyHints(EpisodeFeatures t, List<EpisodeFeatures> refs, Detector.PairMemo memo) {
            this.t = t;
            // A null list stays null: the pass itself answers that with empty hints, as before.
            this.refs = refs == null ? null : new ArrayList<>(refs);
            this.memo = memo;
        }

        private java.util.Map<String, double[]> real() {
            if (real == null) {
                sp105HintRan++;
                real = hintPassNow(t, refs, memo);
                cacheHit = lastHintHit;
            }
            return real;
        }

        /** "skip" while nothing has read the hints, else "hit" or "miss" as the pass itself reported. */
        String word() {
            return real == null ? "skip" : cacheHit ? "hit" : "miss";
        }

        @Override
        public java.util.Set<java.util.Map.Entry<String, double[]>> entrySet() {
            return real().entrySet();
        }

        @Override
        public double[] get(Object key) {
            return real().get(key);
        }

        @Override
        public boolean containsKey(Object key) {
            return real().containsKey(key);
        }

        @Override
        public boolean isEmpty() {
            return real().isEmpty();
        }

        @Override
        public int size() {
            return real().size();
        }
    }

    /** How one compare's hints came about, for its sp41n line: "hit", "miss" or (SP-105) "skip". */
    private String hintWord(java.util.Map<String, double[]> hints, boolean hitWhenAsked) {
        String w = hints instanceof LazyHints ? ((LazyHints) hints).word() : hitWhenAsked ? "hit" : "miss";
        sp105LastWord = w;
        return w;
    }

    /** SP-105 self test: one heads compare as the read loop runs it, on features already in hand. */
    Detector.Result sp105HeadsDetectForTest(EpisodeFeatures t, List<EpisodeFeatures> refs, Detector.PairMemo memo) {
        if (retryForRun == null) retryForRun = new Detector.RetryMemo();
        return headsDetect(t, refs, memo);
    }

    /** The hint pass itself, run now (before SP-105 this was hintPass). */
    private java.util.Map<String, double[]> hintPassNow(EpisodeFeatures t, List<EpisodeFeatures> refs, Detector.PairMemo memo) {
        Detector hd0 = Detector.hintDetector();
        String meta = hintKey(t, refs, hd0.cfg);
        if (hintCache != null && hintCache.val != null && hintCache.matches(t, refs, meta)) {
            lastHintHit = true;
            return hintCopy(hintCache.val);
        }
        lastHintHit = false;
        java.util.Map<String, double[]> hints = new java.util.HashMap<>();
        try {
            // Only the earliest episode's INTRO is used (the replay veto), so the hint detect runs on
            // head windows alone: its tail pair comparisons are never computed. The duplicate rule
            // then uses its head clause, exactly as in the heads-first early detect.
            List<EpisodeFeatures> all = new java.util.ArrayList<>();
            for (EpisodeFeatures r : refs) all.add(headOnly(r));
            all.add(headOnly(t));
            EpisodeFeatures earliest = all.get(0);
            for (EpisodeFeatures e : all) {
                int[] a = Detector.epOrder(e.id), b = Detector.epOrder(earliest.id);
                if (a[0] < b[0] || (a[0] == b[0] && a[1] < b[1])) earliest = e;
            }
            List<EpisodeFeatures> others = new java.util.ArrayList<>(all);
            others.remove(earliest);
            if (others.size() < 2) { hintCache = new HintEntry(t, refs, meta, hintCopy(hints)); return hints; }
            Detector hd = hd0;
            hd.wantSp42 = false; // hint result is internal: no explanation lines, no cost
            hd.pairMemo = memo;
            hd.retryMemo = retryForRun;
            Detector.Result r = hd.detect(earliest, others, null);
            for (Detector.Segment s : r.segments) {
                if ("intro".equals(s.type)) {
                    hints.put(earliest.id, new double[]{s.start, s.end});
                    break;
                }
            }
        } catch (RuntimeException | OutOfMemoryError e) {
            hints.clear();
            return hints;
        }
        hintCache = new HintEntry(t, refs, meta, hintCopy(hints));
        return hints;
    }

    /** Deep copy of a hint map (the cache never shares span arrays with a caller). */
    private static java.util.Map<String, double[]> hintCopy(java.util.Map<String, double[]> h) {
        java.util.Map<String, double[]> cp = new java.util.HashMap<>();
        for (java.util.Map.Entry<String, double[]> e : h.entrySet()) cp.put(e.getKey(), e.getValue().clone());
        return cp;
    }

    /** Exact input set of one hint pass: target + ordered refs + hint cfg. The Track
     * objects themselves are pinned by HintEntry (object-identity check); the meta
     * covers every other input the pass reads, so on any doubt the cache misses. */
    private static String hintKey(EpisodeFeatures t, List<EpisodeFeatures> refs, Detector.Config c) {
        StringBuilder sb = new StringBuilder();
        hintMetaOne(sb, t);
        if (refs != null) for (EpisodeFeatures r : refs) hintMetaOne(sb, r);
        sb.append('|').append(c.topLags).append(',').append(c.anchorLags).append(',').append(c.probeEvery)
                .append(',').append(c.lenPrefer).append(',').append(c.tieLatest).append(',').append(c.hashTier);
        return sb.toString();
    }

    /** One episode's meta: everything the hint pass reads besides the Track objects. */
    private static void hintMetaOne(StringBuilder sb, EpisodeFeatures e) {
        if (e == null) { sb.append("null;"); return; }
        sb.append(e.id == null ? "" : e.id).append('|').append(e.fileSize).append('|').append(e.headHash).append('|')
                .append(Double.doubleToLongBits(e.fileEnd())).append('|')
                .append(e.language == null ? "" : e.language).append('|').append(e.finale ? '1' : '0').append('|');
        if (e.head == null) sb.append("null;");
        else sb.append(Double.doubleToLongBits(e.head.offset)).append('|').append(e.head.n).append(';');
    }

    // Timed SP-41n line per detect (worker thread only).
    private static void sp41nLog(long ms, String hint, Detector.RetryMemo rm, int[] from) {
        int h = rm.hits - from[0], m = rm.misses - from[1];
        safeLog("sp41n detect ms=" + ms + " hint=" + hint + " retryMemo=" + h + "/" + m);
    }

    /** Smallest reference count at which a confirmed answer may end fetching: kept above
     * the planner floor (at least 2 usable), so a stop never undercuts what planning requires. */
    static final int EARLY_STOP_MIN_REFS = 3;
    /** Smallest reference count at which the heads-first loop attempts an early intro
     * publish: one neighbour (with the pinned-episode, tight and margin rules) settles
     * the early opening while the remaining neighbours still run for the final answer.
     * The head-extension (2) and download early-stop (3) floors stay unchanged. */
    static final int EARLY_PUBLISH_MIN_REFS = 1;
    /** Smallest reference count at which an unsettled first head window extends to the wider
     * read (and detects on it): the detector's own agreement floor (Detector.Config.minRefs).
     * Below it no head detect ran, so found=none must not masquerade as a looked-and-empty. */
    static final int HEAD_EXTEND_MIN_REFS = 2;
    /** Same answer on N and N-1 references: same types, every edge within this (seconds). */
    static final double EARLY_STOP_EDGE_TOL = 1.0;
    /** Shortest multi-ref innermost span that may publish early despite wide edge spread (above short/ident motifs; inner intersection cannot over-cut). */
    static final double EARLY_INNER_MIN_LEN_SEC = 30.0;
    /** Max edge drift from an earlier loop span for a loose-spread multi-ref innermost span to publish early. */
    static final double EARLY_INNER_STABLE_TOL_SEC = 2.0;
    /** Per-range support tolerance: the detector's own edge agreement (Detector.Config.refLoose). */
    static final double EARLY_STOP_AGREE_TOL = 3.0;

    // ---- SP-67c slice S1 / SP-95: first-step neighbour prefixes (default 120 s), smallest good copy ----
    /** First-read audio seconds for each of the first two neighbours (not 240 s).
     * Single constant shared by direct and stand-in (tryProxy) paths so 180 s can be measured on TV. */
    static final double SP67CS1_PREFIX_SEC = 240.0;
    /** SP-201: JVM test seam pinning a non-default prefix length (e.g. 120.0 for short-prefix mechanism tests)
     * across runOnce calls that refresh sp162PrefixOverride from sp162ReadSwitch(). Null in production. */
    static volatile Double sp162ForTest = null;
    /** SP-162: measurement switch. A TV round may set the debug system property debug.oneahead.prefixsec (60 to
     * 480) for one episode: the two leading neighbours' first read is then that long (240 = no short first
     * read). 0 = the default above. Read once at the start of every run; a plain JVM has no such property. */
    static volatile double sp162PrefixOverride = 0.0;

    /** SP-162 / SP-201: the first-read seconds in force (240 s default unless test seam or switch holds 60 to 480). Pure read. */
    static double sp162PrefixSec() {
        Double t = sp162ForTest;
        if (t != null && t >= 60.0 && t <= 480.0) return t;
        double v = sp162PrefixOverride;
        return v >= 60.0 && v <= 480.0 ? v : SP67CS1_PREFIX_SEC;
    }

    /** SP-162: reads the switch (never throws; absent, unreadable or not a number = 0). */
    static double sp162ReadSwitch() {
        try {
            Object s = Class.forName("android.os.SystemProperties").getMethod("get", String.class)
                    .invoke(null, "debug.oneahead.prefixsec");
            String t = s == null ? "" : s.toString().trim();
            return t.isEmpty() ? 0.0 : Double.parseDouble(t);
        } catch (Throwable ignored) {
            return 0.0;
        }
    }
    /** How many leading neighbours start as 120 s prefixes. */
    static final int SP67CS1_PREFIX_REFS = 2;

    /** Prefix window for ref rank oi given its full first window (target window untouched). Pure. */
    static double sp67cS1PrefixSecs(int rank, double fullWindow) {
        if (rank < SP67CS1_PREFIX_REFS && fullWindow > sp162PrefixSec() + 0.001) return sp162PrefixSec();
        return fullWindow;
    }

    /** True when this read is a short prefix of the full first window. Pure. */
    static boolean sp67cS1IsPrefix(double windowSecs, double fullWindow) {
        return windowSecs + 0.5 < fullWindow;
    }

    /** Prefix FilePlan [0, prefixSecs) capped at the file length; falls back to the full head plan. Pure. */
    static OneAheadPlanner.FilePlan sp67cS1PrefixPlan(OneAheadPlanner.FilePlan rp, double prefixSecs) {
        if (rp == null || rp.ref == null) return rp;
        double dur = rp.ref.durationSec;
        double to = dur > 0 ? Math.min(prefixSecs, dur) : prefixSecs;
        if (!(to > 0)) return OneAheadPlanner.headPlan(rp);
        java.util.List<double[]> s = new java.util.ArrayList<>();
        s.add(new double[]{0, to});
        OneAheadPlanner.FilePlan q = OneAheadPlanner.price(rp.ref, OneAheadPlanner.Mode.HEAD);
        double first = Math.max(1.0, OneAheadPlanner.firstHeadSec(dur));
        long est = Math.round(q.estimatedBytes * to / first);
        return new OneAheadPlanner.FilePlan(rp.ref, OneAheadPlanner.Mode.HEAD, s, est, q.estimatedRequests);
    }

    /** True when the span ends within the read-edge margin of a prefix read: incomplete, never publish. Pure. */
    static boolean sp67cS1TouchesEdge(double spanEnd, double readEnd) {
        if (!(spanEnd > 0) || !Double.isFinite(spanEnd) || !(readEnd > 0) || readEnd >= Double.MAX_VALUE / 2) return false;
        return spanEnd > readEnd - OneAheadPlanner.HEAD_END_MARGIN_SEC;
    }

    static boolean sp67cS1TouchesEdge(Detector.Segment s, double readEnd) {
        return s != null && sp67cS1TouchesEdge(s.end, readEnd);
    }

    /** True when the stored head is still a short prefix of its full first window:
     * the read did not reach EOF/file-end and ends more than 0.5 s short of the full window.
     * Derived from the actual head, so short (<120 s) reads, prefixes and partial
     * growths stay edge-gated at their real edge. Pure. */
    static boolean sp67cS1IsPrefixHead(EpisodeFeatures r, double fullWindow) {
        if (r == null || r.head == null || !(fullWindow > 0)) return false;
        if (r.eof) return false;
        if (r.duration > 0 && r.head.end() >= r.duration - 0.5) return false;
        return r.head.end() + 0.5 < fullWindow;
    }

    /** True when a head is shorter than the normal first read (firstHeadSec, 240 s)
     * and did not reach EOF/file-end: never persisted to FeatureStore and never reused
     * from disk by tryNextEarlyDetect or a later episode. Pure. */
    static boolean sp67cS1IsShortHead(EpisodeFeatures r) {
        if (r == null || r.head == null) return false;
        double normalFirst = r.duration > 0
                ? OneAheadPlanner.firstHeadSec(r.duration) : OneAheadPlanner.HEAD_FIRST_SEC;
        return sp67cS1IsPrefixHead(r, normalFirst);
    }

    /** Shortest real read edge (head.end()) among non-EOF references in hand whenever
     * any of them is a prefix or failed/partial growth (< firstHeadSec), else +Inf. Pure. */
    static double sp67cS1RefPrefixEdge(java.util.List<EpisodeFeatures> refs) {
        if (refs == null || refs.isEmpty()) return Double.POSITIVE_INFINITY;
        boolean anyPrefix = false;
        double minEdge = Double.POSITIVE_INFINITY;
        for (EpisodeFeatures r : refs) {
            if (r == null || r.head == null || r.eof) continue;
            if (r.duration > 0 && r.head.end() >= r.duration - 0.5) continue;
            if (sp67cS1IsShortHead(r)) anyPrefix = true;
            if (r.head.end() < minEdge) minEdge = r.head.end();
        }
        return anyPrefix ? minEdge : Double.POSITIVE_INFINITY;
    }

    /** Single publish gate for every publish path: refuses any span ending within 10 s
     * (HEAD_END_MARGIN_SEC) of the shortest real read edge (head.end()) of the references
     * it was found with whenever any of them is a prefix or failed/partial growth. Pure. */
    static boolean sp67cS1AllowPublish(double spanEnd, java.util.List<EpisodeFeatures> refs) {
        if (!(spanEnd > 0) || !Double.isFinite(spanEnd)) return false;
        return !sp67cS1TouchesEdge(spanEnd, sp67cS1RefPrefixEdge(refs));
    }

    static boolean sp67cS1AllowPublish(Detector.Segment s, java.util.List<EpisodeFeatures> refs) {
        return s != null && !sp67cS1TouchesEdge(s, sp67cS1RefPrefixEdge(refs));
    }

    /** Audio bytes per second of one copy, or -1 when unpriceable. Pure. */
    static double sp67cS1Rate(long fileSize, double durationSec) {
        if (!(durationSec > 0) || fileSize <= 0) return -1;
        return (double) fileSize / durationSec;
    }

    /** Reorders copies of one neighbour (same episodeId) to pick the smallest-rate copy
     * without ever dropping an episode via new duration/language vetoes: applies only the
     * planner's existing validity checks (!finale, durationSec > 0, !sameFile, !failedProxy),
     * prefers duration-band + target-language copies, then duration-band copies, then any
     * valid copy; within the winning tier prefers local FeatureStore cache, then ref.cached,
     * then smallest bytes/sec among priced copies; unpriced copies keep planner order. */
    OneAheadPlanner.FilePlan sp67cS1PickSmallest(java.util.List<OneAheadPlanner.FilePlan> sameEp,
            OneAheadPlanner.FileRef target) {
        if (sameEp == null) return null;
        java.util.List<OneAheadPlanner.FilePlan> valid = new java.util.ArrayList<>();
        for (OneAheadPlanner.FilePlan p : sameEp) {
            if (p == null || p.ref == null) continue;
            OneAheadPlanner.FileRef r = p.ref;
            if (r.finale || !(r.durationSec > 0)) continue;
            if (target != null && r.sameFile(target)) continue;
            if (isFailedProxyRef(r)) continue;
            valid.add(p);
        }
        if (valid.isEmpty()) return null;
        String targetLang = target == null ? "" : wantFor(target);
        double targetDur = target == null ? 0 : OneAheadGate.refAnchorDurationSec(planRuntimeSec, target.durationSec);
        java.util.List<OneAheadPlanner.FilePlan> tier1 = new java.util.ArrayList<>();
        java.util.List<OneAheadPlanner.FilePlan> tier2 = new java.util.ArrayList<>();
        for (OneAheadPlanner.FilePlan p : valid) {
            boolean durOk = sp67cS1DurationOk(p.ref.durationSec, targetDur);
            if (durOk) {
                tier2.add(p);
                if (sp67cS1LangOk(p.ref.language, targetLang)) tier1.add(p);
            }
        }
        java.util.List<OneAheadPlanner.FilePlan> group = !tier1.isEmpty() ? tier1
                : !tier2.isEmpty() ? tier2 : valid;
        java.util.List<OneAheadPlanner.FilePlan> localCached = new java.util.ArrayList<>();
        java.util.List<OneAheadPlanner.FilePlan> flagCached = new java.util.ArrayList<>();
        for (OneAheadPlanner.FilePlan p : group) {
            if (isCached(p)) localCached.add(p);
            else if (p.ref.cached) flagCached.add(p);
        }
        java.util.List<OneAheadPlanner.FilePlan> pool = !localCached.isEmpty() ? localCached
                : !flagCached.isEmpty() ? flagCached : group;
        OneAheadPlanner.FilePlan best = null;
        double bestRate = Double.POSITIVE_INFINITY;
        for (OneAheadPlanner.FilePlan p : pool) {
            OneAheadPlanner.FileRef r = p.ref;
            double rate = sp67cS1Rate(r.fileSize, r.durationSec);
            if (!(rate > 0)) continue;
            if (best == null || rate < bestRate - 1e-9
                    || (Math.abs(rate - bestRate) <= 1e-9 && r.fileSize < best.ref.fileSize)) {
                best = p;
                bestRate = rate;
            }
        }
        return best != null ? best : pool.get(0); // unpriced copies keep planner's order
    }

    /** Duration within the reference gate of the target (tight ratio). Used only to
     * rank copies within an episode (never drops the episode). Pure. */
    static boolean sp67cS1DurationOk(double copyDur, double targetDur) {
        if (!(targetDur > 0)) return true;
        if (!(copyDur > 0)) return false;
        return OneAheadSmallRef.accepts(copyDur, targetDur, java.util.Collections.<Double>emptyList());
    }

    /** Target language match when the target language is known; unknown on either
     * side counts as same. Used only to rank copies within an episode (never drops). Pure. */
    static boolean sp67cS1LangOk(String copyLang, String targetLangNorm) {
        if (targetLangNorm == null || targetLangNorm.isEmpty()) return true;
        String c = TrackChooser.normalize(copyLang);
        if (c.isEmpty()) return true;
        return targetLangNorm.equals(c);
    }

    /** Reorders/dedups copies per episodeId via the smallest-rate pick without ever
     * dropping an episode or changing which episode is the pin; logs one sp67cS1 ref line
     * per collapsed episode and one per leading prefix neighbour. */
    java.util.List<OneAheadPlanner.FilePlan> sp67cS1DedupOrdered(java.util.List<OneAheadPlanner.FilePlan> ordered,
            OneAheadPlanner.FileRef target) {
        if (ordered == null || ordered.size() <= 1) {
            logSp67cS1PrefixPicks(ordered, target, null);
            return ordered;
        }
        java.util.LinkedHashMap<String, java.util.List<OneAheadPlanner.FilePlan>> byEp =
                new java.util.LinkedHashMap<>();
        java.util.List<OneAheadPlanner.FilePlan> nullEp = new java.util.ArrayList<>();
        for (OneAheadPlanner.FilePlan p : ordered) {
            String ep = (p == null || p.ref == null || p.ref.episodeId == null || p.ref.episodeId.isEmpty())
                    ? null : p.ref.episodeId;
            if (ep == null) nullEp.add(p);
            else {
                java.util.List<OneAheadPlanner.FilePlan> g = byEp.get(ep);
                if (g == null) { g = new java.util.ArrayList<>(); byEp.put(ep, g); }
                g.add(p);
            }
        }
        java.util.List<OneAheadPlanner.FilePlan> out = new java.util.ArrayList<>();
        java.util.Set<String> logged = new java.util.HashSet<>();
        for (java.util.Map.Entry<String, java.util.List<OneAheadPlanner.FilePlan>> e : byEp.entrySet()) {
            java.util.List<OneAheadPlanner.FilePlan> g = e.getValue();
            if (g.size() == 1) { out.add(g.get(0)); continue; }
            OneAheadPlanner.FilePlan pick = sp67cS1PickSmallest(g, target);
            if (pick == null) { out.add(g.get(0)); continue; } // never drop an episode or alter the pin
            out.add(pick);
            double rate = sp67cS1Rate(pick.ref.fileSize, pick.ref.durationSec);
            safeLog(String.format(java.util.Locale.US, "sp67cS1 ref ep=%s pick=%dMB rate=%.2fMB/s prefix=%d",
                    pick.ref.episodeId == null ? "-" : pick.ref.episodeId,
                    pick.ref.fileSize / 1_000_000L, Math.max(0.0, rate) / 1_000_000.0,
                    (int) Math.round(sp162PrefixSec())));
            if (pick.ref.episodeId != null) logged.add(pick.ref.episodeId);
        }
        out.addAll(nullEp);
        logSp67cS1PrefixPicks(out, target, logged);
        return out;
    }

    /** Logs the chosen copy for each leading prefix neighbour (even without duplicates). */
    private void logSp67cS1PrefixPicks(java.util.List<OneAheadPlanner.FilePlan> ordered,
            OneAheadPlanner.FileRef target, java.util.Set<String> alreadyLogged) {
        if (ordered == null) return;
        int n = Math.min(SP67CS1_PREFIX_REFS, ordered.size());
        for (int i = 0; i < n; i++) {
            OneAheadPlanner.FilePlan p = ordered.get(i);
            if (p == null || p.ref == null) continue;
            if (alreadyLogged != null && p.ref.episodeId != null && alreadyLogged.contains(p.ref.episodeId)) continue;
            double rate = sp67cS1Rate(p.ref.fileSize, p.ref.durationSec);
            if (!(rate > 0)) continue;
            safeLog(String.format(java.util.Locale.US, "sp67cS1 ref ep=%s pick=%dMB rate=%.2fMB/s prefix=%d",
                    p.ref.episodeId == null ? "-" : p.ref.episodeId,
                    p.ref.fileSize / 1_000_000L, rate / 1_000_000.0,
                    (int) Math.round(sp162PrefixSec())));
        }
    }

    /** Prefix log line for the run (no URL, id beyond the target video id). */
    static String sp67cS1PrefixLine(String vid, int refs, int secs, Detector.Segment found, long wallMs) {
        String span = found == null ? "none"
                : String.format(java.util.Locale.US, "%.1f-%.1f", found.start, found.end);
        return "sp67cS1 prefix vid=" + (vid == null ? "-" : vid) + " refs=" + refs + " secs=" + secs
                + " found=" + span + " wallMs=" + wallMs;
    }

    /** SP-95: stand-in prefix log line (logs actual prefix constant or grown window; no URL). */
    static String sp95ProxyPrefixLine(String vid, int secs, Detector.Segment found) {
        String span = found == null ? "none"
                : String.format(java.util.Locale.US, "%.1f-%.1f", found.start, found.end);
        return "sp95 proxy-prefix vid=" + (vid == null ? "-" : vid) + " secs=" + secs
                + " found=" + span;
    }

    private void logSp95(String vid, int secs, Detector.Segment found) {
        String line = sp95ProxyPrefixLine(vid, secs, found);
        sp95Logs.add(line);
        safeLog(line);
    }

    /** Grows a prefix head [have,toSec) with one range read and joins it; failed growth keeps the prefix. */
    private EpisodeFeatures sp67cS1GrowHead(OneAheadPlanner.FilePlan fp, EpisodeFeatures feat, double toSec,
            java.util.List<ByteBudget> fileBudgets, ByteBudget dayBudget, ByteBudget extBudget,
            java.util.List<String> pins) {
        if (feat == null || feat.head == null || fp == null || fp.ref == null) return feat;
        double from = feat.head.end();
        if (!(toSec > from + 0.5)) return feat;
        if (sp69aHeavyPlan(fp) || (feat.id != null && sp69aHeavy(feat.id))) return feat;
        EpisodeFeatures xf;
        try {
            xf = obtain(OneAheadPlanner.headExtendPlan(fp, from, toSec),
                    newFileBudget(extBudget != null ? extBudget : dayBudget, fileBudgets), pins);
        } catch (RuntimeException oom) { return feat; }
        if (xf == null || xf.head == null) return feat;
        if (xf.fileSize != feat.fileSize || xf.headHash != feat.headHash) return feat;
        Track head;
        if (xf.head.offset <= feat.head.offset && xf.head.end() >= toSec - 0.5) head = xf.head;
        else head = concatHead(feat.head, xf.head);
        if (head == null) return feat;
        EpisodeFeatures merged = new EpisodeFeatures(feat.id, feat.fileSize, feat.headHash, feat.language,
                feat.duration, feat.audioEnd, feat.finale, head,
                feat.tail != null ? feat.tail : xf.tail, feat.langRule, feat.eof || xf.eof);
        if (merged.tail != null) cacheMerged(fp, merged, pins);
        return merged;
    }

    /** Grows every short prefix head in hand to its full first window. A failed or partial
     * growth stays below firstHeadSec and therefore stays gated by sp67cS1AllowPublish. */
    private boolean sp67cS1GrowPrefixHeads(java.util.List<EpisodeFeatures> refs,
            java.util.List<OneAheadPlanner.FilePlan> headPlans,
            java.util.List<ByteBudget> fileBudgets, ByteBudget dayBudget,
            java.util.List<String> pins, double seasonMaxWin) {
        boolean grew = false;
        if (refs == null || headPlans == null) return false;
        for (int gi = 0; gi < refs.size() && gi < headPlans.size(); gi++) {
            if (sp54bCancelled()) break;
            EpisodeFeatures before = refs.get(gi);
            if (!sp67cS1IsShortHead(before)) continue;
            OneAheadPlanner.FilePlan hp = headPlans.get(gi);
            double dur = Math.max(hp == null || hp.ref == null ? 0 : hp.ref.durationSec, before.duration);
            double want = OneAheadPlanner.seasonFirstHeadSec(dur, seasonMaxWin);
            EpisodeFeatures grown = sp67cS1GrowHead(hp, before, want, fileBudgets, dayBudget, null, pins);
            if (grown != null && grown.head != null && grown.head.end() > before.head.end() + 0.5) {
                refs.set(gi, grown);
                grew = true;
            }
        }
        return grew;
    }

    private static final class Sp67cS1GrowthOut {
        final Detector.Segment published, lastIntro, prevIntro;
        final String publishedSource;
        final boolean extendNow;
        Sp67cS1GrowthOut(Detector.Segment published, Detector.Segment lastIntro,
                Detector.Segment prevIntro, boolean extendNow) {
            this(published, OneAheadResult.SOURCE, lastIntro, prevIntro, extendNow);
        }
        Sp67cS1GrowthOut(Detector.Segment published, String publishedSource, Detector.Segment lastIntro,
                Detector.Segment prevIntro, boolean extendNow) {
            this.published = published; this.publishedSource = publishedSource;
            this.lastIntro = lastIntro; this.prevIntro = prevIntro; this.extendNow = extendNow;
        }
    }

    /** Single 120->240 growth + re-detect helper (shared by in-loop before ref #3 and post-loop).
     * Every publish branch (SP-49, SP-77f, tight/inner after sp53DivertRecheck, SP-47) routes through
     * sp67cS1AllowPublish; returns extendNow=true only when tight/inner touches the window/prefix
     * edge with >= HEAD_EXTEND_MIN_REFS (never breaks on plain none, loose, or held=pinned). */
    private Sp67cS1GrowthOut sp67cS1GrowAndRedetect(OneAheadPlanner.FileRef target, EpisodeFeatures t,
            java.util.List<EpisodeFeatures> refs, java.util.List<OneAheadPlanner.FilePlan> headPlans,
            String pinnedEp, boolean sp77aPinCleared, Detector.PairMemo pairMemo, OneAheadPlanner.FileRef targetRef,
            java.util.List<ByteBudget> fileBudgets, ByteBudget dayBudget, java.util.List<String> pins,
            String day, double seasonMaxWin, double headWinEnd, long startMs,
            Detector.Segment lastHeadIntro, Detector.Segment prevSeenIntro, boolean moreRefsPossible) {
        safeLog(sp67cS1PrefixLine(target.videoId, refs.size(), (int) Math.round(sp162PrefixSec()), lastHeadIntro,
                System.currentTimeMillis() - startMs));
        boolean grew = sp67cS1GrowPrefixHeads(refs, headPlans, fileBudgets, dayBudget, pins, seasonMaxWin);
        logBytes(day, fileBudgets);
        if (!grew || sp54bCancelled() || refs.isEmpty())
            return new Sp67cS1GrowthOut(null, lastHeadIntro, prevSeenIntro, false);
        long eh0 = System.currentTimeMillis();
        String fp = sp58Fingerprint(true, t, refs);
        Detector.Result res = sp58Cached(fp, "ext-direct");
        if (res == null) { res = headsDetect(t, refs, pairMemo); sp58Store(fp, res); }
        if (sp54bCancelled()) return new Sp67cS1GrowthOut(null, lastHeadIntro, prevSeenIntro, false);
        Detector.Segment cur = introOf(res);
        safeLog(sp67cS1PrefixLine(target.videoId, refs.size(), (int) Math.round(headWinEnd), cur,
                System.currentTimeMillis() - startMs));
        if (cur == null) {
            if (refs.size() >= 2) {
                java.util.List<Detector.Segment> singles = new java.util.ArrayList<>();
                for (EpisodeFeatures sr : refs)
                    singles.add(introOf(headsDetect(t, java.util.Collections.singletonList(sr), pairMemo)));
                Sp49Decision sp49 = sp49Decide(res, singles, headWinEnd, refs, pinnedEp,
                        java.util.Collections.<Detector.Segment>emptyList());
                if (sp49.publish) {
                    java.util.List<Detector.Segment> wide = new java.util.ArrayList<>();
                    for (EpisodeFeatures sr : refs) wide.add(singleBaseBound(t, sr, pairMemo));
                    sp49 = sp49Decide(res, singles, headWinEnd, refs, pinnedEp, wide);
                }
                safeLog(sp49Line(sp49.ref, sp49.span, sp49.action));
                // SP-77a fix 1: a cleared pin vetoes the single-good-neighbour promotion.
                if (!sp77aPinCleared && sp49.publish && sp67cS1AllowPublish(sp49.span, refs)) {
                    storeEarlyIntro(target, t, sp49.span);
                    String line = detectEarlyLine(sp49.span, System.currentTimeMillis() - eh0, refs.size(), false);
                    lastEarlyPublishLog = line;
                    safeLog(line);
                    safeLog(headWindowLine(headWinEnd, sp49.span, false, "none"));
                    if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                    return new Sp67cS1GrowthOut(sp49.span, null, prevSeenIntro, false);
                }
            }
            // SP-77f: re-check identical opening on grown 240 s heads only when cur == null and SP-49 did not publish.
            Detector.Segment sp77f = sp77fTryEarlyPrefix(target, t, refs,
                    sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2 || canExtendHead(t),
                    moreRefsPossible, pinnedInHand(refs, pinnedEp), res, headWinEnd);
            if (sp77f != null) return new Sp67cS1GrowthOut(sp77f, PrefixMatcher.SOURCE, null, prevSeenIntro, false);
            logSp42(res);
            return new Sp67cS1GrowthOut(null, null, prevSeenIntro, false);
        }
        Detector.Segment prev = prevSeenIntro;
        boolean tight = tightIntro(cur);
        boolean inner = !tight && innerIntro(cur, prev);
        Sp53Divert dv = null;
        if ((tight || inner) && !touchesHeadEnd(cur, headWinEnd)
                && sp67cS1AllowPublish(cur, refs) && pinnedInHand(refs, pinnedEp)
                && sp77aClearedOk(sp77aPinCleared, refs, cur, tight, inner))
            dv = sp53DivertRecheck(t, refs, headPlans, cur, headWinEnd, pinnedEp, prev, pairMemo, targetRef,
                    fileBudgets, dayBudget, sp53JobBudget(dayBudget), pins, day);
        if (dv != null && dv.diverted && dv.span == null) {
            sp53LogHold(cur, refs.size(), eh0);
            return new Sp67cS1GrowthOut(null, cur, prevSeenIntro, false);
        }
        if (dv != null && dv.diverted) {
            cur = dv.span;
            tight = tightIntro(cur);
            inner = !tight && innerIntro(cur, prev);
        }
        boolean allow = sp67cS1AllowPublish(cur, refs);
        Detector.Segment nextPrev = allow ? cur : prevSeenIntro;
        if ((tight || inner) && !touchesHeadEnd(cur, headWinEnd) && allow) {
            if (!pinnedInHand(refs, pinnedEp)
                    || !sp77aClearedOk(sp77aPinCleared, refs, cur, tight, inner)) {
                String span = String.format(java.util.Locale.US, "%.1f-%.1f", cur.start, cur.end);
                safeLog("detect-early intro=" + span + " ms=" + (System.currentTimeMillis() - eh0)
                        + " refs=" + refs.size() + " held=pinned");
                return new Sp67cS1GrowthOut(null, cur, nextPrev, false);
            }
            storeEarlyIntro(target, t, cur);
            String line = detectEarlyLine(cur, System.currentTimeMillis() - eh0, refs.size(), inner);
            lastEarlyPublishLog = line;
            safeLog(line);
            safeLog(headWindowLine(headWinEnd, cur, false, "none"));
            if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
            return new Sp67cS1GrowthOut(cur, cur, nextPrev, false);
        }
        if (tight || inner) {
            if (refs.size() < HEAD_EXTEND_MIN_REFS) {
                String span = String.format(java.util.Locale.US, "%.1f-%.1f", cur.start, cur.end);
                safeLog("detect-early intro=" + span + " ms=" + (System.currentTimeMillis() - eh0)
                        + " refs=" + refs.size() + " held=touches-end");
                return new Sp67cS1GrowthOut(null, cur, nextPrev, false);
            }
            return new Sp67cS1GrowthOut(null, cur, nextPrev, true);
        }
        boolean sp47 = !sp77aPinCleared && sp47Decide(cur, headWinEnd, pinnedInHand(refs, pinnedEp), refs.size(), prev) && allow;
        safeLog(sp47LooseLine(cur, sp47));
        if (sp47) {
            storeEarlyIntro(target, t, cur);
            String line = detectEarlyLine(cur, System.currentTimeMillis() - eh0, refs.size(), false);
            lastEarlyPublishLog = line;
            safeLog(line);
            safeLog(headWindowLine(headWinEnd, cur, false, "none"));
            if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
            return new Sp67cS1GrowthOut(cur, cur, nextPrev, false);
        }
        return new Sp67cS1GrowthOut(null, cur, nextPrev, false);
    }

    /** SP-95: stand-in (tryProxy) prefix->240 growth + re-detect helper (shared by in-loop before ref #3
     * and post-loop). Keeps tryProxy's exact detection/publish rules (SP-53 lazy sp49, sp53DivertRecheck,
     * publishProxyEarly, sp67cS1AllowPublish, pinnedInHand, sp77aClearedOk); logs sp95 proxy-prefix before
     * growth (actual prefix constant) and after growth (grown window end). */
    private Sp67cS1GrowthOut sp95ProxyGrowAndRedetect(OneAheadPlanner.FileRef target, EpisodeFeatures pFeat,
            java.util.List<EpisodeFeatures> refs, java.util.List<OneAheadPlanner.FilePlan> headPlans,
            String pinnedEp, boolean sp77aPinCleared, Detector.PairMemo pairMemo, OneAheadPlanner.FileRef targetRef,
            java.util.List<ByteBudget> fileBudgets, ByteBudget dayBudget, java.util.List<String> pins,
            String day, double seasonMax, double headWinEnd, double tDur,
            OneAheadProxy.Lock[] earlyLock, double[] earlyNom, Detector.Segment[] proxyEarly,
            double proxyListedDurSec, Detector.Segment lastHeadIntro, Detector.Segment prevSeenIntro) {
        logSp95(target.videoId, (int) Math.round(sp162PrefixSec()), lastHeadIntro);
        boolean grew = sp67cS1GrowPrefixHeads(refs, headPlans, fileBudgets, dayBudget, pins, seasonMax);
        logBytes(day, fileBudgets);
        if (!grew || cancelSeen || sp54bCancelled() || refs.isEmpty())
            return new Sp67cS1GrowthOut(null, lastHeadIntro, prevSeenIntro, false);
        long eh0 = System.currentTimeMillis();
        String fp = sp58Fingerprint(true, pFeat, refs);
        Detector.Result res = sp58Cached(fp, "ext-proxy");
        if (res == null) { res = headsDetect(pFeat, refs, pairMemo); sp58Store(fp, res); }
        if (sp54bCancelled()) return new Sp67cS1GrowthOut(null, lastHeadIntro, prevSeenIntro, false);
        Detector.Segment cur = introOf(res);
        if (cur == null) {
            Sp49Decision sp53d = sp53LazyDecide(pFeat, refs, res, headWinEnd, pinnedEp, pairMemo);
            if (refs.size() >= 2) safeLog(sp49Line(sp53d.ref, sp53d.span, sp53d.action));
            if (!sp77aPinCleared && sp53d.publish && sp53SupClear(refs, sp53d.ref, sp53d.span)
                    && sp67cS1AllowPublish(sp53d.span, refs)) {
                boolean sp53pub = publishProxyEarly(target, pFeat, sp53d.span, tDur,
                        refs.size(), eh0, false, fileBudgets, dayBudget, day,
                        earlyLock, earlyNom, proxyEarly, proxyListedDurSec);
                if (cancelSeen || sp54bCancelled()) return new Sp67cS1GrowthOut(null, null, prevSeenIntro, false);
                logSp95(target.videoId, (int) Math.round(headWinEnd), sp53d.span);
                safeLog(headWindowLine(headWinEnd, sp53d.span, false, sp53pub ? "none" : "proxy-map"));
                return new Sp67cS1GrowthOut(sp53d.span, null, prevSeenIntro, false);
            }
            logSp95(target.videoId, (int) Math.round(headWinEnd), null);
            if (sp53NeedsConfirm(sp53d, refs, pinnedEp, headWinEnd)) {
                safeLog(sp53Line(sp53d.ref, sp53d.span, "confirm-fetch"));
            }
            logSp42(res);
            return new Sp67cS1GrowthOut(null, null, prevSeenIntro, false);
        }
        logSp95(target.videoId, (int) Math.round(headWinEnd), cur);
        Detector.Segment prev = prevSeenIntro;
        boolean tight = tightIntro(cur);
        boolean inner = !tight && innerIntro(cur, prev);
        Sp53Divert dv = null;
        if ((tight || inner) && !touchesHeadEnd(cur, headWinEnd)
                && sp67cS1AllowPublish(cur, refs) && pinnedInHand(refs, pinnedEp)
                && sp77aClearedOk(sp77aPinCleared, refs, cur, tight, inner))
            dv = sp53DivertRecheck(pFeat, refs, headPlans, cur, headWinEnd, pinnedEp, prev, pairMemo, targetRef,
                    fileBudgets, dayBudget, sp53JobBudget(dayBudget), pins, day);
        if (dv != null && dv.diverted && dv.span == null) {
            sp53LogHold(cur, refs.size(), eh0);
            return new Sp67cS1GrowthOut(null, cur, prevSeenIntro, false);
        }
        if (dv != null && dv.diverted) {
            cur = dv.span;
            tight = tightIntro(cur);
            inner = !tight && innerIntro(cur, prev);
        }
        boolean allow = sp67cS1AllowPublish(cur, refs);
        Detector.Segment nextPrev = allow ? cur : prevSeenIntro;
        if ((tight || inner) && !touchesHeadEnd(cur, headWinEnd) && allow) {
            if (!pinnedInHand(refs, pinnedEp)
                    || !sp77aClearedOk(sp77aPinCleared, refs, cur, tight, inner)) {
                String span = String.format(java.util.Locale.US, "%.1f-%.1f", cur.start, cur.end);
                safeLog("detect-early intro=" + span + " ms=" + (System.currentTimeMillis() - eh0)
                        + " refs=" + refs.size() + " held=pinned");
                return new Sp67cS1GrowthOut(null, cur, nextPrev, false);
            }
            boolean published = publishProxyEarly(target, pFeat, cur, tDur, refs.size(), eh0, inner,
                    fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, proxyListedDurSec);
            if (cancelSeen || sp54bCancelled()) return new Sp67cS1GrowthOut(null, cur, nextPrev, false);
            safeLog(headWindowLine(headWinEnd, cur, false, published ? "none" : "proxy-map"));
            return new Sp67cS1GrowthOut(cur, cur, nextPrev, false);
        }
        if (tight || inner) {
            if (refs.size() < HEAD_EXTEND_MIN_REFS) {
                String span = String.format(java.util.Locale.US, "%.1f-%.1f", cur.start, cur.end);
                safeLog("detect-early intro=" + span + " ms=" + (System.currentTimeMillis() - eh0)
                        + " refs=" + refs.size() + " held=touches-end");
                return new Sp67cS1GrowthOut(null, cur, nextPrev, false);
            }
            return new Sp67cS1GrowthOut(null, cur, nextPrev, true);
        }
        String span = String.format(java.util.Locale.US, "%.1f-%.1f", cur.start, cur.end);
        safeLog("detect-early intro=" + span + " ms=" + (System.currentTimeMillis() - eh0)
                + " refs=" + refs.size() + " held=button-only");
        return new Sp67cS1GrowthOut(null, cur, nextPrev, false);
    }

    /** Pure early-stop decision. full ran on the inHand references, prev on all but the last
     * of them (same target and detector); nextCached is kept for the callers' signature but
     * no longer decides: a missing type may exist only in an unread reference, cached or
     * not (device p48: intro-only at 4 refs, the uncached 5th never read, credits never
     * looked for). True only when fetching more cannot change the answer: at least 3
     * references are in hand, both types are reported, every reported type is backed by
     * at least 2 references agreeing within the detector tolerance, and the N-reference
     * answer matches the (N-1)-reference one. A single-type or empty answer never stops
     * while an unread reference remains; the fetch loops end on references running out,
     * the planner cap, or the byte budgets inside obtain(). No case keeps the old
     * single-type stop: a playing job whose intro is already delivered and a
     * next-episode job both have the remaining job time, and the corpus bench shows the
     * 5th reference carries credits the first four miss. */
    static boolean shouldStopEarly(int inHand, boolean nextCached, Detector.Result full, Detector.Result prev) {
        if (inHand < Math.max(EARLY_STOP_MIN_REFS, OneAheadPlanner.MIN_REFS)) return false;
        if (inHand >= OneAheadPlanner.MAX_REFS) return false;
        boolean intro = false, credits = false;
        if (full != null) for (Detector.Segment s : full.segments) {
            if ("intro".equals(s.type)) intro = true;
            else if ("credits".equals(s.type)) credits = true;
            // One more reference could overturn a range the existing rules would not report.
            if (s.refCount < 2 || Math.max(s.spreadStart, s.spreadEnd) > EARLY_STOP_AGREE_TOL) return false;
        }
        if (intro && credits) return sameAnswer(full, prev);
        return false;
    }

    /**
     * Cheap early-stop for the mid-job check (one detect, no N-1 twin): when both types are found
     * and each is backed by at least two references agreeing within EARLY_STOP_AGREE_TOL, fetching
     * more references cannot be required — the final detect still runs on what is in hand, and one
     * more reference could only widen support, not invalidate two agreeing ones. Without the twin,
     * though, the stop also needs every edge within EARLY_STOP_EDGE_TOL (the old stability
     * tolerance): looser answers keep fetching, where the added references wake the detector's
     * composite and replay guards. Single-type or empty answers never stop here either:
     * the missing type may exist only in an unread reference (see shouldStopEarly).
     */
    static boolean shouldStopCheap(int inHand, boolean nextCached, Detector.Result full) {
        if (inHand < Math.max(EARLY_STOP_MIN_REFS, OneAheadPlanner.MIN_REFS)) return false;
        if (inHand >= OneAheadPlanner.MAX_REFS) return false;
        boolean intro = false, credits = false;
        double widest = 0;
        if (full != null) for (Detector.Segment s : full.segments) {
            if ("intro".equals(s.type)) intro = true;
            else if ("credits".equals(s.type)) credits = true;
            if (s.refCount < 2 || Math.max(s.spreadStart, s.spreadEnd) > EARLY_STOP_AGREE_TOL) return false;
            widest = Math.max(widest, Math.max(s.spreadStart, s.spreadEnd));
        }
        if (intro && credits) return widest <= EARLY_STOP_EDGE_TOL;
        return false;
    }

    /** Why each missing type was not found, for the detect-final line: one short token per
     * missing type, taken only from what the detector already recorded in Result.notes —
     * the last rejected group of that type (rejected:<gate>), or no-candidate when no group
     * of that type was ever formed. Found types log nothing. */
    static String missingReasons(Detector.Result r) {
        return missingReason("intro", r) + missingReason("credits", r);
    }

    static String missingReason(String type, Detector.Result r) {
        if (r != null) for (Detector.Segment s : r.segments) if (type.equals(s.type)) return "";
        String gate = null;
        if (r != null) for (String n : r.notes) {
            if (n == null || !n.startsWith(type + " group ")) continue;
            int at = n.indexOf(": ");
            if (at >= 0) gate = n.substring(at + 2);
        }
        if (gate == null) return " " + type + "=none:no-candidate";
        String slug = gate.toLowerCase(java.util.Locale.US).replaceAll("[^a-z0-9]+", "-");
        while (slug.startsWith("-")) slug = slug.substring(1);
        while (slug.endsWith("-")) slug = slug.substring(0, slug.length() - 1);
        return " " + type + "=none:rejected:" + slug;
    }

    /** Same types, every edge within EARLY_STOP_EDGE_TOL: one more reference changed nothing. */
    private static boolean sameAnswer(Detector.Result full, Detector.Result prev) {
        if (full == null || prev == null || full.segments.size() != prev.segments.size()) return false;
        for (Detector.Segment s : full.segments) {
            boolean match = false;
            for (Detector.Segment p : prev.segments) {
                if (s.type.equals(p.type) && Math.abs(s.start - p.start) <= EARLY_STOP_EDGE_TOL
                        && Math.abs(s.end - p.end) <= EARLY_STOP_EDGE_TOL) { match = true; break; }
            }
            if (!match) return false;
        }
        return true;
    }

    /** True when the planned reference needs no download: its features are already stored. */
    private boolean isCached(OneAheadPlanner.FilePlan rp) {
        return features.has(storedKeyFor(rp.ref));
    }

    /** The language this run decodes: the wanted one, else the heard one, else the remembered ones ("" when none). */
    static String effectiveWant(OneAheadPlanner.FileRef ref) {
        if (ref == null) return "";
        String w = ref.language == null ? "" : ref.language.trim();
        if (!w.isEmpty()) return TrackChooser.normalize(w);
        String heard = ref.playedLang == null ? "" : ref.playedLang.trim();
        if (!heard.isEmpty()) return TrackChooser.normalize(heard);
        String r = ref.remembered == null ? "" : ref.remembered.trim();
        if (!r.isEmpty()) return TrackChooser.normalize(r);
        String d = ref.detectorLang == null ? "" : ref.detectorLang.trim();
        if (!d.isEmpty()) return TrackChooser.normalize(d);
        String p = ref.profileLang == null ? "" : ref.profileLang.trim();
        return TrackChooser.normalize(p);
    }

    /** Playing audio language under the audio-pick rule (TrackChooser priority), normalized ("" when unknown). */
    static String fastWantLang(OneAheadPlanner.FileRef ref, String audioSource) {
        if (ref == null) return "";
        boolean fb = TrackChooser.PREVIOUS.equals(audioSource) || TrackChooser.UNKNOWN.equals(audioSource);
        String[] order = fb
                ? new String[]{ref.playedLang, ref.remembered, ref.detectorLang, ref.profileLang, ref.language}
                : new String[]{ref.language, ref.playedLang, ref.remembered, ref.detectorLang, ref.profileLang};
        for (String s : order) {
            String n = TrackChooser.normalize(s);
            if (!n.isEmpty()) return n;
        }
        return "";
    }

    /** True when a stand-in candidate is known to be in another language than {@code wantLang}. */
    static boolean isOtherLangStandIn(OneAheadPlanner.FileRef proxy, String wantLang) {
        if (proxy == null) return false;
        if (proxy.otherLang) return true;
        if (wantLang == null || wantLang.isEmpty()) return false;
        String pLang = TrackChooser.normalize(proxy.probedLang);
        if (!pLang.isEmpty() && !pLang.equals(wantLang)) return true;
        String rLang = TrackChooser.normalize(proxy.language);
        return !rLang.isEmpty() && !rLang.equals(wantLang);
    }

    private static String standInLang(OneAheadPlanner.FileRef proxy) {
        if (proxy == null) return "";
        String p = TrackChooser.normalize(proxy.probedLang);
        return !p.isEmpty() ? p : TrackChooser.normalize(proxy.language);
    }

    /** Cache key of one file in this run: the language infix keeps a Russian decode from an English run. */
    static String featureKey(OneAheadPlanner.FileRef ref) {
        String want = effectiveWant(ref);
        return want.isEmpty() ? OneAheadStores.key(ref.episodeId, ref.fileSize, ref.headHash)
                : OneAheadStores.key(ref.episodeId, ref.fileSize, ref.headHash, want);
    }

    /**
     * SP-41x: the same window from the sound the player already decoded (the listener's files),
     * or null when the playing file was not heard over the whole of it: the caller then reads
     * the network slice as before. Only the playing episode's own file is ever heard, and the
     * files must belong to this very stream (episode id, url hash, length). The samples are
     * the listener's raw 4 kHz mono on the file's presentation clock, the form the slice
     * reader returns, so the line-up that follows is the same code on the same sound. One log
     * line per window. Never throws.
     */
    private float[] sp41xHeardWindow(OneAheadPlanner.FileRef target, double startSec, double lenSec) {
        if (!playingEpisode || sp41xDir == null || target == null) return null;
        float[] pcm = null;
        String why;
        try {
            Sp41xHeard.Read r = Sp41xHeard.window(sp41xDir, target.videoId, target.urlHash,
                    target.durationSec, startSec, lenSec);
            pcm = r.pcm;
            why = r.why;
        } catch (Throwable ignored) {
            pcm = null;
            why = "error";
        }
        if (pcm != null) sp41xHeardWindows++;
        else sp41xNetWindows++;
        String line = String.format(java.util.Locale.US, "sp41x window src=%s why=%s start=%.1f len=%.0f",
                pcm != null ? "heard" : "net", why, startSec, lenSec);
        sp41xLines.add(line);
        safeLog(line);
        return pcm;
    }

    /** SP-113: nominal start of the song-start window (stand-in clock), as mapProxyFast places it; -1 when it does not fit. */
    static double sp113Start(Track head, Detector.Segment intro) {
        if (head == null || intro == null || !Double.isFinite(intro.start)) return -1;
        double nom = Math.max(head.offset + OneAheadProxy.SEARCH_S,
                Math.min(intro.start, head.end() - OneAheadProxy.WIN_S - OneAheadProxy.SEARCH_S));
        return OneAheadProxy.sp50SearchFit(nom, head) ? nom : -1;
    }

    /** Last song-start nominal whose retry lock held (NaN: none); lets the final step reuse that head lock. */
    private volatile double sp113Nom = Double.NaN;

    /**
     * SP-113: the head line-up on the HEARD window failed (dialogue in a dub is no verdict): one
     * network read of 20 s of the already-resolved playing file at the song start, as before SP-41x,
     * lined up with the same code and thresholds. Returns the lock (nomIO[0] = its nominal) or null.
     */
    private OneAheadProxy.Lock sp113Retry(OneAheadPlanner.FileRef target, EpisodeFeatures pFeat, Detector.Segment intro,
                                          ByteBudget dayBudget, List<ByteBudget> fileBudgets, PlaybackGuard g,
                                          boolean arm, double[] nomIO) {
        double nom = pFeat == null ? -1 : sp113Start(pFeat.head, intro);
        if (nom < 0) return null;
        OneAheadProxy.Lock r = null;
        if (arm) setIntroSearch(true, playingIntroExpMs(pFeat.head.end(),
                seasonStoredMaxEndOrErr(target, target.language == null ? "" : target.language)), "align-20s");
        try {
            float[] tw = fetchTargetWindowNet(target, nom, OneAheadProxy.WIN_S, newFileBudget(dayBudget, fileBudgets), g);
            sp113Win = tw; // SP-331b: the inside check compares what of it lies in the opening (no new read)
            if (tw != null) r = OneAheadProxy.alignOne(new Correlator(), tw, nom, OneAheadProxy.slice(pFeat.head,
                    nom - OneAheadProxy.SEARCH_S, OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S), nom - OneAheadProxy.SEARCH_S);
        } catch (DemuxException e) {
            if (e.kind == DemuxException.Kind.CANCELLED) cancelSeen = true;
        } finally {
            if (arm) setIntroSearch(false, -1L);
        }
        boolean ok = r != null && r.ok;
        String line = String.format(java.util.Locale.US, "sp41x retry src=net why=heard-failed start=%.1f result=%s",
                nom, ok ? "lock" : "fail");
        sp41xLines.add(line);
        safeLog(line);
        if (!ok) return null;
        nomIO[0] = nom;
        sp113Nom = nom;
        return r;
    }

    /** Reads one alignment window from the playing file in the viewer's own language (never overridden by a stand-in's runLang). */
    private float[] fetchTargetWindow(OneAheadPlanner.FileRef target, double startSec, double lenSec,
                                      ByteBudget budget, PlaybackGuard g) throws DemuxException {
        // SP-41x: the player has usually decoded this stretch already: then no byte is read.
        float[] heard = sp41xHeardWindow(target, startSec, lenSec);
        if (heard != null) return heard;
        return fetchTargetWindowNet(target, startSec, lenSec, budget, g);
    }

    /** The network read of one window, never from the heard files (the form before SP-41x). */
    private float[] fetchTargetWindowNet(OneAheadPlanner.FileRef target, double startSec, double lenSec,
                                         ByteBudget budget, PlaybackGuard g) throws DemuxException {
        DemuxFeatureFetcher df = windows instanceof DemuxFeatureFetcher ? (DemuxFeatureFetcher) windows : null;
        if (df != null && !runLang.isEmpty()) df.setRunLang("");
        try {
            return windows.fetchWindow(target, startSec, lenSec, budget, g);
        } finally {
            if (df != null && !runLang.isEmpty()) df.setRunLang(runLang);
        }
    }

    /** Wanted language for this file: the run language once the target chose, else the per-file want. */
    private String wantFor(OneAheadPlanner.FileRef ref) {
        if (runLang != null && !runLang.isEmpty()) return runLang;
        return effectiveWant(ref);
    }

    /** Cache key for this file in this run: the run language is what goes into the key for references. */
    private String keyFor(OneAheadPlanner.FileRef ref) {
        if (runLang != null && !runLang.isEmpty())
            return OneAheadStores.key(ref.episodeId, ref.fileSize, ref.headHash, runLang);
        return featureKey(ref);
    }

    /** Stored key for one file: the run language first, then the viewer's own decode. An other-language
     * stand-in still compares stored references across languages (Detector.Config.crossLang), so a run
     * whose language missed the cache reuses the viewer-language entry instead of re-reading the file. */
    private String storedKeyFor(OneAheadPlanner.FileRef ref) {
        return storedKeyFor(ref, runLang);
    }

    /** Stored key for one file under the language in force (the target language when the run language
     * field is empty or stale): the key for {@code lang} first when it names a language, then the
     * viewer's own decode. Package-visible for the cross-language self test. */
    String storedKeyFor(OneAheadPlanner.FileRef ref, String lang) {
        String l = TrackChooser.normalize(lang);
        if (!l.isEmpty()) {
            String k = OneAheadStores.key(ref.episodeId, ref.fileSize, ref.headHash, l);
            if (features.has(k)) return k;
        }
        String w = featureKey(ref);
        if (features.has(w)) return w;
        return l.isEmpty() ? w
                : OneAheadStores.key(ref.episodeId, ref.fileSize, ref.headHash, l);
    }

    /** True when the cached features may be reused for this run: any decoded language is accepted.
     * A language-fallback reference decoded on its main track is stored under the decoded language
     * and still compares across languages, so the language never refuses a cached entry here.
     * Identity (size, hash, episode) is enforced by every caller beside this check. */
    private boolean cachedLangOk(EpisodeFeatures cached, String want, OneAheadPlanner.FileRef ref) {
        return true;
    }

    /** The target chose first: its decoded track language becomes the run language ("" = no tag, refs free). */
    private void startRunLang(EpisodeFeatures targetFeat) {
        // The target (or the proxy copy standing in for it) is in hand: its real duration anchors the references' range
        // (SP-298: guard against corrupt > 3 h / < 3 min headers so normal neighbour episodes are not discarded as clips).
        runTargetDur = targetFeat == null ? 0 : OneAheadGate.refAnchorDurationSec(planRuntimeSec, targetFeat.duration);
        readRefDur.clear();
        startRunLang(targetFeat == null ? "" : targetFeat.language, targetFeat == null ? 0 : targetFeat.langRule);
    }

    private void startRunLang(String decodedLang, int rule) {
        String lang = TrackChooser.normalize(decodedLang);
        runLang = lang == null ? "" : lang;
        String from = rule > 0 ? String.valueOf(rule) : "cache";
        safeLog("run lang=" + (runLang.isEmpty() ? "-" : runLang) + " from=" + from);
        if (runLangSink != null) runLangSink.onRunLang(runLang.isEmpty() ? "-" : runLang);
        try {
            if (fetcher instanceof DemuxFeatureFetcher) ((DemuxFeatureFetcher) fetcher).setRunLang(runLang);
        } catch (Throwable ignored) {
            // Logging/override only.
        }
    }

    private void clearRunLang() {
        runLang = "";
        runTargetDur = 0;
        readRefDur.clear();
        try {
            if (fetcher instanceof DemuxFeatureFetcher) ((DemuxFeatureFetcher) fetcher).setRunLang("");
        } catch (Throwable ignored) {
            // Best effort.
        }
    }

    /** Drops the kept stand-in head: the next stand-in candidate must read its own. */
    private void clearFastProxyHead() {
        fastProxyHead = null;
        fastProxyHeadWant = "";
        fastProxyHeadChannels = 0;
        fastProxyHeadUrlHash = 0;
    }

    /** SP-41z: marks the active stand-in so its mid-read abort uses the 105 MB/min
     * stand-in ceiling (identity-based; concurrent reference reads keep 48). */
    private void markStandIn(OneAheadPlanner.FileRef proxy) {
        if (proxy == null) return;
        try {
            if (fetcher instanceof DemuxFeatureFetcher)
                ((DemuxFeatureFetcher) fetcher).setStandInTarget(proxy.fileSize, proxy.headHash);
            if (windows instanceof DemuxFeatureFetcher && windows != fetcher)
                ((DemuxFeatureFetcher) windows).setStandInTarget(proxy.fileSize, proxy.headHash);
        } catch (Throwable ignored) { }
    }

    /** SP-170: test seam for the ear shadow (a JVM has no system property). */
    static volatile boolean SP170_ON_FOR_TEST;
    /** SP-170: fewer heard seconds than this: no compare ('short'). */
    static final double SP170_MIN_HEARD_SEC = 40.0;
    /** SP-170: the shadow lines of this runner, in order (tests read them). */
    final List<String> sp170Lines = java.util.Collections.synchronizedList(new ArrayList<String>());

    /** SP-170: the neighbours of the last head compare with two or more of them, and the run they belong to. */
    private volatile List<EpisodeFeatures> sp170PendingRefs;
    private volatile OneAheadPlanner.FileRef sp170PendingFor;
    /** SP-170: the run whose shadow compare has run (one compare per job). */
    private volatile OneAheadPlanner.FileRef sp170RanFor;
    /** SP-170: where the shadow is running: "publish" or "final". */
    private String sp170At = "final";

    /** SP-170: the shadow right after an early publish of the stand-in path, with the neighbours that compare used. */
    private void sp170AfterPublish(OneAheadPlanner.FileRef target, Detector.Segment standin) {
        try {
            List<EpisodeFeatures> refs = sp170PendingRefs;
            if (refs == null || target == null || sp170PendingFor != target) return;
            sp170At = "publish";
            sp170EarShadow(target, refs, standin);
        } catch (Throwable ignored) {
            // a measurement never reaches the run
        } finally {
            sp170At = "final";
        }
    }

    /** SP-170: the measurement switch: debug system property debug.oneahead.earshadow = 1, or the test seam. */
    private static boolean sp170On() {
        if (SP170_ON_FOR_TEST) return true;
        try {
            Object s = Class.forName("android.os.SystemProperties").getMethod("get", String.class)
                    .invoke(null, "debug.oneahead.earshadow");
            return s != null && "1".equals(s.toString().trim());
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * SP-170, MEASUREMENT ONLY: what the detector finds with the sound the listener heard as the target against
     * the neighbours in hand, logged as one line beside the stand-in's own result. Runs once, at the stand-in
     * job's final compare, only when the switch is on. Own detector and pair memory, no hints pass, no speed
     * retry, no network; touches nothing the run reads later; never throws.
     */
    private void sp170EarShadow(OneAheadPlanner.FileRef target, List<EpisodeFeatures> refs, Detector.Segment standin) {
        try {
            if (!playingEpisode || sp41xDir == null || target == null || refs == null || refs.size() < 2 || !sp170On()) return;
            if (sp170RanFor == target) return; // one compare per job
            // the heard head may start at 10 or 20 s: playback starts a few seconds in (TV 12-03: heard=0.0 on every row)
            double[] span = Sp41xHeard.headSpan(sp41xDir, target.videoId, target.urlHash, target.durationSec);
            double from = span == null ? 0.0 : span[0];
            double heard = span == null ? 0.0 : span[1] - span[0];
            String si = standin == null ? "none"
                    : String.format(java.util.Locale.US, "intro=%.1f-%.1f", standin.start, standin.end);
            String ear, delta = "";
            long ms = 0;
            if (heard < SP170_MIN_HEARD_SEC) {
                ear = "short";
            } else if (!HeapGate.fits(HeapGate.DETECT_BYTES)) {
                ear = "heap";
            } else {
                long t0 = System.currentTimeMillis();
                Sp41xHeard.Read rd = Sp41xHeard.window(sp41xDir, target.videoId, target.urlHash, target.durationSec, from, heard);
                if (rd == null || rd.pcm == null) {
                    ear = "short";
                } else {
                    EpisodeFeatures et = new EpisodeFeatures(target.episodeId, target.fileSize, target.headHash,
                            target.language == null ? "" : target.language, target.durationSec, target.durationSec,
                            target.finale, Track.build(from, rd.pcm, 8), null);
                    List<EpisodeFeatures> hr = new ArrayList<>(refs.size());
                    for (EpisodeFeatures r : refs) hr.add(headOnly(r));
                    Detector d = detectors.create(false);
                    d.pairMemo = new Detector.PairMemo();
                    Detector.Segment e = introOf(d.detect(et, hr));
                    sp170RanFor = target;
                    ms = System.currentTimeMillis() - t0;
                    if (e == null) {
                        ear = "no-match";
                    } else {
                        ear = String.format(java.util.Locale.US, "intro=%.1f-%.1f", e.start, e.end);
                        if (standin != null) delta = String.format(java.util.Locale.US, " dstart=%.1f dend=%.1f",
                                e.start - standin.start, e.end - standin.end);
                    }
                }
            }
            String line = String.format(java.util.Locale.US, "sp170 ear-shadow at=%s heard=%.1f-%.1f refs=%d ear=%s standin=%s ms=%d%s",
                    sp170At, from, from + heard, refs.size(), ear, si, ms, delta);
            sp170Lines.add(line);
            safeLog(line);
        } catch (Throwable ignored) {
            // a measurement never reaches the run
        }
    }

    /** SP-41z: clears the active stand-in marking (references keep the 48 MB/min ceiling). */
    private void clearStandIn() {
        try {
            if (fetcher instanceof DemuxFeatureFetcher)
                ((DemuxFeatureFetcher) fetcher).setStandInTarget(0L, 0L);
            if (windows instanceof DemuxFeatureFetcher && windows != fetcher)
                ((DemuxFeatureFetcher) windows).setStandInTarget(0L, 0L);
        } catch (Throwable ignored) { }
    }

    /** The skip line for a reference without the run's language (the episode id follows it). */
    static String refSkipLine(String language, String episodeId) {
        String l = language == null || language.isEmpty() ? "-" : language;
        return "ref skipped: no " + l + " audio ep=" + episodeId;
    }

    /** SP-178: kill switch (tests). */
    static volatile boolean SP178_ENABLED = true;
    /** SP-178: the head the read loop compares the neighbours with (the stand-in's or the playing file's). */
    private volatile Track sp178Target;
    /** SP-178: one number per run, so that a head left behind by an earlier run warms nothing. */
    private volatile long sp178Gen;
    /** SP-178: items warmed in this process (tests). */
    static final java.util.concurrent.atomic.AtomicInteger SP178_ITEMS = new java.util.concurrent.atomic.AtomicInteger();
    /** SP-178: the ONE warm-up thread of the process (lowest priority, daemon): at most one warm-up runs
     * beside the read loop's compare, whatever the number of reader threads. */
    private static final java.util.concurrent.ExecutorService SP178_EXEC =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread w = new Thread(r, "oneahead-warm");
                w.setPriority(Thread.MIN_PRIORITY);
                w.setDaemon(true);
                return w;
            });

    /** SP-178 (pure): a warm-up item is still wanted: this run's, and against the target the loop has now
     * (t == null is a head's own share: wanted while the run lasts). */
    static boolean sp178Wanted(boolean enabled, long gen, long genNow, Track t, Track targetNow) {
        return enabled && gen == genNow && (t == null || t == targetNow);
    }

    /** SP-178: hands one item to the warm-up thread. Never throws, never waits. */
    private void sp178Submit(final Track t, final Track r, final long gen, final Detector.RetryMemo rm, final String who) {
        try {
            if (!SP178_ENABLED || rm == null || r == null || gen != sp178Gen) return;
            SP178_EXEC.execute(() -> sp178WarmPair(t, r, gen, rm, who));
        } catch (RuntimeException | OutOfMemoryError ignored) {
            // the compare computes what it needs, as before
        }
    }

    /** SP-178: the loop has its target head: the target's share and the pairs of the heads already stashed
     * go to the warm-up thread (the loop goes on at once). Never throws. */
    private void sp178SetTarget(EpisodeFeatures t) {
        try {
            final Track tt = !SP178_ENABLED || t == null ? null : t.head;
            sp178Target = tt;
            if (tt == null) return;
            final long gen = sp178Gen;
            final Detector.RetryMemo rm = retryForRun;
            final java.util.List<EpisodeFeatures> have = new java.util.ArrayList<>();
            synchronized (sp41eHeads) {
                for (java.util.List<EpisodeFeatures> l : sp41eHeads.values()) if (l != null) have.addAll(l);
            }
            sp178Submit(null, tt, gen, rm, "target");
            for (EpisodeFeatures f : have) if (f != null && f.head != null) sp178Submit(tt, f.head, gen, rm, f.id);
        } catch (RuntimeException | OutOfMemoryError ignored) {
            // the compare computes what it needs, as before
        }
    }

    /** SP-178, on the warm-up thread: one pair (t == null: r's own share). Only while the item is still
     * wanted and the heap has room for two compares (the loop's own and this one), checked before each tier. */
    private void sp178WarmPair(Track t, Track r, long gen, Detector.RetryMemo rm, String who) {
        try {
            if (rm == null || r == null || !sp178Wanted(SP178_ENABLED, gen, sp178Gen, t, sp178Target)) return;
            if (!HeapGate.fits(2L * HeapGate.DETECT_BYTES)) return;
            long t0 = System.nanoTime();
            Detector d = detectors.create(false);
            d.retryMemo = rm;
            int n = d.warmHashHead(t, r);
            if (sp178Wanted(SP178_ENABLED, gen, sp178Gen, t, sp178Target) && HeapGate.fits(2L * HeapGate.DETECT_BYTES))
                n += d.warmExactHead(t, r);
            if (n > 0) {
                SP178_ITEMS.addAndGet(n);
                safeLog("sp178 warm who=" + (who == null ? "-" : who) + " items=" + n + " ms=" + (System.nanoTime() - t0) / 1000000L);
            }
        } catch (RuntimeException | OutOfMemoryError ignored) {
            // the compare computes what it needs, as before
        }
    }

    /** SP-41e2: true when a paired head prefetch may run: opted in and heap for two reads. */
    private boolean canPairReads() {
        return refFetchConcurrency >= 2 && HeapGate.fits(2L * HeapGate.FETCH_BYTES);
    }

    /** SP-41e2: the partner index for a 2-at-a-time head pair starting at oi, or -1 (serial):
     * both sides uncached downloads of different episodes within the planner cap. */
    private int sp41e2Partner(List<OneAheadPlanner.FilePlan> ordered, int oi, int refsInHand, boolean fastDone) {
        // SP-67a2: held during the target+ref#1 overlap so it can never add a 3rd read.
        if (sp67a2OverlapActive) return -1;
        // SP-300: also held while beside-target ref #2 is still outstanding so sp41e2Prefetch
        // cannot add a 3rd read, fetch neighbour #3 before SP-67c S1, or orphan a pre thread.
        if (sp67a2Ref2Thread != null) return -1;
        if (!canPairReads() || fastDone) return -1;
        if (oi < 0 || oi >= ordered.size() || refsInHand + 2 > OneAheadPlanner.MAX_REFS) return -1;
        OneAheadPlanner.FilePlan first = ordered.get(oi);
        if (first == null || first.ref == null || isCached(first) || isFailedProxyRef(first.ref)) return -1;
        for (int j = oi + 1; j < ordered.size(); j++) {
            OneAheadPlanner.FilePlan cand = ordered.get(j);
            if (cand == null || cand.ref == null || isFailedProxyRef(cand.ref)) continue;
            if (isCached(cand)) continue; // a free cached read needs no prefetch
            if (cand.ref.episodeId != null && cand.ref.episodeId.equals(first.ref.episodeId)) continue;
            return j;
        }
        return -1;
    }

    /** SP-176: kill switch (the test runs the same job with it off: main's order). */
    static volatile boolean SP176_ENABLED = true;

    /** SP-176 (pure): the next neighbour's read may start beside the one still in flight when the switch is on,
     * that read is still running, SP-95's hold is off (the short first reads are grown or there are none) and
     * the next read is a full first window (a short first read keeps its own pairing). */
    static boolean sp176Allows(boolean enabled, boolean currentAlive, boolean prefetchHold, boolean nextIsPrefix) {
        return enabled && currentAlive && !prefetchHold && !nextIsPrefix;
    }

    /** SP-176: starts the next partner's first read while 'current' (this neighbour's own read, started
     * earlier as a partner) is still running. Same choice and guards as the pair: sp41e2Partner (heap for two
     * reads, the target overlap, the neighbour limit), sp77b2Partner (the early helper), SP-95's hold. Returns
     * the new read's thread (outOi[0] = its index) or null. Never throws. */
    private Thread sp176StartNext(Thread current, List<OneAheadPlanner.FilePlan> ordered, int oi,
                                  List<EpisodeFeatures> refs, boolean fastDone, boolean extended,
                                  double seasonMaxSec, ByteBudget dayBudget, List<ByteBudget> fileBudgets,
                                  int[] outOi) {
        try {
            if (!SP176_ENABLED || current == null || !current.isAlive() || sp54bCancelled()) return null;
            OneAheadPlanner.FilePlan cur = ordered.get(oi);
            if (cur == null || cur.ref == null) return null;
            double curFull = OneAheadPlanner.seasonFirstHeadSec(cur.ref.durationSec, seasonMaxSec);
            double curWin = !extended ? sp67cS1PrefixSecs(refs.size(), curFull) : curFull;
            boolean hold = !extended && (refs.size() + 1 >= SP67CS1_PREFIX_REFS)
                    && (sp67cS1IsPrefix(curWin, curFull)
                            || sp67cS1RefPrefixEdge(refs) < Double.POSITIVE_INFINITY / 2);
            int pj = sp77b2Partner(ordered, oi, sp41e2Partner(ordered, oi, refs.size(), fastDone));
            if (pj < 0) return null;
            OneAheadPlanner.FilePlan pr = ordered.get(pj);
            double pjFull = OneAheadPlanner.seasonFirstHeadSec(pr.ref.durationSec, seasonMaxSec);
            double pjWin = !extended ? sp67cS1PrefixSecs(refs.size() + 1, pjFull) : pjFull;
            if (!sp176Allows(true, current.isAlive(), hold, sp67cS1IsPrefix(pjWin, pjFull))) return null;
            Thread t = sp41e2Prefetch(pr, pjWin, newFileBudget(dayBudget, fileBudgets),
                    "sp176 next read starts beside the one in flight oi=" + oi + " next=" + pj, false);
            if (t != null) outOi[0] = pj;
            return t;
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** SP-41e2: starts the partner head fetch on a daemon thread (2-at-a-time): network and
     * decode only, stashed in the run map where the next iteration's obtain reuses it through
     * the normal consult (which still applies the real duration gate, so an ungated prefetch
     * of a refused release is simply unused). Bounded like a serial fetch (same guard and
     * budget); a prefetch left behind by an early exit simply finishes and is ignored.
     * The first release is the same one the serial obtain would read. */
    private Thread sp41e2Prefetch(OneAheadPlanner.FilePlan rp, double windowSec, ByteBudget budget) {
        return sp41e2Prefetch(rp, windowSec, budget, "sp41e2 parallel refs=2", false);
    }

    /** SP-77b2: same fetch with a caller-chosen start line (the early prefetch is sequential).
     * earlyHelper: the read was started by the beside-wait helper, which names the heads-phase
     * guard itself (B1) instead of reading the main thread's phase flag. */
    private Thread sp41e2Prefetch(OneAheadPlanner.FilePlan rp, double windowSec, ByteBudget budget,
                                  String startLine, boolean earlyHelper) {
        OneAheadSmallRef.Entry se = rp.ref == null ? null : smallRefs.get(rp.ref.episodeId);
        final OneAheadPlanner.FileRef cref;
        if (se == null) cref = rp.ref;
        else if (se.resolved != null) cref = se.resolved.ref;
        else cref = rp.ref;
        OneAheadPlanner.FilePlan base = new OneAheadPlanner.FilePlan(cref, rp.mode, rp.slices,
                rp.estimatedBytes, rp.estimatedRequests);
        // SP-67c S1: 120 s prefixes need an explicit [0,120) plan (seasonHeadPlan floors at firstHeadSec).
        final OneAheadPlanner.FilePlan cur = sp67cS1IsPrefix(windowSec, OneAheadPlanner.firstHeadSec(cref.durationSec))
                ? sp67cS1PrefixPlan(base, windowSec) : OneAheadPlanner.seasonHeadPlan(base, windowSec);
        final PlaybackGuard fg = earlyHelper ? sp77b2GuardFor(cur) : fetchGuardFor(cur);
        final long gen178 = sp178Gen; final Detector.RetryMemo rm178 = retryForRun; // SP-178: this run's
        Thread t = new Thread(() -> {
            EpisodeFeatures f = null;
            try {
                f = fetcher.fetch(cur, budget, fg);
            } catch (DemuxException | RuntimeException | OutOfMemoryError ignored) {
                // The next iteration's serial obtain retries through every release as before.
            }
            if (f == null || f.head == null) return;
            synchronized (sp41eHeads) {
                java.util.List<EpisodeFeatures> kept = sp41eHeads.get(sp41eHeadKey(cur.ref));
                if (kept == null) {
                    kept = new java.util.ArrayList<>(2);
                    sp41eHeads.put(sp41eHeadKey(cur.ref), kept);
                }
                if (kept.size() < 4) kept.add(f);
            }
            // SP-178: handed to the warm-up thread; THIS thread ends here (the read loop joins it)
            sp178Submit(sp178Target, f.head, gen178, rm178, f.id);
        }, "oneahead-ref-2");
        t.setPriority(Thread.MIN_PRIORITY);
        t.setDaemon(true);
        t.start();
        safeLog(startLine);
        return t;
    }

    /** SP-77b2: starts the beside-wait ref prefetch (only when the SP-31d wait blocks). Never throws. */
    private void sp77b2StartEarly(OneAheadPlanner.FileRef target,
                                 List<OneAheadPlanner.FileRef> candidates,
                                 OneAheadPlanner.Usage usage, String day, double fastSeasonMax) {
        OneAheadPlanner.Usage snap = new OneAheadPlanner.Usage();
        snap.showEpisodesToday = usage.showEpisodesToday;
        snap.bytesToday = usage.bytesToday;
        snap.targetAttemptedToday = usage.targetAttemptedToday;
        snap.targetAttemptsToday = usage.targetAttemptsToday;
        snap.targetFinishedToday = usage.targetFinishedToday;
        final Sp77b2Spent spent =
                new Sp77b2Spent(new ByteBudget(OneAheadPlanner.DAY_CAP, usage.bytesToday, null));
        final long myGen;
        synchronized (sp77b2Lock) {
            myGen = ++sp77b2Gen;
            sp77b2Spent = spent;
        }
        Thread t = new Thread(() -> sp77b2RunEarly(myGen, spent, target, candidates, snap, day, fastSeasonMax),
                "oneahead-refs-early");
        t.setPriority(Thread.MIN_PRIORITY);
        t.setDaemon(true);
        sp77b2Thread = t;
        t.start();
    }

    /** SP-77b2 driver: plan when the list is ready, then prefetch heads in order. Never throws. */
    private void sp77b2RunEarly(long myGen, Sp77b2Spent spent, OneAheadPlanner.FileRef target,
                                List<OneAheadPlanner.FileRef> candidates, OneAheadPlanner.Usage usage,
                                String day, double fastSeasonMax) {
        try {
            double seasonMax = !Double.isNaN(fastSeasonMax) ? fastSeasonMax
                    : seasonStoredMaxEndOrErr(target, target.language == null ? "" : target.language);
            double seasonMaxWin = seasonMax == -2.0 ? -1 : seasonMax;
            List<OneAheadPlanner.FileRef> initial =
                    OneAheadTrigger.awaitMinRefs(candidates, OneAheadPlanner.MIN_REFS);
            if (sp77b2Stale(myGen)) return;
            OneAheadPlanner.Outcome planned = planner.plan(target, initial, usage);
            sp77b2ListMs = System.currentTimeMillis();
            if (sp77b2Stale(myGen)) return;
            if (!planned.ok()) {
                // Seen on the TV log when the helper had nothing to do (the loops read as before).
                safeLog("sp77b2 early none why=" + (planned.refusal == null ? "plan-null" : planned.refusal.name()));
                return;
            }
            // Stored-first order like the loops. S3: one copy per neighbour, the copy the
            // direct loop keeps (its smallest-rate pick); the stand-in loop reads every
            // planned copy, so that copy is used on both paths and no read is wasted.
            String pinnedEp = pinnedBefore(planned.plan, target.episodeId);
            List<OneAheadPlanner.FilePlan> ordered = sp77b2OnePerEpisode(
                    storedFirst(planned.plan.refs, pinnedEp, target.episodeId), target);
            for (int i = 0; i < ordered.size() && i < OneAheadPlanner.MAX_REFS; i++) {
                if (sp77b2Takeover || sp77b2Stale(myGen)) break;
                OneAheadPlanner.FilePlan rp = ordered.get(i);
                if (rp == null || rp.ref == null || isCached(rp) || isFailedProxyRef(rp.ref)) continue;
                String key = sp77b2Key(rp);
                if (key == null || sp77b2Stashed(key)) continue; // the run already holds this opening
                // Full first window: exact for the proxy path, covering for the direct
                // prefix path via the existing headLengthOk rule.
                double window = OneAheadPlanner.seasonFirstHeadSec(rp.ref.durationSec, seasonMaxWin);
                // S4: room for two reads, as for a pair (this read runs beside the stand-in
                // probe or the stand-in head read). No room: the loops read as before.
                if (!HeapGate.fits(2L * HeapGate.FETCH_BYTES)) break;
                Thread t;
                long startMs;
                synchronized (sp77b2Lock) {
                    if (sp77b2Takeover || myGen != sp77b2Gen) break;
                    t = sp41e2Prefetch(rp, window, newFileBudget(spent.day, spent.files),
                            "sp77b2 early ref", true);
                    startMs = System.currentTimeMillis();
                    if (sp77b2FirstMs < 0) sp77b2FirstMs = startMs;
                    sp77b2Flying = key;
                    sp77b2FlyingThread = t;
                }
                // The fetch is bounded like any serial read (guard, budget, rate abort): it
                // is waited out even when this thread is interrupted, then nothing more starts.
                boolean interrupted = false;
                for (;;) {
                    try { t.join(); break; } catch (InterruptedException ie) { interrupted = true; }
                }
                boolean kept = sp77b2Stashed(key); // S2: a failed read holds nothing
                boolean current;
                synchronized (sp77b2Lock) {
                    current = myGen == sp77b2Gen;
                    if (current) {
                        if (key.equals(sp77b2Flying)) { sp77b2Flying = null; sp77b2FlyingThread = null; }
                        if (kept) sp77b2Kept++;
                    }
                }
                if (current) {
                    safeLog("sp77b2 early done ep=" + rp.ref.episodeId + " kept=" + (kept ? 1 : 0)
                            + " ms=" + (System.currentTimeMillis() - startMs));
                }
                if (interrupted) { Thread.currentThread().interrupt(); break; }
            }
        } catch (RuntimeException ignored) {
            // The loops read every neighbour as before.
        } finally {
            sp77b2MergeBytes(spent, day);
        }
    }

    /** SP-77b2: stop when cancelled or superseded (never throws). */
    private boolean sp77b2Stale(long myGen) {
        try {
            if (cancelSeen || guard.isCancelled()) return true;
        } catch (RuntimeException ignored) { return true; }
        synchronized (sp77b2Lock) { return myGen != sp77b2Gen; }
    }

    /** SP-77b2: adds what this helper spent since its last merge to the day total
     * (thread-safe; each byte merged once, also for a helper that outlived its run). */
    private void sp77b2MergeBytes(Sp77b2Spent spent, String day) {
        if (spent == null) return;
        synchronized (sp77b2Lock) {
            long d = used(spent.files) - spent.logged;
            if (d > 0) { attempts.addBytes(day, d); spent.logged += d; }
        }
    }

    /**
     * SP-77b2: after the SP-31d wait, merge what the helper spent while idle (so
     * tryProxy and the main path plan on fresh bytes) and log one line per job, both
     * timings relative to the reference-list-ready moment (-1 when it never came).
     * The target/stand-in head below still waits for the decision exactly as today.
     */
    private void sp77b2AfterWait(String day, OneAheadPlanner.Usage usage) {
        if (sp77b2Thread == null) return;
        long decisionMs = System.currentTimeMillis();
        Sp77b2Spent spent;
        synchronized (sp77b2Lock) { spent = sp77b2Spent; }
        sp77b2MergeBytes(spent, day);
        usage.bytesToday = attempts.bytesToday(day);
        long list = sp77b2ListMs, first = sp77b2FirstMs;
        lastSp77b2Line = "sp77b2 refs-start ms_after_list=" + (list < 0 || first < 0 ? -1 : first - list)
                + " standin_decision_ms=" + (list < 0 ? -1 : decisionMs - list);
        safeLog(lastSp77b2Line);
    }

    /**
     * SP-77b2 B1: the guard of a neighbour head read of a playing job, named without the
     * main thread's phase flag. A helper read starts during the stand-in wait, before any
     * heads phase, so fetchGuardFor would hand it the job guard: that one holds every read
     * for the first seconds of playback and yields to the viewer, while every other
     * neighbour read of a playing job runs under the intro guard.
     */
    private PlaybackGuard sp77b2GuardFor(OneAheadPlanner.FilePlan fp) {
        PlaybackGuard fast = fastGuard;
        if (fast != null) return fast;
        PlaybackGuard intro = introGuard;
        if (playingEpisode && intro != null && fp != null && fp.mode == OneAheadPlanner.Mode.HEAD) return intro;
        return guard;
    }

    /** SP-77b2: stash key of the copy a head read of this plan entry fetches (small-copy
     * resolved exactly as sp41e2Prefetch, the overlap and obtain resolve it), or null. */
    private String sp77b2Key(OneAheadPlanner.FilePlan rp) {
        if (rp == null || rp.ref == null) return null;
        OneAheadSmallRef.Entry se = rp.ref.episodeId == null ? null : smallRefs.get(rp.ref.episodeId);
        return sp41eHeadKey(se != null && se.resolved != null ? se.resolved.ref : rp.ref);
    }

    /** SP-77b2 S2: true when the run's stash holds an opening under this key. */
    private boolean sp77b2Stashed(String key) {
        if (key == null) return false;
        synchronized (sp41eHeads) {
            java.util.List<EpisodeFeatures> q = sp41eHeads.get(key);
            return q != null && !q.isEmpty();
        }
    }

    /** SP-77b2, lock held: the key the helper's fetch is still reading, or null (a fetch
     * that has ended is not in flight, whether or not the helper has booked it yet). */
    private String sp77b2FlyingLocked() {
        Thread t = sp77b2FlyingThread;
        return sp77b2Flying != null && t != null && t.isAlive() ? sp77b2Flying : null;
    }

    /**
     * SP-77b2 S3: one copy per neighbour for the helper. Where the plan holds several
     * copies of an episode it keeps the copy the direct loop keeps (the smallest-rate
     * pick); episodes stay in their order, entries without an episode id follow, nothing
     * is logged.
     */
    private List<OneAheadPlanner.FilePlan> sp77b2OnePerEpisode(List<OneAheadPlanner.FilePlan> ordered,
                                                             OneAheadPlanner.FileRef target) {
        if (ordered == null || ordered.size() <= 1) return ordered;
        java.util.LinkedHashMap<String, List<OneAheadPlanner.FilePlan>> byEp = new java.util.LinkedHashMap<>();
        List<OneAheadPlanner.FilePlan> noEp = new ArrayList<>();
        for (OneAheadPlanner.FilePlan p : ordered) {
            String ep = p == null || p.ref == null || p.ref.episodeId == null || p.ref.episodeId.isEmpty()
                    ? null : p.ref.episodeId;
            if (ep == null) { noEp.add(p); continue; }
            List<OneAheadPlanner.FilePlan> g = byEp.get(ep);
            if (g == null) { g = new ArrayList<>(); byEp.put(ep, g); }
            g.add(p);
        }
        List<OneAheadPlanner.FilePlan> out = new ArrayList<>();
        for (List<OneAheadPlanner.FilePlan> g : byEp.values()) {
            OneAheadPlanner.FilePlan pick = g.size() == 1 ? g.get(0) : sp67cS1PickSmallest(g, target);
            out.add(pick != null ? pick : g.get(0));
        }
        out.addAll(noEp);
        return out;
    }

    /**
     * SP-77b2: from here the helper starts no further read: a heads loop adopts what
     * flies ("loop"), the beside-target overlap takes the second read ("overlap"), or the
     * run ends ("end", B3). One log line per run, at the first of them.
     */
    private void sp77b2Stop(String at) {
        if (sp77b2Thread == null) return;
        synchronized (sp77b2Lock) { sp77b2StopLocked(at); }
    }

    private void sp77b2StopLocked(String at) {
        sp77b2Takeover = true;
        if (sp77b2StopLogged) return;
        sp77b2StopLogged = true;
        long list = sp77b2ListMs;
        lastSp77b2Takeover = "sp77b2 takeover at=" + at + " held=" + sp77b2Kept
                + " flying=" + (sp77b2FlyingLocked() != null ? 1 : 0)
                + " ms_after_list=" + (list < 0 ? -1 : System.currentTimeMillis() - list);
        safeLog(lastSp77b2Takeover);
    }

    /**
     * SP-77b2 B2: may the beside-target overlap start neighbour 1? One decision under the
     * helper's lock, which also covers the helper's own start. A helper read in flight
     * holds the second read already (the heads loop adopts it), and a helper read that
     * ended a moment ago left this opening in the stash: no overlap either way. Otherwise
     * the helper starts nothing more and the overlap starts as before. So neighbour 1 is
     * never read twice at once and a third read never starts.
     */
    private boolean sp77b2OverlapMayStart(OneAheadPlanner.FilePlan probe, double needEnd) {
        if (sp77b2Thread == null) return true;
        synchronized (sp77b2Lock) {
            if (sp77b2FlyingLocked() != null) return false;
            if (sp67a2StashCovers(probe, needEnd)) return false;
            sp77b2StopLocked("overlap");
            return true;
        }
    }

    /**
     * SP-77b2 S1: waits for the helper's fetch of this head when that is what it flies
     * (the obtain that follows reuses its stash; a failed fetch stashed nothing: serial
     * retry). Called after the partner start, so the partner reads beside it. True when
     * the wait was interrupted (the run cancels).
     */
    private boolean sp77b2JoinFlying(OneAheadPlanner.FilePlan rp) {
        if (sp77b2Thread == null) return false;
        String key = sp77b2Key(rp);
        Thread t;
        synchronized (sp77b2Lock) {
            t = key != null && key.equals(sp77b2Flying) ? sp77b2FlyingThread : null;
        }
        if (t == null) return false;
        try {
            t.join();
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            return true;
        }
        return false;
    }

    /**
     * SP-77b2 S5: the pair partner given what the helper did. While the helper flies
     * another neighbour than this one, its read is the second read already: no partner,
     * so a third read never starts. Otherwise the first candidate from pj on that the
     * helper neither flies nor already stashed (those cost nothing at their own index),
     * under sp41e2Partner's own rules.
     */
    private int sp77b2Partner(List<OneAheadPlanner.FilePlan> ordered, int oi, int pj) {
        if (pj < 0 || sp77b2Thread == null) return pj;
        final String flying;
        synchronized (sp77b2Lock) { flying = sp77b2FlyingLocked(); }
        OneAheadPlanner.FilePlan first = ordered.get(oi);
        if (flying != null && !flying.equals(sp77b2Key(first))) return -1;
        for (int j = pj; j < ordered.size(); j++) {
            OneAheadPlanner.FilePlan cand = ordered.get(j);
            if (cand == null || cand.ref == null || isFailedProxyRef(cand.ref)) continue;
            if (isCached(cand)) continue; // a free cached read needs no prefetch
            if (cand.ref.episodeId != null && first != null && first.ref != null
                    && cand.ref.episodeId.equals(first.ref.episodeId)) continue;
            String k = sp77b2Key(cand);
            if (k != null && (k.equals(flying) || sp77b2Stashed(k))) continue;
            return j;
        }
        return -1;
    }

    /**
     * SP-67a2: ordered ref #1 (index 0) when it is an uncached download worth reading
     * beside the target head, or -1 to stay serial (cached, failed-proxy, fast-done,
     * or no heap for two reads). Pure apart from the heap check.
     */
    private int sp67a2FirstRef(List<OneAheadPlanner.FilePlan> ordered, boolean fastDone) {
        if (fastDone || ordered == null || ordered.isEmpty()) return -1;
        if (!HeapGate.fits(2L * HeapGate.FETCH_BYTES)) return -1;
        OneAheadPlanner.FilePlan first = ordered.get(0);
        if (first == null || first.ref == null || isCached(first) || isFailedProxyRef(first.ref)) return -1;
        return 0;
    }

    /** SP-67a2: ref #1's head plan for the overlap window (small-copy resolved, like obtain). */
    private OneAheadPlanner.FilePlan sp67a2Ref1Plan(OneAheadPlanner.FilePlan rp, double windowSec) {
        OneAheadSmallRef.Entry se = rp.ref == null ? null : smallRefs.get(rp.ref.episodeId);
        final OneAheadPlanner.FileRef cref;
        if (se == null) cref = rp.ref;
        else if (se.resolved != null) cref = se.resolved.ref;
        else cref = rp.ref;
        OneAheadPlanner.FilePlan base = new OneAheadPlanner.FilePlan(cref, rp.mode, rp.slices,
                rp.estimatedBytes, rp.estimatedRequests);
        // SP-67c S1: 120 s prefixes need an explicit [0,120) plan (seasonHeadPlan floors at firstHeadSec).
        if (sp67cS1IsPrefix(windowSec, OneAheadPlanner.firstHeadSec(cref.durationSec)))
            return sp67cS1PrefixPlan(base, windowSec);
        return OneAheadPlanner.seasonHeadPlan(base, windowSec);
    }

    /**
     * SP-67a2 fix B: true when the overlap's failure may be retried once serially: a gate
     * refusal (backoff/budget/fetch-null), a small-copy refusal with another release to try,
     * or a cancel. Any other fetch/demux failure must NOT re-fetch the same dead link.
     */
    private static boolean sp67a2FailureRetryable(String failure) {
        if (failure == null) return true; // unknown: keep today's retry
        if (failure.startsWith("CANCELLED") || failure.startsWith("cancelled")) return true;
        if (failure.startsWith("RATE_LIMITED") || failure.startsWith("BUDGET")) return true;
        if (failure.equals("fetch-null")) return true;
        return OneAheadSmallRef.retryable(failure);
    }

    /**
     * SP-67a2 fix D2: cancels (single-atomic generation seen by the fetch guard) and
     * joins any live ref-1 thread, then clears it. Never throws. The runner's
     * interrupt flag is read first; the overlap is always cancelled + interrupted
     * (it is obsolete on every caller path), joined with a bounded wait, then the
     * runner flag is restored (marking the run cancelled).
     */
    private void sp67a2CancelAndJoin() {
        sp67a2CancelGen = sp67a2Gen;
        java.util.concurrent.atomic.AtomicBoolean c2Early = sp67a2Ref2Cancel;
        if (c2Early != null) c2Early.set(true);
        Thread t2Early = sp67a2Ref2Thread;
        if (t2Early != null && t2Early.isAlive()) t2Early.interrupt();
        boolean interrupted = Thread.interrupted();
        Thread t = sp67a2RefThread;
        sp67a2RefThread = null;
        sp67a2OverlapActive = false;
        if (t != null && t.isAlive()) {
            t.interrupt();
            try {
                t.join(SP67A2_JOIN_MS);
            } catch (InterruptedException ie) {
                interrupted = true;
                t.interrupt();
                try {
                    t.join(SP67A2_JOIN_MS);
                } catch (InterruptedException ie2) {
                    interrupted = true;
                }
            }
            if (t.isAlive()) {
                t.interrupt();
                if (Thread.interrupted()) interrupted = true;
                try { t.join(SP67A2_JOIN_MS); } catch (InterruptedException ie3) { interrupted = true; }
            }
        }
        sp67a2CancelRef2IfAlive();
        if (interrupted) {
            Thread.currentThread().interrupt();
            cancelSeen = true;
        }
    }

    /** SP-301: idempotently acquires/releases the 3-way Wave-1 decode slot bump (2 -> 3). */
    private void sp301AcquireWaveSlot() {
        if (!sp301WaveSlotHeld) {
            sp301WaveSlotHeld = true;
            Sp67a2.sp301EnterThreeWayWave();
        }
    }

    private void sp301ReleaseWaveSlot() {
        if (sp301WaveSlotHeld) {
            sp301WaveSlotHeld = false;
            Sp67a2.sp301ExitThreeWayWave();
        }
    }

    /** SP-300: cancels and bounded-joins an outstanding beside-target ref #2 thread without affecting ref #1. */
    private void sp67a2CancelRef2IfAlive() {
        sp301ReleaseWaveSlot();
        java.util.concurrent.atomic.AtomicBoolean c2 = sp67a2Ref2Cancel;
        if (c2 != null) c2.set(true);
        Thread t2 = sp67a2Ref2Thread;
        sp67a2Ref2Thread = null;
        sp67a2Ref2Key = null;
        sp67a2Ref2Cancel = null;
        if (t2 == null || !t2.isAlive()) return;
        boolean interrupted = Thread.interrupted();
        t2.interrupt();
        try {
            t2.join(SP67A2_JOIN_MS);
        } catch (InterruptedException ie) {
            interrupted = true;
            t2.interrupt();
            try { t2.join(SP67A2_JOIN_MS); } catch (InterruptedException ie2) { interrupted = true; }
        }
        if (t2.isAlive()) {
            t2.interrupt();
            if (Thread.interrupted()) interrupted = true;
            try { t2.join(SP67A2_JOIN_MS); } catch (InterruptedException ie3) { interrupted = true; }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
            cancelSeen = true;
        }
    }

    /** SP-300: pure selection of the second distinct uncached neighbour for 3-way Wave-1 overlap. */
    int sp300SecondRef(List<OneAheadPlanner.FilePlan> ordered, int first, boolean fastDone, boolean heapFits) {
        if (fastDone || !heapFits || ordered == null || first < 0 || first >= ordered.size()) return -1;
        OneAheadPlanner.FilePlan fp0 = ordered.get(first);
        String ep0 = fp0 != null && fp0.ref != null ? fp0.ref.episodeId : null;
        for (int j = first + 1; j < ordered.size(); j++) {
            OneAheadPlanner.FilePlan cand = ordered.get(j);
            if (cand == null || cand.ref == null || isFailedProxyRef(cand.ref) || isCached(cand)) continue;
            if (ep0 != null && ep0.equals(cand.ref.episodeId)) continue;
            return j;
        }
        return -1;
    }

    /** SP-300: starts ordered ref #2's head fetch beside target + ref #1 on the 6-wide read lane. */
    private void sp67a2StartRef2(OneAheadPlanner.FilePlan rp, double windowSec, ByteBudget budget,
                                 final long myGen) {
        final OneAheadPlanner.FilePlan cur = sp67a2Ref1Plan(rp, windowSec);
        final PlaybackGuard base = fetchGuardFor(cur);
        final java.util.concurrent.atomic.AtomicBoolean myCancel = new java.util.concurrent.atomic.AtomicBoolean(false);
        sp67a2Ref2StartMs = System.currentTimeMillis();
        sp67a2Ref2Key = sp41eHeadKey(cur.ref);
        sp67a2Ref2Cancel = myCancel;
        final PlaybackGuard fg = new PlaybackGuard() {
            @Override public boolean shouldPause() {
                try { return base != null && base.shouldPause(); } catch (RuntimeException e) { return false; }
            }
            @Override public boolean isCancelled() {
                if (myCancel.get() || sp67a2CancelGen >= myGen) return true;
                try { return base != null && base.isCancelled(); } catch (RuntimeException e) { return false; }
            }
        };
        final Sp307MidProbe myProbe = sp307ActiveProbe;
        Thread t = new Thread(() -> {
            try {
                EpisodeFeatures f = null;
                try {
                    f = fetcher.fetch(cur, budget, fg);
                } catch (DemuxException e) {
                    if (e.kind == DemuxException.Kind.CANCELLED && !myCancel.get() && sp67a2CancelGen < myGen) cancelSeen = true;
                    return;
                } catch (RuntimeException | OutOfMemoryError e) {
                    return;
                }
                if (myCancel.get() || sp67a2CancelGen >= myGen || f == null || f.head == null) return;
                synchronized (sp41eHeads) {
                    java.util.List<EpisodeFeatures> kept = sp41eHeads.get(sp41eHeadKey(cur.ref));
                    if (kept == null) {
                        kept = new java.util.ArrayList<>(2);
                        sp41eHeads.put(sp41eHeadKey(cur.ref), kept);
                    }
                    if (kept.size() < 4) kept.add(f);
                }
            } finally {
                if (myProbe != null) myProbe.markRefDone(2);
            }
        }, "oneahead-ref-2");
        t.setPriority(Thread.MIN_PRIORITY);
        t.setDaemon(true);
        sp67a2Ref2Thread = t;
        sp301AcquireWaveSlot();
        try {
            t.start();
        } catch (RuntimeException | Error e) {
            sp67a2Ref2Thread = null;
            sp67a2Ref2Key = null;
            sp67a2Ref2Cancel = null;
            sp301ReleaseWaveSlot();
            if (myProbe != null) myProbe.markRefDone(2);
            throw e;
        }
        safeLog("sp300 overlap-ref2 start ep=" + rp.ref.episodeId);
    }

    /** SP-300: joins beside-target ref #2 when the loop reaches sp67a2Ref2Key; true when interrupted (run cancels). */
    private boolean sp67a2JoinHead2(List<ByteBudget> fileBudgets) {
        Thread jt = sp67a2Ref2Thread;
        java.util.concurrent.atomic.AtomicBoolean c2 = sp67a2Ref2Cancel;
        if (jt == null) {
            sp67a2Ref2Key = null;
            sp67a2Ref2Cancel = null;
            sp301ReleaseWaveSlot();
            return false;
        }
        boolean interrupted = Thread.interrupted();
        if (!interrupted) {
            try {
                jt.join(SP67A2_JOIN_MS);
            } catch (InterruptedException ie) {
                interrupted = true;
            }
        }
        if (jt.isAlive()) {
            if (c2 != null) c2.set(true);
            jt.interrupt();
            boolean reInterrupted = Thread.interrupted();
            try {
                jt.join(SP67A2_JOIN_MS);
            } catch (InterruptedException ie2) {
                reInterrupted = true;
            } finally {
                if (reInterrupted) interrupted = true;
            }
        }
        sp67a2Ref2Thread = null;
        sp67a2Ref2Key = null;
        sp67a2Ref2Cancel = null;
        sp301ReleaseWaveSlot();
        if (interrupted) {
            Thread.currentThread().interrupt();
            return true;
        }
        safeLog("sp300 overlap-ref2 join ms=" + Math.max(0L, System.currentTimeMillis() - sp67a2Ref2StartMs));
        logBytes(clock.today(), fileBudgets);
        return false;
    }

    /**
     * SP-67a2: starts ordered ref #1's head fetch on a daemon thread beside the playing
     * target head read. Same stash as sp41e2Prefetch (the heads loop's obtain reuses it
     * through the normal consult), same guard and budget, bounded like a serial fetch.
     * A failure records the ref key + kind per run (fix B): at oi==0 the loop reuses a
     * non-retryable failure with no 2nd request and retries only a gate refusal/cancel once.
     * Holds sp41e2Prefetch via {@link #sp67a2OverlapActive}; logs the overlap start.
     */
    private void sp67a2StartRef1(OneAheadPlanner.FilePlan rp, double windowSec, ByteBudget budget) {
        final OneAheadPlanner.FilePlan cur = sp67a2Ref1Plan(rp, windowSec);
        final String failKey = sp41eHeadKey(cur.ref);
        final PlaybackGuard base = fetchGuardFor(cur);
        sp67a2FailedKey = null;
        sp67a2FailedFailure = null;
        sp67a2OverlapActive = true;
        sp67a2StartMs = System.currentTimeMillis();
        final long myGen = ++sp67a2Gen;
        final PlaybackGuard fg = new PlaybackGuard() {
            @Override public boolean shouldPause() {
                try { return base != null && base.shouldPause(); } catch (RuntimeException e) { return false; }
            }
            @Override public boolean isCancelled() {
                if (sp67a2CancelGen >= myGen) return true;
                try { return base != null && base.isCancelled(); } catch (RuntimeException e) { return false; }
            }
        };
        final Sp307MidProbe myProbe = sp307ActiveProbe;
        Thread t = new Thread(() -> {
            try {
                EpisodeFeatures f = null;
                String failure = null;
                try {
                    f = fetcher.fetch(cur, budget, fg);
                    if (f == null || f.head == null) failure = "fetch-null";
                } catch (DemuxException e) {
                    // SP-67a2 fix D: an overlap-cancelled ref-1 (its generation was cancelled
                    // above) must never set the run-wide flag; only a real playback/guard
                    // cancel does, so a proxy-to-direct fallback survives the overlap cancel.
                    if (e.kind == DemuxException.Kind.CANCELLED && sp67a2CancelGen < myGen) cancelSeen = true;
                    String detail = e.getMessage() == null ? "" : e.getMessage().replace('\n', ' ').replace('\r', ' ');
                    if (detail.length() > 80) detail = detail.substring(0, 80);
                    failure = (e.kind == null ? "DemuxException" : e.kind.name()) + ":" + detail;
                } catch (RuntimeException | OutOfMemoryError e) {
                    failure = e.getClass().getSimpleName();
                }
                // SP-79: a cancelled (older) generation never writes run state, success or failure.
                if (sp67a2CancelGen >= myGen) return;
                if (failure != null || f == null || f.head == null) {
                    sp67a2FailedKey = failKey;
                    sp67a2FailedFailure = failure != null ? failure : "fetch-null";
                    return;
                }
                synchronized (sp41eHeads) {
                    java.util.List<EpisodeFeatures> kept = sp41eHeads.get(sp41eHeadKey(cur.ref));
                    if (kept == null) {
                        kept = new java.util.ArrayList<>(2);
                        sp41eHeads.put(sp41eHeadKey(cur.ref), kept);
                    }
                    if (kept.size() < 4) kept.add(f);
                }
            } finally {
                if (myProbe != null) myProbe.markRefDone(1);
            }
        }, "oneahead-ref-1");
        t.setPriority(Thread.MIN_PRIORITY);
        t.setDaemon(true);
        sp67a2RefThread = t;
        try {
            t.start();
        } catch (RuntimeException | Error e) {
            sp67a2RefThread = null;
            if (myProbe != null) myProbe.markRefDone(1);
            throw e;
        }
        Sp67a2.logOverlap("start", Math.max(0L, sp67a2StartMs - runStartMs));
    }

    /**
     * SP-67a2: true when the run already holds a covering head for this plan (same
     * consult as {@link #obtain}: identity, language and window coverage), so the
     * beside-target start would only re-read the same bytes — e.g. the proxy pass
     * already stashed ref #1 and the main pass must reuse it ("reused by the second
     * pass", never re-read). Checked on the calling thread before starting.
     */
    private boolean sp67a2StashCovers(OneAheadPlanner.FilePlan cur, double needEnd) {
        String want = wantFor(cur.ref);
        double from = cur.slices != null && !cur.slices.isEmpty() ? cur.slices.get(0)[0] : 0;
        synchronized (sp41eHeads) {
            java.util.List<EpisodeFeatures> q = sp41eHeads.get(sp41eHeadKey(cur.ref));
            if (q == null) return false;
            for (EpisodeFeatures kept : q) {
                if (kept == null || kept.head == null) continue;
                if (!(kept.duration > 0)) continue;
                if (kept.fileSize != cur.ref.fileSize
                        || (cur.ref.headHash != 0 && kept.headHash != cur.ref.headHash)
                        || !cachedLangOk(kept, want, cur.ref)) continue;
                if (Math.abs(kept.head.offset - from) <= 0.5 && kept.head.end() >= needEnd - 5.0) return true;
            }
        }
        return false;
    }

    /**
     * SP-67a2: begins the beside-target overlap for a playing-episode job: orders the
     * planned refs and starts ref #1 beside the target head read below. No-op unless
     * playing (next-episode jobs keep today's serial order). Call before the target
     * head read; the heads loop joins it at oi==0.
     */
    private volatile Sp307MidProbe sp307ActiveProbe;

    private void sp307SetFetcherProbe(Sp307MidProbe probe) {
        sp307ActiveProbe = probe;
        if (fetcher instanceof MidProbeAware) ((MidProbeAware) fetcher).setMidProbe(probe);
    }

    private void sp307RunProxyCheck(Sp307MidProbe mp, OneAheadPlanner.FileRef target, String pinnedEp,
                                    double listedDurSec, List<ByteBudget> fileBudgets, ByteBudget dayBudget,
                                    String day, OneAheadProxy.Lock[] earlyLock, double[] earlyNom,
                                    Detector.Segment[] proxyEarly) {
        if (mp == null || cancelSeen || guard.isCancelled() || sp54bCancelled()
                || fastEarlyDelivered || earlyStoredThisRun || proxyEarly[0] != null) return;
        long t0 = System.currentTimeMillis();
        EpisodeFeatures[] tri = mp.buildTriplet();
        EpisodeFeatures midT = tri[0], midR1 = tri[1], midR2 = tri[2];
        if (midT == null || midT.head == null || midR1 == null || midR1.head == null || midR2 == null || midR2.head == null) return;
        double tDur = target.durationSec > 0 ? target.durationSec : midT.duration;
        boolean cappedUnmeasured = OneAheadProxy.isCappedGap(listedDurSec, target.durationSec) && !(midT.duration > 0);
        if (cappedUnmeasured || (midT.duration > 0 && target.durationSec > 0
                && Math.abs(midT.duration - target.durationSec) > OneAheadProxy.DURATION_GATE_S
                && !sp50Capped(listedDurSec, midT.duration, target.durationSec))) {
            safeLog("sp307 mid-probe intro=none mid_s=" + Math.round(mp.midSec)
                    + " ms=" + (System.currentTimeMillis() - t0) + " action=dur-gate");
            return;
        }
        double anchor = OneAheadGate.refAnchorDurationSec(planRuntimeSec, tDur);
        if (OneAheadSmallRef.sp66NotEpisode(midR1.duration, anchor)
                || OneAheadSmallRef.sp66NotEpisode(midR2.duration, anchor)) {
            safeLog("sp307 mid-probe intro=none mid_s=" + Math.round(mp.midSec)
                    + " ms=" + (System.currentTimeMillis() - t0) + " action=sp66-drop");
            return;
        }
        List<EpisodeFeatures> midRefs = java.util.Arrays.asList(midR1, midR2);
        if (!pinnedInHand(midRefs, pinnedEp)) {
            safeLog("sp307 mid-probe intro=none mid_s=" + Math.round(mp.midSec)
                    + " ms=" + (System.currentTimeMillis() - t0) + " action=pin-miss");
            return;
        }
        Detector.Result res = headsDetect(midT, midRefs, new Detector.PairMemo());
        if (cancelSeen || guard.isCancelled() || sp54bCancelled()) return;
        Detector.Segment intro = introOf(res);
        if (intro == null) {
            safeLog("sp307 mid-probe intro=none mid_s=" + Math.round(mp.midSec)
                    + " ms=" + (System.currentTimeMillis() - t0) + " action=no-match");
            return;
        }
        String span = String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
        if (sp67cS1TouchesEdge(intro, mp.midSec)) {
            safeLog("sp307 mid-probe intro=" + span + " mid_s=" + Math.round(mp.midSec)
                    + " ms=" + (System.currentTimeMillis() - t0) + " action=touches-end");
            return;
        }
        if (!tightIntro(intro)) {
            safeLog("sp307 mid-probe intro=" + span + " mid_s=" + Math.round(mp.midSec)
                    + " ms=" + (System.currentTimeMillis() - t0) + " action=loose");
            return;
        }
        boolean pub = publishProxyEarly(target, midT, intro, tDur, 2, t0, false,
                fileBudgets, dayBudget, day, earlyLock, earlyNom, proxyEarly, listedDurSec);
        if (pub) mp.recordPublished(intro);
        safeLog("sp307 mid-probe intro=" + span + " mid_s=" + Math.round(mp.midSec)
                + " ms=" + (System.currentTimeMillis() - t0) + " action=" + (pub ? "publish" : "proxy-map"));
    }

    private void sp307RunDirectCheck(Sp307MidProbe mp, OneAheadPlanner.FileRef target, String pinnedEp) {
        if (mp == null || cancelSeen || guard.isCancelled() || sp54bCancelled()
                || fastEarlyDelivered || earlyStoredThisRun) return;
        long t0 = System.currentTimeMillis();
        EpisodeFeatures[] tri = mp.buildTriplet();
        EpisodeFeatures midT = tri[0], midR1 = tri[1], midR2 = tri[2];
        if (midT == null || midT.head == null || midR1 == null || midR1.head == null || midR2 == null || midR2.head == null) return;
        double tDur = target.durationSec > 0 ? target.durationSec : midT.duration;
        double anchor = OneAheadGate.refAnchorDurationSec(planRuntimeSec, tDur);
        if (OneAheadSmallRef.sp66NotEpisode(midR1.duration, anchor)
                || OneAheadSmallRef.sp66NotEpisode(midR2.duration, anchor)) {
            safeLog("sp307 mid-probe intro=none mid_s=" + Math.round(mp.midSec)
                    + " ms=" + (System.currentTimeMillis() - t0) + " action=sp66-drop");
            return;
        }
        List<EpisodeFeatures> midRefs = java.util.Arrays.asList(midR1, midR2);
        if (!pinnedInHand(midRefs, pinnedEp)) {
            safeLog("sp307 mid-probe intro=none mid_s=" + Math.round(mp.midSec)
                    + " ms=" + (System.currentTimeMillis() - t0) + " action=pin-miss");
            return;
        }
        Detector.Result res = headsDetect(midT, midRefs, new Detector.PairMemo());
        if (cancelSeen || guard.isCancelled() || sp54bCancelled()) return;
        Detector.Segment intro = introOf(res);
        if (intro == null) {
            safeLog("sp307 mid-probe intro=none mid_s=" + Math.round(mp.midSec)
                    + " ms=" + (System.currentTimeMillis() - t0) + " action=no-match");
            return;
        }
        String span = String.format(java.util.Locale.US, "%.1f-%.1f", intro.start, intro.end);
        if (sp67cS1TouchesEdge(intro, mp.midSec)) {
            safeLog("sp307 mid-probe intro=" + span + " mid_s=" + Math.round(mp.midSec)
                    + " ms=" + (System.currentTimeMillis() - t0) + " action=touches-end");
            return;
        }
        if (!tightIntro(intro)) {
            safeLog("sp307 mid-probe intro=" + span + " mid_s=" + Math.round(mp.midSec)
                    + " ms=" + (System.currentTimeMillis() - t0) + " action=loose");
            return;
        }
        storeEarlyIntro(target, midT, intro);
        if (lastEarlyStored) {
            mp.recordPublished(intro);
            lastEarlyPublishLog = detectEarlyLine(intro, System.currentTimeMillis() - t0, 2, false);
            safeLog(lastEarlyPublishLog);
            if (earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
        }
        safeLog("sp307 mid-probe intro=" + span + " mid_s=" + Math.round(mp.midSec)
                + " ms=" + (System.currentTimeMillis() - t0) + " action=" + (lastEarlyStored ? "publish" : "store-fail"));
    }

    private void sp67a2BeginTargetOverlap(OneAheadPlanner.Plan plan, OneAheadPlanner.FileRef targetHeadRef,
                                          String targetEp, double seasonMaxWin,
                                          boolean fastDone, ByteBudget dayBudget, List<ByteBudget> fileBudgets,
                                          boolean usePrefix, Sp307MidProbe[] midOut,
                                          java.util.function.Consumer<Sp307MidProbe> midCheck, double targetWinSec) {
        if (!playingEpisode || plan == null || plan.refs == null) return;
        // Fix B: a previous overlap never carries over and never leaks: cancel + join it
        // even when this run is already cancelled (the old code returned before the join).
        if (sp67a2RefThread != null && sp67a2RefThread.isAlive()) sp67a2CancelAndJoin();
        else { sp67a2RefThread = null; sp67a2OverlapActive = false; }
        sp67a2OrderedDeduped = false;
        // Never start a beside-target read on a cancelled run (a cancel between the fast
        // pass and the target read must leave zero reads behind, as before).
        if (cancelSeen) return;
        try {
            if (guard.isCancelled()) return;
        } catch (RuntimeException ignored) { return; }
        try {
            String pinned = pinnedBefore(plan, targetEp);
            List<OneAheadPlanner.FilePlan> ordered = storedFirst(plan.refs, pinned, targetEp);
            // SP-67c S1 / SP-95: when usePrefix is true (direct and tryProxy playing jobs),
            // dedup BEFORE overlap picks ref #1 and size ref #1 with SP67CS1_PREFIX_SEC.
            if (usePrefix) {
                ordered = sp67cS1DedupOrdered(ordered, plan.target.ref);
                sp67a2Ordered = ordered;
                sp67a2OrderedDeduped = true;
            }
            int first = sp67a2FirstRef(ordered, fastDone);
            if (first < 0) return;
            OneAheadPlanner.FilePlan rp0 = ordered.get(first);
            double w0full = OneAheadPlanner.seasonFirstHeadSec(rp0.ref.durationSec, seasonMaxWin);
            double w0 = usePrefix ? sp67cS1PrefixSecs(0, w0full) : w0full;
            sp67a2Ordered = ordered;
            OneAheadPlanner.FilePlan probe = sp67a2Ref1Plan(rp0, w0);
            // The run may already hold this head (proxy pass stashed it, or the fast
            // pass did): starting another fetch would only re-read the same bytes,
            // so the loop reuses the stash with no new read.
            if (sp67a2StashCovers(probe, w0)) return;
            // SP-77b2 B2: one decision under the helper's lock. A helper read in flight, or
            // this opening already held by it: no overlap (the heads loop adopts it).
            // Otherwise the helper starts nothing more and the overlap starts as before,
            // so the two never read the same neighbour and never add a third read.
            if (!sp77b2OverlapMayStart(probe, w0)) return;
            int second = (sp300OverlapRef2 && refFetchConcurrency >= 2)
                    ? sp300SecondRef(ordered, first, fastDone, HeapGate.fits(3L * HeapGate.FETCH_BYTES)) : -1;
            OneAheadPlanner.FilePlan rp1 = null;
            double w1 = 0;
            OneAheadPlanner.FilePlan probe1 = null;
            boolean startRef2 = false;
            if (second > first) {
                rp1 = ordered.get(second);
                double w1full = OneAheadPlanner.seasonFirstHeadSec(rp1.ref.durationSec, seasonMaxWin);
                w1 = usePrefix ? sp67cS1PrefixSecs(1, w1full) : w1full;
                probe1 = sp67a2Ref1Plan(rp1, w1);
                startRef2 = !sp67a2StashCovers(probe1, w1);
            }
            OneAheadPlanner.FileRef midTargetRef = targetHeadRef != null ? targetHeadRef : plan.target.ref;
            if (midOut != null && midCheck != null && startRef2 && fetcher instanceof MidProbeAware
                    && targetWinSec >= Sp307MidProbe.MIN_FULL_WIN_SEC
                    && w0 >= Sp307MidProbe.MIN_FULL_WIN_SEC && w1 >= Sp307MidProbe.MIN_FULL_WIN_SEC
                    && !fastEarlyDelivered && !fastHitStoredThisRun) {
                final Sp307MidProbe[] holder = new Sp307MidProbe[1];
                holder[0] = new Sp307MidProbe(Sp307MidProbe.MID_SEC,
                        sp41eHeadKey(midTargetRef), sp41eHeadKey(probe.ref), sp41eHeadKey(probe1.ref),
                        () -> midCheck.accept(holder[0]), this::sp54bCancelled);
                sp307SetFetcherProbe(holder[0]);
                midOut[0] = holder[0];
            }
            sp67a2StartRef1(rp0, w0, newFileBudget(dayBudget, fileBudgets));
            if (sp67a2RefThread == null && midOut != null && midOut[0] != null) {
                midOut[0].markRefDone(1);
                midOut[0].markRefDone(2);
                sp307SetFetcherProbe(null);
                midOut[0] = null;
            }
            if (startRef2) {
                try {
                    sp67a2StartRef2(rp1, w1, newFileBudget(dayBudget, fileBudgets), sp67a2Gen);
                } catch (RuntimeException ignoredRef2) {
                    sp67a2CancelRef2IfAlive();
                    if (midOut != null && midOut[0] != null) {
                        midOut[0].markRefDone(2);
                        sp307SetFetcherProbe(null);
                        midOut[0] = null;
                    }
                }
                if (sp67a2Ref2Thread == null && midOut != null && midOut[0] != null) {
                    midOut[0].markRefDone(2);
                    sp307SetFetcherProbe(null);
                    midOut[0] = null;
                }
            }
        } catch (RuntimeException ignored) {
            if (midOut != null && midOut[0] != null) {
                midOut[0].markRefDone(1);
                midOut[0].markRefDone(2);
                midOut[0] = null;
            }
            sp307SetFetcherProbe(null);
            sp67a2CancelRef2IfAlive();
            sp67a2Ordered = null;
            sp67a2OrderedDeduped = false;
            sp67a2OverlapActive = false;
        }
    }

    /**
     * SP-67a2 join at the heads-loop top (oi==0): waits for the beside-target ref #1
     * fetch, logs the overlap join once, clears the overlap so sp41e2Prefetch resumes.
     * True when the run must cancel (interrupted). Never throws otherwise.
     * SP-67a2 fix D2: an already-interrupted runner skips the un-cancelled join and
     * jumps straight to cancel + interrupt + bounded join; the runner flag is
     * restored before returning. The cancel is the single-atomic generation.
     */
    private boolean sp67a2JoinHead0(List<ByteBudget> fileBudgets) {
        Thread jt = sp67a2RefThread;
        if (jt == null) {
            sp67a2OverlapActive = false;
            return false;
        }
        boolean interrupted = Thread.interrupted();
        if (!interrupted) {
            try {
                jt.join(SP67A2_JOIN_MS);
            } catch (InterruptedException ie) {
                interrupted = true;
            }
        }
        if (jt.isAlive()) {
            sp67a2CancelGen = sp67a2Gen;
            jt.interrupt();
            boolean reInterrupted = Thread.interrupted();
            try {
                jt.join(SP67A2_JOIN_MS);
            } catch (InterruptedException ie2) {
                reInterrupted = true;
            } finally {
                if (reInterrupted) interrupted = true;
            }
        }
        sp67a2RefThread = null;
        if (interrupted) {
            Thread.currentThread().interrupt();
            sp67a2OverlapActive = false;
            return true;
        }
        Sp67a2.logOverlap("join", Math.max(0L, System.currentTimeMillis() - sp67a2StartMs));
        sp67a2OverlapActive = false;
        logBytes(clock.today(), fileBudgets);
        return false;
    }

    /**
     * SP-67a2: the heads loop's ordered list: the early-computed one when the
     * beside-target overlap started, else today's stored-first order. Package-visible
     * for the self test.
     */
    List<OneAheadPlanner.FilePlan> sp67a2TakeOrdered(OneAheadPlanner.Plan plan, String pinnedEp, String targetEp) {
        List<OneAheadPlanner.FilePlan> early = sp67a2Ordered;
        sp67a2Ordered = null;
        sp67a2OrderedDeduped = false;
        if (early != null && !early.isEmpty()) return early;
        return storedFirst(plan.refs, pinnedEp, targetEp);
    }

    /**
     * SP-41e: stored (free) upgrades first, then the pinned premiere, then uncached downloads
     * lightest first (ranked by real MB/min — listed sizes lie; ties keep planner order), with the
     * download group nearest-first and episode 1 (the pilot) last. Cached full heads never reach
     * the fetcher, so the pin still precedes every download and the premiere veto (publish only
     * with the pin in hand) is unchanged; the pilot demotion applies to non-pinned downloads.
     */
    private List<OneAheadPlanner.FilePlan> storedFirst(List<OneAheadPlanner.FilePlan> in, String pinnedEp,
                                                       String targetEp) {
        List<OneAheadPlanner.FilePlan> pin = new ArrayList<>(), hit = new ArrayList<>(), miss = new ArrayList<>();
        if (in != null) for (int i = 0; i < in.size(); i++) {
            OneAheadPlanner.FilePlan rp = in.get(i);
            if (rp == null || rp.ref == null) continue;
            if (pinnedEp != null && pinnedEp.equals(rp.ref.episodeId)) {
                pin.add(rp);
            } else {
                String k = storedKeyFor(rp.ref);
                (features.has(k) ? hit : miss).add(rp);
            }
        }
        final java.util.Comparator<String> epCmp = OneAheadSmallRef.epDistance(targetEp);
        miss.sort((a, b) -> {
            double ra = OneAheadSmallRef.realMbPerMin(a.ref.fileSize, a.ref.durationSec);
            double rb = OneAheadSmallRef.realMbPerMin(b.ref.fileSize, b.ref.durationSec);
            if (ra > 0 && rb > 0 && ra != rb) return Double.compare(ra, rb);
            if ((ra > 0) != (rb > 0)) return ra > 0 ? -1 : 1;
            return epCmp.compare(a.ref.episodeId, b.ref.episodeId);
        });
        List<OneAheadPlanner.FilePlan> out = new ArrayList<>(hit);
        out.addAll(pin);
        out.addAll(miss);
        return out;
    }

    /** Earliest episode before the target among the planned references (the planner pin),
     * or null when no planned reference precedes the target. The early publish waits for
     * it so a replayed cold open or recap sting the premiere lacks never becomes an intro. */
    static String pinnedBefore(OneAheadPlanner.Plan plan, String targetEpisodeId) {
        if (plan == null || plan.refs == null) return null;
        int[] te = Detector.epOrder(targetEpisodeId);
        if (te[0] == Integer.MAX_VALUE) return null;
        String best = null;
        int[] bestOrd = null;
        for (OneAheadPlanner.FilePlan rp : plan.refs) {
            if (rp == null || rp.ref == null) continue;
            int[] e = Detector.epOrder(rp.ref.episodeId);
            if (!Detector.before(e, te)) continue;
            if (best == null || Detector.before(e, bestOrd)) { best = rp.ref.episodeId; bestOrd = e; }
        }
        return best;
    }

    /** True when the in-hand references already include the pinned episode (or no pin exists). */
    static boolean pinnedInHand(List<EpisodeFeatures> refs, String pinnedEpisodeId) {
        if (pinnedEpisodeId == null) return true;
        for (EpisodeFeatures r : refs) if (r != null && pinnedEpisodeId.equals(r.id)) return true;
        return false;
    }

    /** SP-77a fix 1: when a non-null pin dropped to null (no before-target ref left),
     * every publish gate additionally requires >= 2 in-hand refs with >= 2 agreeing
     * refs on a tight/inner span. Pure. */
    static boolean sp77aClearedOk(boolean pinCleared, List<EpisodeFeatures> refs,
            Detector.Segment intro, boolean tight, boolean inner) {
        if (!pinCleared) return true;
        return refs != null && refs.size() >= 2 && intro != null && intro.refCount >= 2 && (tight || inner);
    }

    /** SP-77a fix 3: true when a candidate copy is usable as the pin (not a finale,
     * known duration and size, not the target file itself, not a failed proxy ref),
     * mirroring the validity checks in {@link #sp67cS1PickSmallest}. */
    boolean sp77aViableRef(OneAheadPlanner.FileRef r, OneAheadPlanner.FileRef target) {
        if (r == null || r.episodeId == null) return false;
        if (r.finale || !(r.durationSec > 0) || r.fileSize <= 0) return false;
        if (target != null && r.sameFile(target)) return false;
        return !isFailedProxyRef(r);
    }

    /** SP-77a fix 3: true when ep is already in hand or another viable copy of ep
     * remains at k > oi in plan order. */
    boolean sp77aHasViableCopy(java.util.List<OneAheadPlanner.FilePlan> ordered, int oi,
            java.util.List<EpisodeFeatures> refs, String ep, OneAheadPlanner.FileRef target) {
        if (ep == null) return false;
        if (pinnedInHand(refs, ep)) return true;
        if (ordered == null) return false;
        for (int k = Math.max(0, oi + 1); k < ordered.size(); k++) {
            OneAheadPlanner.FilePlan p = ordered.get(k);
            if (p != null && p.ref != null && ep.equals(p.ref.episodeId)
                    && sp77aViableRef(p.ref, target)) return true;
        }
        return false;
    }

    /** SP-77a fix 3: hoists the first viable copy of pinEp at k > oi to oi + 1
     * when it is not yet in hand. */
    void sp77aHoistPin(java.util.List<OneAheadPlanner.FilePlan> ordered, int oi,
            java.util.List<EpisodeFeatures> refs, String pinEp, OneAheadPlanner.FileRef target) {
        if (ordered == null || pinEp == null || pinnedInHand(refs, pinEp)) return;
        int at = Math.max(0, oi + 1);
        for (int k = at; k < ordered.size(); k++) {
            OneAheadPlanner.FilePlan p = ordered.get(k);
            if (p != null && p.ref != null && pinEp.equals(p.ref.episodeId)
                    && sp77aViableRef(p.ref, target)) {
                if (k > at) {
                    ordered.remove(k);
                    ordered.add(at, p);
                }
                return;
            }
        }
    }

    /** SP-77a: next pin serving the same purpose (earliest before-target still viable
     * in hand or at k > oi), or null. */
    String sp77aNextPin(java.util.List<OneAheadPlanner.FilePlan> ordered, int oi,
            java.util.List<EpisodeFeatures> refs, OneAheadPlanner.FileRef target,
            java.util.Set<String> dropped) {
        if (ordered == null || target == null) return null;
        int[] te = Detector.epOrder(target.episodeId);
        if (te[0] == Integer.MAX_VALUE) return null;
        String best = null;
        int[] bestOrd = null;
        for (int k = 0; k < ordered.size(); k++) {
            OneAheadPlanner.FilePlan p = ordered.get(k);
            if (p == null || p.ref == null || p.ref.episodeId == null) continue;
            String ep = p.ref.episodeId;
            if (dropped != null && dropped.contains(ep)) continue;
            if (!pinnedInHand(refs, ep)) {
                if (k <= oi || !sp77aViableRef(p.ref, target)) continue;
            }
            int[] e = Detector.epOrder(ep);
            if (!Detector.before(e, te)) continue;
            if (best == null || Detector.before(e, bestOrd)) { best = ep; bestOrd = e; }
        }
        return best;
    }

    /** SP-77a: record a drop; keep the pin while another viable copy of the same
     * episode remains, otherwise when it is the pin re-pin (hoisted to oi + 1) or
     * clear + log. Returns the pin to hold. */
    String sp77aOnDrop(String pinnedEp, String droppedEp, String reason,
            java.util.List<OneAheadPlanner.FilePlan> ordered, int oi,
            java.util.List<EpisodeFeatures> refs, OneAheadPlanner.FileRef target,
            java.util.Set<String> dropped) {
        if (droppedEp != null && sp77aHasViableCopy(ordered, oi, refs, droppedEp, target)) {
            if (pinnedEp != null && pinnedEp.equals(droppedEp))
                sp77aHoistPin(ordered, oi, refs, pinnedEp, target);
            return pinnedEp;
        }
        if (dropped != null && droppedEp != null) dropped.add(droppedEp);
        if (pinnedEp == null || droppedEp == null || !pinnedEp.equals(droppedEp)) return pinnedEp;
        String next = sp77aNextPin(ordered, oi, refs, target, dropped);
        sp77aHoistPin(ordered, oi, refs, next, target);
        safeLog("sp77a pin dropped ep=" + droppedEp + " reason=" + reason + " -> " + (next == null ? "none" : next));
        return next;
    }

    /** SP-77a fix 2: when a drop changes or clears the pin and an intro is already
     * held only on the old pin, re-checks the publish gates (tight/inner or loose
     * when allowLoose, touches-end, sp67cS1AllowPublish, rule 1, SP-53b divert) and
     * returns the segment to publish, else null. When directStore is true it also
     * stores + logs through the direct early path (same lines as a normal publish);
     * the proxy caller publishes the returned segment via publishProxyEarly so every
     * publish stays behind sp67cS1AllowPublish. */
    private Detector.Segment sp77aHeldAfterDrop(String prevPin, String pinnedEp, boolean pinCleared,
            Detector.Segment heldIntro, Detector.Segment prevIntro,
            java.util.List<EpisodeFeatures> refs, double headWinEnd, Detector.PairMemo pairMemo,
            OneAheadPlanner.FileRef planTargetRef, OneAheadPlanner.FileRef target, EpisodeFeatures featForDivert,
            java.util.List<OneAheadPlanner.FilePlan> headPlans,
            java.util.List<ByteBudget> fileBudgets, ByteBudget dayBudget,
            java.util.List<String> pins, String day, boolean directStore, boolean allowLoose) {
        if (sp54bCancelled() || cancelSeen) return null;
        if (java.util.Objects.equals(prevPin, pinnedEp) || heldIntro == null) return null;
        if (!pinnedInHand(refs, pinnedEp)) return null;
        long eh0 = System.currentTimeMillis();
        Detector.Segment cur = heldIntro;
        boolean tight = tightIntro(cur);
        boolean inner = !tight && innerIntro(cur, prevIntro);
        if ((tight || inner) && !touchesHeadEnd(cur, headWinEnd)
                && sp67cS1AllowPublish(cur, refs)
                && sp77aClearedOk(pinCleared, refs, cur, tight, inner)) {
            Sp53Divert dv = sp53DivertRecheck(featForDivert, refs, headPlans, cur, headWinEnd,
                    pinnedEp, prevIntro, pairMemo, planTargetRef,
                    fileBudgets, dayBudget, sp53JobBudget(dayBudget), pins, day);
            if (dv != null && dv.diverted && dv.span == null) {
                sp53LogHold(cur, refs.size(), eh0);
                return null;
            }
            if (dv != null && dv.diverted && dv.span != null) {
                cur = dv.span;
                tight = tightIntro(cur);
                inner = !tight && innerIntro(cur, prevIntro);
            }
            if ((tight || inner) && !touchesHeadEnd(cur, headWinEnd)
                    && sp67cS1AllowPublish(cur, refs) && pinnedInHand(refs, pinnedEp)
                    && sp77aClearedOk(pinCleared, refs, cur, tight, inner)) {
                if (!directStore) return cur;
                storeEarlyIntro(target, featForDivert, cur);
                String line = detectEarlyLine(cur, System.currentTimeMillis() - eh0, refs.size(), inner);
                lastEarlyPublishLog = line;
                safeLog(line);
                safeLog(headWindowLine(headWinEnd, cur, false, "none"));
                if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
                return cur;
            }
            return null;
        }
        if (directStore && allowLoose && !tight && !inner && !pinCleared
                && sp67cS1AllowPublish(cur, refs)
                && sp47Decide(cur, headWinEnd, pinnedInHand(refs, pinnedEp), refs.size(), prevIntro)) {
            safeLog(sp47LooseLine(cur, true));
            storeEarlyIntro(target, featForDivert, cur);
            String line = detectEarlyLine(cur, System.currentTimeMillis() - eh0, refs.size(), false);
            lastEarlyPublishLog = line;
            safeLog(line);
            safeLog(headWindowLine(headWinEnd, cur, false, "none"));
            if (lastEarlyStored && earlyIntroSink != null) earlyIntroSink.onEarlyIntro(target.videoId);
            return cur;
        }
        return null;
    }

    private static ByteBudget newFileBudget(ByteBudget day, List<ByteBudget> all) {
        ByteBudget b = new ByteBudget(OneAheadPlanner.FILE_CAP, 0, day);
        all.add(b);
        return b;
    }

    private static long used(List<ByteBudget> all) {
        long s = 0;
        for (ByteBudget b : all) s += b.used();
        return s;
    }

    /** Written after every file: a killed process keeps what it already spent on the day's count. */
    private void logBytes(String day, List<ByteBudget> budgets) {
        long now = used(budgets);
        attempts.addBytes(day, now - bytesLogged);
        bytesLogged = now;
    }

    private Outcome noTimes(String reason, List<ByteBudget> budgets) {
        if ("cancelled".equals(reason)) cancelSeen = true;
        return new Outcome(Status.NO_TIMES, cancelSeen ? "cancelled" : reason, null, used(budgets), 0);
    }

    /**
     * The credits-text scan after the audio detector finished for the target episode. Runs
     * synchronously in the single worker thread (one-job-at-a-time), under a slice of the day
     * budget at the same 4 MB/s pace, and polls the same guard (cancellable). Returns the skip
     * reason, or null when the scan ran (found or finished-empty, both stored) or was
     * suppressed (no hook, or this file identity already has a text result: never rerun).
     */
    private void cr19DeferPending(OneAheadPlanner.FileRef ref, double dur) {
        if (!cr19TextRan && texts().load(ref.videoId, ref.fileSize, ref.headHash) == null) {
            pendingTextTarget = ref; pendingTextDur = dur;
        }
    }
    private boolean cr27CreditsSoon(OneAheadPlanner.FileRef target) {
        AdaptivePace ap = introPace;
        return playingEpisode && target != null && ap != null && PlayingChecks.creditsSoon(ap.playheadMs() / 1000.0, target.durationSec);
    }
    private boolean cr19CanRunAlone(OneAheadPlanner.FileRef target) {
        if (cr27CreditsSoon(target)) return !(cancelSeen || guard.isCancelled());
        boolean nextQueued = target != null && OneAheadTrigger.sp202NextEpisodeQueued(target.videoId);
        return cr19RunAloneNow(playingEpisode, cr19DeferForEndingTheme, nextQueued, cancelSeen || guard.isCancelled());
    }
    private void cr19RunTextNow(OneAheadPlanner.FileRef target, double durationSec, String day,
                                List<ByteBudget> fileBudgets, ByteBudget dayBudget) {
        if (target == null || textScan == null || cr19TextRan || !cr19CanRunAlone(target)) return;
        boolean soon = cr27CreditsSoon(target);
        cr19ScanWhy = soon ? "credits-soon" : "after-heads";
        try {
            String skip = maybeTextScan(target, durationSec, day, fileBudgets, dayBudget);
            if (skip == null || texts().load(target.videoId, target.fileSize, target.headHash) != null) {
                cr19TextRan = true; pendingTextTarget = null; pendingTextDur = 0;
                if (soon && textStoredSink != null && texts().load(target.videoId, target.fileSize, target.headHash) != null) textStoredSink.run();
            }
        } finally {
            cr19ScanWhy = "post-audio";
        }
    }

    private String maybeTextScan(OneAheadPlanner.FileRef target, double durationSec, String day,
                                 List<ByteBudget> fileBudgets, ByteBudget dayBudget) {
        lastTextSkip = null;
        TextScan text = textScan;
        if (text == null) return null;
        CreditsTextStore.Store store = texts();
        if (store.load(target.videoId, target.fileSize, target.headHash) != null) return null;
        if (!text.enabled()) return skipText(CreditsTextGate.SETTING_OFF);
        if (!text.modelsReady()) {
            if (!textIdleLogged) {
                textIdleLogged = true;
                safeLogText("credits-text idle reason=" + CreditsTextGate.MODELS_MISSING);
            }
            return skipText(CreditsTextGate.MODELS_MISSING);
        }
        CreditsTextCrashGuard crash = crashGuard(text);
        String itemKey = OneAheadStores.key(target.videoId, target.fileSize, target.headHash);
        if (crash.itemBlocked(itemKey)) return skipText(CreditsTextGate.CRASHED_BEFORE);
        boolean retry = crash.itemCrashes(itemKey) > 0;
        if (!retry && crash.disabled()) {
            lastTextSkip = CreditsTextGate.NATIVE_CRASH;
            safeLogText("credits-text disabled reason=native-crash count=" + crash.crashes());
            return CreditsTextGate.NATIVE_CRASH;
        }
        long nativeBytes = nativeHeapBytes();
        boolean is64 = is64BitProcess();
        long availBytes = -1;
        boolean lowMem = false;
        try {
            long[] dm = text.deviceMemory();
            if (dm != null && dm.length >= 2) {
                availBytes = dm[0];
                lowMem = dm[1] == 1;
            }
        } catch (Throwable ignored) {
        }
        if (!HeapGate.fits(CreditsTextScan.MEM_BYTES))
            return skipTextMem(CreditsTextGate.LOW_MEMORY, availBytes, nativeBytes);
        if (!CreditsTextGate.memoryOk(lowMem, availBytes, nativeBytes, is64))
            return skipTextMem(CreditsTextGate.LOW_MEMORY, availBytes, nativeBytes);
        // Playback manners (existing guard: buffering / just started or sought / viewer yield)
        // plus the first-15-s rule: wait like the audio path, never race the viewer.
        long yieldStartMs = System.currentTimeMillis();
        while (guard.shouldPause()
                || CreditsTextGate.earlySession(System.currentTimeMillis(), text.sessionStartMs())) {
            if (guard.isCancelled()) {
                noteCancel("yield", yieldStartMs);
                return skipText(CreditsTextGate.CANCELLED);
            }
            long startedMs = text.sessionStartMs();
            if (CreditsTextGate.earlySession(System.currentTimeMillis(), startedMs)) {
                PlaybackGovernor.shared().noteHold(PlaybackGovernor.Kind.TEXT_SCAN, PlaybackGovernor.FIRST15,
                        startedMs, Math.max(0L, CreditsTextGate.EARLY_PLAYBACK_MS - (System.currentTimeMillis() - startedMs)));
            }
            try {
                Thread.sleep(250);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return skipText(CreditsTextGate.CANCELLED);
            }
        }
        if (guard.isCancelled()) {
            noteCancel("yield", yieldStartMs);
            return skipText(CreditsTextGate.CANCELLED);
        }
        ByteBudget slice = new ByteBudget(
                Math.min(OneAheadPlanner.FILE_CAP, CreditsTextScan.MAX_BYTES), 0, dayBudget);
        fileBudgets.add(slice);
        if (slice.remaining() < CreditsTextScan.MIN_START_BYTES) {
            return skipText(CreditsTextGate.QUOTA);
        }
        // The detector result is already stored here (runOnce saves it before this call): say so,
        // then set the in-progress marker before the first model call. A native crash cannot be
        // caught; the marker is how the next start knows.
        OneAheadResult stored = results.load(target.videoId, target.fileSize, target.headHash);
        safeLog("result stored before text scan vid=" + target.videoId + " segments="
                + (stored == null ? "none" : String.valueOf(stored.segments.size())));
        if (!crash.begin(itemKey, target.videoId)) return skipText(CreditsTextGate.MARKER_UNWRITABLE);
        text.setSafeMode(retry);
        if (retry) safeLogText("credits-text retry mode=safe crashes=" + crash.itemCrashes(itemKey));
        long cr19S0 = text.sessionStartMs();
        safeLog("cr19 text-scan start after_ms=" + (cr19S0 > 0L ? Math.max(0L, System.currentTimeMillis() - cr19S0) : 0L)
                + " why=" + cr19ScanWhy);
        safeLogText("credits-text start vid=" + target.videoId);
        long wall0 = System.currentTimeMillis();
        try {
            boolean korean = CreditsTextGate.needsKorean(runLang, target.language, target.playedLang,
                    target.remembered, target.detectorLang, target.profileLang);
            CreditsTextScan.Result r = text.run(target, korean, durationSec, slice, guard);
            logBytes(day, fileBudgets);
            if (r != null && "cancelled".equals(r.stop)) return skipText(CreditsTextGate.CANCELLED);
            if (r == null) {
                safeLogText("credits-text fail null-result");
                return null;
            }
            store.save(CreditsTextStore.fromScan(target.videoId, target.fileSize,
                    target.headHash, r, textMarkOnly));
            double secs = (System.currentTimeMillis() - wall0) / 1000.0;
            safeLogText("credits-text done start=" + (r.found ? fmt3(r.startSec) : "none")
                    + " rule=" + r.rule + " frames=" + r.frames + " bytes=" + r.bytes
                    + " secs=" + String.format(java.util.Locale.US, "%.1f", secs)
                    + " peakMB=" + r.peakNativeMB
                    + (r.found ? " guard=" + guardWord(r.guardMode) + (textMarkOnly ? " markOnly=1" : "") : ""));
            if (r.previewFound && Double.isFinite(r.previewStartSec)) {
                safeLogText("credits-text preview start=" + fmt3(r.previewStartSec)
                        + " rule=" + r.previewRule + " text="
                        + app.tikkamasalla.stremio.creditstext.PreviewCard
                                .logText(r.previewText));
            }
        } catch (DemuxException e) {
            logBytes(day, fileBudgets);
            if (e.kind == DemuxException.Kind.BUDGET) return skipText(CreditsTextGate.QUOTA);
            if (e.kind == DemuxException.Kind.CANCELLED) {
                // The scan itself stopped for memory or a busy decoder: not a viewer cancel, nothing stored.
                String why = String.valueOf(e.getMessage());
                if (why.contains("low-memory")) return skipText(CreditsTextGate.LOW_MEMORY);
                if (why.contains("decoder-busy")) return skipText(CreditsTextGate.DECODER_BUSY);
                return skipText(CreditsTextGate.CANCELLED);
            }
            if (isNativeLoad(e)) {
                safeLogText("credits-text fail reason=native-load err=" + nativeErr(e));
            } else if (isDecode(e)) {
                safeLogText("credits-text fail reason=decode err=" + nativeErr(e));
            } else {
                safeLogText("credits-text fail " + e.getClass().getSimpleName());
            }
        } catch (Exception e) {
            logBytes(day, fileBudgets);
            if (isNativeLoad(e)) {
                safeLogText("credits-text fail reason=native-load err=" + nativeErr(e));
            } else if (isDecode(e)) {
                safeLogText("credits-text fail reason=decode err=" + nativeErr(e));
            } else {
                safeLogText("credits-text fail " + e.getClass().getSimpleName());
            }
        } catch (OutOfMemoryError e) {
            logBytes(day, fileBudgets);
            safeLogText("credits-text fail OutOfMemoryError");
        } finally {
            crash.end();
        }
        return null;
    }

    /** The audio detector cannot run or ended without a result: the text scan runs under the same gates. Never throws. */
    private void textFallback(OneAheadPlanner.FileRef target, double durationSec, String day,
                              List<ByteBudget> fileBudgets, ByteBudget dayBudget) {
        try {
            boundedTextScan(target, durationSec, day, fileBudgets, dayBudget);
        } catch (Throwable ignored) {
            // Text is optional.
        }
    }

    /** SP-202: a post-audio credits text scan is waiting for {@link #runPendingTextScan} (never true after a cancel). */
    public boolean hasPendingTextScan() {
        return pendingTextTarget != null && !cancelSeen;
    }

    /** Runs the post-audio credits text scan after the caller has reported the audio outcome. */
    public long runPendingTextScan() {
        OneAheadPlanner.FileRef t = pendingTextTarget;
        double dur = pendingTextDur;
        pendingTextTarget = null;
        pendingTextDur = 0;
        if (t == null || cancelSeen) return 0;
        String day = clock.today();
        bytesLogged = 0;
        List<ByteBudget> tb = new ArrayList<>();
        cr19ScanWhy = "post-audio";
        maybeTextScan(t, dur, day, tb, new ByteBudget(OneAheadPlanner.DAY_CAP, attempts.bytesToday(day), null));
        return used(tb);
    }

    /** The text scan with its own two-tries-a-day limit (key "t:" + file key); only a try that ran counts. */
    private String boundedTextScan(OneAheadPlanner.FileRef target, double durationSec, String day,
                                   List<ByteBudget> fileBudgets, ByteBudget dayBudget) {
        String key = "t:" + OneAheadStores.key(target.episodeId, target.fileSize, target.headHash);
        if (attempts.attemptsToday(key, day) >= 2) return "text-tries";
        String skip = maybeTextScan(target, durationSec, day, fileBudgets, dayBudget);
        if (skip == null) attempts.mark(key, "", day);
        return skip;
    }

    /**
     * Text scan only (Fingerprint Lookahead off, Read credits text on): no audio features, no
     * references, no detector. Same gates and the same two-tries-a-day limit as the fallback. Never throws; always NO_TIMES (the result is the stored
     * text result, read at playback).
     */
    public Outcome runTextOnly(OneAheadPlanner.FileRef target, String showId) {
        return runTextOnly(target, showId, false);
    }

    /**
     * Same, for the episode that is PLAYING now when {@code markOnly}: the stored result is never an
     * automatic skip (a button at most), whatever the credits guard decided.
     */
    public Outcome runTextOnly(OneAheadPlanner.FileRef target, String showId, boolean markOnly) {
        textMarkOnly = markOnly;
        try {
            return runTextOnlyRun(target, showId);
        } finally {
            textMarkOnly = false;
        }
    }

    private static String guardWord(int mode) {
        return mode == app.tikkamasalla.stremio.creditstext.CreditsGuard.AUTO ? "auto"
                : mode == app.tikkamasalla.stremio.creditstext.CreditsGuard.MARK ? "mark" : "none";
    }

    private Outcome runTextOnlyRun(OneAheadPlanner.FileRef target, String showId) {
        if (target == null) return new Outcome(Status.REFUSED, OneAheadPlanner.Refusal.INVALID_TARGET.name(), null, 0, 0);
        String day = clock.today();
        cancelSeen = false;
        playingHeadsPhase = false;
        bytesLogged = 0;
        clearRunLang();
        List<ByteBudget> fileBudgets = new ArrayList<>();
        try {
            ByteBudget dayBudget = new ByteBudget(OneAheadPlanner.DAY_CAP, attempts.bytesToday(day), null);
            cr19ScanWhy = "text-only";
            String skip;
            try {
                skip = boundedTextScan(target, target.durationSec, day, fileBudgets, dayBudget);
            } finally {
                cr19ScanWhy = "post-audio";
            }
            if (skip != null) return noTimes(CreditsTextGate.CANCELLED.equals(skip) ? "cancelled" : "text-skip:" + skip, fileBudgets);
            return new Outcome(Status.NO_TIMES, texts().has(target.videoId) ? "text-scanned" : "text-nothing",
                    null, used(fileBudgets), 0);
        } catch (Throwable e) {
            return new Outcome(Status.NO_TIMES, e.getClass().getSimpleName(), null, used(fileBudgets), 0);
        }
    }

    /** One skip line plus the reason tests and callers read back. */
    private String skipText(String reason) {
        lastTextSkip = reason;
        safeLogText("credits-text skip reason=" + reason);
        return reason;
    }

    /** Low-memory skip with device numbers for the mandated line. */
    private String skipTextMem(String reason, long availBytes, long nativeBytes) {
        lastTextSkip = reason;
        safeLogText("credits-text skip reason=" + reason
                + " avail=" + CreditsTextGate.toMb(availBytes)
                + " native=" + CreditsTextGate.toMb(nativeBytes));
        return reason;
    }

    /** Native heap in use, -1 when unknown (PC fakes). */
    static long nativeHeapBytes() {
        try {
            return android.os.Debug.getNativeHeapAllocatedSize();
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** True on a 64-bit process; PC stubs count as 32-bit so tests take the safe path. */
    static boolean is64BitProcess() {
        try {
            return android.os.Process.is64Bit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** True when the failure is a native-load failure (message carries it or the process idles). */
    public static boolean isNativeLoad(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            String m = t.getMessage();
            if (m != null && m.contains("native-load")) {
                return true;
            }
        }
        try {
            return app.tikkamasalla.stremio.creditstext.CreditsModels.isNativeFailed();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Root cause for the native-load fail line: err=<class: msg>. */
    public static String nativeErr(Throwable e) {
        Throwable r = e;
        while (r.getCause() != null) {
            r = r.getCause();
        }
        String m = r.getMessage() == null ? "" : r.getMessage();
        return r.getClass().getSimpleName() + ": " + m;
    }

    /** True when the failure is a keyframe-decode failure (message carries decode). */
    public static boolean isDecode(Throwable e) {
        if (isNativeLoad(e)) {
            return false;
        }
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof DemuxException
                    && ((DemuxException) t).kind == DemuxException.Kind.DECODER_FAILED) {
                return true;
            }
            String m = t.getMessage();
            if (m != null && m.contains("decode")) {
                return true;
            }
        }
        return false;
    }

    private static String fmt3(double s) {
        return String.format(java.util.Locale.US, "%.3f", s);
    }

    private static void safeLogText(String msg) {
        try { android.util.Log.i("credits-text", msg); } catch (Throwable ignored) { /* PC tests have no Log */ }
    }

    /** Cached features win; otherwise fetch, then cache. A fetch failure is null, not an exception. */
    private EpisodeFeatures obtain(OneAheadPlanner.FilePlan fp, ByteBudget budget, List<String> pins) {
        OneAheadSmallRef.Entry small = smallRefs.get(fp.ref.episodeId);
        if (small == null) {
            EpisodeFeatures only = obtain(fp, budget, pins, 0, 0);
            // SP-204b: this copy was refused at the read and no further copy of the episode is in hand.
            if (only == null) return sp204OtherFamily(fp, fp.ref, budget, pins);
            return noteDuration(only);
        }
        // A small copy of a reference: the duration check right after the container opens (before any slice), then
        // the next release of the episode when it is refused; the last one, today's pick, is read as before.
        boolean gated = true;
        OneAheadPlanner.FilePlan cur = fp;
        // A later pass over the same episode (the normal pass after the proxy pass) starts at the release the first one ended on.
        if (small.resolved != null) {
            cur = new OneAheadPlanner.FilePlan(small.resolved.ref, fp.mode, fp.slices, fp.estimatedBytes, fp.estimatedRequests);
            gated = small.resolved.gated;
        }
        ByteBudget use = budget, fresh = null;
        EpisodeFeatures langKeep = null; // SP-348: the first copy read in another language than the run's
        OneAheadSmallRef.Step langKeepStep = null;
        try {
            for (;;) {
                double[] g = gated ? OneAheadSmallRef.expectGate(runTargetDur, readRefDur) : null;
                EpisodeFeatures r = g == null ? obtain(cur, use, pins, 0, 0) : obtain(cur, use, pins, g[0], g[1]);
                // The net for stored features and fetchers without a header-first step: same range, same answer.
                double sp207Stored = 0;
                if (r != null && gated && !OneAheadSmallRef.accepts(r.duration, runTargetDur, readRefDur)) {
                    sp207Stored = r.duration;
                    r = null;
                    lastRefFailure = "DURATION_GATE:stored copy";
                }
                // SP-66 second net: a header duration that is NOT AN EPISODE refuses like other
                // refusals, so the next row is tried within MAX_SMALL_TRIES and the gate/budget.
                if (r != null && sp66IsClip(r, runTargetDur, "skip")) {
                    r = null;
                    lastRefFailure = "DURATION_GATE:sp66-not-episode";
                }
                // SP-348: a copy decoded in another language than the run's is the last resort while the episode has
                // another copy: the next one is read, and the first such copy is used when none carries the language.
                boolean langSkip = false; // (review 2) set by THIS read only, never read from an older failure word
                if (r != null && gated && sp348OtherLang(r, fp.ref.episodeId)) {
                    if (langKeep == null) { langKeep = r; langKeepStep = small.resolved; }
                    r = null;
                    lastRefFailure = SP348_LANGUAGE;
                    langSkip = true;
                }
                if (r != null) return noteDuration(r);
                if (cancelSeen) return null;
                if (!langSkip && !OneAheadSmallRef.retryable(lastRefFailure))
                    return langKeep == null ? null : sp348Keep(small, langKeep, langKeepStep, fp.ref, fp.ref.episodeId);
                // SP-207: the length band refused this copy. When another copy of the same episode was refused for
                // the same length, that length is the episode's own (a long premiere): the first of them is read
                // without the band, and later passes start on it.
                if (gated && !langSkip) {
                    OneAheadPlanner.FileRef own = sp207OwnLength(fp.ref.episodeId, cur.ref,
                            sp207Stored > 0 ? sp207Stored : sp207Stated(lastRefFailure), lastRefFailure);
                    if (own != null) {
                        small.resolved = new OneAheadSmallRef.Step(own, false, own.fileSize);
                        cur = new OneAheadPlanner.FilePlan(own, fp.mode, fp.slices, fp.estimatedBytes, fp.estimatedRequests);
                        gated = false;
                        continue;
                    }
                }
                String why = langSkip ? "language" : OneAheadSmallRef.retryWord(lastRefFailure);
                OneAheadSmallRef.Step next = small.next.next();
                safeLog(OneAheadSmallRef.pickLine(fp.ref.episodeId, small.rows, next == null ? 0 : next.sizeBytes,
                        "fallback:" + why + (next == null ? "-exhausted" : "")));
                if (next == null && langKeep != null) return sp348Keep(small, langKeep, langKeepStep, fp.ref, fp.ref.episodeId);
                // SP-204b: the chain is used up (today's pick often has none): one copy of another release family.
                if (next == null) return sp204OtherFamily(fp, cur.ref, budget, pins);
                small.resolved = next;
                if (!isLightRef(next.ref)) setIntroSearch(false, -1L);
                cur = new OneAheadPlanner.FilePlan(next.ref, fp.mode, fp.slices, fp.estimatedBytes, fp.estimatedRequests);
                gated = next.gated;
                // Today's pick is read on a budget of its own: what the refused copies spent does not count against it.
                if (!gated && fresh == null) {
                    fresh = new ByteBudget(Math.min(OneAheadPlanner.FILE_CAP, budget.remaining() + budget.used()));
                    use = fresh;
                }
            }
        } finally {
            if (fresh != null) budget.add(fresh.used()); // the bytes still count for the file and the day
        }
    }

    /** SP-348: the failure word of a reference copy decoded in another language than the run's. */
    static final String SP348_LANGUAGE = "SP348_LANGUAGE";

    /**
     * SP-348: true when a reference copy decoded a track of another language than the run's (both known; an untagged
     * or undetermined track is never "other"). Never for the playing episode itself (its stand-in is a copy of the
     * same episode, so the same episode id).
     */
    private boolean sp348OtherLang(EpisodeFeatures r, String episodeId) {
        if (r == null || runLang.isEmpty() || episodeId == null || episodeId.equals(runTargetEpisodeId)) return false;
        String got = Lang.normalize(r.language);
        return !got.isEmpty() && !Lang.same(got, runLang);
    }

    /**
     * SP-348: no further copy carries the run's language: the first other-language copy is the episode's copy, as before.
     * (review) Later passes over the episode start on it, ungated: it passed the duration checks in this pass, and it is
     * never skipped for its language again (no second walk down the chain, no copy mixed in from another release).
     */
    private EpisodeFeatures sp348Keep(OneAheadSmallRef.Entry small, EpisodeFeatures keep, OneAheadSmallRef.Step step,
                                      OneAheadPlanner.FileRef first, String episodeId) {
        OneAheadPlanner.FileRef kept = step != null ? step.ref : first;
        small.resolved = new OneAheadSmallRef.Step(kept, false, kept.fileSize);
        safeLog("sp348 ref ep=" + episodeId + " no copy in the run language: lang=" + Lang.normalize(keep.language)
                + " run=" + runLang + " is used");
        return noteDuration(keep);
    }

    /**
     * SP-348 (B): the first window's only opening candidate was refused for cross-language support alone and every
     * reference is another language than the run's. More sound of the same copies cannot change that verdict (TV 12-18,
     * The Sacred Jewel S1E2: 240 -> 480 -> 720 s and the tails, 317 MB and 92 s, crossLen every time): the window is not
     * widened. Any same-language reference, any other candidate group, or an unknown language keeps today's behaviour.
     */
    private boolean sp348CrossOnly(List<EpisodeFeatures> refs, Detector.Segment lastHeadIntro) {
        if (runLang.isEmpty() || lastHeadIntro != null || refs == null || refs.size() < HEAD_EXTEND_MIN_REFS) return false;
        int cross = 0;
        for (String n : lastHeadsNotes) {
            if (n == null || !n.startsWith("intro group ")) continue;
            if (!n.endsWith("only cross-language support")) return false;
            cross++;
        }
        if (cross == 0) return false;
        for (EpisodeFeatures f : refs) {
            String l = f == null ? "" : Lang.normalize(f.language);
            if (l.isEmpty() || Lang.same(l, runLang)) return false;
        }
        return true;
    }

    /**
     * SP-204b: a neighbour's copy was refused at the read (no usable audio track, a container the readers cannot open,
     * a wrong length: the clean refusals of {@link OneAheadSmallRef#retryable}) and no further copy of that episode is
     * in hand. Breaking Bad S4E2 on the TV, 12-11: all three neighbours' picks failed "2 audio tracks, none usable"
     * within a second, each with "rows=1 ... fallback:no-track-exhausted" (today's pick reaches the job alone; its
     * 66 to 70 listed copies stay with the trigger), and the job ended "no references" after 35 s.
     * Now the trigger's replacement resolver (the SP-87 one: another release family than the failed copy, same pick
     * rules, link probe through the TorBox gate) is asked ONCE for that episode, the new copy becomes the episode's
     * copy for this run (later passes start on it) and is read with the duration check, on the same plan and budget.
     * Not for the playing episode or its stand-in, not while cancelled or while TorBox is backing off, not inside
     * SP-87's own replacement read, at most {@link #SP204_MAX_OTHER_FAMILY} episodes a run. When nothing comes of it
     * the episode's chain is put back as it was and the failure the caller sees is the original one.
     * Returns the features read from the new copy, or null. Never throws.
     */
    /** SP-207: the stated length inside a length-band refusal ("... dur=3513.493"), or 0. Never throws. */
    static double sp207Stated(String failure) {
        try {
            int at = failure == null ? -1 : failure.lastIndexOf(" dur=");
            if (at < 0) return 0;
            int end = at + 5;
            while (end < failure.length() && (Character.isDigit(failure.charAt(end)) || failure.charAt(end) == '.')) end++;
            double d = Double.parseDouble(failure.substring(at + 5, end));
            return d > 0 && !Double.isInfinite(d) ? d : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** SP-207: true when two stated lengths are the same episode length (1.5 s, or 0.15 % of the length if that is more). */
    static boolean sp207Same(double a, double b) {
        return a > 0 && b > 0 && Math.abs(a - b) <= Math.max(SP207_SAME_S, SP207_SAME_SHARE * Math.max(a, b));
    }

    /**
     * SP-207: the length band ({@link OneAheadSmallRef#expectGate}: the neighbour's stated length against the playing
     * episode's and the neighbours read so far) refused a copy of a neighbour episode. Daredevil: Born Again S1E3 on
     * the TV, 12-11: the premiere is 3513 s against 2638 s; three copies of it stated 3513.493, 3513.504 and 3513.514
     * and all three were refused, the job was left with one neighbour and found nothing. The band is there to catch a
     * copy that is not the episode; two DIFFERENT copies (another link and another size) stating the same length say
     * that the episode itself is that long. Then the first of them is returned, to be read without the band, once per
     * episode a run. Not for the playing episode, not for the "not an episode" refusal (SP-66 still judges the copy
     * that is read), not for a length under SP-66's share of the playing episode or over {@link #SP207_MAX_TIMES}
     * times it. Returns null when the refusal stands. Never throws. Package-private for its self test.
     */
    OneAheadPlanner.FileRef sp207OwnLength(String ep, OneAheadPlanner.FileRef ref, double stated, String failure) {
        try {
            if (ep == null || ref == null || !(stated > 0) || failure == null) return null;
            if (!failure.startsWith("DURATION_GATE") || failure.contains("sp66")) return null;
            if (ep.equals(runTargetEpisodeId) || !(runTargetDur > 0)) return null;
            if (stated < OneAheadSmallRef.SP66_DURATION_SHARE * runTargetDur || stated > SP207_MAX_TIMES * runTargetDur) return null;
            List<Sp207Copy> seen = sp207Refused.get(ep);
            if (seen == null) {
                seen = new ArrayList<>();
                List<Sp207Copy> before = sp207Refused.putIfAbsent(ep, seen);
                if (before != null) seen = before;
            }
            OneAheadPlanner.FileRef first = null;
            synchronized (seen) {
                boolean known = false;
                for (Sp207Copy c : seen) {
                    if (c.ref.urlHash == ref.urlHash || c.ref.fileSize == ref.fileSize) { known = true; continue; }
                    if (first == null && sp207Same(c.stated, stated)) first = c.ref;
                }
                if (!known) seen.add(new Sp207Copy(ref, stated));
            }
            if (first == null || !sp207Taken.add(ep)) return null;
            String line = "sp207 own length ep=" + OneAheadSmallRef.sp45EpNum(ep) + " stated_s=" + Math.round(stated)
                    + " playing_s=" + Math.round(runTargetDur) + " copies=2 read_mb=" + first.fileSize / 1_000_000L;
            sp207Lines.add(line);
            safeLog(line);
            return first;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private EpisodeFeatures sp204OtherFamily(OneAheadPlanner.FilePlan fp, OneAheadPlanner.FileRef failed,
                                             ByteBudget budget, List<String> pins) {
        final String failure = lastRefFailure;
        final String noTrackBefore = lastNoTrackWant;
        String ep = null;
        OneAheadSmallRef.Entry before = null;
        boolean asked = false;
        try {
            if (sp87Replace == null || sp204Hold || fp == null || fp.ref == null || failed == null) return null;
            // (review) A copy without a link identity (stored features) is not among the trigger's rows: the
            // resolver could not tell its family, and would only ask the addons to answer "none".
            if (failed.urlHash == 0L) return null;
            ep = fp.ref.episodeId;
            if (ep == null || ep.equals(runTargetEpisodeId)) return null;
            if (cancelSeen || guard.isCancelled() || !OneAheadSmallRef.retryable(failure)) return null;
            if (sp69aBackedOff()) return null;
            String why = OneAheadSmallRef.retryWord(failure);
            OneAheadPlanner.FileRef fr;
            synchronized (sp204Lock) {
                if (sp204Asked.contains(ep) || sp204OtherUsed.get() >= SP204_MAX_OTHER_FAMILY) return null;
                sp204Asked.add(ep);
                sp204OtherUsed.incrementAndGet();
                before = smallRefs.get(ep);
                asked = true;
                try {
                    // SP-205: with the run's language when it is known.
                    if (runLang.isEmpty()) fr = sp87Replace.resolveUnreadable(ep, failed.urlHash);
                    else fr = sp87Replace.resolveUnreadable(ep, failed.urlHash, runLang);
                } catch (Throwable ignored) {
                    fr = null;
                }
            }
            if (cancelSeen || guard.isCancelled()) {
                sp204PutBack(ep, before);
                lastRefFailure = failure;
                lastNoTrackWant = noTrackBefore;
                return null;
            }
            if (fr == null || !(fr.durationSec > 0) || !ep.equals(fr.episodeId) || fr.urlHash == failed.urlHash
                    || (fr.fileSize == failed.fileSize && fr.headHash == failed.headHash)) {
                sp204PutBack(ep, before);
                sp204Log("sp204 other-family ep=" + OneAheadSmallRef.sp45EpNum(ep) + " after=" + why
                        + " from_mb=" + failed.fileSize / 1_000_000L + " result=none");
                lastRefFailure = failure;
                lastNoTrackWant = noTrackBefore;
                return null;
            }
            // The resolver installs the new copy's chain for this episode; a resolver that installs none still gets
            // an entry, so that later passes over the episode start on the new copy and not on the refused one.
            OneAheadSmallRef.Entry now = smallRefs.get(ep);
            if (now == null || now == before) {
                now = new OneAheadSmallRef.Entry(before == null ? 1 : before.rows, () -> null);
                smallRefs.put(ep, now);
            }
            now.resolved = new OneAheadSmallRef.Step(fr, true, fr.fileSize);
            sp204Log("sp204 other-family ep=" + OneAheadSmallRef.sp45EpNum(ep) + " after=" + why
                    + " from_mb=" + failed.fileSize / 1_000_000L + " to_mb=" + fr.fileSize / 1_000_000L);
            if (!isLightRef(fr)) setIntroSearch(false, -1L);
            EpisodeFeatures r = obtain(fp, budget, pins);
            if (r == null) {
                String second = lastRefFailure;
                sp204PutBack(ep, before);
                sp204Log("sp204 other-family ep=" + OneAheadSmallRef.sp45EpNum(ep) + " result=read-failed why="
                        + OneAheadSmallRef.retryWord(second));
                // (review) The caller judges the neighbour by the ORIGINAL copy's failure (its drop counters, its
                // 'ref ep=' line name that copy), not by what the replacement died of.
                lastRefFailure = failure;
                lastNoTrackWant = noTrackBefore;
            }
            return r;
        } catch (Throwable ignored) {
            if (asked) sp204PutBack(ep, before);
            lastRefFailure = failure;
            lastNoTrackWant = noTrackBefore;
            return null;
        }
    }

    /** SP-204b: the episode's chain as it was before the question (none before: none again). Never throws. */
    private void sp204PutBack(String episodeId, OneAheadSmallRef.Entry before) {
        try {
            if (episodeId == null) return;
            if (before != null) smallRefs.put(episodeId, before);
            else smallRefs.remove(episodeId);
        } catch (Throwable ignored) {
            // The job goes on with what is in hand.
        }
    }

    private void sp204Log(String line) {
        sp204Lines.add(line);
        safeLog(line);
    }

    /** Remembers the stated duration of each reference read once the target is in hand (startRunLang sets the target's). */
    private EpisodeFeatures noteDuration(EpisodeFeatures r) {
        // The target anchors the run (its own read measures the duration): only references are guarded.
        if (r != null && (runTargetEpisodeId == null || !runTargetEpisodeId.equals(r.id))
                && sp66IsClip(r, runTargetDur, "drop")) return null; // SP-66 final guard: a slipped clip never joins detection
        if (r != null && r.duration > 0 && runTargetDur > 0) readRefDur.add(r.duration);
        return r;
    }

    /**
     * True when the cached head covers what this plan asks for: the plan's first slice end is the
     * wanted head end (FULL and first-read slices start at 0, an extension slice ends at the
     * extended length), with 5 s of slack for meta vs measured duration drift. A tail-only plan
     * does not care about the head, and a head that already reaches the file end cannot grow.
     */
    static boolean headLengthOk(OneAheadPlanner.FilePlan fp, EpisodeFeatures cached) {
        if (cached == null || cached.head == null) return false;
        if (fp.mode == OneAheadPlanner.Mode.TAIL) return true;
        if (cached.head.end() >= cached.duration - 0.5) return true;
        double need = fp.slices != null && !fp.slices.isEmpty() ? fp.slices.get(0)[1] : 0;
        if (need <= 0) need = OneAheadPlanner.headSec(fp.ref.durationSec);
        return cached.head.end() >= need - 5.0;
    }

    private EpisodeFeatures obtain(OneAheadPlanner.FilePlan fp, ByteBudget budget, List<String> pins,
                                   double expectDurSec, double gateSec) {
        String want = wantFor(fp.ref);
        String k = storedKeyFor(fp.ref);
        lastNoTrackWant = null;
        // SP-41e: the run's own first reads win over a second download: when this run already
        // fetched a head window covering the plan, reuse it instead of re-reading the same
        // head bytes (the feature store never holds head-only windows). Each window is kept
        // with its own offset, so an extension slice only satisfies its own range.
        // Copy under lock: a paired prefetch (SP-41e2) may stash while this consults.
        java.util.List<EpisodeFeatures> pieces;
        synchronized (sp41eHeads) {
            java.util.List<EpisodeFeatures> q = sp41eHeads.get(sp41eHeadKey(fp.ref));
            pieces = q == null ? null : new java.util.ArrayList<>(q);
        }
        if (pieces != null) for (EpisodeFeatures kept : pieces) {
            if (kept == null || kept.head == null) continue;
            // A head of unknown duration never satisfies a window (a prepare that could not
            // measure the file is not a complete read; the fast-pass reuse refuses it too).
            if (!(kept.duration > 0)) continue;
            if (kept.fileSize != fp.ref.fileSize
                    || (fp.ref.headHash != 0 && kept.headHash != fp.ref.headHash)
                    || !cachedLangOk(kept, want, fp.ref)) continue;
            if (expectDurSec > 0 && kept.duration > 0
                    && Math.abs(kept.duration - expectDurSec) > gateSec) continue;
            double from = fp.slices != null && !fp.slices.isEmpty() ? fp.slices.get(0)[0] : 0;
            // Exact window match: the caller may stitch the result onto the head it already
            // holds, so a merely overlapping piece (another offset) is never a substitute.
            boolean covers = fp.mode == OneAheadPlanner.Mode.TAIL ? kept.tail != null
                    : kept.tail == null && fp.mode == OneAheadPlanner.Mode.FULL ? false
                    : Math.abs(kept.head.offset - from) <= 0.5 && headLengthOk(fp, kept);
            if (covers) return withFinale(kept, fp.ref);
        }
        features.pin(k); pins.add(k);
        EpisodeFeatures cached = features.load(k);
        if (cached == null) {
            // A language-fallback reference decoded on its main track sits under the decoded
            // language, not under the run or viewer key: reuse it when it is this file instead
            // of re-reading it every run. A language-unknown entry stays for no-language runs
            // only; a mismatch is ignored (the fetch below re-derives the file, as before).
            String ak = features.keyForEpisode(fp.ref.episodeId);
            if (ak != null && !ak.equals(k)) {
                EpisodeFeatures other = features.load(ak);
                if (other != null && other.fileSize == fp.ref.fileSize
                        && (fp.ref.headHash == 0 || other.headHash == fp.ref.headHash)
                        && !TrackChooser.normalize(other.language).isEmpty()
                        && cachedLangOk(other, want, fp.ref)) {
                    features.pin(ak);
                    pins.add(ak);
                    cached = other;
                }
            }
        }
        EpisodeFeatures shortCached = null; // right file, head shorter than this plan: the fallback below
        if (cached != null) {
            // Identity is part of the key, but never trust a file that disagrees with the plan.
            // A language run reuses its own decode or the viewer's (cross-language compare).
            boolean identityOk = cached.fileSize == fp.ref.fileSize
                    && (fp.ref.headHash == 0 || cached.headHash == fp.ref.headHash)
                    && cachedLangOk(cached, want, fp.ref);
            // The cache key has no window component, but the stored head Track records its own
            // length: a shorter cached head never satisfies a longer request, and SP-67c S1
            // prefix heads (< firstHeadSec) are never reused from FeatureStore by later episodes.
            boolean shortDiskRef = !isSameEpisodeTarget(fp.ref) && sp67cS1IsShortHead(cached);
            if (identityOk && !shortDiskRef && headLengthOk(fp, cached)) return withFinale(cached, fp.ref);
            if (!identityOk) {
                lastRefFailure = "cache-mismatch";
                return null;
            }
            // Cache-only reference with no stream URL (urlHash == 0): nothing can be
            // fetched to upgrade a shorter head, so return the stored features
            // immediately without falling through to an impossible fetch
            // (cancel-aware: a cancelled run gets nothing). Same-episode
            // target/proxy rows (episodeId == run target) must still be probed:
            // tryProxy stamps the target runtime onto the proxy plan, and the
            // fast pass reads the proxy before any duration is known; empty-URL
            // HttpRangeSource fast-fail prevents any stall (TT-12: zerourl proxy
            // vs SP-12 cache-only refs, which are other episodes).
            if (!shortDiskRef && !isSameEpisodeTarget(fp.ref) && fp.ref.cached && fp.ref.urlHash == 0) return shortHeadFallback(cached, fp.ref);
            // Right file, short head: fall through to the fetch, but a failed upgrade must not
            // lose the reference entirely (its tail is complete and its head still votes):
            // the stored features are the fallback, as before the length rule existed.
            if (!shortDiskRef) shortCached = cached;
        }
        // Cache-only reference with no stream URL and no cached entry: nothing can
        // be fetched, so fail fast without entering the fetch/demux machinery.
        // Same-episode target/proxy rows still probe (see above; TT-12).
        if (!isSameEpisodeTarget(fp.ref) && fp.ref.cached && fp.ref.urlHash == 0) {
            lastRefFailure = "cache-miss";
            return shortHeadFallback(shortCached, fp.ref);
        }
        try {
            PlaybackGuard fetchGuard = fetchGuardFor(fp);
            EpisodeFeatures fresh = expectDurSec > 0 ? fetcher.fetch(fp, budget, fetchGuard, expectDurSec, gateSec)
                    : fetcher.fetch(fp, budget, fetchGuard);
            if (fresh == null) { lastRefFailure = "fetch-null"; return shortHeadFallback(shortCached, fp.ref); }
            // The key follows the decoded language, never the request: a decode in another
            // language (the default-flag fallback) is stored under its own language.
            String heard = TrackChooser.normalize(fresh.language);
            String sk = heard.isEmpty() ? OneAheadStores.key(fp.ref.episodeId, fp.ref.fileSize, fp.ref.headHash)
                    : OneAheadStores.key(fp.ref.episodeId, fp.ref.fileSize, fp.ref.headHash, heard);
            if (!sk.equals(k)) { features.pin(sk); pins.add(sk); }
            // A one-window fetch (heads-first phase) or short prefix (< firstHeadSec) is never cached.
            if (fresh.head != null && fresh.tail != null && !sp67cS1IsShortHead(fresh)) features.save(sk, fresh);
            // SP-41e: keep the first reads for the run so a second request for a covered window
            // reuses them (see the consult above); a cancelled run keeps nothing.
            if (!cancelSeen && fresh.head != null) {
                synchronized (sp41eHeads) {
                    java.util.List<EpisodeFeatures> kept = sp41eHeads.get(sp41eHeadKey(fp.ref));
                    if (kept == null) {
                        kept = new java.util.ArrayList<>(2);
                        sp41eHeads.put(sp41eHeadKey(fp.ref), kept);
                    }
                    if (kept.size() < 4) kept.add(fresh);
                }
            }
            return fresh;
        } catch (DemuxException e) {
            if (e.kind == DemuxException.Kind.CANCELLED) cancelSeen = true;
            // Messages never contain a URL (see DemuxException): kind plus detail names the failure.
            String detail = e.getMessage() == null ? "" : e.getMessage().replace('\n', ' ').replace('\r', ' ');
            if (detail.length() > 80) detail = detail.substring(0, 80);
            lastRefFailure = (e.kind == null ? "DemuxException" : e.kind.name()) + ":" + detail;
            if (e.kind == DemuxException.Kind.NO_TRACK && !want.isEmpty()) lastNoTrackWant = want;
            if (e.kind == DemuxException.Kind.RATE_GATE) {
                safeLog(OneAheadSmallRef.sp41eCopyLine(fp.ref.episodeId,
                        OneAheadSmallRef.realMbPerMin(fp.ref.fileSize, fp.ref.durationSec), "abort-rate"));
            }
            return shortHeadFallback(shortCached, fp.ref);
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            lastRefFailure = e.getClass().getSimpleName();
            return shortHeadFallback(shortCached, fp.ref);
        }
    }

    /** The short-head stored features when their upgrade fetch failed; null when there are
     * none or the run is cancelled (a cancelled run must not be handed work to continue). */
    private EpisodeFeatures shortHeadFallback(EpisodeFeatures shortCached, OneAheadPlanner.FileRef ref) {
        return shortCached == null || cancelSeen ? null : withFinale(shortCached, ref);
    }

    /** True when the row belongs to the episode this run is for (target or same-episode proxy). */
    private boolean isSameEpisodeTarget(OneAheadPlanner.FileRef ref) {
        return ref != null && runTargetEpisodeId != null && runTargetEpisodeId.equals(ref.episodeId);
    }

    /** Self-test seam (SP-106 budget lines): sees each runner line; always null on the device. */
    static volatile java.util.function.Consumer<String> logTapForTest;

    private static void safeLog(String msg) {
        java.util.function.Consumer<String> tap = logTapForTest;
        if (tap != null) try { tap.accept(msg); } catch (Throwable ignored) { /* the test's problem */ }
        try { android.util.Log.i(TAG, msg); } catch (Throwable ignored) { /* PC tests have no Log */ }
    }

    private void noteCancel(String step, long startMs) {
        long ms = Math.max(0L, System.currentTimeMillis() - startMs);
        safeLog("cancel seen in=" + step + " after_ms=" + ms);
    }

    private EpisodeFeatures withFinale(EpisodeFeatures e, OneAheadPlanner.FileRef ref) {
        // The caller's finale flag for this episode wins over whatever the cache recorded.
        String want = wantFor(ref);
        if (e.finale == ref.finale && e.language != null
                && (ref.language == null || ref.language.equals(e.language))) return e;
        if (e.finale == ref.finale && e.language != null) {
            if (want.isEmpty() || TrackChooser.normalize(e.language).equals(want)) return e;
        }
        return new EpisodeFeatures(e.id, e.fileSize, e.headHash,
                e.language != null ? e.language : ref.language, e.duration, e.audioEnd, ref.finale, e.head, e.tail,
                e.langRule, e.eof);
    }

    /** Pause rule: yield while the player needs the machine; cancellation aborts. */
    private void awaitPlayback() {
        long startMs = System.currentTimeMillis();
        while (guard.shouldPause() && !guard.isCancelled()) {
            try { Thread.sleep(250); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
        }
        if (guard.isCancelled()) noteCancel("yield", startMs);
    }

    /**
     * SP-63 stop-not-yield: the playing intro search is hopeless only when all three hold:
     * (a) no extension room (the head geometry, the per-job extension byte cap, or the step
     * gate already refuses the next step); (b) the playhead is past the reachable end (the next
     * extension read's end minus the head-end margin; an unknown playhead falls back to elapsed
     * wall time since stream pick, exactly like the step gate, and stays early when both are
     * unknown); (c) the references drained. Pure; the caller also requires a queued same-show
     * next job. Returns the why token for the stop line, or null to keep searching.
     */
    static String sp63HopelessWhy(boolean canExtend, boolean stepGateAllows, boolean stepCapped,
                                  long playheadMs, long streamPickMs, long nowMs,
                                  double durationSec, double headEndSec, boolean refsDrained) {
        if (!(durationSec > 0) || !(headEndSec > 0)) return null;
        String aSub;
        if (!canExtend) aSub = "noroom";
        else if (stepCapped) aSub = "cap";
        else if (!stepGateAllows) aSub = "gate";
        else return null;
        boolean allowLate = OneAheadPlanner.nextHeadSec(durationSec, headEndSec)
                > OneAheadPlanner.HEAD_EXTENDED_SEC;
        double limit = sp39ReadLimit(durationSec, headEndSec, allowLate);
        double effSec;
        if (playheadMs >= 0) effSec = playheadMs / 1000.0;
        else {
            long elapsed = streamPickMs > 0 ? nowMs - streamPickMs : 0L;
            if (elapsed < 0) elapsed = 0L;
            effSec = elapsed / 1000.0;
        }
        if (!(effSec > limit - OneAheadPlanner.HEAD_END_MARGIN_SEC)) return null;
        if (!refsDrained) return null;
        return "a:" + aSub + "+b:past+c:drained";
    }

    /** SP-62 fix: true only on proven end-of-file. The read must have reached the file's
     * last bytes (eof: byte offset at fileSize or demuxer end-of-stream; a bounded 240 s
     * head read that stopped at its own limit never counts), the decoded audio must end
     * before 300 s, and before half of min(stated container duration, target/episode
     * runtime). A wrong header or multi-part total alone never drops; unsure keeps (false). */
    static boolean sp62Truncated(double audioEnd, double stated, boolean eof, double targetDur) {
        if (!eof) return false;
        if (!(audioEnd > 0) || !Double.isFinite(audioEnd)) return false;
        if (!(stated > 0) || !Double.isFinite(stated)) return false;
        if (!(audioEnd < 300.0)) return false;
        double eff = stated;
        if (targetDur > 0 && Double.isFinite(targetDur)) eff = Math.min(stated, targetDur);
        if (!(eff > 0) || !Double.isFinite(eff)) return false;
        return audioEnd < 0.5 * eff;
    }

    /** Object form: the EOF proof rides on the features (fail open when unknown). */
    static boolean sp62Truncated(EpisodeFeatures r, double targetDur) {
        if (r == null) return false;
        return sp62Truncated(r.audioEnd, r.duration, r.eof, targetDur);
    }

    /** SP-66 final guard: a fetched reference that is NOT AN EPISODE never joins detection (logged once here). */
    private boolean sp66IsClip(EpisodeFeatures r, double targetDur, String action) {
        double anchor = OneAheadGate.refAnchorDurationSec(planRuntimeSec, targetDur);
        if (r != null && OneAheadSmallRef.sp66NotEpisode(r.duration, anchor)) {
            safeLog(OneAheadSmallRef.sp66Line("ref:" + OneAheadSmallRef.sp45EpNum(r.id), "duration",
                    r.duration, r.fileSize, OneAheadSmallRef.sp66Want(anchor), action));
            lastRefFailure = "DURATION_GATE:sp66-not-episode"; // SP-69a counts clip drops via this word (nets unchanged)
            return true;
        }
        return false;
    }

    // ---- SP-312: compact (~4 KB) dual-edge audio-proof cross-release anchor -------------

    /** SP-353: the one log line of an anchor not saved. */
    static String sp353Line(String videoId, double start, double end, String why) {
        return String.format(java.util.Locale.US, "sp353 anchor not saved vid=%s intro=%.1f-%.1f why=%s", videoId, start, end, why);
    }

    /**
     * SP-353 (TV 12-19, Demon Slayer S1E3): a span whose references disagree on an edge by more than EARLY_STOP_EDGE_TOL
     * (the job's own tight-span test, tightIntro) is cut to the innermost edges: it may be only part of the opening
     * (members 86.7-124.3 / 55.3-124.4 / 55.3-124.3 gave 86.7-123.7). Such a span saves no anchor: an anchor is
     * re-published before any search on every later job of the episode. A whole span saves as before. Pure.
     */
    static boolean sp353Partial(Detector.Segment s) {
        return s != null && (s.spreadStart > EARLY_STOP_EDGE_TOL || s.spreadEnd > EARLY_STOP_EDGE_TOL);
    }

    /** SP-354: the opening (CR-3: or the credits, by the segment's type) of a final result is the detector's own and its segment has no edge spread (SP-353). Pure. */
    static boolean sp354Tight(OneAheadResult fin, Detector.Segment src) {
        if (src != null && !sp353Partial(src)) for (OneAheadResult.Segment s : fin.segments)
            if (("credits".equals(src.type) ? "credits" : "intro").equals(s.type)) return OneAheadResult.SOURCE.equals(s.source);
        return false;
    }

    /** SP-353 (review): the segment that decides the direct path's anchor: a kept early span stands only when the full
     * run did not find an edge spread (its innermost edges then say the kept span may be partial too). Pure. */
    static Detector.Segment sp353AnchorSource(boolean keepEarly, Detector.Segment early, Detector.Segment fin) {
        return keepEarly && !sp353Partial(fin) ? early : fin;
    }

    private void sp312SaveIntroAnchor(String videoId, Track head, OneAheadResult res, double durationSec,
                                      Detector.Segment src) {
        if (videoId == null || videoId.isEmpty() || head == null || res == null) return;
        for (OneAheadResult.Segment s : res.segments) {
            if (s != null && "intro".equals(s.type) && !s.provisional) {
                // SP-353: the stored intro must be the detector segment it came from (else unknown: no anchor), and whole
                boolean same = src != null && Math.abs(src.start - s.start) <= 1.0 && Math.abs(src.end - s.end) <= 1.0;
                if (!OneAheadResult.THEME.equals(s.source) && (!same || sp353Partial(src))) {
                    safeLog(sp353Line(videoId, s.start, s.end, same ? "partial" : "no-source"));
                    return;
                }
                AudioAnchor.Anchor anc = AudioAnchor.encode(head, s.start, s.end, durationSec);
                if (anc != null) anchors.save(videoId, anc);
                return;
            }
        }
    }

    void sp312SaveProxyAnchor(String videoId, EpisodeFeatures pFeat,
                              OneAheadResult mapped, Detector.Result proxyFound) {
        if (videoId == null || videoId.isEmpty() || pFeat == null || pFeat.head == null
                || mapped == null || proxyFound == null) return;
        boolean mappedFromProxy = false;
        for (OneAheadResult.Segment s : mapped.segments) {
            if (s != null && "intro".equals(s.type) && !s.provisional
                    && OneAheadResult.SOURCE.equals(s.source)) {
                mappedFromProxy = true;
                break;
            }
        }
        if (!mappedFromProxy) return;
        for (Detector.Segment s : proxyFound.segments) {
            if (s != null && "intro".equals(s.type)) {
                if (sp353Partial(s)) { safeLog(sp353Line(videoId, s.start, s.end, "partial")); return; } // SP-353
                AudioAnchor.Anchor anc = AudioAnchor.encode(pFeat.head, s.start, s.end, pFeat.duration);
                if (anc != null) anchors.save(videoId, anc);
                return;
            }
        }
    }

    private Outcome sp312TryAnchorAlign(OneAheadPlanner.FileRef target, String showId,
                                        OneAheadPlanner.Usage usage, String day, String attemptKey) throws IOException {
        if (target == null || target.videoId == null || target.videoId.isEmpty()
                || cancelSeen || guard.isCancelled() || sp54bCancelled()) return null;
        if (hasIntroAnswer(target)) return null;
        if (planner.targetOnlyRefusal(target, usage) != null) return null;
        AudioAnchor.Anchor anc = anchors.load(target.videoId);
        if (anc == null) return null;

        double maxHead = target.durationSec > 0 && Double.isFinite(target.durationSec)
                ? OneAheadPlanner.headSec(target.durationSec) : AudioAnchor.MAX_TARGET_HEAD_SEC;
        double win = Math.min(Math.max(240.0, anc.introEndSec + 90.0), Math.max(240.0, maxHead));
        if (target.durationSec > 0 && Double.isFinite(target.durationSec)) {
            win = Math.min(win, target.durationSec);
        }
        OneAheadPlanner.FilePlan hp = OneAheadPlanner.seasonHeadPlan(
                OneAheadPlanner.price(target, OneAheadPlanner.Mode.FULL), win);
        ByteBudget dayBudget = new ByteBudget(OneAheadPlanner.DAY_CAP, usage.bytesToday, null);
        List<ByteBudget> budgets = new ArrayList<>();
        List<String> pins = new ArrayList<>();
        EpisodeFeatures feat = null;
        boolean fromLiveHead = false;
        long expMs = playingEpisode ? playingIntroExpMs(win, anc.introEndSec) : -1L;
        if (playingEpisode) {
            playingHeadsPhase = true;
            if (expMs >= 0) setIntroSearch(true, expMs, "anchor-head");
        }
        try {
            if (playingEpisode) {
                feat = sp308ObtainWithLiveHead(hp, win, budgets, dayBudget, pins);
                if (feat != null) fromLiveHead = true;
            }
            if (feat == null && !cancelSeen && !guard.isCancelled() && !sp54bCancelled()) {
                // SP-312b: never pull >60 MB directly from a huge 4K/remux playing file;
                // check local feature cache first, else defer to tryProxy's tiny stand-in.
                long estHeadBytes = (target.fileSize > 0 && target.durationSec > 0 && Double.isFinite(target.durationSec))
                        ? (long) (target.fileSize * Math.min(1.0, win / target.durationSec))
                        : target.fileSize;
                EpisodeFeatures cached = features.load(OneAheadStores.key(target.episodeId, target.fileSize, target.headHash));
                if (cached != null && cached.head != null && cached.head.end() >= Math.min(win, anc.introEndSec + 10.0) - 1.0) {
                    feat = cached;
                } else if (estHeadBytes <= 60_000_000L) {
                    feat = obtain(hp, newFileBudget(dayBudget, budgets), pins);
                } else {
                    safeLog("sp312 anchor-defer est_mb=" + (estHeadBytes / 1_000_000L) + " why=too-big");
                }
            }
        } finally {
            if (playingEpisode) {
                playingHeadsPhase = false;
                if (expMs >= 0) setIntroSearch(false, -1L);
            }
            for (String k : pins) features.unpin(k);
        }
        long usedBytes = used(budgets);
        if (usedBytes > 0) {
            attempts.addBytes(day, usedBytes);
            usage.bytesToday = attempts.bytesToday(day);
        }
        if (cancelSeen || guard.isCancelled() || sp54bCancelled()) {
            return noTimes("cancelled", budgets);
        }
        if (feat == null || feat.head == null) return null;

        AudioAnchor.Match m = AudioAnchor.align(feat.head, anc);
        if (m == null) {
            // Preserve the fetched head so normal detection reuses it with zero wasted bytes.
            if (fastHead == null) {
                fastHead = feat;
                fastHeadFromLiveHead = fromLiveHead;
                fastHeadWant = wantFor(target);
                fastHeadChannels = target.channels();
            }
            return null;
        }
        if (sp54bCancelled()) return noTimes("cancelled", new ArrayList<ByteBudget>());
        double dur = feat.duration > 0 ? feat.duration : target.durationSec;
        long fSize = feat.fileSize > 0 ? feat.fileSize : target.fileSize;
        long fHash = feat.headHash != 0 ? feat.headHash : target.headHash;
        OneAheadResult res = new OneAheadResult(target.videoId, fSize, fHash, OneAheadResult.DETECTOR_VERSION);
        res.fileDurationSec = dur;
        res.segments.add(new OneAheadResult.Segment(
                "intro", m.startSec, m.endSec, false, OneAheadResult.SOURCE, 1, false, false));
        attempts.mark(attemptKey, showId == null ? "" : showId, day);
        results.save(finalMerged(res));
        finalStoredThisRun = true;
        attempts.markDone(attemptKey, day);
        if (feat.language != null && !feat.language.isEmpty()) {
            rememberDetectorLang(showId, target, feat.language);
        }
        safeLog("sp312 anchor-align " + m.toString());
        if (deferTextScan) {
            cr19DeferPending(target, dur);
            return new Outcome(Status.DONE, "anchor", res, usedBytes, 0);
        }
        List<ByteBudget> tb = new ArrayList<>();
        maybeTextScan(target, dur, day, tb,
                new ByteBudget(OneAheadPlanner.DAY_CAP, attempts.bytesToday(day), null));
        return new Outcome(Status.DONE, "anchor", res, usedBytes + used(tb), 0);
    }

    /**
     * SP-312b: aligns a saved ~4 KB episode anchor against the tiny stand-in's head (pFeat.head)
     * and maps to the big playing target via a single sp41x/window lock, avoiding both huge direct
     * 4K reads and all neighbor episode downloads.
     */
    private Outcome sp312TryProxyAnchorAlign(OneAheadPlanner.FileRef target, EpisodeFeatures pFeat,
                                             String showId, OneAheadPlanner.Usage usage,
                                             String day, String attemptKey,
                                             List<ByteBudget> fileBudgets, ByteBudget dayBudget) throws IOException {
        if (target == null || target.videoId == null || target.videoId.isEmpty()
                || pFeat == null || pFeat.head == null || windows == null
                || cancelSeen || guard.isCancelled() || sp54bCancelled()) return null;
        if (hasIntroAnswer(target)) return null;
        double pDur = pFeat.duration > 0 ? pFeat.duration : pFeat.head.end();
        double tDur = target.durationSec > 0 ? target.durationSec : pDur;
        if (pDur > 0 && tDur > 0 && Math.abs(pDur - tDur) > OneAheadProxy.DURATION_GATE_S) return null;
        AudioAnchor.Anchor anc = anchors.load(target.videoId);
        if (anc == null) return null;

        AudioAnchor.Match pm = AudioAnchor.align(pFeat.head, anc);
        if (pm == null) return null;

        double headStart = pFeat.head.offset;
        double headEnd = pFeat.head.end();
        if (headEnd - headStart < OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S) return null;

        // Prefer early heard window (sp41x LiveEar saves 0..20 s immediately -> 0 HTTP bytes from 4K file),
        // falling back to the intro start window if the early window doesn't lock.
        double[] noms = new double[]{
                Math.max(headStart + OneAheadProxy.SEARCH_S, Math.min(10.0, headEnd - OneAheadProxy.WIN_S - OneAheadProxy.SEARCH_S)),
                Math.max(headStart + OneAheadProxy.SEARCH_S, Math.min(pm.startSec, headEnd - OneAheadProxy.WIN_S - OneAheadProxy.SEARCH_S))
        };
        OneAheadProxy.Lock lock = null;
        Correlator corr = new Correlator();
        for (int i = 0; i < noms.length; i++) {
            if (i == 1 && Math.abs(noms[1] - noms[0]) < 2.0) break;
            float[] tWin;
            try {
                tWin = fetchTargetWindow(target, noms[i], OneAheadProxy.WIN_S,
                        newFileBudget(dayBudget, fileBudgets), guard);
            } catch (DemuxException e) {
                if (e.kind == DemuxException.Kind.CANCELLED) {
                    cancelSeen = true;
                    return noTimes("cancelled", fileBudgets);
                }
                continue;
            }
            if (tWin == null) continue;
            float[] pSearch = OneAheadProxy.slice(pFeat.head, noms[i] - OneAheadProxy.SEARCH_S,
                    OneAheadProxy.WIN_S + 2 * OneAheadProxy.SEARCH_S);
            OneAheadProxy.Lock cand = OneAheadProxy.alignOne(corr, tWin, noms[i],
                    pSearch, noms[i] - OneAheadProxy.SEARCH_S);
            if (cand != null && cand.ok) {
                lock = cand;
                break;
            }
        }
        if (cancelSeen || guard.isCancelled() || sp54bCancelled()) {
            return noTimes("cancelled", fileBudgets);
        }
        if (lock == null || !lock.ok) return null;

        double mappedStart = Math.max(0.0, Math.min(pm.startSec + lock.offset, tDur));
        double mappedEnd = Math.max(0.0, Math.min(pm.endSec + lock.offset, tDur));
        if (mappedEnd - mappedStart < AudioAnchor.MIN_INTRO_SEC) return null;

        OneAheadResult res = new OneAheadResult(target.videoId, target.fileSize, target.headHash,
                OneAheadResult.DETECTOR_VERSION);
        res.fileDurationSec = tDur;
        res.segments.add(new OneAheadResult.Segment(
                "intro", mappedStart, mappedEnd, false, OneAheadResult.SOURCE, 1, false, false));
        attempts.mark(attemptKey, showId == null ? "" : showId, day);
        results.save(finalMerged(res));
        finalStoredThisRun = true;
        attempts.markDone(attemptKey, day);
        if (pFeat.language != null && !pFeat.language.isEmpty()) {
            rememberDetectorLang(showId, target, pFeat.language);
        }
        safeLog(String.format(java.util.Locale.US,
                "sp312 anchor-align via=proxy start=%.2f end=%.2f shift=%.2f map_shift=%.2f sncc=%.2f encc=%.2f anc_b=%d",
                mappedStart, mappedEnd, pm.shiftSec, lock.offset, pm.startNcc, pm.endNcc, pm.anchorBytes));
        return new Outcome(Status.DONE, "anchor-proxy", res, used(fileBudgets), 0);
    }

}
