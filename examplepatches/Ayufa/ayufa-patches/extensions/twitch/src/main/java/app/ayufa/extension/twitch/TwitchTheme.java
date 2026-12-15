package app.ayufa.extension.twitch;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;

/**
 * AMOLED Black theme for Twitch's native dark-mode views.
 */
@SuppressWarnings("unused")
public final class TwitchTheme {
    private static final int BODY = 0xFF0E0E10;
    private static final int BASE = 0xFF18181B;
    private static final int RAISED = 0xFF1F1F23;
    private static final int NEAR_BLACK = 0xFF0B0B0D;
    private static int rewardTile = -1;

    private TwitchTheme() {
    }

    public static void init(Application application) {
        if (application == null) return;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
                if (TwitchSettings.isAmoledBlackEnabled()) apply(activity);
            }

            @Override public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityResumed(Activity activity) {
                if (TwitchSettings.isAmoledBlackEnabled()) repaintWindow(activity);
            }

            @Override public void onActivityPaused(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    private static boolean isDark(Activity activity) {
        return (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static void apply(final Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window == null || !isDark(activity)) return;
            if (rewardTile == -1) {
                rewardTile = activity.getResources().getIdentifier(
                        "reward_inner_container", "id", activity.getPackageName());
            }
            window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            if (mapBlack(window.getNavigationBarColor()) != window.getNavigationBarColor()) {
                window.setNavigationBarColor(Color.BLACK);
            }
            final View decor = window.getDecorView();
            decor.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    if (!TwitchSettings.isAmoledBlackEnabled() || !isDark(activity)) return;
                    repaint(decor);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void repaintWindow(Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window != null && isDark(activity)) {
                repaint(window.getDecorView());
            }
        } catch (Throwable ignored) {
        }
    }

    private static int mapBlack(int color) {
        switch (color) {
            case BODY:
            case BASE:
                return Color.BLACK;
            case RAISED:
                return NEAR_BLACK;
            default:
                return color;
        }
    }

    private static void repaint(View view) {
        if (rewardTile > 0 && view.getId() == rewardTile) return;
        Drawable bg = view.getBackground();
        if (bg instanceof ColorDrawable) {
            int color = ((ColorDrawable) bg).getColor();
            int mapped = mapBlack(color);
            if (mapped != color) ((ColorDrawable) bg.mutate()).setColor(mapped);
        } else if (bg instanceof GradientDrawable) {
            ColorStateList colors = ((GradientDrawable) bg).getColor();
            if (colors != null && !colors.isStateful()) {
                int color = colors.getDefaultColor();
                int mapped = mapBlack(color);
                if (mapped != color) ((GradientDrawable) bg.mutate()).setColor(mapped);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                repaint(group.getChildAt(i));
            }
        }
    }
}
