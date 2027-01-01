package app.template.extension.zalo.modernui;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;

import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * Lets the chat's message list draw past its edges: behind the floating header at the top and behind the floating
 * composer at the bottom. The list is not moved (banners, the sticky date, jump buttons and the saved scroll position
 * all depend on its place): it lays out extra rows beyond an edge ({@link #extraSpace}) and its clip is extended.
 *
 * <p>One per list, shared by both sides; each sets its own amount and 0 turns it off. With both off the list and the
 * frame are as Zalo has them.
 */
final class ListBleed {
    private static final String TAG = "ListBleed";
    private static final int TAG_KEY = 0x7E4E5A32;

    /** Extra rows above and below the list, in px, by layout manager. Main thread only. */
    private static final Map<Object, int[]> EXTRA_SPACE = new WeakHashMap<>();

    private final ViewGroup frame;
    private final ViewGroup list;
    private final int overScrollMode;
    private final int dateId;
    private final int pinnedId;
    private final Rect clip = new Rect();
    private final Rect dateClip = new Rect();
    private int top;
    private int bottom;
    private boolean on;

    private ListBleed(ViewGroup frame, ViewGroup list) {
        this.frame = frame;
        this.list = list;
        overScrollMode = list.getOverScrollMode();
        dateId = id("chat_layout_floating_date_view");
        pinnedId = id("chat_layout_group_topic");
    }

    /** {@code list} is a ViewGroup child of {@code frame}. */
    static ListBleed of(ViewGroup frame, View list) {
        Object existing = list.getTag(TAG_KEY);
        if (existing instanceof ListBleed) return (ListBleed) existing;
        ListBleed bleed = new ListBleed(frame, (ViewGroup) list);
        list.setTag(TAG_KEY, bleed);
        return bleed;
    }

    /** {@code calculateExtraLayoutSpace} of the chat list: rows beyond its edges stay laid out. */
    static void extraSpace(Object layoutManager, int[] extra) {
        if (EXTRA_SPACE.isEmpty()) return;
        int[] space = EXTRA_SPACE.get(layoutManager);
        if (space == null) return;
        extra[0] = Math.max(extra[0], space[0]);
        extra[1] = Math.max(extra[1], space[1]);
    }

    /** {@code space}: how far above itself the list draws (up to the top of the frame), with rows laid out for it. */
    void top(int space) {
        top = Math.max(0, space);
        apply();
    }

    /** {@code space}: how far below itself the list draws (down to the bottom of the frame), 0 for not at all. */
    void bottom(int space) {
        bottom = Math.max(0, space);
        apply();
    }

    private void apply() {
        if (top == 0 && bottom == 0) {
            if (!on) return;
            on = false;
            frame.setClipChildren(true);
            list.setClipChildren(true);
            list.setClipBounds(null);
            list.setOverScrollMode(overScrollMode);
            View date = child(dateId);
            if (date != null) date.setClipBounds(null);
            setExtraSpace();
            return;
        }
        on = true;
        frame.setClipChildren(false);
        // Otherwise a row is not drawn at all while it lies entirely beyond the list's edge.
        list.setClipChildren(false);
        // The stretch at the end of a scroll draws the list through a layer of its own size, without those rows.
        list.setOverScrollMode(View.OVER_SCROLL_NEVER);
        clip.set(0, top > 0 ? -list.getTop() : 0, list.getWidth(), list.getHeight() + bottom);
        if (!clip.equals(list.getClipBounds())) list.setClipBounds(clip);
        clipDate();
        setExtraSpace();
    }

    /**
     * The sticky date is pushed up out of its own bounds by the next date. Only the frame's clip kept it off the
     * header and the pinned-message bar, so it gets a clip of its own, below that bar.
     */
    private void clipDate() {
        View date = child(dateId);
        if (date == null) return;
        View pinned = child(pinnedId);
        int edge = pinned != null && pinned.getVisibility() == View.VISIBLE ? Math.max(0, pinned.getBottom() - date.getTop()) : 0;
        dateClip.set(0, edge, date.getWidth(), date.getHeight());
        if (!dateClip.equals(date.getClipBounds())) date.setClipBounds(dateClip);
    }

    /** Not findViewById: it would walk the whole chat before every frame. */
    private View child(int id) {
        if (id == 0) return null;
        for (int index = 0; index < frame.getChildCount(); index++) {
            View child = frame.getChildAt(index);
            if (child.getId() == id) return child;
        }
        return null;
    }

    private int id(String name) {
        return frame.getResources().getIdentifier(name, "id", frame.getContext().getPackageName());
    }

    private void setExtraSpace() {
        try {
            Object layoutManager = list.getClass().getMethod("getLayoutManager").invoke(list);
            if (layoutManager == null) return;
            int[] space = EXTRA_SPACE.get(layoutManager);
            if (space == null) {
                if (top == 0 && bottom == 0) return;
                EXTRA_SPACE.put(layoutManager, new int[] { top, bottom });
            } else if (top == 0 && bottom == 0) {
                EXTRA_SPACE.remove(layoutManager);
            } else if (space[0] != top || space[1] != bottom) {
                space[0] = top;
                space[1] = bottom;
            } else {
                return;
            }
            list.requestLayout();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "messages do not scroll behind the floating blocks", failure);
        }
    }
}
