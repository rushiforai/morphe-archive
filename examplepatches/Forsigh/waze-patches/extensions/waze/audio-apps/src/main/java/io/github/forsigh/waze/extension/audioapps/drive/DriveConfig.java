package io.github.forsigh.waze.extension.audioapps.drive;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Every switch and number of the driving assistant, in the mod's settings store. Everything is off by
 * default except what fixes an existing problem (the compact radar card): turning a feature on is the
 * driver's choice, made in the Driving assistant screen.
 *
 * <p>Nothing here needs an account, a key or a country: each feature works wherever Waze works, and the
 * ones that need outside data (weather, fuel prices) use public sources that need no key.
 */
public final class DriveConfig {
    static final String PREFS = "forsigh_settings";

    // radar alerts
    public static final String RAD_DIST_MODE = "rad_dist_mode";      // 0 fixed, 1 by speed
    public static final String RAD_DIST_FIXED = "rad_dist_fixed";    // metres
    public static final String RAD_DIST_HWY = "rad_dist_hwy";        // metres, >= 110 km/h
    public static final String RAD_DIST_ROAD = "rad_dist_road";      // metres, 60..110 km/h
    public static final String RAD_DIST_CITY = "rad_dist_city";      // metres, < 60 km/h
    public static final String RAD_SPEED_HWY = "rad_speed_hwy";      // km/h where "motorway" starts
    public static final String RAD_SPEED_CITY = "rad_speed_city";    // km/h under which it is "town"
    public static final String RAD_CARD_POS = "rad_card_pos";        // 0 left, 1 right, 2 top (classic)
    public static final String SECTION = "drv_section";
    public static final String CAM_BEEP = "drv_cam_beep";           // camera / section beeps (default on)
    public static final String CAM_ALWAYS = "drv_cam_always";       // a reminder at 500 m, under the limit too
    public static final String CAM_VOL = "drv_cam_vol";             // camera beeps: 0 = 100 %, 75, 50, 25

    // speed
    public static final String SPEED_OFFSET = "drv_speed_offset";    // display units, -10..+10
    public static final String PROFILE = "drv_profile";              // see PROFILE_*
    public static final String PROFILE_CAP = "drv_profile_cap";      // km/h
    public static final String OVER_ON = "drv_over_on";
    public static final String OVER_MODE = "drv_over_mode";          // 0 = +X km/h (or mph), 1 = +X %
    public static final String OVER_VAL = "drv_over_val";            // threshold value (default 10)

    // trip
    public static final String WEATHER = "drv_weather";
    public static final String POLICE_INFO = "drv_police_info";
    public static final String POLICE_CHECK = "drv_police_check";
    public static final String AVOID_CHECKS = "drv_avoid_checks";    // 0 off, 1 avoid checks, 2 avoid checks & radars
    public static final String JAM_SPEED = "drv_jam_speed";
    public static final String ROUTES = "drv_routes";
    public static final String FUEL_ON = "drv_fuel_on";
    public static final String FUEL_TYPE = "drv_fuel_type";          // see FUEL_*
    public static final String FUEL_L100 = "drv_fuel_l100";          // litres per 100 km, x10
    public static final String FUEL_PRICE = "drv_fuel_price";        // manual price per litre, x1000, 0 = auto
    public static final String FUEL_TANK = "drv_fuel_tank";          // litres
    public static final String LONG_TRIP = "drv_long_trip";
    public static final String LONG_TRIP_MIN_KM = "drv_long_trip_min_km"; // min trip length for break reminders (default 100 km)
    public static final String FUEL_PICK = "drv_fuel_pick";          // last fuel search choice: 1 cheapest, 2 fastest, 3 balanced
    public static final String FUEL_EARLY = "drv_fuel_early";        // refuel earlier (maybe once more) when the trip costs less
    public static final String RANGE_KM = "drv_range_km";            // full-tank range
    public static final String RANGE_LEFT = "drv_range_left";        // last answer: range left now
    public static final String STOPS = "drv_stops";                  // JSON
    public static final String STOPS_ACTIVE = "drv_stops_active";
    public static final String STOPS_QUEUE = "drv_stops_queue";      // JSON, stops of the current drive

    // comfort
    public static final String TUNNEL = "drv_tunnel";
    public static final String WALK = "drv_walk";
    public static final String DUCK = "drv_duck";                    // per-type ducking on
    public static final String DUCK_PREFIX = "drv_duck_";            // + category, true = lower the music
    public static final String STATS = "drv_stats";
    public static final String UNLOCK = "drv_unlock";
    public static final String AA_LISTS = "drv_aa_lists";
    public static final String GHOST = "drv_ghost";

    // convoy
    public static final String CONVOY = "drv_convoy";
    public static final String CONVOY_CODE = "drv_convoy_code";
    public static final String CONVOY_NAME = "drv_convoy_name";

    public static final int PROFILE_NONE = 0;
    public static final int PROFILE_YOUNG = 1;
    public static final int PROFILE_TRAILER = 2;
    public static final int PROFILE_MOTORHOME = 3;
    public static final int PROFILE_TRUCK = 4;
    public static final int PROFILE_CUSTOM = 5;

    public static final int FUEL_DIESEL = 0;
    public static final int FUEL_E10 = 1;
    public static final int FUEL_E5 = 2;
    public static final int FUEL_98 = 3;
    public static final int FUEL_LPG = 4;
    public static final int FUEL_E85 = 5;

    /** Waze config keys this feature set may force; the gate answers for them (see {@link #gate}). */
    static final String KEY_INVISIBLE = "CONFIG_VALUE_REALTIME_INVISIBLE_MODE";
    static final String KEY_TYPE_KEYBOARD = "CONFIG_VALUE_KEYBOARD_TYPE_WHILE_DRIVING_WARNING_THRESHOLD";
    static final String KEY_TYPE_SEARCH = "CONFIG_VALUE_SEARCH_DONT_TYPE_WHILE_DRIVING_WARNING_THRESHOLD_SPEED_KPH";
    static final String KEY_BG_LOCATION = "CONFIG_VALUE_PRIVACY_USE_LOCATION_IN_BG";

    private static volatile SharedPreferences cached;

    private DriveConfig() {
    }

    static SharedPreferences prefs() {
        SharedPreferences p = cached;
        if (p != null) return p;
        Context context = Drive.app();
        if (context == null) return null;
        p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        cached = p;
        return p;
    }

    public static boolean on(String key) {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(key, defaultOn(key));
    }

    static boolean defaultOn(String key) {
        if (key.startsWith(DUCK_PREFIX)) return true; // every prompt lowers the music, as stock Waze
        if (CAM_BEEP.equals(key)) return true; // cameras beep, as before the option existed
        return false;
    }

    public static int num(String key) {
        SharedPreferences p = prefs();
        return p == null ? defaultNum(key) : p.getInt(key, defaultNum(key));
    }

    public static String text(String key) {
        SharedPreferences p = prefs();
        String v = p == null ? null : p.getString(key, null);
        return v == null ? "" : v;
    }

    public static void set(String key, boolean value) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putBoolean(key, value).apply();
        Drive.configChanged(key);
    }

    public static void set(String key, int value) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putInt(key, value).apply();
        Drive.configChanged(key);
    }

    public static void set(String key, String value) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putString(key, value).apply();
        Drive.configChanged(key);
    }

    static int defaultNum(String key) {
        switch (key) {
            case RAD_DIST_FIXED: return 1000;
            case RAD_DIST_HWY: return 1500;
            case RAD_DIST_ROAD: return 1000;
            case RAD_DIST_CITY: return 400;
            case RAD_SPEED_HWY: return 110;
            case RAD_SPEED_CITY: return 60;
            case OVER_VAL: return 10;
            case PROFILE_CAP: return 110;
            case FUEL_L100: return 65;
            case FUEL_TANK: return 45;
            case LONG_TRIP_MIN_KM: return 100;
            case RANGE_KM: return 700;
            default: return 0;
        }
    }

    /** Radar alert distance for a car going {@code kmh}, from the driver's choice. */
    public static int radarWarnM(int kmh) {
        if (num(RAD_DIST_MODE) != 1) return clampWarn(num(RAD_DIST_FIXED));
        if (kmh >= speedHwy()) return clampWarn(num(RAD_DIST_HWY));
        if (kmh >= speedCity()) return clampWarn(num(RAD_DIST_ROAD));
        return clampWarn(num(RAD_DIST_CITY));
    }

    /** Speed under which the car is "in town" (km/h); limits differ by country, so the driver sets it. */
    public static int speedCity() {
        return Math.max(20, Math.min(150, num(RAD_SPEED_CITY)));
    }

    /** Speed from which the car is "on a motorway" (km/h), always above the town speed. */
    public static int speedHwy() {
        return Math.max(speedCity() + 10, Math.min(200, num(RAD_SPEED_HWY)));
    }

    private static int clampWarn(int m) {
        return Math.max(200, Math.min(2000, m));
    }

    /**
     * Hook: Android Auto's list limit as the car host gives it. With "full lists in the car" on, the app
     * asks for up to 100 rows; the host still applies its own cap where the car requires one.
     */
    private static volatile int lastListLimit = -1;

    public static int carListLimit(int limit) {
        try {
            int out = on(AA_LISTS) ? Math.max(limit, 100) : limit;
            if (out != lastListLimit) { // once per change: shows what the car allows
                lastListLimit = out;
                Drive.log("car list limit: the car gives " + limit + ", Waze asks " + out);
            }
            return out;
        } catch (Throwable t) {
            return limit;
        }
    }

    /** True when some feature needs Waze's route even with the speed cameras off. */
    public static boolean wantsRoute(Context context) {
        if (context == null) return false;
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return p.getBoolean(WEATHER, false) || p.getBoolean(FUEL_ON, false)
                || p.getBoolean(LONG_TRIP, false) || p.getBoolean(TUNNEL, false) || p.getBoolean(WALK, false)
                || p.getBoolean(POLICE_INFO, false) || p.getBoolean(POLICE_CHECK, false)
                || p.getInt(AVOID_CHECKS, 0) > 0 || p.getBoolean(JAM_SPEED, false)
                || p.getBoolean(CONVOY, false) || p.getBoolean(STOPS_ACTIVE, false);
    }

    /** True when the location hub has something to do. */
    static boolean anyLive() {
        SharedPreferences p = prefs();
        if (p == null) return false;
        // ROUTES: the fuel price of the route costs comes from the stations around the car
        return wantsRoute(Drive.app()) || p.getBoolean(OVER_ON, false) || p.getBoolean(STATS, false)
                || p.getBoolean(SECTION, false) || p.getBoolean(LONG_TRIP, false) || p.getBoolean(ROUTES, false);
    }

    /**
     * The config gate's question for a key this feature set owns: true to force it, false to leave
     * Waze's own value, null for a key that is not ours.
     */
    public static Boolean gate(String key) {
        if (KEY_INVISIBLE.equals(key) || KEY_BG_LOCATION.equals(key)) return on(GHOST);
        if (KEY_TYPE_KEYBOARD.equals(key) || KEY_TYPE_SEARCH.equals(key)) return on(UNLOCK);
        return null;
    }
}
