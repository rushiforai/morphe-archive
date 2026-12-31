// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.extension.x.settings;

import android.content.Context;
import android.content.SharedPreferences;

/** The switches of My Patches. Every one is on by default: selecting a patch turns it on. */
public enum Setting {
    DISABLE_VIDEO_LOOP(
            "disable_video_loop", Group.VIDEO, "Stop videos at the end",
            "Pauses a video when it ends instead of repeating it. GIFs keep looping.", false),
    VIDEO_SCREEN_TIMEOUT(
            "video_screen_timeout", Group.VIDEO, "Let the screen turn off",
            "When no video is playing, the phone's own screen timeout applies.", false),
    CLOSE_POPUP(
            "close_popup", Group.VIDEO, "Close the popup at the end",
            "Closes the popup player when its video ends, inside X and outside it.", false),
    TIMELINE_VIEW_COUNT(
            "timeline_view_count", Group.POSTS, "Views on timeline posts",
            "Shows the view count where X shows the Grok button instead.", true),
    COMMENT_VIEW_COUNT(
            "comment_view_count", Group.POSTS, "Views on comments",
            "Shows the view count next to the Dislike button that replaces it.", true);

    public enum Group {
        VIDEO("Video"),
        POSTS("Posts");

        final String title;

        Group(String title) {
            this.title = title;
        }
    }

    private static final String PREFERENCES = "mypatches_settings";

    private static volatile SharedPreferences preferences;

    final String key;
    final Group group;
    final String title;
    final String summary;
    /** X reads the value once per screen, so a change shows up after a restart. */
    final boolean needsRestart;

    Setting(String key, Group group, String title, String summary, boolean needsRestart) {
        this.key = key;
        this.group = group;
        this.title = title;
        this.summary = summary;
        this.needsRestart = needsRestart;
    }

    /** Injected at the start of X's Application.onCreate. */
    public static void init(Context context) {
        preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    public boolean get() {
        SharedPreferences current = preferences;
        return current == null || current.getBoolean(key, true);
    }

    void set(boolean value) {
        SharedPreferences current = preferences;
        if (current != null) current.edit().putBoolean(key, value).apply();
    }

    /** Writes pending changes to disk; used right before the process is restarted. */
    @SuppressWarnings("ApplySharedPref")
    static void flush() {
        SharedPreferences current = preferences;
        if (current != null) current.edit().commit();
    }

    /** Whether the patch behind this switch was selected when the app was patched. */
    boolean isIncluded() {
        switch (this) {
            case DISABLE_VIDEO_LOOP:
                return IncludedPatches.disableVideoLoop();
            case VIDEO_SCREEN_TIMEOUT:
                return IncludedPatches.videoScreenTimeout();
            case CLOSE_POPUP:
                return IncludedPatches.closePopup();
            default:
                return IncludedPatches.showViewCount();
        }
    }
}
