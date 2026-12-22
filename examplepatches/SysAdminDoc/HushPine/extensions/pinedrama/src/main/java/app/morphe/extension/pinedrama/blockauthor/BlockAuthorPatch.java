/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.blockauthor;

import app.morphe.extension.shared.Logger;

/**
 * Entry points called from patched PineDrama code.
 *
 * Everything here must stay cheap and must never throw: it runs on the feed's hot path.
 *
 * None of this is gated on a setting. The hooks only exist when a patch that needs to know
 * which video is on screen was applied, and each consumer decides for itself whether to act.
 */
public final class BlockAuthorPatch {
    private BlockAuthorPatch() {
    }

    /**
     * Called from {@code VideoAuthorInfoVM.paramSync2StateAccept} as the feed binds an item,
     * which it does ahead of the reader for the items either side.
     *
     * @param videoItemParams a {@code com.ss.android.ugc.aweme.feed.model.VideoItemParams}
     */
    public static void setCurrentVideoParams(Object videoItemParams) {
        try {
            CurrentVideoAuthor.update(videoItemParams);
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not track the current video author", ex);
        }
    }

    /**
     * Called from {@code PlayerController.onPlayProgressChange} with the id of the video that is
     * playing. This is what decides which of the bound items is on screen.
     *
     * @param controller the reporting PlayerController
     * @param awemeId the playing video's id
     */
    public static void setPlayingAweme(Object controller, String awemeId) {
        try {
            CurrentVideoAuthor.onPlaying(awemeId);
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not track the playing video", ex);
        }
    }
}
