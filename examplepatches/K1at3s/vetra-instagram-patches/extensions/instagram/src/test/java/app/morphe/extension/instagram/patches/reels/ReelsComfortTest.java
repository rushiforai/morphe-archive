/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.reels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReelsComfortTest {
    @Test
    public void atEndNeedsAPlayingBar() {
        assertFalse(ReelsComfort.atEnd(0, 0));
        assertFalse(ReelsComfort.atEnd(1000, 500));
        assertFalse(ReelsComfort.atEnd(1000, 700));
        assertTrue(ReelsComfort.atEnd(1000, 800));
        assertTrue(ReelsComfort.atEnd(1000, 1000));
    }

    @Test
    public void clampKeepsGesturesInRange() {
        assertEquals(0.02f, ReelsComfort.clamp(-1f, 0.02f, 1f), 0.0001f);
        assertEquals(0.5f, ReelsComfort.clamp(0.5f, 0.02f, 1f), 0.0001f);
        assertEquals(1f, ReelsComfort.clamp(2f, 0.02f, 1f), 0.0001f);
    }
}
