// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.extension.x;

import java.util.ArrayList;

import app.mypatches.extension.x.settings.Setting;

/** "Show view count": keeps the view count where X replaces it with the Grok or Dislike button. */
@SuppressWarnings("unused")
public final class ViewCount {
    private ViewCount() {
    }

    /** Injected after each read of X's "Grok replaces view count" switch. */
    public static boolean grokReplacesViewCount(boolean original) {
        return original && !Setting.TIMELINE_VIEW_COUNT.get();
    }

    /** Injected before X puts the Dislike action in place of [viewCount]. */
    public static void beforeDislike(ArrayList<Object> actions, Object viewCount) {
        if (Setting.COMMENT_VIEW_COUNT.get()) actions.add(viewCount);
    }
}
