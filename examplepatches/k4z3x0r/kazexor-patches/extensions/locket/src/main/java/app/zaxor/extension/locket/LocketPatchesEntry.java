// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchesEntry.java
// Java / Android API 26+ / MainActivity deep-link interceptor & launcher shortcut opening LocketPatchesDialog

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.view.Window;
import android.view.WindowManager;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Intercepts {@code com.locket.locket://x/extras} from the inserted "Locket Patches" row in
 * Locket's Settings screen (or the dynamic launcher shortcut) and opens {@link LocketPatchesDialog}
 * over {@code MainActivity}.
 */
@SuppressWarnings("unused")
public final class LocketPatchesEntry {

    private static final String SHORTCUT_ID = "locket_patches_settings";
    private static final String SHORTCUT_CAMERA_ID = "locket_quick_camera";
    private static final String SHORTCUT_HISTORY_ID = "locket_quick_history";
    private static final String SHORTCUT_CHAT_ID = "locket_quick_chat";
    private static final String EXTRAS_URI = "com.locket.locket://x/extras";
    private static final String TAB_CAMERA_URI = "com.locket.locket://x/tab/camera";
    private static final String TAB_HISTORY_URI = "com.locket.locket://x/tab/history";
    private static final String TAB_CHAT_URI = "com.locket.locket://x/tab/chat";

    private static WeakReference<LocketPatchesDialog> dialogRef = new WeakReference<>(null);
    private static final CopyOnWriteArrayList<WeakReference<Dialog>> ACTIVE_DIALOGS = new CopyOnWriteArrayList<>();
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static volatile boolean shortcutRegistered;

    /** Registers any active extension dialog so App Lock / Panic Shield can dismiss it immediately. */
    public static void registerDialog(Dialog dialog) {
        if (dialog == null) {
            return;
        }
        pruneDeadDialogs();
        ACTIVE_DIALOGS.add(new WeakReference<>(dialog));
    }

    /** Unregisters a dismissed extension dialog cleanly. */
    public static void unregisterDialog(Dialog dialog) {
        if (dialog == null) {
            return;
        }
        for (WeakReference<Dialog> ref : ACTIVE_DIALOGS) {
            Dialog d = ref.get();
            if (d == null || d == dialog) {
                ACTIVE_DIALOGS.remove(ref);
            }
        }
    }

    private static void pruneDeadDialogs() {
        for (WeakReference<Dialog> ref : ACTIVE_DIALOGS) {
            Dialog d = ref.get();
            if (d == null || !d.isShowing()) {
                ACTIVE_DIALOGS.remove(ref);
            }
        }
    }

    private LocketPatchesEntry() {
    }

    /** Returns the most recently resumed {@link Activity} if still alive, or {@code null}. */
    public static Activity getCurrentActivity() {
        Activity act = activityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return null;
        }
        return act;
    }

    /**
     * Called at instruction 0 of {@code MainActivity.onCreate(Bundle)} BEFORE {@code super.onCreate()}
     * boots React Native so cold-launch Quick Settings Tile and launcher shortcut intents populate
     * {@code oneShotShortcutTab} before {@code RNFBConfigModule.getConstants()} runs.
     */
    public static void preHandleLaunchIntent(Activity activity) {
        if (activity == null) {
            return;
        }
        LocketPatchesSettings.init(activity);
        Intent intent = activity.getIntent();
        if (intent == null) {
            return;
        }
        Uri data = intent.getData();
        if (data != null
                && "com.locket.locket".equals(data.getScheme())
                && "x".equals(data.getHost())
                && data.getPath() != null
                && data.getPath().startsWith("/tab/")) {
            String tab = data.getPath().substring("/tab/".length());
            intent.setData(null);
            intent.setAction(null);
            if ("camera".equals(tab) || "history".equals(tab) || "chat".equals(tab)) {
                LocketPatchesSettings.setOneShotShortcutTab(tab);
                LocketPatchesLogger.info("Entry", "Pre-captured cold Quick Shortcut tab -> " + tab);
            }
        }
    }

    /** Called from {@code MainActivity.onResume} after {@code super.onResume()}. */
    public static void install(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        activityRef = new WeakReference<>(activity);
        LocketPatchesSettings.init(activity);
        if (LocketPatchesLogger.isDetailed()) {
            LocketPatchesLogger.debug("Entry", "MainActivity.onResume install (applied="
                    + LocketPatchesSettings.getAppliedPatchCount()
                    + ", paused=" + LocketPatchesSettings.isPaused() + ")");
        }
        enforceScreenshotPrivacy(activity);
        applyWindowPreferences(activity);
        if (!LocketPatchesSettings.isPaused() && LocketMusicSpoofer.isFeatureActive()) {
            LocketLiveMusicReader.ensureBroadcastReceiverRegistered(activity);
        }
        LocketMicrophone.requestIfNeeded(activity);
        LocketGridDrawable.refreshAll();
        registerLauncherShortcut(activity);
        handleIntent(activity, activity.getIntent());
    }

    /** Applies live window preferences (Keep Screen Awake & Camera Brightness Boost) on MainActivity. */
    public static void applyWindowPreferences(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        activity.runOnUiThread(() -> {
            try {
                Window window = activity.getWindow();
                if (window == null) {
                    return;
                }
                if (LocketPatchesSettings.isApplied(LocketPatchFeature.KEEP_SCREEN_AWAKE)) {
                    if (LocketPatchesSettings.isActive(LocketPatchFeature.KEEP_SCREEN_AWAKE)) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    }
                }
                if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST)
                        && !LocketScreenFlash.isBoosted()) {
                    WindowManager.LayoutParams lp = window.getAttributes();
                    if (lp != null) {
                        float target = LocketPatchesSettings.isActive(LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST)
                                ? 1.0f
                                : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                        if (lp.screenBrightness != target) {
                            lp.screenBrightness = target;
                            window.setAttributes(lp);
                        }
                    }
                }
                LocketDisplayRefresh.applyRefreshRate(activity);
                LocketDisplayRefresh.applyRecentsPrivacy(activity);
                LocketWaveVEngines.applyHighContrastCameraHud(activity);
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("Entry", "Failed to apply window preferences: " + ex.getMessage());
            }
        });
    }

    /** Strips {@code FLAG_SECURE} from the Activity window when Screenshot Privacy is active. */
    static void enforceScreenshotPrivacy(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (LocketAppLock.isLocked() || LocketPanicShield.isShieldActive()) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.SCREENSHOT_PRIVACY)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.SCREENSHOT_PRIVACY)) {
            return;
        }
        activity.runOnUiThread(() -> {
            try {
                Window window = activity.getWindow();
                if (window != null) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                    LocketPatchesLogger.debug("Entry", "Cleared FLAG_SECURE on MainActivity window");
                }
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("Entry", "Failed to clear FLAG_SECURE: " + ex.getMessage());
            }
        });
    }

    /** Called from {@code MainActivity.onNewIntent} before {@code super.onNewIntent(Intent)}. */
    public static void handleIntent(Activity activity, Intent intent) {
        if (activity == null || intent == null) {
            return;
        }

        if (LocketScheduleStore.ACTION_LAUNCH_SCHEDULED.equals(intent.getAction())) {
            String schedId = intent.getStringExtra(LocketScheduleStore.EXTRA_SCHEDULE_ID);
            intent.setAction(null);
            intent.removeExtra(LocketScheduleStore.EXTRA_SCHEDULE_ID);
            if (!LocketScheduleStore.isFeatureActive()
                    || LocketAppLock.isLocked()
                    || LocketPanicShield.isShieldActive()) {
                return;
            }
            LocketScheduleStore.ScheduledItem item = LocketScheduleStore.findById(schedId);
            if (item != null) {
                if (!item.photoPath.isEmpty()) {
                    java.io.File pf = new java.io.File(item.photoPath);
                    if (LocketScheduleStore.isInsideScheduleDir(activity, pf) && pf.isFile()) {
                        android.graphics.Bitmap bmp = LocketBitmapLoader.decodeOriented(pf, 1080);
                        if (bmp != null) {
                            LocketTextStatusRenderer.stageNextCameraReview(bmp);
                            if (!bmp.isRecycled()) bmp.recycle();
                        }
                    }
                }
                if (!item.caption.isEmpty()
                        && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SCHEDULE_AUTO_COPY_CAPTION)) {
                    try {
                        android.content.ClipboardManager cm = (android.content.ClipboardManager)
                                activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            android.content.ClipData clip = android.content.ClipData.newPlainText("Scheduled Locket", item.caption);
                            android.os.PersistableBundle extras = new android.os.PersistableBundle();
                            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                            clip.getDescription().setExtras(extras);
                            cm.setPrimaryClip(clip);
                        }
                    } catch (Throwable ignored) {
                    }
                }
                android.widget.Toast.makeText(
                        activity,
                        LocketI18n.tr("⏰ Đã nạp Locket hẹn giờ! Bấm chụp để gửi & dán chú thích.",
                                "⏰ Scheduled Locket staged! Tap shutter to send & paste caption."),
                        android.widget.Toast.LENGTH_LONG
                ).show();
            }
            return;
        }

        Uri data = intent.getData();
        if (LocketPatchesLogger.isDetailed() && data != null) {
            LocketPatchesLogger.debug("Entry", "Inspecting intent URI: scheme=" + data.getScheme()
                    + ", host=" + data.getHost() + ", path=" + data.getPath());
        }
        boolean isExtras = data != null
                && "com.locket.locket".equals(data.getScheme())
                && "x".equals(data.getHost())
                && "/extras".equals(data.getPath());
        if (isExtras) {
            // Clear synthetic URI before super.onNewIntent so React Native Linking ignores it.
            intent.setData(null);
            intent.setAction(null);
            LocketPatchesLogger.info("Entry", "Intercepted " + EXTRAS_URI);
            show(activity);
            return;
        }
        boolean isQuickTab = data != null
                && "com.locket.locket".equals(data.getScheme())
                && "x".equals(data.getHost())
                && data.getPath() != null
                && data.getPath().startsWith("/tab/");
        if (isQuickTab) {
            String tab = data.getPath().substring("/tab/".length());
            intent.setData(null);
            intent.setAction(null);
            LocketPatchesLogger.info("Entry", "Intercepted Quick Shortcut tab -> " + tab);
            if ("camera".equals(tab) || "history".equals(tab) || "chat".equals(tab)) {
                String route = "chat".equals(tab) ? "ConversationStack" : "Home";
                boolean warmNavigated = LocketJsChannel.emit("navigate", route, 0.0d);
                if (warmNavigated) {
                    LocketPatchesSettings.consumeOneShotShortcutTab();
                } else {
                    LocketPatchesSettings.setOneShotShortcutTab(tab);
                }
                if ("camera".equals(tab)) {
                    LocketGridDrawable.showTransientHud(
                            LocketI18n.tr("⚡ Chụp nhanh Locket Snap", "⚡ Locket Quick Camera"));
                }
            }
        }
    }

    /** Dismisses any open Settings or Studio dialogs when App Lock or Panic Shield engages. */
    static void dismissIfShowing() {
        LocketPatchesDialog current = dialogRef.get();
        if (current != null) {
            dialogRef.clear();
            try {
                if (current.isShowing()) {
                    current.dismiss();
                }
            } catch (RuntimeException ignored) {
                // Ignore window teardown races.
            }
        }
        for (WeakReference<Dialog> ref : ACTIVE_DIALOGS) {
            Dialog d = ref.get();
            ACTIVE_DIALOGS.remove(ref);
            if (d != null) {
                try {
                    if (d.isShowing()) {
                        d.dismiss();
                    }
                } catch (RuntimeException ignored) {
                    // Ignore window teardown races.
                }
            }
        }
    }

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (LocketAppLock.isLocked() || LocketPanicShield.isShieldActive()) {
            LocketPatchesLogger.debug("Entry", "Blocked LocketPatchesDialog while lock/panic shield is active");
            return;
        }
        LocketPatchesSettings.init(activity);

        LocketPatchesDialog current = dialogRef.get();
        if (current != null && current.isShowing()) {
            return;
        }

        LocketPatchesDialog dialog = new LocketPatchesDialog(activity);
        dialog.setOnDismissListener(ignored -> {
            if (dialogRef.get() == dialog) {
                dialogRef.clear();
            }
        });
        dialogRef = new WeakReference<>(dialog);
        try {
            dialog.show();
            LocketPatchesLogger.info("Entry", "Opened LocketPatchesDialog ("
                    + LocketPatchesSettings.getAppliedPatchCount() + " patches)");
        } catch (RuntimeException ex) {
            LocketPatchesLogger.error("Entry", "Failed to show LocketPatchesDialog", ex);
            dialogRef.clear();
        }
    }

    /** Forces dynamic launcher shortcuts to re-sync when Quick Tile & Shortcuts toggles live. */
    public static void refreshLauncherShortcuts(Context context) {
        shortcutRegistered = false;
        Context resolved = context != null ? context : getCurrentActivity();
        if (resolved != null) {
            registerLauncherShortcut(resolved);
        }
    }

    /**
     * Publishes dynamic launcher shortcuts (long-press Locket icon).
     * Always provides Locket X0R Settings; when {@link LocketPatchFeature#QUICK_TILE_SHORTCUTS}
     * is active, expands to 4 shortcuts (Quick Camera, History, Chat, Settings).
     */
    private static void registerLauncherShortcut(Context context) {
        if (shortcutRegistered || context == null) {
            return;
        }
        shortcutRegistered = true;
        try {
            ShortcutManager manager = context.getSystemService(ShortcutManager.class);
            if (manager == null) {
                return;
            }
            int iconResId = context.getResources().getIdentifier(
                    "ic_locket_logomark", "drawable", context.getPackageName());
            if (iconResId == 0) {
                iconResId = context.getApplicationInfo().icon;
            }

            boolean fullShortcuts = LocketPatchesSettings.isApplied(LocketPatchFeature.QUICK_TILE_SHORTCUTS)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.QUICK_TILE_SHORTCUTS);
            List<ShortcutInfo> shortcuts = new ArrayList<>(4);
            if (fullShortcuts) {
                shortcuts.add(buildShortcut(context, SHORTCUT_CAMERA_ID,
                        LocketI18n.tr("Chụp nhanh", "Quick Camera"),
                        LocketI18n.tr("Mở thẳng Camera Locket", "Open Locket Camera"),
                        TAB_CAMERA_URI, iconResId));
                shortcuts.add(buildShortcut(context, SHORTCUT_HISTORY_ID,
                        LocketI18n.tr("Lịch sử", "History"),
                        LocketI18n.tr("Xem bảng tin Lịch sử", "Open History Feed"),
                        TAB_HISTORY_URI, iconResId));
                shortcuts.add(buildShortcut(context, SHORTCUT_CHAT_ID,
                        LocketI18n.tr("Tin nhắn", "Chat"),
                        LocketI18n.tr("Mở hộp thư Locket", "Open Locket Chat"),
                        TAB_CHAT_URI, iconResId));
            }
            shortcuts.add(buildShortcut(context, SHORTCUT_ID,
                    "Locket X0R",
                    LocketI18n.tr("Cài đặt Locket X0R", "Locket X0R Settings"),
                    EXTRAS_URI, iconResId));
            manager.setDynamicShortcuts(shortcuts);
            LocketPatchesLogger.debug("Entry", "Registered " + shortcuts.size() + " dynamic launcher shortcuts");
        } catch (RuntimeException ex) {
            LocketPatchesLogger.debug("Entry", "Dynamic launcher shortcut skipped: " + ex.getMessage());
        }
    }

    private static ShortcutInfo buildShortcut(
            Context context,
            String id,
            String shortLabel,
            String longLabel,
            String uri,
            int iconResId
    ) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        intent.setPackage(context.getPackageName());
        ShortcutInfo.Builder builder = new ShortcutInfo.Builder(context, id)
                .setShortLabel(shortLabel)
                .setLongLabel(longLabel)
                .setIntent(intent);
        if (iconResId != 0) {
            builder.setIcon(Icon.createWithResource(context, iconResId));
        }
        return builder.build();
    }
}
