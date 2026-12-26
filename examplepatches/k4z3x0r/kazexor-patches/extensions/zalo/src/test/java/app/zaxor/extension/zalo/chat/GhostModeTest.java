package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class GhostModeTest {
    @Test
    public void encodesAndDecodesSixFlagStealthSnapshotCleanly() {
        boolean[] flags = { true, false, true, false, true, false };
        String encoded = GhostMode.encodeSnapshot(flags);
        assertEquals("1,0,1,0,1,0", encoded);
        assertArrayEquals(flags, GhostMode.decodeSnapshot(encoded));

        boolean[] allOff = { false, false, false, false, false, false };
        assertEquals("0,0,0,0,0,0", GhostMode.encodeSnapshot(allOff));
        assertArrayEquals(allOff, GhostMode.decodeSnapshot("0,0,0,0,0,0"));
    }

    /** Rows and runtime hooks read an unset stealth key as off; Ghost Mode must snapshot the same. */
    @Test
    public void unsetStealthKeysRestoreToOff() {
        assertArrayEquals(new boolean[6], GhostMode.STEALTH_DEFAULTS);
    }

    @Test
    public void rejectsNullAndMalformedSnapshots() {
        assertEquals("", GhostMode.encodeSnapshot(null));
        assertEquals("", GhostMode.encodeSnapshot(new boolean[] { true, false }));
        assertNull(GhostMode.decodeSnapshot(null));
        assertNull(GhostMode.decodeSnapshot(""));
        assertNull(GhostMode.decodeSnapshot("1,0,1"));
        assertNull(GhostMode.decodeSnapshot("1,0,2,0,1,0"));
        assertNull(GhostMode.decodeSnapshot("true,false,true,false,true,false"));
        assertFalse(GhostMode.isActive(null));
        assertEquals(6, GhostMode.STEALTH_KEYS.length);
        assertEquals(6, GhostMode.STEALTH_DEFAULTS.length);
    }
}
