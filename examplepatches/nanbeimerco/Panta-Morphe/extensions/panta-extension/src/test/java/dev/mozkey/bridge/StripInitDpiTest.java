package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.res.Configuration;
import android.inputmethodservice.InputMethodService;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** Verifies SegmentStrip.wrap() and fitLines() never NPE across display-size DPIs or re-wraps. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w400dp-h800dp-xxhdpi")
public class StripInitDpiTest {

    @After public void tearDown() throws Exception {
        Context app = RuntimeEnvironment.getApplication();
        Settings.prefs(app).edit().clear().commit();
        field("wrapper").set(null, null);
        field("strip").set(null, null);
        field("band").set(null, null);
        field("gboardView").set(null, null);
        field("lines").setInt(null, 1);
        field("coverHeight").setInt(null, 0);
        field("headerHeight").setInt(null, 0);
        Field w = WordStore.class.getDeclaredField("words");
        w.setAccessible(true);
        w.set(null, null);
    }

    private static Field field(String name) throws Exception {
        Field f = SegmentStrip.class.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static Context contextAtDpi(int dpi) {
        Context base = RuntimeEnvironment.getApplication();
        Configuration cfg = new Configuration(base.getResources().getConfiguration());
        cfg.densityDpi = dpi;
        Context scaled = base.createConfigurationContext(cfg);
        DisplayMetrics dm = scaled.getResources().getDisplayMetrics();
        dm.densityDpi = dpi;
        dm.density = dpi / 160f;
        dm.scaledDensity = dm.density;
        return scaled;
    }

    @Test public void wrapSucceedsAcrossAllDisplaySizeDpis() throws Exception {
        InputMethodService ims = new InputMethodService() {};
        int roundingEdgeCount = 0;
        for (int dpi = 160; dpi <= 640; dpi++) {
            float d = dpi / 160f;
            if (Math.round(48 * d) + Math.round(8 * d) != Math.round(56 * d)) {
                roundingEdgeCount++;
            }
            Context ctx = contextAtDpi(dpi);
            View gboard = new FrameLayout(ctx);
            View wrapped = SegmentStrip.wrap(ims, gboard);
            assertNotSame("wrap() fell back to raw gboardView at dpi=" + dpi, gboard, wrapped);
            assertTrue("wrapped root must be Glide.Frame at dpi=" + dpi, wrapped instanceof Glide.Frame);
            LinearLayout strip = (LinearLayout) field("strip").get(null);
            assertNotNull("strip null at dpi=" + dpi, strip);
            assertSame("strip not attached to wrapper at dpi=" + dpi, wrapped, strip.getParent());
            assertNotNull("strip LayoutParams null at dpi=" + dpi, strip.getLayoutParams());
            assertEquals("strip height mismatch at dpi=" + dpi,
                field("stripHeight").getInt(null), strip.getLayoutParams().height);
        }
        assertTrue("Expected rounding-edge DPIs in 160..640 (e.g. 408, 432, 528, 552)", roundingEdgeCount >= 60);
    }

    @Test public void rewrapAfterStaleMultiLineAndCoverHeightSucceeds() throws Exception {
        InputMethodService ims = new InputMethodService() {};
        int[] dpis = {480, 408, 432, 528, 552};
        for (int dpi : dpis) {
            Context ctx = contextAtDpi(dpi);
            Settings.prefs(ctx).edit().putString(Settings.STRIP_MAX_LINES, "1").commit();
            field("lines").setInt(null, 2);
            field("coverHeight").setInt(null, Math.round(46 * (dpi / 160f)));
            View gboard = new FrameLayout(ctx);
            View wrapped = SegmentStrip.wrap(ims, gboard);
            assertNotSame("re-wrap fell back at dpi=" + dpi, gboard, wrapped);
            assertEquals("lines must reset on build at dpi=" + dpi, 1, field("lines").getInt(null));
            assertEquals("coverHeight must reset on build at dpi=" + dpi, 0, field("coverHeight").getInt(null));
            LinearLayout strip = (LinearLayout) field("strip").get(null);
            assertNotNull(strip.getLayoutParams());
            assertEquals(field("stripHeight").getInt(null), strip.getLayoutParams().height);
        }
    }

    @Test public void fitLinesHandlesNullLayoutParamsWithoutNpe() throws Exception {
        Context ctx = contextAtDpi(408);
        View gboard = new FrameLayout(ctx);
        SegmentStrip.wrap(new InputMethodService() {}, gboard);
        LinearLayout detached = new LinearLayout(ctx);  // getLayoutParams() == null before addView
        field("strip").set(null, detached);
        field("stripHeight").setInt(null, 0);
        Method fitLines = SegmentStrip.class.getDeclaredMethod("fitLines", Context.class, boolean.class, int.class);
        fitLines.setAccessible(true);
        fitLines.invoke(null, ctx, false, -1);
        assertTrue("stripHeight should still update", field("stripHeight").getInt(null) > 0);
    }
}
