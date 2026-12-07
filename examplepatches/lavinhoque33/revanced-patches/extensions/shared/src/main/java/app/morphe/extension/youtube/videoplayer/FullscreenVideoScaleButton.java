/*
 * Copyright (C) 2026 anddea
 * https://github.com/anddea/revanced-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-10-25
 * Modified by lavinhoque33, 2026-12-04
 */

package app.morphe.extension.youtube.videoplayer;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.CaptionViewportPatch;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.VideoScaleMode;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerControlButton;
import app.morphe.extension.youtube.shared.PlayerType;

@SuppressWarnings("unused")
public class FullscreenVideoScaleButton {

    @Nullable
    private static PlayerControlButton instance;

    // The mode of the icon on the button, which can differ from the setting until the button is shown again.
    @Nullable
    private static VideoScaleMode shownMode;

    private static boolean isOverlayButtonEnabled() {
        if (!Settings.FULLSCREEN_VIDEO_SCALE_BUTTON.get()) {
            return false;
        }
        if (!Settings.FULLSCREEN_VIDEO_SCALE_BUTTON_FULLSCREEN_ONLY.get()) {
            return true;
        }
        PlayerType type = PlayerType.getCurrent();
        return type == PlayerType.WATCH_WHILE_FULLSCREEN
                || type == PlayerType.WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN;
    }

    /**
     * Injection point.
     */
    public static void initializeButton(View controlsView) {
        try {
            instance = new PlayerControlButton(
                    controlsView,
                    "fullscreen_video_scale_button",
                    true,
                    FullscreenVideoScaleButton::isOverlayButtonEnabled,
                    view -> cycleScaleMode(),
                    null
            );
            updateButtonIcon(Settings.FULLSCREEN_VIDEO_SCALE.get());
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

    private static void cycleScaleMode() {
        try {
            VideoScaleMode next = nextMode(
                    Settings.FULLSCREEN_VIDEO_SCALE.get(),
                    FullscreenVideoScalePatch.isCustomScaleConfigured()
            );
            // Only the mode is saved. The custom target and percentages stay for the next time Custom is reached.
            Settings.FULLSCREEN_VIDEO_SCALE.save(next);
            updateButtonIcon(next);
            FullscreenVideoScalePatch.applyScale();
            CaptionViewportPatch.onPresentationChanged();
        } catch (Exception ex) {
            Logger.printException(() -> "cycleScaleMode failure", ex);
        }
    }

    /**
     * Default, Stretch and Zoom keep their order. Custom follows Zoom only once its shape or one of its percentages
     * is set, so a button that was never set up for Custom cycles as before.
     */
    static VideoScaleMode nextMode(VideoScaleMode current, boolean customConfigured) {
        return switch (current) {
            case DEFAULT -> VideoScaleMode.STRETCH;
            case STRETCH -> VideoScaleMode.ZOOM;
            case ZOOM -> customConfigured ? VideoScaleMode.CUSTOM : VideoScaleMode.DEFAULT;
            case CUSTOM -> VideoScaleMode.DEFAULT;
        };
    }

    /**
     * The mode can also be changed in the settings, so the icon follows it whenever the button is used.
     */
    private static void syncButtonIcon() {
        final VideoScaleMode mode = Settings.FULLSCREEN_VIDEO_SCALE.get();
        if (mode != shownMode) {
            updateButtonIcon(mode);
        }
    }

    private static void updateButtonIcon(VideoScaleMode mode) {
        Utils.verifyOnMainThread();

        PlayerControlButton button = instance;
        if (button == null) {
            return;
        }
        ImageView imageView = button.imageView();
        if (imageView != null) {
            imageView.setImageResource(PlayerIcons.id(mode.iconBaseName));
            shownMode = mode;
        }
    }
}
