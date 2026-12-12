package com.akshaykadam.pixelboard.extension.keyboard;

import android.graphics.RectF;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class GboardKeyboardStyleRuntimeTest {
    @Test
    public void pressingDarkFaceLowersItWithoutResizingTheKey() {
        RectF raised = new RectF(0, 0, 64, 96);
        RectF pressed = new RectF(raised);

        GboardKeyboardStyleRuntime.positionDarkFace(raised, 2f, false);
        GboardKeyboardStyleRuntime.positionDarkFace(pressed, 2f, true);

        assertTrue(pressed.top > raised.top);
        assertTrue(pressed.bottom > raised.bottom);
        assertEquals(raised.height(), pressed.height(), 0.001f);
        assertEquals(raised.width(), pressed.width(), 0.001f);
    }
}
