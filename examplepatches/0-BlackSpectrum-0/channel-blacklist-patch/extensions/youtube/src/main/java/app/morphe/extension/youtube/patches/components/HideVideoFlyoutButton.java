/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.components;

import static app.morphe.extension.shared.StringRef.str;

import android.graphics.drawable.Drawable;

import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.spoof.SpoofAppVersionPatch;
import app.morphe.extension.youtube.patches.HiddenCardRows;
import app.morphe.extension.youtube.patches.VersionCheckPatch;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.FlyoutUtils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Adds "Hide video" to the video menu.
 */
@SuppressWarnings("unused")
public final class HideVideoFlyoutButton {

    private HideVideoFlyoutButton() {
    }

    public static int addFlyoutButton(Object flyoutPanel, int nextButtonIndex, String videoId) {
        if (!HiddenCardRows.isPatchIncluded() || !Settings.HIDE_VIDEO.get() || videoId.length() != 11) {
            return nextButtonIndex;
        }

        // The same icons as the "Add channel to blacklist" button.
        final Drawable icon = ResourceUtils.getDrawable(
                VersionCheckPatch.IS_20_31_OR_GREATER
                        && !SpoofAppVersionPatch.isSpoofingToLessThan("20.31.00")
                        ? "yt_outline_experimental_circle_slash_vd_theme_24"
                        : "yt_outline_trash_can_black_24"
        );
        return FlyoutUtils.addFlyoutButton(
                flyoutPanel,
                icon,
                str(HiddenVideos.isHidden(videoId)
                        ? "morphe_hide_video_flyout_remove"
                        : "morphe_hide_video_flyout_add"),
                v -> {
                    // Read before the menu closes, which clears it.
                    final String channelName = FlyoutUtils.getFlyoutChannelName();
                    FlyoutUtils.dismissFlyout();
                    final boolean hidden = HiddenVideos.toggle(videoId, channelName);
                    Utils.showToastShort(str(hidden
                            ? "morphe_hide_video_hidden"
                            : "morphe_hide_video_shown"));
                    FeedVideoCardsPatch.refreshCards();
                },
                nextButtonIndex
        );
    }
}
