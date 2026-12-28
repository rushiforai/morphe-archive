/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;

import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.RenderNode;
import android.graphics.drawable.ColorDrawable;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.util.ReflectionHelpers;

import java.lang.ref.WeakReference;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.feed.FeedViewCountPatch;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.VideoInformation;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class GlassThumbnailBadgesTest {
    @Before
    public void installTargetVersion() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.13.164";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
    }
    @Test
    @Config(qualifiers = "ldrtl-mdpi")
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void mirroredInlineTracksCountdownTicksAndRemountsAndRestoresNativeVisibility() {
        RuntimeEnvironment.getApplication().getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var window = new FrameLayout(activity.get());
            activity.get().setContentView(window);
            var blur = new BlurToggle();
            var card = new TimerCard(blur.context(activity.get()));
            var thumbnail = new ImageView(activity.get());
            thumbnail.setImageDrawable(new ColorDrawable(0xff008866));
            var timer = new RecordingTimer(activity.get());
            timer.setText("3:47");
            var otherTimer = new TextView(activity.get());
            otherTimer.setText("25:14");
            window.addView(card);
            card.addView(thumbnail);
            window.addView(otherTimer);
            window.addView(timer);
            card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            window.layout(0, 0, 360, 300);
            card.layout(6, 18, 354, 280);
            Rect frame = new Rect(12, 0, 336, 182);
            thumbnail.layout(frame.left, frame.top, frame.right, frame.bottom);
            timer.layout(26, 173, 66, 193);
            otherTimer.layout(293, 173, 333, 193);
            assertEquals(View.LAYOUT_DIRECTION_RTL, card.getLayoutDirection());

            var finder = new GlassThumbnailBadgesPatch.DurationGlass();
            Map<ComponentHost, WeakReference<GlassThumbnailBadgesPatch.DurationGlass>> overlays =
                    ReflectionHelpers.getStaticField(GlassThumbnailBadgesPatch.class, "durationGlasses");
            overlays.put(card, new WeakReference<>(finder));
            Rect estimate = GlassThumbnailBadgesPatch.mirroredTimerEstimate(card, frame, null);
            finder.setBadge(card, null, estimate);

            // Use the real view-count overlay while providing the card data normally supplied by the patch hooks.
            Class<?> type = ReflectionHelpers.loadClass(getClass().getClassLoader(),
                    FeedViewCountPatch.class.getName() + "$ViewCountBadge");
            Drawable count = (Drawable) ReflectionHelpers.callConstructor(type,
                    ReflectionHelpers.ClassParameter.from(ViewGroup.class, card));
            ReflectionHelpers.setField(count, "glass", new GlassThumbnailBadgesPatch.Glass());
            ReflectionHelpers.callInstanceMethod(count, "bind",
                    ReflectionHelpers.ClassParameter.from(ViewGroup.class, card),
                    ReflectionHelpers.ClassParameter.from(String.class, "843 K"),
                    ReflectionHelpers.ClassParameter.from(Rect.class, null),
                    ReflectionHelpers.ClassParameter.from(Rect.class, frame));
            count.setAlpha(255);
            Rect staticBounds = new Rect(count.getBounds());
            RenderNode node = new RenderNode("RTL count test");
            count.draw(node.beginRecording(348, 262));
            node.endRecording();
            assertEquals(new RectF(staticBounds), ReflectionHelpers.getField(count, "rect"));

            SurfaceView preview = new SurfaceView(activity.get());
            window.addView(preview, 0);
            preview.layout(18, 18, 342, 200);
            blur.setEnabled(true);
            GlassThumbnailBadgesPatch.Glass glass = ReflectionHelpers.getField(finder, "glass");
            GlassThumbnailBadgesPatch.WindowBlur compositor = ReflectionHelpers.getField(glass, "windowBlur");
            // The host test provides the platform drawable, not a compositor; the production draw path owns it.
            compositor.acquire(card, ignored -> new ColorDrawable(0xff000000));

            Map<ComponentHost, String> ids = ReflectionHelpers.getStaticField(FeedVideoCardsPatch.class,
                    "cardVideoIds");
            ids.put(card, "AbCd-_01234");
            VideoInformation.setPlayerResponseVideoId("AbCd-_01234", false);
            PlayerType.setFromString("INLINE_MINIMAL");
            try {
                drawDuration(finder, node);
                assertEquals("3:47", timer.copiedText);
                assertEquals(0f, timer.getAlpha(), 0f);
                assertEquals(1f, otherTimer.getAlpha(), 0f);

                card.invalidated = false;
                timer.setText("3:46");
                assertTrue(card.invalidated);
                drawDuration(finder, node);
                assertEquals("3:46", timer.copiedText);

                count.draw(node.beginRecording(348, 262));
                node.endRecording();
                RectF rendered = ReflectionHelpers.getField(count, "rect");
                assertTrue(rendered.left > timer.getRight() - card.getLeft());
                assertEquals(frame.left + frame.right - staticBounds.left, rendered.right, 0f);

                card.invalidated = false;
                window.removeView(timer);
                assertTrue(card.invalidated);
                assertEquals(1f, timer.getAlpha(), 0f);
                drawDuration(finder, node);
                assertNotNull(ReflectionHelpers.getField(finder, "timerMountObserver"));

                blur.setEnabled(false);
                assertNull(ReflectionHelpers.getField(finder, "timerMountObserver"));
                drawDuration(finder, node);
                assertNull(ReflectionHelpers.getField(finder, "timerMountObserver"));

                // Resuming blur should wake this stationary card even though no native timer is present yet.
                card.invalidated = false;
                blur.setEnabled(true);
                assertTrue(card.invalidated);
                drawDuration(finder, node);
                assertNotNull(ReflectionHelpers.getField(finder, "timerMountObserver"));

                var replacement = new RecordingTimer(activity.get());
                replacement.setText("3:44");
                window.addView(replacement, new FrameLayout.LayoutParams(40, 20));
                replacement.measure(View.MeasureSpec.makeMeasureSpec(40, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(20, View.MeasureSpec.EXACTLY));
                replacement.layout(26, 173, 66, 193);
                card.invalidated = false;
                card.getViewTreeObserver().dispatchOnGlobalLayout();
                assertTrue(card.invalidated);
                compositor.acquire(card, ignored -> new ColorDrawable(0xff000000));
                drawDuration(finder, node);
                assertEquals("3:44", replacement.copiedText);
                assertEquals(0f, replacement.getAlpha(), 0f);

                card.invalidated = false;
                replacement.setText("3:43");
                assertTrue(card.invalidated);
                drawDuration(finder, node);
                assertEquals("3:43", replacement.copiedText);

                replacement.setText("Unavailable");
                drawDuration(finder, node);
                assertEquals("3:43", replacement.copiedText);
                assertEquals(1f, replacement.getAlpha(), 0f);

                compositor.acquire(card, ignored -> new ColorDrawable(0xff000000));
                card.repaintOnInvalidation = () -> drawDuration(finder, node);
                replacement.setText("3:42");
                // No layout event and no explicit redraw: drive the host recording from the requested invalidation.
                assertEquals("3:42", replacement.copiedText);
                assertEquals(0f, replacement.getAlpha(), 0f);
                blur.setEnabled(false);
                drawDuration(finder, node);
                assertEquals(1f, replacement.getAlpha(), 0f);
                card.invalidated = false;
                replacement.setText("3:41");
                assertFalse(card.invalidated);
            } finally {
                finder.release(card);
                overlays.remove(card);
                ids.remove(card);
                PlayerType.setFromString("NONE");
                VideoInformation.setPlayerResponseVideoId("", false);
            }
        }
    }

    private static void drawDuration(GlassThumbnailBadgesPatch.DurationGlass duration, RenderNode node) {
        try {
            duration.draw(node.beginRecording(348, 262));
        } finally {
            node.endRecording();
        }
    }

    private static final class RecordingTimer extends TextView {
        String copiedText;

        RecordingTimer(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (GlassThumbnailBadgesPatch.isDrawingCopy()) copiedText = getText().toString();
            super.onDraw(canvas);
        }
    }

    private static final class TimerCard extends ComponentHost {
        boolean invalidated;
        Runnable repaintOnInvalidation;

        @Override
        public void invalidate() {
            super.invalidate();
            invalidated = true;
            Runnable repaint = repaintOnInvalidation;
            repaintOnInvalidation = null;
            if (repaint != null) repaint.run();
        }

        TimerCard(Context context) {
            super(context);
        }

        @Override
        public TextContent getTextContent() {
            return List::of;
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) { }
    }

    @Test
    public void joinedCountsKeepOnlyTheOuterRimsWithoutMovingTheirText() {
        RectF left = new RectF(16, 40, 80, 60);
        RectF right = new RectF(80, 40, 128, 60);
        RectF lens = new RectF();

        assertEquals(6, GlassThumbnailBadgesPatch.extendJoinedBadge(lens, left, 6, 0), 0);
        assertEquals(new RectF(16, 40, 86, 60), lens);
        assertEquals(6, GlassThumbnailBadgesPatch.extendJoinedBadge(lens, right, 0, 6), 0);
        assertEquals(new RectF(74, 40, 128, 60), lens);
        assertEquals(80, left.right, 0);
        assertEquals(80, right.left, 0);

        // The same card can lose its likes when rebound; its remaining badge needs both rounded edges.
        GlassThumbnailBadgesPatch.extendJoinedBadge(lens, left, 6, 6);
        assertEquals(left, lens);
    }

    @Test
    public void repeatedDrawsAndCardHandoffRestoreTheInitialTimerAlpha() {
        View firstCard = newView();
        View secondCard = newView();
        View timer = newView();
        timer.setAlpha(0.4f);
        var state = new GlassThumbnailBadgesPatch.InlineTimer();

        state.hide(firstCard, timer);
        state.hide(firstCard, timer);
        state.hide(secondCard, timer);
        state.release(firstCard);
        assertEquals(0f, timer.getAlpha(), 0f);

        state.release(secondCard);
        assertEquals(0.4f, timer.getAlpha(), 0f);
    }

    @Test
    public void changingNativeTimerRestoresTheOldViewAndBlurLossRestoresTheNewView() {
        View card = newView();
        View oldTimer = newView();
        View newTimer = newView();
        oldTimer.setAlpha(0.35f);
        newTimer.setAlpha(0.65f);
        var state = new GlassThumbnailBadgesPatch.InlineTimer();

        state.hide(card, oldTimer);
        state.hide(card, newTimer);
        assertEquals(0.35f, oldTimer.getAlpha(), 0f);
        assertEquals(0f, newTimer.getAlpha(), 0f);

        state.hide(card, null);
        assertEquals(0.65f, newTimer.getAlpha(), 0f);
    }

    @Test
    public void windowBlurBecomesInvisibleOnExitAndOnOwnerDetach() {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            FrameLayout window = new FrameLayout(activity.get());
            activity.get().setContentView(window);
            View firstOwner = new View(activity.get());
            View recycledOwner = new View(activity.get());
            window.addView(firstOwner);
            window.addView(recycledOwner);
            var state = new GlassThumbnailBadgesPatch.WindowBlur();
            try {
                var first = state.acquire(firstOwner, ignored -> new ColorDrawable());
                assertTrue(first.isVisible());
                state.release();
                assertFalse(first.isVisible());

                var second = state.acquire(recycledOwner, ignored -> new ColorDrawable());
                assertNotSame(first, second);
                window.removeView(recycledOwner);
                assertFalse(second.isVisible());
                assertNull(state.acquire(recycledOwner, ignored -> new ColorDrawable()));
            } finally {
                state.release();
            }
        }
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void queueFallbackRedrawsAfterSiblingMountAndPrefersTheReadyThumbnail() {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            FrameLayout viewport = new FrameLayout(activity.get());
            FrameLayout card = new FrameLayout(activity.get());
            var owner = new InvalidationView(activity.get());
            activity.get().setContentView(viewport);
            viewport.addView(card);
            card.addView(owner);
            viewport.layout(0, 0, 300, 200);
            card.layout(0, -28, 300, 217);
            owner.layout(12, 14, 288, 170);
            int margin = Math.round(10 * owner.getResources().getDisplayMetrics().density);
            int size = Math.round(34 * owner.getResources().getDisplayMetrics().density);
            Rect bounds = new Rect(margin, margin, margin + size, margin + size);
            var glass = new GlassThumbnailBadgesPatch.Glass(true);

            // The first hardware draw has no mounted source and falls back to the dark fill.
            assertFalse(drawButton(glass, owner, card, bounds));

            // Litho mounts siblings without invoking the queue rebind or moving the overlay.
            ImageView placeholder = new ImageView(activity.get());
            card.addView(placeholder);
            placeholder.layout(12, 14, 220, 155);
            ImageView thumbnail = new ImageView(activity.get());
            thumbnail.setImageDrawable(new ColorDrawable(0xff008866));
            card.addView(thumbnail);
            thumbnail.layout(12, 14, 288, 170);
            owner.invalidated = false;
            ReflectionHelpers.callInstanceMethod(owner.getViewTreeObserver(), "dispatchOnScrollChanged");
            assertTrue(owner.invalidated);
            assertTrue(drawButton(glass, owner, card, bounds));

            owner.invalidated = false;
            ReflectionHelpers.callInstanceMethod(owner.getViewTreeObserver(), "dispatchOnScrollChanged");
            assertFalse(owner.invalidated);
        }
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void inlineWithoutCompositorBlurRetiresTheWaitingThumbnailAndItsRedraws() {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var card = new FrameLayout(activity.get());
            var blur = new BlurToggle();
            var owner = new InvalidationView(blur.context(activity.get()));
            var placeholder = new ImageView(activity.get());
            activity.get().setContentView(card);
            card.addView(owner);
            card.addView(placeholder);
            card.layout(0, 0, 300, 200);
            owner.layout(0, 0, 288, 170);
            placeholder.layout(0, 0, 288, 170);
            var glass = new GlassThumbnailBadgesPatch.Glass(true);
            var bounds = new Rect(10, 10, 44, 44);
            assertFalse(drawButton(glass, owner, card, bounds));
            owner.invalidated = false;
            glass.onCardRechecked(owner);
            assertTrue(owner.invalidated);
            var node = new RenderNode("Unavailable compositor");
            owner.animationInvalidated = false;
            drawThumbnail(placeholder, node);
            assertTrue(owner.animationInvalidated);

            var preview = new SurfaceView(activity.get());
            card.addView(preview, 0);
            preview.layout(0, 0, 288, 170);
            try {
                assertFalse(glass.drawButton(node.beginRecording(288, 170), owner, card, bounds, false, 0, true));
            } finally {
                node.endRecording();
            }
            owner.invalidated = false;
            glass.onCardRechecked(owner);
            ReflectionHelpers.callInstanceMethod(owner.getViewTreeObserver(), "dispatchOnScrollChanged");
            assertFalse(owner.invalidated);

            owner.animationInvalidated = false;
            placeholder.setImageDrawable(new ColorDrawable(0xff008866));
            drawThumbnail(placeholder, node);
            assertFalse(owner.animationInvalidated);
        }
    }

    private static void drawThumbnail(ImageView thumbnail, RenderNode node) {
        try {
            thumbnail.draw(node.beginRecording(288, 170));
        } finally {
            node.endRecording();
        }
    }

    private static boolean drawButton(GlassThumbnailBadgesPatch.Glass glass, View owner, View card, Rect bounds) {
        var node = new RenderNode("Queue button test");
        var canvas = node.beginRecording(288, 170);
        try {
            return glass.drawButton(canvas, owner, card, bounds, false, 0, false);
        } finally {
            node.endRecording();
        }
    }

    @Test
    public void windowBlurAvailabilityRedrawsDeclinedOwnersWithoutAScrollOrNewCard() {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var owner = new InvalidationView(activity.get());
            activity.get().setContentView(owner);
            var window = new BlurToggle();
            var blur = new GlassThumbnailBadgesPatch.SystemBlur();
            assertFalse(blur.isEnabled(owner, window.manager));

            owner.invalidated = false;
            window.setEnabled(true);
            assertTrue(owner.invalidated);
            assertTrue(blur.isEnabled(owner, window.manager));
        }
    }

    /** Supplies the compositor event; the installed production listener performs the invalidation. */
    private static final class BlurToggle {
        private boolean enabled;
        private Consumer<Boolean> listener;
        private final WindowManager manager = (WindowManager) Proxy.newProxyInstance(
                WindowManager.class.getClassLoader(), new Class<?>[]{WindowManager.class}, (proxy, method, args) -> {
                    return switch (method.getName()) {
                        case "isCrossWindowBlurEnabled" -> enabled;
                        case "addCrossWindowBlurEnabledListener" -> {
                            @SuppressWarnings("unchecked")
                            Consumer<Boolean> callback = (Consumer<Boolean>) args[1];
                            listener = callback;
                            yield null;
                        }
                        default -> throw new AssertionError(method);
                    };
                });

        Context context(Context base) {
            // The Robolectric sandbox can retain the production registration for a previous fixture's manager.
            var systemBlur = ReflectionHelpers.<GlassThumbnailBadgesPatch.SystemBlur>getStaticField(
                    GlassThumbnailBadgesPatch.class, "systemBlur");
            ReflectionHelpers.setField(systemBlur, "registered", false);
            return new ContextWrapper(base) {
                @Override
                public Object getSystemService(String name) {
                    return Context.WINDOW_SERVICE.equals(name) ? manager : super.getSystemService(name);
                }
            };
        }

        void setEnabled(boolean enabled) {
            this.enabled = enabled;
            if (listener != null) listener.accept(enabled);
        }
    }
    private static final class InvalidationView extends View {
        boolean invalidated;
        boolean animationInvalidated;

        @Override
        public void postInvalidateOnAnimation() {
            animationInvalidated = true;
            super.postInvalidateOnAnimation();
        }

        InvalidationView(Context context) {
            super(context);
        }

        @Override
        public void invalidate() {
            super.invalidate();
            invalidated = true;
        }
    }

    private static View newView() {
        return new View(RuntimeEnvironment.getApplication());
    }
}
