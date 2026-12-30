package app.morphe.extension.syncforreddit.http;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BaseSettings;
import okhttp3.Interceptor;
import okhttp3.Response;

/**
 * Says in the log when Sync has finished loading what is on the screen, in debug mode only.
 *
 * <p>Written for the documentation's screenshots, which are taken on a slow emulator in CI and
 * came out showing a spinner, or a blank where a picture goes, when taken on a timer. Loading is
 * over when no request Sync made is still waiting for its answer, and no refresh spinner or
 * picture viewer spinner is showing on the screen in front, for a whole second. Each time that
 * becomes true the log says {@code loading: idle} with a count, and {@code loading: busy} when it
 * stops being true, so a script can wait for the next idle after whatever it did.
 *
 * <p>Nothing runs unless Morphe's debug logging is on: the interceptor only counts, and the check
 * of the screen is never started.
 */
public final class LoadingState implements Interceptor {
    private static final AtomicInteger waiting = new AtomicInteger();

    /** How long nothing has to be loading before it is said to be over. */
    private static final long STILL_MS = 1000;

    private static final long EVERY_MS = 250;

    @Nullable
    private static WeakReference<Activity> front;

    private static boolean started;
    private static boolean idle;
    private static long quietSince;
    private static int idles;

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        if (!debugging()) {
            return chain.proceed(chain.request());
        }
        start();
        waiting.incrementAndGet();
        try {
            return chain.proceed(chain.request());
        } finally {
            waiting.decrementAndGet();
        }
    }

    private static boolean debugging() {
        try {
            return BaseSettings.DEBUG.get();
        } catch (Throwable ex) {
            return false;
        }
    }

    private static synchronized void start() {
        if (started) {
            return;
        }
        Context context = Utils.getContext();
        Context app = context == null ? null : context.getApplicationContext();
        if (!(app instanceof Application)) {
            return;
        }
        started = true;
        ((Application) app).registerActivityLifecycleCallbacks(
                new Application.ActivityLifecycleCallbacks() {
                    @Override
                    public void onActivityResumed(@NonNull Activity activity) {
                        front = new WeakReference<>(activity);
                    }

                    @Override public void onActivityCreated(@NonNull Activity a, Bundle s) {}
                    @Override public void onActivityStarted(@NonNull Activity a) {}
                    @Override public void onActivityPaused(@NonNull Activity a) {}
                    @Override public void onActivityStopped(@NonNull Activity a) {}
                    @Override public void onActivitySaveInstanceState(@NonNull Activity a,
                                                                      @NonNull Bundle s) {}
                    @Override public void onActivityDestroyed(@NonNull Activity a) {}
                });
        Handler main = new Handler(Looper.getMainLooper());
        main.post(new Runnable() {
            @Override
            public void run() {
                check();
                main.postDelayed(this, EVERY_MS);
            }
        });
    }

    private static void check() {
        long now = SystemClock.uptimeMillis();
        boolean busy = waiting.get() > 0 || spinning();
        if (busy) {
            quietSince = 0;
            if (idle) {
                idle = false;
                Logger.printDebug(() -> "loading: busy");
            }
            return;
        }
        if (quietSince == 0) {
            quietSince = now;
        }
        if (!idle && now - quietSince >= STILL_MS) {
            idle = true;
            int count = ++idles;
            Logger.printDebug(() -> "loading: idle " + count);
        }
    }

    /** Whether a spinner of Sync's is showing on the screen in front. */
    private static boolean spinning() {
        Activity activity = front == null ? null : front.get();
        if (activity == null || activity.getWindow() == null) {
            return false;
        }
        return spinnerIn(activity.getWindow().getDecorView());
    }

    private static boolean spinnerIn(View view) {
        if (!view.isShown()) {
            return false;
        }
        String name = view.getClass().getSimpleName();
        // The viewer's own spinner, while a picture or a video is being fetched.
        if (name.equals("ImageProgressBar")) {
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            // A pull to refresh: its circle is the one picture among the layout's children, and
            // is shown only while it is turning.
            boolean refresh = name.endsWith("SwipeRefreshLayout");
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (refresh && child instanceof ImageView && child.isShown()
                        && child.getAlpha() > 0 && child.getScaleX() > 0.1f) {
                    return true;
                }
                if (spinnerIn(child)) {
                    return true;
                }
            }
        }
        return false;
    }
}
