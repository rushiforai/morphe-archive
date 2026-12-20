package app.zen.extension.tv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Служебное для TV mode: разрешения запрашиваются сами при первом запуске (см. {@link #onFirstResume(Activity)}),
 * журнал TV mode открывается долгим нажатием ОК на боковой панели (для отчёта, если что-то не работает).
 */
final class TvSettings {
    private static final String PREFS = "zen_tv_mode";
    private static final String KEY_PERMISSIONS_DONE = "permissions_done";
    private static final String KEY_PERMISSIONS_ATTEMPTS = "permissions_attempts";
    private static final String KEY_PERMISSIONS_UI_SEEN = "permissions_ui_seen";
    private static final int MAX_ATTEMPTS = 3;
    private static final int PERMISSION_REQUEST = 0x5A7;

    private static long permissionRequestAt;
    private static boolean pausedSinceRequest;
    private static boolean firstResumeScheduled;
    private static String[] lastRequested;

    private TvSettings() {}

    static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Опасные разрешения из манифеста «Дзена», которые ещё не выданы. */
    private static String[] missingPermissions(Activity a, boolean all) {
        List<String> wanted = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= 33) {
            wanted.add("android.permission.POST_NOTIFICATIONS");
            wanted.add("android.permission.READ_MEDIA_IMAGES");
            wanted.add("android.permission.READ_MEDIA_VIDEO");
        } else {
            wanted.add("android.permission.READ_EXTERNAL_STORAGE");
        }
        wanted.add("android.permission.ACCESS_COARSE_LOCATION");
        if (all) {
            if (Build.VERSION.SDK_INT >= 33) wanted.add("android.permission.READ_MEDIA_AUDIO");
            wanted.add("android.permission.CAMERA");
            wanted.add("android.permission.RECORD_AUDIO");
        }
        List<String> declared = new ArrayList<>();
        try {
            String[] req = a.getPackageManager().getPackageInfo(a.getPackageName(), PackageManager.GET_PERMISSIONS)
                    .requestedPermissions;
            if (req != null) Collections.addAll(declared, req);
        } catch (Throwable ignored) {
        }
        List<String> missing = new ArrayList<>();
        for (String p : wanted) {
            if (!declared.isEmpty() && !declared.contains(p)) continue; // нет в манифесте — система откажет молча
            if (a.checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) missing.add(p);
        }
        return missing.toArray(new String[0]);
    }

    static void showLog(Activity activity) {
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Журнал TV mode")
                .setMessage(TvLog.dump())
                .setPositiveButton("Закрыть", null)
                .show();
    }

    /**
     * Первый запуск на телевизоре: запросить разрешения (геолокация, медиа, уведомления, камера, микрофон).
     * Если запрос не дошёл до пользователя (например, «Дзен» в тот же момент показал свой запрос), он
     * повторяется при следующих запусках, но не больше {@link #MAX_ATTEMPTS} раз. Если телевизор вообще
     * не показывает окно разрешений — предлагается открыть настройки приложения.
     */
    static void onFirstResume(final Activity activity) {
        final SharedPreferences p = prefs(activity);
        if (p.getBoolean(KEY_PERMISSIONS_DONE, false)) return;
        // Итог прошлого запроса: каждое разрешение выдано или пользователь его видел и отказал.
        if (lastRequested != null && pausedSinceRequest) {
            p.edit().putBoolean(KEY_PERMISSIONS_UI_SEEN, true).apply();
            boolean answered = true;
            for (String perm : lastRequested) {
                if (activity.checkSelfPermission(perm) != PackageManager.PERMISSION_GRANTED
                        && !activity.shouldShowRequestPermissionRationale(perm)) answered = false;
            }
            lastRequested = null;
            if (answered) {
                p.edit().putBoolean(KEY_PERMISSIONS_DONE, true).apply();
                TvLog.add("Разрешения: запрос показан");
                return;
            }
        }
        if (firstResumeScheduled || lastRequested != null) return;
        firstResumeScheduled = true;
        TvMode.MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                firstResumeScheduled = false;
                try {
                    if (activity.isFinishing() || TvMode.resumedActivity() != activity) return;
                    String[] missing = missingPermissions(activity, true);
                    int attempts = p.getInt(KEY_PERMISSIONS_ATTEMPTS, 0);
                    if (missing.length == 0 || attempts >= MAX_ATTEMPTS) {
                        p.edit().putBoolean(KEY_PERMISSIONS_DONE, true).apply();
                        return;
                    }
                    p.edit().putInt(KEY_PERMISSIONS_ATTEMPTS, attempts + 1).apply();
                    request(activity, missing, attempts + 1 >= 2 && !p.getBoolean(KEY_PERMISSIONS_UI_SEEN, false));
                } catch (Throwable t) {
                    Log.e(TvMode.TAG, "permissions", t);
                }
            }
        }, 3000);
    }

    private static void request(final Activity activity, String[] missing, final boolean offerSettings) {
        permissionRequestAt = SystemClock.uptimeMillis();
        pausedSinceRequest = false;
        lastRequested = missing;
        TvLog.add("Разрешения: запрашиваю " + missing.length);
        activity.requestPermissions(missing, PERMISSION_REQUEST);
        // Некоторые телевизоры не показывают системное окно разрешений: активити не уходит на паузу.
        TvMode.MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    if (pausedSinceRequest || activity.isFinishing()) return;
                    lastRequested = null; // окно не появилось — повторим при следующем запуске
                    TvLog.add("Разрешения: окно не появилось");
                    if (!offerSettings) return;
                    prefs(activity).edit().putBoolean(KEY_PERMISSIONS_DONE, true).apply();
                    new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle("Разрешения")
                            .setMessage("Телевизор не показал окно разрешений. Разрешения (геолокация, медиа, "
                                    + "уведомления) можно выдать в настройках приложения.")
                            .setPositiveButton("Открыть настройки", new DialogInterface.OnClickListener() {
                                @Override public void onClick(DialogInterface dialog, int which) {
                                    openAppSettings(activity);
                                }
                            })
                            .setNegativeButton("Не сейчас", null)
                            .show();
                } catch (Throwable t) {
                    Log.e(TvMode.TAG, "permissions check", t);
                }
            }
        }, 1500);
    }

    static void onActivityPaused() {
        if (permissionRequestAt != 0 && SystemClock.uptimeMillis() - permissionRequestAt < 1500) pausedSinceRequest = true;
    }

    static void openAppSettings(Activity a) {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", a.getPackageName(), null));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            a.startActivity(i);
        } catch (Throwable t) {
            Toast.makeText(a, "Не удалось открыть настройки приложения", Toast.LENGTH_LONG).show();
        }
    }
}
