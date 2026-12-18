package app.laftel.extension.player;

/**
 * Added by the Long press speed patch to React Native Gesture Handler's long press handler.
 * Sets the hold time the handler waits for before it activates; it is read on each touch down.
 */
public interface LongPressAccess {
    void patch_setMinDurationMs(long durationMs);
}
