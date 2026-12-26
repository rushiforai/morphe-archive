package app.jellyfinsta.extension.instagram.patches.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.jellyfinsta.extension.instagram.settings.SharedPref;
import app.jellyfinsta.extension.instagram.settings.Settings;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class LiquidGlassDockTest {

    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        Utils.setContext(context);
        LiquidGlassDock.clearSettingsTrackingForTest();
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, true);
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, false);
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_HEIGHT.key, "100");
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_MAX_WIDTH.key, "100");
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_BUTTON_SPACING.key, "20");
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_FROST.key, "20");
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_RIM.key, "0");
    }

    @Test
    public void readsDefaultLowerCapsuleConfigWith20dpSpacing20PercentFrostAndZeroRim() {
        LiquidGlassDock.GlassConfig defaults = LiquidGlassDock.readConfig();
        assertTrue(defaults.capsuleShape);
        assertEquals(100, defaults.heightPercent);
        assertEquals(100, defaults.maxWidthPercent);
        assertEquals(20, defaults.buttonSpacingDp);
        assertEquals(20, defaults.frostPercent);
        assertEquals(0, defaults.rimPercent);
        assertEquals(0.20f, defaults.frost(), 0.0001f);
        assertEquals(0f, defaults.rim(), 0.0001f);
    }

    @Test
    public void clampsOutOfRangeGlassConfigValues() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, true);
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_HEIGHT.key, "999");
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_MAX_WIDTH.key, "10");
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_BUTTON_SPACING.key, "40");
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_FROST.key, "-5");
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_RIM.key, "150");

        LiquidGlassDock.GlassConfig config = LiquidGlassDock.readConfig();
        assertFalse(config.capsuleShape);
        assertEquals(135, config.heightPercent);
        assertEquals(65, config.maxWidthPercent);
        assertEquals(24, config.buttonSpacingDp);
        assertEquals(0, config.frostPercent);
        assertEquals(100, config.rimPercent);
    }

    @Test
    public void computesLuminanceAndDarkDetection() {
        assertTrue(LiquidGlassDock.isDarkColor(Color.BLACK));
        assertTrue(LiquidGlassDock.isDarkColor(0xFF191C1F));
        assertFalse(LiquidGlassDock.isDarkColor(Color.WHITE));
        assertFalse(LiquidGlassDock.isDarkColor(0xFFF3F5F7));
    }

    @Test
    public void computesJellyDeformationWhenApproachingAndRebounding() {
        float[] approaching = LiquidGlassDock.computeJellyDeltas(0.2f, 1.0f, 3.75f);
        assertTrue(approaching[0] > 0f);
        assertTrue(approaching[1] < 0f);

        float[] rebounding = LiquidGlassDock.computeJellyDeltas(1.2f, 1.0f, 3.75f);
        assertTrue(rebounding[0] < 0f);
        assertTrue(rebounding[1] > 0f);

        float[] settled = LiquidGlassDock.computeJellyDeltas(1.0f, 1.0f, 0f);
        assertEquals(0f, settled[0], 0.0001f);
        assertEquals(0f, settled[1], 0.0001f);
    }

    @Test
    public void defaultsToFloatingLowerCapsuleWithBottomLiftAnd20dpSpacing() {
        FrameLayout parent = new FrameLayout(context);
        LinearLayout tabBar = new LinearLayout(context);
        tabBar.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 196));
        tabBar.setClipToOutline(true);
        parent.addView(tabBar);

        InsetDrawable stockBg = new InsetDrawable(new ColorDrawable(0xFF191C1F), 16, 12, 16, 24);
        tabBar.setBackground(stockBg);
        tabBar.setPadding(24, 0, 24, 40);

        StateListDrawable pill = new StateListDrawable();
        pill.addState(new int[]{android.R.attr.state_selected}, new ColorDrawable(Color.WHITE));
        FrameLayout child0 = new FrameLayout(context);
        child0.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        child0.setBackground(pill);
        child0.setSelected(true);
        tabBar.addView(child0);

        FrameLayout child1 = new FrameLayout(context);
        child1.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        tabBar.addView(child1);

        LiquidGlassDock.onFloatingTabBarStyled(null, tabBar);

        assertTrue(tabBar.getBackground() instanceof InsetDrawable);
        InsetDrawable wrapped = (InsetDrawable) tabBar.getBackground();
        assertTrue(wrapped.getDrawable() instanceof LiquidGlassDock.LiquidGlassCapsuleDrawable);

        Rect padding = new Rect();
        wrapped.getPadding(padding);
        // Bottom inset lifted by 12dp above screen edge (density=1 -> +12px), icons lifted equally
        assertEquals(new Rect(16, 12, 16, 36), padding);
        assertEquals(24, tabBar.getPaddingLeft());
        assertEquals(0, tabBar.getPaddingTop());
        assertEquals(24, tabBar.getPaddingRight());
        assertEquals(52, tabBar.getPaddingBottom());
        assertEquals(208, tabBar.getLayoutParams().height);
        assertFalse(tabBar.getClipToOutline());
        assertFalse(tabBar.getClipChildren());
        assertFalse(tabBar.getClipToPadding());
        assertFalse(parent.getClipChildren());
        assertFalse(child0.getBackground() instanceof StateListDrawable);
        assertNotNull(child0.getBackground());
        assertTrue(child0.getBackground().isStateful());
        assertTrue(LiquidGlassDock.onTabBarColorUpdated(tabBar, Color.WHITE));
        Drawable filtered = LiquidGlassDock.filterTabItemBackground(child0, new StateListDrawable());
        assertSame(child0.getBackground(), filtered);
        assertTrue(((ViewGroup.MarginLayoutParams) child0.getLayoutParams()).rightMargin > 0);
    }

    @Test
    public void switchesToEdgeToEdgeDockWhenEdgeToEdgeToggleIsEnabled() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, true);

        FrameLayout parent = new FrameLayout(context);
        LinearLayout tabBar = new LinearLayout(context);
        tabBar.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 196));
        parent.addView(tabBar);

        InsetDrawable stockBg = new InsetDrawable(new ColorDrawable(0xFF191C1F), 16, 12, 16, 24);
        tabBar.setBackground(stockBg);
        tabBar.setPadding(24, 0, 24, 40);

        LiquidGlassDock.onFloatingTabBarStyled(null, tabBar);

        assertTrue(tabBar.getBackground() instanceof LiquidGlassDock.LiquidGlassCapsuleDrawable);
        assertEquals(24, tabBar.getPaddingLeft());
        assertEquals(0, tabBar.getPaddingTop());
        assertEquals(24, tabBar.getPaddingRight());
        assertEquals(40, tabBar.getPaddingBottom());
        assertEquals(184, tabBar.getLayoutParams().height);
    }

    @Test
    public void leavesDockUntouchedWhenDisabledInSettings() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, false);

        LinearLayout tabBar = new LinearLayout(context);
        Drawable stockBg = new InsetDrawable(new ColorDrawable(Color.BLACK), 10, 10, 10, 10);
        tabBar.setBackground(stockBg);

        LiquidGlassDock.onFloatingTabBarStyled(null, tabBar);
        assertSame(stockBg, tabBar.getBackground());
        assertFalse(LiquidGlassDock.onTabBarColorUpdated(tabBar, Color.WHITE));

        Drawable originalPill = new StateListDrawable();
        FrameLayout child = new FrameLayout(context);
        tabBar.addView(child);
        assertSame(originalPill, LiquidGlassDock.filterTabItemBackground(child, originalPill));
        assertFalse(LiquidGlassDock.shouldSuppressFloatingGradient());
        assertFalse(LiquidGlassDock.shouldForceFloatingTabBarStyle());
        assertEquals(180, LiquidGlassDock.adjustFloatingContentInset(null, 180));
    }

    @Test
    public void adjustsFloatingContentInsetAboveLiftedCapsule() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, true);
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, false);
        assertTrue(LiquidGlassDock.shouldForceFloatingTabBarStyle());

        // Without Activity density falls back to 3f: + (12dp + 8dp) * 3 = +60px above stock inset
        assertEquals(240, LiquidGlassDock.adjustFloatingContentInset(null, 180));

        // Edge-to-edge dock mode uses 0 bottom lift
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, true);
        assertEquals(180, LiquidGlassDock.adjustFloatingContentInset(null, 180));
    }

    @Test
    public void adjustsReelsOverlayAndScrubberAboveCapsuleWhenDockVisible() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, true);
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, false);
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_REELS_LIFT.key, true);

        FrameLayout parent = new FrameLayout(context);
        LinearLayout tabBar = new LinearLayout(context);
        tabBar.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 196));
        parent.addView(tabBar);
        tabBar.setBackground(new InsetDrawable(new ColorDrawable(0xFF191C1F), 16, 12, 16, 24));
        tabBar.setPadding(24, 0, 24, 40);

        LiquidGlassDock.onFloatingTabBarStyled(null, tabBar);

        // Capsule dockTopFromBottom = 160 + 24 + 12 = 196, plus 8dp (8px at density=1) = 204px -> 204dp
        long adjustedDp = LiquidGlassDock.adjustReelsOverlayBottomDimen(Double.doubleToRawLongBits(0.0d));
        assertEquals(204.0d, Double.longBitsToDouble(adjustedDp), 0.01d);

        long pxTag = 0x7ff9000000000000L;
        long adjustedPx = LiquidGlassDock.adjustReelsOverlayBottomDimen(pxTag);
        assertEquals(pxTag | 204L, adjustedPx);

        // Scrubber sits right on the Reels bottom edge above the capsule (+1dp at density=1 -> 197px)
        assertEquals(197.0d, Double.longBitsToDouble(LiquidGlassDock.adjustReelsScrubberBottomDimen(Double.doubleToRawLongBits(0.0d))), 0.01d);
        assertEquals(pxTag | 197L, LiquidGlassDock.adjustReelsScrubberBottomDimen(pxTag));

        // Edge-to-edge mode seats the scrubber flush on top of the dock (newBarH = 184, 0dp gap)
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, true);
        LiquidGlassDock.onFloatingTabBarStyled(null, tabBar);
        assertEquals(pxTag | 184L, LiquidGlassDock.adjustReelsScrubberBottomDimen(pxTag));
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, false);
        LiquidGlassDock.onFloatingTabBarStyled(null, tabBar);

        // Reels lift is always active even if the legacy pref key is false
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_REELS_LIFT.key, false);
        assertEquals(pxTag | 197L, LiquidGlassDock.adjustReelsScrubberBottomDimen(pxTag));

        // Hiding the dock restores stock dims
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_REELS_LIFT.key, true);
        tabBar.setVisibility(View.GONE);
        assertEquals(pxTag, LiquidGlassDock.adjustReelsOverlayBottomDimen(pxTag));
        assertEquals(pxTag, LiquidGlassDock.adjustReelsScrubberBottomDimen(pxTag));
    }

    @Test
    public void hidesDockWhileSettingsScreenIsActiveAndRestoresWhenDestroyed() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, true);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout root = new FrameLayout(activity);
        LinearLayout tabBar = new LinearLayout(activity);
        tabBar.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 196));
        tabBar.setBackground(new InsetDrawable(new ColorDrawable(0xFF191C1F), 16, 12, 16, 24));
        root.addView(tabBar);
        activity.setContentView(root);

        LiquidGlassDock.onFloatingTabBarStyled(activity, tabBar);
        assertEquals(View.VISIBLE, tabBar.getVisibility());
        assertFalse(LiquidGlassDock.isSettingsHiddenFor(activity));

        Object profileTabHost = new Object();
        Object homeTabHost = new Object();
        Object settingsRoot = new Object();
        Object settingsSub = new Object();

        LiquidGlassDock.onSettingsScreenOpened(settingsRoot, profileTabHost, activity);
        assertTrue(LiquidGlassDock.isSettingsHiddenFor(activity));
        assertEquals(View.GONE, tabBar.getVisibility());

        // Restyling while on settings keeps the dock hidden
        LiquidGlassDock.onFloatingTabBarStyled(activity, tabBar);
        assertEquals(View.GONE, tabBar.getVisibility());

        // Nested settings screen keeps dock hidden; popping child keeps root hidden
        LiquidGlassDock.onSettingsScreenOpened(settingsSub, profileTabHost, activity);
        LiquidGlassDock.onSettingsScreenDestroyed(settingsSub);
        assertTrue(LiquidGlassDock.isSettingsHiddenFor(activity));
        assertEquals(View.GONE, tabBar.getVisibility());

        // Switching to a different tab host unhides dock; returning to profile tab hides it again
        LiquidGlassDock.onTabHostResumed(homeTabHost, activity);
        assertFalse(LiquidGlassDock.isSettingsHiddenFor(activity));
        assertEquals(View.VISIBLE, tabBar.getVisibility());

        LiquidGlassDock.onTabHostResumed(profileTabHost, activity);
        assertTrue(LiquidGlassDock.isSettingsHiddenFor(activity));
        assertEquals(View.GONE, tabBar.getVisibility());

        // Popping root settings restores the dock
        LiquidGlassDock.onSettingsScreenDestroyed(settingsRoot);
        assertFalse(LiquidGlassDock.isSettingsHiddenFor(activity));
        assertEquals(View.VISIBLE, tabBar.getVisibility());
    }

    @Test
    public void shaderContainsExpectedUniforms() {
        assertNotNull(LiquidGlassDock.LIQUID_GLASS_REFRACTION_AGSL);
        assertTrue(LiquidGlassDock.LIQUID_GLASS_REFRACTION_AGSL.contains("uniform shader contents;"));
        assertTrue(LiquidGlassDock.LIQUID_GLASS_REFRACTION_AGSL.contains("uniform float2 uSize;"));
        assertTrue(LiquidGlassDock.LIQUID_GLASS_REFRACTION_AGSL.contains("uniform float uFrost;"));
        assertTrue(LiquidGlassDock.LIQUID_GLASS_REFRACTION_AGSL.contains("uniform float uRim;"));
        assertTrue(LiquidGlassDock.LIQUID_GLASS_REFRACTION_AGSL.contains("uniform float4 uInk;"));
    }

    @Test
    public void mapXToIndexSupportsLtrRtlAndClamping() {
        float[] ltr = new float[]{50f, 150f, 250f, 350f};
        assertEquals(0f, LiquidGlassDock.mapXToIndex(0f, ltr), 0.001f);
        assertEquals(0f, LiquidGlassDock.mapXToIndex(50f, ltr), 0.001f);
        assertEquals(1.5f, LiquidGlassDock.mapXToIndex(200f, ltr), 0.001f);
        assertEquals(3f, LiquidGlassDock.mapXToIndex(500f, ltr), 0.001f);

        float[] rtl = new float[]{350f, 250f, 150f, 50f};
        assertEquals(0f, LiquidGlassDock.mapXToIndex(400f, rtl), 0.001f);
        assertEquals(1.5f, LiquidGlassDock.mapXToIndex(200f, rtl), 0.001f);
        assertEquals(3f, LiquidGlassDock.mapXToIndex(10f, rtl), 0.001f);
    }

    @Test
    public void horizontalDragGlidesDropletAcrossTabsAndCommitsOnRelease() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, true);
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, false);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        FrameLayout root = new FrameLayout(activity);
        LinearLayout tabBar = new LinearLayout(activity);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setLayoutParams(new FrameLayout.LayoutParams(400, 100));

        int[] clicks = new int[4];
        View[] children = new View[4];
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            FrameLayout child = new FrameLayout(activity);
            child.setClickable(true);
            child.setOnClickListener(v -> {
                clicks[idx]++;
                for (int j = 0; j < 4; j++) {
                    children[j].setSelected(j == idx);
                }
            });
            children[i] = child;
            tabBar.addView(child, new LinearLayout.LayoutParams(100, 100));
        }
        children[0].setSelected(true);
        root.addView(tabBar);
        activity.setContentView(root);
        root.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(100, View.MeasureSpec.EXACTLY)
        );
        root.layout(0, 0, 400, 100);

        LiquidGlassDock.onFloatingTabBarStyled(activity, tabBar);
        assertEquals(0f, LiquidGlassDock.getAnimatedIndexForTest(tabBar), 0.001f);

        int[] screenLoc = new int[2];
        tabBar.getLocationOnScreen(screenLoc);
        float baseX = screenLoc[0];
        float baseY = screenLoc[1] + 50f;

        // Touch down on tab 0 should not consume, allowing normal clicks/taps
        MotionEvent down = MotionEvent.obtain(100, 100, MotionEvent.ACTION_DOWN, baseX + 50f, baseY, 0);
        assertFalse(LiquidGlassDock.onTabChildTouch(children[0], down));
        down.recycle();
        assertFalse(LiquidGlassDock.isDraggingForTest(tabBar));

        // Drag across past touchSlop to tab 2 center (x = 250)
        MotionEvent moveMid = MotionEvent.obtain(100, 116, MotionEvent.ACTION_MOVE, baseX + 150f, baseY, 0);
        assertTrue(LiquidGlassDock.onTabChildTouch(children[0], moveMid));
        moveMid.recycle();
        assertTrue(LiquidGlassDock.isDraggingForTest(tabBar));

        MotionEvent moveEnd = MotionEvent.obtain(100, 132, MotionEvent.ACTION_MOVE, baseX + 250f, baseY, 0);
        assertTrue(LiquidGlassDock.onTabChildTouch(children[0], moveEnd));
        moveEnd.recycle();

        // Advance several frames: droplet pops and glides smoothly toward tab 2 while still dragging
        long frameTime = 1_000_000_000L;
        for (int f = 0; f < 10; f++) {
            LiquidGlassDock.stepDockAnimForTest(tabBar, frameTime + f * 16_000_000L);
        }
        float midIndex = LiquidGlassDock.getAnimatedIndexForTest(tabBar);
        assertTrue("Expected smooth glide toward index 2, got " + midIndex, midIndex > 1.2f && midIndex <= 2.3f);
        assertTrue("Expected droplet to stay popped while gliding", LiquidGlassDock.getPopProgressForTest(tabBar) > 0.7f);
        assertEquals(0, clicks[2]);

        // Releasing commits tab 2 without firing click on original tab 0
        MotionEvent up = MotionEvent.obtain(100, 300, MotionEvent.ACTION_UP, baseX + 250f, baseY, 0);
        assertTrue(LiquidGlassDock.onTabChildTouch(children[0], up));
        up.recycle();
        assertFalse(LiquidGlassDock.isDraggingForTest(tabBar));
        assertEquals(0, clicks[0]);
        assertEquals(1, clicks[2]);
        assertTrue(children[2].isSelected());
    }

    @Test
    public void smallTapDoesNotStartDragOrSwallowClick() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, true);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        FrameLayout root = new FrameLayout(activity);
        LinearLayout tabBar = new LinearLayout(activity);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setLayoutParams(new FrameLayout.LayoutParams(400, 100));

        View[] children = new View[4];
        for (int i = 0; i < 4; i++) {
            FrameLayout child = new FrameLayout(activity);
            child.setClickable(true);
            children[i] = child;
            tabBar.addView(child, new LinearLayout.LayoutParams(100, 100));
        }
        children[0].setSelected(true);
        root.addView(tabBar);
        activity.setContentView(root);
        root.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(100, View.MeasureSpec.EXACTLY)
        );
        root.layout(0, 0, 400, 100);

        LiquidGlassDock.onFloatingTabBarStyled(activity, tabBar);

        int[] screenLoc = new int[2];
        tabBar.getLocationOnScreen(screenLoc);
        float x = screenLoc[0] + 150f;
        float y = screenLoc[1] + 50f;

        MotionEvent down = MotionEvent.obtain(200, 200, MotionEvent.ACTION_DOWN, x, y, 0);
        assertFalse(LiquidGlassDock.onTabChildTouch(children[1], down));
        down.recycle();

        MotionEvent tinyMove = MotionEvent.obtain(200, 216, MotionEvent.ACTION_MOVE, x + 2f, y, 0);
        assertFalse(LiquidGlassDock.onTabChildTouch(children[1], tinyMove));
        tinyMove.recycle();
        assertFalse(LiquidGlassDock.isDraggingForTest(tabBar));

        MotionEvent up = MotionEvent.obtain(200, 232, MotionEvent.ACTION_UP, x + 2f, y, 0);
        assertFalse(LiquidGlassDock.onTabChildTouch(children[1], up));
        up.recycle();
    }

    @Test
    public void touchInTopInsetAboveCapsulePassesThroughToSeekbar() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, true);
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, false);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        FrameLayout root = new FrameLayout(activity);
        LinearLayout tabBar = new LinearLayout(activity);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setLayoutParams(new FrameLayout.LayoutParams(400, 120));
        tabBar.setBackground(new InsetDrawable(new ColorDrawable(0xFF191C1F), 16, 12, 16, 24));

        View[] children = new View[4];
        for (int i = 0; i < 4; i++) {
            FrameLayout child = new FrameLayout(activity);
            child.setClickable(true);
            child.setOnTouchListener((v, ev) -> LiquidGlassDock.onTabChildTouch(v, ev));
            children[i] = child;
            tabBar.addView(child, new LinearLayout.LayoutParams(92, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        children[2].setSelected(true);
        root.addView(tabBar);
        activity.setContentView(root);

        tabBar.setPadding(16, 12, 16, 40);
        LiquidGlassDock.onFloatingTabBarStyled(activity, tabBar);
        root.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(160, View.MeasureSpec.EXACTLY)
        );
        root.layout(0, 0, 400, 160);

        // Touch in the transparent top inset above the capsule (y = 6 < 12 + 4) must pass through
        MotionEvent topInsetDown = MotionEvent.obtain(300, 300, MotionEvent.ACTION_DOWN, 200f, 6f, 0);
        assertFalse(tabBar.dispatchTouchEvent(topInsetDown));
        topInsetDown.recycle();
        assertFalse(LiquidGlassDock.isDraggingForTest(tabBar));

        // Horizontal swipe right on the top border (child local y = 2 -> bar y = 14 < 12 + 4) must not engage slider
        MotionEvent borderDown = MotionEvent.obtain(300, 305, MotionEvent.ACTION_DOWN, 50f, 2f, 0);
        assertFalse(LiquidGlassDock.onTabChildTouch(children[2], borderDown));
        borderDown.recycle();
        MotionEvent borderMove = MotionEvent.obtain(300, 310, MotionEvent.ACTION_MOVE, 130f, 2f, 0);
        assertFalse(LiquidGlassDock.onTabChildTouch(children[2], borderMove));
        borderMove.recycle();
        assertFalse(LiquidGlassDock.isDraggingForTest(tabBar));

        // Touch inside the capsule body (y = 50) still engages dock tracking & horizontal drag
        MotionEvent insideDown = MotionEvent.obtain(300, 315, MotionEvent.ACTION_DOWN, 200f, 50f, 0);
        assertTrue(tabBar.dispatchTouchEvent(insideDown));
        insideDown.recycle();

        MotionEvent insideDrag = MotionEvent.obtain(300, 330, MotionEvent.ACTION_MOVE, 300f, 50f, 0);
        assertTrue(tabBar.dispatchTouchEvent(insideDrag));
        insideDrag.recycle();
        assertTrue(LiquidGlassDock.isDraggingForTest(tabBar));

        MotionEvent insideUp = MotionEvent.obtain(300, 345, MotionEvent.ACTION_UP, 300f, 50f, 0);
        assertTrue(tabBar.dispatchTouchEvent(insideUp));
        insideUp.recycle();
    }

    public static class TestTabHostFragment extends Fragment {
        static final int CHILD_CONTAINER_ID = 0x7f0a1002;

        @Nullable
        @Override
        public View onCreateView(
                @NonNull LayoutInflater inflater,
                @Nullable ViewGroup container,
                @Nullable Bundle savedInstanceState
        ) {
            FrameLayout fl = new FrameLayout(requireContext());
            fl.setId(CHILD_CONTAINER_ID);
            return fl;
        }
    }

    public static class TestClipsFragment extends Fragment {
        static final int ROOT_CLIPS_ID = 0x7f0a2001;

        @Nullable
        @Override
        public View onCreateView(
                @NonNull LayoutInflater inflater,
                @Nullable ViewGroup container,
                @Nullable Bundle savedInstanceState
        ) {
            FrameLayout rootClips = new FrameLayout(requireContext());
            rootClips.setId(ROOT_CLIPS_ID);
            return rootClips;
        }
    }

    public static class TestPlainFragment extends Fragment {
        @Nullable
        @Override
        public View onCreateView(
                @NonNull LayoutInflater inflater,
                @Nullable ViewGroup container,
                @Nullable Bundle savedInstanceState
        ) {
            return new FrameLayout(requireContext());
        }
    }

    private static void installTestFragmentHooks(@NonNull FragmentActivity activity) {
        FragmentManager.FragmentLifecycleCallbacks cb = new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentCreated(
                    @NonNull FragmentManager fm,
                    @NonNull Fragment f,
                    @Nullable Bundle savedInstanceState
            ) {
                if (f.isAdded()) {
                    f.getChildFragmentManager().addOnBackStackChangedListener(
                            () -> LiquidGlassDock.onFragmentManagerBackStackChanged(f.getChildFragmentManager())
                    );
                }
                LiquidGlassDock.onFragmentCreated(f);
            }

            @Override
            public void onFragmentViewCreated(
                    @NonNull FragmentManager fm,
                    @NonNull Fragment f,
                    @NonNull View v,
                    @Nullable Bundle savedInstanceState
            ) {
                LiquidGlassDock.onFragmentViewCreated(f);
            }

            @Override
            public void onFragmentStarted(@NonNull FragmentManager fm, @NonNull Fragment f) {
                LiquidGlassDock.onFragmentStarted(f);
            }

            @Override
            public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                LiquidGlassDock.onFragmentResumed(f);
            }

            @Override
            public void onFragmentStopped(@NonNull FragmentManager fm, @NonNull Fragment f) {
                LiquidGlassDock.onFragmentStopped(f);
            }

            @Override
            public void onFragmentViewDestroyed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                LiquidGlassDock.onFragmentViewDestroyed(f);
            }

            @Override
            public void onFragmentDestroyed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                LiquidGlassDock.onFragmentDestroyed(f);
            }
        };
        activity.getSupportFragmentManager().registerFragmentLifecycleCallbacks(cb, true);
        activity.getSupportFragmentManager().addOnBackStackChangedListener(
                () -> LiquidGlassDock.onFragmentManagerBackStackChanged(activity.getSupportFragmentManager())
        );
    }

    @Test
    public void hidesDockOnStoryOpenedReelAndKeepsDockVisibleAndLiftedOnFeedOpenedReel() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, true);
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, false);
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_REELS_LIFT.key, true);
        LiquidGlassDock.setRootClipsLayoutIdForTest(TestClipsFragment.ROOT_CLIPS_ID);
        LiquidGlassDock.setFragmentContainerTagIdForTest(androidx.fragment.R.id.fragment_container_view_tag);

        FragmentActivity activity = Robolectric.buildActivity(FragmentActivity.class).setup().get();
        installTestFragmentHooks(activity);
        FrameLayout root = new FrameLayout(activity);
        FrameLayout fragContainer = new FrameLayout(activity);
        fragContainer.setId(0x7f0a1001);
        root.addView(fragContainer);

        LinearLayout tabBar = new LinearLayout(activity);
        tabBar.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 196));
        tabBar.setBackground(new InsetDrawable(new ColorDrawable(0xFF191C1F), 16, 12, 16, 24));
        tabBar.setPadding(24, 0, 24, 40);
        root.addView(tabBar);
        activity.setContentView(root);

        LiquidGlassDock.onFloatingTabBarStyled(activity, tabBar);
        TestTabHostFragment homeTabHost = new TestTabHostFragment();
        activity.getSupportFragmentManager()
                .beginTransaction()
                .add(0x7f0a1001, homeTabHost)
                .commitNow();
        LiquidGlassDock.onTabHostResumed(homeTabHost);

        // Simulate Stories hiding the dock before "Watch full reel" is tapped
        int storyVis = LiquidGlassDock.onNativeTabBarVisibilityRequested(activity, View.GONE);
        assertEquals(View.GONE, storyVis);
        tabBar.setVisibility(storyVis);

        // Story-opened Reel: dock must stay GONE (never cover the inline "Add comment..." bar)
        // and overlay/scrubber/inset stay at stock positions
        TestClipsFragment pushedReel = new TestClipsFragment();
        homeTabHost.getChildFragmentManager()
                .beginTransaction()
                .add(TestTabHostFragment.CHILD_CONTAINER_ID, pushedReel)
                .addToBackStack("story_reel")
                .commit();
        homeTabHost.getChildFragmentManager().executePendingTransactions();

        assertTrue(LiquidGlassDock.isPushedReelActiveFor(activity));
        assertTrue(LiquidGlassDock.isPushedReelHiddenFor(activity));
        assertTrue(LiquidGlassDock.isDockHiddenFor(activity));
        assertEquals(View.GONE, tabBar.getVisibility());
        // Native attempt to flash tabBar visible over Story-opened Reel must be suppressed to GONE
        assertEquals(View.GONE, LiquidGlassDock.onNativeTabBarVisibilityRequested(activity, View.VISIBLE));
        long pxTag = 0x7ff9000000000000L;
        assertEquals(pxTag, LiquidGlassDock.adjustReelsOverlayBottomDimen(pxTag));
        assertEquals(pxTag, LiquidGlassDock.adjustReelsScrubberBottomDimen(pxTag));
        assertEquals(180, LiquidGlassDock.adjustFloatingContentInset(activity, 180));

        // Navigating back to Stories keeps tabBar GONE (does not leave dock over Story)
        homeTabHost.getChildFragmentManager().popBackStackImmediate();
        assertFalse(LiquidGlassDock.isPushedReelActiveFor(activity));
        assertFalse(LiquidGlassDock.isPushedReelHiddenFor(activity));
        assertEquals(View.GONE, tabBar.getVisibility());

        // Returning from Stories to Feed allows native VISIBLE again; Home-feed Reel keeps dock visible & lifted
        int feedVis = LiquidGlassDock.onNativeTabBarVisibilityRequested(activity, View.VISIBLE);
        assertEquals(View.VISIBLE, feedVis);
        tabBar.setVisibility(feedVis);

        TestClipsFragment feedPushedReel = new TestClipsFragment();
        homeTabHost.getChildFragmentManager()
                .beginTransaction()
                .add(TestTabHostFragment.CHILD_CONTAINER_ID, feedPushedReel)
                .addToBackStack("feed_reel")
                .commit();
        homeTabHost.getChildFragmentManager().executePendingTransactions();
        assertTrue(LiquidGlassDock.isPushedReelActiveFor(activity));
        assertFalse(LiquidGlassDock.isPushedReelHiddenFor(activity));
        assertFalse(LiquidGlassDock.isDockHiddenFor(activity));
        assertEquals(View.VISIBLE, tabBar.getVisibility());
        assertEquals(pxTag | 204L, LiquidGlassDock.adjustReelsOverlayBottomDimen(pxTag));
        assertEquals(pxTag | 197L, LiquidGlassDock.adjustReelsScrubberBottomDimen(pxTag));
        assertEquals(200, LiquidGlassDock.adjustFloatingContentInset(activity, 180));

        // Hidden background Reels tab root_clips_layout with bottom padding must not cancel the pushed Reel lift
        FrameLayout backgroundRootClips = new FrameLayout(activity);
        backgroundRootClips.setId(TestClipsFragment.ROOT_CLIPS_ID);
        backgroundRootClips.setPadding(0, 0, 0, 196);
        backgroundRootClips.layout(0, 0, 1080, 2400);
        fragContainer.addView(backgroundRootClips, 0);
        assertEquals(pxTag | 204L, LiquidGlassDock.adjustReelsOverlayBottomDimen(pxTag));
        assertEquals(pxTag | 197L, LiquidGlassDock.adjustReelsScrubberBottomDimen(pxTag));
        fragContainer.removeView(backgroundRootClips);

        // Opening an opaque fragment (e.g. Profile) stops the pushed Reel while keeping Feed's VISIBLE dock
        TestPlainFragment profileFrag = new TestPlainFragment();
        homeTabHost.getChildFragmentManager()
                .beginTransaction()
                .replace(TestTabHostFragment.CHILD_CONTAINER_ID, profileFrag)
                .addToBackStack("profile")
                .commit();
        homeTabHost.getChildFragmentManager().executePendingTransactions();
        assertFalse(LiquidGlassDock.isPushedReelActiveFor(activity));
        assertEquals(View.VISIBLE, tabBar.getVisibility());

        // Popping Profile back to the pushed Reel keeps dock visible & lifted; popping Reel restores Feed's VISIBLE dock
        homeTabHost.getChildFragmentManager().popBackStackImmediate();
        assertTrue(LiquidGlassDock.isPushedReelActiveFor(activity));
        assertFalse(LiquidGlassDock.isPushedReelHiddenFor(activity));
        assertEquals(View.VISIBLE, tabBar.getVisibility());
        assertEquals(pxTag | 197L, LiquidGlassDock.adjustReelsScrubberBottomDimen(pxTag));

        homeTabHost.getChildFragmentManager().popBackStackImmediate();
        assertFalse(LiquidGlassDock.isPushedReelActiveFor(activity));
        assertEquals(View.VISIBLE, tabBar.getVisibility());
    }

    @Test
    public void keepsDockVisibleAndSeekbarLiftedOnRootReelsTab() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, true);
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, false);
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_REELS_LIFT.key, true);
        LiquidGlassDock.setRootClipsLayoutIdForTest(TestClipsFragment.ROOT_CLIPS_ID);
        LiquidGlassDock.setFragmentContainerTagIdForTest(androidx.fragment.R.id.fragment_container_view_tag);

        FragmentActivity activity = Robolectric.buildActivity(FragmentActivity.class).setup().get();
        installTestFragmentHooks(activity);
        FrameLayout root = new FrameLayout(activity);
        FrameLayout fragContainer = new FrameLayout(activity);
        fragContainer.setId(0x7f0a1001);
        root.addView(fragContainer);

        LinearLayout tabBar = new LinearLayout(activity);
        tabBar.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 196));
        tabBar.setBackground(new InsetDrawable(new ColorDrawable(0xFF191C1F), 16, 12, 16, 24));
        tabBar.setPadding(24, 0, 24, 40);
        root.addView(tabBar);
        activity.setContentView(root);

        LiquidGlassDock.onFloatingTabBarStyled(activity, tabBar);
        TestTabHostFragment reelsTabHost = new TestTabHostFragment();
        activity.getSupportFragmentManager()
                .beginTransaction()
                .add(0x7f0a1001, reelsTabHost)
                .commitNow();
        LiquidGlassDock.onTabHostResumed(reelsTabHost);

        TestClipsFragment rootReelsTab = new TestClipsFragment();
        reelsTabHost.getChildFragmentManager()
                .beginTransaction()
                .add(TestTabHostFragment.CHILD_CONTAINER_ID, rootReelsTab)
                .commitNow();

        assertFalse(LiquidGlassDock.isPushedReelActiveFor(activity));
        assertEquals(View.VISIBLE, tabBar.getVisibility());
        long pxTag = 0x7ff9000000000000L;
        assertEquals(pxTag | 197L, LiquidGlassDock.adjustReelsScrubberBottomDimen(pxTag));
        assertEquals(pxTag | 204L, LiquidGlassDock.adjustReelsOverlayBottomDimen(pxTag));
    }

    @Test
    public void premiumGlassSettingDefaultsOffAndUsesDispersionShaderAndClearerWash() {
        assertFalse(Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS.defaultValue);
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS.key, false);
        LiquidGlassDock.GlassConfig standard = LiquidGlassDock.readConfig();
        assertFalse(standard.premiumGlass);

        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS.key, true);
        LiquidGlassDock.GlassConfig premium = LiquidGlassDock.readConfig();
        assertTrue(premium.premiumGlass);
        assertTrue(standard.signature() != premium.signature());

        // Clearer tint when Premium Glass is enabled
        int stdDarkAlpha = Color.alpha(LiquidGlassDock.computeDockWashColor(true, 0.2f, false));
        int premDarkAlpha = Color.alpha(LiquidGlassDock.computeDockWashColor(true, 0.2f, true));
        assertTrue(premDarkAlpha < stdDarkAlpha);

        int stdLightAlpha = Color.alpha(LiquidGlassDock.computeDockWashColor(false, 0.2f, false));
        int premLightAlpha = Color.alpha(LiquidGlassDock.computeDockWashColor(false, 0.2f, true));
        assertTrue(premLightAlpha < stdLightAlpha);

        // Separate shader keeps the standard shader intact while adding YouPlay dispersion + vibrancy
        assertTrue(LiquidGlassDock.LIQUID_GLASS_PREMIUM_REFRACTION_AGSL.contains("uDispersion"));
        assertTrue(LiquidGlassDock.LIQUID_GLASS_PREMIUM_REFRACTION_AGSL.contains("circleMap"));
        assertTrue(LiquidGlassDock.LIQUID_GLASS_PREMIUM_REFRACTION_AGSL.contains("1.55"));
        assertFalse(LiquidGlassDock.LIQUID_GLASS_REFRACTION_AGSL.contains("uDispersion"));

        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS.key, false);
    }

    @Test
    public void enforcesTextureViewWheneverDockIsEnabled() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, true);
        assertTrue(LiquidGlassDock.shouldEnforceTextureView());

        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, false);
        assertFalse(LiquidGlassDock.shouldEnforceTextureView());

        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK.key, true);
    }
}
