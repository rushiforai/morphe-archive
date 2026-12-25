package app.hushmessenger.extension;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.view.View;
import android.widget.Switch;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

/**
 * The switch as Android lays it out and draws it, not as its drawables are sized: HushGram's pill, a 24 dp round knob in
 * a 52 by 32 dp track, 4 dp in from whichever end it rests at. Pixel reads run at 2 px per dp.
 */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-xhdpi")
public class SettingsSwitchShapeTest {
    @Test public void theRoundKnobSitsFourDpInsideAFiftyTwoByThirtyTwoPillOffAndOn() {
        for (boolean light : new boolean[] {false, true}) {
            SettingsUi ui = new SettingsUi(RuntimeEnvironment.getApplication(), light);
            for (boolean on : new boolean[] {false, true}) {
                String name = (light ? "light" : "dark") + (on ? " on" : " off");
                Switch toggle = ui.toggle("test", "Test", "", on);
                Bitmap pixels = draw(toggle);
                Rect track = toggle.getTrackDrawable().getBounds();
                assertEquals(name + " track width", ui.dp(52), track.width());
                assertEquals(name + " track height", ui.dp(32), track.height());
                int rail = on ? ui.switchOn : ui.switchOff, knob = on ? 0xffffffff : ui.thumb;
                int middle = track.centerY();
                // The knob's run of pixels across the middle: 24 dp, give or take the edge's blending.
                int first = -1, last = -1;
                for (int x = track.left; x < track.right; x++) {
                    if (pixels.getPixel(x, middle) != knob) continue;
                    if (first < 0) first = x;
                    last = x;
                }
                assertTrue(name + " knob drawn", first >= 0);
                assertEquals(name + " knob width", ui.dp(24), last - first + 1, 2);
                if (on) assertEquals(name + ": 4 dp of pill after the knob", track.right - ui.dp(4), last + 1, 2);
                else assertEquals(name + ": 4 dp of pill before the knob", track.left + ui.dp(4), first, 2);
                int across = (first + last) / 2;
                assertPixel(name + " pill at the start", rail, pixels, track.left + ui.dp(2), middle);
                assertPixel(name + " pill at the end", rail, pixels, track.right - 1 - ui.dp(2), middle);
                assertPixel(name + " pill above the knob", rail, pixels, across, track.top + ui.dp(2));
                assertPixel(name + " pill below the knob", rail, pixels, across, track.bottom - 1 - ui.dp(2));
                assertPixel(name + " knob's middle", knob, pixels, across, middle);
            }
        }
    }

    /** HushGram's off knob: white on the light look's grey track, a light grey on the dark one. */
    @Test public void theKnobStandsOutFromItsTrackAndTheTrackFromTheCardInBothLooks() {
        for (boolean light : new boolean[] {false, true}) {
            SettingsUi ui = new SettingsUi(RuntimeEnvironment.getApplication(), light);
            String look = light ? "light" : "dark";
            assertEquals(look, light ? Color.WHITE : 0xffd9d9de, ui.thumb);
            assertEquals(look + ": the green on track in every look", 0xff2e9e4c, ui.switchOn);
            assertTrue(look + " off knob on its track", contrast(ui.thumb, ui.switchOff) >= 3);
            assertTrue(look + " white knob on the green", contrast(Color.WHITE, ui.switchOn) >= 3);
            for (int ground : new int[] {ui.card, ui.background, ui.dialog})
                assertTrue(look + " off track on " + Integer.toHexString(ground), contrast(ui.switchOff, ground) >= 3);
        }
    }

    private static Bitmap draw(Switch toggle) {
        int any = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        toggle.measure(any, any);
        toggle.layout(0, 0, toggle.getMeasuredWidth(), toggle.getMeasuredHeight());
        Bitmap pixels = Bitmap.createBitmap(toggle.getWidth(), toggle.getHeight(), Bitmap.Config.ARGB_8888);
        toggle.draw(new Canvas(pixels));
        return pixels;
    }

    private static void assertPixel(String what, int expected, Bitmap pixels, int x, int y) {
        assertEquals(what + " at " + x + "," + y, Integer.toHexString(expected), Integer.toHexString(pixels.getPixel(x, y)));
    }

    private static double contrast(int a, int b) {
        double one = Color.luminance(a), other = Color.luminance(b);
        return (Math.max(one, other) + 0.05) / (Math.min(one, other) + 0.05);
    }
}
