package app.southstar21.extension.x.navbar;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.SideLook;
import app.southstar21.extension.x.Safe;
import app.southstar21.extension.x.XHooks;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

/**
 * X's navigation bar: what the Navigation bar patch calls. X draws its glass bar through one
 * function, and {@link #pill} answers whether ours stands there instead. When anything of ours
 * fails, it answers no from then on and X draws its own bar again.
 */
@SuppressWarnings("unused")
public final class NavBar {
    private static final Latch LATCH = new Latch(NavBar::onFailed);
    /**
     * A Compose state: whether our view stands in the bar's place. The answer {@link #pill} gives is
     * this state (and how many tabs X hands it) and nothing else, so it only changes together with X composing
     * the page around the bar again. An answer that changed on its own could put our view inside what Compose
     * remembers of X's bar.
     */
    private static Object ours;
    /** What {@link #ours} was last set to, for those who ask outside of the bar. */
    private static volatile boolean up;
    /** Whether the last bar X composed was ours. */
    private static volatile boolean shows;
    /** The bar, as long as something of X's holds the place it stands in. */
    private static WeakReference<LiveBar> live = new WeakReference<>(null);
    private static String logged;

    private NavBar() {
    }

    /** Whether the Navigation bar patch is in this app. The patch makes this true. */
    public static boolean isIncluded() {
        return false;
    }

    /**
     * With every main activity. Whether our bar shows is settled by the first: turning it on or off takes a
     * restart. {@code elsewhere} as in {@link LastRun}.
     */
    public static void start(Activity activity, int elsewhere) {
        if (ours != null) return;
        boolean on = BarSettings.ON.get() && LATCH.holds() && LastRun.allows(activity, elsewhere);
        // Noted before the first frame with it: a crash of X's own code, on ours, is one nothing here can catch.
        if (on) LastRun.up(activity);
        up = on;
        ours = Bridge.newState(on);
        PostButton.start();
        if (on) Safe.hook("Coloring the post button", () -> PostButton.dress(activity));
        Log.i(XHooks.TAG, "Navigation bar: " + (on ? "ours" : "X's own")); // i18n: skip
    }

    // region Hooks

    /** Whether X lays its page out for its glass bar, which floats over the page: {@code theirs} is X's own answer. */
    public static boolean glassLayout(boolean theirs) {
        return hosts() || theirs;
    }

    /** X composes the page with the bar. {@code badges} has the tabs and what's on them. */
    public static void landing(Object badges) {
        if (!LATCH.holds()) return;
        try {
            Map<?, ?> before = data;
            data = Bridge.tabData(badges);
            if (before == null || before.equals(data)) return;
            // The bar itself may not be composed again for it.
            LiveBar bar = live.get();
            if (bar != null) MAIN.post(() -> Safe.hook("New badges", () -> bar.badges(data, READER)));
        } catch (Throwable t) {
            LATCH.stopped("Reading the tabs", t);
        }
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Map<?, ?> data;

    /**
     * Whether X has to keep its bar open: while ours is there, which shrinks and hides by itself. What X puts
     * beside a folded bar (the compose button) stays above ours then.
     */
    public static boolean holdsOpen() {
        return shows && hosts();
    }

    /**
     * X is about to compose its compose button, right before its bar. The blur of ours reaches further up than
     * the bar, over the lower end of the button if that weren't raised above it.
     */
    public static Object button(Object modifier) {
        try {
            return hosts() ? Bridge.raised(modifier) : modifier;
        } catch (Throwable t) {
            LATCH.stopped("Raising the compose button", t);
            return modifier;
        }
    }

    /** What X's post button finds its place beside the bar by, or null where X has no glass bar. */
    public static Object anchor(Object theirs) {
        try {
            return theirs != null && hosts() ? PostButton.anchor(theirs) : theirs;
        } catch (Throwable t) {
            LATCH.stopped("Placing the post button", t);
            return theirs;
        }
    }

    /** X is about to compose its post button on any of its pages, {@code shown} or not. */
    public static Object post(boolean shown, Object modifier) {
        try {
            return hosts() ? PostButton.composes(shown, modifier) : modifier;
        } catch (Throwable t) {
            LATCH.stopped("Taking the post button over", t);
            return modifier;
        }
    }

    /**
     * How far up from the page's end X keeps touches from the page while its bar is open. A post button beside the
     * bar would be under that, so there's none of it then, as beside X's own folded bar.
     */
    @SuppressWarnings("unchecked")
    public static Object shield(Object theirs) {
        try {
            return hosts() && theirs instanceof Function0 ? PostButton.shield((Function0<Object>) theirs) : theirs;
        } catch (Throwable t) {
            LATCH.stopped("Making room for the post button", t);
            return theirs;
        }
    }

    /** What X fills its floating buttons with, on any page. */
    public static long buttonFill(long theirs) {
        try {
            SideLook look = PostButton.look();
            return look == null ? theirs : Packed.color(look.fill);
        } catch (Throwable t) {
            LATCH.stopped("Coloring the post button", t);
            return theirs;
        }
    }

    /** What X draws on them. */
    public static long buttonInk(long theirs) {
        try {
            SideLook look = PostButton.look();
            return look == null ? theirs : Packed.color(look.ink);
        } catch (Throwable t) {
            LATCH.stopped("Coloring the post button's icon", t);
            return theirs;
        }
    }

    public static void posted() {
        PostButton.composed();
    }

    /** X composes one of its icons, any of them. */
    public static void icon(Object icon) {
        try {
            PostButton.draws(icon);
        } catch (Throwable t) {
            LATCH.stopped("Reading the post button's icon", t);
        }
    }

    /** X's post button came or went, or has another icon. */
    static void postButton() {
        LiveBar bar = live.get();
        if (bar != null && hosts()) bar.button();
    }

    /** X is about to give its bar the place for these tabs: the {@link #sides} asked for next are theirs. */
    public static void tabs(List<?> tabs) {
        placed = tabs;
    }

    private static List<?> placed;

    /**
     * What X keeps free beside its own bar, which ours doesn't want: the blur goes from one side of the page to
     * the other, and the bar has its own room at the sides.
     */
    public static Object sides(Object modifier) {
        try {
            if (placed != null && stands(placed) && LATCH.holds()) return modifier;
        } catch (Throwable t) {
            LATCH.stopped("Making the bar's place", t);
        }
        return Bridge.sides(modifier);
    }

    /**
     * Whether our view stands in the place of X's bar with these tabs. Also read when the answer is no: a change
     * asks for a new one.
     */
    private static boolean stands(List<?> tabs) {
        return ours != null && Boolean.TRUE.equals(Bridge.readState(ours))
                && tabs.size() >= XTab.FEWEST && tabs.size() <= XTab.MOST;
    }

    /**
     * X is about to compose its glass bar.
     *
     * @return true when our view stands there, and X has to leave its bar out
     */
    public static boolean pill(Object stretch, Object openness, boolean glass, Object haze, boolean flag,
                               Object icons, List<?> tabs, boolean otherFlag, Map<?, ?> extras,
                               Function1<Object, ?> click, Function1<Object, ?> longPress, Function1<Object, ?> sized,
                               Object trailing, Object selected, Object controller, Object state, Object mode,
                               Object modifier, Object composer, int changed, int changedToo) {
        Object place;
        BarState now;
        int free;
        try {
            XApp.INSTANCE.count(tabs.size());
            shows = stands(tabs) && LATCH.holds();
            LiveBar bar = live.get();
            PostButton.soon(shows && (bar == null ? PostButton.IN_BAR.get() : bar.takesButton()));
            if (!shows) return false;
            Object palette = Bridge.palette(composer);
            now = new BarState(XTab.list(tabs, data, READER), selected, glass ? haze : null,
                    Bridge.isLight(palette), Packed.argb(Bridge.ink(palette)), Packed.argb(Bridge.background(palette)),
                    Packed.argb(Bridge.accent(palette)), click, longPress, trailing);
            log(now);
            // A layer of its own: a frame of ours leaves what's around it as it is.
            free = PostButton.free();
            place = free == 0 ? modifier
                    : Bridge.endPadding(modifier, free / Resources.getSystem().getDisplayMetrics().density);
            place = Bridge.onSized(Bridge.ownLayer(place, NOTHING), guarded(Bridge.sizeListener(extra(sized))));
        } catch (Throwable t) {
            LATCH.stopped("Reading X's bar", t);
            return false;
        }
        // From here Compose has begun our view. Nothing of ours runs in it but the two functions
        // given, which never throw.
        Bridge.androidView(FACTORY, place, view -> update(view, now, free), composer, 0, 0);
        return true;
    }

    // endregion

    /** How high X's own bar is. */
    private static final int THEIRS_DP = 62;

    /**
     * Tells X how much higher than its own bar ours is. X counts its bar itself and is only told of what that has
     * on top, to keep the ends of its lists and the compose button above it.
     */
    private static Function1<Object, Object> extra(Function1<Object, ?> theirs) {
        int own = Math.round(THEIRS_DP * Resources.getSystem().getDisplayMetrics().density);
        return height -> {
            theirs.invoke(Math.max(0, (Integer) height - own));
            return Safe.nothing();
        };
    }

    /** Compose calls it while it measures the page, where nothing may be thrown. */
    private static Function1<Object, Object> guarded(Function1<?, ?> theirs) {
        @SuppressWarnings("unchecked") Function1<Object, ?> listener = (Function1<Object, ?>) theirs;
        return size -> {
            try {
                listener.invoke(size);
            } catch (Throwable t) {
                stopped("Telling X the bar's height", t);
            }
            return Safe.nothing();
        };
    }

    private static final XTab.Data READER = new XTab.Data() {
        @Override
        public int badge(Object data) {
            return Bridge.badge(data);
        }

        @Override
        public boolean unread(Object data) {
            return Bridge.unread(data);
        }
    };

    private static final Function1<Object, Object> NOTHING = layer -> Safe.nothing();

    private static final Function1<Object, Object> FACTORY = context -> {
        try {
            return bar((Context) context).newPlace((Context) context);
        } catch (Throwable t) {
            stopped("Making the bar", t);
            return new View((Context) context);
        }
    };

    private static Object update(Object view, BarState now, int free) {
        try {
            if (view instanceof BarPlace) ((BarPlace) view).show(now, free);
        } catch (Throwable t) {
            stopped("Updating the bar", t);
        }
        return Safe.nothing();
    }

    /** The bar of the activity {@code context} is in. */
    private static LiveBar bar(Context context) {
        Activity activity = null;
        for (Context at = context; activity == null && at instanceof ContextWrapper; at = ((ContextWrapper) at).getBaseContext()) {
            if (at instanceof Activity) activity = (Activity) at;
        }
        if (activity == null) activity = XHooks.activity();
        LiveBar bar = live.get();
        if (bar != null && bar.activity == activity) return bar;
        if (bar != null) bar.detach();
        bar = new LiveBar(activity);
        live = new WeakReference<>(bar);
        return bar;
    }

    private static boolean hosts() {
        return up && LATCH.holds();
    }

    private static void log(BarState now) {
        String summary = now.summary();
        if (summary.equals(logged)) return;
        logged = summary;
        Log.i(XHooks.TAG, "X's bar: " + summary);
    }

    static void stopped(String where, Throwable t) {
        LATCH.stopped(where, t);
    }

    static String failure() {
        return LATCH.why();
    }

    private static void onFailed() {
        Log.e(XHooks.TAG, "Navigation bar stopped, X's own is back. " + LATCH.why(), LATCH.cause());
        up = false;
        putBack();
        Safe.hook("Noting that our bar is off", () -> LastRun.down(XHooks.activity()));
    }

    /** Puts X's bar there. Later, never in the middle of composing or drawing. */
    private static void putBack() {
        if (ours == null) return;
        String what = "Putting X's bar back"; // i18n: skip
        Safe.hook(what, () -> MAIN.post(() -> Safe.hook(what, () -> {
            Bridge.writeState(ours, false);
            PostButton.soon(false);
            PostButton.undress();
            LiveBar bar = live.get();
            if (bar != null) bar.detach();
        })));
    }
}
