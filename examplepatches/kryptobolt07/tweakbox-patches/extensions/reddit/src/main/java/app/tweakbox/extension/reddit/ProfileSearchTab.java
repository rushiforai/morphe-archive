package app.tweakbox.extension.reddit;

import android.util.Log;

import java.util.Locale;

/**
 * Keeps the active supported profile tab when launching profile Search and preserves the active
 * Search tab when editing a profile-scoped query. Native defaults elsewhere stay untouched.
 */
@SuppressWarnings("unused")
public final class ProfileSearchTab {
    private static volatile Pending pending;

    private static final class Pending {
        final String owner, author, pane;

        Pending(String owner, String author, String pane) {
            this.owner = owner;
            this.author = author;
            this.pane = pane;
        }
    }

    private ProfileSearchTab() {}

    static void reset() {
        pending = null;
    }

    /** Called when a profile screen is opened or replaced, clearing any prior profile's tab context. */
    public static void onProfileScreenCreated() {
        pending = null;
    }

    /** Called from Profile's Search click handler with the handler object and profile userSubreddit. */
    public static void onProfileSearchClick(Object handler, String userSubreddit) {
        try {
            String paneName = handler == null ? null : activeTabName(handler);
            enteredFromProfile(userSubreddit, paneName);
        } catch (RuntimeException | LinkageError failure) {
            pending = null;
            Log.w("Tweakbox", "Profile search tab capture unavailable");
        }
    }

    static void enteredFromProfile(String userSubreddit, String paneName) {
        String author = NativeSearchReplay.normalizeAuthor(userSubreddit);
        String pane = mapProfileTab(paneName);
        if (author.isEmpty() || pane == null) {
            pending = null;
            return;
        }
        pending = new Pending(sessionKey(), author.toLowerCase(Locale.ROOT), pane);
    }

    /**
     * Resolves the target pane for a Search submit/edit when in {@code TypeaheadQueryMode.SEARCH}.
     * Returns {@code null} for non-profile searches (caller falls back to Reddit's native behavior),
     * or wraps the profile decision in a single-element sentinel via {@link #isProfileSearch}.
     */
    public static boolean isProfileSearch(Object resolver) {
        try {
            String userSubreddit = resolver == null ? null : resolverUserSubreddit(resolver);
            return !NativeSearchReplay.normalizeAuthor(userSubreddit).isEmpty();
        } catch (RuntimeException | LinkageError failure) {
            return false;
        }
    }

    /** Resolves the pane for a confirmed profile search submit or query edit. */
    public static String resolveForProfile(Object resolver) {
        try {
            if (resolver == null) return null;
            String userSubreddit = resolverUserSubreddit(resolver);
            Object origin = resolverRefinementOrigin(resolver);
            String refinementPane = origin == null ? null : refinementPane(origin);
            return resolve(userSubreddit, origin != null, refinementPane, null);
        } catch (RuntimeException | LinkageError failure) {
            Log.w("Tweakbox", "Profile search tab resolution unavailable");
            return null;
        }
    }

    static String resolve(String userSubreddit, boolean hasRefinementOrigin, String refinementPane,
                          String nativeResult) {
        String author = NativeSearchReplay.normalizeAuthor(userSubreddit);
        if (author.isEmpty()) return nativeResult;
        if (hasRefinementOrigin) {
            pending = null;
            String candidate = refinementPane == null ? "" : refinementPane.trim().toLowerCase(Locale.ROOT);
            return validatePane(author, candidate, nativeResult);
        }
        Pending current = pending;
        if (current == null || !current.owner.equals(sessionKey())
                || !current.author.equalsIgnoreCase(author)) {
            return nativeResult;
        }
        return validatePane(author, current.pane, nativeResult);
    }

    static String mapProfileTab(String paneName) {
        if (paneName == null) return null;
        switch (paneName.trim().toLowerCase(Locale.ROOT)) {
            case "profile_post":
                return "posts";
            case "profile_comment":
                return "comments";
            case "profile_saved_posts":
            case "profile_saved_comments":
                return PersonalSearch.SAVED;
            case "profile_history":
                return PersonalSearch.HISTORY;
            case "profile_hidden":
                return PersonalSearch.HIDDEN;
            case "profile_upvoted":
                return PersonalSearch.UPVOTED;
            case "profile_downvoted":
                return PersonalSearch.DOWNVOTED;
            default:
                return null;
        }
    }

    static String validatePane(String author, String candidate, String fallback) {
        if ("posts".equals(candidate) || "comments".equals(candidate) || "media".equals(candidate)) {
            return candidate;
        }
        if (PersonalSearch.listKey(candidate) != null) {
            return PersonalSearch.canUsePane(author, candidate) ? candidate : null;
        }
        return fallback;
    }

    private static String sessionKey() {
        String owner = PersonalLists.owner();
        return owner == null ? "" : owner;
    }

    // --- Patch-replaced bridge stubs (wired by ProfileSearchTab.kt) ---

    private static String activeTabName(Object handler) { throw new IllegalStateException(); }
    private static String resolverUserSubreddit(Object resolver) { throw new IllegalStateException(); }
    private static Object resolverRefinementOrigin(Object resolver) { throw new IllegalStateException(); }
    private static String refinementPane(Object origin) { throw new IllegalStateException(); }
}
