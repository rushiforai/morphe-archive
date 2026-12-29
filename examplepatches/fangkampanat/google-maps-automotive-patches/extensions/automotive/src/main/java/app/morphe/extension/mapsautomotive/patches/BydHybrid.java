package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.util.Locale;

/**
 * A plug-in hybrid (DM-i) with BYD battery on (0.3.1): its battery and fuel level, and nothing for Maps. Maps works out the
 * battery on arrival only for a car that runs on electricity alone, so a hybrid is not declared an electric car, no energy
 * model goes to Maps and nothing is learned. The levels show on the map ({@link MapChip}) and in the dialog; the car's
 * units and speed are read as on an electric car.
 * <p>
 * A car is a hybrid when BYD's energy type says so, when it gives a fuel level and range but no battery of an electric
 * car ({@link #verdict}), or when its battery has a hybrid's size (BydBatteryPatch.hybridBattery). A model that is on by
 * default from its owners' reports never is: there the values are read a few times for the report only. The verdict is
 * stored and holds from the start of the next process. Readings in a row of an electric car's battery, with nothing else
 * that speaks for a hybrid, withdraw it: in the process that found it at once, else from the next start.
 * <p>
 * DiLink 3 (the BYD SDK) only, named read-only getters. BYD battery's worker thread reads, any thread asks.
 */
final class BydHybrid {
    private static final String TAG = "MorpheBydBattery";
    /** What showed the hybrid, in BYD battery's own file; missing or empty for none. */
    private static final String KEY = "hybrid", BY_TYPE = "energy_type", BY_FUEL = "fuel_level", BY_SIZE = "battery_kwh";
    /** BYD battery's verdict on the car's data: up to 0.3.0 it also held a hybrid's battery size. */
    private static final String KEY_MISMATCH = "model_mismatch", KEY_MISMATCH_TEXT = "model_mismatch_text";
    private static final String DEVICE_CLASS = "android.hardware.bydauto.bodywork.BYDAutoBodyworkDevice";
    private static final String[] ALLOWED = {"android.permission.BYDAUTO_BODYWORK_GET", "android.permission.BYDAUTO_BODYWORK_COMMON"};
    /** BYD's energy types: electric, hybrid, fuel; 0 while the car has not said. */
    static final int NOT_SAID = 0, ELECTRIC = 1, HYBRID = 2, FUEL = 3;
    /** Readings in a row (10 s apart) that decide: the energy type with a level that agrees, and anything less. */
    private static final int TYPE_READINGS = 2, READINGS = 6;
    /** A verdict goes only with a battery clearly above a hybrid's: the size from one reading is up to 5% off. */
    private static final double CLEARLY_FULL_SIZE = 1.05;
    private static final long FRESH_MS = 30000;

    /** The levels only, in this process: stored at an earlier start, found now, or for as long as the battery reads small. */
    private static volatile boolean started, found, small;
    private static volatile int percent = -1, fuel = -1;
    /** When each was read last, 0 before. */
    private static volatile long percentAt, fuelAt;
    private static volatile int energyType = NOT_SAID, givenType = NOT_SAID;
    private static volatile String typeStatus;
    // Worker thread only. batteryReads and tank: a full battery reading, and fuel above 0, seen in this process.
    private static Object device;
    private static Method typeGetter;
    private static boolean batteryReads, tank, settled;
    private static int lastType = NOT_SAID, looks, agreeing, against;
    private static String lastVerdict;

    private BydHybrid() {
    }

    /** Whether the car shows its levels only, now. */
    static boolean on() {
        return started || found || small;
    }

    /** Whether this process found the hybrid by itself: Maps then gets no model unless later readings say otherwise. */
    static boolean found() {
        return found;
    }

    /** Whether an earlier start's verdict made this process read the levels only: Maps was never told of an electric car. */
    static boolean fromStart() {
        return started;
    }

    /** At the start of the process, with a stored verdict. */
    static void start() {
        started = true;
    }

    /** Worker thread: whether the car says it is electric and has shown no fuel. Its battery is then never a hybrid's. */
    static boolean electric() {
        return energyType == ELECTRIC && !tank;
    }

    /** From BYD battery's readings: whether the battery has a hybrid's size now (a later one may say otherwise). */
    static void small(boolean value) {
        small = value;
    }

    /** The battery level the dashboard shows, whole percent; -1 without a fresh one. */
    static int percent() {
        return fresh(percentAt) ? percent : -1;
    }

    /** The fuel level, whole percent; -1 without a fresh one, and on an electric car. */
    static int fuel() {
        return fresh(fuelAt) ? fuel : -1;
    }

    private static boolean fresh(long at) {
        return on() && at != 0 && SystemClock.elapsedRealtime() - at <= FRESH_MS;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(BydBatteryPatch.PREFERENCES, Context.MODE_PRIVATE);
    }

    /** The stored verdict, empty for none. */
    static String stored(Context context) {
        try {
            SharedPreferences preferences = preferences(context);
            String verdict = preferences.getString(KEY, null);
            if (verdict != null) return verdict;
            String text = preferences.getString(KEY_MISMATCH_TEXT, "");
            return preferences.getBoolean(KEY_MISMATCH, false) && bySize(text) ? text : "";
        } catch (RuntimeException error) {
            return "";
        }
    }

    /** Whether only the battery's size showed it. */
    static boolean bySize(String verdict) {
        return verdict.startsWith(BY_SIZE + " ");
    }

    /** The verdict for a battery of [capacityWh]. */
    static String sizeVerdict(int capacityWh) {
        return String.format(Locale.ROOT, "%s %.1f", BY_SIZE, capacityWh / 1000.0);
    }

    /** Holds from the next start; an empty [verdict] withdraws the one there is, [why] for the log. */
    static void store(Context context, String verdict, String why) {
        try {
            SharedPreferences preferences = preferences(context);
            SharedPreferences.Editor edit = preferences.edit().putString(KEY, verdict);
            // The old place of a battery size.
            if (bySize(preferences.getString(KEY_MISMATCH_TEXT, ""))) edit.remove(KEY_MISMATCH).remove(KEY_MISMATCH_TEXT);
            edit.apply();
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "hybrid verdict not stored", error);
        }
        ReportLog.i(TAG, verdict.isEmpty() ? "not a hybrid after all (" + why + "): an electric car again"
                + (started ? " from the next start" : "")
                : "a hybrid (" + verdict + ", " + why + "): the battery and fuel level only, nothing for Maps");
    }

    /**
     * The worker's look with each reading: a hybrid's levels, or null on any other car. [minimumWh] is the smallest battery
     * of an electric car, [electricModel] a model that is never taken for a hybrid. Never throws.
     */
    static BydEnergyReader.Sample look(Context context, BydEnergyReader reader, int minimumWh, boolean electricModel) {
        if (settled && !on()) return null;
        looks++;
        readType(context);
        BydEnergyReader.Sample levels = reader.readLevels();
        // What BYD battery needs for Maps (BydEnergyReader.read).
        if (!Double.isNaN(levels.soc) && !Double.isNaN(levels.energy) && levels.mileage > 0) batteryReads = true;
        double wh = capacityWh(levels);
        if (levels.fuel > 0) tank = true;
        if (electricModel) {
            if (energyType != NOT_SAID || looks >= READINGS) settle("on by default for this model");
            return null;
        }
        String verdict = verdict(energyType, tank, levels.fuelRange, batteryReads, wh, minimumWh);
        agreeing = verdict == null ? 0 : verdict.equals(lastVerdict) ? agreeing + 1 : 1;
        lastVerdict = verdict;
        boolean seen = tank || wh > 0;
        if (verdict != null && !found && agreeing >= (verdict.equals(BY_TYPE) && seen ? TYPE_READINGS : READINGS)) {
            found = true;
            String text = verdict + " " + (verdict.equals(BY_TYPE) ? energyType : levels.fuel);
            // Only a stronger sign replaces a stored one: the type over the fuel level over the battery's size.
            String before = stored(context);
            if (before.isEmpty() || bySize(before) || verdict.equals(BY_TYPE) && !before.startsWith(BY_TYPE)) {
                store(context, text, describe(levels));
            }
        }
        if (started || found) {
            // The type at an earlier look and fuel now: a hybrid with a large battery, though the type does not read this time.
            boolean known = energyType != ELECTRIC && levels.fuel > 0 && stored(context).startsWith(BY_TYPE);
            against = verdict == null && !known && (wh >= minimumWh * CLEARLY_FULL_SIZE || wh > 0 && electric()) ? against + 1 : 0;
            if (against == READINGS) {
                found = false;
                if (!stored(context).isEmpty()) store(context, "", describe(levels));
            }
        }
        if (!on()) {
            // Its battery reads, and the car says it is electric or never says anything and has no fuel.
            if (batteryReads && (energyType == ELECTRIC || energyType == NOT_SAID && levels.fuel <= 0 && looks >= READINGS)) {
                settle(describe(levels));
            }
            return null;
        }
        show(levels);
        return levels;
    }

    // Nothing more to look for in this process.
    private static void settle(String why) {
        settled = true;
        ReportLog.i(TAG, "energy type " + typeText() + ", not a hybrid: " + why);
    }

    /** Why the car is a hybrid by what it gives ({@link #BY_TYPE} or {@link #BY_FUEL}), or null; [wh] is 0 for no size. Plain Java. */
    static String verdict(int type, boolean tank, int fuelRange, boolean batteryReads, double wh, int minimumWh) {
        boolean fullSize = wh >= minimumWh;
        // With a battery of an electric car's size the type alone is not enough.
        if (type == HYBRID && (tank || !fullSize)) return BY_TYPE;
        // Without the type: a tank, and a battery that never reads in full or has a hybrid's size.
        return type != ELECTRIC && tank && fuelRange > 0 && (!batteryReads || wh > 0 && !fullSize) ? BY_FUEL : null;
    }

    /**
     * The battery's size from one reading, 0 while it does not show (below 10% a percent is too coarse). BYD gives whole
     * percents, so the middle of the percent counts, as in BydBatteryPatch.publish.
     */
    private static double capacityWh(BydEnergyReader.Sample levels) {
        double soc = levels.soc < 100 && levels.soc == Math.rint(levels.soc) ? levels.soc + 0.5 : levels.soc;
        double wh = levels.soc >= 10 ? levels.energy * 1000 * 100 / soc : 0;
        return Double.isNaN(wh) ? 0 : wh;
    }

    // A missed reading keeps the last one while it is fresh. 0 can also stand for a value the car does not give: it counts
    // only after a real one.
    private static void show(BydEnergyReader.Sample levels) {
        boolean first = percentAt == 0 && fuelAt == 0;
        int battery = Double.isNaN(levels.soc) ? -1 : (int) Math.round(levels.soc);
        if (battery > 0 || battery == 0 && percentAt != 0) {
            percent = battery;
            percentAt = levels.elapsed;
        }
        if (levels.fuel > 0 || levels.fuel == 0 && fuelAt != 0) {
            fuel = levels.fuel;
            fuelAt = levels.elapsed;
        }
        if (first && (percentAt != 0 || fuelAt != 0)) ReportLog.i(TAG, "hybrid levels: " + describe(levels));
    }

    private static String describe(BydEnergyReader.Sample levels) {
        return String.format(Locale.ROOT, "battery %.0f%%, %.1f kWh, fuel %d%%, fuel range %d, energy type %s", levels.soc, levels.energy,
                levels.fuel, levels.fuelRange, typeText());
    }

    private static String typeText() {
        return energyType != NOT_SAID ? Integer.toString(energyType) : "unknown (" + typeStatus + ")";
    }

    // The energy type, once it reads the same twice, with each look: a later one, read twice, replaces an odd one at boot.
    private static void readType(Context context) {
        if (typeStatus == null) typeStatus = open(context);
        if (typeGetter == null) return;
        int type;
        try {
            type = ((Number) BydEnergyReader.invoke(typeGetter, device)).intValue();
        } catch (Throwable error) {
            typeStatus = "error " + BydEnergyReader.describe(error);
            return;
        }
        givenType = type;
        boolean valid = type >= ELECTRIC && type <= FUEL;
        if (valid && type == lastType) energyType = type;
        lastType = valid ? type : NOT_SAID;
    }

    private static String open(Context context) {
        try {
            Class<?> type = Class.forName(DEVICE_CLASS);
            Method getter = type.getMethod("getEnergyType");
            device = type.getMethod("getInstance", Context.class).invoke(null,
                    new BydEnergyReader.ReadContext(context.getApplicationContext(), ALLOWED));
            if (device == null) return "bodywork_null";
            typeGetter = getter;
            return "ok";
        } catch (Throwable error) {
            return "unavailable " + BydEnergyReader.describe(error);
        }
    }

    /** For the problem report: the state, and the values as the car gives them. */
    static JSONObject report(Context context, BydBatterySource source) throws JSONException {
        String verdict = stored(context);
        return new JSONObject()
                .put("on", on())
                .put("stored", verdict.isEmpty() ? JSONObject.NULL : verdict)
                .put("from_start", started)
                .put("found_now", found)
                .put("battery_percent", percent() >= 0 ? percent() : JSONObject.NULL)
                .put("fuel_percent", fuel() >= 0 ? fuel() : JSONObject.NULL)
                .put("energy_type", energyType != NOT_SAID ? energyType : JSONObject.NULL)
                .put("energy_type_given", givenType != NOT_SAID ? givenType : JSONObject.NULL)
                .put("energy_type_status", typeStatus != null ? typeStatus : JSONObject.NULL)
                .put("looks", looks)
                .put("given", source instanceof BydEnergyReader ? ((BydEnergyReader) source).givenValues() : JSONObject.NULL);
    }
}
