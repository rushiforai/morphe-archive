/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.ui.glass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;

import androidx.annotation.Nullable;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class GlassCapsuleEdgeTest {
    private static final Rect BOUNDS = new Rect(0, 0, 600, 120);

    /**
     * Records the rounded rectangles the glass draws, by kind of paint.
     */
    private static final class RecordingCanvas extends Canvas {
        int strokes;
        int fills;
        final List<Float> fillRadii = new ArrayList<>();

        @Override
        public void drawRoundRect(RectF rect, float rx, float ry, Paint paint) {
            if (paint.getStyle() == Paint.Style.STROKE) {
                strokes++;
            } else {
                fills++;
                fillRadii.add(rx);
            }
        }
    }

    private static final class FractionHost implements GlassCapsuleDrawable.Host {
        private final float cornerRadiusFraction;

        FractionHost(float cornerRadiusFraction) {
            this.cornerRadiusFraction = cornerRadiusFraction;
        }

        @Override
        public void getCapsule(Rect bounds, RectF capsule) {
            capsule.set(bounds);
        }

        @Nullable
        @Override
        public View getSelectedTabView() {
            return null;
        }

        @Override
        public float getCornerRadius(RectF capsule) {
            return capsule.height() * cornerRadiusFraction;
        }
    }

    private static RecordingCanvas draw(float rimScale, float cornerRadiusFraction) {
        Context context = RuntimeEnvironment.getApplication();
        View view = new View(context);
        GlassCapsuleDrawable glass = new GlassCapsuleDrawable(
                view, new FractionHost(cornerRadiusFraction), 1, false, rimScale);
        glass.setBounds(BOUNDS);

        RecordingCanvas canvas = new RecordingCanvas();
        glass.draw(canvas);
        return canvas;
    }

    @Test
    public void withoutTheEdgeNeitherTheRimNorTheLineInsideItIsDrawn() {
        RecordingCanvas withEdge = draw(1, 0.5f);
        RecordingCanvas withoutEdge = draw(0, 0.5f);

        // The rim, the line inside it and the gradient edge are the strokes.
        assertTrue(withEdge.strokes > 0);
        assertEquals(0, withoutEdge.strokes);
    }

    @Test
    public void withoutTheEdgeTheShadowTheFillAndTheSheenAreDrawnAsBefore() {
        RecordingCanvas withEdge = draw(1, 0.5f);
        RecordingCanvas withoutEdge = draw(0, 0.5f);

        assertTrue(withoutEdge.fills > 0);
        assertEquals(withEdge.fills, withoutEdge.fills);
        assertEquals(withEdge.fillRadii, withoutEdge.fillRadii);
    }

    @Test
    public void theCornersFollowTheHostForTheFillAndTheEdge() {
        final float height = BOUNDS.height();
        RecordingCanvas round = draw(1, 0.5f);
        RecordingCanvas square = draw(1, 0.3f);

        assertTrue(round.fillRadii.contains(height / 2));
        assertTrue(square.fillRadii.contains(height * 0.3f));
        assertFalse(square.fillRadii.contains(height / 2));
        assertEquals(round.strokes, square.strokes);
    }
}
