package app.morphe.extension.mapsautomotive.patches;

import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Google's live traffic message of a route (Maps 26.10.120003.E: nbm.p, an ajdf) and the colors of the trip bar and of
 * Maps' route line. The message's slow stretches are what Maps colors the line with: each has a style (SLOWER_TRAFFIC,
 * TRAFFIC_JAM), its start in meters from the route's start and its length. Google leaves out places where its own live
 * times have the car waiting, such as a red light with a queue; {@link #waits} finds those in the times. Both lists
 * together color the bar ({@link #stretches}) and the line ({@link #line}, which gives Maps the waits as stretches of its
 * own class). Where Google colors a stretch, its color stays.
 * <p>
 * The message and the route's steps also carry the notices Maps can draw on the route (cameras, crashes, traffic lights,
 * stop signs). Which kinds came, and which of them Maps' own filter (a list from Google's server) hides, is logged and
 * reported to see what Google sends this app; nothing is changed.
 */
final class RouteTraffic {
    private static final String TAG = "MorpheRouteTraffic";
    private static final int[][] NONE = new int[0][];
    private static final String SLOWER_STYLE = "SLOWER_TRAFFIC", JAM = "TRAFFIC_JAM";
    private static final Map<String, Method> enumGetters = new ConcurrentHashMap<>();
    /**
     * A wait is time lost against the slower of {@link #SLOWER} x the normal time and {@link #SLOW_KMH}: at least this
     * many seconds (orange), or a jam (red) from {@link #JAM_S} when at least half of the time there is lost. Slow
     * driving alone is not enough: the normal time is known per route step only, so a quiet street at the end of a fast
     * step looks slow against it.
     */
    private static final double WAIT_S = 10, JAM_S = 30, SLOWER = 1.25, SLOW_KMH = 25;
    /** Driving that makes up this many seconds ends a wait; the next one is a place of its own (about 110 m at 50 km/h). */
    private static final double SPLIT_S = 8;
    /** A wait is drawn over at least WAIT_M before its end, where the queue stands; what is left of one beside Google's stretch over PART_M. */
    private static final int WAIT_M = 50, PART_M = 20;
    /**
     * Free meters between a wait and the next stretch. Maps ends a stretch by writing "no traffic" at its last meter, and
     * can round start and length apart: an end 1 m inside the next stretch would take that one's color away.
     */
    private static final int GAP_M = 5;
    /** The last message and live times read and their stretches: read again when Maps replaces them. */
    private static Object lastMessage, lastLive;
    private static int[][] lastStretches = NONE;
    private static String loggedNotices = "", lastLine = "", loggedProblem = "";
    /** Maps' numbers for its two slow styles {slower, jam}, found once. */
    private static int[] styles;
    /** Routes drawn since Maps started (alternatives count too), and those that got waits. */
    private static int linesDrawn, linesWithWaits;
    private static final long LINE_LOG_MS = 60_000;
    private static long lineLoggedAt = -LINE_LOG_MS;
    /** The waits of the last live tables read, newest first: the guided route's and its alternatives'. */
    private static final int KEPT = 4;
    private static final ArrayDeque<Waits> kept = new ArrayDeque<>();

    private static final class Waits {
        final WeakReference<Object> live;
        final List<int[]> list;

        Waits(Object live, List<int[]> list) {
            this.live = new WeakReference<>(live);
            this.list = list;
        }
    }
    /** The kind the filter looks at on this thread, between its start and its answer. */
    private static final ThreadLocal<Integer> checkedKind = new ThreadLocal<>();
    /** Kinds the filter hid or let through at least once. Own locks: the filter never waits for a route being read. */
    private static final Set<Integer> hidden = new ConcurrentSkipListSet<>(), shown = new ConcurrentSkipListSet<>();
    private static final Map<Class<?>, List<Field>> listFields = new ConcurrentHashMap<>();
    private static volatile Field kindField;
    /** The most notices of each kind on one route since Maps started; guarded by the class. */
    private static final Map<String, Integer> most = new TreeMap<>();

    private RouteTraffic() {
    }

    /**
     * The slow stretches of the route by their start, as {from m, to m, 1 for a jam or 0, seconds lost in the whole wait
     * or 0 for Google's own}; empty without live traffic. [live] and [normal]: its remaining-time tables. Never throws.
     */
    static synchronized int[][] stretches(Object route, Object steps, Object live, Object normal) {
        try {
            String[] names = TrafficDelay.trafficNames().split(" ");
            Object message = TrafficDelay.field(route, names[0]);
            if (message == null) return NONE;
            if (message == lastMessage && live == lastLive) return lastStretches;
            Object holder = TrafficDelay.field(message, names[1]);
            List<int[]> all = holder == null ? new ArrayList<>() : read((List<?>) TrafficDelay.field(holder, names[2]), names);
            all.addAll(waitsBeside(all, live, normal));
            all.sort((a, b) -> Integer.compare(a[0], b[0]));
            boolean newMessage = message != lastMessage;
            lastMessage = message;
            lastLive = live;
            lastStretches = all.toArray(NONE);
            if (newMessage) logNotices(message, steps, names);
            return lastStretches;
        } catch (Throwable t) {
            problem("traffic stretches not read: " + t);
            return NONE;
        }
    }

    /** From TrafficDelay.lineStretches: what Maps colors the route's line with, [google]'s stretches and the waits. Never throws. */
    static synchronized Collection<?> line(Object route, Collection<?> google) {
        try {
            String[] names = TrafficDelay.trafficNames().split(" ");
            Object[] tables = TrafficDelay.tables(route);
            List<int[]> waits = waitsBeside(read(google, names), tables[0], tables[1]);
            List<Object> all = new ArrayList<>(google);
            for (int[] wait : waits) all.add(stretch(wait, names));
            linesDrawn++;
            if (!waits.isEmpty()) linesWithWaits++;
            String text = google.size() + " stretches from Google, " + waits.size() + " waits added";
            long now = SystemClock.elapsedRealtime();
            if (!text.equals(lastLine) && now - lineLoggedAt >= LINE_LOG_MS) {
                lineLoggedAt = now;
                ReportLog.i(TAG, "route line: " + text);
            }
            lastLine = text;
            return waits.isEmpty() ? google : all;
        } catch (Throwable t) {
            problem("route line left as it is: " + t);
            return google;
        }
    }

    /** Google's slow stretches in the form of {@link #stretches}. */
    private static List<int[]> read(Collection<?> google, String[] names) throws Exception {
        List<int[]> found = new ArrayList<>();
        for (Object stretch : google) {
            String style = enumName(names[6], (Integer) TrafficDelay.field(stretch, names[3]));
            boolean jam = JAM.equals(style);
            if (!jam && !SLOWER_STYLE.equals(style)) continue;
            int from = (Integer) TrafficDelay.field(stretch, names[4]);
            found.add(new int[]{from, from + (Integer) TrafficDelay.field(stretch, names[5]), jam ? 1 : 0, 0});
        }
        return found;
    }

    /** One of Maps' stretches for a wait. */
    private static Object stretch(int[] wait, String[] names) throws Exception {
        if (styles == null) {
            int[] found = {-1, -1};
            for (int n = 0; n < 10; n++) {
                String style = enumName(names[6], n);
                if (SLOWER_STYLE.equals(style)) found[0] = n;
                else if (JAM.equals(style)) found[1] = n;
            }
            if (found[0] < 0 || found[1] < 0) throw new IllegalStateException("no traffic styles in " + names[6]);
            styles = found;
        }
        Constructor<?> constructor = Class.forName(names[10], false, RouteTraffic.class.getClassLoader()).getDeclaredConstructor();
        constructor.setAccessible(true);
        Object out = constructor.newInstance();
        // Style, start and length present (checked by the patch).
        set(out, names[11], 1 | 2 | 4);
        set(out, names[3], styles[wait[2]]);
        set(out, names[4], wait[0]);
        set(out, names[5], wait[1] - wait[0]);
        return out;
    }

    private static void set(Object owner, String name, int value) throws Exception {
        Field f = owner.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.setInt(owner, value);
    }

    /** The waits, without the parts Google colors itself; none when the times cannot be read. */
    private static List<int[]> waitsBeside(List<int[]> google, Object live, Object normal) {
        List<int[]> left = new ArrayList<>();
        if (live == null || normal == null) return left;
        try {
            left = waitsOf(live, normal);
            for (int[] taken : google) {
                int from = taken[0] - GAP_M, to = taken[1] + GAP_M;
                List<int[]> next = new ArrayList<>();
                for (int[] w : left) {
                    if (from >= w[1] || to <= w[0]) {
                        next.add(w);
                        continue;
                    }
                    if (from - w[0] >= PART_M) next.add(new int[]{w[0], from, w[2], w[3]});
                    if (w[1] - to >= PART_M) next.add(new int[]{to, w[1], w[2], w[3]});
                }
                left = next;
            }
            return left;
        } catch (Throwable t) {
            problem("waits not read: " + t);
            return new ArrayList<>();
        }
    }

    /** {@link #waits} of a route's tables, read once per live table: a long route has tens of thousands of points. */
    private static List<int[]> waitsOf(Object live, Object normal) throws Exception {
        for (Waits w : kept) if (w.live.get() == live) return w.list;
        List<int[]> found = waits(TripProgressBar.tablePoints(live), TripProgressBar.tablePoints(normal));
        kept.addFirst(new Waits(live, found));
        if (kept.size() > KEPT) kept.removeLast();
        return found;
    }

    /**
     * Where the live times have the car waiting, as {from m, to m, 1 for a jam or 0, seconds lost}. [live] and [normal]:
     * points {m, remaining s}, meters ascending. A wait runs from the first slow piece to where the lost time is largest.
     */
    static List<int[]> waits(List<double[]> live, List<double[]> normal) {
        List<int[]> out = new ArrayList<>();
        int last = live.size() - 1, i = 0, free = 0;
        if (last < 1 || normal.size() < 2) return out;
        double[] lost = new double[last];
        for (int p = 0; p < last; p++) {
            double[] a = live.get(p), b = live.get(p + 1);
            double usual = remaining(normal, a[0]) - remaining(normal, b[0]);
            lost[p] = a[1] - b[1] - Math.max(SLOWER * usual, (b[0] - a[0]) * 3.6 / SLOW_KMH);
        }
        while (i < last) {
            if (lost[i] <= 0) {
                i++;
                continue;
            }
            double sum = 0, most = 0;
            int end = i;
            for (int p = i; p < last; p++) {
                sum += lost[p];
                if (sum >= most) {
                    most = sum;
                    end = p + 1;
                } else if (sum <= 0 || most - sum >= SPLIT_S) break;
            }
            if (most >= WAIT_S) {
                int to = (int) live.get(end)[0], from = Math.max(free, Math.min((int) live.get(i)[0], to - WAIT_M));
                boolean jam = most >= JAM_S && 2 * most >= live.get(i)[1] - live.get(end)[1];
                if (to > from) out.add(new int[]{from, to, jam ? 1 : 0, (int) Math.round(most)});
                free = to + GAP_M;
            }
            i = end;
        }
        return out;
    }

    /** Remaining seconds at [m], linear between the points. */
    private static double remaining(List<double[]> points, double m) {
        int lo = 0, hi = points.size() - 1;
        if (m <= points.get(lo)[0]) return points.get(lo)[1];
        if (m >= points.get(hi)[0]) return points.get(hi)[1];
        while (hi - lo > 1) {
            int mid = (lo + hi) >>> 1;
            if (points.get(mid)[0] <= m) lo = mid;
            else hi = mid;
        }
        double[] a = points.get(lo), b = points.get(hi);
        return b[0] <= a[0] ? a[1] : a[1] + (b[1] - a[1]) * (m - a[0]) / (b[0] - a[0]);
    }

    /** The kinds of notices and how many, logged when they change. No positions. */
    private static void logNotices(Object message, Object steps, String[] names) {
        try {
            Map<String, Integer> live = new TreeMap<>(), inSteps = new TreeMap<>();
            count(message, names, live);
            if (steps instanceof Object[]) for (Object step : (Object[]) steps) if (step != null) count(step, names, inSteps);
            live.forEach((kind, n) -> most.merge(kind, n, Math::max));
            inSteps.forEach((kind, n) -> most.merge(kind, n, Math::max));
            String text = "live " + (live.isEmpty() ? "none" : live) + ", steps " + (inSteps.isEmpty() ? "none" : inSteps);
            if (text.equals(loggedNotices)) return;
            loggedNotices = text;
            ReportLog.i(TAG, "notices on the route: " + text);
        } catch (Throwable t) {
            problem("notices not read: " + t);
        }
    }

    /** Adds the notices in [owner]'s lists to [counts], by kind. */
    private static void count(Object owner, String[] names, Map<String, Integer> counts) throws Exception {
        List<Field> lists = listFields.get(owner.getClass());
        if (lists == null) {
            lists = new ArrayList<>();
            for (Field f : owner.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || !List.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                lists.add(f);
            }
            listFields.put(owner.getClass(), lists);
        }
        for (Field f : lists) {
            List<?> items = (List<?>) f.get(owner);
            if (items == null) continue;
            for (Object item : items) {
                if (item == null || !item.getClass().getName().equals(names[7])) break;
                counts.merge(kindName((Integer) TrafficDelay.field(item, names[8])), 1, Integer::sum);
            }
        }
    }

    /** From TrafficDelay.noticeCheck: Maps' filter starts with [notice]. Never throws. */
    static void noticeCheck(Object notice) {
        try {
            checkedKind.remove();
            if (notice == null || !TrafficDelay.enabled()) return;
            Field f = kindField;
            if (f == null || f.getDeclaringClass() != notice.getClass()) {
                f = notice.getClass().getDeclaredField(TrafficDelay.trafficNames().split(" ")[8]);
                f.setAccessible(true);
                kindField = f;
            }
            checkedKind.set(f.getInt(notice));
        } catch (Throwable t) {
            problem("notice filter not read: " + t);
        }
    }

    /** From TrafficDelay.noticeChecked: the filter's answer, true to hide. Logged once per kind and answer. Never throws. */
    static void noticeChecked(boolean hide) {
        try {
            Integer kind = checkedKind.get();
            if (kind == null) return;
            checkedKind.remove();
            if (!(hide ? hidden : shown).add(kind)) return;
            ReportLog.i(TAG, "Maps' notice filter " + (hide ? "hides " : "lets through ") + kindName(kind));
        } catch (Throwable t) {
            problem("notice filter not read: " + t);
        }
    }

    private static String kindName(int kind) throws Exception {
        String name = enumName(TrafficDelay.trafficNames().split(" ")[9], kind);
        return name == null ? "kind " + kind : name;
    }

    /** For the problem report: the routes drawn, those with waits added, and the last one (it can be an alternative). */
    static synchronized JSONObject lineReport() throws JSONException {
        return new JSONObject().put("drawn", linesDrawn).put("with_waits", linesWithWaits)
                .put("last", lastLine.isEmpty() ? JSONObject.NULL : lastLine);
    }

    /** For the problem report: the notice kinds on the last route and the filter's answers. No position. */
    static synchronized JSONObject report() throws JSONException {
        return new JSONObject()
                .put("on_route", loggedNotices.isEmpty() ? JSONObject.NULL : loggedNotices)
                .put("most_on_a_route", new JSONObject(most))
                .put("filter_hides", names(hidden))
                .put("filter_lets_through", names(shown));
    }

    private static JSONArray names(Set<Integer> kinds) {
        JSONArray out = new JSONArray();
        for (int kind : kinds) {
            try {
                out.put(kindName(kind));
            } catch (Throwable t) {
                out.put("kind " + kind);
            }
        }
        return out;
    }

    /** The constant's name for its number, through Maps' own static getter ("class#method"); null for an unknown one. */
    private static String enumName(String getter, int number) throws Exception {
        Method m = enumGetters.get(getter);
        if (m == null) {
            String[] parts = getter.split("#");
            m = Class.forName(parts[0], false, RouteTraffic.class.getClassLoader()).getDeclaredMethod(parts[1], int.class);
            m.setAccessible(true);
            enumGetters.put(getter, m);
        }
        Object constant = m.invoke(null, number);
        return constant == null ? null : ((Enum<?>) constant).name();
    }

    private static void problem(String text) {
        if (text.equals(loggedProblem)) return;
        loggedProblem = text;
        ReportLog.w(TAG, text);
    }
}
