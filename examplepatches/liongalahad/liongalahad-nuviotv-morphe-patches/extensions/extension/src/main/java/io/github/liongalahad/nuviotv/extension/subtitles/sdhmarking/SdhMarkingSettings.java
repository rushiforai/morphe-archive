package io.github.liongalahad.nuviotv.extension.subtitles.sdhmarking;

import android.content.Context;
import android.content.SharedPreferences;
import io.github.liongalahad.nuviotv.extension.settings.MorpheSettingsRuntime;

public final class SdhMarkingSettings {
    static final String SDH_MARKING_KEY = "subtitles.mark_sdh";

    private SdhMarkingSettings() {}

    public static String sdhMarkingTitle() { return "Mark SDH subtitles"; }
    public static String sdhMarkingDescription() {
        return "Label SDH tracks from metadata and scan English subtitles for repeated annotations.";
    }

    public static boolean isSdhMarkingEnabled() {
        Context context = MorpheSettingsRuntime.applicationContext();
        if (context == null) return true;
        try {
            return preferences(context).getBoolean(SDH_MARKING_KEY, true);
        } catch (ClassCastException ignored) {
            return false;
        }
    }

    public static boolean toggleSdhMarkingEnabled() {
        boolean enabled = !isSdhMarkingEnabled();
        setSdhMarkingEnabled(MorpheSettingsRuntime.applicationContext(), enabled);
        return enabled;
    }

    public static void setSdhMarkingEnabled(Context context, boolean enabled) {
        MorpheSettingsRuntime.initialize(context);
        preferences(context).edit().putBoolean(SDH_MARKING_KEY, enabled).apply();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(MorpheSettingsRuntime.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }
}
