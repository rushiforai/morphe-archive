package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;

import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * iOS 26 style tab-bar behaviour: while the user swipes the feed, the pill
 * follows the scroll downward proportionally; when the scroll stops (finger
 * lifted / momentum dies) it springs back to its resting position.
 *
 * Scroll deltas come from polling RecyclerView offsets in {@link #poll()}
 * (RecyclerViews don't report scrollY) and from OnScrollChangeListener for
 * plain scrollable views.
 */
final class ScrollHideNav {
    private static final float FOLLOW = 0.45f;
    private static final long SPRING_DELAY_MS = 130;

    private final View[] targets;
    private final WeakHashMap<View, Boolean> hooked = new WeakHashMap<>();
    private final WeakHashMap<View, Boolean> recyclerViews = new WeakHashMap<>();
    private final WeakHashMap<View, Method> offsetMethods = new WeakHashMap<>();
    private final WeakHashMap<View, Integer> lastOffsets = new WeakHashMap<>();

    private float translation;
    private long lastScrollUptime;
    private boolean springing;
    /** Finger lifted: spring home and ignore momentum scrolls until the next touch down. */
    private boolean released = true;
    /** Paused on full-screen pager tabs like Reels where the bar stays anchored. */
    private boolean paused;

    ScrollHideNav(View... targets) {
        this.targets = targets;
    }

    void attach(View root) {
        scan(root);
    }

    void setPaused(boolean paused) {
        if (this.paused == paused) return;
        this.paused = paused;
        if (paused) {
            released = true;
            springing = false;
            translation = 0f;
            for (View t : targets) {
                if (t == null) continue;
                t.animate().cancel();
                if (t.getTranslationY() != 0f) t.setTranslationY(0f);
            }
        } else {
            // Re-baseline offsets on resume so a tab switch doesn't look like a huge scroll delta.
            lastOffsets.clear();
        }
    }

    /** True while this helper itself is sliding or springing the bar (not Instagram hiding it). */
    boolean isSliding() {
        return translation > 0f || springing;
    }

    void scan(View v) {
        if (v == null || hooked.put(v, Boolean.TRUE) != null) return;

        if (isRecyclerView(v) && !isViewPagerChild(v)) {
            Method m = findOffsetMethod(v.getClass());
            if (m != null) {
                recyclerViews.put(v, Boolean.TRUE);
                offsetMethods.put(v, m);
                lastOffsets.put(v, safeOffset(m, v));
            }
        }

        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) scan(g.getChildAt(i));
        }
    }

    /** Called every pre-draw from LiquidGlassController. */
    void poll() {
        if (paused) return;
        int bestDy = 0;
        for (java.util.Map.Entry<View, Boolean> e : recyclerViews.entrySet()) {
            View rv = e.getKey();
            Method m = offsetMethods.get(rv);
            // Only poll what's on screen: Instagram keeps many detached/hidden recyclers around.
            if (m == null || !rv.isAttachedToWindow() || !rv.isShown()) continue;
            int now = safeOffset(m, rv);
            Integer prev = lastOffsets.put(rv, now);
            if (prev == null) continue;
            int dy = now - prev;
            if (Math.abs(dy) > Math.abs(bestDy)) bestDy = dy;
        }
        if (bestDy != 0) {
            onScrollDy(bestDy);
        } else if (translation > 0f && !springing
                && SystemClock.uptimeMillis() - lastScrollUptime > SPRING_DELAY_MS) {
            springBack();
        }
    }

    private void onScrollDy(int dy) {
        if (paused || dy == 0) return;
        if (released) {
            // Finger is off: momentum must not drag the bar back down while it springs home
            // (iOS springs back on release, momentum unseen). Next touch down re-arms follow.
            lastScrollUptime = SystemClock.uptimeMillis();
            return;
        }
        if (springing) {
            // resume from wherever the spring had got to
            View first = firstTarget();
            if (first != null) translation = first.getTranslationY();
            for (View t : targets) if (t != null) t.animate().cancel();
            springing = false;
        }
        float max = maxTranslate();
        translation = Math.max(0f, Math.min(max, translation + dy * FOLLOW));
        for (View t : targets) if (t != null) t.setTranslationY(translation);
        lastScrollUptime = SystemClock.uptimeMillis();
    }

    private void springBack() {
        if (firstTarget() == null) { translation = 0f; return; }
        if (translation == 0f && !springing) return;
        springing = true;
        for (View t : targets) {
            if (t == null) continue;
            t.animate().translationY(0f)
                    .setDuration(300)
                    .setInterpolator(new OvershootInterpolator(1f))
                    .setListener(new AnimatorListenerAdapter() {
                        @Override public void onAnimationEnd(Animator a) {
                            translation = 0f;
                            springing = false;
                        }
                        @Override public void onAnimationCancel(Animator a) {
                            springing = false;
                        }
                    })
                    .start();
        }
    }

    /** Finger lifted off the content: spring home now, ignore momentum until next touch. */
    void show() {
        released = true;
        springBack();
    }

    void onFingerDown() {
        released = false;
    }

    private View firstTarget() {
        for (View t : targets) if (t != null) return t;
        return null;
    }

    private float maxTranslate() {
        View first = firstTarget();
        if (first == null || first.getHeight() <= 0) return dp(first, 64);
        return first.getHeight() + dp(first, 16);
    }

    private static boolean isViewPagerChild(View v) {
        android.view.ViewParent parent = v.getParent();
        if (parent == null) return false;
        for (Class<?> c = parent.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            if ("androidx.viewpager2.widget.ViewPager2".equals(c.getName())) return true;
        }
        return false;
    }

    private static boolean isRecyclerView(View v) {
        for (Class<?> c = v.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            String n = c.getName();
            if ("androidx.recyclerview.widget.RecyclerView".equals(n)
                    || "android.support.v7.widget.RecyclerView".equals(n)) return true;
        }
        return false;
    }

    private static Method findOffsetMethod(Class<?> c) {
        try {
            Method m = c.getMethod("computeVerticalScrollOffset");
            m.setAccessible(true);
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int safeOffset(Method m, View rv) {
        try {
            Object v = m.invoke(rv);
            return (v instanceof Integer) ? (Integer) v : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static int dp(View v, int dp) {
        if (v == null) return dp * 2;
        return Math.round(dp * v.getResources().getDisplayMetrics().density);
    }
}
