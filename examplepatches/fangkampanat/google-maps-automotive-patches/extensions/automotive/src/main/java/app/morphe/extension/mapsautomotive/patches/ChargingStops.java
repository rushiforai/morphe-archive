package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

import app.morphe.extension.shared.Utils;

/**
 * Charging stops Maps adds by itself, chosen in the BYD battery dialog (patch "BYD battery (EV)").
 * <p>
 * On a route longer than the battery, Maps adds charging stops by itself (its "daisy chain"). Google turns that feature
 * on with one flag of its client parameters, read by Maps' route screens (through their EV features, which pick the
 * manager that adds stops or Maps' no-op one), the route overview, the route results and a few screens. The flag's
 * getter passes its value through {@link #daisyChain}: with "Don't add" it is false, Google's own off state, so Maps
 * plans the route without adding stops (a charger can still be added by search). "Maps adds them" (the default) keeps
 * Google's value.
 * <p>
 * The choice is read once per process; a new one applies after a restart, which the dialog does. While BYD battery does
 * not feed Maps (off in Settings, its switch off, safe mode, not a BYD car), Maps gets Google's value.
 */
@SuppressWarnings("unused")
public final class ChargingStops {
    private static final String TAG = "MorpheArrivalBattery";
    private static final String PREFERENCES = "morphe_arrival_battery", KEY_ADD = "charging_stops_added";
    private static final int UNSET = -1;

    /** The stored choice as this process read it first, null before. */
    private static volatile Boolean startChoice;
    /** Google's value and what Maps got at the flag's last read (0 or 1), UNSET before. */
    private static volatile int googleValue = UNSET, appliedValue = UNSET;

    private ChargingStops() {
    }

    /** Injection point: Google's "add charging stops" flag at each of its returns. False with "Don't add", else Google's. */
    public static boolean daisyChain(boolean google) {
        try {
            boolean result = google && !dontAdd();
            int value = google ? 1 : 0, applied = result ? 1 : 0;
            if (googleValue != value || appliedValue != applied) {
                googleValue = value;
                appliedValue = applied;
                ReportLog.i(TAG, "Google's automatic charging stops " + (google ? "on" : "off")
                        + (result == google ? "" : ", turned off (Don't add)"));
            }
            return result;
        } catch (Throwable error) {
            return google;
        }
    }

    // "Don't add" while BYD battery feeds Maps, read once per process.
    private static boolean dontAdd() {
        if (!BydBatteryPatch.isActive()) return false;
        Boolean add = startChoice;
        if (add == null) {
            if (!Utils.isContextSet()) return false;
            add = added(Utils.getContext());
            startChoice = add;
        }
        return !add;
    }

    /** The stored choice: true for "Maps adds them" (the default). */
    static boolean added(Context context) {
        try {
            return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(KEY_ADD, true);
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "Could not read the charging stops choice", error);
            return true;
        }
    }

    /** From the dialog, right before Maps restarts: stores the choice (commit, as the process exits). False if not saved. */
    static boolean choose(Context context, boolean add) {
        boolean saved;
        try {
            saved = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(KEY_ADD, add).commit();
        } catch (RuntimeException error) {
            saved = false;
        }
        ReportLog.i(TAG, "charging stops set to " + (add ? "Maps adds them" : "don't add") + " (saved " + saved + ")");
        return saved;
    }

    /** For the problem report (main process): the stored choice, Google's value and what Maps got at the last read. */
    static JSONObject report(Context context) throws JSONException {
        int google = googleValue, applied = appliedValue;
        return new JSONObject()
                .put("choice", added(context) ? "maps" : "off")
                .put("google", google != UNSET ? google == 1 : JSONObject.NULL)
                .put("applied", applied != UNSET ? applied == 1 : JSONObject.NULL);
    }
}
