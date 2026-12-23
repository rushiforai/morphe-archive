package app.morphe.extension.syncforreddit.ui.style;

import android.os.Bundle;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * The Style page: which style the app is drawn in, and a row leading to each style's own
 * settings. Stock is Sync's own, whose settings are Sync's Theme management; every other style
 * in the build adds its own choice and its own row.
 *
 * @noinspection unused
 */
public class StyleScreen extends pa.d {
    /** What the rows leading here point at, matching the integer the patch adds. */
    public static final int ID = 8601;

    @Override
    public void C3(Bundle state, String rootKey) {
        t3(ResourceUtils.getIdentifier(ResourceType.XML, "cat_sync_up_style"));
        super.C3(state, rootKey);
        try {
            // The choice of style sits above Sync's own rows leading to each style's settings,
            // which draw their icons from a layout of Sync's: its icon is placed where theirs are.
            androidx.preference.Preference choice = y("sync_up_style");
            if (choice != null) {
                app.morphe.extension.syncforreddit.settings.SettingsRows.alignWithSyncsOwn(choice);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "style: could not line the choice's icon up: " + ex);
        }
    }

    /** The name at the top of the screen, where the id is ours. */
    public static String titleFor(int id) {
        return id == ID ? "Style" : null;
    }

    /** The screen, where the id is ours, and null for every other. */
    public static pa.d screenFor(int id) {
        if (id != ID) return null;
        try {
            StyleScreen screen = new StyleScreen();
            screen.a3(new Bundle());
            return screen;
        } catch (Exception ex) {
            Logger.printInfo(() -> "style: could not open the screen: " + ex);
            return null;
        }
    }
}
