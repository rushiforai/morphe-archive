// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.videodownloads;

import app.reseam.runtime.Export;
import org.w3c.dom.Element;

/**
 * Reads a DASH manifest's adaptation sets the way the manifest declares them, not by their file names.
 * {@code app.edbfi.behaviour.reddit.media.Mpd} holds the rule.
 */
public final class Mpd {
    private Mpd() {}

    /**
     * Called with each {@code AdaptationSet} before both of Sync's manifest parser's audio checks, whose result it
     * replaces. Exceptions propagate to the parser's own {@code catch (Exception)}, which shows Sync's "Error grabbing
     * the video playlist", as for any other malformed manifest.
     */
    @Export
    public static boolean isAudio(Element set) {
        return app.edbfi.behaviour.reddit.media.Mpd.isAudio(set);
    }
}
