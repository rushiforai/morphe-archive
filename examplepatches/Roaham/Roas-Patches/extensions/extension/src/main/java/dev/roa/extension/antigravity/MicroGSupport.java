package dev.roa.extension.antigravity;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

/**
 * Runtime check for Morphe MicroG / GmsCore used by Google Antigravity.
 */
@SuppressWarnings("unused")
public final class MicroGSupport {
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private MicroGSupport() {
    }

    /**
     * Rewritten at patch time to the configured GmsCore vendor group ID (default "app.morphe").
     */
    private static String getGmsCoreVendorGroupId() {
        return "app.morphe";
    }

    public static void checkMicroG(Activity activity) {
        try {
            if (activity == null) return;
            MAIN_HANDLER.post(() -> {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    String gmsPkg = getGmsCoreVendorGroupId() + ".android.gms";
                    PackageManager pm = activity.getPackageManager();
                    try {
                        pm.getPackageInfo(gmsPkg, 0);
                        // Morphe MicroG's GoogleAuthAangService and AccountContentProvider require GET_ACCOUNTS.
                        if (activity.checkSelfPermission(Manifest.permission.GET_ACCOUNTS)
                                != PackageManager.PERMISSION_GRANTED) {
                            activity.requestPermissions(
                                    new String[]{Manifest.permission.GET_ACCOUNTS},
                                    9041
                            );
                        }
                    } catch (PackageManager.NameNotFoundException notInstalled) {
                        Toast.makeText(
                                activity.getApplicationContext(),
                                "Instala Morphe MicroG (" + gmsPkg + ") para iniciar sesión con Google",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ignored) {
        }
    }
}
