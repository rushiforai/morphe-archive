package fr.josselinonduty.snapchat;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Developer mode: writes what the app does to logcat (tag SnapDev) and nowhere else. It logs
 * activity lifecycle, taps and swipes (the views' ids, never their text), the views that
 * appear and disappear, every gRPC call, the HTTP responses and the analytics uploads.
 * Every entry point does nothing while the switch is off.
 */
public final class Developer implements Application.ActivityLifecycleCallbacks {
    private static final String TAG = "SnapDev";
    private static final int MAX_VIEWS = 6000;
    private static final int MAX_NAMES = 12;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Set<String> shown = new TreeSet<>();
    private Runnable pending;

    static boolean on() {
        return Features.isOn(Features.DEVELOPER);
    }

    static void register(Application app) {
        app.registerActivityLifecycleCallbacks(new Developer());
        if (on()) {
            StringBuilder out = new StringBuilder("switches");
            for (Map.Entry<String, ?> entry : Features.prefs(app).getAll().entrySet()) {
                out.append(' ').append(entry.getKey()).append('=').append(entry.getValue());
            }
            Log.i(TAG, out.toString());
        }
    }

    // Hooks called from patched bytecode.

    /** Every gRPC call, called first by the three entry points of the gRPC service. */
    public static void grpc(String path) {
        if (!on()) return;
        StackTraceElement[] stack = new Throwable().getStackTrace();
        String kind = stack.length > 1 ? stack[1].getMethodName() : "?";
        String caller = stack.length > 2 ? stack[2].getClassName() + "." + stack[2].getMethodName() : "?";
        Log.i(TAG, "grpc " + kind + " " + path + " from " + caller);
    }

    /** An HTTP response started (Cronet). The URL is not known here, only the outcome. */
    public static void http(int status, String protocol) {
        if (on()) Log.i(TAG, "http response " + status + " " + protocol);
    }

    /** An HTTP redirect: only the host is logged. */
    public static void redirect(String location) {
        if (!on()) return;
        String host = location == null ? null : Uri.parse(location).getHost();
        Log.i(TAG, "http redirect to " + host);
    }

    /** An analytics batch is about to be uploaded. */
    public static void analytics() {
        if (on()) Log.i(TAG, "analytics upload");
    }

    // Lifecycle and screens.

    private static String name(Activity activity) {
        return activity.getClass().getName();
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle state) {
        if (!on()) return;
        Intent intent = activity.getIntent();
        StringBuilder out = new StringBuilder("created ").append(name(activity));
        if (intent != null) {
            out.append(" action=").append(intent.getAction());
            Uri data = intent.getData();
            if (data != null) out.append(" data=").append(data.getScheme()).append("://").append(data.getHost());
            if (intent.getExtras() != null) out.append(" extras=").append(intent.getExtras().keySet());
        }
        Log.i(TAG, out.toString());
        watchInput(activity);
    }

    @Override
    public void onActivityStarted(Activity activity) {
        if (on()) Log.i(TAG, "started " + name(activity));
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (!on()) return;
        Log.i(TAG, "resumed " + name(activity));
        watchViews(activity);
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (on()) Log.i(TAG, "paused " + name(activity));
    }

    @Override
    public void onActivityStopped(Activity activity) {
        if (on()) Log.i(TAG, "stopped " + name(activity));
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle state) {}

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (on()) Log.i(TAG, "destroyed " + name(activity));
    }

    // Taps, swipes and keys: the window callback is wrapped, everything is forwarded as is.

    private void watchInput(Activity activity) {
        final Window window = activity.getWindow();
        final Window.Callback target = window.getCallback();
        if (target == null || Proxy.isProxyClass(target.getClass())) return;
        final float[] down = new float[2];
        window.setCallback((Window.Callback) Proxy.newProxyInstance(
                Window.Callback.class.getClassLoader(), new Class<?>[] {Window.Callback.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args)
                            throws Throwable {
                        try {
                            if (on() && args != null && args.length == 1) {
                                if (args[0] instanceof MotionEvent) {
                                    touch(window, (MotionEvent) args[0], down);
                                } else if (args[0] instanceof KeyEvent && ((KeyEvent) args[0]).getAction() == KeyEvent.ACTION_UP) {
                                    Log.i(TAG, "key " + KeyEvent.keyCodeToString(((KeyEvent) args[0]).getKeyCode()));
                                }
                            }
                        } catch (RuntimeException error) {
                            Log.w(TAG, "input", error);
                        }
                        try {
                            return method.invoke(target, args);
                        } catch (InvocationTargetException error) {
                            throw error.getCause();
                        }
                    }
                }));
    }

    private static void touch(Window window, MotionEvent event, float[] down) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            down[0] = event.getX();
            down[1] = event.getY();
        } else if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            float dx = event.getX() - down[0];
            float dy = event.getY() - down[1];
            boolean swipe = Math.abs(dx) > 80 || Math.abs(dy) > 80;
            View hit = hit(window.getDecorView(), event.getRawX(), event.getRawY());
            Log.i(TAG, (swipe ? "swipe dx=" + (int) dx + " dy=" + (int) dy : "tap")
                    + " at " + (int) event.getX() + "," + (int) event.getY() + " on " + chain(hit));
        }
    }

    /** The deepest visible view under a screen point. */
    private static View hit(View view, float x, float y) {
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        if (view.getVisibility() != View.VISIBLE
                || x < at[0] || y < at[1] || x >= at[0] + view.getWidth() || y >= at[1] + view.getHeight()) {
            return null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View inner = hit(group.getChildAt(i), x, y);
                if (inner != null) return inner;
            }
        }
        return view;
    }

    private static String id(View view) {
        if (view.getId() == View.NO_ID) return "";
        try {
            return "#" + view.getResources().getResourceEntryName(view.getId());
        } catch (RuntimeException error) {
            return "#" + Integer.toHexString(view.getId());
        }
    }

    /** The view and up to four ancestors, as Class#id. */
    private static String chain(View view) {
        if (view == null) return "nothing";
        StringBuilder out = new StringBuilder();
        Object node = view;
        for (int i = 0; i < 5 && node instanceof View; i++, node = ((View) node).getParent()) {
            if (i > 0) out.append(" < ");
            out.append(node.getClass().getSimpleName()).append(id((View) node));
        }
        return out.toString();
    }

    // Views: after the layout settles, log the named views that appeared and disappeared.

    private void watchViews(final Activity activity) {
        final View root = activity.getWindow().getDecorView();
        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            if (!on()) return;
            if (pending != null) handler.removeCallbacks(pending);
            pending = () -> diff(root);
            handler.postDelayed(pending, 400);
        });
    }

    private void diff(View root) {
        Set<String> now = new TreeSet<>();
        int[] budget = {MAX_VIEWS};
        collect(root, now, budget);
        Set<String> added = new TreeSet<>(now);
        added.removeAll(shown);
        Set<String> removed = new TreeSet<>(shown);
        removed.removeAll(now);
        shown = now;
        if (added.isEmpty() && removed.isEmpty()) return;
        Log.i(TAG, "views +" + cap(added) + " -" + cap(removed));
    }

    private static String cap(Set<String> names) {
        StringBuilder out = new StringBuilder("[");
        int count = 0;
        for (String name : names) {
            if (count++ == MAX_NAMES) {
                out.append(", ... ").append(names.size() - MAX_NAMES).append(" more");
                break;
            }
            if (count > 1) out.append(", ");
            out.append(name);
        }
        return out.append(']').toString();
    }

    private static void collect(View view, Set<String> names, int[] budget) {
        if (budget[0]-- <= 0 || view.getVisibility() != View.VISIBLE) return;
        String id = id(view);
        if (!id.isEmpty() && view.getWidth() > 0 && view.getHeight() > 0) names.add(id.substring(1));
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), names, budget);
        }
    }
}
