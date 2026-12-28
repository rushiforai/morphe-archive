/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.passcode;

import app.zaxor.extension.zalo.shared.ZaloReflectCache;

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
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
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

    /** Baked by {@code BiometricAppLockPatch}: target ArrayList field names on {@code ShareView}. */
    public static String bakedShareListFields() {
        return "";
    }

    /** Baked by {@code BiometricAppLockPatch}: UID field on {@code ContactProfile}. */
    public static String bakedShareProfileUidField() {
        return "";
    }

    static boolean removeLocked(List<?> rows, Set<String> locked, java.util.function.Function<Object, String> uidOf) {
        return !locked.isEmpty() && rows.removeIf(row -> {
            String uid = uidOf.apply(row);
            return uid != null && locked.contains(uid);
        });
    }

    /** Hooked at entry of the Share / Forward list builder so locked chats cannot be picked. */
    public static void hideLockedShareTargets(Object shareView) {
        if (shareView == null) return;
        try {
            Context context = ZaloEnv.appContext(Patch.BIOMETRIC_APP_LOCK);
            if (context == null || !locksChats(context) || !isDeviceSecure(context)) return;
            Set<String> locked = lockedChats(context);
            String uidName = bakedShareProfileUidField();
            boolean changed = false;
            for (String name : bakedShareListFields().split(",")) {
                Field field = ZaloReflectCache.findField(shareView.getClass(), name);
                Object value = field == null ? null : field.get(shareView);
                if (!(value instanceof ArrayList)) continue;
                changed |= removeLocked((ArrayList<?>) value, locked, row -> {
                    try {
                        Field uid = row == null ? null : ZaloReflectCache.findField(row.getClass(), uidName);
                        Object id = uid == null ? null : uid.get(row);
                        return id instanceof String ? (String) id : null;
                    } catch (IllegalAccessException failure) {
                        return null;
                    }
                });
            }
            if (changed) Hits.biometricAppLock();
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.BIOMETRIC_APP_LOCK, TAG, "hideLockedShareTargets failed", failure);
        }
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
        String account = currentAccount();
        return ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS + (account == null || account.isEmpty() ? "default" : account);
    }

    private static String currentAccount() {
        return ZaloEnv.currentAccount(Patch.BIOMETRIC_APP_LOCK);
    }

    static String chatUnlockKey(String account, String conversation) {
        if (account == null || account.isEmpty() || "default".equals(account) ||
                conversation == null || conversation.isEmpty()) return null;
        return account.length() + ":" + account + conversation;
    }

    static String currentChatUnlockKey(String requestedAccount, String activeAccount, String conversation) {
        if (requestedAccount != null && !requestedAccount.isEmpty() && !requestedAccount.equals(activeAccount)) {
            return null;
        }
        return chatUnlockKey(activeAccount, conversation);
    }

    public static boolean isChatLocked(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        Set<String> locked = ZaxorPrefs.of(context).getStringSet(chatPrefsKey(context), Collections.emptySet());
        return locked != null && locked.contains(convId);
    }

    /**
     * Pure account-aware chat-lock check over a SharedPreferences snapshot (unit-tested).
     * Checks {@code accountSuffix}, {@code activeAccount}, and fails closed across every
     * {@code BIOMETRIC_LOCK_CHAT_IDS*} bucket whenever either account is unknown/cold-start.
     */
    public static boolean isConvLockedInPrefsMap(Map<String, ?> allPrefs, String accountSuffix,
            String activeAccount, String convId) {
        if (allPrefs == null || convId == null || convId.isEmpty()) return false;
        if (accountSuffix != null && !accountSuffix.isEmpty() && !"default".equals(accountSuffix)) {
            Object v = allPrefs.get(ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS + accountSuffix);
            if (v instanceof Set && ((Set<?>) v).contains(convId)) return true;
        }
        String effActive = (activeAccount == null || activeAccount.isEmpty()) ? "default" : activeAccount;
        Object activeVal = allPrefs.get(ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS + effActive);
        if (activeVal instanceof Set && ((Set<?>) activeVal).contains(convId)) return true;
        if (activeAccount == null || activeAccount.isEmpty()
                || accountSuffix == null || accountSuffix.isEmpty() || "default".equals(accountSuffix)) {
            for (Map.Entry<String, ?> e : allPrefs.entrySet()) {
                if (e.getKey() != null && e.getKey().startsWith(ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS)
                        && e.getValue() instanceof Set && ((Set<?>) e.getValue()).contains(convId)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Account-aware fail-closed lookup for cold-start alarms & cross-account checks. */
    public static boolean isChatLockedForAccount(Context context, String accountSuffix, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String active = ZaloEnv.currentAccount(Patch.BIOMETRIC_APP_LOCK);
        return isConvLockedInPrefsMap(prefs.getAll(), accountSuffix, active, convId);
    }

    private static boolean setChatLock(Context context, String account, String convId, boolean locked) {
        String unlockKey = chatUnlockKey(account, convId);
        if (context == null || unlockKey == null || !account.equals(currentAccount())) return false;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String key = ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS + account;
        Set<String> cur = prefs.getStringSet(key, Collections.emptySet());
        Set<String> updated = new HashSet<>(cur != null ? cur : Collections.emptySet());
        if (!(locked ? updated.add(convId) : updated.remove(convId))) return false;
        if (!account.equals(currentAccount())) return false;
        CHAT_UNLOCKED_AT.remove(unlockKey);
        prefs.edit().putStringSet(key, updated).apply();
        ZaxorLog.i(Patch.BIOMETRIC_APP_LOCK, TAG, "chatLock changed locked=" + locked + " count=" + updated.size());
        return true;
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
        return shouldRedactNotificationForChat(context, null, convId);
    }

    /** Account-aware notification redaction check that fails closed on cold-start alarms. */
    public static boolean shouldRedactNotificationForChat(Context context, String accountSuffix, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        return locksChats(context) && isChatLockedForAccount(context, accountSuffix, convId);
    }

    /** True while an app-lock or chat-lock overlay/prompt is actively guarding the foreground. */
    public static boolean isLockOverlayShowing() {
        if (promptActive || credentialFallbackInFlight) return true;
        Dialog appDlg = appLockDialogRef.get();
        if (appDlg != null && appDlg.isShowing()) return true;
        Dialog chatDlg = chatLockDialogRef.get();
        return chatDlg != null && chatDlg.isShowing();
    }

    /**
     * Fail-closed runtime check used by secondary overlays/pre-fillers (e.g. MessageReminders) to
     * verify neither the app nor {@code convId} is currently locked awaiting authentication.
     */
    public static boolean isChatCurrentlyLocked(Context context, String convId) {
        return isChatCurrentlyLocked(context, null, convId);
    }

    /** Account-aware fail-closed runtime check for locked app or locked chat state. */
    public static boolean isChatCurrentlyLocked(Context context, String accountSuffix, String convId) {
        if (isLockOverlayShowing()) return true;
        if (context == null || !isEnabled(context) || !isDeviceSecure(context)) return false;
        long now = SystemClock.elapsedRealtime();
        int timeout = timeoutSec(context);
        if (locksApp(context) && shouldRequireAppUnlock(appUnlockedThisSession, lastBackgroundedMs, now, timeout)) {
            return true;
        }
        String account = currentAccount();
        if (convId != null && !convId.isEmpty() && locksChats(context)
                && isChatLockedForAccount(context, accountSuffix, convId)) {
            String key = currentChatUnlockKey(accountSuffix, account, convId);
            Long unlockedAt = key == null ? null : CHAT_UNLOCKED_AT.get(key);
            return unlockedAt == null || !account.equals(currentAccount()) ||
                needsAuthentication(unlockedAt, now, timeout);
        }
        return false;
    }

    /** Registers a Chat Info toggle row so users can also lock/unlock chats from inside Chat Info. */
    public static void registerChatInfoRows() {
        app.zaxor.extension.zalo.chat.ChatInfoRows.register(new app.zaxor.extension.zalo.chat.ChatInfoRows.OriginBoundFeature() {
            @Override public Patch patch() { return Patch.BIOMETRIC_APP_LOCK; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(app.zaxor.extension.zalo.chat.ChatInfoRows.Chat chat, List<app.zaxor.extension.zalo.chat.ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.BIOMETRIC_APP_LOCK);
                if (context == null) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, context);
                boolean locked = isChatLockedForAccount(context, chat.originatingAccount(), chat.uid);
                String pkg = context.getPackageName();
                int icon = app.zaxor.extension.zalo.chat.MessageMenuRegistry.resolveDrawableId(
                    context, "zds_ic_lock_line_24", "zds_ic_shield_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                String sub = locked
                    ? (vi ? "Đang khóa vân tay & tự ẩn nội dung thông báo" : "Biometric locked & notification preview auto-redacted")
                    : (vi ? "Khóa riêng đoạn chat này (không phá Mini Chat)" : "Lock only this chat (keeps Mini Chat working)");
                rows.add(new app.zaxor.extension.zalo.chat.ChatInfoRows.Row(
                    CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Khóa sinh trắc học hội thoại (Aurora)" : "Biometric chat lock (Aurora)",
                    sub, locked));
            }

            @Override
            public boolean onClick(int id, app.zaxor.extension.zalo.chat.ChatInfoRows.Chat chat) {
                Activity activity = ZaloEnv.topActivity(null);
                Context ctx = activity != null ? activity : ZaloEnv.appContext(Patch.BIOMETRIC_APP_LOCK);
                String account = chat.originatingAccount();
                if (ctx == null || chatUnlockKey(account, chat.uid) == null ||
                        !chat.stillOwnsOrigin(Patch.BIOMETRIC_APP_LOCK)) return false;
                boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, ctx);
                if (isChatLocked(ctx, chat.uid)) {
                    if (!isDeviceSecure(ctx)) return false;
                    authenticate(activity,
                        vi ? "Xác thực để mở khóa hội thoại" : "Verify to unlock conversation",
                        () -> {
                            if (chat.stillOwnsOrigin(Patch.BIOMETRIC_APP_LOCK) &&
                                    setChatLock(ctx, account, chat.uid, false)) chat.refresh();
                        }, null);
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
                return setChatLock(ctx, account, chat.uid, true);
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
                String account = currentAccount();
                if (chatUnlockKey(account, convId) == null || !isDeviceSecure(context)) return true;
                boolean locked = isChatLocked(context, convId);
                boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, context);
                if (!locked) {
                    if (setChatLock(context, account, convId, true)) {
                        Toast.makeText(context, vi ? "Đã khóa sinh trắc học hội thoại này" : "Biometric chat lock enabled",
                            Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                authenticate(ZaloEnv.activityOf(context),
                    vi ? "Xác thực để bỏ khóa hội thoại" : "Authenticate to unlock chat",
                    () -> {
                        if (setChatLock(context, account, convId, false)) {
                            Toast.makeText(context, vi ? "Đã bỏ khóa sinh trắc học" : "Biometric chat lock removed",
                                Toast.LENGTH_SHORT).show();
                        }
                    }, null);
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
                    if (locksApp(activity) && isDeviceSecure(activity) && !appUnlockedThisSession) {
                        // Split-screen safe: mount opaque FLAG_SECURE shield without launching BiometricPrompt before onResume.
                        checkAppLock(activity, false);
                    }
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    if (isExemptActivityClass(activity.getClass().getName())) {
                        applyRecentsGuard(activity, false);
                        return;
                    }
                    if (checkAppLock(activity, true)) {
                        applyRecentsGuard(activity, false);
                        return;
                    }
                    // App is unlocked (or chat-only scope): re-guard any active locked ChatView!
                    recheckActiveChatLock(activity);
                    applyRecentsGuard(activity, false);
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    applyRecentsGuard(activity, true);
                }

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
                        activeChatRootRef.clear();
                    }
                    synchronized (CHAT_ROOTS) {
                        CHAT_ROOTS.values().removeIf(binding -> binding.activity.get() == activity);
                    }
                }
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.BIOMETRIC_APP_LOCK, TAG, "install failed", failure);
        }
    }

    private static WeakReference<View> activeChatRootRef = new WeakReference<>(null);
    private static final Map<View, ChatRoot> CHAT_ROOTS = new WeakHashMap<>();

    /** Keeps secondary ChatView roots discoverable while the activity is still showing them. */
    private static final class ChatRoot implements View.OnAttachStateChangeListener {
        final WeakReference<Activity> activity;
        final WeakReference<Object> chatView;
        boolean attached;

        ChatRoot(Activity activity, Object chatView, View root) {
            this.activity = new WeakReference<>(activity);
            this.chatView = new WeakReference<>(chatView);
            attached = root.isAttachedToWindow();
        }

        @Override public void onViewAttachedToWindow(View root) {
            attached = true;
            applyRecentsGuard(activity.get());
        }

        @Override public void onViewDetachedFromWindow(View root) {
            attached = false;
            if (activeChatRootRef.get() == root) {
                activeChatRootRef.clear();
                activeChatViewRef.clear();
            }
            applyRecentsGuard(activity.get());
        }
    }

    private static void trackChatRoot(Activity activity, Object chatView, View root) {
        synchronized (CHAT_ROOTS) {
            ChatRoot prior = CHAT_ROOTS.get(root);
            if (prior != null) {
                if (prior.activity.get() == activity && prior.chatView.get() == chatView) return;
                root.removeOnAttachStateChangeListener(prior);
            }
            ChatRoot binding = new ChatRoot(activity, chatView, root);
            CHAT_ROOTS.put(root, binding);
            root.addOnAttachStateChangeListener(binding);
        }
    }
    private static final java.util.Map<Activity, Boolean> OWNED_RECENTS_GUARD =
        java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.Map<Window, Boolean> OWNED_SECURE_WINDOWS =
        java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.Map<View, Integer> HIDDEN_CONTENT_VISIBILITY =
        java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.Map<View, Integer> HIDDEN_CONTENT_A11Y =
        java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private static boolean isLockDialogShowingFor(Activity activity) {
        if (activity == null) return false;
        Dialog appDlg = appLockDialogRef.get();
        if (appDlg != null && appDlg.isShowing() && ZaloEnv.activityOf(appDlg.getContext()) == activity) return true;
        Dialog chatDlg = chatLockDialogRef.get();
        return chatDlg != null && chatDlg.isShowing() && ZaloEnv.activityOf(chatDlg.getContext()) == activity;
    }

    private static void hideUnderlyingContent(Activity activity) {
        if (activity == null || activity.isDestroyed()) return;
        try {
            View content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            synchronized (HIDDEN_CONTENT_VISIBILITY) {
                if (!HIDDEN_CONTENT_VISIBILITY.containsKey(content)) {
                    HIDDEN_CONTENT_VISIBILITY.put(content, content.getVisibility());
                }
            }
            synchronized (HIDDEN_CONTENT_A11Y) {
                if (!HIDDEN_CONTENT_A11Y.containsKey(content)) {
                    HIDDEN_CONTENT_A11Y.put(content, content.getImportantForAccessibility());
                }
            }
            content.setVisibility(View.INVISIBLE);
            content.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        } catch (Throwable ignored) { }
    }

    private static void restoreUnderlyingContentIfUnlocked(Activity activity) {
        if (activity == null || activity.isDestroyed() || isLockDialogShowingFor(activity)) return;
        try {
            View content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            Integer vis;
            synchronized (HIDDEN_CONTENT_VISIBILITY) {
                vis = HIDDEN_CONTENT_VISIBILITY.remove(content);
            }
            if (vis != null) content.setVisibility(vis);
            Integer a11y;
            synchronized (HIDDEN_CONTENT_A11Y) {
                a11y = HIDDEN_CONTENT_A11Y.remove(content);
            }
            if (a11y != null) content.setImportantForAccessibility(a11y);
        } catch (Throwable ignored) { }
    }

    private static void applyRecentsGuard(Activity activity) {
        applyRecentsGuard(activity, false);
    }

    private static void applyRecentsGuard(Activity activity, boolean pausing) {
        if (activity == null || activity.isDestroyed()) return;
        if (isExemptActivityClass(activity.getClass().getName())) return;
        try {
            boolean protect = isDeviceSecure(activity) && (locksApp(activity) ||
                isLockDialogShowingFor(activity) || isShowingLockedChatOn(activity));
            if (Build.VERSION.SDK_INT >= 33) {
                if (protect) {
                    activity.setRecentsScreenshotEnabled(false);
                    OWNED_RECENTS_GUARD.put(activity, Boolean.TRUE);
                } else if (Boolean.TRUE.equals(OWNED_RECENTS_GUARD.remove(activity))
                        && !app.zaxor.extension.zalo.ui.RecentsPrivacy.isEnabled(activity)) {
                    activity.setRecentsScreenshotEnabled(true);
                }
            } else {
                Window w = activity.getWindow();
                if (w != null) {
                    // On API 26-32, apply FLAG_SECURE while pausing (Recents snapshot) or while lock dialog is showing,
                    // keeping in-app screenshots functional once unlocked (unless Hide in Recents is explicitly enabled).
                    boolean needSecureNow = protect && (pausing || isLockDialogShowingFor(activity));
                    if (needSecureNow) {
                        if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                            OWNED_SECURE_WINDOWS.put(w, Boolean.TRUE);
                        }
                        w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                    } else if (Boolean.TRUE.equals(OWNED_SECURE_WINDOWS.remove(w))
                            && !app.zaxor.extension.zalo.ui.RecentsPrivacy.isEnabled(activity)) {
                        w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                    }
                }
            }
        } catch (Throwable ignored) { }
    }

    private static boolean isShowingLockedChatOn(Activity activity) {
        if (activity == null || !locksChats(activity)) return false;
        List<Object> visibleChats = new ArrayList<>();
        boolean unknown = false;
        synchronized (CHAT_ROOTS) {
            for (Map.Entry<View, ChatRoot> entry : CHAT_ROOTS.entrySet()) {
                View root = entry.getKey();
                ChatRoot binding = entry.getValue();
                if (root == null || binding.activity.get() != activity || !binding.attached ||
                        !root.isAttachedToWindow() || !root.isShown()) continue;
                Object chatView = binding.chatView.get();
                if (chatView == null) unknown = true;
                else visibleChats.add(chatView);
            }
        }
        if (visibleChats.isEmpty() && !unknown) return false;
        String account = currentAccount();
        Map<String, ?> prefs = ZaxorPrefs.of(activity).getAll();
        for (Object chatView : visibleChats) {
            String convId = extractChatConvId(chatView);
            if (convId == null || convId.isEmpty()) {
                unknown = true;
            } else if (isConvLockedInPrefsMap(prefs, account, currentAccount(), convId)) {
                return true;
            }
        }
        return unknown && hasStoredChatLocks(prefs);
    }

    static boolean hasStoredChatLocks(Map<String, ?> prefs) {
        if (prefs == null) return false;
        for (Map.Entry<String, ?> entry : prefs.entrySet()) {
            if (entry.getKey() != null && entry.getKey().startsWith(ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS) &&
                    entry.getValue() != null &&
                    (!(entry.getValue() instanceof Set) || !((Set<?>) entry.getValue()).isEmpty())) return true;
        }
        return false;
    }

    /** Returns {@code true} while App Lock is actively blocking the Activity. */
    private static boolean checkAppLock(Activity activity, boolean triggerPrompt) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        if (!locksApp(activity) || !isDeviceSecure(activity)) {
            dismissDialog(appLockDialogRef);
            restoreUnderlyingContentIfUnlocked(activity);
            return false;
        }
        long now = SystemClock.elapsedRealtime();
        if (!shouldRequireAppUnlock(appUnlockedThisSession, lastBackgroundedMs, now, timeoutSec(activity))) {
            dismissDialog(appLockDialogRef);
            restoreUnderlyingContentIfUnlocked(activity);
            return false;
        }
        boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, activity);
        boolean dark = ZaloUi.isDarkMode(activity);
        Dialog existing = appLockDialogRef.get();
        if (existing == null || !existing.isShowing() || ZaloEnv.activityOf(existing.getContext()) != activity) {
            app.zaxor.aurora.AuroraComponents.dismissAllForActivity(activity);
            dismissDialog(appLockDialogRef);
            hideUnderlyingContent(activity);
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
        } else {
            hideUnderlyingContent(activity);
        }
        if (triggerPrompt) {
            promptAppUnlock(activity, vi);
        }
        return true;
    }

    private static void promptAppUnlock(Activity activity, boolean vi) {
        if (promptActive || activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        promptActive = true;
        promptingActivityRef = new WeakReference<>(activity);
        authenticate(activity, vi ? "Mở khóa Zalo" : "Unlock Zalo",
            () -> {
                synchronized (BiometricLock.class) {
                    promptActive = false;
                }
                appUnlockedThisSession = true;
                lastBackgroundedMs = 0L;
                dismissDialog(appLockDialogRef);
                recheckActiveChatLock(activity);
                applyRecentsGuard(activity, false);
            },
            () -> {
                synchronized (BiometricLock.class) {
                    promptActive = false;
                }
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
            activeChatRootRef = new WeakReference<>(rootView);
            trackChatRoot(activity, chatView, rootView);
            applyRecentsGuard(activity);
            if (!locksChats(context) || !isDeviceSecure(context)) return;
            // If App Lock is currently showing or required on this cold start, wait until App Lock completes.
            Dialog appDlg = appLockDialogRef.get();
            if ((appDlg != null && appDlg.isShowing())
                    || (locksApp(context) && shouldRequireAppUnlock(appUnlockedThisSession, lastBackgroundedMs, SystemClock.elapsedRealtime(), timeoutSec(context)))) {
                return;
            }
            String convId = extractChatConvId(chatView);
            if (convId != null && !convId.isEmpty()) {
                guardChatIfLocked(activity, chatView, rootView);
            } else {
                // Fallback if conversation binds later inside onViewCreated.
                rootView.post(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (activeChatViewRef.get() != chatView || activeChatRootRef.get() != rootView) return;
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
        View root = activeChatRootRef.get();
        if (root == null || !root.isAttachedToWindow() || !root.isShown()) {
            activeChatViewRef.clear();
            activeChatRootRef.clear();
            return;
        }
        Object chatView = activeChatViewRef.get();
        if (chatView == null) return;
        guardChatIfLocked(activity, chatView, root);
    }

    private static void guardChatIfLocked(Activity activity, Object chatView, View rootView) {
        if (activeChatActivityRef.get() != activity || activeChatViewRef.get() != chatView ||
                activeChatRootRef.get() != rootView) return;
        String convId = extractChatConvId(chatView);
        String account = currentAccount();
        String key = chatUnlockKey(account, convId);
        if (convId == null || convId.isEmpty() || !isChatLockedForAccount(activity, account, convId)) return;
        applyRecentsGuard(activity);
        Long unlockedAt = key == null ? null : CHAT_UNLOCKED_AT.get(key);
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
            Dialog originatingDialog = chatLockDialogRef.get();
            Object windowToken = rootView.getWindowToken();
            if (promptActive || key == null || originatingDialog == null || windowToken == null ||
                    !originatingDialog.isShowing() || !matchesActiveChat(activity, chatView, rootView, windowToken,
                        account, convId)) return;
            WeakReference<Activity> promptOwner = new WeakReference<>(activity);
            promptActive = true;
            promptingActivityRef = promptOwner;
            authenticate(activity,
                vi ? "Mở khóa cuộc trò chuyện" : "Unlock conversation",
                () -> {
                    synchronized (BiometricLock.class) {
                        if (promptingActivityRef != promptOwner || promptOwner.get() != activity) return;
                        promptActive = false;
                    }
                    if (chatLockDialogRef.get() != originatingDialog || !originatingDialog.isShowing() ||
                            !matchesActiveChat(activity, chatView, rootView, windowToken, account, convId) ||
                            !locksChats(activity) || !isChatLocked(activity, convId)) return;
                    CHAT_UNLOCKED_AT.put(key, SystemClock.elapsedRealtime());
                    dismissDialog(chatLockDialogRef);
                    applyRecentsGuard(activity, false);
                },
                () -> {
                    synchronized (BiometricLock.class) {
                        if (promptingActivityRef == promptOwner) promptActive = false;
                    }
                });
        };

        Runnable backAction = () -> {
            dismissDialog(chatLockDialogRef);
            activeChatViewRef.clear();
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                activity.onBackPressed();
            }
        };

        hideUnderlyingContent(activity);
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

    private static boolean matchesActiveChat(Activity activity, Object chatView, View root, Object windowToken,
            String account, String conversation) {
        return !activity.isFinishing() && !activity.isDestroyed() && activeChatActivityRef.get() == activity &&
            activeChatViewRef.get() == chatView && activeChatRootRef.get() == root && root.isAttachedToWindow() &&
            root.getWindowToken() == windowToken && account.equals(currentAccount()) &&
            conversation.equals(extractChatConvId(chatView));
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
        Dialog dlg = new Dialog(activity, android.R.style.Theme_NoTitleBar) {
            @Override
            public boolean dispatchKeyEvent(KeyEvent event) {
                if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                    if (event.getAction() == KeyEvent.ACTION_UP && onBack != null) {
                        onBack.run();
                    }
                    return true;
                }
                return super.dispatchKeyEvent(event);
            }
        };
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
        if (Build.VERSION.SDK_INT >= 33 && onBack != null) {
            try {
                Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
                Object dispatcher = Dialog.class.getMethod("getOnBackInvokedDispatcher").invoke(dlg);
                if (dispatcher != null) {
                    final WeakReference<Runnable> backRef = new WeakReference<>(onBack);
                    Object cb = java.lang.reflect.Proxy.newProxyInstance(
                        cbClass.getClassLoader(),
                        new Class<?>[] { cbClass },
                        (proxy, method, args) -> {
                            String name = method.getName();
                            if ("onBackInvoked".equals(name)) {
                                Runnable r = backRef.get();
                                if (r != null) r.run();
                                return null;
                            }
                            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                            if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                            if ("toString".equals(name)) return "ZaloPredictiveBackGuard";
                            return null;
                        });
                    dispatcher.getClass().getMethod("registerOnBackInvokedCallback", int.class, cbClass)
                        .invoke(dispatcher, 1000000, cb);
                }
            } catch (Throwable ignored) { }
        }
        return dlg;
    }

    private static void dismissDialog(WeakReference<Dialog> ref) {
        if (ref == null) return;
        Dialog dlg = ref.get();
        ref.clear();
        Activity host = dlg != null ? ZaloEnv.activityOf(dlg.getContext()) : null;
        if (dlg != null && dlg.isShowing()) {
            try {
                dlg.dismiss();
            } catch (RuntimeException ignored) { }
        }
        restoreUnderlyingContentIfUnlocked(host);
    }

    private static void cancelActivePrompt() {
        CancellationSignal sig;
        synchronized (BiometricLock.class) {
            sig = activeCancelSignal;
            activeCancelSignal = null;
            promptActive = false;
            promptingActivityRef.clear();
        }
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

        @android.annotation.TargetApi(28)
        @android.annotation.SuppressLint("MissingPermission")
        @SuppressWarnings("deprecation")
        static boolean show(Activity activity, String title, Runnable onSuccess, Runnable onFailure) {
            if (Build.VERSION.SDK_INT < 28) return false;
            final CancellationSignal signal = new CancellationSignal();
            try {
                BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(title);
                if (Build.VERSION.SDK_INT >= 30) {
                    builder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                            | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
                } else if (Build.VERSION.SDK_INT >= 29) {
                    builder.setDeviceCredentialAllowed(true);
                } else {
                    boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, activity);
                    builder.setNegativeButton(
                        vi ? "Dùng mã PIN thiết bị" : "Use device PIN",
                        activity.getMainExecutor(),
                        (dlg, which) -> {
                            synchronized (BiometricLock.class) {
                                if (activeCancelSignal != signal) return;
                                activeCancelSignal = null;
                            }
                            launchKeyguardFallback(activity, title, onSuccess, onFailure);
                        });
                }
                CancellationSignal prior;
                synchronized (BiometricLock.class) {
                    prior = activeCancelSignal;
                    activeCancelSignal = signal;
                }
                if (prior != null) {
                    try { prior.cancel(); } catch (RuntimeException ignored) { }
                }
                builder.build().authenticate(signal, activity.getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            synchronized (BiometricLock.class) {
                                if (activeCancelSignal != signal) return;
                                activeCancelSignal = null;
                            }
                            if (onSuccess != null) onSuccess.run();
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            synchronized (BiometricLock.class) {
                                if (activeCancelSignal != signal) return;
                                activeCancelSignal = null;
                            }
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
                synchronized (BiometricLock.class) {
                    if (activeCancelSignal == signal) {
                        activeCancelSignal = null;
                    }
                }
                ZaxorLog.w(Patch.BIOMETRIC_APP_LOCK, TAG, "BiometricPrompt failed; using Keyguard fallback", failure);
                return false;
            }
        }
    }

    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        Field f = ZaloReflectCache.findField(cls, name);
        if (f != null) return f;
        throw new NoSuchFieldException(cls.getName() + "." + name);
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        Method m = ZaloReflectCache.findMethod(cls, name, params);
        if (m != null) return m;
        throw new NoSuchMethodException(cls.getName() + "." + name);
    }
}
