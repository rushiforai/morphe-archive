/*
 * Portions derived from https://github.com/zeldrisho/morphe-patches (GPL-3.0)
 * Intermediate source: https://github.com/Nezumi-2711/morphe-patches @ 10a2e203
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * Nezumi-2711 repackaged and simplified the zeldrisho implementation on 2026-10-20.
 * KazeXor restored this intermediate credit on 2026-12-20.
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.backup;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.Browser;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * KazeXor microG-RE Drive OAuth coordinator for Zalo:
 * - Zero-register-bloat {@link #openAccountPicker(Object)} entry point for Drive setup views
 * - Immutable {@link PendingSession} atomic tracking for OAuth consent recovery
 * - Allowlisted {@link #sanitizeConsentIntent(Context, Intent)} guarding against Intent redirection
 * - BAL-safe foreground consent launch with automatic notification fallback
 */
public final class ZaloMicroGSupport {

    private static final String TAG = "ZaloMicroGSupport";
    private static boolean enabled(Context context, MicroGProvider provider) {
        if (context == null) return false;
        try {
            return context.getPackageManager().getApplicationInfo(provider.packageName, 0).enabled;
        } catch (PackageManager.NameNotFoundException | SecurityException unavailable) {
            return false;
        }
    }

    static MicroGProvider provider(Context context) {
        return enabled(context, MicroGProvider.MORPHE) ? MicroGProvider.MORPHE : null;
    }

    // The original constant sites have no Context register. Availability is enforced before binding.
    static String providerPackage(Context context) {
        MicroGProvider selected = provider(context);
        return (selected == null ? MicroGProvider.MORPHE : selected).packageName;
    }

    public static String providerPackage() {
        return providerPackage(ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG));
    }

    public static String providerAccountType() {
        return accountType(ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG));
    }

    static String accountType(Context context) {
        MicroGProvider selected = provider(context);
        return (selected == null ? MicroGProvider.MORPHE : selected).accountType;
    }

    static final int REQUEST_CODE_DRIVE_AUTH = 1003;
    static final long PENDING_ACCOUNT_TTL_MS = 5L * 60L * 1000L;

    private static final long CONSENT_DEBOUNCE_MS = 10_000L;
    private static final String PREFS_FILE = "zaxor_drive_auth";
    private static final String KEY_HIDE_VISIBILITY_HINT = "microg_hidden_account_hint_dismissed";
    private static final String MICROG_INSTALL_URL = "https://morphe.software/microg";

    private static final Set<String> TRUSTED_CONSENT_PROVIDERS = Collections.unmodifiableSet(
        new HashSet<>(Arrays.asList(
            "app.morphe.android.gms",
            "com.mgoogle.android.gms",
            "com.google.android.gms"
        ))
    );

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean VISIBILITY_HINT_POSTED = new AtomicBoolean(false);
    private static final AtomicReference<PendingSession> PENDING_SESSION = new AtomicReference<>(null);
    private static final AtomicLong LAST_CONSENT_DISPATCH_MS = new AtomicLong(0L);

    enum MicroGState {
        MISSING,
        DISABLED,
        READY,
    }

    private static final class PendingSession {
        final String accountEmail;
        final long recordedAtMs;

        PendingSession(String accountEmail, long recordedAtMs) {
            this.accountEmail = accountEmail;
            this.recordedAtMs = recordedAtMs;
        }
    }

    private ZaloMicroGSupport() { }

    /** Pure classifier for microG-RE availability. */
    static MicroGState classifyMicroGState(boolean installed, boolean enabled) {
        if (!installed) return MicroGState.MISSING;
        return enabled ? MicroGState.READY : MicroGState.DISABLED;
    }

    /**
     * Zero-register-bloat replacement for Zalo's Sync/Manage Drive account picker methods.
     * Resolves the host {@link Activity}, verifies microG-RE readiness, and launches the Android
     * system account chooser filtered to the selected provider.
     */
    public static void openAccountPicker(Object viewHost) {
        Activity host = extractActivity(viewHost);
        if (host == null) {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Drive account picker host had no Activity context");
            return;
        }
        if (!checkGmsCore(host)) {
            return;
        }
        try {
            Intent chooser = AccountManager.newChooseAccountIntent(
                null,
                null,
                new String[] { accountType(host) },
                null,
                null,
                null,
                null
            );
            host.startActivityForResult(chooser, REQUEST_CODE_DRIVE_AUTH);
        } catch (Throwable err) {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Unable to launch microG account chooser", err);
        }
    }

    private static Activity extractActivity(Object host) {
        if (host instanceof Activity) return (Activity) host;
        if (host == null) return null;
        try {
            Method getCtx = host.getClass().getMethod("getContext");
            Object ctxObj = getCtx.invoke(host);
            if (ctxObj instanceof Context) {
                return unwrapActivity((Context) ctxObj);
            }
        } catch (Throwable ignored) { }
        return ZaloEnv.resumedActivity(ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG));
    }

    private static Activity unwrapActivity(Context ctx) {
        Context cursor = ctx;
        int depth = 0;
        while (cursor instanceof ContextWrapper && depth++ < 12) {
            if (cursor instanceof Activity) return (Activity) cursor;
            cursor = ((ContextWrapper) cursor).getBaseContext();
        }
        return cursor instanceof Activity ? (Activity) cursor : null;
    }

    /**
     * Guard invoked at the start of {@code GoogleAuthUtil.ensurePlayServicesAvailable(Context)}.
     * Validates microG-RE so de-Googled devices authenticate cleanly while truly missing/disabled
     * microG states fail loudly with {@link IOException}.
     */
    public static boolean ensureMicroGAvailable(Context context) throws IOException {
        if (context == null) return false;
        if (provider(context) == null) throw new IOException("No enabled MicroG-RE provider for Drive backup");
        DriveTokenRecovery.wakeMicroGIfStopped(context);
        return true;
    }

    public static boolean checkGmsCore(Activity activity) {
        if (activity == null) return true;
        ZaloEnv.ensureActivityTracking(activity);
        DriveTokenRecovery.resetConsentNotifyThrottle(activity);
        LAST_CONSENT_DISPATCH_MS.set(0L);
        if (provider(activity) != null) {
            scheduleAccountVisibilityProbe(activity);
            return true;
        }
        promptInstallMicroG(activity);
        return false;
    }

    private static void promptInstallMicroG(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        try {
            boolean vi = ZaloEnv.isVietnamese(Patch.DRIVE_BACKUP_VIA_MICROG, activity);
            boolean legacyInstalled = enabled(activity, MicroGProvider.REVANCED);
            String title = legacyInstalled
                ? (vi ? "Cần cập nhật Morphe MicroG" : "Update to Morphe MicroG")
                : (vi ? "Cần cài đặt Morphe MicroG" : "Morphe MicroG required");
            String message = legacyInstalled
                ? (vi
                    ? "Bản MicroG cũ không còn được hỗ trợ. Vui lòng cập nhật lên Morphe MicroG bản mới nhất tại https://morphe.software/microg để dùng sao lưu Google Drive."
                    : "Legacy MicroG is no longer supported. Please update to the latest Morphe MicroG at https://morphe.software/microg for Google Drive backup.")
                : (vi
                    ? "Sao lưu và khôi phục Google Drive trên bản không root yêu cầu cài Morphe MicroG bản mới nhất tại https://morphe.software/microg."
                    : "Non-root Google Drive backup and restore requires the latest Morphe MicroG from https://morphe.software/microg.");
            String positiveBtn = legacyInstalled
                ? (vi ? "Cập nhật Morphe MicroG" : "Update Morphe MicroG")
                : (vi ? "Tải Morphe MicroG" : "Install");
            new AlertDialog.Builder(activity, app.zaxor.extension.zalo.ui.ZaloUi.dialogTheme(
                    app.zaxor.extension.zalo.ui.ZaloUi.isDarkMode(activity)))
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(vi ? "Đóng" : "Cancel", null)
                .setPositiveButton(positiveBtn, (d, w) ->
                    Browser.open(activity, MICROG_INSTALL_URL, Patch.DRIVE_BACKUP_VIA_MICROG))
                .show();
        } catch (RuntimeException err) {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Failed to display Morphe MicroG dialog", err);
        }
    }

    static boolean shouldShowHiddenAccountHint(int sdkInt, int visibleAccountCount, boolean alreadyShown) {
        return shouldShowHiddenAccountHint(sdkInt, visibleAccountCount, alreadyShown, false);
    }

    static boolean shouldShowHiddenAccountHint(
            int sdkInt, int visibleAccountCount, boolean alreadyShown, boolean dismissedByUser) {
        return sdkInt >= Build.VERSION_CODES.O && visibleAccountCount == 0 && !alreadyShown && !dismissedByUser;
    }

    static String hiddenAccountGuidance(boolean vi) {
        return vi
            ? "MicroG-RE đã được cài đặt nhưng Zalo chưa thấy tài khoản Google nào từ MicroG-RE.\n\n"
                + "Nếu bạn đã đăng nhập tài khoản trong MicroG-RE nhưng không thể sao lưu Google Drive, hãy mở:\n"
                + "• MicroG-RE → Tài khoản → Quyền riêng tư → BẬT 'Cho phép ứng dụng tìm tài khoản'\n"
                + "• Cấp quyền pin không giới hạn cho MicroG-RE rồi thử lại."
            : "MicroG-RE is installed, but Zalo cannot see any Google account from it.\n\n"
                + "If you already signed into MicroG-RE yet Google Drive backup stays unavailable, open:\n"
                + "• MicroG-RE → Accounts → Privacy → turn ON 'Allow apps to find accounts'\n"
                + "• Allow unrestricted background battery for MicroG-RE, then retry.";
    }

    private static int queryVisibleAccountCount(Context appCtx) {
        try {
            AccountManager am = AccountManager.get(appCtx);
            if (am == null) return -1;
            Account[] list = am.getAccountsByType(accountType(appCtx));
            return list == null ? -1 : list.length;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static void launchMicroGSettings(Activity host) {
        try {
            Intent launch = host.getPackageManager().getLaunchIntentForPackage(providerPackage(host));
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                host.startActivity(launch);
                return;
            }
        } catch (Throwable ignored) { }
        try {
            Intent details = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", providerPackage(host), null)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            host.startActivity(details);
        } catch (Throwable ignored) { }
    }

    private static void scheduleAccountVisibilityProbe(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || VISIBILITY_HINT_POSTED.get()) return;
        final Context appCtx = activity.getApplicationContext();
        final WeakReference<Activity> hostRef = new WeakReference<>(activity);
        final boolean vi = ZaloEnv.isVietnamese(Patch.DRIVE_BACKUP_VIA_MICROG, activity);
        Thread probe = new Thread(() -> {
            try {
                SharedPreferences sp = appCtx.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
                boolean muted = sp.getBoolean(KEY_HIDE_VISIBILITY_HINT, false);
                int visible = queryVisibleAccountCount(appCtx);
                if (!shouldShowHiddenAccountHint(Build.VERSION.SDK_INT, visible, VISIBILITY_HINT_POSTED.get(), muted)) {
                    return;
                }
                if (!VISIBILITY_HINT_POSTED.compareAndSet(false, true)) return;

                ZaxorLog.i(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Zero visible microG accounts detected");
                final String title = vi
                    ? "Tài khoản MicroG-RE chưa hiển thị với Zalo"
                    : "MicroG-RE account hidden from Zalo";
                final String body = hiddenAccountGuidance(vi);
                MAIN_HANDLER.post(() -> {
                    Activity live = hostRef.get();
                    if (live != null && !live.isFinishing() && !live.isDestroyed()) {
                        try {
                            new AlertDialog.Builder(live, app.zaxor.extension.zalo.ui.ZaloUi.dialogTheme(
                                    app.zaxor.extension.zalo.ui.ZaloUi.isDarkMode(live)))
                                .setTitle(title)
                                .setMessage(body)
                                .setPositiveButton(vi ? "Mở MicroG-RE" : "Open MicroG-RE", (d, w) -> launchMicroGSettings(live))
                                .setNeutralButton(vi ? "Không hiện lại" : "Don't show again",
                                    (d, w) -> sp.edit().putBoolean(KEY_HIDE_VISIBILITY_HINT, true).apply())
                                .setNegativeButton(vi ? "Tiếp tục" : "Continue", null)
                                .show();
                            return;
                        } catch (Throwable ignored) { }
                    }
                    try {
                        Toast.makeText(appCtx,
                            vi ? "Mở MicroG-RE → Tài khoản → Quyền riêng tư → BẬT 'Cho phép ứng dụng tìm tài khoản'"
                                : "Open MicroG-RE → Accounts → Privacy → enable 'Allow apps to find accounts'",
                            Toast.LENGTH_LONG).show();
                    } catch (Throwable ignored) { }
                });
            } catch (Throwable ignored) { }
        }, "KazeXor-MicroGProbe");
        probe.setDaemon(true);
        probe.start();
    }

    /** Records the active Drive account email currently running through microG OAuth consent. */
    public static void rememberPendingAuthAccount(String email) {
        if (email == null) return;
        String clean = email.trim();
        if (clean.isEmpty()) return;
        PENDING_SESSION.set(new PendingSession(clean, System.currentTimeMillis()));
    }

    /** Pure fallback arbiter for OAuth consent RESULT_OK callbacks missing KEY_ACCOUNT_NAME. */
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
        PENDING_SESSION.set(null);
    }

    private static String resolveSoleVisibleAccount(Context context) {
        if (context == null) return null;
        try {
            AccountManager am = AccountManager.get(context);
            if (am == null) return null;
            Account[] accounts = am.getAccountsByType(accountType(context));
            if (accounts != null && accounts.length == 1 && accounts[0] != null) {
                return accounts[0].name;
            }
        } catch (Throwable ignored) { }
        return null;
    }

    /**
     * Entry interceptor for {@code SyncGoogleAccountBaseView.onActivityResult(int, int, Intent)}.
     * Recovers cleanly when microG's OAuth consent screen returns {@code RESULT_OK} without
     * populating {@code KEY_ACCOUNT_NAME} or with a {@code null} data {@link Intent}.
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
                extraEmail = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
            } catch (Throwable ignored) { }
        }
        if (extraEmail != null && !extraEmail.trim().isEmpty()) {
            rememberPendingAuthAccount(extraEmail);
            return false;
        }
        PendingSession snap = PENDING_SESSION.get();
        String remembered = snap != null ? snap.accountEmail : null;
        long ageMs = snap != null ? Math.max(0L, System.currentTimeMillis() - snap.recordedAtMs) : -1L;
        Context appCtx = ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG);
        String resolved = resolveAuthResultAccount(null, remembered, ageMs, resolveSoleVisibleAccount(appCtx));
        if (resolved == null) {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG,
                "Consent RESULT_OK omitted authAccount and no pending account could be recovered");
            return false;
        }
        ZaxorLog.i(Patch.DRIVE_BACKUP_VIA_MICROG, TAG,
            "Recovered Drive consent RESULT_OK without authAccount extra; triggering refresh");
        scheduleAccountRefresh(syncView, resolved);
        return true;
    }

    /**
     * Hardens an OAuth consent {@link Intent} before forwarding: strips URI grant permissions,
     * prevents self-package Intent redirection, and verifies destination package allowlist.
     */
    public static Intent sanitizeConsentIntent(Context context, Intent raw) {
        if (raw == null || context == null) return null;
        Intent clean = new Intent(raw);
        clean.removeFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
        );
        if (clean.getSelector() != null) return null;
        String target = clean.getComponent() == null ? clean.getPackage() : clean.getComponent().getPackageName();
        if (target != null && (!TRUSTED_CONSENT_PROVIDERS.contains(target) || target.equals(context.getPackageName()))) return null;
        if (clean.getPackage() != null && !clean.getPackage().equals(target)) return null;
        try {
            ResolveInfo result = context.getPackageManager().resolveActivity(clean, PackageManager.MATCH_DEFAULT_ONLY);
            if (result == null || result.activityInfo == null || !result.activityInfo.exported || !result.activityInfo.enabled) return null;
            String resolved = result.activityInfo.packageName;
            if (!TRUSTED_CONSENT_PROVIDERS.contains(resolved) || resolved.equals(context.getPackageName())
                    || (target != null && !target.equals(resolved))) return null;
            clean.setClassName(resolved, result.activityInfo.name);
        } catch (RuntimeException unavailable) {
            return null;
        }
        return clean;
    }

    /** Launches OAuth consent directly on the resumed foreground Activity (BAL-safe on API 29-36). */
    public static boolean tryLaunchConsentActivity(Context context, Intent consent) {
        final Intent safeIntent = sanitizeConsentIntent(context, consent);
        if (safeIntent == null) return false;
        ZaloEnv.ensureActivityTracking(context);
        final Activity liveHost = ZaloEnv.resumedActivity(context);
        if (liveHost == null || liveHost.isFinishing() || liveHost.isDestroyed()) {
            return false;
        }
        long now = System.currentTimeMillis();
        long last = LAST_CONSENT_DISPATCH_MS.get();
        if (now - last < CONSENT_DEBOUNCE_MS) {
            return true;
        }
        if (!LAST_CONSENT_DISPATCH_MS.compareAndSet(last, now)) {
            return true;
        }
        final WeakReference<Activity> hostRef = new WeakReference<>(liveHost);
        final Context appCtx = context.getApplicationContext();
        MAIN_HANDLER.post(() -> {
            Activity target = hostRef.get();
            if (target == null || target.isFinishing() || target.isDestroyed()
                    || ZaloEnv.resumedActivity(appCtx) != target) {
                DriveTokenRecovery.notifyConsentNeeded(safeIntent);
                return;
            }
            try {
                ZaxorLog.i(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Starting microG OAuth consent on foreground Activity");
                target.startActivityForResult(safeIntent, REQUEST_CODE_DRIVE_AUTH);
            } catch (Throwable primaryErr) {
                try {
                    safeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    target.startActivity(safeIntent);
                } catch (Throwable fallbackErr) {
                    ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG,
                        "Foreground consent start failed; posting recovery notification", fallbackErr);
                    DriveTokenRecovery.notifyConsentNeeded(safeIntent);
                }
            }
        });
        return true;
    }

    /** Baked at patch time with the exact (String)V refresh method on SyncGoogleAccountBaseView. */
    static String refreshMethodName() {
        return "S6";
    }

    public static void scheduleAccountRefresh(Object view, String accountName) {
        if (view == null || accountName == null || accountName.isEmpty()) return;
        rememberPendingAuthAccount(accountName);
        final WeakReference<Object> targetRef = new WeakReference<>(view);
        MAIN_HANDLER.postDelayed(() -> {
            Object target = targetRef.get();
            if (target == null) return;
            String methodName = refreshMethodName();
            try {
                Method m = target.getClass().getMethod(methodName, String.class);
                m.invoke(target, accountName);
            } catch (ReflectiveOperationException | RuntimeException err) {
                ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Account refresh callback unavailable (" + methodName + ")", err);
            }
        }, 250L);
    }
}
