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
        assertFalse((Boolean) apply.invoke(shift, 0));
        assertTrue((Boolean) apply.invoke(shift, 99));
        assertEquals(-99, lp.topMargin);
        assertEquals(99, list.getPaddingTop());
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
            ShadowSystemClock.advanceBy(Duration.ofMillis(400));
            list.setPadding(0, 0, 0, 0);
            assertTrue((Boolean) apply.invoke(shift, 99));
            assertEquals(-99, lp.topMargin);
            assertEquals(99, list.getPaddingTop());
        }
    }

    private static Object newTopShift(View container, View list) throws Exception {
        Class<?> cls = Class.forName(HeaderBlurController.class.getName() + "$TopShift");
        Constructor<?> ctor = cls.getDeclaredConstructor(View.class, View.class);
        ctor.setAccessible(true);
        return ctor.newInstance(container, list);
    }
}
