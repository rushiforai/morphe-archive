package app.southstar21.extension.instagram.liquidglass;

import app.southstar21.extension.instagram.compat.Yields;

import android.app.Activity;
import android.content.res.Configuration;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import app.southstar21.extension.shared.settings.Dims;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.Health;

/**
 * Frosted screen edges: on Home and Search the feed or grid blurs and fades as it scrolls under
 * the top of the screen and under the tab bar, like the scroll edge effect on iOS. Activity's
 * list is laid out below its header, so nothing scrolls under it; where Activity shows with the
 * tab bar it gets the bottom band.
 * <p>
 * Both bands are the glass engine's: the top one is {@link HeaderBlurController}'s (the feed and
 * the grid run up behind the status bar under a {@link EdgeBlurView}), the bottom one is an
 * {@link EdgeBlurView} behind the tab bar. Where the Header glass already makes the top band, or
 * the glass bar already makes the bottom one, nothing is added a second time. Blur needs
 * Android 12; below that the bands are the tinted fade alone. A band is recorded again only on
 * frames where the page under it was invalidated, scrolled or moved.
 */
final class FrostedEdges implements ViewTreeObserver.OnPreDrawListener {
    private static final long SCAN_MS = 500;
    /** Activity's page and list ids, which count as a page with edges for the bottom band. */
    private static final String[] ACTIVITY_PAGES = {"newsfeed_you", "activity_feed_root"};

    /**
     * The activities watched. A set: a FrostedEdges kept as a value here held its activity, the
     * key, so the entry never went once the activity was destroyed without drawing again. Its
     * window's pre-draw listener keeps it.
     */
    private static final Set<Activity> WATCHED = Collections.newSetFromMap(new WeakHashMap<>());
    private static boolean failed;
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Liquid Glass", "Frosted screen edges");

    private final Activity activity;
    private final View decor;
    private final float density;
    private HeaderBlurController top;
    private WeakReference<View> barRef = new WeakReference<>(null);
    private EdgeBlurView bottom;
    private final int[] location = new int[2];
    private final android.graphics.Rect visible = new android.graphics.Rect();
    /**
     * Whether this makes the top band itself. Decided once: the Header glass owns Home's and
     * Search's top band when it is on, and switching it takes a restart anyway.
     */
    private final boolean ownTop;
    /** Activity's list, found on each scan (it has no header of its own to look for). */
    private WeakReference<View> activityRef = new WeakReference<>(null);
    private long lastScan;
    private int forced = 3;
    private boolean wasShown;

    private FrostedEdges(Activity activity) {
        this.activity = activity;
        this.decor = activity.getWindow().getDecorView();
        this.density = activity.getResources().getDisplayMetrics().density;
        this.ownTop = !Yields.yields(Yields.Part.HEADER_GLASS) && !(LiquidGlassNavBarPatch.barActive()
                && LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.HEADER_BLUR));
    }

    /** Starts watching {@code activity}'s windows for the pages with edges. Never throws. */
    static void watch(Activity activity) {
        try {
            if (failed || !LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.FROSTED_EDGES)
                    || Yields.yields(Yields.Part.FROSTED_EDGES)) return;
            if (WATCHED.contains(activity)) return;
            FrostedEdges edges = new FrostedEdges(activity);
            WATCHED.add(activity);
            edges.decor.getViewTreeObserver().addOnPreDrawListener(edges);
        } catch (Throwable t) {
            stop(t);
        }
    }

    private static void stop(Throwable t) {
        if (failed) return;
        failed = true;
        Health.report(FEATURE, t);
    }

    private void stopWatching() {
        decor.getViewTreeObserver().removeOnPreDrawListener(this);
        WATCHED.remove(activity);
        if (bottom != null && bottom.getParent() instanceof ViewGroup) {
            ((ViewGroup) bottom.getParent()).removeView(bottom);
        }
        // The header backgrounds and the list's place it changed go back too.
        HeaderBlurController header = top;
        top = null;
        if (header == null) return;
        try {
            header.release();
        } catch (Throwable ignored) {
            // Going anyway.
        }
    }

    @Override
    public boolean onPreDraw() {
        try {
            if (failed || activity.isFinishing() || activity.isDestroyed()) {
                stopWatching();
                return true;
            }
            return !frame();
        } catch (Throwable t) {
            stop(t);
            stopWatching();
            return true;
        }
    }

    /** @return whether a layout changed, so the frame about to be drawn is stale */
    private boolean frame() {
        long now = android.os.SystemClock.uptimeMillis();
        boolean dark = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        boolean relaid = false;
        boolean live = forced > 0;
        if (forced > 0) forced--;
        if (ownTop) {
            // No video copies, like the bottom band: a video under the status bar is not copied every frame.
            if (top == null) top = new HeaderBlurController(decor, density, false, new String[0], false);
            live |= top.pagesDirty();
            relaid = top.onPreDraw(dark, live);
        }
        if (now - lastScan > SCAN_MS) {
            lastScan = now;
            barRef = new WeakReference<>(LiquidGlassNavBarPatch.findView(activity, "tab_bar"));
            View list = null;
            for (String id : ACTIVITY_PAGES) {
                list = LiquidGlassNavBarPatch.findView(activity, id);
                if (list != null) break;
            }
            activityRef = new WeakReference<>(list);
        }
        // With the Header glass on, its controller knows whether Home or Search is showing.
        boolean shown = ownTop ? top != null && top.pageShown() : HeaderBlurController.glassPageShown(decor);
        shown |= shownOnScreen(activityRef.get());
        if (shown != wasShown) {
            wasShown = shown;
            forced = 3;
        }
        relaid |= enforceBottom(dark, live, shown);
        if (relaid) forced = 3;
        return relaid;
    }

    /** Whether {@code page} is on screen now, not on a pager's page beside it. */
    private boolean shownOnScreen(View page) {
        return page != null && page.isShown() && page.getHeight() > 0 && page.getGlobalVisibleRect(visible)
                && visible.width() > page.getWidth() / 2;
    }

    /**
     * The band behind a solid bar: the glass bar has its own. It blurs only what Instagram draws
     * itself: copying the feed's video layers here would mean a screen copy every frame a video
     * plays, for a strip the solid bar mostly covers.
     */
    private boolean enforceBottom(boolean dark, boolean live, boolean pageShown) {
        View bar = barRef.get();
        boolean want = pageShown && bar != null && bar.isShown() && bar.getHeight() > 0
                && bar.getParent() instanceof FrameLayout && LiquidGlassNavBarPatch.barActive()
                && LiquidGlassNavBarPatch.SOLID.get() && LiquidGlassNavBarPatch.EXTEND_CONTENT.get()
                // Pages end above the docked bar.
                && !NavbarStyle.get().docked();
        if (!want) {
            if (bottom != null && bottom.getVisibility() != View.GONE) bottom.setVisibility(View.GONE);
            return false;
        }
        FrameLayout parent = (FrameLayout) bar.getParent();
        boolean relaid = false;
        if (bottom == null || bottom.getParent() != parent) {
            if (bottom != null && bottom.getParent() instanceof ViewGroup) {
                ((ViewGroup) bottom.getParent()).removeView(bottom);
            }
            bottom = new EdgeBlurView(bar.getContext(), density);
            parent.addView(bottom, Math.max(0, parent.indexOfChild(bar)),
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.BOTTOM));
            relaid = true;
        }
        // Right under the bar, whatever order Instagram gives the page's views.
        int barIndex = parent.indexOfChild(bar);
        if (parent.indexOfChild(bottom) != barIndex - 1) {
            parent.removeView(bottom);
            parent.addView(bottom, Math.max(0, parent.indexOfChild(bar)));
            relaid = true;
        }
        int inset = bottomInset(parent);
        int height = bar.getHeight() + inset + bottom.extraTop;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) bottom.getLayoutParams();
        if (lp.height != height || lp.bottomMargin != -inset) {
            lp.height = height;
            lp.bottomMargin = -inset;
            lp.gravity = Gravity.BOTTOM;
            bottom.setLayoutParams(lp);
            relaid = true;
        }
        bottom.setDark(dark);
        if (bottom.getVisibility() != View.VISIBLE) {
            bottom.setVisibility(View.VISIBLE);
            live = true;
        }
        if (!live) live = contentDirty(parent, bottom);
        if (live) bottom.invalidate();
        return relaid;
    }

    /** Whether a view under the band was invalidated, scrolled or moved since the last frame. */
    private static boolean contentDirty(ViewGroup parent, View band) {
        int index = parent.indexOfChild(band);
        for (int i = 0; i < index; i++) {
            View child = parent.getChildAt(i);
            if (!(child instanceof EdgeBlurView) && child.isDirty()) return true;
        }
        return false;
    }

    /** How far the bar's container stops above the screen bottom (the navigation bar), or 0. */
    private int bottomInset(ViewGroup parent) {
        android.view.WindowInsets insets = parent.getRootWindowInsets();
        if (insets == null || parent.getHeight() == 0) return 0;
        int nav = LiquidGlassController.navigationReach(insets);
        parent.getLocationInWindow(location);
        int gap = decor.getHeight() - (location[1] + parent.getHeight());
        return nav > 0 && gap > 0 && gap <= nav + Dims.dp(density, 4) ? gap : 0;
    }
}
