/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4149
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Encoded content geometry belongs to its video, never to the last prefetched response. */
final class CaptionViewportPolicy {
    private static final int DEFAULT_SCALE_PERCENTAGE = 100;

    static float scaleFontSize(float size, int percentage) {
        return percentage == DEFAULT_SCALE_PERCENTAGE ? size : size * percentage / DEFAULT_SCALE_PERCENTAGE;
    }

    private final LinkedHashMap<String, Double> aspects = new LinkedHashMap<>(32, 0.75f, true);
    private String selected;

    synchronized void select(String videoId) {
        selected = videoId != null && videoId.matches("[A-Za-z0-9_-]{11}") ? videoId : null;
    }

    synchronized void record(String videoId, int width, int height) {
        if (videoId == null
                || !videoId.matches("[A-Za-z0-9_-]{11}")
                || width <= 0
                || height <= 0
                || width > 16384
                || height > 16384) return;
        final double aspect = width / (double) height;
        if (aspect < 0.1 || aspect > 10) return;
        aspects.put(videoId, aspect);
        if (aspects.size() > 32) {
            Iterator<Map.Entry<String, Double>> iterator = aspects.entrySet().iterator();
            while (iterator.hasNext()) {
                if (!iterator.next().getKey().equals(selected)) {
                    iterator.remove();
                    break;
                }
            }
        }
    }

    synchronized int height(int width, int height, boolean fullscreenFit, boolean landscapeTransition) {
        if (!fullscreenFit || width <= 0 || height <= 0 || selected == null) return height;
        // Animated bounds cross the stable portrait/near-square guards. The target
        // configuration, rather than one intermediate frame, identifies landscape.
        if (!landscapeTransition && (width < height || 4L * height < 3L * width)) return height;
        Double aspect = aspects.get(selected);
        if (aspect == null) return height;
        return (int) Math.min(height, Math.max(1L, Math.round(width / aspect)));
    }

    /**
     * Height for captions while Custom shows the video between its fitted picture and the full window:
     * 0 percent gives the height {@link #height} gives Fit, 100 percent leaves the height as Stretch does.
     */
    synchronized int heightBetweenFitAndStretch(int width, int height, int heightPercent) {
        final int fitHeight = height(width, height, true, false);

        return Math.round(VideoScaleGeometry.interpolate(fitHeight, height, heightPercent));
    }

    /**
     * Height for captions while Custom fills a 16:10 or 3:2 area, which is the height of that area.
     * A video of unknown shape keeps the height, as in {@link #height}.
     */
    synchronized int presetHeight(int width, int height, float landscapeRatio) {
        if (width <= 0 || height <= 0 || selected == null) return height;
        Double aspect = aspects.get(selected);
        if (aspect == null) return height;
        final float areaHeight = VideoScaleGeometry.ratioHeight(width, height, aspect.floatValue(), landscapeRatio);
        return (int) Math.min(height, Math.max(1L, Math.round(areaHeight)));
    }

}
