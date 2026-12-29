package app.voidhack.extension.applemusic.library;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import app.voidhack.extension.applemusic.appearance.ChoiceSettingsPage;

import java.util.Arrays;
import java.util.List;

final class SingSettings {
    private static final String CPU_THREADS = "cpu_threads";
    private static final List<Integer> MODES = Arrays.asList(0, -1, 1, 2, 3, 4);

    private SingSettings() {}

    static String title(Activity activity) {
        return text(activity, "settings_title");
    }

    static void open(Activity activity) {
        SharedPreferences preferences = activity.getSharedPreferences("voidhack_sing", Context.MODE_PRIVATE);
        int selected = MODES.indexOf(preferences.getInt(CPU_THREADS, 0));
        List<String> labels = Arrays.asList(
                text(activity, "automatic"), text(activity, "adaptive"),
                text(activity, "fixed_1"), text(activity, "fixed_2"),
                text(activity, "fixed_3"), text(activity, "fixed_4"));
        new ChoiceSettingsPage(activity, title(activity), PatchSettings.backLabel(activity),
                labels, Math.max(0, selected), text(activity, "threads_hint"),
                index -> preferences.edit().putInt(CPU_THREADS, MODES.get(index)).apply());
    }

    private static String text(Activity activity, String key) {
        return activity.getString(LibraryStrings.id(activity, "string", "voidhack_sing_" + key));
    }
}
