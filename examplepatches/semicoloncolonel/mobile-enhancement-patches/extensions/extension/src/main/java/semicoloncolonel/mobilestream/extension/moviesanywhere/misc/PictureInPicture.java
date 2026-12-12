package semicoloncolonel.mobilestream.extension.moviesanywhere.misc;

import android.app.Activity;
import android.app.PictureInPictureParams;
import android.os.Build;
import android.util.Log;
import android.util.Rational;

/**
 * Movies Anywhere "Picture-in-picture": the player activity calls
 * {@link #enter} from onUserLeaveHint, so pressing Home or switching apps
 * shrinks the video into a floating window instead of stopping it.
 */
@SuppressWarnings("unused")
public final class PictureInPicture {
    private static final String TAG = "MSP-PIP";

    private PictureInPicture() {
    }

    public static void enter(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        try {
            if (activity.isFinishing() || activity.isInPictureInPictureMode()) return;
            PictureInPictureParams params = new PictureInPictureParams.Builder()
                    .setAspectRatio(new Rational(16, 9))
                    .build();
            activity.enterPictureInPictureMode(params);
        } catch (Throwable t) {
            Log.w(TAG, "enterPictureInPictureMode failed: " + t);
        }
    }
}
