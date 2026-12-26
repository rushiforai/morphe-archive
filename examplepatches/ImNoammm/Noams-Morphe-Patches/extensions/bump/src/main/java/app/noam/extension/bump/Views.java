package app.noam.extension.bump;

/**
 * Bump tells a friend when you open their profile (their "Profile viewers") and when you look at them on the map
 * (their "Map viewers", the "x looked at you" count). With "Hide that I looked" on:
 *  - the profile-view and per-friend focus calls the app makes are skipped as if they had worked ({@link #skip});
 *  - the batch report the core sends by itself for the friends framed on the map is stopped inside the core, before it
 *    reaches the server ({@link MapLooks}).
 * The profile and the map still load through their own calls.
 */
public final class Views {
    static final String KEY = "hide_views";
    private static final String CANT_HIDE = "Hide that I looked can't hide the map's \"looked at you\" count in this Bump version.";

    private Views() {
    }

    static boolean hidden() {
        return Utils.getBoolean(KEY, false);
    }

    /** True when an app call that tells a friend you looked must be skipped. */
    public static boolean skip() {
        return hidden();
    }

    /**
     * Right before the core subscribes to the map's viewport, which is when it starts reporting a look at every friend
     * framed there. The block is (re)applied here, so it's set before the first friends are picked, and again every
     * time the map re-subscribes (a cold start, or Bump reopened from the background).
     */
    public static void choosingFriends() {
        boolean hidden = hidden();
        if (!MapLooks.hide(hidden) && hidden) Utils.toast(CANT_HIDE);
    }

    /** The switch, live: a report that's already set up follows it too. Finding it takes a moment the first time. */
    static void refresh() {
        new Thread(() -> {
            boolean hidden = hidden();
            if (!MapLooks.hide(hidden) && hidden) Utils.toast(CANT_HIDE);
        }, "NoamViews").start();
    }
}
