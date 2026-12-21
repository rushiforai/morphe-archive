package dev.jason.gboardpatches.extension.keyeffects;

import static org.junit.Assert.assertEquals;

import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardKeyCapEffectShapeTest {

    @Test
    public void adaptsToInsetSquareAndPillKeycapShapesAndResize() {
        Outline outline = new Outline();
        Rect outlineRect = new Rect();
        RectF outRect = new RectF();

        // 1. Square key with outer touch insets (InsetDrawable -> GradientDrawable radius=0).
        GradientDrawable squareKey = new GradientDrawable();
        squareKey.setColor(Color.DKGRAY);
        squareKey.setCornerRadius(0f);
        InsetDrawable insetSquare = new InsetDrawable(squareKey, 8, 12, 8, 12);
        Rect outer = new Rect(0, 0, 100, 140);
        insetSquare.setBounds(outer);

        float rSquare = GboardKeyCapEffectDrawable.resolveKeycapGeometry(
                insetSquare, outer, null, 3f, true, outline, outlineRect, outRect);
        assertEquals(new RectF(8f, 12f, 92f, 128f), outRect);
        assertEquals(0f, rSquare, 0.01f);

        // 2. Pill / circular action key (radius = height / 2).
        GradientDrawable pillKey = new GradientDrawable();
        pillKey.setColor(Color.BLUE);
        pillKey.setCornerRadius(60f);
        InsetDrawable insetPill = new InsetDrawable(pillKey, 6, 10, 6, 10);
        Rect pillOuter = new Rect(0, 0, 160, 140);
        insetPill.setBounds(pillOuter);

        float rPill = GboardKeyCapEffectDrawable.resolveKeycapGeometry(
                insetPill, pillOuter, null, 3f, true, outline, outlineRect, outRect);
        assertEquals(new RectF(6f, 10f, 154f, 130f), outRect);
        assertEquals(60f, rPill, 0.01f);

        // 3. Resized shorter keyboard: radius clamps cleanly to new height / 2.
        Rect resizedOuter = new Rect(0, 0, 160, 90);
        insetPill.setBounds(resizedOuter);
        float rResized = GboardKeyCapEffectDrawable.resolveKeycapGeometry(
                insetPill, resizedOuter, null, 3f, true, outline, outlineRect, outRect);
        assertEquals(new RectF(6f, 10f, 154f, 80f), outRect);
        assertEquals(35f, rResized, 0.01f);
    }
}
