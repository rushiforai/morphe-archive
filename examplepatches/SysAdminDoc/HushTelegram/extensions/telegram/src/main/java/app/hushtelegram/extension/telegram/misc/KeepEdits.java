/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.content.SharedPreferences;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/**
 * Keep edit history, a second switch under Keep deleted messages. When someone else edits a message
 * this phone already has, the text it had before is kept, and so is the photo an edit replaced, with
 * videos and files too when they're picked ({@link EditMedia}). A bar under the message opens the
 * history ({@link EditBar}, {@link EditHistory}) and Message details in the message's menu lists it.
 * Telegram's own "edited" mark next to the time stays as it is.
 *
 * <p>The update loop hands each edit over before Telegram stores it. The stored copy is read on the
 * account's storage queue, where Telegram's own write of the edit is queued behind this read, so the
 * read still finds the text from before. Your own messages, disappearing ones, chats that don't allow
 * saving, chats the settings leave out, and edits that change neither text nor media (a reaction, a
 * new caption on an empty one) keep nothing. Only the copies kept here are touched: Telegram's message
 * and its database stay stock. Clear edit history forgets them all, in every account, with the switch
 * on or off, and versions older than the time picked for it go by themselves.
 */
public final class KeepEdits {
    private KeepEdits() {}

    /** Edited messages remembered per account. Past it, the oldest is forgotten. */
    static final int LIMIT = 500;

    /** Earlier versions remembered per message: the first one, and the newest after it. */
    static final int VERSIONS = 10;

    /** What Remove edit history after offers, in hours: never, a day, a week, 30 days. */
    public static final List<Integer> HOURS = Collections.unmodifiableList(Arrays.asList(0, 24, 7 * 24, 30 * 24));

    /** What Replaced media to keep offers: the biggest video or file kept, in megabytes, 0 for photos only. */
    public static final List<Integer> FILES_MB = Collections.unmodifiableList(Arrays.asList(0, 20, 100));

    /** How often versions past their time are looked for, in milliseconds. */
    static final long SWEEP_EVERY = 60 * 60 * 1000L;

    /** The kinds of chats Where to keep edits lists. */
    public enum Kind { PRIVATE, GROUPS, CHANNELS, BOTS }

    /** One earlier version: its text, when it was replaced, in seconds, and the media that edit replaced. */
    public static final class Version {
        public final String text;
        public final int replaced;
        /** Null when the edit left the media alone or there was none. */
        final EditMedia.Kept media;

        Version(String text, int replaced) {
            this(text, replaced, null);
        }

        Version(String text, int replaced, EditMedia.Kept media) {
            this.text = text;
            this.replaced = replaced;
            this.media = media;
        }
    }

    /** The stored copy of a message, with what the decision needs to know about it. */
    static final class Stored {
        final String text;
        final boolean mine;
        final boolean timed;
        final boolean guarded;
        /** Its photo, video or file, or null. */
        final EditMedia.Held held;
        /** Telegram's own copy of the message, for {@link Source#media} and {@link Source#fetch}. */
        final Object message;

        Stored(String text, boolean mine, boolean timed, boolean guarded) {
            this(text, mine, timed, guarded, null, null);
        }

        Stored(String text, boolean mine, boolean timed, boolean guarded, EditMedia.Held held, Object message) {
            this.text = text;
            this.mine = mine;
            this.timed = timed;
            this.guarded = guarded;
            this.held = held;
            this.message = message;
        }
    }

    /** Telegram's side of one account. Reads the local database on its storage queue. */
    interface Source {
        /** The account's own user ID. */
        long self() throws Exception;

        /** Runs [work] on the storage queue, or throws when the queue won't take it. */
        void post(Runnable work) throws Exception;

        /** The stored copy of [id] in [dialogId], or null when the phone has none. */
        Stored stored(long dialogId, int id) throws Exception;

        /** What kind of chat [dialogId] is. */
        Kind kind(long dialogId) throws Exception;

        /** The best file Telegram has of the message's media on this phone, or null when it has none. */
        EditMedia.OnPhone media(Stored stored) throws Exception;

        /** Asks Telegram to download the message's photo. */
        void fetch(Stored stored) throws Exception;

        /** Has the open chat lay these message objects out again. */
        void redraw(long dialogId, ArrayList<Object> messages) throws Exception;
    }

    /** What an edit update's message carries. */
    interface Edits {
        /**
         * The chat, the ID, the new text, the edit time, in seconds, and the new media's number, empty
         * without media. Null for a message to leave alone.
         */
        Object[] of(Object message) throws Exception;
    }

    /** Where the kept texts live between runs. */
    interface Persist {
        String read(String key);

        /** Writes every entry in one commit, a null value removing its key. */
        boolean write(Map<String, String> entries);

        /** Forgets every kept text. @return how many messages had some, or -1 when it didn't reach the disk */
        int clear();

        /** The accounts that keep something, by user ID. */
        Set<Long> owners();

        /** How many bytes the texts take on disk. */
        long bytes();
    }

    private static final Map<Long, LinkedHashSet<String>> ORDER = new ConcurrentHashMap<>();

    static Persist persist = new Prefs();
    static Edits edits = KeepDeletedBridge::editOf;
    static Sources sources = KeepDeletedBridge::of;
    static LongSupplier clock = System::currentTimeMillis;

    private static volatile long nextSweep;

    /** The account behind a message controller. */
    interface Sources {
        Source of(Object controller) throws Exception;
    }

    /**
     * Asked by the update loop as it reads an edit's new message, before Telegram stores it.
     *
     * @param message the edited message, as the server sent it
     * @param controller Telegram's message controller
     */
    public static void edited(Object message, Object controller) {
        if (!on()) return;
        try {
            Object[] edit = edits.of(message);
            if (edit == null) return;
            start(sources.of(controller), (Long) edit[0], (Integer) edit[1], (String) edit[2], (String) edit[4], (Integer) edit[3]);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "edit", failure);
        }
    }

    /** Whether the switch is on and HushTelegram isn't paused. */
    public static boolean on() {
        try {
            HookStatus.invoked(FamilyNames.KEEP_DELETED_MESSAGES);
            return Utils.settingsReady() && Settings.KEEP_EDIT_HISTORY.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "edit history switch", failure);
            return false;
        }
    }

    /** Hands the read of the stored copy to the storage queue, ahead of Telegram's own write. */
    private static void start(Source source, long dialog, int id, String text, String media, int replaced) throws Exception {
        if (dialog == 0 || id <= 0) return;
        source.post(() -> decide(source, dialog, id, text, media, replaced));
    }

    /** Keeps the stored text or media when the edit changed it on someone else's message. */
    private static void decide(Source source, long dialog, int id, String text, String media, int replaced) {
        try {
            long self = source.self();
            if (self <= 0 || dialog == self || !recorded(source, dialog)) return;
            Stored stored = source.stored(dialog, id);
            if (stored == null || stored.mine || stored.timed || stored.guarded) return;
            String before = stored.text == null ? "" : stored.text;
            boolean reworded = !before.isEmpty() && !before.equals(text == null ? "" : text);
            boolean swapped = stored.held != null && !stored.held.key.equals(media) && EditMedia.wanted(stored.held);
            if (!reworded && !swapped) return;
            int when = replaced > 0 ? replaced : (int) (clock.getAsLong() / 1000);
            EditMedia.Kept kept = swapped ? EditMedia.keptFor(self, dialog, id, when, stored.held) : null;
            if (!keep(self, dialog, id, new Version(before, when, kept))) return;
            if (reworded) HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "earlier text kept");
            if (kept != null) EditMedia.keep(source, stored, kept.file, () -> holds(self, dialog, id, kept.file));
            EditBar.kept(source, self, dialog, id);
            sweepWhenDue();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "edit decision", failure);
        }
    }

    /**
     * Whether edits in [dialog] are kept: never in a chat picked to leave out, always in one picked to
     * keep, and otherwise when its kind is ticked.
     */
    private static boolean recorded(Source source, long dialog) throws Exception {
        if (PickedChats.EDITS_LEFT_OUT.contains(dialog)) return false;
        if (PickedChats.EDITS_KEPT.contains(dialog)) return true;
        Set<Kind> out = leftOut(Settings.KEEP_EDIT_KINDS_LEFT_OUT.get());
        return out.isEmpty() || !out.contains(source.kind(dialog));
    }

    /** The kinds of chats a saved Where to keep edits value leaves out. A name this build doesn't know is skipped. */
    public static EnumSet<Kind> leftOut(String value) {
        EnumSet<Kind> kinds = EnumSet.noneOf(Kind.class);
        for (String name : value.split(",")) {
            for (Kind kind : Kind.values()) if (kind.name().equals(name.trim())) kinds.add(kind);
        }
        return kinds;
    }

    /** The value Where to keep edits saves for the kinds it leaves out, in the list's order. */
    public static String leftOutValue(Set<Kind> kinds) {
        List<String> names = new ArrayList<>();
        for (Kind kind : Kind.values()) if (kinds.contains(kind)) names.add(kind.name());
        return String.join(",", names);
    }

    /** Whether a Where to keep edits value is one the list would save. */
    public static boolean allowedLeftOut(String value) {
        return leftOutValue(leftOut(value)).equals(value);
    }

    /** {@link #keep} for a version that is only text. */
    static boolean remember(long owner, long dialog, int id, String before, int replaced) {
        return keep(owner, dialog, id, new Version(before, replaced));
    }

    /**
     * Adds [before] to what [owner] keeps for the message, keeping its first version and the newest
     * after it, and forgets the oldest message past {@link #LIMIT}, in one commit.
     *
     * @return whether something new reached the disk
     */
    static synchronized boolean keep(long owner, long dialog, int id, Version before) {
        String key = key(dialog, id);
        List<Version> versions;
        try {
            versions = new ArrayList<>(versions(owner, key));
        } catch (IllegalArgumentException unreadable) {
            // Text that can't be read never will be: start this message's history again.
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "reading earlier text", unreadable);
            versions = new ArrayList<>();
        }
        Version last = versions.isEmpty() ? null : versions.get(versions.size() - 1);
        if (last != null && last.text.equals(before.text)) {
            // Two edits in one batch both read the message from before the first. When only the second
            // replaced the media, the version they share gets it. Text that's the same after an edit
            // that replaced the media is a version of its own.
            if (last.media == null && before.media == null) return false;
            if (last.media != null && before.media != null && last.media.sameAs(before.media)) return false;
            if (last.media == null) {
                versions.remove(versions.size() - 1);
                before = new Version(before.text, last.replaced, before.media);
            }
        }
        versions.add(before);
        List<Version> gone = new ArrayList<>();
        while (versions.size() > VERSIONS) gone.add(versions.remove(1));
        LinkedHashSet<String> order = new LinkedHashSet<>(order(owner));
        order.remove(key);
        order.add(key);
        Map<String, String> entries = new LinkedHashMap<>();
        for (Iterator<String> oldest = order.iterator(); order.size() > LIMIT && oldest.hasNext(); ) {
            String forgotten = oldest.next();
            gone.addAll(readable(owner, forgotten));
            entries.put(messageKey(owner, forgotten), null);
            oldest.remove();
        }
        entries.put(messageKey(owner, key), encode(versions));
        entries.put(orderKey(owner), String.join(",", order));
        try {
            if (!persist.write(entries)) throw new IllegalStateException("the earlier text didn't reach the disk");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "saving earlier text", failure);
            return false;
        }
        ORDER.put(owner, order);
        EditMedia.delete(gone);
        return true;
    }

    /** Whether the message's history still has the version whose copy is called [file]. */
    private static synchronized boolean holds(long owner, long dialog, long id, String file) {
        for (Version version : readable(owner, key(dialog, id))) {
            if (version.media != null && version.media.file.equals(file)) return true;
        }
        return false;
    }

    /** The versions kept under [key], or none when they can't be read. */
    private static List<Version> readable(long owner, String key) {
        try {
            return versions(owner, key);
        } catch (IllegalArgumentException unreadable) {
            return Collections.emptyList();
        }
    }

    /** Starts a {@link #sweep()} on a worker, at most once an hour. Bubbles and edits both ask. */
    static void sweepWhenDue() {
        try {
            long now = clock.getAsLong();
            if (now < nextSweep || !Utils.settingsReady()) return;
            nextSweep = now + SWEEP_EVERY;
            EditMedia.worker.run(KeepEdits::sweep);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "removing old edit history", failure);
        }
    }

    /**
     * Forgets the versions replaced longer ago than the time picked, in every account, except in the
     * chats picked to keep theirs, and the copies of media no version has any more. Reads and writes
     * the disk, so call it off the main thread.
     *
     * @return how many messages lost a version
     */
    public static synchronized int sweep() {
        int hours = Settings.KEEP_EDIT_HOURS.get();
        int trimmed = 0;
        try {
            Set<String> named = new HashSet<>();
            for (long owner : persist.owners()) {
                LinkedHashSet<String> order = new LinkedHashSet<>(order(owner));
                Map<String, String> entries = new LinkedHashMap<>();
                List<Version> gone = new ArrayList<>();
                for (Iterator<String> messages = order.iterator(); messages.hasNext(); ) {
                    String key = messages.next();
                    List<Version> versions = readable(owner, key);
                    List<Version> staying = new ArrayList<>();
                    for (Version version : versions) (past(key, version, hours) ? gone : staying).add(version);
                    for (Version version : staying) if (version.media != null) named.add(version.media.file);
                    if (staying.size() == versions.size()) continue;
                    trimmed++;
                    entries.put(messageKey(owner, key), staying.isEmpty() ? null : encode(staying));
                    if (staying.isEmpty()) messages.remove();
                }
                if (entries.isEmpty()) continue;
                entries.put(orderKey(owner), String.join(",", order));
                if (!persist.write(entries)) throw new IllegalStateException("the edit history didn't reach the disk");
                ORDER.put(owner, order);
                EditMedia.delete(gone);
            }
            EditMedia.deleteAllBut(named);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "removing old edit history", failure);
        }
        if (trimmed > 0) HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "old edit history removed");
        return trimmed;
    }

    private static boolean past(String key, Version version, int hours) {
        if (hours <= 0 || version.replaced > clock.getAsLong() / 1000 - hours * 3600L) return false;
        return !PickedChats.EDITS_FOREVER.contains(Long.parseLong(key.substring(0, key.indexOf(':'))));
    }

    /** How many messages have a history, in every account. */
    public static int messages() {
        int count = 0;
        for (long owner : persist.owners()) count += order(owner).size();
        return count;
    }

    /** How many bytes the history takes on this phone, texts and copies together. */
    public static long bytes() {
        return persist.bytes() + EditMedia.bytes();
    }

    /** What [owner] keeps for [id] in [dialog], oldest first. Empty with the switch off. */
    public static List<Version> earlier(long owner, long dialog, long id) {
        if (!on()) return Collections.emptyList();
        try {
            String key = key(dialog, id);
            if (!order(owner).contains(key)) return Collections.emptyList();
            return versions(owner, key);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "reading earlier text", failure);
            return Collections.emptyList();
        }
    }

    /**
     * The Clear edit history row: every kept text goes, in every account. Works with the switch off
     * or paused too, since the tap is the request.
     *
     * @return how many messages had earlier text, or -1 when it couldn't be cleared
     */
    public static synchronized int clear() {
        HookStatus.invoked(FamilyNames.KEEP_DELETED_MESSAGES);
        int cleared;
        try {
            cleared = persist.clear();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "clearing edit history", failure);
            cleared = -1;
        }
        if (cleared < 0) return -1;
        ORDER.clear();
        // The texts are gone, so a copy that won't go is swept later, but the tap still says it failed.
        if (!EditMedia.clear()) return -1;
        if (cleared > 0) HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "edit history cleared");
        return cleared;
    }

    /** What the row says right after a clear of [count] messages. */
    public static String clearedMessage(int count) {
        if (count < 0) return L10n.t("Couldn't complete that action. Try again.");
        if (count == 0) return L10n.t("There's no edit history to clear.");
        return L10n.quantity(count, "Cleared the edit history of %1$d message.", "Cleared the edit history of %1$d messages.", count);
    }

    static synchronized void forgetAllForTests() {
        ORDER.clear();
        nextSweep = 0;
    }

    private static LinkedHashSet<String> order(long owner) {
        return ORDER.computeIfAbsent(owner, account -> {
            LinkedHashSet<String> set = new LinkedHashSet<>();
            try {
                String saved = persist.read(orderKey(account));
                if (saved != null && !saved.isEmpty()) {
                    for (String part : saved.split(",")) if (!part.isEmpty()) set.add(part);
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "reading earlier text", failure);
            }
            return set;
        });
    }

    private static List<Version> versions(long owner, String key) {
        String saved = persist.read(messageKey(owner, key));
        return saved == null || saved.isEmpty() ? Collections.emptyList() : decode(saved);
    }

    /**
     * Each version as its time, a comma, the text's length, a colon and the text, one after another.
     * Media follows its version's text as a bar, its length, a colon and its four parts a line each,
     * so what earlier releases saved, which starts the next version there, reads as it always did.
     */
    static String encode(List<Version> versions) {
        StringBuilder out = new StringBuilder();
        for (Version version : versions) {
            out.append(version.replaced).append(',').append(version.text.length()).append(':').append(version.text);
            if (version.media == null) continue;
            String media = version.media.saved();
            out.append('|').append(media.length()).append(':').append(media);
        }
        return out.toString();
    }

    static List<Version> decode(String saved) {
        List<Version> versions = new ArrayList<>();
        int at = 0;
        while (at < saved.length()) {
            int comma = saved.indexOf(',', at);
            int colon = saved.indexOf(':', comma + 1);
            if (comma < 0 || colon < 0) throw new IllegalArgumentException("unreadable earlier text");
            int replaced = Integer.parseInt(saved.substring(at, comma));
            int length = Integer.parseInt(saved.substring(comma + 1, colon));
            if (length < 0 || length > saved.length() - colon - 1) throw new IllegalArgumentException("unreadable earlier text");
            int end = colon + 1 + length;
            String text = saved.substring(colon + 1, end);
            EditMedia.Kept media = null;
            if (end < saved.length() && saved.charAt(end) == '|') {
                int start = saved.indexOf(':', end) + 1;
                int size = start == 0 ? -1 : Integer.parseInt(saved.substring(end + 1, start - 1));
                if (size < 0 || size > saved.length() - start) throw new IllegalArgumentException("unreadable earlier media");
                media = EditMedia.Kept.of(saved.substring(start, start + size));
                end = start + size;
            }
            versions.add(new Version(text, replaced, media));
            at = end;
        }
        return versions;
    }

    private static String key(long dialog, long id) { return dialog + ":" + id; }

    private static String orderKey(long owner) { return "order_" + owner; }

    private static String messageKey(long owner, String key) { return "m_" + owner + "_" + key; }

    /** The kept texts, in the app's own private preferences. */
    private static final class Prefs implements Persist {
        private static final String NAME = "hushtelegram_edit_history";

        private SharedPreferences prefs() {
            return Utils.getContext().getSharedPreferences(NAME, Context.MODE_PRIVATE);
        }

        @Override public Set<Long> owners() {
            Set<Long> owners = new LinkedHashSet<>();
            for (String key : prefs().getAll().keySet()) {
                if (key.startsWith("order_")) owners.add(Long.parseLong(key.substring("order_".length())));
            }
            return owners;
        }

        @Override public long bytes() {
            return new File(Utils.getContext().getDataDir(), "shared_prefs/" + NAME + ".xml").length();
        }

        @Override public String read(String key) { return prefs().getString(key, ""); }

        // A commit rather than an apply, so a failed write is known. Every write runs on a storage queue.
        @Override public boolean write(Map<String, String> entries) {
            SharedPreferences.Editor edit = prefs().edit();
            for (Map.Entry<String, String> entry : entries.entrySet()) {
                if (entry.getValue() == null) edit.remove(entry.getKey());
                else edit.putString(entry.getKey(), entry.getValue());
            }
            return edit.commit();
        }

        @Override public int clear() {
            int count = 0;
            for (String key : prefs().getAll().keySet()) if (key.startsWith("m_")) count++;
            return prefs().edit().clear().commit() ? count : -1;
        }
    }
}
