package app.czyeru.extension.battlecats;

import android.app.Activity;
import android.opengl.GLSurfaceView;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Used only when the patch blocks rewarded ads. */
@SuppressWarnings("unused")
public final class AdBlock {
    private static final String TAG = "BattleCatsAdBlock";

    private AdBlock() {
    }

    /**
     * Called instead of MyActivity.ironsourceShow. The game marks the ad as running before that call
     * and clears the mark in a callback, so silence could leave it waiting. This sends the same
     * failure callback the ad SDK sends. It never reports a reward.
     */
    public static void onShow(Activity a) {
        try {
            GLSurfaceView view = (GLSurfaceView) a.getClass().getMethod("getGLView").invoke(a);
            Field field = a.getClass().getDeclaredField("mSdk");
            field.setAccessible(true);
            Object sdk = field.get(a);
            Object ironSource = sdk.getClass().getMethod("ironsource").invoke(sdk);
            Method failed = ironSource.getClass()
                    .getMethod("onAdShowFailed", String.class, long.class, String.class);
            view.queueEvent(() -> {
                try {
                    failed.invoke(ironSource, "", 0L, "Ads are blocked");
                } catch (Throwable t) {
                    Log.w(TAG, "onAdShowFailed", t);
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "onShow", t);
        }
    }
}
