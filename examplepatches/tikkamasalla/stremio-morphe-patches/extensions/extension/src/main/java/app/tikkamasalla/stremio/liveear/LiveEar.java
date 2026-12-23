package app.tikkamasalla.stremio.liveear;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;

import app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard;
import app.tikkamasalla.stremio.introskip.IntroSkipBridge;
import app.tikkamasalla.stremio.introskip.IntroSkipPrefs;
import app.tikkamasalla.stremio.oneahead.EpisodeFeatures;
import app.tikkamasalla.stremio.oneahead.LiveHeadCache;
import app.tikkamasalla.stremio.oneahead.OneAheadStores;
import app.tikkamasalla.stremio.oneahead.OneAheadTrigger;
import app.tikkamasalla.stremio.oneahead.PlaybackGovernor;
import app.tikkamasalla.stremio.oneahead.Sp41xHeard;
import app.tikkamasalla.stremio.oneahead.Track;
import app.tikkamasalla.stremio.oneahead.demux.AudioDecoder;
import app.tikkamasalla.stremio.oneahead.demux.AppFfmpegDecoder;
import app.tikkamasalla.stremio.oneahead.demux.DemuxException;
import app.tikkamasalla.stremio.oneahead.demux.MonoDownsampler;
import app.tikkamasalla.stremio.oneahead.demux.PcmAudioDecoder;
import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class LiveEar {
    static final String TAG = "OneAhead";
    static final long FIFO_CAP = 12L * 1024 * 1024;
    /** Low mark for cap-shed hysteresis: once FIFO_CAP is crossed, shed newest until drained here. */
    static final long FIFO_LOW_MARK = FIFO_CAP / 2;
    /** Queue size above which speed pacing steps aside (kept at 3 MiB when FIFO_CAP grew to 12 MiB). */
    static final long PACE_FIFO_FAST_BYTES = 3L * 1024 * 1024;
    // ---- SP-127: a full queue must not punch a hole into the head ---------------------------------
    // TV round ZTb: the player loads its buffer at about 15 times play speed, and FLAC is big (5.1 FLAC
    // 165 KB/s, 24-bit stereo 147 KB/s), so FIFO_CAP was reached with only 76-89 s of sound queued while
    // the listener was still in its first seconds. Every sample that arrived until the queue had drained
    // to FIFO_LOW_MARK was dropped: 37-48 s of sound, each time inside the opening (Mushi-Shi S1E5
    // 88.8-137.3 s, S1E2 76.9-118.8 s, Future Diary S1E2 85.3-122.2 s, S1E5 86.8-119.1 s). The theme
    // matcher then never heard the song's end and the viewer sat through the opening. FIFO_CAP is a
    // memory bound, and it stays one for every track whose 12 MiB are minutes of sound. For a track
    // whose 12 MiB are less than FIFO_KEEP_US of sound the queue may grow to FIFO_HARD_CAP before
    // anything is dropped: the player never holds more than about 160 s ahead, so in practice
    // nothing of the head is dropped any more. The box's app heap limit is 384 MB.
    /** Sound the queue keeps before the byte cap may drop anything (more than the player ever buffers ahead). */
    static final long FIFO_KEEP_US = 180_000_000L;
    /** Absolute bound of the queue in bytes, whatever the bitrate. */
    static final long FIFO_HARD_CAP = 32L * 1024 * 1024;
    /** Queue size at which a running drop ends (set when it starts: one run drops about FIFO_LOW_MARK bytes). */
    static long shedLowMark = FIFO_LOW_MARK;
    /**
     * Test seam: when 0 or more it replaces FIFO_KEEP_US (0 = the byte cap alone decides, as before SP-127). The
     * older drop tests reach the dropped state with a few seconds of big synthetic samples and set it to 0 once.
     */
    static long fifoKeepUsForTest = -1L;

    /**
     * SP-127: true when the queue is over FIFO_CAP only because the track is big, not because it holds
     * minutes of sound: it holds less than FIFO_KEEP_US (first queued sample to the arriving one, same
     * timeline) and stays under FIFO_HARD_CAP with the arriving sample. Caller holds LOCK.
     */
    private static boolean fifoKeepsHead(long arrivingUs, int arrivingLen) {
        if (fifoBytes + arrivingLen > FIFO_HARD_CAP) return false;
        Sample first = fifo.peekFirst();
        if (first == null) return true;
        long spanUs = arrivingUs - first.timeUs;
        long keepUs = fifoKeepUsForTest >= 0 ? fifoKeepUsForTest : FIFO_KEEP_US;
        return spanUs >= 0 && spanUs < keepUs;
    }
    static final long SEEK_JUMP_US = 1_000_000L;
    /**
     * A timestamp jump alone is not a seek (glitch bursts jump away and back within ms,
     * e.g. the Severance E-AC-3 run: 36+ flushes, no user seek). A candidate jump confirms
     * only after this many consecutive samples stay on the new timeline AND the cached
     * main-thread player position moved with it ({@link #seekConfirmed}).
     */
    static final int SEEK_CONFIRM_RUN = 3;
    /**
     * Jumps inside the first samples of a fresh target flush at once (startup transient:
     * the loader probes head/tail sparsely and the decoder holds no state yet).
     */
    static final int STARTUP_SAMPLES = 4;
    static final long TAIL_PREROLL_US = 2_000_000L;
    static final long LOG_MS = 30_000L;
    static final long STALL_SWITCH_MS = 5_000L;
    static final long ORPHAN_FINALIZE_MS = 300_000L; // 5 min safety net only when queue is gone
    /** RL-15: an identified listener that decoded nothing this long after its start gives up. */
    static final long NO_DECODE_GIVE_UP_MS = 10_000L;
    static final int BUFFER_FLAG_KEY_FRAME = 1;
    static final int BUFFER_FLAG_FIRST_SAMPLE = 1 << 27; // 0x08000000 in Media3 C
    static final int BUFFER_FLAG_ENCRYPTED = 1 << 30;    // 0x40000000 in Media3 C
    static final int RESULT_BUFFER_READ = -4;            // C.RESULT_BUFFER_READ

    static final Set<String> SUPPORTED = new HashSet<>(Arrays.asList(
            "audio/ac3", "audio/eac3", "audio/eac3-joc", "audio/mp4a-latm",
            "audio/flac", "audio/opus", "audio/vorbis", "audio/mpeg", "audio/raw"));
    /** DTS MIME names (AppFfmpegDecoder and Media3 MimeTypes.AUDIO_DTS / AUDIO_DTS_HD / AUDIO_DTS_EXPRESS). */
    static final Set<String> DTS_MIMES = new HashSet<>(Arrays.asList(
            "audio/vnd.dts", "audio/vnd.dts.hd", "audio/vnd.dts.hd;profile=lbr"));

    static boolean isSupported(String mime) {
        if (LiveEarCodec.isTrueHdMime(mime)) return false; // RL-20: never in-process TrueHD.
        return SUPPORTED.contains(mime)
                || (LiveEarCodec.isFfmpegMime(mime) && LiveEarCodec.canDecodeFfmpeg(mime));
    }

    static boolean isSupported(String mime, int pcmEncoding) {
        if (LiveEarCodec.isRawPcmMime(mime)) return PcmAudioDecoder.isSupportedEncoding(pcmEncoding);
        return isSupported(mime);
    }

    private LiveEar() {
    }

    // ---- test seam ----------------------------------------------------------
    public interface Settings {
        boolean lookaheadOn();
        boolean killSwitch();
        File filesDir();
        long positionMs();
        long durationMs();
        /** Drop the cached player position/duration of the previous item (no player call). */
        default void resetPlayerCache() { }
        /**
         * Wall time (ms) the cached position was read from the player; Long.MAX_VALUE when the
         * source is always current. A position older than the item's first sample is the
         * previous item's and proves nothing about this one.
         */
        default long positionStampMs() { return Long.MAX_VALUE; }
        /** {videoId, url, lengthSec, lang, channels, itemToken}. */
        String[] identity();
        /** {fileSize, headHash} or null. One small head read, never audio bytes. */
        long[] probeIdentity(String url);
        /** SP-121: the installed build ("" = unknown: the FFmpeg route's crash guard has no folder and the route stays off). */
        default String buildId() { return ""; }
    }

    static Settings settings = new AndroidSettings();

    public static void setSettings(Settings s) {
        settings = s;
    }

    public static boolean suppressThreadForTest;
    public static LiveEarCodec.Factory factoryOverride;

    static final class AndroidSettings implements Settings {
        private volatile Context app;
        // Main-thread refreshed cache: worker reads only volatiles, never calls the
        // player off its thread and never waits. Timestamp + playing flag allow
        // elapsed-time extrapolation while playing (bridge: player.isPlaying()).
        private volatile long cachedPosMs = -1;
        private volatile long cachedDurMs = -1;
        private volatile long cachedAtMs;
        private volatile boolean cachedPlaying;
        // One chain only (MainPollChain): the refresh re-posts itself once per second while a
        // target is active and the listener is not disabled; reads just kick it.
        private final MainPollChain pollChain = new MainPollChain(new MainPollChain.Scheduler() {
            @Override public boolean onMain() {
                Looper main = Looper.getMainLooper();
                return main != null && Looper.myLooper() == main;
            }
            @Override public boolean post(Runnable r) {
                Looper main = Looper.getMainLooper();
                return main != null && new Handler(main).post(r);
            }
            @Override public boolean postDelayed(Runnable r, long delayMs) {
                Looper main = Looper.getMainLooper();
                return main != null && new Handler(main).postDelayed(r, delayMs);
            }
        }, new MainPollChain.Gate() {
            @Override public boolean wanted() {
                // SP-19: poll while audio queues exist too, so the warm-up position
                // is fresh before the first target (old: target!=null only, pos stayed
                // -1 and posReady could never fire pre-target). Still one chain.
                // Lock-free (volatile reads only): never blocks a position read
                // that holds LOCK (positionCacheNeverBlocks pin).
                // CFX D7: pre-target polling also needs recent sample activity and
                // is bounded by the pre-target deadline in maybePostIdentityRefresh:
                // a stale activeQueue (browsing after playback, unsupported mime,
                // D5 starvation) must not wake the main thread forever.
                if (sessionDisabled) return false;
                if (LiveEar.target != null) return true;
                // CFX D4: bound pre-target polling by the deadline (after the
                // target!=null return so post-target polling can never be killed
                // by a stale stamp). MainPollChain kick also gates on wanted().
                long since = LiveEar.preTargetSinceMs;
                if (since != 0 && LiveEar.now() - since > ID_DEADLINE_MS) return false;
                if (LiveEar.activeQueue == null) return false;
                long last = LiveEar.lastSampleMs;
                if (last == 0) return false;
                return LiveEar.now() - last < 30_000L;
            }
        }, new Runnable() {
            @Override public void run() {
                long[] pd = IntroSkipBridge.liveEarPosition();
                boolean playing = IntroSkipBridge.liveEarIsPlaying();
                if (pd != null && pd.length >= 2) {
                    // Unknown stays unknown: a dying/loading session reports -1, and the
                    // previous item's position and duration must not outlive it.
                    cachedPosMs = pd[0] >= 0 ? pd[0] : -1;
                    cachedDurMs = pd[1] > 0 ? pd[1] : -1;
                    cachedPlaying = playing;
                    cachedAtMs = System.currentTimeMillis();
                }
            }
        });

        private Context ctx() {
            Context c = app;
            if (c != null) return c;
            try {
                Object t = Class.forName("android.app.ActivityThread")
                        .getMethod("currentActivityThread").invoke(null);
                c = (Context) t.getClass().getMethod("getApplication").invoke(t);
                if (c != null) app = c;
                return c;
            } catch (Throwable bad) {
                return null;
            }
        }

        /** Start the main-thread refresher if none is alive (one chain, see MainPollChain). Never waits, never holds LOCK. */
        private void maybePostMainPoll() {
            try {
                pollChain.kick();
            } catch (Throwable ignored) {
            }
        }

        /** Main-thread refreshes since the previous call (status line "mainpolls="). */
        long mainPollsSinceMark() {
            return pollChain.runsSinceMark();
        }

        @Override
        public long positionStampMs() {
            return cachedAtMs;
        }

        /** Forget the previous item's position and duration (session reset): unknown until the next poll. */
        @Override
        public void resetPlayerCache() {
            cachedPosMs = -1;
            cachedDurMs = -1;
            cachedPlaying = false;
            cachedAtMs = 0;
        }

        /** Test seam: deterministic extrapolation without touching the player. */
        static long extrapolateForTest(long posMs, long atMs, boolean playing, long nowMs) {
            if (posMs < 0) return posMs;
            if (!playing) return posMs;
            return posMs + Math.max(0, nowMs - atMs);
        }

        /** Test seam: preset the cache so the worker read path can be verified without a player. */
        void setCacheForTest(long posMs, long durMs, boolean playing, long atMs) {
            cachedPosMs = posMs;
            cachedDurMs = durMs;
            cachedPlaying = playing;
            cachedAtMs = atMs;
        }

        @Override
        public boolean lookaheadOn() {
            try {
                Context c = ctx();
                return c != null && IntroSkipPrefs.isOneAheadEnabled(c);
            } catch (Throwable bad) {
                return false;
            }
        }

        @Override
        public boolean killSwitch() {
            try {
                Context c = ctx();
                return c != null && new File(c.getFilesDir(), "live-ear.off").exists();
            } catch (Throwable bad) {
                return false;
            }
        }

        @Override
        public File filesDir() {
            try {
                Context c = ctx();
                return c == null ? null : c.getFilesDir();
            } catch (Throwable bad) {
                return null;
            }
        }

        private volatile String buildIdCache = "";
        private volatile long buildIdTriedMs;

        @Override
        public String buildId() {
            String b = buildIdCache;
            if (!b.isEmpty()) return b;
            long n = SystemClock.elapsedRealtime();
            if (buildIdTriedMs != 0 && n - buildIdTriedMs < 5_000L) return ""; // one package lookup per 5 s at most
            buildIdTriedMs = n;
            try {
                b = CreditsTextCrashGuard.buildId(ctx());
            } catch (Throwable bad) {
                b = "";
            }
            if (b == null) b = "";
            buildIdCache = b;
            return b;
        }

        @Override
        public long positionMs() {
            // Lock-free cached read: the worker never calls the player off its thread.
            // Refresh is posted at most once per second; extrapolate only while playing.
            try {
                maybePostMainPoll();
            } catch (Throwable ignored) {
            }
            long pos = cachedPosMs;
            if (pos < 0) return pos;
            try {
                if (cachedPlaying) {
                    long at = cachedAtMs;
                    if (at > 0) pos += Math.max(0, System.currentTimeMillis() - at);
                }
            } catch (Throwable ignored) {
            }
            return pos;
        }

        @Override
        public long durationMs() {
            // Lock-free cached read; refresh piggybacks on the position post.
            try {
                maybePostMainPoll();
            } catch (Throwable ignored) {
            }
            return cachedDurMs;
        }

        @Override
        public String[] identity() {
            try {
                return IntroSkipBridge.liveEarIdentity();
            } catch (Throwable bad) {
                return new String[]{"", "", "0", "", "0", ""};
            }
        }

        @Override
        public long[] probeIdentity(String url) {
            try {
                Context c = ctx();
                if (c == null || url == null || url.isEmpty()) return null;
                return OneAheadTrigger.probeIdentity(c, url);
            } catch (Throwable bad) {
                return null;
            }
        }
    }

    // ---- state ---------------------------------------------------------------
    static final Object LOCK = new Object();
    static final Object PCM_LOCK = new Object();
    static volatile boolean sessionDisabled;
    static volatile boolean gateOpen = true;
    static boolean offLogged;
    static boolean encLogged;
    static final Set<String> unsupportedLogged = new HashSet<>();
    static volatile String lastUnsupportedLine = "";
    static volatile int unsupportedLogCount;
    static final Map<Object, Queue> queues = new IdentityHashMap<>();
    static Object activeQueue;
    static volatile String selectedLang = "";
    /** Channel count of the player's selected audio track (0 = unknown); breaks ties between queues of one language. */
    static volatile int selectedCh;
    /** CFX D5: consecutive off-selection head samples dropped while a selected queue has samples (bounded; reset per target). */
    static int offSelDrops;
    /** CFX D7: wall ms of the first pre-target identity post (bounds the target==null branch to ID_DEADLINE_MS). */
    static volatile long preTargetSinceMs;
    /** Test seam: the last "live-ear track ..." / "live-ear start ..." line written (the stub Log records nothing). */
    static volatile String lastTrackLine = "";
    static volatile String lastStartLine = "";
    /** Test seam: the last "live-ear seek flush ..." / "live-ear flac resync ..." line written. */
    static volatile String lastSeekFlushLine = "";
    static volatile String lastFlacResyncLine = "";
    /** Test seam: the last periodic "live-ear ahead=..." status line written. */
    static volatile String lastStatusLine = "";
    /** Test seam: the last "sp77e ear ..." line written, null when none. */
    static volatile String lastSp77eLine = null;
    /** SP-77e: 1 Hz diagnostic for 30 s after prepare (target creation). */
    static final long SP77E_WINDOW_MS = 30_000L;
    static final long SP77E_INTERVAL_MS = 1_000L;
    /** Test seam: the last "rl15 listener gave up ..." line written, null when none. */
    static volatile String lastNoDecodeLine;
    static final ArrayDeque<Sample> fifo = new ArrayDeque<>();
    static int fifoBytes;
    /** Fallback PCM from the player (AU-06): raw bytes at source rate, drained via downsampler. */
    static final int PCM_FIFO_CAP = 512 * 1024;
    static final ArrayDeque<PcmFifoEntry> pcmFifo = new ArrayDeque<>();
    static int pcmFifoBytes;
    static long pcmFifoDropped;

    static final class PcmFifoEntry {
        final byte[] bytes;
        final int encoding;
        final int channels;
        final int sampleRate;
        final long ptsUs;
        PcmFifoEntry(byte[] bytes, int encoding, int channels, int sampleRate, long ptsUs) {
            this.bytes = bytes;
            this.encoding = encoding;
            this.channels = channels;
            this.sampleRate = sampleRate;
            this.ptsUs = ptsUs;
        }
    }
    static long droppedSamples;
    /** Split of droppedSamples (status log only): fifo overflow vs sample data missing from the pending ring. */
    static long droppedFifo;
    static long droppedPending;
    /** Cap-shed hysteresis state and per-reason counters (cap fields under LOCK; park/skip on worker). */
    static boolean shedCapActive;
    static boolean shedGapPending;
    static volatile boolean shedFlushPending;
    static long shedCapFrames;
    static long shedCapRuns;
    static long shedCapAudioUs;
    static long parkFrames;
    static long parkRuns;
    static long parkAudioUs;
    static long skipWindowFrames;
    /**
     * Bound of one queue's pending byte ring: FIFO_CAP + 1 MB = 7 MB of compressed audio (about
     * 90 s of 6 ch E-AC-3, minutes of stereo). Over it the OLDEST bytes go; the newest always
     * stay, and takeWithTailOffset aligns from the tail, so later samples still resolve.
     * Worst case is one such ring per audio queue that has not been trimmed by metadata, which
     * is the bound the old clear-everything guard had; a 32-bit process holds 7 MB easily.
     */
    static final int PENDING_CAP = 7 * 1024 * 1024;
    static int streamEpoch;
    /** SP-305: highest streamEpoch covered by finalizeRequested (LOCK-guarded), so tryAcceptIdentity blocks every target from a released epoch even if createTarget() runs after onRelease(). */
    static int finalizeEpoch = -1;
    /** Bumped by every player-side queue reset (SampleQueue.reset via {@link #onReset}). */
    static volatile long resetGen;
    static boolean finalizeRequested;
    /** Reason for the pending finalizeRequested ("release" retires item token; "player-error"/"same-item-reload" preserve same-item retry). */
    static String finalizeReason = "release";
    /** SP-305: bounded one-shot window for an in-place same-item playlist reload (e.g. MergingMediaSource subtitle attach). */
    static final long SAME_ITEM_RELOAD_MS = 5_000L;
    static long sameItemReloadMs;
    static String sameItemReloadPrefix = "";
    /** SP-305: LOCK-guarded session prefix latched by onRelease() for finalizeTarget() to verify on the worker thread. */
    static String finalizeReloadPrefix = "";
    static boolean warmedUp;
    static long warmFirstMs;
    static long warmFirstUs = -1;
    /** Whether the track of the running start-up wait decodes in-process (set with warmFirstUs). Worker thread. */
    static boolean warmInproc;
    /** SP-132: the mime the start-up wait was chosen for (re-chosen when the track to be decoded changes). */
    static String warmMime = "";
    /**
     * Longest the media-reset notification (main thread) waits for the worker to stop and release
     * the listener's decoder, so a new player never creates its decoders next to a live one.
     */
    static final long RELEASE_WAIT_MS = 250L;
    /** Opened by finalizeTarget as soon as the decoder is released (before any window save). */
    static volatile java.util.concurrent.CountDownLatch releaseGate;
    /** True while the worker is inside a Dolby decoder's release() (set and cleared under LOCK with the gate). */
    static volatile boolean dolbyReleasing;
    /** True while the worker creates a Dolby decoder (openDecoder: first start, flush recreate). */
    static volatile boolean dolbyOpening;
    /** The release latch the cap already ran out on, and when: later hooks of the same teardown skip the wait. */
    static volatile java.util.concurrent.CountDownLatch gateTimedOut;
    static volatile long gateTimedOutNs;
    static final long TEARDOWN_SPAN_MS = 3_000L;
    // ---- Dolby start gate (tv26): the vendor codec service died whenever a Dolby decoder and a
    // video decoder had a lifecycle event together. A NEW Dolby decoder therefore waits until the
    // new player has rendered its first frame plus a settle time (buffered samples stay queued,
    // like the 3 s warm-up), and stays shut for a quiet period after the player hit a codec error.
    // Non-Dolby decoders (AOSP software codecs, no crash in 19 switches) are never held.
    static final long DOLBY_SETTLE_MS = 1_500L;
    /** Without a first-frame signal (audio-only, hook missing) the hold ends this long after the reset. */
    static final long DOLBY_FIRST_FRAME_CAP_MS = 20_000L;
    /** After a player codec error no Dolby decoder opens for this long (fallback and retry window). */
    static final long DOLBY_ERROR_QUIET_MS = 180_000L;
    /** now() of the last media reset (new item), the last first frame, the last player codec error. */
    static volatile long itemResetMs, firstFrameMs, playerErrorMs;
    static final long WARMUP_MS = 3_000L;
    static final long WARMUP_US = 3_000_000L;
    static Thread worker;
    static boolean workerRunning;
    static Target target;

    // ---- same-process item switch (restart hold) + deferred template builds ----
    /** A first sample this close to file start after real progress means restart or new item. */
    static final long RESTART_HEAD_US = 5_000_000L;
    /** The old item must have this much file time behind it before a restart is suspect. */
    static final long RESTART_OLD_US = 60_000_000L;
    /** Longest a restart suspect waits for an identity answer before switching (safe default). */
    static final long RESTART_DECIDE_MS = 1_500L;
    static final int RESTART_HOLD_CAP = 8192;
    /** Compressed samples held while a restart suspect is decided (never decoded anywhere yet). */
    static final ArrayDeque<Sample> restartHold = new ArrayDeque<>();
    static Target restartHoldTarget;
    static long restartHoldMs;
    static long restartHoldIdSeq;
    static boolean restartReplaying;
    /** Test seam: restarts decided as an item switch / as a seek of the same item. */
    static int restartSwitches, restartSeeks;
    /** Template builds deferred past the next target's attach (run folded, worker thread). */
    static final ArrayDeque<BuildJob> pendingBuilds = new ArrayDeque<>();
    /** With no target attached, a queued build waits for this much sample silence first. */
    static final long IDLE_BUILD_SILENCE_MS = 5_000L;
    /** now() of the last audio sample seen (tap enqueue or decode); 0 = none yet. */
    static volatile long lastSampleMs;

    static final class BuildJob {
        File dir;
        String key, videoId, url;
        EpisodeFeatures features;
        boolean head;
        java.util.List<double[]> gaps;
        /** CR-2: aborted runs so far, and the episodes already compared without a common stretch (credits builds only). */
        int tries;
        final java.util.Set<String> compared = new java.util.HashSet<>();
    }
    /** CR-2: a credits build aborted this often is given up. */
    static final int BUILD_TRIES_MAX = 8;

    // ---- identity (bound to the playback item the samples belong to) --------------
    // The tap is ahead of the UI by design: the first samples of item B can reach the
    // worker before the bridge reports B as playing (or while it still reports A).
    // So a cached identity is NEVER accepted blindly. Every target carries the monotonic
    // sequence number from its creation (Target.seq); the refresher stamps the current
    // sequence into the cache when it reads the bridge (idSeq). Acceptance additionally
    // requires the cached duration to agree with the stream duration known to the tap
    // (cached player duration) within 2 percent when both are known, AND the item token
    // (session + media item + video id + url) to differ from the retired previous item:
    // same-duration consecutive episodes defeat the duration check alone (tv19 HxH
    // 1416 s x3). A stale read taken before the target started (idSeq < seq), reporting
    // the retired item, or disagreeing on duration is rejected and retried; saving
    // additionally requires the target's own accepted identity (save-time guard) plus
    // a duration re-check, so audio of B can never be stored under A's id.
    // The bridge only reports a resolved item (mediaIdentity equality, no dying
    // sessions) and retires its cache on session reset/close via onSessionMediaReset.
    // Decoding and buffering never wait for identity: the target is created from the
    // queue fields on the first sample and audio accumulates in a pending buffer until
    // identity is accepted (windows are built then and the backlog replays).
    static volatile String idVideo = "";
    static volatile String idUrl = "";
    static volatile String idLenSec = "0";
    static volatile String idLang = "";
    static volatile String idChannels = "0";
    /** Item token of the cached read (session + media item, 6th identity field when present). */
    static volatile String idToken = "";
    static volatile boolean idValid;
    /** Wall ms of the last successful identity-cache fill (freshness vs first format). */
    static volatile long idFilledMs;
    /** Wall ms of the first multi-language format seen while selection is unseeded. */
    static volatile long seedFirstFormatMs;
    /** Sequence stamped by the refresher run that filled the cache (see targetSeq). */
    static volatile long idSeq = -1;
    /** Count of refresher runs ever (a post-suspect read is fresh even at the same stamp). */
    static volatile long idReads;
    /**
     * Last finalized target's item token, video id and stream url. A cache read that
     * still reports the previous item after its target finalized (the tap is ahead of
     * the bridge by design) must never validate the next target — same-duration
     * consecutive episodes (HxH 1416 s x3) defeat the duration check alone.
     */
    static volatile String retiredToken = "";
    static volatile String retiredVideoId = "";
    static volatile String retiredUrl = "";
    static volatile long idLastPostMs;
    /** Main-thread refreshes actually posted for the current target (reset per target). */
    static volatile int idAttempts;
    /** Current target already printed the unavailable line (reset per target). */
    static volatile boolean idUnavailableLogged;
    /** Times the unavailable line fired (test seam: the Log shadow is a no-op, so count directly). */
    static volatile int idUnavailableLogCount;
    /** Monotonic target generation: bumped on every Target creation, read by the refresher. */
    static volatile long targetSeq;
    /** Retry schedule: every 2 s for the first 20 s of a target, then every 10 s, up to 2 min. */
    static final long ID_FAST_MS = 2_000L;
    static final long ID_FAST_WINDOW_MS = 20_000L;
    static final long ID_SLOW_MS = 10_000L;
    static final long ID_DEADLINE_MS = 120_000L;
    static final Runnable idRefresher = new Runnable() {
        @Override public void run() {
            try {
                // Stamp FIRST: the stamp must predate the read, so a read that started
                // before a newer target existed can never validate that target.
                long stamp = targetSeq;
                // CFX D1: clear before publishing fields, so a torn read cannot look valid.
                idValid = false;
                String[] id = settings.identity();
                String vid = id != null && id.length > 0 && id[0] != null ? id[0] : "";
                String url = id != null && id.length > 1 && id[1] != null ? id[1] : "";
                String len = id != null && id.length > 2 && id[2] != null ? id[2] : "0";
                String lang = id != null && id.length > 3 && id[3] != null ? id[3] : "";
                String ch = id != null && id.length > 4 && id[4] != null ? id[4] : "0";
                String tok = id != null && id.length > 5 && id[5] != null ? id[5] : "";
                idVideo = vid;
                idUrl = url;
                idLenSec = len;
                idLang = lang;
                idChannels = ch;
                idToken = tok;
                idSeq = stamp;
                idReads++;
                // CFX D1 root: publish validity unconditionally; an empty read clears
                // the sticky valid flag instead of leaving the previous item valid.
                // Stamp the fill time only on a valid read (tryAcceptIdentity is safe
                // today only via len<=0; the refresh gate trusts idValid alone).
                boolean valid = !vid.isEmpty() && !url.isEmpty() && parseLen(len) > 0;
                idValid = valid;
                if (valid) idFilledMs = now();
            } catch (Throwable ignored) {
                // A failed read leaves the cache invalid; the worker retries bounded.
            }
        }
    };

    /** Worker-safe identity snapshot; never touches the player, never waits, never logs. */
    static String[] cachedIdentity() {
        return new String[]{idVideo, idUrl, idLenSec, idLang, idChannels, idToken};
    }

    /** Worker-safe: request one main-thread identity refresh for the current target. Never waits. */
    static void maybePostIdentityRefresh() {
        try {
            Target t = target;
            // SP-19: refresh before the first target too (bounded 2 s), so the cache
            // — and selectedLang seeded from it — is valid when the first sample
            // arrives. Old code returned with target==null and the tap stayed on the
            // first queue until a mis-bound target identified 60 s later.
            if (t == null) {
                // CFX D7: bound the pre-target branch (stays on the 2 s fast interval
                // for the full deadline, unlike the post-target branch which slows to
                // 10 s after 20 s). Without this the 1 Hz chain + fast posts run forever
                // when no target ever forms (unsupported mime, D5 starvation, browsing
                // after playback). First-post stamp; stop after ID_DEADLINE_MS.
                long nowMs = now();
                if (target != null) return;
                if (preTargetSinceMs == 0) preTargetSinceMs = nowMs;
                if (nowMs - preTargetSinceMs > ID_DEADLINE_MS) return;
                if (nowMs - idLastPostMs < ID_FAST_MS) return;
                idLastPostMs = nowMs;
                idAttempts++;
                boolean posted = false;
                try {
                    Looper main = Looper.getMainLooper();
                    if (main != null) posted = new Handler(main).post(idRefresher);
                } catch (Throwable ignored) { /* best effort */ }
                if (!posted) {
                    try { idRefresher.run(); } catch (Throwable ignored) {}
                }
                return;
            }
            if (t.identified) return;
            long nowMs = now();
            if (nowMs - t.startMs > ID_DEADLINE_MS) {
                if (!t.unavailableLogged) {
                    t.unavailableLogged = true;
                    idUnavailableLogged = true;
                    idUnavailableLogCount++;
                    try { Log.i(TAG, "live-ear identity unavailable"); } catch (Throwable ignored) {}
                }
                return;
            }
            long interval = nowMs - t.startMs < ID_FAST_WINDOW_MS ? ID_FAST_MS : ID_SLOW_MS;
            if (nowMs - idLastPostMs < interval) return;
            idLastPostMs = nowMs;
            idAttempts++;
            boolean posted = false;
            try {
                Looper main = Looper.getMainLooper();
                if (main != null) posted = new Handler(main).post(idRefresher);
            } catch (Throwable ignored) { /* best effort; the next sample retries */ }
            if (!posted) {
                // Unit-test shadow (or a dead main queue): run inline so progress is possible.
                // Off the main thread the bridge only returns its cache, so this never
                // touches the player, never waits, never logs per sample.
                try { idRefresher.run(); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) { /* fail-soft */ }
    }

    /** Forget the playing item so the next target resolves fresh. Call on target creation / release. */
    static void invalidateIdentityCache() {
        if (idToken != null && !idToken.isEmpty()) retiredToken = idToken;
        if (idVideo != null && !idVideo.isEmpty()) retiredVideoId = idVideo;
        if (idUrl != null && !idUrl.isEmpty()) retiredUrl = idUrl;
        clearIdentityCache();
    }

    /** Retire the identity a finalized, identified target owned (never the cache's current contents). */
    static void retireOwn(Target t) {
        if (t.itemToken != null && !t.itemToken.isEmpty()) retiredToken = t.itemToken;
        if (t.videoId != null && !t.videoId.isEmpty()) retiredVideoId = t.videoId;
        if (t.url != null && !t.url.isEmpty()) retiredUrl = t.url;
    }

    /**
     * Empty the cache WITHOUT retiring it: for target creation, where a cache read of
     * the new item may already be in flight and must never become "retired" (a retired
     * read is rejected forever, which would deadlock identification).
     */
    static void clearIdentityCache() {
        idVideo = "";
        idUrl = "";
        idLenSec = "0";
        idLang = "";
        idChannels = "0";
        idToken = "";
        idValid = false;
        idSeq = -1;
        idFilledMs = 0;
        seedFirstFormatMs = 0;
        idLastPostMs = 0;
        idAttempts = 0;
        idUnavailableLogged = false;
        preTargetSinceMs = 0;
    }

    /**
     * Read-only view of the heard windows of the file with this video id (null when the listener has no
     * identified target for it). For the theme stage: it only reads, on its own thread.
     */
    public static LiveEarWindows heardWindows(String videoId) {
        Target t = target;
        return t != null && t.windows != null && videoId != null && videoId.equals(t.videoId) ? t.windows : null;
    }

    /**
     * Called by IntroSkipBridge whenever a session resets its media or closes.
     * Retires the previous item's identity immediately (so a stale bridge read can
     * never validate the next target) and asks the worker to finalize any in-flight
     * identified target before the next episode's samples arrive. Never touches the
     * player. Waits (bounded, RELEASE_WAIT_MS) only while a Dolby decoder is live, opening
     * or being released; other decoders are never waited for.
     */
    public static void onSessionMediaReset() {
        onSessionMediaReset(null);
    }

    /**
     * Same, from one session: ownerPrefix is that session's token prefix (the bridge builds
     * item tokens as "session hash:..."). A late close of a dying session (its 2.5 s
     * grace) must not retire or finalize an item ANOTHER session already reported: when the
     * cache holds a token of a different session the call changes nothing.
     */
    public static void onSessionMediaReset(String ownerPrefix) {
        java.util.concurrent.CountDownLatch gate = null;
        try {
            synchronized (LOCK) {
                String tok = idToken;
                boolean foreign = ownerPrefix != null && tok != null && !tok.isEmpty()
                        && !tok.startsWith(ownerPrefix);
                if (foreign) return;
                try { settings.resetPlayerCache(); } catch (Throwable ignored) { }
                itemResetMs = now();
                sameItemReloadMs = 0;
                sameItemReloadPrefix = "";
                finalizeReloadPrefix = "";
                Target t = target;
                boolean dolbyBusy = t != null && (dolbyOpening || dolbyLive(t)); // flag first: openDecoder clears it after assigning
                if (t != null && (!t.videoId.isEmpty() || dolbyLive(t))) {
                    finalizeRequested = true;
                    finalizeEpoch = streamEpoch;
                    finalizeReason = "release";
                }
                // The worker releases a Dolby decoder first thing; the caller waits (bounded).
                if (workerRunning && (dolbyBusy || dolbyReleasing)) {
                    if (dolbyBusy) {
                        finalizeRequested = true;
                        finalizeEpoch = streamEpoch;
                        finalizeReason = "release";
                    }
                    gate = armReleaseGate();
                }
                invalidateIdentityCache();
                synchronized (PCM_LOCK) {
                    pcmFifo.clear();
                    pcmFifoBytes = 0;
                }
                LOCK.notifyAll();
            }
        } catch (Throwable ignored) { /* fail-soft */ }
        if (gate != null) awaitRelease(gate);
    }

    /**
     * Player hook, ENTRY of ExoPlayerImpl.stop() and release() (LiveEarPatch), before any of the
     * player's own instructions: the video decoder is torn down on the playback thread after this
     * returns, so the listener's Dolby decoder must already be gone (tv26: the vendor codec service
     * died when a Dolby decoder stopped or decoded next to a video decoder teardown). Stops feeding
     * (Dolby only: the buffered samples go), shuts the Dolby start gate until the next first frame,
     * and when a Dolby decoder is live or being created asks the worker to release it, and waits at
     * most RELEASE_WAIT_MS (any thread; the main thread included) for it, also for a Dolby release
     * the worker already started on its own. Other decoders are not touched.
     * Idempotent; never throws into the player.
     */
    public static void onPlayerStopping() {
        java.util.concurrent.CountDownLatch gate = null;
        long t0 = System.nanoTime();
        try {
            synchronized (LOCK) {
                itemResetMs = now();
                sameItemReloadMs = 0;
                sameItemReloadPrefix = "";
                finalizeReloadPrefix = "";
                synchronized (PCM_LOCK) {
                    pcmFifo.clear();
                    pcmFifoBytes = 0;
                }
                Target t = target;
                Sample head = fifo.peekFirst();
                if (dolbyLive(t) || (t != null && LiveEarCodec.AndroidFactory.isDolbyMime(t.mime))
                        || (head != null && LiveEarCodec.AndroidFactory.isDolbyMime(head.mime))) {
                    fifo.clear();
                    fifoBytes = 0;
                }
                if (dolbyOpening || dolbyLive(t)) { // flag first: openDecoder clears it after assigning
                    finalizeRequested = true;
                    finalizeEpoch = streamEpoch;
                    finalizeReason = "release";
                    if (workerRunning) gate = armReleaseGate();
                    LOCK.notifyAll();
                } else if (dolbyReleasing) {
                    gate = armReleaseGate();
                }
            }
            if (gate != null) {
                boolean done = awaitRelease(gate);
                long ms = (System.nanoTime() - t0) / 1_000_000L;
                Log.i(TAG, done ? "live-ear pre-stop dolby decoder released, waited=" + ms + " ms"
                        : "live-ear pre-stop dolby decoder NOT confirmed released (wait timed out), waited="
                        + ms + " ms");
            }
        } catch (Throwable th) {
            if (!preStopErrLogged) {
                preStopErrLogged = true;
                try { Log.i(TAG, "live-ear pre-stop error: " + th); } catch (Throwable ignored) { }
            }
        }
    }

    static boolean preStopErrLogged;

    /** A live vendor MediaCodec decoder of a Dolby mime (in-process FFmpeg never touches the vendor codec service). */
    static boolean dolbyLive(Target t) {
        return t != null && t.decoder != null && LiveEarCodec.AndroidFactory.isDolbyMime(t.mime)
                && LiveEarCodec.usesVendorDolby(t.decoder);
    }

    /** True during the quiet period after a player codec error (vendor Dolby MediaCodec must stay shut). */
    static boolean dolbyErrorQuiet() {
        long err = playerErrorMs;
        return err > 0 && now() - err < DOLBY_ERROR_QUIET_MS;
    }

    /** True while a new item has not yet rendered its first frame plus settle (bounded by cap). */
    static boolean dolbyResetHeld() {
        long reset = itemResetMs;
        if (reset <= 0) return false;
        long n = now();
        long frame = firstFrameMs;
        if (frame >= reset) return n - frame < DOLBY_SETTLE_MS;
        return n - reset < DOLBY_FIRST_FRAME_CAP_MS;
    }

    /** True when in-process FFmpeg can decode this Dolby mime without touching vendor MediaCodec. */
    static boolean dolbyFfmpegBypass(String mime) {
        return factoryOverride == null && LiveEarCodec.canDecodeFfmpegDolby(mime);
    }

    /**
     * The start gate is shut for a decoder of the OLD item or a failed player: the error quiet
     * period, or a new item that has not rendered a frame yet (not the settle after a first frame,
     * where a decoder opened before is legitimate). No Dolby decoder may be alive then.
     */
    static boolean dolbyGateShutForLive() {
        if (dolbyErrorQuiet()) return true;
        long reset = itemResetMs;
        return reset > 0 && firstFrameMs < reset && now() - reset < DOLBY_FIRST_FRAME_CAP_MS;
    }

    /** The pending release latch, or a new one when none is pending. Call under LOCK. */
    private static java.util.concurrent.CountDownLatch armReleaseGate() {
        java.util.concurrent.CountDownLatch g = releaseGate;
        if (g == null || g.getCount() == 0) {
            g = new java.util.concurrent.CountDownLatch(1);
            releaseGate = g;
        }
        return g;
    }

    /**
     * SP-305: called by IntroSkipBridge on main thread when Media3 reloads the playlist for the
     * SAME media item (e.g. Stremio wrapping the stream in a MergingMediaSource for external
     * subtitles). Never forces finalize on its own and never downgrades an already-pending
     * "release"; arms a bounded one-shot window so the ensuing SampleQueue.release() finalizes as
     * "same-item-reload" without retiring the still-playing episode's token.
     */
    public static void onSameItemReload(String ownerPrefix) {
        try {
            if (ownerPrefix == null || ownerPrefix.isEmpty()) return;
            synchronized (LOCK) {
                String tok = idToken;
                boolean foreign = tok != null && !tok.isEmpty() && !tok.startsWith(ownerPrefix);
                if (foreign) return;
                sameItemReloadMs = now();
                sameItemReloadPrefix = ownerPrefix;
            }
        } catch (Throwable ignored) { /* fail-soft */ }
    }

    /** Player hook (Media3SkipPlayer, onRenderedFirstFrame): the new player now has its video decoder up. */
    public static void onPlayerFirstFrame() {
        try {
            firstFrameMs = now();
        } catch (Throwable ignored) { /* fail-soft */ }
    }

    /**
     * Player hook (Media3SkipPlayer, onPlayerError with a decoding error): the codec service is gone or
     * failing. Releases the listener's decoder at once, drops the dead player's buffered samples and
     * keeps new vendor Dolby decoders shut for DOLBY_ERROR_QUIET_MS (the app falls back and retries within seconds).
     */
    public static void onPlayerCodecError() {
        try {
            synchronized (LOCK) {
                playerErrorMs = now();
                if (target != null) {
                    if (!finalizeRequested) finalizeReason = "player-error";
                    finalizeRequested = true;
                    finalizeEpoch = streamEpoch;
                }
                fifo.clear();
                fifoBytes = 0;
                synchronized (PCM_LOCK) {
                    pcmFifo.clear();
                    pcmFifoBytes = 0;
                }
                shedCapActive = false;
                shedGapPending = false;
                shedFlushPending = false;
                LOCK.notifyAll();
            }
        } catch (Throwable ignored) { /* fail-soft */ }
    }

    /** True while a NEW vendor Dolby MediaCodec decoder must not open (error quiet period, or the new player has not settled). */
    static boolean dolbyStartHeld(String mime) {
        if (!LiveEarCodec.AndroidFactory.isDolbyMime(mime)) return false;
        // SP-121: the track decodes through in-process FFmpeg, which never touches the vendor codec
        // service: no vendor decoder opens, so there is nothing to hold.
        if (dolbyRouteIsFfmpeg(mime)) return false;
        // In-process FFmpeg never touches the vendor codec service, so it is not
        // held by the error-quiet period; a mocked Opener without FFmpeg stays shut.
        if (dolbyErrorQuiet()) return !dolbyFfmpegBypass(mime);
        return dolbyResetHeld();
    }

    /** SP-121: true when a Dolby decoder opened now would be the in-process FFmpeg route, not a vendor decoder. */
    static boolean dolbyRouteIsFfmpeg(String mime) {
        try {
            // Reads only: the guard folder is looked up on the worker (dolbyHeld, openDecoder), never here, because
            // dolbyStartHeld can run on a player hook thread.
            return factoryOverride == null && LiveEarCodec.earGuardDir != null && LiveEarCodec.ffmpegPreferred(mime);
        } catch (Throwable bad) {
            return false;
        }
    }

    /** Worker: the head sample would open a Dolby decoder now, and the gate says wait. */
    static boolean dolbyHeld(Sample head) {
        Target t = target;
        String mime = head.mime != null && !head.mime.isEmpty() ? head.mime : (t != null ? t.mime : "");
        if (!LiveEarCodec.AndroidFactory.isDolbyMime(mime)) return false;
        // Only about opening a decoder; a switch of an open decoder to Dolby opens a new one.
        if (t != null && t.decoder != null && mime.equalsIgnoreCase(t.mime)) return false;
        ensureEarGuardDir(); // worker thread
        if (dolbyRouteIsFfmpeg(mime)) return false; // SP-121: no vendor decoder will open
        if (dolbyResetHeld()) return true;
        if (dolbyErrorQuiet()) return !dolbyFfmpegBypass(mime);
        return false;
    }

    /** Test seam: run one refresh synchronously (stands in for the posted main-thread runnable). */
    static void refreshIdentityCacheNowForTest() {
        if (idValid) return;
        Target t = target;
        if (t != null && !t.identified && now() - t.startMs > ID_DEADLINE_MS) return;
        idRefresher.run();
    }

    // Cached reflection handles for ParsableByteArray, DecoderInputBuffer, and SampleQueue
    private static final ConcurrentHashMap<Class<?>, Method[]> PARSABLE_METHODS = new ConcurrentHashMap<>();
    private static volatile Field sSqTimesUs;
    private static volatile Field sSqRelFirstIdx;
    private static volatile Field sSqReadPos;
    private static volatile Field sSqLength;
    private static volatile Field sSqLargestDiscardedUs;
    private static volatile Field sSqSampleOffsetUs;
    private static volatile boolean sSqFieldsResolved;

    static final class Queue {
        String mime = "";
        int sampleRate;
        int channels;
        int pcmEncoding;
        String lang = "";
        List<byte[]> csd;
        boolean ignored;
        boolean encrypted;
        long lastTimeUs = -1;
        long playheadTimeUs = -1;
        long sampleOffsetUs;
        int lastObservedReadPos = -1;
        long lastReadAdvanceMs;
        long lastAtMs;
        long count;
        int epoch;
        boolean formatChanged;
        final PendingBuf pending = new PendingBuf();
        /** Tap data calls appended (tee reads + Parsable copies); closed on every metadata take. */
        long dataCalls;
        long dataCallsAtClose;
        Object teeReader;
        Object teeProxy;
    }

    /** One copied downsampler block held while the target is unidentified (cap below). */
    static final class PcmBlock {
        final short[] mono;
        final int count;
        final long ptsUs;
        PcmBlock(short[] mono, int count, long ptsUs) {
            this.mono = mono;
            this.count = count;
            this.ptsUs = ptsUs;
        }
    }

    /** Pending-PCM cap: ~10 min of 4 kHz mono (identity arrives in seconds or never). */
    static final int PENDING_CAP_SAMPLES = 2_500_000;

    static final class Sample {
        final byte[] bytes;
        final long timeUs;
        final int flags;
        final int epoch;
        final String mime;
        final int sampleRate;
        final int channels;
        final int pcmEncoding;
        final String lang;
        final List<byte[]> csd;
        /** Tap accounting of the metadata take that built this sample (0 for direct samples). */
        int tapSize;
        int tapOffset;
        int tapPendDiff;
        int tapSdCalls;
        /** True on the first sample accepted after a contiguous cap-shed run. */
        boolean afterShed;
        /** AU-16 #M1: raw PCM already compacted to native-endian mono 16-bit before FIFO enqueue. */
        boolean rawMono16;

        Sample(byte[] bytes, long timeUs, int flags, int epoch, Queue q) {
            this.bytes = bytes;
            this.timeUs = timeUs;
            this.flags = flags;
            this.epoch = epoch;
            this.mime = q.mime;
            this.sampleRate = q.sampleRate;
            this.channels = q.channels;
            this.pcmEncoding = q.pcmEncoding;
            this.lang = q.lang;
            this.csd = q.csd;
        }

        /** Test/compat form: untracked epoch, resolved from the queue at decode time. */
        Sample(byte[] bytes, long timeUs, int flags) {
            this.bytes = bytes;
            this.timeUs = timeUs;
            this.flags = flags;
            this.epoch = 0;
            this.mime = "";
            this.sampleRate = 0;
            this.channels = 0;
            this.pcmEncoding = 0;
            this.lang = "";
            this.csd = null;
        }
    }

    /**
     * Chunked pending bytes matching SampleDataQueue semantics:
     * sampleMetadata(size, offset) extracts the slice [total - size - offset, total - offset),
     * discarding any stale prefix before that slice and preserving the `offset` tail bytes.
     */
    static final class PendingBuf {
        final ArrayDeque<byte[]> chunks = new ArrayDeque<>();
        int total;
        int headOff;

        void append(byte[] b, int off, int len) {
            if (b == null || len <= 0 || off < 0 || off + len > b.length) return;
            appendOwned(Arrays.copyOfRange(b, off, off + len));
        }

        /** Takes ownership of a pre-copied chunk (no further copy); keeps the overflow guard. */
        void appendOwned(byte[] owned) {
            if (owned == null || owned.length == 0) return;
            chunks.addLast(owned);
            total += owned.length;
            if (total > PENDING_CAP) {
                skipFront(total - PENDING_CAP);
            }
        }

        byte[] take(int n) {
            return takeWithTailOffset(n, 0);
        }

        byte[] takeWithTailOffset(int size, int tailOffset) {
            if (size <= 0 || tailOffset < 0 || total < size + tailOffset) return null;
            int stalePrefix = total - size - tailOffset;
            if (stalePrefix > 0) {
                skipFront(stalePrefix);
            }
            byte[] out = new byte[size];
            int at = 0;
            while (at < size) {
                byte[] c = chunks.peekFirst();
                if (c == null) {
                    clear();
                    return null;
                }
                int avail = c.length - headOff;
                int take = Math.min(avail, size - at);
                System.arraycopy(c, headOff, out, at, take);
                at += take;
                headOff += take;
                total -= take;
                if (headOff >= c.length) {
                    chunks.pollFirst();
                    headOff = 0;
                }
            }
            return out;
        }

        /** Drops the oldest bytes (self-healing after a failed take, trim of idle queues). */
        void skipFront(int n) {
            int rem = Math.min(n, total);
            while (rem > 0 && !chunks.isEmpty()) {
                byte[] c = chunks.peekFirst();
                int avail = c.length - headOff;
                int skip = Math.min(avail, rem);
                headOff += skip;
                total -= skip;
                rem -= skip;
                if (headOff >= c.length) {
                    chunks.pollFirst();
                    headOff = 0;
                }
            }
        }

        void dropLast(int n) {
            int left = Math.min(Math.max(0, n), total);
            while (left > 0 && !chunks.isEmpty()) {
                byte[] c = chunks.pollLast();
                int avail = chunks.isEmpty() ? (c.length - headOff) : c.length;
                int cut = Math.min(avail, left);
                if (cut < avail) {
                    int keepEnd = (chunks.isEmpty() ? headOff : 0) + (avail - cut);
                    chunks.addLast(Arrays.copyOf(c, keepEnd));
                } else if (chunks.isEmpty()) {
                    headOff = 0;
                }
                total -= cut;
                left -= cut;
            }
            if (chunks.isEmpty()) {
                total = 0;
                headOff = 0;
            }
        }

        void clear() {
            chunks.clear();
            total = 0;
            headOff = 0;
        }
    }

    static final class Target {
        /** Monotonic generation: identity with idSeq < seq is from before this target started. */
        long seq;
        /** Wall clock (now()) of creation: anchors the retry budget and the duration checks. */
        long startMs;
        /** Queue whose first sample created this target (item-change signal for reused queues). */
        Object queue;
        String videoId = "";
        String url = "";
        String lang = "";
        String key = "";
        long size;
        long hash;
        double dur;
        /** True once a cache read with idSeq >= seq and agreeing duration was adopted. */
        boolean identified;
        /** idSeq of the adopted read (save-time guard: never save under an older identity). */
        long acceptedSeq = -1;
        /** Item token of the adopted read (save-time guard: never save under another item). */
        String itemToken = "";
        /** Adopted lengthSec (save-time duration re-check). */
        double acceptedLen;
        /** Player duration agreed with the accepted length at least once during this target. */
        boolean durConfirmed;
        boolean unavailableLogged;
        /** Wall ms since which the position has been unknown (0 = known); drives the pacing fallback. */
        long noPosSinceMs;
        /** Identity head reads made for this item, and whether the cap was reached (one log line). */
        int probeTries;
        boolean probeGaveUp;
        /** Async probe guard: a background probe is in flight (production only). */
        volatile boolean probeInFlight;
        /** Next wall ms an async probe retry may run (exponential backoff). */
        long probeNextMs;
        /** Times "pace unknown-pos" was logged for this target (once per item). */
        int noPosLogs;
        long lastDurCheckMs;
        int durStrikes;
        long lastSwitchPollMs;
        String switchVid = "";
        int switchPolls;
        LiveEarWindows windows;
        /** Decoded 4 kHz mono backlog while unidentified (copied per onPcm block, capped). */
        final ArrayDeque<PcmBlock> pendingPcm = new ArrayDeque<>();
        int pendingSamples;
        long pendingDropped;
        LiveEarCodec.Decoder decoder;
        String decoderName = "";
        /** Immutable copy of the csd-0 handed to the current decoder at (re)create time. */
        byte[] decoderHeader;
        /** Mime the retained header belongs to: it is only adopted back for the same mime. */
        String decoderHeaderMime = "";
        /** A seek flush happened since the current decoder was (re)created. */
        boolean decoderFlushed;
        /** A usable csd was handed to the factory for the current decoder. */
        boolean decoderHeaderSent;
        MonoDownsampler down;
        LiveEarMonoMix monoMix;
        String mime = "";
        int sampleRate;
        int channels;
        int pcmEncoding;
        List<byte[]> csd;
        long lastTimeUs = -1;
        long latestTimeUs = -1;
        long maxTimeUs = -1;
        /** Decode pacing (worker thread): wall time the next paced decode may start, last paced sample time. */
        long paceAtMs;
        long paceLastUs = -1;
        /** CPU budget (worker thread): last wall/thread-CPU sample, leaky debt, cost estimate. */
        long budgetWallMs = -1;
        long budgetCpuMs = -1;
        double budgetDebtMs;
        double budgetCpuTotalMs;
        double budgetAudioTotalSec;
        long budgetLastAudioUs = -1;
        /** 60 s thread-CPU log marks (worker thread): wall, thread CPU, budget-counted CPU at the last line. */
        long cpuLogWallMs = -1;
        long cpuLogThreadMs;
        double cpuLogCountedMs;
        boolean parked;
        boolean parkLogged;
        long parkedDropped;
        long budgetDropped;
        double paceHeadEnd;
        long paceHeadAtMs;
        int epoch = -1;
        long segment;
        /** Samples decoded on this target (startup-transient grace, see STARTUP_SAMPLES). */
        long samplesSeen;
        /** resetGen adopted at creation / last flush: differs => player reset, jump flushes. */
        long resetGenSeen;
        /** Pending jump candidate: set on a jump, confirmed or cancelled by followers. */
        boolean seekCand;
        long candTimeUs;
        int candRun;
        /** Which detector fired the pending candidate: jump, epoch or jump+epoch. */
        String candWhy = "";
        /** Why the last seek flush fired (startup-/reset-/confirmed- + kind); cleared after logging. */
        String flushWhy = "";
        /** Dropped-sample count when lastTimeUs was last adopted (a drop is not a seek). */
        long dropsAtSync;
        /** Dropped-sample count at the last seek flush (the flush line's dropped=). */
        long dropsAtFlush;
        /** Last continuous forward step (the FLAC block grid); 0 until observed. */
        long lastStepUs;
        /** FLAC resync run: non-frame samples skipped since the last adoption. */
        int flacResyncSkipped;
        /** FLAC split stats (log only): whole frames queued, buffers holding 2+ frames, bytes dropped, CRC failures. */
        long flacOk;
        long flacSplitBuffers;
        long flacDroppedBytes;
        long flacBadCrc;
        long flacGaps;
        long flacResets;
        int flacResetLogs;
        /** Decision-3 proving lines emitted for this target (cap 20 per episode). */
        int flacCheckLogged;
        /** Set on flac-resync adoption; the next FLAC buffer logs a flac-check line. */
        boolean flacResyncPending;
        /** Wall ms the "live-ear flac frames ..." line was last logged (at most once per 30 s). */
        long lastFlacFramesLogMs;
        /** Last decoder-error wall ms and decoded seconds then (2-s/no-output survival rule). */
        long lastCodecFailureMs;
        double decodedSecAtFailure;
        long candPosMs;
        long lastAtMs;
        double decodedSec;
        double totalDecodedSec;
        long totalBytes;
        long cpuMs;
        long lastLogMs;
        boolean startLogged;
        /** Wall ms (now()) of the "live-ear start" line; 0 when the start was never logged. */
        long liveStartMs;
        /** RL-15: fired once — this target decoded nothing ~10 s after its start; its decoder stays shut. */
        boolean noDecodeGaveUp;
        /** Reasons already logged as "live-ear track fallback" for this target (once each). */
        String trackFallbackLogged = "";
        boolean headSaved;
        boolean tailSaved;
        /** Highest contiguous 0-anchored head end (seconds) already exported to LiveHeadCache. */
        int liveHeadExportedSec;
        /** SP-129: wall ms since which a live-head export is due but waits for the catch-up (0 = none waiting). */
        long exportDueMs;
        /** SP-129: catch-up lines: wall ms of the last one, how many, and the end of the window a seek opened. */
        long catchUpLogMs;
        int catchUpLogs;
        long catchUpUntilMs;
        /** SP-41x: writes each fully heard 10 s of the head once (the detector's line-up windows). */
        Sp41xHeard.Writer sp41xWriter;
        /** Template build deferred from the window save to finalize (pairwise FFT stays off playback). */
        boolean headBuildPending;
        boolean tailBuildPending;
        /** SP-77e: wall ms of the last ear line (0 = none yet); ear lines emitted. */
        long sp77eLastMs;
        int sp77eLogs;
        long probeAtMs;
        int codecFailures;
        boolean targetDisabled;
    }

    // ---- patch entry points (every one fail-soft) ----------------------------

    /** SampleQueue.format(Format). Tracks audio queues of a supported mime; ignores non-audio. */
    public static void onFormat(Object queue, Object format) {
        try {
            if (sessionDisabled || queue == null || format == null) return;
            String mime = strField(format, "sampleMimeType");
            if (mime == null || !mime.startsWith("audio/")) {
                synchronized (LOCK) {
                    // Keep an ignored entry (never wrap, never tap) so a later audio
                    // re-format on the same queue is still seen; stale entries evict at 16.
                    Queue q = queues.get(queue);
                    if (q == null) {
                        q = new Queue();
                        q.ignored = true;
                        q.lastAtMs = now();
                        queues.put(queue, q);
                    } else {
                        q.ignored = true;
                        q.lastAtMs = now();
                        q.pending.clear();
                    }
                    if (queue == activeQueue) activeQueue = null;
                }
                return;
            }
            Object drm = objField(format, "drmInitData");
            int cryptoType = intField(format, "cryptoType");
            // CFX D3: request a fresh identity read BEFORE taking LOCK when this format
            // could make the session multi-language. Never touch the player while
            // holding LOCK; the seeding below reads only the lock-free cache.
            // Single-queue sessions never post here (count pins exact). In production
            // this posts async; in tests without a Looper it runs inline, still
            // without LOCK held here.
            if (selectedLang.isEmpty()) {
                try {
                    String newLang = TrackChooser.normalize(strField(format, "language"));
                    boolean needRefresh = false;
                    if (newLang != null && !newLang.isEmpty()) {
                        synchronized (LOCK) {
                            for (Queue cand : queues.values()) {
                                if (cand.ignored || cand.encrypted || cand.lang.isEmpty()) continue;
                                if (!newLang.equals(cand.lang)) { needRefresh = true; break; }
                            }
                        }
                    }
                    if (needRefresh) {
                        maybePostIdentityRefresh();
                    }
                } catch (Throwable ignored) { }
            }
            synchronized (LOCK) {
                evictStaleQueuesLocked(queue);
                Queue q = queues.get(queue);
                if (q == null) {
                    q = new Queue();
                    q.epoch = ++streamEpoch;
                    queues.put(queue, q);
                }
                if (drm != null || cryptoType != 0 || q.encrypted) {
                    q.ignored = true;
                    q.encrypted = true;
                    q.pending.clear();
                    if (queue == activeQueue) activeQueue = null;
                    logSkipEncrypted(mime);
                    return;
                }
                int pcmEnc = intField(format, "pcmEncoding");
                if (!isSupported(mime, pcmEnc)) {
                    q.ignored = true;
                    q.pending.clear();
                    if (queue == activeQueue) activeQueue = null;
                    String why = LiveEarCodec.isRawPcmMime(mime)
                            ? ("pcm-encoding-" + pcmEnc)
                            : LiveEarCodec.unsupportedReason(mime);
                    String logKey = LiveEarCodec.isRawPcmMime(mime) ? (mime + ":" + pcmEnc) : mime;
                    synchronized (unsupportedLogged) {
                        if (unsupportedLogged.add(logKey)) {
                            String sep = LiveEarCodec.isTrueHdMime(mime) ? " reason=" : " why=";
                            String line = "live-ear unsupported mime=" + mime + sep + why;
                            lastUnsupportedLine = line;
                            unsupportedLogCount++;
                            Log.i(TAG, line);
                        }
                    }
                    return;
                }
                // CFX D1: stamp at the first accepted audio format of the item (not the
                // first differing-language one). Freshness alone cannot stop a lagging
                // bridge from filling after the stamp: the retired/empty checks carry the
                // fix. A never-retired intermediate item remains a stated residual.
                // No seq/duration check is possible pre-target (no t.seq yet).
                if (selectedLang.isEmpty() && seedFirstFormatMs == 0) seedFirstFormatMs = now();
                int sr = intField(format, "sampleRate");
                int ch = intField(format, "channelCount");
                String lang = TrackChooser.normalize(strField(format, "language"));
                List<byte[]> csd = csdField(format);
                boolean changed = !mime.equals(q.mime) || (sr > 0 && sr != q.sampleRate)
                        || (ch > 0 && ch != q.channels)
                        || (LiveEarCodec.isRawPcmMime(mime) && pcmEnc != q.pcmEncoding);
                q.ignored = false;
                q.lastAtMs = now();
                q.mime = mime;
                if (sr > 0) q.sampleRate = sr;
                if (ch > 0) q.channels = ch;
                q.pcmEncoding = pcmEnc;
                if (!lang.isEmpty()) q.lang = lang;
                q.csd = csd;
                if (changed && q.count > 0) {
                    q.formatChanged = true;
                    q.epoch = ++streamEpoch;
                }
                Object beforeSel = activeQueue;
                Queue beforeQ = beforeSel == null ? null : queues.get(beforeSel);
                if (activeQueue == null) activeQueue = queue;
                else preferSelectedLocked(queue, q);
                // CFX D1/D2: seed the player's selection while formats arrive, so the tap
                // starts on the selected track. Read ONLY the lock-free cache (never the
                // player while holding LOCK) and only when it is valid for this item.
                // Single-queue sessions never seed (count pins exact). The helper
                // re-validates fully (torn guard + retired mirror); the pre-check below
                // keeps the freshness literals for the wiring pin.
                boolean seededSwitch = false;
                if (selectedLang.isEmpty()) {
                    boolean multiLang = false;
                    try {
                        String first = "";
                        boolean diff = false;
                        for (Queue cand : queues.values()) {
                            if (cand.ignored || cand.encrypted || cand.lang.isEmpty()) continue;
                            if (first.isEmpty()) first = cand.lang;
                            else if (!first.equals(cand.lang)) {
                                diff = true;
                                break;
                            }
                        }
                        multiLang = diff;
                    } catch (Throwable ignored) {
                        multiLang = false;
                    }
                    if (multiLang) {
                        if (!idValid || idFilledMs < seedFirstFormatMs || cachedIdentity() == null) {
                            // stale: the helper would reject; skip without posting.
                        } else if (trySeedSelectedFromCache()) {
                            Object ab = activeQueue;
                            preferSelectedLocked(queue, q);
                            seededSwitch = activeQueue != ab;
                        }
                    }
                }
                // Keep the pinned "track follow ... via=player-selected" line: a seeded
                // switch at format time is the same player-selected move the old
                // post-identification follow logged (existing TrackFollow pins).
                if (seededSwitch) {
                    try {
                        Queue from = beforeQ;
                        Queue to = queues.get(activeQueue);
                        String line = "live-ear track follow from="
                                + (from == null || from.lang.isEmpty() ? "-" : from.lang)
                                + "/" + (from == null ? 0 : from.channels) + " to="
                                + (to == null ? "-" : to.lang) + "/" + (to == null ? 0 : to.channels)
                                + " via=player-selected";
                        lastTrackLine = line;
                        Log.i(TAG, line);
                    } catch (Throwable ignored) { /* logging only */ }
                }
                ensureWorker();
            }
        } catch (Throwable t) {
            disableAt("tap-error", t, "onFormat");
        }
    }

    /** SampleQueue.sampleData(DataReader, ...): replaces the reader with a forwarding tee. */
    public static Object wrapDataReader(Object queue, Object reader) {
        try {
            if (sessionDisabled || !gateOpen || queue == null || reader == null) return reader;
            Queue snapshot;
            synchronized (LOCK) {
                Queue q = queues.get(queue);
                if (q == null || q.ignored || q.encrypted) return reader;
                if (reader == q.teeProxy) return reader;
                if (reader == q.teeReader && q.teeProxy != null) return q.teeProxy;
                snapshot = q;
            }
            // Proxy creation (Class.forName + newProxyInstance) outside LOCK so the
            // player thread never holds LOCK across class loading.
            Object tee = teeProxy(queue, snapshot, reader);
            if (tee == null) return reader;
            synchronized (LOCK) {
                Queue q = queues.get(queue);
                if (q == null || q != snapshot || q.ignored || q.encrypted) return reader;
                if (reader == q.teeProxy) return reader;
                if (reader == q.teeReader && q.teeProxy != null) return q.teeProxy;
                q.teeReader = reader;
                q.teeProxy = tee;
                return tee;
            }
        } catch (Throwable t) {
            disableAt("tap-error", t, "wrapDataReader");
            return reader;
        }
    }

    /** SampleQueue.sampleData(ParsableByteArray, int): runs after the body; copies the window. */
    public static void onSampleData(Object queue, Object buffer, int length) {
        copyParsable(queue, buffer, length);
    }

    /** SampleQueue.sampleData(ParsableByteArray, int, int): runs after the body; copies the window. */
    public static void onSampleData(Object queue, Object buffer, int a, int b) {
        // a = length, b = which part of the sample (Media3 sampleData(data, length, part)); not hooked today.
        copyParsable(queue, buffer, a);
    }

    private static void copyParsable(Object queue, Object buffer, int length) {
        try {
            if (sessionDisabled || !gateOpen || queue == null || buffer == null || length <= 0) return;
            byte[] data;
            int pos;
            try {
                Class<?> cls = buffer.getClass();
                Method[] ms = PARSABLE_METHODS.get(cls);
                if (ms == null) {
                    ms = new Method[]{
                            cls.getMethod("getData"),
                            cls.getMethod("getPosition")
                    };
                    PARSABLE_METHODS.put(cls, ms);
                }
                data = (byte[]) ms[0].invoke(buffer);
                pos = (Integer) ms[1].invoke(buffer);
            } catch (Exception noApi) {
                return;
            }
            if (data == null) return;
            int start = pos - length;
            if (start < 0 || pos > data.length) {
                synchronized (LOCK) {
                    Queue q = queues.get(queue);
                    if (q != null) q.pending.clear();
                }
                return;
            }
            // One bounded copy outside the lock; only the enqueue takes LOCK.
            byte[] owned = Arrays.copyOfRange(data, start, pos);
            synchronized (LOCK) {
                Queue q = queues.get(queue);
                if (q == null || q.ignored || q.encrypted) return;
                q.pending.appendOwned(owned);
                q.dataCalls++;
            }
        } catch (Throwable t) {
            disableAt("tap-error", t, "copyParsable");
        }
    }

    /** SampleQueue.sampleMetadata(timeUs, flags, size, offset, cryptoData). */
    public static void onSampleMetadata(Object queue, long timeUs, int flags, int size, int offset,
                                        Object cryptoData) {
        try {
            if (sessionDisabled || !gateOpen || queue == null) return;
            long sqPlayheadUs = inspectSampleQueuePlayheadUs(queue);
            long sqOffsetUs = inspectSampleQueueOffsetUs(queue);
            int sqReadPos = inspectSampleQueueReadPos(queue);
            synchronized (LOCK) {
                Queue q = queues.get(queue);
                if (q == null || q.ignored) return;
                if (cryptoData != null || (flags & BUFFER_FLAG_ENCRYPTED) != 0) {
                    q.encrypted = true;
                    q.ignored = true;
                    q.pending.clear();
                    if (queue == activeQueue) activeQueue = null;
                    logSkipEncrypted(q.mime);
                    return;
                }
                long nowMs = now();
                q.count++;
                if (sqPlayheadUs >= 0) q.playheadTimeUs = sqPlayheadUs;
                if (sqReadPos >= 0 && sqReadPos != q.lastObservedReadPos) {
                    if (q.lastObservedReadPos >= 0 && sqReadPos > q.lastObservedReadPos) {
                        q.lastReadAdvanceMs = nowMs;
                    }
                    q.lastObservedReadPos = sqReadPos;
                }
                // Apply sampleOffsetUs only if hook intercepted before SampleQueue added it
                long adjTimeUs = timeUs;
                if (sqOffsetUs != 0 && q.sampleOffsetUs != 0) {
                    adjTimeUs = timeUs + q.sampleOffsetUs;
                }
                long prevQueueTimeUs = q.lastTimeUs;
                if (q.lastTimeUs >= 0 && Math.abs(adjTimeUs - q.lastTimeUs) > SEEK_JUMP_US) {
                    q.epoch = ++streamEpoch;
                }
                q.lastTimeUs = adjTimeUs;
                q.lastAtMs = nowMs;

                if (queue != activeQueue && shouldTakeOver(queue, q, nowMs)) {
                    switchActiveQueueLocked(queue, q);
                }
                if (queue != activeQueue) {
                    // Keep non-active queue's pending buffer trimmed to current offset tail only.
                    // A take that cannot resolve heals the same way as the active path (drop to
                    // the offset tail) but is not counted: another queue's samples are not ours.
                    if (size > 0) {
                        int tail = Math.max(0, offset);
                        if (q.pending.takeWithTailOffset(size, tail) == null) {
                            int keep = Math.min(tail, q.pending.total);
                            int drop = q.pending.total - keep;
                            if (drop > 0) q.pending.skipFront(drop);
                        }
                    }
                    return;
                }
                if (size <= 0) return;
                int tail = Math.max(0, offset);
                int totalBefore = q.pending.total;
                int sdCalls = (int) (q.dataCalls - q.dataCallsAtClose);
                q.dataCallsAtClose = q.dataCalls;
                byte[] bytes = q.pending.takeWithTailOffset(size, tail);
                if (bytes == null) {
                    // Self-healing: the pending bytes belong to samples already closed or lost
                    // and can never complete this sample, so drop them (keep at most the offset
                    // tail, read-ahead for the next sample) and count the loss. The next close
                    // then resolves from the tail instead of splicing stale bytes in.
                    int keep = Math.min(tail, q.pending.total);
                    int dropBytes = q.pending.total - keep;
                    if (dropBytes > 0) q.pending.skipFront(dropBytes);
                    droppedSamples++;
                    droppedPending++;
                    return;
                }
                long sampleStepUs = (prevQueueTimeUs >= 0 && adjTimeUs > prevQueueTimeUs
                        && adjTimeUs - prevQueueTimeUs <= SEEK_JUMP_US)
                        ? (adjTimeUs - prevQueueTimeUs) : 0L;
                // DTS-HD: the lossless/HD extension after the core is never decoded
                // (AppFfmpegDecoder trims to dtsCoreBytes at decode); trim before the
                // fifo so extensions cannot bloat it into shedCapActive.
                boolean rawCompacted = false;
                try {
                    if (LiveEarCodec.isDtsMime(q.mime) && bytes.length > 11) {
                        int core = AppFfmpegDecoder.dtsCoreBytes(bytes, 0, bytes.length);
                        if (core > 0 && core < bytes.length) bytes = Arrays.copyOf(bytes, core);
                    } else if (LiveEarCodec.isRawPcmMime(q.mime) && q.channels > 0) {
                        byte[] mono16 = LiveEarMonoMix.compactRawPcmToMono16(bytes, q.pcmEncoding, q.channels);
                        if (mono16 != null) {
                            bytes = mono16;
                            rawCompacted = true;
                        }
                    }
                } catch (Throwable ignored) { /* keep the whole frame on failure */ }
                // Middle-of-episode frames outside both windows (the multi-minute gap
                // between head and tail) are never decoded: skip the copy once the head
                // is done so they cannot bloat the fifo into shedCapActive. Strictly
                // inside (headLenSec + 1, tailStartSec - 2); a restart suspect at 0 s
                // is never inside and still enters restartGate on decode.
                try {
                    Target cur = target;
                    if (cur != null && cur.windows != null && cur.windows.headDone()) {
                        double sec = adjTimeUs / 1e6;
                        if (sec > cur.windows.headLenSec + 1.0 && sec < cur.windows.tailStartSec - 2.0) {
                            skipWindowFrames++;
                            lastSampleMs = nowMs;
                            return;
                        }
                    }
                } catch (Throwable ignored) { /* fail-soft: enqueue below */ }
                if (shedCapActive && fifoBytes <= shedLowMark) {
                    shedCapActive = false;
                }
                if (!shedCapActive && !fifo.isEmpty() && fifoBytes + bytes.length > FIFO_CAP
                        && !fifoKeepsHead(adjTimeUs, bytes.length)) {
                    shedCapActive = true;
                    shedCapRuns++;
                    // One run drops about FIFO_LOW_MARK bytes: down to FIFO_LOW_MARK from the old cap, as before.
                    shedLowMark = Math.max(FIFO_LOW_MARK, fifoBytes - FIFO_LOW_MARK);
                }
                if (shedCapActive) {
                    shedCapFrames++;
                    shedCapAudioUs += sampleStepUs;
                    shedGapPending = true;
                    droppedSamples++;
                    droppedFifo++;
                    lastSampleMs = nowMs;
                    ensureWorker();
                    LOCK.notifyAll();
                    return;
                }
                Sample s = new Sample(bytes, adjTimeUs, flags, q.epoch, q);
                s.rawMono16 = rawCompacted;
                s.tapSize = size;
                s.tapOffset = tail;
                s.tapPendDiff = totalBefore - size - tail;
                s.tapSdCalls = sdCalls;
                if (shedGapPending) {
                    s.afterShed = true;
                    shedGapPending = false;
                }
                fifo.addLast(s);
                fifoBytes += bytes.length;
                lastSampleMs = nowMs;
                ensureWorker();
                LOCK.notifyAll();
            }
        } catch (Throwable t) {
            disableAt("tap-error", t, "onSampleMetadata");
        }
    }

    /** Optional hook for SampleQueue.reset(boolean): clears pending bytes and increments epoch. */
    public static void onReset(Object queue) {
        try {
            if (sessionDisabled || queue == null) return;
            synchronized (LOCK) {
                Queue q = queues.get(queue);
                if (q == null) return;
                q.pending.clear();
                q.lastTimeUs = -1;
                q.lastObservedReadPos = -1;
                q.epoch = ++streamEpoch;
                resetGen++;
                if (queue == activeQueue) {
                    fifo.clear();
                    fifoBytes = 0;
                    shedCapActive = false;
                    shedGapPending = false;
                    shedFlushPending = false;
                    LOCK.notifyAll();
                }
            }
        } catch (Throwable t) {
            disableAt("tap-error", t, "onReset");
        }
    }

    /** Optional hook for SampleQueue.read(FormatHolder, DecoderInputBuffer, int, boolean). */
    public static void onRead(Object queue, Object decoderInputBuffer, int result) {
        try {
            if (sessionDisabled || queue == null || result != RESULT_BUFFER_READ || decoderInputBuffer == null) {
                return;
            }
            long ptsUs = dibTimeUs(decoderInputBuffer);
            if (ptsUs < 0) return;
            synchronized (LOCK) {
                Queue q = queues.get(queue);
                if (q == null || q.ignored) return;
                q.playheadTimeUs = ptsUs;
                q.lastReadAdvanceMs = now();
                if (queue != activeQueue && shouldTakeOver(queue, q, q.lastReadAdvanceMs)) {
                    switchActiveQueueLocked(queue, q);
                }
            }
        } catch (Throwable t) {
            disableAt("tap-error", t, "onRead");
        }
    }

    /** Optional hook for SampleQueue.setSampleOffsetUs(long). */
    public static void onSampleOffsetUs(Object queue, long sampleOffsetUs) {
        try {
            if (sessionDisabled || queue == null) return;
            synchronized (LOCK) {
                Queue q = queues.get(queue);
                if (q != null) q.sampleOffsetUs = sampleOffsetUs;
            }
        } catch (Throwable t) {
            disableAt("tap-error", t, "onSampleOffsetUs");
        }
    }

    /** SampleQueue.release(): removes queue and signals the worker thread to finalize & release codec. */
    public static void onRelease(Object queue) {
        try {
            if (sessionDisabled || queue == null) return;
            synchronized (LOCK) {
                Queue removed = queues.remove(queue);
                if (removed != null) {
                    removed.pending.clear();
                    removed.teeReader = null;
                    removed.teeProxy = null;
                }
                if (queue == activeQueue) {
                    activeQueue = null;
                    shedCapActive = false;
                    shedGapPending = false;
                    shedFlushPending = false;
                    for (Map.Entry<Object, Queue> e : queues.entrySet()) {
                        Queue cand = e.getValue();
                        if (!cand.ignored && !cand.encrypted && cand.count > 0) {
                            activeQueue = e.getKey();
                            break;
                        }
                    }
                    if (activeQueue == null) {
                        if (!finalizeRequested) {
                            long tNow = now();
                            boolean sameReload = sameItemReloadMs > 0
                                    && sameItemReloadMs >= itemResetMs
                                    && tNow >= sameItemReloadMs
                                    && (tNow - sameItemReloadMs) <= SAME_ITEM_RELOAD_MS
                                    && sameItemReloadPrefix != null && !sameItemReloadPrefix.isEmpty();
                            if (sameReload) {
                                finalizeReason = "same-item-reload";
                                finalizeReloadPrefix = sameItemReloadPrefix;
                                sameItemReloadMs = 0;
                                sameItemReloadPrefix = "";
                            } else {
                                finalizeReason = "release";
                                finalizeReloadPrefix = "";
                            }
                        }
                        finalizeRequested = true;
                        finalizeEpoch = streamEpoch;
                        // No queue is left to feed the listener: the samples still buffered belong
                        // to the dead player and must not start a new target and a new Dolby decoder
                        // (tv26: 624640 leftover bytes started one 3.4 s after the codec service died).
                        fifo.clear();
                        fifoBytes = 0;
                        LOCK.notifyAll();
                    }
                }
            }
        } catch (Throwable t) {
            disableAt("tap-error", t, "onRelease");
        }
    }

    /** AU-17: high enough for 28+ audio-track shows plus video/subtitle SampleQueues. */
    static final int MAX_QUEUES = 64;

    private static void evictStaleQueuesLocked(Object keep) {
        if (queues.size() < MAX_QUEUES) return;
        long nowMs = now();
        // Pass 1: drop ignored (non-audio / unsupported) queues first.
        Iterator<Map.Entry<Object, Queue>> it = queues.entrySet().iterator();
        while (it.hasNext() && queues.size() >= MAX_QUEUES) {
            Map.Entry<Object, Queue> e = it.next();
            Object k = e.getKey();
            Queue q = e.getValue();
            if (k != activeQueue && k != keep && q.ignored) {
                q.pending.clear();
                it.remove();
            }
        }
        // Pass 2: drop stale non-selected queues (>30 s idle) before touching any selected-language queue.
        if (queues.size() >= MAX_QUEUES) {
            it = queues.entrySet().iterator();
            while (it.hasNext() && queues.size() >= MAX_QUEUES) {
                Map.Entry<Object, Queue> e = it.next();
                Object k = e.getKey();
                Queue q = e.getValue();
                if (k != activeQueue && k != keep && selScore(q) == 0 && nowMs - q.lastAtMs > 30_000) {
                    q.pending.clear();
                    it.remove();
                }
            }
        }
        // Pass 3: if still at cap, evict oldest non-selected queue so the selected track stays tracked.
        while (queues.size() >= MAX_QUEUES) {
            Object victimKey = null;
            Queue victimQ = null;
            for (Map.Entry<Object, Queue> e : queues.entrySet()) {
                Object k = e.getKey();
                Queue q = e.getValue();
                if (k == activeQueue || k == keep || selScore(q) > 0) continue;
                if (victimQ == null || q.lastAtMs < victimQ.lastAtMs) {
                    victimKey = k;
                    victimQ = q;
                }
            }
            if (victimKey == null) break;
            victimQ.pending.clear();
            queues.remove(victimKey);
        }
    }

    private static void switchActiveQueueLocked(Object newQueue, Queue q) {
        if (activeQueue != null && activeQueue != newQueue) {
            Queue old = queues.get(activeQueue);
            if (old != null) old.pending.clear();
        }
        activeQueue = newQueue;
        q.epoch = ++streamEpoch;
        fifo.clear();
        fifoBytes = 0;
        shedCapActive = false;
        shedGapPending = false;
        shedFlushPending = false;
    }

    /**
     * How well a queue matches the player's selected audio track: 0 = not it (or no selection known), 1 = its
     * language, 2 = language and channel count. The selection is set from the player's own read of its selected
     * track (followPlayerSelection), never from the queue the tap happens to hold.
     */
    private static int selScore(Queue q) {
        if (q == null || selectedLang.isEmpty() || !selectedLang.equals(q.lang)) return 0;
        int ch = selectedCh;
        return ch > 0 && q.channels == ch ? 2 : 1;
    }

    private static void preferSelectedLocked(Object queue, Queue q) {
        int sc = selScore(q);
        if (sc == 0) return;
        Queue a = queues.get(activeQueue);
        if (a == null || a.count == 0 || sc > selScore(a)) {
            switchActiveQueueLocked(queue, q);
        }
    }

    /**
     * SP-19 CFX D1/D2: seed the player's selection from the validated identity cache
     * only (cache-only, never touches the player, never posts a refresh). Call with or
     * without LOCK (takes it); only sets selectedCh then selectedLang and returns whether
     * it seeded — never switches queues (the caller steers) and never posts (post counts
     * pinned: LiveEarSelfTest). Mirrors the tryAcceptIdentity retired rule exactly, so a
     * same-episode re-open on the same URL can still seed.
     * Residual: a torn read across clearIdentityCache (which bumps no idReads) can only
     * mis-seed a language later corrected at identification.
     */
    static boolean trySeedSelectedFromCache() {
        synchronized (LOCK) {
            if (!selectedLang.isEmpty()) return false;
            String first = "";
            boolean diff = false;
            for (Queue cand : queues.values()) {
                if (cand.ignored || cand.encrypted || cand.lang.isEmpty()) continue;
                if (first.isEmpty()) first = cand.lang;
                else if (!first.equals(cand.lang)) {
                    diff = true;
                    break;
                }
            }
            if (!diff) return false;
            // D1 torn guard: two equal snapshots with idReads stable.
            long r = idReads;
            String[] a = cachedIdentity();
            String[] b = cachedIdentity();
            if (idReads != r) return false;
            if (!Arrays.equals(a, b)) return false;
            String[] id = a;
            if (!idValid) return false;
            if (idFilledMs < seedFirstFormatMs) return false;
            String tok = id != null && id.length > 5 && id[5] != null ? id[5] : "";
            String vid = id != null && id.length > 0 && id[0] != null ? id[0] : "";
            String url = id != null && id.length > 1 && id[1] != null ? id[1] : "";
            String lenS = id != null && id.length > 2 && id[2] != null ? id[2] : "0";
            if (vid.isEmpty() || url.isEmpty() || parseLen(lenS) <= 0) return false;
            if (!tok.isEmpty() && tok.equals(retiredToken)) return false;
            boolean newToken = !tok.isEmpty() && !tok.equals(retiredToken);
            if (!newToken && !url.isEmpty() && url.equals(retiredUrl)
                    && !vid.isEmpty() && vid.equals(retiredVideoId)) return false;
            String pl = (id != null && id.length > 3 && id[3] != null) ? TrackChooser.normalize(id[3]) : "";
            int pch = (id != null && id.length > 4) ? (int) parseLen(id[4]) : 0;
            if (pl.isEmpty()) return false;
            selectedCh = pch;
            selectedLang = pl;
            return true;
        }
    }

    /**
     * SP-19 pre-creation steer: with the selection known, move the tap to its best
     * queue before the target binds. Call with or without LOCK (takes it). Pure
     * cache + scores: no player touch, no wait, no log beyond the switch line.
     */
    private static void maybeSteerToSelectedLocked() {
        if (selectedLang.isEmpty()) return;
        synchronized (LOCK) {
            Queue a = queues.get(activeQueue);
            int have = selScore(a);
            Object best = null;
            Queue bq = null;
            for (Map.Entry<Object, Queue> e : queues.entrySet()) {
                Queue cand = e.getValue();
                if (cand.ignored || cand.encrypted) continue;
                int sc = selScore(cand);
                if (sc > have) {
                    best = e.getKey();
                    bq = cand;
                    have = sc;
                }
            }
            if (best != null) switchActiveQueueLocked(best, bq);
        }
    }

    private static boolean shouldTakeOver(Object queue, Queue q, long nowMs) {
        if (activeQueue == null) return true;
        Queue a = queues.get(activeQueue);
        if (a == null || a.ignored || a.encrypted) return true;
        int sq = selScore(q), sa = selScore(a);
        if (sq < sa) return false;
        if (sq > sa) return true;
        // A queue whose readPosition is actively advancing (consumed by MediaCodecAudioRenderer) wins
        if (q.lastReadAdvanceMs > 0 && nowMs - q.lastReadAdvanceMs < 3000
                && (a.lastReadAdvanceMs == 0 || nowMs - a.lastReadAdvanceMs >= 3000)) {
            return true;
        }
        if (a.lastAtMs == 0) {
            return q.count >= 2;
        }
        return nowMs - a.lastAtMs >= STALL_SWITCH_MS;
    }

    // ---- worker ---------------------------------------------------------------

    private static void ensureWorker() {
        if (workerRunning || suppressThreadForTest) return;
        workerRunning = true;
        Thread t = new Thread(LiveEar::loop, "live-ear");
        t.setDaemon(true);
        worker = t;
        t.start();
    }

    /**
     * Start-up gate: no decoding before the first 3 s of playback (player position, buffered
     * media span, or wall clock, whichever fires first). Buffered samples stay queued, so the
     * head window loses nothing; only the CPU-heavy decode is deferred past player init.
     * Skipped entirely in unit tests (suppressThreadForTest drives decode directly).
     */
    static boolean isWarmedUp(Sample head) {
        if (warmedUp || (suppressThreadForTest && !warmupForTest)) return true;
        long t = now();
        // SP-132: the wait is the wait of the track that will be decoded: the player's selected one as soon as it
        // is known, not the one the tap happens to sit on. TV rounds ZTi-ZTm, Mushi-Shi (four sound tracks, the
        // first one Spanish MP3, the selected one Japanese FLAC 5.1): the head sample was the MP3 track's, so the
        // gate took the platform decoders' 3 s for a track that decodes in-process ("waitedMs=3013 inproc=false"
        // in 9 of 10 normal starts), and the listener started 3 s after the first picture instead of 1.
        // The selection may have reached the identity cache while the gate waits; ensureTarget, the other reader of
        // that cache, only runs after the gate (review of SP-132). Cache only: no player call, no refresh posted.
        if (selectedLang.isEmpty()) trySeedSelectedFromCache();
        String mime = gateMime(head);
        if (warmFirstUs >= 0 && mime != null && !mime.equals(warmMime)) {
            warmMime = mime;
            warmInproc = inProcessDecode(mime);
        }
        if (warmFirstUs < 0) {
            warmFirstUs = head.timeUs;
            // CFX D5: fresh clock per target (Ms set together with Us, reset together
            // at finalize/reset; keeping a previous episode's anchor would open the
            // gate at once). Strictness unchanged (3 s).
            warmFirstMs = t;
            // Review of SP-122: decided once per start-up wait, not on every poll (the check takes two locks).
            warmMime = mime == null ? "" : mime;
            warmInproc = inProcessDecode(mime);
        }
        // SP-122: a track that decodes in-process (32-54 ms of CPU per audio second, measured) waits 1 s, not
        // the 3 s that keep the platform decoders' load away from the player's start.
        boolean inproc = warmInproc;
        long wantUs = inproc ? WARMUP_INPROC_US : WARMUP_US, wantMs = inproc ? WARMUP_INPROC_MS : WARMUP_MS;
        boolean mediaSpan = head.timeUs >= warmFirstUs
                && (head.timeUs - warmFirstUs) >= wantUs;
        boolean wall = (t - warmFirstMs) >= wantMs;
        long posMs = -1;
        boolean posReady = false;
        try {
            posMs = settings.positionMs();
            // Only a position read AFTER this item's first sample counts: the cache keeps the
            // previous episode's last position (tv21: warmup done posMs=2338340 at 0 s) until
            // the next poll, which would open the gate at once on every later episode.
            posReady = posMs >= wantMs && settings.positionStampMs() >= warmFirstMs;
        } catch (Throwable ignored) {}
        // SP-141: the position and the buffered span open the gate early (a start at a saved position: at once).
        // With several sound tracks and the player's choice not known yet the tap may still sit on another
        // track (round ZTj 10:58: the listener bound the Spanish track, decoded it, then followed to the
        // Japanese one with its first seconds lost). Then only the wall clock opens it, as on a normal start.
        if (wall || ((mediaSpan || posReady) && !selectionPending())) {
            warmedUp = true;
            try {
                Log.i(TAG, "live-ear warmup done posMs=" + posMs
                        + " spanUs=" + (head.timeUs - warmFirstUs)
                        + " waitedMs=" + (t - warmFirstMs) + " inproc=" + inproc + " mime=" + warmMime);
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    /**
     * SP-132: the mime the start-up wait is chosen for: the best queue for the player's selected track when the
     * selection is known (the same score and the same tie rule the tap is steered by), else the queued head
     * sample's. Never throws.
     */
    static String gateMime(Sample head) {
        try {
            synchronized (LOCK) {
                if (!selectedLang.isEmpty()) {
                    // Like maybeSteerToSelectedLocked: the active queue keeps the place on a tie (two tracks of
                    // the selected language with the same channel count), so the wait is chosen for the track
                    // that will really be decoded (review of SP-132).
                    Queue a = queues.get(activeQueue);
                    Queue best = a != null && !a.ignored && !a.encrypted && selScore(a) > 0 ? a : null;
                    int bestScore = best != null ? selScore(best) : 0;
                    for (Queue q : queues.values()) {
                        if (q.ignored || q.encrypted) continue;
                        int sc = selScore(q);
                        if (sc > bestScore) {
                            bestScore = sc;
                            best = q;
                        }
                    }
                    if (best != null && best.mime != null && !best.mime.isEmpty()) return best.mime;
                }
            }
        } catch (Throwable ignored) { /* the head sample decides */ }
        return head == null ? null : head.mime;
    }

    /**
     * SP-141: several sound tracks are tapped and none of them is known to be the player's selected one yet (no
     * selection, or a selection that matches no tapped queue so far). Never throws.
     */
    static boolean selectionPending() {
        try {
            synchronized (LOCK) {
                int n = 0;
                boolean match = false;
                for (Queue q : queues.values()) {
                    if (q.ignored || q.encrypted) continue;
                    n++;
                    if (selScore(q) > 0) match = true;
                }
                return n >= 2 && !match;
            }
        } catch (Throwable bad) {
            return false;
        }
    }

    // ---- decode pacing -------------------------------------------------------------
    // Decode fast only while it matters. tv21 (Streamer, 4 slow cores): the worker drained the
    // buffered samples at 3.8x real time with 92-106 percent total CPU in the first 20 s, then
    // ~46 percent of a core (13.7 s CPU per 30 s: `ahead=94.9 decoded_s=115.1 cpu_ms=13753`)
    // while the listener already sat 65-157 s ahead of the playhead. Catch-up (listener under
    // PACE_LEAD_SEC ahead of the playhead, or the intro-relevant head — first PACE_HEAD_SEC, or
    // a known database intro end + PACE_DB_MARGIN_SEC if later — not yet covered PACE_LEAD_SEC
    // beyond the playhead) runs at the PACE_BURST_SPEED duty cycle; otherwise PACE_SPEED x real
    // time, with the sleep on the worker thread (never in a hook, never holding LOCK). The
    // playhead is the cached main-thread position (no player call); unknown position means
    // full speed for the first PACE_NOPOS_FALLBACK_MS only. A fifo over half full always means
    // full speed (the oldest samples would be dropped otherwise).
    static final double PACE_LEAD_SEC = 30.0;
    static final double PACE_HEAD_SEC = 600.0;
    static final double PACE_DB_MARGIN_SEC = 15.0;
    static final double PACE_SPEED = 1.2;
    /**
     * Catch-up duty cycle (p48): while {@link #paceWanted} is false the worker no longer
     * decodes flat out; the same sleep-debt pacing runs at this rate, so the average CPU
     * stays bounded from the first frame (device: flat-out catch-up held 27-86 percent of
     * a core and starved the player). 1.5x still gains 0.5 s of lead per wall second, so
     * the head is covered well before the playhead arrives. Exceptions, both unchanged:
     * a fifo over half full drains unpaced (oldest samples would drop), and with no
     * position known the first PACE_NOPOS_FALLBACK_MS stay unpaced (position usually
     * arrives within seconds; the 60 s fallback then paces at PACE_SPEED as before).
     */
    static final double PACE_BURST_SPEED = 1.5;
    static final long PACE_MIN_SLEEP_MS = 80L;
    static final long PACE_SLICE_MS = 100L;
    static final long PACE_HEAD_REFRESH_MS = 2_000L;
    /** File-identity head reads per item before the listener gives up on the size/hash (network, debrid budget). */
    static final int PROBE_MAX_TRIES = 6;
    /** Async production probe retries (exponential backoff, ~3 min over 10 tries). */
    static final int PROBE_MAX_TRIES_ASYNC = 10;
    /** Async probe backoff base (exponential: 5s,10s,20s... capped, ~3 min over 10 tries). */
    static final long PROBE_RETRY_BASE_MS = 5_000L;
    static final long PROBE_RETRY_CAP_MS = 30_000L;
    /** Without any position this long, pace at PACE_SPEED anyway (the lead cannot be judged). */
    static final long PACE_NOPOS_FALLBACK_MS = 60_000L;

    /** Test seam: replaces Thread.sleep on the worker (null in production). */
    interface Sleeper {
        void sleepMs(long ms) throws InterruptedException;
    }

    static Sleeper sleeperForTest;
    static long paceSleptMs;

    // ---- CPU budget ---------------------------------------------------------------
    // A speed cap does not bound CPU: cost per audio-second varies by codec (about
    // 0.10-0.13 CPU-s per audio-s on AAC stereo, about twice that on E-AC-3 6ch). The
    // budget pacer measures this thread's own CPU time against wall time and sleeps so
    // the average over CPU_BUDGET_WINDOW_MS stays at or below CPU_BUDGET_SHARE of one
    // core in every phase; the speed caps above stay as upper bounds on decode rate.
    /** Share of one core the live-ear thread may average over the budget window. */
    static final double CPU_BUDGET_SHARE = 0.15;
    /** Higher share allowed only while the lead over the playhead is under LOW_LEAD_SEC. */
    static final double CPU_BUDGET_LOW_LEAD_SHARE = 0.25;
    static final double CPU_BUDGET_LOW_LEAD_SEC = 8.0;
    /** SP-127: share for a cheap in-process decoder while the queue is over PACE_FIFO_FAST_BYTES (the heavy boost's 0.38). */
    static final double CPU_BUDGET_PRESSURE_SHARE = 0.38;
    /**
     * SP-136: share for a cheap in-process decoder that has sound waiting and is below its lead target: the whole
     * core, on a thread that runs at background priority. TV rounds ZTh / ZTj: with the 0.38 share and the 20 s mark
     * the listener stayed 20 s of sound behind what the player had loaded for the whole opening (6 s after the first
     * picture 27-61 s were waiting in 8 of 12 episodes; Dragon Ball Super S1E6 heard 43 of 63 s, then 65 of 85 s),
     * and the opening is found from what was HEARD. Measured before the change (ZTj, 12 playbacks, shares 0.38 / 0.80 /
     * 1.00): the TV's own count of dropped video frames was 0 in every one.
     */
    static final double CPU_BUDGET_CATCH_UP_SHARE = 1.0;
    /** SP-136: queued sound from which the catch-up share applies (was 20 s at the pressure share). */
    static final long CATCH_UP_SHARE_QUEUE_US = 2_000_000L;
    static final long CPU_BUDGET_WINDOW_MS = 10_000L;
    static final double CPU_BUDGET_BURST_MS = 25.0;
    /** Behind the playhead by more than this, with no budget-rate catch-up, the listener parks. */
    static final double BEHIND_PARK_SEC = 5.0;

    /** Test seam: replaces the thread-CPU clock on the worker (null in production). */
    interface CpuClock {
        long cpuMs();
    }

    static CpuClock cpuClockForTest;
    static long budgetSleptMs;
    /** Test seam: the last "live-ear behind, parked" line written, null when none. */
    static volatile String lastParkLine;
    /** Wall interval of the "live-ear cpu ..." line (real thread CPU vs budget-counted CPU). */
    static final long CPU_LOG_MS = 60_000L;
    /** Non-decode work folds into the budget at most this often, so drop paths stay at a few ms per second. */
    static final long NONDECODE_FOLD_MS = 250L;
    /** Test seam: the last "live-ear cpu ..." line written, null when none. */
    static volatile String lastCpuLine;

    private static boolean cpuClockBroken;

    /** This thread's CPU time in ms, or -1 when unavailable (budget then does not bind). */
    static long threadCpuMs() {
        CpuClock c = cpuClockForTest;
        if (c != null) return c.cpuMs();
        if (cpuClockBroken) return -1L;
        try {
            return SystemClock.currentThreadTimeMillis();
        } catch (Throwable bad) {
            cpuClockBroken = true; // e.g. the JVM test stub: do not throw per frame
            return -1L;
        }
    }

    private static double playheadSecOrNeg() {
        try {
            long posMs = settings.positionMs();
            return posMs < 0 ? -1.0 : posMs / 1000.0;
        } catch (Throwable bad) {
            return -1.0;
        }
    }

    /** Heavy/lossless/multichannel codecs need a higher CPU share to stay ahead. */
    static boolean isHeavyDecode(Target t) {
        if (t == null) return false;
        String m = t.mime != null ? t.mime : "";
        if (!m.isEmpty()) {
            try {
                if (LiveEarCodec.AndroidFactory.isDolbyMime(m)) return true;
                if (LiveEarCodec.isDtsMime(m)) return true;
                if (LiveEarCodec.isTrueHdMime(m)) return true;
                if (LiveEarCodec.isFlacMime(m)) return true;
            } catch (Throwable ignored) { /* fail-soft: fall through to channels */ }
        }
        return t.channels >= 6;
    }

    /** Allowed share now: the low-lead share only while the lead is known and small. */
    static double budgetShare(Target t) {
        double playhead = playheadSecOrNeg();
        if (playhead < 0 || t.latestTimeUs < 0) return CPU_BUDGET_SHARE;
        double lead = t.latestTimeUs / 1e6 - playhead;
        boolean fifoFast;
        long queuedUs;
        synchronized (LOCK) {
            fifoFast = fifoBytes > PACE_FIFO_FAST_BYTES;
            queuedUs = queuedSoundUs();
        }
        if (isHeavyDecode(t)) {
            // Heavy boost only for the established heavy cost band (0.255, 0.5):
            // stereo AAC / empty-mime and the exact 0.25 unit-test cost keep the
            // historical 0.15/0.25/8.0 s behaviour, and extreme costs (>=0.5) keep
            // theirs, so no existing budget test changes its expectation. The new
            // 0.26 heavy cost (and 0.375 park-band) steps up as designed.
            double cost = costPerAudioSec(t);
            boolean boosted = cost > 0.255 && cost < 0.5;
            if ((lead < PACE_LEAD_SEC || fifoFast) && boosted) return 0.38;
            if (boosted) {
                boolean covered = t.windows != null && t.windows.headDone();
                if (covered) return CPU_BUDGET_SHARE;
                return Math.min(0.32, Math.max(0.24, 1.15 * cost));
            }
        }
        // SP-122: a cheap decoder keeps the low-lead share until it has caught up with the player's buffer (its
        // lead target), so the samples the player loads at start-up are heard instead of queued (and shed).
        if (cheapDecode(t)) {
            // SP-127: with samples piling up (the player is loading its buffer far faster than play speed) a cheap
            // decoder takes the share the heavy decoders get in the same situation, so the pile is heard, and the
            // theme matcher has the opening, seconds sooner. It ends as soon as the queue is back under the mark.
            // SP-129: "piling up" is seconds of sound, not bytes. A small track (AAC: 100 s are 1.3 MB) never
            // reaches the byte mark. Below its lead target only: a cheap decoder that is where it wants to be lets
            // a deep queue wait.
            // SP-136: from 2 s of waiting sound on, and at the whole core: the 20 s mark kept the listener 20 s
            // behind the player's buffer for as long as the buffer grew, which is the whole opening.
            if (lead < PACE_LEAD_CHEAP_SEC && queuedUs > CATCH_UP_SHARE_QUEUE_US) return CPU_BUDGET_CATCH_UP_SHARE;
            if (fifoFast) return CPU_BUDGET_PRESSURE_SHARE;
            return lead < PACE_LEAD_CHEAP_SEC ? CPU_BUDGET_LOW_LEAD_SHARE : CPU_BUDGET_SHARE;
        }
        return lead < CPU_BUDGET_LOW_LEAD_SEC ? CPU_BUDGET_LOW_LEAD_SHARE : CPU_BUDGET_SHARE;
    }

    /**
     * Folds the CPU/wall elapsed since the last fold into the leaky debt and the cost
     * estimate. The debt always counts the elapsed CPU; the cost estimate counts it
     * only when countCostCpu (an interval-start frame has no measured audio span to
     * charge its CPU against). Returns the allowed share, or -1 when no CPU clock
     * is available. Worker thread only.
     */
    private static double foldBudget(Target t, double audioDeltaSec, boolean countCostCpu) {
        return foldBudget(t, audioDeltaSec, countCostCpu, Double.MAX_VALUE);
    }

    /**
     * SP-136 (review): as above with the most this fold may be granted. Work that is not decoding never gets the
     * catch-up share: the share returned, and the one the debt is settled with, is min(budgetShare, shareMax).
     */
    private static double foldBudget(Target t, double audioDeltaSec, boolean countCostCpu, double shareMax) {
        long wall = now();
        long cpu = threadCpuMs();
        if (cpu < 0) return -1.0;
        if (t.budgetWallMs < 0) {
            t.budgetWallMs = wall;
            t.budgetCpuMs = cpu;
            return Math.min(budgetShare(t), shareMax);
        }
        double dWall = Math.max(0L, wall - t.budgetWallMs);
        double dCpu = Math.max(0L, cpu - t.budgetCpuMs);
        t.budgetWallMs = wall;
        t.budgetCpuMs = cpu;
        double share = Math.min(budgetShare(t), shareMax);
        double cap = CPU_BUDGET_SHARE * CPU_BUDGET_WINDOW_MS;
        t.budgetDebtMs = Math.max(0.0, Math.min(cap, t.budgetDebtMs + dCpu - share * dWall));
        if (countCostCpu) t.budgetCpuTotalMs += dCpu;
        if (audioDeltaSec > 0) t.budgetAudioTotalSec += audioDeltaSec;
        return share;
    }

    /** Estimated CPU-seconds per audio-second, or -1 before about a second was decoded. */
    private static double costPerAudioSec(Target t) {
        if (t.budgetAudioTotalSec < 1.0) return -1.0;
        return t.budgetCpuTotalMs / (t.budgetAudioTotalSec * 1000.0);
    }

    /** Sleeps off CPU debt above the burst tolerance. Runs after the speed-cap sleep. */
    private static void budgetPace(Target t, Sample s) throws InterruptedException {
        double audioDeltaSec = 0;
        boolean continuous = false;
        if (t.budgetLastAudioUs >= 0) {
            long dUs = s.timeUs - t.budgetLastAudioUs;
            if (dUs > 0 && dUs <= 1_000_000L) {
                audioDeltaSec = dUs / 1e6;
                continuous = true;
            }
        }
        t.budgetLastAudioUs = s.timeUs;
        // An interval-start frame (first, or first after a jump) starts a new cost
        // interval: its successor's span carries the audio, this frame's CPU stays
        // out of the estimate so seeks cannot inflate the measured cost.
        double share = foldBudget(t, audioDeltaSec, continuous);
        if (share < 0) return;
        sleepOffDebt(t, share);
    }

    /** Sleeps off CPU debt above the burst, re-folding after each chunk. The caller folded once. */
    private static void sleepOffDebt(Target t, double share) throws InterruptedException {
        sleepOffDebt(t, share, Double.MAX_VALUE);
    }

    private static void sleepOffDebt(Target t, double share, double shareMax) throws InterruptedException {
        int guard = 0;
        while (t.budgetDebtMs > CPU_BUDGET_BURST_MS && guard++ < 8) {
            long sleepMs = (long) Math.ceil((t.budgetDebtMs - CPU_BUDGET_BURST_MS) / share);
            if (sleepMs <= 0) break;
            long until = now() + sleepMs;
            while (!sessionDisabled) {
                long left = until - now();
                if (left <= 0) break;
                synchronized (LOCK) {
                    if (finalizeRequested) break;
                }
                long slice = Math.min(left, PACE_SLICE_MS);
                Sleeper sl = sleeperForTest;
                if (sl != null) sl.sleepMs(slice);
                else Thread.sleep(slice);
                paceSleptMs += slice;
                budgetSleptMs += slice;
            }
            double folded = foldBudget(t, 0, true, shareMax);
            if (folded < 0) return;
            share = folded; // the lead may have crossed the share boundary while sleeping
            if (sessionDisabled) return;
            synchronized (LOCK) {
                if (finalizeRequested) return;
            }
        }
    }

    /**
     * Folds CPU burned outside decode (the 2 s match poll, periodic housekeeping,
     * window saves) into the same leaky debt and sleeps it off at the budget
     * share. The debt otherwise only ever saw CPU around a successful decode,
     * so between the head and tail windows (no decode for minutes) the thread's
     * real CPU was uncounted and unbounded (device p48: top showed 70-90 percent
     * of a core after "saved window=head" while the status line, decoder-queue
     * time only, reported about 15 percent). At most one fold per
     * NONDECODE_FOLD_MS keeps per-sample drop paths at a few ms per second.
     * The cost estimate is not charged (no audio span belongs to this CPU).
     * Worker thread only, never holding LOCK.
     */
    private static void foldAndPaceNonDecode(Target t) {
        if (t == null) return;
        try {
            if (t.budgetWallMs >= 0 && now() - t.budgetWallMs < NONDECODE_FOLD_MS) return;
            // SP-136 (review): the whole-core catch-up share is for decoding the waiting sound. The match poll, a
            // deferred template build and the saves keep the most they could get before it (the pressure share).
            double share = foldBudget(t, 0, false, CPU_BUDGET_PRESSURE_SHARE);
            if (share < 0) return;
            sleepOffDebt(t, share, CPU_BUDGET_PRESSURE_SHARE);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Once per CPU_LOG_MS: this thread's real CPU time (the thread CPU clock)
     * next to the CPU the budget attributed to decode, over the same wall
     * window. The gap is the non-decode work (poll, saves, template builds)
     * that the status line's cpu_ms (decoder-queue time only) cannot show.
     * Worker thread only.
     */
    private static void maybeLogThreadCpu(Target t) {
        if (t == null) return;
        long wall = now();
        long cpu = threadCpuMs();
        if (cpu < 0) return;
        if (t.cpuLogWallMs < 0) {
            t.cpuLogWallMs = wall;
            t.cpuLogThreadMs = cpu;
            t.cpuLogCountedMs = t.budgetCpuTotalMs;
            return;
        }
        long dWall = wall - t.cpuLogWallMs;
        if (dWall < CPU_LOG_MS) return;
        long threadMs = Math.max(0L, cpu - t.cpuLogThreadMs);
        long countedMs = Math.max(0L, Math.round(t.budgetCpuTotalMs - t.cpuLogCountedMs));
        t.cpuLogWallMs = wall;
        t.cpuLogThreadMs = cpu;
        t.cpuLogCountedMs = t.budgetCpuTotalMs;
        String line = "live-ear cpu thread_ms=" + threadMs + " counted_ms=" + countedMs
                + " window_s=" + (dWall / 1000L);
        lastCpuLine = line;
        try {
            Log.i(TAG, line);
        } catch (Throwable ignored) {}
    }

    /** True when the needed head is covered and this sample is not in the tail: park it. */
    private static boolean headCovered(Target t, Sample s) {
        if (t.windows == null) return false;
        if (t.windows.allDone()) return true;
        boolean covered = t.windows.headDone() || t.windows.heardEndSec() >= paceHeadEnd(t);
        return covered && s.timeUs / 1e6 < t.windows.tailStartSec - 2.0;
    }

    /**
     * True (latching t.parked, one log line) when decoded audio is BEHIND_PARK_SEC behind
     * the playhead, this sample is behind too, and the measured cost cannot catch up even
     * at the sustainable share (0.32 heavy, 0.25 otherwise). Falling behind only leaves a gap; running flat out would
     * slow the player. Worker thread only.
     */
    private static boolean behindPark(Target t, Sample s) {
        double playhead = playheadSecOrNeg();
        if (playhead < 0 || t.latestTimeUs < 0) return false;
        if (playhead - t.latestTimeUs / 1e6 <= BEHIND_PARK_SEC) return false;
        // The decoded end can be stale (head drops, seeks): the incoming sample
        // itself must also be behind, by the same margin, before parking latches.
        if (playhead - s.timeUs / 1e6 <= BEHIND_PARK_SEC) return false;
        double cost = costPerAudioSec(t);
        if (cost < 0) return false; // no estimate yet: keep catching up
        double cap = isHeavyDecode(t) ? 0.32 : CPU_BUDGET_LOW_LEAD_SHARE;
        if (cost < cap) return false; // can still gain at the sustainable share
        t.parked = true;
        if (!t.parkLogged) {
            t.parkLogged = true;
            lastParkLine = "live-ear behind, parked";
            try {
                Log.i(TAG, lastParkLine);
            } catch (Throwable ignored) {}
        }
        return true;
    }

    /** True when the listener may decode at PACE_SPEED instead of full speed. Worker thread only. */
    static boolean paceWanted(Target t) {
        if (t == null || t.targetDisabled) return false;
        long posMs;
        try {
            posMs = settings.positionMs();
        } catch (Throwable bad) {
            return false;
        }
        if (t.latestTimeUs < 0) return false;
        // Governor window (buffering + 5 s, seek + 3 s; NOT the first 15 s, an early intro needs the head
        // decoded before the playhead gets there): the decode is not stopped but never runs faster than the paced
        // rate. A fifo over half full still means full speed: the oldest samples would be dropped.
        // SP-129: not for a decoder measured cheap. The window held it to 1.2 times play speed for the first
        // 5-6 s of every episode and for about 5 s after every skip (TV round ZTd, Dragon Ball Super S1E3: heard
        // 7.5 s of sound 6.3 s after the start while the player held 30 s; after the first jump 4.8 s of sound in
        // 4.1 s while the player held 102 s), and those are the seconds in which the opening is found. Its
        // processor share stays the bound (budgetShare). cheapDecode is asked first, so no hold line is written
        // for a hold that does not apply.
        if (!cheapDecode(t) && PlaybackGovernor.shared().pacedOnly(PlaybackGovernor.Kind.LISTENER)) {
            synchronized (LOCK) {
                return fifoBytes <= PACE_FIFO_FAST_BYTES;
            }
        }
        if (posMs < 0) {
            // No live session or no position yet: the lead cannot be judged. Full speed for the first
            // PACE_NOPOS_FALLBACK_MS (a position usually arrives within seconds), then plain 1.2x, so a
            // missing position never means full speed for the whole episode.
            long n = now();
            if (t.noPosSinceMs == 0) t.noPosSinceMs = n;
            if (t.noPosLogs == 0) {
                t.noPosLogs++;
                try {
                    Log.i(TAG, "live-ear pace unknown-pos fallback_s=" + (PACE_NOPOS_FALLBACK_MS / 1000));
                } catch (Throwable ignored) {}
            }
            if (n - t.noPosSinceMs < PACE_NOPOS_FALLBACK_MS) return false;
            synchronized (LOCK) {
                return fifoBytes <= PACE_FIFO_FAST_BYTES;
            }
        }
        t.noPosSinceMs = 0;
        synchronized (LOCK) {
            if (fifoBytes > PACE_FIFO_FAST_BYTES) return false;
        }
        double playhead = posMs / 1000.0;
        double decodedEnd = t.latestTimeUs / 1e6;
        // SP-122: a cheap decoder keeps following the player's buffer (its steady cost is a few percent of a
        // core), so the song matcher has the whole opening in hand before the playhead gets there.
        double leadWant = cheapDecode(t) ? PACE_LEAD_CHEAP_SEC : PACE_LEAD_SEC;
        if (decodedEnd - playhead < leadWant) return false;
        if (playhead < paceHeadEnd(t)) {
            double covered = t.windows != null ? t.windows.heardEndSec() : decodedEnd;
            if (covered - playhead < leadWant) return false;
        }
        return true;
    }

    // ---- SP-122: a cheap decoder is not duty-cycled ------------------------------------------------
    // Measured on the TV: the head catch-up at the fixed 1.5x left the listener 3 s ahead of the playhead
    // 20 s into an episode (heard 14.7 s of sound 10.7 s after the first frame while the player held 80 s),
    // so a stored theme song was located 10 s INTO a 10 s-in opening and published at 34 s. With the
    // in-process decoders (SP-121: 32-54 ms of CPU per audio second) the same processor share decodes 5-7x
    // real time. The duty cycle and the 30 s lead exist to bound CPU for decoders that cost 70-250 ms per
    // audio second; for a decoder measured at or under CHEAP_COST_SEC the CPU budget alone governs.
    /**
     * Measured decode cost (CPU-seconds per audio-second) at or under which the catch-up is not duty-cycled.
     * SP-129: 0.10, was 0.06. The estimate is this thread's whole CPU per heard second, so matching and file
     * work ride on top of the decode: E-AC-3 5.1 measured 47-52 ms on the TV and FLAC 5.1 about 45 ms, close
     * enough to 60 that "cheap" switched off and on inside one episode. The processor share is the bound either
     * way; at 0.10 the low-lead share still hears 2.5 times play speed.
     */
    static final double CHEAP_COST_SEC = 0.10;
    /** SP-129: queued sound from which a cheap decoder counts as still catching up (one-shot file work waits). */
    static final long CATCH_UP_QUEUE_US = 5_000_000L;
    /** SP-129: the longest a one-shot export waits for the catch-up to end. */
    static final long EXPORT_WAIT_MAX_MS = 30_000L;
    /** SP-129: "live-ear catch-up" lines: one per CATCH_UP_LOG_MS for this long after a start, and after a seek. */
    static final long CATCH_UP_LOG_WINDOW_MS = 45_000L;
    static final long CATCH_UP_LOG_SEEK_MS = 20_000L;
    static final long CATCH_UP_LOG_MS = 3_000L;
    static final int CATCH_UP_LOG_MAX = 60;
    /** Test seam: the last "live-ear catch-up ..." line written, null when none; lines written. */
    static volatile String lastCatchUpLine;
    static volatile int catchUpLines;

    /**
     * Sound in the queue: first queued sample to the last on one timeline; 0 when empty or when the two ends are
     * on different timelines (a seek is passing through: no pile to judge). Caller holds LOCK.
     */
    private static long queuedSoundUs() {
        Sample first = fifo.peekFirst(), last = fifo.peekLast();
        if (first == null || last == null) return 0L;
        long span = last.timeUs - first.timeUs;
        return span > 0 && span <= 600_000_000L ? span : 0L;
    }

    /**
     * SP-129: true while a decoder measured cheap still has a pile of queued sound to hear and is below its lead
     * target, i.e. while every second it spends elsewhere is a second the opening is found later. Worker thread only.
     */
    static boolean catchingUp(Target t) {
        if (!cheapDecode(t)) return false;
        long queuedUs;
        synchronized (LOCK) {
            queuedUs = queuedSoundUs();
        }
        if (queuedUs < CATCH_UP_QUEUE_US) return false;
        double playhead = playheadSecOrNeg();
        return playhead < 0 || t.latestTimeUs < 0 || t.latestTimeUs / 1e6 - playhead < PACE_LEAD_CHEAP_SEC;
    }

    /**
     * SP-129 measurement: one line per CATCH_UP_LOG_MS in the first CATCH_UP_LOG_WINDOW_MS of a target and for
     * CATCH_UP_LOG_SEEK_MS after a seek flush: what was heard, what the player had loaded, where the playhead was
     * and what bounded the listener (share, cost, a governor window). The "sp77e ear" line cannot show this: its
     * audioPtsMax is a maximum (useless after a jump back) and it has no share. Reads only. Worker thread only.
     */
    static void maybeLogCatchUp(Target t) {
        if (t == null) return;
        long n = now();
        if (t.catchUpLogs >= CATCH_UP_LOG_MAX) return;
        boolean inStart = n - t.startMs < CATCH_UP_LOG_WINDOW_MS;
        if (!inStart && n >= t.catchUpUntilMs) return;
        if (t.catchUpLogs > 0 && n - t.catchUpLogMs < CATCH_UP_LOG_MS) return;
        t.catchUpLogMs = n;
        t.catchUpLogs++;
        try {
            long queuedUs;
            synchronized (LOCK) {
                queuedUs = queuedSoundUs();
            }
            long loadedUs = resolveBufferedTimeUs(t);
            String hold = null;
            long droppedFrames = -1L;
            try {
                hold = PlaybackGovernor.shared().holdReason(PlaybackGovernor.Kind.LISTENER);
                droppedFrames = PlaybackGovernor.shared().signals().droppedFrames;
            } catch (Throwable ignored) { /* measurement only */ }
            String line = String.format(java.util.Locale.US,
                    "live-ear catch-up t=%.1f heard=%.1f loaded=%.1f playhead=%.1f queued_s=%.1f cheap=%s share=%.2f"
                            + " cost_ms=%d hold=%s dropped_frames=%d",
                    (n - t.startMs) / 1000.0, t.latestTimeUs < 0 ? -1.0 : t.latestTimeUs / 1e6,
                    loadedUs < 0 ? -1.0 : loadedUs / 1e6, playheadSecOrNeg(), queuedUs / 1e6,
                    cheapDecode(t) ? "yes" : "no", budgetShare(t), Math.round(costPerAudioSec(t) * 1000.0),
                    hold == null ? "-" : hold, droppedFrames);
            lastCatchUpLine = line;
            catchUpLines++;
            Log.i(TAG, line);
        } catch (Throwable ignored) { /* measurement only: never into the worker */ }
    }
    /** Lead over the playhead a cheap decoder keeps in the head (in practice: the player's buffer edge). */
    static final double PACE_LEAD_CHEAP_SEC = 120.0;
    /** Start-up wait for a track that decodes in-process. */
    static final long WARMUP_INPROC_MS = 1_000L;
    static final long WARMUP_INPROC_US = 1_000_000L;
    /** Test seam: lets a unit test exercise the start-up gate (it is skipped under suppressThreadForTest). */
    static boolean warmupForTest;

    /**
     * True for an in-process decoder (the routes measured at 32-54 ms per audio second) whose own cost on this
     * target has really been measured (above zero) at or under CHEAP_COST_SEC. A platform or vendor decoder is
     * never cheap here, whatever a clock says: its duty cycle and 30 s lead stay as they were. Worker thread only.
     */
    static boolean cheapDecode(Target t) {
        if (t == null || t.decoder == null || !LiveEarCodec.isInProcess(t.decoder)) return false;
        double cost = costPerAudioSec(t);
        return cost >= 0 && cost <= CHEAP_COST_SEC;
    }

    /** True when a decoder for this mime would be an in-process one (the SP-121 route, or the DTS route). Never throws. */
    static boolean inProcessDecode(String mime) {
        try {
            if (mime == null || mime.isEmpty() || factoryOverride != null) return false;
            if (LiveEarCodec.isRawPcmMime(mime)) return true;
            ensureEarGuardDir();
            return LiveEarCodec.ffmpegPreferred(mime)
                    || (LiveEarCodec.isFfmpegMime(mime) && LiveEarCodec.canDecodeFfmpeg(mime));
        } catch (Throwable bad) {
            return false;
        }
    }

    private static double paceHeadEnd(Target t) {
        long n = now();
        if (t.paceHeadEnd <= 0 || n - t.paceHeadAtMs >= PACE_HEAD_REFRESH_MS) {
            double end = PACE_HEAD_SEC;
            try {
                if (!t.videoId.isEmpty()) {
                    for (app.tikkamasalla.stremio.oneahead.DbAudioVerify.Range r
                            : app.tikkamasalla.stremio.oneahead.DbAudioVerify.pendingFor(t.videoId, t.url)) {
                        if ("intro".equals(r.kind) && r.end + PACE_DB_MARGIN_SEC > end) {
                            end = r.end + PACE_DB_MARGIN_SEC;
                        }
                    }
                }
            } catch (Throwable ignored) { /* default head */ }
            t.paceHeadEnd = end;
            t.paceHeadAtMs = n;
        }
        return t.paceHeadEnd;
    }

    /**
     * A dropped or skipped sample still advances the pacing timelines: its audio
     * was not decoded, so the next decoded sample must not be charged (cost
     * estimate, speed debt) for the dropped span. Worker thread only.
     */
    private static void noteSkipped(Target t, Sample s) {
        t.budgetLastAudioUs = s.timeUs;
        t.paceLastUs = s.timeUs;
    }

    private static void noteParkedDrop(Target t, Sample s) {
        if (t.budgetLastAudioUs >= 0 && s.timeUs > t.budgetLastAudioUs
                && s.timeUs - t.budgetLastAudioUs <= SEEK_JUMP_US) {
            parkAudioUs += s.timeUs - t.budgetLastAudioUs;
        }
        t.parkedDropped++;
        parkFrames++;
        droppedSamples++;
        noteSkipped(t, s);
    }

    /** One worker step: decode, then sleep off the pacing debt at the rate that applies. */
    static void decodeAndPace(Sample s) throws DemuxException, InterruptedException {
        // A restart suspect is held before any drop arm can eat the new item's head.
        if (restartGate(s)) return;
        Target t0 = target;
        if (t0 != null) {
            if (s.afterShed) shedFlushPending = true;
            // Parking and outside-window skips happen instead of decoding; over-budget CPU only waits.
            if (t0.parked) {
                double playhead = playheadSecOrNeg();
                if (playhead >= 0 && s.timeUs / 1e6 >= playhead - 1.0) {
                    t0.parked = false; // new timeline caught up: decode handles the seek
                } else {
                    noteParkedDrop(t0, s);
                    return;
                }
            }
            if (!t0.parked && behindPark(t0, s)) {
                parkRuns++;
                noteParkedDrop(t0, s);
                return;
            }
            if (headCovered(t0, s)) {
                t0.parkedDropped++;
                skipWindowFrames++;
                droppedSamples++;
                noteSkipped(t0, s);
                // Between the windows no decode ever folds: fold non-decode CPU here.
                foldAndPaceNonDecode(t0);
                return;
            }
        }
        // Settle idle time into the debt (clamped at zero) before this decode's CPU
        // lands, so a post-idle burst cannot spend idle time as uncapped credit.
        // This also anchors the budget clocks before the decode they must measure.
        if (t0 != null) foldBudget(t0, 0, true);
        long before = t0 != null ? t0.totalBytes : -1;
        decode(s);
        Target t = target;
        if (t == null || t != t0 || t.totalBytes == before) {
            // Skipped or no decode: no cost, but the timelines still advance.
            if (t != null && t == t0) {
                noteSkipped(t, s);
                foldAndPaceNonDecode(t);
            }
            return;
        }
        maybeLogCatchUp(t);
        boolean paced = paceWanted(t);
        double speed;
        if (paced) {
            speed = PACE_SPEED;
        } else if (burstUnpaced(t) || cheapDecode(t)) {
            // No speed duty cycle (fifo pressure, unknown position, or SP-122: a decoder measured
            // cheap): resync the debt clock so the next duty-cycled sample
            // does not charge for audio decoded here (a stale paceLastUs once slept
            // about half a second for a single frame after a fifo-pressure drain). The
            // CPU budget still applies and may sleep.
            t.paceAtMs = 0;
            t.paceLastUs = s.timeUs;
            budgetPace(t, s);
            return;
        } else {
            speed = PACE_BURST_SPEED;
        }
        long audioUs = t.paceLastUs < 0 ? 0 : s.timeUs - t.paceLastUs;
        t.paceLastUs = s.timeUs;
        if (audioUs <= 0 || audioUs > 1_000_000L) {
            t.paceAtMs = 0; // seek/jump/gap: drop any debt from the old timeline
            budgetPace(t, s);
            return;
        }
        long n = now();
        t.paceAtMs = Math.max(t.paceAtMs, n) + Math.round(audioUs / 1000.0 / speed);
        long wait = t.paceAtMs - n;
        if (wait < PACE_MIN_SLEEP_MS) {
            budgetPace(t, s);
            return;
        }
        long until = n + wait;
        while (!sessionDisabled) {
            long left = until - now();
            if (left <= 0) break;
            synchronized (LOCK) {
                if (finalizeRequested) break;
            }
            long slice = Math.min(left, PACE_SLICE_MS);
            Sleeper sl = sleeperForTest;
            if (sl != null) sl.sleepMs(slice);
            else Thread.sleep(slice);
            paceSleptMs += slice;
        }
        budgetPace(t, s);
    }

    /** True when catch-up must not be duty-cycled (see PACE_BURST_SPEED). Worker thread only. */
    private static boolean burstUnpaced(Target t) {
        synchronized (LOCK) {
            if (fifoBytes > PACE_FIFO_FAST_BYTES) return true;
        }
        long posMs;
        try {
            posMs = settings.positionMs();
        } catch (Throwable bad) {
            return true; // cannot judge: keep the old full-speed behaviour
        }
        if (posMs >= 0) return false;
        // Unknown position: unpaced only inside the fallback window paceWanted granted.
        return t.noPosSinceMs != 0 && now() - t.noPosSinceMs < PACE_NOPOS_FALLBACK_MS;
    }

    static volatile int loopTurnsForTest;

    /**
     * Installs the template-build pacer for the live-ear worker: aborts multi-second
     * pairwise builds when the session is gone, a finalize is pending, or fifo pressure
     * means decode must run first; otherwise folds non-decode CPU into the budget.
     * Package-visible so unit tests (suppressThreadForTest, no loop) can install the
     * same hook and verify the abort.
     */
    static void installPacer() {
        LiveEarTemplate.pacer = () -> {
            try {
                if (sessionDisabled) return true;
                boolean fin;
                int fb;
                synchronized (LOCK) {
                    fin = finalizeRequested;
                    fb = fifoBytes;
                }
                if (fin || fb > PACE_FIFO_FAST_BYTES) return true;
                Target t = target;
                if (t != null) foldAndPaceNonDecode(t);
            } catch (Throwable ignored) { /* fail-soft: never abort on pacer failure */ }
            return false;
        };
    }

    static void loop() {
        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
        } catch (Throwable ignored) {}
        installPacer();
        refreshGate();
        long gateAt = now();
        try {
            while (!sessionDisabled) {
                loopTurnsForTest++;
                try {
                    Sample s;
                    boolean doFinalize;
                    String finReason = "release";
                    String finReloadPrefix = "";
                    Sample headPeek;
                    synchronized (LOCK) {
                        doFinalize = finalizeRequested;
                        finalizeRequested = false;
                        if (doFinalize) {
                            finReason = finalizeReason;
                            finalizeReason = "release";
                            finReloadPrefix = finalizeReloadPrefix;
                            finalizeReloadPrefix = "";
                            finalizeEpoch = -1;
                        }
                        if (!doFinalize && dolbyLive(target) && dolbyGateShutForLive()) {
                            doFinalize = true; // a Dolby decoder must not outlive a shut start gate
                            finReason = "release";
                            finReloadPrefix = "";
                            Log.i(TAG, "live-ear dolby gate shut: releasing the live decoder");
                        }
                        headPeek = doFinalize ? null : fifo.peekFirst();
                    }
                    // Warmup check outside LOCK: isWarmedUp reads the lock-free
                    // cached position (no latch, no player call, no LOCK).
                    boolean needWarmupWait = !doFinalize && headPeek != null
                            && (!isWarmedUp(headPeek) || dolbyHeld(headPeek));
                    synchronized (LOCK) {
                        if (!doFinalize && finalizeRequested) {
                            doFinalize = true;
                            finalizeRequested = false;
                            finReason = finalizeReason;
                            finalizeReason = "release";
                            finReloadPrefix = finalizeReloadPrefix;
                            finalizeReloadPrefix = "";
                            finalizeEpoch = -1;
                            needWarmupWait = false;
                        }
                        s = (doFinalize || needWarmupWait) ? null : fifo.pollFirst();
                        if (s != null) fifoBytes -= s.bytes.length;
                        if (!doFinalize && !needWarmupWait && s == null) LOCK.wait(1000);
                        if (!doFinalize && finalizeRequested) {
                            doFinalize = true;
                            finalizeRequested = false;
                            finReason = finalizeReason;
                            finalizeReason = "release";
                            finReloadPrefix = finalizeReloadPrefix;
                            finalizeReloadPrefix = "";
                            finalizeEpoch = -1;
                        }
                    }
                    if (doFinalize) {
                        finalizeTarget(finReason, finReloadPrefix);
                        continue;
                    }
                    if (needWarmupWait) {
                        // Playback under 3 s: leave the buffered samples queued, decode nothing
                        // yet (avoids the start-up CPU burst while the player is initializing).
                        Sleeper sl = sleeperForTest;
                        if (sl != null) sl.sleepMs(PACE_SLICE_MS);
                        else Thread.sleep(PACE_SLICE_MS);
                        continue;
                    }
                    if (now() - gateAt > 2000) {
                        refreshGate();
                        gateAt = now();
                        LiveEarMatch.poll();
                        // SP-142: do not block episode N+1 on the listener thread 2 s into
                        // playback while opening samples are still queued for catch-up; run
                        // once FIFO drains (periodic) or headDone() completes.
                        maybeRunDeferredInLoop(target);
                        // The poll (match, seed, db verify) runs on this thread
                        // outside decode: its CPU folds into the budget here.
                        foldAndPaceNonDecode(target);
                        maybeLogThreadCpu(target);
                        // RL-15: stuck no-decode listener gives up here too, whether or not samples flow.
                        checkNoDecodeGiveUp(target);
                    }
                    if (s == null) {
                        periodic();
                        continue;
                    }
                    if (!gateOpen) continue;
                    try {
                        decodeAndPace(s);
                    } catch (DemuxException de) {
                        handleDemuxError(de, s);
                    }
                } catch (InterruptedException ie) {
                    break;
                } catch (Throwable t) {
                    disableAt("loop", t, "loop");
                }
            }
        } finally {
            try {
                finalizeTarget("worker-exit");
            } catch (Throwable ignored) {}
            synchronized (LOCK) {
                workerRunning = false;
            }
        }
    }

    static void handleDemuxError(DemuxException de, Sample s) {
        Target t = target;
        if (t == null) {
            Log.i(TAG, "live-ear codec error (no target): " + de.getMessage());
            return;
        }
        String kind = String.valueOf(de.kind);
        String msg = de.getClass().getSimpleName()
                + (de.getMessage() != null ? ": " + de.getMessage() : "");
        // Captured BEFORE the release below: afterwards t.decoder is null and the line loses where=.
        String detail = "";
        if (t.decoder != null) {
            t.decoderName = LiveEarCodec.describe(t.decoder);
            detail = LiveEarCodec.faultDetail(t.decoder);
            releaseDecoder(t, true);
        }
        if (t.down != null) {
            t.down.reset();
        }
        // Creation-time failures (missing/busy decoder): the factory already logged the
        // exact codec-fail line. One try only: stay off for this track (target scope,
        // the session keeps running for other tracks), no retry loop.
        if (de.kind == DemuxException.Kind.DECODER_MISSING
                || de.kind == DemuxException.Kind.DECODER_BUSY) {
            if (!t.targetDisabled) {
                t.targetDisabled = true;
                t.codecFailures++;
                String cls = de.getClass().getName();
                Log.i(TAG, "live-ear disabled reason=codec-fail err=" + cls + ": " + de.getMessage()
                        + " at=decode");
            }
            return;
        }
        // The lazy rebuild on the next sample must carry the header: adopt the retained
        // copy when the track csd was lost after this decoder was created.
        adoptRetainedHeader(t);
        // Survival: only errors within 2 s of each other with no decoded output in between
        // retire the helper; any decoded output (or a long healthy gap) restarts the count.
        long nowMs = now();
        if (nowMs - t.lastCodecFailureMs <= 2000 && t.totalDecodedSec <= t.decodedSecAtFailure) {
            t.codecFailures++;
        } else {
            t.codecFailures = 1;
        }
        t.lastCodecFailureMs = nowMs;
        t.decodedSecAtFailure = t.totalDecodedSec;
        if (t.codecFailures <= 2) {
            Log.i(TAG, "live-ear codec recover attempt=" + t.codecFailures
                    + " kind=" + kind + " msg=" + de.getMessage()
                    + " after-flush=" + (t.decoderFlushed ? "yes" : "no")
                    + " header-sent=" + (t.decoderHeaderSent ? "yes" : "no")
                    + detail);
        } else if (!t.targetDisabled) {
            t.targetDisabled = true;
            Log.i(TAG, "live-ear codec-fail mime=" + t.mime
                    + " name=" + (t.decoderName.isEmpty() ? "none" : t.decoderName)
                    + " err=" + msg);
            String cls = de.getClass().getName();
            Log.i(TAG, "live-ear disabled reason=decode-fail err=" + cls + ": " + de.getMessage()
                    + " at=decode");
        }
    }

    private static void refreshGate() {
        try {
            if (settings.killSwitch()) {
                gateOpen = false;
                if (!offLogged) {
                    offLogged = true;
                    Log.i(TAG, "live-ear off");
                }
                return;
            }
            gateOpen = settings.lookaheadOn();
            // Worker reads the identity cache only (never the player, never waits).
            // The language steering follows the ACCEPTED target identity (set at acceptance);
            // the raw cache may still hold the previous item while the tap is ahead.
            try {
                if (!idValid) maybePostIdentityRefresh();
            } catch (Throwable ignored) {}
        } catch (Throwable t) {
            disableAt("gate", t, "refreshGate");
        }
    }

    static void periodic() {
        try {
            // A held restart can hit its decide deadline while samples are paused.
            if (restartHoldTarget != null && restartDecision(restartHoldTarget) != 0) {
                try {
                    resolveRestartHold();
                } catch (DemuxException de) {
                    handleDemuxError(de, new Sample(new byte[0], 0, 0));
                }
            }
            if (target != null) {
                runDeferredBuilds();
            } else if (idleBuildDue()) {
                // Nothing playing: one queued build per idle pass. A new sample
                // (fifo non-empty, or a target attached) stops this at once.
                runDeferredBuilds();
            }
            if (target == null) return;
            maybeLogSp77e(target);
            checkNoDecodeGiveUp(target);
            if (!target.identified) {
                maybePostIdentityRefresh();
                drainPcmFifo();
                return;
            }
            probeTargetIdentityIfNeeded(target);
            drainPcmFifo();
            flushPendingSaves(target);
            if (now() - target.lastLogMs >= LOG_MS) statusLog();
            // Video-switch check against a cache NEWER than the accepted read
            // (worker never touches the player; the cache refreshes every 30 s).
            checkVideoSwitch(target);
            if (target == null) return;
            // The player's selected track may have changed since the target started: the tap follows it.
            String movedTo = followPlayerSelection(target);
            if (movedTo != null && !movedTo.isEmpty() && target.lang != null && !target.lang.isEmpty()
                    && !movedTo.equals(target.lang)) {
                finalizeTarget("track-switch");
                return;
            }
            boolean hasActiveQueue;
            synchronized (LOCK) {
                hasActiveQueue = activeQueue != null && queues.containsKey(activeQueue);
            }
            if (!hasActiveQueue && now() - target.lastAtMs > ORPHAN_FINALIZE_MS) {
                finalizeTarget("orphan-idle");
            }
            foldAndPaceNonDecode(target);
            maybeLogThreadCpu(target);
        } catch (Throwable t) {
            disableAt("periodic", t, "periodic");
        }
    }

    /**
     * RL-15: an identified listener that decoded nothing ~10 s after its start line is stuck
     * (e.g. a TrueHD track the decoder rejects: bytes in, no PCM out, and no thrown error for
     * handleDemuxError to disable on). Logs once, releases the decoder and drops the held bytes
     * so the background job is not held up; the decoder stays shut for this target (openDecoder
     * refuses while the latch holds; a track change clears it). Worker thread only; tests call it
     * directly with the fake clock. Returns true when it gave up.
     */
    static boolean checkNoDecodeGiveUp(Target t) {
        if (t == null || t.noDecodeGaveUp || !t.identified || !t.startLogged || t.liveStartMs <= 0) return false;
        if (t.samplesSeen <= 0 || t.totalDecodedSec > 0) return false;
        long afterMs = now() - t.liveStartMs;
        if (afterMs < NO_DECODE_GIVE_UP_MS) return false;
        t.noDecodeGaveUp = true;
        String mime = t.mime == null || t.mime.isEmpty() ? "-" : t.mime;
        String line = "rl15 listener gave up why=no-decode after_ms=" + afterMs + " codec=" + mime;
        lastNoDecodeLine = line;
        try {
            Log.i(TAG, line);
        } catch (Throwable ignored) {}
        releaseDecoder(t);
        synchronized (LOCK) {
            fifo.clear();
            fifoBytes = 0;
            shedCapActive = false;
            shedGapPending = false;
            shedFlushPending = false;
        }
        synchronized (PCM_LOCK) {
            pcmFifo.clear();
            pcmFifoBytes = 0;
        }
        return true;
    }

    /** True when this sample restarts near file start after the old item had real progress. */
    static boolean restartSuspect(Target t, Sample s) {
        return t != null && t.identified && t.windows != null && !restartReplaying
                && s.timeUs >= 0 && s.timeUs < RESTART_HEAD_US
                && t.maxTimeUs > RESTART_OLD_US
                && t.lastTimeUs > RESTART_HEAD_US + SEEK_JUMP_US;
    }

    /** Ask the main thread for a fresh identity read now (identified targets included). */
    static void forceIdentityRefresh() {
        try {
            Looper main = Looper.getMainLooper();
            boolean posted = main != null && new Handler(main).post(idRefresher);
            if (!posted) {
                try { idRefresher.run(); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) { /* the decide deadline still applies */ }
    }

    /** 0 = still waiting, 1 = new item (switch), 2 = same item (seek). */
    static int restartDecision(Target t) {
        boolean fresh = idReads != restartHoldIdSeq;
        if (fresh && idValid) {
            String vid = idVideo != null ? idVideo : "";
            String tok = idToken != null ? idToken : "";
            if (!tok.isEmpty() && t.itemToken != null && !t.itemToken.isEmpty()
                    && !tok.equals(t.itemToken) && baseToken(tok).equals(baseToken(t.itemToken))) {
                t.itemToken = tok;
            }
            boolean otherVid = !vid.isEmpty() && !vid.equals(t.videoId);
            boolean otherTok = !tok.isEmpty() && t.itemToken != null && !t.itemToken.isEmpty() && !tok.equals(t.itemToken);
            if (otherVid || otherTok) return 1;
            if (!vid.isEmpty() && vid.equals(t.videoId)
                    && (tok.isEmpty() || t.itemToken.isEmpty() || tok.equals(t.itemToken))) return 2;
        }
        if (now() - restartHoldMs >= RESTART_DECIDE_MS || restartHold.size() >= RESTART_HOLD_CAP) return 1;
        return 0;
    }

    /** Settle the hold: switch (finalize old, replay into a fresh target) or seek (replay into old). */
    static void resolveRestartHold() throws DemuxException {
        Target t = restartHoldTarget;
        ArrayDeque<Sample> held = new ArrayDeque<>(restartHold);
        restartHold.clear();
        restartHoldTarget = null;
        if (t == null || held.isEmpty()) return;
        int decision = restartDecision(t);
        if (decision == 0) { // periodic raced a sample path: keep holding
            restartHold.addAll(held);
            restartHoldTarget = t;
            return;
        }
        restartReplaying = true;
        try {
            if (decision == 1) {
                restartSwitches++;
                try { Log.i(TAG, "live-ear restart switch vid=" + (t.videoId.isEmpty() ? "-" : t.videoId)); }
                catch (Throwable ignored) {}
                if (target == t) finalizeTarget("video-switch");
            } else {
                restartSeeks++;
            }
            for (Sample h : held) decode(h);
        } finally {
            restartReplaying = false;
        }
    }

    /**
     * Hold a restart-suspect sample undecided instead of decoding or dropping it:
     * a new episode in the same process restarts timestamps on the same queue with
     * the same format, which every existing trigger misses (and head-covered drops
     * would eat the new head). True when the sample was consumed by the hold.
     */
    static boolean restartGate(Sample s) throws DemuxException {
        Target t = target;
        if (restartHoldTarget != null) {
            if (t != restartHoldTarget) { // finalized elsewhere: drop the stale hold
                restartHold.clear();
                restartHoldTarget = null;
                return false;
            }
            restartHold.addLast(s);
            if (restartDecision(t) != 0) resolveRestartHold();
            return true;
        }
        if (!restartSuspect(t, s)) return false;
        restartHoldTarget = t;
        restartHoldMs = now();
        restartHoldIdSeq = idReads;
        restartHold.addLast(s);
        forceIdentityRefresh();
        if (restartDecision(t) != 0) resolveRestartHold();
        return true;
    }

    /**
     * True when a queued build may run with nothing playing: no target attached,
     * no sample waiting in the fifo, and no sample seen for IDLE_BUILD_SILENCE_MS.
     * A sample arriving first attaches (or waits in the fifo) and the build stays
     * queued for the attached rule instead.
     */
    static boolean idleBuildDue() {
        synchronized (LOCK) {
            if (target != null || !fifo.isEmpty() || pendingBuilds.isEmpty()) return false;
        }
        long last = lastSampleMs;
        return last == 0 || now() - last >= IDLE_BUILD_SILENCE_MS;
    }

    /**
     * SP-142: true while the attached target is still catching up on its opening window
     * (head not finished and audio still waiting in FIFO or catch-up active). Deferred builds
     * from episode N wait until this clears so they never stall episode N+1's opening decode.
     */
    static boolean catchUpBusyForDeferredBuild(Target t) {
        if (t == null) return false;
        if (t.windows != null && t.windows.headDone()) return false;
        boolean hasQueued;
        synchronized (LOCK) {
            hasQueued = !fifo.isEmpty();
        }
        return hasQueued || catchingUp(t);
    }

    /** SP-142: loop's 2 s tick deferred-build gate (skips while episode N+1 is catching up). */
    static void maybeRunDeferredInLoop(Target t) {
        if (t != null && !catchUpBusyForDeferredBuild(t)) runDeferredBuilds();
    }

    /**
     * CR-2: may a put-back credits build run now (and nothing waits to be decoded, which the caller checks)? With an episode
     * attached only when it is known which one plays and its opening window is behind it (heard whole, or the playhead is past
     * it), so a retry never costs the opening.
     */
    private static boolean retryDue(Target t) {
        if (t == null) return true; // the idle pass has its own rule
        if (!t.identified || t.windows == null || catchingUp(t)) return false;
        return t.windows.headDone() || playheadSecOrNeg() > t.windows.headLenSec;
    }

    /** Run one deferred template build (after the new target attached), folded into the budget. */
    static void runDeferredBuilds() {
        BuildJob j = null;
        boolean retry = retryDue(target);
        synchronized (LOCK) {
            retry &= fifo.isEmpty() && fifoBytes <= PACE_FIFO_FAST_BYTES;
            for (java.util.Iterator<BuildJob> it = pendingBuilds.iterator(); j == null && it.hasNext(); ) {
                BuildJob c = it.next();
                if (c.tries == 0 || retry) { j = c; it.remove(); }
            }
        }
        if (j == null) return;
        String why = "error";
        try {
            why = LiveEarMatch.maybeBuildTemplates(j.dir, j.key, j.videoId, j.url, j.features, j.head, j.gaps, j.compared);
        } catch (Throwable ignored) { /* a build must never kill the listener */ }
        // CR-2: the next episode's sound aborts the credits build of the one just heard. The job holds that sound itself, the
        // other episodes are on disk: put it back instead of losing the season's credits template.
        if (!j.head && "aborted".equals(why) && ++j.tries < BUILD_TRIES_MAX) {
            synchronized (LOCK) {
                pendingBuilds.addLast(j);
            }
            Log.i(TAG, "live-ear build requeued type=credits vid=" + j.videoId + " try=" + j.tries + " why=aborted");
        } else if (j.tries > 0) {
            Log.i(TAG, "live-ear build " + (why.isEmpty() ? "ok" : "gave-up") + " type=credits vid=" + j.videoId + " aborted=" + j.tries
                    + (why.isEmpty() ? "" : " why=" + why.replace(' ', '_')));
        }
        foldAndPaceNonDecode(target);
        maybeLogThreadCpu(target);
    }

    static void enqueueBuild(File dir, String key, String videoId, String url,
                             EpisodeFeatures e, boolean head, java.util.List<double[]> gaps) {
        BuildJob j = new BuildJob();
        j.dir = dir;
        j.key = key;
        j.videoId = videoId;
        j.url = url;
        j.features = e;
        j.head = head;
        j.gaps = gaps;
        synchronized (LOCK) {
            pendingBuilds.addLast(j);
        }
    }

    static void decode(Sample s) throws DemuxException {
        lastSampleMs = now();
        if (restartGate(s)) return;
        if (!ensureTarget(s)) return;
        maybeLogSp77e(target);
        if (target.targetDisabled) return;

        // 1. Seek / reset / discontinuity BEFORE queuing to the decoder. A single
        // timestamp delta is not a seek: glitch bursts jump away and back within ms
        // (Severance E-AC-3: pairs of flushes ~7-10 ms apart, no user seek, one target
        // for the whole run). A real seek flushes once: the queue was reset by the
        // player, or the jump STAYS on the new timeline for SEEK_CONFIRM_RUN samples
        // AND the cached main-thread position moved with it. A lone FIRST_SAMPLE flag
        // on a continuous timeline needs no reset. Startup transients (first samples
        // of a fresh target) flush at once as before: the decoder holds no state yet.
        // NOTE: onReset/onRead/onSampleOffsetUs are entry points only; the patch hooks
        // format/sampleData/metadata/release (LiveEarPatch.kt, 5 sites), so on device the
        // player-side reset signal is the release hook (queue teardown) plus, for seeks,
        // the position check below. Each queue is still tracked separately (Queue
        // lastTimeUs/epoch/pending) and only the playing queue is decoded: the active
        // queue wins the takeover (shouldTakeOver: readPosition advancing on the
        // renderer, else selected language), and only its samples enter the fifo.
        boolean epochChanged = !target.seekCand && target.epoch >= 0
                && s.epoch != target.epoch && s.epoch != 0;
        // FLAC blocks can be long (one timestamp per Matroska block): a forward step
        // of up to two observed block lengths is the grid (a merged block), never a
        // seek. Other mimes keep the 1 s jump line.
        boolean flac = LiveEarCodec.isFlacMime(target.mime);
        long stepUs = target.lastTimeUs >= 0 ? s.timeUs - target.lastTimeUs : 0;
        long jumpTolUs = flac && target.lastStepUs > 0
                ? Math.max(SEEK_JUMP_US, 2 * target.lastStepUs) : SEEK_JUMP_US;
        boolean timeJumped = target.lastTimeUs >= 0
                && (s.timeUs < target.lastTimeUs || (s.timeUs - target.lastTimeUs) > jumpTolUs);
        boolean resetPending = resetGen != target.resetGenSeen;
        // A drop is not a seek (FLAC): after dropped samples a forward gap only means
        // the timeline moved on without us. Skip to the next valid frame header, then
        // adopt the timeline on the SAME decoder (no flush, no recreate). A
        // player-side reset or a backwards jump still takes the seek path.
        long dropsSinceSync = droppedSamples - target.dropsAtSync;
        boolean afterShed = s.afterShed || shedFlushPending;
        if (flac && (!target.seekCand || afterShed) && !resetPending && target.lastTimeUs >= 0
                && s.timeUs >= target.lastTimeUs && (timeJumped || epochChanged)
                && (dropsSinceSync > 0 || afterShed)) {
            if (!LiveEarCodec.isFlacFrame(s.bytes)) {
                if (afterShed) shedFlushPending = true;
                target.flacResyncSkipped++;
                droppedSamples++;
                noteSkipped(target, s);
                return;
            }
            shedFlushPending = false;
            long gap = s.timeUs - target.lastTimeUs;
            int skipped = target.flacResyncSkipped;
            target.lastTimeUs = s.timeUs;
            target.epoch = s.epoch;
            target.dropsAtSync = droppedSamples;
            target.seekCand = false;
            target.candRun = 0;
            target.candWhy = "";
            target.flacResyncSkipped = 0;
            target.flacResyncPending = true;
            if (skipped > 0 || gap > SEEK_JUMP_US) {
                String rl = "live-ear flac resync dtUs=" + gap + " skipped=" + skipped;
                lastFlacResyncLine = rl;
                try {
                    Log.i(TAG, rl);
                } catch (Throwable ignored) {}
            }
        } else if (!flac && afterShed && !resetPending
                && target.lastTimeUs >= 0 && s.timeUs >= target.lastTimeUs && target.decoder != null) {
            shedFlushPending = false;
            target.flushWhy = "shed-cap";
            doSeekFlush(s);
        } else if (!target.seekCand) {
            if ((timeJumped || epochChanged)
                    && (resetPending || target.samplesSeen < STARTUP_SAMPLES)) {
                target.flushWhy = (resetPending ? "reset-" : "startup-") + jumpKind(timeJumped, epochChanged);
                doSeekFlush(s);
            } else if (timeJumped || epochChanged) {
                target.seekCand = true;
                target.candTimeUs = s.timeUs;
                target.candRun = 1;
                target.candPosMs = settings.positionMs();
                target.candWhy = jumpKind(timeJumped, epochChanged);
            }
        } else if (Math.abs(s.timeUs - target.candTimeUs) <= SEEK_JUMP_US) {
            target.candTimeUs = s.timeUs;
            target.candRun++;
            if (seekConfirmed(target)) {
                target.flushWhy = "confirmed-" + target.candWhy;
                doSeekFlush(s);
            }
        } else if (Math.abs(s.timeUs - target.lastTimeUs) <= SEEK_JUMP_US) {
            target.seekCand = false;
            target.candRun = 0;
            target.candWhy = "";
        } else {
            target.candTimeUs = s.timeUs;
            target.candRun = 1;
            target.candPosMs = settings.positionMs();
            target.candWhy = jumpKind(true, false);
        }
        target.epoch = s.epoch;
        if (!target.seekCand) {
            shedFlushPending = false;
            target.lastTimeUs = s.timeUs;
            target.dropsAtSync = droppedSamples;
            if (stepUs > 0 && stepUs <= SEEK_JUMP_US) target.lastStepUs = stepUs;
        }
        target.latestTimeUs = s.timeUs;
        if (s.timeUs > target.maxTimeUs) target.maxTimeUs = s.timeUs;
        target.lastAtMs = now();
        target.samplesSeen++;

        // 2. Skip decoding samples that fall outside [0, headLenSec) and [tailStartSec - 2s, dur).
        // Unidentified targets have no windows yet: decode everything and buffer it.
        if (target.windows != null
                && (target.windows.allDone() || !target.windows.inWindow(s.timeUs, TAIL_PREROLL_US))) {
            skipWindowFrames++;
            return;
        }

        if (target.decoder == null) return; // flush recreate skipped for a pending stop: drop the sample
        long t0 = System.nanoTime();
        int queued;
        if (flac) {
            queued = queueFlacFrames(target, s);
        } else if (s.rawMono16) {
            int sr = target.sampleRate > 0 ? target.sampleRate : (s.sampleRate > 0 ? s.sampleRate : 48000);
            target.down.onDecoded(ByteBuffer.wrap(s.bytes).order(ByteOrder.nativeOrder()),
                    AudioDecoder.PCM_16BIT, 1, sr, s.timeUs);
            queued = s.bytes.length;
        } else {
            target.decoder.queue(s.bytes, 0, s.bytes.length, s.timeUs);
            queued = s.bytes.length;
        }
        target.down.flushBlock();
        target.cpuMs += (System.nanoTime() - t0) / 1_000_000;
        target.totalBytes += queued;
    }

    /**
     * FLAC queue rule: a tapped buffer is split into its whole checksum-valid frames and each
     * goes out as its own input buffer, timestamps advanced by the frame's block size. Leading
     * or trailing bytes that are not a whole valid frame are dropped and counted; a buffer
     * whose CRC-16 fails is never queued (the device aborts the codec on it). Returns the
     * queued byte count. The decoder-side flacFault header gate stays as the first check
     * inside MediaCodecDecoder.queue.
     */
    static int queueFlacFrames(Target t, Sample s) throws DemuxException {
        if (s.bytes == null || s.bytes.length == 0 || t.decoder == null) return 0;
        LiveEarFlacFrames.Stream st = LiveEarFlacFrames.streamFor(t.csd, t.sampleRate, t.channels);
        LiveEarFlacFrames.Split sp = LiveEarFlacFrames.split(s.bytes, 0, s.bytes.length, st);
        t.flacDroppedBytes += sp.dropped;
        t.flacBadCrc += sp.badCrc;
        if (sp.frames.size() > 1) t.flacSplitBuffers++;
        int rate = st != null && st.sampleRate > 0 ? st.sampleRate
                : (t.sampleRate > 0 ? t.sampleRate : 48000);
        long pts = s.timeUs;
        int queued = 0;
        for (LiveEarFlacFrames.Frame f : sp.frames) {
            t.decoder.queue(s.bytes, f.off, f.len, pts);
            t.flacOk++;
            queued += f.len;
            pts += LiveEarFlacFrames.frameDurationUs(f.blockSize, rate);
        }
        maybeLogFlacCheck(t, s, sp);
        maybeLogFlacFrames(t);
        return queued;
    }

    /**
     * Decision-3 proving line: once per split/drop event, plus the first buffer after a
     * flac resync, at most 20 lines per target. Carries the tap accounting of the take
     * (len/off/pendDiff/sdCalls) with the parser verdict (frames/crc16) and drop counters.
     */
    static void maybeLogFlacCheck(Target t, Sample s, LiveEarFlacFrames.Split sp) {
        boolean firstAfterResync = t.flacResyncPending;
        t.flacResyncPending = false;
        boolean event = sp.frames.size() != 1 || sp.dropped > 0 || sp.badCrc > 0;
        if (!event && !firstAfterResync) return;
        if (t.flacCheckLogged >= 20) return;
        t.flacCheckLogged++;
        String crc = sp.frames.isEmpty() ? "bad" : "ok";
        try {
            Log.i(TAG, "live-ear flac-check len=" + s.bytes.length + " off=" + s.tapOffset
                    + " pendDiff=" + s.tapPendDiff + " sdCalls=" + s.tapSdCalls
                    + " frames=" + sp.frames.size() + " crc16=" + crc
                    + " dropF=" + droppedFifo + " dropP=" + droppedPending);
        } catch (Throwable ignored) {}
    }

    /** Step-6 line, at most once per 30 s, only while FLAC samples flow. */
    static void maybeLogFlacFrames(Target t) {
        long nowMs = now();
        if (nowMs - t.lastFlacFramesLogMs < 30_000L) return;
        t.lastFlacFramesLogMs = nowMs;
        long gaps = t.flacGaps + LiveEarCodec.flacGaps(t.decoder);
        long resets = t.flacResets + LiveEarCodec.flacResets(t.decoder);
        try {
            Log.i(TAG, "live-ear flac frames ok=" + t.flacOk + " split=" + t.flacSplitBuffers
                    + " dropped=" + t.flacDroppedBytes + " badCrc=" + t.flacBadCrc
                    + " gaps=" + gaps + " resets=" + resets);
        } catch (Throwable ignored) {}
    }

    static String jumpKind(boolean timeJumped, boolean epochChanged) {
        if (timeJumped && epochChanged) return "jump+epoch";
        if (timeJumped) return "jump";
        if (epochChanged) return "epoch";
        return "none";
    }

    /**
     * The pending jump is a real seek when it persists AND the player is with it:
     * the new timeline is closer to the cached main-thread position than the old one
     * (a real seek moves both; a glitch leaves the player on the old timeline).
     * Unknown position (negative): persistence alone confirms.
     */
    static boolean seekConfirmed(Target t) {
        if (t.candRun < SEEK_CONFIRM_RUN) {
            return false;
        }
        long posMs;
        try {
            posMs = settings.positionMs();
        } catch (Throwable ignored) {
            return false;
        }
        if (posMs < 0) {
            return true;
        }
        double candSec = t.candTimeUs / 1e6;
        double oldSec = t.lastTimeUs / 1e6;
        double posSec = posMs / 1000.0;
        return Math.abs(candSec - posSec) < Math.abs(oldSec - posSec);
    }

    /**
     * One confirmed flush: keep everything already buffered (windows, pending PCM,
     * fifo, and the downsampler's partial block — real audio of this episode at
     * known timestamps inside the head window) and reset only the decoder state,
     * then adopt the new timeline. The downsampler's own jump handling emits the
     * pending pre-seek block with its correct pre-seek timestamps on the first
     * post-seek buffer (MonoDownsampler JUMP_US path); an explicit down.reset()
     * here would silently discard up to one block (~1 s). What limits retention is
     * buffer depth, not this flush: the fifo holds at most 6 MB of compressed
     * audio and the tap sees only what the demuxer buffered ahead (~40 s on tv19,
     * so the 76-114 s span was never buffered and no flush policy can recover it).
     */
    static void doSeekFlush(Sample s) throws DemuxException {
        long dtUs = target.lastTimeUs >= 0 ? s.timeUs - target.lastTimeUs : 0;
        long dropped = droppedSamples - target.dropsAtFlush;
        String why = target.flushWhy == null || target.flushWhy.isEmpty() ? "unknown" : target.flushWhy;
        if (LiveEarCodec.isFlacMime(target.mime)) {
            // A live headered GuardedFlacDecoder owns its inner MediaCodec reset on the
            // first post-seek frame via SequenceTracker; tearing it down again here would
            // recreate MediaCodec twice for one seek and discard samples 1-2. Non-guarded
            // or headerless FLAC decoders still rebuild through the open path.
            boolean guarded = target.decoder instanceof LiveEarCodec.GuardedFlacDecoder
                    && ((LiveEarCodec.GuardedFlacDecoder) target.decoder).ownsSeekReset();
            if (!guarded) {
                releaseDecoder(target, true);
                adoptRetainedHeader(target);
                if (openDecoder(target)) target.decoderName = LiveEarCodec.describe(target.decoder);
            }
        } else {
            try {
                target.decoder.flush();
            } catch (DemuxException flushErr) {
                // C2 codec in bad state: recreate cleanly instead of crashing the session
                releaseDecoder(target, true);
                adoptRetainedHeader(target);
                if (openDecoder(target)) target.decoderName = LiveEarCodec.describe(target.decoder);
            }
        }
        shedFlushPending = false;
        target.segment++;
        target.paceAtMs = 0;
        target.paceLastUs = -1;
        target.seekCand = false;
        target.candRun = 0;
        target.candWhy = "";
        target.resetGenSeen = resetGen;
        target.lastTimeUs = s.timeUs;
        target.dropsAtFlush = droppedSamples;
        target.dropsAtSync = droppedSamples;
        target.flushWhy = "";
        target.decoderFlushed = true;
        target.catchUpUntilMs = now() + CATCH_UP_LOG_SEEK_MS; // SP-129: the catch-up after a jump is measured too
        String line = "live-ear seek flush why=" + why + " dtUs=" + dtUs + " dropped=" + dropped;
        lastSeekFlushLine = line;
        Log.i(TAG, line);
    }

    private static boolean ensureTarget(Sample s) throws DemuxException {
        // Worker reads the identity cache only, never the player, never waits.
        // The target is created from the queue fields on the first sample WITHOUT
        // waiting for identity; identity is adopted later via tryAcceptIdentity and is
        // needed only for saving and template lookup.
        Queue q;
        Object aq;
        synchronized (LOCK) {
            aq = activeQueue;
            q = queues.get(aq);
        }
        String mime = s.mime != null && !s.mime.isEmpty() ? s.mime : (q != null ? q.mime : "");
        if (mime.isEmpty()) return false;
        int sr = s.sampleRate > 0 ? s.sampleRate : (q != null ? q.sampleRate : 0);
        int ch = s.channels > 0 ? s.channels : (q != null ? q.channels : 0);
        int pcmEnc = s.pcmEncoding != 0 ? s.pcmEncoding : (q != null ? q.pcmEncoding : 0);
        String qLang = s.lang != null && !s.lang.isEmpty() ? s.lang : (q != null ? q.lang : "");
        List<byte[]> csd = s.csd != null ? s.csd : (q != null ? q.csd : null);

        if (target == null) {
            // CFX D4: steer to the player's track BEFORE binding. If the steer moved
            // the tap, this head sample belongs to the old queue: drop it and bind on
            // the next selected-queue sample (binding new queue + old sample's
            // mime/csd recreates SP-19 wrong-config decode).
            Object aqBefore = aq;
            // CFX D2: seed at bind time as well as format time (validated per D1,
            // cache-only, never posts). Between aqBefore and the steer so the
            // stale-sample drop below still fires on a seeded steer.
            if (selectedLang.isEmpty()) trySeedSelectedFromCache();
            maybeSteerToSelectedLocked();
            synchronized (LOCK) {
                aq = activeQueue;
                q = queues.get(aq);
            }
            if (aq != aqBefore) return false;
            mime = s.mime != null && !s.mime.isEmpty() ? s.mime : (q != null ? q.mime : "");
            if (mime.isEmpty()) return false;
            sr = s.sampleRate > 0 ? s.sampleRate : (q != null ? q.sampleRate : 0);
            ch = s.channels > 0 ? s.channels : (q != null ? q.channels : 0);
            pcmEnc = s.pcmEncoding != 0 ? s.pcmEncoding : (q != null ? q.pcmEncoding : 0);
            qLang = s.lang != null && !s.lang.isEmpty() ? s.lang : (q != null ? q.lang : "");
            csd = s.csd != null ? s.csd : (q != null ? q.csd : null);
            // If the head sample is still off-selection but a selected queue with
            // samples exists, drop this off-selection sample so the next selected
            // one binds the target (old: bound jpn via=fallback, then 60 s of
            // mismatches). Dropping non-selected audio is not a story cut.
            // CFX D5: empty qLang is unknown, not wrong (trackLangChanged ignores
            // empty too); the drop is bounded so a stalled selected queue cannot
            // starve the listener for the whole episode.
            if (!selectedLang.isEmpty() && !qLang.isEmpty() && !selectedLang.equals(qLang)) {
                boolean selectedHasSamples = false;
                synchronized (LOCK) {
                    for (Map.Entry<Object, Queue> e : queues.entrySet()) {
                        Queue cand = e.getValue();
                        if (cand.ignored || cand.encrypted || cand.count == 0) continue;
                        if (selectedLang.equals(cand.lang)) {
                            selectedHasSamples = true;
                            break;
                        }
                    }
                }
                if (selectedHasSamples && ++offSelDrops < 200) return false;
            }
            createTarget(aq, mime, sr, ch, pcmEnc, csd, qLang, s.epoch);
        } else if (aq != null && aq != target.queue && !target.identified
                && formatDiffers(target, mime, sr, ch, pcmEnc)) {
            // A different queue with a different format arrived while unidentified:
            // most likely a new item (the tap is ahead of the bridge). Restart fresh
            // instead of binding the previous item's identity; nothing is saved yet.
            finalizeTarget("queue-switch");
            return false;
        } else if (trackLangChanged(target, qLang)) {
            // The tap moved to a track of another language (the player's selection changed, or the tapped queue
            // stalled and another took over). Windows are keyed per language: this target ends here (decoder
            // released through the usual path) and the next sample starts one on the new track after the usual gates.
            finalizeTarget("track-switch");
            return false;
        } else {
            if (target.identified && !checkTargetStillCurrent(target)) return false;
            // Handle mid-stream track/format switch on the active queue
            boolean codecChanged = !mime.equals(target.mime)
                    || (sr > 0 && sr != target.sampleRate)
                    || (ch > 0 && ch != target.channels)
                    || (LiveEarCodec.isRawPcmMime(mime) && pcmEnc != target.pcmEncoding);
            if (codecChanged) {
                if (target.decoder != null) releaseDecoder(target, true); // before the mime changes
                target.mime = mime;
                if (sr > 0) target.sampleRate = sr;
                if (ch > 0) target.channels = ch;
                target.pcmEncoding = pcmEnc;
                target.csd = csd;
                // RL-15: a new track config gets its own no-decode budget.
                target.noDecodeGaveUp = false;
                target.liveStartMs = now();
            }
        }
        if (!target.identified) {
            // CFX D6: the rebind inside tryAcceptIdentity moves the target to the
            // selected queue; this sample belongs to the old queue (stale bytes,
            // lang and epoch). Drop it and decode on the next selected-queue
            // sample — the same stale-sample rule as the D4 steer guard above.
            // (Without the drop the stale qLang below would clobber the rebound
            // lang and the stale bytes would be fed to the new decoder.)
            Object tqBefore = target.queue;
            tryAcceptIdentity(target);
            if (target == null || target.queue != tqBefore) return false;
        }
        if (target.decoder == null && !target.targetDisabled) {
            String lang = !qLang.isEmpty() ? qLang
                    : (target.identified ? target.lang : "");
            if (!lang.isEmpty() && !lang.equals(target.lang)) {
                target.lang = lang;
                updateTargetKey(target);
            }
            if (target.down == null) {
                // Two-stage 48k->12k->4k decimation (~204 taps/output vs 428 single-stage):
                // the same fastCascade the detector path builds stored templates with
                // (DemuxFeatureFetcher), so live features stay comparable with them.
                target.down = new MonoDownsampler(Track.SR, LiveEar::onPcm, null, true);
                target.monoMix = new LiveEarMonoMix(target.down);
            } else {
                target.down.reset();
            }
            if (!openDecoder(target)) return false; // stop pending: drop the sample, no decoder
            target.decoderName = LiveEarCodec.describe(target.decoder);
        }
        probeTargetIdentityIfNeeded(target);
        flushPendingSaves(target);
        return true;
    }

    /** A new target starts with NO identity and a fresh retry budget. */
    private static void createTarget(Object aq, String mime, int sr, int ch, int pcmEnc,
                                     List<byte[]> csd, String lang, int epoch) {
        clearIdentityCache();
        // SP-19: per-file status counters (old: global skip_window=9472 from the
        // previous episode polluted every status line of the next one).
        skipWindowFrames = 0;
        // CFX D5/D7: fresh per-target budgets (drop give-up count; pre-target
        // deadline already cleared by clearIdentityCache, reset explicitly here
        // so the next pre-target episode starts fresh even if inlined).
        offSelDrops = 0;
        preTargetSinceMs = 0;
        Target t = new Target();
        t.seq = ++targetSeq;
        long nowMs = now();
        t.startMs = nowMs;
        t.queue = aq;
        t.mime = mime;
        t.sampleRate = sr;
        t.channels = ch;
        t.pcmEncoding = pcmEnc;
        t.csd = csd;
        if (lang != null) t.lang = lang;
        t.epoch = epoch;
        t.resetGenSeen = resetGen;
        t.lastAtMs = nowMs;
        t.lastLogMs = nowMs;
        t.lastDurCheckMs = nowMs;
        t.lastSwitchPollMs = nowMs;
        target = t;
    }

    private static boolean formatDiffers(Target t, String mime, int sr, int ch, int pcmEnc) {
        if (mime != null && !mime.isEmpty() && !mime.equals(t.mime)) return true;
        if (sr > 0 && t.sampleRate > 0 && sr != t.sampleRate) return true;
        if (ch > 0 && t.channels > 0 && ch != t.channels) return true;
        if (LiveEarCodec.isRawPcmMime(mime) && pcmEnc != t.pcmEncoding) return true;
        return false;
    }

    /**
     * Adopt the cached identity for this target only when the read happened AFTER the
     * target started (idSeq >= seq), the cached duration agrees with the stream
     * duration known to the tap within 2 percent when both are known, AND the read is
     * not the retired previous item (same-duration consecutive episodes defeat the
     * duration check alone: the item token distinguishes them). Otherwise retry.
     */
    private static void tryAcceptIdentity(Target t) {
        if (t == null || t.identified) return;
        if (!idValid || idSeq < t.seq) {
            maybePostIdentityRefresh();
            return;
        }
        // Stale read left over from the previously finalized item: the bridge had not
        // caught up when this target's samples arrived. Never adopt, never save under it.
        // A non-empty token that differs from retiredToken proves a new playback item even
        // when the same episode is re-opened on the same URL.
        String tok = idToken != null ? idToken : "";
        if (!tok.isEmpty() && tok.equals(retiredToken)) {
            maybePostIdentityRefresh();
            return;
        }
        boolean newToken = !tok.isEmpty() && !tok.equals(retiredToken);
        if (!newToken && !idUrl.isEmpty() && idUrl.equals(retiredUrl)
                && !idVideo.isEmpty() && idVideo.equals(retiredVideoId)) {
            maybePostIdentityRefresh();
            return;
        }
        double lenSec = parseLen(idLenSec);
        if (lenSec <= 0 || !durationAgrees(lenSec, t)) {
            maybePostIdentityRefresh();
            return;
        }
        // SP-305: a target whose SampleQueue is already released/finalizing must never adopt a
        // fresh post-bump token right before finalizeTarget("release") retires it.
        synchronized (LOCK) {
            if (finalizeRequested && t.epoch <= finalizeEpoch) return;
        }
        t.videoId = idVideo;
        t.url = idUrl;
        t.dur = lenSec;
        t.acceptedSeq = idSeq;
        t.itemToken = tok;
        t.acceptedLen = lenSec;
        String tappedLang = t.lang == null ? "" : t.lang;
        String playerLang = TrackChooser.normalize(idLang);
        int playerCh = (int) parseLen(idChannels);
        if (tappedLang.isEmpty() && !playerLang.isEmpty()) {
            t.lang = playerLang;
        }
        // CFX D3: mark identified with windows still null so the follow below can
        // steer (it requires identified + itemToken) and a wrong-track finalize
        // runs before any window exists (save skipped, no wrong-track template;
        // no false identity-unavailable line since identified is already true).
        t.identified = true;
        // The player's own selection decides which queue is tapped; only without one does the tapped track
        // keep steering the next item's queue choice (the rule before this change).
        if (playerLang.isEmpty() && t.lang != null && !t.lang.isEmpty()) selectedLang = t.lang;
        String followLang = followPlayerSelection(t);
        boolean moved = followLang != null;
        // Snapshot the selected queue AFTER the follow (the follow may have moved
        // activeQueue). Do not require moved: an already-steered tap returns null
        // yet still sits on the wrong queue with wrong-track PCM buffered.
        Object selQ = null;
        Queue sel = null;
        synchronized (LOCK) {
            selQ = activeQueue;
            sel = queues.get(selQ);
        }
        boolean hasSelected = sel != null && !playerLang.isEmpty() && playerLang.equals(sel.lang);
        // SP-19: the target bound the first queue (jpn) while the player plays eng.
        // Same-queue empty-lang adopts above and keeps PCM; a distinct selected
        // queue with decoded output finalizes (head lost, analysis only — tap
        // samples are copies); with no decoded output rebind at once. No
        // selected queue falls back without finalizing (no finalize loop).
        boolean wrongTrack = hasSelected && selQ != t.queue && !playerLang.equals(tappedLang);
        boolean rebound = false;
        if (wrongTrack) {
            boolean decoded = t.totalDecodedSec > 0 || t.pendingSamples > 0;
            if (decoded) {
                finalizeTarget("track-switch");
                return;
            }
            // CFX D6: the decoder (if any) was opened for the old track's
            // format: release it so the next sample reopens for the new one
            // instead of feeding eng frames to a jpn-config decoder. Copy
            // mime too, never keep the old CSD or epoch (wrong-CSD decode /
            // stale-epoch is the same SP-19 wrong-config class).
            if (t.decoder != null) releaseDecoder(t, true);
            if (sel.mime != null && !sel.mime.isEmpty()) t.mime = sel.mime;
            t.csd = csdUsable(sel.csd) ? sel.csd : null;
            t.epoch = sel.epoch;
            t.queue = selQ;
            t.lang = playerLang;
            if (sel.sampleRate > 0) t.sampleRate = sel.sampleRate;
            if (sel.channels > 0) t.channels = sel.channels;
            t.pcmEncoding = sel.pcmEncoding;
            tappedLang = playerLang;
            rebound = true;
            synchronized (PCM_LOCK) { pcmFifo.clear(); pcmFifoBytes = 0; }
        }
        t.windows = new LiveEarWindows(lenSec);
        replayPendingPcm(t);
        if (!playerLang.isEmpty() && tappedLang.isEmpty()) trackFallback(t, "queue-lang-unknown");
        rememberPlayed(t.videoId, t.lang, t.channels);
        updateTargetKey(t);
        if (!t.startLogged && t.sampleRate > 0) {
            t.startLogged = true;
            t.liveStartMs = now();
            boolean viaPlayer = !playerLang.isEmpty() && !tappedLang.isEmpty()
                    && playerLang.equals(tappedLang) && (!moved || rebound);
            if (t.decoder != null) t.decoderName = LiveEarCodec.describe(t.decoder);
            String dec = !t.decoderName.isEmpty() ? t.decoderName : LiveEarCodec.routeName(t.mime);
            String line = "live-ear start mime=" + t.mime + " sr=" + t.sampleRate
                    + " ch=" + t.channels + " lang=" + (t.lang == null || t.lang.isEmpty() ? "-" : t.lang)
                    + " dur=" + Math.round(t.dur)
                    + " sel=" + (playerLang.isEmpty() ? "-" : playerLang) + "/" + Math.max(0, playerCh)
                    + " via=" + (viaPlayer ? "player-selected" : "fallback")
                    + " decoder=" + dec;
            lastStartLine = line;
            Log.i(TAG, line);
        }
    }

    private static boolean trackLangChanged(Target t, String sampleLang) {
        return t != null && t.lang != null && !t.lang.isEmpty()
                && sampleLang != null && !sampleLang.isEmpty() && !sampleLang.equals(t.lang);
    }

    /** One "live-ear track fallback" line per target and reason: the tap keeps the choice it had. */
    static void trackFallback(Target t, String reason) {
        if (t == null || t.trackFallbackLogged.contains(reason + ";")) return;
        t.trackFallbackLogged += reason + ";";
        String line = "live-ear track fallback reason=" + reason
                + " tapped=" + (t.lang == null || t.lang.isEmpty() ? "-" : t.lang) + "/" + t.channels
                + " sel=" + (selectedLang.isEmpty() ? "-" : selectedLang) + "/" + selectedCh;
        lastTrackLine = line;
        try {
            Log.i(TAG, line);
        } catch (Throwable ignored) {}
    }

    /**
     * Item token with the in-place restart generation stripped: tokens that differ only in
     * liveEarGen (same session, mediaGeneration, media hash, video id and url) describe the
     * same item restarted in place (error/IDLE recovery), not a new episode.
     */
    static String baseToken(String tok) {
        if (tok == null) return "";
        int c1 = tok.indexOf(':'), c2 = c1 < 0 ? -1 : tok.indexOf(':', c1 + 1);
        int dash = c1 < 0 ? -1 : tok.indexOf('-', c1 + 1);
        return (dash > c1 + 1 && dash < c2) ? tok.substring(0, dash) + tok.substring(c2) : tok;
    }

    /**
     * Makes the tap follow the audio track the player has selected: its language and channel count come from
     * the identity read (the bridge's selected-audio read of the player; a track change shows within the
     * 30 s identity refresh). The active queue becomes the best match for that selection; with no queue of that
     * language, or no selection readable, the tap keeps the choice it had and says why. Returns the language of
     * the queue the tap moved to ("" when it has none), or null when the tap did not move. Worker thread only.
     */
    static String followPlayerSelection(Target t) {
        if (t == null || !t.identified || !idValid || idSeq < t.seq) return null;
        String tok = idToken != null ? idToken : "";
        if (!tok.isEmpty() && t.itemToken != null && !t.itemToken.isEmpty() && !tok.equals(t.itemToken)) {
            // Same item restarted in place (liveEarGen bump only): adopt the fresh token so the
            // tap keeps following the player's selection instead of going deaf to track changes.
            if (baseToken(tok).equals(baseToken(t.itemToken))) {
                t.itemToken = tok;
            } else {
                return null;
            }
        }
        String pl = TrackChooser.normalize(idLang);
        if (pl.isEmpty()) {
            trackFallback(t, "player-selection-unknown");
            return null;
        }
        selectedLang = pl;
        selectedCh = Math.max(0, (int) parseLen(idChannels));
        synchronized (LOCK) {
            int have = selScore(queues.get(activeQueue));
            Object best = null;
            Queue bq = null;
            for (Map.Entry<Object, Queue> e : queues.entrySet()) {
                Queue q = e.getValue();
                if (q.ignored || q.encrypted) continue;
                int sc = selScore(q);
                if (sc > have) {
                    best = e.getKey();
                    bq = q;
                    have = sc;
                }
            }
            if (best != null) {
                Queue from = queues.get(activeQueue);
                switchActiveQueueLocked(best, bq);
                String line = "live-ear track follow from=" + (from == null || from.lang.isEmpty() ? "-" : from.lang)
                        + "/" + (from == null ? 0 : from.channels) + " to=" + bq.lang + "/" + bq.channels
                        + " via=player-selected";
                lastTrackLine = line;
                Log.i(TAG, line);
                return bq.lang;
            }
            if (have == 0) {
                trackFallback(t, "no-queue-for-selected");
            }
        }
        return null;
    }

    /**
     * Cached player duration vs the given length, within 2 percent when both are known.
     * Unknown on either side passes (the sequence decides); agreement latches durConfirmed.
     */
    private static boolean durationAgrees(double lenSec, Target t) {
        long dms;
        try {
            dms = settings.durationMs();
        } catch (Throwable ignored) {
            return true;
        }
        if (dms <= 0 || lenSec <= 0) return true;
        boolean ok = Math.abs(dms / 1000.0 - lenSec) <= 0.02 * lenSec;
        if (ok && t != null) t.durConfirmed = true;
        return ok;
    }

    /** Save-time guard: only the target's own accepted identity may be stored. */
    private static boolean saveAllowed(Target t) {
        if (t == null || !t.identified || t.acceptedSeq < t.seq) return false;
        long dms;
        try {
            dms = settings.durationMs();
        } catch (Throwable ignored) {
            return true;
        }
        if (dms <= 0 || t.acceptedLen <= 0) return true;
        if (Math.abs(dms / 1000.0 - t.acceptedLen) <= 0.02 * t.acceptedLen) return true;
        return t.durConfirmed;
    }

    /**
     * Same-queue item reuse has no queue signal; the player duration changing away from
     * the accepted length is the worker-visible tell. Persist 3 checks (2 s apart) so a
     * transition transient cannot thrash the target, then restart fresh.
     */
    private static boolean checkTargetStillCurrent(Target t) {
        long nowMs = now();
        if (nowMs - t.lastDurCheckMs >= 2_000L) {
            t.lastDurCheckMs = nowMs;
            long dms = -1;
            try {
                dms = settings.durationMs();
            } catch (Throwable ignored) { /* unknown */ }
            if (dms > 0 && t.acceptedLen > 0) {
                if (Math.abs(dms / 1000.0 - t.acceptedLen) <= 0.02 * t.acceptedLen) {
                    t.durStrikes = 0;
                    t.durConfirmed = true;
                } else if (++t.durStrikes >= 3) {
                    finalizeTarget("duration-switch");
                    return false;
                }
            }
        }
        checkVideoSwitch(t);
        return target == t;
    }

    /**
     * Adopt an in-place liveEarGen bump here (the same item restarted after an
     * error/IDLE recovery keeps its windows); when the cache holds a post-start read of a
     * DIFFERENT video or a different item token (bridge caught up while the tap was ahead),
     * finalize so the next sample starts a fresh target with a fresh budget. The cache
     * re-reads at most every 30 s.
     */
    static void checkVideoSwitch(Target t) {
        if (t == null || !t.identified) return;
        // A post-start read of a DIFFERENT video whose duration also agrees with the
        // stream: the bridge caught up while the tap was ahead. Confirm twice (two
        // 30 s polls) so one lagging read cannot thrash the target, then finalize so
        // the next sample starts fresh with a fresh budget.
        // The token arm covers same-video-id item changes (replay / re-resolve) and
        // same-duration episodes the duration check cannot tell apart.
        boolean vidChanged = idValid && idSeq >= t.seq && !idVideo.isEmpty() && !idVideo.equals(t.videoId)
                && durationAgrees(parseLen(idLenSec), null);
        String tok = idToken != null ? idToken : "";
        // Same item restarted in place (liveEarGen bump only): adopt the fresh token so the
        // 30 s refresh does not mistake an error/IDLE recovery for a new episode.
        if (!tok.isEmpty() && t.itemToken != null && !t.itemToken.isEmpty() && !tok.equals(t.itemToken)
                && baseToken(tok).equals(baseToken(t.itemToken))) {
            t.itemToken = tok;
        }
        boolean tokenChanged = idValid && idSeq >= t.seq && !tok.isEmpty() && !t.itemToken.isEmpty()
                && !tok.equals(t.itemToken);
        if (vidChanged || tokenChanged) {
            String key = vidChanged ? idVideo : ("token:" + tok);
            if (key.equals(t.switchVid)) {
                if (++t.switchPolls >= 2) {
                    finalizeTarget("video-switch");
                    return;
                }
            } else {
                t.switchVid = key;
                t.switchPolls = 1;
            }
        } else {
            t.switchVid = "";
            t.switchPolls = 0;
        }
        long nowMs = now();
        if (nowMs - t.lastSwitchPollMs < 30_000L) return;
        t.lastSwitchPollMs = nowMs;
        try {
            Looper main = Looper.getMainLooper();
            boolean posted = main != null && new Handler(main).post(idRefresher);
            if (!posted) {
                // No main queue (unit tests): run inline. Off the main thread the
                // bridge only returns its cache: never touches the player, never waits.
                try { idRefresher.run(); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) { /* best effort; the next poll retries */ }
    }

    /**
     * Creates the target's decoder; a Dolby one is flagged as opening until it is assigned (stop hooks see it).
     * False, nothing created, when a stop is pending, i.e. the start gate is shut (every stop/reset/error hook shuts it;
     * finalizeRequested is not read: it can be stale where no worker loop clears it). Check and flag share one LOCK hold.
     */
    private static boolean openDecoder(Target t) throws DemuxException {
        // RL-15: a track that decoded nothing for NO_DECODE_GIVE_UP_MS after its start stays shut
        // for this target (samples drop cheaply); a track change clears the latch first.
        if (t != null && t.noDecodeGaveUp) return false;
        ensureEarGuardDir();
        boolean dolby = LiveEarCodec.AndroidFactory.isDolbyMime(t.mime);
        if (dolby) {
            if (dolbyRouteIsFfmpeg(t.mime)) {
                // SP-121: in-process FFmpeg first (49 ms of CPU per audio second against 131 on the vendor
                // decoder, measured). It never touches the vendor codec service, so none of the vendor
                // gates below apply; if it fails, the route switches itself off and the rebuild lands below.
                t.decoder = createDolbyFfmpegPreferredForTarget(t);
                return true;
            }
            // Review of SP-121: the route let this track start inside the hold of the vendor decoders (new player
            // not settled, or the quiet period after a player codec error). If FFmpeg then failed, the rebuild
            // must not open a vendor decoder inside that hold: no decoder now, and the dolbyHeld check of the
            // worker keeps the samples queued until the hold ends.
            if (LiveEarCodec.earRouteWasOff(t.mime) && dolbyStartHeld(t.mime)) return false;
            if (dolbyErrorQuiet() && !dolbyResetHeld() && dolbyFfmpegBypass(t.mime)) {
                // Vendor Dolby MediaCodec stays shut for the error-quiet period; decode in-process via FFmpeg.
                t.decoder = createDolbyFfmpegForTarget(t);
                return true;
            }
            synchronized (LOCK) {
                if (dolbyGateShutForLive()) return false;
                dolbyOpening = true;
            }
        }
        try {
            t.decoder = createDecoderForTarget(t);
        } finally {
            if (dolby) dolbyOpening = false;
        }
        return true;
    }

    /**
     * SP-121: gives the listener's FFmpeg route its crash-guard folder, keyed by the installed build like the
     * detector's (a route switched off after a crash gets a fresh try on the next install). Without a files
     * dir or a build id there is no folder and the route stays off. Worker thread; cheap after the first call.
     */
    static void ensureEarGuardDir() {
        if (LiveEarCodec.earGuardDir != null) return;
        try {
            File base = settings.filesDir();
            String build = settings.buildId();
            if (base == null || build == null || build.isEmpty()) return;
            LiveEarCodec.earGuardDir = new File(base, "oneahead/ffmpeg-guard-ear-" + Integer.toHexString(build.hashCode()));
        } catch (Throwable ignored) { /* no folder, no route */ }
    }

    private static LiveEarCodec.Decoder createDolbyFfmpegPreferredForTarget(Target t) {
        AudioDecoder.Output out = t.monoMix != null ? t.monoMix : (AudioDecoder.Output) t.down;
        LiveEarCodec.Decoder d = LiveEarCodec.createDolbyFfmpegPreferred(t.mime,
                t.sampleRate <= 0 ? 48000 : t.sampleRate, Math.max(1, t.channels), t.csd, out);
        t.decoderHeaderSent = csdUsable(t.csd);
        if (t.decoderHeaderSent) {
            t.decoderHeaderMime = t.mime;
            t.decoderHeader = t.csd.get(0).clone();
        }
        t.decoderFlushed = false;
        return d;
    }

    private static LiveEarCodec.Decoder createDolbyFfmpegForTarget(Target t) {
        AudioDecoder.Output out = t.monoMix != null ? t.monoMix : (AudioDecoder.Output) t.down;
        LiveEarCodec.Decoder d = LiveEarCodec.createDolbyFfmpeg(t.mime,
                t.sampleRate <= 0 ? 48000 : t.sampleRate, Math.max(1, t.channels), t.csd, out);
        t.decoderHeaderSent = csdUsable(t.csd);
        if (t.decoderHeaderSent) {
            t.decoderHeaderMime = t.mime;
            t.decoderHeader = t.csd.get(0).clone();
        }
        t.decoderFlushed = false;
        return d;
    }

    private static LiveEarCodec.Decoder createDecoderForTarget(Target t) throws DemuxException {
        LiveEarCodec.Factory f = codecFactory();
        AudioDecoder.Output out = t.monoMix != null ? t.monoMix : (AudioDecoder.Output) t.down;
        LiveEarCodec.Decoder d = f.create(t.mime, t.sampleRate <= 0 ? 48000 : t.sampleRate,
                Math.max(1, t.channels), t.pcmEncoding, t.csd, out);
        // What a later recovery rebuilds with (and what the recover line reports): whether a
        // usable csd was handed over now. The retained copy is only ever replaced by a usable
        // header of the current mime: a headerless (re)create (a mid-stream format event with
        // no init data) must not disarm the recovery that follows it, and a header from
        // another mime must never be adopted. The flush state restarts clean with every decoder.
        t.decoderHeaderSent = csdUsable(t.csd);
        if (t.decoderHeaderSent) {
            t.decoderHeaderMime = t.mime;
            t.decoderHeader = t.csd.get(0).clone();
        }
        t.decoderFlushed = false;
        LiveEarCodec.setFlacResetLogCap(d, Math.max(0, 20 - t.flacResetLogs));
        return d;
    }

    /** A csd list the factory can build a decoder from (usable first entry). */
    static boolean csdUsable(List<byte[]> csd) {
        return csd != null && !csd.isEmpty() && csd.get(0) != null && csd.get(0).length > 0;
    }

    /**
     * If the track lost its csd after the decoder was created (e.g. a mid-stream format
     * change carrying no init data), hand the recovery rebuild the header kept at
     * (re)create time instead of rebuilding headerless. Only for the mime the header
     * was recorded for: a header from another track must never become this one's csd-0.
     */
    private static void adoptRetainedHeader(Target t) {
        if (t != null && !csdUsable(t.csd) && t.decoderHeader != null && t.decoderHeader.length > 0
                && t.decoderHeaderMime.equals(t.mime)) {
            t.csd = java.util.Collections.singletonList(t.decoderHeader.clone());
        }
    }

    static void probeTargetIdentityIfNeeded(Target t) {
        // File identity (size/hash) is probed only for an identified target: the URL is
        // meaningless before the item is bound. The worker never touches the player here.
        // Production (AndroidSettings, worker thread) never blocks on the network: the
        // head read runs on a single background daemon thread (probeInFlight guard),
        // paused while the player is BUFFERING, with exponential backoff up to
        // PROBE_MAX_TRIES tries (~3 min). Unit-test Settings run inline.
        if (t == null || !t.identified) return;
        if (t.size > 0 && t.hash != 0) return;
        if (t.url.isEmpty()) return;
        boolean async = !suppressThreadForTest && settings instanceof AndroidSettings;
        if (!async) {
            long retryIntervalMs = 5_000L;
            if (now() - t.probeAtMs < retryIntervalMs) return;
            if (t.probeTries >= PROBE_MAX_TRIES) {
                if (!t.probeGaveUp) {
                    t.probeGaveUp = true;
                    try {
                        Log.i(TAG, "live-ear identity probe gave up tries=" + t.probeTries);
                    } catch (Throwable ignored) {}
                }
                return;
            }
            t.probeAtMs = now();
            t.probeTries++;
            long[] probe = null;
            try {
                probe = settings.probeIdentity(t.url);
            } catch (Throwable ignored) { /* fail-soft: the next gate retries */ }
            if (probe != null && probe.length >= 2 && probe[0] > 0 && probe[1] != 0) {
                t.size = probe[0];
                t.hash = probe[1];
                updateTargetKey(t);
            }
            return;
        }
        long n = now();
        if (n < t.probeNextMs) return;
        if (t.probeTries >= PROBE_MAX_TRIES_ASYNC) {
            if (!t.probeGaveUp) {
                t.probeGaveUp = true;
                try {
                    Log.i(TAG, "live-ear identity probe gave up tries=" + t.probeTries);
                } catch (Throwable ignored) {}
            }
            return;
        }
        // Pause while the player is buffering (no network during rebuffer).
        try {
            String hr = PlaybackGovernor.shared().holdReason(PlaybackGovernor.Kind.LISTENER);
            if (PlaybackGovernor.BUFFERING.equals(hr)) {
                t.probeNextMs = n + 5_000L;
                return;
            }
        } catch (Throwable ignored) { /* fail-soft: probe anyway */ }
        synchronized (LOCK) {
            if (t.probeInFlight) return;
            t.probeInFlight = true;
        }
        t.probeTries++;
        t.probeAtMs = n;
        long shift = Math.max(0, Math.min(t.probeTries - 1, 4));
        long backoff = PROBE_RETRY_BASE_MS << shift;
        if (backoff <= 0 || backoff > PROBE_RETRY_CAP_MS) backoff = PROBE_RETRY_CAP_MS;
        t.probeNextMs = n + backoff;
        final String url = t.url;
        final Target ft = t;
        Thread th = new Thread(() -> {
            long[] probe = null;
            try {
                probe = settings.probeIdentity(url);
            } catch (Throwable ignored) { /* fail-soft */ }
            try {
                synchronized (LOCK) {
                    ft.probeInFlight = false;
                    if (probe != null && probe.length >= 2 && probe[0] > 0 && probe[1] != 0) {
                        ft.size = probe[0];
                        ft.hash = probe[1];
                    }
                }
                if (probe != null && probe.length >= 2 && probe[0] > 0 && probe[1] != 0) {
                    updateTargetKey(ft);
                }
            } catch (Throwable ignored) { /* fail-soft */ }
        }, "live-ear-probe");
        try {
            th.setDaemon(true);
        } catch (Throwable ignored) { /* best effort */ }
        try {
            th.start();
        } catch (Throwable bad) {
            synchronized (LOCK) {
                ft.probeInFlight = false;
            }
        }
    }

    private static void updateTargetKey(Target t) {
        if (t.videoId.isEmpty() || t.size <= 0 || t.hash == 0) return;
        String want = t.lang;
        t.key = want == null || want.isEmpty()
                ? OneAheadStores.key(t.videoId, t.size, t.hash)
                : OneAheadStores.key(t.videoId, t.size, t.hash, want);
    }

    private static void flushPendingSaves(Target t) {
        // Live-head export is keyed by (videoId, urlHash, lang): it needs only the accepted
        // identity, never the probe's file size/hash, so milestones export while the probe
        // is still in flight. The FeatureStore saves below keep their key/size guard.
        if (t != null && t.identified && t.windows != null) {
            maybeExportLiveHead(t, t.windows.headDone());
        }
        if (t == null || !t.identified || t.windows == null || t.key.isEmpty() || t.size <= 0) return;
        if (t.windows.headDone() && !t.headSaved) {
            if (saveWindows("head", (int) t.windows.headLenSec)) {
                t.headSaved = true;
            }
        }
        if (t.windows.tailDone() && !t.tailSaved) {
            if (saveWindows("tail", (int) t.windows.tailLenSec)) {
                t.tailSaved = true;
            }
        }
    }

    /** Live-head milestones (SP-10): contiguous 0-anchored head seconds exported to LiveHeadCache. */
    static final int[] LIVE_HEAD_MILESTONES = {60, 120, 180, 240};

    /**
     * Contiguous heard head from file-clock 0: the end of the first heard span when it starts
     * at 0, else 0. A mid-episode seek-started session (first audio at an offset &gt; 0) has no
     * 0-anchored prefix, so it never exports.
     */
    static double contiguousHeadSec(Target t) {
        try {
            if (t == null || t.windows == null) return 0;
            java.util.List<double[]> spans = t.windows.headSpans();
            if (spans == null || spans.isEmpty()) return 0;
            double[] first = spans.get(0);
            if (first == null || first.length < 2 || first[0] > 1e-9) return 0;
            return Math.max(0, first[1]);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * SP-10 Part 2, worker thread only (called from {@link #flushPendingSaves} and
     * {@link #finalizeTarget}, which already do file I/O on the live-ear worker; never the
     * UI or player threads): as contiguous 0-anchored head audio reaches 60/120/180/240 s
     * (and the full prefix on {@code headDone} / finalize), build the head {@link Track} and
     * write it to {@link LiveHeadCache} keyed by {@code (videoId, streamUrlHash,
     * normalizedLang)} with the container duration. Zero network bytes (the key hashes the
     * URL; the audio is already decoded in RAM). Fail-soft: never throws into the worker.
     */
    static void maybeExportLiveHead(Target t, boolean force) {
        try {
            if (t == null || !t.identified || t.windows == null) return;
            if (!saveAllowed(t)) return;
            if (t.videoId == null || t.videoId.isEmpty()) return;
            if (t.url == null || t.url.isEmpty()) return;
            if (!(t.dur > 0)) return;
            double contig = contiguousHeadSec(t);
            if (contig < LIVE_HEAD_MILESTONES[0]) return;
            int want = 0;
            for (int m : LIVE_HEAD_MILESTONES) if (contig >= m) want = m;
            if (force && want <= t.liveHeadExportedSec && contig > t.liveHeadExportedSec) {
                want = (int) Math.floor(contig);
            }
            if (want <= t.liveHeadExportedSec) return;
            // SP-129: the export (a 60 s prefix build and a file) stopped the worker for 2.2-3.1 s on the TV, and
            // the 60 s mark falls inside the catch-up of every opening that starts in the first minute (round
            // ZTd, Mushi-Shi S1E2 and S1E5: 1.2 and 6.3 s of sound heard in those 2.2 and 3.1 s, at 8.5 times play
            // speed before and after). It waits until the pile is heard (the worker is then idle most of the
            // time), EXPORT_WAIT_MAX_MS at most; a finished head and a finalize (force) never wait.
            if (!force && catchingUp(t)) {
                long n = now();
                if (t.exportDueMs == 0) t.exportDueMs = n;
                if (n - t.exportDueMs < EXPORT_WAIT_MAX_MS) return;
            }
            t.exportDueMs = 0;
            // One-shot milestone work must not perturb the decode rate pacer: the budget
            // measures this thread's real CPU against (fake, in tests) wall time, so the
            // prefix FFT below would otherwise sleep the worker off. Advance the budget
            // baseline by exactly the export's CPU so the next fold counts decode only.
            long cpuBefore = threadCpuMs();
            Track head = t.windows.buildHeadPrefix(want);
            if (head == null || head.n <= 0) return;
            File base = settings.filesDir();
            if (base == null) return;
            LiveHeadCache cache = new LiveHeadCache(new File(base, "oneahead/live-head"));
            long urlHash = OneAheadStores.urlHash(t.url);
            String lang = TrackChooser.normalize(t.lang);
            cache.save(t.videoId, urlHash, lang, t.dur, head);
            if (cpuBefore >= 0 && t.budgetWallMs >= 0) {
                long cpuAfter = threadCpuMs();
                if (cpuAfter >= cpuBefore) t.budgetCpuMs += cpuAfter - cpuBefore;
            }
            t.liveHeadExportedSec = want;
            Log.i(TAG, "live-ear live-head saved secs=" + want
                    + " key=" + shortKey(LiveHeadCache.key(t.videoId, urlHash, lang)));
        } catch (Throwable ignored) { /* fail-soft: the next flush retries, playback never blocks */ }
    }

    /**
     * SP-41x, worker thread (called per decoded block from {@link #onPcm}): every fully heard
     * 10 s stretch of the head is written once to a small file, so the detector, which runs in
     * another process, can take the 20 s line-up windows of the playing file from sound the
     * player already decoded instead of reading the big file again. Unlike the live-head
     * export it needs no span that starts at 0 and no milestone. Same guards as that export
     * (accepted identity, known address and length). It costs nothing until a stretch
     * boundary is passed, and the file work is kept out of the decode budget the same way.
     * Fail-soft: without the files the detector reads the network slice, as before.
     */
    static void sp41xOnHeard(Target t, long ptsUs, int count) {
        try {
            if (t == null || !t.identified || t.windows == null || count <= 0) return;
            Sp41xHeard.Writer w = t.sp41xWriter;
            if (w == null) {
                final Target ft = t;
                w = new Sp41xHeard.Writer(new Sp41xHeard.Source() {
                    @Override public java.util.List<double[]> spans() {
                        LiveEarWindows lw = ft.windows;
                        return lw == null ? new java.util.ArrayList<double[]>() : lw.headSpans();
                    }
                    @Override public int copy(double fromSec, float[] dst, int len) {
                        LiveEarWindows lw = ft.windows;
                        return lw == null ? 0 : lw.copyRaw(false, fromSec, dst, len);
                    }
                });
                t.sp41xWriter = w;
            }
            double endSec = ptsUs / 1e6 + count / (double) Track.SR;
            if (!w.due(endSec)) return;
            if (!saveAllowed(t)) return;
            if (t.videoId == null || t.videoId.isEmpty() || t.url == null || t.url.isEmpty() || !(t.dur > 0)) return;
            File base = settings.filesDir();
            if (base == null) return;
            long cpuBefore = threadCpuMs();
            int before = w.written();
            int wrote = w.onHeard(Sp41xHeard.dir(new File(base, "oneahead")), t.videoId,
                    OneAheadStores.urlHash(t.url), TrackChooser.normalize(t.lang), t.dur, endSec);
            if (cpuBefore >= 0 && t.budgetWallMs >= 0) {
                long cpuAfter = threadCpuMs();
                if (cpuAfter >= cpuBefore) t.budgetCpuMs += cpuAfter - cpuBefore;
            }
            if (wrote > 0 && before == 0) {
                Log.i(TAG, "live-ear sp41x heard first stretch saved at_sec=" + (int) endSec);
            }
        } catch (Throwable ignored) { /* fail-soft: the detector reads the network slice */ }
    }

    private static LiveEarCodec.Factory codecFactory() {
        if (factoryOverride != null) return factoryOverride;
        return new LiveEarCodec.AndroidFactory();
    }

    /**
     * Player PCM fallback (AU-06): the player hands over already-decoded PCM.
     * No-op (zero lock/copy) on non-PCM passthrough encodings (e.g. 6) or
     * whenever the compressed tap is healthy (active queue with a live,
     * non-disabled decoder); otherwise the raw bytes are copied into the
     * bounded 512 KB pcmFifo, drained on live-ear via mono-mix/downsampler.
     * Never throws into the player.
     */
    public static void onPlayerPcm(ByteBuffer pcm, int encoding, int sampleRate, int channels, long ptsUs) {
        try {
            if (sessionDisabled || !gateOpen || pcm == null || pcm.remaining() <= 0) return;
            if (encoding != AudioDecoder.PCM_16BIT && encoding != AudioDecoder.PCM_FLOAT
                    && encoding != AudioDecoder.PCM_32BIT
                    && encoding != LiveEarCodec.ENCODING_PCM_24BIT_PACKED) {
                return;
            }
            Target t = target;
            if (t == null || (!t.targetDisabled && activeQueue != null)) return;
            int ch = Math.max(1, channels);
            int sr = sampleRate > 0 ? sampleRate : 48000;
            int bps = encoding == AudioDecoder.PCM_16BIT ? 2
                    : encoding == LiveEarCodec.ENCODING_PCM_24BIT_PACKED ? 3 : 4;
            int frameBytes = ch * bps;
            int capBytes = frameBytes > 0 ? (PCM_FIFO_CAP / frameBytes) * frameBytes : 0;
            if (capBytes <= 0) return;
            ByteBuffer dup = pcm.duplicate();
            int rem = dup.remaining();
            boolean cut = false;
            if (rem > capBytes) {
                int dropFrames = (rem - capBytes + frameBytes - 1) / frameBytes;
                int dropBytes = dropFrames * frameBytes;
                int keep = rem - dropBytes;
                if (keep <= 0) return;
                dup.position(dup.position() + dropBytes);
                dup.limit(dup.position() + keep);
                ptsUs += (dropFrames * 1_000_000L) / sr;
                cut = true;
            } else {
                int aligned = (rem / frameBytes) * frameBytes;
                if (aligned <= 0) return;
                dup.limit(dup.position() + aligned);
            }
            byte[] raw = new byte[dup.remaining()];
            dup.get(raw);
            synchronized (PCM_LOCK) {
                if (cut) pcmFifoDropped++;
                while (!pcmFifo.isEmpty() && pcmFifoBytes + raw.length > PCM_FIFO_CAP) {
                    PcmFifoEntry old = pcmFifo.pollFirst();
                    if (old == null) break;
                    pcmFifoBytes -= old.bytes.length;
                    pcmFifoDropped++;
                }
                pcmFifo.addLast(new PcmFifoEntry(raw, encoding, ch, sr, ptsUs));
                pcmFifoBytes += raw.length;
            }
        } catch (Throwable ignored) { /* fail-soft */ }
    }

    /** Drains the player-PCM fallback fifo through mono-mix/downsampler. Worker only. */
    static void drainPcmFifo() {
        Target t = target;
        if (t == null || (!t.targetDisabled && activeQueue != null)) return;
        if (t.down == null) {
            t.down = new MonoDownsampler(Track.SR, LiveEar::onPcm, null, true);
            t.monoMix = new LiveEarMonoMix(t.down);
        }
        for (;;) {
            PcmFifoEntry e;
            synchronized (PCM_LOCK) {
                e = pcmFifo.pollFirst();
                if (e == null) {
                    pcmFifoBytes = 0;
                    return;
                }
                pcmFifoBytes -= e.bytes.length;
            }
            try {
                ByteBuffer buf = ByteBuffer.wrap(e.bytes).order(ByteOrder.nativeOrder());
                AudioDecoder.Output out = t.monoMix != null ? t.monoMix : (AudioDecoder.Output) t.down;
                out.onDecoded(buf, e.encoding, e.channels, e.sampleRate, e.ptsUs);
                t.down.flushBlock();
            } catch (DemuxException de) {
                handleDemuxError(de, new Sample(new byte[0], 0, 0));
                return;
            } catch (Throwable ignored) {
                return;
            }
            if (target != t) return;
        }
    }

    /** 4 kHz mono from the downsampler, placed on the file clock. Runs on the worker thread. */
    static void onPcm(short[] mono, int count, int sampleRate, long ptsUs) {
        Target t = target;
        if (t == null) return;
        if (t.windows == null) {
            // Unidentified: buffer a copy for the replay at acceptance (the downsampler
            // reuses its block, so the copy is required). Capped; the excess drops.
            if (mono != null && count > 0) {
                if (t.pendingSamples < PENDING_CAP_SAMPLES) {
                    int n = Math.min(count, PENDING_CAP_SAMPLES - t.pendingSamples);
                    if (n > 0) {
                        t.pendingPcm.addLast(new PcmBlock(Arrays.copyOf(mono, n), n, ptsUs));
                        t.pendingSamples += n;
                    }
                    if (n < count) t.pendingDropped++;
                } else {
                    t.pendingDropped++;
                }
            }
        } else {
            t.windows.place(mono, count, ptsUs);
        }
        t.decodedSec += count / (double) Track.SR;
        t.totalDecodedSec += count / (double) Track.SR;
        flushPendingSaves(t);
        sp41xOnHeard(t, ptsUs, count);
    }

    /** Replay the pre-identity backlog into the freshly built windows. Runs on the worker thread. */
    private static void replayPendingPcm(Target t) {
        if (t == null || t.windows == null) return;
        PcmBlock b;
        while ((b = t.pendingPcm.pollFirst()) != null) {
            t.pendingSamples -= b.count;
            t.windows.place(b.mono, b.count, b.ptsUs);
        }
        t.pendingSamples = 0;
    }

    private static boolean saveWindows(String window, int secs) {
        if (target == null || !saveAllowed(target) || target.key.isEmpty() || target.size <= 0) return false;
        try {
            File base = settings.filesDir();
            if (base == null) return false;
            File dir = new File(base, "oneahead/features");
            LiveEarStore.ensureCurrent(dir);
            OneAheadStores.FeatureStore store = new OneAheadStores.FeatureStore(dir);
            EpisodeFeatures e = new EpisodeFeatures(target.videoId, target.size, target.hash,
                    target.lang.isEmpty() ? null : target.lang, target.dur, 0, false,
                    target.windows.buildHead(), target.windows.buildTail());
            store.save(target.key, e);
            writeLiveInfo(dir, target.key, target.windows.allDone(), target.windows.headRanges(),
                    target.windows.tailRanges());
            Log.i(TAG, "live-ear saved window=" + window + " secs=" + secs
                    + " key=" + shortKey(target.key));
            // No template build in the save: the pairwise build over up to 5
            // stored episodes ran here, on the playback thread, for tens of
            // seconds right after this line (device p48). It is deferred to
            // finalize; a template built from this episode's own saved window
            // serves later episodes, while this episode's live check keeps its
            // during-playback sources (detector and lookahead-heads seeds).
            if ("head".equals(window)) target.headBuildPending = true;
            else target.tailBuildPending = true;
            return true;
        } catch (IOException | RuntimeException bad) {
            disableAt("save", bad, "saveWindows");
            return false;
        }
    }

    private static void finalizeTarget() {
        finalizeTarget("finalize");
    }

    static void finalizeTarget(String reason) {
        finalizeTarget(reason, "");
    }

    static void finalizeTarget(String reason, String reloadPrefix) {
        Target t;
        synchronized (LOCK) {
            t = target;
            target = null;
            dolbyReleasing = dolbyLive(t); // visible to the stop hooks before the target disappears
            shedCapActive = false;
            shedGapPending = false;
            shedFlushPending = false;
        }
        warmedUp = false;
        warmFirstMs = 0;
        warmFirstUs = -1;
        if (t == null) {
            // Nothing was bound: never retire a read that may be the CURRENT item's.
            openReleaseGate();
            clearIdentityCache();
            return;
        }
        // The decoder goes FIRST: stop + release complete before the window save and its template
        // work, so the vendor codec service never sees a Dolby decoder stop in the middle of the
        // next player's start-up (tv26: DD onStop 1 ms before every codec-service death).
        long releasedMs = releaseDecoder(t);
        boolean saved = t.headSaved || t.tailSaved;
        try {
            if (t.windows != null && t.windows.anyCoverage() && saveAllowed(t)) {
                probeTargetIdentityIfNeeded(t);
                if (!t.key.isEmpty() && t.size > 0) {
                    EpisodeFeatures built = null;
                    boolean headBuilt = false, tailBuilt = false;
                    boolean unsavedComplete = (t.windows.headDone() && !t.headSaved)
                            || (t.windows.tailDone() && !t.tailSaved);
                    if (!t.windows.allDone() || unsavedComplete) {
                        File base = settings.filesDir();
                        if (base != null) {
                            File dir = new File(base, "oneahead/features");
                            LiveEarStore.ensureCurrent(dir);
                            OneAheadStores.FeatureStore store = new OneAheadStores.FeatureStore(dir);
                            EpisodeFeatures e = new EpisodeFeatures(t.videoId, t.size, t.hash,
                                    t.lang.isEmpty() ? null : t.lang, t.dur, 0, false,
                                    t.windows.buildHead(), t.windows.buildTail());
                            built = e;
                            store.save(t.key, e);
                            writeLiveInfo(dir, t.key, t.windows.allDone(), t.windows.headRanges(),
                                    t.windows.tailRanges());
                            Log.i(TAG, "live-ear saved partial head=" + t.windows.headRanges()
                                    + " tail=" + t.windows.tailRanges() + " key=" + shortKey(t.key));
                            saved = true;
                            // Template build where windows are saved (spec A): the release
                            // path covers what saveWindows missed — a completed-but-unsaved
                            // window, or a partial head (e.g. resume-only playback) that can
                            // still seed a template. Skipped when saveWindows already built.
                            if (t.windows.headDone() && !t.headSaved) {
                                enqueueBuild(dir, t.key, t.videoId, t.url, e, true,
                                        t.windows.headGaps());
                                headBuilt = true;
                            } else if (t.windows.heardEndSec() >= 30) {
                                enqueueBuild(dir, t.key, t.videoId, t.url, e, true,
                                        t.windows.headGaps());
                                headBuilt = true;
                            }
                            if (t.windows.tailDone() && !t.tailSaved) {
                                enqueueBuild(dir, t.key, t.videoId, t.url, e, false,
                                        t.windows.tailGaps());
                                tailBuilt = true;
                            }
                        }
                    }
                    // Builds deferred from the window saves (see saveWindows):
                    // queued here, run after the next target is attached and
                    // folded into its budget, never blocking that attach.
                    if ((t.headBuildPending && !headBuilt) || (t.tailBuildPending && !tailBuilt)) {
                        File base = settings.filesDir();
                        if (base != null) {
                            File dir = new File(base, "oneahead/features");
                            LiveEarStore.ensureCurrent(dir);
                            if (built == null) {
                                built = new EpisodeFeatures(t.videoId, t.size, t.hash,
                                        t.lang.isEmpty() ? null : t.lang, t.dur, 0, false,
                                        t.windows.buildHead(), t.windows.buildTail());
                            }
                            if (t.headBuildPending && !headBuilt) {
                                enqueueBuild(dir, t.key, t.videoId, t.url, built, true,
                                        t.windows.headGaps());
                            }
                            if (t.tailBuildPending && !tailBuilt) {
                                enqueueBuild(dir, t.key, t.videoId, t.url, built, false,
                                        t.windows.tailGaps());
                            }
                        }
                    }
                    maybeExportLiveHead(t, true);
                }
            }
        } catch (IOException | RuntimeException bad) {
            disableAt("finalize", bad, "finalizeTarget");
        } finally {
            if (!t.identified && !t.unavailableLogged) {
                // Identity never arrived: keep the line once per target, drop the audio.
                t.unavailableLogged = true;
                idUnavailableLogged = true;
                idUnavailableLogCount++;
                try { Log.i(TAG, "live-ear identity unavailable"); } catch (Throwable ignored) {}
            }
            // SP-305: validate same-item reload ownership on the worker thread (where t.identified and
            // t.itemToken are written and authoritative). Missing or foreign prefix falls back to "release".
            String effReason = reason;
            if ("same-item-reload".equals(effReason) && t.identified) {
                if (reloadPrefix == null || reloadPrefix.isEmpty()
                        || t.itemToken == null || !t.itemToken.startsWith(reloadPrefix)) {
                    effReason = "release";
                }
            }
            Log.i(TAG, "live-ear stop reason=" + effReason
                    + " vid=" + (t.videoId.isEmpty() ? "-" : t.videoId)
                    + " decoded_s=" + String.format(java.util.Locale.US, "%.1f", t.totalDecodedSec)
                    + " bytes=" + t.totalBytes
                    + " saved=" + (saved ? "yes" : "no")
                    + " released=" + (releasedMs >= 0 ? String.valueOf(releasedMs) : "none"));
            // An identified target's item is gone: retire it so a stale bridge read can
            // never validate the next target. An UNIDENTIFIED target (a stub queue, a
            // queue-switch restart) bound nothing: whatever the cache holds may be the
            // item that is still playing (tv21 Rings of Power: the queue-switch retired
            // the current item's read and the same item was rejected for 53 s), so only
            // clear it and let the bounded retry pick it up.
            // Retire what the TARGET owned, not what the cache holds: at a video-switch
            // finalize the cache already holds the NEXT item, which must stay usable.
            // A track switch, player-error, or same-item playlist reload ends the target, not the item: the same item must identify the next target.
            if (t.identified && !"track-switch".equals(effReason) && !"player-error".equals(effReason)
                    && !"same-item-reload".equals(effReason)) retireOwn(t);
            clearIdentityCache();
            synchronized (PCM_LOCK) { pcmFifo.clear(); pcmFifoBytes = 0; }
        }
    }

    /**
     * Stops and releases the target's decoder (the codec's own stop + release, worker thread; every
     * worker-side release goes through here so dolbyReleasing covers it) and opens the release gate. Returns the wall ms the release took, or -1 when the target had no
     * decoder (the stop line prints released=none then).
     */
    static long releaseDecoder(Target t) {
        return releaseDecoder(t, false);
    }

    /**
     * keepGate: a release inside the worker's own flow (decode error, codec change, flush recreate) that a
     * pending finalize request will follow does not open the gate; the finalize does, so a waiting hook
     * is not let go while a new decoder is about to open.
     */
    static long releaseDecoder(Target t, boolean keepGate) {
        long t0 = System.nanoTime();
        LiveEarCodec.Decoder d;
        synchronized (LOCK) {
            d = t.decoder;
            t.decoder = null;
            dolbyReleasing = d != null && LiveEarCodec.AndroidFactory.isDolbyMime(t.mime)
                    && LiveEarCodec.usesVendorDolby(d);
        }
        if (d != null) {
            t.flacGaps += LiveEarCodec.flacGaps(d);
            t.flacResets += LiveEarCodec.flacResets(d);
            t.flacResetLogs += LiveEarCodec.flacResetLogs(d);
        }
        try {
            if (d != null) {
                try {
                    d.release();
                } catch (Throwable ignored) {}
            }
        } finally {
            // cleared and opened under LOCK: a hook that saw the flag has armed its latch by now
            synchronized (LOCK) {
                dolbyReleasing = false;
                if (!(keepGate && finalizeRequested)) openReleaseGate();
            }
        }
        return d == null ? -1L : (System.nanoTime() - t0) / 1_000_000L;
    }

    private static void openReleaseGate() {
        java.util.concurrent.CountDownLatch g = releaseGate;
        if (g != null) g.countDown();
    }

    /**
     * Main-thread side of the gate: waits at most RELEASE_WAIT_MS for the worker's release. True only
     * when the release is known to be finished; a latch the cap already ran out on is not waited for
     * again within TEARDOWN_SPAN_MS (stop, release and session reset all arm the same latch).
     */
    private static boolean awaitRelease(java.util.concurrent.CountDownLatch g) {
        try {
            if (g.getCount() == 0) return true;
            if (Thread.currentThread() == worker) return false;
            if (g == gateTimedOut && System.nanoTime() - gateTimedOutNs < TEARDOWN_SPAN_MS * 1_000_000L) {
                return false;
            }
            if (g.await(RELEASE_WAIT_MS, java.util.concurrent.TimeUnit.MILLISECONDS)) return true;
            gateTimedOut = g;
            gateTimedOutNs = System.nanoTime();
            Log.i(TAG, "live-ear release wait timed out after " + RELEASE_WAIT_MS + " ms");
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        } catch (Throwable ignored) { /* fail-soft */ }
        return false;
    }

    static void writeLiveInfo(File dir, String key, boolean complete, String head, String tail) {
        File tmp = new File(dir, key + ".liveinfo.tmp");
        File dst = new File(dir, key + ".liveinfo");
        try (FileWriter w = new FileWriter(tmp)) {
            w.write("src=live\nstatus=" + (complete ? "complete" : "partial")
                    + "\nhead=" + head + "\ntail=" + tail + "\n");
        } catch (IOException bad) {
            return;
        }
        try {
            dst.delete();
            if (!tmp.renameTo(dst)) tmp.delete();
        } catch (RuntimeException ignored) {
            tmp.delete();
        }
    }

    /**
     * SP-77e measurement only: one "sp77e ear ..." line per second for 30 s after prepare
     * (target creation). Worker thread only; the throttle check allocates nothing, the line
     * is built only when it fires. Reads only (never writes files/stores, never changes flow).
     */
    static void maybeLogSp77e(Target t) {
        if (t == null) return;
        long n = now();
        long dt = n - t.startMs;
        if (dt < 0 || dt >= SP77E_WINDOW_MS || t.sp77eLogs >= 30) return;
        if (t.sp77eLogs > 0 && n - t.sp77eLastMs < SP77E_INTERVAL_MS) return;
        t.sp77eLastMs = n;
        t.sp77eLogs++;
        int pending;
        synchronized (LOCK) {
            pending = fifoBytes;
        }
        long bytes = t.totalBytes + Math.max(0, pending);
        double pts = t.maxTimeUs >= 0 ? t.maxTimeUs / 1e6
                : (t.latestTimeUs >= 0 ? t.latestTimeUs / 1e6 : -1.0);
        long bufferedUs = resolveBufferedTimeUs(t);
        double playheadSec = resolvePlayheadSec();
        String buf = bufferedUs < 0 ? "n/a"
                : (playheadSec < 0 ? String.format(java.util.Locale.US, "%.1f", bufferedUs / 1e6)
                : String.format(java.util.Locale.US, "%.1f", Math.max(0.0, bufferedUs / 1e6 - playheadSec)));
        String codec = t.mime == null || t.mime.isEmpty() ? "-" : t.mime;
        String line = String.format(java.util.Locale.US,
                "sp77e ear t=%.1f audioPtsMax=%.1f bytes=%d codec=%s ch=%d buf=%s",
                dt / 1000.0, pts, bytes, codec, t.channels, buf);
        lastSp77eLine = line;
        try {
            Log.i(TAG, line);
        } catch (Throwable ignored) { }
    }

    static void statusLog() {
        Target t = target;
        if (t == null) return;
        t.lastLogMs = now();
        double playheadSec = resolvePlayheadSec();
        long bufferedUs = resolveBufferedTimeUs(t);
        double ahead = (bufferedUs < 0 || playheadSec < 0)
                ? -1.0
                : Math.max(0.0, bufferedUs / 1e6 - playheadSec);
        int fifoSize;
        long capFrames, capRuns, capUs, dropAll, dropF, dropP;
        synchronized (LOCK) {
            fifoSize = fifoBytes;
            capFrames = shedCapFrames;
            capRuns = shedCapRuns;
            capUs = shedCapAudioUs;
            dropAll = droppedSamples;
            dropF = droppedFifo;
            dropP = droppedPending;
        }
        double shedSec = (capUs + parkAudioUs) / 1e6;
        Settings st = settings;
        long mainPolls = st instanceof AndroidSettings ? ((AndroidSettings) st).mainPollsSinceMark() : -1;
        long costMs = Math.round(costPerAudioSec(t) * 1000.0);
        String line = String.format(java.util.Locale.US,
                "live-ear ahead=%.1f fifo=%d dropped=%d decoded_s=%.1f cpu_ms=%d drop_fifo=%d drop_pend=%d mainpolls=%d shed_cap=%d/%d park=%d/%d skip_window=%d shed_s=%.1f cost_ms=%d",
                ahead, fifoSize, dropAll, t.decodedSec, t.cpuMs, dropF, dropP, mainPolls,
                capFrames, capRuns, parkFrames, parkRuns, skipWindowFrames, shedSec, costMs);
        lastStatusLine = line;
        Log.i(TAG, line);
        t.decodedSec = 0;
        t.cpuMs = 0;
    }

    /** App-main-thread playhead when known, else -1. Package-visible for the live matcher. */
    static double resolvePlayheadSec() {
        long sqPlayheadUs = -1;
        Object aq;
        synchronized (LOCK) {
            aq = activeQueue;
            Queue q = queues.get(aq);
            if (q != null && q.playheadTimeUs >= 0) {
                sqPlayheadUs = q.playheadTimeUs;
            }
        }
        if (aq != null) {
            long reflectedUs = inspectSampleQueuePlayheadUs(aq);
            if (reflectedUs >= 0) {
                sqPlayheadUs = reflectedUs;
                synchronized (LOCK) {
                    Queue q = queues.get(aq);
                    if (q != null) q.playheadTimeUs = reflectedUs;
                }
            }
        }
        if (sqPlayheadUs >= 0) {
            return sqPlayheadUs / 1e6;
        }
        long posMs = settings.positionMs();
        return posMs >= 0 ? posMs / 1000.0 : -1.0;
    }

    private static long resolveBufferedTimeUs(Target t) {
        synchronized (LOCK) {
            Sample tail = fifo.peekLast();
            if (tail != null && tail.timeUs >= 0) return tail.timeUs;
            Queue q = queues.get(activeQueue);
            if (q != null && q.lastTimeUs >= 0) return q.lastTimeUs;
        }
        return t.latestTimeUs >= 0 ? t.latestTimeUs : t.maxTimeUs;
    }

    // ---- SampleQueue reflection helpers (Media3 1.3.1) ------------------------

    private static synchronized void resolveSampleQueueFields(Class<?> cls) {
        if (sSqFieldsResolved) return;
        try {
            Class<?> c = cls;
            while (c != null && c != Object.class) {
                if ("androidx.media3.exoplayer.source.SampleQueue".equals(c.getName())
                        || hasField(c, "timesUs")) {
                    sSqTimesUs = findField(c, "timesUs");
                    sSqRelFirstIdx = findField(c, "relativeFirstIndex");
                    sSqReadPos = findField(c, "readPosition");
                    sSqLength = findField(c, "length");
                    sSqLargestDiscardedUs = findField(c, "largestDiscardedTimestampUs");
                    sSqSampleOffsetUs = findField(c, "sampleOffsetUs");
                    break;
                }
                c = c.getSuperclass();
            }
        } catch (Throwable ignored) {
        } finally {
            sSqFieldsResolved = true;
        }
    }

    private static boolean hasField(Class<?> c, String name) {
        try {
            c.getDeclaredField(name);
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }

    private static Field findField(Class<?> c, String name) {
        try {
            Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (Throwable e) {
            return null;
        }
    }

    static long inspectSampleQueuePlayheadUs(Object queue) {
        if (queue == null) return -1L;
        resolveSampleQueueFields(queue.getClass());
        if (sSqTimesUs == null || sSqRelFirstIdx == null || sSqReadPos == null || sSqLength == null) {
            return -1L;
        }
        try {
            synchronized (queue) {
                int len = sSqLength.getInt(queue);
                int readPos = sSqReadPos.getInt(queue);
                int relFirst = sSqRelFirstIdx.getInt(queue);
                long[] times = (long[]) sSqTimesUs.get(queue);
                if (times != null && times.length > 0 && len > 0 && readPos > 0) {
                    int idx = (relFirst + Math.min(readPos - 1, len - 1)) % times.length;
                    long t = times[idx];
                    if (t >= 0) return t;
                }
                if (sSqLargestDiscardedUs != null) {
                    long disc = sSqLargestDiscardedUs.getLong(queue);
                    if (disc >= 0) return disc;
                }
            }
        } catch (Throwable ignored) {}
        return -1L;
    }

    static int inspectSampleQueueReadPos(Object queue) {
        if (queue == null) return -1;
        resolveSampleQueueFields(queue.getClass());
        if (sSqReadPos == null) return -1;
        try {
            return sSqReadPos.getInt(queue);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    static long inspectSampleQueueOffsetUs(Object queue) {
        if (queue == null) return 0L;
        resolveSampleQueueFields(queue.getClass());
        if (sSqSampleOffsetUs == null) return 0L;
        try {
            return sSqSampleOffsetUs.getLong(queue);
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    // ---- tee ------------------------------------------------------------------

    private static Object teeProxy(Object queue, Queue q, Object reader) {
        try {
            ClassLoader cl = reader.getClass().getClassLoader();
            Class<?> iface = Class.forName("androidx.media3.common.DataReader", false, cl);
            return Proxy.newProxyInstance(cl, new Class<?>[]{iface}, new TeeHandler(queue, q, reader));
        } catch (Throwable bad) {
            return null;
        }
    }

    static final class TeeHandler implements InvocationHandler {
        final Object queue;
        final Queue q;
        final Object reader;
        /** DataReader.read resolved once at construction; never looked up per call. Null when unknown. */
        final Method readMethod;

        TeeHandler(Object queue, Queue q, Object reader) {
            this.queue = queue;
            this.q = q;
            this.reader = reader;
            this.readMethod = resolveReadMethod(reader);
        }

        /** The read Method of the DataReader interface the tee implements, resolved once. */
        private static Method resolveReadMethod(Object reader) {
            if (reader == null) return null;
            try {
                for (Class<?> c = reader.getClass(); c != null; c = c.getSuperclass()) {
                    for (Class<?> i : c.getInterfaces()) {
                        if ("androidx.media3.common.DataReader".equals(i.getName())) {
                            try {
                                return i.getMethod("read", byte[].class, int.class, int.class);
                            } catch (NoSuchMethodException next) { /* shape fallback below */ }
                        }
                    }
                }
            } catch (Throwable ignored) { /* shape fallback below */ }
            return null;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            Object out;
            try {
                out = method.invoke(reader, args);
            } catch (java.lang.reflect.InvocationTargetException e) {
                throw e.getCause() == null ? e : e.getCause();
            }
            try {
                // The proxy implements only DataReader.read: forward, copy the bytes read, return.
                // No reflection lookup per call (the Method was cached at construction), no logging.
                if (out instanceof Integer && args != null && args.length == 3
                        && args[0] instanceof byte[] && args[1] instanceof Integer && args[2] instanceof Integer
                        && (readMethod == null || readMethod.equals(method))) {
                    int off = (Integer) args[1];
                    int n = (Integer) out;
                    byte[] src = (byte[]) args[0];
                    if (!sessionDisabled && gateOpen && n > 0 && off >= 0 && n <= src.length - off
                            && !q.ignored && !q.encrypted) {
                        // One bounded copy outside the lock; only the enqueue takes LOCK.
                        byte[] owned = Arrays.copyOfRange(src, off, off + n);
                        synchronized (LOCK) {
                            if (!sessionDisabled && gateOpen && !q.ignored && !q.encrypted) {
                                q.pending.appendOwned(owned);
                                q.dataCalls++;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
            return out;
        }
    }

    // ---- helpers --------------------------------------------------------------

    public static String cacheKey(String episodeId, long size, long hash, String language) {
        String lang = TrackChooser.normalize(language);
        return lang.isEmpty() ? OneAheadStores.key(episodeId, size, hash)
                : OneAheadStores.key(episodeId, size, hash, lang);
    }

    static void rememberPlayed(String videoId, String lang, int channels) {
        try {
            String norm = TrackChooser.normalize(lang);
            if (norm.isEmpty() || videoId == null || videoId.isEmpty()) return;
            File base = settings.filesDir();
            if (base == null) return;
            new OneAheadStores.PlayedLangStore(new File(base, "oneahead")).save(videoId, norm, channels);
        } catch (Throwable ignored) {}
    }

    static void logSkipEncrypted(String mime) {
        if (encLogged) return;
        encLogged = true;
        try {
            Log.i(TAG, "live-ear skip encrypted mime=" + (mime == null || mime.isEmpty() ? "-" : mime));
        } catch (Throwable ignored) {}
    }

    static void disable(Throwable t) {
        disableAt("error", t, "unknown");
    }

    static void disableAt(String reason, Throwable t, String at) {
        if (sessionDisabled) return;
        sessionDisabled = true;
        synchronized (LOCK) {
            fifo.clear();
            fifoBytes = 0;
            for (Queue q : queues.values()) q.pending.clear();
            queues.clear();
            activeQueue = null;
            LOCK.notifyAll();
        }
        try {
            String msg = t == null ? "null"
                    : (t.getClass().getSimpleName() + (t.getMessage() != null ? "(" + t.getMessage() + ")" : ""));
            Log.i(TAG, "live-ear disabled: " + msg);
            String cls = t == null ? "null" : t.getClass().getName();
            String emsg = t == null ? "null" : String.valueOf(t.getMessage());
            Log.i(TAG, "live-ear disabled reason=" + reason + " err=" + cls + ": " + emsg
                    + " at=" + at);
        } catch (Throwable ignored) {}
    }

    /** Test seam: a fake wall clock (null in production). */
    interface Clock {
        long nowMs();
    }

    static Clock clockForTest;

    private static long now() {
        Clock c = clockForTest;
        return c != null ? c.nowMs() : System.currentTimeMillis();
    }

    private static double parseLen(String s) {
        try {
            return Double.parseDouble(s);
        } catch (RuntimeException bad) {
            return 0;
        }
    }

    private static String shortKey(String k) {
        if (k == null) return "-";
        return k.length() <= 12 ? k : k.substring(k.length() - 12);
    }

    private static Object objField(Object o, String name) {
        try {
            return o.getClass().getField(name).get(o);
        } catch (Exception bad) {
            return null;
        }
    }

    private static String strField(Object o, String name) {
        try {
            Object v = o.getClass().getField(name).get(o);
            return v == null ? "" : String.valueOf(v);
        } catch (Exception bad) {
            return "";
        }
    }

    /** Cached DecoderInputBuffer.timeUs Field per class: one lookup ever, then one volatile read per call. */
    private static final ConcurrentHashMap<Class<?>, Field> DIB_TIMEUS = new ConcurrentHashMap<>();

    private static long dibTimeUs(Object decoderInputBuffer) {
        try {
            Class<?> cls = decoderInputBuffer.getClass();
            Field f = DIB_TIMEUS.get(cls);
            if (f == null) {
                try {
                    f = cls.getField("timeUs");
                } catch (Throwable noField) {
                    return -1L;
                }
                Field prev = DIB_TIMEUS.putIfAbsent(cls, f);
                if (prev != null) f = prev;
            }
            Object v = f.get(decoderInputBuffer);
            return v instanceof Number ? ((Number) v).longValue() : -1L;
        } catch (Throwable bad) {
            return -1L;
        }
    }

    private static int intField(Object o, String name) {
        try {
            Object v = o.getClass().getField(name).get(o);
            return v instanceof Number ? ((Number) v).intValue() : 0;
        } catch (Exception bad) {
            return 0;
        }
    }

    @SuppressWarnings("unchecked")
    private static List<byte[]> csdField(Object format) {
        try {
            Object v = format.getClass().getField("initializationData").get(format);
            if (v instanceof List) return (List<byte[]>) v;
            return null;
        } catch (Exception bad) {
            return null;
        }
    }

    public static void resetForTest() {
        synchronized (LOCK) {
            queues.clear();
            fifo.clear();
            fifoBytes = 0;
            synchronized (PCM_LOCK) {
                pcmFifo.clear();
                pcmFifoBytes = 0;
                pcmFifoDropped = 0;
            }
            activeQueue = null;
            streamEpoch = 0;
            finalizeRequested = false;
            finalizeReason = "release";
            sameItemReloadMs = 0;
            sameItemReloadPrefix = "";
            finalizeReloadPrefix = "";
            finalizeEpoch = -1;
        }
        sessionDisabled = false;
        gateOpen = true;
        selectedLang = "";
        selectedCh = 0;
        lastTrackLine = "";
        lastStartLine = "";
        lastSeekFlushLine = "";
        lastFlacResyncLine = "";
        lastStatusLine = "";
        lastSp77eLine = null;
        lastCatchUpLine = null;
        catchUpLines = 0;
        lastNoDecodeLine = null;
        resetGen = 0;
        targetSeq = 0;
        // Full identity clear (cache AND retired): a leftover read from a previous test
        // must never validate or veto the next test's target. Production invalidate()
        // retires instead; reset is test-only isolation, not an item departure.
        clearIdentityCache();
        retiredToken = "";
        retiredVideoId = "";
        retiredUrl = "";
        idSeq = -1;
        idToken = "";
        idUnavailableLogCount = 0;
        clockForTest = null;
        sleeperForTest = null;
        cpuClockForTest = null;
        warmupForTest = false;
        cpuClockBroken = false;
        budgetSleptMs = 0;
        lastParkLine = null;
        lastCpuLine = null;
        paceSleptMs = 0;
        itemResetMs = 0;
        firstFrameMs = 0;
        playerErrorMs = 0;
        preStopErrLogged = false;
        releaseGate = null;
        dolbyReleasing = false;
        dolbyOpening = false;
        gateTimedOut = null;
        gateTimedOutNs = 0;
        droppedSamples = 0;
        droppedFifo = 0;
        droppedPending = 0;
        shedCapActive = false;
        shedLowMark = FIFO_LOW_MARK;
        shedGapPending = false;
        shedFlushPending = false;
        shedCapFrames = 0;
        shedCapRuns = 0;
        shedCapAudioUs = 0;
        parkFrames = 0;
        parkRuns = 0;
        parkAudioUs = 0;
        skipWindowFrames = 0;
        offSelDrops = 0;
        restartHold.clear();
        restartHoldTarget = null;
        restartReplaying = false;
        restartSwitches = 0;
        restartSeeks = 0;
        synchronized (LOCK) {
            pendingBuilds.clear();
        }
        lastSampleMs = 0;
        idReads = 0;
        warmedUp = false;
        warmFirstMs = 0;
        warmFirstUs = -1;
        encLogged = false;
        if (target != null && target.decoder != null) {
            try {
                target.decoder.release();
            } catch (Throwable ignored) {}
        }
        target = null;
        invalidateIdentityCache();
        workerRunning = false;
        offLogged = false;
        synchronized (unsupportedLogged) {
            unsupportedLogged.clear();
        }
        lastUnsupportedLine = "";
        unsupportedLogCount = 0;
        LiveEarCodec.resetForTest();
        try {
            LiveEarTemplate.pacer = () -> false;
            LiveEarTemplate.aborted = false;
        } catch (Throwable ignored) { /* test isolation only */ }
    }
}
