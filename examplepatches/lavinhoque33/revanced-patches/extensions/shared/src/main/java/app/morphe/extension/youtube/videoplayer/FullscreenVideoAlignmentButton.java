/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.youtube.videoplayer;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.VideoVerticalAlignment;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerControlButton;
import app.morphe.extension.youtube.shared.PlayerType;

/**
 * The player button that cycles the vertical alignment of the fullscreen video.
 */
@SuppressWarnings("unused")
public class FullscreenVideoAlignmentButton {

    @Nullable
    private static PlayerControlButton instance;

    // The alignment of the icon on the button, which can differ from the setting until the button is shown again.
    @Nullable
    private static VideoVerticalAlignment shownAlignment;

    private static boolean isOverlayButtonEnabled() {
        if (!Settings.FULLSCREEN_VIDEO_ALIGNMENT_BUTTON.get()) {
            return false;
        }

        PlayerType type = PlayerType.getCurrent();
        boolean fullscreen = type == PlayerType.WATCH_WHILE_FULLSCREEN
                || type == PlayerType.WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN;

        // A video that fills the window, or has no free space above and below it, has nothing to align.
        return fullscreen && FullscreenVideoScalePatch.hasVerticalAlignmentSpace();
    }

    /**
     * Injection point.
     */
    public static void initializeButton(View controlsView) {
        try {
            instance = new PlayerControlButton(
                    controlsView,
                    "fullscreen_video_alignment_button",
                    true,
                    FullscreenVideoAlignmentButton::isOverlayButtonEnabled,
                    view -> cycleAlignment(),
                    null
            );
            updateButtonIcon(Settings.FULLSCREEN_VIDEO_ALIGNMENT.get());
        } catch (Exception ex) {
            Logger.printException(() -> "initializeButton failure", ex);
        }
    }

    /**
     * Injection point.
     */
    public static void setVisibilityNegatedImmediate() {
        if (instance == null) return;

        syncButtonIcon();
        instance.setVisibilityNegatedImmediate();
    }

    /**
     * Injection point.
     */
    public static void setVisibilityImmediate(boolean visible) {
        if (instance == null) return;

        syncButtonIcon();
        instance.setVisibilityImmediate(visible);
    }

    /**
     * Injection point.
     */
    public static void setVisibility(boolean visible, boolean animated) {
        if (instance == null) return;

        syncButtonIcon();
        instance.setVisibility(visible, animated);
    }

    private static void cycleAlignment() {
        try {
            VideoVerticalAlignment next = nextAlignment(Settings.FULLSCREEN_VIDEO_ALIGNMENT.get());
            Settings.FULLSCREEN_VIDEO_ALIGNMENT.save(next);
            updateButtonIcon(next);
            FullscreenVideoScalePatch.applyScale();
        } catch (Exception ex) {
            Logger.printException(() -> "cycleAlignment failure", ex);
        }
    }

    /**
     * Top, Center and Bottom, so the video goes from the middle of the window to its bottom and back to the top.
     */
    static VideoVerticalAlignment nextAlignment(VideoVerticalAlignment current) {
        return switch (current) {
            case TOP -> VideoVerticalAlignment.CENTER;
            case CENTER -> VideoVerticalAlignment.BOTTOM;
            case BOTTOM -> VideoVerticalAlignment.TOP;
        };
    }

    /**
     * The alignment can also be changed in the settings, so the icon follows it whenever the button is used.
     */
    private static void syncButtonIcon() {
        final VideoVerticalAlignment alignment = Settings.FULLSCREEN_VIDEO_ALIGNMENT.get();
        if (alignment != shownAlignment) {
            updateButtonIcon(alignment);
        }
    }

    private static void updateButtonIcon(VideoVerticalAlignment alignment) {
        Utils.verifyOnMainThread();

        PlayerControlButton button = instance;
        if (button == null) {
            return;
        }
        ImageView imageView = button.imageView();
        if (imageView != null) {
            imageView.setImageResource(PlayerIcons.id(alignment.iconBaseName));
            shownAlignment = alignment;
        }
    }
}
