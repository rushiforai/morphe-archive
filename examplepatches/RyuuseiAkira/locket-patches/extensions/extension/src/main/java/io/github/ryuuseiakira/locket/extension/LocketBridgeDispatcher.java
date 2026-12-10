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

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;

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
    public static final String TAG_BRIGHTNESS = "locket:brightness:";
    public static final String TAG_DELETED_MOMENT = "locket:Deleted:";
    public static final String TAG_OPEN = "locket:open:";
    public static final String TAG_FRIENDS = "locket:friends:";
    public static final String TAG_MOMENTS = "locket:moments:";
    public static final String TAG_CHAT = "locket:chat:";
    public static final String TAG_CAMERA = "locket:camera:";
    public static final String TAG_DRAFT = "locket:draft:";
    public static final String TAG_RECIPIENTS = "locket:recipients:";
    public static final String TAG_CONFIRM = "locket:confirm:";
    public static final String TAG_BOOKMARK = "locket:bookmark:";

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
    private static volatile boolean frontFlashBrightnessBoostActive;
    private static Runnable pendingTimerFire;
    private static long timerDeadlineMs;

    // UI-thread touch tracking for passive View onTouchStart avatar long-press detection.
    private static boolean touchActive;
    private static float touchDownRawX;
    private static float touchDownRawY;
    private static long touchDownUptimeMs;
    private static float touchDensity = 1f;
    private static Runnable pendingAvatarLongPress;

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
            LocketShareReceiver.onJsBridgeAttached();
            if ("VolumeKeyEvent".equals(eventName)
                    && LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_PLAYBACK_CONTROL)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_PLAYBACK_CONTROL)) {
                LocketNetworkMonitor.pushCurrentStateToJs();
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
            LocketShareReceiver.onHomeReady();
        } else {
            cancelTimerCountdown();
            LocketGridDrawable.collapseDrawerIfExpanded();
        }
        LocketLifecycle.syncBrightnessForResumedActivity();
    }

    /** Returns {@code true} while the camera viewfinder is actively consuming hardware key events. */
    public static boolean isCameraConsumingEvents() {
        return cameraConsumingEvents;
    }

    /** Returns {@code true} while front-camera always-on flash brightness boost is latched ON. */
    public static boolean isFrontBrightnessBoostActive() {
        return frontFlashBrightnessBoostActive;
    }

    /** Clears the front-camera flash brightness boost latch (e.g. on pause, reset, or activity teardown). */
    public static void clearFrontBrightnessBoost() {
        frontFlashBrightnessBoostActive = false;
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
        if (raw.startsWith(TAG_CAMERA)) {
            int stage = parseNonNegativeInt(raw.substring(TAG_CAMERA.length()).trim());
            LocketGridDrawable.setCaptureStage(stage);
            return true;
        }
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
        if (raw.startsWith(TAG_FLASH)) {
            String state = raw.substring(TAG_FLASH.length()).trim();
            if (LocketPatchesSettings.isPaused()) {
                if ("0".equals(state)) {
                    LocketScreenFlash.onFlashSignal(false);
                }
            } else {
                LocketScreenFlash.onFlashSignal("1".equals(state));
            }
            return true;
        }
        if (raw.startsWith(TAG_BRIGHTNESS)) {
            String state = raw.substring(TAG_BRIGHTNESS.length()).trim();
            if ("0".equals(state)) {
                frontFlashBrightnessBoostActive = false;
                LocketLifecycle.syncBrightnessForResumedActivity();
            } else if ("1".equals(state)) {
                if (!LocketPatchesSettings.isPaused()
                        && LocketPatchesSettings.isApplied(LocketPatchFeature.ALWAYS_ON_TORCH)
                        && LocketPatchesSettings.isActive(LocketPatchFeature.ALWAYS_ON_TORCH)
                        && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.TORCH_FRONT_BRIGHTNESS_BOOST)) {
                    frontFlashBrightnessBoostActive = true;
                    LocketLifecycle.syncBrightnessForResumedActivity();
                }
            }
            return true;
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
        if (raw.startsWith(TAG_FRIENDS)) {
            String payload = raw.substring(TAG_FRIENDS.length());
            if (!payload.isEmpty()) {
                LocketFriendMuteStore.onFriendsSyncedFromJs(payload);
            }
            return true;
        }
        if (raw.startsWith(TAG_MOMENTS)) {
            boolean bulkActive = LocketPatchesSettings.isApplied(LocketPatchFeature.BULK_SAVE_MOMENTS)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.BULK_SAVE_MOMENTS);
            if (bulkActive) {
                String payload = raw.substring(TAG_MOMENTS.length());
                if (!payload.isEmpty()) {
                    LocketBulkSaveManager.onMomentsChunkFromJs(payload);
                }
            }
            return true;
        }
        if (raw.startsWith(TAG_DELETED_MOMENT)) {
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.ANTI_UNSEND)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.ANTI_UNSEND)
                    && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.ANTI_UNSEND_KEEP_LOCKETS)) {
                String uid = raw.substring(TAG_DELETED_MOMENT.length()).trim();
                if (!uid.isEmpty()) {
                    LocketDeletedMomentsStore.recordDeletedUid(uid);
                }
            }
            return true;
        }
        if (raw.startsWith(TAG_OPEN)) {
            String target = raw.substring(TAG_OPEN.length()).trim();
            if ("caption".equals(target)) {
                if (LocketPatchesSettings.isApplied(LocketPatchFeature.UNLOCK_OVERLAYS)
                        && LocketPatchesSettings.isActive(LocketPatchFeature.UNLOCK_OVERLAYS)) {
                    postMain(() -> {
                        Activity act = LocketPatchesEntry.getCurrentActivity();
                        if (act == null) {
                            act = LocketLifecycle.getResumedActivity();
                        }
                        if (act != null) {
                            final Activity targetAct = act;
                            LocketCustomCaptionsDialog.show(targetAct, () -> {
                                if (LocketCaptionPresets.wasLastPushLive()) {
                                    Toast.makeText(
                                            targetAct,
                                            "Applied live",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                } else {
                                    LocketPatchesSettings.markPendingRestart();
                                    Toast.makeText(
                                            targetAct,
                                            "Saved \u2014 restart Locket to see new custom captions",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            });
                        }
                    });
                }
            } else if ("weather".equals(target)) {
                if (LocketPatchesSettings.isApplied(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)
                        && !LocketPatchesSettings.isPaused()) {
                    postMain(() -> {
                        Activity act = LocketPatchesEntry.getCurrentActivity();
                        if (act == null) {
                            act = LocketLifecycle.getResumedActivity();
                        }
                        if (act != null) {
                            LocketOverlaySpooferDialog.show(act);
                        }
                    });
                }
            } else if ("music".equals(target)) {
                if (LocketPatchesSettings.isApplied(LocketPatchFeature.MUSIC_CAPTION_SPOOFER)
                        && !LocketPatchesSettings.isPaused()) {
                    postMain(() -> {
                        Activity act = LocketPatchesEntry.getCurrentActivity();
                        if (act == null) {
                            act = LocketLifecycle.getResumedActivity();
                        }
                        if (act != null) {
                            LocketMusicSpooferDialog.show(act);
                        }
                    });
                }
            } else if ("history_filter".equals(target)) {
                if (LocketPatchesSettings.isApplied(LocketPatchFeature.HISTORY_SEARCH_FILTER)
                        && LocketPatchesSettings.isActive(LocketPatchFeature.HISTORY_SEARCH_FILTER)) {
                    postMain(() -> {
                        Activity act = LocketPatchesEntry.getCurrentActivity();
                        if (act == null) {
                            act = LocketLifecycle.getResumedActivity();
                        }
                        if (act != null) {
                            LocketHistoryFilterDialog.show(act);
                        }
                    });
                }
            } else if ("bookmarks".equals(target)) {
                if (LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)
                        && LocketPatchesSettings.isActive(LocketPatchFeature.BOOKMARKS_VAULT)) {
                    postMain(() -> {
                        Activity act = LocketPatchesEntry.getCurrentActivity();
                        if (act == null) {
                            act = LocketLifecycle.getResumedActivity();
                        }
                        if (act != null) {
                            LocketBookmarksDialog.show(act);
                        }
                    });
                }
            } else if ("bookmarks_mode".equals(target)) {
                if (LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)
                        && LocketPatchesSettings.isActive(LocketPatchFeature.BOOKMARKS_VAULT)) {
                    Context ctx = resolveAppContext();
                    if (ctx == null) {
                        ctx = LocketPatchesSettings.getAppContext();
                    }
                    LocketHistoryFilterDialog.toggleBookmarksFeedMode(ctx);
                    final String msg = LocketHistoryFilterDialog.isBookmarksModeActive()
                            ? "Bookmarks feed"
                            : "Showing all History";
                    postMain(() -> showAppToast(msg));
                }
            } else if ("clear_bookmarks".equals(target)) {
                if (LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)
                        && LocketPatchesSettings.isActive(LocketPatchFeature.BOOKMARKS_VAULT)) {
                    Context ctx = resolveAppContext();
                    if (ctx == null) {
                        ctx = LocketPatchesSettings.getAppContext();
                    }
                    LocketHistoryFilterDialog.clearBookmarksMode(ctx);
                }
            } else if ("clear_search".equals(target)) {
                if (LocketPatchesSettings.isApplied(LocketPatchFeature.HISTORY_SEARCH_FILTER)
                        && LocketPatchesSettings.isActive(LocketPatchFeature.HISTORY_SEARCH_FILTER)) {
                    Context ctx = resolveAppContext();
                    if (ctx == null) {
                        ctx = LocketPatchesSettings.getAppContext();
                    }
                    LocketHistoryFilterDialog.clearSearchMode(ctx);
                }
            } else if (target.startsWith("vip_confirm:")) {
                boolean vipRouteActive = (LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)
                        && LocketPatchesSettings.isActive(LocketPatchFeature.BOOKMARKS_VAULT))
                        || (LocketPatchesSettings.isApplied(LocketPatchFeature.BULK_SAVE_MOMENTS)
                        && LocketPatchesSettings.isActive(LocketPatchFeature.BULK_SAVE_MOMENTS));
                if (vipRouteActive) {
                    final String uid = LocketVipStore.sanitizeVipUid(target.substring("vip_confirm:".length()));
                    if (uid != null) {
                        postMain(() -> {
                            Activity act = LocketPatchesEntry.getCurrentActivity();
                            if (act == null) {
                                act = LocketLifecycle.getResumedActivity();
                            }
                            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                                showVipConfirmDialog(act, uid);
                            }
                        });
                    }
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
        if (raw.startsWith(TAG_DRAFT)) {
            if (!LocketPatchesSettings.isApplied(LocketPatchFeature.MOMENT_DRAFTS)
                    || !LocketPatchesSettings.isActive(LocketPatchFeature.MOMENT_DRAFTS)) {
                return true;
            }
            String payload = raw.substring(TAG_DRAFT.length()).trim();
            if (!payload.isEmpty()) {
                handleDraftBridgePayload(payload);
            }
            return true;
        }
        if (raw.startsWith(TAG_RECIPIENTS)) {
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.REMEMBER_RECIPIENTS)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.REMEMBER_RECIPIENTS)) {
                String payload = raw.substring(TAG_RECIPIENTS.length()).trim();
                if (!payload.isEmpty()) {
                    Context ctx = resolveAppContext();
                    if (ctx == null) {
                        ctx = LocketPatchesSettings.getAppContext();
                    }
                    LocketRecipientStore.recordLastRecipients(ctx, payload);
                }
            }
            return true;
        }
        if (raw.startsWith(TAG_CONFIRM)) {
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.CONFIRM_BEFORE_SEND)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.CONFIRM_BEFORE_SEND)) {
                String scope = raw.substring(TAG_CONFIRM.length()).trim();
                final String msg = "all".equals(scope)
                        ? "Tap Send again to send to Everyone"
                        : "Tap Send again to confirm send";
                postMain(() -> showAppToast(msg));
            }
            return true;
        }
        if (raw.startsWith(TAG_BOOKMARK)) {
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.BOOKMARKS_VAULT)) {
                String payload = raw.substring(TAG_BOOKMARK.length()).trim();
                if (!payload.isEmpty()) {
                    Context ctx = resolveAppContext();
                    if (ctx == null) {
                        ctx = LocketPatchesSettings.getAppContext();
                    }
                    LocketBookmarksStore.toggleBookmark(ctx, payload);
                }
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
            LocketJsChannel.attachModule(volumeModule);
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
        if (!VOLUME_MODE_ZOOM_STOPS.equals(mode) && !VOLUME_MODE_ZOOM_SMOOTH.equals(mode)) {
            return KEY_RESULT_STOCK;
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
            try {
                Looper looper = Looper.getMainLooper();
                if (looper == null) {
                    return null;
                }
                h = new Handler(looper);
                mainHandler = h;
            } catch (RuntimeException ignored) {
                return null;
            }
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

    private static void handleDraftBridgePayload(final String payload) {
        if (payload.startsWith("sent:")) {
            if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.DRAFTS_AUTO_DELETE_ON_SEND)) {
                String sentId = payload.substring("sent:".length()).trim();
                if (!sentId.isEmpty()) {
                    LocketDraftStore.deleteDraftAsync(sentId, LocketGridDrawable::refreshAll);
                }
            }
            return;
        }
        String action = "save";
        String deleteId = "";
        try {
            JSONObject obj = new JSONObject(payload);
            String parsedAction = obj.optString("action", "save");
            if (parsedAction != null && !parsedAction.trim().isEmpty()) {
                action = parsedAction.trim();
            }
            if ("delete".equals(action)) {
                String parsedId = obj.optString("id", "");
                deleteId = parsedId == null ? "" : parsedId.trim();
            }
        } catch (JSONException ex) {
            LocketPatchesLogger.warn("Drafts", "Invalid draft bridge payload: " + ex.getMessage());
            postMain(() -> showAppToast("Failed to save draft"));
            return;
        }
        if ("delete".equals(action)) {
            if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.DRAFTS_AUTO_DELETE_ON_SEND)
                    && !deleteId.isEmpty()) {
                LocketDraftStore.deleteDraftAsync(deleteId, LocketGridDrawable::refreshAll);
            }
            return;
        }
        Context appCtx = resolveAppContext();
        if (appCtx == null) {
            appCtx = LocketPatchesSettings.getAppContext();
        }
        LocketDraftStore.saveFromBridgeJson(
                appCtx,
                payload,
                () -> {
                    postMain(() -> showAppToast("Saved to drafts"));
                    LocketGridDrawable.refreshAll();
                },
                () -> postMain(() -> showAppToast("Failed to save draft"))
        );
    }

    private static void showAppToast(String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        Context ctx = LocketPatchesSettings.getAppContext();
        if (ctx == null) {
            ctx = resolveAppContext();
        }
        if (ctx == null) {
            Activity act = LocketPatchesEntry.getCurrentActivity();
            if (act != null) {
                ctx = act.getApplicationContext();
            }
        }
        if (ctx == null) {
            return;
        }
        try {
            Context appCtx = ctx.getApplicationContext();
            Toast.makeText(appCtx != null ? appCtx : ctx, message, Toast.LENGTH_SHORT).show();
        } catch (RuntimeException ignored) {
        }
    }

    private static void showVipConfirmDialog(final Activity act, final String uid) {
        if (act == null || uid == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        LocketVipStore.init(act);
        LocketFriendMuteStore.init(act);
        String resolved = LocketFriendMuteStore.resolveDisplayName(act, uid);
        final String displayName = (resolved != null && !resolved.trim().isEmpty())
                ? resolved.trim()
                : (uid.length() > 16 ? uid.substring(0, 16) + "\u2026" : uid);
        final boolean currentlyVip = LocketVipStore.isVip(uid);
        String title = currentlyVip
                ? ("Remove " + displayName + " from VIP?")
                : ("Add " + displayName + " to VIP?");
        String message = currentlyVip
                ? (displayName + " is currently in your VIP Friends list. Confirm to remove them.")
                : (displayName + " will be added to your VIP Friends list for instant VIP access and auto-archiving.");
        LocketSheetComponents ui = new LocketSheetComponents(new LocketTheme(act));
        ui.showConfirmSheet(
                act,
                title,
                message,
                "Confirm",
                currentlyVip,
                "Cancel",
                () -> {
                    boolean nextVip = !currentlyVip;
                    LocketVipStore.setVip(act, uid, nextVip);
                    try {
                        Toast.makeText(
                                act,
                                nextVip ? ("Added " + displayName + " to VIP")
                                        : ("Removed " + displayName + " from VIP"),
                                Toast.LENGTH_SHORT
                        ).show();
                    } catch (RuntimeException ignored) {
                    }
                }
        );
    }

    private static Context resolveAppContext() {
        return LocketJsChannel.resolveAppContext();
    }

    private static void emitVolumeKeyEvent(Object volumeModule, String type, String key, double value) {
        LocketJsChannel.emit(volumeModule, type, key, value);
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
