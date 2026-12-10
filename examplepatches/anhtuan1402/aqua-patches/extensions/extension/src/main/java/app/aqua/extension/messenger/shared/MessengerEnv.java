package app.aqua.extension.messenger.shared;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.Window;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Locale;

/** Runtime helpers for accessing Messenger's application context, active activity, locale, and theme. */
@SuppressWarnings("unused")
public final class MessengerEnv {
    private static volatile Context appContext;
    private static volatile WeakReference<Activity> topActivityRef = new WeakReference<>(null);

    private MessengerEnv() { }

    /** Called from MainActivity / MessengerMePreferenceActivity to capture a reliable context early. */
    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        if (app != null) {
            appContext = app;
        }
        Activity activity = activityOf(context);
        if (activity != null) {
            topActivityRef = new WeakReference<>(activity);
        }
    }

    /** Returns the cached Application context, falling back to ActivityThread.currentApplication(). */
    public static Context appContext() {
        Context cached = appContext;
        if (cached != null) return cached;
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method currentApp = at.getMethod("currentApplication");
            Object result = currentApp.invoke(null);
            if (result instanceof Application) {
                appContext = ((Application) result).getApplicationContext();
                return appContext;
            }
        } catch (Throwable ignored) {
            // Fall through.
        }
        return null;
    }

    public static Activity currentActivity() {
        Activity activity = topActivityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        return activity;
    }

    public static Activity activityOf(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) return (Activity) current;
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    @SuppressWarnings("deprecation")
    public static boolean isVietnamese(Context context) {
        try {
            Locale locale = null;
            if (context != null) {
                Configuration config = context.getResources().getConfiguration();
                if (config != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        locale = config.getLocales().get(0);
                    } else {
                        locale = config.locale;
                    }
                }
            }
            if (locale == null) locale = Locale.getDefault();
            return locale != null && "vi".equalsIgnoreCase(locale.getLanguage());
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Detects dark mode respecting Messenger's in-app theme override when available. */
    public static boolean isDarkMode(Context context) {
        return isDarkMode(context, null);
    }

    public static boolean isDarkMode(Context context, View anchorView) {
        try {
            Boolean fromView = detectDarkFromViewHierarchy(anchorView);
            if (fromView != null) return fromView;

            Activity act = activityOf(context);
            if (act == null) act = currentActivity();
            if (act != null) {
                Window w = act.getWindow();
                if (w != null) {
                    Boolean fromDecor = detectDarkFromViewHierarchy(w.getDecorView());
                    if (fromDecor != null) return fromDecor;
                    View content = act.findViewById(android.R.id.content);
                    Boolean fromContent = detectDarkFromViewHierarchy(content);
                    if (fromContent != null) return fromContent;
                }
            }
            if (context != null) {
                int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
                return mode == Configuration.UI_MODE_NIGHT_YES;
            }
        } catch (Throwable ignored) {
            // Fall through to light default.
        }
        return false;
    }

    /** Returns true if the given RGB/ARGB color is dark (perceived luminance < 0.48). */
    public static boolean isColorDark(int color) {
        double lum = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0;
        return lum < 0.48;
    }

    private static Boolean detectDarkFromViewHierarchy(View view) {
        View cur = view;
        for (int depth = 0; cur != null && depth < 6; depth++) {
            Drawable bg = cur.getBackground();
            if (bg instanceof ColorDrawable) {
                int c = ((ColorDrawable) bg).getColor();
                if (Color.alpha(c) >= 180) {
                    return isColorDark(c);
                }
            }
            if (cur.getParent() instanceof View) {
                cur = (View) cur.getParent();
            } else {
                break;
            }
        }
        return null;
    }
}
