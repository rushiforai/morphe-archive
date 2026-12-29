package app.template.extension.mydialog;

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

/**
 * The "Morphe settings" entry inside MyDialog's own settings screen.
 *
 * MyDialog's screens are JavaScript (React Native) and this app's RN touch
 * tree exposes no clickable/native ancestors the Runna card-hijack pattern
 * needs (verified on device: every ancestor reports isClickable=false), so the
 * entry is a native row placed ON TOP OF the app's own user card at the top of
 * the settings screen: same rect, MyDialog's card surface, "Morphe settings"
 * label with the brand-purple chevron. Tapping it opens the Morphe settings
 * screen; the underlying RN card never sees the touch. The row sits outside
 * React Native's managed hierarchy, so reconciliation can never remove it.
 *
 * The scan: a throttled tick (the RN runtime re-creates the content view on
 * host events) walks the content view for a settings-page-only marker TextView
 * ("Username" card or the Device ID footer) so the FAB never appears on the
 * main/home or menu screens.
 *
 * Hooks never throw: any failure leaves the app exactly as stock.
 */
public final class MyDialogEntry {
    // Stable settings-page-only text markers, in fallback order (18.7.3 verified
    // on device: the settings page has the Username card and NO Device-ID footer row).
    // A generic "Settings" label is deliberately NOT matched because it can also
    // appear on the main/home and menu screens.
    private static final String[] MARKERS = {
            "Username",   // app's settings screen: above the first row (top of the list)
            "Device ID",  // fixtures that still ship the footer row
    };
    /** The footer label after the FAB patch rewrites it: "ID ⚡<patch version>". */
    private static final String PATCHED_MARKER_PREFIX = "ID ⚡";
    private static final long SCAN_INTERVAL_MS = 250;

    // MyDialog's own palette (same tokens as MyDialogSettingsActivity).
    private static final int SURFACE = 0xFFF6F6F6;
    private static final int TEXT_PRIMARY = 0xFF333333;
    private static final int ACCENT = 0xFF880167;

    private static boolean wired = false;
    private static boolean dumpedOnce = false;
    private static FrameLayout row;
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
     * Reconciles the row with the CURRENT content view. React Native's
     * bridgeless runtime re-sets the activity's content view (rebuilding
     * ContentFrameLayout) on host events, which silently discards any view we
     * added — so every tick re-wires the row into the fresh content view if
     * it vanished, then re-positions it.
     */
    private static void reconcile(final Activity activity) {
        try {
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            if (content != contentRoot || row == null || row.getParent() == null) {
                if (row != null && row.getParent() instanceof ViewGroup) {
                    ((ViewGroup) row.getParent()).removeView(row);
                }
                contentRoot = content;
                if (row == null) row = buildRow(activity);
                content.addView(row, MorpheFab.fabParams(activity));
                row.setVisibility(View.GONE);
                content.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        sync(activity);
                    }
                });
            }
            sync(activity);
        } catch (Throwable failure) {
            android.util.Log.w("MorpheMyDialog", "entry reconcile failed", failure);
        }
    }

    private MyDialogEntry() {
    }

    /**
     * Whether a rendered text is a settings-page-only marker.
     *
     * Accepted markers are the settings page's "Username" card and its footer label
     * ("Device ID" or the patched "ID ⚡<patch version>"). Matching the version by
     * prefix keeps the entry working across patch releases without a fresh edit.
     * A generic "Settings" label is intentionally rejected because it can also
     * appear on main/menu screens. Label+value renders are accepted by prefix.
     */
    public static boolean isFooterMarker(final CharSequence text) {
        if (text == null) return false;
        final String s = text.toString();
        for (final String marker : MARKERS) {
            if (s.equals(marker)) return true;
        }
        // label+value render: "Device ID: 7712..." — colon-separated only,
        // so "Device ID Card" (a different row) is not mistaken for the footer.
        for (final String marker : MARKERS) {
            if (s.startsWith(marker) && s.length() > marker.length()
                    && s.charAt(marker.length()) == ':') {
                return true;
            }
        }
        // Patched footer label: "ID ⚡5.4", "ID ⚡5.4: 7712...". The patch
        // version bumps per release, so the version digits are not matched
        // literally — only their shape is.
        if (s.startsWith(PATCHED_MARKER_PREFIX)) {
            String rest = s.substring(PATCHED_MARKER_PREFIX.length()).trim();
            int colon = rest.indexOf(':');
            String version = colon >= 0 ? rest.substring(0, colon) : rest;
            return version.matches("[0-9][0-9.]*");
        }
        return false;
    }

    /** The activity the live ticker is currently watching, or null. */
    private static java.lang.ref.WeakReference<Activity> watched;

    public static void attach(final Activity activity) {
        try {
            final Activity current = watched == null ? null : watched.get();
            // Re-wire when the ticker is dead (its activity was destroyed — the
            // process survives activity recreation) or watching another activity.
            // Wiring only once per process was the bug: after any recreation
            // (rotation, relaunch under a new activity) the row was never re-added.
            if (ticker == null || row == null || current != activity) {
                wired = true;
                final java.lang.ref.WeakReference<Activity> ref = new java.lang.ref.WeakReference<>(activity);
                watched = ref;
                // Self-healing tick: survives content-view replacement (the layout
                // listener does not). Holds the activity weakly and disarms itself
                // once the activity is destroyed, so the next activity re-wires.
                ticker = new Runnable() {
                    @Override
                    public void run() {
                        Activity a = ref.get();
                        if (a == null || a.isDestroyed() || a.isFinishing()) {
                            ticker = null;
                            watched = null;
                            wired = false;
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
            android.util.Log.w("MorpheMyDialog", "entry attach failed", failure);
        }
    }

    /** Re-position/visibility pass; cheap when throttled, silent on any failure. */
    private static void sync(Activity activity) {
        try {
            if (!wired || row == null || contentRoot == null) return;
            long now = android.os.SystemClock.uptimeMillis();
            if (now - lastScan < SCAN_INTERVAL_MS) return;
            lastScan = now;

            int[] contentOrigin = new int[2];
            contentRoot.getLocationOnScreen(contentOrigin);

            View markerView = findFooterMarkerView(contentRoot);
            if (markerView == null) {
                if (row.getVisibility() != View.GONE) {
                    android.util.Log.i("MorpheMyDialog", "entry hidden (marker gone)");
                }
                row.setVisibility(View.GONE);
                // One-shot diagnostic of what the scan actually sees on this screen.
                if (!dumpedOnce) {
                    dumpedOnce = true;
                    StringBuilder sb = new StringBuilder();
                    dumpTexts(contentRoot, sb, 0);
                    android.util.Log.i("MorpheMyDialog", "entry marker absent; visible texts: " + sb);
                }
                return;
            }
            if (row.getVisibility() != View.VISIBLE) {
                android.util.Log.i("MorpheMyDialog", "entry marker found at "
                    + markerView.getWidth() + "x" + markerView.getHeight());
            }
            dumpedOnce = false;
            // The non-movable Morphe "M" FAB stays bottom-right on the settings
            // screen, using MyDialog's own accent colour.
            row.setVisibility(View.VISIBLE);
        } catch (Throwable ignored) {
        }
    }

    /**
     * First visible TextView whose text is any marker, or null. Iterative BFS with a
     * node budget: this app's React Native view trees exceed the old depth cap, so a
     * depth-limited DFS never reached the settings rows (the row parked top-left).
     */
        /**
     * The settings-page marker TextView the FAB is anchored to: the FIRST marker
     * in priority order (Username -> Device ID) that is on screen.
     *
     * Priority matters here and is device-verified: the settings screen renders
     * BOTH the "Settings" title bar and the "Username" card, and a single
     * shallowest-first pass always resolved the title bar (also present on other
     * screens). One budgeted BFS per marker — the budget is per marker, and the
     * walk reaches the deep cards fine.
     */
    private static View findFooterMarkerView(ViewGroup root) {
        for (final String marker : MARKERS) {
            final View hit = findByMarker(root, marker);
            if (hit != null) return hit;
        }
        return null;
    }

    /** Budgeted BFS for one specific marker (exact, or the "…: value" render). */
    private static View findByMarker(ViewGroup root, final String marker) {
        final int budget = 30_000;
        java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>(512);
        queue.add(root);
        int visited = 0;
        while (!queue.isEmpty() && visited++ < budget) {
            final View node = queue.poll();
            if (!(node instanceof ViewGroup)) continue;
            final ViewGroup group = (ViewGroup) node;
            if (group.getVisibility() != View.VISIBLE) continue;
            for (int i = 0; i < group.getChildCount(); i++) {
                final View child = group.getChildAt(i);
                if (child instanceof TextView
                        && matchesMarker(((TextView) child).getText(), marker)) {
                    return child;
                }
                if (child instanceof ViewGroup) queue.add(child);
            }
        }
        return null;
    }

    /** One specific marker: exact, the "…: value" render, or the patched footer. */
    private static boolean matchesMarker(final CharSequence text, final String marker) {
        if (text == null) return false;
        final String s = text.toString();
        if (s.equals(marker)) return true;
        if (s.startsWith(marker) && s.length() > marker.length()
                && s.charAt(marker.length()) == ':') {
            return true;
        }
        if ("Device ID".equals(marker) && s.startsWith(PATCHED_MARKER_PREFIX)) {
            String rest = s.substring(PATCHED_MARKER_PREFIX.length()).trim();
            int colon = rest.indexOf(':');
            String version = colon >= 0 ? rest.substring(0, colon) : rest;
            return version.matches("[0-9][0-9.]*");
        }
        return false;
    }

    private static FrameLayout buildRow(final Activity activity) {
        return MorpheFab.create(activity, ACCENT, MyDialogSettingsActivity.class.getName());
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
