/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04
 * Written by lavinhoque33, 2026-11-20.
 * Modified by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;

import java.util.HashSet;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.CustomScaleTarget;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.VideoVerticalAlignment;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.VideoScaleMode;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class FullscreenVideoScaleTest {
    // The video content rectangle inside the 320x180 player view, as left, top, right and bottom.
    private static final float[] WIDESCREEN = {0f, 0f, 320f, 180f};
    private static final float[] FOUR_BY_THREE = {40f, 0f, 280f, 180f};

    private ActivityController<Activity> activity;
    private FrameLayout root;
    private View player;

    @Before
    public void setUp() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.45.90";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);

        activity = Robolectric.buildActivity(Activity.class);
        activity.get().setTheme(android.R.style.Theme_Material_NoActionBar_Fullscreen);
        activity.setup().visible();
        Utils.setActivity(activity.get());
        root = new FrameLayout(activity.get());
        player = new View(activity.get());
        root.addView(player, 320, 180);
        activity.get().setContentView(root);
        resizeWindow(480);
        player.layout(0, 0, 320, 180);
        resetCustomScale();
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.DEFAULT);
        Settings.FULLSCREEN_VIDEO_ALIGNMENT.save(VideoVerticalAlignment.CENTER);
        PlayerType.setFromString("WATCH_WHILE_FULLSCREEN");
    }

    @After
    public void tearDown() {
        resetCustomScale();
        Settings.FULLSCREEN_VIDEO_ALIGNMENT.save(VideoVerticalAlignment.CENTER);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.DEFAULT);
        PlayerType.setFromString("NONE");
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        Utils.setActivity(null);
        activity.close();
    }

    private static void resetCustomScale() {
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.PERCENT);
        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(0);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(0);
        FullscreenVideoScalePatch.setVideoSize(16, 9);
    }

    @Test
    public void previewUsesUnsavedTargetAndTurnsPresetsUprightForPortraitSources() {
        FullscreenVideoScalePatch.setVideoSize(9, 16);
        var preview = new VideoShapePreview(activity.get(), false);
        var screen = new VideoScaleGeometry.Region();
        var picture = new VideoScaleGeometry.Region();
        screen.set(0, 0, 1200, 900);

        preview.select(CustomScaleTarget.RATIO_3_2);
        preview.resolve(screen, picture);
        assertEquals(300f, picture.left, 0.01f);
        assertEquals(600f, picture.width(), 0.01f);

        preview.select(CustomScaleTarget.RATIO_16_10);
        preview.resolve(screen, picture);
        assertEquals(562.5f, picture.width(), 0.01f);
        assertEquals(CustomScaleTarget.PERCENT, Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.get());
    }

    @Test
    public void previewEditsOnlyFreeSpaceAndDiscardingItKeepsSavedDimensions() {
        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(25);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(50);
        Settings.FULLSCREEN_VIDEO_ALIGNMENT.save(VideoVerticalAlignment.BOTTOM);
        var preview = new VideoShapePreview(activity.get(), false);
        var screen = new VideoScaleGeometry.Region();
        var picture = new VideoScaleGeometry.Region();
        screen.set(0, 0, 320, 300);

        preview.edit(true, 100);
        preview.resolve(screen, picture);
        assertEquals(320f, picture.width(), 0.01f);
        assertEquals(60f, picture.top, 0.01f);

        preview.edit(false, 0);
        preview.resolve(screen, picture);
        assertEquals(120f, picture.top, 0.01f);

        screen.set(0, 0, 480, 180);
        preview.resolve(screen, picture);
        assertEquals(480f, picture.width(), 0.01f);
        var reopened = new VideoShapePreview(activity.get(), false);
        reopened.resolve(screen, picture);
        assertEquals(360f, picture.width(), 0.01f);
        assertEquals(50, Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.get().intValue());
    }

    private float landedX(float contentX) {
        View decor = activity.get().getWindow().getDecorView();
        float origin = 0f;
        for (View view = player; view != decor; view = (View) view.getParent()) {
            origin += view.getLeft();
        }

        return origin + player.getPivotX() + (contentX - player.getPivotX()) * player.getScaleX()
                + player.getTranslationX();
    }

    private float landedY(float contentY) {
        View decor = activity.get().getWindow().getDecorView();
        float origin = 0f;
        for (View view = player; view != decor; view = (View) view.getParent()) {
            origin += view.getTop();
        }

        return origin + player.getPivotY() + (contentY - player.getPivotY()) * player.getScaleY()
                + player.getTranslationY();
    }

    /** Where the video content ends up in the window, which is what the user sees. */
    private void assertPicture(float[] content, float left, float top, float right, float bottom) {
        assertEquals("left", left, landedX(content[0]), 0.05f);
        assertEquals("top", top, landedY(content[1]), 0.05f);
        assertEquals("right", right, landedX(content[2]), 0.05f);
        assertEquals("bottom", bottom, landedY(content[3]), 0.05f);
    }

    @Test
    public void defaultLeavesAnOngoingNativeAnimationAlone() {
        player.setPivotX(7f);
        player.setPivotY(11f);
        player.setScaleX(0.8f);
        player.setScaleY(0.9f);
        player.setTranslationX(19f);
        player.setTranslationY(-6f);

        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        assertEquals(7f, player.getPivotX(), 0f);
        assertEquals(11f, player.getPivotY(), 0f);
        assertEquals(0.8f, player.getScaleX(), 0f);
        assertEquals(0.9f, player.getScaleY(), 0f);
        assertEquals(19f, player.getTranslationX(), 0f);
        assertEquals(-6f, player.getTranslationY(), 0f);
    }

    @Test
    public void leavingStretchRestoresItsWorkButKeepsNewNativeTranslation() {
        player.setScaleX(0.8f);
        root.setClipChildren(true);
        assertFalse(player.isPivotSet());
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.STRETCH);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertTrue(player.getScaleX() > 1f);
        assertFalse(root.getClipChildren());

        // The host has started its exit animation before its player-type callback reaches RVX.
        player.setTranslationX(27f);
        PlayerType.setFromString("WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN");
        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        assertEquals(27f, player.getTranslationX(), 0f);
        assertEquals(0.8f, player.getScaleX(), 0f);
        assertFalse(player.isPivotSet());
        assertTrue(root.getClipChildren());
    }

    @Test
    public void returningFromZoomToDefaultReleasesTheHostView() {
        player.setPivotX(33f);
        player.setPivotY(17f);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.ZOOM);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertTrue(player.getScaleX() > 1f);
        assertEquals(player.getScaleX(), player.getScaleY(), 0.001f);

        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.DEFAULT);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertEquals(1f, player.getScaleX(), 0f);
        assertEquals(1f, player.getScaleY(), 0f);
        assertEquals(33f, player.getPivotX(), 0f);
        assertEquals(17f, player.getPivotY(), 0f);

        player.setTranslationY(22f);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertEquals(22f, player.getTranslationY(), 0f);
    }

    @Test
    public void defaultRestoresThePreviousTargetNotItsReplacement() {
        player.setScaleX(0.75f);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.STRETCH);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertTrue(player.getScaleX() > 1f);

        View replacement = new View(activity.get());
        root.addView(replacement, 320, 180);
        replacement.layout(0, 0, 320, 180);
        replacement.setScaleX(0.6f);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.DEFAULT);
        FullscreenVideoScalePatch.onPlayerViewLayout(replacement);

        assertEquals(0.75f, player.getScaleX(), 0f);
        assertEquals(0.6f, replacement.getScaleX(), 0f);
    }

    @Test
    public void zoomFollowsTheWindowWhenAndroidMovesItDuringATransition() {
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.ZOOM);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        float left = player.getTranslationX();
        float top = player.getTranslationY();

        View decor = activity.get().getWindow().getDecorView();
        decor.setTranslationX(37f);
        decor.setTranslationY(23f);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        assertEquals(left, player.getTranslationX(), 0f);
        assertEquals(top, player.getTranslationY(), 0f);
    }

    @Test
    public void legacyStretchAndZoomIgnoreTheCustomSettings() {
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.RATIO_3_2);
        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(40);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(60);

        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.STRETCH);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertEquals(800f / 320f, player.getScaleX(), 0.001f);
        assertEquals(480f / 180f, player.getScaleY(), 0.001f);
        assertPicture(WIDESCREEN, 0f, 0f, 800f, 480f);

        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.ZOOM);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertEquals(480f / 180f, player.getScaleX(), 0.001f);
        assertEquals(player.getScaleX(), player.getScaleY(), 0.001f);
        assertEquals(400f, landedX(160f), 0.05f);
        assertEquals(240f, landedY(90f), 0.05f);
    }

    @Test
    public void customWithoutPercentagesIsTheFittedPicture() {
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        // 16:9 fills the 800 pixel width of the window and leaves 15 pixels above and below.
        assertEquals(2.5f, player.getScaleX(), 0.001f);
        assertEquals(2.5f, player.getScaleY(), 0.001f);
        assertPicture(WIDESCREEN, 0f, 15f, 800f, 465f);
    }

    @Test
    public void customAtFullPercentagesMatchesStretch() {
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.STRETCH);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        float stretchScaleX = player.getScaleX();
        float stretchScaleY = player.getScaleY();
        float stretchTranslationX = player.getTranslationX();
        float stretchTranslationY = player.getTranslationY();

        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(100);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(100);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        assertEquals(stretchScaleX, player.getScaleX(), 0.001f);
        assertEquals(stretchScaleY, player.getScaleY(), 0.001f);
        assertEquals(stretchTranslationX, player.getTranslationX(), 0.01f);
        assertEquals(stretchTranslationY, player.getTranslationY(), 0.01f);
        assertPicture(WIDESCREEN, 0f, 0f, 800f, 480f);
    }

    @Test
    public void customHeightGrowsOnlyTheAxisThatHasRoom() {
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(50);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        // The 16:9 picture is already as wide as the window, so only the height goes from 450 to 465.
        assertPicture(WIDESCREEN, 0f, 7.5f, 800f, 472.5f);

        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(100);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertPicture(WIDESCREEN, 0f, 7.5f, 800f, 472.5f);
    }

    @Test
    public void customWidthAndHeightAreIndependentForANarrowVideo() {
        FullscreenVideoScalePatch.setVideoSize(640, 480);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        // A 4:3 picture is as tall as the window, 640 wide and centered.
        assertPicture(FOUR_BY_THREE, 80f, 0f, 720f, 480f);

        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(50);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertPicture(FOUR_BY_THREE, 40f, 0f, 760f, 480f);

        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(100);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertPicture(FOUR_BY_THREE, 40f, 0f, 760f, 480f);

        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(100);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertPicture(FOUR_BY_THREE, 0f, 0f, 800f, 480f);
    }

    @Test
    public void customNeverZoomsPastTheWindow() {
        FullscreenVideoScalePatch.setVideoSize(640, 480);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        // Stored values beyond the slider range are clamped, never used as a zoom.
        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(250);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(-30);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        assertPicture(FOUR_BY_THREE, 0f, 0f, 800f, 480f);
    }

    @Test
    public void presetsFillTheLargestCenteredAreaWhateverThePercentages() {
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(100);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(100);

        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.RATIO_16_10);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        // The window is wider than 16:10, so the area is as tall as the window with bars at the sides.
        assertPicture(WIDESCREEN, 16f, 0f, 784f, 480f);

        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.RATIO_3_2);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertPicture(WIDESCREEN, 40f, 0f, 760f, 480f);

        // The whole video fills the area even when its own shape differs, so nothing is cropped.
        FullscreenVideoScalePatch.setVideoSize(640, 480);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertPicture(FOUR_BY_THREE, 40f, 0f, 760f, 480f);
    }

    @Test
    public void changingTheSettingsMovesThePictureOnTheNextDrawWithoutALayout() {
        FullscreenVideoScalePatch.setVideoSize(640, 480);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertPicture(FOUR_BY_THREE, 80f, 0f, 720f, 480f);

        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(100);
        player.getViewTreeObserver().dispatchOnPreDraw();
        assertPicture(FOUR_BY_THREE, 0f, 0f, 800f, 480f);

        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.RATIO_3_2);
        player.getViewTreeObserver().dispatchOnPreDraw();
        assertPicture(FOUR_BY_THREE, 40f, 0f, 760f, 480f);
    }

    @Test
    public void leavingCustomOrFullscreenReleasesTheHostView() {
        player.setScaleX(0.8f);
        player.setTranslationY(5f);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(100);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertTrue(player.getScaleX() > 1f);
        assertFalse(root.getClipChildren());

        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.DEFAULT);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertEquals(0.8f, player.getScaleX(), 0f);
        assertEquals(5f, player.getTranslationY(), 0f);
        assertFalse(player.isPivotSet());

        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertTrue(player.getScaleX() > 1f);

        PlayerType.setFromString("WATCH_WHILE_MAXIMIZED");
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertEquals(0.8f, player.getScaleX(), 0f);
        assertEquals(5f, player.getTranslationY(), 0f);
        assertTrue(root.getClipChildren());
    }

    @Test
    public void customDoesNotScaleTheTabletWatchPane() {
        PlayerType.setFromString("WATCH_WHILE_MAXIMIZED");
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(100);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(100);

        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        assertEquals(1f, player.getScaleX(), 0f);
        assertEquals(1f, player.getScaleY(), 0f);
        assertEquals(0f, player.getTranslationX(), 0f);
        assertEquals(0f, player.getTranslationY(), 0f);
    }

    @Test
    public void customIsOnlyConfiguredOnceItDiffersFromFit() {
        assertFalse(FullscreenVideoScalePatch.isCustomScaleConfigured());

        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(1);
        assertTrue(FullscreenVideoScalePatch.isCustomScaleConfigured());
        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(0);

        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(1);
        assertTrue(FullscreenVideoScalePatch.isCustomScaleConfigured());
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(0);

        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.RATIO_16_10);
        assertTrue(FullscreenVideoScalePatch.isCustomScaleConfigured());
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.PERCENT);
        assertFalse(FullscreenVideoScalePatch.isCustomScaleConfigured());
    }

    @Test
    public void everyCustomSettingChangesTheKeyThatRefreshesCaptions() {
        int initial = FullscreenVideoScalePatch.customScaleKey();

        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(7);
        int width = FullscreenVideoScalePatch.customScaleKey();
        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(0);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(7);
        int height = FullscreenVideoScalePatch.customScaleKey();
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(0);
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.RATIO_3_2);
        int target = FullscreenVideoScalePatch.customScaleKey();
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.PERCENT);

        assertEquals(initial, FullscreenVideoScalePatch.customScaleKey());
        assertEquals(4, new HashSet<>(List.of(initial, width, height, target)).size());
    }

    private void resizeWindow(int height) {
        View decor = activity.get().getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 800, height);
    }

    /**
     * A player that fills the window, as it does in fullscreen, with the video surface where the app laid it
     * out. The surface is the video content, so it is the rectangle that {@link #assertPicture} follows.
     */
    private float[] installWindowSizedPlayer(int surfaceLeft, int surfaceTop, int surfaceRight, int surfaceBottom) {
        root.removeView(player);

        FrameLayout window = new FrameLayout(activity.get());
        TextureView surface = new TextureView(activity.get());
        window.addView(surface, surfaceRight - surfaceLeft, surfaceBottom - surfaceTop);
        root.addView(window, root.getWidth(), root.getHeight());
        window.layout(0, 0, root.getWidth(), root.getHeight());
        surface.layout(surfaceLeft, surfaceTop, surfaceRight, surfaceBottom);
        player = window;

        return new float[] {surfaceLeft, surfaceTop, surfaceRight, surfaceBottom};
    }

    private void alignFit(VideoVerticalAlignment alignment) {
        Settings.FULLSCREEN_VIDEO_ALIGNMENT.save(alignment);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
    }

    @Test
    public void fitIsLeftAloneWhileTheAlignmentIsCenter() {
        installWindowSizedPlayer(0, 15, 800, 465);
        root.setClipChildren(true);

        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        player.getViewTreeObserver().dispatchOnPreDraw();

        assertEquals(1f, player.getScaleX(), 0f);
        assertEquals(1f, player.getScaleY(), 0f);
        assertEquals(0f, player.getTranslationX(), 0f);
        assertEquals(0f, player.getTranslationY(), 0f);
        assertTrue(root.getClipChildren());
    }

    @Test
    public void fitTopAndBottomMoveThePictureIntoTheBarsWithoutScalingIt() {
        float[] picture = installWindowSizedPlayer(0, 15, 800, 465);
        root.setClipChildren(true);

        alignFit(VideoVerticalAlignment.TOP);
        assertEquals(1f, player.getScaleX(), 0f);
        assertEquals(1f, player.getScaleY(), 0f);
        assertEquals(0f, player.getTranslationX(), 0f);
        assertPicture(picture, 0f, 0f, 800f, 450f);
        assertFalse(root.getClipChildren());

        alignFit(VideoVerticalAlignment.BOTTOM);
        assertEquals(1f, player.getScaleY(), 0f);
        assertPicture(picture, 0f, 30f, 800f, 480f);

        alignFit(VideoVerticalAlignment.CENTER);
        assertEquals(0f, player.getTranslationY(), 0f);
        assertPicture(picture, 0f, 15f, 800f, 465f);
        assertTrue(root.getClipChildren());
    }

    @Test
    public void fitAlignmentAddsToTheTransformOfTheAppAndGivesItBack() {
        float[] picture = installWindowSizedPlayer(0, 15, 800, 465);
        player.setTranslationX(19f);
        player.setTranslationY(-6f);

        // Only 9 pixels are left above the picture, so Top moves it by 9 to the top of the window.
        alignFit(VideoVerticalAlignment.TOP);
        assertEquals(19f, player.getTranslationX(), 0f);
        assertEquals(-15f, player.getTranslationY(), 0.01f);
        assertPicture(picture, 19f, 0f, 819f, 450f);

        // Later draws start from the translation of the app, not from the one that was added.
        player.getViewTreeObserver().dispatchOnPreDraw();
        player.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(-15f, player.getTranslationY(), 0.01f);

        alignFit(VideoVerticalAlignment.CENTER);
        assertEquals(19f, player.getTranslationX(), 0f);
        assertEquals(-6f, player.getTranslationY(), 0f);
    }

    @Test
    public void fitAlignmentKeepsTheScaleOfTheApp() {
        float[] picture = installWindowSizedPlayer(0, 15, 800, 465);
        player.setPivotX(400f);
        player.setPivotY(240f);
        player.setScaleX(0.9f);
        player.setScaleY(0.9f);
        // The app has made the picture smaller around the center, which leaves 37.5 pixels above and below it.
        alignFit(VideoVerticalAlignment.TOP);

        assertEquals(0.9f, player.getScaleX(), 0f);
        assertEquals(0.9f, player.getScaleY(), 0f);
        assertEquals(0f, landedY(picture[1]), 0.05f);

        alignFit(VideoVerticalAlignment.CENTER);
        assertEquals(0.9f, player.getScaleY(), 0f);
        assertEquals(0f, player.getTranslationY(), 0f);
    }

    @Test
    public void leavingStretchForAnAlignedFitRestoresTheScale() {
        float[] picture = installWindowSizedPlayer(0, 15, 800, 465);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.STRETCH);
        alignFit(VideoVerticalAlignment.TOP);
        // Stretch fills the window, so the alignment has no effect on it.
        assertPicture(picture, 0f, 0f, 800f, 480f);

        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.DEFAULT);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        assertEquals(1f, player.getScaleX(), 0f);
        assertEquals(1f, player.getScaleY(), 0f);
        assertPicture(picture, 0f, 0f, 800f, 450f);
    }

    @Test
    public void fitAlignmentEndsWithFullscreen() {
        installWindowSizedPlayer(0, 15, 800, 465);
        alignFit(VideoVerticalAlignment.TOP);
        assertEquals(-15f, player.getTranslationY(), 0.01f);

        PlayerType.setFromString("WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN");
        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        assertEquals(0f, player.getTranslationY(), 0f);
    }

    @Test
    public void aPinchZoomedPictureOnlyMovesByTheSpaceThatIsLeft() {
        // The zoom resizes the video surface, which is how the space above and below the picture fades out.
        int[] spaces = {15, 6, -4};
        float[] expectedTop = {-15f, -6f, 0f};

        for (int i = 0; i < spaces.length; i++) {
            float[] picture = installWindowSizedPlayer(0, spaces[i], 800, 480 - spaces[i]);

            alignFit(VideoVerticalAlignment.TOP);

            assertEquals("space " + spaces[i], expectedTop[i], player.getTranslationY(), 0.01f);
            assertEquals(Math.min(0f, spaces[i]), landedY(picture[1]), 0.05f);
        }
    }

    @Test
    public void aVideoThatFillsTheWindowHasNothingToAlign() {
        float[] picture = installWindowSizedPlayer(40, 0, 760, 480);

        alignFit(VideoVerticalAlignment.BOTTOM);

        assertEquals(0f, player.getTranslationY(), 0f);
        assertPicture(picture, 40f, 0f, 760f, 480f);
    }

    @Test
    public void customPresetsAlignToTheTopAndTheBottomOfTheWindow() {
        // The window is 4:3, so the 16:10 area is 800 by 500 and the 3:2 area is 800 by 533.3.
        resizeWindow(600);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.RATIO_16_10);

        alignFit(VideoVerticalAlignment.TOP);
        assertPicture(WIDESCREEN, 0f, 0f, 800f, 500f);
        alignFit(VideoVerticalAlignment.CENTER);
        assertPicture(WIDESCREEN, 0f, 50f, 800f, 550f);
        alignFit(VideoVerticalAlignment.BOTTOM);
        assertPicture(WIDESCREEN, 0f, 100f, 800f, 600f);

        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.RATIO_3_2);
        alignFit(VideoVerticalAlignment.TOP);
        assertPicture(WIDESCREEN, 0f, 0f, 800f, 533.33f);
        alignFit(VideoVerticalAlignment.BOTTOM);
        assertPicture(WIDESCREEN, 0f, 66.67f, 800f, 600f);
    }

    @Test
    public void customPercentagesAlignToTheTopAndTheBottomOfTheWindow() {
        resizeWindow(600);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(50);

        // Half of the gap from the fitted 450 to the window's 600 is a picture 525 high.
        alignFit(VideoVerticalAlignment.TOP);
        assertPicture(WIDESCREEN, 0f, 0f, 800f, 525f);
        alignFit(VideoVerticalAlignment.BOTTOM);
        assertPicture(WIDESCREEN, 0f, 75f, 800f, 600f);

        // A picture that fills the window has nowhere to go.
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(100);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertPicture(WIDESCREEN, 0f, 0f, 800f, 600f);
    }

    @Test
    public void customAlignmentIsOnlyAppliedInFullscreen() {
        resizeWindow(600);
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.RATIO_16_10);
        alignFit(VideoVerticalAlignment.BOTTOM);
        assertPicture(WIDESCREEN, 0f, 100f, 800f, 600f);

        PlayerType.setFromString("WATCH_WHILE_MAXIMIZED");
        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        assertEquals(1f, player.getScaleX(), 0f);
        assertEquals(0f, player.getTranslationY(), 0f);
    }

    @Test
    public void theAlignmentButtonNeedsFreeSpaceThatDoesNotDependOnTheAlignment() {
        resizeWindow(600);
        installWindowSizedPlayer(0, 75, 800, 525);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);
        assertTrue(FullscreenVideoScalePatch.hasVerticalAlignmentSpace());

        // Moving the picture does not take the space away, or the button would disappear once it is used.
        alignFit(VideoVerticalAlignment.TOP);
        assertEquals(-75f, player.getTranslationY(), 0.01f);
        assertTrue(FullscreenVideoScalePatch.hasVerticalAlignmentSpace());

        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.STRETCH);
        assertFalse(FullscreenVideoScalePatch.hasVerticalAlignmentSpace());

        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.RATIO_16_10);
        assertTrue(FullscreenVideoScalePatch.hasVerticalAlignmentSpace());
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.PERCENT);
        Settings.FULLSCREEN_VIDEO_SCALE_WIDTH.save(100);
        Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT.save(100);
        assertFalse(FullscreenVideoScalePatch.hasVerticalAlignmentSpace());
    }

    @Test
    public void aVideoThatFillsTheWindowGivesTheButtonNothingToShow() {
        installWindowSizedPlayer(40, 0, 760, 480);
        FullscreenVideoScalePatch.onPlayerViewLayout(player);

        assertFalse(FullscreenVideoScalePatch.hasVerticalAlignmentSpace());
    }

    @Test
    public void alignmentSettingIsAvailableOnlyForFitAndCustom() {
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.DEFAULT);
        assertTrue(Settings.FULLSCREEN_VIDEO_ALIGNMENT.isAvailable());
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.CUSTOM);
        assertTrue(Settings.FULLSCREEN_VIDEO_ALIGNMENT.isAvailable());
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.STRETCH);
        assertFalse(Settings.FULLSCREEN_VIDEO_ALIGNMENT.isAvailable());
        Settings.FULLSCREEN_VIDEO_SCALE.save(VideoScaleMode.ZOOM);
        assertFalse(Settings.FULLSCREEN_VIDEO_ALIGNMENT.isAvailable());
    }
}
