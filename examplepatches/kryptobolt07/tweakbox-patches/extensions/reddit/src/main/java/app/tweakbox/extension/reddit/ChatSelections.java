package app.tweakbox.extension.reddit;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Immutable picker state shared with search workers. Keep display order and match by stable ID. */
final class ChatSelections {
    static final ChatSelections EMPTY = new ChatSelections(Collections.emptyMap());
    private final Map<String, String> entries;
    private final Set<String> authors = new HashSet<>();

    private ChatSelections(Map<String, String> entries) {
        this.entries = entries;
        for (String name : entries.values()) {
            String folded = ChatSearchIndex.fold(name);
            if (folded.startsWith("u/")) folded = folded.substring(2);
            if (!folded.isEmpty()) authors.add(folded);
        }
    }

    static ChatSelections of(Iterable<String> ids) {
        Map<String, String> entries = new LinkedHashMap<>();
        for (String id : ids) entries.put(id, "");
        return entries.isEmpty() ? EMPTY : new ChatSelections(entries);
    }

    ChatSelections toggle(String id, String name) {
        if (id == null || id.isEmpty()) return EMPTY;
        Map<String, String> next = new LinkedHashMap<>(entries);
        if (contains(id)) next.remove(id);
        else next.put(id, name);
        return next.isEmpty() ? EMPTY : new ChatSelections(next);
    }

    Set<String> ids() { return Collections.unmodifiableSet(entries.keySet()); }
    boolean contains(String id) { return entries.containsKey(id); }
    boolean matchesAuthor(String author) { return authors.contains(author); }
    String name(String id) { return entries.get(id); }
    String latest() {
        String last = null;
        for (String id : entries.keySet()) last = id;
        return last;
    }
    String label() {
        String name = entries.get(latest());
        return entries.size() < 2 ? name : name + " +" + (entries.size() - 1);
    }

    String signature() {
        StringBuilder key = new StringBuilder();
        for (String id : entries.keySet()) key.append(id.length()).append(':').append(id);
        return key.toString();
    }
}
