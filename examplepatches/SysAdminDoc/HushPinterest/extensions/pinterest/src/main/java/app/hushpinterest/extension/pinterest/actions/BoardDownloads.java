/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.HushDialogs;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Download board: a row in a board's own menu that saves that board's pins.
 *
 * <p>The pins come from the lists {@code FeedFilter} already sees. A list whose pins nearly all
 * name one board is a page of that board, so its pins are kept here under that board's id, in
 * memory only, for a few boards and a bounded number of pins each. A kept pin is only its id, the
 * media resolved from it and its Save list entry (title and checked source link), never
 * Pinterest's model, so a full set of boards doesn't hold every
 * one of those models, and all they reach, in memory. {@link BoardLoader} scrolls the board to its
 * end first, so the pages the person hasn't seen yet load too, and the choices say when only part of
 * the board did. A section's pins are a list of their own, which Pinterest loads once the section is
 * opened, and they're kept under the same board. Each pin goes through {@link PinDownloads}, the
 * path the grid selection uses, one batch at a time.
 */
public final class BoardDownloads {
    private BoardDownloads() {}

    /** How many boards keep their loaded pins. The least recently used one goes first. */
    static final int BOARDS = 4;

    /**
     * How many loaded pins one board keeps, in the order Pinterest loaded them. A kept pin is about
     * 600 bytes: its id, its media's address and size, and its title and link.
     */
    static final int PINS = 5000;

    /** How many loaded pins all the boards keep together, about 6 MB of them. */
    static final int ALL_PINS = 2 * PINS;

    /** A list belongs to a board when at least this share of its pins, in tenths, names it. */
    private static final int SHARE_IN_TENTHS = 9;

    /** A kept pin: the media resolved from it, and its entry for Save list. */
    private static final class Kept {
        final PinMedia.Resolution media;
        final PinManifest.Entry entry;

        Kept(PinMedia.Resolution media, PinManifest.Entry entry) {
            this.media = media;
            this.entry = entry;
        }
    }

    private static final LinkedHashMap<String, LinkedHashMap<String, Kept>> LOADED =
            new LinkedHashMap<String, LinkedHashMap<String, Kept>>(8, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, LinkedHashMap<String, Kept>> eldest) {
                    return size() > BOARDS;
                }
            };

    /** What Pinterest calls the boards last loaded or opened, for Board folders. */
    private static final LinkedHashMap<String, String> TITLES = new LinkedHashMap<String, String>(8, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > 2 * BOARDS;
        }
    };

    /** Rewritten by the patch to read the rows of Pinterest's menu model. */
    private static List<?> menuItems(Object menu) { return null; }

    /** Rewritten to read the menu's row handler, a Kotlin Function1 taking the row's index. */
    private static Object menuHandler(Object menu) { return null; }

    /** Rewritten to build a menu with the same label, the given rows and the given handler. */
    private static Object menuCopy(Object menu, List<?> items, Object handler) { return null; }

    /**
     * Rewritten to build a row like Pinterest's own: the title resource with [text] put in it, at
     * [index], in the text size of Pinterest's row [like] when it's one.
     */
    private static Object menuRow(Object like, int title, int index, String text) { return null; }

    /** Rewritten to answer Pinterest's own "%1$s" string resource, which the row's title fills in. */
    private static int titleResource() { return 0; }

    /** Rewritten to read the board id the board screen was opened with. */
    private static String boardId(Object screen) { return null; }

    /** Rewritten to post Pinterest's own event that closes an open menu sheet. */
    private static void dismissMenu(Object screen) {}

    /** Rewritten to post the same event on the board page's own event bus. */
    private static void dismissPage(Object bus) {}

    /** The board the board page's menu is being built for, read from the event that opens it, or null. Main thread only. */
    private static String opening;

    /** How many pins Pinterest says that board has, or 0. */
    private static int openingPins;

    /** The menu row: its own switch, and Download pins on too, since every pin goes through it. */
    static boolean active() {
        return PinDownloads.active() && PatchFamily.Capability.BOARD_MENU.installed() && Settings.DOWNLOAD_BOARD.get();
    }

    /**
     * Keeping loaded pins needs only this switch, so pins a board loaded before Download pins was
     * turned on are there once it is.
     */
    static boolean keeping() {
        return Utils.settingsReady() && PatchFamily.Capability.BOARD_PINS.installed() && Settings.DOWNLOAD_BOARD.get();
    }

    /**
     * Injected right after a board screen builds its menu. Hands back the same menu, or a copy with
     * rows of ours at the end, Download board and then Shuffle, each at an index no row of
     * Pinterest's uses. The copy's handler takes those indexes itself and passes every other one to
     * Pinterest's handler unchanged. Shuffle comes only once the board has pins on screen to move.
     */
    public static Object menu(Object menu, Object screen) {
        HookStatus.invoked(FamilyNames.DOWNLOAD_BOARD);
        boolean download = active();
        boolean shuffle = BoardShuffle.active();
        if (menu == null || !download && !shuffle) return menu;
        try {
            String board = boardId(screen);
            if (!PinMedia.isNumericId(board)) return menu;
            WeakReference<Object> owner = new WeakReference<>(screen);
            Object list = shuffle ? BoardShuffle.list(screen, board) : null;
            return add(menu, board, download ? () -> chosen(owner.get(), board) : null, list, false, () -> close(owner.get()),
                    "board menu");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "add board menu row", failure);
            return menu;
        }
    }

    /**
     * Injected where the board page reads the board its menu is for, right before it builds that
     * menu: the page your own boards open on from your profile, whose menu has Edit board and Merge
     * boards and no presenter of its own. Keeps the board's id and pin count for {@link #pageMenu}.
     */
    public static void pageBoard(Object board) {
        opening = null;
        openingPins = 0;
        if (board == null || !active() && !BoardShuffle.active()) return;
        try {
            Object id = PinMedia.field(board, "id");
            if (!(id instanceof String) || !PinMedia.isNumericId((String) id)) return;
            Object count = PinMedia.field(board, "pin_count");
            openingPins = count instanceof Integer && (Integer) count > 0 ? (Integer) count : 0;
            opening = (String) id;
            titled(opening, PinMedia.field(board, "name"));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "read the board page's board", failure);
        }
    }

    /**
     * Injected right after the board page builds its menu. Adds the rows {@link #menu} adds, for the
     * board {@link #pageBoard} just read; a row's tap closes the menu through the page's event [bus].
     * Shuffle finds the board's list through the board's grid on screen, since the page keeps it
     * out of reach. Its row comes whenever its switch is on, like Download board's: when the list
     * isn't found yet, a tap looks again.
     */
    public static Object pageMenu(Object menu, Object bus) {
        HookStatus.invoked(FamilyNames.DOWNLOAD_BOARD);
        String board = opening;
        int printed = openingPins;
        opening = null;
        boolean download = active();
        boolean shuffle = BoardShuffle.active();
        if (menu == null || board == null || !download && !shuffle) return menu;
        try {
            WeakReference<Object> events = new WeakReference<>(bus);
            Runnable close = () -> closePage(events.get());
            Object list = shuffle ? BoardShuffle.shown(board) : null;
            Runnable save = () -> {
                close.run();
                start(board, printed);
            };
            return add(menu, board, download ? save : null, list, shuffle, close, "board page menu");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "add board page menu row", failure);
            return menu;
        }
    }

    /**
     * A copy of [menu] with rows of ours at the end, Download board running [save] when there's one
     * and Shuffle for [list] when there's one, or [always], each at an index no row of Pinterest's
     * uses and in the text size of Pinterest's last row. The copy's handler takes those indexes
     * itself and passes every other one to Pinterest's handler unchanged. [menu] itself when nothing
     * could be added. [where] names the menu in the counts.
     */
    private static Object add(Object menu, String board, Runnable save, Object list, boolean always, Runnable close, String where) {
        List<?> items = menuItems(menu);
        Object handler = menuHandler(menu);
        int title = title();
        if (items == null || items.isEmpty() || handler == null || title == 0) return menu;
        List<Object> rows = new ArrayList<>(items);
        Object like = items.get(items.size() - 1);
        Map<Integer, Runnable> ours = new HashMap<>();
        boolean saving = save != null && row(rows, ours, like, title, L10n.t("Download board"), save);
        WeakReference<Object> pins = new WeakReference<>(list);
        String mix = list != null ? BoardShuffle.label(list) : always ? L10n.t("Shuffle") : null;
        boolean mixing = mix != null && row(rows, ours, like, title, mix, () -> {
            close.run();
            if (always) BoardShuffle.pageChosen(pins.get(), board);
            else BoardShuffle.chosen(pins.get(), board);
        });
        Object routed = ours.isEmpty() ? null : route(handler, ours);
        if (routed == null) return menu;
        Object copy = menuCopy(menu, rows, routed);
        if (copy == null) return menu;
        if (saving) HookStatus.counted(FamilyNames.DOWNLOAD_BOARD, "download row added to " + where);
        if (mixing) HookStatus.counted(FamilyNames.DOWNLOAD_BOARD, "shuffle row added to " + where);
        return copy;
    }

    /** Adds a row like [like] reading [text] at the menu's next index, whose tap runs [action]. False when it can't be built. */
    private static boolean row(List<Object> rows, Map<Integer, Runnable> ours, Object like, int title, String text, Runnable action) {
        int index = rows.size();
        Object row = menuRow(like, title, index, text);
        if (row == null) return false;
        rows.add(row);
        ours.put(index, action);
        return true;
    }

    /**
     * Called by {@code FeedFilter} with each list Pinterest builds, after its own filtering. Keeps
     * the pins of a list that's a page of one board. Turning the switch off, or pausing, forgets
     * everything kept. Never changes the list and never throws, so the feed is filtered the same
     * way with or without it. Returns whether it kept any.
     */
    public static boolean record(List<?> items) {
        try {
            if (!PatchFamily.Capability.BOARD_PINS.installed()) return false;
            HookStatus.invoked(FamilyNames.DOWNLOAD_BOARD);
            if (!keeping()) {
                forget();
                return false;
            }
            if (items == null || items.isEmpty()) return false;
            Map<String, Integer> counts = new HashMap<>();
            int pins = 0;
            for (Object item : items) {
                String board = PinMedia.id(item) == null ? null : boardOf(item);
                if (board == null) continue;
                pins++;
                Integer seen = counts.get(board);
                counts.put(board, seen == null ? 1 : seen + 1);
            }
            String board = null;
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                if (entry.getValue() * 10 >= pins * SHARE_IN_TENTHS) board = entry.getKey();
            }
            if (board == null) return false;
            boolean kept = false;
            synchronized (LOADED) {
                LinkedHashMap<String, Kept> loaded = LOADED.get(board);
                if (loaded == null) {
                    loaded = new LinkedHashMap<>();
                    LOADED.put(board, loaded);
                }
                for (Object item : items) {
                    String id = PinMedia.id(item);
                    if (id == null || !board.equals(boardOf(item))) continue;
                    if (!TITLES.containsKey(board)) titled(board, PinMedia.field(PinMedia.field(item, "board"), "name"));
                    if (loaded.containsKey(id) || loaded.size() < PINS) {
                        // PinDownloads takes the resolved media in place of the pin.
                        PinMedia.Resolution media = PinMedia.resolve(item);
                        PinManifest.Entry entry = PinManifest.entry(item);
                        if (media == null || entry == null) continue;
                        loaded.put(id, new Kept(media, entry));
                        kept = true;
                    }
                }
                trim(loaded);
            }
            return kept;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "record loaded board pins", failure);
            return false;
        }
    }

    /** Lets the least recently used boards go until all of them together fit, but never [newest]. */
    private static void trim(Map<String, Kept> newest) {
        int all = 0;
        for (Map<String, Kept> board : LOADED.values()) all += board.size();
        Iterator<LinkedHashMap<String, Kept>> oldest = LOADED.values().iterator();
        while (all > ALL_PINS) {
            Map<String, Kept> board = oldest.next();
            if (board == newest) return;
            all -= board.size();
            oldest.remove();
        }
    }

    /** How many pins are kept for [board]. */
    static int count(String board) {
        synchronized (LOADED) {
            LinkedHashMap<String, Kept> loaded = board == null ? null : LOADED.get(board);
            return loaded == null ? 0 : loaded.size();
        }
    }

    /** Whether the pin [id] is kept for [board]. */
    static boolean holds(String board, String id) {
        synchronized (LOADED) {
            LinkedHashMap<String, Kept> loaded = board == null || id == null ? null : LOADED.get(board);
            return loaded != null && loaded.containsKey(id);
        }
    }

    /** The pins kept for [board], oldest first, as their resolved media. */
    static List<Object> loaded(String board) {
        List<Object> pins = new ArrayList<>();
        synchronized (LOADED) {
            LinkedHashMap<String, Kept> loaded = board == null ? null : LOADED.get(board);
            if (loaded != null) for (Kept pin : loaded.values()) pins.add(pin.media);
        }
        return pins;
    }

    /** Save list's entries for the pins kept for [board] that [filter] shows, oldest first. */
    static List<PinManifest.Entry> listed(String board, GridDownloads.Filter filter) {
        List<PinManifest.Entry> entries = new ArrayList<>();
        synchronized (LOADED) {
            LinkedHashMap<String, Kept> loaded = board == null ? null : LOADED.get(board);
            if (loaded != null) for (Kept pin : loaded.values()) {
                if (filter.shows(PinMedia.kind(pin.media))) entries.add(pin.entry);
            }
        }
        return entries;
    }

    static void forget() {
        synchronized (LOADED) {
            LOADED.clear();
            TITLES.clear();
        }
    }

    /** Keeps what Pinterest calls [board], when [title] says. */
    private static void titled(String board, Object title) {
        if (!(title instanceof String) || ((String) title).trim().isEmpty()) return;
        synchronized (LOADED) {
            TITLES.put(board, (String) title);
        }
    }

    /** What Pinterest calls [board], or null when nothing has said. */
    private static String titleOf(String board) {
        synchronized (LOADED) {
            return TITLES.get(board);
        }
    }

    /** The id of the board a pin names, or null when it names none. */
    static String boardOf(Object pin) {
        Object id = PinMedia.field(PinMedia.field(pin, "board"), "id");
        return id instanceof String && PinMedia.isNumericId((String) id) ? (String) id : null;
    }

    /** The title resource, but only while it still reads "%1$s", so the row shows exactly its own text. */
    private static int title() {
        int id = titleResource();
        Context context = Utils.getContext();
        if (id == 0 || context == null) return 0;
        try {
            return "%1$s".equals(context.getString(id)) ? id : 0;
        } catch (RuntimeException missing) {
            return 0;
        }
    }

    /**
     * Pinterest's handler behind a Function1 of the same interface: each index in [ours] runs its
     * action, any other row goes to Pinterest's handler as it was. Null when the handler isn't a
     * Function1.
     */
    static Object route(Object handler, Map<Integer, Runnable> ours) {
        Class<?> face = function1(handler.getClass());
        if (face == null) return null;
        Object unit = unit(face.getClassLoader());
        return Proxy.newProxyInstance(face.getClassLoader(), new Class<?>[]{face}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    default: return "Board menu row handler";
                }
            }
            Runnable chosen = args != null && args.length == 1 && args[0] instanceof Integer ? ours.get(args[0]) : null;
            if (chosen != null) {
                chosen.run();
                return unit;
            }
            try {
                return method.invoke(handler, args);
            } catch (InvocationTargetException thrown) {
                throw thrown.getCause();
            }
        });
    }

    /** Kotlin's Function1 among [type]'s interfaces and its ancestors', found by its kept name. */
    private static Class<?> function1(Class<?> type) {
        for (Class<?> at = type; at != null; at = at.getSuperclass()) {
            for (Class<?> face : at.getInterfaces()) {
                if (face.getName().equals("kotlin.jvm.functions.Function1")) return face;
            }
        }
        return null;
    }

    /**
     * Kotlin's Unit, read from its one static field of its own type, whatever that field is called.
     * The name is built at run time on purpose: R8 keeps any class a Class.forName literal names,
     * and a literal here copied the stdlib's Unit into the extension, on top of Pinterest's own.
     */
    private static Object unit(ClassLoader loader) {
        try {
            Class<?> type = Class.forName(String.join(".", "kotlin", "Unit"), false, loader);
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == type) {
                    field.setAccessible(true);
                    return field.get(null);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException absent) {
            // The caller drops what a row handler answers; null is what it gets then.
        }
        return null;
    }

    /** How many pins Pinterest says [board] has, or 0 when that can't be read. */
    static int printed(Object screen, String board) {
        Object count = read(screen, board, "pin_count", value -> value instanceof Integer && (Integer) value > 0);
        // Without its count, loading goes by the list's end alone.
        return count == null ? 0 : (Integer) count;
    }

    /**
     * What Pinterest's model of [board] has under the JSON name [json], when it's [wanted], else null.
     * The board's screen keeps that model, found by its id and the JSON name, since the field it's in
     * is renamed in every build.
     */
    private static Object read(Object screen, String board, String json, Predicate<Object> wanted) {
        for (Class<?> at = screen == null ? null : screen.getClass(); at != null; at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    Object model = field.get(screen);
                    if (model == null || model instanceof View || model instanceof Context) continue;
                    if (!board.equals(PinMedia.field(model, "id"))) continue;
                    Object value = PinMedia.field(model, json);
                    if (wanted.test(value)) return value;
                } catch (ReflectiveOperationException | RuntimeException unreadable) {
                    // Not the board, then.
                }
            }
        }
        return null;
    }

    /** Closes the menu sheet [screen] opened, the way Pinterest's own rows close it. */
    private static void close(Object screen) {
        try {
            if (screen != null) dismissMenu(screen);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "close board menu", failure);
        }
    }

    /** Closes the board page's menu sheet through its event [bus]. */
    private static void closePage(Object bus) {
        try {
            if (bus != null) dismissPage(bus);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "close board page menu", failure);
        }
    }

    private static void chosen(Object screen, String board) {
        close(screen);
        // The open screen's own name for the board beats the one its pins came with.
        titled(board, read(screen, board, "name", String.class::isInstance));
        start(board, printed(screen, board));
    }

    /**
     * Loads the rest of [board], which Pinterest says has [printed] pins (0 when that isn't known),
     * then offers what's kept for it.
     */
    static boolean start(String board, int printed) {
        if (!active() || BoardLoader.running()) return false;
        try {
            Activity activity = Utils.getActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
            if (GridDownloads.running()) {
                Utils.showToastLong(L10n.t("A pin selection is still being saved."));
                return false;
            }
            WeakReference<Activity> host = new WeakReference<>(activity);
            BoardLoader.End end = BoardLoader.begin(activity, board, printed, how -> choose(host.get(), board, printed, how));
            return end == null || choose(activity, board, printed, end);
        } catch (Throwable failure) {
            failed(failure);
            return false;
        }
    }

    /** Offers every pin kept for [board] that Download history doesn't already have, by kind, then queues the choice. */
    private static boolean choose(Activity activity, String board, int printed, BoardLoader.End end) {
        try {
            if (!active() || activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
            List<Object> pins = loaded(board);
            if (pins.isEmpty()) {
                Utils.showToastLong(L10n.t("No pins loaded from this board. Open it again and try once more."));
                return false;
            }
            String note = note(end, pins.size(), printed);
            Context app = activity.getApplicationContext();
            WeakReference<Activity> host = new WeakReference<>(activity);
            // Download history is read from disk, so it's read off the main thread.
            boolean scheduled = Utils.runOnBackgroundThread(() -> {
                Set<String> history = DownloadLedger.downloadedPinIds(app);
                Utils.runOnMainThread(() -> offer(host.get(), board, pins, history, note));
            });
            if (!scheduled) failed(new IllegalStateException("Worker unavailable"));
            return scheduled;
        } catch (Throwable failure) {
            failed(failure);
            return false;
        }
    }

    /** How much of the board the [count] pins kept for it are, of the [printed] Pinterest says it has. */
    private static String note(BoardLoader.End end, int count, int printed) {
        switch (end) {
            case WHOLE:
                return L10n.quantity(count, "The one pin Pinterest lists for this board is included.",
                        "All %1$d pins Pinterest lists for this board are included.", count);
            case ENDED:
                return L10n.f("Pinterest's list for this board ended at %1$d of its %2$d pins. "
                        + "If the board has sections, open each one first to include its pins.", count, printed);
            case FULL:
                return L10n.f("Only the first %d pins loaded for this board are included, the most one download takes.", PINS);
            default:
                return L10n.t("The whole board didn't load, so only the pins loaded so far are included.");
        }
    }

    /** Sorts the [pins] [filter] shows into those Download history has, [known], and the rest, [fresh]. */
    private static void split(List<Object> pins, Set<String> history, GridDownloads.Filter filter, List<Object> fresh,
            List<Object> known) {
        for (Object pin : pins) {
            if (!filter.shows(PinMedia.kind(PinMedia.resolve(pin)))) continue;
            if (history.contains(PinMedia.id(pin))) known.add(pin);
            else fresh.add(pin);
        }
    }

    /**
     * Asks whether to queue every new pin, or only the images or only the videos, with how many
     * of each can't be saved. All is chosen to begin with, which is what the board saved before
     * there was a choice. With nothing new that can be saved, Queue pins starts off and Save list still works.
     */
    private static void offer(Activity activity, String board, List<Object> pins, Set<String> history, String note) {
        try {
            if (!active() || activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            List<Object> fresh = new ArrayList<>();
            List<Object> had = new ArrayList<>();
            split(pins, history, GridDownloads.Filter.ALL, fresh, had);
            int known = had.size();
            GridDownloads.Filter[] filters = GridDownloads.Filter.values();
            int[] counts = new int[filters.length];
            // New pins of each kind whose media can be saved: Queue pins waits for one.
            int[] queueable = new int[filters.length];
            CharSequence[] names = new CharSequence[filters.length];
            for (GridDownloads.Filter filter : filters) {
                int unsupported = 0;
                for (Object pin : fresh) {
                    PinMedia.Resolution media = PinMedia.resolve(pin);
                    if (!filter.shows(PinMedia.kind(media))) continue;
                    counts[filter.ordinal()]++;
                    if (media == null || media.source == null) unsupported++;
                }
                queueable[filter.ordinal()] = counts[filter.ordinal()] - unsupported;
                names[filter.ordinal()] = filter.label(counts[filter.ordinal()]) + "\n" + L10n.f("Unsupported: %d", unsupported);
            }
            AlertDialog.Builder builder = HushDialogs.builder(activity);
            String heading = L10n.t("Download board");
            LinearLayout header = new LinearLayout(builder.getContext());
            header.setOrientation(LinearLayout.VERTICAL);
            int side = Math.round(24 * activity.getResources().getDisplayMetrics().density);
            header.setPaddingRelative(side, side * 3 / 4, side, 0);
            TextView title = new TextView(builder.getContext());
            title.setText(heading);
            title.setAccessibilityHeading(true);
            header.addView(title);
            TextView details = new TextView(builder.getContext());
            details.setId(android.R.id.message);
            details.setPaddingRelative(0, side / 3, 0, 0);
            String skipped = fresh.isEmpty() ? L10n.t("Every pin loaded from this board is already in Download history.")
                    : known == 0 ? null : L10n.f("Skipped because they're already in Download history: %d", known);
            details.setText((skipped == null ? "" : skipped + "\n\n") + note);
            header.addView(details);
            ScrollView guidance = new ScrollView(builder.getContext()) {
                @Override protected void onMeasure(int width, int height) {
                    // AlertDialog measures a custom title before it reserves room for its list.
                    // Bound the whole header so large text still leaves choices and actions visible.
                    int limit = getResources().getDisplayMetrics().heightPixels / 3;
                    if (MeasureSpec.getMode(height) != MeasureSpec.UNSPECIFIED) {
                        limit = Math.min(limit, MeasureSpec.getSize(height));
                    }
                    super.onMeasure(width, MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST));
                }
            };
            guidance.setScrollbarFadingEnabled(false);
            guidance.addView(header);
            int[] chosen = {GridDownloads.Filter.ALL.ordinal()};
            AlertDialog picker = builder
                    // Keep the explanation above the native list so it can't take the list's space twice.
                    .setCustomTitle(guidance)
                    .setSingleChoiceItems(names, chosen[0], (dialog, which) -> {
                        chosen[0] = which;
                        ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(queueable[which] > 0);
                        ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_NEUTRAL)
                                .setEnabled(!listed(board, filters[which]).isEmpty());
                    })
                    // Off while no new pin of the kind can be saved, and a tap that gets here anyway queues nothing.
                    .setPositiveButton(L10n.t("Queue pins"), (dialog, which) -> {
                        if (queueable[chosen[0]] > 0) confirm(activity, board, filters[chosen[0]], note);
                    })
                    // The list has every loaded pin of the kind, Download history's too: it's a list, not a download.
                    .setNeutralButton(L10n.t("Save list"),
                            (dialog, which) -> PinManifest.choose(activity, listed(board, filters[chosen[0]]), true))
                    .setNegativeButton(L10n.t("Cancel"), null).create();
            HushDialogs.prepareChoices(picker);
            picker.setTitle(heading);
            HushDialogs.paintControls(header);
            HushDialogs.paintTitle(title);
            picker.show();
            picker.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(queueable[chosen[0]] > 0);
            HushDialogs.paint(picker);
        } catch (Throwable failure) {
            failed(failure);
        }
    }

    /** The board's kept pins and Download history are read again, since either can change while the choice is open. */
    private static void confirm(Activity activity, String board, GridDownloads.Filter filter, String note) {
        Context app = activity.getApplicationContext();
        WeakReference<Activity> host = new WeakReference<>(activity);
        boolean scheduled = Utils.runOnBackgroundThread(() -> {
            Set<String> history = DownloadLedger.downloadedPinIds(app);
            List<Object> pins = loaded(board);
            // Which folder is this board's is kept on disk, so it's settled off the main thread too.
            String folder = BoardFolders.on() ? BoardFolders.of(app, board, titleOf(board)) : null;
            Utils.runOnMainThread(() -> queue(host.get(), pins, history, filter, note, folder));
        });
        if (!scheduled) failed(new IllegalStateException("Worker unavailable"));
    }

    private static void queue(Activity activity, List<Object> pins, Set<String> history, GridDownloads.Filter filter,
            String note, String folder) {
        try {
            if (!active()) {
                Utils.showToastLong(L10n.t("Resume HushPinterest, turn on Download pins and Download board."));
                return;
            }
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            if (pins.isEmpty()) {
                Utils.showToastLong(L10n.t("No pins loaded from this board. Open it again and try once more."));
                return;
            }
            List<Object> fresh = new ArrayList<>();
            List<Object> known = new ArrayList<>();
            split(pins, history, filter, fresh, known);
            if (fresh.isEmpty()) {
                Utils.showToastLong(L10n.t("Download history already has each pin chosen from this board."));
                return;
            }
            if (GridDownloads.queue(activity, fresh, L10n.t("Download board"), note, known, false, folder)) {
                if (folder != null) HookStatus.counted(FamilyNames.DOWNLOAD_BOARD, "board folder used");
                HookStatus.counted(FamilyNames.DOWNLOAD_BOARD, "board download started");
            } else {
                Utils.showToastLong(L10n.t("A pin selection is still being saved."));
            }
        } catch (Throwable failure) {
            failed(failure);
        }
    }

    private static void failed(Throwable failure) {
        HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "start board download", failure);
        Utils.showToastLong(L10n.t("Couldn't start the board download. Try again from its menu."));
    }
}
