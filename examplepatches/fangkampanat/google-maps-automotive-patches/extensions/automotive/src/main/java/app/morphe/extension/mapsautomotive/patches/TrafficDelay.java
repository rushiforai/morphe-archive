package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.CharacterStyle;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Utils;

/**
 * Traffic delay and trip bar (patch "Traffic delay and trip bar", from PR #35; switch "traffic_delay"): "(+N min)"
 * after the travel time when traffic makes the rest of the route slower than usual (N >= 1), N rounded up. When Google
 * shows the time in a traffic color (not green), at least (+1 min) shows, so a colored time never stands without an
 * explanation; with the time green, only a delay of a full minute or more shows. The (+N) takes the time's color.
 * <p>
 * Google's own numbers (Maps 26.11.300005.E names in brackets): the route holds two remaining-time tables over the
 * distance along the route, the live one with traffic (mqf.ag, from Google's live updates) and the one built from the
 * steps' normal durations (mqf.af; they add up to the route's normal time, the one Google's time color is measured
 * against). For the navigation state the box shows (the guidance's current state, wln.d(), so the alternative route's
 * state never leaks in), at its metersFromStart: delay = live remaining - normal remaining. Without a live table (no
 * traffic data) nothing is shown. Computed at every guidance update, so it grows and shrinks with the traffic ahead.
 * <p>
 * The normal time already has the usual rush hour in it. The Settings row can count from Google's lowest time for the
 * route instead (PR #37): the normal remaining time x lowest / normal of the route's summary ({@link Lowest}), one
 * share for the whole route, so on a mixed trip the N of the part ahead is an estimate.
 * <p>
 * Shown in the navigation box on the main screen ({@link #withNavDelaySpanned}); the instrument cluster's map keeps
 * its own copy of the box unchanged.
 * <p>
 * The Settings row "Traffic delay and trip bar" has a switch for each {@link #PARTS part}, all off by default: the (+N),
 * the trip progress bar ({@link TripProgressBar}, in Maps' trip card or at the edge of the map) and the waits colored on Maps' route line like on the bar ({@link
 * #lineStretches}, {@link RouteTraffic}; they come and go when Maps next draws the line). The (+N) and the bar change at
 * once. Safe mode or the report screen's switch turns all of it off.
 */
public final class TrafficDelay {
    private static final String TAG = "MorpheTrafficDelay";
    private static final String PREFS = "morphe_traffic_delay";
    /** The parts with a switch of their own, by their keys in the preferences. */
    static final String DELAY = "delay", BAR = "bar", LINE = "line";
    private static final String[] PARTS = {DELAY, BAR, LINE};
    /** The one switch for all of them before 0.2.4: a part the owner has not switched since follows it. */
    private static final String KEY_ON = "on";
    /** What the (+N) counts from: "normal" (Google's usual time, the default) or "lowest" (Google's fastest time). */
    private static final String KEY_BASELINE = "baseline", NORMAL = "normal", LOWEST = "lowest";
    /** The owner's choice of these, read once; and the one the last update really used, null without a delay. */
    private static volatile String baselineChoice, baselineUsed;
    /** Where the bar shows: "card" (a thin line in Maps' trip card, the default) or "edge" (of the map). */
    private static final String KEY_PLACE = "bar_place", CARD = "card", EDGE = "edge";
    /** The owner's choice of these, read once. */
    private static volatile String placeChoice;
    private static volatile Lowest routeLowest;
    /** The parts the owner turned on, read once from the preferences (never changed in place). */
    private static volatile Set<String> on;
    /** Whether safe mode lets them run, read once. */
    private static volatile Boolean allowed;
    private static final long FRESH_MS = 60_000, LOG_MS = 60_000;
    private static final Pattern ISO = Pattern.compile("PT(?:(-?\\d+)H)?(?:(-?\\d+)M)?(?:(-?[\\d.]+)S)?");

    private static volatile long liveDelaySeconds = -1;
    private static volatile long liveAt, logAt;
    private static volatile long loggedDelayMinutes = -2;
    private static volatile String loggedNav = "", loggedCluster = "", lastProblem = "";
    private static volatile int updates;
    /** Delay label colors for the trip progress bar: Google's orange, and a red close to Google's. */
    static final int ORANGE = 0xFFF3B713, RED = 0xFFEA4335;
    static final long RED_FROM_MINUTES = 10;
    /** The trip progress bar gets the tables at most this often (a route can have thousands of points). */
    private static final long BAR_MS = 2_000;
    private static volatile long barAt;
    /** The N for the main screen's nav box now (0 for none), also while only the bar shows: its labels add up to it. */
    static volatile long shownMinutes;
    /** Maps' travel time is in Thai ("นาที"): the (+N) and the bar's labels follow it. */
    private static volatile boolean thaiTime;
    /** The nav box time's last logged color (ARGB), so each color change is logged once. */
    private static volatile int loggedColor;
    private static volatile boolean colorLogged;
    private static volatile Object navOwner;
    private static final Map<Class<?>, Field> contextFields = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> secondsGetters = new ConcurrentHashMap<>();
    // Reflection on Maps' classes, resolved once.
    private static volatile Method currentState, tableRemaining, tableFromSteps;
    private static volatile Field stateRoute, stateMeters, routeLive, routeNormal, routeSteps;
    private static final Map<Object, Object> builtNormal = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private TrafficDelay() {
    }

    /** Replaced by the patch: the route's live (with traffic) remaining-time table field. */
    public static String liveTableField() {
        return "";
    }

    /** Replaced by the patch: the route's normal (step) remaining-time table field. */
    public static String normalTableField() {
        return "";
    }

    /**
     * Replaced by the patch: Maps' names for a table's points, separated by spaces: 0 the table's list of points; in a
     * point 1 the meters from the route's start and 2 the time remaining there, in nanoseconds.
     */
    public static String tablePointNames() {
        return "";
    }

    /** Replaced by the patch: the navigation state's metersFromStart field. */
    public static String metersFromStartField() {
        return "";
    }

    /**
     * Replaced by the patch: Maps' names for {@link RouteTraffic}, separated by spaces: 0 the route's live traffic
     * message; in it 1 the holder of the slow stretches and 2 its list; in a stretch 3 the style, 4 the start (m from the
     * route's start) and 5 the length (m); 6 class#method from a style's number to its constant; 7 the notice class,
     * 8 its kind, and 9 class#method from a kind's number to its constant; 10 the stretch class and 11 its field of
     * present values.
     */
    public static String trafficNames() {
        return "";
    }

    /**
     * Replaced by the patch: Maps' names for the route's summary, separated by spaces: 0 the route's legs field; on the
     * legs object 1 the whole trip's summary, 2 the number of legs, 3 a leg by its index; 4 a leg's summary; in a
     * summary 5 the normal time and 6 the traffic block; 7 the block's lowest time; 8 class#method of Maps' converter
     * from its Duration message to a Duration.
     */
    public static String routeSummaryNames() {
        return "";
    }

    /** Called at the end of every guidance constructor (the state the box shows, plus alternatives). Never throws. */
    public static void onGuidance(Object guidance) {
        try {
            if (!enabled()) return;
            Object state = state(guidance);
            if (state == null) return;
            resolveState(state);
            Object route = stateRoute.get(state);
            if (route == null) return;
            double meters = stateMeters.getDouble(state);
            resolveRoute(route);
            Object live = routeLive.get(route);
            Object normal = normalTable(route);
            if (live == null || normal == null) {
                // No delay known: nothing shows, not even (+1 min) beside a traffic color.
                liveDelaySeconds = -1;
                baselineUsed = null;
                liveAt = System.currentTimeMillis();
                problem(live == null ? "no live traffic table on the route (no +N)" : "no normal-time table on the route (no +N)");
                return;
            }
            long withTraffic = seconds(tableRemaining.invoke(live, meters));
            long usual = seconds(tableRemaining.invoke(normal, meters));
            Lowest from = LOWEST.equals(baselineChoice()) ? lowestOf(route, normal) : null;
            double share = from == null ? 1 : from.share;
            baselineUsed = from != null && from.known ? LOWEST : NORMAL;
            long base = Math.round(usual * share);
            long delay = Math.max(0, withTraffic - base);
            long nowBar = android.os.SystemClock.elapsedRealtime();
            if (nowBar - barAt >= BAR_MS) {
                barAt = nowBar;
                int[][] slow = RouteTraffic.stretches(route, routeSteps == null ? null : routeSteps.get(route), live, normal);
                if (enabled(BAR)) TripProgressBar.update(live, normal, slow, meters, share);
            }
            liveDelaySeconds = delay;
            liveAt = System.currentTimeMillis();
            updates++;
            long minutes = (delay + 59) / 60;
            long now = System.currentTimeMillis();
            if (minutes != loggedDelayMinutes || now - logAt >= LOG_MS) {
                loggedDelayMinutes = minutes;
                logAt = now;
                ReportLog.i(TAG, "delay " + delay + " s (" + minutes + " min): remaining with traffic " + withTraffic
                        + " s, normal " + usual + " s, " + (from == null ? "" : "counted from " + base + " s (" + from.text + "), ")
                        + "at " + Math.round(meters) + " m from start");
            }
        } catch (Throwable t) {
            problem("onGuidance failed: " + t);
        }
    }

    /** Injection point: whether Maps guides now (its speed limit source switches between the route and the road). */
    public static void guidance(boolean on) {
        try {
            TripProgressBar.guidance(on);
        } catch (Throwable t) {
            problem("guidance failed: " + t);
        }
    }

    /** Injection point: Maps is about to draw [route]'s line with Google's slow stretches; returns the ones to draw. */
    public static Collection<?> lineStretches(Object route, Collection<?> google) {
        try {
            return enabled(LINE) ? RouteTraffic.line(route, google) : google;
        } catch (Throwable t) {
            problem("lineStretches failed: " + t);
            return google;
        }
    }

    /** The route's remaining-time tables {live, normal}, null where it has none. */
    static Object[] tables(Object route) throws Exception {
        resolveRoute(route);
        return new Object[]{routeLive.get(route), normalTable(route)};
    }

    /** Injection point: Maps' filter for the notices on a route starts with [notice]; only counted. */
    public static void noticeCheck(Object notice) {
        RouteTraffic.noticeCheck(notice);
    }

    /** Injection point: the filter's answer, true to hide the notice. */
    public static void noticeChecked(boolean hide) {
        RouteTraffic.noticeChecked(hide);
    }

    /** Google's lowest time for one route as a share of its normal time; 1 and not known when Maps has no fitting one. */
    private static final class Lowest {
        final WeakReference<Object> route;
        final boolean known;
        final double share;
        final String text;

        Lowest(Object route, boolean known, double share, String text) {
            this.route = new WeakReference<>(route);
            this.known = known;
            this.share = share;
            this.text = text;
        }
    }

    /**
     * The route's lowest time, read once per route: from the whole trip's summary, or the legs' summaries added up when
     * that one does not fit the route's normal table (a route with stops). Neither fits: the normal time.
     */
    private static Lowest lowestOf(Object route, Object normalTable) {
        Lowest last = routeLowest;
        if (last != null && last.route.get() == route) return last;
        Lowest found;
        try {
            long total = seconds(tableRemaining.invoke(normalTable, 0d));
            String[] names = routeSummaryNames().split(" ");
            Object legs = field(route, names[0]);
            int count = (Integer) method(legs, names[2]).invoke(legs);
            long[] trip = summaryTimes(method(legs, names[1]).invoke(legs), names);
            long[] sum = {0, 0};
            boolean every = count > 0;
            for (int i = 0; i < count; i++) {
                Object leg = method(legs, names[3], int.class).invoke(legs, i);
                long[] times = summaryTimes(method(leg, names[4]).invoke(leg), names);
                every &= times[0] > 0;
                sum[0] += times[0];
                sum[1] += times[1];
            }
            if (!every) sum[0] = 0;
            long[] use = fits(trip, total) ? trip : fits(sum, total) ? sum : null;
            String text = "lowest/normal trip " + trip[0] + "/" + trip[1] + " s, " + count + " leg(s) " + sum[0] + "/" + sum[1]
                    + " s, route table " + total + " s";
            if (use == null) problem("no fitting lowest time, +N against normal: " + text);
            found = use == null ? new Lowest(route, false, 1, "normal, none fits: " + text)
                    : new Lowest(route, true, use[0] / (double) use[1], (use == trip ? "trip: " : "legs: ") + text);
        } catch (Throwable t) {
            Throwable cause = t.getCause() == null ? t : t.getCause();
            problem("lowest time failed, +N against normal: " + cause);
            found = new Lowest(route, false, 1, "normal: " + cause);
        }
        routeLowest = found;
        return found;
    }

    /** {lowest, normal} seconds that belong to this route: both known, in order, the normal within 2 % of its table. */
    private static boolean fits(long[] times, long total) {
        return times[0] > 0 && times[0] <= times[1] && Math.abs(total - times[1]) * 50 <= times[1];
    }

    /** {lowest, normal} seconds of one of Maps' summaries, 0 for a time it does not have. */
    private static long[] summaryTimes(Object summary, String[] names) throws Exception {
        Object block = field(summary, names[6]);
        return new long[]{block == null ? 0 : messageSeconds(field(block, names[7]), names[8]),
                messageSeconds(field(summary, names[5]), names[8])};
    }

    private static long messageSeconds(Object message, String converter) throws Exception {
        if (message == null) return 0;
        String[] parts = converter.split("#");
        Method m = Class.forName(parts[0], false, message.getClass().getClassLoader()).getDeclaredMethod(parts[1], message.getClass());
        m.setAccessible(true);
        return seconds(m.invoke(null, message));
    }

    static Object field(Object owner, String name) throws Exception {
        Field f = owner.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(owner);
    }

    private static Method method(Object owner, String name, Class<?>... parameters) throws Exception {
        Method m = owner.getClass().getDeclaredMethod(name, parameters);
        m.setAccessible(true);
        return m;
    }

    private static void problem(String text) {
        if (!text.equals(lastProblem)) {
            lastProblem = text;
            ReportLog.w(TAG, text);
        }
    }

    /** The guidance's current navigation state: its no-argument method returning a single state. */
    private static Object state(Object guidance) throws Exception {
        Method m = currentState;
        if (m == null || m.getDeclaringClass() != guidance.getClass()) {
            m = null;
            for (Method x : guidance.getClass().getDeclaredMethods()) {
                if (x.getParameterTypes().length == 0 && !x.getReturnType().isArray() && !x.getReturnType().isPrimitive()
                        && hasMeters(x.getReturnType())) {
                    m = x;
                    break;
                }
            }
            if (m == null) throw new IllegalStateException("no current-state method on " + guidance.getClass());
            m.setAccessible(true);
            currentState = m;
        }
        return m.invoke(guidance);
    }

    /** Another of its methods returns an enum with a field of the same name; the meters are a double. */
    private static boolean hasMeters(Class<?> c) {
        try {
            return c.getDeclaredField(metersFromStartField()).getType() == double.class;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean hasField(Class<?> c, String name) {
        try {
            c.getDeclaredField(name);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void resolveState(Object state) throws Exception {
        if (stateMeters != null && stateMeters.getDeclaringClass() == state.getClass()) return;
        Field meters = state.getClass().getDeclaredField(metersFromStartField());
        meters.setAccessible(true);
        Field route = null;
        String liveName = liveTableField();
        for (Field f : state.getClass().getDeclaredFields()) {
            if (hasField(f.getType(), liveName)) {
                route = f;
                break;
            }
        }
        if (route == null) throw new IllegalStateException("no route field on " + state.getClass());
        route.setAccessible(true);
        stateRoute = route;
        stateMeters = meters;
    }

    /** Also called by the thread that draws the route line. */
    private static synchronized void resolveRoute(Object route) throws Exception {
        if (routeLive != null && routeLive.getDeclaringClass() == route.getClass()) return;
        Field live = route.getClass().getDeclaredField(liveTableField());
        Field normal = route.getClass().getDeclaredField(normalTableField());
        live.setAccessible(true);
        normal.setAccessible(true);
        Class<?> table = live.getType();
        Method remaining = null, fromSteps = null;
        for (Method m : table.getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 1 && p[0] == double.class && m.getReturnType().getName().endsWith("Duration")) remaining = m;
            if (java.lang.reflect.Modifier.isStatic(m.getModifiers()) && p.length == 1 && p[0].isArray() && m.getReturnType() == table) fromSteps = m;
        }
        if (remaining == null) throw new IllegalStateException("no remaining-time method on " + table);
        remaining.setAccessible(true);
        Field steps = null;
        if (fromSteps != null) {
            fromSteps.setAccessible(true);
            for (Field f : route.getClass().getDeclaredFields()) {
                if (f.getType() == fromSteps.getParameterTypes()[0]) {
                    steps = f;
                    break;
                }
            }
            if (steps != null) steps.setAccessible(true);
        }
        tableRemaining = remaining;
        tableFromSteps = fromSteps;
        routeSteps = steps;
        routeLive = live;
        routeNormal = normal;
    }

    /** The route's step table; if Maps has not built it, the same table from the steps. */
    private static Object normalTable(Object route) throws Exception {
        Object normal = routeNormal.get(route);
        if (normal != null) return normal;
        normal = builtNormal.get(route);
        if (normal != null) return normal;
        if (tableFromSteps == null || routeSteps == null) return null;
        Object steps = routeSteps.get(route);
        if (steps == null) return null;
        normal = tableFromSteps.invoke(null, steps);
        if (normal != null) builtNormal.put(route, normal);
        return normal;
    }

    /** A Duration's whole seconds (getSeconds, its Method kept per class; else its ISO text), 0 for null. */
    static long seconds(Object duration) {
        if (duration == null) return 0;
        try {
            Class<?> type = duration.getClass();
            Method getter = secondsGetters.get(type);
            if (getter == null) {
                getter = type.getMethod("getSeconds");
                secondsGetters.put(type, getter);
            }
            return (Long) getter.invoke(duration);
        } catch (Throwable t) {
            return isoSeconds(duration.toString());
        }
    }

    static long isoSeconds(String iso) {
        Matcher m = ISO.matcher(iso.trim());
        if (!m.matches()) return 0;
        long h = m.group(1) == null ? 0 : Long.parseLong(m.group(1));
        long min = m.group(2) == null ? 0 : Long.parseLong(m.group(2));
        double sec = m.group(3) == null ? 0 : Double.parseDouble(m.group(3));
        return Math.round(h * 3600 + min * 60 + sec);
    }

    /**
     * "  (+N min)" for a fresh live delay, N rounded up; else "". [trafficColor]: Google shows the time in a traffic
     * color, which shows at least (+1 min); otherwise only a delay of a full minute or more shows.
     */
    static String suffix(boolean trafficColor) {
        long minutes = minutes(trafficColor);
        return minutes >= 1 ? "  (" + label(minutes) + ")" : "";
    }

    /** "+N min", or "+N นาที" when Maps' travel time is in Thai (the trip bar's labels too). */
    static String label(long minutes) {
        return "+" + minutes + (thaiTime ? " นาที" : " min");
    }

    /** Whether a text has a Thai letter. */
    private static boolean hasThai(CharSequence text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\u0E00' && c <= '\u0E7F') return true;
        }
        return false;
    }

    /** N for {@link #suffix}, 0 for none. */
    static long minutes(boolean trafficColor) {
        long live = liveDelaySeconds;
        if (live < 0 || System.currentTimeMillis() - liveAt > FRESH_MS) return 0;
        long up = (live + 59) / 60;
        if (trafficColor) return Math.max(1, up);
        return live >= 60 ? up : 0;
    }

    /** Why the suffix is what it is, for the log; without the seconds, which change at every update. */
    private static String why(boolean trafficColor) {
        long live = liveDelaySeconds;
        if (live < 0) return "no delay known";
        long age = System.currentTimeMillis() - liveAt;
        if (age > FRESH_MS) return "delay is stale";
        return trafficColor ? "traffic color" : "green or no color";
    }

    /**
     * Whether a color is one of Google's traffic colors (orange, red) rather than green or neutral: red clearly
     * above green. Green has green on top; white, grey and black have all three about equal.
     */
    static boolean isTrafficColor(int argb) {
        int r = (argb >> 16) & 0xff, g = (argb >> 8) & 0xff;
        return r - g > 40;
    }

    /** Called right before {@link #withNavDelaySpanned} with the text holder (Maps' status panel model). */
    public static void navOwner(Object owner) {
        navOwner = owner;
    }

    /** The navigation box's travel time on the main screen; the added text takes the time's color. Never throws. */
    public static CharSequence withNavDelaySpanned(CharSequence travelTime) {
        Object owner = navOwner;
        navOwner = null;
        if (travelTime == null) return null;
        try {
            if (!enabled()) {
                shownMinutes = 0;
                return travelTime;
            }
            boolean cluster = owner != null && onCluster(owner);
            if (!cluster) thaiTime = hasThai(travelTime);
            Integer color = timeColor(travelTime);
            boolean trafficColor = color != null && isTrafficColor(color);
            if (!cluster) logColor(color, trafficColor);
            String extra = cluster ? "" : suffix(trafficColor);
            String decision = (cluster ? "cluster box" : "nav box") + " -> '" + extra + "' (" + why(trafficColor) + ")"
                    + (cluster || enabled(DELAY) ? "" : ", for the bar only");
            // Only when the text or its reason changes. One "last logged" per box: the main screen's and the cluster's
            // boxes redraw in turn.
            if (cluster ? !decision.equals(loggedCluster) : !decision.equals(loggedNav)) {
                if (cluster) loggedCluster = decision;
                else loggedNav = decision;
                ReportLog.i(TAG, decision + (liveDelaySeconds < 0 ? "" : ", delay " + liveDelaySeconds + " s"));
            }
            if (!cluster) shownMinutes = extra.isEmpty() ? 0 : minutes(trafficColor);
            if (cluster || extra.isEmpty() || !enabled(DELAY)) return travelTime;
            SpannableStringBuilder out = new SpannableStringBuilder(travelTime);
            int start = out.length();
            out.append(extra);
            if (color != null) {
                out.setSpan(new ForegroundColorSpan(color), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            return out;
        } catch (Throwable t) {
            problem("nav box failed: " + t);
            return travelTime;
        }
    }

    /**
     * The color Google gives the time, null without one. Maps wraps the ForegroundColorSpan in another character
     * style (CharacterStyle.wrap; wyf compares getUnderlying(), 26.11.300005.E), which getSpans for
     * ForegroundColorSpan does not find, so every character style is unwrapped.
     */
    static Integer timeColor(CharSequence time) {
        try {
            if (!(time instanceof Spanned)) return null;
            Spanned spanned = (Spanned) time;
            for (CharacterStyle style : spanned.getSpans(0, spanned.length(), CharacterStyle.class)) {
                CharacterStyle underlying = style.getUnderlying();
                if (underlying instanceof ForegroundColorSpan) return ((ForegroundColorSpan) underlying).getForegroundColor();
            }
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Each change of the nav box time's color, with the delay at that moment. */
    private static void logColor(Integer color, boolean trafficColor) {
        int value = color == null ? 0 : color;
        if (colorLogged && value == loggedColor) return;
        colorLogged = true;
        loggedColor = value;
        ReportLog.i(TAG, "nav box time color " + (color == null ? "none" : String.format("#%08X", value))
                + (trafficColor ? " (traffic)" : "") + ", delay " + liveDelaySeconds + " s");
    }

    /** The holder belongs to the instrument cluster's map: its Context chain has "Cluster" in a class name. */
    static boolean onCluster(Object owner) {
        try {
            Field f = contextFields.get(owner.getClass());
            if (f == null) {
                for (Class<?> c = owner.getClass(); c != null && f == null; c = c.getSuperclass()) {
                    for (Field x : c.getDeclaredFields()) {
                        if (Context.class.isAssignableFrom(x.getType())) {
                            x.setAccessible(true);
                            f = x;
                            break;
                        }
                    }
                }
                if (f == null) return false;
                contextFields.put(owner.getClass(), f);
            }
            Object ctx = f.get(owner);
            for (int i = 0; ctx != null && i < 8; i++) {
                if (ctx.getClass().getName().contains("Cluster")) return true;
                if (!(ctx instanceof ContextWrapper)) break;
                ctx = ((ContextWrapper) ctx).getBaseContext();
            }
        } catch (Throwable t) {
            problem("onCluster: " + t);
        }
        return false;
    }

    // ---- Switch and settings row ----

    /** Whether any part runs: the owner's choices (off by default) and safe mode, each read once. */
    static boolean enabled() {
        Set<String> parts = on;
        if (parts == null) {
            if (!Utils.isContextSet()) return false;
            parts = chosen(Utils.getContext());
            on = parts;
            ReportLog.i(TAG, "Traffic delay and trip bar: on " + parts);
        }
        if (parts.isEmpty()) return false;
        Boolean safe = allowed;
        if (safe == null) {
            safe = SafeMode.on(SafeMode.TRAFFIC_DELAY);
            allowed = safe;
            if (!safe) ReportLog.i(TAG, "off for now (safe mode or the report screen's switch)");
        }
        return safe;
    }

    /** Whether this one of the {@link #PARTS} runs. */
    static boolean enabled(String part) {
        if (!enabled()) return false;
        Set<String> parts = on;
        return parts != null && parts.contains(part);
    }

    private static Set<String> chosen(Context context) {
        Set<String> parts = new LinkedHashSet<>();
        for (String part : PARTS) if (chosen(context, part)) parts.add(part);
        return parts;
    }

    private static boolean chosen(Context context, String part) {
        SharedPreferences prefs = prefs(context);
        return prefs.getBoolean(part, prefs.getBoolean(KEY_ON, false));
    }

    /** "normal" (default) or "lowest", read once. */
    static String baselineChoice() {
        String value = baselineChoice;
        if (value == null) {
            if (!Utils.isContextSet()) return NORMAL;
            value = baseline(Utils.getContext());
            baselineChoice = value;
            ReportLog.i(TAG, "baseline: " + value + " time");
        }
        return value;
    }

    static String baseline(Context context) {
        return LOWEST.equals(prefs(context).getString(KEY_BASELINE, NORMAL)) ? LOWEST : NORMAL;
    }

    private static void setBaseline(Context context, String value) {
        prefs(context).edit().putString(KEY_BASELINE, value).apply();
        baselineChoice = value;
        ReportLog.i(TAG, "baseline -> " + value + " time");
    }

    /** Whether the owner has the bar in Maps' trip card (the default) rather than at the edge of the map. */
    static boolean barInCard() {
        String value = placeChoice;
        if (value == null) {
            if (!Utils.isContextSet()) return true;
            value = place(Utils.getContext());
            placeChoice = value;
            ReportLog.i(TAG, "bar place: " + value);
        }
        return CARD.equals(value);
    }

    private static String place(Context context) {
        return EDGE.equals(prefs(context).getString(KEY_PLACE, CARD)) ? EDGE : CARD;
    }

    /** From the dialog, main thread. */
    private static void setPlace(Context context, String value) {
        prefs(context).edit().putString(KEY_PLACE, value).apply();
        placeChoice = value;
        ReportLog.i(TAG, "bar place -> " + value);
        TripProgressBar.placeChanged();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** From the dialog, main thread. */
    private static void setChosen(Context context, String part, boolean value) {
        prefs(context).edit().putBoolean(part, value).apply();
        on = chosen(context);
        if (!enabled()) shownMinutes = 0;
        if (!enabled(BAR)) TripProgressBar.hideSwitchedOff();
        ReportLog.i(TAG, "switch " + part + " -> " + (value ? "on" : "off"));
    }

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("Traffic delay and trip bar", "เวลาที่รถติดเพิ่มและแถบการเดินทาง",
                "Retraso del tráfico y barra del viaje");
    }

    /** Injection point: the row subtitle. */
    public static String getSettingsSummary(Context context) {
        return summary(context, UiDensityPatch.language(context));
    }

    // The row's own text (the row is found by it to change it in place).
    private static String summary(Context context, AppLanguage.Language language) {
        if (!SafeMode.on(context, SafeMode.TRAFFIC_DELAY)) {
            return language.choose("Off for now (back on in ", "ปิดชั่วคราว (เปิดคืนใน ", "Desactivado por ahora (se reactiva en ")
                    + ReportPatch.reportPlace(context, language) + ")";
        }
        Set<String> parts = chosen(context);
        // Not a bare "Off": other rows show that, and the row is found by its text to change it in place.
        if (parts.isEmpty()) return language.choose("Off · no (+N min), trip bar or colored waits",
                "ปิด · ไม่มี (+N นาที) แถบการเดินทาง และสีจุดรอ",
                "Desactivado · sin (+N min), barra del viaje ni esperas de color");
        List<String> names = new ArrayList<>();
        if (parts.contains(DELAY)) names.add(language.choose("(+N min)", "(+N นาที)", "(+N min)"));
        if (parts.contains(BAR)) names.add(language.choose("trip bar", "แถบการเดินทาง", "barra del viaje"));
        if (parts.contains(LINE)) names.add(language.choose("waits on the route line", "สีจุดรอบนเส้นนำทาง", "esperas en la ruta"));
        return language.choose("On · ", "เปิด · ", "Activado · ") + String.join(", ", names);
    }

    /** Injection point: the row's click action. */
    public static Runnable getSettingsAction(Context context, View container) {
        return () -> show(context, container);
    }

    private static void show(Context context, View container) {
        Activity activity = UiDensityPatch.findActivity(context);
        if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
        if (activity == null || activity.isFinishing()) {
            ReportLog.w(TAG, "No activity for the traffic delay dialog: " + context);
            return;
        }
        Activity host = activity;
        AppLanguage.Language language = UiDensityPatch.language(host);
        String before = summary(host, language);
        M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
        if (!SafeMode.on(host, SafeMode.TRAFFIC_DELAY)) {
            builder.setMessage(before).setPositiveButton(language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null).show();
            return;
        }
        // The builder's context and colors (Maps' night or day), so the views match the dialog.
        Context themed = builder.getContext();
        M3.Colors colors = builder.colors();
        LinearLayout content = new LinearLayout(themed);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(M3.px(themed, 24), M3.px(themed, 8), M3.px(themed, 24), M3.px(themed, 8));
        ScrollView root = new ScrollView(themed);
        root.addView(content);
        View baselines = baselines(host, themed, colors, language);
        // The line in the trip card has no minutes to count.
        Runnable counted = () -> baselines.setVisibility(chosen(host, DELAY) || chosen(host, BAR) && TripProgressBar.hasMinutes()
                ? View.VISIBLE : View.GONE);
        View places = places(host, themed, colors, language, counted);
        Runnable update = () -> {
            places.setVisibility(chosen(host, BAR) ? View.VISIBLE : View.GONE);
            counted.run();
        };
        for (String part : PARTS) {
            content.addView(switchRow(host, themed, colors, part, language, update));
            if (part.equals(BAR)) content.addView(places);
        }
        content.addView(baselines);
        update.run();
        builder.setView(root)
                .setPositiveButton(language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null)
                .setOnDismissListener(dialog -> {
                    // Maps builds the row once per visit: its subtitle is changed in place.
                    TextView row = findText(container != null ? container : host.getWindow().getDecorView(), before);
                    if (row != null) row.setText(summary(host, language));
                })
                .show();
    }

    private static String title(String part, AppLanguage.Language language) {
        switch (part) {
            case DELAY: return language.choose("(+N min) after the travel time", "(+N นาที) หลังเวลาเดินทาง",
                    "(+N min) tras el tiempo de viaje");
            case BAR: return language.choose("Trip bar", "แถบการเดินทาง", "Barra del viaje");
            default: return language.choose("Long waits on the route line", "สีจุดที่รอนานบนเส้นนำทาง", "Esperas largas en la ruta");
        }
    }

    private static String explanation(String part, AppLanguage.Language language) {
        switch (part) {
            case DELAY: return language.choose("The time traffic ahead adds", "เวลาที่รถติดข้างหน้าทำให้นานขึ้น",
                    "El tiempo extra que añade el tráfico delante");
            case BAR:
                return language.choose("The whole trip in one bar, slow stretches and long waits in orange or red",
                        "ทั้งทริปในแถบเดียว ช่วงที่ช้าและจุดที่รอนานเป็นสีส้มหรือแดง",
                        "Todo el viaje en una barra; tramos lentos y esperas largas en naranja o rojo");
            default:
                return language.choose("Long waits, such as at traffic lights, in orange or red. Off, Google's own traffic colors stay",
                        "จุดที่รอนาน เช่นไฟแดง เป็นสีส้มหรือแดง ปิดแล้วยังเห็นสีรถติดของ Google",
                        "Esperas largas, como semáforos, en naranja o rojo. Desactivado, quedan los colores de tráfico de Google");
        }
    }

    // One part: its title, what it shows and a switch; the whole row is the touch target.
    private static View switchRow(Activity host, Context themed, M3.Colors colors, String part, AppLanguage.Language language, Runnable changed) {
        LinearLayout row = new LinearLayout(themed);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(M3.px(themed, 64));
        row.setPadding(0, M3.px(themed, 8), 0, M3.px(themed, 8));
        M3.selectable(row, colors);
        LinearLayout texts = new LinearLayout(themed);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = M3.text(themed, 18, colors.onSurface, false);
        title.setText(title(part, language));
        texts.addView(title);
        TextView status = M3.text(themed, 14, colors.onSurfaceVariant, false);
        status.setLineSpacing(0, 1.2f);
        status.setText(explanation(part, language));
        texts.addView(status);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        M3.Switch toggle = new M3.Switch(themed, colors);
        toggle.setClickable(false);
        toggle.setFocusable(false);
        toggle.setChecked(chosen(host, part));
        row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setOnClickListener(view -> {
            boolean value = !chosen(host, part);
            setChosen(host, part, value);
            toggle.setChecked(value);
            changed.run();
            ReportBuilder.saveSnapshot(host.getApplicationContext(), true);
        });
        return row;
    }

    // Where the bar shows; shown while it is on.
    private static View places(Activity host, Context themed, M3.Colors colors, AppLanguage.Language language, Runnable changed) {
        return choice(host, themed, colors, language.choose("Where the bar shows", "ตำแหน่งแถบ", "Dónde se muestra la barra"),
                new String[]{CARD, EDGE},
                language.choose(new String[]{"Above the buttons", "Map edge"}, new String[]{"เหนือปุ่ม", "ริมแผนที่"},
                        new String[]{"Sobre los botones", "Borde del mapa"}),
                language.choose(new String[]{"A thin line in the travel time box", "A larger bar at the edge of the map, with the minutes each slow stretch adds"},
                        new String[]{"เส้นบางในกรอบเวลาเดินทาง", "แถบใหญ่ที่ขอบแผนที่ บอกนาทีที่เพิ่มของแต่ละช่วงด้วย"},
                        new String[]{"Una línea fina en el cuadro de tiempo de viaje",
                                "Una barra más grande en el borde del mapa, con los minutos que añade cada tramo lento"}),
                () -> place(host), value -> {
                    setPlace(host, value);
                    changed.run();
                });
    }

    // What the (+N) and the minutes beside the bar at the edge count from; shown while one of the two is on.
    private static View baselines(Activity host, Context themed, M3.Colors colors, AppLanguage.Language language) {
        return choice(host, themed, colors, language.choose("Count the added minutes from", "นับนาทีที่เพิ่มจาก",
                        "Contar los minutos añadidos desde"), new String[]{NORMAL, LOWEST},
                language.choose(new String[]{"Usual time", "Fastest time"}, new String[]{"เวลาปกติ", "เวลาที่เร็วที่สุด"},
                        new String[]{"Tiempo habitual", "Tiempo más rápido"}),
                language.choose(new String[]{"Google's usual time, which already has everyday traffic in it", "Google's fastest time, so everyday traffic counts too"},
                        new String[]{"เวลาปกติของ Google ซึ่งรวมรถติดประจำวันแล้ว", "เวลาที่เร็วที่สุดของ Google นับรถติดประจำวันด้วย"},
                        new String[]{"El tiempo habitual de Google, que ya incluye el tráfico diario",
                                "El tiempo más rápido de Google, así que el tráfico diario también cuenta"}),
                () -> baseline(host), value -> setBaseline(host, value));
    }

    // One of [values] as a segmented button under [title], with a line about the chosen one.
    static View choice(Activity host, Context themed, M3.Colors colors, String title, String[] values, String[] names,
                               String[] captions, Supplier<String> chosen, Consumer<String> choose) {
        LinearLayout section = new LinearLayout(themed);
        section.setOrientation(LinearLayout.VERTICAL);
        TextView label = M3.label(themed, colors, title);
        label.setPadding(0, M3.px(themed, 12), 0, M3.px(themed, 8));
        section.addView(label);
        LinearLayout row = new LinearLayout(themed);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView[] segments = new TextView[values.length];
        TextView caption = M3.text(themed, 14, colors.onSurfaceVariant, false);
        caption.setLineSpacing(0, 1.2f);
        caption.setPadding(0, M3.px(themed, 4), 0, M3.px(themed, 8));
        Runnable update = () -> {
            String now = chosen.get();
            for (int i = 0; i < values.length; i++) {
                M3.segment(segments[i], colors, values[i].equals(now), i == 0, i == values.length - 1);
                if (values[i].equals(now)) caption.setText(captions[i]);
            }
        };
        for (int i = 0; i < values.length; i++) {
            String value = values[i];
            TextView segment = M3.text(themed, 15, colors.onSurface, false);
            segment.setGravity(Gravity.CENTER);
            segment.setMinHeight(M3.px(themed, 48));
            segment.setPadding(M3.px(themed, 8), M3.px(themed, 4), M3.px(themed, 8), M3.px(themed, 4));
            segment.setText(names[i]);
            segment.setOnClickListener(view -> {
                if (value.equals(chosen.get())) return;
                choose.accept(value);
                update.run();
                ReportBuilder.saveSnapshot(host.getApplicationContext(), true);
            });
            // The segments share their border: the second overlaps the first by the stroke.
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
            params.setMargins(i == 0 ? 0 : -Math.max(1, M3.px(themed, 1)), M3.px(themed, 4), 0, M3.px(themed, 4));
            row.addView(segment, params);
            segments[i] = segment;
        }
        section.addView(row);
        section.addView(caption);
        update.run();
        return section;
    }

    /** The first TextView under [view] showing exactly [text]. */
    static TextView findText(View view, String text) {
        if (view instanceof TextView) {
            CharSequence shown = ((TextView) view).getText();
            return shown != null && text.contentEquals(shown) ? (TextView) view : null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView found = findText(group.getChildAt(index), text);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** For the problem report (main process). No position: seconds, minutes and counts only. */
    static JSONObject report(Context context) throws JSONException {
        long live = liveDelaySeconds, at = liveAt;
        return new JSONObject()
                .put("chosen", !chosen(context).isEmpty())
                .put("baseline", baseline(context))
                .put("baseline_used", baselineUsed == null ? JSONObject.NULL : baselineUsed)
                .put("on", SafeMode.on(context, SafeMode.TRAFFIC_DELAY) && !chosen(context).isEmpty())
                .put("parts", new JSONArray(chosen(context)))
                .put("updates", updates)
                .put("delay_s", live >= 0 ? live : JSONObject.NULL)
                .put("delay_age_s", at > 0 ? (System.currentTimeMillis() - at) / 1000 : JSONObject.NULL)
                .put("shown_minutes", shownMinutes)
                .put("time_color", colorLogged ? String.format("#%08X", loggedColor) : JSONObject.NULL)
                .put("problem", lastProblem.isEmpty() ? JSONObject.NULL : lastProblem)
                .put("bar", TripProgressBar.report())
                .put("route_line", RouteTraffic.lineReport())
                .put("notices", RouteTraffic.report());
    }
}
