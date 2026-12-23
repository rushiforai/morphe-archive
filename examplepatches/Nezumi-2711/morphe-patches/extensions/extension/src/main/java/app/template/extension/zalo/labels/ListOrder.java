package app.template.extension.zalo.labels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Puts Zalo's Messages list back in one order. Zalo joins its "Ưu tiên" and "Khác" halves one after the
 * other, so a conversation in the second half never rises above the first. Android-free, so it is unit
 * tested on the JVM.
 */
final class ListOrder {
    private ListOrder() { }

    /** What the order needs to know about a row. */
    interface Rows<T> {
        String uid(T row);
        boolean isConversation(T row);
        boolean isPinned(T row);
        long time(T row);
    }

    /**
     * Rows in {@code positions} (Zalo's place of each thread id before the split) follow it. Conversations
     * it does not know go in by time, below the pinned ones; any other row (banners, ads) keeps its index.
     */
    static <T> List<T> restore(List<T> items, Map<String, Integer> positions, Rows<T> rows) {
        if (positions.isEmpty()) return items;
        // Sorted by key, so a row's thread id (a reflective call) is read once.
        TreeMap<Integer, List<T>> known = new TreeMap<>();
        List<T> unknown = new ArrayList<>();
        List<Integer> fixed = new ArrayList<>();
        for (int index = 0; index < items.size(); index++) {
            T row = items.get(index);
            String uid = rows.uid(row);
            Integer position = uid == null || uid.isEmpty() ? null : positions.get(uid);
            if (position != null) known.computeIfAbsent(position, key -> new ArrayList<>()).add(row);
            else if (rows.isConversation(row)) unknown.add(row);
            else fixed.add(index);
        }
        List<T> ordered = new ArrayList<>(items.size());
        for (List<T> same : known.values()) ordered.addAll(same);
        for (T row : unknown) ordered.add(placeByTime(ordered, row, rows), row);
        // Ascending, so every row lands on the index it had.
        for (int index : fixed) ordered.add(index, items.get(index));
        return ordered;
    }

    private static <T> int placeByTime(List<T> ordered, T row, Rows<T> rows) {
        for (int index = 0; index < ordered.size(); index++) {
            T other = ordered.get(index);
            if (!rows.isConversation(other) || rows.isPinned(other)) continue;
            if (rows.isPinned(row) || rows.time(other) < rows.time(row)) return index;
        }
        return ordered.size();
    }
}
