package app.frostedglass.extension.speed;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.window.SplashScreen;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

import app.frostedglass.extension.hub.UniversalHub;

/**
 * Per-app Speed & Animation Booster (#6):
 * - Adjusts ValueAnimator duration scale per app (0x, 0.25x, 0.5x, 1.0x)
 * - Optionally disables Activity transition animations (overridePendingTransition(0, 0))
 * - Optionally skips Android 12+ SplashScreen exit animations
 * - Registers its own "Speed" tab in UniversalHub
 */
public final class SpeedBoosterManager {

    private static final String PREFS = "speed_booster_prefs";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_ANIM_SCALE = "anim_scale";
    private static final String KEY_SKIP_TRANSITIONS = "skip_transitions";
    private static final String KEY_SKIP_SPLASH = "skip_splash";

    private static final float[] SCALE_VALUES = {0f, 0.25f, 0.5f, 1.0f};
    private static final String[] SCALE_LABELS = {"Instant (0x)", "Ultra (0.25x)", "Fast (0.5x)", "Normal (1x)"};

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);

    private SpeedBoosterManager() {
    }

    public static void install(Application app) {
        if (app == null || !INSTALLED.compareAndSet(false, true)) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                HiddenApiBypass.addHiddenApiExemptions("L");
            } catch (Throwable ignored) {
            }
        }

        applyAnimationScale(app);

        UniversalHub.ensureInstalled(app);
        UniversalHub.registerTab(new UniversalHub.TabProvider() {
            @Override
            public String getTabTitle() {
                return "Speed";
            }

            @Override
            public int getOrder() {
                return 20;
            }

            @Override
            public View createContentView(Activity activity, Runnable refreshHub) {
                return buildSpeedTab(activity, refreshHub);
            }
        });

        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                applyAnimationScale(activity);
                if (isEnabled(activity)) {
                    if (isSkipTransitions(activity)) {
                        disableTransition(activity);
                    }
                    if (isSkipSplash(activity) && Build.VERSION.SDK_INT >= 31) {
                        try {
                            SplashScreen splash = activity.getSplashScreen();
                            if (splash != null) {
                                splash.setOnExitAnimationListener(view -> {
                                    try {
                                        view.remove();
                                    } catch (Throwable ignored) {
                                    }
                                });
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
                applyAnimationScale(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (isEnabled(activity) && isSkipTransitions(activity)) {
                    disableTransition(activity);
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
            }
        });
    }

    @SuppressWarnings("deprecation")
    private static void disableTransition(Activity activity) {
        try {
            activity.overridePendingTransition(0, 0);
        } catch (Throwable ignored) {
        }
    }

    private static void applyAnimationScale(Context context) {
        try {
            float scale = isEnabled(context) ? getAnimScale(context) : 1.0f;
            Method setScale = ValueAnimator.class.getDeclaredMethod("setDurationScale", float.class);
            setScale.setAccessible(true);
            setScale.invoke(null, scale);
        } catch (Throwable ignored) {
        }
    }

    private static View buildSpeedTab(Activity activity, Runnable refreshHub) {
        float density = activity.getResources().getDisplayMetrics().density;
        int gap = Math.round(10f * density);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        Switch enableSwitch = new Switch(activity);
        enableSwitch.setText("Enable Speed & Animation Booster");
        enableSwitch.setChecked(isEnabled(activity));
        enableSwitch.setPadding(0, gap / 2, 0, gap);
        enableSwitch.setOnCheckedChangeListener((b, checked) -> {
            setEnabled(activity, checked);
            applyAnimationScale(activity);
        });
        root.addView(enableSwitch);

        TextView scaleLabel = new TextView(activity);
        scaleLabel.setText("Animation speed: " + formatScale(getAnimScale(activity)));
        scaleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        scaleLabel.setPadding(0, gap / 2, 0, Math.round(6f * density));
        root.addView(scaleLabel);

        LinearLayout row1 = new LinearLayout(activity);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout row2 = new LinearLayout(activity);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row1);
        root.addView(row2);

        for (int i = 0; i < SCALE_VALUES.length; i++) {
            final float val = SCALE_VALUES[i];
            Button btn = new Button(activity);
            btn.setText(SCALE_LABELS[i]);
            btn.setAllCaps(false);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                setAnimScale(activity, val);
                setEnabled(activity, true);
                enableSwitch.setChecked(true);
                scaleLabel.setText("Animation speed: " + formatScale(val));
                applyAnimationScale(activity);
            });
            (i < 2 ? row1 : row2).addView(btn);
        }

        Switch transitionsSwitch = new Switch(activity);
        transitionsSwitch.setText("Instant screen transitions (disable slide/fade)");
        transitionsSwitch.setChecked(isSkipTransitions(activity));
        transitionsSwitch.setPadding(0, gap, 0, gap / 2);
        transitionsSwitch.setOnCheckedChangeListener((b, checked) -> setSkipTransitions(activity, checked));
        root.addView(transitionsSwitch);

        Switch splashSwitch = new Switch(activity);
        splashSwitch.setText("Skip splash screen exit animation (Android 12+)");
        splashSwitch.setChecked(isSkipSplash(activity));
        splashSwitch.setPadding(0, gap / 2, 0, gap);
        splashSwitch.setOnCheckedChangeListener((b, checked) -> setSkipSplash(activity, checked));
        root.addView(splashSwitch);

        Switch buttonSwitch = new Switch(activity);
        buttonSwitch.setText("Show floating controls button");
        buttonSwitch.setChecked(UniversalHub.isShowFloatingButton(activity));
        buttonSwitch.setPadding(0, gap / 2, 0, 0);
        buttonSwitch.setOnCheckedChangeListener((b, checked) -> UniversalHub.setShowFloatingButton(activity, checked));
        root.addView(buttonSwitch);

        return root;
    }

    private static String formatScale(float scale) {
        if (scale <= 0.01f) return "Instant (0x)";
        if (scale <= 0.30f) return "Ultra Fast (0.25x)";
        if (scale <= 0.60f) return "Fast (0.5x)";
        return "Normal (1.0x)";
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean isEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_ENABLED, true);
    }

    static void setEnabled(Context ctx, boolean v) {
        prefs(ctx).edit().putBoolean(KEY_ENABLED, v).apply();
    }

    static float getAnimScale(Context ctx) {
        return prefs(ctx).getFloat(KEY_ANIM_SCALE, 0.5f);
    }

    static void setAnimScale(Context ctx, float v) {
        prefs(ctx).edit().putFloat(KEY_ANIM_SCALE, v).apply();
    }

    static boolean isSkipTransitions(Context ctx) {
        return prefs(ctx).getBoolean(KEY_SKIP_TRANSITIONS, true);
    }

    static void setSkipTransitions(Context ctx, boolean v) {
        prefs(ctx).edit().putBoolean(KEY_SKIP_TRANSITIONS, v).apply();
    }

    static boolean isSkipSplash(Context ctx) {
        return prefs(ctx).getBoolean(KEY_SKIP_SPLASH, true);
    }

    static void setSkipSplash(Context ctx, boolean v) {
        prefs(ctx).edit().putBoolean(KEY_SKIP_SPLASH, v).apply();
    }
}
