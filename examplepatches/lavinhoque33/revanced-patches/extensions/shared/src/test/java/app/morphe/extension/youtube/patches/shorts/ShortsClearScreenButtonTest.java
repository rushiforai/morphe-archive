/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */
package app.morphe.extension.youtube.patches.shorts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.View;

import org.junit.Test;

public class ShortsClearScreenButtonTest {
    private static long readVarint(byte[] data, int[] position) {
        long value = 0;
        for (int shift = 0; ; shift += 7) {
            byte next = data[position[0]++];
            value |= (long) (next & 0x7F) << shift;
            if ((next & 0x80) == 0) return value;
        }
    }

    @Test
    public void commandIsTheClearModeExtensionWithTheActiveState() {
        byte[] command = ShortsClearScreenButton.CLEAR_MODE_COMMAND;
        int[] position = {0};

        long tag = readVarint(command, position);
        assertEquals(2011, tag >>> 3);
        assertEquals(2, tag & 7);

        long length = readVarint(command, position);
        assertEquals(command.length - position[0], length);

        long stateTag = readVarint(command, position);
        assertEquals(1, stateTag >>> 3);
        assertEquals(0, stateTag & 7);
        assertEquals("ACTIVE", 2, readVarint(command, position));
        assertEquals(command.length, position[0]);
    }

    @Test
    public void buttonFollowsTheShownFooter() {
        assertTrue(ShortsClearScreenButton.shouldShow(View.VISIBLE, 900, 1f, false));
        assertTrue(ShortsClearScreenButton.shouldShow(View.VISIBLE, 900, 0.3f, false));
    }

    @Test
    public void buttonIsHiddenWhileTheFooterIsNotShown() {
        assertFalse(ShortsClearScreenButton.shouldShow(View.GONE, 900, 1f, false));
        assertFalse(ShortsClearScreenButton.shouldShow(View.INVISIBLE, 900, 1f, false));
        // Not laid out yet.
        assertFalse(ShortsClearScreenButton.shouldShow(View.VISIBLE, 0, 1f, false));
        // Faded out while a Short is played at 2x.
        assertFalse(ShortsClearScreenButton.shouldShow(View.VISIBLE, 900, 0f, false));
    }

    @Test
    public void buttonIsHiddenInTheClearModeWhileTheFooterStaysShown() {
        assertFalse(ShortsClearScreenButton.shouldShow(View.VISIBLE, 900, 1f, true));
    }
}
