package app.southstar21.extension.pinterest.bar;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import app.southstar21.extension.pinterest.Res;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * How much room Pinterest's pages keep free at their end. Most ask the bar for its height. Some lists
 * (search results, notifications, boards) have one of the bar's heights built in instead, and those get
 * the floating bar's in its place.
 */
public final class ListRoom {
    /** The offset view at the end of some lists, whose height Pinterest writes out: sema_space_1600. */
    private static final int OFFSET_DP = 64;

    /** What the floating bar takes at the bottom, in px. 0 until there is one: pages keep Pinterest's own. */
    private static int room;
    /** The heights that stand for the bar, in px, and the density they are for: the display size can change. */
    private static int[] barHeights;
    private static float heightsFor;
    /** Lists that were given one of those, with which. */
    private static final Map<View, Integer> lists = new WeakHashMap<>();

    /** Empty views that end a page, over the bar, and the height Pinterest gave them. */
    private static final Map<View, Integer> ends = new WeakHashMap<>();
    /** Their ids: the one at the end of the analytics pages, and the creator hub's. */
    private static final String[] ENDS = {"bottom_nav_offset", "creator_hub_bottom_nav_bar_space"};
    /** Lists with the bar's height written in their layout, so nothing sets it: suggested people, and who one follows. */
    private static final String[] PADDED = {"pymk_suggested_tab_recycler", "content_pager_vw"};

    private ListRoom() {
    }

    /** {@code px} is taken now. True if that's news. */
    static boolean set(int px) {
        if (px == room) return false;
        room = px;
        for (Map.Entry<View, Integer> one : new ArrayList<>(lists.entrySet())) {
            View list = one.getKey();
            if (list == null) continue;
            int bottom = raised(one.getValue(), px);
            if (px > 0) showUnderBar(list);
            if (list.getPaddingBottom() == bottom) continue;
            list.setPaddingRelative(list.getPaddingStart(), list.getPaddingTop(), list.getPaddingEnd(), bottom);
        }
        for (View end : new ArrayList<>(ends.keySet())) if (end != null) raiseEnd(end);
        return true;
    }

    /** A page has its views: what in them stands for the bar gets the floating bar's room. */
    public static void onPageCreated(View page) {
        for (String name : ENDS) {
            View end = Res.find(page, name);
            if (end == null || ends.containsKey(end) || end.getLayoutParams() == null) continue;
            int height = end.getLayoutParams().height;
            // Only a height of its own can stand for the bar.
            if (height <= 0) continue;
            ends.put(end, height);
            raiseEnd(end);
        }
        for (String name : PADDED) {
            View list = Res.find(page, name);
            if (list == null || lists.containsKey(list)) continue;
            int bottom = list.getPaddingBottom();
            if (!isBarHeight(bottom, barHeights(list.getContext()))) continue;
            setPadding(list, list.getPaddingStart(), list.getPaddingTop(), list.getPaddingEnd(), bottom);
        }
    }

    private static void raiseEnd(View end) {
        Integer own = ends.get(end);
        ViewGroup.LayoutParams lp = end.getLayoutParams();
        if (own == null || lp == null) return;
        int height = raised(own, room);
        if (lp.height == height) return;
        lp.height = height;
        end.setLayoutParams(lp);
    }

    /**
     * A board's banner stands {@code gap} over the screen's end while Pinterest's bar is away. Ours may still
     * be there then, so the banner always stands that much over ours.
     */
    public static float bannerGap(float gap) {
        return bannerGap(gap, room);
    }

    /** With Pinterest's bar there it stands {@code height} more up, which ours has in the gap already. */
    public static float bannerBar(float height) {
        return bannerBar(height, room);
    }

    static float bannerGap(float gap, int room) {
        return room == 0 ? gap : room + gap;
    }

    static float bannerBar(float height, int room) {
        return room == 0 ? height : Math.max(0f, height - room);
    }

    /** What pages get to hear when they ask for the bar's height: ours, plus what an upload over it adds. */
    static int reserved(int barHeight, int upload) {
        return room == 0 || barHeight <= 0 ? barHeight : room + upload;
    }

    /** In place of a list setting its padding itself. */
    public static void setPadding(View list, int start, int top, int end, int bottom) {
        if (isBarHeight(bottom, barHeights(list.getContext()))) {
            lists.put(list, bottom);
            if (room > 0) showUnderBar(list);
            bottom = raised(bottom, room);
        } else {
            lists.remove(list);
        }
        list.setPaddingRelative(start, top, end, bottom);
    }

    /** The end of the list goes on under the glass. */
    private static void showUnderBar(View list) {
        if (list instanceof ViewGroup) ((ViewGroup) list).setClipToPadding(false);
    }

    static int raised(int bottom, int room) {
        return Math.max(bottom, room);
    }

    /** A px either way: Pinterest rounds some and cuts others. */
    static boolean isBarHeight(int px, int[] heights) {
        for (int height : heights) if (height > 0 && Math.abs(px - height) <= 1) return true;
        return false;
    }

    private static int[] barHeights(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        if (barHeights != null && heightsFor == density) return barHeights;
        heightsFor = density;
        int floating = dimen(context, "floating_nav_bottom_bar_height");
        int gap = dimen(context, "floating_nav_bottom_screen_offset");
        return barHeights = new int[]{dimen(context, "bottom_nav_height"), floating, floating > 0 ? floating + gap : 0,
                Math.round(OFFSET_DP * density)};
    }

    private static int dimen(Context context, String name) {
        int id = Res.id(context, name, "dimen");
        return id == 0 ? 0 : context.getResources().getDimensionPixelSize(id);
    }
}
