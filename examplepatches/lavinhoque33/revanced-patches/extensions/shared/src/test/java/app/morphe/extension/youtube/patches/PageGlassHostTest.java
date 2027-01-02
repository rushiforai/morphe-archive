/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.SurfaceView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.shared.ui.glass.GlassCapsuleDrawable;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassBackdrop;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.testing.YouTubeTestApp;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, qualifiers = "mdpi", instrumentedPackages = "page.glass.fixture")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PageGlassHostTest {
    @Before
    public void install() {
        YouTubeTestApp.install();
    }

    private static final class RecordedFill extends ColorDrawable {
        int lastColor;
        int draws;

        RecordedFill(int color) {
            super(color);
        }

        @Override
        public void draw(Canvas canvas) {
            lastColor = getColor();
            draws++;
            super.draw(canvas);
        }
    }

    private static FrameLayout feed(RecordedFill fill) {
        var page = new FrameLayout(RuntimeEnvironment.getApplication());
        page.setBackground(fill);
        // A video forces the live capture to copy the feed background but never the surface itself.
        page.addView(new SurfaceView(page.getContext()));
        page.layout(0, 0, 320, 640);
        fill.setBounds(0, 0, 320, 640);
        return page;
    }

    @Test
    public void samePositionFeedReplacementInvalidatesWrappedTopBarAndRejectsWrongSize() {
        var app = RuntimeEnvironment.getApplication();
        var invalidations = new AtomicInteger();
        var backdrop = new View(app) {
            @Override
            public void invalidate() {
                invalidations.incrementAndGet();
                super.invalidate();
            }
        };
        var root = new FrameLayout(app);
        var first = feed(new RecordedFill(Color.RED));
        var secondFill = new RecordedFill(Color.BLUE);
        var second = feed(secondFill);
        root.addView(first);
        root.addView(second);
        root.addView(backdrop);
        var glass = new GlassTopBarPatch.GlassTopBarDrawable(backdrop);
        var wrapper = new InsetDrawable(glass, 0);
        backdrop.setBackground(wrapper);
        var portrait = new Rect(0, 0, 320, 80);
        wrapper.setBounds(portrait);
        var frame = new RenderNode("Home");
        glass.setSource(first);
        wrapper.draw(frame.beginRecording(320, 80));
        frame.endRecording();
        assertTrue(glass.hasLastBlur(portrait));

        invalidations.set(0);
        glass.setSource(second);
        assertTrue(invalidations.get() > 0);
        assertSame(wrapper, backdrop.getBackground());
        assertFalse(glass.hasLastBlur(portrait));

        wrapper.draw(frame.beginRecording(320, 80));
        frame.endRecording();
        assertEquals(Color.BLUE, secondFill.lastColor);
        assertTrue(glass.hasLastBlur(portrait));
        var landscape = new Rect(0, 0, 640, 60);
        assertFalse(glass.hasLastBlur(landscape));
        wrapper.setBounds(landscape);
        assertFalse(glass.hasLastBlur(portrait));
    }

    @Test
    public void stationaryTopBarFollowsInlineVideoGroupFillWithoutRedrawingItsOrdinaryChild() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var backdrop = new View(controller.get());
            controller.get().setContentView(backdrop);
            var glass = new GlassTopBarPatch.GlassTopBarDrawable(backdrop);
            backdrop.setBackground(glass);
            var bounds = new Rect(0, 0, 320, 80);
            glass.setBounds(bounds);

            var fill = new RecordedFill(Color.RED);
            var source = feed(fill);
            var parent = new FrameLayout(controller.get());
            parent.addView(source);
            var childDraws = new AtomicInteger();
            var child = new View(controller.get()) {
                @Override
                protected void onDraw(Canvas canvas) {
                    childDraws.incrementAndGet();
                    canvas.drawColor(Color.GREEN);
                }
            };
            source.addView(child);
            child.layout(0, 0, 60, 60);
            glass.setSource(source);
            backdrop.getViewTreeObserver().dispatchOnPreDraw();
            var frame = new RenderNode("Stationary Home");
            glass.draw(frame.beginRecording(320, 80));
            frame.endRecording();
            assertEquals(Color.RED, fill.lastColor);
            assertEquals(1, childDraws.get());

            fill.setColor(Color.BLUE);
            backdrop.getViewTreeObserver().dispatchOnPreDraw();
            assertEquals(Color.BLUE, fill.lastColor);
            assertTrue(glass.hasLastBlur(bounds));
            assertEquals(1, childDraws.get());
        }
    }

    @Test
    public void heldRefreshFollowsChangingPageFillWithoutRecordingTheFeedAgain() {
        var app = RuntimeEnvironment.getApplication();
        var page = new FrameLayout(app);
        var fill = new RecordedFill(Color.RED);
        var feedFill = new RecordedFill(Color.GREEN);
        var circle = new View(app);
        page.addView(feed(feedFill));
        page.addView(circle);
        page.setBackground(fill);
        page.layout(0, 0, 320, 640);
        page.getChildAt(0).layout(0, 0, 320, 640);
        circle.layout(120, 60, 160, 100);
        fill.setBounds(0, 0, 320, 640);
        var backdrop = new LiquidGlassBackdrop(true, null);
        backdrop.update(circle);
        assertEquals(Color.RED, fill.lastColor);
        assertEquals(1, feedFill.draws);

        fill.setColor(Color.BLUE);
        // Pre-draw alone must refresh an otherwise stationary indicator.
        assertFalse(backdrop.isOutdated(circle));
        assertEquals(Color.BLUE, fill.lastColor);
        assertEquals(1, feedFill.draws);

        // The feed is not an ancestor, but its video also requires a manually copied group.
        feedFill.setColor(Color.YELLOW);
        assertFalse(backdrop.isOutdated(circle));
        assertEquals(Color.YELLOW, feedFill.lastColor);
        assertEquals(2, fill.draws);
        backdrop.clear();
    }

    @Test
    public void refreshGlassLeavesTheSpinnerIntactAndItsCornersTransparent() {
        var circle = new ImageView(RuntimeEnvironment.getApplication());
        var spinner = new ColorDrawable(Color.BLUE);
        circle.setImageDrawable(spinner);
        circle.setBackgroundColor(Color.GREEN);
        Settings.REFRESH_INDICATOR_GLASS.save(true);
        try {
            GlassRefreshIndicatorPatch.onRefreshIndicatorCreated(circle);
            assertSame(spinner, circle.getDrawable());
            assertTrue(circle.getBackground() instanceof GlassCapsuleDrawable);
            var image = Bitmap.createBitmap(60, 60, Bitmap.Config.ARGB_8888);
            circle.getBackground().setBounds(0, 0, 60, 60);
            circle.getBackground().draw(new Canvas(image));
            assertEquals(Color.TRANSPARENT, image.getPixel(1, 1));
            assertEquals(255, Color.alpha(image.getPixel(30, 30)));
        } finally {
            Settings.REFRESH_INDICATOR_GLASS.resetToDefault();
        }
    }

    @Test
    public void lateTabInflationKeepsTheChevronActionAndOnlyReplacesTheTabOnce() {
        var watch = new FrameLayout(RuntimeEnvironment.getApplication());
        var sibling = new View(watch.getContext());
        var fill = new GradientDrawable();
        sibling.setBackground(fill);
        watch.addView(sibling);
        int tabId = View.generateViewId();
        MiniplayerTabGlassPatch.installTab(watch, tabId);

        var tab = new View(watch.getContext());
        tab.setId(tabId);
        var shape = new GradientDrawable();
        shape.setCornerRadius(10);
        tab.setBackground(shape);
        var presses = new AtomicInteger();
        tab.setOnClickListener(view -> presses.incrementAndGet());
        watch.addView(tab);
        MiniplayerTabGlassPatch.installTab(watch, tabId);
        var glass = tab.getBackground();
        assertTrue(glass instanceof GlassCapsuleDrawable);
        MiniplayerTabGlassPatch.installTab(watch, tabId);
        assertSame(glass, tab.getBackground());
        assertSame(fill, sibling.getBackground());
        assertTrue(tab.performClick());
        assertEquals(1, presses.get());
    }

    @Test
    public void tabLensMirrorsOnlyTheVisibleSliceOnBothSides() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var watch = new FrameLayout(controller.get());
            controller.get().setContentView(watch);
            var tab = new View(controller.get());
            watch.addView(tab);
            var host = new PageGlassHost(tab, false);
            int width = tab.getRootView().getWidth();
            assertTrue(width > 100);
            var bounds = new Rect(0, 0, 100, 50);
            var capsule = new RectF();
            tab.layout(-80, 0, 20, 50);
            host.getCapsule(bounds, capsule);
            assertEquals(new RectF(60, 0, 100, 50), capsule);
            tab.layout(width - 20, 0, width + 80, 50);
            host.getCapsule(bounds, capsule);
            assertEquals(new RectF(0, 0, 40, 50), capsule);
            tab.layout(width, 0, width + 100, 50);
            host.getCapsule(bounds, capsule);
            assertTrue(capsule.isEmpty());
        }
    }

    @Test
    public void topBarUsesPageGlowOnSoftwareCanvasAndDoesNotPaintBeyondTheBackdrop() {
        var backdrop = new View(RuntimeEnvironment.getApplication());
        var glass = new GlassTopBarPatch.GlassTopBarDrawable(backdrop);
        var frame = Bitmap.createBitmap(100, 90, Bitmap.Config.ARGB_8888);
        glass.setBounds(0, 0, 100, 60);
        glass.draw(new Canvas(frame), (canvas, bounds) -> canvas.drawColor(Color.CYAN));
        assertEquals(Color.CYAN, frame.getPixel(50, 10));
        assertEquals(Color.TRANSPARENT, frame.getPixel(50, 70));
    }

    @Test
    public void liquidOverridesOnlyFrostedControlsAndReleasesThemOnOptOut() {
        Settings.TOP_BAR_GLASS.save(true);
        Settings.LIQUID_GLASS.save(true);
        Settings.LIQUID_GLASS_TOP_BAR.save(true);
        try {
            assertFalse(Settings.TOP_BAR_GLASS_FADE.isAvailable());
            assertFalse(Settings.TOP_BAR_GLASS_OPACITY.isAvailable());
            Settings.LIQUID_GLASS_TOP_BAR.save(false);
            assertTrue(Settings.TOP_BAR_GLASS_FADE.isAvailable());
            assertTrue(Settings.TOP_BAR_GLASS_OPACITY.isAvailable());
            Settings.LIQUID_GLASS_TOP_BAR.save(true);
            Settings.LIQUID_GLASS.save(false);
            assertTrue(Settings.TOP_BAR_GLASS_FADE.isAvailable());
            assertTrue(Settings.TOP_BAR_GLASS_OPACITY.isAvailable());
            Settings.LIQUID_GLASS.save(true);
            Settings.TOP_BAR_GLASS.save(false);
            assertFalse(Settings.LIQUID_GLASS_TOP_BAR.isAvailable());
            assertFalse(Settings.TOP_BAR_GLASS_OPACITY.isAvailable());
        } finally {
            Settings.TOP_BAR_GLASS.resetToDefault();
            Settings.LIQUID_GLASS_TOP_BAR.resetToDefault();
            Settings.LIQUID_GLASS.resetToDefault();
        }
    }
}
