package app.morphe.extension.syncforreddit.ui.glass;

import android.os.Bundle;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * The glass look's page: the main switch, then every choice it offers.
 *
 * <p>Built from Sync's own rows, like every other screen of this bundle's. Every row is a plain
 * switch written by the patch, so there is nothing to settle once the rows are loaded.
 *
 * @noinspection unused
 */
public class GlassScreen extends pa.d {
    /** What the rows leading here point at, matching the integer the patch adds. */
    public static final int ID = 8600;

    @Override
    public void C3(Bundle state, String rootKey) {
        t3(ResourceUtils.getIdentifier(ResourceType.XML, "cat_sync_up_glass"));
        super.C3(state, rootKey);
        // The floating bar's Floating bar background, copied here: only where the floating bar is in the
        // build, which its own word list for the row says.
        if (ResourceUtils.getIdentifier(ResourceType.ARRAY, "sync_up_bar_glass_entries") == 0) {
            androidx.preference.Preference bar = y("sync_up_look_bar_category");
            if (bar != null) bar.H0(false);
        }
    }

    /** The name at the top of the screen, where the id is ours. */
    public static String titleFor(int id) {
        if (id == ID) return "Glass";
        if (id == GlassColorsScreen.ID) return "Glass colors";
        return null;
    }

    /** The screen, where the id is ours, and null for every other. */
    public static pa.d screenFor(int id) {
        try {
            if (id == GlassColorsScreen.ID) {
                GlassColorsScreen colors = new GlassColorsScreen();
                colors.a3(new Bundle());
                return colors;
            }
            if (id != ID) {
                return null;
            }
            GlassScreen screen = new GlassScreen();
            screen.a3(new Bundle());
            return screen;
        } catch (Exception ex) {
            Logger.printInfo(() -> "glass: could not open the screen: " + ex);
            return null;
        }
    }
}
