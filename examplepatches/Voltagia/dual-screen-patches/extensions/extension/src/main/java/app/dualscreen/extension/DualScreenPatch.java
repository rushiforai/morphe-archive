package app.dualscreen.extension;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;

@SuppressWarnings("unused")
public final class DualScreenPatch {

    static final String TAG = "DualScreen";

    private DualScreenPatch() {
    }

    /**
     * Patch option. The patch replaces this method body to return false when the option is off.
     */
    public static boolean moveUiToSmallScreen() {
        return true;
    }

    /**
     * Injection point: first instruction of MainActivity.onCreate, before super.onCreate.
     */
    public static void onMainActivityCreate(Activity activity, Bundle savedInstanceState) {
        try {
            DualScreenController.onMainActivityCreate(activity, savedInstanceState);
        } catch (Throwable ex) {
            Log.e(TAG, "onMainActivityCreate failure", ex);
        }
    }
}
