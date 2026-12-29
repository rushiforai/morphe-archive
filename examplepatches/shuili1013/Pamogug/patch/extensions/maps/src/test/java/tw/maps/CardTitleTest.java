package tw.maps;

import static org.junit.Assert.assertTrue;

import android.content.res.Resources;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.DisplayMetrics;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The titles with two limits on the card of the phone: at most two lines, on every width. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CardTitleTest {
    private static List<String> titles() {
        List<String> titles = new ArrayList<>();
        for (String[] kinds : new String[][] {{"speed"}, {"red"}, {"red", "speed"}, {"red", "lane", "speed"}}) {
            CameraPlace place = new CameraPlace(0, Collections.singletonList(new SpeedCameraData.Camera("a", true, false, true, true, 0, 0, -1, 0, 60, 40, "", null, java.util.Arrays.asList(kinds))));
            titles.add(place.title(true));
            titles.add(place.title(false));
        }
        return titles;
    }

    private static StaticLayout layout(CharSequence text, TextPaint paint, int wide) {
        return StaticLayout.Builder.obtain(text, 0, text.length(), paint, wide).setAlignment(Layout.Alignment.ALIGN_NORMAL).build();
    }

    /** Whatever the width, as on the car's card, a number is on the line of what it is the limit of. */
    @Test public void keepsEachLimitWhole() {
        RuntimeEnvironment.setQualifiers("w412dp-h915dp-port-mdpi");
        TextPaint paint = new TextPaint();
        paint.setTextSize(24);
        for (String title : titles()) {
            int slow = Math.max(title.indexOf("慢"), title.indexOf("slow")), fast = title.contains("限") ? title.indexOf("速\u2060限") : title.indexOf("60");
            for (int wide = 160; wide < 500; wide += 5) {
                StaticLayout lines = layout(title, paint, wide);
                assertTrue(title + " at " + wide, lines.getLineForOffset(slow) == lines.getLineForOffset(title.length() - 1));
                assertTrue(title + " at " + wide, lines.getLineForOffset(fast) == lines.getLineForOffset(title.indexOf("60") + 3));
            }
        }
        String one = new CameraPlace(0, Collections.singletonList(new SpeedCameraData.Camera("a", true, false, true, true, 0, 0, -1, 0, 50, 0, "", null, java.util.Arrays.asList("red", "speed")))).title(true);
        for (int wide = 160; wide < 500; wide += 5) {
            StaticLayout lines = layout(one, paint, wide);
            assertTrue(one + " at " + wide, lines.getLineForOffset(one.indexOf("速\u2060限")) == lines.getLineForOffset(one.length() - 1));
        }
    }

    @Test public void takesNoMoreThanTwoLines() {
        for (String size : new String[] {"w360dp-h780dp-port-xxhdpi", "w412dp-h915dp-port-xxhdpi", "w915dp-h412dp-land-xxhdpi", "w780dp-h360dp-land-xxhdpi"}) {
            RuntimeEnvironment.setQualifiers(size);
            DisplayMetrics screen = Resources.getSystem().getDisplayMetrics();
            int wide = screen.widthPixels > screen.heightPixels ? screen.widthPixels / 2 : screen.widthPixels;
            TextPaint paint = new TextPaint();
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(24 * screen.scaledDensity);
            for (String title : titles()) {
                assertTrue(title, title.contains("60") && title.contains("40"));
                CharSequence shown = NativeCameraUi.fitted(title);
                int lines = layout(shown, paint, wide - Math.round(152 * screen.density)).getLineCount();
                assertTrue(size + " " + title + ": " + lines, lines <= 2);
            }
        }
    }
}
