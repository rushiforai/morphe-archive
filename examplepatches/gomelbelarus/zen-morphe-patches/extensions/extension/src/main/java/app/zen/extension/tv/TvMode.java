package app.zen.extension.tv;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.app.UiModeManager;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Патч «TV mode»: управление «Дзеном» пультом Android TV.
 *
 * <ul>
 *   <li>{@link FocusHighlighter} рисует рамку вокруг элемента в фокусе (включая элементы Compose);</li>
 *   <li>{@link RemoteKeys} перехватывает кнопки пульта: если стрелке некуда перевести фокус,
 *       прокручивает список/статью/«Ролики», переходит на нижнюю панель вкладок,
 *       а ОК на элементе, который понимает только касания, превращает в касание;</li>
 *   <li>на телевизоре отключает принудительную портретную ориентацию;</li>
 *   <li>{@link SideRail} — выдвижная панель вкладок слева вместо нижней панели;</li>
 *   <li>{@link TvPlayer} — встроенный плеер во весь экран с панелью управления для пульта ({@link PlayerPanel}).</li>
 *   <li>{@link ListFocus} — карточки лент выбираются пультом;</li>
 *   <li>{@link TvSettings} — журнал; запрос разрешений при первом запуске.</li>
 * </ul>
 *
 * Вызывается из байткода, который добавляет патч (ZenApp.onCreate, Dialog.onStart,
 * Activity.setRequestedOrientation).
 */
@SuppressWarnings("unused")
public final class TvMode {
    static final String TAG = "ZenTvMode";

    private static boolean tv;
    private static boolean installed;
    private static Application application;
    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    static int tabBarId;
    static int tabNavContainerId;
    static int videoViewerId;
    static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** Окна, к которым уже подключены рамка и кнопки. */
    private static final Map<Window, Boolean> WINDOWS = new WeakHashMap<>();

    private TvMode() {}

    /** Из ZenApp.onCreate. */
    public static void install(Application app) {
        if (installed) return;
        installed = true;
        try {
            application = app;
            tv = isTv(app);
            tabBarId = app.getResources().getIdentifier("tab_bar_container", "id", app.getPackageName());
            tabNavContainerId = app.getResources().getIdentifier("tab_nav_container", "id", app.getPackageName());
            videoViewerId = app.getResources().getIdentifier("video_viewer_container", "id", app.getPackageName());
            CrashReport.install(app);
            app.registerActivityLifecycleCallbacks(new Callbacks());
            TvLog.add("TV mode запущен, телевизор: " + (tv ? "да" : "нет"));
        } catch (Throwable t) {
            Log.e(TAG, "install failed", t);
        }
    }

    /** Телевизор (определяется один раз при запуске). */
    public static boolean isTvDevice() {
        return tv;
    }

    static Application app() {
        return application;
    }

    static Activity resumedActivity() {
        return resumed.get();
    }

    /** Вместо Activity.setRequestedOrientation: на телевизоре портретные режимы игнорируются. */
    public static void setRequestedOrientation(Activity activity, int orientation) {
        if (tv && isPortrait(orientation)) orientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        activity.setRequestedOrientation(orientation);
    }

    /**
     * Из ZenMainActivity.onUserLeaveHint: объект перехода в «картинку в картинке». null — не переходить:
     * на телевизоре видео не сворачивается в мини-окно поверх других приложений и лаунчера.
     */
    public static Object filterLeaveHint(Object pip) {
        try {
            if (tv && pip != null) {
                TvLog.add("Мини-окно плеера пропущено (телевизор)");
                return null;
            }
        } catch (Throwable t) {
            Log.e(TAG, "leave hint", t);
        }
        return pip;
    }

    /** Из onStart() диалогов: рамка фокуса и кнопки пульта в окне диалога. */
    public static void onDialogStart(final Dialog dialog) {
        try {
            final Window window = dialog.getWindow();
            if (window == null) return;
            if (window.peekDecorView() != null) {
                attach(window);
            } else {
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        if (window.peekDecorView() != null) attach(window);
                    }
                });
            }
        } catch (Throwable t) {
            Log.e(TAG, "dialog", t);
        }
    }

    static void attach(Window window) {
        try {
            RemoteKeys.wrap(window);
            if (window.peekDecorView() != null && !WINDOWS.containsKey(window)) {
                WINDOWS.put(window, Boolean.TRUE);
                final View decor = window.getDecorView();
                FocusHighlighter.attach(decor);
                if (tv) {
                    // Боковая панель вкладок, выбираемые карточки, открытие экрана видео (экраны создаются позже окна).
                    decor.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                        @Override public void onGlobalLayout() {
                            try {
                                SideRail.sync(decor);
                            } catch (Throwable t) {
                                Log.e(TAG, "rail", t);
                            }
                            try {
                                ListFocus.sync(decor);
                                TvPlayer.onLayout(decor);
                                TvWeb.sync(decor);
                            } catch (Throwable t) {
                                Log.e(TAG, "layout", t);
                            }
                        }
                    });
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "attach", t);
        }
    }

    static boolean isTv(Context context) {
        UiModeManager uiMode = (UiModeManager) context.getSystemService(Context.UI_MODE_SERVICE);
        if (uiMode != null && uiMode.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION) return true;
        PackageManager pm = context.getPackageManager();
        return pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
                || pm.hasSystemFeature("android.software.leanback_only")
                || !pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN);
    }

    private static boolean isPortrait(int orientation) {
        return orientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                || orientation == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
                || orientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                || orientation == ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT;
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            try {
                if (tv && isPortrait(activity.getRequestedOrientation())) {
                    activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
                }
                RemoteKeys.wrap(activity.getWindow());
            } catch (Throwable t) {
                Log.e(TAG, "created", t);
            }
        }

        @Override public void onActivityStarted(Activity activity) {
            attach(activity.getWindow());
        }

        @Override public void onActivityResumed(Activity activity) {
            resumed = new WeakReference<>(activity);
            // Окно могло получить новый Window.Callback после onCreate.
            attach(activity.getWindow());
            if (activity.getClass().getName().endsWith("ZenMainActivity")) CrashReport.showIfAny(activity);
            if (!tv) return;
            try {
                if (activity.getClass().getName().endsWith("ZenMainActivity")) TvSettings.onFirstResume(activity);
            } catch (Throwable t) {
                Log.e(TAG, "resumed", t);
            }
        }

        @Override public void onActivityPaused(Activity activity) {
            if (resumed.get() == activity) resumed = new WeakReference<>(null);
            TvSettings.onActivityPaused();
        }
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
        @Override public void onActivityDestroyed(Activity activity) {}
    }
}
