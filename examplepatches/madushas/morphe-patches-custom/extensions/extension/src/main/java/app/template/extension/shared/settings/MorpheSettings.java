package app.template.extension.shared.settings;

import android.content.Context;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * App-facing façade over a dedicated Morphe preference store. Hooks use the effective
 * value so a missing store, an unknown key, or a paused state always falls back to stock.
 */
public final class MorpheSettings {
    private static final String PREFS_NAME = "morphe_settings";
    private static volatile RuntimeSettings settings;

    private MorpheSettings() {
    }

    public static synchronized void init(Context context, Setting<?>... definitions) {
        Context app = context.getApplicationContext();
        SharedPreferencesSettingsStore store =
                new SharedPreferencesSettingsStore(app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE));
        RuntimeSettings runtime = new RuntimeSettings(store, definitions);
        try {
            runtime.apply(java.util.Collections.emptyMap());
            settings = runtime;
        } catch (RuntimeException | Error ignored) {
            settings = null;
        }
    }

    public static boolean isReady() {
        RuntimeSettings current = settings;
        return current != null && current.isReady();
    }

    public static boolean isPaused() {
        RuntimeSettings current = settings;
        return current == null || current.isPaused();
    }

    public static boolean effectiveBoolean(String key, boolean stock) {
        RuntimeSettings current = settings;
        if (current == null) return stock;
        return current.get(new Setting<>(key, Boolean.class, stock, stock, true)).effective();
    }

    public static boolean savedBoolean(String key, boolean stock) {
        RuntimeSettings current = settings;
        if (current == null) return stock;
        return current.get(new Setting<>(key, Boolean.class, stock, stock, true)).saved();
    }

    public static String effectiveString(String key, String stock) {
        RuntimeSettings current = settings;
        if (current == null) return stock;
        return current.get(new Setting<>(key, String.class, stock, stock, true)).effective();
    }

    public static void setBoolean(String key, boolean value) {
        RuntimeSettings current = requireSettings();
        current.apply(Collections.singletonMap(key, value));
    }

    public static void setString(String key, String value) {
        RuntimeSettings current = requireSettings();
        current.apply(Collections.singletonMap(key, value));
    }

    public static void setPaused(boolean paused) {
        requireSettings().setPaused(paused);
    }

    public static void reset() {
        requireSettings().reset();
    }

    public static String export() {
        return requireSettings().exportBackup();
    }

    public static void restore(String json) {
        requireSettings().restoreBackup(json);
    }

    private static RuntimeSettings requireSettings() {
        RuntimeSettings current = settings;
        if (current == null) throw new IllegalStateException("Morphe settings are not initialized");
        return current;
    }
}
