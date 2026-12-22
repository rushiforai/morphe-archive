package me.toidicakhia.extension.tdtu;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;

import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;
import me.toidicakhia.extension.tdtu.ui.TdtuExtraDialog;

/**
 * Entry coordinator for the native in-app TDTU Patches settings sheet:
 * semantics long-press hook, dynamic launcher shortcut (API 25+), intent routing,
 * single-instance dialog guard, and clean process restart.
 */
@SuppressWarnings("unused")
public final class TdtuExtraEntry {

    public static final String ACTION_OPEN_SETTINGS = "me.toidicakhia.tdtu.ACTION_OPEN_SETTINGS";

    private static final String SHORTCUT_ID = "tdtu_patches_settings";
    private static final AtomicBoolean LIFECYCLE_REGISTERED = new AtomicBoolean(false);
    private static final AtomicBoolean SHORTCUT_PUBLISHED = new AtomicBoolean(false);

    private static volatile WeakReference<TdtuExtraDialog> activeDialogRef = new WeakReference<>(null);
    private static volatile WeakReference<Activity> activeOwnerRef = new WeakReference<>(null);

    private TdtuExtraEntry() {
    }

    public static void install(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            boolean m3eVisible = TdtuRuntimeConfig.m3eUiEnabled
                    && TdtuM3eHost.isExpressiveUiVisible(activity);
            if (!m3eVisible) {
                TdtuSemanticsTrigger.install(activity);
            }
        } catch (Throwable ignored) {
        }
        registerLifecycleCleanupOnce(activity);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1
                && SHORTCUT_PUBLISHED.compareAndSet(false, true)) {
            try {
                Api25ShortcutHelper.publish(activity);
            } catch (Throwable ignored) {
            }
        }
        try {
            handleIntent(activity, activity.getIntent());
        } catch (Throwable ignored) {
        }
    }

    public static void handleIntent(final Activity activity, Intent intent) {
        if (activity == null || intent == null) {
            return;
        }
        if (!ACTION_OPEN_SETTINGS.equals(intent.getAction())) {
            return;
        }
        intent.setAction(null);

        final WeakReference<Activity> activityRef = new WeakReference<>(activity);
        TdtuLiveBridge.postOnMainThread(new Runnable() {
            @Override
            public void run() {
                Activity resolved = activityRef.get();
                if (resolved != null) {
                    show(resolved);
                }
            }
        });
    }

    public static void show(final Activity activity) {
        if (activity == null) {
            return;
        }
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                Activity resolved = ref.get();
                if (resolved != null) {
                    showOnUiThread(resolved);
                }
            }
        });
    }

    private static void showOnUiThread(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        TdtuExtraDialog existing = activeDialogRef.get();
        if (existing != null && existing.isShowing()) {
            return;
        }
        try {
            final TdtuExtraDialog dialog = new TdtuExtraDialog(activity);
            activeDialogRef = new WeakReference<>(dialog);
            activeOwnerRef = new WeakReference<>(activity);
            dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface d) {
                    if (activeDialogRef.get() == dialog) {
                        activeDialogRef = new WeakReference<>(null);
                        activeOwnerRef = new WeakReference<>(null);
                    }
                }
            });
            dialog.show();
        } catch (Throwable ignored) {
            activeDialogRef = new WeakReference<>(null);
            activeOwnerRef = new WeakReference<>(null);
        }
    }

    public static void dismissForActivity(Activity activity) {
        TdtuExtraDialog dialog = activeDialogRef.get();
        Activity owner = activeOwnerRef.get();
        if (dialog == null) {
            return;
        }
        if (activity == null || owner == null || owner == activity) {
            activeDialogRef = new WeakReference<>(null);
            activeOwnerRef = new WeakReference<>(null);
            try {
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void restartApp(Activity activity) {
        if (activity == null) {
            return;
        }
        dismissForActivity(activity);

        Context appContext = activity.getApplicationContext();
        Context ctx = appContext != null ? appContext : activity;
        Intent launch;
        try {
            launch = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
        } catch (Throwable ignored) {
            return;
        }
        if (launch == null || launch.getComponent() == null) {
            return;
        }

        Intent restart = Intent.makeRestartActivityTask(launch.getComponent());
        try {
            TdtuPreferences.flush(ctx);
        } catch (Throwable ignored) {
        }
        try {
            activity.startActivity(restart);
        } catch (Throwable ignored) {
            return;
        }
        Runtime.getRuntime().exit(0);
    }

    private static void registerLifecycleCleanupOnce(Activity activity) {
        Application app = activity.getApplication();
        if (app == null || !LIFECYCLE_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity a, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(Activity a) {
            }

            @Override
            public void onActivityResumed(Activity a) {
            }

            @Override
            public void onActivityPaused(Activity a) {
            }

            @Override
            public void onActivityStopped(Activity a) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity a) {
                dismissForActivity(a);
            }
        });
    }

    @TargetApi(Build.VERSION_CODES.N_MR1)
    private static final class Api25ShortcutHelper {

        static void publish(Activity activity) {
            ShortcutManager manager = activity.getSystemService(ShortcutManager.class);
            if (manager == null) {
                return;
            }
            Intent intent = new Intent(activity, activity.getClass());
            intent.setAction(ACTION_OPEN_SETTINGS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            Bitmap iconBitmap = createShortcutBitmap();
            try {
                ShortcutInfo shortcut = new ShortcutInfo.Builder(activity, SHORTCUT_ID)
                        .setShortLabel("TDTU Patches")
                        .setLongLabel("TDTU Patches Settings")
                        .setIcon(Icon.createWithBitmap(iconBitmap))
                        .setIntent(intent)
                        .build();

                manager.addDynamicShortcuts(Collections.singletonList(shortcut));
            } finally {
                iconBitmap.recycle();
            }
        }

        private static Bitmap createShortcutBitmap() {
            int size = 108;
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);

            Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            bgPaint.setColor(0xFF0F172A);
            canvas.drawRoundRect(new RectF(6f, 6f, size - 6f, size - 6f), 26f, 26f, bgPaint);

            Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            trackPaint.setColor(0xFF94A3B8);
            trackPaint.setStrokeWidth(6f);
            trackPaint.setStrokeCap(Paint.Cap.ROUND);

            Paint knobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            knobPaint.setColor(0xFF3B82F6);

            float left = 26f;
            float right = size - 26f;
            float[] ys = {34f, 54f, 74f};
            float[] knobs = {42f, 68f, 48f};

            for (int i = 0; i < ys.length; i++) {
                canvas.drawLine(left, ys[i], right, ys[i], trackPaint);
                canvas.drawCircle(knobs[i], ys[i], 8.5f, knobPaint);
            }
            return bitmap;
        }
    }
}
