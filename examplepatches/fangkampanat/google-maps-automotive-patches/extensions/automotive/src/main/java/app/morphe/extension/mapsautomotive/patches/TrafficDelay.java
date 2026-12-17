package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.CharacterStyle;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Utils;

/**
 * Traffic delay and trip bar (patch "Traffic delay and trip bar", from PR #35; switch "traffic_delay"): "(+N min)"
 * after the travel time when traffic makes the rest of the route slower than usual (N >= 1), N rounded up. When Google
 * shows the time in a traffic color (not green), at least (+1 min) shows, so a colored time never stands without an
 * explanation; with the time green, only a delay of a full minute or more shows. The (+N) takes the time's color.
 * <p>
 * Google's own numbers (Maps 26.10.120003.E names in brackets): the route holds two remaining-time tables over the
 * distance along the route, the live one with traffic (nbm.ag, from Google's live updates) and the one built from the
 * steps' normal durations (nbm.af; they add up to the route's normal time, the one Google's time color is measured
 * against). For the navigation state the box shows (the guidance's current state, wvn.d(), so the alternative route's
 * state never leaks in), at its metersFromStart: delay = live remaining - normal remaining. Without a live table (no
 * traffic data) nothing is shown. Computed at every guidance update, so it grows and shrinks with the traffic ahead.
 * <p>
 * Shown in the navigation box on the main screen ({@link #withNavDelaySpanned}); the instrument cluster's map keeps
 * its own copy of the box unchanged. One switch for the (+N) and the trip progress bar ({@link TripProgressBar}):
 * Settings row "Traffic delay and trip bar", off by default, applied at once; safe mode or the report screen's switch
 * turns it off. Off leaves Google's travel time as it is and stops feeding the bar, which hides itself once no update
 * has come for 20 s.
 */
public final class TrafficDelay {
    private static final String TAG = "MorpheTrafficDelay";
    private static final String PREFS = "morphe_traffic_delay";
    private static final String KEY_ON = "on";
    /** The owner's choice, read once from the preferences; and whether safe mode lets it run, read once. */
    private static volatile Boolean on, allowed;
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
    /** The N the main screen's nav box shows now (0 for none); the trip bar's labels add up to it. */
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

    /** Replaced by the patch: the navigation state's metersFromStart field. */
    public static String metersFromStartField() {
        return "";
    }

    /** Replaced by the patch: the route step's distance from the previous step, meters (int). */
    public static String stepDistanceField() {
        return "";
    }

    /** Replaced by the patch: the route step's speed limit changes (a List). */
    public static String stepSpeedLimitsField() {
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
                liveAt = System.currentTimeMillis();
                problem(live == null ? "no live traffic table on the route (no +N)" : "no normal-time table on the route (no +N)");
                return;
            }
            long withTraffic = seconds(tableRemaining.invoke(live, meters));
            long usual = seconds(tableRemaining.invoke(normal, meters));
            long delay = Math.max(0, withTraffic - usual);
            long nowBar = android.os.SystemClock.elapsedRealtime();
            if (nowBar - barAt >= BAR_MS) {
                barAt = nowBar;
                TripProgressBar.update(live, normal, routeSteps == null ? null : routeSteps.get(route), meters);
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
                        + " s, normal " + usual + " s, at " + Math.round(meters) + " m from start");
            }
        } catch (Throwable t) {
            problem("onGuidance failed: " + t);
        }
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
                        && hasField(x.getReturnType(), metersFromStartField())) {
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

    private static void resolveRoute(Object route) throws Exception {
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

    /** The route's step table; Maps builds it lazily, so build the same table from the steps if missing. */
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

    /** Why the suffix is what it is, for the log. */
    private static String why(boolean trafficColor) {
        long live = liveDelaySeconds;
        if (live < 0) return "no delay known";
        long age = System.currentTimeMillis() - liveAt;
        if (age > FRESH_MS) return "delay is stale";
        return "delay " + live + " s, " + (trafficColor ? "traffic color" : "green or no color");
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
            String decision = (cluster ? "cluster box" : "nav box") + " -> '" + extra + "' (" + why(trafficColor) + ")";
            // One "last logged" per box: the main screen's and the cluster's boxes redraw in turn.
            if (cluster ? !decision.equals(loggedCluster) : !decision.equals(loggedNav)) {
                if (cluster) loggedCluster = decision;
                else loggedNav = decision;
                ReportLog.i(TAG, decision);
            }
            if (!cluster) shownMinutes = extra.isEmpty() ? 0 : minutes(trafficColor);
            if (cluster || extra.isEmpty()) return travelTime;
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
     * style (CharacterStyle.wrap; xhu compares getUnderlying(), 26.10.120003.E), which getSpans for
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

    /** Whether it runs: the owner's choice (off by default) and safe mode, each read once. */
    static boolean enabled() {
        Boolean value = on;
        if (value == null) {
            if (!Utils.isContextSet()) return false;
            value = chosen(Utils.getContext());
            on = value;
            ReportLog.i(TAG, "Traffic delay and trip bar " + (value ? "on" : "off"));
        }
        if (!value) return false;
        Boolean safe = allowed;
        if (safe == null) {
            safe = SafeMode.on(SafeMode.TRAFFIC_DELAY);
            allowed = safe;
            if (!safe) ReportLog.i(TAG, "off for now (safe mode or the report screen's switch)");
        }
        return safe;
    }

    static boolean chosen(Context context) {
        return prefs(context).getBoolean(KEY_ON, false);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static void setChosen(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_ON, value).apply();
        on = value;
        if (!value) shownMinutes = 0;
        ReportLog.i(TAG, "switch -> " + (value ? "on" : "off"));
    }

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.isThai(context) ? "เวลาที่รถติดเพิ่มและแถบการเดินทาง" : "Traffic delay and trip bar";
    }

    /** Injection point: the row subtitle. */
    public static String getSettingsSummary(Context context) {
        return summary(context, UiDensityPatch.isThai(context));
    }

    // The row's own text (the row is found by it to change it in place).
    private static String summary(Context context, boolean thai) {
        if (!SafeMode.on(context, SafeMode.TRAFFIC_DELAY)) {
            return (thai ? "ปิดชั่วคราว (เปิดคืนใน " : "Off for now (back on in ") + ReportPatch.reportPlace(context, thai) + ")";
        }
        if (chosen(context)) {
            return thai ? "เปิด · (+N นาที) เมื่อรถติดกว่าปกติ และแถบการเดินทางข้างแผนที่"
                    : "On · (+N min) when traffic is worse than usual, and a trip bar beside the map";
        }
        // Not a bare "Off": other rows show that, and the row is found by its text to change it in place.
        return thai ? "ปิด · ไม่แสดง (+N นาที) และแถบการเดินทาง" : "Off · no (+N min) and no trip bar";
    }

    /** Injection point: the row's click action: on or off, applied at once. */
    public static Runnable getSettingsAction(Context context, View container) {
        return () -> {
            Activity activity = UiDensityPatch.findActivity(context);
            if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
            if (activity == null || activity.isFinishing()) {
                ReportLog.w(TAG, "No activity for the traffic delay dialog: " + context);
                return;
            }
            Activity host = activity;
            boolean thai = UiDensityPatch.isThai(host);
            String before = summary(host, thai);
            if (!SafeMode.on(host, SafeMode.TRAFFIC_DELAY)) {
                new M3.Builder(host)
                        .setTitle(getSettingsTitle(host))
                        .setMessage(before)
                        .setPositiveButton(thai ? "ปิดหน้าต่าง" : "Close", null)
                        .show();
                return;
            }
            boolean was = chosen(host);
            String[] labels = {
                    thai ? "เปิด · (+N นาที) หลังเวลาเดินทางเมื่อรถติดกว่าปกติ และแถบการเดินทางข้างแผนที่"
                            : "On · (+N min) after the travel time when traffic is worse than usual, and a trip bar beside the map",
                    thai ? "ปิด (ค่าเริ่มต้น)" : "Off (default)",
            };
            new M3.Builder(host)
                    .setTitle(getSettingsTitle(host))
                    .setSingleChoiceItems(labels, was ? 0 : 1, (dialog, which) -> {
                        dialog.dismiss();
                        boolean now = which == 0;
                        if (now == was) return;
                        setChosen(host, now);
                        ReportBuilder.saveSnapshot(host.getApplicationContext(), true);
                        // Maps builds the row once per visit: its subtitle is changed in place.
                        TextView row = findText(container != null ? container : host.getWindow().getDecorView(), before);
                        if (row != null) row.setText(summary(host, thai));
                    })
                    .setNegativeButton(thai ? "ยกเลิก" : "Cancel", null)
                    .show();
        };
    }

    /** The first TextView under [view] showing exactly [text]. */
    private static TextView findText(View view, String text) {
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
                .put("chosen", chosen(context))
                .put("on", SafeMode.on(context, SafeMode.TRAFFIC_DELAY) && chosen(context))
                .put("updates", updates)
                .put("delay_s", live >= 0 ? live : JSONObject.NULL)
                .put("delay_age_s", at > 0 ? (System.currentTimeMillis() - at) / 1000 : JSONObject.NULL)
                .put("shown_minutes", shownMinutes)
                .put("time_color", colorLogged ? String.format("#%08X", loggedColor) : JSONObject.NULL)
                .put("problem", lastProblem.isEmpty() ? JSONObject.NULL : lastProblem)
                .put("bar", TripProgressBar.report());
    }
}
