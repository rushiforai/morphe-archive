package id.ikuradachi.onmitsu.extension.crunchyroll;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PlayerToolbarFitHelperTest {

    @Test
    public void portrait412dpAll7IconsKeepsStock() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                412, 7, 48, 28, 4, 12, 4, false, 24, 40, 8
        );
        assertEquals(0, plan.spacerMarginStart);
        assertEquals(0, plan.spacerMarginEnd);
        assertEquals(12, plan.lastIconMarginEnd);
        assertEquals(48, plan.iconWidth);
        assertEquals(0, plan.padHDelta);
    }

    @Test
    public void portrait360dpAll7IconsFitsAtStock48dp() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                360, 7, 48, 28, 4, 12, 4, false, 24, 40, 8
        );
        assertEquals(0, plan.spacerMarginStart);
        assertEquals(0, plan.spacerMarginEnd);
        assertEquals(12, plan.lastIconMarginEnd);
        assertEquals(48, plan.iconWidth);
        assertEquals(0, plan.padHDelta);
    }

    @Test
    public void portrait348dpTrimsEndMarginBeforeShrinkingIcons() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                348, 7, 48, 28, 4, 12, 4, false, 24, 40, 8
        );
        assertEquals(0, plan.spacerMarginStart);
        assertEquals(0, plan.spacerMarginEnd);
        assertEquals(4, plan.lastIconMarginEnd);
        assertEquals(48, plan.iconWidth);
        assertEquals(0, plan.padHDelta);
    }

    @Test
    public void portrait320dpAll7IconsScalesEvenly() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                320, 7, 48, 28, 4, 12, 4, false, 24, 40, 8
        );
        assertEquals(0, plan.spacerMarginStart);
        assertEquals(0, plan.spacerMarginEnd);
        assertEquals(4, plan.lastIconMarginEnd);
        assertEquals(44, plan.iconWidth);
        assertEquals(2, plan.padHDelta);
    }

    @Test
    public void splitScreen260dpScalesDown() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                260, 7, 48, 28, 4, 12, 4, false, 24, 40, 8
        );
        assertEquals(0, plan.spacerMarginStart);
        assertEquals(0, plan.spacerMarginEnd);
        assertEquals(4, plan.lastIconMarginEnd);
        assertEquals(36, plan.iconWidth);
        assertEquals(6, plan.padHDelta);
    }

    @Test
    public void ultraNarrowClampsToMinIconWidth() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                180, 7, 48, 28, 4, 12, 4, false, 24, 40, 8
        );
        assertEquals(28, plan.iconWidth);
        assertEquals(10, plan.padHDelta);
    }

    @Test
    public void landscape800dpPreservesStockTitleMargins() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                800, 6, 48, 28, 0, 12, 4, true, 24, 40, 8
        );
        assertEquals(24, plan.spacerMarginStart);
        assertEquals(40, plan.spacerMarginEnd);
        assertEquals(12, plan.lastIconMarginEnd);
        assertEquals(48, plan.iconWidth);
        assertEquals(0, plan.padHDelta);
    }

    @Test
    public void narrowLandscape320dpTrimsSpacerMarginsBeforeIcons() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                320, 6, 48, 28, 0, 12, 4, true, 24, 40, 8
        );
        assertEquals(24, plan.spacerMarginStart);
        assertEquals(4, plan.spacerMarginEnd);
        assertEquals(4, plan.lastIconMarginEnd);
        assertEquals(48, plan.iconWidth);
        assertEquals(0, plan.padHDelta);
    }

    @Test
    public void narrowLandscape280dpTrimsSpacerThenShrinksIcons() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                280, 6, 48, 28, 0, 12, 4, true, 24, 40, 8
        );
        assertEquals(8, plan.spacerMarginStart);
        assertEquals(0, plan.spacerMarginEnd);
        assertEquals(4, plan.lastIconMarginEnd);
        assertEquals(44, plan.iconWidth);
        assertEquals(2, plan.padHDelta);
    }

    @Test
    public void zeroIconsReturnsBaseWithoutOverflow() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                360, 0, 48, 28, 0, 12, 4, false, 24, 40, 8
        );
        assertEquals(0, plan.spacerMarginStart);
        assertEquals(0, plan.spacerMarginEnd);
        assertEquals(12, plan.lastIconMarginEnd);
        assertEquals(48, plan.iconWidth);
        assertEquals(0, plan.padHDelta);
    }

    @Test
    public void negativeBudgetClampsToMinIconWidth() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                10, 7, 48, 28, 4, 12, 4, false, 24, 40, 8
        );
        assertEquals(4, plan.lastIconMarginEnd);
        assertEquals(28, plan.iconWidth);
        assertEquals(10, plan.padHDelta);
    }

    @Test
    public void adsHiddenFullscreenDoesNotInflateZeroEndMargin() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                260, 6, 48, 28, 4, 0, 4, false, 24, 40, 8
        );
        assertEquals(0, plan.lastIconMarginEnd);
        assertEquals(42, plan.iconWidth);
        assertEquals(3, plan.padHDelta);
    }

    @Test
    public void spacerStartSmallerThanMinDoesNotInflate() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                280, 6, 48, 28, 0, 12, 4, true, 4, 40, 8
        );
        assertEquals(4, plan.spacerMarginStart);
        assertEquals(0, plan.spacerMarginEnd);
        assertEquals(4, plan.lastIconMarginEnd);
        assertEquals(45, plan.iconWidth);
        assertEquals(1, plan.padHDelta);
    }

    @Test
    public void density3xOddPixelRoundingFitsBudget() {
        PlayerToolbarFitHelper.FitPlan plan = PlayerToolbarFitHelper.computeFit(
                960, 7, 144, 84, 12, 36, 12, false, 72, 120, 24
        );
        assertEquals(0, plan.spacerMarginStart);
        assertEquals(0, plan.spacerMarginEnd);
        assertEquals(12, plan.lastIconMarginEnd);
        assertEquals(133, plan.iconWidth);
        assertEquals(5, plan.padHDelta);
    }
}
