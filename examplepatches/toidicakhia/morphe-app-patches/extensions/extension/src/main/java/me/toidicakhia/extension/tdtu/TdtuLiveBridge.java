package me.toidicakhia.extension.tdtu;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * Bridge for main-thread dispatch, locating the active Flutter view, and syncing notification channels.
 */
@SuppressWarnings("unused")
public final class TdtuLiveBridge {

    private static final String NOTIFICATION_CHANNEL_ID = "your channel id";

    private static volatile Handler mainHandler;
    private static volatile WeakReference<Activity> cachedActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<View> cachedFlutterViewRef = new WeakReference<>(null);

    private TdtuLiveBridge() {
    }

    static Handler mainHandler() {
        Handler handler = mainHandler;
        if (handler == null) {
            Looper looper = Looper.getMainLooper();
            if (looper != null) {
                handler = new Handler(looper);
                mainHandler = handler;
            }
        }
        return handler;
    }

    public static void runOnMainThread(Runnable action) {
        if (action == null) {
            return;
        }
        Looper main = Looper.getMainLooper();
        if (main == null || Looper.myLooper() == main) {
            action.run();
            return;
        }
        Handler handler = mainHandler();
        if (handler != null) {
            handler.post(action);
        } else {
            action.run();
        }
    }

    static void postOnMainThread(Runnable action) {
        if (action == null) {
            return;
        }
        Handler handler = mainHandler();
        if (handler != null) {
            handler.post(action);
        } else {
            action.run();
        }
    }

    static void postDelayedOnMainThread(Runnable action, long delayMs) {
        if (action == null) {
            return;
        }
        Handler handler = mainHandler();
        if (handler != null) {
            handler.postDelayed(action, delayMs);
        }
    }

    static void removeCallbacksOnMainThread(Runnable action) {
        if (action == null) {
            return;
        }
        Handler handler = mainHandler();
        if (handler != null) {
            handler.removeCallbacks(action);
        }
    }

    public static View findFlutterView(Activity activity) {
        if (activity == null) {
            return null;
        }
        if (cachedActivityRef.get() == activity) {
            View cached = cachedFlutterViewRef.get();
            if (cached != null) {
                try {
                    if (cached.isAttachedToWindow()) {
                        return cached;
                    }
                } catch (Throwable ignored) {
                    return cached;
                }
            }
        }

        View root = null;
        try {
            root = activity.findViewById(android.R.id.content);
        } catch (Throwable ignored) {
        }
        if (root == null) {
            try {
                Window window = activity.getWindow();
                if (window != null) {
                    root = window.getDecorView();
                }
            } catch (Throwable ignored) {
            }
        }
        if (root == null) {
            return null;
        }

        View providerFallback = null;
        ArrayDeque<View> queue = new ArrayDeque<>();
        queue.add(root);

        while (!queue.isEmpty()) {
            View current = queue.poll();
            if (current == null) {
                continue;
            }
            if (isLikelyFlutterView(current)) {
                cachedActivityRef = new WeakReference<>(activity);
                cachedFlutterViewRef = new WeakReference<>(current);
                return current;
            }
            if (providerFallback == null && hasCustomAccessibilityProvider(current)) {
                providerFallback = current;
            }
            if (current instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) current;
                int count = group.getChildCount();
                for (int i = 0; i < count; i++) {
                    View child = group.getChildAt(i);
                    if (child != null) {
                        queue.add(child);
                    }
                }
            }
        }
        return providerFallback;
    }

    private static boolean isLikelyFlutterView(View view) {
        Class<?> viewClass = view.getClass();
        String topName = viewClass.getName();
        if (topName.startsWith("android.") || topName.startsWith("com.android.internal.")) {
            return false;
        }
        for (Class<?> cls = viewClass; cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            String name = cls.getName();
            if (name.endsWith(".FlutterView") || name.endsWith("$FlutterView")) {
                return true;
            }
        }
        try {
            for (ReflectMethod m : Reflect.methods(viewClass)) {
                if ("getAttachedFlutterEngine".equals(m.getName()) && m.getParameterTypes().length == 0) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean hasCustomAccessibilityProvider(View view) {
        try {
            if (view.getAccessibilityNodeProvider() == null) {
                return false;
            }
            String name = view.getClass().getName();
            return !name.startsWith("android.widget.")
                    && !name.startsWith("android.view.")
                    && !name.startsWith("com.android.internal.");
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void syncNotificationChannel(Context context, String name, String desc) {
        if (context == null) {
            return;
        }
        String safeName = (name != null && !name.trim().isEmpty())
                ? name.trim()
                : TdtuRuntimeConfig.notificationChannelName;
        String safeDesc = (desc != null && !desc.trim().isEmpty())
                ? desc.trim()
                : TdtuRuntimeConfig.notificationChannelDescription;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                Api26NotificationHelper.syncChannel(context, NOTIFICATION_CHANNEL_ID, safeName, safeDesc);
            } catch (Throwable ignored) {
            }
        }
    }

    @TargetApi(Build.VERSION_CODES.O)
    private static final class Api26NotificationHelper {
        static void syncChannel(Context context, String channelId, String name, String desc) {
            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager == null) {
                return;
            }
            NotificationChannel existing = manager.getNotificationChannel(channelId);
            if (existing == null) {
                return;
            }
            NotificationChannel updated = new NotificationChannel(channelId, name, existing.getImportance());
            updated.setDescription(desc);
            manager.createNotificationChannel(updated);
        }
    }
}
