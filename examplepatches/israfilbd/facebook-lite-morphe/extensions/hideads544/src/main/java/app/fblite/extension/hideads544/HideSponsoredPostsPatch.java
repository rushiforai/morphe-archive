package app.fblite.extension.hideads544;

import android.app.Application;
import android.content.Context;
import android.util.Log;

/** Entry point called from the patched app. */
@SuppressWarnings("unused")
public final class HideSponsoredPostsPatch {
    private HideSponsoredPostsPatch() {
    }

    /** Watches the Reels list for sponsored reels and video ads. */
    public static void installReels(Application application) {
        try {
            SponsoredReels.install(application);
        } catch (Throwable t) {
            Log.e(OriginalClass.TAG, "Could not install sponsored reels", t);
        }
    }

    /**
     * Loads the replacement X.155 before the app's secondary dex exists, so that every later reference
     * to the class resolves to it.
     */
    public static void loadDecoder(Context context) {
        try {
            AdLog.init(context);
            OriginalClass.dataDir = context.getApplicationInfo().dataDir;
            Class.forName("X.155", false, HideSponsoredPostsPatch.class.getClassLoader());
        } catch (Throwable t) {
            Log.e(OriginalClass.TAG, "Could not load the replacement decoder", t);
        }
    }
}
