package app.template.extension.zalo.backup;

import android.accounts.Account;
import android.accounts.AccountManager;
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
import android.os.SystemClock;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Wraps Zalo's Drive token refresh (the use case that fetches the drive.appdata token for backups).
 *
 * <p>Zalo's token states: 0 = OK, 1 = network error, 2 = user action needed (microG asks for consent),
 * 3 = Google auth error, 4 = other error. Under microG the background refresh sometimes fails, and Zalo
 * then needs the user to sign in to the Drive account again. This class:
 * <ul>
 *   <li>retries states 1, 3 and 4 with a forced refresh (token cleared and fetched again), off the main thread;</li>
 *   <li>for state 2, posts a notification that opens microG's consent screen directly;</li>
 *   <li>wakes microG before each getToken when it is in the stopped state (see {@link #wakeMicroGIfStopped});</li>
 *   <li>when the ROM refuses Zalo's bind to microG while Zalo is in the background, asks microG for the token
 *       through AccountManager, where the system does the binding;</li>
 *   <li>refreshes a token that still failed once Zalo is opened (see {@link #onResumed});</li>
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
    private static final String CHANNEL_ID = "nezumi_drive_auth";
    private static final int NOTIFICATION_ID = 0x4e5a_4401;
    private static final String PREFS = "nezumi_drive_auth";
    private static final String KEY_LAST_NOTIFIED = "last_notified";
    private static final String KEY_LAST_STOPPED_NOTIFIED = "last_stopped_notified";
    private static final int STOPPED_NOTIFICATION_ID = NOTIFICATION_ID + 1;
    /**
     * Service GoogleAuthUtil's legacy token path binds; the patch points its ComponentName at microG. Joined at
     * runtime: a string literal would make the patch's GoogleAuthTokenService fingerprint match this class too.
     */
    private static final String GET_TOKEN_SERVICE = String.join(".", "com.google.android.gms.auth", "GetToken");
    private static final long WAKE_TIMEOUT_MS = 5_000L;
    private static final long ACCOUNT_MANAGER_TIMEOUT_MS = 30_000L;
    private static final String KEY_REFRESH_PENDING = "refresh_pending";
    private static final long FOREGROUND_RETRY_INTERVAL_MS = 60_000L;
    private static final long NOTIFY_INTERVAL_MS = 6 * 60 * 60 * 1000L;

    private static final String GMS_PACKAGE = "com.google.android.gms";

    private static volatile Method refreshMethod;
    private static volatile Method getTokenMethod;
    private static volatile Method gmsPathMethod;
    /** Main thread only. */
    private static long lastForegroundRetry;

    private DriveTokenRecovery() { }

    /** Replaced by the Drive patch with the Java name of Zalo's bundled GoogleAuthUtil class. */
    static String googleAuthUtilClass() {
        return null;
    }

    /** Whether this build has the Drive patch, which bakes the name above. */
    public static boolean isPatched() {
        return googleAuthUtilClass() != null;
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

    /** Replaced by the Drive patch with the class whose static method returns Zalo's Drive token repository. */
    static String tokenRepositoryHolderClass() {
        return null;
    }

    /** Replaced by the Drive patch with the name of that static method. */
    static String tokenRepositoryHolderMethod() {
        return null;
    }

    /** Replaced by the Drive patch with the name of the repository's (forceRefresh: Z)String token getter. */
    static String tokenGetterMethod() {
        return null;
    }

    /**
     * Replacement for GoogleAuthUtil.clearToken in Zalo's Drive token refresher. microG's own clearToken only makes
     * this call; making it here needs no bind, which a ROM may refuse while Zalo is in the background.
     */
    public static void clearToken(Context context, String token) {
        AccountManager.get(context).invalidateAuthToken(MicroG.accountType(), token);
    }

    /**
     * Zalo came to the foreground: refresh a token whose last refresh failed. Zalo stores the failure and stops
     * media backup until a refresh succeeds or the user signs in again. The flag is saved because Zalo's process
     * is often gone by the time the user opens it. Never throws.
     */
    public static void onResumed(Context context) {
        try {
            if (!isPatched()) return;
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            if (!prefs.getBoolean(KEY_REFRESH_PENDING, false)) return;
            long now = SystemClock.elapsedRealtime();
            if (lastForegroundRetry != 0 && now - lastForegroundRetry < FOREGROUND_RETRY_INTERVAL_MS) return;
            lastForegroundRetry = now;
            new Thread(DriveTokenRecovery::refreshStoredToken, "nezumi-drive-token").start();
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "foreground token refresh not started", failure);
        }
    }

    /** Calls Zalo's token getter, which refreshes through {@link #refresh} and stores the new token and state. */
    private static void refreshStoredToken() {
        try {
            Method holder = Class.forName(tokenRepositoryHolderClass(), true, DriveTokenRecovery.class.getClassLoader())
                .getDeclaredMethod(tokenRepositoryHolderMethod());
            holder.setAccessible(true);
            Object repository = holder.invoke(null);
            Method getter = repository.getClass().getDeclaredMethod(tokenGetterMethod(), boolean.class);
            getter.setAccessible(true);
            NezumiLog.i(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "Zalo opened, refreshing the Drive token that failed");
            getter.invoke(repository, false);
        } catch (Throwable failure) {
            NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "foreground token refresh failed", failure);
        }
    }

    private static void setRefreshPending(boolean pending) {
        Context context = ZaloEnv.appContext(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG);
        if (context == null) return;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_REFRESH_PENDING, pending).apply();
    }

    /** GoogleAuthUtil's error when bindService returned false, as opposed to a network or account error. */
    static boolean isBindRefused(Throwable failure) {
        return failure instanceof IOException && "Could not bind to service.".equals(failure.getMessage());
    }

    /**
     * Asks microG for the token through AccountManager. The system binds microG's authenticator, so a ROM that
     * refuses a background Zalo's own bind does not get in the way. Null when that gave no token either.
     */
    private static String tokenFromAccountManager(Context context, Account account, String scope) {
        try {
            Bundle result = AccountManager.get(context)
                .getAuthToken(account, scope, null, false, null, null)
                .getResult(ACCOUNT_MANAGER_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            String token = result.getString(AccountManager.KEY_AUTHTOKEN);
            boolean found = token != null && !token.isEmpty();
            NezumiLog.i(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "Drive token through AccountManager: "
                + (found ? "ok" : result.containsKey(AccountManager.KEY_INTENT) ? "needs consent" : "none"));
            return found ? token : null;
        } catch (Exception failure) {
            NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "Drive token through AccountManager failed", failure);
            return null;
        }
    }

    /**
     * Replacement for the GoogleAuthUtil getToken(Context, Account, String) calls in Zalo's Drive token
     * refresher. Calls the original; when its bind to microG is refused, tries AccountManager. Any other exception
     * is logged, because Zalo swallows it, and rethrown unchanged, so Zalo maps it to the same state as before.
     */
    public static String getToken(Context context, Account account, String scope) throws Throwable {
        return callGetToken(context, account, scope, new Object[] {context, account, scope},
            Context.class, Account.class, String.class);
    }

    /** Same as {@link #getToken(Context, Account, String)} for the getToken(Context, Account, String, Bundle) overload. */
    public static String getToken(Context context, Account account, String scope, Bundle extras) throws Throwable {
        return callGetToken(context, account, scope, new Object[] {context, account, scope, extras},
            Context.class, Account.class, String.class, Bundle.class);
    }

    private static String callGetToken(Context context, Account account, String scope, Object[] args, Class<?>... types)
        throws Throwable {
        Method method = getTokenMethod;
        if (method == null || method.getParameterTypes().length != types.length) {
            try {
                String owner = googleAuthUtilClass();
                String name = googleAuthGetTokenMethod();
                if (owner == null || name == null) throw new ClassNotFoundException("GoogleAuthUtil not baked by the patch");
                method = Class.forName(owner, false, DriveTokenRecovery.class.getClassLoader())
                    .getDeclaredMethod(name, types);
                method.setAccessible(true);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "GoogleAuthUtil getToken not found", failure);
                throw failure;
            }
            getTokenMethod = method;
        }
        wakeMicroGIfStopped(context);
        try {
            return (String) method.invoke(null, args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            logTokenFailure(context, account, cause);
            String token = isBindRefused(cause) ? tokenFromAccountManager(context, account, scope) : null;
            if (token != null) return token;
            throw cause;
        }
    }

    /**
     * GoogleAuthUtil's ConnectionTracker returns false without calling bindService when the target package has
     * {@link ApplicationInfo#FLAG_STOPPED} (it assumes Play services is never stopped), which surfaces as
     * "Could not bind to service." and Zalo state 4. microG is stopped whenever the system or a battery cleaner
     * force-stops it, so a background refresh fails until the user opens microG (e.g. by signing in again).
     * An explicit bindService from this app clears the stopped state, after which GoogleAuthUtil binds normally.
     * Never throws.
     */
    private static void wakeMicroGIfStopped(Context context) {
        try {
            if (context == null || isMainThread() || !isStopped(context, MicroG.packageName())) return;
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            CountDownLatch connected = new CountDownLatch(1);
            ServiceConnection connection = new ServiceConnection() {
                @Override public void onServiceConnected(ComponentName name, IBinder service) { connected.countDown(); }
                @Override public void onServiceDisconnected(ComponentName name) { }
                @Override public void onBindingDied(ComponentName name) { connected.countDown(); }
                @Override public void onNullBinding(ComponentName name) { connected.countDown(); }
            };
            Intent intent = new Intent().setComponent(new ComponentName(MicroG.packageName(), GET_TOKEN_SERVICE));
            boolean bound = false;
            boolean connectedInTime = false;
            try {
                bound = app.bindService(intent, connection, Context.BIND_AUTO_CREATE);
                if (bound) connectedInTime = connected.await(WAKE_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (SecurityException e) {
                NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "microG wake bind refused", e);
            } finally {
                try {
                    app.unbindService(connection);
                } catch (IllegalArgumentException notBound) {
                    // bindService failed, nothing to unbind.
                }
            }
            boolean stillStopped = isStopped(context, MicroG.packageName());
            String message = "microG was stopped before Drive getToken; wake bind=" + bound
                + ", connected=" + connectedInTime + ", stopped now=" + stillStopped;
            if (stillStopped) NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, message);
            else NezumiLog.i(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, message);
        } catch (Throwable failure) {
            // Waking microG is best effort; getToken still runs and reports its own failure.
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "microG wake failed", failure);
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
            return context == null ? "unknown" : String.valueOf(isStopped(context, MicroG.packageName()));
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "microG stopped state unavailable", failure);
            return "unknown";
        }
    }

    /** Logs why getToken failed without the token or the account e-mail. Never throws. */
    private static void logTokenFailure(Context context, Account account, Throwable failure) {
        try {
            StringBuilder message = new StringBuilder("Drive getToken failed: ").append(describe(failure));
            Throwable cause = failure.getCause();
            if (cause != null && cause != failure) message.append(" (cause ").append(describe(cause)).append(')');
            message.append("; path=").append(tokenPath(context));
            message.append("; microGStopped=").append(stoppedState(context));
            if (account == null) {
                message.append("; account=null");
            } else {
                message.append("; accountType=").append(account.type)
                    .append(MicroG.accountType().equals(account.type) ? " (expected)" : " (UNEXPECTED, want "
                        + MicroG.accountType() + ")")
                    .append("; email=").append(account.name == null || account.name.isEmpty() ? "missing" : "present");
            }
            if (isUserRecoverable(failure)) {
                NezumiLog.i(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, message.toString());
            } else {
                NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, message.toString(), failure);
            }
        } catch (Throwable diagnostics) {
            // Diagnostics must never change how Zalo handles the failure.
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "token failure diagnostics failed", diagnostics);
        }
    }

    private static String describe(Throwable failure) {
        return failure.getClass().getSimpleName() + ": " + failure.getMessage();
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
                method = Class.forName(owner, false, DriveTokenRecovery.class.getClassLoader())
                    .getDeclaredMethod(name, Context.class);
                if (!Modifier.isStatic(method.getModifiers()) || method.getReturnType() != boolean.class) return "unknown";
                method.setAccessible(true);
                gmsPathMethod = method;
            }
            return Boolean.TRUE.equals(method.invoke(null, context)) ? "gms-api" : "legacy-bind";
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "token path check unavailable", failure);
            return "unknown";
        }
    }

    /** Replacement for {@code useCase.p1(request)} in Zalo's Drive token getter. */
    public static Object refresh(Object useCase, Object request) throws Throwable {
        Object result = invoke(useCase, request);
        try {
            int state = intField(result, -1);
            boolean failed = state > STATE_OK && state != STATE_NEEDS_USER;
            int retries = 0;
            if (failed && !isMainThread()) {
                for (long delay : RETRY_DELAYS_MS) {
                    Object retryRequest = forcedRequest(request, result, state);
                    if (retryRequest == null) {
                        logQuietly("Drive token retry skipped: no email in request (state " + state + ")");
                        break;
                    }
                    NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "Drive token refresh failed (state " + state + "), retrying in " + delay + " ms");
                    Thread.sleep(delay);
                    result = invoke(useCase, retryRequest);
                    retries++;
                    state = intField(result, -1);
                    if (state == STATE_OK || state == STATE_NEEDS_USER) break;
                }
            }
            if (failed) logRefreshOutcome(state, retries);
            setRefreshPending(state > STATE_OK && state != STATE_NEEDS_USER);
            if (state == STATE_OK) {
                cancelConsentNotification();
            } else if (state == STATE_NEEDS_USER) {
                notifyConsentNeeded(intentField(result));
            } else if (failed) {
                notifyMicroGStoppedIfNeeded();
            }
        } catch (InterruptedException e) {
            NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "Drive token retry interrupted");
            Thread.currentThread().interrupt();
        } catch (RuntimeException | ReflectiveOperationException e) {
            NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "Drive token recovery skipped", e);
        }
        return result;
    }

    /** One line after a failed refresh: either recovered by a retry, or still failing plus device context. */
    private static void logRefreshOutcome(int state, int retries) {
        try {
            if (state == STATE_OK) {
                if (retries > 0) NezumiLog.i(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "Drive token recovered after " + retries + " retries");
            } else if (state != STATE_NEEDS_USER) {
                NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "Drive token refresh still failing after " + retries + " retries (state " + state + ")"
                    + (isMainThread() ? " [main thread, not retried]" : "") + "; " + deviceContext());
            }
        } catch (Throwable failure) {
            // Diagnostics must never affect the refresh result.
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "refresh outcome diagnostics failed", failure);
        }
    }

    private static void logQuietly(String message) {
        try {
            NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, message);
        } catch (Throwable failure) {
            // Diagnostics must never affect the refresh result.
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "retry diagnostics failed", failure);
        }
    }

    /** Network, background restriction, process importance and microG / Play services state. Never throws. */
    private static String deviceContext() {
        Context context = ZaloEnv.appContext(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG);
        if (context == null) return "context unavailable";
        StringBuilder out = new StringBuilder();
        out.append("network=").append(networkState(context));
        out.append("; bgRestricted=");
        try {
            ActivityManager manager = context.getSystemService(ActivityManager.class);
            out.append(manager == null || Build.VERSION.SDK_INT < 28 ? "unknown" : manager.isBackgroundRestricted());
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "background restriction unavailable", failure);
            out.append("unknown");
        }
        out.append("; importance=");
        try {
            ActivityManager.RunningAppProcessInfo info = new ActivityManager.RunningAppProcessInfo();
            ActivityManager.getMyMemoryState(info);
            out.append(info.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND_SERVICE
                ? "foreground" : "background").append(" (").append(info.importance).append(')');
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "process importance unavailable", failure);
            out.append("unknown");
        }
        out.append("; microG=").append(packageState(context, MicroG.packageName(), false));
        out.append("; microGStopped=").append(stoppedState(context));
        out.append("; gms=").append(packageState(context, GMS_PACKAGE, true));
        return out.toString();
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
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "network state needs ACCESS_NETWORK_STATE", failure);
            return "no-permission";
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "network state unavailable", failure);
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
            NezumiLog.d(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, packageName + " not installed");
            return "missing";
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "package state of " + packageName + " unavailable", failure);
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
        Constructor<?> constructor = request.getClass()
            .getDeclaredConstructor(String.class, int.class, String.class, boolean.class);
        constructor.setAccessible(true);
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

    private static void notifyConsentNeeded(Intent consent) {
        Context context = ZaloEnv.appContext(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG);
        if (context == null || consent == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        if (now - prefs.getLong(KEY_LAST_NOTIFIED, 0L) < NOTIFY_INTERVAL_MS) return;

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return;
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, context);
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
            Context context = ZaloEnv.appContext(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG);
            if (context == null || !isStopped(context, MicroG.packageName())) return;
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            long now = System.currentTimeMillis();
            if (now - prefs.getLong(KEY_LAST_STOPPED_NOTIFIED, 0L) < NOTIFY_INTERVAL_MS) return;
            Intent open = context.getPackageManager().getLaunchIntentForPackage(MicroG.packageName());
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (open == null || manager == null) return;
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, context);
            String title = vietnamese ? "Sao lưu Google Drive bị gián đoạn" : "Google Drive backup paused";
            String text = vietnamese
                ? "microG đã bị hệ thống dừng nên Zalo không lấy được quyền Drive. Chạm để mở microG, sau đó sao lưu sẽ tự chạy lại."
                : "The system stopped microG, so Zalo cannot get Drive access. Tap to open microG and backups will resume.";
            if (postNotification(context, manager, STOPPED_NOTIFICATION_ID, open, title, text)) {
                prefs.edit().putLong(KEY_LAST_STOPPED_NOTIFIED, now).apply();
                NezumiLog.i(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "Posted microG stopped notification");
            }
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "microG stopped notification failed", failure);
        }
    }

    private static boolean postNotification(Context context, NotificationManager manager, int id, Intent target,
                                            String title, String text) {
        if (Build.VERSION.SDK_INT < 26) return false;
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, context);
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID,
                vietnamese ? "Sao lưu Google Drive" : "Google Drive backup",
                NotificationManager.IMPORTANCE_DEFAULT));
        }
        Intent launch = new Intent(target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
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
            NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "Cannot post Drive notification", e);
            return false;
        }
    }

    private static void cancelConsentNotification() {
        Context context = ZaloEnv.appContext(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG);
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
