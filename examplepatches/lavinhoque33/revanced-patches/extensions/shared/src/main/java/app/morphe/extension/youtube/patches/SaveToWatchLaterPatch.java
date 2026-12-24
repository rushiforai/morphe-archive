/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.text.TextUtils;

import app.morphe.extension.shared.innertube.utils.AuthUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.feed.FeedPatch;
import app.morphe.extension.youtube.patches.utils.requests.SaveToWatchLaterRequest;

@SuppressWarnings("unused")
public final class SaveToWatchLaterPatch {

    public static final String WATCH_LATER_PLAYLIST_ID = "WL";

    /**
     * If the player is not active, the layout may break.
     * Use it only when it is guaranteed to be used in situations where the player is active.
     */
    private static volatile SaveToWatchLaterRequest saveToWatchLaterRequest;

    // Modified at patch time only when Save to Watch later is included.
    private static boolean isPatchIncluded() {
        return false;
    }

    public static boolean shouldAddFeedMenuItem(String title) {
        // A hidden native entry must not be replaced with our fallback.
        return isPatchIncluded() && FeedPatch.hideFlyoutMenu(title) != null;
    }

    public static void saveVideo(String videoId) {
        // Prevent a new request until the previous (if exists) is not done.
        if (saveToWatchLaterRequest != null && !saveToWatchLaterRequest.fetchIsDone()) {
            return;
        }
        if (AuthUtils.isNotLoggedIn()) {
            Utils.showToastShort(str("morphe_queue_manager_check_failed_auth"));
            return;
        }
        if (TextUtils.isEmpty(videoId)) {
            Utils.showToastShort(str("morphe_queue_manager_check_failed_video_id"));
            return;
        }
        try {
            Utils.runOnBackgroundThread(() -> {
                var account = AuthUtils.getAccountSnapshot();
                saveToWatchLaterRequest = SaveToWatchLaterRequest.fetchRequest(
                        videoId,
                        account.getRequestHeader()
                );
                Boolean result = saveToWatchLaterRequest.getResult();
                if (result != null) {
                    Utils.runOnMainThread(() -> FeedVideoActionsPatch.updateSaved(account.getEpoch(), videoId, true));
                    Utils.showToastShort(str(result
                            ? "morphe_save_to_watch_later_success_toast"
                            : "morphe_save_to_watch_later_already_exists_toast"));
                } else {
                    Logger.printDebug(() -> "Could not save video, save to Watch later results are null: " + videoId);
                }
            });
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not fetch save to Watch later request", ex);
            Utils.showToastShort(str("morphe_save_to_watch_later_error_toast"));
        }
    }
}
