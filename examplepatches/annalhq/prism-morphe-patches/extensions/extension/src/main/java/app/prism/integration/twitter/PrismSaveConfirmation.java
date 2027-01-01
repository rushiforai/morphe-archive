package app.prism.integration.twitter;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;

/** Transient, non-interactive feedback in the foreground NewX window. Main thread only. */
public final class PrismSaveConfirmation {
    private static final int DISPLAY_MS = 1800;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable DISMISS = PrismSaveConfirmation::dismiss;
    private static WeakReference<Activity> foreground = new WeakReference<>(null);
    private static boolean tracking;
    private static TextView pill;

    private PrismSaveConfirmation() {}

    static Activity track(Context context) {
        Activity activity = findActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;

        foreground = new WeakReference<>(activity);
        if (!tracking) {
            activity.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity activity, Bundle state) {}
                @Override public void onActivityStarted(Activity activity) {}
                @Override public void onActivityStopped(Activity activity) {}
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
                @Override public void onActivityDestroyed(Activity activity) {}

                @Override
                public void onActivityResumed(Activity activity) {
                    dismiss();
                    foreground = new WeakReference<>(activity);
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    if (foreground.get() == activity) {
                        foreground.clear();
                        dismiss();
                    }
                }
            });
            tracking = true;
        }
        return activity;
    }

    public static void show(boolean alreadySaved) {
        Activity activity = foreground.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!(activity.getWindow().peekDecorView() instanceof FrameLayout decor) || !decor.hasWindowFocus()) return;

        var resources = activity.getResources();
        String packageName = activity.getPackageName();
        String message = alreadySaved ? "prism_capture_already_saved" : "prism_capture_saved";
        int textId = resources.getIdentifier(message, "string", packageName);
        int iconId = resources.getIdentifier("prism_ic_saved", "drawable", packageName);
        if (textId == 0 || iconId == 0) return;

        if (pill == null || pill.getParent() != decor) {
            dismiss();
            pill = createPill(activity, iconId);
            var position = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            var insets = decor.getRootWindowInsets();
            position.topMargin = dp(activity, 8);
            position.leftMargin = dp(activity, 12);
            position.rightMargin = dp(activity, 12);
            if (insets != null) {
                var safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                position.topMargin += safe.top;
                position.leftMargin += safe.left;
                position.rightMargin += safe.right;
            }
            decor.addView(pill, position);
        }
        pill.setText(textId);
        MAIN.removeCallbacks(DISMISS);
        var accessibility = activity.getSystemService(AccessibilityManager.class);
        int duration = accessibility == null ? DISPLAY_MS : accessibility.getRecommendedTimeoutMillis(
                DISPLAY_MS, AccessibilityManager.FLAG_CONTENT_TEXT | AccessibilityManager.FLAG_CONTENT_ICONS);
        MAIN.postDelayed(DISMISS, duration);
    }

    public static void dismiss() {
        MAIN.removeCallbacks(DISMISS);
        if (pill != null && pill.getParent() instanceof ViewGroup parent) parent.removeView(pill);
        pill = null;
    }

    private static TextView createPill(Activity activity, int iconId) {
        var view = new TextView(activity);
        var colors = activity.obtainStyledAttributes(new int[] {android.R.attr.textColorPrimary,
                android.R.attr.colorBackground});
        int background = colors.getColor(0, Color.BLACK) | 0xFF000000;
        int foreground = colors.getColor(1, Color.WHITE) | 0xFF000000;
        colors.recycle();

        var shape = new GradientDrawable();
        shape.setColor(background);
        shape.setCornerRadius(dp(activity, 32));
        view.setBackground(shape);
        view.setTextColor(foreground);
        view.setTextSize(14);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setPaddingRelative(dp(activity, 12), dp(activity, 7), dp(activity, 12), dp(activity, 7));
        view.setElevation(dp(activity, 4));
        view.setFocusable(false);
        view.setClickable(false);
        view.setLongClickable(false);
        view.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);

        var icon = activity.getDrawable(iconId).mutate();
        int size = dp(activity, 16);
        icon.setBounds(0, 0, size, size);
        icon.setTint(foreground);
        view.setCompoundDrawablePadding(dp(activity, 6));
        view.setCompoundDrawablesRelative(icon, null, null, null);
        return view;
    }

    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper wrapper) {
            if (context instanceof Activity activity) return activity;
            Context base = wrapper.getBaseContext();
            if (base == context) break;
            context = base;
        }
        return null;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
