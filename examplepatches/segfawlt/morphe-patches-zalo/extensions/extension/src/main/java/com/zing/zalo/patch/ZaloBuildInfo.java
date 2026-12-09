package com.zing.zalo.patch;

/** Build metadata baked into the patched APK by TweaksUiPatch. */
public final class ZaloBuildInfo {
    private ZaloBuildInfo() {
    }

    /**
     * Replaced at patch time with the patch bundle version from META-INF/MANIFEST.MF.
     */
    public static String version() {
        return "unknown";
    }
}
