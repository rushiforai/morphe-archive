package app.tweakbox.extension.reddit;

import java.util.List;
import java.util.function.Function;

/** An exact, single-community blank search. Never infer scope from search text. */
final class SignedOutSearch {
    static final String RESULTS = "com.reddit.search.combined.ui.CombinedSearchResultsScreen";

    private SignedOutSearch() {}

    static CommunityRoute lookup(Iterable<CommunityRoute> parents, String name, String generation) {
        if ((name == null) == (generation == null)) return null;
        for (CommunityRoute route : parents) {
            if (route.publicId != null && (name != null ? route.name.equalsIgnoreCase(name)
                    : route.generation.equals(generation))) return route;
        }
        return null;
    }

    static String community(Object operation) {
        List<?> filters = emptySearchFilters(operation);
        return filters == null ? null : community(filters, SignedOutSearch::key, SignedOutSearch::value);
    }

    static String community(List<?> filters, Function<Object, Object> key, Function<Object, Object> value) {
        String name = null;
        for (Object input : filters) {
            if (input == null) return null;
            Object field = key.apply(input);
            if ("author_names".equals(field) || "multireddit_label".equals(field)) return null;
            if (!"subreddit_names".equals(field)) continue;
            Object target = value.apply(input);
            if (name != null || !(target instanceof String)) return null;
            name = (String) target;
            if (name.startsWith("r/")) name = name.substring(2);
            if (!name.matches("[A-Za-z0-9_]{2,21}")) return null;
        }
        return name;
    }

    static String destination(Object screen) { throw new IllegalStateException(); }
    private static List<?> emptySearchFilters(Object operation) { throw new IllegalStateException(); }
    private static Object key(Object input) { throw new IllegalStateException(); }
    private static Object value(Object input) { throw new IllegalStateException(); }
}
