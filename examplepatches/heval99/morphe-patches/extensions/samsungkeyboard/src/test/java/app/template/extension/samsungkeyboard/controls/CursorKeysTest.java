package app.template.extension.samsungkeyboard.controls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.media.AudioManager;
import android.text.InputType;
import android.view.KeyEvent;

import org.junit.Test;

/** Which key the cursor buttons and the volume keys send, and when. */
public class CursorKeysTest {
    private static final int TEXT = InputType.TYPE_CLASS_TEXT;

    @Test
    public void volumeUpMovesLeftAndVolumeDownMovesRight() {
        assertEquals(KeyEvent.KEYCODE_DPAD_LEFT, CursorKeys.forVolumeKey(KeyEvent.KEYCODE_VOLUME_UP));
        assertEquals(KeyEvent.KEYCODE_DPAD_RIGHT, CursorKeys.forVolumeKey(KeyEvent.KEYCODE_VOLUME_DOWN));
    }

    @Test
    public void otherKeysAreLeftAlone() {
        for (int key : new int[] {KeyEvent.KEYCODE_VOLUME_MUTE, KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_A, 0, -1}) {
            assertEquals(0, CursorKeys.forVolumeKey(key));
        }
    }

    @Test
    public void volumeKeysAreTakenOnlyWhileTheKeyboardShowsAndNothingPlays() {
        assertTrue(VolumeCursor.takes(true, false, AudioManager.MODE_NORMAL));
        assertFalse(VolumeCursor.takes(false, false, AudioManager.MODE_NORMAL));
        assertFalse(VolumeCursor.takes(true, true, AudioManager.MODE_NORMAL));
        assertFalse(VolumeCursor.takes(true, false, AudioManager.MODE_RINGTONE));
        assertFalse(VolumeCursor.takes(true, false, AudioManager.MODE_IN_CALL));
        assertFalse(VolumeCursor.takes(true, false, AudioManager.MODE_IN_COMMUNICATION));
    }

    @Test
    public void theReleaseOfAKeyThatWasNotTakenStaysStock() {
        assertFalse(VolumeCursor.up(null, KeyEvent.KEYCODE_VOLUME_UP, null));
        assertFalse(VolumeCursor.down(null, KeyEvent.KEYCODE_A, null));
    }

    @Test
    public void arrowsStopAtTheEdgesOfTheText() {
        assertFalse(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_LEFT, "", null, false, TEXT));
        assertFalse(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_RIGHT, null, "", false, TEXT));
        assertTrue(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_LEFT, "a", null, false, TEXT));
        assertTrue(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_RIGHT, null, "a", false, TEXT));
    }

    @Test
    public void inRightToLeftTextLeftLeadsToTheEnd() {
        String arabic = "\u0645", hebrew = "\u05d0";
        assertFalse(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_LEFT, arabic, "", false, TEXT));
        assertTrue(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_RIGHT, arabic, "", false, TEXT));
        assertTrue(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_LEFT, "", hebrew, false, TEXT));
        assertFalse(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_RIGHT, "", hebrew, false, TEXT));
        // A digit or a space has no direction of its own: the other side decides.
        assertTrue(CursorKeys.isRightToLeft(" ", arabic));
        assertFalse(CursorKeys.isRightToLeft("1", "2"));
        assertFalse(CursorKeys.isRightToLeft("a", arabic));
        assertTrue(CursorKeys.isRightToLeft(arabic + " 12. ", ""));
        assertFalse(CursorKeys.isRightToLeft(arabic + " a ", ""));
        assertFalse(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_LEFT, arabic + " ", "", false, TEXT));
        assertTrue(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_RIGHT, arabic + " ", "", false, TEXT));
    }

    @Test
    public void arrowsAreSentWhenTheEdgeIsUnknownOrDoesNotMatter() {
        // The app does not say what is next to the cursor.
        assertTrue(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_LEFT, null, null, false, TEXT));
        // Selected text: the arrow shrinks or drops the selection.
        assertTrue(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_LEFT, "", null, true, TEXT));
        // A terminal has no text of its own.
        assertTrue(CursorKeys.hasRoom(KeyEvent.KEYCODE_DPAD_RIGHT, null, "", false, InputType.TYPE_NULL));
        assertTrue(CursorKeys.hasRoom(KeyEvent.KEYCODE_MOVE_HOME, "", "", false, TEXT));
    }

    @Test
    public void startAndEndHoldCtrlAndSelectingHoldsShift() {
        int ctrl = KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON;
        int shift = KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON;
        assertEquals(0, CursorKeys.metaState(KeyEvent.KEYCODE_DPAD_LEFT, false));
        assertEquals(shift, CursorKeys.metaState(KeyEvent.KEYCODE_DPAD_RIGHT, true));
        assertEquals(ctrl, CursorKeys.metaState(KeyEvent.KEYCODE_MOVE_HOME, false));
        assertEquals(ctrl | shift, CursorKeys.metaState(KeyEvent.KEYCODE_MOVE_END, true));
    }
}
