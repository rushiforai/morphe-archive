package app.hushmessenger.extension;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Chat folders (#425). Add to folder in the chat list's long-press menu files a chat into folders of your own, like
 * Family, Partners, Classmates or Work, and a long press on the Messenger logo at the top of the chat list picks which
 * folder the list shows, or all chats. While a folder shows, each read of the chat list leaves every other chat out, the
 * way Hide chosen chats does, so a new message in another chat doesn't bring it back; search still finds every chat and
 * notifications are untouched. The folder's name takes the wordmark's place at the top of the list meanwhile, so it's
 * plain which one is up. Folders are kept per account on this phone, and nothing about them is sent. Off, Pause and safe
 * mode show every chat and keep the folders for later. With Chat tags' Tags work as folders on (#448), the picker lists
 * the tags too, and a tag shown keeps {@link ChatTags#FOLDER_PREFIX} and its id where a folder's id goes.
 *
 * <p>It has no hooks of its own. The menu row and the list ride Hide chosen chats' hooks, the logo's long press rides
 * the one that opens settings, and the name rides Your own home header's wordmark call. Its choice Folders in the inbox
 * tabs ({@link FolderChips}, #447) has three, on Messenger's All, Unread and Groups row.
 */
public final class ChatFolders {
    static final String KEY = "chat_folders";
    /** "HU" and an 8, next to the other rows of ours in the chat menu. */
    static final int ROW_ID = 0x48550008;
    /** One preference per account: its folders, the chats in them and the folder shown, as lines {@link Shelf#encode} writes. */
    static final String SAVED = "chat_folders_";
    /** Settings opened from a chat's menu, just for that chat's folders: the chat's key. */
    static final String CHAT_EXTRA = "hush_chat_folders_chat";
    /** With CHAT_EXTRA, the chat's name. */
    static final String NAME_EXTRA = "hush_chat_folders_name";
    /** Settings opened from a long press on the logo, just to pick what the chat list shows. */
    static final String PICK_EXTRA = "hush_chat_folders_pick";
    static final int MAX_FOLDERS = 20;
    static final int MAX_NAME = 24;
    private static final String ROW_NAME = "hush_chat_folders";
    /** The first of these Messenger's icon set has. EYE is there in every build Hide chosen chats runs on. */
    private static final String[] ICONS = {"FOLDER", "FOLDERS", "BOOKMARK", "TAG", "EYE"};
    private static final long RELOAD_MILLIS = 2000;

    /** A folder: an id that stays through a rename, and its name. */
    static final class Folder {
        final String id;
        final String name;

        Folder(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** A filed chat: the ids of its folders, and the name it had when it was last filed, for settings. */
    static final class Filed {
        final LinkedHashSet<String> in = new LinkedHashSet<>();
        String name = "";
    }

    /** One account's folders in the order they were made, the chats filed in them, and the folder shown, if any. */
    static final class Shelf {
        final List<Folder> folders = new ArrayList<>();
        final LinkedHashMap<String, Filed> chats = new LinkedHashMap<>();
        String shown;

        Folder folder(String id) {
            for (Folder folder : folders) if (folder.id.equals(id)) return folder;
            return null;
        }

        /**
         * Lines of tab-separated fields: {@code f id name} for each folder, {@code c key ids name} for each chat with its
         * folders' ids joined by commas, and {@code s id} for the folder shown. Names never hold a tab or a line break.
         */
        String encode() {
            List<String> lines = new ArrayList<>();
            for (Folder folder : folders) lines.add("f\t" + folder.id + "\t" + folder.name);
            for (Map.Entry<String, Filed> chat : chats.entrySet()) {
                lines.add("c\t" + chat.getKey() + "\t" + String.join(",", chat.getValue().in) + "\t" + chat.getValue().name);
            }
            if (shown != null) lines.add("s\t" + shown);
            return String.join("\n", lines);
        }

        /**
         * What [text] holds. A line it can't read is skipped, a chat keeps only folders that are there and goes when none
         * are, and a shown folder that isn't there shows every chat, so a hand-edited or older backup can't break the list.
         */
        static Shelf parse(String text) {
            Shelf shelf = new Shelf();
            if (text == null) return shelf;
            String shown = null;
            List<String[]> chats = new ArrayList<>();
            for (String line : text.split("\n")) {
                String[] parts = line.split("\t", -1);
                if (parts[0].equals("f") && parts.length >= 3 && !parts[1].isEmpty() && shelf.folder(parts[1]) == null) {
                    String name = clean(parts[2]);
                    if (!name.isEmpty() && shelf.folders.size() < MAX_FOLDERS) shelf.folders.add(new Folder(parts[1], name));
                } else if (parts[0].equals("c") && parts.length >= 3 && !parts[1].isEmpty()) {
                    chats.add(parts);
                } else if (parts[0].equals("s") && parts.length >= 2 && !parts[1].isEmpty()) {
                    shown = parts[1];
                }
            }
            for (String[] parts : chats) {
                Filed filed = new Filed();
                for (String id : parts[2].split(",")) if (shelf.folder(id) != null) filed.in.add(id);
                if (filed.in.isEmpty()) continue;
                filed.name = parts.length >= 4 ? clean(parts[3]) : "";
                shelf.chats.put(parts[1], filed);
            }
            // #448: a tag can be the folder shown too, while Chat tags lets tags work as folders.
            shelf.shown = shown != null && (shelf.folder(shown) != null || ChatTags.isFolder(shown)) ? shown : null;
            return shelf;
        }
    }

    /** Null until an account's folders are read. */
    private static Shelf shelf;
    private static String savedUnder;
    /** Until when "no account yet" stands, so the chat list's reads don't each list the database folder. */
    private static long noAccountUntil;
    /** The headers showing a folder's name, so a change redraws them at once. */
    private static final Set<FolderHeader> headers = Collections.newSetFromMap(new WeakHashMap<>());
    /** The header made for each drawable the wordmark's call handed over, so a new render gets the same one. */
    private static final Map<Drawable, WeakReference<FolderHeader>> made = new WeakHashMap<>();

    private ChatFolders() {}

    static synchronized void resetForTests() {
        shelf = null;
        savedUnder = null;
        noAccountUntil = 0;
        headers.clear();
        made.clear();
    }

    /** A restored backup wrote the folders straight to the preferences, so the account's are read again. */
    static void forget() {
        synchronized (ChatFolders.class) {
            shelf = null;
            savedUnder = null;
            noAccountUntil = 0;
        }
        redrawHeaders();
    }

    // ---- The chat list ----

    /**
     * The keys of the chats the chat list may show, or null to show them all: no folder shown, the switch off, paused or
     * in safe mode, or any failure. Hide chosen chats' read of the list asks this for every list it hands back.
     */
    static Set<String> shownChats() {
        try {
            synchronized (ChatFolders.class) {
                Shelf current = saved();
                if (current.shown == null || !Settings.enabled(KEY)) return null;
                // A tag shown as a folder: its chats, or every chat once tags stop working as folders.
                if (ChatTags.isFolder(current.shown)) return ChatTags.chatsInFolder(current.shown);
                Set<String> keys = new HashSet<>();
                for (Map.Entry<String, Filed> chat : current.chats.entrySet()) {
                    if (chat.getValue().in.contains(current.shown)) keys.add(chat.getKey());
                }
                return keys;
            }
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't show a folder", error);
            return null;
        }
    }

    // ---- The chat menu's row ----

    /** Add to folder, or Change folders for a chat already in one, in the chat menu Hide chosen chats fills. */
    static void menuRow(ChatHiding.Route target, Object summary, ArrayList<Object> rows) {
        try {
            if (!Settings.wouldUse(KEY)) return;
            boolean filed;
            synchronized (ChatFolders.class) {
                filed = asked().chats.containsKey(target.key(summary));
            }
            Object row = target.row(ROW_ID, ROW_NAME, text(filed ? "chat_folders_change" : "chat_folders_add"), ICONS);
            if (row == null) return;
            ChatHiding.place(rows, row);
            Settings.enabled(KEY);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't add Add to folder", error);
        }
    }

    /** The row's tap opens the chat's folders over Messenger, in a settings screen that shows only them. */
    static void menuTapped(ChatHiding.Route target, Object menu) throws ReflectiveOperationException {
        Context context = Settings.appContext;
        if (context == null || target == null || !target.menu.isInstance(menu) || !Settings.enabled(KEY)) return;
        Object summary = target.menuSummary.get(menu);
        if (!target.summary.isInstance(summary)) return;
        String user;
        synchronized (ChatFolders.class) {
            asked();
            user = savedUnder;
        }
        if (user == null) {
            toast("chat_folders_failed");
            return;
        }
        context.startActivity(HostScreens.sheetIntentFor(context)
            .putExtra(CHAT_EXTRA, target.key(summary)).putExtra(NAME_EXTRA, target.name(summary, user)));
    }

    // ---- The logo's long press ----

    /**
     * A long press on the Messenger logo picks the folder to show once there are folders, with HushMessenger settings
     * still one tap away on the same sheet. False leaves the press to open settings as before: no folders, or the switch
     * off, paused or in safe mode, which settings is the way back from.
     */
    static boolean logoPressed(Context context) {
        try {
            if (context == null || !Settings.wouldUse(KEY)) return false;
            synchronized (ChatFolders.class) {
                if (asked().folders.isEmpty() && ChatTags.folders().isEmpty()) return false;
            }
            context.startActivity(HostScreens.sheetIntentFor(context).putExtra(PICK_EXTRA, true));
            Settings.enabled(KEY);
            return true;
        } catch (RuntimeException | LinkageError error) {
            Settings.hookFailed(KEY, "Can't open the folders", error);
            return false;
        }
    }

    // ---- What settings and the sheets read and change ----

    /** This account's folders in the order they were made. */
    static List<Folder> folders() {
        synchronized (ChatFolders.class) {
            return new ArrayList<>(asked().folders);
        }
    }

    /** The folder the chat list shows, or null for every chat. A tag shown as a folder counts only while tags work as folders. */
    static String shown() {
        synchronized (ChatFolders.class) {
            String shown = asked().shown;
            return ChatTags.isFolder(shown) && ChatTags.folder(shown) == null ? null : shown;
        }
    }

    /**
     * This account's folders, for the reads that come with each draw of Messenger's inbox tabs (#447): like the chat list's
     * own reads, they ask for the account at most every RELOAD_MILLIS.
     */
    static List<Folder> listedFolders() {
        synchronized (ChatFolders.class) {
            return new ArrayList<>(saved().folders);
        }
    }

    /** The folder the chat list shows, read the way {@link #listedFolders} reads, or null for every chat. */
    static String listedShown() {
        synchronized (ChatFolders.class) {
            return saved().shown;
        }
    }

    /** The ids of [chat]'s folders. */
    static Set<String> foldersOf(String chat) {
        synchronized (ChatFolders.class) {
            Filed filed = asked().chats.get(chat);
            return filed == null ? Collections.emptySet() : new LinkedHashSet<>(filed.in);
        }
    }

    /** The chats in [folder], in the order they were filed, each as {key, name}. */
    static List<String[]> chatsIn(String folder) {
        List<String[]> chats = new ArrayList<>();
        synchronized (ChatFolders.class) {
            for (Map.Entry<String, Filed> chat : asked().chats.entrySet()) {
                if (chat.getValue().in.contains(folder)) chats.add(new String[] {chat.getKey(), chat.getValue().name});
            }
        }
        return chats;
    }

    /** Whether there's an account to keep folders under yet. */
    static boolean ready() {
        synchronized (ChatFolders.class) {
            asked();
            return savedUnder != null;
        }
    }

    /**
     * Makes a folder called [typed] and gives its id, or one of the text keys saying why not: a blank name, one taken
     * already (case aside), {@link #MAX_FOLDERS} there already, or no account yet. Call {@link #isId} on the answer.
     */
    static String create(String typed) {
        String name = clean(typed);
        if (name.isEmpty()) return "chat_folders_name_blank";
        synchronized (ChatFolders.class) {
            Shelf current = asked();
            if (savedUnder == null) return "chat_folders_failed";
            if (taken(current, name, null)) return "chat_folders_name_taken";
            if (current.folders.size() >= MAX_FOLDERS) return "chat_folders_full";
            int next = 1;
            for (Folder folder : current.folders) {
                try {
                    next = Math.max(next, Integer.parseInt(folder.id) + 1);
                } catch (NumberFormatException other) {
                    // A hand-edited id; numbers past it still go up from the others.
                }
            }
            String id = String.valueOf(next);
            current.folders.add(new Folder(id, name));
            save();
            return id;
        }
    }

    /** Whether [answer] from {@link #create} is a folder's id rather than a reason. */
    static boolean isId(String answer) {
        return answer != null && !answer.isEmpty() && answer.chars().allMatch(Character::isDigit);
    }

    /** Renames [id] to [typed]. Null when it's done, else the text key of why not, as for {@link #create}. */
    static String rename(String id, String typed) {
        String name = clean(typed);
        if (name.isEmpty()) return "chat_folders_name_blank";
        synchronized (ChatFolders.class) {
            Shelf current = asked();
            Folder folder = current.folder(id);
            if (folder == null || savedUnder == null) return "chat_folders_failed";
            if (taken(current, name, id)) return "chat_folders_name_taken";
            current.folders.set(current.folders.indexOf(folder), new Folder(id, name));
            save();
        }
        changed();
        return null;
    }

    /** Deletes [id]. Its chats stay in their other folders, and the list shows every chat if it was the one shown. */
    static boolean delete(String id) {
        synchronized (ChatFolders.class) {
            Shelf current = asked();
            Folder folder = current.folder(id);
            if (folder == null) return false;
            current.folders.remove(folder);
            current.chats.values().removeIf(filed -> filed.in.remove(id) && filed.in.isEmpty());
            if (id.equals(current.shown)) current.shown = null;
            save();
        }
        changed();
        return true;
    }

    /** Puts [chat] in [folder], or takes it out. False when nothing changed or there's no account to keep it under. */
    static boolean file(String chat, String name, String folder, boolean in) {
        if (chat == null || chat.isEmpty()) return false;
        synchronized (ChatFolders.class) {
            Shelf current = asked();
            if (savedUnder == null || current.folder(folder) == null) return false;
            Filed filed = current.chats.get(chat);
            if (in) {
                if (filed == null) {
                    filed = new Filed();
                    current.chats.put(chat, filed);
                }
                String clean = clean(name);
                if (!clean.isEmpty()) filed.name = clean;
                if (!filed.in.add(folder)) return false;
            } else {
                if (filed == null || !filed.in.remove(folder)) return false;
                if (filed.in.isEmpty()) current.chats.remove(chat);
            }
            save();
        }
        changed();
        return true;
    }

    /** Shows [folder] in the chat list, or every chat for null. False when nothing changed or the folder isn't there. */
    static boolean show(String folder) {
        synchronized (ChatFolders.class) {
            Shelf current = asked();
            if (savedUnder == null || folder != null && current.folder(folder) == null && ChatTags.folder(folder) == null) return false;
            if (folder == null ? current.shown == null : folder.equals(current.shown)) return false;
            current.shown = folder;
            save();
        }
        changed();
        return true;
    }

    /** The name the top of the chat list shows in the wordmark's place, or null to leave it as it is. */
    static String headerName() {
        if (!Settings.wouldUse(KEY)) return null;
        synchronized (ChatFolders.class) {
            Shelf current = saved();
            if (ChatTags.isFolder(current.shown)) {
                ChatTags.Tag tag = ChatTags.folder(current.shown);
                return tag == null ? null : tag.name;
            }
            Folder folder = current.shown == null ? null : current.folder(current.shown);
            return folder == null ? null : folder.name;
        }
    }

    /**
     * One line for a name: no control or invisible formatting characters, spaces run together, trimmed, and at most
     * {@link #MAX_NAME} characters.
     */
    static String clean(String typed) {
        if (typed == null) return "";
        StringBuilder line = new StringBuilder();
        boolean space = false;
        for (int at = 0; at < typed.length(); ) {
            int point = typed.codePointAt(at);
            at += Character.charCount(point);
            int type = Character.getType(point);
            if (Character.isWhitespace(point) || Character.isSpaceChar(point)) {
                space = line.length() > 0;
                continue;
            }
            if (type == Character.CONTROL || type == Character.FORMAT && point != 0x200d) continue;
            if (space) line.append(' ');
            space = false;
            line.appendCodePoint(point);
        }
        String result = line.toString();
        if (result.codePointCount(0, result.length()) > MAX_NAME) result = result.substring(0, result.offsetByCodePoints(0, MAX_NAME)).trim();
        return result;
    }

    private static boolean taken(Shelf current, String name, String except) {
        String wanted = name.toLowerCase(Locale.ROOT);
        for (Folder folder : current.folders) {
            if (!folder.id.equals(except) && folder.name.toLowerCase(Locale.ROOT).equals(wanted)) return true;
        }
        return false;
    }

    /** The folders for a menu, a tap or settings. Someone acting on a chat asks for the account at once; the pause is for reads. */
    private static Shelf asked() {
        noAccountUntil = 0;
        return saved();
    }

    /** This account's folders. Empty, and not kept, until the account can be told, which is asked at most every RELOAD_MILLIS. */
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

    /** Has each chat list read itself again and each header draw again. Never called holding this class's lock. */
    private static void changed() {
        ChatHiding.refreshLists();
        redrawHeaders();
    }

    private static void redrawHeaders() {
        List<FolderHeader> live;
        synchronized (headers) {
            live = new ArrayList<>(headers);
        }
        if (live.isEmpty()) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            for (FolderHeader header : live) header.invalidateSelf();
        });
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

    // ---- The folder's name at the top of the chat list ----

    /**
     * What Your own home header's call hands back for the wordmark's place, wrapped so a folder's name can stand in for
     * it while that folder shows. The wrapper keeps the size of what it wraps, since the header is measured by then, and
     * draws again as soon as the folder changes. Off, paused or in safe mode at render time, it hands [shown] back as it
     * is. Never throws.
     */
    static Drawable header(Drawable shown, Drawable wordmark) {
        if (shown == null) return null;
        try {
            if (!Settings.wouldUse(KEY)) return shown;
            synchronized (headers) {
                WeakReference<FolderHeader> known = made.get(shown);
                FolderHeader header = known == null ? null : known.get();
                if (header == null) {
                    header = new FolderHeader(shown, wordmark == null ? shown : wordmark);
                    made.put(shown, new WeakReference<>(header));
                    headers.add(header);
                }
                return header;
            }
        } catch (RuntimeException | LinkageError error) {
            Settings.hookFailed(KEY, "Can't put the folder's name at the top", error);
            return shown;
        }
    }

    /**
     * The wordmark's place while folders are on: what Messenger or Your own home header put there, or, while a folder
     * shows, its name in the wordmark's height and colors, at the start of the slot (its end right to left), smaller
     * when it's longer than the slot.
     */
    static final class FolderHeader extends Drawable implements Drawable.Callback {
        final Drawable shown;
        final Drawable wordmark;
        private HomeHeader.TextMark name;
        private String naming;
        /** Whether the name was made with the wordmark's own look, which it reads while it loads, a few times at most. */
        private boolean looked;
        private int samples;
        private boolean sampling;
        private ColorFilter filter;
        private int alpha = 255;
        private final Rect place = new Rect();

        FolderHeader(Drawable shown, Drawable wordmark) {
            this.shown = shown;
            this.wordmark = wordmark;
            shown.setCallback(this);
        }

        @Override public void draw(Canvas canvas) {
            String folder = headerName();
            if (folder == null) {
                shown.draw(canvas);
                return;
            }
            HomeHeader.TextMark mark = mark(folder);
            Rect bounds = getBounds();
            int height = mark.getIntrinsicHeight(), width = mark.getIntrinsicWidth();
            if (height <= 0 || width <= 0 || bounds.height() <= 0) return;
            int across = Math.min(bounds.width(), Math.round(width * bounds.height() / (float) height));
            boolean rightToLeft = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            place.set(rightToLeft ? bounds.right - across : bounds.left, bounds.top, rightToLeft ? bounds.right : bounds.left + across, bounds.bottom);
            mark.setBounds(place);
            mark.draw(canvas);
        }

        /** The name drawn as Your own home header draws words, made again when the folder or the wordmark's look changes. */
        HomeHeader.TextMark mark(String folder) {
            boolean again = name == null || !folder.equals(naming);
            HomeHeader.Look look = null;
            if (again || !looked && samples < HomeHeader.MAX_SAMPLES) {
                samples++;
                sampling = true;
                try {
                    look = HomeHeader.look(wordmark);
                } finally {
                    sampling = false;
                }
                if (look != null && look.colors == null) look = null;
                again |= look != null && !looked;
            }
            if (!again) return name;
            looked = look != null;
            if (look == null) {
                HomeHeader.Look guess = HomeHeader.provisional(wordmark);
                look = guess.colors != null ? guess
                    : new HomeHeader.Look(new int[] {HomeHeader.MESSENGER_BLUE}, HomeHeader.DEFAULT_TOP, HomeHeader.DEFAULT_BOTTOM, 0f);
            }
            int height = shown.getIntrinsicHeight();
            if (height <= 0) height = Math.round(HomeHeader.FALLBACK_HEIGHT_DP * Resources.getSystem().getDisplayMetrics().density);
            int width = shown.getIntrinsicWidth();
            if (width <= 0) width = Math.round(Resources.getSystem().getDisplayMetrics().widthPixels * HomeHeader.MAX_WIDTH_SHARE);
            HomeHeader.TextMark fresh = new HomeHeader.TextMark(folder, height, width, look);
            fresh.centered = HomeHeader.centered();
            fresh.setCallback(this);
            fresh.setAlpha(alpha);
            if (filter != null) fresh.setColorFilter(filter);
            name = fresh;
            naming = folder;
            return fresh;
        }

        @Override protected void onBoundsChange(Rect bounds) {
            shown.setBounds(bounds);
        }

        @Override public boolean onLayoutDirectionChanged(int direction) {
            shown.setLayoutDirection(direction);
            return true;
        }

        @Override public boolean isStateful() { return shown.isStateful(); }

        @Override protected boolean onStateChange(int[] state) { return shown.setState(state); }

        @Override protected boolean onLevelChange(int level) { return shown.setLevel(level); }

        @Override public boolean setVisible(boolean visible, boolean restart) {
            shown.setVisible(visible, restart);
            return super.setVisible(visible, restart);
        }

        @Override public void invalidateDrawable(Drawable who) {
            if (!sampling) invalidateSelf();
        }

        @Override public void scheduleDrawable(Drawable who, Runnable what, long when) {
            scheduleSelf(what, when);
        }

        @Override public void unscheduleDrawable(Drawable who, Runnable what) {
            unscheduleSelf(what);
        }

        @Override public int getIntrinsicWidth() { return shown.getIntrinsicWidth(); }

        @Override public int getIntrinsicHeight() { return shown.getIntrinsicHeight(); }

        @Override public void setAlpha(int alpha) {
            this.alpha = alpha;
            shown.setAlpha(alpha);
            if (name != null) name.setAlpha(alpha);
        }

        @Override public int getAlpha() { return alpha; }

        /** Messenger's dark mode tint reaches the name the way it reaches words in the header. */
        @Override public void setColorFilter(ColorFilter filter) {
            this.filter = filter;
            shown.setColorFilter(filter);
            if (name != null) name.setColorFilter(filter);
        }

        @Override public ColorFilter getColorFilter() { return filter; }

        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
