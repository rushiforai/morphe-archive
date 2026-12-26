// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.RemoteInput;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Stands in for the app's notification posts. Each feature is inactive until its patch enables it. */
public final class MessengerNotifications {
    static final String LOG = "messagelog";
    static final String QUIET = "quietmode";
    static final String OPEN_LIST = "openchatlist";
    static final String AUTO_REPLY = "autoreply";
    static final String REPLY_TEXT = "autoreplytext";
    static final String CUSTOM_SOUND = "customsound";
    static final String SOUND_URI = "customsounduri";
    static final String QUIET_GROUPS = "quietgroups";
    static final String HIDE_WORDS = "hidewords";
    static final String WORD_LIST = "hidewordlist";
    private static final String QUIET_CHANNEL = "kzx_quiet";
    private static final long REPLY_GAP_MS = 30 * 60 * 1000L;
    private static final Map<String, Long> REPLIED = new ConcurrentHashMap<>();

    private static volatile boolean logging;
    private static volatile boolean quiet;
    private static volatile boolean openList;
    private static volatile boolean autoReply;
    private static volatile boolean customSound;
    private static volatile boolean quietGroups;
    private static volatile boolean hideWords;

    private MessengerNotifications() {}

    public static void enableLog() { logging = true; }
    public static void enableQuiet() { quiet = true; }
    public static void enableOpenList() { openList = true; }
    public static void enableAutoReply() { autoReply = true; }
    public static void enableCustomSound() { customSound = true; }
    public static void enableQuietGroups() { quietGroups = true; }
    public static void enableHideWords() { hideWords = true; }

    public static void notify(NotificationManager manager, int id, Notification notification) {
        Notification result = adjust(manager, notification);
        if (result != null) manager.notify(id, result);
    }

    public static void notify(NotificationManager manager, String tag, int id, Notification notification) {
        Notification result = adjust(manager, notification);
        if (result != null) manager.notify(tag, id, result);
    }

    /** Returns null only when the user's own word list hides the message. A failure never costs a notification. */
    private static Notification adjust(NotificationManager manager, Notification notification) {
        Context context = MessengerSettings.context();
        if (context == null || notification == null) return notification;
        try {
            Bundle extras = notification.extras;
            boolean message = Notification.CATEGORY_MESSAGE.equals(notification.category)
                    || (extras != null && extras.getParcelableArray(Notification.EXTRA_MESSAGES) != null);
            if (!message) return notification;
            if (logging && MessengerSettings.on(LOG)) MessengerLog.add(context, entries(extras, notification.when));
            Parcelable[] messages = extras == null ? null : extras.getParcelableArray(Notification.EXTRA_MESSAGES);
            Bundle latest = messages == null || messages.length == 0 || !(messages[messages.length - 1] instanceof Bundle)
                    ? null : (Bundle) messages[messages.length - 1];
            CharSequence text = latest != null ? latest.getCharSequence("text")
                    : extras == null ? null : extras.getCharSequence(Notification.EXTRA_TEXT);
            if (hideWords && MessengerSettings.on(HIDE_WORDS) && containsAny(text, MessengerSettings.text(WORD_LIST))) {
                return null;
            }
            boolean group = extras != null && extras.getBoolean("android.isGroupConversation");
            // Messages the user sent carry no sender, so their echo is never answered.
            if (autoReply && !group && latest != null && latest.getCharSequence("sender") != null
                    && MessengerSettings.on(AUTO_REPLY)) {
                reply(context, notification, String.valueOf(latest.getCharSequence("sender")));
            }
            Notification result = notification;
            String sound = MessengerSettings.text(SOUND_URI);
            if ((quiet && MessengerSettings.on(QUIET)) || (quietGroups && group && MessengerSettings.on(QUIET_GROUPS))) {
                manager.createNotificationChannel(new NotificationChannel(
                        QUIET_CHANNEL, "Chế độ yên lặng", NotificationManager.IMPORTANCE_LOW));
                result = Notification.Builder.recoverBuilder(context, notification).setChannelId(QUIET_CHANNEL).build();
            } else if (customSound && !sound.isEmpty() && MessengerSettings.on(CUSTOM_SOUND)) {
                // A channel's sound is fixed once created, so each sound gets its own channel.
                String id = "kzx_sound_" + Integer.toHexString(sound.hashCode());
                NotificationChannel channel =
                        new NotificationChannel(id, "Âm báo riêng", NotificationManager.IMPORTANCE_HIGH);
                channel.setSound(Uri.parse(sound), new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT).build());
                manager.createNotificationChannel(channel);
                result = Notification.Builder.recoverBuilder(context, notification).setChannelId(id).build();
            }
            if (openList && MessengerSettings.on(OPEN_LIST)) {
                Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
                if (launch != null) {
                    result.contentIntent = PendingIntent.getActivity(context, 0, launch,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                }
            }
            return result;
        } catch (RuntimeException error) {
            return notification;
        }
    }

    static boolean containsAny(CharSequence text, String words) {
        if (text == null) return false;
        String haystack = text.toString().toLowerCase(Locale.ROOT);
        for (String word : words.split("[,\n]")) {
            String needle = word.trim().toLowerCase(Locale.ROOT);
            if (!needle.isEmpty() && haystack.contains(needle)) return true;
        }
        return false;
    }

    /** At most one automatic answer per person in each half hour. */
    static boolean mayReply(Map<String, Long> replied, String person, long now) {
        Long last = replied.get(person);
        if (last != null && now - last < REPLY_GAP_MS) return false;
        replied.put(person, now);
        return true;
    }

    private static void reply(Context context, Notification notification, String person) {
        String text = MessengerSettings.text(REPLY_TEXT).trim();
        if (text.isEmpty() || notification.actions == null) return;
        for (Notification.Action action : notification.actions) {
            RemoteInput[] inputs = action.getRemoteInputs();
            if (inputs == null || inputs.length == 0 || action.actionIntent == null) continue;
            if (!mayReply(REPLIED, person, System.currentTimeMillis())) return;
            Bundle results = new Bundle();
            for (RemoteInput input : inputs) results.putCharSequence(input.getResultKey(), text);
            Intent fill = new Intent();
            RemoteInput.addResultsToIntent(inputs, fill, results);
            try {
                action.actionIntent.send(context, 0, fill);
            } catch (PendingIntent.CanceledException expired) {
                REPLIED.remove(person);
            }
            return;
        }
    }

    private static List<String> entries(Bundle extras, long when) {
        List<String> entries = new ArrayList<>();
        if (extras == null) return entries;
        CharSequence title = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE);
        if (title == null) title = extras.getCharSequence(Notification.EXTRA_TITLE);
        Parcelable[] messages = extras.getParcelableArray(Notification.EXTRA_MESSAGES);
        if (messages != null) {
            for (Parcelable item : messages) {
                if (!(item instanceof Bundle)) continue;
                Bundle message = (Bundle) item;
                String entry = MessengerLog.entry(message.getLong("time"), title,
                        message.getCharSequence("sender"), message.getCharSequence("text"));
                if (entry != null) entries.add(entry);
            }
        } else {
            String entry = MessengerLog.entry(when, title, null, extras.getCharSequence(Notification.EXTRA_TEXT));
            if (entry != null) entries.add(entry);
        }
        return entries;
    }
}
