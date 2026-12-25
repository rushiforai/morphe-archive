package app.hushmessenger.extension;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import java.io.File;

/**
 * #393 The new-message notification's sound, picked under Your own chat sounds instead of at patch time. Android plays a
 * notification's sound from its channel and keeps the sound a channel was made with, so Messenger's own channel can't
 * take another file. A message notification that would ring goes up on a channel of HushMessenger's instead: a copy of
 * Messenger's in everything but the sound, which plays the picked copy through the extension's own provider
 * ([SoundProvider]). A new pick gets a new channel, since Android keeps a channel's first sound, and the older copies
 * go. Nothing picked, the switch off, Pause, safe mode, a silent notification and a channel the person turned down
 * all leave the notification on Messenger's channel.
 */
final class MessageSound {
    static final String SOUND = "new_message";
    static final String CHANNEL_PREFIX = "hush_message_sound_";
    /** The provider's authority is the package name plus this, the way the patch declares it. */
    static final String AUTHORITY_SUFFIX = ".hush.sound";
    private static volatile boolean logged;

    private MessageSound() {}

    static void resetForTests() {
        logged = false;
    }

    /** The address the channel plays, which names the copy it was made for so a new pick is a new address. */
    static Uri uri(Context context, String signature) {
        return Uri.parse("content://" + context.getPackageName() + AUTHORITY_SUFFIX + "/" + SOUND + "/" + signature);
    }

    /** A short tag for the picked copy, from its time and size: the same pick always gives the same channel. */
    static String signature(File copy) {
        return Long.toHexString(copy.lastModified()) + Long.toHexString(copy.length());
    }

    /** A message notification on its way up, after Open the chat list from notifications and before Quiet mode. */
    static Notification apply(Notification notification) {
        if (notification == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return notification;
        try {
            if (!Settings.wouldUse(OwnChatSounds.KEY)) return notification;
            Context context = Settings.appContext;
            if (context == null) return notification;
            File copy = OwnChatSounds.file(context, SOUND);
            String from = notification.getChannelId();
            if (!copy.isFile() || from == null || from.startsWith(CHANNEL_PREFIX) || QuietMode.CHANNEL.equals(from)) return notification;
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            NotificationChannel stock = manager == null ? null : manager.getNotificationChannel(from);
            // Only a notification that would ring gets the picked sound, so a quiet channel or one turned down stays as it is.
            if (stock == null || stock.getSound() == null || stock.getImportance() < NotificationManager.IMPORTANCE_DEFAULT) {
                return notification;
            }
            String id = channel(context, manager, stock, signature(copy));
            // A recovered builder adopts the notification it was handed, so the copy is what moves (as Quiet mode does).
            Notification moved = Notification.Builder.recoverBuilder(context, notification.clone()).setChannelId(id).build();
            Settings.enabled(OwnChatSounds.KEY);
            if (!logged) {
                logged = true;
                android.util.Log.i("HushMessenger", OwnChatSounds.KEY + ": a message notification rings with your new-message sound");
            }
            return moved;
        } catch (RuntimeException error) {
            Settings.hookFailed(OwnChatSounds.KEY, "Couldn't give the notification your sound", error);
            return notification;
        }
    }

    /**
     * HushMessenger's copy of [stock] for the pick tagged [signature], made the first time it's needed. Copies made for
     * an older pick are deleted, since they would only ring with a file that's gone.
     */
    static String channel(Context context, NotificationManager manager, NotificationChannel stock, String signature) {
        String current = CHANNEL_PREFIX + signature + "_";
        String id = current + Integer.toHexString(stock.getId().hashCode());
        for (NotificationChannel made : manager.getNotificationChannels()) {
            String madeId = made.getId();
            if (madeId.startsWith(CHANNEL_PREFIX) && !madeId.startsWith(current)) manager.deleteNotificationChannel(madeId);
        }
        if (manager.getNotificationChannel(id) != null) return id;
        NotificationChannel copy = new NotificationChannel(id,
            new SettingsText(context).get("own_chat_sounds_channel", stock.getName()), stock.getImportance());
        copy.setDescription(stock.getDescription());
        if (stock.getGroup() != null) copy.setGroup(stock.getGroup());
        copy.setShowBadge(stock.canShowBadge());
        copy.enableLights(stock.shouldShowLights());
        copy.setLightColor(stock.getLightColor());
        copy.enableVibration(stock.shouldVibrate());
        copy.setVibrationPattern(stock.getVibrationPattern());
        copy.setLockscreenVisibility(stock.getLockscreenVisibility());
        copy.setSound(uri(context, signature), stock.getAudioAttributes());
        manager.createNotificationChannel(copy);
        return id;
    }
}
