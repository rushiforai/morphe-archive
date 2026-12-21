package cv.nguoiquanli.nqlpatches.extension.soundcloud;

/** Local feature flags used by the optional Enable SoundCloud Go patch. */
public final class GoFeatures {
    private GoFeatures() {}

    public static boolean enabled(String name, boolean original) {
        return original || "offline_sync".equals(name)
                || "no_audio_ads".equals(name)
                || "hq_audio".equals(name);
    }
}
