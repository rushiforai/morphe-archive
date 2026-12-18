package app.morphed.extension.twitch.patches;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Method;

import app.morphed.extension.twitch.Included;
import app.morphed.extension.twitch.adblock.AccessTokenClient;
import app.morphed.extension.twitch.adblock.AdBlockStatus;
import app.morphed.extension.twitch.adblock.AdBlocker;
import app.morphed.extension.twitch.adblock.BackupStreamFinder;
import app.morphed.extension.twitch.adblock.Http;
import app.morphed.extension.twitch.adblock.Logger;
import app.morphed.extension.twitch.adblock.LoggingHttp;
import app.morphed.extension.twitch.adblock.Problem;
import app.morphed.extension.twitch.adblock.UrlConnectionHttp;
import app.morphed.extension.twitch.hls.FakeAd;
import app.morphed.extension.twitch.settings.PatchSettings;

/**
 * Entry point used by the patched IVS HTTP client.
 */
@SuppressWarnings("unused")
public final class StreamAdsPatch {
    private static final String TAG = "TwitchMorphed";

    /**
     * Logcat and, while Debug mode is on, the log file. Lines for every poll and request are only written
     * while Debug mode is on.
     */
    static final Logger LOGGER = new Logger() {
        @Override
        public void log(String message) {
            Log.d(TAG, message);
            DebugLog.log(message);
        }

        @Override
        public boolean detailed() {
            return DebugLog.isOn();
        }
    };

    // Must come after LOGGER: static fields are set in the order they are written.
    static final Problem.Reporter PROBLEMS = new ProblemNotifier();
    private static final AdBreakIndicator INDICATOR = new AdBreakIndicator(PROBLEMS);
    private static final AdBlocker AD_BLOCKER = createAdBlocker();

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** Time for a stream that is being opened to fetch its first playlists. */
    private static final long STREAM_START_MS = 4_000;
    /** One stopped ad can mean several refused requests (retries): one message is enough. */
    private static final long AD_BLOCKED_DEBOUNCE_MS = 30_000;
    private static volatile long lastAdBlockedShownAt;
    private static volatile boolean adBlockedPending;
    /** The pending check is for an ad the app was about to play itself (main thread only). */
    private static boolean pendingPlaybackAd;

    private StreamAdsPatch() {
    }

    /** Handing a playlist to the player failed. */
    public static void deliveryFailed(String url, Throwable t) {
        Log.e(TAG, "Playlist delivery failed for " + app.morphed.extension.twitch.hls.UrlKey.of(url), t);
        DebugLog.log("Playlist delivery failed: " + Log.getStackTraceString(t));
        PROBLEMS.report(Problem.PROCESSING_FAILED, "delivery: " + t);
    }

    /** Wrapping a player's HTTP client failed: that player plays without the ad blocker. */
    public static void setupFailed(Throwable t) {
        DebugLog.log("Ad blocker setup failed: " + Log.getStackTraceString(t));
        PROBLEMS.report(Problem.PROCESSING_FAILED, "setup: " + t);
    }

    /** Whether a usher playlist is a preview's (feed thumbnails that play): not the stream being watched. */
    public static boolean isPreview(String usherUrl) {
        try {
            return AdBlocker.isPreview(usherUrl);
        } catch (Throwable t) {
            return false;
        }
    }

    /** A preview's player goes on as the stream watched: its ads are blocked from now on ({@link PreviewHandover}). */
    static void previewWatched(String url, String list) {
        if (!Included.adBlock()) return;
        try {
            AD_BLOCKER.previewWatched(url, list);
        } catch (Throwable t) {
            PROBLEMS.report(Problem.PROCESSING_FAILED, "a preview watched: " + t);
        }
    }

    /** That player is muted again: its stream is no longer the one watched. */
    static void previewLeft(String url) {
        if (Included.adBlock()) AD_BLOCKER.previewLeft(url);
    }

    /** Whether an ad break is on in the stream watched (its waiting isn't the connection's doing then). */
    public static boolean inBreak() {
        try {
            return Included.adBlock() && PatchSettings.adBlock() && AD_BLOCKER.inBreak();
        } catch (Throwable t) {
            return false;
        }
    }

    /** Called as the first player HTTP client is made, so the label is ready before the first ad. */
    public static void prepare() {
        INDICATOR.prepare();
        AdBlockStatus.keepCountIn(new AdBlockStatus.Store() {
            @Override
            public long load() {
                android.content.Context context = app.morphed.extension.twitch.App.application();
                if (context == null) throw new IllegalStateException("the app isn't there yet");
                return PatchSettings.preferences(context).getLong(BREAKS_BLOCKED, 0);
            }

            @Override
            public void save(long count) {
                android.content.Context context = app.morphed.extension.twitch.App.application();
                if (context != null) PatchSettings.preferences(context).edit().putLong(BREAKS_BLOCKED, count).apply();
            }
        });
    }

    /**
     * A request to an ad server was refused. Shown only while a live stream is watched (it polls
     * playlists and plays with sound); on the main page the same requests are for banner and feed
     * ads, which stay blocked without a message.
     */
    static void adBlocked() {
        // Called from network threads (refused requests) and the app's own threads; the players are
        // asked for their state on the main thread, where the app uses them.
        MAIN.post(() -> onMain(() -> adBlockedOnMain(false)));
    }

    /**
     * An ad the app was about to play itself (a pre-roll before a stream or a past broadcast) was
     * stopped. That only happens when something is opened to watch, so it is shown over any player
     * that plays with sound, live or not; muted feed previews do not count.
     */
    static void playbackAdBlocked() {
        MAIN.post(() -> onMain(() -> adBlockedOnMain(true)));
    }

    /** Main thread work must never crash Twitch: a failure becomes an error message. */
    private static void onMain(Runnable work) {
        try {
            work.run();
        } catch (Throwable t) {
            Log.e(TAG, "Ad blocked notice failed", t);
            PROBLEMS.report(Problem.LABEL_FAILED, t.toString());
        }
    }

    private static void adBlockedOnMain(boolean playbackAd) {
        if (watching(playbackAd)) {
            showAdBlocked();
            return;
        }
        // A client-side ad is checked as the stream opens, before its player plays: check again once
        // it had time to start. Still nothing playing means nothing to show it on.
        if (adBlockedPending) {
            pendingPlaybackAd |= playbackAd;
            return;
        }
        adBlockedPending = true;
        pendingPlaybackAd = playbackAd;
        MAIN.postDelayed(() -> onMain(() -> recheckAdBlocked(1)), STREAM_START_MS);
    }

    /**
     * A refused ad server request gets one recheck. An ad the app was about to play itself means
     * something was opened to watch, so it waits for a slow player a while longer.
     */
    private static void recheckAdBlocked(int attempt) {
        if (watching(pendingPlaybackAd)) {
            adBlockedPending = false;
            showAdBlocked();
        } else if (pendingPlaybackAd && attempt < PLAYBACK_RECHECKS) {
            MAIN.postDelayed(() -> onMain(() -> recheckAdBlocked(attempt + 1)), PLAYBACK_RECHECK_MS);
        } else {
            adBlockedPending = false;
            LOGGER.log("Ad blocked outside a stream (no label)");
        }
    }

    /** Rechecks for a player after a blocked pre-roll: 4 s, then every 2 s, so up to 12 s in all. */
    private static final int PLAYBACK_RECHECKS = 5;
    private static final long PLAYBACK_RECHECK_MS = 2_000;

    /** Whether there is something on screen to show a block over; see adBlocked and playbackAdBlocked. */
    private static boolean watching(boolean anyPlayback) {
        if (PlayerRefresher.watchedPlayer() == null) return false;
        return anyPlayback || AD_BLOCKER.isWatching();
    }

    private static void showAdBlocked() {
        if (System.currentTimeMillis() - lastAdBlockedShownAt < AD_BLOCKED_DEBOUNCE_MS) return;
        // The quiet time only starts once the user saw it: a block that could not be shown leaves
        // the next one free to show.
        AdBlockStatus.clientAdBlocked();
        INDICATOR.flash("Ad blocked", () -> lastAdBlockedShownAt = System.currentTimeMillis());
    }

    public static boolean shouldInspect(String url) {
        if (!Included.adBlock()
                || !PatchSettings.adBlock()) return false; // left out, or switched off
        try {
            if (AD_BLOCKER.shouldInspect(url)) return true;
            AD_BLOCKER.checkRequest(url);
            return false;
        } catch (Throwable t) {
            PROBLEMS.report(Problem.PROCESSING_FAILED, t.toString());
            return false;
        }
    }

    /** The playlist to give the player, or the original body if anything goes wrong. */
    /** The empty MP4 a player request for url is answered with (an ad segment with no ad-free copy), or null. */
    public static byte[] blankAnswer(String url) {
        try {
            return Included.adBlock() && PatchSettings.adBlock() ? AD_BLOCKER.blankAnswer(url) : null;
        } catch (Throwable t) {
            return null; // (the segment is then asked for as it is)
        }
    }

    public static String process(String url, String body) {
        try {
            int fakeAd = fakeAdSegments();
            if (fakeAd > 0 && AD_BLOCKER.isKnownMediaPlaylist(url)) body = FakeAd.inject(body, fakeAd);
            return AD_BLOCKER.process(url, body);
        } catch (Throwable t) {
            Log.e(TAG, "Playlist processing failed for " + app.morphed.extension.twitch.hls.UrlKey.of(url), t);
            DebugLog.log("Playlist processing failed: " + Log.getStackTraceString(t));
            PROBLEMS.report(Problem.PROCESSING_FAILED, t.toString());
            return body;
        }
    }

    /**
     * Test switch for checking the ad blocker on a device when Twitch serves no ads:
     * {@code adb shell setprop debug.twitchmorphed.fake_ad 3} makes the newest 3 segments of the
     * watched stream look like a stitched ad, {@code 0} ends it. Apps cannot set debug properties, so
     * only a developer with adb can. Read at most every few seconds, so polls pay a time check only.
     */
    private static int fakeAdSegments() {
        if (fakeAdUnavailable) return 0;
        long now = SystemClock.elapsedRealtime();
        if (now - fakeAdCheckedAt < FAKE_AD_CHECK_MS) return fakeAd;
        fakeAdCheckedAt = now;
        try {
            Method get = systemPropertyGet;
            if (get == null) {
                get = Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class);
                systemPropertyGet = get;
            }
            String value = String.valueOf(get.invoke(null, "debug.twitchmorphed.fake_ad", "0")).trim();
            int segments;
            try {
                segments = Integer.parseInt(value);
            } catch (NumberFormatException notANumber) {
                segments = 0;
            }
            if (segments != fakeAd) LOGGER.log("Test ad " + (segments > 0 ? "on (" + segments + " segments)" : "off"));
            fakeAd = segments;
        } catch (Throwable t) {
            // Android does not let it be read here: the test switch is off for good, no retries.
            fakeAdUnavailable = true;
            fakeAd = 0;
        }
        return fakeAd;
    }

    private static final long FAKE_AD_CHECK_MS = 3_000;
    private static volatile long fakeAdCheckedAt = Long.MIN_VALUE / 2;
    private static volatile int fakeAd;
    private static volatile Method systemPropertyGet;
    private static volatile boolean fakeAdUnavailable;

    private static final String BREAKS_BLOCKED = "ad_breaks_blocked";

    /** The quality unlock's tunnel as the ad blocker's HTTP, for a channel that plays through it; else null. */
    private static Http tunnelFor(String channel) {
        app.morphed.extension.twitch.net.Web web = app.morphed.extension.twitch.unlock.QualityUnlock.tunnelWebFor(channel);
        if (web == null) return null;
        return new Http() {
            @Override
            public Response get(String url, java.util.Map<String, String> headers) throws java.io.IOException {
                return send(app.morphed.extension.twitch.net.Web.Request.get(url), headers);
            }

            @Override
            public Response post(String url, java.util.Map<String, String> headers, String body) throws java.io.IOException {
                String type = headers.getOrDefault("Content-Type", "application/json");
                return send(app.morphed.extension.twitch.net.Web.Request.post(url, body, type), headers);
            }

            private Response send(app.morphed.extension.twitch.net.Web.Request request,
                                  java.util.Map<String, String> headers) throws java.io.IOException {
                request.headers.putAll(headers);
                request.timeoutMs = 4_000; // (as a direct ask: a break can't wait longer)
                app.morphed.extension.twitch.net.Web.Response response = web.send(request);
                return new Response(response.status, response.text());
            }
        };
    }

    private static AdBlocker createAdBlocker() {
        DebugLog.offAtStart();
        Logger logger = LOGGER;
        // (a stream unlocked through the VPN has its ad-free copies asked for through it too)
        Http http = new LoggingHttp(new app.morphed.extension.twitch.adblock.RoutedHttp(new UrlConnectionHttp(),
                StreamAdsPatch::tunnelFor, logger), logger, System::currentTimeMillis);
        BackupStreamFinder backups = new BackupStreamFinder(
                http, new AccessTokenClient(http, app.morphed.extension.twitch.unlock.TwitchLogin::token, logger), logger,
                System::currentTimeMillis, PROBLEMS);
        AdBlocker.BreakListener breaks = new AdBlocker.BreakListener() {
            @Override
            public void onBlocking(String quality) {
                String shown = quality == null ? "audio only" : quality; // (an ad-free copy of the sound alone)
                AdBlockStatus.blocking(shown);
                INDICATOR.show(shown);
            }

            @Override
            public void onWaiting(long adLeftMs, boolean searching) {
                AdBlockStatus.blocking(null);
                INDICATOR.waiting(adLeftMs, searching);
            }

            @Override
            public void onHoldOver() {
                AdBlockStatus.playingAgain();
                INDICATOR.holdOver();
            }

            @Override
            public void onBreakOver() {
                // No player restart (as Purple AdBlock): the numbering goes on across the break, and a
                // pause/play would itself stall the stream for a few seconds.
                AdBlockStatus.breakOver();
                INDICATOR.hide();
            }
        };
        return new AdBlocker(backups, logger, System::currentTimeMillis, breaks, PROBLEMS);
    }
}
