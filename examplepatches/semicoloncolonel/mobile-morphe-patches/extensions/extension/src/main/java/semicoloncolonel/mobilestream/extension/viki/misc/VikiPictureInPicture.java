package semicoloncolonel.mobilestream.extension.viki.misc;

import android.app.Activity;
import android.app.PictureInPictureParams;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.util.Rational;

/**
 * Viki's video player has no picture-in-picture. The patch lets the player
 * activity enter it and calls {@link #onUserLeaveHint} when the user leaves
 * the player with the Home button or a gesture, which is when Android expects
 * an app to start picture-in-picture.
 */
@SuppressWarnings("unused")
public final class VikiPictureInPicture {
    private static final String TAG = "MSP-VikiPip";

    private VikiPictureInPicture() {
    }

    public static void onUserLeaveHint(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        try {
            if (activity.isFinishing() || activity.isInPictureInPictureMode()) return;
            if (!activity.getPackageManager().hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) return;
            activity.enterPictureInPictureMode(
                    new PictureInPictureParams.Builder().setAspectRatio(new Rational(16, 9)).build());
        } catch (Throwable t) {
            Log.w(TAG, "could not enter picture-in-picture", t);
        }
    }
}
