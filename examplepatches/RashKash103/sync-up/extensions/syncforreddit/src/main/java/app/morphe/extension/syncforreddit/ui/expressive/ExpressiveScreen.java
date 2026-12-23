package app.morphe.extension.syncforreddit.ui.expressive;

import android.os.Bundle;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * The Expressive style's page: whether its choices hold, which parts it changes, and its colors
 * and sizes. Every row is a plain switch or list written by the patch.
 *
 * @noinspection unused
 */
public class ExpressiveScreen extends pa.d {
    /** What the rows leading here point at, matching the integer the patch adds. */
    public static final int ID = 8603;

    @Override
    public void C3(Bundle state, String rootKey) {
        t3(ResourceUtils.getIdentifier(ResourceType.XML, "cat_sync_up_expressive"));
        super.C3(state, rootKey);
    }

    /** The name at the top of the screen, where the id is ours. */
    public static String titleFor(int id) {
        return id == ID ? "Expressive" : null;
    }

    /** The screen, where the id is ours, and null for every other. */
    public static pa.d screenFor(int id) {
        if (id != ID) return null;
        try {
            ExpressiveScreen screen = new ExpressiveScreen();
            screen.a3(new Bundle());
            return screen;
        } catch (Exception ex) {
            Logger.printInfo(() -> "expressive: could not open the screen: " + ex);
            return null;
        }
    }
}
