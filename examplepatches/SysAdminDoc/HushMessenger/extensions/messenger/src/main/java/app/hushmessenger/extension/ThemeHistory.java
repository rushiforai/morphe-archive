package app.hushmessenger.extension;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recent themes first (#282). Messenger forgets a chat's old theme the moment a new one is picked, so a theme changed by
 * accident has to be found again in a long picker. This keeps, on this phone and per account, the last few themes each
 * chat had, fed by Messenger's own theme change handler (every change, whoever made it) and by the theme a chat has when
 * its picker opens. When the picker draws the theme list Meta's server sent, the chat's recent themes that are in that
 * list move to the front. Nothing is added: a theme the server no longer sends, or one it charges for and keeps behind
 * its own lock, stays exactly as Messenger shows it, and applying a theme is still Messenger's own tap.
 *
 * A theme is told apart by the ids its toString() labels themeId and normalThemeId, and by its accessibilityLabel (the
 * name the picker reads out) when no id matches. Each theme change logs every String field of the theme once
 * ("theme_history: ..."), so a phone check can name the id if Meta ever moves it. Public, since the calls come from
 * Messenger's own classes in other packages.
 */
public final class ThemeHistory {
    static final String KEY = "theme_history";
    static final String SAVED = "recent_themes_";
    /** Themes kept for one chat, the newest first. */
    static final int PER_CHAT = 8;
    /** Chats kept, the most recently changed first. */
    static final int CHATS = 100;
    static final String THREAD_KEY = "com.facebook.messaging.model.threadkey.ThreadKey";
    static final String PICKER_PARAMS = "com.facebook.xapp.messaging.composer.theme.customization.model.ThemeCustomizationPickerParams";
    static final String IMMUTABLE_LIST = "com.google.common.collect.ImmutableList";
    private static final String TAG = "HushMessenger";
    private static final int LOGGED_VALUE = 120;
    private static final Pattern THEME_ID = Pattern.compile("[{ ]themeId=(-?[0-9]+)");
    private static final Pattern NORMAL_ID = Pattern.compile("[{ ]normalThemeId=(-?[0-9]+)");
    private static final Pattern NAME = Pattern.compile("[{ ]accessibilityLabel=(.*?), [A-Za-z]+=");
    private static String lastLogged;
    private static boolean loggedPicker;

    private ThemeHistory() {}

    static synchronized void resetForTests() {
        lastLogged = null;
        loggedPicker = false;
    }

    /** One theme as the history keeps it: its two ids (0 when unknown) and its name. */
    static final class Theme {
        final long id;
        final long normalId;
        final String name;
        final boolean deprecated;

        Theme(long id, long normalId, String name, boolean deprecated) {
            this.id = id;
            this.normalId = normalId;
            this.name = name == null ? "" : name.replace('\t', ' ').replace('\n', ' ').trim();
            this.deprecated = deprecated;
        }

        /** Read from a ThreadThemeInfo's toString(), which labels every field. */
        static Theme of(Object info) {
            String text = String.valueOf(info);
            Matcher name = NAME.matcher(text);
            return new Theme(number(THEME_ID, text), number(NORMAL_ID, text), name.find() ? name.group(1) : "",
                text.contains("isDeprecated=true"));
        }

        private static long number(Pattern pattern, String text) {
            Matcher found = pattern.matcher(text);
            if (!found.find()) return 0;
            try {
                return Long.parseLong(found.group(1));
            } catch (NumberFormatException tooLong) {
                return 0;
            }
        }

        boolean known() {
            return id != 0 || normalId != 0 || !name.isEmpty() && !"null".equals(name);
        }

        /** The same theme: an id in common when both have an id, else the same name. */
        boolean sameAs(Theme other) {
            if ((id != 0 || normalId != 0) && (other.id != 0 || other.normalId != 0)) {
                for (long mine : new long[] {id, normalId}) {
                    if (mine != 0 && (mine == other.id || mine == other.normalId)) return true;
                }
                return false;
            }
            return !name.isEmpty() && !"null".equals(name) && name.equalsIgnoreCase(other.name);
        }

        String line(String chat) {
            return chat + "\t" + id + "\t" + normalId + "\t" + name;
        }
    }

    // ---- Messenger's calls ----

    /** Messenger's theme change handler built [info] as the new theme of the chat [threadKey]. */
    public static void changed(Object threadKey, Object info) {
        if (threadKey == null || info == null) return;
        try {
            if (!Settings.wouldUse(KEY)) return;
            Theme theme = Theme.of(info);
            log(info, theme);
            if (theme.known() && remember(String.valueOf(threadKey), theme)) Settings.enabled(KEY);
        } catch (RuntimeException error) {
            Settings.hookFailed(KEY, "Couldn't keep a chat's theme", error);
        }
    }

    /**
     * The theme picker of [fragment] is about to draw [list], Meta's themes, while the chat has [current]. Answers the
     * same themes with the chat's recent ones first, or [list] itself when nothing moves.
     */
    public static Object picking(Object fragment, Object current, Object list) {
        if (!(list instanceof List)) return list;
        try {
            if (!Settings.wouldUse(KEY)) return list;
            String chat = chatOf(fragment);
            if (chat == null) return list;
            Theme now = current == null ? null : Theme.of(current);
            if (now != null && now.known()) remember(chat, now);
            List<Object> moved = reorder((List<?>) list, recent(chat), now);
            if (moved == null) return list;
            Object copy = immutableCopy(list, moved);
            if (copy == null) return list;
            Settings.enabled(KEY);
            logPicker();
            return copy;
        } catch (RuntimeException | ReflectiveOperationException error) {
            Settings.hookFailed(KEY, "Couldn't put a chat's recent themes first", error);
            return list;
        }
    }

    /**
     * [themes] with the [recent] ones that are in it, other than [current], moved to the front in the order they were
     * used, the rest after them as they were. Null when none of them is there.
     */
    static List<Object> reorder(List<?> themes, List<Theme> recent, Theme current) {
        List<Theme> read = new ArrayList<>(themes.size());
        for (Object theme : themes) read.add(Theme.of(theme));
        boolean[] taken = new boolean[themes.size()];
        List<Object> front = new ArrayList<>();
        for (Theme wanted : recent) {
            if (current != null && wanted.sameAs(current)) continue;
            for (int i = 0; i < themes.size(); i++) {
                if (taken[i] || read.get(i).deprecated || !read.get(i).sameAs(wanted)) continue;
                taken[i] = true;
                front.add(themes.get(i));
                break;
            }
        }
        if (front.isEmpty()) return null;
        for (int i = 0; i < themes.size(); i++) if (!taken[i]) front.add(themes.get(i));
        return front;
    }

    /** The picker's chat: the ThreadKey in the picker's parameters, else one the fragment holds itself. */
    static String chatOf(Object fragment) throws IllegalAccessException {
        Object params = StrangerSend.held(fragment, PICKER_PARAMS);
        Object key = StrangerSend.held(params != null ? params : fragment, THREAD_KEY);
        if (key == null && params != null) key = StrangerSend.held(fragment, THREAD_KEY);
        return key == null ? null : String.valueOf(key);
    }

    /** A Guava ImmutableList holding [items], made by the copyOf(Collection) of the class [list] is, or null. */
    static Object immutableCopy(Object list, List<Object> items) throws ReflectiveOperationException {
        Class<?> type = list.getClass();
        while (type != null && !IMMUTABLE_LIST.equals(type.getName())) type = type.getSuperclass();
        if (type == null) return null;
        Method copy = null;
        for (Method method : type.getDeclaredMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (!Modifier.isStatic(method.getModifiers()) || params.length != 1 || params[0] != Collection.class ||
                !type.isAssignableFrom(method.getReturnType())) continue;
            if (copy == null || "copyOf".equals(method.getName())) copy = method;
        }
        if (copy == null) return null;
        copy.setAccessible(true);
        Object made = copy.invoke(null, items);
        return type.isInstance(made) ? made : null;
    }

    // ---- This account's recent themes ----

    /** The chat's recent themes, the newest first. */
    static synchronized List<Theme> recent(String chat) {
        List<Theme> themes = saved().get(chat);
        return themes == null ? new ArrayList<>() : themes;
    }

    /** Puts [theme] first among [chat]'s recent themes. False when it already was or there's no account to keep it for. */
    static synchronized boolean remember(String chat, Theme theme) {
        String store = store();
        if (store == null) return false;
        LinkedHashMap<String, List<Theme>> chats = saved();
        List<Theme> themes = chats.remove(chat);
        if (themes == null) themes = new ArrayList<>();
        boolean already = !themes.isEmpty() && themes.get(0).sameAs(theme);
        themes.removeIf(theme::sameAs);
        themes.add(0, theme);
        while (themes.size() > PER_CHAT) themes.remove(themes.size() - 1);
        LinkedHashMap<String, List<Theme>> ordered = new LinkedHashMap<>();
        ordered.put(chat, themes);
        for (Map.Entry<String, List<Theme>> other : chats.entrySet()) {
            if (ordered.size() >= CHATS) break;
            ordered.put(other.getKey(), other.getValue());
        }
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, List<Theme>> entry : ordered.entrySet()) {
            for (Theme kept : entry.getValue()) lines.add(kept.line(entry.getKey()));
        }
        Settings.preferences.edit().putString(store, String.join("\n", lines)).apply();
        return !already;
    }

    private static LinkedHashMap<String, List<Theme>> saved() {
        LinkedHashMap<String, List<Theme>> chats = new LinkedHashMap<>();
        String store = store();
        if (store == null) return chats;
        for (String line : Settings.preferences.getString(store, "").split("\n")) {
            String[] parts = line.split("\t", 4);
            if (parts.length < 4 || parts[0].isEmpty()) continue;
            try {
                List<Theme> themes = chats.get(parts[0]);
                if (themes == null) chats.put(parts[0], themes = new ArrayList<>());
                themes.add(new Theme(Long.parseLong(parts[1]), Long.parseLong(parts[2]), parts[3], false));
            } catch (NumberFormatException broken) {
                // A line this didn't write is left out.
            }
        }
        return chats;
    }

    /** The preference this account's recent themes live in, or null until the account can be told. */
    private static String store() {
        Context context = Settings.appContext;
        if (context == null || Settings.preferences == null) return null;
        String user = LocalSearchStore.currentUser(context.getDatabasePath(KEY).getParentFile());
        return user == null ? null : SAVED + user;
    }

    // ---- The log a phone check reads ----

    /** Every String field of a changed theme, once per change, so the id the history keys on can be checked. */
    private static synchronized void log(Object info, Theme theme) {
        StringBuilder line = new StringBuilder("theme_history: themeId=").append(theme.id)
            .append(" normalThemeId=").append(theme.normalId).append(" name=").append(theme.name);
        for (Class<?> type = info.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(info);
                    String text = String.valueOf(value);
                    if (text.length() > LOGGED_VALUE) text = text.substring(0, LOGGED_VALUE) + "...";
                    line.append(' ').append(field.getName()).append('=').append(text);
                } catch (IllegalAccessException | RuntimeException refused) {
                    line.append(' ').append(field.getName()).append("=?");
                }
            }
        }
        String text = line.toString();
        if (text.equals(lastLogged)) return;
        lastLogged = text;
        Log.i(TAG, text);
    }

    private static synchronized void logPicker() {
        if (loggedPicker) return;
        loggedPicker = true;
        Log.i(TAG, "theme_history: the theme picker shows a chat's recent themes first");
    }
}
