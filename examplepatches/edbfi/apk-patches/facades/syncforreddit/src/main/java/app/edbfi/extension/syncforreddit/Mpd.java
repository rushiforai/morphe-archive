// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.reseam.runtime.Export;
import org.w3c.dom.Element;

/**
 * Reads a DASH manifest's adaptation sets the way the manifest declares them, not by their file names.
 * {@code app.edbfi.behaviour.syncforreddit.media.Mpd} holds the rule.
 */
public final class Mpd {
    private Mpd() {}

    /**
     * Called by the manifest parser in place of an {@code AdaptationSet}'s getTextContent(), for each of its two audio
     * checks. Exceptions propagate to the parser's own {@code catch (Exception)}, which shows Sync's "Error grabbing
     * the video playlist", as for any other malformed manifest.
     */
    @Export
    public static String text(Element set) {
        return app.edbfi.behaviour.syncforreddit.media.Mpd.text(set);
    }
}
