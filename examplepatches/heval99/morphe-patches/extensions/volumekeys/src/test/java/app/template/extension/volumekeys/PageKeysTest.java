package app.template.extension.volumekeys;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.media.AudioManager;
import android.view.KeyEvent;

import org.junit.Test;

public class PageKeysTest {
    private static final int DOWN = KeyEvent.ACTION_DOWN;
    private static final int UP = KeyEvent.ACTION_UP;
    private static final int VOLUME_DOWN = KeyEvent.KEYCODE_VOLUME_DOWN;
    private static final int VOLUME_UP = KeyEvent.KEYCODE_VOLUME_UP;
    private static final int PAGE_DOWN = KeyEvent.KEYCODE_PAGE_DOWN;
    private static final int PAGE_UP = KeyEvent.KEYCODE_PAGE_UP;

    private final PageKeys keys = new PageKeys();

    @Test
    public void bothVolumeKeysBecomePageKeysForTheWholePress() {
        assertEquals(PAGE_DOWN, keys.translate(DOWN, VOLUME_DOWN, 0, true));
        assertEquals(PAGE_DOWN, keys.translate(DOWN, VOLUME_DOWN, 1, false));
        assertEquals(PAGE_DOWN, keys.translate(UP, VOLUME_DOWN, 0, false));
        assertEquals(PAGE_UP, keys.translate(DOWN, VOLUME_UP, 0, true));
        assertEquals(PAGE_UP, keys.translate(UP, VOLUME_UP, 0, false));
    }

    @Test
    public void aPressThatChangesTheVolumeStaysAVolumePress() {
        assertEquals(0, keys.translate(DOWN, VOLUME_DOWN, 0, false));
        assertEquals(0, keys.translate(DOWN, VOLUME_DOWN, 1, true));
        assertEquals(0, keys.translate(UP, VOLUME_DOWN, 0, true));
    }

    @Test
    public void theKeysAreIndependentAndForgottenOnRelease() {
        keys.translate(DOWN, VOLUME_DOWN, 0, true);
        assertEquals(0, keys.translate(DOWN, VOLUME_UP, 0, false));
        assertEquals(PAGE_DOWN, keys.translate(UP, VOLUME_DOWN, 0, false));
        assertEquals(0, keys.translate(UP, VOLUME_UP, 0, false));
        // A release or a repeat whose start went to another window.
        assertEquals(0, keys.translate(UP, VOLUME_DOWN, 0, true));
        assertEquals(0, keys.translate(DOWN, VOLUME_DOWN, 3, true));
    }

    @Test
    public void otherKeysAndActionsAreLeftAlone() {
        assertEquals(0, keys.translate(DOWN, KeyEvent.KEYCODE_VOLUME_MUTE, 0, true));
        assertEquals(0, keys.translate(DOWN, KeyEvent.KEYCODE_BACK, 0, true));
        assertEquals(0, keys.translate(KeyEvent.ACTION_MULTIPLE, VOLUME_DOWN, 0, true));
    }

    @Test
    public void scrollsOnlyOnAFocusedPageWithNothingPlaying() {
        assertTrue(PageKeys.mayScroll(true, false, false, AudioManager.MODE_NORMAL));
        assertFalse("nothing focused", PageKeys.mayScroll(false, false, false, AudioManager.MODE_NORMAL));
        assertFalse("typing", PageKeys.mayScroll(true, true, false, AudioManager.MODE_NORMAL));
        assertFalse("audio playing", PageKeys.mayScroll(true, false, true, AudioManager.MODE_NORMAL));
        assertFalse("ringing", PageKeys.mayScroll(true, false, false, AudioManager.MODE_RINGTONE));
        assertFalse("phone call", PageKeys.mayScroll(true, false, false, AudioManager.MODE_IN_CALL));
        assertFalse("internet call", PageKeys.mayScroll(true, false, false, AudioManager.MODE_IN_COMMUNICATION));
    }
}
