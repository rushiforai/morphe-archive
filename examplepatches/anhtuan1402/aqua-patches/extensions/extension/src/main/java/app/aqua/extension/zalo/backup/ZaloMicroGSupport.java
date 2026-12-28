/*
 * Derived from zeldrisho/morphe-patches and Nezumi-2711/morphe-patches (GPL-3.0).
 */

package app.aqua.extension.zalo.backup;

import android.app.Activity;
import android.app.AlertDialog;
import android.accounts.AccountManager;
import android.accounts.AuthenticatorDescription;
import android.content.ComponentName;
import android.content.Context;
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
    private static final String CURRENT = "app.morphe.android.gms";
    private static final String LEGACY = "app.revanced.android.gms";
    private static volatile Context app;

    private static final class Provider {
        final String name;
        final String type;

        Provider(String name, String type) {
            this.name = name;
            this.type = type;
        }
    }
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ZaloMicroGSupport() { }

    private static boolean enabled(Context context, String name) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(name, 0);
            return info.applicationInfo != null && info.applicationInfo.enabled;
        } catch (PackageManager.NameNotFoundException missing) {
            return false;
        } catch (RuntimeException failure) {
            Log.w(TAG, "Cannot check microG availability", failure);
            return false;
        }
    }

    // Use the authenticator registered by the selected build. Never enumerate user accounts.
    private static Provider resolve(Context context) {
        if (context == null) return null;
        int mode = DriveConnection.mode(context);
        boolean current = mode != 2 && enabled(context, CURRENT);
        boolean legacy = mode != 1 && enabled(context, LEGACY);
        if (!current && !legacy) return null;
        try {
            AuthenticatorDescription[] types = AccountManager.get(context).getAuthenticatorTypes();
            for (String name : new String[]{CURRENT, LEGACY}) {
                if (name.equals(CURRENT) ? !current : !legacy) continue;
                for (AuthenticatorDescription auth : types) {
                    if (name.equals(auth.packageName) && auth.type != null && !auth.type.isEmpty())
                        return new Provider(name, auth.type);
                }
            }
        } catch (RuntimeException unavailable) {
            Log.i(TAG, "Authenticator list unavailable, using package namespace");
        }
        return current ? new Provider(CURRENT, "app.morphe") : new Provider(LEGACY, "app.revanced");
    }

    static Context context() {
        return app != null ? app : ZaloEnv.appContext();
    }

    // No process-wide selection cache. A service can be removed, disabled or
    // updated between two scheduled backups without restarting Zalo.
    static String availablePackage(Context context) {
        Provider chosen = resolve(context);
        return chosen == null ? null : chosen.name;
    }

    public static String packageName() {
        Context context = context();
        Provider chosen = resolve(context);
        if (chosen != null) return chosen.name;
        return DriveConnection.mode(context) == 2 ? LEGACY : CURRENT;
    }

    public static String accountType() {
        Context context = context();
        Provider chosen = resolve(context);
        if (chosen != null) return chosen.type;
        return DriveConnection.mode(context) == 2 ? "app.revanced" : "app.morphe";
    }

    /** The optional GoogleApi client targets system GMS. MicroG 8 exposes the
     * explicit GetToken service used by the other built-in branch of GoogleAuthUtil. */
    public static boolean usePlayServicesApi(boolean original) {
        return original && !CURRENT.equals(availablePackage(context()));
    }

    // GoogleAuthUtil caches this component in its static initializer. Re-resolve
    // its package on each operation, preserving the exact original service class.
    public static ComponentName currentService(ComponentName original) {
        if (original == null) return null;
        String name = availablePackage(context());
        return name == null || name.equals(original.getPackageName()) ? original
            : new ComponentName(name, original.getClassName());
    }

    public static boolean checkGmsCore(Activity activity) {
        if (activity == null) return false;
        app = activity.getApplicationContext();
        if (resolve(activity) != null) return true;
        if (!activity.isFinishing() && !activity.isDestroyed()) {
            try {
                boolean vietnamese = ZaloEnv.isVietnamese(activity);
                new AlertDialog.Builder(activity)
                    .setTitle(vietnamese ? "Cần bật microG" : "microG required")
                    .setMessage(vietnamese
                        ? "Cài hoặc bật bản microG đã chọn, hoặc chọn Tự động trong Aqua Settings → Sao lưu ảnh Google Drive."
                        : "Install or enable the selected microG, or choose Automatic in Aqua Settings → Google Drive photo backup.")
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
