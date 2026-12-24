package app.tweakbox.extension.reddit;

import java.util.List;

/** Recent-query list rules: newest first, no case-insensitive duplicates, bounded. */
final class ChatSearchRecents {
    private static final int MAX_QUERY_LENGTH = 256;

    private ChatSearchRecents() {}

    static void remember(List<String> recents, String query, int max) {
        if (query.isEmpty() || query.length() > MAX_QUERY_LENGTH) return;
        recents.removeIf(query::equalsIgnoreCase);
        recents.add(0, query);
        if (recents.size() > max) recents.remove(recents.size() - 1);
    }
}
