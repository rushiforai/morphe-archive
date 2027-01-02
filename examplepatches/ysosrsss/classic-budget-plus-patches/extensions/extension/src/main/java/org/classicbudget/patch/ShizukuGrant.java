package org.classicbudget.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import rikka.shizuku.Shizuku;

/**
 * One-tap "let Plus read notifications Android hides" through Shizuku: runs the same appops command as adb, with
 * the shell identity Shizuku already has. Without Shizuku the user still gets the adb command.
 */
final class ShizukuGrant {
    private static final int REQUEST = 4107;
    private static final int NOTIFICATION = 4108;
    private static final long DAY = 24L * 60 * 60 * 1000;

    /**
     * Android hid a notification from an app with a Plus profile: remembered for the banner in To review, and told
     * once a day at most with a notification of Plus (a payment that does not arrive is otherwise noticed days later).
     */
    static void hiddenSeen(Context context, String pkg) {
        if (!Boolean.FALSE.equals(NotificationFields.sensitiveAllowed(context))) return;
        SharedPreferences prefs = MerchantStore.prefs(context);
        long now = System.currentTimeMillis();
        String app = label(context, pkg);
        boolean tell = now - prefs.getLong("hidden_told", 0) > DAY;
        prefs.edit().putLong("hidden_time", now).putString("hidden_app", app).putLong("hidden_told", tell ? now : prefs.getLong("hidden_told", 0)).apply();
        if (!tell) return;
        Intent open = new Intent(context, NotificationReviewActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent content = PendingIntent.getActivity(context, NOTIFICATION, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String text = tr("Android hid the content from Plus (it took it for a one-time code). Tap to let Plus read such notifications.",
            "Android ukrył treść przed Plusem (wziął ją za kod jednorazowy). Dotknij, żeby Plus mógł czytać takie powiadomienia.");
        Notification notification = new Notification.Builder(context)
            .setSmallIcon(PlusUi.statusIcon(context))
            .setContentTitle(tr("Payment from ", "Płatność z ") + app + tr(" not read", " nieodczytana"))
            .setContentText(text)
            .setStyle(new Notification.BigTextStyle().bigText(text))
            .setContentIntent(content)
            .setAutoCancel(true)
            .build();
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.notify(NOTIFICATION, notification);
    }

    /** App whose notification Android hid, while Plus still may not read such notifications; null otherwise. */
    static String hiddenPending(Context context) {
        if (!Boolean.FALSE.equals(NotificationFields.sensitiveAllowed(context))) return null;
        SharedPreferences prefs = MerchantStore.prefs(context);
        return prefs.getLong("hidden_time", 0) == 0 ? null : prefs.getString("hidden_app", "?");
    }

    private static String label(Context context, String pkg) {
        try {
            return String.valueOf(context.getPackageManager().getApplicationLabel(context.getPackageManager().getApplicationInfo(pkg, 0)));
        } catch (Exception e) {
            return pkg;
        }
    }

    private ShizukuGrant() {}

    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }

    /** What Plus asks Shizuku to do: shell commands, how to check they worked, what to say, and the adb fallback. */
    static final class Action {
        final String[][] commands;
        final java.util.concurrent.Callable<Boolean> worked;
        final String done, fallback;

        Action(String[][] commands, java.util.concurrent.Callable<Boolean> worked, String done, String fallback) {
            this.commands = commands;
            this.worked = worked;
            this.done = done;
            this.fallback = fallback;
        }
    }

    private static String user() { return String.valueOf(android.os.Process.myUid() / 100000); }

    private static String listener(Context context) { return new ComponentName(context, AlertProfileListener.class).flattenToString(); }

    /** Android decides whether a listener is trusted when it binds: reconnect it instead of force-stopping Plus. */
    private static String[][] withRebind(Context context, String[] first) {
        return new String[][] {first, {"cmd", "notification", "disallow_listener", listener(context), user()},
            {"cmd", "notification", "allow_listener", listener(context), user()}};
    }

    static Action allowHidden(Context context) {
        return new Action(withRebind(context, new String[] {"cmd", "appops", "set", "--user", user(), context.getPackageName(), "RECEIVE_SENSITIVE_NOTIFICATIONS", "allow"}),
            () -> Boolean.TRUE.equals(NotificationFields.sensitiveAllowed(context)),
            tr("Plus now reads notifications Android hides as codes. This stays after updates and restarts.",
                "Plus czyta teraz powiadomienia, które Android ukrywa jako kody. To ustawienie zostaje po aktualizacjach i restartach."),
            NotificationFields.allowCommand(context));
    }

    static Action revokeHidden(Context context) {
        return new Action(withRebind(context, new String[] {"cmd", "appops", "set", "--user", user(), context.getPackageName(), "RECEIVE_SENSITIVE_NOTIFICATIONS", "default"}),
            () -> !Boolean.TRUE.equals(NotificationFields.sensitiveAllowed(context)),
            tr("Undone: Android hides code-like notifications from Plus again.", "Cofnięte: Android znów ukrywa przed Plusem powiadomienia podobne do kodów."),
            "adb shell cmd appops set --user 0 " + context.getPackageName() + " RECEIVE_SENSITIVE_NOTIFICATIONS default");
    }

    static Action allowAccess(Context context) {
        return new Action(new String[][] {{"cmd", "notification", "allow_listener", listener(context), user()}},
            () -> accessGranted(context),
            tr("Notification access is on.", "Dostęp do powiadomień jest włączony."),
            "adb shell cmd notification allow_listener " + listener(context));
    }

    static Action batteryFree(Context context) {
        String pkg = context.getPackageName();
        return new Action(new String[][] {{"cmd", "deviceidle", "whitelist", "+" + pkg}, {"cmd", "appops", "set", pkg, "RUN_ANY_IN_BACKGROUND", "allow"}},
            () -> batteryUnrestricted(context),
            tr("Android no longer optimizes the battery for Plus, so it does not put the notification listener to sleep.",
                "Android nie oszczędza już baterii kosztem Plusa, więc nie usypia odbiornika powiadomień."),
            "adb shell cmd deviceidle whitelist +" + pkg);
    }

    static Action batteryRestore(Context context) {
        String pkg = context.getPackageName();
        return new Action(new String[][] {{"cmd", "deviceidle", "whitelist", "-" + pkg}},
            () -> !batteryUnrestricted(context),
            tr("Undone: Android optimizes the battery for Plus again.", "Cofnięte: Android znów oszczędza baterię dla Plusa."),
            "adb shell cmd deviceidle whitelist -" + pkg);
    }

    static boolean batteryUnrestricted(Context context) {
        android.os.PowerManager power = (android.os.PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return power != null && power.isIgnoringBatteryOptimizations(context.getPackageName());
    }

    static boolean accessGranted(Context context) {
        ComponentName component = new ComponentName(context, AlertProfileListener.class);
        if (android.os.Build.VERSION.SDK_INT >= 27) {
            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            return manager != null && manager.isNotificationListenerAccessGranted(component);
        }
        String enabled = android.provider.Settings.Secure.getString(context.getContentResolver(), "enabled_notification_listeners");
        if (enabled == null) return false;
        for (String item : enabled.split(":")) if (component.equals(ComponentName.unflattenFromString(item))) return true;
        return false;
    }

    static void start(Activity activity) {
        start(activity, allowHidden(activity), null);
    }

    /** Runs [action] through Shizuku (asking for Shizuku access first); [after] runs on the UI thread when it worked. */
    static void start(Activity activity, Action action, Runnable after) {
        new Thread(() -> {
            boolean running = android.os.Build.VERSION.SDK_INT >= 24 && waitForBinder();
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (!running) {
                    message(activity, tr("Shizuku is not running", "Shizuku nie działa"),
                        tr("Start Shizuku (Wireless debugging) and tap again. Without Shizuku, run once from a computer or Termux:\n\n",
                            "Uruchom Shizuku (Debugowanie bezprzewodowe) i dotknij jeszcze raz. Bez Shizuku wpisz raz z komputera albo Termuxa:\n\n")
                            + action.fallback);
                    return;
                }
                if (Shizuku.isPreV11()) {
                    message(activity, "Shizuku", tr("This Shizuku is too old. Update it and try again.", "Ta wersja Shizuku jest za stara. Zaktualizuj ją i spróbuj ponownie."));
                    return;
                }
                if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                    perform(activity, action, after);
                    return;
                }
                if (Shizuku.shouldShowRequestPermissionRationale()) {
                    message(activity, "Shizuku", tr("Plus was refused in Shizuku. Allow it in the Shizuku app (Authorized applications) and tap again.",
                        "Shizuku odmówiło Plusowi. Zezwól mu w aplikacji Shizuku (Autoryzowane aplikacje) i dotknij jeszcze raz."));
                    return;
                }
                Shizuku.OnRequestPermissionResultListener listener = new Shizuku.OnRequestPermissionResultListener() {
                    @Override
                    public void onRequestPermissionResult(int code, int result) {
                        if (code != REQUEST) return;
                        Shizuku.removeRequestPermissionResultListener(this);
                        activity.runOnUiThread(() -> {
                            if (activity.isFinishing() || activity.isDestroyed()) return;
                            if (result == PackageManager.PERMISSION_GRANTED) perform(activity, action, after);
                            else message(activity, "Shizuku", tr("Shizuku access was not granted. Nothing changed.", "Shizuku nie dało dostępu. Nic się nie zmieniło."));
                        });
                    }
                };
                Shizuku.addRequestPermissionResultListener(listener);
                Shizuku.requestPermission(REQUEST);
            });
        }, "Shizuku grant").start();
    }

    /** The binder arrives a moment after the app process starts. */
    private static boolean waitForBinder() {
        for (int i = 0; i < 20; i++) {
            try {
                if (Shizuku.pingBinder()) return true;
            } catch (Throwable ignored) {
                // not delivered yet
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                return false;
            }
        }
        return false;
    }

    private static void perform(Activity activity, Action action, Runnable after) {
        new Thread(() -> {
            String error = null;
            for (String[] command : action.commands) {
                String failed = run(command);
                // The rebind pair is best effort for its first half; anything else stops at the first failure.
                if (failed != null && !"disallow_listener".equals(command.length > 2 ? command[2] : "")) {
                    error = android.text.TextUtils.join(" ", command) + "\n" + failed;
                    break;
                }
            }
            boolean worked;
            try {
                worked = Boolean.TRUE.equals(action.worked.call());
            } catch (Exception e) {
                worked = false;
            }
            String result = error;
            boolean ok = worked;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (result == null && ok) {
                    if (!Boolean.FALSE.equals(NotificationFields.sensitiveAllowed(activity))) {
                        MerchantStore.prefs(activity).edit().putLong("hidden_time", 0).apply();
                        NotificationManager manager = (NotificationManager) activity.getSystemService(Context.NOTIFICATION_SERVICE);
                        if (manager != null) manager.cancel(NOTIFICATION);
                    }
                    if (activity instanceof NotificationReviewActivity) ((NotificationReviewActivity) activity).refreshHiddenBanner();
                    if (after != null) after.run();
                    message(activity, tr("Done", "Gotowe"), action.done);
                } else {
                    message(activity, "Shizuku", tr("It did not work", "Nie udało się")
                        + (result == null ? "" : ":\n" + result)
                        + tr("\n\nCommand for a computer or Termux:\n", "\n\nPolecenie do komputera albo Termuxa:\n") + action.fallback);
                }
            });
        }, "Shizuku command").start();
    }

    /** Runs a command as the shell user; null when it exits with 0, otherwise its output. */
    private static String run(String... command) {
        try {
            Method newProcess = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
            newProcess.setAccessible(true);
            Process process = (Process) newProcess.invoke(null, command, null, null);
            String out = read(process.getInputStream()) + read(process.getErrorStream());
            int code = process.waitFor();
            return code == 0 ? null : (out.trim().isEmpty() ? "exit " + code : out.trim());
        } catch (Throwable e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            return cause.getClass().getSimpleName() + ": " + cause.getMessage();
        }
    }

    private static String read(InputStream in) throws java.io.IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
        in.close();
        return out.toString("UTF-8");
    }

    private static void message(Activity activity, String title, String text) {
        new PlusTheme.Plain(activity).setTitle(title).setMessage(text).setPositiveButton("OK", null).show();
    }
}
