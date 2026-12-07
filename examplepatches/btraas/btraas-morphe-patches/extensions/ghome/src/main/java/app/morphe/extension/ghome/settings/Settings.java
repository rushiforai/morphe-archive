package app.morphe.extension.ghome.settings;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;

public class Settings extends BaseSettings {
    /** Save each new camera event's video recording to the device. */
    public static final BooleanSetting SAVE_EVENT_VIDEOS = new BooleanSetting("morphe_ghome_save_event_videos", TRUE);
    /** Hours to keep saved event videos. */
    public static final IntegerSetting EVENT_VIDEO_HOURS = new IntegerSetting("morphe_ghome_event_video_hours", 24);

    /** Keep each camera event's details and preview images on the device. */
    public static final BooleanSetting KEEP_EVENT_HISTORY = new BooleanSetting("morphe_ghome_keep_event_history", TRUE);
    /** Hours to keep saved event details and previews. Never shorter than the videos' time. */
    public static final IntegerSetting EVENT_HISTORY_HOURS = new IntegerSetting("morphe_ghome_event_history_hours", 24);

    /** Download event videos only on Wi-Fi (all cameras). Others wait until Wi-Fi is back. */
    public static final BooleanSetting VIDEOS_WIFI_ONLY = new BooleanSetting("morphe_ghome_videos_wifi_only", FALSE);

    /** Show saved events in the app's own event lists. */
    public static final BooleanSetting SHOW_SAVED_EVENTS = new BooleanSetting("morphe_ghome_show_saved_events", TRUE);
}
