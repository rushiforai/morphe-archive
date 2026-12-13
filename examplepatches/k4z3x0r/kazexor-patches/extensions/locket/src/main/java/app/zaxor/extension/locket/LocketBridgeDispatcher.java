/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketBridgeDispatcher.java
// Java / Android API 26+ / Tagged JS->Native bridge over VolumeButtonModule + live Volume Zoom & Timer emitter

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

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
    public static final String TAG_LOCK = "locket:lock:";
    public static final String TAG_FLASH = "locket:flash:";
    public static final String TAG_FRIENDS = "locket:friends:";
    public static final String TAG_MOMENTS = "locket:moments:";
    public static final String TAG_CHAT = "locket:chat:";
    public static final String TAG_GROUP_UNREAD = "locket:unread:";
    public static final String TAG_GALLERY = "locket:gallery:";
    public static final String TAG_SETTINGS = "locket:settings:";

    private static final String PREF_GROUP_GHOST_UNREAD_JSON = "lp_group_ghost_unread_json";
    private static final int MAX_PERSISTED_GROUP_UNREAD = 100;
    private static final long MAIN_WINDOW_TOUCH_UP_GRACE_MS = 150L;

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
    private static final long COPY_HOLD_MS = 520L;
    private static final float AVATAR_MOVE_SLOP_DP = 14f;

    private static final Object TIMER_LOCK = new Object();
    private static volatile Handler mainHandler;
    private static volatile WeakReference<Object> volumeModuleRef = new WeakReference<>(null);
    private static volatile boolean cameraConsumingEvents;
    private static Runnable pendingTimerFire;
    private static long timerDeadlineMs;

    // UI-thread touch tracking for passive View onTouchStart/onTouchEnd/onTouchCancel avatar long-press detection.
    private static boolean touchActive;
    private static float touchDownRawX;
    private static float touchDownRawY;
    private static long touchDownUptimeMs;
    private static long touchUpUptimeMs;
    private static float touchDensity = 1f;
    private static Runnable pendingAvatarLongPress;
    private static Runnable pendingCopyLongPress;
    private static Runnable pendingHubLongPress;
    private static float twoFingerStartSpan;
    private static float twoFingerStartCenterX;
    private static float twoFingerStartCenterY;
    private static final long HUB_TWO_FINGER_HOLD_MS = 650L;
    private static final float TWO_FINGER_MOVE_CANCEL_DP = 12f;
    private static final Object GROUP_UNREAD_LOCK = new Object();

    private LocketBridgeDispatcher() {
    }

    /**
     * Hooked at index 0 of {@code VolumeButtonModule.addListener(String)V} (0 local registers).
     * Captures the live module reference and dispatches any {@code "locket:..."} tagged message.
     */
    public static void onAddListener(Object volumeModule, String eventName) {
        if (volumeModule != null) {
            volumeModuleRef = new WeakReference<>(volumeModule);
            LocketJsChannel.attachModule(volumeModule);
            if ("VolumeKeyEvent".equals(eventName)) {
                LocketNetworkMonitor.pushCurrentStateToJs();
                LocketNowPlayingSync.pushEffectiveMusicToJs();
            }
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
            LocketJsChannel.attachModule(volumeModule);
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
        // Security boundary: Chat/App Lock navigation signals remain strictly immune to Master Pause.
        if (raw.startsWith(TAG_LOCK)) {
            String target = raw.substring(TAG_LOCK.length()).trim();
            if ("chat".equals(target)) {
                LocketAppLock.onChatTabEntered();
            } else if ("1".equals(target)) {
                LocketAppLock.onChatThreadEntered();
            } else if ("0".equals(target)) {
                LocketAppLock.onChatThreadLeft();
            } else if ("Home".equals(target)) {
                LocketAppLock.onHomeTabEntered();
            }
            return true;
        }
        // Settings entry bridge remains strictly immune to Master Pause so users can always reopen X0R Settings.
        if (raw.startsWith(TAG_SETTINGS)) {
            postMain(() -> LocketPatchesEntry.show(LocketPatchesEntry.getCurrentActivity()));
            return true;
        }
        if (LocketPatchesSettings.isPaused()) {
            return true;
        }
        if (raw.startsWith(TAG_COPY)) {
            String text = raw.substring(TAG_COPY.length());
            if (text.isEmpty()) {
                postMain(LocketBridgeDispatcher::cancelPendingCopyLongPress);
                return true;
            }
            if (!LocketPatchesSettings.isApplied(LocketPatchFeature.COPY_TEXT)
                    || !LocketPatchesSettings.isActive(LocketPatchFeature.COPY_TEXT)) {
                return true;
            }
            LocketWaveVEngines.recordCaptionAndMusicHistory(text, null, null);
            handleCopyTouchStart(text);
            return true;
        }
        if (raw.startsWith(TAG_AVATAR)) {
            String url = raw.substring(TAG_AVATAR.length());
            if (url.isEmpty()) {
                postMain(LocketBridgeDispatcher::cancelPendingAvatarLongPress);
                return true;
            }
            if (!LocketPatchesSettings.isApplied(LocketPatchFeature.FULL_RES_AVATAR_SAVE)
                    || !LocketPatchesSettings.isActive(LocketPatchFeature.FULL_RES_AVATAR_SAVE)) {
                return true;
            }
            handleAvatarPreview(url);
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
        if (raw.startsWith(TAG_FLASH)) {
            String state = raw.substring(TAG_FLASH.length()).trim();
            LocketScreenFlash.onFlashSignal("1".equals(state));
            return true;
        }
        if (raw.startsWith(TAG_FRIENDS)) {
            String payload = raw.substring(TAG_FRIENDS.length());
            if (!payload.isEmpty()) {
                LocketFriendMuteStore.onFriendsSyncedFromJs(payload);
            }
            return true;
        }
        if (raw.startsWith(TAG_MOMENTS)) {
            if (isAnyMomentsConsumerActive()) {
                String payload = raw.substring(TAG_MOMENTS.length());
                if (!payload.isEmpty()) {
                    LocketBulkSaveManager.onMomentsChunkFromJs(payload);
                }
            }
            return true;
        }
        if (raw.startsWith(TAG_CHAT)) {
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.CHAT_EXPORT)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.CHAT_EXPORT)) {
                String payload = raw.substring(TAG_CHAT.length());
                if (!payload.isEmpty()) {
                    LocketChatExporter.onDmChunkFromJs(payload);
                }
            }
            return true;
        }
        if (raw.startsWith(TAG_GROUP_UNREAD)) {
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.CHAT_GHOST_MODE)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.CHAT_GHOST_MODE)) {
                handleGroupGhostUnreadPayload(raw.substring(TAG_GROUP_UNREAD.length()));
            }
            return true;
        }
        if (raw.startsWith(TAG_GALLERY)) {
            String action = raw.substring(TAG_GALLERY.length()).trim();
            if (LocketGalleryPhotoUploader.BRIDGE_ACTION_PICK.equals(action)) {
                LocketGalleryPhotoUploader.onFlashButtonGallerySignal();
            }
            return true;
        }
        return true;
    }

    private static boolean isAnyMomentsConsumerActive() {
        LocketPatchFeature[] consumers = {
                LocketPatchFeature.BULK_SAVE_MOMENTS,
                LocketPatchFeature.AUTO_SAVE_VIP_MOMENTS,
                LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES,
                LocketPatchFeature.LOCKET_WRAPPED_STATS,
                LocketPatchFeature.GHOST_FRIENDS_RADAR,
                LocketPatchFeature.VIP_WIDGET_STUDIO,
                LocketPatchFeature.MOMENT_SEARCH_VAULT
        };
        for (LocketPatchFeature f : consumers) {
            if (LocketPatchesSettings.isApplied(f) && LocketPatchesSettings.isActive(f)) {
                return true;
            }
        }
        return false;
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
            LocketJsChannel.attachModule(volumeModule);
        }
        if (event == null) {
            return KEY_RESULT_STOCK;
        }
        if (LocketCameraGestures.handleRemoteShutterKeyEvent(volumeModule, event, shouldConsume)) {
            return KEY_RESULT_CONSUMED_CUSTOM;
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

    private static void cancelPendingCopyLongPress() {
        Runnable r = pendingCopyLongPress;
        if (r != null) {
            pendingCopyLongPress = null;
            Handler h = mainHandler;
            if (h != null) {
                h.removeCallbacks(r);
            }
        }
    }

    private static void handleCopyTouchStart(final String text) {
        postMain(() -> {
            cancelPendingCopyLongPress();
            final boolean startedInMainWindow = touchActive;
            long now = SystemClock.uptimeMillis();
            if (!startedInMainWindow && touchUpUptimeMs > 0L
                    && (now - touchUpUptimeMs) < MAIN_WINDOW_TOUCH_UP_GRACE_MS) {
                // Ignore delayed JS onTouchStart arriving after a quick tap already lifted in MainActivity.
                return;
            }
            final long delay;
            if (startedInMainWindow) {
                long elapsed = Math.max(0L, now - touchDownUptimeMs);
                delay = Math.max(50L, COPY_HOLD_MS - elapsed);
            } else {
                delay = COPY_HOLD_MS;
            }
            final Runnable trigger = () -> {
                pendingCopyLongPress = null;
                if (startedInMainWindow && !touchActive) {
                    return;
                }
                if (LocketAppLock.isLocked() || LocketPanicShield.isShieldActive()) {
                    return;
                }
                if (!LocketPatchesSettings.isApplied(LocketPatchFeature.COPY_TEXT)
                        || !LocketPatchesSettings.isActive(LocketPatchFeature.COPY_TEXT)) {
                    return;
                }
                if (startedInMainWindow) {
                    touchActive = false;
                }
                copyCaptionOnMain(text);
            };
            pendingCopyLongPress = trigger;
            Handler h = mainHandler;
            if (h != null) {
                h.postDelayed(trigger, delay);
            }
        });
    }

    private static void copyCaptionOnMain(final String text) {
        Activity act = LocketPatchesEntry.getCurrentActivity();
        Context rawCtx = act != null ? act : resolveAppContext();
        if (rawCtx == null) {
            return;
        }
        Context appCtx = rawCtx.getApplicationContext() != null ? rawCtx.getApplicationContext() : rawCtx;
        try {
            ClipboardManager cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Locket Caption", text));
                if (Build.VERSION.SDK_INT < 33) {
                    Toast.makeText(appCtx, LocketI18n.tr("Đã sao chép chú thích", "Copied caption"), Toast.LENGTH_SHORT).show();
                }
                LocketPatchesLogger.debug("Bridge", "Copied caption (" + text.length() + " chars)");
            }
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("Bridge", "Clipboard copy failed: " + ex.getMessage());
        }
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
            cancelPendingCopyLongPress();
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
            if (pendingHubLongPress != null) {
                if (event.getPointerCount() != 2) {
                    cancelPendingHubLongPress();
                } else {
                    float x0 = event.getX(0);
                    float y0 = event.getY(0);
                    float x1 = event.getX(1);
                    float y1 = event.getY(1);
                    float currentSpan = (float) Math.hypot(x1 - x0, y1 - y0);
                    float centerX = (x0 + x1) * 0.5f;
                    float centerY = (y0 + y1) * 0.5f;
                    float maxMove = TWO_FINGER_MOVE_CANCEL_DP * touchDensity;
                    float dcx = centerX - twoFingerStartCenterX;
                    float dcy = centerY - twoFingerStartCenterY;
                    if (Math.abs(currentSpan - twoFingerStartSpan) > maxMove
                            || (dcx * dcx + dcy * dcy) > (maxMove * maxMove)) {
                        cancelPendingHubLongPress();
                    }
                }
            }
            if (!touchActive) {
                return;
            }
            float dx = event.getRawX() - touchDownRawX;
            float dy = event.getRawY() - touchDownRawY;
            float slop = AVATAR_MOVE_SLOP_DP * touchDensity;
            if ((dx * dx + dy * dy) > (slop * slop)) {
                touchActive = false;
                touchUpUptimeMs = SystemClock.uptimeMillis();
                cancelPendingAvatarLongPress();
                cancelPendingCopyLongPress();
            }
            return;
        }
        if (action == MotionEvent.ACTION_UP
                || action == MotionEvent.ACTION_CANCEL
                || action == MotionEvent.ACTION_POINTER_DOWN) {
            touchActive = false;
            touchUpUptimeMs = SystemClock.uptimeMillis();
            cancelPendingAvatarLongPress();
            cancelPendingCopyLongPress();
            if (action == MotionEvent.ACTION_POINTER_DOWN
                    && event.getPointerCount() == 2
                    && activity != null
                    && LocketPatchesSettings.isTwoFingerHubGestureEnabled()) {
                float x0 = event.getX(0);
                float y0 = event.getY(0);
                float x1 = event.getX(1);
                float y1 = event.getY(1);
                twoFingerStartSpan = (float) Math.hypot(x1 - x0, y1 - y0);
                twoFingerStartCenterX = (x0 + x1) * 0.5f;
                twoFingerStartCenterY = (y0 + y1) * 0.5f;
                scheduleTwoFingerHubOpen(activity);
            } else {
                cancelPendingHubLongPress();
            }
            return;
        }
        if (action == MotionEvent.ACTION_POINTER_UP && event.getPointerCount() <= 2) {
            cancelPendingHubLongPress();
        }
    }

    private static void scheduleTwoFingerHubOpen(final Activity activity) {
        cancelPendingHubLongPress();
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        final Runnable task = () -> {
            pendingHubLongPress = null;
            Activity target = ref.get();
            if (target != null && !target.isFinishing() && !target.isDestroyed()) {
                LocketPatchesEntry.show(target);
            }
        };
        pendingHubLongPress = task;
        postMainDelayed(task, HUB_TWO_FINGER_HOLD_MS);
    }

    private static void cancelPendingHubLongPress() {
        Runnable r = pendingHubLongPress;
        if (r != null) {
            pendingHubLongPress = null;
            Handler h = mainHandler;
            if (h != null) {
                h.removeCallbacks(r);
            }
        }
    }

    private static void postMainDelayed(Runnable task, long delayMs) {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        h.postDelayed(task, delayMs);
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
            cancelPendingAvatarLongPress();
            final boolean startedInMainWindow = touchActive;
            long now = SystemClock.uptimeMillis();
            if (!startedInMainWindow && touchUpUptimeMs > 0L
                    && (now - touchUpUptimeMs) < MAIN_WINDOW_TOUCH_UP_GRACE_MS) {
                // Delayed JS onTouchStart arriving right after a short tap finished in MainActivity.
                return;
            }
            final long delay;
            if (startedInMainWindow) {
                long elapsed = Math.max(0L, now - touchDownUptimeMs);
                delay = Math.max(50L, AVATAR_HOLD_MS - elapsed);
            } else {
                // Inside RN Modal / BottomSheet dialog windows, MainActivity.dispatchTouchEvent
                // does not observe the touch; JS onTouchEnd / onTouchCancel cancels short taps
                // and scrolls via empty "locket:avatar:".
                delay = AVATAR_HOLD_MS;
            }
            final Runnable trigger = () -> {
                pendingAvatarLongPress = null;
                if (startedInMainWindow && !touchActive) {
                    return;
                }
                if (LocketAppLock.isLocked() || LocketPanicShield.isShieldActive()) {
                    return;
                }
                if (!LocketPatchesSettings.isApplied(LocketPatchFeature.FULL_RES_AVATAR_SAVE)
                        || !LocketPatchesSettings.isActive(LocketPatchFeature.FULL_RES_AVATAR_SAVE)) {
                    return;
                }
                if (startedInMainWindow) {
                    touchActive = false;
                }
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

    private static void handleGroupGhostUnreadPayload(String payload) {
        if (payload == null || payload.isEmpty()) {
            return;
        }
        int sep = payload.lastIndexOf(':');
        if (sep <= 0 || sep + 1 >= payload.length()) {
            return;
        }
        String groupId = payload.substring(0, sep).trim();
        if (groupId.isEmpty()) {
            return;
        }
        long ts = 0L;
        try {
            ts = (long) Double.parseDouble(payload.substring(sep + 1).trim());
        } catch (NumberFormatException ignored) {
            return;
        }
        Context ctx = resolveAppContext();
        if (ctx != null) {
            recordGroupGhostUnread(ctx, groupId, ts);
        }
    }

    /** Persists or clears a Group Chat Ghost Mode unread timestamp across cold restarts. */
    public static void recordGroupGhostUnread(Context context, String groupId, long timestampMs) {
        if (context == null || groupId == null || groupId.trim().isEmpty()) {
            return;
        }
        synchronized (GROUP_UNREAD_LOCK) {
            String existing = LocketPatchesSettings.getExtraString(PREF_GROUP_GHOST_UNREAD_JSON, "{}");
            String updated = updateGroupGhostUnreadJson(existing, groupId.trim(), timestampMs);
            LocketPatchesSettings.setExtraString(context, PREF_GROUP_GHOST_UNREAD_JSON, updated);
        }
    }

    /** Returns sanitized JSON object string of persisted Group Chat Ghost Mode unread timestamps. */
    public static String getGroupGhostUnreadJson() {
        synchronized (GROUP_UNREAD_LOCK) {
            String raw = LocketPatchesSettings.getExtraString(PREF_GROUP_GHOST_UNREAD_JSON, "{}");
            return sanitizeGroupGhostUnreadJson(raw);
        }
    }

    /** Pure-JVM helper updating bounded groupId->ts JSON map (`ts <= 0` removes entry). */
    static String updateGroupGhostUnreadJson(String existingJson, String groupId, long timestampMs) {
        LinkedHashMap<String, Long> map = parseGroupGhostUnreadMap(existingJson);
        if (timestampMs <= 0L) {
            map.remove(groupId);
        } else {
            map.remove(groupId);
            map.put(groupId, timestampMs);
            while (map.size() > MAX_PERSISTED_GROUP_UNREAD) {
                Iterator<String> it = map.keySet().iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                } else {
                    break;
                }
            }
        }
        return serializeGroupGhostUnreadMap(map);
    }

    static String sanitizeGroupGhostUnreadJson(String raw) {
        return serializeGroupGhostUnreadMap(parseGroupGhostUnreadMap(raw));
    }

    private static LinkedHashMap<String, Long> parseGroupGhostUnreadMap(String raw) {
        LinkedHashMap<String, Long> out = new LinkedHashMap<>();
        if (raw == null || raw.trim().isEmpty()) {
            return out;
        }
        try {
            JSONObject obj = new JSONObject(raw);
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (k == null || k.isEmpty()) {
                    continue;
                }
                long v = obj.optLong(k, 0L);
                if (v > 0L) {
                    out.put(k, v);
                }
            }
        } catch (Exception ignored) {
            // Corrupt JSON falls back to empty map.
        }
        return out;
    }

    private static String serializeGroupGhostUnreadMap(Map<String, Long> map) {
        JSONObject obj = new JSONObject();
        for (Map.Entry<String, Long> e : map.entrySet()) {
            try {
                obj.put(e.getKey(), e.getValue().longValue());
            } catch (Exception ignored) {
            }
        }
        return obj.toString();
    }

    /** Pushes live Now-Playing / Spoofed music JSON into Hermes {@code globalThis["song_title"]} immediately. */
    public static void pushLiveMusicTrackJson(String musicJson) {
        Object mod = volumeModuleRef.get();
        if (mod == null) {
            return;
        }
        emitVolumeKeyEvent(mod, "song_title", musicJson != null ? musicJson : "", 0d);
    }

    private static Context resolveAppContext() {
        return LocketJsChannel.resolveAppContext();
    }

    private static void emitVolumeKeyEvent(Object volumeModule, String type, String key, double value) {
        LocketJsChannel.emit(volumeModule, type, key, value);
    }

    private static boolean isFeatureReady(LocketPatchFeature feature) {
        return LocketPatchesSettings.isApplied(feature) && LocketPatchesSettings.isActive(feature);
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
