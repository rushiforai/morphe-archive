/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import static app.morphe.extension.shared.utils.StringRef.str;

import java.util.Locale;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.youtube.patches.transcript.CaptionTrackRequest.Track;

/**
 * A transcript of a video that can be searched, copied and saved.
 *
 * @param translated If the track is translated to the language of the app.
 */
record TranscriptSource(Track track, boolean translated) {

    /**
     * @return Name of the transcript to show to the user.
     */
    String label() {
        if (!translated) {
            return track.name();
        }
        Locale appLocale = Requester.getAppLocale();
        return str("morphe_transcript_translation", appLocale.getDisplayLanguage(appLocale), track.name());
    }
}
