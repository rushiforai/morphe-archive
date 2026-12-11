package app.template.extension.zalo.folders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The Messages tabs of one account: the built-in filters, the user's folders (a name and a set of
 * conversation ids each; a conversation may be in several), the tab order and the hidden tabs.
 * Conversation ids are Zalo's thread ids (a user id, or {@code group_<id>}). Android-free, so it is
 * unit tested on the JVM; {@link #serialize()} is what goes into the preferences.
 */
public final class FolderStore {
    public static final String ALL = "all";
    public static final String OTHER = "other";
    public static final String UNREAD = "unread";
    public static final String PERSONAL = "personal";
    public static final String GROUPS = "groups";
    static final List<String> BUILT_IN = Collections.unmodifiableList(java.util.Arrays.asList(
        ALL, OTHER, UNREAD, PERSONAL, GROUPS));

    public static final int MAX_FOLDERS = 20;
    public static final int MAX_NAME = 20;

    /** {@link #validateName} results. */
    public static final String NAME_EMPTY = "empty";
    public static final String NAME_TOO_LONG = "long";
    public static final String NAME_TAKEN = "taken";
    public static final String TOO_MANY = "limit";

    private static final String FOLDER_PREFIX = "f";

    private final List<String> order = new ArrayList<>();
    private final Set<String> hidden = new LinkedHashSet<>();
    private final Map<String, String> names = new LinkedHashMap<>();
    private final Map<String, Set<String>> members = new LinkedHashMap<>();

    /** Reads {@link #serialize()} output; null, blank or damaged lines give the defaults for what they held. */
    public static FolderStore parse(String raw) {
        FolderStore store = new FolderStore();
        if (raw != null) {
            for (String line : raw.split("\n")) {
                if (line.startsWith("order=")) {
                    for (String id : splitIds(line.substring(6))) store.order.add(id);
                } else if (line.startsWith("hidden=")) {
                    for (String id : splitIds(line.substring(7))) store.hidden.add(id);
                } else {
                    String[] parts = line.split("\t", -1);
                    if (parts.length < 2 || !isFolderId(parts[0]) || clean(parts[1]).isEmpty()) continue;
                    store.names.put(parts[0], clean(parts[1]));
                    Set<String> uids = new LinkedHashSet<>();
                    if (parts.length > 2) uids.addAll(splitIds(parts[2]));
                    store.members.put(parts[0], uids);
                }
            }
        }
        store.normalize();
        return store;
    }

    public String serialize() {
        StringBuilder out = new StringBuilder();
        out.append("order=").append(String.join(",", order)).append('\n');
        out.append("hidden=").append(String.join(",", hidden)).append('\n');
        for (Map.Entry<String, String> folder : names.entrySet()) {
            out.append(folder.getKey()).append('\t').append(folder.getValue()).append('\t')
                .append(String.join(",", members.get(folder.getKey()))).append('\n');
        }
        return out.toString();
    }

    /** Every tab once, "all" first: the saved order, then any built-in or folder it misses. */
    private void normalize() {
        List<String> known = new ArrayList<>(BUILT_IN);
        known.addAll(names.keySet());
        List<String> result = new ArrayList<>();
        result.add(ALL);
        for (String id : order) if (known.contains(id) && !result.contains(id)) result.add(id);
        for (String id : known) if (!result.contains(id)) result.add(id);
        order.clear();
        order.addAll(result);
        hidden.retainAll(known);
        hidden.remove(ALL);
    }

    public List<String> order() {
        return Collections.unmodifiableList(order);
    }

    /** The tabs the bar shows, in order. */
    public List<String> visibleTabs() {
        List<String> result = new ArrayList<>();
        for (String id : order) if (!hidden.contains(id)) result.add(id);
        return result;
    }

    /** New order of the tabs; ids it misses keep their place at the end, "all" stays first. */
    public void setOrder(List<String> ids) {
        order.clear();
        order.addAll(ids);
        normalize();
    }

    public boolean isHidden(String id) {
        return hidden.contains(id);
    }

    /** "all" cannot be hidden. */
    public void setHidden(String id, boolean hide) {
        if (ALL.equals(id) || !order.contains(id)) return;
        if (hide) hidden.add(id);
        else hidden.remove(id);
    }

    public static boolean isFolderId(String id) {
        if (id == null || id.length() < 2 || !id.startsWith(FOLDER_PREFIX)) return false;
        for (int index = 1; index < id.length(); index++) {
            if (!Character.isDigit(id.charAt(index))) return false;
        }
        return true;
    }

    public boolean isFolder(String id) {
        return names.containsKey(id);
    }

    public String name(String id) {
        return names.get(id);
    }

    /** Folder ids in tab order. */
    public List<String> folders() {
        List<String> result = new ArrayList<>();
        for (String id : order) if (names.containsKey(id)) result.add(id);
        return result;
    }

    /**
     * Null when {@code name} can be used for a new folder ({@code exceptId} null) or as the new name of
     * {@code exceptId}; otherwise one of the NAME_* / TOO_MANY codes. Names are compared trimmed and
     * case-insensitively, and their length is counted in characters as the user sees them (code points).
     */
    public String validateName(String name, String exceptId) {
        String value = clean(name);
        if (value.isEmpty()) return NAME_EMPTY;
        if (value.codePointCount(0, value.length()) > MAX_NAME) return NAME_TOO_LONG;
        String key = value.toLowerCase(Locale.ROOT);
        for (Map.Entry<String, String> folder : names.entrySet()) {
            if (!folder.getKey().equals(exceptId) && folder.getValue().toLowerCase(Locale.ROOT).equals(key)) {
                return NAME_TAKEN;
            }
        }
        if (exceptId == null && names.size() >= MAX_FOLDERS) return TOO_MANY;
        return null;
    }

    /** Adds a folder at the end of the tabs and returns its id; call {@link #validateName} first. */
    public String create(String name) {
        int next = 1;
        for (String id : names.keySet()) next = Math.max(next, Integer.parseInt(id.substring(1)) + 1);
        String id = FOLDER_PREFIX + next;
        names.put(id, clean(name));
        members.put(id, new LinkedHashSet<>());
        order.add(id);
        return id;
    }

    public void rename(String id, String name) {
        if (names.containsKey(id)) names.put(id, clean(name));
    }

    /** Removes the folder only; its conversations are not touched. */
    public void delete(String id) {
        if (names.remove(id) == null) return;
        members.remove(id);
        order.remove(id);
        hidden.remove(id);
    }

    public boolean contains(String folderId, String uid) {
        Set<String> uids = members.get(folderId);
        return uids != null && uids.contains(uid);
    }

    public void setMember(String folderId, String uid, boolean member) {
        Set<String> uids = members.get(folderId);
        if (uids == null || uid == null || uid.isEmpty() || uid.indexOf(',') >= 0) return;
        if (member) uids.add(uid);
        else uids.remove(uid);
    }

    /** Trimmed, with line breaks, tabs and other control characters dropped (they would break the format). */
    static String clean(String name) {
        if (name == null) return "";
        StringBuilder out = new StringBuilder();
        for (int index = 0; index < name.length(); index++) {
            char c = name.charAt(index);
            if (!Character.isISOControl(c)) out.append(c);
        }
        return out.toString().trim();
    }

    private static List<String> splitIds(String value) {
        List<String> ids = new ArrayList<>();
        for (String id : value.split(",")) {
            String trimmed = id.trim();
            if (!trimmed.isEmpty()) ids.add(trimmed);
        }
        return ids;
    }
}
