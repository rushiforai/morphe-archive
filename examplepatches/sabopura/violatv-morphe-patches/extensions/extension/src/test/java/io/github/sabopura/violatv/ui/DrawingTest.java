package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertEquals;

import android.graphics.Canvas;
import android.graphics.PixelFormat;

import org.junit.Test;

import io.github.sabopura.violatv.core.Features;

/**
 * Every drawing runs once on the JVM (android.jar's stubs draw nothing), so a group's icon is
 * exercised before any feature of that group exists on a device.
 */
public class DrawingTest {
    @Test
    public void everyGlyphDraws() {
        for (int icon = Glyph.HEART; icon <= Features.ICON_SPARKLE; icon++) {
            Glyph glyph = new Glyph(icon, 0xffffffff);
            glyph.setAlpha(128);
            glyph.setColorFilter(null);
            glyph.draw(new Canvas());
            assertEquals(PixelFormat.TRANSLUCENT, glyph.getOpacity());
        }
    }

    /** The line that marks a feature's choices as its own (DESIGN-4) draws, and takes alpha and filters. */
    @Test
    public void theSideLineDraws() {
        SideLine line = new SideLine(0xff26262c, 36, 4);
        line.setAlpha(128);
        line.setColorFilter(null);
        line.draw(new Canvas());
        assertEquals(PixelFormat.TRANSLUCENT, line.getOpacity());
    }

    @Test
    public void theMarkDraws() {
        Mark mark = new Mark();
        mark.setBounds(0, 0, 112, 112);
        mark.setAlpha(128);
        mark.setColorFilter(null);
        mark.draw(new Canvas());
        assertEquals(PixelFormat.TRANSLUCENT, mark.getOpacity());
    }

    @Test
    public void theMarkIsTheAppIconsV() throws java.io.IOException {
        // The same shapes as the icon's foreground layer in the patches, so the two never drift apart.
        String icon = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(
                "../../patches/src/main/resources/io/github/sabopura/violatv/install/violatv_launcher_foreground.xml")), "UTF-8");
        for (String shape : new String[] {Mark.LEFT_RIBBON, Mark.LEFT_FACET, Mark.CROSSING, Mark.RIGHT_RIBBON, Mark.RIGHT_SHINE}) {
            org.junit.Assert.assertTrue(shape, icon.contains("android:pathData=\"" + shape + "\""));
        }
        org.junit.Assert.assertThrows(IllegalArgumentException.class, () -> Mark.path("M1,2Z 3,4"));
    }
}
