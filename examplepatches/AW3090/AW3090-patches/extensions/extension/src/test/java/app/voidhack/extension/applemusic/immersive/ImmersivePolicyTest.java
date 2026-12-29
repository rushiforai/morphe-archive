package app.voidhack.extension.applemusic.immersive;

import org.junit.Test;
import static org.junit.Assert.*;
import static app.voidhack.extension.applemusic.immersive.ImmersivePolicy.Artwork.*;
import static app.voidhack.extension.applemusic.immersive.ImmersivePolicy.Media.*;

public final class ImmersivePolicyTest {
    @Test public void nativeMediaKeepsItsSurfaceInBothLayouts() {
        for (boolean split : new boolean[]{false, true}) {
            assertEquals(NATIVE, ImmersivePolicy.artwork(true, true, TALL_MOTION, split));
            assertEquals(NATIVE, ImmersivePolicy.artwork(true, true, MUSIC_VIDEO, split));
            assertEquals(NATIVE, ImmersivePolicy.artwork(true, true, SQUARE_MOTION, split));
        }
    }

    @Test public void staticReplacementUsesTheLayoutAndWaitsForPixels() {
        assertEquals(SPLIT_COVER, ImmersivePolicy.artwork(true, true, STATIC, true));
        assertEquals(COVER, ImmersivePolicy.artwork(true, true, STATIC, false));
        for (boolean split : new boolean[]{false, true}) {
            assertEquals(NATIVE, ImmersivePolicy.artwork(true, false, STATIC, split));
            assertEquals(NATIVE, ImmersivePolicy.artwork(false, true, STATIC, split));
        }
    }

    @Test public void phoneLandscapeDisablesTheTimerRegardlessOfSplitLayout() {
        assertFalse(timerEnabled(true, 411));
        assertFalse(timerEnabled(true, 599));
        assertTrue(timerEnabled(false, 411));
        assertTrue(timerEnabled(true, 600));
        assertTrue(timerEnabled(true, 800));
        assertTrue(timerEnabled(false, 800));
    }

    private static boolean timerEnabled(boolean landscape, int smallestWidthDp) {
        return ImmersivePolicy.autoHide(true, true, false, false,
                ImmersivePolicy.phoneLandscape(landscape, smallestWidthDp), 4000);
    }

    @Test public void splitUsesRootDividerThenGapBetweenColumnsThenCenter() {
        assertEquals(.48f, ImmersivePolicy.splitFraction(1000, 480, 500, 560, false), .0001f);
        assertEquals(.53f, ImmersivePolicy.splitFraction(1000, 980, 500, 560, false), .0001f);
        assertEquals(.47f, ImmersivePolicy.splitFraction(1000, 20, 500, 440, true), .0001f);
        assertEquals(.5f, ImmersivePolicy.splitFraction(1000, 980, 770, 230, false), 0f);
        assertEquals(.5f, ImmersivePolicy.splitFraction(0, 0, Float.NaN, Float.NaN, true), 0f);
    }

    @Test public void heroAndFeatherCoverTheArtworkColumnAtPhoneAndTabletAspectRatios() {
        checkHero(2000, 900, .56f);
        checkHero(2150, 900, .56f);
        checkHero(1600, 1000, .62f);
        checkHero(1200, 900, .62f);
    }

    private static void checkHero(int width, int height, float expectedFraction) {
        ImmersivePolicy.SplitGeometry hero = new ImmersivePolicy.SplitGeometry(width, height, .5f, false);
        assertEquals(0f, hero.left, 0f);
        assertEquals(expectedFraction * width, hero.right, .01f);
        assertEquals(.36f * width, hero.featherStart, .01f);
        assertTrue(hero.featherStart < hero.boundary && hero.boundary < hero.featherEnd);
        assertEquals(hero.right, hero.featherEnd, 0f);
        assertTrue(hero.scrimStart < hero.boundary && hero.boundary < hero.contentEdge);
    }

    @Test public void rtlMirrorsTheMeasuredOffCenterBoundaryMaskAndScrim() {
        int width = 1600;
        ImmersivePolicy.SplitGeometry ltr = new ImmersivePolicy.SplitGeometry(width, 900, .46f, false);
        ImmersivePolicy.SplitGeometry rtl = new ImmersivePolicy.SplitGeometry(width, 900, .54f, true);
        assertEquals(width - ltr.right, rtl.left, .01f);
        assertEquals(width - ltr.left, rtl.right, .01f);
        assertEquals(width - ltr.featherStart, rtl.featherStart, .01f);
        assertEquals(width - ltr.featherEnd, rtl.featherEnd, .01f);
        assertEquals(width - ltr.boundary, rtl.boundary, .01f);
        assertEquals(width - ltr.scrimStart, rtl.scrimStart, .01f);
        assertEquals(width - ltr.contentEdge, rtl.contentEdge, 0f);
    }

    @Test public void coveredSurfaceIsStaticEvenBeforeNativeAlphaInitialization() {
        assertEquals(STATIC, ImmersivePolicy.media(false, 1f, 1f, false));
        assertEquals(STATIC, ImmersivePolicy.media(false, 0f, 1f, false));
        assertEquals(MUSIC_VIDEO, ImmersivePolicy.media(false, 1f, 0f, false));
        assertEquals(MUSIC_VIDEO, ImmersivePolicy.media(false, .3f, .7f, false));
        assertEquals(SQUARE_MOTION, ImmersivePolicy.media(false, 1f, 0f, true));
        assertEquals(TALL_MOTION, ImmersivePolicy.media(true, 1f, 0f, true));
    }

    @Test public void closedReactionContainerPassesButControlsAndInteractiveChildrenOwnTouches() {
        assertFalse(ImmersivePolicy.interactive(false, false, false, false));
        assertTrue(ImmersivePolicy.interactive(false, true, false, false));
        assertTrue(ImmersivePolicy.interactive(false, false, true, false));
        assertTrue(ImmersivePolicy.interactive(false, false, false, true));
        assertTrue(ImmersivePolicy.interactive(true, false, false, false));
    }

    @Test public void popupFocusLossAndGainRecheckWindowAndTimerEligibility() {
        for (boolean focus : new boolean[]{true, false, true}) {
            boolean expanded = ImmersivePolicy.expanded(ImmersivePolicy.active(true, true, true, focus), 3, 1f, true);
            assertEquals(focus, expanded);
            assertEquals(focus, ImmersivePolicy.autoHide(expanded, true, false, false, false, 4000));
        }
        assertFalse(ImmersivePolicy.active(true, false, true, true));
    }

    @Test public void onlyInvisibleImmersiveOwnedChromeRelinquishesItsDeadZone() {
        assertTrue(ImmersivePolicy.invisibleChrome(true, .05f));
        assertFalse(ImmersivePolicy.invisibleChrome(true, .06f));
        assertFalse(ImmersivePolicy.invisibleChrome(false, 0f));
    }

    @Test public void artworkIsReleasedAtRestAndPreparedAtTheStartOfExpansion() {
        assertFalse(ImmersivePolicy.prepareOnState(4, .5f));
        assertFalse(ImmersivePolicy.prepareOnState(5, 1f));
        assertFalse(ImmersivePolicy.prepareOnSlide(.01f));
        assertTrue(ImmersivePolicy.prepareOnSlide(.011f));
        assertTrue(ImmersivePolicy.prepareOnState(1, 0f));
        assertTrue(ImmersivePolicy.prepareOnState(3, 1f));
    }

    @Test public void retainedTitleOnWhiteMeetsContrastEvenWithFadedText() {
        int shade = ImmersivePolicy.titleScrimAlpha(true, true, 1f);
        double tint = ImmersivePolicy.ambientChannel(255) / 255.0;
        double background = 1 - (1 - tint) * shade / 255.0;
        double titleAlpha = ImmersivePolicy.retainedAlpha(1f, false, 1f);
        double subtitleAlpha = ImmersivePolicy.retainedAlpha(.45f, true, 1f);
        double titleText = titleAlpha + (1 - titleAlpha) * background;
        double subtitleText = subtitleAlpha + (1 - subtitleAlpha) * background;
        double titleContrast = (linear(titleText) + .05) / (linear(background) + .05);
        double subtitleContrast = (linear(subtitleText) + .05) / (linear(background) + .05);
        assertTrue(titleContrast >= 4.5);
        assertTrue(subtitleContrast >= 4.5);
        assertEquals(1f, ImmersivePolicy.retainedAlpha(1f, false, 0f), 0f);
        assertEquals(.45f, ImmersivePolicy.retainedAlpha(.45f, true, 0f), 0f);
        assertEquals(0, ImmersivePolicy.titleScrimAlpha(true, true, .25f));
        assertEquals(0, ImmersivePolicy.titleScrimAlpha(true, true, .35f));
        assertTrue(ImmersivePolicy.titleScrimAlpha(true, true, .5f) < shade);
        assertEquals(0, ImmersivePolicy.titleScrimAlpha(false, true, 1f));
        assertEquals(0, ImmersivePolicy.titleScrimAlpha(true, false, 1f));
    }

    @Test public void isolatedHighlightsDoNotDarkenAnEntireRegion() {
        byte[] samples = new byte[16];
        samples[1] = (byte) 255;
        assertEquals(1f / 4f, ImmersivePolicy.regionMean(samples, 4, 0, 0, .5f, .5f), .0001f);
        assertEquals(0f, ImmersivePolicy.regionMean(samples, 4, .5f, 0, 1, .5f), 0);
        assertEquals(1f / 16f, ImmersivePolicy.regionMean(samples, 4, -1, -1, 2, 2), .0001f);
    }

    @Test public void normalCoversKeepLightDepthAndQuietFadesBothGradients() {
        for (boolean split : new boolean[]{false, true}) {
            int dark = ImmersivePolicy.depthAlpha(.25f, split);
            int medium = ImmersivePolicy.depthAlpha(.5f, split);
            int bright = ImmersivePolicy.depthAlpha(1f, split);
            assertTrue(dark < medium && medium <= 68 && bright > medium);
        }
        assertEquals(255, ImmersivePolicy.depthOpacity(0f));
        assertEquals(.30f, ImmersivePolicy.depthOpacity(1f) / 255f, .002f);
        assertEquals(255, ImmersivePolicy.splitContentOpacity(1f, 1f));
        assertEquals(ImmersivePolicy.depthOpacity(1f), ImmersivePolicy.splitContentOpacity(1f, 0f));
    }

    private static double linear(double sRgb) {
        return sRgb <= .04045 ? sRgb / 12.92 : Math.pow((sRgb + .055) / 1.055, 2.4);
    }

    @Test public void enteringAndLeavingFullscreenHaveSeparateThresholds() {
        assertFalse(ImmersivePolicy.expanded(true, 3, .979f, false));
        assertTrue(ImmersivePolicy.expanded(true, 3, .98f, false));
        assertTrue(ImmersivePolicy.expanded(true, 3, .96f, true));
        assertFalse(ImmersivePolicy.expanded(true, 3, .959f, true));
    }

    @Test public void losingSongOrStartingDragImmediatelyRelinquishesWindow() {
        assertFalse(ImmersivePolicy.expanded(false, 3, 1, true));
        for (int state : new int[]{1, 2, 4, 5, 6})
            assertFalse(ImmersivePolicy.expanded(true, state, 1, true));
    }

    @Test public void backdropFadeLeavesMiniPlayerClearAndReversesContinuously() {
        assertEquals(0f, ImmersivePolicy.backdropAlpha(-1f), 0f);
        assertEquals(0f, ImmersivePolicy.backdropAlpha(.35f), 0f);
        assertEquals(.5f, ImmersivePolicy.backdropAlpha(.665f), .001f);
        assertEquals(1f, ImmersivePolicy.backdropAlpha(.98f), 0f);
        assertEquals(1f, ImmersivePolicy.backdropAlpha(1.2f), 0f);
    }

    @Test public void inactivityRequiresAnEnabledTimerPlaybackAndNoPointer() {
        assertTrue(ImmersivePolicy.autoHide(true, true, false, false, false, 4000));
        assertFalse(ImmersivePolicy.autoHide(true, true, false, true, false, 4000));
        assertFalse(ImmersivePolicy.autoHide(true, false, false, false, false, 4000));
        assertFalse(ImmersivePolicy.autoHide(true, true, true, false, false, 4000));
        assertFalse(ImmersivePolicy.autoHide(true, true, false, false, false, 0));
        assertFalse(ImmersivePolicy.autoHide(false, true, false, false, false, 4000));
    }

    @Test public void returningToStartAfterDiagonalDragCannotToggleControls() {
        ImmersivePolicy.Tap tap = new ImmersivePolicy.Tap(8);
        tap.start(20, 20, true);
        assertTrue(tap.track(17, 24));
        assertFalse(tap.track(26, 14));
        assertFalse(tap.track(20, 20));
    }

    @Test public void boundaryDragAndCancelledMultiTouchLeaveNextCleanTapUsable() {
        ImmersivePolicy.Tap tap = new ImmersivePolicy.Tap(8);
        tap.start(20, 20, true);
        assertFalse(tap.track(20, 28));
        tap.start(20, 20, true);
        tap.cancel();
        assertFalse(tap.track(20, 21));
        tap.start(20, 20, true);
        assertTrue(tap.track(20, 21));
    }

    @Test public void touchesStartingOnOccupiedArtworkCannotBecomeToggles() {
        ImmersivePolicy.Tap tap = new ImmersivePolicy.Tap(8);
        tap.start(30, 30, false);
        assertFalse(tap.track(30, 30));
    }
}
