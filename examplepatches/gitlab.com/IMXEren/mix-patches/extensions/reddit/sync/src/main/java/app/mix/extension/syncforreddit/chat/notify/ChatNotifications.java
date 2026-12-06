/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.notify;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.mix.extension.reddit.Notifications;
import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.chat.data.ChatAvatars;
import app.mix.extension.syncforreddit.chat.data.ChatFeed;
import app.mix.extension.syncforreddit.chat.data.ChatRead;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;
import app.mix.extension.syncforreddit.chat.data.ChatStore;
import app.mix.extension.syncforreddit.web.WebChatBridge;
import app.mix.extension.syncforreddit.chat.ui.AccountSwitch;
import app.mix.extension.syncforreddit.chat.ui.ChatBadges;
import app.mix.extension.syncforreddit.chat.ui.ChatRoomSettingsActivity;
import app.mix.extension.syncforreddit.chat.ui.ChatRoomsActivity;
import app.mix.extension.syncforreddit.chat.ui.ChatThreadActivity;
import app.morphe.extension.shared.Utils;

/**
 * Notifies new chat messages for every account signed in to Chat, selected or not, shaped like Reddit's
 * own chat notifications. Reddit's app gets a push for each new chat message, which Sync's listener sees,
 * so checking then shows the message as soon as Reddit does, with nothing running in between. Sync's
 * scheduled inbox check checks too, for anything that came without one.
 */
public final class ChatNotifications {
    private static final String TAG = "MixChat";
    private static final String REDDIT_APP = "com.reddit.frontpage";
    private static final String CHANNEL = "mix_reddit_chat_messages";
    private static final String CHANNEL_NAME = "Reddit chat";
    private static final String REQUEST_TITLE = "Chat invite";
    // Messages kept in a chat's notification, the newest last.
    private static final int SHOWN_MESSAGES = 6;
    // Message ids already notified, so a message reported twice notifies once.
    private static final int NOTIFIED_MAX = 500;
    // As long as Reddit's chat notifications last.
    private static final long TIMEOUT_MS = 72L * 60 * 60 * 1000;
    // How long a notification waits for a sender's picture before using their default Snoo.
    private static final long PICTURE_WAIT_MS = 3000;
    private static final int PICTURE_DP = 48;
    private static final int PENDING_FLAGS = PendingIntent.FLAG_UPDATE_CURRENT
            | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
    static final String ACTION_MUTE = "app.mix.syncforreddit.chat.MUTE";
    static final String ACTION_DISMISSED = "app.mix.syncforreddit.chat.DISMISSED";
    static final String EXTRA_ACCOUNT = "account";
    static final String EXTRA_ROOM = "room_id";

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final AtomicBoolean queued = new AtomicBoolean();
    private static final Map<String, Boolean> notified = new LinkedHashMap<String, Boolean>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > NOTIFIED_MAX;
        }
    };
    /** Each chat's notified messages, by account and chat. Worker thread only. */
    private static final Map<String, List<ChatRepository.Message>> shown = new LinkedHashMap<>();
    /** Reddit's notifications removed since the last check, by chat, shown again if that check fails. */
    private static final Map<String, Notification> redditNotices = new java.util.concurrent.ConcurrentHashMap<>();
    // Reddit tags a chat notification <account id>_room_<chat id>.
    private static final String REDDIT_ROOM_TAG = "_room_";
    /** The chat on screen, which isn't notified. */
    private static volatile String openKey;

    private ChatNotifications() {
    }

    /**
     * Another app posted [notification]. One from Reddit's app can be a new chat message. Reddit's
     * notification for a chat goes at once, so it isn't seen next to ours.
     */
    public static void posted(android.service.notification.NotificationListenerService listener,
                              StatusBarNotification notification) {
        if (notification == null || !REDDIT_APP.equals(notification.getPackageName())) return;
        String tag = notification.getTag();
        int room = tag == null ? -1 : tag.indexOf(REDDIT_ROOM_TAG);
        if (room >= 0) {
            String roomId = tag.substring(room + REDDIT_ROOM_TAG.length());
            try {
                listener.cancelNotification(notification.getKey());
                redditNotices.put(roomId, notification.getNotification());
            } catch (RuntimeException unbound) {
                Log.i(TAG, "notify reddit cancel unavailable");
            }
        }
        check("reddit");
    }

    /** Sync's scheduled inbox check ran. */
    public static void scheduledCheck() {
        check("scheduled");
    }

    /** [roomId] of [account] is on screen, or nothing is when null. Its notification goes. */
    public static void showing(String account, String roomId) {
        if (account == null || roomId == null) {
            openKey = null;
            return;
        }
        String key = key(account, roomId);
        openKey = key;
        clear(key);
    }

    /** Mutes [roomId] of [account] from its notification, as Reddit's Mute does. */
    static void mute(String account, String roomId) {
        clear(key(account, roomId));
        if (!account.equalsIgnoreCase(CurrentAccount.name())) return;
        ChatRepository.Room room = ChatStore.room(account, roomId);
        if (room != null && room.muted) return;
        ChatRepository.toggleMute(account, roomId, (muted, error) -> {
            if (error != null) Log.i(TAG, "notify mute failed");
        });
    }

    /** The notification for [roomId] was dismissed, so the next message starts a new one. */
    static void dismissed(String account, String roomId) {
        String key = key(account, roomId);
        WORKER.execute(() -> shown.remove(key));
    }

    private static void clear(String key) {
        WORKER.execute(() -> {
            shown.remove(key);
            manager().cancel(key, 0);
        });
    }

    /** Checks every signed-in account once, folding checks asked for while one waits. */
    private static void check(String reason) {
        if (!queued.compareAndSet(false, true)) return;
        WORKER.execute(() -> {
            queued.set(false);
            boolean failed = false;
            for (String account : WebChatBridge.accounts()) {
                // A chat screen following this account shows its changes itself.
                if (ChatFeed.followed(account)) continue;
                ChatFeed.Changes changes = ChatFeed.catchUp(account);
                if (changes == null) {
                    failed = true;
                    continue;
                }
                // Saved chats follow, so the list and the Inbox badges are right before Chat opens.
                java.util.Set<String> touched = new java.util.HashSet<>(changes.latest.keySet());
                touched.addAll(changes.unread.keySet());
                for (String id : touched) {
                    ChatRepository.Room saved = ChatStore.room(account, id);
                    if (saved != null) ChatStore.put(account,
                            saved.changed(changes.latest.get(id), changes.unread.get(id), account));
                }
                if (!touched.isEmpty() && account.equalsIgnoreCase(CurrentAccount.name()))
                    ChatBadges.load(Utils.getContext());
                int posted = 0;
                for (ChatFeed.Incoming incoming : changes.messages) {
                    // Saved first, so Requests lists it at once when the notification opens it.
                    if (incoming.request != null && ChatStore.room(account, incoming.room) == null) {
                        ChatStore.put(account, incoming.request);
                        ChatStore.putMessages(account, incoming.room,
                                java.util.Collections.singletonList(incoming.message), true);
                    }
                    if (notify(account, incoming)) posted++;
                }
                Log.i(TAG, "notify reason=" + reason + " selected=" + account.equalsIgnoreCase(CurrentAccount.name())
                        + " incoming=" + changes.messages.size() + " posted=" + posted);
            }
            // Without a successful check, the messages Reddit notified would go unnoticed.
            for (String roomId : new ArrayList<>(redditNotices.keySet())) {
                Notification reddit = redditNotices.remove(roomId);
                if (failed && reddit != null) fallback(roomId, reddit);
            }
        });
    }

    /** Shows what Reddit's notification for [roomId] said, opening Chat. */
    private static void fallback(String roomId, Notification reddit) {
        Context context = Utils.getContext();
        android.os.Bundle extras = reddit.extras;
        String key = "reddit" + '\u0000' + roomId;
        Notification.Builder builder = builder(context)
                .setContentTitle(extras.getCharSequence(Notification.EXTRA_TITLE))
                .setContentText(extras.getCharSequence(Notification.EXTRA_TEXT))
                .setSmallIcon(syncIcon())
                .setColor(syncColor())
                .setWhen(reddit.when)
                .setShowWhen(true)
                .setAutoCancel(true)
                .setCategory(Notification.CATEGORY_MESSAGE)
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .setContentIntent(activity(context, new Intent(context, ChatRoomsActivity.class), key, 0));
        manager().notify(key, 0, builder.build());
        Log.i(TAG, "notify fallback shown");
    }

    private static boolean notify(String account, ChatFeed.Incoming incoming) {
        ChatRepository.Message message = incoming.message;
        if (message.id.isEmpty() || notified.put(message.id, true) != null) return false;
        // Already read here, such as on another account's screen before the feed caught up.
        if (message.timestamp <= ChatRead.lastRead(Utils.getContext(), account, incoming.room)) return false;
        String key = key(account, incoming.room);
        if (key.equals(openKey)) return false;
        ChatRepository.Room room = ChatStore.room(account, incoming.room);
        if (room != null && room.muted) return false;
        List<ChatRepository.Message> messages = shown.get(key);
        if (messages == null) shown.put(key, messages = new ArrayList<>());
        messages.add(message);
        while (messages.size() > SHOWN_MESSAGES) messages.remove(0);
        Context context = Utils.getContext();
        boolean direct = oneToOne(room, messages);
        String title = incoming.request != null ? REQUEST_TITLE
                : room != null && room.title != null && !room.title.isEmpty() ? room.title : sender(message, null);
        boolean selected = account.equalsIgnoreCase(CurrentAccount.name()) && room != null;
        // Opens the chat at its first unread message, or Requests for a request, switching to its account
        // when another is selected.
        Intent chat = incoming.request != null ? new Intent(context, ChatRoomsActivity.class).putExtra("account", account)
                .putExtra(ChatRoomsActivity.EXTRA_REQUESTS, true)
                .putExtra(AccountSwitch.EXTRA_SWITCH, !account.equalsIgnoreCase(CurrentAccount.name()))
                : room == null ? launch(context)
                : ChatRoomsActivity.roomExtras(new Intent(context, ChatThreadActivity.class), account, room)
                .putExtra("unread", Math.max(room.unread, messages.size()))
                .putExtra(AccountSwitch.EXTRA_SWITCH, !selected);

        Notification.Builder builder = builder(context);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // As Reddit's: a conversation named after the chat, its messages piling up until read.
            Notification.MessagingStyle style = new Notification.MessagingStyle(
                    new android.app.Person.Builder().setName(account).build());
            style.setConversationTitle(title);
            style.setGroupConversation(!direct);
            // One person per sender, with their picture, so their messages show under one avatar.
            Map<String, android.app.Person> people = new LinkedHashMap<>();
            for (ChatRepository.Message each : messages) {
                android.app.Person person = people.get(each.sender);
                if (person == null) {
                    String name = sender(each, direct ? title : null);
                    android.app.Person.Builder sender = new android.app.Person.Builder().setName(name).setKey(each.sender);
                    android.graphics.Bitmap picture = picture(account, each, name);
                    if (picture != null) sender.setIcon(android.graphics.drawable.Icon.createWithBitmap(picture));
                    people.put(each.sender, person = sender.build());
                }
                style.addMessage(new Notification.MessagingStyle.Message(each.body, each.timestamp, person));
            }
            builder.setStyle(style);
        } else {
            builder.setContentTitle(title).setContentText(direct ? message.body
                    : sender(message, null) + ": " + message.body);
        }
        PendingIntent open = activity(context, chat, key, 0);
        builder.setSmallIcon(syncIcon())
                .setColor(syncColor())
                .setSubText(account)
                .setWhen(message.timestamp)
                .setShowWhen(true)
                .setAutoCancel(true)
                .setCategory(Notification.CATEGORY_MESSAGE)
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .setGroup(incoming.room)
                .setContentIntent(open)
                .setDeleteIntent(broadcast(context, ACTION_DISMISSED, account, incoming.room, key));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) builder.setTimeoutAfter(TIMEOUT_MS);
        if (incoming.request != null) {
            manager().notify(key, 0, builder.build());
            return true;
        }
        // Reddit's actions. Another account's chat can't be changed from here, so they open Sync.
        PendingIntent mute = selected ? broadcast(context, ACTION_MUTE, account, incoming.room, key) : open;
        PendingIntent settings = selected ? activity(context, ChatRoomsActivity.roomExtras(
                new Intent(context, ChatRoomSettingsActivity.class), account, room), key, 1) : open;
        builder.addAction(new Notification.Action.Builder(null, "Reply", open).build())
                .addAction(new Notification.Action.Builder(null, "Mute", mute).build())
                .addAction(new Notification.Action.Builder(null, "Chat settings", settings).build());
        manager().notify(key, 0, builder.build());
        return true;
    }

    /**
     * Whether the chat has one other person. A chat a private message started is named after its
     * subject and often comes without a chat type, so its members and senders count too.
     */
    private static boolean oneToOne(ChatRepository.Room room, List<ChatRepository.Message> messages) {
        if (room != null && ("direct".equals(room.kind) || "reddit_titled_direct".equals(room.kind))) return true;
        if (room != null && room.people.size() > 1) return false;
        java.util.Set<String> senders = new java.util.HashSet<>();
        for (ChatRepository.Message message : messages) if (!message.mine) senders.add(message.sender);
        return senders.size() <= 1;
    }

    /**
     * [message]'s sender's picture as Chat shows it: their profile picture, else their default Snoo.
     */
    private static android.graphics.Bitmap picture(String account, ChatRepository.Message message, String name) {
        String url = message.avatar;
        if (url == null || url.isEmpty()) {
            String[] profile = {null};
            java.util.concurrent.CountDownLatch answered = new java.util.concurrent.CountDownLatch(1);
            ChatRepository.profileAvatar(account, message.sender, name, (found, error) -> {
                profile[0] = found;
                answered.countDown();
            });
            try {
                answered.await(PICTURE_WAIT_MS, java.util.concurrent.TimeUnit.MILLISECONDS);
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
            }
            url = profile[0];
        }
        android.graphics.Bitmap picture = url == null || url.isEmpty() ? null : ChatAvatars.loadNow(url, pictureSize());
        if (picture == null) picture = ChatAvatars.loadNow(ChatAvatars.defaultFor(name), pictureSize());
        return picture == null ? null : round(picture);
    }

    /** [picture] cut to a circle, as Chat shows it. Android shows a sender's picture as given. */
    private static android.graphics.Bitmap round(android.graphics.Bitmap picture) {
        int size = Math.min(picture.getWidth(), picture.getHeight());
        android.graphics.Bitmap round = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888);
        android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new android.graphics.BitmapShader(picture, android.graphics.Shader.TileMode.CLAMP,
                android.graphics.Shader.TileMode.CLAMP));
        android.graphics.Matrix center = new android.graphics.Matrix();
        center.setTranslate((size - picture.getWidth()) / 2f, (size - picture.getHeight()) / 2f);
        paint.getShader().setLocalMatrix(center);
        new android.graphics.Canvas(round).drawCircle(size / 2f, size / 2f, size / 2f, paint);
        return round;
    }

    private static int pictureSize() {
        return Math.round(PICTURE_DP * Utils.getContext().getResources().getDisplayMetrics().density);
    }

    /** The sender's name. In a chat with one other person, [direct] is their name. */
    private static String sender(ChatRepository.Message message, String direct) {
        String name = message.senderName;
        // A chat not loaded since Sync started has no member names, only account ids.
        if (direct != null && (name == null || name.isEmpty() || name.startsWith("t2_"))) return direct;
        return name == null || name.isEmpty() ? "Reddit chat" : name;
    }

    /** Sync's start screen, for a chat not loaded yet. */
    private static Intent launch(Context context) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        return intent != null ? intent : new Intent();
    }

    private static PendingIntent activity(Context context, Intent intent, String key, int action) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(context, key.hashCode() * 31 + action, intent, PENDING_FLAGS);
    }

    private static PendingIntent broadcast(Context context, String action, String account, String roomId, String key) {
        Intent intent = new Intent(context, ChatNotificationReceiver.class).setAction(action)
                .putExtra(EXTRA_ACCOUNT, account).putExtra(EXTRA_ROOM, roomId);
        return PendingIntent.getBroadcast(context, key.hashCode() * 31 + action.hashCode(), intent, PENDING_FLAGS);
    }

    /** A notification in the Reddit chat channel, made on first use, at Reddit's importance. */
    private static Notification.Builder builder(Context context) {
        return Notifications.builder(context, CHANNEL, CHANNEL_NAME, "New messages in Reddit chat");
    }

    /** The icon Sync's notifications use, which follows its app icon choice. Written during patching. */
    private static int syncIcon() {
        throw new UnsupportedOperationException();
    }

    /** The colour of Sync's message notifications. Written during patching. */
    private static int syncColor() {
        throw new UnsupportedOperationException();
    }

    private static NotificationManager manager() {
        return (NotificationManager) Utils.getContext().getSystemService(Context.NOTIFICATION_SERVICE);
    }

    private static String key(String account, String roomId) {
        return "mix_chat\u0000" + account.toLowerCase(Locale.ROOT) + '\u0000' + roomId;
    }
}
