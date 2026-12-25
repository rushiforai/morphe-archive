/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.graphics.Color;
import java.io.IOException;
import java.nio.ByteBuffer;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35})
public class LocketPhotoReelTest {
    @Test public void boomerangReturnsToFirstFrameWithoutRepeatingTheTurn() {
        assertArrayEquals(new int[]{0, 1, 2, 3}, LocketPhotoReel.order(4, false));
        assertArrayEquals(new int[]{0, 1, 2, 3, 2, 1, 0}, LocketPhotoReel.order(4, true));
        assertArrayEquals(new int[]{0, 1, 0}, LocketPhotoReel.order(2, true));
        assertThrows(IllegalArgumentException.class, () -> LocketPhotoReel.order(1, false));
        assertThrows(IllegalArgumentException.class, () -> LocketPhotoReel.order(9, true));
        assertEquals(0L, LocketPhotoReel.timestamp(0));
        assertEquals(41_666L, LocketPhotoReel.timestamp(1));
        assertEquals(1_000_000L, LocketPhotoReel.timestamp(24));
    }

    @Test public void limitedRangeYuvHasCorrectLumaAndChroma() throws Exception {
        LocketPhotoReel.Frame frame = LocketPhotoReel.yuv(new int[]{Color.BLACK, Color.WHITE, Color.RED, Color.BLUE}, 2, 2);
        assertArrayEquals(new byte[]{16, (byte) 235, 82, 41}, frame.y);
        assertEquals(146, frame.u[0] & 255);
        assertEquals(151, frame.v[0] & 255);
        LocketPhotoReel.Frame gray = LocketPhotoReel.yuv(new int[]{Color.WHITE, Color.WHITE, Color.WHITE, Color.WHITE}, 2, 2);
        assertEquals(128, gray.u[0] & 255);
        assertEquals(128, gray.v[0] & 255);
    }

    @Test public void yuvPlaneKeepsPaddingAndRejectsShortBuffers() throws Exception {
        ByteBuffer target = ByteBuffer.allocate(16);
        target.position(1);
        LocketPhotoReel.writePlane(new byte[]{10, 20, 30, 40}, 2, 2, target, 6, 2);
        assertEquals(1, target.position());
        assertEquals(10, target.get(1));
        assertEquals(0, target.get(2));
        assertEquals(20, target.get(3));
        assertEquals(30, target.get(7));
        assertEquals(40, target.get(9));
        assertThrows(IOException.class,
                () -> LocketPhotoReel.writePlane(new byte[]{1, 2, 3, 4}, 2, 2, ByteBuffer.allocate(5), 4, 2));
    }

    @Test public void contiguousPixelsKeepRowPaddingAndBufferPosition() throws Exception {
        ByteBuffer target = ByteBuffer.allocateDirect(12);
        target.position(2);
        LocketPhotoReel.writePlane(new byte[]{10, 20, 30, 40}, 2, 2, target, 5, 1);
        assertEquals(2, target.position());
        assertEquals(10, target.get(2));
        assertEquals(20, target.get(3));
        assertEquals(0, target.get(4));
        assertEquals(30, target.get(7));
        assertEquals(40, target.get(8));
    }
}
