package app.tikkamasalla.stremio.introskip;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.ActionMode;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.KeyboardShortcutGroup;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.tikkamasalla.stremio.diag.PlaybackDiary;
import app.tikkamasalla.stremio.oneahead.demux.DemuxException;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Runtime bridge injected into Stremio's player screen; it reaches the player only through {@link SkipPlayer}. */
public final class IntroSkipBridge {
    private static final String ANILIST_URL = "https://graphql.anilist.co";
    private static final String ANISKIP_URL = "https://api.aniskip.com/v2/skip-times/";
    private static final String INTRODB_URL = "https://api.theintrodb.org/v4/media";
    private static final String INTRODB_APP_URL = "https://api.introdb.app/segments";
    private static final String SKIPDB_URL = "https://api.skipdb.tv/api/segments";
    private static final String CINEMETA_META_SERIES_URL = "https://v3-cinemeta.strem.io/meta/series/";
    private static final String CINEMETA_META_MOVIE_URL = "https://v3-cinemeta.strem.io/meta/movie/";
    // Network robustness: every skip-related HTTP call keeps the 5 s timeouts,
    // retries 429/5xx up to 3 times (Retry-After honoured, each wait capped at
    // 3 s), returns not-found (204/404) immediately. Every online SOURCE has its own
    // time budget (a slow Cinemeta title search cannot starve TheIntroDB, IntroDB.app
    // or SkipDB): AniSkip (own thread) 10 s; on the IntroDB thread Cinemeta 10 s,
    // TheIntroDB 8 s, IntroDB.app 5 s, SkipDB 5 s, the chain as a whole at most 20 s
    // (plus one in-flight 5 s request). Each source's result is applied the moment it
    // arrives, so the cap only matters for the slow tail.
    private static final long ANISKIP_BUDGET_MS = 10000L;
    private static final long CINEMETA_BUDGET_MS = 10000L;
    private static final long THEINTRODB_BUDGET_MS = 8000L;
    private static final long INTRODB_APP_BUDGET_MS = 5000L;
    private static final long SKIPDB_BUDGET_MS = 5000L;
    private static final long OWN_TIMES_BUDGET_MS = 2500L;
    private static final long CHAIN_BUDGET_MS = 20000L;
    // A source that FAILED (exception, timeout, LookupBudgetException, 429/5xx after the
    // per-request retries) is refetched after these delays (max 3 attempts); "no data"
    // (200 without usable items, 204, 404) is final.
    private static final long[] RETRY_BACKOFF_MS = {5000L, 20000L, 60000L};
    // Is the show an anime? Cinemeta genres decide before AniList is asked at all (a live-action
    // show must never take an anime's skip times). UNKNOWN (no tt id, no meta) needs a strict match.
    private static final int EVIDENCE_UNKNOWN = 0;
    private static final int EVIDENCE_ANIME = 1;
    private static final int EVIDENCE_NOT_ANIME = 2;
    static final int EVIDENCE_ANIME_FOR_TEST = EVIDENCE_ANIME;
    static final int EVIDENCE_NOT_ANIME_FOR_TEST = EVIDENCE_NOT_ANIME;
    private static final Map<String, Integer> ANIME_EVIDENCE_CACHE =
            new java.util.concurrent.ConcurrentHashMap<String, Integer>();
    private static final Map<String, Integer> ANIME_YEAR_CACHE =
            new java.util.concurrent.ConcurrentHashMap<String, Integer>();
    /** SP-187: canonical Cinemeta show name per IMDb id, captured during animeEvidence(). */
    private static final Map<String, String> ANIME_NAME_CACHE =
            new java.util.concurrent.ConcurrentHashMap<String, String>();
    /** SP-322: episodes per regular season (index 0 = season 1) as Cinemeta lists them, from the same meta. */
    private static final Map<String, int[]> SEASON_EPS_CACHE =
            new java.util.concurrent.ConcurrentHashMap<String, int[]>();
    // The MAL id the AniSkip lookup chose for one exact episode (key imdbId|season|episode,
    // value {malId, episode within that MAL entry}), for the theme features: the same
    // season mapping, never a second search. Filled by fetchAniSkip only.
    private static final Map<String, int[]> THEME_MAL_CACHE =
            new java.util.concurrent.ConcurrentHashMap<String, int[]>();
    // The AniSkip retry with episodeLength=0 returns submissions measured on any cut: keep one
    // only when its length is within this many seconds of our file (24 min cut vs 24:10 cut = 10 s).
    private static final double ANISKIP_LENGTH_TOLERANCE_S = 8.0;
    private static final ThreadLocal<boolean[]> SOURCE_FAILED = new ThreadLocal<boolean[]>();
    private static final DebugLogger QUIET = new DebugLogger() {
        @Override
        public void log(String message) {
        }
    };
    private static final int HTTP_MAX_ATTEMPTS = 4;
    private static final long RETRY_WAIT_MAX_MS = 3000L;
    /** An auto-skip that does not land is re-armed this many times, then left to the manual button. */
    private static final int MAX_REARMS = 3;
    private static final ThreadLocal<Long> DEADLINE_MS = new ThreadLocal<Long>();
    private static final Map<String, String> CINEMETA_IDS_CACHE =
            new java.util.concurrent.ConcurrentHashMap<String, String>();
    private static final String CINEMETA_SERIES_URL = "https://v3-cinemeta.strem.io/catalog/series/top/search=";
    private static final String CINEMETA_MOVIE_URL = "https://v3-cinemeta.strem.io/catalog/movie/top/search=";
    private static final Pattern STREMIO_VIDEO_ID =
            Pattern.compile("^(?:(tt\\d{7,10})(?::(\\d{1,3}):(\\d{1,4}))?|kitsu:(\\d+):(\\d{1,4}))$");
    // Movie or series from Stremio's own video id: a bare id is a movie, an id with an episode part a series.
    private static final Pattern VIDEO_ID_SERIES = Pattern.compile(
            "^(?:tt\\d+:\\d+:[1-9]\\d*|kitsu:\\d+:[1-9]\\d*|tmdb:\\d+:\\d+:[1-9]\\d*)$");
    private static final Pattern VIDEO_ID_MOVIE = Pattern.compile("^(?:tt\\d+|kitsu:\\d+|tmdb:\\d+)$");
    private static final String KITSU_MAPPINGS_URL = "https://kitsu.app/api/edge/anime/";
    // A TheIntroDB recap may start at 0:00 (a "previously on" at the very top) when it runs 10-180 s.
    private static final double RECAP_ZERO_MIN_S = 10.0;
    private static final double RECAP_ZERO_MAX_S = 180.0;
    private static final Object CINEMETA_LOCK = new Object();
    private static final Map<String, String> CINEMETA_CACHE =
            new java.util.concurrent.ConcurrentHashMap<String, String>();
    // Empty ("no id") and ambiguous Cinemeta answers live here for minutes only, never in
    // CINEMETA_CACHE / CINEMETA_IDS_CACHE / the 60-day prefs: one oddly-timed empty answer or a
    // same-name guess must not stick until Stremio is killed. Value "" = no result.
    private static final class SoftEntry {
        final String value;
        final long until;
        SoftEntry(String value, long until) { this.value = value; this.until = until; }
    }
    private static final Map<String, SoftEntry> CINEMETA_SOFT =
            new java.util.concurrent.ConcurrentHashMap<String, SoftEntry>();
    static volatile long softTtlMs = 5L * 60L * 1000L; // package-private: tests shorten it

    // nanoTime stamps compared by subtraction, so a wrapped counter still orders correctly.
    private static void putSoft(String key, String value) {
        CINEMETA_SOFT.put(key, new SoftEntry(value, System.nanoTime() + softTtlMs * 1000000L));
    }

    /** Unexpired soft entry or null (an expired one is dropped). */
    private static SoftEntry getSoft(String key) {
        SoftEntry entry = CINEMETA_SOFT.get(key);
        if (entry == null) return null;
        if (System.nanoTime() - entry.until >= 0) {
            CINEMETA_SOFT.remove(key, entry); // only this expired instance, not a fresh concurrent put
            return null;
        }
        return entry;
    }

    private static final Pattern YEAR = Pattern.compile("\\b(19\\d{2}|20\\d{2})\\b");
    /** Trailing "(1999-)", "(1999-2004)", "(2019)" (any dash, or none) that Stremio appends to a series name. */
    private static final Pattern TRAILING_YEAR_RANGE = Pattern.compile(
            "\\s*[(\\[]\\s*(?:19|20)\\d{2}\\s*(?:[-\\u2010-\\u2015]?\\s*(?:(?:19|20)\\d{2}|present|now)?\\s*)?[)\\]]\\s*$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern IMDB_ID = Pattern.compile("(?i)(tt\\d{7,})");
    private static final Pattern META_SEASON_EPISODE = Pattern.compile("(?i)(?:^|[^a-z0-9])S(\\d{1,2})[ ._-]*E(\\d{1,4})(?=$|[^a-z0-9])");
    private static final Pattern SEASON_EPISODE = Pattern.compile("(?i)(?:^|[^a-z0-9])S\\d{1,2}[ ._-]*E(\\d{1,4})(?=$|[^a-z0-9])");
    private static final Pattern SEASON = Pattern.compile("(?i)(?:^|[^a-z0-9])S(\\d{1,2})(?:[ ._-]*E\\d{1,4})?(?=$|[^a-z0-9])");
    private static final Pattern SEASON_WORD = Pattern.compile("(?i)(?:^|[^a-z0-9])(?:season|saison)[ ._-]*(\\d{1,2})(?=$|[^a-z0-9])");
    private static final Pattern EPISODE = Pattern.compile("(?i)(?:\\bepisode|\\bep|[ ._/-]e)[ ._/-]*(\\d{1,4})\\b|(?:^|[\\s._])-\\s*[._]?(\\d{2,3})(?:v\\d)?(?=[\\s._]|$|\\[|\\()");
    private static final Pattern STRUCTURED_TITLE = Pattern.compile(
            "(?i)(?:title|name|series|show|anime|mediaTitle|torrent_name|torrentName|filename|file_name|fileName)\\s*[:=]\\s*[\\\"']?([^,}\\]\\\"']+)");
    private static final String TAG = "IntroSkip";
    private static final long POLL_MS = 200L;
    /** How long the post-frame "intro skipped" notice stays up after a pre-frame skip. */
    private static final long PREFRAME_NOTICE_MS = 4000L;
    /** A backward viewer seek landing inside a segment, or up to this far before its start, holds its auto-skip.
     * Same value as the rewind re-arm threshold, which needs strictly more: no gap. */
    private static final double SEEK_HOLD_LEAD_S = 2.0;
    /** A forward viewer seek holds only when it lands this far inside the segment (see forwardLagBlocked). */
    private static final double SEEK_HOLD_FORWARD_LAG_S = 15.0;
    private static final Map<Activity, Session> SESSIONS = new WeakHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService NETWORK = Executors.newCachedThreadPool();

    private IntroSkipBridge() {
    }

    public static void onPlayerSet(final View playerView, final androidx.media3.common.Player player) {
        onPlayerSetInternal(playerView, wrapMedia3(player), false);
    }

    /** Same hook with the optional Intro Skip diagnostics enabled by the patch option. */
    public static void onPlayerSetDebug(final View playerView, final androidx.media3.common.Player player) {
        onPlayerSetInternal(playerView, wrapMedia3(player), true);
    }

    /** Compose builds (TV 1.10.x / 1.12.x): PortHooks hands over the wrapped player screen and the app's own player. */
    static void onPortHost(final View host, final SkipPlayer player, final boolean debugEnabled) {
        onPlayerSetInternal(host, player, debugEnabled);
    }

    /** The patched legacy hooks pass a Media3 Player; the engine below only ever sees a SkipPlayer. */
    private static SkipPlayer wrapMedia3(androidx.media3.common.Player player) {
        return player == null ? null : new Media3SkipPlayer(player);
    }

    /**
     * All three patch hooks (PlayerView.setPlayer, ExoPlayerImpl.setVideoSurfaceView,
     * PlayerFragment.startStreamPlayback) land here. They describe the SAME playback, so they
     * are folded into ONE session per Activity; the Stremio wrapper player wins over the raw
     * ExoPlayerImpl. One session = one fetch, one overlay, one skip per segment.
     */
    private static void onPlayerSetInternal(final View playerView,
                                             final SkipPlayer player,
                                             final boolean debugEnabled) {
        if (playerView == null || player == null) return;
        Log.i(TAG, "onPlayerSet " + playerView.getClass().getSimpleName() + " " + player.engineName());
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Activity activity = activityOf(playerView.getContext());
                    if (activity == null || activity.isFinishing()) {
                        Log.i(TAG, "onPlayerSet ignored: activity=" + activity);
                        return;
                    }
                    Session session = SESSIONS.get(activity);
                    if (session == null || session.closed) {
                        session = new Session(activity);
                        SESSIONS.put(activity, session);
                    }
                    if (debugEnabled) session.debugEnabled = true;
                    session.offer(playerView, player, priorityOf(playerView, player));
                } catch (Throwable error) {
                    Log.w(TAG, "hook failed", error);
                }
            }
        });
    }

    private static int priorityOf(View view, SkipPlayer player) {
        if (player instanceof PortSkipPlayer) return 4;
        if (player.engineName().startsWith("com.stremio.")) return 3;
        if (view.getClass().getName().endsWith("PlayerView")) return 2;
        return 1;
    }

    private static Activity activityOf(Context context) {
        Context current = context;
        for (int i = 0; i < 12 && current != null; i++) {
            if (current instanceof Activity) return (Activity) current;
            if (!(current instanceof ContextWrapper)) return null;
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    private static boolean isOkKey(int keyCode) {
        return keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER
                || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER || keyCode == KeyEvent.KEYCODE_BUTTON_A;
    }

    private static final java.util.regex.Pattern URL_IN_TEXT =
            java.util.regex.Pattern.compile("(?i)\\b(https?)://([^\\s/?#\"'<>]*)([^\\s?#\"'<>]*)([?#][^\\s\"'<>]*)?");
    private static final java.util.regex.Pattern OPAQUE_SEGMENT =
            java.util.regex.Pattern.compile("[A-Za-z0-9]{12,}|[A-Za-z0-9_~-]{32,}");

    /**
     * Log-safe text: every URL keeps scheme, host and path shape, but its query/fragment, any
     * user:password@ part and long opaque path segments (debrid/stream tokens) are masked.
     */
    static String redactUrls(String text) {
        if (text == null || text.indexOf("://") < 0) return text;
        java.util.regex.Matcher m = URL_IN_TEXT.matcher(text);
        StringBuffer out = new StringBuffer();
        while (m.find()) {
            String host = m.group(2);
            int at = host.lastIndexOf('@');
            if (at >= 0) host = "***@" + host.substring(at + 1);
            // Sentence punctuation right after the URL ("(https://h/p?a=b)") is not part of it.
            String last = m.group(4) != null ? m.group(4) : m.group(3);
            int cut = last.length();
            while (cut > 0 && ")]},.;:!".indexOf(last.charAt(cut - 1)) >= 0) cut--;
            String trailing = last.substring(cut);
            String pathText = m.group(4) != null ? m.group(3) : last.substring(0, cut);
            StringBuilder path = new StringBuilder();
            String[] parts = pathText.split("/", -1);
            for (int i = 0; i < parts.length; i++) {
                if (i > 0) path.append('/');
                String part = parts[i];
                path.append(isOpaqueToken(part) ? "<token>" : part);
            }
            String tail = m.group(4) == null ? "" : m.group(4).substring(0, 1) + "<redacted>";
            m.appendReplacement(out, java.util.regex.Matcher.quoteReplacement(
                    m.group(1) + "://" + host + path + tail + trailing));
        }
        m.appendTail(out);
        return out.toString();
    }

    /** A 12+ char alphanumeric (or 32+ char url-safe) run holding a digit and a letter: an id/token, not a word. */
    private static boolean isOpaqueToken(String part) {
        if (!OPAQUE_SEGMENT.matcher(part).matches()) return false;
        boolean digit = false;
        boolean letter = false;
        for (int i = 0; i < part.length(); i++) {
            char c = part.charAt(i);
            if (c >= '0' && c <= '9') digit = true;
            else if (Character.isLetter(c)) letter = true;
        }
        return digit && letter;
    }

    private static final class Session {
        private final Activity activity;
        private final StringBuilder debugLog = new StringBuilder();
        private final List<Segment> segments = new ArrayList<>();
        private String zeroConflictLogKey = "";
        private final Set<String> autoSkipped = new HashSet<>();
        /** The viewer explicitly undid this segment's auto-skip: never auto-skipped again (button still shows). */
        private final Set<String> undoneSkips = new HashSet<>();
        /** The segments auto-skipped in this media: carryOverSkipState reads them too, so a window refined later is never skipped twice. */
        private final List<Segment> skippedSegs = new ArrayList<>();
        /** SP-337: this media's own automatic skips (window, landing, time), at most 8: a longer range of the same opening may skip on. */
        private final ArrayList<ExtendSkip.Done> extendDone = new ArrayList<ExtendSkip.Done>();
        /** SP-337: uptime ms of the last backward jump of the playhead (the viewer going back), 0 = none. */
        private long lastBackAt;
        /** The lookups started before the file duration was known (durationHold decides what waits for it). */
        private boolean earlyLookups;
        /** durationHold for the combine pass running now: the one answer every "lookups answered" test reads. */
        private boolean durationHoldNow;
        private boolean durationHoldWas;
        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (closed) return;
                try {
                    poll();
                } catch (Throwable error) {
                    log("ERROR poll: " + error);
                }
                if (!closed) MAIN.postDelayed(this, POLL_MS);
            }
        };
        private final Runnable precise = new Runnable() {
            @Override
            public void run() {
                if (closed) return;
                try {
                    poll();
                } catch (Throwable error) {
                    log("ERROR poll: " + error);
                }
            }
        };
        boolean closed;
        /** PK-15 fired on this session: its late polls must never switch again. */
        private boolean pk15Switched;
        /** PK-15 header verification in flight (one NETWORK task per episode at a time). */
        private boolean pk15Probing;
        boolean debugEnabled;
        private boolean debugDialogShown;
        private Dialog debugDialog;
        private View anchor;
        private SkipPlayer player;
        private int priority;
        private long attachedAt;
        private boolean seenAlive;
        private long deadSince;
        // media resolution
        private String identity;
        private String loadedKey;
        private long fetchedLength;
        private String[] cachedVideoId;
        private String lastSnapshot;
        private MediaInfo pendingInfo;
        private long readySince;
        private long nextInfoAt;
        private int infoAttempts;
        private int fetchGeneration;
        private boolean aniDone;
        private boolean introDone;
        private boolean aniDeferred;
        private boolean skipDeferred;
        private List<Segment> introResult;
        private List<Segment> aniResult;
        /** A failed source has a refetch scheduled: the lookup is not final yet. */
        private boolean aniRetryPending;
        private boolean introRetryPending;
        // chapters of the file itself (exact ground truth) + online timings, merged in combine()
        private int mediaGeneration = nextMediaGeneration();
        /** Bumped on in-place error / IDLE restarts so LiveEar gets a fresh item token without cancelling lookups. */
        private int liveEarGen;
        private boolean sawIdleAfterAlive;
        private long skippedAt;
        private boolean chaptersRequested;
        /** SP-145: the head-start reader has not been started for this file yet and may still be. */
        private boolean prelistenPending;
        /** SP-347e: this file's held copies were asked for once; a late tick never replaces the next episode's offer. */
        private boolean prelistenOffered;
        /** SP-145: the video this session started a head start for (null: none); close() ends that one only. */
        private String prelistenVid, prelistenUrl;
        /** True until Stremio's own ids prove "series" (fail closed): no segments, no lookups, no Next pill. */
        private boolean movie = true;
        private boolean kindResolved;
        private int kindAttempts;
        private long nextKindAt;
        private boolean chaptersDone;
        private long chaptersStartedAt;
        /** Bounded retries when the chapter fetch yields nothing (same media only). */
        private int chapterRetries;
        /** Ownership token: the newest chapter read; a late result from an older read cannot clobber it. */
        private int chapterFetchSeq;
        /** Failed landings per segment key (U3): auto-skip re-arms at most MAX_REARMS times. */
        private final Map<String, Integer> landFails = new java.util.HashMap<>();
        /** Preview found by subtitle tail or live cue; re-added by every re-merge (U4). */
        private Segment cuePreview;
        /** IntroDB.app post_credits scene of this media, extracted in combine(); never skippable. */
        private Segment appPostCredits;
        private Uri chapterUri;
        private List<MkvChapters.Chapter> chapters;
        private List<Segment> online;
        private String onlineSource;
        private long onlineStartedAt;
        private String appliedSignature;
        private String lastSanityLogKey;
        /** One-ahead result for this file (lowest source); empty until verified. */
        private List<Segment> oneAheadSegs = new ArrayList<>();
        private final Set<String> provisionalThemes = new HashSet<>();
        /** True when a detector result for this exact file was loaded, even with zero ranges. */
        private boolean oneAheadHasResult;
        /** SP-354: that result is the theme stage's song alone: no detector run finished, so no detector-first rule. */
        private boolean oneAheadSongOnly;
        /** CR-3: how far the listener, a whole ending song or the names on screen verified the credits (0 = not at all). */
        private double creditsVerifiedTo;
        /** Text-scan credits start for this file (NaN when none); merged at combine. */
        private double textCreditsStart = Double.NaN;
        /** Text rule that fired ("T3"/"R6"/"none"); strong rules win the early-text case. */
        private String textCreditsRule = "none";
        /** The stored text result may be skipped automatically (guard: roll found, not mark-only); else a button only. */
        private boolean textCreditsAuto;
        /** The stored credits end (NaN: to the end of the file) and the guard's roll start (NaN: none) of the text result. */
        private double textCreditsEnd = Double.NaN, textCreditsRoll = Double.NaN;
        /** CR-28: the last run of names seen on the frames (NaN: not known): only its end may lengthen another credits range. */
        private double textNamesFrom = Double.NaN, textNamesEnd = Double.NaN;
        /** The text and theme ranges shown for each file in this process (PlayingMemo): later loads cannot move them once they matter. */
        private final app.tikkamasalla.stremio.oneahead.PlayingMemo playingMemo =
                new app.tikkamasalla.stremio.oneahead.PlayingMemo();
        /** A stored text result (found or finished-empty) was read for this file: the playing scan is not needed. */
        private boolean textStored;
        /** Text-scan preview card start for this file (NaN when none); merged at combine
         * only when no chapter/database/detector preview exists. */
        private double textPreviewStart = Double.NaN;
        /** Preview card rule that fired ("preview-card-*"/"none"). */
        private String textPreviewRule = "none";
        /** Audio refs/trough for the strict-detector credits (0/false when unknown). */
        private int oneAheadAudioRefs;
        private boolean oneAheadAudioTrough;
        /** Per strict-detector range evidence (refs + start silence edge), keyed by label|start|end. */
        private final Map<String, app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg> oneAheadSegByKey =
                new java.util.HashMap<>();
        /** Latest IntroDB chain: raw per-source ranges for the detector-first quorum. */
        private IntroChain introChain;
        private boolean oneAheadAsked;
        private long oneAheadSeenDone = app.tikkamasalla.stremio.oneahead.OneAheadTrigger.doneSeq();
        /** SP-77d: monotonic fetch token; a stale failure release cannot clear a newer ask. */
        private int oneAheadAskSeq, sp77dProbeAttempts;
        /** SP-77d: next retry uptime ms + permanent-failure latch (bounded retries). */
        private long sp77dNextProbeAtMs;
        private boolean sp77dProbePermanent;
        // playback tracking
        private double lastPos = -1;
        private double flowPos = -1;
        private int flowTicks;
        private int steadyTicks;
        private long lastPollAt;
        /** Uptime ms of the last observed position jump (a viewer seek landing, or resume/start). */
        private long lastJumpAt;
        /** SP-137: this item's own automatic skips, {from s, to s, uptime ms, landed 0/1, wait s}, newest last, at most 8 (see LateArrival). */
        private final ArrayList<double[]> ownSkips = new ArrayList<double[]>();
        /** Playback diary: stall tracker and the once-per-media play event. */
        private PlaybackDiary.Stall stall = new PlaybackDiary.Stall();
        private boolean diaryPlay;
        /** The early-outro guard has written its line for this play. */
        private boolean outroGuardNoted;
        private Segment current;
        private boolean currentBySeek;
        private boolean currentByJump;
        private final Map<String, Integer> jumpSkips = new java.util.HashMap<>();
        private long lastSeekKeyAt;
        /** Key of the segment a viewer seek landed in (or just before): no auto-skip until playback leaves it. */
        private String seekHoldKey;
        /** Uptime ms of the last apply(): when the current segment list became known. */
        private long segmentsKnownAt;
        /** SP-346: when each range was first delivered to the player this media (LateArrival.knownSince). */
        private final List<LateArrival.Known> knownBook = new ArrayList<>();
        private long firstPlayingAt;
        /** First READY observation of this media (the first frame is not earlier); 0 = not yet. */
        private long firstReadyAt;
        /** Pre-frame skip (PreSkip): first frame on the surface, moving picture seen, start position. */
        private boolean firstFrameRendered;
        private boolean everPlayed;
        private double initialPos = -1;
        private boolean preSkipDone;
        /** Raw per-source IntroDB ranges handed off from PreSkips (when introChain is null). */
        private List<Segment> preIntroRaw;
        private boolean preSkipMissLogged;
        private boolean preSkipDeferLogged;
        private boolean buttonHoldLogged;
        /** Post-frame notice held back by a pre-frame skip, shown when the first frame renders. */
        private String pendingPreSkipNotice;
        /** Origin of a held pre-frame notice: the watched position before the skip, for the undo. */
        private double pendingPreSkipUndoFromSec = -1;
        private Segment pendingPreSkipUndoSeg;
        private boolean chapterTimingPending;
        private long lastTraceAt;
        private boolean inheritSeek;
        /** Shadow SkipDecision wiring: dedup keys per episode, plus per-episode agree/differ counts. */
        private final java.util.Map<String, Boolean> skipDecisionSeen = new java.util.HashMap<>();
        private String skipDecisionEp;
        private int skipDecisionSegs, skipDecisionAgree, skipDecisionDiffer;
        private long guardUntil;
        private double guardTarget;
        private Segment guardSegment;
        private long landingCheckAt;
        /** EXACT seek params stay active until the async seek lands (see exactSeek). */
        private long restoreSeekAt;
        /** EOF auto-advance fired once per media (see maybeShowNext). */
        private boolean eofAutoAdvanced;
        /** Cached nextVideoState() (1 yes, 0 none, -1 unknown) and when it was read. */
        private int nextState = -1;
        private long nextStateAt;
        /** Deduplication key for the pre-credits hold log/diary entry in maybeShowNext. */
        private String nextHoldLogKey;
        /** Subtitle-tail preview scan fired once per media. */
        private boolean subPreviewRequested;
        private final Set<String> subUrlsChecked = new HashSet<>();
        /** OP-26: dedup key for log-only Op26RecapShadow telemetry per (vid, introStart). */
        private String op26ShadowLogged = "";
        private String op26cCheckedKey = "";
        /** SP-346: vid@span of the recap guess last offered as a button ("" = none). */
        private String op26cOffered = "";
        // overlay + keys
        private FrameLayout host;
        private SkipButton pill;
        private boolean pillShown;
        /** Something else is in the resting place: the button stays raised until it goes away (one glide, no bobbing). */
        private boolean placeTaken;
        /** Time left in the episode when the Next Episode button appeared; the full length of its countdown. */
        private long nextWaitMs;
        private boolean armed;
        private boolean manualArmed;
        private boolean okDownConsumed;
        private long lastOtherKeyAt;
        // NextPrep: video the next episode was prepared for, last window check.
        private String prepKey;
        private final NextGate nextGate = new NextGate(); // SP-41h: which gate stopped prepareNext
        private long prepCheckedAt;
        // Playing episode's addon transports for its audio job, refreshed at most every 2 s.
        private String playStreamTransport = "", playMetaTransport = "";
        private long playTransportAt;
        private String playSelLang = "";
        private int playSelChannels, playAudioTracks;
        // One-ahead lookup not yet sent: the prepared next episode is kept until the
        // current file's length is known (only the tab/auto path with a known length
        // can price the lookup). Retried from the latched branch below, once.
        private String pendingLookupNext;
        private Segment pillSegment;
        private boolean nextPill;
        private long noticeUntil;
        /** Last auto-skip origin while its notice is up: an armed OK/tap goes back there. */
        private double undoFromSec = -1;
        private Segment undoSegment;
        private Window.Callback originalCallback;
        private KeyCallback keyCallback;
        private Object fragment;
        private Method controlsVisibleMethod;
        // coloured skip marks on the progress bar (SeekMarks)
        private final SeekMarks.Controller seekMarks = new SeekMarks.Controller();
        private double[] markStart = new double[8];
        private double[] markEnd = new double[8];
        private String[] markLabel = new String[8];
        private SeekMarks.Mark[] markList;
        private long markSig;

        /** Phone UI (2.x): the pill is tapped, no D-pad arming, lifted higher while Stremio's controls are up. */
        private boolean touchUi() {
            return player instanceof PortSkipPlayer && PhoneOverlay.isPhone();
        }

        /** A touch landed anywhere in the window: Stremio's controls are (probably) up for ~3 s, like after a D-pad key. */
        void onTouchDown() {
            if (!closed && touchUi()) lastOtherKeyAt = SystemClock.uptimeMillis();
        }

        /** Makes the pill/card tappable on the phone; focus stays off so Stremio's own controls keep it. */
        private void wireTouch(final View target) {
            if (!touchUi()) return;
            try {
                target.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
                target.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (closed || !pillShown || (pillSegment == null && !nextPill && !isUndoNotice())) return;
                        log("Button activated via touch");
                        triggerPillAction();
                    }
                });
                target.setFocusable(false);
                target.setFocusableInTouchMode(false);
            } catch (Throwable error) {
                log("ERROR touch: " + error);
            }
        }

        /** The player's session log (an exact-seek lookup failure is reported through it). */
        private final SkipPlayer.Logger playerLogger = new SkipPlayer.Logger() {
            @Override
            public void log(String message) {
                Session.this.log(message);
            }
        };

        /** Re-runs the pre-frame gate after the player leaves IDLE (see onPlaybackStateChanged). */
        private final Runnable preSkipRetry = new Runnable() {
            @Override
            public void run() {
                if (!closed) maybePreSkip();
            }
        };

        /** Logs where a seek really landed (NEXT_SYNC reports SEEK_ADJUSTMENT to a keyframe). */
        private final SkipPlayer.Listener listener = new SkipPlayer.Listener() {
            @Override
            public void onSeekLanding(boolean adjusted, long fromMs, long toMs) {
                app.tikkamasalla.stremio.oneahead.OneAheadTrigger.noteSeek();
                // The app's own start/resume seek before any motion defines the start position.
                if (!everPlayed) initialPos = toMs / 1000.0;
                if (SystemClock.uptimeMillis() - skippedAt > 4000L) return;
                log("Landing " + (adjusted ? "adjusted keyframe" : "seek")
                        + ": " + fmt3(fromMs / 1000.0) + "s -> "
                        + fmt3(toMs / 1000.0) + "s");
            }

            @Override
            public void onTracksChanged() {
                try {
                    if (!closed && !movie) maybeStartSubPreviewScan();
                } catch (Throwable ignored) {
                }
            }

            @Override
            public void onFirstFrameRendered() {
                if (firstFrameRendered) return;
                firstFrameRendered = true;
                try { android.net.Uri u = player == null ? null : player.mediaUri(); if (u != null) FailedStart.pictureShown(String.valueOf(u)); } catch (Throwable ignored) { } // SP-258 B1
                double pos = -1;
                try {
                    if (player != null) pos = player.positionMs() / 1000.0;
                } catch (Throwable ignored) {
                }
                log("First frame rendered (pos=" + fmt3(pos) + "s)");
                // The picture is up: a held pre-frame notice may show now (posted, as below).
                if (pendingPreSkipNotice != null) {
                    final String held = pendingPreSkipNotice;
                    pendingPreSkipNotice = null;
                    final double heldUndoFrom = pendingPreSkipUndoFromSec;
                    final Segment heldUndoSeg = pendingPreSkipUndoSeg;
                    pendingPreSkipUndoFromSec = -1;
                    pendingPreSkipUndoSeg = null;
                    final int media = mediaGeneration;
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            if (!closed && media == mediaGeneration) {
                                undoFromSec = heldUndoFrom;
                                undoSegment = heldUndoSeg;
                                showNotice(held, PREFRAME_NOTICE_MS);
                            }
                        }
                    });
                }
                // Last chance for a deferred pre-frame skip (narrowest bounds landed).
                if (!closed && !preSkipDone) {
                    MAIN.removeCallbacks(preSkipRetry);
                    MAIN.post(preSkipRetry);
                }
                // SP-300: push playerPlaying + duration to OneAhead immediately on first frame
                // instead of waiting up to 2 s for the next periodic poll tick.
                if (!closed) {
                    final int ffMedia = mediaGeneration;
                    MAIN.post(new Runnable() {
                        @Override public void run() {
                            if (!closed && ffMedia == mediaGeneration) sp300PushFirstFramePlayingTick();
                        }
                    });
                }
            }

            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                if (isPlaying) everPlayed = true;
            }

            @Override
            public void onPlaybackStateChanged(int state) {
                // Segments that arrived while a deferred prepare() held the player in IDLE
                // were denied there; retry as soon as it leaves IDLE instead of waiting for
                // the next poll, which fast playback can beat. Posted, not run inline: this
                // callback fires inside prepare(), and the app's own start/resume seek may
                // be its next statement - the posted retry runs after that seek lands, still
                // before any frame can render.
                if (!closed && state == SkipPlayer.STATE_IDLE && seenAlive && (player == null || !player.playerError())) {
                    sawIdleAfterAlive = true;
                }
                if (!closed && (state == SkipPlayer.STATE_BUFFERING || state == SkipPlayer.STATE_READY)) {
                    if (sawIdleAfterAlive) {
                        sawIdleAfterAlive = false;
                        liveEarGen++;
                    }
                    MAIN.removeCallbacks(preSkipRetry);
                    MAIN.post(preSkipRetry);
                }
            }

            @Override
            public void onPlayerError() {
                if (!closed) {
                    sawIdleAfterAlive = false;
                    liveEarGen++;
                    sp193PlayerError(); // SP-193: an error before the first picture arms the failed-start wait
                }
            }

            @Override
            public void onPlaylistChanged() {
                try {
                    if (closed || player == null || identity == null) return;
                    Object nowId;
                    try {
                        nowId = player.mediaIdentity();
                    } catch (Throwable ignored) {
                        nowId = null;
                    }
                    if (nowId == null || String.valueOf(nowId).isEmpty() || !nowId.equals(identity)) return;
                    // SP-305: Stremio attaches external addon subtitles by re-preparing the active stream
                    // in a MergingMediaSource without entering STATE_IDLE or calling resetMedia(). Bump
                    // liveEarGen for a fresh token and mark a one-shot same-item reload in LiveEar so
                    // releasing the pre-merge SampleQueue never retires the still-playing episode.
                    liveEarGen++;
                    String prefix = System.identityHashCode(Session.this) + ":";
                    String[] c = lastLiveEarIdentity;
                    if (c != null && c.length > 5 && c[5] != null && c[5].startsWith(prefix)) {
                        lastLiveEarIdentity = new String[]{"", "", "0", "", "0", ""};
                    }
                    app.tikkamasalla.stremio.liveear.LiveEar.onSameItemReload(prefix);
                } catch (Throwable ignored) { }
            }

            @Override
            public void onCueTexts(List<CharSequence> texts) {
                try {
                    if (!closed && !movie) onLiveCues(texts);
                } catch (Throwable ignored) {
                }
            }
        };

        Session(Activity activity) {
            this.activity = activity;
        }

        void offer(View view, SkipPlayer next, int nextPriority) {
            if (next.sameAs(player)) {
                // Phone: every stream load gets a fresh anchor (PhoneOverlay); the old one is already detached.
                if (nextPriority > priority || (view != anchor && PhoneOverlay.isPhone())) {
                    anchor = view;
                    priority = nextPriority;
                    fragment = null;
                }
                return;
            }
            if (player != null && nextPriority < priority && !playerDead()) {
                log("HOOK ignored (same playback): " + next.getClass().getName());
                return;
            }
            log("HOOK " + view.getClass().getName() + " player=" + next.engineName()
                    + " prio=" + nextPriority);
            boolean wasRunning = player != null;
            flushSeekRestore(); // the old engine may still be on EXACT (same engine, new wrapper)
            try {
                if (player != null) player.setListener(null);
                next.setLogger(playerLogger);
                next.setListener(listener);
            } catch (Throwable error) {
                log("ERROR listener: " + error);
            }
            player = next;
            priority = nextPriority;
            anchor = view;
            fragment = null;
            attachedAt = SystemClock.uptimeMillis();
            seenAlive = false;
            deadSince = 0;
            resetMedia();
            if (debugEnabled && !debugDialogShown) {
                debugDialogShown = true;
                showDebugDialog();
            }
            if (!wasRunning) {
                MAIN.post(tick);
            }
        }

        /**
         * Forgets everything about the previous media. The player's own seek-mode lookup stays
         * (it belongs to the SkipPlayer). inheritSeek carries an exact-seek
         * state from one segment to the next of the SAME media, so it is cleared here.
         */
        private void resetMedia() {
            MAIN.removeCallbacks(preSkipRetry); // a retry queued for the old media must not run on the new one
            clearLiveEarCache(this); // retire the old item in the listener: never inherit its identity
            try {
                String newVideo = "";
                try {
                    android.net.Uri u = player == null ? null : player.mediaUri();
                    newVideo = u == null ? "" : u.toString();
                } catch (Throwable ignored) {
                }
                SubGapShadow.clearForVideo(newVideo);
            } catch (Throwable ignored) {
            }
            identity = null;
            loadedKey = null;
            fetchedLength = -1;
            cachedVideoId = null;
            lastSnapshot = null;
            pendingInfo = null;
            readySince = 0;
            nextInfoAt = 0;
            infoAttempts = 0;
            fetchGeneration++;
            mediaGeneration = nextMediaGeneration();
            pk15Switched = false;
            pk15Probing = false;
            liveEarGen = 0;
            sawIdleAfterAlive = false;
            clearLastAudio();
            aniDone = false;
            introDone = false;
            aniDeferred = false;
            skipDeferred = false;
            if (introChain != null) {
                introChain.superseded = true;
                introChain = null;
            }
            preIntroRaw = null;
            introResult = null;
            aniResult = null;
            aniRetryPending = false;
            introRetryPending = false;
            skippedAt = 0;
            // A credits skip lands at the end, so the next episode can be detected before the 2.5 s
            // guard ends; zeroing restoreSeekAt alone would leave a reused player on EXACT.
            flushSeekRestore();
            eofAutoAdvanced = false;
            prepKey = null;
            nextGate.reset();
            prepCheckedAt = 0;
            nextState = -1;
            nextStateAt = 0;
            nextHoldLogKey = null;
            subPreviewRequested = false;
            subUrlsChecked.clear();
            op26ShadowLogged = "";
            op26cCheckedKey = "";
            op26cOffered = "";
            movie = true;
            kindResolved = false;
            kindAttempts = 0;
            nextKindAt = 0;
            segments.clear();
            autoSkipped.clear();
            undoneSkips.clear();
            skippedSegs.clear();
            extendDone.clear(); creditsVerifiedTo = 0;
            lastBackAt = 0;
            earlyLookups = false;
            durationHoldNow = false;
            durationHoldWas = false;
            jumpSkips.clear();
            firstPlayingAt = 0;
            firstReadyAt = 0;
            firstFrameRendered = false;
            everPlayed = false;
            initialPos = -1;
            preSkipDone = false;
            preSkipMissLogged = false;
            preSkipDeferLogged = false;
            buttonHoldLogged = false;
            pendingPreSkipNotice = null;
            pendingPreSkipUndoFromSec = -1;
            pendingPreSkipUndoSeg = null;
            undoFromSec = -1;
            undoSegment = null;
            chapterTimingPending = false;
            lastTraceAt = 0;
            inheritSeek = false;
            segmentsKnownAt = 0;
            knownBook.clear();
            lastJumpAt = 0;
            chaptersRequested = false;
            prelistenPending = false;
            prelistenOffered = false;
            // SP-145: the player left the file the head-start reader was reading (back out, the next file)
            try { app.tikkamasalla.stremio.oneahead.ThemeLivePrelisten.stopAll("media-reset"); } catch (Throwable ignored) { }
            prelistenVid = null; // (review 4) the file this session started a head start for is gone
            prelistenUrl = null;
            chaptersDone = false;
            chaptersStartedAt = 0;
            chapterRetries = 0;
            chapterFetchSeq++;
            landFails.clear();
            cuePreview = null;
            appPostCredits = null;
            chapterUri = null;
            chapters = null;
            online = null;
            onlineSource = null;
            onlineStartedAt = 0;
            appliedSignature = null;
            lastSanityLogKey = null;
            condSeen.clear();
            condLogged.clear();
            condMemo.clear();
            listenerMemo.clear();
            listenerLogged = false;
            listenerCreditsMemo.clear();
            listenerCreditsLogged = false;
            mediaResetAtMs = System.currentTimeMillis();
            playSelLang = "";
            playSelChannels = 0;
            playAudioTracks = 0;
            oneAheadSegs = new ArrayList<>();
            oneAheadHasResult = false;
            oneAheadAsked = false;
            sp77dResetRetryState();
            oneAheadSegByKey.clear();
            provisionalThemes.clear();
            textCreditsStart = Double.NaN;
            textCreditsRule = "none";
            textCreditsAuto = false;
            textCreditsEnd = Double.NaN;
            textCreditsRoll = Double.NaN;
            textNamesFrom = textNamesEnd = Double.NaN;
            textStored = false;
            textPreviewStart = Double.NaN;
            textPreviewRule = "none";
            oneAheadAudioRefs = 0;
            oneAheadAudioTrough = false;
            current = null;
            currentBySeek = false;
            currentByJump = false;
            lastSeekKeyAt = 0;
            seekHoldKey = null;
            segmentsKnownAt = 0;
            knownBook.clear();
            op26cOffered = "";
            lastPos = -1;
            flowPos = -1;
            flowTicks = 0;
            steadyTicks = 0;
            okDownConsumed = false;
            manualArmed = false;
            lastPollAt = 0;
            lastJumpAt = 0;
            ownSkips.clear();
            stall = new PlaybackDiary.Stall();
            diaryPlay = false;
            outroGuardNoted = false;
            SpoilerHide.newPlay();
            guardUntil = 0;
            guardTarget = 0;
            guardSegment = null;
            landingCheckAt = 0;
            lastOtherKeyAt = 0;
            fragment = null;
            controlsVisibleMethod = null;
            // hidePill clears armed, pillSegment, nextPill and noticeUntil; it must see pillShown.
            hidePill(false);
        }

        private boolean playerDead() {
            if (player == null) return true;
            try {
                int state = player.playbackState();
                if (state != SkipPlayer.STATE_IDLE) return false;
            } catch (Throwable error) {
                return true;
            }
            return seenAlive || SystemClock.uptimeMillis() - attachedAt > 15000L;
        }

        /** True while a segment whose auto-skip did not land may be re-armed (at most MAX_REARMS times). */
        boolean rearmAfterMiss(Segment segment) {
            String key = segment.key();
            Integer n = landFails.get(key);
            int next = n == null ? 1 : n + 1;
            landFails.put(key, next);
            return next <= MAX_REARMS;
        }

        private void close(String why) {
            if (closed) return;
            closed = true;
            clearLiveEarCache(this); // retire the old item in the listener: never inherit its identity
            app.tikkamasalla.stremio.oneahead.OneAheadTrigger.notePlayerGone();
            // SP-145: the player is gone: a head-start reader no job has taken must not read on (Back before the first picture)
            // (review 3: only this session's own; the next episode's pick can come before this close)
            try {
                if (prelistenVid != null) {
                    app.tikkamasalla.stremio.oneahead.ThemeLivePrelisten.stopUnadopted(prelistenVid, prelistenUrl, "session-closed");
                }
                prelistenVid = null;
                prelistenUrl = null;
            } catch (Throwable ignored) { }
            if (!pk15Switched) Pk15Switch.reset();
            try { String pv = prepVideoId(); app.tikkamasalla.stremio.oneahead.ThemeLiveStage.sp188Cancel(pv); app.tikkamasalla.stremio.oneahead.ThemeLiveStage.sp196Leave(pv); } catch (Throwable ignored) { } // SP-188/196: the viewer left
            log("Session closed: " + why);
            try {
                if (skipDecisionEp != null && skipDecisionSegs > 0) {
                    log("skip-decision summary segs=" + skipDecisionSegs + " agree=" + skipDecisionAgree + " differ=" + skipDecisionDiffer);
                }
            } catch (Throwable ignored) {
            }
            skipDecisionEp = null;
            skipDecisionSegs = 0;
            skipDecisionAgree = 0;
            skipDecisionDiffer = 0;
            skipDecisionSeen.clear();
            PlaybackDiary.ev(activity, "end", "why", why, "pos", lastPos);
            try {
                if (player != null) player.setListener(null);
            } catch (Throwable ignored) {
                // Player already released.
            }
            MAIN.removeCallbacks(tick);
            MAIN.removeCallbacks(precise);
            hidePill(false);
            seekMarks.clear();
            ComposeSeekMarks.publish(null);
            try {
                if (debugDialog != null && debugDialog.isShowing()) debugDialog.dismiss();
            } catch (Throwable ignored) {
                // Window already gone.
            }
            debugDialog = null;
            if (host != null && pill != null) {
                try {
                    host.removeView(pill);
                } catch (Throwable ignored) {
                    // View already gone with the window.
                }
            }
            try {
                Window window = activity.getWindow();
                if (window != null && keyCallback != null && window.getCallback() == keyCallback) {
                    window.setCallback(originalCallback);
                }
            } catch (Throwable ignored) {
                // Activity window already torn down.
            }
            if (keyCallback != null) keyCallback.session = null;
            SESSIONS.remove(activity);
        }

        // ---------------------------------------------------------------- poll

        private void poll() {
            long now = SystemClock.uptimeMillis();
            if (activity.isFinishing() || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) {
                close("activity finished");
                return;
            }
            int state;
            boolean playing;
            boolean playWhenReady;
            double pos;
            long durationMs;
            try {
                state = player.playbackState();
                playing = player.isPlaying();
                playWhenReady = player.playWhenReady();
                pos = player.positionMs() / 1000.0;
                durationMs = player.durationMs();
            } catch (Throwable error) {
                state = SkipPlayer.STATE_IDLE;
                playing = false;
                playWhenReady = false;
                pos = 0;
                durationMs = -1;
            }
            stall.update(state == SkipPlayer.STATE_BUFFERING || state == SkipPlayer.STATE_IDLE, now, (long) (pos * 1000.0));
            if (playing) everPlayed = true;
            if (state == SkipPlayer.STATE_READY && firstReadyAt == 0) {
                firstReadyAt = now;
                if (chapterTimingPending) {
                    chapterTimingPending = false;
                    log("chapter read at stream start (" + (now - chaptersStartedAt) + "ms before first frame)");
                }
            }
            if (state != SkipPlayer.STATE_IDLE) {
                seenAlive = true;
                deadSince = 0;
            }
            boolean anchorGone = anchor != null && Build.VERSION.SDK_INT >= 19
                    && !anchor.isAttachedToWindow() && now - attachedAt > 3000L;
            if (playerDead() || anchorGone) {
                hidePill(false);
                if (deadSince == 0) deadSince = now;
                if (now - deadSince > 2500L) close(anchorGone ? "view detached" : "player released");
                return;
            }
            prepareNext(state, playing, pos, durationMs, now);

            if (!IntroSkipPrefs.isEnabled(activity)) {
                // Master off: no lookups, no chapter reads, no intro/recap/credits/preview pill. Keep
                // the clock current so switching it back on mid-playback does not look like a user
                // seek. The Next-episode pill is not an intro feature: it only needs series-or-movie.
                current = null;
                lastPos = pos;
                lastPollAt = now;
                resolveMedia(now, durationMs, true);
                refreshSeekMarks(now, durationMs, false);
                if (pillShown && !nextPill) hidePill(true);
                if (!movie && maybeShowNext(pos, durationMs, playWhenReady, now)) {
                    updatePillPosition();
                } else if (pillShown && nextPill && (movie || !playWhenReady)) {
                    hidePill(true);
                }
                return;
            }
            resolveMedia(now, durationMs, false);
            if (initialPos < 0 && identity != null && state != SkipPlayer.STATE_IDLE) initialPos = pos;
            refreshSeekMarks(now, durationMs, true);
            if (movie) {
                // Movies are never skipped: no segments, no pill, no lookups.
                current = null;
                lastPos = pos;
                lastPollAt = now;
                if (pillShown) hidePill(true);
                return;
            }
            combine(now);
            if (maybePreSkip()) return;
            // Backup flush: the first-frame callback normally shows a held notice.
            if (pendingPreSkipNotice != null && firstFrameRendered) {
                String held = pendingPreSkipNotice;
                pendingPreSkipNotice = null;
                undoFromSec = pendingPreSkipUndoFromSec;
                undoSegment = pendingPreSkipUndoSeg;
                pendingPreSkipUndoFromSec = -1;
                pendingPreSkipUndoSeg = null;
                showNotice(held, PREFRAME_NOTICE_MS);
            }
            // Retry a FAILED chapter fetch (null = I/O error), bounded and spaced.
            // A clean empty result (chapterless file) is never retried: extra
            // range connections risk the playback itself on strict hosts.
            boolean chaptersFailed = chaptersRequested && chaptersDone && chapters == null;
            boolean chaptersStalled = chaptersRequested && !chaptersDone
                    && now - chaptersStartedAt > 30000L;
            if ((chaptersFailed || chaptersStalled) && chapterRetries < 3 && chapterUri != null
                    && now - chaptersStartedAt > 15000L) {
                chapterRetries++;
                chaptersDone = false;
                log("Chapters missing (" + (chaptersStalled ? "stalled" : "fetch failed")
                        + "), retrying fetch (" + chapterRetries + "/3)");
                startChapters(chapterUri);
            }

            long elapsed = lastPollAt == 0 ? POLL_MS : now - lastPollAt;
            boolean jumpedBack = lastPos >= 0 && pos < lastPos - 0.75;
            boolean jumpedForward = lastPos >= 0 && pos > lastPos + elapsed / 1000.0 * 2.5 + 1.0;
            boolean jumped = jumpedBack || jumpedForward;
            double moved = flowPos < 0 ? 0 : pos - flowPos;
            flowPos = pos;
            if (!playing || moved < 0 || moved >= 1.5) {
                flowTicks = 0;
            } else if (moved > 0) {
                flowTicks++;
                if (steadyTicks < 10) steadyTicks++;
            }
            // Compose engines (PortSkipPlayer) never emit Media3's onFirstFrameRendered or
            // onIsPlayingChanged callbacks. Mark playback live as soon as the playhead advances
            // so at-start Skip buttons never sit hidden for PreSkip.HOLD_MAX_MS (10 s) and
            // held pre-frame skip notices display immediately on first moving picture.
            if (!(player instanceof Media3SkipPlayer) && playing && flowTicks >= 1) {
                everPlayed = true;
                if (!firstFrameRendered) {
                    firstFrameRendered = true;
                    log("First frame inferred (PortSkipPlayer, pos=" + fmt3(pos) + "s)");
                    if (pendingPreSkipNotice != null) {
                        String held = pendingPreSkipNotice;
                        pendingPreSkipNotice = null;
                        undoFromSec = pendingPreSkipUndoFromSec;
                        undoSegment = pendingPreSkipUndoSeg;
                        pendingPreSkipUndoFromSec = -1;
                        pendingPreSkipUndoSeg = null;
                        showNotice(held, PREFRAME_NOTICE_MS);
                    }
                    sp300PushFirstFramePlayingTick();
                }
            }
            // If the user rewinds to before a previously skipped segment (> 2 s before its start),
            // re-arm auto-skip for that segment so playing naturally into it skips again.
            if (jumpedBack && (!autoSkipped.isEmpty() || !jumpSkips.isEmpty())) {
                for (Segment s : segments) {
                    if (pos < s.startSeconds - 2.0 && (wasSkipped(s) || jumpSkips.containsKey(s.key()))) {
                        autoSkipped.remove(s.key());
                        jumpSkips.remove(s.key());
                        landFails.remove(s.key());
                        log("Re-armed " + s.label + " after rewind before start (pos=" + fmt(pos) + "s)");
                    }
                }
            }
            lastPos = pos;
            lastPollAt = now;
            if (playing && firstPlayingAt == 0) firstPlayingAt = now;
            if (now - lastTraceAt >= 1000L && sysprop("debug.aniskip.trace")) {
                lastTraceAt = now;
                log("TRACE pos=" + fmt3(pos) + " state=" + state + (playing ? " playing" : " paused"));
            }

            if (landingCheckAt != 0 && now >= landingCheckAt && playing) {
                landingCheckAt = 0;
                log("Position 1 s after skip: " + fmt3(pos) + "s (target " + fmt3(guardTarget) + "s)");
                PlaybackDiary.ev(activity, "landed", "pos", pos, "target", guardTarget);
            }
            if (restoreSeekAt != 0 && now >= restoreSeekAt) {
                restoreSeekAt = 0;
                restoreSeekParameters();
            }
            if (guardUntil != 0) {
                // Wait out the full guard window (plus any seek buffering) before
                // judging the landing: ExoPlayer masks getCurrentPosition() to the
                // seek target immediately, before decoding catches up. Acting on
                // the masked position clears the guard while the seek is in flight.
                boolean seekBuffering = state == SkipPlayer.STATE_BUFFERING && now - skippedAt < 6000L;
                if (now < guardUntil || seekBuffering) {
                    updatePillPosition();
                    if (noticeUntil != 0 && now > noticeUntil) hidePill(true);
                    return;
                }
                // SP-137 (review): our own skip counts for LateArrival only once it has landed. The position must be
                // the decoded one (READY; when the 6 s cap above ends the wait the player may still be loading the
                // seek, and the position is then only the masked target) and no seek key may have followed the skip.
                boolean ownLanded = state == SkipPlayer.STATE_READY && lastSeekKeyAt < skippedAt;
                LateArrival.settleOwnSkip(ownSkips, skippedAt, ownLanded ? pos : Double.NaN,
                        (now - skippedAt) / 1000.0, 2.0);
                // SP-140: a seek key after our skip with the playhead back before the target is the viewer going
                // back (to watch what was skipped), not a landing that missed: nothing is re-armed, and it is handed
                // to the viewer-seek rules below as the seek landing it is.
                boolean viewerBack = LateArrival.guardVerdict(pos, guardTarget, 2.0, lastSeekKeyAt, skippedAt)
                        == LateArrival.GUARD_VIEWER_SEEK;
                if (guardSegment != null && pos < guardTarget - 2.0) {
                    if (viewerBack) {
                        log("Viewer seek inside the guard window (pos=" + fmt3(pos) + "s, target="
                                + fmt3(guardTarget) + "s): not re-arming " + guardSegment.label + " as a missed landing");
                    } else if (rearmAfterMiss(guardSegment)) {
                        autoSkipped.remove(guardSegment.key());
                        autoSkipped.remove(guardSegment.label);
                        log("Auto-skip did not land (pos=" + fmt3(pos) + "s < target="
                                + fmt3(guardTarget) + "s), re-arming " + guardSegment.label);
                    } else {
                        log("Auto-skip did not land (pos=" + fmt3(pos) + "s < target="
                                + fmt3(guardTarget) + "s) " + MAX_REARMS + " times: giving up on "
                                + guardSegment.label + ", button only");
                    }
                }
                guardUntil = 0;
                guardSegment = null;
                jumped = false;
                jumpedBack = false;
                jumpedForward = false;
                if (viewerBack) { // SP-140: the polls inside the guard window swallowed this jump: restore it
                    jumped = true;
                    jumpedBack = true;
                }
                if (playing) flowTicks = 3;
            }
            // A viewer seek landing (never our own skip: the guard above clears `jumped`).
            if (jumped) lastJumpAt = now;
            if (jumpedBack) lastBackAt = now; // SP-337: after this no earlier skip may be extended
            // A viewer seek owns the position now: the way back would clobber it, so the
            // notice stays but stops offering the undo (the Skip button still shows inside).
            if (jumped && isUndoNotice()) {
                log("Undo expired: viewer seek owns the position now");
                String base = pill == null ? "" : String.valueOf(pill.getText());
                if (base.endsWith(PreSkip.UNDO_SUFFIX)) {
                    base = base.substring(0, base.length() - PreSkip.UNDO_SUFFIX.length());
                }
                clearUndo();
                if (pill != null) {
                    pill.setText(base);
                    styleArmed(false);
                }
            }

            Segment segment = segments.isEmpty() ? null : segmentAt(pos, durationMs);
            if (waitsForSong(segment)) segment = null; // SP-355
            boolean warm = firstPlayingAt != 0 && now - firstPlayingAt > 3000L;
            // A viewer seek (never our own landing: the guard above clears `jumped`, and never the
            // start/resume jump: not warm yet) holds a segment's auto-skip until playback leaves it,
            // no seek key needed (see seekHoldTarget for the forward/backward rules). The button still shows.
            boolean holdNow = false;
            if (seekHoldKey != null && seekHoldReleased(pos)) seekHoldKey = null;
            if (jumped && warm) {
                Segment target = seekHoldTarget(segment, pos, jumpedBack);
                seekHoldKey = target == null ? null : target.key();
                holdNow = target != null && target == segment;
                if (target != null) {
                    log("Viewer seek " + (segment != null ? "into " : "just before ") + target.label
                            + " at " + fmt(pos) + "s (start " + fmt(target.startSeconds)
                            + "s): auto-skip held until playback leaves it");
                }
            }
            if (segment != null && segment == current && holdNow) currentBySeek = true;
            if (segment != current) {
                current = segment;
                // A rewind into the segment (within 3 s of a seek key) or a forward jump deep
                // (>= 15 s) into the segment within 1.2 s of a seek key is a deliberate user seek.
                // Fast-forwarding up to the intro (even when NEXT_SYNC snaps several seconds inside)
                // still auto-skips when the segment has not been skipped yet.
                // Previews are exempt from the forward-lag rule: they sit right after the credits
                // where everyone fast-forwards, so a deep landing must not latch "user seek".
                currentByJump = segment != null && jumped;
                double lag = segment == null ? 0.0 : pos - segment.startSeconds;
                // Previews and auto-credits are exempt from the forward-lag rule:
                // both sit where everyone fast-forwards (post-credits tail),
                // so a deep landing there must not latch "user seek".
                boolean forwardLagBlocked = segment != null && !segment.isPreview()
                        && !(segment.isCredits() && wantsAuto(segment)) && lag >= SEEK_HOLD_FORWARD_LAG_S;
                boolean deliberateSeek = segment != null && warm
                        && ((jumpedBack && now - lastSeekKeyAt < 3000L)
                        || (jumpedForward && now - lastSeekKeyAt < 1200L
                        && (wasSkipped(segment) || forwardLagBlocked)));
                currentBySeek = deliberateSeek || (segment != null && inheritSeek)
                        || (segment != null && segment.key().equals(seekHoldKey));
                // A segment that became known while playback was already inside it looks
                // exactly like a seek landing (deep lag plus the arrival hold): when no
                // seek key and no position jump happened since playback entered it, it ran
                // in on its own, so clear the hold and auto-skip the remainder instead.
                // SP-137: seconds of [start, pos] that our own automatic skips jumped over were not played.
                // SP-346: a seek made before this range reached the player was not a choice to watch it.
                double ownInside = segment == null ? 0.0 : LateArrival.ownSkippedInside(segment.startSeconds, pos,
                        ownSkips, Math.max(lastSeekKeyAt, lastJumpAt));
                long firstKnown = segment == null ? 0L : LateArrival.knownSince(knownBook, segment.label,
                        segment.startSeconds, segment.endSeconds);
                boolean lateArrival = segment != null && LateArrival.shouldAuto(
                        segment.startSeconds, segment.endSeconds, pos, segmentsKnownAt,
                        lastSeekKeyAt, lastJumpAt, firstPlayingAt,
                        wantsAuto(segment), segment.buttonOnly, ownInside, firstKnown);
                if (lateArrival && !LateArrival.shouldAuto(segment.startSeconds, segment.endSeconds, pos,
                        segmentsKnownAt, lastSeekKeyAt, lastJumpAt, firstPlayingAt, true, false, ownInside)) {
                    log("sp346 late arrival after a seek made before " + segment.label + " was known (seek "
                            + (firstKnown - Math.max(lastSeekKeyAt, lastJumpAt)) + " ms earlier)");
                }
                if (lateArrival) {
                    currentBySeek = false;
                    if (segment.key().equals(seekHoldKey)) seekHoldKey = null;
                }
                if (segment != null) {
                    log("Segment entered " + segment.label + " pos=" + fmt(pos) + "s (start "
                            + fmt(segment.startSeconds) + "s, lag " + fmt(lag)
                            + "s, " + (currentBySeek ? "user seek" : lateArrival ? "late arrival" : currentByJump
                            ? "player jump (resume/start)" : "playing") + ")");
                }
            }

            inheritSeek = false;
            Integer jumpCount = segment == null ? null : jumpSkips.get(segment.key());
            boolean autoWanted = segment != null && wantsAuto(segment);
            boolean skippedAlready = segment != null && wasSkipped(segment);
            // SP-337: a longer range of an opening we auto-skipped in part (playhead past that landing, no way back since) skips on.
            boolean extendSkip = skippedAlready && sp337ExtendOk(segment, pos, durationMs);
            boolean jumpAllowed = !currentByJump || jumpCount == null || jumpCount < 3;
            boolean autoPending = segment != null && !currentBySeek && autoWanted
                    && (!skippedAlready || extendSkip) && jumpAllowed
                    && (segment == null || !undoneSkips.contains(segment.key()));
            // Once the decoder has produced 3 steady ticks in this session (or played > 1.5 s),
            // do not require post-seek ticks before firing auto-skip.
            boolean flowReady = flowTicks >= 3 || steadyTicks >= 3
                    || (firstPlayingAt != 0 && now - firstPlayingAt > 1500L);
            shadowPoll(segment, state, playing, playWhenReady, pos, durationMs, now, autoPending, flowReady);
            if (autoPending && playing && flowReady && !noLength(durationMs)) {
                if (currentByJump) jumpSkips.put(segment.key(), jumpCount == null ? 1 : jumpCount + 1);
                if (extendSkip) log("sp337 extend skip from=" + fmt3(pos) + " to=" + fmt3(segment.endSeconds));
                skip(segment, true, pos, durationMs);
                return;
            }

            if (segment == null && playing) {
                // 200 ms polling would show up to 0.2 s of the OP: re-check right at its start.
                boolean recaps = IntroSkipPrefs.isRecapsEnabled(activity);
                boolean creditsOff = IntroSkipPrefs.isCreditsOff(activity);
                boolean previews = IntroSkipPrefs.isPreviewsEnabled(activity);
                for (Segment next : segments) {
                    if (!recaps && next.isRecap()) continue;
                    if (creditsOff && next.isCredits()) continue;
                    if (!previews && next.isPreview()) continue;
                    double ahead = next.startSeconds - pos;
                    if (ahead > 0 && ahead <= POLL_MS / 1000.0 + 0.05) {
                        MAIN.removeCallbacks(precise);
                        MAIN.postDelayed(precise, (long) (ahead * 1000.0) + 10L);
                        break;
                    }
                }
                if (maybeShowNext(pos, durationMs, playWhenReady, now)) {
                    updatePillPosition();
                    return;
                }
            }

            if (segment != null && playWhenReady && !autoPending
                    && PreSkip.holdButtonBeforeFirstFrame(firstFrameRendered, segment.startSeconds)
                    && (firstReadyAt != 0 ? now - firstReadyAt : now - attachedAt) < PreSkip.HOLD_MAX_MS) {
                // No button over the loading screen: the pre-frame skip (or the first
                // frame, when it is denied) decides what shows, never this flash.
                if (!buttonHoldLogged) {
                    buttonHoldLogged = true;
                    log("Button held before first frame " + segment.label + " "
                            + fmt3(segment.startSeconds) + "-" + fmt3(segment.endSeconds) + "s");
                }
                if (pillShown && pillSegment == segment) hidePill(false);
            } else if (segment != null && playWhenReady && !autoPending) {
                installKeys();
                nextPill = false;
                if (pillSegment != segment || noticeUntil != 0 || !pillShown) {
                    if (pillShown && noticeUntil == 0 && samePillSegment(pillSegment, segment)) {
                        pillSegment = segment;
                    } else {
                        log("Auto-gate blocked " + segment.label + ": autoWanted=" + autoWanted
                                + " currentBySeek=" + currentBySeek
                                + " wasSkipped=" + skippedAlready
                                + " currentByJump=" + currentByJump
                                + " jumpCount=" + (jumpCount == null ? 0 : jumpCount)
                                + " flowReady=" + flowReady
                                + " buttonOnly=" + segment.buttonOnly);
                        showButton(segment);
                    }
                }
                refreshArmed(now);
            } else if (noticeUntil != 0) {
                if (now > noticeUntil) {
                    hidePill(true);
                } else if (isUndoNotice()) {
                    installKeys();
                    refreshArmed(now);
                }
            } else if (pillShown && !nextPill) {
                hidePill(true);
            } else if (pillShown && nextPill && segment != null) {
                hidePill(true);
            } else if (segment == null && !playing) {
                maybeShowNext(pos, durationMs, playWhenReady, now);
            }
            updatePillPosition();
        }

        /**
         * Coloured marks for the offered segments on the progress bar. Per poll only a signature of
         * the inputs is computed (reused arrays, no allocation); the marks are rebuilt on change.
         * The Compose player screens (PortSkipPlayer) have no bar view: {@link ComposeSeekMarks} draws there.
         */
        private void refreshSeekMarks(long now, long durationMs, boolean enabled) {
            try {
                int n = enabled ? segments.size() : 0;
                if (n > markStart.length) {
                    markStart = new double[n];
                    markEnd = new double[n];
                    markLabel = new String[n];
                }
                for (int i = 0; i < n; i++) {
                    Segment s = segments.get(i);
                    markStart[i] = s.startSeconds;
                    markEnd[i] = s.endSeconds;
                    markLabel[i] = s.label;
                }
                boolean recaps = IntroSkipPrefs.isRecapsEnabled(activity);
                boolean creditsOff = IntroSkipPrefs.isCreditsOff(activity);
                boolean previews = IntroSkipPrefs.isPreviewsEnabled(activity);
                double duration = durationMs > 0 ? durationMs / 1000.0 : 0.0;
                long sig = SeekMarks.signature(markStart, markEnd, markLabel, n, duration,
                        enabled, movie, recaps, creditsOff, previews);
                if (markList == null || sig != markSig) {
                    markSig = sig;
                    markList = SeekMarks.build(markStart, markEnd, markLabel, n, duration,
                            enabled, movie, recaps, creditsOff, previews);
                    log("Seek marks: " + markList.length + " of " + n + " segments");
                }
                String note = player instanceof PortSkipPlayer
                        ? ComposeSeekMarks.publish(SeekMarks.gate(markList, IntroSkipPrefs.isSeekMarksEnabled(activity)))
                        : seekMarks.update(activity.getWindow().getDecorView(), markList, now);
                if (note != null) log("Seek marks: " + note);
            } catch (Throwable error) {
                log("ERROR seek marks: " + error);
            }
        }

        /**
         * SP-193: a player error before any picture may be a link that is not a video. Only the wait is armed here;
         * the playback poll of whichever player is on screen at its end decides ({@link #sp193Tick}). Fail soft.
         */
        private void sp193PlayerError() {
            try {
                if (firstFrameRendered) return;
                String url = "";
                try {
                    android.net.Uri u = player == null ? null : player.mediaUri();
                    if (u != null) url = String.valueOf(u);
                } catch (Throwable ignored) {
                    // No item: nothing to arm.
                }
                if (FailedStart.onError(prepVideoId(), url, false, FailedStart.mono())) {
                    log("sp193 failed start armed wait_ms=" + FailedStart.WAIT_MS);
                    long up = SystemClock.uptimeMillis();
                    if (sp193ArmUp == 0 || up - sp193ArmUp > 30_000L) sp193ArmUp = up; // keys from here are the viewer's
                    MAIN.removeCallbacks(sp193Watch);
                    MAIN.postDelayed(sp193Watch, 500L);
                }
            } catch (Throwable ignored) {
                // Today's behaviour stands.
            }
        }

        /** SP-193b: uptime of this session's first arm of the failed start (0 = none). */
        private long sp193ArmUp;
        private final Runnable sp193Watch = new Runnable() {
            @Override
            public void run() {
                sp193Released();
            }
        };

        /**
         * SP-193b (12-11, D.Gray-man S1E2): both players failed within 2 s and the app released the player; the
         * session closed 3 s after the arm and its poll, the only asker of the verdict, went with it. This watch,
         * independent of the poll, sees the close: no picture, no viewer key since the arm, the app still on screen,
         * no other player in this window -> the verdict now, and the next ranked row is opened from the stream list
         * (the player is already gone: no Back). While the session lives, {@link #sp193Tick} decides as before.
         */
        private void sp193Released() {
            try {
                if (!FailedStart.armed()) return;
                if (!closed) {
                    if (SystemClock.uptimeMillis() - sp193ArmUp < FailedStart.WAIT_MS + FailedStart.STALE_MS) {
                        MAIN.postDelayed(sp193Watch, 500L);
                    }
                    return;
                }
                Session now = SESSIONS.get(activity);
                if (now != null && now != this) return; // another player took over: its poll decides
                String av = FailedStart.armedVideo();
                if (av == null || firstFrameRendered || everPlayed) return;
                boolean viewer = StreamAutoPick.sp193LastKeyUptime() >= sp193ArmUp;
                boolean onScreen = false, allow = false;
                try {
                    android.app.ActivityManager.RunningAppProcessInfo me = new android.app.ActivityManager.RunningAppProcessInfo();
                    android.app.ActivityManager.getMyMemoryState(me);
                    onScreen = !activity.isFinishing() && !activity.isDestroyed() && (activity.hasWindowFocus()
                            || me.importance <= android.app.ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);
                    allow = IntroSkipPrefs.isAutoPickEnabled(activity) && !IntroSkipPrefs.isShowListEnabled(activity);
                } catch (Throwable ignored) {
                    // Unknown: not on screen, nothing opened.
                }
                FailedStart.Step s = FailedStart.released(av, viewer, onScreen, FailedStart.mono(),
                        System.currentTimeMillis(), allow);
                if (s == null) return;
                try { Log.i("AutoPick", s.logLine); } catch (Throwable ignored) { }
                if (s.logLine.startsWith("sp193 failed start dropped")) return; // no verdict, nothing remembered
                try {
                    PlaybackDiary.ev(activity, "pick.failed", "row", s.fromIdx, "next", s.next ? s.toIdx : -1, "on", "release");
                } catch (Throwable ignored) {
                    // The diary is best effort.
                }
                if (!s.next || s.toLink.isEmpty()) return;
                try {
                    if (!StreamAutoPick.portEnv.open(s.toLink)) Log.i("AutoPick", "sp193 reopen failed: stream list stays");
                } catch (Throwable launchFailed) {
                    try { Log.i("AutoPick", "sp193 reopen failed: " + launchFailed.getClass().getSimpleName()); } catch (Throwable ignored) { }
                }
            } catch (Throwable ignored) {
                // Today's behaviour stands.
            }
        }

        /**
         * SP-193, from the playback poll (any engine): the verdict of an armed failed start belongs to the player
         * that is on screen. Another episode or another link on screen: the viewer moved on, the wait is dropped.
         * This player plays, shows a picture, buffers or knows the length: no failed start. Otherwise, once
         * {@link FailedStart#WAIT_MS} have passed (the time the app's own second player gets), the link is
         * remembered as failed and, for an automatic pick with a later ranked row, the player is left and that
         * row's player link is opened, the way the PK-15 switch does it. A player that itself reported the error
         * leaves the verdict to a second player that was polled in the last 5 s. Never logs a URL or name.
         */
        private void sp193Tick(String cur, boolean playing, long bufMs) {
            try {
                if (!FailedStart.armed()) return;
                long mono = FailedStart.mono();
                boolean err = false;
                try {
                    err = player != null && player.playerError();
                } catch (Throwable ignored) {
                    // Unknown: treated as no error.
                }
                if (!err) {
                    sp193CleanBy = this;
                    sp193CleanAt = mono;
                }
                String url = "";
                try {
                    android.net.Uri u = player == null ? null : player.mediaUri();
                    if (u != null) url = String.valueOf(u);
                } catch (Throwable ignored) {
                    // Unknown link: the episode alone decides.
                }
                String av = FailedStart.armedVideo(), au = FailedStart.armedUrl();
                if (av == null) return;
                if (cur == null || cur.isEmpty()) return; // SP-193b: the app's own second player, episode not known yet
                if (FailedStart.otherOnScreen(av, au, cur, url)) {
                    FailedStart.disarm();
                    log("sp193 failed start dropped: another stream is on screen");
                    return;
                }
                long dur = 0;
                try {
                    if (player != null) dur = player.durationMs();
                } catch (Throwable ignored) {
                    // Unknown length.
                }
                boolean lengthKnown = dur > 0 && dur < 100L * 24 * 3600 * 1000;
                boolean cannotOpen = FailedStart.cannotOpen(); // SP-258: the backup player playing it is not a good start
                if (FailedStart.pollAlive(err, cannotOpen, playing, firstFrameRendered, lengthKnown, bufMs)) {
                    FailedStart.alive(cur);
                    log("sp193 failed start disarmed: " + (playing ? "playing" : firstFrameRendered ? "picture"
                            : lengthKnown ? "length known" : "buffering"));
                    return;
                }
                if (!FailedStart.pollDecidesNow(err, cannotOpen, FailedStart.waitOver(mono))) return; // SP-258: decided by the backup player's poll
                if (err && sp193CleanBy != null && sp193CleanBy != this && mono - sp193CleanAt < 5_000L) return; // the second player's poll decides
                boolean allow = false;
                try {
                    allow = activity != null && !activity.isFinishing() && IntroSkipPrefs.isAutoPickEnabled(activity)
                            && !IntroSkipPrefs.isShowListEnabled(activity);
                } catch (Throwable ignored) {
                    // Remembered only.
                }
                FailedStart.Step s = FailedStart.due(mono, System.currentTimeMillis(), allow);
                if (s == null) return;
                try { Log.i("AutoPick", s.logLine); } catch (Throwable ignored) { }
                try {
                    PlaybackDiary.ev(activity, "pick.failed", "row", s.fromIdx, "next", s.next ? s.toIdx : -1);
                } catch (Throwable ignored) {
                    // The diary is best effort.
                }
                if (!s.next || s.toLink.isEmpty()) return;
                try {
                    activity.onBackPressed();
                    if (!StreamAutoPick.portEnv.open(s.toLink)) {
                        try { Log.i("AutoPick", "sp193 reopen failed: stream list stays"); } catch (Throwable ignored) { }
                    }
                } catch (Throwable launchFailed) {
                    try { Log.i("AutoPick", "sp193 reopen failed: " + launchFailed.getClass().getSimpleName()); } catch (Throwable ignored) { }
                }
            } catch (Throwable ignored) {
                // Today's behaviour stands.
            }
        }

        /**
         * PK-15 post-playback guard: when the playing item is the recorded auto-pick and its audio
         * track list carries no profile-language track, switches to the next ranked row that is
         * verified to carry it (text-marked rows at once; unmarked rows only after a cheap header
         * probe confirms the profile track, at most 3 per episode). Fail soft: any problem keeps
         * today's playback, and only the deciding poll logs (repeat polls stay silent).
         */
        private void pk15AudioCheck(String cur, double pos, boolean playing) {
            try {
                if (pos < 1.0 || (!playing && !everPlayed)) return;
                if (!IntroSkipPrefs.isAutoPickEnabled(activity)) return;
                if (IntroSkipPrefs.isShowListEnabled(activity)) return;
                if (pk15Switched || pk15Probing) return;
                String url = "";
                try {
                    android.net.Uri u = player == null ? null : player.mediaUri();
                    if (u != null) url = String.valueOf(u);
                } catch (Throwable ignored) {
                    // No item: nothing to check.
                }
                if (url.isEmpty() || !Pk15Switch.needsCheck(cur, url)) return;
                Session s = sessionForCur(cur, url);
                java.util.List<String> langs = allAudioLangs(s);
                String profile = "";
                try {
                    profile = app.tikkamasalla.stremio.progress.ExternalProgress.profileAudioLang();
                } catch (Throwable ignored) {
                    // Default English applies.
                }
                if (!Pk15Switch.lacksProfile(langs, profile)) {
                    Pk15Switch.Outcome o = Pk15Switch.onPlayingAudio(cur, url, langs, profile);
                    if (o.logNow && o.logLine != null) {
                        try { Log.i("AutoPick", o.logLine); } catch (Throwable ignored) { /* logging only */ }
                    }
                    return;
                }
                final String fCur = cur, fUrl = url, fProfile = profile;
                final java.util.List<String> fLangs = langs;
                final int media = mediaGeneration;
                final Pk15Switch.Record started = Pk15Switch.currentRecord();
                try {
                    // Same shared gate file as NextPrep: probes join the cross-process
                    // TorBox lease cap, 500 ms spacing and shared 429/503/509 backoff.
                    app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().configureStateFile(
                            new java.io.File(new java.io.File(activity.getApplicationContext().getFilesDir(), "oneahead"),
                                    "debrid-gate.state"));
                } catch (Throwable ignored) {
                    // Process-local gating still applies.
                }
                pk15Probing = true;
                NETWORK.execute(new Runnable() {
                    @Override
                    public void run() {
                        Pk15Switch.Outcome o;
                        try {
                            Pk15Switch.Prober prober = new Pk15Switch.Prober() {
                                @Override
                                public java.util.List<String> probe(String streamUrl) {
                                    return pk15ProbeLangs(streamUrl);
                                }
                            };
                            o = Pk15Switch.onPlayingAudioVerified(fCur, fUrl, fLangs, fProfile, prober);
                        } catch (Throwable ignored) {
                            o = null;
                        }
                        final Pk15Switch.Outcome fo = o;
                        MAIN.post(new Runnable() {
                            @Override
                            public void run() {
                                if (media == mediaGeneration) pk15Probing = false;
                                try {
                                    String nowUrl = "";
                                    try {
                                        android.net.Uri u = player == null ? null : player.mediaUri();
                                        if (u != null) nowUrl = String.valueOf(u);
                                    } catch (Throwable ignored) {
                                        // Unknown: the guard below drops the result.
                                    }
                                    // Stale probe guard: a result applies only to the media it was
                                    // started for, on a live player still playing that same item.
                                    if (closed || fo == null || media != mediaGeneration
                                            || deadSince != 0 || playerDead()
                                            || activity.isFinishing()
                                            || !fCur.equals(prepVideoId())
                                            || player == null || !fUrl.equals(nowUrl)) return;
                                    if (fo.logNow && fo.logLine != null) {
                                        try { Log.i("AutoPick", fo.logLine); } catch (Throwable ignored) { }
                                    }
                                    if (!fo.next || fo.toLink.isEmpty()) return;
                                    if (pk15Switched) return;
                                    pk15Switched = true;
                                    try {
                                        activity.onBackPressed();
                                        if (!StreamAutoPick.portEnv.open(fo.toLink)) {
                                            try { Log.i("AutoPick", "pk15 reopen failed: stream list stays"); } catch (Throwable ignored) { }
                                            if (Pk15Switch.currentRecord() == started) Pk15Switch.reset();
                                        }
                                    } catch (Throwable launchFailed) {
                                        try { activity.onBackPressed(); } catch (Throwable ignored) { /* already leaving */ }
                                        if (Pk15Switch.currentRecord() == started) Pk15Switch.reset();
                                    }
                                } catch (Throwable ignored) {
                                    // Playback keeps playing as before.
                                }
                            }
                        });
                    }
                });
            } catch (Throwable ignored) {
                // Playback keeps playing as before.
            }
        }

        /**
         * NextPrep, once per poll: watches a prepared start for its first frame (none in time, or a player
         * error: leave the player); past 85 % or inside end credits, prepares the next episode once (streams in NextPrep, skip data
         * here); in the last 1.5 s marks that next as expected (the stock end-of-file advance). Fail soft.
         */
        /** SP-259: the moving-position test of a player that reports no length (the backup player). */
        private final MovingClock sp259Clock = new MovingClock();
        /** SP-259: this poll is a length-less moving play (durationMs below is then the scheduling horizon). */
        private boolean sp259LengthlessNow;

        private void prepareNext(int state, boolean playing, double pos, long durationMs, long now) {
            try {
                long bufMs = -1L;
                try {
                    if (player != null) bufMs = player.bufferedMs();
                } catch (Throwable ignored) {
                }
                // VLC-3: a theme job waits for a player that has no length yet instead of calling it gone.
                if (durationMs <= 0 && player != null) app.tikkamasalla.stremio.oneahead.ThemeLiveStage.noteNoLength(prepVideoId(), player.engineName());
                // SP-259: no length but a moving position. schedSec only times background work (never a skip).
                boolean sp259 = durationMs <= 0 && sp259Clock.update(now, pos);
                double schedSec = durationMs > 0 ? durationMs / 1000.0 : sp259Clock.scheduleSec(pos);
                if (sp259 && bufMs == 0L) bufMs = -1L; // its buffered position is the playhead: unknown, not empty
                app.tikkamasalla.stremio.oneahead.OneAheadTrigger.noteLengthless(sp259 ? prepVideoId() : "");
                sp259LengthlessNow = sp259;
                if (durationMs <= 0 && schedSec > 0) durationMs = (long) (schedSec * 1000.0); // scheduling only (see checkThemeLive)
                app.tikkamasalla.stremio.oneahead.OneAheadTrigger.notePlayer(state, playing, bufMs);
                String cur = prepVideoId();
                NextPrep.notePlaying(cur); // a binge straight into the player spends the expectation
                pk15AudioCheck(cur, pos, playing);
                sp193Tick(cur, playing, bufMs); // SP-193: the verdict of a failed start belongs to the player on screen
                String watch = NextPrep.pendingLaunch();
                long attachedWall = System.currentTimeMillis() - (now - attachedAt);
                // Only a player attached after the launch is the prepared one (an old session may read the new id).
                if (watch.length() > 0 && attachedWall >= NextPrep.launchedAt() - 1000L) {
                    boolean playerError = false, paused = false;
                    try {
                        playerError = player != null && player.playerError();
                        paused = player != null && !player.playWhenReady();
                    } catch (Throwable ignored) {
                    }
                    int act = NextPrep.watchPoll(cur, state == SkipPlayer.STATE_READY && playing,
                            playerError, lastOtherKeyAt > 0 && lastOtherKeyAt >= attachedAt, paused,
                            attachedAt);
                    if (act == NextPrep.WATCH_READY) {
                        log("Prepared next episode: playing");
                    } else if (act == NextPrep.WATCH_ABANDON) {
                        attachedAt = 0L; // disarm this dying session: its late polls must never re-fire
                        String fb = NextPrep.fallbackLink(activity, watch,
                                playerError ? "player error" : "no frame");
                        if (fb.length() > 0) {
                            log("prep-fallback: starting the next prepared stream");
                            try {
                                // Leave the failed player first (the exhausted path below does the same),
                                // then open the next link the way the app itself opens a stream link.
                                activity.onBackPressed();
                                if (!StreamAutoPick.portEnv.open(fb)) {
                                    log("prep-fallback launch failed: leaving the player");
                                    PlaybackDiary.ev(activity, "next.fallback", "vid", watch,
                                            "why", "prep-fallback launch failed");
                                }
                            } catch (Throwable launchFailed) {
                                log("prep-fallback launch failed: leaving the player");
                                PlaybackDiary.ev(activity, "next.fallback", "vid", watch,
                                        "why", "prep-fallback launch failed");
                                try {
                                    activity.onBackPressed();
                                } catch (Throwable ignored) {
                                    // Already leaving.
                                }
                            }
                            return;
                        }
                        log("Prepared next episode did not start in time: leaving the player");
                        PlaybackDiary.ev(activity, "next.fallback", "vid", watch, "why", playerError ? "player error" : "no frame");
                        activity.onBackPressed();
                        return;
                    } else if (act == NextPrep.WATCH_CANCELLED) {
                        log("Prepared next episode: fallback cancelled, another video is playing");
                    }
                }
                if (movie || !kindResolved || durationMs <= 0 || cur.length() == 0) return;
                checkPlayingScan(cur, pos, durationMs);
                checkThemeLive(cur, pos, durationMs);
                checkSubRecap(cur, durationMs);
                long oaDone = app.tikkamasalla.stremio.oneahead.OneAheadTrigger.doneSeq();
                if (oaDone != oneAheadSeenDone) {
                    // A job that outlived the last session finished for the episode playing now: ask again.
                    oneAheadSeenDone = oaDone;
                    if (cur.equals(app.tikkamasalla.stremio.oneahead.OneAheadTrigger.doneVid()) && loadedKey != null) {
                        oneAheadAsked = false;
                        sp77dResetRetryState(); // CR-27: its three tries are for one ask: the fourth step of a job (the names come last) was never read
                        maybeFetchOneAhead(true);
                    }
                }
                // SP-77d: a released ask retries from the poll once its backoff ends.
                if (!oneAheadAsked && kindResolved && !movie && sp77dRetryDue(now, pos)) maybeFetchOneAhead(false);
                if (cur.equals(prepKey)) {
                    if (state == SkipPlayer.STATE_ENDED || durationMs / 1000.0 - pos <= 1.5) NextPrep.expectNextAfter(cur);
                    if (pendingLookupNext != null && fetchedLength > 0) {
                        String next = pendingLookupNext;
                        pendingLookupNext = null;
                        prefetchSkipsFor(next);
                    }
                    return;
                }
                if (now - prepCheckedAt < 2000L) return;
                prepCheckedAt = now;
                boolean earlyNext = app.tikkamasalla.stremio.oneahead.PlayingChecks.earlyNextDue(
                        app.tikkamasalla.stremio.oneahead.OneAheadTrigger.playingAudioSettled(activity, cur),
                        pos, durationMs / 1000.0, firstPlayingAt == 0L ? 0L : now - firstPlayingAt);
                if (!NextPrepCore.shouldPrepare(true, true, true, false, pos, durationMs / 1000.0,
                        currentCreditsStartSeconds()) && !earlyNext) {
                    noteNextGate(NextGate.NOT_DUE, cur, pos);
                    return;
                }
                if (!NextPrep.enabled(activity)) {
                    noteNextGate(NextGate.PREF_OFF, cur, pos);
                    return;
                }
                // Governor: a window (buffering, seek) delays the start only; asked again at the next 2 s check.
                if (!app.tikkamasalla.stremio.oneahead.PlaybackGovernor.shared().mayRun(
                        app.tikkamasalla.stremio.oneahead.PlaybackGovernor.Kind.NEXT_PREP)) {
                    noteNextGate(NextGate.GOVERNOR, cur, pos);
                    return;
                }
                String[] c = NextPrep.playerContext(player instanceof PortSkipPlayer ? null : resolveFragment());
                if (c == null || c[0].length() == 0) { // no next episode known (yet): checked again in 2 s
                    noteNextGate(NextGate.NO_NEXT_ID, cur, pos);
                    return;
                }
                prepKey = cur;
                if (c[2].length() == 0 && pendingInfo != null) c[2] = pendingInfo.title;
                log("Preparing next episode " + c[0] + " at " + fmt(pos) + "s" + (earlyNext ? " (playing episode settled)" : ""));
                NextPrep.prepareFrom(activity, cur, c);
                prefetchSkipsFor(c[0]);
            } catch (Throwable error) {
                log("ERROR prepare next: " + error);
            }
        }

        /** SP-41h: one log line per gate change that stops the next-episode preparation. */
        private void noteNextGate(String gate, String cur, double pos) {
            String line = nextGate.note(gate, cur, fmt(pos));
            if (line != null) log(line);
        }

        /**
         * The credits text scan of the episode playing now (mark-only): this only supplies the facts, the
         * trigger decides (PlayingChecks) and queues at most one job per video id. Fail soft.
         */
        /** SP-300: pushes player state + duration to OneAhead immediately when frame 1 renders. */
        private void sp300PushFirstFramePlayingTick() {
            try {
                if (player == null || closed) return;
                int st = player.playbackState();
                boolean playing = player.isPlaying() || (st == SkipPlayer.STATE_READY && player.playWhenReady());
                long bufMs = -1L;
                try { bufMs = player.bufferedMs(); } catch (Throwable ignored) { }
                app.tikkamasalla.stremio.oneahead.OneAheadTrigger.notePlayer(st, playing, bufMs);
                long durMs = player.durationMs();
                String cur = prepVideoId();
                if (!movie && kindResolved && durMs > 0 && cur.length() > 0 && playing) {
                    double pSec = Math.max(0.0, player.positionMs() / 1000.0);
                    checkPlayingScan(cur, pSec, durMs);
                }
            } catch (Throwable ignored) {
                // Optional fast push; periodic poll still runs as fallback.
            }
        }

        /** OP-26c: injects a button-only ("Skip Recap") subtitle recap segment when no recap exists yet (TV series only). */
        private void checkSubRecap(String cur, long durationMs) {
            try {
                if (movie || !kindResolved || cur == null || cur.isEmpty()
                        || !IntroSkipPrefs.isEnabled(activity)
                        || !IntroSkipPrefs.isRecapsEnabled(activity)) return;
                if (TestSources.withholds(testMode(), "sub-recap")) {
                    boolean removed = false;
                    for (java.util.Iterator<Segment> it = segments.iterator(); it.hasNext(); ) {
                        if ("sub-recap".equals(it.next().source)) {
                            it.remove();
                            removed = true;
                        }
                    }
                    if (removed) {
                        markSig = -1L;
                        op26cCheckedKey = "";
                        op26cOffered = "";
                    }
                    return;
                }
                double firstOpStart = 0.0;
                for (Segment s : segments) {
                    if (s.isRecap() && !"sub-recap".equals(s.source)) {
                        op26cOffered = "";
                        return;
                    }
                    if ("OP".equals(s.label) && s.startSeconds > 0.0 && firstOpStart <= 0.0) {
                        firstOpStart = s.startSeconds;
                    }
                }
                long gen = app.tikkamasalla.stremio.subs.SubCues.generation();
                String key = cur + "@" + Math.round(firstOpStart * 10.0) + "@" + gen;
                if (key.equals(op26cCheckedKey)) return;
                op26cCheckedKey = key;
                // SP-346: a guess on the list is judged again (new subtitles, a new opening) or withdrawn.
                for (java.util.Iterator<Segment> it = segments.iterator(); it.hasNext(); ) {
                    if ("sub-recap".equals(it.next().source)) {
                        it.remove();
                        markSig = -1L;
                    }
                }
                app.tikkamasalla.stremio.subs.SubRecapMatcher.Proposal prop =
                        app.tikkamasalla.stremio.subs.SubCues.proposeRecap(cur, firstOpStart);
                if (prop == null || (durationMs > 0 && prop.endSec > (durationMs / 1000.0) - 5.0)) {
                    if (op26cOffered.startsWith(cur + "@")) log("op26c recap-withdrawn vid=" + cur + " no proposal now");
                    op26cOffered = "";
                    return;
                }
                List<double[]> openings = new ArrayList<>();
                for (Segment s : segments) if ("OP".equals(s.label)) openings.add(new double[]{s.startSeconds, s.endSeconds});
                String verdict = RecapGuess.verdict(prop.mode, prop.startSec, prop.endSec, openings);
                String span = cur + "@" + String.format(Locale.US, "%.1f-%.1f", prop.startSec, prop.endSec);
                if (!RecapGuess.OFFER.equals(verdict)) {
                    boolean withdrawn = op26cOffered.startsWith(cur + "@");
                    if (withdrawn) op26cOffered = "";
                    log(String.format(Locale.US, "op26c recap-%s vid=%s mode=%s span=%.1f-%.1f intro=%.1f%s", verdict,
                            cur, prop.mode, prop.startSec, prop.endSec, firstOpStart, withdrawn ? " withdrawn" : ""));
                    return;
                }
                double end = RecapGuess.clampEnd(prop.startSec, prop.endSec, openings);
                if (end - prop.startSec < app.tikkamasalla.stremio.subs.SubCues.RECAP_MIN_LEN_S) {
                    op26cOffered = "";
                    return;
                }
                op26cOffered = span;
                segments.add(new Segment(prop.startSec, end, "recap", "sub-recap", false, 0.0, true));
                LateArrival.noteKnown(knownBook, "recap", prop.startSec, end, SystemClock.uptimeMillis());
                Collections.sort(segments, new java.util.Comparator<Segment>() {
                    @Override
                    public int compare(Segment a, Segment b) {
                        return Double.compare(a.startSeconds, b.startSeconds);
                    }
                });
                markSig = -1L;
                log(String.format(Locale.US, "op26c recap-propose vid=%s mode=%s span=%.1f-%.1f hits=%d intro=%.1f",
                        cur, prop.mode, prop.startSec, end, prop.hits, firstOpStart));
            } catch (Throwable ignored) { }
        }

        private void checkPlayingScan(String cur, double pos, long durationMs) {
            try {
                if (player == null || !IntroSkipPrefs.isEnabled(activity)
                        || (!IntroSkipPrefs.isCreditsTextEnabled(activity) && !IntroSkipPrefs.isOneAheadEnabled(activity))) return;
                android.net.Uri u = player.mediaUri();
                if (u == null) return;
                boolean credits = false;
                for (Segment s : segments) {
                    if (s.isCredits()) { credits = true; break; }
                }
                long nowMs = System.currentTimeMillis();
                if (nowMs - playTransportAt >= 2000L) {
                    playTransportAt = nowMs;
                    String[] pc = NextPrep.playerContext(player instanceof PortSkipPlayer ? null : resolveFragment());
                    if (pc != null && pc.length > 4) {
                        playStreamTransport = pc[3] == null ? "" : pc[3];
                        playMetaTransport = pc[4] == null ? "" : pc[4];
                    } else {
                        // No context for THIS player: a previous episode's transports must
                        // not ride into this one's job (wrong addons, wrong season list).
                        playStreamTransport = "";
                        playMetaTransport = "";
                    }
                }
                String[] sel = selectedAudio(sessionForCur(cur, String.valueOf(u)));
                int selCh = 0;
                try { selCh = Integer.parseInt(sel[1]); } catch (Throwable ignored) { /* channels unknown */ }
                playSelLang = sel[0] == null ? "" : sel[0];
                playSelChannels = selCh;
                int selTr = 0;
                try { if (sel.length >= 3) selTr = Integer.parseInt(sel[2]); } catch (Throwable ignored) { /* track count unknown */ }
                playAudioTracks = selTr;
                app.tikkamasalla.stremio.oneahead.OneAheadTrigger.onPlayingTick(activity, cur, true, String.valueOf(u),
                        pos, durationMs / 1000.0, credits, textStored, playStreamTransport, playMetaTransport,
                        sel[0], selCh);
            } catch (Throwable ignored) {
                // The playing scan is optional.
            }
        }

        /**
         * The opening and ending song of the episode playing now, matched on the audio the listener heard
         * (ThemeLiveStage, its own thread): this only supplies the facts. Anime with a type no source gave. Fail soft.
         */
        private void checkThemeLive(final String cur, double pos, long durationMs) {
            try {
                if (sp259LengthlessNow) return; // SP-259: theme ranges need the player's real length, never the horizon
                if (player == null || !IntroSkipPrefs.isEnabled(activity) || !IntroSkipPrefs.isOneAheadEnabled(activity)) return;
                app.tikkamasalla.stremio.oneahead.ThemeLiveStage.In in = new app.tikkamasalla.stremio.oneahead.ThemeLiveStage.In();
                in.vid = cur;
                in.enabled = true;
                in.posSec = pos;
                in.durSec = durationMs / 1000.0;
                in.gen = mediaGeneration;
                android.net.Uri mediaLink = player.mediaUri();
                in.fileKey = app.tikkamasalla.stremio.oneahead.ThemeLiveStage.fileKey(in.durSec, mediaLink == null ? null : mediaLink.getPath());
                in.streamKey = mediaLink == null ? "" : String.valueOf(mediaLink);
                in.storeDir = oneAheadStoreDir(activity);
                for (List<Segment> list : java.util.Arrays.asList(segments, oneAheadSegs)) for (Segment s : list) // CR-3
                    if (s.isCredits()) in.heldCreditsS = in.heldCreditsS >= 0 && app.tikkamasalla.stremio.oneahead.EdgeMerge.isDetectorExact(s.source)
                            ? Math.max(in.heldCreditsS, s.endSeconds - s.startSeconds) : -1;
                if (textCreditsAuto) in.heldCreditsS = -1; // the names' start and end stand (cr3Replaced)
                final String themeTestMode = testMode();
                for (Segment s : segments) {
                    if (TestSources.withholds(themeTestMode, s.source)) continue;
                    if (themeOpen(s)) continue; // SP-139
                    if (waitsForSong(s)) continue; // SP-355: does not end the theme's work
                    if (s.isCredits()) in.hasCredits = true;
                    else if ("OP".equals(s.label)) in.hasOp = true;
                }
                for (Segment s : oneAheadSegs) {
                    if (TestSources.withholds(themeTestMode, s.source)) continue;
                    if (themeOpen(s)) continue; // SP-139
                    if (waitsForSong(s)) continue; // SP-355: does not end the theme's work
                    if (s.isCredits()) in.hasCredits = true;
                    else if ("OP".equals(s.label)) in.hasOp = true;
                }
                if (provisionalThemes.contains("OP")) in.hasOp = false;
                // SP-28b CFX: a provisional credits SEEK (Jump #1) must not count as "has credits"
                // for CR-18's kill switch — treat provisional credits like provisional OP.
                if (provisionalThemes.contains(app.tikkamasalla.stremio.oneahead.ThemeLiveStage.CREDITS)) in.hasCredits = false;
                in.url = in.streamKey;
                in.audioLang = playSelLang == null ? "" : playSelLang;
                in.audioChannels = playSelChannels;
                in.audioTracks = playAudioTracks;
                try { in.workerActive = app.tikkamasalla.stremio.oneahead.OneAheadTrigger.isPlayingWorkerActive(cur); }
                catch (Throwable ignored) { in.workerActive = false; }
                final int media = mediaGeneration;
                app.tikkamasalla.stremio.oneahead.ThemeLiveStage.onTick(in, new app.tikkamasalla.stremio.oneahead.ThemeLiveStage.Sink() {
                    @Override
                    public void range(final String vid, final String label, final double start, final double end) {
                        update(vid, label, start, end, false, true);
                    }
                    @Override
                    public void update(final String vid, final String label, final double start, final double end,
                                       final boolean provisional, final boolean allowSeek) {
                        MAIN.post(new Runnable() {
                            @Override
                            public void run() {
                                liveTheme(media, vid, label, start, end, provisional, allowSeek);
                            }
                        });
                    }
                });
            } catch (Throwable ignored) {
                // The live theme match is optional.
            }
        }

        /**
         * A verified, trusted theme range of the playing file (main thread). It goes through the PlayingMemo like a
         * stored one (a range less than 3 s ahead of the playhead is a button only) and fills the lowest source:
         * a type any real source already has is left alone.
         */
        private void liveTheme(int media, String vid, String label, double start, double end,
                               boolean provisional, boolean allowSeek) {
            try {
                if (closed || media != mediaGeneration || player == null || !vid.equals(prepVideoId())) return;
                if (!Double.isFinite(start) || !Double.isFinite(end)) {
                    playingMemo.retractProvisional(vid, "theme|" + label);
                    if (provisionalThemes.remove(label)) {
                        List<Segment> cleaned = new ArrayList<>(oneAheadSegs);
                        for (java.util.Iterator<Segment> it = cleaned.iterator(); it.hasNext(); ) {
                            Segment s = it.next();
                            if (app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME.equals(s.source)
                                    && ("credits".equals(label) ? s.isCredits() : label.equals(s.label))) it.remove();
                        }
                        oneAheadSegs = cleaned;
                        combine(SystemClock.uptimeMillis());
                    }
                    return;
                }
                Segment prevTheme = null;
                boolean wasProv = provisionalThemes.contains(label);
                for (List<Segment> list : heldForTheme()) {
                    for (Segment s : list) {
                        if ("credits".equals(label) ? s.isCredits() : label.equals(s.label)) {
                            // SP-28b split: credits share OP's THEME-only + extension/verification rule,
                            // so a provisional Jump #2 (eof/dropoff) extending Jump #1 reaches the
                            // player, VERIFIED still replaces a provisional, and an external
                            // non-THEME credits segment still blocks a later theme callback.
                            if ((!"OP".equals(label) && !"credits".equals(label))
                                    || !app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME.equals(s.source)
                                    || ((!wasProv || provisional) && !(end > s.endSeconds + 1.0)))
                                if (provisional || !cr3Replaced(s, start, end)) return; // CR-3: short detector credits give way
                            prevTheme = s;
                        }
                    }
                }
                for (Segment s : segments) { // SP-355
                    if (!"OP".equals(label) || !underSong(s)) continue;
                    log("sp355 whole song " + fmt3(start) + "-" + fmt3(end) + " takes the place of " + s.source + " " + fmt3(s.startSeconds) + "-" + fmt3(s.endSeconds));
                    if (prevTheme == null || s.endSeconds > prevTheme.endSeconds) prevTheme = s;
                }
                final double pos = player.positionMs() / 1000.0;
                app.tikkamasalla.stremio.oneahead.PlayingMemo.Result r = app.tikkamasalla.stremio.oneahead.ThemeLiveStage.remember(
                        playingMemo, vid, label, true, start, end, pos, new app.tikkamasalla.stremio.oneahead.PlayingMemo.Env() {
                            @Override public boolean skipped(String key) {
                                return autoSkipped.contains(key);
                            }
                        }, provisional);
                if (!r.found) return;
                if (prevTheme != null && app.tikkamasalla.stremio.oneahead.EdgeMerge.isDetectorExact(prevTheme.source)
                        && !cr3Replaced(prevTheme, r.start, r.end)) return; // CR-3: the range the memo kept is another one
                if (provisional) provisionalThemes.add(label); else provisionalThemes.remove(label);
                Segment ns = new Segment(r.start, r.end, label, app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME,
                        false, 0.0, !r.auto);
                List<Segment> built = new ArrayList<>(oneAheadSegs);
                for (java.util.Iterator<Segment> it = built.iterator(); it.hasNext(); ) {
                    Segment s = it.next();
                    if (app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME.equals(s.source)
                            && ("credits".equals(label) ? s.isCredits() : label.equals(s.label))) it.remove();
                    else if (cr3Replaced(s, r.start, r.end)) {
                        creditsVerifiedTo = r.end;
                        it.remove();
                        log("cr3 credits " + fmt3(s.startSeconds) + "-" + fmt3(s.endSeconds) + " [" + s.source + "] give way to the ending song "
                                + fmt3(r.start) + "-" + fmt3(r.end) + " vid=" + vid);
                    }
                }
                built.add(ns);
                if ("credits".equals(label) && !provisional && r.auto) creditsVerifiedTo = Math.max(creditsVerifiedTo, r.end); // CR-27: a song verified after its first piece was skipped
                songFirst(built); // SP-355
                oneAheadSegs = built;
                boolean extendedSkipped = allowSeek && prevTheme != null && autoSkipped.contains(prevTheme.key())
                        && !undoneSkips.contains(prevTheme.key()) && r.end > prevTheme.endSeconds + 1.0;
                log("Theme " + label + " " + fmt3(r.start) + "-" + fmt3(r.end) + "s live match "
                        + (r.late ? "arrived late" : r.locked ? "kept as shown" : "offered") + " vid=" + vid);
                combine(SystemClock.uptimeMillis());
                if (!allowSeek) autoSkipped.add(ns.key());
                if (!extendedSkipped) {
                    for (Segment s : segments) {
                        if (app.tikkamasalla.stremio.oneahead.OneAheadShow.isOneAhead(s.source) && pos >= s.startSeconds && pos < s.endSeconds) seekHoldKey = s.key();
                    }
                }
            } catch (Throwable ignored) {
                // The live theme match is optional.
            }
        }

        /**
         * SP-139: an opening the live theme path may still answer: the listener's own match, automatic or a button
         * (ThemeRank). checkThemeLive does not report it as "an opening is known" (the theme stage used to stop with
         * "has-op" a moment before its lock), and liveTheme does not let it keep a theme range out. The merge needs
         * no change: combine places a theme range first, the listener's is added last and only where nothing
         * overlaps.
         */
        private boolean themeOpen(Segment s) {
            return s != null && "OP".equals(s.label)
                    && !app.tikkamasalla.stremio.oneahead.ThemeRank.opSettles(s.source);
        }

        /** SP-355: a worker opening that the whole song verified in this playback stands for: it does not keep the song out. */
        private boolean underSong(Segment s) {
            return s != null && "OP".equals(s.label) && app.tikkamasalla.stremio.oneahead.ThemeRank.songStandsFor(
                    app.tikkamasalla.stremio.oneahead.ThemeLiveStage.wholeSong(prepVideoId(), mediaGeneration), s.source, s.startSeconds, s.endSeconds);
        }

        /** SP-355: takes a worker opening off the look-ahead list when the whole verified song on it stands for the same one. */
        private void songFirst(List<Segment> list) {
            double[] song = app.tikkamasalla.stremio.oneahead.ThemeLiveStage.wholeSong(prepVideoId(), mediaGeneration);
            boolean there = false; // the song itself is on the list (not another, shorter piece of it)
            if (song != null) for (Segment s : list) there |= "OP".equals(s.label) && Math.abs(s.endSeconds - song[1]) <= 1.0
                    && app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME.equals(s.source);
            if (!there) return;
            for (java.util.Iterator<Segment> it = list.iterator(); it.hasNext(); ) {
                Segment s = it.next();
                if ("OP".equals(s.label) && app.tikkamasalla.stremio.oneahead.ThemeRank.songStandsFor(song, s.source, s.startSeconds, s.endSeconds)) it.remove();
            }
        }

        /** SP-355: an opening from ONE neighbour waits (no skip, no button) while the whole theme song is expected within seconds. */
        private boolean waitsForSong(Segment s) {
            if (s == null || !"OP".equals(s.label) || !app.tikkamasalla.stremio.oneahead.OneAheadResult.SOURCE.equals(s.source)) return false;
            app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg raw = oneAheadSegByKey.get(s.label + "|" + s.startSeconds + "|" + s.endSeconds);
            if (raw == null || raw.refCount != 1 || !app.tikkamasalla.stremio.oneahead.ThemeLiveStage.songSoon(prepVideoId())) return false;
            if (!s.key().equals(songWaitSaid)) {
                songWaitSaid = s.key();
                log("sp355 OP " + fmt3(s.startSeconds) + "-" + fmt3(s.endSeconds) + " refs=1 waits for the theme song");
            }
            return true;
        }

        private String songWaitSaid;

        /**
         * CR-3: detector credits that a verified whole ending song contains, or overlaps and is longer than (the store's
         * rule). Never beside an automatic text result: the song may start under the story and run on under a scene.
         */
        private boolean cr3Replaced(Segment s, double start, double end) {
            return s.isCredits() && !textCreditsAuto && app.tikkamasalla.stremio.oneahead.EdgeMerge.isDetectorExact(s.source)
                    && app.tikkamasalla.stremio.oneahead.OneAheadStores.ResultStore.songOver(s.startSeconds, s.endSeconds, start, end) != null
                    && app.tikkamasalla.stremio.oneahead.ThemeLiveStage.isWholeEnding(prepVideoId(), start, end);
        }

        /** SP-139: what liveTheme has to respect: the shown and the look-ahead segments without a theme-open opening. */
        private List<List<Segment>> heldForTheme() {
            List<List<Segment>> held = new ArrayList<>();
            for (List<Segment> list : java.util.Arrays.asList(segments, oneAheadSegs)) {
                List<Segment> kept = new ArrayList<>();
                for (Segment s : list) if (!themeOpen(s)) kept.add(s);
                kept.removeIf(s -> underSong(s)); // SP-355
                held.add(kept);
            }
            return held;
        }

        /** Stremio video id of this session's media ("tt0944947:1:2"), "" when unknown. */
        String curVideoId() { return prepVideoId(); }

        private String prepVideoId() {
            if (player instanceof PortSkipPlayer) return PortHooks.streamId();
            if (cachedVideoId == null && kindResolved && !movie) cachedVideoId = stremioVideoId(anchor);
            return NextPrepCore.fullVideoId(cachedVideoId);
        }

        /** Looks up the next episode's skip segments now, with this episode's length (used only on a match). */
        private void prefetchSkipsFor(String nextVideoId) {
            String cur = prepVideoId();
            MediaInfo info = pendingInfo;
            int[] req = StreamRanker.requestOf(nextVideoId);
            if (info == null || req[1] <= 0 || fetchedLength <= 0 || !IntroSkipPrefs.isEnabled(activity)) {
                if (fetchedLength <= 0 && req[1] > 0 && IntroSkipPrefs.isEnabled(activity)) pendingLookupNext = nextVideoId;
                return;
            }
            String curUrl = "";
            try {
                android.net.Uri u = player == null ? null : player.mediaUri();
                if (u != null) curUrl = String.valueOf(u);
            } catch (Throwable ignored) {
                // No current link known.
            }
            prefetchSkips(activity, info.imdbId, info.title, isKitsuId(info.imdbId) ? info.season : req[0], req[1],
                    fetchedLength, nextVideoId, cur, curUrl);
        }

        private double currentCreditsStartSeconds() {
            for (Segment s : segments) {
                // One-ahead never drives preparation timing or preview cuts.
                if (s.isCredits() && !app.tikkamasalla.stremio.oneahead.OneAheadShow.isOneAhead(s.source)) {
                    return s.startSeconds;
                }
            }
            return -1.0;
        }

        private double currentCreditsEndSeconds() {
            for (Segment s : segments) {
                if (s.isCredits() && !app.tikkamasalla.stremio.oneahead.OneAheadShow.isOneAhead(s.source)) {
                    return s.endSeconds;
                }
            }
            return -1.0;
        }

        /** What one text-result read found: credits start + rule, preview card start + rule. */
        private final class TextLoad {
            double start = Double.NaN;
            String rule = "none";
            double previewStart = Double.NaN;
            String previewRule = "none";
            /** The stored result may be skipped automatically; false = button only. */
            boolean auto;
            /** The stored credits end and the guard roll start (NaN when none). */
            double end = Double.NaN, roll = Double.NaN;
            /** CR-28: the last run of names seen (NaN when none or not known). */
            double namesFrom = Double.NaN, namesEnd = Double.NaN;
            /** A stored text result exists for this file (found or empty). */
            boolean stored;
        }

        /**
         * Text-scan result for this file (all NaN/"none" when the setting is off or no text
         * result). Synchronous store read: called on the NETWORK pool like the audio load, so it
         * only returns values; the caller assigns the fields on the main thread after its media
         * check (a late read for another episode must not leave its preview card in this one).
         */
        private TextLoad loadText(String vid, long size, long hash) {
            TextLoad out = new TextLoad();
            try {
                if (!IntroSkipPrefs.isCreditsTextEnabled(activity)) return out;
                app.tikkamasalla.stremio.creditstext.CreditsTextStore.TextResult tr =
                        app.tikkamasalla.stremio.oneahead.OneAheadTrigger.textResultsFor(
                                activity, vid, size, hash);
                if (tr != null) {
                    out.stored = true;
                    // The playing-episode scan stores mark-only; a roll the guard found still lets the merge skip it.
                    out.auto = tr.autoOk() || tr.rollAuto();
                    // The preview card rides the same stored result but stands alone: it
                    // loads even when no credits were found (last-240-s zone).
                    if (tr.previewFound && Double.isFinite(tr.previewStartSec)
                            && tr.previewStartSec >= 0) {
                        out.previewStart = tr.previewStartSec;
                        out.previewRule = tr.previewRule == null ? "none" : tr.previewRule;
                    }
                    if (tr.found && Double.isFinite(tr.startSec) && tr.startSec >= 0) {
                        out.rule = tr.rule == null ? "none" : tr.rule;
                        out.start = tr.startSec;
                        out.end = tr.endSec;
                        out.roll = tr.rollStartSec;
                        out.namesFrom = tr.namesFromSec;
                        out.namesEnd = tr.namesEndSec;
                    }
                }
            } catch (Throwable ignored) {
                // Text is optional.
            }
            return out;
        }

        /**
         * The text range and the theme ranges of a fresh load go through the PlayingMemo first: a range
         * already shown (skipped, or the playhead within 30 s of its start) is not moved or dropped by a
         * later load, and a range arriving less than 3 s ahead of the playhead is button-only. Only a load
         * that comes in mid-episode (a job finished) knows a playhead: a stored result read at open is
         * the normal case and is never made late. Changes {@code built} and {@code t} in place; main thread.
         */
        private void memoLoad(String vid, List<Segment> built, TextLoad t, boolean midEpisode) {
            try {
                final double pos = !midEpisode || player == null ? -1.0 : player.positionMs() / 1000.0;
                app.tikkamasalla.stremio.oneahead.PlayingMemo.Env env = new app.tikkamasalla.stremio.oneahead.PlayingMemo.Env() {
                    @Override public boolean skipped(String key) {
                        return autoSkipped.contains(key);
                    }
                };
                boolean has = Double.isFinite(t.start) && t.start >= 0;
                app.tikkamasalla.stremio.oneahead.PlayingMemo.Result tr = playingMemo.apply(vid, "text", "credits",
                        has, t.start, t.end, t.auto, t.roll, t.rule, pos, env);
                if (tr.found) {
                    t.start = tr.start;
                    t.end = tr.end;
                    t.auto = tr.auto;
                    t.roll = tr.aux;
                    t.rule = tr.tag;
                    if (tr.late) log("Text credits arrived late vid=" + vid);
                } else {
                    t.start = Double.NaN;
                }
                for (String label : new String[]{"OP", "credits"}) {
                    int at = -1;
                    for (int i = 0; i < built.size() && at < 0; i++) {
                        Segment s = built.get(i);
                        if (app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME.equals(s.source) && label.equals(s.label)) at = i;
                    }
                    Segment cur = at < 0 ? null : built.get(at);
                    app.tikkamasalla.stremio.oneahead.PlayingMemo.Result r = app.tikkamasalla.stremio.oneahead.ThemeLiveStage.remember(
                            playingMemo, vid, label, cur != null, cur == null ? Double.NaN : cur.startSeconds,
                            cur == null ? Double.NaN : cur.endSeconds, pos, env);
                    if (!r.found || (cur != null && r.auto && r.start == cur.startSeconds && r.end == cur.endSeconds)) continue;
                    Segment ns = new Segment(r.start, r.end, label, app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME,
                            false, 0.0, !r.auto);
                    if (at < 0 && "credits".equals(label) && !t.auto) built.removeIf(s -> cr3Replaced(s, ns.startSeconds, ns.endSeconds)); // CR-3
                    if (at >= 0) built.set(at, ns); else built.add(ns);
                    log("Theme " + label + " " + fmt3(r.start) + "-" + fmt3(r.end) + "s "
                            + (r.locked ? "kept as shown" : "arrived late") + " vid=" + vid);
                }
            } catch (Throwable ignored) {
                // The memo is a guard, never a reason to lose a result.
            }
        }

        /** SP-77d: bounded retry release (MAIN postDelayed backoff; current media/newest ask/no applied segment). */
        private void sp77dReleaseAsk(final int media, final int ask, final boolean permanent) {
            final long delay;
            synchronized (this) {
                // A stale failure (older media, or an ask a newer open already replaced) must
                // never touch the live retry state: no permanent latch, no backoff overwrite.
                if (closed || media != mediaGeneration || ask != oneAheadAskSeq) return;
                if (permanent) { sp77dProbePermanent = true; return; }
                long gateMs = 0L; try { gateMs = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().backoffRemainingMs(); } catch (Throwable ignored) { }
                delay = sp77dRetryDelayMs(sp77dProbeAttempts, gateMs);
                if (delay < 0) return;
                sp77dNextProbeAtMs = android.os.SystemClock.uptimeMillis() + delay;
            }
            try {
                MAIN.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (!sp77dReleaseGuard(closed, media, mediaGeneration, ask, oneAheadAskSeq,
                                    oneAheadHasResult || !oneAheadSegs.isEmpty())) return;
                            oneAheadAsked = false;
                        } catch (Throwable ignored) {
                        }
                    }
                }, delay);
            } catch (Throwable ignored) {
            }
        }

        /** SP-77d: the open fetch may run (latch free, skipping enabled for this engine). */
        private boolean sp77dFetchArmed() {
            if (oneAheadAsked) return false;
            if (!IntroSkipPrefs.isOneAheadEnabled(activity) && !IntroSkipPrefs.isBorrowEnabled(activity)
                    && !IntroSkipPrefs.isCreditsTextEnabled(activity)) return false;
            return true;
        }

        /** SP-77d: clears the bounded-retry state (same media reset as the latch). */
        private synchronized void sp77dResetRetryState() {
            sp77dProbeAttempts = 0;
            sp77dNextProbeAtMs = 0L;
            sp77dProbePermanent = false;
        }

        /** SP-77d: consumes one of the 3 gated probes of this media (probe path only). */
        private synchronized boolean sp77dClaimProbeAttempt() {
            if (!sp77dClaimAllowed(sp77dProbeAttempts, sp77dProbePermanent)) return false;
            sp77dProbeAttempts++;
            return true;
        }

        /** SP-77d: a released ask may poll-retry now (attempts left, backoff elapsed, gate free). */
        private synchronized boolean sp77dRetryDue(long nowMs, double posSec) {
            if (closed || oneAheadAsked || oneAheadHasResult || !oneAheadSegs.isEmpty()) return false;
            boolean backedOff = false;
            try { backedOff = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff(); } catch (Throwable ignored) { }
            return sp77dRetryDueState(sp77dProbeAttempts, sp77dProbePermanent, nowMs, sp77dNextProbeAtMs, posSec, attachedAt, backedOff);
        }

        /**
         * Verified one-ahead result for this file, on the NETWORK pool; lowest source. At the start of the
         * episode it comes in like a late online segment. After a job that finished mid-episode it can come
         * at any time, later than any lookup could: inside a segment that holds the auto-skip, the button shows.
         */
        private void maybeFetchOneAhead(final boolean jobFinishedNow) {
            try {
                if (!sp77dFetchArmed()) return;
                final String vid = prepVideoId();
                if (vid == null || vid.length() == 0 || player == null) return;
                android.net.Uri u = player.mediaUri();
                if (u == null) return;
                final String url = String.valueOf(u);
                final int media = mediaGeneration;
                final int ask = ++oneAheadAskSeq;
                oneAheadAsked = true;
                NETWORK.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (media != mediaGeneration) return;
                            if (!app.tikkamasalla.stremio.oneahead.OneAheadTrigger.hasResultFile(activity, vid)) return;
                            if (!sp77dClaimProbeAttempt()) return;
                            long[] id = probeOpenIdentity(url, app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard.NONE);
                            if (id == null) {
                                log("One-ahead: no segment (file probe failed) vid=" + vid);
                                sp77dReleaseAsk(media, ask, sp77dTakePermanentFlag());
                                return;
                            }
                            // SP-54c: the trigger's playing-audio gate compares the stored result's file with this one.
                            app.tikkamasalla.stremio.oneahead.OneAheadTrigger.notePlayingIdentity(vid, url, id[0], id[1]);
                            app.tikkamasalla.stremio.oneahead.OneAheadResult r = app.tikkamasalla.stremio.oneahead.OneAheadTrigger.resultsFor(activity, vid, id[0], id[1]);
                            // A text scan alone (audio detector off, or no audio answer) is a result too.
                            if (r == null && app.tikkamasalla.stremio.oneahead.OneAheadTrigger.textResultsFor(
                                    activity, vid, id[0], id[1]) == null) {
                                log("One-ahead: no segment (no result for this file) play="
                                        + app.tikkamasalla.stremio.oneahead.OneAheadTrigger.sp54cIdTag(id[0], id[1]) + " stored="
                                        + app.tikkamasalla.stremio.oneahead.OneAheadTrigger.sp54cStoredTag(activity, vid) + " vid=" + vid);
                                return;
                            }
                            final List<Segment> built = new ArrayList<>();
                            final java.util.Map<String, app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg> byKey =
                                    new java.util.HashMap<>();
                            if (r != null) for (app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg s : app.tikkamasalla.stremio.oneahead.OneAheadShow.fromResult(r)) {
                                built.add(new Segment(s.start, s.end, s.label, s.source != null ? s.source : app.tikkamasalla.stremio.oneahead.OneAheadResult.SOURCE,
                                        false, 0.0));
                                // fromResult keeps the stored evidence (refs, silence edge); the
                                // bridge Segment drops it, so keep the raw seg for detector-first.
                                byKey.put(s.label + "|" + s.start + "|" + s.end, s);
                            }
                            // The text scan's start loads with the audio result (same file
                            // identity, same thread); the merge happens at combine().
                            final TextLoad textLoad = loadText(vid, id[0], id[1]);
                            final double textStart = textLoad.start;
                            final String textRule = textLoad.rule;
                            int ar = 0;
                            boolean at = false;
                            if (r != null) for (app.tikkamasalla.stremio.oneahead.OneAheadResult.Segment s : r.segments) {
                                if ("credits".equals(s.type)
                                        && app.tikkamasalla.stremio.oneahead.OneAheadResult.SOURCE.equals(s.source)) {
                                    ar = s.refCount;
                                    at = s.startTrough;
                                    break;
                                }
                            }
                            final int audioRefs = ar;
                            final boolean audioTrough = at;
                            final java.util.Map<String, app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg> segByKey = byKey;
                            MAIN.post(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        // The same media, whatever lookups ran again meanwhile.
                                        if (closed || media != mediaGeneration) return;
                                        memoLoad(vid, built, textLoad, jobFinishedNow);
                                        songFirst(built); // SP-355: after the memo has put the theme's range back
                                        oneAheadHasResult = true;
                                        oneAheadSongOnly = r != null && r.songOnly; // SP-354
                                        oneAheadSegs = built;
                                        for (Segment s : built) if (s.isCredits() && !s.buttonOnly && !provisionalThemes.contains("credits") // CR-3: a final ending song is a verified end
                                                && app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME.equals(s.source)) creditsVerifiedTo = Math.max(creditsVerifiedTo, s.endSeconds);
                                        oneAheadSegByKey.clear();
                                        oneAheadSegByKey.putAll(segByKey);
                                        textCreditsStart = textLoad.start;
                                        textCreditsRule = textLoad.rule;
                                        textCreditsAuto = textLoad.auto;
                                        textCreditsEnd = textLoad.end;
                                        textCreditsRoll = textLoad.roll;
                                        textNamesFrom = textLoad.namesFrom;
                                        textNamesEnd = textLoad.namesEnd;
                                        textStored = textLoad.stored;
                                        textPreviewStart = textLoad.previewStart;
                                        textPreviewRule = textLoad.previewRule;
                                        oneAheadAudioRefs = audioRefs;
                                        oneAheadAudioTrough = audioTrough;
                                        if (built.isEmpty()) {
                                            log("One-ahead: no segment (detector ran empty) vid=" + vid);
                                        } else {
                                            if (!jobFinishedNow) {
                                                log("one-ahead stored result offered at open ms="
                                                        + (SystemClock.uptimeMillis() - attachedAt) + " segs=" + built.size());
                                            }
                                            for (Segment s : built) {
                                                log("One-ahead segment " + s.label + " " + fmt3(s.startSeconds)
                                                        + "-" + fmt3(s.endSeconds) + "s (lowest source) [" + s.source + "]");
                                            }
                                        }
                                        combine(SystemClock.uptimeMillis());
                                        if (jobFinishedNow && player != null) {
                                            double at = player.positionMs() / 1000.0;
                                            for (Segment s : segments) {
                                                if (app.tikkamasalla.stremio.oneahead.OneAheadShow.isOneAhead(s.source) && at >= s.startSeconds && at < s.endSeconds) seekHoldKey = s.key();
                                            }
                                        }
                                    } catch (Throwable ignored) {
                                        // One-ahead is optional.
                                    }
                                }
                            });
                        } catch (Throwable ignored) {
                            // One-ahead is optional; nothing here may reach the pool's thread.
                        }
                    }
                });
            } catch (Throwable ignored) {
                // One-ahead is optional.
            }
        }

        /** Collects up to 2 addon subtitle URLs from the player's text tracks or Stremio's PlayerViewModel. */
        private List<String> collectCandidateSubUrls() {
            List<String> urls = new ArrayList<>();
            try {
                if (player != null) {
                    for (SkipPlayer.TextTrack track : player.textTracks()) {
                        String id = track.id;
                        if (id != null && (id.startsWith("http://") || id.startsWith("https://"))) {
                            if (track.selected) urls.add(0, id);
                            else if (!urls.contains(id)) urls.add(id);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            if (!urls.isEmpty()) return urls;
            try {
                Object frag = resolveFragment();
                Object vm = frag == null ? null : viewModelOf(frag);
                if (vm != null) {
                    Object flow = vm.getClass().getMethod("getState").invoke(vm);
                    Object state = flow == null ? null : flow.getClass().getMethod("getValue").invoke(flow);
                    Object subsMap = state == null ? null : state.getClass().getMethod("getSubtitles").invoke(state);
                    Method proxied = vm.getClass().getMethod("proxiedSubtitlesUri",
                            Class.forName("com.stremio.core.types.resource.Subtitle", false,
                                    vm.getClass().getClassLoader()));
                    if (subsMap instanceof Map) {
                        for (Object listObj : ((Map<?, ?>) subsMap).values()) {
                            if (!(listObj instanceof List)) continue;
                            for (Object sub : (List<?>) listObj) {
                                if (sub == null) continue;
                                Object uri = proxied.invoke(vm, sub);
                                if (uri != null) {
                                    String u = uri.toString();
                                    if (u.startsWith("http://") || u.startsWith("https://")) {
                                        urls.add(u);
                                        if (urls.size() >= 2) return urls;
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            return urls;
        }

        private void maybeStartSubPreviewScan() {
            if (closed || movie || hasSegmentType(segments, "preview")) return;
            final double runtime = runtimeSeconds();
            if (runtime < 300.0) return;
            List<String> candidates = collectCandidateSubUrls();
            String targetUrl = null;
            for (String u : candidates) {
                if (subUrlsChecked.add(u)) {
                    targetUrl = u;
                    break;
                }
            }
            if (targetUrl == null || subUrlsChecked.size() > 2) return;
            subPreviewRequested = true;
            final String urlToFetch = targetUrl;
            final int gen = mediaGeneration;
            NETWORK.execute(new Runnable() {
                @Override
                public void run() {
                    final String tail = fetchSubtitleTail(urlToFetch);
                    if (tail == null || tail.isEmpty()) return;
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            if (closed || gen != mediaGeneration || hasSegmentType(segments, "preview")) return;
                            double rt = runtimeSeconds();
                            double credEnd = currentCreditsEndSeconds();
                            double start = detectPreviewStartFromSubText(tail, credEnd, rt);
                            if (start > 0 && rt - start >= 3.5) {
                                Segment prev = clipPostCredit(new Segment(start, rt, "preview", "subtitle-cue"), chaptersV(testMode()));
                                if (prev == null) {
                                    log("Subtitle preview dropped: inside a post-credit chapter");
                                    return;
                                }
                                if (TestSources.withholds(testMode(), prev.source)) {
                                    log("test-sources withheld subtitle-cue preview");
                                    return;
                                }
                                trimCreditsBeforePreview(segments, prev, null);
                                cuePreview = prev;
                                segments.add(prev);
                                Collections.sort(segments, new java.util.Comparator<Segment>() {
                                    @Override
                                    public int compare(Segment a, Segment b) {
                                        return Double.compare(a.startSeconds, b.startSeconds);
                                    }
                                });
                                log("Subtitle preview detected (" + fmt3(start) + "-" + fmt3(rt)
                                        + "s) from addon subtitle tail");
                            } else {
                                log("Subtitle preview scan: no tail trigger in " + clipUrl(urlToFetch));
                            }
                        }
                    });
                }
            });
        }

        /** Live fallback for embedded MKV text tracks where no external URL exists. */
        private void onLiveCues(List<CharSequence> texts) {
            if (texts == null || texts.isEmpty()) return;
            if (hasSegmentType(segments, "preview")) return;
            double runtime = runtimeSeconds();
            if (runtime < 300.0 || lastPos < 0) return;
            double credEnd = currentCreditsEndSeconds();
            double minPos = credEnd > 0
                    ? Math.max(credEnd - 3.0, runtime - 90.0)
                    : runtime - 60.0;
            if (lastPos < minPos || lastPos > runtime - 2.0) return;

            for (CharSequence text : texts) {
                if (text == null) continue;
                String raw = text.toString();
                if (isPreviewBoilerplateCue(raw)) {
                    double start = (credEnd > 0 && lastPos >= credEnd - 1.5 && lastPos - credEnd <= 5.0)
                            ? credEnd : Math.max(minPos, lastPos - 0.2);
                    Segment prev = clipPostCredit(new Segment(start, runtime, "preview", "live-cue"), chaptersV(testMode()));
                    if (prev == null) return;
                    if (TestSources.withholds(testMode(), prev.source)) {
                        log("test-sources withheld live-cue preview");
                        return;
                    }
                    cuePreview = prev;
                    segments.add(prev);
                    log("Live subtitle preview detected at " + fmt3(lastPos)
                            + "s -> segment " + fmt3(prev.startSeconds) + "-" + fmt3(prev.endSeconds) + "s");
                    MAIN.post(precise);
                    return;
                }
            }
        }

        private static String clipUrl(String url) {
            if (url == null) return "";
            int q = url.indexOf('?');
            return q > 0 ? url.substring(0, Math.min(q, 80)) : url.substring(0, Math.min(url.length(), 80));
        }

        /** Credits segment relevant to Next Episode timing: active first, else earliest upcoming. */
        private Segment creditsForNextPill(double pos, double durationSec) {
            int n = segments.size();
            double[] starts = new double[n];
            double[] ends = new double[n];
            boolean[] isCredits = new boolean[n];
            for (int i = 0; i < n; i++) {
                Segment s = segments.get(i);
                if (s == null) continue;
                starts[i] = s.startSeconds;
                ends[i] = s.endSeconds;
                isCredits[i] = s.isCredits();
            }
            int idx = NextPillRule.selectCreditsIndex(pos, durationSec, starts, ends, isCredits);
            return idx >= 0 ? segments.get(idx) : null;
        }

        private boolean maybeShowNext(double pos, long durationMs, boolean playWhenReady, long now) {
            try {
                // Keep a "skipped" notice visible for its full 2.2 s, never clobber it
                // with the next-episode pill on the tick right after a skip.
                boolean noticeActive = noticeUntil != 0 && now <= noticeUntil;
                double durationSec = durationMs > 0 ? durationMs / 1000.0 : 0.0;
                double remaining = durationSec - pos;
                boolean inWindow = NextPillRule.inNextPillWindow(
                        noticeActive, movie, playWhenReady, durationMs, pos, steadyTicks);
                // Pill only (the EOF auto-advance stays governed by NextPillRule). Season finale / last
                // episode: no next video, so no pill and no OK to swallow. Unknown (reflection
                // failed) keeps the pill, as before.
                if (inWindow && (nextStateAt == 0 || now - nextStateAt > 2000L)) {
                    nextStateAt = now == 0 ? 1 : now;
                    nextState = nextVideoState();
                }
                // A post-credit scene is never covered by the pill nor left early by OK.
                boolean postCredits = inWindow
                        && (inPostCreditChapter(pos) || inPostCredits(appPostCredits, pos));
                boolean enabled = inWindow && IntroSkipPrefs.isEnabled(activity);
                boolean creditsOff = inWindow && IntroSkipPrefs.isCreditsOff(activity);
                boolean manualMode = inWindow && IntroSkipPrefs.isManualMode(activity);
                Segment cred = (inWindow && enabled) ? creditsForNextPill(pos, durationSec) : null;
                NextPillRule.Decision d = NextPillRule.decide(
                        noticeActive, movie, playWhenReady, pos, durationMs, steadyTicks,
                        eofAutoAdvanced, manualMode, enabled, creditsOff,
                        nextState, postCredits,
                        cred != null ? cred.startSeconds : Double.NaN,
                        cred != null ? cred.endSeconds : Double.NaN,
                        cred != null ? cred.source : "");
                if (d.action == NextPillRule.KEEP_OFF) return false;
                if (d.action == NextPillRule.HIDE) {
                    if ("before-credits".equals(d.why)) {
                        String holdKey = d.source + "|" + d.creditsStart;
                        if (!holdKey.equals(nextHoldLogKey)) {
                            nextHoldLogKey = holdKey;
                            log(NextPillRule.formatHeldLog(pos, durationSec, d));
                            PlaybackDiary.ev(activity, "next.hold",
                                    "pos", pos, "dur", durationSec, "rem", remaining,
                                    "why", d.why, "src", d.source,
                                    "cs", d.creditsStart, "ce", d.creditsEnd);
                        }
                    }
                    if (nextPill) hidePill(true);
                    return false;
                }
                if (d.action == NextPillRule.AUTO_ADVANCE) {
                    eofAutoAdvanced = true;
                    log("Timer overrun past duration (" + fmt(pos) + "s / " + fmt(durationSec)
                            + "s): auto-advancing to next episode");
                    hidePill(false);
                    playNextEpisode();
                    return true;
                }
                if (pillShown && nextPill) {
                    refreshArmed(now);
                } else {
                    showNextEpisode(pos, durationSec, d);
                    nextWaitMs = (long) (remaining * 1000.0);
                    refreshArmed(now);
                }
                // The wait is only drawn when the episode really moves on by itself at its end.
                if (pill != null) pill.setCountdown(enabled && !manualMode ? now + (long) (remaining * 1000.0) : 0L, nextWaitMs);
                return true;
            } catch (Throwable ignored) {
                return false;
            }
        }

        /** One automatic skip per segment and media: keyed by exact window so one
         * segment can never poison another that shares its label. */
        private boolean wasSkipped(Segment segment) {
            return autoSkipped.contains(segment.key());
        }

        /** SP-337: see {@link ExtendSkip#allowed}: openings and recaps; credits only up to a verified end (CR-3). */
        private boolean sp337ExtendOk(Segment segment, double pos, long durationMs) {
            if (segment == null) return false;
            double end = segment.endSeconds;
            if (durationMs > 0 && end * 1000.0 > durationMs - 1000.0) {
                end = Math.max(segment.startSeconds, (durationMs - 1000.0) / 1000.0); // skip() clamps its target the same way
            }
            if (segment.isCredits() && !ExtendSkip.creditsMayExtend(extendDone, lastBackAt, end,
                    IntroSkipPrefs.isCreditsTextEnabled(activity) && !textStored, durationMs / 1000.0 - end)) return false; // CR-27
            return ExtendSkip.allowed(extendDone, lastBackAt, segment.label, "OP".equals(segment.label) || segment.isRecap()
                    || segment.isCredits() && segment.endSeconds <= creditsVerifiedTo + 0.01, segment.startSeconds, end, pos); // CR-3: verified credits too
        }

        /** Shadow poll entry: same question to SkipDecision, log only on disagreement. Never throws. */
        private void shadowPoll(Segment segment, int state, boolean playing, boolean playWhenReady,
                double pos, long durationMs, long now, boolean autoPending, boolean flowReady) {
            try {
                if (segment == null) return;
                String key = shadowKey(segment);
                if (key == null) return;
                String old;
                if (autoPending && playing && flowReady) old = "auto";
                else if (playWhenReady && !autoPending && !shadowHeld(segment, now)) old = "button";
                else old = "none";
                shadowFinish(key, segment, old, shadowSnapshot(segment, state, playing, pos, durationMs, now));
            } catch (Throwable ignored) {
            }
        }

        /** Shadow pre-frame entry: the firing pre-skip is old=auto; denied ones fall through to the poll. */
        private void shadowPre(Segment candidate, int state, double pos, long durationMs) {
            try {
                if (candidate == null) return;
                String key = shadowKey(candidate);
                if (key == null) return;
                long now = SystemClock.uptimeMillis();
                boolean playing = false;
                try {
                    playing = player != null && player.isPlaying();
                } catch (Throwable ignored) {
                }
                shadowFinish(key, candidate, "auto", shadowSnapshot(candidate, state, playing, pos, durationMs, now));
            } catch (Throwable ignored) {
            }
        }

        /** Per-episode rollover plus once-per-segment dedup; null means already logged. Never throws. */
        private String shadowKey(Segment segment) {
            String ep = identity == null ? "" : identity;
            if (skipDecisionEp == null || !skipDecisionEp.equals(ep)) {
                if (skipDecisionEp != null && skipDecisionSegs > 0) {
                    log("skip-decision summary segs=" + skipDecisionSegs + " agree=" + skipDecisionAgree + " differ=" + skipDecisionDiffer);
                }
                skipDecisionEp = ep;
                skipDecisionSegs = 0;
                skipDecisionAgree = 0;
                skipDecisionDiffer = 0;
                skipDecisionSeen.clear();
            }
            String key = ep + "|" + segment.key();
            if (skipDecisionSeen.containsKey(key)) return null;
            skipDecisionSeen.put(key, Boolean.TRUE);
            skipDecisionSegs++;
            return key;
        }

        /** The pre-first-frame button hold that keeps the poll from showing any button. Never throws. */
        private boolean shadowHeld(Segment segment, long now) {
            try {
                return PreSkip.holdButtonBeforeFirstFrame(firstFrameRendered, segment.startSeconds)
                        && (firstReadyAt != 0 ? now - firstReadyAt : now - attachedAt) < PreSkip.HOLD_MAX_MS;
            } catch (Throwable ignored) {
                return false;
            }
        }

        /** Snapshot from the same prefs/fields the gate just read; sameCurrent is post-entry by design. */
        private SkipDecision.Snapshot shadowSnapshot(Segment segment, int state, boolean playing,
                double pos, long durationMs, long now) {
            SkipDecision.Snapshot s = new SkipDecision.Snapshot();
            s.state = state;
            s.playing = playing;
            s.pos = pos;
            s.durationMs = durationMs;
            s.now = now;
            s.enabled = IntroSkipPrefs.isEnabled(activity);
            s.movie = movie;
            s.jumped = false;
            s.jumpedBack = false;
            s.jumpedForward = false;
            s.flowTicks = flowTicks;
            s.steadyTicks = steadyTicks;
            s.firstPlayingAt = firstPlayingAt;
            s.guardUntil = guardUntil;
            s.skippedAt = skippedAt;
            s.seekHoldKey = seekHoldKey;
            if (seekHoldKey != null) {
                for (Segment hs : segments) {
                    if (hs.key().equals(seekHoldKey)) {
                        s.seekHoldStartSeconds = hs.startSeconds;
                        s.seekHoldEndSeconds = hs.endSeconds;
                        break;
                    }
                }
            }
            s.sameCurrent = true;
            s.currentBySeek = currentBySeek;
            s.currentByJump = currentByJump;
            s.lastSeekKeyAt = lastSeekKeyAt;
            s.inheritSeek = false;
            Integer jumpCount = jumpSkips.get(segment.key());
            s.jumpCount = jumpCount == null ? 0 : jumpCount.intValue();
            s.skippedAlready = wasSkipped(segment) && !sp337ExtendOk(segment, pos, durationMs);
            s.recaps = IntroSkipPrefs.isRecapsEnabled(activity);
            s.creditsOff = IntroSkipPrefs.isCreditsOff(activity);
            s.previews = IntroSkipPrefs.isPreviewsEnabled(activity);
            s.creditsAuto = IntroSkipPrefs.isCreditsAuto(activity);
            s.manualMode = IntroSkipPrefs.isManualMode(activity);
            s.startSeconds = segment.startSeconds;
            s.endSeconds = segment.endSeconds;
            s.label = segment.label;
            s.source = segment.source;
            s.toEnd = segment.toEnd;
            s.groupDurationSeconds = segment.groupDurationSeconds;
            s.buttonOnly = segment.buttonOnly;
            return s;
        }

        /** Compare and log once per segment; agree/differ feed the per-episode summary. Never throws. */
        private void shadowFinish(String key, Segment segment, String old, SkipDecision.Snapshot s) {
            try {
                if (s == null) {
                    skipDecisionAgree++;
                    return;
                }
                SkipDecision d = SkipDecision.decide(s);
                String nev = d.action == SkipDecision.Action.SKIP ? "auto"
                        : d.action == SkipDecision.Action.BUTTON ? "button" : "none";
                if (nev.equals(old)) {
                    skipDecisionAgree++;
                } else {
                    skipDecisionDiffer++;
                    log("skip-decision differ seg=" + segment.label + " " + fmt(segment.startSeconds)
                            + "-" + fmt(segment.endSeconds) + " old=" + old + " new=" + nev + " why=" + d.reason);
                }
            } catch (Throwable ignored) {
            }
        }

        /** Upper segment bound clamped below the EOF seek clamp, so landing from an
         * end-of-file skip never re-enters the same segment on the next tick. */
        private Segment segmentAt(double pos, long durationMs) {
            boolean recaps = IntroSkipPrefs.isRecapsEnabled(activity);
            boolean creditsOff = IntroSkipPrefs.isCreditsOff(activity);
            boolean previews = IntroSkipPrefs.isPreviewsEnabled(activity);
            double eofSeekCap = durationMs > 0
                    ? (durationMs - 1000.0) / 1000.0 - 0.25 : Double.MAX_VALUE;
            for (Segment segment : segments) {
                if (segment.isPostCredits()) continue; // protected scene, never offered (defence in depth)
                if (!recaps && segment.isRecap()) continue;
                if (creditsOff && segment.isCredits()) continue;
                if (!previews && segment.isPreview()) continue;
                double endLimit = Math.min(segment.endSeconds - 0.4, eofSeekCap);
                if (pos >= segment.startSeconds && pos < endLimit) return segment;
            }
            return null;
        }

        /**
         * The segment a viewer seek to pos holds. Backward: the one it landed in, else the next one
         * starting within SEEK_HOLD_LEAD_S (exactly SEEK_HOLD_LEAD_S ahead is held, the re-arm needs
         * strictly more). Forward: only a landing >= SEEK_HOLD_FORWARD_LAG_S inside. Previews and auto-credits are exempt (everyone fast-forwards
         * into them, see the forward-lag rule), as is any type the prefs hide.
         */
        private Segment seekHoldTarget(Segment at, double pos, boolean back) {
            Segment target = at;
            // Forward seeks are the viewer passing through: only a deep landing (lag >= 15 s) holds,
            // a landing before the segment or shallow inside it still auto-skips.
            if (!back) return target != null && pos - target.startSeconds >= SEEK_HOLD_FORWARD_LAG_S
                    && !target.isPreview() && !(target.isCredits() && wantsAuto(target)) ? target : null;
            if (target == null) {
                boolean recaps = IntroSkipPrefs.isRecapsEnabled(activity);
                boolean creditsOff = IntroSkipPrefs.isCreditsOff(activity);
                boolean previews = IntroSkipPrefs.isPreviewsEnabled(activity);
                for (Segment next : segments) {
                    if (next.isPostCredits() || (!recaps && next.isRecap())
                            || (creditsOff && next.isCredits()) || (!previews && next.isPreview())) continue;
                    double ahead = next.startSeconds - pos;
                    if (ahead > 0 && ahead <= SEEK_HOLD_LEAD_S) {
                        target = next;
                        break;
                    }
                }
            }
            if (target == null || target.isPreview() || (target.isCredits() && wantsAuto(target))) return null;
            return target;
        }

        /** The held segment is gone (re-merged), or playback is past its end or well before its start. */
        private boolean seekHoldReleased(double pos) {
            for (Segment s : segments) {
                if (s.key().equals(seekHoldKey)) {
                    return pos >= s.endSeconds || pos < s.startSeconds - SEEK_HOLD_LEAD_S;
                }
            }
            return true;
        }

        private boolean wantsAuto(Segment segment) {
            if (segment.buttonOnly) return false;
            if (segment.isPreview())
                return IntroSkipPrefs.isPreviewsEnabled(activity) && !IntroSkipPrefs.isManualMode(activity);
            if (segment.isCredits()) return IntroSkipPrefs.isCreditsAuto(activity);
            return !IntroSkipPrefs.isManualMode(activity);
        }

        /**
         * Pre-frame skip: a segment starting at ~0:00 whose times are known before playback
         * has ever moved is seeked past at once, while the loading screen is still up, so the
         * viewer never sees the intro start and then freeze on the seek. The seek is the
         * engine's own skip() (EXACT seek, guard, diary "skip"); the gate is PreSkip, fed
         * with the same wantsAuto/per-type answers the normal auto-skip uses. No wait is ever
         * added and playWhenReady is never touched (a refresh-rate hold at the start position
         * simply leaves the window open): any "no" - late data, a setting off, a resume
         * elsewhere - keeps the normal auto-skip exactly as before. Media3 path only (the
         * Compose engines report neither first frame nor is-playing to this session).
         */
        private boolean maybePreSkip() {
            try {
                if (closed || preSkipDone || segments.isEmpty() || player == null) return false;
                int state = player.playbackState();
                double pos = player.positionMs() / 1000.0;
                long durationMs = player.durationMs();
                if (initialPos < 0 && !everPlayed && state != SkipPlayer.STATE_IDLE) initialPos = pos;
                Segment candidate = null;
                for (Segment s : segments) {
                    if (s.startSeconds <= PreSkip.EPISODE_START_MAX_S
                            && pos >= s.startSeconds - PreSkip.LEAD_S
                            && pos < s.endSeconds - PreSkip.END_MARGIN_S) {
                        candidate = s;
                        break;
                    }
                }
                if (candidate == null) return false;
                boolean typeEnabled = (!candidate.isRecap() || IntroSkipPrefs.isRecapsEnabled(activity))
                        && (!candidate.isCredits() || !IntroSkipPrefs.isCreditsOff(activity))
                        && (!candidate.isPreview() || IntroSkipPrefs.isPreviewsEnabled(activity));
                // Compose engines (PortSkipPlayer) have no Media3 listener, so permit pre-frame skip
                // once the stream timeline is prepared (STATE_READY + known duration) before motion starts.
                boolean preSkipEngineOk = (player instanceof Media3SkipPlayer)
                        || (state == SkipPlayer.STATE_READY && durationMs > 0);
                String deny = PreSkip.denyReason(preSkipEngineOk,
                        IntroSkipPrefs.isEnabled(activity), movie || !kindResolved, typeEnabled,
                        wantsAuto(candidate), wasSkipped(candidate), preSkipDone, everPlayed,
                        lastSeekKeyAt != 0, state, candidate.startSeconds, candidate.endSeconds,
                        pos, initialPos, durationMs > 0 ? durationMs / 1000.0 : 0.0);
                if (deny != null) {
                    if (everPlayed && !preSkipMissLogged && player instanceof Media3SkipPlayer) {
                        preSkipMissLogged = true;
                        log("Pre-frame skip missed " + candidate.label + " " + fmt3(candidate.startSeconds)
                                + "-" + fmt3(candidate.endSeconds) + "s (" + deny
                                + "): normal auto-skip applies");
                    }
                    return false;
                }
                if (undoneSkips.contains(candidate.key()) || noLength(durationMs)) return false;
                shadowPre(candidate, state, pos, durationMs);
                // A pending source can still narrow this window while the player only
                // prepares: hold the seek (no added wait, playWhenReady untouched) until
                // sources answer, READY, or a frame renders. Chapter windows never wait.
                if ((!aniDone || !introDone) && !firstFrameRendered
                        && state == SkipPlayer.STATE_BUFFERING
                        && !InnerBounds.chapterGuarded(candidate.source) && !OwnTimes.isOwn(candidate.source)) {
                    if (!preSkipDeferLogged) {
                        preSkipDeferLogged = true;
                        log("Pre-frame skip deferred " + candidate.label + " "
                                + fmt3(candidate.startSeconds) + "-" + fmt3(candidate.endSeconds)
                                + "s: online sources pending (aniDone=" + aniDone
                                + ", introDone=" + introDone + "), firing with latest bounds before first frame");
                    }
                    return false;
                }
                preSkipDone = true;
                log("Pre-frame skip " + candidate.label + " " + fmt3(candidate.startSeconds) + "-"
                        + fmt3(candidate.endSeconds) + "s at pos " + fmt3(pos) + "s (state " + state
                        + ", firstFrame=" + firstFrameRendered + ", source " + candidate.source + ")");
                PlaybackDiary.ev(activity, "skip.pre", "type", candidate.label, "from", pos,
                        "to", candidate.endSeconds, "state", state, "frame", firstFrameRendered,
                        "seg", PlaybackDiary.seg(candidate.label, candidate.startSeconds,
                                candidate.endSeconds, candidate.source));
                skip(candidate, true, pos, durationMs, true);
                return true;
            } catch (Throwable error) {
                log("ERROR pre-frame skip: " + error);
                return false;
            }
        }

        private void skip(Segment segment, boolean automatic, double pos, long durationMs) {
            skip(segment, automatic, pos, durationMs, false);
        }

        private void skip(Segment segment, boolean automatic, double pos, long durationMs,
                          boolean preFrame) {
            if (noLength(durationMs)) return; // VLC-3
            try {
                SubGapShadow.logCheck(segment.label, segment.startSeconds, segment.endSeconds);
            } catch (Throwable ignored) {
            }
            double target = segment.endSeconds;
            // Chain credits straight through an adjacent preview when both are
            // auto: one seek instead of two, and the preview can never strand.
            Segment chainedPreview = null;
            if (segment.isCredits() && IntroSkipPrefs.isPreviewsEnabled(activity)
                    && !IntroSkipPrefs.isManualMode(activity)) {
                for (Segment s : segments) {
                    // Confirmed auto-previews (chapter, same-cut database, text card,
                    // subtitle cue) consolidate with auto-credits into one seek; buttonOnly
                    // previews (different cut, tail-chapter, post-ed-tail) never auto-chain.
                    if (s.isPreview() && canChainPreview(segment, s,
                            IntroSkipPrefs.isPreviewsEnabled(activity),
                            IntroSkipPrefs.isManualMode(activity)) && wantsAuto(s)
                            && s.endSeconds > target) {
                        target = s.endSeconds;
                        chainedPreview = s;
                        break;
                    }
                }
            }
            if (durationMs > 0 && target * 1000.0 > durationMs - 1000.0) {
                target = Math.max(segment.startSeconds, (durationMs - 1000.0) / 1000.0);
            }
            String mode;
            skippedAt = SystemClock.uptimeMillis();
            try {
                mode = exactSeek(Math.round(target * 1000.0));
            } catch (Throwable error) {
                log("ERROR seek: " + error);
                return;
            }
            if (automatic && target > pos) {
                ownSkips.add(new double[]{pos, target, (double) skippedAt, 0.0, 0.0}); // SP-137: counts once it has landed
                if (ownSkips.size() > 8) ownSkips.remove(0);
                extendDone.add(new ExtendSkip.Done(segment.label, segment.startSeconds, segment.endSeconds, target, skippedAt));
                if (extendDone.size() > 8) extendDone.remove(0);
            }
            // Mark EOF-clamped skips too, so an end-of-file preview cannot loop back
            // into its own segment on the landing tick.
            boolean clampedToEof = durationMs > 0 && target * 1000.0 >= durationMs - 1500.0;
            if (!automatic || target - pos >= 3.0 || clampedToEof) {
                autoSkipped.add(segment.key());
                skippedSegs.add(segment);
                if (chainedPreview != null) {
                    autoSkipped.add(chainedPreview.key());
                    skippedSegs.add(chainedPreview);
                }
            }
            guardUntil = SystemClock.uptimeMillis() + 2500L;
            guardTarget = target;
            guardSegment = automatic ? segment : null;
            landingCheckAt = SystemClock.uptimeMillis() + 1000L;
            current = null;
            log((automatic ? "SKIP AUTO " : "SKIP MANUAL ") + segment.label
                    + (chainedPreview != null ? "+preview " : " ") + fmt3(pos)
                    + "s -> " + fmt3(target) + "s (segment " + fmt3(segment.startSeconds) + "-"
                    + fmt3(segment.endSeconds) + ", source " + segment.source + ", seek " + mode + ")");
            PlaybackDiary.ev(activity, "skip", "type", segment.label, "how", automatic ? "auto" : "button", "from", pos, "to", target, "seg", PlaybackDiary.seg(segment.label, segment.startSeconds, segment.endSeconds, segment.source), "seek", mode);
            Segment noted = chainedPreview != null ? chainedPreview : segment;
            if (preFrame) {
                if (!firstFrameRendered) {
                    // Nothing may flash over the loading screen: hold the notice until
                    // the first frame renders (onFirstFrameRendered / the tick flush).
                    pendingPreSkipNotice = PreSkip.notice(noted.skippedText(),
                            noted.startSeconds, noted.endSeconds);
                    pendingPreSkipUndoFromSec = pos;
                    pendingPreSkipUndoSeg = noted;
                    log("Pre-frame notice held until first frame: " + pendingPreSkipNotice);
                } else {
                    // Last-chance retry at the first picture: same 4 s notice with the range.
                    showNotice(PreSkip.notice(noted.skippedText(),
                            noted.startSeconds, noted.endSeconds), PREFRAME_NOTICE_MS, pos, noted);
                }
            } else {
                showNotice(noted.skippedText(), pos, noted);
            }
        }

        private boolean noLengthSeekLogged;

        /**
         * VLC-3: no seek with a length of 0 or less: the backup player clamps a seek to its length - 1 ms (-1 ms with
         * none). ExoPlayer's unknown length (TIME_UNSET) clamps nothing and seeks as before. Logs once.
         */
        private boolean noLength(long durationMs) {
            if (durationMs > 0 || durationMs == androidx.media3.common.C.TIME_UNSET) return false;
            if (!noLengthSeekLogged) log("seek refused why=no-length");
            noLengthSeekLogged = true;
            return true;
        }

        /**
         * Stremio builds its ExoPlayer with SeekParameters.NEXT_SYNC: every seek lands on the
         * next keyframe, seconds past the target. Our skip asks the player for EXACT for the seek
         * (SkipPlayer.beginExactSeek) and restores the original mode after the guard window,
         * because restoring immediately races the async seek and it still snaps to keyframes.
         */
        private String exactSeek(long targetMs) {
            boolean exact = !legacySeek() && player.beginExactSeek();
            if (exact) {
                // Keep EXACT active while the async seek completes: restoring
                // NEXT_SYNC on the next line races the playback thread and
                // the seek still snaps to keyframes (verified in logcat).
                restoreSeekAt = SystemClock.uptimeMillis() + 2500L;
            }
            player.seekTo(targetMs);
            return exact ? "EXACT" : "default";
        }

        /** Restores the player's original seek parameters once the guard window ends. */
        private void restoreSeekParameters() {
            player.endExactSeek();
        }

        /** Restores the original seek parameters now if an exact seek is still pending, and clears it. */
        private void flushSeekRestore() {
            if (restoreSeekAt == 0) return;
            restoreSeekAt = 0;
            try {
                if (player != null) restoreSeekParameters();
            } catch (Throwable error) {
                log("ERROR seek restore: " + error);
            }
        }

        // ------------------------------------------------------------- media

        private void resolveMedia(long now, long durationMs, boolean kindOnly) {
            String id;
            try {
                id = player.mediaIdentity();
            } catch (Throwable error) {
                return;
            }
            if (identity != null && !identity.equals(id)) {
                log("New media detected");
                // Same player, new media in place: the attach time belongs to the new
                // media (prepareNext's prepared-start watchdog compares against it).
                attachedAt = now;
                resetMedia();
            }
            identity = id;
            if (movie && kindResolved) return;
            if (!kindResolved) {
                if (now < nextKindAt) return;
                nextKindAt = now + 1000L;
                resolveKind();
                if (!kindResolved || movie) return;
            }
            if (kindOnly) return;
            if (cachedVideoId == null) cachedVideoId = stremioVideoId(anchor);
            if (!chaptersRequested) {
                chaptersRequested = true;
                chapterUri = player.mediaUri();
                // Stream pick (before the first frame): the fast intro's clock starts here.
                app.tikkamasalla.stremio.oneahead.OneAheadTrigger.noteStreamPick(NextPrepCore.fullVideoId(cachedVideoId));
                // Read at stream start (before the first frame), never mid-playback; a late attach reads at once.
                if (firstReadyAt == 0) {
                    chapterTimingPending = true;
                } else {
                    log("chapter read at stream start (0ms before first frame, player already READY)");
                }
                startChapters(chapterUri);
                prelistenPending = firstReadyAt == 0; // SP-145: only before the first picture
            }
            // SP-145: asked every tick until the reader runs, the answer is 'never', or the first picture is there (on a
            // show seen for the first time the theme ids land about a second after the pick).
            if (prelistenPending) {
                if (firstReadyAt != 0) prelistenPending = false;
                else startPrelisten(chapterUri);
            }
            // The stored one-ahead result is read at open; startFetch runs only after the duration wait (up to 8 s).
            // Same switch as startFetch: with skipping off nothing is asked.
            if (IntroSkipPrefs.isEnabled(activity)) maybeFetchOneAhead(false);
            if (loadedKey != null) {
                if (fetchedLength == 0 && durationMs > 0 && pendingInfo != null) {
                    long realSec = Math.round(durationMs / 1000.0);
                    if (realSec > 0) {
                        log("Duration now known (" + realSec + "s): refreshing lookup");
                        startFetch(pendingInfo, realSec, durationMs);
                    }
                }
                return;
            }
            if (pendingInfo == null) {
                // The metadata scan uses reflection: retry for ~30 s, then stop (movies,
                // trailers) until the media item changes.
                if (now < nextInfoAt || infoAttempts >= 20) return;
                infoAttempts++;
                nextInfoAt = now + 1500L;
                MediaInfo info = mediaInfoFor(player, anchor, cachedVideoId);
                if (!info.snapshot.equals(lastSnapshot)) {
                    lastSnapshot = info.snapshot;
                    log("MEDIA\n" + info.debug);
                }
                if (!info.ready()) {
                    return;
                } else {
                    pendingInfo = info;
                    readySince = now;
                }
            }
            // The requests carry the file's length (AniSkip filters submissions by it, and the submission measured on
            // our cut puts the skip on the right seconds), so they are asked again with it when it arrives (the
            // refresh above). Until then they run at once without it: durationHold lets only a duration-free intro
            // out, everything judged by the runtime waits for the duration (8 s at most, as the lookups used to).
            if (durationMs <= 0 && now - readySince < DURATION_WAIT_MS) {
                if (preparedLookupsWaiting(pendingInfo, IntroSkipPrefs.isAnimeEnabled(activity))) return; // the length-known call takes them
                earlyLookups = true;
            }
            if (!movie) {
                String openVid = prepVideoId();
                if (openVid != null && !openVid.isEmpty()) {
                    SubPrefetch.fetchForRecapAsync(activity, openVid);
                }
            }
            log("lookups started at open ms=" + (now - attachedAt));
            startFetch(pendingInfo, durationMs > 0 ? Math.round(durationMs / 1000.0) : 0L, durationMs);
        }

        /**
         * Series or movie, from every signal: Stremio's video id, its meta type and (with no id and
         * no type readable) a season+episode in the title. Only "series" opens the skip engine; a
         * movie, a conflict or no signal stays closed. Retries once a second for ~15 s, then gives up.
         */
        private void resolveKind() {
            String[] signals = stremioKindSignals(anchor);
            int season = 0;
            int episode = 0;
            if (signals[0].length() == 0 && signals[1].length() == 0) {
                try {
                    MediaInfo info = mediaInfoFor(player, anchor, null);
                    season = info.season;
                    episode = info.episode;
                } catch (Throwable ignored) {
                }
            }
            String[] kind = classifyKind(signals[0], signals[1], season, episode);
            String what = "videoId=" + (signals[0].length() == 0 ? "<unreadable>" : signals[0])
                    + " type=" + (signals[1].length() == 0 ? "<unreadable>" : signals[1]);
            kindAttempts++;
            if ("series".equals(kind[0])) {
                kindResolved = true;
                movie = false;
                log("Series (" + kind[1] + "): " + what);
            } else if ("movie".equals(kind[0])) {
                kindResolved = true;
                markMovie();
                log("Movie (" + kind[1] + "): " + what);
                PlaybackDiary.ev(activity, "play", "app", "stremio", "type", "movie", "vid", signals[0], "engine", player.engineName());
            } else if (kindAttempts >= 15) {
                kindResolved = true;
                log("Movie or series unresolved (" + kind[1] + "), skipping disabled: " + what);
            }
        }

        /** A movie: drop everything that could skip and stop all lookups until the media changes. */
        private void markMovie() {
            movie = true;
            fetchGeneration++;
            aniDeferred = false;
            skipDeferred = false;
            if (introChain != null) {
                introChain.superseded = true;
                introChain = null;
            }
            preIntroRaw = null;
            mediaGeneration = nextMediaGeneration();
            liveEarGen = 0;
            sawIdleAfterAlive = false;
            clearLastAudio();
            segments.clear();
            autoSkipped.clear();
            skippedSegs.clear();
            extendDone.clear(); creditsVerifiedTo = 0;
            lastBackAt = 0;
            landFails.clear();
            cuePreview = null;
            appPostCredits = null;
            oneAheadSegs = new ArrayList<>();
            oneAheadHasResult = false;
            oneAheadAsked = false;
            sp77dResetRetryState();
            oneAheadSegByKey.clear();
            provisionalThemes.clear();
            textCreditsStart = Double.NaN;
            textCreditsRule = "none";
            textCreditsAuto = false;
            textCreditsEnd = Double.NaN;
            textCreditsRoll = Double.NaN;
            textNamesFrom = textNamesEnd = Double.NaN;
            textStored = false;
            textPreviewStart = Double.NaN;
            textPreviewRule = "none";
            oneAheadAudioRefs = 0;
            oneAheadAudioTrough = false;
            chapters = null;
            online = null;
            onlineSource = null;
            appliedSignature = null;
            current = null;
            hidePill(false);
        }

        private void startFetch(MediaInfo info, final long episodeLength, final long runtimeMs) {
            loadedKey = info.key;
            fetchedLength = episodeLength;
            pendingInfo = info;
            app.tikkamasalla.stremio.oneahead.ThemeLiveStage.sp196Mark(info.imdbId + ":" + info.season + ":" + info.episode); // SP-196 (review 2)
            if (!diaryPlay) { diaryPlay = true; PlaybackDiary.ev(activity, "play", "app", "stremio", "type", "series", "title", info.title, "vid", cachedVideoId == null ? null : cachedVideoId[0], "id", info.imdbId, "s", info.season, "e", info.episode, "engine", player.engineName(), "host", chapterUri == null ? "" : PlaybackDiary.host(chapterUri.toString())); }
            if (!IntroSkipPrefs.isEnabled(activity)) {
                aniDone = true;
                introDone = true;
                log("Lookup skipped: disabled in settings");
                return;
            }
            final int generation = ++fetchGeneration;
            final String title = info.title;
            final int season = info.season;
            final int episode = info.episode;
            final String imdbId = info.imdbId;
            IntroChain prev = introChain != null && introChain.sameEpisode(imdbId, title, season, episode)
                    ? introChain : null;
            if (prev != null) {
                prev.superseded = true;
            } else if (introChain != null) {
                introChain.superseded = true;
                introChain = null;
            }
            aniDone = false;
            introDone = false;
            aniDeferred = false;
            skipDeferred = false;
            // A same-episode duration refresh reuses the prior chain's lists via handoff
            // (no refetch), but never its assembled display list: the open pass parsed
            // with length 0 (no duration check), so keeping it would offer unverified
            // credits/recaps as full skips after the duration is known and before the
            // refresh verifies the cut. Always clear; the handoff repopulates without network.
            introResult = null;
            aniResult = null;
            aniRetryPending = false;
            introRetryPending = false;
            final long startedAt = SystemClock.uptimeMillis();
            log("Lookup: " + title + " S" + season + "E" + episode + " length=" + episodeLength + "s");
            PlaybackDiary.ev(activity, "lookup", "title", title, "s", season, "e", episode, "id", imdbId, "len", episodeLength, "ani", IntroSkipPrefs.isAnimeEnabled(activity), "mode", IntroSkipPrefs.mode(activity));
            log(NextPrep.pickRuntimeLine(episodeLength, preSkipsGroupSec(imdbId, title, season, episode), 0));
            log("Settings: enabled=" + IntroSkipPrefs.isEnabled(activity)
                    + " anime=" + IntroSkipPrefs.isAnimeEnabled(activity)
                    + " mode=" + IntroSkipPrefs.mode(activity)
                    + " recaps=" + IntroSkipPrefs.isRecapsEnabled(activity));
            maybeFetchOneAhead(false);
            PreSkips pre = takePreSkips(imdbId, title, season, episode, episodeLength,
                    IntroSkipPrefs.isAnimeEnabled(activity));
            if (pre != null) {
                // Looked up while the previous episode played (same lookups, length within tolerance).
                log("Lookup: prepared during the previous episode (length " + pre.length + "s)");
                PlaybackDiary.ev(activity, "next.skips", "used", true, "s", season, "e", episode);
                preIntroRaw = pre.introRaw != null ? new ArrayList<Segment>(pre.introRaw) : null;
                if (pre.ani != null) {
                    onAniSkip(generation, new ArrayList<Segment>(pre.ani), startedAt, false, 0, null);
                } else {
                    aniDone = true;
                    onlineStartedAt = startedAt;
                }
                if (pre.intro != null) {
                    onIntroDb(generation, new ArrayList<Segment>(pre.intro), startedAt,
                            new java.util.LinkedHashSet<String>(), 0, false, null);
                } else {
                    introDone = true;
                }
                return;
            }
            // AniSkip and IntroDB run on separate threads with separate error handling:
            // IntroDB can never delay or break AniSkip. Each result is applied as soon as
            // it arrives and re-merged (AniSkip > TheIntroDB > IntroDB.app > SkipDB).
            if (IntroSkipPrefs.isAnimeEnabled(activity)) {
                if (deferAniSkip(earlyLookups, episodeLength)) {
                    aniDeferred = true;
                    log("AniSkip deferred: waiting for episode duration");
                    sp188EarlyId(generation, imdbId, title, season, episode); // SP-188: the id and the first song, ahead
                } else {
                    runAniSkip(generation, imdbId, title, season, episode, episodeLength, startedAt, 0);
                }
            } else {
                aniDone = true;
                onlineStartedAt = startedAt;
                log("AniSkip skipped: disabled in settings");
            }
            if (isKitsuId(imdbId)) {
                introDone = true;
                log("IntroDB skipped: Kitsu id " + imdbId + " has no IMDb season/episode");
                return;
            }
            boolean deferSkip = deferSkipDb(earlyLookups, episodeLength);
            skipDeferred = deferSkip;
            runIntroChain(generation, new IntroChain(activity, imdbId, title, season, episode,
                            episodeLength, runtimeMs, deferSkip, prev),
                    null, startedAt, 0);
        }

        private DebugLogger lookupLogger() {
            return new DebugLogger() {
                @Override
                public void log(String message) {
                    Session.this.log(message);
                }
            };
        }

        /**
         * SP-188: the AniSkip lookup waits up to 8 s for the episode's duration, and the anime id the theme-song
         * stage needs is found inside that lookup, so the stage could not load its song before the first picture
         * (TV 12-06, Clevatess S1E2: episode known 03:08:34.6, id 03:08:43.2, first picture 03:08:43.1). Here only
         * the id is resolved at once (the same search, into the same caches) and the first opening song is fetched
         * and decoded ahead (ThemeLiveStage.sp188Prewarm). No skip time comes from this; AniSkip runs later, as before.
         */
        private void sp188EarlyId(final int generation, final String imdbId, final String title, final int season,
                final int episode) {
            try {
                if (!app.tikkamasalla.stremio.oneahead.ThemeLiveStage.sp188On()) return;
                if (!IntroSkipPrefs.isEnabled(activity) || !IntroSkipPrefs.isOneAheadEnabled(activity)) return;
                String cur = prepVideoId();
                final String vid = cur != null && cur.length() > 0 ? cur
                        : (isImdbId(imdbId) ? imdbId + ":" + season + ":" + episode : "");
                if (vid.length() == 0) return;
                final DebugLogger logger = lookupLogger();
                final android.content.Context ctx = activity.getApplicationContext();
                final long t0 = SystemClock.uptimeMillis();
                NETWORK.execute(new Runnable() {
                    @Override
                    public void run() {
                        beginSource(ANISKIP_BUDGET_MS);
                        try {
                            int[] ids = sp188ThemeIds(ctx, imdbId, title, season, episode, logger);
                            logger.log("sp188 early id vid=" + vid + " mal=" + (ids == null ? 0 : ids[0])
                                    + " ms=" + (SystemClock.uptimeMillis() - t0));
                            if (ids == null || ids[0] <= 0) return;
                            if (closed || generation != fetchGeneration) return; // (review 12-06) a stale lookup starts nothing
                            app.tikkamasalla.stremio.oneahead.ThemeLiveStage.sp188Prewarm(
                                    oneAheadStoreDir(ctx), vid, ids[0], ids[1]);
                        } catch (Throwable ignored) {
                            // The stage finds the id later, as before.
                        } finally {
                            endSource();
                        }
                    }
                });
            } catch (Throwable ignored) {
                // The stage finds the id later, as before.
            }
        }

        private void runAniSkip(final int generation, final String imdbId, final String title, final int season,
                                final int episode, final long episodeLength, final long startedAt,
                                final int attempt) {
            final DebugLogger logger = lookupLogger();
            NETWORK.execute(new Runnable() {
                @Override
                public void run() {
                    List<Segment> result;
                    boolean failed;
                    beginSource(ANISKIP_BUDGET_MS);
                    try {
                        result = fetchAniSkip(activity, imdbId, title, season, episode, episodeLength, logger);
                        failed = sourceFailed();
                    } catch (Throwable error) {
                        logger.log("ERROR AniSkip: " + error);
                        result = new ArrayList<Segment>();
                        failed = true;
                    } finally {
                        endSource();
                    }
                    final List<Segment> found = result;
                    final boolean lookupFailed = failed;
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            onAniSkip(generation, found, startedAt, lookupFailed, attempt, new Runnable() {
                                @Override
                                public void run() {
                                    runAniSkip(generation, imdbId, title, season, episode, episodeLength,
                                            startedAt, attempt + 1);
                                }
                            });
                        }
                    });
                }
            });
        }

        /** Runs the failed stages (all when {@code only} is null) of the IntroDB chain on the NETWORK pool. */
        private void runIntroChain(final int generation, final IntroChain chain, final Set<String> only,
                                   final long startedAt, final int attempt) {
            introChain = chain;
            final DebugLogger logger = lookupLogger();
            NETWORK.execute(new Runnable() {
                @Override
                public void run() {
                    Set<String> failed;
                    try {
                        failed = chain.run(only, new IntroSink() {
                            @Override
                            public void partial(final List<Segment> snapshot) {
                                MAIN.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        onIntroPartial(generation, snapshot, startedAt);
                                    }
                                });
                            }
                        }, logger);
                    } catch (Throwable error) {
                        logger.log("ERROR IntroDB: " + error);
                        failed = new java.util.LinkedHashSet<String>();
                        failed.add(IntroChain.CINEMETA);
                    }
                    final Set<String> lookupFailed = failed;
                    final List<Segment> found = chain.result();
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            boolean moreComing = chain.deferSkipDb
                                    && !(only != null && only.contains(IntroChain.SKIPDB));
                            onIntroDb(generation, found, startedAt, lookupFailed, attempt, moreComing, new Runnable() {
                                @Override
                                public void run() {
                                    runIntroChain(generation, chain, lookupFailed, startedAt, attempt + 1);
                                }
                            });
                        }
                    });
                }
            });
        }

        /**
         * Schedules a refetch of a failed source after RETRY_BACKOFF_MS[attempt]. The refetch
         * only starts if the same media is still playing (generation counters) and the
         * session is open; its result is checked again on arrival. False = attempts used up.
         */
        private boolean retryLater(final int generation, int attempt, String what, final Runnable work) {
            if (attempt >= RETRY_BACKOFF_MS.length) {
                log("Lookup retry: giving up on " + what + " after " + attempt + " retries");
                return false;
            }
            final long delay = RETRY_BACKOFF_MS[attempt];
            final int media = mediaGeneration;
            log("Lookup retry " + (attempt + 1) + "/" + RETRY_BACKOFF_MS.length + " for " + what
                    + " in " + (delay / 1000L) + " s");
            MAIN.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (closed || generation != fetchGeneration || media != mediaGeneration) return;
                    work.run();
                }
            }, delay);
            return true;
        }

        private void onAniSkip(int generation, List<Segment> found, long startedAt, boolean failed,
                               int attempt, Runnable retry) {
            if (closed || generation != fetchGeneration) return;
            aniDone = true;
            onlineStartedAt = startedAt;
            // A failed refetch must not wipe a partial result an earlier attempt produced.
            if (!(failed && found.isEmpty() && aniResult != null && !aniResult.isEmpty())) aniResult = found;
            log("AniSkip landed after " + (SystemClock.uptimeMillis() - startedAt) + " ms: "
                    + found.size() + " segment(s)" + (failed ? ", FAILED" : ""));
            PlaybackDiary.ev(activity, "src", "name", "AniSkip", "status", failed ? "fail" : found.isEmpty() ? "nodata" : "ok", "why", failed ? PlaybackDiary.lastError() : null, "ms", SystemClock.uptimeMillis() - startedAt, "try", attempt, "segs", diarySegs(found));
            aniRetryPending = failed && retryLater(generation, attempt, "AniSkip", retry);
            remergeOnline();
        }

        /** An IntroDB-chain stage finished (TheIntroDB, IntroDB.app, SkipDB): apply it now. */
        private void onIntroPartial(int generation, List<Segment> snapshot, long startedAt) {
            if (closed || generation != fetchGeneration) return;
            if (onlineStartedAt == 0) onlineStartedAt = startedAt;
            introResult = snapshot;
            log("IntroDB stage landed after " + (SystemClock.uptimeMillis() - startedAt) + " ms: "
                    + snapshot.size() + " segment(s)");
            PlaybackDiary.ev(activity, "src", "name", "IntroDB-stage", "status", snapshot.isEmpty() ? "nodata" : "ok", "ms", SystemClock.uptimeMillis() - startedAt, "segs", diarySegs(snapshot));
            remergeOnline();
        }

        private void onIntroDb(int generation, List<Segment> found, long startedAt, Set<String> failed,
                               int attempt, boolean moreComing, Runnable retry) {
            if (closed || generation != fetchGeneration) return;
            introDone = !moreComing;
            if (onlineStartedAt == 0) onlineStartedAt = startedAt;
            // A chain that died before assembling hands back an empty stale list: keep the stage snapshots.
            if (!(found.isEmpty() && !failed.isEmpty() && introResult != null && !introResult.isEmpty())) {
                introResult = found;
            }
            log("IntroDB finished after " + (SystemClock.uptimeMillis() - startedAt) + " ms: "
                    + found.size() + " segment(s)" + (failed.isEmpty() ? "" : ", FAILED " + failed));
            PlaybackDiary.ev(activity, "src", "name", "IntroDB", "status", !failed.isEmpty() ? "fail" : found.isEmpty() ? "nodata" : "ok", "why", failed.isEmpty() ? null : failed.toString(), "ms", SystemClock.uptimeMillis() - startedAt, "try", attempt, "segs", diarySegs(found));
            introRetryPending = !failed.isEmpty() && retryLater(generation, attempt, "IntroDB " + failed, retry);
            remergeOnline();
        }

        /** Rebuilds the online list from scratch so priority never depends on arrival order. */
        private void remergeOnline() {
            mergeOnline(aniResult, introResult);
            combine(SystemClock.uptimeMillis());
        }

        /**
         * Keeps AniSkip first and fills every segment TYPE it lacks (OP, recap, credits,
         * preview) from the fallback (TheIntroDB > IntroDB.app > SkipDB). A fallback OP
         * never replaces an AniSkip OP (bar the chapter-aligned rule below).
         */
        private void mergeOnline(List<Segment> primary, List<Segment> fallback) {
            double runtime = runtimeSeconds();
            final List<MkvChapters.Chapter> chapters = chaptersV(testMode()); // the test switch's view of the chapters
            List<Segment> merged = new ArrayList<>();
            if (primary != null) merged.addAll(primary);
            boolean hadPrimary = !merged.isEmpty();
            // Own times beat every online source for their types (named chapters still win in combine()).
            if (fallback != null) {
                for (Segment s : fallback) {
                    if (!OwnTimes.isOwn(s.source)) continue;
                    for (int i = merged.size() - 1; i >= 0; i--) {
                        if (merged.get(i).label.equals(s.label)) merged.remove(i);
                    }
                }
            }
            if (fallback != null) {
                for (Segment s : fallback) {
                    if (s.isPostCredits()) {
                        // Protected scene marker: carried to combine() whatever AniSkip holds.
                        if (!hasSegmentType(merged, s.label)) merged.add(s);
                        continue;
                    }
                    if ("OP".equals(s.label) && chapters != null && !chapters.isEmpty()) {
                        for (int i = 0; i < merged.size(); i++) {
                            Segment p = merged.get(i);
                            if ("OP".equals(p.label)
                                    && nearestBoundary(p.startSeconds, chapters) < 0
                                    && nearestBoundary(s.startSeconds, chapters) >= 0
                                    && nearestBoundary(s.endSeconds, chapters) >= 0) {
                                log("Preferring chapter-aligned IntroDB OP (" + fmt3(s.startSeconds)
                                        + "-" + fmt3(s.endSeconds) + ") over unaligned AniSkip OP ("
                                        + fmt3(p.startSeconds) + "-" + fmt3(p.endSeconds) + ")");
                                merged.remove(i);
                                break;
                            }
                        }
                    }
                    if (!hasUsableSegmentType(merged, s.label, runtime)
                            && !overlapsBlocking(merged, s)) {
                        merged.add(s);
                    }
                }
            }
            // Within the IntroDB chain (TheIntroDB vs IntroDB.app vs SkipDB), prefer a DB OP
            // that aligns on both ends to the file's real MKV chapters over an unaligned wrong-cut DB OP.
            if (chapters != null && !chapters.isEmpty()) {
                IntroChain ch = introChain;
                List<Segment> rawIntro = ch != null ? ch.rawRanges()
                        : (preIntroRaw != null && !preIntroRaw.isEmpty() ? preIntroRaw : null);
                if (rawIntro != null && !rawIntro.isEmpty()) {
                    for (int i = 0; i < merged.size(); i++) {
                        Segment p = merged.get(i);
                        if (!"OP".equals(p.label) || OwnTimes.isOwn(p.source)
                                || !app.tikkamasalla.stremio.oneahead.EdgeMerge.isOnlineDatabase(p.source)) continue;
                        double pcs = nearestBoundary(p.startSeconds, chapters);
                        double pce = nearestBoundary(p.endSeconds, chapters);
                        if (pcs >= 0 && pce >= 0 && Math.abs((pce - pcs) - (p.endSeconds - p.startSeconds)) <= 5.0) continue;
                        for (Segment alt : rawIntro) {
                            if (alt == null || !"OP".equals(alt.label) || alt == p) continue;
                            if (!app.tikkamasalla.stremio.oneahead.EdgeMerge.isOnlineDatabase(alt.source)) continue;
                            double acs = nearestBoundary(alt.startSeconds, chapters);
                            double ace = nearestBoundary(alt.endSeconds, chapters);
                            if (acs >= 0 && ace >= 0 && (ace - acs) >= 10.0 && (ace - acs) <= 300.0
                                    && Math.abs((ace - acs) - (alt.endSeconds - alt.startSeconds)) <= 5.0) {
                                log("Preferring chapter-aligned " + alt.source + " OP (" + fmt3(alt.startSeconds)
                                        + "-" + fmt3(alt.endSeconds) + ") over unaligned " + p.source + " OP ("
                                        + fmt3(p.startSeconds) + "-" + fmt3(p.endSeconds) + ")");
                                merged.set(i, alt);
                                break;
                            }
                        }
                    }
                }
            }
            if (fallback != null) {
                // Inner bounds vs the IntroDB chain (15 s agreement -> overlap only).
                // A segment on chapter boundaries (snap both-ends rule) never narrows.
                DebugLogger innerLog = lookupLogger();
                for (int i = 0; i < merged.size(); i++) {
                    Segment orig = merged.get(i);
                    if (chapters != null && !chapters.isEmpty()) {
                        double cs = nearestBoundary(orig.startSeconds, chapters);
                        double ce = nearestBoundary(orig.endSeconds, chapters);
                        if (cs >= 0 && ce >= 0 && Math.abs((ce - cs)
                                - (orig.endSeconds - orig.startSeconds)) <= 5.0) continue;
                    }
                    // A to-end segment combine() will guard-drop narrows nothing and is narrowed
                    // by nothing: the bounded source stands alone, as with no TheIntroDB answer.
                    if (guardDroppedToEnd(orig, runtime)) continue;
                    Segment cur = orig;
                    for (Segment f : fallback) {
                        if (f == orig || !f.label.equals(orig.label)) continue;
                        if (guardDroppedToEnd(f, runtime)) continue;
                        Segment probe = innerBounds(orig, f, runtime, innerLog);
                        if (probe != null) {
                            double[] folded = InnerBounds.combine(cur.startSeconds, cur.endSeconds,
                                    probe.startSeconds, probe.endSeconds);
                            if (folded != null) {
                                double keptGroup = orig.groupDurationSeconds > 0 ? orig.groupDurationSeconds : probe.groupDurationSeconds;
                                cur = new Segment(folded[0], folded[1], orig.label,
                                        cur == orig ? probe.source : cur.source + "+" + safe(f.source),
                                        false, keptGroup, cur.buttonOnly || probe.buttonOnly, orig.nullStart);
                            }
                        }
                    }
                    if (!cur.buttonOnly && ("OP".equals(orig.label) || orig.isRecap())) {
                        Segment hit = orig.zeroConflictIn(primary);
                        if (hit == null) hit = orig.zeroConflictIn(fallback);
                        if (hit == null) hit = orig.buttonOnlyOverlapIn(fallback);
                        if (hit == null) hit = orig.buttonOnlyOverlapIn(primary);
                        if (hit != null) {
                            cur = cur.buttonOnlyCopy();
                            String key = orig.key() + "|" + hit.key();
                            if (!key.equals(zeroConflictLogKey)) {
                                zeroConflictLogKey = key;
                                log("Zero-start " + orig.label + " button only: [" + orig.source + "] "
                                        + orig.startSeconds + "-" + orig.endSeconds + "s vs [" + hit.source + "] "
                                        + hit.startSeconds + "-" + hit.endSeconds + "s");
                            }
                        }
                    }
                    if (cur != orig) merged.set(i, cur);
                }
            }
            boolean allDone = aniDone && introDone && !aniRetryPending && !introRetryPending;
            if (!merged.isEmpty() || allDone) {
                online = merged;
                onlineSource = hadPrimary ? "AniSkip" : "IntroDB";
            }
        }

        /** Every lookup answered and the duration wait over: the rules that judge by the runtime run only then. */
        private boolean lookupsAnswered() {
            return aniDone && introDone && !durationHoldNow;
        }

        /** Gate for detector-first and edge-merge: a stored detector result already here may merge during the duration hold. */
        private boolean mergeGateAnswered() {
            return mergeAnswered(oneAheadHasResult && !oneAheadSongOnly, aniDone, introDone, durationHoldNow);
        }

        /** When the 8 s duration wait expires without a duration, start any deferred length-dependent lookups once. */
        private void releaseDeferredLookups(boolean holdNow) {
            if (holdNow || fetchedLength != 0 || pendingInfo == null || playerDurationMs() > 0) return;
            if (aniDeferred && !aniDone) {
                aniDeferred = false;
                if (IntroSkipPrefs.isAnimeEnabled(activity)) {
                    log("Duration wait over (no duration): starting deferred AniSkip lookup");
                    runAniSkip(fetchGeneration, pendingInfo.imdbId, pendingInfo.title,
                            pendingInfo.season, pendingInfo.episode, 0L, SystemClock.uptimeMillis(), 0);
                } else {
                    aniDone = true;
                }
            }
            if (skipDeferred && introChain != null) {
                skipDeferred = false;
                introDone = false;
                log("Duration wait over (no duration): starting deferred SkipDB lookup");
                introChain.deferSkipDb = false;
                runIntroChain(fetchGeneration, introChain,
                        Collections.singleton(IntroChain.SKIPDB), SystemClock.uptimeMillis(), 0);
            }
        }

        private long playerDurationMs() {
            try {
                return player != null ? player.durationMs() : -1L;
            } catch (Throwable ignored) {
                return -1L;
            }
        }

        /**
         * SP-145: the head start of the theme stage. While the player prepares (several seconds before the first
         * picture) the episode's first sound is read from the stream itself, so a stored theme song can be matched
         * before the listener has heard anything. The reader decides by itself whether this episode is one the
         * theme stage works on. Fail soft.
         */
        private void startPrelisten(Uri uri) {
            try {
                if (uri == null || !IntroSkipPrefs.isEnabled(activity) || !IntroSkipPrefs.isOneAheadEnabled(activity)) {
                    prelistenPending = false;
                    return;
                }
                String pv = prepVideoId();
                if (!prelistenOffered && pv != null && !pv.isEmpty()) { // SP-347e: a start with no pick (play-next from the player)
                    prelistenOffered = true;
                    // SP-347f: neither a stream pick nor a prepared pick started this file (read before the held copies are offered)
                    boolean picked = app.tikkamasalla.stremio.oneahead.ThemeLivePrelisten.offeredFor(uri.toString()) || NextPrep.watching(pv);
                    int held = NextPrep.offerHeldCopies(pv, uri.toString());
                    if (!picked) {
                        String[] pc = NextPrep.playerContext(player instanceof PortSkipPlayer ? null : resolveFragment());
                        app.tikkamasalla.stremio.oneahead.OneAheadTrigger.onDirectStart(activity, pv, uri.toString(), held > 0,
                                pc != null && pc.length > 4 ? pc[3] : "", pc != null && pc.length > 4 ? pc[4] : "");
                    }
                }
                int r = app.tikkamasalla.stremio.oneahead.ThemeLivePrelisten.start(pv, uri.toString(),
                        oneAheadStoreDir(activity));
                if (r == app.tikkamasalla.stremio.oneahead.ThemeLivePrelisten.STARTED) {
                    prelistenVid = pv;
                    prelistenUrl = uri.toString();
                }
                if (r != app.tikkamasalla.stremio.oneahead.ThemeLivePrelisten.LATER) prelistenPending = false;
            } catch (Throwable ignored) {
                prelistenPending = false; // optional
            }
        }

        private void startChapters(Uri uri) {
            String scheme = uri == null ? "" : safe(uri.getScheme()).toLowerCase(Locale.US);
            if (!scheme.equals("http") && !scheme.equals("https")) {
                chaptersDone = true;
                log("Chapters: non-HTTP stream, skipped");
                return;
            }
            final String url = uri.toString();
            final int generation = mediaGeneration;
            final int seq = ++chapterFetchSeq;
            chaptersStartedAt = SystemClock.uptimeMillis();
            NETWORK.execute(new Runnable() {
                @Override
                public void run() {
                    final List<MkvChapters.Chapter> found = MkvChapters.read(url, new MkvChapters.Log() {
                        @Override
                        public void log(String message) {
                            Session.this.log(message);
                        }
                    });
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            onChaptersResult(generation, seq, found);
                        }
                    });
                }
            });
        }

        /**
         * Main-thread end of a chapter read. A retry can leave two reads in flight: a late failure
         * (null) must never erase chapters a read already delivered, nor mark the newest read done.
         */
        void onChaptersResult(int generation, int seq, List<MkvChapters.Chapter> found) {
            if (closed || generation != mediaGeneration) return;
            if (found == null) {
                if (chapters != null || seq != chapterFetchSeq) {
                    log("Chapters: stale fetch failure ignored");
                    return;
                }
                chaptersDone = true;
                log("Chapters: fetch failed, will retry");
                return;
            }
            if (chapters != null && !chapters.isEmpty() && found.isEmpty()) {
                log("Chapters: stale empty result ignored");
                return;
            }
            chaptersDone = true;
            chapters = found;
            StringBuilder list = new StringBuilder();
            for (MkvChapters.Chapter c : found) {
                list.append("\n  ").append(fmt3(c.start)).append(" - ").append(fmt3(c.end))
                        .append("  \"").append(c.name).append('"');
            }
            log("File chapters (" + (SystemClock.uptimeMillis() - chaptersStartedAt)
                    + " ms): " + found.size() + list);
            PlaybackDiary.ev(activity, "chapters", "n", found.size(), "ms", SystemClock.uptimeMillis() - chaptersStartedAt);
            remergeOnline();
        }

        /**
         * Credits-text start merge (reviewer section B in EdgeMerge): the audio-detector credits
         * range and the text-scan start become one CREDITS START in the merged list. Chapters
         * already won above (they cover types first, so a named chapter keeps outranking
         * everything); the merged range flows through the same sanity/snap/trim/preview checks
         * as any detector range below, and the lowest-source fill skips re-adding it (credits
         * is then a real type). Silent except the agree/disagree rules.
         */
        private void applyCreditsText(List<Segment> merged, double runtime,
                                        boolean chaptersSettled, List<String> logs) {
            try {
                // Text On is enough: the text scan alone (look-ahead off) still merges its credits start.
                if (!IntroSkipPrefs.isCreditsTextEnabled(activity)
                        || !oneAheadHasResult
                        || !app.tikkamasalla.stremio.oneahead.OneAheadShow.lookupsDone(
                                lookupsAnswered(), chaptersSettled)) {
                    return;
                }
                final String testMode = testMode();
                final List<Segment> oneAheadSegs = keptSegs(testMode, this.oneAheadSegs);
                final List<MkvChapters.Chapter> chapters = chaptersV(testMode);
                final double textCreditsStart = TestSources.withholds(testMode, app.tikkamasalla.stremio.oneahead.OneAheadResult.TEXT)
                        ? Double.NaN : this.textCreditsStart;
                boolean hasText = Double.isFinite(textCreditsStart) && textCreditsStart >= 0;
                Segment audio = null;
                for (Segment oa : oneAheadSegs) {
                    if (oa.isCredits() && app.tikkamasalla.stremio.oneahead.EdgeMerge
                            .isDetectorExact(oa.source)
                            && app.tikkamasalla.stremio.oneahead.OneAheadShow.sane(
                                    new app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg(
                                            oa.label, oa.startSeconds, oa.endSeconds),
                                    runtime)) {
                        audio = oa;
                        break;
                    }
                }
                if (audio == null && !hasText) {
                    return; // rule 5: database / chapters path exactly as today
                }
                // What the merged list already holds decides what text may do. A chapter, an own
                // time, a borrowed or theme range, or anything that is not a database range stays
                // as it is and text adds nothing beside it; only a database range may have its
                // start moved (see OneAheadGate.textCredits).
                int dbAt = -1;
                boolean fixed = false;
                for (int i = 0; i < merged.size(); i++) {
                    Segment w = merged.get(i);
                    if (!w.isCredits()) continue;
                    if (app.tikkamasalla.stremio.oneahead.OneAheadGate.textYieldsTo(w.source)) {
                        fixed = true;
                    } else if (dbAt < 0) {
                        dbAt = i;
                    }
                }
                if (!fixed && audio == null && hasText && this.textCreditsAuto && !provisionalThemes.contains("credits")) {
                    for (Segment oa : oneAheadSegs) { // CR-27: a whole ending song, then the names
                        if (!oa.isCredits() || oa.buttonOnly || !app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME.equals(oa.source)) continue;
                        double to = app.tikkamasalla.stremio.oneahead.EdgeMerge.songRunsOn(oa.startSeconds, oa.endSeconds, textCreditsStart,
                                app.tikkamasalla.stremio.oneahead.EdgeMerge.observedEnd(oa.endSeconds, textNamesFrom, textNamesEnd)); // CR-28: never the assumed end
                        if (Double.isNaN(to) || !app.tikkamasalla.stremio.oneahead.OneAheadShow.sane(
                                new app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg("credits", oa.startSeconds, to), runtime)) continue;
                        merged.removeIf(w -> w.isCredits()); // databases only: nothing here is fixed
                        merged.add(new Segment(oa.startSeconds, to, "credits", oa.source, false, 0.0, false));
                        creditsVerifiedTo = to;
                        logs.add("credits joined song=" + fmt3(oa.startSeconds) + "-" + fmt3(oa.endSeconds) + " text=" + fmt3(textCreditsStart) + "-" + fmt3(to) + " vid=" + prepVideoId());
                        return;
                    }
                }
                if (!fixed && audio == null) {
                    for (Segment oa : oneAheadSegs) {
                        if (oa.isCredits() && !app.tikkamasalla.stremio.oneahead.OneAheadResult.TEXT.equals(oa.source)
                                && app.tikkamasalla.stremio.oneahead.OneAheadShow.sane(
                                        new app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg(
                                                oa.label, oa.startSeconds, oa.endSeconds), runtime)) {
                            fixed = true; // borrowed chapters / theme backup
                            break;
                        }
                    }
                }
                if (fixed) {
                    if (hasText) logs.add("Text credits start left out: another credits range stands vid=" + prepVideoId());
                    return;
                }
                if (audio == null) {
                    Segment db = dbAt < 0 ? null : merged.get(dbAt);
                    // A button-only text result never moves a database start (TextMerge); its optional end is kept.
                    app.tikkamasalla.stremio.oneahead.OneAheadGate.TextCredits act =
                            app.tikkamasalla.stremio.oneahead.TextMerge.textCredits(db != null,
                                    db == null ? 0 : db.startSeconds, db == null ? 0 : db.endSeconds,
                                    textCreditsStart, this.textCreditsEnd, this.textCreditsAuto, runtime);
                    if (act.kind == app.tikkamasalla.stremio.oneahead.OneAheadGate.TextCredits.NONE && db != null
                            && !this.textCreditsAuto) {
                        logs.add("Text credits start not applied (button-only result, database range stands) vid=" + prepVideoId());
                    }
                    if (act.kind == app.tikkamasalla.stremio.oneahead.OneAheadGate.TextCredits.MOVE_DB_START) {
                        merged.set(dbAt, new Segment(act.start, db.endSeconds, db.label, db.source + "+text-start",
                                db.toEnd, db.groupDurationSeconds, db.buttonOnly));
                        logs.add("Text moved database credits start " + fmt3(db.startSeconds) + " -> "
                                + fmt3(act.start) + "s (end kept) vid=" + prepVideoId());
                    } else if (act.kind == app.tikkamasalla.stremio.oneahead.OneAheadGate.TextCredits.ADD) {
                        // A post-credit chapter still cuts the range: text never runs into it.
                        Segment add = clipPostCredit(new Segment(act.start, act.end, "credits",
                                app.tikkamasalla.stremio.oneahead.OneAheadResult.TEXT, false, 0.0, !this.textCreditsAuto), chapters);
                        // CR-20: the guard found story after the credits, but the merge dropped that end as too
                        // short and the range still runs over the story: a button, never an automatic skip.
                        boolean endDropped = add != null && !add.buttonOnly && add.endSeconds > this.textCreditsEnd
                                && app.tikkamasalla.stremio.oneahead.TextMerge.endDropped(act.start, this.textCreditsEnd, runtime);
                        if (endDropped) add = add.buttonOnlyCopy();
                        if (add != null) {
                            merged.add(add);
                            logs.add("Text credits " + fmt3(add.startSeconds) + "-" + fmt3(add.endSeconds)
                                    + "s rule=" + textCreditsRule + (this.textCreditsAuto ? "" : " button-only")
                                    + (endDropped ? " button-only end-dropped=" + fmt3(this.textCreditsEnd) : "")
                                    + " vid=" + prepVideoId());
                        }
                    }
                    return;
                }
                app.tikkamasalla.stremio.oneahead.EdgeMerge.CreditsStart m =
                        app.tikkamasalla.stremio.oneahead.EdgeMerge.mergeCreditsStart(
                                audio.startSeconds, audio.endSeconds, true,
                                oneAheadAudioRefs, oneAheadAudioTrough,
                                hasText && this.textCreditsAuto ? textCreditsStart : 0,
                                hasText && this.textCreditsAuto, textCreditsRule, this.textCreditsEnd, textNamesFrom, textNamesEnd, runtime);
                if (m == null) {
                    boolean teOk = Double.isFinite(this.textCreditsEnd) && this.textCreditsEnd > textCreditsStart;
                    if (hasText && this.textCreditsAuto
                            && (textCreditsStart > audio.startSeconds + app.tikkamasalla.stremio.oneahead.EdgeMerge.CREDITS_AGREE_S
                                || (teOk && audio.startSeconds <= this.textCreditsEnd + app.tikkamasalla.stremio.oneahead.EdgeMerge.CREDITS_AGREE_S
                                    && audio.endSeconds > this.textCreditsEnd - 1.0))) {
                        oneAheadSegs.remove(audio);
                        if (dbAt < 0 && teOk && this.textCreditsEnd - textCreditsStart >= 5.0
                                && (!(runtime > 0) || this.textCreditsEnd < runtime - 1.0)) {
                            Segment add = clipPostCredit(new Segment(textCreditsStart, this.textCreditsEnd,
                                    "credits", app.tikkamasalla.stremio.oneahead.OneAheadResult.TEXT, false, 0.0, false), chapters);
                            if (add != null && app.tikkamasalla.stremio.oneahead.OneAheadShow.sane(
                                    new app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg("credits", add.startSeconds, add.endSeconds), runtime)) {
                                merged.add(add);
                            }
                        }
                    }
                    return;
                }
                if (!(hasText && this.textCreditsAuto)) {
                    return; // rule 1: audio unchanged, byte-identical behaviour (a button-only text start does not move it)
                }
                // Text never stretches the detector end to end-of-file, and a merged range that
                // sanity would drop must not cost the database range it replaces. A merged end
                // bounded by the guard's own credits end is kept even past the audio end + 1 s
                // (pre-lap audio with later bounded text): the +1 s guard only stops unguarded
                // text from stretching a bounded audio end to end-of-file.
                // CR-28: names seen up to the file's end bound them too; the guard's end alone does not (it is assumed).
                boolean guardBoundedEnd = Double.isFinite(this.textCreditsEnd)
                        && (!(runtime > 0) || this.textCreditsEnd < runtime - 1.0 || m.end <= textNamesEnd + 1e-6)
                        && m.end <= this.textCreditsEnd + 1e-6;
                if (m.log == null || (!guardBoundedEnd && m.end > audio.endSeconds + 1.0)
                        || !app.tikkamasalla.stremio.oneahead.OneAheadShow.sane(
                                new app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg(
                                        "credits", m.start, m.end), runtime)) {
                    logs.add("Text credits start left out: merged range not usable vid=" + prepVideoId());
                    return;
                }
                for (int i = merged.size() - 1; i >= 0; i--) {
                    Segment w = merged.get(i);
                    if (w.isCredits() && app.tikkamasalla.stremio.oneahead.EdgeMerge.isOnlineDatabase(w.source)) {
                        merged.remove(i);
                    }
                }
                merged.add(new Segment(m.start, m.end, "credits", audio.source, false, 0.0, false));
                if (m.end > audio.endSeconds + 1.0) creditsVerifiedTo = m.end; // CR-3
                if (m.log != null) {
                    logs.add(m.log + " vid=" + prepVideoId());
                }
            } catch (Throwable ignored) {
                // Text is optional: the merged list stays as the detector left it.
            }
        }

        /**
         * Detector-first quorum pool for one merged winner: same-type online-database
         * ranges (AniSkip plus the IntroDB chain's raw per-source answers) as
         * {start, end, family} triples for EdgeMerge.dbQuorum. Never the winner itself:
         * families keep copies of one feed from quoruming with each other. Pure data
         * assembly (no Android); the chain reference is the latest run's.
         */
        private boolean detectorFirstQuorum(Segment w) {
            java.util.List<double[]> ranges = new java.util.ArrayList<double[]>();
            if (aniResult != null) {
                for (Segment r : aniResult) {
                    if (r != null && w.label.equals(r.label)
                            && app.tikkamasalla.stremio.oneahead.EdgeMerge.isOnlineDatabase(r.source)) {
                        ranges.add(new double[]{r.startSeconds, r.endSeconds,
                                InnerBounds.familyOf(r.source)});
                    }
                }
            }
            IntroChain chain = introChain;
            List<Segment> introRawList = chain != null ? chain.rawRanges()
                    : (preIntroRaw != null && !preIntroRaw.isEmpty() ? preIntroRaw : null);
            if (introRawList != null) {
                for (Segment r : introRawList) {
                    if (r != null && w.label.equals(r.label)
                            && app.tikkamasalla.stremio.oneahead.EdgeMerge.isOnlineDatabase(r.source)) {
                        ranges.add(new double[]{r.startSeconds, r.endSeconds,
                                InnerBounds.familyOf(r.source)});
                    }
                }
            }
            return app.tikkamasalla.stremio.oneahead.EdgeMerge.dbQuorum(
                    InnerBounds.familyOf(w.source), w.startSeconds, w.endSeconds, ranges);
        }

        /**
         * A theme-song credits range whose start lies well before the roll the text guard found starts later,
         * at the roll (TextMerge.themeStart): the song may begin over story the viewer counts as story. Never earlier.
         */
        private List<Segment> textShiftedThemes(List<Segment> in, List<String> logs) {
            List<Segment> out = new ArrayList<>(in.size());
            for (Segment oa : in) out.add(textShiftedTheme(oa, logs));
            return out;
        }

        private Segment textShiftedTheme(Segment oa, List<String> logs) {
            try {
                if (!oa.isCredits() || !app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME.equals(oa.source)
                        || TestSources.withholds(testMode(), app.tikkamasalla.stremio.oneahead.OneAheadResult.TEXT)) return oa;
                double to = app.tikkamasalla.stremio.oneahead.TextMerge.themeStart(oa.startSeconds, oa.endSeconds,
                        textCreditsStart, textCreditsRoll, textCreditsAuto);
                if (!(to > oa.startSeconds)) return oa;
                logs.add("Theme credits start moved " + fmt3(oa.startSeconds) + " -> " + fmt3(to) + "s (text roll) vid=" + prepVideoId());
                return new Segment(to, oa.endSeconds, oa.label, oa.source, oa.toEnd, oa.groupDurationSeconds, oa.buttonOnly, oa.nullStart);
            } catch (Throwable ignored) {
                return oa;
            }
        }

        /** The "Test: skip sources" mode; All when unset or unreadable. */
        private String testMode() {
            try {
                return IntroSkipPrefs.testSources(activity);
            } catch (Throwable ignored) {
                return TestSources.ALL;
            }
        }

        /** The file's chapters as the test mode allows them (null: ignored, as for a file without any). */
        private List<MkvChapters.Chapter> chaptersV(String mode) {
            return TestSources.withholdsKind(mode, TestSources.CHAPTER) ? null : chapters;
        }

        /** The same list when the mode is All; otherwise a copy without the withheld sources. Null stays null. */
        private static List<Segment> keptSegs(String mode, List<Segment> in) {
            if (in == null || TestSources.ALL.equals(mode)) return in;
            List<Segment> out = new ArrayList<>();
            for (Segment s : in) if (!TestSources.withholds(mode, s.source)) out.add(s);
            return out;
        }

        private String testSourcesLogged = "";

        /** One line per playback item (again only when a later arrival changes the counts). */
        private void logTestSources(String mode, List<Segment> namedKept, List<Segment> onlineKept,
                                    List<Segment> deviceKept, double runtime) {
            try {
                int withheld = 0;
                int kept = namedKept.size() + (onlineKept == null ? 0 : onlineKept.size()) + deviceKept.size();
                if (TestSources.withholdsKind(mode, TestSources.CHAPTER)) {
                    withheld += chapterSegments(chapters, false, runtime, new DebugLogger() {
                        @Override
                        public void log(String message) {
                        }
                    }, online).size();
                }
                if (online != null && onlineKept != null) withheld += online.size() - onlineKept.size();
                withheld += oneAheadSegs.size() - deviceKept.size();
                boolean listener = TestSources.withholds(mode, app.tikkamasalla.stremio.oneahead.ListenerSource.SOURCE);
                boolean text = TestSources.withholds(mode, app.tikkamasalla.stremio.oneahead.OneAheadResult.TEXT);
                if (listenerOffer() != null) {
                    if (listener) withheld++; else kept++;
                }
                if (Double.isFinite(textCreditsStart) && textCreditsStart >= 0) {
                    if (text) withheld++; else kept++;
                }
                if (Double.isFinite(textPreviewStart) && textPreviewStart >= 0) {
                    if (text) withheld++; else kept++;
                }
                String key = mediaGeneration + "|" + mode + "|" + withheld + "|" + kept;
                if (key.equals(testSourcesLogged)) return;
                testSourcesLogged = key;
                log("test-sources mode=" + mode + " withheld=" + withheld + " kept=" + kept);
            } catch (Throwable ignored) {
                // Diagnostics only.
            }
        }

        /**
         * Final intro/recap/credits/preview windows: a chapter NAMED opening/intro/recap/credits
         * is exact and wins; otherwise AniSkip/IntroDB is snapped onto chapter boundaries
         * within 15 s; otherwise the online timing is used as is. Online timings wait up to
         * 6 s for the chapters. Credits jump to the end of the credits segment so
         * after-credits scenes still play.
         */
        private void combine(long now) {
            // "Test: skip sources": every source below reads its mode-filtered view (the same list
            // when the mode is All), so the merge rules see exactly what the allowed sources found.
            final String testMode = testMode();
            final List<MkvChapters.Chapter> chapters = chaptersV(testMode);
            final List<Segment> onlineKept = keptSegs(testMode, this.online);
            // Lookups started before the duration: only a duration-free intro is offered until it arrives (or 8 s pass).
            final boolean holdNow = durationHold(earlyLookups && fetchedLength == 0, playerDurationMs(), now, readySince);
            durationHoldNow = holdNow;
            if (durationHoldWas && !holdNow) {
                log("Duration wait over (" + (playerDurationMs() > 0 ? "duration known" : "8 s cap, as before")
                        + "): the runtime rules apply");
            }
            durationHoldWas = holdNow;
            releaseDeferredLookups(holdNow);
            // The request that carries the length is out: the AniSkip answer to the one without it (any cut) must not act meanwhile.
            // An answer fetched without the file length stays held until the length-carrying refresh has started.
            final boolean aniWait = aniHeld(earlyLookups, holdNow, aniDone, fetchedLength, playerDurationMs());
            final List<Segment> online = holdNow ? durationFreeSegs(onlineKept) : aniWait ? withoutAniSkip(onlineKept) : onlineKept;
            final List<Segment> oneAheadSegs = keptSegs(testMode, this.oneAheadSegs);
            boolean waitChapters = chaptersRequested && !chaptersDone && now - chaptersStartedAt < 6000L;
            final List<String> pendingLogs = new ArrayList<>();
            DebugLogger combineLogger = new DebugLogger() {
                @Override
                public void log(String message) {
                    pendingLogs.add(message);
                }
            };
            double runtime = runtimeSeconds();
            // The IntroDB.app post_credits scene travels inside online as a marker: take it out
            // before anything can treat it as a segment type (it is never skippable), and keep
            // it for clipping below and for the Next pill. Re-checked on every combine, so a
            // marker that fails sanity once the runtime is known stops protecting anything.
            Segment post = null;
            if (online != null) {
                for (Segment o : online) {
                    if (o.isPostCredits() && sanePostCredits(o, runtime)) {
                        post = o;
                        break;
                    }
                }
            }
            if (post != appPostCredits) {
                appPostCredits = post;
                if (post != null) {
                    log("IntroDB.app post_credits " + fmt3(post.startSeconds) + "-"
                            + fmt3(post.endSeconds) + "s: protected, never skippable");
                }
            }
            List<Segment> named = chapterSegments(chapters, false, runtime, combineLogger, online);
            if (this.online != null && !waitChapters) logTestSources(testMode, named, onlineKept, oneAheadSegs, runtime);
            boolean strongIntro = false;
            for (Segment segment : named) {
                if (!segment.isRecap() && !segment.isCredits() && !segment.isPreview()
                        && isSaneForCoverage(segment, runtime)) {
                    strongIntro = true;
                }
            }
            if (!strongIntro && online != null && !waitChapters) {
                // A weak "Intro" chapter only counts if an online source agrees within 15 s
                // (never when online is empty, as fansubs often name the 0:00 cold open "Intro").
                for (Segment weak : chapterSegments(chapters, true, runtime, combineLogger, online)) {
                    boolean confirmed = false;
                    for (Segment o : online) {
                        if ("OP".equals(o.label)
                                && Math.abs(o.startSeconds - weak.startSeconds) <= 15.0
                                && Math.abs(o.endSeconds - weak.endSeconds) <= 15.0) {
                            confirmed = true;
                            break;
                        }
                    }
                    if (confirmed) {
                        named.add(weak);
                    } else {
                        pendingLogs.add("Weak chapter ignored (no online match within 15s): "
                                + fmt3(weak.startSeconds) + "-" + fmt3(weak.endSeconds));
                    }
                }
            }
            // A verified stored result for this very file may fill before the real lookups answer.
            final boolean lookupsDoneNow = app.tikkamasalla.stremio.oneahead.OneAheadShow.lookupsDone(lookupsAnswered(), !waitChapters);
            boolean earlyAny = false;
            if (!lookupsDoneNow && (IntroSkipPrefs.isOneAheadEnabled(activity) || IntroSkipPrefs.isBorrowEnabled(activity))) {
                for (Segment oa : oneAheadSegs) earlyAny |= oneAheadMayFill(false, oneAheadHasResult, oa.label, testMode);
            }
            final boolean earlyStored = earlyAny;
            if (named.isEmpty() && (online == null || waitChapters) && !earlyStored) {
                flushCombineLogs(pendingLogs, "wait|" + waitChapters + "|c"
                        + (chapters == null ? -1 : chapters.size()));
                return;
            }
            boolean namedIntro = false;
            boolean namedRecap = false;
            boolean namedCredits = false;
            boolean namedPreview = false;
            for (Segment segment : named) {
                if (!isSaneForCoverage(segment, runtime)) continue;
                if (segment.isRecap()) namedRecap = true;
                else if (segment.isCredits()) namedCredits = true;
                else if (segment.isPreview()) namedPreview = true;
                else namedIntro = true;
            }
            List<Segment> merged = new ArrayList<>(named);
            if (online != null && !waitChapters) {
                for (Segment onlineSegment : online) {
                    if (onlineSegment.isPostCredits()) continue; // extracted above, never a segment
                    boolean covered;
                    if (onlineSegment.isRecap()) covered = namedRecap;
                    else if (onlineSegment.isCredits()) covered = namedCredits;
                    else if (onlineSegment.isPreview()) covered = namedPreview;
                    else covered = namedIntro;
                    if (covered) continue; // a named chapter already covers this type
                    Segment resolved = resolveToEnd(onlineSegment, runtime, combineLogger);
                    if (resolved == null) continue; // held until the runtime is known, or guard-dropped
                    Segment segment = clipPostCredit(resolved, chapters);
                    if (segment == null && chapters != null) {
                        Segment cur = resolved;
                        for (boolean moved = true; moved && cur != null; ) {
                            moved = false;
                            for (MkvChapters.Chapter c : chapters) {
                                if (c == null || c.name == null || !POST_CREDIT_NAME.matcher(c.name).find()) continue;
                                double sceneEnd = c.end > c.start ? c.end : Double.MAX_VALUE;
                                Segment resumed = resumePastScene(cur, c.start, sceneEnd);
                                if (resumed != null) {
                                    cur = resumed;
                                    moved = true;
                                    break;
                                }
                            }
                        }
                        if (cur != resolved) segment = clipPostCredit(cur, chapters);
                    }
                    if (segment == null) continue;
                    {
                        Segment next = clipAtPostCredits(segment, post, runtime);
                        if (next == null && post != null && sanePostCredits(post, runtime)) {
                            next = resumePastScene(segment, post.startSeconds, post.endSeconds);
                        }
                        segment = next;
                    }
                    if (segment == null) continue;
                    if (segment.isCredits()) {
                        // Credits (a resolved to-end one, or the bounded window inner-bounds made
                        // of it, which is no longer toEnd) span any preview inside them (named
                        // chapter or online, e.g. an AniSkip preview merged ahead of it): end
                        // them where that preview starts instead of losing them to overlaps().
                        double cutAt = -1;
                        for (Segment n : named) {
                            if (n.isPreview() && n.startSeconds > segment.startSeconds
                                    && n.startSeconds < segment.endSeconds) {
                                cutAt = n.startSeconds;
                                break;
                            }
                        }
                        if (cutAt < 0) {
                            for (Segment o : online) {
                                if (o.isPreview() && o.startSeconds > segment.startSeconds
                                        && o.startSeconds < segment.endSeconds) {
                                    cutAt = o.startSeconds;
                                    break;
                                }
                            }
                        }
                        if (cutAt > 0 && cutAt - segment.startSeconds >= 10.0) {
                            pendingLogs.add((onlineSegment.toEnd ? "To-end credits" : "Credits")
                                    + " cut at preview " + fmt3(cutAt) + "s");
                            segment = new Segment(segment.startSeconds, cutAt,
                                    segment.label, segment.source,
                                    false, segment.groupDurationSeconds, segment.buttonOnly, segment.nullStart);
                        }
                    }
                    merged.add(segment);
                }
            }
            // Database sanity on container facts only (before detector-first /
            // edge-merge and before snapping): a nonsensical online-database range
            // is dropped as if the database had no entry, so a later source or the
            // detector fill can supply that type. Chapters, own times, detector
            // results and the theme backup are never online databases.
            for (int i = merged.size() - 1; i >= 0; i--) {
                Segment w = merged.get(i);
                String sanity = InnerBounds.dbSanityDrop(w.source, w.label,
                        w.startSeconds, w.endSeconds, runtime);
                if (sanity != null) {
                    pendingLogs.add("db-sanity drop src=" + w.source + " type=" + w.label
                            + " rule=" + sanity + " range=" + fmt3(w.startSeconds) + "-"
                            + fmt3(w.endSeconds) + " dur=" + fmt(runtime) + "s");
                    if ("credits-early".equals(sanity)) noteOutroGuard(w, runtime);
                    merged.remove(i);
                }
            }
            // Detector-first (intro/credits only, while Fingerprint Lookahead is on): when a
            // detector result for this file was loaded, a same-type detector range that
            // overlaps the database range by at least half of the shorter one wins (the
            // agreeing case); below that the two disagree and evidence available at merge
            // time decides, in order: two database families agreeing with the range keep
            // it (db-quorum), 3+ detector references with a silence edge keep the
            // detector range (strong-detector), else the database range stands (default).
            // Chapters, own times, recap/preview, button-only handling and the theme
            // backup are untouched (theme needs an exact detector match). Otherwise the
            // edge-merge below runs as before.
            boolean detectorFirstReady = oneAheadHasResult && IntroSkipPrefs.isOneAheadEnabled(activity)
                    && app.tikkamasalla.stremio.oneahead.OneAheadShow.lookupsDone(mergeGateAnswered(), !waitChapters);
            final java.util.Set<Segment> edgeMerged = java.util.Collections.newSetFromMap(
                    new java.util.IdentityHashMap<Segment, Boolean>());
            if (detectorFirstReady && !oneAheadSongOnly) {
                for (int i = merged.size() - 1; i >= 0; i--) {
                    Segment w = merged.get(i);
                    if (!app.tikkamasalla.stremio.oneahead.EdgeMerge.isOnlineDatabase(w.source)) continue;
                    String wk = app.tikkamasalla.stremio.oneahead.EdgeMerge.kind(w.label);
                    if (!"intro".equals(wk) && !"credits".equals(wk)) continue;
                    Segment best = null;
                    double bestOverlap = 0;
                    for (Segment oa : oneAheadSegs) {
                        if (!app.tikkamasalla.stremio.oneahead.EdgeMerge.isDetectorExact(oa.source)) continue;
                        if (!wk.equals(app.tikkamasalla.stremio.oneahead.EdgeMerge.kind(oa.label))) continue;
                        if (!app.tikkamasalla.stremio.oneahead.OneAheadShow.sane(
                                new app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg(
                                        oa.label, oa.startSeconds, oa.endSeconds), runtime)) continue;
                        double overlap = Math.min(w.endSeconds, oa.endSeconds)
                                - Math.max(w.startSeconds, oa.startSeconds);
                        if (best == null || overlap > bestOverlap) {
                            best = oa;
                            bestOverlap = overlap;
                        }
                    }
                    String detLabel = best == null ? null : best.label;
                    String detSource = best == null ? null : best.source;
                    double detStart = best == null ? 0 : best.startSeconds;
                    double detEnd = best == null ? 0 : best.endSeconds;
                    // Stored detector evidence for this range (refs, silence edge); 0/false
                    // when the result predates it. The end-silence flag is not persisted
                    // (hand-off and stored result carry the start edge only).
                    app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg raw = best == null ? null
                            : oneAheadSegByKey.get(best.label + "|" + best.startSeconds
                            + "|" + best.endSeconds);
                    int detRefs = raw == null ? 0 : raw.refCount;
                    boolean detTrough = raw != null && raw.startTrough;
                    boolean detProvisional = raw != null && raw.provisional;
                    String word = app.tikkamasalla.stremio.oneahead.EdgeMerge.detectorFirst(
                            w.label, w.source, w.startSeconds, w.endSeconds,
                            detLabel, detSource, detStart, detEnd, true,
                            detectorFirstQuorum(w), detRefs, detTrough, detProvisional);
                    if (word == null) continue;
                    if (best != null && app.tikkamasalla.stremio.oneahead.EdgeMerge.keepsDetector(word)
                            && !mergeMayMove(aniDone, introDone, w.endSeconds, best.endSeconds)) {
                        pendingLogs.add("merge-wait " + w.label + " [" + w.source + "] lookups pending, detector end later");
                        continue;
                    }
                    if (app.tikkamasalla.stremio.oneahead.EdgeMerge.keepsDetector(word) && best != null) {
                        pendingLogs.add(word + " " + w.label + " [" + w.source + "] "
                                + fmt3(w.startSeconds) + "-" + fmt3(w.endSeconds) + "s vs ["
                                + best.source + "] " + fmt3(best.startSeconds) + "-"
                                + fmt3(best.endSeconds) + "s");
                        merged.set(i, new Segment(best.startSeconds, best.endSeconds, w.label,
                                w.source + "+detector-first", w.toEnd, w.groupDurationSeconds, w.buttonOnly));
                    } else if (app.tikkamasalla.stremio.oneahead.EdgeMerge.DETECTOR_FIRST_KEEP.equals(word)) {
                        pendingLogs.add(word + " " + w.label + " [" + w.source + "] "
                                + fmt3(w.startSeconds) + "-" + fmt3(w.endSeconds) + "s (detector empty)");
                        if ("intro".equals(wk)) {
                            Segment themeBest = null;
                            double themeBestOverlap = 0;
                            for (Segment oa : oneAheadSegs) {
                                if (!app.tikkamasalla.stremio.oneahead.EdgeMerge.isDetector(oa.source)) continue;
                                if (!"intro".equals(app.tikkamasalla.stremio.oneahead.EdgeMerge.kind(oa.label))) continue;
                                if (!app.tikkamasalla.stremio.oneahead.OneAheadShow.sane(
                                        new app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg(
                                                oa.label, oa.startSeconds, oa.endSeconds), runtime)) continue;
                                double overlap = Math.min(w.endSeconds, oa.endSeconds)
                                        - Math.max(w.startSeconds, oa.startSeconds);
                                if (themeBest == null || overlap > themeBestOverlap) {
                                    themeBest = oa;
                                    themeBestOverlap = overlap;
                                }
                            }
                            if (themeBest != null) {
                                app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg tr =
                                        oneAheadSegByKey.get(themeBest.label + "|" + themeBest.startSeconds
                                                + "|" + themeBest.endSeconds);
                                boolean trProv = tr != null && tr.provisional;
                                if (app.tikkamasalla.stremio.oneahead.EdgeMerge.demotesContradictedDbIntro(
                                        w.label, w.source, w.startSeconds, w.endSeconds,
                                        themeBest.label, themeBest.source, themeBest.startSeconds,
                                        themeBest.endSeconds, trProv, runtime)) {
                                    merged.set(i, w.buttonOnlyCopy());
                                    pendingLogs.add(app.tikkamasalla.stremio.oneahead.EdgeMerge.DB_CONTRADICT_BUTTON
                                            + " " + w.label + " [" + w.source + "] "
                                            + fmt3(w.startSeconds) + "-" + fmt3(w.endSeconds) + "s vs ["
                                            + themeBest.source + "] " + fmt3(themeBest.startSeconds) + "-"
                                            + fmt3(themeBest.endSeconds) + "s");
                                }
                            }
                        }
                    } else if (best != null) {
                        pendingLogs.add(word + " " + w.label + " [" + w.source + "] "
                                + fmt3(w.startSeconds) + "-" + fmt3(w.endSeconds) + "s vs ["
                                + best.source + "] " + fmt3(best.startSeconds) + "-"
                                + fmt3(best.endSeconds) + "s");
                        boolean detProv = raw != null && raw.provisional;
                        if (app.tikkamasalla.stremio.oneahead.EdgeMerge.demotesContradictedDbIntro(
                                w.label, w.source, w.startSeconds, w.endSeconds,
                                best.label, best.source, best.startSeconds, best.endSeconds,
                                detProv, runtime)) {
                            merged.set(i, w.buttonOnlyCopy());
                            pendingLogs.add(app.tikkamasalla.stremio.oneahead.EdgeMerge.DB_CONTRADICT_BUTTON
                                    + " " + w.label + " [" + w.source + "] "
                                    + fmt3(w.startSeconds) + "-" + fmt3(w.endSeconds) + "s vs ["
                                    + best.source + "] " + fmt3(best.startSeconds) + "-"
                                    + fmt3(best.endSeconds) + "s");
                        }
                    }
                }
            } else {
            // Edge-merge: an online-database winner takes the on-TV detector edges when a
            // detector range of the same type overlaps it by at least half of the shorter
            // range. Chapters and own-times winners never qualify (not online databases), so
            // they are untouched. Every check below still runs on the final range.
            boolean edgeMergeReady = !oneAheadSegs.isEmpty() && app.tikkamasalla.stremio.oneahead.OneAheadShow.lookupsDone(mergeGateAnswered(), !waitChapters)
                    && (IntroSkipPrefs.isOneAheadEnabled(activity) || IntroSkipPrefs.isBorrowEnabled(activity));
            if (edgeMergeReady) {
                for (int i = 0; i < merged.size(); i++) {
                    Segment w = merged.get(i);
                    if (!app.tikkamasalla.stremio.oneahead.EdgeMerge.isOnlineDatabase(w.source)) continue;
                    Segment best = null;
                    double bestOverlap = 0;
                    for (Segment oa : oneAheadSegs) {
                        if (!oa.label.equals(w.label)
                                || !app.tikkamasalla.stremio.oneahead.EdgeMerge.isDetector(oa.source)) continue;
                        if (!app.tikkamasalla.stremio.oneahead.OneAheadShow.sane(
                                new app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg(
                                        oa.label, oa.startSeconds, oa.endSeconds), runtime)) continue;
                        double overlap = Math.min(w.endSeconds, oa.endSeconds)
                                - Math.max(w.startSeconds, oa.startSeconds);
                        if (best == null || overlap > bestOverlap) {
                            best = oa;
                            bestOverlap = overlap;
                        }
                    }
                    if (best == null) continue; // no detector range of this type: unchanged
                    String word = app.tikkamasalla.stremio.oneahead.EdgeMerge.decide(
                            w.label, w.source, w.startSeconds, w.endSeconds,
                            best.label, best.source, best.startSeconds, best.endSeconds);
                    if (word == null) continue;
                    if (app.tikkamasalla.stremio.oneahead.EdgeMerge.MERGED.equals(word)
                            && !mergeMayMove(aniDone, introDone, w.endSeconds, best.endSeconds)) {
                        pendingLogs.add("merge-wait " + w.label + " [" + w.source + "] lookups pending, detector end later");
                        continue;
                    }
                    pendingLogs.add(word + " " + w.label + " [" + w.source + "] "
                            + fmt3(w.startSeconds) + "-" + fmt3(w.endSeconds) + "s vs ["
                            + best.source + "] " + fmt3(best.startSeconds) + "-"
                            + fmt3(best.endSeconds) + "s");
                    if (app.tikkamasalla.stremio.oneahead.EdgeMerge.MERGED.equals(word)) {
                        Segment em = new Segment(best.startSeconds, best.endSeconds, w.label, w.source,
                                w.toEnd, w.groupDurationSeconds, w.buttonOnly);
                        edgeMerged.add(em);
                        merged.set(i, em);
                    } else if (app.tikkamasalla.stremio.oneahead.EdgeMerge.CONFLICT.equals(word)) {
                        app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg raw =
                                oneAheadSegByKey.get(best.label + "|" + best.startSeconds + "|" + best.endSeconds);
                        boolean detProv = raw != null && raw.provisional;
                        if (app.tikkamasalla.stremio.oneahead.EdgeMerge.demotesContradictedDbIntro(
                                w.label, w.source, w.startSeconds, w.endSeconds,
                                best.label, best.source, best.startSeconds, best.endSeconds,
                                detProv, runtime)) {
                            merged.set(i, w.buttonOnlyCopy());
                            pendingLogs.add(app.tikkamasalla.stremio.oneahead.EdgeMerge.DB_CONTRADICT_BUTTON
                                    + " " + w.label + " [" + w.source + "] "
                                    + fmt3(w.startSeconds) + "-" + fmt3(w.endSeconds) + "s vs ["
                                    + best.source + "] " + fmt3(best.startSeconds) + "-"
                                    + fmt3(best.endSeconds) + "s");
                        }
                    }
                }
            }
            }
            applyCreditsText(merged, runtime, !waitChapters, pendingLogs);
            // Source-agnostic positional + duration sanity on the merged list before snap().
            if (sysprop("debug.aniskip.testpreview") && !hasSegmentType(merged, "preview")) {
                merged.add(new Segment(15.0, 30.0, "preview", "synthetic-test"));
                pendingLogs.add("Injected synthetic preview 15.000-30.000s (debug.aniskip.testpreview=1)");
            }
            for (Segment s : merged) {
                if (InnerBounds.dropEarlyOnlineCredits(s.isCredits(), s.source, s.startSeconds, runtime)) {
                    noteOutroGuard(s, runtime);
                }
            }
            positionalSanity(merged, runtime, combineLogger);

            List<Segment> out = new ArrayList<>();
            for (Segment segment : merged) {
                // Chapter windows and previews are used as-is: snapping a short
                // end-of-episode preview onto nearby boundaries mangles it.
                // Device-measured edges (detector, text, one-ahead and their merges)
                // are never snapped: measured timestamps beat chapter boundaries.
                Segment candidate = (segment.source.startsWith("chapter ") || segment.isPreview() || OwnTimes.isOwn(segment.source)
                        || isDeviceMeasuredSource(segment.source)
                        || edgeMerged.contains(segment)) ? segment : snap(segment, chapters);
                boolean chapterWindow = candidate.source.startsWith("chapter ");
                // Snapping must not move an end back into the protected scene. A chapter
                // window is cut at the marker only when it starts before the scene and no
                // post-credit chapter already cut it (that chapter boundary wins); a chapter
                // window starting inside the scene is the file's own word and wins.
                if (!chapterWindow || (post != null && post.startSeconds > candidate.startSeconds
                        && !candidate.source.contains("clipped at post-credit chapter"))) {
                    Segment next = clipAtPostCredits(candidate, post, runtime);
                    if (next == null && post != null && sanePostCredits(post, runtime)) {
                        next = resumePastScene(candidate, post.startSeconds, post.endSeconds);
                    }
                    candidate = next;
                    if (candidate == null) continue;
                }
                if (candidate.isPreview()) {
                    trimCreditsBeforePreview(out, candidate, combineLogger);
                }
                if (!overlaps(out, candidate.startSeconds, candidate.endSeconds)) {
                    out.add(candidate);
                }
            }
            addCuePreview(out, pendingLogs);
            addTextPreview(out, pendingLogs);
            // No preview from any source, but the file ends with a short final
            // chapter right where the credits end (generic "Chapter 06" style
            // Blu-ray muxes): that tail IS the post-ED preview. Infer it so
            // generic-chapter files skip previews too. Never guess without the
            // chapter boundary: no boundary, no segment.
            // A text result that cut the credits before EOF (CreditsGuard saw story
            // in the tail) with no preview card suppresses the guess: the tail is story.
            final boolean textWithheld = TestSources.withholds(testMode,
                    app.tikkamasalla.stremio.oneahead.OneAheadResult.TEXT);
            final boolean hasTextResult = !textWithheld && oneAheadHasResult
                    && Double.isFinite(textCreditsStart) && textCreditsStart >= 0;
            final double gateTextEnd = textWithheld ? Double.NaN : textCreditsEnd;
            final double gatePreviewStart = textWithheld ? Double.NaN : textPreviewStart;
            final boolean tailAllowed = allowInferredTailPreview(hasTextResult, gateTextEnd,
                    gatePreviewStart, runtime);
            if (tailAllowed) {
                if (!hasSegmentType(out, "preview") && chapters != null && !chapters.isEmpty() && runtime > 0) {
                Segment creditsSeg = null;
                for (Segment s : out) {
                    if (s.isCredits()) {
                        creditsSeg = s;
                        break;
                    }
                }
                MkvChapters.Chapter lastChap = chapters.get(chapters.size() - 1);
                if (creditsSeg != null && lastChap != null) {
                    double tailStart = creditsSeg.endSeconds;
                    double tailEnd = lastChap.end > lastChap.start ? Math.max(lastChap.end, runtime) : runtime;
                    double tailLen = tailEnd - tailStart;
                    Segment tail = inferredTailPreview(tailStart, tailEnd, "tail-chapter");
                    if (Math.abs(lastChap.start - tailStart) <= 1.5 && tailLen >= 4.0 && tailLen <= 35.0
                            && clipPostCredit(tail, chapters) == tail
                            && clipAtPostCredits(tail, post, runtime) == tail) {
                        out.add(tail);
                        pendingLogs.add("Inferred tail preview chapter " + fmt3(tailStart)
                                + "-" + fmt3(tailEnd) + "s after credits");
                    }
                }
                } else if (!hasSegmentType(out, "preview") && chaptersDone && runtime > 0) {
                // Chapterless file (or chapters failed): no boundary to anchor on,
                // so only a short tail can be a preview. Anything over 16 s might
                // be a post-credits story scene and must never be auto-touched.
                Segment creditsSeg = null;
                for (Segment s : out) {
                    if (s.isCredits()) {
                        creditsSeg = s;
                        break;
                    }
                }
                if (creditsSeg != null) {
                    double tailLen = runtime - creditsSeg.endSeconds;
                    Segment tail = inferredTailPreview(creditsSeg.endSeconds, runtime, "post-ed-tail");
                    if (tailLen >= 4.0 && tailLen <= 16.0 && clipPostCredit(tail, chapters) == tail
                            && clipAtPostCredits(tail, post, runtime) == tail) {
                        out.add(tail);
                        pendingLogs.add("Inferred post-ED tail preview " + fmt3(creditsSeg.endSeconds)
                                + "-" + fmt3(runtime) + "s (no chapters, short tail)");
                    }
                }
                }
            }
            guardLongCredits(out, pendingLogs);
            guardDifferentCut(out, runtime, pendingLogs);
            // Single-database intros act on the audio verdict (confirm / shift / reject); the
            // verifier is fed the ranges as the database stated them (preCond), never the shifted ones.
            final List<Segment> preCond = new ArrayList<>(out);
            // The single-database intros as the merge left them (before the audio verdict acts on them):
            // the listener source needs to tell them from chapter, quorum and detector ranges.
            final List<Segment> singleDb = new ArrayList<>();
            for (Segment s : out) if (condEligible(s)) singleDb.add(s);
            applyDbCond(out, pendingLogs, runtime);
            // Lowest source of all: one-ahead waits for the real lookups, fills only a type no real source has,
            // never merged or narrowed (InnerBounds family 0, kept out of "online"),
            // and a real source answering later replaces it on the next combine.
            if (!oneAheadSegs.isEmpty() && (lookupsDoneNow || earlyStored)
                    && (IntroSkipPrefs.isOneAheadEnabled(activity) || IntroSkipPrefs.isBorrowEnabled(activity))) {
                java.util.Set<String> real = new java.util.HashSet<>();
                for (Segment s : out) real.add(s.label);
                boolean sp78eTestFill = !lookupsDoneNow && sp78eBoxAloneTest(testMode);
                boolean sp78eFilled = false;
                for (Segment oa : textShiftedThemes(oneAheadSegs, pendingLogs)) {
                    if (real.contains(oa.label)) continue;
                    if (!oneAheadMayFill(lookupsDoneNow, oneAheadHasResult, oa.label, testMode)) continue;
                    if (!app.tikkamasalla.stremio.oneahead.OneAheadShow.sane(
                            new app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg(
                                    oa.label, oa.startSeconds, oa.endSeconds), runtime)) continue;
                    if (!overlaps(out, oa.startSeconds, oa.endSeconds)) { out.add(oa); if (sp78eTestFill) sp78eFilled = true; }
                }
                if (sp78eFilled) pendingLogs.add("sp78e fill vid=" + prepVideoId()
                        + " waitedMs=" + (now - attachedAt) + " mode=test");
            }
            // Final post-credits invariant pass (A4): later merges (detector-first,
            // edge-merge, text, lowest-source fill) may have stretched a range back
            // over a protected scene; re-clip every credits/preview and re-guard length.
            enforcePostCreditInvariants(out, chapters, post, runtime, pendingLogs);
            // The look-ahead listener's intro match: below chapters, quorum and the detector result, so it
            // runs last, and only when the real sources have answered.
            applyListenerSource(out, runtime, singleDb,
                    app.tikkamasalla.stremio.oneahead.OneAheadShow.lookupsDone(lookupsAnswered(), !waitChapters),
                    online, oneAheadSegs, named);
            applyListenerCreditsSource(out, runtime, app.tikkamasalla.stremio.oneahead.OneAheadShow.lookupsDone(
                    lookupsAnswered(), !waitChapters), chapters, post, pendingLogs);
            StringBuilder signature = new StringBuilder();
            for (Segment segment : out) signature.append(segment.key()).append(segment.source).append(segment.buttonOnly ? "!" : "").append(';');
            String sig = signature.toString();
            flushCombineLogs(pendingLogs, sig + "|c" + (chapters == null ? -1 : chapters.size())
                    + "|o" + (online == null ? -1 : online.size()) + "|r" + Math.round(runtime));
            if (sig.equals(appliedSignature)) return;
            appliedSignature = sig;
            noteDbRangesForVerify(preCond);
            // The log names what is in out: online segments, else chapters, else the stored result.
            boolean anyOnlineOut = false, anyChapterOut = false, anyStoredOut = false;
            for (Segment s : out) {
                if (oneAheadSegs.contains(s)) anyStoredOut = true;
                else if (s.source != null && s.source.startsWith("chapter ")) anyChapterOut = true;
                else anyOnlineOut = true;
            }
            final String srcName = out.isEmpty() ? (onlineSource == null ? (earlyStored ? "One-ahead stored" : "chapters") : onlineSource)
                    : onlineSource != null && anyOnlineOut ? onlineSource : anyChapterOut ? "chapters" : anyStoredOut ? "One-ahead stored" : "chapters";
            apply(out, srcName,
                    onlineStartedAt == 0 ? (earlyStored ? attachedAt : chaptersStartedAt) : onlineStartedAt);
            if (!subPreviewRequested && (introDone || chaptersDone)) maybeStartSubPreviewScan();
        }

        /** First sight of an intro audio verdict: 1 = before the playhead reached the range, 2 = after. */
        private final java.util.HashMap<String, Integer> condSeen = new java.util.HashMap<>();
        private final java.util.HashSet<String> condLogged = new java.util.HashSet<>();
        /** The decision taken per single-database intro in this item (see CondMemo). */
        private final app.tikkamasalla.stremio.oneahead.CondMemo condMemo =
                new app.tikkamasalla.stremio.oneahead.CondMemo();
        /** The decision taken on the listener's intro match in this item (see ListenerSource.Memo). */
        private final app.tikkamasalla.stremio.oneahead.ListenerSource.Memo listenerMemo =
                new app.tikkamasalla.stremio.oneahead.ListenerSource.Memo();
        private boolean listenerLogged;
        private final app.tikkamasalla.stremio.oneahead.ListenerSource.Memo listenerCreditsMemo = new app.tikkamasalla.stremio.oneahead.ListenerSource.Memo();
        private boolean listenerCreditsLogged;
        /** Wall clock of the last media reset: a listener match noted before it belongs to an earlier playback. */
        private long mediaResetAtMs;

        /** The playing item's link string: the key the listener's stores use for the stream. */
        private String itemStream() {
            try {
                android.net.Uri u = player != null ? player.mediaUri() : null;
                return u != null ? String.valueOf(u) : "";
            } catch (Throwable ignored) {
                return "";
            }
        }

        /** The listener's match for this item and stream, or null (none yet, or noted before the media reset). */
        private double[] listenerOffer() {
            try {
                if (!app.tikkamasalla.stremio.oneahead.DbAudioVerify.anyListener()) return null; // O(1) for every poll without a match
                String vid = prepVideoId();
                if (vid == null || vid.isEmpty()) return null;
                double[] o = app.tikkamasalla.stremio.oneahead.DbAudioVerify.listenerFor(vid, itemStream());
                return o == null || o[5] < mediaResetAtMs ? null : o;
            } catch (Throwable ignored) {
                return null;
            }
        }

        /**
         * The look-ahead listener's intro match as a source (oneahead.ListenerSource holds the rules):
         * a skip, a mark (button only) or nothing, decided once per item. Adds its segment to {@code out};
         * a skip takes out the one unconfirmed database range it stands in for, a mark only
         * demotes that range to a button (button rule: a button never deletes). Never throws.
         */
        private void applyListenerSource(final List<Segment> out, double runtime, List<Segment> singleDb,
                                         boolean lookupsDone, List<Segment> online, List<Segment> oneAheadSegs,
                                         List<Segment> named) {
            try {
                if (TestSources.withholds(testMode(), app.tikkamasalla.stremio.oneahead.ListenerSource.SOURCE)) return;
                double[] raw = listenerOffer();
                if (raw == null) return;
                final String vid = prepVideoId();
                final String stream = itemStream();
                final double[] heard = app.tikkamasalla.stremio.oneahead.DbAudioVerify.listenerHeardFor(vid, stream);
                final boolean heardForThis = heard != null && Math.abs(heard[0] - raw[0]) <= 1e-6;
                final app.tikkamasalla.stremio.oneahead.ListenerSource.Offer offer =
                        new app.tikkamasalla.stremio.oneahead.ListenerSource.Offer(raw[0], raw[1], (int) raw[2],
                                raw[3], raw[4], heardForThis ? heard[1] : Double.NaN,
                                heardForThis ? heard[2] : Double.NaN);
                final app.tikkamasalla.stremio.oneahead.ListenerSource.Ctx ctx =
                        new app.tikkamasalla.stremio.oneahead.ListenerSource.Ctx();
                ctx.runtime = runtime;
                long posMs = player != null ? player.positionMs() : -1L;
                ctx.pos = posMs >= 0 ? posMs / 1000.0 : -1.0;
                ctx.lookupsDone = lookupsDone;
                for (Segment s : out) {
                    if (!"intro".equals(app.tikkamasalla.stremio.oneahead.EdgeMerge.kind(s.label))) continue;
                    int kind = s.source.startsWith("chapter ")
                            ? app.tikkamasalla.stremio.oneahead.ListenerSource.EX_CHAPTER
                            : singleDb.contains(s)
                            ? app.tikkamasalla.stremio.oneahead.ListenerSource.EX_DB_SINGLE
                            : app.tikkamasalla.stremio.oneahead.ListenerSource.EX_OTHER;
                    boolean confirmed = false;
                    if (kind == app.tikkamasalla.stremio.oneahead.ListenerSource.EX_DB_SINGLE) {
                        app.tikkamasalla.stremio.oneahead.DbAudioVerify.Cond c =
                                app.tikkamasalla.stremio.oneahead.DbAudioVerify.condFor(vid, stream, "intro",
                                        s.startSeconds, s.endSeconds);
                        confirmed = c != null && c.state == app.tikkamasalla.stremio.oneahead.DbAudioVerify.Cond.CONFIRMED;
                    }
                    ctx.intros.add(new app.tikkamasalla.stremio.oneahead.ListenerSource.Existing(s.startSeconds,
                            s.endSeconds, s.source, kind, confirmed));
                    ctx.others.add(new double[]{s.startSeconds, s.endSeconds});
                }
                // Other sources' intros for the agreement rule, whether or not they made it into the list.
                for (List<Segment> list : java.util.Arrays.asList(online, oneAheadSegs, named)) {
                    if (list == null) continue;
                    for (Segment s : list) {
                        if (s == null || s.toEnd || !"intro".equals(app.tikkamasalla.stremio.oneahead.EdgeMerge.kind(s.label))) continue;
                        ctx.others.add(new double[]{s.startSeconds, s.endSeconds});
                    }
                }
                // Stored detector intros of the season's other episodes (deposited with the match on
                // the listener's worker thread): their lengths can corroborate a support-1 match and,
                // via the stored TV-edit length, cap an over-long listener end at decision time.
                ctx.neighbours.addAll(app.tikkamasalla.stremio.oneahead.ListenerSource.neighboursFor(vid, stream));
                ctx.storedThemeLenS =
                        app.tikkamasalla.stremio.oneahead.ListenerSource.storedThemeLen(ctx.neighbours);
                final double rt = runtime;
                ctx.env = new app.tikkamasalla.stremio.oneahead.ListenerSource.Env() {
                    @Override public boolean skipped(double st, double en) {
                        return autoSkipped.contains("OP@" + st + "-" + en);
                    }
                    @Override public boolean placeable(double st, double en,
                            app.tikkamasalla.stremio.oneahead.ListenerSource.Existing replaced) {
                        if (!app.tikkamasalla.stremio.oneahead.OneAheadShow.sane(
                                new app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg("OP", st, en), rt)) return false;
                        List<Segment> others = new ArrayList<>(out);
                        if (replaced != null) removeRange(others, replaced.start, replaced.end);
                        return !overlaps(others, st, en);
                    }
                };
                app.tikkamasalla.stremio.oneahead.ListenerSource.Result r =
                        listenerMemo.decide(vid + "|" + stream, offer, ctx);
                if (r.first && !listenerLogged) {
                    listenerLogged = true;
                    log(app.tikkamasalla.stremio.oneahead.ListenerSource.logLine(offer, r));
                    if (r.sp51 != null) log(r.sp51);
                }
                if (r.action != app.tikkamasalla.stremio.oneahead.ListenerSource.SKIP
                        && r.action != app.tikkamasalla.stremio.oneahead.ListenerSource.MARK) return;
                // Button rule: only an auto-skip stands in for (removes) the single-database
                // range it disagrees with. A button-only match demotes that range to a button
                // instead: a late/uncertain button must never delete another source's range
                // (the audio-verdict path above owns removal on evidence).
                if (r.replaces != null) {
                    if (r.action == app.tikkamasalla.stremio.oneahead.ListenerSource.SKIP) {
                        removeRange(out, r.replaces.start, r.replaces.end);
                    } else {
                        demoteRange(out, r.replaces.start, r.replaces.end);
                    }
                }
                if (overlaps(out, r.start, r.end)) return; // a higher source arrived in between: it keeps the place
                out.add(new Segment(r.start, r.end, "OP", app.tikkamasalla.stremio.oneahead.ListenerSource.SOURCE,
                        false, 0.0, r.action == app.tikkamasalla.stremio.oneahead.ListenerSource.MARK));
            } catch (Throwable ignored) {
                // The listener source is optional: the list stays as the merge left it.
            }
        }

        private void removeRange(List<Segment> list, double start, double end) {
            for (int i = list.size() - 1; i >= 0; i--) {
                Segment s = list.get(i);
                if (s.startSeconds == start && s.endSeconds == end
                        && "intro".equals(app.tikkamasalla.stremio.oneahead.EdgeMerge.kind(s.label))) list.remove(i);
            }
        }

        /**
         * The button-rule counterpart of {@link #removeRange}: a button-only match never
         * deletes the single-database range it disagrees with; the range stays as a button
         * (an uncertain button must not suppress another source, and no new auto-skip is
         * created anywhere). Matches the same segments {@code removeRange} would remove.
         */
        private void demoteRange(List<Segment> list, double start, double end) {
            for (int i = list.size() - 1; i >= 0; i--) {
                Segment s = list.get(i);
                if (s.startSeconds == start && s.endSeconds == end
                        && "intro".equals(app.tikkamasalla.stremio.oneahead.EdgeMerge.kind(s.label))) {
                    list.set(i, s.buttonOnlyCopy());
                }
            }
        }

        /** The listener's credits match for this item and stream, or null. */
        private double[] listenerCreditsOffer() {
            try {
                if (!app.tikkamasalla.stremio.oneahead.DbAudioVerify.anyListenerCredits()) return null;
                String vid = prepVideoId();
                if (vid == null || vid.isEmpty()) return null;
                double[] o = app.tikkamasalla.stremio.oneahead.DbAudioVerify.listenerCreditsFor(vid, itemStream());
                return o == null || o[5] < mediaResetAtMs ? null : o;
            } catch (Throwable ignored) { return null; }
        }

        /** Lowest-priority listener credits fallback: runs only when no other credits source matched, with post-credit safety. */
        private void applyListenerCreditsSource(final List<Segment> out, double runtime, boolean lookupsDone,
                                                List<MkvChapters.Chapter> chapters, Segment post, List<String> pendingLogs) {
            try {
                if (TestSources.withholds(testMode(), app.tikkamasalla.stremio.oneahead.ListenerSource.SOURCE)) return;
                double[] raw = listenerCreditsOffer();
                if (raw == null) return;
                final String vid = prepVideoId(), stream = itemStream();
                final app.tikkamasalla.stremio.oneahead.ListenerSource.Offer offer = new app.tikkamasalla.stremio.oneahead.ListenerSource.Offer(raw[0], raw[1], (int) raw[2], raw[3], raw[4]);
                final app.tikkamasalla.stremio.oneahead.ListenerSource.Ctx ctx = new app.tikkamasalla.stremio.oneahead.ListenerSource.Ctx();
                ctx.runtime = runtime; long posMs = player != null ? player.positionMs() : -1L; ctx.pos = posMs >= 0 ? posMs / 1000.0 : -1.0; ctx.lookupsDone = lookupsDone;
                Segment short0 = null; // CR-3: detector credits the listener's match runs on past do not cover it
                for (Segment s : out) if (s.isCredits() && !s.buttonOnly && app.tikkamasalla.stremio.oneahead.EdgeMerge.isDetectorExact(s.source)
                        && app.tikkamasalla.stremio.oneahead.ListenerSource.extendsCredits(s.startSeconds, s.endSeconds, offer)) short0 = s;
                final Segment held = short0;
                final List<Segment> others = new ArrayList<>(out);
                others.remove(held);
                for (Segment s : others) if (s.isCredits()) ctx.intros.add(new app.tikkamasalla.stremio.oneahead.ListenerSource.Existing(
                        s.startSeconds, s.endSeconds, s.source, s.source != null && s.source.startsWith("chapter ")
                                ? app.tikkamasalla.stremio.oneahead.ListenerSource.EX_CHAPTER : app.tikkamasalla.stremio.oneahead.ListenerSource.EX_OTHER, false));
                final double rt = runtime;
                ctx.env = new app.tikkamasalla.stremio.oneahead.ListenerSource.Env() {
                    @Override public boolean skipped(double st, double en) { return autoSkipped.contains("credits@" + st + "-" + en); }
                    @Override public boolean placeable(double st, double en, app.tikkamasalla.stremio.oneahead.ListenerSource.Existing r) {
                        return app.tikkamasalla.stremio.oneahead.OneAheadShow.sane(new app.tikkamasalla.stremio.oneahead.OneAheadShow.Seg("credits", st, en), rt) && !overlaps(others, st, en);
                    }
                };
                app.tikkamasalla.stremio.oneahead.ListenerSource.Result r = listenerCreditsMemo.decideCredits(vid + "|" + stream, offer, ctx);
                if (r.first && !listenerCreditsLogged) { listenerCreditsLogged = true; log(app.tikkamasalla.stremio.oneahead.ListenerSource.logLineCredits(offer, r)); }
                if (r.action != app.tikkamasalla.stremio.oneahead.ListenerSource.SKIP && r.action != app.tikkamasalla.stremio.oneahead.ListenerSource.MARK) return;
                double end = r.end;
                if (!TestSources.withholds(testMode(), app.tikkamasalla.stremio.oneahead.OneAheadResult.TEXT)) {
                    if (Double.isFinite(textCreditsEnd) && textCreditsEnd < runtime - 1.0) { if (textCreditsEnd - r.start < 5.0) return; end = Math.min(end, textCreditsEnd); }
                    if (Double.isFinite(textPreviewStart)) { if (textPreviewStart - r.start < 5.0) return; end = Math.min(end, textPreviewStart); }
                }
                List<Segment> one = new ArrayList<>(1);
                if (held != null && r.action != app.tikkamasalla.stremio.oneahead.ListenerSource.SKIP) return;
                one.add(new Segment(held == null ? r.start : Math.min(held.startSeconds, r.start), end, "credits", app.tikkamasalla.stremio.oneahead.ListenerSource.SOURCE, false, 0.0, r.action == app.tikkamasalla.stremio.oneahead.ListenerSource.MARK));
                enforcePostCreditInvariants(one, chapters, post, runtime, pendingLogs);
                if (one.isEmpty() || overlaps(others, one.get(0).startSeconds, one.get(0).endSeconds)) return;
                if (held != null) {
                    if (!(one.get(0).endSeconds > held.endSeconds + 1.0)) return;
                    out.remove(held);
                    creditsVerifiedTo = one.get(0).endSeconds;
                    pendingLogs.add("cr3 credits " + fmt3(held.startSeconds) + "-" + fmt3(held.endSeconds) + " [" + held.source + "] run on to the listener's end "
                            + fmt3(one.get(0).endSeconds) + " vid=" + vid);
                }
                out.add(one.get(0));
            } catch (Throwable ignored) { }
        }

        /**
         * True for an intro range backed by one online database only: no other family agrees,
         * no merge touched it (an unchanged raw database entry stands behind it), and neither a
         * chapter nor the detector backs it. Those, and only those, act on the audio verdict.
         */
        private boolean condEligible(Segment s) {
            try {
                final List<Segment> online = keptSegs(testMode(), this.online);
                if (s == null || s.toEnd || online == null) return false;
                boolean raw = false;
                for (Segment o : online) {
                    if (o != null && o.label.equals(s.label) && o.source.equals(s.source)
                            && o.startSeconds == s.startSeconds && o.endSeconds == s.endSeconds) {
                        raw = true;
                        break;
                    }
                }
                return app.tikkamasalla.stremio.oneahead.EdgeMerge.singleDbIntro(s.label, s.source,
                        detectorFirstQuorum(s), raw);
            } catch (Throwable bad) {
                return false;
            }
        }

        /**
         * Applies the audio verdict to single-database intros (EdgeMerge.dbConditional): the
         * stated range stays when the audio confirms it or has not decided yet, moves to the
         * unambiguous shifted place the audio found, or is dropped (no skip, no mark) when the
         * audio rejects it. A verdict first seen after the playhead passed the range start is
         * ignored. Failures leave the list as it was. Never throws.
         */
        private void applyDbCond(List<Segment> out, List<String> logs, double runtime) {
            try {
                String vid = prepVideoId();
                if (vid == null || vid.isEmpty()) return;
                double pos = player != null ? player.positionMs() / 1000.0 : -1.0;
                // verdicts and templates belong to the stream the listener heard: the item's link string
                String stream = "";
                try {
                    android.net.Uri u = player != null ? player.mediaUri() : null;
                    if (u != null) stream = String.valueOf(u);
                } catch (Throwable ignored) {
                    stream = "";
                }
                for (int i = out.size() - 1; i >= 0; i--) {
                    Segment s = out.get(i);
                    if (!condEligible(s)) continue;
                    app.tikkamasalla.stremio.oneahead.DbAudioVerify.Cond c =
                            app.tikkamasalla.stremio.oneahead.DbAudioVerify.condFor(vid, stream, "intro",
                                    s.startSeconds, s.endSeconds);
                    String key = vid + "|" + fmt3(s.startSeconds) + "|" + fmt3(s.endSeconds);
                    Integer seen = condSeen.get(key);
                    if (c != null && seen == null) {
                        seen = pos >= 0 && pos >= s.startSeconds ? 2 : 1;
                        condSeen.put(key, seen);
                    }
                    double[] tpl = app.tikkamasalla.stremio.oneahead.DbAudioVerify.templateFor(vid, stream);
                    final Segment cur = s;
                    final int at = i;
                    final List<Segment> all = out;
                    final double rt = runtime;
                    app.tikkamasalla.stremio.oneahead.EdgeMerge.CondAction a = condMemo.decide(key, c, tpl,
                            s.startSeconds, s.endSeconds, runtime, seen != null && seen == 2, pos,
                            new app.tikkamasalla.stremio.oneahead.CondMemo.Env() {
                                @Override public boolean placeable(double st, double en) {
                                    List<Segment> others = new ArrayList<>(all);
                                    others.remove(at);
                                    return InnerBounds.dbSanityDrop(cur.source, cur.label, st, en, rt) == null
                                            && !overlaps(others, st, en);
                                }
                                @Override public boolean skipped(double st, double en) {
                                    return autoSkipped.contains(cur.label + "@" + st + "-" + en);
                                }
                            });
                    int action = a.action;
                    String word = a.log;
                    boolean tplLine = word != null && word.startsWith(
                            app.tikkamasalla.stremio.oneahead.EdgeMerge.COND_TEMPLATE_REPLACE);
                    if (action == app.tikkamasalla.stremio.oneahead.EdgeMerge.COND_SHIFT) {
                        out.set(i, new Segment(a.start, a.end, s.label,
                                s.source + (tplLine ? " db-cond template" : " db-cond shifted"), s.toEnd,
                                s.groupDurationSeconds, s.buttonOnly));
                    }
                    if (action == app.tikkamasalla.stremio.oneahead.EdgeMerge.COND_DROP) {
                        out.remove(i);
                    }
                    if (word != null && condLogged.add(key + "|" + word)) {
                        logs.add(tplLine && action == app.tikkamasalla.stremio.oneahead.EdgeMerge.COND_SHIFT
                                ? word : word + " intro [" + s.source + "] " + fmt3(s.startSeconds) + "-"
                                + fmt3(s.endSeconds) + "s" + (c != null ? " (" + c.why + ")" : ""));
                    }
                }
            } catch (Throwable ignored) {
                // The conditional is optional: the list stays as the merge left it.
            }
        }

        /**
         * Log-only Row-46 hook: hand the final online-database intro/credits ranges to
         * DbAudioVerify so the LiveEar audio paths can verify them against the episode's
         * own audio (stored windows + heard audio). Never changes marks: deposit only,
         * failures swallowed. The verify lines land in the log as
         * {@code db-verify <type> ...}.
         */
        private void noteDbRangesForVerify(java.util.List<Segment> segs) {
            try {
                java.util.List<app.tikkamasalla.stremio.oneahead.DbAudioVerify.Range> rs =
                        new java.util.ArrayList<>();
                for (Segment s : segs) {
                    if (s == null) continue;
                    app.tikkamasalla.stremio.oneahead.DbAudioVerify.Range r =
                            IntroSkipBridge.dbVerifyRange(s.label, s.source,
                                    s.startSeconds, s.endSeconds, condEligible(s));
                    if (r != null) rs.add(r);
                }
                if (!rs.isEmpty()) {
                    app.tikkamasalla.stremio.oneahead.DbAudioVerify.noteRanges(prepVideoId(), rs);
                }
            } catch (Throwable ignored) {
            }
        }

        /**
         * Re-adds a preview found by subtitle tail / live cue when a re-merge produced none, so a
         * later apply() does not lose it (the scan runs once per media). Re-clipped against the
         * current chapters; dropped for good when a post-credit chapter now covers it.
         */
        void addCuePreview(List<Segment> out, List<String> logs) {
            if (cuePreview == null || hasSegmentType(out, "preview")) return;
            final String testMode = testMode();
            if (TestSources.withholds(testMode, cuePreview.source)) return;
            Segment prev = clipPostCredit(cuePreview, chaptersV(testMode));
            if (prev == null) {
                logs.add("Cue preview dropped: inside a post-credit chapter");
                cuePreview = null;
                return;
            }
            prev = clipAtPostCredits(prev, appPostCredits, runtimeSeconds());
            if (prev == null) {
                logs.add("Cue preview dropped: inside the IntroDB.app post_credits scene");
                cuePreview = null;
                return;
            }
            trimCreditsBeforePreview(out, prev, null);
            out.add(prev);
            logs.add("Kept " + prev.source + " preview " + fmt3(prev.startSeconds) + "-"
                    + fmt3(prev.endSeconds) + "s across re-merge");
        }

        /**
         * Text-scan preview card for this file, merged only when no chapter, database,
         * detector (or cue) preview range exists; it never deletes anything. Guards are
         * re-checked against the real runtime: start at or after 85% and a range of at
         * most 120 s (anime previews are short). The text credits range runs to EOF by
         * rule (T4 end = eof), so a text preview always overlaps text credits: the shared
         * trim ends chapter/database credits at the preview start, and the text-only
         * trim below ends same-source ("text") credits there too.
         */
        void addTextPreview(List<Segment> out, List<String> logs) {
            final String testMode = testMode();
            final double textPreviewStart = TestSources.withholds(testMode, app.tikkamasalla.stremio.oneahead.OneAheadResult.TEXT)
                    ? Double.NaN : this.textPreviewStart;
            if (!Double.isFinite(textPreviewStart) || textPreviewStart < 0) return;
            if (hasSegmentType(out, "preview")) return;
            double runtime = runtimeSeconds();
            if (!(runtime > 0) || textPreviewStart >= runtime) return;
            if (!(textPreviewStart >= 0.85 * runtime)) return;
            if (!(runtime - textPreviewStart <= 120.0)) return;
            Segment prev = new Segment(textPreviewStart, runtime, "preview",
                    app.tikkamasalla.stremio.oneahead.OneAheadResult.TEXT);
            prev = clipPostCredit(prev, chaptersV(testMode));
            if (prev == null) {
                logs.add("Text preview dropped: inside a post-credit chapter");
                return;
            }
            prev = clipAtPostCredits(prev, appPostCredits, runtime);
            if (prev == null) {
                logs.add("Text preview dropped: inside the IntroDB.app post_credits scene");
                return;
            }
            // The shared trim would drop or cut a credits range that is not the text scan's own:
            // text never deletes a chapter, own or database mark, so the card stays out instead.
            for (Segment s : out) {
                if (!s.isCredits() || app.tikkamasalla.stremio.oneahead.OneAheadShow.isOneAhead(s.source)) continue;
                double overlap = Math.min(s.endSeconds, prev.endSeconds) - Math.max(s.startSeconds, prev.startSeconds);
                if (overlap > 1.0 && !app.tikkamasalla.stremio.oneahead.OneAheadGate.textPreviewKeepsCredits(
                        OwnTimes.isOwn(s.source), s.startSeconds, prev.startSeconds)) {
                    logs.add("Text preview left out: it would remove credits [" + s.source + "] "
                            + fmt3(s.startSeconds) + "-" + fmt3(s.endSeconds) + "s");
                    return;
                }
            }
            trimCreditsBeforePreview(out, prev, null);
            trimTextCreditsBeforePreview(out, prev, logs);
            out.add(prev);
            logs.add("Text preview " + fmt3(prev.startSeconds) + "-"
                    + fmt3(prev.endSeconds) + "s rule=" + textPreviewRule);
        }

        /**
         * Ends same-source ("text") credits at a text preview start. The shared
         * {@link #trimCreditsBeforePreview} skips one-ahead sources (combine() decides
         * One-ahead), but text credits end at EOF by rule, so without this the two
         * text ranges would overlap. Same >=10 s rule: a shorter overlap drops the
         * credits instead.
         */
        static void trimTextCreditsBeforePreview(List<Segment> segments, Segment preview,
                                                 List<String> logs) {
            for (int i = segments.size() - 1; i >= 0; i--) {
                Segment s = segments.get(i);
                if (!s.isCredits() || !app.tikkamasalla.stremio.oneahead.OneAheadResult
                        .TEXT.equals(s.source)) {
                    continue;
                }
                double overlap = Math.min(s.endSeconds, preview.endSeconds)
                        - Math.max(s.startSeconds, preview.startSeconds);
                if (overlap <= 1.0) {
                    continue;
                }
                if (preview.startSeconds - s.startSeconds >= 10.0) {
                    segments.set(i, s.endingAt(preview.startSeconds));
                    if (logs != null) {
                        logs.add("Trimmed text credits end " + fmt3(s.endSeconds) + "s -> "
                                + fmt3(preview.startSeconds) + "s before preview");
                    }
                } else {
                    segments.remove(i);
                    if (logs != null) {
                        logs.add("Dropped text credits overlapped by preview "
                                + fmt3(preview.startSeconds) + "-"
                                + fmt3(preview.endSeconds) + "s");
                    }
                }
            }
        }

        private double runtimeSeconds() {
            if (fetchedLength > 0) return fetchedLength;
            if (player != null) {
                try {
                    long durationMs = player.durationMs();
                    if (durationMs > 0) return durationMs / 1000.0;
                } catch (Throwable ignored) {
                }
            }
            double maxEnd = 0;
            if (chapters != null) {
                for (MkvChapters.Chapter c : chapters) {
                    if (c != null && c.end > maxEnd) maxEnd = c.end;
                }
            }
            return maxEnd;
        }

        private void flushCombineLogs(List<String> messages, String key) {
            if (key.equals(lastSanityLogKey)) return;
            lastSanityLogKey = key;
            for (String message : messages) log(message);
        }

        /**
         * A re-merge (a better source landed) can replace a segment by one with slightly
         * different times, i.e. a different key(). A replacement of the same type that
         * overlaps an already auto-skipped (or jump-counted) segment inherits that state, so
         * it is never auto-skipped a second time. A later source shifting the same type by
         * about 2 s or less (chapters replacing an API window) counts as the same segment too.
         */
        private void carryOverSkipState(List<Segment> previous) {
            if (autoSkipped.isEmpty() && undoneSkips.isEmpty() && jumpSkips.isEmpty() && seekHoldKey == null) return;
            // A list that held no such segment in between (a refresh answering in parts) must not forget the skip.
            List<Segment> olds = new ArrayList<>(previous);
            for (Segment h : skippedSegs) if (!hasSegmentKey(previous, h.key())) olds.add(h);
            for (Segment fresh : segments) {
                String freshKey = fresh.key();
                for (Segment old : olds) {
                    if (!old.label.equals(fresh.label) || old.key().equals(freshKey)) continue;
                    if (!ChapterRaceGuards.sameTypeReplacement(old.label, old.startSeconds, old.endSeconds,
                            fresh.label, fresh.startSeconds, fresh.endSeconds)) continue;
                    boolean themeExtend = app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME.equals(old.source)
                            && app.tikkamasalla.stremio.oneahead.OneAheadResult.THEME.equals(fresh.source)
                            && fresh.endSeconds > old.endSeconds + 1.0;
                    if (ChapterRaceGuards.inheritsAutoSkip(themeExtend, "OP".equals(fresh.label) || fresh.isRecap(),
                            old.endSeconds, fresh.endSeconds)
                            && autoSkipped.contains(old.key()) && autoSkipped.add(freshKey)) {
                        log("Re-merged " + fresh.label + " " + fmt3(fresh.startSeconds) + "-"
                                + fmt3(fresh.endSeconds) + " replaces already-skipped "
                                + fmt3(old.startSeconds) + "-" + fmt3(old.endSeconds) + ": not skipped again");
                    }
                    if (undoneSkips.contains(old.key()) && undoneSkips.add(freshKey)) {
                        log("Re-merged " + fresh.label + " " + fmt3(fresh.startSeconds) + "-"
                                + fmt3(fresh.endSeconds) + " replaces undone "
                                + fmt3(old.startSeconds) + "-" + fmt3(old.endSeconds) + ": not auto-skipped");
                    }
                    Integer count = jumpSkips.get(old.key());
                    if (count != null && !jumpSkips.containsKey(freshKey)) jumpSkips.put(freshKey, count);
                    if (seekHoldKey != null && seekHoldKey.equals(old.key())
                            && !hasSegmentKey(segments, seekHoldKey)) {
                        seekHoldKey = freshKey;
                        log("Seek hold carried to re-merged " + fresh.label + " "
                                + fmt3(fresh.startSeconds) + "-" + fmt3(fresh.endSeconds));
                    }
                }
            }
        }

        private boolean hasSegmentKey(List<Segment> list, String key) {
            if (list == null || key == null) return false;
            for (Segment s : list) {
                if (key.equals(s.key())) return true;
            }
            return false;
        }

        private boolean samePillSegment(Segment shown, Segment now) {
            return shown != null && now != null
                    && ChapterRaceGuards.sameTypeReplacement(shown.label, shown.startSeconds, shown.endSeconds,
                            now.label, now.startSeconds, now.endSeconds);
        }

        private void apply(List<Segment> found, String source, long startedAt) {
            if (found != null) {
                final List<MkvChapters.Chapter> chaps = chaptersV(testMode());
                for (int i = 0; i < found.size(); i++) {
                    Segment s = found.get(i);
                    if (s.buttonOnly || !("OP".equals(s.label) || s.isRecap())
                            || InnerBounds.familyOf(s.source) == 0) continue;
                    // A DB segment confirmed on both ends by the file's real MKV chapters
                    // must not be demoted to button-only by an unaligned wrong-cut DB row.
                    if (alignsBothEndsToChapters(s.startSeconds, s.endSeconds, chaps)) continue;
                    Segment hit = s.zeroConflictIn(aniResult);
                    if (hit == null) hit = s.zeroConflictIn(introResult);
                    if (hit == null) hit = s.buttonOnlyOverlapIn(introResult);
                    if (hit == null) hit = s.buttonOnlyOverlapIn(aniResult);
                    if (hit != null) found.set(i, s.buttonOnlyCopy());
                }
            }
            // Refined windows must not turn a deliberate seek into the intro into an auto-skip.
            inheritSeek = current != null && currentBySeek;
            segmentsKnownAt = SystemClock.uptimeMillis();
            List<Segment> previous = new ArrayList<>(segments);
            segments.clear();
            if (found != null) segments.addAll(found);
            Collections.sort(segments, new java.util.Comparator<Segment>() {
                @Override
                public int compare(Segment a, Segment b) {
                    return Double.compare(a.startSeconds, b.startSeconds);
                }
            });
            carryOverSkipState(previous);
            current = null;
            for (Segment s : segments) {
                LateArrival.noteKnown(knownBook, s.label, s.startSeconds, s.endSeconds, segmentsKnownAt);
            }
            StringBuilder list = new StringBuilder();
            for (Segment segment : segments) {
                list.append(' ').append(segment.label).append(' ').append(fmt3(segment.startSeconds))
                        .append('-').append(fmt3(segment.endSeconds)).append(" [").append(segment.source)
                        .append(']');
            }
            log("Segments kept (" + source + ", " + (SystemClock.uptimeMillis() - startedAt)
                    + " ms): " + segments.size() + list);
            PlaybackDiary.ev(activity, "segments", "src", source, "ms", SystemClock.uptimeMillis() - startedAt, "list", diarySegs(segments));
            if (!movie) {
                try {
                    Segment firstOp = null;
                    for (Segment seg : segments) {
                        if ("OP".equals(seg.label) && seg.startSeconds > 0.0) { firstOp = seg; break; }
                    }
                    if (firstOp != null) {
                        String vid = prepVideoId();
                        if (vid != null && !vid.isEmpty()) {
                            String key = vid + "@" + Math.round(firstOp.startSeconds * 10.0);
                            if (!key.equals(op26ShadowLogged)) {
                                op26ShadowLogged = key;
                                String shadow = app.tikkamasalla.stremio.subs.SubCues.noteIntroStart(vid, firstOp.startSeconds);
                                if (shadow != null) log(shadow);
                            }
                        }
                    }
                    op26cCheckedKey = "";
                    String rVid = prepVideoId();
                    long rDur = player == null ? 0L : player.durationMs();
                    if (rVid != null && !rVid.isEmpty()) checkSubRecap(rVid, rDur);
                } catch (Throwable ignored) { }
            }
            maybePreSkip();
        }

        // ------------------------------------------------------------ overlay

        private void ensurePill() {
            if (pill != null) return;
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) {
                View decor = activity.getWindow().getDecorView();
                content = decor instanceof FrameLayout ? decor : null;
            }
            if (content == null) return;
            host = (FrameLayout) content;
            pill = SkipButton.addTo(activity, host);
            wireTouch(pill);
        }

        private void triggerPillAction() {
            okDownConsumed = false;
            boolean wasArmed = manualArmed;
            manualArmed = false;
            if (nextPill) {
                hidePill(false);
                playNextEpisode();
                return;
            }
            Segment segment = pillSegment;
            if (segment == null) {
                if (isUndoNotice()) undoLastSkip();
                return;
            }
            double pos = 0;
            long duration = -1;
            try {
                pos = player.positionMs() / 1000.0;
                duration = player.durationMs();
            } catch (Throwable ignored) {
                // Use defaults.
            }
            if (noLength(duration)) { manualArmed = wasArmed; return; } // VLC-3: a refused seek leaves the button
            hidePill(false);
            skip(segment, false, pos, duration);
        }

        private void styleArmed(boolean isArmed) {
            if (pill == null) return;
            // The tick does not arm a notice while the skip lands, but OK arms and acts at once: show that.
            boolean acts = noticeUntil == 0 ? isArmed : manualArmed || touchUi()
                    || (!controlsVisible() && SystemClock.uptimeMillis() - lastOtherKeyAt > 600L);
            pill.setLook(acts, noticeUntil != 0);
        }

        private void showButton(Segment segment) {
            try {
                SubGapShadow.logCheck(segment.label, segment.startSeconds, segment.endSeconds);
            } catch (Throwable ignored) {
            }
            ensurePill();
            if (pill == null) return;
            installKeys();
            pillSegment = segment;
            nextPill = false;
            noticeUntil = 0;
            armed = manualArmed || touchUi() || (!controlsVisible() && SystemClock.uptimeMillis() - lastOtherKeyAt > 600L);
            pill.setText(segment.buttonText());
            styleArmed(armed);
            fadeIn();
            log("Button shown: " + segment.buttonText() + (armed ? " (armed, OK = skip)" : " (disarmed, Down = arm)"));
        }

        private void showNextEpisode(double pos, double durationSec, NextPillRule.Decision decision) {
            ensurePill();
            if (pill == null) return;
            installKeys();
            pillSegment = null;
            nextPill = true;
            noticeUntil = 0;
            armed = manualArmed || touchUi() || (!controlsVisible() && SystemClock.uptimeMillis() - lastOtherKeyAt > 600L);
            pill.setText("Next Episode");
            styleArmed(armed);
            fadeIn();
            log(NextPillRule.formatShownLog(armed, pos, durationSec, decision));
            PlaybackDiary.ev(activity, "next.pill",
                    "pos", pos,
                    "dur", durationSec,
                    "rem", durationSec - pos,
                    "why", decision == null ? "" : decision.why,
                    "src", decision != null && !decision.source.isEmpty() ? decision.source : null,
                    "cs", decision != null && Double.isFinite(decision.creditsStart) ? decision.creditsStart : null,
                    "ce", decision != null && Double.isFinite(decision.creditsEnd) ? decision.creditsEnd : null,
                    "armed", armed);
        }

        private void playNextEpisode() {
            try {
                if (movie) {
                    log("Next episode ignored: movie");
                    return;
                }
                if (player instanceof PortSkipPlayer) {
                    log("Next episode: " + PortHooks.playNext(activity));
                    return;
                }
                Object frag = resolveFragment();
                if (frag == null) {
                    log("Next episode failed: no fragment");
                    return;
                }
                reportProgress(frag);
                NextPrep.expectNextAfter(prepVideoId()); // its streams page may start the prepared stream
                try {
                    java.lang.reflect.Method direct = frag.getClass().getDeclaredMethod("navigateToNextVideo");
                    direct.setAccessible(true);
                    direct.invoke(frag);
                    log("Next episode: navigateToNextVideo");
                    return;
                } catch (Throwable ignored) {
                    // Fall through to binge/next lookup.
                }
                Object video = nextVideoOf(frag);
                if (video == null) {
                    log("Next episode failed: no next video");
                    return;
                }
                java.lang.reflect.Method nav = null;
                try {
                    nav = frag.getClass().getMethod("navigateToVideo", video.getClass());
                } catch (Throwable ignored) {
                    for (java.lang.reflect.Method m : frag.getClass().getMethods()) {
                        if ("navigateToVideo".equals(m.getName()) && m.getParameterTypes().length == 1) {
                            nav = m;
                            break;
                        }
                    }
                }
                if (nav == null) {
                    log("Next episode failed: no navigateToVideo");
                    return;
                }
                try {
                    Object vm = viewModelOf(frag);
                    if (vm != null) {
                        ClassLoader cl = vm.getClass().getClassLoader();
                        Class<?> stateClass = Class.forName(
                                "com.stremio.common.viewmodels.state.VideoPlaybackState", false, cl);
                        Class<?> nextClass = Class.forName(
                                "com.stremio.common.viewmodels.state.VideoPlaybackState$NextVideo", false, cl);
                        Object nextEvent = null;
                        try {
                            Field inst = nextClass.getDeclaredField("INSTANCE");
                            inst.setAccessible(true);
                            nextEvent = inst.get(null);
                        } catch (Throwable noSingleton) {
                            java.lang.reflect.Constructor<?> ctor = nextClass.getDeclaredConstructor();
                            ctor.setAccessible(true);
                            nextEvent = ctor.newInstance();
                        }
                        if (nextEvent != null) {
                            Method onStateChange = vm.getClass().getMethod("onStateChange", stateClass);
                            onStateChange.invoke(vm, nextEvent);
                            log("Next episode: dispatched VideoPlaybackState$NextVideo");
                        }
                    }
                } catch (Throwable ignored) {
                    // State event is optional; navigation still plays next.
                }
                nav.invoke(frag, video);
                log("Next episode: navigateToVideo");
            } catch (Throwable error) {
                log("ERROR next episode: " + error);
            }
        }

        /**
         * Tells the core how far the finished episode got before navigating away, so its
         * progress is saved (the player screen is replaced without a normal end event).
         */
        private void reportProgress(Object frag) {
            try {
                if (player == null) return;
                long position = player.positionMs();
                long duration = player.durationMs();
                if (position < 0 || duration <= 0) return;
                Object vm = viewModelOf(frag);
                if (vm == null) return;
                Class<?> stateClass = Class.forName(
                        "com.stremio.common.viewmodels.state.VideoPlaybackState",
                        false, vm.getClass().getClassLoader());
                Class<?> updateClass = Class.forName(
                        "com.stremio.common.viewmodels.state.VideoPlaybackState$UpdateProgress",
                        false, vm.getClass().getClassLoader());
                Object update = updateClass.getConstructor(long.class, long.class)
                        .newInstance(position, duration);
                java.lang.reflect.Method onStateChange = vm.getClass().getMethod("onStateChange", stateClass);
                onStateChange.invoke(vm, update);
                log("Next episode: progress reported " + position + "/" + duration + " ms");
            } catch (Throwable error) {
                log("Next episode: progress not reported: " + error);
            }
        }

        /** The player fragment's view model: a private Kotlin getter, so also try the lazy delegate. */
        private Object viewModelOf(Object frag) {
            try {
                for (Class<?> c = frag.getClass(); c != null; c = c.getSuperclass()) {
                    try {
                        java.lang.reflect.Method getter = c.getDeclaredMethod("getViewModel");
                        getter.setAccessible(true);
                        Object vm = getter.invoke(frag);
                        if (vm != null) return vm;
                    } catch (NoSuchMethodException ignored) {
                        // Try the superclass.
                    }
                    try {
                        java.lang.reflect.Field delegate = c.getDeclaredField("viewModel$delegate");
                        delegate.setAccessible(true);
                        Object lazy = delegate.get(frag);
                        if (lazy != null) {
                            java.lang.reflect.Method getValue = lazy.getClass().getMethod("getValue");
                            getValue.setAccessible(true);
                            Object vm = getValue.invoke(lazy);
                            if (vm != null) return vm;
                        }
                    } catch (NoSuchFieldException ignored) {
                        // Try the superclass.
                    }
                }
            } catch (Throwable ignored) {
                // No view model.
            }
            return null;
        }

        private Object resolveFragment() {
            try {
                if (fragment != null && !(fragment instanceof Session)) return fragment;
                if (anchor == null) return null;
                Class<?> manager = Class.forName("androidx.fragment.app.FragmentManager",
                        false, activity.getClassLoader());
                return manager.getMethod("findFragment", View.class).invoke(null, anchor);
            } catch (Throwable ignored) {
                return null;
            }
        }

        /** 1 = a next video exists, 0 = none (season finale), -1 = unknown (never hides the pill). */
        private int nextVideoState() {
            try {
                if (player instanceof PortSkipPlayer) {
                    return PortHooks.nextVideoId().length() > 0 ? 1 : 0;
                }
                Object frag = resolveFragment();
                if (frag == null) return -1;
                Object vm = viewModelOf(frag);
                Object flow = vm.getClass().getMethod("getState").invoke(vm);
                Object st = flow.getClass().getMethod("getValue").invoke(flow);
                boolean foundGetter = false;
                for (String getter : new String[]{"getBingeVideo", "getNextVideo"}) {
                    try {
                        Object video = st.getClass().getMethod(getter).invoke(st);
                        foundGetter = true;
                        if (video != null) return 1;
                    } catch (NoSuchMethodException ignored) {
                        // This build lacks the getter; try the other one.
                    }
                }
                return foundGetter ? 0 : -1;
            } catch (Throwable ignored) {
                return -1;
            }
        }

        /** True while the playhead is inside a chapter named like a post-credit scene. */
        private boolean inPostCreditChapter(double pos) {
            try {
                List<MkvChapters.Chapter> list = chaptersV(testMode());
                if (list == null) return false;
                for (MkvChapters.Chapter chapter : list) {
                    if (chapter == null || chapter.name == null
                            || !POST_CREDIT_NAME.matcher(chapter.name).find()) continue;
                    double end = chapter.end > chapter.start ? chapter.end : Double.MAX_VALUE;
                    if (pos >= chapter.start && pos < end) return true;
                }
            } catch (Throwable ignored) {
            }
            return false;
        }

        private Object nextVideoOf(Object frag) {
            try {
                Object vm = viewModelOf(frag);
                Object flow = vm.getClass().getMethod("getState").invoke(vm);
                Object st = flow.getClass().getMethod("getValue").invoke(flow);
                try {
                    Object binge = st.getClass().getMethod("getBingeVideo").invoke(st);
                    if (binge != null) return binge;
                } catch (Throwable ignored) {
                    // Try manual next below.
                }
                return st.getClass().getMethod("getNextVideo").invoke(st);
            } catch (Throwable ignored) {
                return null;
            }
        }

        private void refreshArmed(long now) {
            if (!controlsVisible()) {
                manualArmed = false;
            }
            boolean next = (pillSegment != null || nextPill || isUndoNotice())
                    && (manualArmed || touchUi() || (!controlsVisible() && now - lastOtherKeyAt > 600L));
            if (next != armed) {
                armed = next;
                styleArmed(armed);
                log("Button " + (armed ? "armed (OK = skip)" : "disarmed (OK to player)")
                        + " manualArmed=" + manualArmed);
            }
        }

        private void showNotice(String text) {
            undoFromSec = -1.0;
            undoSegment = null;
            showNotice(text, 2200L);
        }

        private void showNotice(String text, long durationMs) {
            ensurePill();
            if (pill == null) return;
            pillSegment = null;
            nextPill = false;
            armed = false;
            manualArmed = false;
            okDownConsumed = false;
            noticeUntil = SystemClock.uptimeMillis() + durationMs;
            // The way back rides the fields: skip() stages undoFromSec/undoSegment just before
            // calling (a plain notice clears them first, see above), so this stays the only place
            // that turns a staged origin into the UNDO pill. Stale origins never survive: every
            // hide/reset clears, and an invalid origin is dropped here.
            long undoMs = undoSegment == null ? -1L : PreSkip.undoSeekMs(undoFromSec, undoSegment.endSeconds);
            if (undoMs >= 0L) {
                text = PreSkip.undoText(text);
            } else {
                undoFromSec = -1.0;
                undoSegment = null;
            }
            pill.setText(text);
            if (undoMs >= 0L) pill.setCountdown(noticeUntil, durationMs);
            installKeys();
            styleArmed(false);
            fadeIn();
            if (isUndoNotice()) log("Undo ready: back to " + fmt(this.undoFromSec) + "s (OK = undo)");
        }

        /** An auto-skip notice with a way back: OK/tap while it is up returns to {@code fromSec}. */
        private void showNotice(String text, double fromSec, Segment undoSeg) {
            undoFromSec = fromSec;
            undoSegment = undoSeg;
            showNotice(text, 2200L);
        }

        private void showNotice(String text, long durationMs, double fromSec, Segment undoSeg) {
            undoFromSec = fromSec;
            undoSegment = undoSeg;
            showNotice(text, durationMs);
        }

        /** True while the notice on screen offers the way back to before the last auto-skip. */
        boolean isUndoNotice() {
            return undoSegment != null && undoFromSec >= 0.0 && noticeUntil != 0;
        }

        /** Forgets the way back but leaves the notice text on screen (see the viewer-seek guard). */
        private void clearUndo() {
            undoFromSec = -1.0;
            undoSegment = null;
        }

        /** An undone skip is also remembered under every same-type window now standing in for it (a refined replacement must not skip again). */
        static void rememberRefined(Set<String> undone, Segment back, List<Segment> now) {
            for (Segment s : now) {
                if (ChapterRaceGuards.sameTypeReplacement(back.label, back.startSeconds, back.endSeconds,
                        s.label, s.startSeconds, s.endSeconds)) undone.add(s.key());
            }
        }

        /** The last auto-skip, undone: back to the watched position before it jumped forward. */
        private void undoLastSkip() {
            Segment back = undoSegment;
            double from = undoFromSec;
            long ms = back == null ? -1L : PreSkip.undoSeekMs(from, back.endSeconds);
            if (back != null && ms >= 0L) undoneSkips.add(back.key());
            if (back != null && ms >= 0L) rememberRefined(undoneSkips, back, segments);
            clearUndo();
            hidePill(false);
            if (ms < 0L || player == null) return;
            log("UNDO " + back.label + " back to " + fmt3(from) + "s");
            PlaybackDiary.ev(activity, "skip.undo", "type", back.label, "to", from);
            guardUntil = 0;
            guardSegment = null;
            landingCheckAt = 0;
            current = null;
            lastBackAt = SystemClock.uptimeMillis(); // SP-337: an undo goes back
            try {
                exactSeek(ms);
            } catch (Throwable error) {
                log("ERROR undo seek: " + error);
            }
        }

        private void fadeIn() {
            if (pill == null) return;
            if (pillShown) {
                updatePillPosition();
                return;
            }
            pillShown = true;
            placeTaken = ButtonLane.taken(host, pill);
            pill.appear(liftDp());
            // Phone: the first show must also honour picture-in-picture (updatePillPosition needs pillShown).
            if (touchUi()) updatePillPosition();
        }

        private int liftDp() {
            return SkipButton.liftFor(controlsVisible(), placeTaken, PhoneOverlay.liftDp(touchUi()));
        }

        private void hidePill(boolean animate) {
            armed = false;
            manualArmed = false;
            okDownConsumed = false;
            pillSegment = null;
            nextPill = false;
            noticeUntil = 0;
            clearUndo();
            if (pill == null || !pillShown) return;
            pillShown = false;
            pill.leave(animate);
        }

        private void updatePillPosition() {
            if (pill == null || !pillShown) return;
            try {
                if (touchUi()) {
                    // Picture-in-picture: the pill would cover the small window; keep its state, just hide it.
                    boolean pip = PhoneOverlay.inPip(activity);
                    if (pip && pill.getVisibility() == View.VISIBLE) pill.setVisibility(View.INVISIBLE);
                    else if (!pip && pill.getVisibility() == View.INVISIBLE) pill.setVisibility(View.VISIBLE);
                }
                if (!placeTaken) placeTaken = ButtonLane.taken(host, pill);
                pill.moveTo(liftDp());
                if (noticeUntil != 0) styleArmed(armed);
            } catch (Throwable ignored) {
            }
        }

        private boolean controlsVisible() {
            if (player instanceof PortSkipPlayer) {
                // Compose host: no OSD signal, so a non-OK key within the last 3 s counts as "controls up".
                return lastOtherKeyAt != 0 && SystemClock.uptimeMillis() - lastOtherKeyAt < 3000L;
            }
            try {
                if (fragment == null && anchor != null) {
                    Class<?> manager = Class.forName("androidx.fragment.app.FragmentManager",
                            false, activity.getClassLoader());
                    fragment = manager.getMethod("findFragment", View.class).invoke(null, anchor);
                    controlsVisibleMethod = fragment.getClass().getMethod("isControlsOverlayVisible");
                }
                if (fragment == null || controlsVisibleMethod == null) return false;
                return Boolean.TRUE.equals(controlsVisibleMethod.invoke(fragment));
            } catch (Throwable error) {
                fragment = this;
                controlsVisibleMethod = null;
                return false;
            }
        }

        private void installKeys() {
            try {
                Window window = activity.getWindow();
                Window.Callback existing = window.getCallback();
                if (existing instanceof KeyCallback) {
                    ((KeyCallback) existing).session = this;
                    keyCallback = (KeyCallback) existing;
                    originalCallback = keyCallback.base;
                    return;
                }
                originalCallback = existing;
                keyCallback = new KeyCallback(existing, this);
                window.setCallback(keyCallback);
            } catch (Throwable error) {
                log("ERROR key: " + error);
            }
        }

        /**
         * True = key consumed. When OSD is hidden, OK skips and all other keys pass through to
         * Stremio (summoning OSD). When OSD is visible, pressing Down once arms the pill so OK
         * skips, and any other key (Up/Left/Right/Back) disarms and passes through to Stremio.
         */
        boolean onKey(KeyEvent event) {
            if (closed || event == null) return false;
            int keyCode = event.getKeyCode();
            int action = event.getAction();
            if (action == KeyEvent.ACTION_DOWN && isSeekKey(keyCode)) {
                lastSeekKeyAt = SystemClock.uptimeMillis();
            }
            if (!pillShown || (pillSegment == null && !nextPill && !isUndoNotice())) {
                okDownConsumed = false;
                manualArmed = false;
                return false;
            }
            if (!isOkKey(keyCode)) {
                okDownConsumed = false;
                // Only intercept DPAD_DOWN when OSD is visible and the pill is not yet armed:
                // this lets the user highlight the pill while OSD is up, without ever blocking
                // DPAD_UP or trapping the user when OSD is hidden.
                if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN && controlsVisible() && !manualArmed) {
                    if (action == KeyEvent.ACTION_DOWN) {
                        manualArmed = true;
                        armed = true;
                        styleArmed(true);
                        log("Button armed via D-pad Down (osd=true)");
                        if (player instanceof PortSkipPlayer) lastOtherKeyAt = SystemClock.uptimeMillis();
                    }
                    return true;
                }
                if (action == KeyEvent.ACTION_DOWN) {
                    if (manualArmed) {
                        manualArmed = false;
                        log("Button disarmed back to OSD key=" + keyCode);
                    }
                    lastOtherKeyAt = SystemClock.uptimeMillis();
                    if (armed) {
                        armed = false;
                        styleArmed(false);
                    }
                }
                return false;
            }
            if (action == KeyEvent.ACTION_DOWN) {
                if (event.getRepeatCount() == 0) {
                    refreshArmed(SystemClock.uptimeMillis());
                    okDownConsumed = armed;
                    if (pill != null) pill.setPressed(armed);
                }
                return okDownConsumed;
            }
            if (action == KeyEvent.ACTION_UP) {
                if (!okDownConsumed) return false;
                log("Button activated via OK key (armed=" + armed + ", manualArmed=" + manualArmed + ")");
                triggerPillAction();
                return true;
            }
            return okDownConsumed;
        }

        // -------------------------------------------------------------- debug

        /** One line per play when online credits near the start are dropped, so a test round can see the guard. */
        private void noteOutroGuard(Segment s, double runtime) {
            if (outroGuardNoted) return;
            outroGuardNoted = true;
            log("early-outro guard: dropped early credits " + fmt3(s.startSeconds) + "-" + fmt3(s.endSeconds)
                    + "s of " + fmt(runtime) + "s, source " + s.source);
        }

        void log(String message) {
            message = redactUrls(message);
            PlaybackDiary.note(message);
            Log.i(TAG, message.length() > 1500 ? message.substring(0, 1500) : message);
            if (!debugEnabled) return;
            synchronized (debugLog) {
                debugLog.append(message).append('\n');
                if (debugLog.length() > 14000) {
                    debugLog.delete(0, debugLog.length() - 14000);
                }
            }
        }

        private Context ctx() {
            return activity;
        }

        private int dp(int value) {
            return (int) (value * activity.getResources().getDisplayMetrics().density + 0.5f);
        }

        private GradientDrawable roundedBackground(int fillColor, int strokeColor, int radius) {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setColor(fillColor);
            drawable.setCornerRadius(radius);
            drawable.setStroke(dp(1), strokeColor);
            return drawable;
        }

        private void showDebugDialog() {
            try {
                final Dialog dialog = new Dialog(ctx());
                debugDialog = dialog;
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

                LinearLayout root = new LinearLayout(ctx());
                root.setOrientation(LinearLayout.VERTICAL);
                root.setBackgroundColor(0xFF101216);

                LinearLayout header = new LinearLayout(ctx());
                header.setGravity(Gravity.CENTER_VERTICAL);
                header.setPadding(dp(16), dp(12), dp(10), dp(10));

                TextView heading = new TextView(ctx());
                heading.setText("Intro Skip DEBUG");
                heading.setTextColor(Color.WHITE);
                heading.setTextSize(18);
                heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                heading.setMaxLines(1);
                header.addView(heading, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

                Button refresh = dialogButton("Refresh");
                Button copy = dialogButton("Copy");
                Button testPreview = dialogButton("Test Preview");
                Button close = dialogButton("Close");
                header.addView(refresh);
                header.addView(copy);
                header.addView(testPreview);
                header.addView(close);
                root.addView(header);

                View divider = new View(ctx());
                divider.setBackgroundColor(0xFF343943);
                root.addView(divider, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

                final ScrollView scroll = new ScrollView(ctx());
                scroll.setFillViewport(true);
                final LinearLayout content = new LinearLayout(ctx());
                content.setOrientation(LinearLayout.VERTICAL);
                content.setPadding(dp(12), dp(12), dp(12), dp(18));
                scroll.addView(content, new ScrollView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
                root.addView(scroll, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

                refresh.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        renderDebugContent(content);
                    }
                });
                copy.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ClipboardManager clipboard = (ClipboardManager) ctx()
                                .getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                        if (clipboard != null) {
                            clipboard.setPrimaryClip(ClipData.newPlainText(
                                    "Intro Skip DEBUG", debugText()));
                            Toast.makeText(ctx(), "Debug copied", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                close.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });
                testPreview.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try {
                            double pos = player != null ? player.positionMs() / 1000.0 : 10.0;
                            Segment synth = new Segment(pos + 3.0, pos + 18.0, "preview", "debug-injected");
                            segments.add(synth);
                            autoSkipped.remove(synth.key());
                            jumpSkips.remove(synth.key());
                            log("Segments kept (debug-injected, 0 ms): 1 preview "
                                    + fmt3(synth.startSeconds) + "-" + fmt3(synth.endSeconds)
                                    + " [debug-injected]");
                            dialog.dismiss();
                        } catch (Throwable error) {
                            log("ERROR test preview: " + error);
                        }
                    }
                });

                renderDebugContent(content);
                dialog.setContentView(root);
                dialog.show();

                Window window = dialog.getWindow();
                if (window != null) {
                    window.setBackgroundDrawable(new ColorDrawable(0xFF101216));
                    window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                    window.setDimAmount(0.35f);
                    if (Build.VERSION.SDK_INT >= 21) {
                        window.setStatusBarColor(0xFF0A0B0D);
                        window.setNavigationBarColor(0xFF0A0B0D);
                    }
                    window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT);
                }
            } catch (Exception error) {
                log("ERROR showing debug: " + error);
            }
        }

        private String debugText() {
            synchronized (debugLog) {
                return debugLog.toString();
            }
        }

        private void renderDebugContent(LinearLayout content) {
            content.removeAllViews();
            String raw = debugText();
            if (raw.trim().length() == 0) {
                addDebugSection(content, "STATE", "No data received yet.");
                return;
            }

            String sectionTitle = "LOG";
            StringBuilder sectionBody = new StringBuilder();
            String[] lines = raw.split("\\n", -1);
            for (String line : lines) {
                String nextTitle = debugSectionTitle(line);
                if (nextTitle != null && sectionBody.length() > 0) {
                    addDebugSection(content, sectionTitle, sectionBody.toString().trim());
                    sectionBody.setLength(0);
                }
                if (nextTitle != null) sectionTitle = nextTitle;
                if (line.trim().length() > 0) sectionBody.append(line).append('\n');
            }
            if (sectionBody.length() > 0) {
                addDebugSection(content, sectionTitle, sectionBody.toString().trim());
            }
        }

        private void addDebugSection(LinearLayout content, String title, String body) {
            LinearLayout card = new LinearLayout(ctx());
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(10), dp(14), dp(12));
            card.setBackground(roundedBackground(0xFF1A1E25, 0xFF303743, dp(10)));

            TextView label = new TextView(ctx());
            label.setText(title);
            label.setTextColor(0xFF9FB7FF);
            label.setTextSize(11);
            label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            card.addView(label);

            TextView text = new TextView(ctx());
            text.setText(body);
            text.setTextColor(0xFFE8EAF0);
            text.setTextSize(12);
            text.setTypeface(Typeface.MONOSPACE);
            text.setTextIsSelectable(true);
            text.setPadding(0, dp(6), 0, 0);
            card.addView(text, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, dp(10));
            content.addView(card, params);
        }

        private String debugSectionTitle(String line) {
            String value = line == null ? "" : line.trim();
            if (value.equals("MEDIA")) return "MEDIA FOUND";
            if (value.startsWith("REQUEST ")) return "NETWORK REQUEST";
            if (value.startsWith("RESPONSE ")) return "NETWORK RESPONSE";
            if (value.startsWith("AniList")) return "ANILIST";
                        if (value.startsWith("IntroDB")) return "INTRODB";
            if (value.startsWith("AniSkip")) return "ANISKIP";
            if (value.startsWith("Segment") || value.startsWith("Segments")) return "SEGMENTS";
            if (value.startsWith("ERROR")) return "ERROR";
            if (value.startsWith("HOOK")) return "HOOK STATE";
            return null;
        }

        private Button dialogButton(String label) {
            Button button = new Button(ctx());
            button.setText(label);
            button.setTextColor(0xFFE8EAF0);
            button.setTextSize(11);
            button.setAllCaps(false);
            button.setMinHeight(0);
            button.setMinimumHeight(0);
            button.setMinWidth(0);
            button.setMinimumWidth(0);
            button.setPadding(dp(8), dp(2), dp(8), dp(2));
            button.setBackground(roundedBackground(0xFF252B35, 0xFF4B5667, dp(8)));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
            params.setMargins(dp(3), 0, 0, 0);
            button.setLayoutParams(params);
            return button;
        }

    }

    /** Window.Callback proxy: sees every key first, consumes only OK on an armed Skip button. */
    private static final class KeyCallback implements Window.Callback {
        final Window.Callback base;
        volatile Session session;

        KeyCallback(Window.Callback base, Session session) {
            this.base = base;
            this.session = session;
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            Session current = session;
            if (current != null) {
                try {
                    if (current.onKey(event)) return true;
                } catch (Throwable error) {
                    Log.w(TAG, "key", error);
                }
            }
            return base != null && base.dispatchKeyEvent(event);
        }

        @Override
        public boolean dispatchKeyShortcutEvent(KeyEvent event) {
            return base != null && base.dispatchKeyShortcutEvent(event);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            Session current = session;
            if (current != null && event != null && event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                try {
                    current.onTouchDown();
                } catch (Throwable error) {
                    Log.w(TAG, "touch", error);
                }
            }
            return base != null && base.dispatchTouchEvent(event);
        }

        @Override
        public boolean dispatchTrackballEvent(MotionEvent event) {
            return base != null && base.dispatchTrackballEvent(event);
        }

        @Override
        public boolean dispatchGenericMotionEvent(MotionEvent event) {
            return base != null && base.dispatchGenericMotionEvent(event);
        }

        @Override
        public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
            return base != null && base.dispatchPopulateAccessibilityEvent(event);
        }

        @Override
        public View onCreatePanelView(int featureId) {
            return base == null ? null : base.onCreatePanelView(featureId);
        }

        @Override
        public boolean onCreatePanelMenu(int featureId, Menu menu) {
            return base != null && base.onCreatePanelMenu(featureId, menu);
        }

        @Override
        public boolean onPreparePanel(int featureId, View view, Menu menu) {
            return base != null && base.onPreparePanel(featureId, view, menu);
        }

        @Override
        public boolean onMenuOpened(int featureId, Menu menu) {
            return base != null && base.onMenuOpened(featureId, menu);
        }

        @Override
        public boolean onMenuItemSelected(int featureId, MenuItem item) {
            return base != null && base.onMenuItemSelected(featureId, item);
        }

        @Override
        public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) {
            if (base != null) base.onWindowAttributesChanged(attrs);
        }

        @Override
        public void onContentChanged() {
            if (base != null) base.onContentChanged();
        }

        @Override
        public void onWindowFocusChanged(boolean hasFocus) {
            if (base != null) base.onWindowFocusChanged(hasFocus);
        }

        @Override
        public void onAttachedToWindow() {
            if (base != null) base.onAttachedToWindow();
        }

        @Override
        public void onDetachedFromWindow() {
            if (base != null) base.onDetachedFromWindow();
        }

        @Override
        public void onPanelClosed(int featureId, Menu menu) {
            if (base != null) base.onPanelClosed(featureId, menu);
        }

        @Override
        public boolean onSearchRequested() {
            return base != null && base.onSearchRequested();
        }

        @Override
        public boolean onSearchRequested(SearchEvent searchEvent) {
            return base != null && base.onSearchRequested(searchEvent);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) {
            return base == null ? null : base.onWindowStartingActionMode(callback);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) {
            return base == null ? null : base.onWindowStartingActionMode(callback, type);
        }

        @Override
        public void onActionModeStarted(ActionMode mode) {
            if (base != null) base.onActionModeStarted(mode);
        }

        @Override
        public void onActionModeFinished(ActionMode mode) {
            if (base != null) base.onActionModeFinished(mode);
        }

        @Override
        public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) {
            if (base != null) base.onProvideKeyboardShortcuts(data, menu, deviceId);
        }

        @Override
        public void onPointerCaptureChanged(boolean hasCapture) {
            if (base != null) base.onPointerCaptureChanged(hasCapture);
        }
    }

    private static String fmt(double seconds) {
        return String.format(Locale.US, "%.1f", seconds);
    }

    private static String fmt3(double seconds) {
        return String.format(Locale.US, "%.3f", seconds);
    }

    private static boolean isSeekKey(int keyCode) {
        return keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT
                || keyCode == KeyEvent.KEYCODE_MEDIA_REWIND || keyCode == KeyEvent.KEYCODE_MEDIA_FAST_FORWARD
                || keyCode == KeyEvent.KEYCODE_MEDIA_SKIP_BACKWARD || keyCode == KeyEvent.KEYCODE_MEDIA_SKIP_FORWARD
                || keyCode == KeyEvent.KEYCODE_MEDIA_STEP_BACKWARD || keyCode == KeyEvent.KEYCODE_MEDIA_STEP_FORWARD;
    }

    /** A/B switch for measurements only: `setprop debug.aniskip.legacyseek 1` keeps NEXT_SYNC. */
    private static boolean legacySeek() {
        return sysprop("debug.aniskip.legacyseek");
    }

    /** Test-only switches set with `adb shell setprop <name> 1`; off by default. */
    private static final java.util.Map<String, Boolean> SYSPROPS =
            new java.util.concurrent.ConcurrentHashMap<String, Boolean>();

    /** Test-only switches set with `adb shell setprop <name> 1`; cached per process. */
    private static boolean sysprop(String name) {
        Boolean cached = SYSPROPS.get(name);
        if (cached != null) return cached.booleanValue();
        boolean result = false;
        try {
            Object value = Class.forName("android.os.SystemProperties")
                    .getMethod("get", String.class).invoke(null, name);
            result = "1".equals(value);
        } catch (Throwable ignored) {
        }
        SYSPROPS.put(name, Boolean.valueOf(result));
        return result;
    }

    private static final Pattern CHAPTER_INTRO = Pattern.compile("(?iu)(?:\\[SponsorBlock\\]:\\s*intro\\b|(?:^|[^\\p{L}])(?:op\\d*|opening|"
            + "abertura|apertura|ouverture|vorspann|g[ée]n[ée]rique(?: de)? d[ée]but|main titles?|"
            + "title sequence|theme song|вступні титри|опенинг|заставка)(?![\\s:_-]+end\\b)(?:$|[^\\p{L}])|オープニング)");
    /** "Intro" is the cold open in many fansubs ("Intro" 0-114 s, then "OP"): weak evidence only. */
    private static final Pattern CHAPTER_WEAK_INTRO = Pattern.compile(
            "(?iu)(?:^|[^\\p{L}])(?:intro|introduction)(?![\\s:_-]+end\\b)(?:$|[^\\p{L}])");
    private static final Pattern CHAPTER_RECAP = Pattern.compile("(?iu)(?:^|[^\\p{L}])(?:recap|previously(?:\\s+on)?|"
            + "story so far|r[ée]sum[ée]|resumen|recapitula[çc][ãa]o|r[üu]ckblick|zusammenfassung|"
            + "ранее в сериале|в предыдущих сериях|рекап)(?![\\s:_-]+end\\b)(?:$|[^\\p{L}])|あらすじ");
    private static final Pattern CHAPTER_CREDITS = Pattern.compile("(?iu)(?:^|[^\\p{L}])(?:ed\\d*|ending|"
            + "outro|credits|creditos|créditos|end credits|ending credits|closing credits|end theme|ending theme|"
            + "encerramento|generique de fin|abspann|кінцеві титри|заключні титри|эндинг)(?![\\s:_-]+end\\b)(?:$|[^\\p{L}])|エンディング");
    private static final Pattern CHAPTER_PREVIEW = Pattern.compile("(?iu)(?:^|[^\\p{L}])(?:preview|pv|teaser|avance|"
            + "next episode|trailer|apercu|vorschau|у наступному епізоді|в следующей серии|превью)(?![\\s:_-]+end\\b)(?:$|[^\\p{L}])|予告");
    private static final Pattern CHAPTER_NOT = Pattern.compile("(?iu)(?:^|[^\\p{L}])(?:eyecatch)(?:$|[^\\p{L}])");
    /** The whole part before a song-title separator is a bare opening/ending word ("Opening", "ED2", "Ending Theme 2"). */
    private static final Pattern SONG_LABEL = Pattern.compile("(?iu)^(?:op|ed|opening|ending|outro|"
            + "(?:opening|ending) theme|オープニング|エンディング|опенинг|эндинг)(?:[\\s_.-]*(?:\\d{1,2}|[ivx]{1,3}))?$");

    private static final Pattern SONG_SEPARATOR = Pattern.compile("^(.*?)(?::|\\s[-–—]\\s)");

    /**
     * Chapter name without a trailing song title: "Opening - Long Song Title Here" and "ED2: Song" give
     * "Opening" and "ED2". Only a bare opening/ending word before the separator counts; any other
     * name (a scene title such as "Opening the Gates - Part 1") is returned whole.
     */
    private static String chapterLabel(String name) {
        if (name == null) return "";
        java.util.regex.Matcher m = SONG_SEPARATOR.matcher(name);
        if (m.find() && SONG_LABEL.matcher(m.group(1).trim()).matches()) return m.group(1).trim();
        return name;
    }
    /**
     * Post-credit scene chapter names ("Post-Credits Scene", "Mid-Credits Scene", "Stinger", "After Credits",
     * "Epilogue", "Bonus Scene"...). Such a chapter is never a skippable segment and ends any credits/preview
     * before it (owner rule: post-credit scenes must never be skippable).
     */
    private static final Pattern POST_CREDIT_NAME = Pattern.compile(
            "(?i)(?:^|[^a-z])(?:(?:post|mid|after)[\\s_-]*credits?(?:[\\s_-]*(?:scene|sequence|stinger|tag|clip))?"
                    + "|stingers?|epilogue|bonus[\\s_-]*(?:scene|clip|content|footage))(?:[^a-z]|$)");

    /** Strong prefix triggers at the start of a cue/line (after optional speaker/quote). */
    private static final Pattern SUB_PREVIEW_PREFIX = Pattern.compile(
            "(?iu)^(?:[\\s\"'\\u201C\\u201D\\u300C\\u300E\\(\\[]*(?:[A-Z0-9 ]{2,20}:\\s*)?)?(?:"
            + "next\\s+time\\s+on\\b|on\\s+the\\s+next\\s+episode\\b|in\\s+the\\s+next\\s+episode\\b"
            + "|next\\s+episode\\s*[:\\-\\u2013]|preview\\s*[:\\-\\u2013]"
            + "|(?:dans\\s+le\\s+|au\\s+)?prochain\\s+[e\\u00E9]pisode\\b|la\\s+suite\\s+dans\\b"
            + "|in\\s+der\\s+n[a\\u00E4]chsten\\s+folge\\b|n[a\\u00E4]chste\\s+folge\\b|vorschau\\s*[:\\-\\u2013]"
            + "|(?:en\\s+el\\s+)?pr[o\\u00F3]ximo\\s+episodio\\b|siguiente\\s+episodio\\b|adelanto\\s*[:\\-\\u2013]"
            + "|(?:no\\s+|cenas\\s+do\\s+)?pr[o\\u00F3]ximo\\s+epis[o\\u00F3]dio\\b|pr[e\\u00E9]via\\s*[:\\-\\u2013]"
            + "|(?:nel\\s+)?prossimo\\s+episodio\\b|(?:nella\\s+)?prossima\\s+puntata\\b|anteprima\\s*[:\\-\\u2013]"
            + "|в\\s+следующей\\s+серии\\b|следующая\\s+серия\\b|у\\s+наступному\\s+епізоді\\b|наступна\\s+серія\\b"
            + "|w\\s+nast[e\\u0119]pnym\\s+odcinku\\b|nast[e\\u0119]pny\\s+odcinek\\b"
            + "|次回予告|次回[\\s\\u3000:：、・「『]|予告[\\s\\u3000:：「『]"
            + "|下[一]?[集回][预預]告|다음\\s*화\\s*예고|다음\\s*이야기"
            + ")");

    /** Standalone short header/title-card triggers (must be <= 4 words on their line). */
    private static final Pattern SUB_PREVIEW_HEADER = Pattern.compile(
            "(?iu)^(?:next\\s+episode|preview|prochain\\s+[e\\u00E9]pisode|apercu|aper\\u00E7u"
            + "|vorschau|pr[o\\u00F3]ximo\\s+episodio|adelanto|pr[o\\u00F3]ximo\\s+epis[o\\u00F3]dio"
            + "|prossimo\\s+episodio|anteprima|превью|анонс|zapowied[z\\u017A]|次回予告|次回|予告|下集预告|下集預告|예고)$");

    /** Top-screen ASS positioning or episode-number title card immediately preceding the voiceover. */
    private static final Pattern SUB_TITLE_CARD = Pattern.compile(
            "(?iu)(?:\\{\\\\an[789]\\}|\\{\\\\pos\\(|^(?:episode\\s+\\d+|第[0-9０-９一二三四五六七八九十百]+話)\\b)");

    private static final Pattern SRT_VTT_TIME = Pattern.compile(
            "(?:(\\d{1,2}):)?(\\d{2}):(\\d{2})[,.](\\d{3})\\s*-->\\s*(?:(\\d{1,2}):)?(\\d{2}):(\\d{2})[,.](\\d{3})");

    private static final class TimedCue {
        final double startSec;
        final double endSec;
        final String rawText;

        TimedCue(double startSec, double endSec, String rawText) {
            this.startSec = startSec;
            this.endSec = endSec;
            this.rawText = rawText;
        }
    }

    /** True when a single cue text matches preview boilerplate and passes false-positive guards. */
    static boolean isPreviewBoilerplateCue(String rawCue) {
        if (rawCue == null || rawCue.isEmpty()) return false;
        if (rawCue.indexOf('\u266A') >= 0 || rawCue.indexOf('\u266B') >= 0) return false;
        String noTags = rawCue.replaceAll("\\{\\\\[^}]*\\}", "")
                .replaceAll("</?[a-zA-Z][^>]*>", "")
                .replace('\r', '\n').trim();
        if (noTags.isEmpty() || noTags.startsWith("#")) return false;
        String[] cueLines = noTags.split("\n");
        for (int i = 0; i < cueLines.length; i++) {
            String line = cueLines[i].trim();
            if (line.isEmpty()) continue;
            line = line.replaceFirst("^(?:[-\\u2013]\\s*)?(?:\\[[A-Z0-9 ]{2,20}\\]|[A-Z0-9 ]{2,20}:)\\s*", "").trim();
            if (line.isEmpty()) continue;
            if (SUB_PREVIEW_PREFIX.matcher(line).find()) {
                if (line.endsWith("?") && !line.toLowerCase(Locale.ROOT).startsWith("next time on")) {
                    continue;
                }
                return true;
            }
            String cleanHeader = line.replaceAll("^[\\s\"'\\u201C\\u201D\\u300C\\u300E\\(\\[:\\-]+|[\\s\"'\\u201C\\u201D\\u300D\\u300F\\)\\]:\\-.!]+$", "");
            if (SUB_PREVIEW_HEADER.matcher(cleanHeader).matches()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Parses SRT/VTT text into timed cues and finds the preview start timestamp.
     * Anchored strictly to >= creditsEndSec - 3.0s (when credits exist) and within the last 90s of runtime.
     */
    static double detectPreviewStartFromSubText(String body, double creditsEndSec, double runtimeSec) {
        if (body == null || body.isEmpty() || runtimeSec < 300.0) return -1.0;
        double minStart = creditsEndSec > 0
                ? Math.max(creditsEndSec - 3.0, runtimeSec - 90.0)
                : runtimeSec - 60.0;
        double maxStart = runtimeSec - 3.0;
        if (minStart >= maxStart) return -1.0;

        List<TimedCue> tailCues = new ArrayList<>();
        String norm = body.replace("\r\n", "\n").replace('\r', '\n');
        String[] blocks = norm.split("\n[ \\t\\u00A0]*\n");
        for (int b = 0; b < blocks.length; b++) {
            String block = blocks[b].trim();
            if (block.isEmpty()) continue;
            String[] blockLines = block.split("\n");
            int timeIdx = -1;
            Matcher tm = null;
            for (int i = 0; i < blockLines.length && i < 3; i++) {
                Matcher m = SRT_VTT_TIME.matcher(blockLines[i]);
                if (m.find()) {
                    timeIdx = i;
                    tm = m;
                    break;
                }
            }
            if (tm == null) continue;
            double start = parseHmsMs(tm.group(1), tm.group(2), tm.group(3), tm.group(4));
            double end = parseHmsMs(tm.group(5), tm.group(6), tm.group(7), tm.group(8));
            if (start < minStart - 5.0 || start > maxStart) continue;
            StringBuilder text = new StringBuilder();
            for (int i = timeIdx + 1; i < blockLines.length; i++) {
                String l = blockLines[i].trim();
                if (l.isEmpty()) continue;
                if (text.length() > 0) text.append('\n');
                text.append(l);
            }
            if (text.length() > 0) {
                tailCues.add(new TimedCue(start, end, text.toString()));
            }
        }

        for (int i = 0; i < tailCues.size(); i++) {
            TimedCue cue = tailCues.get(i);
            if (cue.startSec < minStart) continue;
            if (!isPreviewBoilerplateCue(cue.rawText)) continue;
            if (creditsEndSec > 0 && cue.startSec >= creditsEndSec - 1.5
                    && cue.startSec - creditsEndSec <= 5.0) {
                return creditsEndSec;
            }
            if (i > 0) {
                TimedCue prevCue = tailCues.get(i - 1);
                if (prevCue.startSec >= minStart && cue.startSec - prevCue.startSec <= 3.5
                        && SUB_TITLE_CARD.matcher(prevCue.rawText).find()) {
                    return Math.max(minStart, prevCue.startSec - 0.2);
                }
            }
            double floor = i > 0 ? Math.max(minStart, tailCues.get(i - 1).endSec) : minStart;
            return Math.max(floor, cue.startSec - 0.4);
        }
        return -1.0;
    }

    private static double parseHmsMs(String h, String m, String s, String ms) {
        return parseNumOrZero(h) * 3600.0 + parseNumOrZero(m) * 60.0
                + parseNumOrZero(s) + parseNumOrZero(ms) / 1000.0;
    }

    private static int parseNumOrZero(String v) {
        try {
            if (v == null || v.isEmpty()) return 0;
            return Integer.parseInt(v.trim());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Fetches the tail of an external .srt/.vtt URL: requests Range: bytes=-49152 first;
     * if the server returns 200 OK, keeps only a 48 KB rolling tail buffer
     * (capped at 512 KB total read) so memory and bandwidth stay minimal.
     */
    static String fetchSubtitleTail(String url) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "Stremio");
            conn.setRequestProperty("Range", "bytes=-49152");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return null;
            InputStream in = conn.getInputStream();
            if (in == null) return null;
            final int keepBytes = 49152;
            final int maxReadBytes = 524288;
            byte[] ring = new byte[keepBytes];
            int ringLen = 0;
            int totalRead = 0;
            byte[] buf = new byte[8192];
            int n;
            try {
                while ((n = in.read(buf)) != -1) {
                    totalRead += n;
                    if (n >= keepBytes) {
                        System.arraycopy(buf, n - keepBytes, ring, 0, keepBytes);
                        ringLen = keepBytes;
                    } else if (ringLen + n <= keepBytes) {
                        System.arraycopy(buf, 0, ring, ringLen, n);
                        ringLen += n;
                    } else {
                        int shift = (ringLen + n) - keepBytes;
                        System.arraycopy(ring, shift, ring, 0, ringLen - shift);
                        System.arraycopy(buf, 0, ring, ringLen - shift, n);
                        ringLen = keepBytes;
                    }
                    if (totalRead >= maxReadBytes) break;
                }
            } finally {
                try { in.close(); } catch (Throwable ignored) {}
            }
            if (ringLen <= 0) return null;
            return new String(ring, 0, ringLen, StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }

    /** Chapters whose NAME says opening/intro/recap/credits/preview: their exact start/end. */
    private static List<Segment> chapterSegments(List<MkvChapters.Chapter> chapters, boolean weak,
                                                 double fallbackRuntime, DebugLogger logger,
                                                 List<Segment> online) {
        List<Segment> out = new ArrayList<>();
        if (chapters == null || chapters.isEmpty()) return out;
        double runtime = fallbackRuntime > 0 ? fallbackRuntime : 0;
        for (MkvChapters.Chapter c : chapters) {
            if (c != null && c.end > runtime) runtime = c.end;
        }
        int n = chapters.size();
        Segment[] matched = new Segment[n];
        for (int i = 0; i < n; i++) {
            MkvChapters.Chapter chapter = chapters.get(i);
            if (chapter == null || chapter.name == null) continue;
            if (POST_CREDIT_NAME.matcher(chapter.name).find()) continue;
            // The final chapter often omits its end time: fall back to runtime so a
            // tail preview chapter (the usual preview position) survives.
            double end = chapter.end > chapter.start ? chapter.end
                    : (i == n - 1 && runtime > chapter.start ? runtime : chapter.end);
            double length = end - chapter.start;
            // A label, not a scene description ("Mike Takes His Leave of the Crew, Opening Credits").
            if (end <= 0 || CHAPTER_NOT.matcher(chapter.name).find()
                    || normTitle(chapterLabel(chapter.name)).split(" ").length > 4) continue;
            boolean intro = weak ? CHAPTER_WEAK_INTRO.matcher(chapter.name).find()
                    && !CHAPTER_INTRO.matcher(chapter.name).find() : CHAPTER_INTRO.matcher(chapter.name).find();
            // "Opening Credits" or an early "Credits" chapter is the start of the episode, not its end:
            // end credits must start in the back half (a cold-open credit roll after a long
            // prologue is not the outro).
            String lower = chapter.name.toLowerCase(Locale.ROOT);
            boolean allowCredits = !(lower.contains("opening") || lower.contains("main title"))
                    && (runtime <= 0 ? chapter.start >= 600.0 : chapter.start >= runtime * 0.50);
            if (intro && length >= 15 && length <= 240) {
                matched[i] = new Segment(chapter.start, end, "OP", "chapter \"" + chapter.name + "\"");
            } else if (!weak && CHAPTER_RECAP.matcher(chapter.name).find() && length >= 10 && length <= 360) {
                matched[i] = new Segment(chapter.start, end, "recap", "chapter \"" + chapter.name + "\"");
            } else if (!weak && allowCredits && creditsNameMatches(chapters, i, runtime, end, online)
                    && length >= 15 && length <= 480) {
                matched[i] = new Segment(chapter.start, end, "credits", "chapter \"" + chapter.name + "\"");
            } else if (!weak && allowCredits && length > 480 && runtime > 0 && chapter.start >= runtime * 0.80
                    && end >= runtime - 2.0 && creditsNameMatches(chapters, i, runtime, end, online)) {
                // A long end-credit roll that runs to the end of the file: the last 480 s of it.
                matched[i] = new Segment(end - 480.0, end, "credits",
                        "chapter \"" + chapter.name + "\" capped to last 480s");
                if (logger != null) {
                    logger.log("Long credits chapter \"" + chapter.name + "\" (" + fmt(length)
                            + "s) capped to its last 480s");
                }
            } else if (!weak && CHAPTER_PREVIEW.matcher(chapter.name).find() && length >= 5 && length <= 300) {
                if (PreviewTitle.isPurePreviewTitle(chapter.name)) {
                    matched[i] = new Segment(chapter.start, end, "preview", "chapter \"" + chapter.name + "\"");
                } else if (logger != null) {
                    logger.log("Chapter \"" + chapter.name + "\" has content besides the preview: not skipped as a preview");
                }
            }
            if (matched[i] == null && logger != null) {
                String kind = intro ? "OP"
                        : (!weak && CHAPTER_RECAP.matcher(chapter.name).find()) ? "recap"
                        : (!weak && allowCredits && creditsNameMatches(chapters, i, runtime, end, online)) ? "credits"
                        : (!weak && PreviewTitle.isPurePreviewTitle(chapter.name)) ? "preview" : null;
                if (kind != null) {
                    logger.log("Chapter dropped, " + kind + " length " + fmt(length)
                            + "s outside the caps: \"" + chapter.name + "\" " + fmt3(chapter.start)
                            + "-" + fmt3(end));
                }
                if (kind == null && !weak && length > 240.0 && runtime > 0 && chapter.start >= runtime * 0.80
                        && CHAPTER_CREDITS.matcher(chapter.name).find()
                        && "ending".equals(normTitle(chapterLabel(chapter.name)))) {
                    logger.log("Chapter not credits, \"Ending\" over the length limit: \"" + chapter.name + "\" "
                            + fmt3(chapter.start) + "-" + fmt3(end) + " length " + fmt(length) + "s limit 240s");
                }
            }
        }
        boolean[] ambiguous = new boolean[n];
        for (int i = 0; i + 1 < n; i++) {
            Segment a = matched[i];
            Segment b = matched[i + 1];
            if (a != null && b != null && a.label.equals(b.label)
                    && ("OP".equals(a.label) || "credits".equals(a.label))) {
                // A split label ("Ending" + "Ending 2", "OP" + "Opening"): contiguous within 2 s and still
                // inside the length cap together = one segment, not two ambiguous ones.
                double total = b.endSeconds - a.startSeconds;
                if (Math.abs(b.startSeconds - a.endSeconds) <= 2.0 && b.endSeconds > a.startSeconds
                        && total <= ("OP".equals(a.label) ? 240.0 : 480.0)) {
                    matched[i + 1] = new Segment(a.startSeconds, b.endSeconds, a.label,
                            "chapter \"" + chapters.get(i).name + "\" + \"" + chapters.get(i + 1).name + "\" merged");
                    matched[i] = null;
                    ambiguous[i + 1] = ambiguous[i]; // a pair that already conflicted with its left neighbour stays dropped
                    if (logger != null) {
                        logger.log("Adjacent chapters merged: \"" + chapters.get(i).name
                                + "\" + \"" + chapters.get(i + 1).name + "\" -> " + a.label + " "
                                + fmt3(a.startSeconds) + "-" + fmt3(b.endSeconds));
                    }
                    continue;
                }
                ambiguous[i] = true;
                ambiguous[i + 1] = true;
                if (logger != null) {
                    logger.log("Ambiguous chapters dropped: \"" + chapters.get(i).name
                            + "\" + \"" + chapters.get(i + 1).name + "\"");
                }
            }
        }
        for (int i = 0; i < n; i++) {
            if (matched[i] != null && !ambiguous[i]) {
                Segment clipped = clipPostCredit(matched[i], chapters);
                if (clipped != null) out.add(clipped);
            }
        }
        return out;
    }

    /**
     * CHAPTER_CREDITS match for chapter i. A narrative chapter literally named "Ending" is story unless
     * it starts in the last 20 %, runs at most 240 s, and (a credits segment from an online source starts
     * within 15 s of it, or the next chapter is a preview/next-episode chapter or a contiguous credits chapter, or it runs to the end of the file).
     */
    private static boolean creditsNameMatches(List<MkvChapters.Chapter> chapters, int i, double runtime,
                                              double end, List<Segment> online) {
        MkvChapters.Chapter chapter = chapters.get(i);
        if (!CHAPTER_CREDITS.matcher(chapter.name).find()) return false;
        if (!"ending".equals(normTitle(chapterLabel(chapter.name)))) return true;
        if (runtime <= 0 || chapter.start < runtime * 0.80 || end - chapter.start > 240.0) return false;
        if (online != null) {
            for (Segment o : online) {
                if (o != null && o.isCredits() && Math.abs(o.startSeconds - chapter.start) <= 15.0) return true;
            }
        }
        if (i + 1 < chapters.size()) {
            MkvChapters.Chapter next = chapters.get(i + 1);
            if (next != null && next.name != null && CHAPTER_PREVIEW.matcher(next.name).find()
                    && !POST_CREDIT_NAME.matcher(next.name).find()) return true;
            // "Ending" + "Ending 2": the first half of a split credit roll (merged in chapterSegments).
            if (next != null && next.name != null && CHAPTER_CREDITS.matcher(next.name).find()
                    && !POST_CREDIT_NAME.matcher(next.name).find()
                    && end - chapter.start <= 240.0 && (next.end > next.start ? next.end : runtime) - chapter.start <= 480.0
                    && Math.abs(next.start - end) <= 2.0) return true;
        }
        return i == chapters.size() - 1 || end >= runtime - 2.0;
    }

    /**
     * Credits/preview windows never reach into a post-credit-named chapter: cut at its start, dropped when it
     * starts inside one or under 5 s remain. Other labels and no overlap: the same object.
     */
    private static Segment clipPostCredit(Segment s, List<MkvChapters.Chapter> chapters) {
        if (s == null || (!s.isCredits() && !s.isPreview()) || chapters == null || chapters.isEmpty()) return s;
        double newEnd = s.endSeconds;
        for (MkvChapters.Chapter c : chapters) {
            if (c == null || c.name == null || !POST_CREDIT_NAME.matcher(c.name).find()) continue;
            double pe = c.end > c.start ? c.end : Double.MAX_VALUE;
            if (c.start < newEnd && pe > s.startSeconds) {
                if (c.start <= s.startSeconds) return null;
                newEnd = c.start;
            }
        }
        if (newEnd == s.endSeconds) return s;
        if (newEnd - s.startSeconds < 5.0) return null;
        return new Segment(s.startSeconds, newEnd, s.label, s.source + " clipped at post-credit chapter", false, s.groupDurationSeconds, s.buttonOnly, s.nullStart);
    }

    /**
     * A to-end segment (TheIntroDB sent a start with no end) gets the file runtime as its end.
     * Null while the runtime is not known yet (combine() runs again on every poll, so the segment
     * is held, never lost) and null when a guard rejects it: a start before 60% of the runtime, or
     * a group duration more than the AniSkip 8 s tolerance away from this file (a different cut
     * would put the start in the wrong place). The raw -1 end never passes this point.
     */
    private static Segment resolveToEnd(Segment s, double runtime, DebugLogger logger) {
        if (s == null || !s.toEnd) return s;
        if (runtime <= 0) {
            if (logger != null) {
                logger.log("To-end " + s.label + " held: runtime not known yet (start "
                        + fmt3(s.startSeconds) + "s, source " + s.source + ")");
            }
            return null;
        }
        if (s.groupDurationSeconds > 0
                && Math.abs(s.groupDurationSeconds - runtime) > ANISKIP_LENGTH_TOLERANCE_S) {
            if (logger != null) {
                logger.log("To-end " + s.label + " dropped: group duration " + fmt3(s.groupDurationSeconds)
                        + "s differs from runtime " + fmt3(runtime) + "s by more than "
                        + fmt(ANISKIP_LENGTH_TOLERANCE_S) + "s (start " + fmt3(s.startSeconds) + "s)");
            }
            return null;
        }
        if (s.startSeconds < runtime * 0.60) {
            if (logger != null) {
                logger.log("To-end " + s.label + " dropped: start " + fmt3(s.startSeconds)
                        + "s is before 60% of runtime " + fmt3(runtime) + "s");
            }
            return null;
        }
        if (runtime <= s.startSeconds) {
            if (logger != null) {
                logger.log("To-end " + s.label + " dropped: start " + fmt3(s.startSeconds)
                        + "s is not before runtime " + fmt3(runtime) + "s");
            }
            return null;
        }
        if (logger != null) {
            logger.log("To-end " + s.label + " resolved: " + fmt3(s.startSeconds) + "s -> "
                    + fmt3(runtime) + "s (runtime, group duration "
                    + (s.groupDurationSeconds > 0 ? fmt3(s.groupDurationSeconds) + "s" : "unknown") + ")");
        }
        return new Segment(s.startSeconds, runtime, s.label, s.source + " to-end",
                false, s.groupDurationSeconds, s.buttonOnly, s.nullStart);
    }

    /** True for a to-end segment resolveToEnd() rejects on a known runtime (unknown runtime = held, not rejected). */
    private static boolean guardDroppedToEnd(Segment s, double runtime) {
        return s != null && s.toEnd && runtime > 0 && resolveToEnd(s, runtime, null) == null;
    }

    /** An online post_credits marker sane enough to protect a scene with (a whole-episode entry is not). */
    private static boolean sanePostCredits(Segment post, double runtime) {
        if (post == null || !post.isPostCredits() || post.endSeconds <= post.startSeconds
                || post.endSeconds - post.startSeconds > 600.0) return false;
        // No runtime yet: protect nothing (like a held to-end segment); combine() re-checks
        // on every poll, so the marker activates as soon as the duration is known.
        if (runtime <= 0) return false;
        return post.startSeconds >= runtime * 0.50 && post.startSeconds < runtime;
    }

    /**
     * Credits/preview windows never reach into an IntroDB.app post_credits scene: cut at its start,
     * dropped when the segment starts inside it or under 5 s remain, like clipPostCredit. Applied
     * only when the scene starts before the end of the file and passes sanePostCredits; a scene that
     * does not overlap the segment leaves it untouched (the same object).
     */
    private static Segment clipAtPostCredits(Segment s, Segment post, double runtime) {
        if (s == null || (!s.isCredits() && !s.isPreview()) || !sanePostCredits(post, runtime)) return s;
        if (post.startSeconds < s.endSeconds && post.endSeconds > s.startSeconds) {
            if (post.startSeconds <= s.startSeconds) return null;
            if (post.startSeconds - s.startSeconds < 5.0) return null;
            return new Segment(s.startSeconds, post.startSeconds, s.label,
                    s.source + " clipped at IntroDB.app post_credits",
                    false, s.groupDurationSeconds, s.buttonOnly, s.nullStart);
        }
        return s;
    }

    /**
     * True for a device-measured source: the on-TV detector, the text scan, the
     * one-ahead stored result (including the theme backup), and ranges a merge
     * already moved onto those edges. Measured timestamps beat chapter boundaries,
     * so combine() never snaps them.
     */
    static boolean isDeviceMeasuredSource(String src) {
        if (src == null) return false;
        if (app.tikkamasalla.stremio.oneahead.OneAheadShow.isOneAhead(src)) return true;
        if (app.tikkamasalla.stremio.oneahead.EdgeMerge.isDetector(src)) return true;
        if (app.tikkamasalla.stremio.oneahead.EdgeMerge.isText(src)) return true;
        return src.contains("+detector-first") || src.contains("+text-start");
    }

    /**
     * Whether an inferred tail preview may be built (A7, CR-10). False when a text
     * result exists whose credits end was cut before the end of the file
     * (CreditsGuard saw story in the tail) and the preview card saw nothing:
     * the tail is story and no preview is inferred. Everything else infers as before.
     */
    static boolean allowInferredTailPreview(boolean hasTextResult, double textCreditsEnd,
                                            double textPreviewStart, double runtime) {
        if (hasTextResult && Double.isFinite(textCreditsEnd) && textCreditsEnd < runtime - 1.0
                && !Double.isFinite(textPreviewStart)) return false;
        return true;
    }

    /**
     * Whether an auto credits skip may chain through an adjacent preview into one
     * seek (A8, CR-10). Confirmed auto-previews (chapter, same-cut database, text
     * card, subtitle cue) chain; buttonOnly previews (different cut, tail-chapter,
     * post-ed-tail) never auto-chain, and neither do distant or non-preview ranges.
     */
    static boolean canChainPreview(Segment segment, Segment preview,
                                   boolean previewsEnabled, boolean manualMode) {
        if (segment == null || preview == null) return false;
        if (!segment.isCredits() || !preview.isPreview()) return false;
        if (preview.buttonOnly) return false;
        if (!previewsEnabled || manualMode) return false;
        return Math.abs(preview.startSeconds - segment.endSeconds) <= 1.5
                && preview.endSeconds > segment.endSeconds;
    }

    /**
     * An inferred tail preview (a generic last chapter or a short chapterless tail
     * past the credits): always a button, never auto-skipped, since no named chapter
     * or online source vouches for it.
     */
    static Segment inferredTailPreview(double start, double end, String source) {
        return new Segment(start, end, "preview", source, false, 0.0, true);
    }

    /**
     * Final post-credits invariant pass over the merged list (A4, CR-10). Later merges
     * (detector-first, edge-merge, text, lowest-source fill) can stretch a range back
     * over a protected scene, so every credits/preview range is re-clipped at
     * post-credit chapters and the IntroDB.app marker. A resumed credits span that
     * starts inside a protected scene but runs at least 10 s past its end is trimmed
     * forward to the scene end instead of dropped; anything else unclippable is
     * dropped. Ends by re-running the long-credits guard on final lengths.
     */
    static void enforcePostCreditInvariants(List<Segment> out, List<MkvChapters.Chapter> chapters,
                                            Segment post, double runtime, List<String> logs) {
        if (out == null) return;
        for (int i = 0; i < out.size(); i++) {
            Segment s = out.get(i);
            if (s == null || (!s.isCredits() && !s.isPreview())) continue;
            Segment cur = s;
            if (chapters != null) {
                for (boolean moved = true; moved && cur != null; ) {
                    moved = false;
                    for (MkvChapters.Chapter c : chapters) {
                        if (c == null || c.name == null || !POST_CREDIT_NAME.matcher(c.name).find()) continue;
                        double sceneEnd = c.end > c.start ? c.end : Double.MAX_VALUE;
                        Segment resumed = resumePastScene(cur, c.start, sceneEnd);
                        if (resumed != null) {
                            if (logs != null) logs.add("Resumed credits past post-credit chapter "
                                    + fmt3(cur.startSeconds) + "-" + fmt3(cur.endSeconds) + "s -> "
                                    + fmt3(resumed.startSeconds) + "-" + fmt3(resumed.endSeconds) + "s");
                            cur = resumed;
                            moved = true;
                            break;
                        }
                    }
                }
            }
            Segment clipped = clipPostCredit(cur, chapters);
            if (clipped == null) {
                if (logs != null) {
                    logs.add("Post-credit invariant dropped " + s.label + " "
                            + fmt3(s.startSeconds) + "-" + fmt3(s.endSeconds) + "s [" + s.source + "]");
                }
                out.remove(i--);
                continue;
            }
            boolean chapterWindow = clipped.source != null && clipped.source.startsWith("chapter ");
            Segment marked;
            if (!chapterWindow || (post != null && post.startSeconds > clipped.startSeconds
                    && !clipped.source.contains("clipped at post-credit chapter"))) {
                marked = clipAtPostCredits(clipped, post, runtime);
                if (marked == null && post != null && sanePostCredits(post, runtime)) {
                    Segment resumed = resumePastScene(clipped, post.startSeconds, post.endSeconds);
                    if (resumed != null) {
                        marked = resumed;
                        if (logs != null) {
                            logs.add("Resumed credits past IntroDB.app post_credits "
                                    + fmt3(clipped.startSeconds) + "-" + fmt3(clipped.endSeconds) + "s -> "
                                    + fmt3(resumed.startSeconds) + "-" + fmt3(resumed.endSeconds) + "s");
                        }
                    }
                }
            } else {
                marked = clipped;
            }
            if (marked == null) {
                if (logs != null) {
                    logs.add("Post-credit invariant dropped " + clipped.label + " "
                            + fmt3(clipped.startSeconds) + "-" + fmt3(clipped.endSeconds) + "s [" + clipped.source + "]");
                }
                out.remove(i--);
                continue;
            }
            if (marked != s) out.set(i, marked);
        }
        guardLongCredits(out, logs == null ? new ArrayList<String>() : logs);
    }

    /**
     * Trims a resumed credits span forward past a protected scene it starts inside of:
     * the scene itself keeps playing, the roll after it stays skippable. Null unless the
     * span starts at or inside [sceneStart, sceneEnd) and runs at least 10 s past the end.
     * Starts only move later, so this never swallows story.
     */
    private static Segment resumePastScene(Segment s, double sceneStart, double sceneEnd) {
        if (s == null || !s.isCredits()) return null;
        if (!(s.startSeconds >= sceneStart && s.startSeconds < sceneEnd)) return null;
        if (!(s.endSeconds - sceneEnd >= 10.0)) return null;
        return new Segment(sceneEnd, s.endSeconds, s.label, s.source + " resumed past post-credit scene",
                false, s.groupDurationSeconds, s.buttonOnly, s.nullStart);
    }

    /** True while the playhead is inside an IntroDB.app post_credits scene. */
    private static boolean inPostCredits(Segment post, double pos) {
        return post != null && pos >= post.startSeconds && pos < post.endSeconds;
    }

    /** Moves each end of an online window onto the nearest chapter boundary within 15 s. */
    private static Segment snap(Segment segment, List<MkvChapters.Chapter> chapters) {
        if (chapters == null || chapters.isEmpty()) return segment;
        double start = nearestBoundary(segment.startSeconds, chapters);
        double end = nearestBoundary(segment.endSeconds, chapters);
        // Both ends on boundaries with the same length = the OP is a chapter: snap both. A lone
        // nearby boundary is trusted only within 3 s (generic chapters also cut scenes near an OP).
        boolean both = start >= 0 && end >= 0
                && Math.abs((end - start) - (segment.endSeconds - segment.startSeconds)) <= 5.0;
        if (!both) {
            if (start >= 0 && Math.abs(start - segment.startSeconds) > 3.0) start = -1;
            if (end >= 0 && Math.abs(end - segment.endSeconds) > 3.0) end = -1;
        }
        if (start < 0 && end < 0) return segment;
        double newStart = start >= 0 ? start : segment.startSeconds;
        double newEnd = end >= 0 ? end : segment.endSeconds;
        // A credits window must never stretch into post-credits story on a generic
        // chapter boundary: its end moves later by at most 3.0 s, even when both ends
        // sit on boundaries (the OP both-ends rule above stays intact).
        if (segment.isCredits() && newEnd - segment.endSeconds > 3.0) {
            newEnd = segment.endSeconds;
            end = -1;
        }
        if (newEnd - newStart < 10) return segment;
        return new Segment(newStart, newEnd, segment.label, segment.source + " snapped to chapters ("
                + (start >= 0 ? "start " + fmt3(start - segment.startSeconds) + "s" : "start not snapped") + ", "
                + (end >= 0 ? "end " + fmt3(end - segment.endSeconds) + "s" : "end not snapped") + ")",
                false, segment.groupDurationSeconds, segment.buttonOnly, segment.nullStart);
    }

    static boolean alignsBothEndsToChapters(double start, double end, List<MkvChapters.Chapter> chapters) {
        if (chapters == null || chapters.isEmpty() || end <= start) return false;
        double cs = nearestBoundary(start, chapters);
        double ce = nearestBoundary(end, chapters);
        return cs >= 0 && ce >= 0 && Math.abs((ce - cs) - (end - start)) <= 5.0;
    }

    private static double nearestBoundary(double time, List<MkvChapters.Chapter> chapters) {
        double best = -1;
        for (MkvChapters.Chapter chapter : chapters) {
            for (double boundary : new double[]{chapter.start, chapter.end}) {
                if (boundary < 0 || Math.abs(boundary - time) > 15.0) continue;
                if (best < 0 || Math.abs(boundary - time) < Math.abs(best - time)) best = boundary;
            }
        }
        return best;
    }

    private static List<Object> diarySegs(List<Segment> list) {
        List<Object> out = new ArrayList<>();
        if (list != null) for (Segment s : list) out.add(PlaybackDiary.seg(s.label, s.startSeconds, s.endSeconds, s.source));
        return out;
    }

    private static final class Segment {
        final double startSeconds;
        final double endSeconds;
        /** "OP", "recap", "credits", "preview" or "post_credits" (protected, never skippable). */
        final String label;
        final String source;
        /** TheIntroDB sent no end: runs to the end of the file; endSeconds is -1 until combine() resolves it. */
        final boolean toEnd;
        /** TheIntroDB group_duration_ms in seconds (details=true), 0 when unknown. */
        final double groupDurationSeconds;
        /** Zero-start conflict with another family: show as a button, never auto-skip. */
        final boolean buttonOnly;
        /** TheIntroDB sent no start and the 0:00 reading is not trusted yet: button-only
         * until another database corroborates it (see nullStartShortTrusted). */
        final boolean nullStart;

        Segment(double startSeconds, double endSeconds, String label, String source) {
            this(startSeconds, endSeconds, label, source, false, 0.0);
        }

        Segment(double startSeconds, double endSeconds, String label, String source,
                boolean toEnd, double groupDurationSeconds) {
            this(startSeconds, endSeconds, label, source, toEnd, groupDurationSeconds, false);
        }

        Segment(double startSeconds, double endSeconds, String label, String source,
                boolean toEnd, double groupDurationSeconds, boolean buttonOnly) {
            this(startSeconds, endSeconds, label, source, toEnd, groupDurationSeconds, buttonOnly, false);
        }

        Segment(double startSeconds, double endSeconds, String label, String source,
                boolean toEnd, double groupDurationSeconds, boolean buttonOnly, boolean nullStart) {
            this.startSeconds = startSeconds;
            this.endSeconds = endSeconds;
            this.label = label;
            this.source = source;
            this.toEnd = toEnd;
            this.groupDurationSeconds = groupDurationSeconds;
            this.buttonOnly = buttonOnly;
            this.nullStart = nullStart;
        }

        /** The corroborated copy: the unknown-start reason is gone, so that button
         * clears; a button set for another reason (different cut, zero conflict,
         * long credits: nullStart already false) stays a button. */
        Segment trustedCopy() {
            return new Segment(startSeconds, endSeconds, label, source, toEnd,
                    groupDurationSeconds, buttonOnly && !nullStart, false);
        }

        /** The same segment ending earlier; button-only stays as it was. */
        Segment endingAt(double end) {
            // A credits window cut short counts by its final length: a button that was only there because the
            // window was too long goes away once it is short enough; any other reason for the button stays.
            boolean wasLong = InnerBounds.longOnlineCredits(isCredits(), source, endSeconds - startSeconds);
            boolean stillLong = InnerBounds.longOnlineCredits(isCredits(), source, end - startSeconds);
            return new Segment(startSeconds, end, label, source, false, groupDurationSeconds, buttonOnly && (!wasLong || stillLong), nullStart);
        }

        Segment buttonOnlyCopy() {
            return new Segment(startSeconds, endSeconds, label, source, toEnd,
                    groupDurationSeconds, true, nullStart);
        }

        /** A demoted segment of the same type overlapping this one, or null. */
        Segment buttonOnlyOverlapIn(java.util.List<Segment> raws) {
            if (raws == null) return null;
            for (Segment raw : raws) {
                if (raw.buttonOnly && label.equals(raw.label)
                        && Math.min(endSeconds, raw.endSeconds)
                                - Math.max(startSeconds, raw.startSeconds) > 0.0) return raw;
            }
            return null;
        }

        /** The other-family segment this one zero-conflicts with, or null. */
        Segment zeroConflictIn(java.util.List<Segment> raws) {
            if (raws == null) return null;
            for (Segment raw : raws) {
                if (raw != this && label.equals(raw.label) && InnerBounds.zeroConflict(
                        startSeconds, endSeconds, source,
                        raw.startSeconds, raw.endSeconds, raw.source)) return raw;
            }
            return null;
        }

        boolean isPostCredits() {
            return "post_credits".equals(label);
        }

        boolean isRecap() {
            return "recap".equals(label);
        }

        boolean isCredits() {
            return "credits".equals(label);
        }

        boolean isPreview() {
            return "preview".equals(label);
        }

        /**
         * A preview only guessed (tail after the credits with or without a generic last chapter, subtitle or
         * live cue): no chapter name and no online source says so. Follows the preview setting:
         * auto-skips in Auto when previews are on, shows a button in Manual.
         * Sources may carry a suffix (" clipped at post-credit chapter").
         */
        boolean inferred() {
            return isPreview() && source != null
                    && (source.startsWith("post-ed-tail") || source.startsWith("tail-chapter")
                    || source.startsWith("subtitle-cue") || source.startsWith("live-cue"));
        }

        String key() {
            return label + "@" + startSeconds + "-" + endSeconds;
        }

        String buttonText() {
            if (isRecap()) return "Skip Recap";
            if (isCredits()) return "Skip Credits";
            if (isPreview()) return "Skip Preview";
            return "Skip Intro";
        }

        String skippedText() {
            if (isRecap()) return "Recap skipped";
            if (isCredits()) return "Credits skipped";
            if (isPreview()) return "Preview skipped";
            return "Intro skipped";
        }
    }

    private static final class MediaInfo {
        final String title;
        final int season;
        final int episode;
        final String imdbId;
        final String key;
        final String snapshot;
        final String debug;

        MediaInfo(String title, int season, int episode, String imdbId, String key, String snapshot, String debug) {
            this.title = title;
            this.season = season;
            this.episode = episode;
            this.imdbId = imdbId;
            this.key = key;
            this.snapshot = snapshot;
            this.debug = debug;
        }

        boolean ready() {
            return title.length() > 0 && episode > 0;
        }
    }

    private static MediaInfo mediaInfoFor(SkipPlayer player, View playerView, String[] presetStremioId) {
        SkipPlayer.MediaHint hint = player.mediaHint();
        SkipPlayer.Meta playerMetadata = hint.playerMeta;
        SkipPlayer.Meta itemMetadata = hint.itemMeta;

        List<String> titleCandidates = new ArrayList<>();
        List<String> episodeCandidates = new ArrayList<>();

        addMetadataCandidates(playerMetadata, titleCandidates, episodeCandidates);
        addMetadataCandidates(itemMetadata, titleCandidates, episodeCandidates);

        if (hint.hasItem) {
            addTitleCandidate(titleCandidates, hint.mediaId);
            addEpisodeCandidate(episodeCandidates, hint.mediaId);
            try {
                addUriCandidates(Uri.parse(hint.mediaId), titleCandidates, episodeCandidates);
            } catch (Exception ignored) {
                // The media id is not necessarily a URI.
            }
        }
        if (hint.hasLocal) {
            addUriCandidates(hint.uri, titleCandidates, episodeCandidates);
            addObjectCandidates(hint.tag, titleCandidates, episodeCandidates);
        }
        if (hint.hasRequest) {
            addUriCandidates(hint.requestUri, titleCandidates, episodeCandidates);
            addTitleCandidate(titleCandidates, hint.requestSearchQuery);
            addEpisodeCandidate(episodeCandidates, hint.requestSearchQuery);
            addBundleCandidates(hint.requestExtras, titleCandidates, episodeCandidates);
        }

        if (playerView != null) {
            addTitleCandidate(titleCandidates, text(playerView.getContentDescription()));
            addObjectCandidates(playerView.getTag(), titleCandidates, episodeCandidates);
            View parent = playerView.getParent() instanceof View
                    ? (View) playerView.getParent() : null;
            if (parent != null) {
                addTitleCandidate(titleCandidates, text(parent.getContentDescription()));
                addObjectCandidates(parent.getTag(), titleCandidates, episodeCandidates);
            }
        }

        String[] stremioId = presetStremioId != null ? presetStremioId : stremioVideoId(playerView);
        int vidEpisode = stremioId == null ? 0 : parseInt(stremioId[2]);
        int[] metaSxE = metadataSeasonEpisode(playerMetadata, itemMetadata);
        String fastTitle = firstTitle(titleCandidates);
        int fastEpisode = vidEpisode > 0 ? vidEpisode
                : metaSxE[1] > 0 ? metaSxE[1] : firstEpisode(episodeCandidates);

        // Only walk the player object graph via reflection when fast metadata did not yield
        // both a usable title and an episode number.
        StringBuilder reflective = new StringBuilder();
        if (fastTitle.length() == 0 || fastEpisode <= 0) {
            List<String> reflectedTitles = new ArrayList<>();
            List<String> reflectedEpisodes = new ArrayList<>();
            Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
            if (hint.reflectionRoots != null) {
                for (Object root : hint.reflectionRoots) {
                    collectReflectiveCandidates(root, reflectedTitles, reflectedEpisodes, reflective, 0, visited);
                }
            }
            titleCandidates.addAll(reflectedTitles);
            episodeCandidates.addAll(reflectedEpisodes);
        }

        String title = fastTitle.length() > 0 ? fastTitle : firstTitle(titleCandidates);
        int episode = fastEpisode > 0 ? fastEpisode : firstEpisode(episodeCandidates);
        if (episode == 0) {
            episode = fallbackTrackNumber(playerMetadata, itemMetadata);
        }
        String id = !hint.hasItem ? "" : safe(hint.mediaId);
        String uri = !hint.hasLocal || hint.uri == null ? "" : safe(hint.uri.toString());
        int season = vidEpisode > 0 ? parseInt(stremioId[1]) : metaSxE[1] > 0 ? metaSxE[0] : 0;
        String seasonSource = vidEpisode > 0 ? "Stremio video id"
                : metaSxE[1] > 0 ? "Stremio title (SxxEyy)" : "";
        if (season == 0 && metaSxE[1] == 0 && vidEpisode == 0) {
            // Path only: a CDN host such as "s4.example.com" must not read as season 4.
            season = seasonFromText(!hint.hasLocal || hint.uri == null ? "" : safe(hint.uri.getPath()));
            if (season > 0) seasonSource = "decoded URI / file name";
        }
        if (season == 0 && metaSxE[1] == 0) {
            season = seasonFromText(id);
            if (season > 0) seasonSource = "mediaId";
        }
        String imdbId = stremioId != null ? stremioId[0]
                : firstImdbId(id, uri, titleCandidates, episodeCandidates);
        String identity = id.length() > 0 ? id : uri;
        String key = title + "|S" + season + "E" + episode + "|" + identity;
        String snapshot = key + "|" + describeMetadata(playerMetadata) + "|" +
                describeMetadata(itemMetadata) + "|" + uri + "|" + describeObject(!hint.hasLocal ? null : hint.tag);

        StringBuilder debug = new StringBuilder();
        debug.append("Title: ").append(title.length() == 0 ? "<not found>" : title).append('\n');
        debug.append("Season: ").append(season > 0 ? season : "<not found>").append('\n');
        if (seasonSource.length() > 0) {
            debug.append("Season source: ").append(seasonSource).append('\n');
        }
        debug.append("Episode: ").append(episode > 0 ? episode : "<not found>").append('\n');
        debug.append("IMDb id: ").append(imdbId.length() == 0 ? "<not found>" : imdbId)
                .append(stremioId != null ? " (Stremio video id)" : "").append('\n');
        debug.append("Key: ").append(key).append('\n');
        appendMediaDebug(debug, hint, playerView);
        if (reflective.length() > 0) {
            debug.append("Stremio reflection:\n").append(clip(reflective.toString()));
        }
        return new MediaInfo(title, season, episode, imdbId, key, snapshot, debug.toString());
    }

    private static String firstImdbId(String id, String uri, List<String> titles, List<String> episodes) {
        List<String> haystacks = new ArrayList<>();
        haystacks.add(safe(id));
        haystacks.add(safe(uri));
        haystacks.addAll(titles);
        haystacks.addAll(episodes);
        for (String haystack : haystacks) {
            Matcher matcher = IMDB_ID.matcher(haystack);
            if (matcher.find()) return matcher.group(1).toLowerCase(Locale.US);
        }
        return "";
    }

    private static int[] metadataSeasonEpisode(SkipPlayer.Meta first, SkipPlayer.Meta second) {
        for (SkipPlayer.Meta metadata : new SkipPlayer.Meta[]{first, second}) {
            if (metadata == null) continue;
            for (String value : new String[]{text(metadata.title), text(metadata.displayTitle)}) {
                Matcher matcher = META_SEASON_EPISODE.matcher(value);
                if (matcher.find()) {
                    return new int[]{parseInt(matcher.group(1)), parseInt(matcher.group(2))};
                }
            }
        }
        return new int[]{0, 0};
    }

    private static void addMetadataCandidates(SkipPlayer.Meta metadata,
                                              List<String> titles,
                                              List<String> episodes) {
        if (metadata == null) return;
        addTitleCandidate(titles, text(metadata.title));
        addTitleCandidate(titles, text(metadata.displayTitle));
        addTitleCandidate(titles, text(metadata.albumTitle));
        addTitleCandidate(titles, text(metadata.albumArtist));
        addTitleCandidate(titles, text(metadata.artist));
        addStructuredTitleCandidate(titles, text(metadata.description));
        addStructuredTitleCandidate(titles, text(metadata.subtitle));
        addBundleCandidates(metadata.extras, titles, episodes);
    }

    private static void addBundleCandidates(Bundle bundle,
                                             List<String> titles,
                                             List<String> episodes) {
        if (bundle == null) return;
        for (String key : bundle.keySet()) {
            Object value;
            try {
                value = bundle.get(key);
            } catch (Exception ignored) {
                continue;
            }
            String lower = key == null ? "" : key.toLowerCase(Locale.US);
            if (isTitleKey(lower)) addTitleCandidate(titles, describeObject(value));
            if (isEpisodeKey(lower)) addEpisodeCandidate(episodes, describeObject(value));
            if (value instanceof Bundle) addBundleCandidates((Bundle) value, titles, episodes);
        }
    }

    private static void addObjectCandidates(Object value,
                                             List<String> titles,
                                             List<String> episodes) {
        if (value == null) return;
        if (value instanceof Bundle) {
            addBundleCandidates((Bundle) value, titles, episodes);
        }
        String raw = describeObject(value);
        addStructuredTitleCandidate(titles, raw);
        addEpisodeCandidate(episodes, raw);
    }

    /** The player fragment that owns the view (androidx FragmentManager.findFragment), or null. */
    private static Object playerFragment(View view) throws Exception {
        if (view == null || !view.isAttachedToWindow()) return null;
        Class<?> manager = Class.forName("androidx.fragment.app.FragmentManager", false,
                view.getContext().getClassLoader());
        return manager.getMethod("findFragment", View.class).invoke(null, view);
    }

    /** The fragment's raw videoId argument ("tt1844624:13:1", "tt0133093", "kitsu:46474:3"), "" when unreadable. */
    private static String rawVideoId(View view) {
        if (view instanceof PortHooks.PortHost) return PortHooks.streamId().trim();
        try {
            Object fragment = playerFragment(view);
            if (fragment == null) return "";
            Object args = fragment.getClass().getMethod("getArguments").invoke(fragment);
            if (!(args instanceof Bundle)) return "";
            String videoId = safe(((Bundle) args).getString("videoId"));
            if (videoId.length() == 0) videoId = safe(((Bundle) args).getString("id"));
            return videoId.trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * {raw videoId, Stremio meta type} of the playing item, "" for what cannot be read. The type is
     * PlayerFragment.getViewModel().getState().getValue().getMetaItem().getType(), the chain
     * ExternalProgress.captureExternal() reads ("movie", "series", ...).
     */
    private static String[] stremioKindSignals(View view) {
        if (view instanceof PortHooks.PortHost) {
            return new String[]{PortHooks.streamId().trim(), PortHooks.metaType().trim()};
        }
        String type = "";
        try {
            Object fragment = playerFragment(view);
            Object model = fragment == null ? null : callGetter(fragment, "getViewModel");
            Object flow = model == null ? null : callGetter(model, "getState");
            Object state = flow == null ? null : callGetter(flow, "getValue");
            Object meta = state == null ? null : callGetter(state, "getMetaItem");
            type = meta == null ? "" : safe(String.valueOf(callGetter(meta, "getType")));
        } catch (Throwable ignored) {
        }
        return new String[]{rawVideoId(view), "null".equals(type) ? "" : type.trim()};
    }

    private static Object callGetter(Object target, String name) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                java.lang.reflect.Method method = type.getDeclaredMethod(name);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException(target.getClass().getName() + "." + name);
    }

    /**
     * {"series" | "movie" | "unknown", reason}. The video id and the meta type each vote; a bare
     * "tt.." / "kitsu:ID" / "tmdb:ID" is a movie, an id with an episode part a series. They must agree.
     * With neither readable, a season and an episode from the title are enough for "series".
     * Everything else (no vote, or conflicting votes) is "unknown": the caller does not skip.
     */
    static String[] classifyKind(String videoId, String metaType, int season, int episode) {
        String id = safe(videoId).trim().toLowerCase(Locale.US);
        String type = safe(metaType).trim().toLowerCase(Locale.US);
        String byId = VIDEO_ID_SERIES.matcher(id).matches() ? "series" : VIDEO_ID_MOVIE.matcher(id).matches() ? "movie" : "";
        String byType = type.contains("movie") || type.contains("film") ? "movie"
                : type.equals("series") || type.equals("show") || type.equals("anime") ? "series" : "";
        if (byId.length() > 0 && byType.length() > 0 && !byId.equals(byType)) {
            return new String[]{"unknown", "id says " + byId + ", type says " + byType};
        }
        if (byId.length() > 0) return new String[]{byId, byType.length() > 0 ? "id and type agree" : "from id"};
        if (byType.length() > 0) return new String[]{byType, "from type"};
        if (id.length() == 0 && type.length() == 0 && season > 0 && episode > 0) {
            return new String[]{"series", "from title S" + season + "E" + episode};
        }
        return new String[]{"unknown", "no usable movie/series signal"};
    }

    /**
     * IMDb id (or "kitsu:ID"), season and episode of the playing item as Stremio itself knows them: the
     * player fragment's videoId ("tt1844624:13:1", "kitsu:46474:3"). Null when it is unreadable or
     * has no episode part.
     */
    private static String[] stremioVideoId(View view) {
        try {
            if (view == null || !view.isAttachedToWindow()) return null;
            if (sysprop("debug.aniskip.noid")) return null; // test switch: force the Cinemeta fallback
            Matcher matcher = STREMIO_VIDEO_ID.matcher(rawVideoId(view));
            if (!matcher.find()) return null;
            if (matcher.group(4) != null) {
                return new String[]{"kitsu:" + matcher.group(4), "0", matcher.group(5)};
            }
            return new String[]{safe(matcher.group(1)),
                    matcher.group(2) == null ? "0" : matcher.group(2),
                    matcher.group(3) == null ? "0" : matcher.group(3)};
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void addUriCandidates(Uri uri,
                                         List<String> titles,
                                         List<String> episodes) {
        if (uri == null) return;
        String[] queryKeys = new String[]{
                "title", "name", "series", "show", "anime", "mediaTitle",
                "torrent_name", "torrentName", "filename", "file_name", "fileName"
        };
        for (String key : queryKeys) addTitleCandidate(titles, uri.getQueryParameter(key));
        String[] episodeKeys = new String[]{
                "episode", "episodeNumber", "ep", "number", "episode_index", "episodeIndex",
                "torrent_name", "torrentName", "filename", "file_name", "fileName"
        };
        for (String key : episodeKeys) addEpisodeCandidate(episodes, uri.getQueryParameter(key));

        List<String> path = uri.getPathSegments();
        for (int i = 0; i < path.size(); i++) {
            String segment = decode(path.get(i));
            // A bare number is a torrent file index (/<hash>/<file>/6/...), never an episode.
            if (segment.matches("\\d{1,4}")) continue;
            int episode = episodeFromText(segment);
            if (episode > 0) {
                addEpisodeCandidate(episodes, segment);
                if (i > 0) addTitleCandidate(titles, path.get(i - 1));
            }
        }
    }

    private static void addTitleCandidate(List<String> candidates, String value) {
        if (value != null && value.trim().length() > 0) candidates.add(value.trim());
    }

    private static void addEpisodeCandidate(List<String> candidates, String value) {
        if (value != null && value.trim().length() > 0) candidates.add(value.trim());
    }

    private static void addStructuredTitleCandidate(List<String> candidates, String value) {
        String title = structuredTitle(value);
        if (title.length() > 0) candidates.add(title);
    }

    static String firstTitleForTest(List<String> candidates) {
        return firstTitle(candidates);
    }

    private static String firstTitle(List<String> candidates) {
        String demoted = "";
        for (String candidate : candidates) {
            String structured = structuredTitle(candidate);
            String cleaned = cleanTitle(structured.length() > 0 ? structured : candidate);
            if (!isUsableTitle(cleaned)) continue;
            if (!isStreamLabelTitle(cleaned)) return cleaned;
            if (demoted.isEmpty()) demoted = cleaned;
        }
        return demoted;
    }

    private static String structuredTitle(String value) {
        String raw = safe(value);
        if (raw.length() == 0) return "";
        try {
            if (raw.startsWith("{") && raw.endsWith("}")) {
                JSONObject object = new JSONObject(raw);
                String[] keys = new String[]{
                        "title", "name", "series", "show", "anime", "mediaTitle",
                        "torrent_name", "torrentName", "filename", "file_name", "fileName"
                };
                for (String key : keys) {
                    String result = object.optString(key, "");
                    if (result.length() > 0) return result;
                }
                for (String key : new String[]{"meta", "media", "item", "metadata"}) {
                    JSONObject nested = object.optJSONObject(key);
                    String result = structuredTitle(nested == null ? "" : nested.toString());
                    if (result.length() > 0) return result;
                }
            }
        } catch (Exception ignored) {
            // Try the key=value/data-class form below.
        }
        Matcher matcher = STRUCTURED_TITLE.matcher(raw);
        return matcher.find() ? safe(matcher.group(1)) : "";
    }

    private static String cleanTitle(String value) {
        String result = decode(value);
        result = result.replaceAll("(?i)^(?:\\[[^\\]]+\\]\\s*)+", "");
        result = result.replaceAll("(?i)\\.(?:mkv|mp4|webm|m3u8)$", "");
        result = result.replaceAll("(?i)\\s*\\[[^\\]]*(?:\\d{3,4}p|webrip|web-dl|bluray|h264|x264|aac|sub|dub)[^\\]]*\\]\\s*$", "");
        result = result.replaceAll("(?i)(?:[ ._-]+)(?:S\\d{1,2}[ ._-]*E\\d{1,4}|episode[ ._-]*\\d{1,4}|ep[ ._-]*\\d{1,4}).*$", "");
        result = result.replaceAll("(?i)(?:[ ._-]+)(?:episode|ep)[ ._-]*\\d{1,4}.*$", "");
        result = result.replaceAll("[._-]+", " ").trim();
        return result.replaceAll("\\s{2,}", " ").trim();
    }

    private static boolean isUsableTitle(String value) {
        if (value == null || value.length() < 2 || value.length() > 160) return false;
        if (value.matches("(?i)^(episode|ep|e|stream|video|media|watch|play|source|cdn|hls|dash|file|download|unknown)[ ._-]*\\d*$")) return false;
        if (value.matches("\\d{1,4}") || value.matches("[0-9a-fA-F]{20,}")) return false;
        if (!value.matches(".*\\p{L}.*")) return false;
        if (value.contains("://") || value.contains("\\\\")
                || value.startsWith("/") || value.endsWith("/")
                || value.indexOf('/') != value.lastIndexOf('/')) return false;
        return true;
    }

    private static int firstEpisode(List<String> candidates) {
        for (String candidate : candidates) {
            int episode = episodeFromText(candidate);
            if (episode > 0) return episode;
        }
        return 0;
    }

    private static int fallbackTrackNumber(SkipPlayer.Meta first, SkipPlayer.Meta second) {
        Integer firstTrack = first == null ? null : first.trackNumber;
        if (firstTrack != null && firstTrack > 0) return firstTrack;
        Integer secondTrack = second == null ? null : second.trackNumber;
        return secondTrack == null ? 0 : Math.max(secondTrack, 0);
    }

    private static int episodeFromText(String value) {
        String raw = decode(value);
        if (raw.length() == 0) return 0;
        try {
            if (raw.startsWith("{") && raw.endsWith("}")) {
                JSONObject object = new JSONObject(raw);
                for (String key : new String[]{
                        "episode", "episodeNumber", "ep", "number", "episode_index", "episodeIndex"
                }) {
                    int result = object.optInt(key, 0);
                    if (result > 0) return result;
                }
            }
        } catch (Exception ignored) {
            // Continue with textual patterns.
        }
        Matcher matcher = SEASON_EPISODE.matcher(raw);
        boolean found = matcher.find();
        if (!found) {
            matcher = EPISODE.matcher(raw);
            found = matcher.find();
        }
        if (found) {
            try {
                String g = matcher.group(1) != null ? matcher.group(1)
                        : (matcher.groupCount() >= 2 ? matcher.group(2) : null);
                return g == null ? 0 : Integer.parseInt(g);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return raw.matches("\\d{1,4}") ? parseInt(raw) : 0;
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static void collectReflectiveCandidates(Object value,
                                                    List<String> titles,
                                                    List<String> episodes,
                                                    StringBuilder debug,
                                                    int depth,
                                                    Set<Object> visited) {
        if (value == null || depth > 2 || visited.contains(value)) return;
        Class<?> type = value.getClass();
        if (type.isPrimitive() || type == String.class || type.isEnum()) return;
        visited.add(value);
        if (value instanceof Bundle) {
            addBundleCandidates((Bundle) value, titles, episodes);
            return;
        }
        Field[] fields;
        try {
            fields = type.getDeclaredFields();
        } catch (Throwable ignored) {
            return;
        }
        for (Field field : fields) {
            String name = field.getName();
            String lower = name.toLowerCase(Locale.US);
            if (!isInterestingField(lower)) continue;
            try {
                field.setAccessible(true);
                Object fieldValue = field.get(value);
                if (fieldValue == null) continue;
                String printable = describeObject(fieldValue);
                if (isTitleKey(lower)) addTitleCandidate(titles, printable);
                if (isEpisodeKey(lower)) addEpisodeCandidate(episodes, printable);
                if (debug.length() < 5000) {
                    debug.append(name).append('=').append(clip(printable)).append('\n');
                }
                if (depth < 2 && (lower.contains("media") || lower.contains("meta") ||
                        lower.contains("item") || lower.contains("stream") || lower.contains("tag") ||
                        lower.contains("request") || lower.contains("config") || lower.contains("player") ||
                        lower.contains("delegate") || lower.contains("backend") || lower.contains("engine") ||
                        lower.contains("state") || lower.contains("current") || lower.contains("impl"))) {
                    collectReflectiveCandidates(fieldValue, titles, episodes, debug,
                            depth + 1, visited);
                }
            } catch (Throwable ignored) {
                // Some framework fields cannot be accessed; continue with the others.
            }
        }
    }

    private static boolean isInterestingField(String name) {
        return isTitleKey(name) || isEpisodeKey(name) || name.contains("media") ||
                name.contains("meta") || name.contains("item") || name.contains("stream") ||
                name.contains("request") || name.contains("config") || name.contains("tag") ||
                name.contains("player") || name.contains("delegate") || name.contains("backend") ||
                name.contains("engine") || name.contains("state") || name.contains("current") ||
                name.contains("impl") || name.equals("url") || name.equals("uri");
    }

    private static boolean isTitleKey(String name) {
        return name.contains("title") || name.equals("name") || name.contains("series") ||
                name.contains("show") || name.contains("anime") || name.contains("torrentname") ||
                name.contains("filename");
    }

    private static boolean isEpisodeKey(String name) {
        return name.contains("episode") || name.equals("ep") || name.contains("episodenumber") ||
                name.contains("tracknumber") || name.equals("number") || name.contains("seasonepisode");
    }

    private static void appendMediaDebug(StringBuilder debug,
                                         SkipPlayer.MediaHint hint,
                                         View playerView) {
        debug.append("Player metadata: ").append(describeMetadata(hint.playerMeta)).append('\n');
        debug.append("Item metadata: ").append(describeMetadata(hint.itemMeta)).append('\n');
        if (hint.hasItem) {
            debug.append("mediaId: ").append(safe(hint.mediaId)).append('\n');
        }
        if (hint.hasLocal) {
            debug.append("URI: ").append(hint.uri == null ? "" : hint.uri).append('\n');
            debug.append("mimeType: ").append(safe(hint.mimeType)).append('\n');
            debug.append("customCacheKey: ").append(safe(hint.customCacheKey)).append('\n');
            debug.append("tag: ").append(clip(describeObject(hint.tag))).append('\n');
        }
        if (hint.hasRequest) {
            debug.append("request.mediaUri: ").append(hint.requestUri == null ? "" : hint.requestUri).append('\n');
            debug.append("request.searchQuery: ").append(safe(hint.requestSearchQuery)).append('\n');
            debug.append("request.extras: ").append(clip(bundleToText(hint.requestExtras))).append('\n');
        }
        if (playerView != null) {
            debug.append("view.contentDescription: ").append(text(playerView.getContentDescription())).append('\n');
            debug.append("view.tag: ").append(clip(describeObject(playerView.getTag()))).append('\n');
        }
    }

    private static String describeMetadata(SkipPlayer.Meta metadata) {
        if (metadata == null) return "<null>";
        return "title=" + clip(text(metadata.title)) +
                ", displayTitle=" + clip(text(metadata.displayTitle)) +
                ", albumTitle=" + clip(text(metadata.albumTitle)) +
                ", artist=" + clip(text(metadata.artist)) +
                ", subtitle=" + clip(text(metadata.subtitle)) +
                ", description=" + clip(text(metadata.description)) +
                ", trackNumber=" + metadata.trackNumber +
                ", extras=" + clip(bundleToText(metadata.extras));
    }

    private static String describeObject(Object value) {
        if (value == null) return "<null>";
        if (value instanceof Bundle) return bundleToText((Bundle) value);
        try {
            return String.valueOf(value);
        } catch (Throwable error) {
            return "<" + value.getClass().getName() + ">";
        }
    }

    private static String bundleToText(Bundle bundle) {
        if (bundle == null) return "<null>";
        StringBuilder result = new StringBuilder("{");
        for (String key : bundle.keySet()) {
            if (result.length() > 1) result.append(", ");
            Object value;
            try {
                value = bundle.get(key);
            } catch (Exception error) {
                value = "<error>";
            }
            result.append(key).append('=').append(describeObject(value));
            if (result.length() > 4000) {
                result.append("...");
                break;
            }
        }
        return result.append('}').toString();
    }

    private interface DebugLogger {
        void log(String message);
    }

    /**
     * Cinemeta genres say whether the show is an anime. Asked before AniList, so a live-action
     * show costs no AniList query (and no 429 refetches). Only ANIME / NOT_ANIME are cached.
     */
    /** SP-218: true only when every listed country token is Japan (a US+Japan non-Animation co-prod is live-action). */
    private static boolean isSoleJapanCountry(String country) {
        if (country == null) return false;
        String[] parts = country.split("[,;/]");
        int nonEmpty = 0;
        for (String raw : parts) {
            String tok = raw.trim();
            if (tok.isEmpty()) continue;
            nonEmpty++;
            if (!"japan".equalsIgnoreCase(tok)) return false;
        }
        return nonEmpty > 0;
    }

    static String cachedAnimeName(String imdbId) {
        String n = imdbId == null ? null : ANIME_NAME_CACHE.get(imdbId);
        return n == null ? "" : n;
    }

    static int animeEvidenceFromMetaForTest(String imdbId, JSONObject meta) {
        return animeEvidenceFromMeta(imdbId, meta, QUIET);
    }

    private static int animeEvidenceFromMeta(String imdbId, JSONObject meta, DebugLogger logger) {
        if (meta == null) return EVIDENCE_UNKNOWN;
        String metaName = meta.isNull("name") ? "" : safe(meta.optString("name", "")).trim();
        if (metaName.length() > 0 && imdbId != null) ANIME_NAME_CACHE.put(imdbId, metaName);
        int metaYear = parseStartYear(meta.optString("releaseInfo", ""));
        if (metaYear <= 0) metaYear = parseStartYear(meta.optString("year", ""));
        if (metaYear > 0 && imdbId != null) ANIME_YEAR_CACHE.put(imdbId, metaYear);
        if (imdbId != null) {
            int[] counts = seasonCountsOf(meta);
            if (counts != null) SEASON_EPS_CACHE.put(imdbId, counts);
        }
        JSONArray genres = meta.optJSONArray("genres");
        boolean any = genres != null && genres.length() > 0;
        for (int i = 0; any && i < genres.length(); i++) {
            String genre = genres.optString(i, "").toLowerCase(Locale.US);
            if (genre.contains("animation") || genre.contains("anime")) {
                if (imdbId != null) ANIME_EVIDENCE_CACHE.put(imdbId, EVIDENCE_ANIME);
                logger.log("Cinemeta: " + imdbId + " genres " + genres + " -> anime");
                return EVIDENCE_ANIME;
            }
        }
        String country = meta.isNull("country") ? "" : safe(meta.optString("country", "")).trim();
        if (any && country.length() > 0 && !isSoleJapanCountry(country)) {
            if (imdbId != null) ANIME_EVIDENCE_CACHE.put(imdbId, EVIDENCE_NOT_ANIME);
            logger.log("Cinemeta: " + imdbId + " genres " + genres + " country "
                    + country + " -> not an anime");
            return EVIDENCE_NOT_ANIME;
        }
        return EVIDENCE_UNKNOWN;
    }

    private static int animeEvidence(String imdbId, DebugLogger logger) {
        Integer cached = ANIME_EVIDENCE_CACHE.get(imdbId);
        if (cached != null) return cached;
        Long previous = DEADLINE_MS.get();
        try {
            // A slow Cinemeta must not eat the AniSkip budget: 4 s at most for this call.
            long limit = SystemClock.uptimeMillis() + 4000L;
            DEADLINE_MS.set(previous == null ? limit : Math.min(previous, limit));
            JSONObject meta = new JSONObject(request("GET", CINEMETA_META_SERIES_URL + imdbId + ".json", null,
                    logger)).optJSONObject("meta");
            return animeEvidenceFromMeta(imdbId, meta, logger);
        } catch (Exception error) {
            logger.log("Cinemeta: anime evidence unavailable: " + error.getClass().getSimpleName());
        } finally {
            if (previous == null) DEADLINE_MS.remove();
            else DEADLINE_MS.set(previous);
        }
        return EVIDENCE_UNKNOWN;
    }

    /**
     * For the theme features: {MAL id, episode within that MAL entry} the AniSkip lookup
     * chose for this exact episode, or null when it has not (or not yet) chosen one.
     * Read-only; the lookup itself is the only writer, so no second search ever runs.
     */
    public static int[] cachedThemeIds(String imdbId, int season, int episode) {
        if (imdbId == null || season < 1 || episode < 1) return null;
        int[] hit = THEME_MAL_CACHE.get(imdbId + "|" + season + "|" + episode);
        return hit == null ? null : new int[]{hit[0], hit[1]};
    }

    /**
     * Shares resolved theme ids with the :oneahead worker process (its bridge
     * cache is always empty). Runs on the resolving thread: fetchAniSkip runs
     * on the NETWORK pool, never the main thread. Never throws; the file is
     * optional, this process still serves its in-memory cache.
     */
    private static java.io.File oneAheadStoreDir(android.content.Context ctx) {
        android.content.Context appCtx = ctx.getApplicationContext();
        android.content.Context eff = appCtx != null ? appCtx : ctx;
        java.io.File dir = new java.io.File(eff.getFilesDir(), "oneahead");
        try {
            app.tikkamasalla.stremio.oneahead.OneAheadAndroid.configureGuardDir(eff, dir);
        } catch (Throwable ignored) {
        }
        return dir;
    }

    private static int cachedAnimeYear(String imdbId) {
        Integer y = imdbId == null ? null : ANIME_YEAR_CACHE.get(imdbId);
        return y == null ? 0 : y;
    }

    private static void shareThemeIds(android.content.Context ctx, String imdbId, int season, int episode,
            int malId, int themeEpisode) {
        try {
            java.io.File themesDir = new java.io.File(
                    new java.io.File(ctx.getApplicationContext().getFilesDir(), "oneahead"), "themes");
            app.tikkamasalla.stremio.oneahead.OneAheadThemes.shareThemeIds(
                    themesDir, imdbId, season, episode, malId, themeEpisode);
        } catch (Throwable ignored) {
            // The worker just stays uncertain for this episode, as before.
        }
    }

    /**
     * Shares the anime verdict with the :oneahead worker process (whose bridge
     * cache is always empty) via themes/anime-meta.json. Runs on the resolving
     * thread: fetchAniSkip runs on the NETWORK pool, never the main thread.
     * Never throws: the file is optional, this process still serves its in-memory cache.
     * Only resolved verdicts are shared (never unknown: a transient failure must not
     * poison the file for later episodes).
     */
    private static void shareAnimeKnown(android.content.Context ctx, String imdbId, boolean anime) {
        try {
            if (ctx == null || imdbId == null) return;
            java.io.File themesDir = new java.io.File(
                    new java.io.File(ctx.getApplicationContext().getFilesDir(), "oneahead"), "themes");
            app.tikkamasalla.stremio.oneahead.OneAheadThemes.noteAnimeKnown(themesDir, imdbId, anime);
        } catch (Throwable ignored) {
            // The worker just stays uncertain for this episode, as before.
        }
    }

    /**
     * SP-322b: a second anime entry whose songs the theme features should also listen for: the one a release group's
     * season numbering points at when it differs from Stremio's (AnimeMap.releaseOrder). {mal, episode} or null.
     * The built-in map only (no network, no context); the heard song decides which entry the file holds.
     */
    public static int[] releaseOrderThemeIds(String imdbId, int season, int episode) {
        try {
            return isImdbId(imdbId) ? AnimeMap.releaseOrder(null, imdbId, season, episode) : null;
        } catch (Throwable bad) {
            return null;
        }
    }

    /** True when Cinemeta evidence or the loaded anime id map (SP-322) already proved this IMDb show is an anime. */
    public static boolean themeAnimeKnown(String imdbId) {
        Integer e = imdbId == null ? null : ANIME_EVIDENCE_CACHE.get(imdbId);
        return (e != null && e == EVIDENCE_ANIME) || AnimeMap.knowsLoaded(imdbId); // SP-322: map-listed = anime
    }

    /**
     * SP-188: {MAL id, episode within that MAL entry} for this episode, resolved exactly as fetchAniSkip resolves
     * them (same evidence check, same search, same caches and shared files) but without asking AniSkip for times.
     * Null = not an anime, a special, or nothing certain found. A cached answer is returned without a search.
     */
    /**
     * SP-322: {MAL id, episode within that entry} of a Stremio episode, layered so no single site breaks it:
     * (1) the anime id map (AnimeMap, no network); (2) Cinemeta's anime gate, which never blocks a show the
     * map lists; (3) the AniList search, its sequel chain lined up with Cinemeta's season layout.
     * {0, episode} = nothing certain; null = Cinemeta says not an anime (the verdict is already shared).
     */
    private static int[] sp322AnimeIds(android.content.Context ctx, String imdbId, String title, int season,
                                       int episode, DebugLogger logger) throws Exception {
        boolean hasImdb = isImdbId(imdbId);
        if (hasImdb) {
            int[] hit = AnimeMap.lookup(ctx, imdbId, season, episode);
            if (hit != null) {
                logger.log("Anime map: S" + season + "E" + episode + " -> MAL " + hit[0] + " episode " + hit[1]);
                shareAnimeKnown(ctx, imdbId, true);
                return new int[]{hit[0], hit[1]};
            }
        }
        int evidence = hasImdb ? animeEvidence(imdbId, logger) : EVIDENCE_UNKNOWN;
        if (evidence != EVIDENCE_ANIME && hasImdb && AnimeMap.knows(ctx, imdbId)) {
            logger.log("Anime map lists " + imdbId + " (season " + season + " not placed): anime, AniList decides");
            evidence = EVIDENCE_ANIME;
        }
        if (evidence == EVIDENCE_ANIME) shareAnimeKnown(ctx, imdbId, true);
        if (evidence == EVIDENCE_NOT_ANIME) {
            shareAnimeKnown(ctx, imdbId, false);
            return null;
        }
        if (isKitsuId(imdbId)) return new int[]{kitsuMalId(ctx, imdbId, logger), episode};
        return resolveMalIdWithFallbacks(title, hasImdb ? cachedAnimeName(imdbId) : "", "", season, episode,
                evidence, hasImdb ? cachedAnimeYear(imdbId) : 0, hasImdb ? SEASON_EPS_CACHE.get(imdbId) : null,
                logger);
    }

    /** SP-322: episodes per regular season from a Cinemeta meta (index 0 = season 1), null when it lists none. */
    static int[] seasonCountsOf(JSONObject meta) {
        JSONArray videos = meta == null ? null : meta.optJSONArray("videos");
        int[] counts = new int[0];
        for (int i = 0; videos != null && i < videos.length(); i++) {
            JSONObject v = videos.optJSONObject(i);
            int s = v == null ? 0 : v.optInt("season", 0);
            if (s < 1 || s > 200 || v.optInt("episode", v.optInt("number", 0)) < 1) continue;
            if (s > counts.length) counts = java.util.Arrays.copyOf(counts, s);
            counts[s - 1]++;
        }
        return counts.length == 0 ? null : counts;
    }

    private static int[] sp188ThemeIds(android.content.Context ctx, String imdbId, String title, int season,
                                       int episode, DebugLogger logger) {
        try {
            boolean hasImdb = isImdbId(imdbId);
            if (episode < 1 || (!hasImdb && (title == null || title.length() == 0))) return null;
            if (hasImdb && season == 0) return null;
            int[] hit = hasImdb ? cachedThemeIds(imdbId, season, episode) : null;
            if (hit != null && hit[0] > 0) return hit;
            int[] mapped = sp322AnimeIds(ctx, imdbId, title, season, episode, logger);
            if (mapped == null) return null;
            int malId = mapped[0];
            if (malId <= 0) return null;
            THEME_MAL_CACHE.put(imdbId + "|" + season + "|" + episode, new int[]{malId, mapped[1]});
            shareThemeIds(ctx, imdbId, season, episode, malId, mapped[1]);
            shareAnimeKnown(ctx, imdbId, true);
            return new int[]{malId, mapped[1]};
        } catch (Throwable bad) {
            return null;
        }
    }
    /** SP-196: episodes whose anime id was already asked for from the stream list (one lookup per episode and process). */
    private static final java.util.Set<String> SP196_ASKED =
            java.util.Collections.synchronizedSet(new java.util.HashSet<String>());
    /** SP-196: the id lookup's own lines are not needed here. */
    private static final DebugLogger SP196_QUIET = new DebugLogger() {
        @Override
        public void log(String message) {
        }
    };

    /**
     * SP-196: the early theme-song fetch of SP-188 starts when the stream list of an episode opens, not when the
     * player opens. TV 12-06 (never-seen anime whose opening begins in the first second): the fetch takes 15-16 s
     * and began about 4 s before the first picture, so the song was in hand 7-12 s after it and the skip 12-25 s
     * after it; the stream list knows the episode about 10 s before the pick. Here only the anime id is resolved
     * (the same search and caches as SP-188's lookup, no AniSkip request) and ThemeLiveStage.sp188Prewarm is
     * called: once per episode, into the store's caches only. The player's own call later finds the episode
     * already tried. A list lookup that answers after the viewer moved to another episode or movie is stale and
     * ignored (review 2). Called on every list update until the title is known.
     */
    public static void sp196ScreenSong(final android.content.Context ctx, final String videoId, final String title) {
        try {
            if (ctx == null || videoId == null || videoId.length() == 0) return;
            app.tikkamasalla.stremio.oneahead.ThemeLiveStage.sp196Mark(videoId); // (review 2/3) supersedes any older list even before title hydrates
            if (title == null || title.length() == 0) return;
            if (!app.tikkamasalla.stremio.oneahead.ThemeLiveStage.sp188On()) return;
            final String[] p = videoId.split(":");
            if (p.length != 3 || !isImdbId(p[0])) return;
            final int season, episode;
            try {
                season = Integer.parseInt(p[1]);
                episode = Integer.parseInt(p[2]);
            } catch (NumberFormatException notAnEpisode) {
                return;
            }
            if (!IntroSkipPrefs.isEnabled(ctx) || !IntroSkipPrefs.isOneAheadEnabled(ctx)
                    || !IntroSkipPrefs.isAnimeEnabled(ctx)) return; // (review 2) the anime switch, as in the player
            if (SP196_ASKED.size() > 64) SP196_ASKED.clear();
            if (!SP196_ASKED.add(videoId)) return;
            SubPrefetch.fetchForRecapAsync(ctx, videoId);
            final long t0 = SystemClock.uptimeMillis();
            NETWORK.execute(new Runnable() {
                @Override
                public void run() {
                    beginSource(ANISKIP_BUDGET_MS);
                    try {
                        int[] ids = sp188ThemeIds(ctx, p[0], title, season, episode, SP196_QUIET);
                        try {
                            Log.i("IntroSkip", "sp196 screen id vid=" + videoId + " mal=" + (ids == null ? 0 : ids[0])
                                    + " ms=" + (SystemClock.uptimeMillis() - t0));
                        } catch (Throwable ignored) {
                            // log only
                        }
                        if (ids == null || ids[0] <= 0) {
                            if (p[0] != null && p[0].startsWith("tt")
                                    && app.tikkamasalla.stremio.oneahead.ThemeLiveStage.sp196Fresh(videoId)) {
                                app.tikkamasalla.stremio.oneahead.OneAheadThemes.sp309PrewarmScreen(ctx, p[0], videoId);
                            }
                            return;
                        }
                        if (!app.tikkamasalla.stremio.oneahead.ThemeLiveStage.sp196Fresh(videoId)) { // (review 2) viewer moved on
                            try { Log.i("IntroSkip", "sp196 stale vid=" + videoId); } catch (Throwable ignored) { /* log only */ }
                            return;
                        }
                        app.tikkamasalla.stremio.oneahead.ThemeLiveStage.sp188Prewarm(
                                oneAheadStoreDir(ctx), videoId, ids[0], ids[1]);
                    } catch (Throwable ignored) {
                        // The player's own lookup does it later, as before.
                    } finally {
                        endSource();
                    }
                }
            });
        } catch (Throwable ignored) {
            // The player's own lookup does it later, as before.
        }
    }


    /** Skip data looked up while the previous episode played (NextPrep); taken by the next episode's startFetch. */
    private static final class PreSkips {
        final List<Segment> ani;
        final List<Segment> intro;
        final List<Segment> introRaw;
        final long length;
        final boolean anime;

        PreSkips(List<Segment> ani, List<Segment> intro, List<Segment> introRaw, long length, boolean anime) {
            this.ani = ani;
            this.intro = intro;
            this.introRaw = introRaw;
            this.length = length;
            this.anime = anime;
        }
    }

    private static final Map<String, PreSkips> PRE_SKIPS = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Set<String> PRE_SKIPS_INFLIGHT = java.util.Collections.newSetFromMap(
            new java.util.concurrent.ConcurrentHashMap<String, Boolean>());

    private static String preSkipsKey(String imdbId, String title, int season, int episode) {
        return safe(imdbId) + "|" + safe(title) + "|" + season + "|" + episode;
    }

    /** Tells the one-ahead trigger the next episode's lookup finished (failures count as nothing found). */
    private static void oneAheadLookupDone(android.content.Context ctx, String nextVideoId,
                                           List<Segment> ani, List<Segment> intro,
                                           String curId, String curUrl, long curLengthSec) {
        oneAheadLookupDone(ctx, nextVideoId, ani, intro, curId, curUrl, curLengthSec, false);
    }

    /** NEXT-1: {@code failed}: a source did not answer; the trigger hears "nothing known" (OneAheadTrigger.onLookupFailed). */
    private static void oneAheadLookupDone(android.content.Context ctx, String nextVideoId,
                                           List<Segment> ani, List<Segment> intro,
                                           String curId, String curUrl, long curLengthSec, boolean failed) {
        try {
            if (ctx == null || nextVideoId == null || nextVideoId.length() == 0
                    || (!IntroSkipPrefs.isOneAheadEnabled(ctx) && !IntroSkipPrefs.isBorrowEnabled(ctx) && !IntroSkipPrefs.isCreditsTextEnabled(ctx))) return;
            boolean hasIntro = false, hasCredits = false;
            boolean trustedIntro = false, trustedCredits = false;
            for (List<Segment> list : new List[]{ani, intro}) {
                if (list == null) continue;
                for (Segment s : list) {
                    boolean trusted = InnerBounds.trustedGateSource(s.source);
                    if (s.isCredits()) { hasCredits = true; if (trusted) trustedCredits = true; }
                    else if (!s.isRecap() && !s.isPreview() && !s.isPostCredits()) { hasIntro = true; if (trusted) trustedIntro = true; }
                }
            }
            String[] audio = selectedAudio(sessionForCur(curId, curUrl));
            String source = app.tikkamasalla.stremio.oneahead.demux.TrackChooser.SELECTED;
            if (audio[0].length() > 0) {
                lastAudio = audio;
            } else if (lastAudio != null) {
                // Not readable now: the language the previous episode played (the chooser tries the default flag first).
                audio = lastAudio;
                source = app.tikkamasalla.stremio.oneahead.demux.TrackChooser.PREVIOUS;
            } else {
                source = app.tikkamasalla.stremio.oneahead.demux.TrackChooser.UNKNOWN;
            }
            Log.i("OneAhead", "playing audio " + (audio[0].length() > 0 ? audio[0] + "/" + audio[1] + "ch" : "-")
                    + " src=" + source + " vid=" + (curId == null ? "" : curId));
            if (failed) app.tikkamasalla.stremio.oneahead.OneAheadTrigger.onLookupFailed(
                    ctx, nextVideoId, hasIntro, hasCredits, trustedIntro, trustedCredits, curId, curUrl, curLengthSec,
                    audio[0], audio.length > 1 ? Integer.parseInt("0" + audio[1]) : 0, source);
            else app.tikkamasalla.stremio.oneahead.OneAheadTrigger.onLookupDone(
                    ctx, nextVideoId, hasIntro, hasCredits, trustedIntro, trustedCredits, curId, curUrl, curLengthSec,
                    audio[0], audio.length > 1 ? Integer.parseInt("0" + audio[1]) : 0, source);
        } catch (Throwable ignored) {
            // One-ahead is optional.
        }
    }

    /** The session whose player holds curUrl (the file playing now); null when none matches. */
    static Session sessionForCur(String curId, String curUrl) {
        try {
            String want = curUrl == null ? "" : curUrl.trim();
            synchronized (SESSIONS) {
                for (Session s : SESSIONS.values()) {
                    if (s == null || s.player == null) continue;
                    try {
                        android.net.Uri u = s.player.mediaUri();
                        String have = u == null ? "" : String.valueOf(u).trim();
                        if (!want.isEmpty() ? want.equals(have) : curId != null && curId.equals(s.curVideoId())) return s;
                    } catch (Throwable next) { /* another session */ }
                }
            }
        } catch (Throwable ignored) {
            // No session scan: the job reads the cheapest track, as before.
        }
        return null;
    }

    /** Last audio (language, channels) read off a player: what the previous episode played. */
    private static volatile String[] lastAudio;
    /** Item key of the last audio read, so a new item never inherits a previous item's cache. */
    private static volatile String lastAudioKey = "";

    /** A media change drops the remembered audio choice: it belongs to the previous item. */
    private static void clearLastAudio() {
        lastAudio = null;
        lastAudioKey = "";
    }

    /** Item key of the last "playing audio read" line: that line logs at most once per playback item. */
    private static volatile String lastAudioReadLogKey = "";
    /** Last best-effort off-main audio refresh post, to rate-limit the main-thread re-read. */
    private static volatile long lastAudioAsyncPostMs;

    /** Log the "playing audio read" line at most once per key; the key is the playback item. */
    private static synchronized boolean claimAudioReadLog(String key) {
        if (key == null) key = "";
        if (key.equals(lastAudioReadLogKey)) return false;
        lastAudioReadLogKey = key;
        return true;
    }

    /** Best-effort playback item key for the log guard; "" when nothing is known. */
    private static String audioItemKey(Session s) {
        try {
            String id = s == null ? "" : s.curVideoId();
            String url = "";
            try {
                android.net.Uri u = s == null || s.player == null ? null : s.player.mediaUri();
                if (u != null) url = String.valueOf(u);
            } catch (Throwable ignored) { /* key only */ }
            if ((id == null || id.isEmpty()) && url.isEmpty()) return "";
            return (id == null ? "" : id) + "|" + url;
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Language (ISO 639-2) and channels of the player's selected audio track; "" when unreadable. No hearing.
     *  The player is touched on the main (application) thread only: off the main thread this returns the
     *  cached last read (never touches the player, never posts, never waits) and best-effort schedules one
     *  main-thread refresh. Callers: liveEarIdentityMainThread (main), oneAheadLookupDone (NETWORK pool). */
    static String[] selectedAudio(Session s) {
        try {
            Looper main = Looper.getMainLooper();
            if (main != null && Looper.myLooper() != main) {
                if (s == null || s.closed) return new String[]{"", "0"};
                String[] cached = lastAudio;
                if (cached != null && cached.length >= 2 && cached[0] != null && cached[0].length() > 0) {
                    return new String[]{cached[0], cached.length > 1 ? cached[1] : "0"};
                }
                postAudioRefreshAsync(s);
                return new String[]{"", "0"};
            }
        } catch (Throwable ignored) { /* fall through to the direct read */ }
        return selectedAudioMainThread(s);
    }

    /** Best-effort one main-thread re-read for off-main callers (oneAhead lookup); at most once per 5 s. */
    private static void postAudioRefreshAsync(final Session s) {
        try {
            long t = System.currentTimeMillis();
            if (t - lastAudioAsyncPostMs < 5_000L) return;
            lastAudioAsyncPostMs = t;
            MAIN.post(new Runnable() {
                @Override public void run() {
                    try { selectedAudioMainThread(s); } catch (Throwable ignored) { }
                }
            });
        } catch (Throwable ignored) { /* best effort only */ }
    }

    /** Direct player read; call only on the main (application) thread. Updates the lastAudio cache. */
    static String[] selectedAudioMainThread(Session s) {
        String[] none = new String[]{"", "0"};
        String itemKey = audioItemKey(s);
        try {
            if (s == null || s.closed || s.player == null) {
                if (claimAudioReadLog(itemKey + "|no-session")) {
                    try { android.util.Log.i("OneAhead", "playing audio read: tracks=0 selected=none lang=none via=no-session"); } catch (Throwable ignored) { }
                }
                return none;
            }
            if (!itemKey.isEmpty() && !lastAudioKey.isEmpty() && !itemKey.equals(lastAudioKey)) clearLastAudio();
            SkipPlayer.MediaHint hint = s.player.mediaHint();
            Object[] roots = hint == null ? null : hint.reflectionRoots;
            // Compose builds: the engine is the app's ExoPlayer wrapper, itself a Media3 Player.
            if (roots == null && s.player instanceof PortSkipPlayer) roots = new Object[]{((PortSkipPlayer) s.player).engine()};
            if (roots == null) {
                if (claimAudioReadLog(itemKey + "|no-roots")) {
                    try { android.util.Log.i("OneAhead", "playing audio read: tracks=0 selected=none lang=none via=no-roots"); } catch (Throwable ignored) { }
                }
                return none;
            }
            String[] out = readAudio(roots);
            if (out != null && out.length >= 2 && out[0] != null && out[0].length() > 0) {
                lastAudio = out;
                lastAudioKey = itemKey;
            }
            return out == null ? none : out;
        } catch (Throwable fail) {
            if (claimAudioReadLog(itemKey + "|exception")) {
                try { android.util.Log.i("OneAhead", "playing audio read: tracks=0 selected=none lang=none via=exception"
                        + " cls=" + fail.getClass().getName() + " msg=" + fail.getMessage()); } catch (Throwable ignored2) { }
            }
            return none;
        }
    }

    /** Retained fail-soft: post the read to the application thread and wait. No in-repo caller reaches
     *  this off the main thread after the live-ear fix (selectedAudio fans out by thread first). */
    private static String[] onPlayerThread(final Object[] roots) throws InterruptedException {
        android.os.Looper looper = null;
        for (Object root : roots) {
            if (root == null) continue;
            try {
                java.lang.reflect.Method m = findPublicMethod(root.getClass(), "getApplicationLooper");
                if (m == null) continue;
                looper = (android.os.Looper) m.invoke(root);
                if (looper != null) break;
            } catch (Throwable next) { /* another root */ }
        }
        if (looper == null) looper = Looper.getMainLooper();
        if (Looper.myLooper() == looper) return readAudio(roots);
        final String[][] out = new String[1][];
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        new Handler(looper).post(new Runnable() {
            @Override
            public void run() {
                try { out[0] = readAudio(roots); } finally { done.countDown(); }
            }
        });
        done.await(2, java.util.concurrent.TimeUnit.SECONDS);
        return out[0] == null ? new String[]{"", "0"} : out[0];
    }

    /** The selected audio of the first root that answers; reflection only, no Android. */
    static String[] readAudio(Object[] roots) {
        String[] none = new String[]{"", "0"};
        try {
            int audioTracks = 0, selectedIdx = -1;
            String selectedLang = "";
            for (Object root : roots) {
                if (root == null) continue;
                try {
                    // AU-14: Media3SkipPlayer places MediaItem beside Player in reflectionRoots; skip
                    // roots that do not expose getCurrentTracks() instead of tripping NoSuchMethodException.
                    java.lang.reflect.Method tracksMethod = findPublicMethod(root.getClass(), "getCurrentTracks");
                    if (tracksMethod == null) continue;
                    Object tracks = tracksMethod.invoke(root);
                    if (tracks == null) continue;
                    // The groups come back as a Guava ImmutableList whose concrete class is package-private: go through java.util.List.
                    java.util.List<?> gs = (java.util.List<?>) callPublic(tracks, "getGroups");
                    int n = gs.size();
                    for (int i = 0; i < n; i++) {
                        Object g = gs.get(i);
                        int type;
                        try { type = (Integer) callPublic(g, "getType"); }
                        catch (Throwable noType) { continue; }
                        if (type != 1 /* C.TRACK_TYPE_AUDIO (2 is video) */) continue;
                        int len = (Integer) g.getClass().getField("length").get(g);
                        java.lang.reflect.Method fmt = publicMethod(g.getClass(), "getTrackFormat", int.class);
                        java.lang.reflect.Method sel = publicMethod(g.getClass(), "isTrackSelected", int.class);
                        for (int j = 0; j < len; j++) {
                            int thisIdx = audioTracks++;
                            if (!Boolean.TRUE.equals(sel.invoke(g, j))) continue;
                            selectedIdx = thisIdx;
                            Object f = fmt.invoke(g, j);
                            if (f == null) {
                                audioReadDebug(audioTracks, -1, "", roots);
                                return none;
                            }
                            Object langObj = f.getClass().getField("language").get(f);
                            String lang = langObj == null ? "" : langObj.toString();
                            int ch = 0;
                            try { ch = (Integer) f.getClass().getField("channelCount").get(f); }
                            catch (Throwable noChannels) { /* left 0 */ }
                            if (lang == null || lang.length() == 0 || "und".equals(lang)) {
                                audioReadDebug(audioTracks, -1, "", roots);
                                return none;
                            }
                            selectedLang = TrackMemory.lang3(lang);
                            String[] out = new String[]{selectedLang, String.valueOf(ch), String.valueOf(audioTracks)};
                            audioReadDebug(audioTracks, selectedIdx, selectedLang, roots);
                            return out;
                        }
                    }
                } catch (Throwable next) {
                    logAudioReadOnce(root, next);
                }
            }
            audioReadDebug(audioTracks, selectedIdx, selectedLang, roots);
        } catch (Throwable ignored) {
            // Unknown player: the job reads the cheapest track, as before.
            audioReadDebug(0, -1, "", roots);
        }
        return none;
    }

    /**
     * Raw language tags of every audio track of the session's player (empty when unreadable).
     * Main thread only (the same player touch as {@link #readAudio}); the poll runs there.
     * Undetermined tags ride along; the PK-15 decision normalises them to unknown.
     */
    static java.util.List<String> allAudioLangs(Session s) {
        if (s == null || s.closed || s.player == null) return new java.util.ArrayList<String>();
        try {
            SkipPlayer.MediaHint hint = s.player.mediaHint();
            Object[] roots = hint == null ? null : hint.reflectionRoots;
            if (roots == null && s.player instanceof PortSkipPlayer) roots = new Object[]{((PortSkipPlayer) s.player).engine()};
            return allAudioLangs(roots);
        } catch (Throwable ignored) {
            return new java.util.ArrayList<String>();
        }
    }

    static java.util.List<String> allAudioLangs(Object[] roots) {
        java.util.List<String> out = new java.util.ArrayList<String>();
        if (roots == null) return out;
        try {
            for (Object root : roots) {
                if (root == null) continue;
                try {
                    java.lang.reflect.Method tracksMethod = findPublicMethod(root.getClass(), "getCurrentTracks");
                    if (tracksMethod == null) continue;
                    Object tracks = tracksMethod.invoke(root);
                    if (tracks == null) continue;
                    java.util.List<?> gs = (java.util.List<?>) callPublic(tracks, "getGroups");
                    int n = gs.size();
                    for (int i = 0; i < n; i++) {
                        Object g = gs.get(i);
                        int type;
                        try { type = (Integer) callPublic(g, "getType"); }
                        catch (Throwable noType) { continue; }
                        if (type != 1 /* C.TRACK_TYPE_AUDIO */) continue;
                        int len = (Integer) g.getClass().getField("length").get(g);
                        java.lang.reflect.Method fmt = publicMethod(g.getClass(), "getTrackFormat", int.class);
                        for (int j = 0; j < len; j++) {
                            Object f = fmt.invoke(g, j);
                            if (f == null) continue;
                            Object langObj = f.getClass().getField("language").get(f);
                            if (langObj == null || langObj.toString().isEmpty()) out.add("");
                            else out.add(langObj.toString());
                        }
                    }
                } catch (Throwable next) {
                    // Another root.
                }
            }
        } catch (Throwable ignored) {
            // Unknown player: an empty list reads as unknown, never a switch.
        }
        return out;
    }

    /** One debug line per distinct selected-audio read: identical repeats (e.g. per playback item) log once. */
    private static volatile String lastAudioDebugLine = "";

    private static synchronized void audioReadDebug(int tracks, int selectedIdx, String lang, Object[] roots) {
        // The first read of a playback item finds no tracks yet: stay silent and log only
        // the first non-empty result (failures keep their own once-per-item lines).
        if (tracks <= 0) return;
        try {
            String via = "getCurrentTracks";
            if (roots == null || roots.length == 0) via = "no-roots";
            else {
                boolean anyEngine = false;
                for (Object r : roots) {
                    if (r == null) continue;
                    String cn = r.getClass().getName();
                    if (cn != null && cn.contains("ExoPlayer")) { anyEngine = true; break; }
                }
                if (roots.length == 1 && roots[0] != null
                        && roots[0].getClass().getName().contains("PortSkipPlayer")) via = "engine";
                else if (anyEngine) via = "engine-tracks";
            }
            String line = "playing audio read: tracks=" + tracks
                    + " selected=" + (selectedIdx < 0 ? "none" : String.valueOf(selectedIdx))
                    + " lang=" + (lang == null || lang.isEmpty() ? "none" : lang)
                    + " via=" + via;
            if (line.equals(lastAudioDebugLine)) return;
            lastAudioDebugLine = line;
            android.util.Log.i("OneAhead", line);
        } catch (Throwable ignored) {
            // Logging only.
        }
    }

    private static volatile boolean audioReadLogged;

    /** Says once why the player's audio could not be read (the lookup carries on with the fallback order). */
    private static void logAudioReadOnce(Object root, Throwable t) {
        if (audioReadLogged) return;
        audioReadLogged = true;
        try {
            Throwable c = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null ? t.getCause() : t;
            Log.i("OneAhead", "audio read failed root=" + root.getClass().getName() + " " + c.getClass().getName() + ": " + c.getMessage());
        } catch (Throwable ignored) {
            // Logging only.
        }
    }

    /**
     * Live-ear additive readers (no behaviour change): the playing session's position and identity,
     * read with the same calls the poll path already makes. Used by
     * {@code app.tikkamasalla.stremio.liveear.LiveEar} on 1.6.12, where no other hook exposes them.
     */

    /** {positionMs, durationMs} of the first live session, or {-1, -1} when nothing plays. Never throws. */
    public static long[] liveEarPosition() {
        long[] none = new long[]{-1, -1};
        try {
            Session s = liveEarSession();
            if (s == null || s.player == null) return none;
            return new long[]{s.player.positionMs(), s.player.durationMs()};
        } catch (Throwable ignored) {
            return none;
        }
    }

    /**
     * Whether the live session's player reports playing. Main thread only
     * (the same {@code player.isPlaying()} the Session poll path uses).
     * Never throws. Used by LiveEar's cached position extrapolation.
     */
    public static boolean liveEarIsPlaying() {
        try {
            Session s = liveEarSession();
            if (s == null || s.player == null) return false;
            return s.player.isPlaying();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final java.util.concurrent.atomic.AtomicInteger MEDIA_GENERATION = new java.util.concurrent.atomic.AtomicInteger();

    /** Media generations are unique in the process: a new Session never repeats one an older Session had. */
    private static int nextMediaGeneration() {
        return MEDIA_GENERATION.incrementAndGet();
    }

    /** Cached identity for off-main readers; refreshed on the main thread only. */
    private static volatile String[] lastLiveEarIdentity = new String[]{"", "", "0", "", "0", ""};

    /**
     * {videoId, url, lengthSec, lang, channels, itemToken} of the playing session, "" / "0" when unknown.
     * Never throws. The player is touched on the main (application) thread only: off the main
     * thread this returns the cached copy without touching the player (no post, no wait, no log).
     * Length prefers the fetched episode length, then the player duration. The item token binds
     * the read to the session + media item (session instance, media-identity content, video id,
     * url): consecutive same-duration episodes share length but never the token, so a stale
     * read for the previous item cannot validate the next item's listener target.
     */
    public static String[] liveEarIdentity() {
        try {
            Looper main = Looper.getMainLooper();
            if (main != null && Looper.myLooper() != main) {
                String[] c = lastLiveEarIdentity;
                return new String[]{c[0], c[1], c[2], c[3], c[4], c.length > 5 ? c[5] : ""};
            }
        } catch (Throwable ignored) { /* fall through to the direct read */ }
        return liveEarIdentityMainThread();
    }

    /** Clears the cached live-ear identity (and retires it in LiveEar) on media reset/close. */
    private static void clearLiveEarCache(Session owner) {
        // A dying session closes up to 2.5 s after the next item started: when the cache
        // already holds a read of ANOTHER session (token prefix = session hash) leave it.
        String prefix = System.identityHashCode(owner) + ":";
        String[] c = lastLiveEarIdentity;
        String tok = c != null && c.length > 5 && c[5] != null ? c[5] : "";
        if (!tok.isEmpty() && !tok.startsWith(prefix)) return;
        lastLiveEarIdentity = new String[]{"", "", "0", "", "0", ""};
        try {
            app.tikkamasalla.stremio.liveear.LiveEar.onSessionMediaReset(prefix);
        } catch (Throwable ignored) { /* listener absent or disabled: cache clear is enough */ }
    }

    /**
     * Full identity read; call only on the main (application) thread. Updates the caches.
     * Binds the read strictly to the currently loaded media item: a session that has not
     * run resolveMedia() for the player's current item yet (stale cachedVideoId /
     * fetchedLength from the previous episode) reports unknown, never the old item.
     * Never throws.
     */
    public static String[] liveEarIdentityMainThread() {
        String[] none = new String[]{"", "", "0", "", "0", ""};
        try {
            Session s = liveEarSession();
            if (s == null || s.player == null) {
                lastLiveEarIdentity = none;
                return none;
            }
            Object nowId;
            try {
                nowId = s.player.mediaIdentity();
            } catch (Throwable ignored) {
                nowId = null;
            }
            if (nowId == null || s.identity == null || !nowId.equals(s.identity)) {
                // Session has not resolved the player's current item yet: a previous
                // episode's cachedVideoId/fetchedLength must never leak into this read.
                lastLiveEarIdentity = none;
                return none;
            }
            String url = "";
            try {
                android.net.Uri u = s.player.mediaUri();
                if (u != null) url = String.valueOf(u);
            } catch (Throwable ignored) {
                // No current link known.
            }
            String id = "";
            try { id = s.curVideoId(); } catch (Throwable ignored) { /* unknown */ }
            if (id == null || id.isEmpty()) {
                lastLiveEarIdentity = none;
                return none;
            }
            if ((s.player instanceof PortSkipPlayer) && PortHooks.isLoaded()) {
                String portVid = PortHooks.streamId();
                if (portVid != null && portVid.length() > 0 && !portVid.equals(id)) {
                    lastLiveEarIdentity = none;
                    return none;
                }
            }
            long lenSec = s.fetchedLength > 0 ? s.fetchedLength : 0;
            if (lenSec <= 0) {
                try {
                    long d = s.player.durationMs();
                    if (d > 0) lenSec = d / 1000;
                } catch (Throwable ignored) { /* unknown */ }
            }
            String[] audio = selectedAudioMainThread(s);
            // Content token: stable across re-reads of the same item (mediaIdentity is a
            // fresh String per call, so hash its content, not its object identity), unique
            // across items, resets (mediaGeneration), in-place error/IDLE restarts (liveEarGen),
            // and sessions. Keeps the session identityHashCode + ":" prefix for clearLiveEarCache.
            String token = System.identityHashCode(s) + ":" + s.mediaGeneration + "-" + s.liveEarGen
                    + ":" + String.valueOf(nowId).hashCode() + ":" + id + ":" + url;
            String[] out = new String[]{id, url, String.valueOf(lenSec),
                    audio[0] == null ? "" : audio[0], audio.length > 1 ? audio[1] : "0", token};
            lastLiveEarIdentity = out;
            return out;
        } catch (Throwable ignored) {
            return none;
        }
    }

    /**
     * First session whose player is alive and currently loaded: never a dying session
     * waiting out its deadSince grace period after release/unload, never an unloaded
     * port player, never a player already idle. The poll loop already iterates SESSIONS
     * the same way. Without this filter a released episode's session wins the read and
     * the next episode's listener target inherits its video id.
     */
    private static Session liveEarSession() {
        synchronized (SESSIONS) {
            for (Session s : SESSIONS.values()) {
                if (s == null || s.closed || s.player == null || s.deadSince != 0L) continue;
                if ((s.player instanceof PortSkipPlayer) && !PortHooks.isLoaded()) continue;
                if (s.playerDead()) continue;
                return s;
            }
        }
        return null;
    }

    /** A no-argument method of o, resolved on a public class or interface (not the possibly hidden runtime class). */
    private static Object callPublic(Object o, String name) throws Exception {
        return publicMethod(o.getClass(), name).invoke(o);
    }

    /**
     * AU-14: like {@link #publicMethod} for a no-arg method, but returns null without throwing
     * {@link NoSuchMethodException} when the class does not declare the method (e.g. MediaItem
     * sitting beside Player in Media3SkipPlayer's reflectionRoots).
     */
    private static java.lang.reflect.Method findPublicMethod(Class<?> c, String name) {
        if (c == null || name == null) return null;
        java.util.ArrayDeque<Class<?>> todo = new java.util.ArrayDeque<>();
        java.util.HashSet<Class<?>> seen = new java.util.HashSet<>();
        todo.add(c);
        while (!todo.isEmpty()) {
            Class<?> k = todo.poll();
            if (k == null || !seen.add(k)) continue;
            if (java.lang.reflect.Modifier.isPublic(k.getModifiers())) {
                try {
                    for (java.lang.reflect.Method m : k.getDeclaredMethods()) {
                        if (name.equals(m.getName())
                                && java.lang.reflect.Modifier.isPublic(m.getModifiers())
                                && m.getParameterTypes().length == 0) {
                            return m;
                        }
                    }
                } catch (Throwable ignored) { /* LinkageError / SecurityException: keep walking hierarchy */ }
            }
            try {
                Class<?> sup = k.getSuperclass();
                if (sup != null) todo.add(sup);
                for (Class<?> i : k.getInterfaces()) todo.add(i);
            } catch (Throwable ignored) { /* fail closed */ }
        }
        try {
            for (java.lang.reflect.Method m : c.getMethods()) {
                if (name.equals(m.getName()) && m.getParameterTypes().length == 0) {
                    try { m.setAccessible(true); } catch (Throwable ignored) { /* invoke may still work */ }
                    return m;
                }
            }
        } catch (Throwable ignored) { /* fail closed */ }
        return null;
    }

    /** The method as declared by a public class or interface of c (itself, its superclasses, its interfaces); else c's own. */
    static java.lang.reflect.Method publicMethod(Class<?> c, String name, Class<?>... params) throws NoSuchMethodException {
        java.util.ArrayDeque<Class<?>> todo = new java.util.ArrayDeque<>();
        java.util.HashSet<Class<?>> seen = new java.util.HashSet<>();
        todo.add(c);
        while (!todo.isEmpty()) {
            Class<?> k = todo.poll();
            if (k == null || !seen.add(k)) continue;
            if (java.lang.reflect.Modifier.isPublic(k.getModifiers())) {
                try {
                    java.lang.reflect.Method m = k.getMethod(name, params);
                    if (java.lang.reflect.Modifier.isPublic(m.getDeclaringClass().getModifiers())) return m;
                } catch (NoSuchMethodException next) { /* try the parents */ }
            }
            Class<?> sup = k.getSuperclass();
            if (sup != null) todo.add(sup);
            for (Class<?> i : k.getInterfaces()) todo.add(i);
        }
        java.lang.reflect.Method m = c.getMethod(name, params);
        try { m.setAccessible(true); } catch (Throwable ignored) { /* invoke may still work */ }
        return m;
    }

    /** True when the file's own named chapters give both an intro and credits (small reads only). */
    public static boolean chaptersCoverBoth(String url, double runtimeSec) {
        return chaptersCover(url, runtimeSec, true, true);
    }

    /** True when the file's own named chapters cover every requested type (small reads only). */
    public static boolean chaptersCover(String url, double runtimeSec, boolean needIntro, boolean needCredits) {
        try {
            if (url == null || url.length() == 0 || (!needIntro && !needCredits)) return false;
            List<MkvChapters.Chapter> found = MkvChapters.read(url, new MkvChapters.Log() {
                @Override
                public void log(String message) { /* quiet on the trigger thread */ }
            });
            if (found == null) return false;
            boolean intro = !needIntro, credits = !needCredits;
            for (Segment s : chapterSegments(found, false, runtimeSec, QUIET, null)) {
                if ("OP".equals(s.label)) intro = true;
                if (s.isCredits()) credits = true;
            }
            return intro && credits;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * One small chapter read of a cached file for the auto-pick tie-break: 1 when it has a named intro or
     * credits chapter, 0 when it cleanly has none, -1 on an I/O failure (retryable, not stored). The same
     * read and byte ceilings as chaptersCover (MkvChapters.read), no runtime needed.
     */
    public static int chapterUsable(String url) {
        try {
            if (url == null || url.length() == 0) return -1;
            List<MkvChapters.Chapter> found = MkvChapters.read(url, new MkvChapters.Log() {
                @Override
                public void log(String message) { /* quiet on the probe thread */ }
            });
            if (found == null) return -1;
            for (Segment s : chapterSegments(found, false, 0, QUIET, null)) {
                if ("OP".equals(s.label) || s.isCredits()) return 1;
            }
            return 0;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** Another file's named chapters for borrowing, strong names first, then weak intros; empty on none. Small reads only. */
    public static List<app.tikkamasalla.stremio.oneahead.OneAheadBorrow.Named> chaptersToBorrow(String url, double runtimeSec) {
        List<app.tikkamasalla.stremio.oneahead.OneAheadBorrow.Named> out = new ArrayList<>();
        try {
            List<MkvChapters.Chapter> found = MkvChapters.read(url, new MkvChapters.Log() {
                @Override
                public void log(String message) { /* quiet on the job thread */ }
            });
            if (found == null) return out;
            for (Segment s : chapterSegments(found, false, runtimeSec, QUIET, null)) {
                out.add(new app.tikkamasalla.stremio.oneahead.OneAheadBorrow.Named(s.label, s.startSeconds, s.endSeconds, false));
            }
            for (Segment s : chapterSegments(found, true, runtimeSec, QUIET, null)) {
                out.add(new app.tikkamasalla.stremio.oneahead.OneAheadBorrow.Named(s.label, s.startSeconds, s.endSeconds, true));
            }
        } catch (Throwable ignored) {
            out.clear();
        }
        return out;
    }

    /** True when Own times already cover every missing type of this episode (cache, no new fetch code). */
    public static boolean ownTimesCover(String imdbId, int season, int episode, long runtimeMs,
                                        boolean needIntro, boolean needCredits) {
        try {
            List<OwnTimes.Entry> entries = OwnTimes.forEpisode(OWN_FETCHER, imdbId, season, episode,
                    runtimeMs, System.currentTimeMillis());
            boolean intro = false, credits = false;
            for (OwnTimes.Entry e : entries) {
                if ("OP".equals(e.label)) intro = true;
                if ("credits".equals(e.label)) credits = true;
            }
            return app.tikkamasalla.stremio.oneahead.OneAheadGate.ownCovers(
                    needIntro, needCredits, intro, credits);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Runs the same lookups startFetch would, on the NETWORK pool; kept only when no source failed. */
    static void prefetchSkips(final android.content.Context ctx, final String imdbId, final String title,
                              final int season, final int episode, final long length) {
        prefetchSkips(ctx, imdbId, title, season, episode, length, "", "", "");
    }

    static void prefetchSkips(final android.content.Context ctx, final String imdbId, final String title,
                              final int season, final int episode, final long length,
                              final String nextVideoId, final String curId, final String curUrl) {
        final String key = preSkipsKey(imdbId, title, season, episode);
        PreSkips done = PRE_SKIPS.get(key);
        if (app.tikkamasalla.stremio.oneahead.OneAheadGate.prefetchCallback(length, done != null)) {
            // Finished before: report it, never fetch again (also with the setting off).
            oneAheadLookupDone(ctx, nextVideoId, done.ani, done.intro, curId, curUrl, length);
            return;
        }
        if (!app.tikkamasalla.stremio.oneahead.OneAheadGate.prefetchFetches(
                length, done != null, PRE_SKIPS_INFLIGHT.contains(key))) {
            Log.i("OneAhead", "lookup not started: " + (length <= 0 ? "no-length" : done != null ? "done" : "inflight") + " len=" + length);
            return;
        }
        if (!PRE_SKIPS_INFLIGHT.add(key)) return; // lost the race: an inflight one runs
        final boolean anime = IntroSkipPrefs.isAnimeEnabled(ctx);
        NETWORK.execute(new Runnable() {
            @Override
            public void run() {
                boolean reported = false; // NEXT-1 (review): every end of the lookup tells the trigger once
                try {
                    List<Segment> ani = null;
                    if (anime) {
                        beginSource(ANISKIP_BUDGET_MS);
                        try {
                            ani = fetchAniSkip(ctx, imdbId, title, season, episode, length, QUIET);
                            if (sourceFailed()) {
                                // NEXT-1: nothing is kept for the episode's start, but its next-episode job still runs
                                Log.i("OneAhead", "lookup failed: AniSkip, the job starts with nothing known");
                                reported = true;
                                oneAheadLookupDone(ctx, nextVideoId, null, null, curId, curUrl, length, true);
                                return;
                            }
                        } finally {
                            endSource();
                        }
                    }
                    List<Segment> intro = null;
                    List<Segment> introRaw = null;
                    if (!isKitsuId(imdbId)) {
                        IntroChain chain = new IntroChain(ctx, imdbId, title, season, episode, length);
                        Set<String> failed = chain.run(null, new IntroSink() {
                            @Override
                            public void partial(List<Segment> snapshot) {
                                // Only the final result is kept.
                            }
                        }, QUIET);
                        if (!failed.isEmpty()) {
                            // NEXT-1 (review): what AniSkip did answer is passed on; the failed chain's partial answer is not
                            Log.i("OneAhead", "lookup failed: " + failed.size() + " intro source(s), the job starts with what answered");
                            reported = true;
                            oneAheadLookupDone(ctx, nextVideoId, ani, null, curId, curUrl, length, true);
                            return;
                        }
                        intro = chain.result();
                        introRaw = chain.rawRanges();
                    }
                    if (PRE_SKIPS.size() >= 4) PRE_SKIPS.clear();
                    PRE_SKIPS.put(key, new PreSkips(ani, intro, introRaw, length, anime));
                    reported = true;
                    oneAheadLookupDone(ctx, nextVideoId, ani, intro, curId, curUrl, length);
                    PlaybackDiary.ev(ctx, "next.skips", "ready", true, "s", season, "e", episode,
                            "ani", ani == null ? -1 : ani.size(), "intro", intro == null ? -1 : intro.size());
                } catch (Throwable ignored) {
                    // The next episode looks up at its start, as before; NEXT-1 (review): its job still starts
                    if (!reported) oneAheadLookupDone(ctx, nextVideoId, null, null, curId, curUrl, length, true);
                } finally {
                    // NEXT-1: a failed lookup keeps nothing for the episode's start (it starts the job with nothing known)
                    PRE_SKIPS_INFLIGHT.remove(key);
                }
            }
        });
    }

    /** The prepared skip data of this episode when its length and settings match; consumed. */
    private static PreSkips takePreSkips(String imdbId, String title, int season, int episode, long length,
                                         boolean anime) {
        if (length <= 0) return null; // the length-known refresh call decides
        PreSkips pre = PRE_SKIPS.remove(preSkipsKey(imdbId, title, season, episode));
        if (pre == null || pre.anime != anime || Math.abs(pre.length - length) > ANISKIP_LENGTH_TOLERANCE_S) {
            return null;
        }
        return pre;
    }

    // First positive IntroDB cut length of this episode's prepared lookups, 0 when none.
    static double preSkipsGroupSec(String imdbId, String title, int season, int episode) {
        try {
            PreSkips pre = PRE_SKIPS.get(preSkipsKey(imdbId, title, season, episode));
            if (pre == null) return 0;
            if (pre.intro != null) for (Segment s : pre.intro) { if (s != null && s.groupDurationSeconds > 0) return s.groupDurationSeconds; }
        } catch (Throwable ignored) {}
        return 0;
    }
    private static List<Segment> fetchAniSkip(android.content.Context ctx, String imdbId, String title,
                                              int season, int episode, long episodeLength, DebugLogger logger) {
        List<Segment> segments = new ArrayList<>();
        boolean hasImdb = isImdbId(imdbId);
        if (episode < 1 || (!hasImdb && (title == null || title.length() == 0))) {
            logger.log("AniSkip skipped: title or episode not found");
            return segments;
        }
        if (hasImdb && season == 0) {
            // A special is not a main-series episode; (season 0 without a tt id is the Kitsu shape).
            logger.log("AniSkip skipped: season 0 special");
            return segments;
        }
        try {
            // Map first, then Cinemeta's gate, then AniList; Kitsu ids map straight to MAL (SP-322).
            int[] mapped = sp322AnimeIds(ctx, imdbId, title, season, episode, logger);
            if (mapped == null) {
                logger.log("AniList skipped: Cinemeta says this is not an anime");
                return segments;
            }
            int malId = mapped[0];
            if (malId > 0) THEME_MAL_CACHE.put(imdbId + "|" + season + "|" + episode, new int[]{malId, mapped[1]});
            if (malId > 0) shareThemeIds(ctx, imdbId, season, episode, malId, mapped[1]);
            if (malId > 0) shareAnimeKnown(ctx, imdbId, true);
            if (mapped[1] != episode) {
                logger.log("AniList: episode " + episode + " = episode " + mapped[1] + " of part 2");
                episode = mapped[1];
            }
            if (malId <= 0) {
                logger.log((isKitsuId(imdbId) ? "Kitsu: no MAL mapping for " + imdbId
                        : "AniList: no idMal found (not an anime?)"));
                return segments;
            }
            logger.log((isKitsuId(imdbId) ? "Kitsu " + imdbId + ": idMal = " : "AniList: idMal = ") + malId);
            // AniSkip only returns submissions whose length is close to ours (right timing);
            // if no OP is returned at our length (e.g. only ED matched our length), retry with 0.
            JSONArray results = aniSkipResults(malId, episode, Math.max(0L, episodeLength), logger);
            parseAniSkipArray(results, segments, episodeLength, 0.0, logger);
            if (!hasSegmentType(segments, "OP") && episodeLength > 0) {
                logger.log("AniSkip: no OP for length " + episodeLength + "s, trying any length (0)");
                JSONArray fallback = aniSkipResults(malId, episode, 0L, logger);
                parseAniSkipArray(fallback, segments, episodeLength, ANISKIP_LENGTH_TOLERANCE_S, logger);
            }
            if (segments.isEmpty()) {
                logger.log("AniSkip: no usable segments for malId=" + malId + " ep=" + episode);
            }
        } catch (Exception error) {
            markSourceFailed();
            logger.log("ERROR AniSkip: " + error.getClass().getSimpleName() + ": " + safe(error.getMessage()));
        }
        return segments;
    }

    private static boolean isKitsuId(String id) {
        return id != null && id.startsWith("kitsu:");
    }

    /**
     * MAL id of a Kitsu anime entry ("kitsu:ID") from Kitsu's own mappings. Hits are cached for 60
     * days with the other id caches; a miss or a failure is never stored (a failure flags the source
     * for the retry). Returns 0 when Kitsu has no MAL mapping.
     */
    private static int kitsuMalId(android.content.Context ctx, String kitsuId, DebugLogger logger) throws Exception {
        String cached = IntroSkipPrefs.cachedImdb(ctx, kitsuId);
        if (cached.length() > 0) {
            logger.log("Kitsu: " + kitsuId + " -> MAL " + cached + " (cache)");
            return parseInt(cached);
        }
        String url = KITSU_MAPPINGS_URL + kitsuId.substring("kitsu:".length())
                + "/mappings?filter%5BexternalSite%5D=myanimelist%2Fanime&page%5Blimit%5D=5";
        JSONArray data = new JSONObject(request("GET", url, null, logger)).optJSONArray("data");
        for (int i = 0; data != null && i < data.length(); i++) {
            JSONObject attributes = data.optJSONObject(i) == null ? null : data.optJSONObject(i).optJSONObject("attributes");
            if (attributes == null || !"myanimelist/anime".equals(attributes.optString("externalSite"))) continue;
            int malId = parseInt(attributes.optString("externalId", ""));
            if (malId > 0) {
                IntroSkipPrefs.cacheImdb(ctx, kitsuId, String.valueOf(malId));
                return malId;
            }
        }
        return 0;
    }

    /** maxLengthDiff > 0: keep only submissions measured within that many seconds of our length. */
    private static void parseAniSkipArray(JSONArray results, List<Segment> segments,
                                          final long episodeLength, double maxLengthDiff, DebugLogger logger) {
        if (results == null || results.length() == 0) return;
        List<JSONObject> sorted = new ArrayList<>();
        for (int i = 0; i < results.length(); i++) {
            JSONObject item = results.optJSONObject(i);
            if (item != null) sorted.add(item);
        }
        Collections.sort(sorted, new java.util.Comparator<JSONObject>() {
            @Override
            public int compare(JSONObject a, JSONObject b) {
                double lenA = a.optDouble("episodeLength", 0.0);
                double lenB = b.optDouble("episodeLength", 0.0);
                double diffA = (episodeLength > 0 && lenA > 0) ? Math.abs(lenA - episodeLength) : Double.MAX_VALUE;
                double diffB = (episodeLength > 0 && lenB > 0) ? Math.abs(lenB - episodeLength) : Double.MAX_VALUE;
                return Double.compare(diffA, diffB);
            }
        });
        for (JSONObject result : sorted) {
            JSONObject interval = result.optJSONObject("interval");
            if (interval == null) continue;
            double start = interval.optDouble("startTime", -1.0);
            double end = interval.optDouble("endTime", -1.0);
            if (start < 0.0 || end <= start) continue;
            String type = result.optString("skipType", "").toLowerCase(Locale.US);
            String label;
            if ("op".equals(type) || type.startsWith("op") || "mixed-op".equals(type)) label = "OP";
            else if ("recap".equals(type)) label = "recap";
            else if ("ed".equals(type) || type.startsWith("ed") || "mixed-ed".equals(type)) label = "credits";
            else continue;
            double theirLength = result.optDouble("episodeLength", 0.0);
            if (maxLengthDiff > 0.0 && (theirLength <= 0.0 || Math.abs(theirLength - episodeLength) > maxLengthDiff)) {
                logger.log("AniSkip: discarded " + label + " measured on " + fmt3(theirLength) + "s (our length "
                        + episodeLength + "s, tolerance " + fmt3(maxLengthDiff) + " s)");
                continue;
            }
            if (hasUsableSegmentType(segments, label, episodeLength)
                    || overlapsBlocking(segments, new Segment(start, end, label, "AniSkip"))) continue;
            segments.add(new Segment(start, end, label, "AniSkip"));
            logger.log("Segment AniSkip: " + label + " " + fmt3(start) + "s -> " + fmt3(end)
                    + "s (measured on " + fmt3(theirLength) + "s, our length " + episodeLength + "s, diff "
                    + (episodeLength > 0 && theirLength > 0 ? fmt3(theirLength - episodeLength) + "s" : "?") + ")");
        }
    }

    private static JSONArray aniSkipResults(int malId, int episode, long episodeLength,
                                            DebugLogger logger) throws Exception {
        String endpoint = ANISKIP_URL + malId + "/" + episode +
                "?types=op&types=ed&types=recap&episodeLength=" + episodeLength;
        return new JSONObject(request("GET", endpoint, null, logger)).optJSONArray("results");
    }

    private static final Pattern CANDIDATE_SEASON = Pattern.compile(
            "(?i)(?:(\\d+)(?:st|nd|rd|th)\\s+season|season\\s*(\\d+)|(second|third|fourth|fifth)(?:\\s+season)?$"
            + "|\\s(ii|iii|iv)(?:\\b|$)|\\ss(\\d+)$|\\s(\\d+)$)");

    /**
     * AniList's single best match is not reliable ("Frieren: Beyond Journey's End" returns
     * the mini-anime ONA first), so score every candidate: title similarity, season marker,
     * format, and an episode count that must reach our episode.
     */
    interface AniListFetcher {
        JSONObject query(String body) throws Exception;
    }

    private static final Pattern SP187_ADDON_LABEL = Pattern.compile(
            "(?i)(?:^|[\\s\\[\\(\\|/\\-])(?:torrentio|mediafusion|knightcrawler|jackettio"
            + "|stremthru|debridio|aiostreams|real-?debrid|alldebrid"
            + "|premiumize|torbox|easynews|(?:rd|ad|pm|tb|dl)\\+)(?:[\\s\\]\\)\\|/\\-]|$)");
    private static final Pattern SP187_TECH_TOKEN = Pattern.compile(
            "(?i)^(?:comet|orion|annatar|zilean|4k|8k|2160p|1080p|720p|576p|480p|hdr10\\+?|hdr|dv|dolby|vision|remux"
            + "|blu-?ray|bdrip|brrip|web-?dl|webrip|hdtv|hevc|x265|h\\.?265|x264|h\\.?264|av1"
            + "|10bit|8bit|aac|ac3|eac3|ddp\\d*(?:\\.\\d)?|dts(?:-?hd)?|atmos|truehd|flac"
            + "|multi|dual|sub|dub|rd\\+?|ad\\+?|pm\\+?|tb\\+?)$");
    private static final Pattern SP187_EP_SUFFIX = Pattern.compile(
            "(?i)\\s*(?:[-–—:|]\\s*)?(?:(?<![\\p{L}\\p{N}])\\(?s\\d{1,3}\\s*e\\d{1,4}\\)?|\\b\\d{1,2}x\\d{1,4}\\b).*$");

    /**
     * SP-187: true when {@code title} is a stream/addon label (e.g. "Torrentio 1080p",
     * "[RD+] MediaFusion 4K", "Comet 2160p HDR", "1080p BluRay x265") rather than a show title.
     * Common real-title words (comet, orion, vision, dual) match only when EVERY token is a tech/addon token.
     */
    static boolean isStreamLabelTitle(String title) {
        String t = safe(title).trim();
        if (t.isEmpty()) return true;
        if (SP187_ADDON_LABEL.matcher(t).find()) return true;
        String stripped = t.replaceAll("[\\[\\]\\(\\)\\|/·•]+", " ").trim();
        if (stripped.isEmpty()) return true;
        String[] toks = stripped.split("\\s+");
        int tech = 0;
        for (String tok : toks) {
            if (SP187_TECH_TOKEN.matcher(tok).matches()) tech++;
        }
        return tech == toks.length;
    }

    /** SP-187: extracts the show name before a trailing "- S01E02 - ..." episode suffix. */
    static String showTitleFromPlayerTitle(String raw) {
        String t = safe(raw).trim();
        if (t.isEmpty()) return "";
        String stripped = SP187_EP_SUFFIX.matcher(t).replaceFirst("").trim();
        return stripped.isEmpty() ? t : stripped;
    }

    /**
     * SP-187: ordered, deduplicated titles for AniList search. Stream labels (like "Torrentio 1080p")
     * are dropped so Cinemeta's canonical name or the cleaned player title is searched instead;
     * Cinemeta's official catalog name is never filtered as a stream label (so single-word titles like
     * "Vision" or "Comet" still work). When primary had an addon label only in its stripped suffix
     * (e.g. "Show Name - S01E01 - Torrentio"), pClean stays as fallback behind Cinemeta.
     */
    static List<String> sp187CandidateTitles(String primaryTitle, String cinemetaName, String fallbackTitle) {
        List<String> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String pClean = showTitleFromPlayerTitle(primaryTitle);
        String cClean = safe(cinemetaName).trim();
        String fClean = showTitleFromPlayerTitle(fallbackTitle);
        boolean pCleanBad = isStreamLabelTitle(pClean);
        boolean primaryRawBad = isStreamLabelTitle(primaryTitle);
        String[] order;
        boolean[] exempt;
        if (pCleanBad) {
            order = new String[]{cClean, fClean};
            exempt = new boolean[]{true, false};
        } else if (primaryRawBad) {
            order = new String[]{cClean, pClean, fClean};
            exempt = new boolean[]{true, false, false};
        } else {
            order = new String[]{pClean, cClean, fClean};
            exempt = new boolean[]{false, true, false};
        }
        for (int i = 0; i < order.length; i++) {
            String cand = order[i];
            if (cand == null || cand.isEmpty()) continue;
            if (!exempt[i] && isStreamLabelTitle(cand)) continue;
            String key = normTitle(stripYearRange(cand));
            if (key.isEmpty() || !seen.add(key)) continue;
            out.add(cand);
        }
        return out;
    }

    static int[] resolveMalIdForTest(String title, int season, int episode, int evidence,
                                     int catalogYear, AniListFetcher fetcher) throws Exception {
        return resolveMalIdWithFetcher(title, season, episode, evidence, catalogYear, null, fetcher, QUIET);
    }

    /** SP-322 test/measure seam: the map (useMap), then the AniList search with this season layout. */
    static int[] sp322ResolveForTest(String imdb, String title, int season, int episode, int evidence, int catalogYear,
                                     int[] seasonEps, boolean useMap, AniListFetcher fetcher) throws Exception {
        int[] hit = useMap ? AnimeMap.lookup(null, imdb, season, episode) : null;
        if (hit != null) return new int[]{hit[0], hit[1]};
        if (useMap && evidence != EVIDENCE_ANIME && AnimeMap.knows(null, imdb)) evidence = EVIDENCE_ANIME;
        if (evidence == EVIDENCE_NOT_ANIME) return new int[]{0, episode};
        return resolveMalIdWithFallbacks(title, title, "", season, episode, evidence, catalogYear, seasonEps,
                fetcher, QUIET);
    }

    static int[] resolveMalIdSp187ForTest(String title, String cinemetaName, String fallbackTitle,
                                          int season, int episode, int evidence, int catalogYear,
                                          AniListFetcher fetcher) throws Exception {
        return resolveMalIdWithFallbacks(title, cinemetaName, fallbackTitle, season, episode,
                evidence, catalogYear, null, fetcher, QUIET);
    }

    private static int[] resolveMalIdWithFallbacks(String title, String cinemetaName, String fallbackTitle,
                                                   int season, int episode, int evidence, int catalogYear,
                                                   int[] seasonEps, final DebugLogger logger) throws Exception {
        return resolveMalIdWithFallbacks(title, cinemetaName, fallbackTitle, season, episode,
                evidence, catalogYear, seasonEps, new AniListFetcher() {
                    @Override
                    public JSONObject query(String body) throws Exception {
                        return new JSONObject(request("POST", ANILIST_URL, body, logger));
                    }
                }, logger);
    }

    private static int[] resolveMalIdWithFallbacks(String title, String cinemetaName, String fallbackTitle,
                                                   int season, int episode, int evidence, int catalogYear,
                                                   int[] seasonEps, AniListFetcher fetcher, DebugLogger logger)
            throws Exception {
        List<String> candidates = sp187CandidateTitles(title, cinemetaName, fallbackTitle);
        if (candidates.isEmpty()) return new int[]{0, episode};
        for (int i = 0; i < candidates.size(); i++) {
            String cand = candidates.get(i);
            int[] res = resolveMalIdWithFetcher(cand, season, episode, evidence, catalogYear, seasonEps, fetcher,
                    logger);
            if (res[0] > 0) return res;
        }
        return new int[]{0, episode};
    }



    static int sp199FullSearchCount(String cleanTitle, int wanted) {
        List<String> full = new ArrayList<>();
        String spaced = cleanTitle.replaceAll(":(?=\\S)", ": ");
        full.add(spaced);
        if (wanted > 1) {
            full.add(spaced + " " + ordinalSeason(wanted) + " Season");
            full.add(spaced + " Season " + wanted);
            if (wanted == 2) full.add(spaced + " II");
            else if (wanted == 3) full.add(spaced + " III");
            else if (wanted == 4) full.add(spaced + " IV");
        }
        return full.size();
    }

    static List<String> sp199Searches(String cleanTitle, int wanted) {
        List<String> searches = new ArrayList<>();
        String spaced = cleanTitle.replaceAll(":(?=\\S)", ": ");
        searches.add(spaced);
        if (wanted > 1) {
            searches.add(spaced + " " + ordinalSeason(wanted) + " Season");
            searches.add(spaced + " Season " + wanted);
            if (wanted == 2) searches.add(spaced + " II");
            else if (wanted == 3) searches.add(spaced + " III");
            else if (wanted == 4) searches.add(spaced + " IV");
        }
        // SP-199: subtitle spelling drift after ':' ("Yu Yu Hakusho: Ghost Files" vs AniList "Ghostfiles").
        // Placed at the end so full-title matches break before querying the prefix, and candidates from
        // prefix queries must match beyond the bare prefix (preventing spin-off -> parent hijacks).
        int colon = spaced.indexOf(':');
        if (colon >= 3 && colon + 1 < spaced.length()) {
            String prefix = spaced.substring(0, colon).trim();
            if (normTitle(prefix).length() >= 3 && !searches.contains(prefix)) {
                searches.add(prefix);
                if (wanted > 1) {
                    searches.add(prefix + " " + ordinalSeason(wanted) + " Season");
                    searches.add(prefix + " Season " + wanted);
                }
            }
        }
        return searches;
    }

    private static boolean hasAnimePrequel(JSONObject media) {
        JSONObject relations = media == null ? null : media.optJSONObject("relations");
        JSONArray edges = relations == null ? null : relations.optJSONArray("edges");
        for (int i = 0; edges != null && i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            if (edge == null || !"PREQUEL".equals(edge.optString("relationType"))) continue;
            JSONObject node = edge.optJSONObject("node");
            String fmt = node == null ? "" : node.optString("format", "");
            if (isMainFormat(fmt, true) || "OVA".equals(fmt) || "SPECIAL".equals(fmt)) return true;
        }
        return false;
    }

    private static int startYearOf(JSONObject media) {
        JSONObject date = media == null ? null : media.optJSONObject("startDate");
        return date == null ? 0 : date.optInt("year", 0);
    }

    private static int[] resolveMalIdWithFetcher(String title, int season, int episode, int evidence,
                                                 int catalogYear, int[] seasonEps, AniListFetcher fetcher,
                                                 DebugLogger logger) throws Exception {
        if (catalogYear <= 0) catalogYear = extractTrailingStartYear(title);
        title = stripYearRange(title);
        int wanted = season > 0 ? season : 1;
        String base = normTitle(title);
        List<String> searches = sp199Searches(title, wanted);
        int fullSearchCount = sp199FullSearchCount(title, wanted);
        String spacedForPrefix = title.replaceAll(":(?=\\S)", ": ");
        int colonAt = spacedForPrefix.indexOf(':');
        String rawPrefix = (colonAt >= 3 && colonAt + 1 < spacedForPrefix.length())
                ? spacedForPrefix.substring(0, colonAt).trim() : "";
        double prefixSim = rawPrefix.isEmpty() ? 0.0 : dice(base, normTitle(rawPrefix));
        Set<Integer> seen = new HashSet<>();
        Map<Integer, JSONObject> byMal = new java.util.LinkedHashMap<Integer, JSONObject>();
        int bestId = 0;
        double bestScore = -9;
        double bestSim = 0;
        int bestSeason = 0;
        int bestEpisodes = 0;
        int bestYear = 0;
        String bestFormat = "";
        boolean bestIsPart2 = false;
        int secondId = 0;
        double secondScore = -9;
        double secondSim = 0;
        int secondSeason = 0;
        int secondEpisodes = 0;
        int part1Episodes = 0;
        double part1Similarity = 0;
        StringBuilder report = new StringBuilder();
        for (int sIdx = 0; sIdx < searches.size(); sIdx++) {
            String search = searches.get(sIdx);
            boolean isPrefixSearch = sIdx >= fullSearchCount;
            if (isPrefixSearch && bestSim >= 0.95 && bestSeason == wanted && bestScore >= 0.6) break;
            logger.log("AniList: search = " + search);
            JSONObject variables = new JSONObject().put("search", search);
            JSONObject body = new JSONObject()
                    .put("query", "query ($search: String) { Page(perPage: 10) { media(search: $search, type: ANIME) "
                            + "{ " + ANILIST_FIELDS + " } } }")
                    .put("variables", variables);
            JSONObject response = fetcher.query(body.toString());
            JSONObject data = response == null ? null : response.optJSONObject("data");
            JSONObject page = data == null ? null : data.optJSONObject("Page");
            JSONArray media = page == null ? null : page.optJSONArray("media");
            if (media == null) continue;
            for (int i = 0; i < media.length(); i++) {
                JSONObject m = media.optJSONObject(i);
                int malId = m == null ? 0 : m.optInt("idMal", 0);
                if (malId <= 0 || !seen.add(malId)) continue;
                List<String> primaryNames = new ArrayList<>();
                JSONObject titles = m.optJSONObject("title");
                if (titles != null) {
                    for (String key : new String[]{"english", "romaji", "native"}) {
                        if (!titles.isNull(key)) primaryNames.add(titles.optString(key, ""));
                    }
                }
                List<String> synonymNames = new ArrayList<>();
                JSONArray synonyms = m.optJSONArray("synonyms");
                for (int j = 0; synonyms != null && j < synonyms.length(); j++) {
                    synonymNames.add(synonyms.optString(j, ""));
                }
                List<String> names = new ArrayList<>(primaryNames.size() + synonymNames.size());
                names.addAll(primaryNames);
                names.addAll(synonymNames);
                double primarySim = 0;
                double synonymSim = 0;
                int candidateSeason = 1;
                for (String name : primaryNames) {
                    candidateSeason = Math.max(candidateSeason, seasonMarker(name, base));
                    primarySim = Math.max(primarySim, dice(base, plainTitle(name, base)));
                }
                for (String name : synonymNames) {
                    candidateSeason = Math.max(candidateSeason, seasonMarker(name, base));
                    synonymSim = Math.max(synonymSim, dice(base, plainTitle(name, base)));
                }
                double similarity = Math.max(primarySim, synonymSim);
                // SP-199 (review): prefix-fallback queries only rescue subtitle spelling drift ("Ghost Files" vs
                // "Ghostfiles"); a bare parent match ("My Hero Academia") must never hijack an unindexed spin-off.
                if (isPrefixSearch && similarity <= prefixSim + 1e-6) continue;
                int episodes = m.isNull("episodes") ? 0 : m.optInt("episodes", 0);
                String format = m.optString("format", "");
                // SP-199: multi-episode OVAs (Legend of the Galactic Heroes, 110 eps) are full series, not movies/specials.
                boolean multiEpOva = "OVA".equals(format) && episodes >= 2;
                double formatAdj = "TV".equals(format) ? 0.1
                        : ("TV_SHORT".equals(format) || "ONA".equals(format) || multiEpOva) ? -0.05 : -0.3;
                double score = similarity + (candidateSeason == wanted ? 0.3 : -0.5) + formatAdj;
                if (episodes > 0 && episode > episodes) score -= 0.4;
                // SP-199 tie-breakers: official primary title beats broken synonym; S1 root beats sequel; catalog year breaks remakes.
                if (similarity > primarySim + 1e-6) score -= 0.02;
                if (wanted == 1 && hasAnimePrequel(m)) score -= 0.03;
                int candYear = startYearOf(m);
                if (catalogYear > 0 && candYear > 0) {
                    if (Math.abs(candYear - catalogYear) <= 1) score += 0.04;
                    else if (wanted == 1 && Math.abs(candYear - catalogYear) >= 3) score -= 0.04;
                }
                byMal.put(malId, m);
                report.append("\n  ").append(malId).append(' ').append(format).append(" season ").append(candidateSeason)
                        .append(" eps ").append(episodes).append(" sim ").append(fmt(similarity * 100)).append("% score ")
                        .append(fmt(score * 100)).append(' ').append(names.isEmpty() ? "" : names.get(0));
                boolean part2 = false;
                for (String name : names) part2 |= PART_TWO.matcher(name).find();
                // Split-cour shows: catalogs number cour 2 on from 13; AniSkip numbers it from 1.
                m.put("x_sim", similarity).put("x_season", candidateSeason).put("x_part2", part2);
                if (!part2 && candidateSeason == wanted && "TV".equals(format) && similarity > part1Similarity) {
                    part1Similarity = similarity;
                    part1Episodes = episodes;
                }
                if (score > bestScore) {
                    secondId = bestId; secondScore = bestScore; secondSim = bestSim;
                    secondSeason = bestSeason; secondEpisodes = bestEpisodes;
                    bestScore = score;
                    bestId = malId;
                    bestSim = similarity;
                    bestSeason = candidateSeason;
                    bestEpisodes = episodes;
                    bestYear = candYear;
                    bestFormat = format;
                    bestIsPart2 = part2;
                } else if (malId != bestId && score > secondScore) {
                    secondId = malId; secondScore = score; secondSim = similarity;
                    secondSeason = candidateSeason; secondEpisodes = episodes;
                }
            }
            if (bestScore >= 1.3) break; // exact title, right season, TV: no need for more searches
        }
        logger.log("AniList: candidates" + report + "\n  -> " + bestId + " (score " + fmt(bestScore * 100) + ")");
        boolean strict = evidence != EVIDENCE_ANIME;
        boolean layout = seasonEps != null && wanted <= seasonEps.length && seasonEps[wanted - 1] > 0;
        if (layout && (wanted > 1 || (bestEpisodes > 0 && episode > bestEpisodes))) {
            // SP-322: Stremio's season layout says where a season starts; a title marker ("Season 2 Part 2"
            // is Tokyo Revengers' third season there) never overrides it.
            int[] counted = countChain(byMal, wanted, episode, seasonEps, strict, base, fetcher, logger);
            if (counted != null) return counted;
            if (wanted > 1 && !(bestId > 0 && bestSeason == wanted && bestEpisodes == seasonEps[wanted - 1])) {
                logger.log("AniList: season " + wanted + " not placed by the episode counts, match refused");
                return new int[]{0, episode};
            }
        } else if (wanted > 1 && !(bestId > 0 && bestSeason == wanted && bestScore >= 0.6)) {
            // Named cours/arcs carry no season marker: walk the sequel chain from season 1.
            int[] target = sequelChain(byMal, wanted, episode, strict, base, fetcher, logger);
            if (target != null) return target;
            if (bestSeason != wanted) {
                logger.log("AniList: no entry for season " + wanted + ", match refused");
                return new int[]{0, episode};
            }
        }
        if (bestScore < 0.6) return new int[]{0, episode};
        // A different series whose title matches better must not lose only on the format bonus.
        boolean bestHolds = bestEpisodes == 0 || episode <= bestEpisodes;
        boolean secondHolds = secondEpisodes == 0 || episode <= secondEpisodes;
        if (secondId > 0 && secondId != bestId && secondSeason == wanted && (!bestHolds || secondHolds)
                && ((secondSim > bestSim && bestScore - secondScore <= 0.4) || bestScore - secondScore <= 1e-9)) {
            logger.log("AniList: near-tie between " + bestId + " (score " + fmt(bestScore * 100) + ") and "
                    + secondId + " (score " + fmt(secondScore * 100) + "), match refused");
            return new int[]{0, episode};
        }
        boolean strictFormatOk = isMainFormat(bestFormat, true) || ("OVA".equals(bestFormat) && bestEpisodes >= 2);
        if (strict && wanted == 1 && catalogYear > 0 && bestYear > 0 && Math.abs(bestYear - catalogYear) >= 3) {
            logger.log("AniList: no anime evidence and start year mismatch (catalog " + catalogYear
                    + " vs AniList " + bestYear + "), match refused");
            return new int[]{0, episode};
        }
        if (strict && !(bestSim >= 0.85 && strictFormatOk
                && (bestEpisodes == 0 || episode <= bestEpisodes))) {
            logger.log("AniList: no anime evidence and the match is not strict enough (sim "
                    + fmt(bestSim * 100) + "%, " + bestFormat + "), match refused");
            return new int[]{0, episode};
        }
        if (bestIsPart2 && part1Episodes > 0 && episode > part1Episodes) {
            return new int[]{bestId, episode - part1Episodes};
        }
        return new int[]{bestId, episode};
    }

    private static final String ANILIST_FIELDS = "idMal format episodes startDate { year month day } "
            + "title { romaji english native } synonyms "
            + "relations { edges { relationType node { idMal format episodes startDate { year month day } "
            + "title { romaji english } } } }";

    private static boolean isMainFormat(String format, boolean allowShort) {
        return "TV".equals(format) || "ONA".equals(format) || (allowShort && "TV_SHORT".equals(format));
    }

    /** yyyymmdd of an AniList FuzzyDate, 99999999 when unknown (sorts last). */
    private static int aniDate(JSONObject date) {
        int year = date == null ? 0 : date.optInt("year", 0);
        if (year <= 0) return 99999999;
        return year * 10000 + date.optInt("month", 1) * 100 + date.optInt("day", 1);
    }

    /**
     * Season N of a franchise = N-1 SEQUEL hops from its season-1 TV/ONA entry (movies, specials
     * and OVAs are never seasons; several sequels: the earliest start date). The whole chain is
     * usually inside the search results already; a missing link costs one AniList query.
     * Returns {malId, episode} or null when the chain does not reach the wanted season.
     */
    private static int[] sequelChain(Map<Integer, JSONObject> byMal, int wanted, int episode, boolean strict, String base,
                                     AniListFetcher fetcher, DebugLogger logger) throws Exception {
        JSONObject root = chainRoot(byMal, strict);
        if (root == null) return null;
        JSONObject current = root;
        int hop = 1;
        for (int guard = 0; hop < wanted && guard < 3 * wanted; guard++) {
            JSONObject next = null;
            JSONObject relations = current.optJSONObject("relations");
            JSONArray edges = relations == null ? null : relations.optJSONArray("edges");
            for (int i = 0; edges != null && i < edges.length(); i++) {
                JSONObject edge = edges.optJSONObject(i);
                JSONObject node = edge == null ? null : edge.optJSONObject("node");
                if (node == null || !"SEQUEL".equals(edge.optString("relationType"))
                        || node.optInt("idMal", 0) <= 0 || !isMainFormat(node.optString("format", ""), false)) continue;
                if (next == null || aniDate(node.optJSONObject("startDate")) < aniDate(next.optJSONObject("startDate"))) {
                    next = node;
                }
            }
            if (next == null) return null;
            int nextMal = next.optInt("idMal", 0);
            JSONObject full = byMal.get(nextMal);
            // "Part 2" / "2nd cour" is the second half of a season, not the next season: walk through it.
            JSONObject nextTitle = next.optJSONObject("title");
            boolean partTwo = nextTitle != null && (PART_TWO.matcher(nextTitle.optString("romaji", "")).find()
                    || PART_TWO.matcher(nextTitle.optString("english", "")).find());
            // A sequel of a different show (next-generation spin-off) is not the next season.
            double hopSim = Math.max(full != null && full.has("x_sim") ? full.optDouble("x_sim", 0) : 0, hopSimilarity(base, next));
            if (!partTwo && hopSim < (strict ? 0.85 : 0.5)) {
                logger.log("AniList: sequel chain hop -> " + nextMal + " title mismatch (sim "
                        + fmt(hopSim * 100) + "%), chain refused");
                return null;
            }
            if (full == null && (hop < wanted - 1 || partTwo)) {
                JSONObject body = new JSONObject()
                        .put("query", "query ($id: Int) { Media(idMal: $id, type: ANIME) { " + ANILIST_FIELDS + " } }")
                        .put("variables", new JSONObject().put("id", nextMal));
                JSONObject resp = fetcher.query(body.toString());
                JSONObject data = resp == null ? null : resp.optJSONObject("data");
                full = data == null ? null : data.optJSONObject("Media");
                if (full == null) return null;
            }
            logger.log("AniList: sequel chain hop " + hop + " -> " + nextMal + " " + next.optString("format", "")
                    + " eps " + next.optInt("episodes", 0));
            if (hop == wanted - 1 && !partTwo) {
                int episodes = next.isNull("episodes") ? 0 : next.optInt("episodes", 0);
                if (episodes > 0 && episode > episodes) return null;
                logger.log("AniList: sequel chain S1 -> S" + wanted + " = " + nextMal);
                return new int[]{nextMal, episode};
            }
            current = full;
            if (!partTwo) hop++;
        }
        return null;
    }

    /**
     * SP-322: entry and episode of Stremio season {@code wanted} episode {@code episode}, counting episodes
     * along the TV/ONA sequel chain from season 1. Season N starts after the episodes Cinemeta lists for
     * seasons 1..N-1, so it must begin exactly where an entry begins ("Part 2" entries count like any other)
     * and end where an entry ends (a finished entry running past it is another layout); an episode past an
     * entry's length continues into its sequel. When the counts do not line up, one more walk skips short
     * side entries (1-4 episode specials between seasons). Null when nothing lines up: no guess.
     */
    private static int[] countChain(Map<Integer, JSONObject> byMal, int wanted, int episode, int[] seasonEps,
                                    boolean strict, String base, AniListFetcher fetcher, DebugLogger logger)
            throws Exception {
        JSONObject root = chainRoot(byMal, strict);
        if (root == null || mainRelation(root, "PREQUEL") != null) return null;
        int[] r = countWalk(root, byMal, wanted, episode, seasonEps, strict, base, false, fetcher, logger);
        if (r != null && r[0] < 0) {
            r = countWalk(root, byMal, wanted, episode, seasonEps, strict, base, true, fetcher, logger);
        }
        if (r == null || r[0] <= 0) return null;
        logger.log("AniList: season layout S" + wanted + "E" + episode + " -> " + r[0] + " episode " + r[1]);
        return r;
    }

    /** One count walk: {mal, episode}; {-1, 0} when the counts do not line up; null when the chain gives out. */
    private static int[] countWalk(JSONObject root, Map<Integer, JSONObject> byMal, int wanted, int episode,
                                   int[] seasonEps, boolean strict, String base, boolean skipSide,
                                   AniListFetcher fetcher, DebugLogger logger) throws Exception {
        int start = 0;
        for (int s = 1; s < wanted; s++) start += seasonEps[s - 1];
        int end = start + seasonEps[wanted - 1], want = start + episode, before = 0, hitAt = 0;
        JSONObject cur = root, hit = null;
        boolean closed = false; // the walk reached the season's end (or an airing entry)
        for (int hop = 0; hop < 40; hop++) {
            int eps = cur.isNull("episodes") ? 0 : cur.optInt("episodes", 0);
            JSONObject next = mainRelation(cur, "SEQUEL");
            boolean side = cur != root && eps >= 1 && eps <= 4;
            // A 1-4 episode entry inside a longer season is a side special: walk again past it.
            if (side && !skipSide && before >= start && eps < seasonEps[wanted - 1]) return new int[]{-1, 0};
            if (!(skipSide && side)) {
                if (hit == null && before >= start && (eps <= 0 || want <= before + eps)) {
                    hit = cur;
                    hitAt = before;
                }
                if (hit == null && (eps <= 0 || (before < start && before + eps > start))) return new int[]{-1, 0};
                if (hit != null && (eps <= 0 || before + eps == end)) { // airing, or the season ends here
                    closed = true;
                    break;
                }
                if (hit != null && before + eps > end) {
                    // The season ends inside this entry: only an entry still airing may run past Cinemeta's list.
                    String status = next != null ? "" : statusOf(cur.optInt("idMal", 0), fetcher);
                    if (!"RELEASING".equals(status) && !"NOT_YET_RELEASED".equals(status)) {
                        logger.log("AniList: season " + wanted + " ends inside " + cur.optInt("idMal", 0)
                                + (skipSide ? " (side entries skipped)" : ""));
                        return new int[]{-1, 0};
                    }
                    closed = true;
                    break;
                }
                before += eps;
            }
            if (next == null) break;
            int nextMal = next.optInt("idMal", 0);
            JSONObject nextTitle = next.optJSONObject("title");
            boolean partTwo = nextTitle != null && (PART_TWO.matcher(nextTitle.optString("romaji", "")).find()
                    || PART_TWO.matcher(nextTitle.optString("english", "")).find());
            JSONObject full = byMal.get(nextMal);
            double hopSim = Math.max(full != null ? full.optDouble("x_sim", 0) : 0, hopSimilarity(base, next));
            if (!partTwo && hopSim < (strict ? 0.85 : 0.5)) break; // a sequel of another show ends the chain
            if (full == null || full.optJSONObject("relations") == null) {
                JSONObject resp = fetcher.query(new JSONObject()
                        .put("query", "query ($id: Int) { Media(idMal: $id, type: ANIME) { " + ANILIST_FIELDS + " } }")
                        .put("variables", new JSONObject().put("id", nextMal)).toString());
                JSONObject data = resp == null ? null : resp.optJSONObject("data");
                full = data == null ? null : data.optJSONObject("Media");
                if (full == null || full.optInt("idMal", 0) != nextMal) return null;
                byMal.put(nextMal, full);
            }
            cur = full;
        }
        if (hit != null && skipSide && !closed) return new int[]{-1, 0}; // a walk past side entries must close exactly
        return hit == null ? null : new int[]{hit.optInt("idMal", 0), want - hitAt};
    }

    /** SP-322: AniList status of one MAL entry ("FINISHED", "RELEASING", ...), "" when unknown. */
    private static String statusOf(int mal, AniListFetcher fetcher) throws Exception {
        JSONObject resp = fetcher.query(new JSONObject()
                .put("query", "query ($id: Int) { Media(idMal: $id, type: ANIME) { status } }")
                .put("variables", new JSONObject().put("id", mal)).toString());
        JSONObject data = resp == null ? null : resp.optJSONObject("data");
        JSONObject media = data == null ? null : data.optJSONObject("Media");
        return media == null ? "" : media.optString("status", "");
    }

    /** SP-322: the earliest TV/ONA relation of this type (SEQUEL / PREQUEL) that has a MAL id, or null. */
    private static JSONObject mainRelation(JSONObject media, String type) {
        JSONObject relations = media.optJSONObject("relations");
        JSONArray edges = relations == null ? null : relations.optJSONArray("edges");
        JSONObject best = null;
        for (int i = 0; edges != null && i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node == null || !type.equals(edge.optString("relationType"))
                    || node.optInt("idMal", 0) <= 0 || !isMainFormat(node.optString("format", ""), false)) continue;
            if (best == null || aniDate(node.optJSONObject("startDate")) < aniDate(best.optJSONObject("startDate"))) {
                best = node;
            }
        }
        return best;
    }

    /** Season-1 root of a franchise in the search results: closest title among TV/ONA entries without a season marker. */
    private static JSONObject chainRoot(Map<Integer, JSONObject> byMal, boolean strict) {
        JSONObject root = null;
        for (JSONObject m : byMal.values()) {
            if (m.optInt("x_season", 0) != 1 || m.optBoolean("x_part2", false)
                    || !isMainFormat(m.optString("format", ""), false)) continue;
            double sim = m.optDouble("x_sim", 0);
            if (sim < (strict ? 0.85 : 0.6)) continue;
            if (root == null || sim > root.optDouble("x_sim", 0) + 1e-9
                    || (Math.abs(sim - root.optDouble("x_sim", 0)) <= 1e-9
                    && aniDate(m.optJSONObject("startDate")) < aniDate(root.optJSONObject("startDate")))) root = m;
        }
        return root;
    }

    private static final Pattern PART_TWO = Pattern.compile("(?i)(?:part|cour)\\s*(?:2|ii)\\b|2nd\\s+cour");

    private static int seasonMarker(String name, String base) {
        String trimmed = stripYearRange(name);
        Matcher matcher = CANDIDATE_SEASON.matcher(trimmed);
        if (!matcher.find()) return 1;
        if (matcher.group(1) != null) return parseInt(matcher.group(1));
        if (matcher.group(2) != null) return parseInt(matcher.group(2));
        int bare = bareSeason(matcher, trimmed, base);
        if (bare >= 0) return bare;
        String word = (matcher.group(3) != null ? matcher.group(3) : matcher.group(4)).toLowerCase(Locale.US);
        switch (word) {
            case "second": case "ii": return 2;
            case "third": case "iii": return 3;
            case "fourth": case "iv": return 4;
            default: return 5;
        }
    }

    /** Trailing "2"/"S2" is a season only when what precedes it is the searched title itself; -1 = no bare match. */
    private static int bareSeason(Matcher matcher, String trimmed, String base) {
        String digits = matcher.group(5) != null ? matcher.group(5) : matcher.group(6);
        if (digits == null) return -1;
        int season = parseInt(digits);
        return season >= 2 && season < 20 && normTitle(trimmed.substring(0, matcher.start())).equals(base) ? season : 1;
    }

    /** Title with trailing (YYYY) and season markers removed; an invalid bare trailing number ("Mob Psycho 100") stays. */
    private static String plainTitle(String name, String base) {
        String trimmed = stripYearRange(name);
        Matcher matcher = CANDIDATE_SEASON.matcher(trimmed);
        StringBuffer stripped = new StringBuffer();
        while (matcher.find()) {
            if (bareSeason(matcher, trimmed, base) == 1) continue;
            matcher.appendReplacement(stripped, " ");
        }
        matcher.appendTail(stripped);
        return normTitle(stripped.toString());
    }

    /** Season-stripped title similarity of a sequel node; single-word titles also get a character pass. */
    private static double hopSimilarity(String base, JSONObject node) {
        JSONObject title = node == null ? null : node.optJSONObject("title");
        double best = 0;
        for (String key : new String[]{"romaji", "english"}) {
            String name = title == null ? "" : title.optString(key, "");
            if (name.length() == 0) continue;
            String plain = plainTitle(name, base);
            best = Math.max(best, dice(base, plain));
            if (base.indexOf(' ') < 0 && plain.indexOf(' ') < 0) best = Math.max(best, charDice(base, plain));
        }
        return best;
    }

    /** Dice coefficient on character bigrams; for one-word titles word dice can only be 0 or 1. */
    private static double charDice(String a, String b) {
        if (a.length() < 2 || b.length() < 2) return 0;
        Set<String> left = new HashSet<>(), right = new HashSet<>();
        for (int i = 0; i + 1 < a.length(); i++) left.add(a.substring(i, i + 2));
        for (int i = 0; i + 1 < b.length(); i++) right.add(b.substring(i, i + 2));
        int common = 0;
        for (String pair : left) if (right.contains(pair)) common++;
        return 2.0 * common / (left.size() + right.size());
    }

    static int parseStartYear(String text) {
        if (text == null || text.length() < 4) return 0;
        Matcher m = YEAR.matcher(text);
        return m.find() ? parseInt(m.group(1)) : 0;
    }

    static int extractTrailingStartYear(String value) {
        String text = value == null ? "" : value.trim();
        try {
            Matcher m = TRAILING_YEAR_RANGE.matcher(text);
            return m.find() ? parseStartYear(m.group()) : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Drops a trailing year range from a title before it is searched; returns the input if nothing else is left. */
    static String stripYearRange(String value) {
        String text = value == null ? "" : value.trim();
        try {
            String stripped = TRAILING_YEAR_RANGE.matcher(text).replaceFirst("").trim();
            return stripped.length() > 0 ? stripped : text;
        } catch (Throwable ignored) {
            return text;
        }
    }

    private static String normTitle(String value) {
        String result = safe(value).toLowerCase(Locale.US).replace("’", "").replace("'", "");
        // SP-199: strip Latin combining marks (sû -> su, Yū -> Yu) while preserving CJK kana dakuten (゙/゚).
        result = java.text.Normalizer.normalize(
                java.text.Normalizer.normalize(result, java.text.Normalizer.Form.NFD)
                        .replaceAll("[\\u0300-\\u036f]+", ""),
                java.text.Normalizer.Form.NFC);
        return result.replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }

    /** Dice coefficient on word sets; 1.0 = same words or identical alphanumeric compound ("ghost files" == "ghostfiles"). */
    private static double dice(String a, String b) {
        if (a.length() == 0 || b.length() == 0) return 0;
        if (a.equals(b)) return 1;
        String compactA = a.replace(" ", "");
        if (compactA.length() >= 4 && compactA.equals(b.replace(" ", ""))) return 1;
        Set<String> left = new HashSet<>(java.util.Arrays.asList(a.split(" ")));
        Set<String> right = new HashSet<>(java.util.Arrays.asList(b.split(" ")));
        int common = 0;
        for (String word : left) if (right.contains(word)) common++;
        return 2.0 * common / (left.size() + right.size());
    }

    /**
     * IntroDB for shows and movies. Lookup order for non-anime:
     * (a) an IMDb id from the stream/metadata, as before;
     * (b) else a keyless Cinemeta search by the cleaned show title (series catalog
     * for episodes, movie catalog for movies), exact normalized name match only;
     * (c) then TheIntroDB with that id + season/episode (+ duration_ms when known),
     * retrying a miss by tvdb_id and then tmdb_id (ids from a keyless Cinemeta
     * meta lookup, cached per show);
     * (d) then IntroDB.app for missing segment types (a real mid-episode OP
     * replaces a 0.0s TheIntroDB OP and evicts overlapping mislabeled
     * "credits"; a TheIntroDB early "credits" with no OP anywhere is promoted).
     * Runs on a NETWORK thread, never on the main thread, and never blocks AniSkip
     * (separate thread) or chapter skipping.
     */
    // ------------------------------------------------------------ IntroDB chain (staged)

    private interface IntroSink {
        void partial(List<Segment> snapshot);
    }

    /** Starts the clock of the source running on this thread (own budget, own failure flag). */
    private static void beginSource(long budgetMs) {
        DEADLINE_MS.set(SystemClock.uptimeMillis() + budgetMs);
        SOURCE_FAILED.set(new boolean[1]);
    }

    private static void endSource() {
        DEADLINE_MS.remove();
        SOURCE_FAILED.remove();
    }

    /** The source on this thread FAILED (not "no data"): the caller will refetch it. */
    private static void markSourceFailed() {
        boolean[] flag = SOURCE_FAILED.get();
        if (flag != null) flag[0] = true;
    }

    private static boolean sourceFailed() {
        boolean[] flag = SOURCE_FAILED.get();
        return flag != null && flag[0];
    }

    private static void clearSourceFailed() {
        boolean[] flag = SOURCE_FAILED.get();
        if (flag != null) flag[0] = false;
    }

    /**
     * Cinemeta -> TheIntroDB -> IntroDB.app -> SkipDB for one episode, one stage at a time.
     * Every stage has its own budget (the chain total is capped), reports "failed" apart
     * from "no data", and publishes a cumulative snapshot as soon as it finishes. A refetch
     * runs only the failed stages; results of stages that succeeded are kept.
     */
    private static final class IntroChain {
        static final String CINEMETA = "Cinemeta";
        static final String THEINTRODB = "TheIntroDB";
        static final String APP = "IntroDB.app";
        static final String SKIPDB = "SkipDB";
        private final Object runLock = new Object();
        private final android.content.Context ctx;
        private final String rawImdbId;
        private final String title;
        private final int season;
        private final int episode;
        private final long episodeLength;
        private final long ownRuntimeMs;
        private boolean deferSkipDb;
        private boolean skipOk;
        private IntroChain prior;
        volatile boolean superseded;
        /** Set once this chain's run() has fully finished (under runLock); a newer
         * same-episode chain copies the handoff only then, otherwise it refetches
         * instead of blocking on the in-flight run's lock. */
        volatile boolean runDone;
        private String id;
        private List<Segment> ownList;
        private List<Segment> theIntroList;
        private boolean theIntroOk;
        private double theIntroGroupSec;
        private List<Segment> appList;
        private boolean appOk;
        private List<Segment> skipList;
        private List<Segment> result = new ArrayList<Segment>();

        IntroChain(android.content.Context ctx, String imdbId, String title, int season, int episode,
                   long episodeLength) {
            this(ctx, imdbId, title, season, episode, episodeLength, episodeLength * 1000L, false, null);
        }

        IntroChain(android.content.Context ctx, String imdbId, String title, int season, int episode,
                   long episodeLength, long runtimeMs) {
            this(ctx, imdbId, title, season, episode, episodeLength, runtimeMs, false, null);
        }

        IntroChain(android.content.Context ctx, String imdbId, String title, int season, int episode,
                   long episodeLength, long runtimeMs, boolean deferSkipDb, IntroChain prior) {
            this.ctx = ctx;
            this.rawImdbId = safe(imdbId);
            this.id = this.rawImdbId;
            this.title = safe(title);
            this.season = season;
            this.episode = episode;
            this.episodeLength = episodeLength;
            this.ownRuntimeMs = runtimeMs;
            this.deferSkipDb = deferSkipDb;
            this.prior = prior;
        }

        boolean sameEpisode(String imdbId, String t, int s, int e) {
            if (season != s || episode != e) return false;
            String a = safe(imdbId);
            if (a.length() > 0 && rawImdbId.length() > 0) return a.equals(rawImdbId);
            if (a.length() > 0 && id.length() > 0) return a.equals(id);
            if (a.length() > 0 || rawImdbId.length() > 0 || id.length() > 0) return false;
            return title.length() > 0 && title.equals(safe(t));
        }

        List<Segment> result() {
            return result;
        }

        /**
         * Raw per-source ranges (own times excluded): TheIntroDB, IntroDB.app and SkipDB
         * answers before assembling dedupes them. Evidence for the detector-first quorum:
         * what each database actually said, still available at merge time. Pure.
         */
        List<Segment> rawRanges() {
            List<Segment> out = new ArrayList<Segment>();
            if (theIntroList != null) out.addAll(theIntroList);
            if (appList != null) out.addAll(appList);
            if (skipList != null) out.addAll(skipList);
            return out;
        }

        private static boolean beginStage(long stageMs, long chainEnd) {
            long remaining = chainEnd - SystemClock.uptimeMillis();
            if (remaining <= 0) return false;
            beginSource(Math.min(stageMs, remaining));
            return true;
        }

        /** Runs the stages named in {@code only} (everything when null); returns the failed ones. */
        Set<String> run(Set<String> only, IntroSink sink, DebugLogger logger) {
            IntroChain handoff = (only == null || only.contains(CINEMETA)) ? prior : null;
            if (handoff != null && handoff.runDone) {
                synchronized (handoff.runLock) {
                    if (id.length() == 0 && handoff.id != null && handoff.id.length() > 0) {
                        id = handoff.id;
                    }
                    if (reuseTheIntroDb(handoff.theIntroOk,
                            handoff.theIntroList == null || handoff.theIntroList.isEmpty(),
                            handoff.theIntroGroupSec, episodeLength)) {
                        theIntroList = handoff.theIntroList;
                        theIntroGroupSec = handoff.theIntroGroupSec;
                        theIntroOk = true;
                    }
                    if (reuseIntroDbApp(handoff.appOk)) {
                        appList = handoff.appList;
                        appOk = true;
                    }
                }
            }
            prior = null;
            synchronized (runLock) {
                runDone = false;
                try {
                    return runLocked(only, sink, logger);
                } finally {
                    runDone = true;
                }
            }
        }

        private Set<String> runLocked(Set<String> only, IntroSink sink, DebugLogger logger) {
            Set<String> failed = new java.util.LinkedHashSet<String>();
            // A failed title lookup blocks every later stage, so refetching it refetches all.
            boolean all = only == null || only.contains(CINEMETA);
            long chainEnd = SystemClock.uptimeMillis() + CHAIN_BUDGET_MS;
            boolean isMovie = false; // movies never reach the lookups (Session.resolveKind)
            if (season <= 0 || episode <= 0) {
                logger.log("IntroDB skipped: no season/episode (S" + season + "E" + episode + ")");
                return failed;
            }
            if (superseded) return failed;
            if (id.length() == 0 && title.length() > 0 && all) {
                if (beginStage(CINEMETA_BUDGET_MS, chainEnd)) {
                    try {
                        id = cinemetaImdbId(ctx, title, isMovie, logger);
                        if (id.length() == 0 && sourceFailed()) failed.add(CINEMETA);
                    } finally {
                        endSource();
                    }
                } else {
                    failed.add(CINEMETA);
                }
            }
            if (failed.contains(CINEMETA)) {
                logger.log("IntroDB: title lookup failed, later stages wait for the refetch");
                return failed;
            }
            if (id.length() == 0) {
                logger.log("IntroDB skipped: no IMDb id found");
                return failed;
            }
            logger.log("IntroDB: imdb = " + id);
            if (superseded) return failed;
            if (ownList == null && isImdbId(id)) {
                if (beginStage(OWN_TIMES_BUDGET_MS, chainEnd)) {
                    try {
                        ownList = fetchOwnSegments(logger);
                    } finally {
                        endSource();
                    }
                } else {
                    ownList = new ArrayList<Segment>();
                }
                sink.partial(assemble(QUIET));
            }
            if (all && theIntroOk) {
                logger.log("IntroDB: reused open lookup");
                sink.partial(assemble(QUIET));
            } else if (!superseded && (all || only.contains(THEINTRODB))) {
                if (beginStage(THEINTRODB_BUDGET_MS, chainEnd)) {
                    try {
                        String tvdbId = "";
                        String tmdbId = "";
                        boolean idsFailed = false;
                        if (isImdbId(id)) {
                            String[] ids = cinemetaIds(ctx, id, isMovie, logger);
                            tvdbId = ids[0];
                            tmdbId = ids[1];
                            idsFailed = sourceFailed();
                            clearSourceFailed();
                        }
                        JSONObject response = theIntroDbQuery(id, tvdbId, tmdbId, season, episode, episodeLength,
                                logger);
                        long gMs = response != null && !response.isNull("group_duration_ms")
                                ? response.optLong("group_duration_ms", -1L) : -1L;
                        theIntroGroupSec = gMs > 0 ? gMs / 1000.0 : 0.0;
                        List<Segment> parsed = parseTheIntroDb(response, episodeLength, logger);
                        theIntroList = parsed;
                        // The imdb query answered; a missing tvdb/tmdb fallback only matters without data.
                        if (idsFailed && parsed.isEmpty()) failed.add(THEINTRODB);
                        else theIntroOk = true;
                    } catch (Exception error) {
                        logger.log("ERROR IntroDB: " + error.getClass().getSimpleName() + ": "
                                + safe(error.getMessage()));
                        failed.add(THEINTRODB);
                    } finally {
                        endSource();
                    }
                } else {
                    failed.add(THEINTRODB);
                }
                sink.partial(assemble(QUIET));
            }
            boolean keyed = isImdbId(id) && season > 0 && episode > 0;
            if (keyed && all && appOk) {
                logger.log("IntroDB.app: reused open lookup");
                sink.partial(assemble(QUIET));
            } else if (keyed && !superseded && (all || only.contains(APP))) {
                if (beginStage(INTRODB_APP_BUDGET_MS, chainEnd)) {
                    try {
                        List<Segment> got = fetchIntroDbApp(id, season, episode, logger);
                        if (sourceFailed()) failed.add(APP);
                        else {
                            appList = got;
                            appOk = true;
                        }
                    } finally {
                        endSource();
                    }
                } else {
                    failed.add(APP);
                }
                sink.partial(assemble(QUIET));
            }
            // SkipDB always runs on a full run once duration is known (or on explicit post-cap stage run):
            // it also narrows earlier windows (partials already applied above, so no viewer wait is added).
            boolean runSkip = keyed && !skipOk && ((all && !deferSkipDb) || (only != null && only.contains(SKIPDB)));
            if (runSkip && !superseded) {
                if (beginStage(SKIPDB_BUDGET_MS, chainEnd)) {
                    try {
                        List<Segment> got = fetchSkipDb(id, season, episode, episodeLength, logger);
                        if (sourceFailed()) failed.add(SKIPDB);
                        else { skipList = got; skipOk = true; }
                    } finally {
                        endSource();
                    }
                } else {
                    failed.add(SKIPDB);
                }
            } else if (keyed && all && deferSkipDb) {
                logger.log("SkipDB deferred: waiting for episode duration");
            }
            result = assemble(logger);
            return failed;
        }

        /** Own times for this episode (empty when no entry matches this runtime); never a failure. */
        private List<Segment> fetchOwnSegments(DebugLogger logger) {
            List<Segment> out = new ArrayList<Segment>();
            try {
                long runtimeMs = ownRuntimeMs > 0 ? ownRuntimeMs : episodeLength * 1000L;
                List<OwnTimes.Entry> entries = OwnTimes.forEpisode(OWN_FETCHER, id, season, episode,
                        runtimeMs, System.currentTimeMillis());
                for (OwnTimes.Entry e : entries) {
                    out.add(new Segment(e.startMs / 1000.0, e.endMs / 1000.0, e.label, OwnTimes.SOURCE));
                    logger.log("Segment Own times: " + e.label + " " + fmt3(e.startMs / 1000.0) + "s -> "
                            + fmt3(e.endMs / 1000.0) + "s (file length " + e.fileMs + "ms, runtime "
                            + runtimeMs + "ms)");
                }
            } catch (Throwable ignored) {
                // No usable own times: the online sources work exactly as before.
            }
            return out;
        }

        /** Narrows cur by every raw window that agrees with orig (the un-narrowed first source) within 15 s. */
        private Segment narrowFrom(Segment cur, Segment orig, List<Segment> raws, DebugLogger logger) {
            if (raws == null) return cur;
            for (Segment raw : raws) {
                if (raw == orig || !raw.label.equals(orig.label)) continue;
                Segment probe = innerBounds(orig, raw, episodeLength, logger);
                if (probe != null) {
                    double[] folded = InnerBounds.combine(cur.startSeconds, cur.endSeconds,
                            probe.startSeconds, probe.endSeconds);
                    if (folded != null) {
                        double keptGroup = orig.groupDurationSeconds > 0 ? orig.groupDurationSeconds : probe.groupDurationSeconds;
                        cur = new Segment(folded[0], folded[1], orig.label,
                                cur == orig ? probe.source : cur.source + "+" + safe(raw.source),
                                false, keptGroup, cur.buttonOnly || probe.buttonOnly, orig.nullStart);
                    }
                }
            }
            return cur;
        }

        private List<Segment> assemble(DebugLogger logger) {
            return assemble(logger, true);
        }

        /** TheIntroDB first, then IntroDB.app, then SkipDB fill what is still missing. */
        private List<Segment> assemble(DebugLogger logger, boolean withSkipDb) {
            List<Segment> out = new ArrayList<Segment>();
            if (ownList != null) out.addAll(ownList);
            if (theIntroList != null) {
                for (Segment s : theIntroList) {
                    if (ownList != null && hasSegmentType(ownList, s.label)
                            && !(s.isCredits() && episodeLength > 0 && s.startSeconds < episodeLength * 0.40)) {
                        logger.log("Own times: replacing " + s.label + " from " + s.source
                                + " (" + s.startSeconds + "s -> " + s.endSeconds + "s)");
                        continue;
                    }
                    out.add(s);
                }
            }
            // IntroDB.app fills missing segment types and replaces a 0.0s TheIntroDB OP when
            // IntroDB.app has a mid-episode OP (startSeconds > 5.0s); overlapping early credits
            // are evicted by positionalSanity() in combine().
            if (appList != null) {
                for (Segment app : appList) {
                    if (app.isPostCredits()) {
                        // Protected scene marker, never a skippable type: kept once, extracted in combine().
                        if (!hasSegmentType(out, app.label)) {
                            out.add(app);
                            logger.log("Segment IntroDB.app: post_credits " + app.startSeconds
                                    + "s -> " + app.endSeconds + "s (protected, not skippable)");
                        }
                        continue;
                    }
                    if ("OP".equals(app.label)) {
                        for (int i = out.size() - 1; i >= 0; i--) {
                            Segment existing = out.get(i);
                            if ("OP".equals(existing.label) && existing.startSeconds <= 0.5 && app.startSeconds > 5.0
                                    && !OwnTimes.isOwn(existing.source)
                                    && !InnerBounds.zeroConflict(existing.startSeconds, existing.endSeconds,
                                            existing.source, app.startSeconds, app.endSeconds, app.source)) {
                                logger.log("IntroDB.app: replacing 0:00 IntroDB OP with mid-episode OP "
                                        + app.startSeconds + "s -> " + app.endSeconds + "s");
                                out.remove(i);
                            }
                        }
                    }
                    if (hasUsableTypeForFill(out, app.label, episodeLength, app.startSeconds)) {
                        logger.log("IntroDB.app: skipped " + app.label + ", TheIntroDB already has it");
                        continue;
                    }
                    if (overlapsBlocking(out, app)) {
                        logger.log("IntroDB.app: duplicate skipped (" + app.label + " " + app.startSeconds + "s)");
                        continue;
                    }
                    out.add(app);
                    logger.log("Segment IntroDB.app: " + app.label + " " + app.startSeconds
                            + "s -> " + app.endSeconds + "s");
                }
            }
            if (withSkipDb && skipList != null) {
                for (Segment s : skipList) {
                    if ("OP".equals(s.label)) {
                        for (int i = out.size() - 1; i >= 0; i--) {
                            Segment existing = out.get(i);
                            if ("OP".equals(existing.label) && existing.startSeconds <= 0.5 && s.startSeconds > 5.0
                                    && !InnerBounds.zeroConflict(existing.startSeconds, existing.endSeconds,
                                            existing.source, s.startSeconds, s.endSeconds, s.source)) {
                                logger.log("SkipDB: replacing 0:00 IntroDB OP with mid-episode OP "
                                        + s.startSeconds + "s -> " + s.endSeconds + "s");
                                out.remove(i);
                            }
                        }
                    }
                    if (hasUsableTypeForFill(out, s.label, episodeLength, s.startSeconds)) {
                        logger.log("SkipDB: skipped " + s.label + ", already have it");
                        continue;
                    }
                    if (overlapsBlocking(out, s)) {
                        logger.log("SkipDB: duplicate skipped (" + s.label + " " + s.startSeconds + "s)");
                        continue;
                    }
                    out.add(s);
                    logger.log("Segment SkipDB: " + s.label + " " + s.startSeconds + "s -> " + s.endSeconds + "s");
                }
            }
            // If TheIntroDB mislabeled an opening sequence in the first 40% of the episode
            // as "credits" with no separate OP anywhere, promote it to OP. Other sources keep
            // their label: combine()'s positional sanity drops early online credits.
            if (!hasUsableSegmentType(out, "OP", episodeLength)) {
                double maxIntroStart = episodeLength > 0 ? episodeLength * 0.40 : 300.0;
                for (int i = 0; i < out.size(); i++) {
                    Segment s = out.get(i);
                    if ("credits".equals(s.label) && !s.toEnd && "IntroDB".equals(s.source)
                            && s.startSeconds < maxIntroStart
                            && (episodeLength <= 0 || s.endSeconds < episodeLength * 0.5)) {
                        out.set(i, new Segment(s.startSeconds, s.endSeconds, "OP", s.source,
                                false, s.groupDurationSeconds, s.buttonOnly, s.nullStart));
                        logger.log("IntroDB: promoted early credits (" + s.startSeconds + "s -> "
                                + s.endSeconds + "s) to OP");
                        break;
                    }
                }
            }
            // An unknown start (read as 0:00, button-only) becomes automatic only when
            // another database family corroborates it: start within 5 s of 0:00 and end
            // within 5 s of the same end. IntroDB.app and SkipDB are one family here.
            for (int i = 0; i < out.size(); i++) {
                Segment s = out.get(i);
                if (!s.nullStart || !s.buttonOnly) continue;
                Segment hit = null;
                if (appList != null) {
                    for (Segment c : appList) {
                        if (c.label.equals(s.label) && nullStartCorroborated(
                                s.endSeconds, c.startSeconds, c.endSeconds)) { hit = c; break; }
                    }
                }
                if (hit == null && withSkipDb && skipList != null) {
                    for (Segment c : skipList) {
                        if (c.label.equals(s.label) && nullStartCorroborated(
                                s.endSeconds, c.startSeconds, c.endSeconds)) { hit = c; break; }
                    }
                }
                if (hit != null) {
                    out.set(i, s.trustedCopy());
                    logger.log("IntroDB: null start corroborated by " + hit.source + " ("
                            + hit.startSeconds + "-" + hit.endSeconds + "s): automatic");
                }
            }
            // Inner bounds, last, so fill/replace/promotion above keep raw inputs.
            for (int i = 0; i < out.size(); i++) {
                Segment orig = out.get(i);
                Segment cur = narrowFrom(orig, orig, theIntroList, logger);
                cur = narrowFrom(cur, orig, appList, logger);
                if (withSkipDb) cur = narrowFrom(cur, orig, skipList, logger);
                if (!cur.buttonOnly && ("OP".equals(orig.label) || orig.isRecap())) {
                    Segment hit = orig.zeroConflictIn(theIntroList);
                    if (hit == null) hit = orig.zeroConflictIn(appList);
                    if (hit == null && withSkipDb) hit = orig.zeroConflictIn(skipList);
                    if (hit != null) {
                        cur = cur.buttonOnlyCopy();
                        logger.log("Zero-start " + orig.label + " button only: [" + orig.source + "] "
                                + orig.startSeconds + "-" + orig.endSeconds + "s vs [" + hit.source + "] "
                                + hit.startSeconds + "-" + hit.endSeconds + "s");
                    }
                }
                if (cur != orig) out.set(i, cur);
            }
            return out;
        }
    }

    /**
     * Null-start reading for one TheIntroDB row (called only when start_ms is null).
     * A null start with a valid positive end means "from the beginning of the file" for
     * intro/recap: returns "zero" (the caller reads start as 0 and logs it). A null start
     * with no usable end is invalid ("drop"); credits with an unknown start stay invalid
     * ("drop": 0..end would skip the whole episode). Returns null for preview, whose
     * legacy silent-0.0 path in the parser is unchanged. Pure (no Android, no IO).
     */
    static String nullStartReading(String kind, boolean nullEnd, long endMs) {
        if ("intro".equals(kind) || "recap".equals(kind)) {
            return (nullEnd || endMs <= 0) ? "drop" : "zero";
        }
        if ("credits".equals(kind)) return "drop";
        return null;
    }

    /** A null start read as 0 is trusted on its own only for a short opening (end at
     * most 120 s: an opening that runs from the file start is the common case) whose
     * confidence reaches the floor the listener already uses for an automatic skip
     * (ListenerSource.MIN_CONF). A missing confidence never reaches it. Pure. */
    static boolean nullStartShortTrusted(long endMs, double confidence) {
        return endMs > 0L && endMs <= 120_000L
                && confidence >= app.tikkamasalla.stremio.oneahead.ListenerSource.MIN_CONF;
    }

    /** Corroboration for an unknown start: another source gives a start within 5 s of
     * 0:00 and an end within 5 s of the same end (the database-quorum edge tolerance,
     * EdgeMerge.DB_QUORUM_EDGE_S). Pure. */
    static boolean nullStartCorroborated(double endSeconds, double otherStartSeconds,
                                         double otherEndSeconds) {
        return Math.abs(otherStartSeconds) <= 5.0
                && Math.abs(otherEndSeconds - endSeconds) <= 5.0;
    }

    /**
     * True when a TheIntroDB row with a real start and no end runs to the end of the file
     * (credits/preview only): kept as to-end for resolveToEnd() in combine(). A null or 0
     * start is not a real start, and intro/recap with no end stay dropped. Pure.
     */
    static boolean nullEndToEnd(String kind, boolean nullStart, double start) {
        return !nullStart && start > 0.0 && ("credits".equals(kind) || "preview".equals(kind));
    }

    /** Head bytes of the identity read; equals OneAheadTrigger.HEAD_BYTES (the self-test compares the two). */
    static final int OPEN_HEAD_BYTES = 16 * 1024;

    /**
     * File identity (size, head hash) of the playing link for the stored one-ahead result, read at open. The
     * same read as OneAheadTrigger.probeIdentity, but with the caller's guard: the quiet-start governor held
     * that one for 8 s at episode open (buffering + 5 s), after the first 6 s of the intro had played.
     * Null on any failure; a partial head is refused, exactly as there.
     */
    static long[] probeOpenIdentity(String url, app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard) {
        // SP-77d: a fresh flag for every open probe. probeHead clears it too, but a refused
        // (non-direct) URL returns before probeHead; without this a shared NETWORK thread could
        // carry a stale TRUE into the failure release and falsely latch the media permanent.
        sp77dProbePermanentBox.set(Boolean.FALSE);
        if (!app.tikkamasalla.stremio.oneahead.OneAheadGate.isDirectHttp(url)) return null;
        return probeHead(url, guard);
    }

    /** The read itself (the self-test serves it from loopback, which isDirectHttp refuses). */
    static long[] probeHead(String url, app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard) {
        try {
            sp77dProbePermanentBox.set(Boolean.FALSE);
            if (url == null || guard.isCancelled()) return null;
            app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource source =
                    app.tikkamasalla.stremio.oneahead.OneAheadAndroid.source(url, guard,
                            new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(4_000_000L),
                            app.tikkamasalla.stremio.oneahead.OneAheadPlanner.PACE_INTERNAL_BPS);
            // SP-77d: through the shared 2-slot gate like the worker's target probe (loopback
            // stays exempt inside activeGate); fail fast on 429/503/509 so a backed-off gate
            // retries on the next poll instead of stalling the open fetch.
            source.sp67a2Kind = "resolve";
            source.failFastOnRateLimit = true;
            byte[] buf = new byte[OPEN_HEAD_BYTES];
            int n = 0;
            while (n < buf.length) {
                int got = source.read(n, buf, n, buf.length - n);
                if (got <= 0) break;
                n += got;
            }
            if (source.length() <= 0) { sp77dNotePermanentProbe(); return null; }
            if (n <= 0 || guard.isCancelled()) return null;
            if (n < Math.min((long) OPEN_HEAD_BYTES, source.length())) { sp77dNotePermanentProbe(); return null; }
            return new long[]{source.length(), app.tikkamasalla.stremio.oneahead.OneAheadGate.headHash(buf, 0, n)};
        } catch (Throwable t) { if (t instanceof DemuxException && sp77dPermanentKind(((DemuxException) t).kind)) sp77dNotePermanentProbe(); return null; }
    }

    /** SP-77d: gated probe dispatches per media (every open fetch proves the playing file). */
    static final int SP77D_MAX_PROBE_ATTEMPTS = 3;
    /** SP-77d: poll retry window (latest duration-free intro end). */
    static final long SP77D_INTRO_WINDOW_MS = 600_000L;

    /** SP-77d: per-probe permanent-failure flag (ThreadLocal: shared NETWORK pool). */
    private static final ThreadLocal<Boolean> sp77dProbePermanentBox = new ThreadLocal<Boolean>();

    /** SP-77d: records a permanent probe failure (no length, short body); test seam. */
    static void sp77dNotePermanentProbe() { sp77dProbePermanentBox.set(Boolean.TRUE); }

    /** SP-77d: takes the current probe's permanent flag (set at this probe's start). */
    static boolean sp77dTakePermanentFlag() { return Boolean.TRUE.equals(sp77dProbePermanentBox.get()); }

    /** SP-77d: a delayed release may clear the latch now (pure token + media + applied check). */
    static boolean sp77dReleaseGuard(boolean closed, int media, int curMedia, int ask, int curAsk,
            boolean applied) {
        return !closed && media == curMedia && ask == curAsk && !applied;
    }

    /** SP-77d: probe failures retry cannot fix (4xx/expired, no Range, changed file). Pure. */
    static boolean sp77dPermanentKind(DemuxException.Kind kind) {
        return kind == DemuxException.Kind.LINK_EXPIRED || kind == DemuxException.Kind.NO_RANGE_SUPPORT
                || kind == DemuxException.Kind.FILE_CHANGED;
    }

    /** SP-77d: a probe dispatch is still allowed (cap 3, never when permanent). Pure. */
    static boolean sp77dClaimAllowed(int attempts, boolean permanent) { return !permanent && attempts < SP77D_MAX_PROBE_ATTEMPTS; }

    /** SP-77d: the poll may retry a released ask now (pure core of the session gate). */
    static boolean sp77dRetryDueState(int attempts, boolean permanent, long nowMs, long nextAtMs,
            double posSec, long attachedAtMs, boolean gateBackedOff) {
        if (permanent || attempts >= SP77D_MAX_PROBE_ATTEMPTS) return false;
        if (nowMs < nextAtMs || gateBackedOff) return false;
        return !sp77dPastIntroWindow(posSec, nowMs, attachedAtMs);
    }

    /** SP-77d: postDelayed backoff after failed probe N: 5/15/30 s, at least the live gate backoff; -1 at cap. */
    static long sp77dRetryDelayMs(int attemptsUsed, long gateBackoffMs) {
        if (attemptsUsed < 1 || attemptsUsed > SP77D_MAX_PROBE_ATTEMPTS) return -1L;
        long base = attemptsUsed == 1 ? 5000L : attemptsUsed == 2 ? 15000L : 30000L;
        return Math.max(base, Math.max(0L, gateBackoffMs));
    }

    /** SP-77d: playback passed the intro window (a retry could no longer skip). Pure. */
    static boolean sp77dPastIntroWindow(double posSec, long nowMs, long attachedAtMs) {
        return posSec > 600.0 || (attachedAtMs > 0 && nowMs - attachedAtMs > SP77D_INTRO_WINDOW_MS);
    }

    /** Header bytes for one PK-15 candidate verification read (container header only, never the file). */
    static final int PK15_PROBE_BYTES = 64 * 1024;

    /** SP-193: the last playback poll of a player that reported no error, and whose it was (see sp193Tick). */
    static volatile Object sp193CleanBy;
    static volatile long sp193CleanAt;

    /**
     * SP-54a: audio track languages of one candidate stream url from its container header
     * (the same header-only shape as {@link #probeHead}), through the shared debrid gate
     * and resolve cache via NextPrep.fetchGatedRange: a cached CDN hit spends no resolve
     * permit and keeps its cached length, at most one re-resolve runs on
     * 401/403/404/410/451, and the parsed Retry-After arms the gate backoff on
     * 429/503/509. Null on any failure; an empty list reads as unknown (never confirmed).
     * NETWORK thread only, never the main thread. Never logs a URL or name.
     */
    static java.util.List<String> pk15ProbeLangs(String streamUrl) {
        try {
            if (streamUrl == null || !(streamUrl.startsWith("http://") || streamUrl.startsWith("https://"))) return null;
            byte[] head = NextPrep.fetchGatedRange(streamUrl, PK15_PROBE_BYTES,
                    "bytes=0-" + (PK15_PROBE_BYTES - 1),
                    app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared(),
                    app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache.shared());
            if (head == null || head.length < 16) return null;
            java.util.List<AudioPick.AudioTrack> tracks = AudioPick.parseHeaderAudio(head);
            java.util.List<String> langs = new java.util.ArrayList<String>();
            if (tracks != null) {
                for (AudioPick.AudioTrack t : tracks) {
                    if (t != null && t.lang != null && !t.lang.isEmpty()) langs.add(t.lang);
                }
            }
            return langs;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * May One-ahead fill this type now. After every real lookup answered: always (today's rule). Before that:
     * only the intro of a stored result for this very file that was verified at open. Credits wait: the
     * runtime is unknown in the first seconds and the credits-text merge runs only after the lookups.
     * A real source for the type still wins in any order (the fill skips types a real source has).
     */
    static boolean oneAheadMayFill(boolean lookupsDone, boolean storedVerified, String label) {
        return lookupsDone || (storedVerified && "OP".equals(label));
    }

    /**
     * SP-78e: in the owner's box-alone test mode (no chapters, no databases) the box-alone
     * segment fills as soon as it exists: chapters and databases may still run and log, but
     * never delay it. Normal mode (TestSources.ALL) is exactly the 3-arg rule above.
     */
    static boolean sp78eBoxAloneTest(String testMode) {
        return app.tikkamasalla.stremio.oneahead.OneAheadShow.sp78eBoxAloneTest(
                TestSources.withholdsKind(testMode, TestSources.CHAPTER),
                TestSources.withholdsKind(testMode, TestSources.DATABASE));
    }

    /** SP-78e test-mode fill: the 3-arg rule, or at once when the box-alone test mode is active. */
    static boolean oneAheadMayFill(boolean lookupsDone, boolean storedVerified, String label, String testMode) {
        // Review blocker: only the opening intro fills early; credits/outro/recap keep waiting for duration-gated rules.
        return oneAheadMayFill(lookupsDone, storedVerified, label) || (sp78eBoxAloneTest(testMode) && "OP".equals(label));
    }

    /** What the duration-dependent rules wait for the file's duration (the lookups themselves no longer wait). */
    static final long DURATION_WAIT_MS = 8000L;
    /**
     * An intro that starts by 120 s and ends by 600 s passes the two runtime rules for the intro (it starts before 60 % of
     * the runtime, it ends before the runtime + 5 s: dbSanityDrop, positionalSanity, isSaneForCoverage) for any runtime
     * of 600 s or more, so its acceptance does not depend on the duration. The start bound is tight so a wrong range on
     * a 3-4 minute episode (150-210 s) is not acted on in the wait.
     */
    static final double DURATION_FREE_START_MAX_S = 120.0;
    static final double DURATION_FREE_END_MAX_S = 600.0;
    /** Longest duration-free intro: a normal one is 60-120 s; a longer range may be a wrong row on a short episode. */
    static final double DURATION_FREE_LEN_MAX_S = 180.0;

    /**
     * The AniSkip answer of the request without the file length stays held from the moment the duration is known until the
     * length-carrying request has been started (fetchedLength set) and answered. With no duration ever (8 s cap) it acts as before.
     */
    static boolean aniHeld(boolean earlyLookups, boolean holdNow, boolean aniDone, long fetchedLength, long playerDurationMs) {
        return earlyLookups && !holdNow && (!aniDone || (fetchedLength == 0 && playerDurationMs > 0));
    }

    /** Lookups answered for detector-first and edge-merge: a stored detector result already here does not wait for the duration hold. */
    static boolean mergeAnswered(boolean oneAheadHasResult, boolean aniDone, boolean introDone, boolean durationHoldNow) {
        return oneAheadHasResult || aniDone && introDone && !durationHoldNow;
    }

    /**
     * Whether a detector range may replace a database range now. With both lookups answered always (as before); while one is
     * still pending (or refreshing) only when the replacement does not end later than the database range it replaces, so an
     * early merge can only bring a skip forward, never push it past what the unmerged range would have skipped to.
     */
    static boolean mergeMayMove(boolean aniDone, boolean introDone, double dbEnd, double detEnd) {
        return aniDone && introDone || detEnd <= dbEnd;
    }

    /** True while the lookups run without the duration: not known, the 8 s from the media being ready not over. */
    static boolean durationHold(boolean earlyLookups, long playerDurationMs, long now, long readySince) {
        return earlyLookups && playerDurationMs <= 0 && now - readySince < DURATION_WAIT_MS;
    }

    /** Defer AniSkip at length=0 during the early duration hold: durationFreeOffer never uses it and aniHeld discards it on refresh. */
    static boolean deferAniSkip(boolean earlyLookups, long episodeLength) {
        return earlyLookups && episodeLength <= 0L;
    }

    /** Defer SkipDB at length=0 during the early duration hold: shifted/out-of-range checks need the file duration. */
    static boolean deferSkipDb(boolean earlyLookups, long episodeLength) {
        return earlyLookups && episodeLength <= 0L;
    }

    /** IntroDB.app takes no duration parameter: reuse its open result whenever the open fetch succeeded. */
    static boolean reuseIntroDbApp(boolean prevOk) {
        return prevOk;
    }

    /**
     * TheIntroDB refresh reuse: skip a second HTTP request when the open fetch succeeded and either
     * returned no segments or returned a cut group within ANISKIP_LENGTH_TOLERANCE_S of our file.
     * An unknown cut on either side (no group duration, no file length yet) refetches, as does a
     * different cut (> 8 s off) or a prior failure.
     */
    static boolean reuseTheIntroDb(boolean prevOk, boolean prevEmpty, double prevGroupSec, long newLengthSec) {
        if (!prevOk) return false;
        if (prevEmpty) return false; // an empty length-0 answer proves nothing for a known length
        if (prevGroupSec <= 0 || newLengthSec <= 0) return false; // unknown cut: re-ask
        return !DbCutCheck.differentCut(prevGroupSec, (double) newLengthSec, ANISKIP_LENGTH_TOLERANCE_S);
    }

    /**
     * May this online segment be offered before the duration is known: a bounded intro in the first minutes whose source
     * does not depend on the file's length. AniSkip answers are filtered by length (a request without it returns
     * any cut) and own times need the runtime, so they wait; credits, recaps, previews and to-end ranges are judged by it.
     */
    static boolean durationFreeOffer(String label, boolean toEnd, double start, double end, String source) {
        if (!"OP".equals(label) || toEnd) return false;
        if (!(start >= 0.0) || !(end > start)) return false;
        if (start > DURATION_FREE_START_MAX_S || end > DURATION_FREE_END_MAX_S || end > start + DURATION_FREE_LEN_MAX_S) return false;
        String s = source == null ? "" : source.toLowerCase(java.util.Locale.US);
        return !s.contains("aniskip") && !OwnTimes.isOwn(source);
    }

    /** The duration-free part of an online list, or null when nothing of it may be offered yet (as if none had arrived). */
    private static List<Segment> durationFreeSegs(List<Segment> in) {
        if (in == null) return null;
        List<Segment> out = new ArrayList<>();
        for (Segment s : in) {
            if (durationFreeOffer(s.label, s.toEnd, s.startSeconds, s.endSeconds, s.source)) out.add(s);
        }
        return out.isEmpty() ? null : out;
    }

    /** An online list without the segments an AniSkip answer shaped (its request was made without the file's length). */
    private static List<Segment> withoutAniSkip(List<Segment> in) {
        if (in == null) return null;
        List<Segment> out = new ArrayList<>();
        for (Segment s : in) {
            if (s.source == null || !s.source.toLowerCase(java.util.Locale.US).contains("aniskip")) out.add(s);
        }
        return out.isEmpty() && !in.isEmpty() ? null : out;
    }

    /** The previous episode already asked these lookups: the length-known call takes them, so none run before it. */
    private static boolean preparedLookupsWaiting(MediaInfo info, boolean anime) {
        PreSkips pre = PRE_SKIPS.get(preSkipsKey(info.imdbId, info.title, info.season, info.episode));
        return pre != null && pre.anime == anime;
    }

    /**
     * Maps one combined segment to a Row-46 audio-verify range, or null when the
     * segment is not a verifiable online-database intro/credits range. Online
     * intro segments carry the label "OP" (IntroDB.app, SkipDB, AniSkip parsers),
     * never "intro", so the label is normalized through {@code EdgeMerge.kind}.
     * Pure (no Android, no IO).
     */
    static app.tikkamasalla.stremio.oneahead.DbAudioVerify.Range dbVerifyRange(
            String label, String source, double startSeconds, double endSeconds) {
        return dbVerifyRange(label, source, startSeconds, endSeconds, false);
    }

    /** As above; {@code single} marks an intro backed by one database only (acts on the audio verdict). */
    static app.tikkamasalla.stremio.oneahead.DbAudioVerify.Range dbVerifyRange(
            String label, String source, double startSeconds, double endSeconds, boolean single) {
        if (source == null) return null;
        if (!app.tikkamasalla.stremio.oneahead.EdgeMerge.isOnlineDatabase(source)) return null;
        String kind = app.tikkamasalla.stremio.oneahead.EdgeMerge.kind(label);
        if (!"intro".equals(kind) && !"credits".equals(kind)) return null;
        if (!(endSeconds > startSeconds)) return null;
        return new app.tikkamasalla.stremio.oneahead.DbAudioVerify.Range(kind,
                startSeconds, endSeconds, source, single && "intro".equals(kind));
    }

    /** TheIntroDB answer -> segments (intro, recap, credits, preview). */
    private static List<Segment> parseTheIntroDb(JSONObject response, long episodeLength, DebugLogger logger) {
        List<Segment> out = new ArrayList<Segment>();
        // details=true adds this plus per-item confidence (read for the null-start rule;
        // submission_count ignored): the duration of the cut the timings were measured
        // on, checked again in resolveToEnd().
        double groupDuration = 0.0;
        if (response != null && !response.isNull("group_duration_ms")) {
            long groupMs = response.optLong("group_duration_ms", -1L);
            if (groupMs > 0) groupDuration = groupMs / 1000.0;
        }
        String[] kinds = new String[]{"intro", "recap", "credits", "preview"};
        for (String kind : kinds) {
            JSONArray items = response.optJSONArray(kind);
            if (items == null) continue;
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);
                if (item == null) continue;
                // A null start with a valid positive end means "from the beginning of the
                // file" for intro/recap (the show Mouse arrives as start_ms:null with
                // end_ms:22000): read it as 0, still subject to every check below
                // (the 0:00 recap-length rule, db-sanity, the zero-conflict rule).
                // Credits with an unknown start stay invalid (0..end would skip the
                // whole episode); both null is invalid for every kind.
                boolean nullStartUntrusted = false;
                if (item.isNull("start_ms")) {
                    String reading = nullStartReading(kind, item.isNull("end_ms"),
                            item.optLong("end_ms", -1L));
                    if ("zero".equals(reading)) {
                        // An unknown start is not 0:00 until trusted: a short, confident
                        // opening stands on its own; anything else stays button-only
                        // until another database corroborates it in assemble().
                        double confidence = item.optDouble("confidence", -1.0);
                        if (nullStartShortTrusted(item.optLong("end_ms", -1L), confidence)) {
                            logger.log("IntroDB: null start read as 0 (end_ms="
                                    + item.optLong("end_ms", -1L) + ")");
                        } else {
                            nullStartUntrusted = true;
                            logger.log("IntroDB: null start not trusted: button-only (end_ms="
                                    + item.optLong("end_ms", -1L) + ", confidence="
                                    + confidence + ")");
                        }
                    } else if ("drop".equals(reading)) {
                        logger.log("IntroDB: skipped " + kind + " with null start_ms (end_ms="
                                + item.optLong("end_ms", -1L) + ")");
                        continue;
                    }
                }
                double start = item.isNull("start_ms") ? 0.0 : item.optLong("start_ms", -1L) / 1000.0;
                if ("recap".equals(kind) && start <= 0.5) {
                    // Real "previously on" recaps start at 0:00; the phantom is an entry with no
                    // usable length (0 ms, a blip, or the whole cold open).
                    double recapLength = item.isNull("end_ms") ? -1.0 : item.optLong("end_ms", -1L) / 1000.0 - start;
                    if (recapLength < RECAP_ZERO_MIN_S || recapLength > RECAP_ZERO_MAX_S) {
                        logger.log("IntroDB: skipped 0:00 recap (" + start + "s -> "
                                + (item.optLong("end_ms", -1L) / 1000.0) + "s, length not " + (int) RECAP_ZERO_MIN_S
                                + "-" + (int) RECAP_ZERO_MAX_S + " s)");
                        continue;
                    }
                }
                double end;
                if (item.isNull("end_ms")) {
                    end = -1.0;
                } else {
                    end = item.optLong("end_ms", -1L) / 1000.0;
                }
                // Credits/previews that run to the end of the episode arrive with a real start
                // and no end: keep them as to-end (end -1) for resolveToEnd() in combine(). A
                // null or 0 start is not a real start, and intro/recap with no end stay dropped.
                boolean toEnd = item.isNull("end_ms")
                        && nullEndToEnd(kind, item.isNull("start_ms"), start);
                // Duration sanity is unified in positionalSanity(); keep everything orderable here.
                if (start < 0.0 || (!toEnd && end <= start)) continue;
                String label;
                if ("intro".equals(kind)) label = "OP";
                else if ("recap".equals(kind)) label = "recap";
                else if ("credits".equals(kind)) label = "credits";
                else label = "preview";
                Segment segment = toEnd
                        ? new Segment(start, end, label, "IntroDB", true, groupDuration)
                        : nullStartUntrusted
                        ? new Segment(start, end, label, "IntroDB", false, groupDuration, true, true)
                        : new Segment(start, end, label, "IntroDB", false, groupDuration);
                if (!toEnd && DbCutCheck.differentCut(groupDuration, (double) episodeLength,
                        ANISKIP_LENGTH_TOLERANCE_S)) {
                    segment = segment.buttonOnlyCopy();
                    logger.log("Different cut button only: [IntroDB] " + label + " group="
                            + groupDuration + "s file=" + episodeLength + "s");
                }
                if (overlapsBlocking(out, segment)) {
                    logger.log("IntroDB: duplicate skipped (" + kind + " " + start + "s)");
                    continue;
                }
                out.add(segment);
                if (toEnd) {
                    logger.log("Segment IntroDB: " + kind + " " + start + "s -> end (to-end, group duration "
                            + (groupDuration > 0 ? groupDuration + "s" : "unknown") + ")");
                } else {
                    logger.log("Segment IntroDB: " + kind + " " + start + "s -> " + end + "s");
                }
            }
        }
        return out;
    }

    private static boolean isImdbId(String id) {
        return id != null && id.regionMatches(true, 0, "tt", 0, 2);
    }

    private static boolean hasSegmentType(List<Segment> segments, String label) {
        for (Segment segment : segments) {
            if (segment.label.equals(label)) return true;
        }
        return false;
    }

    /**
     * TheIntroDB with multi-identity fallback: imdb_id first, then tvdb_id, then
     * tmdb_id. A query counts as a miss when it answers 204/404, carries an error,
     * or holds no segment of any kind; duration_ms is sent whenever it is known.
     */
    private static JSONObject theIntroDbQuery(String imdbId, String tvdbId, String tmdbId,
                                              int season, int episode, long episodeLength,
                                              DebugLogger logger) throws Exception {
        StringBuilder suffix = new StringBuilder();
        suffix.append("&details=true"); // group_duration_ms + per-item confidence/submission_count
        if (season > 0 && episode > 0) {
            suffix.append("&season=").append(season).append("&episode=").append(episode);
        }
        if (episodeLength > 0) suffix.append("&duration_ms=").append(episodeLength * 1000L);
        String[][] identities = new String[][]{
            {"imdb_id", safe(imdbId)}, {"tvdb_id", safe(tvdbId)}, {"tmdb_id", safe(tmdbId)}};
        JSONObject last = null;
        for (int i = 0; i < identities.length; i++) {
            String name = identities[i][0];
            String value = identities[i][1];
            if (value.length() == 0) continue;
            String url = INTRODB_URL + "?" + name + "=" + value + suffix;
            logger.log("IntroDB: lookup by " + name + " = " + value);
            JSONObject response = new JSONObject(request("GET", url, null, logger));
            if (hasAnySegment(response)) return response;
            logger.log("IntroDB: no segments for " + name + " = " + value + ", trying next identity");
            last = response;
        }
        return last == null ? new JSONObject() : last;
    }

    private static boolean hasAnySegment(JSONObject response) {
        if (response == null) return false;
        if (response.has("error")) return false;
        String[] kinds = new String[]{"intro", "recap", "credits", "preview"};
        for (int i = 0; i < kinds.length; i++) {
            JSONArray items = response.optJSONArray(kinds[i]);
            if (items != null && items.length() > 0) return true;
        }
        return false;
    }

    /**
     * Keyless tvdb/tmdb ids for the multi-identity IntroDB lookup: the Cinemeta
     * meta document for the show carries tvdb_id and moviedb_id (the TMDB id).
     * Cached in memory and in SharedPreferences for 60 days, like the title cache.
     */
    private static String[] cinemetaIds(android.content.Context ctx, String imdbId, boolean isMovie,
                                        DebugLogger logger) {
        String[] empty = new String[]{"", ""};
        String wanted = safe(imdbId);
        if (wanted.length() == 0) return empty;
        String tvdbKey = "ids-tvdb:" + wanted;
        String tmdbKey = "ids-tmdb:" + wanted;
        String[] cached = cachedIds(ctx, tvdbKey, tmdbKey, wanted, logger);
        if (cached != null) return cached;
        // One request per show: the two lookup threads can arrive together.
        synchronized (CINEMETA_LOCK) {
            cached = cachedIds(ctx, tvdbKey, tmdbKey, wanted, logger);
            if (cached != null) return cached;
            return cinemetaIdsRequest(ctx, tvdbKey, tmdbKey, wanted, isMovie, logger);
        }
    }

    /** Session cache (hits and misses), then the stored 60-day hit cache; null = not cached. */
    private static String[] cachedIds(android.content.Context ctx, String tvdbKey, String tmdbKey,
                                      String wanted, DebugLogger logger) {
        String tvdb = CINEMETA_IDS_CACHE.get(tvdbKey);
        String tmdb = CINEMETA_IDS_CACHE.get(tmdbKey);
        if (tvdb != null && tmdb != null) {
            logger.log("Cinemeta: ids cache hit for \"" + wanted + "\" -> tvdb=" + showId(tvdb)
                    + " tmdb=" + showId(tmdb));
            return new String[]{tvdb, tmdb};
        }
        String storedTvdb = IntroSkipPrefs.cachedImdb(ctx, tvdbKey);
        String storedTmdb = IntroSkipPrefs.cachedImdb(ctx, tmdbKey);
        if (storedTvdb.length() > 0 || storedTmdb.length() > 0) {
            CINEMETA_IDS_CACHE.put(tvdbKey, storedTvdb);
            CINEMETA_IDS_CACHE.put(tmdbKey, storedTmdb);
            logger.log("Cinemeta: ids cache hit (stored) for \"" + wanted + "\" -> tvdb=" + showId(storedTvdb)
                    + " tmdb=" + showId(storedTmdb));
            return new String[]{storedTvdb, storedTmdb};
        }
        SoftEntry soft = getSoft(tvdbKey);
        if (soft != null) {
            logger.log("Cinemeta: ids soft cache hit for \"" + wanted + "\" -> <none>");
            return new String[]{"", ""};
        }
        return null;
    }

    private static String showId(String id) {
        return id == null || id.length() == 0 ? "<none>" : id;
    }

    private static String[] cinemetaIdsRequest(android.content.Context ctx, String tvdbKey, String tmdbKey,
                                               String wanted, boolean isMovie, DebugLogger logger) {
        String[] empty = new String[]{"", ""};
        String base = isMovie ? CINEMETA_META_MOVIE_URL : CINEMETA_META_SERIES_URL;
        try {
            JSONObject response = new JSONObject(request("GET", base + wanted + ".json", null, logger));
            JSONObject meta = response.optJSONObject("meta");
            if (meta == null) {
                logger.log("Cinemeta: no meta for \"" + wanted + "\"");
                putSoft(tvdbKey, "");
                return empty;
            }
            String tvdb = idText(meta, "tvdb_id");
            String tmdb = idText(meta, "moviedb_id");
            if (tmdb.length() == 0) tmdb = idText(meta, "tmdb_id");
            logger.log("Cinemeta: ids for \"" + wanted + "\" -> tvdb=" + showId(tvdb)
                    + " tmdb=" + showId(tmdb));
            if (tvdb.length() == 0 && tmdb.length() == 0) {
                putSoft(tvdbKey, ""); // an empty answer is retried after a few minutes, not for the session
                return empty;
            }
            CINEMETA_IDS_CACHE.put(tvdbKey, tvdb);
            CINEMETA_IDS_CACHE.put(tmdbKey, tmdb);
            if (tvdb.length() > 0) IntroSkipPrefs.cacheImdb(ctx, tvdbKey, tvdb);
            if (tmdb.length() > 0) IntroSkipPrefs.cacheImdb(ctx, tmdbKey, tmdb);
            return new String[]{tvdb, tmdb};
        } catch (Exception error) {
            markSourceFailed();
            logger.log("ERROR Cinemeta ids: " + error.getClass().getSimpleName() + ": " + safe(error.getMessage()));
            return empty;
        }
    }

    private static String idText(JSONObject meta, String key) {
        try {
            if (meta.isNull(key)) return "";
            Object value = meta.opt(key);
            if (value instanceof Number) {
                long number = ((Number) value).longValue();
                return number > 0 ? String.valueOf(number) : "";
            }
            String text = safe(String.valueOf(value));
            return text.matches("\\d+") ? text : "";
        } catch (Exception ignored) {
            return "";
        }
    }

    /**
     * Keyless extra source, no key needed: GET /segments?imdb_id=&season=&episode
     * answers {"intro": {"start_ms","end_ms",...}, "recap": {...}, "outro": {...},
     * "post_credits": {...}} with null for unknown types. Mapping: intro to OP,
     * recap to recap, outro/credits to credits. post_credits is parsed as a protected
     * marker (label "post_credits"), never as a skippable segment: combine() extracts
     * it, clips credits/previews at its start and keeps the Next pill out of it.
     */
    private static List<Segment> fetchIntroDbApp(String imdbId, int season, int episode,
                                                 DebugLogger logger) {
        List<Segment> out = new ArrayList<Segment>();
        try {
            String url = INTRODB_APP_URL + "?imdb_id=" + imdbId + "&season=" + season + "&episode=" + episode;
            JSONObject response = new JSONObject(request("GET", url, null, logger));
            addAppSegment(out, response, "intro", "OP", logger);
            addAppSegment(out, response, "recap", "recap", logger);
            addAppSegment(out, response, "outro", "credits", logger);
            addAppSegment(out, response, "credits", "credits", logger);
            addAppSegment(out, response, "post_credits", "post_credits", logger);
        } catch (Exception error) {
            markSourceFailed();
            logger.log("ERROR IntroDB.app: " + error.getClass().getSimpleName() + ": " + safe(error.getMessage()));
        }
        return out;
    }

    private static void addAppSegment(List<Segment> out, JSONObject response, String key, String label,
                                      DebugLogger logger) {
        try {
            if (hasSegmentType(out, label)) return;
            JSONObject item = response.optJSONObject(key);
            if (item == null) return;
            double start;
            double end;
            if (!item.isNull("start_ms")) {
                start = item.optLong("start_ms", -1L) / 1000.0;
            } else if (!item.isNull("start_sec")) {
                start = item.optDouble("start_sec", -1.0);
            } else {
                return;
            }
            if (!item.isNull("end_ms")) {
                end = item.optLong("end_ms", -1L) / 1000.0;
            } else if (!item.isNull("end_sec")) {
                end = item.optDouble("end_sec", -1.0);
            } else {
                return;
            }
            if (start < 0.0 || end <= start) return;
            out.add(new Segment(start, end, label, "IntroDB.app"));
        } catch (Exception error) {
            logger.log("ERROR IntroDB.app (" + key + "): " + error.getClass().getSimpleName());
        }
    }

    private static final OwnTimes.Fetcher OWN_FETCHER = new OwnTimes.Fetcher() {
        @Override
        public String get(String imdbId) {
            return fetchOwnBody(imdbId);
        }
    };

    /** One plain GET for a show's own-times file: 2.5 s timeouts, no retry; "" on any failure. */
    private static String fetchOwnBody(String imdbId) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(OwnTimes.BASE_URL + imdbId + ".json").openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(2500);
            connection.setReadTimeout(2500);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Stremio");
            int code = connection.getResponseCode();
            if (code == 404) return "";
            if (code != 200) return null;
            InputStream input = connection.getInputStream();
            if (input == null) return null;
            StringBuilder body = new StringBuilder();
            BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
            try {
                char[] chunk = new char[4096];
                int read;
                while ((read = reader.read(chunk)) > 0) {
                    body.append(chunk, 0, read);
                    if (body.length() > 262144) return "";
                }
            } finally {
                reader.close();
            }
            return body.toString();
        } catch (Throwable failed) {
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    /**
     * SkipDB (skipdb.tv) final fallback: open data, IMDb-keyed, anonymous reads.
     * GET /api/segments?imdb_id=&season=&episode[&duration=] answers
     * {"segments": {"intro"|"recap"|"outro"|"preview": {"start_ms","end_ms","match",...} or null}}.
     * "out-of-range" matches carry SkipDB's own uncertainty flag and are skipped.
     */
    private static List<Segment> fetchSkipDb(String imdbId, int season, int episode, long episodeLengthSec,
                                             DebugLogger logger) {
        List<Segment> out = new ArrayList<Segment>();
        try {
            String url = SKIPDB_URL + "?imdb_id=" + imdbId + "&season=" + season + "&episode=" + episode
                    + (episodeLengthSec > 0 ? "&duration=" + episodeLengthSec : "");
            JSONObject response = new JSONObject(request("GET", url, null, logger));
            JSONObject segments = response.optJSONObject("segments");
            if (segments == null) return out;
            addSkipDbSegment(out, segments, "intro", "OP", logger);
            addSkipDbSegment(out, segments, "recap", "recap", logger);
            addSkipDbSegment(out, segments, "outro", "credits", logger);
            addSkipDbSegment(out, segments, "preview", "preview", logger);
        } catch (Exception error) {
            markSourceFailed();
            logger.log("ERROR SkipDB: " + error.getClass().getSimpleName() + ": " + safe(error.getMessage()));
        }
        return out;
    }

    private static void addSkipDbSegment(List<Segment> out, JSONObject segments, String key, String label,
                                         DebugLogger logger) {
        try {
            if (hasSegmentType(out, label)) return;
            JSONObject item = segments.optJSONObject(key);
            if (item == null) return;
            // SkipDB marks stale-release windows itself: adjusted=true with match "shifted".
            // All 12 such intros in the frame-exact audit cut story, so never use them.
            if (item.optBoolean("adjusted", false)
                    && "shifted".equals(item.optString("match", ""))) {
                logger.log("SkipDB: skipped " + key + " (shifted match, stale release)");
                return;
            }
            if ("out-of-range".equals(item.optString("match", ""))) {
                logger.log("SkipDB: skipped " + key + " (out-of-range match)");
                return;
            }
            double start = item.isNull("start_ms") ? -1.0 : item.optLong("start_ms", -1L) / 1000.0;
            double end = item.isNull("end_ms") ? -1.0 : item.optLong("end_ms", -1L) / 1000.0;
            if (start < 0.0 || end <= start) return;
            out.add(new Segment(start, end, label, "SkipDB"));
        } catch (Exception error) {
            logger.log("ERROR SkipDB (" + key + "): " + error.getClass().getSimpleName());
        }
    }

    /**
     * Keyless Cinemeta lookup: Stremio's own public catalog. Exact normalized name
     * match only, so "Dexter" never resolves to "Dexter: Resurrection". When several
     * exact matches exist, the one whose release year matches a year in the title
     * wins, else the first. Confident hits are cached per title (60 days); "no id" and
     * ambiguous answers only for a few minutes.
     */
    private static String cinemetaImdbId(android.content.Context ctx, String title, boolean isMovie,
                                         DebugLogger logger) {
        String wanted = safe(title);
        if (wanted.length() == 0) return "";
        String key = (isMovie ? "movie:" : "series:") + normTitle(wanted);
        String cached = cachedCinemeta(ctx, key, wanted, logger);
        if (cached != null) return cached;
        // One request per title: a prefetch and the real lookup can arrive together.
        synchronized (CINEMETA_LOCK) {
            cached = cachedCinemeta(ctx, key, wanted, logger);
            if (cached != null) return cached;
            return cinemetaRequest(ctx, key, wanted, isMovie, logger);
        }
    }

    /**
     * Session cache (confident hits only), then the stored 60-day hit cache, then the few-minute
     * soft cache (empty or ambiguous answers); null = not cached.
     */
    private static String cachedCinemeta(android.content.Context ctx, String key, String wanted,
                                         DebugLogger logger) {
        String cached = CINEMETA_CACHE.get(key);
        if (cached != null && cached.length() > 0) {
            logger.log("Cinemeta: cache hit for \"" + wanted + "\" -> " + cached);
            return cached;
        }
        String stored = IntroSkipPrefs.cachedImdb(ctx, key);
        if (stored.length() > 0) {
            CINEMETA_CACHE.put(key, stored);
            logger.log("Cinemeta: cache hit (stored) for \"" + wanted + "\" -> " + stored);
            return stored;
        }
        SoftEntry soft = getSoft(key);
        if (soft != null) {
            logger.log("Cinemeta: soft cache hit for \"" + wanted + "\" -> "
                    + (soft.value.length() > 0 ? soft.value : "<none>"));
            return soft.value;
        }
        return null;
    }

    private static String cinemetaRequest(android.content.Context ctx, String key, String wanted,
                                          boolean isMovie, DebugLogger logger) {
        String query;
        try {
            // The catalog search finds nothing for "One Piece (1999-)": search the bare name.
            query = java.net.URLEncoder.encode(stripYearRange(wanted), StandardCharsets.UTF_8.name()).replace("+", "%20");
        } catch (Exception error) {
            logger.log("Cinemeta: no exact name match for \"" + wanted + "\" (bad title)");
            return "";
        }
        String base = isMovie ? CINEMETA_MOVIE_URL : CINEMETA_SERIES_URL;
        try {
            // Cinemeta computes uncached searches slowly (5-10 s, sometimes a 504); the
            // server keeps the result, so one more 5 s attempt usually succeeds.
            JSONObject response;
            try {
                response = new JSONObject(request("GET", base + query + ".json", null, logger));
            } catch (Exception first) {
                logger.log("Cinemeta: retry after " + first.getClass().getSimpleName());
                response = new JSONObject(request("GET", base + query + ".json", null, logger));
            }
            JSONArray metas = response.optJSONArray("metas");
            if (metas == null || metas.length() == 0) {
                logger.log("Cinemeta: no results for \"" + wanted + "\"");
                putSoft(key, "");
                return "";
            }
            String wantedNorm = normTitle(wanted);
            int wantedYear = extractYear(wanted);
            String wantedBase = wantedYear > 0
                    ? wantedNorm.replaceAll("\\b" + wantedYear + "\\b", " ").replaceAll("\\s+", " ").trim()
                    : wantedNorm;
            if (!stripYearRange(wanted).equals(wanted)) wantedBase = normTitle(stripYearRange(wanted));
            List<String> exactIds = new ArrayList<>();
            List<String> exactNames = new ArrayList<>();
            List<String> exactYears = new ArrayList<>();
            StringBuilder sample = new StringBuilder();
            for (int i = 0; i < metas.length(); i++) {
                JSONObject meta = metas.optJSONObject(i);
                if (meta == null) continue;
                String name = safe(meta.optString("name", ""));
                String imdb = safe(meta.optString("imdb_id", ""));
                if (imdb.length() == 0) imdb = safe(meta.optString("id", ""));
                Matcher matcher = IMDB_ID.matcher(imdb);
                if (!matcher.find()) continue;
                imdb = matcher.group(1).toLowerCase(Locale.US);
                if (sample.length() < 200 && name.length() > 0) {
                    if (sample.length() > 0) sample.append(", ");
                    sample.append("\"").append(name).append("\"");
                }
                String metaNorm = normTitle(name);
                boolean exact = metaNorm.equals(wantedNorm)
                        || (wantedYear > 0 && metaNorm.equals(wantedBase));
                if (exact) {
                    exactIds.add(imdb);
                    exactNames.add(name);
                    exactYears.add(safe(meta.optString("releaseInfo", "")));
                }
            }
            if (exactIds.isEmpty()) {
                logger.log("Cinemeta: no exact name match for \"" + wanted + "\" ("
                        + metas.length() + " candidates, e.g. " + sample + ")");
                putSoft(key, "");
                return "";
            }
            String chosen = exactIds.get(0);
            String chosenName = exactNames.get(0);
            // Confident = the only exact match, or the one whose release year equals the year in the
            // title. Several same-name shows with no matching year ("Shameless" 2004 vs 2011) is a
            // guess: answer with the first but keep it out of the 60-day and session caches.
            boolean confident = exactIds.size() == 1;
            if (!confident && wantedYear > 0) {
                for (int i = 0; i < exactIds.size(); i++) {
                    if (exactYears.get(i).contains(String.valueOf(wantedYear))) {
                        chosen = exactIds.get(i);
                        chosenName = exactNames.get(i);
                        confident = true;
                        break;
                    }
                }
            }
            logger.log("Cinemeta: \"" + wanted + "\" -> " + chosen + " (\"" + chosenName + "\", "
                    + exactIds.size() + " exact match(es)" + (confident ? "" : ", ambiguous: not cached") + ")");
            if (confident) {
                CINEMETA_CACHE.put(key, chosen);
                IntroSkipPrefs.cacheImdb(ctx, key, chosen);
            } else {
                putSoft(key, chosen);
            }
            return chosen;
        } catch (Exception error) {
            markSourceFailed();
            logger.log("ERROR Cinemeta: " + error.getClass().getSimpleName() + ": " + safe(error.getMessage()));
            return "";
        }
    }

    private static int extractYear(String value) {
        Matcher matcher = YEAR.matcher(safe(value));
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    /** Inner-bounds overlap of a and b as a segment, or null to keep a (see InnerBounds). */
    private static Segment innerBounds(Segment a, Segment b, double runtime, DebugLogger logger) {
        if (a == null || b == null || a.label == null || !a.label.equals(b.label)) return null;
        // A to-end window the length guard drops takes no part in any merge, in either order.
        if (guardDroppedToEnd(a, runtime) || guardDroppedToEnd(b, runtime)) return null;
        if (OwnTimes.isOwn(a.source) || OwnTimes.isOwn(b.source)) return null; // Own times never narrow, and are never narrowed.
        StringBuilder why = new StringBuilder();
        double[] inner = InnerBounds.narrow(a.label, a.startSeconds, a.endSeconds, a.source,
                b.startSeconds, b.endSeconds, b.source, runtime, why);
        if (inner != null && inner[0] == a.startSeconds && inner[1] == a.endSeconds) return null;
        if (why.length() > 0 && logger != null) logger.log(why.toString());
        if (inner == null) return null;
        double keptGroup = a.groupDurationSeconds > 0 ? a.groupDurationSeconds : b.groupDurationSeconds;
        return new Segment(inner[0], inner[1], a.label,
                safe(a.source) + "+" + safe(b.source) + " inner-bounds",
                false, keptGroup, a.buttonOnly || b.buttonOnly, a.nullStart);
    }

    private static boolean overlaps(List<Segment> segments, double candidateStart, double candidateEnd) {
        for (Segment segment : segments) {
            double start = Math.max(segment.startSeconds, candidateStart);
            double end = Math.min(segment.endSeconds, candidateEnd);
            if (end - start > 1.0) return true;
        }
        return false;
    }

    private static boolean isSaneForCoverage(Segment s, double runtime) {
        if (s == null) return false;
        if (s.toEnd) {
            // Counts as covering its type only when resolveToEnd() would accept it on this
            // runtime, so a doomed to-end segment never blocks a usable one from a later source.
            if (!s.isCredits() && !s.isPreview()) return false;
            // With no file runtime yet it cannot be judged, so it blocks nothing: a bounded source
            // travels behind it and combine() keeps the first one that survives.
            if (runtime <= 0) return false;
            double ref = runtime;
            if (ref > 0 && (s.startSeconds < ref * 0.60 || ref <= s.startSeconds)) return false;
            // Same 600 s cap positionalSanity() applies later (previews exempt, as bounded ones are).
            if (ref > 0 && s.isCredits() && ref - s.startSeconds > 600.0) return false;
            return !(runtime > 0 && s.groupDurationSeconds > 0
                    && Math.abs(s.groupDurationSeconds - runtime) > ANISKIP_LENGTH_TOLERANCE_S);
        }
        if (s.endSeconds <= s.startSeconds) return false;
        if (!s.isPreview() && s.endSeconds - s.startSeconds > 600.0) return false;
        if ("OP".equals(s.label) && runtime > 0 && s.startSeconds > runtime * 0.60) return false;
        return true;
    }

    private static boolean hasUsableSegmentType(List<Segment> segments, String label, double runtime) {
        for (Segment segment : segments) {
            if (segment.label.equals(label) && isSaneForCoverage(segment, runtime)) return true;
        }
        return false;
    }

    /** Fill gate for assemble(): an untrusted null-start span (start read as 0:00,
     * button-only until corroborated) does not count as covering its type against
     * a candidate with a real start later than 5 s, so IntroDB.app / SkipDB can
     * still supply that intro. Every other usable span still blocks the fill. */
    private static boolean hasUsableTypeForFill(List<Segment> segments, String label, double runtime,
                                                double candidateStart) {
        for (Segment segment : segments) {
            if (!segment.label.equals(label) || !isSaneForCoverage(segment, runtime)) continue;
            if (candidateStart > 5.0 && segment.nullStart && segment.buttonOnly
                    && segment.startSeconds <= 0.5) continue;
            return true;
        }
        return false;
    }

    /** Allows an OP or preview candidate through when the only overlap in the list
     * is a credits segment (credits get trimmed before previews in combine()). */
    private static boolean overlapsBlocking(List<Segment> segments, Segment candidate) {
        for (Segment segment : segments) {
            if (segment.isPostCredits()) continue; // marker only: combine() clips at its start
            // Two to-end segments of one type both resolve to the runtime: first wins. A
            // to-end segment must not block anything else here (its end is still -1 and it
            // may yet be guard-dropped in combine()); combine()'s overlaps() dedupes the
            // survivors once ends are real, hasUsableSegmentType() gates same-type fills.
            if (segment.toEnd && candidate.toEnd && segment.label.equals(candidate.label)) return true;
            if (("OP".equals(candidate.label) || candidate.isPreview()) && segment.isCredits()) continue;
            double start = Math.max(segment.startSeconds, candidate.startSeconds);
            double end = Math.min(segment.endSeconds, candidate.endSeconds);
            if (end - start > 1.0) return true;
        }
        return false;
    }

    /**
     * Last step of combine(): an online credits window over InnerBounds.LONG_ONLINE_CREDITS_S by its
     * final length (after to-end, preview cut, clips, narrowing and snapping) becomes button-only,
     * so a mid- or post-credits scene inside a long window is not auto-skipped. Chapters and Own
     * times are exempt.
     */
    private static void guardLongCredits(List<Segment> list, List<String> logs) {
        for (int i = 0; i < list.size(); i++) {
            Segment s = list.get(i);
            double length = s.endSeconds - s.startSeconds;
            if (s.buttonOnly || !InnerBounds.longOnlineCredits(s.isCredits(), s.source, length)) continue;
            list.set(i, s.buttonOnlyCopy());
            logs.add("Long credits button only: [" + s.source + "] " + fmt(length) + "s > "
                    + fmt(InnerBounds.LONG_ONLINE_CREDITS_S) + "s");
        }
    }

    /**
     * Late different-cut check for bounded spans whose lookup ran before the file length was
     * known: parseTheIntroDb demotes when the length is known at parse time, this runs in
     * combine() once the runtime is known for spans that carried groupDuration through every
     * rebuild. Unknown length (runtime <= 0) with a group duration is not yet verified:
     * button only until the length arrives (combine() re-runs on every poll, plus the
     * length-carrying refresh). Safe direction only for a known length: auto becomes
     * button, never the reverse; the unknown hold is reversible because the stored
     * source stays automatic. To-end spans are dropped by resolveToEnd(), never demoted here.
     */
    private static void guardDifferentCut(List<Segment> list, double runtime, List<String> logs) {
        if (list == null) return;
        if (runtime <= 0) {
            for (int i = 0; i < list.size(); i++) {
                Segment s = list.get(i);
                if (s == null || s.buttonOnly || s.toEnd) continue;
                if (!DbCutCheck.unverifiedCut(s.groupDurationSeconds, runtime)) continue;
                list.set(i, s.buttonOnlyCopy());
                logs.add("Length unknown, button only: [" + s.source + "] " + s.label);
            }
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            Segment s = list.get(i);
            if (s == null || s.buttonOnly || s.toEnd) continue;
            if (s.groupDurationSeconds <= 0) continue;
            if (!DbCutCheck.differentCut(s.groupDurationSeconds, runtime, ANISKIP_LENGTH_TOLERANCE_S)) continue;
            list.set(i, s.buttonOnlyCopy());
            logs.add("Different cut button only: [" + s.source + "] " + s.label + " group="
                    + fmt(s.groupDurationSeconds) + "s file=" + fmt(runtime) + "s");
        }
    }

    /** Trims an earlier credits segment at preview start so credits never swallow
     * a tail preview that starts over them; drops the credits when too short to keep. */
    private static void trimCreditsBeforePreview(List<Segment> segments, Segment preview,
                                                 DebugLogger logger) {
        for (int i = segments.size() - 1; i >= 0; i--) {
            Segment s = segments.get(i);
            if (!s.isCredits() || app.tikkamasalla.stremio.oneahead.OneAheadShow.isOneAhead(s.source)) continue; // combine() decides One-ahead
            double overlap = Math.min(s.endSeconds, preview.endSeconds)
                    - Math.max(s.startSeconds, preview.startSeconds);
            if (overlap <= 1.0) continue;
            if (preview.startSeconds - s.startSeconds >= 10.0) {
                segments.set(i, s.endingAt(preview.startSeconds));
                if (logger != null) {
                    logger.log("Trimmed credits end " + fmt3(s.endSeconds) + "s -> "
                            + fmt3(preview.startSeconds) + "s before preview");
                }
            } else {
                segments.remove(i);
                if (logger != null) {
                    logger.log("Dropped credits overlapped by preview "
                            + fmt3(preview.startSeconds) + "-" + fmt3(preview.endSeconds) + "s");
                }
            }
        }
    }

    /**
     * Source-agnostic positional and duration sanity applied to the merged candidate list
     * before chapter snapping:
     * 1. Drop OP/recap/credits blocks longer than 600 s (10 min).
     * 2. Drop OP segments starting after 60% of runtime (0.0 s anime cold opens survive).
     * 3. Drop online credits starting before 40% of a known runtime (a mislabeled
     *    opening, with or without an OP); unknown runtime keeps the OP-overlap rule.
     */
    private static void positionalSanity(List<Segment> segments, double runtime, DebugLogger logger) {
        if (segments == null || segments.isEmpty()) return;
        // 1. Unified >10 min (600 s) duration sanity for intro/recap/credits.
        for (int i = segments.size() - 1; i >= 0; i--) {
            Segment s = segments.get(i);
            double duration = s.endSeconds - s.startSeconds;
            if (!s.isPreview() && duration > 600.0) {
                segments.remove(i);
                if (logger != null) {
                    logger.log("Positional sanity dropped " + s.label + " "
                            + fmt3(s.startSeconds) + "-" + fmt3(s.endSeconds)
                            + " (duration " + fmt(duration) + "s > 600s)");
                }
            }
        }
        // 2. Late OP (>60% of runtime) sanity; anime 0.0 s cold opens and >60% end credits survive.
        if (runtime > 0) {
            double maxOpStart = runtime * 0.60;
            for (int i = segments.size() - 1; i >= 0; i--) {
                Segment s = segments.get(i);
                if ("OP".equals(s.label) && s.startSeconds > maxOpStart) {
                    segments.remove(i);
                    if (logger != null) {
                        logger.log("Positional sanity dropped OP "
                                + fmt3(s.startSeconds) + "-" + fmt3(s.endSeconds)
                                + " (start " + fmt(s.startSeconds / runtime * 100.0)
                                + "% > 60% of runtime " + fmt(runtime) + "s)");
                    }
                }
            }
        }
        // 3. Early credits (<40%): known runtime drops online ones with or without an
        // OP; chapter credits and unknown runtime keep the OP-overlap rule below.
        if (runtime > 0) {
            for (int i = segments.size() - 1; i >= 0; i--) {
                Segment s = segments.get(i);
                if (InnerBounds.dropEarlyOnlineCredits(s.isCredits(), s.source, s.startSeconds, runtime)) {
                    segments.remove(i);
                    if (logger != null) {
                        logger.log("Positional sanity dropped credits "
                                + fmt3(s.startSeconds) + "-" + fmt3(s.endSeconds)
                                + " (early online credits < 40% of runtime " + fmt(runtime)
                                + "s, source " + s.source + ")");
                    }
                }
            }
        }
        double earlyCreditsLimit = runtime > 0 ? runtime * 0.40 : 480.0;
        for (int i = segments.size() - 1; i >= 0; i--) {
            Segment s = segments.get(i);
            if (!s.isCredits() || s.startSeconds >= earlyCreditsLimit) continue;
            Segment overlappingOp = null;
            for (Segment other : segments) {
                if (!"OP".equals(other.label)) continue;
                double overlap = Math.min(s.endSeconds, other.endSeconds)
                        - Math.max(s.startSeconds, other.startSeconds);
                if (overlap > 1.0) {
                    overlappingOp = other;
                    break;
                }
            }
            if (overlappingOp != null) {
                segments.remove(i);
                if (logger != null) {
                    logger.log("Positional sanity dropped credits "
                            + fmt3(s.startSeconds) + "-" + fmt3(s.endSeconds)
                            + " (early credits < 40% overlapping OP "
                            + fmt3(overlappingOp.startSeconds) + "-" + fmt3(overlappingOp.endSeconds) + ")");
                }
            }
        }
    }

    private static String ordinalSeason(int season) {
        if (season % 100 >= 11 && season % 100 <= 13) return season + "th";
        switch (season % 10) {
            case 1: return season + "st";
            case 2: return season + "nd";
            case 3: return season + "rd";
            default: return season + "th";
        }
    }

    private static int seasonFromText(String value) {
        // URI.toString() contains %20 around the filename. Decode before using
        // token boundaries, otherwise the final encoded space ends in a digit
        // and S04E04 is not recognized as a separate token.
        String raw = decode(value);
        Matcher matcher = SEASON.matcher(raw);
        if (matcher.find()) return parseInt(matcher.group(1));
        matcher = SEASON_WORD.matcher(raw);
        if (matcher.find()) return parseInt(matcher.group(1));
        return 0;
    }

    private static String request(String method, String endpoint, String body, DebugLogger logger) throws Exception {
        return request(method, endpoint, body, null, logger);
    }

    /**
     * HTTP with the 5 s timeouts, safe on a worker thread: 204/404 mean
     * not-found and return immediately with no retry; 429 and 5xx are retried
     * up to 3 times, honouring Retry-After with each wait capped at 3 s; other
     * failures after the last attempt throw. The whole lookup chain shares a
     * ~10 s budget through DEADLINE_MS, set by the worker thread.
     */
    private static String request(String method, String endpoint, String body, String auth,
                                  DebugLogger logger) throws Exception {
        String shown = endpoint.replaceAll("api_key=[^&]*", "api_key=***");
        logger.log("REQUEST " + method + " " + shown +
                (body == null ? "" : "\nBody: " + clip(body)));
        Exception lastError = null;
        long retryAfterMs = 0L;
        for (int attempt = 1; attempt <= HTTP_MAX_ATTEMPTS; attempt++) {
            long now = SystemClock.uptimeMillis();
            Long deadline = DEADLINE_MS.get();
            if (deadline != null && now >= deadline) {
                throw new LookupBudgetException("lookup budget exhausted");
            }
            if (attempt > 1) {
                long waitMs = retryAfterMs > 0 ? retryAfterMs : (500L << (attempt - 2));
                if (waitMs > RETRY_WAIT_MAX_MS) waitMs = RETRY_WAIT_MAX_MS;
                if (deadline != null) {
                    long remaining = deadline - now;
                    if (remaining < waitMs) waitMs = Math.max(remaining, 0L);
                }
                retryAfterMs = 0L;
                if (waitMs > 0) {
                    logger.log("RETRY " + attempt + "/" + HTTP_MAX_ATTEMPTS + " in " + waitMs + "ms");
                    try {
                        Thread.sleep(waitMs);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        throw new java.io.IOException("interrupted");
                    }
                }
            }
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(endpoint).openConnection();
                connection.setRequestMethod(method);
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                // Kitsu (JSON:API) answers 406 to anything but its own media type.
                connection.setRequestProperty("Accept", endpoint.startsWith(KITSU_MAPPINGS_URL)
                        ? "application/vnd.api+json" : "application/json");
                connection.setRequestProperty("User-Agent", "Stremio");
                if (auth != null && auth.length() > 0) {
                    connection.setRequestProperty("Authorization", auth);
                }
                if (body != null) {
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                    OutputStream output = connection.getOutputStream();
                    output.write(body.getBytes(StandardCharsets.UTF_8));
                    output.close();
                }
                int responseCode = connection.getResponseCode();
                if (responseCode == 204 || responseCode == 404) {
                    logger.log("RESPONSE " + responseCode + ": not found, no retry");
                    return "{}";
                }
                if (responseCode == 429 || responseCode >= 500) {
                    retryAfterMs = retryAfterMs(connection);
                    lastError = new java.io.IOException("HTTP " + responseCode);
                    logger.log("RESPONSE " + responseCode + ": retryable");
                    continue;
                }
                InputStream input = responseCode >= 400
                        ? connection.getErrorStream() : connection.getInputStream();
                if (input == null) {
                    logger.log("RESPONSE " + responseCode + ": <empty>");
                    return "{}";
                }
                StringBuilder response = new StringBuilder();
                BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
                try {
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                } finally {
                    try {
                        reader.close();
                    } catch (Throwable ignored) {
                        // The body was already read; closing must not fail the lookup.
                    }
                }
                logger.log("RESPONSE " + responseCode + "\n" + clip(response.toString()));
                return response.toString();
            } catch (LookupBudgetException budget) {
                throw budget;
            } catch (java.io.IOException error) {
                lastError = error;
                logger.log("RETRYABLE " + error.getClass().getSimpleName() + ": " + safe(error.getMessage()));
            } finally {
                if (connection != null) {
                    try {
                        connection.disconnect();
                    } catch (Throwable ignored) {
                        // Disconnect is best effort.
                    }
                }
            }
        }
        throw lastError == null ? new java.io.IOException("HTTP request failed") : lastError;
    }

    private static final class LookupBudgetException extends java.io.IOException {
        LookupBudgetException(String message) {
            super(message);
        }
    }

    /** Retry-After in ms (delta seconds or an HTTP date), 0 when absent or unusable. */
    private static long retryAfterMs(HttpURLConnection connection) {
        try {
            String value = connection.getHeaderField("Retry-After");
            if (value == null) return 0L;
            value = value.trim();
            if (value.length() == 0) return 0L;
            try {
                return Math.max(0L, Long.parseLong(value) * 1000L);
            } catch (NumberFormatException notSeconds) {
                long date = connection.getHeaderFieldDate("Retry-After", -1L);
                if (date > 0) return Math.max(0L, date - System.currentTimeMillis());
            }
        } catch (Throwable ignored) {
            // A broken header must not fail the lookup.
        }
        return 0L;
    }

    private static String clip(String value) {
        if (value == null) return "";
        return value.length() <= 6000 ? value : value.substring(0, 6000) + "...[cut]";
    }

    private static String decode(String value) {
        String raw = safe(value);
        if (raw.length() == 0) return "";
        try {
            return URLDecoder.decode(raw, StandardCharsets.UTF_8.name());
        } catch (Exception ignored) {
            return raw;
        }
    }

    private static String text(CharSequence value) {
        return value == null ? "" : value.toString().trim();
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
