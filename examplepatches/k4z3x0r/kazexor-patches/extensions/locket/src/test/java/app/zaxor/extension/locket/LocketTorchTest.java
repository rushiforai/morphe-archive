/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocketTorchTest {
    public static final class Control {
        final List<Boolean> calls = new ArrayList<>();
        public void i(boolean on) { calls.add(on); }
    }

    public static final class Bound {
        final Control control = new Control();
        public Control b() { return control; }
    }

    public static final class Camera {
        private Bound P0 = new Bound();
    }

    @Test public void reachesTheControlThroughTheNamesFoundAtPatchTime() {
        Camera camera = new Camera();
        assertTrue(LocketTorch.set(camera, "P0", "b", "i", true));
        assertTrue(LocketTorch.set(camera, "P0", "b", "i", false));
        assertEquals(java.util.Arrays.asList(true, false), camera.P0.control.calls);
        assertFalse(LocketTorch.set(camera, "gone", "b", "i", true));
        camera.P0 = null;
        assertFalse(LocketTorch.set(camera, "P0", "b", "i", true));
        assertFalse(LocketTorch.set(null, "P0", "b", "i", true));
    }
}
