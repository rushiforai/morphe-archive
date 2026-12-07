package io.github.sabopura.violatv.emotes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.style.ReplacementSpan;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/** A zero-width emote takes no room and draws over the middle of the emote before it. */
public class OverlayTest {
    private final Drawable image = mock(Drawable.class);
    private final ReplacementSpan base = mock(ReplacementSpan.class);
    private final Paint paint = mock(Paint.class);
    private final Canvas canvas = mock(Canvas.class);
    private final String text = "Wave Hat";

    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
    }

    @Before
    public void shapes() throws ReflectiveOperationException {
        reset();
        when(image.getIntrinsicWidth()).thenReturn(20);
        when(image.getIntrinsicHeight()).thenReturn(30);
        when(base.getSize(paint, text, 0, 4, null)).thenReturn(40);
        when(canvas.save()).thenReturn(3);
    }

    @Test
    public void itTakesNoRoomAndDrawsOverTheMiddleOfTheEmoteBeforeIt() {
        Overlay hat = new Overlay(image, base, 0, 4);
        assertEquals(0, hat.getSize(paint, text, 4, 8, new Paint.FontMetricsInt()));
        hat.draw(canvas, text, 4, 8, 100f, 0, 40, 50, paint);
        verify(canvas).translate(70f, 20f);
        verify(image).draw(canvas);
        verify(canvas).restoreToCount(3);
    }

    @Test
    public void onALineOfItsOwnItDrawsNothing() {
        new Overlay(image, base, 0, 4).draw(canvas, text, 4, 8, 0f, 0, 40, 50, paint);
        verify(image, never()).draw(any());
        assertFalse(Guard.failed(Features.EMOTES_THIRD_PARTY));
    }

    @Test
    public void aFailureLeavesTheOverlayOutAndStopsTheFeature() {
        when(base.getSize(paint, text, 0, 4, null)).thenThrow(new IllegalStateException("a newer Twitch"));
        new Overlay(image, base, 0, 4).draw(canvas, text, 4, 8, 100f, 0, 40, 50, paint);
        verify(image, never()).draw(any());
        assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
    }
}
