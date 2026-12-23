package io.github.jordanwoodson.extension.shared.twitch;

import android.content.Context;

import java.util.ArrayList;
import java.util.Iterator;

import org.json.JSONObject;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/** Local presentation decisions; never writes or submits the user's consent. */
@SuppressWarnings("unused")
public final class TwitchPrivacy {
    /**
     * Injection point: the signed-in tests of the intent router and of the main screen's navigation controller,
     * which decide between the main screen and the Log In screen. With Watch without signing in on, a signed-out
     * launch opens the main screen too, in Twitch's own signed-out mode.
     */
    public static boolean opensMainScreen(boolean signedIn) {
        guest = !signedIn && Settings.isEnabled("watch_without_login");
        return signedIn || guest;
    }

    /** Whether the main screen was last opened for a signed-out viewer. */
    private static volatile boolean guest;

    /**
     * Injection point: whether Home opens in its React Native version. On a phone that version has nothing for a
     * signed-out viewer but "Log in to see your feed" (Twitch never gets there: it asks for an account first), while
     * native Home lists live streams. So a guest gets native Home, and an account the version Twitch chose.
     */
    public static boolean opensReactHome(boolean chosen) {
        return chosen && !guest;
    }

    private static boolean initialized;

    private TwitchPrivacy() { }

    /** Providers run before Application.onCreate; reuse one early preference initialization. */
    public static synchronized void initSettingsOnce(Context context) {
        if (!initialized && context != null) {
            Context application = context.getApplicationContext();
            Settings.init(application != null ? application : context);
            initialized = true;
        }
    }

    public static boolean showCookieNotice(boolean requested) {
        return requested && !Settings.isEnabled("block_cookie_notice");
    }

    public static boolean allowAnalyticsCollection(boolean requested) {
        return requested && !Settings.isEnabled("disable_analytics");
    }

    /** Null restores the SDK default; suppression must override that request too. */
    public static Boolean allowAnalyticsCollectionBoxed(Boolean requested) {
        return Settings.isEnabled("disable_analytics") ? Boolean.FALSE : requested;
    }

    public static boolean disableBranchTracking(boolean requested) {
        return requested || Settings.isEnabled("disable_analytics");
    }

    /**
     * Injection point, while Disable analytics is on: whether a Spade event still goes out. Only minute-watched
     * does, while Keep watch time (on by default), Auto-claim channel points or Auto-claim Drops is on: Twitch
     * credits watch time from it, and without that credit channel points, the bonus chest (issue 69) and watch
     * streaks (issue 98) never come, and time-based Drops never progress.
     */
    public static boolean keepSpadeEvent(String event) {
        return "minute-watched".equals(event) && (Settings.isEnabled("disable_analytics_watch_time") ||
                Settings.isEnabled("chat_auto_claim") || Settings.isEnabled("drops_auto_claim"));
    }

    /**
     * Injection point, while Disable analytics is on: a batch of Spade events about to be uploaded. Drops every
     * event but the kept ones in place (the queue is cleared after the upload anyway); true if any is left to send.
     */
    public static boolean keepSpadeBatch(ArrayList<?> events) {
        if (events == null) return false;
        Iterator<?> it = events.iterator();
        while (it.hasNext()) {
            Object event = it.next();
            if (!(event instanceof JSONObject) || !keepSpadeEvent(((JSONObject) event).optString("event"))) it.remove();
        }
        if (events.isEmpty()) return false;
        Logger.d("analytics: sent " + events.size() + " minute-watched event(s) for watch time");
        return true;
    }
}
