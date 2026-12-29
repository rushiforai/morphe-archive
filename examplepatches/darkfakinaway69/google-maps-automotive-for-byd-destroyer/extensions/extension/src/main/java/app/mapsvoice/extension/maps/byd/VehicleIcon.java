package app.mapsvoice.extension.maps.byd;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import app.mapsvoice.extension.settings.RestartPrompt;
import app.mapsvoice.extension.settings.SettingsPage;

/**
 * Your vehicle instead of the arrow while navigating (owner, 2026-12-20), as phone Maps offers it. The car version of Maps
 * has all of it inside (Google's 3D models, their download, the drawing) but no screen to choose one, and Google's server
 * switch for it ("Navatar") is off there. The patch passes that switch through {@link #enabled}; the choice made here is
 * written where Maps keeps the phone's choice (its "settings_preference": custom_chevron_model_name and _opt_in), just
 * before Maps reads it. Google's models for now (its manifest, ssl.gstatic.com/maps/chevrons/manifests/models0.json:
 * car, truck, SUV); own models later. Logcat tag {@code MapsVehicleIcon}.
 */
@SuppressWarnings("unused")
public final class VehicleIcon {
    private static final String TAG = "MapsVehicleIcon";
    public static final String TITLE = "Vehicle icon";
    private static final String PREFS = "byd_vehicle_icon";
    private static final String KEY = "model";
    /** Maps' own settings file and keys (26.11), the phone's choice. */
    private static final String MAPS_PREFS = "settings_preference";
    private static final String MAPS_MODEL = "custom_chevron_model_name", MAPS_COLOUR = "custom_chevron_model_color_id",
            MAPS_OPT_IN = "custom_chevron_opt_in";
    /** Maps' newer place for the same choice: copied once from the keys above, which it then no longer reads. */
    private static final String MAPS_COPY = "custom_chevron_config";
    /** The choice last written for Maps. */
    private static final String KEY_WRITTEN = "written";
    /** The choices: Maps' arrow, then Google's models by their names in its manifest. */
    private static final String[] LABELS = {"Arrow", "Car", "Truck", "SUV"};
    private static final String[] MODELS = {"", "car", "truck", "SUV"};
    private static volatile String lastLog;

    private VehicleIcon() {
    }

    /** Turned on by the patch: its row in BYD Settings. */
    public static boolean patched() {
        return false;
    }

    private static SharedPreferences prefs(Context c) {
        return c == null ? null : c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static int choice(Context c) {
        SharedPreferences p = prefs(c);
        int i = p == null ? 0 : p.getInt(KEY, 0);
        return i >= 0 && i < MODELS.length ? i : 0;
    }

    /**
     * Maps' switch for its vehicle icons, each time it asks (as its screen opens, not as navigation starts): on with a model chosen here, which is
     * then written where Maps reads the choice; Maps' own answer with the arrow.
     */
    public static boolean enabled(boolean google) {
        try {
            Context c = BydCar.context();
            if (c == null) return google;
            int i = choice(c);
            write(c, i);
            log(i == 0 ? "arrow (Maps' switch: " + google + ")" : "model " + MODELS[i]);
            return i != 0 || google;
        } catch (Throwable t) {
            Log.w(TAG, "vehicle icon failed", t);
            return google;
        }
    }

    /**
     * The choice, where Maps keeps the phone's: the model's name, its colour (Google's first) and that it was chosen. A
     * changed choice also removes Maps' own copy, so Maps copies it again. Saved at once: Maps may restart right after.
     */
    private static void write(Context c, int i) {
        SharedPreferences maps = c.getSharedPreferences(MAPS_PREFS, Context.MODE_PRIVATE), own = prefs(c);
        boolean changed = own.getInt(KEY_WRITTEN, 0) != i;
        boolean there = i == 0 ? !maps.contains(MAPS_MODEL) && !maps.contains(MAPS_OPT_IN)
                : MODELS[i].equals(maps.getString(MAPS_MODEL, "")) && maps.getInt(MAPS_OPT_IN, 0) != 0;
        if (there && !changed) return;
        SharedPreferences.Editor edit = maps.edit();
        if (i == 0) edit.remove(MAPS_MODEL).remove(MAPS_COLOUR).remove(MAPS_OPT_IN);
        else edit.putString(MAPS_MODEL, MODELS[i]).putInt(MAPS_COLOUR, 0).putInt(MAPS_OPT_IN, 1);
        if (changed) edit.remove(MAPS_COPY);
        if (edit.commit() && changed) own.edit().putInt(KEY_WRITTEN, i).commit();
    }

    private static void log(String text) {
        if (text.equals(lastLog)) return;
        lastLog = text;
        Log.i(TAG, text);
    }

    public static String summary(Context context) {
        return LABELS[choice(context)];
    }

    public static void openPage(Activity host) {
        SettingsPage.open(host, null, TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            SharedPreferences p = prefs(host);
            int i = choice(host);
            rows.add(SettingsPage.Row.segmented("While navigating", i == 0 ? "Maps' blue arrow"
                    : "Google's 3D " + LABELS[i].toLowerCase(java.util.Locale.ROOT) + " instead of the arrow", LABELS, i,
                    n -> {
                        if (p == null || n == choice(host)) return;
                        p.edit().putInt(KEY, n).commit();
                        try {
                            write(host, n);
                        } catch (Throwable t) {
                            Log.w(TAG, "vehicle icon not saved for Maps", t);
                        }
                        RestartPrompt.ask(host, TITLE, "Maps shows the " + (n == 0 ? "arrow" : LABELS[n].equals("SUV") ? "SUV"
                                : LABELS[n].toLowerCase(java.util.Locale.ROOT)) + " after it restarts.");
                    }));
            rows.add(SettingsPage.Row.note("Google's own models, the ones phone Maps offers. Maps downloads the chosen one "
                    + "from Google once (it needs the internet) and shows it while navigating, after Maps restarts."));
            return rows;
        });
    }
}
