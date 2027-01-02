package dev.jason.gboardpatches.extension.frostedglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.LayerDrawable;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public class GboardAmoledBlackRuntimeTest {

    private static final class FakeAnimatableDrawable extends Drawable implements Animatable {
        private boolean running = true;

        @Override
        public void draw(Canvas canvas) {
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public void start() {
            running = true;
        }

        @Override
        public void stop() {
            running = false;
        }

        @Override
        public boolean isRunning() {
            return running;
        }
    }

    private static final class FakeObfuscatedThemeWrapper extends DrawableWrapper {
        FakeObfuscatedThemeWrapper(Drawable inner) {
            super(inner);
        }
    }

    private static final class FakeRamblerGlowView extends View {
        FakeRamblerGlowView(Context context) {
            super(context);
        }
    }

    private static final class FakeCustomObfuscatedDrawable extends Drawable {
        @Override
        public void draw(Canvas canvas) {
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static void layoutView(View view, int left, int top, int right, int bottom) {
        view.measure(
                View.MeasureSpec.makeMeasureSpec(right - left, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(bottom - top, View.MeasureSpec.EXACTLY));
        view.layout(left, top, right, bottom);
    }

    @Test
    public void amoledBlackPreservesAnimatedAndVoiceGlowSurfacesWhilePaintingKeyboardAndSkippingNavBar() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout root = new FrameLayout(context);

        View navBarBg = new View(context);
        navBarBg.setId(android.R.id.navigationBarBackground);
        Drawable navOriginal = new ColorDrawable(Color.DKGRAY);
        navBarBg.setBackground(navOriginal);
        root.addView(navBarBg);

        View keyboardBase = new View(context);
        keyboardBase.setTag(".keyboard-base-area");
        Drawable wrappedThemeBg = new FakeObfuscatedThemeWrapper(new ColorDrawable(0xFF1F1F24));
        keyboardBase.setBackground(wrappedThemeBg);
        root.addView(keyboardBase);

        View dynamicThemeBackdrop = new View(context);
        dynamicThemeBackdrop.setTag(".keyboard-background.dynamic-theme");
        dynamicThemeBackdrop.setBackground(new ColorDrawable(0xFF202124));
        root.addView(dynamicThemeBackdrop);

        View untaggedBackdrop = new View(context);
        untaggedBackdrop.setBackground(new FakeObfuscatedThemeWrapper(new ColorDrawable(0xFF25262B)));
        root.addView(untaggedBackdrop);

        View animatableHeaderGlow = new View(context);
        Drawable animatableGlow = new FakeAnimatableDrawable();
        animatableHeaderGlow.setBackground(animatableGlow);
        root.addView(animatableHeaderGlow);

        View layeredHeaderGlow = new View(context);
        Drawable layeredGlow = new LayerDrawable(
                new Drawable[] {new ColorDrawable(Color.TRANSPARENT), new FakeAnimatableDrawable()});
        layeredHeaderGlow.setBackground(layeredGlow);
        root.addView(layeredHeaderGlow);

        View ramblerGlowView = new FakeRamblerGlowView(context);
        Drawable ramblerOriginal = new ColorDrawable(Color.MAGENTA);
        ramblerGlowView.setBackground(ramblerOriginal);
        root.addView(ramblerGlowView);

        View untaggedCustomEffectHeader = new View(context);
        Drawable customObfuscatedBg = new FakeCustomObfuscatedDrawable();
        untaggedCustomEffectHeader.setBackground(customObfuscatedBg);
        root.addView(untaggedCustomEffectHeader);

        layoutView(root, 0, 0, 1080, 2000);
        layoutView(navBarBg, 0, 1880, 1080, 2000);
        layoutView(keyboardBase, 0, 1200, 1080, 1880);
        layoutView(dynamicThemeBackdrop, 0, 1200, 1080, 1880);
        layoutView(untaggedBackdrop, 0, 1200, 1080, 1880);
        layoutView(animatableHeaderGlow, 0, 1200, 1080, 1280);
        layoutView(layeredHeaderGlow, 0, 1200, 1080, 1280);
        layoutView(ramblerGlowView, 0, 1200, 1080, 1280);
        layoutView(untaggedCustomEffectHeader, 0, 1200, 1080, 1316);

        GboardAmoledBlackRuntime.State state = new GboardAmoledBlackRuntime.State();
        GboardAmoledBlackRuntime.applyToHierarchy(root, state);

        // Android 15 crash guard: system navigationBarBackground must never be replaced.
        assertSame(navOriginal, navBarBg.getBackground());

        // Standard tagged, dynamic-theme, and untagged wrapped backdrops must still turn AMOLED black.
        assertTrue(keyboardBase.getBackground() instanceof ColorDrawable);
        assertEquals(GboardAmoledBlackRuntime.AMOLED_BACKGROUND_COLOR,
                ((ColorDrawable) keyboardBase.getBackground()).getColor());
        assertTrue(dynamicThemeBackdrop.getBackground() instanceof ColorDrawable);
        assertEquals(GboardAmoledBlackRuntime.AMOLED_BACKGROUND_COLOR,
                ((ColorDrawable) dynamicThemeBackdrop.getBackground()).getColor());
        assertTrue(untaggedBackdrop.getBackground() instanceof ColorDrawable);
        assertEquals(GboardAmoledBlackRuntime.AMOLED_BACKGROUND_COLOR,
                ((ColorDrawable) untaggedBackdrop.getBackground()).getColor());

        // Rambler / voice / animated glow surfaces (including obfuscated non-framework custom
        // Drawables like flw on untagged ScaledKeyboardViewInner) must remain untouched.
        assertSame(animatableGlow, animatableHeaderGlow.getBackground());
        assertSame(layeredGlow, layeredHeaderGlow.getBackground());
        assertSame(ramblerOriginal, ramblerGlowView.getBackground());
        assertSame(customObfuscatedBg, untaggedCustomEffectHeader.getBackground());
        assertFalse(state.originalSurfaceBackgrounds.containsKey(animatableHeaderGlow));
        assertFalse(state.originalSurfaceBackgrounds.containsKey(layeredHeaderGlow));
        assertFalse(state.originalSurfaceBackgrounds.containsKey(ramblerGlowView));
        assertFalse(state.originalSurfaceBackgrounds.containsKey(untaggedCustomEffectHeader));
    }

    private static final class FakeRecyclerView extends FrameLayout {
        FakeRecyclerView(Context context) {
            super(context);
        }
    }

    @Test
    public void recyclerViewCardsAreNeverRepaintedAsBackdrops() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout root = new FrameLayout(context);

        FakeRecyclerView recyclerView = new FakeRecyclerView(context);
        root.addView(recyclerView);

        FrameLayout tallCard = new FrameLayout(context);
        Drawable tallCardBg = new ColorDrawable(0xFF1D1A22);
        tallCard.setBackground(tallCardBg);
        recyclerView.addView(tallCard);

        FrameLayout shortCard = new FrameLayout(context);
        Drawable shortCardBg = new ColorDrawable(0xFF1D1A22);
        shortCard.setBackground(shortCardBg);
        recyclerView.addView(shortCard);

        layoutView(root, 0, 0, 1080, 2000);
        layoutView(recyclerView, 0, 1000, 1080, 2000);
        layoutView(tallCard, 0, 0, 520, 420);
        layoutView(shortCard, 540, 0, 1060, 220);

        GboardAmoledBlackRuntime.State state = new GboardAmoledBlackRuntime.State();
        GboardAmoledBlackRuntime.applyToHierarchy(root, state);

        // Tall and short clipboard cards inside RecyclerView must keep their original background
        // so ViewHolder recycling never causes random cards to turn pure #000000.
        assertSame(tallCardBg, tallCard.getBackground());
        assertSame(shortCardBg, shortCard.getBackground());
        assertFalse(state.originalSurfaceBackgrounds.containsKey(tallCard));
        assertFalse(state.originalSurfaceBackgrounds.containsKey(shortCard));
    }
}
