package app.plexseek.extension;

/**
 * Works around a key handling bug of the new player in Plex 2026.23.1.
 *
 * A press of the select key reaches two listeners: the player's own JavaScript, and, because the
 * player never claims this key, React Native's focus system, which treats the key coming up as a
 * click on the focused control. While a seek is being chosen on the seek bar, "down" confirms
 * the seek. If the key then comes up after the seek has started, which takes about 100 ms and so
 * happens with every press on a real remote, the click lands on the play/pause control and the
 * film stays paused at the new position. A press that is over sooner is harmless.
 *
 * Two things are changed:
 *   - when the player was told to seek while the select key was down, that press is taken to be
 *     the confirmation, and its "up" is kept from React Native ({@link #begin},
 *     {@link #onSeekCommand}, {@link #consume});
 *   - the player's own JavaScript is told "up" right after "down" for the confirming keys, the
 *     way it sees a quick press ({@link #keyAction}).
 *
 * Uses only java.* so it builds without the Android SDK. The opt*() method is a placeholder: the
 * patch replaces its body with the option value.
 */
@SuppressWarnings("unused")
public final class KeyFix {
    private KeyFix() {
    }

    // Results of keyAction(), as the patched method reads them.
    private static final int DROP = -1;
    private static final int SEND_DOWN = 0;
    private static final int SEND_UP = 1;
    private static final int SEND_DOWN_THEN_UP = 2;

    // android.view.KeyEvent actions and key codes.
    private static final int ACTION_DOWN = 0;
    private static final int ACTION_UP = 1;
    private static final int KEYCODE_DPAD_CENTER = 23;
    private static final int KEYCODE_ENTER = 66;
    private static final int KEYCODE_NUMPAD_ENTER = 160;

    // The key event the player is deciding about. Keys are dispatched on the main thread only,
    // seek commands arrive on the JavaScript thread.
    private static int currentKeyCode;
    private static int currentAction;
    private static volatile boolean selectIsDown;
    private static volatile boolean seekWhileSelectDown;

    private static boolean optKeepPlayingAfterSeekConfirm() {
        return true;
    }

    /**
     * Remembers the key event the player starts deciding about. Called on entry, because the
     * method that decides reuses the register holding the event before some of its returns.
     *
     * @param keyCode KeyEvent.getKeyCode().
     * @param action  KeyEvent.getAction().
     */
    public static void begin(int keyCode, int action) {
        currentKeyCode = keyCode;
        currentAction = action;
        if (isSelect(keyCode) && action == ACTION_DOWN && !selectIsDown) {
            seekWhileSelectDown = false;
            selectIsDown = true;
        }
    }

    /** The player's JavaScript told the native player to seek. */
    public static void onSeekCommand() {
        if (selectIsDown) seekWhileSelectDown = true;
    }

    /**
     * Decides whether the player consumes the key event given to {@link #begin}, so that it does
     * not reach React Native.
     *
     * @param consumed What the player decided from its state at this moment.
     */
    public static boolean consume(boolean consumed) {
        try {
            if (!isSelect(currentKeyCode) || currentAction != ACTION_UP) return consumed;
            boolean confirmedSeek = seekWhileSelectDown;
            selectIsDown = false;
            seekWhileSelectDown = false;
            if (!confirmedSeek || !optKeepPlayingAfterSeekConfirm()) return consumed;
            System.out.println("PlexSeek: select came up after it confirmed a seek, not passed on as a click");
            return true;
        } catch (Throwable t) {
            return consumed;
        }
    }

    /**
     * Decides what the player's JavaScript is told about a key event.
     *
     * For the keys that confirm a seek, "up" is sent right after the first "down" and the real
     * "up" is left out, so the pair always arrives together.
     *
     * @param key         Plex's name of the key, as RemoteKeysKt.remoteKey() returns it.
     * @param action      KeyEvent.getAction().
     * @param repeatCount KeyEvent.getRepeatCount().
     */
    public static int keyAction(String key, int action, int repeatCount) {
        int unchanged = action == ACTION_UP ? SEND_UP : SEND_DOWN;
        try {
            if (!optKeepPlayingAfterSeekConfirm()) return unchanged;
            if (!"select".equals(key) && !"playOrPause".equals(key)) return unchanged;
            if (action == ACTION_UP) return DROP;
            if (action == ACTION_DOWN && repeatCount == 0) return SEND_DOWN_THEN_UP;
            return unchanged;
        } catch (Throwable t) {
            return unchanged;
        }
    }

    private static boolean isSelect(int keyCode) {
        return keyCode == KEYCODE_DPAD_CENTER || keyCode == KEYCODE_ENTER || keyCode == KEYCODE_NUMPAD_ENTER;
    }
}
