package app.bin0culars.extension.reddit;

import app.bin0culars.extension.reddit.settings.BinocularsMods;

public final class CollapsedHeadersPatch {

    private CollapsedHeadersPatch() {}

    public static boolean initialHeaderExpanded(boolean expanded) {
        if (BinocularsMods.isEnabled("collapsed_page_headers")) {
            return false;
        }
        return expanded;
    }

    public static boolean collapseSubredditHeader(boolean subscriber, boolean moderator) {
        if (BinocularsMods.isEnabled("collapsed_page_headers")) {
            return true;
        }
        return subscriber && !moderator;
    }
}
