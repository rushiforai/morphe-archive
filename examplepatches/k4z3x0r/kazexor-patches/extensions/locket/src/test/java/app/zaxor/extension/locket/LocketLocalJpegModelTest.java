/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class LocketLocalJpegModelTest {
    @Test public void acceptsShortAsciiLabelsAndRejectsInvalidExifText() {
        assertEquals("Camera 35 mm", LocketLocalJpegModel.normalize("  Camera 35 mm  "));
        assertNull(LocketLocalJpegModel.normalize("  "));
        assertNull(LocketLocalJpegModel.normalize("Camera\u0000model"));
        assertNull(LocketLocalJpegModel.normalize("Camera\nmodel"));
        assertNull(LocketLocalJpegModel.normalize("Máy ảnh"));
        assertNull(LocketLocalJpegModel.normalize(null));
        char[] chars = new char[65];
        java.util.Arrays.fill(chars, 'x');
        assertEquals(64, LocketLocalJpegModel.normalize(new String(chars, 0, 64)).length());
        assertNull(LocketLocalJpegModel.normalize(new String(chars)));
    }
}
