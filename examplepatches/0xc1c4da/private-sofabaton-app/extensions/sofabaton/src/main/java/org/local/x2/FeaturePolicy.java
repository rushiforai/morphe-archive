package org.local.x2;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import java.util.Map;

/** Local opt-ins. An enabled update check still requires an explicit user action. */
public final class FeaturePolicy {
    private static final String FILE = "org.local.x2.preferences";
    private static final String VERSION = "schema_version";
    private static final int SCHEMA = 1;
    private static volatile SharedPreferences preferences;

    enum Feature {
        IR("ir", true, "x2_ir_database"),
        BT("bt", true, "x2_bt_database"),
        APP("app", true, "x2_app_updates"),
        FIRMWARE("firmware", true, "x2_firmware_updates"),
        HUE("hue", false, "x2_hue"),
        GOVEE("govee", false, "x2_govee"),
        LIFX("lifx", false, "x2_lifx"),
        BACKUP("backup", true, "x2_local_backup");

        final String key;
        final boolean initial;
        final String label;

        Feature(String key, boolean initial, String label) {
            this.key = key;
            this.initial = initial;
            this.label = label;
        }

        boolean installed() {
            switch (this) {
                case IR:
                case BT: return AppliedFeatures.catalogues();
                case APP:
                case FIRMWARE: return AppliedFeatures.updates();
                case HUE:
                case GOVEE:
                case LIFX: return AppliedFeatures.lighting();
                case BACKUP: return AppliedFeatures.backup();
                default: return false;
            }
        }

        static Feature find(String key) {
            for (Feature feature : values()) {
                if (feature.key.equals(key)) return feature;
            }
            return null;
        }
    }

    private FeaturePolicy() {}

    public static synchronized void init(Context context) {
        SharedPreferences store = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        applyDefaults(store, false);
        preferences = store;
    }

    private static void applyDefaults(SharedPreferences store, boolean reset) {
        Map<String, ?> saved = store.getAll();
        SharedPreferences.Editor editor = store.edit();
        Object version = saved.get(VERSION);
        if (!(version instanceof Integer) || (Integer) version < SCHEMA) {
            editor.putInt(VERSION, SCHEMA);
        }
        // Validate on every startup, including upgrades with partially populated data.
        for (Feature feature : Feature.values()) {
            if (!feature.installed()) continue;
            if (reset || !(saved.get(feature.key) instanceof Boolean)) {
                editor.putBoolean(feature.key, feature.initial);
            }
        }
        editor.apply();
    }

    static void reset() {
        applyDefaults(preferences, true);
    }

    static void set(Feature feature, boolean value) {
        if (!feature.installed()) return;
        preferences.edit().putBoolean(feature.key, value).apply();
    }

    public static boolean enabled(String key) {
        SharedPreferences store = preferences;
        Feature feature = Feature.find(key);
        return store != null && feature != null && feature.installed()
                && store.getBoolean(key, feature.initial);
    }

    static String text(Context context, String name) {
        int id = context.getResources().getIdentifier(name, "string", context.getPackageName());
        return context.getString(id);
    }

    public static String genericName(Context context) {
        return text(context, "x2_generic_ir_name");
    }

    public static boolean allow(Context context, String key) {
        if (enabled(key)) return true;
        Feature feature = Feature.find(key);
        Activity activity = activityOf(context);
        if (feature != null && feature.installed() && activity != null) {
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                new AlertDialog.Builder(activity)
                        .setTitle(text(activity, feature.label))
                        .setMessage(text(activity, "x2_feature_disabled"))
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(text(activity, "x2_preferences_title"),
                                (dialog, which) -> open(activity))
                        .show();
            });
        }
        return false;
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    public static void open(Context context) {
        Intent intent = new Intent(context, PreferencesActivity.class);
        if (activityOf(context) == null) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    public static void attach(Activity activity) {
        View button = activity.getWindow().getDecorView().findViewWithTag("x2.preferences");
        if (button != null) button.setOnClickListener(view -> open(activity));
    }
}
