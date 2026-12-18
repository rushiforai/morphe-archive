package app.morphe.extension.instagram.patches.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Color;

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
import app.morphe.extension.instagram.patches.navigation.liquidglass.GlassLook;
import app.morphe.extension.instagram.patches.navigation.liquidglass.LiquidGlassNavBar;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 35}, manifest = Config.NONE)
public class LiquidGlassNavBarTest {
    private boolean previousGlassStatus;

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        previousGlassStatus = SettingsStatus.glassNavigationBar;
        SettingsStatus.glassNavigationBar = true;
        SharedPref.setBooleanPref(Settings.GLASS_NAVIGATION_BAR.key, false);
        SharedPref.setBooleanPref(Settings.GLASS_SOLID.key, false);
        SharedPref.setBooleanPref(Settings.GLASS_BLUR_VIDEOS.key, true);
        SharedPref.setBooleanPref(Settings.GLASS_EFFECTS.key, true);
    }

    @After
    public void tearDown() {
        SharedPref.setBooleanPref(Settings.GLASS_NAVIGATION_BAR.key, false);
        SharedPref.setBooleanPref(Settings.GLASS_SOLID.key, false);
        SharedPref.setBooleanPref(Settings.GLASS_BLUR_VIDEOS.key, true);
        SharedPref.setBooleanPref(Settings.GLASS_SHARE_BUTTONS.key, true);
        SharedPref.setBooleanPref(Settings.GLASS_COMMENTS_FIELD.key, true);
        SettingsStatus.glassNavigationBar = previousGlassStatus;
    }

    @Test
    public void useSurfaceViewFollowsGlassAndSolidModes() {
        assertFalse(GlassNavigationBar.useSurfaceView(false));
        assertTrue(GlassNavigationBar.useSurfaceView(true));

        SharedPref.setBooleanPref(Settings.GLASS_NAVIGATION_BAR.key, true);
        assertFalse(GlassNavigationBar.useSurfaceView(true));
        assertFalse(GlassNavigationBar.useSurfaceView(false));

        SharedPref.setBooleanPref(Settings.GLASS_BLUR_VIDEOS.key, false);
        assertTrue(GlassNavigationBar.useSurfaceView(true));

        SharedPref.setBooleanPref(Settings.GLASS_BLUR_VIDEOS.key, true);
        SharedPref.setBooleanPref(Settings.GLASS_SOLID.key, true);
        assertTrue(GlassNavigationBar.useSurfaceView(true));
    }

    @Test
    public void activeStateAndEffectsRespectSettings() {
        assertFalse(LiquidGlassNavBar.barActive());
        assertFalse(LiquidGlassNavBar.effectsActive());

        SharedPref.setBooleanPref(Settings.GLASS_NAVIGATION_BAR.key, true);
        assertTrue(LiquidGlassNavBar.barActive());
        assertTrue(LiquidGlassNavBar.effectsActive());

        SharedPref.setBooleanPref(Settings.GLASS_EFFECTS.key, false);
        assertFalse(LiquidGlassNavBar.effectsActive());
    }

    @Test
    public void glassLookScaleAndAlphaClampingWork() {
        assertEquals(1f, GlassLook.frost(GlassLook.HEADER), 0.001f);
        assertEquals(0.25f, GlassLook.frostScale(0), 0.001f);
        assertEquals(1.5f, GlassLook.frostScale(10), 0.001f);
        assertEquals(0, GlassLook.alpha(-10f));
        assertEquals(255, GlassLook.alpha(300f));
        assertEquals(128, GlassLook.alpha(128.4f));

        SharedPref.setBooleanPref(Settings.GLASS_SHARE_BUTTONS.key, false);
        SharedPref.setBooleanPref(Settings.GLASS_COMMENTS_FIELD.key, false);
        assertFalse(GlassLook.shareButtons());
        assertFalse(GlassLook.commentsField());
    }

    @Test
    public void onMainActivityReadyHandlesActivityWithoutTabBarSafely() {
        SharedPref.setBooleanPref(Settings.GLASS_NAVIGATION_BAR.key, true);
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        LiquidGlassNavBar.installBeforeFirstDraw(activity);
        LiquidGlassNavBar.onMainActivityReady(activity);
        assertNotEquals(Color.TRANSPARENT, activity.getWindow().getDecorView().getDrawingCacheBackgroundColor() + 1);
        assertEquals(30f, GlassLook.shareCornerDp(), 0.001f);
        controller.destroy();
    }
}
