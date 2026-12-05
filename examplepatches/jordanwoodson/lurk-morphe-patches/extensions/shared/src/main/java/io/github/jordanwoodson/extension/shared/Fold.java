package io.github.jordanwoodson.extension.shared;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The fold of a foldable, as it lies in one activity's window.
 *
 * Android tells an app about the fold through the window extensions library that foldables ship
 * ({@code androidx.window.extensions}, which the three apps name in their manifests because they bundle Jetpack
 * WindowManager). Their own copy of Jetpack WindowManager is renamed by R8, so this asks the device's library
 * itself, by its public names: where the fold is in the window and whether the device is flat or half open. A
 * device without the library, or without a fold, never reports one, and nothing here does anything.
 */
public final class Fold {
    /** Told on the main thread when the fold in an activity's window moved, appeared or went away. */
    public interface Listener {
        void changed(Activity activity);
    }

    /** {@code FoldingFeature.STATE_HALF_OPENED}. */
    private static final int HALF_OPENED = 2;
    private static final String EXTENSIONS = "androidx.window.extensions.";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Activity, Watch> WATCHES = new WeakHashMap<>();

    private Fold() {
    }

    /**
     * Follows the fold in this activity's window until the activity is destroyed. Main thread. A second call for
     * the same activity only replaces its listener.
     */
    public static void watch(Activity activity, Listener listener) {
        // The library came with Android 12L; the calls below are the ones every version of it since has.
        if (activity == null || listener == null || Build.VERSION.SDK_INT < 32) return;
        Watch watch = WATCHES.get(activity);
        if (watch != null) {
            watch.listener = listener;
            return;
        }
        try {
            watch = new Watch(activity, listener);
            WATCHES.put(activity, watch);
            watch.start();
        } catch (ClassNotFoundException e) {
            WATCHES.remove(activity);  // no foldable library on this device
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            WATCHES.remove(activity);
            Logger.d("fold: " + e);
        }
    }

    /**
     * The fold when it lies across this activity's window from left to right and the device is half open: the
     * posture with one half flat on a table and the other standing up. In the window's coordinates; its height is 0
     * for a folding screen and the hinge's width for two screens. Null in every other posture.
     */
    public static Rect tabletop(Activity activity) {
        Watch watch = WATCHES.get(activity);
        if (watch == null || watch.bounds == null || watch.state != HALF_OPENED) return null;
        Rect bounds = watch.bounds;
        return bounds.width() > bounds.height() ? new Rect(bounds) : null;
    }

    /** One activity's registration with the device's window layout component. */
    private static final class Watch implements InvocationHandler, Application.ActivityLifecycleCallbacks {
        private final Activity activity;
        Listener listener;
        Rect bounds;
        int state;
        private Object component;
        private Object consumer;
        private Method remove;

        Watch(Activity activity, Listener listener) {
            this.activity = activity;
            this.listener = listener;
        }

        void start() throws ReflectiveOperationException {
            Object extensions = Class.forName(EXTENSIONS + "WindowExtensionsProvider")
                    .getMethod("getWindowExtensions").invoke(null);
            component = Class.forName(EXTENSIONS + "WindowExtensions")
                    .getMethod("getWindowLayoutComponent").invoke(extensions);
            if (component == null) throw new ClassNotFoundException("no window layout component");
            Class<?> api = Class.forName(EXTENSIONS + "layout.WindowLayoutComponent");
            try {
                // The library's own consumer type, since its second version.
                Class<?> type = Class.forName(EXTENSIONS + "core.util.function.Consumer");
                Method add = api.getMethod("addWindowLayoutInfoListener", Context.class, type);
                remove = api.getMethod("removeWindowLayoutInfoListener", type);
                consumer = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, this);
                add.invoke(component, activity, consumer);
            } catch (ClassNotFoundException | NoSuchMethodException first) {
                Method add = api.getMethod("addWindowLayoutInfoListener", Activity.class,
                        java.util.function.Consumer.class);
                remove = api.getMethod("removeWindowLayoutInfoListener", java.util.function.Consumer.class);
                consumer = (java.util.function.Consumer<Object>) this::accept;
                add.invoke(component, activity, consumer);
            }
            activity.registerActivityLifecycleCallbacks(this);
        }

        /** The library's consumer: its one method, and the three of Object the library's maps call. */
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            switch (method.getName()) {
                case "accept":
                    accept(args == null || args.length == 0 ? null : args[0]);
                    return null;
                case "equals":
                    return args != null && args.length == 1 && proxy == args[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return "Lurk fold watch";
                default:
                    return null;
            }
        }

        /** A new window layout: the folds in the window, on whichever thread the library calls from. */
        private void accept(Object layout) {
            Rect found = null;
            int foundState = 0;
            try {
                if (layout != null) {
                    Class<?> fold = Class.forName(EXTENSIONS + "layout.FoldingFeature");
                    Object features = Class.forName(EXTENSIONS + "layout.WindowLayoutInfo")
                            .getMethod("getDisplayFeatures").invoke(layout);
                    if (features instanceof List) {
                        for (Object feature : (List<?>) features) {
                            if (!fold.isInstance(feature)) continue;
                            found = (Rect) fold.getMethod("getBounds").invoke(feature);
                            foundState = (Integer) fold.getMethod("getState").invoke(feature);
                            break;
                        }
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                Logger.d("fold: " + e);
            }
            Rect newBounds = found == null ? null : new Rect(found);
            int newState = foundState;
            MAIN.post(() -> {
                if (newState == state && (newBounds == null ? bounds == null : newBounds.equals(bounds))) return;
                bounds = newBounds;
                state = newState;
                if (Logger.debug()) {
                    Logger.d("fold: " + (bounds == null ? "none" : bounds.toShortString()
                            + (state == HALF_OPENED ? " half open" : " flat")));
                }
                try {
                    listener.changed(activity);
                } catch (RuntimeException e) {
                    Logger.d("fold: " + e);
                }
            });
        }

        @Override
        public void onActivityDestroyed(Activity destroyed) {
            if (destroyed != activity) return;
            activity.unregisterActivityLifecycleCallbacks(this);
            WATCHES.remove(activity);
            try {
                remove.invoke(component, consumer);
            } catch (ReflectiveOperationException | RuntimeException e) {
                Logger.d("fold: " + e);
            }
        }

        @Override
        public void onActivityCreated(Activity a, Bundle state) {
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
        public void onActivitySaveInstanceState(Activity a, Bundle state) {
        }
    }
}
