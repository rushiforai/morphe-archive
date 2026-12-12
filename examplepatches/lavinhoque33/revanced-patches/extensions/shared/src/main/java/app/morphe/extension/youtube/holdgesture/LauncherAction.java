/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 *
 * Ported from Morphe's "Hold gesture" launcher:
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches/pull/5134
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.holdgesture;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.view.View;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.SaveToWatchLaterPatch;
import app.morphe.extension.youtube.patches.overlaybutton.AlwaysRepeatButton;
import app.morphe.extension.youtube.patches.utils.AlwaysRepeatPatch;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.utils.VideoUtils;

/**
 * What an item of the launcher does with the video that plays.
 * The names are the values of the settings that put actions into the launcher.
 * <p>
 * Every action uses what the app already has: the always repeat of the overlay buttons, the Watch later
 * request, and the copy of the link with the time. Only the screen lock and the saved frame are the
 * launcher's own, since there is nothing of them elsewhere.
 */
public enum LauncherAction {
    /** Keeps touches from the app until the screen is unlocked again. */
    SCREEN_LOCK,
    /** Always repeat, the same state the always repeat button of the player controls shows. */
    LOOP,
    /** Saves the picture of the video as an image. */
    SCREENSHOT,
    WATCH_LATER,
    /** Copies a link that opens the video at the time of now. */
    TIMESTAMP_URL;

    /** What an action needs from the player. */
    interface Host {
        void lockScreen();

        /** A view inside of the player, if there is a player. */
        @Nullable
        View playerView();

        /** Shows that a picture of the video was taken. */
        void flashShutter();
    }

    /**
     * @return False if the patch that the action belongs to was not used on the app.
     */
    public boolean isAvailable() {
        return this != LOOP || AlwaysRepeatPatch.isPatchIncluded();
    }

    /**
     * @return Whether the action is something that is switched on now, and running it switches it off.
     */
    boolean isOn() {
        return this == LOOP && Settings.ALWAYS_REPEAT.get();
    }

    /** Says what running the action does now. */
    String label() {
        return str(switch (this) {
            case SCREEN_LOCK -> "morphe_hold_gesture_launcher_action_screen_lock";
            case LOOP -> isOn()
                    ? "morphe_hold_gesture_launcher_action_loop_off"
                    : "morphe_hold_gesture_launcher_action_loop";
            case SCREENSHOT -> "morphe_hold_gesture_launcher_action_screenshot";
            case WATCH_LATER -> "morphe_save_to_watch_later_flyout_title";
            case TIMESTAMP_URL -> "morphe_hold_gesture_launcher_action_timestamp_url";
        });
    }

    void run(Host host) {
        switch (this) {
            case SCREEN_LOCK -> host.lockScreen();
            case LOOP -> AlwaysRepeatButton.toggleRepeatFromLauncher();
            case SCREENSHOT -> VideoFrameSaver.save(host.playerView(), host::flashShutter);
            case WATCH_LATER -> saveToWatchLater();
            case TIMESTAMP_URL -> VideoUtils.copyUrl(true);
        }
    }

    private static void saveToWatchLater() {
        // The request gives no answer without a connection, which would look like nothing happened.
        if (!Utils.isInternetReachable()) {
            Utils.showToastShort(str("morphe_save_to_watch_later_error_toast"));
            return;
        }
        SaveToWatchLaterPatch.saveVideo(VideoInformation.getVideoId());
    }
}
