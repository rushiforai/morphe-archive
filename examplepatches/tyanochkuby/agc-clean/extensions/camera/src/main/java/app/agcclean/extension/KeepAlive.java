package app.agcclean.extension;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

/** Called by the app's own code instead of starting its empty service, which keeps the camera in memory. */
public final class KeepAlive {
    /** Android refuses this in the background, for example after a restart. The camera works without it then. */
    public static void start(Context context) {
        try {
            context.startService(new Intent().setClassName(context, "com.google.android.apps.camera.prewarm.NoOpPrewarmService"));
        } catch (IllegalStateException e) {
            Log.i("agcclean", "not kept in memory: " + e.getMessage());
        }
    }
}
