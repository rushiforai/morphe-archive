package app.mapsvoice.extension.maps.byd;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.mapsvoice.extension.settings.SettingsPage;

/**
 * Maps' own electric-car planner, fed the car's battery, for a plug-in hybrid (owner, 2026-12-19: only the stock planner's
 * look and elements).
 * <p>
 * BYD Settings → Battery chooses Off (stock Maps: no electric car, no battery shown), EV (Maps' planner as it is, with
 * the car's battery from BYD Destroyer Services: {@link EnergyFeed}) or Hybrid (the same, with two changes for a DM-i):
 * <ul>
 * <li>battery on arrival: Maps' figure assumes the battery is the car's only power, so it is right until the battery
 * reaches the level the car keeps in hybrid mode; from there the engine holds that level. The figure is Maps', never
 * below that level (or below the battery now, when it is already lower). Maps shows every battery-on-arrival percentage
 * (guidance card, stops, search) through one constructor; the patch passes its text through {@link #arrivalText};</li>
 * <li>charging stops: Maps adds them by itself on a route longer than the battery. With "Don't add" (the default) Google's
 * flag for that is off ({@link #daisyChain}), so Maps plans without them; a charger can still be added by search.</li>
 * </ul>
 * Off, and the charging stops choice, apply after Maps restarts. Logcat tag {@code MapsHybridBattery}.
 */
@SuppressWarnings("unused")
public final class HybridBattery {
    private static final String TAG = "MapsHybridBattery";
    public static final String TITLE = "Battery";
    private static final String PREFS = "byd_hybrid_battery";
    private static final String KEY_MODE = "mode", KEY_OLD_ON = "on", KEY_HOLD = "hold", KEY_STOPS = "maps_adds_stops";
    static final int OFF = 0, EV = 1, HYBRID = 2;
    private static final String[] MODE_LABELS = {"Off", "EV", "Hybrid"};
    private static final String[] STOP_LABELS = {"Don't add", "Maps adds them"};
    /** The levels to choose from (%), and the one before a choice. */
    static final int[] HOLDS = {15, 20, 25, 30, 40, 50};
    private static final int DEFAULT_HOLD = 25;
    /** A percentage in Maps' text: "66%", "-12 %", "−12%". */
    private static final Pattern PERCENT = Pattern.compile("([-−]?)(\\d+)(\\s*%)");

    private static volatile String lastLog;
    /** Whether Maps adds charging stops, as this process read it first (null before). */
    private static volatile Boolean stopsAtStart;
    private static volatile int googleStops = -1;

    private HybridBattery() {
    }

    /** Turned on by the patch: its settings are in BYD Settings. */
    public static boolean patched() {
        return false;
    }

    private static SharedPreferences prefs() {
        Context c = BydCar.context();
        return c == null ? null : c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static int mode() {
        return mode(prefs());
    }

    /** The choice, read through [context] (Maps' Application at its start, before BydCar.context() works). */
    static int mode(Context context) {
        return mode(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE));
    }

    private static int mode(SharedPreferences p) {
        // Off until the person chooses (owner, 2026-12-19): stock Maps, like every other new feature.
        if (p == null) return OFF;
        if (!p.contains(KEY_MODE) && p.contains(KEY_OLD_ON))                          // 1.2.8-dev.1's switch
            return p.getBoolean(KEY_OLD_ON, false) ? HYBRID : EV;
        int m = p.getInt(KEY_MODE, OFF);
        return m >= OFF && m <= HYBRID ? m : OFF;
    }

    static int hold() {
        SharedPreferences p = prefs();
        return p == null ? DEFAULT_HOLD : p.getInt(KEY_HOLD, DEFAULT_HOLD);
    }

    /**
     * The level the car keeps now (owner, 2026-12-19: the car has Auto, its own choice, and Save, a level the driver
     * sets). In Save the car's own level, read from BYD Destroyer Services (API 10: drive_mode "keep", battery_hold);
     * in Auto, or with an older Services, the level chosen here, until drive logs show what Auto keeps.
     */
    static int levelKept() {
        int car = EnergyFeed.carHold();
        return "keep".equals(EnergyFeed.driveMode()) && car >= 0 ? car : hold();
    }

    /** Whether {@link #levelKept} is the car's own Save level now. */
    static boolean carSaveLevel() {
        return "keep".equals(EnergyFeed.driveMode()) && EnergyFeed.carHold() >= 0;
    }

    /** The stored choice: whether Maps adds charging stops by itself (default: no). */
    static boolean mapsAddsStops() {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(KEY_STOPS, false);
    }

    // ---- Injection points ----

    /** The end of Maps' battery-on-arrival constructor: its percentage text, in Hybrid never below the kept level. */
    public static CharSequence arrivalText(Object icon, CharSequence text) {
        try {
            if (text == null || mode() != HYBRID) return text;
            String s = text.toString();
            Matcher m = PERCENT.matcher(s);
            if (!m.find()) return text;
            int maps = Integer.parseInt(m.group(2)) * (m.group(1).isEmpty() ? 1 : -1);
            int now = EnergyFeed.percent();
            int kept = levelKept();
            int estimate = estimate(maps, now, kept);
            if (estimate == maps) return text;
            String note = "Maps " + maps + "% -> " + estimate + "% (battery now " + now + "%, kept " + kept + "%"
                    + (carSaveLevel() ? ", the car's Save level)" : ")");
            if (!note.equals(lastLog)) {
                lastLog = note;
                Log.i(TAG, note);
            }
            return s.substring(0, m.start()) + estimate + m.group(3) + s.substring(m.end());
        } catch (Throwable t) {
            return text;
        }
    }

    /**
     * [maps]: Maps' battery on arrival as for an electric car; [now]: the battery now (-1 unknown); [hold]: the level the
     * car keeps in hybrid mode. Maps' figure until it reaches that level, then that level; already below it, about where
     * it is now.
     */
    static int estimate(int maps, int now, int hold) {
        int floor = now >= 0 ? Math.min(now, hold) : hold;
        return Math.min(100, Math.max(maps, floor));
    }

    /** Google's "add charging stops" flag at each of its returns: off in Hybrid with "Don't add", else Google's. */
    public static boolean daisyChain(boolean google) {
        try {
            boolean result = google && !dontAddStops();
            int value = (google ? 1 : 0) | (result ? 2 : 0);
            if (googleStops != value) {
                googleStops = value;
                Log.i(TAG, "Google's automatic charging stops " + (google ? "on" : "off")
                        + (result == google ? "" : ", turned off (Don't add)"));
            }
            return result;
        } catch (Throwable t) {
            return google;
        }
    }

    private static boolean dontAddStops() {
        if (!EnergyFeed.isOn() || mode() != HYBRID) return false;
        Boolean adds = stopsAtStart;
        if (adds == null) {
            if (prefs() == null) return false;
            adds = mapsAddsStops();
            stopsAtStart = adds;
        }
        return !adds;
    }

    // ---- Settings ----

    public static String summary(Context context) {
        switch (mode()) {
            case OFF:
                return "Off";
            case EV:
                return "EV: Maps' own planner";
            default:
                return "Hybrid: never below " + (carSaveLevel() ? levelKept() + "% (car's Save)" : hold() + "%")
                        + (mapsAddsStops() ? "" : ", no charging stops");
        }
    }

    private static String modeText(int mode) {
        switch (mode) {
            case OFF:
                return "Stock Maps: no electric car, no battery shown. Maps restarts to apply";
            case EV:
                return "Maps' electric-car planner with the car's battery. On a hybrid it can go below 0%";
            default:
                return "Maps' planner, but the battery on arrival stops at the level the car keeps";
        }
    }

    public static void openPage(Activity host) {
        SettingsPage.open(host, null, TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            SharedPreferences p = prefs();
            rows.add(SettingsPage.Row.segmented("Battery", modeText(mode()), MODE_LABELS, mode(),
                    i -> { if (p != null) p.edit().putInt(KEY_MODE, i).apply(); }));
            if (mode() == HYBRID) {
                String[] labels = new String[HOLDS.length];
                int chosen = 0;
                for (int i = 0; i < HOLDS.length; i++) {
                    labels[i] = HOLDS[i] + "%";
                    if (HOLDS[i] == hold()) chosen = i;
                }
                rows.add(SettingsPage.Row.segmented("Battery the car keeps in Auto",
                        carSaveLevel() ? "The car is in Save now: its own " + levelKept() + "% is used instead"
                                : "In the car's Auto energy mode the engine keeps the battery at about this level. "
                                + "In Save mode the level set in the car is used", labels, chosen,
                        i -> { if (p != null) p.edit().putInt(KEY_HOLD, HOLDS[i]).apply(); }));
                rows.add(SettingsPage.Row.segmented("Charging stops",
                        mapsAddsStops() ? "Maps adds charging stops on long routes, as for an electric car"
                                : "Maps doesn't add charging stops: the engine takes over. Chargers can still be searched",
                        STOP_LABELS, mapsAddsStops() ? 1 : 0,
                        i -> { if (p != null) p.edit().putBoolean(KEY_STOPS, i == 1).apply(); }));
            }
            rows.add(SettingsPage.Row.note("Uses the battery and its size from BYD Destroyer Services (set the size "
                    + "there: Dynamic, Premium or your own). Everything shown is Maps' own. Turning Battery on or off and "
                    + "the charging stops choice apply the next time Maps starts."));
            return rows;
        });
    }
}
