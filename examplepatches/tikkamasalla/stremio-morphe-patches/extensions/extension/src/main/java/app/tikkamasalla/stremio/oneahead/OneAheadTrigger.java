package app.tikkamasalla.stremio.oneahead;

import android.content.Context;
import android.util.Log;

import app.tikkamasalla.stremio.diag.PlaybackDiary;
import app.tikkamasalla.stremio.liveear.LiveEarTemplate;
import app.tikkamasalla.stremio.introskip.IntroSkipPrefs;
import app.tikkamasalla.stremio.introskip.NextPrep;
import app.tikkamasalla.stremio.introskip.StreamRanker;
import app.tikkamasalla.stremio.introskip.TestSources;
import app.tikkamasalla.stremio.introskip.TrackMemory;
import app.tikkamasalla.stremio.oneahead.demux.ByteBudget;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;
import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Android glue of the one-ahead wiring: joins "next episode prepared" (NextPrep)
 * with "skip lookup for it finished" (IntroSkipBridge prefetch). The checks that need the
 * app's own state run on a background thread here; the job itself (candidates, reads, decoding,
 * detection) runs in the worker process, so a native crash there cannot touch playback.
 * Every hook is fail-soft and none does IO on the caller's thread; resultsFor
 * is the one deliberate exception (a small synchronous store read for the player).
 * Links live only in memory; logs and the diary carry ids and counts, never a URL.
 */
public final class OneAheadTrigger {
    private static final String TAG = "OneAhead";
    static final int HEAD_BYTES = 16 * 1024;
    private static final long STALE_MS = 10_000L;
    /** Enough for the planner's floor when the file playing now is a finale and cannot vote. */
    private static final int MAX_STREAM_QUERIES = 3;
    /** Hard bound on asks per job, answered or not, so a dead addon cannot spin. */
    private static final int MAX_STREAM_ASKS = 6;

    /** Another episode may be asked while fewer than 3 asks have returned rows and fewer than 6 were made in all. */
    static boolean mayAsk(int usableAsks, int totalAsks) {
        return usableAsks < MAX_STREAM_QUERIES && totalAsks < MAX_STREAM_ASKS;
    }

    private OneAheadTrigger() {}

    // ---- player snapshot (written on the main thread, read by the guard) ------
    private static volatile int playerState;
    private static volatile long playerAtMs, sessionStartMs, lastSeekMs;
    private static volatile boolean internalActive, playerPlaying;
    // In the worker process the app's setting arrives with the player state: preferences do not cross processes.
    private static volatile Boolean workerEnabled;
    private static volatile Boolean workerBorrow;
    private static volatile Boolean workerCreditsText;
    // ---- viewer yield (app process writes, worker reads via the state tick) ----
    /** Pause while menus are in recent use; idle menus let the job run. */
    static final long VIEWER_YIELD_MS = 8_000L;
    /** A job runs at most this long, paused time included. */
    static final long TIME_LIMIT_MS = 60L * 60_000L;
    /** No playback and no resumed activity this long: the viewer has left. */
    static final long APP_LEFT_MS = 10L * 60_000L;
    /** At most one pause/resume log pair per window. */
    private static final long YIELD_LOG_GAP_MS = 5_000L;
    private static volatile long lastInputAtMs, lastBackgroundMs, jobStartMs;
    private static volatile int resumedCount;
    private static volatile boolean extActive;
    /** Worker copy: the engine cannot report buffering mid-playback; the pace judges its position instead. */
    private static volatile boolean workerBlind;
    // ---- the episode playing now (app: written by every poll; worker: copied by the state tick) ----
    private static volatile String playVid = "";
    /** SP-259: the episode on screen whose player reports no length: no length from the app reaches its jobs. */
    private static volatile String sp259LengthlessVid = "";

    public static void noteLengthless(String vid) { sp259LengthlessVid = vid == null ? "" : vid; }

    /** SP-259: the player length a job may carry: 0 for a length-less play (the job keeps its own header/runtime chain). */
    public static double sp259JobDur(String vid, double durSec) { return vid != null && vid.equals(sp259LengthlessVid) ? 0.0 : durSec; }
    /** SP-91 N1: sessionStartMs of the player session that reported playVid (0 before first tick). */
    private static volatile long playVidSessionMs;
    private static volatile double playPosSec = -1.0, playDurSec;
    /** Size of the file playing now (bytes, 0 when unknown): the pace reserve prices from it. */
    private static volatile long playSizeBytes;
    /** Worker copy: when the player session went inactive (ms, 0 = active); the playing scan's cancel rule reads it. */
    private static volatile long playGoneSinceMs;
    private static final PlayingChecks.Scheduler PLAY = new PlayingChecks.Scheduler();
    private static final PlayingChecks.AudioScheduler AUDIO = new PlayingChecks.AudioScheduler();
    // ---- the player's selected audio, as last reported by the bridge poll ----
    private static volatile String playSelVid = "";
    private static volatile String playSelLang = "";
    private static volatile long playSelHash;
    private static volatile int playSelChannels;
    /** Video id and effective language of the admitted playing-audio job (for the restart rule). */
    private static volatile String jobSelVid = "";
    private static volatile String jobSelLang = "";
    private static volatile String jobWorkerLang = "";
    /** Stream URL hash the playing-audio job was admitted/restarted with: a restart needs a real file switch. */
    private static volatile long jobSelUrlHash;

    private static boolean oneAheadOn(Context ctx) {
        Boolean w = workerEnabled;
        return w != null ? w : IntroSkipPrefs.isOneAheadEnabled(ctx);
    }

    private static boolean borrowOn(Context ctx) {
        Boolean w = workerBorrow;
        return w != null ? w : IntroSkipPrefs.isBorrowEnabled(ctx);
    }

    private static boolean creditsTextOn(Context ctx) {
        Boolean w = workerCreditsText;
        return w != null ? w : IntroSkipPrefs.isCreditsTextEnabled(ctx);
    }

    private static boolean settingOn(Context ctx) {
        return OneAheadGate.jobRuns(borrowOn(ctx), oneAheadOn(ctx), creditsTextOn(ctx));
    }

    private static String testMode(Context ctx) {
        try { return IntroSkipPrefs.testSources(ctx); }
        catch (Throwable ignored) { return TestSources.ALL; }
    }

    /** The app side: what the worker's guard needs, sent once a second while a job runs. */
    private static android.os.Bundle playerStateBundle(Context ctx) {
        android.os.Bundle b = new android.os.Bundle();
        b.putInt("pState", playerState);
        b.putLong("pAt", playerAtMs);
        b.putLong("pSession", sessionStartMs);
        b.putLong("pSeek", lastSeekMs);
        b.putBoolean("pActive", internalActive);
        b.putBoolean("pEnabled", IntroSkipPrefs.isOneAheadEnabled(ctx));
        b.putBoolean("pBorrow", IntroSkipPrefs.isBorrowEnabled(ctx));
        b.putBoolean("pCredits", IntroSkipPrefs.isCreditsTextEnabled(ctx));
        b.putBoolean("pPlaying", playerPlaying);
        b.putLong("pBufStart", PlaybackGovernor.shared().signals().bufStartMs);
        b.putLong("pBufEnd", PlaybackGovernor.shared().signals().bufEndMs);
        b.putLong("pBufMs", PlaybackGovernor.shared().signals().bufferedMs);
        b.putLong("pBufAt", PlaybackGovernor.shared().signals().bufferedAtMs);
        b.putLong("pDropped", PlaybackGovernor.shared().signals().droppedFrames);
        b.putLong("pBitrate", PlaybackGovernor.shared().signals().playbackBitrateBps);
        b.putLong("vInput", lastInputAtMs);
        b.putBoolean("vResumed", resumedCount > 0);
        b.putLong("vBg", lastBackgroundMs);
        b.putString("playingShow", playingShow == null ? "" : playingShow);
        b.putString("preemptVid", preemptVid == null ? "" : preemptVid);
        b.putStringArrayList("nextQueue", new java.util.ArrayList<>(queuedNextVids()));
        b.putString("pVid", playVid == null ? "" : playVid);
        b.putString("pSelVid", playSelVid == null ? "" : playSelVid); // SP-114: the stand-in must carry this language
        b.putString("pSelLang", playSelLang == null ? "" : playSelLang);
        b.putLong("pSelHash", playSelHash);
        b.putLong("pVidSession", playVidSessionMs);
        b.putLong("pUrlHash", playUrlHash); // SP-54b: the worker cancels the old job on a file switch
        b.putDouble("pPos", playPosSec);
        b.putDouble("pDur", playDurSec);
        b.putLong("pSize", playSizeBytes);
        Sp177Dur d177 = sp177AppDur; // SP-177 (pDur is not it: a job's reply writes its own target length there)
        if (d177 != null) {
            b.putString("p177Vid", d177.vid); b.putLong("p177Hash", d177.hash);
            b.putLong("p177Session", d177.sessionMs); b.putDouble("p177Dur", d177.durSec);
        }
        try {
            b.putBoolean("pExt", app.tikkamasalla.stremio.progress.ExternalProgress.externalPlaying());
        } catch (Throwable ignored) { /* older build without the accessor */ }
        try {
            // The Port player reports BUFFERING only before the duration is known: no rebuffer signal for the adaptive pace.
            b.putBoolean("pBlind", app.tikkamasalla.stremio.introskip.PortHooks.isLoaded());
        } catch (Throwable ignored) { /* pace stays adaptive only with the Media3 engine */ }
        return b;
    }

    /** The worker side of playerStateBundle. */
    static void applyPlayerState(android.os.Bundle b) {
        if (b == null || !b.containsKey("pEnabled")) return;
        playerState = b.getInt("pState");
        playerAtMs = b.getLong("pAt");
        sessionStartMs = b.getLong("pSession");
        lastSeekMs = b.getLong("pSeek");
        internalActive = b.getBoolean("pActive");
        playerPlaying = b.containsKey("pPlaying") && b.getBoolean("pPlaying");
        // The governor's copy of the same facts (this process has no player of its own).
        // Metric keys default to -1 / 0, so a bundle from an older app build stays valid (unknown).
        PlaybackGovernor.shared().signals().applyRemote(internalActive, playerState, playerAtMs, sessionStartMs,
                lastSeekMs, b.getLong("pBufStart"), b.getLong("pBufEnd"),
                b.getLong("pBufMs", -1L), b.getLong("pDropped", -1L), b.getLong("pBitrate", -1L),
                playerPlaying, b.getLong("pBufAt", 0L));
        workerEnabled = b.getBoolean("pEnabled");
        workerBorrow = b.containsKey("pBorrow") ? b.getBoolean("pBorrow") : null;
        workerCreditsText = b.containsKey("pCredits") ? b.getBoolean("pCredits") : null;
        lastInputAtMs = b.containsKey("vInput") ? b.getLong("vInput") : 0L;
        resumedCount = (b.containsKey("vResumed") && b.getBoolean("vResumed")) ? 1 : 0;
        lastBackgroundMs = b.containsKey("vBg") ? b.getLong("vBg") : 0L;
        extActive = b.containsKey("pExt") && b.getBoolean("pExt");
        workerBlind = !b.containsKey("pBlind") || b.getBoolean("pBlind");
        workerPlayingShow = b.containsKey("playingShow") ? b.getString("playingShow") : "";
        workerPreemptVid = b.containsKey("preemptVid") ? b.getString("preemptVid") : "";
        playUrlHash = b.containsKey("pUrlHash") ? b.getLong("pUrlHash") : playUrlHash;
        workerSelVid = b.getString("pSelVid", ""); workerSelLang = b.getString("pSelLang", ""); workerSelHash = b.getLong("pSelHash", 0L);
        if (b.containsKey("p177Dur")) sp177Note(b.getString("p177Vid", ""), b.getDouble("p177Dur", 0.0), b.getLong("p177Hash", 0L), b.getLong("p177Session", 0L));
        else sp177Note(null, 0.0, 0L, 0L); // SP-177: no snapshot in this message: nothing stands
        if (workerPlayingShow == null) workerPlayingShow = "";
        if (workerPreemptVid == null) workerPreemptVid = "";
        if (b.containsKey("nextQueue")) {
            try {
                java.util.ArrayList<String> q = b.getStringArrayList("nextQueue");
                workerNextQueue = q == null ? java.util.Collections.<String>emptyList()
                        : java.util.Collections.unmodifiableList(new java.util.ArrayList<>(q));
            } catch (Throwable ignored) { /* keep the last copy */ }
        }
        if (b.containsKey("pVid")) {
            String newVid = b.getString("pVid");
            if (newVid == null) newVid = "";
            double newDur = b.getDouble("pDur", 0.0);
            long newSize = b.containsKey("pSize") ? b.getLong("pSize") : 0L;
            boolean vidChanged = !newVid.equals(playVid);
            if (b.containsKey("pVidSession")) playVidSessionMs = b.getLong("pVidSession");
            else if (vidChanged && !newVid.isEmpty()) playVidSessionMs = sessionStartMs;
            if (vidChanged) {
                playVid = newVid;
                playPosSec = b.getDouble("pPos", -1.0);
                playDurSec = newDur;
                playSizeBytes = newSize;
            } else {
                playVid = newVid;
                playPosSec = b.getDouble("pPos", -1.0);
                if (newDur > 0) playDurSec = newDur;
                if (newSize > 0) playSizeBytes = newSize;
            }
        }
        if (internalActive) playGoneSinceMs = 0L;
        else if (playGoneSinceMs == 0L) playGoneSinceMs = System.currentTimeMillis();
    }

    /** The worker's view of the player for the adaptive read pace: the governor's signals plus the play flag. */
    static AdaptivePace.Health paceHealth() {
        return paceHealth(false, "");
    }

    static AdaptivePace.Health paceHealth(final boolean sp91Early, final String jobVid) {
        return paceHealth(sp91Early, jobVid, 0L);
    }

    static AdaptivePace.Health paceHealth(final boolean sp91Early, final String jobVid, final long pickMs) {
        final PlaybackGovernor.Signals s = PlaybackGovernor.shared().signals();
        return new AdaptivePace.Health() {
            @Override public boolean live(long nowMs) { return s.active && nowMs - s.playerAtMs <= STALE_MS; }
            @Override public boolean externalPlaying() { return extActive; }
            @Override public boolean blind() { return workerBlind; }
            @Override public int state() { return s.state; }
            @Override public boolean playing() { return playerPlaying; }
            @Override public long sessionStartMs() { return s.sessionStartMs; }
            @Override public long lastSeekMs() { return s.lastSeekMs; }
            @Override public long bufStartMs() { return s.bufStartMs; }
            @Override public long bufEndMs() { return s.bufEndMs; }
            @Override public long droppedFrames() { return s.droppedFrames; } // the app poll's cumulative count, via the state bundle
            // The playing position rides the same state bundle (pPos, from the app poll): it is the
            // Port player's only mid-playback health signal, judged by the pace itself.
            @Override public long positionMs() { double p = playPosSec; return p < 0.0 || Double.isNaN(p) || Double.isInfinite(p) ? -1L : (long) (p * 1000.0); }
            // Buffered-ahead rides the same state bundle: Media3SkipPlayer.bufferedMs() is polled
            // by the bridge (prepareNext -> notePlayer 3-arg) and carried as pBufMs (-1 while unknown).
            @Override public long bufferedMs() { return s.bufferedMs; }
            @Override public long bufferedAtMs() { return s.bufferedAtMs; }
            // The file PLAYING now, for every job running while it plays (playing and next-episode alike).
            @Override public long playbackBitrateBps() {
                long b = s.playbackBitrateBps;
                if (b > 0) return b; // the app poll's own bitrate, via the state bundle
                long sz = playSizeBytes;
                double du = playDurSec;
                if (sz <= 0 || !(du > 0)) return -1L;
                double bps = (double) sz / du;
                if (!(bps > 0) || Double.isNaN(bps) || Double.isInfinite(bps)) return -1L;
                return (long) bps;
            }
            @Override public boolean opening() {
                return sp91Early && !sp91PlayerStarted(jobVid, pickMs);
            }
        };
    }

    public static void notePlayer(int state, boolean playing) {
        try {
            long now = System.currentTimeMillis();
            if (sessionStartMs == 0) sessionStartMs = now;
            playerState = state; playerAtMs = now; internalActive = true; playerPlaying = playing; playGoneSinceMs = 0L;
            PlaybackGovernor.shared().signals().onPlayer(state, playing, now);
        } catch (Throwable ignored) { /* diagnostics only */ }
    }

    public static void notePlayer(int state, boolean playing, long bufferedMs) {
        try {
            long now = System.currentTimeMillis();
            if (sessionStartMs == 0) sessionStartMs = now;
            playerState = state; playerAtMs = now; internalActive = true; playerPlaying = playing; playGoneSinceMs = 0L;
            PlaybackGovernor.Signals s = PlaybackGovernor.shared().signals();
            s.onPlayer(state, playing, now);
            s.applyMetrics(bufferedMs, s.droppedFrames, s.playbackBitrateBps, now);
        } catch (Throwable ignored) { /* diagnostics only */ }
    }

    public static void noteSeek() {
        try {
            lastSeekMs = System.currentTimeMillis();
            PlaybackGovernor.shared().signals().onSeek(lastSeekMs);
        } catch (Throwable ignored) { /* diagnostics only */ }
    }

    /** The player session is gone. A running job goes on; the next session's start pauses it again. */
    public static void notePlayerGone() {
        try {
            internalActive = false; playerPlaying = false; sessionStartMs = 0;
            sp177AppDur = null; // SP-177: no player, no player length
            pickVid = ""; pickAtMs = 0L;
            playSelVid = ""; playSelLang = ""; playSelHash = 0L;
            AUDIO.resetCandidate(); // reopening the same episode dwells afresh, menus do not count
            PREWARM.clear();
            PlaybackGovernor.shared().signals().onGone();
        } catch (Throwable ignored) { /* diagnostics only */ }
    }

    /**
     * Viewer-yield tracking, fed from the mod's activity lifecycle hook (ExternalProgress.coldStart).
     * The KeyCallback in IntroSkipBridge only sees player-screen keys, so a Window.Callback proxy
     * installed here records keys on every Stremio screen. All fail-soft; never throws.
     */
    public static void noteResumed(android.app.Activity activity) {
        try {
            resumedCount++;
            lastBackgroundMs = 0L; // back in front: an old background stamp must not end jobs at player close (cause A)
            wrapForYield(activity);
        } catch (Throwable ignored) { /* diagnostics only */ }
    }

    public static void notePaused(android.app.Activity activity) {
        try {
            if (resumedCount > 0) resumedCount--;
            if (resumedCount == 0) lastBackgroundMs = System.currentTimeMillis();
            unwrapForYield(activity);
        } catch (Throwable ignored) { /* diagnostics only */ }
    }

    public static void noteDestroyed(android.app.Activity activity) {
        try {
            if (resumedCount == 0) lastBackgroundMs = System.currentTimeMillis();
            unwrapForYield(activity);
        } catch (Throwable ignored) { /* diagnostics only */ }
    }

    /** Any key delivered to a Stremio activity, via the yield proxy below. */
    public static void noteInput() {
        try { lastInputAtMs = System.currentTimeMillis(); } catch (Throwable ignored) { /* diagnostics only */ }
    }

    private static volatile android.view.Window yieldWindow;
    private static volatile Object yieldProxy, yieldBase;

    private static void wrapForYield(android.app.Activity activity) {
        try {
            if (activity == null) return;
            android.view.Window w = activity.getWindow();
            if (w == null) return;
            android.view.Window.Callback cur = w.getCallback();
            if (cur != null && java.lang.reflect.Proxy.isProxyClass(cur.getClass())) return; // already wrapped
            final android.view.Window.Callback base = cur;
            android.view.Window.Callback proxy = (android.view.Window.Callback) java.lang.reflect.Proxy.newProxyInstance(
                    android.view.Window.Callback.class.getClassLoader(),
                    new Class<?>[]{ android.view.Window.Callback.class },
                    (p, m, args) -> {
                        try {
                            if ("dispatchKeyEvent".equals(m.getName())) noteInput();
                        } catch (Throwable ignored) { /* diagnostics only */ }
                        if (base == null) {
                            Class<?> rt = m.getReturnType();
                            if (rt == boolean.class) return false;
                            if (rt == int.class) return 0;
                            return null;
                        }
                        try {
                            return m.invoke(base, args);
                        } catch (java.lang.reflect.InvocationTargetException e) {
                            Throwable c = e.getCause();
                            if (c instanceof RuntimeException) throw (RuntimeException) c;
                            if (c instanceof Error) throw (Error) c;
                            throw new RuntimeException(c);
                        }
                    });
            w.setCallback(proxy);
            yieldWindow = w; yieldProxy = proxy; yieldBase = base;
        } catch (Throwable ignored) { /* diagnostics only */ }
    }

    private static void unwrapForYield(android.app.Activity activity) {
        try {
            android.view.Window w = activity == null ? null : activity.getWindow();
            Object proxy = yieldProxy;
            if (w != null && proxy != null && w == yieldWindow && w.getCallback() == proxy) {
                w.setCallback((android.view.Window.Callback) yieldBase);
            }
            if (w == yieldWindow || w == null) { yieldWindow = null; yieldProxy = null; yieldBase = null; }
        } catch (Throwable ignored) { /* diagnostics only */ }
    }

    /** Pure pause decision: browsing with recent input yields; playing never yields for input. */
    public static boolean viewerYieldDecision(boolean stremioResumed, boolean playerRunning,
                                              long nowMs, long lastInputMs) {
        return stremioResumed && !playerRunning && nowMs - lastInputMs < VIEWER_YIELD_MS;
    }

    /** Pure time-limit decision: wall clock from job start, paused time included. */
    public static boolean timeLimitDecision(long nowMs, long jobStartMs) {
        return jobStartMs > 0 && nowMs - jobStartMs > TIME_LIMIT_MS;
    }

    /** Pure app-left decision: background past the grace with no playback ends the job. */
    public static boolean appLeftDecision(boolean playbackActive, long nowMs, long backgroundSinceMs) {
        return !playbackActive && backgroundSinceMs > 0 && nowMs - backgroundSinceMs > APP_LEFT_MS;
    }

    /** The player screen with playback running: a live session reporting play. */
    private static boolean playerRunning(long nowMs) {
        return internalActive && playerPlaying && nowMs - playerAtMs <= STALE_MS;
    }

    /** Any playback the job must not outlast the viewer for: internal or external. */
    private static boolean playbackActive(long nowMs) {
        return (internalActive && nowMs - playerAtMs <= STALE_MS) || extActive;
    }

    /**
     * A job outlives player sessions: it yields while any player needs the machine, and only the
     * setting going off or a heap under the floor stops it. It also yields while the viewer browses
     * the menus (recent input, no playback), and stops on its time limit or when the app was left.
     * While paused the 250 ms sleep loops run alone: no reads, no decoding, no FFT; cached
     * features stay and the job resumes where it was.
     */
    private static PlaybackGuard guard(final Context ctx) {
        return guardForJob(ctx, "");
    }

    /** Job guard with shared viewer-yield check so playing-intro guard shares yield state without duplicating it. */
    private abstract static class JobGuard implements PlaybackGuard {
        abstract boolean shouldYield();
    }

    /**
     * The job's guard: the shared app-left / time-limit cancel path, plus viewer-left-show
     * preemption (the worker's copy of preemptVid, ticked once a second). Reuses the existing
     * cancel path: isCancelled() is the same check the runner and readers already poll.
     */
    private static PlaybackGuard guardForJob(final Context ctx, final String jobVid) {
        return guardForJob(ctx, jobVid, 0L);
    }

    private static PlaybackGuard guardForJob(final Context ctx, final String jobVid, final long jobUrlHash) {
        return new JobGuard() {
            private volatile boolean yieldLogged;
            private volatile long lastYieldLogMs;
            private volatile boolean limitLogged, leftLogged, preemptLogged, streamLogged;
            @Override public boolean shouldPause() {
                // Buffered-ahead is not exposed by the player interface, so the
                // buffered <15s / >20s rule is left out rather than invented.
                // The windows (first 15 s, buffering + 5 s, seek + 3 s) are the governor's.
                boolean player = !PlaybackGovernor.shared().mayRun(PlaybackGovernor.Kind.DETECTOR);
                boolean yield = shouldYield();
                return player || yield;
            }
            @Override boolean shouldYield() {
                long now = System.currentTimeMillis();
                boolean yield = viewerYieldDecision(resumedCount > 0, playerRunning(now), now, lastInputAtMs);
                if (yield && jobStartMs != 0) {
                    if (!yieldLogged && now - lastYieldLogMs >= YIELD_LOG_GAP_MS) {
                        yieldLogged = true;
                        lastYieldLogMs = now;
                        try { android.util.Log.i(TAG, "yield: viewer active, pausing job"); } catch (Throwable ignored) { }
                    }
                } else if (yieldLogged && !yield) {
                    yieldLogged = false;
                    try { android.util.Log.i(TAG, "yield: resume, viewer idle"); } catch (Throwable ignored) { }
                }
                return yield;
            }
            @Override public boolean isCancelled() {
                if (!settingOn(ctx) || HeapGate.belowFloor()) return true;
                if (PlayingChecks.preempted(jobVid, workerPreemptVid)) {
                    if (!preemptLogged) {
                        preemptLogged = true;
                        try { android.util.Log.i(TAG, "one-ahead: preempted, viewer left show vid=" + jobVid); } catch (Throwable ignored) { }
                    }
                    return true;
                }
                // SP-54b: same-episode file switch cancels the old playing-audio job by stream
                // hash (never by video id, and never for the file the viewer is watching).
                if (jobUrlHash != 0L) {
                    String streamWhy = playingStreamCancelReason(jobVid, jobUrlHash, playVid, playUrlHash);
                    if (streamWhy != null) {
                        if (!streamLogged) {
                            streamLogged = true;
                            try { android.util.Log.i(TAG, "playing-job cancel reason=" + streamWhy + " vid=" + jobVid); } catch (Throwable ignored) { }
                        }
                        return true;
                    }
                }
                long now = System.currentTimeMillis();
                if (timeLimitDecision(now, jobStartMs)) {
                    if (!limitLogged) {
                        limitLogged = true;
                        try { android.util.Log.i(TAG, "one-ahead: time limit, cancelling job"); } catch (Throwable ignored) { }
                    }
                    return true;
                }
                if (appLeftDecision(playbackActive(now), now, lastBackgroundMs)) {
                    if (!leftLogged) {
                        leftLogged = true;
                        try { android.util.Log.i(TAG, "one-ahead: app left, cancelling job"); } catch (Throwable ignored) { }
                    }
                    return true;
                }
                return false;
            }
        };
    }

    /**
     * Guard for pre-fastPass probes when a stored theme is ready on the box: keeps every
     * cancellation of the job guard, and pauses only while actively buffering or within a
     * recent seek (no 15 s first-window hold, no 5 s post-buffer recovery tail, no menu yield).
     */
    static PlaybackGuard fastProbeGuard(final PlaybackGuard base) {
        return fastProbeGuard(base, PlaybackGovernor.shared());
    }

    static PlaybackGuard fastProbeGuard(final PlaybackGuard base, final PlaybackGovernor gov) {
        return new PlaybackGuard() {
            @Override public boolean shouldPause() {
                try {
                    String h = gov == null ? null : gov.holdReason(PlaybackGovernor.Kind.HEAD_FIRST);
                    return h != null && !PlaybackGovernor.FIRST15.equals(h);
                } catch (Throwable ignored) {
                    return false;
                }
            }
            @Override public boolean isCancelled() {
                return base != null && base.isCancelled();
            }
        };
    }

    /**
     * SP-183: wraps a playing-episode audio job's guard so it cancels after the viewer leaves
     * the player (no internal or external playback for > {@link PlayingChecks#PLAYING_AUDIO_GONE_MS})
     * instead of reading for 10+ minutes until APP_LEFT_MS. Once player-gone triggers, cancellation
     * stays permanently latched so teardown / finally never flips back to uncancelled.
     * Next-episode jobs do not use this guard.
     */
    static PlaybackGuard guardForPlayingAudio(final PlaybackGuard base, final String jobVid,
                                              final boolean initiallyActive) {
        return guardForPlayingAudio(base, jobVid, initiallyActive, System::currentTimeMillis);
    }

    static PlaybackGuard guardForPlayingAudio(final PlaybackGuard base, final String jobVid,
                                              final boolean initiallyActive,
                                              final java.util.function.LongSupplier clock) {
        final long createdAt = clock.getAsLong();
        return new PlaybackGuard() {
            private volatile boolean seenPlayer = initiallyActive;
            private volatile boolean seenExt;
            private volatile long lastActiveMs = initiallyActive ? createdAt : 0L;
            private volatile long localGoneMs;
            private volatile boolean goneCancelled;
            @Override public boolean shouldPause() {
                return base != null && base.shouldPause();
            }
            @Override public boolean isCancelled() {
                if (goneCancelled) return true;
                if (base != null && base.isCancelled()) return true;
                long now = clock.getAsLong();
                boolean inAct = internalActive;
                boolean exAct = extActive;
                if (inAct || exAct) {
                    seenPlayer = true;
                    if (exAct) seenExt = true;
                    lastActiveMs = now;
                    localGoneMs = 0L;
                    return false;
                }
                if (!seenPlayer) return false;
                long since = localGoneMs;
                if (since == 0L) {
                    long shared = playGoneSinceMs;
                    since = (!seenExt && shared >= lastActiveMs && shared <= now) ? shared : now;
                    localGoneMs = since;
                }
                long gone = Math.max(0L, now - since);
                if (PlayingChecks.playingAudioPlayerGone(true, false, false, gone)) {
                    if (!goneCancelled) {
                        goneCancelled = true;
                        try { Log.i(TAG, "playing-job cancel reason=player-gone vid=" + jobVid); } catch (Throwable ignored) { }
                    }
                    return true;
                }
                return false;
            }
        };
    }

    /**
     * Playing-episode intro guard: shares cancel checks with the job guard, pausing on
     * {@link PlaybackGovernor.Kind#PLAYING_INTRO} instead of {@code DETECTOR}. It never
     * yields to viewer browsing input: the viewer already picked this stream (stream opened),
     * so a stuck track / !playerRunning state must not pause its quick intro search
     * (RL-15 CFX: viewer yield held the playing job 146 s on a rejected TrueHD track).
     * Next-episode jobs keep the viewer yield in {@link #guardForJob}.
     */
    private static PlaybackGuard guardForPlayingIntro(final PlaybackGuard base) {
        return new PlaybackGuard() {
            @Override public boolean shouldPause() {
                return !PlaybackGovernor.shared().mayRun(PlaybackGovernor.Kind.PLAYING_INTRO);
            }
            @Override public boolean isCancelled() {
                return base.isCancelled();
            }
        };
    }

    static PlaybackGuard guardForPlayingIntro(final PlaybackGuard base, final PlaybackGovernor gov) {
        return new PlaybackGuard() {
            @Override public boolean shouldPause() {
                return gov != null && !gov.mayRun(PlaybackGovernor.Kind.PLAYING_INTRO);
            }
            @Override public boolean isCancelled() {
                return base != null && base.isCancelled();
            }
        };
    }

    /**
     * SP-41p: stand-in probe guard. Stored-theme fast path keeps fastProbeGuard; other playing
     * episodes use the PLAYING_INTRO guard (no 15 s FIRST_QUIET_MS hold inside the 12 s probe cap);
     * next-episode background jobs keep the DETECTOR job guard.
     */
    static PlaybackGuard playingProbeGuard(boolean playingAudio, boolean fastStoredTheme,
                                           PlaybackGuard jobGuard, PlaybackGuard introGuard) {
        if (fastStoredTheme) return fastProbeGuard(jobGuard);
        return playingAudio ? sp349NoPause(introGuard != null ? introGuard : jobGuard) : jobGuard;
    }

    /**
     * SP-349: the playing episode's light-copy probes (a 16 KB head and the header) never wait for the player's
     * buffering hold; cancel still applies. TV ZYe American Horror Story S3E2: the hold lasted the whole 9 s of each
     * probe, so 4 of 32 copies were tried in 12 s and none answered.
     */
    static PlaybackGuard sp349NoPause(final PlaybackGuard g) {
        return g == null ? null : new PlaybackGuard() {
            @Override public boolean shouldPause() { return false; }
            @Override public boolean isCancelled() { return g.isCancelled(); }
        };
    }

    /**
     * SP-41p: per-run cancellable guard for reference resolution so closeReferences() or an
     * AsyncRefs timeout stops in-flight/queued probes immediately without leaving an orphan thread.
     */
    static PlaybackGuard cancelableGuard(final PlaybackGuard base,
                                         final java.util.concurrent.atomic.AtomicBoolean cancelled) {
        return new PlaybackGuard() {
            @Override public boolean shouldPause() {
                return base != null && base.shouldPause();
            }
            @Override public boolean isCancelled() {
                return (cancelled != null && cancelled.get()) || (base != null && base.isCancelled());
            }
        };
    }

    /**
     * App process, every player poll (via NextPrep.notePlaying and onPlayingTick): the video
     * playing now. A different show than the running job's cancels that job through the
     * existing preempt path (state tick to the worker, guard isCancelled); a running job
     * for any other video yields the same way once the playing episode's own job is
     * admitted. The same video (a replay) and the normal next-episode preparation keep it.
     * Leaving the player reports nothing here, so the job goes on until another video plays.
     */
    // ---- stream pick (app process: the bridge's stream-start line, before the first frame) ----
    private static final String CINEMETA = "https://v3-cinemeta.strem.io/manifest.json";
    private static final OneAheadPrewarm PREWARM = new OneAheadPrewarm();

    /**
     * Effective meta addon transport: empty transport falls back to CINEMETA for IMDb ids
     * (tt*), which need no other addon to list a season. Pure.
     */
    static String effectiveMetaTransport(String metaId, String metaTransport) {
        String mt = metaTransport == null ? "" : metaTransport;
        String mid = metaId == null ? "" : metaId;
        if (mt.isEmpty() && mid.startsWith("tt")) return CINEMETA;
        return mt;
    }

    /**
     * True when the feature store already holds enough other episodes of this season to
     * admit the fast pass without a stored template or theme: at least
     * EARLY_PUBLISH_MIN_REFS other episodes, including episode 1 when the target is past it.
     */
    static boolean cachedRefsReady(Context ctx, String videoId) {
        if (videoId != null && videoId.equals(fastRefsVid)) return fastRefsReady;
        boolean ready = computeCachedRefsReady(ctx, videoId);
        fastRefsVid = videoId == null ? "" : videoId;
        fastRefsReady = ready;
        return ready;
    }

    private static boolean computeCachedRefsReady(Context ctx, String videoId) {
        try {
            if (ctx == null || videoId == null || videoId.isEmpty()) return false;
            String season = LiveEarTemplate.seasonOf(videoId);
            if (season == null || season.isEmpty()) return false;
            File dir = new File(storeDir(ctx), "features");
            int[] req = StreamRanker.requestOf(videoId);
            if (req[1] > 1) {
                OneAheadStores.FeatureStore fs = new OneAheadStores.FeatureStore(dir);
                String firstEp = season + ":1";
                if (fs.keyForEpisode(firstEp) == null && fs.keyForEpisode(firstEp, "") == null) return false;
            }
            File[] fsFiles = dir.listFiles((d, n) -> n.endsWith(".oafc"));
            if (fsFiles == null) return false;
            String prefix = season.replace(':', '_') + "_";
            String selfPrefix = videoId.replace(':', '_') + "_";
            java.util.Set<String> otherEps = new java.util.HashSet<>();
            for (File f : fsFiles) {
                String k = f.getName().substring(0, f.getName().length() - 5);
                if (!k.startsWith(prefix) || k.startsWith(selfPrefix)) continue;
                int sep = k.indexOf('_', prefix.length());
                otherEps.add(sep > 0 ? k.substring(prefix.length(), sep) : k.substring(prefix.length()));
                if (otherEps.size() >= OneAheadRunner.EARLY_PUBLISH_MIN_REFS) return true;
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }
    private static volatile String pickVid = "";
    private static volatile long pickAtMs;
    static final long SP91_REFS_DELAY_MS = 3_000L, SP91_PLAYER_START_GRACE_MS = 15_000L,
            SP91_PLAYER_START_CANCEL_MS = 45_000L, SP91_META_WAIT_MS = 2_000L, SP91_PREWARM_WAIT_CAP_MS = 10_000L;

    static String sp91EarlyStartLine(long standinMs, long refsMs) {
        return "sp91 early-start standin_ms_after_pick=" + Math.max(0L, standinMs)
                + " refs_ms_after_pick=" + Math.max(0L, refsMs);
    }

    static boolean sp91HoldForPlayerStart(long nowMs, long pickMs, boolean playerStarted) {
        return !playerStarted && pickMs > 0 && nowMs - pickMs > SP91_PLAYER_START_GRACE_MS;
    }

    static boolean sp91CancelForEarlyStart(long nowMs, long pickMs, boolean playerStarted, boolean internalActiveNow,
                                           long curSessionStartMs, boolean extActiveNow, String jobVid, String curPlayVid,
                                           long curPlayVidSessionMs, boolean seenInternal, long goneForMs) {
        if (playerStarted || !(pickMs > 0L)) return false;
        boolean newSession = internalActiveNow && curSessionStartMs > pickMs;
        if (extActiveNow && !newSession) return true;
        if (curPlayVidSessionMs > pickMs
                && jobVid != null && !jobVid.isEmpty()
                && curPlayVid != null && !curPlayVid.isEmpty()
                && !jobVid.equals(curPlayVid)) return true;
        if (seenInternal && !internalActiveNow && goneForMs > PlayingChecks.GONE_CANCEL_MS) return true;
        long elapsed = nowMs - pickMs;
        return (!newSession && elapsed > SP91_PLAYER_START_GRACE_MS) || elapsed > SP91_PLAYER_START_CANCEL_MS;
    }

    /** SP-91 N2: refines the season plan runtime from a measured target length (header or player) via SP-77i. */
    static double sp91PlanRuntime(double catalogueSec, double currentDuration, double measuredDurSec, String videoId) {
        if (!(measuredDurSec > 0) || !Double.isFinite(measuredDurSec)) return currentDuration;
        double checked = OneAheadGate.planRuntimeSec(catalogueSec, measuredDurSec);
        if (!(checked > 0)) return currentDuration;
        if (catalogueSec > 0 && checked != catalogueSec && checked != currentDuration) {
            try { Log.i(TAG, OneAheadGate.runtimeFixLine(catalogueSec, measuredDurSec, checked, videoId)); }
            catch (Throwable ignored) { }
        }
        return checked;
    }

    /** SP-91 N2+S3: true when an early job has neither player nor header duration yet (wait for player before refs/stand-in). */
    /** SP-177: kill switch (tests). */
    static volatile boolean SP177_ENABLED = true;
    /** SP-177: the header probe of the playing file starts only when the player has not answered this long
     * after the pick (the same time the early start gives the player to start). */
    static final long SP177_PROBE_AFTER_PICK_MS = 15_000L;

    /** SP-177: the player's own length of the playing file: one immutable value per playing tick. */
    private static final class Sp177Dur {
        final String vid; final long hash, sessionMs; final double durSec;
        Sp177Dur(String v, long h, long s, double d) { vid = v; hash = h; sessionMs = s; durSec = d; }
    }
    /** SP-177, app process: written only by onPlayingTick, dropped by notePlayerGone. */
    private static volatile Sp177Dur sp177AppDur;
    /** SP-177, worker process: the last snapshot the app sent (null: none stands). */
    private static volatile Sp177Dur sp177Noted;

    /** SP-177: called for every player state the app sends; a message without a full snapshot clears it. */
    static void sp177Note(String vid, double durSec, long urlHash, long sessionMs) {
        sp177Noted = vid == null || vid.isEmpty() || !(durSec > 0) || urlHash == 0L || sessionMs <= 0L
                ? null : new Sp177Dur(vid, urlHash, sessionMs, durSec);
    }

    /**
     * SP-177: the player's own length of this video's stream, or 0. It counts only when the snapshot is for
     * this video and this stream, was made in the player session that is running now, that session began at
     * or after this pick, and the player PLAYS (so the job goes on where it went on before: after the start).
     * Pure: the player facts are passed in.
     */
    static double sp177PlayerLength(String videoId, long urlHash, long pickMs, boolean playerStarted,
                                    boolean playingNow, long sessionNowMs) {
        Sp177Dur d = sp177Noted;
        if (d == null || !playerStarted || !playingNow || videoId == null || urlHash == 0L || pickMs <= 0L) return 0.0;
        if (!videoId.equals(d.vid) || d.hash != urlHash) return 0.0;
        if (d.sessionMs != sessionNowMs || d.sessionMs < pickMs) return 0.0;
        return d.durSec > 0 ? d.durSec : 0.0;
    }

    /**
     * SP-177: the first of two answers to 'how long is the playing file'. This thread polls the player's
     * length; the header probe runs on its own daemon thread and is started only after probeDelayMs without an
     * answer. Returns the player's length (> 0) when it came first; else 0 with headerOut[0] = the probe's
     * result (null when it failed, the job was cancelled, or this thread was interrupted). A probe left behind
     * ends on its own (the caller's guard and 4 MB budget) and logs how much later it ended.
     */
    static double sp177Race(final java.util.function.Supplier<OneAheadProxyProbe.Probe> header,
                            java.util.function.DoubleSupplier player, java.util.function.BooleanSupplier cancelled,
                            long probeDelayMs, long pollMs, OneAheadProxyProbe.Probe[] headerOut,
                            final java.util.function.Consumer<String> log) {
        final Object lock = new Object();
        final OneAheadProxyProbe.Probe[] box = new OneAheadProxyProbe.Probe[1];
        final boolean[] done = {false};
        final long[] playerAt = {0L};
        final long t0 = System.currentTimeMillis();
        Thread t = null;
        if (headerOut != null) headerOut[0] = null;
        while (true) {
            long now = System.currentTimeMillis();
            boolean stop = false;
            try { stop = cancelled != null && cancelled.getAsBoolean(); } catch (Throwable ignored) { }
            double d = 0.0;
            try { d = player == null ? 0.0 : player.getAsDouble(); } catch (Throwable ignored) { }
            // (second review) no probe is started when the player has already answered
            if (t == null && !stop && !(d > 0) && now - t0 >= probeDelayMs) {
                t = new Thread(() -> {
                    OneAheadProxyProbe.Probe r = null;
                    try { r = header.get(); } catch (Throwable ignored) { }
                    long late;
                    synchronized (lock) { box[0] = r; done[0] = true; late = playerAt[0]; lock.notifyAll(); }
                    if (late > 0L && log != null) {
                        try {
                            log.accept("sp177 header probe ended ms_after_player=" + (System.currentTimeMillis() - late)
                                    + " ok=" + (r != null && r.dur > 0));
                        } catch (Throwable ignored) { }
                    }
                }, "oneahead-own-header");
                t.setDaemon(true);
                try { t.setPriority(Thread.currentThread().getPriority()); } catch (Throwable ignored) { }
                t.start();
            }
            synchronized (lock) {
                if (done[0]) { if (headerOut != null) headerOut[0] = box[0]; return 0.0; }
            }
            if (stop && t == null) return 0.0; // cancelled before the probe was ever started
            if (d > 0) {
                synchronized (lock) {
                    if (done[0] && box[0] != null && box[0].dur > 0) { if (headerOut != null) headerOut[0] = box[0]; return 0.0; }
                    playerAt[0] = System.currentTimeMillis();
                }
                if (log != null) {
                    try {
                        log.accept("sp177 player length first sec=" + Math.round(d) + " wait_ms=" + (System.currentTimeMillis() - t0)
                                + " probe=" + (t == null ? "none" : "started"));
                    } catch (Throwable ignored) { }
                }
                return d;
            }
            synchronized (lock) {
                if (!done[0]) {
                    try { lock.wait(Math.max(1L, pollMs)); }
                    catch (InterruptedException ie) { Thread.currentThread().interrupt(); return 0.0; }
                }
            }
        }
    }

    static boolean sp91NeedsPlayerLength(boolean sp91Early, boolean playingAudio, long pickMs, String targetDurSrc) {
        return sp91Early && playingAudio && pickMs > 0L && "runtime".equals(targetDurSrc);
    }

    static long sp91RefsWaitMs(long nowMs, long pickMs, boolean hasRows, boolean prewarmDone, boolean prewarmExpected) {
        if (!(pickMs > 0L)) return 0L;
        long delayLeft = (pickMs + SP91_REFS_DELAY_MS) - nowMs;
        if (delayLeft > 0L) return delayLeft;
        return (prewarmExpected && !hasRows && !prewarmDone) ? Math.max(0L, (pickMs + SP91_PREWARM_WAIT_CAP_MS) - nowMs) : 0L;
    }

    static boolean sp91PlayerStarted(String jobVid) { return sp91PlayerStarted(jobVid, 0L); }

    /** SP-91 C1: the session must belong to THIS pick (began at/after pickMs), not the old one of the same episode. */
    static boolean sp91PlayerStarted(String jobVid, long pickMs) {
        try {
            return jobVid != null && !jobVid.isEmpty() && jobVid.equals(playVid)
                    && internalActive && sessionStartMs > 0 && (pickMs <= 0L || sessionStartMs >= pickMs)
                    && (playVidSessionMs == 0L || playVidSessionMs == sessionStartMs)
                    && playerState != PlaybackGovernor.STATE_IDLE;
        } catch (Throwable ignored) { return false; }
    }

    private interface Sp91EarlyGuard extends PlaybackGuard { boolean sp91Opening(); }

    static long sp91EarlyProbePace(PlaybackGuard guard) {
        try { return guard instanceof Sp91EarlyGuard && ((Sp91EarlyGuard) guard).sp91Opening() ? OneAheadPlanner.PACE_INTERNAL_BPS : 0L; }
        catch (Throwable ignored) { return 0L; }
    }

    static PlaybackGuard sp91GuardForEarlyStart(PlaybackGuard base, long pickMs, String videoId) { return sp91EarlyGuard(base, pickMs, videoId, true); }
    static PlaybackGuard sp91ProbeGuardForEarlyStart(PlaybackGuard base, long pickMs, String videoId) { return sp91EarlyGuard(base, pickMs, videoId, false); }

    /**
     * SP-299: startup guard for tiny (<256 KB) header/link probes on SP-91 at-pick jobs.
     * Never freezes behind PLAYING_INTRO STATE_BUFFERING / LOW_BUFFER_MS during the 10-12 s
     * stream-open and HDMI frame-rate switch window, while honoring all cancel signals (back-out,
     * episode switch, external player, 15 s unstarted timeout) and delegating shouldPause() back
     * to baseIntro once actual playback begins. Bulk audio downloads stay on introGuard.
     */
    static PlaybackGuard sp299StartupProbeGuard(final PlaybackGuard baseIntro, final PlaybackGuard jobGuard,
                                                final long pickMs, final String videoId) {
        return sp299StartupProbeGuard(baseIntro, jobGuard, pickMs, videoId,
                () -> sp91PlayerStarted(videoId, pickMs),
                () -> playerPlaying,
                System::currentTimeMillis);
    }

    static PlaybackGuard sp299StartupProbeGuard(final PlaybackGuard baseIntro, final PlaybackGuard jobGuard,
                                                final long pickMs, final String videoId,
                                                final java.util.function.BooleanSupplier playerStartedFn,
                                                final java.util.function.BooleanSupplier playerPlayingFn,
                                                final java.util.function.LongSupplier clockMs) {
        return new Sp91EarlyGuard() {
            private volatile boolean startedSeen, startedPlayingSeen, seenInternal;
            private volatile long localGoneMs;
            private void refresh() {
                boolean st = false;
                try { st = playerStartedFn != null && playerStartedFn.getAsBoolean(); } catch (Throwable ignored) { }
                if (!startedSeen && st) startedSeen = true;
                boolean pl = false;
                try { pl = playerPlayingFn != null && playerPlayingFn.getAsBoolean(); } catch (Throwable ignored) { }
                if (!startedPlayingSeen && startedSeen && pl) startedPlayingSeen = true;
                if (internalActive && sessionStartMs > pickMs) {
                    seenInternal = true;
                    localGoneMs = 0L;
                } else if (seenInternal && !internalActive && localGoneMs == 0L) {
                    localGoneMs = clockMs.getAsLong();
                }
            }
            @Override public boolean sp91Opening() { try { refresh(); return !startedSeen; } catch (Throwable ignored) { return true; } }
            @Override public boolean shouldPause() {
                try {
                    refresh();
                    if (startedPlayingSeen) return baseIntro != null && baseIntro.shouldPause();
                    return sp91HoldForPlayerStart(clockMs.getAsLong(), pickMs, false);
                } catch (Throwable ignored) { return false; }
            }
            @Override public boolean isCancelled() {
                try { if (jobGuard != null && jobGuard.isCancelled()) return true; } catch (Throwable ignored) { }
                try { if (baseIntro != null && baseIntro.isCancelled()) return true; } catch (Throwable ignored) { }
                try {
                    refresh();
                    long now = clockMs.getAsLong();
                    long gSince = playGoneSinceMs > 0L ? playGoneSinceMs : localGoneMs;
                    long gone = internalActive || gSince <= 0L ? 0L : Math.max(0L, now - gSince);
                    return sp91CancelForEarlyStart(now, pickMs, startedSeen,
                            internalActive, sessionStartMs, extActive, videoId, playVid, playVidSessionMs, seenInternal, gone);
                } catch (Throwable ignored) { return false; }
            }
        };
    }

    private static PlaybackGuard sp91EarlyGuard(final PlaybackGuard base, final long pickMs, final String videoId, final boolean holdReads) {
        return new Sp91EarlyGuard() {
            private volatile boolean startedSeen, seenInternal;
            private volatile long localGoneMs;
            private void refresh() {
                if (!startedSeen && sp91PlayerStarted(videoId, pickMs)) startedSeen = true;
                if (internalActive && sessionStartMs > pickMs) {
                    seenInternal = true;
                    localGoneMs = 0L;
                } else if (seenInternal && !internalActive && localGoneMs == 0L) {
                    localGoneMs = System.currentTimeMillis();
                }
            }
            @Override public boolean sp91Opening() { try { refresh(); return !startedSeen; } catch (Throwable ignored) { return true; } }
            @Override public boolean shouldPause() {
                try { if (base != null && base.shouldPause()) return true; } catch (Throwable ignored) { }
                try { refresh(); return holdReads ? !startedSeen : sp91HoldForPlayerStart(System.currentTimeMillis(), pickMs, startedSeen); }
                catch (Throwable ignored) { return holdReads; }
            }
            @Override public boolean isCancelled() {
                try { if (base != null && base.isCancelled()) return true; } catch (Throwable ignored) { }
                try {
                    refresh();
                    long gSince = playGoneSinceMs > 0L ? playGoneSinceMs : localGoneMs;
                    long gone = internalActive || gSince <= 0L ? 0L : Math.max(0L, System.currentTimeMillis() - gSince);
                    return sp91CancelForEarlyStart(System.currentTimeMillis(), pickMs, startedSeen,
                            internalActive, sessionStartMs, extActive, videoId, playVid, playVidSessionMs, seenInternal, gone);
                } catch (Throwable ignored) { return false; }
            }
        };
    }

    static String sp91EarlyAdmit(boolean settingOn, boolean oneAheadOn, boolean series, boolean directHttp,
                                 boolean audioStored, boolean nextJobSameVid, boolean alreadyTried, boolean alreadyRunningOrQueued) {
        if (!settingOn) return "setting-off";
        if (!oneAheadOn) return "oneahead-off";
        if (!series) return "not-series";
        if (!directHttp) return "not-direct";
        if (audioStored) return "audio-stored";
        if (nextJobSameVid) return "next-job";
        if (alreadyTried) return "tried";
        return alreadyRunningOrQueued ? "busy" : null;
    }

    // ---- SP-288 trial: the neighbours' links at the pick (adb: setprop debug.oneahead.trial.atpick links) ----
    /** SP-288: test override of the switch (null: the system property). */
    static volatile String SP288_MODE_FOR_TEST = null;
    static final long SP288_CARRY_MS = 60_000L, SP288_WATCH_MS = 60_000L;
    private static final String[] SP288_LANGS = {"eng", "jpn", "kor", "zho", "rus", "ukr", "spa", "fra", "deu", "ita", "por",
            "pol", "hin", "tam", "tel", "tha", "tur", "ara", "ces", "hun", "nld"};
    private static final Object SP288_LOCK = new Object();
    private static String sp288CarryVid = "", sp288WatchKey = "";
    private static long sp288CarryHash, sp288CarryAt;
    private static int sp288CarryLeft;

    /** SP-288 / SP-299: at-pick neighbour links mode; defaults to "links" when unset/empty (explicit off/0/false disables). */
    static String sp288Mode() {
        String v = SP288_MODE_FOR_TEST;
        if (v == null) {
            try {
                Object o = Class.forName("android.os.SystemProperties").getMethod("get", String.class)
                        .invoke(null, "debug.oneahead.trial.atpick");
                v = o == null ? "" : o.toString();
            } catch (Throwable ignored) { v = ""; }
        }
        String m = v.trim().toLowerCase(java.util.Locale.ROOT);
        if (m.isEmpty()) return "links";
        if ("off".equals(m) || "0".equals(m) || "false".equals(m)) return "off";
        return "links".equals(m) || "links+read".equals(m) ? m : "off";
    }

    /**
     * SP-288: the language the neighbours would be chosen with now, and its source: {lang, src}. Pure. The order is the
     * choice's own (candidates / smallReference): the admission language, the player's selection when already known,
     * the show's stored languages (played, track memory, detector); else the one language the picked copy's name
     * declares. Never the profile (a third of the cold plays play another language). {"", "none"}: nothing early.
     */
    static String[] sp288Guess(String cur, String selectedNow, String played, String rem, String det, String copyName) {
        String sel = TrackChooser.normalize(selectedNow);
        if (cur != null && !cur.isEmpty()) return new String[]{cur, "pick"};
        if (!sel.isEmpty()) return new String[]{sel, "player"};
        if (played != null && !played.isEmpty()) return new String[]{played, "stored"};
        if (rem != null && !rem.isEmpty()) return new String[]{rem, "stored"};
        if (det != null && !det.isEmpty()) return new String[]{det, "stored"};
        String named = "";
        for (String l : SP288_LANGS) {
            if (OneAheadGate.languageClash(copyName, l)) continue;
            if (!named.isEmpty()) return new String[]{"", "none"}; // no language, or several: no guess
            named = l;
        }
        return named.isEmpty() ? new String[]{"", "none"} : new String[]{named, "copy-name"};
    }

    /** SP-288: null when this job asks its neighbours' links at once; else why not. Pure. */
    static String sp288Admit(boolean sp91Early, boolean playingAudio, long pickMs, boolean wantDetect, boolean hasAudio,
                             boolean storedTheme, double curDurSec, boolean haveSeasons, String guessLang) {
        if (!playingAudio) return "next-episode";
        if (hasAudio) return "stored-result";
        if (!sp91Early || pickMs <= 0L) return "not-early";
        if (!wantDetect) return "no-detect";
        if (storedTheme) return "stored-theme";
        if (curDurSec > 0) return "length-known";
        if (!haveSeasons) return "no-season";
        return guessLang == null || guessLang.isEmpty() ? "no-language" : null;
    }

    /** SP-288: the language the neighbour choice uses (candidates / smallReference order). Pure. */
    static String sp288Eff(String cur, String played, String rem, String det, String profile) {
        for (String s : new String[]{cur, played, rem, det, profile}) if (s != null && !s.isEmpty()) return s;
        return "";
    }

    private static String sp288Eff(Pending p) {
        return sp288Eff(p.curAudioLang, p.playedAudioLang, p.remAudioLang, p.detAudioLang, p.profileAudioLang);
    }

    /** SP-288: null when the early neighbours are the job's own; else "length" or "language". Pure. */
    static String sp288Check(double dur0, double dur1, String eff0, String eff1, boolean named, String guess, String selNow) {
        if (Double.compare(dur0, dur1) != 0) return "length";
        if (!String.valueOf(eff0).equals(String.valueOf(eff1))) return "language";
        return named && !String.valueOf(guess).equals(String.valueOf(selNow)) ? "language" : null;
    }

    /**
     * SP-299: extends sp288Guess for cold untagged shows by falling back to the user's profile
     * language ("profile") or language-agnostic same-family ("any") so live-action episodes start
     * resolving neighbour links during the 10-12 s stream-open / HDMI frame-rate switch window.
     */
    static String[] sp299AtPickGuess(String cur, String selectedNow, String played, String rem, String det,
                                     String copyName, String profile) {
        String[] g = sp288Guess(cur, selectedNow, played, rem, det, copyName);
        if (g != null && g.length >= 2 && !g[0].isEmpty()) return g;
        String prof = TrackChooser.normalize(profile);
        return !prof.isEmpty() ? new String[]{prof, "profile"} : new String[]{"", "any"};
    }

    /** SP-299: null when at-pick neighbour links should run (admits profile/any cold guesses). Pure. */
    static String sp299AtPickAdmit(boolean sp91Early, boolean playingAudio, long pickMs, boolean wantDetect,
                                   boolean hasAudio, boolean storedTheme, double curDurSec,
                                   boolean haveSeasons, String guessSrc) {
        String langToken = (guessSrc == null || guessSrc.isEmpty() || "none".equals(guessSrc)) ? "" : guessSrc;
        return sp288Admit(sp91Early, playingAudio, pickMs, wantDetect, hasAudio, storedTheme, curDurSec, haveSeasons, langToken);
    }

    /**
     * SP-299: validates at-pick neighbour refs once ExoPlayer reports real duration and language.
     * For cold "profile"/"any" guesses where actual language differs from eff0 (e.g. Dark playing
     * German/Russian on an English profile), keeps already-finished neutral same-family refs ONLY
     * when (a) no emitted ref filename clashes with eff1 and (b) no candidate row in sp87Rows was
     * filtered/demoted by eff0 while compatible with eff1. Pure.
     */
    static String sp299CheckRefs(double dur0, double dur1, String eff0, String eff1,
                                 String guessSrc, String guessLang, String selNow,
                                 boolean selResolved, boolean refsDone, boolean hasCachedFeat,
                                 List<String> emittedNames,
                                 Map<String, List<String[]>> candidateRowsByEp) {
        if (Double.compare(dur0, dur1) != 0) return "length";
        boolean coldFallback = "profile".equals(guessSrc) || "any".equals(guessSrc);
        if (!coldFallback) {
            return sp288Check(dur0, dur1, eff0, eff1, "copy-name".equals(guessSrc), guessLang, selNow);
        }
        String e0 = eff0 == null ? "" : eff0;
        String e1 = eff1 == null ? "" : eff1;
        String sel = selNow == null ? "" : selNow;
        if (e0.equals(e1)) {
            // SP-299 R2: for cold "profile" guess, never treat an unawaited empty selection as confirmed.
            if ("profile".equals(guessSrc) && sel.isEmpty() && !selResolved) return "language";
            return null;
        }
        if (hasCachedFeat || !refsDone || emittedNames == null || emittedNames.isEmpty()) return "language";
        for (String fn : emittedNames) {
            if (fn != null && OneAheadGate.languageClash(fn, e1)) return "language";
        }
        if (candidateRowsByEp != null && !e1.isEmpty()) {
            for (List<String[]> rows : candidateRowsByEp.values()) {
                if (rows == null) continue;
                for (String[] row : rows) {
                    if (row == null || row.length < 2 || row[1] == null) continue;
                    String fn = row[1];
                    boolean clash0 = !e0.isEmpty() && OneAheadGate.languageClash(fn, e0);
                    boolean clash1 = OneAheadGate.languageClash(fn, e1);
                    if (clash0 && !clash1) return "language";
                }
            }
        }
        return null;
    }

    /** SP-299 R2: pure decision for adopting an early pre-probed stand-in vs falling back to full proxyRefs. */
    static boolean sp299ShouldAdoptEarlyProxy(boolean otherLang, boolean capped, int started, int candidates) {
        if ((otherLang || capped) && started < candidates) return false;
        return true;
    }

    /** SP-288: the supplier itself when off (null); else one that notes when it ended and the budget then left. */
    static IncrementalRefSupplier sp288Timed(final java.util.concurrent.atomic.AtomicLongArray done, final IncrementalRefSupplier s) {
        return sp288Timed(done, null, s);
    }

    static IncrementalRefSupplier sp288Timed(final java.util.concurrent.atomic.AtomicLongArray done,
                                             final java.util.concurrent.CountDownLatch finished, final IncrementalRefSupplier s) {
        if (done == null) return s;
        return (g, sink) -> {
            try { s.run(g, sink); }
            finally {
                done.set(1, sp288BudgetLeft()); done.set(0, System.currentTimeMillis());
                if (finished != null) finished.countDown();
            }
        };
    }

    static int sp288BudgetLeft() {
        try { return app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().budgetLeft(); }
        catch (Throwable ignored) { return 0; }
    }

    /** SP-288: a trial that ends in a re-run leaves the play's remaining link budget to that re-run (10 min, once). */
    static void sp288Carry(String vid, long hash, int left, long nowMs) {
        synchronized (SP288_LOCK) { sp288CarryVid = vid == null ? "" : vid; sp288CarryHash = hash; sp288CarryLeft = Math.max(0, left); sp288CarryAt = nowMs; }
    }

    static int sp288TakeBudget(String vid, long hash, int dflt, long nowMs) {
        synchronized (SP288_LOCK) {
            if (nowMs - sp288CarryAt > SP288_CARRY_MS) { sp288CarryVid = ""; return dflt; }
            if (vid == null || vid.isEmpty() || !vid.equals(sp288CarryVid) || hash != sp288CarryHash) return dflt;
            sp288CarryVid = "";
            return Math.min(dflt, sp288CarryLeft);
        }
    }

    static String sp288TrialLine(String mode, long pickMs, int links, long linkMs, long decideMs, String handed, String why, String[] g) {
        return "sp288 trial mode=" + mode + " pick_ms=" + pickMs + " links=" + links + " link_ms=" + linkMs
                + " decide_ms=" + decideMs + " read_bytes=0 read_ms=0 handed=" + handed + (why == null ? "" : " why=" + why)
                + " lang=" + (g == null || g[0].isEmpty() ? "-" : g[0]) + "/" + (g == null ? "-" : g[1])
                + ("links+read".equals(mode) ? " read=not-built" : "");
    }

    static String sp288StartLine(long firstFrameMs, long bufAt5Ms, int rebuffers) {
        return "sp288 start first_frame_ms=" + firstFrameMs + " buffer_ms_at_5s=" + bufAt5Ms + " rebuffers_15s=" + rebuffers;
    }

    /**
     * SP-288: one line 15 s after the player first plays (the worker's view: state ticks about once a second, so the
     * times are within about 1 s): pick to playing, the buffered ms at +5 s (-1: the player does not report it, Port
     * player), BUFFERING entries in the first 15 s. No play within 60 s of the pick: first_frame_ms=-1.
     */
    static void sp288StartWatch(final String vid, final long pickMs) {
        if (vid == null || vid.isEmpty() || pickMs <= 0L) return;
        final String myKey = vid + "@" + pickMs;
        synchronized (SP288_LOCK) { if (myKey.equals(sp288WatchKey)) return; sp288WatchKey = myKey; }
        Thread t = new Thread(() -> {
            try {
                long ff = 0L, buf5 = Long.MIN_VALUE;
                int rebuf = 0, last = -1;
                PlaybackGovernor.Signals s = PlaybackGovernor.shared().signals();
                while (true) {
                    synchronized (SP288_LOCK) { if (!myKey.equals(sp288WatchKey)) return; }
                    long now = System.currentTimeMillis();
                    if (ff == 0L) {
                        if (sp91PlayerStarted(vid, pickMs) && playerPlaying) { ff = now; last = s.state; }
                        else if (now - pickMs > SP288_WATCH_MS) { safeLog(sp288StartLine(-1L, -1L, 0) + " vid=" + vid); return; }
                    } else {
                        if (!vid.equals(playVid) || !internalActive) return;
                        int st = s.state;
                        if (st == PlaybackGovernor.STATE_BUFFERING && last != PlaybackGovernor.STATE_BUFFERING) rebuf++;
                        last = st;
                        if (buf5 == Long.MIN_VALUE && now - ff >= 5_000L) buf5 = s.bufferedMs;
                        if (now - ff >= 15_000L) { safeLog(sp288StartLine(ff - pickMs, buf5, rebuf) + " vid=" + vid); return; }
                    }
                    try { Thread.sleep(250L); } catch (InterruptedException ie) { return; }
                }
            } catch (Throwable ignored) { }
        }, "oneahead-sp288");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    // ---- SP-91 pick-time prewarm handoff (app -> :oneahead via MSG_PREWARM) ----
    private static final Object SP91_APP_META_LOCK = new Object(), SP91_WORKER_PW_LOCK = new Object();
    private static String sp91AppMetaVid = "", sp91WorkerPwVid = "";
    private static MetaInfo sp91AppMeta;
    private static long sp91WorkerPwHash;
    private static OneAheadPrewarm.Taken sp91WorkerPw;
    private static boolean sp91WorkerPwDone;

    static void sp91NotePrewarmMeta(String videoId, MetaInfo meta) {
        if (videoId == null || videoId.isEmpty() || meta == null) return;
        synchronized (SP91_APP_META_LOCK) { sp91AppMetaVid = videoId; sp91AppMeta = meta; SP91_APP_META_LOCK.notifyAll(); }
    }

    static void sp91ResetWorkerPrewarm(String videoId, long urlHash) {
        synchronized (SP91_WORKER_PW_LOCK) {
            if (videoId == null || !videoId.equals(sp91WorkerPwVid) || sp91WorkerPwHash != urlHash) {
                sp91WorkerPwVid = videoId == null ? "" : videoId; sp91WorkerPwHash = urlHash; sp91WorkerPw = null; sp91WorkerPwDone = false;
            }
        }
    }

    static void applyPrewarmUpdate(Context ctx, android.os.Bundle b) {
        if (b == null) return;
        try { loadJobFromFile(ctx, b); sp91AcceptPrewarmUpdate(b.getString("videoId"), b.getLong("urlHash"), readPrewarm(b), b.getBoolean("pwDone")); }
        catch (Throwable ignored) { }
    }

    static void sp91AcceptPrewarmUpdate(String videoId, long urlHash, OneAheadPrewarm.Taken taken, boolean done) {
        if (videoId == null || videoId.isEmpty()) return;
        synchronized (SP91_WORKER_PW_LOCK) {
            sp91ResetWorkerPrewarm(videoId, urlHash);
            if (taken != null) {
                OneAheadPrewarm.Taken c = sp91WorkerPw;
                sp91WorkerPw = new OneAheadPrewarm.Taken(taken.ageMs > 0 ? taken.ageMs : (c == null ? 0L : c.ageMs), null,
                        taken.seasonIds != null && !taken.seasonIds.isEmpty() ? taken.seasonIds : (c == null ? null : c.seasonIds),
                        taken.runtimeSec > 0 ? taken.runtimeSec : (c == null ? 0.0 : c.runtimeSec),
                        taken.metaName != null && !taken.metaName.isEmpty() ? taken.metaName : (c == null ? "" : c.metaName),
                        taken.rowsByEp != null && !taken.rowsByEp.isEmpty() ? taken.rowsByEp
                                : (c == null ? java.util.Collections.<String, List<String[]>>emptyMap() : c.rowsByEp),
                        taken.unairedIds != null && !taken.unairedIds.isEmpty() ? taken.unairedIds
                                : (c == null ? null : c.unairedIds));
            }
            if (done) sp91WorkerPwDone = true;
            SP91_WORKER_PW_LOCK.notifyAll();
        }
    }

    static MetaInfo sp91AwaitPrewarmMeta(String videoId, long urlHash, PlaybackGuard guard, long maxWaitMs) {
        if (videoId == null || videoId.isEmpty() || maxWaitMs <= 0L) return null;
        long end = System.currentTimeMillis() + maxWaitMs;
        synchronized (SP91_WORKER_PW_LOCK) {
            while (true) {
                if (videoId.equals(sp91WorkerPwVid) && sp91WorkerPwHash == urlHash) {
                    OneAheadPrewarm.Taken t = sp91WorkerPw;
                    if (t != null && t.seasonIds != null && !t.seasonIds.isEmpty() && t.runtimeSec > 0) return new MetaInfo(t.seasonIds, t.runtimeSec, t.metaName, t.unairedIds);
                    if (sp91WorkerPwDone) return null;
                }
                long left = end - System.currentTimeMillis();
                if (left <= 0L || (guard != null && guard.isCancelled())) return null;
                try { SP91_WORKER_PW_LOCK.wait(Math.min(left, 100L)); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return null; }
            }
        }
    }

    static OneAheadPrewarm.Taken sp91AwaitPrewarmForRefs(String videoId, long urlHash, long pickMs,
                                                         OneAheadPrewarm.Taken initial, boolean prewarmExpected, PlaybackGuard refGuard) {
        synchronized (SP91_WORKER_PW_LOCK) {
            while (true) {
                boolean match = videoId != null && videoId.equals(sp91WorkerPwVid) && sp91WorkerPwHash == urlHash;
                OneAheadPrewarm.Taken cur = match && sp91WorkerPw != null ? sp91WorkerPw : initial;
                boolean hasRows = cur != null && cur.rowsByEp != null && !cur.rowsByEp.isEmpty();
                if (refGuard != null && refGuard.isCancelled()) return cur;
                long wait = sp91RefsWaitMs(System.currentTimeMillis(), pickMs, hasRows, match && sp91WorkerPwDone, prewarmExpected);
                if (wait <= 0L) return cur;
                try { SP91_WORKER_PW_LOCK.wait(Math.min(wait, 100L)); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return cur; }
            }
        }
    }

    private static volatile String workerSelVid = "", workerSelLang = "";
    private static volatile long workerSelHash;
    /** SP-114: longest the early start waits, once the player runs, for its selected audio language to reach the worker. */
    static final long SP114_LANG_WAIT_MS = 2500L;

    /** SP-114: the player's selected audio language for videoId as the worker last heard it ("" unknown or another video). */
    static String sp114SelectedLang(String videoId) { return sp114SelectedLang(videoId, 0L, ""); }

    static String sp114SelectedLang(String videoId, long urlHash, String profile) {
        String v = workerSelVid, l = workerSelLang;
        // SP-114 review fix: the language is paired with the stream (url hash) and filtered by the profile like the early start.
        if (videoId == null || !videoId.equals(v) || l == null) return "";
        if (urlHash != 0L && workerSelHash != urlHash) return "";
        return TrackChooser.normalize(PlayingChecks.admissionLang(l, profile));
    }

    /** SP-114: {@link #sp114SelectedLang} with a bounded wait (state ticks arrive once a second). */
    static String sp114AwaitSelectedLang(String videoId, long maxMs, PlaybackGuard guard) {
        return sp114AwaitSelectedLang(videoId, maxMs, guard, 0L, "");
    }

    static String sp114AwaitSelectedLang(String videoId, long maxMs, PlaybackGuard guard, long urlHash, String profile) {
        long end = System.currentTimeMillis() + maxMs;
        String l = sp114SelectedLang(videoId, urlHash, profile);
        while (l.isEmpty() && System.currentTimeMillis() < end && (guard == null || !guard.isCancelled())) {
            // SP-168: the wait is for the selection to ARRIVE. One that is known and only disagrees with the
            // profile does not change by waiting (2.5 s lost on every such episode).
            if (SP168_ENABLED && !sp168SelectedRaw(videoId, urlHash).isEmpty()) {
                l = sp114SelectedLang(videoId, urlHash, profile); // (review) it may have arrived between the two reads
                break;
            }
            try { Thread.sleep(100L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
            l = sp114SelectedLang(videoId, urlHash, profile);
        }
        return l;
    }

    /** SP-168: kill switch (tests). */
    static volatile boolean SP168_ENABLED = true;

    /** SP-168: the player's selected audio language for this video and stream as the worker last heard it,
     * not filtered by the profile ("" unknown, another video or another stream). */
    static String sp168SelectedRaw(String videoId, long urlHash) { return sp114SelectedLang(videoId, urlHash, ""); }

    /**
     * SP-168: the 'played' hint of a job: rule 1b of the track choice, which prefers that language in every
     * copy and falls through when a copy has none (nothing is refused for it). For the playing episode's job it
     * is the language the player plays now when that is known; else the stored one. Pure.
     */
    static String sp168PlayedHint(String stored, String selectedNow, boolean playingJob) {
        String sel = playingJob ? TrackChooser.normalize(selectedNow) : "";
        return !sel.isEmpty() ? sel : stored == null ? "" : stored;
    }

    /** SP-168: refreshes the playing job's played hint from the running player; one log line when it changes. Never throws. */
    private static void sp168Refresh(Pending p) {
        try {
            if (!SP168_ENABLED || p == null || !p.playingAudio || p.videoId == null) return;
            String was = p.playedAudioLang == null ? "" : p.playedAudioLang;
            String now = sp168PlayedHint(was, sp168SelectedRaw(p.videoId, streamUrlHash(p.url)), true);
            if (now.equals(was)) return;
            p.playedAudioLang = now;
            Log.i(TAG, "sp168 played hint lang=" + now + " was=" + (was.isEmpty() ? "-" : was) + " vid=" + p.videoId);
        } catch (Throwable ignored) {
            // the stored hint stands
        }
    }

    /** SP-168: the hint for a reference built now (refreshed first), or the fallback when there is none. */
    private static String sp168Played(Pending p, String fallback) {
        sp168Refresh(p);
        String h = p == null || p.playedAudioLang == null ? "" : p.playedAudioLang;
        return !h.isEmpty() ? h : fallback == null ? "" : fallback;
    }

    /** SP-168: gives the stand-in rows already built the hint that arrived after them, in place (the late probe
     * handler adds to the same list). Never throws. */
    static void sp168Restamp(List<OneAheadPlanner.FileRef> rows, String hint) {
        if (rows == null || hint == null || hint.isEmpty()) return;
        try {
            if (rows instanceof AsyncRefs) { ((AsyncRefs) rows).restampPlayed(hint); return; } // (review) the neighbours
            synchronized (rows) {
                for (int i = 0; i < rows.size(); i++) {
                    OneAheadPlanner.FileRef r = rows.get(i);
                    if (r != null && !hint.equals(r.playedLang == null ? "" : r.playedLang)) rows.set(i, r.withPlayed(hint));
                }
            }
        } catch (Throwable ignored) {
            // rows keep their hint
        }
    }

    /** SP-168: the row with the hint (the same object when it has it already or there is no hint). Pure. */
    static OneAheadPlanner.FileRef sp168WithHint(OneAheadPlanner.FileRef r, String hint) {
        if (r == null || hint == null || hint.isEmpty()) return r;
        return hint.equals(r.playedLang == null ? "" : r.playedLang) ? r : r.withPlayed(hint);
    }

    /** SP-168: a copy of the rows with the hint on each (for a list that cannot be changed in place). Pure. */
    static List<OneAheadPlanner.FileRef> sp168RestampCopy(List<OneAheadPlanner.FileRef> rows, String hint) {
        List<OneAheadPlanner.FileRef> c = new ArrayList<>(rows == null ? 0 : rows.size());
        if (rows != null) for (OneAheadPlanner.FileRef r : rows) c.add(sp168WithHint(r, hint));
        return c;
    }

    static boolean sp91AwaitPlayerForReads(String videoId, PlaybackGuard readGuard) { return sp91AwaitPlayerForReads(videoId, 0L, readGuard); }

    static boolean sp91AwaitPlayerForReads(String videoId, long pickMs, PlaybackGuard readGuard) {
        while (!sp91PlayerStarted(videoId, pickMs)) {
            if (readGuard != null && readGuard.isCancelled()) return false;
            try { Thread.sleep(100L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return false; }
        }
        return readGuard == null || !readGuard.isCancelled();
    }

    private static final class Sp91PrewarmPush {
        volatile OneAheadWorkerLink target;
        volatile android.os.Bundle lastBundle;
        volatile boolean stopped;
        Sp91PrewarmPush(OneAheadWorkerLink initial) { target = initial; }
        void publish(Context ctx, String vid, long hash, OneAheadPrewarm.Taken taken, boolean done) {
            if (stopped) return;
            android.os.Bundle b = new android.os.Bundle();
            b.putString("videoId", vid); b.putLong("urlHash", hash); b.putBoolean("pwDone", done);
            if (taken != null) writePrewarm(b, taken);
            if (!spillForSend(ctx, b, done ? "prewarm" : "prewarm-meta", vid)) return;
            lastBundle = b;
            OneAheadWorkerLink l = target;
            if (l != null && !l.isClosed()) l.sendPrewarm(b);
        }
        void rebind(OneAheadWorkerLink next) { target = next; android.os.Bundle b = lastBundle; if (b != null && next != null && !next.isClosed()) next.sendPrewarm(b); }
        void stop() { stopped = true; }
        boolean active() { OneAheadWorkerLink l = target; return !stopped && (l == null || !l.isClosed()); }
    }

    private static Sp91PrewarmPush sp91LaunchPrewarmPush(final Context ctx, final Pending p, final String pwVid,
                                                         final long pwHash, final boolean needMeta, final OneAheadWorkerLink initialLink) {
        final Sp91PrewarmPush push = new Sp91PrewarmPush(initialLink);
        Thread t = new Thread(() -> {
            try {
                if (needMeta && push.active()) {
                    long metaEnd = System.currentTimeMillis() + SP91_META_WAIT_MS;
                    MetaInfo m = null;
                    synchronized (SP91_APP_META_LOCK) {
                        while (push.active() && PREWARM.hasActive()) {
                            if (pwVid.equals(sp91AppMetaVid) && sp91AppMeta != null) { m = sp91AppMeta; break; }
                            long left = metaEnd - System.currentTimeMillis();
                            if (left <= 0L) break;
                            try { SP91_APP_META_LOCK.wait(Math.min(left, 100L)); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return; }
                        }
                    }
                    if (m != null && push.active() && PREWARM.hasActive())
                        push.publish(ctx, pwVid, pwHash, new OneAheadPrewarm.Taken(Math.max(0L, System.currentTimeMillis() - p.pickMs),
                                null, m.seasonIds, m.runtimeSec, m.name, java.util.Collections.<String, List<String[]>>emptyMap(), m.unairedIds), false);
                }
                if (!push.active()) return;
                OneAheadPrewarm.Taken full = PREWARM.take(oneAheadOn(ctx), pwVid, pwHash, SP91_PREWARM_WAIT_CAP_MS,
                        () -> !push.active() || !oneAheadOn(ctx) || PlayingChecks.preempted(pwVid, preemptVid));
                if (push.active()) push.publish(ctx, pwVid, pwHash, full, true);
            } catch (Throwable ignored) { }
        }, "oneahead-pw-push");
        t.setDaemon(true);
        t.start();
        return push;
    }
    /** SP-66: rows skipped by the pre-resolve clip net in this job (one summary line per job). */
    private static final java.util.concurrent.atomic.AtomicInteger SP66_JOB_SKIPPED =
            new java.util.concurrent.atomic.AtomicInteger();

    /** Records when this video's stream was picked (first sighting wins until the video changes). */
    public static void noteStreamPick(String videoId) {
        try {
            if (videoId == null || videoId.isEmpty()) return;
            PREWARM.dropIfOtherVideo(videoId);
            if (!videoId.equals(pickVid)) {
                pickVid = videoId;
                pickAtMs = System.currentTimeMillis();
            }
        } catch (Throwable ignored) { /* diagnostics only */ }
    }

    /**
     * SP-150: app process, called when the stream SCREEN first shows an episode that will be picked automatically.
     * The season's episode list and the neighbour episodes' stream lists do not depend on which stream is picked,
     * and the add-on needs 4 to 10 s for them. Asked here they are in hand at the pick, not 4 to 10 s after it
     * (TV round ZUa: asked at the pick, answered 4.4 to 8.3 s later, references chosen 7.5 to 15 s after the pick;
     * the pick itself comes 8 to 9.5 s after the screen opens). Stream lists and metadata only: the task the pick
     * starts, without the picked stream's name. No media reads, no link requests; on the caller's thread only
     * three setting reads and a thread start.
     */
    public static void onStreamScreen(Context ctx, String videoId, String metaTransport) {
        try {
            if (ctx == null || videoId == null || videoId.isEmpty() || !videoId.contains(":")) return;
            final Context appCtx = ctx.getApplicationContext();
            if (appCtx == null) return;
            if (!IntroSkipPrefs.isEnabled(appCtx) || !IntroSkipPrefs.isOneAheadEnabled(appCtx)) return;
            final boolean onlyCached = IntroSkipPrefs.isOnlyCachedList(appCtx);
            final String metaT = metaTransport == null ? "" : metaTransport;
            if (PREWARM.startEarly(true, videoId, cancelled -> runPrewarm(appCtx, videoId, metaT, onlyCached, "", cancelled))) {
                safeLog("sp150 screen prewarm started vid=" + videoId);
            }
        } catch (Throwable ignored) { /* pre-warm is optional */ }
    }

    /** App process, called at StreamAutoPick pick: pre-warms metadata + reference queries in memory (no media reads). */
    public static void onStreamPick(Context ctx, String videoId, List<StreamRanker.Ranked> ranked, String metaTransport) {
        try {
            if (ctx == null || videoId == null || videoId.isEmpty() || !videoId.contains(":")
                    || ranked == null || ranked.isEmpty()) return;
            final Context appCtx = ctx.getApplicationContext();
            if (appCtx == null) return;
            if (!IntroSkipPrefs.isEnabled(appCtx) || !IntroSkipPrefs.isOneAheadEnabled(appCtx)) { PREWARM.clear(); return; }
            StreamRanker.Ranked top = ranked.get(0);
            String url = top == null || top.stream == null ? null : top.stream.url;
            try {
                // SP-67a2: the app press path joins the same cross-process 2-slot gate file
                // FIX A: on EVERY pick (a non-direct top took the early return below and left
                // the app on process-local 2+2=4). Loopback stays exempt inside the gate.
                app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared()
                        .configureStateFile(new File(storeDir(appCtx), "debrid-gate.state"));
            } catch (Throwable ignored) { /* process-local gating still applies */ }
            if (!OneAheadGate.isDirectHttp(url)) { PREWARM.clear(); return; }
            final boolean onlyCached = IntroSkipPrefs.isOnlyCachedList(appCtx);
            List<String[]> proxyRows = new ArrayList<>();
            for (StreamRanker.Ranked r : ranked) {
                if (r != null && r.meta != null && r.stream != null && r.meta.cached
                        && StreamRanker.backgroundUsable(r.meta, onlyCached)
                        && r.stream.url != null && !r.stream.url.isEmpty())
                    proxyRows.add(new String[]{r.stream.url, OneAheadSmallRef.sp201RowFileName(r.stream.fileName, r.stream.title), String.valueOf(r.meta.sizeBytes)});
            }
            final String metaT = metaTransport == null ? "" : metaTransport;
            // SP-81: the picked row's name tells the pre-query which release family the job will prefer.
            final String pickedName = top == null || top.stream == null || top.stream.fileName == null
                    ? "" : top.stream.fileName;
            // SP-220: the head-start reader may read a lighter copy of this episode when the playing copy is dense
            ThemeLivePrelisten.offerCopies(url, proxyRows);
            autoPickVid = videoId; autoPickAtMs = System.currentTimeMillis(); directStart = null; // SP-347f
            PREWARM.start(true, videoId, streamUrlHash(url), proxyRows,
                    cancelled -> runPrewarm(appCtx, videoId, metaT, onlyCached, pickedName, cancelled));
            long sp150Age = PREWARM.lastBindAgeMs(); // SP-150: the screen's task was taken over instead of a new one
            if (sp150Age >= 0L) safeLog("sp150 screen prewarm bound at the pick vid=" + videoId + " age_ms=" + sp150Age);
            // SP-91: queue the playing-audio job at pick so the stand-in search (A5, at pick) and
            // neighbour list + copy choice + link resolve (A1, pick+3s) overlap the player's startup.
            // S2: disk checks run off the onStreamPick thread so player navigation is never delayed.
            long topSize = top == null || top.meta == null ? 0L : top.meta.sizeBytes;
            try { sp91ScheduleEarlyStart(appCtx, videoId, url, pickedName, metaT, topSize); }
            catch (Throwable ignored) { /* early start is optional */ }
        } catch (Throwable ignored) { /* pre-warm is optional */ }
    }

    /** SP-347f: the last automatic pick: another copy opened for the same episode soon after it is a switch, not a start of its own. */
    private static volatile String autoPickVid = "";
    private static volatile long autoPickAtMs;
    static final long SP347F_SWITCH_MS = 120_000L;
    /** SP-347f: a session older than this at the file's first sight is not this start's own: its early search is left to the poll. */
    static final long SP347F_SESSION_FRESH_MS = 5_000L;
    /** SP-347f2: the longest a playing job waits for the start's own lookup: the 95th percentile of the recorder's 82 lookups of a
     *  playing episode, replayed under the SP-341a rule (9.2 s), in whole seconds; then the job asks itself, as before SP-347f. */
    static final long SP347F_WAIT_MS = 10_000L;

    /** SP-347f: the one copy lookup of an episode that started with no pick; the head start and the playing job share its rows. */
    static final class DirectStart {
        final String vid, url;
        private boolean done, failed;
        private List<String[]> rows; // {url, name, size}, usable cached rows; null = nothing was asked

        DirectStart(String vid, String url) { this.vid = vid; this.url = url; }

        synchronized void finish(List<String[]> r, boolean bad) { if (!done) { rows = r; failed = bad; done = true; notifyAll(); } }

        /** SP-347f2: "" once the lookup gave another copy to read, else why not: timeout, failed, empty; stopped, none (nothing was asked). */
        synchronized String await(long maxMs, java.util.function.BooleanSupplier stop) throws InterruptedException {
            long end = System.currentTimeMillis() + maxMs;
            while (!done) {
                long left = end - System.currentTimeMillis();
                if (stop != null && stop.getAsBoolean()) return "stopped";
                if (left <= 0L) return "timeout";
                wait(Math.min(left, 100L));
            }
            return failed ? "failed" : rows == null ? "none" : hasOtherStream(rows, url) ? "" : "empty";
        }
    }

    private static volatile DirectStart directStart;

    /** SP-347f: the rows this start's own lookup found for the playing job (waits while it runs); null = none: the job asks itself. */
    static List<String[]> directRowsFor(String videoId, String url, java.util.function.BooleanSupplier stop) {
        try {
            DirectStart d = directStart;
            if (d == null || !d.vid.equals(videoId) || !d.url.equals(url)) return null;
            String why = d.await(SP347F_WAIT_MS, stop);
            if (why.isEmpty()) return d.rows;
            if (!"none".equals(why) && !"stopped".equals(why)) safeLog("sp347f start lookup " + why + " worker asks itself vid=" + videoId);
        } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        return null;
    }

    /**
     * SP-347f: app process, main thread: an episode reached the player with no stream pick (play-next from inside the
     * player, Continue Watching). Off this thread, and only when no stored result already answers the opening: the
     * playing episode's own search starts now, as at a pick, and, with no copies {@code held}, its copies are asked ONCE:
     * the rows go to the head start (a late offer) and to that search, which asks itself only without them. TV: 12 of the owner's 29
     * such starts held nothing (American Horror Story S3E2 12-18: 'stand-in plan offered=0' on a 9.75 GB file).
     */
    public static void onDirectStart(Context ctx, String videoId, String url, boolean held, String streamTransport, String metaTransport) {
        try {
            if (ctx == null || videoId == null || !videoId.contains(":") || !OneAheadGate.isDirectHttp(url)) return;
            final Context appCtx = ctx.getApplicationContext();
            long now = System.currentTimeMillis(), session = sessionStartMs;
            if (appCtx == null || !IntroSkipPrefs.isEnabled(appCtx) || !IntroSkipPrefs.isOneAheadEnabled(appCtx)) return;
            if (videoId.equals(autoPickVid) && now - autoPickAtMs < SP347F_SWITCH_MS) return; // a switch to another copy
            // The player's session began a moment before this call; a pick's comes before its session. The search takes the
            // session as its own only when that began after the start's time stamp (sp91PlayerStarted).
            final long startMs = session > 0L && now - session <= SP347F_SESSION_FRESH_MS ? session - 1L : 0L;
            final DirectStart d = held ? null : new DirectStart(videoId, url);
            directStart = d; // (review 1) with held copies too: an older start's answer never stands for this one
            if (d != null) ThemeLivePrelisten.expectCopies(url);
            Thread t = new Thread(() -> directStartRun(appCtx, videoId, url, d, startMs,
                    streamTransport == null ? "" : streamTransport, metaTransport == null ? "" : metaTransport), "oneahead-direct-start");
            t.setDaemon(true);
            t.start();
        } catch (Throwable ignored) { /* the poll starts the search, as before */ }
    }

    private static void directStartRun(Context ctx, String videoId, String url, DirectStart d, long startMs, String streamT, String metaT) {
        List<String[]> rows = null;
        boolean failed = false;
        try {
            if (storedIntroBlocks(ctx, videoId)) return;
            app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared()
                    .configureStateFile(new File(storeDir(ctx), "debrid-gate.state"));
            boolean onlyCached = IntroSkipPrefs.isOnlyCachedList(ctx);
            if (startMs > 0L && videoId.equals(pickVid) && sp91EarlyAdmit(true, true, StreamRanker.requestOf(videoId)[1] > 0, true,
                    false, nextJobFor(videoId), AUDIO.latched(videoId), false) == null) {
                PREWARM.start(true, videoId, streamUrlHash(url), null,
                        cancelled -> runPrewarm(ctx, videoId, metaT, onlyCached, "", cancelled));
                sp91ScheduleEarlyStart(ctx, videoId, url, "", metaT, 0L, startMs);
            }
            if (d == null) return;
            NextPrep.restoreAddons(ctx.getFilesDir()); // SP-150b: right after an app start
            String metaId = PlayingChecks.metaIdOf(videoId);
            List<String> addons = NextPrep.knownStreamTransports(metaId.isEmpty() ? videoId : metaId, streamT);
            if (addons.isEmpty()) return;
            rows = new ArrayList<>();
            for (String[] r : NextPrep.queryEpisodeStreams("series", videoId, addons, standInEarly(), onlyCached, line -> safeLog(line)))
                if (r != null && r.length >= 4 && "1".equals(r[2])) rows.add(new String[]{r[0], r[1], r[3]});
            safeLog("sp347f start lookup cached=" + rows.size() + " addons=" + addons.size() + " vid=" + videoId);
        } catch (Throwable bad) { failed = true; // nothing to offer
        } finally {
            if (d != null) {
                d.finish(rows, failed);
                ThemeLivePrelisten.offerLate(url, rows, ThemeLiveStage.appLog());
            }
        }
    }

    /** SP-91 S2: single-threaded background executor keeping early-start disk checks off the pick thread. */
    private static volatile ExecutorService sp91AdmitExec;

    private static ExecutorService sp91AdmitExecutor() {
        ExecutorService e = sp91AdmitExec;
        if (e == null) {
            synchronized (OneAheadTrigger.class) {
                e = sp91AdmitExec;
                if (e == null) {
                    e = new java.util.concurrent.ThreadPoolExecutor(1, 1,
                            0L, java.util.concurrent.TimeUnit.MILLISECONDS,
                            new java.util.concurrent.LinkedBlockingQueue<Runnable>(), r -> {
                        Thread t = new Thread(r, "oneahead-sp91-admit");
                        t.setPriority(Thread.MIN_PRIORITY);
                        t.setDaemon(true);
                        return t;
                    });
                    sp91AdmitExec = e;
                }
            }
        }
        return e;
    }

    static void sp91ScheduleEarlyStart(final Context appCtx, final String videoId, final String url,
                                       final String fileName, final String metaTransport, final long sizeBytes) {
        sp91ScheduleEarlyStart(appCtx, videoId, url, fileName, metaTransport, sizeBytes, 0L);
    }

    /** SP-347f: {@code startMs} > 0 = a start with no pick: its own time stamp, just before the player's session began. */
    private static void sp91ScheduleEarlyStart(final Context appCtx, final String videoId, final String url, final String fileName,
                                               final String metaTransport, final long sizeBytes, final long startMs) {
        try {
            if (appCtx == null || videoId == null || videoId.isEmpty() || url == null || url.isEmpty()) return;
            noteStreamPick(videoId);
            notePlayingVid(videoId);
            boolean en = IntroSkipPrefs.isEnabled(appCtx), oa = IntroSkipPrefs.isOneAheadEnabled(appCtx);
            boolean ser = videoId.contains(":") && StreamRanker.requestOf(videoId)[1] > 0;
            boolean dir = OneAheadGate.isDirectHttp(url), nxt = nextJobFor(videoId), trd = AUDIO.latched(videoId);
            if (sp91EarlyAdmit(en, oa, ser, dir, false, nxt, trd, false) != null) return;
            final long pickMs = startMs > 0L ? startMs : sp91StampNewPick(videoId);
            if (startMs > 0L) { pickVid = videoId; pickAtMs = startMs; }
            sp91AdmitExecutor().execute(() -> sp91TryEarlyStart(appCtx, videoId, url, fileName, metaTransport, sizeBytes, pickMs));
        } catch (Throwable ignored) { /* early start is optional */ }
    }

    /**
     * SP-91 D: a REAL new pick (one that goes on to schedule a new early job) stamps pickVid/pickAtMs fresh. noteStreamPick
     * keeps the first time until the video changes, which left a re-pick of the SAME episode with the old pick time.
     * A repeat within one pick (the early job for this video is already queued or running) keeps the first time.
     */
    static long sp91StampNewPick(String videoId) {
        if (!queuedPlayingJob(videoId) && !videoId.equals(runningVid)) { pickVid = videoId; pickAtMs = System.currentTimeMillis(); }
        return streamPickFor(videoId, System.currentTimeMillis());
    }

    static void sp91TryEarlyStart(Context appCtx, String videoId, String url, String fileName,
                                  String metaTransport, long sizeBytes, long pickMs) {
        try {
            if (appCtx == null || videoId == null || videoId.isEmpty() || url == null || url.isEmpty()) return;
            String curPick = pickVid;
            if (curPick != null && !curPick.isEmpty() && !videoId.equals(curPick)) return;
            if (!(pickMs > 0L)) { noteStreamPick(videoId); pickMs = streamPickFor(videoId, System.currentTimeMillis()); }
            String pre = preemptForPlaying(videoId);
            boolean busy = (workerBusy() && pre.isEmpty()) || queuedPlayingJob(videoId)
                    || (runningVid != null && runningVid.equals(videoId));
            boolean en = IntroSkipPrefs.isEnabled(appCtx), oa = IntroSkipPrefs.isOneAheadEnabled(appCtx);
            boolean ser = videoId.contains(":") && StreamRanker.requestOf(videoId)[1] > 0;
            boolean dir = OneAheadGate.isDirectHttp(url), nxt = nextJobFor(videoId), trd = AUDIO.latched(videoId);
            if (sp91EarlyAdmit(en, oa, ser, dir, false, nxt, trd, busy) != null) return;
            if (sp91EarlyAdmit(en, oa, ser, dir, storedIntroBlocks(appCtx, videoId), nxt, trd, busy) != null) return;
            String showMetaId = PlayingChecks.metaIdOf(videoId);
            boolean storedTheme = OneAheadThemes.hasStoredTheme(storeDir(appCtx), showMetaId, videoId);
            boolean tplReady = fastTemplateReady(appCtx, videoId);
            boolean themeReady = storedTheme || OneAheadThemes.fastThemeReady(storeDir(appCtx), showMetaId, videoId, 0L);
            if (effectiveMetaTransport(showMetaId, metaTransport).isEmpty() && !tplReady && !themeReady) return;
            List<String> knownT = NextPrep.knownStreamTransports(showMetaId.isEmpty() ? videoId : showMetaId, "");
            String streamT = knownT.isEmpty() ? "" : knownT.get(0);
            String chosen = videoId.equals(playSelVid) ? PlayingChecks.admissionLang(playSelLang, profileAudio(appCtx)) : "";
            Pending p = playingAudioPending(videoId, url, 0.0, false, streamT, metaTransport == null ? "" : metaTransport,
                    chosen, chosen.isEmpty() ? 0 : playSelChannels, chosen);
            if (sizeBytes > 0L && p.sizeBytes <= 0L) p.sizeBytes = sizeBytes;
            p.fast = tplReady || themeReady || cachedRefsReady(appCtx, videoId);
            p.storedTheme = p.fast && storedTheme;
            p.pickMs = pickMs;
            p.sp91Early = true;
            if (fileName != null && !fileName.isEmpty()) p.fileName = fileName;
            synchronized (AUDIO) {
                if (AUDIO.latched(videoId) || nextJobFor(videoId) || queuedPlayingJob(videoId)
                        || (runningVid != null && runningVid.equals(videoId))) return;
                pre = preemptForPlaying(videoId);
                if (workerBusy() && pre.isEmpty()) return;
                AUDIO.markTried(videoId);
            }
            jobSelVid = videoId; jobSelLang = p.admitLang; jobSelUrlHash = streamUrlHash(url);
            jobWorkerLang = ""; sp41h2PlayingStartMs = pickMs;
            if (!pre.isEmpty() && !pre.equals(preemptVid)) { preemptVid = pre; Log.i(TAG, "sp91 preempt vid=" + pre + " for=" + videoId); }
            ensureWorker();
            List<String> dropped = pre.isEmpty() ? new ArrayList<String>() : scrubQueuedExcept(videoId);
            try { worker.execute(new JobTask(p, appCtx.getApplicationContext())); }
            catch (Throwable submitErr) {
                AUDIO.untried(videoId);
                if (videoId.equals(jobSelVid)) { jobSelVid = ""; jobSelLang = ""; jobWorkerLang = ""; jobSelUrlHash = 0L; }
                return;
            }
            if (!pre.isEmpty()) requeuePreempted(appCtx, pre, videoId, dropped);
        } catch (Throwable ignored) { /* early start is optional */ }
    }

    /**
     * SP-81: the early rule for the neighbours of one playing file. With a release group in its name the
     * short grace applies once a copy of that group is in hand; without one it is the plain 3 s rule.
     */
    static NextPrep.Early refEarlyFor(String playingFileName) {
        final String group = OneAheadGate.releaseGroup(playingFileName);
        if (group == null || group.isEmpty()) return NextPrep.REF_EARLY;
        return NextPrep.REF_EARLY.withWanted(name -> OneAheadGate.sameFamily(name, group));
    }

    /**
     * SP-341a: the playing episode's stand-in list (lighter same-episode copies its sound may be read from) leaves a slow
     * addon behind under the neighbours' SP-81 rule instead of waiting for every addon. It held the playing file's own
     * sound read: TV ZXz The Mentalist S1E04, debrid-search gave 0 rows after its 12.0 s timeout while aiostreams had
     * answered 41 rows in 1.1 s; recorder part 6: 5 cold plays, 46 s. With fewer than 8 usable cached rows in hand it
     * waits as before. Always the 3 s grace, never the 0.5 s one: this list holds the playing file itself, whose own
     * release family would make the short grace trivially true, and an SP-81b chronic-slow mark (often set by those
     * 0.5 s neighbour cuts) must not cut a slightly slower addon that holds a lighter copy either.
     */
    static NextPrep.Early standInEarly() {
        return new NextPrep.Early(NextPrep.REF_EARLY.minCached, NextPrep.REF_EARLY.longGraceMs);
    }

    private static OneAheadPrewarm.Data runPrewarm(Context ctx, String videoId, String metaTransport,
                                                   boolean onlyCached, String pickedName,
                                                   java.util.function.BooleanSupplier cancelled) {
        if (cancelled.getAsBoolean() || !IntroSkipPrefs.isEnabled(ctx) || !IntroSkipPrefs.isOneAheadEnabled(ctx)) return null;
        // SP-150b: after an app start the saved stream addons stand in until a list has loaded; otherwise what is
        // known now is saved for the next start. This is the list task's background thread; no address is logged.
        try {
            File sp150bDir = ctx.getFilesDir();
            if (NextPrep.restoreAddons(sp150bDir)) safeLog("sp150b saved addons taken vid=" + videoId);
            else NextPrep.saveAddons(sp150bDir);
        } catch (Throwable ignored) { /* the lists are asked at the pick, as before */ }
        if (storedIntroBlocks(ctx, videoId) || nextJobFor(videoId)) return null;
        String metaId = PlayingChecks.metaIdOf(videoId);
        List<String> addons = NextPrep.knownStreamTransports(metaId.isEmpty() ? videoId : metaId, "");
        String effMeta = effectiveMetaTransport(metaId, metaTransport);
        if (addons.isEmpty() || effMeta.isEmpty()) return null;
        Pending mp = new Pending();
        mp.videoId = videoId; mp.type = "series"; mp.metaId = metaId; mp.metaTransport = effMeta;
        MetaInfo meta = fetchMeta(mp);
        if (cancelled.getAsBoolean() || meta == null || meta.seasonIds == null || meta.seasonIds.isEmpty()) return null;
        sp91NotePrewarmMeta(videoId, meta);
        OneAheadStores.PlayedLangStore.Entry heard = playedAudio(ctx, mp);
        String wantAudio = heard.lang != null && !heard.lang.isEmpty() ? heard.lang : rememberedAudio(ctx, mp);
        if (wantAudio.isEmpty()) wantAudio = detectorAudio(ctx, mp);
        if (wantAudio.isEmpty()) wantAudio = profileAudio(ctx);
        OneAheadStores.FeatureStore fs = new OneAheadStores.FeatureStore(new File(storeDir(ctx), "features"));
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String epId : meta.seasonIds)
            if (epId != null && !epId.equals(videoId) && fs.keyForEpisode(epId, wantAudio) != null) seen.add(epId);
        String firstEp = meta.seasonIds.get(0);
        List<String> batch = new ArrayList<>();
        for (String epId : OneAheadGate.queryOrder(meta.seasonIds, videoId, meta.unairedIds)) {
            if (batch.size() >= MAX_STREAM_QUERIES
                    || (seen.size() + batch.size() >= OneAheadPlanner.MAX_REFS && !epId.equals(firstEp))) break;
            if (!seen.contains(epId)) batch.add(epId);
        }
        if (cancelled.getAsBoolean()) return null;
        Map<String, List<String[]>> rows = batch.isEmpty() ? java.util.Collections.<String, List<String[]>>emptyMap()
                : queryEpisodesConcurrently(batch, epId -> cancelled.getAsBoolean() ? null
                        : NextPrep.queryEpisodeStreams("series", epId, addons, refEarlyFor(pickedName), onlyCached, line -> safeLog(line)));
        ThemeTail.offer(videoId, rows); // SP-360: whether the titles go on after the song is read off a neighbour
        return cancelled.getAsBoolean() ? null : new OneAheadPrewarm.Data(meta.seasonIds, meta.runtimeSec, meta.name, rows, meta.unairedIds);
    }

    /** The pick time of this video: the stream-pick note, else its first candidate sighting, else now. */
    private static long streamPickFor(String videoId, long now) {
        if (videoId != null && videoId.equals(pickVid) && pickAtMs > 0) return pickAtMs;
        long cand = AUDIO.candidateSinceMs(videoId);
        return cand > 0 ? cand : now;
    }

    private static volatile String fastTplVid = "";
    private static volatile boolean fastTplReady;
    private static volatile String fastRefsVid = "";
    private static volatile boolean fastRefsReady;

    /** A stored intro template exists for this video's season (names only, cached per video). */
    private static boolean fastTemplateReady(Context ctx, String videoId) {
        try {
            if (videoId != null && videoId.equals(fastTplVid)) return fastTplReady;
            boolean ready = LiveEarTemplate.hasStoredTemplate(new File(storeDir(ctx), "features"),
                    LiveEarTemplate.seasonOf(videoId), LiveEarTemplate.TYPE_INTRO);
            fastTplVid = videoId == null ? "" : videoId;
            fastTplReady = ready;
            return ready;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void notePlayingVid(String videoId) {
        try {
            if (videoId == null || videoId.isEmpty()) return;
            PREWARM.dropIfOtherVideo(videoId);
            String show = PlayingChecks.showOf(videoId);
            boolean showChanged = !show.equals(playingShow);
            playingShow = show;
            String runVid = runningVid;
            boolean runIsPlaying = "playing".equals(runningKind);
            if (runVid != null && !runVid.isEmpty() && !runVid.equals(runningVid)) runVid = "";
            String stale = PlayingChecks.staleRunningVid(runVid, runIsPlaying, videoId);
            if (!stale.isEmpty() && !stale.equals(preemptVid)) {
                preemptVid = stale;
                if (PlayingChecks.staleRunningVid(runVid, videoId).isEmpty()) {
                    Log.i(TAG, "cancel vid=" + stale + " why=viewer-changed-episode");
                } else {
                    Log.i(TAG, "cancel vid=" + stale + " why=viewer-changed-show");
                }
            } else if (stale.isEmpty() && preemptVid != null && preemptVid.equals(runVid)
                    && !show.isEmpty() && show.equals(PlayingChecks.showOf(runVid))) {
                preemptVid = ""; // back on the running show before the tick: un-arm
            }
            if (stale.isEmpty()) {
                // Back on the running video before the tick (unknown shows have no show
                // key, so the show rule above cannot un-arm them): it keeps running.
                if (preemptVid != null && videoId.equals(runVid) && preemptVid.equals(runVid)) {
                    preemptVid = ""; // back on the running video before the tick: un-arm
                }
            }
            if (showChanged && !show.isEmpty()) dropQueuedOldShows();
        } catch (Throwable ignored) { /* diagnostics only */ }
    }

    // ---- join of prepared + lookup ---------------------------------------------
    private static final class Pending {
        String videoId, type, metaId, url, fileName, rowName, transport, metaTransport, curId, curUrl;
        ArrayList<String> transports;
        /** The episode PLAYING now (credits text scan only, mark-only result), not a next-episode job. */
        boolean playing;
        /** The episode PLAYING now as the audio detector's target (full run, stored result). */
        boolean playingAudio;
        boolean cached, external, hasIntro, hasCredits, preparedDone, lookupDone, started;
        /** Trusted subset of the lookup (embedded chapters, own times, borrowed-with-proof). */
        boolean trustedIntro, trustedCredits;
        long sizeBytes;
        double curDurSec;
        /** The metadata runtime the job priced the target with (0 when unknown): the hand-off length when no audio result has one. */
        double metaDurSec;
        /** Audio of the file playing now (ISO 639-2 + channels), read off the player's selected track. */
        String curAudioLang = "";
        int curAudioChannels;
        /** How curAudioLang was learned: TrackChooser.SELECTED (player), PREVIOUS (last episode) or UNKNOWN. */
        String curAudioSource = TrackChooser.UNKNOWN;
        /** What listen-while-playing heard on this show: rule 1b when the player gave nothing. */
        volatile String playedAudioLang = "";
        int playedAudioChannels;
        /** The show's remembered audio language (TrackMemory): rule 2 when the player gave nothing. */
        String remAudioLang = "";
        /** The detector's own remembered language for the show: rule 2b. */
        String detAudioLang = "";
        /** The app's configured preferred audio language (Stremio profile): rule 3. */
        String profileAudioLang = "";
        /** Effective language this job was admitted with (selection or profile), for the restart rule. */
        String admitLang = "";
        /** Admitted at stream pick for the fast pass (the worker still runs the whole job). */
        boolean fast;
        /** A ranked OP theme song for this show is already stored on disk. */
        boolean storedTheme;
        /** SP-54b: set on the old job when a same-episode restart queues its replacement behind it. */
        volatile boolean superseded;
        /** A counted text-scan crash on this job released its tried latches for the one allowed retry. */
        volatile boolean crashRetry;
        /** SP-41l: set while the job runs (diary/end); read after the link returns. Never a URL. */
        volatile boolean sp41lDelivered;
        /** SP-41l: refs reported by the worker's start diary (0 when none arrived). */
        volatile int sp41lRefs;
        /** SP-41l CFX: set only when the job was really cancelled or lost (capped retry taken); default false. */
        volatile boolean sp41lAllowRetry;
        /** When the viewer picked this stream (wall ms): the fast pass's at_ms base in the worker. */
        long pickMs;
        /** SP-91: queued at pick before the first picture (stand-in at pick, refs at pick+3s). */
        boolean sp91Early;
        /** SP-91: a pick-time prewarm slot was still active at worker start and will push lists via MSG_PREWARM. */
        boolean sp91PrewarmActive;
        /** SP-91: set when an early job refuses no-duration (must not latch AUDIO/PLAY or spend sp60Mark). */
        volatile boolean sp91Retry;
        /** SP-91: set when an early job exits without running credits text scan (must not latch PLAY). */
        volatile boolean sp91SkipPlayLatch;
        /** SP-202: the audio job left its credits text scan for a later text job (a next-episode job was queued): PLAY stays open. */
        volatile boolean sp202TextDeferred;
        /** SP-202: this playing text job is the scan an audio job deferred: it keeps that scan's result rules (not mark-only). */
        boolean sp202TextAuto;
        /** Network chapter/own-times cover already checked on the trigger thread (see run): addDonors reuses it. */
        boolean chaptersChecked, ownTimesChecked;
        /** BORROW-2, worker: what stopped the borrow step; null once it ran (or the job never got that far). */
        String borrowStop;
        /** SP-70: this run is the delayed retry: the app side reads no link (chapters), only the worker under the gate. */
        volatile boolean sp70Retry;
        /** SP-295: next-episode job outcome flags (reset per run). */
        volatile boolean sp295NextFinished, sp295NextCancelled;
        /** SP-324: when this entry was made (wall ms): a half-join older than HALF_JOIN_MAX_MS stands for no job. */
        long bornMs = System.currentTimeMillis();
        /** SP-324: the next-episode preparation ended without handing a file (nothing found, no cached row, failure). */
        boolean prepEnded;
        /** NEXT-1: the next episode's skip lookup failed (a source did not answer): it reports "nothing known". */
        boolean lookupFailed;
    }

    /** SP-324: the longest a half-joined entry (one of lookup / prepared file still missing) stands for a coming job. */
    static final long HALF_JOIN_MAX_MS = 10L * 60_000L;

    private static final Map<String, Pending> PENDING = new ConcurrentHashMap<>();
    private static final Set<String> STARTED = java.util.Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static volatile ExecutorService worker;
    private static volatile OneAheadStores.ResultStore sharedResults;
    /** Video id of the job currently holding the single worker thread ("" when idle). */
    private static volatile String runningVid = "";
    /** The Pending holding the single worker thread (null when idle): a restart marks it superseded. */
    private static volatile Pending runningPending;
    /** Role of the job holding the single worker thread: "next", "playing", or "" when idle. */
    private static volatile String runningKind = "";
    /** Show of the file playing now (TrackMemory.showKey of curId), "" when unknown. */
    private static volatile String playingShow = "";
    /** Running vid to cancel because the viewer left its show (guard cancel path). */
    private static volatile String preemptVid = "";
    /** Worker-side copies (separate process) of the app's preemption state, via the state tick. */
    private static volatile String workerPreemptVid = "";
    private static volatile String workerPlayingShow = "";
    /** Worker-side copy of the app's queued next-episode video ids, via the state tick (SP-63). */
    private static volatile java.util.List<String> workerNextQueue = java.util.Collections.emptyList();
    /**
     * SP-41h5: video id whose playing job already finished its heads-first phase (intro or not).
     * Set by the worker's oneahead.heads diary line; read by playingAudioSettled so N+1's
     * preparation starts within ~2 min on a first-time show.
     */
    private static volatile String headsDoneVid = "";
    /** SP-202 (app side): episode and stream ("videoId|urlHash") whose audio job deferred its credits text scan behind
     * a queued next-episode job; "" when none. Set while that audio job still holds the worker, cleared when the text
     * job that replaces the scan has had its run. */
    private static volatile String sp202AutoTextKey = "";
    /** SP-41h5: wall ms when the playing episode's audio job was admitted (the next-start after_ms base). */
    private static volatile long sp41h2PlayingStartMs;

    /** Pure queue decision: running/new shows plus the show playing now -> queue or cancel-and-replace. */
    public static String queueDecision(String runningShow, String playingShowNow, String newShow) {
        String run = app.tikkamasalla.stremio.introskip.TrackMemory.showKey(runningShow);
        String play = app.tikkamasalla.stremio.introskip.TrackMemory.showKey(playingShowNow);
        String nw = app.tikkamasalla.stremio.introskip.TrackMemory.showKey(newShow);
        if (run.isEmpty() && (runningShow == null || runningShow.trim().isEmpty())) return "queue";
        // Fall back to raw ids when they carry no show key (movies, tmdb): compare directly.
        if (run.isEmpty()) run = runningShow == null ? "" : runningShow.trim();
        if (play.isEmpty() && playingShowNow != null && !playingShowNow.trim().isEmpty())
            play = playingShowNow.trim();
        if (nw.isEmpty() && newShow != null && !newShow.trim().isEmpty()) nw = newShow.trim();
        if (run.isEmpty()) return "queue";
        if (nw.equals(run)) return "queue";
        if (!play.isEmpty() && nw.equals(play) && !run.equals(play)) return "cancel";
        return "queue";
    }

    /** One queued unit: carries its Pending so preemption can drop old-show jobs by video id. */
    private static final class JobTask implements Runnable {
        final Pending job;
        final Context appCtx;
        JobTask(Pending job, Context appCtx) { this.job = job; this.appCtx = appCtx; }
        @Override public void run() {
            // The single thread runs tasks one at a time: the kind is this task's own.
            runningKind = job != null && (job.playingAudio || job.playing) ? "playing" : "next";
            runningPending = job;
            try {
                if (job.playing) OneAheadTrigger.runPlaying(appCtx, job);
                else if (job.playingAudio) OneAheadTrigger.runPlayingAudio(appCtx, job);
                else OneAheadTrigger.run(appCtx, job);
            } finally {
                runningKind = "";
                if (runningPending == job) runningPending = null;
            }
        }
    }

    /**
     * The running job the playing video displaces through {@link PlayingChecks#playingPreemptVid},
     * or "": the admit sites below arm it for the next state tick, so the worker it holds
     * does not count as busy for this episode.
     */
    private static String preemptForPlaying(String videoId) {
        return PlayingChecks.playingPreemptVid(runningVid, "next".equals(runningKind), videoId);
    }

    public static void onPrepared(Context ctx, String videoId, String type, String metaId, String url,
                                  String fileName, String transport, String metaTransport,
                                  boolean cached, long sizeBytes, boolean external) {
        try {
            if (ctx == null || videoId == null || videoId.length() == 0
                    || !settingOn(ctx)) return;
            Pending p = pending(videoId);
            synchronized (p) {
                p.type = type; p.metaId = metaId; p.url = url; p.fileName = fileName;
                p.transport = transport; p.metaTransport = metaTransport;
                p.cached = cached; p.sizeBytes = sizeBytes; p.external = external;
                p.preparedDone = true;
                p.prepEnded = false; // SP-324: a later preparation that found a file joins as usual
                p.sp70Retry = false; // SP-70: a fresh preparation is a normal job again
            }
            maybeStart(ctx, p);
        } catch (Throwable t) { Log.w(TAG, "prepared " + OneAheadGate.safeReason(t)); }
    }

    /**
     * NEXT-1 (TV 12-19, Alchemy of Souls S1E3; 11-29, tt12590266:2:3, an owner play): the next episode's skip lookup
     * failed one source, and the bridge used to return without a word ("lookup failed: ... no run"). The prepared file
     * arrived, the job waited for a lookup that never came, no next-episode job ran, and the half-joined entry then
     * refused the played episode its own search for 10 min (reason=next-job). A failed lookup knows nothing: it is
     * reported as a lookup with only what the sources that did answer said (often nothing), so the job starts as for any
     * episode the databases do not cover (on the TV they are withheld anyway). (review) The failure mark and the joined
     * lookup are set under one lock; with one-ahead off (or no context) no entry is made, an existing one is only
     * marked, so it never stands for a job that cannot start. Never throws.
     */
    public static void onLookupFailed(Context ctx, String videoId, boolean hasIntro, boolean hasCredits,
                                      boolean trustedIntro, boolean trustedCredits, String curId, String curUrl,
                                      double curDurSec, String curAudioLang, int curAudioChannels, String curAudioSource) {
        try {
            if (videoId == null || videoId.isEmpty()) return;
            if (ctx == null || !settingOn(ctx)) {
                Pending q = PENDING.get(videoId);
                if (q != null) synchronized (q) { q.lookupFailed = true; }
                return;
            }
            try { Log.i(TAG, "next1 lookup failed vid=" + videoId + " job=starts intro=" + hasIntro + " credits=" + hasCredits); }
            catch (Throwable ignored) { }
            lookupJoined(ctx, videoId, hasIntro, hasCredits, trustedIntro, trustedCredits, curId, curUrl, curDurSec,
                    curAudioLang, curAudioChannels, curAudioSource, true);
        } catch (Throwable ignored) {
            // One-ahead is optional.
        }
    }

    public static void onLookupDone(Context ctx, String videoId, boolean hasIntro, boolean hasCredits,
                                    String curId, String curUrl, double curDurSec) {
        onLookupDone(ctx, videoId, hasIntro, hasCredits, curId, curUrl, curDurSec, "", 0);
    }

    public static void onLookupDone(Context ctx, String videoId, boolean hasIntro, boolean hasCredits,
                                    String curId, String curUrl, double curDurSec,
                                    String curAudioLang, int curAudioChannels) {
        onLookupDone(ctx, videoId, hasIntro, hasCredits, curId, curUrl, curDurSec, curAudioLang, curAudioChannels,
                curAudioLang == null || curAudioLang.isEmpty() ? TrackChooser.UNKNOWN : TrackChooser.SELECTED);
    }

    public static void onLookupDone(Context ctx, String videoId, boolean hasIntro, boolean hasCredits,
                                    String curId, String curUrl, double curDurSec,
                                    String curAudioLang, int curAudioChannels, String curAudioSource) {
        onLookupDone(ctx, videoId, hasIntro, hasCredits, hasIntro, hasCredits,
                curId, curUrl, curDurSec, curAudioLang, curAudioChannels, curAudioSource);
    }

    public static void onLookupDone(Context ctx, String videoId, boolean hasIntro, boolean hasCredits,
                                    boolean trustedIntro, boolean trustedCredits,
                                    String curId, String curUrl, double curDurSec,
                                    String curAudioLang, int curAudioChannels, String curAudioSource) {
        lookupJoined(ctx, videoId, hasIntro, hasCredits, trustedIntro, trustedCredits, curId, curUrl, curDurSec,
                curAudioLang, curAudioChannels, curAudioSource, false);
    }

    /** The lookup half joins (NEXT-1: {@code failed} marks it under the same lock). */
    private static void lookupJoined(Context ctx, String videoId, boolean hasIntro, boolean hasCredits,
                                     boolean trustedIntro, boolean trustedCredits,
                                     String curId, String curUrl, double curDurSec,
                                     String curAudioLang, int curAudioChannels, String curAudioSource, boolean failed) {
        try {
            if (ctx == null || videoId == null || videoId.length() == 0
                    || !settingOn(ctx)) return;
            // The show playing now (for viewer-left-show preemption): "" when unknown.
            try {
                playingShow = app.tikkamasalla.stremio.introskip.TrackMemory.showKey(curId);
            } catch (Throwable ignored) {
                playingShow = "";
            }
            Pending p = pending(videoId);
            synchronized (p) {
                // Knowledge only grows: a later "nothing known" (external path)
                // never erases what an earlier lookup found or which file plays.
                p.hasIntro |= hasIntro; p.hasCredits |= hasCredits;
                p.trustedIntro |= trustedIntro; p.trustedCredits |= trustedCredits;
                if (curId != null && curId.length() > 0) p.curId = curId;
                if (curUrl != null && curUrl.length() > 0) p.curUrl = curUrl;
                if (curDurSec > 0) p.curDurSec = curDurSec;
                // The player's own track beats the previous episode's language; neither is erased by nothing.
                if (curAudioLang != null && curAudioLang.length() > 0
                        && !(TrackChooser.SELECTED.equals(p.curAudioSource) && !TrackChooser.SELECTED.equals(curAudioSource))) {
                    p.curAudioLang = curAudioLang;
                    p.curAudioChannels = curAudioChannels;
                    p.curAudioSource = curAudioSource == null ? TrackChooser.UNKNOWN : curAudioSource;
                }
                p.lookupFailed |= failed;
                p.lookupDone = true;
            }
            maybeStart(ctx, p);
        } catch (Throwable t) { Log.w(TAG, "lookup " + OneAheadGate.safeReason(t)); }
    }

    private static Pending pending(String videoId) {
        Pending p = PENDING.get(videoId);
        if (p == null) {
            Pending fresh = new Pending();
            fresh.videoId = videoId;
            Pending old = PENDING.putIfAbsent(videoId, fresh);
            p = old != null ? old : fresh;
            // Bound memory by dropping finished joins; half-joined ones stay.
            if (PENDING.size() > 8) PENDING.values().removeIf(q -> q.started);
        }
        return p;
    }

    private static void maybeStart(final Context ctx, Pending p) {
        synchronized (p) {
            if (p.started || !p.preparedDone || !p.lookupDone) return;
            p.started = true;
        }
        if (!STARTED.add(p.videoId)) {
            Log.i(TAG, "dropped vid=" + p.videoId + " why=duplicate");
            return;
        }
        ensureWorker();
        final Pending job = p;
        String runVidNow = runningVid;
        boolean busy = runVidNow != null && !runVidNow.isEmpty() && !runVidNow.equals(p.videoId);
        if (busy) {
            // A newer request for a different show wins when the viewer left the running show's.
            String decision = queueDecision(
                    app.tikkamasalla.stremio.introskip.TrackMemory.showKey(runVidNow),
                    playingShow,
                    app.tikkamasalla.stremio.introskip.TrackMemory.showKey(p.videoId));
            if ("cancel".equals(decision)) {
                preemptVid = runVidNow;
                Log.i(TAG, "cancel vid=" + runVidNow + " why=viewer-left-show");
                dropQueuedOldShows();
            }
        }
        worker.execute(new JobTask(job, ctx.getApplicationContext()));
        if (busy) {
            int pending = 0;
            try {
                if (worker instanceof java.util.concurrent.ThreadPoolExecutor)
                    pending = ((java.util.concurrent.ThreadPoolExecutor) worker).getQueue().size();
            } catch (Throwable ignored) {
                // Count is diagnostics only.
            }
            Log.i(TAG, "queued vid=" + p.videoId + " behind=" + runVidNow + " pending=" + pending);
            // SP-41h5: N+1's preparation queued/started behind N's playing job: after_ms since N
            // started proves the ~2 min goal on the TV round's log.
            if (!p.playing && !p.playingAudio && sp41h2PlayingStartMs > 0L) {
                try {
                    Log.i(TAG, "sp41h2 next-start vid=" + p.videoId + " after_ms="
                            + Math.max(0L, System.currentTimeMillis() - sp41h2PlayingStartMs));
                } catch (Throwable ignored) { /* log only */ }
            }
        }
    }

    /** The single FIFO trigger thread, created on first use. */
    private static void ensureWorker() {
        if (worker == null) {
            synchronized (OneAheadTrigger.class) {
                if (worker == null) worker = new java.util.concurrent.ThreadPoolExecutor(1, 1,
                        0L, java.util.concurrent.TimeUnit.MILLISECONDS,
                        new java.util.concurrent.LinkedBlockingQueue<Runnable>(), r -> {
                    Thread t = new Thread(r, "one-ahead-trigger");
                    t.setPriority(Thread.MIN_PRIORITY);
                    t.setDaemon(true);
                    return t;
                });
            }
        }
    }

    // ---- the playing episode: credits text scan, mark-only -------------------------------

    /**
     * App process, called by the player poll (any cadence; the checks run at most every
     * {@link PlayingChecks#TICK_MS}): records where the player is for the running scan's cancel rules and,
     * when {@link PlayingChecks#admit} says so, queues ONE text-only job for the file playing now. The job
     * rides the same FIFO thread and worker process as the next-episode jobs; its result is stored
     * mark-only. Fail soft, never throws.
     *
     * @param creditsSource a credits range of any source already stands for this episode
     * @param textStored    a stored text result (found or empty) was already read for this file
     */
    public static void onPlayingTick(Context ctx, String videoId, boolean series, String url, double posSec,
                                     double durSec, boolean creditsSource, boolean textStored) {
        onPlayingTick(ctx, videoId, series, url, posSec, durSec, creditsSource, textStored, "", "");
    }

    /**
     * Same poll with the playing item's addon transports: when no stored audio result
     * stands for the playing episode, {@link PlayingChecks#audioAdmit} queues the full
     * audio detector for it (the playing episode as target, season neighbours as
     * references) after about {@link PlayingChecks#AUDIO_DWELL_MS} on screen. Its stored
     * result reaches this session through the done counter, like a next-episode job's.
     */
    public static void onPlayingTick(Context ctx, String videoId, boolean series, String url, double posSec,
                                     double durSec, boolean creditsSource, boolean textStored,
                                     String streamTransport, String metaTransport) {
        onPlayingTick(ctx, videoId, series, url, posSec, durSec, creditsSource, textStored,
                streamTransport, metaTransport, "", 0);
    }

    /** Same poll with the player's currently selected audio track (language, channels). */
    public static void onPlayingTick(Context ctx, String videoId, boolean series, String url, double posSec,
                                     double durSec, boolean creditsSource, boolean textStored,
                                     String streamTransport, String metaTransport,
                                     String selLang, int selChannels) {
        try {
            if (ctx == null || videoId == null || videoId.isEmpty()) return;
            String prevPlay = playVid;
            notePlayingVid(videoId);
            playVid = videoId;
            playVidSessionMs = sessionStartMs;
            playUrlHash = streamUrlHash(url); // SP-54b: the old job's guard sees the file switch
            playPosSec = posSec;
            double jobDur = sp259JobDur(videoId, durSec);
            playDurSec = jobDur;
            long ses177 = sessionStartMs; // SP-177: the player's own length, with its video, stream and session
            sp177AppDur = jobDur > 0 && ses177 > 0L ? new Sp177Dur(videoId, streamUrlHash(url), ses177, jobDur) : null;
            if (!videoId.equals(prevPlay)) playSizeBytes = 0L;
            Pending known = PENDING.get(videoId);
            if (known != null) { synchronized (known) { if (url != null && url.equals(known.url) && known.sizeBytes > 0) playSizeBytes = known.sizeBytes; } }
            playSelVid = videoId;
            playSelLang = selLang == null ? "" : selLang;
            playSelHash = streamUrlHash(url);
            playSelChannels = selChannels;
            long now = System.currentTimeMillis();
            if (queuePlayingAudio(ctx, videoId, series, url, posSec, durSec, creditsSource, streamTransport, metaTransport, now)) return;
            if (jobDur <= 0 && durSec > 0) return; // SP-259: no credits text scan without the real length
            PlayingChecks.In in = new PlayingChecks.In();
            in.vid = videoId;
            in.textOn = creditsTextOn(ctx);
            in.series = series;
            in.directHttp = OneAheadGate.isDirectHttp(url);
            in.creditsSource = creditsSource;
            in.textStored = textStored;
            in.nextJobSameVid = nextJobFor(videoId);
            // The worker is only held by the job this episode displaces (its stop is armed
            // below at admission): it does not count as busy, the stale queue goes, and
            // this job takes it.
            String pre = preemptForPlaying(videoId);
            in.workerBusy = workerBusy() && pre.isEmpty();
            // SP-202 (review): the credits text scan an audio job deferred is admitted even while a credits range stands:
            // the inline scan it replaces ran then too (it moves an audio credits start that begins before the credits
            // are on screen: handoffWithText). The marker is read AFTER the worker-busy read: it is written before the
            // worker is released, so a free worker is never seen with a marker not yet written.
            final boolean sp202Auto = sp202AutoMatches(sp202AutoTextKey, videoId, url);
            in.creditsSource = sp202CreditsGate(creditsSource, sp202Auto);
            in.governorOpen = PlaybackGovernor.shared().mayRun(PlaybackGovernor.Kind.TEXT_SCAN);
            long since = sessionStartMs != 0L ? sessionStartMs // VIMU-2: or the external player's session
                    : app.tikkamasalla.stremio.progress.ExternalProgress.externalSince();
            in.sessionAgeMs = since == 0L ? 0L : now - since;
            in.posSec = posSec;
            in.durSec = durSec;
            String why = series ? PLAY.decide(now, in) : PLAY.decideText(now, in);
            if (why != null) {
                if (PLAY.shouldLog(videoId, why)) Log.i(TAG, "playing-check skip reason=" + why + " vid=" + videoId);
                return;
            }
            Pending p = new Pending();
            p.videoId = videoId;
            p.type = series ? "series" : "movie";
            p.metaId = PlayingChecks.metaIdOf(videoId);
            p.url = url;
            p.fileName = nameFromUrl(url);
            p.transport = "";
            p.metaTransport = "";
            p.curId = videoId;
            p.curUrl = url;
            p.curDurSec = durSec;
            p.cached = true; // it is playing: reading it starts no download
            p.playing = true;
            // SP-202: the scan an audio job left for later runs with that scan's result rules (the marker stays until it ran).
            p.sp202TextAuto = sp202Auto;
            p.started = p.preparedDone = p.lookupDone = true;
            // The episode on screen takes the worker now: the running job it displaces
            // yields on the next state tick (a cancelled run keeps its stored features
            // and result, and marks no attempt).
            if (!pre.isEmpty() && !pre.equals(preemptVid)) {
                preemptVid = pre;
                Log.i(TAG, "preempt vid=" + pre + " for=" + videoId);
            }
            ensureWorker();
            Log.i(TAG, "playing-check admit vid=" + videoId + " pos=" + (long) posSec + " dur=" + (long) durSec);
            List<String> dropped = pre.isEmpty() ? new ArrayList<String>() : scrubQueuedExcept(videoId);
            worker.execute(new JobTask(p, ctx.getApplicationContext()));
            if (!pre.isEmpty()) requeuePreempted(ctx, pre, videoId, dropped);
        } catch (Throwable t) { Log.w(TAG, "playing-check " + OneAheadGate.safeReason(t)); }
    }

    /**
     * The playing episode's audio decision: true when its full detector job was queued
     * now (the text scan rides that job, so the poll is done). Never throws.
     */
    private static boolean queuePlayingAudio(Context ctx, String videoId, boolean series, String url,
                                             double posSec, double durSec, boolean creditsSource,
                                             String streamTransport, String metaTransport, long now) {
        try {
            if (restartForLang(ctx, videoId, series, url, posSec, durSec, creditsSource,
                    streamTransport, metaTransport, now)) return true;
            PlayingChecks.AudioIn in = new PlayingChecks.AudioIn();
            in.vid = videoId;
            in.audioOn = IntroSkipPrefs.isOneAheadEnabled(ctx);
            in.series = series;
            in.directHttp = OneAheadGate.isDirectHttp(url);
            String sp60k = sp60Kind(storeDir(ctx), videoId);
            String sp60b = app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard.buildId(ctx);
            boolean sp60t = ("no-intro".equals(sp60k) || "unreadable".equals(sp60k))
                    && sp60Tried(storeDir(ctx), sp60b, videoId);
            in.audioStored = "intro".equals(sp60k) || sp60t;
            // SP-54c: a result stored for ANOTHER copy than the one playing (the player's probe) does not stand for it.
            String sp54cFile = in.audioStored && !"unreadable".equals(sp60k) ? sp54cStoredFile(storeDir(ctx), videoId, url) : "";
            boolean sp54cOther = sp54cSearchOther(sp54cFile, videoId, url);
            if (sp54cOther) in.audioStored = false;
            // SP-256: an empty result from this build's next-episode job leaves the episode on screen its own search.
            boolean sp256Next = !in.audioStored && sp256NextFoundNothing(storeDir(ctx), sp60b, videoId, sp60k);
            in.nextJobSameVid = nextJobFor(videoId);
            // Same displacement as the text scan: the job this episode preempts does not
            // count as busy, and this job queues behind it on the single worker thread.
            String pre = preemptForPlaying(videoId);
            in.workerBusy = workerBusy() && pre.isEmpty();
            in.metaMissing = effectiveMetaTransport(PlayingChecks.metaIdOf(videoId), metaTransport).isEmpty();
            in.governorOpen = PlaybackGovernor.shared().mayRun(PlaybackGovernor.Kind.PLAYING_INTRO);
            in.posSec = posSec;
            in.durSec = durSec;
            // Stream pick first: with a stored season template or theme clip the same job starts now
            // (its fast pass reads a short head; the heavy reads keep the worker guard).
            // cachedRefsReady hits flash: skip it when already latched or duration-less
            // (decideFast answers tried/no-duration without it).
            boolean refsReady = false;
            if (durSec > 0 && !AUDIO.latched(videoId)) refsReady = cachedRefsReady(ctx, videoId);
            String showMetaId = PlayingChecks.metaIdOf(videoId);
            boolean storedTheme = durSec > 0 && !AUDIO.latched(videoId)
                    && OneAheadThemes.hasStoredTheme(storeDir(ctx), showMetaId, videoId);
            boolean fast = AUDIO.decideFast(now, in, fastTemplateReady(ctx, videoId),
                    storedTheme || OneAheadThemes.fastThemeReady(storeDir(ctx), showMetaId, videoId, 0L),
                    refsReady) == null;
            if (!fast) {
                String why = AUDIO.decide(now, in);
                if (why != null) {
                    String sp54cTag = "audio-stored".equals(why) && !sp54cFile.isEmpty() ? " file=" + sp54cFile : "";
                    if (AUDIO.shouldLog(videoId, why + sp54cTag)) Log.i(TAG, "playing-job audio skip reason=" + why + sp54cTag + " vid=" + videoId);
                    return false;
                }
            }
            String profile = profileAudio(ctx);
            String chosen = PlayingChecks.admissionLang(playSelLang, profile);
            Pending p = playingAudioPending(videoId, url, sp259JobDur(videoId, durSec), creditsSource, streamTransport, metaTransport,
                    chosen, chosen.isEmpty() ? 0 : playSelChannels, chosen);
            p.fast = fast;
            p.storedTheme = fast && storedTheme;
            p.pickMs = streamPickFor(videoId, now);
            jobSelVid = videoId;
            jobSelLang = p.admitLang;
            jobSelUrlHash = streamUrlHash(url);
            jobWorkerLang = "";
            // SP-60: the log fires only for an admitted search (after PlayingChecks above).
            // The per-build attempt is spent at completion (runInWorker), never here: a
            // cancelled run marks no attempt, so a preempted job stays requeueable.
            try {
                int sp60idx = (videoId == null ? 0 : (videoId.hashCode() & 0x7fffffff) % 100000);
                android.util.Log.i(TAG, "sp60 admit vid-index=" + sp60idx + " stored=" + sp60k + " action=search");
            } catch (Throwable ignored) { /* log is best-effort */ }
            // The episode on screen takes the worker now: the running job it displaces
            // yields on the next state tick (a cancelled run keeps its stored features
            // and result, and marks no attempt).
            if (!pre.isEmpty() && !pre.equals(preemptVid)) {
                preemptVid = pre;
                Log.i(TAG, "preempt vid=" + pre + " for=" + videoId);
            }
            ensureWorker();
            if (sp54cOther) {
                sp54cMarkStarted(videoId, url); // the one other-copy start of this episode and link
                Log.i(TAG, "playing-job audio start reason=stored-other-file vid=" + videoId);
            }
            if (sp256Next) Log.i(TAG, "playing-job audio start reason=next-found-nothing vid=" + videoId);
            Log.i(TAG, "playing-job audio start vid=" + videoId + " pos=" + (long) posSec + " dur=" + (long) durSec);
            // SP-41h5: N's start (the next-start after_ms base): N+1's preparation starting here
            // proves the ~2 min goal on the TV round's log.
            sp41h2PlayingStartMs = now;
            List<String> dropped = pre.isEmpty() ? new ArrayList<String>() : scrubQueuedExcept(videoId);
            worker.execute(new JobTask(p, ctx.getApplicationContext()));
            if (!pre.isEmpty()) requeuePreempted(ctx, pre, videoId, dropped);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "playing-job audio " + OneAheadGate.safeReason(t));
            return false;
        }
    }

    /** The bare playing-audio job for one episode, admitted with one effective language. */
    private static Pending playingAudioPending(String videoId, String url, double durSec, boolean creditsSource,
                                               String streamTransport, String metaTransport,
                                               String lang, int channels, String admitLang) {
        Pending p = new Pending();
        p.videoId = videoId;
        p.type = "series";
        p.metaId = PlayingChecks.metaIdOf(videoId);
        p.url = url;
        p.fileName = nameFromUrl(url);
        p.transport = streamTransport == null ? "" : streamTransport;
        p.metaTransport = metaTransport == null ? "" : metaTransport;
        p.curId = videoId;
        p.curUrl = url;
        p.curDurSec = durSec;
        Pending prev = videoId == null ? null : PENDING.get(videoId);
        p.sizeBytes = prev != null && url != null && url.equals(prev.url) ? prev.sizeBytes : 0L;
        if (prev != null && url != null && url.equals(prev.url) && prev.fileName != null && !prev.fileName.isEmpty())
            p.rowName = prev.fileName;
        p.cached = true; // it is playing: reading it starts no download
        // A credits range already stands for this episode (any source): the borrow,
        // theme-fill and chapter/own-times cover checks must not hunt for credits again.
        // The trusted flags stay unset: this bare fact does not say the range is trusted,
        // and the intro may still be missing, so the detector run itself still happens.
        p.hasCredits = creditsSource;
        p.playingAudio = true;
        p.started = p.preparedDone = p.lookupDone = true;
        p.curAudioLang = lang == null ? "" : lang;
        p.curAudioChannels = channels;
        p.curAudioSource = p.curAudioLang.isEmpty() ? TrackChooser.UNKNOWN : TrackChooser.SELECTED;
        p.admitLang = admitLang == null ? "" : admitLang;
        return p;
    }

    /** True when a queued playing-audio job for this video id sits in the worker queue. */
    private static boolean queuedPlayingJob(String videoId) {
        try {
            if (worker instanceof java.util.concurrent.ThreadPoolExecutor) {
                for (Runnable r : new java.util.ArrayList<>(((java.util.concurrent.ThreadPoolExecutor) worker).getQueue())) {
                    if (r instanceof JobTask && videoId.equals(((JobTask) r).job.videoId)
                            && ((JobTask) r).job.playingAudio) return true;
                }
            }
        } catch (Throwable ignored) { /* queue peek is best-effort */ }
        return false;
    }

    /** Drops a queued (not running) playing-audio job for this video id; true when one was dropped. */
    private static boolean dropQueuedPlayingJob(String videoId) {
        try {
            if (!(worker instanceof java.util.concurrent.ThreadPoolExecutor)) return false;
            java.util.concurrent.ThreadPoolExecutor tp = (java.util.concurrent.ThreadPoolExecutor) worker;
            for (Runnable r : new java.util.ArrayList<>(tp.getQueue())) {
                if (r instanceof JobTask && videoId.equals(((JobTask) r).job.videoId)
                        && ((JobTask) r).job.playingAudio && tp.remove(r)) return true;
            }
        } catch (Throwable ignored) { /* dropping is best-effort */ }
        return false;
    }

    /**
     * The player's selected language changed after the playing job was admitted: cancel it
     * through the existing preempt path (the worker's guard polls it on the state tick, so its
     * reads stop) and queue one fresh job on the new language behind it on the single worker
     * thread, so two jobs never run at once. Reads already made stay in the old job and are
     * dropped with it. A delivered (stored) result ends the rule: it stands for its language.
     */
    /**
     * SP-54b restart line (numbers only, never a URL or name). Pure.
     * old is the wall ms the running job was cancelled at, new the wall ms the fresh job was queued at.
     */
    static String sp54bRestartLine(long cancelledAtMs, long queuedAtMs) {
        return "sp54b restart old=" + cancelledAtMs + " new=" + queuedAtMs;
    }

    private static boolean restartForLang(Context ctx, String videoId, boolean series, String url,
                                          double posSec, double durSec, boolean creditsSource,
                                          String streamTransport, String metaTransport, long now) {
        if (!videoId.equals(jobSelVid)) return false;
        // SP-54b: only a real file switch restarts (a track change inside the same file never
        // cancels that file's job); unknown hashes fail closed.
        long curHash = streamUrlHash(url);
        if (curHash == 0L || curHash == jobSelUrlHash) return false;
        boolean active = videoId.equals(runningVid) || queuedPlayingJob(videoId);
        boolean delivered = videoId.equals(doneVid) || hasAudioResultFile(ctx, videoId);
        if (!PlayingChecks.shouldRestart(active, delivered, jobSelLang, jobWorkerLang, playSelLang)) return false;
        String from = jobSelLang == null || jobSelLang.isEmpty()
                ? (jobWorkerLang == null || jobWorkerLang.isEmpty() ? "-" : jobWorkerLang) : jobSelLang;
        long sp54bCancelAtMs = System.currentTimeMillis();
        // SP-54b: the old job exits superseded (its exit takes no retry and releases no latch).
        // The stream-hash guard cancels it; the self preempt stays armed only until the
        // replacement starts (run() clears it before the new job's bundle is built).
        Pending old = runningPending;
        if (old != null && videoId.equals(old.videoId)) old.superseded = true;
        if (videoId.equals(runningVid)) preemptVid = videoId; // the job-cancel path of 6c957a6
        try { Log.i(TAG, "playing-job audio lang-restart vid=" + videoId + " from=" + from + " to=" + playSelLang); } catch (Throwable ignored) { }
        dropQueuedPlayingJob(videoId);
        AUDIO.restartAdmission(videoId, now);
        Pending p = playingAudioPending(videoId, url, sp259JobDur(videoId, durSec), creditsSource, streamTransport, metaTransport,
                playSelLang, playSelChannels, playSelLang);
        p.pickMs = streamPickFor(videoId, now);
        jobSelLang = playSelLang;
        jobSelUrlHash = curHash;
        jobWorkerLang = "";
        ensureWorker();
        worker.execute(new JobTask(p, ctx.getApplicationContext()));
        try { Log.i(TAG, sp54bRestartLine(sp54bCancelAtMs, System.currentTimeMillis())); } catch (Throwable ignored) { }
        AUDIO.markTried(videoId);
        return true;
    }

    /** App process, trigger thread: the playing episode's audio job. The full next-episode path runs it. */
    private static void runPlayingAudio(Context ctx, Pending p) {
        run(ctx, p);
        // This job is no longer the tracked playing job, unless a language restart already
        // replaced it (then the tracker names the restarted job's language, not this one's).
        if (p.videoId != null && p.videoId.equals(jobSelVid) && p.admitLang != null
                && p.admitLang.equals(jobSelLang)) { jobSelVid = ""; jobWorkerLang = ""; jobSelUrlHash = 0L; }
        // The text scan rode this job inside the runner (or the job was refused before it):
        // the playing text scan must not queue a second job for the same episode
        // (a pending crash retry keeps the latch open instead).
        // SP-202: a scan deferred behind a queued next-episode job leaves the latch open too (sp202NoteDeferred opened
        // it): the poll queues it as a playing text job once the worker is free.
        if (sp202LatchPlay(p.crashRetry, p.sp91Retry, p.sp91SkipPlayLatch, p.sp202TextDeferred)) PLAY.markTried(p.videoId);
        // SP-41l: a cancelled/lost playing-audio job releases both latches so the next
        // poll re-admits; delivered results keep them. The run() finally above already
        // re-marked AUDIO, so this undoes both marks when nothing was delivered.
        // SP-41l CFX: only on an actually-cancelled/lost job with retry budget left (never on refusals).
        // SP-54b: a superseded old job is excluded too (its exit must not unlatch the replacement).
        if (!p.superseded && !p.crashRetry && p.sp41lAllowRetry && sp41lShouldRelease(true, p.sp41lDelivered)) sp41lRelease(p.videoId);
    }

    /**
     * SP-202: the playing job leaves out its theme-locate step when a next-episode job of the same
     * show waits for the single worker (TV logs to 2026-12-10: 32 locate runs that read the episode
     * head, 4,500 s of worker time, none published a skip). Pure.
     */
    static boolean sp202SkipLocate(boolean playingAudio, boolean sameShowNextQueued) {
        return playingAudio && sameShowNextQueued;
    }

    /**
     * SP-202: the playing job's pending credits text scan (minutes of work for credits that are most
     * of an episode away) is not run inline while a next-episode job of the same show waits: it goes
     * behind that job as a playing text job. Only a scan that is pending and due is deferred. Pure.
     */
    static boolean sp202DeferText(boolean playingAudio, boolean textPendingAndDue, boolean sameShowNextQueued) {
        return playingAudio && textPendingAndDue && sameShowNextQueued;
    }

    /**
     * SP-202: the playing-text latch after an audio job: the old rule (no crash retry, no early retry,
     * no early exit before the text scan), and never when the job deferred its text scan. Pure.
     */
    static boolean sp202LatchPlay(boolean crashRetry, boolean sp91Retry, boolean sp91SkipPlayLatch, boolean textDeferred) {
        return !crashRetry && !sp91Retry && !sp91SkipPlayLatch && !textDeferred;
    }

    /**
     * SP-202 (review 2): the queue holds the episode RIGHT AFTER this one (same show and season, number + 1). That is
     * the one next-episode job a playing text job waits for instead of displacing (PlayingChecks.playingPreemptVid),
     * so only behind it is the credits text scan deferred; on a season that skips a number the scan stays inline, as
     * before. The no-argument form reads the worker-side copy of the queue. Fail closed.
     */
    static boolean sp202NextEpisodeQueued(String targetVideoId) {
        return sp202NextEpisodeQueued(targetVideoId, workerNextQueue);
    }

    static boolean sp202NextEpisodeQueued(String targetVideoId, java.util.List<String> queuedVids) {
        try {
            if (targetVideoId == null || targetVideoId.isEmpty() || queuedVids == null) return false;
            for (String v : queuedVids) if (PlayingChecks.isNextEpisode(targetVideoId, v)) return true;
        } catch (Throwable ignored) { /* fail closed */ }
        return false;
    }

    /** SP-202: the marker of a deferred credits text scan: the episode and its stream (hash only, never a URL). Pure. */
    static String sp202Key(String videoId, String url) {
        return (videoId == null ? "" : videoId) + "|" + streamUrlHash(url);
    }

    /** SP-202: true when the marker names this episode on this stream. An empty marker or id never matches. Pure. */
    static boolean sp202AutoMatches(String key, String videoId, String url) {
        return key != null && !key.isEmpty() && videoId != null && !videoId.isEmpty() && key.equals(sp202Key(videoId, url));
    }

    /** SP-202 (review): a standing credits range refuses a playing text scan, except the one an audio job deferred. Pure. */
    static boolean sp202CreditsGate(boolean creditsSource, boolean deferredAuto) {
        return creditsSource && !deferredAuto;
    }

    /**
     * SP-202 (review; app side, trigger thread, while this audio job still holds the worker): the job deferred its
     * credits text scan. The marker names episode and stream, and the playing-text latch is opened: an earlier job of
     * the same episode (one a language restart replaced, or a text job that could not resolve its link) may have set
     * it, and the deferred scan would never be admitted. A superseded job changes nothing: its replacement decides.
     */
    private static void sp202NoteDeferred(Pending p) {
        if (p == null || p.superseded || p.videoId == null || p.videoId.isEmpty()) return;
        p.sp202TextDeferred = true;
        sp202AutoTextKey = sp202Key(p.videoId, p.url);
        PLAY.untried(p.videoId);
    }

    /**
     * SP-202: the guard of a running theme-locate step: the job's own guard, and cancelled as soon as
     * a next-episode job of the same show waits for the worker (the step then drops with no result,
     * exactly like any cancelled locate). Null stays null.
     */
    static PlaybackGuard sp202YieldGuard(final PlaybackGuard base, final String videoId) {
        if (base == null) return null;
        return new PlaybackGuard() {
            @Override public boolean shouldPause() { return base.shouldPause(); }
            @Override public boolean isCancelled() { return base.isCancelled() || sp63NextQueued(videoId); }
        };
    }

    /** The result line for a playing-audio job that ends before the worker can report one. */
    private static void playingAudioNone(Pending p, long t0) {
        if (p != null && p.playingAudio) Log.i(TAG, "playing-job audio result vid=" + p.videoId
                + " intro=none credits=none ms=" + (System.currentTimeMillis() - t0) + " too-late");
    }

    /** SP-41l: a non-delivering playing-episode end releases the latches (pure). */
    static boolean sp41lShouldRelease(boolean playingEpisode, boolean delivered) {
        return playingEpisode && !delivered;
    }

    /**
     * SP-54b: a superseded old job's exit must not release the replacement's latches (pure).
     * The retry flag is checked too, so refused jobs (never allowed a retry) still never release.
     */
    static boolean sp54bReleaseDue(Pending p) {
        return p != null && !p.superseded && !p.crashRetry && p.sp41lAllowRetry
                && sp41lShouldRelease(p.playing || p.playingAudio, p.sp41lDelivered);
    }

    /** SP-295: true when both the job's URL and the currently playing stream are known and differ. Pure. */
    static boolean sp295StreamChanged(String jobUrl, long curPlayUrlHash) {
        long jobHash = streamUrlHash(jobUrl);
        return jobHash != 0L && curPlayUrlHash != 0L && jobHash != curPlayUrlHash;
    }

    /**
     * SP-295: true when a next-episode job exiting run() did NOT serve the currently playing file
     * (cancelled, died/incomplete, or ran on a different stream) and therefore must undo the
     * AUDIO.markTried latch set in run()'s finally block. Playing/playingAudio/superseded jobs
     * stay on their own SP-41l / SP-54b paths. Pure.
     */
    static boolean sp295ShouldUnlatchNext(boolean playing, boolean playingAudio, boolean superseded,
                                          boolean nextFinished, String jobUrl, long curPlayUrlHash) {
        if (playing || playingAudio || superseded) return false;
        return !nextFinished || sp295StreamChanged(jobUrl, curPlayUrlHash);
    }

    /** SP-295: compact reason word for the sp295 next-unlatch log line (no URL/name). Pure. */
    static String sp295UnlatchWhy(boolean nextFinished, boolean nextCancelled, String jobUrl, long curPlayUrlHash) {
        if (sp295StreamChanged(jobUrl, curPlayUrlHash)) return nextCancelled ? "stream-changed" : "other-stream";
        return nextCancelled ? "cancelled" : nextFinished ? "other-stream" : "incomplete";
    }

    /** SP-41l: viewer-left = job show differs from show playing now, both known (pure). */
    static boolean sp41lViewerLeft(String jobVid, String curPlayVid) {
        String j = PlayingChecks.showOf(jobVid);
        String c = PlayingChecks.showOf(curPlayVid);
        return !j.isEmpty() && !c.isEmpty() && !j.equals(c);
    }

    /** SP-41l: count a cancelled/lost playing-audio job, except viewer-left with refs<1 (pure). */
    static boolean sp41lShouldCount(boolean playingAudio, boolean delivered, boolean viewerLeft, int refsRead) {
        if (!playingAudio || delivered) return false;
        if (viewerLeft && refsRead < 1) return false;
        return true;
    }

    /** SP-41l: delivered when the end bundle carries a stored result (pure). */
    static boolean sp41lDelivered(android.os.Bundle f) {
        try {
            if (f == null) return false;
            if (f.getString("extra") != null) return true;
            return f.getBoolean("hasTextResult");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** SP-41l: release both tried latches for one episode (same calls as scrubQueuedExcept). */
    static void sp41lRelease(String vid) {
        PLAY.untried(vid);
        AUDIO.untried(vid);
        if (vid != null && sp54cStarted.startsWith(vid + "|")) sp54cStarted = ""; // SP-54c: a released (cancelled) other-copy search may start again; SP-41l's cap of 4 retries per day bounds it
    }

    /** SP-41l CFX: cancelled/lost tries get their own cap (4 retries per stream per day), separate
     * from the 2/day finished-attempt cap; keyed by stream so a clean stream starts fresh. */
    private static final int SP41L_MAX_RETRIES_PER_DAY = 4;
    private static final Map<String, Integer> SP41L_RETRIES = new ConcurrentHashMap<>();
    private static volatile String sp41lRetryDay = "";

    static boolean sp41lTakeRetry(String today, String vid, String url) {
        if (vid == null || vid.isEmpty()) return false;
        if (!today.equals(sp41lRetryDay)) { SP41L_RETRIES.clear(); sp41lRetryDay = today; }
        String k = vid + "|" + streamUrlHash(url);
        int n = SP41L_RETRIES.merge(k, 1, Integer::sum);
        return n <= SP41L_MAX_RETRIES_PER_DAY;
    }

    /** SP-41l CFX: retries already taken today for this stream (no increment; 0 past a day rollover). */
    static int sp41lRetriesToday(String today, String vid, String url) {
        if (vid == null || vid.isEmpty()) return 0;
        if (!today.equals(sp41lRetryDay)) return 0;
        Integer n = SP41L_RETRIES.get(vid + "|" + streamUrlHash(url));
        return n == null ? 0 : n;
    }

    /** SP-41l CFX: probe-derived AttemptLog key for this job's file (null when the link gives nothing). */
    static String sp41lAttemptKey(Context ctx, Pending p) {
        try {
            if (ctx != null) {
                app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared()
                        .configureStateFile(new File(storeDir(ctx), "debrid-gate.state"));
            }
            long pace = p.external ? OneAheadPlanner.PACE_EXTERNAL_BPS : OneAheadPlanner.PACE_INTERNAL_BPS;
            long[] id = probe(p.url, guard(ctx.getApplicationContext()), pace);
            if (id == null) return null;
            return OneAheadStores.key(p.videoId, id[0], id[1]);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** SP-41l: same probe+mark as the worker-died path; returns tries today (0 when unprobed). */
    static int sp41lMarkAttempt(Context ctx, Pending p, OneAheadStores.AttemptLog attempts, String today) {
        try {
            String show = p.metaId == null ? "" : p.metaId.trim();
            String key = sp41lAttemptKey(ctx, p);
            if (key == null) return 0;
            attempts.mark(key, show, today);
            return attempts.attemptsToday(key, today);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * A next-episode job for this video id is waiting for its lookup, queued, or running.
     * SP-41h5: scoped to next-type jobs only: the episode's own playing job (playingAudio or
     * playing, runningKind "playing") no longer reads as a next-job, so N's checks stop
     * skipping with reason=next-job while N's playing job runs.
     */
    static boolean nextJobFor(String videoId) {
        if (videoId == null || videoId.isEmpty()) return false;
        if (videoId.equals(runningVid) && "next".equals(runningKind)) return true;
        Pending q = PENDING.get(videoId);
        if (q != null) {
            synchronized (q) {
                // NEXT-1: an entry whose lookup failed and that could not take it as "nothing known" (no context, setting
                // off) has no job coming: it never stands for one
                if (!q.started && !q.playingAudio && !q.playing && !(q.lookupFailed && !q.lookupDone)
                        && halfJoinLive(q, System.currentTimeMillis())) return true;
            }
        }
        try {
            if (worker instanceof java.util.concurrent.ThreadPoolExecutor) {
                for (Runnable r : new java.util.ArrayList<>(((java.util.concurrent.ThreadPoolExecutor) worker).getQueue())) {
                    if (r instanceof JobTask) {
                        Pending j = ((JobTask) r).job;
                        if (j != null && videoId.equals(j.videoId) && !j.playingAudio && !j.playing) return true;
                    }
                }
            }
        } catch (Throwable ignored) { /* queue peek is best-effort */ }
        return false;
    }

    private static String sp324Logged = "";

    /**
     * SP-324: a not-started entry stands for a coming next-episode job only while its preparation can still
     * finish: not once the preparation ended without a file, and not after {@link #HALF_JOIN_MAX_MS}. Before,
     * a preparation that found nothing left the entry half-joined for the whole app run, and the episode, once
     * played, was refused its own audio search and credits text scan with reason=next-job (TV 12-18, Tokyo
     * Revengers S4E11: no credits skip). Caller holds q's lock.
     */
    static boolean halfJoinLive(Pending q, long nowMs) {
        String why = q.prepEnded ? "prep-ended" : nowMs - q.bornMs >= HALF_JOIN_MAX_MS ? "stale" : "";
        if (why.isEmpty()) return true;
        if (!(q.videoId + why).equals(sp324Logged)) {
            sp324Logged = q.videoId + why;
            try { Log.i(TAG, "sp324 half-join stands for no job vid=" + q.videoId + " why=" + why
                    + " age_s=" + Math.max(0L, nowMs - q.bornMs) / 1000L); } catch (Throwable ignored) { }
        }
        return false;
    }

    /**
     * SP-324: NextPrep's preparation of videoId ended (any outcome). Without a prepared file the entry is
     * marked so it no longer stands for a next-episode job; a later prepared file clears the mark
     * (onPrepared). Made here when the lookup has not reported yet, so its later half-join is marked too.
     * Never throws.
     */
    public static void onPrepareEnded(String videoId) {
        try {
            if (videoId == null || videoId.isEmpty()) return;
            Pending q = pending(videoId);
            synchronized (q) { if (!q.preparedDone && !q.started) q.prepEnded = true; }
        } catch (Throwable ignored) { }
    }

    /**
     * CR-18: true while a :oneahead job for this vid holds the worker (running or queued).
     * Never consults PENDING/nextJobFor: an orphaned half-joined PENDING entry stays
     * !started forever and would otherwise pin workerActive true forever.
     */
    public static boolean isPlayingWorkerActive(String vid) {
        try {
            if (vid == null || vid.isEmpty()) return false;
            if (vid.equals(runningVid)) return true;
            if (worker instanceof java.util.concurrent.ThreadPoolExecutor) {
                for (Runnable r : new java.util.ArrayList<>(((java.util.concurrent.ThreadPoolExecutor) worker).getQueue())) {
                    if (r instanceof JobTask && vid.equals(((JobTask) r).job.videoId)) return true;
                }
            }
        } catch (Throwable ignored) { }
        return false;
    }

    /**
     * SP-63 stop-not-yield, app side: video ids of queued (not yet running) next-episode
     * jobs (never the playing episode's own playing/playingAudio jobs). Best-effort.
     */
    static java.util.List<String> queuedNextVids() {
        java.util.List<String> out = new java.util.ArrayList<>();
        try {
            if (worker instanceof java.util.concurrent.ThreadPoolExecutor) {
                for (Runnable r : new java.util.ArrayList<>(((java.util.concurrent.ThreadPoolExecutor) worker).getQueue())) {
                    if (!(r instanceof JobTask)) continue;
                    Pending j = ((JobTask) r).job;
                    if (j == null || j.videoId == null || j.videoId.isEmpty() || j.playing || j.playingAudio) continue;
                    out.add(j.videoId);
                }
            }
        } catch (Throwable ignored) { /* queue peek is best-effort */ }
        return out;
    }

    /**
     * SP-63 stop-not-yield: true when a queued next-episode job belongs to the target's
     * show (same show key, different episode; unknown shows never match). The no-arg form
     * reads the worker-side state-tick copy; the two-arg form is the pure rule. Fail closed.
     */
    static boolean sp63NextQueued(String targetVideoId) {
        return sp63NextQueued(targetVideoId, workerNextQueue);
    }

    static boolean sp63NextQueued(String targetVideoId, java.util.List<String> queuedVids) {
        try {
            String show = PlayingChecks.showOf(targetVideoId);
            if (show.isEmpty() || queuedVids == null) return false;
            for (String v : queuedVids) {
                if (v == null || v.isEmpty() || v.equals(targetVideoId)) continue;
                if (show.equals(PlayingChecks.showOf(v))) return true;
            }
        } catch (Throwable ignored) { /* fail closed */ }
        return false;
    }

    /** Self-test only: replaces the worker-side queued-next copy. */
    static void sp63SetNextQueueForTest(java.util.List<String> queuedVids) {
        workerNextQueue = queuedVids == null ? java.util.Collections.<String>emptyList()
                : java.util.Collections.unmodifiableList(new java.util.ArrayList<>(queuedVids));
    }

    /** The single trigger thread runs, or has queued, a job (any video). */
    static boolean workerBusy() {
        String r = runningVid;
        if (r != null && !r.isEmpty()) return true;
        try {
            return worker instanceof java.util.concurrent.ThreadPoolExecutor
                    && !((java.util.concurrent.ThreadPoolExecutor) worker).getQueue().isEmpty();
        } catch (Throwable ignored) { return false; }
    }

    /** App process, trigger thread: the playing episode's job. No lookups, no donors: the worker does the text scan. */
    private static void runPlaying(Context ctx, Pending p) {
        runningVid = p.videoId == null ? "" : p.videoId;
        try {
            OneAheadAndroid.lowerPriority();
            OneAheadStores.AttemptLog attempts = attemptLog(ctx);
            runInWorker(ctx, p, attempts, java.time.LocalDate.now().toString(), new int[]{0, 0});
        } catch (Throwable t) {
            Log.w(TAG, "playing-job failed " + OneAheadGate.safeReason(t) + " vid=" + p.videoId);
        } finally {
            // SP-41l CFX: release only a cancelled/lost text job with retry budget left (never on refusals).
            // SP-54b: a superseded job never reaches here with the flag set (every take skips its count).
            if (p.sp41lAllowRetry) sp41lRelease(p.videoId);
            // SP-202 (review): the deferred scan had its run: the marker goes, unless a retry of this job is pending.
            if (p.sp202TextAuto && !p.crashRetry && !p.sp41lAllowRetry
                    && sp202AutoMatches(sp202AutoTextKey, p.videoId, p.url)) sp202AutoTextKey = "";
            if (runningVid != null && runningVid.equals(p.videoId)) runningVid = "";
        }
    }

    /** Drops queued (not yet running) jobs whose show is not playing now; they are superseded. */
    private static void dropQueuedOldShows() {
        try {
            if (!(worker instanceof java.util.concurrent.ThreadPoolExecutor)) return;
            java.util.concurrent.ThreadPoolExecutor tp = (java.util.concurrent.ThreadPoolExecutor) worker;
            String play = playingShow == null ? "" : playingShow;
            if (play.isEmpty()) return;
            java.util.List<Runnable> queued = new java.util.ArrayList<>(tp.getQueue());
            for (Runnable r : queued) {
                if (!(r instanceof JobTask)) continue;
                Pending q = ((JobTask) r).job;
                if (q == null || q.videoId == null) continue;
                if (runningVid != null && runningVid.equals(q.videoId)) continue;
                String qs = app.tikkamasalla.stremio.introskip.TrackMemory.showKey(q.videoId);
                if (qs.equals(play)) continue;
                if (tp.remove(r)) {
                    STARTED.remove(q.videoId);
                    synchronized (q) { q.started = false; }
                    Log.i(TAG, "dropped vid=" + q.videoId + " why=superseded");
                }
            }
        } catch (Throwable ignored) {
            // Dropping is best-effort.
        }
    }

    /**
     * Drops queued (not yet running) jobs for every video but the playing episode's, so the
     * playing job never waits behind a stale queue. Returns the dropped video ids. Never
     * touches the running job: it yields through the preempt path. A dropped episode's
     * latches are released, so revisiting it admits a fresh job.
     */
    private static List<String> scrubQueuedExcept(String keepVid) {
        List<String> dropped = new ArrayList<>();
        try {
            if (!(worker instanceof java.util.concurrent.ThreadPoolExecutor)) return dropped;
            java.util.concurrent.ThreadPoolExecutor tp = (java.util.concurrent.ThreadPoolExecutor) worker;
            for (Runnable r : new java.util.ArrayList<>(tp.getQueue())) {
                if (!(r instanceof JobTask)) continue;
                Pending q = ((JobTask) r).job;
                if (q == null || q.videoId == null || q.videoId.equals(keepVid)) continue;
                if (tp.remove(r)) {
                    dropped.add(q.videoId);
                    STARTED.remove(q.videoId);
                    synchronized (q) { q.started = false; }
                    PLAY.untried(q.videoId);
                    AUDIO.untried(q.videoId);
                }
            }
            for (String d : dropped) Log.i(TAG, "dropped vid=" + d + " why=superseded");
        } catch (Throwable ignored) {
            // Dropping is best-effort.
        }
        return dropped;
    }

    /**
     * Queues the preempted episode again behind the playing episode's job, only when it is
     * still useful: the next episode in order (the normal next-episode preparation, now
     * running after the playing job), or nothing stored for it and the queue otherwise
     * empty. At most one job is requeued, never ahead of the playing episode's job. What
     * the cancelled run already computed stays in the stores: features and results are only
     * ever added, never cleared, and a cancelled run marks no attempt.
     */
    private static void requeuePreempted(Context ctx, String yVid, String xVid, List<String> droppedVids) {
        try {
            if (yVid == null || yVid.isEmpty() || yVid.equals(xVid)) return;
            boolean stored = storedIntroBlocks(ctx, yVid);
            boolean queueOtherwiseEmpty = true;
            if (droppedVids != null) for (String d : droppedVids) {
                if (d != null && !d.equals(yVid)) { queueOtherwiseEmpty = false; break; }
            }
            if (!PlayingChecks.requeueAfterPreempt(yVid, xVid, stored, queueOtherwiseEmpty)) {
                // Not requeued, so not stranded either: revisiting it admits a fresh job.
                PLAY.untried(yVid);
                AUDIO.untried(yVid);
                Log.i(TAG, "norequeue vid=" + yVid + " why=" + (stored ? "stored" : "queue-busy"));
                return;
            }
            Pending q = PENDING.get(yVid);
            boolean complete = false;
            if (q != null) synchronized (q) { complete = q.preparedDone && q.lookupDone; }
            if (!complete) {
                PLAY.untried(yVid);
                AUDIO.untried(yVid);
                Log.i(TAG, "norequeue vid=" + yVid + " why=no-prep");
                return;
            }
            synchronized (q) { q.started = false; }
            STARTED.remove(yVid);
            ensureWorker();
            worker.execute(new JobTask(q, ctx.getApplicationContext()));
            Log.i(TAG, "requeued vid=" + yVid + " behind=" + xVid);
        } catch (Throwable t) { Log.w(TAG, "requeue " + OneAheadGate.safeReason(t)); }
    }

    // Verified hand-off for the external player launch (memory only, no IO): one object, so it is never half new.
    private static final class Verified {
        final String vid, extra;
        final long urlHash;
        Verified(String vid, String extra, long urlHash) { this.vid = vid; this.extra = extra; this.urlHash = urlHash; }
    }
    private static volatile Verified verified;

    /**
     * The launch extra for this episode and link, or null when nothing is known for it or the setting is off.
     * VIMU-1: the stored result first, when the player's open probe named this link's file (a replayed episode, a
     * search that ended before the launch); else the result a job of this process verified for the link; else the
     * theme match alone. {@code durSec} is the launched file's length: the result store keeps none.
     */
    public static String handoffFor(Context ctx, String videoId, String url, double durSec) {
        try {
            if (videoId == null || url == null || !settingOn(ctx)) return null;
            long[] id = playingIdentity(videoId, url);
            String stored = storedHandoff(ctx, videoId, url, id, durSec);
            Verified v = verified;
            boolean job = v != null && v.vid.equals(videoId) && OneAheadStores.urlHash(url) == v.urlHash;
            // a text result alone says nothing about the opening: what the job verified for this link stands
            if (job && (id == null || resultsFor(ctx, videoId, id[0], id[1]) == null)) return v.extra;
            return "none".equals(OneAheadShow.rangesOf(stored)) ? null : stored; // searched, none: nothing to take back yet
        } catch (Throwable t) { return null; }
    }

    /**
     * VIMU-1: what the box holds for this file as a hand-off text (without a range when it searched and found none), or
     * null when it holds nothing: the stored results of exactly this file ({@code id} = size and head hash, null = not probed) and the theme ranges this
     * process verified for it. Reads files.
     */
    public static String storedHandoff(Context ctx, String videoId, String url, long[] id, double durSec) {
        try {
            boolean audio = oneAheadOn(ctx) || borrowOn(ctx); // the internal player's own condition for these ranges
            String path = android.net.Uri.parse(url).getPath();
            List<OneAheadShow.Seg> held = oneAheadOn(ctx) ? ThemeLiveStage.held(videoId, durSec, path) : null;
            return externalHandoff(id, durSec, id != null && audio ? resultsFor(ctx, videoId, id[0], id[1]) : null,
                    id != null && creditsTextOn(ctx) ? textResultsFor(ctx, videoId, id[0], id[1]) : null,
                    held, ThemeLiveStage.wholeOf(videoId, durSec, path, held));
        } catch (Throwable t) { return null; }
    }

    /**
     * What an external player gets, by the internal player's own decisions (VIMU-2): which stored ranges it acts on is
     * {@link OneAheadShow#fromResult} (IntroSkipBridge.maybeFetchOneAhead builds its list from the same call), provisional
     * ones included; a theme range only for a type the stored result does not have; credits as {@link #playerCredits}
     * says. Null when nothing is known, no range when the box looked and holds none. Pure.
     */
    static String externalHandoff(long[] id, double durSec, OneAheadResult r,
                                  app.tikkamasalla.stremio.creditstext.CreditsTextStore.TextResult tr,
                                  List<OneAheadShow.Seg> themes) {
        return externalHandoff(id, durSec, r, tr, themes, null);
    }

    /** SP-355: ... and the opening {@code song} verified whole stands for the worker's one, by the internal player's rules (ThemeRank). */
    static String externalHandoff(long[] id, double durSec, OneAheadResult r,
                                  app.tikkamasalla.stremio.creditstext.CreditsTextStore.TextResult tr,
                                  List<OneAheadShow.Seg> themes, double[] song) {
        double dur = r != null && r.fileDurationSec > 0 ? r.fileDurationSec : durSec;
        boolean themed = themes != null && !themes.isEmpty();
        if (!(dur > 0) || r == null && tr == null && !themed) return null;
        List<OneAheadShow.Seg> segs = OneAheadShow.fromResult(r);
        segs.removeIf(s -> "OP".equals(s.label) && ThemeRank.songStandsFor(song, s.source, s.start, s.end)); // SP-355
        java.util.Set<String> have = new java.util.HashSet<>();
        for (OneAheadShow.Seg s : segs) have.add(s.label);
        if (themed) for (OneAheadShow.Seg s : themes) if (!have.contains(s.label)) segs.add(s);
        segs = playerCredits(segs, tr, dur);
        if (r == null && segs.isEmpty()) return null; // only a finished audio search takes a range back
        // Vimu never reads size and hash (it checks the length), the text only needs them not to be 0.
        return OneAheadShow.encode(id == null ? 1L : id[0], id == null ? 1L : id[1], dur, segs);
    }

    /**
     * VIMU-2: the credits read from the picture against the ranges held, as IntroSkipBridge.applyCreditsText and
     * textShiftedTheme decide it when no database or chapter stands: alone they are a range of their own, skipped by
     * itself only when the picture check found a roll and no story after it; a theme range moves later to the roll; a
     * detector range takes a start that may skip. Pure.
     */
    static List<OneAheadShow.Seg> playerCredits(List<OneAheadShow.Seg> in,
            app.tikkamasalla.stremio.creditstext.CreditsTextStore.TextResult tr, double dur) {
        List<OneAheadShow.Seg> segs = new ArrayList<>();
        OneAheadShow.Seg held = null;
        for (OneAheadShow.Seg s : in) {
            boolean credits = "credits".equals(s.label);
            if (credits && !OneAheadShow.sane(s, dur)) continue; // never shown, and it must not keep the text's range out
            segs.add(s);
            if (credits && held == null) held = s;
        }
        if (tr == null || !tr.found) return segs;
        boolean auto = tr.autoOk() || tr.rollAuto();
        if (held == null) {
            OneAheadGate.TextCredits act = TextMerge.textCredits(false, 0, 0, tr.startSec, tr.endSec, auto, dur);
            if (act.kind == OneAheadGate.TextCredits.ADD) segs.add(new OneAheadShow.Seg("credits", act.start, act.end,
                    OneAheadResult.TEXT, 0, false, false, auto && !(act.end > tr.endSec && TextMerge.endDropped(act.start, tr.endSec, dur))));
        } else if (OneAheadResult.THEME.equals(held.source)) {
            double to = TextMerge.themeStart(held.start, held.end, tr.startSec, tr.rollStartSec, auto);
            if (to > held.start) segs.set(segs.indexOf(held), new OneAheadShow.Seg("credits", to, held.end, held.source));
        } else if (auto) {
            return handoffWithText(segs, tr, dur).segs;
        }
        return segs;
    }

    /** VIMU-1: {size, head hash} the open probe found for this episode and link, or null. */
    public static long[] playingIdentity(String videoId, String url) {
        Sp54cId p = sp54cPlay;
        return p == null || !p.vid.equals(videoId) || p.urlHash != streamUrlHash(url) ? null : new long[] { p.size, p.hash };
    }

    /**
     * VIMU-1: a poll may still start something for the playing episode: its own search, or (VIMU-2) the credits text scan
     * as its own job. Never while a job for it runs: the poll names the link, and a job on another link would be cancelled.
     */
    public static boolean playingWorkDue(Context ctx, String videoId) {
        return !isPlayingWorkerActive(videoId)
                && (!AUDIO.latched(videoId) || !PLAY.latched(videoId) && !hasTextResultFile(ctx, videoId));
    }

    /** VIMU-1: a stored credits-text result exists for this video id. */
    public static boolean hasTextResultFile(Context ctx, String videoId) {
        try {
            return videoId != null && textResults(ctx).has(videoId);
        } catch (Throwable t) { return false; }
    }

    // A result that arrives while its episode already plays: sessions look at this once per poll.
    private static volatile String doneVid;
    private static volatile long doneSeq;

    public static long doneSeq() { return doneSeq; }
    public static String doneVid() { return doneVid; }
    /** OP-26: current playing video id for log-only subtitle cue correlation. */
    public static String currentPlayVid() { return playVid; }

    /** Worker-synced player session start in ms (0 = unknown); the text scan's 15 s rule reads it. */
    static long sessionStartMs() { return sessionStartMs; }

    /** A result file exists for this video id. No network; the only reason to read the playing link at all. */
    public static boolean hasResultFile(Context ctx, String videoId) {
        try {
            // A finished text scan alone (audio detector off or failed) also counts: it carries the credits start.
            return videoId != null && (settingOn(ctx) && results(ctx).has(videoId)
                    || creditsTextOn(ctx) && textResults(ctx).has(videoId));
        } catch (Throwable t) { return false; }
    }

    /** A stored audio result file exists for this video id (the worker re-checks the exact file). */
    public static boolean hasAudioResultFile(Context ctx, String videoId) {
        try {
            return videoId != null && settingOn(ctx) && results(ctx).has(videoId)
                    && !"song-only".equals(results(ctx).peekStoredKind(videoId)); // SP-354
        } catch (Throwable t) { return false; }
    }

    /** SP-60 stored kind without identity check ("none"/"no-intro"/"unreadable"/"intro"); testable, never throws. */
    static String sp60Kind(File storeDir, String videoId) {
        try {
            if (storeDir == null || videoId == null || videoId.isEmpty()) return "none";
            return new OneAheadStores.ResultStore(new File(storeDir, "results")).peekStoredKind(videoId);
        } catch (Throwable t) { return "none"; }
    }

    // SP-54c: a stored result binds to ONE copy (size + head hash). The player's probe at open (IntroSkipBridge
    // maybeFetchOneAhead) hands over the playing copy's identity; with it the playing-audio gate tells a result for
    // this copy (skip, as before) from one for another copy (search this copy, once per episode and link).
    private static final class Sp54cId {
        final String vid; final long urlHash, size, hash;
        Sp54cId(String v, long u, long s, long h) { vid = v; urlHash = u; size = s; hash = h; }
    }
    private static volatile Sp54cId sp54cPlay;
    private static volatile String sp54cStarted = "";

    /** Bridge, after its open probe: the playing file's size and head hash for this episode and link. */
    public static void notePlayingIdentity(String videoId, String url, long size, long hash) {
        if (videoId != null && !videoId.isEmpty() && size > 0L && hash != 0L)
            sp54cPlay = new Sp54cId(videoId, streamUrlHash(url), size, hash);
    }

    /** SP-354: one small head read of a playing link outside an Android context (the theme stage); null on failure. */
    public static long[] probeIdentity(File storeDir, String url) {
        try {
            if (storeDir == null || url == null || url.isEmpty()) return null;
            app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared()
                    .configureStateFile(new File(storeDir, "debrid-gate.state"));
            return probe(url, PlaybackGuard.NONE, OneAheadPlanner.PACE_INTERNAL_BPS);
        } catch (Throwable t) { return null; }
    }

    /** The stored audio result's file identity {size, head hash} from its header; null when none or unreadable. */
    static long[] storedIdentity(File storeDir, String videoId) {
        if (storeDir == null || videoId == null || videoId.isEmpty()) return null;
        File f = new File(new File(storeDir, "results"), OneAheadStores.key(videoId, 0, 0) + ".oars");
        if (!f.isFile()) return null;
        try (java.io.DataInputStream d = new java.io.DataInputStream(new java.io.FileInputStream(f))) {
            if (d.readInt() != 0x4F415253) return null; // ResultStore MAGIC
            int ver = d.readUnsignedShort();
            if (ver < 2 || ver > 4) return null;
            d.readInt(); // detector version: not part of the file identity
            return new long[] { d.readLong(), d.readLong() };
        } catch (Throwable t) { return null; }
    }

    /** "same" / "other": the stored result's file against the player's probe of this episode and link; "unknown" before it. */
    static String sp54cStoredFile(File storeDir, String videoId, String url) {
        Sp54cId p = sp54cPlay;
        if (p == null || !p.vid.equals(videoId) || p.urlHash != streamUrlHash(url)) return "unknown";
        long[] s = storedIdentity(storeDir, videoId);
        if (s == null) return "unknown";
        return s[0] == p.size && s[1] == p.hash ? "same" : "other";
    }

    /** The stored result is for another copy and this episode and link had no other-copy start yet. */
    static boolean sp54cSearchOther(String file, String videoId, String url) {
        return "other".equals(file) && !(videoId + "|" + streamUrlHash(url)).equals(sp54cStarted);
    }

    static void sp54cMarkStarted(String videoId, String url) { sp54cStarted = videoId + "|" + streamUrlHash(url); }

    /** "bytes/first 8 hex digits of the head hash" for a log line. */
    public static String sp54cIdTag(long size, long hash) {
        String h = Long.toHexString(hash);
        return size + "/" + (h.length() > 8 ? h.substring(0, 8) : h);
    }

    /** The stored audio result's identity for a log line, or "none". Never throws. */
    public static String sp54cStoredTag(Context ctx, String videoId) {
        try {
            long[] s = ctx == null ? null : storedIdentity(storeDir(ctx), videoId);
            return s == null ? "none" : sp54cIdTag(s[0], s[1]);
        } catch (Throwable t) { return "none"; }
    }

    /** SP-60: one fresh search per (episode, build); AttemptLog owns the lock (fail closed). */
    static boolean sp60Tried(File storeDir, String build, String vid) {
        try {
            return OneAheadStores.AttemptLog.sp60Tried(storeDir, build, vid);
        } catch (Throwable t) { return true; }
    }

    /** SP-60: consume this build's one fresh search for an episode. Never throws. */
    static void sp60Mark(File storeDir, String build, String vid) {
        try {
            OneAheadStores.AttemptLog.sp60Mark(storeDir, build, vid);
        } catch (Throwable ignored) { /* marker is best-effort */ }
    }

    /** SP-256: AttemptLog note (same per-build file) for an episode whose next-episode job found no opening. */
    static final String SP256_NEXT_EMPTY = "#next-empty";

    /**
     * SP-256: after a job ends. A finished, uncancelled intro search (not the mark-only text scan, not an
     * SP-91 retry) spends this build's one search for the episode only when it found an opening (the store
     * now holds one) or it was the playing episode's own search; a next-episode job that found nothing
     * leaves a note instead, so the episode on screen keeps its own search. Never throws.
     */
    static void sp60AfterJob(File storeDir, String build, String vid, boolean playing, boolean playingAudio,
                             boolean cancelled, boolean sp91Retry) {
        if (playing || cancelled || sp91Retry || vid == null || vid.isEmpty()) return;
        if (playingAudio || "intro".equals(sp60Kind(storeDir, vid))) sp60Mark(storeDir, build, vid);
        else sp60Mark(storeDir, build, vid + SP256_NEXT_EMPTY);
    }

    /** SP-256: the stored empty result is this build's next-episode job's, and the episode's own search is still open. */
    static boolean sp256NextFoundNothing(File storeDir, String build, String vid, String kind) {
        return ("no-intro".equals(kind) || "unreadable".equals(kind)) && vid != null && !vid.isEmpty()
                && !sp60Tried(storeDir, build, vid) && sp60Tried(storeDir, build, vid + SP256_NEXT_EMPTY);
    }

    /**
     * SP-60: true only when the playing intro search is blocked by stored state: a peeked
     * intro/OP segment (identity/version stay worker-side), or a no-intro/unreadable file
     * whose one fresh search this build is used. False for no file and for a
     * no-intro/unreadable file on its first search this build.
     */
    static boolean storedIntroBlocks(Context ctx, String videoId) {
        try {
            if (videoId == null || videoId.isEmpty()) return false;
            File dir = storeDir(ctx);
            String build = app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard.buildId(ctx);
            return storedIntroBlocks(dir, build, videoId);
        } catch (Throwable t) { return false; }
    }

    /** SP-60 file-based core (testable, no Android): same rule as above. */
    static boolean storedIntroBlocks(File storeDir, String build, String videoId) {
        try {
            String kind = sp60Kind(storeDir, videoId);
            if ("intro".equals(kind)) return true;
            if (!"no-intro".equals(kind) && !"unreadable".equals(kind)) return false;
            return sp60Tried(storeDir, build, videoId);
        } catch (Throwable t) { return false; }
    }

    /**
     * The playing episode's audio is settled: a stored result stands, its playing job
     * delivered one, or its heads-first phase already ended (SP-41h5: intro or not, so a
     * first-time show still settles within ~2 min). The bridge starts the next episode's
     * job at once then; a refused playing job (nothing stored, nothing delivered, heads
     * still running before 120 s) leaves the 85 percent rule as fallback.
     */
    public static boolean playingAudioSettled(Context ctx, String videoId) {
        try {
            return PlayingChecks.nextDue(hasAudioResultFile(ctx, videoId),
                    videoId != null && videoId.equals(doneVid))
                    || (videoId != null && videoId.equals(headsDoneVid));
        } catch (Throwable t) { return false; }
    }

    /** File identity (size, head hash) of a playing link; one small head read. Null on failure. */
    public static long[] probeIdentity(Context ctx, String url) {
        try {
            if (ctx == null || url == null || !settingOn(ctx)) return null;
            app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared()
                    .configureStateFile(new File(storeDir(ctx), "debrid-gate.state"));
            return probe(url, guard(ctx.getApplicationContext()), OneAheadPlanner.PACE_INTERNAL_BPS);
        } catch (Throwable t) { return null; }
    }

    /** Read-only result lookup for the skip wiring: the result for this exact file, or null. */
    public static OneAheadResult resultsFor(Context ctx, String videoId, long fileSize, long headHash) {
        try {
            if (ctx == null || videoId == null || !settingOn(ctx)) return null;
            return results(ctx).load(videoId, fileSize, headHash);
        } catch (Throwable t) { return null; }
    }

    /** Read-only text result lookup: the text scan for this exact file, or null. */
    public static app.tikkamasalla.stremio.creditstext.CreditsTextStore.TextResult textResultsFor(
            Context ctx, String videoId, long fileSize, long headHash) {
        try {
            if (ctx == null || videoId == null || !settingOn(ctx)) return null;
            return textResults(ctx).load(videoId, fileSize, headHash);
        } catch (Throwable t) { return null; }
    }

    private static OneAheadStores.ResultStore results(Context ctx) {
        OneAheadStores.ResultStore s = sharedResults;
        if (s == null) {
            s = new OneAheadStores.ResultStore(new File(storeDir(ctx), "results"));
            sharedResults = s;
        }
        return s;
    }

    private static volatile app.tikkamasalla.stremio.creditstext.CreditsTextStore.Store sharedTextResults;

    private static app.tikkamasalla.stremio.creditstext.CreditsTextStore.Store textResults(Context ctx) {
        app.tikkamasalla.stremio.creditstext.CreditsTextStore.Store s = sharedTextResults;
        if (s == null) {
            s = new app.tikkamasalla.stremio.creditstext.CreditsTextStore.Store(storeDir(ctx));
            sharedTextResults = s;
        }
        return s;
    }

    private static File storeDir(Context ctx) {
        return new File(ctx.getApplicationContext().getFilesDir(), "oneahead");
    }

    /** Build id already compared against the attempts log in this process ("" = not yet). */
    private static volatile String attemptsBuildSeen = "";

    /** The attempts log; cleared once when a newly installed build is seen (see AttemptLog.resetOnNewBuild). */
    private static OneAheadStores.AttemptLog attemptLog(Context ctx) {
        File dir = storeDir(ctx);
        String build = app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard.buildId(ctx);
        if (!build.isEmpty() && !build.equals(attemptsBuildSeen)) {
            attemptsBuildSeen = build;
            if (OneAheadStores.AttemptLog.resetOnNewBuild(dir, build)) {
                try { android.util.Log.i("OneAhead", "attempts reset: new build"); } catch (Throwable ignored) { }
            }
        }
        return new OneAheadStores.AttemptLog(dir);
    }

    private static final class Cand {
        final OneAheadGate.Candidate gate;
        final String url;
        final boolean cachedFeat;
        final long fSize, fHash;
        /** The small-copy choice behind {@link #url} (its fallbacks and whether the duration check applies), null for any other candidate. */
        OneAheadSmallRef.Pick small;
        /** The stream-list rows this candidate's copy was picked from (null when none were asked):
         * SP-87 reads them again instead of asking the addons a second time. */
        List<String[]> rows;
        Cand(OneAheadGate.Candidate g, String url, boolean cachedFeat, long fSize, long fHash) {
            this.gate = g; this.url = url; this.cachedFeat = cachedFeat; this.fSize = fSize; this.fHash = fHash;
        }
    }

    /** App process, trigger thread: the checks that need the app's own state, then the worker. */
    private static void run(Context ctx, Pending p) {
        long runT0 = System.currentTimeMillis();
        p.sp295NextFinished = false; p.sp295NextCancelled = false;
        runningVid = p.videoId == null ? "" : p.videoId;
        // SP-54b: the replacement job starts clear of any self preempt (the stream-hash guard
        // already cancelled the old job); a superseded old job never clears it.
        if (!p.superseded && preemptVid != null && preemptVid.equals(p.videoId)) preemptVid = "";
        try {
            OneAheadAndroid.lowerPriority();
            OneAheadStores.AttemptLog attempts = attemptLog(ctx);
            String today = java.time.LocalDate.now().toString();

            // Cheap refusals first: no meta fetch, no probe, no stream query.
            String testMode = testMode(ctx);
            boolean chaptersStand = OneAheadGate.testRefusalStands(testMode, TestSources.CHAPTER), ownStands = OneAheadGate.testRefusalStands(testMode, TestSources.DATABASE);
            boolean trustedStands = chaptersStand && ownStands && OneAheadGate.testRefusalStands(testMode, TestSources.BORROWED);
            boolean overrideLogged = false;
            String early = OneAheadGate.decideTarget(settingOn(ctx), "series".equals(p.type),
                    p.url, p.cached, p.trustedIntro, p.trustedCredits, false);
            if (early != null) {
                if ("already-known".equals(early) && !trustedStands) {
                    Log.i(TAG, "refuse chapters overridden test-mode=" + testMode + " vid=" + p.videoId);
                    overrideLogged = true;
                } else {
                    if ("already-known".equals(early)) p.sp295NextFinished = true;
                    Log.i(TAG, "refuse " + early + " vid=" + p.videoId);
                    PlaybackDiary.ev(ctx, "oneahead.refuse", "vid", p.videoId, "why", early);
                    playingAudioNone(p, runT0);
                    return;
                }
            }

            // No per-episode attempt check here: one file gets its own tries, so the
            // worker probes the file identity and the runner refuses a finished file
            // or one already tried twice today.

            // Known without any media read: chapters win at playback, Own times
            // already cover the missing types. Either stops the whole fetch.
            // Duration-dependent checks need a known duration; without it they are skipped here
            // and in addDonors (the worker prices the target once probed).
            boolean skipOverridden = p.playingAudio && p.fast && p.storedTheme;
            boolean hitChapters = !p.sp70Retry && (chaptersStand || !skipOverridden) && p.curDurSec > 0
                    && OneAheadGate.containerOf(p.fileName) == OneAheadPlanner.Container.MKV
                    && (app.tikkamasalla.stremio.introskip.IntroSkipBridge.chaptersCoverBoth(p.url, p.curDurSec)
                    || ((p.hasIntro || p.hasCredits)
                        && app.tikkamasalla.stremio.introskip.IntroSkipBridge.chaptersCover(p.url, p.curDurSec, !p.hasIntro, !p.hasCredits)));
            if (p.curDurSec > 0 && chaptersStand) {
                synchronized (p) { p.chaptersChecked = true; }
            }
            if (hitChapters) {
                if (!chaptersStand) {
                    if (!overrideLogged) Log.i(TAG, "refuse chapters overridden test-mode=" + testMode + " vid=" + p.videoId);
                    overrideLogged = true;
                } else {
                    p.sp295NextFinished = true;
                    Log.i(TAG, "refuse chapters vid=" + p.videoId);
                    PlaybackDiary.ev(ctx, "oneahead.refuse", "vid", p.videoId, "why", "chapters");
                    playingAudioNone(p, runT0);
                    return;
                }
            }
            int[] se = StreamRanker.requestOf(p.videoId);
            if ((ownStands || !skipOverridden) && se[1] > 0 && p.curDurSec > 0 && app.tikkamasalla.stremio.introskip.IntroSkipBridge.ownTimesCover(
                    p.metaId, se[0], se[1], (long) (p.curDurSec * 1000.0), !p.hasIntro, !p.hasCredits)) {
                if (!ownStands) {
                    if (!overrideLogged) Log.i(TAG, "refuse own-times overridden test-mode=" + testMode + " vid=" + p.videoId);
                    overrideLogged = true;
                } else {
                    p.sp295NextFinished = true;
                    Log.i(TAG, "refuse own-times vid=" + p.videoId);
                    PlaybackDiary.ev(ctx, "oneahead.refuse", "vid", p.videoId, "why", "own-times");
                    playingAudioNone(p, runT0);
                    return;
                }
            }
            if (se[1] > 0 && p.curDurSec > 0 && ownStands) {
                synchronized (p) { p.ownTimesChecked = true; }
            }

            // A same-quality file with its own chapters beats audio detection: swap the
            // prepared winner in the background; its chapters then stop this run.
            // No swap to a chaptered file while the test switch makes the player ignore chapters.
            // Never swap the live playing URL (playingAudio): the file on screen stays.
            if ((!p.hasIntro || !p.hasCredits) && chaptersStand && !p.playingAudio && !p.sp70Retry) {
                String[] swap = NextPrep.chapterSwap(ctx, p.videoId, !p.hasIntro, !p.hasCredits, p.curDurSec);
                if (swap != null && NextPrep.isPreparedStream(p.videoId, swap[0])) {
                    if (!chaptersStand) {
                        if (!overrideLogged) Log.i(TAG, "refuse chapters overridden test-mode=" + testMode + " vid=" + p.videoId);
                        overrideLogged = true;
                    } else {
                        long newSize = 0;
                        try { newSize = Long.parseLong(swap[2]); } catch (RuntimeException ignored) { /* unknown size */ }
                        synchronized (p) { p.url = swap[0]; p.fileName = swap[1]; p.cached = true; p.sizeBytes = newSize; }
                        p.sp295NextFinished = true;
                        Log.i(TAG, "refuse chapters vid=" + p.videoId);
                        PlaybackDiary.ev(ctx, "oneahead.refuse", "vid", p.videoId, "why", "chapters");
                        playingAudioNone(p, runT0);
                        return;
                    }
                }
            }

            synchronized (p) {
                p.remAudioLang = rememberedAudio(ctx, p);
                p.detAudioLang = detectorAudio(ctx, p);
                p.profileAudioLang = profileAudio(ctx);
                OneAheadStores.PlayedLangStore.Entry heard = playedAudio(ctx, p);
                p.playedAudioLang = heard.lang;
                p.playedAudioChannels = heard.channels;
            }
            runInWorker(ctx, p, attempts, today, se);
        } catch (Throwable t) {
            // Fail soft: no times, one log line, never a crash into playback.
            Log.w(TAG, "failed " + OneAheadGate.safeReason(t) + " vid=" + p.videoId);
            playingAudioNone(p, runT0);
        } finally {
            // This job served as the playing episode's audio job when they are the same:
            // a markerless end must not queue a second, identical playing job behind it.
            // A text-scan crash retry is the text-only PLAY job, never a second AUDIO
            // job, so AUDIO stays latched even then.
            boolean sp295WasLatched = p.videoId != null && AUDIO.latched(p.videoId);
            if (p.videoId != null && p.videoId.equals(playVid)) AUDIO.markTried(p.videoId);
            if (!sp295WasLatched && sp295ShouldUnlatchNext(p.playing, p.playingAudio, p.superseded,
                    p.sp295NextFinished, p.url, playUrlHash) && p.videoId != null && !p.videoId.isEmpty()) {
                boolean sp295DidUnlatch = AUDIO.latched(p.videoId);
                AUDIO.untried(p.videoId);
                if (sp295DidUnlatch) Log.i(TAG, "sp295 next-unlatch vid=" + p.videoId
                        + " why=" + sp295UnlatchWhy(p.sp295NextFinished, p.sp295NextCancelled, p.url, playUrlHash));
            }
            if (p.sp91Retry && !p.superseded && p.videoId != null && !p.videoId.isEmpty()) AUDIO.untried(p.videoId);
            p.sp70Retry = false; // SP-70: the retry flag lives for this one run only
            // SP-41l: a cancelled/lost playing-episode job releases both latches so the
            // next poll re-admits within one tick; delivered results keep them.
            // SP-41l CFX: only on an actually-cancelled/lost job with retry budget left (never on refusals).
            if (sp54bReleaseDue(p)) sp41lRelease(p.videoId);
            if (runningVid != null && runningVid.equals(p.videoId)) runningVid = "";
            if (preemptVid != null && preemptVid.equals(p.videoId)) preemptVid = "";
        }
    }

    /** The show's remembered audio language (TrackMemory): rule 2 when the player gave nothing. */
    private static String rememberedAudio(Context ctx, Pending p) {
        try {
            String show = TrackMemory.showKey(p.metaId);
            if (show.length() == 0) show = TrackMemory.showKey(p.videoId);
            if (show.length() == 0) return "";
            TrackMemory.Entry mem = TrackMemory.load(ctx, show);
            if (mem == null) return "";
            return TrackChooser.normalize(mem.audioLang);
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** The detector's own remembered language for the show (its small store, not TrackMemory): rule 2b. */
    private static String detectorAudio(Context ctx, Pending p) {
        try {
            String show = TrackMemory.showKey(p.metaId);
            if (show.length() == 0) show = TrackMemory.showKey(p.videoId);
            if (show.length() == 0) show = TrackMemory.showKey(p.curId);
            if (show.length() == 0) return "";
            return new OneAheadStores.DetectorLangStore(storeDir(ctx)).load(show);
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** What listen-while-playing heard on this show (its small store): rule 1b. */
    private static OneAheadStores.PlayedLangStore.Entry playedAudio(Context ctx, Pending p) {
        try {
            String show = TrackMemory.showKey(p.metaId);
            if (show.length() == 0) show = TrackMemory.showKey(p.videoId);
            if (show.length() == 0) show = TrackMemory.showKey(p.curId);
            if (show.length() == 0) return new OneAheadStores.PlayedLangStore.Entry("", 0);
            return new OneAheadStores.PlayedLangStore(storeDir(ctx)).loadEntry(show);
        } catch (Throwable ignored) {
            return new OneAheadStores.PlayedLangStore.Entry("", 0);
        }
    }

    /** The app's configured preferred audio language (Stremio profile): rule 3, "" when unreadable. */
    private static String profileAudio(Context ctx) {
        try {
            return TrackChooser.normalize(
                    app.tikkamasalla.stremio.progress.ExternalProgress.profileAudioLang());
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Bundle key carrying all known stream addon addresses (playing addon first) to the worker process. */
    static final String KEY_STREAM_TRANSPORTS = "streamTransports";

    /** App process: resolves known stream addon addresses (playing addon first) and writes them into the job bundle. */
    static ArrayList<String> writeStreamTransports(android.os.Bundle job, String metaId, String videoId, String primaryTransport) {
        String key = metaId != null && metaId.length() > 0 ? metaId : videoId;
        ArrayList<String> list = NextPrep.knownStreamTransports(key, primaryTransport);
        if (job != null && !list.isEmpty()) job.putStringArrayList(KEY_STREAM_TRANSPORTS, list);
        return list;
    }

    /** Worker process: reads stream addon addresses from the job bundle (never app memory), playing addon first. */
    static ArrayList<String> readStreamTransports(android.os.Bundle job, String primaryTransport) {
        ArrayList<String> raw = job == null ? null : job.getStringArrayList(KEY_STREAM_TRANSPORTS);
        return NextPrep.mergeTransports(primaryTransport, raw);
    }

    private static List<String> queryAddons(Pending p) {
        return NextPrep.mergeTransports(p.transport, p.transports);
    }

    /** Hands the job over and waits for its end; a dead worker counts as the day's attempt and is not retried. */
    private static void runInWorker(Context ctx, Pending p, OneAheadStores.AttemptLog attempts, String today, int[] se)
            throws InterruptedException {
        if (p != null) p.crashRetry = false;
        if (p != null) p.sp202TextDeferred = false;
        long jobT0 = System.currentTimeMillis();
        android.os.Bundle job = new android.os.Bundle();
        // The no-Context row producers (borrowDonors, proxyCandidates, queryEpisodeStreams)
        // read the plain static default; refresh it from the real preferences per job.
        StreamRanker.sOnlyCachedDefault = IntroSkipPrefs.isOnlyCachedList(ctx);
        job.putBoolean("onlyCached", StreamRanker.sOnlyCachedDefault);
        OneAheadPrewarm.Taken pw = null;
        boolean pwKept = false;
        String pwVid = null;
        long pwHash = 0L;
        if (!p.playing) {
            p.transports = writeStreamTransports(job, p.metaId, p.videoId, p.transport);
            // Playing jobs never block the trigger thread: zero-wait keeps the prewarm slot
            // alive for the async references instead of waiting up to 20 s before worker start.
            pw = p.playingAudio ? PREWARM.take(oneAheadOn(ctx), p.videoId,
                    streamUrlHash(p.url), 0L,
                    () -> !oneAheadOn(ctx) || PlayingChecks.preempted(p.videoId, preemptVid)) : null;
            // A zero-wait take keeps the slot for the async references; when this job ends
            // without them having taken it, its queries must not run to their time-to-live.
            pwVid = p.videoId;
            pwHash = streamUrlHash(p.url);
            pwKept = p.fast && pw != null && PREWARM.hasActive();
            if (p.playingAudio && !p.fast && pw != null && PREWARM.hasActive()) pwKept = true;
            if (p.sp91Early && (pw == null || pw.seasonIds == null || pw.seasonIds.isEmpty())) {
                MetaInfo cm;
                synchronized (SP91_APP_META_LOCK) { cm = p.videoId != null && p.videoId.equals(sp91AppMetaVid) ? sp91AppMeta : null; }
                if (cm != null) pw = new OneAheadPrewarm.Taken(Math.max(0L, System.currentTimeMillis() - p.pickMs),
                        pw == null ? null : pw.proxyRows, cm.seasonIds, cm.runtimeSec, cm.name, pw == null ? null : pw.rowsByEp, cm.unairedIds);
            }
            p.sp91PrewarmActive = p.sp91Early && p.playingAudio && PREWARM.hasActive();
            if (p.sp91PrewarmActive) pwKept = true;
            writePrewarm(job, pw);
            addDonors(job, ctx, p, se);
            addProxy(job, p, pw == null ? null : pw.proxyRows);
        } else {
            job.putString("kind", "playing");
            job.putBoolean("sp202TextAuto", p.sp202TextAuto);
        }
        Sp91PrewarmPush sp91Push = null;
        try {
        job.putBoolean("playingAudio", p.playingAudio);
        job.putBoolean("fast", p.fast);
        job.putBoolean("storedTheme", p.storedTheme);
        job.putLong("pickMs", p.pickMs);
        job.putBoolean("sp91Early", p.sp91Early);
        job.putBoolean("sp91PrewarmActive", p.sp91PrewarmActive);
        job.putString("videoId", p.videoId);
        job.putString("type", p.type);
        job.putString("metaId", p.metaId);
        job.putString("url", p.url);
        job.putString("fileName", p.fileName);
        job.putString("rowName", p.rowName);
        job.putString("transport", p.transport);
        job.putString("metaTransport", p.metaTransport);
        job.putString("curId", p.curId);
        job.putString("curUrl", p.curUrl);
        job.putString("curAudioLang", p.curAudioLang);
        job.putInt("curAudioChannels", p.curAudioChannels);
        job.putString("curAudioSource", p.curAudioSource);
        job.putString("playedAudioLang", p.playedAudioLang);
        job.putInt("playedAudioChannels", p.playedAudioChannels);
        job.putString("remAudioLang", p.remAudioLang);
        job.putString("detAudioLang", p.detAudioLang);
        job.putString("profileAudioLang", p.profileAudioLang);
        job.putBoolean("cached", p.cached);
        job.putBoolean("external", p.external);
        job.putBoolean("hasIntro", p.hasIntro);
        job.putBoolean("hasCredits", p.hasCredits);
        job.putBoolean("trustedIntro", p.trustedIntro);
        job.putBoolean("trustedCredits", p.trustedCredits);
        job.putBoolean("creditsText", IntroSkipPrefs.isCreditsTextEnabled(ctx));
        job.putLong("sizeBytes", p.sizeBytes);
        job.putDouble("curDurSec", p.curDurSec);
        // RL-14: the growing row lists ride a file, never the Binder message (trigger thread, never UI).
        String sendKind = OneAheadJobPayload.jobKindOf(job);
        long sendT0 = System.currentTimeMillis();
        if (!spillForSend(ctx, job, sendKind, p.videoId)) {
            // Still over the refuse limit with no file to take it: never send the huge message.
            Log.w(TAG, "refuse oversize-message vid=" + p.videoId);
            STARTED.remove(p.videoId);
            synchronized (p) { p.started = false; }
            playingAudioNone(p, jobT0);
            if (p.playing || p.playingAudio) {
                // SP-41l CFX: a lost oversize job may retry next poll, capped (never uncapped, never AttemptLog).
                // SP-54b: a superseded old job takes no retry (short-circuit skips the count).
                p.sp41lAllowRetry = !p.superseded && sp41lTakeRetry(today, p.videoId, p.url);
                int tries = sp41lRetriesToday(today, p.videoId, p.url);
                try { Log.i(TAG, "sp41l retry vid=" + p.videoId + " why=lost tries=" + tries); } catch (Throwable ignored) { }
            }
            return;
        }
        OneAheadWorkerLink link = new OneAheadWorkerLink();
        if (p.sp91PrewarmActive) {
            boolean needMeta = pw == null || pw.seasonIds == null || pw.seasonIds.isEmpty();
            sp91Push = sp91LaunchPrewarmPush(ctx, p, pwVid, pwHash, needMeta, link);
        }
        OneAheadWorkerLink.End end = link.run(ctx, job, repliesFor(ctx, p));
        if (end == OneAheadWorkerLink.End.REJECTED) {
            // SP-41l: the bound process already ran a job; the old process may still be tearing
            // down, so wait briefly and rebind a fresh one (up to 3 tries) instead of waiting
            // for DIED — a job is never lost to a stale REJECTED.
            for (int rebind = 0; end == OneAheadWorkerLink.End.REJECTED && rebind < 3; rebind++) {
                try { Log.i(TAG, "sp41l start-rejected rebind try=" + (rebind + 1)); } catch (Throwable ignored) { }
                try { Thread.sleep(200L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                OneAheadWorkerLink fresh = new OneAheadWorkerLink();
                if (sp91Push != null) sp91Push.rebind(fresh);
                end = fresh.run(ctx, job, repliesFor(ctx, p));
                link = fresh;
            }
        }
        if (end == OneAheadWorkerLink.End.DIED
                && OneAheadJobPayload.retryDue(System.currentTimeMillis() - sendT0, false)) {
            // A text-scan death keeps the stored detector result: never a retry, never an audio attempt.
            if (textScanCrash(ctx, p)) return;
            // Fast death (a failed send surfaces here too): once more with the small message, uncounted.
            try { Log.w(TAG, "rl14 retry why=worker-died-fast vid=" + p.videoId); } catch (Throwable ignored) { }
            spillForSend(ctx, job, sendKind, p.videoId);
            OneAheadWorkerLink retryLink = new OneAheadWorkerLink();
            if (sp91Push != null) sp91Push.rebind(retryLink);
            end = retryLink.run(ctx, job, repliesFor(ctx, p));
            link = retryLink;
        }
        if (end == OneAheadWorkerLink.End.DIED) {
            // A text-scan death keeps the stored detector result and notifies the playing
            // episode, so the "too-late" line below must not fire for it.
            if (textScanCrash(ctx, p)) return;
            if (p.playingAudio) Log.i(TAG, "playing-job audio result vid=" + p.videoId
                    + " intro=none credits=none ms=" + (System.currentTimeMillis() - jobT0) + " too-late");
            if (p.playing || p.playingAudio) {
                int tries = 0;
                boolean blocked = false;
                if (p.playingAudio) {
                    // A real worker crash counts against the finished-attempt cap (always marks now;
                    // the old == 0 check stuck at 1) and may retry only while that cap is open.
                    String akey = sp41lAttemptKey(ctx, p);
                    if (akey != null) {
                        String show = p.metaId == null ? "" : p.metaId.trim();
                        attempts.mark(akey, show, today);
                        tries = attempts.attemptsToday(akey, today);
                        blocked = attempts.blockedToday(akey, today);
                    }
                    Log.w(TAG, "worker died vid=" + p.videoId + ", counted as today's attempt");
                    PlaybackDiary.ev(ctx, "oneahead.refuse", "vid", p.videoId, "why", "worker-died");
                } else {
                    // The playing scan never counts against the file's audio attempts.
                    Log.w(TAG, "worker died vid=" + p.videoId + " (playing scan)");
                }
                // SP-41l CFX: a lost job may retry next poll, capped per stream per day (never uncapped).
                // SP-54b: a superseded old job takes no retry (short-circuit skips the count).
                p.sp41lAllowRetry = !p.superseded && sp41lTakeRetry(today, p.videoId, p.url) && !blocked;
                try { Log.i(TAG, "sp41l retry vid=" + p.videoId + " why=died tries=" + tries); } catch (Throwable ignored) { }
                return;
            }
            String show = p.metaId == null ? "" : p.metaId.trim();
            long pace = p.external ? OneAheadPlanner.PACE_EXTERNAL_BPS : OneAheadPlanner.PACE_INTERNAL_BPS;
            long[] id = probe(p.url, guard(ctx.getApplicationContext()), pace);
            if (id != null) {
                String key = OneAheadStores.key(p.videoId, id[0], id[1]);
                if (attempts.attemptsToday(key, today) == 0) attempts.mark(key, show, today);
            }
            Log.w(TAG, "worker died vid=" + p.videoId + ", counted as today's attempt");
            PlaybackDiary.ev(ctx, "oneahead.refuse", "vid", p.videoId, "why", "worker-died");
            return;
        }
        if (end == OneAheadWorkerLink.End.NO_START || end == OneAheadWorkerLink.End.REJECTED) {
            Log.w(TAG, "refuse worker-not-started vid=" + p.videoId);
            playingAudioNone(p, jobT0);
            if (end == OneAheadWorkerLink.End.REJECTED && !p.playing && !p.playingAudio) {
                // SP-41l CFX: a next-episode job must never be lost to an exhausted REJECTED:
                // clear the start so it is admitted again.
                STARTED.remove(p.videoId);
                synchronized (p) { p.started = false; }
                return;
            }
            if (p.playing || p.playingAudio) {
                // SP-41l CFX: a lost bind may retry next poll, capped (never AttemptLog, never uncapped).
                // SP-54b: a superseded old job takes no retry (short-circuit skips the count).
                p.sp41lAllowRetry = !p.superseded && sp41lTakeRetry(today, p.videoId, p.url);
                int tries = sp41lRetriesToday(today, p.videoId, p.url);
                try { Log.i(TAG, "sp41l retry vid=" + p.videoId + " why=lost tries=" + tries); } catch (Throwable ignored) { }
            }
            return;
        }
        android.os.Bundle f = link.finished();
        if (f == null) {
            if (p.playing || p.playingAudio) {
                // SP-41l CFX: a lost job may retry next poll, capped (never uncapped).
                // SP-54b: a superseded old job takes no retry (short-circuit skips the count).
                p.sp41lAllowRetry = !p.superseded && sp41lTakeRetry(today, p.videoId, p.url);
                int tries = sp41lRetriesToday(today, p.videoId, p.url);
                try { Log.i(TAG, "sp41l retry vid=" + p.videoId + " why=lost tries=" + tries); } catch (Throwable ignored) { }
                playingAudioNone(p, jobT0);
            }
            return;
        }
        if (f.containsKey("targetSize") && p.videoId != null && p.videoId.equals(playVid)) {
            long ts = f.getLong("targetSize");
            double td = f.containsKey("targetDur") ? f.getDouble("targetDur") : 0.0;
            if (ts > 0) playSizeBytes = ts;
            if (td > 0) playDurSec = td;
        }
        if (f.getBoolean("unresolvable")) {
            if (p.playing || p.playingAudio) {
                // SP-41l: an unresolvable playing-episode job may retry next poll, capped;
                // it never counts (no file identity to key the attempt).
                // SP-54b: a superseded old job takes no retry (short-circuit skips the count).
                // SP-91 N1: a pre-start early cancel releases latches without spending the SP-41l retry budget.
                boolean earlyCancel = p.sp91Early && f.getBoolean("sp91EarlyCancel");
                p.sp41lAllowRetry = !p.superseded && (earlyCancel || sp41lTakeRetry(today, p.videoId, p.url));
                int tries = sp41lRetriesToday(today, p.videoId, p.url);
                try { Log.i(TAG, "sp41l retry vid=" + p.videoId + " why=cancelled tries=" + tries); } catch (Throwable ignored) { }
                playingAudioNone(p, jobT0);
                return;
            }
            // A link that cannot be resolved now may resolve later: do not latch.
            STARTED.remove(p.videoId);
            synchronized (p) { p.started = false; }
            // SP-70: ONE retry 150 s later while N still plays, re-admitted by maybeStart (same FIFO, worker and link gate).
            final Pending rp = p;
            sp70Arm(today, p.videoId, f.getString("probeWhy"), playVid, playbackActive(System.currentTimeMillis()),
                    OneAheadTrigger::sp70Schedule, () -> playVid, () -> playbackActive(System.currentTimeMillis()),
                    () -> sp70Restart(rp, () -> maybeStart(ctx, rp)));
            return;
        }
        // SP-60 / SP-256: a job that ran its intro search to completion spends this build's one
        // fresh search for the episode when it found an opening or was the playing episode's own
        // search; a next-episode job that found nothing leaves the episode its own search when it
        // is on screen (sp60AfterJob). The mark-only text scan never searches, and a cancelled run marks nothing.
        boolean sp91Retry = p.sp91Early && f.getBoolean("sp91Retry");
        if (sp91Retry) p.sp91Retry = true;
        if (p.sp91Early && f.getBoolean("sp91SkipPlayLatch")) p.sp91SkipPlayLatch = true;
        if (p.playingAudio && f.getBoolean("sp202TextDeferred")) sp202NoteDeferred(p);
        try {
            sp60AfterJob(storeDir(ctx), app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard.buildId(ctx),
                    p.videoId, p.playing, p.playingAudio, f.getBoolean("cancelled"), sp91Retry);
        } catch (Throwable ignored) { /* marker is best-effort */ }
        // SP-91: an early job that could not price the target (no catalogue, header and player
        // duration) must not latch the episode: the poll after the first picture retries with
        // the player's duration.
        if (sp91Retry && !p.superseded && p.videoId != null && !p.videoId.isEmpty()) {
            try { AUDIO.untried(p.videoId); } catch (Throwable ignored) { }
        }
        boolean cancelled = f.getBoolean("cancelled");
        if (!p.playing && !p.playingAudio) {
            if (cancelled) p.sp295NextCancelled = true;
            else p.sp295NextFinished = true;
        }
        boolean delivered = sp41lDelivered(f) || p.sp41lDelivered;
        if (delivered) p.sp41lDelivered = true;
        // SP-41l CFX: only an actually-cancelled job (never a refusal or NO_TIMES) may retry,
        // capped per stream per day and separate from the finished-attempt cap.
        // SP-54b: a superseded old job takes no retry (it already has a replacement queued).
        // SP-295: when a playing-audio job is cancelled on a stream switch, SP-54b cleared its
        // early result for the old stream, so the new stream still needs a fresh search.
        boolean streamSwitched = sp295StreamChanged(p.url, playUrlHash);
        if (!p.superseded && (p.playing || p.playingAudio) && (!delivered || streamSwitched) && cancelled) {
            if (streamSwitched) p.sp41lDelivered = false;
            boolean earlyCancel = p.sp91Early && f.getBoolean("sp91EarlyCancel");
            p.sp41lAllowRetry = !p.superseded && (earlyCancel || sp41lTakeRetry(today, p.videoId, p.url));
            int tries = sp41lRetriesToday(today, p.videoId, p.url);
            try { Log.i(TAG, "sp41l retry vid=" + p.videoId + " why=cancelled tries=" + tries); } catch (Throwable ignored) { }
            playingAudioNone(p, jobT0);
        }
        String extra = f.getString("extra");
        if (extra != null) {
            // Same-file verified on the target link: offer it to an external launch.
            verified = new Verified(p.videoId, extra, f.getLong("urlHash"));
            doneVid = p.videoId;
            doneSeq++; // the trigger thread is the only writer
        } else if (f.getBoolean("hasTextResult")) {
            // Only a text result came out: a session already playing this episode still reads the store again.
            doneVid = p.videoId;
            doneSeq++;
        }
        } finally {
            if (sp91Push != null) sp91Push.stop();
            if (pwKept) PREWARM.dropIfVideo(pwVid, pwHash);
        }
    }

    /** The worker-link callbacks for one job send (extracted so the one RL-14 retry reuses them). */
    private static OneAheadWorkerLink.Replies repliesFor(final Context ctx, final Pending p) {
        return new OneAheadWorkerLink.Replies() {
            @Override public void diary(android.os.Bundle e) {
                String[] kv = e.getStringArray("kv");
                if ("oneahead.lang".equals(e.getString("name"))) {
                    if (kv != null && kv.length >= 4 && p.videoId != null && p.videoId.equals(jobSelVid))
                        jobWorkerLang = kv[3] == null ? "" : kv[3];
                    return;
                }
                PlaybackDiary.ev(ctx, e.getString("name"), (Object[]) (kv == null ? new String[0] : kv));
                if ("oneahead.start".equals(e.getString("name"))) {
                    // SP-41l: how many references the worker built (0 when it never arrived).
                    try {
                        if (kv != null) for (int i = 0; i + 1 < kv.length; i += 2) {
                            if ("refs".equals(kv[i])) p.sp41lRefs = Integer.parseInt(kv[i + 1].trim());
                        }
                    } catch (Throwable ignored) { /* refs stay 0 */ }
                }
                if ("oneahead.early".equals(e.getString("name")) || "oneahead.audio".equals(e.getString("name"))) {
                    if (kv != null && kv.length >= 6 && "oneahead.audio".equals(e.getString("name"))) {
                        try { verified = new Verified(p.videoId, kv[3], Long.parseLong(kv[5])); } catch (Throwable ignored) { }
                    }
                    // The playing job stored its early or full audio result: a session playing this episode reads the store again.
                    p.sp41lDelivered = true;
                    doneVid = p.videoId;
                    doneSeq++;
                } else if ("oneahead.text".equals(e.getString("name"))) { // CR-27: the credits text is stored, the audio job goes on
                    doneVid = p.videoId;
                    doneSeq++;
                } else if ("oneahead.heads".equals(e.getString("name"))) {
                    // SP-41h5: the playing job's heads-first phase ended (intro or not): N settles
                    // for N+1's preparation even with no stored result (first-time show).
                    headsDoneVid = p.videoId;
                    doneSeq++;
                }
            }
            @Override public android.os.Bundle playerState() { return playerStateBundle(ctx); }
        };
    }

    /**
     * RL-14 send guard: logs {@code rl14 send bytes=<n> kind=<what>} and spills the growing
     * lists (donors, prewarm rows, proxy rows) to the app's own storage when the message is
     * over the inline limit; a direct send over 256 KB is always refused in favour of the file.
     * Runs on the trigger thread, never the UI thread. True when the message is small.
     */
    private static boolean spillForSend(Context ctx, android.os.Bundle job, String kind, String videoId) {
        int bytes = OneAheadJobPayload.estimateBundleBytes(job);
        try { Log.i(TAG, "rl14 send bytes=" + bytes + " kind=" + kind); } catch (Throwable ignored) { }
        if (!OneAheadJobPayload.shouldSpill(bytes)) return true;
        try {
            OneAheadJobPayload.Data d = OneAheadJobPayload.takeFromBundle(job);
            String name = OneAheadJobPayload.write(storeDir(ctx), videoId, d);
            OneAheadJobPayload.stripSpilled(job);
            try { job.putString(OneAheadJobPayload.KEY_FILE, name); } catch (Throwable ignored) { return false; }
            int small = OneAheadJobPayload.estimateBundleBytes(job);
            try { Log.i(TAG, "rl14 send bytes=" + small + " kind=" + kind + "-file"); } catch (Throwable ignored) { }
            return !OneAheadJobPayload.mustSpill(small);
        } catch (Throwable t) {
            try { Log.w(TAG, "rl14 spill failed " + OneAheadGate.safeReason(t)); } catch (Throwable ignored) { }
            return !OneAheadJobPayload.mustSpill(bytes);
        }
    }

    /** RL-14 worker side of the spill: restores the lists, deletes the file. Fail-soft. */
    private static void loadJobFromFile(Context ctx, android.os.Bundle job) {
        try {
            String name;
            try { name = job.getString(OneAheadJobPayload.KEY_FILE); } catch (Throwable ignored) { return; }
            if (name == null || name.isEmpty()) return;
            OneAheadJobPayload.Data d = OneAheadJobPayload.read(storeDir(ctx), name);
            if (d == null) return;
            OneAheadJobPayload.restoreIntoBundle(job, d);
            OneAheadJobPayload.delete(storeDir(ctx), name);
            try { job.remove(OneAheadJobPayload.KEY_FILE); } catch (Throwable ignored) { }
        } catch (Throwable ignored) { /* inline keys (if any) still work */ }
    }

    /**
     * Crash recovery for the episode on screen: when a counted text-scan crash still has its
     * one retry left and the crashed job is the episode playing now, the PLAY tried latch (set at
     * admit, re-marked at the job end below) is released so a later poll can admit that single
     * safe-mode text-only retry. AUDIO stays latched: the audio phase already finished, so the
     * retry must be the text-only PLAY job, never a second full playing-audio job. A crash on
     * any other episode has no re-admission path in this process, so its latches stay.
     * The doneVid/doneSeq notify below runs in every case.
     */
    private static void releaseCrashRetry(Pending p, String playingVid, int itemCrashes) {
        if (p == null || !crashRetryDue(p.videoId, playingVid, itemCrashes)) return;
        p.crashRetry = true;
        PLAY.untried(p.videoId);
    }

    /**
     * True when a counted text-scan crash on the job's video releases the playing-episode
     * retry: the crash is on the episode playing now and may still retry (at least one
     * counted, fewer than the per-item limit). Pure.
     */
    public static boolean crashRetryDue(String jobVid, String playingVid, int itemCrashes) {
        return jobVid != null && !jobVid.isEmpty() && jobVid.equals(playingVid)
                && itemCrashes >= 1
                && itemCrashes < app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard.MAX_ITEM_CRASHES;
    }

    /**
     * The worker died while the app lived. A text-scan marker still set means it died inside the credits
     * text scan, after the audio part had stored its result: that death is counted against the scan
     * (never against the day's audio attempt, which the worker already recorded), and the stored
     * detector result stays. True when it was a text-scan death.
     */
    private static boolean textScanCrash(Context ctx, Pending p) {
        try {
            app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard.Crash c =
                    new app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard(storeDir(ctx),
                            app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard.buildId(ctx)).onWorkerDied();
            if (c == null) return false;
            Log.w(TAG, "worker died during text scan vid=" + p.videoId + ", detector result kept, attempt not counted");
            Log.i("credits-text", "credits-text crash vid=" + c.vid + " count=" + c.total + " item=" + c.item);
            if (c.total >= app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard.MAX_CRASHES) {
                Log.i("credits-text", "credits-text disabled reason=native-crash count=" + c.total);
            }
            PlaybackDiary.ev(ctx, "oneahead.refuse", "vid", p.videoId, "why", "text-scan-crash");
            // The detector result is stored (the scan starts only after it): a session already playing
            // this episode reads the store again, as after a finished job.
            doneVid = p.videoId;
            doneSeq++; // the trigger thread is the only writer
            if (c.total < app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard.MAX_CRASHES
                    && p.videoId != null && p.videoId.equals(c.vid)) {
                releaseCrashRetry(p, playVid, c.item);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** The streams to borrow chapters from, and which types no own chapter or Own time has. */
    private static void addDonors(android.os.Bundle job, Context ctx, Pending p, int[] se) {
        List<String[]> rows = NextPrep.borrowDonors(p.videoId, p.url);
        if (rows.isEmpty() || !OneAheadGate.isDirectHttp(p.url)) {
            job.putString("dWhy", rows.isEmpty() ? "no-other-copy" : "target-not-direct");
            return;
        }
        boolean needIntro = !p.hasIntro, needCredits = !p.hasCredits;
        // Already checked on this thread in run(): the whole fetch would have been refused when
        // covered, so the still-missing types stand. Duration-less jobs skip the checks here too.
        boolean deduped;
        synchronized (p) { deduped = (p.hasIntro || p.hasCredits) && p.chaptersChecked && p.ownTimesChecked; }
        if (!deduped && p.curDurSec > 0) {
            long ms = (long) (p.curDurSec * 1000.0);
            boolean mkv = !p.sp70Retry && OneAheadGate.containerOf(p.fileName) == OneAheadPlanner.Container.MKV;
            if (needIntro && (app.tikkamasalla.stremio.introskip.IntroSkipBridge.ownTimesCover(p.metaId, se[0], se[1], ms, true, false)
                    || mkv && app.tikkamasalla.stremio.introskip.IntroSkipBridge.chaptersCover(p.url, p.curDurSec, true, false))) needIntro = false;
            if (needCredits && (app.tikkamasalla.stremio.introskip.IntroSkipBridge.ownTimesCover(p.metaId, se[0], se[1], ms, false, true)
                    || mkv && app.tikkamasalla.stremio.introskip.IntroSkipBridge.chaptersCover(p.url, p.curDurSec, false, true))) needCredits = false;
        }
        if (!needIntro && !needCredits) {
            job.putString("dWhy", p.hasIntro && p.hasCredits ? "databases-covered" : "own-times-or-chapters");
            return;
        }
        ArrayList<String> urls = new ArrayList<>(), names = new ArrayList<>(), titles = new ArrayList<>();
        for (String[] d : rows) { urls.add(d[0]); names.add(d[1]); titles.add(d[2]); }
        job.putStringArrayList("dUrls", urls);
        job.putStringArrayList("dNames", names);
        job.putStringArrayList("dTitles", titles);
        job.putBoolean("needIntro", needIntro);
        job.putBoolean("needCredits", needCredits);
    }

    /** App process: packs in-memory pre-warmed meta + reference rows into the job Bundle (capped for Binder). */
    static void writePrewarm(android.os.Bundle job, OneAheadPrewarm.Taken pw) {
        try {
            if (job == null || pw == null) return;
            boolean hasMeta = pw.seasonIds != null && !pw.seasonIds.isEmpty();
            boolean hasRows = pw.rowsByEp != null && !pw.rowsByEp.isEmpty();
            if (!hasMeta && !hasRows) return;
            job.putLong("pwAgeMs", pw.ageMs);
            if (hasMeta) {
                job.putStringArrayList("pwSeasonIds", new ArrayList<>(pw.seasonIds));
                job.putDouble("pwMetaDur", pw.runtimeSec);
                job.putString("pwMetaName", pw.metaName);
                if (pw.unairedIds != null && !pw.unairedIds.isEmpty()) {
                    job.putStringArrayList("pwUnairedIds", new ArrayList<>(pw.unairedIds));
                }
            }
            if (!hasRows) return;
            ArrayList<String> eps = new ArrayList<>(), urls = new ArrayList<>(),
                    names = new ArrayList<>(), cached = new ArrayList<>(), sizes = new ArrayList<>();
            int[] counts = new int[pw.rowsByEp.size()];
            int nEps = 0, cap = Math.max(1, OneAheadPrewarm.MAX_BUNDLE_ROWS / Math.max(1, pw.rowsByEp.size()));
            for (Map.Entry<String, List<String[]>> e : pw.rowsByEp.entrySet()) {
                if (e.getValue() == null || e.getValue().isEmpty()) continue;
                int kept = 0;
                for (String[] r : e.getValue()) {
                    if (kept >= cap) break;
                    if (r == null || r.length < 4 || r[0] == null || r[0].isEmpty()) continue;
                    urls.add(r[0]); names.add(r[1] == null ? "" : r[1]);
                    cached.add(r[2] == null ? "0" : r[2]); sizes.add(r[3] == null ? "0" : r[3]);
                    kept++;
                }
                if (kept > 0) { eps.add(e.getKey()); counts[nEps++] = kept; }
            }
            if (nEps > 0) {
                job.putStringArrayList("pwEps", eps);
                job.putIntArray("pwCounts", java.util.Arrays.copyOf(counts, nEps));
                job.putStringArrayList("pwUrls", urls); job.putStringArrayList("pwNames", names);
                job.putStringArrayList("pwCached", cached); job.putStringArrayList("pwSizes", sizes);
            }
        } catch (Throwable ignored) { /* pre-warm hand-over is optional */ }
    }

    /** Worker process: reads pre-warmed meta + reference rows from the job Bundle, or null. */
    static OneAheadPrewarm.Taken readPrewarm(android.os.Bundle job) {
        try {
            if (job == null || !job.containsKey("pwAgeMs")) return null;
            ArrayList<String> sids = job.getStringArrayList("pwSeasonIds");
            Map<String, List<String[]>> rowsByEp = new LinkedHashMap<>();
            ArrayList<String> eps = job.getStringArrayList("pwEps"), urls = job.getStringArrayList("pwUrls"),
                    names = job.getStringArrayList("pwNames"), cached = job.getStringArrayList("pwCached"),
                    sizes = job.getStringArrayList("pwSizes");
            int[] counts = job.getIntArray("pwCounts");
            if (eps != null && counts != null && urls != null && names != null && cached != null && sizes != null
                    && eps.size() == counts.length) {
                int off = 0;
                for (int i = 0; i < eps.size(); i++) {
                    int c = counts[i];
                    if (c <= 0 || off + c > urls.size() || off + c > names.size()
                            || off + c > cached.size() || off + c > sizes.size()) break;
                    List<String[]> rows = new ArrayList<>(c);
                    for (int j = 0; j < c; j++)
                        rows.add(new String[]{urls.get(off + j), names.get(off + j), cached.get(off + j), sizes.get(off + j)});
                    rowsByEp.put(eps.get(i), rows);
                    off += c;
                }
            }
            if ((sids == null || sids.isEmpty()) && rowsByEp.isEmpty()) return null;
            ArrayList<String> unairedList = job.getStringArrayList("pwUnairedIds");
            Set<String> unaired = unairedList == null || unairedList.isEmpty() ? null : new java.util.LinkedHashSet<>(unairedList);
            return new OneAheadPrewarm.Taken(job.getLong("pwAgeMs", 0L), null, sids,
                    job.getDouble("pwMetaDur", 0.0), job.getString("pwMetaName", ""), rowsByEp, unaired);
        } catch (Throwable ignored) { return null; }
    }

    /**
     * SP-41g: true only when at least one row carries a non-empty URL different from the
     * playing stream's. A prewarm/bundle list holding only the playing stream itself
     * (rows=1) counts as no rows, so addProxy falls through to the multi-addon query.
     * Rows may be String[] ({url, ...}) or plain URL strings (worker bundle pUrls).
     */
    static boolean hasOtherStream(List<?> rows, String playUrl) {
        try {
            if (rows == null) return false;
            for (Object r : rows) {
                String url = null;
                if (r instanceof String[]) {
                    String[] a = (String[]) r;
                    if (a.length > 0) url = a[0];
                } else if (r instanceof String) {
                    url = (String) r;
                }
                if (url != null && !url.isEmpty() && !url.equals(playUrl)) return true;
            }
        } catch (Throwable ignored) { /* proxy is optional */ }
        return false;
    }

    /**
     * Same-episode cached streams for the proxy-target path. The in-memory slot costs no request; when it
     * holds no rows for this episode and the target's size is known at or above the proxy floor
     * (OneAheadProxy.eligible, 300 MB), the episode's own stream list is asked once (cached rows
     * only, as the proxy rule requires).
     */
    private static void addProxy(android.os.Bundle job, Pending p, List<String[]> prewarmRows) {
        try {
            if (!OneAheadGate.isDirectHttp(p.url)) return;
            List<String[]> rows = NextPrep.proxyCandidates(p.videoId, p.url);
            boolean prewarmSelfOnly = prewarmRows != null && !prewarmRows.isEmpty()
                    && !hasOtherStream(prewarmRows, p.url);
            int sp41gQueried = 0;
            boolean direct = false;
            if (rows.isEmpty() && p.playingAudio && !hasOtherStream(prewarmRows, p.url)) {
                // SP-347f: a start with no pick asks for this episode's copies itself; without its rows this job asks as before
                List<String[]> got = directRowsFor(p.videoId, p.url, () -> PlayingChecks.preempted(p.videoId, preemptVid));
                if (got == null && (Thread.currentThread().isInterrupted() || PlayingChecks.preempted(p.videoId, preemptVid))) return; // (review) stopped: asks nothing
                if (got != null) {
                    rows = got;
                    direct = true;
                }
            }
            if (rows.isEmpty() && !hasOtherStream(prewarmRows, p.url)
                    && p.playingAudio && p.sizeBytes <= 0) {
                // Unknown-size playing target: do not block the app thread querying stream
                // addons; the worker queries the same episode after probe confirms the size.
                Log.i(TAG, "sp41g proxy rows self_only=" + prewarmSelfOnly + " queried=0 chosen_mb=0"
                        + " vid=" + p.videoId);
                Log.i(TAG, "proxy rows deferred until probe vid=" + p.videoId);
                return;
            }
            if (rows.isEmpty() && hasOtherStream(prewarmRows, p.url)) {
                rows = prewarmRows;
                Log.i(TAG, "proxy rows source=prewarm rows=" + rows.size() + " cached=" + rows.size()
                        + " vid=" + p.videoId);
            } else if (rows.isEmpty()) {
                double dur = p.metaDurSec > 0 ? p.metaDurSec : p.curDurSec;
                OneAheadPlanner.FileRef probeTarget = new OneAheadPlanner.FileRef(p.videoId, p.videoId,
                        0, p.sizeBytes, 0, dur, OneAheadGate.containerOf(p.fileName), false, p.cached, "", -1);
                if (!OneAheadProxy.eligible(probeTarget)) {
                    Log.i(TAG, "sp41g proxy rows self_only=" + prewarmSelfOnly + " queried=0 chosen_mb=0"
                            + " vid=" + p.videoId);
                    return;
                }
                List<String> addons = queryAddons(p);
                if (addons.isEmpty()) return;
                List<String[]> queried = NextPrep.queryEpisodeStreams(p.type, p.videoId, addons, standInEarly(),
                        StreamRanker.sOnlyCachedDefault, line -> Log.i(TAG, line));
                sp41gQueried = queried.size();
                List<String[]> cachedRows = new ArrayList<>();
                for (String[] r : queried) {
                    if (r == null || r.length < 4 || !"1".equals(r[2])) continue;
                    cachedRows.add(new String[]{r[0], r[1], r[3]});
                }
                Log.i(TAG, "proxy rows source=query rows=" + queried.size() + " cached=" + cachedRows.size()
                        + " vid=" + p.videoId + " addons=" + addons.size());
                if (cachedRows.isEmpty()) {
                    Log.i(TAG, "sp41g proxy rows self_only=" + prewarmSelfOnly + " queried=" + sp41gQueried
                            + " chosen_mb=0 vid=" + p.videoId);
                    return;
                }
                rows = cachedRows;
            } else if (direct) {
                Log.i(TAG, "proxy rows source=prewarm rows=" + rows.size() + " cached=" + rows.size() + " vid=" + p.videoId + " start");
            } else {
                Log.i(TAG, "proxy rows source=slot rows=" + rows.size() + " cached=" + rows.size()
                        + " vid=" + p.videoId);
            }
            long sp41gBest = Long.MAX_VALUE;
            for (String[] r : rows) {
                if (r == null || r.length < 3 || r[0] == null || r[0].isEmpty() || r[0].equals(p.url)) continue;
                try {
                    long sz = Long.parseLong(r[2]);
                    if (sz > 0 && sz < sp41gBest) sp41gBest = sz;
                } catch (Throwable ignored) { /* sizes are best-effort */ }
            }
            Log.i(TAG, "sp41g proxy rows self_only=" + prewarmSelfOnly + " queried=" + sp41gQueried
                    + " chosen_mb=" + (sp41gBest == Long.MAX_VALUE ? 0 : sp41gBest / 1_000_000L)
                    + " vid=" + p.videoId);
            ArrayList<String> urls = new ArrayList<>(), names = new ArrayList<>(), sizes = new ArrayList<>();
            for (String[] r : rows) {
                if (r == null || r.length < 3 || r[0] == null || r[0].length() == 0) continue;
                urls.add(r[0]); names.add(r[1] == null ? "" : r[1]); sizes.add(r[2] == null ? "0" : r[2]);
            }
            if (urls.isEmpty()) return;
            job.putStringArrayList("pUrls", urls);
            job.putStringArrayList("pNames", names);
            job.putStringArrayList("pSizes", sizes);
        } catch (Throwable ignored) { /* proxy is optional */ }
    }

    // ---- the job (worker process) -----------------------------------------------

    /** Worker process, its only thread for this job: everything that reads media. Never throws. */
    static void runJob(Context ctx, android.os.Bundle job, android.os.Messenger reply) {
        jobStartMs = System.currentTimeMillis(); // wall clock for the time limit, paused time included
        loadJobFromFile(ctx, job); // RL-14: the growing lists rode a file, never the message
        Pending p = new Pending();
        p.videoId = job.getString("videoId");
        p.type = job.getString("type");
        p.metaId = job.getString("metaId");
        p.url = job.getString("url");
        p.fileName = job.getString("fileName");
        p.rowName = job.getString("rowName");
        p.transport = job.getString("transport");
        p.transports = readStreamTransports(job, p.transport);
        p.metaTransport = job.getString("metaTransport");
        p.curId = job.getString("curId");
        p.curUrl = job.getString("curUrl");
        p.playing = "playing".equals(job.getString("kind"));
        p.sp202TextAuto = p.playing && job.getBoolean("sp202TextAuto", false);
        try {
            String l = job.getString("curAudioLang");
            p.curAudioLang = l == null ? "" : l;
            p.curAudioChannels = job.getInt("curAudioChannels");
            String src = job.getString("curAudioSource");
            p.curAudioSource = src == null || src.isEmpty() ? TrackChooser.UNKNOWN : src;
            String heard = job.getString("playedAudioLang");
            p.playedAudioLang = heard == null ? "" : heard;
            try { p.playedAudioChannels = job.getInt("playedAudioChannels"); }
            catch (Throwable ignored) { p.playedAudioChannels = 0; }
            String rem = job.getString("remAudioLang");
            p.remAudioLang = rem == null ? "" : rem;
            String det = job.getString("detAudioLang");
            p.detAudioLang = det == null ? "" : det;
            String prof = job.getString("profileAudioLang");
            p.profileAudioLang = prof == null ? "" : prof;
        } catch (Throwable ignored) { /* older Bundle without the audio */ }
        p.playingAudio = job.getBoolean("playingAudio");
        p.fast = job.getBoolean("fast");
        p.storedTheme = job.getBoolean("storedTheme")
                || (p.playingAudio && p.fast && OneAheadThemes.hasStoredTheme(storeDir(ctx), p.metaId, p.videoId));
        p.pickMs = job.getLong("pickMs");
        try { p.sp91Early = job.getBoolean("sp91Early"); } catch (Throwable ignored) { p.sp91Early = false; }
        try { p.sp91PrewarmActive = job.getBoolean("sp91PrewarmActive"); } catch (Throwable ignored) { p.sp91PrewarmActive = false; }
        p.cached = job.getBoolean("cached");
        p.external = job.getBoolean("external");
        p.hasIntro = job.getBoolean("hasIntro");
        p.hasCredits = job.getBoolean("hasCredits");
        p.trustedIntro = job.getBoolean("trustedIntro");
        p.trustedCredits = job.getBoolean("trustedCredits");
        // OneAheadThemes.hasStoredTheme (OneAheadThemes.java:785) only checks ranked OP clips:
        // a credits-only job whose intro is already trusted must not take the stored-theme fast path.
        if (p.playingAudio && p.trustedIntro) p.storedTheme = false;
        p.sizeBytes = job.getLong("sizeBytes");
        p.curDurSec = job.getDouble("curDurSec");
        StreamRanker.sOnlyCachedDefault = job.getBoolean("onlyCached", IntroSkipPrefs.isOnlyCachedList(ctx));
        try { applyPlayerState(job); } catch (Throwable ignored) { /* playing size best-effort */ }
        try {
            app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate gate =
                    app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared();
            gate.configureStateFile(new File(storeDir(ctx), "debrid-gate.state"));
            // SP-288: a re-run after a trial mismatch gets what the play has left of its 16 (playing jobs only; off = 16)
            int jobBudget288 = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.DEFAULT_JOB_BUDGET;
            if ("off".equals(sp288Mode())) sp288Carry("", 0L, 0, 0L);
            else if (p.playingAudio) jobBudget288 = sp288TakeBudget(p.videoId, streamUrlHash(p.url), jobBudget288, System.currentTimeMillis());
            gate.resetJobBudget(jobBudget288);
        } catch (Throwable ignored) { /* best-effort gate setup */ }
        android.os.Bundle end = new android.os.Bundle();
        job(ctx, p, job, reply, end);
        send(reply, OneAheadWorkerService.MSG_FINISHED, end);
    }

    private static void send(android.os.Messenger to, int what, android.os.Bundle data) {
        try {
            android.os.Message m = android.os.Message.obtain(null, what);
            m.setData(data);
            to.send(m);
        } catch (android.os.RemoteException | RuntimeException gone) { /* the app is gone; this process follows */ }
    }

    /** A diary line goes through the app: the diary file has one writer. */
    private static void diary(android.os.Messenger to, String name, String... kv) {
        android.os.Bundle e = new android.os.Bundle();
        e.putString("name", name);
        e.putStringArray("kv", kv);
        send(to, OneAheadWorkerService.MSG_DIARY, e);
    }

    private static void job(Context ctx, Pending p, android.os.Bundle job, android.os.Messenger reply, android.os.Bundle end) {
        long startedAt = System.currentTimeMillis();
        PlaybackGuard sp91CancelGuard = null;
        PlaybackGuard playingAudioGuard = null;
        try {
            OneAheadAndroid.lowerPriority();
            sp91ResetWorkerPrewarm(p.videoId, streamUrlHash(p.url));
            PlaybackGuard guard = p.playing ? guardForPlaying(ctx, p.videoId, p.url) : guardForJob(ctx, p.videoId, streamUrlHash(p.url));
            if (p.playingAudio) {
                guard = guardForPlayingAudio(guard, p.videoId, !p.sp91Early);
                playingAudioGuard = guard;
            }
            final PlaybackGuard baseJobGuard = guard;
            final PlaybackGuard baseIntro = p.playingAudio ? guardForPlayingIntro(guard) : guard;
            PlaybackGuard introGuard = baseIntro;
            // SP-91: runner bulk reads stay held until the player starts + governor allows,
            // and cancel cleanly on external player / aborted open (no worker hang).
            if (p.sp91Early && p.playingAudio && p.pickMs > 0) {
                try { introGuard = sp91GuardForEarlyStart(baseIntro, p.pickMs, p.videoId); } catch (Throwable ignored) { }
                try { guard = sp91GuardForEarlyStart(guard, p.pickMs, p.videoId); } catch (Throwable ignored) { }
                sp91CancelGuard = introGuard;
            }
            final PlaybackGuard sp91ReadGuard = introGuard;
            long pace = p.external ? OneAheadPlanner.PACE_EXTERNAL_BPS : OneAheadPlanner.PACE_INTERNAL_BPS;
            Map<Long, String> urlByHash = new ConcurrentHashMap<>();
            // Internal player only: the pace follows the player's health between its floor and ceiling (an external player keeps the fixed pace).
            final AdaptivePace adaptive = p.external ? null : new AdaptivePace(
                    () -> System.currentTimeMillis(),
                    (p.sp91Early && p.playingAudio) ? paceHealth(true, p.videoId, p.pickMs) : paceHealth(),
                    line -> Log.i(TAG, line));
            // Keyed by the installed build: a route switched off after a crash gets a fresh try on the next install.
            app.tikkamasalla.stremio.oneahead.demux.SoftwareDecoders.setGuardDir(new File(storeDir(ctx), "ffmpeg-guard-"
                    + Integer.toHexString(app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard.buildId(ctx).hashCode())));
            DemuxFeatureFetcher fetcher = new DemuxFeatureFetcher(
                    (ref, budget, g) -> {
                        String u = urlByHash.get(ref.urlHash);
                        app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource src =
                                OneAheadAndroid.source(u == null ? "" : u, g, budget, pace);
                        // SP-67b: the PLAYING episode's reads take the next free gate slot.
                        if (p.playingAudio && u != null && u.equals(p.url)) src.sp67bTarget = true;
                        if (adaptive != null) {
                            adaptive.beginFile();
                            src.setPaceRate(adaptive);
                        }
                        return src;
                    },
                    OneAheadAndroid.detectorDecoders(msg -> Log.i(TAG, msg)), msg -> Log.i(TAG, msg), p.curAudioSource);
            OneAheadRunner runner = new OneAheadRunner(storeDir(ctx), fetcher,
                    OneAheadRunner.defaultDetectors(), guard, null);
            runner.setWindowFetcher(fetcher);
            runner.setSp52UrlByHash(urlByHash);
            if (p.playingAudio) {
                // Heads first: the early intro is stored mid-job; the diary line makes the app
                // process re-read the result store while the job keeps reading tails.
                runner.setPlayingEpisode(true);
                runner.setCr19DeferForEndingTheme(hasStoredEndingTheme(storeDir(ctx), p.metaId, p.videoId));
                // SP-77o2: two neighbour heads download together on the 6-wide read lane.
                runner.setRefFetchConcurrency(2);
                runner.setSp300OverlapRef2(true);
                runner.setIntroGuard(introGuard);
                runner.setStreamPickMs(p.pickMs);
                runner.setReadPaceBps(pace);
                runner.setAdaptivePace(adaptive);
                runner.setRunLangSink(lang -> diary(reply, "oneahead.lang", "vid", p.videoId, "lang", lang));
            }
            // Every audio job: a next-episode job stores its opening right after the head read too, and the
            // viewer may already be on that episode when it lands (device 2026-11-21: 101 s too late).
            runner.setEarlyIntroSink(vid -> diary(reply, "oneahead.early", "vid", vid));
            // SP-41h5: the playing job's heads-first phase ends here (intro or not): the app settles
            // N for N+1's preparation on this line instead of waiting for an early intro or the finish.
            runner.setHeadsDoneSink((vid, intro) -> diary(reply, "oneahead.heads", "vid", vid,
                    "intro", intro ? "yes" : "no"));
            runner.setTextStoredSink(() -> diary(reply, "oneahead.text", "vid", p.videoId)); // CR-27
            runner.setTextScan(app.tikkamasalla.stremio.creditstext.CreditsTextJob.forJob(
                    p.url, ctx.getApplicationContext().getFilesDir(), ctx.getApplicationContext(),
                    job.getBoolean("creditsText", false), pace, sessionStartMs(),
                    new app.tikkamasalla.stremio.creditstext.CreditsTextJob.SessionClock() {
                        @Override public long startMs() { return sessionStartMs(); }
                    }));
            boolean wantBorrow = OneAheadGate.runBorrow(borrowOn(ctx));
            boolean wantDetect = OneAheadGate.runDetect(oneAheadOn(ctx));
            Log.i(TAG, "mode borrow=" + (wantBorrow ? "on" : "off") + " oneahead=" + (wantDetect ? "on" : "off") + " vid=" + p.videoId);
            p.borrowStop = job.getString("dWhy", "job-ended-first");

            // Cheap refusals first: the target link is not read for a refused or duration-less target.
            String earlyWord = OneAheadGate.decideTarget(OneAheadGate.jobRuns(borrowOn(ctx), oneAheadOn(ctx)) || creditsTextOn(ctx),
                    cr19TargetTypeAllowed(p.playing, p.type),
                    p.url, p.cached, p.trustedIntro, p.trustedCredits, false);
            if (earlyWord != null) {
                Log.i(TAG, "refuse " + earlyWord + " vid=" + p.videoId);
                diary(reply, "oneahead.refuse", "vid", p.videoId, "why", earlyWord);
                playingAudioNone(p, startedAt);
                return;
            }
            if (p.playing) {
                playingJob(ctx, p, runner, guard, pace, startedAt, reply, end);
                return;
            }

            // SP-91: runner keeps the read-held introGuard; early probes/refs use the governor+paced probe guard.
            if (p.sp91Early && p.playingAudio && p.pickMs > 0) {
                try { introGuard = sp91ProbeGuardForEarlyStart(baseIntro, p.pickMs, p.videoId); } catch (Throwable ignored) { }
            }
            final OneAheadPrewarm.Taken prewarm = readPrewarm(job);
            final boolean fastStoredTheme = p.playingAudio && p.fast && p.storedTheme;
            PlaybackGuard rawProbeGuard = playingProbeGuard(p.playingAudio, fastStoredTheme, guard, introGuard);
            final PlaybackGuard probeGuard = p.sp91Early && fastStoredTheme && p.pickMs > 0
                    ? sp91ProbeGuardForEarlyStart(rawProbeGuard, p.pickMs, p.videoId) : rawProbeGuard;
            final PlaybackGuard sp299ProbeGuard = (p.sp91Early && p.playingAudio && !fastStoredTheme && p.pickMs > 0)
                    ? sp299StartupProbeGuard(baseIntro, baseJobGuard, p.pickMs, p.videoId) : null;
            final PlaybackGuard proxyLateGuard = p.playingAudio ? introGuard : guard;
            final PlaybackGuard refBaseGuard = p.playingAudio ? introGuard : guard;
            MetaInfo meta = prewarm != null && prewarm.seasonIds != null && !prewarm.seasonIds.isEmpty()
                    && prewarm.runtimeSec > 0 ? new MetaInfo(prewarm.seasonIds, prewarm.runtimeSec, prewarm.metaName, prewarm.unairedIds)
                    : null;
            if (meta == null && p.sp91Early && p.playingAudio && p.sp91PrewarmActive) {
                meta = sp91AwaitPrewarmMeta(p.videoId, streamUrlHash(p.url), introGuard, SP91_META_WAIT_MS);
            }
            java.util.concurrent.FutureTask<MetaInfo> metaTask = null;
            if (meta == null) {
                if (fastStoredTheme && p.curDurSec > 0) {
                    metaTask = new java.util.concurrent.FutureTask<>(() -> fetchMeta(p));
                    Thread mt = new Thread(metaTask, "oneahead-meta");
                    mt.setDaemon(true);
                    mt.start();
                } else {
                    meta = fetchMeta(p);
                }
            }
            final java.util.concurrent.FutureTask<MetaInfo> metaTaskF = metaTask;
            try {
            List<String> seasonIds = meta == null ? null : meta.seasonIds;
            // Only prices the plan; the fetcher measures each file's own duration.
            // SP-77i: the catalogue runtime, unless the playing file's own length shows it is a wrong entry.
            double catalogueSec = meta != null ? meta.runtimeSec : 0;
            double duration = OneAheadGate.planRuntimeSec(catalogueSec, p.curDurSec);
            if (catalogueSec > 0 && duration > 0 && duration != catalogueSec) {
                Log.i(TAG, OneAheadGate.runtimeFixLine(catalogueSec, p.curDurSec, duration, p.videoId));
            }
            if (duration <= 0) {
                Log.i(TAG, "refuse no-duration vid=" + p.videoId);
                if (p.sp91Early) { try { end.putBoolean("sp91Retry", true); } catch (Throwable ignored) { } }
                playingAudioNone(p, startedAt);
                return;
            }
            p.metaDurSec = duration;

            // Both guards kept: stored-theme fast path probes under probeGuard (no 15 s hold),
            // other playing jobs under introGuard (PLAYING_INTRO instead of DETECTOR).
            long[] targetId = sp299ProbeGuard != null ? probeTarget(p.url, sp299ProbeGuard, pace)
                    : fastStoredTheme ? probeTarget(p.url, probeGuard, pace)
                    : probeTarget(p.url, introGuard, pace);
            if (seasonIds == null && metaTaskF != null && metaTaskF.isDone()) {
                try {
                    MetaInfo m = metaTaskF.get();
                    if (m != null) { meta = m; seasonIds = m.seasonIds; }
                } catch (Throwable ignored) { }
            }
            if (targetId == null) {
                end.putBoolean("unresolvable", true);
                String probeWhy = PROBE_WHY.get(), refuseWord = sp70RefuseWord(probeWhy);
                end.putString("probeWhy", probeWhy == null ? "" : probeWhy); // SP-70: the app retries a dead link, never a cancel
                Log.i(TAG, "refuse " + refuseWord + " vid=" + p.videoId + " why=" + probeWhy);
                if ("unresolvable".equals(refuseWord)) diary(reply, "oneahead.refuse", "vid", p.videoId, "why", "unresolvable", "probe", String.valueOf(probeWhy));
                playingAudioNone(p, startedAt);
                return;
            }
            // The target's own length, for the same-cut checks of the smaller-copy step. The catalogue
            // runtime is whole minutes: used as the target's length it made every same-cut copy fail the
            // 3 s check (device 2026-11-21: a 1547.012 s copy refused against a 25 minute runtime, so the
            // job read 1.15 GB of the 7 GB file instead). The playing file's length comes from the player;
            // a file not played yet states it in its header. Other episodes keep the runtime estimate.
            double targetDur = duration;
            String targetDurSrc = "runtime";
            if (p.playingAudio && p.curDurSec > 0) { targetDur = p.curDurSec; targetDurSrc = "player"; }
            if (p.videoId != null && p.videoId.equals(playVid) && targetId[0] > 0) {
                playSizeBytes = targetId[0];
                if (duration > 0 && !(playDurSec > 0)) playDurSec = duration;
            }
            OneAheadResult storedAudio = runner.results().load(p.videoId, targetId[0], targetId[1]);
            boolean hasAudio = storedAudio != null && !storedAudio.songOnly; // SP-354: a song alone leaves the credits to find
            // SP-323: a stored result with no opening leaves the playing episode its own intro search.
            if (hasAudio && OneAheadGate.introSearchReopens(p.playingAudio, p.trustedIntro, storedAudio)) {
                hasAudio = false;
                Log.i(TAG, "sp323 intro search reopens vid=" + p.videoId + " stored=no-intro");
            }
            boolean hasText = runner.texts().load(p.videoId, targetId[0], targetId[1]) != null;
            // A stored audio result no longer blocks the text scan, and a stored text result (or
            // trusted credits) is what ends a text-only job.
            boolean hasResult = OneAheadGate.resultsCover(borrowOn(ctx), oneAheadOn(ctx), creditsTextOn(ctx),
                    p.trustedCredits, hasAudio, hasText);
            String word = OneAheadGate.decideTarget(OneAheadGate.jobRuns(borrowOn(ctx), oneAheadOn(ctx)) || creditsTextOn(ctx), "series".equals(p.type),
                    p.url, p.cached, p.trustedIntro, p.trustedCredits, hasResult);
            if (word != null) {
                Log.i(TAG, "refuse " + word + " vid=" + p.videoId);
                diary(reply, "oneahead.refuse", "vid", p.videoId, "why", word);
                playingAudioNone(p, startedAt);
                return;
            }

            // The audio result for this file stands (it is never redone here): only the text scan is left.
            boolean deferBorrow = false;
            if (hasAudio) {
                p.borrowStop = "stored-result";
                wantBorrow = false;
                wantDetect = false;
            } else if ((fastStoredTheme || (p.sp91Early && p.playingAudio)) && wantDetect) {
                // Stored-theme fast path: the intro search must start at once, so borrowing
                // (chapter + donor audio reads) is deferred until after the fast pass instead
                // of dropped; the keepBorrowed fallback below still applies when detection fails.
                deferBorrow = true;
            }
            // Between online sources and audio detection: nothing else to run when it covers every missing type.
            // Deferred borrowing runs after runOnce (with the fetched meta and the job guard) so it never
            // delays the stored-theme fast-intro start and still respects playback holds during borrow reads.
            OneAheadBorrow.Run br = (wantBorrow && !deferBorrow) ? borrow(p, job, runner, meta, guard, pace) : null;
            List<OneAheadResult.Segment> borrowed = br == null ? new ArrayList<>() : br.segments;
            boolean weakIntro = br != null && br.weakIntro;
            if (!borrowed.isEmpty() && covers(borrowed, job.getBoolean("needIntro"), job.getBoolean("needCredits"), weakIntro)) {
                report(ctx, runner.keepBorrowed(p.videoId, p.metaId, targetId[0], targetId[1]), p, targetId, startedAt, reply, end);
                return;
            }

            // SP-288 trial (debug.oneahead.trial.atpick; unset/off = today): the neighbours are chosen and their links
            // asked now, before the player's length and language; both are checked before the job goes on with them.
            final String sp288Mode = sp288Mode();
            final String sp288Stored = p.playedAudioLang == null ? "" : p.playedAudioLang;
            final String[] sp288G = "off".equals(sp288Mode) ? null : sp299AtPickGuess(p.curAudioLang,
                    sp168SelectedRaw(p.videoId, streamUrlHash(p.url)), sp288Stored, p.remAudioLang, p.detAudioLang,
                    p.fileName, p.profileAudioLang);
            final String sp288Why = sp288G == null ? "off" : sp299AtPickAdmit(p.sp91Early, p.playingAudio, p.pickMs, wantDetect,
                    hasAudio, fastStoredTheme, p.curDurSec, seasonIds != null && !seasonIds.isEmpty(), sp288G[1]);
            final boolean sp288Early = sp288Why == null;
            if (sp288Early && "player".equals(sp288G[1])) {
                sp168Refresh(p); // what main does at its own choice
                if (p.playedAudioLang == null || p.playedAudioLang.isEmpty()) p.playedAudioLang = sp288G[0];
            }
            if (sp288Early && "copy-name".equals(sp288G[1])) p.playedAudioLang = sp288G[0];
            final String sp288Eff0 = sp288Early ? sp288Eff(p) : "";
            final double sp288Dur0 = duration;
            final int sp288Budget0 = sp288Early ? sp288BudgetLeft() : 0;
            final java.util.concurrent.atomic.AtomicLongArray sp288RefsDone = sp288Early ? new java.util.concurrent.atomic.AtomicLongArray(2) : null;
            final java.util.concurrent.CountDownLatch sp288DoneLatch = sp288Early ? new java.util.concurrent.CountDownLatch(1) : null;
            if (sp288G != null && p.playingAudio && p.sp91Early && p.pickMs > 0L) sp288StartWatch(p.videoId, p.pickMs);
            if (sp288G != null && p.playingAudio && !sp288Early) {
                Log.i(TAG, sp288TrialLine(sp288Mode, p.pickMs, 0, -1L, -1L, "no", sp288Why, sp288G) + " vid=" + p.videoId);
            }

            // Header duration only when detection runs and a stand-in could use it: no 4 MB
            // unpaced read on refused, solved, borrow-covered or text-only jobs (admission already passed).
            if (!sp288Early && wantDetect && !(p.playingAudio && p.curDurSec > 0)) {
                OneAheadPlanner.FileRef provisional = targetRef(p, targetId, targetDur, seasonIds);
                if (OneAheadProxy.eligible(provisional) || (p.sp91Early && p.playingAudio)) {
                    // SP-177: while the player opens this same file the probe's first byte takes seconds, and the
                    // player states the exact length before its first frame: the player's is taken once it plays.
                    final boolean race177 = SP177_ENABLED && p.sp91Early && p.playingAudio && p.pickMs > 0L;
                    final String url177 = p.url, vid177 = p.videoId;
                    final long hash177 = streamUrlHash(p.url), pick177 = p.pickMs;
                    final PlaybackGuard guard177 = sp299ProbeGuard != null ? sp299ProbeGuard : probeGuard;
                    // (TV 12-04: the playing flag works with the Port player too, so the probe is the late fallback for every player)
                    long delay177 = Math.max(0L, pick177 + SP177_PROBE_AFTER_PICK_MS - System.currentTimeMillis());
                    OneAheadProxyProbe.Probe[] own177 = new OneAheadProxyProbe.Probe[1];
                    double player177 = !race177 ? 0.0 : sp177Race(() -> probeRich(url177, guard177),
                            () -> sp177PlayerLength(vid177, hash177, pick177, sp91PlayerStarted(vid177, pick177), playerPlaying, sessionStartMs),
                            guard177::isCancelled, delay177, 50L, own177, m -> Log.i(TAG, m + " vid=" + vid177));
                    OneAheadProxyProbe.Probe own = race177 ? own177[0] : probeRich(p.url, probeGuard);
                    // the player answered first: only the length is read from 'own' below
                    if (player177 > 0) own = new OneAheadProxyProbe.Probe(0L, 0L, player177, null);
                    if (own != null && own.dur > 0) {
                        targetDur = own.dur;
                        targetDurSrc = player177 > 0 ? "player" : "header";
                        double refined = sp91PlanRuntime(catalogueSec, duration, own.dur, p.videoId);
                        if (refined > 0 && refined != duration) {
                            duration = refined;
                            p.metaDurSec = duration;
                        }
                    }
                }
            }
            if (!sp288Early) Log.i(TAG, "oneahead target length=" + Math.round(targetDur * 10.0) / 10.0 + " runtime="
                    + Math.round(duration) + " src=" + targetDurSrc + " vid=" + p.videoId);
            if (!wantDetect) {
                if (p.sp91Early && p.playingAudio && !sp91PlayerStarted(p.videoId, p.pickMs)) {
                    end.putBoolean("sp91SkipPlayLatch", true);
                    return;
                }
                // Text scan only (Fingerprint Lookahead off): no audio work at all, straight to the text scan.
                OneAheadRunner.Outcome text = OneAheadGate.runTextOnly(wantDetect, creditsTextOn(ctx))
                        ? runner.runTextOnly(targetRef(p, targetId, targetDur, seasonIds), p.metaId) : null;
                if (!borrowed.isEmpty()) {
                    report(ctx, runner.keepBorrowed(p.videoId, p.metaId, targetId[0], targetId[1]), p, targetId, startedAt, reply, end);
                } else if (text != null) {
                    report(ctx, text, p, targetId, startedAt, reply, end);
                } else {
                    report(ctx, new OneAheadRunner.Outcome(OneAheadRunner.Status.NO_TIMES, "borrow-empty", null, 0, 0), p, targetId, startedAt, reply, end);
                }
                return;
            }
            // SP-91 N2+S3: when neither player length nor header length is known yet, wait for
            // the player to report its exact length before choosing neighbours or stand-ins.
            if (!sp288Early && sp91NeedsPlayerLength(p.sp91Early, p.playingAudio, p.pickMs, targetDurSrc)) {
                if (!sp91AwaitPlayerForReads(p.videoId, p.pickMs, sp91ReadGuard)) {
                    playingAudioNone(p, startedAt);
                    return;
                }
                if (p.videoId != null && p.videoId.equals(playVid) && playDurSec > 0) {
                    targetDur = playDurSec;
                    targetDurSrc = "player";
                    double refined = sp91PlanRuntime(catalogueSec, duration, playDurSec, p.videoId);
                    if (refined > 0 && refined != duration) {
                        duration = refined;
                        p.metaDurSec = duration;
                    }
                }
            }
            final double refDuration = duration;
            register(urlByHash, p.url);
            if (p.rowName == null || p.rowName.isEmpty()) p.rowName = playingRowName(job, p, targetId[0]);
            if (!sp288Early) sp168Refresh(p); // SP-168: the language the player plays now is this job's played hint
            String wantLang = p.curAudioLang == null ? "" : p.curAudioLang;
            String heardLang = p.playedAudioLang == null ? "" : p.playedAudioLang;
            int wantChannels = p.curAudioChannels > 0 ? p.curAudioChannels : p.playedAudioChannels;
            // Opportunistic non-blocking read: if async meta finished since probe(), targetRef gets
            // the season list; if still in flight, targetRef keeps null seasonIds (finale=true, safe
            // direction) while startReferences awaits asyncMeta off the fast-intro critical path.
            if (seasonIds == null && metaTaskF != null && metaTaskF.isDone()) {
                try {
                    MetaInfo m = metaTaskF.get();
                    if (m != null) { meta = m; seasonIds = m.seasonIds; }
                } catch (Throwable ignored) { }
            }
            OneAheadPlanner.FileRef target = targetRef(p, targetId, targetDur, seasonIds);
            boolean dbOnly = p.hasIntro && p.hasCredits && !(p.trustedIntro && p.trustedCredits);
            final List<String> initialSeasonIds = seasonIds;
            final Set<String> initialUnairedIds = meta == null ? null : meta.unairedIds;
            final java.util.concurrent.FutureTask<MetaInfo> asyncMeta = metaTaskF;
            // SP-45: the runner's extra-episode resolver (reference planning only). The season list
            // comes from the same meta the reference planning used (async when still in flight);
            // each resolve reuses the planning helpers (smallReference with same-family first,
            // probeRef through the TorBox gate, smallNext with the run's guard and pace) and
            // publishes the gated entry, so the runner's gated fetch applies the duration check.
            final List<String> sp45Addons = queryAddons(p);
            final double sp45Dur = p.metaDurSec;
            final long sp45Pace = pace;
            // SP-87: the stream-list rows each neighbour's copy was picked from, kept for the job, so
            // a replacement copy needs no second question to the addons.
            final Map<String, List<String[]>> sp87Rows = new java.util.concurrent.ConcurrentHashMap<>();
            // SP-204d: the links this job found dead (the link answered, no copy behind it). Every reference probe
            // records; only the SP-87 replacement search reads it, so it never asks one link twice in a job.
            final java.util.Set<String> sp204dDead = java.util.concurrent.ConcurrentHashMap.newKeySet();
            runner.setSp45ExtraRef(new OneAheadRunner.Sp45ExtraRef() {
                private List<String> seasonIdsNow() {
                    List<String> s = initialSeasonIds;
                    if (s == null && asyncMeta != null && asyncMeta.isDone()) {
                        try {
                            MetaInfo m = asyncMeta.get();
                            if (m != null) s = m.seasonIds;
                        } catch (Throwable ignored) { }
                    }
                    return s;
                }
                private Set<String> unairedIdsNow() {
                    Set<String> u = initialUnairedIds;
                    if (u == null && asyncMeta != null && asyncMeta.isDone()) {
                        try {
                            MetaInfo m = asyncMeta.get();
                            if (m != null) u = m.unairedIds;
                        } catch (Throwable ignored) { }
                    }
                    return u;
                }
                @Override public String planExtra(java.util.List<String> refIds,
                                                  java.util.Set<String> deadIds, int extrasUsed) {
                    try {
                        return OneAheadSmallRef.planExtraRef(OneAheadGate.airedOnly(seasonIdsNow(), unairedIdsNow()),
                                p.videoId, refIds, deadIds, extrasUsed);
                    } catch (Throwable ignored) {
                        return null;
                    }
                }
                @Override public OneAheadPlanner.FileRef resolve(String episodeId) {
                    try {
                        if (refBaseGuard != null && refBaseGuard.isCancelled()) return null;
                        if (episodeId == null || episodeId.isEmpty() || !(sp45Dur > 0)) return null;
                        if (sp45Addons == null || sp45Addons.isEmpty()) return null;
                        List<String[]> rows = NextPrep.queryEpisodeStreams(p.type, episodeId, sp45Addons, NextPrep.REF_EARLY,
                                StreamRanker.sOnlyCachedDefault, line -> safeLog(line));
                        if (rows == null || rows.isEmpty()) return null;
                        sp87Rows.put(episodeId, rows);
                        String targetGroup = OneAheadGate.releaseGroup(p.fileName);
                        OneAheadSmallRef.Pick sp = smallReference(p, episodeId, rows,
                                OneAheadGate.pickReference(rows, targetGroup), targetGroup);
                        if (sp == null || sp.row == null) return null;
                        boolean finale = OneAheadGate.candidateFinale(episodeId, seasonIdsNow());
                        // Bounded head probe like the round-robin reference probing (per-probe
                        // timeout, socket aborts returning the TorBox permit), then the gated
                        // chain: the duration gate and the 40 MB/min ceiling still apply.
                        OneAheadSmallRef.Next nx = OneAheadSmallRef.resolve(sp, episodeId,
                                OneAheadGate.smallRefFloor(sp45Dur), sp45Dur,
                                OneAheadSmallRef.sp204dWrap(sp204dDead, false, url -> probeRef(url, refBaseGuard, sp45Pace)),
                                (row, id, gated) -> {
                                    register(urlByHash, row[0]);
                                    return new OneAheadSmallRef.Step(
                                            streamRef(p, episodeId, row[0], row[1], id, sp45Dur, finale),
                                            gated, id[0]);
                                },
                                m -> safeLog(m),
                                refBaseGuard == null ? null : refBaseGuard::isCancelled);
                        OneAheadSmallRef.Step first = nx == null ? null : nx.next();
                        if (first == null || first.ref == null) return null;
                        if (OneAheadSmallRef.exceedsCeiling(first.sizeBytes, sp45Dur)) return null;
                        runner.setSmallRef(episodeId, new OneAheadSmallRef.Entry(sp.rows, nx));
                        return first.ref;
                    } catch (Throwable ignored) {
                        return null;
                    }
                }
            });
            // SP-69a: replacement resolver for dropped refs (clip/truncated/dead) while the
            // search is still open. Same season list/query/pick/probeRef (TorBox-gated, SP-66
            // nets via smallReference) as SP-45, but a heavy copy the size rule refused is
            // allowed (bounded 240 s head read downstream, never a full-file read).
            runner.setSp69aReplaceRef(new OneAheadRunner.Sp69aReplaceRef() {
                private List<String> seasonIdsNow() {
                    List<String> s = initialSeasonIds;
                    if (s == null && asyncMeta != null && asyncMeta.isDone()) {
                        try {
                            MetaInfo m = asyncMeta.get();
                            if (m != null) s = m.seasonIds;
                        } catch (Throwable ignored) { }
                    }
                    return s;
                }
                @Override public String planExtra(java.util.List<String> refIds,
                                                  java.util.Set<String> droppedIds, int extrasUsed) {
                    try {
                        return OneAheadSmallRef.sp69aPlanReplace(seasonIdsNow(), p.videoId, refIds, droppedIds, extrasUsed);
                    } catch (Throwable ignored) {
                        return null;
                    }
                }
                @Override public OneAheadPlanner.FileRef resolve(String episodeId) {
                    try {
                        if (refBaseGuard != null && refBaseGuard.isCancelled()) return null;
                        if (episodeId == null || episodeId.isEmpty() || !(sp45Dur > 0)) return null;
                        if (sp45Addons == null || sp45Addons.isEmpty()) return null;
                        List<String[]> rows = NextPrep.queryEpisodeStreams(p.type, episodeId, sp45Addons, NextPrep.REF_EARLY,
                                StreamRanker.sOnlyCachedDefault, line -> safeLog(line));
                        if (rows == null || rows.isEmpty()) return null;
                        sp87Rows.put(episodeId, rows);
                        String targetGroup = OneAheadGate.releaseGroup(p.fileName);
                        OneAheadSmallRef.Pick sp = smallReference(p, episodeId, rows,
                                OneAheadGate.pickReference(rows, targetGroup), targetGroup);
                        if (sp == null || sp.row == null) return null;
                        boolean finale = OneAheadGate.candidateFinale(episodeId, seasonIdsNow());
                        OneAheadSmallRef.Next nx = OneAheadSmallRef.resolve(sp, episodeId,
                                OneAheadGate.smallRefFloor(sp45Dur), sp45Dur,
                                OneAheadSmallRef.sp204dWrap(sp204dDead, false, url -> probeRef(url, refBaseGuard, sp45Pace)),
                                (row, id, gated) -> {
                                    register(urlByHash, row[0]);
                                    return new OneAheadSmallRef.Step(
                                            streamRef(p, episodeId, row[0], row[1], id, sp45Dur, finale),
                                            gated, id[0]);
                                },
                                m -> safeLog(m),
                                refBaseGuard == null ? null : refBaseGuard::isCancelled);
                        OneAheadSmallRef.Step first = nx == null ? null : nx.next();
                        if (first == null || first.ref == null) return null;
                        // No setSmallRef: the replacement is a single bounded copy (heavy
                        // reads only its 240 s head downstream); a failed copy advances the
                        // runner's tried set to the next episode instead of falling back to
                        // another (possibly heavy FULL) row inside obtain.
                        return first.ref;
                    } catch (Throwable ignored) {
                        return null;
                    }
                }
            });
            // SP-87 slice 1: the runner's replacement-copy resolver. When every neighbour in hand
            // shares nothing with the playing episode, one is read again from another release
            // family. Same pick (SP-66 nets, every guard) and gated probe as the SP-45 resolver,
            // on the rows left once the dead copy's family is taken out; the new chain replaces
            // the episode's small-copy entry, so the runner's gated fetch reads it. The rows the
            // copy was picked from are read again from sp87Rows; the addons are asked only when
            // the copy is not among them. A copy of the playing file's own release group is
            // never replaced, and that is answered from the rows in hand alone.
            runner.setSp87ReplaceCopy(new OneAheadRunner.Sp87ReplaceCopy() {
                private List<String> seasonIdsNow() {
                    List<String> s = initialSeasonIds;
                    if (s == null && asyncMeta != null && asyncMeta.isDone()) {
                        try {
                            MetaInfo m = asyncMeta.get();
                            if (m != null) s = m.seasonIds;
                        } catch (Throwable ignored) { }
                    }
                    return s;
                }
                @Override public boolean ownGroup(String episodeId, long deadUrlHash) {
                    try {
                        if (episodeId == null) return false;
                        return OneAheadSmallRef.sp87OwnGroup(
                                OneAheadSmallRef.sp87DeadRow(sp87Rows.get(episodeId), deadUrlHash),
                                OneAheadGate.releaseGroup(p.fileName));
                    } catch (Throwable ignored) {
                        return false;
                    }
                }
                @Override public OneAheadPlanner.FileRef resolve(String episodeId, long deadUrlHash) {
                    return resolveInner(episodeId, deadUrlHash, false, "");
                }
                // SP-205: the same two questions with the run's decoded language; the replacement pick asks for it.
                @Override public OneAheadPlanner.FileRef resolve(String episodeId, long deadUrlHash, String wantLang) {
                    return resolveInner(episodeId, deadUrlHash, false, wantLang);
                }
                @Override public OneAheadPlanner.FileRef resolveUnreadable(String episodeId, long deadUrlHash, String wantLang) {
                    return resolveInner(episodeId, deadUrlHash, true, wantLang);
                }
                // SP-204b (review): a copy that could not be READ. Three differences from SP-87's question: the
                // own-group rule is not applied (a same-group copy is the picker's first choice, and one that
                // cannot be read is no neighbour); the refused family leaves the episode's rows for this job, so
                // SP-87 cannot pick it again later; the chain behind the new copy is capped.
                @Override public OneAheadPlanner.FileRef resolveUnreadable(String episodeId, long deadUrlHash) {
                    return resolveInner(episodeId, deadUrlHash, true, "");
                }
                private OneAheadPlanner.FileRef resolveInner(String episodeId, long deadUrlHash, boolean unreadable, String runWant) {
                    try {
                        if (refBaseGuard != null && refBaseGuard.isCancelled()) return null;
                        if (episodeId == null || episodeId.isEmpty() || !(sp45Dur > 0)) return null;
                        if (sp45Addons == null || sp45Addons.isEmpty()) return null;
                        String targetGroup = OneAheadGate.releaseGroup(p.fileName);
                        List<String[]> all = sp87Rows.get(episodeId);
                        String[] deadRow = OneAheadSmallRef.sp87DeadRow(all, deadUrlHash);
                        if (deadRow == null && unreadable) return null; // not among the rows in hand: its family is not known
                        if (deadRow == null) {
                            // Not among the rows in hand (a stored neighbour, a copy from a later
                            // answer): the one case that still asks the addons.
                            all = NextPrep.queryEpisodeStreams(p.type, episodeId, sp45Addons, NextPrep.REF_EARLY,
                                    StreamRanker.sOnlyCachedDefault, line -> safeLog(line));
                            if (all == null || all.isEmpty()) return null;
                            sp87Rows.put(episodeId, all);
                            deadRow = OneAheadSmallRef.sp87DeadRow(all, deadUrlHash);
                        }
                        if (!unreadable && OneAheadSmallRef.sp87OwnGroup(deadRow, targetGroup)) return null;
                        List<String[]> rows = OneAheadSmallRef.sp87OtherFamilyRows(all, deadRow);
                        if (rows.isEmpty()) return null;
                        if (unreadable) sp87Rows.put(episodeId, rows);
                        OneAheadSmallRef.Pick sp = smallReference(p, episodeId, rows,
                                OneAheadGate.pickReference(rows, targetGroup), targetGroup, runWant);
                        if (sp == null || sp.row == null) return null;
                        boolean finale = OneAheadGate.candidateFinale(episodeId, seasonIdsNow());
                        OneAheadSmallRef.Next nx = OneAheadSmallRef.resolve(sp, episodeId,
                                OneAheadGate.smallRefFloor(sp45Dur), sp45Dur,
                                OneAheadSmallRef.sp204dWrap(sp204dDead, true, url -> probeRef(url, refBaseGuard, sp45Pace)),
                                (row, id, gated) -> {
                                    register(urlByHash, row[0]);
                                    return new OneAheadSmallRef.Step(
                                            streamRef(p, episodeId, row[0], row[1], id, sp45Dur, finale),
                                            gated, id[0]);
                                },
                                m -> safeLog(m),
                                refBaseGuard == null ? null : refBaseGuard::isCancelled);
                        // SP-204b (review): behind a copy that could not be read, at most SP204_MAX_READ_FALLBACKS
                        // copies in all are probed (the uncapped chain of a layout-unknown pick could use up the
                        // job's TorBox request budget on one episode).
                        if (unreadable) nx = OneAheadSmallRef.capped(nx, OneAheadSmallRef.SP204_MAX_READ_FALLBACKS);
                        OneAheadSmallRef.Step first = nx == null ? null : nx.next();
                        if (first == null || first.ref == null) return null;
                        if (OneAheadSmallRef.exceedsCeiling(first.sizeBytes, sp45Dur)) return null;
                        runner.setSmallRef(episodeId, new OneAheadSmallRef.Entry(sp.rows, nx));
                        return first.ref;
                    } catch (Throwable ignored) {
                        return null;
                    }
                }
            });
            // SP-91: A5 stand-in starts at pick, A1 neighbour choice+resolve waits for pick+SP91_REFS_DELAY_MS
            // and pick-time prewarm lists (zero duplicate addon queries). Both overlap player startup.
            final java.util.concurrent.atomic.AtomicLong sp91StandinMs = new java.util.concurrent.atomic.AtomicLong(-1L);
            final java.util.concurrent.atomic.AtomicLong sp91RefsMs = new java.util.concurrent.atomic.AtomicLong(-1L);
            final java.util.concurrent.atomic.AtomicBoolean sp91Logged = new java.util.concurrent.atomic.AtomicBoolean(false);
            final Runnable sp91MaybeLog = () -> {
                long sm = sp91StandinMs.get(), rm = sp91RefsMs.get();
                if (sm >= 0L && rm >= 0L && sp91Logged.compareAndSet(false, true)) {
                    try { Log.i(TAG, sp91EarlyStartLine(sm, rm)); } catch (Throwable ignored) { }
                }
            };
            final PlaybackGuard refProbeBase = (sp288Early && sp299ProbeGuard != null) ? sp299ProbeGuard : refBaseGuard;
            final List<String> sp299EmittedNames = sp288Early ? java.util.Collections.synchronizedList(new ArrayList<>()) : null;
            final Map<Long, String> sp299NameByHash = sp288Early ? new ConcurrentHashMap<>() : null;
            final java.util.concurrent.atomic.AtomicBoolean sp299HasCachedFeat = sp288Early ? new java.util.concurrent.atomic.AtomicBoolean(false) : null;
            final java.util.concurrent.atomic.AtomicBoolean sp299EarlyProxyCancel = new java.util.concurrent.atomic.AtomicBoolean(false);
            final java.util.concurrent.atomic.AtomicReference<OneAheadProxyProbe.Result> sp299EarlyProxyRes = new java.util.concurrent.atomic.AtomicReference<>();
            final java.util.concurrent.CountDownLatch sp299EarlyProxyDone = (sp288Early && sp299ProbeGuard != null
                    && targetId[0] >= OneAheadProxy.TARGET_FLOOR_BYTES
                    && hasOtherStream(job.getStringArrayList("pUrls"), p.url))
                    ? new java.util.concurrent.CountDownLatch(1) : null;
            if (sp299EarlyProxyDone != null) {
                final double earlyPlanDur = duration;
                final boolean coldEarlyPx = "profile".equals(sp288G[1]) || "any".equals(sp288G[1]);
                final String earlyWantLang = coldEarlyPx ? "" : sp288Eff0;
                final OneAheadPlanner.FileRef earlyTargetSnap = target;
                final PlaybackGuard earlyProxyGuard = cancelableGuard(sp299ProbeGuard, sp299EarlyProxyCancel);
                Thread epT = new Thread(() -> {
                    try {
                        OneAheadProxyProbe.Result pre = sp299RunEarlyProxy(job, p, earlyTargetSnap, earlyPlanDur,
                                earlyWantLang, earlyProxyGuard, pace);
                        if (!sp299EarlyProxyCancel.get() && pre != null) sp299EarlyProxyRes.set(pre);
                    } catch (Throwable ignored) {
                    } finally {
                        sp299EarlyProxyDone.countDown();
                    }
                }, "oneahead-early-proxy");
                epT.setDaemon(true);
                epT.start();
            }
            List<OneAheadPlanner.FileRef> refs = startReferences(p.playingAudio, refProbeBase,
                    p.playingAudio ? PLAYING_ASYNC_REFS_MAX_WAIT_MS : ASYNC_REFS_MAX_WAIT_MS,
                    sp288Timed(sp288RefsDone, sp288DoneLatch, (IncrementalRefSupplier) (refGuard, sink) -> {
                if (refGuard.isCancelled()) return;
                List<String> refSeasonIds = initialSeasonIds;
                Set<String> refUnairedIds = initialUnairedIds;
                if (refSeasonIds == null && asyncMeta != null) {
                    try { MetaInfo m = asyncMeta.get(); if (m != null) { refSeasonIds = m.seasonIds; refUnairedIds = m.unairedIds; } }
                    catch (Throwable ignored) { }
                }
                if (refGuard.isCancelled()) return;
                OneAheadPrewarm.Taken refPrewarm = prewarm;
                if (p.sp91Early && p.playingAudio && p.pickMs > 0) {
                    refPrewarm = sp91AwaitPrewarmForRefs(p.videoId, streamUrlHash(p.url), p.pickMs,
                            prewarm, p.sp91PrewarmActive, refGuard);
                    if (refGuard.isCancelled()) return;
                    sp91RefsMs.set(Math.max(0L, System.currentTimeMillis() - p.pickMs));
                    sp91MaybeLog.run();
                    if (refSeasonIds == null && refPrewarm != null && refPrewarm.seasonIds != null && !refPrewarm.seasonIds.isEmpty()) {
                        refSeasonIds = refPrewarm.seasonIds;
                        refUnairedIds = refPrewarm.unairedIds;
                    }
                }
                List<Cand> cands = candidates(ctx, p, runner, refSeasonIds, refUnairedIds, urlByHash, refPrewarm);
                for (Cand c : cands) {
                    if (c.rows != null && c.gate != null && c.gate.episodeId != null) sp87Rows.put(c.gate.episodeId, c.rows);
                }
                if (refGuard.isCancelled()) return;
                String targetGroup = OneAheadGate.releaseGroup(p.fileName);
                List<OneAheadGate.Candidate> ordered = OneAheadGate.orderCandidates(gates(cands), targetGroup);
                List<OneAheadGate.Candidate> picks = OneAheadGate.capForPlanner(ordered, targetGroup);
                for (OneAheadGate.Candidate gc : ordered) if (!picks.contains(gc)) picks.add(gc);
                Map<String, Cand> byEpisode = new LinkedHashMap<>();
                for (Cand c : cands) if (!byEpisode.containsKey(c.gate.episodeId)) byEpisode.put(c.gate.episodeId, c);

                // SP-41w: preserve premiere / pinnedInHand invariant — earlier non-finale candidates
                // must settle (succeed or fail) before awaitMinRefs can release an early subset.
                int[] targetEpOrder = Detector.epOrder(p.videoId);
                List<String> earlierEps = new ArrayList<>();
                for (OneAheadGate.Candidate gc : picks) {
                    if (OneAheadGate.candidateFinale(gc.episodeId, refSeasonIds)) continue;
                    if (Detector.before(Detector.epOrder(gc.episodeId), targetEpOrder) && !earlierEps.contains(gc.episodeId)) {
                        earlierEps.add(gc.episodeId);
                    }
                }
                earlierEps.sort((a, b) -> {
                    int[] ea = Detector.epOrder(a), eb = Detector.epOrder(b);
                    if (Detector.before(ea, eb)) return -1;
                    if (Detector.before(eb, ea)) return 1;
                    return 0;
                });
                sink.setExpectedEarlier(earlierEps);

                final int[] emittedCount = {0};
                int cachedCount = 0;
                java.util.Set<String> publishedCached = new java.util.HashSet<>();
                List<OneAheadSmallRef.EpisodePick> toProbe = new ArrayList<>();
                final Map<String[], String> epByRow = new java.util.IdentityHashMap<>();
                final Map<String, Boolean> finaleByEp = new LinkedHashMap<>();
                String refRowName = p.rowName != null && !p.rowName.isEmpty() ? p.rowName
                        : (!p.playingAudio && p.fileName != null ? p.fileName : "");
                OneAheadGate.RefWant refWant = new OneAheadGate.RefWant(targetGroup, wantLang, wantChannels, refDuration, refRowName);
                long refFloor = OneAheadGate.smallRefFloor(refDuration);

                for (OneAheadGate.Candidate gc : picks) {
                    if (refGuard.isCancelled()) break;
                    Cand c = byEpisode.get(gc.episodeId);
                    if (c == null) continue;
                    boolean finale = OneAheadGate.candidateFinale(gc.episodeId, refSeasonIds);
                    finaleByEp.put(gc.episodeId, finale);
                    if (c.cachedFeat) {
                        boolean isEarliest = !earlierEps.isEmpty() && earlierEps.get(0).equals(gc.episodeId);
                        if (cachedCount < OneAheadPlanner.MAX_REFS || isEarliest) {
                            if (sp299HasCachedFeat != null) sp299HasCachedFeat.set(true);
                            if (sp299EmittedNames != null && gc.fileName != null) sp299EmittedNames.add(gc.fileName);
                            sink.publish(new OneAheadPlanner.FileRef(gc.episodeId, gc.episodeId,
                                    c.url == null ? 0 : OneAheadStores.urlHash(c.url), c.fSize, c.fHash, refDuration,
                                    OneAheadGate.containerOf(c.gate.fileName), finale, true, wantLang, wantChannels, 0,
                                    heardLang, p.remAudioLang, p.detAudioLang, p.profileAudioLang), null);
                            publishedCached.add(gc.episodeId);
                            cachedCount++;
                            emittedCount[0]++;
                        }
                        sink.markSettled(gc.episodeId);
                    } else if (c.small != null && c.small.row != null) {
                        epByRow.put(c.small.row, gc.episodeId);
                        if (c.small.alts != null) {
                            for (String[] ar : c.small.alts) if (ar != null) epByRow.put(ar, gc.episodeId);
                        }
                        toProbe.add(new OneAheadSmallRef.EpisodePick(gc.episodeId, c.small, refFloor, refWant));
                    } else if (c.url != null && !c.url.isEmpty()) {
                        String[] solo = new String[]{c.url, c.gate.fileName == null ? "" : c.gate.fileName,
                                "1", String.valueOf(Math.max(0L, c.gate.sizeBytes))};
                        epByRow.put(solo, gc.episodeId);
                        OneAheadSmallRef.Pick soloPick = new OneAheadSmallRef.Pick(
                                solo, new ArrayList<String[]>(), true, false, 1, 1, 1, "direct");
                        toProbe.add(new OneAheadSmallRef.EpisodePick(gc.episodeId, soloPick, refFloor, refWant));
                    } else {
                        sink.markSettled(gc.episodeId);
                    }
                }
                List<String> pinnedToProbe = preparePinnedToProbe(earlierEps, publishedCached, toProbe);
                if (!refGuard.isCancelled() && !toProbe.isEmpty()
                        && (cachedCount < OneAheadPlanner.MAX_REFS || !pinnedToProbe.isEmpty())) {
                    int needMin = Math.max(0, OneAheadPlanner.MIN_REFS - cachedCount);
                    int needMax = Math.max(0, OneAheadPlanner.MAX_REFS - cachedCount);
                    long probeCap = p.playingAudio ? PLAYING_ASYNC_REFS_MAX_WAIT_MS : ASYNC_REFS_MAX_WAIT_MS;
                    OneAheadSmallRef.probeRoundRobin(toProbe, OneAheadProxyProbe.MAX_PARALLEL,
                            needMin, needMax, OneAheadProxyProbe.PROBE_TIMEOUT_MS, probeCap,
                            OneAheadSmallRef.sp204dWrap(sp204dDead, false, url -> probeRef(url, refGuard, pace)),
                            OneAheadSmallRef.sp204dWrap(sp204dDead, false, url -> probeRef(url, refProbeBase, pace)),
                            (row, id, gated) -> {
                                String epId = epByRow.get(row);
                                if (epId == null) return null;
                                register(urlByHash, row[0]);
                                if (sp299NameByHash != null && row[0] != null && row[1] != null) {
                                    sp299NameByHash.put(OneAheadStores.urlHash(row[0]), row[1]);
                                }
                                boolean fin = Boolean.TRUE.equals(finaleByEp.get(epId));
                                return new OneAheadSmallRef.Step(
                                        streamRef(p, epId, row[0], row[1], id, refDuration, fin), gated, id[0]);
                            }, null, refGuard::isCancelled, refProbeBase::isCancelled, pinnedToProbe,
                            le -> {
                                // SP-204: today's pick keeps its remaining rows too (a copy without a usable audio track is replaced).
                                OneAheadSmallRef.Entry entry = OneAheadSmallRef.entryOf(le);
                                if (sp299EmittedNames != null && sp299NameByHash != null && le.step != null && le.step.ref != null) {
                                    String fn = sp299NameByHash.get(le.step.ref.urlHash);
                                    if (fn != null) sp299EmittedNames.add(fn);
                                }
                                sink.publish(le.step.ref, entry);
                                emittedCount[0]++;
                            },
                            epId -> sink.markSettled(epId),
                            m -> Log.i(TAG, m));
                }
                if (refGuard.isCancelled()) return;
                Log.i(TAG, (dbOnly ? "start reason=db-untrusted " : "start ") + "vid=" + p.videoId + " refs=" + emittedCount[0] + " pace=" + pace
                        + " audio=" + (wantLang.isEmpty() ? "-" : wantLang + "/" + p.curAudioChannels + "ch") + " audio-src=" + p.curAudioSource);
                diary(reply, "oneahead.start", "vid", p.videoId, "refs", String.valueOf(emittedCount[0]));
            }), (epId, entry) -> runner.setSmallRef(epId, entry));
            if (sp288Early) {
                // SP-288: the two length steps skipped above (SP-177 race, SP-91 N2 wait), unchanged, now behind the neighbours.
                // Review fixes: keep candidate dur/lang in locals until sp288Check passes (no race with startReferences),
                // wait for player start before checking language even when header length arrived first, await doneLatch before
                // snapshotting sp288Carry, restore playedAudioLang on mismatch/exception, and refresh channels on copy-name match.
                try {
                    double candTargetDur = targetDur;
                    double candDur = duration;
                    String candDurSrc = targetDurSrc;
                    final String url177 = p.url, vid177 = p.videoId;
                    final long hash177 = streamUrlHash(p.url), pick177 = p.pickMs;
                    final PlaybackGuard guard177 = probeGuard;
                    long delay177 = Math.max(0L, pick177 + SP177_PROBE_AFTER_PICK_MS - System.currentTimeMillis());
                    OneAheadProxyProbe.Probe[] own177 = new OneAheadProxyProbe.Probe[1];
                    double player177 = !SP177_ENABLED ? 0.0 : sp177Race(() -> probeRich(url177, guard177),
                            () -> sp177PlayerLength(vid177, hash177, pick177, sp91PlayerStarted(vid177, pick177), playerPlaying, sessionStartMs),
                            guard177::isCancelled, delay177, 50L, own177, m -> Log.i(TAG, m + " vid=" + vid177));
                    OneAheadProxyProbe.Probe own = SP177_ENABLED ? own177[0] : probeRich(p.url, probeGuard);
                    if (player177 > 0) own = new OneAheadProxyProbe.Probe(0L, 0L, player177, null);
                    if (own != null && own.dur > 0) {
                        candTargetDur = own.dur;
                        candDurSrc = player177 > 0 ? "player" : "header";
                        double refined = sp91PlanRuntime(catalogueSec, candDur, own.dur, p.videoId);
                        if (refined > 0 && refined != candDur) candDur = refined;
                    }
                    Log.i(TAG, "oneahead target length=" + Math.round(candTargetDur * 10.0) / 10.0 + " runtime="
                            + Math.round(candDur) + " src=" + candDurSrc + " vid=" + p.videoId);
                    boolean sp288Go = true;
                    if (sp91NeedsPlayerLength(p.sp91Early, p.playingAudio, p.pickMs, candDurSrc)
                            || !sp91PlayerStarted(p.videoId, p.pickMs)) {
                        sp288Go = sp91AwaitPlayerForReads(p.videoId, p.pickMs, sp91ReadGuard);
                        if (sp288Go && p.videoId != null && p.videoId.equals(playVid) && playDurSec > 0) {
                            candTargetDur = playDurSec;
                            candDurSrc = "player";
                            double refined = sp91PlanRuntime(catalogueSec, candDur, playDurSec, p.videoId);
                            if (refined > 0 && refined != candDur) candDur = refined;
                        }
                    }
                    boolean named288 = "copy-name".equals(sp288G[1]);
                    boolean cold299 = "profile".equals(sp288G[1]) || "any".equals(sp288G[1]);
                    String rawSel288 = sp288Go ? sp168SelectedRaw(p.videoId, streamUrlHash(p.url)) : "";
                    String sel288 = TrackChooser.normalize(rawSel288);
                    boolean selResolved299 = !sel288.isEmpty();
                    // SP-299 R2: wait for player audio track selection before validating cold "profile"/"any"
                    // guesses or adopting an early stand-in, so an unarrived selection never falls back to profile.
                    if (sp288Go && cold299 && sel288.isEmpty()) {
                        if (!sp91PlayerStarted(p.videoId, p.pickMs)) {
                            sp288Go = sp91AwaitPlayerForReads(p.videoId, p.pickMs, sp91ReadGuard);
                        }
                        if (sp288Go) {
                            sp114AwaitSelectedLang(p.videoId, SP114_LANG_WAIT_MS, sp91ReadGuard,
                                    streamUrlHash(p.url), p.profileAudioLang);
                            if (sp91ReadGuard != null && sp91ReadGuard.isCancelled()) {
                                sp288Go = false;
                            } else {
                                rawSel288 = sp168SelectedRaw(p.videoId, streamUrlHash(p.url));
                                sel288 = TrackChooser.normalize(rawSel288);
                                selResolved299 = true;
                            }
                        }
                    }
                    String played1 = named288 ? sp288G[0] : sp168PlayedHint(sp288Stored, rawSel288, true);
                    String eff1 = sp288Eff(p.curAudioLang, played1, p.remAudioLang, p.detAudioLang, p.profileAudioLang);
                    if (sp288Go && cold299 && !String.valueOf(sp288Eff0).equals(String.valueOf(eff1))
                            && sp288DoneLatch != null && sp288DoneLatch.getCount() > 0L) {
                        try { sp288DoneLatch.await(1500L, java.util.concurrent.TimeUnit.MILLISECONDS); }
                        catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                    }
                    boolean refsDone299 = sp288DoneLatch != null && sp288DoneLatch.getCount() == 0L;
                    boolean cachedFeat299 = sp299HasCachedFeat != null && sp299HasCachedFeat.get();
                    List<String> emittedSnap299 = null;
                    if (sp299EmittedNames != null) {
                        synchronized (sp299EmittedNames) { emittedSnap299 = new ArrayList<>(sp299EmittedNames); }
                    }
                    String why288 = !sp288Go ? "cancelled" : sp299CheckRefs(sp288Dur0, candDur, sp288Eff0, eff1,
                            sp288G[1], sp288G[0], sel288, selResolved299, refsDone299, cachedFeat299, emittedSnap299, sp87Rows);
                    long now288 = System.currentTimeMillis(), done288 = sp288RefsDone.get(0);
                    int links288 = Math.max(0, sp288Budget0 - (done288 > 0L ? (int) sp288RefsDone.get(1) : sp288BudgetLeft()));
                    Log.i(TAG, sp288TrialLine(sp288Mode, p.pickMs, links288, done288 > 0L ? done288 - p.pickMs : -1L,
                            now288 - p.pickMs, why288 == null ? "yes" : "cancelled".equals(why288) ? "cancelled" : "no", why288, sp288G)
                            + " vid=" + p.videoId);
                    if (why288 != null) {
                        sp299EarlyProxyCancel.set(true);
                        closeReferences(refs);
                        p.playedAudioLang = sp288Stored;
                        if (sp288DoneLatch != null) {
                            try { sp288DoneLatch.await(1500L, java.util.concurrent.TimeUnit.MILLISECONDS); }
                            catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                        }
                        if (sp299EarlyProxyDone != null) {
                            try { sp299EarlyProxyDone.await(1500L, java.util.concurrent.TimeUnit.MILLISECONDS); }
                            catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                        }
                        if (sp288Go) { // re-run exactly as today, with what is left of this play's 16
                            sp288Carry(p.videoId, streamUrlHash(p.url), sp288BudgetLeft(), System.currentTimeMillis());
                            end.putBoolean("sp91Retry", true);
                        }
                        playingAudioNone(p, startedAt);
                        return;
                    }
                    targetDur = candTargetDur;
                    duration = candDur;
                    targetDurSrc = candDurSrc;
                    p.metaDurSec = duration;
                    if (sp288Go) sp168Refresh(p); // refresh channels/played hint on confirmed handover too
                    target = targetRef(p, targetId, targetDur, seasonIds);
                } catch (RuntimeException | Error ex288) {
                    sp299EarlyProxyCancel.set(true);
                    if (sp299EarlyProxyDone != null && sp299EarlyProxyDone.getCount() > 0L) {
                        try { sp299EarlyProxyDone.await(250L, java.util.concurrent.TimeUnit.MILLISECONDS); }
                        catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                    }
                    closeReferences(refs);
                    p.playedAudioLang = sp288Stored;
                    throw ex288;
                }
            }
            runner.setDeferTextScan(true);
            if (p.playingAudio && !p.hasIntro && !p.trustedIntro) {
                OneAheadThemes.sp309PrewarmAsync(storeDir(ctx), p.metaId, p.videoId, guard, pace);
            }
            // Deferred same-episode proxy query (see addProxy): the app thread skipped the addon
            // query for an unknown-size playing target; run it here now that the probe fixed the size.
            // After startReferences so the refs resolve concurrently (SP-41g: self-only bundle counts as no rows).
            if (p.playingAudio && p.sizeBytes <= 0
                    && targetId[0] >= OneAheadProxy.TARGET_FLOOR_BYTES
                    && !hasOtherStream(job.getStringArrayList("pUrls"), p.url)) {
                try {
                    p.sizeBytes = targetId[0];
                    double safeMetaDur = OneAheadGate.refAnchorDurationSec(duration, targetDur);
                    p.metaDurSec = safeMetaDur > 0 ? safeMetaDur : duration;
                    addProxy(job, p, null);
                } catch (Throwable ignored) { /* proxy is optional */ }
            }
            OneAheadRunner.Outcome o;
            try {
                // SP-31d: every playing-audio job probes with the fast split (500 ms + background
                // to the cap) so the fast search starts at once on the target instead of waiting
                // for the probe decision (Ergo E2 waited 19 s on the sequential path). Next-episode
                // jobs keep the full-cap sequential path (no fast search to delay).
                boolean useSplit = p.playingAudio;
                long proxyCapMs = useSplit ? OneAheadProxyProbe.FAST_THEME_PROBE_CAP_MS : OneAheadProxyProbe.PROBE_CAP_MS;
                long proxyGraceMs = useSplit ? 0L : OneAheadProxyProbe.GRACE_MS;
                int proxyStopAfter = 1;
                // The split (fast) path needs the runner and both guards for the late handover;
                // the full-cap sequential path probes under probeGuard only (no background).
                if (p.sp91Early && p.playingAudio && p.pickMs > 0) {
                    sp91StandinMs.set(Math.max(0L, System.currentTimeMillis() - p.pickMs));
                    sp91MaybeLog.run();
                }
                List<OneAheadPlanner.FileRef> proxyRows = null;
                if (sp299EarlyProxyDone != null && useSplit) {
                    proxyRows = sp299AdoptEarlyProxy(runner, job, p, target, targetDur, wantLang,
                            urlByHash, sp299EarlyProxyDone, sp299EarlyProxyCancel, sp299EarlyProxyRes);
                }
                if (proxyRows == null) {
                    proxyRows = useSplit
                            ? proxyRefs(runner, job, p, target, targetDur, wantLang,
                                    probeGuard, proxyLateGuard, pace, urlByHash, proxyCapMs, proxyGraceMs, proxyStopAfter)
                            : proxyRefs(job, p, target, targetDur, wantLang,
                                    probeGuard, pace, urlByHash, proxyCapMs, proxyGraceMs, proxyStopAfter);
                    OneAheadProxyProbe.Result sp76PxRes = takeLastProxyResult();
                    if (!useSplit && sp76PxRes != null) runner.setSp76ProbeResult(sp76PxRes);
                }
                if (p.sp91Early && p.playingAudio && p.pickMs > 0) {
                    if (!sp91AwaitPlayerForReads(p.videoId, p.pickMs, sp91ReadGuard)) {
                        o = new OneAheadRunner.Outcome(OneAheadRunner.Status.NO_TIMES, "cancelled", null, 0, 0);
                    } else {
                        if ("runtime".equals(targetDurSrc) && p.videoId != null && p.videoId.equals(playVid) && playDurSec > 0) {
                            targetDur = playDurSec;
                            targetDurSrc = "player";
                            double refreshed = sp91PlanRuntime(catalogueSec, duration, playDurSec, p.videoId);
                            if (refreshed > 0) {
                                duration = refreshed;
                                p.metaDurSec = refreshed;
                            }
                            target = targetRef(p, targetId, targetDur, seasonIds);
                        }
                        // SP-114: the stand-in is chosen now: it must carry the language the player plays.
                        String sel114 = sp114AwaitSelectedLang(p.videoId, SP114_LANG_WAIT_MS, sp91ReadGuard, streamUrlHash(p.url), p.profileAudioLang);
                        String hint168 = sp168Played(p, ""); // SP-168: it may have arrived after the target and the rows were built
                        if (!hint168.isEmpty()) {
                            if (!hint168.equals(target.playedLang == null ? "" : target.playedLang)) target = target.withPlayed(hint168);
                            sp168Restamp(proxyRows, hint168);
                            sp168Restamp(refs, hint168); // (review) neighbours resolved before the hint arrived
                        }
                        if (!sel114.isEmpty() && !sel114.equals(TrackChooser.normalize(target.language))) target = target.withLanguage(sel114);
                        runner.setPlanRuntimeSec(duration);
                        o = runner.runOnce(target, refs, p.metaId, proxyRows);
                    }
                } else {
                    runner.setPlanRuntimeSec(duration);
                    o = runner.runOnce(target, refs, p.metaId, proxyRows);
                }
            } finally {
                sp299EarlyProxyCancel.set(true);
                if (sp299EarlyProxyDone != null && sp299EarlyProxyDone.getCount() > 0L) {
                    try { sp299EarlyProxyDone.await(250L, java.util.concurrent.TimeUnit.MILLISECONDS); }
                    catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
                closeReferences(refs);
            }
            // BORROW-2: a deferred borrow is only the fallback of a detection that found nothing.
            if (deferBorrow && wantBorrow) p.borrowStop = o.status == OneAheadRunner.Status.DONE ? "detection-found-times" : "cancelled";
            if (deferBorrow && wantBorrow && o.status != OneAheadRunner.Status.DONE
                    && !"cancelled".equals(o.reason) && !guard.isCancelled()) {
                MetaInfo borrowMeta = meta;
                if (borrowMeta == null && asyncMeta != null) {
                    try { if (asyncMeta.isDone()) borrowMeta = asyncMeta.get(); }
                    catch (Throwable ignored) { }
                }
                OneAheadBorrow.Run br2 = wantBorrow ? borrow(p, job, runner, borrowMeta, guard, pace) : null;
                if (br2 != null) { br = br2; borrowed = br2.segments; weakIntro = br2.weakIntro; }
            }
            String preReason = o.reason == null ? "" : o.reason;
            boolean canTheme = o.status == OneAheadRunner.Status.DONE
                    || (o.status == OneAheadRunner.Status.REFUSED && "NO_REFS".equals(preReason))
                    || (o.status == OneAheadRunner.Status.NO_TIMES
                        && ("refs-lost".equals(preReason) || preReason.startsWith("refs-lost:")
                            || "no-segments".equals(preReason)));
            if (o.status != OneAheadRunner.Status.DONE && !borrowed.isEmpty() && !"cancelled".equals(o.reason)) {
                o = runner.keepBorrowed(p.videoId, p.metaId, targetId[0], targetId[1]);
            }
            // Theme-song backup: only a type the audio run did not find, never an override.
            if (canTheme) o = OneAheadThemes.maybeFill(storeDir(ctx), p.videoId, p.metaId, p.url,
                    p.hasIntro, p.hasCredits, targetId[0], targetId[1],
                    runner, o, guard, pace);
            // SP-75 P2 live-action locate: the theme song inside the playing episode head,
            // auto-skipped from a Plex match only (PlayingMemo handover downstream of report).
            // SP-202: with a next-episode job of this show waiting for the single worker the locate step is
            // left out, and one that is already reading steps aside (its guard then reads cancelled).
            boolean sp202Next = p.playingAudio && sp63NextQueued(p.videoId);
            if (canTheme && sp202SkipLocate(p.playingAudio, sp202Next)) Log.i(TAG, "sp202 locate skipped vid=" + p.videoId + " why=next-queued");
            else if (canTheme && p.playingAudio) o = OneAheadSp75.maybeLocateAndSkip(
                    storeDir(ctx) == null ? null : new File(storeDir(ctx), "themes"),
                    p.videoId, p.metaId, p.url, targetId[0], targetId[1], targetDur, playPosSec,
                    () -> playPosSec,
                    p.hasIntro || p.trustedIntro, runner, o, sp202YieldGuard(guard, p.videoId), pace);
            if (canTheme && p.playingAudio && !p.hasIntro && !p.trustedIntro) {
                o = OneAheadThemes.sp309LocateIfMissing(storeDir(ctx), p.videoId, p.metaId, p.url,
                        targetId[0], targetId[1], targetDur, playPosSec, () -> playPosSec,
                        false, runner, o, guard, pace);
            }
            report(ctx, o, p, targetId, startedAt, reply, end);
            if (end.getString("extra") != null) {
                diary(reply, "oneahead.audio", "vid", p.videoId, "extra", end.getString("extra"),
                        "urlHash", String.valueOf(end.getLong("urlHash")));
            }
            // SP-202: a next-episode job of this show waits for the single worker: this episode's credits text
            // scan goes behind it (the app queues it as a playing text job with the same result rules).
            boolean pendingText = runner.hasPendingTextScan();
            boolean allowText = shouldRunPendingText(o, guard.isCancelled());
            boolean creditsSoon = PlayingChecks.creditsSoon(playPosSec, targetDur); // CR-27: no time for the next episode's job first
            if (sp202DeferText(p.playingAudio, pendingText && allowText && !creditsSoon,
                    sp202NextEpisodeQueued(p.videoId))) {
                end.putBoolean("sp202TextDeferred", true);
                Log.i(TAG, "sp202 text deferred vid=" + p.videoId + " why=next-queued");
            } else if (allowText) {
                boolean ranPending = pendingText && runner.runPendingTextScan() > 0;
                boolean postTextAvailable = ranPending || runner.texts().load(p.videoId, targetId[0], targetId[1]) != null;
                int deliver = cr19DeliverTextAction(pendingText, o.status == OneAheadRunner.Status.DONE, postTextAvailable);
                if (deliver == CR19_DELIVER_REPORT) report(ctx, o, p, targetId, startedAt, reply, end);
                else if (deliver == CR19_DELIVER_TEXT_ONLY) textOnlyResult(ctx, p, targetId, end);
            }
            } finally {
                if (metaTaskF != null && !metaTaskF.isDone()) metaTaskF.cancel(true);
            }
        } catch (Throwable t) {
            // Fail soft: no times, one log line, never a crash into playback.
            Log.w(TAG, "failed " + OneAheadGate.safeReason(t) + " vid=" + p.videoId);
            playingAudioNone(p, startedAt);
        } finally {
            if (p.borrowStop != null && borrowOn(ctx)) Log.i(TAG, OneAheadGate.borrowNoneLine(p.videoId,
                    p.playing ? "playing-episode" : p.borrowStop));
            // SP-41l CFX: an actually-cancelled run reports it, so the app may retry next poll
            // (capped); refusals and NO_TIMES never set it. The guards are stateless factories,
            // so a fresh guard reads the same live cancel state the run just saw.
            try {
                PlaybackGuard g = p.playing ? guardForPlaying(ctx, p.videoId, p.url) : guardForJob(ctx, p.videoId, streamUrlHash(p.url));
                if ((sp91CancelGuard != null && sp91CancelGuard.isCancelled())
                        || (playingAudioGuard != null && playingAudioGuard.isCancelled())
                        || g.isCancelled()) end.putBoolean("cancelled", true);
                if (sp91CancelGuard instanceof Sp91EarlyGuard && ((Sp91EarlyGuard) sp91CancelGuard).sp91Opening() && end.getBoolean("cancelled")) end.putBoolean("sp91EarlyCancel", true);
            } catch (Throwable ignored) { }
        }
    }

    /**
     * Whether the deferred credits-text scan should still run after the theme-song step:
     * false when cancelled or when a non-detector credits segment (theme or borrowed)
     * already stands (text yields to those). When themes found only the opening (or
     * nothing), credits are still missing so the text scan runs.
     */
    static boolean shouldRunPendingText(OneAheadRunner.Outcome o, boolean cancelled) {
        if (cancelled) return false;
        if (o != null && o.status == OneAheadRunner.Status.DONE
                && o.result != null && o.result.segments != null) {
            for (OneAheadResult.Segment s : o.result.segments) {
                if ("credits".equals(s.type) && !OneAheadResult.SOURCE.equals(s.source)) return false;
            }
        }
        return true;
    }

    static final int CR19_DELIVER_NONE = 0;
    static final int CR19_DELIVER_REPORT = 1;
    static final int CR19_DELIVER_TEXT_ONLY = 2;

    /** CR-19: post-runOnce text delivery action (avoids double report on DONE while keeping textOnlyResult on NO_REFS/NO_TIMES). */
    static int cr19DeliverTextAction(boolean pendingText, boolean doneStatus, boolean hasText) {
        if (!hasText) return CR19_DELIVER_NONE;
        if (doneStatus) return pendingText ? CR19_DELIVER_REPORT : CR19_DELIVER_NONE;
        return CR19_DELIVER_TEXT_ONLY;
    }

    /** CR-19: text-only playing jobs allow movies; audio and next-episode jobs stay series-only. */
    static boolean cr19TargetTypeAllowed(boolean playingTextOnly, String type) {
        return playingTextOnly || "series".equals(type);
    }

    /** CR-19: true when a ranked ending-song (ED) clip for this episode is stored locally (zero network). */
    static boolean hasStoredEndingTheme(File storeDir, String metaId, String videoId) {
        try {
            File dir = storeDir == null || videoId == null || videoId.isEmpty() ? null : new File(storeDir, "themes");
            if (dir == null || !dir.isDirectory()) return false;
            OneAheadThemes.setThemeIdDir(dir);
            String eff = metaId != null && (metaId.startsWith("kitsu:") || metaId.startsWith("tt")) ? metaId : PlayingChecks.metaIdOf(videoId);
            String kitsu = OneAheadThemes.kitsuOf(eff, videoId);
            int[] ids = kitsu.isEmpty() ? OneAheadThemes.themeIdsOf(eff, videoId) : null;
            int mal = ids == null || ids.length < 1 ? 0 : ids[0];
            int ep = kitsu.isEmpty() && mal <= 0 ? 0 : OneAheadThemes.themeEpisodeOf(videoId, ids);
            File idsFile = new File(dir, "ids.json");
            if (ep <= 0 || !idsFile.isFile()) return false;
            JSONObject hit = new JSONObject(new String(java.nio.file.Files.readAllBytes(idsFile.toPath()), "UTF-8"))
                    .optJSONObject(kitsu.isEmpty() ? "mal:" + mal : "kitsu:" + kitsu);
            String slug = hit == null ? "" : hit.optString("slug", "");
            if (slug.isEmpty() || !new File(dir, slug + ".manifest.json").isFile()) return false;
            OneAheadThemeStore.Show show = new OneAheadThemeStore(dir).show(slug, new PlaybackGuard() {
                @Override public boolean shouldPause() { return false; }
                @Override public boolean isCancelled() { return true; }
            }, new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(0L, 0L, null));
            if (show == null || show.themes.isEmpty()) return false;
            List<OneAheadThemeMatcher.Theme> themes = new ArrayList<>();
            for (OneAheadThemeStore.Entry e : show.themes) themes.add(e.theme());
            int n = 0;
            for (OneAheadThemeMatcher.Theme t : OneAheadThemeMatcher.rank(themes, ep, "ED")) {
                if (n++ >= OneAheadThemeMatcher.MAX_CAND) break;
                OneAheadThemeStore.Entry e = OneAheadThemeStore.entryFor(t, show.themes);
                if (e == null) continue;
                String b = slug + "-" + e.slug;
                File tfp = new File(dir, b + ".tfp"), f32 = new File(dir, b + ".f32"), jm = new File(dir, b + ".json");
                if ((tfp.isFile() && tfp.length() > 0) || (f32.isFile() && f32.length() > 0 && jm.isFile() && jm.length() > 0)) return true;
            }
        } catch (Throwable ignored) { }
        return false;
    }

    /**
     * Worker process: the text scan of the file that is PLAYING now. No meta fetch (the player's own
     * duration prices it), no audio work, no references. The stored result is mark-only; a result already
     * stored for this exact file ends the job before any frame is read.
     */
    private static void playingJob(Context ctx, Pending p, OneAheadRunner runner, PlaybackGuard guard, long pace,
                                   long startedAt, android.os.Messenger reply, android.os.Bundle end) {
        double duration = p.curDurSec;
        if (!(duration > 0)) { Log.i(TAG, "refuse no-duration vid=" + p.videoId); return; }
        p.metaDurSec = duration;
        long[] targetId = probeTarget(p.url, guard, pace);
        if (targetId == null) { Log.i(TAG, "refuse " + sp70RefuseWord(PROBE_WHY.get()) + " vid=" + p.videoId); return; }
        if (p.videoId != null && p.videoId.equals(playVid) && targetId[0] > 0) {
            playSizeBytes = targetId[0];
            playDurSec = duration;
        }
        if (runner.texts().load(p.videoId, targetId[0], targetId[1]) != null) {
            Log.i(TAG, "refuse has-result vid=" + p.videoId);
            diary(reply, "oneahead.refuse", "vid", p.videoId, "why", "has-result");
            return;
        }
        Log.i(TAG, "playing-job start vid=" + p.videoId + " dur=" + (long) duration + " pace=" + pace);
        diary(reply, "playing.start", "vid", p.videoId);
        if (p.sp202TextAuto) Log.i(TAG, "sp202 text job vid=" + p.videoId + " from=audio-job");
        OneAheadRunner.Outcome o = p.sp202TextAuto
                ? runner.runTextOnly(targetRef(p, targetId, duration, null), p.metaId, false)
                : runner.runTextOnly(targetRef(p, targetId, duration, null), p.metaId, true);
        report(ctx, o, p, targetId, startedAt, reply, end);
    }

    /** Worker copy of the playing stream's URL hash (0 = unknown); never holds or logs a URL. */
    private static volatile long playUrlHash;

    /** Non-zero hash of a non-empty stream URL, or 0 when absent. */
    static long streamUrlHash(String url) {
        if (url == null || url.isEmpty()) return 0L;
        long h = OneAheadStores.urlHash(url);
        return h == 0L ? 1L : h;
    }

    /**
     * Same-episode stream-switch cancel check: returns "stream-changed" when the viewer stays on
     * the same videoId but switches to another known stream URL; null when the same stream is
     * re-opened, either stream is unknown, or the videoId differs (handled by PlayingChecks).
     */
    static String playingStreamCancelReason(String jobVid, long jobUrlHash, String curVid, long curUrlHash) {
        if (jobVid == null || jobVid.isEmpty() || curVid == null || !jobVid.equals(curVid)) return null;
        if (jobUrlHash != 0L && curUrlHash != 0L && jobUrlHash != curUrlHash) return "stream-changed";
        return null;
    }

    /**
     * SP-54b: the viewer is still on the run's file (same episode, same known stream): an
     * already-stored early result then survives a cancel. Anything else (file switch, unknown
     * stream, another episode, no playback yet) deletes the provisional result, so a later
     * open re-runs (EarlyGuardReview 4b). Pure; the worker and the tests read the same statics.
     */
    static boolean sp54bViewerOnFile(String videoId, long urlHash) {
        if (videoId == null || videoId.isEmpty() || !videoId.equals(playVid)) return false;
        return urlHash != 0L && urlHash == playUrlHash;
    }

    /**
     * The playing scan's guard: the shared job guard plus the cancel rules that only apply to it (the
     * video changed, the stream changed within the same video, the player session is gone, under a
     * minute left). Polled like every guard.
     */
    private static PlaybackGuard guardForPlaying(Context ctx, final String jobVid) {
        return guardForPlaying(ctx, jobVid, "");
    }

    static PlaybackGuard guardForPlaying(Context ctx, final String jobVid, final String jobUrl) {
        final PlaybackGuard base = guardForJob(ctx, jobVid);
        final long jobUrlHash = streamUrlHash(jobUrl);
        return new PlaybackGuard() {
            private boolean logged;
            @Override public boolean shouldPause() { return base.shouldPause(); }
            @Override public boolean isCancelled() {
                if (base.isCancelled()) return true;
                long now = System.currentTimeMillis();
                long since = playGoneSinceMs;
                String why = PlayingChecks.cancelReason(jobVid, playVid, internalActive || extActive,
                        since == 0L ? 0L : now - since, playPosSec, playDurSec);
                if (why == null) why = playingStreamCancelReason(jobVid, jobUrlHash, playVid, playUrlHash);
                if (why == null) return false;
                if (!logged) {
                    logged = true;
                    try { Log.i(TAG, "playing-job cancel reason=" + why + " vid=" + jobVid); } catch (Throwable ignored) { }
                }
                return true;
            }
        };
    }

    /** The external hand-off carries a text credits start only when the guard allows it to skip by itself. */
    private static app.tikkamasalla.stremio.creditstext.CreditsTextStore.TextResult autoOnly(
            app.tikkamasalla.stremio.creditstext.CreditsTextStore.TextResult tr) {
        return tr == null || !tr.found || tr.autoOk() ? tr : null;
    }

    /** A reference episode's stream file as the runner sees it (identity from the head probe, languages from the job). */
    private static OneAheadPlanner.FileRef streamRef(Pending p, String episodeId, String url, String fileName,
                                                     long[] id, double duration, boolean finale) {
        sp168Refresh(p);
        String wantLang = p.curAudioLang == null ? "" : p.curAudioLang;
        String heardLang = p.playedAudioLang == null ? "" : p.playedAudioLang;
        int wantChannels = p.curAudioChannels > 0 ? p.curAudioChannels : p.playedAudioChannels;
        return new OneAheadPlanner.FileRef(episodeId, episodeId, OneAheadStores.urlHash(url), id[0], id[1], duration,
                OneAheadGate.containerOf(fileName), finale, false, wantLang, wantChannels, -1,
                heardLang, p.remAudioLang, p.detAudioLang, p.profileAudioLang);
    }

    /** The rows of one small-copy choice in order, each resolved (link probed) only when it is asked for; the last may be today's pick. */
    private static OneAheadSmallRef.Next smallNext(Pending p, OneAheadSmallRef.Pick pick, String episodeId, double duration,
                                                   boolean finale, PlaybackGuard guard, long pace, Map<Long, String> urlByHash) {
        return OneAheadSmallRef.resolve(pick, episodeId, OneAheadGate.smallRefFloor(duration), duration,
                url -> probe(url, guard, pace),
                (row, id, gated) -> {
                    register(urlByHash, row[0]);
                    return new OneAheadSmallRef.Step(streamRef(p, episodeId, row[0], row[1], id, duration, finale), gated, id[0]);
                }, m -> Log.i(TAG, m), guard == null ? null : guard::isCancelled);
    }

    /** The target episode's file as the runner sees it (identity from the head probe, languages from the job). */
    private static OneAheadPlanner.FileRef targetRef(Pending p, long[] targetId, double duration, List<String> seasonIds) {
        sp168Refresh(p);
        String wantLang = p.curAudioLang == null ? "" : p.curAudioLang;
        String heardLang = p.playedAudioLang == null ? "" : p.playedAudioLang;
        int wantChannels = p.curAudioChannels > 0 ? p.curAudioChannels : p.playedAudioChannels;
        return new OneAheadPlanner.FileRef(p.videoId, p.videoId,
                OneAheadStores.urlHash(p.url), targetId[0], targetId[1], duration,
                OneAheadGate.containerOf(p.fileName), OneAheadGate.isFinale(p.videoId, seasonIds),
                false, wantLang, wantChannels, -1,
                heardLang, p.remAudioLang, p.detAudioLang, p.profileAudioLang);
    }

    /** SP-76s: hands the probe Result out of the sequential proxyRefs overload without changing its call shape. */
    private static final ThreadLocal<OneAheadProxyProbe.Result> LAST_PROXY_RESULT = new ThreadLocal<>();

    private static OneAheadProxyProbe.Result takeLastProxyResult() {
        OneAheadProxyProbe.Result r = LAST_PROXY_RESULT.get();
        LAST_PROXY_RESULT.remove();
        return r;
    }

    /** SP-299: at-pick stand-in header pre-probe during stream open / HDMI frame-rate switch. */
    private static OneAheadProxyProbe.Result sp299RunEarlyProxy(android.os.Bundle job, Pending p,
            OneAheadPlanner.FileRef target, double planDurSec, String wantLang,
            PlaybackGuard guard, long pace) {
        try {
            ArrayList<String> urls = job.getStringArrayList("pUrls");
            ArrayList<String> names = job.getStringArrayList("pNames");
            ArrayList<String> sizes = job.getStringArrayList("pSizes");
            if (urls == null || urls.isEmpty() || target == null || !OneAheadProxy.eligible(target)) return null;
            String[] us = new String[urls.size()];
            long[] sz = new long[us.length];
            String[] nameArr = new String[us.length];
            for (int i = 0; i < us.length; i++) {
                String u = urls.get(i);
                us[i] = u == null || u.length() == 0 || !OneAheadGate.isDirectHttp(u) ? null : u;
                try { sz[i] = sizes != null && i < sizes.size() ? Long.parseLong(sizes.get(i).trim()) : 0; } catch (Throwable bad) { sz[i] = 0; }
                nameArr[i] = names != null && i < names.size() && names.get(i) != null ? names.get(i) : "";
            }
            OneAheadGate.RefWant sp66w = new OneAheadGate.RefWant("", wantLang, 0, planDurSec);
            String hint = p.fileName == null ? "" : p.fileName;
            for (int i = 0; i < us.length; i++) {
                if (us[i] == null || us[i].equals(p.url)) continue;
                if (OneAheadSmallRef.sp66PrefilterRefuse(
                        new String[]{us[i], nameArr[i], "1", String.valueOf(sz[i])}, sp66w, hint) != null) {
                    us[i] = null;
                }
            }
            int[] wantEp = OneAheadSmallRef.episodeOf(p.videoId);
            return OneAheadProxyProbe.runPreProbe(us, sz, nameArr, wantEp[0], wantEp[1], planDurSec,
                    p.url, target.fileSize, target.headHash, wantLang,
                    u -> probeRich(u, guard), System::currentTimeMillis,
                    guard::isCancelled, m -> Log.i(TAG, m), OneAheadProxyProbe.PROBE_CAP_MS, 1);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** SP-299: validates pre-probed stand-in rows against exact ExoPlayer targetDur; returns null to fall back. */
    private static List<OneAheadPlanner.FileRef> sp299AdoptEarlyProxy(OneAheadRunner runner, android.os.Bundle job,
            Pending p, OneAheadPlanner.FileRef target, double exactTargetDur, String wantLang,
            Map<Long, String> urlByHash, java.util.concurrent.CountDownLatch done,
            java.util.concurrent.atomic.AtomicBoolean cancel,
            java.util.concurrent.atomic.AtomicReference<OneAheadProxyProbe.Result> resBox) {
        try {
            try { done.await(OneAheadProxyProbe.FAST_THEME_PROBE_CAP_MS, java.util.concurrent.TimeUnit.MILLISECONDS); }
            catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            cancel.set(true);
            if (done.getCount() > 0L) {
                try { done.await(250L, java.util.concurrent.TimeUnit.MILLISECONDS); }
                catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
            OneAheadProxyProbe.Result pre = resBox.get();
            if (pre == null || pre.rows.isEmpty()) return null;
            String probeWant = OneAheadRunner.fastWantLang(target, p.curAudioSource);
            OneAheadProxyProbe.Result filtered = OneAheadProxyProbe.filterPreProbed(
                    pre, exactTargetDur, target.fileSize, target.headHash, probeWant, m -> Log.i(TAG, m));
            if (filtered.chosen < 0) return null;
            ArrayList<String> names = job.getStringArrayList("pNames");
            final String playGroup = OneAheadGate.releaseGroup(p.fileName);
            List<OneAheadPlanner.FileRef> out = java.util.Collections.synchronizedList(new ArrayList<>());
            java.util.Set<Long> seen = new java.util.HashSet<>();
            for (OneAheadProxyProbe.Row r : filtered.rows) {
                if (r == null || r.url == null) continue;
                String fn = names != null && r.index >= 0 && r.index < names.size() && names.get(r.index) != null
                        ? names.get(r.index) : "";
                register(urlByHash, r.url);
                OneAheadPlanner.FileRef rowRef = new OneAheadPlanner.FileRef(target.episodeId, target.videoId,
                        OneAheadStores.urlHash(r.url), r.size, r.headHash, r.self ? exactTargetDur : r.dur,
                        OneAheadGate.containerOf(fn), target.finale, true, wantLang, target.channels(), -1,
                        sp168Played(p, target.playedLang), p.remAudioLang, p.detAudioLang, p.profileAudioLang);
                if (!r.self && (r.otherLang || (r.probedLang != null && !r.probedLang.isEmpty()))) {
                    rowRef = rowRef.withStandInLang(r.otherLang, r.probedLang);
                }
                if (!r.self) {
                    rowRef = rowRef.withStandInInfo(r.langs, !playGroup.isEmpty() && OneAheadGate.sameFamily(fn, playGroup));
                }
                if (seen.add(rowRef.urlHash)) out.add(rowRef);
            }
            OneAheadPlanner.FileRef chosen = OneAheadProxy.pick(target, out);
            if (chosen == null) return null;
            boolean chosenCapped = false;
            for (OneAheadProxyProbe.Row r : filtered.rows) {
                if (r != null && !r.self && r.index == filtered.chosen) { chosenCapped = r.capped; break; }
            }
            if (!chosenCapped && chosen.durationSec > 0 && exactTargetDur > 0) {
                chosenCapped = OneAheadProxy.isCappedGap(chosen.durationSec, exactTargetDur);
            }
            if (!sp299ShouldAdoptEarlyProxy(chosen.otherLang, chosenCapped, pre.started, pre.candidates)) return null;
            if (runner != null) runner.setSp76ProbeResult(filtered);
            Log.i(TAG, "sp299 early-proxy hit chosen_mb=" + ((chosen.fileSize + 500_000L) / 1_000_000L)
                    + " ms=" + pre.ms + " vid=" + p.videoId);
            proxyDecision(target, out, filtered, false, true);
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Same-episode proxy candidates as probed FileRefs (no new addon request, head probe only). */
    private static List<OneAheadPlanner.FileRef> proxyRefs(OneAheadRunner runner, android.os.Bundle job, Pending p,
            OneAheadPlanner.FileRef target, double duration, String wantLang,
            PlaybackGuard probeGuard, PlaybackGuard jobGuard, long pace, Map<Long, String> urlByHash,
            long capMs, long graceMs, int stopAfterWanted) {
        LAST_PROXY_RESULT.remove();
        if (runner != null) runner.setSp76ProbeResult(null);
        List<OneAheadPlanner.FileRef> out = java.util.Collections.synchronizedList(new ArrayList<>());
        try {
            ArrayList<String> urls = job.getStringArrayList("pUrls");
            ArrayList<String> names = job.getStringArrayList("pNames");
            ArrayList<String> sizes = job.getStringArrayList("pSizes");
            if (urls == null || urls.isEmpty()) { proxyDecision(target, out); return out; }
            String[] us = new String[urls.size()];
            long[] sz = new long[us.length];
            for (int i = 0; i < us.length; i++) {
                String u = urls.get(i);
                us[i] = u == null || u.length() == 0 || !OneAheadGate.isDirectHttp(u) ? null : u;
                try { sz[i] = sizes != null && i < sizes.size() ? Long.parseLong(sizes.get(i).trim()) : 0; } catch (Throwable bad) { sz[i] = 0; }
            }
            if (!OneAheadProxy.eligible(target)) {
                Log.i(TAG, "oneahead proxy probes skipped reason=not-eligible rows=" + us.length);
                for (int i = 0; i < us.length; i++) if (us[i] != null && !us[i].equals(p.url)) us[i] = null;
            }
            String[] nameArr = new String[us.length];
            for (int i = 0; i < us.length; i++) {
                nameArr[i] = names != null && i < names.size() && names.get(i) != null ? names.get(i) : "";
            }
            // SP-66 first net for stand-ins: clip rows never spend a probe (their duration
            // net is the SP-50 gate downstream). The target's own row is never filtered.
            int sp66p = 0;
            double sp66Dur = OneAheadGate.refAnchorDurationSec(p.metaDurSec, duration);
            OneAheadGate.RefWant sp66w = new OneAheadGate.RefWant("", wantLang, 0, sp66Dur > 0 ? sp66Dur : duration);
            String hint = p.fileName == null ? "" : p.fileName;
            for (int i = 0; i < us.length; i++) {
                if (us[i] == null || us[i].equals(p.url)) continue;
                String net = OneAheadSmallRef.sp66PrefilterRefuse(
                        new String[]{us[i], nameArr[i], "1", String.valueOf(sz[i])}, sp66w, hint);
                if (net == null) continue;
                Log.i(TAG, OneAheadSmallRef.sp66Line("standin", net, -1, sz[i],
                        OneAheadSmallRef.sp66SizeWant(sp66w), "skip"));
                us[i] = null;
                sp66p++;
            }
            Log.i(TAG, OneAheadSmallRef.sp66PrefilterLine(sp66p, sp66p));
            int[] wantEp = OneAheadSmallRef.episodeOf(p.videoId);
            String probeWant = OneAheadRunner.fastWantLang(target, p.curAudioSource);
            final java.util.Set<Long> seen = java.util.Collections.synchronizedSet(new java.util.HashSet<>());
            final String playGroup = OneAheadGate.releaseGroup(p.fileName);
            java.util.function.Function<OneAheadProxyProbe.Row, OneAheadPlanner.FileRef> toRef = r -> {
                String fn = names != null && r.index < names.size() && names.get(r.index) != null ? names.get(r.index) : "";
                register(urlByHash, r.url);
                OneAheadPlanner.FileRef rowRef = new OneAheadPlanner.FileRef(target.episodeId, target.videoId,
                        OneAheadStores.urlHash(r.url), r.size, r.headHash, r.self ? duration : 0,
                        OneAheadGate.containerOf(fn), target.finale, true, wantLang, target.channels(), -1,
                        sp168Played(p, target.playedLang), p.remAudioLang, p.detAudioLang, p.profileAudioLang);
                // SP-50 (binding guard 3): carry the probed duration into the FileRef so every path
                // sees the real duration. Unknown stays 0 (today's behaviour); known durations let
                // the 3 s filter and the exact-first sort fire in fastPass/tryProxy.
                if (!r.self && r.dur > 0) {
                    rowRef = new OneAheadPlanner.FileRef(rowRef.episodeId, rowRef.videoId, rowRef.urlHash,
                            rowRef.fileSize, rowRef.headHash, r.dur, rowRef.container,
                            rowRef.finale, rowRef.cached, rowRef.language, rowRef.channels(),
                            rowRef.estimatedFullBytes, rowRef.playedLang, rowRef.remembered,
                            rowRef.detectorLang, rowRef.profileLang);
                }
                if (!r.self && (r.otherLang || (r.probedLang != null && !r.probedLang.isEmpty()))) {
                    rowRef = rowRef.withStandInLang(r.otherLang, r.probedLang);
                }
                if (!r.self) rowRef = rowRef.withStandInInfo(r.langs, !playGroup.isEmpty() && OneAheadGate.sameFamily(fn, playGroup));
                return rowRef;
            };
            boolean fastPath = capMs < OneAheadProxyProbe.PROBE_CAP_MS;
            if (!fastPath) {
                OneAheadProxyProbe.Result res = OneAheadProxyProbe.run(us, sz, nameArr,
                        wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], duration,
                        p.url, target.fileSize, target.headHash, probeWant,
                        u -> probeRich(u, probeGuard, p.playingAudio), System::currentTimeMillis, probeGuard::isCancelled, m -> Log.i(TAG, m),
                        capMs, graceMs, stopAfterWanted);
                List<Integer> resIdx = new ArrayList<>();
                for (OneAheadProxyProbe.Row c : res.rows) resIdx.add(c.index);
                long[] probedSz = new long[us.length];
                for (OneAheadProxyProbe.Row c : res.rows) if (c.index >= 0 && c.index < probedSz.length) probedSz[c.index] = c.size;
                for (int idx : OneAheadProxy.orderBySource(p.fileName, nameArr, probedSz, resIdx)) {
                    OneAheadProxyProbe.Row r = null;
                    for (OneAheadProxyProbe.Row c : res.rows) if (c.index == idx) { r = c; break; }
                    if (r == null) continue;
                    OneAheadPlanner.FileRef rf = toRef.apply(r);
                    if (seen.add(rf.urlHash)) out.add(rf);
                }
                LAST_PROXY_RESULT.set(res);
                if (runner != null) { runner.setLateProbes(null); runner.setSp76ProbeResult(res); }
                proxyDecision(target, out, res, jobGuard != null && jobGuard.isCancelled(), false);
                return out;
            }
            final String epId = p.videoId == null ? "" : p.videoId;
            OneAheadProxyProbe.Split split = OneAheadProxyProbe.runSplit(us, sz, nameArr,
                    wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], duration,
                    p.url, target.fileSize, target.headHash, probeWant,
                    u -> probeRich(u, probeGuard, p.playingAudio), u -> probeRich(u, p.playingAudio ? sp349NoPause(jobGuard) : jobGuard, p.playingAudio),
                    System::currentTimeMillis, probeGuard::isCancelled, jobGuard::isCancelled, m -> Log.i(TAG, m),
                    capMs, graceMs, stopAfterWanted, epId, rw -> {
                        try {
                            if (rw == null || rw.self) return;
                            OneAheadProxyProbe.Late lateCk = null;
                            // cutoff/target/cancelled checked below via captured late; drop after tryProxy entry.
                            OneAheadPlanner.FileRef rf = toRef.apply(rw);
                            synchronized (out) {
                                // Dedup by url hash; re-filter other-lang (and capped-band) rows when any exact wanted row is present.
                                boolean rwCapped = rw.capped;
                                boolean anyWant = false;
                                for (OneAheadPlanner.FileRef e : out) if (e != null && !e.sameFile(target) && !e.otherLang
                                        && !OneAheadProxy.isCappedGap(e.durationSec, target.durationSec)) { anyWant = true; break; }
                                if (!rw.otherLang && !rwCapped) anyWant = true;
                                if (anyWant) {
                                    java.util.Iterator<OneAheadPlanner.FileRef> it = out.iterator();
                                    while (it.hasNext()) { OneAheadPlanner.FileRef e = it.next(); if (e != null && !e.sameFile(target)
                                            && (e.otherLang || OneAheadProxy.isCappedGap(e.durationSec, target.durationSec))) it.remove(); }
                                    if (rw.otherLang || rwCapped) return;
                                }
                                if (!seen.add(rf.urlHash)) return;
                                out.add(rf);
                            }
                        } catch (Throwable ignored) { }
                    });
            OneAheadProxyProbe.Result fastRes = split.fast;
            OneAheadProxyProbe.Late late = split.late;
            // SP-31: the background mutates fastRes.rows after the split; convert from a copy
            // taken under the result monitor, never the live rows.
            List<OneAheadProxyProbe.Row> fastRows;
            synchronized (fastRes) { fastRows = new ArrayList<>(fastRes.rows); }
            List<Integer> resIdx = new ArrayList<>();
            for (OneAheadProxyProbe.Row c : fastRows) resIdx.add(c.index);
            long[] probedSz = new long[us.length];
            for (OneAheadProxyProbe.Row c : fastRows) if (c.index >= 0 && c.index < probedSz.length) probedSz[c.index] = c.size;
            for (int idx : OneAheadProxy.orderBySource(p.fileName, nameArr, probedSz, resIdx)) {
                OneAheadProxyProbe.Row r = null;
                for (OneAheadProxyProbe.Row c : fastRows) if (c.index == idx) { r = c; break; }
                if (r == null) continue;
                OneAheadPlanner.FileRef rf = toRef.apply(r);
                if (seen.add(rf.urlHash)) out.add(rf);
            }
            // Late handler needs cutoff/target guard: wrap seen/out checks with late state.
            LAST_PROXY_RESULT.set(fastRes);
            if (runner != null) { runner.setLateProbes(late); runner.setSp76ProbeResult(fastRes); }
            // SP-31: decide on a copy taken under the out monitor; the late handler keeps
            // appending to (and filtering) the live list while this line runs.
            List<OneAheadPlanner.FileRef> proxySnap;
            synchronized (out) { proxySnap = new ArrayList<>(out); }
            proxyDecision(target, proxySnap, fastRes, jobGuard != null && jobGuard.isCancelled(), false);
            if (late != null) {
                final OneAheadPlanner.FileRef fTarget = target;
                final List<OneAheadPlanner.FileRef> fOut = out;
                final OneAheadProxyProbe.Result fRes = fastRes;
                Thread watcher = new Thread(() -> {
                    try {
                        late.await(OneAheadProxyProbe.PROBE_CAP_MS + 2000L);
                        boolean cancelled = jobGuard != null && jobGuard.isCancelled();
                        List<OneAheadPlanner.FileRef> finalSnap;
                        synchronized (fOut) { finalSnap = new ArrayList<>(fOut); }
                        proxyDecision(fTarget, finalSnap, fRes, cancelled, true);
                    } catch (Throwable ignored) { }
                }, "proxy-decision-final");
                watcher.setDaemon(true);
                watcher.start();
            }
            // Late rows after the runner's gate snapshot are dropped: the background checks late.cutoff.
        } catch (Throwable ignored) { }
        return out;
    }

    /**
     * Full-cap sequential probe path (no SP-31 background): probes under probeGuard only, so it
     * takes neither the runner (no late handle to publish) nor the job guard (nothing outlives
     * the call). The caller selects this overload exactly when capMs is the full probe cap, so
     * the split path below always runs sequentially here with both handles absent.
     */
    private static List<OneAheadPlanner.FileRef> proxyRefs(android.os.Bundle job, Pending p,
            OneAheadPlanner.FileRef target, double duration, String wantLang,
            PlaybackGuard probeGuard, long pace, Map<Long, String> urlByHash,
            long capMs, long graceMs, int stopAfterWanted) {
        return proxyRefs((OneAheadRunner) null, job, p, target, duration, wantLang, probeGuard, null, pace,
                urlByHash, capMs, graceMs, stopAfterWanted);
    }

    /** One decision line per job: what the proxy rule picked (or why not) and the window bytes it saves. */
    private static void proxyDecision(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> rows) {
        proxyDecision(target, rows, null, false, false);
    }

    /** Provisional/final decision with real reason (never "no copies" when candidates existed). */
    private static void proxyDecision(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> rows,
                                      OneAheadProxyProbe.Result res, boolean cancelled, boolean isFinal) {
        try {
            OneAheadPlanner.FileRef chosen = OneAheadProxy.pick(target, rows);
            long saved = chosen == null ? 0 : OneAheadProxy.savedBytes(target, chosen);
            String reason;
            if (chosen != null) reason = "ok";
            else if (!OneAheadProxy.eligible(target)) reason = "not-eligible";
            else if (cancelled) reason = "cancelled";
            else if (res != null && res.started > 0 && res.probes <= 0) reason = "probe-timeout";
            else if (res != null && res.started <= 0
                    && (res.identityFiltered + res.unsupportedFiltered + res.prefiltered) > 0) reason = "all-filtered";
            else reason = "none-usable";
            int tried = 0;
            if (rows != null && target != null) for (OneAheadPlanner.FileRef r : rows) if (r != null && !r.sameFile(target)) tried++;
            Log.i(TAG, "proxy decision" + (isFinal ? " final" : "") + " target_mb=" + (target == null ? 0 : (target.fileSize + 500_000L) / 1_000_000L)
                    + " chosen_mb=" + (chosen == null ? "none" : String.valueOf((chosen.fileSize + 500_000L) / 1_000_000L))
                    + " saved_mb=" + saved / 1_000_000L + " reason=" + reason + " tried=" + tried);
        } catch (Throwable ignored) { /* log only */ }
    }

    private static void report(Context ctx, OneAheadRunner.Outcome o, Pending p, long[] targetId, long startedAt,
                               android.os.Messenger reply, android.os.Bundle end) {
        long secs = (System.currentTimeMillis() - startedAt) / 1000L;
        // SP-41l CFX: an actually-cancelled run reports it, so the app may retry next poll (capped);
        // refusals and NO_TIMES never set it.
        if (o != null && "cancelled".equals(o.reason)) end.putBoolean("cancelled", true);
        if (targetId != null && targetId.length >= 2 && targetId[0] > 0) {
            end.putLong("targetSize", targetId[0]);
            end.putLong("targetHash", targetId[1]);
            double dd = o != null && o.result != null && o.result.fileDurationSec > 0 ? o.result.fileDurationSec
                    : p.metaDurSec > 0 ? p.metaDurSec : p.curDurSec;
            if (dd > 0) end.putDouble("targetDur", dd);
        }
        if (o.status == OneAheadRunner.Status.DONE) {
            List<OneAheadShow.Seg> segs = OneAheadShow.fromResult(o.result);
            // The text scan's CREDITS START rides the hand-off with the audio ranges:
            // Vimu merges nothing itself, it consumes one credits range like any detector range.
            try {
                OneAheadShow.TextMerged merged = handoffWithText(segs,
                        autoOnly(textResultsFor(ctx, p.videoId == null ? "" : p.videoId, targetId[0], targetId[1])),
                        o.result.fileDurationSec);
                segs = merged.segs;
                if (merged.log != null) Log.i(TAG, merged.log + " vid=" + p.videoId);
            } catch (Throwable ignored) {
                // The hand-off stays audio-only.
            }
            end.putString("extra", OneAheadShow.encode(targetId[0], targetId[1],
                    o.result.fileDurationSec, segs));
            end.putLong("urlHash", OneAheadStores.urlHash(p.url));
            if (p.playingAudio) Log.i(TAG, "playing-job audio result vid=" + p.videoId
                    + " intro=" + segRange(segs, "OP") + " credits=" + segRange(segs, "credits")
                    + " ms=" + (System.currentTimeMillis() - startedAt) + " " + deliveryWord(p, segs));
            Log.i(TAG, "done vid=" + p.videoId + " segs=" + o.result.segments.size()
                    + " bytes=" + o.bytesFetched + " secs=" + secs);
            diary(reply, "oneahead.done", "vid", p.videoId, "segs", String.valueOf(o.result.segments.size()),
                    "bytes", String.valueOf(o.bytesFetched), "secs", String.valueOf(secs));
        } else if (o.status == OneAheadRunner.Status.REFUSED) {
            Log.i(TAG, "refuse " + o.reason + " vid=" + p.videoId + " bytes=" + o.bytesFetched + " secs=" + secs);
            diary(reply, "oneahead.refuse", "vid", p.videoId, "why", o.reason);
        } else {
            Log.i(TAG, "notimes vid=" + p.videoId + " reason=" + o.reason
                    + " bytes=" + o.bytesFetched + " secs=" + secs);
            diary(reply, "oneahead.notimes", "vid", p.videoId, "why", o.reason);
        }
        if (o.status != OneAheadRunner.Status.DONE) {
            // Read the stored text outcome first: the log line must not claim credits=none
            // before the text result that rode this run has been looked at.
            textOnlyResult(ctx, p, targetId, end);
            if (p.playingAudio) Log.i(TAG, "playing-job audio result vid=" + p.videoId
                    + " intro=none credits=" + (end.getBoolean("hasTextResult") ? "text" : "none")
                    + " ms=" + (System.currentTimeMillis() - startedAt) + " too-late");
        }
    }

    /** "12.0-53.5" for the first segment of a label ("OP" is the intro), or "none". */
    private static String segRange(List<OneAheadShow.Seg> segs, String label) {
        if (segs != null) for (OneAheadShow.Seg s : segs) {
            if (label.equals(s.label)) return String.format(java.util.Locale.US, "%.1f-%.1f", s.start, s.end);
        }
        return "none";
    }

    /** Delivered when this episode still plays and its intro (if any) has not been passed; credits always count as delivered. */
    private static String deliveryWord(Pending p, List<OneAheadShow.Seg> segs) {
        boolean hasIntro = false, hasCredits = false;
        double introEnd = 0;
        if (segs != null) for (OneAheadShow.Seg s : segs) {
            if ("OP".equals(s.label) && !hasIntro) { hasIntro = true; introEnd = s.end; }
            else if ("credits".equals(s.label)) hasCredits = true;
        }
        return PlayingChecks.deliveryWord(p.videoId != null && p.videoId.equals(playVid),
                playPosSec, hasIntro, introEnd, hasCredits);
    }

    /**
     * The credits-text start (and any stored audio ranges) for a run that ended without a detector
     * answer: a text-only job, a text fallback, an audio failure. Like a detector answer it goes
     * into the end bundle: "extra" for an external launch, and "hasTextResult" so a session already
     * playing the episode reads the store again. Never throws.
     */
    private static void textOnlyResult(Context ctx, Pending p, long[] targetId, android.os.Bundle end) {
        try {
            String vid = p.videoId == null ? "" : p.videoId;
            app.tikkamasalla.stremio.creditstext.CreditsTextStore.TextResult tr =
                    textResultsFor(ctx, vid, targetId[0], targetId[1]);
            if (tr == null || !(tr.found || tr.previewFound)) return;
            end.putBoolean("hasTextResult", true);
            // An audio result stored earlier for this exact file (never redone by a text-only job).
            OneAheadResult stored = resultsFor(ctx, vid, targetId[0], targetId[1]);
            double dur = stored != null && stored.fileDurationSec > 0 ? stored.fileDurationSec : p.metaDurSec;
            OneAheadShow.TextMerged merged = handoffWithText(OneAheadShow.fromResult(stored), autoOnly(tr), dur);
            if (merged.segs.isEmpty() || !(dur > 0)) return;
            end.putString("extra", OneAheadShow.encode(targetId[0], targetId[1], dur, merged.segs));
            end.putLong("urlHash", OneAheadStores.urlHash(p.url));
            if (merged.log != null) Log.i(TAG, merged.log + " vid=" + vid);
        } catch (Throwable ignored) {
            // The text result is still read at playback from the store.
        }
    }

    /**
     * The hand-off ranges with the text scan's credits start merged. Text never replaces a credits
     * range a detector did not produce (borrowed, theme), never stretches a detector's bounded end
     * to end-of-file, and adds a range of its own only when sanity would keep it. Pure.
     */
    static OneAheadShow.TextMerged handoffWithText(List<OneAheadShow.Seg> segs,
            app.tikkamasalla.stremio.creditstext.CreditsTextStore.TextResult tr, double durationSec) {
        List<OneAheadShow.Seg> in = segs == null ? new ArrayList<OneAheadShow.Seg>() : segs;
        if (tr == null || !tr.found || !(durationSec > 0)) return new OneAheadShow.TextMerged(in, null);
        OneAheadShow.Seg audio = null;
        for (OneAheadShow.Seg s : in) {
            if (!"credits".equals(s.label)) continue;
            if (!OneAheadResult.SOURCE.equals(s.source)) return new OneAheadShow.TextMerged(in, null);
            if (audio == null) audio = s;
        }
        if (audio == null && OneAheadGate.textCredits(false, 0, 0, tr.startSec, durationSec).kind
                != OneAheadGate.TextCredits.ADD) return new OneAheadShow.TextMerged(in, null);
        OneAheadShow.TextMerged m = OneAheadShow.withTextCredits(in, tr.startSec, true, tr.rule, tr.endSec, tr.namesFromSec, tr.namesEndSec, durationSec);
        if (audio == null) return m;
        for (OneAheadShow.Seg s : m.segs) {
            // A merged end bounded by the guard's own credits end is kept even past the
            // audio end + 1 s (pre-lap audio with later bounded text): the +1 s guard only
            // stops unguarded text from stretching a bounded audio end to end-of-file.
            boolean guardBoundedEnd = Double.isFinite(tr.endSec)
                    && (tr.endSec < durationSec - 1.0 || s.end <= tr.namesEndSec + 1e-6) && s.end <= tr.endSec + 1e-6; // CR-28: as the bridge
            if (s != audio && "credits".equals(s.label) && ((!guardBoundedEnd && s.end > audio.end + 1.0)
                    || !OneAheadShow.sane(s, durationSec))) return new OneAheadShow.TextMerged(in, null);
        }
        return m;
    }

    private static boolean covers(List<OneAheadResult.Segment> found, boolean intro, boolean credits, boolean weakIntro) {
        boolean i = !intro, c = !credits;
        for (OneAheadResult.Segment s : found) {
            // A weak intro covers nothing on its own: only the detector's agreement keeps it.
            if ("intro".equals(s.type) && !weakIntro) i = true;
            if ("credits".equals(s.type)) c = true;
        }
        return i && c;
    }

    /** Runs the chapter borrowing once a day per episode. Failure is simply no borrowed times. */
    private static OneAheadBorrow.Run borrow(Pending p, android.os.Bundle job, OneAheadRunner runner,
                                             MetaInfo meta, PlaybackGuard guard, long pace) {
        OneAheadBorrow.Run none = new OneAheadBorrow.Run(new ArrayList<>(), false);
        ArrayList<String> urls = job.getStringArrayList("dUrls"), names = job.getStringArrayList("dNames"),
                titles = job.getStringArrayList("dTitles");
        if (urls == null || meta == null || !runner.startBorrow(p.videoId)) {
            p.borrowStop = urls == null ? job.getString("dWhy", "no-other-copy") : meta == null ? "no-episode-meta" : "tried-today";
            return none;
        }
        p.borrowStop = null;
        final long borrowStartMs = System.currentTimeMillis();
        OneAheadBorrow.Run ran = null;
        List<OneAheadBorrow.Donor> donors = new ArrayList<>();
        for (int i = 0; i < urls.size(); i++) donors.add(new OneAheadBorrow.Donor(urls.get(i), names.get(i), titles.get(i), true));
        ByteBudget budget = runner.borrowBudget();
        app.tikkamasalla.stremio.oneahead.demux.AudioDecoder.Factory decoders = OneAheadAndroid.decoders(msg -> Log.i(TAG, msg));
        final double[] runtime = {p.curDurSec};
        OneAheadBorrow.Files files = new OneAheadBorrow.Files() {
            @Override public List<OneAheadBorrow.Named> chapters(String url) {
                return app.tikkamasalla.stremio.introskip.IntroSkipBridge.chaptersToBorrow(url, runtime[0]);
            }
            @Override public OneAheadBorrow.Audio open(String url) throws app.tikkamasalla.stremio.oneahead.demux.DemuxException {
                return new HttpAudio(url, guard, budget, pace, decoders);
            }
        };
        OneAheadBorrow.Audio target = null;
        try {
            target = files.open(p.url);
            if (target.duration() > 0) runtime[0] = target.duration();
            int[] se = StreamRanker.requestOf(p.videoId);
            OneAheadBorrow.Run rb = OneAheadBorrow.run(donors, target, se[0], se[1], meta.name,
                    job.getBoolean("needIntro"), job.getBoolean("needCredits"), files, msg -> Log.i(TAG, msg));
            List<OneAheadResult.Segment> found = rb.segments;
            runner.setBorrowed(found, rb.weakIntro, target.duration());
            ran = rb;
            p.borrowStop = rb.none;
            return rb;
        } catch (Throwable t) {
            Log.i(TAG, "borrow stopped " + OneAheadGate.safeReason(t) + " vid=" + p.videoId);
            p.borrowStop = OneAheadGate.borrowErrorWhy(t);
            return none;
        } finally {
            if (target != null) target.release();
            runner.borrowSpent(budget.used());
            Log.i(TAG, "borrow done vid=" + p.videoId + " donors=" + donors.size()
                    + " chaptered=" + (ran == null ? 0 : ran.chaptered) + " bytes=" + budget.used()
                    + " secs=" + (System.currentTimeMillis() - borrowStartMs) / 1000L
                    + " result=" + (ran != null && !ran.segments.isEmpty() ? "kept" : "empty"));
        }
    }

    /** A file's audio over the same paced, budgeted reader the audio run uses. */
    private static final class HttpAudio implements OneAheadBorrow.Audio {
        private final app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource source;
        private final app.tikkamasalla.stremio.oneahead.demux.AudioDecoder.Factory decoders;
        private final PlaybackGuard guard;
        private final ByteBudget budget;
        private app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader reader;
        private boolean selected;
        private String language = "";
        private final double duration;
        private final List<String> languages = new ArrayList<>();

        HttpAudio(String url, PlaybackGuard guard, ByteBudget budget, long pace,
                  app.tikkamasalla.stremio.oneahead.demux.AudioDecoder.Factory decoders)
                throws app.tikkamasalla.stremio.oneahead.demux.DemuxException {
            this.source = OneAheadAndroid.source(url, guard, budget, pace);
            this.decoders = decoders; this.guard = guard; this.budget = budget;
            reader = new app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader(source, decoders, guard, budget, Track.SR, msg -> { });
            List<app.tikkamasalla.stremio.oneahead.demux.TrackInfo> tracks = reader.tracks();
            duration = reader.demuxer().durationSec();
            for (app.tikkamasalla.stremio.oneahead.demux.TrackInfo t : tracks) {
                String name = t.name.toLowerCase(java.util.Locale.ROOT);
                if (t.unreadable || t.commentary || t.visualImpaired || name.contains("commentary") || name.contains("descri")) continue;
                String l = app.tikkamasalla.stremio.oneahead.demux.TrackChooser.normalize(t.language);
                if (t.isDefault) languages.add(0, l); else languages.add(l);
            }
        }

        @Override public double duration() { return duration; }
        @Override public List<String> languages() { return languages; }

        @Override public void use(String lang) throws app.tikkamasalla.stremio.oneahead.demux.DemuxException {
            if (selected && lang.equals(language)) return;
            if (selected) {
                selected = false;
                reader.release();
                reader = new app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader(source, decoders, guard, budget, Track.SR, msg -> { });
            }
            reader.prepare(new app.tikkamasalla.stremio.oneahead.demux.TrackChooser.Request(lang, 0));
            selected = true;
            language = lang;
        }

        @Override public float[] window(double start, double length) throws app.tikkamasalla.stremio.oneahead.demux.DemuxException {
            final float[] out = new float[(int) (length * Track.SR)];
            final int[] last = {0};
            final double base = start;
            app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader.SliceResult r = reader.read(start, start + length, (mono, n, sr, ptsUs) -> {
                int at = (int) Math.round(ptsUs / 1e6 * Track.SR - base * Track.SR);
                for (int i = 0; i < n; i++) {
                    int j = at + i;
                    if (j >= 0 && j < out.length) { out[j] = mono[i] / 32768f; if (j >= last[0]) last[0] = j + 1; }
                }
            });
            // A window running into the end of the file ends early; anything else untrusted is no window.
            return r.ok() || (start + length >= duration - 1 && last[0] > 0) ? java.util.Arrays.copyOf(out, last[0]) : null;
        }

        @Override public void release() { reader.release(); }
    }

    private static List<OneAheadGate.Candidate> gates(List<Cand> cands) {
        List<OneAheadGate.Candidate> out = new ArrayList<>();
        for (Cand c : cands) out.add(c.gate);
        return out;
    }

    private static void register(Map<Long, String> urlByHash, String url) {
        if (url != null && url.length() > 0) urlByHash.put(OneAheadStores.urlHash(url), url);
    }

    /** Supplies one episode's stream rows for reference selection. */
    interface EpisodeQuery {
        List<String[]> query(String epId);
    }

    /** Supplies the job's reference FileRefs so a playing job can start its fast pass while references resolve. */
    interface RefSupplier {
        List<OneAheadPlanner.FileRef> get();
    }

    /** SP-41p: supplies reference FileRefs under an AsyncRefs-owned per-run cancellable guard. */
    interface GuardedRefSupplier {
        List<OneAheadPlanner.FileRef> get(PlaybackGuard refGuard);
    }

    /** SP-41w: incremental reference sink receiving each resolved episode as it answers. */
    interface RefSink {
        void setExpectedEarlier(List<String> earlierEpisodeIds);
        void publish(OneAheadPlanner.FileRef ref, OneAheadSmallRef.Entry smallEntry);
        void markSettled(String episodeId);
    }

    /** SP-41w: supplies references incrementally into a {@link RefSink} under a cancellable guard. */
    interface IncrementalRefSupplier {
        void run(PlaybackGuard refGuard, RefSink sink);
    }

    // SP-118: raise playing-job ref wait cap from 30 s to 60 s (a maximum only; fast queries finish at once;
    // prevents premature NO_REFS when slow addons take 6-17 s per query across empty neighbours).
    static final long REF_QUERY_MAX_WAIT_MS = 35_000L, ASYNC_REFS_MAX_WAIT_MS = 60_000L,
            PLAYING_ASYNC_REFS_MAX_WAIT_MS = 60_000L;

    private static void safeLog(String msg) {
        try { Log.i(TAG, msg); } catch (Throwable ignored) { /* PC tests have no android.util.Log */ }
    }

    /** Queries reference episodes concurrently (bounded by slowest, never hangs, never logs addresses). */
    static Map<String, List<String[]>> queryEpisodesConcurrently(List<String> epIds, final EpisodeQuery q) {
        return queryEpisodesConcurrently(epIds, q, REF_QUERY_MAX_WAIT_MS);
    }

    static Map<String, List<String[]>> queryEpisodesConcurrently(List<String> epIds, final EpisodeQuery q, long timeoutMs) {
        Map<String, List<String[]>> out = new LinkedHashMap<>();
        if (epIds == null || epIds.isEmpty() || q == null) return out;
        if (epIds.size() == 1) {
            String epId = epIds.get(0);
            List<String[]> rows = null;
            try { rows = q.query(epId); }
            catch (Throwable t) { safeLog("refs query failed ep=" + epId + " why=" + OneAheadGate.safeReason(t)); }
            out.put(epId, rows == null ? new ArrayList<String[]>() : rows);
            return out;
        }
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(
                Math.min(epIds.size(), MAX_STREAM_QUERIES), r -> {
                    Thread t = new Thread(r, "oneahead-ref-query");
                    t.setDaemon(true);
                    return t;
                });
        try {
            List<java.util.concurrent.Future<List<String[]>>> futs = new ArrayList<>(epIds.size());
            for (final String epId : epIds) futs.add(pool.submit(() -> q.query(epId)));
            long deadline = System.currentTimeMillis() + Math.max(1L, timeoutMs);
            for (int i = 0; i < epIds.size(); i++) {
                String epId = epIds.get(i);
                List<String[]> rows = null;
                java.util.concurrent.Future<List<String[]>> f = futs.get(i);
                try {
                    long left = deadline - System.currentTimeMillis();
                    rows = f.isDone() ? f.get()
                            : (left > 0L ? f.get(left, java.util.concurrent.TimeUnit.MILLISECONDS) : null);
                    if (rows == null && !f.isDone()) { f.cancel(true); safeLog("refs query timeout ep=" + epId); }
                } catch (InterruptedException ie) {
                    f.cancel(true); Thread.currentThread().interrupt();
                    safeLog("refs query interrupted ep=" + epId);
                    out.put(epId, new ArrayList<String[]>());
                    break;
                } catch (Throwable t) {
                    f.cancel(true);
                    Throwable cause = t instanceof java.util.concurrent.ExecutionException && t.getCause() != null ? t.getCause() : t;
                    safeLog("refs query failed ep=" + epId + " why=" + OneAheadGate.safeReason(cause));
                }
                out.put(epId, rows == null ? new ArrayList<String[]>() : rows);
            }
        } finally { pool.shutdownNow(); }
        return out;
    }

    /** Starts reference resolution on a daemon thread for playing jobs so fastPass runs at once. */
    static List<OneAheadPlanner.FileRef> startReferences(boolean async, final RefSupplier supplier) {
        return startReferences(async, null, ASYNC_REFS_MAX_WAIT_MS, supplier, null);
    }

    static List<OneAheadPlanner.FileRef> startReferences(boolean async, PlaybackGuard guard, long maxWaitMs,
                                                         final RefSupplier supplier, final Runnable onReady) {
        return startReferences(async, guard, maxWaitMs,
                (GuardedRefSupplier) ignored -> supplier.get(), onReady);
    }

    static List<OneAheadPlanner.FileRef> startReferences(boolean async, PlaybackGuard guard, long maxWaitMs,
                                                         final GuardedRefSupplier supplier, final Runnable onReady) {
        if (!async) {
            List<OneAheadPlanner.FileRef> out = supplier.get(
                    cancelableGuard(guard, new java.util.concurrent.atomic.AtomicBoolean(false)));
            if (onReady != null) onReady.run();
            return out;
        }
        return new AsyncRefs(guard, maxWaitMs, supplier, onReady).start();
    }

    /** SP-41w: incremental reference resolution (sync when !async, background streaming into AsyncRefs when async). */
    static List<OneAheadPlanner.FileRef> startReferences(boolean async, PlaybackGuard guard, long maxWaitMs,
                                                         final IncrementalRefSupplier supplier,
                                                         final java.util.function.BiConsumer<String, OneAheadSmallRef.Entry> onSmallRef) {
        if (!async) {
            final List<OneAheadPlanner.FileRef> out = new ArrayList<>();
            supplier.run(cancelableGuard(guard, new java.util.concurrent.atomic.AtomicBoolean(false)), new RefSink() {
                @Override public void setExpectedEarlier(List<String> earlierEpisodeIds) { }
                @Override public void publish(OneAheadPlanner.FileRef ref, OneAheadSmallRef.Entry smallEntry) {
                    if (ref == null) return;
                    if (smallEntry != null && onSmallRef != null) onSmallRef.accept(ref.episodeId, smallEntry);
                    out.add(ref);
                }
                @Override public void markSettled(String episodeId) { }
            });
            return out;
        }
        return new AsyncRefs(guard, maxWaitMs, supplier, onSmallRef).start();
    }

    static boolean refsReady(List<OneAheadPlanner.FileRef> refs) {
        return !(refs instanceof AsyncRefs) || ((AsyncRefs) refs).isDone();
    }

    static boolean isIncrementalRefs(List<OneAheadPlanner.FileRef> refs) {
        return refs instanceof AsyncRefs && ((AsyncRefs) refs).incremental;
    }

    /** SP-41w: waits until at least {@code minCount} refs are ready AND earlier-episode premiere order is settled (or done). */
    static List<OneAheadPlanner.FileRef> awaitMinRefs(List<OneAheadPlanner.FileRef> refs, int minCount) {
        if (refs instanceof AsyncRefs && ((AsyncRefs) refs).incremental) {
            return ((AsyncRefs) refs).awaitMin(minCount);
        }
        return refs;
    }

    /** SP-41w: non-blocking snapshot of all currently-ready incremental refs. */
    static List<OneAheadPlanner.FileRef> pollReadyRefs(List<OneAheadPlanner.FileRef> refs) {
        if (refs instanceof AsyncRefs && ((AsyncRefs) refs).incremental) {
            return ((AsyncRefs) refs).pollReady();
        }
        return refs;
    }

    static void closeReferences(List<OneAheadPlanner.FileRef> refs) {
        if (refs instanceof AsyncRefs) ((AsyncRefs) refs).close();
    }

    private static final class AsyncRefs extends java.util.AbstractList<OneAheadPlanner.FileRef> implements Runnable {
        private final PlaybackGuard guard;
        private final long maxWaitMs;
        private final GuardedRefSupplier supplier;
        private final IncrementalRefSupplier incSupplier;
        private final Runnable onReady;
        private final java.util.function.BiConsumer<String, OneAheadSmallRef.Entry> onSmallRef;
        final boolean incremental;
        private final java.util.concurrent.atomic.AtomicBoolean runCancelled =
                new java.util.concurrent.atomic.AtomicBoolean(false);
        private final List<OneAheadPlanner.FileRef> ready = new ArrayList<>();
        private String played168 = ""; // SP-168: the played hint for neighbours published from now on (guarded by this)

        /** SP-168: neighbours resolved before the played hint arrived get it; later ones get it in publish. */
        synchronized void restampPlayed(String hint) {
            if (hint == null || hint.isEmpty()) return;
            played168 = hint;
            for (int i = 0; i < ready.size(); i++) ready.set(i, sp168WithHint(ready.get(i), hint));
            if (done && resolved != null && !resolved.isEmpty())
                resolved = java.util.Collections.unmodifiableList(sp168RestampCopy(resolved, hint));
        }
        private final List<String> expectedEarlier = new ArrayList<>();
        private final java.util.Set<String> settledEps = new java.util.HashSet<>();
        private boolean earlierConfigured;
        private List<OneAheadPlanner.FileRef> resolved;
        private boolean done, applied, threadFinished;
        private long startedMs;
        private Thread thread;

        AsyncRefs(PlaybackGuard guard, long maxWaitMs, GuardedRefSupplier supplier, Runnable onReady) {
            this.guard = guard; this.maxWaitMs = maxWaitMs; this.supplier = supplier; this.onReady = onReady;
            this.incSupplier = null; this.onSmallRef = null; this.incremental = false;
        }

        AsyncRefs(PlaybackGuard guard, long maxWaitMs, IncrementalRefSupplier incSupplier,
                  java.util.function.BiConsumer<String, OneAheadSmallRef.Entry> onSmallRef) {
            this.guard = guard; this.maxWaitMs = maxWaitMs; this.supplier = null; this.onReady = null;
            this.incSupplier = incSupplier; this.onSmallRef = onSmallRef; this.incremental = true;
        }

        AsyncRefs start() {
            startedMs = System.currentTimeMillis();
            thread = new Thread(this, "oneahead-refs");
            thread.setDaemon(true);
            thread.setPriority(Thread.NORM_PRIORITY);
            thread.start();
            return this;
        }

        synchronized boolean isDone() { return done; }

        synchronized List<OneAheadPlanner.FileRef> pollReady() {
            return new ArrayList<>(ready);
        }

        private int usableReadyCountLocked() {
            int n = 0;
            for (OneAheadPlanner.FileRef r : ready) {
                if (r != null && !r.finale && r.durationSec > 0) n++;
            }
            return n;
        }

        private boolean earlierGateSatisfiedLocked() {
            if (!earlierConfigured) return false;
            for (String ep : expectedEarlier) {
                for (OneAheadPlanner.FileRef r : ready) {
                    if (r != null && !r.finale && r.durationSec > 0 && ep.equals(r.episodeId)) return true;
                }
                if (!settledEps.contains(ep)) return false;
            }
            return true;
        }

        @Override
        public void run() {
            List<OneAheadPlanner.FileRef> out = null;
            PlaybackGuard refGuard = cancelableGuard(guard, runCancelled);
            try {
                if (incremental && incSupplier != null) {
                    incSupplier.run(refGuard, new RefSink() {
                        @Override public void setExpectedEarlier(List<String> earlierEpisodeIds) {
                            synchronized (AsyncRefs.this) {
                                expectedEarlier.clear();
                                if (earlierEpisodeIds != null) expectedEarlier.addAll(earlierEpisodeIds);
                                earlierConfigured = true;
                                AsyncRefs.this.notifyAll();
                            }
                        }
                        @Override public void publish(OneAheadPlanner.FileRef ref, OneAheadSmallRef.Entry smallEntry) {
                            if (ref == null || runCancelled.get()) return;
                            if (smallEntry != null && onSmallRef != null) {
                                try { onSmallRef.accept(ref.episodeId, smallEntry); } catch (Throwable ignored) { }
                            }
                            synchronized (AsyncRefs.this) {
                                if (!done && !runCancelled.get()) {
                                    ready.add(sp168WithHint(ref, played168)); // SP-168
                                    AsyncRefs.this.notifyAll();
                                }
                            }
                        }
                        @Override public void markSettled(String episodeId) {
                            if (episodeId == null) return;
                            synchronized (AsyncRefs.this) {
                                settledEps.add(episodeId);
                                AsyncRefs.this.notifyAll();
                            }
                        }
                    });
                } else if (supplier != null) {
                    out = supplier.get(refGuard);
                }
            } catch (Throwable t) { safeLog("refs async failed " + OneAheadGate.safeReason(t)); }
            finally {
                synchronized (this) {
                    threadFinished = true;
                    if (!done && !runCancelled.get()) {
                        List<OneAheadPlanner.FileRef> fin = incremental ? ready : out;
                        resolved = fin == null ? java.util.Collections.<OneAheadPlanner.FileRef>emptyList()
                                : java.util.Collections.unmodifiableList(new ArrayList<OneAheadPlanner.FileRef>(fin));
                        done = true;
                    }
                    notifyAll();
                }
            }
        }

        private List<OneAheadPlanner.FileRef> awaitMin(int minCount) {
            List<OneAheadPlanner.FileRef> out;
            Thread cancelThread = null;
            synchronized (this) {
                long base = startedMs > 0 ? startedMs : System.currentTimeMillis();
                long deadline = maxWaitMs > 0 ? base + maxWaitMs : Long.MAX_VALUE;
                while (!done && !(usableReadyCountLocked() >= minCount && earlierGateSatisfiedLocked())) {
                    long left = deadline - System.currentTimeMillis();
                    boolean isCan = guard != null && guard.isCancelled();
                    if (isCan || left <= 0L) {
                        safeLog(isCan ? "refs async cancelled" : "refs async timeout ms=" + maxWaitMs);
                        runCancelled.set(true);
                        resolved = isCan ? java.util.Collections.<OneAheadPlanner.FileRef>emptyList()
                                : java.util.Collections.unmodifiableList(new ArrayList<OneAheadPlanner.FileRef>(ready));
                        done = applied = true;
                        cancelThread = thread;
                        break;
                    }
                    try { wait(Math.min(left, 200L)); }
                    catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        runCancelled.set(true);
                        resolved = java.util.Collections.emptyList();
                        done = applied = true;
                        cancelThread = thread;
                        break;
                    }
                }
                out = done && resolved != null ? new ArrayList<>(resolved) : new ArrayList<>(ready);
            }
            if (cancelThread != null) cancelThread.interrupt();
            return out;
        }

        private List<OneAheadPlanner.FileRef> await() {
            List<OneAheadPlanner.FileRef> out;
            boolean runHook = false;
            Thread cancelThread = null;
            synchronized (this) {
                long base = startedMs > 0 ? startedMs : System.currentTimeMillis();
                long deadline = maxWaitMs > 0 ? base + maxWaitMs : Long.MAX_VALUE;
                while (!done) {
                    long left = deadline - System.currentTimeMillis();
                    boolean isCan = guard != null && guard.isCancelled();
                    String bail = isCan ? "refs async cancelled"
                            : (left <= 0L ? "refs async timeout ms=" + maxWaitMs : null);
                    if (bail != null) {
                        safeLog(bail);
                        runCancelled.set(true);
                        resolved = (isCan || !incremental) ? java.util.Collections.<OneAheadPlanner.FileRef>emptyList()
                                : java.util.Collections.unmodifiableList(new ArrayList<OneAheadPlanner.FileRef>(ready));
                        done = applied = true; cancelThread = thread;
                        break;
                    }
                    try { wait(Math.min(left, 200L)); }
                    catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        runCancelled.set(true);
                        resolved = java.util.Collections.emptyList(); done = applied = true; cancelThread = thread;
                        break;
                    }
                }
                out = resolved == null ? java.util.Collections.<OneAheadPlanner.FileRef>emptyList() : resolved;
                if (done && onReady != null && !applied) { applied = true; runHook = true; }
            }
            if (cancelThread != null) cancelThread.interrupt();
            if (runHook) onReady.run();
            return out;
        }

        void close() {
            Thread t;
            boolean alive;
            runCancelled.set(true);
            synchronized (this) {
                alive = !threadFinished;
                t = thread;
                if (!done) { resolved = java.util.Collections.emptyList(); done = applied = true; notifyAll(); }
            }
            if (alive && t != null) {
                t.interrupt();
                try { t.join(2000L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }

        @Override public OneAheadPlanner.FileRef get(int index) { return await().get(index); }
        @Override public int size() { return await().size(); }
        @Override public boolean isEmpty() { return await().isEmpty(); }
        @Override public java.util.Iterator<OneAheadPlanner.FileRef> iterator() { return await().iterator(); }
        @Override public java.util.ListIterator<OneAheadPlanner.FileRef> listIterator(int index) { return await().listIterator(index); }
        @Override public Object[] toArray() { return await().toArray(); }
        @Override public <T> T[] toArray(T[] a) { return await().toArray(a); }
    }

    /** SP-293: consecutive empty later episodes that trip the fallback cutoff when release dates are omitted. */
    static final int SP293_EMPTY_LATER_CUTOFF = 2;

    interface Sp293RowConsumer {
        /** Processes queried rows for {@code epId}; returns true when a candidate was added. */
        boolean accept(String epId, List<String[]> rows, int asked, int usableAsks);
    }

    /**
     * SP-293: runs the reference episode query loop with a consecutive-empty-later cutoff so
     * currently-airing weekly shows whose meta addon omits release dates skip the remaining future
     * episodes after {@link #SP293_EMPTY_LATER_CUTOFF} empty later episodes and reach earlier aired
     * episodes within {@link #MAX_STREAM_ASKS}. Pure aside from {@code queryFn}/{@code consumer}.
     * Returns how many later episodes were skipped by the cutoff.
     */
    static int sp293RunQueryOrder(List<String> seasonIds, String targetId, List<String> order,
                                  Set<String> seen, Map<String, List<String[]>> preQueried,
                                  int initialRefs,
                                  java.util.function.Function<String, List<String[]>> queryFn,
                                  Sp293RowConsumer consumer) {
        if (seasonIds == null || order == null || order.isEmpty()) return 0;
        String firstEp = seasonIds.isEmpty() ? null : seasonIds.get(0);
        int targetIdx = seasonIds.indexOf(targetId);
        int asked = 0, usableAsks = 0, refsCount = initialRefs, emptyLater = 0, skippedLater = 0;
        for (String epId : order) {
            if (Thread.currentThread().isInterrupted()) break;
            // the season's first episode is asked even when the stored features already fill the references
            if (!mayAsk(usableAsks, asked) || (refsCount >= OneAheadPlanner.MAX_REFS && !epId.equals(firstEp))) break;
            if (seen != null && seen.contains(epId)) continue; // already a candidate; save the query
            boolean isLater = targetIdx >= 0 && seasonIds.indexOf(epId) > targetIdx;
            List<String[]> pre = preQueried == null ? null : preQueried.get(epId);
            boolean hasPreRows = pre != null && !pre.isEmpty();
            if (isLater && emptyLater >= SP293_EMPTY_LATER_CUTOFF && !hasPreRows) {
                skippedLater++;
                continue;
            }
            asked++;
            List<String[]> rows = preQueried != null && preQueried.containsKey(epId)
                    ? (pre == null ? java.util.Collections.<String[]>emptyList() : pre)
                    : queryFn.apply(epId);
            if (rows == null) rows = java.util.Collections.emptyList();
            if (!rows.isEmpty()) usableAsks++;
            if (isLater) emptyLater = rows.isEmpty() ? emptyLater + 1 : 0;
            if (consumer != null && consumer.accept(epId, rows, asked, usableAsks)) refsCount++;
        }
        return skippedLater;
    }

    /** References in order of preference: cached features, the file playing now, later episodes' cached links. */
    private static List<Cand> candidates(Context ctx, Pending p, OneAheadRunner runner,
                                         List<String> seasonIds, Map<Long, String> urlByHash,
                                         OneAheadPrewarm.Taken prewarm) {
        return candidates(ctx, p, runner, seasonIds, prewarm == null ? null : prewarm.unairedIds, urlByHash, prewarm);
    }

    private static List<Cand> candidates(Context ctx, Pending p, OneAheadRunner runner,
                                         List<String> seasonIds, Set<String> unairedIds,
                                         Map<Long, String> urlByHash, OneAheadPrewarm.Taken prewarm) {
        List<Cand> out = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        SP66_JOB_SKIPPED.set(0); // this job's pre-resolve clip skips (one summary line below)
        Log.i(TAG, "season eps=" + (seasonIds == null ? 0 : seasonIds.size())
                + " haveList=" + (seasonIds != null) + " vid=" + p.videoId);
        if (seasonIds != null) {
            String wantAudio = p.curAudioLang != null && !p.curAudioLang.isEmpty() ? p.curAudioLang
                    : p.playedAudioLang != null && !p.playedAudioLang.isEmpty() ? p.playedAudioLang
                    : p.remAudioLang != null && !p.remAudioLang.isEmpty() ? p.remAudioLang
                    : p.detAudioLang != null && !p.detAudioLang.isEmpty() ? p.detAudioLang
                    : p.profileAudioLang == null ? "" : p.profileAudioLang;
            for (String epId : seasonIds) {
                if (epId == null || epId.equals(p.videoId)) continue;
                String key = runner.features().keyForEpisode(epId, wantAudio);
                if (key != null && seen.add(epId)) out.add(new Cand(new OneAheadGate.Candidate(epId, "",
                        OneAheadGate.KIND_CACHED_FEATURES, OneAheadStores.keySize(key)),
                        null, true, OneAheadStores.keySize(key), OneAheadStores.keyHash(key)));
            }
        }
        if (p.curId != null && p.curId.length() > 0 && !p.curId.equals(p.videoId) && seen.add(p.curId)
                && OneAheadGate.isDirectHttp(p.curUrl)) {
            register(urlByHash, p.curUrl);
            out.add(new Cand(new OneAheadGate.Candidate(p.curId, nameFromUrl(p.curUrl),
                    OneAheadGate.KIND_NOW_PLAYING, 0), p.curUrl, false, 0, 0));
        }
        List<String> addons = queryAddons(p);
        if (seasonIds != null && !addons.isEmpty()) {
            String targetGroup = OneAheadGate.releaseGroup(p.fileName);
            List<String> order = OneAheadGate.queryOrder(seasonIds, p.videoId, unairedIds);
            String firstEp = seasonIds.isEmpty() ? null : seasonIds.get(0);
            String via = NextPrep.shortAddon(p.transport != null && p.transport.length() > 0 ? p.transport : addons.get(0));
            List<String> batch = new ArrayList<>();
            for (String epId : order) {
                if (batch.size() >= MAX_STREAM_QUERIES || (out.size() + batch.size() >= OneAheadPlanner.MAX_REFS && !epId.equals(firstEp))) break;
                if (!seen.contains(epId)) batch.add(epId);
            }
            int[] prewarmUsed = new int[1];
            Map<String, List<String[]>> preQueried = OneAheadPrewarm.mergeWithQuery(batch,
                    prewarm == null ? null : prewarm.rowsByEp,
                    epId -> NextPrep.queryEpisodeStreams(p.type, epId, addons, refEarlyFor(p.fileName),
                            StreamRanker.sOnlyCachedDefault, line -> Log.i(TAG, line)),
                    prewarmUsed);
            if (prewarmUsed[0] > 0 && prewarm != null) {
                Log.i(TAG, OneAheadPrewarm.usedLogLine(prewarmUsed[0], prewarm.ageMs, p.videoId));
            }
            int skippedLater = sp293RunQueryOrder(seasonIds, p.videoId, order, seen, preQueried, out.size(),
                    epId -> NextPrep.queryEpisodeStreams(p.type, epId, addons, refEarlyFor(p.fileName),
                            StreamRanker.sOnlyCachedDefault, line -> Log.i(TAG, line)),
                    (epId, rows, asked, usableAsks) -> {
                        OneAheadSmallRef.Pick sp = smallReference(p, epId, rows, OneAheadGate.pickReference(rows, targetGroup), targetGroup);
                        String[] pick = sp.row;
                        int cached = 0;
                        for (String[] row : rows) if (row != null && row.length > 2 && "1".equals(row[2])) cached++;
                        String why = pick != null ? "picked" : rows.isEmpty() ? "no-rows" : cached == 0 ? "no-cached" : "no-pick";
                        Log.i(TAG, "query ep=" + epId + " rows=" + rows.size() + " cached=" + cached
                                + " picked=" + (pick != null) + " why=" + why + " ask=" + asked + " usable=" + usableAsks
                                + " via=" + via + " addons=" + addons.size());
                        if (pick != null && seen.add(epId)) {
                            register(urlByHash, pick[0]);
                            long size = 0;
                            try { size = Long.parseLong(pick[3]); } catch (RuntimeException ignored) { /* unknown size */ }
                            Cand sc = new Cand(new OneAheadGate.Candidate(epId, pick[1],
                                    OneAheadGate.KIND_STREAM, size), pick[0], false, 0, 0);
                            sc.small = sp;
                            sc.rows = rows;
                            out.add(sc);
                            return true;
                        }
                        return false;
                    });
            if ((unairedIds != null && !unairedIds.isEmpty()) || skippedLater > 0) {
                Log.i(TAG, "sp293 unaired_meta=" + (unairedIds == null ? 0 : unairedIds.size())
                        + " skipped_later=" + skippedLater + " vid=" + p.videoId);
            }
        }
        int stored = 0, playing = 0, queried = 0;
        for (Cand c : out) {
            if (c.gate.kind == OneAheadGate.KIND_CACHED_FEATURES) stored++;
            else if (c.gate.kind == OneAheadGate.KIND_NOW_PLAYING) playing++;
            else if (c.gate.kind == OneAheadGate.KIND_STREAM) queried++;
        }
        Log.i(TAG, "refs total=" + out.size() + " stored=" + stored + " playing=" + playing + " query=" + queried
                + " vid=" + p.videoId);
        int sp66n = SP66_JOB_SKIPPED.getAndSet(0);
        Log.i(TAG, OneAheadSmallRef.sp66PrefilterLine(sp66n, sp66n));
        return out;
    }

    /**
     * The smallest sound cached release of a reference episode in place of the group-first pick (OneAheadSmallRef.choose and
     * OneAheadGate.smallReferenceRows hold the guards); today's pick {@code dflt} stays when no row passes or when the rule
     * throws. One log line per episode asked.
     */
    private static OneAheadSmallRef.Pick smallReference(Pending p, String epId, List<String[]> rows, String[] dflt, String targetGroup) {
        return smallReference(p, epId, rows, dflt, targetGroup, "");
    }

    private static OneAheadSmallRef.Pick smallReference(Pending p, String epId, List<String[]> rows, String[] dflt, String targetGroup, String wantLang) {
        OneAheadSmallRef.Pick pick;
        OneAheadGate.RefWant want = null;
        try {
            String runWant = wantLang == null ? "" : TrackChooser.normalize(wantLang);
            String lang = !runWant.isEmpty() ? runWant
                    : p.curAudioLang != null && !p.curAudioLang.isEmpty() ? p.curAudioLang
                    : p.playedAudioLang != null && !p.playedAudioLang.isEmpty() ? p.playedAudioLang
                    : p.remAudioLang != null && !p.remAudioLang.isEmpty() ? p.remAudioLang
                    : p.detAudioLang != null && !p.detAudioLang.isEmpty() ? p.detAudioLang
                    : p.profileAudioLang == null ? "" : p.profileAudioLang;
            int channels = p.curAudioChannels > 0 ? p.curAudioChannels : p.playedAudioChannels;
            double runtime = p.metaDurSec > 0 ? p.metaDurSec : p.curDurSec;
            String rowName = p.rowName != null && !p.rowName.isEmpty() ? p.rowName : (!p.playingAudio && p.fileName != null ? p.fileName : "");
            want = new OneAheadGate.RefWant(targetGroup, lang, channels, runtime, rowName);
            // SP-66 first net: sample/clip rows never spend a resolve (today's pick re-enters below when nothing passes).
            rows = OneAheadSmallRef.sp66Prefilter(rows, want, rowName,
                    m -> { Log.i(TAG, m); SP66_JOB_SKIPPED.incrementAndGet(); });
            pick = OneAheadSmallRef.choose(rows, want, dflt, epId);
        } catch (Throwable ignored) {
            pick = new OneAheadSmallRef.Pick(dflt, // today's pick 
                    new ArrayList<String[]>(), false, false, rows == null ? 0 : rows.size(), 0, 0, "fallback:error");
        }
        Log.i(TAG, OneAheadSmallRef.pickLine(epId, pick.rows, OneAheadSmallRef.sizeOf(pick.row), pick.reason));
        if ("none-safe".equals(pick.reason)) {
            try { Log.i(TAG, OneAheadSmallRef.noneSafeLine(epId, rows == null ? 0 : rows.size(), OneAheadSmallRef.noneSafeReasons(rows, want, epId, 0))); }
            catch (Throwable ignored) { }
            // SP-158 diagnostics: which guard of the last resort refused the layout-only rows (counts), and on a test
            // build's request (debug.oneahead.rowshapes=1) how those rows are written (shapes, never a name).
            try {
                Log.i(TAG, "sp158 last-resort none ep=" + epId + " " + OneAheadSmallRef.lastResortReasons(rows, want, epId, 0)
                        + " target_shape=" + OneAheadSmallRef.shapeOf(want == null ? "" : want.targetName));
                Object sw = Class.forName("android.os.SystemProperties").getMethod("get", String.class)
                        .invoke(null, "debug.oneahead.rowshapes");
                if (sw != null && "1".equals(sw.toString().trim()))
                    for (String s : OneAheadSmallRef.layoutRowShapes(rows, want, 8)) Log.i(TAG, "sp158 row shape ep=" + epId + " " + s);
            } catch (Throwable ignored) { }
        }
        return pick;
    }

    /** Addon row name of the playing stream from the target's own cached rows (addProxy), else onPrepared's fileName. */
    private static String playingRowName(android.os.Bundle job, Pending p, long targetSize) {
        try {
            ArrayList<String> urls = job == null ? null : job.getStringArrayList("pUrls");
            ArrayList<String> names = job == null ? null : job.getStringArrayList("pNames");
            ArrayList<String> sizes = job == null ? null : job.getStringArrayList("pSizes");
            String matched = OneAheadSmallRef.playingRowName(urls, names, sizes, p == null ? null : p.url, targetSize);
            if (!matched.isEmpty()) return matched;
        } catch (Throwable ignored) { /* best-effort */ }
        return p != null && !p.playingAudio && p.fileName != null ? p.fileName : "";
    }

    private static String nameFromUrl(String url) {
        try {
            String s = url == null ? "" : url;
            int q = s.indexOf('?'); if (q >= 0) s = s.substring(0, q);
            int slash = s.lastIndexOf('/');
            s = slash >= 0 ? s.substring(slash + 1) : s;
            try { return java.net.URLDecoder.decode(s, "UTF-8"); } catch (Throwable bad) { return s; }
        } catch (Throwable t) { return ""; }
    }

    /**
     * SP-41w: returns the ordered list of uncached earlier episodes strictly before the first
     * published cached earlier episode, and moves them to the front of {@code toProbe} so the
     * premiere / earliest earlier reference is probed first and never dropped.
     */
    static List<String> preparePinnedToProbe(List<String> earlierEps, Set<String> publishedCached,
                                             List<OneAheadSmallRef.EpisodePick> toProbe) {
        List<String> pinned = new ArrayList<>();
        if (earlierEps != null && toProbe != null) {
            for (String ep : earlierEps) {
                if (publishedCached != null && publishedCached.contains(ep)) break;
                for (OneAheadSmallRef.EpisodePick epPick : toProbe) {
                    if (ep != null && ep.equals(epPick.episodeId)) { pinned.add(ep); break; }
                }
            }
            if (!pinned.isEmpty()) {
                toProbe.sort((a, b) -> {
                    int ia = pinned.indexOf(a.episodeId), ib = pinned.indexOf(b.episodeId);
                    if (ia >= 0 || ib >= 0) {
                        if (ia >= 0 && ib >= 0) return Integer.compare(ia, ib);
                        return ia >= 0 ? -1 : 1;
                    }
                    return 0;
                });
            }
        }
        return pinned;
    }

    /** Size + head hash from the reader's own open: one small range read at offset 0. */
    private static long[] probe(String url, PlaybackGuard guard, long pace) {
        return probe(url, guard, pace, false);
    }

    /** SP-67b: the PLAYING episode's validation takes the next free gate slot (same 2). */
    private static long[] probeTarget(String url, PlaybackGuard guard, long pace) {
        return probe(url, guard, pace, true);
    }

    /** Size + head hash from the reader's own open: one small range read at offset 0. */
    private static long[] probe(String url, PlaybackGuard guard, long pace, boolean target) {
        String why = "ok";
        try {
            if (!OneAheadGate.isDirectHttp(url)) { why = "not-direct"; return null; }
            if (guard.isCancelled()) { why = "cancelled"; return null; }
            app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource source =
                    OneAheadAndroid.source(url, guard, new ByteBudget(4_000_000L), pace);
            source.sp67a2Kind = "resolve"; // SP-67a2: target validation counts inside the 2
            source.sp67bTarget = target; // SP-67b: playing validation jumps the queue
            source.failFastOnRateLimit = true;
            byte[] buf = new byte[HEAD_BYTES];
            int n = 0;
            while (n < buf.length) {
                int got = source.read(n, buf, n, buf.length - n);
                if (got <= 0) break;
                n += got;
            }
            // A partial head would bind results to the wrong identity: refuse it.
            if (guard.isCancelled()) { why = "cancelled"; return null; }
            if (n <= 0 || source.length() <= 0) { why = n <= 0 ? "no-bytes" : "len=0"; return null; }
            if (n < Math.min((long) HEAD_BYTES, source.length())) { why = "short n=" + n; return null; }
            return new long[]{source.length(), OneAheadGate.headHash(buf, 0, n)};
        } catch (Throwable t) { // the reader's own kind (IO, LINK_EXPIRED, RATE_LIMITED, CANCELLED...) when it gives one
            why = t instanceof app.tikkamasalla.stremio.oneahead.demux.DemuxException
                    ? "demux-" + ((app.tikkamasalla.stremio.oneahead.demux.DemuxException) t).kind : t.getClass().getSimpleName();
            return null;
        }
        finally { // SP-70: why the head probe failed (never the address); the refuse line and the app's retry read it
            if ("demux-CANCELLED".equals(why)) why = "cancelled";
            try { if (!"ok".equals(why) && guard.isCancelled()) why = "cancelled"; } catch (Throwable ignored) { /* keep the cause */ }
            PROBE_WHY.set(why);
            if (target && !"ok".equals(why)) safeLog("probe fail why=" + why);
            if (!target && !"ok".equals(why)) safeLog("probe fail role=ref why=" + why); // a neighbour copy says why too
        }
    }

    /** SP-70: this thread's last probe() outcome ("ok", "cancelled", "not-direct", "no-bytes", "len=0", "short n=..", exception class). */
    static final ThreadLocal<String> PROBE_WHY = new ThreadLocal<>();

    /** Cause A: a guard cancel inside the resolve step is a cancel, not a dead link. */
    static String sp70RefuseWord(String probeWhy) {
        return "cancelled".equals(probeWhy) ? "cancelled" : "unresolvable";
    }

    // ---- SP-70: one delayed retry of a next-episode job whose target link failed while N plays ----
    static final long SP70_RETRY_MS = 150_000L;
    static final int SP70_MAX_TRIES = 2;
    private static final Map<String, Integer> SP70_TRIES = new ConcurrentHashMap<>();
    private static volatile java.util.concurrent.ScheduledExecutorService sp70Timer;

    /** SP-70: retry a real link failure only (never a cancel), under 2 tries today, while the same N still plays. */
    static boolean sp70RetryDecision(String playingAtFail, String playingNow, boolean playerLive,
                                     String jobVid, String probeWhy, int triesToday) {
        return !"cancelled".equals(probeWhy) && triesToday < SP70_MAX_TRIES && playerLive
                && playingAtFail != null && !playingAtFail.isEmpty() && playingAtFail.equals(playingNow)
                && jobVid != null && !jobVid.isEmpty() && !jobVid.equals(playingNow);
    }

    /** SP-70: count this failed try and arm at most one one-shot timer; at fire it re-checks, then only re-admits. */
    static boolean sp70Arm(String day, String jobVid, String probeWhy, String playingAtFail, boolean playerLive,
                           java.util.function.BiConsumer<Long, Runnable> timer, java.util.function.Supplier<String> playingNow,
                           java.util.function.BooleanSupplier liveNow, Runnable restart) {
        final String key = day + "|" + jobVid;
        if (SP70_TRIES.size() > 64) SP70_TRIES.keySet().removeIf(k -> !k.startsWith(day + "|")); // review M4: older days only
        int tries = "cancelled".equals(probeWhy) ? SP70_TRIES.getOrDefault(key, 0) : SP70_TRIES.merge(key, 1, Integer::sum);
        boolean arm = sp70RetryDecision(playingAtFail, playingAtFail, playerLive, jobVid, probeWhy, tries);
        safeLog("sp70 retry vid=" + jobVid + (arm ? " armed in_s=" + SP70_RETRY_MS / 1000L : " none") + " tries=" + tries + " why=" + probeWhy);
        if (arm) timer.accept(SP70_RETRY_MS, () -> {
            boolean go = sp70RetryDecision(playingAtFail, playingNow.get(), liveNow.getAsBoolean(), jobVid, "", SP70_TRIES.getOrDefault(key, 0));
            safeLog("sp70 retry vid=" + jobVid + (go ? " run" : " dropped why=viewer-left-or-capped"));
            if (go) restart.run();
        });
        return arm;
    }

    /** SP-70 (review M3): the retry flag is set only on an idle Pending that this call really admits. */
    private static boolean sp70Restart(Pending rp, Runnable admit) {
        synchronized (rp) { if (rp.started) { safeLog("sp70 retry vid=" + rp.videoId + " skip why=already-started"); return false; } rp.sp70Retry = true; }
        admit.run();
        return true;
    }

    private static void sp70Schedule(Long ms, Runnable r) {
        java.util.concurrent.ScheduledExecutorService t = sp70Timer;
        if (t == null) synchronized (OneAheadTrigger.class) {
            if ((t = sp70Timer) == null) sp70Timer = t = java.util.concurrent.Executors.newSingleThreadScheduledExecutor(x -> {
                Thread th = new Thread(x, "one-ahead-sp70"); th.setDaemon(true); th.setPriority(Thread.MIN_PRIORITY); return th; });
        }
        t.schedule(() -> { try { r.run(); } catch (Throwable ignored) { /* a retry never crashes the app */ } }, ms, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    /** SP-41w: bounded-timeout reference head probe so hung sockets close and release DebridLinkGate permits at 9 s. */
    static long[] probeRef(String url, PlaybackGuard guard, long pace) {
        try {
            if (!OneAheadGate.isDirectHttp(url) || (guard != null && guard.isCancelled())) return null;
            app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource source =
                    OneAheadAndroid.source(url, guard, new ByteBudget(4_000_000L), pace);
            source.sp67a2Kind = "resolve"; // SP-67a2: ref probes share the same 2 slots
            return OneAheadSmallRef.probeHttpHead(source, HEAD_BYTES, guard, OneAheadProxyProbe.PROBE_TIMEOUT_MS);
        } catch (Throwable t) { return null; }
    }

    /** Rich probe: size+hash (16 KB head, unpaced) plus container duration and audio languages (header/index only). */
    private static OneAheadProxyProbe.Probe probeRich(String url, PlaybackGuard guard) {
        return probeRich(url, guard, false);
    }

    /** SP-349b: {@code playing} = a light copy of the PLAYING episode: its link resolve takes the playing file's priority. */
    private static OneAheadProxyProbe.Probe probeRich(String url, PlaybackGuard guard, boolean playing) {
        try {
            if (!OneAheadGate.isDirectHttp(url) || guard.isCancelled()) return null;
            return OneAheadProxyProbe.probeSource(standInSource(url, guard, playing), HEAD_BYTES, guard);
        } catch (Throwable t) { return null; }
    }

    /** The probe's source: tiny and unpaced (16 KB head, 4 MB budget), real 9 s socket timeouts (SP-31f). */
    static app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource standInSource(String url, PlaybackGuard guard, boolean playing) {
        app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource source =
                OneAheadAndroid.source(url, guard, new ByteBudget(4_000_000L), sp91EarlyProbePace(guard));
        source.sp67a2Kind = "resolve"; // SP-67a2: rich probes share the same 2 slots
        source.sp67bTarget = playing;  // SP-349b: same lane and limits, the playing file's place in the queue
        source.connectTimeoutMs = OneAheadProxyProbe.PROBE_TIMEOUT_MS;
        source.readTimeoutMs = OneAheadProxyProbe.PROBE_TIMEOUT_MS;
        source.failFastOnRateLimit = true;
        return source;
    }

    // ---- meta (season list + runtime) ----------------------------------------------

    private static final class MetaInfo {
        final List<String> seasonIds;
        final double runtimeSec;
        final String name;
        final Set<String> unairedIds;
        MetaInfo(List<String> s, double r, String n) { this(s, r, n, null); }
        MetaInfo(List<String> s, double r, String n, Set<String> u) {
            seasonIds = s; runtimeSec = r; name = n;
            unairedIds = u == null || u.isEmpty() ? java.util.Collections.<String>emptySet()
                    : java.util.Collections.unmodifiableSet(new java.util.LinkedHashSet<>(u));
        }
    }

    /** The episode after this one on the show's meta, or "" when it cannot be told. One small request. */
    public static String nextEpisodeId(String type, String metaId, String metaTransport, String videoId) {
        try {
            Pending p = new Pending();
            p.videoId = videoId; p.type = type; p.metaId = metaId; p.metaTransport = metaTransport;
            MetaInfo m = fetchMeta(p);
            if (m == null) return "";
            int at = m.seasonIds.indexOf(videoId);
            return at >= 0 && at + 1 < m.seasonIds.size() ? m.seasonIds.get(at + 1) : "";
        } catch (Throwable t) { return ""; }
    }

    /** The season's episode ids in order, or null when the list cannot be had (target then counts as finale). */
    private static MetaInfo fetchMeta(Pending p) {
        HttpURLConnection conn = null;
        try {
            String effMeta = effectiveMetaTransport(p.metaId, p.metaTransport);
            if (effMeta == null || effMeta.isEmpty()
                    || p.metaId == null || p.metaId.length() == 0) return null;
            String base = effMeta;
            int query = base.indexOf('?');
            if (query >= 0) base = base.substring(0, query);
            if (base.endsWith("/manifest.json")) base = base.substring(0, base.length() - "/manifest.json".length());
            while (base.endsWith("/")) base = base.substring(0, base.length() - 1);
            String type = p.type == null || p.type.length() == 0 ? "series" : p.type;
            URL u = new URL(base + "/meta/" + type + "/" + URLEncoder.encode(p.metaId, "UTF-8") + ".json");
            conn = (HttpURLConnection) u.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept", "application/json");
            if (conn.getResponseCode() != 200) return null;
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) { bos.write(buf, 0, n); if (bos.size() > 2 * 1024 * 1024) return null; }
            in.close();
            JSONObject meta = new JSONObject(bos.toString("UTF-8")).optJSONObject("meta");
            if (meta == null) return null;
            JSONArray videos = meta.optJSONArray("videos");
            if (videos == null) return null;
            int[] req = StreamRanker.requestOf(p.videoId);
            List<Object[]> eps = new ArrayList<>();
            for (int i = 0; i < videos.length(); i++) {
                JSONObject v = videos.optJSONObject(i);
                if (v == null) continue;
                String id = v.optString("id", "");
                int season = v.optInt("season", -1), episode = v.optInt("episode", v.optInt("number", -1));
                if (id.length() == 0 || episode < 0) continue;
                if (req[0] > 0 && season >= 0 && season != req[0]) continue; // specials are not the season
                String rel = !v.isNull("released") ? v.optString("released", "") : "";
                if (rel.isEmpty() && !v.isNull("firstAired")) rel = v.optString("firstAired", "");
                eps.add(new Object[]{episode, id, rel});
            }
            eps.sort((a, b) -> Integer.compare((Integer) a[0], (Integer) b[0]));
            List<String> ids = new ArrayList<>(eps.size());
            List<String> rels = new ArrayList<>(eps.size());
            for (Object[] e : eps) { ids.add((String) e[1]); rels.add((String) e[2]); }
            Set<String> unaired = OneAheadGate.unairedAfterTarget(ids, rels, p.videoId, System.currentTimeMillis());
            return ids.isEmpty() ? null : new MetaInfo(ids, OneAheadGate.runtimeSec(meta.optString("runtime", "")),
                    meta.optString("name", ""), unaired);
        } catch (Throwable t) { return null; }
        finally { if (conn != null) try { conn.disconnect(); } catch (Throwable ignored) { /* closed */ } }
    }
}
