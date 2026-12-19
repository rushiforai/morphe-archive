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
                content.addView(button, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START));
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

    /** Re-position/visibility pass; cheap when throttled, silent on any failure. */
    private static void sync(Activity activity) {
        try {
            if (!wired || button == null || contentRoot == null) return;
            long now = android.os.SystemClock.uptimeMillis();
            if (now - lastScan < SCAN_INTERVAL_MS) return;
            lastScan = now;

            int[] contentOrigin = new int[2];
            contentRoot.getLocationOnScreen(contentOrigin);

            ScanResult scan = scan(contentRoot);
            View markerView = scan.marker;

            // On the profile page the upsell card is hijacked in place: Runna
            // renders the card itself, so it keeps the app's own look and opens
            // the Morphe settings instead. The standalone button is only the
            // fallback for when the card is not on the page.
            if (markerView != null && scan.card != null
                    && RunnaReferCardHijack.apply(scan.card, activity)) {
                if (button.getVisibility() != View.GONE) {
                    button.setVisibility(View.GONE);
                }
                return;
            }

            if (markerView == null) {
                if (button.getVisibility() != View.GONE) {
                    android.util.Log.i("MorpheRunna", "entry hidden (marker gone)");
                }
                button.setVisibility(View.GONE);
                // One-shot diagnostic of what the scan actually sees on this screen.
                if (!dumpedOnce) {
                    dumpedOnce = true;
                    StringBuilder sb = new StringBuilder();
                    dumpTexts(contentRoot, sb, 0);
                    android.util.Log.i("MorpheRunna", "entry marker absent; visible texts: " + sb);
                }
                return;
            }
            if (button.getVisibility() != View.VISIBLE) {
                android.util.Log.i("MorpheRunna", "entry marker found at "
                    + markerView.getWidth() + "x" + markerView.getHeight());
            }
            dumpedOnce = false;

            // The marker text sits inside the white "EDIT PROFILE" pill. Use the
            // pill's own bounds when its container is pill-shaped, so the entry
            // never lands under the button.
            int[] anchor = new int[2];
            int anchorWidth = markerView.getWidth();
            int anchorHeight = markerView.getHeight();
            markerView.getLocationOnScreen(anchor);
            View container = markerView.getParent() instanceof View ? (View) markerView.getParent() : null;
            if (container != null && container.getWidth() > 0
                    && container.getWidth() <= markerView.getWidth() + dp(activity, 140)) {
                container.getLocationOnScreen(anchor);
                anchorWidth = container.getWidth();
                anchorHeight = container.getHeight();
            }

            // Right of the EDIT PROFILE pill, on the same row.
            int left = anchor[0] + anchorWidth - contentOrigin[0] + dp(activity, 8);
            int top = anchor[1] - contentOrigin[1]
                    + Math.max(0, (anchorHeight - dp(activity, 22)) / 2);

            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) button.getLayoutParams();
            params.leftMargin = left;
            params.topMargin = top;
            params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            params.height = Math.max(dp(activity, 24), Math.min(dp(activity, 40), anchorHeight));
            button.setLayoutParams(params);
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
        FrameLayout row = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        // Runna's own card colour, so the entry reads as part of the page.
        bg.setColor(Color.rgb(37, 43, 52));
        bg.setCornerRadius(dp(activity, 18));
        row.setBackground(bg);
        row.setClickable(true);
        row.setFocusable(true);
        row.setPadding(dp(activity, 14), 0, dp(activity, 14), 0);
        row.setOnClickListener(v -> {
            try {
                activity.startActivity(new android.content.Intent(activity, RunnaSettingsActivity.class));
            } catch (Throwable ignored) {
            }
        });

        TextView label = new TextView(activity);
        label.setText("Morphe patches");
        // Runna's accent colour ("neptune").
        label.setTextColor(Color.rgb(53, 204, 182));
        label.setTextSize(12);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setGravity(Gravity.CENTER);
        row.addView(label, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT,
            Gravity.CENTER));

        return row;
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
