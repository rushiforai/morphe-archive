package app.sircoderin.extension.openlumen;

import android.os.Build;
import android.util.Log;
import android.view.SurfaceControl;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewTreeObserver;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import java.lang.reflect.Method;

/**
 * Keeps OpenLumen's overlay out of screenshots and screen recordings, using the compositor's "skip screenshot"
 * layer flag. The flag needs no permission, but the calls that set it are hidden from apps.
 * Called from patched OpenLumen code and never throws: if a call is missing, screenshots just stay tinted.
 */
@SuppressWarnings("unused")
public final class CaptureExclusion {
    private static final String TAG = "OpenLumenCapture";

    private static Method getSurfaceControl;
    private static Method setSkipScreenshot;
    private static boolean failed;
    private static boolean logged;

    private CaptureExclusion() {}

    /** Called with the overlay view right after it is added to the window manager, before its first draw. */
    public static void exclude(View view) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return; // setSkipScreenshot was added in Android 12
        try {
            // The system can give the window a new surface, which starts without the flag. A new surface always has to
            // be drawn, so setting the flag before every draw covers it. The overlay only draws when its colour changes.
            view.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    apply(view);
                    return true;
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "could not watch the overlay", t);
        }
    }

    private static void apply(View view) {
        if (failed) return;
        try {
            ViewParent root = view.getParent(); // the window's ViewRootImpl
            if (root == null) return;
            if (setSkipScreenshot == null) {
                getSurfaceControl = HiddenApiBypass.getDeclaredMethod(root.getClass(), "getSurfaceControl");
                setSkipScreenshot = HiddenApiBypass.getDeclaredMethod(SurfaceControl.Transaction.class,
                        "setSkipScreenshot", SurfaceControl.class, boolean.class);
            }
            SurfaceControl surface = (SurfaceControl) getSurfaceControl.invoke(root);
            if (surface == null || !surface.isValid()) return;
            try (SurfaceControl.Transaction transaction = new SurfaceControl.Transaction()) {
                setSkipScreenshot.invoke(transaction, surface, true);
                transaction.apply();
            }
            if (!logged) {
                logged = true;
                Log.i(TAG, "overlay excluded from screen capture");
            }
        } catch (Throwable t) {
            failed = true;
            Log.w(TAG, "could not exclude the overlay from screen capture", t);
        }
    }
}
