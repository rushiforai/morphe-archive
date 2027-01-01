/*
 * TalkBack accessibility focus & pane-title fix for Gboard's features menu.
 * Ported and adapted from PixelBoard (Akshay Kadam, @Akshayykadam, GPL-3.0).
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;

/** Restores TalkBack pane announcement and focus for Gboard's features menu (minSdk 26+ safe). */
public final class GboardFeaturesMenuAccessibilityRuntime {
    private static final long DEBOUNCE_MILLIS = 150L;
    private static final String FALLBACK_PANE_TITLE = "Features menu";

    static volatile boolean forceAccessibilityEnabledForTesting = false;
    static volatile long lastVisibilityEventTime = 0L;

    private GboardFeaturesMenuAccessibilityRuntime() {}

    public static void onAccessPointsPanelInflated(View panel) {
        if (!RamblerDynamicConfig.FEATURE_ACCESSIBILITY_MENU_FIX || panel == null) return;
        try {
            ensurePaneAccessibility(panel, true);
        } catch (Throwable ignored) {}
    }

    public static void onAccessPointsPanelVisibilityChanged(final View panel, int visibility) {
        if (!RamblerDynamicConfig.FEATURE_ACCESSIBILITY_MENU_FIX
                || panel == null || visibility != View.VISIBLE || !isVisible(panel)) return;
        try {
            ensurePaneAccessibility(panel, false);
            Context context = panel.getContext();
            if (context == null) return;
            AccessibilityManager am =
                    (AccessibilityManager) context.getSystemService(Context.ACCESSIBILITY_SERVICE);
            if (am == null || (!am.isEnabled() && !forceAccessibilityEnabledForTesting)) return;

            long now = System.currentTimeMillis();
            if (now - lastVisibilityEventTime < DEBOUNCE_MILLIS) return;
            lastVisibilityEventTime = now;

            panel.sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED);
            panel.post(new Runnable() {
                int attempts = 0;

                @Override
                public void run() {
                    try {
                        if (!isVisible(panel)) return;
                        View target = findFirstAccessibleAction(panel);
                        if (target != null) {
                            target.performAccessibilityAction(
                                    AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                        } else if (attempts++ < 3) {
                            panel.postDelayed(this, 50L);
                        } else {
                            panel.performAccessibilityAction(
                                    AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                        }
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}
    }

    private static void ensurePaneAccessibility(View panel, boolean overwriteTitle) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                && (overwriteTitle || panel.getAccessibilityPaneTitle() == null)) {
            panel.setAccessibilityPaneTitle(resolvePaneTitle(panel));
        }
        panel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    public static View findFirstAccessibleAction(View root) {
        if (isHiddenForAccessibility(root)) return null;
        if (isAccessibleAction(root)) return root;
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0, count = vg.getChildCount(); i < count; i++) {
                View match = findFirstAccessibleAction(vg.getChildAt(i));
                if (match != null) return match;
            }
        }
        return null;
    }

    public static boolean isAccessibleAction(View view) {
        if (isHiddenForAccessibility(view)) return false;
        String cls = view.getClass().getName();
        if (cls.contains("AccessPointsPanel") || cls.contains("ViewPager")
                || cls.equals("android.widget.FrameLayout") || cls.equals("android.widget.LinearLayout")
                || cls.equals("androidx.constraintlayout.widget.ConstraintLayout")) return false;
        if (cls.contains("SoftKeyView") || cls.contains("Button")) return true;
        boolean hasText = hasText(view.getContentDescription())
                || (view instanceof TextView && hasText(((TextView) view).getText()));
        return (view.isClickable() || view.isFocusable()) && hasText;
    }

    public static CharSequence resolvePaneTitle(View view) {
        if (view != null) {
            try {
                CharSequence desc = view.getContentDescription();
                if (hasText(desc)) return desc;
            } catch (Throwable ignored) {}
        }
        return FALLBACK_PANE_TITLE;
    }

    static void resetForTesting() {
        forceAccessibilityEnabledForTesting = false;
        lastVisibilityEventTime = 0L;
    }

    static boolean isVisible(View view) {
        return view != null && view.getVisibility() == View.VISIBLE
                && (view.getParent() == null || view.isShown());
    }

    private static boolean isHiddenForAccessibility(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) return true;
        int imp = view.getImportantForAccessibility();
        return imp == View.IMPORTANT_FOR_ACCESSIBILITY_NO
                || imp == View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS;
    }

    private static boolean hasText(CharSequence cs) {
        return cs != null && cs.length() > 0;
    }
}
