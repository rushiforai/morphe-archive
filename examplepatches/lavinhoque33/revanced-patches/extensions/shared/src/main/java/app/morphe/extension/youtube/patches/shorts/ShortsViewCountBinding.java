/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 *
 * Ported from Morphe, https://github.com/MorpheApp/morphe-patches/pull/6558
 */

package app.morphe.extension.youtube.patches.shorts;

import androidx.annotation.Nullable;

/**
 * The Short that a page of the Shorts player shows, which is what the view count of the page is of.
 * <p>
 * The Shorts player keeps the pages of the Shorts next to the one shown, and reuses them for other Shorts, so
 * the Short of a page is only known for sure while it is shown in full, as the Short that is open. It stays
 * known while the footer of the page is the same, such as while the page is scrolled away, and is forgotten
 * when the page shows another Short, so a page never shows the count of another Short.
 */
final class ShortsViewCountBinding {
    /** The part of the page that must be in view for the page to be the one that is open. */
    private static final float SHOWN_IN_FULL_AREA = 0.9f;

    @Nullable
    private String videoId;
    /** The key of the footer when {@link #videoId} was set. If it changes, the page shows another Short. */
    private int footerKey;

    /**
     * @return If the page is in view, apart from a small part, such as the edge of the page above it.
     */
    static boolean isShownInFull(int visibleWidth, int visibleHeight, int width, int height) {
        if (width <= 0 || height <= 0) return false;

        return (long) visibleWidth * visibleHeight >= SHOWN_IN_FULL_AREA * width * height;
    }

    /**
     * @param openVideoId The Short that is open, or null if it is not known.
     * @param shownInFull If the page is in view, so it is the page of the Short that is open.
     * @param footerKey   {@link ShortsViewCount#getFooterKey(android.view.View)} of the page.
     * @return The Short of the page, or null if it is not known.
     */
    @Nullable
    String update(@Nullable String openVideoId, boolean shownInFull, int footerKey) {
        if (shownInFull && openVideoId != null) {
            videoId = openVideoId;
            this.footerKey = footerKey;
        } else if (videoId != null && this.footerKey != footerKey) {
            videoId = null;
        }
        return videoId;
    }

    /**
     * The page is attached again when the player builds it for a Short, so it is not known to show the Short
     * it showed before.
     */
    void reset() {
        videoId = null;
    }
}
