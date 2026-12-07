/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.shorts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.Arrays;

import static org.robolectric.Shadows.shadowOf;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.ShortsPlayerState;

/**
 * The glow of the Shorts ambient mode in the bars of the window: where it is drawn, where it is not, and when it goes.
 * The window here is the decor view of an activity, as in the app, with a black background like the bars of Shorts.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ShortsAmbientEdgesTest {
    private static final int WIDTH = 100;
    private static final int HEIGHT = 200;
    /** The status bar ends here, and the page and the navigation bars below it start here. */
    private static final int TOP_END = 20;
    private static final int BOTTOM_START = 170;
    /** The area of the system navigation buttons starts here, inside the rows of a glass bar from BOTTOM_START. */
    private static final int NAV_START = 185;
    private static final int GLOW = 0xFF804020;
    private static final int OTHER_GLOW = 0xFF204080;
    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;

    private ActivityController<Activity> controller;
    private ViewGroup window;

    @Before
    public void setUp() {
        var app = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = app.getPackageName();
        packageInfo.versionName = "20.05.46";
        packageInfo.applicationInfo = app.getApplicationInfo();
        shadowOf(app.getPackageManager()).installPackage(packageInfo);
        Utils.setContext(app);

        ShortsPlayerState.set(ShortsPlayerState.OPEN);
        ShortsAmbientEdges.setBarLookup(root -> null);
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        window = (ViewGroup) controller.get().getWindow().getDecorView();
        // The action bar and the bar backgrounds of the default theme would be gray rows in the bars of Shorts.
        window.removeAllViews();
        controller.get().getWindow().setStatusBarColor(Color.TRANSPARENT);
        controller.get().getWindow().setNavigationBarColor(Color.TRANSPARENT);
        window.setBackground(new ColorDrawable(Color.BLACK));
        layOutWindow();
    }

    @After
    public void tearDown() {
        controller.close();
        ShortsAmbientEdges.setBarLookup(null);
        ShortsPlayerState.set(ShortsPlayerState.CLOSED);
        Settings.SHORTS_AMBIENT_MODE.resetToDefault();
    }

    @Test
    public void theGlowFillsTheStatusBarAndTheRowsBelowThePageButNotThePictureNorThePage() {
        View icon = addView(20, 3, 4, 4);
        icon.setBackgroundColor(Color.WHITE);
        layOutWindow();
        ShortsAmbientEdges.claim(window, showingGlow(GLOW));

        Bitmap drawn = draw();

        assertColor(GLOW, drawn.getPixel(50, 5));
        assertColor(GLOW, drawn.getPixel(5, 15));
        assertColor(GLOW, drawn.getPixel(50, 190));
        assertColor(GLOW, drawn.getPixel(5, 185));
        // The icons that the app draws in the bars stay.
        assertEquals(WHITE, drawn.getPixel(21, 4));
        // The picture is never covered, not even where it reaches into a bar.
        assertEquals(BLACK, drawn.getPixel(50, 15));
        assertEquals(BLACK, drawn.getPixel(50, 100));
        // The rows of the page are drawn by the page, not here.
        assertEquals(BLACK, drawn.getPixel(5, 100));
    }

    @Test
    public void nothingIsDrawnWhileShortsIsClosedAndTheGlowIsFadedOutOrNotReady() {
        ShortsAmbientEdges.Glow glow = showingGlow(GLOW);
        ShortsAmbientEdges.claim(window, glow);
        assertColor(GLOW, draw().getPixel(50, 5));

        ShortsPlayerState.set(ShortsPlayerState.CLOSED);
        assertEquals(BLACK, draw().getPixel(50, 5));

        ShortsPlayerState.set(ShortsPlayerState.OPEN);
        glow.fade = 0f;
        assertEquals(BLACK, draw().getPixel(50, 5));

        ShortsAmbientEdges.release(window, glow);
        ShortsAmbientEdges.Glow noPicture = new ShortsAmbientEdges.Glow();
        noPicture.setLayout(WIDTH, HEIGHT, 0, TOP_END, 10, 10, 90, 170, TOP_END, BOTTOM_START, HEIGHT);
        noPicture.fade = 1f;
        ShortsAmbientEdges.claim(window, noPicture);
        assertEquals(BLACK, draw().getPixel(50, 5));
    }

    @Test
    public void aFadeInBlendsTheGlowIntoTheBlackOfTheBar() {
        ShortsAmbientEdges.Glow glow = showingGlow(GLOW);
        glow.fade = 0.5f;
        ShortsAmbientEdges.claim(window, glow);

        int pixel = draw().getPixel(50, 5);

        assertTrue(Color.red(pixel) > 0 && Color.red(pixel) < Color.red(GLOW));
        assertTrue(Color.green(pixel) > 0 && Color.green(pixel) < Color.green(GLOW));
    }

    @Test
    public void leavingTakesTheGlowOutAtOnceAndAnOlderPageCannotTakeANewerOneOut() {
        ShortsAmbientEdges.Glow older = showingGlow(GLOW);
        ShortsAmbientEdges.Glow newer = showingGlow(OTHER_GLOW);
        ShortsAmbientEdges.claim(window, older);
        ShortsAmbientEdges.claim(window, newer);

        // The page that took over last is the one that shows.
        assertColor(OTHER_GLOW, draw().getPixel(50, 5));

        // The page that is swiped away goes after the new one took over: the new one stays.
        ShortsAmbientEdges.release(window, older);
        assertColor(OTHER_GLOW, draw().getPixel(50, 5));

        ShortsAmbientEdges.release(window, newer);
        assertEquals(BLACK, draw().getPixel(50, 5));
        assertEquals(BLACK, draw().getPixel(50, 190));

        // The page that took over goes first: the page below it shows again.
        ShortsAmbientEdges.claim(window, older);
        ShortsAmbientEdges.claim(window, newer);
        ShortsAmbientEdges.release(window, newer);
        assertColor(GLOW, draw().getPixel(50, 5));
    }

    @Test
    public void anOpaqueBarOverlayAddedLaterIsKeptBelowTheGlow() {
        ShortsAmbientEdges.claim(window, showingGlow(GLOW));
        ColorDrawable opaqueBar = new ColorDrawable(0xFF101010);
        opaqueBar.setBounds(0, BOTTOM_START, WIDTH, HEIGHT);
        window.getOverlay().add(opaqueBar);

        // Drawn last, it covers the glow.
        assertEquals(0xFF101010, draw().getPixel(50, 190));

        ShortsAmbientEdges.keepAboveSystemOverlays(window);
        // Only the lighter of the two shows, so the dark bar takes the glow and keeps its own place.
        assertColor(GLOW, draw().getPixel(50, 190));
        assertColor(GLOW, draw().getPixel(50, 5));
    }

    @Test
    public void aBarLighterThanTheGlowIsLeftAsItIs() {
        ShortsAmbientEdges.claim(window, showingGlow(GLOW));
        ColorDrawable lightBar = new ColorDrawable(0xFFE0E0E0);
        lightBar.setBounds(0, BOTTOM_START, WIDTH, HEIGHT);
        window.getOverlay().add(lightBar);
        ShortsAmbientEdges.keepAboveSystemOverlays(window);

        assertEquals(0xFFE0E0E0, draw().getPixel(50, 190));
    }

    @Test
    public void theGlassBarKeepsItsRowsAndGetsTheGlowItselfBetweenItsBlackAndItsCapsule() {
        ShortsAmbientEdges.Glow glow = new ShortsAmbientEdges.Glow();
        fill(glow, GLOW);
        // The picture reaches into the rows of the bar.
        glow.setLayout(WIDTH, HEIGHT, 0, TOP_END, 10, 10, 90, 180, TOP_END, BOTTOM_START, HEIGHT);
        glow.fade = 1f;
        View bar = addView(0, BOTTOM_START, WIDTH, HEIGHT - BOTTOM_START);
        bar.setBackground(new GlassStub(bar, true));
        layOutWindow();
        ShortsAmbientEdges.setBarLookup(root -> bar);
        ShortsAmbientEdges.claim(window, glow);

        Bitmap drawn = draw();

        // Around the capsule, the glow is in place of the black.
        assertColor(GLOW, drawn.getPixel(5, 185));
        // The capsule is over it.
        assertEquals(WHITE, drawn.getPixel(50, 185));
        // The picture is not covered by the glow of the bar either.
        assertEquals(BLACK, drawn.getPixel(20, 175));
        // The status bar still gets its glow.
        assertColor(GLOW, drawn.getPixel(50, 5));
    }

    @Test
    public void theRowsOfAGlassBarAreNotPaintedOverByTheOverlay() {
        ShortsAmbientEdges.Glow glow = showingGlow(GLOW);
        View bar = addView(0, BOTTOM_START, WIDTH, HEIGHT - BOTTOM_START);
        // A bar that is black and whose host does not draw the glow, so any glow in it comes from the overlay.
        bar.setBackground(new GlassStub(bar, false));
        layOutWindow();
        ShortsAmbientEdges.claim(window, glow);

        ShortsAmbientEdges.setBarLookup(root -> bar);
        assertEquals(BLACK, draw().getPixel(5, 185));
        assertColor(GLOW, draw().getPixel(50, 5));

        // Without a glass bar in the window, the overlay paints these rows, as the stock bar is not drawn by us.
        ShortsAmbientEdges.setBarLookup(root -> null);
        bar.setBackground(new ColorDrawable(Color.BLACK));
        assertColor(GLOW, draw().getPixel(5, 185));
    }

    /**
     * The glass bar is laid out over the area of the system navigation buttons: the window is 2400 rows high, the
     * navigation bars inset is 63 and the bar is 2211..2400 (here 200 rows, an inset of 15 and a bar of 170..200).
     * The system draws black over the rows of its area after the bar is drawn, and the capsule reaches into them.
     */
    @Test
    public void theSystemNavigationAreaUnderAGlassBarGetsTheGlowFromTheOverlayAndTheBarKeepsTheRowsAbove() {
        ShortsAmbientEdges.Glow glow = glowOver(NAV_START);
        View bar = addView(0, BOTTOM_START, WIDTH, HEIGHT - BOTTOM_START);
        bar.setBackground(new GlassStub(bar, true));
        View systemBlack = addView(0, NAV_START, WIDTH, HEIGHT - NAV_START);
        systemBlack.setBackgroundColor(Color.BLACK);
        layOutWindow();
        ShortsAmbientEdges.setBarLookup(root -> bar);
        ShortsAmbientEdges.claim(window, glow);

        Bitmap drawn = draw();

        // Above the area, around the capsule, the bar has the glow.
        assertColor(GLOW, drawn.getPixel(5, BOTTOM_START + 5));
        assertColor(GLOW, drawn.getPixel(5, NAV_START - 1));
        // The capsule is over the glow of the bar above the area.
        assertEquals(WHITE, drawn.getPixel(50, BOTTOM_START + 8));
        // In the area, where the system draws black over the bar, the glow is over that.
        assertColor(GLOW, drawn.getPixel(5, NAV_START));
        assertColor(GLOW, drawn.getPixel(5, HEIGHT - 1));
        assertColor(GLOW, drawn.getPixel(50, NAV_START + 2));
        // The picture is never covered.
        assertEquals(BLACK, drawn.getPixel(20, 100));
    }

    @Test
    public void theRowsOfTheSystemNavigationAreaAreDrawnOnceAndMatchTheRowsOfTheBarAbove() {
        ShortsAmbientEdges.Glow glow = glowOver(NAV_START);
        glow.fade = 0.5f;
        View bar = addView(0, BOTTOM_START, WIDTH, HEIGHT - BOTTOM_START);
        // Nothing covers the bar: the glow in the area is from the bar or from the overlay, not from both.
        bar.setBackground(new GlassStub(bar, true));
        layOutWindow();
        ShortsAmbientEdges.setBarLookup(root -> bar);
        ShortsAmbientEdges.claim(window, glow);

        Bitmap drawn = draw();

        int above = drawn.getPixel(5, NAV_START - 1);
        int inside = drawn.getPixel(5, NAV_START + 2);
        int last = drawn.getPixel(5, HEIGHT - 1);
        assertTrue(Color.red(above) > 0 && Color.red(above) < Color.red(GLOW));
        assertEquals(Color.red(above), Color.red(inside), 2);
        assertEquals(Color.green(above), Color.green(inside), 2);
        assertEquals(Color.red(above), Color.red(last), 2);
        assertEquals(Color.blue(above), Color.blue(last), 2);
    }

    @Test
    public void aBarThatIsOnlyInTheSystemNavigationAreaIsLeftToTheOverlay() {
        ShortsAmbientEdges.Glow glow = glowOver(NAV_START);
        glow.fade = 0.5f;
        View bar = addView(0, NAV_START + 2, WIDTH, HEIGHT - NAV_START - 2);
        bar.setBackground(new GlassStub(bar, true));
        layOutWindow();
        ShortsAmbientEdges.setBarLookup(root -> bar);
        ShortsAmbientEdges.claim(window, glow);

        Bitmap drawn = draw();

        // The bar draws no glow of its own here: the area is the window's. The glow is the overlay's, once.
        int inside = drawn.getPixel(5, NAV_START + 3);
        int last = drawn.getPixel(5, HEIGHT - 1);
        int pageBarRow = drawn.getPixel(5, BOTTOM_START + 2);
        assertTrue(Color.red(inside) > 0 && Color.red(inside) < Color.red(GLOW));
        assertEquals(Color.red(inside), Color.red(last), 2);
        // No glass bar is in the rows above the area, so the overlay draws them like the area.
        assertEquals(Color.red(inside), Color.red(pageBarRow), 2);
        assertEquals(Color.green(inside), Color.green(pageBarRow), 2);
    }

    @Test
    public void withoutASystemNavigationAreaTheGlassBarKeepsAllItsRows() {
        ShortsAmbientEdges.Glow glow = glowOver(HEIGHT);
        glow.fade = 0.5f;
        View bar = addView(0, BOTTOM_START, WIDTH, HEIGHT - BOTTOM_START);
        bar.setBackground(new GlassStub(bar, true));
        layOutWindow();
        ShortsAmbientEdges.setBarLookup(root -> bar);
        ShortsAmbientEdges.claim(window, glow);

        Bitmap drawn = draw();

        // All of its rows have the glow from the bar once, down to the last one.
        int top = drawn.getPixel(5, BOTTOM_START + 2);
        int last = drawn.getPixel(5, HEIGHT - 1);
        assertTrue(Color.red(top) > 0 && Color.red(top) < Color.red(GLOW));
        assertEquals(Color.red(top), Color.red(last), 2);
        assertEquals(Color.green(top), Color.green(last), 2);

        // A bar whose host does not draw the glow stays black in all of its rows: the overlay leaves them alone.
        bar.setBackground(new GlassStub(bar, false));
        assertEquals(BLACK, draw().getPixel(5, HEIGHT - 1));
        assertEquals(BLACK, draw().getPixel(5, BOTTOM_START + 2));
    }

    @Test
    public void aGlassBarThatIsNotShownLeavesTheSystemNavigationAreaAndItsRowsToTheOverlay() {
        ShortsAmbientEdges.Glow glow = glowOver(NAV_START);
        View bar = addView(0, BOTTOM_START, WIDTH, HEIGHT - BOTTOM_START);
        bar.setBackground(new ColorDrawable(Color.BLACK));
        layOutWindow();
        // The glass is not the background of a shown bar: no bar is found.
        ShortsAmbientEdges.setBarLookup(root -> null);
        ShortsAmbientEdges.claim(window, glow);

        Bitmap drawn = draw();

        assertColor(GLOW, drawn.getPixel(5, BOTTOM_START + 2));
        assertColor(GLOW, drawn.getPixel(5, NAV_START + 2));
        assertColor(GLOW, drawn.getPixel(5, HEIGHT - 1));
    }

    @Test
    public void aGlassBarGetsNoGlowWithoutAClaimedPage() {
        View bar = addView(0, BOTTOM_START, WIDTH, HEIGHT - BOTTOM_START);
        bar.setBackground(new GlassStub(bar, true));
        layOutWindow();
        ShortsAmbientEdges.setBarLookup(root -> bar);

        assertEquals(BLACK, draw().getPixel(5, 185));
    }

    @Test
    public void aPageThatIsHiddenTakesItsGlowOutAndComesBackWithoutIt() {
        Settings.SHORTS_AMBIENT_MODE.save(true);
        Activity activity = controller.get();
        FrameLayout page = new FrameLayout(activity);
        View player = new View(activity);
        page.addView(player);
        ShortsAmbientView view = new ShortsAmbientView(activity, player);
        page.addView(view, 0, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        window.addView(page, new FrameLayout.LayoutParams(WIDTH, HEIGHT));
        layOutWindow();
        fill(view.glow, GLOW);
        view.glow.setLayout(WIDTH, HEIGHT, 0, TOP_END, 10, 10, 90, 170, TOP_END, BOTTOM_START, HEIGHT);
        view.glow.fade = 1f;
        view.glow.fadeTarget = 1f;

        assertTrue(view.isAttachedToWindow());
        assertColor(GLOW, draw().getPixel(50, 5));

        // Leaving the tab hides the page: the colors are gone at once, not faded out after a swipe back.
        page.setVisibility(View.GONE);
        assertEquals(BLACK, draw().getPixel(50, 5));
        assertFalse(view.glow.isShowing());

        page.setVisibility(View.VISIBLE);
        assertFalse(view.glow.isShowing());
        assertNotEquals(GLOW, draw().getPixel(50, 5));
    }

    private ShortsAmbientEdges.Glow showingGlow(int color) {
        return glowOver(color, HEIGHT);
    }

    /** A glow that shows in a window in which the area of the system navigation buttons starts at the given row. */
    private ShortsAmbientEdges.Glow glowOver(int systemNavStart) {
        return glowOver(GLOW, systemNavStart);
    }

    private ShortsAmbientEdges.Glow glowOver(int color, int systemNavStart) {
        ShortsAmbientEdges.Glow glow = new ShortsAmbientEdges.Glow();
        fill(glow, color);
        // The picture of the video is in the middle and reaches 10 rows into the status bar.
        glow.setLayout(WIDTH, HEIGHT, 0, TOP_END, 10, 10, 90, 170, TOP_END, BOTTOM_START, systemNavStart);
        glow.fade = 1f;
        glow.fadeTarget = 1f;
        return glow;
    }

    private static void fill(ShortsAmbientEdges.Glow glow, int color) {
        int[] pixels = glow.beginPicture(2, 2);
        Arrays.fill(pixels, color);
        glow.finishPicture();
    }

    /** Adds a view of the given place to the window, which is a frame. */
    private View addView(int left, int top, int width, int height) {
        View view = new View(controller.get());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height,
                Gravity.TOP | Gravity.START);
        params.leftMargin = left;
        params.topMargin = top;
        window.addView(view, params);
        return view;
    }

    private void layOutWindow() {
        window.measure(View.MeasureSpec.makeMeasureSpec(WIDTH, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(HEIGHT, View.MeasureSpec.EXACTLY));
        window.layout(0, 0, WIDTH, HEIGHT);
    }

    private Bitmap draw() {
        Bitmap bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        window.draw(new Canvas(bitmap));
        return bitmap;
    }

    /** The blend rounds each channel by up to one step, so a color is the same when it is that close. */
    private static void assertColor(int expected, int actual) {
        assertEquals(0xFF, Color.alpha(actual));
        assertEquals(Color.red(expected), Color.red(actual), 2);
        assertEquals(Color.green(expected), Color.green(actual), 2);
        assertEquals(Color.blue(expected), Color.blue(actual), 2);
    }

    /**
     * The glass of a navigation bar as the host sees it: black over all of the bar, the glow if the host draws it,
     * and a white capsule over both.
     */
    private static final class GlassStub extends Drawable {
        private final View bar;
        private final boolean drawsGlow;
        private final Paint capsule = new Paint();

        GlassStub(View bar, boolean drawsGlow) {
            this.bar = bar;
            this.drawsGlow = drawsGlow;
            capsule.setColor(Color.WHITE);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            canvas.drawColor(Color.BLACK);
            if (drawsGlow) ShortsAmbientEdges.drawBar(bar, canvas, getBounds());
            canvas.drawRect(30, 5, 70, 25, capsule);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
