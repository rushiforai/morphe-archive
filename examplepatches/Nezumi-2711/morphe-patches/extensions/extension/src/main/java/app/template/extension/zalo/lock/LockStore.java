package app.template.extension.zalo.lock;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * The per-chat lock settings as the string set kept in preferences: one entry {@code <mode>:<thread id>}
 * per locked chat, where the thread id is a user id or {@code group_<id>} and the mode is
 * {@link #SHARE_ONLY} or {@link #ALWAYS}. Unlocked chats have no entry. Android-free, so it is unit
 * tested on the JVM.
 */
public final class LockStore {
    private LockStore() { }

    /** No lock. */
    public static final int OFF = 0;
    /** The chat is listed in the share sheet, but choosing it as a target asks for authentication. */
    public static final int SHARE_ONLY = 1;
    /** Opening the chat asks for authentication; notifications and previews are masked too. */
    public static final int ALWAYS = 2;

    private static final char SEPARATOR = ':';

    /** The stored form of one lock; null for {@link #OFF}, an unknown mode or a blank id. */
    public static String encode(String id, int mode) {
        if (isBlank(id) || (mode != SHARE_ONLY && mode != ALWAYS)) return null;
        return mode + String.valueOf(SEPARATOR) + id;
    }

    /** Thread id of a stored entry; null when the entry is malformed. */
    public static String idOf(String entry) {
        int split = entry == null ? -1 : entry.indexOf(SEPARATOR);
        if (split != 1) return null;
        String id = entry.substring(2);
        return isBlank(id) ? null : id;
    }

    /** Mode of a stored entry; {@link #OFF} when the entry is malformed. */
    public static int modeOf(String entry) {
        if (idOf(entry) == null) return OFF;
        int mode = entry.charAt(0) - '0';
        return mode == SHARE_ONLY || mode == ALWAYS ? mode : OFF;
    }

    /** Thread id to mode of every well-formed entry, in stored order; the last entry of an id wins. */
    public static Map<String, Integer> parse(Collection<String> entries) {
        Map<String, Integer> result = new LinkedHashMap<>();
        if (entries == null) return result;
        for (String entry : entries) {
            String id = idOf(entry);
            int mode = modeOf(entry);
            if (id != null && mode != OFF) result.put(id, mode);
        }
        return result;
    }

    /** Mode of one chat; {@link #OFF} when it has no entry. */
    public static int mode(Collection<String> entries, String id) {
        if (isBlank(id) || entries == null) return OFF;
        Integer mode = parse(entries).get(id);
        return mode == null ? OFF : mode;
    }

    /** A copy of {@code entries} where {@code id} has {@code mode} ({@link #OFF} drops it); other chats keep their order. */
    public static Set<String> with(Collection<String> entries, String id, int mode) {
        Map<String, Integer> locks = parse(entries);
        if (!isBlank(id)) {
            if (mode == SHARE_ONLY || mode == ALWAYS) locks.put(id, mode);
            else locks.remove(id);
        }
        Set<String> result = new LinkedHashSet<>();
        for (Map.Entry<String, Integer> lock : locks.entrySet()) result.add(encode(lock.getKey(), lock.getValue()));
        return result;
    }

    private static boolean isBlank(String id) {
        return id == null || id.isEmpty();
    }
}
