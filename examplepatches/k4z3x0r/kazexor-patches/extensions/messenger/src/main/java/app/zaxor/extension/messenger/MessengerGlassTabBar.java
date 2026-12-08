package app.zaxor.extension.messenger;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Lightweight, self-healing Liquid Glass floating bottom tab bar styling for Messenger MainActivity.
 *
 * <p>Uses event-driven layout throttling (never hot-looping every frame), preserves original host
 * view state in a WeakHashMap (never clobbering view tags), re-themes cleanly on Dark/Light mode
 * transitions, and restores stock drawables/geometry automatically when toggled OFF or paused.
 */
public final class MessengerGlassTabBar {
    private static final Map<View, SavedBarState> SAVED_STATE = Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile long lastApplyMs;

    private static final class SavedBarState {
        final Drawable background;
        final boolean clipToOutline;
        final float elevation;
        final float translationY;
        final float scaleX;
        boolean darkApplied;

        SavedBarState(Drawable background, boolean clipToOutline, float elevation, float translationY, float scaleX, boolean darkApplied) {
            this.background = background;
            this.clipToOutline = clipToOutline;
            this.elevation = elevation;
            this.translationY = translationY;
            this.scaleX = scaleX;
            this.darkApplied = darkApplied;
        }
    }

    private MessengerGlassTabBar() {}

    public static void attachToMainActivity(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!activity.getClass().getName().endsWith(".MainActivity")) return;
        if (!MessengerSettings.isApplied(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR)) return;
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) return;

        decor.post(() -> applyOrRestore(ref.get()));
        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnGlobalLayoutListener(() -> {
                long now = System.currentTimeMillis();
                if (now - lastApplyMs < 400L) return;
                lastApplyMs = now;
                applyOrRestore(ref.get());
            });
        }
    }

    public static void applyOrRestore(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!activity.getClass().getName().endsWith(".MainActivity")) return;
        if (!MessengerSettings.isApplied(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR)) return;
        try {
            View root = activity.findViewById(android.R.id.content);
            if (!(root instanceof ViewGroup)) return;
            boolean imeLikelyOpen = isImeVisible(activity, root);
            View tabBar = imeLikelyOpen ? null : findBottomTabBar((ViewGroup) root, root.getHeight());
            if (tabBar == null) {
                restoreDetachedOrHiddenBars(null);
                return;
            }

            boolean enabled = MessengerSettings.isActive(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR);
            if (!enabled) {
                restoreDetachedOrHiddenBars(null);
                return;
            }
            restoreDetachedOrHiddenBars(tabBar);

            boolean dark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            SavedBarState existing = SAVED_STATE.get(tabBar);
            if (existing != null && existing.darkApplied == dark) return;

            if (existing == null) {
                SAVED_STATE.put(tabBar, new SavedBarState(
                        tabBar.getBackground(),
                        tabBar.getClipToOutline(),
                        tabBar.getElevation(),
                        tabBar.getTranslationY(),
                        tabBar.getScaleX(),
                        dark
                ));
            } else {
                existing.darkApplied = dark;
            }

            float density = activity.getResources().getDisplayMetrics().density;
            GradientDrawable capsule = new GradientDrawable();
            capsule.setShape(GradientDrawable.RECTANGLE);
            capsule.setCornerRadius(28f * density);
            capsule.setColor(dark ? 0xCC181B22 : 0xDDF4F6FB);
            capsule.setStroke(Math.max(1, (int) (1f * density)), dark ? 0x44FFFFFF : 0x33000000);

            tabBar.setBackground(capsule);
            tabBar.setClipToOutline(true);
            tabBar.setElevation(10f * density);
            tabBar.setScaleX(0.94f);
            tabBar.setTranslationY(-6f * density);
            if (Build.VERSION.SDK_INT >= 28) {
                tabBar.setOutlineSpotShadowColor(dark ? 0x88000000 : 0x44000000);
            }
        } catch (Throwable t) {
            MessengerLogger.w("LiquidGlassTabBar safe fallback: " + t.getMessage());
        }
    }

    private static void restoreDetachedOrHiddenBars(View keepBar) {
        synchronized (SAVED_STATE) {
            java.util.Iterator<Map.Entry<View, SavedBarState>> it = SAVED_STATE.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, SavedBarState> entry = it.next();
                View bar = entry.getKey();
                SavedBarState prev = entry.getValue();
                if (bar == null || bar == keepBar) continue;
                it.remove();
                if (prev != null) {
                    bar.setBackground(prev.background);
                    bar.setClipToOutline(prev.clipToOutline);
                    bar.setElevation(prev.elevation);
                    bar.setTranslationY(prev.translationY);
                    bar.setScaleX(prev.scaleX);
                }
            }
        }
    }

    private static boolean isImeVisible(Activity activity, View root) {
        if (Build.VERSION.SDK_INT >= 30) {
            return Api30Ime.isVisible(root);
        }
        if (activity.isInMultiWindowMode()) {
            return false;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        int windowHeight = decor != null && decor.getHeight() > 0
                ? decor.getHeight()
                : activity.getResources().getDisplayMetrics().heightPixels;
        return windowHeight > 0 && root.getHeight() > 0 && root.getHeight() < (int) (windowHeight * 0.72f);
    }

    private static final class Api30Ime {
        static boolean isVisible(View root) {
            try {
                WindowInsets insets = root.getRootWindowInsets();
                return insets != null && insets.isVisible(WindowInsets.Type.ime());
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    private static View findBottomTabBar(ViewGroup parent, int rootHeight) {
        if (rootHeight <= 0) return null;
        int minH = (int) (40 * parent.getResources().getDisplayMetrics().density);
        int maxH = (int) (96 * parent.getResources().getDisplayMetrics().density);
        int count = parent.getChildCount();
        for (int i = count - 1; i >= 0; i--) {
            View child = parent.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (child instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) child;
                int h = vg.getHeight();
                int w = vg.getWidth();
                int[] loc = new int[2];
                vg.getLocationInWindow(loc);
                boolean nearBottom = (loc[1] + h) >= (rootHeight - maxH) && loc[1] > (rootHeight / 2);
                if (nearBottom && h >= minH && h <= maxH && w >= (parent.getWidth() * 3 / 4)
                        && vg.getChildCount() >= 2 && vg.getChildCount() <= 6) {
                    return vg;
                }
                View nested = findBottomTabBar(vg, rootHeight);
                if (nested != null) return nested;
            }
        }
        return null;
    }
}
