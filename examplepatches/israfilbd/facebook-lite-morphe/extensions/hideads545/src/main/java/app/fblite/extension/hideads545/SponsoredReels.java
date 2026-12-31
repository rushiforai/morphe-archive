package app.fblite.extension.hideads545;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Sponsored reels and reel video ads of Facebook Lite 545.0.0.8.109.
 *
 * A reel is an ad when its component tree carries a "Sponsored" label (see {@link SponsoredPosts#isLabel}), or
 * when its video's tracking JSON names an "adid" ({@link AdVideos}, in any language). The server updates the list
 * by child index, so nothing is removed. An ad is marked unsnappable, and because a swipe can still stop on it
 * (the app honours that mark only on some of its swipe paths), the pager is also moved on to the next reel that is
 * not an ad as soon as one is at rest on screen. A reel is often filled in by the server only when it is near the
 * screen, so an ad can show for a moment first.
 *
 * Names in 545.0.0.8.109: pager X.10R with layout A05, snap A08, handler A09 and AT2() true when horizontal;
 * items in layout.A0L; item X.0zT with tree in A0B.A04 and A0N false when a swipe skips it; component flag
 * X.0hh.A34; child position X.0yt.A02(View); handler X.11C.A01(X.11C, int, boolean) scrolls to an item.
 */
public final class SponsoredReels {
    private static final long SCAN_INTERVAL_MS = 500;
    /** While a Reels list is on screen. */
    private static final long REELS_INTERVAL_MS = 120;
    /** How long an ad has to rest on screen before it is skipped. */
    private static final long SETTLE_MS = 200;
    /** The same while the list still says it is scrolling, so that a finger resting on it is left alone. */
    private static final long SETTLE_SCROLLING_MS = 1200;
    private static final long SKIP_GAP_MS = 500;
    private static final long RETRY_MS = 900;
    private static final int MAX_TRIES = 3;
    /** Reels looked at around the one on screen. */
    private static final int BEHIND = 3;
    private static final int AHEAD = 8;
    private static final long LABEL_CACHE_MS = 600;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** Reel tree -> {has a sponsored label, when it was looked at}. */
    private static final Map<Object, Object[]> LABELS = new WeakHashMap<>();
    private static final Map<Object, Boolean> ORIGINAL_SNAPPABLE = new WeakHashMap<>();
    private static final Map<Object, Boolean> ORIGINAL_STOPS = new WeakHashMap<>();

    private static Activity front;
    private static boolean resolved;
    private static boolean disabled;
    private static int failures;

    private static Class<?> pagerClass, itemClass, renderClass, componentClass;
    private static Method horizontal, positionOf;
    private static Field fLayout, fSnap, fHandler, fMode, fItems, fRender, fSnappable, fTree, fStops;

    private static WeakReference<View> reelsPager = new WeakReference<>(null);
    private static int lastShown = -1;
    private static int lastTop;
    /** The last reel on screen that was not an ad: it tells which way the user is going. */
    private static int lastOrganic = -1;
    private static long restingSince;
    private static long shownSince;
    private static long lastFind;
    private static long lastSkip;
    private static int tries;
    private static String lastWait = "";
    private static String lastSummary = "";

    private SponsoredReels() {
    }

    static void install(Application application) {
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                if (!activity.getClass().getName().equals("com.facebook.lite.MainActivity")) return;
                AdLog.init(activity.getApplicationContext());
                front = activity;
                MAIN.removeCallbacks(SCAN);
                MAIN.postDelayed(SCAN, SCAN_INTERVAL_MS);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (front != activity) return;
                front = null;
                MAIN.removeCallbacks(SCAN);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static final Runnable SCAN = new Runnable() {
        @Override
        public void run() {
            Activity activity = front;
            if (activity == null || disabled) return;
            long next = SCAN_INTERVAL_MS;
            try {
                if (AdLog.setting("reels_hide_ads", true)) {
                    if (!resolved) resolve();
                    View pager = reelsPager.get();
                    long now = SystemClock.uptimeMillis();
                    // Looked for again now and then, since another Reels screen may have opened on top.
                    if (pager == null || !pager.isShown() || now - lastFind >= SCAN_INTERVAL_MS) {
                        lastFind = now;
                        pager = find(activity.getWindow().getDecorView());
                        if (pager != reelsPager.get()) {
                            reelsPager = new WeakReference<>(pager);
                            lastShown = -1;
                            lastOrganic = -1;
                        }
                    }
                    if (pager != null) {
                        next = REELS_INTERVAL_MS;
                        handle((ViewGroup) pager);
                    }
                }
                failures = 0;
            } catch (Throwable t) {
                // A list changing under the scan is normal; only repeated failures switch this off.
                failures++;
                AdLog.log("reels545", "Reels scan failed (" + failures + "/10)", t);
                if (failures >= 10) {
                    disabled = true;
                    Log.e(OriginalClass.TAG, "Skipping sponsored reels failed, turning it off", t);
                }
            }
            MAIN.postDelayed(this, next);
        }
    };

    private static View find(View view) throws Exception {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (pagerClass.isInstance(view)) return isReels(view) ? view : null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            // Topmost first.
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View found = find(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Vertical and snapping one item at a time. The feed's lists do not snap. */
    private static boolean isReels(View pager) throws Exception {
        if ((Boolean) horizontal.invoke(pager)) return false;
        Object snap = fSnap.get(pager);
        return snap != null && fMode.getInt(snap) != 0;
    }

    private static void handle(ViewGroup pager) throws Exception {
        Object layout = fLayout.get(pager);
        Object list = layout == null ? null : fItems.get(layout);
        if (!(list instanceof List)) return;
        List<?> items = (List<?>) list;
        int count = items.size();

        // The item on screen is the most visible view.
        View[] views = new View[pager.getChildCount()];
        int[] positions = new int[views.length];
        int shown = -1;
        View shownView = null;
        int bestVisible = 0;
        for (int i = 0; i < views.length; i++) {
            views[i] = pager.getChildAt(i);
            positions[i] = (Integer) positionOf.invoke(null, views[i]);
            if (positions[i] < 0 || positions[i] >= count) continue;
            int visible = Math.min(views[i].getBottom(), pager.getHeight()) - Math.max(views[i].getTop(), 0);
            if (visible > bestVisible && visible >= pager.getHeight() * 0.55f) {
                bestVisible = visible;
                shown = positions[i];
                shownView = views[i];
            }
        }
        if (shown < 0) {
            restingSince = SystemClock.uptimeMillis();
            return;
        }

        int from = Math.max(0, shown - BEHIND);
        int to = Math.min(count, shown + AHEAD + 1);
        Object[] item = new Object[to - from];
        Object[] tree = new Object[to - from];
        for (int i = from; i < to; i++) {
            Object value = items.get(i);
            if (!itemClass.isInstance(value)) continue;
            item[i - from] = value;
            Object render = fRender.get(value);
            Object root = renderClass.isInstance(render) ? fTree.get(render) : null;
            if (componentClass.isInstance(root)) tree[i - from] = root;
        }
        // The video on an item view says whether it is an ad. The list holds the next view before it is on screen.
        for (int i = 0; i < views.length; i++) {
            int p = positions[i];
            if (p >= from && p < to && tree[p - from] != null) AdVideos.check(views[i], tree[p - from]);
        }

        long now = SystemClock.uptimeMillis();
        boolean[] video = new boolean[to - from];
        boolean[] label = new boolean[to - from];
        int reels = 0;
        int labelled = 0;
        for (int i = 0; i < to - from; i++) {
            if (tree[i] == null) continue;
            reels++;
            video[i] = AdVideos.isAd(tree[i]);
            label[i] = labelled(tree[i], i + from == shown, now);
            if (label[i]) labelled++;
        }
        // Every reel around here looking sponsored means the label rule is wrong for this list.
        boolean unreliable = reels >= 5 && labelled == reels;
        boolean[] ad = new boolean[to - from];
        for (int i = 0; i < to - from; i++) {
            ad[i] = video[i] || (label[i] && !unreliable);
            if (tree[i] == null) continue;
            if (ad[i]) {
                if (!ORIGINAL_SNAPPABLE.containsKey(item[i])) ORIGINAL_SNAPPABLE.put(item[i], fSnappable.getBoolean(item[i]));
                if (!ORIGINAL_STOPS.containsKey(tree[i])) ORIGINAL_STOPS.put(tree[i], fStops.getBoolean(tree[i]));
                fSnappable.setBoolean(item[i], false);
                fStops.setBoolean(tree[i], false);
            } else {
                Boolean snappable = ORIGINAL_SNAPPABLE.remove(item[i]);
                if (snappable != null) fSnappable.setBoolean(item[i], snappable);
                Boolean stops = ORIGINAL_STOPS.remove(tree[i]);
                if (stops != null) fStops.setBoolean(tree[i], stops);
            }
        }
        if (AdLog.enabled()) summarize(count, from, tree, ad, video, shown);

        // At rest: the same item at the same place, and centred. The reel's content may keep changing.
        int top = shownView.getTop();
        boolean centred = Math.abs(top + shownView.getHeight() / 2 - pager.getHeight() / 2) <= pager.getHeight() / 10;
        if (shown != lastShown) {
            tries = 0;
            shownSince = now;
        }
        if (shown != lastShown || top != lastTop || !centred) restingSince = now;
        lastShown = shown;
        lastTop = top;

        if (!ad[shown - from]) {
            if (tree[shown - from] != null) lastOrganic = shown;
            lastWait = "";
            return;
        }
        long resting = now - restingSince;
        int scrolling = scrollState(pager);
        if (resting < (scrolling == 0 ? SETTLE_MS : SETTLE_SCROLLING_MS)) {
            if (now - shownSince > 2000) waiting(shown, centred ? "not at rest" : "not centred");
            return;
        }
        if (now - lastSkip < (tries == 0 ? SKIP_GAP_MS : RETRY_MS)) return;
        if (tries >= MAX_TRIES) {
            waiting(shown, "still on it after " + MAX_TRIES + " tries");
            return;
        }
        // Onwards, or back when the user came from the reel below.
        int step = lastOrganic > shown && lastOrganic <= shown + BEHIND ? -1 : 1;
        int target = next(tree, ad, from, shown, step);
        if (target < 0) target = next(tree, ad, from, shown, -step);
        Object handler = fHandler.get(pager);
        if (target < 0 || handler == null) {
            waiting(shown, target < 0 ? "no other reel loaded" : "no scroll handler");
            return;
        }
        AdLog.log("reels545", "SKIP sponsored reel " + shown + " -> " + target + " of " + count
                + " scrollState=" + scrolling + " try=" + (tries + 1));
        Class<?> scroller = fHandler.getType();
        scroller.getMethod("A01", scroller, int.class, boolean.class).invoke(null, handler, target, false);
        lastSkip = now;
        tries++;
    }

    /** The nearest reel in this direction that is not an ad, or -1. */
    private static int next(Object[] tree, boolean[] ad, int from, int shown, int step) {
        for (int i = shown + step - from; i >= 0 && i < tree.length; i += step) {
            if (tree[i] != null && !ad[i]) return i + from;
        }
        return -1;
    }

    private static boolean labelled(Object tree, boolean fresh, long now) throws Exception {
        Object[] cached = LABELS.get(tree);
        if (!fresh && cached != null && now - (Long) cached[1] < LABEL_CACHE_MS) return (Boolean) cached[0];
        boolean result = SponsoredPosts.hasLabel(tree);
        LABELS.put(tree, new Object[] {result, now});
        return result;
    }

    private static void waiting(int shown, String reason) {
        String line = "WAIT ad on screen at " + shown + ": " + reason;
        if (line.equals(lastWait)) return;
        lastWait = line;
        AdLog.log("reels545", line);
    }

    private static int scrollState(View pager) {
        try {
            return (Integer) pager.getClass().getMethod("getScrollState").invoke(pager);
        } catch (Throwable t) {
            return 0;
        }
    }

    /** Debug log (Morphe settings, Debug logging): the reels around the one on screen, and its texts. */
    private static void summarize(int count, int from, Object[] tree, boolean[] ad, boolean[] video, int shown) {
        try {
            StringBuilder flags = new StringBuilder();
            for (int i = 0; i < tree.length; i++) {
                if (i + from == shown) flags.append('>');
                flags.append(tree[i] == null ? '?' : ad[i] ? (video[i] ? 'V' : 'S') : '.');
            }
            String line = "REELS items=" + count + " shown=" + shown + " from=" + from + " " + flags;
            if (tree[shown - from] != null) {
                line += "\n    on screen: " + AdLog.cut(SponsoredPosts.describe(tree[shown - from]), 600);
            }
            if (line.equals(lastSummary)) return;
            lastSummary = line;
            AdLog.log("reels545", line);
        } catch (Throwable ignored) {
        }
    }

    private static synchronized void resolve() throws Exception {
        ClassLoader app = SponsoredReels.class.getClassLoader();
        pagerClass = Class.forName("X.10R", false, app);
        itemClass = Class.forName("X.0zT", false, app);
        renderClass = Class.forName("X.0zN", false, app);
        componentClass = Class.forName("X.0hh", false, app);
        horizontal = pagerClass.getMethod("AT2");
        positionOf = Class.forName("X.0yt", false, app).getMethod("A02", View.class);
        fLayout = declared(pagerClass, "A05");
        fSnap = declared(pagerClass, "A08");
        fHandler = declared(pagerClass, "A09");
        fMode = declared(Class.forName("X.0ys", false, app), "A02");
        fItems = declared(Class.forName("com.facebook.lite.components.scroll.AbsoluteLayoutManager", false, app), "A0L");
        fRender = declared(itemClass, "A0B");
        fSnappable = declared(itemClass, "A0N");
        fTree = declared(renderClass, "A04");
        fStops = declared(componentClass, "A34");
        resolved = true;
    }

    private static Field declared(Class<?> owner, String name) throws Exception {
        Field f = owner.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
}
