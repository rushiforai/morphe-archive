/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.reels;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

import app.hushgram.extension.instagram.settings.FamilyNames;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.Logger;
import app.hushgram.extension.shared.diagnostics.HookStatus;

/**
 * Swipe through liked reels (#1143): a reel opened from Your activity > Likes swipes on through the
 * reels you liked before it, newest first as Likes shows them, and stops at the last one.
 *
 * <p>Instagram opens a reel tapped in Likes in the Reels viewer with only that reel's id, so the next
 * swipe is a reel Instagram picks. It does that one of two ways: the Likes grid's Bloks open builds a
 * liked viewer (FEED_LIKED) right away, and Your activity's own open, which Likes runs on 458, fetches
 * the reel and builds an activity center viewer (ACTIVITY_CENTER) for the screen the tap came from. The
 * patch hands this class the viewer's builder just before either builds it. When the switch is on and
 * the reel came from Likes, the builder is made again as the viewer Instagram opens a fixed list of
 * reels with (TAGGED_MEDIA_VIEWER, the one a tagged ad's reels open in), on the tapped reel alone.
 * Photos and carousels in Likes open as before, and so does a reel from another Your activity screen.
 *
 * <p>The list viewer asks its pager for a next page as it nears its end, which is empty in Instagram's
 * code. The patch asks {@link #more} there, and {@link LikedPages} has the reels after the tapped one,
 * from Instagram's own request for the posts you liked. Instagram answers a list of reels in an order of
 * its own, so {@link #page} puts each page back in the order it was asked for in.
 *
 * <p>That order is newest first whatever Likes is sorted or filtered by on screen.
 *
 * <p>The patch writes the bridges reading the builder's reel and screen, making the list viewer and the
 * empty page, asking for a page of likes and reading what's in it.
 */
public final class LikedReels {
    /** Counted for each reel opened with the liked reels after it. */
    static final String OPENED = "opened liked reels in order";

    /** Counted for each viewer opened with the grid's reels after the tapped one. */
    static final String FROM_GRID = "opened with the grid's reels";

    /** Counted for each reel left in Instagram's own viewer. */
    static final String FELL_BACK = "fell back";

    /** Counted for each page of reels handed on after the ones a viewer opened with. */
    static final String WENT_ON = "went on through more liked reels";

    /** Counted for each page of reels Instagram answered in another order than your likes'. */
    static final String PUT_IN_ORDER = "put a page in order";

    /** The name of the list viewer, as its pages come in with it. */
    static final String MODULE = "clips_viewer_tagged_media_viewer";

    /** The ids the last liked viewer asked Instagram for, in order. */
    private static volatile List<String> asked = Collections.emptyList();

    /** How long a page waits for reels before the viewer is told to ask again. It holds one of Instagram's threads. */
    private static final long WAIT_MS = 3000;

    /** The type Instagram gives a post that's a reel. */
    static final String REEL = "clips";

    /** How the builder's reel and screen are read and the list viewer made: the bridges, or a test's. */
    private static volatile Function<Object, String> tappedIds = LikedReels::viewerMediaId;
    private static volatile ToIntFunction<Object> screens = LikedReels::otherScreen;
    private static volatile BiFunction<Object, List<String>, Object> viewers = LikedReels::likedViewer;
    private static volatile BiFunction<Object, String, LikedPages.Page> likes = LikedReels::likes;

    private LikedReels() {
    }

    /**
     * Injected where Instagram builds the Reels viewer for a reel opened from Likes, with the viewer's
     * [builder]. The [activity] it opens over and the screen's Bloks [context] aren't needed. Answers a
     * builder of the list viewer on the tapped reel, or [builder] as it was.
     */
    public static Object opened(Object builder, Object activity, Object context) {
        if (builder == null || !Settings.SWIPE_LIKED_REELS.get()) return builder;
        try {
            HookStatus.invoked(FamilyNames.LIKED_REELS_SWIPE);
            if (screens.applyAsInt(builder) != 0) {
                Logger.printDebug(() -> "Liked reels: opened from another Your activity screen, Instagram's viewer opens");
                return builder;
            }
            String tapped = tappedIds.apply(builder);
            if (tapped == null || tapped.isEmpty()) return fellBack(builder, () -> "the tapped reel has no id");
            List<String> first = gridReels(tapped, activity, context);
            Object liked = viewers.apply(builder, first);
            if (liked == null) return fellBack(builder, () -> "the list viewer couldn't be made");
            asked = first;
            BiFunction<Object, String, LikedPages.Page> ask = likes;
            LikedPages.start(first, after -> ask.apply(builder, after));
            HookStatus.counted(FamilyNames.LIKED_REELS_SWIPE, OPENED);
            Logger.printDebug(() -> "Liked reels: opened on the tapped reel with " + (first.size() - 1)
                    + " from the grid after it, asking Instagram for the likes after those");
            return liked;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LIKED_REELS_SWIPE, "liked reels viewer", failure);
            HookStatus.counted(FamilyNames.LIKED_REELS_SWIPE, FELL_BACK);
            return builder;
        }
    }

    /**
     * The tapped reel and the grid's reels after it, read by {@link LikedGrid} from the [activity]'s lists
     * and the Bloks [context], so the swipes go on at once however far down Likes the tap was. The tapped
     * reel alone when the grid can't be read in order, and {@link LikedPages} finds the rest.
     */
    static List<String> gridReels(String tapped, Object activity, Object context) {
        try {
            List<Object> roots = LikedGrid.roots(activity, context);
            if (roots.isEmpty()) return Collections.singletonList(tapped);
            LikedGrid grid = new LikedGrid(tapped, LikedGrid.NODES, LikedGrid.MILLIS);
            LikedGrid.Found found = grid.find(roots);
            if (found == null || found.ids.isEmpty() || !tapped.equals(found.ids.get(0))) {
                Logger.printDebug(() -> "Liked reels: the grid's reels couldn't be read in order (" + grid.missed(roots)
                        + "), the likes request finds them");
                return Collections.singletonList(tapped);
            }
            HookStatus.counted(FamilyNames.LIKED_REELS_SWIPE, FROM_GRID);
            Logger.printDebug(() -> "Liked reels: the grid has " + found.total + " reels, the tapped one at "
                    + (found.start + 1) + ", opening with " + found.ids.size() + " (" + found.where + ")");
            return found.ids;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LIKED_REELS_SWIPE, "liked reels grid", failure);
            return Collections.singletonList(tapped);
        }
    }

    /** The page of your likes [after] asks for, the first when null, or null when Instagram didn't answer. */
    private static LikedPages.Page likes(Object builder, String after) {
        Object answer = likedAnswer(builder, after);
        List<?> posts = answer == null ? null : likedPosts(answer);
        if (posts == null) return null;
        List<String> reels = new ArrayList<>();
        for (Object post : posts) {
            String id = post != null && REEL.equals(productType(post)) ? mediaId(post) : null;
            if (id != null) reels.add(id);
        }
        return new LikedPages.Page(reels, likedAfter(answer));
    }

    private static Object fellBack(Object builder, Supplier<String> why) {
        HookStatus.counted(FamilyNames.LIKED_REELS_SWIPE, FELL_BACK);
        Logger.printDebug(() -> "Liked reels: Instagram's viewer opens, " + why.get());
        return builder;
    }

    /**
     * Injected where the list viewer asks for its next page, with the reels it [opened] with. Answers the
     * next liked reels as the JSON array Instagram asks for reels with, an empty text while they're still
     * loading, or null where Instagram's own end stands.
     */
    public static String more(List<?> opened) {
        try {
            List<String> next = LikedPages.next(opened);
            if (next == null) return null;
            if (next.isEmpty()) return "";
            List<String> all = new ArrayList<>(asked);
            all.addAll(next);
            asked = all;
            HookStatus.counted(FamilyNames.LIKED_REELS_SWIPE, WENT_ON);
            Logger.printDebug(() -> "Liked reels: going on with " + next.size() + " more");
            return new JSONArray(next).toString();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LIKED_REELS_SWIPE, "liked reels next page", failure);
            return null;
        }
    }

    /**
     * What the list viewer's next page is while the liked reels after it are still loading: it waits for
     * them on Instagram's background executor, then answers an empty page with more after it, so the
     * viewer asks again.
     */
    public static Callable<Object> waiting() {
        return () -> {
            LikedPages.await(WAIT_MS);
            return emptyPage();
        };
    }

    /**
     * Injected where every Reels viewer's network callback takes a page, with the viewer's [module] name.
     * Answers the list viewer's liked reels in order, any other reel after them, and [items]
     * itself for another viewer, with no liked reel in it, or already in order.
     */
    public static List<?> page(List<?> items, String module) {
        return page(items, module, item -> {
            Object media = media(item);
            return media == null ? null : mediaId(media);
        });
    }

    static List<?> page(List<?> items, String module, Function<Object, String> ids) {
        if (items == null || !MODULE.equals(module)) return items;
        try {
            List<String> order = asked;
            Map<String, Integer> places = new HashMap<>();
            for (int i = 0; i < order.size(); i++) places.put(SeenReels.key(order.get(i)), i);
            Map<Object, Integer> found = new IdentityHashMap<>();
            for (Object item : items) {
                Integer place = item == null ? null : places.get(SeenReels.key(ids.apply(item)));
                if (place != null) found.put(item, place);
            }
            if (found.isEmpty()) return items;
            List<Object> sorted = new ArrayList<>(items);
            sorted.sort((a, b) -> Integer.compare(found.getOrDefault(a, Integer.MAX_VALUE), found.getOrDefault(b, Integer.MAX_VALUE)));
            boolean moved = !sorted.equals(items);
            if (moved) HookStatus.counted(FamilyNames.LIKED_REELS_SWIPE, PUT_IN_ORDER);
            Logger.printDebug(() -> "Liked reels: a page of " + items.size() + ", " + found.size() + " of the " + order.size()
                    + " asked for so far" + (moved ? ", put in order" : ""));
            return moved ? sorted : items;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LIKED_REELS_SWIPE, "liked reels page", failure);
            return items;
        }
    }

    /** The post a Reels item carries, or null for anything else. The patch writes it. */
    public static Object media(Object item) {
        return null;
    }

    /** The media id of [media], a post. The patch writes it. */
    public static String mediaId(Object media) {
        return null;
    }

    /** The product type of [media], a post, {@link #REEL} for a reel. The patch writes it. */
    public static String productType(Object media) {
        return null;
    }

    /**
     * Asks Instagram, on the session of the viewer [builder] builds, for the page of the posts you liked
     * [after] names, or the first, waits for it and answers it, or null when it failed. Not for the main
     * thread. The patch writes it.
     */
    public static Object likedAnswer(Object builder, String after) {
        return null;
    }

    /** The posts in [answer], a page of them. The patch writes it. */
    public static List<?> likedPosts(Object answer) {
        return null;
    }

    /** What asks for the page after [answer], or null when it's the last. The patch writes it. */
    public static String likedAfter(Object answer) {
        return null;
    }

    /** A page of no reels that says more come after it. The patch writes it. */
    public static Object emptyPage() {
        return null;
    }

    /** The id of the reel the viewer [builder] builds opens on. The patch writes it. */
    public static String viewerMediaId(Object builder) {
        return null;
    }

    /**
     * Not 0 when the viewer [builder] builds opens from a Your activity screen other than Likes, 0 when
     * it opens from Likes or from no such screen. The patch writes it.
     */
    public static int otherScreen(Object builder) {
        return 0;
    }

    /**
     * A new builder of the list viewer (TAGGED_MEDIA_VIEWER) on [builder]'s session and reel, paging
     * through [ids], the first of them the tapped reel. The patch writes it.
     */
    public static Object likedViewer(Object builder, List<String> ids) {
        return null;
    }

    /** Reads with [tappedIds] and makes viewers with [viewers] in place of the bridges, for tests. */
    static void readWith(Function<Object, String> tappedIds, BiFunction<Object, List<String>, Object> viewers) {
        LikedReels.tappedIds = tappedIds;
        LikedReels.viewers = viewers;
    }

    /** Reads the screen a builder opens from with [screens] in place of the bridge, for tests. */
    static void screensWith(ToIntFunction<Object> screens) {
        LikedReels.screens = screens;
    }

    /** Asks for your likes with [likes] in place of the bridges, for tests. */
    static void likesWith(BiFunction<Object, String, LikedPages.Page> likes) {
        LikedReels.likes = likes;
        LikedPages.forget();
    }

    /** Puts the bridges back after {@link #readWith}, {@link #screensWith} and {@link #likesWith}. */
    static void readWithBridges() {
        asked = Collections.emptyList();
        readWith(LikedReels::viewerMediaId, LikedReels::likedViewer);
        screensWith(LikedReels::otherScreen);
        likesWith(LikedReels::likes);
    }
}
