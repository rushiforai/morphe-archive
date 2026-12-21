package app.template.extension.runna;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.template.extension.shared.settings.MorpheFab;
import app.template.extension.shared.settings.MorpheShortcut;

/**
 * The "Morphe patches" button on Runna's own profile page, next to the
 * "EDIT PROFILE" button in the upper part of the page.
 *
 * Runna's screens are JavaScript, so the button cannot be a real list item.
 * Instead a native button is placed in the activity's content view (outside
 * React Native's managed hierarchy, so reconciliation can never remove it),
 * positioned from the stable "EDIT PROFILE" text marker: same row, to its left.
 * The button is visible only while that marker is on screen (i.e. on the
 * profile page) and re-positions on every layout pass so it follows scrolling.
 *
 * Hooks never throw: any failure leaves the app exactly as stock.
 */
public final class RunnaProfileEntry {
    // The profile page's stable text marker (verified in the a11y tree).
    private static final String MARKER = "EDIT PROFILE";
    private static final long SCAN_INTERVAL_MS = 250;

    private static boolean wired = false;
    private static boolean dumpedOnce = false;
    private static FrameLayout button;
    private static ViewGroup contentRoot;
    private static long lastScan;
    private static long lastShortcutCheck;
    private static Runnable ticker;

    /** Collects a short list of visible texts for the one-shot diagnostic log. */
    private static void dumpTexts(ViewGroup root, StringBuilder sb, int depth) {
        if (depth > 256 || sb.length() > 700) return;
        for (int i = 0; i < root.getChildCount() && sb.length() < 700; i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                CharSequence t = ((TextView) child).getText();
                if (t != null && t.length() > 1) sb.append('[').append(t).append("] ");
            } else if (child instanceof ViewGroup) {
                dumpTexts((ViewGroup) child, sb, depth + 1);
            }
        }
    }

    /**
     * Reconciles the button with the CURRENT content view. React Native's
     * bridgeless runtime re-sets the activity's content view (rebuilding
     * ContentFrameLayout) on host events, which silently discards any view we
     * added — so every tick re-wires the button into the fresh content view if
     * it vanished, then re-positions it.
     */
    private static void reconcile(final Activity activity) {
        try {
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            if (content != contentRoot || button == null || button.getParent() == null) {
                if (button != null && button.getParent() instanceof ViewGroup) {
                    ((ViewGroup) button.getParent()).removeView(button);
                }
                contentRoot = content;
                if (button == null) button = buildButton(activity);
                content.addView(button, MorpheFab.fabParams(activity));
                button.setVisibility(View.GONE);
                content.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        sync(activity);
                    }
                });
            }
            sync(activity);
        } catch (Throwable failure) {
            android.util.Log.w("MorpheRunna", "entry reconcile failed", failure);
        }
    }

    private RunnaProfileEntry() {
    }

    public static void attach(final Activity activity) {
        try {
            android.util.Log.i("MorpheRunna", "entry attach called");
            if (!wired) {
                wired = true;
                // Self-healing tick: survives content-view replacement (the layout
                // listener does not). Holds the activity weakly and stops itself
                // once the activity is destroyed.
                final java.lang.ref.WeakReference<Activity> ref = new java.lang.ref.WeakReference<>(activity);
                ticker = new Runnable() {
                    @Override
                    public void run() {
                        Activity a = ref.get();
                        if (a == null || a.isDestroyed() || a.isFinishing()) {
                            ticker = null;
                            return;
                        }
                        reconcile(a);
                        long now = android.os.SystemClock.uptimeMillis();
                        if (now - lastShortcutCheck >= 1500) {
                            lastShortcutCheck = now;
                            // Runna's quick-action module clears all dynamic shortcuts on
                            // startup/navigation; keep "Morphe settings" present without
                            // touching the app's own entries (ensure is idempotent/add-only).
                            MorpheShortcut.ensure(a, RunnaSettingsActivity.class);
                        }
                        a.getWindow().getDecorView().postDelayed(this, 300);
                    }
                };
                activity.getWindow().getDecorView().post(ticker);
            }
            reconcile(activity);
        } catch (Throwable failure) {
            android.util.Log.w("MorpheRunna", "entry attach failed", failure);
        }
    }

    /** Show the bottom-right Morphe "M" FAB only while the profile marker is on screen. */
    private static void sync(Activity activity) {
        try {
            if (!wired || button == null || contentRoot == null) return;
            long now = android.os.SystemClock.uptimeMillis();
            if (now - lastScan < SCAN_INTERVAL_MS) return;
            lastScan = now;

            View markerView = findTextView(contentRoot, MARKER, 0);
            if (markerView == null) {
                if (button.getVisibility() != View.GONE) {
                    android.util.Log.i("MorpheRunna", "entry hidden (marker gone)");
                }
                button.setVisibility(View.GONE);
                if (!dumpedOnce) {
                    dumpedOnce = true;
                    StringBuilder sb = new StringBuilder();
                    dumpTexts(contentRoot, sb, 0);
                    android.util.Log.i("MorpheRunna", "entry marker absent; visible texts: " + sb);
                }
                return;
            }
            dumpedOnce = false;
            button.setVisibility(View.VISIBLE);
        } catch (Throwable ignored) {
        }
    }

    /** What one pass over the page found. */
    private static final class ScanResult {
        /** The profile page's "EDIT PROFILE" marker; null on other screens. */
        View marker;
        /** The "Refer a friend" upsell card; null when the page has none. */
        ViewGroup card;
        /** The card's title text view, used when the card carries no label. */
        View title;
    }

    /**
     * One walk over the current page: the profile marker and the upsell card.
     *
     * <p>React Native nests one native view per JS node and profile screens
     * exceed 100 levels, so the walk is depth bounded and skips invisible
     * subtrees. The caller throttles it.
     */
    private static ScanResult scan(ViewGroup root) {
        ScanResult result = new ScanResult();
        scan(root, result, 0);
        if (result.card == null && result.title != null) {
            // No accessibility label on the card: fall back to the title text
            // and the pressable that wraps it.
            result.card = RunnaReferCardHijack.clickableAncestor(result.title);
        }
        return result;
    }

    private static void scan(ViewGroup root, ScanResult result, int depth) {
        if (depth > 256) return;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child == button) continue;
            if (child.getVisibility() != View.VISIBLE) continue;
            if (result.marker == null && child instanceof TextView
                    && MARKER.equals(((TextView) child).getText().toString())) {
                result.marker = child;
            }
            if (result.title == null && child instanceof TextView
                    && RunnaReferCardLogic.isTitle(((TextView) child).getText())) {
                result.title = child;
            }
            if (result.card == null && child instanceof ViewGroup
                    && RunnaReferCardLogic.isTargetCard(child.getContentDescription())) {
                result.card = (ViewGroup) child;
            }
            if (child instanceof ViewGroup) {
                scan((ViewGroup) child, result, depth + 1);
            }
        }
    }

    /** First visible TextView carrying the exact text, or null. */
    private static View findTextView(ViewGroup root, String text, int depth) {
        // React Native nests one native view per JS node; profile screens exceed
        // 100 levels. Skip invisible subtrees to keep the throttled walk cheap.
        if (depth > 256 || root.getVisibility() != View.VISIBLE) return null;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                if (text.equals(((TextView) child).getText().toString())) return child;
            } else if (child instanceof ViewGroup) {
                View found = findTextView((ViewGroup) child, text, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * Screen-space [left, top, right, bottom] of the first TextView carrying the
     * exact text, or null. The RN hierarchy nests deeply (each JS view is a native
     * view), so the depth bound is generous; the walk is throttled by the caller.
     */
    private static int[] findTextBounds(ViewGroup root, String text, int depth) {
        // React Native nests one native view per JS node; profile screens exceed
        // 100 levels. Skip invisible subtrees to keep the throttled walk cheap.
        if (depth > 256 || root.getVisibility() != View.VISIBLE) return null;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                if (text.equals(((TextView) child).getText().toString())) {
                    int[] out = new int[2];
                    child.getLocationOnScreen(out);
                    return new int[] { out[0], out[1], out[0] + child.getWidth(), out[1] + child.getHeight() };
                }
            } else if (child instanceof ViewGroup) {
                int[] found = findTextBounds((ViewGroup) child, text, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static FrameLayout buildButton(final Activity activity) {
        // Runna's accent colour ("neptune") on the shared Morphe "M" FAB.
        return MorpheFab.create(activity, Color.rgb(53, 204, 182),
                RunnaSettingsActivity.class.getName());
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
