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
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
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
    private static final long AUTO_SEND_DELAY_MS = 180L;
    private static final Handler MAIN = createMainHandler();
    private static final Runnable DISPATCH_RUNNABLE = LocketQuickSnap::dispatchSend;
    private static final ConcurrentHashMap<Class<?>, Gl2Fields> GL2_FIELD_CACHE = new ConcurrentHashMap<>();

    private static final String[] LOCALIZED_SEND_DESCRIPTIONS = {
        "send", "gửi", "envoyer", "enviar", "senden", "invia", "送信", "보내기", "发送", "發送"
    };
    private static final Object STATE_LOCK = new Object();

    private static volatile WeakReference<Activity> hostActivity = new WeakReference<>(null);
    private static volatile WeakReference<Object> sendReactor = new WeakReference<>(null);
    private static boolean wasReviewOpen;
    private static boolean sendDispatchedForCurrentReview;
    private static volatile DispatchScheduler schedulerForTest;

    public interface DispatchScheduler {
        void schedule(Runnable runnable, long delayMs);

        void cancel(Runnable runnable);
    }

    public static void setSchedulerForTest(DispatchScheduler scheduler) {
        schedulerForTest = scheduler;
    }

    public static void resetForTest() {
        cancelPendingDispatch();
        schedulerForTest = null;
        hostActivity = new WeakReference<>(null);
        sendReactor = new WeakReference<>(null);
        synchronized (STATE_LOCK) {
            wasReviewOpen = false;
            sendDispatchedForCurrentReview = false;
        }
    }

    private static final class Gl2Fields {
        final Field a;
        final Field n;

        Gl2Fields(Field a, Field n) {
            this.a = a;
            this.n = n;
        }
    }

    private LocketQuickSnap() {}

    private static Handler createMainHandler() {
        try {
            Looper looper = Looper.getMainLooper();
            return looper != null ? new Handler(looper) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void setHostActivity(Activity activity) {
        hostActivity = new WeakReference<>(activity);
    }

    /** Called from the send reactor lambda construction (`qf` kind 3). */
    public static void captureSendReactor(Object thiz, Object arg1, Object arg2, Object arg3, Object arg4,
            Object arg5, byte kind) {
        if (kind == 3 && thiz != null) {
            sendReactor = new WeakReference<>(thiz);
        }
    }

    public static void onCameraState(Object gl2) {
        if (!LocketSettings.isQuickSnapActive()) {
            synchronized (STATE_LOCK) {
                wasReviewOpen = false;
                sendDispatchedForCurrentReview = false;
            }
            cancelPendingDispatch();
            return;
        }
        boolean reviewOpen = readReviewOpen(gl2);
        boolean shouldSchedule = false;
        boolean shouldCancel = false;
        synchronized (STATE_LOCK) {
            boolean prevReviewOpen = wasReviewOpen;
            wasReviewOpen = reviewOpen;
            if (reviewOpen && !prevReviewOpen && !sendDispatchedForCurrentReview) {
                sendDispatchedForCurrentReview = true;
                shouldSchedule = true;
            } else if (!reviewOpen) {
                sendDispatchedForCurrentReview = false;
                shouldCancel = true;
            }
        }
        if (shouldSchedule) {
            scheduleDispatch(AUTO_SEND_DELAY_MS);
        } else if (shouldCancel) {
            cancelPendingDispatch();
        }
    }

    private static void scheduleDispatch(long delayMs) {
        DispatchScheduler testScheduler = schedulerForTest;
        if (testScheduler != null) {
            testScheduler.cancel(DISPATCH_RUNNABLE);
            testScheduler.schedule(DISPATCH_RUNNABLE, delayMs);
            return;
        }
        if (MAIN != null) {
            MAIN.removeCallbacks(DISPATCH_RUNNABLE);
            MAIN.postDelayed(DISPATCH_RUNNABLE, delayMs);
        }
    }

    private static void cancelPendingDispatch() {
        DispatchScheduler testScheduler = schedulerForTest;
        if (testScheduler != null) {
            testScheduler.cancel(DISPATCH_RUNNABLE);
            return;
        }
        if (MAIN != null) {
            MAIN.removeCallbacks(DISPATCH_RUNNABLE);
        }
    }

    public static void dispatchSendForTest() {
        dispatchSend();
    }

    static void dispatchSend() {
        boolean reviewOpen;
        synchronized (STATE_LOCK) {
            reviewOpen = wasReviewOpen;
        }
        if (!reviewOpen || !LocketSettings.isQuickSnapActive()) {
            return;
        }
        Object reactor = sendReactor.get();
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
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed() && activity.getWindow() != null) {
            View decor = activity.getWindow().getDecorView();
            if (decor != null) {
                ArrayList<View> found = new ArrayList<>();
                decor.findViewsWithText(found, "Send", View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                for (View v : found) {
                    if (v.isShown() && v.performClick()) {
                        LocketLogger.d(TAG, "QuickSnap auto-sent via Send button");
                        return;
                    }
                }
                View fallback = findLocalizedSendButton(decor, 0);
                if (fallback != null && fallback.performClick()) {
                    LocketLogger.d(TAG, "QuickSnap auto-sent via localized Send button");
                    return;
                }
            }
        }
        LocketLogger.d(TAG, "QuickSnap: Send action not available yet");
    }

    private static View findLocalizedSendButton(View view, int depth) {
        if (view == null || depth > 20 || !view.isShown()) {
            return null;
        }
        if (view.isClickable()) {
            CharSequence desc = view.getContentDescription();
            if (desc != null && matchesSendDescription(desc.toString())) {
                return view;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                View match = findLocalizedSendButton(group.getChildAt(i), depth + 1);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    static boolean matchesSendDescription(String description) {
        if (description == null || description.isEmpty()) {
            return false;
        }
        String normalized = description.trim().toLowerCase(Locale.ROOT);
        for (String keyword : LOCALIZED_SEND_DESCRIPTIONS) {
            if (normalized.equals(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static boolean readReviewOpen(Object gl2) {
        if (gl2 == null) {
            return false;
        }
        Gl2Fields fields = resolveGl2Fields(gl2.getClass());
        return readBooleanField(gl2, fields.a) || readBooleanField(gl2, fields.n);
    }

    private static Gl2Fields resolveGl2Fields(Class<?> clazz) {
        Gl2Fields cached = GL2_FIELD_CACHE.get(clazz);
        if (cached != null) {
            return cached;
        }
        // 2.6.2 wm2 (CaptureUi): a = review, n = videoReview; g is fastPhotoCapture.
        Gl2Fields resolved = new Gl2Fields(findDeclaredBooleanField(clazz, "a"), findDeclaredBooleanField(clazz, "n"));
        Gl2Fields existing = GL2_FIELD_CACHE.putIfAbsent(clazz, resolved);
        return existing != null ? existing : resolved;
    }

    private static Field findDeclaredBooleanField(Class<?> clazz, String name) {
        try {
            Field f = clazz.getDeclaredField(name);
            if (f.getType() == boolean.class) {
                f.setAccessible(true);
                return f;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean readBooleanField(Object target, Field field) {
        if (field == null) {
            return false;
        }
        try {
            return field.getBoolean(target);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
