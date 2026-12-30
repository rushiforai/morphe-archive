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
    public void defaultStyleMatchesFloatingClearPreferences() {
        NavbarStyle style = NavbarStyle.get();
        assertEquals(54, style.heightDp);
        assertEquals(19, style.sideMarginDp);
        assertEquals(4, style.selectionWidthDp);
        assertEquals(4, style.selectionInsetDp);
        assertEquals(0xFF141619, style.material(true, 255));
        assertEquals(0xFFFFFFFF, style.material(false, 255));
        assertEquals(2f, style.blurDp, 0.001f);
        assertEquals(0.55f, style.opacity, 0.001f);
        assertFalse(style.tiltLight);
        assertFalse(SharedPref.getBooleanPref(Settings.GLASS_REELS_FULL_SCREEN));
    }

    @Test
    public void homeTitleSharesTheLineOfTheHeaderButtons() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        // Instagram 459: a 182 high header, its title box from 24 to 157, the text at the box's top.
        FrameLayout header = new FrameLayout(activity);
        FrameLayout box = new FrameLayout(activity);
        LinearLayout row = new LinearLayout(activity);
        View title = new View(activity);
        header.addView(box);
        box.addView(row);
        row.addView(title);
        header.layout(0, 0, 1200, 182);
        box.layout(156, 24, 1044, 157);
        row.layout(247, 0, 641, 86);

        HeaderBlurController.centerTitle(header, title);
        assertEquals(24f, row.getTranslationY(), 0.01f);
        // Runs on every frame: it must not drift.
        HeaderBlurController.centerTitle(header, title);
        assertEquals(24f, row.getTranslationY(), 0.01f);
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

        // 54dp pill (108px) + 9dp gap (18px) + 100px system nav inset = 226px total height.
        assertEquals(226, bar.getHeight());
        assertTrue("Expected bar paddingBottom (" + bar.getPaddingBottom() + ") to clear 100px nav inset + gap",
                bar.getPaddingBottom() >= 118);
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
        SharedPref.setBooleanPref(Settings.GLASS_BOTTOM_BLUR.key, true);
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
    public void foreignHorizontalPaddingChangeDoesNotGrowBottomPaddingOrBarHeight() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        activity.getResources().getDisplayMetrics().density = 2f;

        FrameLayout root = new FrameLayout(activity);
        LinearLayout bar = new LinearLayout(activity);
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
        glassController.onPreDraw();
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);
        glassController.onPreDraw();

        int settledHeight = bar.getHeight();
        int settledPadBottom = bar.getPaddingBottom();

        // Simulate Instagram touching horizontal padding while keeping our paddingBottom intact.
        bar.setPadding(0, bar.getPaddingTop(), 0, bar.getPaddingBottom());
        glassController.onPreDraw();
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);

        assertEquals(settledHeight, bar.getHeight());
        assertEquals(settledPadBottom, bar.getPaddingBottom());
        bar.removeCallbacks(null);
        controller.destroy();
    }

    @Test
    public void scrollHideNavPauseResetsTranslationImmediately() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        View bar = new View(activity);
        bar.setTranslationY(80f);

        ScrollHideNav hide = new ScrollHideNav(bar);
        hide.setPaused(true);
        assertEquals(0f, bar.getTranslationY(), 0.001f);
        assertFalse(hide.isSliding());
        controller.destroy();
    }

    @Test
    public void reelsTabStopsAbovePillAndKeepsTranslucentDarkGlass() throws Exception {
        SharedPref.setBooleanPref(Settings.GLASS_REELS_CLEAR_GLASS.key, true);
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        activity.getResources().getDisplayMetrics().density = 2f;

        FrameLayout root = new FrameLayout(activity);
        FrameLayout content = new FrameLayout(activity);
        FrameLayout.LayoutParams contentLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        contentLp.bottomMargin = 96;
        root.addView(content, contentLp);

        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        View homeTab = new View(activity);
        homeTab.setId(1001);
        homeTab.setSelected(true);
        View reelsTab = new View(activity);
        reelsTab.setId(1002);
        bar.addView(homeTab, new LinearLayout.LayoutParams(120, 96));
        bar.addView(reelsTab, new LinearLayout.LayoutParams(120, 96));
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
        java.lang.reflect.Field reelsField = LiquidGlassController.class.getDeclaredField("reelsTabId");
        reelsField.setAccessible(true);
        reelsField.setInt(glassController, 1002);
        java.lang.reflect.Field glassField = LiquidGlassController.class.getDeclaredField("glass");
        glassField.setAccessible(true);
        LiquidGlassDrawable drawable = (LiquidGlassDrawable) glassField.get(glassController);

        glassController.install();
        glassController.onPreDraw();
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);
        glassController.onPreDraw();

        // Home tab extends full-bleed behind the glass pill.
        assertEquals(0, ((FrameLayout.LayoutParams) content.getLayoutParams()).bottomMargin);

        // Switch to Reels tab: content stops cleanly above the pill so Instagram's native Litho
        // Reels layout (caption, username, right rail) stays intact, while the pill keeps its
        // translucent dark glass material.
        homeTab.setSelected(false);
        reelsTab.setSelected(true);
        glassController.onPreDraw();

        assertEquals(bar.getLayoutParams().height, ((FrameLayout.LayoutParams) content.getLayoutParams()).bottomMargin);
        assertEquals(0xFF141619, drawable.materialColor(255));
        // Without the clear Reels glass (off here) the bar has the same tint as over any page.
        assertEquals(0.82f, drawable.currentTint(), 0.01f);

        // Switching back to Home restores full-bleed content behind the pill.
        reelsTab.setSelected(false);
        homeTab.setSelected(true);
        glassController.onPreDraw();
        assertEquals(0, ((FrameLayout.LayoutParams) content.getLayoutParams()).bottomMargin);

        SharedPref.setBooleanPref(Settings.GLASS_REELS_CLEAR_GLASS.key, Settings.GLASS_REELS_CLEAR_GLASS.defaultValue);

        bar.removeCallbacks(null);
        controller.destroy();
    }

    @Test
    public void lightThemeForcesDarkGlassOnReelsTab() throws Exception {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        activity.getResources().getDisplayMetrics().density = 2f;

        FrameLayout root = new FrameLayout(activity);
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(new android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE));
        View homeTab = new View(activity);
        homeTab.setId(2001);
        homeTab.setSelected(true);
        View reelsTab = new View(activity);
        reelsTab.setId(2002);
        bar.addView(homeTab, new LinearLayout.LayoutParams(120, 96));
        bar.addView(reelsTab, new LinearLayout.LayoutParams(120, 96));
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
        java.lang.reflect.Field reelsField = LiquidGlassController.class.getDeclaredField("reelsTabId");
        reelsField.setAccessible(true);
        reelsField.setInt(glassController, 2002);
        java.lang.reflect.Field glassField = LiquidGlassController.class.getDeclaredField("glass");
        glassField.setAccessible(true);
        LiquidGlassDrawable drawable = (LiquidGlassDrawable) glassField.get(glassController);

        glassController.install();
        glassController.onPreDraw();
        assertFalse("Home tab in light theme should stay light glass", drawable.isDark());

        // Switch to Reels without Instagram updating tab_bar's white ColorDrawable background.
        homeTab.setSelected(false);
        reelsTab.setSelected(true);
        glassController.onPreDraw();
        assertTrue("Reels tab must always use dark glass even in light theme", drawable.isDark());

        // Switching back to Home returns to light glass.
        reelsTab.setSelected(false);
        homeTab.setSelected(true);
        glassController.onPreDraw();
        assertFalse("Returning to Home in light theme should restore light glass", drawable.isDark());

        bar.removeCallbacks(null);
        controller.destroy();
    }
    @Test
    public void onlyTallReelVideosGrowToFillThePage() {
        assertEquals(2530f / 2133f, LiquidGlassController.fillScale(1200, 2530, 1200, 2133), 0.001f);
        assertEquals(1f, LiquidGlassController.fillScale(1200, 2530, 1200, 1500), 0f);
        assertEquals(1f, LiquidGlassController.fillScale(1200, 2530, 1200, 675), 0f);
        assertEquals(1f, LiquidGlassController.fillScale(1200, 2289, 1200, 2289), 0f);
    }

    @Test
    public void statusIconsFollowTheContentWithoutFlickering() {
        assertTrue(StatusIconTone.darkIcons(0.9f, false));
        assertFalse(StatusIconTone.darkIcons(0.1f, true));
        assertTrue(StatusIconTone.darkIcons(0.5f, true));
        assertFalse(StatusIconTone.darkIcons(0.5f, false));
    }

    @Test
    public void anEnlargedVideoReachesTheStatusBarOnlyAtTheTop() {
        assertEquals(2670f / 2133f, LiquidGlassController.fillScale(1200, 2670, 1200, 2133), 0.001f);
        assertEquals(198, LiquidGlassController.fillClipTop(198, 1.25f, 140, 0));
        assertEquals(198, LiquidGlassController.fillClipTop(198, 1.25f, 140, -900));
        assertEquals(310, LiquidGlassController.fillClipTop(198, 1.25f, 140, 2530));
    }

    @Test
    public void onlyTheCounterShiftIsTakenOffALiftedOverlay() {
        android.content.Context context = org.robolectric.RuntimeEnvironment.getApplication();
        FrameLayout overlay = new FrameLayout(context), row = new FrameLayout(context);
        View pushed = new View(context), animating = new View(context);
        pushed.setTranslationY(241f);
        animating.setTranslationY(12f);
        row.addView(pushed);
        row.addView(animating);
        overlay.addView(row);

        LiquidGlassController.cancelCounterShift(overlay, -241f);

        assertEquals(0f, pushed.getTranslationY(), 0f);
        assertEquals(12f, animating.getTranslationY(), 0f);
    }

    @Test
    public void reelOverlaysAreTheViewsBesideTheVideo() {
        android.content.Context context = org.robolectric.RuntimeEnvironment.getApplication();
        FrameLayout pager = new FrameLayout(context), page = new FrameLayout(context);
        View media = new View(context), overlay = new View(context);
        media.setId(2001);
        View behind = new View(context);
        page.addView(behind);
        page.addView(media);
        page.addView(overlay);
        pager.addView(page);

        java.util.List<View> out = new java.util.ArrayList<>();
        LiquidGlassController.collectOverlays(pager, 2001, out, 0);

        assertEquals(java.util.Arrays.asList(behind, overlay), out);
    }

    @Test
    public void reelsHeaderFadesOutAsItSlidesIntoTheStatusBar() {
        assertEquals(1f, LiquidGlassController.headerAlpha(140, 140), 0f);
        assertEquals(0.5f, LiquidGlassController.headerAlpha(105, 140), 0.001f);
        assertEquals(0f, LiquidGlassController.headerAlpha(-40, 140), 0f);
    }
}
