package app.tweakbox.extension.reddit;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The best username known for each person in this account's chats. Reddit replaces a deleted account's profile name
 * with a placeholder, but its membership records keep the name the person had. The writer adds names. Any thread may
 * read them.
 */
final class ChatNames {
    /** A name from a profile that still exists wins over every retained one. */
    static final long LIVE = Long.MAX_VALUE;
    private static final String DELETED = "[deleted]";

    static final class Entry {
        final String user;
        /** Null when only the deletion is known. */
        final String name;
        final long seen;
        /** Reddit shows this account as deleted. The name, if any, is the one it had. */
        final boolean gone;

        Entry(String user, String name, long seen, boolean gone) {
            this.user = user;
            this.name = name;
            this.seen = seen;
            this.gone = gone;
        }
    }

    private final Map<String, Entry> people = new ConcurrentHashMap<>();
    private final Map<String, Entry> unsaved = new ConcurrentHashMap<>();

    void offer(String user, String name, long seen) { put(user, name, seen, true); }

    void restore(String user, String name, long seen, boolean gone) {
        put(user, name, seen, false);
        if (gone) gone(user, false);
    }

    /** Reddit shows the deleted placeholder for this person. Only a live profile with a name can undo that. */
    void gone(String user) { gone(user, true); }

    private void gone(String user, boolean save) {
        String key = key(user);
        Entry known = people.get(key);
        if (key.isEmpty() || (known != null && known.gone)) return;
        Entry next = new Entry(key, known == null ? null : known.name, known == null ? 0 : known.seen, true);
        people.put(key, next);
        if (save) unsaved.put(key, next);
    }

    boolean deleted(String user) {
        Entry entry = people.get(key(user));
        return entry != null && entry.gone;
    }

    static boolean placeholder(String name) { return name != null && DELETED.equalsIgnoreCase(name.trim()); }

    private void put(String user, String raw, long seen, boolean save) {
        String key = key(user);
        String name = clean(raw);
        if (key.isEmpty() || name.isEmpty()) return;
        Entry known = people.get(key);
        boolean gone = known != null && known.gone && seen != LIVE;
        boolean same = known != null && name.equals(known.name);
        if (known != null && known.name != null && (known.seen > seen || (same && known.seen == seen))
                && known.gone == gone) return;
        Entry next = new Entry(key, name, seen, gone);
        people.put(key, next);
        // A newer sighting of the same name is not worth a disk write.
        if (save && (!same || seen == LIVE || known.gone != gone)) unsaved.put(key, next);
    }

    void addAll(ChatNames other) {
        for (Entry entry : other.people.values()) {
            offer(entry.user, entry.name, entry.seen);
            if (entry.gone) gone(entry.user);
        }
    }

    /** Null when no source has shown a usable name. */
    String get(String user) {
        Entry entry = people.get(key(user));
        return entry == null ? null : entry.name;
    }

    /** Keep a usable shown name. Replace a placeholder when a real name is known. */
    String label(String user, String shown) {
        if (!weak(shown)) return shown;
        String name = get(user);
        return name != null ? name : shown;
    }

    List<Entry> unsaved() { return new ArrayList<>(unsaved.values()); }
    void saved(List<Entry> written) { for (Entry entry : written) unsaved.remove(entry.user, entry); }
    void rewrite() { unsaved.putAll(people); }

    static String key(String user) {
        if (user == null || user.isEmpty()) return "";
        int start = user.charAt(0) == '@' ? 1 : 0;
        int end = user.indexOf(':');
        return user.substring(start, end < start ? user.length() : end);
    }

    private static String clean(String raw) {
        if (raw == null) return "";
        String name = raw.trim();
        if (name.regionMatches(true, 0, "u/", 0, 2)) name = name.substring(2);
        return weak(name) ? "" : name;
    }

    /** Blank, a raw account or room ID, or the text Reddit shows in place of a name. Any real name may replace it. */
    static boolean weak(String name) {
        if (name == null || name.trim().isEmpty()) return true;
        char first = name.charAt(0);
        if (first == '[') return DELETED.equalsIgnoreCase(name) || "[removed]".equalsIgnoreCase(name);
        if (first == '!') return name.indexOf(' ') < 0 && (name.indexOf(':') > 0 || name.length() > 16);
        String value = first == '@' ? name.substring(1) : name;
        if (!value.startsWith("t2_")) return false;
        int colon = value.indexOf(':');
        int end = colon < 0 ? value.length() : colon;
        for (int i = 3; i < end; i++) if (!Character.isLetterOrDigit(value.charAt(i))) return false;
        return true;
    }

    /**
     * The name one membership record gives its subject. Reddit attaches the profile of the event's sender, so it names
     * the member only when people wrote their own record.
     */
    static String retained(String user, String sender, JSONObject content, JSONObject unsigned) {
        JSONObject relations = unsigned == null ? null : unsigned.optJSONObject("m.relations");
        JSONObject profile = relations == null ? null : relations.optJSONObject("com.reddit.profile");
        if (profile != null && (sender == null || sender.isEmpty() || sender.equals(user))) {
            String name = clean(ChatRoomState.text(profile, "username"));
            if (!name.isEmpty()) return name;
        }
        String shown = clean(ChatRoomState.text(content, "displayname"));
        if (!shown.isEmpty()) return shown;
        JSONObject previous = unsigned == null ? null : unsigned.optJSONObject("prev_content");
        return clean(ChatRoomState.text(previous, "displayname"));
    }

    static String portrait(String user, String sender, JSONObject content, JSONObject unsigned) {
        JSONObject relations = unsigned == null ? null : unsigned.optJSONObject("m.relations");
        JSONObject profile = relations == null ? null : relations.optJSONObject("com.reddit.profile");
        if (profile != null && (sender == null || sender.isEmpty() || sender.equals(user))) {
            String snoovatar = ChatRoomState.image(ChatRoomState.text(profile, "snoovatar_url"));
            String icon = ChatRoomState.image(ChatRoomState.text(profile, "icon_url"));
            boolean nsfw = profile.optBoolean("is_nsfw", false);
            if (snoovatar != null || icon != null || nsfw) {
                return ChatCache.pickUserAvatar(user, snoovatar, icon, nsfw);
            }
        }
        return ChatRoomState.image(ChatRoomState.text(content, "avatar_url"));
    }
}
