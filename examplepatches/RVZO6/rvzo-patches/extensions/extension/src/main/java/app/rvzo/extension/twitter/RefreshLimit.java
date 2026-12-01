package app.rvzo.extension.twitter;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

import app.rvzo.extension.settings.RvzoSettings;

/**
 * Limits how often the X home timeline can get new posts.
 * <p>
 * After a refresh, more refreshes are blocked until the cooldown ends.
 * Loading older posts is limited to a number of pages per refresh.
 * The state is saved, so restarting the app does not reset it.
 */
@SuppressWarnings("unused")
public final class RefreshLimit {
    private static final String TAG = "RvzoRefreshLimit";

    private static final String STATE_PREFS = "rvzo_refresh_limit_state";
    private static final String KEY_LAST_REFRESH = "last_refresh_ms";
    private static final String KEY_OLDER_PAGES = "older_pages";
    private static final long TOAST_INTERVAL_MS = 5_000L;

    private static long lastToastMs;

    private RefreshLimit() {
    }

    /** Home timelines (names of X's timeline type enum). */
    private static boolean isHome(String timeline) {
        switch (timeline) {
            case "FOR_YOU":
            case "FOLLOWING":
            case "RANKED_FOLLOWING":
            case "HOME_SUBSCRIBED":
                return true;
            default:
                return false;
        }
    }

    /** Requests that get newer posts (names of X's request type enum). */
    private static boolean isRefresh(String request) {
        switch (request) {
            case "PULL_TO_REFRESH":
            case "AUTO_REFRESH":
            case "VIEWPORT_AWARE_AUTO_REFRESH":
            case "NEWER_THAN":
                return true;
            default:
                return false;
        }
    }

    /**
     * Called before the timeline repository starts a request.
     *
     * @param timeline     X's timeline type (an enum).
     * @param request      X's request type (an enum).
     * @param timelineData the replay cache of the repository's timeline data flow.
     * @return true if the request must be dropped.
     */
    public static boolean shouldBlock(Enum<?> timeline, Enum<?> request, List<?> timelineData) {
        try {
            if (timeline == null || request == null || !isHome(timeline.name())) return false;

            long cooldownMs = Math.max(0, RvzoSettings.getInt(
                    RvzoSettings.REFRESH_COOLDOWN_MINUTES,
                    RvzoSettings.REFRESH_COOLDOWN_MINUTES_DEFAULT)) * 60_000L;
            int maxOlderPages = RvzoSettings.getInt(
                    RvzoSettings.REFRESH_OLDER_PAGES,
                    RvzoSettings.REFRESH_OLDER_PAGES_DEFAULT);
            if (cooldownMs <= 0 && maxOlderPages <= 0) return false;

            Context context = RvzoSettings.context();
            if (context == null) return false;
            SharedPreferences state = context.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE);

            long now = System.currentTimeMillis();
            long lastRefresh = state.getLong(KEY_LAST_REFRESH, 0L);
            // The clock went back: do not lock the timeline for a long time.
            if (lastRefresh > now) lastRefresh = 0L;
            long remainingMs = lastRefresh + cooldownMs - now;
            String requestName = request.name();

            if (isRefresh(requestName)) {
                // An empty timeline must always load. Inside a window
                // (for example, when another home tab loads), keep the window.
                if (isTimelineDataEmpty(timelineData)) {
                    if (remainingMs <= 0) startWindow(state, now);
                    return false;
                }
                if (cooldownMs > 0 && remainingMs > 0) {
                    // Automatic refreshes are dropped silently.
                    if ("PULL_TO_REFRESH".equals(requestName)) {
                        toast(context, String.format(Locale.US,
                                "Next refresh in %d min", minutes(remainingMs)));
                    }
                    return true;
                }
                startWindow(state, now);
                return false;
            }

            if ("OLDER_THAN".equals(requestName)) {
                if (maxOlderPages <= 0) return false;
                int used = state.getInt(KEY_OLDER_PAGES, 0);
                if (used >= maxOlderPages) {
                    if (cooldownMs > 0 && remainingMs > 0) {
                        toast(context, String.format(Locale.US,
                                "You are caught up. Next refresh in %d min", minutes(remainingMs)));
                    } else {
                        toast(context, "You are caught up. Pull to refresh for new posts");
                    }
                    return true;
                }
                state.edit().putInt(KEY_OLDER_PAGES, used + 1).apply();
                return false;
            }

            // GAP and other requests are allowed.
            return false;
        } catch (Throwable t) {
            Log.e(TAG, "shouldBlock failed", t);
            return false;
        }
    }

    /** Minutes until the next refresh is allowed, or 0. Used by the settings screen. */
    public static long minutesUntilNextRefresh() {
        Context context = RvzoSettings.context();
        if (context == null) return 0;
        long cooldownMs = Math.max(0, RvzoSettings.getInt(
                RvzoSettings.REFRESH_COOLDOWN_MINUTES,
                RvzoSettings.REFRESH_COOLDOWN_MINUTES_DEFAULT)) * 60_000L;
        long lastRefresh = context.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
                .getLong(KEY_LAST_REFRESH, 0L);
        long now = System.currentTimeMillis();
        if (lastRefresh > now) return 0;
        long remainingMs = lastRefresh + cooldownMs - now;
        return remainingMs > 0 ? minutes(remainingMs) : 0;
    }

    // Adapted from Piko's TimelineRefreshGate.isTimelineDataEmpty (GPLv3).
    private static boolean isTimelineDataEmpty(List<?> pages) {
        if (pages == null || pages.isEmpty()) return true;
        for (Object page : pages) {
            if (page == null) continue;
            if (!(page instanceof List<?>)) return false;
            if (!((List<?>) page).isEmpty()) return false;
        }
        return true;
    }

    private static void startWindow(SharedPreferences state, long now) {
        state.edit().putLong(KEY_LAST_REFRESH, now).putInt(KEY_OLDER_PAGES, 0).apply();
    }

    private static long minutes(long ms) {
        return Math.max(1L, (ms + 59_999L) / 60_000L);
    }

    private static void toast(Context context, String message) {
        long now = System.currentTimeMillis();
        if (now - lastToastMs < TOAST_INTERVAL_MS) return;
        lastToastMs = now;
        new Handler(Looper.getMainLooper()).post(
                () -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show());
    }
}
