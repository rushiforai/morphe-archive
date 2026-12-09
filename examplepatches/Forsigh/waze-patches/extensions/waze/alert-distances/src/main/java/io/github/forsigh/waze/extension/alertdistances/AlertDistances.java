package io.github.forsigh.waze.extension.alertdistances;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * Alert distances chosen inside Waze, kept in Waze's own storage. Called from injected smali.
 *
 * The choice is a level (a table of distances) plus a distance per alert type that overrides the
 * level; 0 keeps the level's value. Where the effective distance is none (Standard, nothing set),
 * Waze's own value is left alone. Each value is written twice: answered by Waze's Java config getter
 * ({@link #javaValue}) and written into Waze's native config store, which the alert engine reads
 * ({@link #apply}). The native write runs on every server config sync, including the one at start,
 * and after every change in the sheet. Waze's alert engines read their settings when Waze starts, so
 * the sheet offers a restart once something changed.
 *
 * Before the first write of a key, Waze's value is saved; going back to "none" writes it back. The
 * patch-time choice (Morphe Manager options) is the starting point: it holds until the user changes
 * something in the sheet, and a rebuild with different options replaces it again.
 */
public final class AlertDistances {

    static final int STANDARD = 0;
    static final int MODERATE = 1;
    static final int HEAVIER = 2;

    /** The keys, in the order of the tables and of the patch's options. */
    static final String[] KEYS = {
            "CONFIG_VALUE_ALERTS_POLICE_ALERT_DISTANCE_METERS",
            "CONFIG_VALUE_ALERTS_HAZARD_ALERT_DISTANCE_METERS",
            "CONFIG_VALUE_ALERTS_ACCIDENT_ALERT_DISTANCE_METERS",
            "CONFIG_VALUE_ALERTS_HEAVY_TRAFFIC_ALERT_DISTANCE_METERS",
            "CONFIG_VALUE_ALERTS_ENFORCEMENT_ALERTS_DISTANCE_STREETS",
            "CONFIG_VALUE_ALERTS_ENFORCEMENT_ALERTS_DISTANCE_HIGHWAY",
            "CONFIG_VALUE_ALERTS_ENFORCEMENT_ALERTS_DISTANCE_FREEWAY",
            "CONFIG_VALUE_ALERTS_BLOCKED_LANE_ALERT_DISTANCE",
            "CONFIG_VALUE_ALERTS_DISTANCE_BETWEEN_ALERTS",
            "CONFIG_VALUE_ALERTS_ALERTER_ALERT_DISTANCE",
            "CONFIG_VALUE_INSIGHTS_INFRA_SEGMENT_APPROACHING_DISTANCE_METERS",
    };


    /** Index of the camera key, which no level sets. */
    static final int CAMERAS = 9;

    /**
     * Index of the enforcement zone key: where Waze shows a zone instead of a camera (France and other
     * countries where pointing out a camera is not allowed), this is how far ahead the zone is announced.
     */
    static final int ZONES = 10;

    /**
     * Distances per level, in meters. Standard is Waze's usual numbers, shown in the sheet but never
     * written: Waze's real values come from its server. No level shrinks a distance.
     */
    static final long[][] TABLES = {
            {600, 600, 600, 600, 500, 1000, 2000, 400, 300, 0, 0},
            {900, 900, 1200, 1200, 750, 1500, 3000, 700, 300, 0, 1000},
            {1200, 1200, 2000, 3000, 1000, 2000, 4000, 1000, 300, 0, 1500},
    };

    /** Waze's time-based trigger window: on, an alert shows only ~22 s ahead, so wide distances never do. */
    private static final String TRIGGER_KEY = "CONFIG_VALUE_ALERTS_MAX_TRIGGER_TIME_ENABLED";

    /** How far ahead Waze looks for zones; widened with the zone distance. */
    private static final String DETECT_KEY = "CONFIG_VALUE_INSIGHTS_INFRA_SEGMENT_INSIGHT_DETECTING_DISTANCE_METERS";
    private static final long DETECT_MARGIN = 200;
    /**
     * How often Waze's realtime cycle asks the server for what changed around the car (new police
     * reports, hazards...). Read once when Waze starts (libwaze: clamped to 6 s..90 min, 120 s stock).
     */
    private static final String REFRESH_KEY = "CONFIG_VALUE_REALTIME_REFRESH_RATE_MS";
    /** Refresh choices in ms; 0 = Waze's own. */
    static final long[] REFRESH_CHOICES = {0, 60000, 30000, 15000};
    private static final String KEY_REFRESH = "refresh";
    private static final long DEFAULT_REFRESH = 30000;

    private static boolean refreshLogged;

    static long refreshMs(Context context) {
        return prefs(context).getLong(KEY_REFRESH, DEFAULT_REFRESH);
    }

    static void saveRefresh(Context context, long value) {
        prefs(context).edit().putLong(KEY_REFRESH, value).commit(); // a restart can follow right away
    }

    static final String ROW_ID = "forsigh_alert_distances";
    private static final String PAGE_ID = "forsigh_mod_settings";
    /** Waze's main settings page, and the Voice & sound entry the section goes below. */
    private static final String MAIN_PAGE_ID = "settings_main";
    private static final String VOICE_ID = "voice";

    private static final String TAG = "AlertDistances";
    private static final String PREFS = "forsigh_alert_distances";
    private static final String KEY_LEVEL = "level";
    private static final String KEY_CUSTOM = "custom";
    private static final String KEY_DEFAULTS = "defaults";
    private static final String BASE = "base_";

    private static final Object LOCK = new Object();
    private static volatile long[] effective; // null until loaded; 0 = leave Waze's value
    private static Object[] keyObjects;

    private AlertDistances() {
    }

    // region Native access. The bodies are written by the patch, which resolves Waze's
    // obfuscated ConfigManager members at patch time; these are never run as compiled.

    /** Writes a Long config value into Waze's native store. */
    private static void setLong(Object key, long value) {
        throw new UnsupportedOperationException();
    }

    /** Reads a Long config value from Waze's native store, -1 when Waze is not ready. */
    private static long getLong(Object key) {
        throw new UnsupportedOperationException();
    }

    /** Writes a Boolean config value into Waze's native store. */
    private static void setBool(Object key, boolean value) {
        throw new UnsupportedOperationException();
    }

    /** Reads a Boolean config value from Waze's native store: 1, 0, or -1 when Waze is not ready. */
    private static int getBool(Object key) {
        throw new UnsupportedOperationException();
    }

    /** The Manager options, "level;v0,...,v10". Replaced by the patch. */
    private static String patchDefaults() {
        return "";
    }

    // endregion

    static Context appContext() {
        try {
            return (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** What the user chose: the level and the per-key overrides (0 = the level's value). */
    static final class Choice {
        int level;
        final long[] custom = new long[KEYS.length];

        long effective(int i) {
            return custom[i] > 0 ? custom[i] : (level == STANDARD ? 0 : TABLES[level][i]);
        }

        /** Shown in the sheet: the effective value, or Waze's usual number when Waze decides. */
        long shown(int i) {
            long value = effective(i);
            return value > 0 ? value : TABLES[STANDARD][i];
        }

        String encode() {
            StringBuilder sb = new StringBuilder(levelName(level)).append(';');
            for (int i = 0; i < custom.length; i++) {
                sb.append(i == 0 ? "" : ",").append(custom[i]);
            }
            return sb.toString();
        }
    }

    static String levelName(int level) {
        return level == MODERATE ? "Moderate" : level == HEAVIER ? "Heavier" : "Standard";
    }

    private static Choice decode(String encoded) {
        Choice choice = new Choice();
        if (encoded == null) {
            return choice;
        }
        String[] parts = encoded.split(";", -1);
        choice.level = "Moderate".equals(parts[0]) ? MODERATE : "Heavier".equals(parts[0]) ? HEAVIER : STANDARD;
        if (parts.length > 1 && !parts[1].isEmpty()) {
            String[] values = parts[1].split(",");
            for (int i = 0; i < values.length && i < choice.custom.length; i++) {
                try {
                    choice.custom[i] = Math.max(0, Long.parseLong(values[i].trim()));
                } catch (NumberFormatException ignored) {
                    // a bad number keeps the level's value
                }
            }
        }
        return choice;
    }

    /**
     * The current choice: the sheet's, unless the patch options changed since it was saved (a rebuild
     * with other options), in which case the options win.
     */
    static Choice load(Context context) {
        String defaults = patchDefaults();
        SharedPreferences prefs = prefs(context);
        String saved = prefs.getString(KEY_CUSTOM, null);
        if (saved == null || !defaults.equals(prefs.getString(KEY_DEFAULTS, null))) {
            return decode(defaults);
        }
        return decode(saved);
    }

    static void save(Context context, Choice choice) {
        prefs(context).edit()
                .putString(KEY_CUSTOM, choice.encode())
                .putString(KEY_DEFAULTS, patchDefaults())
                .commit(); // on disk at once: a restart can follow right away
        synchronized (LOCK) {
            effective = effectiveOf(choice);
        }
    }

    private static long[] effectiveOf(Choice choice) {
        long[] values = new long[KEYS.length];
        for (int i = 0; i < values.length; i++) {
            values[i] = choice.effective(i);
        }
        return values;
    }

    private static long[] effective() {
        long[] values = effective;
        if (values != null) {
            return values;
        }
        Context context = appContext();
        if (context == null) {
            return null;
        }
        synchronized (LOCK) {
            if (effective == null) {
                effective = effectiveOf(load(context));
            }
            return effective;
        }
    }

    /** ConfigValues key objects by index, null where this Waze build lacks the key. */
    private static Object[] keyObjects() {
        Object[] objects = keyObjects;
        if (objects != null) {
            return objects;
        }
        objects = new Object[KEYS.length + 1];
        try {
            Class<?> values = Class.forName("com.waze.config.ConfigValues");
            for (int i = 0; i <= KEYS.length; i++) {
                try {
                    objects[i] = values.getField(i < KEYS.length ? KEYS[i] : TRIGGER_KEY).get(null);
                } catch (Throwable ignored) {
                    // key absent on this build: left alone
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "ConfigValues not found", t);
        }
        keyObjects = objects;
        return objects;
    }

    /**
     * Java config getter hook: our distance for this key, or null to let Waze answer. Runs on every
     * Long config read, so it must stay cheap and never throw.
     */
    public static Long javaValue(Object key) {
        try {
            long[] values = effective();
            if (values == null) {
                return null;
            }
            Object[] objects = keyObjects();
            for (int i = 0; i < KEYS.length; i++) {
                if (values[i] > 0 && objects[i] == key) {
                    return values[i];
                }
            }
        } catch (Throwable ignored) {
            // Waze answers
        }
        return null;
    }

    /**
     * Waze's own value for a key, for the sheet: the one saved before our first write, else what the
     * native store holds now. 0 when unknown.
     */
    static long wazeValue(Context context, int index) {
        try {
            String base = BASE + KEYS[index];
            SharedPreferences prefs = prefs(context);
            if (prefs.contains(base)) {
                return prefs.getLong(base, 0);
            }
            Object key = keyObjects()[index];
            return key == null ? 0 : Math.max(0, getLong(key));
        } catch (Throwable t) {
            return 0;
        }
    }

    private static boolean nearestFailed;
    private static boolean nearestSeen;
    /** Meters an alert must be nearer than the one on screen to replace it: no swaps on a tie. */
    private static final int REPLACE_MARGIN = 30;

    /** The arbiter runs on several threads; its inputs travel from entry to return per thread. */
    private static final ThreadLocal<Object[]> ARBITER_INPUTS = new ThreadLocal<>();

    /** Arbiter first pick, on entry: the arbiter and the alerts it weighs. */
    public static void nearestPickInputs(Object arbiter, List<?> alerts) {
        ARBITER_INPUTS.set(new Object[] {arbiter, alerts, null, null});
    }

    /**
     * Arbiter first pick, at the return. Waze shows the first alert that may show, ordered by alert
     * type priority, so a far alert of a stronger type hides a nearer one. Here the nearest alert
     * that may show wins; a hold-off (null) and any failure keep Waze's pick.
     */
    public static Object nearestPick(Object chosen) {
        Object[] inputs = takeInputs();
        if (chosen == null || inputs == null || nearestFailed) return chosen;
        try {
            Integer distance = distanceLeft(chosen);
            if (distance == null) return chosen;
            Object pick = nearer(inputs[0], (List<?>) inputs[1], null, chosen, distance, 0);
            if (pick != chosen) Log.i(TAG, "banner: first pick " + distanceLeft(pick) + " m over " + distance + " m");
            return pick;
        } catch (Throwable t) {
            return failed(t, chosen);
        }
    }

    /** Arbiter replacement check, on entry: the arbiter, both candidate lists and the banner shown. */
    public static void nearestReplacementInputs(Object arbiter, List<?> fresh, List<?> held, Object current) {
        ARBITER_INPUTS.set(new Object[] {arbiter, fresh, held, current});
        lastArbiter = arbiter;
        lastAlerts = held;
    }

    /**
     * Arbiter replacement check, at the return. Waze replaces the banner on screen only with a
     * stronger alert type (null keeps it), so an alert that took the banner far away holds it until
     * it is passed. Here an alert that may show and is nearer than the one on screen replaces it;
     * Waze's own replacement and any failure are kept.
     */
    public static Object nearestReplacement(Object chosen) {
        Object[] inputs = takeInputs();
        if (chosen != null || inputs == null || nearestFailed || inputs[3] == null) return chosen;
        try {
            Integer distance = distanceLeft(inputs[3]);
            if (distance == null) return null;
            Object pick = nearer(inputs[0], (List<?>) inputs[1], (List<?>) inputs[2], inputs[3], distance, REPLACE_MARGIN);
            if (pick == inputs[3]) return null;
            Object displacedId = bannerId(inputs[3]);
            synchronized (DISPLACED) {
                if (DISPLACED.size() > 64) DISPLACED.clear();
                DISPLACED.add(displacedId);
            }
            Log.i(TAG, "banner: " + distanceLeft(pick) + " m replaces " + distance + " m");
            return pick;
        } catch (Throwable t) {
            return failed(t, null);
        }
    }

    /**
     * Ids (`j()`, value objects) of the alerts this code took the banner from: closing their banner
     * must not end them. By id, since Waze wraps each alert in a new object on every update.
     */
    private static final java.util.Set<Object> DISPLACED = new java.util.HashSet<>();

    private static Object bannerId(Object item) throws ReflectiveOperationException {
        java.lang.reflect.Method j = item.getClass().getMethod("j");
        j.setAccessible(true);
        return j.invoke(item);
    }

    /**
     * Banner presenter hook, replacing `f()`: closes the banner by ending its alert (`l()`), as
     * Waze does, unless this code displaced that alert for a nearer one; then the alert stays
     * live and takes the banner again once it is the nearest.
     */
    public static void closeBanner(Object presenter) {
        Object item;
        try {
            java.lang.reflect.Field field = presenter.getClass().getDeclaredField("a");
            field.setAccessible(true);
            item = field.get(presenter);
        } catch (Throwable t) {
            Log.w(TAG, "closeBanner: no alert", t);
            return;
        }
        try {
            Object id = bannerId(item);
            boolean displaced;
            synchronized (DISPLACED) {
                displaced = DISPLACED.remove(id);
            }
            if (displaced) {
                Log.i(TAG, "banner: kept a displaced alert alive");
                return;
            }
        } catch (Throwable t) {
            Log.w(TAG, "closeBanner: no id, ending as Waze does", t);
        }
        try {
            java.lang.reflect.Method end = item.getClass().getMethod("l");
            end.setAccessible(true);
            end.invoke(item);
        } catch (Throwable t) {
            Log.w(TAG, "closeBanner: end failed", t);
        }
    }

    /** The arbiter and the alerts it weighed last, read by the banner's "next alert" line. */
    private static volatile Object lastArbiter;
    private static volatile List<?> lastAlerts;
    private static boolean nextFailed;

    /** The banner presenter building its spec, from entry to return per thread. */
    private static final ThreadLocal<Object> SPEC_OWNER = new ThreadLocal<>();

    /** Banner spec builder, on entry: the presenter, whose alert the banner shows. */
    public static void specOwner(Object presenter) {
        SPEC_OWNER.set(presenter);
    }

    /**
     * Banner spec builder, at the return: when another alert may show after the one on the banner,
     * its type and distance go in the banner's description line ("Ensuite : police · 820 m"),
     * unless Waze already wrote one. Any failure keeps Waze's spec.
     */
    public static Object withNext(Object spec) {
        Object presenter = SPEC_OWNER.get();
        SPEC_OWNER.remove();
        if (spec == null || presenter == null || nextFailed) return spec;
        try {
            Object arbiter = lastArbiter;
            List<?> alerts = lastAlerts;
            if (arbiter == null || alerts == null) return spec;
            java.lang.reflect.Field own = presenter.getClass().getDeclaredField("a");
            own.setAccessible(true);
            Object item = own.get(presenter);
            if (item == null) return spec;
            Object ownId = bannerId(item);
            Object next = null;
            int best = Integer.MAX_VALUE;
            for (Object q : new ArrayList<>(alerts)) {
                if (ownId.equals(bannerId(q)) || !showable(arbiter, q)) continue;
                Integer d = distanceLeft(q);
                if (d != null && d > 0 && d < best) {
                    next = q;
                    best = d;
                }
            }
            if (next == null) return spec;
            Class<?> type = spec.getClass();
            Object[] values = new Object[8];
            Class<?>[] types = new Class<?>[8];
            for (int i = 0; i < 8; i++) {
                java.lang.reflect.Field field = type.getDeclaredField(String.valueOf((char) ('a' + i)));
                field.setAccessible(true);
                values[i] = field.get(spec);
                types[i] = field.getType();
            }
            if (values[2] != null && !values[2].toString().trim().isEmpty()) return spec;
            Integer shown = distanceLeft(item);
            values[2] = Texts.nextAlert(isZone(next) ? null : alertKind(next), best, shown != null && best < shown);
            java.lang.reflect.Constructor<?> make = type.getDeclaredConstructor(types);
            make.setAccessible(true);
            return make.newInstance(values);
        } catch (java.util.ConcurrentModificationException busy) {
            return spec; // Waze changed its alert list meanwhile: no line this time, the next spec retries
        } catch (Throwable t) {
            nextFailed = true;
            Log.w(TAG, "next alert line is off", t);
            return spec;
        }
    }

    /** An alert's type name (`AlerterController.Alerter.Type`), or null for an enforcement zone. */
    private static String alertKind(Object item) {
        try {
            Object flow = item.getClass().getMethod("b").invoke(item);
            java.lang.reflect.Method value = flow.getClass().getMethod("d");
            value.setAccessible(true);
            Object info = value.invoke(flow);
            for (java.lang.reflect.Method m : info.getClass().getMethods()) {
                if (m.getParameterTypes().length == 0 && m.getReturnType().isEnum()
                        && m.getReturnType().getName().endsWith("Alerter$Type")) {
                    return ((Enum<?>) m.invoke(info)).name();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object[] takeInputs() {
        Object[] inputs = ARBITER_INPUTS.get();
        ARBITER_INPUTS.remove();
        if (!nearestSeen) {
            nearestSeen = true;
            Log.i(TAG, "banner arbiter hooked");
        }
        return inputs;
    }

    /**
     * The alert in either list that may show and should hold the banner over {@code base}, else
     * {@code base}: an alert of the priority type (Settings, police by default) beats any other,
     * however far; otherwise the nearer one wins, by at least {@code margin} meters over {@code base}.
     */
    private static Object nearer(Object arbiter, List<?> first, List<?> second, Object base, int distance, int margin)
            throws ReflectiveOperationException {
        String priority = priority();
        Object pick = base;
        boolean pickFirst = isPriority(pick, priority);
        int best = distance;
        for (List<?> list : new List<?>[] {first, second}) {
            if (list == null) continue;
            for (Object q : list) {
                if (q == base || q == pick || !showable(arbiter, q)) continue;
                Integer d = distanceLeft(q);
                if (d == null) continue;
                boolean top = isPriority(q, priority);
                boolean wins = top != pickFirst ? top : d < best - (pick == base ? margin : 0);
                if (wins) {
                    pick = q;
                    pickFirst = top;
                    best = d;
                }
            }
        }
        return pick;
    }

    /** Alert types the user can put first, as saved; "ZONE" is an enforcement zone. */
    static final String[] PRIORITIES = {"NONE", "POLICE", "CAMERA", "ACCIDENT", "HAZARD", "ZONE"};
    private static final String KEY_PRIORITY = "priority";
    private static final String DEFAULT_PRIORITY = "POLICE";
    private static volatile String priority;

    /** The alert type that goes before the others ("NONE": none). */
    static String priority() {
        String value = priority;
        if (value == null) {
            Context context = appContext();
            value = context == null ? DEFAULT_PRIORITY : prefs(context).getString(KEY_PRIORITY, DEFAULT_PRIORITY);
            priority = value;
        }
        return value;
    }

    static void savePriority(Context context, String value) {
        priority = value;
        prefs(context).edit().putString(KEY_PRIORITY, value).apply();
    }

    private static boolean isPriority(Object item, String priority) {
        if ("NONE".equals(priority)) return false;
        if (isZone(item)) return "ZONE".equals(priority);
        return priority.equals(alertKind(item));
    }

    private static final java.util.Map<Class<?>, Boolean> ZONE_CLASSES = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * An enforcement zone: its class implements the zone interface the zone banner presenter takes
     * (`e()`, `f()` returning a String, `g()` returning a List, on 5.29 `ap.a.a.b`).
     */
    private static boolean isZone(Object item) {
        Class<?> type = item.getClass();
        Boolean known = ZONE_CLASSES.get(type);
        if (known != null) return known;
        boolean zone = false;
        for (Class<?> face : type.getInterfaces()) {
            try {
                if (face.getMethod("f").getReturnType() == String.class
                        && face.getMethod("g").getReturnType() == List.class
                        && face.getMethod("e").getParameterTypes().length == 0
                        && face.getDeclaredMethods().length == 3) {
                    zone = true;
                    break;
                }
            } catch (NoSuchMethodException ignored) {
            }
        }
        ZONE_CLASSES.put(type, zone);
        return zone;
    }

    private static Object failed(Throwable t, Object chosen) {
        nearestFailed = true;
        Log.w(TAG, "nearest alert first is off", t);
        return chosen;
    }

    /** An alert's distance left in meters (`a()`), or null for anything else. */
    private static Integer distanceLeft(Object item) throws ReflectiveOperationException {
        java.lang.reflect.Method a;
        try {
            a = item.getClass().getMethod("a");
        } catch (NoSuchMethodException e) {
            return null;
        }
        Object value = a.invoke(item);
        return value instanceof Integer ? (Integer) value : null;
    }

    private static java.lang.reflect.Method arbiterVerdict;

    /** The arbiter's own verdict on an alert (`i()`, a 4-value enum) by its field name; null for non-alerts. */
    private static String state(Object arbiter, Object item) throws ReflectiveOperationException {
        java.lang.reflect.Method verdict = arbiterVerdict;
        if (verdict == null) {
            for (java.lang.reflect.Method m : arbiter.getClass().getDeclaredMethods()) {
                if (m.getName().equals("i") && m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0].isInstance(item)) verdict = m;
            }
            if (verdict == null) return null;
            verdict.setAccessible(true);
            arbiterVerdict = verdict;
        }
        if (!verdict.getParameterTypes()[0].isInstance(item)) return null;
        Object value = verdict.invoke(arbiter, item);
        Class<?> type = ((Enum<?>) value).getDeclaringClass();
        for (java.lang.reflect.Field f : type.getFields()) {
            if (f.getType() == type && f.get(null) == value) return f.getName();
        }
        return "?";
    }

    /** The arbiter shows alerts whose verdict is `c`; `b` holds the banner off. */
    private static boolean showable(Object arbiter, Object item) throws ReflectiveOperationException {
        return "c".equals(state(arbiter, item));
    }

    /** Config sync hook: Waze just loaded its server config, so our values go back on top. */
    public static void onConfigSynced() {
        apply();
    }

    /**
     * Writes the current choice into Waze's native store; restores Waze's values where it is none.
     * Serialised: the sync callback and the sheet can both call it. Each saved Waze value is stored
     * whatever happens after it, so a write that fails halfway never loses one.
     */
    static void apply() {
        Context context = appContext();
        if (context == null) {
            return;
        }
        synchronized (LOCK) {
            SharedPreferences prefs = prefs(context);
            SharedPreferences.Editor edit = prefs.edit();
            try {
                long[] values = effective();
                Object[] objects = keyObjects();
                boolean anyDistance = false;
                for (int i = 0; i < KEYS.length; i++) {
                    Object key = objects[i];
                    if (key == null) {
                        continue;
                    }
                    anyDistance |= values[i] > 0 && i != CAMERAS && i != ZONES;
                    if (!writeLong(prefs, edit, KEYS[i], key, values[i])) {
                        Log.i(TAG, "settings: Waze not ready, the next sync applies them");
                        return; // Waze not ready: the next sync applies everything
                    }
                }
                // Zones are only seen this far ahead: widen it to cover the chosen distance.
                Object detect = keyObject(DETECT_KEY);
                if (detect != null) {
                    long wanted = 0;
                    if (values[ZONES] > 0) {
                        String base = BASE + DETECT_KEY;
                        long own = prefs.contains(base) ? prefs.getLong(base, 0) : getLong(detect);
                        wanted = Math.max(own, values[ZONES] + DETECT_MARGIN);
                    }
                    if (!writeLong(prefs, edit, DETECT_KEY, detect, wanted)) {
                        return;
                    }
                }
                Object refresh = keyObject(REFRESH_KEY);
                if (refresh != null && !writeLong(prefs, edit, REFRESH_KEY, refresh, refreshMs(context))) {
                    return;
                }
                if (refresh != null && !refreshLogged) {
                    refreshLogged = true;
                    Log.i(TAG, "settings: refresh=" + getLong(refresh) + " ms, priority=" + priority());
                }
                Object trigger = objects[KEYS.length];
                String base = BASE + TRIGGER_KEY;
                if (trigger != null) {
                    if (anyDistance) {
                        if (!prefs.contains(base)) {
                            int current = getBool(trigger);
                            if (current < 0) {
                                return;
                            }
                            edit.putBoolean(base, current == 1);
                        }
                        setBool(trigger, false);
                    } else if (prefs.contains(base)) {
                        setBool(trigger, prefs.getBoolean(base, true));
                        edit.remove(base);
                    }
                }
                restoreDropped(prefs, edit);
            } catch (Throwable t) {
                Log.w(TAG, "Could not apply the alert distances", t);
            } finally {
                edit.commit(); // the saved Waze values must survive a restart that follows
            }
        }
    }

    /**
     * Writes our value (above 0) after saving Waze's, or puts Waze's saved value back (0). False when
     * Waze is not ready to be read.
     */
    private static boolean writeLong(SharedPreferences prefs, SharedPreferences.Editor edit, String name,
                                     Object key, long value) {
        String base = BASE + name;
        if (value > 0) {
            if (!prefs.contains(base)) {
                long current = getLong(key);
                if (current < 0) {
                    return false;
                }
                edit.putLong(base, current);
            }
            setLong(key, value);
        } else if (prefs.contains(base)) {
            setLong(key, prefs.getLong(base, 0));
            edit.remove(base);
        }
        return true;
    }

    private static Object keyObject(String name) {
        try {
            return Class.forName("com.waze.config.ConfigValues").getField(name).get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * A key this version no longer handles (an older version wrote it) gets Waze's saved value back,
     * so an update never leaves one of our numbers behind.
     */
    private static void restoreDropped(SharedPreferences prefs, SharedPreferences.Editor edit) {
        List<String> known = new ArrayList<>();
        for (String key : KEYS) {
            known.add(BASE + key);
        }
        known.add(BASE + TRIGGER_KEY);
        known.add(BASE + DETECT_KEY);
        known.add(BASE + REFRESH_KEY);
        Class<?> config;
        try {
            config = Class.forName("com.waze.config.ConfigValues");
        } catch (Throwable t) {
            return;
        }
        for (String name : prefs.getAll().keySet()) {
            if (!name.startsWith(BASE) || known.contains(name)) {
                continue;
            }
            try {
                Object value = prefs.getAll().get(name);
                if (value instanceof Long) {
                    setLong(config.getField(name.substring(BASE.length())).get(null), (Long) value);
                }
            } catch (Throwable ignored) {
                // the key is gone from this Waze build: nothing to restore
            }
            edit.remove(name);
        }
    }

    /**
     * Restarts Waze so its alert engines read the new values: Waze's launch screen is started in a
     * fresh task, then this process ends; Android brings the process back up to show that screen.
     */
    static void restart(android.app.Activity activity) {
        Context context = activity.getApplicationContext();
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch == null) {
            activity.finish();
            return;
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(launch);
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    // region The "Mod settings" section in Settings, below Voice & sound.

    /** Builds Waze's plain settings row (id, label, subtitle). Body written by the patch. */
    private static Object newRow(String id, String label, String subtitle) {
        throw new UnsupportedOperationException();
    }

    /**
     * Builds Waze's settings page entry (id, title, icon, rows): a row with an icon that opens a page of
     * its own, like Voice & sound. A null icon draws none. Body written by the patch.
     */
    private static Object newPage(String id, String title, android.graphics.drawable.Drawable icon, List<?> rows) {
        throw new UnsupportedOperationException();
    }

    /** Waze's own colour for the Mod settings disc, apart from its other categories. */
    private static final int MOD_ICON_COLOR = 0xFF5E5CE6;

    /**
     * The Mod settings icon in Waze's style: a coloured disc with a white glyph (Waze's own tools
     * glyph), sized like the Voice & sound icon next to it. Null if Waze's drawables are not found.
     */
    private static android.graphics.drawable.Drawable modIcon(Context context) {
        try {
            android.content.res.Resources res = context.getResources();
            String pkg = context.getPackageName();
            int glyphId = res.getIdentifier("ic_fill_tools_24px", "drawable", pkg);
            int sizeRef = res.getIdentifier("setting_icon_sound", "drawable", pkg);
            if (glyphId == 0) {
                return null;
            }
            int size = sizeRef != 0 ? res.getDrawable(sizeRef, context.getTheme()).getIntrinsicWidth() : 0;
            if (size <= 0) {
                size = Math.round(36 * res.getDisplayMetrics().density);
            }
            android.graphics.drawable.GradientDrawable disc = new android.graphics.drawable.GradientDrawable();
            disc.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            disc.setColor(MOD_ICON_COLOR);
            disc.setSize(size, size);
            android.graphics.drawable.Drawable glyph = res.getDrawable(glyphId, context.getTheme()).mutate();
            glyph.setTint(android.graphics.Color.WHITE);
            android.graphics.drawable.LayerDrawable icon =
                    new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{disc, glyph});
            // Both layers sized outright: the glyph's own 24dp plus insets would widen the drawable
            // past the reference, and Waze would shrink the whole icon to fit.
            int glyphSize = Math.round(size * 0.55f);
            icon.setLayerSize(0, size, size);
            icon.setLayerSize(1, glyphSize, glyphSize);
            icon.setLayerGravity(1, android.view.Gravity.CENTER);
            return icon;
        } catch (Throwable t) {
            Log.w(TAG, "Mod settings icon unavailable", t);
            return null;
        }
    }

    /** A settings node's id, null for anything else. Body written by the patch. */
    private static String nodeId(Object node) {
        return null;
    }

    /**
     * Settings page hook: Waze is building a page from its rows. On the main page the Mod settings
     * entry goes right after Voice & sound: a page of its own, holding the Alert distances row.
     * Returns the list to use; never throws.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List children(String pageId, List rows) {
        if (!MAIN_PAGE_ID.equals(pageId) || rows == null) {
            return rows;
        }
        try {
            Context context = appContext();
            String subtitle = context == null ? null : Texts.levelLabel(load(context).level);
            List entries = new ArrayList();
            entries.add(newRow(ROW_ID, Texts.rowTitle(), subtitle));
            List result = new ArrayList(rows);
            int at = -1;
            for (int i = 0; i < result.size(); i++) {
                if (VOICE_ID.equals(nodeId(result.get(i)))) {
                    at = i + 1;
                    break;
                }
            }
            if (at < 0) {
                at = Math.min(3, result.size());
                Log.w(TAG, "Voice & sound not found on the main settings page; Mod settings goes at " + at);
            }
            result.add(at, newPage(PAGE_ID, Texts.modSection(), context == null ? null : modIcon(context), entries));
            return result;
        } catch (Throwable t) {
            Log.w(TAG, "Could not add the Mod settings section", t);
            return rows;
        }
    }

    /** Settings row view hook: Waze tags each row view with its id; ours open their sheet. */
    public static void decorate(View view) {
        if (view == null) {
            return;
        }
        if (!ROW_ID.equals(view.getTag())) {
            return;
        }
        view.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(v.getContext(), AlertDistancesActivity.class);
                // Waze's own day/night choice, which can differ from the system's: the row's screen has it.
                int uiMode = v.getContext().getResources().getConfiguration().uiMode
                        & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
                intent.putExtra(AlertDistancesActivity.EXTRA_NIGHT,
                        uiMode == android.content.res.Configuration.UI_MODE_NIGHT_YES);
                if (!(v.getContext() instanceof android.app.Activity)) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                v.getContext().startActivity(intent);
            } catch (Throwable t) {
                Log.w(TAG, "Could not open the settings sheet", t);
            }
        });
    }

    // endregion
}
