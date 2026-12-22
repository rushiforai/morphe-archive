/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.io.*;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocketCubeTest {
    private LocketCube parse(String text) throws IOException {
        return LocketCube.read(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    @Test public void swapsRedAndBlueWithInterpolation() throws Exception {
        LocketCube lut = parse("# swap\nLUT_3D_SIZE 2\n0 0 0\n0 0 1\n0 1 0\n0 1 1\n1 0 0\n1 0 1\n1 1 0\n1 1 1");
        assertEquals(0x80123456, lut.color(0x80563412));
        assertEquals(0xff0000ff, lut.color(0xffff0000));
        assertEquals(-1, lut.color(-1));
    }

    @Test public void rejectsBadProfiles() {
        for (String text : new String[]{"LUT_3D_SIZE 2", "LUT_3D_SIZE 9999", "LUT_3D_SIZE 2\nNaN 0 1", "0 0 0"}) {
            try { parse(text); fail(); } catch (IOException expected) { assertNotNull(expected); }
        }
    }
}
