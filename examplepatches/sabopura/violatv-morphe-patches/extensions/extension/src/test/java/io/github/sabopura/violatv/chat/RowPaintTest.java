package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import org.junit.Test;

/** A row's background: Twitch's, with a stripe or a highlight over a plain one; a drawable of Twitch's own left alone. */
public class RowPaintTest {
    private final View row = mock(View.class);
    private Drawable background;

    public RowPaintTest() {
        when(row.getBackground()).thenAnswer(call -> background);
        doAnswer(call -> {
            background = call.getArgument(0);
            return null;
        }).when(row).setBackground(any());
    }

    private static ColorDrawable color(int color) {
        ColorDrawable drawable = mock(ColorDrawable.class);
        when(drawable.getColor()).thenReturn(color);
        return drawable;
    }

    @Test
    public void aHighlightGoesOverAStripeAndBothComeOffAgain() {
        RowPaint.stripe(row, true, 0x14FFFFFF);
        Drawable stripe = background;
        RowPaint.stripe(row, true, 0x14FFFFFF);
        assertSame(stripe, background);
        RowPaint.highlight(row, true);
        assertNotSame(stripe, background);
        RowPaint.highlight(row, false);
        RowPaint.stripe(row, false, 0x14FFFFFF);
        assertNull(background);
    }

    @Test
    public void twitchsPlainColorStaysUnderAndItsDrawablesAreLeftAlone() {
        ColorDrawable twitch = color(0xFF18181B);
        background = twitch;
        RowPaint.stripe(row, true, 0x14FFFFFF);
        assertNotSame(twitch, background);
        RowPaint.stripe(row, false, 0x14FFFFFF);
        assertSame(twitch, background);
        Drawable own = mock(Drawable.class);
        background = own;
        RowPaint.highlight(row, true);
        assertSame(own, background);
    }

    @Test
    public void aMentionDrawsItsLineOverEverythingElseAndComesOff() {
        android.content.res.Resources resources = mock(android.content.res.Resources.class);
        when(resources.getDisplayMetrics()).thenReturn(new android.util.DisplayMetrics());
        when(row.getResources()).thenReturn(resources);
        RowPaint.highlight(row, true);
        Drawable highlight = background;
        RowPaint.mention(row, true);
        assertTrue(background instanceof RowPaint.Marked);
        Drawable mention = background;
        RowPaint.mention(row, true);
        assertSame(mention, background);
        android.graphics.Canvas canvas = mock(android.graphics.Canvas.class);
        RowPaint.Marked drawn = org.mockito.Mockito.spy((RowPaint.Marked) mention);
        when(drawn.getBounds()).thenReturn(new android.graphics.Rect());
        drawn.draw(canvas);
        org.mockito.Mockito.verify(canvas).drawRect(org.mockito.ArgumentMatchers.anyFloat(), org.mockito.ArgumentMatchers.anyFloat(),
                org.mockito.ArgumentMatchers.anyFloat(), org.mockito.ArgumentMatchers.anyFloat(), any(android.graphics.Paint.class));
        RowPaint.mention(row, false);
        assertFalse(background instanceof RowPaint.Marked);
        assertNotSame(highlight, mention);
        RowPaint.highlight(row, false);
        assertNull(background);
    }

    @Test
    public void colorsAreLaidOverAsAViewDrawsThem() {
        assertEquals(0xFF000000, RowPaint.over(0x00FFFFFF, 0xFF000000));
        assertEquals(0xFFFFFFFF, RowPaint.over(0xFFFFFFFF, 0xFF000000));
        assertEquals(0x339147FF, RowPaint.over(0x339147FF, 0));
        assertEquals(0, RowPaint.over(0, 0));
        assertEquals(0xFF808080, RowPaint.over(0x80FFFFFF, 0xFF000000));
    }
}
