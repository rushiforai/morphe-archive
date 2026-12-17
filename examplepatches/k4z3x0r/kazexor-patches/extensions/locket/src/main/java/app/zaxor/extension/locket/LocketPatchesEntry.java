/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchesEntry.java
// Java / Android API 26+ / MainActivity deep-link interceptor & launcher shortcut opening LocketPatchesDialog

package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraReflectCache;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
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
    private static final String INTERNAL_PREFIX = "com.locket.locket://x/";
    private static final String TAB_CAMERA_URI = "com.locket.locket://x/tab/camera";
    private static final String TAB_HISTORY_URI = "com.locket.locket://x/tab/history";
    private static final String TAB_CHAT_URI = "com.locket.locket://x/tab/chat";

    private static WeakReference<LocketPatchesDialog> dialogRef = new WeakReference<>(null);
    private static final CopyOnWriteArrayList<WeakReference<Dialog>> ACTIVE_DIALOGS = new CopyOnWriteArrayList<>();
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static volatile boolean shortcutRegistered;
    private static volatile Handler mainHandler;
    private static volatile Method mPromiseResolve;
    private static volatile Class<?> cCachedPromise;
    private static volatile Method mModuleGetCurrentActivity;
    private static volatile Class<?> cCachedIntentModule;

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
        try { applyWindowPreferences(activity); } catch (Throwable ignored) {}
        try {
            if (!LocketPatchesSettings.isPaused() && LocketMusicSpoofer.isFeatureActive()) {
                LocketLiveMusicReader.ensureBroadcastReceiverRegistered(activity);
            }
        } catch (Throwable ignored) {}
        try { LocketMicrophone.requestIfNeeded(activity); } catch (Throwable ignored) {}
        try {
            if (activity.getWindow() != null && activity.getWindow().getDecorView() != null) {
                activity.getWindow().getDecorView().postDelayed(() -> {
                    try {
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            LocketGridDrawable.scanAndAttachNativePreview(activity);
                        }
                    } catch (Throwable ignored) {}
                }, 450L);
                if (!shortcutRegistered) {
                    activity.getWindow().getDecorView().postDelayed(() -> {
                        try {
                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                registerLauncherShortcut(activity);
                            }
                        } catch (Throwable ignored) {}
                    }, 1200L);
                }
            }
        } catch (Throwable ignored) {}
        try { LocketGridDrawable.refreshAll(); } catch (Throwable ignored) {}
        try { syncFloatingHubPill(activity); } catch (Throwable ignored) {}
        try { handleIntent(activity, activity.getIntent()); } catch (Throwable ignored) {}
    }

    private static final String FLOATING_PILL_TAG = "zaxor_floating_hub_pill";
    private static volatile Object cachedNativeSettingsClickHandler;

    /**
     * Baked to {@code true} by {@code LocketSettingsMenuPatch} whenever an in-app Locket Settings
     * entry row (RN {@code AccountManagementSheet} or Native 2.2.3+ Compose Settings) is installed
     * so the floating "X0R" pill stays hidden by default unless explicitly opted in (#116).
     */
    public static boolean isNativeSettingsEntryInstalled() {
        return false;
    }

    /** Native 2.2.3+ Compose Settings row title. */
    public static String getNativeSettingsTitle() {
        return "k4z3x0r Setting";
    }

    /** Native 2.2.3+ Compose Settings row subtitle. */
    public static String getNativeSettingsSubtitle() {
        return "";
    }

    /**
     * Returns a cached {@code kotlin.jvm.functions.Function1} singleton invoked when tapping the
     * injected "Locket X0R" row inside Locket 2.2.3+'s native Compose Settings screen (#116).
     * Returning the same instance across recompositions avoids Compose recomposition churn.
     */
    public static Object getNativeSettingsClickHandler() {
        Object existing = cachedNativeSettingsClickHandler;
        if (existing != null) {
            return existing;
        }
        try {
            ClassLoader cl = LocketPatchesEntry.class.getClassLoader();
            Class<?> fn1 = AuroraReflectCache.findClass(cl, "kotlin.jvm.functions.Function1");
            if (fn1 == null) {
                return null;
            }
            final Object unitSingleton = resolveKotlinUnitSingleton(cl);
            Object proxy = java.lang.reflect.Proxy.newProxyInstance(
                    cl,
                    new Class<?>[] { fn1 },
                    (p, method, args) -> {
                        String name = method.getName();
                        if ("invoke".equals(name)) {
                            openFromNativeSettings();
                            return unitSingleton;
                        }
                        if ("equals".equals(name)) {
                            return args != null && args.length == 1 && p == args[0];
                        }
                        if ("hashCode".equals(name)) {
                            return System.identityHashCode(p);
                        }
                        if ("toString".equals(name)) {
                            return "LocketX0RSettingsClickHandler";
                        }
                        return null;
                    }
            );
            cachedNativeSettingsClickHandler = proxy;
            return proxy;
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("Entry", "Failed to create Compose Settings click handler: " + ex.getMessage());
            return null;
        }
    }

    private static Object resolveKotlinUnitSingleton(ClassLoader cl) {
        try {
            Class<?> unitCls = AuroraReflectCache.findClass(cl, "kotlin.Unit");
            if (unitCls == null) {
                return null;
            }
            for (java.lang.reflect.Field f : unitCls.getFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getType() == unitCls) {
                    Object val = f.get(null);
                    if (val != null) {
                        return val;
                    }
                }
            }
        } catch (Throwable ignored) {
            // Best-effort Kotlin Unit lookup (covers both INSTANCE and R8-obfuscated fields).
        }
        return null;
    }

    /** Opens {@link LocketPatchesDialog} when the user taps the injected native Settings row (#116). */
    public static void openFromNativeSettings() {
        Activity act = getCurrentActivity();
        if (act != null) {
            runOnMainThread(() -> show(act));
        }
    }

    /** Refreshes the optional floating "X0R" corner pill immediately after toggling it live (#116). */
    public static void refreshFloatingHubPill(Context context) {
        Activity activity = context instanceof Activity ? (Activity) context : getCurrentActivity();
        if (activity != null) {
            syncFloatingHubPill(activity);
        }
    }

    /**
     * Live-syncs the optional floating "X0R" corner pill on {@code MainActivity}: attaches when
     * enabled and immediately removes it when disabled so screenshots stay completely clean (#116).
     */
    public static void syncFloatingHubPill(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (LocketPatchesSettings.isFloatingHubPillVisible()) {
            attachFloatingHubPill(activity);
            return;
        }
        activity.runOnUiThread(() -> {
            try {
                Window window = activity.getWindow();
                if (window == null) {
                    return;
                }
                View decor = window.getDecorView();
                if (!(decor instanceof ViewGroup)) {
                    return;
                }
                View existing = decor.findViewWithTag(FLOATING_PILL_TAG);
                if (existing != null && existing.getParent() instanceof ViewGroup) {
                    ((ViewGroup) existing.getParent()).removeView(existing);
                }
            } catch (Throwable ignored) {
                // Best-effort overlay removal.
            }
        });
    }

    /**
     * Attaches a compact, draggable "X0R" pill on MainActivity when opted in (or as fallback if
     * native Settings entry injection is unavailable).
     */
    private static void attachFloatingHubPill(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        activity.runOnUiThread(() -> {
            try {
                Window window = activity.getWindow();
                if (window == null) {
                    return;
                }
                View decor = window.getDecorView();
                if (!(decor instanceof ViewGroup)) {
                    return;
                }
                ViewGroup root = (ViewGroup) decor;
                if (root.findViewWithTag(FLOATING_PILL_TAG) != null) {
                    return;
                }

                float density = activity.getResources().getDisplayMetrics().density;
                TextView pill = new TextView(activity);
                pill.setTag(FLOATING_PILL_TAG);
                pill.setText("Hub");
                pill.setTextColor(Color.parseColor("#FFB000"));
                pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                pill.setTypeface(Typeface.DEFAULT_BOLD);
                pill.setGravity(Gravity.CENTER);
                int padH = Math.round(10f * density);
                int padV = Math.round(5f * density);
                pill.setPadding(padH, padV, padH, padV);

                GradientDrawable bg = new GradientDrawable();
                bg.setColor(Color.parseColor("#CC141416"));
                bg.setCornerRadius(16f * density);
                bg.setStroke(Math.max(1, Math.round(1.2f * density)), Color.parseColor("#FFB000"));
                pill.setBackground(bg);
                pill.setElevation(8f * density);

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.topMargin = Math.round(108f * density);
                lp.rightMargin = Math.round(14f * density);

                final float[] downPos = new float[4];
                final boolean[] moved = new boolean[1];
                final float slop = 8f * density;
                pill.setOnTouchListener((v, ev) -> {
                    switch (ev.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            downPos[0] = ev.getRawX();
                            downPos[1] = ev.getRawY();
                            downPos[2] = v.getTranslationX();
                            downPos[3] = v.getTranslationY();
                            moved[0] = false;
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            float dx = ev.getRawX() - downPos[0];
                            float dy = ev.getRawY() - downPos[1];
                            if (Math.abs(dx) > slop || Math.abs(dy) > slop) {
                                moved[0] = true;
                            }
                            if (moved[0]) {
                                v.setTranslationX(downPos[2] + dx);
                                v.setTranslationY(downPos[3] + dy);
                            }
                            return true;
                        case MotionEvent.ACTION_UP:
                            if (!moved[0]) {
                                show(activity);
                            }
                            return true;
                        default:
                            return false;
                    }
                });
                root.addView(pill, lp);
            } catch (Throwable ignored) {
                // Best-effort overlay pill.
            }
        });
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
                LocketDisplayRefresh.applyScreenshotPrivacy(activity);
                LocketWaveVEngines.applyHighContrastCameraHud(activity);
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("Entry", "Failed to apply window preferences: " + ex.getMessage());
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
            dispatchQuickTab(tab);
        }
    }

    /**
     * Pure-JVM parser for KazeXor internal Locket deep links ({@code com.locket.locket://x/extras}
     * and {@code com.locket.locket://x/tab/{camera,history,chat}}).
     *
     * @return {@code "extras"}, {@code "tab:camera"}, {@code "tab:history"}, {@code "tab:chat"},
     *         or {@code null} for all non-internal URLs.
     */
    static String parseInternalRoute(String url) {
        if (url == null) {
            return null;
        }
        String trimmed = url.trim();
        if (trimmed.length() < INTERNAL_PREFIX.length()) {
            return null;
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (!lower.startsWith(INTERNAL_PREFIX)) {
            return null;
        }
        String rest = lower.substring(INTERNAL_PREFIX.length());
        int queryIdx = rest.indexOf('?');
        if (queryIdx >= 0) {
            rest = rest.substring(0, queryIdx);
        }
        int fragIdx = rest.indexOf('#');
        if (fragIdx >= 0) {
            rest = rest.substring(0, fragIdx);
        }
        while (rest.endsWith("/")) {
            rest = rest.substring(0, rest.length() - 1);
        }
        if ("extras".equals(rest)) {
            return "extras";
        }
        if (rest.startsWith("tab/")) {
            String tab = rest.substring("tab/".length());
            if ("camera".equals(tab) || "history".equals(tab) || "chat".equals(tab)) {
                return "tab:" + tab;
            }
        }
        return null;
    }

    /**
     * Hooked at index 0 of {@code com.facebook.react.modules.intent.IntentModule.canOpenURL(String, Promise)}.
     * Resolves {@code true} immediately for KazeXor internal routes without querying PackageManager.
     */
    public static boolean interceptCanOpenUrl(String url, Object promise) {
        if (parseInternalRoute(url) == null) {
            return false;
        }
        resolveReactPromise(promise, Boolean.TRUE);
        return true;
    }

    /**
     * Hooked at index 0 of {@code com.facebook.react.modules.intent.IntentModule.openURL(String, Promise)}.
     * Opens {@link LocketPatchesDialog} (or triggers warm tab navigation) directly in-process on the
     * main thread, completely bypassing implicit Android {@code ACTION_VIEW} intent resolution that
     * Android 16/17+ and One UI 9 can drop against activity-alias schemes.
     */
    public static boolean interceptOpenUrl(Object intentModule, String url, Object promise) {
        String route = parseInternalRoute(url);
        if (route == null) {
            return false;
        }
        if ("extras".equals(route)) {
            Activity act = resolveActivityFromModule(intentModule);
            LocketPatchesLogger.info("Entry", "Intercepted " + EXTRAS_URI + " directly in IntentModule.openURL");
            if (act != null) {
                runOnMainThread(() -> show(act));
            } else {
                LocketPatchesLogger.warn("Entry", "No resumed Activity available for IntentModule.openURL extras");
            }
            resolveReactPromise(promise, Boolean.TRUE);
            return true;
        }
        if (route.startsWith("tab:")) {
            String tab = route.substring("tab:".length());
            LocketPatchesLogger.info("Entry", "Intercepted Quick Shortcut tab directly -> " + tab);
            dispatchQuickTab(tab);
            resolveReactPromise(promise, Boolean.TRUE);
            return true;
        }
        return false;
    }

    private static void dispatchQuickTab(String tab) {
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

    private static Activity resolveActivityFromModule(Object intentModule) {
        Activity act = getCurrentActivity();
        if (act != null) {
            return act;
        }
        if (intentModule == null) {
            return null;
        }
        try {
            Class<?> cls = intentModule.getClass();
            Method getter = mModuleGetCurrentActivity;
            if (getter == null || cCachedIntentModule != cls) {
                getter = AuroraReflectCache.findMethod(cls, "getCurrentActivity");
                mModuleGetCurrentActivity = getter;
                cCachedIntentModule = cls;
            }
            if (getter != null) {
                Object res = getter.invoke(intentModule);
                if (res instanceof Activity) {
                    Activity candidate = (Activity) res;
                    if (!candidate.isFinishing() && !candidate.isDestroyed()) {
                        activityRef = new WeakReference<>(candidate);
                        return candidate;
                    }
                }
            }
        } catch (Throwable ex) {
            LocketPatchesLogger.debug("Entry", "IntentModule.getCurrentActivity reflection skipped: " + ex.getMessage());
        }
        return null;
    }

    static boolean resolveReactPromise(Object promise, Object value) {
        if (promise == null) {
            return false;
        }
        try {
            Class<?> cls = promise.getClass();
            Method resolver = mPromiseResolve;
            if (resolver == null || cCachedPromise != cls) {
                resolver = AuroraReflectCache.findPublicMethod(cls, "resolve", Object.class);
                mPromiseResolve = resolver;
                cCachedPromise = cls;
            }
            if (resolver != null) {
                resolver.invoke(promise, value);
                return true;
            }
        } catch (Throwable ex) {
            LocketPatchesLogger.debug("Entry", "Promise.resolve reflection skipped: " + ex.getMessage());
        }
        return false;
    }

    private static void runOnMainThread(Runnable action) {
        if (action == null) {
            return;
        }
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper == null || Looper.myLooper() == mainLooper) {
                action.run();
                return;
            }
            Handler h = mainHandler;
            if (h == null) {
                h = new Handler(mainLooper);
                mainHandler = h;
            }
            h.post(action);
        } catch (Throwable ex) {
            action.run();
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
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper != null && Looper.myLooper() != mainLooper) {
                runOnMainThread(() -> show(activity));
                return;
            }
        } catch (Throwable ignored) {
            // Proceed directly when Looper is unavailable (e.g. unit test environment).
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

        try {
            LocketPatchesDialog dialog = new LocketPatchesDialog(activity);
            dialog.setOnDismissListener(ignored -> {
                if (dialogRef.get() == dialog) {
                    dialogRef.clear();
                }
            });
            dialogRef = new WeakReference<>(dialog);
            dialog.show();
            LocketPatchesLogger.info("Entry", "Opened LocketPatchesDialog ("
                    + LocketPatchesSettings.getAppliedPatchCount() + " patches)");
        } catch (Throwable ex) {
            LocketPatchesLogger.error("Entry", "Failed to show LocketPatchesDialog", ex);
            dialogRef.clear();
            try {
                Toast.makeText(
                        activity,
                        LocketI18n.tr(
                                "Không thể mở Cài đặt Locket Aurora: " + ex.getClass().getSimpleName(),
                                "Unable to open Locket Aurora Settings: " + ex.getClass().getSimpleName()
                        ),
                        Toast.LENGTH_LONG
                ).show();
            } catch (Throwable ignored) {
            }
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
                    "Locket Aurora",
                    LocketI18n.tr("Cài đặt Locket Aurora", "Locket Aurora Settings"),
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
