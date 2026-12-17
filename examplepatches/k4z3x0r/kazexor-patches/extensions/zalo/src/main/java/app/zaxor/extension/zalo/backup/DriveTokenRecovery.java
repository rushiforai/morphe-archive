/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.backup;

import app.zaxor.extension.zalo.shared.ZaloReflectCache;

import android.accounts.Account;
import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Looper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Wraps Zalo's Drive token refresh (the use case that fetches the drive.appdata token for backups).
 *
 * <p>Zalo's token states: 0 = OK, 1 = network error, 2 = user action needed (microG asks for consent),
 * 3 = Google auth error, 4 = other error. Under microG the background refresh sometimes fails, and Zalo
 * then needs the user to sign in to the Drive account again. This class:
 * <ul>
 *   <li>retries off the main thread without forcing a session reset for network failures;</li>
 *   <li>for state 2, posts a notification that opens microG's consent screen directly;</li>
 *   <li>wakes microG before each getToken when it is in the stopped state (see {@link #wakeMicroGIfStopped});</li>
 *   <li>when microG stays stopped and the refresh keeps failing, posts a notification that opens microG.</li>
 * </ul>
 *
 * <p>Zalo's request/result classes are obfuscated, so they are read by field type: the request holds
 * (token: String, state: int, email: String, forceRefresh: boolean) and the result holds
 * (token: String, state: int, intent: Intent).
 */
public final class DriveTokenRecovery {
    private static final String TAG = "DriveTokenRecovery";
    private static final int STATE_OK = 0;
    private static final int STATE_NEEDS_USER = 2;
    private static final long[] RETRY_DELAYS_MS = {2_000L, 6_000L};
    private static final String CHANNEL_ID = "zaxor_drive_auth_v2";
    private static final int NOTIFICATION_ID = 0x4e5a_4401;
    private static final String PREFS = "zaxor_drive_auth";
    private static final String KEY_LAST_NOTIFIED = "last_notified";
    private static final String KEY_LAST_STOPPED_NOTIFIED = "last_stopped_notified";
    private static final int STOPPED_NOTIFICATION_ID = NOTIFICATION_ID + 1;
    /**
     * Service GoogleAuthUtil's legacy token path binds; the patch points its ComponentName at microG. Joined at
     * runtime: a string literal would make the patch's GoogleAuthTokenService fingerprint match this class too.
     */
    private static final String GET_TOKEN_SERVICE = String.join(".", "com.google.android.gms.auth", "GetToken");
    private static final long WAKE_TIMEOUT_MS = 5_000L;
    /** Short 60s throttle so restarting Zalo or tapping Backup again prompts cleanly instead of locking out for 6h (#27). */
    private static final long NOTIFY_INTERVAL_MS = 60_000L;
    private static final long FOREGROUND_CONSENT_FALLBACK_DELAY_MS = 650L;
    private static final android.os.Handler MAIN = new android.os.Handler(Looper.getMainLooper());
    private static final java.util.concurrent.atomic.AtomicReference<Intent> LAST_CONSENT_INTENT =
        new java.util.concurrent.atomic.AtomicReference<>(null);

    private static final String MICROG_PACKAGE = "app.revanced.android.gms";
    private static final String GMS_PACKAGE = "com.google.android.gms";
    /** Account type the Drive patch rewrites Zalo's "com.google" accounts to, so microG accepts them. */
    private static final String EXPECTED_ACCOUNT_TYPE = "app.revanced";

    // Only a failure classification is kept, scoped to this synchronous refresh.
    private static final ThreadLocal<Boolean> NETWORK_FAILURE = new ThreadLocal<>();
    private static long lastNetworkHint;
    private static volatile Method refreshMethod;
    private static volatile Method getTokenMethod;
    private static volatile Method gmsPathMethod;

    private DriveTokenRecovery() { }

    /** Replaced by the Drive patch with the Java name of Zalo's bundled GoogleAuthUtil class. */
    static String googleAuthUtilClass() {
        return null;
    }

    /** Replaced by the Drive patch with the name of the GoogleAuthUtil getToken method the refresher calls. */
    static String googleAuthGetTokenMethod() {
        return null;
    }

    /**
     * Replaced by the Drive patch with the name of GoogleAuthUtil's static (Context)Z check that picks the
     * Play services GoogleApi token path over the legacy GetToken service bind. Null when it was not found.
     */
    static String googleAuthPathMethod() {
        return null;
    }

    /**
     * Replacement for the GoogleAuthUtil getToken(Context, Account, String) calls in Zalo's Drive token
     * refresher. Calls the original and rethrows its exception unchanged, so Zalo maps it to the same state
     * as before; the only addition is a bug-log line describing the failure, which Zalo itself swallows.
     */
    public static String getToken(Context context, Account account, String scope) throws Throwable {
        return callGetToken(context, account, new Object[] {context, account, scope},
            Context.class, Account.class, String.class);
    }

    /** Same as {@link #getToken(Context, Account, String)} for the getToken(Context, Account, String, Bundle) overload. */
    public static String getToken(Context context, Account account, String scope, Bundle extras) throws Throwable {
        return callGetToken(context, account, new Object[] {context, account, scope, extras},
            Context.class, Account.class, String.class, Bundle.class);
    }

    private static String callGetToken(Context context, Account account, Object[] args, Class<?>... types)
        throws Throwable {
        Method method = getTokenMethod;
        if (method == null || method.getParameterTypes().length != types.length) {
            try {
                String owner = googleAuthUtilClass();
                String name = googleAuthGetTokenMethod();
                if (owner == null || name == null) throw new ClassNotFoundException("GoogleAuthUtil not baked by the patch");
                Class<?> authCls = ZaloReflectCache.findClass(DriveTokenRecovery.class.getClassLoader(), owner);
                method = authCls != null ? ZaloReflectCache.findMethod(authCls, name, types) : null;
                if (method == null) throw new NoSuchMethodException(owner + "." + name);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "GoogleAuthUtil getToken not found", failure);
                throw failure;
            }
            getTokenMethod = method;
        }
        ZaloEnv.ensureActivityTracking(context);
        if (account != null && account.name != null && !account.name.isEmpty()) {
            ZaloMicroGSupport.rememberPendingAuthAccount(account.name);
        }
        wakeMicroGIfStopped(context);
        try {
            return (String) method.invoke(null, args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            if (NETWORK_FAILURE.get() != null) NETWORK_FAILURE.set(isNetworkFailure(cause));
            logTokenFailure(context, account, cause);
            if (isUserRecoverable(cause)) {
                Intent consent = ZaloMicroGSupport.sanitizeConsentIntent(context, extractConsentIntent(cause));
                if (consent != null) {
                    LAST_CONSENT_INTENT.set(new Intent(consent));
                    scheduleForegroundConsentFallback(context, consent, System.currentTimeMillis());
                }
            }
            throw cause;
        }
    }

    /** Clears notification rate-limiting when the user actively restarts Drive setup (#27). */
    public static void resetConsentNotifyThrottle(Context context) {
        if (context == null) return;
        try {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .remove(KEY_LAST_NOTIFIED)
                .remove(KEY_LAST_STOPPED_NOTIFIED)
                .apply();
        } catch (Throwable ignored) { }
    }

    /**
     * Extracts the OAuth consent {@link Intent} from a {@code UserRecoverableAuthException} via
     * {@code getIntent()} or an obfuscated {@link Intent} instance field (never throws).
     */
    static Intent extractConsentIntent(Throwable failure) {
        if (failure == null) return null;
        try {
            Method getIntent = failure.getClass().getMethod("getIntent");
            Object result = getIntent.invoke(failure);
            if (result instanceof Intent) {
                return (Intent) result;
            }
        } catch (Throwable ignored) { }
        for (Class<?> cls = failure.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType() != Intent.class) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(failure);
                    if (v instanceof Intent) {
                        return (Intent) v;
                    }
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    /** Pure predicate: true iff Zalo's own Activity did NOT pause (open consent) since {@code requestedAtMs}. */
    static boolean shouldTriggerForegroundConsentFallback(long requestedAtMs, long lastPausedAtMs) {
        return lastPausedAtMs < requestedAtMs;
    }

    /**
     * Guards foreground OAuth flows (Issue #27): if Zalo's own UI handler ({@code c1p.run}) fails
     * to launch microG's consent Activity within 650ms (e.g. {@code ContextThemeWrapper} cast failure,
     * ZCloud migration path, or swallowed state=2), launches consent directly on the live Activity.
     */
    private static void scheduleForegroundConsentFallback(Context context, Intent consent, long requestedAtMs) {
        final Intent copy = new Intent(consent);
        MAIN.postDelayed(() -> {
            if (!shouldTriggerForegroundConsentFallback(requestedAtMs, ZaloEnv.lastActivityPausedAtMs())) {
                return;
            }
            if (!ZaloMicroGSupport.tryLaunchConsentActivity(context, copy)) {
                notifyConsentNeeded(copy);
            }
        }, FOREGROUND_CONSENT_FALLBACK_DELAY_MS);
    }

    /**
     * GoogleAuthUtil's ConnectionTracker returns false without calling bindService when the target package has
     * {@link ApplicationInfo#FLAG_STOPPED} (it assumes Play services is never stopped), which surfaces as
     * "Could not bind to service." and Zalo state 4. microG is stopped whenever the system or a battery cleaner
     * force-stops it, so a background refresh fails until the user opens microG (e.g. by signing in again).
     * An explicit bindService from this app clears the stopped state, after which GoogleAuthUtil binds normally.
     * Never throws.
     */
    static void wakeMicroGIfStopped(Context context) {
        try {
            if (context == null || isMainThread() || !isStopped(context, MICROG_PACKAGE)) return;
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            CountDownLatch connected = new CountDownLatch(1);
            ServiceConnection connection = new ServiceConnection() {
                @Override public void onServiceConnected(ComponentName name, IBinder service) { connected.countDown(); }
                @Override public void onServiceDisconnected(ComponentName name) { }
                @Override public void onBindingDied(ComponentName name) { connected.countDown(); }
                @Override public void onNullBinding(ComponentName name) { connected.countDown(); }
            };
            Intent intent = new Intent().setComponent(new ComponentName(MICROG_PACKAGE, GET_TOKEN_SERVICE));
            boolean bound = false;
            boolean connectedInTime = false;
            try {
                bound = app.bindService(intent, connection, Context.BIND_AUTO_CREATE);
                if (bound) connectedInTime = connected.await(WAKE_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (SecurityException e) {
                ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "microG wake bind refused", e);
            } finally {
                try {
                    app.unbindService(connection);
                } catch (IllegalArgumentException notBound) {
                    // bindService failed, nothing to unbind.
                }
            }
            boolean stillStopped = isStopped(context, MICROG_PACKAGE);
            String message = "microG was stopped before Drive getToken; wake bind=" + bound
                + ", connected=" + connectedInTime + ", stopped now=" + stillStopped;
            if (stillStopped) ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, message);
            else ZaxorLog.i(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, message);
        } catch (Throwable failure) {
            // Waking microG is best effort; getToken still runs and reports its own failure.
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "microG wake failed", failure);
        }
    }

    private static boolean isStopped(Context context, String packageName) {
        try {
            ApplicationInfo info = context.getPackageManager().getApplicationInfo(packageName, 0);
            return (info.flags & ApplicationInfo.FLAG_STOPPED) != 0;
        } catch (PackageManager.NameNotFoundException missing) {
            return false;
        }
    }

    private static String stoppedState(Context context) {
        try {
            return context == null ? "unknown" : String.valueOf(isStopped(context, MICROG_PACKAGE));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "microG stopped state unavailable", failure);
            return "unknown";
        }
    }

    /** Logs why getToken failed without the token or the account e-mail. Never throws. */
    private static void logTokenFailure(Context context, Account account, Throwable failure) {
        try {
            StringBuilder message = new StringBuilder("Drive getToken failed: ").append(describe(failure));
            Throwable cause = failure.getCause();
            if (cause != null && cause != failure) message.append(" (cause ").append(describe(cause)).append(')');
            if (isNetworkFailure(failure)) message.append("; network=").append(networkState(context));
            message.append("; path=").append(tokenPath(context));
            message.append("; microGStopped=").append(stoppedState(context));
            if (account == null) {
                message.append("; account=null");
            } else {
                message.append("; accountType=").append(account.type)
                    .append(EXPECTED_ACCOUNT_TYPE.equals(account.type) ? " (expected)" : " (UNEXPECTED, want "
                        + EXPECTED_ACCOUNT_TYPE + ")")
                    .append("; email=").append(account.name == null || account.name.isEmpty() ? "missing" : "present");
            }
            if (isUserRecoverable(failure)) {
                ZaxorLog.i(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, message.toString());
            } else {
                ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, message.toString());
            }
        } catch (Throwable diagnostics) {
            // Diagnostics must never change how Zalo handles the failure.
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "token failure diagnostics failed", diagnostics);
        }
    }

    static boolean isNetworkFailure(Throwable error) {
        for (int i = 0; i < 5 && error != null; i++, error = error.getCause()) {
            if (error instanceof java.net.SocketTimeoutException || error instanceof java.net.UnknownHostException
                    || error instanceof java.net.ConnectException || (error instanceof java.io.IOException
                    && "NetworkError".equalsIgnoreCase(error.getMessage()))) return true;
        }
        return false;
    }

    static String describe(Throwable failure) {
        return failure.getClass().getSimpleName() + (isNetworkFailure(failure) ? ": NetworkError" : "");
    }

    static boolean retryWithoutReset(int state, boolean networkFailure) {
        return state == 1 || (state == 4 && networkFailure);
    }

    private static void showNetworkHint() {
        MAIN.post(() -> {
            try {
                Context app = ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG);
                if (app == null || ZaloEnv.resumedActivity(app) == null) return;
                long now = android.os.SystemClock.elapsedRealtime();
                if (lastNetworkHint != 0 && now - lastNetworkHint < NOTIFY_INTERVAL_MS) return;
                lastNetworkHint = now;
                boolean vi = ZaloEnv.isVietnamese(Patch.DRIVE_BACKUP_VIA_MICROG, app);
                android.widget.Toast.makeText(app, vi
                        ? "Không kết nối được Google Drive. Kiểm tra mạng của microG rồi thử sao lưu lại."
                        : "Cannot reach Google Drive. Check network access for microG and retry backup.",
                        android.widget.Toast.LENGTH_LONG).show();
            } catch (RuntimeException ignored) {
                logQuietly("Drive network hint unavailable");
            }
        });
    }

    private static boolean isUserRecoverable(Throwable failure) {
        for (Class<?> type = failure.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals("com.google.android.gms.auth.UserRecoverableAuthException")) return true;
        }
        return false;
    }

    /** "gms-api" when GoogleAuthUtil would use real Play services' GoogleApi client, "legacy-bind" otherwise. */
    private static String tokenPath(Context context) {
        try {
            Method method = gmsPathMethod;
            if (method == null) {
                String owner = googleAuthUtilClass();
                String name = googleAuthPathMethod();
                if (owner == null || name == null || context == null) return "unknown";
                Class<?> authCls = ZaloReflectCache.findClass(DriveTokenRecovery.class.getClassLoader(), owner);
                method = authCls != null ? ZaloReflectCache.findMethod(authCls, name, Context.class) : null;
                if (method == null || !Modifier.isStatic(method.getModifiers()) || method.getReturnType() != boolean.class) return "unknown";
                gmsPathMethod = method;
            }
            return Boolean.TRUE.equals(method.invoke(null, context)) ? "gms-api" : "legacy-bind";
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "token path check unavailable", failure);
            return "unknown";
        }
    }

    /** Replacement for {@code useCase.p1(request)} in Zalo's Drive token getter. */
    public static Object refresh(Object useCase, Object request) throws Throwable {
        Boolean previous = NETWORK_FAILURE.get();
        try {
            NETWORK_FAILURE.set(false);
            return refreshTracked(useCase, request);
        } finally {
            if (previous == null) NETWORK_FAILURE.remove();
            else NETWORK_FAILURE.set(previous);
        }
    }

    private static Object refreshTracked(Object useCase, Object request) throws Throwable {
        Object result = invoke(useCase, request);
        try {
            int state = intField(result, -1);
            boolean failed = state > STATE_OK && state != STATE_NEEDS_USER;
            int retries = 0;
            if (failed && !isMainThread()) {
                for (long delay : RETRY_DELAYS_MS) {
                    // A transport error does not establish that the user's session is invalid.
                    boolean network = retryWithoutReset(state, Boolean.TRUE.equals(NETWORK_FAILURE.get()));
                    Object retryRequest = network ? request : forcedRequest(request, result, state);
                    if (retryRequest == null) {
                        logQuietly("Drive token retry skipped: no email in request (state " + state + ")");
                        break;
                    }
                    ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Drive token refresh failed (state " + state + "), retrying in " + delay + " ms");
                    Thread.sleep(delay);
                    if (network) {
                        Context app = ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG);
                        if (app != null && offline(networkState(app))) {
                            logQuietly("Drive retry deferred while offline");
                            continue;
                        }
                    }
                    NETWORK_FAILURE.set(false);
                    result = invoke(useCase, retryRequest);
                    retries++;
                    state = intField(result, -1);
                    if (state == STATE_OK || state == STATE_NEEDS_USER) break;
                }
            }
            if (failed) logRefreshOutcome(state, retries);
            if (state == STATE_OK) {
                LAST_CONSENT_INTENT.set(null);
                ZaloMicroGSupport.clearPendingAuthAccount();
                cancelConsentNotification();
            } else if (state == STATE_NEEDS_USER) {
                Intent consent = intentField(result);
                if (consent == null) {
                    consent = LAST_CONSENT_INTENT.get();
                }
                if (consent != null) {
                    Context appCtx = ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG);
                    if (ZaloEnv.resumedActivity(appCtx) != null) {
                        scheduleForegroundConsentFallback(appCtx, consent, System.currentTimeMillis());
                    } else {
                        notifyConsentNeeded(consent);
                    }
                }
            } else if (failed) {
                if (retryWithoutReset(state, Boolean.TRUE.equals(NETWORK_FAILURE.get()))) showNetworkHint();
                notifyMicroGStoppedIfNeeded();
            }
        } catch (InterruptedException e) {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Drive token retry interrupted");
            Thread.currentThread().interrupt();
        } catch (RuntimeException | ReflectiveOperationException e) {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Drive token recovery skipped", e);
        }
        return result;
    }

    /** One line after a failed refresh: either recovered by a retry, or still failing plus device context. */
    private static void logRefreshOutcome(int state, int retries) {
        try {
            if (state == STATE_OK) {
                if (retries > 0) ZaxorLog.i(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Drive token recovered after " + retries + " retries");
            } else if (state != STATE_NEEDS_USER) {
                ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Drive token refresh still failing after " + retries + " retries (state " + state + ")"
                    + (isMainThread() ? " [main thread, not retried]" : "") + "; " + deviceContext());
            }
        } catch (Throwable failure) {
            // Diagnostics must never affect the refresh result.
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "refresh outcome diagnostics failed", failure);
        }
    }

    private static void logQuietly(String message) {
        try {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, message);
        } catch (Throwable failure) {
            // Diagnostics must never affect the refresh result.
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "retry diagnostics failed", failure);
        }
    }

    /** Network, background restriction, process importance and microG / Play services state. Never throws. */
    private static String deviceContext() {
        Context context = ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG);
        if (context == null) return "context unavailable";
        StringBuilder out = new StringBuilder();
        out.append("network=").append(networkState(context));
        out.append("; bgRestricted=");
        try {
            ActivityManager manager = context.getSystemService(ActivityManager.class);
            out.append(manager == null || Build.VERSION.SDK_INT < 28 ? "unknown" : manager.isBackgroundRestricted());
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "background restriction unavailable", failure);
            out.append("unknown");
        }
        out.append("; importance=");
        try {
            ActivityManager.RunningAppProcessInfo info = new ActivityManager.RunningAppProcessInfo();
            ActivityManager.getMyMemoryState(info);
            out.append(info.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND_SERVICE
                ? "foreground" : "background").append(" (").append(info.importance).append(')');
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "process importance unavailable", failure);
            out.append("unknown");
        }
        out.append("; microG=").append(packageState(context, MICROG_PACKAGE, false));
        out.append("; microGStopped=").append(stoppedState(context));
        out.append("; gms=").append(packageState(context, GMS_PACKAGE, true));
        return out.toString();
    }

    static boolean offline(String state) {
        return "none".equals(state) || state.startsWith("no-internet,");
    }

    private static String networkState(Context context) {
        try {
            ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
            if (manager == null) return "unknown";
            Network network = manager.getActiveNetwork();
            if (network == null) return "none";
            NetworkCapabilities caps = manager.getNetworkCapabilities(network);
            if (caps == null) return "unknown";
            return (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ? "internet" : "no-internet")
                + (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ? ",validated" : ",unvalidated");
        } catch (SecurityException failure) {
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "network state needs ACCESS_NETWORK_STATE", failure);
            return "no-permission";
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "network state unavailable", failure);
            return "unknown";
        }
    }

    private static String packageState(Context context, String packageName, boolean versionCode) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(packageName, 0);
            ApplicationInfo app = info.applicationInfo;
            String version = versionCode
                ? String.valueOf(Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode)
                : info.versionName;
            return (app == null || app.enabled ? "enabled" : "disabled") + " " + version;
        } catch (PackageManager.NameNotFoundException failure) {
            // An answer, not a failure: the package is not installed.
            ZaxorLog.d(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, packageName + " not installed");
            return "missing";
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "package state of " + packageName + " unavailable", failure);
            return "unknown";
        }
    }

    private static Object invoke(Object useCase, Object request) throws Throwable {
        Method method = refreshMethod;
        if (method == null || method.getDeclaringClass() != useCase.getClass()) {
            method = findRefreshMethod(useCase.getClass());
            refreshMethod = method;
        }
        try {
            return method.invoke(useCase, request);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw e.getCause() != null ? e.getCause() : e;
        }
    }

    private static Method findRefreshMethod(Class<?> type) throws NoSuchMethodException {
        Method found = null;
        for (Method method : type.getDeclaredMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (!Modifier.isStatic(method.getModifiers()) && method.getReturnType() == Object.class
                && params.length == 1 && params[0] == Object.class && !method.isBridge()) {
                if (found != null) throw new NoSuchMethodException("Ambiguous Drive token refresh method");
                found = method;
            }
        }
        if (found == null) throw new NoSuchMethodException("Drive token refresh method");
        found.setAccessible(true);
        return found;
    }

    /** Builds request(token, failedState, email, forceRefresh = true) so Zalo clears the token before refetching. */
    private static Object forcedRequest(Object request, Object result, int failedState)
        throws ReflectiveOperationException {
        String email = null;
        String token = null;
        for (Field field : request.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType() != String.class) continue;
            field.setAccessible(true);
            String value = (String) field.get(request);
            if (value != null && value.indexOf('@') > 0) email = value;
            else token = value;
        }
        if (email == null) return null;
        String resultToken = stringField(result);
        if (resultToken != null && !resultToken.isEmpty()) token = resultToken;
        Constructor<?> constructor = ZaloReflectCache.findConstructor(
            request.getClass(), String.class, int.class, String.class, boolean.class);
        if (constructor == null) return null;
        return constructor.newInstance(token == null ? "" : token, failedState, email, true);
    }

    private static int intField(Object target, int fallback) throws IllegalAccessException {
        Field field = fieldOfType(target, int.class);
        return field == null ? fallback : field.getInt(target);
    }

    private static String stringField(Object target) throws IllegalAccessException {
        Field field = fieldOfType(target, String.class);
        return field == null ? null : (String) field.get(target);
    }

    private static Intent intentField(Object target) throws IllegalAccessException {
        Field field = fieldOfType(target, Intent.class);
        return field == null ? null : (Intent) field.get(target);
    }

    private static Field fieldOfType(Object target, Class<?> type) {
        if (target == null) return null;
        Field found = null;
        for (Field field : target.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType() != type) continue;
            if (found != null) return null;
            found = field;
        }
        if (found != null) found.setAccessible(true);
        return found;
    }

    private static boolean isMainThread() {
        return Looper.myLooper() == Looper.getMainLooper();
    }

    static void notifyConsentNeeded(Intent consent) {
        Context context = ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG);
        if (context == null || consent == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        if (now - prefs.getLong(KEY_LAST_NOTIFIED, 0L) < NOTIFY_INTERVAL_MS) return;

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return;
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.DRIVE_BACKUP_VIA_MICROG, context);
        String title = vietnamese ? "Cần xác nhận lại Google Drive" : "Confirm Google Drive access";
        String text = vietnamese
            ? "microG cần bạn cho phép lại để Zalo tiếp tục sao lưu. Chạm để xác nhận."
            : "microG needs your permission again so Zalo can keep backing up. Tap to confirm.";
        if (postNotification(context, manager, NOTIFICATION_ID, consent, title, text)) {
            prefs.edit().putLong(KEY_LAST_NOTIFIED, now).apply();
        }
    }

    /**
     * The refresh still failed and microG is stopped (the wake bind did not help, e.g. the ROM blocked it):
     * posts a notification that opens microG, which clears the stopped state, so the next backup can run
     * without signing in again. Never throws.
     */
    private static void notifyMicroGStoppedIfNeeded() {
        try {
            Context context = ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG);
            if (context == null || !isStopped(context, MICROG_PACKAGE)) return;
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            long now = System.currentTimeMillis();
            if (now - prefs.getLong(KEY_LAST_STOPPED_NOTIFIED, 0L) < NOTIFY_INTERVAL_MS) return;
            Intent open = context.getPackageManager().getLaunchIntentForPackage(MICROG_PACKAGE);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (open == null || manager == null) return;
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.DRIVE_BACKUP_VIA_MICROG, context);
            String title = vietnamese ? "Sao lưu Google Drive bị gián đoạn" : "Google Drive backup paused";
            String text = vietnamese
                ? "microG đã bị hệ thống dừng nên Zalo không lấy được quyền Drive. Chạm để mở microG, sau đó sao lưu sẽ tự chạy lại."
                : "The system stopped microG, so Zalo cannot get Drive access. Tap to open microG and backups will resume.";
            if (postNotification(context, manager, STOPPED_NOTIFICATION_ID, open, title, text)) {
                prefs.edit().putLong(KEY_LAST_STOPPED_NOTIFIED, now).apply();
                ZaxorLog.i(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Posted microG stopped notification");
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "microG stopped notification failed", failure);
        }
    }

    private static boolean postNotification(Context context, NotificationManager manager, int id, Intent target,
                                            String title, String text) {
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.DRIVE_BACKUP_VIA_MICROG, context);
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID,
                vietnamese ? "Sao lưu Google Drive" : "Google Drive backup",
                NotificationManager.IMPORTANCE_HIGH));
        }
        Intent safeTarget = ZaloMicroGSupport.sanitizeConsentIntent(context, target);
        if (safeTarget == null) return false;
        Intent launch = new Intent(safeTarget).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pending = PendingIntent.getActivity(context, id, launch,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(context.getApplicationInfo().icon)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(new Notification.BigTextStyle().bigText(text))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build();
        try {
            manager.notify(id, notification);
            return true;
        } catch (SecurityException e) {
            ZaxorLog.w(Patch.DRIVE_BACKUP_VIA_MICROG, TAG, "Cannot post Drive notification", e);
            return false;
        }
    }

    private static void cancelConsentNotification() {
        Context context = ZaloEnv.appContext(Patch.DRIVE_BACKUP_VIA_MICROG);
        if (context == null) return;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.cancel(NOTIFICATION_ID);
            manager.cancel(STOPPED_NOTIFICATION_ID);
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove(KEY_LAST_NOTIFIED).remove(KEY_LAST_STOPPED_NOTIFIED).apply();
    }
}
