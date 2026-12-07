package app.fbglass.extension;

import android.graphics.Bitmap;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

/** A tab bar with a view per tab (Facebook's bar, Messenger's plain bar). */
final class ViewTabs extends TabSource {
    private final View row, bar;
    private final List<View> tabs;
    /**
     * Whether a tab drawn as one picture over a solid fill gets its icon lifted off the fill, and
     * the bar's row is given to the page (Messenger's plain bar sits below the chats, not over them).
     */
    private final boolean key;

    ViewTabs(View row, View bar, List<View> tabs, boolean key) {
        this.row = row;
        this.bar = bar;
        this.tabs = tabs;
        this.key = key;
    }

    @Override View anchor() { return row; }
    @Override View hidden() { return bar; }
    @Override int count() { return tabs.size(); }

    @Override
    boolean attached() {
        if (!super.attached()) return false;
        for (View t : tabs) if (!t.isAttachedToWindow()) return false;
        return true;
    }

    // ------------------------------------------------------------------ giving the bar's row to the page

    /** The page above the bar, stretched down under it, and its margin before. */
    private View page;
    private int pageMargin;
    private int scanFrames = 0;

    @Override
    void keepOutOfWay(float density) {
        if (!key) return;
        // the app's bar keeps its place, but it must not take taps around the glass bar
        if (bar.getTag(0x7f0fb6a5) == null) {
            bar.setTag(0x7f0fb6a5, Boolean.TRUE);
            bar.setOnTouchListener((v, ev) -> true);
        }
        int room = bar.getHeight();
        if (room <= 0 || !(bar.getParent() instanceof android.widget.LinearLayout)) return;
        android.widget.LinearLayout col = (android.widget.LinearLayout) bar.getParent();
        if (col.getOrientation() != android.widget.LinearLayout.VERTICAL) return;
        if (page == null || page.getParent() != col) {
            // the tallest shown view above the bar in the same column
            View best = null;
            for (int i = 0; i < col.getChildCount(); i++) {
                View c = col.getChildAt(i);
                if (c == bar) break;
                if (c.getVisibility() == View.VISIBLE && (best == null || c.getHeight() > best.getHeight())) best = c;
            }
            if (best == null || !(best.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
            page = best;
            pageMargin = ((ViewGroup.MarginLayoutParams) best.getLayoutParams()).bottomMargin;
        }
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) page.getLayoutParams();
        if (lp.bottomMargin != pageMargin - room) {
            lp.bottomMargin = pageMargin - room;
            page.setLayoutParams(lp);
        }
        // pages are swapped in on each tab: look for new lists now and then
        if (scanFrames++ % 20 == 0) padLists(page, room + navHeight(bar) + Math.round(16 * density));
    }

    @Override
    void putBack() {
        try {
            if (bar.getTag(0x7f0fb6a5) != null) {
                bar.setOnTouchListener(null);
                bar.setTag(0x7f0fb6a5, null);
            }
            if (page != null) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) page.getLayoutParams();
                lp.bottomMargin = pageMargin;
                page.setLayoutParams(lp);
                page = null;
            }
        } catch (Throwable ignored) {
        }
        putBackLists();
    }

    @Override
    boolean underNavBar() { return key; }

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
        // a tab drawn as one picture over a solid fill: lift the icon off it
        if (key && bm.getWidth() >= t.getWidth() - 2 && bm.getHeight() >= t.getHeight() - 2) bm = keyOut(bm);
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

    /** The view in [tab] that takes the tap: the tab, or the first clickable view inside it. */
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

    /** Facebook: the row of tabs is a TabBarContainerLayout, a class Facebook keeps. */
    static final Finder FACEBOOK = decor -> {
        View row = findClass(decor, FB_TAB_ROW);
        if (row == null || row.getWidth() == 0 || row.getHeight() == 0) return null;
        List<View> tabs = tabsIn(row);
        if (tabs.size() < 3) return null;
        return new ViewTabs(row, barOf(row, decor.getHeight()), tabs, false);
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

    /** The bar around [anchor]: its highest ancestor still bar sized (as Hushfacebook finds it). */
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

    /** The tab buttons in [r]: the first level with several children, each at most half as wide as the row. */
    static List<View> tabsIn(View r) {
        List<View> out = new ArrayList<>();
        View host = r;
        while (host instanceof ViewGroup && ((ViewGroup) host).getChildCount() == 1) host = ((ViewGroup) host).getChildAt(0);
        if (!(host instanceof ViewGroup)) return out;
        ViewGroup g = (ViewGroup) host;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.getVisibility() == View.VISIBLE && c.getWidth() > 0 && c.getHeight() > 0
                && c.getWidth() * 2 <= r.getWidth()) out.add(c);
        }
        return out;
    }

    // ------------------------------------------------------------------ a plain row of buttons

    /**
     * A row of 3 to 7 tab buttons along the bottom of the window: a short, wide view whose
     * clickable children sit side by side with their tops level, outside any list.
     */
    static ViewTabs buttonRow(FrameLayout decor, float density) {
        List<ViewTabs> found = new ArrayList<>();
        scanRows(decor, decor, density, found);
        ViewTabs best = null;
        int bestTop = -1;
        int[] at = new int[2];
        for (ViewTabs t : found) {
            t.row.getLocationInWindow(at);
            if (at[1] > bestTop) { bestTop = at[1]; best = t; }
        }
        return best;
    }

    private static void scanRows(FrameLayout decor, View v, float density, List<ViewTabs> out) {
        if (v.getVisibility() != View.VISIBLE || !(v instanceof ViewGroup)) return;
        String n = v.getClass().getName();
        if (n.contains("RecyclerView") || n.endsWith("ListView")) return;
        ViewGroup g = (ViewGroup) v;
        if (g.getWidth() >= decor.getWidth() * 0.6f && g.getHeight() > 0 && g.getHeight() < 140 * density) {
            int[] at = new int[2];
            g.getLocationInWindow(at);
            if (at[1] >= decor.getHeight() * 0.65f) {
                List<View> tabs = new ArrayList<>();
                int top = Integer.MIN_VALUE;
                boolean level = true;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View c = g.getChildAt(i);
                    if (c.getVisibility() != View.VISIBLE || c.getWidth() == 0 || clickable(c, false) == null) continue;
                    if (c.getWidth() * 2 > g.getWidth()) { level = false; break; }
                    if (top == Integer.MIN_VALUE) top = c.getTop();
                    else if (Math.abs(c.getTop() - top) > 8 * density) { level = false; break; }
                    tabs.add(c);
                }
                if (level && tabs.size() >= 3 && tabs.size() <= 7) {
                    tabs.sort((a, b) -> Integer.compare(a.getLeft(), b.getLeft()));
                    out.add(new ViewTabs(g, barOf(g, decor.getHeight()), tabs, true));
                }
            }
        }
        for (int i = 0; i < g.getChildCount(); i++) scanRows(decor, g.getChildAt(i), density, out);
    }
}
