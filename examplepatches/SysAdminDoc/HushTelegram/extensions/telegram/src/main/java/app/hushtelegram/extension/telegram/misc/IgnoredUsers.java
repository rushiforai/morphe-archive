/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntSupplier;
import java.util.function.LongPredicate;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * A local ignore list for groups (#127). A person's profile menu gets Ignore in groups, and with the
 * switch on, groups and supergroups leave out what the people on the list write there: their
 * messages and media, the quote of one in someone else's reply, their joins and other service
 * messages, and their notifications. It rides Hide blocked users in groups' hooks
 * ({@link BlockedSenders}), so it works the same way: nothing is deleted, blocked, reported or sent,
 * and private chats and channel posts stay as they are.
 *
 * <p>Telegram's user IDs are the same on every account, so one list serves them all. It's saved as
 * the IDs in the order they were added, comma separated, at most {@link #LIMIT} of them.
 */
public final class IgnoredUsers {
    private IgnoredUsers() {}

    /** How many people the list keeps; the earliest added goes past it. */
    public static final int LIMIT = 200;

    static final String FAMILY = FamilyNames.HIDE_BLOCKED_IN_GROUPS;

    /** Which account's profile is showing. */
    static IntSupplier account = Accounts::selected;
    /** Whether an ID is one of this phone's own accounts, which can't be ignored. */
    static LongPredicate mine = id -> Accounts.ofUser(id) >= 0;

    /** Telegram's stored copy of a user on an account, or null when it has none. */
    interface Users {
        @Nullable
        Object find(int account, long id) throws ReflectiveOperationException;
    }

    /** The same lookup Special contacts uses, by Telegram's class and method names on this build. */
    static Users users = (shown, id) -> SpecialContacts.users.find(shown, id);

    private static volatile Parsed parsed = new Parsed("", Collections.emptySet());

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

    /** The list's IDs in the order they were added. */
    static Set<Long> ids() {
        String saved = Settings.IGNORED_USERS.get();
        String text = saved == null ? "" : saved;
        Parsed cached = parsed;
        if (!cached.source.equals(text)) {
            cached = new Parsed(text, parse(text));
            parsed = cached;
        }
        return cached.ids;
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
            if (part.isEmpty() || part.length() > 19) return false;
            for (int i = 0; i < part.length(); i++) {
                if (part.charAt(i) < '0' || part.charAt(i) > '9') return false;
            }
            long id;
            try {
                id = Long.parseLong(part);
            } catch (NumberFormatException tooBig) {
                return false;
            }
            if (id <= 0 || !seen.add(id)) return false;
        }
        return true;
    }

    /** How many people [text] lists. */
    public static int count(@Nullable String text) {
        return parse(text).size();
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
        return Settings.IGNORED_USERS.save(join(next));
    }

    /** How many people are on the list. */
    public static int count() {
        return ids().size();
    }

    /** The settings row's summary: how many people the list holds. */
    public static String summary() {
        int count = count();
        return count == 0 ? L10n.t("Nobody ignored yet")
                : L10n.quantity(count, "%1$d person ignored", "%1$d people ignored", count);
    }

    /** One person on the list, as the settings list shows them. */
    public static final class Entry {
        public final long id;
        public final String label;

        Entry(long id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    /** Everyone on the list, the most recently added first, each by name when Telegram knows it. */
    public static List<Entry> entries() {
        List<Entry> entries = new ArrayList<>();
        int shown = account.getAsInt();
        for (long id : ids()) entries.add(0, new Entry(id, label(shown, id)));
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
                Toast.makeText(context, toggle(context, userId), Toast.LENGTH_SHORT).show();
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

    /** Ignores [userId], or stops; answers the toast to show. */
    static String toggle(Context context, long userId) {
        boolean ignore = !ids().contains(userId);
        if (!set(userId, ignore)) return L10n.t(context, "Couldn't save that. Try again.");
        HookStatus.counted(FAMILY, ignore ? "person ignored" : "person no longer ignored");
        return ignore ? L10n.t(context, "Ignored in groups") : L10n.t(context, "No longer ignored");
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
