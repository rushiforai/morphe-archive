/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * File types and search on shared media's Files tab (#103). A row over the list holds a search box
 * and one chip for each kind of file: documents, ebooks, archives, APKs, playlists and the rest.
 *
 * <p>Telegram's servers can't list files by type, so a chip hides the rows of the other types on
 * the phone. The list's adapter answers fewer rows and hands each one the message it stands for,
 * and the tab's own scroll check is told that smaller number, so it keeps loading older files until
 * the screen is full or the chat has no more. The box runs the tab's own search, the one the
 * header's search icon opens, and a chip narrows what that finds the same way.
 *
 * <p>Everything here runs on the main thread. What's picked is kept on the shared media view
 * itself, so it goes away with the screen. Anything that goes wrong puts the stock tab back.
 */
public final class FileTypes {
    /** The key shared media's view keeps its {@link State} under. */
    static final int KEY = 0x48544d54;
    /** Shared media's number for its Files tab. */
    static final int FILES = 1;

    /** The chips, in order. */
    enum Type { ALL, DOCUMENTS, EBOOKS, ARCHIVES, APKS, PLAYLISTS, OTHER }

    private FileTypes() {}

    // ---- Which type a file is ------------------------------------------------------------------

    /**
     * The type of a file called [name] that Telegram says is [mime]. The name's last extension
     * decides, except that a zipped FictionBook (book.fb2.zip) is still an ebook. A name without an
     * extension, or with one that isn't listed, falls back to the mime type.
     */
    static Type type(@Nullable String name, @Nullable String mime) {
        String lower = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        if (lower.endsWith(".fb2.zip")) return Type.EBOOKS;
        int dot = lower.lastIndexOf('.');
        switch (dot < 0 ? "" : lower.substring(dot + 1)) {
            case "pdf": case "doc": case "docx": case "odt": case "txt": case "rtf":
                return Type.DOCUMENTS;
            case "epub": case "mobi": case "azw3": case "fb2": case "djvu":
                return Type.EBOOKS;
            case "zip": case "rar": case "7z": case "tar": case "gz": case "tgz":
                return Type.ARCHIVES;
            case "apk": case "apks": case "xapk":
                return Type.APKS;
            case "m3u": case "m3u8": case "pls":
                return Type.PLAYLISTS;
            default: break;
        }
        String kind = mime == null ? "" : mime.toLowerCase(Locale.ROOT);
        int parameters = kind.indexOf(';');
        switch ((parameters < 0 ? kind : kind.substring(0, parameters)).trim()) {
            case "application/pdf": case "application/msword": case "text/plain":
            case "application/vnd.openxmlformats-officedocument.wordprocessingml.document":
            case "application/vnd.oasis.opendocument.text": case "application/rtf": case "text/rtf":
                return Type.DOCUMENTS;
            case "application/epub+zip": case "application/x-mobipocket-ebook":
            case "application/vnd.amazon.ebook": case "application/vnd.amazon.mobi8-ebook":
            case "application/x-fictionbook+xml": case "application/x-fictionbook":
            case "image/vnd.djvu": case "image/x-djvu":
                return Type.EBOOKS;
            case "application/zip": case "application/x-zip-compressed":
            case "application/vnd.rar": case "application/x-rar-compressed": case "application/x-rar":
            case "application/x-7z-compressed": case "application/x-tar":
            case "application/gzip": case "application/x-gzip":
                return Type.ARCHIVES;
            case "application/vnd.android.package-archive":
                return Type.APKS;
            case "audio/x-mpegurl": case "audio/mpegurl": case "application/x-mpegurl":
            case "application/vnd.apple.mpegurl": case "audio/x-scpls":
                return Type.PLAYLISTS;
            default:
                return Type.OTHER;
        }
    }

    private static Type typeOf(Object message) {
        Object document = message == null ? null : host.documentOf(message);
        return document == null ? Type.OTHER : type(host.nameOf(document), host.mimeOf(document));
    }

    // ---- What each shared media screen shows ---------------------------------------------------

    /** One shared media screen's row and what's picked in it. */
    static final class State {
        /** Whether the switch was on when the screen opened. The row takes room, so it stays that way. */
        boolean on;
        Type type = Type.ALL;
        /** What the box searches for, or "" while it isn't. */
        String text = "";
        /** Whether the tab's search is on because of the box, rather than the header's search icon. */
        boolean searching;
        /** Whether the header's search was open on the last frame. */
        boolean header;
        @Nullable FileTypeRow row;
        final Places loaded = new Places();
        final Places found = new Places();

        State(boolean on) {
            this.on = on;
        }

        boolean narrowed() {
            return on && type != Type.ALL;
        }
    }

    /** Where the messages of one type sit in a list, or in two lists end to end, worked out again when either changes. */
    static final class Places {
        private Type type;
        private final Object[] seen = new Object[8];
        private int[] places = {};
        private int count;

        Places in(Type wanted, @Nullable List<?> one, @Nullable List<?> two) {
            int first = one == null ? 0 : one.size();
            int second = two == null ? 0 : two.size();
            Object[] now = {first, end(one, 0, first), end(one, first / 2, first), end(one, first - 1, first),
                    second, end(two, 0, second), end(two, second / 2, second), end(two, second - 1, second)};
            if (type == wanted && same(now)) return this;
            type = wanted;
            System.arraycopy(now, 0, seen, 0, now.length);
            places = new int[first + second];
            count = 0;
            for (int i = 0; i < first + second; i++) {
                if (typeOf(i < first ? one.get(i) : two.get(i - first)) == wanted) places[count++] = i;
            }
            return this;
        }

        private static Object end(@Nullable List<?> list, int index, int size) {
            return size == 0 ? null : list.get(index);
        }

        private boolean same(Object[] now) {
            // The sizes sit at 0 and 4, boxed, so they compare by value and the messages by identity.
            if (!now[0].equals(seen[0]) || !now[4].equals(seen[4])) return false;
            for (int i = 0; i < now.length; i++) {
                if (i % 4 != 0 && now[i] != seen[i]) return false;
            }
            return true;
        }

        int count() {
            return count;
        }

        int at(int row) {
            return places[row];
        }

        /** The row of the first message of the type at [place] or after it, or the last row. */
        int rowOf(int place) {
            int row = Arrays.binarySearch(places, 0, count, place);
            return Math.max(0, Math.min(row < 0 ? -row - 1 : row, count - 1));
        }
    }

    private static boolean enabled() {
        return Utils.settingsReady() && Settings.FILE_TYPES.get() && PatchFamily.Capability.FILE_TYPES.installed();
    }

    /** What [layout] shows, set up the first time any hook asks. */
    private static State state(Object layout) {
        State known = known(layout);
        if (known != null) return known;
        State made = new State(enabled());
        if (layout instanceof View) ((View) layout).setTag(KEY, made);
        return made;
    }

    @Nullable
    static State known(Object layout) {
        Object held = layout instanceof View ? ((View) layout).getTag(KEY) : null;
        return held instanceof State ? (State) held : null;
    }

    /** Reports [failure] and puts the stock tab back for as long as this screen is open. */
    private static void failed(Object layout, String what, Throwable failure) {
        HookStatus.threw(FamilyNames.SAVE_DOWNLOADS, what, failure);
        State state = known(layout);
        if (state == null || !state.on) return;
        state.on = false;
        if (state.row != null) state.row.setVisibility(View.GONE);
        if (!state.searching) return;
        state.searching = false;
        try {
            host.setSearching(layout, 0, 0);
        } catch (Throwable again) {
            HookStatus.threw(FamilyNames.SAVE_DOWNLOADS, what, again);
        }
    }

    // ---- Injection points ----------------------------------------------------------------------

    /** How much room a tab needs over its list, or 0 for what Telegram gives it. */
    public static int height(Object layout, int tab) {
        if (tab != FILES) return 0;
        try {
            return state(layout).on ? FileTypeRow.height() : 0;
        } catch (Throwable failure) {
            failed(layout, "file types height", failure);
            return 0;
        }
    }

    /** How many rows a file list has while a type is picked, or -1 for Telegram's own count. */
    public static int rows(Object adapter) {
        Object layout = null;
        try {
            if (host.tabOf(adapter) != FILES) return -1;
            layout = host.layoutOf(adapter);
            Places places = narrowed(layout);
            if (places == null) return -1;
            return lead(layout) + places.count() + (host.moreIn(layout) ? 1 : 0);
        } catch (Throwable failure) {
            failed(layout, "file types rows", failure);
            return -1;
        }
    }

    /**
     * The place in Telegram's list that row [row] shows. The row over the matches while newer files
     * aren't loaded, and the one under them while older ones aren't, get a place outside the loaded
     * messages, which Telegram draws as loading.
     */
    public static int place(Object adapter, int row) {
        Object layout = null;
        try {
            if (host.tabOf(adapter) != FILES) return row;
            layout = host.layoutOf(adapter);
            Places places = narrowed(layout);
            if (places == null) return row;
            int match = row - lead(layout);
            if (match < 0) return 0;
            int start = host.startOf(layout);
            return start + (match < places.count() ? places.at(match) : host.messagesOf(layout).size());
        } catch (Throwable failure) {
            failed(layout, "file types row", failure);
            return row;
        }
    }

    /**
     * How many files the tab's scroll check counts as loaded, in place of [stock]. It loads the next
     * page when the last visible row comes within a few of that, so counting only the matches keeps
     * it loading until they fill the screen or the chat runs out.
     */
    public static int loaded(Object layout, Object page, int stock) {
        try {
            State state = known(layout);
            if (state == null || !state.narrowed() || host.typeOf(page) != FILES) return stock;
            Places places = narrowed(layout);
            if (places == null) return stock;
            // The list is in the middle of a layout here, so the empty view waits for the next message.
            if (places.count() == 0 && !host.moreIn(layout) && page instanceof View) ((View) page).post(() -> settle(layout));
            return lead(layout) + places.count();
        } catch (Throwable failure) {
            failed(layout, "file types paging", failure);
            return stock;
        }
    }

    /**
     * Asked each time Telegram sets a page up for its tab. Puts the row on the Files page and takes
     * it off a page that turned into another tab. Answers 1 when the page has to go without the date
     * scroller, which works in places in the whole list.
     */
    public static int shown(Object layout, Object page) {
        try {
            State state = state(layout);
            if (!state.on || !(page instanceof ViewGroup)) return 0;
            HookStatus.invoked(FamilyNames.SAVE_DOWNLOADS);
            FileTypeRow row = state.row;
            if (host.typeOf(page) != FILES) {
                if (row != null && row.getParent() == page) row.setVisibility(View.GONE);
                return 0;
            }
            if (row == null) {
                row = state.row = new FileTypeRow(((View) page).getContext(), new Picks(layout, state));
                HookStatus.counted(FamilyNames.SAVE_DOWNLOADS, "file types shown");
            }
            if (row.getParent() != page) {
                if (row.getParent() instanceof ViewGroup) ((ViewGroup) row.getParent()).removeView(row);
                ((ViewGroup) page).addView(row, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FileTypeRow.height()));
            }
            row.setVisibility(View.VISIBLE);
            return state.narrowed() ? 1 : 0;
        } catch (Throwable failure) {
            failed(layout, "file types row", failure);
            return 0;
        }
    }

    /**
     * Asked as Telegram starts switching page [index] to its tab. A search from the box belongs to
     * the Files tab, so it ends when another tab comes up.
     */
    public static void leaving(Object layout, int index) {
        try {
            State state = known(layout);
            if (state == null || !state.searching) return;
            Object[] pages = host.pagesOf(layout);
            if (pages == null || index < 0 || index >= pages.length || pages[index] == null || host.typeOf(pages[index]) == FILES) return;
            if (state.row != null) state.row.clear();
            stop(layout, state, index != 0);
        } catch (Throwable failure) {
            failed(layout, "file types tab", failure);
        }
    }

    /** The row to scroll page [index] back to, for the message Telegram keeps in place at [place] in its own list. */
    public static int restored(Object layout, int index, int place) {
        try {
            State state = known(layout);
            if (state == null || !state.narrowed()) return place;
            Object[] pages = host.pagesOf(layout);
            if (pages == null || index < 0 || index >= pages.length || host.typeOf(pages[index]) != FILES) return place;
            Places places = narrowed(layout);
            return places == null ? place : lead(layout) + places.rowOf(place - host.startOf(layout));
        } catch (Throwable failure) {
            failed(layout, "file types scroll", failure);
            return place;
        }
    }

    /** How many of a search's results are of the picked type, or -1 for Telegram's own count. */
    public static int found(Object adapter) {
        Object layout = null;
        try {
            if (host.searchTabOf(adapter) != FILES) return -1;
            layout = host.searchLayoutOf(adapter);
            Places places = narrowedSearch(layout, adapter);
            return places == null ? -1 : places.count();
        } catch (Throwable failure) {
            failed(layout, "file types results", failure);
            return -1;
        }
    }

    /** The place in Telegram's results that row [row] shows. */
    public static int foundAt(Object adapter, int row) {
        Object layout = null;
        try {
            if (host.searchTabOf(adapter) != FILES) return row;
            layout = host.searchLayoutOf(adapter);
            Places places = narrowedSearch(layout, adapter);
            return places == null || row < 0 || row >= places.count() ? row : places.at(row);
        } catch (Throwable failure) {
            failed(layout, "file types result", failure);
            return row;
        }
    }

    /**
     * What Select all may pick on [tab] out of its [messages]: on the Files tab only what's listed,
     * the search's results while one is up and the picked type's files.
     */
    @Nullable
    static ArrayList<Object> only(Object layout, int tab, @Nullable ArrayList<Object> messages) {
        State state = known(layout);
        if (tab != FILES || state == null || !state.on || messages == null) return messages;
        ArrayList<Object> listed = messages;
        if (host.isFinding(layout)) {
            Object adapter = searchAdapter(layout);
            if (adapter == null) return messages;
            listed = new ArrayList<>(host.localOf(adapter));
            listed.addAll(host.serverOf(adapter));
        }
        if (state.type == Type.ALL) return listed;
        ArrayList<Object> narrowed = new ArrayList<>();
        for (Object message : listed) {
            if (typeOf(message) == state.type) narrowed.add(message);
        }
        return narrowed;
    }

    // ---- The list ------------------------------------------------------------------------------

    /** Where the picked type's files sit in the tab's list, or null while Telegram's own rows are right. */
    @Nullable
    private static Places narrowed(Object layout) {
        State state = known(layout);
        if (state == null || !state.narrowed()) return null;
        List<?> messages = host.messagesOf(layout);
        return messages == null || messages.isEmpty() ? null : state.loaded.in(state.type, messages, null);
    }

    @Nullable
    private static Places narrowedSearch(Object layout, Object adapter) {
        State state = known(layout);
        return state == null || !state.narrowed() ? null : state.found.in(state.type, host.localOf(adapter), host.serverOf(adapter));
    }

    /** One loading row on top while the list starts partway down the chat, so scrolling up loads the newer files. */
    private static int lead(Object layout) {
        return host.startOf(layout) > 0 ? 1 : 0;
    }

    @Nullable
    private static Object searchAdapter(Object layout) {
        Object[] all = host.searchAdaptersOf(layout);
        if (all == null) return null;
        for (Object adapter : all) {
            if (adapter != null && host.searchTabOf(adapter) == FILES) return adapter;
        }
        return null;
    }

    /** The page on screen, if it's on the Files tab. */
    @Nullable
    private static Object filesPage(Object layout) {
        Object[] pages = host.pagesOf(layout);
        return pages != null && pages.length > 0 && pages[0] != null && host.typeOf(pages[0]) == FILES ? pages[0] : null;
    }

    /** Ends the box's search, and with [redraw] puts the page on screen back on its own list. */
    private static void stop(Object layout, State state, boolean redraw) {
        state.searching = false;
        state.text = "";
        host.setSearching(layout, 0, 0);
        Object adapter = searchAdapter(layout);
        if (adapter != null) host.search(adapter, null);
        if (redraw && filesPage(layout) != null) host.refresh(layout);
    }

    /** Says so in place of the loading animation once nothing of the picked type is there and nothing more is coming. */
    private static void settle(Object layout) {
        try {
            State state = known(layout);
            Object page = filesPage(layout);
            if (state == null || !state.on || page == null) return;
            if (host.isFinding(layout)) {
                Object adapter = searchAdapter(layout);
                if (adapter == null || host.busyIn(adapter) != 0) return;
                Places places = narrowedSearch(layout, adapter);
                if ((places == null ? host.localOf(adapter).size() + host.serverOf(adapter).size() : places.count()) != 0) return;
            } else {
                Places places = narrowed(layout);
                if (places == null || places.count() != 0 || host.moreIn(layout)) return;
            }
            View empty = host.emptyOf(page);
            if (empty == null) return;
            List<TextView> lines = FileTypeRow.texts(empty);
            if (!lines.isEmpty()) lines.get(0).setText(L10n.t("No files found"));
            if (lines.size() > 1) lines.get(1).setText("");
            host.settled(empty);
        } catch (Throwable failure) {
            failed(layout, "file types empty list", failure);
        }
    }

    /** What the row's chips and box do. */
    private static final class Picks implements FileTypeRow.Owner {
        private final Object layout;
        private final State state;

        Picks(Object layout, State state) {
            this.layout = layout;
            this.state = state;
        }

        @Override public void picked(Type type) {
            try {
                Object page = filesPage(layout);
                if (!state.on || page == null || type == state.type) return;
                state.type = type;
                state.row.show(type);
                // Telegram's own refresh runs the header's text through the search again, so a search only redraws.
                if (!host.isFinding(layout)) host.refresh(layout);
                View list = host.listOf(page);
                if (list != null) {
                    host.redraw(list);
                    host.top(list);
                }
                settle(layout);
                HookStatus.counted(FamilyNames.SAVE_DOWNLOADS, "file type picked");
            } catch (Throwable failure) {
                failed(layout, "file types pick", failure);
            }
        }

        @Override public void typed(String typed) {
            try {
                String text = typed.trim();
                if (!state.on || text.equals(state.text)) return;
                if (text.isEmpty()) {
                    stop(layout, state, true);
                    return;
                }
                Object adapter = searchAdapter(layout);
                if (adapter == null || filesPage(layout) == null) return;
                state.text = text;
                if (!state.searching) {
                    // The tab's search answers only while Telegram's own two flags say one is on.
                    state.searching = true;
                    host.setSearching(layout, 1, 1);
                    host.refresh(layout);
                    HookStatus.counted(FamilyNames.SAVE_DOWNLOADS, "file search used");
                }
                host.search(adapter, text);
            } catch (Throwable failure) {
                failed(layout, "file types search", failure);
            }
        }

        /** Keeps the row under the tabs, and out of the way of the header's own search. */
        @Override public void frame(FileTypeRow row) {
            try {
                Object page = row.getParent();
                View list = page == null ? null : host.listOf(page);
                if (list == null || !state.on) return;
                row.place(list.getTop() + list.getTranslationY() + list.getPaddingTop() - FileTypeRow.height());
                View empty = host.emptyOf(page);
                row.paint(empty == null ? list : empty, (View) page);
                View field = host.headerSearchOf(layout);
                boolean open = field != null && field.isShown();
                if (open == state.header) return;
                state.header = open;
                row.enable(!open);
                if (open && state.searching) row.post(this::handOver);
            } catch (Throwable failure) {
                failed(layout, "file types frame", failure);
            }
        }

        /** The header's search opened over the box's. Both use the same results, so the box lets go of them. */
        private void handOver() {
            try {
                if (!state.searching) return;
                state.row.clear();
                stop(layout, state, false);
                host.setSearching(layout, 1, 0);
                if (filesPage(layout) != null) host.refresh(layout);
            } catch (Throwable failure) {
                failed(layout, "file types header search", failure);
            }
        }
    }

    // ---- Telegram's side -----------------------------------------------------------------------

    /** Telegram's shared media, through the stubs below; tests swap it. */
    interface Host {
        int tabOf(Object adapter);
        Object layoutOf(Object adapter);
        List<?> messagesOf(Object layout);
        int startOf(Object layout);
        boolean moreIn(Object layout);
        Object documentOf(Object message);
        String nameOf(Object document);
        String mimeOf(Object document);
        Object[] pagesOf(Object layout);
        int typeOf(Object page);
        View listOf(Object page);
        View emptyOf(Object page);
        void settled(View empty);
        void redraw(View list);
        void top(View list);
        void refresh(Object layout);
        boolean isFinding(Object layout);
        void setSearching(Object layout, int open, int typed);
        View headerSearchOf(Object layout);
        Object[] searchAdaptersOf(Object layout);
        int searchTabOf(Object adapter);
        Object searchLayoutOf(Object adapter);
        List<?> localOf(Object adapter);
        List<?> serverOf(Object adapter);
        int busyIn(Object adapter);
        void search(Object adapter, @Nullable String text);
    }

    static final Host TELEGRAM = new Host() {
        @Override public int tabOf(Object adapter) { return listTab(adapter); }
        @Override public Object layoutOf(Object adapter) { return listLayout(adapter); }
        @Override public List<?> messagesOf(Object layout) { return messages(layout, FILES); }
        @Override public int startOf(Object layout) { return start(layout, FILES); }
        @Override public boolean moreIn(Object layout) { return more(layout, FILES); }
        @Override public Object documentOf(Object message) { return document(message); }
        @Override public String nameOf(Object document) { return fileName(document); }
        @Override public String mimeOf(Object document) { return mime(document); }
        @Override public Object[] pagesOf(Object layout) { return pages(layout); }
        @Override public int typeOf(Object page) { return pageTab(page); }
        @Override public View listOf(Object page) { return pageList(page); }
        @Override public View emptyOf(Object page) { return pageEmpty(page); }
        @Override public void settled(View empty) { stopLoading(empty); }
        @Override public void redraw(View list) { notifyList(list); }
        @Override public void top(View list) { scrollToTop(list); }
        @Override public void refresh(Object layout) { switchMode(layout); }
        @Override public boolean isFinding(Object layout) { return finding(layout); }
        @Override public void setSearching(Object layout, int open, int typed) { setFinding(layout, open, typed); }
        @Override public View headerSearchOf(Object layout) { return headerSearch(layout); }
        @Override public Object[] searchAdaptersOf(Object layout) { return searches(layout); }
        @Override public int searchTabOf(Object adapter) { return resultsTab(adapter); }
        @Override public Object searchLayoutOf(Object adapter) { return resultsLayout(adapter); }
        @Override public List<?> localOf(Object adapter) { return localResults(adapter); }
        @Override public List<?> serverOf(Object adapter) { return serverResults(adapter); }
        @Override public int busyIn(Object adapter) { return resultsPending(adapter); }
        @Override public void search(Object adapter, @Nullable String text) { runSearch(adapter, text); }
    };

    static Host host = TELEGRAM;

    // Filled in by the patch with this build's shared media screen.

    /** The tab a file list's adapter is for: files, voice messages or music. */
    public static int listTab(Object adapter) { return -1; }

    public static Object listLayout(Object adapter) { return null; }

    /** The messages [tab] has loaded, newest first. */
    public static ArrayList<Object> messages(Object layout, int tab) { return null; }

    /** How many newer messages [tab]'s list starts after, more than 0 once the date scroller jumped. */
    public static int start(Object layout, int tab) { return 0; }

    /** Whether the chat has older messages for [tab] that aren't loaded. */
    public static boolean more(Object layout, int tab) { return false; }

    public static Object document(Object message) { return null; }

    public static String fileName(Object document) { return null; }

    public static String mime(Object document) { return null; }

    /** Shared media's two pages: the one on screen, then the one that slides in. */
    public static Object[] pages(Object layout) { return null; }

    public static int pageTab(Object page) { return -1; }

    public static View pageList(Object page) { return null; }

    /** The view a page shows in place of an empty list, its loading animation included. */
    public static View pageEmpty(Object page) { return null; }

    public static void stopLoading(Object empty) {}

    public static void notifyList(Object list) {}

    public static void scrollToTop(Object list) {}

    /** Runs Telegram's own setup of the page on screen for its tab. */
    public static void switchMode(Object layout) {}

    /** Whether the tabs show a search's results: one is open and something was typed. */
    public static boolean finding(Object layout) { return false; }

    public static void setFinding(Object layout, int open, int typed) {}

    /** The header's search field, or null on a screen without one. */
    public static View headerSearch(Object layout) { return null; }

    /** The search results' adapters, one each for files, links and music. */
    public static Object[] searches(Object layout) { return null; }

    public static int resultsTab(Object adapter) { return -1; }

    public static Object resultsLayout(Object adapter) { return null; }

    public static ArrayList<Object> localResults(Object adapter) { return null; }

    public static ArrayList<Object> serverResults(Object adapter) { return null; }

    /** How many of a search's two halves haven't answered yet. */
    public static int resultsPending(Object adapter) { return 0; }

    /** Runs the tab's own search for [text], or clears it for null. */
    public static void runSearch(Object adapter, String text) {}
}
