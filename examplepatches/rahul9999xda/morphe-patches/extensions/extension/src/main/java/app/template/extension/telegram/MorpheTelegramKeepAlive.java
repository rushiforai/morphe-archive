package app.template.extension.telegram;

import android.app.Activity;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Keeps Telegram's own NotificationsService connection alive for Morphe background automation.
 *
 * The separate MorpheForwardingKeepAliveService keeps the host process eligible to run. This
 * bridge promotes Telegram's actual connection service, which is what prevents the Telegram
 * socket from going idle while the screen is locked.
 */
public final class MorpheTelegramKeepAlive {
    private static final String TAG = "MorpheForwarding";
    private static final String IN_FRONT = "app.template.extension.telegram.MORPHE_KEEP_ALIVE_IN_FRONT";
    private static final String TELEGRAM_PREFS = "Notifications";
    private static final String KEEP_ALIVE = "pushService";
    private static final String BACKGROUND_CONNECTION = "pushConnection";
    private static final String OWN_PREFS = "morphe_telegram_background_connection";
    private static final String OWNED = "enabled_by_morphe";
    private static final String CHANNEL_ID = "morphe_telegram_connection";
    private static final int NOTIFICATION_ID = 0x4d525048;
    private static final int REMOTE_MESSAGING = 0x200;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean CALLBACKS_REGISTERED = new AtomicBoolean();
    private static volatile ComponentName waiting;
    private static volatile boolean wasInFront;
    private static volatile boolean writingTelegramPreferences;
    private static volatile SharedPreferences.OnSharedPreferenceChangeListener preferenceListener;

    private MorpheTelegramKeepAlive() { }

    /** Called instead of Telegram's Context.startService for NotificationsService. */
    public static ComponentName start(Context context, Intent intent) {
        if (context == null || intent == null) return null;
        if (!wanted(context, intent.getComponent())) {
            try {
                return context.startService(intent);
            } catch (Throwable error) {
                Log.w(TAG, "Telegram's normal NotificationsService start was refused", error);
                return null;
            }
        }
        intent.putExtra(IN_FRONT, true);
        if (Build.VERSION.SDK_INT < 26) {
            return context.startService(intent);
        }
        try {
            ComponentName started = context.startForegroundService(intent);
            Log.i(TAG, "Telegram NotificationsService requested as remote-messaging foreground service");
            return started;
        } catch (Throwable refused) {
            // Android 12+ can refuse a foreground-service start while the app is backgrounded.
            // Keep Telegram's original start path and retry when a Telegram screen resumes.
            intent.removeExtra(IN_FRONT);
            waiting = intent.getComponent();
            Log.w(TAG, "Android refused Telegram background foreground-service start; will retry on resume", refused);
            try {
                return context.startService(intent);
            } catch (Throwable fallbackError) {
                Log.w(TAG, "Telegram normal service fallback was also refused; retry will occur on next resume", fallbackError);
                return null;
            }
        }
    }

    /** Injected at the start of Telegram NotificationsService.onStartCommand. */
    public static void started(Service service, Intent intent) {
        if (service == null) return;
        try {
            boolean promised = intent != null && intent.getBooleanExtra(IN_FRONT, false);
            boolean enabled = automationEnabled(service) && backgroundConnectionEnabled(service);
            if (promised || (intent == null && enabled)) {
                enterForeground(service, true);
            } else if (wasInFront && !enabled) {
                service.stopForeground(Service.STOP_FOREGROUND_REMOVE);
                wasInFront = false;
                waiting = null;
                Log.i(TAG, "Telegram connection service returned to Telegram's normal background mode");
            }
        } catch (Throwable error) {
            Log.e(TAG, "Could not promote Telegram NotificationsService", error);
        }
    }

    /** Called for every Activity resume so a previously refused start is retried in foreground. */
    public static void telegramShown(Context context) {
        if (waiting == null || context == null || !automationEnabled(context)) return;
        waiting = null;
        Log.i(TAG, "Retrying Telegram background connection after app returned to foreground");
        applyInTelegram(context.getApplicationContext());
    }

    /** Register once on Application so the retry does not depend on opening Morphe Settings. */
    public static void registerActivityCallbacks(Context context) {
        if (context == null || !CALLBACKS_REGISTERED.compareAndSet(false, true)) return;
        Context appContext = context.getApplicationContext();
        if (!(appContext instanceof Application)) {
            CALLBACKS_REGISTERED.set(false);
            return;
        }
        ((Application) appContext).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity activity, android.os.Bundle state) { }
            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityResumed(Activity activity) {
                telegramShown(activity.getApplicationContext());
            }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, android.os.Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
    }

    /** Enables Telegram's own connection only when neither switch has an explicit user value. */
    public static void onAutomationChanged(Context context, boolean enabled) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        if (enabled) {
            registerActivityCallbacks(app);
            enableOwnConnection(app);
        } else {
            waiting = null;
            disableOwnConnection(app);
            // Re-run Telegram's own start method so a service that Morphe promoted can step
            // back out of foreground mode or stop if Morphe restored Telegram's defaults.
            applyInTelegram(app);
        }
    }

    private static void enableOwnConnection(Context context) {
        try {
            SharedPreferences telegram = context.getSharedPreferences(TELEGRAM_PREFS, Context.MODE_PRIVATE);
            registerPreferenceListener(context, telegram);
            if (telegram.contains(KEEP_ALIVE) || telegram.contains(BACKGROUND_CONNECTION)) {
                boolean bothOn = telegram.getBoolean(KEEP_ALIVE, false)
                        && telegram.getBoolean(BACKGROUND_CONNECTION, false);
                if (bothOn) {
                    applyInTelegram(context);
                } else {
                    Log.w(TAG, "Telegram Keep-Alive Service or Background Connection is explicitly disabled; "
                            + "Morphe will respect that Telegram setting");
                }
                return;
            }

            SharedPreferences ours = context.getSharedPreferences(OWN_PREFS, Context.MODE_PRIVATE);
            if (!ours.getBoolean(OWNED, false)) {
                writingTelegramPreferences = true;
                boolean saved;
                try {
                    saved = telegram.edit()
                            .putBoolean(KEEP_ALIVE, true)
                            .putBoolean(BACKGROUND_CONNECTION, true)
                            .commit();
                } finally {
                    writingTelegramPreferences = false;
                }
                if (!saved) {
                    Log.w(TAG, "Could not enable Telegram's own background connection preferences");
                    return;
                }
                ours.edit().putBoolean(OWNED, true).commit();
                Log.i(TAG, "Enabled Telegram Keep-Alive Service and Background Connection for Morphe automation");
            }
            applyInTelegram(context);
        } catch (Throwable error) {
            Log.e(TAG, "Could not enable Telegram's own background connection", error);
        }
    }

    private static void registerPreferenceListener(Context context, SharedPreferences telegram) {
        if (preferenceListener != null) return;
        synchronized (MorpheTelegramKeepAlive.class) {
            if (preferenceListener != null) return;
            final Context app = context.getApplicationContext();
            preferenceListener = (preferences, key) -> {
                if (writingTelegramPreferences) return;
                if (!KEEP_ALIVE.equals(key) && !BACKGROUND_CONNECTION.equals(key)) return;
                app.getSharedPreferences(OWN_PREFS, Context.MODE_PRIVATE)
                        .edit().putBoolean(OWNED, false).apply();
                Log.i(TAG, "Telegram background connection setting was changed by the user; "
                        + "Morphe will leave it unchanged when automation is disabled");
                if (!backgroundConnectionEnabled(app) && wasInFront) {
                    Intent stop = new Intent().setClassName(app, "org.telegram.messenger.NotificationsService");
                    app.stopService(stop);
                    wasInFront = false;
                } else {
                    applyInTelegram(app);
                }
            };
            telegram.registerOnSharedPreferenceChangeListener(preferenceListener);
        }
    }

    /** Restore Telegram defaults only if Morphe enabled both switches and the user did not change them. */
    private static void disableOwnConnection(Context context) {
        try {
            SharedPreferences ours = context.getSharedPreferences(OWN_PREFS, Context.MODE_PRIVATE);
            if (!ours.getBoolean(OWNED, false)) return;
            SharedPreferences telegram = context.getSharedPreferences(TELEGRAM_PREFS, Context.MODE_PRIVATE);
            boolean restored = false;
            if (telegram.getBoolean(KEEP_ALIVE, false)
                    && telegram.getBoolean(BACKGROUND_CONNECTION, false)) {
                writingTelegramPreferences = true;
                try {
                    restored = telegram.edit().remove(KEEP_ALIVE).remove(BACKGROUND_CONNECTION).commit();
                } finally {
                    writingTelegramPreferences = false;
                }
            }
            ours.edit().remove(OWNED).commit();
            if (restored) {
                Intent stop = new Intent().setClassName(context, "org.telegram.messenger.NotificationsService");
                context.stopService(stop);
                wasInFront = false;
                Log.i(TAG, "Restored Telegram's default connection settings and stopped Morphe's background connection");
            }
        } catch (Throwable error) {
            Log.e(TAG, "Could not restore Telegram's original background connection settings", error);
        }
    }

    private static boolean backgroundConnectionEnabled(Context context) {
        try {
            SharedPreferences telegram = context.getSharedPreferences(TELEGRAM_PREFS, Context.MODE_PRIVATE);
            return telegram.getBoolean(KEEP_ALIVE, false)
                    && telegram.getBoolean(BACKGROUND_CONNECTION, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean automationEnabled(Context context) {
        try {
            return new SharedPreferencesForwardingRuleStore(context.getApplicationContext()).isEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Reads the manifest-declared foreground-service types without depending on a
     * framework implementation field name. The public getter is the supported API;
     * field names are only a best-effort fallback for older framework variants.
     */
    private static int readForegroundServiceTypes(ServiceInfo info) throws Exception {
        try {
            Method getter = ServiceInfo.class.getMethod("getForegroundServiceType");
            Object value = getter.invoke(info);
            if (value instanceof Number) return ((Number) value).intValue();
            throw new IllegalStateException("ServiceInfo.getForegroundServiceType() returned a non-numeric value");
        } catch (NoSuchMethodException missingGetter) {
            for (String fieldName : new String[] { "foregroundServiceType", "mForegroundServiceType" }) {
                Class<?> current = info.getClass();
                while (current != null) {
                    try {
                        Field field = current.getDeclaredField(fieldName);
                        field.setAccessible(true);
                        return field.getInt(info);
                    } catch (NoSuchFieldException missingField) {
                        current = current.getSuperclass();
                    }
                }
            }
            throw missingGetter;
        }
    }

    private static boolean wanted(Context context, ComponentName service) {
        if (!automationEnabled(context) || !backgroundConnectionEnabled(context) || service == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT < 34) return true;
        try {
            ServiceInfo info = context.getPackageManager().getServiceInfo(service, 0);
            // Prefer the public framework API. Android 17's framework stores the
            // value in the private mForegroundServiceType field; the old
            // foregroundServiceType field lookup therefore fails with NoSuchFieldException.
            // Resolve the getter reflectively so this extension remains compatible with
            // compile SDK stubs that predate getForegroundServiceType().
            int declaredTypes = readForegroundServiceTypes(info);
            boolean declared = (declaredTypes & REMOTE_MESSAGING) != 0
                    && context.checkSelfPermission("android.permission.FOREGROUND_SERVICE_REMOTE_MESSAGING")
                    == PackageManager.PERMISSION_GRANTED;
            if (!declared) {
                Log.w(TAG, "Telegram NotificationsService is missing the remoteMessaging type or permission"
                        + " (declaredTypes=0x" + Integer.toHexString(declaredTypes) + ")");
            }
            return declared;
        } catch (NoSuchFieldException error) {
            // Old Android framework stubs/runtime do not expose service foreground types.
            // Android 14+ should expose the field; fail closed there rather than starting
            // an invalid foreground service and causing a ForegroundServiceStartNotAllowedException.
            Log.e(TAG, "Could not read Telegram remoteMessaging service declaration", error);
            return false;
        } catch (Throwable error) {
            Log.e(TAG, "Could not verify Telegram remoteMessaging service declaration", error);
            return false;
        }
    }

    private static void enterForeground(Service service, boolean promised) {
        try {
            Notification notification = buildNotification(service);
            if (Build.VERSION.SDK_INT >= 34) {
                service.startForeground(NOTIFICATION_ID, notification, REMOTE_MESSAGING);
            } else {
                service.startForeground(NOTIFICATION_ID, notification);
            }
            wasInFront = true;
            waiting = null;
            Log.i(TAG, "Telegram NotificationsService is holding the background connection in foreground");
        } catch (Throwable error) {
            waiting = new ComponentName(service, service.getClass());
            Log.e(TAG, "Telegram NotificationsService could not enter remoteMessaging foreground mode", error);
            if (!promised) return;
            // Fulfil Android's foreground-start deadline using Telegram's original dataSync
            // declaration, then step back. The next foreground resume will retry remoteMessaging.
            try {
                service.startForeground(NOTIFICATION_ID, buildNotification(service),
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
                service.stopForeground(Service.STOP_FOREGROUND_REMOVE);
                wasInFront = false;
            } catch (Throwable fallbackError) {
                Log.e(TAG, "Could not safely complete Telegram foreground-service start", fallbackError);
            }
        }
    }

    private static Notification buildNotification(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null && manager.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID, "Morphe Telegram background connection", NotificationManager.IMPORTANCE_MIN);
                channel.setDescription("Keeps Telegram connected for enabled Morphe automation");
                channel.setShowBadge(false);
                channel.setSound(null, null);
                channel.enableVibration(false);
                manager.createNotificationChannel(channel);
            }
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL_ID) : new Notification.Builder(context);
        builder.setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle("Morphe message automation")
                .setContentText("Keeping Telegram connected for background automation")
                .setCategory(Notification.CATEGORY_SERVICE)
                .setOngoing(true)
                .setShowWhen(false)
                .setLocalOnly(true);
        return builder.build();
    }

    private static void applyInTelegram(final Context context) {
        if (context == null) return;
        MAIN.post(new Runnable() {
            @Override public void run() {
                ClassLoader loader = context.getClassLoader();
                try {
                    // Telegram 13.4.6: Android ApplicationLoader.s()V, Web ApplicationLoader.w()V.
                    String currentMethod = "org.telegram.messenger.web".equals(context.getPackageName()) ? "w" : "s";
                    boolean invoked = invokeStaticNoArgs(loader, "org.telegram.messenger.a", currentMethod);
                    if (!invoked) Log.w(TAG, "Telegram startPushService method was not found");
                } catch (Throwable error) {
                    Log.e(TAG, "Could not apply Telegram's Keep-Alive Service setting", error);
                }

                try {
                    if (!automationEnabled(context)) return;
                    SharedPreferences telegram = context.getSharedPreferences(TELEGRAM_PREFS, Context.MODE_PRIVATE);
                    if (!telegram.getBoolean(KEEP_ALIVE, false)
                            || !telegram.getBoolean(BACKGROUND_CONNECTION, false)) return;
                    boolean web = "org.telegram.messenger.web".equals(context.getPackageName());
                    Class<?> userConfig = Class.forName(web ? "e7c" : "a6c", false, loader);
                    Field selectedAccount = findField(userConfig, "t0");
                    if (selectedAccount == null) {
                        throw new NoSuchFieldException("Telegram 13.4.6 UserConfig.t0");
                    }
                    selectedAccount.setAccessible(true);
                    int account = selectedAccount.getInt(null);
                    Class<?> connections = Class.forName("org.telegram.tgnet.ConnectionsManager", false, loader);
                    Method getInstance = connections.getMethod("getInstance", int.class);
                    Object manager = getInstance.invoke(null, account);
                    if (manager == null) return;
                    // Match Telegram/Hush's actual instance API: getInstance(account).setPushConnectionEnabled(true).
                    Method setPushConnectionEnabled = manager.getClass()
                            .getMethod("setPushConnectionEnabled", boolean.class);
                    setPushConnectionEnabled.invoke(manager, true);
                    Log.i(TAG, "Enabled Telegram ConnectionsManager push connection for Morphe automation");
                } catch (Throwable error) {
                    Log.w(TAG, "Telegram push connection could not be enabled; the saved preferences apply on next start", error);
                }
            }
        });
    }

    private static boolean invokeStaticNoArgs(ClassLoader loader, String className, String methodName) {
        try {
            Class<?> type = Class.forName(className, false, loader);
            Method method = type.getDeclaredMethod(methodName);
            method.setAccessible(true);
            method.invoke(null);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null) {
            try { return current.getDeclaredField(name); }
            catch (NoSuchFieldException ignored) { current = current.getSuperclass(); }
        }
        return null;
    }
}
