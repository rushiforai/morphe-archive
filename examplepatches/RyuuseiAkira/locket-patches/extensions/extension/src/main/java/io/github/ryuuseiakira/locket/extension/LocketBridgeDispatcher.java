// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketBridgeDispatcher.java
// Java / Android API 26+ / Tagged JS->Native bridge over VolumeButtonModule + live Volume Zoom & Timer emitter

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/**
 * Routes tagged JS-to-Native commands arriving on {@code VolumeButtonModule.addListener(String)}
 * ({@code "locket:copy:<text>"}, {@code "locket:avatar:<url>"}, {@code "locket:timer:<sec>"})
 * and implements live Volume Zoom / System Volume key interception plus live Self-Timer config
 * sync over React Native's {@code VolumeKeyEvent} channel.
 *
 * <p>Uses cached reflection against React Native's {@code Arguments}, {@code WritableMap},
 * {@code ReactContext}, and {@code RCTDeviceEventEmitter} so the extension compiles against pure
 * {@code android.jar} with zero React Native compile-time dependencies.
 */
@SuppressWarnings("unused")
public final class LocketBridgeDispatcher {

    public static final String BRIDGE_PREFIX = "locket:";
    public static final String TAG_COPY = "locket:copy:";
    public static final String TAG_AVATAR = "locket:avatar:";
    public static final String TAG_TIMER = "locket:timer:";
    public static final String TAG_UNSEND = "locket:unsend:";

    public static final String VOLUME_MODE_ZOOM_STOPS = "zoom_stops";
    public static final String VOLUME_MODE_ZOOM_SMOOTH = "zoom_smooth";
    public static final String VOLUME_MODE_SHUTTER = "shutter";
    public static final String VOLUME_MODE_SYSTEM = "system";

    /** Return codes for {@link #handleVolumeKeyEvent(Object, KeyEvent, boolean)}. */
    public static final int KEY_RESULT_STOCK = 0;
    public static final int KEY_RESULT_PASS_SYSTEM = 1;
    public static final int KEY_RESULT_CONSUMED_CUSTOM = 2;

    private static final double SMOOTH_ZOOM_STEP = 0.5d;
    private static final long AVATAR_HOLD_MS = 520L;
    private static final float AVATAR_MOVE_SLOP_DP = 14f;

    private static final Object TIMER_LOCK = new Object();
    private static volatile Handler mainHandler;
    private static volatile WeakReference<Object> volumeModuleRef = new WeakReference<>(null);
    private static volatile boolean cameraConsumingEvents;
    private static Runnable pendingTimerFire;
    private static long timerDeadlineMs;

    // UI-thread touch tracking for passive View onTouchStart avatar long-press detection.
    private static boolean touchActive;
    private static float touchDownRawX;
    private static float touchDownRawY;
    private static long touchDownUptimeMs;
    private static float touchDensity = 1f;
    private static Runnable pendingAvatarLongPress;

    // Cached reflection handles for RN DeviceEventEmitter emission.
    private static volatile boolean reflectionInitialized;
    private static Method mCreateMap;
    private static Method mPutString;
    private static Method mPutDouble;
    private static Method mGetReactAppCtx;
    private static Method mGetJsModule;
    private static Class<?> cDeviceEventEmitter;
    private static Method mEmit;

    private LocketBridgeDispatcher() {
    }

    /**
     * Hooked at index 0 of {@code VolumeButtonModule.addListener(String)V} (0 local registers).
     * Captures the live module reference and dispatches any {@code "locket:..."} tagged message.
     */
    public static void onAddListener(Object volumeModule, String eventName) {
        if (volumeModule != null) {
            volumeModuleRef = new WeakReference<>(volumeModule);
        }
        dispatch(eventName);
    }

    /**
     * Hooked at index 0 of {@code VolumeButtonModule.consumeEvents(Z)V} (0 local registers).
     * Captures the module reference and syncs the live self-timer setting whenever the camera
     * viewfinder becomes active.
     */
    public static void onConsumeEvents(Object volumeModule, boolean consume) {
        if (volumeModule != null) {
            volumeModuleRef = new WeakReference<>(volumeModule);
        }
        cameraConsumingEvents = consume;
        if (consume) {
            pushTimerConfigFromSettings();
        } else {
            cancelTimerCountdown();
        }
    }

    /**
     * Routes a tagged JS bridge string. Returns {@code true} when recognized as a {@code locket:}
     * bridge command (even if the corresponding feature toggle is currently OFF), {@code false}
     * for stock RN event names such as {@code "VolumeKeyEvent"}.
     */
    public static boolean dispatch(String raw) {
        if (raw == null || !raw.startsWith(BRIDGE_PREFIX)) {
            return false;
        }
        if (LocketPatchesSettings.isPaused()) {
            return true;
        }
        if (raw.startsWith(TAG_COPY)) {
            if (!LocketPatchesSettings.isApplied(LocketPatchFeature.COPY_TEXT)
                    || !LocketPatchesSettings.isActive(LocketPatchFeature.COPY_TEXT)) {
                return true;
            }
            String text = raw.substring(TAG_COPY.length());
            if (!text.isEmpty()) {
                handleCopyText(text);
            }
            return true;
        }
        if (raw.startsWith(TAG_AVATAR)) {
            if (!LocketPatchesSettings.isApplied(LocketPatchFeature.FULL_RES_AVATAR_SAVE)
                    || !LocketPatchesSettings.isActive(LocketPatchFeature.FULL_RES_AVATAR_SAVE)) {
                return true;
            }
            String url = raw.substring(TAG_AVATAR.length());
            if (!url.isEmpty()) {
                handleAvatarPreview(url);
            }
            return true;
        }
        if (raw.startsWith(TAG_TIMER)) {
            String secStr = raw.substring(TAG_TIMER.length()).trim();
            int sec = parseNonNegativeInt(secStr);
            if (sec <= 0) {
                cancelTimerCountdown();
            } else if (isTimerCountdownActive()) {
                cancelTimerCountdown();
                LocketPatchesLogger.debug("Timer", "Self-timer cancelled via shutter re-tap");
            } else if (LocketPatchesSettings.isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)) {
                startTimerCountdown(sec);
            }
            return true;
        }
        if (raw.startsWith(TAG_UNSEND)) {
            if (!LocketPatchesSettings.isApplied(LocketPatchFeature.ANTI_UNSEND)
                    || !LocketPatchesSettings.isActive(LocketPatchFeature.ANTI_UNSEND)) {
                return true;
            }
            String payload = raw.substring(TAG_UNSEND.length());
            if (!payload.isEmpty()) {
                LocketUnsentStore.handleBridgePayload(payload);
            }
            return true;
        }
        return true;
    }

    /**
     * Hooked at index 0 of {@code VolumeButtonModule.handleKeyEvent(KeyEvent)Z}.
     *
     * @return {@link #KEY_RESULT_STOCK} to run stock shutter logic, {@link #KEY_RESULT_PASS_SYSTEM}
     *         to return {@code false} immediately so Android adjusts media volume, or
     *         {@link #KEY_RESULT_CONSUMED_CUSTOM} to return {@code shouldConsume} after emitting
     *         a live {@code { type: "zoom", key: "up"|"down", value: 0.0|0.5 }} event.
     */
    public static int handleVolumeKeyEvent(Object volumeModule, KeyEvent event, boolean shouldConsume) {
        if (volumeModule != null) {
            volumeModuleRef = new WeakReference<>(volumeModule);
        }
        if (event == null) {
            return KEY_RESULT_STOCK;
        }
        int keyCode = event.getKeyCode();
        if (keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return KEY_RESULT_STOCK;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)) {
            return KEY_RESULT_STOCK;
        }

        String mode = LocketPatchesSettings.getOptionString(LocketPatchOption.VOLUME_KEY_ACTION);
        if (VOLUME_MODE_SHUTTER.equals(mode)) {
            return KEY_RESULT_STOCK;
        }
        if (VOLUME_MODE_SYSTEM.equals(mode)) {
            return KEY_RESULT_PASS_SYSTEM;
        }

        // Zoom modes only consume keys when Locket's camera viewfinder is active (shouldConsume == true).
        if (!shouldConsume) {
            return KEY_RESULT_PASS_SYSTEM;
        }

        boolean smooth = VOLUME_MODE_ZOOM_SMOOTH.equals(mode);
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (smooth || event.getRepeatCount() == 0) {
                String dir = (keyCode == KeyEvent.KEYCODE_VOLUME_UP) ? "up" : "down";
                double step = smooth ? SMOOTH_ZOOM_STEP : 0.0d;
                LocketPatchesLogger.debug("Volume", "Volume " + dir + " -> zoom (mode=" + mode + ", step=" + step + ")");
                emitVolumeKeyEvent(volumeModule, "zoom", dir, step);
            }
        }
        return KEY_RESULT_CONSUMED_CUSTOM;
    }

    /**
     * Starts a synchronized native self-timer countdown (60 fps viewfinder HUD + main-looper fire
     * event) for both Photo capture and Video tap-to-record.
     */
    public static void startTimerCountdown(int seconds) {
        if (seconds <= 0) {
            cancelTimerCountdown();
            return;
        }
        int clamped = Math.min(seconds, 60);
        long durationMs = clamped * 1000L;
        Handler h = resolveMainHandler();
        Runnable prev;
        final Runnable fireTask = new Runnable() {
            @Override
            public void run() {
                boolean shouldFire = false;
                synchronized (TIMER_LOCK) {
                    if (pendingTimerFire == this) {
                        pendingTimerFire = null;
                        timerDeadlineMs = 0L;
                        shouldFire = true;
                    }
                }
                if (!shouldFire) {
                    return;
                }
                LocketGridDrawable.cancelTimerCountdown();
                if (LocketPatchesSettings.isPaused()
                        || !LocketPatchesSettings.isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)
                        || !LocketPatchesSettings.isActive(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)
                        || !cameraConsumingEvents) {
                    LocketPatchesLogger.debug("Timer", "Self-timer fire skipped (inactive/off-camera)");
                    return;
                }
                Object mod = volumeModuleRef.get();
                if (mod != null) {
                    LocketPatchesLogger.debug("Timer", "Self-timer reached 0 -> firing shutter");
                    emitVolumeKeyEvent(mod, "timer", "fire", 0.0d);
                }
            }
        };
        synchronized (TIMER_LOCK) {
            prev = pendingTimerFire;
            pendingTimerFire = fireTask;
            timerDeadlineMs = SystemClock.uptimeMillis() + durationMs;
        }
        if (prev != null && h != null) {
            h.removeCallbacks(prev);
        }
        LocketGridDrawable.startTimerCountdown(clamped);
        if (h != null) {
            h.postDelayed(fireTask, durationMs);
        }
        LocketPatchesLogger.debug("Timer", "Self-timer started (" + clamped + "s)");
    }

    /** Cancels any pending self-timer fire callback and clears the viewfinder countdown HUD. */
    public static void cancelTimerCountdown() {
        Runnable prev;
        synchronized (TIMER_LOCK) {
            prev = pendingTimerFire;
            pendingTimerFire = null;
            timerDeadlineMs = 0L;
        }
        if (prev != null) {
            Handler h = resolveMainHandler();
            if (h != null) {
                h.removeCallbacks(prev);
            }
        }
        LocketGridDrawable.cancelTimerCountdown();
    }

    /** Returns {@code true} while a self-timer countdown is actively ticking toward shutter fire. */
    public static boolean isTimerCountdownActive() {
        synchronized (TIMER_LOCK) {
            if (pendingTimerFire == null) {
                return false;
            }
            if (SystemClock.uptimeMillis() >= timerDeadlineMs) {
                return false;
            }
            return true;
        }
    }

    /** Pushes the current effective self-timer duration (0 when paused/disabled) to JS live. */
    public static void pushTimerConfigFromSettings() {
        if (isTimerCountdownActive()) {
            cancelTimerCountdown();
        }
        Object mod = volumeModuleRef.get();
        if (mod == null) {
            return;
        }
        int sec = resolveEffectiveTimerSeconds();
        emitVolumeKeyEvent(mod, "timer", "", (double) sec);
    }

    /** Pure helper computing effective timer seconds (0..60) from current settings state. */
    public static int resolveEffectiveTimerSeconds() {
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)) {
            return 0;
        }
        int sec = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_SELF_TIMER_SEC);
        return Math.max(0, Math.min(sec, 60));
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
        h.post(action);
    }

    private static void handleCopyText(final String text) {
        postMain(() -> {
            Activity act = LocketPatchesEntry.getCurrentActivity();
            Context ctx = act != null ? act : resolveAppContext();
            if (ctx == null) {
                return;
            }
            try {
                ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("Locket Caption", text));
                    Toast.makeText(ctx, "Copied caption", Toast.LENGTH_SHORT).show();
                    LocketPatchesLogger.debug("Bridge", "Copied caption (" + text.length() + " chars)");
                }
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("Bridge", "Clipboard copy failed: " + ex.getMessage());
            }
        });
    }

    /**
     * Passively observes {@code MainActivity.dispatchTouchEvent(MotionEvent)} without consuming
     * any touches, enabling reliable hold-and-cancel detection for passive avatar {@code onTouchStart}
     * hooks without ever stealing short taps from ancestor buttons (e.g. the Settings avatar button).
     */
    public static void onActivityTouch(Activity activity, MotionEvent event) {
        if (event == null) {
            return;
        }
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            cancelPendingAvatarLongPress();
            touchActive = true;
            touchDownRawX = event.getRawX();
            touchDownRawY = event.getRawY();
            touchDownUptimeMs = SystemClock.uptimeMillis();
            if (activity != null && activity.getResources() != null) {
                float d = activity.getResources().getDisplayMetrics().density;
                if (d > 0f) {
                    touchDensity = d;
                }
            }
            return;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            if (!touchActive) {
                return;
            }
            float dx = event.getRawX() - touchDownRawX;
            float dy = event.getRawY() - touchDownRawY;
            float slop = AVATAR_MOVE_SLOP_DP * touchDensity;
            if ((dx * dx + dy * dy) > (slop * slop)) {
                touchActive = false;
                cancelPendingAvatarLongPress();
            }
            return;
        }
        if (action == MotionEvent.ACTION_UP
                || action == MotionEvent.ACTION_CANCEL
                || action == MotionEvent.ACTION_POINTER_DOWN) {
            touchActive = false;
            cancelPendingAvatarLongPress();
        }
    }

    private static void cancelPendingAvatarLongPress() {
        Runnable r = pendingAvatarLongPress;
        if (r != null) {
            pendingAvatarLongPress = null;
            Handler h = mainHandler;
            if (h != null) {
                h.removeCallbacks(r);
            }
        }
    }

    private static void handleAvatarPreview(final String url) {
        postMain(() -> {
            if (!touchActive) {
                return;
            }
            cancelPendingAvatarLongPress();
            long elapsed = Math.max(0L, SystemClock.uptimeMillis() - touchDownUptimeMs);
            long delay = Math.max(50L, AVATAR_HOLD_MS - elapsed);
            final Runnable trigger = () -> {
                pendingAvatarLongPress = null;
                if (!touchActive) {
                    return;
                }
                if (!LocketPatchesSettings.isApplied(LocketPatchFeature.FULL_RES_AVATAR_SAVE)
                        || !LocketPatchesSettings.isActive(LocketPatchFeature.FULL_RES_AVATAR_SAVE)) {
                    return;
                }
                touchActive = false;
                Activity act = LocketPatchesEntry.getCurrentActivity();
                if (act == null) {
                    LocketPatchesLogger.warn("Bridge", "No resumed Activity for LocketAvatarDialog");
                    return;
                }
                LocketAvatarDialog.showForUrl(act, url);
            };
            pendingAvatarLongPress = trigger;
            Handler h = mainHandler;
            if (h != null) {
                h.postDelayed(trigger, delay);
            }
        });
    }

    private static Context resolveAppContext() {
        Object mod = volumeModuleRef.get();
        if (mod == null) {
            return null;
        }
        try {
            ensureReflection(mod);
            if (mGetReactAppCtx != null) {
                Object ctx = mGetReactAppCtx.invoke(mod);
                if (ctx instanceof Context) {
                    return (Context) ctx;
                }
            }
        } catch (Exception ignored) {
            // Fall through.
        }
        return null;
    }

    private static void emitVolumeKeyEvent(Object volumeModule, String type, String key, double value) {
        if (volumeModule == null) {
            return;
        }
        try {
            ensureReflection(volumeModule);
            if (mCreateMap == null || mPutString == null || mPutDouble == null
                    || mGetReactAppCtx == null || mGetJsModule == null
                    || cDeviceEventEmitter == null || mEmit == null) {
                return;
            }
            Object reactCtx = mGetReactAppCtx.invoke(volumeModule);
            if (reactCtx == null) {
                return;
            }
            Object emitter = mGetJsModule.invoke(reactCtx, cDeviceEventEmitter);
            if (emitter == null) {
                return;
            }
            Object map = mCreateMap.invoke(null);
            mPutString.invoke(map, "type", type);
            mPutString.invoke(map, "key", key);
            mPutDouble.invoke(map, "value", Double.valueOf(value));
            mEmit.invoke(emitter, "VolumeKeyEvent", map);
        } catch (Exception ex) {
            LocketPatchesLogger.debug("Bridge", "emitVolumeKeyEvent skipped: " + ex.getMessage());
        }
    }

    private static void ensureReflection(Object volumeModule) {
        if (reflectionInitialized) {
            return;
        }
        synchronized (LocketBridgeDispatcher.class) {
            if (reflectionInitialized) {
                return;
            }
            try {
                ClassLoader cl = volumeModule.getClass().getClassLoader();
                if (cl == null) {
                    cl = LocketBridgeDispatcher.class.getClassLoader();
                }
                Class<?> cArgs = Class.forName("com.facebook.react.bridge.Arguments", false, cl);
                Class<?> cWMap = Class.forName("com.facebook.react.bridge.WritableMap", false, cl);
                Class<?> cReactCtx = Class.forName("com.facebook.react.bridge.ReactContext", false, cl);
                cDeviceEventEmitter = Class.forName(
                        "com.facebook.react.modules.core.DeviceEventManagerModule$RCTDeviceEventEmitter",
                        false,
                        cl
                );
                mCreateMap = cArgs.getMethod("createMap");
                mPutString = cWMap.getMethod("putString", String.class, String.class);
                mPutDouble = cWMap.getMethod("putDouble", String.class, double.class);
                mGetReactAppCtx = findNoArgMethod(volumeModule.getClass(), "getReactApplicationContext");
                mGetJsModule = cReactCtx.getMethod("getJSModule", Class.class);
                mEmit = cDeviceEventEmitter.getMethod("emit", String.class, Object.class);
            } catch (Exception ex) {
                LocketPatchesLogger.warn("Bridge", "RN event emitter reflection unavailable: " + ex.getMessage());
            } finally {
                reflectionInitialized = true;
            }
        }
    }

    private static Method findNoArgMethod(Class<?> cls, String name) throws NoSuchMethodException {
        Class<?> curr = cls;
        while (curr != null) {
            try {
                Method m = curr.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                curr = curr.getSuperclass();
            }
        }
        throw new NoSuchMethodException(name);
    }

    private static int parseNonNegativeInt(String raw) {
        if (raw == null || raw.isEmpty()) {
            return 0;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return Math.max(0, val);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }
}
