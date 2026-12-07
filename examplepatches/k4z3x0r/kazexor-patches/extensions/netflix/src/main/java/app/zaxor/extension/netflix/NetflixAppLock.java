// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixAppLock.java
package app.zaxor.extension.netflix;

import android.app.Activity;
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

/**
 * 100% Non-Root Biometric & Device-PIN App Lock for Netflix X0R (API 28+ / BiometricPrompt on API 29+).
 * Never depends on Activity.onActivityResult forwarding so secondary activities can never enter a lockout loop.
 */
@SuppressWarnings("unused")
public final class NetflixAppLock {

    private static final String TAG_LOCK_VEIL = "zaxor_netflix_app_lock_veil";
    private static final WeakHashMap<Activity, Boolean> LOCK_ADDED_SECURE = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Boolean> VEILED_ACTIVITIES = new WeakHashMap<>();
    private static volatile int startedActivities;
    private static volatile long backgroundedAtUptimeMs = -1L;
    private static volatile boolean unlockedSession = true;
    private static volatile boolean promptInFlight;
    private static volatile CancellationSignal activeCancelSignal;
    private static volatile WeakReference<Activity> promptHost;
    private static volatile Runnable pendingOnUnlocked;
    private static volatile WeakReference<Activity> pendingHost;

    private NetflixAppLock() {
    }

    /** App Lock remains strictly immune to Master Pause so security cannot be bypassed via pause. */
    private static boolean isLockEnabled() {
        return NetflixSettings.isAppLockEnabledIgnorePause();
    }

    public static boolean isLocked() {
        return isLockEnabled() && !unlockedSession;
    }

    private static boolean isSessionExpired() {
        long timeoutMs = NetflixSettings.getAppLockTimeoutSec() * 1000L;
        return backgroundedAtUptimeMs < 0L || (SystemClock.elapsedRealtime() - backgroundedAtUptimeMs) >= timeoutMs;
    }

    private static void cancelActivePrompt() {
        CancellationSignal sig = activeCancelSignal;
        activeCancelSignal = null;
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
     * Ensures the app lock session is unlocked before executing {@code onUnlocked} (used by exported
     * deep-link activities such as {@link NetflixSettingsActivity}).
     */
    public static void ensureUnlocked(final Activity activity, final Runnable onUnlocked) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!isLockEnabled() || !isDeviceSecure(activity)) {
            unlockedSession = true;
            if (onUnlocked != null) {
                onUnlocked.run();
            }
            return;
        }
        if (unlockedSession && (startedActivities > 0 || !isSessionExpired())) {
            if (onUnlocked != null) {
                onUnlocked.run();
            }
            return;
        }
        unlockedSession = false;
        pendingOnUnlocked = onUnlocked;
        pendingHost = new WeakReference<>(activity);
        showVeil(activity);
        Activity curHost = promptHost != null ? promptHost.get() : null;
        if (promptInFlight && curHost != activity) {
            cancelActivePrompt();
        }
        if (!promptInFlight) {
            triggerAuth(activity);
        }
    }

    /**
     * Requires biometric / device credential confirmation before weakening or disabling App Lock.
     * Fails closed whenever the device is secured and authentication is cancelled or throws.
     */
    @SuppressWarnings("deprecation")
    public static void confirmSensitiveChange(
            final Activity activity,
            final Runnable onVerified,
            final Runnable onDenied
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onDenied != null) {
                onDenied.run();
            }
            return;
        }
        if (!isLockEnabled() || !isDeviceSecure(activity) || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (onVerified != null) {
                onVerified.run();
            }
            return;
        }
        try {
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(NetflixI18n.t("Xác nhận thay đổi khóa ứng dụng", "Confirm App Lock Change"))
                    .setSubtitle(NetflixI18n.t("Xác thực sinh trắc học hoặc mã PIN thiết bị",
                            "Authenticate with biometrics or device PIN"));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                                | BiometricManager.Authenticators.BIOMETRIC_WEAK
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                builder.setDeviceCredentialAllowed(true);
            }
            CancellationSignal cancel = new CancellationSignal();
            builder.build().authenticate(cancel, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    if (onVerified != null) {
                        onVerified.run();
                    }
                }

                @Override
                public void onAuthenticationError(int errorCode, CharSequence errString) {
                    if (onDenied != null) {
                        onDenied.run();
                    }
                }

                @Override
                public void onAuthenticationFailed() {
                    // System UI handles retry feedback
                }
            });
        } catch (Throwable t) {
            NetflixLogger.warn("confirmSensitiveChange failed closed: " + t.getMessage());
            if (onDenied != null) {
                onDenied.run();
            }
        }
    }

    public static void onActivityStarted(Activity activity) {
        int prev = startedActivities;
        startedActivities = prev + 1;
        if (prev == 0 && isLockEnabled()) {
            if (isSessionExpired()) {
                if (isDeviceSecure(activity)) {
                    unlockedSession = false;
                }
            }
        }
    }

    public static void onActivityResumed(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!isLockEnabled()) {
            unlockedSession = true;
            removeAllVeils();
            removeVeil(activity);
            return;
        }
        if (unlockedSession) {
            removeVeil(activity);
            return;
        }
        if (!isDeviceSecure(activity)) {
            unlockedSession = true;
            removeAllVeils();
            removeVeil(activity);
            return;
        }
        showVeil(activity);
        Activity curHost = promptHost != null ? promptHost.get() : null;
        if (promptInFlight && curHost != activity) {
            cancelActivePrompt();
        }
        if (!promptInFlight) {
            triggerAuth(activity);
        }
    }

    public static void onActivityStopped(Activity activity) {
        if (startedActivities > 0) {
            startedActivities--;
        }
        Activity curHost = promptHost != null ? promptHost.get() : null;
        if (startedActivities == 0) {
            backgroundedAtUptimeMs = SystemClock.elapsedRealtime();
            cancelActivePrompt();
        } else if (curHost == activity) {
            cancelActivePrompt();
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) {
            return;
        }
        Activity curHost = promptHost != null ? promptHost.get() : null;
        if (curHost == activity) {
            cancelActivePrompt();
        }
        Activity pHost = pendingHost != null ? pendingHost.get() : null;
        if (pHost == activity) {
            pendingHost = null;
            pendingOnUnlocked = null;
        }
        synchronized (VEILED_ACTIVITIES) {
            VEILED_ACTIVITIES.remove(activity);
        }
        synchronized (LOCK_ADDED_SECURE) {
            LOCK_ADDED_SECURE.remove(activity);
        }
    }

    public static boolean isDeviceSecure(Context ctx) {
        if (ctx == null) {
            return false;
        }
        try {
            KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    private static void triggerAuth(final Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            // API 28 fallback: BiometricPrompt without device credential can still run on enrolled biometrics,
            // otherwise auto-unlock so we never trap API 28 users without biometrics.
            unlockedSession = true;
            removeVeil(activity);
            return;
        }
        try {
            promptInFlight = true;
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(NetflixI18n.t("Mở khóa Netflix X0R", "Unlock Netflix X0R"))
                    .setSubtitle(NetflixI18n.t("Xác thực sinh trắc học hoặc mã PIN thiết bị",
                            "Authenticate with biometrics or device PIN"));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                                | BiometricManager.Authenticators.BIOMETRIC_WEAK
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                builder.setDeviceCredentialAllowed(true);
            }
            BiometricPrompt prompt = builder.build();
            final CancellationSignal cancel = new CancellationSignal();
            activeCancelSignal = cancel;
            promptHost = new WeakReference<>(activity);
            prompt.authenticate(cancel, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    if (activeCancelSignal != cancel) {
                        return;
                    }
                    activeCancelSignal = null;
                    promptHost = null;
                    promptInFlight = false;
                    unlockedSession = true;
                    removeAllVeils();
                    removeVeil(activity);
                    final Runnable pending = pendingOnUnlocked;
                    final Activity pHost = pendingHost != null ? pendingHost.get() : null;
                    pendingOnUnlocked = null;
                    pendingHost = null;
                    if (pending != null && (pHost == null || (!pHost.isFinishing() && !pHost.isDestroyed()))) {
                        new Handler(Looper.getMainLooper()).post(pending);
                    }
                }

                @Override
                public void onAuthenticationError(int errorCode, CharSequence errString) {
                    if (activeCancelSignal != cancel) {
                        return;
                    }
                    activeCancelSignal = null;
                    promptHost = null;
                    promptInFlight = false;
                    // Keep lock veil up with manual "Unlock" retry button
                }

                @Override
                public void onAuthenticationFailed() {
                    // System UI handles retry feedback
                }
            });
        } catch (Throwable t) {
            activeCancelSignal = null;
            promptHost = null;
            promptInFlight = false;
            NetflixLogger.warn("BiometricPrompt unavailable: " + t.getMessage());
            if (!isDeviceSecure(activity)) {
                unlockedSession = true;
                removeAllVeils();
                removeVeil(activity);
            }
        }
    }

    private static void showVeil(final Activity activity) {
        try {
            NetflixSettingsDialog.dismissActive();
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (!(decor instanceof ViewGroup)) {
                return;
            }
            synchronized (VEILED_ACTIVITIES) {
                VEILED_ACTIVITIES.put(activity, Boolean.TRUE);
            }
            ViewGroup root = (ViewGroup) decor;
            if (root.findViewWithTag(TAG_LOCK_VEIL) != null) {
                return;
            }
            float d = activity.getResources().getDisplayMetrics().density;
            LinearLayout veil = new LinearLayout(activity);
            veil.setTag(TAG_LOCK_VEIL);
            veil.setOrientation(LinearLayout.VERTICAL);
            veil.setGravity(Gravity.CENTER);
            veil.setBackgroundColor(0xFF0A0A0A);
            veil.setClickable(true);
            veil.setFocusable(true);
            veil.setFocusableInTouchMode(true);
            veil.setElevation(1000f);
            veil.setOnKeyListener(new View.OnKeyListener() {
                @Override
                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    if (keyCode == KeyEvent.KEYCODE_BACK) {
                        if (event != null && event.getAction() == KeyEvent.ACTION_UP) {
                            try {
                                activity.moveTaskToBack(true);
                            } catch (Throwable ignored) {
                            }
                        }
                        return true;
                    }
                    return false;
                }
            });
            Window win = activity.getWindow();
            if (win != null && (win.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                win.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                synchronized (LOCK_ADDED_SECURE) {
                    LOCK_ADDED_SECURE.put(activity, Boolean.TRUE);
                }
            }

            TextView title = new TextView(activity);
            title.setText("Netflix X0R");
            title.setTextColor(0xFFE50914);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            veil.addView(title);

            TextView sub = new TextView(activity);
            sub.setText(NetflixI18n.t("Ứng dụng đang được khóa", "App is locked"));
            sub.setTextColor(0xFFB3B3B3);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            sub.setPadding(0, Math.round(8 * d), 0, Math.round(20 * d));
            veil.addView(sub);

            Button btn = new Button(activity);
            btn.setText(NetflixI18n.t("Mở khóa", "Unlock"));
            btn.setAllCaps(false);
            btn.setTextColor(Color.WHITE);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFFE50914);
            bg.setCornerRadius(12 * d);
            btn.setBackground(bg);
            btn.setPadding(Math.round(28 * d), Math.round(10 * d), Math.round(28 * d), Math.round(10 * d));
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!promptInFlight) {
                        triggerAuth(activity);
                    }
                }
            });
            veil.addView(btn);

            root.addView(veil, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            veil.requestFocus();
        } catch (Throwable ignored) {
        }
    }

    private static void removeAllVeils() {
        List<Activity> copy;
        synchronized (VEILED_ACTIVITIES) {
            copy = new ArrayList<>(VEILED_ACTIVITIES.keySet());
            VEILED_ACTIVITIES.clear();
        }
        for (Activity a : copy) {
            if (a != null) {
                removeVeil(a);
            }
        }
    }

    private static void removeVeil(final Activity activity) {
        if (activity == null) {
            return;
        }
        synchronized (VEILED_ACTIVITIES) {
            VEILED_ACTIVITIES.remove(activity);
        }
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
                    if (decor instanceof ViewGroup) {
                        View existing = decor.findViewWithTag(TAG_LOCK_VEIL);
                        if (existing != null) {
                            ((ViewGroup) decor).removeView(existing);
                        }
                    }
                    boolean addedSecure;
                    synchronized (LOCK_ADDED_SECURE) {
                        addedSecure = Boolean.TRUE.equals(LOCK_ADDED_SECURE.remove(activity));
                    }
                    if (addedSecure && activity.getWindow() != null) {
                        activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    static void resetForTest() {
        cancelActivePrompt();
        startedActivities = 0;
        backgroundedAtUptimeMs = -1L;
        unlockedSession = true;
        promptInFlight = false;
        pendingOnUnlocked = null;
        pendingHost = null;
        synchronized (VEILED_ACTIVITIES) {
            VEILED_ACTIVITIES.clear();
        }
        synchronized (LOCK_ADDED_SECURE) {
            LOCK_ADDED_SECURE.clear();
        }
    }
}
