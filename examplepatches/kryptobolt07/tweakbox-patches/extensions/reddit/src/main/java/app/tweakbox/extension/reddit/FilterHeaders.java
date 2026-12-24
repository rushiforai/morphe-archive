package app.tweakbox.extension.reddit;

import java.util.Locale;

/**
 * The ids of the sort headers whose buttons we draw. Reddit builds these ids, and each tab that shares a header keeps
 * its own buttons by what follows the colon. {@link FilterPills} draws what these ids pick out.
 */
final class FilterHeaders {
    private FilterHeaders() {}

    /** Our sort header element on the Comments tab; Reddit draws it with its sort header, we draw the pill. */
    static final String COMMENT = "tweakbox_comment_filters";
    /** Reddit's sort header on History. The tabs pinned to one of its lists get that list's name after it. */
    static final String HISTORY = "history_sort_header";

    /** The header id for a list, or for History itself when {@code list} is null. */
    static String historyId(String list) {
        return list == null ? HISTORY : HISTORY + ":" + list;
    }

    /** Hidden, Upvoted or Downvoted for the signed-in owner whose tab this header belongs to, or null. */
    static String pinnedList(String element) {
        String owner = PersonalLists.owner();
        if (element == null || owner == null || !element.startsWith(HISTORY + ":")) return null;
        String list = element.substring(HISTORY.length() + 1);
        return FilterPills.enabled() && PersonalListOptions.active(owner, list) ? list : null;
    }

    /** Element id for our Comments tab sort header, scoped to one profile username when known. */
    static String commentId(String username) {
        if (username == null || username.isEmpty()) return COMMENT;
        return COMMENT + ":" + username.toLowerCase(Locale.ROOT);
    }

    static boolean isComment(String elementId) {
        return COMMENT.equals(elementId)
                || (elementId != null && elementId.startsWith(COMMENT + ":"));
    }

    static String commentScope(String element) {
        String prefix = COMMENT + ":";
        if (element != null && element.startsWith(prefix)) {
            String username = element.substring(prefix.length());
            if (!username.isEmpty()) return "u/" + username.toLowerCase(Locale.ROOT);
        }
        return ActivityFilters.profileScope();
    }

    /** True on the native History tab's sort header (Recent, or switched to Upvoted/Downvoted/Hidden). */
    static boolean isHistory(String element, String sortName) {
        return FilterPills.enabled()
                && PersonalLists.owner() != null
                && HISTORY.equals(element)
                && ("RECENT".equals(sortName)
                        || "UPVOTED".equals(sortName)
                        || "DOWNVOTED".equals(sortName)
                        || "HIDDEN".equals(sortName));
    }
}
