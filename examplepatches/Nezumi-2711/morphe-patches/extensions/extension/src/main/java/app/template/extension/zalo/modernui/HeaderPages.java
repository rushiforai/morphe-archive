package app.template.extension.zalo.modernui;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ScrollView;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.zalo.navigation.LiquidGlassNav;

import static app.template.extension.zalo.modernui.HeaderViews.isScroller;
import static app.template.extension.zalo.modernui.HeaderViews.isSwipeRefresh;
import static app.template.extension.zalo.modernui.ModernHeader.KIND_CONTACTS;
import static app.template.extension.zalo.modernui.ModernHeader.KIND_MESSAGES;
import static app.template.extension.zalo.modernui.ModernHeader.KIND_OTHER;
import static app.template.extension.zalo.modernui.ModernHeader.headerHeight;
import static app.template.extension.zalo.modernui.ModernHeader.overlap;

/** Page padding and overlay lifting of the modern header: pads each page below it and keeps pinned overlays and spinners under it. */
final class HeaderPages {
    private final ModernHeaderScreen owner;

    /** Page -> the view that carries its top padding (a scroller behind the header, or the page itself). */
    final Map<View, View> padTargets = new WeakHashMap<>();
    /** Padded view -> {original top padding, applied top padding}. */
    private final Map<View, int[]> padded = new WeakHashMap<>();
    private final Map<View, Integer> kinds = new WeakHashMap<>();
    /** Overlays pinned to the page top (folders bar, Timeline tabs) -> {original top margin, page kind}. */
    private final Map<View, int[]> lifted = new WeakHashMap<>();
    /** Overlays that already carry the pre-draw listener of {@link #pinInPlace}. */
    private final Map<View, Boolean> pinned = new WeakHashMap<>();
    /** Pull-to-refresh spinners -> page kind; moved with translationY (the layout offsets them itself). */
    private final Map<View, Integer> spinners = new WeakHashMap<>();
    private final int[] location = new int[2];
    HeaderPages(ModernHeaderScreen owner) {
        this.owner = owner;
    }

    // ==================== pages ====================

    /** The page the pager shows: the child whose left edge is closest to the scroll position. */
    View currentPage() {
        if (!(owner.pager instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) owner.pager;
        int scroll = owner.pager.getScrollX();
        View best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            int distance = Math.abs(child.getLeft() - scroll);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = child;
            }
        }
        return best;
    }

    /** Pages show a loading view first, so only a found list is remembered. */
    int kindOf(View page) {
        Integer known = kinds.get(page);
        if (known != null) return known;
        int kind = KIND_OTHER;
        if (owner.messagesListId != 0 && page.findViewById(owner.messagesListId) != null) kind = KIND_MESSAGES;
        else if (owner.contactsListId != 0 && page.findViewById(owner.contactsListId) != null) kind = KIND_CONTACTS;
        if (kind != KIND_OTHER) kinds.put(page, kind);
        return kind;
    }

    /**
     * Pads every page down by the header: a tall scroller at the page top slides behind the
     * header (top padding, clipToPadding off) and overlays pinned above it move down with the
     * header; a page with no such scroller (server-driven layouts) is padded itself.
     */
    void walkPages() {
        if (!(owner.pager instanceof ViewGroup) || owner.pager.getHeight() <= 0) return;
        boolean visible = owner.bar.getVisibility() == View.VISIBLE;
        int barHeight = owner.bar.getHeight();
        ViewGroup group = (ViewGroup) owner.pager;
        for (int index = 0; index < group.getChildCount(); index++) {
            View page = group.getChildAt(index);
            View previous = padTargets.get(page);
            if (!visible) {
                if (previous != null) restore(previous);
                padTargets.remove(page);
                continue;
            }
            page.getLocationOnScreen(location);
            View scroller = topScroller(page, location[1], page.getHeight() / 3, 0);
            View wanted = scroller != null ? scroller : page;
            if (previous != null && previous != wanted) {
                restore(previous);
                // The list left the page top (a banner such as "update your profile" now sits above it):
                // overlays pinned to the old list top go back to their own place.
                if (scroller == null) unliftIn(page);
            }
            padTargets.put(page, wanted);
            int kind = kindOf(page);
            padTop(wanted, overlap(barHeight, owner.pillRow, kind));
            if (scroller != null) liftSiblings(scroller, page, location[1], page.getHeight() / 3, kind);
        }
    }

    /**
     * Overlays pinned to the page top on the way from the scroller up to the page (Conversation
     * folders' bar, Timeline's tab strip) move down with the header, by top margin so the app's
     * own translation animations still apply; a pull-to-refresh spinner moves by translation.
     */
    private void liftSiblings(View scroller, View page, int pageTop, int maxHeight, int kind) {
        View node = scroller;
        for (int depth = 0; node != page && node.getParent() instanceof ViewGroup && depth < 24; depth++) {
            ViewGroup parent = (ViewGroup) node.getParent();
            for (int index = 0; index < parent.getChildCount(); index++) {
                View child = parent.getChildAt(index);
                if (child == node || lifted.containsKey(child) || spinners.containsKey(child)) continue;
                if (isSwipeRefresh(parent)) {
                    spinners.put(child, kind);
                    continue;
                }
                if (!(parent instanceof FrameLayout) || child.getVisibility() != View.VISIBLE) continue;
                if (!(child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) continue;
                if (child.getHeight() <= 0 || child.getHeight() >= maxHeight) continue;
                child.getLocationOnScreen(location);
                if (Math.abs(location[1] - child.getTranslationY() - pageTop) > LiquidGlassNav.dp(child, 2)) continue;
                lifted.put(child, new int[] { ((ViewGroup.MarginLayoutParams) child.getLayoutParams()).topMargin, kind });
                if (kind == KIND_MESSAGES) pinInPlace(child);
            }
            node = parent;
        }
        liftOverlays();
    }

    /**
     * Zalo slides the Conversation folders bar up while the list scrolls (MessagesView.R6), which
     * now hides it behind the header; it stays put instead. Its animator keeps
     * running, so the offset is undone right before every draw.
     */
    private void pinInPlace(View view) {
        if (pinned.containsKey(view)) return;
        pinned.put(view, Boolean.TRUE);
        view.getViewTreeObserver().addOnPreDrawListener(() -> {
            if (lifted.containsKey(view) && view.getTranslationY() != 0f) view.setTranslationY(0f);
            return true;
        });
    }

    /** Puts overlays lifted inside {@code page} back at their original top margin. */
    private void unliftIn(View page) {
        Iterator<Map.Entry<View, int[]>> entries = lifted.entrySet().iterator();
        while (entries.hasNext()) {
            Map.Entry<View, int[]> entry = entries.next();
            View view = entry.getKey();
            if (!isInside(view, page)) continue;
            entries.remove();
            if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
                if (params.topMargin != entry.getValue()[0]) {
                    params.topMargin = entry.getValue()[0];
                    view.setLayoutParams(params);
                }
            }
        }
    }

    private static boolean isInside(View view, View ancestor) {
        View node = view;
        for (int depth = 0; node != null && depth < 32; depth++) {
            if (node == ancestor) return true;
            node = node.getParent() instanceof View ? (View) node.getParent() : null;
        }
        return false;
    }

    void liftOverlays() {
        int barHeight = owner.bar.getHeight();
        for (Map.Entry<View, int[]> entry : lifted.entrySet()) {
            View view = entry.getKey();
            int[] state = entry.getValue();
            if (!(view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) continue;
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            int wanted = state[0] + headerHeight(barHeight, owner.pillRow, state[1] == KIND_OTHER ? 0f : Math.max(0f, owner.shown));
            if (params.topMargin != wanted) {
                params.topMargin = wanted;
                view.setLayoutParams(params);
            }
        }
        for (Map.Entry<View, Integer> entry : spinners.entrySet()) {
            float wanted = headerHeight(barHeight, owner.pillRow, entry.getValue() == KIND_OTHER ? 0f : Math.max(0f, owner.shown));
            if (entry.getKey().getTranslationY() != wanted) entry.getKey().setTranslationY(wanted);
        }
    }

    private View topScroller(View view, int pageTop, int minHeight, int depth) {
        if (view.getVisibility() == View.GONE || depth > 24) return null;
        if (depth > 0 && isScroller(view)) {
            if (view.getHeight() < minHeight) return null;
            view.getLocationOnScreen(location);
            return Math.abs(location[1] - pageTop) <= LiquidGlassNav.dp(view, 2) ? view : null;
        }
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            View found = topScroller(group.getChildAt(index), pageTop, minHeight, depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    /** Top padding = its own padding + overlap; ScrollView pads its child (see LiquidGlassNav.visit). */
    private void padTop(View view, int overlap) {
        View target = view instanceof ScrollView && ((ScrollView) view).getChildCount() == 1
            ? ((ScrollView) view).getChildAt(0) : view;
        int current = target.getPaddingTop();
        int[] state = padded.get(target);
        int original = state != null && current == state[1] ? state[0] : current;
        int wanted = original + overlap;
        if (state != null && current == wanted && state[1] == wanted) return;
        padded.put(target, new int[] { original, wanted });
        boolean atTop = target == view && isScroller(view) && !view.canScrollVertically(-1);
        target.setPadding(target.getPaddingLeft(), wanted, target.getPaddingRight(), target.getPaddingBottom());
        // A list keeps its first item in place when the padding grows, which reads as scrolled; put it back at the top.
        if (atTop) view.post(() -> view.scrollBy(0, -view.getHeight() * 4));
        if (target != view && view instanceof ViewGroup) ((ViewGroup) view).setClipToPadding(false);
        if (target instanceof ViewGroup) ((ViewGroup) target).setClipToPadding(false);
    }

    /** A new base padding from the app for a view this header padded: keep the header's share on top of it. */
    boolean repad(View view, int left, int top, int right, int bottom) {
        int[] state = padded.get(view);
        if (state == null || view.getPaddingTop() != state[1]) return false;
        int wanted = top + state[1] - state[0];
        padded.put(view, new int[] { top, wanted });
        if (view.getPaddingTop() != wanted || view.getPaddingLeft() != left
                || view.getPaddingRight() != right || view.getPaddingBottom() != bottom) {
            view.setPadding(left, wanted, right, bottom);
        }
        return true;
    }

    private void restore(View view) {
        View target = view instanceof ScrollView && ((ScrollView) view).getChildCount() == 1
            ? ((ScrollView) view).getChildAt(0) : view;
        int[] state = padded.remove(target);
        if (state != null && target.getPaddingTop() == state[1]) {
            target.setPadding(target.getPaddingLeft(), state[0], target.getPaddingRight(), target.getPaddingBottom());
        }
    }
}
