package app.iris.extension;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.util.HashMap;
import java.util.Map;

/**
 * Takes Home's feed up behind the status bar (idea from HushGram's GlassReach, GPLv3,
 * https://github.com/SysAdminDoc/HushGram). Instagram moves the panel holding Home down by the
 * status bar's height, so nothing scrolls behind the clock. The view drawn before the header that
 * holds Home's list is pulled up by that height, the list is padded by it so the first post starts
 * where it did, and the parents up to the window's top stop clipping. Everything goes back on retreat.
 */
final class FeedReach {
    private static final String HOME_LIST = "MainFeedRecyclerView";

    private final Map<View, Integer> pulled = new HashMap<>();
    private final Map<View, int[]> padded = new HashMap<>();
    private final Map<ViewGroup, boolean[]> unclipped = new HashMap<>();
    private View list;

    void reach(View header, int status) {
        if (list != null) {
            if (list.isAttachedToWindow()) {
                for (ViewGroup g : unclipped.keySet()) if (g.getClipChildren()) g.setClipChildren(false);
                return;
            }
            retreat();
        }
        // the header may sit a few levels inside the panel that also holds the feed
        View child = header;
        for (int depth = 0; depth < 5; depth++) {
            ViewParent up = child.getParent();
            if (!(up instanceof ViewGroup)) return;
            ViewGroup source = (ViewGroup) up;
            int index = source.indexOfChild(child);
            if (tryPull(header, source, index, status)) return;
            child = source;
        }
    }

    private boolean tryPull(View header, ViewGroup source, int index, int status) {
        int[] at = new int[2];
        source.getLocationInWindow(at);
        if (at[1] != status) return false;
        for (int i = 0; i < index; i++) {
            View feed = source.getChildAt(i);
            if (feed.getTop() != 0 || feed.getHeight() != source.getHeight() || feed.getHeight() <= 0) continue;
            if (!(feed.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) continue;
            View l = homeIn(feed);
            if (l == null) continue;
            // parents from the header's up to the window's top stop clipping
            View v = header;
            for (int d = 0; d < 24; d++) {
                ViewParent up = v.getParent();
                if (!(up instanceof ViewGroup)) break;
                ViewGroup g = (ViewGroup) up;
                if (!unclipped.containsKey(g)) {
                    unclipped.put(g, new boolean[]{g.getClipChildren(), g.getClipToPadding()});
                    g.setClipChildren(false);
                    if (g.getPaddingTop() > 0) g.setClipToPadding(false);
                }
                g.getLocationInWindow(at);
                if (at[1] <= 0) break;
                v = g;
            }
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) feed.getLayoutParams();
            pulled.put(feed, p.topMargin);
            p.topMargin -= status;
            feed.setLayoutParams(p);
            padded.put(l, new int[]{l.getPaddingTop(), (l instanceof ViewGroup && ((ViewGroup) l).getClipToPadding()) ? 1 : 0});
            l.setPadding(l.getPaddingLeft(), l.getPaddingTop() + status, l.getPaddingRight(), l.getPaddingBottom());
            if (l instanceof ViewGroup) ((ViewGroup) l).setClipToPadding(false);
            list = l;
            return true;
        }
        return false;
    }

    /** Home's list in [feed]: down through the views that fill their parent. */
    private static View homeIn(View feed) {
        View at = feed;
        for (int depth = 0; depth <= 8 && at instanceof ViewGroup; depth++) {
            if (named(at, HOME_LIST)) return at;
            ViewGroup g = (ViewGroup) at;
            View next = null;
            for (int i = 0; i < g.getChildCount() && next == null; i++) {
                View c = g.getChildAt(i);
                if (c.getVisibility() == View.VISIBLE && c.getLeft() - g.getScrollX() == 0 && c.getTop() == 0
                    && c.getWidth() == g.getWidth() && c.getHeight() == g.getHeight() && c.getHeight() > 0) next = c;
            }
            at = next;
        }
        return null;
    }

    private static boolean named(View v, String name) {
        for (Class<?> t = v.getClass(); t != null; t = t.getSuperclass()) if (t.getSimpleName().equals(name)) return true;
        return false;
    }

    void retreat() {
        try {
            for (Map.Entry<View, Integer> e : pulled.entrySet()) {
                ViewGroup.LayoutParams lp = e.getKey().getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ((ViewGroup.MarginLayoutParams) lp).topMargin = e.getValue();
                    e.getKey().setLayoutParams(lp);
                }
            }
            for (Map.Entry<View, int[]> e : padded.entrySet()) {
                View l = e.getKey();
                l.setPadding(l.getPaddingLeft(), e.getValue()[0], l.getPaddingRight(), l.getPaddingBottom());
                if (l instanceof ViewGroup) ((ViewGroup) l).setClipToPadding(e.getValue()[1] == 1);
            }
            for (Map.Entry<ViewGroup, boolean[]> e : unclipped.entrySet()) {
                e.getKey().setClipChildren(e.getValue()[0]);
                e.getKey().setClipToPadding(e.getValue()[1]);
            }
        } catch (Throwable ignored) { }
        pulled.clear();
        padded.clear();
        unclipped.clear();
        list = null;
    }
}
