package dev.jason.gboardpatches.extension.bluetoothmicrophone;

import android.content.*;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardBluetoothMicrophoneSettings {
    public static final String PREF_KEY_ENABLED = "pref_use_bluetooth_microphone_override_enabled";
    public static final boolean DEFAULT_ENABLED = false;
    private GboardBluetoothMicrophoneSettings() {}

    public static boolean readEnabled(Context ctx) {
        SharedPreferences p = GboardPatchesSettings.preferences(ctx); ensureDefault(p); return readEnabled(p);
    }
    public static boolean readEnabled(SharedPreferences p) { return GboardBooleanFlagSettings.readEnabled(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static void ensureDefault(SharedPreferences p) { GboardBooleanFlagSettings.ensureDefault(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static boolean writeEnabled(Context ctx, boolean en) { return ctx != null && writeEnabled(GboardPatchesSettings.preferences(ctx), en); }
    public static boolean writeEnabled(SharedPreferences p, boolean en) { return GboardBooleanFlagSettings.writeEnabled(p, PREF_KEY_ENABLED, en); }
}
