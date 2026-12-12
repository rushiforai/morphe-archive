package dev.utaa.linimal.extension.settings;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import dev.utaa.linimal.extension.config.LinimalConfig;
import dev.utaa.linimal.extension.core.LinimalBuildInfo;

/**
 * LINE のメイン画面が初めて前面に表示されたタイミングで、初回・更新後チュートリアルを一度だけ開きます。
 *
 * <p>ログイン画面やスプラッシュ画面には干渉しないよう、{@link #MAIN_ACTIVITY_CLASS_NAME} の
 * {@code onActivityResumed} だけを監視します。通知タップなどですぐ別画面へ遷移する場合は
 * {@code onActivityPaused} で起動を取り消します。</p>
 */
public final class TutorialLauncher {
    static final String MAIN_ACTIVITY_CLASS_NAME = "jp.naver.line.android.activity.main.MainActivity";

    private static final Registration REGISTRATION = new Registration();
    private static final Controller CONTROLLER = new Controller(
            () -> LinimalConfig.get().shouldShowTutorial(LinimalBuildInfo.version()),
            TutorialLauncher::isActivityStillActive,
            TutorialLauncher::postOnActivity,
            TutorialLauncher::launchTutorial);

    private TutorialLauncher() {
    }

    /** {@link dev.utaa.linimal.extension.core.LinimalBootstrap} からプロセス起動時に一度だけ呼びます。 */
    public static void initialize(Context context) {
        try {
            if (context == null || REGISTRATION.isRegistered()) {
                return;
            }
            Context applicationContext = context.getApplicationContext();
            if (!(applicationContext instanceof Application)) {
                return;
            }
            Application application = (Application) applicationContext;
            REGISTRATION.ensure(() -> application.registerActivityLifecycleCallbacks(new Callbacks()));
        } catch (Throwable ignored) {
            // チュートリアルを開けなくても、LINE の起動や動作には影響させません。
        }
    }

    private static boolean isActivityStillActive(Object target) {
        if (!(target instanceof Activity)) {
            return false;
        }
        Activity activity = (Activity) target;
        return !activity.isFinishing() && !activity.isDestroyed();
    }

    private static void postOnActivity(Object target, Runnable task) {
        if (!(target instanceof Activity)) {
            return;
        }
        Activity activity = (Activity) target;
        Window window = activity.getWindow();
        View decorView = window != null ? window.getDecorView() : null;
        if (decorView != null) {
            decorView.post(task);
        } else {
            activity.runOnUiThread(task);
        }
    }

    private static void launchTutorial(Object target) {
        if (!(target instanceof Activity)) {
            return;
        }
        Activity activity = (Activity) target;
        activity.startActivity(LinimalTutorialActivity.createAutoLaunchIntent(activity));
    }

    /** 登録失敗と同時呼び出しを plain JVM で検証する境界です。 */
    static final class Registration {
        private boolean registered;

        synchronized boolean isRegistered() {
            return registered;
        }

        synchronized boolean ensure(Runnable register) {
            if (registered) {
                return true;
            }
            try {
                register.run();
                registered = true;
                return true;
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    /** Android API から切り離した起動判定ロジック。local JVM test で検証します。 */
    static final class Controller {
        interface Condition {
            boolean evaluate();
        }

        interface ActivityCheck {
            boolean isActive(Object activity);
        }

        interface Scheduler {
            void post(Object activity, Runnable task);
        }

        interface Launcher {
            void launch(Object activity);
        }

        private final Condition shouldShow;
        private final ActivityCheck activityCheck;
        private final Scheduler scheduler;
        private final Launcher launcher;

        private Object resumedMainActivity;
        private int pendingToken;
        private boolean launchedThisProcess;

        Controller(
                Condition shouldShow,
                ActivityCheck activityCheck,
                Scheduler scheduler,
                Launcher launcher) {
            this.shouldShow = shouldShow;
            this.activityCheck = activityCheck;
            this.scheduler = scheduler;
            this.launcher = launcher;
        }

        void onActivityResumed(Object activity, String className) {
            if (activity == null || !MAIN_ACTIVITY_CLASS_NAME.equals(className)) {
                return;
            }
            int token;
            synchronized (this) {
                resumedMainActivity = activity;
                if (launchedThisProcess) {
                    return;
                }
                token = ++pendingToken;
            }
            if (!safeShouldShow()) {
                return;
            }
            try {
                scheduler.post(activity, () -> runPending(activity, token));
            } catch (Throwable ignored) {
                // 描画待ちの予約に失敗しても、LINE の通常表示を妨げません。
            }
        }

        void onActivityPaused(Object activity) {
            if (activity == null) {
                return;
            }
            synchronized (this) {
                if (resumedMainActivity == activity) {
                    resumedMainActivity = null;
                    pendingToken++;
                }
            }
        }

        void onActivityDestroyed(Object activity) {
            onActivityPaused(activity);
        }

        private void runPending(Object activity, int token) {
            synchronized (this) {
                if (launchedThisProcess || token != pendingToken || resumedMainActivity != activity) {
                    return;
                }
            }
            if (!safeIsActive(activity) || !safeShouldShow()) {
                return;
            }
            synchronized (this) {
                if (launchedThisProcess || token != pendingToken || resumedMainActivity != activity) {
                    return;
                }
                launchedThisProcess = true;
            }
            try {
                launcher.launch(activity);
            } catch (Throwable ignored) {
                // 起動に失敗しても LINE 本体の画面をそのまま使い続けられるようにします。
            }
        }

        private boolean safeShouldShow() {
            try {
                return shouldShow.evaluate();
            } catch (Throwable ignored) {
                return false;
            }
        }

        private boolean safeIsActive(Object activity) {
            try {
                return activityCheck.isActive(activity);
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
            try {
                if (activity != null) {
                    CONTROLLER.onActivityResumed(activity, activity.getClass().getName());
                }
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void onActivityPaused(Activity activity) {
            try {
                CONTROLLER.onActivityPaused(activity);
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            try {
                CONTROLLER.onActivityDestroyed(activity);
            } catch (Throwable ignored) {
            }
        }
    }
}
