package app.voidhack.extension.applemusic.playback;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import app.voidhack.extension.applemusic.settings.PatchSettings;
import app.voidhack.extension.applemusic.settings.SettingsSection;

public final class BackgroundPlayback {
    private static final String KEEP_PLAYING = "keep_playing";
    private static final BackgroundPlaybackPolicy POLICY = new BackgroundPlaybackPolicy();

    private BackgroundPlayback() {}

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("voidhack_playback", Context.MODE_PRIVATE);
    }

    public static boolean enabled(Context context) {
        return context != null && preferences(context).getBoolean(KEEP_PLAYING, true);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context != null) preferences(context).edit().putBoolean(KEEP_PLAYING, enabled).apply();
    }

    public static void contributeSettings(SettingsSection section) {
        section.addSwitch(PatchSettings.label(section.activity, "background_playback"),
                PatchSettings.label(section.activity, "background_playback_summary"),
                enabled(section.activity), checked -> setEnabled(section.activity, checked));
    }

    public static void playRequested(Object controller) {
        POLICY.playRequested(controller, SystemClock.elapsedRealtime());
    }

    public static void prepare(Object controller, Object provider, boolean playWhenReady) {
        POLICY.prepare(controller, provider, playWhenReady, SystemClock.elapsedRealtime());
    }

    public static void audioFocusChanged(Object controller, int focusChange) {
        if (focusChange == -1 || focusChange == -2) POLICY.focusLost(controller);
    }

    public static void resumingOnFocusGain(Object controller) {
        POLICY.resumingOnFocusGain(controller);
    }

    public static void focusResult(Object controller, boolean granted) {
        POLICY.focusResult(controller, granted, SystemClock.elapsedRealtime());
    }

    public static void stateChanged(Object controller, Object source, Object active, int reported, int current) {
        POLICY.stateChanged(controller, source, active, reported, current);
    }

    public static void retrySucceeded(Object controller) {
        POLICY.restart(controller, SystemClock.elapsedRealtime());
    }

    public static void playerError(Object controller, int current, Throwable error) {
        POLICY.playerError(controller, current, isFatalError(error));
    }

    private static boolean isFatalError(Throwable error) {
        if (error == null) return false;
        try {
            Object type = error.getClass().getMethod("getType").invoke(error);
            if (type instanceof Integer value && (value == 6 || value == 10)) return true;
        } catch (ReflectiveOperationException ignored) {}
        Throwable cause = error.getCause();
        if (cause == null) return false;
        String name = cause.getClass().getName();
        if ("com.apple.android.music.playback.model.PlaybackLeaseException".equals(name)) return true;
        if (name.endsWith(".ErrorConditionException")) {
            try {
                Object code = cause.getClass().getMethod("getErrorCode").invoke(cause);
                return code instanceof Integer value && (value == 2034 || value == 3063);
            } catch (ReflectiveOperationException ignored) {}
        }
        return false;
    }

    public static void clear(Object controller) {
        POLICY.clear(controller);
    }

    public static boolean keepPlaying(Context context, Object controller) {
        return POLICY.keepPlaying(enabled(context), controller, SystemClock.elapsedRealtime());
    }
}
