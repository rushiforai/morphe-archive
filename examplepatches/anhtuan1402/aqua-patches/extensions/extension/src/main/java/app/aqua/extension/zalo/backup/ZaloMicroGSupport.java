/*
 * Derived from zeldrisho/morphe-patches and Nezumi-2711/morphe-patches (GPL-3.0).
 */

package app.aqua.extension.zalo.backup;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

import app.aqua.extension.zalo.shared.Browser;
import app.aqua.extension.zalo.shared.ZaloEnv;

@SuppressWarnings("unused")
public final class ZaloMicroGSupport {
    private static final String TAG = "AquaMicroG";
    private static final String PACKAGE = "app.revanced.android.gms";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ZaloMicroGSupport() { }

    public static boolean checkGmsCore(Activity activity) {
        if (activity == null) return true;
        try {
            PackageInfo info = activity.getPackageManager().getPackageInfo(PACKAGE, 0);
            if (info.applicationInfo != null && info.applicationInfo.enabled) return true;
        } catch (PackageManager.NameNotFoundException missing) {
            Log.i(TAG, "microG (" + PACKAGE + ") not installed");
        } catch (RuntimeException failure) {
            Log.w(TAG, "microG lookup failed, assuming installed", failure);
            return true;
        }
        if (!activity.isFinishing() && !activity.isDestroyed()) {
            try {
                boolean vietnamese = ZaloEnv.isVietnamese(activity);
                new AlertDialog.Builder(activity)
                    .setTitle(vietnamese ? "Cần cài đặt microG" : "microG required")
                    .setMessage(vietnamese
                        ? "Sao lưu và khôi phục Google Drive cần cài đặt microG-RE."
                        : "Google Drive backup and restore needs microG-RE.")
                    .setNegativeButton(vietnamese ? "Hủy" : "Cancel", null)
                    .setPositiveButton(vietnamese ? "Cài đặt" : "Install", (dialog, which) ->
                        Browser.open(activity, "https://morphe.software/microg"))
                    .show();
            } catch (RuntimeException failure) {
                Log.w(TAG, "microG dialog failed", failure);
            }
        }
        return false;
    }

    private static String refreshMethodName() {
        return "S6";
    }

    public static void scheduleAccountRefresh(Object view, String accountName) {
        if (view == null || accountName == null || accountName.isEmpty()) return;
        WeakReference<Object> reference = new WeakReference<>(view);
        MAIN.postDelayed(() -> {
            Object target = reference.get();
            if (target == null) return;
            String methodName = refreshMethodName();
            try {
                Method refresh = target.getClass().getMethod(methodName, String.class);
                refresh.invoke(target, accountName);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w(TAG, "Account list refresh unavailable (" + methodName + ")", failure);
            }
        }, 250);
    }
}
