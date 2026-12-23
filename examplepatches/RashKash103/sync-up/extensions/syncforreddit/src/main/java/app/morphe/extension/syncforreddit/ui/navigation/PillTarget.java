package app.morphe.extension.syncforreddit.ui.navigation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.animation.PathInterpolator;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager.widget.ViewPager;

import com.laurencedawson.reddit_sync.ui.fragments.CommentsFragment;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * What the pill moves through on the screen it is on: a feed, a post's comments, or an album.
 *
 * <p>Each is found by walking the window for a view of the right class that is being shown, so
 * the pill follows whatever the screen is doing — a tab switched to the inbox has no feed, and the
 * pill goes. Where two are shown at once, as a tablet shows a feed beside a post, the one under
 * the pill is the one it moves.
 */
public abstract class PillTarget {
    enum Kind { FEED, COMMENTS, ALBUM, VIEWER }

    final Kind kind;
    final View view;

    private PillTarget(Kind kind, View view) {
        this.kind = kind;
        this.view = view;
    }

    /** Whether the arrows run left and right rather than up and down. */
    boolean sideways() {
        return false;
    }

    abstract boolean back();

    abstract boolean forward();

    /** The top, or the first picture. */
    abstract boolean start();

    /** The end, or the last picture. Not every target has one. */
    boolean end() {
        return false;
    }

    boolean hasEnd() {
        return false;
    }

    /** Fetches it again, where the target has a pull to refresh. */
    boolean refresh() {
        SwipeRefreshLayout.j listener = refreshListener(view);
        if (listener == null) {
            return false;
        }
        listener.i0();
        return true;
    }

    boolean canRefresh() {
        return refreshListener(view) != null;
    }

    /** Opens what is at the top: a post's picture, video, or album, or else the post. */
    boolean open() {
        return false;
    }

    boolean canOpen() {
        return false;
    }

    /** Whether the back arrow has anywhere to go, so it can be dimmed where not. */
    boolean canGoBack() {
        return true;
    }

    /** Whether the forward arrow has anywhere to go. */
    boolean canGoForward() {
        return true;
    }

    /** Whether Open would do anything right now, so the button can be dimmed where not. */
    boolean opensNow() {
        return canOpen();
    }

    /** Where it is, such as "2 / 7" in an album, or nothing. */
    @Nullable
    String position() {
        return null;
    }

    // ------------------------------------------------------------------------------------------

    /** Comment fragments as they are shown, with the view each was given. */
    private static final Map<Object, WeakReference<View>> COMMENTS = new WeakHashMap<>();

    static void commentsShown(Object fragment, View view) {
        synchronized (COMMENTS) {
            COMMENTS.put(fragment, new WeakReference<>(view));
        }
    }

    /**
     * The target in line with this point across, or the nearest one, or the largest where no
     * point is given.
     */
    @Nullable
    static PillTarget find(View root, float x, float y, boolean feed, boolean posts,
                           boolean albums) {
        List<View> feeds = new ArrayList<>();
        List<View> pagers = new ArrayList<>();
        collect(root, feeds, pagers);

        List<PillTarget> found = new ArrayList<>();
        if (feed) {
            for (View list : feeds) {
                found.add(new Feed((RecyclerView) list));
            }
        }
        if (posts) {
            synchronized (COMMENTS) {
                for (Map.Entry<Object, WeakReference<View>> entry : COMMENTS.entrySet()) {
                    View shown = entry.getValue().get();
                    if (shown == null || !shown.isShown() || shown.getRootView() != root) {
                        continue;
                    }
                    View list = firstOfClass(shown, "CommentsRecyclerView");
                    if (list != null && list.isShown()) {
                        found.add(new Comments((CommentsFragment) entry.getKey(), list));
                    }
                }
            }
        }
        if (albums) {
            for (View pager : pagers) {
                Album album = new Album((ViewPager) pager);
                // On the grid of every picture as well, which is a page of the same pager after
                // the last picture: leaving it out left the pill with nothing to move through
                // from the grid, and so no way back into the pictures.
                if (album.count() > 1) {
                    found.add(album);
                }
            }
        }
        if (found.isEmpty()) {
            return null;
        }

        // The pane the pill is in line with, or failing that the nearest one across, so a pill
        // left over a tablet's rail moves the feed beside it rather than whichever pane is
        // larger. With no point to go by, the largest.
        PillTarget best = null;
        float bestScore = Float.MAX_VALUE;
        Rect rect = new Rect();
        for (PillTarget target : found) {
            if (!target.view.getGlobalVisibleRect(rect)) {
                continue;
            }
            float score = x >= 0
                    ? (x < rect.left ? rect.left - x : x >= rect.right ? x - rect.right + 1 : 0)
                    : -(float) rect.width() * rect.height();
            if (score < bestScore) {
                bestScore = score;
                best = target;
            }
        }
        return best;
    }

    private static void collect(View view, List<View> feeds, List<View> pagers) {
        if (view.getVisibility() != View.VISIBLE) {
            return;
        }
        String name = view.getClass().getName();
        if (view instanceof RecyclerView && name.endsWith(".PostsRecyclerView")) {
            if (view.isShown() && view.getWidth() > 0 && view.getHeight() > 0) {
                feeds.add(view);
            }
            return;
        }
        // The album's own pager, by name: nothing else in the app uses that subclass, and an
        // ordinary pager elsewhere is not a run of pictures.
        if (view instanceof ViewPager && name.endsWith(".HackyViewPager")) {
            if (view.isShown() && view.getWidth() > 0) {
                pagers.add(view);
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collect(group.getChildAt(i), feeds, pagers);
            }
        }
    }

    /**
     * The kinds of post Sync opens in its viewer when the picture is tapped: a picture, a video
     * or GIF, an Imgur album, and a Reddit gallery. Read off {@code Lc8/e;->h}, which writes
     * {@code sync_type}, and off the cached posts.
     */
    private static boolean opensInViewer(int kind) {
        return kind == 1 || kind == 4 || kind == 6 || kind == 10;
    }

    /** The holder a row of a list was bound through, found by its type in the row's params. */
    @Nullable
    public static tb.a holderOf(View row) {
        Object params = row.getLayoutParams();
        for (Class<?> level = params == null ? null : params.getClass();
             level != null && level != Object.class; level = level.getSuperclass()) {
            for (Field field : level.getDeclaredFields()) {
                if (field.getType() != RecyclerView.c0.class) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object holder = field.get(params);
                    return holder instanceof tb.a ? (tb.a) holder : null;
                } catch (Exception ex) {
                    return null;
                }
            }
        }
        return null;
    }

    /**
     * Opens a row's post the way tapping it does: in the viewer where it is a picture, a video,
     * or an album and {@code media} is asked for, and otherwise its comments.
     */
    public static boolean openPost(tb.a holder, boolean media, boolean postToo) {
        try {
            // A comment's row, here or on a profile, shares the holder's base, and what it is
            // bound to is a comment: only a post's own row may open in the viewer.
            media = media && isPostRow(holder);
            xa.d post = holder.j();
            ya.a feed = callbackOf(holder);
            if (post == null || feed == null) {
                return false;
            }
            if (media && opensInViewer(post.Y0())) {
                feed.k(null, post);
                return true;
            }
            if (postToo) {
                feed.v(post);
                return true;
            }
            return false;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "navigation pill: could not open the post: " + ex);
            return false;
        }
    }

    static boolean isPostRow(tb.a holder) {
        // By what it is not: the post at the head of a thread is drawn by a holder whose name
        // the minifier took, while both comment holders keep theirs.
        String name = holder.getClass().getName();
        return !name.endsWith(".CommentHolder") && !name.endsWith(".PostCommentHolder");
    }

    /**
     * The row's callback, which is protected on the holder: found as the method taking nothing
     * and answering the callback's type, rather than by its name.
     */
    @Nullable
    private static ya.a callbackOf(tb.a holder) throws Exception {
        for (Class<?> level = holder.getClass(); level != null && level != Object.class;
             level = level.getSuperclass()) {
            for (java.lang.reflect.Method method : level.getDeclaredMethods()) {
                if (method.getParameterTypes().length == 0
                        && method.getReturnType() == ya.a.class) {
                    method.setAccessible(true);
                    return (ya.a) method.invoke(holder);
                }
            }
        }
        return null;
    }

    @Nullable
    static View firstOfClass(View view, String simpleName) {
        if (view.getClass().getSimpleName().equals(simpleName)) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = firstOfClass(group.getChildAt(i), simpleName);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * What a pull on the layout around this view calls. Sync wraps its lists in a subclass of
     * its own, so the listener field is found by its type up the class hierarchy, never by name.
     */
    @Nullable
    static SwipeRefreshLayout.j refreshListener(View view) {
        for (View at = view; at != null;
             at = at.getParent() instanceof View ? (View) at.getParent() : null) {
            if (!(at instanceof SwipeRefreshLayout)) {
                continue;
            }
            for (Class<?> level = at.getClass(); level != null && level != Object.class;
                 level = level.getSuperclass()) {
                for (Field field : level.getDeclaredFields()) {
                    if (field.getType() != SwipeRefreshLayout.j.class) {
                        continue;
                    }
                    try {
                        field.setAccessible(true);
                        Object listener = field.get(at);
                        if (listener instanceof SwipeRefreshLayout.j) {
                            return (SwipeRefreshLayout.j) listener;
                        }
                    } catch (Exception ignored) {
                        // Not readable; look further up.
                    }
                }
            }
            return null;
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------

    /**
     * A feed, moved a post at a time by scrolling its list until the next post's top is at the
     * top of the list. Works the same for one column and several, and across or down, since it
     * only ever asks where the laid-out rows are.
     */
    static final class Feed extends PillTarget {
        private static final Map<View, ValueAnimator> moving = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

        /** How long a move that reached the end of the loaded posts waits for more. */
        private static final long WAIT_FOR_POSTS_MS = 4000;

        /** How far off a post may land after a tall one and still be lined up afterwards. */
        private static final int NEAR_DP = 64;

        /** How much room is left above a post brought to the top. */
        private static final int GAP_DP = 8;

        /** The most of a move one frame may stand for: a frame at 60 Hz, and a little more. */
        private static final long MOST_PER_FRAME_MS = 20;

        /**
         * Lists found to have nothing above them that collapses, so that being at the top of
         * one is not taken for a header still to be put away.
         */
        private static final Map<View, Boolean> NO_HEADER = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

        /**
         * Where each list is scrolled to with its first post at the top, learnt as the first
         * step down lands there or as Up finds nothing above it.
         */
        private static final Map<View, Integer> FIRST_AT = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

        private final RecyclerView list;

        Feed(RecyclerView list) {
            super(Kind.FEED, list);
            this.list = list;
        }

        @Override
        boolean sideways() {
            return !list.canScrollVertically(1) && !list.canScrollVertically(-1)
                    && (list.canScrollHorizontally(1) || list.canScrollHorizontally(-1));
        }

        @Override
        boolean forward() {
            return thenOpenBeside(step(true));
        }

        @Override
        boolean back() {
            return thenOpenBeside(step(false));
        }

        /**
         * With the feed and a post side by side, a step through the feed is a step through the
         * posts: once the move has landed, the post it landed on is opened in the pane beside,
         * as tapping it would. A picture post opens its comments there rather than the viewer,
         * since what is being read through is the posts.
         */
        private boolean thenOpenBeside(boolean moved) {
            if (!moved || !besideAPost()) return moved;
            ValueAnimator running = moving.get(list);
            Runnable open = () -> {
                View row = currentRow();
                tb.a holder = row == null ? null : holderOf(row);
                if (holder != null) openPost(holder, false, true);
            };
            if (running != null && running.isRunning()) {
                running.addListener(new android.animation.AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(android.animation.Animator animation) {
                        // Another press settles this move by taking it off the list before
                        // ending it; that press opens where it lands, so this one does not.
                        if (moving.get(list) == animation) open.run();
                    }
                });
            } else {
                list.post(open);
            }
            return true;
        }

        /** Whether a post's pane is showing beside this feed, as in tablet mode's two panes. */
        private boolean besideAPost() {
            try {
                android.content.Context context = list.getContext();
                int id = context.getResources().getIdentifier("second_pane", "id",
                        context.getPackageName());
                if (id == 0) return false;
                View pane = list.getRootView().findViewById(id);
                return pane != null && pane.isShown() && pane.getWidth() > 0;
            } catch (Throwable ex) {
                return false;
            }
        }

        @Override
        boolean start() {
            settle();
            RecyclerView.p manager = list.r0();
            if (manager == null) {
                return false;
            }
            manager.D1(0);
            openHeader();
            return true;
        }

        @Override
        boolean canOpen() {
            return true;
        }

        /** The post at the top, as the arrows leave it: a picture opens in the viewer. */
        @Override
        boolean open() {
            settle();
            View row = currentRow();
            tb.a holder = row == null ? null : holderOf(row);
            return holder != null && openPost(holder, true, true);
        }

        /**
         * The row the arrows have brought to the top: the first row still mostly showing, so a
         * row scrolled nearly out of sight gives way to the one below it.
         */
        @Nullable
        private View currentRow() {
            int edge = line(false);
            View best = null;
            int bestTop = Integer.MAX_VALUE;
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE || child.getHeight() == 0) {
                    continue;
                }
                int showing = child.getBottom() - Math.max(child.getTop(), edge);
                boolean mostly = showing >= child.getHeight() / 2
                        || showing >= (list.getHeight() - edge) / 2;
                if (mostly && child.getTop() < bestTop) {
                    bestTop = child.getTop();
                    best = child;
                }
            }
            return best;
        }

        /** Finishes a move still under way, so the next one starts from where it was going. */
        private void settle() {
            ValueAnimator running = moving.remove(list);
            if (running != null && running.isRunning()) {
                running.end();
            }
        }

        @Override
        boolean canGoBack() {
            return sideways() ? list.canScrollHorizontally(-1)
                    : list.canScrollVertically(-1) && !atFirst();
        }

        @Override
        boolean canGoForward() {
            return sideways() ? list.canScrollHorizontally(1)
                    : list.canScrollVertically(1) || headerToGo();
        }

        /**
         * The room left above a post brought to the top, so it does not sit hard against the
         * status bar or the top of the list.
         */
        private int gap() {
            return Math.round(GAP_DP * list.getResources().getDisplayMetrics().density);
        }

        private int slack() {
            return Math.round(2 * list.getResources().getDisplayMetrics().density);
        }

        private int windowTop() {
            int[] at = new int[2];
            list.getLocationInWindow(at);
            return at[1];
        }

        @SuppressWarnings("deprecation")
        private int statusLine() {
            WindowInsets insets = list.getRootWindowInsets();
            return insets == null ? 0 : insets.getStableInsetTop();
        }

        /** At the very top, with a header still taking room above the list. */
        private boolean headerToGo() {
            return !list.canScrollVertically(-1) && !NO_HEADER.containsKey(list)
                    && windowTop() > statusLine() + slack();
        }

        /** Whether the first post is at the top, where Up has nowhere further to go. */
        private boolean atFirst() {
            Integer first = FIRST_AT.get(list);
            return first != null && list.computeVerticalScrollOffset() <= first + slack();
        }

        private boolean step(boolean forward) {
            settle();
            boolean across = sideways();
            if (!across) {
                return forward ? down() : up();
            }
            int direction = forward ? 1 : -1;
            if (across ? !list.canScrollHorizontally(direction)
                    : !list.canScrollVertically(direction)) {
                return false;
            }
            int edge = line(across);
            int slack = Math.round(2 * list.getResources().getDisplayMetrics().density);

            View target = forward ? nextRow(across, edge, slack)
                    : previousRow(across, edge, slack);
            if (target == null && !forward) {
                // The row above is not laid out until the list moves towards it, and a single
                // pixel is enough to bring it in. Nobody sees a pixel.
                if (across) {
                    list.scrollBy(-1, 0);
                } else {
                    list.scrollBy(0, -1);
                }
                target = previousRow(across, edge, slack);
            }
            if (target != null) {
                chase(target, across);
                return true;
            }
            // One row taller than the list: go on to its end, or a page at most.
            int furthest = Integer.MIN_VALUE;
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                furthest = Math.max(furthest, across ? child.getRight() : child.getBottom());
            }
            int page = (across ? list.getWidth() : list.getHeight()) - edge;
            int distance = furthest > edge + slack ? Math.min(furthest - edge, page) : page;
            if (!forward) {
                distance = -page;
            }
            if (distance == 0) {
                return false;
            }
            animate(distance, across);
            return true;
        }

        /**
         * The next post, measured on the screen rather than in the list: from the very top that
         * is the first post, which is already at the top of the list but has the header still
         * above it, so one press puts the header away and leaves the first post at the top.
         */
        private boolean down() {
            boolean header = headerToGo();
            if (!list.canScrollVertically(1) && !header) {
                return false;
            }
            int slack = slack();
            int edge = line(false);
            int top = windowTop();
            int status = statusLine() + gap();
            View target = null;
            int targetTop = Integer.MAX_VALUE;
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                if (child.getVisibility() == View.GONE) {
                    continue;
                }
                int onScreen = top + child.getTop();
                boolean below = child.getTop() > edge + slack || header;
                if (onScreen > status + slack && below && onScreen < targetTop) {
                    targetTop = onScreen;
                    target = child;
                }
            }
            if (target != null) {
                chaseDown(target, header, 0);
                return true;
            }
            // A post taller than the screen: the next one is not laid out yet, so the move is
            // aimed at this one's bottom edge, and the space between posts, instead. A page at
            // a time used to leave it halfway down a tall picture.
            View tallest = null;
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                if (child.getVisibility() != View.GONE
                        && (tallest == null || child.getBottom() > tallest.getBottom())) {
                    tallest = child;
                }
            }
            if (tallest != null && tallest.getBottom() > edge + slack) {
                chaseDown(tallest, false, tallest.getHeight() + between());
                return true;
            }
            animate(list.getHeight() - edge, false);
            return true;
        }

        /** The space Sync leaves between posts, read off two laid out side by side. */
        private int between() {
            int least = Integer.MAX_VALUE;
            for (int i = 0; i < list.getChildCount(); i++) {
                View one = list.getChildAt(i);
                for (int j = 0; j < list.getChildCount(); j++) {
                    int space = list.getChildAt(j).getTop() - one.getBottom();
                    if (i != j && space >= 0 && space < least) {
                        least = space;
                    }
                }
            }
            return least == Integer.MAX_VALUE ? 0 : least;
        }

        /**
         * The post above, moving the list alone. The header and the bottom bar stay where they
         * are, so going back up a few posts does not bring them back as a finger would, and at
         * the top of the feed it stops: only Top and Refresh open the header again.
         */
        private boolean up() {
            if (!list.canScrollVertically(-1)) {
                return false;
            }
            int slack = slack();
            int edge = line(false);
            View target = previousRow(false, edge, slack);
            if (target == null) {
                // The row above is not laid out until the list moves towards it, and a single
                // pixel is enough to bring it in. Nobody sees a pixel.
                list.scrollBy(0, -1);
                target = previousRow(false, edge, slack);
            }
            if (target == null) {
                // Nothing above even then: this is the first post. What is left above it is a
                // subreddit banner's room, which is the header's to show, not the arrow's.
                list.scrollBy(0, 1);
                FIRST_AT.put(list, list.computeVerticalScrollOffset());
                return false;
            }
            chase(target, false);
            return true;
        }

        /**
         * Brings a row up to just below the status bar, the header taking its share of each
         * step first as it does under a finger and the list the rest. The list never moves the
         * row past the top of the list itself, so where a bar stays put above the list the row
         * stops under the bar.
         */
        /**
         * @param past How far below the row's top the point brought up is: nought for the row
         *             itself, or its height and the space after it for the post that follows a
         *             row too tall for that one to be laid out yet.
         */
        private void chaseDown(View row, boolean fromTop, int past) {
            int status = statusLine() + gap();
            int first = windowTop() + row.getTop() + past - status;
            int[] taken = {0};
            boolean nested = list.startNestedScroll(View.SCROLL_AXIS_VERTICAL);
            glide(durationFor(first), new Glide() {
                float before = 0f;

                final Remaining remaining = new Remaining();

                @Override
                public void at(float now) {
                    float share = before >= 1f ? 1f : (now - before) / (1f - before);
                    before = now;
                    int left = remaining.of(row, windowTop() + row.getTop() + past - status,
                            false);
                    int by = now >= 1f ? left : Math.round(left * share);
                    if (by <= 0) {
                        return;
                    }
                    int[] consumed = new int[2];
                    if (nested) {
                        list.dispatchNestedPreScroll(0, by, consumed, null);
                        taken[0] += consumed[1];
                    }
                    int rest = row.getParent() == list
                            ? Math.min(by - consumed[1],
                                    Math.max(0, row.getTop() + past - line(false)))
                            : by - consumed[1];
                    if (rest > 0) {
                        list.scrollBy(0, rest);
                    }
                }

                @Override
                public void done() {
                    if (nested) {
                        list.stopNestedScroll();
                    }
                    settled(list);
                    if (past == 0) {
                        finishWhenLoaded(row, status);
                    } else {
                        lineUpNext(status);
                    }
                    if (fromTop) {
                        FIRST_AT.put(list, list.computeVerticalScrollOffset());
                    }
                    if (fromTop && taken[0] == 0) {
                        // Nothing above this list collapses: the top of it is the top.
                        NO_HEADER.put(list, Boolean.TRUE);
                    }
                }
            });
        }

        /**
         * After going past a post too tall to see the next one from, the next is laid out at
         * last: where the space between posts could not be read, it lands a little off, and is
         * brought the rest of the way.
         */
        private void lineUpNext(int status) {
            int top = windowTop();
            int near = Math.round(NEAR_DP * list.getResources().getDisplayMetrics().density);
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                int off = top + child.getTop() - status;
                if (child.getVisibility() != View.GONE && Math.abs(off) > slack()
                        && Math.abs(off) < near && off > 0) {
                    chaseDown(child, false, 0);
                    return;
                }
            }
        }

        /**
         * Finishes a move that ran into the end of what the feed has loaded. Sync adds posts as
         * the list nears its end, and until they arrive the list cannot go further, so a press
         * stopped part of the way and a second press was needed. Measured on a cold start: three
         * posts loaded, the move stopped 23 px into a 659 px step, and the next posts arrived
         * about a second later. It waits for them, for a few seconds at most, and goes on.
         */
        private void finishWhenLoaded(View row, int status) {
            if (row.getParent() != list || list.canScrollVertically(1)
                    || windowTop() + row.getTop() - status <= slack()) {
                return;
            }
            long until = android.os.SystemClock.uptimeMillis() + WAIT_FOR_POSTS_MS;
            Runnable[] check = new Runnable[1];
            check[0] = () -> {
                if (row.getParent() != list || windowTop() + row.getTop() - status <= slack()) {
                    return;
                }
                if (list.canScrollVertically(1)) {
                    chaseDown(row, false, 0);
                } else if (android.os.SystemClock.uptimeMillis() < until) {
                    list.postDelayed(check[0], 100);
                }
            };
            list.postDelayed(check[0], 100);
        }

        /**
         * Where a row counts as at the top, in the list's own terms: the top of the list, below
         * any padding it clips to, and below the status bar where the list runs under it, as it
         * does once Sync's header has collapsed away.
         */
        @SuppressWarnings("deprecation")
        private int line(boolean across) {
            if (across) {
                return list.getClipToPadding() ? list.getPaddingLeft() : 0;
            }
            // Padding the list does not clip to scrolls away with the posts, as the room a
            // subreddit's banner asks for does, so it is only the top where the list clips.
            int line = list.getClipToPadding() ? list.getPaddingTop() : 0;
            WindowInsets insets = list.getRootWindowInsets();
            if (insets != null) {
                int[] at = new int[2];
                list.getLocationInWindow(at);
                line = Math.max(line, insets.getStableInsetTop() - at[1]);
            }
            return line + gap();
        }

        private static int start(View row, boolean across) {
            return across ? row.getLeft() : row.getTop();
        }

        /** The nearest row starting below the top. */
        @Nullable
        private View nextRow(boolean across, int edge, int slack) {
            View best = null;
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                if (child.getVisibility() == View.GONE) {
                    continue;
                }
                int start = start(child, across);
                if (start > edge + slack && (best == null || start < start(best, across))) {
                    best = child;
                }
            }
            return best;
        }

        /** The nearest row starting above the top. */
        @Nullable
        private View previousRow(boolean across, int edge, int slack) {
            View best = null;
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                if (child.getVisibility() == View.GONE) {
                    continue;
                }
                int start = start(child, across);
                if (start < edge - slack && (best == null || start > start(best, across))) {
                    best = child;
                }
            }
            return best;
        }

        /**
         * Brings a row to the top over a short animation, working out what is left on every
         * frame rather than once, so a row rebound on the way is still carried to the top. Only
         * the list moves: the header and the bottom bar stay as they are.
         */
        private void chase(View row, boolean across) {
            glide(durationFor(start(row, across) - line(across)), new Glide() {
                float before = 0f;

                final Remaining remaining = new Remaining();

                @Override
                public void at(float now) {
                    float share = before >= 1f ? 1f : (now - before) / (1f - before);
                    before = now;
                    int left = remaining.of(row, start(row, across) - line(across), across);
                    int by = now >= 1f ? left : Math.round(left * share);
                    // The list alone, so the header and the bottom bar stay where they are.
                    move(by, across, false);
                }
            });
        }

        private void animate(int distance, boolean across) {
            boolean nested = !across && list.startNestedScroll(View.SCROLL_AXIS_VERTICAL);
            glide(durationFor(distance), new Glide() {
                int done = 0;

                @Override
                public void at(float now) {
                    int value = Math.round(distance * now);
                    int by = value - done;
                    done = value;
                    move(by, across, nested);
                }

                @Override
                public void done() {
                    if (nested) {
                        list.stopNestedScroll();
                    }
                    settled(list);
                }
            });
        }

        /**
         * Tells Sync the feed has come to rest, as a finger lifting does, so the post the pill
         * moved to starts its preview. Sync does this when the list's scroll state returns to
         * rest, which moving it by hand never sets. Again a moment later, for a move that goes
         * on to line the post up.
         */
        private void settled(View list) {
            Runnable look = () -> {
                if (list instanceof com.laurencedawson.reddit_sync.ui.views.recycler.PostsRecyclerView) {
                    try {
                        ((com.laurencedawson.reddit_sync.ui.views.recycler.PostsRecyclerView) list).p2();
                    } catch (Throwable ignored) {
                        // Only the preview is lost.
                    }
                }
            };
            list.post(look);
            list.postDelayed(look, 400);
        }

        private void move(int by, boolean across, boolean nested) {
            if (by == 0) {
                return;
            }
            if (across) {
                list.scrollBy(by, 0);
            } else if (nested) {
                scrollWithHeader(by);
            } else {
                list.scrollBy(0, by);
            }
        }

        /**
         * How far a row has still to go, and what it had still to go once the row is gone. A
         * feed rebinds a row now and then while it moves, as Cards does for a video starting,
         * and the row the move was aimed at is then no longer in the list; the move used to
         * stop there, a third of the way. What it had left is carried on instead, less however
         * far the list and the header have moved since.
         */
        private final class Remaining {
            int left;
            int offset;
            int top;
            boolean known;

            int of(View row, int measured, boolean across) {
                int offsetNow = across ? list.computeHorizontalScrollOffset()
                        : list.computeVerticalScrollOffset();
                int topNow = windowTop();
                if (row.getParent() == list) {
                    left = measured;
                } else if (known) {
                    left -= (offsetNow - offset) + (across ? 0 : top - topNow);
                }
                offset = offsetNow;
                top = topNow;
                known = true;
                return left;
            }
        }

        private long durationFor(int distance) {
            int span = Math.max(1, list.getHeight());
            return Math.max(220, Math.min(420, 220 + 200L * Math.abs(distance) / span));
        }

        /** What a glide does on each frame, given how far along its curve it is. */
        private abstract static class Glide {
            abstract void at(float now);

            void done() {}
        }

        /**
         * Runs a move over the given time, a frame at a time, never letting a frame stand for
         * more than one frame's worth of it. A slow frame, which Slides makes laying out its
         * tall posts, then delays the move instead of skipping a stretch of it: timed by the
         * clock alone, the first frame after a stall of a third of a second carried the whole
         * step, and the post jumped instead of gliding.
         */
        private void glide(long duration, Glide glide) {
            ValueAnimator ticker = ValueAnimator.ofFloat(0f, 1f);
            ticker.setDuration(Math.max(duration * 10, 3000));
            ticker.setInterpolator(new android.view.animation.LinearInterpolator());
            PathInterpolator curve = new PathInterpolator(0.2f, 0f, 0f, 1f);
            long[] clock = {0, -1};
            boolean[] finished = {false};
            ticker.addUpdateListener(animation -> {
                if (finished[0]) {
                    return;
                }
                long real = animation.getCurrentPlayTime();
                long since = clock[1] < 0 ? 0 : real - clock[1];
                clock[1] = real;
                clock[0] += Math.min(since, MOST_PER_FRAME_MS);
                float raw = Math.min(1f, clock[0] / (float) duration);
                if (raw >= 1f) {
                    finished[0] = true;
                    glide.at(1f);
                    animation.end();
                } else {
                    glide.at(curve.getInterpolation(raw));
                }
            });
            ticker.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (!finished[0]) {
                        // Ended early, as when another step starts: go the rest at once.
                        finished[0] = true;
                        glide.at(1f);
                    }
                    glide.done();
                }
            });
            moving.put(list, ticker);
            ticker.start();
        }

        /**
         * Scrolls as a finger would, so the header above the feed collapses on the way down and
         * comes back at the top. The list's parent is told about each step before and after the
         * list moves, through the nested scrolling calls a drag makes, takes what it wants for
         * the header, and the list moves the rest, exactly as under a finger.
         */
        private void scrollWithHeader(int by) {
            int[] consumed = new int[2];
            list.dispatchNestedPreScroll(0, by, consumed, null);
            int rest = by - consumed[1];
            int before = list.computeVerticalScrollOffset();
            if (rest != 0) {
                list.scrollBy(0, rest);
            }
            int moved = list.computeVerticalScrollOffset() - before;
            int left = rest - moved;
            if (left < 0) {
                // What the list could not take at the top is the header's to open into.
                expandBy(left);
            }
        }

        /**
         * Hands the header room to open into, past the pull to refresh. The list's own parent is
         * Sync's refresh layout, which takes whatever a list at the top cannot as a pull, and a
         * pull far enough refreshes the feed: so the layout itself asks the screen around it,
         * which only the header answers.
         */
        private void expandBy(int dy) {
            // A pixel of it reported as taken, so a bar that hides on scrolling, which only
            // reads what was taken, comes back up as it does under a finger.
            int taken = dy < 0 ? -1 : 0;
            View host = refreshLayout();
            if (host == null) {
                list.dispatchNestedScroll(0, taken, 0, dy - taken, null);
                return;
            }
            if (host.startNestedScroll(View.SCROLL_AXIS_VERTICAL)) {
                host.dispatchNestedScroll(0, taken, 0, dy - taken, null);
                host.stopNestedScroll();
            }
        }

        @Nullable
        private View refreshLayout() {
            for (android.view.ViewParent at = list.getParent(); at instanceof View;
                 at = at.getParent()) {
                if (at instanceof SwipeRefreshLayout) {
                    return (View) at;
                }
            }
            return null;
        }

        /** Opens the header again, as a fling to the top does. */
        private void openHeader() {
            expandBy(-Math.max(1, list.getHeight()));
        }
    }

    /**
     * A post's comments, moved by Sync's own comment navigation, so the arrows follow whichever
     * navigation mode the reader chose, as Sync's own buttons and the volume keys do.
     */
    static final class Comments extends PillTarget {
        private final CommentsFragment fragment;

        /**
         * The post at the head of the thread: its picture, video, or album, if it has one. The
         * thread's own header row is not bound to the post the way a feed's rows are, so the
         * post is asked of the thread, and opened the way a small card opens its picture.
         */
        @Override
        boolean open() {
            try {
                xa.d post = post();
                if (post == null || !opensInViewer(post.Y0())) {
                    return false;
                }
                return y7.b.d(view.getContext(), null, post);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "navigation pill: could not open the post's media: " + ex);
                return false;
            }
        }

        @Override
        boolean canOpen() {
            return true;
        }

        @Override
        boolean opensNow() {
            try {
                xa.d post = post();
                return post != null && opensInViewer(post.Y0());
            } catch (Throwable ex) {
                return false;
            }
        }

        @Nullable
        private xa.d post() {
            ya.c thread = fragment.A3();
            return thread == null ? null : thread.e0();
        }

        Comments(CommentsFragment fragment, View list) {
            super(Kind.COMMENTS, list);
            this.fragment = fragment;
        }

        @Override
        boolean forward() {
            fragment.onNextClicked();
            return true;
        }

        @Override
        boolean back() {
            fragment.onPreviousClicked();
            return true;
        }

        @Override
        boolean start() {
            return fragment.previousLongPressed();
        }

        @Override
        boolean end() {
            return fragment.nextLongPressed();
        }

        @Override
        boolean hasEnd() {
            return true;
        }
    }

    /**
     * An album's pictures, a page at a time.
     *
     * <p>Sync's pager holds one page more than there are pictures, where there is more than one:
     * the last is the grid of all of them, which its own grid button opens. So the pictures are
     * counted without it, and the last picture is the one before it.
     */
    static final class Album extends PillTarget {
        final ViewPager pager;

        Album(ViewPager pager) {
            super(Kind.ALBUM, pager);
            this.pager = pager;
        }

        /** How many pictures, leaving out the grid. */
        int count() {
            try {
                int pages = pager.q() == null ? 0 : pager.q().c();
                return pages > 2 ? pages - 1 : pages;
            } catch (Throwable ex) {
                Logger.printInfo(() -> "navigation pill: could not count the album: " + ex);
                return 0;
            }
        }

        @Override
        boolean sideways() {
            return true;
        }

        @Override
        boolean canGoBack() {
            return pager.t() > 0;
        }

        @Override
        boolean canGoForward() {
            return pager.t() < count() - 1;
        }

        @Override
        boolean forward() {
            return go(pager.t() + 1);
        }

        @Override
        boolean back() {
            return go(pager.t() - 1);
        }

        @Override
        boolean start() {
            return go(0);
        }

        @Override
        boolean end() {
            return go(count() - 1);
        }

        @Override
        boolean hasEnd() {
            return true;
        }

        @Override
        boolean canRefresh() {
            return false;
        }

        private boolean go(int page) {
            int count = count();
            if (page < 0 || page >= count || page == pager.t()) {
                return false;
            }
            pager.S(page, true);
            return true;
        }

        @Override
        String position() {
            int count = count();
            if (count <= 0) return null;
            // The grid, where every picture is.
            if (pager.t() >= count) return "All";
            return (pager.t() + 1) + " / " + count;
        }
    }

    /** A single picture or video, which has nothing to move through and only a way out. */
    static final class Viewer extends PillTarget {
        Viewer(View root) {
            super(Kind.VIEWER, root);
        }

        @Override
        boolean back() {
            return false;
        }

        @Override
        boolean forward() {
            return false;
        }

        @Override
        boolean start() {
            return false;
        }

        @Override
        boolean canRefresh() {
            return false;
        }
    }
}
