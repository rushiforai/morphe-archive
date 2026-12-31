package app.hushmessenger.extension;

import android.content.SharedPreferences;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Folders in the inbox tabs (#447), a choice under Chat folders. Each folder gets a chip of its own at the end of
 * Messenger's All, Unread and Groups row above the chat list, so showing one is a single tap. A folder's chip shows that
 * folder's chats exactly as picking it from the logo's long press does, and All, Unread or Groups goes back to
 * Messenger's own filter and every chat.
 *
 * <p>Three hooks on Messenger's own row. The row's chip list goes through {@link #chips} as it's built, which adds one
 * chip per folder made the way Messenger makes its own plain chip, so the row draws them with its own colors in light and
 * dark mode. A tap goes through {@link #picked}: Messenger reads a chip past its own as All, lights the chip and shows
 * every chat, and the folder's filter takes it from there. Whenever Messenger asks which chip to light for All, as each
 * redraw does, {@link #selected} answers the shown folder's.
 *
 * <p>With Hide inbox tabs on, Messenger doesn't make the row at all, so there are no chips; the logo's long press still
 * picks a folder. Off, paused, in safe mode or with Chat folders off, the row is Messenger's own. Public, since the calls
 * come from Messenger's own classes in other packages.
 */
public final class FolderChips {
    static final String KEY = "chat_folder_chips";
    /** Messenger's name for the filter that shows every chat, the one it falls back to for a chip past its own. */
    static final String ALL = "ALL";

    /** How the row was last built with the folders' chips: Messenger's own chip count, then the folders in order. */
    private static final class Row {
        final int own;
        final List<String> folders;

        Row(int own, List<String> folders) {
            this.own = own;
            this.folders = Collections.unmodifiableList(folders);
        }
    }

    /** The row's last build when it took the folders' chips, or null, so a tap or a chip to light is one the row has. */
    private static volatile Row built;
    /** Whether the row's last build couldn't take the folders' chips, so none is lit before the next one that can. */
    private static volatile boolean refused;

    private FolderChips() {}

    static void resetForTests() {
        built = null;
        refused = false;
    }

    /** Whether the choice is in effect: on, under Chat folders in effect. */
    static boolean on() {
        SharedPreferences prefs = Settings.preferences;
        return Settings.wouldUse(ChatFolders.KEY) && prefs != null && prefs.getBoolean(KEY, false);
    }

    /**
     * The row's chips: Messenger's own [tabs] as it built them, then one per folder, as a list of the same kind. [tabs]
     * itself when the choice isn't in effect, there are no folders, the row has no chip to copy, or anything fails.
     */
    public static Object chips(Object tabs) {
        try {
            if (!(tabs instanceof List) || !on()) return drop(tabs);
            List<?> stock = (List<?>) tabs;
            List<ChatFolders.Folder> folders = ChatFolders.listedFolders();
            if (folders.isEmpty() || stock.isEmpty()) return drop(tabs);
            Object template = stock.get(0);
            List<Object> items = new ArrayList<>(stock);
            List<String> ids = new ArrayList<>();
            for (ChatFolders.Folder folder : folders) {
                Object chip = chipLike(template, folder.name);
                if (chip == null) {
                    Settings.searchMissed(ChatFolders.KEY, "inbox tab chip " + template.getClass().getName() + " has no label to copy");
                    return refuse(tabs);
                }
                items.add(chip);
                ids.add(folder.id);
            }
            Object made = ThemeHistory.immutableCopy(tabs, items);
            if (made == null) {
                Settings.searchMissed(ChatFolders.KEY, "inbox tabs list " + tabs.getClass().getName() + " can't be copied");
                return refuse(tabs);
            }
            built = new Row(stock.size(), ids);
            refused = false;
            Settings.enabled(ChatFolders.KEY);
            return made;
        } catch (RuntimeException | ReflectiveOperationException | LinkageError error) {
            Settings.hookFailed(ChatFolders.KEY, "Can't put the folders in the inbox tabs", error);
            return refuse(tabs);
        }
    }

    private static Object drop(Object tabs) {
        built = null;
        return tabs;
    }

    private static Object refuse(Object tabs) {
        refused = true;
        return drop(tabs);
    }

    /**
     * The row's last build with the folders' chips, when Messenger's [filters] (the filter behind each of its own chips,
     * in order) still match its chips one for one, so a chip past them is a folder's. Null otherwise.
     */
    private static Row matching(List<?> filters) {
        Row row = built;
        return row != null && filters != null && filters.size() == row.own ? row : null;
    }

    /**
     * A tap on the chip at [index] of the row whose own chips show Messenger's [filters]. A folder's chip shows that
     * folder, and Messenger, finding no filter of its own there, shows every chat. One of Messenger's own chips shows
     * every chat again before Messenger shows its filter. Never throws.
     */
    public static void picked(List<?> filters, int index) {
        try {
            Row row = matching(filters);
            if (row == null || index < 0 || !on()) return;
            int at = index - row.own;
            if (at >= row.folders.size()) return;
            ChatFolders.show(at < 0 ? null : row.folders.get(at));
            Settings.enabled(ChatFolders.KEY);
        } catch (RuntimeException | LinkageError error) {
            Settings.hookFailed(ChatFolders.KEY, "Can't show the folder from its tab", error);
        }
    }

    /**
     * The chip to light for Messenger's [filter] in the row whose own chips show Messenger's [filters]: the shown
     * folder's while Messenger shows every chat, else -1 for Messenger's own answer. Never throws.
     */
    public static int selected(List<?> filters, Object filter) {
        try {
            if (!(filter instanceof Enum) || !ALL.equals(((Enum<?>) filter).name()) || filters == null || !on()) return -1;
            String shown = ChatFolders.listedShown();
            if (shown == null) return -1;
            Row row = built;
            if (row != null) {
                int at = row.folders.indexOf(shown);
                return at < 0 || filters.size() != row.own ? -1 : row.own + at;
            }
            // After a start Messenger asks once before the row's first build, which adds every folder in order after
            // Messenger's own chips, so the shown folder's place is already known. Not when the last build couldn't.
            if (refused) return -1;
            List<ChatFolders.Folder> folders = ChatFolders.listedFolders();
            for (int at = 0; at < folders.size(); at++) {
                if (folders.get(at).id.equals(shown)) return filters.size() + at;
            }
            return -1;
        } catch (RuntimeException | LinkageError error) {
            Settings.hookFailed(ChatFolders.KEY, "Can't light the folder's tab", error);
            return -1;
        }
    }

    /**
     * A chip like [template] that reads [name], made the way Messenger makes its own plain chip: the chip's two-part
     * constructor with a new label (its own constructor, no icon) and no badge. Null when [template] isn't built that way.
     */
    static Object chipLike(Object template, String name) throws ReflectiveOperationException {
        Class<?> chip = template.getClass();
        for (Constructor<?> make : chip.getDeclaredConstructors()) {
            Class<?>[] params = make.getParameterTypes();
            if (params.length != 2) continue;
            for (int k = 0; k < 2; k++) {
                Constructor<?> label = labelMaker(params[k]);
                if (label == null || params[1 - k].isPrimitive() || !holds(chip, params[k])) continue;
                label.setAccessible(true);
                make.setAccessible(true);
                Object[] args = new Object[2];
                args[k] = label.newInstance(label.getParameterTypes()[0] == CharSequence.class ? new Object[] {name, null} : new Object[] {null, name});
                return make.newInstance(args);
            }
        }
        return null;
    }

    /** The constructor of [type] that takes one CharSequence and one other object, a chip's label: null when it has none. */
    private static Constructor<?> labelMaker(Class<?> type) {
        if (type.isPrimitive() || type.isInterface() || Modifier.isAbstract(type.getModifiers())) return null;
        Constructor<?> found = null;
        for (Constructor<?> make : type.getDeclaredConstructors()) {
            Class<?>[] params = make.getParameterTypes();
            if (params.length != 2 || params[0].isPrimitive() || params[1].isPrimitive()) continue;
            if ((params[0] == CharSequence.class) == (params[1] == CharSequence.class)) continue;
            if (found != null) return null;
            found = make;
        }
        return found;
    }

    /** Whether [chip] keeps a [label] in a field of its own, as Messenger's chip keeps its label. */
    private static boolean holds(Class<?> chip, Class<?> label) {
        for (Field field : chip.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && field.getType() == label) return true;
        }
        return false;
    }
}
