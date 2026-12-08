package app.morphe.extension.youtube.patches.captions;

import app.morphe.extension.youtube.patches.captions.PreferredCaptionLanguagePatch.CaptionTrackInterface;

/** Models Morphe's source-carrier replay at the committed-track boundary. */
public final class CaptionTracks {
    private static CaptionTrackInterface carrier, primary;

    private CaptionTracks() {}

    public static void replay(CaptionTrackInterface source, CaptionTrackInterface output) {
        carrier = source;
        primary = output;
    }

    static boolean dualCaptionEnabled() { return carrier != null; }

    static CaptionTrackInterface primaryTrack(CaptionTrackInterface track) {
        return track == carrier ? primary : track;
    }
}
