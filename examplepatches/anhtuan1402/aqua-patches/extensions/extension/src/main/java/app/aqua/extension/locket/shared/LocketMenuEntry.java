package app.aqua.extension.locket.shared;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.WindowManager;

import java.lang.ref.WeakReference;

import kotlin.jvm.functions.Function1;
import app.aqua.extension.locket.camera.LocketCameraHud;
import app.aqua.extension.locket.camera.LocketPhotobooth;
import app.aqua.extension.locket.privacy.LocketBiometricLock;
import app.aqua.extension.locket.settings.LocketSettings;
import app.aqua.extension.locket.settings.LocketSettingsPage;

@SuppressWarnings("unused")
public final class LocketMenuEntry {

    private static final Function1<Object, Object> MENU_ACTION = new MenuAction();
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);

    private LocketMenuEntry() { }

    public static void onActivityCreate(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        activityRef = new WeakReference<>(activity);
        LocketSettings.init(activity);
        applyWindowPrivacy(activity);
        LocketPhotobooth.installWindowHook(activity);
        LocketCameraHud.install(activity);
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        activityRef = new WeakReference<>(activity);
        LocketSettings.init(activity);
        android.util.Log.i("AquaLocket", "onResume prefs=" + LocketSettings.exportJson().replace("\n", " "));
        applyWindowPrivacy(activity);
        LocketPhotobooth.installWindowHook(activity);
        LocketCameraHud.onResume(activity);
        if (LocketSettings.isBiometricLockEnabled()) {
            LocketBiometricLock.onActivityResume(activity);
        }
        handleIntent(activity, activity.getIntent());
    }

    public static void onNewIntent(Activity activity, Intent intent) {
        if (activity == null) return;
        activityRef = new WeakReference<>(activity);
        handleIntent(activity, intent);
    }

    public static void applyWindowPrivacy(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        if (LocketSettings.isScreenshotPrivacyEnabled()) {
            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else if (LocketSettings.privacyPatchRegistered()) {
            activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    public static Function1<Object, Object> menuAction() {
        return MENU_ACTION;
    }

    public static void handleIntent(Activity activity, Intent intent) {
        if (activity == null || intent == null) return;
        Uri data = intent.getData();
        boolean requested = data != null
            && "com.locket.locket".equals(data.getScheme())
            && "x".equals(data.getHost())
            && "/aqua".equals(data.getPath());
        if (!requested) return;
        intent.setData(null);
        showSettings(activity);
    }

    public static void showSettings(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> LocketSettingsPage.show(activity));
    }

    public static Activity currentActivity() {
        return activityRef.get();
    }

    private static final class MenuAction implements Function1<Object, Object> {
        @Override
        public Object invoke(Object arg) {
            Activity a = activityRef.get();
            if (a != null) {
                showSettings(a);
            }
            return null;
        }
    }
}
