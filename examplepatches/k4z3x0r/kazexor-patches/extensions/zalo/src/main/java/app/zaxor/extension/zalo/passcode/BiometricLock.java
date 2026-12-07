package app.zaxor.extension.zalo.passcode;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.app.Fragment;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Biometric & device-credential App + Per-Chat Lock for Zalo.
 *
 * <p>Security invariants:
 * <ul>
 *   <li>Hosts lock shields in full-screen non-cancelable {@link Dialog} windows with
 *       {@code FLAG_SECURE}, Back interception, and accessibility isolation so neither open dialogs
 *       nor TalkBack nor Recents snapshots leak locked content.</li>
 *   <li>Uses platform {@link BiometricPrompt} (API 28+ via isolated inner bridge) with real
 *       {@link KeyguardManager#createConfirmDeviceCredentialIntent} fallback on API 26–28 or OEM
 *       BiometricPrompt errors — never silently failing open when the device has a screen lock.</li>
 *   <li>Uses monotonic {@link SystemClock#elapsedRealtime()} and re-guards active open chats on
 *       activity resume after backgrounding.</li>
 *   <li>Never blocks incoming/active VoIP call activities and excludes them from background timer
 *       accounting.</li>
 * </ul>
 */
public final class BiometricLock {
    private static final String TAG = "BiometricLock";
    public static final int MENU_ITEM_ID = 0x5A58424C; // "ZXBL"
    public static final int CHAT_INFO_ROW_ID = 0x4e82;

    public static final String SCOPE_BOTH = "both";
    public static final String SCOPE_APP = "app";
    public static final String SCOPE_CHAT = "chat";
    public static final int MAX_TIMEOUT_SEC = 900;

    private static volatile boolean installed;
    private static int startedActivities;
    private static volatile boolean appUnlockedThisSession;
    private static volatile long lastBackgroundedMs = -1L;
    private static volatile boolean promptActive;
    private static volatile boolean credentialFallbackInFlight;
    private static volatile CancellationSignal activeCancelSignal;
    private static volatile WeakReference<Activity> promptingActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Dialog> appLockDialogRef = new WeakReference<>(null);
    private static volatile WeakReference<Dialog> chatLockDialogRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> activeChatViewRef = new WeakReference<>(null);
    private static volatile WeakReference<Activity> activeChatActivityRef = new WeakReference<>(null);
    private static final Map<String, Long> CHAT_UNLOCKED_AT = new ConcurrentHashMap<>();

    private BiometricLock() { }

    /** Baked by {@code BiometricAppLockPatch}: ChatView presenter field name. */
    public static String bakedChatPresenterField() {
        return "H1";
    }

    /** Baked by {@code BiometricAppLockPatch}: presenter conversation ID getter name. */
    public static String bakedPresenterConvIdMethod() {
        return "g2";
    }

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.BIOMETRIC_LOCK_ENABLED, false);
    }

    public static String normalizeScope(String scope) {
        if (scope == null) return SCOPE_BOTH;
        String lower = scope.trim().toLowerCase(Locale.ROOT);
        if (SCOPE_APP.equals(lower) || SCOPE_CHAT.equals(lower) || SCOPE_BOTH.equals(lower)) return lower;
        return SCOPE_BOTH;
    }

    public static String currentScope(Context context) {
        if (context == null) return SCOPE_BOTH;
        return normalizeScope(ZaxorPrefs.of(context).getString(ZaxorPrefs.BIOMETRIC_LOCK_SCOPE, SCOPE_BOTH));
    }

    public static int normalizeTimeoutSec(int sec) {
        if (sec < 0) return 0;
        return Math.min(sec, MAX_TIMEOUT_SEC);
    }

    public static int timeoutSec(Context context) {
        if (context == null) return 60;
        return normalizeTimeoutSec(ZaxorPrefs.integer(context, ZaxorPrefs.BIOMETRIC_LOCK_TIMEOUT_SEC, 60));
    }

    public static boolean locksApp(Context context) {
        if (!isEnabled(context)) return false;
        String scope = currentScope(context);
        return SCOPE_BOTH.equals(scope) || SCOPE_APP.equals(scope);
    }

    public static boolean locksChats(Context context) {
        if (!isEnabled(context)) return false;
        String scope = currentScope(context);
        return SCOPE_BOTH.equals(scope) || SCOPE_CHAT.equals(scope);
    }

    /** Pure grace-period check using monotonic timestamps for unit tests and runtime use. */
    public static boolean needsAuthentication(long lastUnlockedMs, long nowMs, int timeoutSec) {
        if (lastUnlockedMs < 0L || nowMs < lastUnlockedMs) return true;
        int clamped = normalizeTimeoutSec(timeoutSec);
        if (clamped == 0) return true;
        return (nowMs - lastUnlockedMs) >= clamped * 1000L;
    }

    /** Pure app-scope unlock check: once unlocked in-session, only re-locks after backgrounding >= timeoutSec. */
    public static boolean shouldRequireAppUnlock(boolean unlockedThisSession, long backgroundedAtMs, long nowMs, int timeoutSec) {
        if (!unlockedThisSession) return true;
        if (backgroundedAtMs <= 0L) return false;
        int clamped = normalizeTimeoutSec(timeoutSec);
        if (clamped == 0) return true;
        long elapsed = nowMs - backgroundedAtMs;
        return elapsed < 0L || elapsed >= clamped * 1000L;
    }

    /** Exact activity-class exemption check (never lock verified VoIP call or system credential screens). */
    public static boolean isExemptActivityClass(String className) {
        if (className == null) return false;
        return "zm.voip.ui.incall.ZmInCallActivity".equals(className)
            || "zm.voip.ui.incall.GroupCallActivity".equals(className)
            || className.startsWith("com.android.settings.password.")
            || className.startsWith("com.android.systemui.biometrics.");
    }

    public static boolean isDeviceSecure(Context context) {
        if (context == null) return false;
        try {
            KeyguardManager km = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static String chatPrefsKey(Context context) {
        String account = ZaloEnv.currentAccount(Patch.BIOMETRIC_APP_LOCK);
        return ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS + (account == null || account.isEmpty() ? "default" : account);
    }

    public static boolean isChatLocked(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        Set<String> locked = ZaxorPrefs.of(context).getStringSet(chatPrefsKey(context), Collections.emptySet());
        return locked != null && locked.contains(convId);
    }

    public static boolean toggleChatLock(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String key = chatPrefsKey(context);
        Set<String> cur = prefs.getStringSet(key, Collections.emptySet());
        Set<String> updated = new HashSet<>(cur != null ? cur : Collections.emptySet());
        boolean nowLocked;
        if (updated.contains(convId)) {
            updated.remove(convId);
            CHAT_UNLOCKED_AT.remove(convId);
            nowLocked = false;
        } else {
            updated.add(convId);
            CHAT_UNLOCKED_AT.remove(convId);
            nowLocked = true;
        }
        prefs.edit().putStringSet(key, updated).apply();
        ZaxorLog.i(Patch.BIOMETRIC_APP_LOCK, TAG, "chatLock toggled locked=" + nowLocked + " count=" + updated.size());
        return nowLocked;
    }

    /** Marks the current foreground session as freshly authenticated (e.g. when enabling lock in Settings). */
    public static void markAuthenticatedNow() {
        appUnlockedThisSession = true;
        lastBackgroundedMs = 0L;
    }

    public static void clearChatUnlocks() {
        CHAT_UNLOCKED_AT.clear();
    }

    public static void clearSessionUnlocks() {
        appUnlockedThisSession = false;
        lastBackgroundedMs = -1L;
        CHAT_UNLOCKED_AT.clear();
        dismissDialog(appLockDialogRef);
        dismissDialog(chatLockDialogRef);
    }

    /**
     * Guards a sensitive Settings action (disable lock, change scope/timeout, restore backup, reset
     * settings, open recording library). Fails CLOSED when lock is enabled & device is secure but
     * no live {@link Activity} is available.
     */
    public static void guardSensitiveAction(Context context, String title, Runnable onAuthorized) {
        if (onAuthorized == null) return;
        if (!isEnabled(context) || !isDeviceSecure(context)) {
            onAuthorized.run();
            return;
        }
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, context);
            if (context != null) {
                Toast.makeText(context,
                    vi ? "Không thể xác thực sinh trắc học lúc này" : "Unable to verify biometric lock right now",
                    Toast.LENGTH_SHORT).show();
            }
            return;
        }
        authenticate(activity, title, onAuthorized, null);
    }

    public static Set<String> lockedChats(Context context) {
        if (context == null) return Collections.emptySet();
        Set<String> stored = ZaxorPrefs.of(context).getStringSet(chatPrefsKey(context), Collections.emptySet());
        return stored == null ? Collections.emptySet() : new HashSet<>(stored);
    }

    /** True when notifications for {@code convId} must be auto-redacted because this chat is locked. */
    public static boolean shouldRedactNotificationForChat(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        return locksChats(context) && isChatLocked(context, convId);
    }

    /** Registers a Chat Info toggle row so users can also lock/unlock chats from inside Chat Info. */
    public static void registerChatInfoRows() {
        app.zaxor.extension.zalo.chat.ChatInfoRows.register(new app.zaxor.extension.zalo.chat.ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.BIOMETRIC_APP_LOCK; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(app.zaxor.extension.zalo.chat.ChatInfoRows.Chat chat, List<app.zaxor.extension.zalo.chat.ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.BIOMETRIC_APP_LOCK);
                if (context == null) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, context);
                boolean locked = isChatLocked(context, chat.uid);
                String pkg = context.getPackageName();
                int icon = app.zaxor.extension.zalo.chat.MessageMenuRegistry.resolveDrawableId(
                    context, "zds_ic_lock_line_24", "zds_ic_shield_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                String sub = locked
                    ? (vi ? "Đang khóa vân tay & tự ẩn nội dung thông báo" : "Biometric locked & notification preview auto-redacted")
                    : (vi ? "Khóa riêng đoạn chat này (không phá Mini Chat)" : "Lock only this chat (keeps Mini Chat working)");
                rows.add(new app.zaxor.extension.zalo.chat.ChatInfoRows.Row(
                    CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Khóa sinh trắc học hội thoại (X0R)" : "Biometric chat lock (X0R)",
                    sub, locked));
            }

            @Override
            public boolean onClick(int id, app.zaxor.extension.zalo.chat.ChatInfoRows.Chat chat) {
                Activity activity = ZaloEnv.topActivity(null);
                Context ctx = activity != null ? activity : ZaloEnv.appContext(Patch.BIOMETRIC_APP_LOCK);
                if (ctx == null) return false;
                boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, ctx);
                if (isChatLocked(ctx, chat.uid)) {
                    guardSensitiveAction(ctx,
                        vi ? "Xác thực để mở khóa hội thoại" : "Verify to unlock conversation",
                        () -> {
                            toggleChatLock(ctx, chat.uid);
                            chat.refresh();
                        });
                    return false;
                }
                if (!isDeviceSecure(ctx)) {
                    Toast.makeText(ctx,
                        vi ? "Hãy cài khóa màn hình (PIN / Vân tay / Khuôn mặt) trong Cài đặt điện thoại trước"
                            : "Set up a device screen lock (PIN / Biometrics) in Android Settings first",
                        Toast.LENGTH_LONG).show();
                    return false;
                }
                if (!isEnabled(ctx)) {
                    // Auto-enabling from Chat Info locks only chats (never unexpectedly locking the whole app).
                    ZaxorPrefs.of(ctx).edit()
                        .putBoolean(ZaxorPrefs.BIOMETRIC_LOCK_ENABLED, true)
                        .putString(ZaxorPrefs.BIOMETRIC_LOCK_SCOPE, SCOPE_CHAT)
                        .apply();
                    markAuthenticatedNow();
                } else if (SCOPE_APP.equals(currentScope(ctx))) {
                    ZaxorPrefs.of(ctx).edit()
                        .putString(ZaxorPrefs.BIOMETRIC_LOCK_SCOPE, SCOPE_BOTH)
                        .apply();
                }
                toggleChatLock(ctx, chat.uid);
                return true;
            }
        });
    }

    public static void registerMenuContributor() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object conversationRow) {
                if (!locksChats(context)) return;
                try {
                    boolean locked = isChatLocked(context, convId);
                    boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, context);
                    String title = locked
                        ? (vi ? "Bỏ khóa vân tay" : "Remove biometric lock")
                        : (vi ? "Khóa bằng vân tay" : "Biometric lock chat");
                    boolean dark = ZaloUi.isDarkMode(context);
                    Drawable icon = ZaloUi.zdsIcon(context, locked ? "unlock" : "shield_solid", dark);
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, title));
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.BIOMETRIC_APP_LOCK, TAG, "menu append failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object conversationRow) {
                if (itemId != MENU_ITEM_ID) return false;
                if (context == null || convId == null || convId.isEmpty()) return true;
                boolean locked = isChatLocked(context, convId);
                boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, context);
                if (!locked) {
                    toggleChatLock(context, convId);
                    Toast.makeText(context, vi ? "Đã khóa sinh trắc học hội thoại này" : "Biometric chat lock enabled",
                        Toast.LENGTH_SHORT).show();
                    return true;
                }
                guardSensitiveAction(context,
                    vi ? "Xác thực để bỏ khóa hội thoại" : "Authenticate to unlock chat",
                    () -> {
                        toggleChatLock(context, convId);
                        Toast.makeText(context, vi ? "Đã bỏ khóa sinh trắc học" : "Biometric chat lock removed",
                            Toast.LENGTH_SHORT).show();
                    });
                return true;
            }
        });
    }

    /** Installed once from {@code MainApplication.attachBaseContext(Context)}. */
    public static void install(Context context) {
        try {
            if (installed || context == null) return;
            Application app = context instanceof Application
                ? (Application) context
                : (context.getApplicationContext() instanceof Application
                    ? (Application) context.getApplicationContext() : null);
            if (app == null) return;
            synchronized (BiometricLock.class) {
                if (installed) return;
                installed = true;
            }
            Hits.biometricAppLock();
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                    applyRecentsGuard(activity);
                }

                @Override
                public void onActivityStarted(Activity activity) {
                    if (isExemptActivityClass(activity.getClass().getName())) return;
                    boolean returningFromBg = startedActivities == 0 && lastBackgroundedMs > 0L;
                    startedActivities++;
                    if (returningFromBg) {
                        if (!credentialFallbackInFlight && isEnabled(activity) && isDeviceSecure(activity)) {
                            long now = SystemClock.elapsedRealtime();
                            int timeout = timeoutSec(activity);
                            if (locksApp(activity)
                                    && shouldRequireAppUnlock(appUnlockedThisSession, lastBackgroundedMs, now, timeout)) {
                                appUnlockedThisSession = false;
                            }
                            if (locksChats(activity)
                                    && (timeout == 0 || (now - lastBackgroundedMs) >= timeout * 1000L)) {
                                CHAT_UNLOCKED_AT.clear();
                            }
                        }
                        lastBackgroundedMs = 0L;
                    }
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    applyRecentsGuard(activity);
                    if (isExemptActivityClass(activity.getClass().getName())) return;
                    if (checkAppLock(activity)) return;
                    // App is unlocked (or chat-only scope): re-guard any active locked ChatView!
                    recheckActiveChatLock(activity);
                }

                @Override
                public void onActivityPaused(Activity activity) { }

                @Override
                public void onActivityStopped(Activity activity) {
                    if (isExemptActivityClass(activity.getClass().getName())) return;
                    startedActivities = Math.max(0, startedActivities - 1);
                    if (activity.isChangingConfigurations() || credentialFallbackInFlight) return;
                    if (startedActivities == 0) {
                        lastBackgroundedMs = SystemClock.elapsedRealtime();
                        if (locksApp(activity) && timeoutSec(activity) == 0) {
                            appUnlockedThisSession = false;
                        }
                        if (locksChats(activity) && timeoutSec(activity) == 0) {
                            CHAT_UNLOCKED_AT.clear();
                        }
                    }
                }

                @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

                @Override
                public void onActivityDestroyed(Activity activity) {
                    if (promptingActivityRef.get() == activity) {
                        cancelActivePrompt();
                    }
                    Dialog appDlg = appLockDialogRef.get();
                    if (appDlg != null && ZaloEnv.activityOf(appDlg.getContext()) == activity) {
                        dismissDialog(appLockDialogRef);
                    }
                    Dialog chatDlg = chatLockDialogRef.get();
                    if (chatDlg != null && ZaloEnv.activityOf(chatDlg.getContext()) == activity) {
                        dismissDialog(chatLockDialogRef);
                    }
                    if (activeChatActivityRef.get() == activity) {
                        activeChatActivityRef.clear();
                        activeChatViewRef.clear();
                    }
                }
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.BIOMETRIC_APP_LOCK, TAG, "install failed", failure);
        }
    }

    private static void applyRecentsGuard(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 33) return;
        if (isExemptActivityClass(activity.getClass().getName())) return;
        try {
            if (locksApp(activity) && isDeviceSecure(activity)) {
                activity.setRecentsScreenshotEnabled(false);
            }
        } catch (Throwable ignored) { }
    }

    /** Returns {@code true} while App Lock is actively blocking the Activity. */
    private static boolean checkAppLock(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        if (!locksApp(activity) || !isDeviceSecure(activity)) {
            dismissDialog(appLockDialogRef);
            return false;
        }
        long now = SystemClock.elapsedRealtime();
        if (!shouldRequireAppUnlock(appUnlockedThisSession, lastBackgroundedMs, now, timeoutSec(activity))) {
            dismissDialog(appLockDialogRef);
            return false;
        }
        boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, activity);
        boolean dark = ZaloUi.isDarkMode(activity);
        Dialog existing = appLockDialogRef.get();
        if (existing == null || !existing.isShowing() || ZaloEnv.activityOf(existing.getContext()) != activity) {
            dismissDialog(appLockDialogRef);
            Dialog dlg = buildLockDialog(activity,
                vi ? "Zalo đang được khóa" : "Zalo is locked",
                vi ? "Xác thực vân tay, khuôn mặt hoặc mã PIN thiết bị để tiếp tục"
                    : "Authenticate with fingerprint, face, or device PIN to continue",
                vi ? "Mở khóa" : "Unlock",
                null,
                dark,
                () -> promptAppUnlock(activity, vi),
                () -> activity.moveTaskToBack(true));
            appLockDialogRef = new WeakReference<>(dlg);
            dlg.show();
        }
        promptAppUnlock(activity, vi);
        return true;
    }

    private static void promptAppUnlock(Activity activity, boolean vi) {
        if (promptActive || activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        promptActive = true;
        promptingActivityRef = new WeakReference<>(activity);
        authenticate(activity, vi ? "Mở khóa Zalo" : "Unlock Zalo",
            () -> {
                promptActive = false;
                activeCancelSignal = null;
                appUnlockedThisSession = true;
                lastBackgroundedMs = 0L;
                dismissDialog(appLockDialogRef);
                recheckActiveChatLock(activity);
            },
            () -> {
                promptActive = false;
                activeCancelSignal = null;
            });
    }

    /** Hooked right after {@code super.onViewCreated(View, Bundle)} in {@code ChatView} to guard locked threads. */
    public static void guardChatView(Object chatView, View rootView) {
        if (chatView == null || rootView == null) return;
        try {
            Context context = rootView.getContext();
            Activity activity = ZaloEnv.activityOf(context);
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            activeChatViewRef = new WeakReference<>(chatView);
            activeChatActivityRef = new WeakReference<>(activity);
            if (!locksChats(context) || !isDeviceSecure(context)) return;
            // If App Lock is currently showing, wait until App Lock completes (promptAppUnlock re-calls us).
            Dialog appDlg = appLockDialogRef.get();
            if (appDlg != null && appDlg.isShowing()) return;
            String convId = extractChatConvId(chatView);
            if (convId != null && !convId.isEmpty()) {
                guardChatIfLocked(activity, chatView, rootView);
            } else {
                // Fallback if conversation binds later inside onViewCreated.
                rootView.post(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (activeChatViewRef.get() != chatView) return;
                    Dialog curAppDlg = appLockDialogRef.get();
                    if (curAppDlg != null && curAppDlg.isShowing()) return;
                    guardChatIfLocked(activity, chatView, rootView);
                });
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.BIOMETRIC_APP_LOCK, TAG, "guardChatView failed", failure);
        }
    }

    private static void recheckActiveChatLock(Activity activity) {
        if (activity == null || !locksChats(activity) || !isDeviceSecure(activity)) return;
        if (activeChatActivityRef.get() != activity) return;
        Object chatView = activeChatViewRef.get();
        if (chatView == null) return;
        guardChatIfLocked(activity, chatView, null);
    }

    private static void guardChatIfLocked(Activity activity, Object chatView, View rootView) {
        String convId = extractChatConvId(chatView);
        if (convId == null || convId.isEmpty() || !isChatLocked(activity, convId)) return;
        Long unlockedAt = CHAT_UNLOCKED_AT.get(convId);
        long now = SystemClock.elapsedRealtime();
        if (unlockedAt != null && !needsAuthentication(unlockedAt, now, timeoutSec(activity))) return;

        boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, activity);
        boolean dark = ZaloUi.isDarkMode(activity, rootView);
        Dialog existing = chatLockDialogRef.get();
        if (existing != null && existing.isShowing() && ZaloEnv.activityOf(existing.getContext()) == activity) {
            return;
        }
        dismissDialog(chatLockDialogRef);

        Runnable unlockAction = () -> {
            if (promptActive || activity.isFinishing() || activity.isDestroyed()) return;
            promptActive = true;
            promptingActivityRef = new WeakReference<>(activity);
            authenticate(activity,
                vi ? "Mở khóa cuộc trò chuyện" : "Unlock conversation",
                () -> {
                    promptActive = false;
                    activeCancelSignal = null;
                    CHAT_UNLOCKED_AT.put(convId, SystemClock.elapsedRealtime());
                    dismissDialog(chatLockDialogRef);
                },
                () -> {
                    promptActive = false;
                    activeCancelSignal = null;
                });
        };

        Runnable backAction = () -> {
            dismissDialog(chatLockDialogRef);
            activeChatViewRef.clear();
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                activity.onBackPressed();
            }
        };

        Dialog dlg = buildLockDialog(activity,
            vi ? "Cuộc trò chuyện đã khóa" : "Conversation locked",
            vi ? "Xác thực sinh trắc học để xem nội dung cuộc trò chuyện này"
                : "Authenticate to view this conversation",
            vi ? "Mở khóa" : "Unlock",
            vi ? "Quay lại" : "Go back",
            dark,
            unlockAction,
            backAction);
        chatLockDialogRef = new WeakReference<>(dlg);
        dlg.show();
        Window w = dlg.getWindow();
        if (w != null && w.getDecorView() != null) {
            w.getDecorView().post(unlockAction);
        }
    }

    private static String extractChatConvId(Object chatView) {
        try {
            Field presenterField = findField(chatView.getClass(), bakedChatPresenterField());
            Object presenter = presenterField.get(chatView);
            if (presenter == null) return null;
            Method m = findMethod(presenter.getClass(), bakedPresenterConvIdMethod());
            Object val = m.invoke(presenter);
            return val instanceof String ? (String) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Dialog buildLockDialog(Activity activity, String title, String subtitle, String unlockLabel,
            String backLabel, boolean dark, Runnable onUnlock, Runnable onBack) {
        Dialog dlg = new Dialog(activity, android.R.style.Theme_NoTitleBar);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dlg.setCancelable(false);
        dlg.setCanceledOnTouchOutside(false);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(dark ? 0xFF0E1015 : 0xFFF5F7FB);
        root.setClickable(true);
        root.setFocusable(true);
        int pad = ZaloUi.px(activity, 32);
        root.setPadding(pad, pad, pad, pad);

        ImageView icon = new ImageView(activity);
        Drawable shield = ZaloUi.zdsIcon(activity, "lock", dark);
        if (shield != null) {
            icon.setImageDrawable(shield);
            icon.setColorFilter(0xFF0068FF);
        }
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(ZaloUi.px(activity, 52), ZaloUi.px(activity, 52));
        iconLp.bottomMargin = ZaloUi.px(activity, 16);
        root.addView(icon, iconLp);

        TextView titleView = new TextView(activity);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(dark ? Color.WHITE : 0xFF14181F);
        titleView.setGravity(Gravity.CENTER);
        root.addView(titleView);

        TextView subView = new TextView(activity);
        subView.setText(subtitle);
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        subView.setTextColor(dark ? 0xFF9EA6B5 : 0xFF5A6373);
        subView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = ZaloUi.px(activity, 8);
        subLp.bottomMargin = ZaloUi.px(activity, 24);
        root.addView(subView, subLp);

        TextView btn = new TextView(activity);
        btn.setText(unlockLabel);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(Color.WHITE);
        btn.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(activity, 22));
        bg.setColor(0xFF0068FF);
        btn.setBackground(bg);
        btn.setPadding(ZaloUi.px(activity, 28), ZaloUi.px(activity, 12), ZaloUi.px(activity, 28), ZaloUi.px(activity, 12));
        btn.setOnClickListener(v -> {
            if (onUnlock != null) onUnlock.run();
        });
        root.addView(btn);

        if (backLabel != null && onBack != null) {
            TextView backBtn = new TextView(activity);
            backBtn.setText(backLabel);
            backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            backBtn.setTextColor(dark ? 0xFF9EA6B5 : 0xFF5A6373);
            backBtn.setPadding(ZaloUi.px(activity, 16), ZaloUi.px(activity, 14), ZaloUi.px(activity, 16), ZaloUi.px(activity, 8));
            backBtn.setOnClickListener(v -> onBack.run());
            root.addView(backBtn);
        }

        dlg.setContentView(root);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
        dlg.setOnKeyListener((d, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                if (onBack != null) onBack.run();
                return true;
            }
            return keyCode == KeyEvent.KEYCODE_BACK;
        });
        return dlg;
    }

    private static void dismissDialog(WeakReference<Dialog> ref) {
        if (ref == null) return;
        Dialog dlg = ref.get();
        ref.clear();
        if (dlg != null && dlg.isShowing()) {
            try {
                dlg.dismiss();
            } catch (RuntimeException ignored) { }
        }
    }

    private static void cancelActivePrompt() {
        CancellationSignal sig = activeCancelSignal;
        activeCancelSignal = null;
        promptActive = false;
        promptingActivityRef.clear();
        if (sig != null) {
            try {
                sig.cancel();
            } catch (RuntimeException ignored) { }
        }
    }

    /** Launches platform BiometricPrompt (API 28+) with real Keyguard device-credential fallback. */
    public static void authenticate(Activity activity, String title, Runnable onSuccess, Runnable onFailure) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onFailure != null) onFailure.run();
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                if (BiometricApi28.show(activity, title, onSuccess, onFailure)) {
                    return;
                }
            }
            // API 26-27 or BiometricPrompt unavailable/failed -> real Keyguard confirm-device-credential screen!
            launchKeyguardFallback(activity, title, onSuccess, onFailure);
        } catch (Throwable failure) {
            ZaxorLog.w(Patch.BIOMETRIC_APP_LOCK, TAG, "authenticate failed", failure);
            launchKeyguardFallback(activity, title, onSuccess, onFailure);
        }
    }

    @SuppressWarnings("deprecation")
    private static void launchKeyguardFallback(Activity activity, String title, Runnable onSuccess, Runnable onFailure) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                if (onFailure != null) onFailure.run();
                return;
            }
            KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
            if (km == null || !km.isDeviceSecure()) {
                if (onFailure != null) onFailure.run();
                return;
            }
            Intent intent = km.createConfirmDeviceCredentialIntent(title, null);
            if (intent == null) {
                if (onFailure != null) onFailure.run();
                return;
            }
            credentialFallbackInFlight = true;
            KeyguardFallbackFragment frag = new KeyguardFallbackFragment();
            frag.pendingIntent = intent;
            frag.onSuccess = onSuccess;
            frag.onFailure = onFailure;
            activity.getFragmentManager().beginTransaction()
                .add(frag, "zaxor_bio_keyguard")
                .commitAllowingStateLoss();
        } catch (Throwable failure) {
            credentialFallbackInFlight = false;
            ZaxorLog.w(Patch.BIOMETRIC_APP_LOCK, TAG, "keyguard fallback failed", failure);
            if (onFailure != null) onFailure.run();
        }
    }

    /** Headless fragment running {@code KeyguardManager.createConfirmDeviceCredentialIntent}. */
    @SuppressWarnings("deprecation")
    public static final class KeyguardFallbackFragment extends Fragment {
        private static final int REQ_CODE = 0x5A4B;
        Intent pendingIntent;
        Runnable onSuccess;
        Runnable onFailure;

        @Override
        public void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            if (pendingIntent == null) {
                credentialFallbackInFlight = false;
                detach();
                return;
            }
            try {
                startActivityForResult(pendingIntent, REQ_CODE);
            } catch (Throwable failure) {
                credentialFallbackInFlight = false;
                Runnable fail = onFailure;
                detach();
                if (fail != null) fail.run();
            }
        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data) {
            super.onActivityResult(requestCode, resultCode, data);
            if (requestCode != REQ_CODE) return;
            credentialFallbackInFlight = false;
            Runnable cb = (resultCode == Activity.RESULT_OK) ? onSuccess : onFailure;
            detach();
            if (cb != null) cb.run();
        }

        private void detach() {
            try {
                if (getFragmentManager() != null) {
                    getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
                }
            } catch (RuntimeException ignored) { }
        }
    }

    /**
     * Isolated API 28+ {@link BiometricPrompt} bridge so API 26–27 ART never resolves
     * {@code android.hardware.biometrics.*} during class verification of {@link BiometricLock}.
     */
    private static final class BiometricApi28 {
        private BiometricApi28() { }

        @SuppressWarnings("deprecation")
        static boolean show(Activity activity, String title, Runnable onSuccess, Runnable onFailure) {
            if (Build.VERSION.SDK_INT < 28) return false;
            try {
                BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(title);
                if (Build.VERSION.SDK_INT >= 30) {
                    builder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                            | BiometricManager.Authenticators.BIOMETRIC_WEAK
                            | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
                } else if (Build.VERSION.SDK_INT >= 29) {
                    builder.setDeviceCredentialAllowed(true);
                } else {
                    boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, activity);
                    builder.setNegativeButton(
                        vi ? "Dùng mã PIN thiết bị" : "Use device PIN",
                        activity.getMainExecutor(),
                        (dlg, which) -> launchKeyguardFallback(activity, title, onSuccess, onFailure));
                }
                CancellationSignal signal = new CancellationSignal();
                activeCancelSignal = signal;
                builder.build().authenticate(signal, activity.getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            activeCancelSignal = null;
                            if (onSuccess != null) onSuccess.run();
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            activeCancelSignal = null;
                            if (Build.VERSION.SDK_INT <= 30
                                    && isDeviceSecure(activity)
                                    && (errorCode == BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS
                                        || errorCode == BiometricPrompt.BIOMETRIC_ERROR_HW_NOT_PRESENT
                                        || errorCode == BiometricPrompt.BIOMETRIC_ERROR_HW_UNAVAILABLE)) {
                                launchKeyguardFallback(activity, title, onSuccess, onFailure);
                                return;
                            }
                            if (onFailure != null) onFailure.run();
                        }
                    });
                return true;
            } catch (Throwable failure) {
                activeCancelSignal = null;
                ZaxorLog.w(Patch.BIOMETRIC_APP_LOCK, TAG, "BiometricPrompt failed; using Keyguard fallback", failure);
                return false;
            }
        }
    }

    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(cls.getName() + "." + name);
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        throw new NoSuchMethodException(cls.getName() + "." + name);
    }
}
