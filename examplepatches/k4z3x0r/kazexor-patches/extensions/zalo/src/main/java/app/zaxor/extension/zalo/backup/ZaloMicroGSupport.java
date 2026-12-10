/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
/*
 * Derived from https://github.com/zeldrisho/morphe-patches (GPL-3.0):
 * extensions/zalo/src/main/java/com/zeldrisho/zalo/extension/ZaloMicroGSupport.java
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * Changes: repackaged under app.zaxor.extension.zalo.backup, added microG-RE availability
 * guards, hidden-account diagnostics (#5), and Android 13-15 foreground OAuth consent recovery (#27).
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
    static final int REQUEST_CODE_DRIVE_AUTH = 1003;
    static final long PENDING_ACCOUNT_TTL_MS = 5 * 60 * 1000L;
    private static final long CONSENT_LAUNCH_DEBOUNCE_MS = 10_000L;
    private static final String PREFS = "zaxor_drive_auth";
    private static final String KEY_HIDDEN_HINT_DISMISSED = "microg_hidden_account_hint_dismissed";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final java.util.concurrent.atomic.AtomicBoolean HIDDEN_HINT_SHOWN =
            new java.util.concurrent.atomic.AtomicBoolean(false);
    private static volatile String pendingAuthAccount;
    private static volatile long pendingAuthAccountAtMs;
    private static volatile long lastConsentLaunchAtMs;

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
                DriveTokenRecovery.wakeMicroGIfStopped(context);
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
        ZaloEnv.ensureActivityTracking(activity);
        DriveTokenRecovery.resetConsentNotifyThrottle(activity);
        lastConsentLaunchAtMs = 0L;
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

    /** Remembers the Drive account email currently undergoing microG OAuth consent (#27). */
    public static void rememberPendingAuthAccount(String email) {
        if (email == null || email.trim().isEmpty()) return;
        pendingAuthAccount = email.trim();
        pendingAuthAccountAtMs = System.currentTimeMillis();
    }

    /** Pure resolver used when microG OAuth consent returns RESULT_OK without KEY_ACCOUNT_NAME (#27). */
    static String resolveAuthResultAccount(
            String intentAccount,
            String rememberedAccount,
            long rememberedAgeMs,
            String singleVisibleAccount
    ) {
        if (intentAccount != null && !intentAccount.trim().isEmpty()) {
            return intentAccount.trim();
        }
        if (rememberedAccount != null && !rememberedAccount.trim().isEmpty()
                && rememberedAgeMs >= 0L && rememberedAgeMs <= PENDING_ACCOUNT_TTL_MS) {
            return rememberedAccount.trim();
        }
        if (singleVisibleAccount != null && !singleVisibleAccount.trim().isEmpty()) {
            return singleVisibleAccount.trim();
        }
        return null;
    }

    static void clearPendingAuthAccount() {
        pendingAuthAccount = null;
        pendingAuthAccountAtMs = 0L;
    }

    private static String findSingleVisibleMicroGAccount(Context context) {
        if (context == null) return null;
        try {
            android.accounts.AccountManager am = android.accounts.AccountManager.get(context);
            if (am == null) return null;
            android.accounts.Account[] accounts = am.getAccountsByType(ACCOUNT_TYPE);
            if (accounts != null && accounts.length == 1 && accounts[0] != null) {
                return accounts[0].name;
            }
        } catch (Throwable ignored) { }
        return null;
    }

    /**
     * Hooked at entry of {@code SyncGoogleAccountBaseView.onActivityResult(int, int, Intent)}.
     *
     * <p>Zalo reuses requestCode {@code 1003} for both the account picker AND microG's OAuth consent
     * screen, yet expects {@code data.getStringExtra(KEY_ACCOUNT_NAME)} to be non-null/non-empty
     * (throwing NPE on {@code data == null} or closing setup with failure when microG's consent
     * Activity omits {@code authAccount}). This interceptor remembers the selected account on normal
     * picker results and seamlessly resumes token refresh when consent returns {@code RESULT_OK}
     * without {@code KEY_ACCOUNT_NAME} (#27).
     *
     * @return {@code true} if handled here (caller must return immediately); {@code false} to run stock code.
     */
    public static boolean interceptSyncActivityResult(
            Object syncView,
            int requestCode,
            int resultCode,
            Intent data
    ) {
        if (requestCode != REQUEST_CODE_DRIVE_AUTH || resultCode != Activity.RESULT_OK) {
            return false;
        }
        String extraEmail = null;
        if (data != null) {
            try {
                extraEmail = data.getStringExtra(android.accounts.AccountManager.KEY_ACCOUNT_NAME);
            } catch (Throwable ignored) { }
        }
        if (extraEmail != null && !extraEmail.trim().isEmpty()) {
            rememberPendingAuthAccount(extraEmail);
            return false;
        }
        Context ctx = ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG);
        long ageMs = pendingAuthAccountAtMs > 0L ? Math.max(0L, System.currentTimeMillis() - pendingAuthAccountAtMs) : -1L;
        String resolved = resolveAuthResultAccount(
                null, pendingAuthAccount, ageMs, findSingleVisibleMicroGAccount(ctx));
        if (resolved == null) {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport",
                    "OAuth consent returned RESULT_OK without authAccount and no pending account could be resolved");
            return false;
        }
        ZaxorLog.i(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport",
                "Recovered Drive OAuth consent RESULT_OK without authAccount extra; scheduling refresh");
        scheduleAccountRefresh(syncView, resolved);
        return true;
    }

    /**
     * Validates an OAuth consent {@link Intent} extracted from {@code UserRecoverableAuthException}
     * before forwarding it with Zalo's identity: strips URI grant flags, blocks Intent Redirection
     * to Zalo's own package, and restricts target package to trusted microG / GMS providers.
     */
    public static Intent sanitizeConsentIntent(Context context, Intent raw) {
        if (raw == null || context == null) return null;
        Intent copy = new Intent(raw);
        copy.removeFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
                        | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                        | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
        );
        String ownPkg = context.getPackageName();
        String explicitPkg = copy.getPackage();
        if (copy.getComponent() != null) {
            String compPkg = copy.getComponent().getPackageName();
            if (ownPkg != null && ownPkg.equals(compPkg)) return null;
            if (!isTrustedGmsConsentPackage(compPkg)) return null;
        } else if (explicitPkg != null) {
            if (ownPkg != null && ownPkg.equals(explicitPkg)) return null;
            if (!isTrustedGmsConsentPackage(explicitPkg)) return null;
        }
        try {
            android.content.pm.PackageManager pm = context.getPackageManager();
            if (pm != null) {
                android.content.pm.ResolveInfo ri = pm.resolveActivity(copy, 0);
                if (ri != null && ri.activityInfo != null) {
                    String resolvedPkg = ri.activityInfo.packageName;
                    if (ownPkg != null && ownPkg.equals(resolvedPkg)) return null;
                    if (!isTrustedGmsConsentPackage(resolvedPkg)) return null;
                }
            }
        } catch (Throwable ignored) {
        }
        return copy;
    }

    private static boolean isTrustedGmsConsentPackage(String pkg) {
        return "app.revanced.android.gms".equals(pkg)
                || "com.mgoogle.android.gms".equals(pkg)
                || "com.google.android.gms".equals(pkg);
    }

    /**
     * Launches microG's OAuth consent {@link Intent} directly on the live foreground Activity when
     * Zalo is in the foreground, avoiding silent notification drops on Android 13–15 (#27).
     *
     * @return {@code true} if a foreground consent launch was scheduled; {@code false} otherwise.
     */
    public static boolean tryLaunchConsentActivity(Context context, Intent consent) {
        final Intent launchIntent = sanitizeConsentIntent(context, consent);
        if (launchIntent == null) return false;
        ZaloEnv.ensureActivityTracking(context);
        // Require a genuinely RESUMED foreground Activity so Android 10-16 Background Activity
        // Launch (BAL) restrictions never silently drop consent without posting a notification.
        final Activity host = ZaloEnv.resumedActivity(context);
        if (host == null || host.isFinishing() || host.isDestroyed()) {
            return false;
        }
        long now = System.currentTimeMillis();
        long prev = lastConsentLaunchAtMs;
        if (now - prev < CONSENT_LAUNCH_DEBOUNCE_MS) {
            return true;
        }
        lastConsentLaunchAtMs = now;
        final WeakReference<Activity> hostRef = new WeakReference<>(host);
        final Context appCtx = context.getApplicationContext();
        MAIN.post(() -> {
            Activity target = hostRef.get();
            if (target == null || target.isFinishing() || target.isDestroyed()
                    || ZaloEnv.resumedActivity(appCtx) != target) {
                DriveTokenRecovery.notifyConsentNeeded(launchIntent);
                return;
            }
            try {
                ZaxorLog.i(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport",
                        "Launching microG Drive OAuth consent screen directly on foreground Activity");
                target.startActivityForResult(launchIntent, REQUEST_CODE_DRIVE_AUTH);
            } catch (Throwable primaryErr) {
                try {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    target.startActivity(launchIntent);
                } catch (Throwable fallbackErr) {
                    ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, "ZaloMicroGSupport",
                            "Direct microG OAuth consent launch failed; falling back to notification", fallbackErr);
                    DriveTokenRecovery.notifyConsentNeeded(launchIntent);
                }
            }
        });
        return true;
    }

    /** Replaced at patch time with the exact (String)V refresh method intercepted in SyncGoogleAccountBaseView.onActivityResult. */
    static String refreshMethodName() {
        return "S6";
    }

    public static void scheduleAccountRefresh(Object view, String accountName) {
        if (view == null || accountName == null || accountName.isEmpty()) return;
        rememberPendingAuthAccount(accountName);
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