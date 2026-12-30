package app.southstar21.extension.instagram.mascot;

import static app.southstar21.extension.instagram.mascot.MascotSignals.BAR_LOOKUP_MS;
import static app.southstar21.extension.instagram.mascot.MascotSignals.WALK_AFTER_LAYOUT_MS;

import android.app.Activity;
import android.graphics.RectF;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.mascot.MascotSignals.Listener;

/** Instagram's tab bar as the mascot sees it: finding it, its bounds and the selected tab, and when it moves. */
final class SignalsTabBar {
    /** Not final: the listeners below are made before the constructor sets it, and only run later. */
    private MascotSignals signals;

    SignalsTabBar(MascotSignals signals) {
        this.signals = signals;
    }

    WeakReference<ViewGroup> barRef = new WeakReference<>(null);
    private long barLookedUpAt;
    long lastBarSignature;
    /** Whether the glass bar patch is on (the bar is then its floating pill). */
    boolean glass;
    /** A screen drawn over the bar (stories, a sheet): it's not on screen then. */
    boolean barCovered;
    /** One of Instagram's bottom sheets (share, comments, a menu) is open or on its way. */
    boolean sheetOpen;
    private WeakReference<ViewGroup> sheetParent = new WeakReference<>(null);
    private long sheetsLookedUpAt;
    /** The bar was ever on screen: a screen without one (login) isn't covering anything. */
    boolean barEverShown;
    boolean barShown;
    final RectF reportedBar = new RectF();
    private float reportedTabX = Float.NaN;
    WeakReference<View> selectedRef = new WeakReference<>(null);
    private final View.OnLayoutChangeListener barLayout =
            (v, l, t, r, b, ol, ot, or, ob) -> signals.barDirty = true;
    /** The views barLayout is on, to take it off again. */
    private final WeakHashMap<View, Boolean> listenedTo = new WeakHashMap<>();

    /** Finds Instagram's tab bar again when it's gone (or was never found). Throttled. */
    void findBar(Activity activity, long now) {
        ViewGroup bar = barRef.get();
        if (bar != null && bar.isAttachedToWindow()) {
            // New tabs (Instagram rebuilds them on some switches) need the listener too.
            if (bar.getChildCount() + 1 != listenedTo.size()) listenTo(bar);
            return;
        }
        if (signals.tabBarId == 0 || now - barLookedUpAt < BAR_LOOKUP_MS) return;
        barLookedUpAt = now;
        View found = activity.findViewById(signals.tabBarId);
        ViewGroup next = found instanceof ViewGroup ? (ViewGroup) found : null;
        if (next == bar) return;
        forgetBarListeners();
        barRef = new WeakReference<>(next);
        signals.barDirty = true;
        if (next != null) listenTo(next);
    }

    /** Finds what Instagram's sheets are put in, there before the first one opens. Throttled. */
    void findSheets(View decor, long now) {
        ViewGroup parent = sheetParent.get();
        if (parent != null && parent.isAttachedToWindow()) return;
        if (signals.sheetId == 0 || now - sheetsLookedUpAt < BAR_LOOKUP_MS) return;
        sheetsLookedUpAt = now;
        View sheet = decor.findViewById(signals.sheetId);
        Object found = sheet != null ? sheet.getParent()
                : signals.sheetParentId == 0 ? null : decor.findViewById(signals.sheetParentId);
        if (found instanceof ViewGroup) sheetParent = new WeakReference<>((ViewGroup) found);
    }

    /** Whether a sheet is open: a glance at a few children, for every frame. */
    boolean sheetShows() {
        ViewGroup parent = sheetParent.get();
        if (parent == null) return false;
        for (int i = 0, n = parent.getChildCount(); i < n; i++) {
            View c = parent.getChildAt(i);
            // Instagram keeps it after the first sheet, hidden.
            if (c.getId() == signals.sheetId) return c.isShown();
        }
        return false;
    }

    private void listenTo(ViewGroup bar) {
        forgetBarListeners();
        bar.addOnLayoutChangeListener(barLayout);
        listenedTo.put(bar, Boolean.TRUE);
        for (int i = 0; i < bar.getChildCount(); i++) {
            View tab = bar.getChildAt(i);
            tab.addOnLayoutChangeListener(barLayout);
            listenedTo.put(tab, Boolean.TRUE);
        }
    }

    void forgetBarListeners() {
        for (View v : listenedTo.keySet()) {
            if (v != null) v.removeOnLayoutChangeListener(barLayout);
        }
        listenedTo.clear();
    }

    /**
     * Everything about the bar that can change without a layout, folded into one number:
     * where it is in the window (which follows its own and its parents' translation and
     * scrolling), its size, visibility and alpha, and each tab's scale, translation and
     * selection (the glass pill shrinks by scaling the tabs with it). A few field reads.
     */
    long barSignature(ViewGroup bar) {
        bar.getLocationInWindow(signals.location);
        long h = signals.location[0];
        h = h * 31 + signals.location[1];
        h = h * 31 + bar.getWidth();
        h = h * 31 + bar.getHeight();
        h = h * 31 + (bar.isShown() ? 1 : 0);
        h = h * 31 + Float.floatToIntBits(bar.getAlpha());
        int n = bar.getChildCount();
        h = h * 31 + n;
        for (int i = 0; i < n; i++) {
            View tab = bar.getChildAt(i);
            h = h * 31 + tab.getVisibility();
            h = h * 31 + tab.getLeft();
            h = h * 31 + tab.getWidth();
            h = h * 31 + Float.floatToIntBits(tab.getScaleX());
            h = h * 31 + Float.floatToIntBits(tab.getTranslationX());
            h = h * 31 + Float.floatToIntBits(tab.getTranslationY());
            h = h * 31 + (tab.isSelected() ? 1 : 0) + (tab.isActivated() ? 2 : 0);
        }
        return h;
    }

    private final Runnable settleBar = () -> {
        if (signals.stopped) return;
        try {
            updateBar();
        } catch (Throwable t) {
            signals.fail("Mascot bar check failed", t);
        }
    };

    /** Works out the bar's rect and selected tab, and tells the listener if they changed. */
    void updateBar() {
        ViewGroup bar = barRef.get();
        View decor = signals.decorRef.get();
        boolean shown = false;
        float tabX = Float.NaN;
        View selected = null;
        if (bar != null && decor != null && bar.isAttachedToWindow() && !barCovered && !sheetOpen && bar.isShown()
                && bar.getWidth() > 0 && bar.getHeight() > 0 && bar.getAlpha() > 0.05f) {
            bar.getLocationInWindow(signals.location);
            if (!glass) {
                signals.work.set(0, 0, bar.getWidth(), bar.getHeight());
            } else if (!pillBounds(bar, signals.work) && !tabBounds(bar, signals.work)) {
                signals.work.set(0, 0, bar.getWidth(), bar.getHeight());
            }
            signals.work.offset(signals.location[0], signals.location[1]);
            // Mostly inside the window: not slid off (swiped to the camera, hidden downwards).
            float w = Math.min(signals.work.right, decor.getWidth()) - Math.max(signals.work.left, 0);
            float h = Math.min(signals.work.bottom, decor.getHeight()) - Math.max(signals.work.top, 0);
            shown = w > 0 && h > 0 && w * h >= signals.work.width() * signals.work.height() * 0.5f;
            if (shown) {
                selected = selectedTab(bar);
                if (selected != null) tabX = signals.location[0] + barCenterOf(selected);
            }
        }

        Listener l = signals.listener;
        View before = selectedRef.get();
        if (selected != before && selected != null) {
            selectedRef = new WeakReference<>(selected);
            // The same tab rebuilt as a new view (Instagram does on some switches) isn't a change.
            boolean sameTab = before != null && before.getId() != View.NO_ID && before.getId() == selected.getId();
            if (before != null && !sameTab) {
                // Instagram builds the new screen over the next few hundred ms.
                signals.layoutDirty = true;
                signals.requestCheck(WALK_AFTER_LAYOUT_MS);
                if (barShown && !Float.isNaN(reportedTabX) && l != null) l.onTabChanged(reportedTabX, tabX);
            }
        }

        boolean changed = shown != barShown;
        if (shown && !changed) {
            changed = Math.abs(signals.work.left - reportedBar.left) > 0.5f || Math.abs(signals.work.top - reportedBar.top) > 0.5f
                    || Math.abs(signals.work.right - reportedBar.right) > 0.5f
                    || Math.abs(signals.work.bottom - reportedBar.bottom) > 0.5f
                    || Float.isNaN(tabX) != Float.isNaN(reportedTabX)
                    || Math.abs(tabX - reportedTabX) > 0.5f;
        }
        if (!changed) return;
        barShown = shown;
        if (shown) {
            barEverShown = true;
            reportedBar.set(signals.work);
            reportedTabX = tabX;
        } else {
            reportedTabX = Float.NaN;
        }
        if (l != null) l.onBar(shown ? reportedBar : null, reportedTabX);
        // This frame's listeners may run before the glass bar's own; look once more after it.
        signals.handler.removeCallbacks(settleBar);
        signals.handler.postDelayed(settleBar, 48);
    }

    /**
     * The glass pill in the bar's coordinates, from the outline the glass bar gives it for its
     * shadow (Android 12+): the pill as drawn, shrunk while scrolling and swollen while
     * pressed.
     */
    private boolean pillBounds(ViewGroup bar, RectF out) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false;
        ViewOutlineProvider provider = bar.getOutlineProvider();
        if (provider == null || provider == ViewOutlineProvider.BACKGROUND) return false;
        signals.outline.setEmpty();
        provider.getOutline(bar, signals.outline);
        if (!signals.outline.getRect(signals.rect) || signals.rect.isEmpty()) return false;
        out.set(signals.rect);
        return true;
    }

    /** The tabs' bounds, with the shrink transform, in the bar's coordinates. */
    private static boolean tabBounds(ViewGroup bar, RectF out) {
        boolean any = false;
        for (int i = 0; i < bar.getChildCount(); i++) {
            View tab = bar.getChildAt(i);
            if (tab.getVisibility() != View.VISIBLE || tab.getWidth() == 0) continue;
            float sx = tab.getScaleX();
            float sy = tab.getScaleY();
            float left = tab.getLeft() + tab.getPivotX() * (1f - sx) + tab.getTranslationX();
            float top = tab.getTop() + tab.getPivotY() * (1f - sy) + tab.getTranslationY();
            float right = left + tab.getWidth() * sx;
            float bottom = top + tab.getHeight() * sy;
            if (any) out.union(left, top, right, bottom);
            else out.set(left, top, right, bottom);
            any = true;
        }
        return any;
    }

    /** The tab Instagram has selected; while it switches two can be, and the new one wins. */
    private View selectedTab(ViewGroup bar) {
        View previous = selectedRef.get();
        View kept = null;
        for (int i = 0; i < bar.getChildCount(); i++) {
            View tab = bar.getChildAt(i);
            if (tab.getVisibility() == View.GONE || !(tab.isSelected() || tab.isActivated())) continue;
            if (tab != previous) return tab;
            kept = tab;
        }
        return kept;
    }

    /** A tab's horizontal center in the bar's coordinates, including the glass bar's shrink. */
    private static float barCenterOf(View tab) {
        return tab.getLeft() + tab.getPivotX() + (tab.getWidth() / 2f - tab.getPivotX()) * tab.getScaleX()
                + tab.getTranslationX();
    }
}
