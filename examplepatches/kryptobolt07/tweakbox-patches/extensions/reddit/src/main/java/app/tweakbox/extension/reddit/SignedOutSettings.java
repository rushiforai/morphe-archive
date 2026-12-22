package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.View;


/** The signed-out view's stored preferences and their rows in {@link TweakboxSettings}. */
@SuppressWarnings("unused")
public final class SignedOutSettings {
    private static final String PREFS_NAME = "tweakbox_signed_out_prefs";
    private static final String KEY_AUTO_OPEN_MATURE = "auto_open_mature_signed_out";

    private static final String KEY_SEARCH = "search_signed_out";
    private static final long SEARCH_CACHE_MS = 5 * 60_000L;

    private static volatile Boolean cachedAutoOpenMature, cachedSearch;
    private static volatile long searchChangedAt;

    private SignedOutSettings() {}

    /** True when the user enabled auto-opening mature (18+) posts in signed-out view. */
    public static boolean isAutoOpenMatureEnabled(Context context) {
        Boolean cached = cachedAutoOpenMature;
        if (cached != null) return cached;
        Context ctx = context != null ? context.getApplicationContext() : SignedOutSession.appContext();
        if (ctx == null) return false;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean enabled = prefs.getBoolean(KEY_AUTO_OPEN_MATURE, false);
        cachedAutoOpenMature = enabled;
        return enabled;
    }

    /** Persists the auto-open mature posts toggle. */
    public static void setAutoOpenMatureEnabled(Context context, boolean enabled) {
        cachedAutoOpenMature = enabled;
        if (!enabled) {
            SignedOutProfile.clear();
            SignedOutCommunity.clear();
            SignedOutEntry.hideBadge();
        }
        Context ctx = context != null ? context.getApplicationContext() : SignedOutSession.appContext();
        if (ctx != null) {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_AUTO_OPEN_MATURE, enabled)
                .apply();
        }
        if (Diagnostics.RECORDING) Diagnostics.event("Set auto_open_mature_signed_out=" + enabled);
    }

    /** True when searches go out without the account. */
    static boolean searchesSignedOut(Context context) {
        Boolean cached = cachedSearch;
        if (cached != null) return cached;
        if (context == null) return false;
        boolean enabled = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_SEARCH, false);
        cachedSearch = enabled;
        return enabled;
    }

    static void setSearchesSignedOut(Context context, boolean enabled) {
        cachedSearch = enabled;
        searchChangedAt = SystemClock.elapsedRealtime();
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_SEARCH, enabled).apply();
    }

    /** Reddit keeps search replies for five minutes. True while one from before the last change could still show. */
    static boolean searchChanged() {
        long at = searchChangedAt;
        return at != 0 && SystemClock.elapsedRealtime() - at < SEARCH_CACHE_MS;
    }

    static View label(Context context) { return label(context, "auto_mature"); }

    static View searchLabel(Context context) { return label(context, "search"); }

    private static View label(Context context, String name) {
        return SettingsToggle.label(context, context.getString(SignedOutEntry.stringId(context, name + "_title")),
                context.getString(SignedOutEntry.stringId(context, name + "_summary")));
    }
}
