package app.morphe.extension.syncforreddit.http.instagram;

import androidx.preference.Preference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.mirror.MirrorAddress;
import app.morphe.extension.syncforreddit.mirror.MirrorScreen;

/**
 * The switch that turns the mirror on, which lives among Sync's own.
 *
 * <p>It is declared in Sync's `cat_links.xml` and left hidden there, so a build where the
 * bytecode half did not apply shows no switch rather than one that does nothing. A screen that
 * does not hold it is left alone, and every screen comes through here.
 *
 * <p><b>Reading an Instagram link is a link-handling question, not a media one.</b> The row used
 * to sit on *Media* and ask for an address, which was the wrong place twice over: what it
 * changes is where a link goes, and an address was never the whole of what an instance behind a
 * password or a certificate needs. The switch is in Sync's own list of which links it opens
 * itself now, and the setting up is on a screen of ours.
 *
 * @noinspection unused
 */
public final class InstagramSettings {
    /** The heading of the section holding the way in, hidden and shown with the switch. */
    private static final String THE_WAY_IN = "Instagram mirror";

    static {
        // Registered where settings are already being drawn, so that the site itself stays
        // light enough to be checked offline.
        MirrorScreen.register(InstagramSite.IT, InstagramMirrorScreen::new);
    }

    private InstagramSettings() {}

    /** Called as a settings screen finishes loading its rows, whichever screen that is. */
    public static void settle(pa.d screen) {
        try {
            // Reading it is what adopts an address set before there was a switch.
            MirrorAddress.isAskedFor(InstagramSite.IT);

            Preference row = screen.y(InstagramSite.IT.onKey());
            if (row == null) {
                // Every other screen in the app, which is the ordinary case.
                return;
            }
            row.H0(true);
            // Its icon where the way in beside it, one of Sync's own rows, draws its.
            app.morphe.extension.syncforreddit.settings.SettingsRows.alignWithSyncsOwn(row);
            reveal(screen);
            Logger.printDebug(() -> "instagram: the switch is ready");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "instagram: could not ready the switch: " + ex);
        }
    }

    /**
     * Shows the section holding the way in to the screen of ours.
     *
     * <p>Its category is hidden in the XML along with the switch, and a category is what decides
     * whether what is inside it is drawn — so showing the row alone would leave it inside
     * something that is not.
     *
     * <p>The row is looked up by the screen's own id as text, because that is the key it has:
     * Sync's row for a screen reads the id out of the XML and calls
     * {@code setKey(Integer.toString(it))} in its constructor, so any key written into the file
     * is thrown away before anything can look it up.
     */
    private static void reveal(pa.d screen) {
        try {
            Preference way = screen.y(Integer.toString(InstagramSite.SCREEN));
            if (way == null) {
                return;
            }
            way.H0(true);
            androidx.preference.PreferenceGroup section = way.u();
            if (section != null) {
                section.H0(true);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "instagram: could not show the way in: " + ex);
        }
    }
}
