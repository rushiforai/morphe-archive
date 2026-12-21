package dev.jason.gboardpatches.extension.cursormagnifier;

import org.junit.Assert;
import org.junit.Test;

public class GboardCursorMagnifierWindowTextTest {
    @Test
    public void extractsCurrentLineAroundCursor() {
        GboardCursorMagnifierPopup.WindowText wt = GboardCursorMagnifierPopup.buildWindowText(
                "Первая строка\nПривет мир",
                " и друзья\nВторая строка");
        Assert.assertEquals("Привет мир", wt.left);
        Assert.assertEquals(" и друзья", wt.right);
        Assert.assertFalse(wt.clippedLeft);
        Assert.assertFalse(wt.clippedRight);
    }

    @Test
    public void clipsLongLinesToEighteenCharsPerSide() {
        GboardCursorMagnifierPopup.WindowText wt = GboardCursorMagnifierPopup.buildWindowText(
                "1234567890123456789012345",
                "abcdefghijklmnopqrstuvwxyz");
        Assert.assertEquals(18, wt.left.length());
        Assert.assertEquals("890123456789012345", wt.left);
        Assert.assertEquals(18, wt.right.length());
        Assert.assertEquals("abcdefghijklmnopqr", wt.right);
        Assert.assertTrue(wt.clippedLeft);
        Assert.assertTrue(wt.clippedRight);
    }

    @Test
    public void handlesNullInputsSafely() {
        GboardCursorMagnifierPopup.WindowText wt = GboardCursorMagnifierPopup.buildWindowText(null, null);
        Assert.assertEquals("", wt.left);
        Assert.assertEquals("", wt.right);
    }
}
