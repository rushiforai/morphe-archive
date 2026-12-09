package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.widget.Toast;

/**
 * Runtime GmsCore / MicroG support hooks injected into the patched app.
 */
@SuppressWarnings("unused")
public class GmsCoreSupportPatch {

    private static String getGmsCoreVendorGroupId() {
        return "app.morphe"; // Patched at build time to match the selected GmsCore vendor.
    }

    public static void checkGmsCore(Context context) {
        try {
            String gmsCoreVendor = getGmsCoreVendorGroupId();
            String gmsCorePackage = gmsCoreVendor.endsWith(".android.gms")
                    ? gmsCoreVendor
                    : gmsCoreVendor + ".android.gms";

            try {
                context.getPackageManager()
                        .getPackageInfo(gmsCorePackage, PackageManager.GET_ACTIVITIES);
            } catch (PackageManager.NameNotFoundException e) {
                Toast.makeText(
                        context,
                        "MicroG / GmsCore (" + gmsCorePackage + ") is not installed. " +
                                "Google sign-in will not work.",
                        Toast.LENGTH_LONG
                ).show();
            }
        } catch (Exception ignored) {
        }
    }

    public static void checkGmsCore(Activity activity) {
        checkGmsCore((Context) activity);
    }
}
