package app.yydarlinker.aicaptions.appearance;

import static org.junit.Assert.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.text.Layout;

import app.yydarlinker.aicaptions.CaptionRenderSpec;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Row;
import java.util.Map;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CaptionAppearancePainterTest {
    private static final int INSET = 6;
    private final CaptionAppearancePainter painter = new CaptionAppearancePainter(1);

    @Test public void outlineDrawDoesNotCompositeLineBackgroundAgain() {
        Layout layout = CaptionRenderSpec.LEGACY.layout("MMMM\nMMMM", 36, 200);
        Row outline = Row.decode("1,0,0,6,5,5,6,0,2,0");
        Row plain = Row.decode("1,0,0,6,5,5,6,0,3,0");
        Bitmap ink = draw(layout, outline);
        Bitmap fill = draw(layout, plain);
        assertFalse(ink.sameAs(fill));
        int left = INSET + (int) Math.floor(layout.getLineLeft(0));
        int seam = INSET + layout.getLineBottom(0);
        int backgroundPixel = ink.getPixel(left, seam);
        assertEquals(fill.getPixel(left, seam), backgroundPixel);
        assertEquals(128, Color.alpha(backgroundPixel));
        assertEquals(0, ink.getPixel(0, 0));
        assertEquals(plain.textColor(), 0x99FFFFFF);
    }

    @Test public void hardAndSoftShadowDifferAndLeaveLayoutPaintIntact() {
        Layout layout = CaptionRenderSpec.LEGACY.layout("Outline", 50, 220);
        int original = layout.getPaint().getColor();
        Bitmap hard = draw(layout, Row.decode("1,0,0,8,0,0,0,0,0,5"));
        Bitmap soft = draw(layout, Row.decode("1,0,0,8,0,0,0,0,1,5"));
        Bitmap none = draw(layout, Row.decode("1,0,0,8,0,0,0,0,3,5"));
        assertFalse(hard.sameAs(none));
        assertFalse(soft.sameAs(hard));
        assertEquals(original, layout.getPaint().getColor());
        assertEquals(android.graphics.Paint.Style.FILL, layout.getPaint().getStyle());
    }

    @Test public void fixedBilingualCuesHaveIndependentStyleAndSingleWindowAcrossGap() {
        var appearance = ResolvedCaptionAppearance.read(Map.of(
                "morphe_bilingual_caption_independent", true,
                "morphe_bilingual_caption_style_profile", "1,0,0,10,5,10,4,5,3,-1",
                "morphe_bilingual_secondary_caption_style", "1,2,0,10,6,10,0,10,3,-1",
                "morphe_bilingual_secondary_caption_scale", "65",
                "morphe_bilingual_primary_below", true,
                "morphe_bilingual_caption_gap", 12));
        var primary = new CaptionAppearancePainter.Cue("Primary caption", CaptionRenderSpec.LEGACY,
                CaptionFontLoader.builtIn(0).typeface());
        var secondary = new CaptionAppearancePainter.Cue("Second cue", CaptionRenderSpec.LEGACY,
                CaptionFontLoader.builtIn(2).typeface());
        var pair = CaptionAppearancePainter.layoutBilingual(primary, secondary, 240, 32, appearance);
        Layout top = pair.secondary(), bottom = pair.primary();
        assertEquals(20.8f, top.getPaint().getTextSize(), .01f);
        assertNotSame(top.getPaint().getTypeface(), bottom.getPaint().getTypeface());
        Bitmap bitmap = bitmap(256, 130);
        painter.drawBilingual(canvas(bitmap), bottom, top, appearance);
        assertEquals(Color.BLUE, bitmap.getPixel(INSET + (int) top.getLineLeft(0), INSET + 4));
        int gap = bitmap.getPixel(INSET + 120, INSET + top.getHeight() + 6);
        assertEquals(128, Color.alpha(gap));
        assertEquals(255, Color.green(gap));
        assertEquals(Color.RED, bitmap.getPixel(INSET + (int) bottom.getLineLeft(0),
                INSET + top.getHeight() + 12 + 4));
    }

    private Bitmap draw(Layout layout, Row row) {
        Bitmap bitmap = bitmap(layout.getWidth() + 2 * INSET, layout.getHeight() + 2 * INSET);
        painter.draw(canvas(bitmap), layout, row);
        return bitmap;
    }

    private static Bitmap bitmap(int width, int height) {
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    }

    private static Canvas canvas(Bitmap bitmap) {
        Canvas canvas = new Canvas(bitmap);
        canvas.translate(INSET, INSET);
        return canvas;
    }
}
