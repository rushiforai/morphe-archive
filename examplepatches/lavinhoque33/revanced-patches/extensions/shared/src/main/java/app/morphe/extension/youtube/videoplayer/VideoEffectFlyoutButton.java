/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5137
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.youtube.videoplayer;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.patches.VideoEffectDialog;
import app.morphe.extension.shared.patches.VideoEffectsPatch;
import app.morphe.extension.shared.ui.SheetBottomDialog;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.shorts.ShortsPatch;
import app.morphe.extension.youtube.patches.utils.FlyoutUtils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PipDismissHelper;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.RootView;
import app.morphe.extension.youtube.shared.ShortsPlayerState;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.utils.VideoUtils;

/**
 * Flyout menu item that opens the video effects.
 */
@SuppressWarnings("unused")
public class VideoEffectFlyoutButton {

    private static final int DIALOG_ANIMATION_DURATION = ResourceUtils.getInteger("fade_duration_fast");

    static {
        // A swipe can finish without a close-button callback. NONE also occurs during Shorts playback.
        PlayerType.getOnChange().addObserver(type -> {
            if (type == PlayerType.NONE && ShortsPlayerState.getCurrent().isClosed()) {
                VideoEffectsPatch.endPlayback();
            } else if (type.isMaximizedOrFullscreen()) {
                VideoEffectsPatch.onPlayerOpened();
            }
            return kotlin.Unit.INSTANCE;
        });
        ShortsPlayerState.getOnChange().addObserver(state -> {
            if (state.isClosed()) VideoEffectsPatch.endPlayback();
            else VideoEffectsPatch.onPlayerOpened();
            return kotlin.Unit.INSTANCE;
        });
    }

    /**
     * Adds a menu item to the player settings flyout menu.
     */
    public static int addFlyoutButton(Object flyoutPanel, int nextButtonIndex, boolean isTopFlyout) {
        if (Settings.VIDEO_EFFECT_FLYOUT_BUTTON.get() && isTopFlyout) {
            nextButtonIndex = FlyoutUtils.addFlyoutButton(
                    flyoutPanel,
                    ResourceUtils.getDrawable("morphe_ic_video_effect"),
                    str("morphe_video_effect_title"),
                    v -> {
                        FlyoutUtils.dismissFlyout();
                        showDialog(v.getContext());
                    },
                    nextButtonIndex
            );
        }
        return nextButtonIndex;
    }

    private static void showDialog(Context context) {
        try {
            SheetBottomDialog.SlideDialog dialog = VideoEffectDialog.create(
                    context,
                    BaseThemeUtils.getDialogBackgroundColor(),
                    DIALOG_ANIMATION_DURATION,
                    name -> VideoEffectsPatch.selectFromPlayer(playerId(RootView.isShortsActive()), name),
                    VideoEffectFlyoutButton::reloadVideo
            );
            PipDismissHelper.dismissOnPip(dialog);
            dialog.show();
        } catch (Exception ex) {
            Logger.printException(() -> "showDialog failure", ex);
        }
    }

    private static String playerId(boolean shorts) {
        return shorts ? VideoInformation.getVideoId() : VideoInformation.getStartingOrPlayingVideoId();
    }

    /**
     * Opens the video that plays again at the same position, which makes it use what changed before it starts.
     */
    static void reloadVideo(SheetBottomDialog.SlideDialog dialog) {
        reloadVideo(dialog, 0);
    }

    /**
     * @param dialog                Dialog to close, or null if there is none.
     * @param positionFloorSeconds  Position to resume from if the player reports an earlier one, which happens
     *                              when the video never started.
     */
    @SuppressWarnings("deprecation")
    static void reloadVideo(@Nullable SheetBottomDialog.SlideDialog dialog, long positionFloorSeconds) {
        Activity activity = Utils.getActivity();
        // A Short opened in the regular player must stay in that player.
        boolean shorts = RootView.isShortsActive();
        String videoId = playerId(shorts);
        if (activity == null || videoId.isEmpty()) {
            Utils.showToastShort(str("revanced_dismiss_player_not_available_toast"));
            return;
        }

        // Capture the position and playlist before dismissing the current player.
        Uri destination = reloadUri(videoId, VideoInformation.getPlaylistId(),
                Math.max(positionFloorSeconds, VideoInformation.getVideoTimeInSeconds()), shorts);
        if (dialog != null) {
            dialog.dismissWithoutAnimation();
        }
        String packageName = activity.getPackageName();
        var reload = VideoEffectsPatch.beginPlayerReload(videoId, () -> {
            if (shorts) ShortsPatch.keepEffectsReloadInShorts(videoId);
            VideoUtils.launchView(destination.toString(), packageName);
        });
        try {
            if (shorts) {
                // Close the reel itself so opening the same Short creates a renderer with the new effect.
                activity.onBackPressed();
            } else {
                VideoUtils.dismissPlayer();
            }

            Utils.runOnMainThreadDelayed(reload, 500);
        } catch (RuntimeException ex) {
            reload.cancel();
            throw ex;
        }
    }

    static Uri reloadUri(String videoId, String playlistId, long positionSeconds, boolean shorts) {
        // A youtu.be (watch) link always opens a regular player, even for a Short.
        if (shorts) {
            return new Uri.Builder().scheme("https").authority("www.youtube.com")
                    .appendPath("shorts").appendPath(videoId).build();
        }

        Uri.Builder watch = new Uri.Builder().scheme("https").authority("www.youtube.com")
                .appendPath("watch").appendQueryParameter("v", videoId);
        if (!playlistId.isEmpty()) {
            watch.appendQueryParameter("list", playlistId);
        }
        if (positionSeconds > 0) {
            watch.appendQueryParameter("t", Long.toString(positionSeconds));
        }
        return watch.build();
    }
}
