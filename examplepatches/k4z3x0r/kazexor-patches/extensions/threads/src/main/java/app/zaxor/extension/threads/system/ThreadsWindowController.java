/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.os.Build;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.extension.threads.feed.ConfirmPostActions;
import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.Logger;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * Central non-root Activity &amp; Window lifecycle controller for Threads X0R display, orientation,
 * keep-awake, privacy shield, HDR headroom, high refresh rate, and OLED night dimmer features.
 *
 * <p>Ownership discipline: tracks every window flag and display attribute modified by Threads X0R
 * per {@link Window} / {@link Activity} so disabling a toggle restores only what Threads X0R set
 * and never clobbers Threads' own native {@code FLAG_SECURE}, {@code FLAG_KEEP_SCREEN_ON},
 * refresh rate, HDR headroom, or orientation.
 */
public final class ThreadsWindowController {
    private static final String MAIN_ACTIVITY = "com.instagram.barcelona.mainactivity.BarcelonaActivity";
    private static final String DIMMER_TAG = "zaxor_threads_night_dimmer";
    /** Activities whose manifest portrait lock is relaxed by allowLandscapeManifestPatch. */
    private static final Set<String> RELAXED_PORTRAIT_ACTIVITIES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            MAIN_ACTIVITY,
            "com.instagram.barcelona.url.BarcelonaUrlHandlerActivity",
            "com.instagram.barcelona.handleractivity.BarcelonaShareHandlerActivity",
            "com.instagram.modal.ModalActivity",
            "com.instagram.simplewebview.SimpleWebViewActivity",
            "com.instagram.settings.activity.NotificationSettingsHandlerActivity",
            "com.instagram.nux.activity.SignedOutFragmentActivity",
            "com.instagram.nux.activity.SessionlessNuxActivity",
            "com.instagram.nux.activity.BloksSignedOutFragmentActivity",
            "com.instagram.challenge.activity.ChallengeActivity",
            "com.instagram.nux.cal.activity.CalActivity",
            "com.instagram.hatch.IgHatchActivity",
            "com.instagram.barcelona.hatch.BcnMuseActivity",
            "com.instagram.barcelona.hatch.BcnMuseEntryActivity",
            "com.instagram.barcelona.hatch.BcnMuseSetupActivity",
            "com.instagram.barcelona.hatch.BcnMusePlacementActivity"
    )));

    private static final Map<Window, Boolean> OWNED_SECURE_SHIELD =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Window, Boolean> OWNED_KEEP_AWAKE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Window, Boolean> OWNED_REFRESH_RATE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Window, Boolean> OWNED_HDR_CLAMP =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Window, Boolean> OWNED_GRAYSCALE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, Boolean> OWNED_RECENTS_DISABLED =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, Integer> ORIGINAL_ORIENTATION =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile WeakReference<Activity> resumedActivity;

    private ThreadsWindowController() {
    }

    /** Returns the currently resumed Threads Activity, or null when backgrounded. */
    public static Activity getResumedActivity() {
        WeakReference<Activity> ref = resumedActivity;
        return ref == null ? null : ref.get();
    }

    public static void onApplicationStart() {
        try {
            if (SettingsStatus.perAppProxy()) ThreadsProxy.applyFromSettings();
        } catch (Throwable t) {
            Logger.printException(() -> "ThreadsWindowController: proxy start failed", t);
        }
    }

    public static void onActivityCreated(Activity activity) {
        if (activity == null) return;
        applyAll(activity);
    }

    public static void onActivityStarted(Activity activity) {
        if (activity == null) return;
        if (SettingsStatus.appLock()) ThreadsAppLock.onActivityStarted(activity);
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null) return;
        resumedActivity = new WeakReference<>(activity);
        applyAll(activity);
        if (SettingsStatus.appLock()) ThreadsAppLock.onActivityResumed(activity);
        if (SettingsStatus.consciousUsageGate()) ConsciousUsageGate.onActivityResumed(activity);
        ThreadsWaveVController.onActivityResumed(activity);
    }

    public static void onActivityPaused(Activity activity) {
        if (activity == null) return;
        WeakReference<Activity> ref = resumedActivity;
        if (ref != null && ref.get() == activity) {
            resumedActivity = null;
        }
        if (SettingsStatus.consciousUsageGate()) ConsciousUsageGate.onActivityPaused(activity);
        ThreadsWaveVController.onActivityPaused();
    }

    public static void onActivityStopped(Activity activity) {
        if (activity == null) return;
        if (SettingsStatus.appLock()) ThreadsAppLock.onActivityStopped(activity);
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        WeakReference<Activity> ref = resumedActivity;
        if (ref != null && ref.get() == activity) {
            resumedActivity = null;
        }
        Window w = activity.getWindow();
        if (w != null) {
            OWNED_SECURE_SHIELD.remove(w);
            OWNED_KEEP_AWAKE.remove(w);
            OWNED_REFRESH_RATE.remove(w);
            OWNED_HDR_CLAMP.remove(w);
            OWNED_GRAYSCALE.remove(w);
        }
        OWNED_RECENTS_DISABLED.remove(activity);
        ORIGINAL_ORIENTATION.remove(activity);
        DoubleBackExit.unregisterBackInvokedCallback(activity);
        ConfirmPostActions.onActivityDestroyed(activity);
        if (SettingsStatus.consciousUsageGate()) ConsciousUsageGate.onActivityDestroyed(activity);
        if (SettingsStatus.appLock()) ThreadsAppLock.onActivityDestroyed(activity);
        ThreadsWaveVController.onActivityDestroyed();
    }

    /** Re-applies all active window features immediately (called when a user toggles a switch). */
    public static void applyAll(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!Utils.settingsReady()) return;
        applyPrivacyAndScreenshots(activity);
        applyKeepScreenAwake(activity);
        applyRefreshRate(activity);
        applyHdrDisable(activity);
        applyNightDimmer(activity.getWindow(), activity);
        applyGrayscaleMode(activity.getWindow());
        applyLandscapeOrientation(activity);
        ThreadsWaveVController.applyHighContrastTimestamps(activity);
        DoubleBackExit.syncBackInvokedCallback(activity);
    }

    /**
     * Applies FLAG_SECURE (when Privacy Shield or App Lock is active), FLAG_KEEP_SCREEN_ON
     * (when Keep Screen Awake is active), AND OLED Night Dimmer live preview to extension Dialog
     * windows such as {@code SettingsDialog}.
     */
    public static void applyToDialogWindow(Window window, Context context) {
        if (window == null || !Utils.settingsReady()) return;
        applyPrivacyFlagToWindow(window);
        applyKeepAwakeFlagToWindow(window);
        if (context != null) {
            applyNightDimmer(window, context);
        }
        applyGrayscaleMode(window);
    }

    /** Applies or clears Zaxor-owned FLAG_KEEP_SCREEN_ON on any Activity or Dialog window. */
    public static void applyKeepAwakeFlagToWindow(Window window) {
        if (window == null || !SettingsStatus.keepScreenAwake() || !Utils.settingsReady()) return;
        try {
            if (Settings.KEEP_SCREEN_AWAKE.get()) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                OWNED_KEEP_AWAKE.put(window, Boolean.TRUE);
            } else if (Boolean.TRUE.equals(OWNED_KEEP_AWAKE.remove(window))) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Applies or clears Zaxor-owned FLAG_SECURE on any Dialog window (SettingsDialog, AlertDialogs). */
    public static void applyPrivacyFlagToWindow(Window window) {
        if (window == null || !Utils.settingsReady()) return;
        try {
            boolean shield = WindowSecurityHook.isPrivacyShieldActive();
            if (shield) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                OWNED_SECURE_SHIELD.put(window, Boolean.TRUE);
            } else if (Boolean.TRUE.equals(OWNED_SECURE_SHIELD.remove(window))) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyPrivacyAndScreenshots(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            // Security controls read savedValue() so Master Pause / Safe Mode can never strip FLAG_SECURE.
            boolean privacyShield = SettingsStatus.recentsPrivacyShield()
                    && Settings.RECENTS_PRIVACY_SHIELD.savedValue();
            boolean appLockActive = SettingsStatus.appLock() && Settings.APP_LOCK.savedValue();
            boolean shield = privacyShield || appLockActive;
            if (SettingsStatus.recentsPrivacyShield()) HookStatus.invoked(FamilyNames.RECENTS_PRIVACY_SHIELD);
            if (shield) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                OWNED_SECURE_SHIELD.put(window, Boolean.TRUE);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    activity.setRecentsScreenshotEnabled(false);
                    OWNED_RECENTS_DISABLED.put(activity, Boolean.TRUE);
                }
                if (privacyShield) {
                    HookStatus.counted(FamilyNames.RECENTS_PRIVACY_SHIELD, "windows shielded");
                }
            } else {
                boolean weSetFlag = Boolean.TRUE.equals(OWNED_SECURE_SHIELD.remove(window));
                if (weSetFlag || WindowSecurityHook.shouldStripSecureFlag()) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        && Boolean.TRUE.equals(OWNED_RECENTS_DISABLED.remove(activity))) {
                    activity.setRecentsScreenshotEnabled(true);
                }
            }
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.RECENTS_PRIVACY_SHIELD, "window shield", t);
        }
    }

    private static void applyKeepScreenAwake(Activity activity) {
        if (!SettingsStatus.keepScreenAwake()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            HookStatus.invoked(FamilyNames.KEEP_SCREEN_AWAKE);
            if (Settings.KEEP_SCREEN_AWAKE.get()) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                OWNED_KEEP_AWAKE.put(window, Boolean.TRUE);
                HookStatus.counted(FamilyNames.KEEP_SCREEN_AWAKE, "windows kept awake");
            } else if (Boolean.TRUE.equals(OWNED_KEEP_AWAKE.remove(window))) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.KEEP_SCREEN_AWAKE, "keep awake", t);
        }
    }

    private static void applyRefreshRate(Activity activity) {
        if (!SettingsStatus.highRefreshRate()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            HookStatus.invoked(FamilyNames.HIGH_REFRESH_RATE);
            WindowManager.LayoutParams lp = window.getAttributes();
            if (!Settings.HIGH_REFRESH_RATE.get()) {
                if (Boolean.TRUE.equals(OWNED_REFRESH_RATE.remove(window))
                        && (lp.preferredDisplayModeId != 0 || lp.preferredRefreshRate != 0f)) {
                    lp.preferredDisplayModeId = 0;
                    lp.preferredRefreshRate = 0f;
                    window.setAttributes(lp);
                }
                return;
            }
            Display display = getDisplaySafe(activity);
            if (display == null) return;
            Display.Mode current = display.getMode();
            Display.Mode[] modes = display.getSupportedModes();
            if (current == null || modes == null || modes.length == 0) return;

            String target = ThreadsX0rSettings.REFRESH_RATE_TARGET.get();
            Display.Mode chosen = pickDisplayMode(current, modes, target);
            if (chosen != null) {
                boolean changed = lp.preferredDisplayModeId != chosen.getModeId()
                        || Math.abs(lp.preferredRefreshRate - chosen.getRefreshRate()) > 0.5f;
                if (changed) {
                    lp.preferredDisplayModeId = chosen.getModeId();
                    lp.preferredRefreshRate = chosen.getRefreshRate();
                    window.setAttributes(lp);
                    OWNED_REFRESH_RATE.put(window, Boolean.TRUE);
                    HookStatus.counted(FamilyNames.HIGH_REFRESH_RATE, "display mode applied");
                }
            }
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIGH_REFRESH_RATE, "refresh rate", t);
        }
    }

    static Display.Mode pickDisplayMode(Display.Mode current, Display.Mode[] modes, String target) {
        int curW = current.getPhysicalWidth();
        int curH = current.getPhysicalHeight();
        boolean wantMax = target == null || target.isEmpty() || "max".equalsIgnoreCase(target);
        float targetHz = 120f;
        if (!wantMax) {
            try {
                targetHz = Float.parseFloat(target.trim());
            } catch (NumberFormatException ignored) {
                wantMax = true;
            }
        }
        Display.Mode best = current;
        float bestScore = wantMax ? current.getRefreshRate() : -Math.abs(current.getRefreshRate() - targetHz);
        for (Display.Mode m : modes) {
            if (m.getPhysicalWidth() != curW || m.getPhysicalHeight() != curH) continue;
            float score = wantMax ? m.getRefreshRate() : -Math.abs(m.getRefreshRate() - targetHz);
            if (score > bestScore) {
                bestScore = score;
                best = m;
            }
        }
        return best;
    }

    private static Display getDisplaySafe(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Display d = activity.getDisplay();
            if (d != null) return d;
        }
        WindowManager wm = activity.getWindowManager();
        //noinspection deprecation
        return wm == null ? null : wm.getDefaultDisplay();
    }

    private static void applyHdrDisable(Activity activity) {
        if (!SettingsStatus.disableHdrBoost()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            HookStatus.invoked(FamilyNames.DISABLE_HDR_BOOST);
            boolean disable = Settings.DISABLE_HDR_BOOST.get();
            if (disable) {
                window.setColorMode(ActivityInfo.COLOR_MODE_DEFAULT);
                setDesiredHdrHeadroomReflect(window, 1.0f);
                OWNED_HDR_CLAMP.put(window, Boolean.TRUE);
                HookStatus.counted(FamilyNames.DISABLE_HDR_BOOST, "HDR clamped to SDR");
            } else if (Boolean.TRUE.equals(OWNED_HDR_CLAMP.remove(window))) {
                setDesiredHdrHeadroomReflect(window, 0.0f);
            }
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DISABLE_HDR_BOOST, "HDR clamp", t);
        }
    }

    private static void setDesiredHdrHeadroomReflect(Window window, float headroom) {
        if (Build.VERSION.SDK_INT < 34) return;
        try {
            WindowManager.LayoutParams lp = window.getAttributes();
            Method setter = WindowManager.LayoutParams.class.getMethod("setDesiredHdrHeadroom", float.class);
            setter.invoke(lp, headroom);
            window.setAttributes(lp);
        } catch (Throwable ignored) {
            // Optional API 34+ headroom control; COLOR_MODE_DEFAULT already applied above.
        }
    }

    private static void applyNightDimmer(Window window, Context context) {
        if (!SettingsStatus.oledNightDimmer() || window == null || context == null) return;
        try {
            HookStatus.invoked(FamilyNames.OLED_NIGHT_DIMMER);
            View decor = window.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;
            View existing = root.findViewWithTag(DIMMER_TAG);
            if (!Settings.OLED_NIGHT_DIMMER.get()) {
                if (existing != null) root.removeView(existing);
                return;
            }
            int color = computeNightOverlayColor(
                    parseIntClamped(ThreadsX0rSettings.NIGHT_DIM_LEVEL.get(), 30, 0, 75),
                    parseIntClamped(ThreadsX0rSettings.NIGHT_WARM_LEVEL.get(), 25, 0, 65));
            if (color == 0) {
                if (existing != null) root.removeView(existing);
                return;
            }
            View overlay = existing;
            if (overlay == null) {
                overlay = new View(context);
                overlay.setTag(DIMMER_TAG);
                overlay.setClickable(false);
                overlay.setFocusable(false);
                overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                root.addView(overlay, params);
            }
            overlay.setBackgroundColor(color);
            overlay.bringToFront();
            HookStatus.counted(FamilyNames.OLED_NIGHT_DIMMER, "night overlay active");
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.OLED_NIGHT_DIMMER, "night dimmer", t);
        }
    }

    public static int computeNightOverlayColor(int dimPercent, int warmPercent) {
        int dim = Math.max(0, Math.min(75, dimPercent));
        int warm = Math.max(0, Math.min(65, warmPercent));
        if (dim == 0 && warm == 0) return 0;
        // Blend black dimming + amber warmth (255, 132, 22) into a single translucent scrim.
        float dimA = dim / 100f;
        float warmA = (warm / 100f) * 0.45f;
        float totalA = Math.min(0.82f, dimA + warmA * (1f - dimA));
        if (totalA <= 0.005f) return 0;
        int alpha = Math.round(totalA * 255f);
        float warmShare = warmA / Math.max(0.001f, dimA + warmA);
        int r = Math.round(255f * warmShare);
        int g = Math.round(132f * warmShare);
        int b = Math.round(22f * warmShare);
        return ((alpha & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    /**
     * Converts a grayscale strength string ("100", "70", "40") into a ColorMatrix saturation
     * factor in [0.0f..1.0f] (100% grayscale -> 0.0f saturation).
     */
    public static float computeGrayscaleSaturation(String rawStrength) {
        int pct = parseIntClamped(rawStrength, 100, 0, 100);
        return Math.max(0.0f, Math.min(1.0f, 1.0f - (pct / 100.0f)));
    }

    private static void applyGrayscaleMode(Window window) {
        if (!SettingsStatus.grayscaleReadingMode() || window == null) return;
        try {
            HookStatus.invoked(FamilyNames.GRAYSCALE_READING_MODE);
            View decor = window.getDecorView();
            if (decor == null) return;
            if (!Settings.GRAYSCALE_READING_MODE.get()) {
                if (Boolean.TRUE.equals(OWNED_GRAYSCALE.remove(window))) {
                    decor.setLayerType(View.LAYER_TYPE_NONE, null);
                }
                return;
            }
            float sat = computeGrayscaleSaturation(ThreadsX0rSettings.GRAYSCALE_STRENGTH.get());
            ColorMatrix cm = new ColorMatrix();
            cm.setSaturation(sat);
            Paint paint = new Paint();
            paint.setColorFilter(new ColorMatrixColorFilter(cm));
            decor.setLayerType(View.LAYER_TYPE_HARDWARE, paint);
            OWNED_GRAYSCALE.put(window, Boolean.TRUE);
            HookStatus.counted(FamilyNames.GRAYSCALE_READING_MODE, "grayscale active");
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.GRAYSCALE_READING_MODE, "grayscale", t);
        }
    }

    private static void applyLandscapeOrientation(Activity activity) {
        if (!SettingsStatus.allowLandscapeSplitScreen()) return;
        try {
            HookStatus.invoked(FamilyNames.ALLOW_LANDSCAPE_SPLIT_SCREEN);
            boolean unlock = Settings.ALLOW_LANDSCAPE_SPLIT_SCREEN.get();
            boolean wasManifestPortrait = RELAXED_PORTRAIT_ACTIVITIES.contains(activity.getClass().getName());
            if (unlock) {
                if (!ORIGINAL_ORIENTATION.containsKey(activity)) {
                    int original = wasManifestPortrait ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : activity.getRequestedOrientation();
                    ORIGINAL_ORIENTATION.put(activity, original);
                }
                if (activity.getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_FULL_USER) {
                    activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_USER);
                    HookStatus.counted(FamilyNames.ALLOW_LANDSCAPE_SPLIT_SCREEN, "rotation unlocked");
                }
            } else {
                Integer saved = ORIGINAL_ORIENTATION.remove(activity);
                if (saved != null) {
                    activity.setRequestedOrientation(saved);
                } else if (wasManifestPortrait && activity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
                    // Manifest portrait lock was relaxed by allowLandscapeManifestPatch so tablets/split-screen
                    // work when enabled; preserve stock portrait behavior while the toggle is off.
                    activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                }
            }
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.ALLOW_LANDSCAPE_SPLIT_SCREEN, "orientation", t);
        }
    }

    static int parseIntClamped(String raw, int fallback, int min, int max) {
        if (raw == null || raw.isEmpty()) return fallback;
        try {
            int v = Integer.parseInt(raw.trim());
            return Math.max(min, Math.min(max, v));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    static boolean isSecureShieldOwnedForTests(Window window) {
        return Boolean.TRUE.equals(OWNED_SECURE_SHIELD.get(window));
    }

    static boolean isKeepAwakeOwnedForTests(Window window) {
        return Boolean.TRUE.equals(OWNED_KEEP_AWAKE.get(window));
    }
}
