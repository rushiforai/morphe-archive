package app.voidhack.extension.applemusic.quality;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Build;
import app.voidhack.extension.applemusic.settings.SettingsSection;

public final class BinauralSettings {
    private BinauralSettings() {}

    public static boolean available() {
        return AudioQualityFeatures.automaticBinaural() && Build.VERSION.SDK_INT >= 33;
    }

    public static String title(Activity activity) {
        return AudioQualityStrings.text(activity, "binaural_playback");
    }

    public static void open(Activity activity) {
        SharedPreferences preferences = HeadphoneBinaural.preferences(activity);
        AlertDialog.Builder dialog = new AlertDialog.Builder(activity)
                .setTitle(title(activity))
                .setMultiChoiceItems(new String[]{AudioQualityStrings.text(activity, "binaural_speakers")},
                        new boolean[]{preferences.getBoolean(HeadphoneBinaural.SPEAKERS, false)},
                        (view, which, checked) -> preferences.edit().putBoolean(HeadphoneBinaural.SPEAKERS, checked).apply())
                .setPositiveButton(android.R.string.ok, null);
        if (PlaybackQualitySwitch.mode() != PlaybackQualitySwitch.DEFAULT) {
            dialog.setNegativeButton(AudioQualityStrings.text(activity, "binaural_auto_quality"),
                    (view, which) -> PlaybackQualitySwitch.select(PlaybackQualitySwitch.DEFAULT));
        }
        if (!AudioQualityMonitor.hasBluetoothConnectPermission(activity)) {
            dialog.setNeutralButton(AudioQualityStrings.text(activity, "binaural_allow_bluetooth"),
                    (view, which) -> activity.requestPermissions(
                            new String[]{AudioQualityMonitor.PERM_BLUETOOTH_CONNECT}, 0x4b30));
        }
        dialog.show();
    }

    public static void contributeSettings(SettingsSection section) {
        if (available()) section.addEntry(title(section.activity), () -> open(section.activity));
    }
}
