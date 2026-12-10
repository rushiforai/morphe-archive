package app.aqua.extension.glass;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Messenger's canvas-drawn floating tab bar: a single view that paints every tab itself and exposes
 * virtual accessibility nodes (0..N-1), with automatic fallback to {@link ViewTabs#buttonRow}.
 */
public final class DrawnTabs extends TabSource {
    private final View bar;
    private final int count;
    private int scanFrames = 0;

    private DrawnTabs(View bar, int count) {
        this.bar = bar;
        this.count = count;
    }

    @Override View anchor() { return bar; }
    @Override View hidden() { return bar; }
    @Override int count() { return count; }

    private AccessibilityNodeInfo node(int i) {
        AccessibilityNodeProvider p = bar.getAccessibilityNodeProvider();
        return p == null ? null : p.createAccessibilityNodeInfo(i);
    }

    @Override
    int selected() {
        for (int i = 0; i < count; i++) {
            AccessibilityNodeInfo n = node(i);
            if (n != null && (n.isSelected() || n.isChecked())) return i;
        }
        return -1;
    }

    private Rect place(int i) {
        AccessibilityNodeInfo n = node(i);
        if (n == null) return null;
        Rect r = new Rect();
        n.getBoundsInScreen(r);
        int[] at = new int[2];
        bar.getLocationOnScreen(at);
        r.offset(-at[0], -at[1]);
        if (!r.intersect(0, 0, bar.getWidth(), bar.getHeight())) return null;
        return r;
    }

    @Override
    Bitmap snapshot(int i) {
        Rect r = place(i);
        if (r == null || r.isEmpty()) return null;
        Bitmap full = Bitmap.createBitmap(bar.getWidth(), bar.getHeight(), Bitmap.Config.ARGB_8888);
        bar.draw(new Canvas(full));
        Bitmap tab = Bitmap.createBitmap(full, r.left, r.top, r.width(), r.height());
        return keyOut(tab);
    }

    @Override
    void click(int i, boolean longPress) {
        AccessibilityNodeProvider p = bar.getAccessibilityNodeProvider();
        if (p != null) {
            p.performAction(
                i,
                longPress ? AccessibilityNodeInfo.ACTION_LONG_CLICK : AccessibilityNodeInfo.ACTION_CLICK,
                null
            );
        }
    }

    @Override
    String name(int i) {
        AccessibilityNodeInfo n = node(i);
        CharSequence cd = n == null
            ? null
            : (n.getContentDescription() != null ? n.getContentDescription() : n.getText());
        return cd == null ? "drawn" + i : Integer.toHexString(cd.toString().hashCode());
    }

    @Override
    void keepOutOfWay(float density) {
        if (scanFrames++ % 20 != 0) return;
        View page = bar.getRootView().findViewById(android.R.id.content);
        if (page != null) padLists(page, navHeight(bar));
    }

    @Override
    boolean underNavBar() { return true; }

    @Override
    boolean attached() {
        return bar.isAttachedToWindow() && bar.getAccessibilityNodeProvider() != null;
    }

    static DrawnTabs find(FrameLayout decor, float density) {
        List<DrawnTabs> found = new ArrayList<>();
        scan(decor, decor, density, found);
        DrawnTabs best = null;
        int bestTop = -1;
        int[] at = new int[2];
        for (DrawnTabs t : found) {
            t.bar.getLocationInWindow(at);
            if (at[1] > bestTop) {
                bestTop = at[1];
                best = t;
            }
        }
        return best;
    }

    private static void scan(FrameLayout decor, View v, float density, List<DrawnTabs> out) {
        if (v.getVisibility() != View.VISIBLE) return;
        String n = v.getClass().getName();
        if (n.contains("RecyclerView") || n.endsWith("ListView")) return;
        if (v.getWidth() >= decor.getWidth() * 0.42f && v.getHeight() > 0 && v.getHeight() < 140 * density) {
            int[] at = new int[2];
            v.getLocationInWindow(at);
            if (at[1] >= decor.getHeight() * 0.65f) {
                DrawnTabs t = check(v, density);
                if (t != null) out.add(t);
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                scan(decor, g.getChildAt(i), density, out);
            }
        }
    }

    private static DrawnTabs check(View v, float density) {
        AccessibilityNodeProvider p = v.getAccessibilityNodeProvider();
        if (p == null) return null;
        AccessibilityNodeInfo host = p.createAccessibilityNodeInfo(View.NO_ID);
        if (host == null) return null;
        int count = host.getChildCount();
        if (count < 2 || count > 7) return null;
        Rect prev = null;
        int gap = Math.round(8 * density);
        boolean hasSelected = false;
        for (int i = 0; i < count; i++) {
            AccessibilityNodeInfo t = p.createAccessibilityNodeInfo(i);
            if (t == null || !t.isClickable()) return null;
            if (t.isSelected() || t.isChecked()) hasSelected = true;
            Rect r = new Rect();
            t.getBoundsInScreen(r);
            if (r.isEmpty()) return null;
            if (prev != null && (Math.abs(r.top - prev.top) > gap || r.left < prev.left)) return null;
            prev = r;
        }
        if (!hasSelected) return null;
        return new DrawnTabs(v, count);
    }

    /** Messenger: prefers canvas-drawn floating bar, falling back to view-based tab row. */
    public static final Finder MESSENGER = decor -> {
        float d = decor.getResources().getDisplayMetrics().density;
        DrawnTabs drawn = find(decor, d);
        if (drawn != null) return drawn;
        return ViewTabs.buttonRow(decor, d);
    };
}
