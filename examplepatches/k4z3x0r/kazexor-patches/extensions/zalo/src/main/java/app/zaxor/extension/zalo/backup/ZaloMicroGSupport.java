/*
 * Derived from zeldrisho/morphe-patches (GPL-3.0):
 * extensions/zalo/src/main/java/com/zeldrisho/zalo/extension/ZaloMicroGSupport.java
 * Modified by K4Z3X0R on <2026-10-20>: simplified (no test seams, no refresh coalescing),
 * repackaged as app.zaxor.extension.zalo.backup.
 */

package app.zaxor.extension.zalo.backup;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import java.io.IOException;
import java.lang.ref.WeakReference;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.Browser;
import app.zaxor.extension.zalo.shared.ZaloEnv;

public final class ZaloMicroGSupport {
    static final String PACKAGE = "app.revanced.android.gms";
    static final String ACCOUNT_TYPE = "app.revanced";
    private static final String PREFS = "zaxor_drive_auth";
    private static final String KEY_HIDDEN_HINT_DISMISSED = "microg_hidden_account_hint_dismissed";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final java.util.concurrent.atomic.AtomicBoolean HIDDEN_HINT_SHOWN =
            new java.util.concurrent.atomic.AtomicBoolean(false);

    enum MicroGState {
        MISSING,
        DISABLED,
        READY,
    }

    private ZaloMicroGSupport() {}

    /** Pure classifier for microG-RE availability (unit-tested without Android runtime). */
    static MicroGState classifyMicroGState(boolean installed, boolean enabled) {
        if (!installed) return MicroGState.MISSING;
        return enabled ? MicroGState.READY : MicroGState.DISABLED;
    }

    /**
     * Hooked at the start of {@code GoogleAuthUtil.ensurePlayServicesAvailable(Context)} so Drive
     * backup validates microG-RE instead of real Play Services (enabling de-Googled/Huawei devices
     * while failing cleanly with {@link IOException} when microG-RE is genuinely missing/disabled).
     *
     * @return {@code true} when microG-RE is installed and enabled (caller returns immediately);
     *         {@code false} only when {@code context == null} (falls through to original guard).
     */
    public static boolean ensureMicroGAvailable(Context context) throws IOException {
        if (context == null) return false;
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(PACKAGE, 0);
            boolean enabled = info != null && (info.applicationInfo == null || info.applicationInfo.enabled);
            if (classifyMicroGState(info != null, enabled) == MicroGState.READY) {
                return true;
            }
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport",
                    "microG-RE (" + PACKAGE + ") is disabled during Drive auth");
            throw new IOException("microG-RE (" + PACKAGE + ") is disabled; enable it for Google Drive backup.");
        } catch (PackageManager.NameNotFoundException missing) {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport",
                    "microG-RE (" + PACKAGE + ") not installed during Drive auth");
            throw new IOException("microG-RE (" + PACKAGE + ") is not installed; install it for Google Drive backup.", missing);
        } catch (RuntimeException failure) {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport",
                    "microG-RE availability lookup failed, proceeding to GetToken bind", failure);
            return true;
        }
    }

    public static boolean checkGmsCore(Activity activity) {
        if (activity == null) return true;
        try {
            PackageInfo info = activity.getPackageManager().getPackageInfo(PACKAGE, 0);
            if (info.applicationInfo != null && info.applicationInfo.enabled) {
                warnIfMicroGAccountsHidden(activity);
                return true;
            }
        } catch (PackageManager.NameNotFoundException missing) {
            ZaxorLog.i(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport", "microG (" + PACKAGE + ") not installed");
        } catch (RuntimeException failure) {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport", "microG lookup failed, assuming installed", failure);
            return true;
        }
        if (!activity.isFinishing() && !activity.isDestroyed()) {
            try {
                boolean vi = ZaloEnv.isVietnamese(Patch.DRIVE_BACKUP_VIA_MICROG, activity);
                new AlertDialog.Builder(activity)
                    .setTitle(vi ? "Cần cài đặt microG" : "microG required")
                    .setMessage(vi
                        ? "Sao lưu và khôi phục Google Drive cần microG-RE."
                        : "Google Drive backup and restore needs microG-RE.")
                    .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                    .setPositiveButton(vi ? "Cài đặt" : "Install", (dialog, which) ->
                        Browser.open(activity, "https://morphe.software/microg", Patch.DRIVE_BACKUP_VIA_MICROG))
                    .show();
            } catch (RuntimeException failure) {
                ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport", "microG dialog failed", failure);
            }
        }
        return false;
    }

    /**
     * Pure predicate: only warn on Android 8.0+ (API 26+ where AccountManager visibility applies without
     * legacy GET_ACCOUNTS false positives on API 24-25), when 0 accounts are visible, once per process.
     */
    static boolean shouldShowHiddenAccountHint(int sdkInt, int visibleAccountCount, boolean alreadyShown) {
        return shouldShowHiddenAccountHint(sdkInt, visibleAccountCount, alreadyShown, false);
    }

    static boolean shouldShowHiddenAccountHint(
            int sdkInt, int visibleAccountCount, boolean alreadyShown, boolean dismissedByUser) {
        return sdkInt >= 26 && visibleAccountCount == 0 && !alreadyShown && !dismissedByUser;
    }

    static String hiddenAccountGuidance(boolean vi) {
        return vi
                ? "MicroG-RE đã được cài đặt nhưng Zalo chưa thấy tài khoản Google nào từ MicroG-RE.\n\n"
                        + "Nếu bạn đã đăng nhập tài khoản trong MicroG-RE nhưng Zalo báo 'Tài khoản này đã tồn tại trên thiết bị' "
                        + "hoặc không thể sao lưu Google Drive, hãy mở:\n"
                        + "• MicroG-RE → Tài khoản → Quyền riêng tư → BẬT 'Cho phép ứng dụng tìm tài khoản' "
                        + "(bản cũ: TẮT 'Ẩn tài khoản với ứng dụng')\n"
                        + "• Cấp quyền chạy nền không giới hạn cho MicroG-RE, sau đó thử lại."
                : "MicroG-RE is installed, but Zalo cannot see any Google account from it.\n\n"
                        + "If you already signed into MicroG-RE yet see 'This account already exists on your device' "
                        + "or Google Drive backup stays unavailable, open:\n"
                        + "• MicroG-RE → Accounts → Privacy → turn ON 'Allow apps to find accounts' "
                        + "(older builds: turn OFF 'Hide accounts from apps')\n"
                        + "• Allow unrestricted background battery for MicroG-RE, then try again.";
    }

    private static int countVisibleMicroGAccounts(Context appCtx) {
        try {
            android.accounts.AccountManager am = android.accounts.AccountManager.get(appCtx);
            if (am == null) return -1;
            android.accounts.Account[] accounts = am.getAccountsByType(ACCOUNT_TYPE);
            return accounts == null ? -1 : accounts.length;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static void openMicroGApp(Activity activity) {
        try {
            Intent launch = activity.getPackageManager().getLaunchIntentForPackage(PACKAGE);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(launch);
                return;
            }
        } catch (Throwable ignored) { }
        try {
            activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", PACKAGE, null))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable ignored) { }
    }

    private static void warnIfMicroGAccountsHidden(Activity activity) {
        if (android.os.Build.VERSION.SDK_INT < 26 || HIDDEN_HINT_SHOWN.get()) return;
        final Context appCtx = activity.getApplicationContext();
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        final boolean vi = ZaloEnv.isVietnamese(Patch.DRIVE_BACKUP_VIA_MICROG, activity);
        Thread t = new Thread(() -> {
            try {
                SharedPreferences prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                boolean dismissed = prefs.getBoolean(KEY_HIDDEN_HINT_DISMISSED, false);
                int count = countVisibleMicroGAccounts(appCtx);
                if (shouldShowHiddenAccountHint(android.os.Build.VERSION.SDK_INT, count, HIDDEN_HINT_SHOWN.get(), dismissed)
                        && HIDDEN_HINT_SHOWN.compareAndSet(false, true)) {
                    ZaxorLog.i(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport",
                            "microG installed with 0 visible app.revanced accounts");
                    final String title = vi
                            ? "Tài khoản MicroG-RE chưa hiển thị với Zalo"
                            : "MicroG-RE account not visible to Zalo";
                    final String guidance = hiddenAccountGuidance(vi);
                    MAIN.post(() -> {
                        Activity host = actRef.get();
                        if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                            try {
                                new AlertDialog.Builder(host)
                                        .setTitle(title)
                                        .setMessage(guidance)
                                        .setPositiveButton(vi ? "Mở MicroG-RE" : "Open MicroG-RE",
                                                (d, w) -> openMicroGApp(host))
                                        .setNeutralButton(vi ? "Không hiện lại" : "Don't show again",
                                                (d, w) -> prefs.edit().putBoolean(KEY_HIDDEN_HINT_DISMISSED, true).apply())
                                        .setNegativeButton(vi ? "Tiếp tục" : "Continue", null)
                                        .show();
                                return;
                            } catch (Throwable ignored) { }
                        }
                        try {
                            String shortMsg = vi
                                    ? "MicroG-RE: mở Tài khoản → Quyền riêng tư → BẬT 'Cho phép ứng dụng tìm tài khoản' nếu lỗi đăng nhập"
                                    : "MicroG-RE: open Accounts → Privacy → turn ON 'Allow apps to find accounts' if sign-in fails";
                            android.widget.Toast.makeText(appCtx, shortMsg, android.widget.Toast.LENGTH_LONG).show();
                        } catch (Throwable ignored) { }
                    });
                }
            } catch (Throwable ignored) { }
        }, "ZaxorMicroGCheck");
        t.setDaemon(true);
        t.start();
    }

    /** Replaced at patch time with the exact (String)V refresh method intercepted in SyncGoogleAccountBaseView.onActivityResult. */
    static String refreshMethodName() {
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
                java.lang.reflect.Method refresh = target.getClass().getMethod(methodName, String.class);
                refresh.invoke(target, accountName);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport", "account list refresh unavailable (" + methodName + ")", failure);
            }
        }, 250);
    }
}