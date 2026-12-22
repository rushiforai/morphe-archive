package app.tweakbox.extension.reddit;

import java.util.List;
import java.util.function.Function;

/**
 * Which searches go signed out: all of them by choice, or an exact blank search of one public community. Never infer
 * scope from search text.
 */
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

    /** Route kind for {@link SignedOutSettings#searchesSignedOut}. */
    static final String ANY = "search";

    /** Searches only. Suggestions and history keep their own signed-in requests, so past searches still show. */
    static boolean isSearch(String operation) {
        return "DynamicSearch".equals(operation) || "SearchTrendDetail".equals(operation)
                || "SearchComments".equals(operation);
    }

    /** The route of any search while the setting is on, except one of the own profile. */
    static String route(Object operation) {
        if (operation == null || !TweakboxNetwork.signedOutInstalled()
                || !SignedOutSettings.searchesSignedOut(SignedOutSession.appContext())
                || SignedOutEntry.isLoggedOut()) return null;
        String type = operation.toString();
        int end = type.indexOf('(');
        if (end <= 0 || !type.startsWith("Query", Math.max(0, end - 5))
                || !isSearch(type.substring(0, end - 5))) return null;
        List<?> filters = searchFilters(operation);
        return filters != null && ownProfile(filters, SignedOutSearch::key, SignedOutSearch::value,
                name -> SignedOutEntry.ownsProfile(name, PersonalLists.owner())) ? null : ANY + ":";
    }

    static boolean ownProfile(List<?> filters, Function<Object, Object> key, Function<Object, Object> value,
                              java.util.function.Predicate<String> owns) {
        for (Object input : filters) {
            if (input == null || !"author_names".equals(key.apply(input))) continue;
            Object target = value.apply(input);
            if (target instanceof List && ((List<?>) target).size() == 1) target = ((List<?>) target).get(0);
            if (target instanceof String && owns.test(NativeSearchReplay.normalizeAuthor((String) target))) return true;
        }
        return false;
    }

    /** The filters of a results search, or null for any other operation. */
    private static List<?> searchFilters(Object operation) { throw new IllegalStateException(); }
    static String destination(Object screen) { throw new IllegalStateException(); }
    private static List<?> emptySearchFilters(Object operation) { throw new IllegalStateException(); }
    private static Object key(Object input) { throw new IllegalStateException(); }
    private static Object value(Object input) { throw new IllegalStateException(); }
}
