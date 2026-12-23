/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.WeakHashMap;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * A bot with topics opens on the full list of them, the way a group with topics does (#134). A tap on
 * the bot in the chat list opens Telegram's own topic list in the chat's place, with its unread
 * counts, times and previews. View as Messages in the list's menu opens the bot as a chat and keeps
 * it that way, and View as topics in the chat's menu at the top brings the list back. A bot with no
 * topics yet opens as a chat, so its Start button is in reach. The menu item rides on My messages'
 * hooks, and the switch is its own. Off by default.
 */
public final class BotTopics {
    private BotTopics() {
    }

    /** The item's number, which Telegram's own menu may never use, after the other menu items'. It fits the byte Telegram 13.4 keeps it in. */
    static final int ITEM = -86;

    private static final String USER_ID = "user_id";
    private static final String CHAT_ID = "chat_id";

    /** What a tap on a chat in the list opens it with. Anything more is a message, a search or a share. */
    private static final Set<String> PLAIN = new HashSet<>(Arrays.asList(USER_ID, "dialog_folder_id", "dialog_filter_id"));

    /** How often, and how long apart in ms, an empty list tries to hand over to the chat while its own opening still runs. */
    static final int LEAVE_TRIES = 8, LEAVE_WAIT = 250;

    /** The chats that already have the item, so a later update doesn't add a second one. */
    private static final Set<Object> ADDED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    /** The topic lists opened in a chat's place, which give way to it when the bot turns out to have no topics. */
    private static final Set<Object> OPENED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    static boolean active() {
        HookStatus.invoked(FamilyNames.MY_MESSAGES);
        try {
            return Utils.settingsReady() && Settings.BOT_TOPICS.get() && PatchFamily.Capability.BOT_TOPICS.installed();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MY_MESSAGES, "bot topics switch", failure);
            return false;
        }
    }

    /**
     * Asked when the chat list is about to open a screen.
     *
     * @return the bot's topic list when the screen is a plain chat with a bot that has topics, else the screen itself
     */
    public static Object opens(Object chats, Object screen) {
        try {
            if (screen == null || !active()) return screen;
            long user = plainUser(arguments(screen));
            if (user <= 0) return screen;
            int account = account(screen);
            if (!bot(account, user) || asChat(user) || empty(account, user)) return screen;
            Object list = list(user);
            if (list == null) return screen;
            OPENED.add(list);
            HookStatus.counted(FamilyNames.MY_MESSAGES, "bot topics opened");
            return list;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MY_MESSAGES, "bot topics opening", failure);
            return screen;
        }
    }

    /** The user a chat was opened with and nothing else, or 0. */
    static long plainUser(@Nullable Bundle arguments) {
        if (arguments == null) return 0;
        for (String key : arguments.keySet()) if (!PLAIN.contains(key)) return 0;
        return arguments.getLong(USER_ID, 0);
    }

    /**
     * In place of Telegram's own write of the topic list's dialog into what it opens next, a topic or
     * the profile. It writes the ID as a group's, and the list keeps a bot's as a negative one.
     */
    public static void peer(Bundle bundle, String key, long id) {
        if (id < 0 && CHAT_ID.equals(key)) bundle.putLong(USER_ID, -id);
        else bundle.putLong(key, id);
    }

    /** Asked at the end of every update of a topic list's title bar and menu. */
    public static void listShown(Object list) {
        try {
            if (list == null || !active()) return;
            long user = -listDialog(list);
            if (user <= 0) return;
            int account = account(list);
            if (!bot(account, user)) return;
            String name = name(account, user);
            dress(list, name == null ? "" : name);
            if (OPENED.contains(list) && empty(account, user) && OPENED.remove(list)) leave(list, user, LEAVE_TRIES);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MY_MESSAGES, "bot topics title", failure);
        }
    }

    /** Opens the chat in an empty list's place, once the list is the screen on top and no longer sliding in. */
    private static void leave(Object list, long user, int tries) {
        if (tries <= 0) return;
        Utils.runOnMainThreadDelayed(() -> {
            try {
                if (last(list) && openChat(list, user)) {
                    HookStatus.counted(FamilyNames.MY_MESSAGES, "bot without topics opened as a chat");
                } else {
                    leave(list, user, tries - 1);
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MY_MESSAGES, "bot topics empty", failure);
            }
        }, LEAVE_WAIT);
    }

    /**
     * Asked first when an item of a topic list's menu is chosen.
     *
     * @return true when it was View as Messages in a bot's list, which Telegram would ask its server about as a group's
     */
    public static boolean listClick(Object delegate, int id) {
        boolean ours = false;
        try {
            if (id != messagesItem() || !active()) return false;
            Object list = listOf(delegate);
            long user = list == null ? 0 : -listDialog(list);
            if (user <= 0 || !bot(account(list), user)) return false;
            ours = true;
            keepAsChat(user, true);
            if (openChat(list, user)) {
                HookStatus.counted(FamilyNames.MY_MESSAGES, "bot topics viewed as messages");
            } else {
                Utils.showToastShort(L10n.t("Couldn't switch the view. Try again."));
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MY_MESSAGES, "bot topics choice", failure);
            if (ours) Utils.showToastShort(L10n.t("Couldn't switch the view. Try again."));
        }
        return ours;
    }

    /** Asked from My messages' hook whenever the chat updates its own Translate item. */
    static void headerMenu(Object chat) {
        try {
            if (chat == null || ADDED.contains(chat) || !active() || !MyMessages.hasHeader(chat)) return;
            long user = MyMessages.dialog(chat);
            if (user <= 0 || !bot(account(chat), user)) return;
            MyMessages.addHeaderItem(chat, ITEM, icon(), L10n.t("View as topics"));
            ADDED.add(chat);
            HookStatus.counted(FamilyNames.MY_MESSAGES, "view as topics item added");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MY_MESSAGES, "view as topics item", failure);
        }
    }

    /**
     * Asked from My messages' hook when an item of the chat's menu at the top is chosen.
     *
     * @return true when the choice was ours, so Telegram's own handling is skipped
     */
    static boolean headerClick(Object delegate, int id) {
        if (id != ITEM) return false;
        try {
            // An item left in an open menu after the switch went off is still ours, and does nothing.
            if (!active()) return true;
            Object chat = MyMessages.chatOf(delegate);
            long user = MyMessages.dialog(chat);
            if (empty(account(chat), user)) {
                Utils.showToastShort(L10n.t("This bot has no topics yet."));
                return true;
            }
            keepAsChat(user, false);
            openList(chat);
            HookStatus.counted(FamilyNames.MY_MESSAGES, "bot chat viewed as topics");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MY_MESSAGES, "view as topics choice", failure);
            Utils.showToastShort(L10n.t("Couldn't switch the view. Try again."));
        }
        return true;
    }

    /** Whether View as Messages was the last choice for this bot. */
    static boolean asChat(long user) {
        return IgnoredUsers.parse(Settings.BOT_TOPICS_AS_CHAT.get()).contains(user);
    }

    /** Remembers the view picked for this bot, the last {@link IgnoredUsers#LIMIT} bots kept as chats. */
    static synchronized void keepAsChat(long user, boolean chat) {
        LinkedHashSet<Long> bots = new LinkedHashSet<>(IgnoredUsers.parse(Settings.BOT_TOPICS_AS_CHAT.savedValue()));
        boolean known = bots.remove(user);
        if (chat) bots.add(user);
        else if (!known) return;
        while (bots.size() > IgnoredUsers.LIMIT) bots.remove(bots.iterator().next());
        Settings.BOT_TOPICS_AS_CHAT.save(IgnoredUsers.join(bots));
    }

    /** Telegram's topics icon, or none where it has none. */
    static int icon() {
        Context context = Utils.getContext();
        return context == null ? 0 : context.getResources().getIdentifier("msg_topics", "drawable", context.getPackageName());
    }

    static void resetForTests() {
        ADDED.clear();
        OPENED.clear();
    }

    // Stubs. The patch writes their bodies.

    /** What a chat screen was opened with, or null for another screen or a chat already on one topic. */
    @Nullable
    public static Bundle arguments(Object screen) { return null; }

    /** The account a screen is in. */
    public static int account(Object screen) { return 0; }

    /** Whether the user is a bot whose chat has topics, as Telegram's server says. */
    public static boolean bot(int account, long user) { return false; }

    @Nullable
    public static String name(int account, long user) { return null; }

    /** Whether Telegram has the bot's whole topic list and it's empty. */
    public static boolean empty(int account, long user) { return false; }

    /** A new topic list for the bot. */
    @Nullable
    public static Object list(long user) { return null; }

    /** The dialog a topic list shows: the bot's negative ID, a group's own, or 0 when it's open to pick a topic. */
    public static long listDialog(Object list) { return 0L; }

    /** Puts the bot's name in the list's title bar and takes out the line under it and Add members. */
    public static void dress(Object list, String name) {}

    /** The topic list behind its menu. */
    @Nullable
    public static Object listOf(Object delegate) { return null; }

    /** The number of the list's View as Messages item. */
    public static int messagesItem() { return Integer.MIN_VALUE; }

    /**
     * Opens the bot's chat over the list, which goes once the chat is in place.
     *
     * @return false when Telegram didn't open it, as while another screen slides in
     */
    public static boolean openChat(Object list, long user) { return false; }

    /** Whether the screen is the one on top. */
    public static boolean last(Object screen) { return false; }

    /** Puts the bot's topic list in its chat's place. */
    public static void openList(Object chat) {}
}
