/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4149
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import android.content.res.Configuration;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.List;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.CustomScaleTarget;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.VideoScaleMode;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;

/**
 * Preserve YouTube's font formula and preference scale, using known fitted content height. The custom fullscreen
 * video scale shows the video between the fitted and the full-window picture, so captions follow that height.
 */
@SuppressWarnings("unused")
public final class CaptionViewportPatch {
    private static final CaptionViewportPolicy policy = new CaptionViewportPolicy();
    private static volatile WeakReference<View> latestView = new WeakReference<>(null);
    /** The overlay's layout is authoritative even before the player type changes or a cue is measured. */
    public static boolean hideDuringDrag(Enum<?> layout) {
        if (layout == null) return false;
        return switch (layout.name()) {
            case "SLIDING_MAXIMIZED_FULLSCREEN", "WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN" ->
                    Settings.HIDE_CAPTIONS_ON_FULLSCREEN_DRAG.get();
            default -> false;
        };
    }

    private static boolean lastFullscreen;
    private static VideoScaleMode lastScale;
    private static int lastCustomKey;

    static {
        PlayerType.getOnChange().addObserver(type -> { onPresentationChanged(); return kotlin.Unit.INSTANCE; });
    }

    private CaptionViewportPatch() {}

    /**
     * Injection point.
     */
    public static float scaleFontSize(float size) {
        return CaptionViewportPolicy.scaleFontSize(size, SeekBarPreference.clampToRange(Settings.CAPTION_SCALE));
    }

    /**
     * Injection point.
     */
    public static void onVideoId(String videoId) {
        policy.select(videoId);
        remeasure();
    }

    /**
     * Injection point.
     */
    public static List<VideoFormat.FormatInterface> onFormats(
            String videoId, List<VideoFormat.FormatInterface> formats) {
        try {
            long bestArea = 0;
            int bestWidth = 0, bestHeight = 0;
            for (VideoFormat.FormatInterface format : formats) {
                String mimeType = format.patch_getMimeType();
                if (mimeType == null || !mimeType.startsWith("video/")) continue;
                final int width = format.patch_getWidth(), height = format.patch_getHeight();
                final long area = (long) width * height;
                if (area > bestArea) {
                    bestArea = area;
                    bestWidth = width;
                    bestHeight = height;
                }
            }
            if (bestArea > 0) {
                policy.record(videoId, bestWidth, bestHeight);
                remeasure();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onFormats failure", ex);
        }
        return formats;
    }

    /**
     * Injection point.
     *
     * @param scale  Caption size preference scale.
     * @param width  Width of the subtitle overlay.
     * @param height Height of the subtitle overlay.
     * @return Height to calculate the caption font size with.
     */
    public static int normalizeHeight(View view, float scale, int width, int height) {
        try {
            if (latestView.get() != view) latestView = new WeakReference<>(view);

            PlayerType type = PlayerType.getCurrent();
            final boolean landscapeTransition = type == PlayerType.WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN
                    && view.getResources().getConfiguration().orientation
                    == Configuration.ORIENTATION_LANDSCAPE;
            final VideoScaleMode videoScale = Settings.FULLSCREEN_VIDEO_SCALE.get();
            if (type == PlayerType.WATCH_WHILE_FULLSCREEN && videoScale == VideoScaleMode.CUSTOM) {
                return customHeight(width, height);
            }

            final boolean fullscreenFit = (type == PlayerType.WATCH_WHILE_FULLSCREEN || landscapeTransition)
                    && videoScale == VideoScaleMode.DEFAULT;
            return policy.height(width, height, fullscreenFit, landscapeTransition);
        } catch (Exception ex) {
            Logger.printException(() -> "normalizeHeight failure", ex);
            return height;
        }
    }

    /** A paused cue must be resized even when no new subtitle or format arrives. */
    public static synchronized void onPresentationChanged() {

        final boolean fullscreen = PlayerType.getCurrent() == PlayerType.WATCH_WHILE_FULLSCREEN;
        VideoScaleMode scale = Settings.FULLSCREEN_VIDEO_SCALE.get();
        final int customKey = FullscreenVideoScalePatch.customScaleKey();
        if (fullscreen == lastFullscreen && scale == lastScale && customKey == lastCustomKey) return;
        lastFullscreen = fullscreen;
        lastScale = scale;
        lastCustomKey = customKey;
        remeasure();
    }

    /** Captions follow the height of the picture that Custom shows, so they are sized like the video. */
    private static int customHeight(int width, int height) {
        final CustomScaleTarget target = Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.get();
        if (target == CustomScaleTarget.PERCENT) {
            return policy.heightBetweenFitAndStretch(width, height,
                    SeekBarPreference.clampToRange(Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT));
        }
        return policy.presetHeight(width, height, target.landscapeRatio);
    }

    private static void remeasure() {
        View view = latestView.get();
        if (view != null) {
            Utils.runOnMainThreadNowOrLater(view::requestLayout);
        }
    }
}
