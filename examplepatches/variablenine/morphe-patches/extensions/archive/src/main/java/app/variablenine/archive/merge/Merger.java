package app.variablenine.archive.merge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Slots what the archive has into a page of what Reddit returned, newest first.
 *
 * <p>The difficulty is that neither side can be asked for "everything": Reddit hands
 * out its list page by page, and a person can have tens of thousands of archived
 * comments. So each page is given a window of time and only that window is filled:</p>
 *
 * <ul>
 * <li>The window starts where the previous page stopped ({@link Cursor#before}).</li>
 * <li>It ends at the oldest thing on Reddit's page, as long as Reddit has more pages.
 * Whatever the archive has inside the window and Reddit did not list is added.</li>
 * <li>If the archive has more for the window than was fetched, the page ends early, at
 * the oldest fetched thing. Reddit's page is then asked for once more for the next
 * page, and what was shown already is left out ({@link Cursor#again}).</li>
 * <li>Once Reddit has nothing more, the remaining pages come from the archive alone.</li>
 * </ul>
 *
 * <p>Times are compared by the second, which is all the archive stores. Everything that
 * can go wrong at a boundary inside one second is handled by remembering which ids of
 * that second were shown.</p>
 *
 * <p>This class knows nothing about JSON, comments or posts. It is pure, which is what
 * makes it testable against every odd case.</p>
 */
public final class Merger {

    /** {@link Live#created} of an entry that is not a post or comment, such as a banner. */
    public static final long UNTIMED = Long.MIN_VALUE;

    /**
     * Reddit shows a few pinned posts above the newest one. Where the page does not say
     * which ones are pinned, they are recognised by being older than what follows them.
     * More entries out of order than this, and the list is not sorted by time at all:
     * nothing is merged then.
     */
    static final int MAX_OUT_OF_ORDER = 10;

    private Merger() {
    }

    /** One entry of a page, as Reddit returned it. */
    public static final class Live<T> {
        /** Id without the t1_ or t3_ in front. Null for an entry that is not a post or comment. */
        public final String id;
        /** Seconds since 1970 UTC, or {@link #UNTIMED}. */
        public final long created;
        /** Reddit says it is pinned: it stands where Reddit put it, whatever its age. */
        public final boolean pinned;
        public final T payload;

        public Live(String id, long created, T payload) {
            this(id, created, false, payload);
        }

        public Live(String id, long created, boolean pinned, T payload) {
            this.id = id;
            this.created = id == null ? UNTIMED : created;
            this.pinned = pinned;
            this.payload = payload;
        }
    }

    /** What the merge needs to know about a thing from the archive. */
    public interface Archived {
        /** Id without the t1_ or t3_ in front. */
        String id();

        /** Seconds since 1970 UTC. */
        long created();
    }

    /** One row of the merged page: either Reddit's entry or a thing from the archive. */
    public static final class Row<T, A> {
        public final T live;
        public final A archived;

        Row(T live, A archived) {
            this.live = live;
            this.archived = archived;
        }
    }

    public static final class Result<T, A> {
        /** The page to show, in order. */
        public final List<Row<T, A>> rows = new ArrayList<>();
        /** Where the next page continues. Null: the list ends with this page. */
        public Cursor next;
        /** How many rows came from the archive. */
        public int added;
        /** Archived copies of things Reddit listed itself, by id. */
        public final Map<String, A> known = new HashMap<>();
    }

    /**
     * @param state       where the previous page stopped, {@link Cursor#start()} for the first
     * @param live        Reddit's page, in Reddit's order. Empty when {@link Cursor#liveDone}.
     * @param liveHasNext whether Reddit has a page after this one
     * @param liveNext    Reddit's cursor for that page
     * @param archive     what the archive returned when asked for the newest things up to
     *                    and including the second {@link Cursor#before}
     * @param archiveMore whether the archive may have older things than it returned
     * @return null if Reddit's page is not sorted by time, in which case nothing can be merged
     */
    public static <T, A extends Archived> Result<T, A> merge(
            Cursor state, List<Live<T>> live, boolean liveHasNext, String liveNext,
            List<A> archive, boolean archiveMore) {
        return merge(state, live, liveHasNext, liveNext, archive, archiveMore, true);
    }

    /**
     * The page when the archive did not answer: Reddit's entries as they are, and a
     * cursor from which later pages can be merged again. What the archive would have
     * added to this page is not caught up on later. That would mean showing it far
     * below where it belongs, between entries that are years older.
     *
     * @return never null
     */
    public static <T, A extends Archived> Result<T, A> withoutArchive(
            Cursor state, List<Live<T>> live, boolean liveHasNext, String liveNext) {
        return merge(state, live, liveHasNext, liveNext, new ArrayList<A>(), false, false);
    }

    private static <T, A extends Archived> Result<T, A> merge(
            Cursor state, List<Live<T>> live, boolean liveHasNext, String liveNext,
            List<A> archive, boolean archiveMore, boolean answered) {

        // Reddit's page, sorted into what is in time order and what is not.
        int n = live.size();
        boolean[] loose = new boolean[n];
        int outOfOrder = 0;
        int untimed = 0;
        long newestBelow = Long.MIN_VALUE;
        for (int i = n - 1; i >= 0; i--) {
            Live<T> e = live.get(i);
            if (e.created == UNTIMED || e.pinned) {
                loose[i] = true;
                // A post or comment whose time cannot be read.
                if (e.id != null && !e.pinned) untimed++;
                continue;
            }
            // Older than something further down: a pinned post that Reddit did not mark.
            if (e.created < newestBelow) {
                loose[i] = true;
                outOfOrder++;
            }
            newestBelow = Math.max(newestBelow, e.created);
        }
        // Without the archive nothing is put in between, so the order does not matter.
        // A page whose rows mostly do not say when they were made is built in a way that
        // is not known here: nothing can be put in between its rows either.
        if (answered && (outOfOrder > MAX_OUT_OF_ORDER || untimed > MAX_OUT_OF_ORDER)) return null;

        List<Live<T>> lead = new ArrayList<>();
        List<Live<T>> ordered = new ArrayList<>();
        Map<Live<T>, List<Live<T>>> followers = new HashMap<>();
        List<String> pinned = new ArrayList<>(state.pinned);
        Set<String> liveIds = new HashSet<>();
        for (int i = 0; i < n; i++) {
            Live<T> e = live.get(i);
            if (e.id != null) liveIds.add(e.id);
            if (!loose[i]) {
                ordered.add(e);
                continue;
            }
            if (e.id != null && !pinned.contains(e.id)) pinned.add(e.id);
            if (ordered.isEmpty()) {
                lead.add(e);
            } else {
                // Stays right behind the entry it followed on Reddit's page.
                Live<T> anchor = ordered.get(ordered.size() - 1);
                List<Live<T>> list = followers.get(anchor);
                if (list == null) followers.put(anchor, list = new ArrayList<>());
                list.add(e);
            }
        }

        // On a second visit to the same page of Reddit's, what was shown is left out.
        List<Live<T>> eligible = new ArrayList<>();
        for (Live<T> e : ordered) {
            if (!state.again || isBelow(e.id, e.created, state)) eligible.add(e);
        }

        // The lower end of this page's window.
        long windowEnd;
        if (!liveHasNext) {
            windowEnd = Long.MIN_VALUE;
        } else if (ordered.isEmpty()) {
            // Nothing on the page tells how far it reaches: an empty window, nothing is added.
            windowEnd = state.before;
        } else {
            windowEnd = ordered.get(0).created;
            for (Live<T> e : ordered) windowEnd = Math.min(windowEnd, e.created);
        }

        // What the archive has for the window that Reddit did not list.
        Result<T, A> result = new Result<>();
        List<A> candidates = new ArrayList<>();
        long archiveOldest = Long.MAX_VALUE;
        long archiveNewest = Long.MIN_VALUE;
        Set<String> seen = new HashSet<>();
        for (A a : archive) {
            if (a == null || a.id() == null || a.created() > state.before) continue;
            archiveOldest = Math.min(archiveOldest, a.created());
            archiveNewest = Math.max(archiveNewest, a.created());
            if (!seen.add(a.id())) continue;
            if (liveIds.contains(a.id())) {
                result.known.put(a.id(), a);
                continue;
            }
            if (pinned.contains(a.id()) || !isBelow(a.id(), a.created(), state)) continue;
            candidates.add(a);
        }
        sortNewestFirst(candidates);

        // The archive vouches only for what is newer than the oldest thing it returned.
        boolean cut = archiveMore && archiveOldest != Long.MAX_VALUE && archiveOldest > windowEnd;

        List<Live<T>> showLive = new ArrayList<>();
        List<A> showArchived = new ArrayList<>();
        long nextBefore;
        List<String> nextShown = new ArrayList<>();
        if (!cut) {
            showLive.addAll(eligible);
            for (A a : candidates) if (a.created() > windowEnd) showArchived.add(a);
            nextBefore = windowEnd;
            if (liveHasNext) {
                if (nextBefore == state.before) nextShown.addAll(state.shown);
                for (Live<T> e : showLive) {
                    if (e.created == nextBefore && !nextShown.contains(e.id)) nextShown.add(e.id);
                }
                result.next = new Cursor(liveNext, nextBefore, nextShown, false, false, pinned);
            } else if (!answered) {
                // Reddit is through and the archive was not heard. It is asked once more
                // for what is older than this page.
                nextBefore = state.before;
                for (Live<T> e : showLive) nextBefore = Math.min(nextBefore, e.created);
                if (nextBefore == state.before) nextShown.addAll(state.shown);
                for (Live<T> e : showLive) {
                    if (e.created == nextBefore && !nextShown.contains(e.id)) nextShown.add(e.id);
                }
                result.next = new Cursor(null, nextBefore, nextShown, true, false, pinned);
            } else {
                result.next = null;
            }
        } else {
            for (Live<T> e : eligible) if (e.created > archiveOldest) showLive.add(e);
            for (A a : candidates) if (a.created() > archiveOldest) showArchived.add(a);
            nextBefore = archiveOldest;
            if (showLive.isEmpty() && showArchived.isEmpty() && archiveNewest == archiveOldest) {
                // Everything the archive returned was made within one second. Asking again
                // would return the same, so that second is shown in full and left behind.
                for (Live<T> e : eligible) if (e.created >= archiveOldest) showLive.add(e);
                showArchived.addAll(candidates);
                nextBefore = archiveOldest - 1;
            }
            boolean liveLeft = showLive.size() < eligible.size();
            if (liveLeft) {
                result.next = new Cursor(state.live, nextBefore, nextShown, false, true, pinned);
            } else if (liveHasNext) {
                result.next = new Cursor(liveNext, nextBefore, nextShown, false, false, pinned);
            } else {
                result.next = new Cursor(null, nextBefore, nextShown, true, false, pinned);
            }
        }

        // Put together, newest first. Reddit's entry goes first where the second is the same.
        if (!state.again) {
            for (Live<T> e : lead) result.rows.add(new Row<T, A>(e.payload, null));
        }
        int a = 0;
        for (Live<T> e : showLive) {
            while (a < showArchived.size() && showArchived.get(a).created() > e.created) {
                result.rows.add(new Row<T, A>(null, showArchived.get(a++)));
            }
            result.rows.add(new Row<T, A>(e.payload, null));
            List<Live<T>> behind = followers.get(e);
            if (behind != null) {
                for (Live<T> f : behind) result.rows.add(new Row<T, A>(f.payload, null));
            }
        }
        while (a < showArchived.size()) result.rows.add(new Row<T, A>(null, showArchived.get(a++)));
        result.added = showArchived.size();
        return result;
    }

    /** Whether a thing is on the not yet shown side of where the previous page stopped. */
    private static boolean isBelow(String id, long created, Cursor state) {
        if (created < state.before) return true;
        return created == state.before && !state.shown.contains(id);
    }

    private static <A extends Archived> void sortNewestFirst(List<A> list) {
        java.util.Collections.sort(list, (x, y) -> {
            if (x.created() != y.created()) return x.created() > y.created() ? -1 : 1;
            return y.id().compareTo(x.id());
        });
    }
}
