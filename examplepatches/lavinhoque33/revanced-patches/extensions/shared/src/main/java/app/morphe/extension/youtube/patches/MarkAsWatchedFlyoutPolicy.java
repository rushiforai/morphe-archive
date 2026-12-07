/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import java.util.regex.Pattern;

/**
 * Decides if the menu that follows a feed button click is the menu of the single video of that click.
 * <p>
 * Marking a video adds it to the watch history, so a menu only gets Mark as watched when every evidence
 * agrees, and the item is hidden otherwise. The ids of a menu come from the payload of the last feed button
 * click. A button that opens no menu, such as the comment button of posts, leaves its ids behind, and the
 * menu of a playlist or a mix carries the thumbnail of its first video.
 */
final class MarkAsWatchedFlyoutPolicy {

    /**
     * @param videoId        The video of the payload of the click.
     * @param liveVideoId    The video of the payload now, which differs if another payload replaced it.
     * @param feedPayload    If the payload is the buffer of a feed element. The typed messages of the full
     *                       watch history and of playlists are not feed videos.
     * @param cardShowsVideo If the clicked view is the menu button of a video card, which shows this video.
     *                       A post, a playlist and a mix are not, and neither are the other buttons of a post.
     * @param clickAgeMs     Time from the click to the creation of the menu, which follows the click right away.
     */
    record Evidence(String videoId, String liveVideoId, boolean feedPayload, boolean cardShowsVideo,
                    long clickAgeMs) {
    }

    /**
     * A menu is created right after the click that opens it. An older click opened no menu,
     * and the menu that is created now was opened by something else.
     */
    static final long MAX_CLICK_AGE_MS = 3000;

    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile("[A-Za-z0-9_-]{11}");

    private MarkAsWatchedFlyoutPolicy() {
    }

    static boolean isConfirmed(Evidence evidence) {
        if (!VIDEO_ID_PATTERN.matcher(evidence.videoId()).matches()) {
            return false;
        }
        if (!evidence.videoId().equals(evidence.liveVideoId())) {
            return false;
        }
        if (!evidence.feedPayload() || !evidence.cardShowsVideo()) {
            return false;
        }

        return evidence.clickAgeMs() >= 0 && evidence.clickAgeMs() <= MAX_CLICK_AGE_MS;
    }
}
