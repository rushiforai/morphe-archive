/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-30.
 */

package app.morphe.extension.music.patches;

import android.view.View;

/** Tracks the glass correction separately from the transforms Music writes during a drag. */
final class MusicGlassArtworkTransform {
    private final MusicGlassTranslationShift x = new MusicGlassTranslationShift();
    private final MusicGlassTranslationShift y = new MusicGlassTranslationShift();
    private final MusicGlassTranslationShift scaleX = new MusicGlassTranslationShift();
    private final MusicGlassTranslationShift scaleY = new MusicGlassTranslationShift();

    void fit(View artwork, int[] card, int[] parent, int cardWidth, int cardHeight, int inset,
             int imageSize, boolean rtl, float weight) {
        // The outline crops the middle square of a potentially wide video container.
        int width = artwork.getWidth();
        int height = artwork.getHeight();
        int side = Math.min(width, height);
        float scale = Math.min(1f, (float) Math.min(imageSize, cardHeight) / side);
        float center = inset + side * scale / 2f;
        float pivotX = artwork.getPivotX();
        float pivotY = artwork.getPivotY();
        float dx = (width / 2f - pivotX) * scale;
        float dy = (height / 2f - pivotY) * scale;

        // A pivot supplied by Music need not follow the center as the spinning container grows.
        if (artwork.getRotation() != 0 && (dx != 0 || dy != 0)) {
            double radians = Math.toRadians(artwork.getRotation());
            double cos = Math.cos(radians);
            double sin = Math.sin(radians);
            float rotatedX = (float) (dx * cos - dy * sin);
            dy = (float) (dx * sin + dy * cos);
            dx = rotatedX;
        }

        float targetX = card[0] - parent[0] + (rtl ? cardWidth - center : center) - artwork.getLeft() - pivotX - dx;
        float targetY = card[1] - parent[1] + cardHeight / 2f - artwork.getTop() - pivotY - dy;

        artwork.setScaleX(blend(scaleX, artwork.getScaleX(), scale, weight));
        artwork.setScaleY(blend(scaleY, artwork.getScaleY(), scale, weight));
        artwork.setTranslationX(blend(x, artwork.getTranslationX(), targetX, weight));
        artwork.setTranslationY(blend(y, artwork.getTranslationY(), targetY, weight));
    }

    /** Alpha describes the card, not the motion of the shared cover. Release only after the fade ends. */
    static final class Handoff {
        private int lastVisibleTop;
        private int lastPageTop;
        private boolean fading;

        void reset() {
            fading = false;
        }

        float weight(int[] card, int pageTop, int height, boolean visible, boolean bottomFade) {
            if (visible) {
                fading = bottomFade;
                lastVisibleTop = card[1];
                lastPageTop = pageTop;
                return 1f;
            }
            if (!fading || height <= 0) return 0f;

            // Keep the same origin on reversal, even if the player already reached its native geometry.
            // Music can stop laying out the hidden row while the player page continues up.
            card[1] = Math.min(card[1], lastVisibleTop + pageTop - lastPageTop);
            float travel = Math.max(0, lastVisibleTop - card[1]);
            float remaining = Math.max(0f, 1f - travel / (3f * height));
            return remaining * remaining * (3f - 2f * remaining);
        }
    }

    private static float blend(MusicGlassTranslationShift shift, float current, float target, float weight) {
        float nativeValue = shift.restore(current);
        return shift.shift(nativeValue, (target - nativeValue) * weight);
    }

    void restore(View artwork) {
        artwork.setScaleX(scaleX.restore(artwork.getScaleX()));
        artwork.setScaleY(scaleY.restore(artwork.getScaleY()));
        artwork.setTranslationX(x.restore(artwork.getTranslationX()));
        artwork.setTranslationY(y.restore(artwork.getTranslationY()));
    }
}
