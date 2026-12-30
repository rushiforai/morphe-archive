package app.template.extension.flashscore;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;

import app.template.extension.hevalcontrols.AppContext;
import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Separate alert types" ({@value #FEATURE_ID}, 2026-12-24): the app posts every match alert in one notification
 * channel, so Android has one sound for all of them. While the switch is on, goals, red cards, starts, ends and
 * line-ups get a channel of their own, copied from the app's; the user picks their sounds in Android's settings.
 *
 * <p>The app's alert builder runs on one thread from the push to the notification data: {@link #begin} notes the
 * alert's type at its start and {@link #channel} answers the channel where it names the app's. The voice channel and
 * a main channel the user turned off stay as they are.
 */
@SuppressWarnings("unused")
public final class AlertChannels {
    static final String FEATURE_ID = "flashscore.alert_channels";
    /** The app's match channel; the second name is used after it moved an old channel to new settings. */
    static final String MAIN = "livesport-sport-channel-id", MAIN_MOVED = "livesport-sport-channel-id-mig";
    static final String PREFIX = "heval-flashscore-alerts-";

    /** Channel id suffix and name of each group; everything else is {@link #OTHER} and stays in the app's channel. */
    private static final String[][] GROUPS = {
        {"goals", "Goals"}, {"red_cards", "Red cards"}, {"start", "Match start"}, {"end", "Match end"}, {"lineups", "Line-ups"},
    };
    static final int GOALS = 0, RED_CARDS = 1, START = 2, END = 3, LINEUPS = 4, OTHER = -1;

    private static final ThreadLocal<Integer> type = new ThreadLocal<>();

    private AlertChannels() {
    }

    /** Patched: the alert type (settingTypeId) of notification config {@code config}. */
    public static int alertType(Object config) {
        return 0;
    }

    /** The group of alert type {@code id}, from the app's own list of alert types. */
    static int groupOf(int id) {
        switch (id) {
            case 30: // The score changed.
            case 31: // The score changed, with the scorer.
            case 201: // A followed player's goal.
                return GOALS;
            case 32:
            case 205: // A followed player's red card.
                return RED_CARDS;
            case 2: case 3: case 4: case 5: case 6: // Some time before the start.
            case 20: case 21: case 22: case 51: // Match, race, race stage and period start.
                return START;
            case 50: case 60: case 61: case 62: // Period, match, race and race stage end.
                return END;
            case 10:
            case 200: // A followed player is in the line-up.
                return LINEUPS;
            default:
                return OTHER;
        }
    }

    static boolean isMain(String channel) {
        return MAIN.equals(channel) || MAIN_MOVED.equals(channel);
    }

    /** Patched at the start of the app's alert builder. */
    public static void begin(Object config) {
        try {
            type.set(alertType(config));
        } catch (Throwable failure) {
            type.remove();
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    /** Patched where the builder hands the channel over: the group's channel, or {@code channel} itself. */
    public static String channel(String channel) {
        try {
            Integer id = type.get();
            type.remove();
            if (id == null || !isMain(channel) || !HevalSettings.isEnabled(FEATURE_ID)) return channel;
            int group = groupOf(id);
            NotificationManager manager = group == OTHER ? null : manager();
            if (manager == null) return channel;
            NotificationChannel main = manager.getNotificationChannel(channel);
            // Without the app's channel (or with it turned off) the app's own rules decide.
            if (main == null || main.getImportance() == NotificationManager.IMPORTANCE_NONE) return channel;
            return ensure(manager, main, group);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
            return channel;
        }
    }

    /**
     * Patched before Application.onCreate returns: the channels exist before the first alert, so their sounds can be
     * set; with the switch off they are removed again (Android restores a channel's settings when it comes back).
     */
    public static void prepare() {
        try {
            NotificationManager manager = manager();
            if (manager == null) return;
            boolean on = HevalSettings.isEnabled(FEATURE_ID);
            NotificationChannel main = on ? manager.getNotificationChannel(MAIN_MOVED) : null;
            if (on && main == null) main = manager.getNotificationChannel(MAIN);
            for (int group = 0; group < GROUPS.length; group++) {
                String id = PREFIX + GROUPS[group][0];
                if (main != null) {
                    ensure(manager, main, group);
                } else if (!on && manager.getNotificationChannel(id) != null) {
                    manager.deleteNotificationChannel(id);
                }
            }
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    private static String ensure(NotificationManager manager, NotificationChannel main, int group) {
        String id = PREFIX + GROUPS[group][0];
        if (manager.getNotificationChannel(id) != null) return id;
        NotificationChannel channel = new NotificationChannel(id, "Match alerts: " + GROUPS[group][1], main.getImportance());
        channel.setGroup(main.getGroup());
        channel.setSound(main.getSound(), main.getAudioAttributes());
        channel.enableVibration(main.shouldVibrate());
        if (main.getVibrationPattern() != null) channel.setVibrationPattern(main.getVibrationPattern());
        channel.enableLights(main.shouldShowLights());
        channel.setLightColor(main.getLightColor());
        channel.setLockscreenVisibility(main.getLockscreenVisibility());
        channel.setShowBadge(main.canShowBadge());
        manager.createNotificationChannel(channel);
        return id;
    }

    private static NotificationManager manager() {
        Context context = AppContext.currentApplication();
        return context == null ? null : (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
    }
}
