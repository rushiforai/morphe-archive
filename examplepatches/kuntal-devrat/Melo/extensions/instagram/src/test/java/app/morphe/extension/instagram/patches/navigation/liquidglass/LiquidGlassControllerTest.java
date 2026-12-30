package app.morphe.extension.instagram.patches.navigation.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class LiquidGlassControllerTest {
    private boolean previousGlassStatus;

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        previousGlassStatus = SettingsStatus.glassNavigationBar;
        SettingsStatus.glassNavigationBar = true;
        NavbarStyle.invalidateCache();
    }

    @After
    public void tearDown() {
        SharedPref.setStringPref(Settings.GLASS_PILL_HEIGHT.key, Settings.GLASS_PILL_HEIGHT.defaultValue);
        SharedPref.setStringPref(Settings.GLASS_OPACITY.key, Settings.GLASS_OPACITY.defaultValue);
        SharedPref.setBooleanPref(Settings.GLASS_TILT_LIGHT.key, Settings.GLASS_TILT_LIGHT.defaultValue);
        SharedPref.setStringPref(Settings.REEL_SEEK_BAR_OFFSET_DP.key, Settings.REEL_SEEK_BAR_OFFSET_DP.defaultValue);
        SharedPref.setStringPref(Settings.REEL_SEEK_BAR_TOUCH_HEIGHT.key, Settings.REEL_SEEK_BAR_TOUCH_HEIGHT.defaultValue);
        SharedPref.setBooleanPref(Settings.GLASS_BOTTOM_BLUR.key, Settings.GLASS_BOTTOM_BLUR.defaultValue);
        SharedPref.setBooleanPref(Settings.GLASS_NAVIGATION_BAR.key, Settings.GLASS_NAVIGATION_BAR.defaultValue);
        SettingsStatus.glassNavigationBar = previousGlassStatus;
        NavbarStyle.invalidateCache();
    }

    @Test
    public void defaultStyleMatchesCompactClearPreferences() {
        NavbarStyle style = NavbarStyle.get();
        assertEquals(52, style.heightDp);
        assertEquals(0.55f, style.opacity, 0.001f);
        assertFalse(style.tiltLight);
        assertTrue(style.switchAfterGlide);
        assertFalse(SharedPref.getBooleanPref(Settings.GLASS_REELS_FULL_SCREEN));
    }

    @Test
    public void pillClearsBottomSystemNavigationInsetsWhenParentSpansEdgeToEdge() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        activity.getResources().getDisplayMetrics().density = 2f;

        FrameLayout root = new FrameLayout(activity);
        WindowInsets insets = new WindowInsets.Builder()
                .setInsets(WindowInsets.Type.navigationBars(), android.graphics.Insets.of(0, 0, 0, 100))
                .build();

        LinearLayout bar = new LinearLayout(activity) {
            @Override
            public WindowInsets getRootWindowInsets() {
                return insets;
            }
        };
        bar.setOrientation(LinearLayout.HORIZONTAL);
        View tab = new View(activity);
        tab.setSelected(true);
        bar.addView(tab, new LinearLayout.LayoutParams(120, 96));
        bar.setPadding(0, 0, 0, 0);

        root.addView(bar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 96, Gravity.BOTTOM));
        activity.setContentView(root);
        controller.visible();

        View decor = activity.getWindow().getDecorView();
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);

        LiquidGlassController glassController = new LiquidGlassController(bar, null, true);
        glassController.install();

        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);
        glassController.onPreDraw();

        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);

        // 52dp pill (104px) + 8dp gap (16px) + 100px system nav inset = 220px total height.
        assertEquals(220, bar.getHeight());
        assertTrue("Expected bar paddingBottom (" + bar.getPaddingBottom() + ") to clear 100px nav inset + gap",
                bar.getPaddingBottom() >= 116);
        bar.removeCallbacks(null);
        controller.destroy();
    }

    @Test
    public void pillDropsDuplicateBottomNavPaddingWhenParentAlreadyClearsNavBar() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        activity.getResources().getDisplayMetrics().density = 2f;

        FrameLayout root = new FrameLayout(activity);
        WindowInsets insets = new WindowInsets.Builder()
                .setInsets(WindowInsets.Type.navigationBars(), android.graphics.Insets.of(0, 0, 0, 100))
                .build();

        // Parent stops at y=900 (100px above decor bottom 1000), already clearing the 3-button nav bar.
        FrameLayout parent = new FrameLayout(activity);
        LinearLayout bar = new LinearLayout(activity) {
            @Override
            public WindowInsets getRootWindowInsets() {
                return insets;
            }
        };
        bar.setOrientation(LinearLayout.HORIZONTAL);
        View tab = new View(activity);
        tab.setSelected(true);
        bar.addView(tab, new LinearLayout.LayoutParams(120, 96));
        bar.setPadding(0, 0, 0, 100);

        parent.addView(bar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 196, Gravity.BOTTOM));
        FrameLayout.LayoutParams parentLp = new FrameLayout.LayoutParams(
                400, FrameLayout.LayoutParams.MATCH_PARENT, Gravity.TOP);
        parentLp.bottomMargin = 100;
        root.addView(parent, parentLp);
        activity.setContentView(root);
        controller.visible();

        View decor = activity.getWindow().getDecorView();
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);

        LiquidGlassController glassController = new LiquidGlassController(bar, null, true);
        glassController.install();

        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);
        glassController.onPreDraw();

        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);

        // 52dp pill (104px) + 8dp gap (16px) = 120px total height (no duplicate 100px nav inset).
        assertEquals(120, bar.getHeight());
        assertEquals(20, bar.getPaddingBottom());
        bar.removeCallbacks(null);
        controller.destroy();
    }

    @Test
    public void seekbarPlacementSettingsClampAndApplyDefaults() {
        boolean prev = SettingsStatus.reelSeekBar;
        try {
            SettingsStatus.reelSeekBar = true;
            SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR.key, true);
            assertEquals(0, Pref.reelSeekBarOffsetDp());
            assertEquals(0, Pref.reelSeekBarTouchHeightDp());

            SharedPref.setStringPref(Settings.REEL_SEEK_BAR_OFFSET_DP.key, "4");
            SharedPref.setStringPref(Settings.REEL_SEEK_BAR_TOUCH_HEIGHT.key, "72");
            assertEquals(4, Pref.reelSeekBarOffsetDp());
            assertEquals(72, Pref.reelSeekBarTouchHeightDp());

            SharedPref.setStringPref(Settings.REEL_SEEK_BAR_OFFSET_DP.key, "-8");
            assertEquals(0, Pref.reelSeekBarOffsetDp());

            SharedPref.setStringPref(Settings.REEL_SEEK_BAR_OFFSET_DP.key, "16");
            assertEquals(8, Pref.reelSeekBarOffsetDp());
        } finally {
            SettingsStatus.reelSeekBar = prev;
        }
    }

    @Test
    public void bottomEdgeBlurToggleHidesAndShowsEdgeBlurView() {
        SharedPref.setBooleanPref(Settings.GLASS_NAVIGATION_BAR.key, true);
        assertTrue(LiquidGlassNavBar.bottomBlur());

        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        FrameLayout root = new FrameLayout(activity);
        LinearLayout bar = new LinearLayout(activity);
        root.addView(bar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 100, Gravity.BOTTOM));
        activity.setContentView(root);
        controller.visible();

        View decor = activity.getWindow().getDecorView();
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);

        LiquidGlassController glassController = new LiquidGlassController(bar, null, true);
        glassController.install();

        EdgeBlurView edgeBlur = null;
        for (int i = 0; i < root.getChildCount(); i++) {
            if (root.getChildAt(i) instanceof EdgeBlurView) {
                edgeBlur = (EdgeBlurView) root.getChildAt(i);
                break;
            }
        }
        assertTrue(edgeBlur != null);
        assertEquals(View.VISIBLE, edgeBlur.getVisibility());

        SharedPref.setBooleanPref(Settings.GLASS_BOTTOM_BLUR.key, false);
        glassController.onPreDraw();
        assertEquals(View.GONE, edgeBlur.getVisibility());

        SharedPref.setBooleanPref(Settings.GLASS_BOTTOM_BLUR.key, true);
        glassController.onPreDraw();
        assertEquals(View.VISIBLE, edgeBlur.getVisibility());

        bar.removeCallbacks(null);
        controller.destroy();
    }

    @Test
    public void floatingAboveBarClampsAtPillTopWithoutExtraUpwardGap() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        activity.getResources().getDisplayMetrics().density = 2f;

        FrameLayout root = new FrameLayout(activity);
        FrameLayout page = new FrameLayout(activity);
        LinearLayout instantsWrapper = new LinearLayout(activity);
        View instants = new View(activity);
        int instantsId = View.generateViewId();
        instants.setId(instantsId);
        instantsWrapper.addView(instants, new LinearLayout.LayoutParams(100, 100));
        FrameLayout.LayoutParams wrapperLp = new FrameLayout.LayoutParams(100, 100, Gravity.BOTTOM | Gravity.END);
        wrapperLp.bottomMargin = 20;
        page.addView(instantsWrapper, wrapperLp);
        root.addView(page, new FrameLayout.LayoutParams(400, 1000));

        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        View tab = new View(activity);
        tab.setSelected(true);
        bar.addView(tab, new LinearLayout.LayoutParams(120, 96));
        root.addView(bar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 96, Gravity.BOTTOM));

        activity.setContentView(root);
        controller.visible();

        View decor = activity.getWindow().getDecorView();
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);

        FloatingAboveBar floating = new FloatingAboveBar(root, instantsId);
        floating.lookSoon();
        int[] pageLocation = new int[2];
        page.getLocationInWindow(pageLocation);
        int limitY = pageLocation[1] + instantsWrapper.getBottom() - 84;
        // Clamping by 84px lifts margin from 20 to 104 without adding an extra 10dp (20px) upward jump.
        assertTrue(floating.enforce(limitY));
        assertEquals(104, ((FrameLayout.LayoutParams) instantsWrapper.getLayoutParams()).bottomMargin);

        bar.removeCallbacks(null);
        controller.destroy();
    }

    @Test
    public void floatingAboveBarPreservesBaseMarginAcrossDetachAndRebuild() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        activity.getResources().getDisplayMetrics().density = 2f;

        FrameLayout root = new FrameLayout(activity);
        FrameLayout page = new FrameLayout(activity);
        LinearLayout instantsWrapper = new LinearLayout(activity);
        View instants = new View(activity);
        int instantsId = View.generateViewId();
        instants.setId(instantsId);
        instantsWrapper.addView(instants, new LinearLayout.LayoutParams(100, 100));
        FrameLayout.LayoutParams wrapperLp = new FrameLayout.LayoutParams(100, 100, Gravity.BOTTOM | Gravity.END);
        wrapperLp.bottomMargin = 20;
        page.addView(instantsWrapper, wrapperLp);
        root.addView(page, new FrameLayout.LayoutParams(400, 1000));

        activity.setContentView(root);
        controller.visible();

        View decor = activity.getWindow().getDecorView();
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);

        FloatingAboveBar floating = new FloatingAboveBar(root, instantsId);
        floating.lookSoon();
        int[] pageLocation = new int[2];
        page.getLocationInWindow(pageLocation);
        int originalBottom = instantsWrapper.getBottom();
        int limitY = pageLocation[1] + originalBottom - 84;
        assertTrue(floating.enforce(limitY));
        assertEquals(104, ((FrameLayout.LayoutParams) instantsWrapper.getLayoutParams()).bottomMargin);

        // Relayout with the lifted margin.
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);

        // A new FloatingAboveBar (e.g. after theme/bar rebuild) must still know original baseMargin is 20.
        FloatingAboveBar rebuilt = new FloatingAboveBar(root, instantsId);
        rebuilt.lookSoon();
        // While parent has a pending layout pass, stale positions must be skipped.
        page.requestLayout();
        assertFalse(rebuilt.enforce(limitY - 40));
        assertEquals(104, ((FrameLayout.LayoutParams) instantsWrapper.getLayoutParams()).bottomMargin);

        decor.layout(0, 0, 400, 1000);
        // When the bar hides, bottomMargin must return to the true original 20, not stay stuck at 104.
        assertTrue(rebuilt.enforce(FloatingAboveBar.NO_LIMIT));
        assertEquals(20, ((FrameLayout.LayoutParams) instantsWrapper.getLayoutParams()).bottomMargin);

        controller.destroy();
    }
}
