package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Lightweight iOS-style swipe depth for Reels' vertical pager: while actively swiping between
 * Reels, off-center pages apply a pure GPU matrix scale (zero offscreen alpha saveLayer
 * allocation) and snap back to 1.0 when settled. Pager lookup is throttled and paused during
 * tab switches so switching tabs stays 120 FPS with zero frame drops.
 */
final class PageFx {
    private static final float SHRINK = 0.035f;
    private static final long SCAN_INTERVAL_MS = 1000L;
    private static final long SWITCH_PAUSE_MS = 400L;

    private WeakReference<ViewGroup> activeReelsPager;
    private final WeakHashMap<View, Boolean> styledPages = new WeakHashMap<>();
    private long lastScanAt;
    private long pausedUntil;

    void onTabSwitch() {
        pausedUntil = SystemClock.uptimeMillis() + SWITCH_PAUSE_MS;
        resetStyledPages();
    }

    void onFrame(View root, boolean active) {
        if (!active) {
            resetStyledPages();
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (now < pausedUntil) return;

        ViewGroup pager = activeReelsPager != null ? activeReelsPager.get() : null;
        if (pager == null || !pager.isAttachedToWindow() || !pager.isShown()
                || pager.getHeight() <= 0 || pager.getChildCount() == 0) {
            if (now - lastScanAt < SCAN_INTERVAL_MS) return;
            lastScanAt = now;
            pager = findVerticalReelsPager(root);
            activeReelsPager = pager != null ? new WeakReference<>(pager) : null;
            if (pager == null) {
                resetStyledPages();
                return;
            }
        }
        int h = pager.getHeight();
        if (h <= 0) return;
        for (int i = 0, n = pager.getChildCount(); i < n; i++) {
            View page = pager.getChildAt(i);
            if (page == null || page.getVisibility() != View.VISIBLE) continue;
            if (page.getHeight() < h * 0.7f) continue;
            float offset = page.getTop() + page.getTranslationY();
            float pos = Math.min(1f, Math.abs(offset) / (float) h);
            if (pos < 0.002f || pos >= 0.998f) {
                resetPage(page);
            } else {
                float eased = pos * pos * (3f - 2f * pos);
                float s = 1f - SHRINK * eased;
                page.setScaleX(s);
                page.setScaleY(s);
                styledPages.put(page, Boolean.TRUE);
            }
        }
    }

    private void resetStyledPages() {
        if (styledPages.isEmpty()) return;
        for (View page : new java.util.ArrayList<>(styledPages.keySet())) {
            if (page != null) resetPage(page);
        }
        styledPages.clear();
    }

    private static void resetPage(View page) {
        if (page.getScaleX() != 1f) page.setScaleX(1f);
        if (page.getScaleY() != 1f) page.setScaleY(1f);
    }

    private static ViewGroup findVerticalReelsPager(View root) {
        if (root == null) return null;
        int rootH = root.getHeight();
        int rootW = root.getWidth();
        if (rootH <= 0) return null;
        java.util.ArrayDeque<View> q = new java.util.ArrayDeque<>();
        q.add(root);
        int visited = 0;
        int[] loc = new int[2];
        while (!q.isEmpty() && visited++ < 800) {
            View v = q.poll();
            if (v == null || v.getVisibility() != View.VISIBLE || !v.isShown()) continue;
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                if (g.getHeight() >= rootH * 0.7f && g.getChildCount() >= 1 && isPagerLike(g)) {
                    if (rootW > 0) {
                        g.getLocationInWindow(loc);
                        if (loc[0] + g.getWidth() <= 0 || loc[0] >= rootW) continue;
                    }
                    View first = g.getChildAt(0);
                    if (first != null && first.getHeight() >= g.getHeight() * 0.7f
                            && (g.canScrollVertically(1) || g.canScrollVertically(-1))) {
                        return g;
                    }
                }
                for (int i = 0, n = g.getChildCount(); i < n; i++) q.add(g.getChildAt(i));
            }
        }
        return null;
    }

    private static boolean isPagerLike(ViewGroup g) {
        for (Class<?> c = g.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            String n = c.getName();
            if (n.contains("RecyclerView") || n.contains("ViewPager")) return true;
        }
        return false;
    }
}
