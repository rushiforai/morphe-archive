package app.morphe.extension.syncforreddit.ui.haptics;

import android.os.Bundle;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * The haptics page: the main switch, then a switch for each thing that can be felt.
 *
 * <p>Built from Sync's own rows, like every other screen of this bundle's. Every row is a plain
 * switch written by the patch, so there is nothing to settle once the rows are loaded.
 *
 * @noinspection unused
 */
public class HapticsScreen extends pa.d {
    /** What the rows leading here point at, matching the integer the patch adds. */
    public static final int ID = 8500;

    @Override
    public void C3(Bundle state, String rootKey) {
        t3(ResourceUtils.getIdentifier(ResourceType.XML, "cat_sync_up_haptics"));
        super.C3(state, rootKey);
    }

    /** The name at the top of the screen, where the id is ours. */
    public static String titleFor(int id) {
        return id == ID ? "Haptic feedback" : null;
    }

    /** The screen, where the id is ours, and null for every other. */
    public static pa.d screenFor(int id) {
        try {
            if (id != ID) {
                return null;
            }
            HapticsScreen screen = new HapticsScreen();
            screen.a3(new Bundle());
            return screen;
        } catch (Exception ex) {
            Logger.printInfo(() -> "haptics: could not open the screen: " + ex);
            return null;
        }
    }
}
