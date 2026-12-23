/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.service.notification.StatusBarNotification;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Function;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Tell me when my message is read (#168): a quiet notification when Telegram moves a chat's read
 * mark past one of your messages, the mark that turns one check into two. The server sends it to
 * the app anyway, so nothing is asked of Telegram, and the exact time a message was read, which
 * Telegram keeps for its own screen, stays out of it.
 *
 * <p>A mark counts once, and only past the one Telegram already has. The chat on screen, Saved
 * Messages, bots, channels and chats hidden with Hide from chat list never get a notification.
 * Groups have a switch of their own, since a group's mark moves with its first reader and doesn't
 * say who that was. With the third switch on, only chats picked from their own menu
 * ({@link ReadNoticesMenu}) count, and each account keeps its own picks.
 */
public final class ReadNotices {
    private ReadNotices() {}

    static final String FAMILY = FamilyNames.SILENCE_NON_CONTACTS;
    static final String CHANNEL = "hushtelegram_read_notices";
    static final String PREFS = "hushtelegram_read_notice_chats";
    static final int NOTIFICATION_ID = 0x4854_5252;
    /** Telegram's own notifications ask for a chat this way, with anything after it to tell two apart. */
    private static final String OPEN_CHAT = "com.tmessages.openchat";

    /**
     * How many of these can wait in the shade. Android stops an app at 50 notifications and drops
     * the next one, so catching up after a day offline mustn't use up the room Telegram's messages need.
     */
    static final int SHOWN = 8;

    /** Marks remembered as told. Past it, the oldest is forgotten. */
    static final int REMEMBERED = 500;

    static Executor work = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "HushTelegram ReadNotices");
        thread.setDaemon(true);
        return thread;
    });

    static Function<Context, SharedPreferences> store = context -> context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

    /** Who a chat is with, as far as a notification needs it. */
    static final class Chat {
        /** The person's or the group's name, empty when Telegram has none. */
        final String name;
        /** You, a bot or a channel, which get no notification. */
        final boolean left;

        Chat(@Nullable String name, boolean left) {
            this.name = name == null ? "" : name.trim();
            this.left = left;
        }
    }

    /** Telegram's side of it. */
    interface Telegram {
        int account(Object controller);

        /** The chat an update says your messages were read in, or 0 for any other update. */
        long dialog(Object update);

        /** The newest message of yours read there. */
        int readTo(Object update);

        /** The newest one Telegram already had as read there, or -1 when it doesn't know. */
        int known(Object controller, long dialog);

        /** The user ID [account] signed in as. */
        long self(int account);

        /** The chat [account] has on screen, or 0. */
        long open(int account);

        /** Whether Telegram's passcode is up, which keeps names out of its own notifications. */
        boolean locked();

        /** Whether Telegram notifies for [account] at all: it can be told to leave out every account but the open one. */
        boolean notifies(int account);

        /** The chat, or null when neither memory nor, with [stored], Telegram's database has it. */
        @Nullable Chat chat(int account, long dialog, boolean stored);
    }

    static Telegram telegram = new Host();

    // ---- The hook ---------------------------------------------------------------------------

    /** Called first thing in MessagesController.processUpdateArray with the updates about to be applied. */
    public static void updates(Object controller, Object updates) {
        if (controller == null || !(updates instanceof List)) return;
        try {
            if (!on()) return;
            Map<Long, Integer> marks = marks(controller, (List<?>) updates);
            if (marks.isEmpty()) return;
            int account = telegram.account(controller);
            if (account >= 0) work.execute(() -> tell(account, marks));
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "read notice updates", failure);
        }
    }

    /**
     * The newest read mark each chat gets from [updates], leaving out marks Telegram already has.
     * This runs before Telegram stores them, so what it has is still the mark from before.
     */
    static Map<Long, Integer> marks(Object controller, List<?> updates) {
        Map<Long, Integer> marks = Collections.emptyMap();
        for (int i = 0; i < updates.size(); i++) {
            Object update = updates.get(i);
            long dialog = update == null ? 0 : telegram.dialog(update);
            if (dialog == 0) continue;
            int max = telegram.readTo(update);
            if (max <= 0 || max <= telegram.known(controller, dialog)) continue;
            if (marks.isEmpty()) marks = new LinkedHashMap<>();
            Integer had = marks.get(dialog);
            if (had == null || had < max) marks.put(dialog, max);
        }
        return marks;
    }

    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.READ_NOTICES.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "read notice switch", failure);
            return false;
        }
    }

    // ---- What gets a notification -----------------------------------------------------------

    private static void tell(int account, Map<Long, Integer> marks) {
        for (Map.Entry<Long, Integer> mark : marks.entrySet()) {
            try {
                one(account, mark.getKey(), mark.getValue());
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "read notice", failure);
            }
        }
    }

    private static void one(int account, long dialog, int max) {
        Context context = Utils.getContext();
        if (context == null || !on() || !telegram.notifies(account)) return;
        long self = telegram.self(account);
        if (self == 0) return;
        Set<Long> hidden = Settings.HIDDEN_CHATS.get() ? HiddenChats.hidden(self) : Collections.emptySet();
        boolean pickedOnly = Settings.READ_NOTICES_PICKED.get();
        if (!wanted(dialog, self, telegram.open(account), Settings.READ_NOTICES_GROUPS.get(), hidden,
                pickedOnly ? picked(self) : null)) return;
        Chat chat = telegram.chat(account, dialog, true);
        if (chat == null || chat.left || !first(self, dialog, max)) return;
        show(context, account, dialog, text(dialog, chat.name, telegram.locked()));
        HookStatus.counted(FAMILY, "read notice shown");
    }

    /**
     * Whether a new read mark in [dialog] gets a notification, before looking at who the chat is
     * with. A group's ID is negative.
     *
     * @param open the chat on screen, or 0
     * @param picked the chats picked in their own menus, or null when every chat counts
     */
    static boolean wanted(long dialog, long self, long open, boolean groups, Set<Long> hidden, @Nullable Set<Long> picked) {
        if (dialog == 0 || dialog == self || dialog == open || hidden.contains(dialog)) return false;
        if (dialog < 0 && !groups) return false;
        return picked == null || picked.contains(dialog);
    }

    private static final Map<String, Integer> TOLD = new LinkedHashMap<String, Integer>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
            return size() > REMEMBERED;
        }
    };

    /** Remembers the mark, and says whether it's past every one already told. The server repeats an update now and then. */
    static synchronized boolean first(long self, long dialog, int max) {
        String key = self + ":" + dialog;
        Integer had = TOLD.get(key);
        if (had != null && had >= max) return false;
        TOLD.put(key, max);
        return true;
    }

    /** What the notification says. Telegram's passcode keeps the name out, the way it does in Telegram's own. */
    static String text(long dialog, String name, boolean locked) {
        if (locked || name.isEmpty()) return L10n.t("Your message was read");
        return dialog < 0 ? L10n.f("Someone in %1$s read your message", name) : L10n.f("%1$s read your message", name);
    }

    // ---- The notification -------------------------------------------------------------------

    /** One notification per chat, so a later read in the same chat takes the place of the one before. */
    private static void show(Context context, int account, long dialog, String text) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return;
        if (manager.getNotificationChannel(CHANNEL) == null) {
            NotificationChannel created = new NotificationChannel(CHANNEL, L10n.t("Read messages"), NotificationManager.IMPORTANCE_LOW);
            created.setShowBadge(false);
            manager.createNotificationChannel(created);
        }
        String tag = tag(account, dialog);
        makeRoom(manager, tag);
        int icon = context.getResources().getIdentifier("notification", "drawable", context.getPackageName());
        Notification.Builder builder = new Notification.Builder(context, CHANNEL)
                .setSmallIcon(icon != 0 ? icon : android.R.drawable.stat_notify_chat)
                .setContentTitle(text)
                .setAutoCancel(true)
                .setLocalOnly(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(true)
                .setWhen(System.currentTimeMillis())
                .setCategory(Notification.CATEGORY_STATUS)
                .setContentIntent(PendingIntent.getActivity(context, 0, open(context, account, dialog),
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        synchronized (HELD) {
            if (DecoyAccounts.hidesSlot(account)) HELD.put(tag, builder.build());
            else manager.notify(tag, NOTIFICATION_ID, builder.build());
        }
    }

    /** Notices for accounts the duress passcode hides (#136), by tag, until those accounts show again. */
    private static final Map<String, Notification> HELD = new LinkedHashMap<>();

    /** Takes [account]'s notices down and holds them. */
    static void takeDown(int account) {
        NotificationManager manager = Utils.getContext().getSystemService(NotificationManager.class);
        if (manager == null) return;
        synchronized (HELD) {
            for (StatusBarNotification shown : manager.getActiveNotifications()) {
                String tag = shown.getTag();
                if (tag == null || shown.getId() != NOTIFICATION_ID || !tag.startsWith(tag(account))) continue;
                HELD.put(tag, shown.getNotification());
                manager.cancel(tag, NOTIFICATION_ID);
            }
        }
    }

    /** Shows the notices held for [account]. */
    static void putBack(int account) {
        NotificationManager manager = Utils.getContext().getSystemService(NotificationManager.class);
        if (manager == null) return;
        synchronized (HELD) {
            for (Iterator<Map.Entry<String, Notification>> held = HELD.entrySet().iterator(); held.hasNext(); ) {
                Map.Entry<String, Notification> notice = held.next();
                if (!notice.getKey().startsWith(tag(account))) continue;
                manager.notify(notice.getKey(), NOTIFICATION_ID, notice.getValue());
                held.remove();
            }
        }
    }

    private static String tag(int account) {
        return "read:" + account + ":";
    }

    static String tag(int account, long dialog) {
        return tag(account) + dialog;
    }

    /** Telegram's own request for a chat, the one its notifications make. */
    static Intent open(Context context, int account, long dialog) {
        // The action tells one chat's request from another's, which Android would otherwise merge.
        Intent intent = new Intent(OPEN_CHAT + ".read." + account + "." + dialog)
                .setClassName(context, CallSavedNotice.LAUNCH_ACTIVITY)
                .putExtra("currentAccount", account);
        return dialog > 0 ? intent.putExtra("userId", dialog) : intent.putExtra("chatId", -dialog);
    }

    /** Takes the oldest of these down until one more fits, unless [tag] already has its place. */
    private static void makeRoom(NotificationManager manager, String tag) {
        List<StatusBarNotification> up = new ArrayList<>();
        for (StatusBarNotification each : manager.getActiveNotifications()) {
            if (each.getId() != NOTIFICATION_ID || each.getTag() == null) continue;
            if (each.getTag().equals(tag)) return;
            up.add(each);
        }
        up.sort(Comparator.comparingLong(each -> each.getNotification().when));
        for (int i = 0; i <= up.size() - SHOWN; i++) manager.cancel(up.get(i).getTag(), NOTIFICATION_ID);
    }

    // ---- The picked chats -------------------------------------------------------------------

    /** The chats [user] picked, empty for none and when they can't be read. */
    static Set<Long> picked(long user) {
        Context context = Utils.getContext();
        if (user == 0 || context == null) return Collections.emptySet();
        try {
            Set<String> saved = store.apply(context).getStringSet(String.valueOf(user), null);
            Set<Long> ids = new LinkedHashSet<>();
            for (String id : saved == null ? Collections.<String>emptySet() : saved) {
                try {
                    ids.add(Long.parseLong(id));
                } catch (NumberFormatException skipped) {
                    // Not one this wrote.
                }
            }
            return ids;
        } catch (RuntimeException unreadable) {
            HookStatus.threw(FAMILY, "picked chats", unreadable);
            return Collections.emptySet();
        }
    }

    /**
     * Saves [ids] as [user]'s picks, none for an empty set. It's written before this returns, so
     * call it off the main thread.
     *
     * @return whether it was written
     */
    static boolean pick(long user, Set<Long> ids) {
        Context context = Utils.getContext();
        if (user == 0 || context == null) return false;
        SharedPreferences.Editor edit = store.apply(context).edit();
        if (ids.isEmpty()) {
            edit.remove(String.valueOf(user));
        } else {
            Set<String> saved = new LinkedHashSet<>();
            for (long id : ids) saved.add(String.valueOf(id));
            edit.putStringSet(String.valueOf(user), saved);
        }
        return edit.commit();
    }

    static synchronized void resetForTests() {
        TOLD.clear();
        synchronized (HELD) {
            HELD.clear();
        }
        telegram = new Host();
    }

    // ---- Telegram ---------------------------------------------------------------------------

    private static final class Host implements Telegram {
        @Override public int account(Object controller) { return Accounts.indexOf(controller); }
        @Override public long dialog(Object update) { return readDialog(update); }
        @Override public int readTo(Object update) { return readMark(update); }
        @Override public int known(Object controller, long dialog) { return knownMark(controller, dialog); }
        @Override public long self(int account) { return ownId(account); }
        @Override public long open(int account) { return openDialog(account); }
        @Override public boolean locked() { return passcodeUp(); }
        @Override public boolean notifies(int account) { return everyAccount() || Accounts.selected() == account; }

        @Override public Chat chat(int account, long dialog, boolean stored) {
            if (dialog > 0) {
                Object user = loadedUser(account, dialog);
                if (user == null && stored) user = storedUser(account, dialog);
                if (user == null) return null;
                String first = firstName(user);
                String last = lastName(user);
                return new Chat((first == null ? "" : first) + " " + (last == null ? "" : last), isSelf(user) || isBot(user));
            }
            Object group = loadedGroup(account, -dialog);
            if (group == null && stored) group = storedGroup(account, -dialog);
            return group == null ? null : new Chat(title(group), isBroadcast(group));
        }
    }

    // Stubs. The patch writes their bodies.

    /** The chat a read update for your own messages names: a user's ID, or a group's with a minus. 0 for any other update. */
    public static long readDialog(Object update) { return 0; }

    /** The update's newest read message, or 0 for any other update. */
    public static int readMark(Object update) { return 0; }

    /** The controller's own mark for the chat, or -1 when it has none. */
    public static int knownMark(Object controller, long dialog) { return -1; }

    public static long ownId(int account) { return 0; }

    /** The chat the account's notifications skip because it's on screen. */
    public static long openDialog(int account) { return 0; }

    public static boolean passcodeUp() { return false; }

    /** Telegram's Notifications and Sounds > All Accounts. */
    public static boolean everyAccount() { return true; }

    public static Object loadedUser(int account, long id) { return null; }

    /** The user in Telegram's database. It waits for the storage queue, so never on the main thread. */
    public static Object storedUser(int account, long id) { return null; }

    public static Object loadedGroup(int account, long id) { return null; }

    /** The group in Telegram's database, with the same wait. */
    public static Object storedGroup(int account, long id) { return null; }

    public static String firstName(Object user) { return null; }

    public static String lastName(Object user) { return null; }

    public static boolean isSelf(Object user) { return false; }

    public static boolean isBot(Object user) { return false; }

    public static String title(Object group) { return null; }

    /** A channel whose members only read, and not a group. */
    public static boolean isBroadcast(Object group) { return false; }
}
