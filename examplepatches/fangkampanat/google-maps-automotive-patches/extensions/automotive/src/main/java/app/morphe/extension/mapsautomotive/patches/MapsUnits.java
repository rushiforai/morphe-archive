package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

import app.morphe.extension.shared.Utils;

/**
 * Whether Maps shows distances in miles or kilometres, for the texts of Maps Car (patch "BYD battery": its dialog and the
 * speed on the map; patch "HUD and instrument cluster": the distances it gives the car). Maps has no setting for it on these
 * cars: each route and place comes from Google with its unit, by
 * country. One method of Maps picks the unit of every distance text, and tells here what it picked from.
 * <p>
 * Only a unit that came with a distance counts. One without takes the unit of Maps' language (miles for English
 * (United States) in any country), so it says nothing about the country. Kilometres until a first unit came; the last one
 * is kept over a restart. Values in records, the report and the log stay in km.
 */
@SuppressWarnings("unused")
public final class MapsUnits {
    static final double KM_PER_MILE = 1.609344;
    private static final String TAG = "MorpheMapsUnits";
    private static final String PREFERENCES = "morphe_maps_units", KEY_MILES = "miles";
    private static final char NBSP = '\u00a0';

    /** A unit of Maps and what it is; the same one again, nearly every time, costs one comparison. */
    private static final class Picked {
        final Object unit;
        final boolean miles;

        Picked(Object unit, boolean miles) {
            this.unit = unit;
            this.miles = miles;
        }
    }

    /** The unit that counted last, null: none came in this process, the stored one counts. */
    private static volatile Picked current;
    private static volatile Boolean stored;
    private static volatile boolean loaded, unknown;
    private static volatile int changes;

    private MapsUnits() {
    }

    /**
     * Injection point: Maps picks the unit of a distance: the car's own unit setting [setting] (null without one, always
     * on these cars), else the unit [given] with the distance (null without one). Any thread, often: cheap, never throws.
     */
    public static void picked(Object setting, Object given) {
        Object unit = setting != null ? setting : given;
        Picked before = current;
        if (unit == null || before != null && unit == before.unit) return;
        try {
            String name = ((Enum<?>) unit).name();
            // KILOMETERS, MILES and MILES_YARDS; REGIONAL says nothing.
            boolean miles = name.startsWith("MILES");
            if (!miles && !name.equals("KILOMETERS")) return;
            current = new Picked(unit, miles);
            if (before != null && before.miles != miles) changes++;
        } catch (Throwable error) {
            if (unknown) return;
            unknown = true;
            ReportLog.w(TAG, "unknown unit " + unit.getClass().getName(), error);
        }
    }

    /** Whether Maps shows miles. */
    static boolean miles() {
        Picked now = current;
        if (now != null) return now.miles;
        load();
        Boolean kept = stored;
        return kept != null && kept;
    }

    private static void load() {
        if (loaded) return;
        try {
            Context context = Utils.isContextSet() ? Utils.getContext() : null;
            if (context == null) return;
            android.content.SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            stored = preferences.contains(KEY_MILES) ? preferences.getBoolean(KEY_MILES, false) : null;
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "stored unit unavailable", error);
        }
        loaded = true;
    }

    /** With each battery reading (10 s), not where Maps picks a unit: a new unit is written once. */
    static void store(Context context) {
        try {
            Picked picked = current;
            if (picked == null) return;
            Boolean now = picked.miles;
            load();
            if (now.equals(stored)) return;
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(KEY_MILES, now).apply();
            stored = now;
            loaded = true;
            ReportLog.i(TAG, "Maps shows " + (now ? "miles" : "kilometres"));
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "unit not stored", error);
        }
    }

    static Shown shown(AppLanguage.Language language) {
        return new Shown(miles(), language);
    }

    static JSONObject report() throws JSONException {
        Picked now = current;
        return new JSONObject()
                .put("shown", miles() ? "miles" : "km")
                .put("from_maps", now == null ? JSONObject.NULL : now.miles ? "miles" : "km")
                .put("changes", changes);
    }

    /** The names and numbers of one unit. */
    static final class Shown {
        final boolean miles;
        final AppLanguage.Language language;
        /** "km", "km/h" and, with a no-break space or a plain one, "kWh/100 km". */
        final String distance, speed, per100, per100Plain;

        Shown(boolean miles, AppLanguage.Language language) {
            this.miles = miles;
            this.language = language;
            distance = language.choose(miles ? "mi" : "km", miles ? "ไมล์" : "กม.", miles ? "mi" : "km");
            speed = language.choose(miles ? "mph" : "km/h", miles ? "ไมล์/ชม." : "กม./ชม.", miles ? "mph" : "km/h");
            per100Plain = miles ? "kWh/100 mi" : "kWh/100 km";
            per100 = per100Plain.replace(' ', NBSP);
        }

        /** A distance in km or a speed in km/h, in this unit. */
        double of(double km) {
            return miles ? km / KM_PER_MILE : km;
        }

        /** A consumption in kWh/100 km, in this unit. */
        double consumption(double kwhPer100Km) {
            return miles ? kwhPer100Km * KM_PER_MILE : kwhPer100Km;
        }
    }
}
