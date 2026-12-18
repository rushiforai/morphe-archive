package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Quick Snap (Instagram instant style): when enabled, capturing a photo
 * automatically triggers the stock Send reactor as soon as the compose/review
 * state opens, pushing the Locket immediately without extra taps.
 */
@SuppressWarnings("unused")
public final class LocketQuickSnap {
    private static final String TAG = "LocketQuickSnap";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile WeakReference<Activity> hostActivity = new WeakReference<>(null);
    private static volatile Object latestCameraState;
    private static volatile Object sendReactor;
    private static volatile boolean wasReviewOpen;
    private static volatile boolean sendDispatchedForCurrentReview;

    private LocketQuickSnap() {
    }

    public static void setHostActivity(Activity activity) {
        hostActivity = new WeakReference<>(activity);
    }

    public static void captureSendReactor(Object reactor) {
        if (reactor == null) {
            return;
        }
        try {
            Field kindField = reactor.getClass().getField("a");
            Object kind = kindField.get(reactor);
            if (kind instanceof Number && ((Number) kind).intValue() == 3) {
                sendReactor = reactor;
            }
        } catch (Throwable ignored) {
        }
    }

    /** Called from the send reactor lambda construction (`qf` kind 3). */
    public static void captureSendReactor(Object thiz, Object arg1, Object arg2,
                                          Object arg3, Object arg4, Object arg5, byte kind) {
        if (kind == 3 && thiz != null) {
            sendReactor = thiz;
        }
    }

    public static void onCameraState(Object gl2, Object sendCallback) {
        if (sendCallback != null) {
            sendReactor = sendCallback;
        }
        onCameraState(gl2);
    }

    public static void onCameraState(Object gl2) {
        latestCameraState = gl2;
        if (!LocketSettings.isQuickSnapActive()) {
            wasReviewOpen = false;
            sendDispatchedForCurrentReview = false;
            return;
        }
        boolean reviewOpen = readGl2Boolean(gl2, "a") || readGl2Boolean(gl2, "g");
        if (reviewOpen && !wasReviewOpen && !sendDispatchedForCurrentReview) {
            sendDispatchedForCurrentReview = true;
            MAIN.postDelayed(LocketQuickSnap::dispatchSend, 180L);
        } else if (!reviewOpen) {
            sendDispatchedForCurrentReview = false;
        }
        wasReviewOpen = reviewOpen;
    }

    public static void onShutterPressed(Activity activity) {
        if (LocketSettings.isQuickSnapActive()) {
            sendDispatchedForCurrentReview = false;
        }
    }

    private static void dispatchSend() {
        if (!LocketSettings.isQuickSnapActive()) {
            return;
        }
        Object reactor = sendReactor;
        if (reactor != null) {
            try {
                Method invoke = reactor.getClass().getMethod("invoke");
                invoke.setAccessible(true);
                invoke.invoke(reactor);
                LocketLogger.d(TAG, "QuickSnap auto-sent captured Locket via reactor");
                return;
            } catch (Throwable t) {
                LocketLogger.e(TAG, "QuickSnap reactor send failed, trying UI fallback", t);
            }
        }
        Activity activity = hostActivity.get();
        if (activity != null && activity.getWindow() != null) {
            View decor = activity.getWindow().getDecorView();
            ArrayList<View> found = new ArrayList<>();
            decor.findViewsWithText(found, "Send", View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
            for (View v : found) {
                if (v.isShown() && v.performClick()) {
                    LocketLogger.d(TAG, "QuickSnap auto-sent via Send button");
                    return;
                }
            }
        }
        LocketLogger.d(TAG, "QuickSnap: Send action not available yet");
    }

    private static boolean readGl2Boolean(Object gl2, String fieldName) {
        if (gl2 == null) {
            return false;
        }
        try {
            Field f = gl2.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.getBoolean(gl2);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
