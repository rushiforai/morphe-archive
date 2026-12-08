package app.template.extension.zalo.settings;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import java.util.List;


public final class AnhpanCallRingtoneHelper {
    private static final String CALL_CHANNEL_PREFIX = "zalo_03_call_channel_";

    private AnhpanCallRingtoneHelper() {}



    public static String resolve(Object contextObj, String ignoredOriginalUri) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && contextObj instanceof Context) {
            try {
                NotificationManager manager = (NotificationManager)
                    ((Context) contextObj).getSystemService(Context.NOTIFICATION_SERVICE);
                if (manager != null) {
                    List<NotificationChannel> channels = manager.getNotificationChannels();
                    if (channels != null) {
                        for (NotificationChannel channel : channels) {
                            String id = channel.getId();
                            if (id != null && id.startsWith(CALL_CHANNEL_PREFIX)) {
                                Uri sound = channel.getSound();
                                if (sound == null) {
                                    return null;
                                }
                                if (sound.equals(Settings.System.DEFAULT_NOTIFICATION_URI)) {
                                    return defaultRingtoneUri();
                                }
                                return sound.toString();
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Fall back to system default ringtone below.
            }
        }
        return defaultRingtoneUri();
    }



    private static String defaultRingtoneUri() {
        Uri uri = Settings.System.DEFAULT_RINGTONE_URI;
        return uri != null ? uri.toString() : null;
    }
}
