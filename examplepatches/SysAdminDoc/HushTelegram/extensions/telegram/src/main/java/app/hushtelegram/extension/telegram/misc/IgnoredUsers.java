/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.IntSupplier;
import java.util.function.LongPredicate;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.ToastText;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;
import app.hushtelegram.extension.telegram.settings.SettingsLock;

/**
 * A local ignore list for groups (#127). A person's profile menu gets Ignore in groups, and with the
 * switch on, groups and supergroups leave out what the people on the list write there: their
 * messages and media, the quote of one in someone else's reply, their joins and other service
 * messages, and their notifications. It rides Hide blocked users in groups' hooks
 * ({@link BlockedSenders}), so it works the same way: nothing is deleted, blocked, reported or sent,
 * and private chats and channel posts stay as they are. The same hooks keep their reactions'
 * pictures off reaction chips and out of the list of who reacted, their typing out of a group's
 * header and the chat list, and their message out of the group's preview in the chat list.
 *
 * <p>Telegram's user IDs are the same on every account, so one list serves them all. It's saved as
 * the IDs in the order they were added, comma separated, at most {@link #LIMIT} of them.
 *
 * <p>A long press on a person's picture next to their message in a group adds Ignore in this group
 * and Ignore in all groups. Ignoring someone in one group keeps them in a second list of
 * group:person pairs, at most {@link #LIMIT} of them, and the group's menu at the top gets
 * Ignored in this group, which lists them so a tap can take them off again.
 *
 * <p>The same press offers Hide their voice messages here (#177): a third list of group:person
 * pairs whose voice messages and round videos that group leaves out the way it leaves out an
 * ignored person's messages, while the rest of what they write stays. Both lists show them, marked
 * as voice messages only.
 */
public final class IgnoredUsers {
    private IgnoredUsers() {}

    /** How many people the list keeps; the earliest added goes past it. The one-group list keeps as many pairs. */
    public static final int LIMIT = 200;

    /** The group menu item's number, which Telegram's own menu may never use. It fits the byte Telegram 13.4 keeps it in. */
    static final int ITEM = -73;

    /** How long after a long press on a picture its menu counts as that press's. */
    static final long PRESS_WINDOW_MS = 1000L;

    static final String FAMILY = FamilyNames.HIDE_BLOCKED_IN_GROUPS;

    /** Which account's profile is showing. */
    static IntSupplier account = Accounts::selected;
    /** Whether an ID is one of this phone's own accounts, which can't be ignored. */
    static LongPredicate mine = id -> Accounts.ofUser(id) >= 0;
    static LongSupplier clock = SystemClock::uptimeMillis;

    /** Telegram's stored copy of a user on an account, or null when it has none. */
    interface Users {
        @Nullable
        Object find(int account, long id) throws ReflectiveOperationException;
    }

    /** The same lookup Special contacts uses, by Telegram's class and method names on this build. */
    static Users users = (shown, id) -> SpecialContacts.users.find(shown, id);

    /** A group's title on an account, or null when Telegram doesn't have it. */
    interface Titles {
        @Nullable
        String find(int account, long group) throws ReflectiveOperationException;
    }

    static Titles titles = IgnoredUsers::cachedTitle;

    private static volatile Parsed parsed = new Parsed("", Collections.emptySet());
    private static volatile Pairs pairs = new Pairs("", Collections.emptyList());
    private static volatile Pairs voicePairs = new Pairs("", Collections.emptyList());

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.IGNORE_LIST.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "ignore list switch", failure);
            return false;
        }
    }

    /** Whether [user] is on the list, read only while the switch is on. */
    static boolean ignored(long user) {
        return user > 0 && on() && ids().contains(user);
    }

    /** Whether [user] is left out of [chat]: on the list, or ignored in that group alone. The switch isn't read. */
    static boolean listed(long chat, long user) {
        return user > 0 && (ids().contains(user) || inGroup(chat, user));
    }

    /** Whether [user] is ignored in the group [chat] alone. */
    static boolean inGroup(long chat, long user) {
        if (chat >= 0 || user <= 0) return false;
        Set<Long> people = groups().byGroup.get(chat);
        return people != null && people.contains(user);
    }

    /** Whether [user]'s voice messages and round videos are hidden in the group [chat]. The switch isn't read. */
    static boolean voiceHidden(long chat, long user) {
        if (chat >= 0 || user <= 0) return false;
        Set<Long> people = voices().byGroup.get(chat);
        return people != null && people.contains(user);
    }

    /** The list's IDs in the order they were added. */
    static Set<Long> ids() {
        String saved = Settings.IGNORED_USERS.savedValue();
        String text = saved == null ? "" : saved;
        Parsed cached = parsed;
        if (!cached.source.equals(text)) {
            cached = new Parsed(text, parse(text));
            parsed = cached;
        }
        return cached.ids;
    }

    /** The one-group list, read from its setting. */
    static Pairs groups() {
        String saved = Settings.IGNORED_IN_GROUPS.savedValue();
        String text = saved == null ? "" : saved;
        Pairs cached = pairs;
        if (!cached.source.equals(text)) {
            cached = new Pairs(text, parsePairs(text));
            pairs = cached;
        }
        return cached;
    }

    /** The people whose voice messages are hidden in one group, read from their setting. */
    static Pairs voices() {
        String saved = Settings.HIDDEN_VOICES.savedValue();
        String text = saved == null ? "" : saved;
        Pairs cached = voicePairs;
        if (!cached.source.equals(text)) {
            cached = new Pairs(text, parsePairs(text));
            voicePairs = cached;
        }
        return cached;
    }

    /** The IDs in [text], positive ones only, each once, the last {@link #LIMIT}. */
    static Set<Long> parse(@Nullable String text) {
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        if (text == null || text.isEmpty()) return Collections.unmodifiableSet(ids);
        for (String part : text.split(",")) {
            try {
                long id = Long.parseLong(part.trim());
                if (id > 0) {
                    ids.remove(id);
                    ids.add(id);
                }
            } catch (NumberFormatException skipped) {
                // A hand-edited or damaged entry is left out, the rest still count.
            }
        }
        while (ids.size() > LIMIT) ids.remove(ids.iterator().next());
        return Collections.unmodifiableSet(ids);
    }

    /**
     * The group:person pairs in [text] as "group:person" keys, a negative group and a positive
     * person only, each once, the last {@link #LIMIT}.
     */
    static List<String> parsePairs(@Nullable String text) {
        LinkedHashSet<String> kept = new LinkedHashSet<>();
        if (text == null || text.isEmpty()) return Collections.emptyList();
        for (String part : text.split(",")) {
            long[] pair = pair(part.trim());
            if (pair == null) continue;
            String key = pair[0] + ":" + pair[1];
            kept.remove(key);
            kept.add(key);
        }
        while (kept.size() > LIMIT) kept.remove(kept.iterator().next());
        return Collections.unmodifiableList(new ArrayList<>(kept));
    }

    /** The group and person in "group:person", or null when it isn't a negative group and a positive person. */
    @Nullable
    static long[] pair(String key) {
        int colon = key.indexOf(':');
        if (colon <= 0) return null;
        try {
            long group = Long.parseLong(key.substring(0, colon));
            long user = Long.parseLong(key.substring(colon + 1));
            return group < 0 && user > 0 ? new long[]{group, user} : null;
        } catch (NumberFormatException damaged) {
            return null;
        }
    }

    /**
     * Whether [text] is a list this class would save: positive IDs in digits, each once, comma
     * separated, at most {@link #LIMIT} of them, or nothing. A settings file is held to it.
     */
    public static boolean allowed(@Nullable String text) {
        if (text == null) return false;
        if (text.isEmpty()) return true;
        String[] parts = text.split(",", -1);
        if (parts.length > LIMIT) return false;
        Set<Long> seen = new HashSet<>();
        for (String part : parts) {
            long id = digits(part);
            if (id <= 0 || !seen.add(id)) return false;
        }
        return true;
    }

    /**
     * Whether [text] is a one-group list this class would save: group:person pairs, the group a
     * minus sign and digits, the person digits, each pair once, comma separated, at most
     * {@link #LIMIT} of them, or nothing. A settings file is held to it.
     */
    public static boolean allowedInGroups(@Nullable String text) {
        if (text == null) return false;
        if (text.isEmpty()) return true;
        String[] parts = text.split(",", -1);
        if (parts.length > LIMIT) return false;
        Set<String> seen = new HashSet<>();
        for (String part : parts) {
            int colon = part.indexOf(':');
            if (colon < 2 || part.charAt(0) != '-') return false;
            long group = digits(part.substring(1, colon));
            long user = digits(part.substring(colon + 1));
            if (group <= 0 || user <= 0 || !seen.add(group + ":" + user)) return false;
        }
        return true;
    }

    /** The number [part] spells in plain digits, or -1 when it isn't one that fits a long. */
    private static long digits(String part) {
        if (part.isEmpty() || part.length() > 19) return -1;
        for (int i = 0; i < part.length(); i++) {
            if (part.charAt(i) < '0' || part.charAt(i) > '9') return -1;
        }
        try {
            return Long.parseLong(part);
        } catch (NumberFormatException tooBig) {
            return -1;
        }
    }

    /** How many people [text] lists. */
    public static int count(@Nullable String text) {
        return parse(text).size();
    }

    /** How many people the one-group list [text] holds, someone ignored in two groups counted once. */
    public static int countInGroups(@Nullable String text) {
        return new Pairs("", parsePairs(text)).people.size();
    }

    static String join(Set<Long> ids) {
        StringBuilder text = new StringBuilder();
        for (long id : ids) text.append(text.length() == 0 ? "" : ",").append(id);
        return text.toString();
    }

    /** Puts [user] on the list, or takes them off. Answers whether the list was saved. */
    static synchronized boolean set(long user, boolean ignore) {
        if (user <= 0) return false;
        LinkedHashSet<Long> next = new LinkedHashSet<>(ids());
        next.remove(user);
        if (ignore) next.add(user);
        while (next.size() > LIMIT) next.remove(next.iterator().next());
        return saved(Settings.IGNORED_USERS.save(join(next)), ignore);
    }

    /** Ignores [user] in the group [chat] alone, or stops. Answers whether the list was saved. */
    static synchronized boolean setIn(long chat, long user, boolean ignore) {
        if (chat >= 0 || user <= 0) return false;
        return saved(Settings.IGNORED_IN_GROUPS.save(withPair(groups().keys, chat, user, ignore)), ignore);
    }

    /** Hides [user]'s voice messages in the group [chat], or shows them again. Answers whether the list was saved. */
    static synchronized boolean setVoice(long chat, long user, boolean hide) {
        if (chat >= 0 || user <= 0) return false;
        return saved(Settings.HIDDEN_VOICES.save(withPair(voices().keys, chat, user, hide)), hide);
    }

    /** Passes on whether a list was saved, and has what it now leaves out leave the open chats too. */
    private static boolean saved(boolean saved, boolean added) {
        if (saved && added) ListedMessages.recheck();
        return saved;
    }

    /** [keys] with chat:user moved to the end, or taken out, the earliest going past {@link #LIMIT}, as saved. */
    private static String withPair(List<String> keys, long chat, long user, boolean add) {
        LinkedHashSet<String> next = new LinkedHashSet<>(keys);
        String key = chat + ":" + user;
        next.remove(key);
        if (add) next.add(key);
        while (next.size() > LIMIT) next.remove(next.iterator().next());
        return String.join(",", next);
    }

    /** How many people are ignored, in all groups or in one, or have their voice messages hidden in one. */
    public static int count() {
        Set<Long> people = new HashSet<>(ids());
        people.addAll(groups().people);
        people.addAll(voices().people);
        return people.size();
    }

    /** The settings row's summary: how many people the list holds. */
    public static String summary() {
        int count = count();
        return count == 0 ? L10n.t("Nobody ignored yet")
                : L10n.quantity(count, "%1$d person ignored", "%1$d people ignored", count);
    }

    /** One person on the list, as the settings list shows them. */
    public static final class Entry {
        /** The group they're ignored in alone, or 0 for all groups. */
        public final long chat;
        public final long id;
        public final String label;
        /** Whether only their voice messages and round videos are hidden, in [chat]. */
        public final boolean voice;

        Entry(long chat, long id, String label) {
            this(chat, id, label, false);
        }

        Entry(long chat, long id, String label, boolean voice) {
            this.chat = chat;
            this.id = id;
            this.label = label;
            this.voice = voice;
        }
    }

    /**
     * Everyone on the list, the most recently added first, each by name when Telegram knows it,
     * then the people ignored in one group, the most recently added first, each with the group,
     * then the people whose voice messages are hidden in one group, marked so.
     */
    public static List<Entry> entries() {
        List<Entry> entries = new ArrayList<>();
        int shown = account.getAsInt();
        for (long id : ids()) entries.add(0, new Entry(0, id, label(shown, id)));
        List<Entry> inGroups = new ArrayList<>();
        for (String key : groups().keys) {
            long[] pair = pair(key);
            if (pair != null) inGroups.add(0, new Entry(pair[0], pair[1], label(shown, pair[1]) + "\n" + where(shown, pair[0])));
        }
        entries.addAll(inGroups);
        List<Entry> voiceOnly = new ArrayList<>();
        for (String key : voices().keys) {
            long[] pair = pair(key);
            if (pair != null) voiceOnly.add(0, new Entry(pair[0], pair[1],
                    label(shown, pair[1]) + "\n" + L10n.t("Voice messages only") + "\n" + where(shown, pair[0]), true));
        }
        entries.addAll(voiceOnly);
        return entries;
    }

    /**
     * The people left out of the group [chat]: the ones ignored there alone, the most recently
     * added first, then the ones whose voice messages alone are hidden there, then the ones
     * ignored in all groups, each marked so.
     */
    static List<Entry> groupEntries(long chat) {
        List<Entry> entries = new ArrayList<>();
        if (chat >= 0) return entries;
        int shown = account.getAsInt();
        for (String key : groups().keys) {
            long[] pair = pair(key);
            if (pair != null && pair[0] == chat) entries.add(0, new Entry(chat, pair[1], label(shown, pair[1])));
        }
        List<Entry> voiceOnly = new ArrayList<>();
        for (String key : voices().keys) {
            long[] pair = pair(key);
            if (pair != null && pair[0] == chat) voiceOnly.add(0, new Entry(chat, pair[1],
                    label(shown, pair[1]) + "\n" + L10n.t("Voice messages only"), true));
        }
        entries.addAll(voiceOnly);
        List<Entry> everywhere = new ArrayList<>();
        for (long id : ids()) everywhere.add(0, new Entry(0, id, label(shown, id) + "\n" + L10n.t("In all groups")));
        entries.addAll(everywhere);
        return entries;
    }

    /** The name Telegram has for them over "User ID 42", or that line alone when it has none. */
    static String label(int shown, long id) {
        String number = L10n.f("User ID %1$s", Long.toString(id));
        String name = null;
        try {
            Object user = shown < 0 ? null : users.find(shown, id);
            if (user != null) name = name(field(user, "first_name"), field(user, "last_name"));
        } catch (ReflectiveOperationException | RuntimeException unknown) {
            // Telegram doesn't have this person on the account showing; the ID still says who.
        }
        return name == null ? number : name + "\n" + number;
    }

    /** "Only in Book club", or "Only in one group" when Telegram doesn't have the group's title. */
    static String where(int shown, long chat) {
        String title = null;
        try {
            title = shown < 0 ? null : titles.find(shown, chat);
        } catch (ReflectiveOperationException | RuntimeException unknown) {
            // Not a group the account showing is in; the line still says it's one group.
        }
        return title == null || title.isEmpty() ? L10n.t("Only in one group") : L10n.f("Only in %1$s", title);
    }

    @Nullable
    private static String cachedTitle(int shown, long chat) throws ReflectiveOperationException {
        Class<?> controller = Class.forName("org.telegram.messenger.MessagesController");
        Object instance = HostNames.method(controller, "getInstance", int.class).invoke(null, shown);
        Object found = instance == null ? null
                : HostNames.method(controller, "getChat", Long.class).invoke(instance, Long.valueOf(-chat));
        Object title = found == null ? null : field(found, "title");
        return title instanceof String ? (String) title : null;
    }

    @Nullable
    private static String name(@Nullable Object first, @Nullable Object last) {
        String joined = ((first instanceof String ? (String) first : "") + " "
                + (last instanceof String ? (String) last : "")).trim();
        return joined.isEmpty() ? null : joined;
    }

    @Nullable
    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        return owner.getClass().getField(name).get(owner);
    }

    /** Takes [user] off the list from the settings list. Answers the toast to show. */
    public static String unignore(long user) {
        return set(user, false) ? L10n.t("No longer ignored") : L10n.t("Couldn't save that. Try again.");
    }

    /** Takes [entry] off the list it's on, all groups, its one group or its group's voice messages. Answers the toast to show. */
    public static String remove(Entry entry) {
        if (entry.voice) {
            return setVoice(entry.chat, entry.id, false) ? L10n.t("Voice messages show again") : L10n.t("Couldn't save that. Try again.");
        }
        if (entry.chat == 0) return unignore(entry.id);
        return setIn(entry.chat, entry.id, false) ? L10n.t("No longer ignored") : L10n.t("Couldn't save that. Try again.");
    }

    // ---- Profile menu -----------------------------------------------------------------------

    /** Called by {@link LocalIds#addToProfile}: Ignore in groups, or Stop ignoring, on a person's profile. */
    static void addToProfile(View menu, long userId, long chatId) {
        if (menu == null || userId <= 0 || chatId != 0 || !on()) return;
        try {
            if (mine.test(userId)) return;
            View row = LocalIds.nativeAddRow(menu, rowLabel(menu.getContext(), userId));
            if (row != null) bindRow(menu, row, userId);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "ignore row", failure);
        }
    }

    static String rowLabel(Context context, long userId) {
        return ids().contains(userId) ? L10n.t(context, "Stop ignoring in groups") : L10n.t(context, "Ignore in groups");
    }

    private static void bindRow(View menu, View row, long userId) {
        row.setOnClickListener(clicked -> {
            if (!on()) return;
            try {
                LocalIds.nativeDismiss(menu);
                Context context = clicked.getContext();
                String said = toggle(context, userId);
                if (said != null) ToastText.show(context, said, Toast.LENGTH_SHORT);
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "ignore toggle", failure);
            }
        });
        // A switch change, Pause or safe mode hides an already built menu before its next draw,
        // and a change from the settings page shows in the label.
        row.getViewTreeObserver().addOnPreDrawListener(() -> {
            refresh(row, userId);
            return true;
        });
        refresh(row, userId);
    }

    private static void refresh(View row, long userId) {
        int visibility = on() ? View.VISIBLE : View.GONE;
        if (row.getVisibility() != visibility) row.setVisibility(visibility);
        TextView text = textOf(row);
        String label = rowLabel(row.getContext(), userId);
        if (text != null && !label.contentEquals(text.getText())) text.setText(label);
        if (!label.contentEquals(String.valueOf(row.getContentDescription()))) row.setContentDescription(label);
    }

    @Nullable
    private static TextView textOf(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            TextView found = textOf(group.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    /** Ignores [userId], or stops; answers the toast to show, or null when the settings are locked and that was said. */
    @Nullable
    static String toggle(Context context, long userId) {
        if (SettingsLock.refuses()) return null;
        boolean ignore = !ids().contains(userId);
        if (!set(userId, ignore)) return L10n.t(context, "Couldn't save that. Try again.");
        HookStatus.counted(FAMILY, ignore ? "person ignored" : "person no longer ignored");
        return ignore ? L10n.t(context, "Ignored in groups") : L10n.t(context, "No longer ignored");
    }

    // ---- A group's menu at the top ----------------------------------------------------------

    /** The chats that already have the item, so a later update doesn't add a second one. */
    private static final Set<Object> ADDED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    /** Asked from My messages' hook whenever the chat updates its own Translate item. */
    static void headerMenu(Object chat) {
        try {
            if (chat == null || ADDED.contains(chat) || !on() || !MyMessages.hasHeader(chat) || !MyMessages.group(chat)) return;
            MyMessages.addHeaderItem(chat, ITEM, icon(), L10n.t("Ignored in this group"));
            ADDED.add(chat);
            HookStatus.counted(FAMILY, "group ignore list item added");
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "group ignore list item", failure);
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
            if (on()) showGroup(MyMessages.chatOf(delegate));
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "group ignore list", failure);
            Utils.showToastShort(L10n.t("Couldn't open that. Try again."));
        }
        return true;
    }

    /** The group's ignored people, a tap taking that one off at once, or a toast when there's nobody. */
    private static void showGroup(@Nullable Object chat) {
        long group = chat == null ? 0 : MyMessages.dialog(chat);
        List<Entry> people = groupEntries(group);
        if (people.isEmpty()) {
            Utils.showToastShort(L10n.t("Nobody is ignored in this group"));
            return;
        }
        Activity activity = SettingsEntry.inFront();
        if (activity == null || activity.isFinishing()) {
            Utils.showToastShort(L10n.t("Couldn't open that. Try again."));
            return;
        }
        String[] rows = new String[people.size()];
        for (int i = 0; i < rows.length; i++) rows[i] = people.get(i).label;
        Utils.dialogBuilder(activity)
                .setTitle(L10n.t("Tap someone to stop ignoring them"))
                .setItems(rows, (shown, which) -> {
                    if (!SettingsLock.refuses()) Utils.showToastShort(remove(people.get(which)));
                })
                .show();
        HookStatus.counted(FAMILY, "group ignore list opened");
    }

    /** Telegram's block icon, or none where it has none. */
    static int icon() {
        return drawable("msg_block");
    }

    /** Telegram's crossed out microphone, or none where it has none. */
    static int voiceIcon() {
        return drawable("msg_voice_muted");
    }

    private static int drawable(String name) {
        Context context = Utils.getContext();
        return context == null ? 0 : context.getResources().getIdentifier(name, "drawable", context.getPackageName());
    }

    // ---- A long press on a person's picture in a group --------------------------------------

    /** The group and person of the last long press on a picture, and when, or 0 when none counts. */
    private static long pressedGroup;
    private static long pressedUser;
    private static long pressedAt;

    /** The picture previews showing a press's person, with that press's group and person. */
    private static final Map<Object, long[]> PREVIEWS = Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * Called first thing when a person's picture next to their message is long pressed, with the
     * chat screen's cell delegate, the message's cell and the person. The menu that press opens adds
     * the rows.
     */
    public static void avatarPressed(Object delegate, Object cell, Object user) {
        pressedAt = 0;
        try {
            if (delegate == null || user == null || !on()) return;
            long id = BlockedSenders.userOf(user);
            if (id <= 0 || mine.test(id)) return;
            long group = avatarGroup(delegate);
            if (group >= 0) return;
            pressedGroup = group;
            pressedUser = id;
            pressedAt = Math.max(1L, clock.getAsLong());
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "picture press", failure);
        }
    }

    /** The group and person of a press in the last {@link #PRESS_WINDOW_MS}, for [user] or anyone when 0. */
    @Nullable
    static long[] pressed(long user) {
        long at = pressedAt;
        if (at == 0 || clock.getAsLong() - at > PRESS_WINDOW_MS) return null;
        if (user != 0 && user != pressedUser) return null;
        return new long[]{pressedGroup, pressedUser};
    }

    /**
     * Called first thing when the picture preview fills itself in for a person, as it does right
     * after the press and again once Telegram has their full profile. The preview is reused, so a
     * different person forgets the press.
     */
    public static void avatarPreview(Object layout, Object data) {
        if (layout == null) return;
        try {
            long user = data == null ? 0 : BlockedSenders.userOf(previewObject(data));
            long[] press = user > 0 ? pressed(user) : null;
            if (press != null) {
                PREVIEWS.put(layout, press);
                return;
            }
            long[] bound = PREVIEWS.get(layout);
            if (bound != null && bound[1] != user) PREVIEWS.remove(layout);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "picture preview", failure);
        }
    }

    /** Called when the picture preview has added its own rows, before it shows them. */
    public static void avatarRows(Object layout) {
        if (layout == null) return;
        try {
            long[] bound = PREVIEWS.get(layout);
            if (bound == null || !on() || listed(bound[0], bound[1])) return;
            boolean voices = offersVoices(bound);
            Object here = addPreviewRow(layout, icon(), L10n.t("Ignore in this group"), false);
            Object everywhere = addPreviewRow(layout, icon(), L10n.t("Ignore in all groups"), !voices);
            bindPreviewRow(here, layout, () -> ignore(bound, true));
            bindPreviewRow(everywhere, layout, () -> ignore(bound, false));
            if (voices) {
                bindPreviewRow(addPreviewRow(layout, voiceIcon(), L10n.t("Hide their voice messages here"), true), layout,
                        () -> hideVoices(bound));
            }
            HookStatus.counted(FAMILY, "picture preview rows added");
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "picture preview rows", failure);
        }
    }

    private static void bindPreviewRow(@Nullable Object row, Object layout, Supplier<String> choice) {
        if (!(row instanceof View)) return;
        ((View) row).setOnClickListener(clicked -> {
            try {
                closePreview(layout);
                PREVIEWS.remove(layout);
                say(choice.get());
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "picture preview choice", failure);
            }
        });
    }

    /** Whether a press's person can have their voice messages hidden in its group: the build reads them, and they aren't yet. */
    private static boolean offersVoices(long[] press) {
        return BlockedSenders.voicesKnown() && !voiceHidden(press[0], press[1]);
    }

    /** Called when the picture's own menu, where there's no preview, is about to show. */
    public static void avatarOptions(Object options) {
        long[] press = pressed(0);
        pressedAt = 0;
        if (options == null || press == null) return;
        try {
            if (!on() || listed(press[0], press[1])) return;
            addOption(options, icon(), L10n.t("Ignore in this group"), () -> say(ignore(press, true)));
            addOption(options, icon(), L10n.t("Ignore in all groups"), () -> say(ignore(press, false)));
            if (offersVoices(press)) {
                addOption(options, voiceIcon(), L10n.t("Hide their voice messages here"), () -> say(hideVoices(press)));
            }
            HookStatus.counted(FAMILY, "picture menu rows added");
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "picture menu rows", failure);
        }
    }

    private static void say(@Nullable String said) {
        if (said != null) Utils.showToastShort(said);
    }

    /** Ignores the press's person in its group, or in all groups; answers the toast to show, or null when the lock said no. */
    @Nullable
    static String ignore(long[] press, boolean here) {
        if (SettingsLock.refuses()) return null;
        if (!on()) return L10n.t("Couldn't save that. Try again.");
        boolean saved = here ? setIn(press[0], press[1], true) : set(press[1], true);
        if (!saved) return L10n.t("Couldn't save that. Try again.");
        HookStatus.counted(FAMILY, here ? "person ignored in one group" : "person ignored");
        return here ? L10n.t("Now ignored in this group") : L10n.t("Ignored in groups");
    }

    /** Hides the press's person's voice messages and round videos in its group; answers the toast to show, or null when the lock said no. */
    @Nullable
    static String hideVoices(long[] press) {
        if (SettingsLock.refuses()) return null;
        if (!on() || !setVoice(press[0], press[1], true)) return L10n.t("Couldn't save that. Try again.");
        HookStatus.counted(FAMILY, "voice messages hidden in one group");
        return L10n.t("Voice messages hidden here");
    }

    static void resetForTests() {
        ADDED.clear();
        PREVIEWS.clear();
        pressedAt = 0;
    }

    // Stubs. The patch writes their bodies.

    /** The group a chat screen's cell delegate shows, its dialog ID, or 0 for anything but a group. */
    public static long avatarGroup(Object delegate) { return 0L; }

    /** The person or chat a picture preview's data is about. */
    public static Object previewObject(Object data) { return null; }

    /** Adds a row to the picture preview's menu the way its own rows go in, and answers it. */
    public static Object addPreviewRow(Object layout, int icon, String text, boolean last) { return null; }

    /** Closes the picture preview the way its own rows do. */
    public static void closePreview(Object layout) {}

    /** Adds a row to the picture's own menu. */
    public static void addOption(Object options, int icon, String text, Runnable action) {}

    /** The cached list's form: its source text, its pairs as "group:person", each group's people, and everyone in it. */
    static final class Pairs {
        final String source;
        final List<String> keys;
        final Map<Long, Set<Long>> byGroup = new HashMap<>();
        final Set<Long> people = new HashSet<>();

        Pairs(String source, List<String> keys) {
            this.source = source;
            this.keys = keys;
            for (String key : keys) {
                long[] pair = pair(key);
                if (pair == null) continue;
                Set<Long> group = byGroup.get(pair[0]);
                if (group == null) byGroup.put(pair[0], group = new HashSet<>());
                group.add(pair[1]);
                people.add(pair[1]);
            }
        }
    }

    private static final class Parsed {
        final String source;
        final Set<Long> ids;

        Parsed(String source, Set<Long> ids) {
            this.source = source;
            this.ids = ids;
        }
    }
}
