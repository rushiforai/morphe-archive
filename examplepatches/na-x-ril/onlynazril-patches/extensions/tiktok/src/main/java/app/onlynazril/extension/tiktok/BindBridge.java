package app.onlynazril.extension.tiktok;

import android.os.Handler;
import android.os.Looper;

import app.onlynazril.extension.tiktok.internal.Debug;
import app.onlynazril.extension.tiktok.internal.Reflect;

/**
 * Entered by the hook at each surface's binder, so the name renderer knows where it is.
 *
 * Two jobs, both about what is in hand at a bind: mark which surface is rendering, and remember the
 * region the account itself carries.
 *
 * The region is remembered per handle, and it is the **account's** region that is remembered — the
 * same field a name read straight off the model would give (`User.getRegion`). An item carries a
 * region of its own as well, and it is not the same thing: attributing a video's region to the
 * person who posted it is how a comment ends up showing the country of a video it has nothing to
 * do with.
 *
 * Captured at bind rather than only from the getter because the item is in hand there, on the same
 * thread that renders the name. The old ThreadLocal-only stash assumed the getter ran on that
 * thread too, which it does not — the feed parses elsewhere — so the value never reached the
 * header.
 *
 * This class only fills the cache; deciding what a region is belongs to `RegionSource`, so there is
 * one answer to that question rather than one per caller.
 */
public final class BindBridge {
    private static final ThreadLocal<String> CURRENT_SURFACE = new ThreadLocal<>();
    private static final long SURFACE_WINDOW_MS = 200L;

    /**
     * One handler for the process. A bind happened per item, and each one built a Handler, a
     * Looper lookup and a Message just to clear a ThreadLocal 200 ms later.
     */
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** The pending clear, so a new bind replaces the old one instead of queueing another. */
    private static final Runnable CLEAR = () -> CURRENT_SURFACE.remove();

    private static boolean announcedFeed;
    private static int bindLogs = 60;

    private BindBridge() {}

    /**
     * Comment cell bind entry and exit. Marks the surface for the duration of the bind, so the
     * renderer does not have to walk the stack for every comment: that walk was the comment list's
     * cost, once per name drawn.
     */
    public static void enterComments() {
        CURRENT_SURFACE.set(Surfaces.COMMENTS);
    }

    public static void leaveComments() {
        CURRENT_SURFACE.remove();
    }

    /** Feed binder entry — the one place the item and its author are both in hand. */
    public static void onBind(Object videoItemParams) {
        if (!announcedFeed) {
            announcedFeed = true;
            Debug.mark("first feed bind");
            Debug.print("feed bind hook fired" + Debug.by(4));
        }
        markSurface(Surfaces.FEED);
        captureItem(videoItemParams);
        // One line per bind: the same item bound twice in a row is what a re-render is, and this is
        // the only place it can be seen. The reads behind it are reflection, so they are skipped
        // once the budget is spent rather than built and then dropped by the log.
        if (bindLogs <= 0) return;
        bindLogs--;
        Object aweme = Reflect.property(videoItemParams, "getAweme", "mAweme");
        Object author = Reflect.property(aweme, "getAuthor", "author");
        Debug.print("feed bind @" + RegionSource.handleOf(author)
                + " aid=" + Reflect.string(aweme, "getAid", "aid")
                + " pos=" + Reflect.property(videoItemParams, "getCurrentPosition", "currentPosition")
                + Debug.by(4));
    }

    /** Secondary capture: any other place that touches the item's region. */
    public static void captureAwemeRegionFromAweme(Object aweme) {
        rememberAuthor(aweme);
    }

    public static String currentSurface() {
        return CURRENT_SURFACE.get();
    }

    private static void captureItem(Object videoItemParams) {
        if (videoItemParams == null) return;
        try {
            rememberAuthor(Reflect.property(videoItemParams, "getAweme", "mAweme"));
        } catch (Throwable ignored) {
        }
    }

    /** The account's own region, stored against the handle the name will be rendered from. */
    private static void rememberAuthor(Object aweme) {
        if (aweme == null) return;
        try {
            Object author = Reflect.property(aweme, "getAuthor", "author");
            if (author == null) return;
            RegionSource.remember(RegionSource.handleOf(author), RegionSource.accountRegion(author));
            // The author is the one user a video carries in full, and a comment made by that
            // author can later be recognised by uid even when its own payload omits the region.
            RegionSource.rememberAuthor(
                    Reflect.string(author, "getUid", "uid"), RegionSource.forAweme(aweme));
        } catch (Throwable ignored) {
        }
    }

    /** Feeds the fast path: while a bind is in flight, most renders belong to that surface. */
    private static void markSurface(String surface) {
        CURRENT_SURFACE.set(surface);
        try {
            MAIN.removeCallbacks(CLEAR);
            MAIN.postDelayed(CLEAR, SURFACE_WINDOW_MS);
        } catch (Throwable ignored) {
            // A bind before the main looper exists leaves the marker to the next bind.
        }
    }
}
