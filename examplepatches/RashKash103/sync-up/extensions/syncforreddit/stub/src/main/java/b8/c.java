package b8;

/**
 * Sync's `PerSubViewModeHelper`: the view each feed that has one of its own is drawn in, by the
 * feed's name in lower case, kept in the account's settings as `per_sub_views_`. A feed with no
 * entry follows the default. Compile only.
 */
public final class c {
    private c() {}

    /** @return The view the feed is drawn in: its own where it has one, else the default. */
    public static int b(String feed) {
        return 0;
    }

    /** @return Whether the feed has a view of its own. */
    public static boolean c(String feed) {
        return false;
    }

    /** Takes a feed's own view away, so it follows the default. */
    public static void f(String feed) {
    }

    /** Gives a feed a view of its own. */
    public static void h(String feed, int viewMode) {
    }
}
