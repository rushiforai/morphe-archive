package app.tweakbox.extension.reddit;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** The two supplemental sources advance independently. Hold older rows until all newer pages have caught up. */
final class ProfilePages {
    private static final class Lane {
        final ActivityIndex.Source source;
        String after;
        long floor;
        boolean done;

        Lane(ActivityIndex.Source source) { this.source = source; }

        void copy(Lane old) {
            after = old.after;
            floor = old.floor;
            done = old.done;
        }
    }

    private final Lane live = new Lane(ActivityIndex.Source.PUBLIC);
    private final Lane history = new Lane(ActivityIndex.Source.ARCHIVE);
    private final Map<String, JSONObject> pending = new LinkedHashMap<>();
    private final List<JSONObject> deferredNative = new ArrayList<>();
    private final Set<String> published = new HashSet<>();
    private final Set<String> archived = new HashSet<>();
    final FeedOrder order;
    final boolean comments;
    boolean publicLookup;
    /** On a feed sorted by votes, rows ranked below this wait for a later page. */
    private double rankFloor = Double.NEGATIVE_INFINITY;

    ProfilePages(FeedOrder order, boolean comments) {
        this.order = order;
        this.comments = comments;
    }

    ProfilePages(ProfilePages old) {
        this(old.order, old.comments);
        publicLookup = old.publicLookup;
        live.copy(old.live);
        history.copy(old.history);
        pending.putAll(old.pending);
        deferredNative.addAll(old.deferredNative);
        published.addAll(old.published);
        archived.addAll(old.archived);
    }

    /** Takes Reddit's page, so rows that rank below it wait while Reddit has more. */
    void rankAfter(org.json.JSONArray edges, boolean nativeMore) {
        rankFloor = nativeMore && order.ranked() ? order.lowest(edges, comments) : Double.NEGATIVE_INFINITY;
    }

    void nativeId(String id) {
        if (id.isEmpty()) return;
        published.add(id);
        pending.remove(id);
    }

    void accept(ActivityIndex.Page page, boolean archive) {
        Lane lane = archive ? history : live;
        lane.done = page.next == null || page.next.isEmpty() || page.next.equals(lane.after);
        lane.after = page.next;
        lane.floor = 0;
        if (archive && !lane.done && lane.after.matches("[0-9]{1,12}")) lane.floor = Long.parseLong(lane.after);
        for (JSONObject row : page.rows) {
            long time = row.optLong("created_utc");
            if (time > 0 && (!archive || lane.after == null) && (lane.floor == 0 || time < lane.floor)) lane.floor = time;
            String id = id(row);
            if (id == null || published.contains(id) || (archive && pending.containsKey(id))) continue;
            pending.put(id, row);
            if (archive) archived.add(id);
            else archived.remove(id);
        }
    }

    private String id(JSONObject row) {
        String prefix = comments ? "t1_" : "t3_";
        String raw = Archive.bare(row.optString("id", null), prefix);
        return raw == null ? null : prefix + raw;
    }

    boolean more() {
        return !deferredNative.isEmpty() || !pending.isEmpty() || (publicLookup && !live.done) || !history.done;
    }

    private long cutoff(long nativeFloor) {
        return order.ranked() ? 0 : Math.max(nativeFloor, Math.max(
                !publicLookup || live.done ? 0 : live.floor, history.done ? 0 : history.floor));
    }

    /** A later archive page can be newer than the oldest native card. Hold that tail for the next cursor. */
    boolean alignNative(JSONObject connection, long floor) throws org.json.JSONException {
        if (order.ranked()) return false;
        org.json.JSONArray edges = connection.getJSONArray("edges");
        List<JSONObject> sortable = new ArrayList<>(deferredNative);
        boolean changed = !deferredNative.isEmpty();
        deferredNative.clear();
        org.json.JSONArray output = new org.json.JSONArray();
        long previous = Long.MAX_VALUE;
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.getJSONObject(i);
            JSONObject node = edge.optJSONObject("node");
            long time = ActivityRows.edgeTime(node, comments);
            if (time <= 0 || FeedOrder.pinned(node)) {
                output.put(edge);
                continue;
            }
            if (previous < time) changed = true;
            previous = time;
            sortable.add(edge);
        }
        long cutoff = cutoff(floor);
        if (changed) sortable.sort((a, b) -> Long.compare(ActivityRows.edgeTime(b.optJSONObject("node"), comments),
                ActivityRows.edgeTime(a.optJSONObject("node"), comments)));
        for (JSONObject edge : sortable) {
            if (ActivityRows.edgeTime(edge.optJSONObject("node"), comments) < cutoff) deferredNative.add(edge);
            else output.put(edge);
        }
        if (!changed && deferredNative.isEmpty()) return false;
        connection.put("edges", output);
        if (!comments) connection.put("dist", output.length());
        return true;
    }

    List<JSONObject> take(long nativeFloor) {
        long cutoff = cutoff(nativeFloor);
        List<JSONObject> rows = new ArrayList<>();
        for (String key : new ArrayList<>(pending.keySet())) {
            JSONObject row = pending.get(key);
            if (row.optLong("created_utc") < cutoff || order.ranked() && order.rank(row) < rankFloor) continue;
            pending.remove(key);
            published.add(key);
            rows.add(row);
        }
        order.order(rows, false);
        return rows;
    }

    Set<String> archiveIds() { return archived; }

    /** Counts and flags only, for the shape log. */
    String state() {
        return "live=" + (!publicLookup ? "off" : live.done ? "done" : "open") + " archive=" + (history.done ? "done" : "open")
                + " pending=" + pending.size() + " deferred=" + deferredNative.size() + " failed=" + failed;
    }

    private int failed;

    private boolean deferredNative() { return !deferredNative.isEmpty(); }

    private boolean needs(Lane lane, long floor) {
        return !lane.done && (lane.floor == 0 || lane.floor >= floor);
    }

    List<JSONObject> read(Archive owner, ActivityIndex index, String name, long nativeFloor,
                          ExecutorService pool, boolean continuation, long since) throws Exception {
        if (!owner.active()) {
            history.done = true;
            pending.keySet().removeAll(archived);
        }
        List<JSONObject> rows = new ArrayList<>();
        // The page's own Reddit lookups, so a pool thread can tell a banned community from a quarantined one.
        final ArchiveModel.Icons lookups = AuthorIcons.current();
        for (int step = 0; step < 3; step++) {
            final long floor = Math.max(nativeFloor, Math.max(history.done ? 0 : history.floor,
                    !publicLookup || live.done ? 0 : live.floor));
            List<Future<ActivityIndex.Page>> work = new ArrayList<>();
            List<Lane> lanes = new ArrayList<>();
            for (Lane lane : new Lane[]{live, history}) {
                if ((lane == live && !publicLookup) || !needs(lane, floor)) continue;
                final String after = lane.after;
                lanes.add(lane);
                work.add(pool.submit(() -> lookups instanceof AuthorIcons
                        ? ((AuthorIcons) lookups).run(() -> index.load(owner, name, comments, lane.source, after))
                        : index.load(owner, name, comments, lane.source, after)));
            }
            final long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(continuation ? 5500 : 6800);
            boolean failed = false;
            for (int i = 0; i < work.size(); i++) {
                ActivityIndex.Page page = null;
                try {
                    page = work.get(i).get(Math.max(0, deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
                } catch (TimeoutException | java.util.concurrent.ExecutionException unavailable) {
                    // A late page can still warm the shared index for a retry.
                }
                if (page == null) {
                    failed = true;
                    this.failed++;
                }
                else {
                    Lane source = lanes.get(i);
                    accept(page, source == history);
                    if (source.floor > 0 && source.floor < Math.max(since, order.since)) source.done = true;
                }
            }
            rows.addAll(take(nativeFloor));
            if (failed && rows.isEmpty() && continuation && nativeFloor == 0) {
                // An archive that never answered is only an extra: Reddit's own list is already whole.
                throw new ActivityRecovery.Unavailable(history.after == null && !history.done && !deferredNative()
                        && pending.isEmpty() && (!publicLookup || live.done));
            }
            if (failed || work.isEmpty() || !rows.isEmpty() || !more()
                    || order.ranked() && !pending.isEmpty()) break;
        }
        return rows;
    }
}
