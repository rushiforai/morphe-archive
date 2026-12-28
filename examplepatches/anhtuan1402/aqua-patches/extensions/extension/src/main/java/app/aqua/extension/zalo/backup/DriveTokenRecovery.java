package app.aqua.extension.zalo.backup;

import android.accounts.Account;
import android.annotation.SuppressLint;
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
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.aqua.extension.zalo.shared.ZaloEnv;

/**
 * Recovers background Google Drive OAuth token refreshes under microG:
 * - retries transient failures with a forced refresh off the main thread;
 * - posts a notification to open microG's consent screen when user action is needed;
 * - wakes microG before getToken if the system force-stopped it.
 */
@SuppressWarnings("unused")
public final class DriveTokenRecovery {
    private static final String TAG = "AquaDriveRecovery";
    private static final int STATE_OK = 0;
    private static final int STATE_NEEDS_USER = 2;
    private static final long[] RETRY_DELAYS_MS = {2_000L, 6_000L};
    private static final String CHANNEL_ID = "aqua_drive_auth";
    private static final int NOTIFICATION_ID = 0x5a50_4401;
    private static final int STOPPED_NOTIFICATION_ID = NOTIFICATION_ID + 1;
    private static final String PREFS = "aqua_drive_auth";
    private static final String KEY_LAST_NOTIFIED = "last_notified";
    private static final String KEY_LAST_STOPPED_NOTIFIED = "last_stopped_notified";
    // Built at runtime so D8 cannot fold the literal and the patch's GoogleAuthTokenService fingerprint never matches.
    private static final String GET_TOKEN_SERVICE =
        android.text.TextUtils.join(".", new String[]{"com.google.android.gms.auth", "GetToken"});
    private static final long WAKE_TIMEOUT_MS = 5_000L;
    private static final long NOTIFY_INTERVAL_MS = 6 * 60 * 60 * 1000L;

    private static volatile Method refreshMethod;
    private static volatile Method getTokenMethod;

    private DriveTokenRecovery() { }

    /** Replaced by DriveBackupMicroGPatch with Zalo's bundled GoogleAuthUtil class name. */
    static String googleAuthUtilClass() {
        return null;
    }

    /** Replaced by DriveBackupMicroGPatch with the GoogleAuthUtil getToken method name. */
    static String googleAuthGetTokenMethod() {
        return null;
    }

    public static String getToken(Context context, Account account, String scope) throws Throwable {
        return callGetToken(
            context,
            new Object[]{context, account, scope},
            Context.class,
            Account.class,
            String.class
        );
    }

    public static String getToken(Context context, Account account, String scope, Bundle extras) throws Throwable {
        return callGetToken(
            context,
            new Object[]{context, account, scope, extras},
            Context.class,
            Account.class,
            String.class,
            Bundle.class
        );
    }

    private static String callGetToken(Context context, Object[] args, Class<?>... types) throws Throwable {
        Method method = getTokenMethod;
        if (method == null || method.getParameterTypes().length != types.length) {
            String owner = googleAuthUtilClass();
            String name = googleAuthGetTokenMethod();
            if (owner == null || name == null) {
                throw new ClassNotFoundException("GoogleAuthUtil not baked by the patch");
            }
            method = Class.forName(owner, false, DriveTokenRecovery.class.getClassLoader())
                .getDeclaredMethod(name, types);
            method.setAccessible(true);
            getTokenMethod = method;
        }
        wakeMicroGIfStopped(context);
        try {
            return (String) method.invoke(null, args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            Log.w(TAG, "Drive getToken failed: " + cause.getClass().getSimpleName());
            throw cause;
        }
    }

    private static void wakeMicroGIfStopped(Context context) {
        try {
            if (context == null || isMainThread()) return;
            String provider = ZaloMicroGSupport.availablePackage(context);
            if (provider == null || !isStopped(context, provider)) return;
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            CountDownLatch connected = new CountDownLatch(1);
            ServiceConnection connection = new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder service) {
                    connected.countDown();
                }

                @Override
                public void onServiceDisconnected(ComponentName name) { }

                @Override
                public void onBindingDied(ComponentName name) {
                    connected.countDown();
                }

                @Override
                public void onNullBinding(ComponentName name) {
                    connected.countDown();
                }
            };
            Intent intent = new Intent().setComponent(new ComponentName(provider, GET_TOKEN_SERVICE));
            try {
                boolean bound = app.bindService(intent, connection, Context.BIND_AUTO_CREATE);
                if (bound) connected.await(WAKE_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (SecurityException e) {
                Log.w(TAG, "microG wake bind refused", e);
            } finally {
                try {
                    app.unbindService(connection);
                } catch (IllegalArgumentException ignored) {
                    // Nothing to unbind.
                }
            }
        } catch (Throwable failure) {
            Log.w(TAG, "microG wake failed", failure);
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

    public static Object refresh(Object useCase, Object request) throws Throwable {
        Context context = ZaloMicroGSupport.context();
        String provider = ZaloMicroGSupport.availablePackage(context);
        Object result;
        try {
            result = invoke(useCase, request);
        } catch (Throwable failure) {
            DriveConnection.record(context, provider, DriveConnection.ERROR);
            throw failure;
        }
        try {
            int state = intField(result, -1);
            boolean failed = state > STATE_OK && state != STATE_NEEDS_USER;
            if (failed && provider != null && !isMainThread()) {
                for (long delay : RETRY_DELAYS_MS) {
                    Object retryRequest = forcedRequest(request, result, state);
                    if (retryRequest == null) break;
                    if (!DriveConnection.waitForRetry(context, delay)) break;
                    // Never reuse a pending request with a different microG installation.
                    if (!provider.equals(ZaloMicroGSupport.availablePackage(context))) break;
                    try {
                        result = invoke(useCase, retryRequest);
                    } catch (Throwable failure) {
                        DriveConnection.record(context, provider, DriveConnection.ERROR);
                        throw failure;
                    }
                    state = intField(result, -1);
                    if (state == STATE_OK || state == STATE_NEEDS_USER) break;
                }
            }
            DriveConnection.record(context, provider, state == STATE_OK ? DriveConnection.OK
                : state == STATE_NEEDS_USER ? DriveConnection.CONSENT : DriveConnection.ERROR);
            if (state == STATE_OK) {
                cancelConsentNotification();
            } else if (state == STATE_NEEDS_USER) {
                notifyConsentNeeded(intentField(result));
            } else if (failed) {
                notifyMicroGStoppedIfNeeded();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException | ReflectiveOperationException e) {
            DriveConnection.record(context, provider, DriveConnection.ERROR);
            Log.w(TAG, "Drive token recovery skipped", e);
        }
        return result;
    }

    private static Object invoke(Object useCase, Object request) throws Throwable {
        Method method = refreshMethod;
        if (method == null || method.getDeclaringClass() != useCase.getClass()) {
            method = findRefreshMethod(useCase.getClass());
            refreshMethod = method;
        }
        try {
            return method.invoke(useCase, request);
        } catch (InvocationTargetException e) {
            throw e.getCause() != null ? e.getCause() : e;
        }
    }

    private static Method findRefreshMethod(Class<?> type) throws NoSuchMethodException {
        Method found = null;
        for (Method method : type.getDeclaredMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (!Modifier.isStatic(method.getModifiers())
                && method.getReturnType() == Object.class
                && params.length == 1
                && params[0] == Object.class
                && !method.isBridge()) {
                if (found != null) throw new NoSuchMethodException("Ambiguous Drive token refresh method");
                found = method;
            }
        }
        if (found == null) throw new NoSuchMethodException("Drive token refresh method");
        found.setAccessible(true);
        return found;
    }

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
        Context context = ZaloEnv.appContext();
        if (context == null || consent == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        if (now - prefs.getLong(KEY_LAST_NOTIFIED, 0L) < NOTIFY_INTERVAL_MS) return;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return;
        boolean vietnamese = ZaloEnv.isVietnamese(context);
        String title = vietnamese ? "Cần xác nhận lại Google Drive" : "Confirm Google Drive access";
        String text = vietnamese
            ? "microG cần bạn cho phép lại để Zalo tiếp tục sao lưu. Chạm để xác nhận."
            : "microG needs your permission again so Zalo can keep backing up. Tap to confirm.";
        if (postNotification(context, manager, NOTIFICATION_ID, consent, title, text)) {
            prefs.edit().putLong(KEY_LAST_NOTIFIED, now).apply();
        }
    }

    private static void notifyMicroGStoppedIfNeeded() {
        try {
            Context context = ZaloEnv.appContext();
            if (context == null) return;
            String provider = ZaloMicroGSupport.availablePackage(context);
            if (provider == null || !isStopped(context, provider)) return;
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            long now = System.currentTimeMillis();
            if (now - prefs.getLong(KEY_LAST_STOPPED_NOTIFIED, 0L) < NOTIFY_INTERVAL_MS) return;
            Intent open = context.getPackageManager().getLaunchIntentForPackage(provider);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (open == null || manager == null) return;
            boolean vietnamese = ZaloEnv.isVietnamese(context);
            String title = vietnamese ? "Sao lưu Google Drive bị gián đoạn" : "Google Drive backup paused";
            String text = vietnamese
                ? "microG đã bị hệ thống dừng nên Zalo không lấy được quyền Drive. Chạm để mở microG, sau đó sao lưu sẽ tự chạy lại."
                : "The system stopped microG, so Zalo cannot get Drive access. Tap to open microG and backups will resume.";
            if (postNotification(context, manager, STOPPED_NOTIFICATION_ID, open, title, text)) {
                prefs.edit().putLong(KEY_LAST_STOPPED_NOTIFIED, now).apply();
            }
        } catch (Throwable failure) {
            Log.w(TAG, "microG stopped notification failed", failure);
        }
    }

    @SuppressWarnings("deprecation")
    @SuppressLint("NotificationPermission")
    private static boolean postNotification(Context context, NotificationManager manager, int id,
                                            Intent target, String title, String text) {
        boolean vietnamese = ZaloEnv.isVietnamese(context);
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                manager.createNotificationChannel(new NotificationChannel(
                    CHANNEL_ID,
                    vietnamese ? "Sao lưu Google Drive" : "Google Drive backup",
                    NotificationManager.IMPORTANCE_DEFAULT
                ));
            }
            builder = new Notification.Builder(context, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(context);
        }
        Intent launch = new Intent(target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pending = PendingIntent.getActivity(
            context, id, launch, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        Notification notification = builder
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
            Log.w(TAG, "Cannot post Drive notification", e);
            return false;
        }
    }

    private static void cancelConsentNotification() {
        Context context = ZaloEnv.appContext();
        if (context == null) return;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.cancel(NOTIFICATION_ID);
            manager.cancel(STOPPED_NOTIFICATION_ID);
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove(KEY_LAST_NOTIFIED)
            .remove(KEY_LAST_STOPPED_NOTIFIED)
            .apply();
    }
}
