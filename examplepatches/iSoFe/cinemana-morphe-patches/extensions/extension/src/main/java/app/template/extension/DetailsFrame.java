package app.template.extension;

import android.content.Context;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;

import java.util.WeakHashMap;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Details page, tablet landscape only: the page's top area (the collapsing bar that used to carry the picture) is taken
 * out of the way. Before, the scrolling content lived BELOW that bar, so when the bar had shrunk to a strip at the top,
 * everything that scrolled up was cut at the strip's lower edge, and the bar painted a dark colour while it shrank.
 * Now the content scrolls over the whole page and starts at the same place as before (a top padding), nothing is cut,
 * and the picture only has to follow the scroll position.
 * If anything cannot be done, nothing is changed and the page stays as the app draws it.
 */
final class DetailsFrame {

    /** The content used to overlap the bottom of the top area by this much (behavior_overlapTop in the app's layout). */
    private static final float OVERLAP_DP = 140f;

    private static final WeakHashMap<View, Boolean> FLAT = new WeakHashMap<>();
    private static boolean logged;
    private static boolean loggedTouch;

    private DetailsFrame() {
    }

    /** True when this scroll view has been made to fill the page (see apply). */
    static boolean isFlat(View scroll) {
        return scroll != null && Boolean.TRUE.equals(FLAT.get(scroll));
    }

    /** Safe to call on every bind. Returns true when the content scrolls over the whole page. */
    static boolean apply(View root) {
        try {
            Context context = root.getContext();
            View scroll = byName(root, "root_scroll_view");
            View area = byName(root, "video_info_appbar");
            if (scroll == null || area == null) return false;
            if (isFlat(scroll)) {
                if (area.getVisibility() != View.GONE) area.setVisibility(View.GONE);
                isolateTouch(scroll, area);
                return true;
            }
            ViewGroup.LayoutParams params = scroll.getLayoutParams();
            Field behavior = behaviorField(params);
            if (behavior == null) {
                once(context, "DetailsFrame: scroll behaviour not found, the page keeps the app's top area");
                return false;
            }
            DisplayMetrics metrics = context.getResources().getDisplayMetrics();
            int inset = (int) (metrics.heightPixels * DetailsHero.HERO_FRACTION)
                    - Math.round(OVERLAP_DP * metrics.density);
            if (inset < 0) inset = 0;

            // Call the resolved CoordinatorLayout setter, not a raw field write: it runs
            // onDetachedFromLayoutParams and prevents the default behavior from being reattached.
            detachBehavior(params);
            scroll.setNestedScrollingEnabled(false);
            scroll.setPadding(scroll.getPaddingLeft(), inset, scroll.getPaddingRight(), scroll.getPaddingBottom());
            if (scroll instanceof ViewGroup) ((ViewGroup) scroll).setClipToPadding(false);
            area.setVisibility(View.GONE);
            scroll.requestLayout();
            FLAT.put(scroll, Boolean.TRUE);
            isolateTouch(scroll, area);
            once(context, "DetailsFrame: the top area is out of the way, the content scrolls over the whole page");
            return true;
        } catch (Throwable t) {
            DebugLog.log(root.getContext(), "DetailsFrame apply: " + t);
            return false;
        }
    }

    /** Remove invisible header touch interception and the old scroll's edge stretch, only here. */
    private static void isolateTouch(View scroll, View area) {
        try {
            // Native NSV uses platform EdgeEffect.onPull/onAbsorb and doesn't handle
            // Android's newer stretch APIs. NEVER leaves scroll range/fling/taps intact.
            if (scroll.getOverScrollMode() != View.OVER_SCROLL_NEVER) {
                scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
                // h() in Cinemana 5.3.3 clears both EdgeEffect fields in NEVER mode.
                // This also removes an effect already created before the details binding.
                try {
                    Method clear = scroll.getClass().getDeclaredMethod("h");
                    clear.setAccessible(true);
                    clear.invoke(scroll);
                    scroll.invalidate();
                } catch (Throwable ignored) {}
            }
            // CoordinatorLayout.performIntercept iterates even GONE children. A GONE
            // AppBarLayout's HeaderBehavior otherwise still owns its old touch bounds.
            detachBehavior(area.getLayoutParams());
            if (!loggedTouch) {
                loggedTouch = true;
                DebugLog.log(scroll.getContext(), "Details39: hidden header behavior and edge stretch disabled");
            }
        } catch (Throwable error) {
            DebugLog.log(scroll.getContext(), "Details39: isolation " + error.getClass().getSimpleName());
        }
    }

    private static void detachBehavior(ViewGroup.LayoutParams params) throws Exception {
        if (params == null) return;
        // Exact fields and native setter verified against the supported APK:
        // CoordinatorLayout$f.a = Behavior, b = behaviorResolved, b(Behavior) = setBehavior.
        Class<?> type = params.getClass();
        Class<?> lp = Class.forName("androidx.coordinatorlayout.widget.CoordinatorLayout$f",
                false, type.getClassLoader());
        if (!lp.isInstance(params)) throw new IllegalStateException("not coordinator params");
        Class<?> behavior = Class.forName("androidx.coordinatorlayout.widget.CoordinatorLayout$c",
                false, type.getClassLoader());
        Field value = lp.getDeclaredField("a");
        Field resolved = lp.getDeclaredField("b");
        value.setAccessible(true);
        resolved.setAccessible(true);
        if (value.get(params) != null) {
            Method setter = lp.getMethod("b", behavior);
            setter.setAccessible(true);
            setter.invoke(params, new Object[]{null});
        }
        // Setter is a no-op when already null, so explicitly mark it resolved too.
        if (!resolved.getBoolean(params)) resolved.setBoolean(params, true);
    }

    /** The field of the layout params that holds the scroll view's behaviour (found by what it holds, names are scrambled). */
    private static Field behaviorField(ViewGroup.LayoutParams params) {
        if (params == null) return null;
        for (Class<?> c = params.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                try {
                    if (f.getType().isPrimitive()) continue;
                    f.setAccessible(true);
                    Object value = f.get(params);
                    if (value != null && value.getClass().getName().endsWith("ScrollingViewBehavior")) return f;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static View byName(View root, String name) {
        Context context = root.getContext();
        int id = context.getResources().getIdentifier(name, "id", context.getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static void once(Context context, String message) {
        if (logged) return;
        logged = true;
        DebugLog.log(context, message);
    }
}
