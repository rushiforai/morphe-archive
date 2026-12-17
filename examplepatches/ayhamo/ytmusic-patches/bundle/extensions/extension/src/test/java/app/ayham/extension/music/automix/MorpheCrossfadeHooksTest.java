package app.ayham.extension.music.automix;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Morphe 2.5.0's "Fade on pause and resume" and "Crossfade on seek" are held off only while a mix
 * runs (checked live on the emulator, 2026-12-08: a pause mid-mix stopped it within 0.7 s with the
 * pause fade on; a seek mid-mix got no seek crossfade and aborted the mix as before; a seek with no
 * mix kept Morphe's crossfade). With no mix, both stay Morphe's.
 */
public class MorpheCrossfadeHooksTest {
    @Test
    public void noMixLeavesThePauseFadeAndTheSeekCrossfadeToMorphe() {
        assertFalse(Automix.mixRunning());
        assertNull(Automix.seekCrossfadeBlocker());
    }

    /** While a mix runs, both are held off (audit TEST-02): an engine not finished, made without its constructor. */
    @Test
    public void aRunningMixHoldsThemOff() throws Exception {
        java.lang.reflect.Field f = Automix.class.getDeclaredField("engine");
        f.setAccessible(true);
        Object was = f.get(null);
        try {
            java.lang.reflect.Field u = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
            u.setAccessible(true);
            Object unsafe = u.get(null);
            Object e = unsafe.getClass().getMethod("allocateInstance", Class.class).invoke(unsafe, Engine.class);
            f.set(null, e);
            assertTrue(Automix.mixRunning());
            assertNotNull(Automix.seekCrossfadeBlocker());
            java.lang.reflect.Field fin = Engine.class.getDeclaredField("finished");
            fin.setAccessible(true);
            fin.set(e, true);
            assertFalse(Automix.mixRunning());
            assertNull(Automix.seekCrossfadeBlocker());
        } finally {
            f.set(null, was);
        }
    }
}
