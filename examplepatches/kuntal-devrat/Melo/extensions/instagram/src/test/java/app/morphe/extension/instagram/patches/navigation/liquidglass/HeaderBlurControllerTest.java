package app.morphe.extension.instagram.patches.navigation.liquidglass;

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
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class HeaderBlurControllerTest {

    @Test
    public void topShiftCompensatesUpwardWhenPaddingIncreasesAtTop() throws Exception {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        FrameLayout page = new FrameLayout(activity);
        FrameLayout container = new FrameLayout(activity);
        final int[] scrolledY = {0};
        final int[] childTop = {0};
        FrameLayout list = new FrameLayout(activity) {
            @Override
            public boolean canScrollVertically(int direction) {
                return false;
            }

            @Override
            protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                // Simulate LinearLayoutManager keeping existing child 0 at its prior local top.
                View child = getChildAt(0);
                if (child != null) child.layout(0, childTop[0], right - left, childTop[0] + 100);
            }

            @Override
            public void scrollBy(int x, int y) {
                scrolledY[0] += y;
                super.scrollBy(x, y);
            }
        };
        View anchor = new View(activity);
        list.addView(anchor, new FrameLayout.LayoutParams(400, 100));
        container.addView(list, new FrameLayout.LayoutParams(400, 800));
        page.addView(container, new FrameLayout.LayoutParams(400, 800));
        activity.setContentView(page);
        controller.visible();

        page.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        page.layout(0, 80, 400, 880);

        Object shift = newTopShift(container, list);
        Method apply = shift.getClass().getDeclaredMethod("apply", View.class, int.class);
        apply.setAccessible(true);
        assertTrue((Boolean) apply.invoke(shift, page, 99));

        // Relayout after padding/margin update; onLayout keeps anchor at local top=0.
        page.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        page.layout(0, 80, 400, 880);
        Shadows.shadowOf(activity.getMainLooper()).idle();

        // Must scroll -99 so child 0 aligns with paddingTop=99 (screen Y unchanged, scroll=0).
        assertEquals(-99, scrolledY[0]);
    }

    @Test
    public void topShiftNeverScrollsDownwardWhenListStartedAtTop() throws Exception {
        Method comp = Class.forName(HeaderBlurController.class.getName() + "$TopShift")
                .getDeclaredMethod("computeScrollCompensation", int.class, int.class, boolean.class);
        comp.setAccessible(true);

        // At top before: downward compensation (>0) must be suppressed, upward (-99) kept.
        assertEquals(0, comp.invoke(null, 99, 0, false));
        assertEquals(-99, comp.invoke(null, 0, 99, false));
        // When already scrolled down: both directions remain enabled.
        assertEquals(99, comp.invoke(null, -100, -199, true));
        assertEquals(-99, comp.invoke(null, -200, -101, true));
    }

    @Test
    public void initialTopCompensationTriggersOnlyForSingleInsetOffsetAtZero() throws Exception {
        Method check = Class.forName(HeaderBlurController.class.getName() + "$TopShift")
                .getDeclaredMethod("shouldCompensateInitialTop", int.class, int.class, int.class);
        check.setAccessible(true);

        assertEquals(true, check.invoke(null, 0, 99, 99));
        assertEquals(false, check.invoke(null, 99, 0, 99));
        assertEquals(false, check.invoke(null, 0, 500, 99));
        assertEquals(false, check.invoke(null, 0, 0, 99));
    }

    @Test
    public void topShiftIgnoresWholePageTranslationWhenScrolled() throws Exception {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        FrameLayout page = new FrameLayout(activity);
        FrameLayout container = new FrameLayout(activity);
        final int[] scrolledY = {0};
        FrameLayout list = new FrameLayout(activity) {
            @Override
            public boolean canScrollVertically(int direction) {
                return true;
            }

            @Override
            protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                View child = getChildAt(0);
                if (child != null) child.layout(0, -200, right - left, -100);
            }

            @Override
            public void scrollBy(int x, int y) {
                scrolledY[0] += y;
                super.scrollBy(x, y);
            }
        };
        View anchor = new View(activity);
        list.addView(anchor, new FrameLayout.LayoutParams(400, 100));
        container.addView(list, new FrameLayout.LayoutParams(400, 800));
        page.addView(container, new FrameLayout.LayoutParams(400, 800));
        activity.setContentView(page);
        controller.visible();

        page.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        page.layout(0, 80, 400, 880);

        Object shift = newTopShift(container, list);
        Method apply = shift.getClass().getDeclaredMethod("apply", View.class, int.class);
        apply.setAccessible(true);
        assertTrue((Boolean) apply.invoke(shift, page, 99));

        // Even with page translating during transition, compensation equals -delta (-99).
        page.setTranslationY(40f);
        page.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        page.layout(0, 80, 400, 880);
        Shadows.shadowOf(activity.getMainLooper()).idle();

        assertEquals(-99, scrolledY[0]);
    }

    @Test
    public void emptyOrInvisibleStoriesTrayHasNoVisibleChild() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        FrameLayout tray = new FrameLayout(activity);
        assertFalse(HeaderBlurController.hasVisibleChild(tray));

        View hiddenChild = new View(activity);
        hiddenChild.setVisibility(View.GONE);
        hiddenChild.layout(0, 0, 100, 100);
        tray.addView(hiddenChild);
        assertFalse(HeaderBlurController.hasVisibleChild(tray));

        View transparentChild = new View(activity);
        transparentChild.setAlpha(0f);
        transparentChild.layout(0, 0, 100, 100);
        tray.addView(transparentChild);
        assertFalse(HeaderBlurController.hasVisibleChild(tray));

        View visibleChild = new View(activity);
        visibleChild.layout(0, 0, 100, 100);
        tray.addView(visibleChild);
        assertTrue(HeaderBlurController.hasVisibleChild(tray));
    }

    @Test
    public void recordingGuardPreventsReentrancyAndDetectsAncestors() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        FrameLayout parent = new FrameLayout(activity);
        FrameLayout wrapper = new FrameLayout(activity);
        View child = new View(activity);
        View sibling = new View(activity);
        wrapper.addView(child);
        parent.addView(wrapper);
        parent.addView(sibling);

        assertFalse(HeaderBlurController.isRecording(parent));
        assertTrue(HeaderBlurController.enterRecording(child));
        try {
            assertFalse(HeaderBlurController.enterRecording(child));
            assertTrue(HeaderBlurController.isRecording(child));
            assertTrue(HeaderBlurController.isRecording(wrapper));
            assertTrue(HeaderBlurController.isRecording(parent));
            assertFalse(HeaderBlurController.isRecording(sibling));
        } finally {
            HeaderBlurController.exitRecording(child);
        }
        assertFalse(HeaderBlurController.isRecording(parent));
        assertTrue(HeaderBlurController.enterRecording(child));
        HeaderBlurController.exitRecording(child);
    }

    @Test
    public void isTabPagerMatchesViewPagerAndRecyclerView() throws Exception {
        Method isTabPager = HeaderBlurController.class.getDeclaredMethod("isTabPager", android.view.ViewGroup.class);
        isTabPager.setAccessible(true);
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        assertFalse((Boolean) isTabPager.invoke(null, new FrameLayout(activity)));
    }

    @Test
    public void topShiftBacksOffWhenPaddingRevertsRepeatedly() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).create().start().resume().get();
        FrameLayout page = new FrameLayout(activity);
        FrameLayout container = new FrameLayout(activity);
        FrameLayout list = new FrameLayout(activity);
        container.addView(list, new FrameLayout.LayoutParams(400, 800));
        page.addView(container, new FrameLayout.LayoutParams(400, 800));

        Object shift = newTopShift(container, list);
        Method apply = shift.getClass().getDeclaredMethod("apply", View.class, int.class);
        apply.setAccessible(true);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) container.getLayoutParams();

        assertTrue((Boolean) apply.invoke(shift, page, 99));
        assertEquals(-99, lp.topMargin);
        assertEquals(99, list.getPaddingTop());

        // First two quick reverts retry; third backs off and reports rolling back our shifted margin.
        list.setPadding(0, 0, 0, 0);
        assertTrue((Boolean) apply.invoke(shift, page, 99));
        list.setPadding(0, 0, 0, 0);
        assertTrue((Boolean) apply.invoke(shift, page, 99));
        list.setPadding(0, 0, 0, 0);
        assertTrue((Boolean) apply.invoke(shift, page, 99));
        assertEquals(0, lp.topMargin);
        assertEquals(0, list.getPaddingTop());

        // Stays backed off for the same inset.
        assertFalse((Boolean) apply.invoke(shift, page, 99));
        assertEquals(0, lp.topMargin);

        // Changing inset back to 0 clears backoff cleanly without mutating layout.
        assertFalse((Boolean) apply.invoke(shift, page, 0));
        assertTrue((Boolean) apply.invoke(shift, page, 99));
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
        Method apply = shift.getClass().getDeclaredMethod("apply", View.class, int.class);
        apply.setAccessible(true);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) container.getLayoutParams();

        assertTrue((Boolean) apply.invoke(shift, page, 99));
        lp.topMargin = 0;
        assertTrue((Boolean) apply.invoke(shift, page, 99));
        lp.topMargin = 0;
        assertTrue((Boolean) apply.invoke(shift, page, 99));
        lp.topMargin = 0;
        assertTrue((Boolean) apply.invoke(shift, page, 99));
        assertEquals(0, lp.topMargin);
        assertEquals(0, list.getPaddingTop());

        // Stays backed off for the same inset.
        assertFalse((Boolean) apply.invoke(shift, page, 99));
        assertEquals(0, lp.topMargin);
    }

    private static Object newTopShift(View container, View list) throws Exception {
        Class<?> cls = Class.forName(HeaderBlurController.class.getName() + "$TopShift");
        Constructor<?> ctor = cls.getDeclaredConstructor(View.class, View.class);
        ctor.setAccessible(true);
        return ctor.newInstance(container, list);
    }
}
