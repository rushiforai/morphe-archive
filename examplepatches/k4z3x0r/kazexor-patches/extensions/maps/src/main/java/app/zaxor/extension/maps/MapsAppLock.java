package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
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
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Biometric / Device-Credential App Lock for Google Maps (protects MapsActivity, Saved Places,
 * Local Timeline, Proxy, and Customization screens across the entire process).
 *
 * Security & lifecycle invariants:
 * - OFF by default in Customization Hub.
 * - Security boundary: NOT bypassed by Master Pause (must be explicitly unlocked/disabled).
 * - Automatically passes through if the device has no screen lock enrolled (!isDeviceSecure()).
 * - Fails CLOSED if isDeviceSecure() is true and credential intent creation fails.
 * - Prevents cancel loops (auto-prompts once per lock cycle; cancel lands cleanly on Unlock button).
 * - Re-attaches shield on EVERY resumed/recreated Activity whenever locked == true.
 * - Coordinates FLAG_SECURE cleanly via MapsWindowSecurity bitmask and hides underlying views from
 *   accessibility services while locked.
 */
public final class MapsAppLock {
    public static final int REQUEST_CODE_KEYGUARD = 0x5A4D; // "ZM"
    public static final int REQUEST_CODE_CONFIRM_CHANGE = 0x5A4E; // "ZN"
    public static final int MIN_TIMEOUT_SEC = 0;
    public static final int MAX_TIMEOUT_SEC = 3600;
    public static final String TAG_SHIELD = "zaxor_app_lock_shield";
    private static final long KEYGUARD_INFLIGHT_STALE_MS = 120_000L;

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final java.util.Map<View, Integer> SAVED_A11Y =
            java.util.Collections.synchronizedMap(new WeakHashMap<>());
    private static final java.util.Map<Activity, Object> BACK_INVOKED_CALLBACKS =
            java.util.Collections.synchronizedMap(new WeakHashMap<>());
    private static final java.util.Map<Activity, Boolean> OWNED_RECENTS_GUARD =
            java.util.Collections.synchronizedMap(new WeakHashMap<>());

    private static boolean unlockedThisSession = false;
    private static long backgroundedAtElapsedMs = 0L;
    private static boolean locked = false;
    private static boolean autoPromptedForCycle = false;
    private static boolean keyguardInFlight = false;
    private static long keyguardLaunchedAtMs = 0L;
    private static WeakReference<Activity> keyguardHost = new WeakReference<>(null);
    private static CancellationSignal activeCancellation = null;
    private static final List<WeakReference<Activity>> SHIELDED_ACTIVITIES = new ArrayList<>();

    private static Runnable pendingConfirmSuccess;
    private static Runnable pendingConfirmDenied;

    private MapsAppLock() {}

    public static int clampTimeoutSec(int sec) {
        if (sec < MIN_TIMEOUT_SEC) return MIN_TIMEOUT_SEC;
        if (sec > MAX_TIMEOUT_SEC) return MAX_TIMEOUT_SEC;
        return sec;
    }

    public static boolean isLocked() {
        synchronized (LOCK) {
            return locked;
        }
    }

    /**
     * Fail-closed lock check for background services and early intent hooks (onCreate/onNewIntent)
     * that execute before onResume(). Returns true if currently locked OR if App Lock is enabled on
     * a secure device and the session has not yet been unlocked.
     */
    public static boolean isLockedOrUnauthenticated(Context ctx) {
        if (ctx != null) {
            try {
                ZaxorMapsPrefs.refresh(ctx);
            } catch (Throwable ignored) {}
        }
        boolean enabled = ctx != null && isFeatureEnabled(ctx);
        long now = 0L;
        if (enabled) {
            try {
                now = SystemClock.elapsedRealtime();
            } catch (Throwable ignored) {}
        }
        return isLockedOrUnauthenticatedAt(enabled, now);
    }

    /** Pure-Java testable lock & background-timeout check (fail-closed before onResume). */
    static boolean isLockedOrUnauthenticatedAt(boolean featureEnabled, long nowElapsedMs) {
        synchronized (LOCK) {
            if (locked) return true;
            if (!featureEnabled) return false;
            if (!unlockedThisSession) return true;
            if (backgroundedAtElapsedMs > 0L) {
                return shouldRequireUnlock(
                        unlockedThisSession,
                        backgroundedAtElapsedMs,
                        nowElapsedMs,
                        clampTimeoutSec(ZaxorMapsPrefs.APP_LOCK_TIMEOUT_SEC));
            }
            return false;
        }
    }

    /** Pure-Java deterministic timeout evaluation for unit tests. */
    public static boolean shouldRequireUnlock(
            boolean alreadyUnlocked,
            long backgroundedAtMs,
            long nowMs,
            int timeoutSec
    ) {
        if (!alreadyUnlocked) return true;
        if (backgroundedAtMs <= 0L) return false;
        if (timeoutSec <= 0) return true;
        long elapsed = nowMs - backgroundedAtMs;
        return elapsed < 0L || elapsed >= (long) timeoutSec * 1000L;
    }

    public static boolean isFeatureEnabled(Context ctx) {
        if (!ZaxorMapsPrefs.appLockPatched() || !ZaxorMapsPrefs.APP_LOCK_ENABLED) {
            return false;
        }
        return isDeviceSecure(ctx);
    }

    private static void cancelActiveBiometricLocked() {
        CancellationSignal sig = activeCancellation;
        activeCancellation = null;
        if (sig != null && !sig.isCanceled()) {
            try {
                sig.cancel();
            } catch (Throwable ignored) {}
        }
    }

    /** Split-screen guard: attaches lock shield as soon as an Activity becomes visible while locked. */
    public static void onStart(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            if (isLockedOrUnauthenticated(activity)) {
                showShield(activity);
            }
        } catch (Throwable ignored) {}
    }

    public static void onResume(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (!isFeatureEnabled(activity)) {
                unlockAndClearAll();
                return;
            }

            boolean shouldShowShield;
            boolean shouldAutoPrompt = false;
            synchronized (LOCK) {
                long now = SystemClock.elapsedRealtime();
                // Clear stale or orphaned keyguardInFlight if a different/recreated Activity resumed.
                if (keyguardInFlight) {
                    Activity host = keyguardHost.get();
                    boolean stale = (now - keyguardLaunchedAtMs) > KEYGUARD_INFLIGHT_STALE_MS;
                    if (host == null || host != activity || stale) {
                        cancelActiveBiometricLocked();
                        keyguardInFlight = false;
                        keyguardHost = new WeakReference<>(null);
                    }
                }

                if (!locked && !keyguardInFlight) {
                    boolean need = shouldRequireUnlock(
                            unlockedThisSession,
                            backgroundedAtElapsedMs,
                            now,
                            clampTimeoutSec(ZaxorMapsPrefs.APP_LOCK_TIMEOUT_SEC));
                    backgroundedAtElapsedMs = 0L;
                    if (need) {
                        locked = true;
                        autoPromptedForCycle = false;
                    }
                } else {
                    backgroundedAtElapsedMs = 0L;
                }

                shouldShowShield = locked;
                if (locked && !keyguardInFlight && !autoPromptedForCycle) {
                    autoPromptedForCycle = true;
                    shouldAutoPrompt = true;
                }
            }

            if (shouldShowShield) {
                showShield(activity);
                MapsLiveHud.hideWhileLocked(activity);
                MapsDrivingGuard.hideWhileLocked(activity);
                MapsSpeedLimitAlert.hideWhileLocked(activity);
                MapsThermalShield.hideWhileLocked(activity);
                if (shouldAutoPrompt) {
                    launchKeyguardAuth(activity, REQUEST_CODE_KEYGUARD);
                }
            } else {
                removeShield(activity);
            }
        } catch (Throwable ignored) {}
    }

    /** Called by MapsWindowSecurity only when the entire app transitions to background (startedCount == 0). */
    public static void onProcessBackgrounded(Activity activity) {
        if (activity == null) return;
        try {
            if (!isFeatureEnabled(activity)) return;
            synchronized (LOCK) {
                if (activeCancellation != null) {
                    cancelActiveBiometricLocked();
                    keyguardInFlight = false;
                    keyguardHost = new WeakReference<>(null);
                    autoPromptedForCycle = false;
                }
                if (keyguardInFlight) return;
                backgroundedAtElapsedMs = SystemClock.elapsedRealtime();
            }
        } catch (Throwable ignored) {}
    }

    /** Legacy entrypoint kept for direct Activity hook compatibility (delegates safely). */
    public static void onStop(Activity activity) {
        // Process-level background tracking is handled by MapsWindowSecurity.installLifecycle();
        // this hook remains a lightweight no-op unless lifecycle callbacks were not installed.
    }

    /** Protects Recents snapshots BEFORE onStop whenever App Lock is enabled (even while unlocked). */
    public static void onPause(Activity activity) {
        if (activity == null) return;
        try {
            if (!isFeatureEnabled(activity)) return;
            Window window = activity.getWindow();
            if (window != null) {
                MapsWindowSecurity.setFlagSecureOwner(window, MapsWindowSecurity.OWNER_APP_LOCK, true);
            }
            if (Build.VERSION.SDK_INT >= 33) {
                activity.setRecentsScreenshotEnabled(false);
                OWNED_RECENTS_GUARD.put(activity, Boolean.TRUE);
            }
        } catch (Throwable ignored) {}
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        unregisterPredictiveBackGuard(activity);
        OWNED_RECENTS_GUARD.remove(activity);
        synchronized (LOCK) {
            if (keyguardHost.get() == activity) {
                cancelActiveBiometricLocked();
                keyguardInFlight = false;
                keyguardHost = new WeakReference<>(null);
            }
            for (int i = SHIELDED_ACTIVITIES.size() - 1; i >= 0; i--) {
                Activity a = SHIELDED_ACTIVITIES.get(i).get();
                if (a == null || a == activity) SHIELDED_ACTIVITIES.remove(i);
            }
        }
    }

    public static void onActivityResult(Activity activity, int requestCode, int resultCode) {
        if (requestCode == REQUEST_CODE_KEYGUARD) {
            synchronized (LOCK) {
                keyguardInFlight = false;
                keyguardHost = new WeakReference<>(null);
            }
            if (resultCode == Activity.RESULT_OK) {
                onAuthSuccess();
            } else {
                // Keep shield visible and let user tap Unlock (do NOT auto-loop!).
                ZaxorMapsPrefs.recordHit("app_lock.denied");
                if (activity != null && !activity.isFinishing()) {
                    showShield(activity);
                }
            }
            return;
        }
        if (requestCode == REQUEST_CODE_CONFIRM_CHANGE) {
            Runnable ok;
            Runnable deny;
            synchronized (LOCK) {
                keyguardInFlight = false;
                keyguardHost = new WeakReference<>(null);
                ok = pendingConfirmSuccess;
                deny = pendingConfirmDenied;
                pendingConfirmSuccess = null;
                pendingConfirmDenied = null;
            }
            if (resultCode == Activity.RESULT_OK) {
                if (ok != null) MAIN.post(ok);
            } else {
                if (deny != null) MAIN.post(deny);
            }
        }
    }

    /**
     * Requires live device-credential / biometric confirmation before disabling App Lock,
     * weakening its timeout, or performing a sensitive settings reset while App Lock is active.
     */
    public static void confirmSensitiveChange(Activity activity, Runnable onVerified, Runnable onDenied) {
        if (onVerified == null) return;
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onDenied != null) onDenied.run();
            return;
        }
        if (!isFeatureEnabled(activity)) {
            onVerified.run();
            return;
        }
        synchronized (LOCK) {
            pendingConfirmSuccess = onVerified;
            pendingConfirmDenied = onDenied;
        }
        if (!launchKeyguardAuth(activity, REQUEST_CODE_CONFIRM_CHANGE)) {
            Runnable deny;
            synchronized (LOCK) {
                deny = pendingConfirmDenied;
                pendingConfirmSuccess = null;
                pendingConfirmDenied = null;
            }
            Toast.makeText(activity,
                    MapsI18n.t(activity, "Không thể mở xác thực thiết bị — đã giữ nguyên khóa bảo mật",
                            "Could not open device authentication — lock preserved"),
                    Toast.LENGTH_SHORT).show();
            if (deny != null) deny.run();
        }
    }

    public static void onSettingsChanged(Activity activity) {
        if (activity == null || !isFeatureEnabled(activity)) {
            unlockAndClearAll();
        }
    }

    private static boolean isDeviceSecure(Context ctx) {
        if (ctx == null) return false;
        try {
            KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void onAuthSuccess() {
        synchronized (LOCK) {
            unlockedThisSession = true;
            locked = false;
            autoPromptedForCycle = false;
            keyguardInFlight = false;
            keyguardHost = new WeakReference<>(null);
            backgroundedAtElapsedMs = 0L;
        }
        ZaxorMapsPrefs.recordHit("app_lock.unlocked");
        clearAllShieldsOnMain();
    }

    private static void unlockAndClearAll() {
        synchronized (LOCK) {
            locked = false;
            autoPromptedForCycle = false;
            cancelActiveBiometricLocked();
            keyguardInFlight = false;
            keyguardHost = new WeakReference<>(null);
        }
        clearAllShieldsOnMain();
    }

    private static void clearAllShieldsOnMain() {
        final List<Activity> toClear = new ArrayList<>();
        synchronized (LOCK) {
            for (WeakReference<Activity> ref : SHIELDED_ACTIVITIES) {
                Activity a = ref.get();
                if (a != null) toClear.add(a);
            }
            SHIELDED_ACTIVITIES.clear();
        }
        MAIN.post(() -> {
            for (Activity a : toClear) {
                removeShield(a);
            }
        });
    }

    private static void trackShielded(Activity activity) {
        synchronized (LOCK) {
            for (int i = SHIELDED_ACTIVITIES.size() - 1; i >= 0; i--) {
                Activity a = SHIELDED_ACTIVITIES.get(i).get();
                if (a == null) SHIELDED_ACTIVITIES.remove(i);
                else if (a == activity) return;
            }
            SHIELDED_ACTIVITIES.add(new WeakReference<>(activity));
        }
    }

    private static void showShield(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        MapsWindowSecurity.dismissAllSensitiveDialogs();
        app.zaxor.aurora.AuroraComponents.dismissAllForActivity(activity);
        trackShielded(activity);
        Window window = activity.getWindow();
        if (window == null) return;
        MapsWindowSecurity.setFlagSecureOwner(window, MapsWindowSecurity.OWNER_APP_LOCK, true);

        View rawDecor = window.getDecorView();
        if (!(rawDecor instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) rawDecor;
        View existing = decor.findViewWithTag(TAG_SHIELD);
        if (existing != null) {
            existing.setElevation(dp(activity, 32));
            existing.bringToFront();
            existing.requestFocus();
            registerPredictiveBackGuard(activity);
            return;
        }

        // Hide underlying children from accessibility services while locked.
        for (int i = 0; i < decor.getChildCount(); i++) {
            View child = decor.getChildAt(i);
            if (child != null && !TAG_SHIELD.equals(child.getTag())) {
                synchronized (SAVED_A11Y) {
                    if (!SAVED_A11Y.containsKey(child)) {
                        SAVED_A11Y.put(child, child.getImportantForAccessibility());
                    }
                }
                child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            }
        }

        FrameLayout shield = new FrameLayout(activity) {
            @Override
            public boolean dispatchKeyEvent(KeyEvent event) {
                if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                    if (event.getAction() == KeyEvent.ACTION_UP && !activity.isFinishing() && !activity.isDestroyed()) {
                        activity.moveTaskToBack(true);
                    }
                    return true;
                }
                return super.dispatchKeyEvent(event);
            }
        };
        shield.setTag(TAG_SHIELD);
        shield.setBackgroundColor(0xFF101216);
        shield.setElevation(dp(activity, 32));
        shield.setClickable(true);
        shield.setFocusable(true);
        shield.setFocusableInTouchMode(true);
        shield.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                activity.moveTaskToBack(true);
                return true;
            }
            return keyCode == KeyEvent.KEYCODE_BACK;
        });

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = dp(activity, 28);
        card.setPadding(pad, pad, pad, pad);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0xFF1A1D24);
        cardBg.setCornerRadius(dp(activity, 20));
        card.setBackground(cardBg);

        TextView title = new TextView(activity);
        title.setText(MapsI18n.t(activity, "Zaxor Maps đã khóa", "Zaxor Maps Locked"));
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setGravity(Gravity.CENTER);
        card.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(MapsI18n.t(activity, "Xác thực vân tay, khuôn mặt hoặc mã PIN thiết bị để tiếp tục",
                "Authenticate with biometrics or device PIN to continue"));
        sub.setTextColor(0xFFB8C2CC);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, -2);
        slp.topMargin = dp(activity, 10);
        slp.bottomMargin = dp(activity, 20);
        card.addView(sub, slp);

        Button btn = new Button(activity);
        btn.setText(MapsI18n.t(activity, "Mở khóa", "Unlock"));
        btn.setAllCaps(false);
        btn.setTextColor(Color.WHITE);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(0xFF4285F4);
        btnBg.setCornerRadius(dp(activity, 12));
        btn.setBackground(btnBg);
        btn.setPadding(dp(activity, 28), dp(activity, 12), dp(activity, 28), dp(activity, 12));
        btn.setOnClickListener(v -> {
            synchronized (LOCK) {
                keyguardInFlight = false;
            }
            if (!launchKeyguardAuth(activity, REQUEST_CODE_KEYGUARD)) {
                Toast.makeText(activity,
                        MapsI18n.t(activity, "Không thể mở xác thực thiết bị", "Unable to launch device authentication"),
                        Toast.LENGTH_SHORT).show();
            }
        });
        card.addView(btn);

        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
        clp.leftMargin = dp(activity, 24);
        clp.rightMargin = dp(activity, 24);
        shield.addView(card, clp);

        decor.addView(shield, new FrameLayout.LayoutParams(-1, -1));
        shield.requestFocus();
        registerPredictiveBackGuard(activity);
        ZaxorMapsPrefs.recordHit("app_lock.shielded");
    }

    private static void registerPredictiveBackGuard(final Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        if (BACK_INVOKED_CALLBACKS.containsKey(activity)) return;
        try {
            Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher == null) return;
            final WeakReference<Activity> hostRef = new WeakReference<>(activity);
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbClass.getClassLoader(),
                    new Class<?>[]{cbClass},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("onBackInvoked".equals(name)) {
                            Activity act = hostRef.get();
                            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                                act.moveTaskToBack(true);
                            }
                            return null;
                        }
                        if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                        if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                        if ("toString".equals(name)) return "MapsAppLockBackGuard";
                        return null;
                    });
            dispatcher.getClass().getMethod("registerOnBackInvokedCallback", int.class, cbClass)
                    .invoke(dispatcher, 1000000, cb);
            BACK_INVOKED_CALLBACKS.put(activity, cb);
        } catch (Throwable ignored) {}
    }

    private static void unregisterPredictiveBackGuard(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 33) return;
        Object cb = BACK_INVOKED_CALLBACKS.remove(activity);
        if (cb == null) return;
        try {
            Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher != null) {
                dispatcher.getClass().getMethod("unregisterOnBackInvokedCallback", cbClass).invoke(dispatcher, cb);
            }
        } catch (Throwable ignored) {}
    }

    private static void removeShield(Activity activity) {
        unregisterPredictiveBackGuard(activity);
        if (activity == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 33 && !isFeatureEnabled(activity)
                    && Boolean.TRUE.equals(OWNED_RECENTS_GUARD.remove(activity))
                    && MapsPrivacyShield.clampMode(ZaxorMapsPrefs.PRIVACY_SHIELD_MODE) == MapsPrivacyShield.MODE_OFF) {
                activity.setRecentsScreenshotEnabled(true);
            }
            Window window = activity.getWindow();
            if (window == null) return;
            View rawDecor = window.getDecorView();
            if (rawDecor instanceof ViewGroup) {
                ViewGroup decor = (ViewGroup) rawDecor;
                View existing = decor.findViewWithTag(TAG_SHIELD);
                if (existing != null) decor.removeView(existing);
                for (int i = 0; i < decor.getChildCount(); i++) {
                    View child = decor.getChildAt(i);
                    Integer saved = child != null ? SAVED_A11Y.remove(child) : null;
                    if (saved != null) {
                        child.setImportantForAccessibility(saved);
                    }
                }
            }
            MapsWindowSecurity.setFlagSecureOwner(window, MapsWindowSecurity.OWNER_APP_LOCK, false);
            MapsPrivacyShield.onResume(activity);
            if (MapsWindowSecurity.isMainMapsActivity(activity)) {
                MapsLiveHud.onResume(activity);
                MapsDrivingGuard.onActivityResume(activity);
                MapsSpeedLimitAlert.onActivityResume(activity);
                MapsThermalShield.onActivityResume(activity);
                MapsScreenComfort.apply(activity);
            }
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings("deprecation")
    private static boolean launchKeyguardAuth(Activity activity, int requestCode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        synchronized (LOCK) {
            if (keyguardInFlight) return false;
        }
        try {
            KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
            if (km == null || !km.isDeviceSecure()) {
                // Only pass through when device truly has no screen lock configured.
                if (requestCode == REQUEST_CODE_KEYGUARD) onAuthSuccess();
                return false;
            }
            String title = MapsI18n.t(activity, "Mở khóa Zaxor Maps", "Unlock Zaxor Maps");
            String subtitle = MapsI18n.t(activity, "Xác thực để truy cập bản đồ & địa điểm đã lưu",
                    "Verify identity to access Maps & saved places");

            // API 29+: Prefer BiometricPrompt with inline callback — eliminates secondary-Activity onActivityResult lockout loops.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    BiometricPrompt.Builder pb = new BiometricPrompt.Builder(activity)
                            .setTitle(title)
                            .setSubtitle(subtitle);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        pb.setAllowedAuthenticators(
                                BiometricManager.Authenticators.BIOMETRIC_STRONG
                                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
                    } else {
                        pb.setDeviceCredentialAllowed(true);
                    }
                    final CancellationSignal sig = new CancellationSignal();
                    synchronized (LOCK) {
                        cancelActiveBiometricLocked();
                        activeCancellation = sig;
                        keyguardInFlight = true;
                        keyguardLaunchedAtMs = SystemClock.elapsedRealtime();
                        keyguardHost = new WeakReference<>(activity);
                    }
                    pb.build().authenticate(sig, activity.getMainExecutor(),
                            new BiometricPrompt.AuthenticationCallback() {
                                @Override
                                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                                    synchronized (LOCK) {
                                        if (activeCancellation != sig) return;
                                        activeCancellation = null;
                                    }
                                    onActivityResult(activity, requestCode, Activity.RESULT_OK);
                                }

                                @Override
                                public void onAuthenticationError(int errorCode, CharSequence errString) {
                                    synchronized (LOCK) {
                                        if (activeCancellation != sig) return;
                                        activeCancellation = null;
                                    }
                                    onActivityResult(activity, requestCode, Activity.RESULT_CANCELED);
                                }

                                @Override
                                public void onAuthenticationFailed() {
                                    // System prompt lets user retry.
                                }
                            });
                    return true;
                } catch (Throwable ignored) {
                    synchronized (LOCK) {
                        cancelActiveBiometricLocked();
                        keyguardInFlight = false;
                        keyguardHost = new WeakReference<>(null);
                    }
                }
            }

            Intent intent = km.createConfirmDeviceCredentialIntent(title, subtitle);
            if (intent == null) {
                // Fail CLOSED when device IS secure but credential intent unavailable.
                return false;
            }
            synchronized (LOCK) {
                keyguardInFlight = true;
                keyguardLaunchedAtMs = SystemClock.elapsedRealtime();
                keyguardHost = new WeakReference<>(activity);
            }
            activity.startActivityForResult(intent, requestCode);
            return true;
        } catch (Throwable ignored) {
            synchronized (LOCK) {
                keyguardInFlight = false;
                keyguardHost = new WeakReference<>(null);
            }
            return false;
        }
    }

    private static int dp(Context ctx, int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics());
    }

    static void setStateForTest(boolean unlocked, long bgAtMs, boolean isLocked) {
        synchronized (LOCK) {
            unlockedThisSession = unlocked;
            backgroundedAtElapsedMs = bgAtMs;
            locked = isLocked;
        }
    }

    static void resetForTest() {
        synchronized (LOCK) {
            unlockedThisSession = false;
            backgroundedAtElapsedMs = 0L;
            locked = false;
            autoPromptedForCycle = false;
            cancelActiveBiometricLocked();
            keyguardInFlight = false;
            keyguardLaunchedAtMs = 0L;
            keyguardHost = new WeakReference<>(null);
            SHIELDED_ACTIVITIES.clear();
            pendingConfirmSuccess = null;
            pendingConfirmDenied = null;
        }
    }
}
