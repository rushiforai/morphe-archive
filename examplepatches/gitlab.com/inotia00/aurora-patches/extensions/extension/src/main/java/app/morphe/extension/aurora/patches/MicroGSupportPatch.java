package app.morphe.extension.aurora.patches;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

@SuppressWarnings("unused")
public class MicroGSupportPatch {
    private static final String TAG = "morphe(aurora): MicroGSupportPatch";
    private static final String MICROG_ACTIVITY_CLASS = "org.microg.gms.auth.AskPackageOverrideActivity";
    private static final String MICROG_PACKAGE_NAME = getAccountType() + ".android.gms";

    /**
     * Injection point.
     */
    public static boolean isRemoteAuthSupported(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo packageInfo;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageInfo = pm.getPackageInfo(
                        MICROG_PACKAGE_NAME,
                        PackageManager.PackageInfoFlags.of(PackageManager.GET_ACTIVITIES)
                );
            } else {
                packageInfo = pm.getPackageInfo(MICROG_PACKAGE_NAME, PackageManager.GET_ACTIVITIES);
            }
            if (packageInfo.activities != null) {
                for (ActivityInfo activityInfo : packageInfo.activities) {
                    if (MICROG_ACTIVITY_CLASS.equals(activityInfo.name)) {
                        return activityInfo.exported;
                    }
                }
            }
        } catch (Exception ex) {
            Toast.makeText(context, "MicroG was not found", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "MicroG was not found", ex);
        }

        return false;
    }

    private static String getAccountType() {
        return "app.morphe"; // Modified during patching.
    }

}
