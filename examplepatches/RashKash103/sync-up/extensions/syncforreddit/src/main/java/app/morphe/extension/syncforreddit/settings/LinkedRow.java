package app.morphe.extension.syncforreddit.settings;

import android.os.Bundle;

import app.morphe.extension.shared.Logger;

/**
 * Gives a settings screen of ours the row it was opened for.
 *
 * <p>Sync opens a screen at a row from its own link, {@code sync-settings://<screen>-<key>},
 * and from its settings search. Its own screens are built by factories that put the key under
 * {@link pa.d#B0} as the fragment's argument, and the base class's loader, {@code t3}, scrolls to
 * that row and highlights it. A screen of ours is built without one, so it opened at the top.
 * This hands it the key the same way, and {@code t3} does the rest.
 */
@SuppressWarnings("unused")
public final class LinkedRow {
    private LinkedRow() {
    }

    /**
     * @param screen A screen of ours, just built, or null where the id was not ours.
     * @param key    The row it was opened for, or null where it was opened plainly.
     * @return The same screen.
     */
    public static pa.d given(pa.d screen, String key) {
        if (screen == null || key == null || key.isEmpty()) return screen;
        try {
            Bundle arguments = screen.G0();
            if (arguments == null) arguments = new Bundle();
            arguments.putString(pa.d.B0, key);
            screen.a3(arguments);
        } catch (Exception e) {
            // A fragment already attached refuses arguments; it then opens at the top, as before.
            Logger.printInfo(() -> "settings: could not open at " + key, e);
        }
        return screen;
    }
}
