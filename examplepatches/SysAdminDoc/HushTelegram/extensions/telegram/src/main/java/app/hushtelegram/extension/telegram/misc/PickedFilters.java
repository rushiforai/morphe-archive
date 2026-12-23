/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLock;

/**
 * Stickers, GIFs, media and forward sources you pick to hide (#128). With the switch on, a
 * message's menu in a group or channel gets Hide this sticker (Hide this GIF, Hide this media on
 * those), Hide this sticker pack on a sticker from a pack, and Hide forwards from this source on a
 * forward. A message that carries a hidden sticker, GIF, photo or file, a sticker from a hidden
 * pack, or that was forwarded from a hidden source is then left out of every group and channel on
 * this phone, through the same type test Hide for me answers ({@link HiddenMessages#type}).
 * Telegram keeps a file's ID when it's forwarded or sent again, so the same sticker or GIF matches
 * wherever it turns up. Your own messages and private and secret chats stay as they are, and
 * nothing is sent to Telegram. Words and expressions are Hide messages by keyword's lists
 * ({@link MessageFilters}).
 *
 * <p>The list is saved one entry a line, newest last, at most {@link #LIMIT}: a kind letter, the
 * ID and a short label to show it by, tab separated. A message's TL message comes from View JSON's
 * stub ({@link ViewJson#owner}), and its fields are read by their schema names, which Telegram's
 * build keeps.
 */
public final class PickedFilters {
    private PickedFilters() {}

    /** How many entries the list keeps; the oldest goes past it. */
    public static final int LIMIT = 200;
    /** How long a label can be. */
    static final int LABEL_CHARS = 64;

    /** The kinds of entry, as saved. A sticker, GIF or other media are all one file ID. */
    static final char SOURCE = 'f', STICKER = 's', GIF = 'g', MEDIA = 'm', PACK = 'p';

    static final String FAMILY = FamilyNames.MESSAGE_MENU_REPEAT;

    private static volatile Parsed parsed = new Parsed("");

    /** Whether the switch is on, HushTelegram isn't paused and the build has both stubs it reads through. */
    static boolean on() {
        return MessageMenu.on(Settings.HIDE_PICKED) && PatchFamily.Capability.HIDE_FOR_ME.installed()
                && PatchFamily.Capability.VIEW_JSON.installed();
    }

    /**
     * Asked by {@link HiddenMessages#type} for each message an open chat lists: whether it's someone
     * else's message in a group or channel that carries something on the list.
     */
    static boolean hides(Object message) {
        if (message == null || !on()) return false;
        Parsed list = list();
        if (list.entries.isEmpty()) return false;
        try {
            Facts facts = facts(message);
            return facts != null && list.matches(facts);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "picked filter", failure);
            return false;
        }
    }

    /** What the message carries that the list can name, or null for one it never hides. */
    @Nullable
    static Facts facts(Object message) throws ReflectiveOperationException {
        // Scheduled messages and quick replies number theirs apart from the chat, and are yours anyway.
        if (MessageMenu.dialog(message) >= 0 || HiddenMessages.apart(message)) return null;
        Object owner = ViewJson.owner(message);
        if (owner == null || Boolean.TRUE.equals(get(owner, "out"))) return null;
        Facts facts = new Facts();
        Object forward = get(owner, "fwd_from");
        if (forward != null) facts.source = peer(get(forward, "from_id"));
        Object media = get(owner, "media");
        if (media == null) return facts;
        Object document = get(media, "document");
        if (document != null) {
            facts.media = number(document, "id");
            facts.kind = MEDIA;
            Object attributes = get(document, "attributes");
            if (attributes instanceof List) {
                for (Object attribute : (List<?>) attributes) {
                    if (attribute == null) continue;
                    if (field(attribute.getClass(), "stickerset") != null) {
                        facts.kind = STICKER;
                        Object set = get(attribute, "stickerset");
                        if (set != null) facts.pack = number(set, "id");
                        Object alt = get(attribute, "alt");
                        if (alt instanceof String) facts.emoji = label((String) alt);
                    } else if (facts.kind == MEDIA && attribute.getClass().getSimpleName().startsWith("TL_documentAttributeAnimated")) {
                        facts.kind = GIF;
                    }
                }
            }
        } else {
            Object photo = get(media, "photo");
            if (photo != null) {
                facts.media = number(photo, "id");
                facts.kind = MEDIA;
            }
        }
        if (facts.media == 0) facts.kind = 0;
        return facts;
    }

    /** A peer as a chat ID: a person's own, a group's or channel's below zero, 0 for none. */
    static long peer(@Nullable Object peer) throws IllegalAccessException {
        if (peer == null) return 0;
        long user = number(peer, "user_id");
        if (user != 0) return user;
        long channel = number(peer, "channel_id");
        if (channel != 0) return -channel;
        long chat = number(peer, "chat_id");
        return chat != 0 ? -chat : 0;
    }

    /** What one message carries: where it was forwarded from and its file, each 0 when it has none. */
    static final class Facts {
        long source;
        long media;
        /** {@link #STICKER}, {@link #GIF} or {@link #MEDIA} with a file, 0 without one. */
        char kind;
        long pack;
        String emoji = "";
    }

    // ---- The message menu -------------------------------------------------------------------

    /** What the menu can offer to hide on the message, or null for none: the switch is off, or it's your own or not in a group or channel. */
    @Nullable
    static Facts offered(Object message) {
        if (message == null || !on() || MessageMenu.id(message) <= 0) return null;
        try {
            Facts facts = facts(message);
            return facts == null || facts.source == 0 && facts.media == 0 ? null : facts;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "picked filter menu", failure);
            return null;
        }
    }

    /** Hide this sticker, Hide this GIF or Hide this media, by what the file is. */
    static String mediaLabel(Facts facts) {
        return facts.kind == STICKER ? L10n.t("Hide this sticker") : facts.kind == GIF ? L10n.t("Hide this GIF") : L10n.t("Hide this media");
    }

    /**
     * Puts what the message carries of [kind] on the list ({@link #MEDIA} for its file, {@link #PACK}
     * or {@link #SOURCE}) and takes the message, with any of its album that now matches, out of the
     * open chat. Others already listed go when the chat opens again.
     */
    static void pick(Context context, Object chat, Object message, char kind) {
        if (SettingsLock.refuses()) return;
        Facts facts = offered(message);
        Entry entry = facts == null ? null
                : kind == SOURCE ? (facts.source == 0 ? null : new Entry(SOURCE, facts.source, label(MessageMenu.forwardName(message))))
                : kind == PACK ? (facts.pack == 0 ? null : new Entry(PACK, facts.pack, facts.emoji))
                : facts.media == 0 ? null
                : new Entry(facts.kind, facts.media, facts.kind == STICKER ? facts.emoji : facts.kind == MEDIA ? label(MessageMenu.documentName(message)) : "");
        if (entry == null || !add(entry)) {
            MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
            return;
        }
        ArrayList<Integer> ids = new ArrayList<>();
        for (Object each : MessageMenu.batch(chat, message)) {
            // A live location stays: the deleted notice would end its sharing on this screen.
            if (HiddenMessages.hideable(each) && hides(each)) ids.add(MessageMenu.id(each));
        }
        if (!ids.isEmpty()) {
            Utils.runOnMainThread(() -> {
                try {
                    HiddenMessages.vanish(message, ids);
                } catch (Throwable failure) {
                    HookStatus.threw(FAMILY, "picked filter removal", failure);
                }
            });
        }
        MessageMenu.feedback(context, L10n.t(context, "Hidden on this phone."));
        HookStatus.counted(FAMILY, kind == SOURCE ? "forward source hidden" : kind == PACK ? "sticker pack hidden" : "file hidden");
    }

    // ---- The list ---------------------------------------------------------------------------

    /** One entry: what it hides, by kind and ID, and the label it was picked with. */
    public static final class Entry {
        public final char kind;
        public final long id;
        public final String label;

        Entry(char kind, long id, String label) {
            this.kind = kind;
            this.id = id;
            this.label = label == null ? "" : label;
        }

        /** Sources, packs and files each have their own IDs. */
        String key() {
            return (kind == SOURCE || kind == PACK ? kind : MEDIA) + ":" + id;
        }
    }

    /** The list as saved, read once and kept until it changes. */
    static Parsed list() {
        String saved = Settings.PICKED_FILTERS.savedValue();
        String text = saved == null ? "" : saved;
        Parsed cached = parsed;
        if (!cached.source.equals(text)) {
            cached = new Parsed(text);
            parsed = cached;
        }
        return cached;
    }

    /** The entries in [text] that can be read, each once (the latest wins), the last {@link #LIMIT}, oldest first. */
    static List<Entry> parse(@Nullable String text) {
        LinkedHashMap<String, Entry> entries = new LinkedHashMap<>();
        if (text == null || text.isEmpty()) return new ArrayList<>();
        for (String line : text.split("\n")) {
            Entry entry = read(line);
            if (entry == null) continue;
            entries.remove(entry.key());
            entries.put(entry.key(), entry);
        }
        List<Entry> list = new ArrayList<>(entries.values());
        return list.size() > LIMIT ? new ArrayList<>(list.subList(list.size() - LIMIT, list.size())) : list;
    }

    /** One saved line, or null for one this class wouldn't write. */
    @Nullable
    private static Entry read(String line) {
        String[] parts = line.split("\t", -1);
        if (parts.length != 3 || parts[0].length() != 1) return null;
        char kind = parts[0].charAt(0);
        if (kind != SOURCE && kind != STICKER && kind != GIF && kind != MEDIA && kind != PACK) return null;
        String number = parts[1];
        int start = number.startsWith("-") ? 1 : 0;
        if (number.length() == start || number.length() - start > 19) return null;
        for (int i = start; i < number.length(); i++) {
            if (number.charAt(i) < '0' || number.charAt(i) > '9') return null;
        }
        long id;
        try {
            id = Long.parseLong(number);
        } catch (NumberFormatException tooBig) {
            return null;
        }
        if (id == 0 || !parts[2].equals(label(parts[2]))) return null;
        return new Entry(kind, id, parts[2]);
    }

    /**
     * Whether [text] is a list this class would save: readable lines, each entry once, at most
     * {@link #LIMIT}, or nothing. A settings file is held to it.
     */
    public static boolean allowed(@Nullable String text) {
        if (text == null) return false;
        if (text.isEmpty()) return true;
        String[] lines = text.split("\n", -1);
        if (lines.length > LIMIT) return false;
        Set<String> seen = new HashSet<>();
        for (String line : lines) {
            Entry entry = read(line);
            if (entry == null || !seen.add(entry.key())) return false;
        }
        return true;
    }

    /** How many entries [text] holds. */
    public static int count(@Nullable String text) {
        return parse(text).size();
    }

    static String join(List<Entry> entries) {
        StringBuilder text = new StringBuilder();
        for (Entry entry : entries) {
            if (text.length() > 0) text.append('\n');
            text.append(entry.kind).append('\t').append(entry.id).append('\t').append(entry.label);
        }
        return text.toString();
    }

    /** Adds [entry] as the newest, in place of one for the same thing. Answers whether it was saved. */
    static synchronized boolean add(Entry entry) {
        List<Entry> next = parse(Settings.PICKED_FILTERS.savedValue());
        next.removeIf(old -> old.key().equals(entry.key()));
        next.add(entry);
        while (next.size() > LIMIT) next.remove(0);
        return Settings.PICKED_FILTERS.save(join(next));
    }

    /** Takes [entry] off the list from the settings list. Answers the toast to show. */
    public static String remove(Entry entry) {
        boolean saved;
        synchronized (PickedFilters.class) {
            List<Entry> next = parse(Settings.PICKED_FILTERS.savedValue());
            next.removeIf(old -> old.key().equals(entry.key()));
            saved = Settings.PICKED_FILTERS.save(join(next));
        }
        return saved ? L10n.t("Shown again") : L10n.t("Couldn't save that. Try again.");
    }

    /** Text fit to be a label: no tabs, line breaks or other control characters, at most {@link #LABEL_CHARS}, trimmed. */
    static String label(@Nullable String text) {
        if (text == null) return "";
        StringBuilder clean = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            clean.append(c < ' ' || c == 0x7f ? ' ' : c);
        }
        String trimmed = clean.toString().trim();
        if (trimmed.length() <= LABEL_CHARS) return trimmed;
        int end = LABEL_CHARS;
        if (Character.isHighSurrogate(trimmed.charAt(end - 1))) end--;
        return trimmed.substring(0, end).trim();
    }

    /** The settings row's summary: how many entries the list holds. */
    public static String summary() {
        int count = list().entries.size();
        return count == 0 ? L10n.t("Nothing hidden yet") : quantity(count);
    }

    /** "2 entries", for the settings row and the settings file preview. */
    public static String quantity(int count) {
        return L10n.quantity(count, "%1$d entry", "%1$d entries", count);
    }

    /** Every entry, the most recently added first. */
    public static List<Entry> entries() {
        List<Entry> entries = new ArrayList<>(list().entries);
        Collections.reverse(entries);
        return entries;
    }

    /** How the settings list shows an entry: its kind and the label it was picked with, or its ID without one. */
    public static String describe(Entry entry) {
        String name = entry.label.isEmpty() ? Long.toString(entry.id) : entry.label;
        return entry.kind == SOURCE ? L10n.f("Forwards from %1$s", name)
                : entry.kind == STICKER ? L10n.f("Sticker %1$s", name)
                : entry.kind == PACK ? L10n.f("Sticker pack %1$s", name)
                : entry.kind == GIF ? L10n.f("GIF %1$s", name)
                : L10n.f("Media %1$s", name);
    }

    // ---- Reading TL objects -----------------------------------------------------------------

    private static final Map<String, Field> FIELDS = new ConcurrentHashMap<>();
    private static final Set<String> MISSING = Collections.newSetFromMap(new ConcurrentHashMap<>());

    @Nullable
    private static Field field(Class<?> type, String name) {
        String key = type.getName() + '#' + name;
        Field known = FIELDS.get(key);
        if (known != null) return known;
        if (MISSING.contains(key)) return null;
        try {
            Field found = type.getField(name);
            FIELDS.put(key, found);
            return found;
        } catch (NoSuchFieldException none) {
            MISSING.add(key);
            return null;
        }
    }

    @Nullable
    static Object get(Object owner, String name) throws IllegalAccessException {
        Field field = field(owner.getClass(), name);
        return field == null ? null : field.get(owner);
    }

    private static long number(Object owner, String name) throws IllegalAccessException {
        Object value = get(owner, name);
        return value instanceof Long ? (Long) value : value instanceof Integer ? (Integer) value : 0L;
    }

    /** A list read once, with the IDs it hides by kind. */
    static final class Parsed {
        final String source;
        final List<Entry> entries;
        final Set<Long> sources = new HashSet<>(), files = new HashSet<>(), packs = new HashSet<>();

        Parsed(String source) {
            this.source = source;
            this.entries = Collections.unmodifiableList(parse(source));
            for (Entry entry : entries) {
                (entry.kind == SOURCE ? sources : entry.kind == PACK ? packs : files).add(entry.id);
            }
        }

        boolean matches(Facts facts) {
            return facts.source != 0 && sources.contains(facts.source)
                    || facts.media != 0 && files.contains(facts.media)
                    || facts.pack != 0 && packs.contains(facts.pack);
        }
    }
}
