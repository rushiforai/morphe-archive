package app.morphe.extension.youtube.patches.captions;

/** Optional metadata helper discovered by the host through reflection. */
public final class CaptionOriginalLanguage {
    public static String original = "";
    public static RuntimeException failure;
    public static Runnable readDirectTracks;

    public static String forSecondaryCaption(String video, PreferredCaptionLanguagePatch.SubtitleManagerInterface manager) {
        if (readDirectTracks != null) readDirectTracks.run();
        if (failure != null) throw failure;
        return original;
    }
}
