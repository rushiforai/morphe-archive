package app.voidhack.extension.applemusic.quality;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import app.voidhack.extension.applemusic.library.LibrarySettings;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public final class BinauralSettings {
    private static WeakReference<Activity> owner = new WeakReference<>(null);

    private BinauralSettings() {}

    public static void attach(Activity activity) {
        owner = new WeakReference<>(activity);
    }

    public static List<?> withPreference(List<?> items) {
        WeakReference<Activity> reference = owner;
        Activity activity = reference.get();
        if (activity == null || Build.VERSION.SDK_INT < 33) return items;
        try {
            String title = AudioQualityStrings.text(activity, "binaural_playback");
            List<Object> result = new ArrayList<>(items);
            result.add(LibrarySettings.settingsAction(title, () -> {
                Activity current = reference.get();
                if (current != null && !current.isFinishing()) open(current);
            }));
            return result;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            Log.w("BinauralSettings", "Could not add audio preference", exception);
            return items;
        }
    }

    private static void open(Activity activity) {
        SharedPreferences preferences = HeadphoneBinaural.preferences(activity);
        AlertDialog.Builder dialog = new AlertDialog.Builder(activity)
                .setTitle(AudioQualityStrings.text(activity, "binaural_playback"))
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
}
