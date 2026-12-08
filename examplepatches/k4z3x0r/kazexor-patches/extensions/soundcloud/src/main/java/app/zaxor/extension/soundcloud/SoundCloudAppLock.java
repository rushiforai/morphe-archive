// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudAppLock.java
// Java / Android API 26+ / Non-Root BiometricPrompt & Device PIN App Lock for SoundCloud

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.app.Dialog;
import android.app.KeyguardManager;
import android.content.Context;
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
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class SoundCloudAppLock {

    private static final String SHIELD_TAG = "zaxor_sc_app_lock_shield";
    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final List<WeakReference<Activity>> SHIELDED = new ArrayList<>();
    private static final List<WeakReference<Dialog>> TRACKED_DIALOGS = new ArrayList<>();
    private static final WeakHashMap<Window, Boolean> OUR_SECURE_WINDOWS = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> SAVED_A11Y = new WeakHashMap<>();
    private static final java.util.Map<Activity, Object> BACK_INVOKED_CALLBACKS =
            java.util.Collections.synchronizedMap(new WeakHashMap<>());
    private static final java.util.Map<Activity, Boolean> OWNED_RECENTS_GUARD =
            java.util.Collections.synchronizedMap(new WeakHashMap<>());

    private static boolean unlockedThisSession;
    private static boolean locked;
    private static boolean promptInFlight;
    private static boolean autoPromptedCycle;
    private static long backgroundedAtMs;
    private static CancellationSignal activeCancellation;
    private static WeakReference<Activity> promptHost;
    private static Runnable pendingOnUnlocked;
    private static WeakReference<Activity> pendingHost;

    private SoundCloudAppLock() {
    }

    /** Pure-JVM timeout check (unit-tested). */
    public static boolean shouldRequireUnlock(boolean alreadyUnlocked, long backgroundedMs, long nowMs, int timeoutSec) {
        if (!alreadyUnlocked) return true;
        if (backgroundedMs <= 0L) return false;
        if (timeoutSec <= 0) return true;
        long elapsed = nowMs - backgroundedMs;
        return elapsed < 0L || elapsed >= timeoutSec * 1000L;
    }

    public static boolean isEnabled(Context ctx) {
        if (!SoundCloudSettings.isAppLockActiveIgnorePause()) return false;
        if (ctx == null) return false;
        try {
            KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isLocked() {
        synchronized (LOCK) {
            return locked;
        }
    }

    /** Applies FLAG_SECURE when App Lock is active and tracks dialogs for immediate dismissal on lock. */
    public static void secureAndTrackDialog(Dialog dialog) {
        if (dialog == null) return;
        try {
            Window w = dialog.getWindow();
            if (w != null && (isLocked() || isEnabled(dialog.getContext()))) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {
        }
        synchronized (LOCK) {
            for (int i = TRACKED_DIALOGS.size() - 1; i >= 0; i--) {
                Dialog d = TRACKED_DIALOGS.get(i).get();
                if (d == null || d == dialog) {
                    TRACKED_DIALOGS.remove(i);
                }
            }
            TRACKED_DIALOGS.add(new WeakReference<>(dialog));
        }
    }

    private static void dismissAllTrackedDialogs() {
        List<Dialog> toDismiss = new ArrayList<>();
        synchronized (LOCK) {
            for (int i = TRACKED_DIALOGS.size() - 1; i >= 0; i--) {
                Dialog d = TRACKED_DIALOGS.get(i).get();
                if (d != null) toDismiss.add(d);
            }
            TRACKED_DIALOGS.clear();
        }
        for (Dialog d : toDismiss) {
            try {
                if (d.isShowing()) d.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void cancelActivePromptLocked() {
        CancellationSignal sig = activeCancellation;
        activeCancellation = null;
        promptHost = null;
        promptInFlight = false;
        if (sig != null) {
            try {
                sig.cancel();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Ensures the App Lock session is unlocked before executing {@code onUnlocked} (used by exported
     * deep-link activities such as {@link SoundCloudSettingsActivity}).
     */
    public static void ensureUnlocked(Activity activity, Runnable onUnlocked) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isEnabled(activity)) {
            if (onUnlocked != null) onUnlocked.run();
            return;
        }
        boolean needLock;
        boolean triggerPrompt = false;
        synchronized (LOCK) {
            long now = SystemClock.elapsedRealtime();
            if (!locked && !promptInFlight) {
                boolean need = shouldRequireUnlock(
                        unlockedThisSession, backgroundedAtMs, now, SoundCloudSettings.getAppLockTimeoutSeconds());
                backgroundedAtMs = 0L;
                if (need) {
                    locked = true;
                    autoPromptedCycle = false;
                }
            }
            needLock = locked;
            if (needLock) {
                pendingOnUnlocked = onUnlocked;
                pendingHost = new WeakReference<>(activity);
                Activity curHost = promptHost != null ? promptHost.get() : null;
                if (promptInFlight && curHost != activity) {
                    cancelActivePromptLocked();
                }
                if (!promptInFlight) {
                    autoPromptedCycle = true;
                    triggerPrompt = true;
                }
            }
        }
        if (needLock) {
            attachShield(activity);
            if (triggerPrompt) launchBiometric(activity);
        } else if (onUnlocked != null) {
            onUnlocked.run();
        }
    }

    /**
     * Requires BiometricPrompt / device credential confirmation before weakening or disabling App Lock.
     * Fails closed whenever the device is secured and authentication is cancelled or throws.
     */
    public static void confirmSensitiveChange(Activity activity, Runnable onVerified, Runnable onDenied) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onDenied != null) onDenied.run();
            return;
        }
        if (!isEnabled(activity) || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (onVerified != null) onVerified.run();
            return;
        }
        try {
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(SoundCloudI18n.t("Confirm App Lock Change", "Xác nhận thay đổi khóa ứng dụng"))
                    .setSubtitle(SoundCloudI18n.t("Verify identity to modify security settings", "Xác thực sinh trắc học hoặc mã PIN để đổi cài đặt bảo mật"));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                //noinspection deprecation
                builder.setDeviceCredentialAllowed(true);
            }
            CancellationSignal sig = new CancellationSignal();
            builder.build().authenticate(sig, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    if (onVerified != null) onVerified.run();
                }

                @Override
                public void onAuthenticationError(int errorCode, CharSequence errString) {
                    if (onDenied != null) onDenied.run();
                }

                @Override
                public void onAuthenticationFailed() {
                    // System UI handles retry feedback.
                }
            });
        } catch (Throwable t) {
            SoundCloudLogger.warn("SoundCloudAppLock.confirmSensitiveChange failed closed", t);
            if (onDenied != null) onDenied.run();
        }
    }

    /** Split-screen guard: attaches veil as soon as Activity becomes visible while locked. */
    public static void onActivityStarted(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isEnabled(activity)) return;
        boolean needShield;
        synchronized (LOCK) {
            long now = SystemClock.elapsedRealtime();
            if (!locked && !promptInFlight) {
                if (shouldRequireUnlock(unlockedThisSession, backgroundedAtMs, now, SoundCloudSettings.getAppLockTimeoutSeconds())) {
                    locked = true;
                    autoPromptedCycle = false;
                }
            }
            needShield = locked;
        }
        if (needShield) {
            attachShield(activity);
        }
    }

    /** Protects Recents snapshots before onActivityStopped when App Lock is enabled. */
    public static void onActivityPaused(Activity activity) {
        if (activity == null || !isEnabled(activity)) return;
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                activity.setRecentsScreenshotEnabled(false);
                OWNED_RECENTS_GUARD.put(activity, Boolean.TRUE);
            } catch (Throwable ignored) {}
        } else {
            try {
                Window w = activity.getWindow();
                if (w != null) {
                    if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                        synchronized (OUR_SECURE_WINDOWS) {
                            OUR_SECURE_WINDOWS.put(w, Boolean.TRUE);
                        }
                    }
                    w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            } catch (Throwable ignored) {}
        }
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isEnabled(activity)) {
            unlockAndClearAll();
            return;
        }
        boolean showShield;
        boolean triggerPrompt = false;
        synchronized (LOCK) {
            long now = SystemClock.elapsedRealtime();
            if (!locked && !promptInFlight) {
                boolean need = shouldRequireUnlock(
                        unlockedThisSession, backgroundedAtMs, now, SoundCloudSettings.getAppLockTimeoutSeconds());
                backgroundedAtMs = 0L;
                if (need) {
                    locked = true;
                    autoPromptedCycle = false;
                }
            } else {
                backgroundedAtMs = 0L;
            }
            showShield = locked;
            if (locked) {
                Activity curHost = promptHost != null ? promptHost.get() : null;
                if (promptInFlight && curHost != activity) {
                    cancelActivePromptLocked();
                    autoPromptedCycle = false;
                }
                if (!promptInFlight && !autoPromptedCycle) {
                    autoPromptedCycle = true;
                    triggerPrompt = true;
                }
            }
        }
        if (showShield) {
            attachShield(activity);
            if (triggerPrompt) launchBiometric(activity);
        } else {
            detachShield(activity);
        }
    }

    public static void onAppBackgrounded() {
        synchronized (LOCK) {
            backgroundedAtMs = SystemClock.elapsedRealtime();
            cancelActivePromptLocked();
            autoPromptedCycle = false;
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        unregisterPredictiveBackGuard(activity);
        OWNED_RECENTS_GUARD.remove(activity);
        synchronized (LOCK) {
            Activity curHost = promptHost != null ? promptHost.get() : null;
            if (curHost == activity) {
                cancelActivePromptLocked();
            }
            Activity pHost = pendingHost != null ? pendingHost.get() : null;
            if (pHost == activity) {
                pendingHost = null;
                pendingOnUnlocked = null;
            }
        }
        Window w = activity.getWindow();
        if (w != null) {
            synchronized (OUR_SECURE_WINDOWS) {
                OUR_SECURE_WINDOWS.remove(w);
            }
        }
    }

    public static void onSettingChanged() {
        if (!SoundCloudSettings.isAppLockActiveIgnorePause()) {
            unlockAndClearAll();
        }
    }

    private static void onAuthenticated() {
        final Runnable pending;
        final Activity pHost;
        synchronized (LOCK) {
            unlockedThisSession = true;
            locked = false;
            promptInFlight = false;
            autoPromptedCycle = false;
            backgroundedAtMs = 0L;
            activeCancellation = null;
            promptHost = null;
            pending = pendingOnUnlocked;
            pHost = pendingHost != null ? pendingHost.get() : null;
            pendingOnUnlocked = null;
            pendingHost = null;
        }
        clearAllShields();
        if (pending != null && (pHost == null || (!pHost.isFinishing() && !pHost.isDestroyed()))) {
            MAIN.post(pending);
        }
    }

    private static void unlockAndClearAll() {
        synchronized (LOCK) {
            locked = false;
            autoPromptedCycle = false;
            cancelActivePromptLocked();
            pendingOnUnlocked = null;
            pendingHost = null;
        }
        clearAllShields();
    }

    private static void clearAllShields() {
        final List<Activity> copy = new ArrayList<>();
        synchronized (LOCK) {
            for (WeakReference<Activity> ref : SHIELDED) {
                Activity a = ref.get();
                if (a != null) copy.add(a);
            }
            SHIELDED.clear();
        }
        MAIN.post(() -> {
            for (Activity a : copy) detachShield(a);
        });
    }

    private static void launchBiometric(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            // SoundCloud targets minSdk 29+; safe pass-through on legacy API < 29 builds.
            onAuthenticated();
            return;
        }
        final CancellationSignal sig = new CancellationSignal();
        synchronized (LOCK) {
            if (promptInFlight) return;
            promptInFlight = true;
            activeCancellation = sig;
            promptHost = new WeakReference<>(activity);
        }
        try {
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(SoundCloudI18n.t("Unlock SoundCloud X0R", "Mở khóa SoundCloud X0R"))
                    .setSubtitle(SoundCloudI18n.t("Verify identity to continue listening", "Xác thực sinh trắc học hoặc mã PIN để tiếp tục"));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                //noinspection deprecation
                builder.setDeviceCredentialAllowed(true);
            }
            BiometricPrompt prompt = builder.build();
            prompt.authenticate(sig, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    synchronized (LOCK) {
                        if (activeCancellation != sig) return;
                    }
                    onAuthenticated();
                }

                @Override
                public void onAuthenticationError(int errorCode, CharSequence errString) {
                    synchronized (LOCK) {
                        if (activeCancellation != sig) return;
                        activeCancellation = null;
                        promptHost = null;
                        promptInFlight = false;
                    }
                }

                @Override
                public void onAuthenticationFailed() {
                    // User can retry inside system prompt.
                }
            });
        } catch (Throwable t) {
            synchronized (LOCK) {
                if (activeCancellation == sig) {
                    activeCancellation = null;
                    promptHost = null;
                    promptInFlight = false;
                }
            }
            SoundCloudLogger.warn("SoundCloudAppLock.launchBiometric failed", t);
        }
    }

    private static void attachShield(Activity activity) {
        SoundCloudSettingsDialog.dismissActive();
        app.zaxor.aurora.AuroraComponents.dismissAllForActivity(activity);
        dismissAllTrackedDialogs();
        Window w = activity.getWindow();
        if (w == null) return;
        if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
            synchronized (OUR_SECURE_WINDOWS) {
                OUR_SECURE_WINDOWS.put(w, Boolean.TRUE);
            }
        }
        w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        View decorRaw = w.getDecorView();
        if (!(decorRaw instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) decorRaw;
        for (int i = 0; i < decor.getChildCount(); i++) {
            View child = decor.getChildAt(i);
            if (child == null || SHIELD_TAG.equals(child.getTag())) continue;
            synchronized (SAVED_A11Y) {
                if (!SAVED_A11Y.containsKey(child)) {
                    SAVED_A11Y.put(child, child.getImportantForAccessibility());
                }
            }
            child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
        synchronized (LOCK) {
            boolean found = false;
            for (WeakReference<Activity> ref : SHIELDED) {
                if (ref.get() == activity) { found = true; break; }
            }
            if (!found) SHIELDED.add(new WeakReference<>(activity));
        }
        View existing = decor.findViewWithTag(SHIELD_TAG);
        if (existing != null) {
            existing.bringToFront();
            registerPredictiveBackGuard(activity);
            return;
        }

        float d = activity.getResources().getDisplayMetrics().density;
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
        shield.setTag(SHIELD_TAG);
        shield.setBackgroundColor(0xFF0A0A0D);
        shield.setClickable(true);
        shield.setFocusable(true);
        shield.setFocusableInTouchMode(true);
        shield.setElevation(32 * d);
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
        int pad = Math.round(28 * d);
        card.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF18181E);
        bg.setCornerRadius(20 * d);
        bg.setStroke(Math.max(1, Math.round(d)), 0x44FF5500);
        card.setBackground(bg);

        TextView title = new TextView(activity);
        title.setText(SoundCloudI18n.t("SoundCloud X0R Locked", "SoundCloud X0R đã khóa"));
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(SoundCloudI18n.t("Authenticate with fingerprint, face, or device PIN", "Xác thực vân tay, khuôn mặt hoặc mã PIN thiết bị"));
        sub.setTextColor(0xFFA1A1AA);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Math.round(10 * d);
        slp.bottomMargin = Math.round(20 * d);
        card.addView(sub, slp);

        Button btn = new Button(activity);
        btn.setText(SoundCloudI18n.t("Unlock", "Mở khóa"));
        btn.setAllCaps(false);
        btn.setTextColor(Color.WHITE);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(0xFFFF5500);
        btnBg.setCornerRadius(14 * d);
        btn.setBackground(btnBg);
        btn.setPadding(Math.round(28 * d), Math.round(10 * d), Math.round(28 * d), Math.round(10 * d));
        btn.setOnClickListener(v -> launchBiometric(activity));
        card.addView(btn);

        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        clp.leftMargin = Math.round(24 * d);
        clp.rightMargin = Math.round(24 * d);
        shield.addView(card, clp);

        decor.addView(shield, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        shield.requestFocus();
        registerPredictiveBackGuard(activity);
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
                            Activity a = hostRef.get();
                            if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                                a.moveTaskToBack(true);
                            }
                            return null;
                        }
                        if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                        if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                        if ("toString".equals(name)) return "SoundCloudAppLockBackGuard";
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

    private static void detachShield(Activity activity) {
        unregisterPredictiveBackGuard(activity);
        if (activity == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 33 && !isEnabled(activity)
                    && Boolean.TRUE.equals(OWNED_RECENTS_GUARD.remove(activity))) {
                activity.setRecentsScreenshotEnabled(true);
            }
            Window w = activity.getWindow();
            if (w == null) return;
            boolean wasOurs;
            synchronized (OUR_SECURE_WINDOWS) {
                wasOurs = Boolean.TRUE.equals(OUR_SECURE_WINDOWS.remove(w));
            }
            if (wasOurs) {
                w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
            View decorRaw = w.getDecorView();
            if (decorRaw instanceof ViewGroup) {
                ViewGroup decor = (ViewGroup) decorRaw;
                View existing = decor.findViewWithTag(SHIELD_TAG);
                if (existing != null) decor.removeView(existing);
                for (int i = 0; i < decor.getChildCount(); i++) {
                    View child = decor.getChildAt(i);
                    if (child == null) continue;
                    Integer orig;
                    synchronized (SAVED_A11Y) {
                        orig = SAVED_A11Y.remove(child);
                    }
                    if (orig != null) {
                        child.setImportantForAccessibility(orig);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void resetForTesting() {
        synchronized (LOCK) {
            unlockedThisSession = false;
            locked = false;
            autoPromptedCycle = false;
            backgroundedAtMs = 0L;
            cancelActivePromptLocked();
            pendingOnUnlocked = null;
            pendingHost = null;
            SHIELDED.clear();
            TRACKED_DIALOGS.clear();
        }
        synchronized (OUR_SECURE_WINDOWS) {
            OUR_SECURE_WINDOWS.clear();
        }
    }
}
