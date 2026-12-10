// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketAppLock.java
// Java / Android API 26+ / Biometric & device-credential App Lock and Chat Lock with recents privacy shield

package io.github.ryuuseiakira.locket.extension;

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

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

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
    private static final long SYSTEM_PERMISSION_PROMPT_GRACE_MS = 15_000L;

    private static final Object LOCK = new Object();
    private static volatile Handler mainHandler;

    private static boolean appUnlockedThisSession;
    private static long backgroundedAtRealtimeMs;
    private static long lastChatUnlockRealtimeMs;
    private static long systemPermissionPromptRealtimeMs;
    private static boolean appLocked;
    private static boolean chatLocked;
    private static boolean inChatTab;
    private static boolean inChatThread;
    private static boolean awaitingCancelLeave;
    private static Runnable pendingCancelShieldDrop;
    private static boolean promptInFlight;
    private static boolean actionPromptInFlight;
    private static boolean addedFlagSecure;
    private static boolean loggedNoKeyguard;

    private static WeakReference<Activity> shieldedActivityRef = new WeakReference<>(null);
    private static WeakReference<View> shieldViewRef = new WeakReference<>(null);
    private static CancellationSignal activeCancelSignal;
    private static CancellationSignal activeActionCancelSignal;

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

    static boolean isPermissionPromptGraceActive(long permStartMs, long nowMs) {
        return permStartMs > 0L && nowMs >= permStartMs && (nowMs - permStartMs) <= SYSTEM_PERMISSION_PROMPT_GRACE_MS;
    }

    private static boolean consumePermissionPromptGraceLocked(long nowMs) {
        long permStart = systemPermissionPromptRealtimeMs;
        systemPermissionPromptRealtimeMs = 0L;
        if (isPermissionPromptGraceActive(permStart, nowMs)) {
            backgroundedAtRealtimeMs = 0L;
            return true;
        }
        return false;
    }

    private static boolean isWithinPermissionPromptGrace(long nowMs) {
        synchronized (LOCK) {
            return isPermissionPromptGraceActive(systemPermissionPromptRealtimeMs, nowMs);
        }
    }

    /**
     * Records the monotonic start timestamp of an OS runtime permission dialog (e.g. microphone).
     */
    public static void onSystemPermissionPromptStarted() {
        synchronized (LOCK) {
            try {
                systemPermissionPromptRealtimeMs = SystemClock.elapsedRealtime();
            } catch (RuntimeException ignored) {
                // Pure JVM unit tests without Android SystemClock.
            }
        }
    }

    /** Called when settings change live (feature toggled OFF/ON, scope changed, or paused). */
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
                    backgroundedAtRealtimeMs = 0L;
                    act = shieldedActivityRef.get();
                }
                removeShieldOnUi(act != null ? act : LocketPatchesEntry.getCurrentActivity());
                LocketShareReceiver.flushPendingIfReady();
            });
            return;
        }
        postMain(() -> {
            boolean dropChatShield = false;
            Activity act = null;
            boolean inForeground = LocketLifecycle.getResumedActivity() != null
                    || LocketPatchesEntry.getCurrentActivity() != null;
            synchronized (LOCK) {
                if (!isChatScopeEnabled() && chatLocked && !appLocked) {
                    chatLocked = false;
                    awaitingCancelLeave = false;
                    promptInFlight = false;
                    dropChatShield = true;
                    act = shieldedActivityRef.get();
                }
                if (isAppScopeEnabled() && !appLocked) {
                    appUnlockedThisSession = true;
                    if (inForeground) {
                        backgroundedAtRealtimeMs = 0L;
                    }
                }
            }
            if (dropChatShield) {
                cancelActivePrompt();
                clearPendingCancelShieldDropOnUi();
                removeShieldOnUi(act != null ? act : LocketPatchesEntry.getCurrentActivity());
            }
        });
    }

    /** Called by {@link LocketLifecycle} when the app leaves the foreground (startedCount -> 0). */
    public static void onAppBackgrounded() {
        if (LocketResultActivity.isKeyguardAuthInFlightOrRecentlyCompleted()) {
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
        if (LocketResultActivity.isKeyguardAuthInFlightOrRecentlyCompleted()) {
            synchronized (LOCK) {
                backgroundedAtRealtimeMs = 0L;
            }
            return;
        }
        long now = SystemClock.elapsedRealtime();
        boolean withinPermissionGrace;
        synchronized (LOCK) {
            withinPermissionGrace = consumePermissionPromptGraceLocked(now);
        }
        if (withinPermissionGrace) {
            return;
        }
        if (!isFeatureActive() || !isDeviceSecure(activity)) {
            return;
        }
        int timeoutSec = getTimeoutSec();
        boolean shouldLock = false;
        boolean chatOnly = false;
        synchronized (LOCK) {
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
        }
    }

    /** Called by {@link LocketLifecycle} when {@code MainActivity} resumes. */
    public static void onActivityResumed(Activity activity) {
        if (activity == null) {
            return;
        }
        if (!isFeatureActive() || !isDeviceSecure(activity)) {
            synchronized (LOCK) {
                systemPermissionPromptRealtimeMs = 0L;
                backgroundedAtRealtimeMs = 0L;
            }
            if (isLocked()) {
                onSettingsChanged();
            }
            return;
        }
        if (LocketResultActivity.isKeyguardAuthInFlightOrRecentlyCompleted()) {
            synchronized (LOCK) {
                backgroundedAtRealtimeMs = 0L;
            }
            if (!isLocked()) {
                postMain(() -> removeShieldOnUi(activity));
            }
            return;
        }
        long now = SystemClock.elapsedRealtime();
        boolean withinPermissionGrace;
        synchronized (LOCK) {
            withinPermissionGrace = consumePermissionPromptGraceLocked(now);
        }
        if (withinPermissionGrace) {
            if (!isLocked()) {
                postMain(() -> removeShieldOnUi(activity));
            }
            return;
        }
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
        if (activity == null || LocketResultActivity.isKeyguardAuthInFlightOrRecentlyCompleted()) {
            return;
        }
        try {
            if (isWithinPermissionPromptGrace(SystemClock.elapsedRealtime())) {
                return;
            }
        } catch (RuntimeException ignored) {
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
        CancellationSignal sig;
        CancellationSignal actionSig;
        synchronized (LOCK) {
            if (shieldedActivityRef.get() == activity) {
                shieldedActivityRef.clear();
                shieldViewRef.clear();
                addedFlagSecure = false;
            }
            sig = activeCancelSignal;
            activeCancelSignal = null;
            actionSig = activeActionCancelSignal;
            activeActionCancelSignal = null;
            promptInFlight = false;
            actionPromptInFlight = false;
        }
        if (sig != null) {
            try {
                sig.cancel();
            } catch (RuntimeException ignored) {
                // Ignore cancel race.
            }
        }
        if (actionSig != null) {
            try {
                actionSig.cancel();
            } catch (RuntimeException ignored) {
                // Ignore cancel race.
            }
        }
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
            dropShield = (awaitingCancelLeave || chatLocked) && !appLocked;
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
            dropShield = !inChatTab && (awaitingCancelLeave || chatLocked) && !appLocked;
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

    static boolean isInChatArea() {
        synchronized (LOCK) {
            return isInChatAreaLocked();
        }
    }

    private static boolean isInChatAreaLocked() {
        return inChatTab || inChatThread;
    }

    static boolean isActionAuthRequired(Context context) {
        return isFeatureActive() && isDeviceSecure(context);
    }

    /**
     * Gates sensitive in-app actions (disabling lock, Master Pause, chat/vault export) behind
     * biometric or device-credential authentication whenever {@code APP_CHAT_LOCK} is active
     * and the device has a lock-screen credential enrolled.
     */
    public static void authenticateAction(Activity activity, String title, Runnable onAuthenticated) {
        if (onAuthenticated == null) {
            return;
        }
        if (activity != null && (activity.isFinishing() || activity.isDestroyed())) {
            return;
        }
        if (!isFeatureActive() || !isDeviceSecure(activity)) {
            if (activity == null || (!activity.isFinishing() && !activity.isDestroyed())) {
                onAuthenticated.run();
            }
            return;
        }
        if (activity == null) {
            return;
        }
        final String promptTitle = (title != null && !title.trim().isEmpty()) ? title : "Confirm action";
        final String promptSubtitle = "Verify your identity to continue";
        final AtomicBoolean completed = new AtomicBoolean(false);
        final Runnable onSuccess = () -> {
            synchronized (LOCK) {
                actionPromptInFlight = false;
                activeActionCancelSignal = null;
            }
            if (completed.compareAndSet(false, true)
                    && !activity.isFinishing()
                    && !activity.isDestroyed()) {
                onAuthenticated.run();
            }
        };
        postMain(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            synchronized (LOCK) {
                if (actionPromptInFlight) {
                    return;
                }
                actionPromptInFlight = true;
            }
            if (Build.VERSION.SDK_INT >= 28) {
                if (BiometricApi28.showActionPrompt(activity, promptTitle, promptSubtitle, onSuccess)) {
                    return;
                }
            }
            launchKeyguardActionFallback(activity, promptTitle, promptSubtitle, onSuccess);
        });
    }

    @SuppressWarnings("deprecation")
    private static void launchKeyguardActionFallback(
            Activity activity,
            String title,
            String subtitle,
            Runnable onSuccess
    ) {
        KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
        if (km == null || !km.isDeviceSecure()) {
            onSuccess.run();
            return;
        }
        Intent intent = km.createConfirmDeviceCredentialIntent(title, subtitle);
        if (intent == null) {
            synchronized (LOCK) {
                actionPromptInFlight = false;
                activeActionCancelSignal = null;
            }
            LocketPatchesLogger.warn("AppLock", "Action keyguard intent unavailable on secured device; failing closed");
            return;
        }
        LocketResultActivity.launchKeyguardConfirm(activity, intent, (resultCode, data) -> postMain(() -> {
            synchronized (LOCK) {
                actionPromptInFlight = false;
                activeActionCancelSignal = null;
            }
            if (resultCode == Activity.RESULT_OK) {
                onSuccess.run();
            }
        }));
    }

    private static boolean isFeatureActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.APP_CHAT_LOCK)
                && LocketPatchesSettings.isActive(LocketPatchFeature.APP_CHAT_LOCK);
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
        LocketLifecycle.dismissAllDialogs();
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
        LocketLifecycle.syncSecureFlagOnDialogs(true);
    }

    private static void ensureShieldAttachedOnUi(Activity activity, boolean chatOnly) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) {
            return;
        }
        View existing = content.findViewById(SHIELD_VIEW_ID);
        if (existing != null) {
            updateShieldCopy(existing, chatOnly);
            existing.setVisibility(View.VISIBLE);
            existing.bringToFront();
            existing.requestLayout();
            synchronized (LOCK) {
                shieldedActivityRef = new WeakReference<>(activity);
                shieldViewRef = new WeakReference<>(existing);
            }
            return;
        }

        LocketTheme theme = new LocketTheme(activity);
        FrameLayout shield = new FrameLayout(activity);
        shield.setId(SHIELD_VIEW_ID);
        shield.setBackgroundColor(LocketTheme.COLOR_SHEET_BG);
        shield.setClickable(true);
        shield.setFocusable(true);
        shield.setFocusableInTouchMode(true);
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
        unlockBtn.setText("Unlock");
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
            cancelActivePrompt();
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
        backBtn.setText("Back to Camera");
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

        content.addView(shield, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        shield.requestFocus();
        synchronized (LOCK) {
            shieldedActivityRef = new WeakReference<>(activity);
            shieldViewRef = new WeakReference<>(shield);
        }
    }

    private static void updateShieldCopy(View shield, boolean chatOnly) {
        TextView title = shield.findViewWithTag("lp_lock_title");
        if (title != null) {
            title.setText(chatOnly ? "Chat is locked" : "Locket is locked");
        }
        TextView subtitle = shield.findViewWithTag("lp_lock_subtitle");
        if (subtitle != null) {
            subtitle.setText(chatOnly
                    ? "Authenticate to open your messages"
                    : "Authenticate to continue");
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
        if (view != null && view.getParent() instanceof ViewGroup) {
            ((ViewGroup) view.getParent()).removeView(view);
        } else if (host != null && !host.isDestroyed()) {
            ViewGroup content = host.findViewById(android.R.id.content);
            if (content != null) {
                View found = content.findViewById(SHIELD_VIEW_ID);
                if (found != null) {
                    content.removeView(found);
                }
            }
        }
        if (clearFlag && host != null && !host.isDestroyed()) {
            try {
                Window window = host.getWindow();
                if (window != null) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            } catch (RuntimeException ignored) {
                // Ignore teardown race.
            }
        }
        if (clearFlag) {
            LocketLifecycle.syncSecureFlagOnDialogs(false);
        }
        if (host != null && !host.isDestroyed()) {
            LocketPatchesEntry.enforceScreenshotPrivacy(host);
        }
    }

    private static void launchSystemAuthOnUi(Activity activity, boolean chatOnly) {
        String title = chatOnly ? "Unlock Chat" : "Unlock Locket";
        String subtitle = chatOnly
                ? "Verify your identity to view messages"
                : "Verify your identity to open Locket";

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
            synchronized (LOCK) {
                promptInFlight = false;
                activeCancelSignal = null;
            }
            LocketPatchesLogger.warn("AppLock", "Unlock keyguard intent unavailable on secured device; failing closed");
            if (chatOnly) {
                onChatLockCancelledOnUi(activity);
            }
            return;
        }
        LocketResultActivity.launchKeyguardConfirm(activity, intent, (resultCode, data) -> postMain(() -> {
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
        LocketShareReceiver.flushPendingIfReady();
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
        // Keep the #171717 shield up until JS confirms leaving chat; stay fail-closed if still in chat.
        Handler h = resolveMainHandler();
        Runnable fallback = () -> {
            boolean stillInChat;
            boolean shouldDrop;
            synchronized (LOCK) {
                pendingCancelShieldDrop = null;
                stillInChat = inChatTab || inChatThread;
                if (stillInChat) {
                    awaitingCancelLeave = false;
                    chatLocked = true;
                    shouldDrop = false;
                } else {
                    shouldDrop = awaitingCancelLeave && !appLocked;
                    awaitingCancelLeave = false;
                    if (shouldDrop) {
                        chatLocked = false;
                    }
                }
            }
            if (shouldDrop) {
                removeShieldOnUi(activity);
            } else if (stillInChat) {
                LocketPatchesLogger.warn("AppLock", "Chat lock cancel navigation did not leave chat; keeping shield active");
                ensureShieldAttachedOnUi(activity, true);
            }
        };
        if (h != null) {
            synchronized (LOCK) {
                pendingCancelShieldDrop = fallback;
            }
            h.postDelayed(fallback, CANCEL_NAVIGATE_SHIELD_FALLBACK_MS);
        } else {
            boolean stillInChat;
            boolean shouldDrop;
            synchronized (LOCK) {
                stillInChat = inChatTab || inChatThread;
                awaitingCancelLeave = false;
                if (stillInChat) {
                    chatLocked = true;
                    shouldDrop = false;
                } else {
                    shouldDrop = !appLocked;
                    if (shouldDrop) {
                        chatLocked = false;
                    }
                }
            }
            if (shouldDrop) {
                removeShieldOnUi(activity);
            } else if (stillInChat) {
                ensureShieldAttachedOnUi(activity, true);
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
        CancellationSignal actionSig;
        synchronized (LOCK) {
            sig = activeCancelSignal;
            activeCancelSignal = null;
            actionSig = activeActionCancelSignal;
            activeActionCancelSignal = null;
            actionPromptInFlight = false;
        }
        if (sig != null) {
            try {
                sig.cancel();
            } catch (RuntimeException ignored) {
                // Ignore cancel race.
            }
        }
        if (actionSig != null) {
            try {
                actionSig.cancel();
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
        private BiometricApi28() {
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
                BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                        .setTitle(title)
                        .setSubtitle(subtitle);
                if (Build.VERSION.SDK_INT >= 30) {
                    builder.setAllowedAuthenticators(
                            BiometricManager.Authenticators.BIOMETRIC_STRONG
                                    | BiometricManager.Authenticators.BIOMETRIC_WEAK
                                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    );
                } else if (Build.VERSION.SDK_INT >= 29) {
                    builder.setDeviceCredentialAllowed(true);
                } else {
                    builder.setNegativeButton(
                            "Use device PIN",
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
                synchronized (LOCK) {
                    activeCancelSignal = cancelSignal;
                }
                prompt.authenticate(
                        cancelSignal,
                        activity.getMainExecutor(),
                        new BiometricPrompt.AuthenticationCallback() {
                            @Override
                            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                                postMain(() -> onUnlockSucceededOnUi(activity, chatOnly));
                            }

                            @Override
                            public void onAuthenticationError(int errorCode, CharSequence errString) {
                                postMain(() -> {
                                    synchronized (LOCK) {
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
                        }
                );
                return true;
            } catch (RuntimeException ex) {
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
                final Runnable onSuccess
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
                                    | BiometricManager.Authenticators.BIOMETRIC_WEAK
                                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    );
                } else if (Build.VERSION.SDK_INT >= 29) {
                    builder.setDeviceCredentialAllowed(true);
                } else {
                    builder.setNegativeButton(
                            "Use device PIN",
                            activity.getMainExecutor(),
                            (dialog, which) -> postMain(() -> {
                                synchronized (LOCK) {
                                    activeActionCancelSignal = null;
                                }
                                launchKeyguardActionFallback(activity, title, subtitle, onSuccess);
                            })
                    );
                }

                BiometricPrompt prompt = builder.build();
                CancellationSignal cancelSignal = new CancellationSignal();
                synchronized (LOCK) {
                    activeActionCancelSignal = cancelSignal;
                }
                prompt.authenticate(
                        cancelSignal,
                        activity.getMainExecutor(),
                        new BiometricPrompt.AuthenticationCallback() {
                            @Override
                            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                                postMain(onSuccess);
                            }

                            @Override
                            public void onAuthenticationError(int errorCode, CharSequence errString) {
                                postMain(() -> {
                                    synchronized (LOCK) {
                                        activeActionCancelSignal = null;
                                    }
                                    if (isDeviceSecure(activity)
                                            && (errorCode == BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS
                                            || errorCode == BiometricPrompt.BIOMETRIC_ERROR_HW_NOT_PRESENT
                                            || errorCode == BiometricPrompt.BIOMETRIC_ERROR_HW_UNAVAILABLE
                                            || errorCode == BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT
                                            || errorCode == BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT_PERMANENT)) {
                                        launchKeyguardActionFallback(activity, title, subtitle, onSuccess);
                                        return;
                                    }
                                    synchronized (LOCK) {
                                        actionPromptInFlight = false;
                                    }
                                });
                            }

                            @Override
                            public void onAuthenticationFailed() {
                                // Keep prompt open for retry.
                            }
                        }
                );
                return true;
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("AppLock", "Action BiometricPrompt failed; falling back to Keyguard: " + ex.getMessage());
                synchronized (LOCK) {
                    activeActionCancelSignal = null;
                }
                return false;
            }
        }
    }
}
