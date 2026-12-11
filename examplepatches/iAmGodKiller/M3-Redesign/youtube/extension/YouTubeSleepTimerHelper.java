package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/**
 * Adds a quick-access Sleep timer button directly onto YouTube's video player overlay.
 *
 * Works across three environments seamlessly:
 * 1. Official Morphe modern Exploder UI (integrates natively with Morphe's PlayerOverlayButton
 *    so spacing, background opacity, ripple, shadow, and chapter-title margins stay in sync).
 * 2. Official Morphe legacy player controls (claims an AddOnApi legacy slot if "Restore old
 *    player buttons" is enabled).
 * 3. Standalone stock YouTube without official Morphe (anchors cleanly beside fullscreen_button).
 *
 * Opening YouTube's native Sleep timer directly:
 * - Strategy 1 (0ms direct launch): Executes the captured YouTube Elements tap handler (or
 *   CommandRouter Command) for {@code sleep_timer_sheet_content} directly — no Settings flyout
 *   ever opens.
 * - Strategy 2 (cold first-tap capture): Opens YouTube's Settings flyout invisibly (handling
 *   both portrait {@code BottomSheetDialog} and landscape {@code PopupWindow}), intercepts the
 *   native Elements tap handler for {@code sleep_timer_sheet_content} (or navigates via the
 *   Additional settings submenu handler, field 469660771) as soon as it is instantiated, invokes
 *   it directly, caches it for instant 0ms subsequent taps, and dismisses any leftover Settings
 *   flyout so only YouTube's native Sleep timer sheet appears.
 * - Strategy 3 (classic/non-Elements fallback): Scans visible menu rows via standard Android
 *   {@code createAccessibilityNodeInfo()}, {@code AccessibilityNodeProvider}, {@code findViewsWithText()},
 *   and mounted Drawable text inspection.
 */
@SuppressWarnings("unused")
public final class YouTubeSleepTimerHelper {

    private static final String DRAWABLE_NAME = "morphe_yt_sleep_timer_button";
    private static final String ADDON_BUTTON_SLOT_PREFIX = "morphe_addon_button_";

    // Verified from YouTube Elements protobufs (language-independent).
    private static final byte[] SLEEP_TIMER_SHEET_TOKEN =
            "sleep_timer_sheet_content".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] SLEEP_TIMER_GENERIC_TOKEN =
            "sleep_timer".getBytes(StandardCharsets.US_ASCII);
    // Protobuf tag for field 469660771 wire type 2 (Additional settings submenu command in 21.x).
    private static final byte[] ADDITIONAL_SETTINGS_FIELD_TAG = new byte[]{
            (byte) 0x9A, (byte) 0xC6, (byte) 0xCE, (byte) 0xFF, 0x0D
    };
    private static final byte[] ADDITIONAL_SETTINGS_TOKEN =
            "additional_settings".getBytes(StandardCharsets.US_ASCII);

    private static final String[] FALLBACK_SLEEP_TIMER_RES_NAMES = {
            "sleep_timer_content_title",
            "sleep_timer_notification_channel_name",
            "sleep_timer",
            "sleep_timer_title",
            "sleep_timer_menu_title",
            "sleep_timer_label",
            "sleep_timer_sheet_title",
            "overflow_sleep_timer",
            "player_overflow_sleep_timer"
    };

    private static final String[] FALLBACK_ADDITIONAL_SETTINGS_RES_NAMES = {
            "additional_settings",
            "additional_settings_title",
            "settings_additional_settings",
            "more_settings",
            "overflow_additional_settings",
            "overflow_more_settings",
            "player_overflow_additional_settings",
            "player_additional_settings"
    };

    private static final String[] OVERFLOW_BUTTON_ID_NAMES = {
            "player_overflow_button",
            "settings_button",
            "player_settings_button",
            "overflow_button"
    };

    private static final String[] FALLBACK_SLEEP_TIMER_LABELS = {
            "sleep timer",
            "temporizador de apagado",
            "minuteur de mise en veille",
            "sleep-timer",
            "schlaftimer",
            "timer de suspensão",
            "temporizador",
            "स्लीप टाइमर",
            "スリープ タイマー",
            "スリープタイマー",
            "취침 타이머",
            "таймер сна",
            "timer di spegnimento",
            "timer tidur",
            "uyku zamanlayıcısı",
            "مؤقت النوم",
            "wyłącznik czasowy",
            "slaaptimer",
            "hẹn giờ ngủ",
            "ตัวตั้งเวลาปิด",
            "睡眠定时器",
            "睡眠計時器"
    };

    private static final String[] FALLBACK_ADDITIONAL_SETTINGS_LABELS = {
            "additional settings",
            "more settings",
            "configuración adicional",
            "ajustes adicionales",
            "paramètres supplémentaires",
            "weitere einstellungen",
            "configurações adicionais",
            "अतिरिक्त सेटिंग",
            "その他の設定",
            "추가 설정",
            "дополнительные настройки",
            "altre impostazioni",
            "setelan tambahan",
            "ek ayarlar",
            "إعدادات إضافية",
            "dodatkowe ustawienia",
            "aanvullende instellingen",
            "cài đặt bổ sung",
            "การตั้งค่าเพิ่มเติม",
            "其他设置",
            "其他設定"
    };

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final int STATE_IDLE = 0;
    private static final int STATE_LOOKING_FOR_SLEEP_OR_MORE = 1;
    private static final int STATE_LOOKING_FOR_SLEEP_IN_SUBMENU = 2;
    private static final int STATE_WAITING_FOR_SLEEP_SHEET = 3;

    private static final long NAV_POLL_INTERVAL_MS = 35L;
    private static final long NAV_HARD_TIMEOUT_MS = 850L;
    private static final long ADDITIONAL_SETTINGS_DELAY_MS = 75L;
    private static final long SLEEP_SHEET_SETTLE_DELAY_MS = 140L;
    private static final long DIRECT_EXEC_VERIFY_DELAY_MS = 240L;
    private static final long COMMAND_CAPTURE_WINDOW_MS = 700L;

    private static final WeakHashMap<View, Boolean> hookedSourceButtons = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> hookedLegacyContainers = new WeakHashMap<>();
    private static final WeakHashMap<ImageView, Boolean> trackedOverlayButtons = new WeakHashMap<>();

    private static volatile boolean patchEnabled = false;
    private static volatile boolean lifecycleRegistered = false;
    private static volatile boolean addOnRegistered = false;
    private static volatile boolean stringsResolved = false;

    private static volatile WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<View> lastPlayerSourceButtonRef = new WeakReference<>(null);
    private static volatile WeakReference<View> lastClickedButtonRef = new WeakReference<>(null);

    // Localized label sets (all lowercase, trimmed) resolved from YouTube's own Resources.
    private static final List<String> sleepTimerLabels = new ArrayList<>();
    private static final List<String> additionalSettingsLabels = new ArrayList<>();
    private static String primarySleepTimerContentDesc = "Sleep timer";

    // Cached ElementsTapHandler reflection handles & captured Sleep timer tap handler (Strategy 1A).
    private static volatile Class<?> cachedTapHandlerClass = null;
    private static volatile Method cachedTapInvokeMethod = null;
    private static volatile Field cachedCommandHolderField = null;
    private static volatile Method cachedCommandHolderGetter = null;
    private static volatile boolean cachedCommandFieldIsDirect = false;
    private static volatile Object cachedSleepTimerTapHandler = null;

    // Cached CommandRouter command & router (Strategy 1B).
    private static volatile boolean captureNextSleepTimerCommand = false;
    private static volatile Object cachedSleepTimerCommand = null;
    private static volatile WeakReference<Object> cachedCommandRouterRef = new WeakReference<>(null);
    private static volatile Method cachedRouterExecuteMethod = null;
    private static volatile Method cachedProtoToByteArrayMethod = null;

    // Auto-navigation state machine (volatile navState so Litho background threads see it immediately).
    private static volatile int navState = STATE_IDLE;
    private static long navStartMs = 0L;
    private static int navPollCount = 0;
    private static boolean additionalSettingsTriggered = false;
    private static boolean sleepTimerTriggered = false;
    private static boolean scrolledSheetOnce = false;
    private static long sleepActionTriggeredAtMs = 0L;
    private static WeakReference<Object> capturedAdditionalSettingsHandlerRef = new WeakReference<>(null);
    private static WeakReference<View> clickedSleepRowRef = new WeakReference<>(null);

    // Observed flyout dialogs & popup windows (portrait Dialog + landscape PopupWindow).
    private static WeakReference<Dialog> lastBottomSheetDialogRef = new WeakReference<>(null);
    private static WeakReference<PopupWindow> lastPopupWindowRef = new WeakReference<>(null);
    private static volatile long lastFlyoutEventMs = 0L;

    // Cloak state so the intermediate Settings flyout does not flash during cold capture.
    private static WeakReference<Dialog> cloakedDialogRef = new WeakReference<>(null);
    private static WeakReference<PopupWindow> cloakedPopupRef = new WeakReference<>(null);
    private static float savedDimAmount = -1f;
    private static Runnable activePollRunnable = null;
    private static Runnable activeTimeoutRunnable = null;
    private static Runnable activeAdditionalSettingsRunnable = null;
    private static Runnable activeSettleRunnable = null;
    private static Runnable activeCaptureDisarmRunnable = null;

    private YouTubeSleepTimerHelper() {
    }

    // -------------------------------------------------------------------------
    // Patch entry points
    // -------------------------------------------------------------------------

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle).
     */
    public static void onSleepTimerPatchEnabled(Activity activity) {
        patchEnabled = true;
        if (activity == null) {
            return;
        }
        currentActivityRef = new WeakReference<>(activity);
        resolveLocalizedLabelsOnce(activity);
        registerLifecycleOnce(activity);
        Logger.printDebug(() -> "SleepTimer enabled=" + YouTubeAddonSettings.SLEEP_TIMER_ENABLED.get());
    }

    private static boolean isActive() {
        return patchEnabled && YouTubeAddonSettings.SLEEP_TIMER_ENABLED.get();
    }

    static boolean isAutomationActive() {
        return navState != STATE_IDLE;
    }

    private static boolean shouldShowButtonForView(@Nullable View view) {
        if (!isActive()) {
            return false;
        }
        boolean isLandscape = false;
        if (view != null && view.getResources() != null) {
            isLandscape = view.getResources().getConfiguration().orientation
                    == Configuration.ORIENTATION_LANDSCAPE;
        }
        return isLandscape
                ? YouTubeAddonSettings.SLEEP_TIMER_SHOW_FULLSCREEN.get()
                : YouTubeAddonSettings.SLEEP_TIMER_SHOW_INLINE.get();
    }

    /**
     * Live-updates sleep timer player button visibility when settings change in Morphe Settings.
     */
    public static void refreshFromSettings() {
        MAIN_HANDLER.post(() -> {
            if (!isActive()) {
                cancelPendingNavigation(true);
            }
            for (ImageView btn : trackedOverlayButtons.keySet()) {
                if (btn == null || !btn.isAttachedToWindow()) {
                    continue;
                }
                boolean show = shouldShowButtonForView(btn);
                btn.setVisibility(show ? View.VISIBLE : View.GONE);
            }
            if (isActive()) {
                View src = lastPlayerSourceButtonRef.get();
                if (src != null && src.isAttachedToWindow() && !hookedSourceButtons.containsKey(src)) {
                    onFullscreenButtonLoaded(src);
                }
            }
        });
    }

    /**
     * Optional hook in official Morphe's AddOnManager.registerAddOns().
     */
    public static void registerMorpheAddOn() {
        patchEnabled = true;
        if (addOnRegistered) {
            return;
        }
        addOnRegistered = true;
        try {
            Class<?> addOnApi = Class.forName("app.morphe.extension.youtube.addon.AddOnApi");
            Method addOverlayListener = addOnApi.getMethod(
                    "addPlayerOverlayButtonsListener",
                    Consumer.class
            );
            Consumer<View> overlayConsumer = YouTubeSleepTimerHelper::onFullscreenButtonLoaded;
            addOverlayListener.invoke(null, overlayConsumer);

            Method addLegacyListener = addOnApi.getMethod(
                    "addLegacyPlayerControlsListener",
                    Consumer.class
            );
            Consumer<View> legacyConsumer = YouTubeSleepTimerHelper::onLegacyControlsLoaded;
            addLegacyListener.invoke(null, legacyConsumer);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "Morphe AddOnApi not present; using standalone player hook: " + e.getMessage());
        }
    }

    /**
     * Hooked when YouTube's Exploder UI resolves @id/fullscreen_button, and also invoked
     * via Morphe's AddOnApi.addPlayerOverlayButtonsListener when official Morphe is present.
     */
    public static void onFullscreenButtonLoaded(@Nullable View sourceButton) {
        if (!patchEnabled || sourceButton == null) {
            return;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            final View btn = sourceButton;
            MAIN_HANDLER.post(() -> onFullscreenButtonLoaded(btn));
            return;
        }
        lastPlayerSourceButtonRef = new WeakReference<>(sourceButton);
        if (!isActive()) {
            return;
        }
        try {
            if (isMorpheLegacyButtonsForced()) {
                return;
            }
            if (hookedSourceButtons.containsKey(sourceButton)) {
                return;
            }
            hookedSourceButtons.put(sourceButton, Boolean.TRUE);
            resolveLocalizedLabelsOnce(sourceButton.getContext());

            if (tryAddViaMorphePlayerOverlayButton(sourceButton)) {
                return;
            }
            attachStandaloneOverlayButton(sourceButton);
        } catch (RuntimeException e) {
            Logger.printException(() -> "Failed attaching sleep timer button to player overlay", e);
        }
    }

    /**
     * Hooked right before every return-object in BaseBottomSheetDialogFragment.onCreateDialog(Bundle).
     */
    public static void onBottomSheetDialogCreated(@Nullable Dialog dialog) {
        if (!isActive() || dialog == null) {
            return;
        }
        lastBottomSheetDialogRef = new WeakReference<>(dialog);
        lastFlyoutEventMs = SystemClock.uptimeMillis();

        int state = navState;
        if (state == STATE_IDLE) {
            return;
        }
        if (state == STATE_WAITING_FOR_SLEEP_SHEET) {
            // Brand-new Dialog opened for the Sleep timer sheet!
            MAIN_HANDLER.post(() -> onSleepSheetOpened(dialog, null));
            return;
        }

        // Settings or Additional settings dialog just opened during cold capture:
        // cloak it while we immediately intercept and trigger the Sleep timer handler.
        cloakDialog(dialog);
        scheduleSheetPoll(dialog, null);
    }

    /**
     * Hooked right before PopupWindow.setOnDismissListener(...) for landscape / tablet flyouts.
     */
    public static void onPopupWindowFlyoutCreated(@Nullable PopupWindow popupWindow) {
        if (!isActive() || popupWindow == null) {
            return;
        }
        lastPopupWindowRef = new WeakReference<>(popupWindow);
        lastFlyoutEventMs = SystemClock.uptimeMillis();

        int state = navState;
        if (state == STATE_IDLE) {
            return;
        }
        if (state == STATE_WAITING_FOR_SLEEP_SHEET) {
            MAIN_HANDLER.post(() -> onSleepSheetOpened(null, popupWindow));
            return;
        }

        cloakPopupWindow(popupWindow);
        // YouTube may call setContentView right after setOnDismissListener on the same frame.
        MAIN_HANDLER.post(() -> {
            if (navState == STATE_LOOKING_FOR_SLEEP_OR_MORE || navState == STATE_LOOKING_FOR_SLEEP_IN_SUBMENU) {
                cloakPopupWindow(popupWindow);
                scheduleSheetPoll(null, popupWindow);
            }
        });
    }

    /**
     * Hooked at the end of YouTube's ElementsTapHandler constructor.
     * Strictly O(1) zero-overhead no-op unless we are actively capturing the Sleep timer handler.
     */
    public static void onElementsTapHandlerCreated(@Nullable Object tapHandler) {
        if (!isActive()) {
            return;
        }
        int state = navState;
        if (state == STATE_IDLE
                || state == STATE_WAITING_FOR_SLEEP_SHEET
                || tapHandler == null) {
            return;
        }
        try {
            byte[] cmdBytes = extractTapHandlerCommandBytes(tapHandler);
            if (cmdBytes == null || cmdBytes.length == 0) {
                return;
            }
            if (isSleepTimerCommandBytes(cmdBytes)) {
                cachedSleepTimerTapHandler = tapHandler;
                MAIN_HANDLER.post(() -> triggerSleepTimerTapHandlerOnMain(tapHandler));
                return;
            }
            if (state == STATE_LOOKING_FOR_SLEEP_OR_MORE && isAdditionalSettingsCommandBytes(cmdBytes)) {
                capturedAdditionalSettingsHandlerRef = new WeakReference<>(tapHandler);
                MAIN_HANDLER.post(YouTubeSleepTimerHelper::scheduleAdditionalSettingsHandlerTrigger);
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed inspecting ElementsTapHandler: " + e.getMessage());
        }
    }

    /**
     * Hooked at index 0 of YouTube's CommandRouter executeCommand(Command, Map).
     * Strictly O(1) no-op unless we are actively capturing the native sleep_timer command.
     */
    public static void onCommandExecuted(
            @Nullable Object router,
            @Nullable Object command,
            @Nullable Map<?, ?> context
    ) {
        if (!isActive() || !captureNextSleepTimerCommand || router == null || command == null) {
            return;
        }
        try {
            byte[] bytes = serializeCommand(command);
            if (bytes == null || !isSleepTimerCommandBytes(bytes)) {
                return;
            }
            Method execMethod = findRouterExecuteMethod(router.getClass(), command.getClass());
            if (execMethod != null) {
                cachedSleepTimerCommand = command;
                cachedCommandRouterRef = new WeakReference<>(router);
                cachedRouterExecuteMethod = execMethod;
                captureNextSleepTimerCommand = false;
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed capturing sleep timer command: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Player overlay button integration (Morphe Exploder, Legacy, and Standalone)
    // -------------------------------------------------------------------------

    private static boolean isMorpheLegacyButtonsForced() {
        try {
            Class<?> legacyClass = Class.forName(
                    "app.morphe.extension.youtube.patches.LegacyPlayerControlsPatch"
            );
            Field field = legacyClass.getField("RESTORE_OLD_PLAYER_BUTTONS");
            return Boolean.TRUE.equals(field.get(null));
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "LegacyPlayerControlsPatch check skipped: " + e.getMessage());
            return false;
        }
    }

    private static boolean tryAddViaMorphePlayerOverlayButton(View sourceButton) {
        try {
            Context ctx = sourceButton.getContext();
            int drawableId = ctx.getResources().getIdentifier(
                    DRAWABLE_NAME, "drawable", ctx.getPackageName()
            );
            if (drawableId == 0) {
                return false;
            }
            Class<?> overlayClass = Class.forName(
                    "app.morphe.extension.youtube.videoplayer.PlayerOverlayButton"
            );
            Method addButton = overlayClass.getMethod(
                    "addButton",
                    View.class,
                    String.class,
                    View.OnClickListener.class,
                    View.OnLongClickListener.class
            );
            View.OnClickListener onClick = YouTubeSleepTimerHelper::onSleepTimerButtonClicked;
            View.OnLongClickListener onLongClick = YouTubeSleepTimerHelper::onSleepTimerButtonLongClicked;
            Object result = addButton.invoke(null, sourceButton, DRAWABLE_NAME, onClick, onLongClick);
            if (result instanceof ImageView button) {
                button.setContentDescription(primarySleepTimerContentDesc);
                trackedOverlayButtons.put(button, Boolean.TRUE);
                final WeakReference<ImageView> btnRef = new WeakReference<>(button);
                button.getViewTreeObserver().addOnPreDrawListener(() -> {
                    ImageView b = btnRef.get();
                    if (b != null && b.isAttachedToWindow() && !shouldShowButtonForView(b)) {
                        if (b.getVisibility() != View.GONE) {
                            b.setVisibility(View.GONE);
                        }
                    }
                    return true;
                });
                if (!shouldShowButtonForView(button)) {
                    button.setVisibility(View.GONE);
                }
                return true;
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "PlayerOverlayButton unavailable; falling back to standalone button: " + e.getMessage());
        }
        return false;
    }

    private static void onLegacyControlsLoaded(@Nullable View controlsView) {
        if (!isActive() || controlsView == null) {
            return;
        }
        try {
            if (!isMorpheLegacyButtonsForced()) {
                return;
            }
            if (hookedLegacyContainers.containsKey(controlsView)) {
                return;
            }
            Context ctx = controlsView.getContext();
            Resources res = ctx.getResources();
            String pkg = ctx.getPackageName();
            resolveLocalizedLabelsOnce(ctx);

            for (int slot = 1; slot <= 4; slot++) {
                int slotId = res.getIdentifier(ADDON_BUTTON_SLOT_PREFIX + slot, "id", pkg);
                if (slotId == 0) {
                    continue;
                }
                View slotView = controlsView.findViewById(slotId);
                if (slotView instanceof ImageView imageView && slotView.getTag(slotId) == null) {
                    slotView.setTag(slotId, "m3_sleep_timer");
                    hookedLegacyContainers.put(controlsView, Boolean.TRUE);
                    lastPlayerSourceButtonRef = new WeakReference<>(controlsView);
                    trackedOverlayButtons.put(imageView, Boolean.TRUE);
                    applySleepTimerIcon(imageView);
                    imageView.setContentDescription(primarySleepTimerContentDesc);
                    imageView.setVisibility(shouldShowButtonForView(imageView) ? View.VISIBLE : View.GONE);
                    imageView.setOnClickListener(v -> {
                        pulseButton(v);
                        onSleepTimerButtonClicked(v);
                    });
                    imageView.setOnLongClickListener(v -> {
                        pulseButton(v);
                        return onSleepTimerButtonLongClicked(v);
                    });
                    return;
                }
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed binding legacy sleep timer slot: " + e.getMessage());
        }
    }

    /**
     * Standalone fallback when official Morphe's PlayerOverlayButton is not present in the APK.
     * Anchors the button cleanly to the left of fullscreen_button (or mute_toggle_button) and
     * mirrors background, ripple, alpha, visibility, and chapter title end-margin.
     */
    private static void attachStandaloneOverlayButton(final View sourceButton) {
        if (!(sourceButton.getParent() instanceof ViewGroup parent)) {
            return;
        }
        final Context ctx = sourceButton.getContext();
        final ImageView button = new ImageView(ctx);
        button.setId(View.generateViewId());
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        button.setContentDescription(primarySleepTimerContentDesc);
        applySleepTimerIcon(button);
        trackedOverlayButtons.put(button, Boolean.TRUE);

        button.setOnClickListener(v -> {
            pulseButton(v);
            onSleepTimerButtonClicked(v);
        });
        button.setOnLongClickListener(v -> {
            pulseButton(v);
            return onSleepTimerButtonLongClicked(v);
        });

        parent.addView(button);

        final Resources res = ctx.getResources();
        final String pkg = ctx.getPackageName();
        final int muteButtonId = res.getIdentifier("mute_toggle_button", "id", pkg);
        final int chapterContainerId = res.getIdentifier("time_bar_chapter_title_container", "id", pkg);
        final int chapterTitleId = res.getIdentifier("time_bar_chapter_title", "id", pkg);

        final WeakReference<View> sourceRef = new WeakReference<>(sourceButton);
        final WeakReference<ImageView> buttonRef = new WeakReference<>(button);

        button.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Nullable
            private Drawable.ConstantState lastBgState = null;
            private WeakReference<View> chapterContainerRef = new WeakReference<>(null);
            private int lastReservedMargin = -1;

            @Override
            public boolean onPreDraw() {
                View src = sourceRef.get();
                ImageView btn = buttonRef.get();
                if (src == null || btn == null || !src.isAttachedToWindow()) {
                    return true;
                }
                try {
                    if (!shouldShowButtonForView(btn)) {
                        if (btn.getVisibility() != View.GONE) {
                            btn.setVisibility(View.GONE);
                        }
                        return true;
                    }
                    int w = src.getWidth();
                    int h = src.getHeight();
                    if (w <= 0 || h <= 0) {
                        return true;
                    }
                    ViewGroup.LayoutParams lp = btn.getLayoutParams();
                    if (lp != null && (lp.width != w || lp.height != h)) {
                        lp.width = w;
                        lp.height = h;
                        btn.setLayoutParams(lp);
                    }

                    View muteBtn = null;
                    if (muteButtonId != 0 && src.getParent() instanceof ViewGroup vg) {
                        View m = vg.findViewById(muteButtonId);
                        if (m != null && m.getVisibility() == View.VISIBLE && m.getWidth() > 0) {
                            muteBtn = m;
                        }
                    }

                    float spacingScale = (muteBtn != null)
                            ? (res.getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE ? 0.90f : 0.85f)
                            : 1.0f;
                    float anchorX = (muteBtn != null) ? muteBtn.getX() : src.getX();
                    float targetX = Math.round(anchorX - w * spacingScale);
                    if (btn.getX() != targetX) {
                        btn.setX(targetX);
                    }
                    float targetY = src.getY();
                    if (btn.getY() != targetY) {
                        btn.setY(targetY);
                    }

                    Drawable srcBg = src.getBackground();
                    Drawable.ConstantState cs = (srcBg != null) ? srcBg.getConstantState() : null;
                    if (cs != lastBgState) {
                        btn.setBackground(cs != null ? cs.newDrawable().mutate() : srcBg);
                        lastBgState = cs;
                    }

                    float srcAlpha = src.getAlpha();
                    if (btn.getAlpha() != srcAlpha) {
                        btn.setAlpha(srcAlpha);
                    }
                    int srcVis = src.getVisibility();
                    if (btn.getVisibility() != srcVis) {
                        btn.setVisibility(srcVis);
                    }

                    // Keep chapter title clear of our button.
                    if (chapterContainerId != 0) {
                        View chapterContainer = chapterContainerRef.get();
                        if (chapterContainer == null || !chapterContainer.isAttachedToWindow()) {
                            chapterContainer = findAncestorDescendantById(src, chapterContainerId);
                            chapterContainerRef = new WeakReference<>(chapterContainer);
                            lastReservedMargin = -1;
                        }
                        if (chapterContainer != null) {
                            if (chapterTitleId != 0) {
                                View titleView = chapterContainer.findViewById(chapterTitleId);
                                if (titleView instanceof TextView tv && tv.getMaxWidth() != Integer.MAX_VALUE) {
                                    tv.setMaxWidth(Integer.MAX_VALUE);
                                }
                            }
                            int slots = (muteBtn != null) ? 2 : 1;
                            int reserved = Math.round(slots * spacingScale * w);
                            if (lastReservedMargin != reserved
                                    && chapterContainer.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp) {
                                lastReservedMargin = reserved;
                                if (mlp.getMarginEnd() < reserved) {
                                    mlp.setMarginEnd(reserved);
                                    chapterContainer.setLayoutParams(mlp);
                                }
                            }
                        }
                    }
                } catch (RuntimeException e) {
                    Logger.printDebug(() -> "Standalone sleep timer preDraw sync error: " + e.getMessage());
                }
                return true;
            }
        });
    }

    private static void applySleepTimerIcon(ImageView imageView) {
        Context ctx = imageView.getContext();
        int drawableId = ctx.getResources().getIdentifier(
                DRAWABLE_NAME, "drawable", ctx.getPackageName()
        );
        if (drawableId != 0) {
            imageView.setImageResource(drawableId);
        } else {
            imageView.setImageDrawable(new SleepTimerIconDrawable(ctx.getResources().getDisplayMetrics().density));
        }
    }

    private static void pulseButton(View view) {
        try {
            view.animate().cancel();
            view.setScaleX(0.88f);
            view.setScaleY(0.88f);
            view.animate().scaleX(1f).scaleY(1f).setDuration(140L).start();
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed pulsing sleep timer button: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Click handling: Strategy 1 (0ms direct Elements/CommandRouter) + Strategy 2/3 (seamless capture)
    // -------------------------------------------------------------------------

    private static void onSleepTimerButtonClicked(View buttonView) {
        if (!isActive()) {
            return;
        }
        try {
            if (buttonView != null) {
                if (YouTubeAddonSettings.SLEEP_TIMER_HAPTIC.get()) {
                    buttonView.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                }
                lastClickedButtonRef = new WeakReference<>(buttonView);
                resolveLocalizedLabelsOnce(buttonView.getContext());
            }
            if (tryExecuteCachedTapHandler(buttonView)) {
                return;
            }
            if (tryExecuteCachedSleepTimerCommand(buttonView)) {
                return;
            }
            openSleepTimerViaSettingsMenu(buttonView);
        } catch (RuntimeException e) {
            Logger.printException(() -> "Sleep timer button click failed", e);
        }
    }

    private static boolean onSleepTimerButtonLongClicked(View buttonView) {
        if (!isActive()) {
            return false;
        }
        try {
            if (buttonView != null) {
                if (YouTubeAddonSettings.SLEEP_TIMER_HAPTIC.get()) {
                    buttonView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                }
                lastClickedButtonRef = new WeakReference<>(buttonView);
            }
            // Long-press clears caches and recaptures fresh from YouTube's Settings sheet.
            cachedSleepTimerTapHandler = null;
            cachedSleepTimerCommand = null;
            openSleepTimerViaSettingsMenu(buttonView);
            return true;
        } catch (RuntimeException e) {
            Logger.printException(() -> "Sleep timer button long-click failed", e);
            return false;
        }
    }

    private static boolean tryExecuteCachedTapHandler(@Nullable View buttonView) {
        Object handler = cachedSleepTimerTapHandler;
        if (handler == null) {
            return false;
        }
        final long beforeEventMs = lastFlyoutEventMs;
        if (!invokeElementsTapHandler(handler, buttonView)) {
            cachedSleepTimerTapHandler = null;
            return false;
        }
        final WeakReference<View> btnRef = new WeakReference<>(buttonView);
        MAIN_HANDLER.postDelayed(() -> {
            if (didSheetOpenSince(beforeEventMs)) {
                return;
            }
            cachedSleepTimerTapHandler = null;
            if (!tryExecuteCachedSleepTimerCommand(btnRef.get())) {
                openSleepTimerViaSettingsMenu(btnRef.get());
            }
        }, DIRECT_EXEC_VERIFY_DELAY_MS);
        return true;
    }

    private static boolean tryExecuteCachedSleepTimerCommand(@Nullable View buttonView) {
        Object cmd = cachedSleepTimerCommand;
        Object router = cachedCommandRouterRef.get();
        Method execMethod = cachedRouterExecuteMethod;
        if (cmd == null || router == null || execMethod == null) {
            return false;
        }
        try {
            final long beforeEventMs = lastFlyoutEventMs;
            execMethod.invoke(router, cmd, new HashMap<String, Object>());
            final WeakReference<View> btnRef = new WeakReference<>(buttonView);
            MAIN_HANDLER.postDelayed(() -> {
                if (didSheetOpenSince(beforeEventMs)) {
                    return;
                }
                cachedSleepTimerCommand = null;
                openSleepTimerViaSettingsMenu(btnRef.get());
            }, DIRECT_EXEC_VERIFY_DELAY_MS);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "Cached sleep timer command invocation failed: " + e.getMessage());
            cachedSleepTimerCommand = null;
            return false;
        }
    }

    private static boolean didSheetOpenSince(long beforeEventMs) {
        if (lastFlyoutEventMs != beforeEventMs) {
            return true;
        }
        Dialog dlg = lastBottomSheetDialogRef.get();
        if (dlg != null && dlg.isShowing()) {
            return true;
        }
        PopupWindow pw = lastPopupWindowRef.get();
        if (pw != null && pw.isShowing()) {
            return true;
        }
        // Modal sheet / dialog windows take focus away from MainActivity's decor view.
        Activity act = currentActivityRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            Window w = act.getWindow();
            View decor = (w != null) ? w.getDecorView() : null;
            if (decor != null && !decor.hasWindowFocus()) {
                return true;
            }
        }
        return false;
    }

    private static void openSleepTimerViaSettingsMenu(@Nullable View buttonView) {
        cancelPendingNavigation(true);

        View overflowBtn = findPlayerOverflowButton(buttonView);
        if (overflowBtn == null) {
            Context ctx = (buttonView != null) ? buttonView.getContext() : currentActivityRef.get();
            if (ctx != null) {
                Toast.makeText(ctx, primarySleepTimerContentDesc, Toast.LENGTH_SHORT).show();
            }
            return;
        }

        navState = STATE_LOOKING_FOR_SLEEP_OR_MORE;
        navStartMs = SystemClock.uptimeMillis();
        navPollCount = 0;
        additionalSettingsTriggered = false;
        sleepTimerTriggered = false;
        scrolledSheetOnce = false;
        sleepActionTriggeredAtMs = 0L;
        capturedAdditionalSettingsHandlerRef = new WeakReference<>(null);
        clickedSleepRowRef = new WeakReference<>(null);

        // Hard failsafe timeout: NEVER leave any dialog or popup cloaked.
        activeTimeoutRunnable = () -> {
            if (navState != STATE_IDLE) {
                finishNavigationAndReveal(cloakedDialogRef.get(), cloakedPopupRef.get());
            }
        };
        MAIN_HANDLER.postDelayed(activeTimeoutRunnable, NAV_HARD_TIMEOUT_MS);

        final long beforeEventMs = lastFlyoutEventMs;
        boolean clicked = overflowBtn.performClick();
        if (!clicked) {
            dispatchSyntheticTap(overflowBtn);
        }

        // Fallback in case YouTube reused an existing Dialog or PopupWindow without recreating it.
        MAIN_HANDLER.postDelayed(() -> {
            if (navState == STATE_IDLE || navState == STATE_WAITING_FOR_SLEEP_SHEET) {
                return;
            }
            if (lastFlyoutEventMs == beforeEventMs) {
                Dialog existingDlg = lastBottomSheetDialogRef.get();
                if (existingDlg != null && existingDlg.isShowing()) {
                    cloakDialog(existingDlg);
                    scheduleSheetPoll(existingDlg, null);
                    return;
                }
                PopupWindow existingPopup = lastPopupWindowRef.get();
                if (existingPopup != null && existingPopup.isShowing()) {
                    cloakPopupWindow(existingPopup);
                    scheduleSheetPoll(null, existingPopup);
                }
            }
        }, 70L);
    }

    // -------------------------------------------------------------------------
    // ElementsTapHandler interception & direct invocation (Strategy 1A & 2)
    // -------------------------------------------------------------------------

    private static void triggerSleepTimerTapHandlerOnMain(Object tapHandler) {
        if (navState == STATE_IDLE || sleepTimerTriggered) {
            return;
        }
        sleepTimerTriggered = true;
        navState = STATE_WAITING_FOR_SLEEP_SHEET;
        sleepActionTriggeredAtMs = SystemClock.uptimeMillis();
        cancelAdditionalSettingsTimer();
        stopActiveSheetPoll();
        armSleepTimerCommandCapture();

        final Dialog oldDialog = cloakedDialogRef.get();
        final PopupWindow oldPopup = cloakedPopupRef.get();
        final long beforeInvokeEventMs = lastFlyoutEventMs;

        boolean invoked = invokeElementsTapHandler(tapHandler, lastClickedButtonRef.get());
        if (!invoked) {
            // Fall back to view-tree click if invocation failed unexpectedly.
            sleepTimerTriggered = false;
            navState = additionalSettingsTriggered
                    ? STATE_LOOKING_FOR_SLEEP_IN_SUBMENU
                    : STATE_LOOKING_FOR_SLEEP_OR_MORE;
            if (oldDialog != null || oldPopup != null) {
                scheduleSheetPoll(oldDialog, oldPopup);
            }
            return;
        }

        scheduleSleepSheetSettleCheck(oldDialog, oldPopup, beforeInvokeEventMs);
    }

    private static void scheduleAdditionalSettingsHandlerTrigger() {
        if (navState != STATE_LOOKING_FOR_SLEEP_OR_MORE
                || sleepTimerTriggered
                || additionalSettingsTriggered
                || activeAdditionalSettingsRunnable != null) {
            return;
        }
        activeAdditionalSettingsRunnable = () -> {
            activeAdditionalSettingsRunnable = null;
            if (navState != STATE_LOOKING_FOR_SLEEP_OR_MORE
                    || sleepTimerTriggered
                    || additionalSettingsTriggered) {
                return;
            }
            Object moreHandler = capturedAdditionalSettingsHandlerRef.get();
            if (moreHandler == null) {
                return;
            }
            additionalSettingsTriggered = true;
            scrolledSheetOnce = false;
            navPollCount = 0;
            navState = STATE_LOOKING_FOR_SLEEP_IN_SUBMENU;
            invokeElementsTapHandler(moreHandler, lastClickedButtonRef.get());
        };
        MAIN_HANDLER.postDelayed(activeAdditionalSettingsRunnable, ADDITIONAL_SETTINGS_DELAY_MS);
    }

    private static void cancelAdditionalSettingsTimer() {
        if (activeAdditionalSettingsRunnable != null) {
            MAIN_HANDLER.removeCallbacks(activeAdditionalSettingsRunnable);
            activeAdditionalSettingsRunnable = null;
        }
    }

    private static void scheduleSleepSheetSettleCheck(
            @Nullable final Dialog oldDialog,
            @Nullable final PopupWindow oldPopup,
            final long beforeEventMs
    ) {
        if (activeSettleRunnable != null) {
            MAIN_HANDLER.removeCallbacks(activeSettleRunnable);
        }
        final WeakReference<Dialog> oldDialogRef = new WeakReference<>(oldDialog);
        final WeakReference<PopupWindow> oldPopupRef = new WeakReference<>(oldPopup);
        activeSettleRunnable = () -> {
            activeSettleRunnable = null;
            if (navState != STATE_WAITING_FOR_SLEEP_SHEET) {
                return;
            }
            Dialog prevDlg = oldDialogRef.get();
            PopupWindow prevPopup = oldPopupRef.get();

            // If a brand-new sheet opened (not our old Settings dialog), dismiss old Settings cleanly.
            Dialog latestDlg = lastBottomSheetDialogRef.get();
            if (latestDlg != null && latestDlg != prevDlg && latestDlg.isShowing()) {
                onSleepSheetOpened(latestDlg, null);
                return;
            }
            PopupWindow latestPopup = lastPopupWindowRef.get();
            if (latestPopup != null && latestPopup != prevPopup && latestPopup.isShowing()) {
                onSleepSheetOpened(null, latestPopup);
                return;
            }

            // If oldDialog is still showing:
            // - If it still has window focus -> YouTube swapped Sleep timer content in-place -> reveal it!
            // - If it lost window focus -> another modal sheet opened on top of it -> dismiss oldDialog quietly!
            if (prevDlg != null && prevDlg.isShowing()) {
                Window w = prevDlg.getWindow();
                View decor = (w != null) ? w.getDecorView() : null;
                boolean stillTopFocused = (decor == null || decor.hasWindowFocus());
                if (stillTopFocused) {
                    finishNavigationAndReveal(prevDlg, null);
                } else {
                    cancelPendingNavigation(false);
                    dismissQuietly(prevDlg);
                    clearCloakedDialogRef(prevDlg);
                }
                return;
            }

            if (prevPopup != null && prevPopup.isShowing()) {
                finishNavigationAndReveal(null, prevPopup);
                return;
            }

            // Old Settings sheet already dismissed itself and the Sleep timer sheet is open.
            cancelPendingNavigation(false);
        };
        MAIN_HANDLER.postDelayed(activeSettleRunnable, SLEEP_SHEET_SETTLE_DELAY_MS);
    }

    private static void onSleepSheetOpened(@Nullable Dialog newDialog, @Nullable PopupWindow newPopup) {
        Dialog oldCloakedDialog = cloakedDialogRef.get();
        PopupWindow oldCloakedPopup = cloakedPopupRef.get();
        cancelPendingNavigation(false);

        if (newDialog != null) {
            revealDialog(newDialog);
        }
        if (newPopup != null) {
            revealPopupWindow(newPopup);
        }

        // Dismiss the old intermediate Settings flyout if it is still lingering behind the new Sleep timer sheet.
        if (oldCloakedDialog != null && oldCloakedDialog != newDialog) {
            if (oldCloakedDialog.isShowing()) {
                dismissQuietly(oldCloakedDialog);
            }
            clearCloakedDialogRef(oldCloakedDialog);
        }
        if (oldCloakedPopup != null && oldCloakedPopup != newPopup) {
            if (oldCloakedPopup.isShowing()) {
                dismissQuietly(oldCloakedPopup);
            }
            clearCloakedPopupRef(oldCloakedPopup);
        }
    }

    private static void ensureTapHandlerReflectionResolved(Class<?> handlerClass) {
        if (cachedTapHandlerClass == handlerClass && cachedTapInvokeMethod != null) {
            return;
        }
        synchronized (YouTubeSleepTimerHelper.class) {
            if (cachedTapHandlerClass == handlerClass && cachedTapInvokeMethod != null) {
                return;
            }
            Method tapMethod = null;
            Field holderField = null;
            Method holderGetter = null;
            boolean directCmdField = false;

            Class<?> cur = handlerClass;
            while (cur != null && cur != Object.class && tapMethod == null) {
                for (Method m : cur.getDeclaredMethods()) {
                    if (m.getReturnType() != void.class) {
                        continue;
                    }
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length == 3
                            && params[0] == View.class
                            && params[2] == MotionEvent.class) {
                        m.setAccessible(true);
                        tapMethod = m;
                        break;
                    }
                }
                cur = cur.getSuperclass();
            }

            cur = handlerClass;
            while (cur != null && cur != Object.class && holderField == null) {
                for (Field f : cur.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) {
                        continue;
                    }
                    Class<?> ft = f.getType();
                    if (ft.isPrimitive() || ft == String.class) {
                        continue;
                    }
                    if (isElementsCommandClass(ft)) {
                        f.setAccessible(true);
                        holderField = f;
                        directCmdField = true;
                        break;
                    }
                    Method getter = findElementsCommandGetter(ft);
                    if (getter != null) {
                        f.setAccessible(true);
                        holderField = f;
                        holderGetter = getter;
                        directCmdField = false;
                        break;
                    }
                }
                cur = cur.getSuperclass();
            }

            cachedTapInvokeMethod = tapMethod;
            cachedCommandHolderField = holderField;
            cachedCommandHolderGetter = holderGetter;
            cachedCommandFieldIsDirect = directCmdField;
            cachedTapHandlerClass = handlerClass;
        }
    }

    private static boolean isElementsCommandClass(Class<?> cls) {
        String name = cls.getName();
        return name.endsWith("CommandOuterClass$Command")
                || name.equals("com.google.protos.youtube.elements.CommandOuterClass$Command");
    }

    @Nullable
    private static Method findElementsCommandGetter(Class<?> holderType) {
        try {
            for (Method m : holderType.getDeclaredMethods()) {
                if (m.getParameterTypes().length == 0
                        && !Modifier.isStatic(m.getModifiers())
                        && isElementsCommandClass(m.getReturnType())) {
                    m.setAccessible(true);
                    return m;
                }
            }
            for (Method m : holderType.getMethods()) {
                if (m.getParameterTypes().length == 0
                        && !Modifier.isStatic(m.getModifiers())
                        && isElementsCommandClass(m.getReturnType())) {
                    m.setAccessible(true);
                    return m;
                }
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed resolving Elements command getter: " + e.getMessage());
        }
        return null;
    }

    @Nullable
    private static byte[] extractTapHandlerCommandBytes(Object tapHandler) {
        try {
            ensureTapHandlerReflectionResolved(tapHandler.getClass());
            Field field = cachedCommandHolderField;
            if (field == null) {
                return null;
            }
            Object holderOrCmd = field.get(tapHandler);
            if (holderOrCmd == null) {
                return null;
            }
            Object commandObj;
            if (cachedCommandFieldIsDirect) {
                commandObj = holderOrCmd;
            } else {
                Method getter = cachedCommandHolderGetter;
                if (getter == null) {
                    return null;
                }
                commandObj = getter.invoke(holderOrCmd);
            }
            if (commandObj == null) {
                return null;
            }
            return serializeCommand(commandObj);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "Failed extracting tap handler command bytes: " + e.getMessage());
            return null;
        }
    }

    private static boolean invokeElementsTapHandler(Object tapHandler, @Nullable View fallbackAnchor) {
        try {
            ensureTapHandlerReflectionResolved(tapHandler.getClass());
            Method tapMethod = cachedTapInvokeMethod;
            if (tapMethod == null) {
                return false;
            }
            try {
                tapMethod.invoke(tapHandler, new Object[]{null, null, null});
                return true;
            } catch (ReflectiveOperationException | RuntimeException firstErr) {
                // Retry with an attached anchor view in case a target YouTube build dereferences view.
                View anchor = (fallbackAnchor != null && fallbackAnchor.isAttachedToWindow())
                        ? fallbackAnchor
                        : lastPlayerSourceButtonRef.get();
                if (anchor != null) {
                    tapMethod.invoke(tapHandler, new Object[]{anchor, null, null});
                    return true;
                }
                return false;
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "Failed invoking ElementsTapHandler: " + e.getMessage());
            return false;
        }
    }

    private static boolean isSleepTimerCommandBytes(byte[] bytes) {
        return containsAsciiBytes(bytes, SLEEP_TIMER_SHEET_TOKEN)
                || containsAsciiBytesIgnoreCase(bytes, SLEEP_TIMER_GENERIC_TOKEN);
    }

    private static boolean isAdditionalSettingsCommandBytes(byte[] bytes) {
        return containsExactBytes(bytes, ADDITIONAL_SETTINGS_FIELD_TAG)
                || containsAsciiBytesIgnoreCase(bytes, ADDITIONAL_SETTINGS_TOKEN);
    }

    // -------------------------------------------------------------------------
    // Dialog & PopupWindow cloaking + clean reveal/dismiss
    // -------------------------------------------------------------------------

    private static void cloakDialog(@Nullable Dialog dialog) {
        if (dialog == null) {
            return;
        }
        try {
            Dialog prev = cloakedDialogRef.get();
            if (prev != null && prev != dialog && prev.isShowing()) {
                // Previous Settings sheet replaced by submenu sheet: dismiss silently.
                dismissQuietly(prev);
            }
            cloakedDialogRef = new WeakReference<>(dialog);
            Window w = dialog.getWindow();
            if (w != null) {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp != null && savedDimAmount < 0f) {
                    savedDimAmount = lp.dimAmount;
                }
                w.setDimAmount(0f);
                View decor = w.getDecorView();
                if (decor != null) {
                    decor.setAlpha(0f);
                }
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed cloaking settings dialog: " + e.getMessage());
        }
    }

    private static void cloakPopupWindow(@Nullable PopupWindow popup) {
        if (popup == null) {
            return;
        }
        try {
            PopupWindow prev = cloakedPopupRef.get();
            if (prev != null && prev != popup && prev.isShowing()) {
                dismissQuietly(prev);
            }
            cloakedPopupRef = new WeakReference<>(popup);
            View content = popup.getContentView();
            if (content != null) {
                content.setAlpha(0f);
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed cloaking settings popup: " + e.getMessage());
        }
    }

    private static void revealDialog(@Nullable Dialog dialog) {
        if (dialog == null) {
            return;
        }
        try {
            Window w = dialog.getWindow();
            if (w != null) {
                if (savedDimAmount >= 0f) {
                    w.setDimAmount(savedDimAmount);
                } else {
                    w.setDimAmount(0.5f);
                }
                View decor = w.getDecorView();
                if (decor != null && decor.getAlpha() < 1f) {
                    decor.setAlpha(1f);
                }
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed revealing dialog: " + e.getMessage());
        } finally {
            clearCloakedDialogRef(dialog);
        }
    }

    private static void revealPopupWindow(@Nullable PopupWindow popup) {
        if (popup == null) {
            return;
        }
        try {
            View content = popup.getContentView();
            if (content != null && content.getAlpha() < 1f) {
                content.setAlpha(1f);
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed revealing popup: " + e.getMessage());
        } finally {
            clearCloakedPopupRef(popup);
        }
    }

    private static void clearCloakedDialogRef(@Nullable Dialog dialog) {
        if (cloakedDialogRef.get() == dialog) {
            cloakedDialogRef = new WeakReference<>(null);
            savedDimAmount = -1f;
        }
    }

    private static void clearCloakedPopupRef(@Nullable PopupWindow popup) {
        if (cloakedPopupRef.get() == popup) {
            cloakedPopupRef = new WeakReference<>(null);
        }
    }

    private static void dismissQuietly(@Nullable Dialog dialog) {
        if (dialog == null) {
            return;
        }
        try {
            dialog.dismiss();
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed dismissing dialog quietly: " + e.getMessage());
        }
    }

    private static void dismissQuietly(@Nullable PopupWindow popup) {
        if (popup == null) {
            return;
        }
        try {
            popup.dismiss();
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed dismissing popup quietly: " + e.getMessage());
        }
    }

    private static void finishNavigationAndReveal(
            @Nullable Dialog preferredDialog,
            @Nullable PopupWindow preferredPopup
    ) {
        Dialog cloakedDlg = cloakedDialogRef.get();
        PopupWindow cloakedPopup = cloakedPopupRef.get();
        cancelPendingNavigation(false);
        if (cloakedDlg != null) {
            revealDialog(cloakedDlg);
        }
        if (preferredDialog != null && preferredDialog != cloakedDlg) {
            revealDialog(preferredDialog);
        }
        if (cloakedPopup != null) {
            revealPopupWindow(cloakedPopup);
        }
        if (preferredPopup != null && preferredPopup != cloakedPopup) {
            revealPopupWindow(preferredPopup);
        }
    }

    private static void stopActiveSheetPoll() {
        if (activePollRunnable != null) {
            MAIN_HANDLER.removeCallbacks(activePollRunnable);
            activePollRunnable = null;
        }
    }

    private static void cancelPendingNavigation(boolean revealCloaked) {
        navState = STATE_IDLE;
        stopActiveSheetPoll();
        cancelAdditionalSettingsTimer();
        if (activeTimeoutRunnable != null) {
            MAIN_HANDLER.removeCallbacks(activeTimeoutRunnable);
            activeTimeoutRunnable = null;
        }
        if (activeSettleRunnable != null) {
            MAIN_HANDLER.removeCallbacks(activeSettleRunnable);
            activeSettleRunnable = null;
        }
        if (revealCloaked) {
            Dialog cloakedDlg = cloakedDialogRef.get();
            if (cloakedDlg != null) {
                revealDialog(cloakedDlg);
            }
            PopupWindow cloakedPopup = cloakedPopupRef.get();
            if (cloakedPopup != null) {
                revealPopupWindow(cloakedPopup);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Strategy 3: Upgraded View-Tree fallback (createAccessibilityNodeInfo + Provider + Drawables)
    // -------------------------------------------------------------------------

    private static void scheduleSheetPoll(@Nullable final Dialog dialog, @Nullable final PopupWindow popup) {
        stopActiveSheetPoll();
        final WeakReference<Dialog> dialogRef = new WeakReference<>(dialog);
        final WeakReference<PopupWindow> popupRef = new WeakReference<>(popup);
        activePollRunnable = new Runnable() {
            @Override
            public void run() {
                if (navState == STATE_IDLE || navState == STATE_WAITING_FOR_SLEEP_SHEET) {
                    return;
                }
                if (SystemClock.uptimeMillis() - navStartMs > NAV_HARD_TIMEOUT_MS) {
                    finishNavigationAndReveal(dialogRef.get(), popupRef.get());
                    return;
                }
                Dialog dlg = dialogRef.get();
                PopupWindow pw = popupRef.get();
                View root = null;
                if (dlg != null) {
                    Window w = dlg.getWindow();
                    root = (w != null) ? w.getDecorView() : null;
                } else if (pw != null) {
                    root = pw.getContentView();
                } else {
                    finishNavigationAndReveal(null, null);
                    return;
                }

                if (root == null) {
                    MAIN_HANDLER.postDelayed(this, NAV_POLL_INTERVAL_MS);
                    return;
                }

                // Keep intermediate Settings sheet invisible while scanning.
                if (root.getAlpha() > 0f) {
                    root.setAlpha(0f);
                }

                navPollCount++;

                // 1. Try Android's fast native recursive findViewsWithText first.
                RowTarget sleepTarget = findRowByAndroidFindViewsWithText(root, sleepTimerLabels);
                if (sleepTarget == null) {
                    List<RowMatch> rows = collectVisibleMenuRows(root);
                    sleepTarget = findMatchingRow(rows, sleepTimerLabels);

                    if (sleepTarget == null
                            && navState == STATE_LOOKING_FOR_SLEEP_OR_MORE
                            && !additionalSettingsTriggered
                            && (rows.size() >= 2 || navPollCount >= 3)) {
                        RowTarget moreTarget = findRowByAndroidFindViewsWithText(root, additionalSettingsLabels);
                        if (moreTarget == null) {
                            moreTarget = findMatchingRow(rows, additionalSettingsLabels);
                        }
                        if (moreTarget != null) {
                            additionalSettingsTriggered = true;
                            scrolledSheetOnce = false;
                            navPollCount = 0;
                            cancelAdditionalSettingsTimer();
                            navState = STATE_LOOKING_FOR_SLEEP_IN_SUBMENU;
                            clickRowTarget(moreTarget);
                            MAIN_HANDLER.postDelayed(this, 60L);
                            return;
                        }
                    }

                    if (sleepTarget == null && !scrolledSheetOnce && navPollCount >= 4 && !rows.isEmpty()) {
                        if (scrollFirstScrollableContainerDown(root)) {
                            scrolledSheetOnce = true;
                            MAIN_HANDLER.postDelayed(this, 60L);
                            return;
                        }
                    }
                }

                if (sleepTarget != null && !sleepTimerTriggered) {
                    sleepTimerTriggered = true;
                    navState = STATE_WAITING_FOR_SLEEP_SHEET;
                    sleepActionTriggeredAtMs = SystemClock.uptimeMillis();
                    clickedSleepRowRef = new WeakReference<>(sleepTarget.view);
                    cancelAdditionalSettingsTimer();
                    stopActiveSheetPoll();
                    armSleepTimerCommandCapture();
                    long beforeEventMs = lastFlyoutEventMs;
                    clickRowTarget(sleepTarget);
                    scheduleSleepSheetSettleCheck(dlg, pw, beforeEventMs);
                    return;
                }

                MAIN_HANDLER.postDelayed(this, NAV_POLL_INTERVAL_MS);
            }
        };
        MAIN_HANDLER.postDelayed(activePollRunnable, 25L);
    }

    private static void armSleepTimerCommandCapture() {
        captureNextSleepTimerCommand = true;
        if (activeCaptureDisarmRunnable != null) {
            MAIN_HANDLER.removeCallbacks(activeCaptureDisarmRunnable);
        }
        activeCaptureDisarmRunnable = () -> captureNextSleepTimerCommand = false;
        MAIN_HANDLER.postDelayed(activeCaptureDisarmRunnable, COMMAND_CAPTURE_WINDOW_MS);
    }

    private static final class RowMatch {
        final View view;
        final String normalizedText;
        final int virtualNodeId;

        RowMatch(View view, String normalizedText, int virtualNodeId) {
            this.view = view;
            this.normalizedText = normalizedText;
            this.virtualNodeId = virtualNodeId;
        }
    }

    private static final class RowTarget {
        final View view;
        final int virtualNodeId;

        RowTarget(View view, int virtualNodeId) {
            this.view = view;
            this.virtualNodeId = virtualNodeId;
        }
    }

    @Nullable
    private static RowTarget findRowByAndroidFindViewsWithText(View root, List<String> targets) {
        if (targets.isEmpty()) {
            return null;
        }
        ArrayList<View> found = new ArrayList<>(4);
        int flags = View.FIND_VIEWS_WITH_TEXT | View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION;
        // Check the primary localized labels first (top 4 cover YouTube's own string resources + English).
        int limit = Math.min(targets.size(), 6);
        for (int i = 0; i < limit; i++) {
            String query = targets.get(i);
            if (query.isEmpty()) {
                continue;
            }
            found.clear();
            try {
                root.findViewsWithText(found, query, flags);
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "findViewsWithText failed: " + e.getMessage());
                continue;
            }
            for (int j = 0; j < found.size(); j++) {
                View candidate = found.get(j);
                if (candidate == null || candidate.getVisibility() != View.VISIBLE) {
                    continue;
                }
                View clickable = findClickableTarget(candidate);
                return new RowTarget(clickable != null ? clickable : candidate, View.NO_ID);
            }
        }
        return null;
    }

    private static List<RowMatch> collectVisibleMenuRows(View root) {
        List<RowMatch> out = new ArrayList<>(24);
        collectVisibleMenuRowsRecursive(root, out, 0);
        return out;
    }

    private static void collectVisibleMenuRowsRecursive(View view, List<RowMatch> out, int depth) {
        if (view == null || depth > 22 || view.getVisibility() != View.VISIBLE) {
            return;
        }
        extractViewLabels(view, out);
        if (view instanceof ViewGroup vg) {
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                collectVisibleMenuRowsRecursive(vg.getChildAt(i), out, depth + 1);
            }
        }
    }

    /**
     * Extracts text from:
     * 1. Classic TextViews & View.getContentDescription()
     * 2. View.createAccessibilityNodeInfo() (invokes AccessibilityDelegate / Litho ComponentAccessibilityDelegate!)
     * 3. AccessibilityNodeProvider virtual nodes (Litho ExploreByTouchHelper)
     * 4. Mounted Litho TextDrawables (fallback when accessibility metadata is absent)
     */
    private static void extractViewLabels(View view, List<RowMatch> out) {
        StringBuilder sb = null;
        if (view instanceof TextView tv) {
            CharSequence t = tv.getText();
            if (!TextUtils.isEmpty(t)) {
                sb = appendSegment(sb, t);
            }
        }
        CharSequence cd = view.getContentDescription();
        if (!TextUtils.isEmpty(cd)) {
            sb = appendSegment(sb, cd);
        }

        // Properly invoke AccessibilityDelegate via createAccessibilityNodeInfo() on ALL visible views.
        if (sb == null) {
            AccessibilityNodeInfo info = null;
            try {
                info = view.createAccessibilityNodeInfo();
                if (info != null) {
                    CharSequence infoText = info.getText();
                    if (!TextUtils.isEmpty(infoText)) {
                        sb = appendSegment(sb, infoText);
                    }
                    CharSequence infoCd = info.getContentDescription();
                    if (!TextUtils.isEmpty(infoCd)) {
                        sb = appendSegment(sb, infoCd);
                    }
                }
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "createAccessibilityNodeInfo failed: " + e.getMessage());
            } finally {
                recycleQuietly(info);
            }
        }

        // Inspect AccessibilityNodeProvider (Litho ExploreByTouchHelper virtual children).
        if (sb == null) {
            try {
                AccessibilityNodeProvider provider = view.getAccessibilityNodeProvider();
                if (provider != null) {
                    AccessibilityNodeInfo hostInfo = null;
                    try {
                        hostInfo = provider.createAccessibilityNodeInfo(AccessibilityNodeProvider.HOST_VIEW_ID);
                        if (hostInfo != null) {
                            CharSequence t = hostInfo.getText();
                            CharSequence d = hostInfo.getContentDescription();
                            if (!TextUtils.isEmpty(t)) {
                                sb = appendSegment(sb, t);
                            }
                            if (!TextUtils.isEmpty(d)) {
                                sb = appendSegment(sb, d);
                            }
                            int childCount = Math.min(hostInfo.getChildCount(), 8);
                            for (int vid = 0; vid < childCount; vid++) {
                                AccessibilityNodeInfo childInfo = null;
                                try {
                                    childInfo = provider.createAccessibilityNodeInfo(vid);
                                    if (childInfo != null) {
                                        StringBuilder csb = null;
                                        if (!TextUtils.isEmpty(childInfo.getText())) {
                                            csb = appendSegment(csb, childInfo.getText());
                                        }
                                        if (!TextUtils.isEmpty(childInfo.getContentDescription())) {
                                            csb = appendSegment(csb, childInfo.getContentDescription());
                                        }
                                        if (csb != null && csb.length() > 0) {
                                            out.add(new RowMatch(
                                                    view,
                                                    csb.toString().trim().toLowerCase(Locale.ROOT),
                                                    vid
                                            ));
                                        }
                                    }
                                } catch (RuntimeException e) {
                                    Logger.printDebug(() -> "Virtual node inspection failed: " + e.getMessage());
                                } finally {
                                    recycleQuietly(childInfo);
                                }
                            }
                        }
                    } finally {
                        recycleQuietly(hostInfo);
                    }
                }
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "AccessibilityNodeProvider inspection failed: " + e.getMessage());
            }
        }

        // Fallback: inspect Litho ComponentHost mounted TextDrawable / TextContent text.
        if (sb == null && !(view instanceof TextView) && !(view instanceof ImageView)) {
            CharSequence hostText = extractLithoHostDrawableText(view);
            if (!TextUtils.isEmpty(hostText)) {
                sb = appendSegment(sb, hostText);
            }
        }

        if (sb != null && sb.length() > 0) {
            out.add(new RowMatch(view, sb.toString().trim().toLowerCase(Locale.ROOT), View.NO_ID));
        }
    }

    @Nullable
    private static CharSequence extractLithoHostDrawableText(View view) {
        try {
            // Check Litho ComponentHost.getTextContent() if present (unobfuscated in some builds).
            Method getTextContent = null;
            try {
                getTextContent = view.getClass().getMethod("getTextContent");
            } catch (NoSuchMethodException e) {
                return null;
            }
            if (getTextContent != null) {
                Object tc = getTextContent.invoke(view);
                if (tc != null) {
                    Method getTextItems = tc.getClass().getMethod("getTextItems");
                    Object items = getTextItems.invoke(tc);
                    if (items instanceof List<?> list && !list.isEmpty()) {
                        StringBuilder sb = new StringBuilder();
                        for (Object item : list) {
                            if (item instanceof CharSequence cs && !TextUtils.isEmpty(cs)) {
                                if (sb.length() > 0) {
                                    sb.append(' ');
                                }
                                sb.append(cs);
                            }
                        }
                        if (sb.length() > 0) {
                            return sb;
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "Litho host text extraction failed: " + e.getMessage());
        }
        return null;
    }

    private static void recycleQuietly(@Nullable AccessibilityNodeInfo info) {
        if (info != null) {
            try {
                info.recycle();
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed recycling AccessibilityNodeInfo: " + e.getMessage());
            }
        }
    }

    private static StringBuilder appendSegment(@Nullable StringBuilder sb, CharSequence segment) {
        if (sb == null) {
            sb = new StringBuilder(segment.length() + 16);
        } else if (sb.length() > 0) {
            sb.append(' ');
        }
        sb.append(segment);
        return sb;
    }

    @Nullable
    private static RowTarget findMatchingRow(List<RowMatch> rows, List<String> targets) {
        if (rows.isEmpty() || targets.isEmpty()) {
            return null;
        }
        RowTarget bestFallback = null;
        for (int i = 0; i < rows.size(); i++) {
            RowMatch row = rows.get(i);
            String text = row.normalizedText;
            for (int t = 0; t < targets.size(); t++) {
                String target = targets.get(t);
                if (matchesMenuLabel(text, target)) {
                    if (row.virtualNodeId != View.NO_ID) {
                        return new RowTarget(row.view, row.virtualNodeId);
                    }
                    View clickable = findClickableTarget(row.view);
                    if (clickable != null) {
                        return new RowTarget(clickable, View.NO_ID);
                    }
                    if (bestFallback == null) {
                        bestFallback = new RowTarget(row.view, View.NO_ID);
                    }
                }
            }
        }
        return bestFallback;
    }

    private static boolean matchesMenuLabel(String normalizedRowText, String target) {
        if (normalizedRowText.equals(target)) {
            return true;
        }
        if (normalizedRowText.startsWith(target)) {
            if (normalizedRowText.length() == target.length()) {
                return true;
            }
            char next = normalizedRowText.charAt(target.length());
            return next == ' ' || next == ',' || next == ':' || next == '\n'
                    || next == '\u00B7' || next == '-' || next == '(' || next == '\u2022';
        }
        return normalizedRowText.contains(target) && normalizedRowText.length() <= target.length() + 40;
    }

    @Nullable
    private static View findClickableTarget(View view) {
        View cur = view;
        for (int hops = 0; hops < 6 && cur != null; hops++) {
            if (cur.isClickable() && cur.isEnabled() && cur.getVisibility() == View.VISIBLE) {
                return cur;
            }
            ViewParent p = cur.getParent();
            if (p instanceof AdapterView<?>) {
                return cur;
            }
            cur = (p instanceof View pv) ? pv : null;
        }
        return null;
    }

    private static void clickRowTarget(RowTarget rowTarget) {
        View target = rowTarget.view;
        if (target == null) {
            return;
        }
        try {
            // Case 0: Virtual AccessibilityNodeProvider action (Litho ExploreByTouchHelper).
            if (rowTarget.virtualNodeId != View.NO_ID) {
                AccessibilityNodeProvider provider = target.getAccessibilityNodeProvider();
                if (provider != null && provider.performAction(
                        rowTarget.virtualNodeId,
                        AccessibilityNodeInfo.ACTION_CLICK,
                        null
                )) {
                    return;
                }
            }

            // Case 1: Classic ListView / AdapterView row.
            View cur = target;
            for (int hops = 0; hops < 5 && cur != null; hops++) {
                ViewParent parent = cur.getParent();
                if (parent instanceof AdapterView<?> adapterView) {
                    int pos = adapterView.getPositionForView(cur);
                    if (pos != AdapterView.INVALID_POSITION) {
                        long id = adapterView.getItemIdAtPosition(pos);
                        if (adapterView.performItemClick(cur, pos, id)) {
                            return;
                        }
                    }
                    break;
                }
                cur = (parent instanceof View pv) ? pv : null;
            }

            // Case 2: Standard clickable View / Litho ComponentClickListener.
            View clickable = findClickableTarget(target);
            if (clickable != null && clickable.performClick()) {
                return;
            }
            if (target.performClick()) {
                return;
            }

            // Case 3: Litho / Elements touch-listener fallback.
            dispatchSyntheticTap(clickable != null ? clickable : target);
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed clicking sleep timer menu row: " + e.getMessage());
        }
    }

    private static void dispatchSyntheticTap(View view) {
        try {
            int w = view.getWidth();
            int h = view.getHeight();
            float x = (w > 0) ? w * 0.5f : 10f;
            float y = (h > 0) ? h * 0.5f : 10f;
            long downTime = SystemClock.uptimeMillis();
            MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0);
            MotionEvent up = MotionEvent.obtain(downTime, downTime + 25L, MotionEvent.ACTION_UP, x, y, 0);
            try {
                view.dispatchTouchEvent(down);
                view.dispatchTouchEvent(up);
            } finally {
                down.recycle();
                up.recycle();
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed dispatching synthetic tap: " + e.getMessage());
        }
    }

    private static boolean scrollFirstScrollableContainerDown(View root) {
        View scrollable = findScrollableView(root, 0);
        if (scrollable == null) {
            return false;
        }
        try {
            int step = Math.max(scrollable.getHeight(), 400);
            scrollable.scrollBy(0, step);
            return true;
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed scrolling settings sheet container: " + e.getMessage());
            return false;
        }
    }

    @Nullable
    private static View findScrollableView(View view, int depth) {
        if (view == null || depth > 14 || view.getVisibility() != View.VISIBLE) {
            return null;
        }
        if (view.canScrollVertically(1)) {
            return view;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findScrollableView(vg.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Finding YouTube's player Settings gear button (@id/player_overflow_button)
    // -------------------------------------------------------------------------

    @Nullable
    private static View findPlayerOverflowButton(@Nullable View buttonView) {
        View anchor = (buttonView != null) ? buttonView : lastPlayerSourceButtonRef.get();
        Context ctx = (anchor != null) ? anchor.getContext() : currentActivityRef.get();
        if (ctx == null) {
            return null;
        }
        Resources res = ctx.getResources();
        String pkg = ctx.getPackageName();

        for (String idName : OVERFLOW_BUTTON_ID_NAMES) {
            int id = res.getIdentifier(idName, "id", pkg);
            if (id == 0) {
                continue;
            }
            if (anchor != null) {
                View found = findAncestorDescendantById(anchor, id);
                if (found != null) {
                    return found;
                }
            }
            Activity act = currentActivityRef.get();
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                View found = act.findViewById(id);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Nullable
    private static View findAncestorDescendantById(View start, int id) {
        View cur = start;
        int hops = 0;
        while (cur != null && hops < 12) {
            View found = cur.findViewById(id);
            if (found != null) {
                return found;
            }
            ViewParent p = cur.getParent();
            cur = (p instanceof View pv) ? pv : null;
            hops++;
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Command serialization & byte-matching helpers
    // -------------------------------------------------------------------------

    @Nullable
    private static byte[] serializeCommand(Object command) {
        try {
            Method m = cachedProtoToByteArrayMethod;
            if (m == null || !m.getDeclaringClass().isInstance(command)) {
                m = command.getClass().getMethod("toByteArray");
                cachedProtoToByteArrayMethod = m;
            }
            Object result = m.invoke(command);
            return (result instanceof byte[] b) ? b : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "Failed serializing command proto: " + e.getMessage());
            return null;
        }
    }

    @Nullable
    private static Method findRouterExecuteMethod(Class<?> routerClass, Class<?> commandClass) {
        try {
            Class<?> cur = routerClass;
            while (cur != null && cur != Object.class) {
                for (Method m : cur.getDeclaredMethods()) {
                    if (m.getReturnType() != void.class) {
                        continue;
                    }
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length == 2
                            && params[0].isAssignableFrom(commandClass)
                            && params[1] == Map.class) {
                        m.setAccessible(true);
                        return m;
                    }
                }
                cur = cur.getSuperclass();
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed finding router execute method: " + e.getMessage());
        }
        return null;
    }

    private static boolean containsExactBytes(byte[] haystack, byte[] needle) {
        return containsAsciiBytes(haystack, needle);
    }

    private static boolean containsAsciiBytes(byte[] haystack, byte[] needle) {
        int limit = haystack.length - needle.length;
        if (limit < 0) {
            return false;
        }
        outer:
        for (int i = 0; i <= limit; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    private static boolean containsAsciiBytesIgnoreCase(byte[] haystack, byte[] lowerNeedle) {
        int limit = haystack.length - lowerNeedle.length;
        if (limit < 0) {
            return false;
        }
        outer:
        for (int i = 0; i <= limit; i++) {
            for (int j = 0; j < lowerNeedle.length; j++) {
                byte b = haystack[i + j];
                if (b >= 'A' && b <= 'Z') {
                    b = (byte) (b + 32);
                }
                if (b != lowerNeedle[j]) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Localized string resolution
    // -------------------------------------------------------------------------

    private static void resolveLocalizedLabelsOnce(@Nullable Context context) {
        if (stringsResolved || context == null) {
            return;
        }
        synchronized (YouTubeSleepTimerHelper.class) {
            if (stringsResolved) {
                return;
            }
            Set<String> sleepSet = new LinkedHashSet<>();
            Set<String> moreSet = new LinkedHashSet<>();
            try {
                Resources res = context.getResources();
                String pkg = context.getPackageName();

                for (String resName : FALLBACK_SLEEP_TIMER_RES_NAMES) {
                    addStringByResName(res, pkg, resName, sleepSet, true);
                }
                for (String resName : FALLBACK_ADDITIONAL_SETTINGS_RES_NAMES) {
                    addStringByResName(res, pkg, resName, moreSet, false);
                }
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed resolving localized sleep timer labels: " + e.getMessage());
            }

            for (String s : FALLBACK_SLEEP_TIMER_LABELS) {
                sleepSet.add(s);
            }
            for (String s : FALLBACK_ADDITIONAL_SETTINGS_LABELS) {
                moreSet.add(s);
            }

            sleepTimerLabels.clear();
            sleepTimerLabels.addAll(sleepSet);
            additionalSettingsLabels.clear();
            additionalSettingsLabels.addAll(moreSet);
            stringsResolved = true;
        }
    }

    private static void addStringByResName(
            Resources res,
            String pkg,
            String resName,
            Set<String> target,
            boolean updatePrimaryContentDesc
    ) {
        try {
            int id = res.getIdentifier(resName, "string", pkg);
            if (id == 0) {
                return;
            }
            String value = res.getString(id);
            if (TextUtils.isEmpty(value)) {
                return;
            }
            String trimmed = value.trim();
            if (trimmed.isEmpty() || trimmed.length() > 48) {
                return;
            }
            if (updatePrimaryContentDesc && "Sleep timer".equals(primarySleepTimerContentDesc)) {
                primarySleepTimerContentDesc = trimmed;
            }
            target.add(trimmed.toLowerCase(Locale.ROOT));
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed reading string resource " + resName + ": " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Lifecycle tracking
    // -------------------------------------------------------------------------

    private static void registerLifecycleOnce(Activity activity) {
        if (lifecycleRegistered) {
            return;
        }
        Application app = activity.getApplication();
        if (app == null) {
            return;
        }
        synchronized (YouTubeSleepTimerHelper.class) {
            if (lifecycleRegistered) {
                return;
            }
            lifecycleRegistered = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(@NonNull Activity act, @Nullable Bundle savedInstanceState) {
                    if (isMainActivity(act)) {
                        currentActivityRef = new WeakReference<>(act);
                    }
                }

                @Override
                public void onActivityStarted(@NonNull Activity act) {
                    if (isMainActivity(act)) {
                        currentActivityRef = new WeakReference<>(act);
                    }
                }

                @Override
                public void onActivityResumed(@NonNull Activity act) {
                    if (isMainActivity(act)) {
                        currentActivityRef = new WeakReference<>(act);
                    }
                }

                @Override
                public void onActivityPaused(@NonNull Activity act) {
                    if (isMainActivity(act) && navState != STATE_IDLE) {
                        cancelPendingNavigation(true);
                    }
                }

                @Override
                public void onActivityStopped(@NonNull Activity act) {
                }

                @Override
                public void onActivitySaveInstanceState(@NonNull Activity act, @NonNull Bundle outState) {
                }

                @Override
                public void onActivityDestroyed(@NonNull Activity act) {
                    if (currentActivityRef.get() == act) {
                        cachedSleepTimerTapHandler = null;
                        cachedSleepTimerCommand = null;
                        cachedCommandRouterRef = new WeakReference<>(null);
                        cancelPendingNavigation(true);
                    }
                }
            });
        }
    }

    private static boolean isMainActivity(@Nullable Activity activity) {
        if (activity == null) {
            return false;
        }
        String name = activity.getClass().getName();
        return name.endsWith(".MainActivity")
                || name.endsWith(".WatchWhileActivity")
                || name.contains("watchwhile");
    }

    // -------------------------------------------------------------------------
    // Programmatic vector-equivalent fallback icon (crescent moon + Z)
    // -------------------------------------------------------------------------

    private static final class SleepTimerIconDrawable extends Drawable {
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path moonPath = new Path();
        private final Path zPath = new Path();
        private final int intrinsicPx;

        SleepTimerIconDrawable(float density) {
            this.intrinsicPx = Math.round(24f * density);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setColor(Color.WHITE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public int getIntrinsicWidth() {
            return intrinsicPx;
        }

        @Override
        public int getIntrinsicHeight() {
            return intrinsicPx;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float size = Math.min(b.width(), b.height());
            float scale = size / 24f;
            float ox = b.left + (b.width() - size) * 0.5f;
            float oy = b.top + (b.height() - size) * 0.5f;

            strokePaint.setStrokeWidth(1.9f * scale);

            moonPath.reset();
            RectF outer = new RectF(ox + 4.0f * scale, oy + 5.5f * scale, ox + 19.0f * scale, oy + 20.5f * scale);
            RectF inner = new RectF(ox + 11.36f * scale, oy + 3.01f * scale, ox + 23.76f * scale, oy + 15.41f * scale);
            moonPath.arcTo(outer, 18f, 260f, true);
            moonPath.arcTo(inner, -144f, -136f, false);
            moonPath.close();
            canvas.drawPath(moonPath, strokePaint);

            zPath.reset();
            zPath.moveTo(ox + 15.0f * scale, oy + 4.2f * scale);
            zPath.lineTo(ox + 20.0f * scale, oy + 4.2f * scale);
            zPath.lineTo(ox + 15.0f * scale, oy + 9.5f * scale);
            zPath.lineTo(ox + 20.0f * scale, oy + 9.5f * scale);
            canvas.drawPath(zPath, strokePaint);
        }

        @Override
        public void setAlpha(int alpha) {
            strokePaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            strokePaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
