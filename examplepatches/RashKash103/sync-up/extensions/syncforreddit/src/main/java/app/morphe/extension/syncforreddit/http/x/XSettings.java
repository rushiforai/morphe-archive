package app.morphe.extension.syncforreddit.http.x;

import androidx.preference.Preference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.mirror.MirrorAddress;
import app.morphe.extension.syncforreddit.mirror.MirrorScreen;

/**
 * The switch that turns the X mirror on, which lives among Sync's own.
 *
 * <p>Declared in Sync's `cat_links.xml` and left hidden there, so a build where the bytecode
 * half did not apply shows no switch rather than one that does nothing. A screen that does not
 * hold it is left alone, and every screen comes through here.
 *
 * @noinspection unused
 */
public final class XSettings {
    /** The heading of the section holding the way in, hidden and shown with the switch. */
    private static final String THE_WAY_IN = "X mirror";

    static {
        // Registered where settings are already being drawn, so that the site itself stays
        // light enough to be checked offline.
        MirrorScreen.register(XSite.IT, XMirrorScreen::new);
    }

    private XSettings() {}

    /** Called as a settings screen finishes loading its rows, whichever screen that is. */
    public static void settle(pa.d screen) {
        try {
            // Reading it is what adopts an address set before there was a switch.
            MirrorAddress.isAskedFor(XSite.IT);

            Preference row = screen.y(XSite.IT.onKey());
            if (row == null) {
                // Every other screen in the app, which is the ordinary case.
                return;
            }
            row.H0(true);
            // Its icon where the way in beside it, one of Sync's own rows, draws its.
            app.morphe.extension.syncforreddit.settings.SettingsRows.alignWithSyncsOwn(row);
            reveal(screen);
            Logger.printDebug(() -> "x: the switch is ready");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "x: could not ready the switch: " + ex);
        }
    }

    /**
     * Shows the section holding the way in to the screen of ours.
     *
     * <p>The row is looked up by the screen's own id as text, because that is the key it has:
     * Sync's row for a screen reads the id out of the XML and calls
     * {@code setKey(Integer.toString(it))} in its constructor.
     */
    private static void reveal(pa.d screen) {
        try {
            Preference way = screen.y(Integer.toString(XSite.SCREEN));
            if (way == null) {
                return;
            }
            way.H0(true);
            androidx.preference.PreferenceGroup section = way.u();
            if (section != null) {
                section.H0(true);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "x: could not show the way in: " + ex);
        }
    }
}
