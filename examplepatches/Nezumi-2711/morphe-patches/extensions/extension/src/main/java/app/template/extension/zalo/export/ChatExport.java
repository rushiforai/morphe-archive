package app.template.extension.zalo.export;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.TimeZone;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Entry point of the Export chat history patch: tracks the foreground activity (the chat info screen has no
 * activity handle of its own) and starts an export. The file is chosen with the system document picker, which
 * is launched from a headless fragment ({@link ExportPicker}); {@link ExportJob} then writes it.
 */
public final class ChatExport {
    private ChatExport() { }

    private static final String TAG = "ChatExport";
    private static WeakReference<Activity> top = new WeakReference<>(null);
    private static boolean installed;

    /** Called from {@code MainApplication.attachBaseContext}, in every process. */
    public static void install(Context context) {
        try {
            if (!(context instanceof Application)) return;
            synchronized (ChatExport.class) {
                if (installed) return;
                installed = true;
            }
            ((Application) context).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityResumed(Activity activity) { top = new WeakReference<>(activity); }
                @Override public void onActivityCreated(Activity activity, Bundle state) { }
                @Override public void onActivityStarted(Activity activity) { }
                @Override public void onActivityPaused(Activity activity) { }
                @Override public void onActivityStopped(Activity activity) { }
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
                @Override public void onActivityDestroyed(Activity activity) { }
            });
        } catch (Throwable failure) {
            NezumiLog.swallowed(Patch.EXPORT_CHAT_HISTORY, TAG, "activity tracking not registered", failure);
        }
    }

    static Activity topActivity() {
        Activity activity = top.get();
        return activity == null || activity.isFinishing() || activity.isDestroyed() ? null : activity;
    }

    /**
     * Asks where to save the export, then writes it. A locked chat (Lock chats patch) needs authentication first;
     * with that patch not applied no chat is locked and the export starts at once.
     */
    static void start(String threadId, String chatName, boolean group) {
        Activity activity = topActivity();
        Context context = activity != null ? activity : ZaloEnv.appContext(Patch.EXPORT_CHAT_HISTORY);
        if (context == null) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.EXPORT_CHAT_HISTORY, context);
        if (activity == null) {
            Toast.makeText(context, vi ? "Không thể mở trình chọn tệp" : "Cannot open the file picker", Toast.LENGTH_SHORT).show();
            return;
        }
        Runnable pick = () -> {
            if (!ExportPicker.show(activity, threadId, chatName, group, vi)) {
                Toast.makeText(activity, vi ? "Không thể mở trình chọn tệp" : "Cannot open the file picker", Toast.LENGTH_SHORT).show();
            }
        };
        if (!locked(threadId)) {
            pick.run();
            return;
        }
        try {
            app.template.extension.zalo.lock.ChatLock.requireAuth(activity, threadId, pick, null);
        } catch (RuntimeException | LinkageError failure) {
            // The lock cannot be checked: do not export a chat that may be locked.
            NezumiLog.w(Patch.EXPORT_CHAT_HISTORY, TAG, "lock check failed, export not started", failure);
            Toast.makeText(activity, vi ? "Không thể xác thực" : "Authentication unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    /** False when the chat is not locked, including when the Lock chats patch is not applied (nothing stored). */
    private static boolean locked(String threadId) {
        try {
            return app.template.extension.zalo.lock.ChatLock.isLocked(threadId);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.EXPORT_CHAT_HISTORY, TAG, "lock state unavailable, treating the chat as not locked", failure);
            return false;
        }
    }

    static String defaultFileName(String chatName) {
        return ExportFormat.fileName(chatName, System.currentTimeMillis(), TimeZone.getDefault());
    }

    static boolean supported() {
        return Build.VERSION.SDK_INT >= 19;
    }
}
