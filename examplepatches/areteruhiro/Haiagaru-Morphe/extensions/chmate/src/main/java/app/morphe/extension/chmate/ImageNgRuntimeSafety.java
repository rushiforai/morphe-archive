package app.morphe.extension.chmate;

import android.content.Context;

/** 191's original inference JNI crashes outside the Java exception mechanism. */
public final class ImageNgRuntimeSafety {
    private static volatile Boolean verified;
    private static volatile boolean originalLoaded;
    private static volatile boolean restartRequired;

    public static boolean allow191Inference() {
        if (originalLoaded || restartRequired) return false;
        Boolean cached = verified;
        if (cached != null) return cached;
        Context app = Haiagaru.applicationContextForExtension();
        if (app == null) return false;
        boolean allowed = bundledFix(app) || OptionalRuntimeAssets.downloaded(app, OptionalRuntimeAssets.IMAGE_NG_LIBRARY);
        verified = allowed;
        return allowed;
    }

    static boolean bundledFix(Context app) {
        return OptionalRuntimeAssets.marker(app, "haiagaru/image-ng-runtime-fixed");
    }

    static void originalRuntimeLoaded(Context app) {
        if (app == null || !bundledFix(app)) originalLoaded = true;
    }

    static boolean canLoadReplacement() {
        return !restartRequired && !originalLoaded;
    }

    static synchronized void downloadFix(Context app) throws Exception {
        if (OptionalRuntimeAssets.downloaded(app, OptionalRuntimeAssets.IMAGE_NG_LIBRARY)) return;
        restartRequired = true;
        OptionalRuntimeAssets.download(app, OptionalRuntimeAssets.IMAGE_NG);
    }

    private ImageNgRuntimeSafety() {}
}
