/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.util.ReflectionHelpers;

import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar.NavigationButton;
import app.morphe.extension.youtube.testing.YouTubeTestApp;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, qualifiers = "mdpi")
public class GlassWideSearchBarTest {
    @Before
    public void installHost() {
        YouTubeTestApp.install();
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void tintRevealsTheHeaderAndKeepsTextReadableOnDarkLightAndCustomColors() {
        for (int toolbarColor : new int[] {Color.BLACK, Color.WHITE, 0xFF124260, 0xFF84601C, 0xFFBCA266}) {
            var box = new TextView(RuntimeEnvironment.getApplication());
            GlassWideSearchBar.style(box, toolbarColor, false);
            Bitmap pixels = drawBackground(box, toolbarColor);

            int pill = pixels.getPixel(90, 24);
            assertNotEquals(toolbarColor, pill);
            assertTrue(Math.abs(Color.red(pill) - Color.red(toolbarColor)) < 40);
            assertTrue(Math.abs(Color.green(pill) - Color.green(toolbarColor)) < 40);
            assertTrue(Math.abs(Color.blue(pill) - Color.blue(toolbarColor)) < 40);
            assertEquals(toolbarColor, pixels.getPixel(90, 3));
            assertEquals(toolbarColor, pixels.getPixel(1, 9));

            assertReadable(box, pill);
        }
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void ambientPillKeepsContrastAsTheLiveHeaderChangesIndependentlyOfTheTheme() {
        var box = new TextView(RuntimeEnvironment.getApplication());
        GlassWideSearchBar.style(box, Color.BLACK, true);

        int yellowPill = drawBackground(box, 0xFF858542).getPixel(90, 24);
        int bluePill = drawBackground(box, 0xFF124260).getPixel(90, 24);
        assertNotEquals(yellowPill, bluePill);
        assertReadable(box, yellowPill);
        assertReadable(box, bluePill);
        assertReadable(box, drawBackground(box, Color.WHITE).getPixel(90, 24));

        GlassWideSearchBar.style(box, Color.WHITE, true);
        assertReadable(box, drawBackground(box, Color.BLACK).getPixel(90, 24));
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void keyboardFocusStaysVisibleWithoutReducingLabelContrast() {
        for (int toolbarColor : new int[] {0xFF838383, Color.BLACK, Color.WHITE}) {
            var box = new TextView(RuntimeEnvironment.getApplication());
            GlassWideSearchBar.style(box, toolbarColor, false);
            Bitmap resting = drawBackground(box, toolbarColor);

            var background = box.getBackground();
            background.setState(new int[]{android.R.attr.state_enabled, android.R.attr.state_focused});
            background.jumpToCurrentState();
            Bitmap focused = drawBackground(box, toolbarColor);

            int focusedPill = focused.getPixel(90, 24);
            int focusOutline = focused.getPixel(90, 9);
            assertReadable(box, focusedPill);
            assertNotEquals(resting.getPixel(90, 9), focusOutline);
            assertTrue(contrast(focusOutline, focusedPill) >= 3f);
        }
    }

    private static Bitmap drawBackground(TextView box, int toolbarColor) {
        Bitmap pixels = Bitmap.createBitmap(180, 48, Bitmap.Config.ARGB_8888);
        pixels.eraseColor(toolbarColor);
        var background = box.getBackground();
        background.setBounds(0, 0, 180, 48);
        background.draw(new Canvas(pixels));
        return pixels;
    }

    private static void assertReadable(TextView box, int pill) {
        assertTrue(contrast(box.getCurrentTextColor(), pill) >= 4.5f);
    }

    private static float contrast(int first, int second) {
        float firstLuminance = Color.luminance(first);
        float secondLuminance = Color.luminance(second);
        return (Math.max(firstLuminance, secondLuminance) + 0.05f)
                / (Math.min(firstLuminance, secondLuminance) + 0.05f);
    }

    @Test
    public void stockSearchRemainsUntilTheReplacementIsUsableAndReturnsWhenItIsRemoved() {
        Settings.ENABLE_WIDE_SEARCH_BAR.save(true);
        Settings.ENABLE_WIDE_SEARCH_BAR_GLASS.save(true);
        ReflectionHelpers.setStaticField(NavigationButton.class, "selectedNavigationButton", NavigationButton.HOME);
        try (var controller = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var activity = controller.get();
            var root = new FrameLayout(activity);
            var stockSearch = new FrameLayout(activity);
            var stockIcon = new ImageView(activity);
            stockSearch.addView(stockIcon);
            root.addView(stockSearch);
            activity.setContentView(root);

            var opened = new AtomicInteger();
            stockIcon.setOnClickListener(view -> opened.incrementAndGet());
            WideSearchBarPatch.setSearchButtonView("SEARCH", stockSearch, stockIcon);
            WideSearchBarPatch.initializeWideSearchbar(new View(activity));
            assertEquals(View.VISIBLE, stockSearch.getVisibility());

            var header = new LinearLayout(activity);
            root.addView(header);
            WideSearchBarPatch.initializeWideSearchbar(header);
            var search = (TextView) header.getChildAt(0);
            int width = View.MeasureSpec.makeMeasureSpec(320, View.MeasureSpec.EXACTLY);
            int height = View.MeasureSpec.makeMeasureSpec(56, View.MeasureSpec.EXACTLY);
            root.measure(width, height);
            root.layout(0, 0, 320, 56);

            assertEquals(View.GONE, stockSearch.getVisibility());
            assertTrue(search.isFocusable());
            assertTrue(search.getText().length() > 0);
            assertTrue(search.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null));
            assertEquals(1, opened.get());

            root.removeView(header);
            assertEquals(View.VISIBLE, stockSearch.getVisibility());
        } finally {
            ReflectionHelpers.setStaticField(NavigationButton.class, "selectedNavigationButton", null);
            Settings.ENABLE_WIDE_SEARCH_BAR_GLASS.resetToDefault();
            Settings.ENABLE_WIDE_SEARCH_BAR.resetToDefault();
        }
    }
}
