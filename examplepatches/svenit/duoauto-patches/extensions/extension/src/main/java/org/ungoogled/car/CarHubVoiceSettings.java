package org.ungoogled.car;

import android.content.Context;
import android.content.SharedPreferences;

/** Which signs Carhub reads out, and the speed margin for the over-the-limit warning. */
public final class CarHubVoiceSettings {
    static final String PREFS = "ungoogled_duoauto_voice";
    static final String ENABLED = "voice_enabled";
    static final String OFFSET = "voice_over_speed_offset";
    static final String MUTED = "voice_muted";
    static final String MUTE_POSITION = "voice_mute_position";
    /** The settings of each kind, in the order the settings screen lists them. */
    public static final String[] KEYS = {"current_speed", "next_speed", "over_speed", "speed_camera", "camera_ai",
            "traffic_camera", "traffic_light", "residential_start", "residential_end", "no_overtaking",
            "no_overtaking_end", "dangerous_curve", "dangerous_intersection", "dangerous_merge",
            "railroad_crossing", "toll", "speed_bump", "no_car", "tunnel"};
    public static final String[] LABELS = {"Current speed limit", "Next speed limit", "Over the speed limit",
            "Speed camera", "AI camera", "Traffic camera", "Traffic light", "Entering a residential area",
            "Leaving a residential area", "No overtaking", "End of no overtaking", "Dangerous curve",
            "Dangerous intersection", "Dangerous merge", "Railway crossing", "Toll booth", "Speed bump",
            "No cars", "Entering a tunnel"};

    private CarHubVoiceSettings() {}

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean enabled(Context context) {
        return preferences(context).getBoolean(ENABLED, true);
    }

    public static void setEnabled(Context context, boolean on) {
        preferences(context).edit().putBoolean(ENABLED, on).apply();
    }

    /** The quick mute button on the navigation screen: silences the voice, every other setting kept. */
    public static boolean muted(Context context) {
        return preferences(context).getBoolean(MUTED, false);
    }

    public static void setMuted(Context context, boolean muted) {
        preferences(context).edit().putBoolean(MUTED, muted).apply();
    }

    /** Whether the quick mute button is shown: whenever Carhub is the alert source. */
    public static boolean muteButton(Context context) {
        return context != null && WazeModSource.DUOAUTO.equals(WazeModSource.selected(context));
    }

    /** Where the mute button sits on the map, as PhoneSpeedLimit.POSITION_LABELS: bottom left by default. */
    public static int mutePosition(Context context) {
        int value = preferences(context).getInt(MUTE_POSITION, 2);
        return value >= 0 && value < PhoneSpeedLimit.POSITION_LABELS.length ? value : 2;
    }

    public static void setMutePosition(Context context, int value) {
        preferences(context).edit().putInt(MUTE_POSITION, value).apply();
    }

    /** Bit i: [KEYS][i] is read out. */
    public static int mask(Context context) {
        SharedPreferences p = preferences(context);
        int mask = 0;
        for (int i = 0; i < KEYS.length; i++) if (p.getBoolean("voice_" + KEYS[i], true)) mask |= 1 << i;
        return mask;
    }

    public static void setMask(Context context, int mask) {
        SharedPreferences.Editor editor = preferences(context).edit();
        for (int i = 0; i < KEYS.length; i++) editor.putBoolean("voice_" + KEYS[i], (mask & (1 << i)) != 0);
        editor.apply();
    }

    /** km/h added to the speed before it is compared with the limit, -5 to 5. */
    public static int offset(Context context) {
        return Math.max(-5, Math.min(5, preferences(context).getInt(OFFSET, 0)));
    }

    public static void setOffset(Context context, int kmh) {
        preferences(context).edit().putInt(OFFSET, Math.max(-5, Math.min(5, kmh))).apply();
    }

    /** Whether the sound [voiceKey] (a file name: next_speed_60, tunnel_with_light, ...) is read out. */
    static boolean speaks(SharedPreferences p, String voiceKey) {
        if (!p.getBoolean(ENABLED, true) || voiceKey == null || voiceKey.isEmpty()) return false;
        String key;
        if (voiceKey.startsWith("current_speed_")) key = "current_speed";
        else if (voiceKey.startsWith("next_speed_")) key = "next_speed";
        else if ("over_speed_limit".equals(voiceKey)) key = "over_speed";
        else if ("tunnel_with_light".equals(voiceKey)) key = "tunnel";
        else key = voiceKey;
        return p.getBoolean("voice_" + key, true);
    }
}
