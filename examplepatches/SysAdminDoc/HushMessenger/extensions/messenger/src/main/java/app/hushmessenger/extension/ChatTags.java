package app.hushmessenger.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ReplacementSpan;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Chat tags (#448). Tags... in the chat list's long-press menu gives a chat labels of your own, like Work or Family, each
 * in one of a few colors. In the chat list a chat's tags show as small colored labels on the line under its name, in front
 * of its last message, or in its place with [IN_PLACE] on. With [AS_FOLDERS] on, the tags also show in Chat folders'
 * picker on the Messenger logo's long press, so one tap shows only the chats with that tag. Tags are kept per account on
 * this phone, and nothing about them is sent. Off, Pause and safe mode leave the list as Messenger writes it and keep the
 * tags for later.
 *
 * <p>The menu row and the refresh ride Hide chosen chats' hooks. The list's line comes from one hook of its own, right
 * after Messenger's snippet plugins answer for a chat row ({@link #snippet}). Public, since that call comes from
 * Messenger's own class in another package.
 */
public final class ChatTags {
    static final String KEY = "chat_tags";
    /** Show tags in place of the preview: a tagged chat's line shows only its tags. */
    static final String IN_PLACE = "chat_tags_in_place";
    /** Tags work as folders: Chat folders' picker lists them too. */
    static final String AS_FOLDERS = "chat_tags_folders";
    /** "HU" and an A, next to the other rows of ours in the chat menu. */
    static final int ROW_ID = 0x4855000A;
    /** One preference per account: its tags and the chats that have them, as lines {@link Shelf#encode} writes. */
    static final String SAVED = "chat_tag_list_";
    /** Settings opened from a chat's menu, just for that chat's tags: the chat's key. */
    static final String CHAT_EXTRA = "hush_chat_tags_chat";
    /** With CHAT_EXTRA, the chat's name. */
    static final String NAME_EXTRA = "hush_chat_tags_name";
    /** What Chat folders keeps as the folder shown when it's a tag: this, then the tag's id. Folder ids are only digits. */
    static final String FOLDER_PREFIX = "t";
    static final int MAX_TAGS = 20;
    static final int MAX_NAME = 20;
    /** The colors a tag can have, in the order Color steps through them: blue, green, orange, red, purple, teal, pink, gray. */
    static final int[] COLORS = {0xff1e88e5, 0xff43a047, 0xffef6c00, 0xffe53935, 0xff8e24aa, 0xff00897b, 0xffd81b60, 0xff757575};
    private static final String ROW_NAME = "hush_chat_tags";
    /** The first of these Messenger's icon set has. EYE is there in every build Hide chosen chats runs on. */
    private static final String[] ICONS = {"TAG", "TAGS", "LABEL", "BOOKMARK", "EYE"};
    private static final long RELOAD_MILLIS = 2000;

    /** A tag: an id that stays through a rename, its name and its color's place in {@link #COLORS}. */
    static final class Tag {
        final String id;
        final String name;
        final int color;

        Tag(String id, String name, int color) {
            this.id = id;
            this.name = name;
            this.color = Math.floorMod(color, COLORS.length);
        }

        int argb() {
            return COLORS[color];
        }
    }

    /** A tagged chat: its tags' ids, and the name it had when it was last tagged, for settings. */
    static final class Tagged {
        final LinkedHashSet<String> tags = new LinkedHashSet<>();
        String name = "";
    }

    /** One account's tags in the order they were made, and the chats that have them. */
    static final class Shelf {
        final List<Tag> tags = new ArrayList<>();
        final LinkedHashMap<String, Tagged> chats = new LinkedHashMap<>();

        Tag tag(String id) {
            for (Tag tag : tags) if (tag.id.equals(id)) return tag;
            return null;
        }

        /**
         * Lines of tab-separated fields: {@code t id color name} for each tag and {@code c key ids name} for each chat
         * with its tags' ids joined by commas. Names never hold a tab or a line break.
         */
        String encode() {
            List<String> lines = new ArrayList<>();
            for (Tag tag : tags) lines.add("t\t" + tag.id + "\t" + tag.color + "\t" + tag.name);
            for (Map.Entry<String, Tagged> chat : chats.entrySet()) {
                lines.add("c\t" + chat.getKey() + "\t" + String.join(",", chat.getValue().tags) + "\t" + chat.getValue().name);
            }
            return String.join("\n", lines);
        }

        /**
         * What [text] holds. A line it can't read is skipped, a color out of range wraps around, and a chat keeps only
         * tags that are there and goes when none are, so a hand-edited or older backup can't break the list.
         */
        static Shelf parse(String text) {
            Shelf shelf = new Shelf();
            if (text == null) return shelf;
            List<String[]> chats = new ArrayList<>();
            for (String line : text.split("\n")) {
                String[] parts = line.split("\t", -1);
                if (parts[0].equals("t") && parts.length >= 4 && isId(parts[1]) && shelf.tag(parts[1]) == null) {
                    String name = ChatFolders.clean(parts[3]);
                    if (name.codePointCount(0, name.length()) > MAX_NAME) name = name.substring(0, name.offsetByCodePoints(0, MAX_NAME)).trim();
                    int color;
                    try {
                        color = Integer.parseInt(parts[2]);
                    } catch (NumberFormatException damaged) {
                        color = 0;
                    }
                    if (!name.isEmpty() && shelf.tags.size() < MAX_TAGS) shelf.tags.add(new Tag(parts[1], name, color));
                } else if (parts[0].equals("c") && parts.length >= 3 && !parts[1].isEmpty()) {
                    chats.add(parts);
                }
            }
            for (String[] parts : chats) {
                Tagged tagged = new Tagged();
                for (String id : parts[2].split(",")) if (shelf.tag(id) != null) tagged.tags.add(id);
                if (tagged.tags.isEmpty()) continue;
                tagged.name = parts.length >= 4 ? ChatFolders.clean(parts[3]) : "";
                shelf.chats.put(parts[1], tagged);
            }
            return shelf;
        }
    }

    /** Null until an account's tags are read. */
    private static Shelf shelf;
    private static String savedUnder;
    /** Until when "no account yet" stands, so the chat list's reads don't each list the database folder. */
    private static long noAccountUntil;
    /** The snippet class that holds just a text, learned from the snippets that come by, for a chat that has none. */
    private static volatile Class<?> textSnippet;
    /** Each snippet class's text field and constructor, or an empty entry when it isn't a text snippet. */
    private static final Map<Class<?>, Object[]> shapes = new HashMap<>();

    private ChatTags() {}

    static synchronized void resetForTests() {
        shelf = null;
        savedUnder = null;
        noAccountUntil = 0;
        textSnippet = null;
        synchronized (shapes) {
            shapes.clear();
        }
    }

    /** A restored backup wrote the tags straight to the preferences, so the account's are read again. */
    static void forget() {
        synchronized (ChatTags.class) {
            shelf = null;
            savedUnder = null;
            noAccountUntil = 0;
        }
        ChatHiding.refreshLists();
    }

    // ---- The chat list's line ----

    /**
     * Each chat row's snippet as Messenger's plugins answer it, and the ThreadSummary it's for. With the switch on and
     * tags on the chat, a text snippet comes back as a new one of its own class with the tags in front of its text, or in
     * its place with [IN_PLACE] on, and a chat with no snippet at all gets one with its tags. Any other snippet, like
     * typing, comes back as it was, as does everything when the switch is off, paused or in safe mode. Never throws.
     */
    public static Object snippet(Object summary, Object snippet) {
        try {
            if (summary == null || !Settings.wouldUse(KEY)) return snippet;
            String chat = ChatHiding.chatKey(summary);
            if (chat == null) return snippet;
            List<Tag> tags;
            synchronized (ChatTags.class) {
                tags = tagsIn(saved(), chat);
            }
            if (tags.isEmpty()) return snippet;
            Object tagged = withTags(snippet, tags, Settings.preferences.getBoolean(IN_PLACE, false));
            if (tagged != snippet) Settings.enabled(KEY);
            return tagged;
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't show a chat's tags", error);
            return snippet;
        }
    }

    /** [snippet] with [tags] written in, or [snippet] itself when it isn't one that only holds a text. */
    static Object withTags(Object snippet, List<Tag> tags, boolean inPlace) throws ReflectiveOperationException {
        Class<?> type;
        CharSequence stock = null;
        if (snippet == null) {
            type = textSnippet;
            if (type == null) return null;
        } else {
            Object[] shape = shape(snippet.getClass());
            if (shape == null) return snippet;
            type = snippet.getClass();
            textSnippet = type;
            Object text = ((Field) shape[0]).get(snippet);
            stock = text instanceof CharSequence ? (CharSequence) text : null;
        }
        Object[] shape = shape(type);
        if (shape == null) return snippet;
        return ((Constructor<?>) shape[1]).newInstance(lineFor(tags, inPlace ? null : stock));
    }

    /**
     * A snippet class that only holds a text: one instance field, a CharSequence, and a constructor taking it, as
     * Messenger's last message and new messages snippets are. Null for any other.
     */
    private static Object[] shape(Class<?> type) {
        synchronized (shapes) {
            if (shapes.containsKey(type)) {
                Object[] known = shapes.get(type);
                return known.length == 0 ? null : known;
            }
            Object[] found = new Object[0];
            try {
                Field text = null;
                int fields = 0;
                for (Field field : type.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    fields++;
                    if (field.getType() == CharSequence.class) text = field;
                }
                if (fields == 1 && text != null) {
                    Constructor<?> maker = type.getDeclaredConstructor(CharSequence.class);
                    text.setAccessible(true);
                    maker.setAccessible(true);
                    found = new Object[] {text, maker};
                }
            } catch (NoSuchMethodException | RuntimeException other) {
                // Not a text snippet; it's left as it is.
            }
            shapes.put(type, found);
            return found.length == 0 ? null : found;
        }
    }

    /** The line a row shows: each tag as a colored label, then [stock], the last message, when it's kept. */
    static CharSequence lineFor(List<Tag> tags, CharSequence stock) {
        SpannableStringBuilder line = new SpannableStringBuilder();
        for (Tag tag : tags) {
            if (line.length() > 0) line.append(' ');
            int start = line.length();
            line.append(tag.name);
            line.setSpan(new Label(tag.argb()), start, line.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (stock != null && stock.length() > 0) line.append(' ').append(stock);
        return line;
    }

    /** [chat]'s tags in the order they were made. */
    private static List<Tag> tagsIn(Shelf current, String chat) {
        Tagged tagged = current.chats.get(chat);
        if (tagged == null) return Collections.emptyList();
        List<Tag> tags = new ArrayList<>();
        for (Tag tag : current.tags) if (tagged.tags.contains(tag.id)) tags.add(tag);
        return tags;
    }

    /**
     * A tag's name on a small rounded label of its color, a little smaller than the text around it and on the same
     * baseline, so the row keeps its height.
     */
    static final class Label extends ReplacementSpan {
        static final float SIZE = 0.85f;
        static final float SIDES = 0.4f;
        final int color;

        Label(int color) {
            this.color = color;
        }

        private static Paint words(Paint paint) {
            Paint words = new Paint(paint);
            words.setTextSize(paint.getTextSize() * SIZE);
            words.setColor(0xffffffff);
            words.setUnderlineText(false);
            return words;
        }

        @Override public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt metrics) {
            if (metrics != null) paint.getFontMetricsInt(metrics);
            return Math.round(words(paint).measureText(text, start, end) + 2 * paint.getTextSize() * SIDES);
        }

        @Override public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
            Paint words = words(paint);
            float sides = paint.getTextSize() * SIDES;
            Paint.FontMetrics metrics = words.getFontMetrics();
            float inset = paint.getTextSize() * 0.1f;
            RectF box = new RectF(x, y + metrics.ascent - inset, x + words.measureText(text, start, end) + 2 * sides, y + metrics.descent + inset);
            Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setColor(color);
            float round = box.height() / 2;
            canvas.drawRoundRect(box, round, round, fill);
            canvas.drawText(text, start, end, x + sides, y, words);
        }
    }

    // ---- The chat menu's row ----

    /** Tags... in the chat menu Hide chosen chats fills. */
    static void menuRow(ChatHiding.Route target, ArrayList<Object> rows) {
        try {
            if (!Settings.wouldUse(KEY)) return;
            Object row = target.row(ROW_ID, ROW_NAME, text("chat_tags_row"), ICONS);
            if (row == null) return;
            ChatHiding.place(rows, row);
            Settings.enabled(KEY);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't add Tags", error);
        }
    }

    /** The row's tap opens the chat's tags over Messenger, in a settings screen that shows only them. */
    static void menuTapped(ChatHiding.Route target, Object menu) throws ReflectiveOperationException {
        Context context = Settings.appContext;
        if (context == null || target == null || !target.menu.isInstance(menu) || !Settings.enabled(KEY)) return;
        Object summary = target.menuSummary.get(menu);
        if (!target.summary.isInstance(summary)) return;
        String user;
        synchronized (ChatTags.class) {
            asked();
            user = savedUnder;
        }
        if (user == null) {
            toast("chat_tags_failed");
            return;
        }
        context.startActivity(HostScreens.sheetIntentFor(context)
            .putExtra(CHAT_EXTRA, target.key(summary)).putExtra(NAME_EXTRA, target.name(summary, user)));
    }

    // ---- Tags as folders ----

    /** Whether tags work as folders now: the switch and Tags work as folders both on, not paused, not in safe mode. */
    private static boolean foldersOn() {
        return Settings.wouldUse(KEY) && Settings.preferences.getBoolean(AS_FOLDERS, false);
    }

    /** The tags Chat folders' picker lists, or none while the switch, or Tags work as folders, is off. */
    static List<Tag> folders() {
        return foldersOn() ? tags() : Collections.emptyList();
    }

    /** Whether Chat folders' [shown] names a tag rather than a folder. */
    static boolean isFolder(String shown) {
        return shown != null && shown.startsWith(FOLDER_PREFIX) && isId(shown.substring(FOLDER_PREFIX.length()));
    }

    /** The tag Chat folders' [shown] names, while tags work as folders, or null. Read on every draw, so it never waits on the account. */
    static Tag folder(String shown) {
        if (!isFolder(shown) || !foldersOn()) return null;
        synchronized (ChatTags.class) {
            return saved().tag(shown.substring(FOLDER_PREFIX.length()));
        }
    }

    /** The keys of the chats with the tag Chat folders' [shown] names, or null to show every chat. Read on every list read. */
    static Set<String> chatsInFolder(String shown) {
        if (!isFolder(shown) || !foldersOn()) return null;
        String id = shown.substring(FOLDER_PREFIX.length());
        synchronized (ChatTags.class) {
            Shelf current = saved();
            if (current.tag(id) == null) return null;
            Set<String> keys = new HashSet<>();
            for (Map.Entry<String, Tagged> chat : current.chats.entrySet()) if (chat.getValue().tags.contains(id)) keys.add(chat.getKey());
            return keys;
        }
    }

    // ---- What settings and the sheets read and change ----

    /** This account's tags in the order they were made. */
    static List<Tag> tags() {
        synchronized (ChatTags.class) {
            return new ArrayList<>(asked().tags);
        }
    }

    /** The ids of [chat]'s tags. */
    static Set<String> tagsOf(String chat) {
        synchronized (ChatTags.class) {
            Tagged tagged = asked().chats.get(chat);
            return tagged == null ? Collections.emptySet() : new LinkedHashSet<>(tagged.tags);
        }
    }

    /** The chats with [tag], in the order they got it, each as {key, name}. */
    static List<String[]> chatsWith(String tag) {
        List<String[]> chats = new ArrayList<>();
        synchronized (ChatTags.class) {
            for (Map.Entry<String, Tagged> chat : asked().chats.entrySet()) {
                if (chat.getValue().tags.contains(tag)) chats.add(new String[] {chat.getKey(), chat.getValue().name});
            }
        }
        return chats;
    }

    /**
     * Makes a tag called [typed] in the next color along and gives its id, or one of the text keys saying why not: a blank
     * name, one taken already (case aside), {@link #MAX_TAGS} there already, or no account yet. Call {@link #isId} on the
     * answer.
     */
    static String create(String typed) {
        String name = clean(typed);
        if (name.isEmpty()) return "chat_tags_name_blank";
        synchronized (ChatTags.class) {
            Shelf current = asked();
            if (savedUnder == null) return "chat_tags_failed";
            if (taken(current, name, null)) return "chat_tags_name_taken";
            if (current.tags.size() >= MAX_TAGS) return "chat_tags_full";
            int next = 1;
            for (Tag tag : current.tags) next = Math.max(next, Integer.parseInt(tag.id) + 1);
            String id = String.valueOf(next);
            current.tags.add(new Tag(id, name, current.tags.size()));
            save();
            return id;
        }
    }

    /** Whether [answer] from {@link #create} is a tag's id rather than a reason. */
    static boolean isId(String answer) {
        return answer != null && !answer.isEmpty() && answer.length() < 10 && answer.chars().allMatch(c -> c >= '0' && c <= '9');
    }

    /** Renames [id] to [typed]. Null when it's done, else the text key of why not, as for {@link #create}. */
    static String rename(String id, String typed) {
        String name = clean(typed);
        if (name.isEmpty()) return "chat_tags_name_blank";
        synchronized (ChatTags.class) {
            Shelf current = asked();
            Tag tag = current.tag(id);
            if (tag == null || savedUnder == null) return "chat_tags_failed";
            if (taken(current, name, id)) return "chat_tags_name_taken";
            current.tags.set(current.tags.indexOf(tag), new Tag(id, name, tag.color));
            save();
        }
        changed();
        return null;
    }

    /** Gives [id] the next color along, and that color's place in {@link #COLORS}, or -1 when the tag isn't there. */
    static int recolor(String id) {
        int color;
        synchronized (ChatTags.class) {
            Shelf current = asked();
            Tag tag = current.tag(id);
            if (tag == null || savedUnder == null) return -1;
            Tag next = new Tag(id, tag.name, tag.color + 1);
            current.tags.set(current.tags.indexOf(tag), next);
            color = next.color;
            save();
        }
        changed();
        return color;
    }

    /** Deletes [id], and takes it off every chat that had it. */
    static boolean delete(String id) {
        synchronized (ChatTags.class) {
            Shelf current = asked();
            Tag tag = current.tag(id);
            if (tag == null) return false;
            current.tags.remove(tag);
            current.chats.values().removeIf(tagged -> tagged.tags.remove(id) && tagged.tags.isEmpty());
            save();
        }
        changed();
        return true;
    }

    /** Gives [chat] the tag [tag], or takes it off. False when nothing changed or there's no account to keep it under. */
    static boolean tag(String chat, String name, String tag, boolean on) {
        if (chat == null || chat.isEmpty()) return false;
        synchronized (ChatTags.class) {
            Shelf current = asked();
            if (savedUnder == null || current.tag(tag) == null) return false;
            Tagged tagged = current.chats.get(chat);
            if (on) {
                if (tagged == null) {
                    tagged = new Tagged();
                    current.chats.put(chat, tagged);
                }
                String clean = ChatFolders.clean(name);
                if (!clean.isEmpty()) tagged.name = clean;
                if (!tagged.tags.add(tag)) return false;
            } else {
                if (tagged == null || !tagged.tags.remove(tag)) return false;
                if (tagged.tags.isEmpty()) current.chats.remove(chat);
            }
            save();
        }
        changed();
        return true;
    }

    /** One line for a tag's name: a folder name's rules, at most {@link #MAX_NAME} characters. */
    static String clean(String typed) {
        String name = ChatFolders.clean(typed);
        if (name.codePointCount(0, name.length()) > MAX_NAME) name = name.substring(0, name.offsetByCodePoints(0, MAX_NAME)).trim();
        return name;
    }

    private static boolean taken(Shelf current, String name, String except) {
        String wanted = name.toLowerCase(Locale.ROOT);
        for (Tag tag : current.tags) {
            if (!tag.id.equals(except) && tag.name.toLowerCase(Locale.ROOT).equals(wanted)) return true;
        }
        return false;
    }

    /** The tags for a menu, a tap or settings. Someone acting on a chat asks for the account at once; the pause is for reads. */
    private static Shelf asked() {
        noAccountUntil = 0;
        return saved();
    }

    /** This account's tags. Empty, and not kept, until the account can be told, which is asked at most every RELOAD_MILLIS. */
    private static Shelf saved() {
        if (shelf != null) return shelf;
        long now = SystemClock.uptimeMillis();
        if (now < noAccountUntil) return new Shelf();
        Context context = Settings.appContext;
        String user = context == null ? null : LocalSearchStore.currentUser(context.getDatabasePath(ChatHiding.KEY).getParentFile());
        if (user == null || Settings.preferences == null) {
            noAccountUntil = now + RELOAD_MILLIS;
            return new Shelf();
        }
        savedUnder = user;
        shelf = Shelf.parse(Settings.preferences.getString(SAVED + user, ""));
        return shelf;
    }

    private static void save() {
        if (savedUnder == null || shelf == null) return;
        Settings.preferences.edit().putString(SAVED + savedUnder, shelf.encode()).apply();
    }

    /** Has each chat list read itself again, and a tag shown as a folder renamed at the top. Never called holding the lock. */
    private static void changed() {
        ChatHiding.refreshLists();
        ChatFolders.forget();
    }

    private static void toast(String key) {
        Context context = Settings.appContext;
        if (context == null) return;
        new Handler(Looper.getMainLooper()).post(() -> android.widget.Toast.makeText(context, text(key), android.widget.Toast.LENGTH_SHORT).show());
    }

    private static String text(String key) {
        Context context = Settings.appContext;
        return context == null ? SettingsText.ENGLISH.get(key) : new SettingsText(context).get(key);
    }
}
