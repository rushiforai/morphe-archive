package app.morphe.extension.syncforreddit.ui.glass;

import android.app.Activity;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.Window;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Where on the screen the reader last touched, so a sheet opened by that touch can open from it.
 *
 * <p>The screen's window callback is wrapped in one that notes every touch going down and hands
 * everything on unchanged, so nothing is taken away from Sync. The wrapper is a proxy over the
 * whole interface, so a method added to it in a later Android is handed on as well.
 */
final class GlassTouch {
    /** How long after a touch a sheet still counts as opened by it. */
    private static final long FRESH_MS = 1500;

    private static float x;
    private static float y;
    private static long at;

    private static final Set<Activity> wrapped = Collections.newSetFromMap(new WeakHashMap<>());

    private GlassTouch() {}

    static void follow(Activity activity) {
        if (wrapped.contains(activity)) {
            return;
        }
        try {
            Window window = activity.getWindow();
            Window.Callback theirs = window.getCallback();
            if (theirs == null) {
                return;
            }
            Window.Callback ours = (Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(),
                    new Class<?>[] {Window.Callback.class},
                    (proxy, method, args) -> {
                        if ("dispatchTouchEvent".equals(method.getName()) && args != null
                                && args.length == 1 && args[0] instanceof MotionEvent) {
                            MotionEvent event = (MotionEvent) args[0];
                            if (event.getActionMasked() == MotionEvent.ACTION_DOWN
                                    || event.getActionMasked() == MotionEvent.ACTION_UP) {
                                x = event.getRawX();
                                y = event.getRawY();
                                at = SystemClock.uptimeMillis();
                            }
                        }
                        try {
                            return method.invoke(theirs, args);
                        } catch (InvocationTargetException ex) {
                            throw ex.getCause();
                        }
                    });
            window.setCallback(ours);
            wrapped.add(activity);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not follow touches on " + activity + ": " + ex);
        }
    }

    /** @return Where the last touch was on the screen, or null if it was too long ago. */
    static float[] recent() {
        if (at == 0 || SystemClock.uptimeMillis() - at > FRESH_MS) {
            return null;
        }
        return new float[] {x, y};
    }
}
