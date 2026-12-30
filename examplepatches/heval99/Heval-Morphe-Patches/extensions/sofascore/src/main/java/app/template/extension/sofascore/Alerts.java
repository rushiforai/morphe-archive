package app.template.extension.sofascore;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.QuietHours;

/**
 * Sofascore's match alerts (2026-12-24, both off by default):
 *
 * <ul>
 *   <li>"Quiet hours" ({@value #QUIET}, two times the user picks): every notification the app builds in between
 *       arrives without sound, vibration or pop-up, and no alert is read out. Nothing is dropped.</li>
 *   <li>"Separate red card and penalty alerts" ({@value #CHANNELS}): these two alerts post to a channel of their own, so
 *       Android's settings can give them another sound. Sofascore posts them to its general match info channel.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class Alerts {
    static final String QUIET = "sofascore.quiet_hours";
    static final String CHANNELS = "sofascore.alert_channels";

    private Alerts() {
    }

    /** Patched into the start of NotificationCompat.Builder.build: true makes the notification silent. */
    public static boolean quiet() {
        return QuietHours.active(QUIET);
    }

    /** Patched onto the push receiver's read of the "read alerts out loud" setting. */
    public static boolean speaks(boolean wanted) {
        return wanted && !QuietHours.active(QUIET);
    }

    /** The own channel of the alert named {@code alert} (Sofascore's NotificationSetting name): id and title, or null. */
    static String[] channelOf(Object alert) {
        if ("redcard".equals(alert)) return new String[] {"heval_red_cards", "Red cards"};
        if ("penalty".equals(alert)) return new String[] {"heval_penalties", "Penalties"};
        return null;
    }

    /**
     * Patched into the push receiver right after it asked NotificationSetting {@code setting} for its channel
     * {@code stock}: the alert's own channel, created on its first alert with the importance, sound and vibration of
     * the stock one. The receiver then drops the alert if the channel is blocked, as it does for its own channels.
     * The stock channel stays while it is missing or blocked and there is no own channel yet.
     */
    public static String channelFor(Object setting, String stock, NotificationManager manager) {
        try {
            if (Build.VERSION.SDK_INT < 26 || setting == null || manager == null || !HevalSettings.isEnabled(CHANNELS)) return stock;
            String[] own = channelOf(CountryFilter.call(setting, "getName"));
            if (own == null || manager.getNotificationChannel(own[0]) != null) return own == null ? stock : own[0];
            NotificationChannel from = manager.getNotificationChannel(stock);
            if (from == null || from.getImportance() == NotificationManager.IMPORTANCE_NONE) return stock;
            NotificationChannel channel = new NotificationChannel(own[0], own[1], from.getImportance());
            channel.setGroup(from.getGroup());
            channel.setSound(from.getSound(), from.getAudioAttributes());
            channel.enableVibration(from.shouldVibrate());
            channel.enableLights(from.shouldShowLights());
            manager.createNotificationChannel(channel);
            return own[0];
        } catch (Throwable failure) {
            HevalSettings.reportFailure(CHANNELS, failure);
            return stock;
        }
    }
}
