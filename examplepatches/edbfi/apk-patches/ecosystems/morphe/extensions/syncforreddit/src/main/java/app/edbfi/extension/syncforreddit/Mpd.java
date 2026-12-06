// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import org.w3c.dom.Element;

/**
 * Reads a DASH manifest's adaptation sets the way the manifest declares them, not by their file names.
 * {@code app.edbfi.behaviour.reddit.media.Mpd} holds the rule.
 */
public final class Mpd {
    private Mpd() {}

    /** Called with each {@code AdaptationSet} before both of the manifest parser's audio checks. */
    public static boolean isAudio(Element set) {
        return app.edbfi.behaviour.reddit.media.Mpd.isAudio(set);
    }
}
