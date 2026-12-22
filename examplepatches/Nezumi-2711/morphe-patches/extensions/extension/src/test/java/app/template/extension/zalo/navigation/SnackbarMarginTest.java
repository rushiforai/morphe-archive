package app.template.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SnackbarMarginTest {
    @Test
    public void liftsWhenBehindVisiblePill() {
        assertEquals(24 + 100 + 8, LiquidGlassNav.snackbarBottomMargin(24, true, 2300, 2200, 100, 8));
    }

    @Test
    public void keepsOriginalWhenPillHidden() {
        assertEquals(24, LiquidGlassNav.snackbarBottomMargin(24, false, 2300, 2200, 100, 8));
    }

    @Test
    public void keepsOriginalWhenAlreadyAbovePill() {
        assertEquals(24, LiquidGlassNav.snackbarBottomMargin(24, true, 2200, 2200, 100, 8));
    }
}
