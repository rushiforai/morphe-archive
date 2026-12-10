package app.aqua.extension.glass;

import android.graphics.Bitmap;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A tab bar with a child view per tab (Facebook's TabBarContainerLayout, Messenger's view-based bar). */
public final class ViewTabs extends TabSource {
    private static final int TOUCH_GUARD_TAG = 0x7F0FB6A5;

    private final View row;
    private final View bar;
    private final List<View> tabs;
    private final boolean keyIcons;
    private final boolean stretchPage;
    private final boolean fbMode;

    private View page;
    private int pageMargin;
    private boolean pageMarginModified;
    private int scanFrames = 0;

    ViewTabs(View row, View bar, List<View> tabs, boolean keyIcons, boolean stretchPage, boolean fbMode) {
        this.row = row;
        this.bar = bar;
        this.tabs = tabs;
        this.keyIcons = keyIcons;
        this.stretchPage = stretchPage;
        this.fbMode = fbMode;
    }

    @Override View anchor() { return row; }
    @Override View hidden() { return bar; }
    @Override int count() { return tabs.size(); }

    @Override
    boolean attached() {
        if (!super.attached()) return false;
        for (View t : tabs) {
            if (!t.isAttachedToWindow() || t.getVisibility() != View.VISIBLE) return false;
        }
        if (fbMode && tabsIn(row).size() != tabs.size()) {
            return false;
        }
        return true;
    }

    @Override
    void keepOutOfWay(float density) {
        if (!stretchPage) return;

        // Prevent hidden app bar from stealing taps around the floating glass pill.
        if (bar.getTag(TOUCH_GUARD_TAG) == null) {
            bar.setTag(TOUCH_GUARD_TAG, Boolean.TRUE);
            bar.setOnTouchListener((v, ev) -> true);
        }

        int room = bar.getHeight();
        if (room <= 0) return;

        ViewParent vp = bar.getParent();
        if (vp instanceof LinearLayout && ((LinearLayout) vp).getOrientation() == LinearLayout.VERTICAL) {
            LinearLayout col = (LinearLayout) vp;
            if (page == null || page.getParent() != col) {
                View best = null;
                for (int i = 0; i < col.getChildCount(); i++) {
                    View c = col.getChildAt(i);
                    if (c == bar) break;
                    if (c.getVisibility() == View.VISIBLE && (best == null || c.getHeight() > best.getHeight())) {
                        best = c;
                    }
                }
                if (best != null && best.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    page = best;
                    pageMargin = ((ViewGroup.MarginLayoutParams) best.getLayoutParams()).bottomMargin;
                    pageMarginModified = false;
                }
            }
            if (page != null && page.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) page.getLayoutParams();
                int targetMargin = pageMargin - room;
                if (lp.bottomMargin != targetMargin) {
                    lp.bottomMargin = targetMargin;
                    pageMarginModified = true;
                    page.setLayoutParams(lp);
                }
            }
        } else if (vp instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) vp;
            if (page == null || page.getParent() != parent) {
                View best = null;
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View c = parent.getChildAt(i);
                    if (c == bar || c.getVisibility() != View.VISIBLE) continue;
                    if (best == null || c.getHeight() > best.getHeight()) {
                        best = c;
                    }
                }
                if (best != null && best.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    int bm = ((ViewGroup.MarginLayoutParams) best.getLayoutParams()).bottomMargin;
                    if (bm >= Math.round(40 * density)) {
                        page = best;
                        pageMargin = bm;
                        pageMarginModified = false;
                    }
                }
            }
            if (page != null && page.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) page.getLayoutParams();
                if (lp.bottomMargin != 0) {
                    lp.bottomMargin = 0;
                    pageMarginModified = true;
                    page.setLayoutParams(lp);
                }
            }
        }

        if (scanFrames++ % 20 == 0) {
            View padRoot = page != null ? page : bar.getRootView().findViewById(android.R.id.content);
            if (padRoot != null) {
                padLists(padRoot, room + navHeight(bar) + Math.round(16 * density));
            }
        }
    }

    @Override
    void putBack() {
        try {
            if (bar.getTag(TOUCH_GUARD_TAG) != null) {
                bar.setOnTouchListener(null);
                bar.setTag(TOUCH_GUARD_TAG, null);
            }
            if (page != null && pageMarginModified && page.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) page.getLayoutParams();
                lp.bottomMargin = pageMargin;
                page.setLayoutParams(lp);
            }
            page = null;
            pageMarginModified = false;
        } catch (Throwable ignored) {
        }
        putBackLists();
    }

    @Override
    boolean underNavBar() { return stretchPage; }

    @Override
    int selected() {
        for (int i = 0; i < tabs.size(); i++) {
            View t = tabs.get(i);
            if (t.isSelected() || anySelectedChild(t)) return i;
        }
        return -1;
    }

    private static boolean anySelectedChild(View v) {
        if (!(v instanceof ViewGroup)) return false;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.isSelected() || anySelectedChild(c)) return true;
        }
        return false;
    }

    @Override
    Bitmap snapshot(int i) {
        View t = tabs.get(i);
        if (t.getWidth() == 0 || t.getHeight() == 0) return null;
        Bitmap bm = drawContent(t);
        if (keyIcons && bm.getWidth() >= t.getWidth() - 2 && bm.getHeight() >= t.getHeight() - 2) {
            bm = keyOut(bm);
        }
        return bm;
    }

    @Override
    void click(int i, boolean longPress) {
        View target = clickable(tabs.get(i), longPress);
        if (target == null) return;
        if (longPress) target.performLongClick();
        else target.performClick();
    }

    @Override
    String name(int i) {
        CharSequence cd = tabs.get(i).getContentDescription();
        if (cd == null) {
            View c = clickable(tabs.get(i), false);
            if (c != null) cd = c.getContentDescription();
        }
        return cd == null ? "tab" + i : Integer.toHexString(cd.toString().hashCode());
    }

    static View clickable(View tab, boolean longClick) {
        if (longClick ? tab.isLongClickable() : (tab.isClickable() || tab.hasOnClickListeners())) return tab;
        if (tab instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) tab;
            for (int i = 0; i < g.getChildCount(); i++) {
                View f = clickable(g.getChildAt(i), longClick);
                if (f != null) return f;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ Facebook

    static final String FB_TAB_ROW = "com.facebook.navigation.tabbar.ui.TabBarContainerLayout";

    /** Facebook: TabBarContainerLayout at the bottom, stretching News Feed cleanly beneath the glass bar. */
    public static final Finder FACEBOOK = decor -> {
        View row = findClass(decor, FB_TAB_ROW);
        if (row == null || row.getWidth() == 0 || row.getHeight() == 0) return null;
        int[] at = new int[2];
        row.getLocationInWindow(at);
        if (decor.getHeight() > 0 && at[1] < decor.getHeight() * 0.45f) return null;
        List<View> tabs = tabsIn(row);
        if (tabs.size() < 3) return null;
        return new ViewTabs(row, barOf(row, decor.getHeight()), tabs, false, true, true);
    };

    static View findClass(View v, String name) {
        if (v.getClass().getName().equals(name)) return v;
        if (!(v instanceof ViewGroup)) return null;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) {
            View f = findClass(g.getChildAt(i), name);
            if (f != null) return f;
        }
        return null;
    }

    static View barOf(View anchor, int windowHeight) {
        View b = anchor;
        ViewParent p = anchor.getParent();
        while (p instanceof View) {
            View up = (View) p;
            if (up.getHeight() * 3 > windowHeight) break;
            b = up;
            p = up.getParent();
        }
        return b;
    }

    static List<View> tabsIn(View r) {
        List<View> out = new ArrayList<>();
        View host = r;
        while (host instanceof ViewGroup && ((ViewGroup) host).getChildCount() == 1) {
            host = ((ViewGroup) host).getChildAt(0);
        }
        if (!(host instanceof ViewGroup)) return out;
        ViewGroup g = (ViewGroup) host;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.getVisibility() == View.VISIBLE && c.getWidth() > 0 && c.getHeight() > 0
                && c.getWidth() * 2 <= r.getWidth()) {
                out.add(c);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ Messenger view-based tab row

    static ViewTabs buttonRow(FrameLayout decor, float density) {
        List<ViewTabs> found = new ArrayList<>();
        scanRows(decor, decor, density, found);
        ViewTabs best = null;
        int bestTop = -1;
        int[] at = new int[2];
        for (ViewTabs t : found) {
            t.row.getLocationInWindow(at);
            if (at[1] > bestTop) {
                bestTop = at[1];
                best = t;
            }
        }
        return best;
    }

    private static void scanRows(FrameLayout decor, View v, float density, List<ViewTabs> out) {
        if (v.getVisibility() != View.VISIBLE || !(v instanceof ViewGroup)) return;
        String n = v.getClass().getName();
        if (n.contains("RecyclerView") || n.endsWith("ListView")) return;
        ViewGroup g = (ViewGroup) v;
        if (g.getWidth() >= decor.getWidth() * 0.42f && g.getHeight() > 0 && g.getHeight() < 140 * density) {
            int[] at = new int[2];
            g.getLocationInWindow(at);
            if (at[1] >= decor.getHeight() * 0.65f && !containsEditText(g)) {
                List<View> tabs = new ArrayList<>();
                int top = Integer.MIN_VALUE;
                boolean level = true;
                boolean hasSelected = false;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View c = g.getChildAt(i);
                    if (c.getVisibility() != View.VISIBLE || c.getWidth() == 0 || clickable(c, false) == null) {
                        continue;
                    }
                    if (c.getWidth() * 2 > g.getWidth()) {
                        level = false;
                        break;
                    }
                    if (top == Integer.MIN_VALUE) top = c.getTop();
                    else if (Math.abs(c.getTop() - top) > 8 * density) {
                        level = false;
                        break;
                    }
                    if (c.isSelected() || anySelectedChild(c)) {
                        hasSelected = true;
                    }
                    tabs.add(c);
                }
                if (level && hasSelected && tabs.size() >= 2 && tabs.size() <= 7) {
                    Collections.sort(tabs, (a, b) -> Integer.compare(a.getLeft(), b.getLeft()));
                    out.add(new ViewTabs(g, barOf(g, decor.getHeight()), tabs, true, true, false));
                }
            }
        }
        for (int i = 0; i < g.getChildCount(); i++) {
            scanRows(decor, g.getChildAt(i), density, out);
        }
    }

    private static boolean containsEditText(View v) {
        if (v instanceof android.widget.EditText) return true;
        if (!(v instanceof ViewGroup)) return false;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) {
            if (containsEditText(g.getChildAt(i))) return true;
        }
        return false;
    }
}
