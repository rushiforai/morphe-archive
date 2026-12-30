package app.template.extension.zalo.lock;

import android.app.Activity;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import app.template.extension.zalo.buglog.Hits;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Per-chat lock: the public entry point of the Lock chats patch. A chat is locked in one of two modes
 * ({@link LockStore#SHARE_ONLY}, {@link LockStore#ALWAYS}) and stays unlocked until the app has been out
 * of sight (background or screen off) for longer than the grace period setting (see {@link UnlockSession}).
 * Chats are keyed by Zalo's thread id: a user id, or {@code group_<id>}.
 *
 * <p>Other features (notifications, message previews, search, share sheet) use only the static API:
 * {@link #mode}, {@link #isLocked}, {@link #isUnlocked}, {@link #requireAuth}.
 */
public final class ChatLock {
    private ChatLock() { }

    private static final String TAG = "ChatLock";
    /** {@code ZaloView.e}: the arguments bundle (public field of Zalo's view base class). */
    private static final String ARGUMENTS_FIELD = "e";
    /** {@code ZaloView.K4()}: closes the view (pops it, or finishes the activity when it is the last one). */
    private static final String CLOSE_METHOD = "K4";
    private static final String CHAT_UID_EXTRA = "extra_chat_profile_uid";
    private static final String BUBBLE_ACTIVITY = "ZaloBubbleActivity";

    private static final Object LOCK = new Object();
    private static final UnlockSession SESSION = new UnlockSession();
    private static int startedActivities;
    private static boolean installed;
    private static WeakReference<Activity> top = new WeakReference<>(null);

    // ---------------------------------------------------------------------------------------------
    // Public API
    // ---------------------------------------------------------------------------------------------

    /** {@link LockStore#OFF}, {@link LockStore#SHARE_ONLY} or {@link LockStore#ALWAYS}; OFF when the patch cannot read its settings. */
    public static int mode(String threadId) {
        Context context = context();
        if (context == null || threadId == null) return LockStore.OFF;
        return LockStore.mode(stored(context), threadId);
    }

    public static boolean isLocked(String threadId) {
        return mode(threadId) != LockStore.OFF;
    }

    /** True when the chat is not locked, or it was authenticated and its grace period has not run out. */
    public static boolean isUnlocked(String threadId) {
        if (!isLocked(threadId)) return true;
        Context context = context();
        synchronized (LOCK) {
            return SESSION.isUnlocked(threadId, SystemClock.elapsedRealtime(), graceMillis(context));
        }
    }

    /**
     * Runs {@code onOk} (main thread) right away when the chat is not locked or already unlocked;
     * otherwise authenticates first. {@code onCancel} runs when the user cancels or authentication is unavailable.
     */
    public static void requireAuth(Activity activity, String threadId, Runnable onOk, Runnable onCancel) {
        if (isUnlocked(threadId)) {
            if (onOk != null) onOk.run();
            return;
        }
        Context context = activity == null ? context() : activity;
        authenticate(activity, title(context), () -> {
            unlock(threadId);
            if (onOk != null) onOk.run();
        }, onCancel);
    }

    /** All locked chats (thread id to mode), in the order they were locked. */
    public static Map<String, Integer> all() {
        Context context = context();
        return context == null ? Collections.<String, Integer>emptyMap() : LockStore.parse(stored(context));
    }

    // ---------------------------------------------------------------------------------------------
    // Settings
    // ---------------------------------------------------------------------------------------------

    /**
     * Stores the lock mode of a chat ({@link LockStore#OFF} removes it). Callers authenticate first when the chat
     * is locked, and refuse to enable a lock without a secure lock screen ({@link LockAuth#isDeviceSecure}).
     */
    public static void setMode(String threadId, int mode) {
        Context context = context();
        if (context == null || threadId == null || threadId.isEmpty()) return;
        Set<String> next = LockStore.with(stored(context), threadId, mode);
        NezumiPrefs.of(context).edit().putStringSet(NezumiPrefs.LOCKED_CHATS, next).apply();
        // Setting a lock from the chat's own info screen must not lock the chat out from under the user.
        if (mode != LockStore.OFF) unlock(threadId);
        else synchronized (LOCK) { SESSION.lock(threadId); }
    }

    public static int graceMinutes() {
        return NezumiPrefs.integer(context(), NezumiPrefs.LOCK_GRACE_MINUTES, 0);
    }

    public static void setGraceMinutes(int minutes) {
        Context context = context();
        if (context == null) return;
        NezumiPrefs.of(context).edit().putInt(NezumiPrefs.LOCK_GRACE_MINUTES, (int) (UnlockSession.graceMillis(minutes) / 60_000L)).apply();
    }

    static void unlock(String threadId) {
        synchronized (LOCK) {
            SESSION.unlock(threadId);
        }
    }

    /** The activity currently in front, or null. */
    static Activity topActivity() {
        Activity activity = top.get();
        return activity == null || activity.isFinishing() ? null : activity;
    }

    /** Zalo's display name of the chat (aak profile cache), or null. */
    public static String displayName(String threadId) {
        return LockNames.lookup(threadId);
    }

    // ---------------------------------------------------------------------------------------------
    // Session: background / screen off
    // ---------------------------------------------------------------------------------------------

    /** Called from {@code MainApplication.attachBaseContext}, in every process. */
    public static void install(Context context) {
        try {
            if (!(context instanceof Application)) return;
            synchronized (LOCK) {
                if (installed) return;
                installed = true;
            }
            Application application = (Application) context;
            new Handler(Looper.getMainLooper()).post(() -> register(application));
        } catch (Throwable failure) {
            NezumiLog.swallowed(Patch.LOCK_CHATS, TAG, "install failed", failure);
        }
    }

    private static void register(Application application) {
        try {
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityStarted(Activity activity) {
                    boolean first;
                    synchronized (LOCK) {
                        first = startedActivities++ == 0;
                    }
                    if (first) returned(activity);
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    top = new WeakReference<>(activity);
                    // Covers a screen-off that never stopped the activity.
                    returned(activity);
                }

                @Override
                public void onActivityStopped(Activity activity) {
                    boolean last;
                    synchronized (LOCK) {
                        startedActivities = Math.max(0, startedActivities - 1);
                        last = startedActivities == 0;
                    }
                    if (last && !activity.isChangingConfigurations()) left();
                }

                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) { }

                @Override
                public void onActivityPaused(Activity activity) { }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

                @Override
                public void onActivityDestroyed(Activity activity) { }
            });
            IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent != null && Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) left();
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                application.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                application.registerReceiver(receiver, filter);
            }
        } catch (Throwable failure) {
            NezumiLog.swallowed(Patch.LOCK_CHATS, TAG, "session tracking not registered", failure);
        }
    }

    private static void left() {
        synchronized (LOCK) {
            SESSION.onLeave(SystemClock.elapsedRealtime());
        }
    }

    private static void returned(Activity activity) {
        PowerManager power = activity.getSystemService(PowerManager.class);
        if (power != null && !power.isInteractive()) return;
        synchronized (LOCK) {
            SESSION.onReturn(SystemClock.elapsedRealtime(), graceMillis(activity));
        }
    }

    private static long graceMillis(Context context) {
        return UnlockSession.graceMillis(NezumiPrefs.integer(context, NezumiPrefs.LOCK_GRACE_MINUTES, 0));
    }

    // ---------------------------------------------------------------------------------------------
    // ChatView gate (ALWAYS mode)
    // ---------------------------------------------------------------------------------------------

    /** Hook after {@code ChatView.j5(Bundle)} (onCreate) calls super; {@code chatView} is the ChatView. */
    public static void onChatCreate(Object chatView) {
        gate(chatView);
    }

    /** Hook after {@code ChatView.z5()} (onResume) calls super: a chat coming back from the background is gated again. */
    public static void onChatResume(Object chatView) {
        gate(chatView);
    }

    private static void gate(Object chatView) {
        try {
            Hits.lockChats();
            String threadId = chatThreadId(chatView);
            if (threadId == null || mode(threadId) != LockStore.ALWAYS) return;
            Activity activity = activityOf(chatView);
            if (activity == null) return;
            returned(activity);
            if (isUnlocked(threadId)) return;
            LockCover.show(activity, threadId, () -> close(chatView, activity));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "chat gate failed", failure);
        }
    }

    private static String chatThreadId(Object chatView) {
        if (chatView == null) return null;
        try {
            Class<?> type = chatView.getClass();
            while (type != null && type != Object.class) {
                try {
                    Field field = type.getDeclaredField(ARGUMENTS_FIELD);
                    if (Bundle.class.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        Bundle arguments = (Bundle) field.get(chatView);
                        return arguments == null ? null : arguments.getString(CHAT_UID_EXTRA);
                    }
                } catch (NoSuchFieldException notHere) {
                    // keep looking in the superclass
                }
                type = type.getSuperclass();
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "chat arguments unavailable (ZaloView.e)", failure);
        }
        return null;
    }

    static Activity activityOf(Object chatView) {
        try {
            Method getContext = chatView.getClass().getMethod("getContext");
            Object context = getContext.invoke(chatView);
            Activity activity = context instanceof Context ? ZaloEnv.activityOf((Context) context) : null;
            return activity != null ? activity : topActivity();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "chat activity unavailable", failure);
            return topActivity();
        }
    }

    /** Closes the chat after the user cancelled authentication. */
    private static void close(Object chatView, Activity activity) {
        try {
            chatView.getClass().getMethod(CLOSE_METHOD).invoke(chatView);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "chat close failed (ZaloView.K4)", failure);
            if (activity != null) activity.finish();
            return;
        }
        // Chat heads host the ChatView alone in their own activity.
        if (activity != null && activity.getClass().getName().endsWith(BUBBLE_ACTIVITY)) activity.finish();
    }

    // ---------------------------------------------------------------------------------------------
    // Helpers shared by the lock UI
    // ---------------------------------------------------------------------------------------------

    static void authenticate(Activity activity, String title, Runnable onSuccess, Runnable onCancel) {
        LockAuth.authenticate(activity, title, onSuccess, onCancel);
    }

    static String title(Context context) {
        boolean vi = context != null && ZaloEnv.isVietnamese(Patch.LOCK_CHATS, context);
        return vi ? "Mở khóa cuộc trò chuyện" : "Unlock chat";
    }

    static void toast(Context context, String message) {
        if (context != null) Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }

    private static Set<String> stored(Context context) {
        return NezumiPrefs.of(context).getStringSet(NezumiPrefs.LOCKED_CHATS, null);
    }

    static Context context() {
        return ZaloEnv.appContext(Patch.LOCK_CHATS);
    }
}
