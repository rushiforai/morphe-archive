package app.southstar21.extension.reddit.bar;

import android.content.Context;
import android.graphics.Insets;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.southstar21.extension.reddit.Bridge;
import app.southstar21.extension.reddit.RedditHooks;
import app.southstar21.extension.reddit.compat.Compatibility;
import app.southstar21.extension.shared.bar.FloatingBar;
import kotlin.jvm.functions.Function1;

/**
 * Home, and the feeds of its kind that open on their own (Popular, Latest, News), reach up to the screen's
 * top: Reddit starts them below the status bar and keeps room for its top bar in them, here they start above
 * and keep that much more. At rest everything is where Reddit has it. Its top bar goes on covering them; as it
 * slides away its color goes with it, and the blur behind the status bar takes over.
 * <p>
 * Mostly called while Compose builds a page: nothing in here may throw. One Compose state says how high the
 * status bar is, and with 0 all of it is Reddit's own.
 */
@SuppressWarnings("unused")
public final class TopEdge {
    /** Where Reddit has its Home. */
    private static final String HOME = "com.reddit.feedslegacy.switcher.impl.homepager.compose";
    /** How much of Reddit's top bar shows when the blur comes, and when it goes: it mustn't lie on a bar that is back. */
    private static final float COMES = 0.5f, GOES = 0.1f;

    /** The status bar's height in dp while the pages go on behind it, a Compose state of a Float. Else 0. */
    private static Object room;
    private static boolean broken;
    private static final List<Page> pages = new ArrayList<>();
    /** What is being composed: the page with its own top bar, the one with a title, and the title itself. */
    private static Page home, titled, title;
    private static Object before;
    /** Where the page with a title that is being composed belongs. */
    private static String feed;
    /** How much {@link #under} added last. */
    private static float added;

    private TopEdge() {
    }

    /** A page, known by the Compose state that says how much of its top bar shows, 1 to 0. */
    private static final class Page implements Function1<Object, Object> {
        final WeakReference<Object> state;
        /** The package of its screen, the only one in there. */
        final String of;
        /** The screen with the bar it is in, one for each activity. */
        final WeakReference<Object> in = new WeakReference<>(BarHooks.screen());
        /** Where it is, as Compose last told it. */
        Object at;

        Page(Object state, String of) {
            this.of = of;
            this.state = new WeakReference<>(state);
        }

        @Override
        public Object invoke(Object coordinates) {
            at = coordinates;
            return null;
        }
    }

    // region From Reddit

    /** Home is about to be composed, with the state of its top bar. */
    public static void home(Object state) {
        home = page(state, HOME);
    }

    /** One with a title is, by a part of its screen. */
    public static void feed(Object part) {
        feed = packageOf(part);
    }

    /** The state of its title. */
    public static void titled(Object state) {
        titled = page(state, feed);
    }

    /** Its title is, or that of another page, which isn't in the list. */
    public static void title(Object state) {
        title = find(state);
    }

    /** The modifier a page has before it is kept below the status bar. */
    public static void before(Object modifier) {
        before = modifier;
    }

    public static Object homeInset(Object inset) {
        return inset(inset, home);
    }

    public static Object titledInset(Object inset) {
        return inset(inset, titled);
    }

    /** The modifier that keeps a page below the status bar, or in its place one that only tells where the page is. */
    private static Object inset(Object inset, Page page) {
        try {
            if (page != null && before != null && room() > 0f) return Bridge.positioned(before, page);
        } catch (Throwable t) {
            stop("A page can't go on behind the status bar", t); // i18n: skip
        } finally {
            before = null;
        }
        return inset;
    }

    /** The room a feed keeps for Home's top bar, in dp. */
    public static float underHome(float dp) {
        return dp + room();
    }

    /** The room one with a title keeps for that. */
    public static float under(float dp) {
        added = room();
        return dp + added;
    }

    /** The same number is the title's height, which stays. */
    public static float titleHeight(float dp) {
        float more = added;
        added = 0f;
        return dp - more;
    }

    /** The color of Home's top bar, a Compose one. */
    public static long homeColor(long color) {
        return faded(color, home);
    }

    public static long titleColor(long color) {
        return faded(color, title);
    }

    private static long faded(long color, Page page) {
        try {
            Object state = page == null || room() <= 0f ? null : page.state.get();
            // Solid until the blur comes: the bar would lie over what is under it.
            return state == null ? color : faded(color, (Float) Bridge.value(state) / COMES);
        } catch (Throwable t) {
            stop("The top bar can't be cleared", t); // i18n: skip
            return color;
        }
    }

    // endregion

    /** {@code color} with as much of itself as shows of the bar. Compose keeps sRGB as ARGB in the high half. */
    static long faded(long color, float shown) {
        // Another color space, in the lowest bits, is packed in another way.
        if ((color & 0x3F) != 0 || shown >= 1f) return color;
        long alpha = Math.round((color >>> 56) * (double) Math.max(0f, shown));
        return color & 0x00FFFFFFFFFFFFFFL | alpha << 56;
    }

    private static Page page(Object state, String of) {
        Page page = find(state);
        if (page == null && state != null) pages.add(page = new Page(state, of));
        return page;
    }

    private static Page find(Object state) {
        Page found = null;
        for (Iterator<Page> all = pages.iterator(); all.hasNext(); ) {
            Page page = all.next();
            Object of = page.state.get();
            if (of == null) all.remove();
            else if (of == state) found = page;
        }
        return found;
    }

    /** In dp, or 0. Whoever composes with it is composed again when it changes. */
    private static float room() {
        try {
            return room == null || broken ? 0f : (Float) Bridge.value(room);
        } catch (Throwable t) {
            stop("The status bar's height is unknown", t); // i18n: skip
            return 0f;
        }
    }

    private static void stop(String why, Throwable t) {
        Log.e(RedditHooks.TAG, why, t);
        broken = true;
    }

    // region From the bar's page

    /** Before Reddit composes anything: a state made during that couldn't be read outside of it yet. */
    static void prepare(Context context) {
        if (Compatibility.topYields(context)) {
            Log.i(RedditHooks.TAG, "Status bar: Morphe's see-through one is on, ours stays away");
            return;
        }
        try {
            if (room == null) room = Bridge.newState(0f);
        } catch (Throwable t) {
            stop("The pages stay below the status bar", t); // i18n: skip
        }
    }

    /** Each frame with our bar: gives the pages their room, and the blur its place while one is scrolled. */
    static void follow(FloatingBar bar, View compose, boolean covered) {
        try {
            int px = room == null || broken ? 0 : statusBar(compose);
            setRoom(px / compose.getResources().getDisplayMetrics().density);
            bar.setTopEdge(px > 0 && !covered && scrolled() ? px : 0);
        } catch (Throwable t) {
            stop("The top edge can't be followed", t); // i18n: skip
            bar.setTopEdge(0);
        }
    }

    /** Our bar is gone: Reddit's own layout. */
    static void end() {
        try {
            setRoom(0f);
        } catch (Throwable t) {
            stop("The pages can't be put back", t); // i18n: skip
        }
    }

    /** An activity is gone, with the pages it had. */
    static void forget(BarHooks.Own own) {
        pages.removeIf(page -> page.in.get() == own.screen);
        blurred = null;
    }

    private static void setRoom(float dp) {
        if (room != null && (Float) Bridge.readState(room) != dp) Bridge.writeState(room, dp);
    }

    /** The status bar's height over the pages, in px. 0 where they don't begin at the window's top, or something is at its sides. */
    @SuppressWarnings("deprecation")
    private static int statusBar(View compose) {
        WindowInsets insets = compose.getRootWindowInsets();
        if (insets == null) return 0;
        int[] at = new int[2];
        compose.getLocationInWindow(at);
        if (at[1] != 0) return 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            return bars.left == 0 && bars.right == 0 ? bars.top : 0;
        }
        return insets.getSystemWindowInsetLeft() == 0 && insets.getSystemWindowInsetRight() == 0
                ? insets.getSystemWindowInsetTop() : 0;
    }

    /** Whether the page in front is one of these and its top bar is gone. The ones below stay composed. */
    private static boolean scrolled() {
        String front = null;
        Page shown = null;
        for (Page page : pages) {
            if (page.at == null) continue;
            if (!Bridge.isAttached(page.at)) {
                page.at = null;
                continue;
            }
            if (front == null) front = front();
            // Of two alike, the later one is over the other.
            if (page.of.equals(front) && page.in.get() == BarHooks.screen()) shown = page;
        }
        Object state = shown == null || Bridge.toRoot(shown.at, 0L) != 0L ? null : shown.state.get();
        if (state == null) {
            blurred = null;
            return false;
        }
        float bar = (Float) Bridge.value(state);
        blurs = blurs(blurred == shown && blurs, blurred == shown ? barBefore : 1f, bar);
        blurred = shown;
        barBefore = bar;
        return blurs;
    }

    /** The page the blur was last decided for, how much of its top bar showed then, and what came of it. */
    private static Page blurred;
    private static float barBefore;
    private static boolean blurs;

    /** Whether the blur shows with {@code now} of the top bar there, after {@code before}: as it was while that rests. */
    static boolean blurs(boolean was, float before, float now) {
        if (now == before) return was;
        return now < (now < before ? COMES : GOES);
    }

    /** Where the page in front belongs. */
    private static String front() {
        Object screen = BarHooks.screen();
        Object stack = screen == null ? null : Bridge.stackOfScreen(screen);
        // Being built still, there's none.
        List<?> open = stack == null ? null : Bridge.pages(stack);
        return open == null || open.isEmpty() ? "" : packageOf(Bridge.screenOf(open.get(open.size() - 1)));
    }

    private static String packageOf(Object of) {
        String name = of == null ? "" : of.getClass().getName();
        return name.substring(0, Math.max(0, name.lastIndexOf('.')));
    }

    // endregion
}
