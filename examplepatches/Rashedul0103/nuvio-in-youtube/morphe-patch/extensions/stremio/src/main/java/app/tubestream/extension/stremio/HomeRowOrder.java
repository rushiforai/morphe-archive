package app.tubestream.extension.stremio;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Order of the rows on Home. Plain Java so it can be checked without Android. */
final class HomeRowOrder {
    private HomeRowOrder() {}

    /**
     * Sorts the rows that exist now by the saved order. A row the order has never seen
     * goes to the top if it is a collection, otherwise to the bottom.
     */
    static List<String> apply(List<String> saved, List<String> present, Set<String> collections) {
        Set<String> left = new LinkedHashSet<>(present);
        if (saved.isEmpty()) return new ArrayList<>(left);
        List<String> known = new ArrayList<>();
        for (String key : saved) if (left.remove(key)) known.add(key);
        List<String> out = new ArrayList<>();
        for (String key : left) if (collections.contains(key)) out.add(key);
        out.addAll(known);
        for (String key : left) if (!collections.contains(key)) out.add(key);
        return out;
    }

    /** Saves a new order without losing the place of rows that are not loaded right now. */
    static List<String> merge(List<String> saved, List<String> visible) {
        Set<String> shown = new LinkedHashSet<>(visible);
        List<String> queue = new ArrayList<>(shown);
        List<String> out = new ArrayList<>();
        int next = 0;
        for (String key : saved) {
            if (!shown.contains(key)) out.add(key);
            else if (next < queue.size()) out.add(queue.get(next++));
        }
        while (next < queue.size()) out.add(queue.get(next++));
        return out;
    }

    /** Moves one item; every item in between shifts by one. */
    static <T> void move(List<T> list, int from, int to) {
        if (from < 0 || from >= list.size()) return;
        int target = Math.max(0, Math.min(list.size() - 1, to));
        list.add(target, list.remove(from));
    }
}
