package com.laurencedawson.reddit_sync.singleton;

/**
 * Sync's own settings, read for the few that this bundle follows rather than writes. The class and the fields keep their names; only the getter is renamed.
 *
 * <p>Compile only.
 */
public class SettingsSingleton {
    /** The settings as they stand. */
    public static Settings x() {
        return null;
    }

    /** The one instance, through which a setting is read by its key. */
    public static SettingsSingleton d() {
        return null;
    }

    /** A setting kept as a number, read by its key. */
    public int e(String key) {
        return 0;
    }

    /** Keeps a setting as text, by its key, as Sync's own lists do. */
    public void C(String key, String value) {
    }

    /** Reads every setting in again, after one has been kept. */
    public static void s() {
    }

    public static class Settings {
        /** {@code Show FAB}. */
        public boolean mainFab;
        /** {@code Navigation bar} under Comments: whether the bar is shown at all. */
        public boolean commentNavBar;
        /** {@code Navigation bar position} under Comments: 0 left, 1 center, 2 right. */
        public int commentNavigationPosition;

        /** {@code Autohide FAB}, which is the one that hides it as a feed scrolls. */
        public boolean mainFabAutohide;

        /** {@code Use colorful backgrounds}, behind a picture in the viewer. */
        public boolean imageColorfulBackground;
    }
}
