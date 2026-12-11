package app.template.extension.zalo.share;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Which conversations the share sheet pins: Zalo's natively pinned conversations plus the ones added by
 * hand, minus the ones removed by hand. A manual choice is always recorded, so a later native pin or
 * unpin never overrides it. Conversation ids are Zalo's thread ids (a user id, or {@code group_<id>}).
 * Android-free, so it is unit tested on the JVM.
 */
public final class PinnedChats {
    private PinnedChats() { }

    /** The pinned set: (native + added) - removed. Null collections count as empty; blank ids are dropped. */
    public static Set<String> effective(Collection<String> nativePinned, Collection<String> added, Collection<String> removed) {
        Set<String> result = new LinkedHashSet<>();
        addAll(result, nativePinned);
        addAll(result, added);
        if (removed != null) result.removeAll(removed);
        return result;
    }

    public static boolean isPinned(String id, Collection<String> nativePinned, Collection<String> added, Collection<String> removed) {
        if (isBlank(id)) return false;
        if (removed != null && removed.contains(id)) return false;
        return contains(nativePinned, id) || contains(added, id);
    }

    /**
     * Records the manual choice that makes {@code id} pinned ({@code pin}) or not pinned, in place:
     * pinning adds it to {@code added} and takes it out of {@code removed}; unpinning does the opposite.
     */
    public static void setPinned(String id, boolean pin, Set<String> added, Set<String> removed) {
        if (isBlank(id)) return;
        if (pin) {
            added.add(id);
            removed.remove(id);
        } else {
            removed.add(id);
            added.remove(id);
        }
    }

    /** Row id of the shortcut strip ("new group", "story", ...) that opens the share list in Zalo. */
    static final String STRIP_ID = "-11";
    /** Row id of the divider Zalo puts between sections. */
    public static final String DIVIDER_ID = "-8";

    /**
     * Where the Pinned section goes in the share list, given the ids of its rows built so far: the top,
     * or right after the shortcut strip (and the divider after it) when the list starts with one.
     */
    public static int sectionIndex(java.util.List<String> rowIds) {
        int strip = rowIds.indexOf(STRIP_ID);
        if (strip < 0) return 0;
        int index = strip + 1;
        if (index < rowIds.size() && DIVIDER_ID.equals(rowIds.get(index))) index++;
        return index;
    }

    private static void addAll(Set<String> into, Collection<String> from) {
        if (from == null) return;
        for (String id : from) {
            if (!isBlank(id)) into.add(id);
        }
    }

    private static boolean contains(Collection<String> from, String id) {
        return from != null && from.contains(id);
    }

    private static boolean isBlank(String id) {
        return id == null || id.isEmpty();
    }
}
