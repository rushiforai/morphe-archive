/*
 * Rambler Bangla - TalkBack accessibility focus & pane-title fix for Gboard's features menu.
 *
 * Ported and adapted from PixelBoard (Akshay Kadam, @Akshayykadam)
 * Repository: https://github.com/Akshayykadam/PixelBoard
 * Licensed under the GNU General Public License v3.0 (GPL-3.0).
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

/**
 * Restores TalkBack pane announcement and initial accessibility focus when Gboard's
 * {@code AccessPointsPanel*} features menu opens.
 *
 * <p>Strictly compatible with {@code minSdk = 26}: API 28 ({@link Build.VERSION_CODES#P})
 * accessibility pane-title calls are explicitly guarded by {@code Build.VERSION.SDK_INT}.</p>
 */
public final class GboardFeaturesMenuAccessibilityRuntime {

    private static final long DEBOUNCE_MILLIS = 150L;
    private static final String FALLBACK_PANE_TITLE = "Features menu";

    static volatile boolean forceAccessibilityEnabledForTesting = false;
    static volatile long lastVisibilityEventTime = 0L;

    private GboardFeaturesMenuAccessibilityRuntime() {
    }

    /**
     * Hook invoked at the end of {@code AccessPointsPanel*.onFinishInflate()}.
     */
    public static void onAccessPointsPanelInflated(View panel) {
        if (!RamblerDynamicConfig.FEATURE_ACCESSIBILITY_MENU_FIX || panel == null) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                panel.setAccessibilityPaneTitle(resolvePaneTitle(panel));
            }
            panel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Hook invoked from {@code AccessPointsPanel*.onVisibilityChanged(View, int)}.
     */
    public static void onAccessPointsPanelVisibilityChanged(final View panel, int visibility) {
        if (!RamblerDynamicConfig.FEATURE_ACCESSIBILITY_MENU_FIX) {
            return;
        }
        if (panel == null || visibility != View.VISIBLE || !isVisible(panel)) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                if (panel.getAccessibilityPaneTitle() == null) {
                    panel.setAccessibilityPaneTitle(resolvePaneTitle(panel));
                }
            }
            panel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);

            Context context = panel.getContext();
            if (context == null) {
                return;
            }
            AccessibilityManager am =
                    (AccessibilityManager) context.getSystemService(Context.ACCESSIBILITY_SERVICE);
            if (am == null || (!am.isEnabled() && !forceAccessibilityEnabledForTesting)) {
                return;
            }

            long now = System.currentTimeMillis();
            if (now - lastVisibilityEventTime < DEBOUNCE_MILLIS) {
                return;
            }
            lastVisibilityEventTime = now;

            panel.sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED);

            panel.post(new Runnable() {
                int attempts = 0;

                @Override
                public void run() {
                    try {
                        if (!isVisible(panel)) {
                            return;
                        }
                        View target = findFirstAccessibleAction(panel);
                        if (target != null) {
                            target.performAccessibilityAction(
                                    AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                        } else if (attempts < 3) {
                            attempts++;
                            panel.postDelayed(this, 50L);
                        } else {
                            panel.performAccessibilityAction(
                                    AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }

    public static View findFirstAccessibleAction(View root) {
        if (root == null || root.getVisibility() != View.VISIBLE) {
            return null;
        }
        int importance = root.getImportantForAccessibility();
        if (importance == View.IMPORTANT_FOR_ACCESSIBILITY_NO
                || importance == View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS) {
            return null;
        }
        if (isAccessibleAction(root)) {
            return root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = vg.getChildAt(i);
                View match = findFirstAccessibleAction(child);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    public static boolean isAccessibleAction(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) {
            return false;
        }
        int importance = view.getImportantForAccessibility();
        if (importance == View.IMPORTANT_FOR_ACCESSIBILITY_NO
                || importance == View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS) {
            return false;
        }
        String className = view.getClass().getName();
        if (className.contains("AccessPointsPanel")
                || className.contains("ViewPager")
                || className.equals("android.widget.FrameLayout")
                || className.equals("android.widget.LinearLayout")
                || className.equals("androidx.constraintlayout.widget.ConstraintLayout")) {
            return false;
        }
        if (className.contains("SoftKeyView") || className.contains("Button")) {
            return true;
        }
        if (view.isClickable() || view.isFocusable()) {
            CharSequence desc = view.getContentDescription();
            if (desc != null && desc.length() > 0) {
                return true;
            }
            if (view instanceof TextView) {
                CharSequence text = ((TextView) view).getText();
                if (text != null && text.length() > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public static CharSequence resolvePaneTitle(View view) {
        if (view != null) {
            try {
                CharSequence existingDesc = view.getContentDescription();
                if (existingDesc != null && existingDesc.length() > 0) {
                    return existingDesc;
                }
            } catch (Throwable ignored) {
            }
        }
        return FALLBACK_PANE_TITLE;
    }

    static void resetForTesting() {
        forceAccessibilityEnabledForTesting = false;
        lastVisibilityEventTime = 0L;
    }

    static boolean isVisible(View view) {
        if (view == null) {
            return false;
        }
        if (view.getVisibility() != View.VISIBLE) {
            return false;
        }
        return view.getParent() == null || view.isShown();
    }
}
