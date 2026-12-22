package app.tweakbox.extension.reddit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Thread-safe in-memory per-list store for Live mode (zero SQLite writes). */
final class PersonalSessionStore {
    private static String owner;
    private static final Map<String, List<ListRecord>> LISTS = new LinkedHashMap<>();

    private PersonalSessionStore() {}

    static synchronized void bind(String nextOwner) {
        if (Objects.equals(nextOwner, owner)) return;
        owner = nextOwner;
        LISTS.clear();
    }

    static synchronized void clear(String targetOwner, String list) {
        if (targetOwner == null || !targetOwner.equals(owner) || list == null) return;
        LISTS.remove(list);
    }

    static synchronized void clearAll(String targetOwner) {
        if (targetOwner == null || !targetOwner.equals(owner)) return;
        LISTS.clear();
    }

    static synchronized void store(String targetOwner, String list, List<ListRecord> rows, boolean older) {
        if (targetOwner == null || !targetOwner.equals(owner) || list == null || rows == null || rows.isEmpty()) {
            return;
        }
        List<ListRecord> target = LISTS.get(list);
        if (target == null) {
            target = new ArrayList<>();
            LISTS.put(list, target);
        }
        if (older) {
            final Set<String> existing = new HashSet<>(target.size() * 2);
            for (ListRecord row : target) {
                if (row != null && row.id != null) existing.add(row.id);
            }
            for (ListRecord row : rows) {
                if (row == null || row.id == null || existing.contains(row.id)) continue;
                target.add(row);
                existing.add(row.id);
            }
            return;
        }
        final Map<String, ListRecord> merged = new LinkedHashMap<>(rows.size() + target.size());
        for (ListRecord row : rows) {
            if (row == null || row.id == null || merged.containsKey(row.id)) continue;
            merged.put(row.id, row);
        }
        for (ListRecord row : target) {
            if (row == null || row.id == null || merged.containsKey(row.id)) continue;
            merged.put(row.id, row);
        }
        LISTS.put(list, new ArrayList<>(merged.values()));
    }

    static synchronized void remove(String targetOwner, String list, String id) {
        if (targetOwner == null || !targetOwner.equals(owner) || list == null || id == null) return;
        final List<ListRecord> target = LISTS.get(list);
        if (target == null) return;
        for (Iterator<ListRecord> it = target.iterator(); it.hasNext(); ) {
            final ListRecord row = it.next();
            if (row != null && id.equals(row.id)) it.remove();
        }
    }

    static synchronized void replaceAll(String targetOwner, String list, List<ListRecord> rows) {
        if (targetOwner == null || !targetOwner.equals(owner) || list == null) return;
        if (rows == null || rows.isEmpty()) {
            LISTS.remove(list);
            return;
        }
        final Map<String, ListRecord> dedup = new LinkedHashMap<>(rows.size());
        for (ListRecord row : rows) {
            if (row == null || row.id == null || dedup.containsKey(row.id)) continue;
            dedup.put(row.id, row);
        }
        if (dedup.isEmpty()) LISTS.remove(list);
        else LISTS.put(list, new ArrayList<>(dedup.values()));
    }

    static synchronized List<ListRecord> matches(
            String targetOwner,
            String list,
            String[] words,
            int offset,
            int limit,
            boolean allowAdult
    ) {
        return matches(targetOwner, list, words, offset, limit, allowAdult, null, null);
    }

    static synchronized List<ListRecord> matches(String targetOwner, String list, String[] words,
            int offset, int limit, boolean allowAdult, PersonalFilters.Selection filter, PersonalFilters.Choices names) {
        if (targetOwner == null || !targetOwner.equals(owner) || list == null || limit <= 0) {
            return Collections.emptyList();
        }
        final List<ListRecord> target = LISTS.get(list);
        if (target == null || target.isEmpty()) return Collections.emptyList();
        final String[] safeWords = words == null ? new String[0] : words;
        int skip = Math.max(0, offset);
        final List<ListRecord> hits = new ArrayList<>();
        for (ListRecord row : target) {
            if (hits.size() == limit && names.stopAfterPage()) break;
            if (row == null || row.adult && !allowAdult) continue;
            if (!row.matches(safeWords, null, null, null)) continue;
            if (names != null) names.add(row.community, row.author);
            if (hits.size() == limit) continue;
            if (filter != null && (!filter.matches(row) || !filter.matchesSource(row.meta()))) continue;
            if (skip > 0) {
                skip--;
                continue;
            }
            hits.add(row);
            if (hits.size() == limit && names == null) break;
        }
        return hits;
    }
}
