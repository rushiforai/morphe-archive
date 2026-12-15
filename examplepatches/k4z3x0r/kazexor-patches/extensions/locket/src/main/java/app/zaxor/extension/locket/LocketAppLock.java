/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketAppLock.java
// Java / Android API 26+ / Biometric & device-credential App Lock and Chat Lock with recents privacy shield

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.security.keystore.KeyProperties;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.zaxor.aurora.AuroraBackGuard;

import java.lang.ref.WeakReference;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/**
 * Enforces optional biometric / device-credential protection for Locket on launch/resume
 * ({@code app} / {@code both}) and on entering Chat ({@code chat} / {@code both}).
 *
 * <p>Safety invariants:
 * <ul>
 *   <li>If the device has no lock-screen PIN/pattern/password/biometric enrolled
 *       ({@code !KeyguardManager.isDeviceSecure()}), lock is bypassed rather than locking the user out.</li>
 *   <li>Uses monotonic {@link SystemClock#elapsedRealtime()} for timeout calculation.</li>
 *   <li>While locked, holds {@code FLAG_SECURE} and a full-bleed {@code #171717} shield over the
 *       Activity window so app-switcher snapshots never leak chat/photo previews.</li>
 *   <li>Cancelling a Chat-only lock emits {@code navigate -> Home} via {@link LocketJsChannel}
 *       so the user returns smoothly to the camera tab.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketAppLock {

    public static final String SCOPE_APP = "app";
    public static final String SCOPE_CHAT = "chat";
    public static final String SCOPE_BOTH = "both";

    private static final int SHIELD_VIEW_ID = 0x4C504C4B; // "LPLK"
    private static final long CANCEL_NAVIGATE_SHIELD_FALLBACK_MS = 220L;

    private static final Object LOCK = new Object();
    private static volatile Handler mainHandler;

    private static boolean appUnlockedThisSession;
    private static long backgroundedAtRealtimeMs;
    private static long lastChatUnlockRealtimeMs;
    private static boolean appLocked;
    private static boolean chatLocked;
    private static boolean inChatTab;
    private static boolean inChatThread;
    private static boolean awaitingCancelLeave;
    private static Runnable pendingCancelShieldDrop;
    private static boolean promptInFlight;
    private static boolean addedFlagSecure;
    private static boolean loggedNoKeyguard;

    private static WeakReference<Activity> shieldedActivityRef = new WeakReference<>(null);
    private static WeakReference<View> shieldViewRef = new WeakReference<>(null);
    private static final java.util.WeakHashMap<View, Integer> SAVED_A11Y_IMPORTANCE = new java.util.WeakHashMap<>();
    private static CancellationSignal activeCancelSignal;
    private static final java.util.Map<Activity, Object> BACK_INVOKED_CALLBACKS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private LocketAppLock() {
    }

    /** Returns {@code true} while either App Lock or Chat Lock is actively shielding the window. */
    public static boolean isLocked() {
        synchronized (LOCK) {
            return appLocked || chatLocked;
        }
    }

    /** Pure deterministic timeout check for App-scope re-locking on foreground return. */
    public static boolean shouldRequireAppUnlock(
            boolean unlockedThisSession,
            long backgroundedAtMs,
            long nowMs,
            int timeoutSec
    ) {
        if (!unlockedThisSession) {
            return true;
        }
        if (backgroundedAtMs <= 0L) {
            return false;
        }
        if (timeoutSec <= 0) {
            return true;
        }
        long elapsed = nowMs - backgroundedAtMs;
        return elapsed < 0L || elapsed >= (long) timeoutSec * 1000L;
    }

    /** Pure deterministic timeout check for Chat-scope re-locking on Chat entry. */
    public static boolean shouldRequireChatUnlock(
            long lastChatUnlockMs,
            long nowMs,
            int timeoutSec
    ) {
        if (lastChatUnlockMs <= 0L) {
            return true;
        }
        if (timeoutSec <= 0) {
            return true;
        }
        long elapsed = nowMs - lastChatUnlockMs;
        return elapsed < 0L || elapsed >= (long) timeoutSec * 1000L;
    }

    /** Pure deterministic timeout check for re-locking an already-open Chat screen after backgrounding. */
    public static boolean shouldRequireChatBackgroundRelock(
            long backgroundedAtMs,
            long nowMs,
            int timeoutSec
    ) {
        if (backgroundedAtMs <= 0L) {
            return false;
        }
        if (timeoutSec <= 0) {
            return true;
        }
        long elapsed = nowMs - backgroundedAtMs;
        return elapsed < 0L || elapsed >= (long) timeoutSec * 1000L;
    }

    /** Called when settings change live (feature toggled OFF/ON or paused). */
    public static void onSettingsChanged() {
        if (!isFeatureActive()) {
            postMain(() -> {
                cancelActivePrompt();
                clearPendingCancelShieldDropOnUi();
                Activity act;
                synchronized (LOCK) {
                    appLocked = false;
                    chatLocked = false;
                    awaitingCancelLeave = false;
                    promptInFlight = false;
                    act = shieldedActivityRef.get();
                }
                Activity resolved = act != null ? act : LocketPatchesEntry.getCurrentActivity();
                removeShieldOnUi(resolved);
                LocketDisplayRefresh.applyRecentsPrivacy(resolved);
            });
        }
    }

    /**
     * Prompts biometric / device-credential authentication before executing a sensitive settings
     * action (such as disabling App/Chat Lock, pausing all patches while lock is active, or
     * exporting chat/unsent vault data). Passes through immediately when App/Chat Lock is not
     * active or the device has no enrolled screen lock.
     */
    public static void authenticateAction(
            Activity activity,
            String title,
            String subtitle,
            Runnable onAuthorized,
            Runnable onDenied
    ) {
        if (onAuthorized == null) {
            return;
        }
        if (!isFeatureActive()) {
            onAuthorized.run();
            return;
        }
        authenticateUser(activity, title, subtitle, onAuthorized, onDenied);
    }

    /**
     * Prompts biometric / device-credential authentication unconditionally (independent of whether
     * {@link LocketPatchFeature#APP_CHAT_LOCK} is enabled — e.g. for Panic Shield biometric unlock).
     * Fails CLOSED (invokes {@code onDenied}, never {@code onAuthorized}) if {@code activity} is
     * null, finishing, or destroyed. Passes through only when the device has no screen lock enrolled.
     */
    public static void authenticateUser(
            Activity activity,
            String title,
            String subtitle,
            Runnable onAuthorized,
            Runnable onDenied
    ) {
        if (onAuthorized == null) {
            return;
        }
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onDenied != null) {
                onDenied.run();
            }
            return;
        }
        if (!isDeviceSecure(activity)) {
            onAuthorized.run();
            return;
        }
        String safeTitle = title != null && !title.isEmpty()
                ? title
                : LocketI18n.tr("Xác thực bảo mật", "Verify identity");
        String safeSubtitle = subtitle != null && !subtitle.isEmpty()
                ? subtitle
                : LocketI18n.tr("Xác nhận danh tính để tiếp tục", "Authenticate to continue");
        postMain(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                if (onDenied != null) {
                    onDenied.run();
                }
                return;
            }
            if (Build.VERSION.SDK_INT >= 28
                    && BiometricApi28.showActionPrompt(activity, safeTitle, safeSubtitle, onAuthorized, onDenied)) {
                return;
            }
            launchKeyguardActionFallback(activity, safeTitle, safeSubtitle, onAuthorized, onDenied);
        });
    }

    public static void authenticateAction(
            Activity activity,
            String title,
            String subtitle,
            Runnable onAuthorized
    ) {
        authenticateAction(activity, title, subtitle, onAuthorized, null);
    }

    /** Called by {@link LocketLifecycle} when the app leaves the foreground (startedCount -> 0). */
    public static void onAppBackgrounded() {
        if (LocketResultActivity.isInFlightOrRecentlyCompleted()) {
            return;
        }
        synchronized (LOCK) {
            backgroundedAtRealtimeMs = SystemClock.elapsedRealtime();
        }
    }

    /** Called by {@link LocketLifecycle} when the app transitions from background to foreground. */
    public static void onAppForegrounded(Activity activity) {
        if (activity == null) {
            return;
        }
        if (LocketResultActivity.isInFlightOrRecentlyCompleted()) {
            synchronized (LOCK) {
                backgroundedAtRealtimeMs = 0L;
            }
            return;
        }
        if (!isFeatureActive() || !isDeviceSecure(activity)) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        int timeoutSec = getTimeoutSec();
        boolean shouldLock = false;
        boolean alreadyLocked = false;
        boolean chatOnly = false;
        synchronized (LOCK) {
            if (appLocked || chatLocked) {
                alreadyLocked = true;
                chatOnly = chatLocked && !appLocked;
            }
            if (isAppScopeEnabled()) {
                if (shouldRequireAppUnlock(appUnlockedThisSession, backgroundedAtRealtimeMs, now, timeoutSec)) {
                    appLocked = true;
                    shouldLock = true;
                    chatOnly = false;
                }
            } else if (isChatScopeEnabled() && isInChatAreaLocked()) {
                if (shouldRequireChatBackgroundRelock(backgroundedAtRealtimeMs, now, timeoutSec)) {
                    chatLocked = true;
                    shouldLock = true;
                    chatOnly = true;
                }
            }
        }
        if (shouldLock) {
            final boolean isChatOnly = chatOnly;
            postMain(() -> showShieldAndPromptOnUi(activity, isChatOnly));
        } else if (alreadyLocked) {
            final boolean isChatOnly = chatOnly;
            postMain(() -> attachRecentsShieldOnUi(activity, isChatOnly));
        }
    }

    /** Split-screen & rotation guard: unconditionally re-attaches opaque shield on start whenever already locked. */
    public static void onActivityStarted(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!isFeatureActive() || !isDeviceSecure(activity)) {
            return;
        }
        boolean lockedNow;
        boolean chatOnly;
        synchronized (LOCK) {
            lockedNow = appLocked || chatLocked;
            chatOnly = chatLocked && !appLocked;
        }
        if (lockedNow) {
            postMain(() -> attachRecentsShieldOnUi(activity, chatOnly));
        }
    }

    /** Called by {@link LocketLifecycle} when {@code MainActivity} resumes. */
    public static void onActivityResumed(Activity activity) {
        if (activity == null) {
            return;
        }
        if (!isFeatureActive() || !isDeviceSecure(activity)) {
            if (isLocked()) {
                onSettingsChanged();
            }
            return;
        }
        if (LocketResultActivity.isInFlightOrRecentlyCompleted()) {
            synchronized (LOCK) {
                backgroundedAtRealtimeMs = 0L;
            }
            if (!isLocked()) {
                postMain(() -> removeShieldOnUi(activity));
            }
            return;
        }
        long now = SystemClock.elapsedRealtime();
        int timeoutSec = getTimeoutSec();
        boolean needLock = false;
        boolean alreadyLocked;
        boolean waitingLeave;
        synchronized (LOCK) {
            if (isAppScopeEnabled() && !appLocked) {
                if (shouldRequireAppUnlock(appUnlockedThisSession, backgroundedAtRealtimeMs, now, timeoutSec)) {
                    appLocked = true;
                    needLock = true;
                }
            } else if (isChatScopeEnabled() && !appLocked && !chatLocked && isInChatAreaLocked()) {
                if (shouldRequireChatBackgroundRelock(backgroundedAtRealtimeMs, now, timeoutSec)) {
                    chatLocked = true;
                    needLock = true;
                }
            }
            alreadyLocked = appLocked || chatLocked;
            waitingLeave = awaitingCancelLeave;
            if (!needLock && !alreadyLocked) {
                backgroundedAtRealtimeMs = 0L;
            }
        }
        if (needLock || alreadyLocked) {
            boolean chatOnly;
            synchronized (LOCK) {
                chatOnly = chatLocked && !appLocked;
            }
            postMain(() -> showShieldAndPromptOnUi(activity, chatOnly));
        } else if (!waitingLeave) {
            // Remove pause-time recents shield if timeout did not expire.
            postMain(() -> removeShieldOnUi(activity));
        }
    }

    /** Called by {@link LocketLifecycle} when {@code MainActivity} pauses; shields recents snapshot. */
    public static void onActivityPaused(Activity activity) {
        if (activity == null || LocketResultActivity.isInFlightOrRecentlyCompleted()) {
            return;
        }
        boolean shouldShield = isAppScopeEnabled() || (isChatScopeEnabled() && isInChatArea());
        if (!shouldShield || !isDeviceSecure(activity)) {
            return;
        }
        final boolean chatOnly = !isAppScopeEnabled();
        postMain(() -> attachRecentsShieldOnUi(activity, chatOnly));
    }

    /** Called by {@link LocketLifecycle} when {@code MainActivity} is destroyed. */
    public static void onActivityDestroyed(Activity activity) {
        unregisterPredictiveBackGuard(activity);
        cancelActivePrompt();
        clearPendingCancelShieldDropOnUi();
        synchronized (LOCK) {
            promptInFlight = false;
            if (shieldedActivityRef.get() == activity) {
                shieldedActivityRef.clear();
                shieldViewRef.clear();
                addedFlagSecure = false;
            }
        }
    }

    /**
     * Backwards-compatible alias for {@link #onChatTabEntered()}.
     */
    public static void onChatRouteEntered() {
        onChatTabEntered();
    }

    /** Triggered by Hermes {@code HomeTabs} {@code focus} ({@code locket:lock:chat}) on entering {@code ConversationStack}. */
    public static void onChatTabEntered() {
        synchronized (LOCK) {
            inChatTab = true;
            awaitingCancelLeave = false;
        }
        maybePromptChatLock();
    }

    /** Triggered by Hermes {@code HomeTabs} ({@code locket:lock:1}) on entering a deep-linked DM/Group thread. */
    public static void onChatThreadEntered() {
        synchronized (LOCK) {
            inChatThread = true;
            awaitingCancelLeave = false;
        }
        maybePromptChatLock();
    }

    /** Triggered by Hermes {@code HomeTabs} {@code focus} ({@code locket:lock:Home}) on returning to {@code Home}. */
    public static void onHomeTabEntered() {
        boolean dropShield;
        synchronized (LOCK) {
            inChatTab = false;
            inChatThread = false;
            dropShield = awaitingCancelLeave && !appLocked;
            if (dropShield) {
                chatLocked = false;
            }
            awaitingCancelLeave = false;
        }
        if (dropShield) {
            postMain(() -> {
                clearPendingCancelShieldDropOnUi();
                Activity act = LocketPatchesEntry.getCurrentActivity();
                removeShieldOnUi(act != null ? act : shieldedActivityRef.get());
            });
        }
    }

    /** Triggered by Hermes {@code HomeTabs} ({@code locket:lock:0}) when leaving an individual DM/Group thread. */
    public static void onChatThreadLeft() {
        boolean dropShield;
        synchronized (LOCK) {
            inChatThread = false;
            dropShield = !inChatTab && awaitingCancelLeave && !appLocked;
            if (dropShield) {
                chatLocked = false;
                awaitingCancelLeave = false;
            }
        }
        if (dropShield) {
            postMain(() -> {
                clearPendingCancelShieldDropOnUi();
                Activity act = LocketPatchesEntry.getCurrentActivity();
                removeShieldOnUi(act != null ? act : shieldedActivityRef.get());
            });
        }
    }

    private static void maybePromptChatLock() {
        if (!isChatScopeEnabled()) {
            return;
        }
        postMain(() -> {
            Activity activity = LocketPatchesEntry.getCurrentActivity();
            if (activity == null || !isDeviceSecure(activity)) {
                return;
            }
            long now = SystemClock.elapsedRealtime();
            int timeoutSec = getTimeoutSec();
            boolean shouldLock;
            synchronized (LOCK) {
                if (appLocked || chatLocked) {
                    return;
                }
                shouldLock = shouldRequireChatUnlock(lastChatUnlockRealtimeMs, now, timeoutSec);
                if (shouldLock) {
                    chatLocked = true;
                }
            }
            if (shouldLock) {
                showShieldAndPromptOnUi(activity, true);
            }
        });
    }

    private static boolean isInChatArea() {
        synchronized (LOCK) {
            return isInChatAreaLocked();
        }
    }

    private static boolean isInChatAreaLocked() {
        return inChatTab || inChatThread;
    }

    private static boolean isFeatureActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.APP_CHAT_LOCK)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.APP_CHAT_LOCK);
    }

    private static boolean isAppScopeEnabled() {
        if (!isFeatureActive()) {
            return false;
        }
        String scope = LocketPatchesSettings.getOptionString(LocketPatchOption.APP_LOCK_SCOPE);
        return SCOPE_APP.equals(scope) || SCOPE_BOTH.equals(scope);
    }

    private static boolean isChatScopeEnabled() {
        if (!isFeatureActive()) {
            return false;
        }
        String scope = LocketPatchesSettings.getOptionString(LocketPatchOption.APP_LOCK_SCOPE);
        return SCOPE_CHAT.equals(scope) || SCOPE_BOTH.equals(scope);
    }

    private static int getTimeoutSec() {
        return LocketPatchesSettings.getOptionInt(LocketPatchOption.APP_LOCK_TIMEOUT_SEC);
    }

    static boolean isDeviceSecure(Context context) {
        if (context == null) {
            return false;
        }
        try {
            KeyguardManager km = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
            boolean secure = km != null && km.isDeviceSecure();
            if (!secure && !loggedNoKeyguard) {
                loggedNoKeyguard = true;
                LocketPatchesLogger.info("AppLock", "Device has no lock-screen credential enrolled; bypassing lock");
            }
            return secure;
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("AppLock", "KeyguardManager check failed: " + ex.getMessage());
            return false;
        }
    }

    private static void attachRecentsShieldOnUi(Activity activity, boolean chatOnly) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        applyWindowSecureFlag(activity);
        ensureShieldAttachedOnUi(activity, chatOnly);
    }

    private static void showShieldAndPromptOnUi(Activity activity, boolean chatOnly) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        LocketPatchesEntry.dismissIfShowing();
        applyWindowSecureFlag(activity);
        ensureShieldAttachedOnUi(activity, chatOnly);
        synchronized (LOCK) {
            if (promptInFlight) {
                return;
            }
            promptInFlight = true;
        }
        launchSystemAuthOnUi(activity, chatOnly);
    }

    private static void applyWindowSecureFlag(Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window != null) {
                WindowManager.LayoutParams attrs = window.getAttributes();
                boolean alreadySecure = attrs != null
                        && (attrs.flags & WindowManager.LayoutParams.FLAG_SECURE) != 0;
                if (!alreadySecure) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                    synchronized (LOCK) {
                        addedFlagSecure = true;
                    }
                }
            }
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("AppLock", "Failed to apply FLAG_SECURE: " + ex.getMessage());
        }
    }

    private static void ensureShieldAttachedOnUi(Activity activity, boolean chatOnly) {
        app.zaxor.aurora.AuroraComponents.dismissAllForActivity(activity);
        Window window = activity.getWindow();
        ViewGroup hostRoot = window != null && window.getDecorView() instanceof ViewGroup
                ? (ViewGroup) window.getDecorView()
                : (ViewGroup) activity.findViewById(android.R.id.content);
        if (hostRoot == null) {
            return;
        }
        View existing = hostRoot.findViewById(SHIELD_VIEW_ID);
        if (existing != null) {
            updateShieldCopy(existing, chatOnly);
            existing.setVisibility(View.VISIBLE);
            existing.bringToFront();
            existing.requestLayout();
            hideUnderlyingAccessibilityOnUi(hostRoot, existing);
            registerPredictiveBackGuard(activity);
            synchronized (LOCK) {
                shieldedActivityRef = new WeakReference<>(activity);
                shieldViewRef = new WeakReference<>(existing);
            }
            return;
        }

        LocketTheme theme = new LocketTheme(activity);
        FrameLayout shield = new FrameLayout(activity) {
            @Override
            public boolean dispatchKeyEvent(KeyEvent event) {
                if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                    if (event.getAction() == KeyEvent.ACTION_UP) {
                        boolean isChatOnly;
                        synchronized (LOCK) {
                            isChatOnly = chatLocked && !appLocked;
                        }
                        if (isChatOnly) {
                            onChatLockCancelledOnUi(activity);
                        } else if (!activity.isFinishing() && !activity.isDestroyed()) {
                            activity.moveTaskToBack(true);
                        }
                    }
                    return true;
                }
                return super.dispatchKeyEvent(event);
            }
        };
        shield.setId(SHIELD_VIEW_ID);
        shield.setBackgroundColor(LocketTheme.COLOR_SHEET_BG);
        shield.setClickable(true);
        shield.setFocusable(true);
        shield.setFocusableInTouchMode(true);
        shield.setElevation(100f);
        shield.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event != null && event.getAction() == KeyEvent.ACTION_UP) {
                boolean isChatOnly;
                synchronized (LOCK) {
                    isChatOnly = chatLocked && !appLocked;
                }
                if (isChatOnly) {
                    onChatLockCancelledOnUi(activity);
                    return true;
                }
                activity.moveTaskToBack(true);
                return true;
            }
            return true;
        });

        LinearLayout center = new LinearLayout(activity);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER_HORIZONTAL);
        center.setPadding(theme.dp(32), theme.dp(32), theme.dp(32), theme.dp(32));
        FrameLayout.LayoutParams centerLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        center.setLayoutParams(centerLp);

        LocketSheetComponents ui = new LocketSheetComponents(theme);
        View lockBadge = ui.buildIconBadge(
                "ic_shield_locked", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT, theme.dp(64), theme.dp(30));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(64), theme.dp(64));
        badgeLp.bottomMargin = theme.dp(18);
        lockBadge.setLayoutParams(badgeLp);
        center.addView(lockBadge);

        TextView title = new TextView(activity);
        title.setTag("lp_lock_title");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(theme.fontBold);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        title.setMaxLines(2);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        center.addView(title);

        TextView subtitle = new TextView(activity);
        subtitle.setTag("lp_lock_subtitle");
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setGravity(Gravity.CENTER_HORIZONTAL);
        subtitle.setMaxLines(3);
        subtitle.setPadding(0, theme.dp(6), 0, theme.dp(24));
        subtitle.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        center.addView(subtitle);

        TextView unlockBtn = new TextView(activity);
        unlockBtn.setText(LocketI18n.tr("Mở khóa", "Unlock"));
        unlockBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        unlockBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        unlockBtn.setTypeface(theme.fontBold);
        unlockBtn.setGravity(Gravity.CENTER);
        unlockBtn.setSingleLine(true);
        unlockBtn.setMinWidth(theme.dp(156));
        unlockBtn.setPadding(theme.dp(34), theme.dp(12), theme.dp(34), theme.dp(12));
        GradientDrawable unlockBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        unlockBg.setCornerRadius(theme.dp(22));
        unlockBtn.setBackground(unlockBg);
        unlockBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        unlockBtn.setOnClickListener(v -> {
            boolean isChatOnly;
            synchronized (LOCK) {
                isChatOnly = chatLocked && !appLocked;
                promptInFlight = false;
            }
            showShieldAndPromptOnUi(activity, isChatOnly);
        });
        center.addView(unlockBtn);

        TextView backBtn = new TextView(activity);
        backBtn.setTag("lp_lock_back_btn");
        backBtn.setText(LocketI18n.tr("Quay lại Camera", "Back to Camera"));
        backBtn.setTextColor(LocketTheme.COLOR_WHITE_60);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        backBtn.setTypeface(theme.fontSemibold);
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setSingleLine(true);
        backBtn.setPadding(theme.dp(20), theme.dp(14), theme.dp(20), theme.dp(8));
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        backLp.topMargin = theme.dp(4);
        backBtn.setLayoutParams(backLp);
        backBtn.setOnClickListener(v -> onChatLockCancelledOnUi(activity));
        center.addView(backBtn);

        shield.addView(center);
        updateShieldCopy(shield, chatOnly);

        hostRoot.addView(shield, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        hideUnderlyingAccessibilityOnUi(hostRoot, shield);
        shield.requestFocus();
        registerPredictiveBackGuard(activity);
        synchronized (LOCK) {
            shieldedActivityRef = new WeakReference<>(activity);
            shieldViewRef = new WeakReference<>(shield);
        }
    }

    private static void hideUnderlyingAccessibilityOnUi(ViewGroup parent, View shield) {
        if (parent == null) {
            return;
        }
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child == null || child == shield || child.getId() == SHIELD_VIEW_ID) {
                continue;
            }
            synchronized (SAVED_A11Y_IMPORTANCE) {
                if (!SAVED_A11Y_IMPORTANCE.containsKey(child)) {
                    SAVED_A11Y_IMPORTANCE.put(child, Integer.valueOf(child.getImportantForAccessibility()));
                }
            }
            child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
    }

    private static void restoreUnderlyingAccessibilityOnUi(ViewGroup parent) {
        if (parent == null) {
            return;
        }
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child == null) {
                continue;
            }
            Integer prev;
            synchronized (SAVED_A11Y_IMPORTANCE) {
                prev = SAVED_A11Y_IMPORTANCE.remove(child);
            }
            if (prev != null) {
                child.setImportantForAccessibility(prev.intValue());
            }
        }
    }

    private static void registerPredictiveBackGuard(final Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) {
            return;
        }
        if (BACK_INVOKED_CALLBACKS.containsKey(activity)) {
            return;
        }
        final WeakReference<Activity> hostRef = new WeakReference<>(activity);
        Object callback = AuroraBackGuard.registerPredictiveBack(
                activity,
                AuroraBackGuard.PRIORITY_OVERLAY,
                "LocketAppLockBackGuard",
                () -> {
                    Activity act = hostRef.get();
                    if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                        boolean isChatOnly;
                        synchronized (LOCK) {
                            isChatOnly = chatLocked && !appLocked;
                        }
                        if (isChatOnly) {
                            onChatLockCancelledOnUi(act);
                        } else {
                            act.moveTaskToBack(true);
                        }
                    }
                });
        if (callback != null) {
            BACK_INVOKED_CALLBACKS.put(activity, callback);
        }
    }

    private static void unregisterPredictiveBackGuard(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 33) {
            return;
        }
        Object cb = BACK_INVOKED_CALLBACKS.remove(activity);
        AuroraBackGuard.unregisterPredictiveBack(activity, cb);
    }

    private static void updateShieldCopy(View shield, boolean chatOnly) {
        TextView title = shield.findViewWithTag("lp_lock_title");
        if (title != null) {
            title.setText(chatOnly
                    ? LocketI18n.tr("Mục Chat đang được khóa", "Chat is locked")
                    : LocketI18n.tr("Locket đang được khóa", "Locket is locked"));
        }
        TextView subtitle = shield.findViewWithTag("lp_lock_subtitle");
        if (subtitle != null) {
            subtitle.setText(chatOnly
                    ? LocketI18n.tr("Xác thực sinh trắc học hoặc PIN để mở tin nhắn", "Authenticate to open your messages")
                    : LocketI18n.tr("Xác thực sinh trắc học hoặc PIN để tiếp tục", "Authenticate to continue"));
        }
        View backBtn = shield.findViewWithTag("lp_lock_back_btn");
        if (backBtn != null) {
            backBtn.setVisibility(chatOnly ? View.VISIBLE : View.GONE);
        }
    }

    private static void removeShieldOnUi(Activity activity) {
        View view;
        Activity host = activity;
        boolean clearFlag;
        synchronized (LOCK) {
            view = shieldViewRef.get();
            if (host == null) {
                host = shieldedActivityRef.get();
            }
            shieldViewRef.clear();
            shieldedActivityRef.clear();
            clearFlag = addedFlagSecure;
            addedFlagSecure = false;
        }
        unregisterPredictiveBackGuard(host);
        ViewGroup removedParent = null;
        if (view != null && view.getParent() instanceof ViewGroup) {
            removedParent = (ViewGroup) view.getParent();
            removedParent.removeView(view);
        } else if (host != null && !host.isDestroyed()) {
            Window w = host.getWindow();
            ViewGroup decor = w != null && w.getDecorView() instanceof ViewGroup
                    ? (ViewGroup) w.getDecorView() : null;
            if (decor != null) {
                View found = decor.findViewById(SHIELD_VIEW_ID);
                if (found != null) {
                    decor.removeView(found);
                    removedParent = decor;
                }
            }
            ViewGroup content = host.findViewById(android.R.id.content);
            if (content != null) {
                View found = content.findViewById(SHIELD_VIEW_ID);
                if (found != null) {
                    content.removeView(found);
                    if (removedParent == null) {
                        removedParent = content;
                    }
                }
            }
        }
        if (removedParent != null) {
            restoreUnderlyingAccessibilityOnUi(removedParent);
        } else if (host != null && !host.isDestroyed() && host.getWindow() != null
                && host.getWindow().getDecorView() instanceof ViewGroup) {
            restoreUnderlyingAccessibilityOnUi((ViewGroup) host.getWindow().getDecorView());
        }
        if (clearFlag && host != null && !host.isDestroyed() && !LocketPanicShield.isShieldActive()) {
            try {
                Window window = host.getWindow();
                if (window != null) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            } catch (RuntimeException ignored) {
                // Ignore teardown race.
            }
        }
    }

    private static void launchSystemAuthOnUi(Activity activity, boolean chatOnly) {
        String title = chatOnly
                ? LocketI18n.tr("Mở khóa mục Chat", "Unlock Chat")
                : LocketI18n.tr("Mở khóa Locket", "Unlock Locket");
        String subtitle = chatOnly
                ? LocketI18n.tr("Xác thực danh tính để xem tin nhắn", "Verify your identity to view messages")
                : LocketI18n.tr("Xác thực danh tính để mở Locket", "Verify your identity to open Locket");

        if (Build.VERSION.SDK_INT >= 28) {
            if (BiometricApi28.showPrompt(activity, title, subtitle, chatOnly)) {
                return;
            }
        }
        launchKeyguardCredentialFallback(activity, title, subtitle, chatOnly);
    }

    @SuppressWarnings("deprecation")
    private static void launchKeyguardCredentialFallback(
            Activity activity,
            String title,
            String subtitle,
            boolean chatOnly
    ) {
        KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
        if (km == null || !km.isDeviceSecure()) {
            onUnlockSucceededOnUi(activity, chatOnly);
            return;
        }
        Intent intent = km.createConfirmDeviceCredentialIntent(title, subtitle);
        if (intent == null) {
            // Fail closed when device is secured but OEM/profile returned null credential intent.
            synchronized (LOCK) {
                promptInFlight = false;
            }
            if (chatOnly) {
                onChatLockCancelledOnUi(activity);
            }
            return;
        }
        LocketResultActivity.launch(activity, intent, (resultCode, data) -> postMain(() -> {
            synchronized (LOCK) {
                promptInFlight = false;
            }
            if (resultCode == Activity.RESULT_OK) {
                onUnlockSucceededOnUi(activity, chatOnly);
            } else if (chatOnly) {
                onChatLockCancelledOnUi(activity);
            }
        }));
    }

    @SuppressWarnings("deprecation")
    private static void launchKeyguardActionFallback(
            Activity activity,
            String title,
            String subtitle,
            Runnable onAuthorized,
            Runnable onDenied
    ) {
        KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
        if (km == null || !km.isDeviceSecure()) {
            onAuthorized.run();
            return;
        }
        Intent intent = km.createConfirmDeviceCredentialIntent(title, subtitle);
        if (intent == null) {
            // Fail closed when device is secured but OEM/profile returned null credential intent.
            if (onDenied != null) {
                onDenied.run();
            }
            return;
        }
        LocketResultActivity.launch(activity, intent, (resultCode, data) -> postMain(() -> {
            if (resultCode == Activity.RESULT_OK) {
                onAuthorized.run();
            } else if (onDenied != null) {
                onDenied.run();
            }
        }));
    }

    private static void onUnlockSucceededOnUi(Activity activity, boolean chatOnly) {
        long now = SystemClock.elapsedRealtime();
        clearPendingCancelShieldDropOnUi();
        synchronized (LOCK) {
            promptInFlight = false;
            activeCancelSignal = null;
            awaitingCancelLeave = false;
            if (chatOnly) {
                chatLocked = false;
                backgroundedAtRealtimeMs = 0L;
                lastChatUnlockRealtimeMs = now;
            } else {
                appLocked = false;
                chatLocked = false;
                appUnlockedThisSession = true;
                backgroundedAtRealtimeMs = 0L;
                lastChatUnlockRealtimeMs = now;
            }
        }
        removeShieldOnUi(activity);
        LocketDisplayRefresh.applyRecentsPrivacy(activity);
        LocketPatchesLogger.debug("AppLock", (chatOnly ? "Chat" : "App") + " unlocked");
    }

    private static void onChatLockCancelledOnUi(Activity activity) {
        cancelActivePrompt();
        clearPendingCancelShieldDropOnUi();
        boolean emitted = LocketJsChannel.emit("navigate", "Home", 0.0d);
        if (!emitted) {
            synchronized (LOCK) {
                promptInFlight = false;
                chatLocked = true;
                awaitingCancelLeave = false;
            }
            LocketPatchesLogger.warn("AppLock", "Chat lock cancel navigate skipped (JS channel unready); backgrounding task");
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                activity.moveTaskToBack(true);
            }
            return;
        }
        synchronized (LOCK) {
            promptInFlight = false;
            chatLocked = true;
            awaitingCancelLeave = true;
        }
        // Keep the #171717 shield up until JS confirms navigation back to Home; fail closed if Chat stays open.
        Handler h = resolveMainHandler();
        Runnable fallback = () -> {
            boolean stillInChat;
            boolean shouldDrop;
            synchronized (LOCK) {
                pendingCancelShieldDrop = null;
                stillInChat = isInChatAreaLocked();
                shouldDrop = awaitingCancelLeave && !appLocked && !stillInChat;
                awaitingCancelLeave = false;
                if (shouldDrop) {
                    chatLocked = false;
                } else if (stillInChat) {
                    chatLocked = true;
                }
            }
            if (shouldDrop) {
                removeShieldOnUi(activity);
            } else if (stillInChat) {
                LocketPatchesLogger.warn("AppLock", "Chat route still active after cancel fallback; keeping shield and backgrounding");
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.moveTaskToBack(true);
                }
            }
        };
        if (h != null) {
            synchronized (LOCK) {
                pendingCancelShieldDrop = fallback;
            }
            h.postDelayed(fallback, CANCEL_NAVIGATE_SHIELD_FALLBACK_MS);
        } else {
            boolean stillInChat;
            synchronized (LOCK) {
                awaitingCancelLeave = false;
                stillInChat = isInChatAreaLocked();
                if (!stillInChat) {
                    chatLocked = false;
                }
            }
            if (!stillInChat) {
                removeShieldOnUi(activity);
            } else if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                activity.moveTaskToBack(true);
            }
        }
        LocketPatchesLogger.debug("AppLock", "Chat lock cancelled -> navigating back to Home");
    }

    private static void clearPendingCancelShieldDropOnUi() {
        Runnable pending;
        synchronized (LOCK) {
            pending = pendingCancelShieldDrop;
            pendingCancelShieldDrop = null;
        }
        if (pending != null) {
            Handler h = resolveMainHandler();
            if (h != null) {
                h.removeCallbacks(pending);
            }
        }
    }

    private static void cancelActivePrompt() {
        CancellationSignal sig;
        synchronized (LOCK) {
            sig = activeCancelSignal;
            activeCancelSignal = null;
        }
        if (sig != null) {
            try {
                sig.cancel();
            } catch (RuntimeException ignored) {
                // Ignore cancel race.
            }
        }
    }

    private static Handler resolveMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            Looper looper = Looper.getMainLooper();
            if (looper == null) {
                return null;
            }
            h = new Handler(looper);
            mainHandler = h;
        }
        return h;
    }

    private static void postMain(Runnable action) {
        Handler h = resolveMainHandler();
        if (h == null) {
            return;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run();
        } else {
            h.post(action);
        }
    }

    /**
     * Isolated API 28+ {@link BiometricPrompt} bridge so API 26–27 ART never resolves
     * {@code android.hardware.biometrics.*} during class verification of {@link LocketAppLock}.
     */
    private static final class BiometricApi28 {
        private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
        private static final String BIO_KEY_ALIAS = "kazexor_locket_bio_aes256_v1";
        private static final String CIPHER_SPEC = "AES/GCM/NoPadding";
        private static final byte[] CHALLENGE_BYTES = new byte[] { 0x4B, 0x58, 0x30, 0x52, 0x24, 0x01 };

        private BiometricApi28() {
        }

        private static SecretKey loadOrCreateKey(boolean forceRecreate) throws Exception {
            KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
            ks.load(null);
            if (forceRecreate && ks.containsAlias(BIO_KEY_ALIAS)) {
                ks.deleteEntry(BIO_KEY_ALIAS);
            }
            if (ks.containsAlias(BIO_KEY_ALIAS)) {
                KeyStore.Entry entry = ks.getEntry(BIO_KEY_ALIAS, null);
                if (entry instanceof KeyStore.SecretKeyEntry) {
                    return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
                }
            }
            KeyGenerator gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
            KeyGenParameterSpec.Builder spec = new KeyGenParameterSpec.Builder(
                    BIO_KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
            )
                    .setKeySize(256)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setUserAuthenticationRequired(true)
                    .setInvalidatedByBiometricEnrollment(true);
            gen.init(spec.build());
            return gen.generateKey();
        }

        private static BiometricPrompt.CryptoObject tryCreateCryptoObject() {
            if (Build.VERSION.SDK_INT < 28) return null;
            try {
                SecretKey key = loadOrCreateKey(false);
                Cipher cipher = Cipher.getInstance(CIPHER_SPEC);
                try {
                    cipher.init(Cipher.ENCRYPT_MODE, key);
                } catch (KeyPermanentlyInvalidatedException invalidated) {
                    SecretKey fresh = loadOrCreateKey(true);
                    cipher.init(Cipher.ENCRYPT_MODE, fresh);
                }
                return new BiometricPrompt.CryptoObject(cipher);
            } catch (Throwable ignored) {
                return null;
            }
        }

        private static boolean verifyCryptoProof(BiometricPrompt.AuthenticationResult result, boolean cryptoRequired) {
            if (!cryptoRequired) return true;
            if (result == null) return false;
            try {
                BiometricPrompt.CryptoObject co = result.getCryptoObject();
                Cipher cipher = co != null ? co.getCipher() : null;
                if (cipher == null) return false;
                byte[] sealed = cipher.doFinal(CHALLENGE_BYTES);
                return sealed != null && sealed.length > CHALLENGE_BYTES.length;
            } catch (Throwable t) {
                LocketPatchesLogger.warn("AppLock", "Biometric CryptoObject verification failed: " + t.getClass().getSimpleName());
                return false;
            }
        }

        @SuppressWarnings("deprecation")
        static boolean showPrompt(
                final Activity activity,
                final String title,
                final String subtitle,
                final boolean chatOnly
        ) {
            if (Build.VERSION.SDK_INT < 28) {
                return false;
            }
            try {
                final BiometricPrompt.CryptoObject cryptoObj = tryCreateCryptoObject();
                final boolean useCrypto = cryptoObj != null;
                BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                        .setTitle(title)
                        .setSubtitle(subtitle);
                if (useCrypto) {
                    // Android forbids combining CryptoObject with DEVICE_CREDENTIAL; provide explicit PIN fallback button.
                    builder.setNegativeButton(
                            LocketI18n.tr("Dùng mã PIN thiết bị", "Use device PIN"),
                            activity.getMainExecutor(),
                            (dialog, which) -> postMain(() -> {
                                synchronized (LOCK) {
                                    activeCancelSignal = null;
                                }
                                launchKeyguardCredentialFallback(activity, title, subtitle, chatOnly);
                            })
                    );
                } else if (Build.VERSION.SDK_INT >= 30) {
                    builder.setAllowedAuthenticators(
                            BiometricManager.Authenticators.BIOMETRIC_STRONG
                                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    );
                } else if (Build.VERSION.SDK_INT >= 29) {
                    builder.setDeviceCredentialAllowed(true);
                } else {
                    builder.setNegativeButton(
                            LocketI18n.tr("Dùng mã PIN thiết bị", "Use device PIN"),
                            activity.getMainExecutor(),
                            (dialog, which) -> postMain(() -> {
                                synchronized (LOCK) {
                                    activeCancelSignal = null;
                                }
                                launchKeyguardCredentialFallback(activity, title, subtitle, chatOnly);
                            })
                    );
                }

                BiometricPrompt prompt = builder.build();
                CancellationSignal cancelSignal = new CancellationSignal();
                CancellationSignal prior;
                synchronized (LOCK) {
                    prior = activeCancelSignal;
                    activeCancelSignal = cancelSignal;
                }
                if (prior != null) {
                    try {
                        prior.cancel();
                    } catch (Throwable ignored) {
                    }
                }
                BiometricPrompt.AuthenticationCallback cb = new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        if (!verifyCryptoProof(result, useCrypto)) {
                            postMain(() -> {
                                synchronized (LOCK) {
                                    if (activeCancelSignal != cancelSignal) return;
                                    promptInFlight = false;
                                    activeCancelSignal = null;
                                }
                                launchKeyguardCredentialFallback(activity, title, subtitle, chatOnly);
                            });
                            return;
                        }
                        postMain(() -> {
                            synchronized (LOCK) {
                                if (activeCancelSignal != cancelSignal) {
                                    return;
                                }
                                activeCancelSignal = null;
                            }
                            onUnlockSucceededOnUi(activity, chatOnly);
                        });
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        postMain(() -> {
                            synchronized (LOCK) {
                                if (activeCancelSignal != cancelSignal) {
                                    return;
                                }
                                promptInFlight = false;
                                activeCancelSignal = null;
                            }
                            if (isDeviceSecure(activity)
                                    && (errorCode == BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS
                                    || errorCode == BiometricPrompt.BIOMETRIC_ERROR_HW_NOT_PRESENT
                                    || errorCode == BiometricPrompt.BIOMETRIC_ERROR_HW_UNAVAILABLE
                                    || errorCode == BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT
                                    || errorCode == BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT_PERMANENT)) {
                                synchronized (LOCK) {
                                    promptInFlight = true;
                                }
                                launchKeyguardCredentialFallback(activity, title, subtitle, chatOnly);
                                return;
                            }
                            if (chatOnly && (errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED
                                    || errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED)) {
                                onChatLockCancelledOnUi(activity);
                            }
                        });
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        // Keep prompt open for retry.
                    }
                };
                if (useCrypto) {
                    prompt.authenticate(cryptoObj, cancelSignal, activity.getMainExecutor(), cb);
                } else {
                    prompt.authenticate(cancelSignal, activity.getMainExecutor(), cb);
                }
                return true;
            } catch (Throwable ex) {
                LocketPatchesLogger.warn("AppLock", "BiometricPrompt failed; falling back to Keyguard: " + ex.getMessage());
                synchronized (LOCK) {
                    activeCancelSignal = null;
                }
                return false;
            }
        }

        @SuppressWarnings("deprecation")
        static boolean showActionPrompt(
                final Activity activity,
                final String title,
                final String subtitle,
                final Runnable onAuthorized,
                final Runnable onDenied
        ) {
            if (Build.VERSION.SDK_INT < 28) {
                return false;
            }
            try {
                BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                        .setTitle(title)
                        .setSubtitle(subtitle);
                if (Build.VERSION.SDK_INT >= 30) {
                    builder.setAllowedAuthenticators(
                            BiometricManager.Authenticators.BIOMETRIC_STRONG
                                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    );
                } else if (Build.VERSION.SDK_INT >= 29) {
                    builder.setDeviceCredentialAllowed(true);
                } else {
                    builder.setNegativeButton(
                            LocketI18n.tr("Dùng mã PIN thiết bị", "Use device PIN"),
                            activity.getMainExecutor(),
                            (dialog, which) -> postMain(() ->
                                    launchKeyguardActionFallback(activity, title, subtitle, onAuthorized, onDenied))
                    );
                }
                BiometricPrompt prompt = builder.build();
                CancellationSignal cancelSignal = new CancellationSignal();
                prompt.authenticate(
                        cancelSignal,
                        activity.getMainExecutor(),
                        new BiometricPrompt.AuthenticationCallback() {
                            @Override
                            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                                postMain(onAuthorized);
                            }

                            @Override
                            public void onAuthenticationError(int errorCode, CharSequence errString) {
                                postMain(() -> {
                                    if (isDeviceSecure(activity)
                                            && (errorCode == BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS
                                            || errorCode == BiometricPrompt.BIOMETRIC_ERROR_HW_NOT_PRESENT
                                            || errorCode == BiometricPrompt.BIOMETRIC_ERROR_HW_UNAVAILABLE
                                            || errorCode == BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT
                                            || errorCode == BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT_PERMANENT)) {
                                        launchKeyguardActionFallback(activity, title, subtitle, onAuthorized, onDenied);
                                        return;
                                    }
                                    if (onDenied != null) {
                                        onDenied.run();
                                    }
                                });
                            }
                        }
                );
                return true;
            } catch (Throwable ex) {
                LocketPatchesLogger.warn("AppLock", "Action BiometricPrompt failed: " + ex.getClass().getSimpleName());
                return false;
            }
        }
    }
}
