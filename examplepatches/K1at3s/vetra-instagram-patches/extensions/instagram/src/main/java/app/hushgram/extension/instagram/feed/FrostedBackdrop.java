/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.feed;

import android.graphics.Canvas;
import android.graphics.RectF;
import android.view.View;

/** The blur behind HushGram's frosted seek bar look, which Vetra has no choice for. */
final class FrostedBackdrop {
    FrostedBackdrop(String family, String hook, String name) {
    }

    void record(View over, long now) {
    }

    boolean draw(Canvas canvas, RectF shape, float radius) {
        return false;
    }

    void release() {
    }
}
