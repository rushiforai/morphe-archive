package app.template.extension.zalo.call;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * "Confirm before calling": asks before a voice, video or group call is placed.
 *
 * <p>Two hooks (see ConfirmBeforeCallingPatch) at the entry of Zalo's UI-side call funnels
 * {@code klf.a0(Object)} (every 1-1 call, params {@code jlf}) and {@code olf.a0(Object)} (every group call
 * start, params {@code nlf}). The hook calls {@link #shouldBlock} / {@link #shouldBlockGroup}; true makes the
 * method return at once. On "Call" the same method is invoked again by reflection with the same params and a
 * short-lived confirm token, so the second pass (and a deferred replay by Zalo's VoIP queue) goes straight
 * through.
 *
 * <p>Never blocks silently: a reflection failure, a sheet failure or no usable Activity within 10 s all let the call through.
 *
 * <p>Zalo 26.12.01 members read reflectively, all checked at patch time by ConfirmBeforeCallingPatch:
 * {@code jlf}: a String callee uid, b String display name, c String avatar URL, d boolean isVideo, e int source;
 * {@code nlf}: a ArrayList partners, b int groupId, c String groupName, d String group avatar URL, e int source.
 */
public final class CallConfirm {
    private CallConfirm() { }

    private static final String TAG = "CallConfirm";
    private static final Patch PATCH = Patch.CONFIRM_BEFORE_CALLING;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** A confirmed call may be replayed by Zalo (cold-start queue) within this window without asking again. */
    static final long TOKEN_MS = 15_000L;

    private static final int[] DENIED_SOURCES = { 0, 61, 62, 63, 64 };
    private static final int[] DENIED_GROUP_SOURCES = { 10 };

    /** How long a request waits for a usable activity (bring-to-front) before the call goes through unasked. */
    static final long WAIT_MS = 10_000L;

    /** Activities that finish right after the hook (trampolines) or cannot host the sheet. */
    private static final String[] UNUSABLE_CLASSES = { "IntentHandlerActivity", "IntentHandlerBaseActivity", "PasscodeActivity" };

    private static final Map<String, Long> TOKENS = new HashMap<>();
    private static volatile WeakReference<Activity> top = new WeakReference<>(null);
    private static boolean installed;
    /** Key of the request in flight (waiting or on screen), so a second tap does not stack another one. */
    private static String pendingKey;
    /** Main thread only: the request waiting for a usable activity, and its fail-open timer. */
    private static Request waiting;
    private static Runnable waitTimeout;

    private static final class Request {
        String key;
        Object useCase;
        Object params;
        String methodName;
        CallConfirmSheet.Spec spec;
    }

    /** Called from {@code MainApplication.attachBaseContext}, in every process. */
    public static void install(Context context) {
        try {
            if (!(context instanceof Application)) return;
            synchronized (CallConfirm.class) {
                if (installed) return;
                installed = true;
            }
            ((Application) context).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityResumed(Activity activity) {
                    top = new WeakReference<>(activity);
                    MAIN.post(() -> showWaiting(activity));
                }
                @Override public void onActivityPaused(Activity activity) {
                    if (top.get() == activity) top = new WeakReference<>(null);
                }
                @Override public void onActivityCreated(Activity activity, Bundle state) { }
                @Override public void onActivityStarted(Activity activity) { }
                @Override public void onActivityStopped(Activity activity) { }
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
                @Override public void onActivityDestroyed(Activity activity) { }
            });
        } catch (Throwable failure) {
            NezumiLog.swallowed(PATCH, TAG, "activity tracking not registered", failure);
        }
    }

    /** The resumed activity, finishing or not. */
    private static Activity resumed() {
        Activity activity = top.get();
        return activity == null || activity.isDestroyed() ? null : activity;
    }

    private static boolean usable(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed()
            && !isUnusableClass(activity.getClass().getName());
    }

    // ---- Hooks ----

    /** Hook of {@code klf.a0}: true = do not place the call now (the sheet decides). */
    public static boolean shouldBlock(Object useCase, Object params, String methodName) {
        return decide(false, useCase, params, methodName);
    }

    /** Hook of {@code olf.a0}: true = do not start the group call now (the sheet decides). */
    public static boolean shouldBlockGroup(Object useCase, Object params, String methodName) {
        return decide(true, useCase, params, methodName);
    }

    private static boolean decide(boolean group, Object useCase, Object params, String methodName) {
        try {
            if (useCase == null || params == null || methodName == null) return false;
            Activity probe = resumed();
            Context context = probe != null ? probe : ZaloEnv.appContext(PATCH);
            if (context == null || !NezumiPrefs.bool(context, NezumiPrefs.CONFIRM_BEFORE_CALLING, true)) return false;
            String key;
            int source;
            CallConfirmSheet.Spec spec = new CallConfirmSheet.Spec();
            spec.group = group;
            Class<?> type = params.getClass();
            if (group) {
                Integer groupId = readInt(type, params, "b");
                Integer groupSource = readInt(type, params, "e");
                if (groupId == null || groupSource == null) return failedOpen("group params unreadable");
                key = groupKey(groupId);
                spec.name = readString(type, params, "c");
                spec.avatarUrl = readString(type, params, "d");
                spec.members = readListSize(type, params, "a");
                source = groupSource;
            } else {
                String uid = readString(type, params, "a");
                Boolean isVideo = readBoolean(type, params, "d");
                Integer callSource = readInt(type, params, "e");
                if (uid == null || isVideo == null || callSource == null) return failedOpen("call params unreadable");
                spec.video = isVideo;
                key = oneToOneKey(uid, spec.video);
                spec.name = readString(type, params, "b");
                spec.avatarUrl = readString(type, params, "c");
                source = callSource;
            }
            if (isDeniedSource(group, source)) return false;
            long now = System.currentTimeMillis();
            synchronized (TOKENS) {
                if (tokenLive(TOKENS.get(key), now)) return false;
                if (pendingKey != null) return true;
                pendingKey = key;
            }
            spec.vi = ZaloEnv.isVietnamese(PATCH, context);
            Request request = new Request();
            request.key = key;
            request.useCase = useCase;
            request.params = params;
            request.methodName = methodName;
            request.spec = spec;
            MAIN.post(() -> begin(request));
            return true;
        } catch (Throwable failure) {
            NezumiLog.w(PATCH, TAG, "confirm check failed, call goes through", failure);
            synchronized (TOKENS) {
                pendingKey = null;
            }
            return false;
        }
    }

    private static boolean failedOpen(String reason) {
        NezumiLog.w(PATCH, TAG, reason + ", call goes through");
        return false;
    }

    // ---- Sheet (main thread) ----

    /** Decides at post time: show now on a usable activity, or bring Zalo to front and wait for one. */
    private static void begin(Request request) {
        try {
            Activity activity = resumed();
            if (usable(activity)) {
                show(activity, request);
                return;
            }
            waiting = request;
            waitTimeout = () -> {
                if (waiting != request) return;
                waiting = null;
                waitTimeout = null;
                NezumiLog.w(PATCH, TAG, "no usable activity within " + WAIT_MS + " ms, call goes through");
                proceed(request.key, request.useCase, request.params, request.methodName);
            };
            MAIN.postDelayed(waitTimeout, WAIT_MS);
            bringToFront(activity);
        } catch (Throwable failure) {
            NezumiLog.w(PATCH, TAG, "confirmation failed, call goes through", failure);
            cancelWaiting();
            proceed(request.key, request.useCase, request.params, request.methodName);
        }
    }

    private static void cancelWaiting() {
        waiting = null;
        if (waitTimeout != null) MAIN.removeCallbacks(waitTimeout);
        waitTimeout = null;
    }

    /** Every resumed activity: the waiting request moves onto the first usable one. */
    private static void showWaiting(Activity activity) {
        Request request = waiting;
        if (request == null || !usable(activity)) return;
        cancelWaiting();
        show(activity, request);
    }

    private static void bringToFront(Activity from) {
        try {
            Context context = from != null ? from : ZaloEnv.appContext(PATCH);
            if (context == null) return;
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (launch == null) return;
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            context.startActivity(launch);
        } catch (Throwable failure) {
            NezumiLog.swallowed(PATCH, TAG, "could not bring Zalo to front", failure);
        }
    }

    private static void show(Activity activity, Request request) {
        try {
            CallConfirmSheet.show(activity, request.spec,
                () -> proceed(request.key, request.useCase, request.params, request.methodName),
                () -> clearPending(request.key));
        } catch (RuntimeException failure) {
            NezumiLog.w(PATCH, TAG, "confirmation sheet failed, call goes through", failure);
            proceed(request.key, request.useCase, request.params, request.methodName);
        }
    }

    private static void clearPending(String key) {
        synchronized (TOKENS) {
            if (key.equals(pendingKey)) pendingKey = null;
        }
    }

    /** Stores the token, then runs the original method again with the same params. */
    private static void proceed(String key, Object useCase, Object params, String methodName) {
        synchronized (TOKENS) {
            TOKENS.put(key, System.currentTimeMillis());
            pendingKey = null;
        }
        try {
            Method method = useCase.getClass().getDeclaredMethod(methodName, Object.class);
            method.setAccessible(true);
            method.invoke(useCase, params);
        } catch (Throwable failure) {
            NezumiLog.e(PATCH, TAG, "re-invoking " + methodName + " failed", failure);
        }
    }

    // ---- Reflection ----

    private static Field field(Class<?> type, String name, Class<?> expected) {
        try {
            Field field = type.getDeclaredField(name);
            if (field.getType() != expected) return null;
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return null;
        }
    }

    private static String readString(Class<?> type, Object target, String name) throws IllegalAccessException {
        Field field = field(type, name, String.class);
        return field == null ? null : (String) field.get(target);
    }

    private static Integer readInt(Class<?> type, Object target, String name) throws IllegalAccessException {
        Field field = field(type, name, int.class);
        return field == null ? null : field.getInt(target);
    }

    /** Size of an ArrayList field, 0 when unreadable. */
    private static int readListSize(Class<?> type, Object target, String name) {
        try {
            Field field = field(type, name, java.util.ArrayList.class);
            if (field == null) return 0;
            Object list = field.get(target);
            return list instanceof java.util.Collection ? ((java.util.Collection<?>) list).size() : 0;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return 0;
        }
    }

    private static Boolean readBoolean(Class<?> type, Object target, String name) throws IllegalAccessException {
        Field field = field(type, name, boolean.class);
        return field == null ? null : field.getBoolean(target);
    }

    // ---- Pure logic (unit tested) ----

    static boolean isDeniedSource(boolean group, int source) {
        for (int denied : group ? DENIED_GROUP_SOURCES : DENIED_SOURCES) {
            if (denied == source) return true;
        }
        return false;
    }

    /** True while a confirmation stamped at {@code storedAt} (null = none) still covers a call at {@code now}. */
    static boolean tokenLive(Long storedAt, long now) {
        return storedAt != null && now >= storedAt && now - storedAt <= TOKEN_MS;
    }

    static String oneToOneKey(String uid, boolean video) {
        return "u:" + uid + (video ? ":v" : ":a");
    }

    static String groupKey(int groupId) {
        return "g:" + groupId;
    }

    /** True for activities that finish right after the hook runs or cannot host the sheet. */
    static boolean isUnusableClass(String className) {
        if (className == null) return false;
        String simple = className.substring(Math.max(className.lastIndexOf('.'), className.lastIndexOf('$')) + 1);
        for (String unusable : UNUSABLE_CLASSES) {
            if (unusable.equals(simple)) return true;
        }
        return false;
    }
}
