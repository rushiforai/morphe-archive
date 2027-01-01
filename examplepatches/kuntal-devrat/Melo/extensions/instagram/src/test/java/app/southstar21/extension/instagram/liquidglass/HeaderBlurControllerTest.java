package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowSystemClock;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.time.Duration;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class HeaderBlurControllerTest {

    @Test
    public void topShiftBacksOffWhenPaddingRevertsRepeatedly() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).create().start().resume().get();
        FrameLayout page = new FrameLayout(activity);
        FrameLayout container = new FrameLayout(activity);
        FrameLayout list = new FrameLayout(activity);
        container.addView(list, new FrameLayout.LayoutParams(400, 800));
        page.addView(container, new FrameLayout.LayoutParams(400, 800));

        Object shift = newTopShift(container, list);
        Method apply = shift.getClass().getDeclaredMethod("apply", int.class);
        apply.setAccessible(true);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) container.getLayoutParams();

        assertTrue((Boolean) apply.invoke(shift, 99));
        assertEquals(-99, lp.topMargin);
        assertEquals(99, list.getPaddingTop());

        list.setPadding(0, 0, 0, 0);
        assertTrue((Boolean) apply.invoke(shift, 99));
        list.setPadding(0, 0, 0, 0);
        assertTrue((Boolean) apply.invoke(shift, 99));
        list.setPadding(0, 0, 0, 0);
        assertTrue((Boolean) apply.invoke(shift, 99));
        assertEquals(0, lp.topMargin);
        assertEquals(0, list.getPaddingTop());

        assertFalse((Boolean) apply.invoke(shift, 99));
        // Sticky: inset drop to 0 or a different value must not re-arm the loop.
        assertFalse((Boolean) apply.invoke(shift, 0));
        assertFalse((Boolean) apply.invoke(shift, 99));
        assertFalse((Boolean) apply.invoke(shift, 96));
        assertEquals(0, lp.topMargin);
        assertEquals(0, list.getPaddingTop());

        // Sticky across TopShift recreation for the same list view.
        FrameLayout newContainer = new FrameLayout(activity);
        page.addView(newContainer, new FrameLayout.LayoutParams(400, 800));
        Object recreated = newTopShift(newContainer, list);
        FrameLayout.LayoutParams newLp = (FrameLayout.LayoutParams) newContainer.getLayoutParams();
        assertFalse((Boolean) apply.invoke(recreated, 99));
        assertEquals(0, newLp.topMargin);
    }

    @Test
    public void topShiftBacksOffWhenMarginRevertsRepeatedly() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).create().start().resume().get();
        FrameLayout page = new FrameLayout(activity);
        FrameLayout container = new FrameLayout(activity);
        FrameLayout list = new FrameLayout(activity);
        container.addView(list, new FrameLayout.LayoutParams(400, 800));
        page.addView(container, new FrameLayout.LayoutParams(400, 800));

        Object shift = newTopShift(container, list);
        Method apply = shift.getClass().getDeclaredMethod("apply", int.class);
        apply.setAccessible(true);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) container.getLayoutParams();

        assertTrue((Boolean) apply.invoke(shift, 99));
        lp.topMargin = 0;
        assertTrue((Boolean) apply.invoke(shift, 99));
        lp.topMargin = 0;
        assertTrue((Boolean) apply.invoke(shift, 99));
        lp.topMargin = 0;
        assertTrue((Boolean) apply.invoke(shift, 99));
        assertEquals(0, lp.topMargin);
        assertEquals(0, list.getPaddingTop());

        assertFalse((Boolean) apply.invoke(shift, 99));
        assertEquals(0, lp.topMargin);
    }

    @Test
    public void topShiftAllowsSpacedRevertsOutsideWindow() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).create().start().resume().get();
        FrameLayout page = new FrameLayout(activity);
        FrameLayout container = new FrameLayout(activity);
        FrameLayout list = new FrameLayout(activity);
        container.addView(list, new FrameLayout.LayoutParams(400, 800));
        page.addView(container, new FrameLayout.LayoutParams(400, 800));

        Object shift = newTopShift(container, list);
        Method apply = shift.getClass().getDeclaredMethod("apply", int.class);
        apply.setAccessible(true);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) container.getLayoutParams();

        assertTrue((Boolean) apply.invoke(shift, 99));
        for (int i = 0; i < 4; i++) {
            ShadowSystemClock.advanceBy(Duration.ofMillis(1200));
            list.setPadding(0, 0, 0, 0);
            assertTrue((Boolean) apply.invoke(shift, 99));
            assertEquals(-99, lp.topMargin);
            assertEquals(99, list.getPaddingTop());
        }
    }

    @Test
    public void topShiftBacksOffWhenInsetOscillatesRapidly() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).create().start().resume().get();
        FrameLayout page = new FrameLayout(activity);
        FrameLayout container = new FrameLayout(activity);
        FrameLayout list = new FrameLayout(activity);
        container.addView(list, new FrameLayout.LayoutParams(400, 800));
        page.addView(container, new FrameLayout.LayoutParams(400, 800));

        Object shift = newTopShift(container, list);
        Method apply = shift.getClass().getDeclaredMethod("apply", int.class);
        apply.setAccessible(true);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) container.getLayoutParams();

        assertTrue((Boolean) apply.invoke(shift, 99));
        ShadowSystemClock.advanceBy(Duration.ofMillis(16));
        assertTrue((Boolean) apply.invoke(shift, 0));
        ShadowSystemClock.advanceBy(Duration.ofMillis(16));
        assertTrue((Boolean) apply.invoke(shift, 99)); // flip 1
        ShadowSystemClock.advanceBy(Duration.ofMillis(16));
        assertTrue((Boolean) apply.invoke(shift, 0));
        ShadowSystemClock.advanceBy(Duration.ofMillis(16));
        assertTrue((Boolean) apply.invoke(shift, 99)); // flip 2
        ShadowSystemClock.advanceBy(Duration.ofMillis(16));
        assertTrue((Boolean) apply.invoke(shift, 0));
        ShadowSystemClock.advanceBy(Duration.ofMillis(16));
        // flip 3 -> backs off without mutating layout
        assertFalse((Boolean) apply.invoke(shift, 99));
        assertEquals(0, lp.topMargin);
        assertEquals(0, list.getPaddingTop());

        assertFalse((Boolean) apply.invoke(shift, 99));
    }

    @Test
    public void topShiftBacksOffWhenRevertedWithJitteringInset() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).create().start().resume().get();
        FrameLayout page = new FrameLayout(activity);
        FrameLayout container = new FrameLayout(activity);
        FrameLayout list = new FrameLayout(activity);
        container.addView(list, new FrameLayout.LayoutParams(400, 800));
        page.addView(container, new FrameLayout.LayoutParams(400, 800));

        Object shift = newTopShift(container, list);
        Method apply = shift.getClass().getDeclaredMethod("apply", int.class);
        apply.setAccessible(true);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) container.getLayoutParams();

        assertTrue((Boolean) apply.invoke(shift, 99));
        ShadowSystemClock.advanceBy(Duration.ofMillis(400));
        list.setPadding(0, 0, 0, 0);
        assertTrue((Boolean) apply.invoke(shift, 96));
        ShadowSystemClock.advanceBy(Duration.ofMillis(400));
        list.setPadding(0, 0, 0, 0);
        assertTrue((Boolean) apply.invoke(shift, 99));
        ShadowSystemClock.advanceBy(Duration.ofMillis(400));
        list.setPadding(0, 0, 0, 0);
        assertTrue((Boolean) apply.invoke(shift, 96));
        assertEquals(0, lp.topMargin);
        assertEquals(0, list.getPaddingTop());
        assertFalse((Boolean) apply.invoke(shift, 99));
    }

    @Test
    public void blurLpGuardAllowsReachDragAndStopsRevertsAndInsetFlips() throws Exception {
        Class<?> cls = Class.forName(HeaderBlurController.class.getName() + "$BlurLpGuard");
        Constructor<?> ctor = cls.getDeclaredConstructor();
        ctor.setAccessible(true);
        Method shouldApply = cls.getDeclaredMethod(
                "shouldApply", int.class, int.class, int.class, int.class, boolean.class, long.class);
        shouldApply.setAccessible(true);

        // 1. Live Reach drag (even back and forth) never trips backoff.
        Object reachGuard = ctor.newInstance();
        int curH = 1, curM = 0;
        long t = 1000L;
        int[] heights = {140, 148, 156, 164, 156, 148, 140, 150, 160, 170};
        for (int h : heights) {
            t += 16L;
            assertTrue((Boolean) shouldApply.invoke(reachGuard, curH, curM, h, -99, true, t));
            curH = h;
            curM = -99;
        }

        // 2. External overwrites of previously applied geometry back off at 6 conflicts.
        Object revertGuard = ctor.newInstance();
        t = 1000L;
        assertTrue((Boolean) shouldApply.invoke(revertGuard, 1, 0, 150, -99, true, t));
        for (int i = 0; i < 5; i++) {
            t += 16L;
            assertTrue((Boolean) shouldApply.invoke(revertGuard, 150, 0, 150, -99, true, t));
        }
        t += 16L;
        assertFalse((Boolean) shouldApply.invoke(revertGuard, 150, 0, 150, -99, true, t));
        assertFalse((Boolean) shouldApply.invoke(revertGuard, 150, 0, 180, -99, true, t + 16L));

        // 3. Rapid inset oscillation (0 <-> -99 with constant height + topMargin span) backs off.
        Object oscGuard = ctor.newInstance();
        t = 1000L;
        int h = 150, m = -99;
        assertTrue((Boolean) shouldApply.invoke(oscGuard, 1, 0, h, m, true, t));
        for (int i = 0; i < 6; i++) {
            t += 16L;
            int nextM = (m == -99) ? 0 : -99;
            int nextH = (nextM == -99) ? 150 : 51; // span = height + topMargin == 51
            assertTrue((Boolean) shouldApply.invoke(oscGuard, h, m, nextH, nextM, true, t));
            h = nextH;
            m = nextM;
        }
        t += 16L;
        int flipM = (m == -99) ? 0 : -99;
        int flipH = (flipM == -99) ? 150 : 51;
        assertFalse((Boolean) shouldApply.invoke(oscGuard, h, m, flipH, flipM, true, t));
    }

    private static Object newTopShift(View container, View list) throws Exception {
        Class<?> cls = Class.forName(HeaderBlurController.class.getName() + "$TopShift");
        Constructor<?> ctor = cls.getDeclaredConstructor(View.class, View.class);
        ctor.setAccessible(true);
        return ctor.newInstance(container, list);
    }
}
