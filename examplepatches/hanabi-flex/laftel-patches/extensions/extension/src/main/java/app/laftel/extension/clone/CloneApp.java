package app.laftel.extension.clone;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Utils;

/**
 * Clone app patch: tells the user once, on the first launch, what does not work in a clone
 * (a copy of Laftel installed under another package name, next to the original app).
 *
 * The notice is marked as seen only when the user taps the button. Until then it is offered on every
 * activity resume, so a trampoline activity that finishes at once (notification taps) only delays it.
 */
@SuppressWarnings("unused")
public final class CloneApp {

    /** Separate file from the patch settings, so resetting those never shows the notice again. */
    private static final String PREFS_NAME = "laftel_patches_clone";
    private static final String KEY_NOTICE_SEEN = "notice_seen";

    private static final int ACCENT = 0xFF816BFF;

    /** Package of the app's own classes. The dex is not renamed, only the app package is. */
    private static final String ORIGINAL_PACKAGE = "laftel.net.laftel";

    private static Application.ActivityLifecycleCallbacks callbacks;
    private static WeakReference<AlertDialog> showing = new WeakReference<>(null);

    private CloneApp() {
    }

    /**
     * Injection point: MainApplication.onCreate(), after the shared extension patch set the context.
     */
    public static void onApplicationCreate() {
        try {
            Context context = Utils.getContext();
            if (!(context instanceof Application) || isNoticeSeen(context)) return;
            callbacks = new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity activity) {
                    showNoticeLater(activity);
                }

                @Override
                public void onActivityPaused(Activity activity) {
                }

                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityStopped(Activity activity) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                }
            };
            ((Application) context).registerActivityLifecycleCallbacks(callbacks);
        } catch (Throwable ex) {
            Utils.logException("CloneApp.onApplicationCreate failure", ex);
        }
    }

    /**
     * Injection point: react-native-keys KeysModule.getPublicKeys(), right before
     * Class.forName(getPackageName() + ".BuildConfig"). Maps the clone package back to the
     * original, where BuildConfig really is.
     */
    public static String getBuildConfigClassName(String className) {
        try {
            Context context = Utils.getContext();
            if (context != null && className != null
                    && className.equals(context.getPackageName() + ".BuildConfig")) {
                return ORIGINAL_PACKAGE + ".BuildConfig";
            }
        } catch (Throwable ex) {
            Utils.logException("CloneApp.getBuildConfigClassName failure", ex);
        }
        return className;
    }

    private static boolean isNoticeSeen(Context context) {
        return prefs(context).getBoolean(KEY_NOTICE_SEEN, false);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static void showNoticeLater(Activity activity) {
        if (activity == null) return;
        // Post: the activity is still inside onResume when the listener runs.
        activity.getWindow().getDecorView().post(() -> {
            try {
                if (isNoticeSeen(activity)) {
                    unregister(activity);
                    return;
                }
                AlertDialog previous = showing.get();
                if (activity.isFinishing() || (previous != null && previous.isShowing())) return;
                showNotice(activity);
            } catch (Throwable ex) {
                Utils.logException("CloneApp notice failure", ex);
            }
        });
    }

    private static void unregister(Activity activity) {
        if (callbacks == null) return;
        activity.getApplication().unregisterActivityLifecycleCallbacks(callbacks);
        callbacks = null;
    }

    private static void showNotice(Activity activity) {
        boolean dark = PatchSettings.isDarkTheme(activity);
        Context context = activity;

        TextView body = new TextView(context);
        body.setText(noticeText(activity.getPackageName()));
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        body.setLineSpacing(0, 1.3f);
        body.setTextColor(dark ? 0xFFF2F2F2 : 0xFF1A1A1A);
        if (Build.VERSION.SDK_INT >= 23) body.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_HIGH_QUALITY);
        int padH = dp(context, 24);
        body.setPadding(padH, dp(context, 8), padH, dp(context, 8));

        ScrollView scroll = new ScrollView(context);
        scroll.addView(body);

        AlertDialog dialog = new AlertDialog.Builder(activity, dark
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("클론 앱 안내")
                .setView(scroll)
                .setCancelable(false)
                .setPositiveButton("확인", (d, which) -> {
                    // commit, not apply: the user may close the app right after this.
                    prefs(activity).edit().putBoolean(KEY_NOTICE_SEEN, true).commit();
                    Utils.logInfo("Clone app notice confirmed");
                    unregister(activity);
                })
                .create();
        dialog.setOnShowListener(d -> {
            View positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (positive instanceof TextView) ((TextView) positive).setTextColor(ACCENT);
        });
        showing = new WeakReference<>(dialog);
        dialog.show();
        Utils.logInfo("Clone app notice shown");
    }

    private static String noticeText(String packageName) {
        return "이 앱은 원본 라프텔 앱과 함께 설치할 수 있도록 패키지명을 바꾼 클론 앱입니다.\n"
                + "패키지명: " + packageName + "\n\n"
                + "• Google Play 인앱 결제를 할 수 없습니다. 멤버십 구매·변경·해지는 원본 라프텔 앱에서 하세요.\n\n"
                + "• Google·카카오·Facebook 계정으로 로그인하지 못할 수 있습니다.\n\n"
                + "• 푸시 알림이 오지 않을 수 있습니다.\n\n"
                + "• 로그인, 설정, 다운로드한 에피소드는 원본 앱과 따로 관리됩니다.";
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }
}
