package app.hushmessenger.extension;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.view.View;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

/** The pictures in a look setting's help sheet (item 21): every one a real row's, drawn in every look, and mirrored. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SettingsPicturesTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Sketches.forgetFailures();
    }

    @Test public void everyPictureIsARealSwitch() {
        OpenSections.all();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            List<String> missing = new ArrayList<>();
            for (String key : Sketches.all().keySet()) if (!(root.findViewWithTag(key) instanceof android.widget.Switch)) missing.add(key);
            assertEquals("Pictures without a switch", List.of(), missing);
        }
    }

    /** One phone of [sketch], drawn [on] or off in [ui]'s colors. */
    private static Bitmap phone(Sketches.Sketch sketch, SettingsUi ui, boolean on) {
        Bitmap bitmap = Bitmap.createBitmap(84 * 2, 168 * 2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        PicturePair.Phone phone = new PicturePair.Phone(canvas, new RectF(0, 0, bitmap.getWidth(), bitmap.getHeight()), new PicturePair.Palette(ui));
        phone.body();
        canvas.save();
        canvas.clipRect(phone.screen);
        sketch.draw(phone, on);
        canvas.restore();
        phone.bezel();
        return bitmap;
    }

    @Test public void everySketchDrawsInEveryLookAndItsTwoScreensDiffer() {
        List<String> same = new ArrayList<>();
        for (boolean light : new boolean[] {false, true}) {
            SettingsUi ui = new SettingsUi(RuntimeEnvironment.getApplication(), light);
            for (var entry : Sketches.all().entrySet()) {
                Bitmap off = phone(entry.getValue(), ui, false), on = phone(entry.getValue(), ui, true);
                if (off.sameAs(on)) same.add((light ? "light " : "dark ") + entry.getKey());
            }
        }
        assertEquals("Off and On look alike", List.of(), same);
    }

    @Test public void theAccentMarksTheChange() {
        SettingsUi ui = new SettingsUi(RuntimeEnvironment.getApplication(), false);
        List<String> plain = new ArrayList<>();
        for (var entry : Sketches.all().entrySet()) {
            boolean any = false;
            for (boolean on : new boolean[] {false, true}) {
                Bitmap bitmap = phone(entry.getValue(), ui, on);
                int[] pixels = new int[bitmap.getWidth() * bitmap.getHeight()];
                bitmap.getPixels(pixels, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
                for (int pixel : pixels) if (pixel == ui.accent) { any = true; break; }
            }
            if (!any) plain.add(entry.getKey());
        }
        assertEquals("No accent in either screen", List.of(), plain);
    }

    /** The pair as it draws in a [direction] layout. */
    private static Bitmap pair(int direction) {
        SettingsUi ui = new SettingsUi(RuntimeEnvironment.getApplication(), false);
        PicturePair pair = new PicturePair(RuntimeEnvironment.getApplication(), ui, Sketches.of(Settings.AVATAR_SHAPE), "Off", "On",
            "Picture", failure -> { throw new AssertionError(failure); });
        pair.setLayoutDirection(direction);
        int spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        pair.measure(spec, spec);
        pair.layout(0, 0, pair.getMeasuredWidth(), pair.getMeasuredHeight());
        Bitmap bitmap = Bitmap.createBitmap(pair.frames.getWidth(), pair.frames.getHeight(), Bitmap.Config.ARGB_8888);
        pair.frames.draw(new Canvas(bitmap));
        return bitmap;
    }

    @Test public void rightToLeftMirrorsThePair() {
        Bitmap ltr = pair(View.LAYOUT_DIRECTION_LTR), rtl = pair(View.LAYOUT_DIRECTION_RTL);
        assertFalse(ltr.sameAs(rtl));
        Matrix flip = new Matrix();
        flip.setScale(-1, 1);
        Bitmap mirrored = Bitmap.createBitmap(ltr, 0, 0, ltr.getWidth(), ltr.getHeight(), flip, false);
        // Smoothed edges can shade a little differently drawn the other way round, so only a real change of color counts.
        int differ = 0;
        for (int x = 0; x < rtl.getWidth(); x++) for (int y = 0; y < rtl.getHeight(); y++) if (apart(rtl.getPixel(x, y), mirrored.getPixel(x, y))) differ++;
        assertTrue("Pixels off from a mirror image: " + differ, differ < rtl.getWidth() * rtl.getHeight() / 100);
    }

    private static boolean apart(int a, int b) {
        for (int shift = 0; shift < 32; shift += 8) if (Math.abs((a >>> shift & 0xff) - (b >>> shift & 0xff)) > 48) return true;
        return false;
    }

    @Test public void aSketchThatThrowsHidesThePictureAndTellsOnce() {
        SettingsUi ui = new SettingsUi(RuntimeEnvironment.getApplication(), false);
        List<Throwable> told = new ArrayList<>();
        PicturePair pair = new PicturePair(RuntimeEnvironment.getApplication(), ui, (phone, on) -> { throw new IllegalStateException("broken"); },
            "Off", "On", "Picture", told::add);
        int spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        pair.measure(spec, spec);
        pair.layout(0, 0, pair.getMeasuredWidth(), pair.getMeasuredHeight());
        Bitmap bitmap = Bitmap.createBitmap(pair.frames.getWidth(), pair.frames.getHeight(), Bitmap.Config.ARGB_8888);
        pair.frames.draw(new Canvas(bitmap));
        pair.frames.draw(new Canvas(bitmap));
        assertTrue(pair.failed());
        assertEquals(View.GONE, pair.getVisibility());
        assertEquals(1, told.size());
    }
}
