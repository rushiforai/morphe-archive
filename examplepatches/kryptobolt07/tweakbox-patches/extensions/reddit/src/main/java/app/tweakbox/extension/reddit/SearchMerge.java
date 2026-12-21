package app.tweakbox.extension.reddit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Orders one search's live (Reddit) and archive rows across page boundaries. Each source advances separately. A row
 * is shown only when no unread row of either source can still belong before it under the chosen sort.
 *
 * <ul>
 *   <li>{@link Order#NEW}: an exact merge by creation time. A row waits until both sources have read past it.</li>
 *   <li>{@link Order#TOP} and {@link Order#COMMENTS}: Reddit's rows keep Reddit's order. Archive rows go before the
 *   first live row whose score (or comment count) they beat. The archive is read newest first, so this ranks only
 *   the archive rows read so far: a later archive page can hold a higher one.</li>
 *   <li>{@link Order#LIVE_FIRST}: Reddit's relevance, hot and best ranking cannot be reproduced. Its rows come first,
 *   in its order, then archive rows newest first.</li>
 * </ul>
 * Reddit's copy of a row wins over the archive's while neither has been shown.
 */
final class SearchMerge {
    enum Order {
        NEW, TOP, COMMENTS, LIVE_FIRST;

        static Order of(String sort, boolean commentPane) {
            switch (sort == null ? "" : sort) {
                case "new": return NEW;
                case "top": return TOP;
                case "comments": return commentPane ? LIVE_FIRST : COMMENTS;
                default: return LIVE_FIRST;
            }
        }
    }

    enum Lane { LIVE, ARCHIVE, NONE }

    static final class Row {
        final String id;
        final long time, score, comments;
        final boolean live;
        final Object value;

        Row(String id, long time, long score, long comments, boolean live, Object value) {
            this.id = id;
            this.time = time;
            this.score = score;
            this.comments = comments;
            this.live = live;
            this.value = value;
        }

        long key(Order order) { return order == Order.COMMENTS ? comments : score; }

        Row at(long inherited) { return new Row(id, inherited, score, comments, live, value); }
    }

    final Order order;
    private final List<Row> live = new ArrayList<>();
    private final List<Row> archive = new ArrayList<>();
    private final Set<String> shown = new HashSet<>();
    boolean liveDone, archiveDone;
    /** Oldest creation time each source has read, or {@link Long#MAX_VALUE} before its first page. */
    long liveFloor = Long.MAX_VALUE, archiveFloor = Long.MAX_VALUE;

    SearchMerge(Order order) { this.order = order; }

    SearchMerge(SearchMerge old) {
        order = old.order;
        live.addAll(old.live);
        archive.addAll(old.archive);
        shown.addAll(old.shown);
        liveDone = old.liveDone;
        archiveDone = old.archiveDone;
        liveFloor = old.liveFloor;
        archiveFloor = old.archiveFloor;
    }

    boolean knownShown(String id) {
        return shown.contains(id);
    }

    boolean known(String id) {
        if (shown.contains(id)) return true;
        for (Row row : live) if (row.id.equals(id)) return true;
        for (Row row : archive) if (row.id.equals(id)) return true;
        return false;
    }

    /** One page of Reddit's rows, in Reddit's order. A row without a time keeps its predecessor's place. */
    void addLive(List<Row> rows, boolean done) {
        long previous = live.isEmpty() ? (liveFloor == Long.MAX_VALUE ? Long.MAX_VALUE : liveFloor)
                : live.get(live.size() - 1).time;
        for (Row row : rows) {
            if (row.time <= 0) row = row.at(previous);
            previous = row.time;
            if (shown.contains(row.id) || containsLive(row.id)) continue;
            removeArchive(row.id);
            live.add(row);
            if (row.time > 0 && row.time != Long.MAX_VALUE) liveFloor = Math.min(liveFloor, row.time);
        }
        liveDone = done;
    }

    /** One page of archive matches. {@code floor} is the oldest creation time the page read, matched or not. */
    void addArchive(List<Row> rows, long floor, boolean done) {
        for (Row row : rows) {
            if (!known(row.id)) archive.add(row);
        }
        if (floor > 0) archiveFloor = Math.min(archiveFloor, floor);
        archiveDone = done;
    }

    /** Puts back a row that could not be shown now, such as a comment whose post did not load. */
    void restore(List<Row> rows) {
        for (int i = rows.size() - 1; i >= 0; i--) {
            Row row = rows.get(i);
            shown.remove(row.id);
            if (row.live) live.add(0, row);
            else archive.add(row);
        }
    }

    boolean more() {
        return !liveDone || !archiveDone || !live.isEmpty() || !archive.isEmpty();
    }

    int ready() {
        // Called before each source read. Count eligible rows without sorting or copying the buffers.
        if (order == Order.LIVE_FIRST) {
            int count = live.size();
            if (liveDone) for (Row row : archive) if (archiveDone || row.time >= archiveFloor) count++;
            return count;
        }
        if (order == Order.NEW) {
            long floor = Math.max(liveDone ? Long.MIN_VALUE : liveFloor, archiveDone ? Long.MIN_VALUE : archiveFloor);
            int count = 0;
            for (Row row : live) if (row.time >= floor) count++;
            for (Row row : archive) if (row.time >= floor) count++;
            return count;
        }
        if (liveDone) return live.size() + archive.size();
        if (live.isEmpty()) return 0;
        long low = Long.MAX_VALUE;
        for (Row row : live) low = Math.min(low, row.key(order));
        int count = live.size();
        for (Row row : archive) if (row.key(order) > low) count++;
        return count;
    }

    int bufferedArchive() {
        return archive.size();
    }

    /** The source to read next for this sort, or {@link Lane#NONE} when both are exhausted. */
    Lane next() {
        switch (order) {
            case NEW:
                if (!liveDone && (archiveDone || liveFloor >= archiveFloor)) return Lane.LIVE;
                if (!archiveDone) return Lane.ARCHIVE;
                return liveDone ? Lane.NONE : Lane.LIVE;
            case LIVE_FIRST:
                if (!liveDone) return Lane.LIVE;
                return archiveDone ? Lane.NONE : Lane.ARCHIVE;
            default:
                if (!liveDone && (live.isEmpty() || archive.size() >= 200)) return Lane.LIVE;
                if (!archiveDone) return Lane.ARCHIVE;
                return liveDone ? Lane.NONE : Lane.LIVE;
        }
    }

    /** Removes and returns at most {@code limit} rows that can be shown now, in display order. */
    List<Row> take(int limit) {
        List<Row> all = sequence();
        List<Row> out = new ArrayList<>(all.subList(0, Math.min(limit, all.size())));
        for (Row row : out) {
            shown.add(row.id);
            if (row.live) live.remove(row);
            else archive.remove(row);
        }
        return out;
    }

    private List<Row> sequence() {
        List<Row> out = new ArrayList<>();
        switch (order) {
            case NEW: {
                long bound = Math.max(liveDone ? Long.MIN_VALUE : liveFloor, archiveDone ? Long.MIN_VALUE : archiveFloor);
                for (Row row : live) if (row.time >= bound) out.add(row);
                for (Row row : archive) if (row.time >= bound) out.add(row);
                out.sort(NEWEST);
                return out;
            }
            case LIVE_FIRST: {
                out.addAll(live);
                if (!liveDone) return out;
                long bound = archiveDone ? Long.MIN_VALUE : archiveFloor;
                List<Row> tail = new ArrayList<>();
                for (Row row : archive) if (row.time >= bound) tail.add(row);
                tail.sort(NEWEST);
                out.addAll(tail);
                return out;
            }
            default: {
                List<Row> ranked = new ArrayList<>(archive);
                ranked.sort(Comparator.comparingLong((Row row) -> row.key(order)).reversed().thenComparing(NEWEST));
                int next = 0;
                for (Row row : live) {
                    while (next < ranked.size() && ranked.get(next).key(order) > row.key(order)) out.add(ranked.get(next++));
                    out.add(row);
                }
                if (liveDone) while (next < ranked.size()) out.add(ranked.get(next++));
                return out;
            }
        }
    }

    private boolean containsLive(String id) {
        for (Row row : live) if (row.id.equals(id)) return true;
        return false;
    }

    private void removeArchive(String id) {
        archive.removeIf(row -> row.id.equals(id));
    }

    private static final Comparator<Row> NEWEST = (a, b) -> {
        int cmp = Long.compare(b.time, a.time);
        if (cmp != 0) return cmp;
        if (a.live != b.live) return a.live ? -1 : 1;
        return a.id.compareTo(b.id);
    };
}
