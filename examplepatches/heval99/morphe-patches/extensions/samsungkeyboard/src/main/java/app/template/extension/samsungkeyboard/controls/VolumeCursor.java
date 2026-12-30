package app.template.extension.samsungkeyboard.controls;

import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.view.KeyEvent;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Volume keys move the cursor": hooked at the start of HoneyBoardService.onKeyDown and onKeyUp. While the keyboard is
 * on screen, volume up moves the cursor left and volume down moves it right; holding the key keeps moving. With the Select button of
 * {@link TextEditing} on, they select text like its arrows. While sound
 * is playing or a call is active the keys change the volume as always. Every other key, and any error, stays stock.
 */
@SuppressWarnings("unused")
public final class VolumeCursor {
    static final String FEATURE = "samsungkeyboard.volume_cursor";

    /** The volume key that is held down and moves the cursor, or 0. Its repeats and its release belong to it. */
    private static int held;

    /** Whether a new press of a volume key moves the cursor. */
    static boolean takes(boolean keyboardShown, boolean soundPlaying, int audioMode) {
        return keyboardShown && !soundPlaying && audioMode == AudioManager.MODE_NORMAL;
    }

    /** Patched in at the start of onKeyDown: true when the press moved the cursor. */
    public static boolean down(InputMethodService service, int keyCode, KeyEvent event) {
        int arrow = CursorKeys.forVolumeKey(keyCode);
        if (arrow == 0) return false;
        try {
            if (event != null && event.getRepeatCount() > 0) {
                if (held != keyCode) return false;
            } else {
                held = 0;
                if (!HevalSettings.isEnabled(FEATURE)) return false;
                AudioManager audio = service.getSystemService(AudioManager.class);
                if (audio == null || !takes(service.isInputViewShown(), audio.isMusicActive(), audio.getMode())) return false;
            }
            if (!CursorKeys.send(service, arrow, TextEditing.isSelecting())) {
                // The field went away while the key was held: its release still belongs to us.
                return held == keyCode;
            }
            held = keyCode;
            return true;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
            return held == keyCode;
        }
    }

    /** Patched in at the start of onKeyUp: true for the release of a press that moved the cursor. */
    public static boolean up(InputMethodService service, int keyCode, KeyEvent event) {
        if (held == 0 || held != keyCode) return false;
        held = 0;
        return true;
    }

    private VolumeCursor() { }
}
