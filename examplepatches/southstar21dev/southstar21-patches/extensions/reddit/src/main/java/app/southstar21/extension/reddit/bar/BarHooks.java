package app.southstar21.extension.reddit.bar;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.util.TypedValue;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.reddit.Bridge;
import app.southstar21.extension.reddit.RedditHooks;
import app.southstar21.extension.reddit.SettingsCard;
import app.southstar21.extension.reddit.compat.Compatibility;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.FloatingBar;
import kotlin.jvm.functions.Function0;

/**
 * What the patch calls from Reddit's bar, most of it while Compose builds it: nothing in here may throw,
 * and all of it leaves Reddit alone unless this start has our bar.
 */
@SuppressWarnings("unused")
public final class BarHooks {
    /** The bar of the activity in front: its tabs. */
    static Tabs tabs = new Tabs();

    /** Whether this start has our bar, decided once: turning it on or off takes a restart. */
    private static Boolean on;
    /** The screen Reddit keeps its bar and the pages over it in. */
    private static Object screen;
    /** Whether the bar's own color is dark, or null before Reddit drew it. */
    private static Boolean dark;
    private static int page;

    private BarHooks() {
    }

    /** Returns true once the patch is applied. */
    public static boolean isIncluded() {
        return false;
    }

    /** Before Reddit composes its first frame. */
    public static void decide(Context context) {
        if (on != null) return;
        on = false;
        if (!isIncluded() || !BarSettings.ON.get()) return;
        if (Compatibility.barYields(context)) {
            Log.i(RedditHooks.TAG, "Navigation bar: Morphe's shows, ours stays away");
            return;
        }
        if (!CrashGuard.allows(context)) return;
        TopEdge.prepare(context);
        StockBar.takeAway(FloatingBar.height(context) / context.getResources().getDisplayMetrics().density);
        on = true;
    }

    static boolean isOn() {
        return on != null && on;
    }

    /** Ours is of no use any more in this start: Reddit's bar is back for good. */
    static void giveUp(String why, Throwable t) {
        Log.e(RedditHooks.TAG, why, t);
        on = false;
        try {
            StockBar.setAway(false);
        } catch (Throwable again) {
            Log.e(RedditHooks.TAG, "Reddit's bar can't be put back", again);
        }
    }

    /** What of Reddit's belongs to one activity. A link opens a second one over the first. */
    static final class Own {
        private final Tabs tabs = BarHooks.tabs;
        final Object screen = BarHooks.screen;
        private final Object bar = StockBar.place();
    }

    /** The activity is no longer in front; {@link #back} brings what this returns back with it. */
    static Own leave() {
        return new Own();
    }

    static void back(Own own) {
        tabs = own.tabs;
        screen = own.screen;
        StockBar.setPlace(own.bar);
    }

    /** Another activity is about to be built. */
    static void another() {
        tabs = new Tabs(tabs);
        StockBar.setPlace(null);
    }

    static Object screen() {
        return screen;
    }

    static Boolean dark() {
        return dark;
    }

    // region From Reddit

    /** The bar with its list of tabs. Returns the modifier it gets. */
    public static Object bar(Object list, Object modifier) {
        try {
            if (!isOn()) return modifier;
            List<String> labels = new ArrayList<>();
            for (Object tab : (Iterable<?>) list) labels.add(String.valueOf(Bridge.listLabel(tab)));
            tabs.order(labels);
            return StockBar.modifier(modifier);
        } catch (Throwable t) {
            giveUp("Reddit's bar can't be read", t); // i18n: skip
            return modifier;
        }
    }

    /** One of its buttons, each time it's composed. */
    public static void item(Object item, Function0<?> click, String clickLabel, boolean selected, Object modifier,
            Function0<?> hold, String holdLabel, String spoken, Object icon, Object badge) {
        if (!isOn()) return;
        try {
            Object kind = Bridge.tabOf(click);
            tabs.add(new Tabs.Tab(String.valueOf(Bridge.itemLabel(item)),
                    kind instanceof Enum ? ((Enum<?>) kind).name() : null, selected, spoken, click, hold, icon,
                    badge != null));
        } catch (Throwable t) {
            giveUp("A tab can't be read", t); // i18n: skip
        }
    }

    public static void badge(Object tab, Object badge) {
        try {
            if (tab instanceof Enum) tabs.badge(((Enum<?>) tab).name(), Bridge.badge(badge));
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, "A badge can't be read", t);
        }
    }

    /** How much of its bar Reddit wants to show while a page scrolls: all of it, since ours sees to that itself. */
    public static float shown(float fraction) {
        try {
            return isOn() && StockBar.isAway() ? 1f : fraction;
        } catch (Throwable t) {
            return fraction;
        }
    }

    /** The height of Reddit's bar, wherever pages keep it free, without the navigation bar under it. */
    public static float barDp(float original) {
        try {
            if (isOn() && StockBar.isAway()) return StockBar.heightDp();
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, "The bar's height is unknown", t);
        }
        return original;
    }

    /** The color of the box behind the sliding bar: none, where pages now show. */
    public static long behindBar(long color) {
        try {
            return isOn() && StockBar.isAway() ? 0L : color;
        } catch (Throwable t) {
            return color;
        }
    }

    /** The bar's own color, a Compose one: sRGB as ARGB in the high half. */
    public static void seen(long color) {
        page((int) (color >>> 32));
    }

    /**
     * Reddit's theme says the same before a bar is drawn. It has to: with the settings open while Reddit
     * changes its theme, the main activity is made anew and its bar isn't until one goes back.
     */
    static void themed(Activity activity) {
        TypedValue value = new TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.colorBackground, value, true)
                && value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            page(value.data);
        }
    }

    private static void page(int argb) {
        if (page == (argb | 0xFF000000)) return;
        dark = isDark(argb);
        page = argb | 0xFF000000;
        SettingsCard.recolor();
    }

    /** The color of Reddit's bar, which is that of its pages, or 0 before it was seen. */
    static int page() {
        return page;
    }

    public static boolean isDark(int argb) {
        int r = argb >> 16 & 0xFF, g = argb >> 8 & 0xFF, b = argb & 0xFF;
        return r * 299 + g * 587 + b * 114 < 128_000;
    }

    public static void account(Object account) {
        try {
            Object url = Bridge.userPicture(account);
            if (url == null || url.toString().isEmpty()) url = Bridge.snoovatar(account);
            Avatar.show(url == null || url.toString().isEmpty() ? null : url.toString());
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, "The account's picture can't be read", t);
        }
    }

    public static void screen(Object bottomNavScreen) {
        screen = bottomNavScreen;
    }

    // endregion
}
