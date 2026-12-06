package app.bin0culars.extension.reddit;

import android.util.Log;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class CustomFeedShortcut {

    static final class FeedEntry {
        final String path;
        final String displayName;
        final String iconUrl;

        FeedEntry(String path, String displayName, String iconUrl) {
            this.path = path;
            this.displayName = displayName;
            this.iconUrl = iconUrl;
        }
    }

    private static final String TAG = "bin0culars";
    private static final String KEY_KNOWN_FEEDS = "nav_bar_custom_feeds_known";
    private static final String KEY_DRAWER_LIST = "custom_feeds_drawer_list";
    private static final String KEY_CHOSEN_PATH = "nav_bar_custom_feed";
    private static final String KEY_CHOSEN_NAME = "nav_bar_custom_feed_name";
    private static final int MAX_KNOWN_FEEDS = 50;

    private static final Pattern PATH_PATTERN = Pattern.compile(
            "^(?:(?:https?://)?(?:(?:www|old|new|sh)\\.)?reddit\\.com/+|/*)(?:(?:u|user)/([A-Za-z0-9_-]{3,20})|(me))/m/([A-Za-z0-9_]{1,50})/*(?:[?#].*)?$",
            Pattern.CASE_INSENSITIVE);

    private static final AtomicBoolean loggedError = new AtomicBoolean(false);
    private static volatile Class<?> cachedMultiredditClass;
    private static volatile Method getPathMethod;
    private static volatile Field pathField;
    private static volatile Method getDisplayNameMethod;
    private static volatile Method getIconUrlMethod;

    private CustomFeedShortcut() {}

    public static void rememberFeeds(List<?> feeds) {
        try {
            if (feeds == null || feeds.isEmpty()) {
                return;
            }
            List<FeedEntry> loaded = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            for (Object item : feeds) {
                if (item == null) {
                    continue;
                }
                FeedEntry entry = readFeedEntry(item);
                if (entry == null) {
                    continue;
                }
                String key = entry.path.toLowerCase(Locale.ROOT);
                if (seen.add(key)) {
                    loaded.add(entry);
                    if (loaded.size() >= MAX_KNOWN_FEEDS) {
                        break;
                    }
                }
            }
            if (loaded.isEmpty()) {
                return;
            }
            synchronized (CustomFeedShortcut.class) {
                String drawerEncoded = encodeDrawerEntries(loaded);
                String previousDrawer = BinocularsMods.getStoredString(KEY_DRAWER_LIST, "");
                if (!drawerEncoded.equals(previousDrawer)) {
                    BinocularsMods.putStoredString(KEY_DRAWER_LIST, drawerEncoded);
                }

                List<FeedEntry> merged = new ArrayList<>(loaded);
                for (FeedEntry existing : getKnownFeeds()) {
                    if (merged.size() >= MAX_KNOWN_FEEDS) {
                        break;
                    }
                    String key = existing.path.toLowerCase(Locale.ROOT);
                    if (seen.add(key)) {
                        merged.add(existing);
                    }
                }
                String encoded = encodeEntries(merged);
                String previous = BinocularsMods.getStoredString(KEY_KNOWN_FEEDS, "");
                if (!encoded.equals(previous)) {
                    BinocularsMods.putStoredString(KEY_KNOWN_FEEDS, encoded);
                }
            }
        } catch (Throwable ex) {
            if (loggedError.compareAndSet(false, true)) {
                Log.e(TAG, "rememberFeeds failure", ex);
            }
        }
    }

    private static FeedEntry readFeedEntry(Object item) throws Exception {
        Class<?> cls = item.getClass();
        Method pathMethod = getPathMethod;
        Field resolvedPathField = pathField;
        Method nameMethod = getDisplayNameMethod;
        Method iconMethod = getIconUrlMethod;
        if (cachedMultiredditClass != cls || (pathMethod == null && resolvedPathField == null) || nameMethod == null) {
            pathMethod = resolvePathMethod(cls);
            resolvedPathField = pathMethod == null ? resolvePathField(cls) : null;
            nameMethod = cls.getMethod("getDisplayName");
            iconMethod = resolveIconUrlMethod(cls);
            getPathMethod = pathMethod;
            pathField = resolvedPathField;
            getDisplayNameMethod = nameMethod;
            getIconUrlMethod = iconMethod;
            cachedMultiredditClass = cls;
        }
        Object rawPath = pathMethod != null ? pathMethod.invoke(item) : resolvedPathField.get(item);
        if (!(rawPath instanceof String)) {
            return null;
        }
        String path = normalisePath((String) rawPath);
        if (path == null) {
            return null;
        }
        Object rawName = nameMethod.invoke(item);
        String name = rawName instanceof String ? sanitiseName((String) rawName) : "";
        if (name.isEmpty()) {
            name = nameFromPath(path);
        }
        Object rawIconUrl = iconMethod != null ? iconMethod.invoke(item) : null;
        String iconUrl = rawIconUrl instanceof String ? sanitiseName((String) rawIconUrl) : "";
        return new FeedEntry(path, name, iconUrl);
    }

    private static Method resolveIconUrlMethod(Class<?> cls) {
        try {
            return cls.getMethod("getIconUrl");
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    private static Method resolvePathMethod(Class<?> cls) {
        for (Method method : cls.getMethods()) {
            if (method.getParameterTypes().length != 0 || method.getReturnType() != String.class) {
                continue;
            }
            String name = method.getName();
            if ("getPath".equals(name) || name.startsWith("getPath-")) {
                return method;
            }
        }
        return null;
    }

    private static Field resolvePathField(Class<?> cls) throws NoSuchFieldException {
        Field field = cls.getDeclaredField("path");
        field.setAccessible(true);
        return field;
    }

    static synchronized List<FeedEntry> getKnownFeeds() {
        String raw = BinocularsMods.getStoredString(KEY_KNOWN_FEEDS, "");
        if (raw.isEmpty()) {
            return new ArrayList<>();
        }
        List<FeedEntry> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String line : raw.split("\n")) {
            if (line.isEmpty()) {
                continue;
            }
            int tab = line.indexOf('\t');
            String rawPath = tab >= 0 ? line.substring(0, tab) : line;
            String path = normalisePath(rawPath);
            if (path == null) {
                continue;
            }
            String key = path.toLowerCase(Locale.ROOT);
            if (!seen.add(key)) {
                continue;
            }
            String name = tab >= 0 ? sanitiseName(line.substring(tab + 1)) : "";
            if (name.isEmpty()) {
                name = nameFromPath(path);
            }
            result.add(new FeedEntry(path, name, ""));
            if (result.size() >= MAX_KNOWN_FEEDS) {
                break;
            }
        }
        return result;
    }

    static synchronized List<String[]> getDrawerFeeds() {
        String raw = BinocularsMods.getStoredString(KEY_DRAWER_LIST, "");
        if (raw.isEmpty()) {
            return new ArrayList<>();
        }
        List<String[]> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String line : raw.split("\n")) {
            if (line.isEmpty()) {
                continue;
            }
            int tab1 = line.indexOf('\t');
            String rawPath = tab1 >= 0 ? line.substring(0, tab1) : line;
            String path = normalisePath(rawPath);
            if (path == null) {
                continue;
            }
            String key = path.toLowerCase(Locale.ROOT);
            if (!seen.add(key)) {
                continue;
            }
            String rest = tab1 >= 0 ? line.substring(tab1 + 1) : "";
            int tab2 = rest.indexOf('\t');
            String name = sanitiseName(tab2 >= 0 ? rest.substring(0, tab2) : rest);
            if (name.isEmpty()) {
                name = nameFromPath(path);
            }
            String iconUrl = tab2 >= 0 ? sanitiseName(rest.substring(tab2 + 1)) : "";
            result.add(new String[] {path, name, iconUrl});
            if (result.size() >= MAX_KNOWN_FEEDS) {
                break;
            }
        }
        return result;
    }

    static synchronized void forgetFeed(String path) {
        String target = normalisePath(path);
        if (target == null) {
            return;
        }
        List<FeedEntry> known = getKnownFeeds();
        List<FeedEntry> kept = new ArrayList<>(known.size());
        boolean removed = false;
        for (FeedEntry entry : known) {
            if (entry.path.equalsIgnoreCase(target)) {
                removed = true;
            } else {
                kept.add(entry);
            }
        }
        if (removed) {
            BinocularsMods.putStoredString(KEY_KNOWN_FEEDS, encodeEntries(kept));
        }
    }

    static String normalisePath(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        Matcher matcher = PATH_PATTERN.matcher(trimmed);
        if (!matcher.matches()) {
            return null;
        }
        String owner = matcher.group(1);
        String name = matcher.group(3);
        return owner != null ? "user/" + owner + "/m/" + name : "me/m/" + name;
    }

    static String nameFromPath(String path) {
        if (path == null) {
            return "";
        }
        int idx = path.lastIndexOf("/m/");
        return idx >= 0 ? path.substring(idx + 3) : path;
    }

    static String formatShortPath(String path) {
        if (path == null) {
            return "";
        }
        if (path.startsWith("user/")) {
            return "u/" + path.substring(5);
        }
        if (path.startsWith("me/m/")) {
            return path.substring(3);
        }
        return path;
    }

    static String getChosenPath() {
        return normalisePath(BinocularsMods.getStoredString(KEY_CHOSEN_PATH, ""));
    }

    static String getChosenName() {
        String path = getChosenPath();
        if (path == null) {
            return null;
        }
        String name = sanitiseName(BinocularsMods.getStoredString(KEY_CHOSEN_NAME, ""));
        return name.isEmpty() ? nameFromPath(path) : name;
    }

    static void setChosen(String path, String name) {
        String normalised = normalisePath(path);
        if (normalised == null) {
            return;
        }
        String cleanName = sanitiseName(name);
        if (cleanName.isEmpty()) {
            cleanName = nameFromPath(normalised);
        }
        BinocularsMods.putStoredString(KEY_CHOSEN_PATH, normalised);
        BinocularsMods.putStoredString(KEY_CHOSEN_NAME, cleanName);
    }

    static void clearChosen() {
        BinocularsMods.putStoredString(KEY_CHOSEN_PATH, "");
        BinocularsMods.putStoredString(KEY_CHOSEN_NAME, "");
    }

    static String getLink() {
        String path = getChosenPath();
        return path != null ? "reddit://reddit/" + path : null;
    }

    private static String sanitiseName(String name) {
        if (name == null) {
            return "";
        }
        return name.replace('\t', ' ').replace('\r', ' ').replace('\n', ' ').trim();
    }

    private static String encodeEntries(List<FeedEntry> entries) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < entries.size(); i++) {
            if (i > 0) {
                sb.append('\n');
            }
            FeedEntry entry = entries.get(i);
            sb.append(entry.path).append('\t').append(sanitiseName(entry.displayName));
        }
        return sb.toString();
    }

    private static String encodeDrawerEntries(List<FeedEntry> entries) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < entries.size(); i++) {
            if (i > 0) {
                sb.append('\n');
            }
            FeedEntry entry = entries.get(i);
            sb.append(entry.path)
                    .append('\t')
                    .append(sanitiseName(entry.displayName))
                    .append('\t')
                    .append(sanitiseName(entry.iconUrl));
        }
        return sb.toString();
    }
}
