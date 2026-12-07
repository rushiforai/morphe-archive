package app.morphe.extension.ghome.settings;

import static app.morphe.extension.shared.StringRef.str;

import android.content.Context;
import android.content.SharedPreferences;

import app.morphe.extension.shared.Utils;

/**
 * Per-camera Morphe settings, keyed by the camera's device id. A camera without its own value
 * uses the global setting's value.
 */
public final class CameraSettings {
    private static final String PREFS = "morphe_ghome_cameras";

    public static final String KEEP_EVENT_HISTORY = "keep_event_history";
    public static final String EVENT_HISTORY_HOURS = "event_history_hours";
    /** The older setting, in days. Read once when no hours are set. */
    private static final String EVENT_HISTORY_DAYS = "event_history_days";
    public static final String SAVE_EVENT_VIDEOS = "save_event_videos";
    public static final String EVENT_VIDEO_HOURS = "event_video_hours";

    private CameraSettings() {
    }

    private static SharedPreferences prefs() {
        return Utils.getContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String key(String deviceId, String name) {
        return (deviceId == null ? "" : deviceId) + "." + name;
    }

    public static boolean keepEventHistory(String deviceId) {
        return prefs().getBoolean(key(deviceId, KEEP_EVENT_HISTORY), Settings.KEEP_EVENT_HISTORY.get());
    }

    /** Hours to keep the camera's events: never shorter than its videos are kept. */
    public static int eventHistoryHours(String deviceId) {
        SharedPreferences prefs = prefs();
        String hoursKey = key(deviceId, EVENT_HISTORY_HOURS);
        String daysKey = key(deviceId, EVENT_HISTORY_DAYS);
        int hours;
        if (prefs.contains(hoursKey)) {
            hours = prefs.getInt(hoursKey, Settings.EVENT_HISTORY_HOURS.get());
        } else if (prefs.contains(daysKey)) {
            hours = prefs.getInt(daysKey, 1) * 24;
            prefs.edit().putInt(hoursKey, hours).remove(daysKey).apply();
        } else {
            hours = Settings.EVENT_HISTORY_HOURS.get();
        }
        return Math.max(hours, eventVideoHours(deviceId));
    }

    public static boolean saveEventVideos(String deviceId) {
        return prefs().getBoolean(key(deviceId, SAVE_EVENT_VIDEOS), Settings.SAVE_EVENT_VIDEOS.get());
    }

    public static int eventVideoHours(String deviceId) {
        return prefs().getInt(key(deviceId, EVENT_VIDEO_HOURS), Settings.EVENT_VIDEO_HOURS.get());
    }

    public static void put(String deviceId, String name, boolean value) {
        prefs().edit().putBoolean(key(deviceId, name), value).apply();
    }

    public static void put(String deviceId, String name, int value) {
        prefs().edit().putInt(key(deviceId, name), value).apply();
    }

    /** A time to keep something: "12 hours", "24 hours", "3 days". */
    public static String duration(int hours) {
        return hours >= 48 && hours % 24 == 0
                ? str("morphe_ghome_days", hours / 24)
                : str("morphe_ghome_hours", hours);
    }

    /** A short summary of the camera's settings. */
    public static String summary(String deviceId) {
        String events = keepEventHistory(deviceId)
                ? str("morphe_ghome_summary_events_kept", duration(eventHistoryHours(deviceId)))
                : str("morphe_ghome_summary_events_not_kept");
        String videos = saveEventVideos(deviceId)
                ? str("morphe_ghome_summary_videos_kept", duration(eventVideoHours(deviceId)))
                : str("morphe_ghome_summary_videos_not_saved");
        return str("morphe_ghome_summary", events, videos);
    }
}
