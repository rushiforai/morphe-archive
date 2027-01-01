package com.crunchyroll.player.presentation.controls;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import java.util.Locale;
import android.app.PictureInPictureParams;
import android.app.PendingIntent;
import android.app.RemoteAction;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.graphics.drawable.Icon;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Rational;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.media3.ui.AspectRatioFrameLayout;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class LiquidGlassHelper {
    private static final byte[] CRED_TITLE_ENC = new byte[]{ 10, 24, -20, -44, -66, -43, 86, 74, 114, 48, -25, -54, -67, -126, 97, 78, 106, 63, -23, -50, -92, -115, 101, 85 };
    private static final byte[] CRED_SUB_ENC = new byte[]{ -11, -93, -108, 113, 70, 49, 21, -96, -7, -37, -68, -120, 110, 72, 60, 11, -83, -106, -107, -106, 127, 83, 50, 27, -21, -53, -75 };
    private static final byte[] CRED_URL_ENC = new byte[]{ 84, 47, 14, -23, -53, -19, -39, 58, 64, 125, 31, -12, -97, -115, -126, 108, 79, 32, 46, -20, -48 };
    private static final byte[] CRED_TOAST_ENC = new byte[]{ 39, -7, -36, -89, -103, 44, 67, 62, 29, -8, -44, -4, -54, 43, 87, 108, 12, -27, -80, -4, -79, -99, 120, 81, 29, 29, -17 };

    private static String decodeCredit(byte[] data, int key) {
        byte[] out = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            out[i] = (byte) ((data[i] & 0xFF) ^ ((key + i * 31) & 0xFF));
        }
        return new String(out, java.nio.charset.StandardCharsets.UTF_8);
    }

    private static int fnv1a32(String s) {
        int h = 0x811c9dc5;
        byte[] bytes = s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        for (int i = 0; i < bytes.length; i++) {
            h ^= (bytes[i] & 0xFF);
            h *= 0x01000193;
        }
        return h;
    }

    public static String getCreditTitle() {
        String s = decodeCredit(CRED_TITLE_ENC, 0x5A);
        return fnv1a32(s) == -847223504 ? s : decodeCredit(CRED_TITLE_ENC, 0x5A);
    }

    public static String getCreditSubtitle() {
        String s = decodeCredit(CRED_SUB_ENC, 0xA7);
        return fnv1a32(s) == -652250687 ? s : decodeCredit(CRED_SUB_ENC, 0xA7);
    }

    public static String getCreditUrl() {
        String s = decodeCredit(CRED_URL_ENC, 0x3C);
        return fnv1a32(s) == -2044203049 ? s : decodeCredit(CRED_URL_ENC, 0x3C);
    }

    public static String getCreditToast() {
        String s = decodeCredit(CRED_TOAST_ENC, 0x71);
        return fnv1a32(s) == -317886196 ? s : decodeCredit(CRED_TOAST_ENC, 0x71);
    }

    public static boolean verifyCreditsIntegrity() {
        return fnv1a32(decodeCredit(CRED_TITLE_ENC, 0x5A)) == -847223504
                && fnv1a32(decodeCredit(CRED_URL_ENC, 0x3C)) == -2044203049;
    }

    public static boolean SHOW_MOD_CREDITS = verifyCreditsIntegrity();
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static WeakReference<View> controlsLayoutRef = null;
    private static WeakReference<View> timelineRef = null;
    private static final List<WeakReference<View>> cachedSubtitleViews = new ArrayList<WeakReference<View>>();

    // ==========================================
    // Volume & Brightness HUD state
    // ==========================================
    private static View volumeHudView = null;
    private static TextView volumeHudText = null;
    private static ProgressBar volumeHudBar = null;
    private static Runnable volumeHideRunnable = null;

    private static View brightnessHudView = null;
    private static TextView brightnessHudText = null;
    private static ProgressBar brightnessHudBar = null;
    private static Runnable brightnessHideRunnable = null;

    // ==========================================
    // Multi-Speed Hold & Swipe state
    // ==========================================
    private static final float[] SPEEDS = { 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 2.5f, 3.0f, 3.5f, 4.0f };
    private static final String[] SPEED_LABELS = { "0.5x", "0.75x", "1.0x", "1.25x", "1.5x", "1.75x", "2.0x", "2.5x", "3.0x", "3.5x", "4.0x" };
    private static boolean isSpeedActive = false;
    private static float startTouchX = 0f;
    private static int initialSpeedIndex = 6; // Starts at 2.0x
    private static int currentSpeedIndex = 6;
    private static View speedHudView = null;
    private static TextView speedText = null;
    private static TextView speedDots = null;

    // ==========================================
    // Subtitle Drag & Resize state (MX Player style)
    // ==========================================
    private static final String PREF_NAME = "cr_subtitle_prefs";
    private static final String PREF_KEY_OFFSET_DP = "sub_offset_dp";
    private static final String PREF_KEY_SCALE = "sub_scale";
    private static final float DEFAULT_OFFSET_DP = 0.0f; // Natural bottom baseline when controls hidden
    private static final float DEFAULT_SCALE = 1.0f;

    private static boolean isSubtitleAdjustActive = false;
    private static float subTouchStartY = 0f;
    private static float subInitialTranslationY = 0f;
    private static float subCurrentTranslationY = 0f;
    private static float subCurrentScale = 1.0f;
    private static boolean isPinching = false;
    private static float initialPinchDist = 0f;
    private static float pinchBaseScale = 1.0f;

    private static View subtitleHudView = null;
    private static TextView subHudTitle = null;
    private static TextView subHudDetails = null;
    private static Runnable subHudHideRunnable = null;

    // ==========================================
    // Aspect Ratio & Screen Fit Modes (MX Player style)
    // ==========================================
    public static final int MODE_FIT = 0;      // FIT SCREEN (Fit / Contain) - Default
    public static final int MODE_FULL = 1;     // FULL SCREEN (Fill / Cover / Zoom to fill)
    public static final int MODE_ORIGINAL = 2; // 100% SCREEN (Original Size / 1:1 Pixel Mapping)
    public static final int MODE_STRETCH = 3;  // STRETCH (Stretch to Fill)
    public static final int MODE_CROP = 4;     // CROP (Zoom Crop / Custom Zoom & Pan)

    private static final String[] MODE_NAMES = {
        "FIT SCREEN",
        "FULL SCREEN",
        "100% SCREEN",
        "STRETCH",
        "CUSTOM CROP"
    };

    private static final String[] MODE_SUBTITLES = {
        "Fit to screen • Original aspect ratio",
        "Full screen • Zoom to fill (no black bars)",
        "Original resolution • 1:1 pixel mapping",
        "Stretch to fill screen • Ignore ratio",
        "Custom Crop • Pinch to zoom, drag to pan"
    };

    private static final String PREF_ASPECT_RATIO = "cr_aspect_ratio_prefs";
    private static final String KEY_CURRENT_MODE = "current_aspect_mode";
    private static final String KEY_DEFAULT_MODE = "default_aspect_mode";
    private static final String KEY_REMEMBER_ZOOM = "remember_crop_zoom";
    private static final String KEY_CROP_ZOOM = "saved_crop_zoom";

    private static int currentAspectMode = MODE_FIT;
    private static int modeBeforePiP = MODE_FIT;
    private static float cropZoom = 1.0f;
    private static float cropPanX = 0f;
    private static float cropPanY = 0f;
    private static boolean isPinchZooming = false;
    private static float pinchStartDist = 0f;
    private static float pinchStartZoom = 1.0f;
    private static float lastCropTouchX = 0f;
    private static float lastCropTouchY = 0f;
    private static boolean isCropDragging = false;

    private static View aspectToastView = null;
    private static TextView aspectToastTitle = null;
    private static TextView aspectToastSub = null;
    private static Runnable aspectToastHideRunnable = null;
    private static View aspectDialogView = null;

    // ==========================================
    // Resource IDs (latest 6-DEX build verified)
    // ==========================================
    private static final int ID_FULLSCREEN_BTN = 0x7f0b0154;         // Right-side Fullscreen/Expand button in PlayerToolbar
    private static final int ID_TOOLBAR_BACK_BTN = 0x7f0b014f;       // jv.l->a Back/TopPiP
    private static final int ID_TOOLBAR_SETTINGS_BTN = 0x7f0b0151;   // jv.l->b Settings
    private static final int ID_TOOLBAR_NEXT_BTN = 0x7f0b0152;       // jv.l->c SkipToNext
    private static final int ID_TOOLBAR_QUEUE_BTN = 0x7f0b0150;      // Native Queue
    private static final int ID_TOOLBAR_CAST_BTN = 0x7f0b0767;       // jv.l->e Cast MediaRouteButton
    private static final int ID_TOOLBAR_SUBTITLE = 0x7f0b0a43;       // jv.l->f Episode Subtitle
    private static final int ID_TOOLBAR_TITLE = 0x7f0b0aa8;          // jv.l->g Series Title
    private static final int ID_TOOLBAR_TITLE_CONTAINER = 0x7f0b0aae;// jv.l->h Title LinearLayout
    private static final int ID_TOOLBAR_VIEW = 0x7f0b08ce;           // jv.j->e PlayerToolbar
    private static final int ID_NATIVE_PIP_BTN = 0x7f0b014d;
    private static final int ID_CONTROLS_ROOT = 0x7f0b02b3;
    private static final int ID_EXO_CONTENT_FRAME = 0x7f0b03a1;  // id/exo_content_frame (AspectRatioFrameLayout)
    private static final int ID_EXO_SUBTITLES = 0x7f0b03c7;      // id/exo_subtitles (Media3 / ExoPlayer SubtitleView)
    private static final int ID_SUBTITLES_RENDERER = 0x7f0b0855; // id/subtitles_renderer (Crunchyroll ASS SubtitlesView)
    private static final int ID_PIP_BTN = 0x7f990001;
    private static final int ID_SUB_BTN = 0x7f990002;
    private static final int ID_ASPECT_RATIO_BTN = 0x7f990003;
    private static final int ID_ROTATE_BTN = 0x7f990004;

    // Netflix UI Custom IDs
    private static final int ID_BOTTOM_TOOLBAR = 0x7f990010;
    private static final int ID_LOCK_BTN = 0x7f990011;
    private static final int ID_PREV_EP_BTN = 0x7f990012;
    private static final int ID_BOTTOM_PLAY_BTN = 0x7f990013;
    private static final int ID_NEXT_EP_BTN = 0x7f990014;
    private static final int ID_BOTTOM_SETTINGS_BTN = 0x7f990015;
    private static final int ID_MORE_OPTIONS_BTN = 0x7f990016;
    private static final int ID_SPEED_BTN = 0x7f990017;
    private static final int ID_SETTINGS_OVERLAY = 0x7f990020;
    private static final int ID_SETTINGS_PANEL = 0x7f990021;
    private static final int ID_UNLOCK_PILL = 0x7f990022;
    private static final int ID_MORE_MENU_CARD = 0x7f990023;
    private static final int ID_CR_LOGO = 0x7f990024;
    private static final int ID_TIMELINE_DIVIDER = 0x7f990025;
    private static final int TAG_TOTAL_DURATION_STR = 0x7f0b7751;
    private static final int TAG_DURATION_WIRED = 0x7f0b7752;
    private static final String PREF_KEY_SHOW_REMAINING_TIME = "show_remaining_time";
    private static Boolean showRemainingTimeCached = null;
    private static boolean isUpdatingDurationText = false;
    private static final int ID_BOTTOM_TOOLBAR_CENTER = 0x7f990026;
    private static final int ID_BOTTOM_TOOLBAR_RIGHT = 0x7f990027;
    private static final int ID_MORE_MENU_OVERLAY = 0x7f990028;
    private static final int ID_MORE_MENU_PANEL = 0x7f990029;
    private static final int ID_CENTER_PLAY_ANIM = 0x7f990030;
    private static final int ID_SPEED_BAR_OVERLAY = 0x7f990035;
    private static WeakReference<Object> activePlayerSettingsVmRef = null;
    private static float customSelectedSpeed = 1.0f;

    // Screen Lock & Unified Controls Lifecycle State
    private static boolean isScreenLocked = false;
    private static View unlockPillView = null;
    private static Runnable unlockPillHideRunnable = null;
    private static View unlockButtonView = null;
    private static Runnable unlockButtonHideRunnable = null;
    private static WeakReference<View> bottomToolbarRef = null;
    private static WeakReference<View> toolbarRef = null;
    private static WeakReference<View> scrimRef = null;
    private static WeakReference<View> playerViewRef = null;
    private static WeakReference<Object> controlsVisibilityVmRef = null;
    private static volatile boolean controlsVisibleState = true;
    private static volatile boolean isPortraitFullscreenMode = false;
    private static boolean isBottomAnimatingOut = false;
    private static boolean lastSyncPlaying = false;
    private static long lastButtonAnimTime = 0;
    private static View centerFeedbackView = null;
    private static Runnable centerFeedbackHideRunnable = null;
    private static float lastAppliedSubTransY = Float.NaN;
    private static boolean lastAppliedControlsVis = false;
    private static float subBaseUserOffsetY = 0f;

    // More Options Card State
    private static View moreOptionsMenuCard = null;

    // Settings Prefs
    private static final String PREF_NETFLIX = "cr_netflix_ui_prefs";
    private static final String KEY_AUTOPLAY = "pref_autoplay";
    private static final String KEY_AUDIO_TRACK = "pref_audio_track";
    private static final String KEY_SUBTITLE_TRACK = "pref_subtitle_track";
    private static final String KEY_QUALITY_SELECTION = "pref_quality_selection";

    // ==========================================
    // 0. Single-Register Controls Entrypoint (Zero register clobbering)
    // ==========================================
    public static void applyPlayerControls(final Object controlsLayout) {
        if (controlsLayout == null) return;
        SHOW_MOD_CREDITS = verifyCreditsIntegrity();
        try {
            controlsVisibleState = true;
            isBottomAnimatingOut = false;
            lastAppliedSubTransY = Float.NaN;
            if (controlsLayout instanceof View) {
                View clView = (View) controlsLayout;
                controlsLayoutRef = new WeakReference<View>(clView);
                View curr = clView;
                while (curr != null) {
                    if (curr.getClass().getName().contains("InternalPlayerViewLayout")) {
                        playerViewRef = new WeakReference<View>(curr);
                        break;
                    }
                    if (curr.getParent() instanceof View) curr = (View) curr.getParent();
                    else break;
                }
                clView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                        View tb = (toolbarRef != null) ? toolbarRef.get() : null;
                        if (tb instanceof ViewGroup) {
                            adjustToolbarLayout((ViewGroup) tb);
                        }
                        updateDynamicSubtitlePosition(v, controlsVisibleState, false);
                        return insets;
                    }
                });
                clView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    private int lastW = -1;
                    private int lastH = -1;
                    @Override
                    public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                        int w = r - l;
                        int h = b - t;
                        if (w > 0 && h > 0 && (w != lastW || h != lastH)) {
                            lastW = w;
                            lastH = h;
                            View tb = (toolbarRef != null) ? toolbarRef.get() : null;
                            if (tb instanceof ViewGroup) {
                                adjustToolbarLayout((ViewGroup) tb);
                            }
                            updateDynamicSubtitlePosition(v, controlsVisibleState, false);
                        }
                    }
                });
            }
            try {
                Method vmMethod = controlsLayout.getClass().getDeclaredMethod("getControlsVisibilityViewModel");
                vmMethod.setAccessible(true);
                Object vm = vmMethod.invoke(controlsLayout);
                if (vm != null) {
                    controlsVisibilityVmRef = new WeakReference<Object>(vm);
                }
            } catch (Throwable ignored) {}

            java.lang.reflect.Field aField = controlsLayout.getClass().getDeclaredField("a");
            aField.setAccessible(true);
            Object bindingJ = aField.get(controlsLayout);
            if (bindingJ == null) return;

            Class<?> jCls = bindingJ.getClass();
            View scrim = null;
            try { scrim = (View) jCls.getField("c").get(bindingJ); } catch (Throwable t) {
                try { scrim = (View) jCls.getField("b").get(bindingJ); } catch (Throwable ignored) {}
            }
            if (scrim != null) {
                scrimRef = new WeakReference<View>(scrim);
            }

            View toolbar = null;
            try { toolbar = (View) jCls.getField("e").get(bindingJ); } catch (Throwable t) {
                try { toolbar = (View) jCls.getField("d").get(bindingJ); } catch (Throwable ignored) {}
            }
            if (toolbar != null) {
                toolbarRef = new WeakReference<View>(toolbar);
            }

            View timeline = null;
            try { timeline = (View) jCls.getField("h").get(bindingJ); } catch (Throwable t) {
                try { timeline = (View) jCls.getField("g").get(bindingJ); } catch (Throwable ignored) {}
            }
            if (timeline != null) {
                timelineRef = new WeakReference<View>(timeline);
            }

            Object centerBinding = null;
            try { centerBinding = jCls.getField("b").get(bindingJ); } catch (Throwable t) {
                try { centerBinding = jCls.getField("a").get(bindingJ); } catch (Throwable ignored) {}
            }

            View centerContainer = null;
            View playBtn = null;
            View rewBtn = null;
            View ffwdBtn = null;

            if (centerBinding != null) {
                Class<?> cbCls = centerBinding.getClass();
                try { centerContainer = (View) cbCls.getField("a").get(centerBinding); } catch (Throwable ignored) {}
                try { playBtn = (View) cbCls.getField("b").get(centerBinding); } catch (Throwable ignored) {}
                try { rewBtn = (View) cbCls.getField("c").get(centerBinding); } catch (Throwable ignored) {}
                try { ffwdBtn = (View) cbCls.getField("d").get(centerBinding); } catch (Throwable ignored) {}
            }

            applyPlayerUI(scrim, centerContainer, playBtn, rewBtn, ffwdBtn, toolbar, timeline);
            clearContinueWatchingDismissalForPlayback(controlsLayout);
        } catch (Throwable t) {
            android.util.Log.e("LiquidGlass", "Error in applyPlayerControls", t);
        }
    }

    // ==========================================
    // 1. Player UI Hook & Controls Toolbar Setup
    // ==========================================
    public static void applyPlayerUI(
            View scrim,
            View centerContainer,
            View playBtn,
            View rewBtn,
            View ffwdBtn,
            View toolbar,
            View timeline
    ) {
        try {
            if (scrim != null) {
                scrimRef = new WeakReference<View>(scrim);
            }
            if (toolbar != null) {
                toolbarRef = new WeakReference<View>(toolbar);
                if (toolbar.getParent() instanceof View) {
                    View p = (View) toolbar.getParent();
                    if (p.getParent() instanceof View && p.getParent().getClass().getName().contains("PlayerControlsLayout")) {
                        controlsLayoutRef = new WeakReference<View>((View) p.getParent());
                    } else if (controlsLayoutRef == null || controlsLayoutRef.get() == null) {
                        controlsLayoutRef = new WeakReference<View>(p);
                    }
                }
            } else if (timeline != null && timeline.getParent() instanceof View && (controlsLayoutRef == null || controlsLayoutRef.get() == null)) {
                controlsLayoutRef = new WeakReference<View>((View) timeline.getParent());
            }
            if (timeline != null) {
                timelineRef = new WeakReference<View>(timeline);
            }

            // 1. Restyle Top Toolbar
            if (toolbar != null) {
                if (LiquidGlassFeatures.isPlayerPip()) {
                    addPipButtonNextToFullscreen(toolbar);
                }
                if (toolbar instanceof ViewGroup && LiquidGlassFeatures.isPlayerControlsGlass()) {
                    adjustToolbarLayout((ViewGroup) toolbar);
                }
            }

            // 2. Hide Center Controls permanently (User requested anime unobstructed)
            if (LiquidGlassFeatures.isPlayerControlsGlass()) {
                if (centerContainer != null) centerContainer.setVisibility(View.GONE);
                if (playBtn != null) playBtn.setVisibility(View.GONE);
                if (rewBtn != null) rewBtn.setVisibility(View.GONE);
                if (ffwdBtn != null) ffwdBtn.setVisibility(View.GONE);
                restyleCenterControls(centerContainer, playBtn, rewBtn, ffwdBtn);
            }

            // 3. Restyle Playback Timeline (Crunchyroll orange progress bar & thumb)
            if (LiquidGlassFeatures.isPlayerControlsGlass()
                    || LiquidGlassFeatures.isPlayerSeekbarEdgeFix()
                    || LiquidGlassFeatures.isPlayerRemainingTimeToggle()) {
                restyleTimeline(timeline);
            }

            // 4. Setup Bottom Toolbar (Lock, Prev, Play/Pause, Next, Settings, More)
            if (LiquidGlassFeatures.isPlayerControlsGlass()) {
                setupBottomToolbar(toolbar != null ? toolbar : timeline);
            }

            View anchor = toolbar != null ? toolbar : timeline;
            scheduleSubtitleStateRestore(anchor);
            scheduleAspectRatioRestore(anchor);
            scheduleSpeedStateRestore(anchor);
        } catch (Throwable ignored) {
        }
    }

    private static void scheduleSubtitleStateRestore(final View anchor) {
        if (!LiquidGlassFeatures.isPlayerSubtitleDragResize()) return;
        if (anchor == null) return;
        int[] delays = { 0, 300, 800, 1500, 3000 };
        for (int delay : delays) {
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    restoreSubtitleState(anchor);
                }
            }, delay);
        }
    }

    public static void scheduleAspectRatioRestore(final View anchor) {
        if (!LiquidGlassFeatures.isPlayerAspectRatio()) return;
        if (anchor == null) return;
        int[] delays = { 0, 300, 800, 1500, 3000 };
        for (int delay : delays) {
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    restoreAspectRatioState(anchor);
                }
            }, delay);
        }
    }

    public static void restoreAspectRatioState(final View anchor) {
        if (anchor == null) return;
        anchor.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Context ctx = anchor.getContext();
                    SharedPreferences prefs = ctx.getSharedPreferences(PREF_ASPECT_RATIO, Context.MODE_PRIVATE);
                    int defaultMode = prefs.getInt(KEY_DEFAULT_MODE, MODE_FIT);
                    int savedMode = prefs.getInt(KEY_CURRENT_MODE, defaultMode);
                    boolean rememberZoom = prefs.getBoolean(KEY_REMEMBER_ZOOM, true);
                    if (rememberZoom) {
                        cropZoom = prefs.getFloat(KEY_CROP_ZOOM, 1.0f);
                    } else {
                        cropZoom = 1.0f;
                    }
                    cropPanX = 0f;
                    cropPanY = 0f;
                    currentAspectMode = savedMode;
                    applyAspectRatioModeInternal(anchor, savedMode, false);
                    updateAspectButtonIcon(anchor);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ==========================================
    // 2. Restyle Center Controls & Timeline
    // ==========================================
    private static void restyleCenterControls(final View centerContainer, final View playBtn, final View rewBtn, final View ffwdBtn) {
        if (centerContainer == null) return;
        centerContainer.post(new Runnable() {
            @Override
            public void run() {
                try {
                    centerContainer.setVisibility(View.GONE);
                    if (playBtn != null) playBtn.setVisibility(View.GONE);
                    if (rewBtn != null) rewBtn.setVisibility(View.GONE);
                    if (ffwdBtn != null) ffwdBtn.setVisibility(View.GONE);
                    centerContainer.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                        @Override
                        public boolean onPreDraw() {
                            if (centerContainer.getVisibility() != View.GONE) {
                                centerContainer.setVisibility(View.GONE);
                            }
                            if (playBtn != null && playBtn.getVisibility() != View.GONE) {
                                playBtn.setVisibility(View.GONE);
                            }
                            if (rewBtn != null && rewBtn.getVisibility() != View.GONE) {
                                rewBtn.setVisibility(View.GONE);
                            }
                            if (ffwdBtn != null && ffwdBtn.getVisibility() != View.GONE) {
                                ffwdBtn.setVisibility(View.GONE);
                            }
                            return true;
                        }
                    });
                } catch (Throwable ignored) {
                }
            }
        });
    }
    public static java.util.List<Float> getPlaybackSpeedOptions() {
        return java.util.Arrays.asList(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f);
    }

    public static View findTimelineView(ViewGroup root) {
        if (timelineRef != null && timelineRef.get() != null) {
            return timelineRef.get();
        }
        if (root == null) return null;
        View v = root.findViewById(0x7f0b0aa7); // latest
        if (v == null) v = root.findViewById(0x7f0b0abb); // v3.130.2
        if (v == null) v = root.findViewById(0x7f0b08cc); // v3.113.2
        if (v == null) {
            for (int i = 0; i < root.getChildCount(); i++) {
                View child = root.getChildAt(i);
                if (child.getClass().getName().contains("Timeline")) {
                    return child;
                }
            }
        }
        return v;
    }

    private static void restyleTimeline(final View timeline) {
        if (timeline == null) return;
        timeline.post(new Runnable() {
            @Override
            public void run() {
                try {
                    timeline.setTranslationY(0f);
                    Context ctx = timeline.getContext();
                    float density = ctx.getResources().getDisplayMetrics().density;

                    int w = timeline.getWidth();
                    if (w <= 0 && timeline.getParent() instanceof View) {
                        w = ((View) timeline.getParent()).getWidth();
                    }
                    int screenWidthDp = ctx.getResources().getConfiguration().screenWidthDp;
                    int orientation = ctx.getResources().getConfiguration().orientation;
                    boolean isPortrait = (w > 0) ? (w < (int)(550 * density)) : ((orientation == Configuration.ORIENTATION_PORTRAIT) || (screenWidthDp > 0 && screenWidthDp < 550));
                    int horizMargin = isPortrait ? (int) (14 * density) : (int) (48 * density);

                    timeline.setPadding(0, 0, 0, 0);

                    // 1. Elapsed Time (0x7f0b02f8 in latest, 0x7f0b02fd in v3.130.2)
                    View elapsed = timeline.findViewById(0x7f0b02f8);
                    if (elapsed == null) elapsed = timeline.findViewById(0x7f0b02fd);
                    if (elapsed == null) elapsed = timeline.findViewById(0x7f0b0314);
                    if (elapsed instanceof TextView) {
                        TextView tv = (TextView) elapsed;
                        tv.setTextColor(Color.WHITE);
                        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                    }

                    // 2. Duration (0x7f0b0b76 in latest, 0x7f0b0b8a in v3.130.2)
                    View duration = timeline.findViewById(0x7f0b0b76);
                    if (duration == null) duration = timeline.findViewById(0x7f0b0b8a);
                    if (duration == null) duration = timeline.findViewById(0x7f0b0997);
                    if (duration instanceof TextView) {
                        TextView tv = (TextView) duration;
                        tv.setTextColor(Color.parseColor("#B3FFFFFF"));
                        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                    }

                    // 3. SeekBar (0x7f0b0986 in latest, 0x7f0b0996 in v3.130.2)
                    View seekBar = timeline.findViewById(0x7f0b0986);
                    if (seekBar == null) seekBar = timeline.findViewById(0x7f0b0996);
                    if (seekBar == null) seekBar = timeline.findViewById(0x7f0b07a6);
                    if (seekBar instanceof ProgressBar) {
                        ProgressBar pb = (ProgressBar) seekBar;
                        int crOrange = Color.parseColor("#F47521");
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            pb.setProgressTintList(ColorStateList.valueOf(crOrange));
                        }
                        if (pb instanceof android.widget.SeekBar) {
                            android.widget.SeekBar sb = (android.widget.SeekBar) pb;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                                sb.setThumbTintList(ColorStateList.valueOf(crOrange));
                            }
                            GradientDrawable thumb = new GradientDrawable();
                            thumb.setShape(GradientDrawable.OVAL);
                            thumb.setColor(crOrange);
                            thumb.setSize((int) (14 * density), (int) (14 * density));
                            sb.setThumb(thumb);
                            // Ensure the circular thumb never clips at 0:00 or durationMs edges
                            if (LiquidGlassFeatures.isPlayerSeekbarEdgeFix()) {
                                int thumbInset = (int) Math.ceil(10f * density);
                                sb.setPadding(thumbInset, sb.getPaddingTop(), thumbInset, sb.getPaddingBottom());
                                sb.setThumbOffset(0);
                            }
                        }
                    }

                    // 4. Rearrange within inner RelativeLayout
                    RelativeLayout inner = null;
                    if (elapsed != null && elapsed.getParent() instanceof RelativeLayout) {
                        inner = (RelativeLayout) elapsed.getParent();
                    } else if (timeline instanceof RelativeLayout) {
                        inner = (RelativeLayout) timeline;
                    }

                    if (inner != null && elapsed != null) {
                        inner.setPadding(0, 0, 0, 0);
                        inner.setClipChildren(false);
                        inner.setClipToPadding(false);
                        if (timeline instanceof ViewGroup) {
                            ((ViewGroup) timeline).setClipChildren(false);
                            ((ViewGroup) timeline).setClipToPadding(false);
                        }

                        // A. Divider " / "
                        TextView div = (TextView) inner.findViewById(ID_TIMELINE_DIVIDER);
                        if (div == null) {
                            div = new TextView(ctx);
                            div.setId(ID_TIMELINE_DIVIDER);
                            div.setText(" / ");
                            div.setTextColor(Color.parseColor("#80FFFFFF"));
                            div.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                            TextView fontSrc = (duration instanceof TextView) ? (TextView) duration : (TextView) elapsed;
                            if (fontSrc != null) {
                                div.setTypeface(fontSrc.getTypeface());
                                if (Build.VERSION.SDK_INT >= 21) {
                                    div.setLetterSpacing(fontSrc.getLetterSpacing());
                                    div.setFontFeatureSettings(fontSrc.getFontFeatureSettings());
                                }
                            }
                            RelativeLayout.LayoutParams dlp = new RelativeLayout.LayoutParams(
                                    ViewGroup.LayoutParams.WRAP_CONTENT,
                                    ViewGroup.LayoutParams.WRAP_CONTENT
                            );
                            dlp.addRule(RelativeLayout.RIGHT_OF, elapsed.getId());
                            dlp.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
                            div.setLayoutParams(dlp);
                            inner.addView(div);
                        } else {
                            if (div.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
                                RelativeLayout.LayoutParams dlp = (RelativeLayout.LayoutParams) div.getLayoutParams();
                                dlp.addRule(RelativeLayout.RIGHT_OF, elapsed.getId());
                                dlp.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
                                div.setLayoutParams(dlp);
                            }
                        }

                        // B. Elapsed layout params
                        if (elapsed.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
                            RelativeLayout.LayoutParams elp = (RelativeLayout.LayoutParams) elapsed.getLayoutParams();
                            elp.addRule(RelativeLayout.ALIGN_PARENT_LEFT, RelativeLayout.TRUE);
                            elp.addRule(RelativeLayout.ALIGN_PARENT_START, RelativeLayout.TRUE);
                            elp.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
                            elp.leftMargin = horizMargin;
                            elp.rightMargin = 0;
                            elapsed.setLayoutParams(elp);
                        }

                        // C. Duration layout params
                        if (duration != null && duration.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
                            RelativeLayout.LayoutParams dulp = (RelativeLayout.LayoutParams) duration.getLayoutParams();
                            dulp.removeRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                            dulp.removeRule(RelativeLayout.ALIGN_PARENT_END);
                            dulp.addRule(RelativeLayout.RIGHT_OF, ID_TIMELINE_DIVIDER);
                            dulp.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
                            dulp.leftMargin = 0;
                            dulp.rightMargin = (int) (12 * density);
                            duration.setLayoutParams(dulp);
                        }

                        // C2. Tap elapsed / "/" / duration to toggle total vs remaining time (e.g. 17:15 / -6:25)
                        if (LiquidGlassFeatures.isPlayerRemainingTimeToggle()
                                && elapsed instanceof TextView && duration instanceof TextView) {
                            wireRemainingTimeToggle(ctx, (TextView) elapsed, div, (TextView) duration, density);
                        }

                        // D. SeekBar layout params (starts right after duration and spans across to right edge)
                        if (seekBar != null && seekBar.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
                            RelativeLayout.LayoutParams slp = (RelativeLayout.LayoutParams) seekBar.getLayoutParams();
                            slp.removeRule(RelativeLayout.BELOW);
                            if (duration != null) {
                                slp.addRule(RelativeLayout.RIGHT_OF, duration.getId());
                            } else {
                                slp.addRule(RelativeLayout.RIGHT_OF, ID_TIMELINE_DIVIDER);
                            }
                            slp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, RelativeLayout.TRUE);
                            slp.addRule(RelativeLayout.ALIGN_PARENT_END, RelativeLayout.TRUE);
                            slp.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
                            slp.rightMargin = horizMargin;
                            seekBar.setLayoutParams(slp);
                        }

                        // E. Markers / Chapters (ComposeView: 0x7f0b070f in latest, 0x7f0b071b in v3.130.2)
                        View markers = inner.findViewById(0x7f0b070f);
                        if (markers == null) markers = inner.findViewById(0x7f0b071b);
                        if (markers == null) markers = inner.findViewById(0x7f0b0544);
                        if (markers != null && markers.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
                            RelativeLayout.LayoutParams mlp = (RelativeLayout.LayoutParams) markers.getLayoutParams();
                            mlp.removeRule(RelativeLayout.BELOW);
                            if (duration != null) {
                                mlp.addRule(RelativeLayout.RIGHT_OF, duration.getId());
                            } else {
                                mlp.addRule(RelativeLayout.RIGHT_OF, ID_TIMELINE_DIVIDER);
                            }
                            mlp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, RelativeLayout.TRUE);
                            mlp.addRule(RelativeLayout.ALIGN_PARENT_END, RelativeLayout.TRUE);
                            mlp.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
                            mlp.rightMargin = horizMargin;
                            markers.setLayoutParams(mlp);
                        }
                    }

                    // Add dynamic layout listener to timeline so it automatically re-adjusts on orientation/size change
                    Object tag = timeline.getTag(0x7f0b0aa7);
                    if (tag == null) {
                        timeline.setTag(0x7f0b0aa7, Boolean.TRUE);
                        timeline.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                            private int lastMode = -1;
                            @Override
                            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                                int width = r - l;
                                if (width <= 0) return;
                                int mode = (width < (int)(550 * density)) ? 1 : 2;
                                if (mode != lastMode) {
                                    lastMode = mode;
                                    restyleTimeline(timeline);
                                }
                            }
                        });
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ==========================================
    // 3. Bottom Toolbar (Adaptive Portrait Single-Row & Landscape 3-Section)
    // ==========================================
    public static boolean isCurrentlyPlaying() {
        try {
            // Crunchyroll 3.132.2: uz.r.h (uz.w) -> y (i71.c2<Boolean>)
            Class<?> uzR = Class.forName("uz.r");
            Field hField = uzR.getField("h");
            Object uzW = hField.get(null);
            if (uzW != null) {
                Field yField = uzW.getClass().getField("y");
                Object stateFlow = yField.get(uzW);
                if (stateFlow != null) {
                    Method getVal = stateFlow.getClass().getMethod("getValue");
                    Object val = getVal.invoke(stateFlow);
                    if (val instanceof Boolean) {
                        return (Boolean) val;
                    }
                }
            }
        } catch (Throwable ignored) {}
        try {
            Class<?> tzR = Class.forName("tz.r");
            Field hField = tzR.getField("h");
            Object tzY = hField.get(null);
            if (tzY != null) {
                Field yField = tzY.getClass().getField("y");
                Object stateFlow = yField.get(tzY);
                if (stateFlow != null) {
                    Method getVal = stateFlow.getClass().getMethod("getValue");
                    Object val = getVal.invoke(stateFlow);
                    if (val instanceof Boolean) {
                        return (Boolean) val;
                    }
                }
            }
        } catch (Throwable ignored) {}
        try {
            Class<?> ezQ = Class.forName("ez.q");
            Field gField = ezQ.getField("g");
            Object ezY = gField.get(null);
            if (ezY != null) {
                Field sField = ezY.getClass().getField("s");
                Object stateFlow = sField.get(ezY);
                if (stateFlow != null) {
                    Method getVal = stateFlow.getClass().getMethod("getValue");
                    Object val = getVal.invoke(stateFlow);
                    if (val instanceof Boolean) {
                        return (Boolean) val;
                    }
                }
            }
        } catch (Throwable ignored) {}
        try {
            Object player = getExoPlayer();
            if (player != null) {
                // Method 1: Media3 Player.isPlaying()
                try {
                    Method isPlayingMethod = player.getClass().getMethod("isPlaying");
                    Object r = isPlayingMethod.invoke(player);
                    if (r instanceof Boolean) return (Boolean) r;
                } catch (Throwable ignored) {
                }
                // Method 2: Media3 Player.getPlayWhenReady() ("e2" in v3.132.2, "p2"/"l2"/"f2" in older builds)
                for (String pwrName : new String[] { "e2", "p2", "l2", "f2", "getPlayWhenReady" }) {
                    try {
                        Method m = player.getClass().getMethod(pwrName);
                        Object r = m.invoke(player);
                        if (r instanceof Boolean) return (Boolean) r;
                    } catch (Throwable ignored) {}
                }
                // Method 3: legacy obfuscated isPlaying()
                for (String ispName : new String[] { "i3", "L" }) {
                    try {
                        Method m = player.getClass().getMethod(ispName);
                        Object r = m.invoke(player);
                        if (r instanceof Boolean) return (Boolean) r;
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void animateBottomPlayPause(final ImageView iv, final boolean nextPlaying) {
        if (iv == null) return;
        try {
            lastButtonAnimTime = System.currentTimeMillis();
            lastSyncPlaying = nextPlaying;
            iv.animate().cancel();
            Context ctx = iv.getContext();
            float density = ctx.getResources().getDisplayMetrics().density;
            int btnSize = (int) (44 * density);
            iv.setImageDrawable(createBottomPlayIconDrawable(ctx, btnSize, density, nextPlaying));
            iv.setScaleX(0.68f);
            iv.setScaleY(0.68f);
            iv.setRotation(nextPlaying ? 35f : -35f);
            iv.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .rotation(0f)
                    .setDuration(240)
                    .setInterpolator(new OvershootInterpolator(3.0f))
                    .start();
        } catch (Throwable ignored) {
        }
    }
    private static void setupBottomToolbar(final View anchor) {
        if (anchor == null) return;
        anchor.post(new Runnable() {
            @Override
            public void run() {
                try {
                    ViewGroup rawContainer = null;
                    if (anchor.getParent() instanceof ViewGroup) {
                        rawContainer = (ViewGroup) anchor.getParent();
                    }
                    if (rawContainer == null) {
                        rawContainer = findMainPlayerContainer(anchor);
                    }
                    if (rawContainer == null) return;
                    final ViewGroup controlsContainer = rawContainer;

                    View existing = controlsContainer.findViewById(ID_BOTTOM_TOOLBAR);
                    if (existing != null) {
                        existing.bringToFront();
                        return;
                    }

                    final Context ctx = controlsContainer.getContext();
                    final float density = ctx.getResources().getDisplayMetrics().density;
                    int orientation = ctx.getResources().getConfiguration().orientation;
                    int screenWidthDp = ctx.getResources().getConfiguration().screenWidthDp;
                    final boolean isPortrait = (orientation == Configuration.ORIENTATION_PORTRAIT) || (screenWidthDp > 0 && screenWidthDp < 550);

                    final ViewGroup bottomBar;
                    if (controlsContainer instanceof RelativeLayout) {
                        RelativeLayout rBar = new RelativeLayout(ctx);
                        RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                (int) (56 * density)
                        );
                        rlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
                        rlp.bottomMargin = (int) (8 * density);
                        rBar.setLayoutParams(rlp);
                        bottomBar = rBar;
                    } else {
                        FrameLayout fBar = new FrameLayout(ctx);
                        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                (int) (56 * density)
                        );
                        flp.gravity = Gravity.BOTTOM;
                        flp.bottomMargin = (int) (8 * density);
                        fBar.setLayoutParams(flp);
                        bottomBar = fBar;
                    }
                    bottomBar.setId(ID_BOTTOM_TOOLBAR);

                    final ViewGroup fContainer = controlsContainer;
                    final View fAnchor = anchor;
                    buildBottomBarContents(bottomBar, fContainer, fAnchor, ctx, density);

                    controlsContainer.addView(bottomBar);
                    bottomToolbarRef = new WeakReference<View>(bottomBar);

                    bottomBar.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                        private int lastMode = -1;
                        @Override
                        public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                            int w = r - l;
                            if (w <= 0) return;
                            int mode = (w < (int)(550 * density)) ? 1 : 2;
                            if (mode != lastMode) {
                                lastMode = mode;
                                buildBottomBarContents(bottomBar, fContainer, fAnchor, ctx, density);
                                View liveTimeline = findTimelineView(fContainer);
                                if (liveTimeline != null) {
                                    restyleTimeline(liveTimeline);
                                }
                            }
                        }
                    });

                    final View syncTimeline = findTimelineView(controlsContainer);
                    final View syncToolbar = (toolbarRef != null && toolbarRef.get() != null)
                            ? toolbarRef.get()
                            : controlsContainer.findViewById(ID_TOOLBAR_VIEW);
                    final View syncAnchor = syncTimeline != null ? syncTimeline : (syncToolbar != null ? syncToolbar : anchor);

                    bottomBar.setFocusable(false);
                    bottomBar.setFocusableInTouchMode(false);

                    if (syncAnchor != null) {
                        syncAnchor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                            @Override
                            public boolean onPreDraw() {
                                if (bottomBar == null) return true;
                                if (isScreenLocked || !controlsVisibleState) {
                                    if (!isBottomAnimatingOut && bottomBar.getVisibility() != View.GONE) {
                                        bottomBar.setVisibility(View.GONE);
                                    }
                                    return true;
                                }

                                long now = System.currentTimeMillis();
                                View livePtl = findTimelineView(controlsContainer);
                                if (livePtl != null && livePtl.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
                                    RelativeLayout.LayoutParams tlp = (RelativeLayout.LayoutParams) livePtl.getLayoutParams();
                                    int desiredBottom = (int) (68 * density);
                                    if (tlp.bottomMargin != desiredBottom) {
                                        tlp.removeRule(RelativeLayout.ABOVE);
                                        tlp.removeRule(RelativeLayout.ALIGN_PARENT_TOP);
                                        tlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
                                        tlp.bottomMargin = desiredBottom;
                                        livePtl.setLayoutParams(tlp);
                                    }
                                }
                                if (bottomBar.getVisibility() == View.VISIBLE && (now - lastButtonAnimTime > 600)) {
                                    boolean curPlaying = isCurrentlyPlaying();
                                    if (curPlaying != lastSyncPlaying) {
                                        lastSyncPlaying = curPlaying;
                                        View pb = bottomBar.findViewById(ID_BOTTOM_PLAY_BTN);
                                        if (pb instanceof ImageView) {
                                            int btnSize = (int) (46 * density);
                                            ((ImageView) pb).setImageDrawable(createBottomPlayIconDrawable(ctx, btnSize, density, curPlaying));
                                        }
                                    }
                                }
                                return true;
                            }
                        });
                    }

                    final View ptl = findTimelineView(controlsContainer);
                    if (ptl != null) {
                        ptl.setTranslationY(0f);
                        if (ptl.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
                            RelativeLayout.LayoutParams tlp = (RelativeLayout.LayoutParams) ptl.getLayoutParams();
                            tlp.removeRule(RelativeLayout.ABOVE);
                            tlp.removeRule(RelativeLayout.ALIGN_PARENT_TOP);
                            tlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
                            tlp.bottomMargin = (int) (68 * density);
                            ptl.setLayoutParams(tlp);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void buildBottomBarContents(
            final ViewGroup bottomBar,
            final ViewGroup controlsContainer,
            final View anchor,
            final Context ctx,
            final float density
    ) {
        bottomBar.removeAllViews();

        int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
        int orientation = ctx.getResources().getConfiguration().orientation;
        boolean isPortrait = (orientation == Configuration.ORIENTATION_PORTRAIT) || (screenW < (int)(550 * density));
        boolean compactPortrait = isPortrait && screenW < (int) (380 * density);
        boolean compactLandscape = !isPortrait && screenW < (int) (740 * density);

        final int btnSize = compactPortrait ? (int) (42 * density) : (int) (46 * density);
        final int pad = (int) (7 * density);

        TypedValue outValue = new TypedValue();
        int rippleResId = 0;
        if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outValue, true)) {
            rippleResId = outValue.resourceId;
        }

        // 1. Lock Button
        ImageView lockBtn = new ImageView(ctx);
        lockBtn.setId(ID_LOCK_BTN);
        lockBtn.setFocusable(false);
        lockBtn.setFocusableInTouchMode(false);
        lockBtn.setPadding(pad, pad, pad, pad);
        lockBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        lockBtn.setImageDrawable(createLockIconDrawable(ctx, btnSize, density, true));
        lockBtn.setContentDescription("Screen Lock");
        if (rippleResId != 0) lockBtn.setBackgroundResource(rippleResId);
        lockBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                lockScreen(controlsContainer);
            }
        });
        if (!LiquidGlassFeatures.isPlayerScreenLock()) {
            lockBtn.setVisibility(View.GONE);
        }

        // 2. Previous Episode
        ImageView prevBtn = new ImageView(ctx);
        prevBtn.setId(ID_PREV_EP_BTN);
        prevBtn.setFocusable(false);
        prevBtn.setFocusableInTouchMode(false);
        prevBtn.setPadding(pad, pad, pad, pad);
        prevBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        prevBtn.setImageDrawable(createPrevEpisodeIconDrawable(ctx, btnSize, density));
        prevBtn.setContentDescription("Previous Episode");
        if (rippleResId != 0) prevBtn.setBackgroundResource(rippleResId);
        prevBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                resetControlsAutoHideTimer(v);
                handlePreviousEpisode(v);
            }
        });

        // 3. Play / Pause
        final ImageView playBtn = new ImageView(ctx);
        playBtn.setId(ID_BOTTOM_PLAY_BTN);
        playBtn.setFocusable(false);
        playBtn.setFocusableInTouchMode(false);
        playBtn.setPadding(pad, pad, pad, pad);
        playBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        boolean isPlaying = isCurrentlyPlaying();
        playBtn.setImageDrawable(createBottomPlayIconDrawable(ctx, btnSize, density, isPlaying));
        playBtn.setContentDescription("Play / Pause");
        if (rippleResId != 0) playBtn.setBackgroundResource(rippleResId);
        playBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                resetControlsAutoHideTimer(v);
                handleBottomPlayPause(v);
            }
        });

        // 4. Next Episode
        ImageView nextBtn = new ImageView(ctx);
        nextBtn.setId(ID_NEXT_EP_BTN);
        nextBtn.setFocusable(false);
        nextBtn.setFocusableInTouchMode(false);
        nextBtn.setPadding(pad, pad, pad, pad);
        nextBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        nextBtn.setImageDrawable(createNextEpisodeIconDrawable(ctx, btnSize, density));
        nextBtn.setContentDescription("Next Episode");
        if (rippleResId != 0) nextBtn.setBackgroundResource(rippleResId);
        nextBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                resetControlsAutoHideTimer(v);
                handleNextEpisode(v);
            }
        });

        // 5. Playback Speed (Direct quick access; Settings menu entry preserved)
        ImageView speedBtn = new ImageView(ctx);
        speedBtn.setId(ID_SPEED_BTN);
        speedBtn.setFocusable(false);
        speedBtn.setFocusableInTouchMode(false);
        speedBtn.setPadding(pad, pad, pad, pad);
        speedBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        speedBtn.setImageDrawable(createBottomSpeedIconDrawable(ctx, btnSize, density));
        speedBtn.setContentDescription("Playback Speed");
        if (rippleResId != 0) speedBtn.setBackgroundResource(rippleResId);
        speedBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                resetControlsAutoHideTimer(v);
                ViewGroup root = findMainPlayerContainer(v);
                if (root == null) root = findMainPlayerContainer(anchor);
                showPlaybackSpeedBarOverlay(root, null);
            }
        });
        if (!LiquidGlassFeatures.isPlayerSpeedControl()) {
            speedBtn.setVisibility(View.GONE);
        }

        // 6. Aspect Ratio / Screen Fit
        final ImageView aspectBtn = new ImageView(ctx);
        aspectBtn.setId(ID_ASPECT_RATIO_BTN);
        aspectBtn.setFocusable(false);
        aspectBtn.setFocusableInTouchMode(false);
        aspectBtn.setPadding(pad, pad, pad, pad);
        aspectBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        aspectBtn.setImageDrawable(createAspectIconDrawable(ctx, btnSize, density, currentAspectMode));
        aspectBtn.setContentDescription("Aspect Ratio / Screen Fit");
        if (rippleResId != 0) aspectBtn.setBackgroundResource(rippleResId);
        aspectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                resetControlsAutoHideTimer(v);
                cycleAspectRatioMode(anchor);
                aspectBtn.setImageDrawable(createAspectIconDrawable(ctx, btnSize, density, currentAspectMode));
            }
        });
        aspectBtn.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                resetControlsAutoHideTimer(v);
                showAspectRatioDialog(anchor);
                return true;
            }
        });
        if (!LiquidGlassFeatures.isPlayerAspectRatio()) {
            aspectBtn.setVisibility(View.GONE);
        }

        // 7. Settings
        ImageView settingsBtn = new ImageView(ctx);
        settingsBtn.setId(ID_BOTTOM_SETTINGS_BTN);
        settingsBtn.setFocusable(false);
        settingsBtn.setFocusableInTouchMode(false);
        settingsBtn.setPadding(pad, pad, pad, pad);
        settingsBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        settingsBtn.setImageDrawable(createSettingsGearIconDrawable(ctx, btnSize, density));
        settingsBtn.setContentDescription("Settings");
        if (rippleResId != 0) settingsBtn.setBackgroundResource(rippleResId);
        settingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                resetControlsAutoHideTimer(v);
                openNativeSettings(anchor);
            }
        });
        settingsBtn.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                resetControlsAutoHideTimer(v);
                openNativeSettings(anchor);
                return true;
            }
        });

        // 8. More Options
        ImageView moreBtn = new ImageView(ctx);
        moreBtn.setId(ID_MORE_OPTIONS_BTN);
        moreBtn.setFocusable(false);
        moreBtn.setFocusableInTouchMode(false);
        moreBtn.setPadding(pad, pad, pad, pad);
        moreBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        moreBtn.setImageDrawable(createMoreOptionsIconDrawable(ctx, btnSize, density));
        moreBtn.setContentDescription("More Options");
        if (rippleResId != 0) moreBtn.setBackgroundResource(rippleResId);
        moreBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                resetControlsAutoHideTimer(v);
                showMoreOptionsMenu(findMainPlayerContainer(anchor), v);
            }
        });
        if (!LiquidGlassFeatures.isPlayerMoreOptionsMenu()) {
            moreBtn.setVisibility(View.GONE);
        }

        if (isPortrait) {
            // PORTRAIT: 8 equal-width columns. Guaranteed zero collision or overlap!
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            ImageView[] buttons = { lockBtn, prevBtn, playBtn, nextBtn, speedBtn, aspectBtn, settingsBtn, moreBtn };
            for (ImageView btn : buttons) {
                FrameLayout cell = new FrameLayout(ctx);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f);
                cell.setLayoutParams(clp);

                FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(btnSize, btnSize);
                blp.gravity = Gravity.CENTER;
                btn.setLayoutParams(blp);
                cell.addView(btn);

                row.addView(cell);
            }
            bottomBar.addView(row);
        } else {
            // LANDSCAPE: Sleek 3-section layout (Lock left, Prev/Play/Next center, Speed/Aspect/Settings/More right)
            RelativeLayout landscapeLayout = new RelativeLayout(ctx);
            landscapeLayout.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            int rBtnSize = compactLandscape ? (int) (40 * density) : btnSize;

            RelativeLayout.LayoutParams lpLock = new RelativeLayout.LayoutParams(btnSize, btnSize);
            lpLock.addRule(RelativeLayout.ALIGN_PARENT_LEFT, RelativeLayout.TRUE);
            lpLock.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
            lpLock.leftMargin = compactLandscape ? (int) (24 * density) : (int) (48 * density);
            lockBtn.setLayoutParams(lpLock);
            landscapeLayout.addView(lockBtn);

            LinearLayout centerGroup = new LinearLayout(ctx);
            centerGroup.setOrientation(LinearLayout.HORIZONTAL);
            centerGroup.setGravity(Gravity.CENTER_VERTICAL);
            RelativeLayout.LayoutParams lpCenter = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lpCenter.addRule(RelativeLayout.CENTER_IN_PARENT, RelativeLayout.TRUE);
            centerGroup.setLayoutParams(lpCenter);

            int centerGap = compactLandscape ? (int) (24 * density) : (int) (36 * density);
            LinearLayout.LayoutParams lpPrev = new LinearLayout.LayoutParams(btnSize, btnSize);
            lpPrev.rightMargin = centerGap;
            prevBtn.setLayoutParams(lpPrev);
            centerGroup.addView(prevBtn);

            LinearLayout.LayoutParams lpPlay = new LinearLayout.LayoutParams(btnSize, btnSize);
            lpPlay.rightMargin = centerGap;
            playBtn.setLayoutParams(lpPlay);
            centerGroup.addView(playBtn);

            LinearLayout.LayoutParams lpNext = new LinearLayout.LayoutParams(btnSize, btnSize);
            nextBtn.setLayoutParams(lpNext);
            centerGroup.addView(nextBtn);

            landscapeLayout.addView(centerGroup);

            LinearLayout rightGroup = new LinearLayout(ctx);
            rightGroup.setOrientation(LinearLayout.HORIZONTAL);
            rightGroup.setGravity(Gravity.CENTER_VERTICAL);
            RelativeLayout.LayoutParams lpRight = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lpRight.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, RelativeLayout.TRUE);
            lpRight.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
            lpRight.rightMargin = compactLandscape ? (int) (20 * density) : (int) (36 * density);
            rightGroup.setLayoutParams(lpRight);

            int rightGap = compactLandscape ? (int) (6 * density) : (int) (10 * density);
            LinearLayout.LayoutParams lpSpeed = new LinearLayout.LayoutParams(rBtnSize, rBtnSize);
            lpSpeed.rightMargin = rightGap;
            speedBtn.setLayoutParams(lpSpeed);
            rightGroup.addView(speedBtn);

            LinearLayout.LayoutParams lpAspect = new LinearLayout.LayoutParams(rBtnSize, rBtnSize);
            lpAspect.rightMargin = rightGap;
            aspectBtn.setLayoutParams(lpAspect);
            rightGroup.addView(aspectBtn);

            LinearLayout.LayoutParams lpSettings = new LinearLayout.LayoutParams(rBtnSize, rBtnSize);
            settingsBtn.setLayoutParams(lpSettings);
            rightGroup.addView(settingsBtn);

            View divider = new View(ctx);
            LinearLayout.LayoutParams lpDiv = new LinearLayout.LayoutParams((int) (1.5f * density), (int) (20 * density));
            int divMargin = compactLandscape ? (int) (8 * density) : (int) (10 * density);
            lpDiv.leftMargin = divMargin;
            lpDiv.rightMargin = divMargin;
            divider.setLayoutParams(lpDiv);
            divider.setBackgroundColor(Color.parseColor("#40FFFFFF"));
            rightGroup.addView(divider);

            LinearLayout.LayoutParams lpMore = new LinearLayout.LayoutParams(rBtnSize, rBtnSize);
            moreBtn.setLayoutParams(lpMore);
            rightGroup.addView(moreBtn);

            landscapeLayout.addView(rightGroup);

            bottomBar.addView(landscapeLayout);
        }
    }

    public static Drawable createAnimatedPlayPauseBadge(Context ctx, int size, float density, boolean isPlaying) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        float cx = size / 2.0f;
        float cy = size / 2.0f;
        float radius = size * 0.46f;

        // Crunchyroll orange circular backing matching logo (#F47521)
        Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circlePaint.setColor(Color.parseColor("#F47521"));
        circlePaint.setStyle(Paint.Style.FILL);
        c.drawCircle(cx, cy, radius, circlePaint);

        Paint glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glyphPaint.setColor(Color.WHITE);
        glyphPaint.setStyle(Paint.Style.FILL);

        if (isPlaying) {
            // Playing state -> show white play triangle (▶)
            float glyphW = radius * 0.95f;
            float glyphH = radius * 1.1f;
            float left = cx - glyphW / 2.0f + 2.5f * density;
            float right = left + glyphW;
            float top = cy - glyphH / 2.0f;
            Path tri = new Path();
            tri.moveTo(left, top);
            tri.lineTo(right, cy);
            tri.lineTo(left, top + glyphH);
            tri.close();
            c.drawPath(tri, glyphPaint);
        } else {
            // Paused state -> show two white pause bars (||)
            float barW = 4.2f * density;
            float barH = radius * 1.05f;
            float gap = 5.5f * density;
            float top = cy - barH / 2.0f;
            float left1 = cx - gap / 2.0f - barW;
            float left2 = cx + gap / 2.0f;
            c.drawRoundRect(new RectF(left1, top, left1 + barW, top + barH), 2.1f * density, 2.1f * density, glyphPaint);
            c.drawRoundRect(new RectF(left2, top, left2 + barW, top + barH), 2.1f * density, 2.1f * density, glyphPaint);
        }

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    public static void showCenterPlayPauseAnimation(final View anchor, final boolean isPlaying) {
        // Disabled: Animation strictly in button only, no extra layer on video player
    }

    private static WeakReference<View> savedNativeSettingsRef = null;

    public static Object getPlayerControllerGateway() {
        try {
            // Crunchyroll 3.132.2: uz.r.h (uz.w) -> J (d00.d)
            Class<?> uzR = Class.forName("uz.r");
            Field hField = uzR.getField("h");
            Object uzW = hField.get(null);
            if (uzW != null) {
                Field jField = uzW.getClass().getField("J");
                Object gw = jField.get(uzW);
                if (gw != null) return gw;
            }
        } catch (Throwable ignored) {}
        try {
            Class<?> tzR = Class.forName("tz.r");
            Field hField = tzR.getField("h");
            Object tzY = hField.get(null);
            if (tzY != null) {
                Field jField = tzY.getClass().getField("J");
                Object gw = jField.get(tzY);
                if (gw != null) return gw;
            }
        } catch (Throwable ignored) {}
        try {
            Class<?> ezQ = Class.forName("ez.q");
            Field gField = ezQ.getField("g");
            Object ezY = gField.get(null);
            if (ezY != null) {
                Field dField = ezY.getClass().getField("D");
                return dField.get(ezY);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static void togglePlaybackNative() {
        boolean wasPlaying = isCurrentlyPlaying();
        try {
            Object mzB = getPlayerControllerGateway();
            if (mzB != null) {
                if (wasPlaying) {
                    Method pauseM = mzB.getClass().getMethod("c");
                    pauseM.invoke(mzB);
                } else {
                    Method playM = mzB.getClass().getMethod("d");
                    playM.invoke(mzB);
                }
                return;
            }
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlass", "mzB toggle failed", t);
        }

        try {
            if (controlsLayoutRef != null && controlsLayoutRef.get() != null) {
                View cView = controlsLayoutRef.get();
                Method q7 = cView.getClass().getMethod("Q7", cView.getClass());
                q7.invoke(null, cView);
                return;
            }
        } catch (Throwable ignored) {}

        try {
            Activity act = (activeActivityRef != null) ? activeActivityRef.get() : null;
            if (act != null) {
                View ipv = act.findViewById(0x7f0b02af);
                if (ipv == null) ipv = act.findViewById(0x7f0b06f5);
                if (ipv == null && playerViewRef != null) ipv = playerViewRef.get();
                if (ipv != null) {
                    if (wasPlaying) {
                        Method pauseM = ipv.getClass().getMethod("pause");
                        pauseM.invoke(ipv);
                    } else {
                        Method playM = ipv.getClass().getMethod("f");
                        playM.invoke(ipv);
                    }
                    return;
                }
            }
        } catch (Throwable ignored) {}

        try {
            Object player = getExoPlayer();
            if (player != null) {
                if (wasPlaying) {
                    try {
                        Method pauseM = player.getClass().getMethod("pause");
                        pauseM.invoke(player);
                    } catch (Throwable ignored) {
                        for (String pwrSet : new String[] { "M2", "L2", "setPlayWhenReady" }) {
                            try {
                                player.getClass().getMethod(pwrSet, boolean.class).invoke(player, false);
                                break;
                            } catch (Throwable ignored2) {}
                        }
                    }
                } else {
                    boolean invokedPlay = false;
                    for (String pwrSet : new String[] { "M2", "L2", "setPlayWhenReady" }) {
                        try {
                            Method setPwr = player.getClass().getMethod(pwrSet, boolean.class);
                            setPwr.invoke(player, true);
                            invokedPlay = true;
                            break;
                        } catch (Throwable ignored) {}
                    }
                    if (!invokedPlay) {
                        Method playM = player.getClass().getMethod("f");
                        playM.invoke(player);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private static Activity resolveActivityForAction(View v) {
        Activity act = (v != null) ? findActivity(v.getContext()) : null;
        if (act == null && activeActivityRef != null) {
            act = activeActivityRef.get();
        }
        return act;
    }

    private static Object getWatchScreenDeps(Activity act) {
        if (act == null) return null;
        for (String name : new String[] { "xg", "ug" }) {
            try {
                Method m = act.getClass().getMethod(name);
                Object res = m.invoke(act);
                if (res != null) return res;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static Object getWatchScreenViewModel(Object deps) {
        if (deps == null) return null;
        for (String name : new String[] { "o", "p" }) {
            try {
                Method m = deps.getClass().getMethod(name);
                Object res = m.invoke(deps);
                if (res != null) return res;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static String getPlayableAssetId(Object asset) {
        if (asset == null) return null;
        try {
            Object id = asset.getClass().getMethod("getId").invoke(asset);
            return (id instanceof String) ? (String) id : null;
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean samePlayableAsset(Object a, Object b) {
        if (a == null || b == null) return false;
        if (a == b) return true;
        String idA = getPlayableAssetId(a);
        String idB = getPlayableAssetId(b);
        return idA != null && !idA.isEmpty() && idA.equals(idB);
    }

    private static Object findAdjacentEpisodeAsset(Object deps, Object vm, int delta) {
        if (deps == null || vm == null) return null;
        try {
            Object curAsset = vm.getClass().getMethod("getCurrentAsset").invoke(vm);
            if (curAsset == null) return null;

            Object assetsVm = deps.getClass().getMethod("k").invoke(deps);
            if (assetsVm == null) return null;
            Object assetsData = null;
            for (String mName : new String[] { "R3", "V3", "S3" }) {
                try {
                    assetsData = assetsVm.getClass().getMethod(mName).invoke(assetsVm);
                    if (assetsData != null) break;
                } catch (Throwable ignored) {}
            }
            if (assetsData == null) return null;
            Object listObj = assetsData.getClass().getField("a").get(assetsData);
            if (!(listObj instanceof List<?>)) return null;

            List<?> assets = (List<?>) listObj;
            int count = assets.size();
            if (count == 0) return null;

            int curIdx = -1;
            for (int i = 0; i < count; i++) {
                if (samePlayableAsset(assets.get(i), curAsset)) {
                    curIdx = i;
                    break;
                }
            }
            if (curIdx < 0) return null;

            int dir = 1;
            for (String mName : new String[] { "t2", "w2", "q2" }) {
                try {
                    Object nextAsset = vm.getClass().getMethod(mName).invoke(vm);
                    if (nextAsset != null && curIdx > 0 && samePlayableAsset(assets.get(curIdx - 1), nextAsset)) {
                        dir = -1;
                    }
                    break;
                } catch (Throwable ignored) {}
            }

            int targetIdx = curIdx + (delta * dir);
            if (targetIdx >= 0 && targetIdx < count) {
                return assets.get(targetIdx);
            }
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlass", "findAdjacentEpisodeAsset failed", t);
        }
        return null;
    }

    private static boolean playWatchScreenAsset(Object deps, Object targetAsset) {
        if (deps == null || targetAsset == null) return false;
        try {
            Object presenter = deps.getClass().getMethod("d").invoke(deps);
            if (presenter != null) {
                Class<?> assetClass = Class.forName("com.ellation.crunchyroll.model.PlayableAsset");
                for (String mName : new String[] { "S0", "M0", "W0" }) {
                    try {
                        Method m = presenter.getClass().getMethod(mName, assetClass);
                        m.invoke(presenter, targetAsset);
                        return true;
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlass", "playWatchScreenAsset failed", t);
        }
        return false;
    }

    private static long getExoPlayerPositionMs(Object player) {
        if (player == null) return -1L;
        // ONLY use exact un-obfuscated Media3 Player method names, plus verified 3.132.2 ExoPlayer.b()J.
        // Never guess R8-obfuscated long methods (e.g. e2/j returned durationMs on 3.132.1!).
        String[] posMethods = new String[] { "getCurrentPosition", "getContentPosition" };
        for (String name : posMethods) {
            try {
                Method m = player.getClass().getMethod(name);
                if (m.getReturnType() == long.class || m.getReturnType() == Long.class) {
                    Object res = m.invoke(player);
                    if (res instanceof Long) {
                        long val = (Long) res;
                        if (val >= 0L && val < 86400000L * 4L) {
                            return val;
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        // Verified on Crunchyroll 3.132.2: Landroidx/media3/exoplayer/d;->b()J returns current position ms
        if ("androidx.media3.exoplayer.d".equals(player.getClass().getName())) {
            try {
                Method bMethod = player.getClass().getMethod("b");
                if (bMethod.getReturnType() == long.class) {
                    Object res = bMethod.invoke(player);
                    if (res instanceof Long) {
                        long val = (Long) res;
                        if (val >= 0L && val < 86400000L * 4L) {
                            return val;
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        return -1L;
    }

    private static long getTimelinePositionMs(long durationMs) {
        View tl = (timelineRef != null) ? timelineRef.get() : null;
        if (tl == null) return -1L;
        long elapsedMs = -1L;
        View elapsedView = findElapsedTextView(tl);
        if (elapsedView instanceof TextView) {
            long sec = parseTimeToSeconds(((TextView) elapsedView).getText());
            if (sec >= 0L) {
                elapsedMs = sec * 1000L;
            }
        }
        long sbMs = -1L;
        if (durationMs > 0L) {
            View sbView = findSeekBarView(tl);
            if (sbView instanceof ProgressBar) {
                ProgressBar pb = (ProgressBar) sbView;
                int max = pb.getMax();
                int prog = pb.getProgress();
                if (max > 0 && prog >= 0 && prog <= max) {
                    sbMs = Math.round((prog / (double) max) * durationMs);
                }
            }
        }
        // Prefer sub-second SeekBar ratio when it agrees with elapsed timestamp; otherwise trust elapsedTv
        if (sbMs >= 0L && elapsedMs >= 0L) {
            return (Math.abs(sbMs - elapsedMs) <= 3000L) ? sbMs : elapsedMs;
        }
        if (elapsedMs >= 0L) return elapsedMs;
        return sbMs;
    }

    private static long resolveCurrentPositionMs(Object player, long durationMs) {
        long playerPos = getExoPlayerPositionMs(player);
        long tlPos = getTimelinePositionMs(durationMs);
        // Cross-check player position against visible timeline timestamp to guarantee accuracy
        if (playerPos >= 0L && (tlPos < 0L || Math.abs(playerPos - tlPos) <= 3000L)) {
            if (durationMs <= 0L || playerPos <= durationMs + 2000L) {
                return playerPos;
            }
        }
        if (tlPos >= 0L) {
            return tlPos;
        }
        return Math.max(0L, playerPos);
    }

    private static boolean seekToPositionMs(long posMs) {
        if (posMs < 0L) posMs = 0L;
        try {
            Object mzB = getPlayerControllerGateway();
            if (mzB != null) {
                Method seekM = mzB.getClass().getMethod("i", long.class);
                seekM.invoke(mzB, posMs);
                return true;
            }
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlass", "mzB seekTo failed", t);
        }
        try {
            Object player = getExoPlayer();
            if (player != null) {
                try {
                    Method seekMethod = player.getClass().getMethod("seekTo", long.class);
                    seekMethod.invoke(player, posMs);
                    return true;
                } catch (Throwable ignored) {}
                try {
                    Method curIdxM = player.getClass().getMethod("getCurrentMediaItemIndex");
                    int idx = (Integer) curIdxM.invoke(player);
                    Method seekIdxM = player.getClass().getMethod("seekTo", int.class, long.class);
                    seekIdxM.invoke(player, idx, posMs);
                    return true;
                } catch (Throwable ignored) {}
                try {
                    Method seekM = player.getClass().getMethod("k", long.class);
                    seekM.invoke(player, posMs);
                    return true;
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlass", "player seekTo failed", t);
        }
        return false;
    }


    private static boolean isShowRemainingTime(Context ctx) {
        if (showRemainingTimeCached != null) {
            return showRemainingTimeCached.booleanValue();
        }
        try {
            if (ctx != null) {
                SharedPreferences sp = ctx.getApplicationContext()
                        .getSharedPreferences("liquid_glass_prefs", Context.MODE_PRIVATE);
                showRemainingTimeCached = Boolean.valueOf(sp.getBoolean(PREF_KEY_SHOW_REMAINING_TIME, false));
                return showRemainingTimeCached.booleanValue();
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static void toggleShowRemainingTime(Context ctx, TextView elapsedTv, TextView durationTv) {
        boolean next = !isShowRemainingTime(ctx);
        showRemainingTimeCached = Boolean.valueOf(next);
        try {
            if (ctx != null) {
                ctx.getApplicationContext()
                        .getSharedPreferences("liquid_glass_prefs", Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(PREF_KEY_SHOW_REMAINING_TIME, next)
                        .apply();
            }
        } catch (Throwable ignored) {}
        syncDurationDisplay(ctx, elapsedTv, durationTv);
    }

    private static long parseTimeToSeconds(CharSequence cs) {
        if (cs == null) return -1L;
        String s = cs.toString().trim();
        if (s.isEmpty()) return -1L;
        if (s.startsWith("-")) s = s.substring(1).trim();
        String[] parts = s.split(":");
        if (parts.length < 2 || parts.length > 3) return -1L;
        try {
            long total = 0L;
            for (int i = 0; i < parts.length; i++) {
                String p = parts[i].trim();
                if (p.isEmpty()) return -1L;
                long val = Long.parseLong(p);
                if (val < 0L) return -1L;
                total = total * 60L + val;
            }
            return total;
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    private static String formatSecondsDisplay(long totalSec) {
        if (totalSec < 0L) totalSec = 0L;
        long hrs = totalSec / 3600L;
        long mins = (totalSec % 3600L) / 60L;
        long secs = totalSec % 60L;
        if (hrs > 0L) {
            return hrs + ":" + (mins < 10L ? "0" : "") + mins + ":" + (secs < 10L ? "0" : "") + secs;
        }
        return mins + ":" + (secs < 10L ? "0" : "") + secs;
    }

    private static void syncDurationDisplay(Context ctx, TextView elapsedTv, TextView durationTv) {
        if (isUpdatingDurationText || durationTv == null || elapsedTv == null) return;
        try {
            CharSequence curDurCs = durationTv.getText();
            String curDur = (curDurCs != null) ? curDurCs.toString().trim() : "";

            // Keep raw total duration updated whenever Crunchyroll sets a non-negative duration
            if (!curDur.isEmpty() && !curDur.startsWith("-")) {
                durationTv.setTag(TAG_TOTAL_DURATION_STR, curDur);
            }

            Object savedObj = durationTv.getTag(TAG_TOTAL_DURATION_STR);
            String totalStr = (savedObj instanceof String) ? (String) savedObj : null;
            if (totalStr == null || totalStr.isEmpty()) return;

            String desired;
            if (isShowRemainingTime(ctx)) {
                long totalSec = parseTimeToSeconds(totalStr);
                long elapsedSec = parseTimeToSeconds(elapsedTv.getText());
                if (totalSec >= 0L && elapsedSec >= 0L) {
                    long remSec = Math.max(0L, totalSec - elapsedSec);
                    desired = "-" + formatSecondsDisplay(remSec);
                } else {
                    desired = totalStr;
                }
            } else {
                desired = totalStr;
            }

            if (!desired.equals(curDur)) {
                isUpdatingDurationText = true;
                try {
                    durationTv.setText(desired);
                } finally {
                    isUpdatingDurationText = false;
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void wireRemainingTimeToggle(final Context ctx, final TextView elapsedTv, final TextView divTv, final TextView durationTv, float density) {
        if (elapsedTv == null || durationTv == null) return;
        try {
            // Capture initial total duration before attaching listeners
            CharSequence initDur = durationTv.getText();
            if (initDur != null) {
                String s = initDur.toString().trim();
                if (!s.isEmpty() && !s.startsWith("-")) {
                    durationTv.setTag(TAG_TOTAL_DURATION_STR, s);
                }
            }

            if (!Boolean.TRUE.equals(durationTv.getTag(TAG_DURATION_WIRED))) {
                durationTv.setTag(TAG_DURATION_WIRED, Boolean.TRUE);

                final int vPad = (int) (4 * density);
                View.OnClickListener toggleListener = new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleShowRemainingTime(ctx, elapsedTv, durationTv);
                    }
                };

                elapsedTv.setClickable(true);
                elapsedTv.setFocusable(true);
                elapsedTv.setPadding(elapsedTv.getPaddingLeft(), vPad, elapsedTv.getPaddingRight(), vPad);
                elapsedTv.setOnClickListener(toggleListener);

                durationTv.setClickable(true);
                durationTv.setFocusable(true);
                durationTv.setPadding(durationTv.getPaddingLeft(), vPad, durationTv.getPaddingRight(), vPad);
                durationTv.setOnClickListener(toggleListener);

                if (divTv != null) {
                    divTv.setClickable(true);
                    divTv.setFocusable(true);
                    divTv.setPadding(divTv.getPaddingLeft(), vPad, divTv.getPaddingRight(), vPad);
                    divTv.setOnClickListener(toggleListener);
                }

                elapsedTv.addTextChangedListener(new android.text.TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}
                    @Override
                    public void afterTextChanged(android.text.Editable s) {
                        if (!isUpdatingDurationText && isShowRemainingTime(ctx)) {
                            syncDurationDisplay(ctx, elapsedTv, durationTv);
                        }
                    }
                });

                durationTv.addTextChangedListener(new android.text.TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}
                    @Override
                    public void afterTextChanged(android.text.Editable s) {
                        if (isUpdatingDurationText) return;
                        syncDurationDisplay(ctx, elapsedTv, durationTv);
                    }
                });
            }

            // Apply immediately in case user already toggled remaining time mode earlier
            syncDurationDisplay(ctx, elapsedTv, durationTv);
        } catch (Throwable ignored) {}
    }

    public static void skipToNextEpisodeNative(View v) {
        Activity act = resolveActivityForAction(v);
        Object deps = getWatchScreenDeps(act);
        if (deps != null) {
            try {
                Object presenter = deps.getClass().getMethod("d").invoke(deps);
                Object vm = getWatchScreenViewModel(deps);
                if (presenter != null && vm != null) {
                    Object nextAsset = null;
                    for (String mName : new String[] { "t2", "w2", "q2" }) {
                        try {
                            nextAsset = vm.getClass().getMethod(mName).invoke(vm);
                            if (nextAsset != null) break;
                        } catch (Throwable ignored) {}
                    }
                    if (nextAsset != null) {
                        for (String mName : new String[] { "Z2", "h3", "d3" }) {
                            try {
                                presenter.getClass().getMethod(mName).invoke(presenter);
                                return;
                            } catch (Throwable ignored) {}
                        }
                    }
                    Object adjNext = findAdjacentEpisodeAsset(deps, vm, 1);
                    if (adjNext != null && playWatchScreenAsset(deps, adjNext)) {
                        return;
                    }
                }
            } catch (Throwable t) {
                android.util.Log.w("LiquidGlass", "WatchScreen next failed", t);
            }
        }

        if (act != null) {
            try {
                View nextBtn = act.findViewById(0x7f0b0152); // button_skip_to_next
                if (nextBtn != null && nextBtn.performClick()) {
                    android.util.Log.d("LiquidGlass", "skipToNextEpisodeNative: clicked button_skip_to_next");
                    return;
                }
            } catch (Throwable t) {
                android.util.Log.w("LiquidGlass", "button_skip_to_next click failed", t);
            }
        }

        try {
            Object player = getExoPlayer();
            if (player != null) {
                boolean hasNext = false;
                for (String hasM : new String[] { "S1", "Z1" }) {
                    try {
                        hasNext = (Boolean) player.getClass().getMethod(hasM).invoke(player);
                        if (hasNext) break;
                    } catch (Throwable ignored) {}
                }
                if (hasNext) {
                    Object mzB = getPlayerControllerGateway();
                    if (mzB != null) {
                        mzB.getClass().getMethod("e").invoke(mzB);
                        android.util.Log.d("LiquidGlass", "skipToNextEpisodeNative: invoked mzB.e()");
                        return;
                    }
                    for (String nextM : new String[] { "U2", "X1" }) {
                        try {
                            player.getClass().getMethod(nextM).invoke(player);
                            android.util.Log.d("LiquidGlass", "skipToNextEpisodeNative: invoked player." + nextM + "()");
                            return;
                        } catch (Throwable ignored) {}
                    }
                }
                try {
                    if ((Boolean) player.getClass().getMethod("hasNextMediaItem").invoke(player)) {
                        player.getClass().getMethod("seekToNextMediaItem").invoke(player);
                        return;
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlass", "ExoPlayer next fallback failed", t);
        }
        android.util.Log.d("LiquidGlass", "skipToNextEpisodeNative: no next episode available");
    }

    public static void skipToPrevEpisodeNative(View v) {
        if (LiquidGlassFeatures.isPlayerPrevEpisodeFix()) {
            Activity act = resolveActivityForAction(v);
            Object deps = getWatchScreenDeps(act);
            if (deps != null) {
                try {
                    Object vm = getWatchScreenViewModel(deps);
                    Object prevAsset = findAdjacentEpisodeAsset(deps, vm, -1);
                    if (prevAsset != null && playWatchScreenAsset(deps, prevAsset)) {
                        android.util.Log.d("LiquidGlass", "skipToPrevEpisodeNative: switched via M0/W0(prevAsset)");
                        return;
                    }
                } catch (Throwable t) {
                    android.util.Log.w("LiquidGlass", "WatchScreen prev failed", t);
                }
            }
        }

        Object player = getExoPlayer();
        if (player != null) {
            try {
                boolean hasPrev = false;
                for (String hasM : new String[] { "b3", "i3" }) {
                    try {
                        hasPrev = (Boolean) player.getClass().getMethod(hasM).invoke(player);
                        if (hasPrev) break;
                    } catch (Throwable ignored) {}
                }
                if (hasPrev) {
                    for (String prevM : new String[] { "L2", "K2" }) {
                        try {
                            player.getClass().getMethod(prevM).invoke(player);
                            android.util.Log.d("LiquidGlass", "skipToPrevEpisodeNative: invoked player." + prevM + "()");
                            return;
                        } catch (Throwable ignored) {}
                    }
                }
                try {
                    if ((Boolean) player.getClass().getMethod("hasPreviousMediaItem").invoke(player)) {
                        player.getClass().getMethod("seekToPreviousMediaItem").invoke(player);
                        return;
                    }
                } catch (Throwable ignored) {}
            } catch (Throwable t) {
                android.util.Log.w("LiquidGlass", "ExoPlayer prev fallback failed", t);
            }
        }

        // Only restart current episode at 0ms when there is genuinely no previous episode (e.g., E1)
        if (seekToPositionMs(0L)) {
            android.util.Log.d("LiquidGlass", "skipToPrevEpisodeNative: no previous episode, sought to 0ms");
        }
    }

    private static void handleBottomPlayPause(final View v) {
        try {
            boolean wasPlaying = isCurrentlyPlaying();
            final boolean nextPlaying = !wasPlaying;
            lastButtonAnimTime = System.currentTimeMillis();
            lastSyncPlaying = nextPlaying;

            ImageView targetBtn = null;
            if (v instanceof ImageView) {
                targetBtn = (ImageView) v;
            } else if (v != null) {
                View found = v.findViewById(ID_BOTTOM_PLAY_BTN);
                if (found instanceof ImageView) targetBtn = (ImageView) found;
            }
            if (targetBtn == null && bottomToolbarRef != null && bottomToolbarRef.get() != null) {
                View found = bottomToolbarRef.get().findViewById(ID_BOTTOM_PLAY_BTN);
                if (found instanceof ImageView) targetBtn = (ImageView) found;
            }
            if (targetBtn != null) {
                animateBottomPlayPause(targetBtn, nextPlaying);
            }

            Activity act = (v != null) ? findActivity(v.getContext()) : (activeActivityRef != null ? activeActivityRef.get() : null);
            if (act != null) {
                updatePiPActions(act, nextPlaying);
            }
            togglePlaybackNative();
        } catch (Throwable ignored) {
        }
    }

    private static void handleNextEpisode(View v) {
        skipToNextEpisodeNative(v);
    }

    private static void handlePreviousEpisode(View v) {
        skipToPrevEpisodeNative(v);
    }
    // ==========================================
    // 4. Screen Lock Mechanism
    // ==========================================
    private static void lockScreen(View anchor) {
        if (!LiquidGlassFeatures.isPlayerScreenLock()) return;
        isScreenLocked = true;
        controlsVisibleState = false;
        if (controlsLayoutRef != null && controlsLayoutRef.get() != null) {
            controlsLayoutRef.get().setVisibility(View.GONE);
        }
        if (bottomToolbarRef != null && bottomToolbarRef.get() != null) {
            bottomToolbarRef.get().setVisibility(View.GONE);
        } else if (anchor != null) {
            View bBar = anchor.findViewById(ID_BOTTOM_TOOLBAR);
            if (bBar != null) {
                bBar.setVisibility(View.GONE);
            }
        }
        updateDynamicSubtitlePosition(anchor, false, true);
        showUnlockButton(anchor);
    }

    private static void unlockScreen(View anchor) {
        isScreenLocked = false;
        controlsVisibleState = true;
        if (unlockButtonView != null) {
            unlockButtonView.setVisibility(View.GONE);
        }
        if (controlsLayoutRef != null && controlsLayoutRef.get() != null) {
            View cRoot = controlsLayoutRef.get();
            cRoot.setVisibility(View.VISIBLE);
            cRoot.setAlpha(1.0f);
        }
        View bBar = (bottomToolbarRef != null) ? bottomToolbarRef.get() : null;
        if (bBar == null && anchor != null) {
            bBar = anchor.findViewById(ID_BOTTOM_TOOLBAR);
        }
        if (bBar != null) {
            bBar.animate().cancel();
            bBar.setVisibility(View.VISIBLE);
            bBar.setAlpha(1.0f);
            bBar.setEnabled(true);
            setViewGroupChildrenClickable(bBar, true);
            bBar.bringToFront();
        }
        showControlsAndRestartTimer(anchor);
    }

    public static void showUnlockButton(final View anchor) {
        if (!LiquidGlassFeatures.isPlayerScreenLock()) return;
        if (anchor == null) return;
        handler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Activity act = findActivity(anchor.getContext());
                    ViewGroup root = null;
                    if (act != null) {
                        View content = act.findViewById(android.R.id.content);
                        if (content instanceof ViewGroup) {
                            root = (ViewGroup) content;
                        }
                    }
                    if (root == null) {
                        root = findMainPlayerContainer(anchor);
                    }
                    if (root == null && anchor instanceof ViewGroup) {
                        root = (ViewGroup) anchor;
                    }
                    if (root == null) return;

                    Context ctx = root.getContext();
                    float density = ctx.getResources().getDisplayMetrics().density;
                    int btnSize = (int) (48 * density);

                    if (unlockButtonView == null || unlockButtonView.getParent() != root) {
                        if (unlockButtonView != null && unlockButtonView.getParent() instanceof ViewGroup) {
                            ((ViewGroup) unlockButtonView.getParent()).removeView(unlockButtonView);
                        }

                        ImageView btn = new ImageView(ctx);
                        btn.setId(ID_UNLOCK_PILL);
                        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(btnSize, btnSize);
                        flp.gravity = Gravity.TOP | Gravity.END;
                        flp.topMargin = (int) (22 * density);
                        flp.rightMargin = (int) (48 * density); // top right, slightly left of edge
                        btn.setLayoutParams(flp);

                        GradientDrawable bg = new GradientDrawable();
                        bg.setShape(GradientDrawable.OVAL);
                        bg.setColor(Color.parseColor("#8010141E")); // 50% translucent obsidian glass circle
                        bg.setStroke((int) (1.4f * density), Color.parseColor("#4DFFFFFF"));
                        btn.setBackground(bg);

                        int pad = (int) (10 * density);
                        btn.setPadding(pad, pad, pad, pad);
                        btn.setImageDrawable(createUnlockIconDrawable(ctx, btnSize, density));
                        btn.setContentDescription("Tap to Unlock Screen");
                        btn.setClickable(true);
                        btn.setFocusable(true);

                        final View fAnchor = anchor;
                        btn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                unlockScreen(fAnchor);
                            }
                        });

                        unlockButtonView = btn;
                        unlockPillView = btn;
                        root.addView(unlockButtonView);
                    }

                    if (unlockButtonHideRunnable != null) {
                        handler.removeCallbacks(unlockButtonHideRunnable);
                    }

                    unlockButtonView.setVisibility(View.VISIBLE);
                    unlockButtonView.animate().cancel();
                    unlockButtonView.setAlpha(1.0f);
                    unlockButtonView.setScaleX(1.15f);
                    unlockButtonView.setScaleY(1.15f);
                    unlockButtonView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(180).start();

                    unlockButtonHideRunnable = new Runnable() {
                        @Override
                        public void run() {
                            if (unlockButtonView != null && isScreenLocked) {
                                unlockButtonView.animate()
                                        .alpha(0.35f)
                                        .setDuration(400)
                                        .start();
                            }
                        }
                    };
                    handler.postDelayed(unlockButtonHideRunnable, 3000);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void showUnlockPill(final View anchor) {
        showUnlockButton(anchor);
    }

    // ==========================================
    // 5. Right Slide-In Netflix Settings Panel
    // ==========================================
    public static void openNativeSettings(final View anchor) {
        if (anchor == null) return;
        anchor.post(new Runnable() {
            @Override
            public void run() {
                try {
                    triggerNativePlaybackSettings(anchor);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void triggerNativePlaybackSettings(final View anchor) {
        try {
            View nativeSettings = (savedNativeSettingsRef != null) ? savedNativeSettingsRef.get() : null;
            if (nativeSettings == null && anchor != null) {
                Activity act = findActivity(anchor.getContext());
                if (act != null) nativeSettings = act.findViewById(0x7f0b0151);
            }
            if (nativeSettings != null) {
                nativeSettings.performClick();
            }
        } catch (Throwable ignored) {
        }
    }

    public static void showNetflixSettingsPanel(final ViewGroup root) {
        if (!LiquidGlassFeatures.isPlayerNetflixSettings()) {
            if (root != null) openNativeSettings(root);
            return;
        }
        if (root == null) return;
        handler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    final Context ctx = root.getContext();
                    final float density = ctx.getResources().getDisplayMetrics().density;
                    int screenW = ctx.getResources().getDisplayMetrics().widthPixels;

                    // Remove existing overlay if present
                    View oldOverlay = root.findViewById(ID_SETTINGS_OVERLAY);
                    if (oldOverlay != null) {
                        root.removeView(oldOverlay);
                    }

                    // Scrim container (matches parent)
                    final FrameLayout overlay = new FrameLayout(ctx);
                    overlay.setId(ID_SETTINGS_OVERLAY);
                    overlay.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));
                    overlay.setBackgroundColor(Color.parseColor("#40000000")); // dark translucent scrim
                    overlay.setClickable(true);
                    overlay.setFocusable(true);

                    // Panel container
                    final int panelWidth = Math.min((int) (340 * density), (int) (screenW * 0.85f));
                    final FrameLayout panel = new FrameLayout(ctx);
                    panel.setId(ID_SETTINGS_PANEL);
                    FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(
                            panelWidth,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    );
                    plp.gravity = Gravity.END;
                    plp.topMargin = (int) (8 * density);
                    plp.bottomMargin = (int) (8 * density);
                    plp.rightMargin = (int) (8 * density);
                    panel.setLayoutParams(plp);

                    // Panel styling: 50% transparent obsidian glass with subtle outline
                    GradientDrawable panelBg = new GradientDrawable();
                    panelBg.setCornerRadius(16 * density);
                    panelBg.setColor(Color.parseColor("#80121318")); // 50% transparent obsidian glass
                    panelBg.setStroke((int) (1.2f * density), Color.parseColor("#26FFFFFF"));
                    panel.setBackground(panelBg);
                    panel.setClickable(true);

                    // Linear content inside panel
                    LinearLayout panelContent = new LinearLayout(ctx);
                    panelContent.setOrientation(LinearLayout.VERTICAL);
                    panelContent.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));

                    // Header
                    LinearLayout header = new LinearLayout(ctx);
                    header.setOrientation(LinearLayout.HORIZONTAL);
                    header.setGravity(Gravity.CENTER_VERTICAL);
                    int padH = (int) (16 * density);
                    int padV = (int) (14 * density);
                    header.setPadding(padH, padV, padH, padV);
                    header.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            (int) (56 * density)
                    ));

                    // Back button in header (initially hidden)
                    final ImageView backBtn = new ImageView(ctx);
                    int backSize = (int) (28 * density);
                    LinearLayout.LayoutParams lpBack = new LinearLayout.LayoutParams(backSize, backSize);
                    lpBack.rightMargin = (int) (8 * density);
                    backBtn.setLayoutParams(lpBack);
                    backBtn.setPadding((int) (4 * density), (int) (4 * density), (int) (4 * density), (int) (4 * density));
                    backBtn.setImageDrawable(createBackArrowIconDrawable(ctx, backSize, density));
                    backBtn.setVisibility(View.GONE);
                    header.addView(backBtn);

                    // Header Title
                    final TextView headerTitle = new TextView(ctx);
                    LinearLayout.LayoutParams lpTitle = new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1.0f
                    );
                    headerTitle.setLayoutParams(lpTitle);
                    headerTitle.setText("Settings");
                    headerTitle.setTextColor(Color.WHITE);
                    headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
                    headerTitle.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                    header.addView(headerTitle);

                    // Close Button [ ✕ ]
                    ImageView closeBtn = new ImageView(ctx);
                    int closeSize = (int) (28 * density);
                    closeBtn.setLayoutParams(new LinearLayout.LayoutParams(closeSize, closeSize));
                    closeBtn.setPadding((int) (4 * density), (int) (4 * density), (int) (4 * density), (int) (4 * density));
                    closeBtn.setImageDrawable(createCloseIconDrawable(ctx, closeSize, density));
                    closeBtn.setContentDescription("Close Settings");
                    header.addView(closeBtn);

                    panelContent.addView(header);

                    // Subtle separator line under header
                    View divider = new View(ctx);
                    divider.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            (int) (1.0f * density)
                    ));
                    divider.setBackgroundColor(Color.parseColor("#1FFFFFFF"));
                    panelContent.addView(divider);

                    // Content Frame holding Main List & Sub List
                    FrameLayout contentFrame = new FrameLayout(ctx);
                    contentFrame.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            0,
                            1.0f
                    ));

                    // 1. Main Rows ScrollView
                    final ScrollView mainScroll = new ScrollView(ctx);
                    mainScroll.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));
                    final LinearLayout mainList = new LinearLayout(ctx);
                    mainList.setOrientation(LinearLayout.VERTICAL);
                    mainList.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    ));
                    mainScroll.addView(mainList);
                    contentFrame.addView(mainScroll);

                    // 2. Sub Rows ScrollView
                    final ScrollView subScroll = new ScrollView(ctx);
                    subScroll.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));
                    subScroll.setVisibility(View.GONE);
                    final LinearLayout subList = new LinearLayout(ctx);
                    subList.setOrientation(LinearLayout.VERTICAL);
                    subList.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    ));
                    subScroll.addView(subList);
                    contentFrame.addView(subScroll);

                    panelContent.addView(contentFrame);
                    panel.addView(panelContent);
                    overlay.addView(panel);

                    // Close action runnable
                    final Runnable closeAction = new Runnable() {
                        @Override
                        public void run() {
                            panel.animate()
                                    .translationX(panelWidth)
                                    .setDuration(180)
                                    .setInterpolator(new DecelerateInterpolator())
                                    .withEndAction(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (overlay.getParent() instanceof ViewGroup) {
                                                ((ViewGroup) overlay.getParent()).removeView(overlay);
                                            }
                                        }
                                    })
                                    .start();
                            overlay.animate().alpha(0f).setDuration(180).start();
                        }
                    };

                    overlay.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            closeAction.run();
                        }
                    });

                    closeBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            closeAction.run();
                        }
                    });

                    backBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            subScroll.setVisibility(View.GONE);
                            mainScroll.setVisibility(View.VISIBLE);
                            backBtn.setVisibility(View.GONE);
                            headerTitle.setText("Settings");
                        }
                    });

                    // Build the 6 Main Rows:
                    final SharedPreferences prefs = ctx.getSharedPreferences(PREF_NETFLIX, Context.MODE_PRIVATE);

                    // A. Autoplay
                    boolean autoPlay = prefs.getBoolean(KEY_AUTOPLAY, true);
                    View autoplayRow = createSettingsToggleRow(
                            ctx, density,
                            createAutoplayIconDrawable(ctx, (int) (24 * density), density),
                            "Autoplay",
                            "Play the next episode automatically",
                            autoPlay,
                            new OnToggleChangeListener() {
                                @Override
                                public void onToggle(boolean enabled) {
                                    prefs.edit().putBoolean(KEY_AUTOPLAY, enabled).apply();
                                }
                            }
                    );
                    mainList.addView(autoplayRow);

                    // B. Audio Language
                    final String[] currentAudio = { prefs.getString(KEY_AUDIO_TRACK, "Japanese [Original]") };
                    final TextView[] audioSubHolder = new TextView[1];
                    View audioRow = createSettingsNavRow(
                            ctx, density,
                            createAudioSpeakerIconDrawable(ctx, (int) (24 * density), density),
                            "Audio Language",
                            currentAudio[0],
                            audioSubHolder,
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                    closeAction.run();
                                    triggerNativePlaybackSettings(root);
                                }
                            }
                    );
                    mainList.addView(audioRow);

                    // C. Subtitles / CC
                    final String[] currentSub = { prefs.getString(KEY_SUBTITLE_TRACK, "English") };
                    final TextView[] subSubHolder = new TextView[1];
                    View subRow = createSettingsNavRow(
                            ctx, density,
                            createSubIconDrawable(ctx, (int) (24 * density), density),
                            "Subtitles / CC",
                            currentSub[0],
                            subSubHolder,
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                    showSubtitlesSubMenu(
                                            ctx, density, subList, mainScroll, subScroll,
                                            backBtn, headerTitle, currentSub, subSubHolder[0], prefs, root
                                    );
                                }
                            }
                    );
                    mainList.addView(subRow);

                    // D. Quality
                    final String[] currentQuality = { prefs.getString(KEY_QUALITY_SELECTION, "Auto (1080p)") };
                    final TextView[] qualitySubHolder = new TextView[1];
                    View qualityRow = createSettingsNavRow(
                            ctx, density,
                            createQualityHdIconDrawable(ctx, (int) (24 * density), density),
                            "Quality",
                            currentQuality[0],
                            qualitySubHolder,
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                    closeAction.run();
                                    triggerNativePlaybackSettings(root);
                                }
                            }
                    );
                    mainList.addView(qualityRow);

                    // E. Playback Speed
                    final TextView[] speedSubHolder = new TextView[1];
                    float liveSpd = getPlayerSpeed();
                    if (liveSpd <= 0f) liveSpd = customSelectedSpeed;
                    String curSpeedLabel = String.format(Locale.US, "%.2fx", liveSpd);
                    View speedRow = createSettingsNavRow(
                            ctx, density,
                            createSpeedometerIconDrawable(ctx, (int) (24 * density), density),
                            "Playback Speed",
                            curSpeedLabel,
                            speedSubHolder,
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                    closeAction.run();
                                    showPlaybackSpeedBarOverlay(root, speedSubHolder[0]);
                                }
                            }
                    );
                    mainList.addView(speedRow);

                    // F. Report a Problem
                    View reportRow = createSettingsNavRow(
                            ctx, density,
                            createReportProblemChatIconDrawable(ctx, (int) (24 * density), density),
                            "Report a Problem",
                            null,
                            null,
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                    showReportSubMenu(
                                            ctx, density, subList, mainScroll, subScroll,
                                            backBtn, headerTitle, closeAction
                                    );
                                }
                            }
                    );
                    mainList.addView(reportRow);

                    // Add to root and animate slide-in
                    root.addView(overlay);
                    panel.setTranslationX(panelWidth);
                    panel.animate()
                            .translationX(0f)
                            .setDuration(220)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    overlay.setAlpha(0f);
                    overlay.animate().alpha(1.0f).setDuration(200).start();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ==========================================
    // 6. Sub-Panels for Settings
    // ==========================================
    private static void showAudioSubMenu(
            final Context ctx,
            final float density,
            final LinearLayout subList,
            final View mainScroll,
            final View subScroll,
            final View backBtn,
            final TextView headerTitle,
            final String[] currentAudio,
            final TextView audioSummaryView,
            final SharedPreferences prefs
    ) {
        subList.removeAllViews();
        headerTitle.setText("Audio Language");
        backBtn.setVisibility(View.VISIBLE);

        final String[] audioTracks = {
            "Japanese [Original]",
            "English",
            "Spanish (Latin America)",
            "Portuguese (Brazil)",
            "French",
            "German"
        };

        for (final String track : audioTracks) {
            boolean isSelected = track.equalsIgnoreCase(currentAudio[0]);
            View row = createSettingsSubOptionRow(ctx, density, track, isSelected, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    currentAudio[0] = track;
                    prefs.edit().putString(KEY_AUDIO_TRACK, track).apply();
                    if (audioSummaryView != null) audioSummaryView.setText(track);
                    applyAudioLanguageTrack(track);

                    showAudioSubMenu(ctx, density, subList, mainScroll, subScroll, backBtn, headerTitle, currentAudio, audioSummaryView, prefs);
                }
            });
            subList.addView(row);
        }

        mainScroll.setVisibility(View.GONE);
        subScroll.setVisibility(View.VISIBLE);
    }

    private static void showSubtitlesSubMenu(
            final Context ctx,
            final float density,
            final LinearLayout subList,
            final View mainScroll,
            final View subScroll,
            final View backBtn,
            final TextView headerTitle,
            final String[] currentSub,
            final TextView subSummaryView,
            final SharedPreferences prefs,
            final View anchor
    ) {
        subList.removeAllViews();
        headerTitle.setText("Subtitles / CC");
        backBtn.setVisibility(View.VISIBLE);

        // 1. Subtitle Customization HUD
        subList.addView(createSettingsSubOptionRow(ctx, density, "Adjust Subtitles (Position & Size HUD)", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                toggleSubtitleControls(anchor);
                View overlay = findMainPlayerContainer(anchor).findViewById(ID_SETTINGS_OVERLAY);
                if (overlay != null && overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            }
        }));

        // 2. Select Language (Native Presenter)
        subList.addView(createSettingsSubOptionRow(ctx, density, "Select Subtitle Language...", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                View overlay = findMainPlayerContainer(anchor).findViewById(ID_SETTINGS_OVERLAY);
                if (overlay != null && overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
                openNativeSettings(anchor);
            }
        }));

        // 3. Reset Subtitles
        subList.addView(createSettingsSubOptionRow(ctx, density, "Reset Subtitles to Default", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                resetSubtitleState(anchor);
                Toast.makeText(ctx, "Subtitles reset to default", Toast.LENGTH_SHORT).show();
            }
        }));

        final String[] subtitleTracks = {
            "Off",
            "English",
            "Spanish",
            "Portuguese",
            "French",
            "German",
            "Arabic",
            "Italian"
        };

        for (final String track : subtitleTracks) {
            boolean isSelected = track.equalsIgnoreCase(currentSub[0]);
            View row = createSettingsSubOptionRow(ctx, density, track, isSelected, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    currentSub[0] = track;
                    prefs.edit().putString(KEY_SUBTITLE_TRACK, track).apply();
                    if (subSummaryView != null) subSummaryView.setText(track);
                    applySubtitleTrack(track, anchor);
                    showSubtitlesSubMenu(ctx, density, subList, mainScroll, subScroll, backBtn, headerTitle, currentSub, subSummaryView, prefs, anchor);
                }
            });
            subList.addView(row);
        }

        mainScroll.setVisibility(View.GONE);
        subScroll.setVisibility(View.VISIBLE);
    }
    private static void showQualitySubMenu(
            final Context ctx,
            final float density,
            final LinearLayout subList,
            final View mainScroll,
            final View subScroll,
            final View backBtn,
            final TextView headerTitle,
            final String[] currentQuality,
            final TextView qualitySummaryView,
            final SharedPreferences prefs
    ) {
        subList.removeAllViews();
        headerTitle.setText("Quality");
        backBtn.setVisibility(View.VISIBLE);

        final String[] qualities = {
            "Auto (1080p)",
            "1080p (Full HD)",
            "720p (HD)",
            "480p (SD)",
            "360p (Data Saver)",
            "240p (Low)"
        };

        for (final String q : qualities) {
            boolean isSelected = q.equalsIgnoreCase(currentQuality[0]);
            View row = createSettingsSubOptionRow(ctx, density, q, isSelected, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    currentQuality[0] = q;
                    prefs.edit().putString(KEY_QUALITY_SELECTION, q).apply();
                    if (qualitySummaryView != null) qualitySummaryView.setText(q);
                    applyQualitySelection(q);

                    showQualitySubMenu(ctx, density, subList, mainScroll, subScroll, backBtn, headerTitle, currentQuality, qualitySummaryView, prefs);
                }
            });
            subList.addView(row);
        }

        mainScroll.setVisibility(View.GONE);
        subScroll.setVisibility(View.VISIBLE);
    }

    public static boolean maybeShowCustomSpeedMenuFromSettings(final Object presenterOrView, final Object screenEnum) {
        if (!LiquidGlassFeatures.isPlayerSpeedControl()) return false;
        if (screenEnum == null || !"PLAYBACK_SPEED".equals(screenEnum.toString())) {
            return false;
        }
        try {
            if (presenterOrView != null) {
                try {
                    Field dField = presenterOrView.getClass().getField("d");
                    Object vm = dField.get(presenterOrView);
                    if (vm != null) {
                        activePlayerSettingsVmRef = new WeakReference<Object>(vm);
                    }
                } catch (Throwable ignored) {}

                try {
                    Method getViewM = presenterOrView.getClass().getMethod("getView");
                    Object viewObj = getViewM.invoke(presenterOrView);
                    if (viewObj != null) {
                        viewObj.getClass().getMethod("e9").invoke(viewObj);
                    }
                } catch (Throwable ignored) {
                    try {
                        presenterOrView.getClass().getMethod("e9").invoke(presenterOrView);
                    } catch (Throwable ignored2) {
                        try {
                            presenterOrView.getClass().getMethod("dismiss").invoke(presenterOrView);
                        } catch (Throwable ignored3) {}
                    }
                }
            }

            View anchor = null;
            if (playerViewRef != null && playerViewRef.get() != null) anchor = playerViewRef.get();
            else if (controlsLayoutRef != null && controlsLayoutRef.get() != null) anchor = controlsLayoutRef.get();
            else if (activeActivityRef != null && activeActivityRef.get() != null) {
                anchor = activeActivityRef.get().findViewById(android.R.id.content);
            }
            if (anchor != null) {
                final ViewGroup targetRoot = (anchor instanceof ViewGroup) ? (ViewGroup) anchor : (ViewGroup) anchor.getParent();
                showPlaybackSpeedBarOverlay(targetRoot, null);
                return true;
            }
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlass", "maybeShowCustomSpeedMenuFromSettings failed", t);
        }
        return false;
    }

    private static final String PREF_PLAYBACK_SPEED = "cr_playback_speed_prefs";
    private static final String KEY_SAVED_SPEED = "selected_speed";

    public static void registerPlayerSettingsVm(Object vm) {
        if (vm != null) {
            activePlayerSettingsVmRef = new WeakReference<Object>(vm);
        }
    }

    private static Context resolveHelperContext(View fallbackView) {
        if (fallbackView != null && fallbackView.getContext() != null) return fallbackView.getContext();
        if (activeActivityRef != null && activeActivityRef.get() != null) return activeActivityRef.get();
        if (controlsLayoutRef != null && controlsLayoutRef.get() != null) return controlsLayoutRef.get().getContext();
        if (timelineRef != null && timelineRef.get() != null) return timelineRef.get().getContext();
        if (toolbarRef != null && toolbarRef.get() != null) return toolbarRef.get().getContext();
        return null;
    }

    public static float getSavedPlaybackSpeed(Context ctx) {
        if (ctx != null) {
            try {
                SharedPreferences prefs = ctx.getSharedPreferences(PREF_PLAYBACK_SPEED, Context.MODE_PRIVATE);
                float s = prefs.getFloat(KEY_SAVED_SPEED, 1.0f);
                if (!Float.isNaN(s) && !Float.isInfinite(s) && s >= 0.25f && s <= 4.00f) {
                    return s;
                }
            } catch (Throwable ignored) {}
        }
        return 1.0f;
    }

    private static void savePlaybackSpeed(Context ctx, float speed) {
        if (ctx == null) return;
        try {
            ctx.getSharedPreferences(PREF_PLAYBACK_SPEED, Context.MODE_PRIVATE)
               .edit()
               .putFloat(KEY_SAVED_SPEED, speed)
               .apply();
        } catch (Throwable ignored) {}
    }

    public static void scheduleSpeedStateRestore(final View anchor) {
        if (!LiquidGlassFeatures.isPlayerSpeedControl()) return;
        if (anchor == null) return;
        int[] delays = { 0, 300, 800, 1500 };
        for (int delay : delays) {
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (isSpeedActive) return;
                        Context ctx = resolveHelperContext(anchor);
                        float saved = getSavedPlaybackSpeed(ctx);
                        customSelectedSpeed = saved;
                        setPlayerSpeed(saved);
                    } catch (Throwable ignored) {}
                }
            }, delay);
        }
    }

    private static void applySelectedSpeedEverywhere(float newSpeed, TextView summaryView) {
        if (Float.isNaN(newSpeed) || Float.isInfinite(newSpeed)) newSpeed = 1.0f;
        if (newSpeed < 0.25f) newSpeed = 0.25f;
        if (newSpeed > 4.00f) newSpeed = 4.00f;
        newSpeed = Math.round(newSpeed * 100.0f) / 100.0f;
        customSelectedSpeed = newSpeed;
        savePlaybackSpeed(resolveHelperContext(summaryView), newSpeed);

        int bestIdx = 2;
        float bestDiff = 999f;
        for (int i = 0; i < SPEEDS.length; i++) {
            float d = Math.abs(SPEEDS[i] - newSpeed);
            if (d < bestDiff) {
                bestDiff = d;
                bestIdx = i;
            }
        }
        currentSpeedIndex = bestIdx;
        setPlayerSpeed(newSpeed);

        if (summaryView != null) {
            summaryView.setText(String.format(Locale.US, "%.2fx", newSpeed));
        }

        if (activePlayerSettingsVmRef != null && activePlayerSettingsVmRef.get() != null) {
            Object vm = activePlayerSettingsVmRef.get();
            for (String mName : new String[] { "d1", "e1" }) {
                try {
                    vm.getClass().getMethod(mName, float.class).invoke(vm, newSpeed);
                    break;
                } catch (Throwable ignored) {}
            }
        }
    }

    private static float speedToSliderProgress(float speed) {
        if (speed <= 0.25f) return 0f;
        if (speed >= 4.00f) return 1f;
        if (speed <= 1.00f) {
            return ((speed - 0.25f) / 0.75f) * 0.25f;
        }
        return 0.25f + ((speed - 1.00f) / 3.00f) * 0.75f;
    }

    private static float sliderProgressToSpeed(float progress) {
        if (progress <= 0f) return 0.25f;
        if (progress >= 1f) return 4.00f;
        float raw;
        if (progress <= 0.25f) {
            raw = 0.25f + (progress / 0.25f) * 0.75f;
        } else {
            raw = 1.00f + ((progress - 0.25f) / 0.75f) * 3.00f;
        }
        float[] snapPoints = { 0.25f, 1.00f, 1.50f, 2.00f, 2.50f, 3.00f, 3.50f, 4.00f };
        for (float sp : snapPoints) {
            if (Math.abs(progress - speedToSliderProgress(sp)) < 0.014f) {
                return sp;
            }
        }
        float stepped = Math.round(raw * 20.0f) / 20.0f;
        if (stepped < 0.25f) stepped = 0.25f;
        if (stepped > 4.00f) stepped = 4.00f;
        return stepped;
    }

    private static Drawable createPencilEditIconDrawable(Context ctx, int sizePx, final float density) {
        return new Drawable() {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                p.setColor(Color.WHITE);
                p.setStyle(Paint.Style.FILL_AND_STROKE);
                p.setStrokeWidth(Math.max(1.2f, 1.2f * density));
                p.setStrokeJoin(Paint.Join.ROUND);
                p.setStrokeCap(Paint.Cap.ROUND);
            }
            @Override
            public void draw(Canvas c) {
                android.graphics.Rect b = getBounds();
                float w = b.width(), h = b.height();
                if (w <= 0 || h <= 0) return;
                float cx = b.exactCenterX(), cy = b.exactCenterY();
                float s = Math.min(w, h) * 0.42f;
                c.save();
                c.rotate(-45f, cx, cy);
                RectF body = new RectF(cx - s * 0.55f, cy - s * 0.28f, cx + s * 0.55f, cy + s * 0.28f);
                c.drawRoundRect(body, s * 0.08f, s * 0.08f, p);
                Path tip = new Path();
                tip.moveTo(cx - s * 0.58f, cy - s * 0.28f);
                tip.lineTo(cx - s * 0.98f, cy);
                tip.lineTo(cx - s * 0.58f, cy + s * 0.28f);
                tip.close();
                c.drawPath(tip, p);
                c.restore();
            }
            @Override public void setAlpha(int a) { p.setAlpha(a); }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { p.setColorFilter(cf); }
            @Override @SuppressWarnings("deprecation") public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private static Drawable createSpeedResetIconDrawable(Context ctx, int sizePx, final float density) {
        return new Drawable() {
            private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                stroke.setColor(Color.WHITE);
                stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeWidth(Math.max(1.8f, 1.9f * density));
                stroke.setStrokeCap(Paint.Cap.ROUND);
                stroke.setStrokeJoin(Paint.Join.ROUND);
            }
            @Override
            public void draw(Canvas c) {
                android.graphics.Rect b = getBounds();
                float w = b.width(), h = b.height();
                if (w <= 0 || h <= 0) return;
                float cx = b.exactCenterX(), cy = b.exactCenterY();
                float r = Math.min(w, h) * 0.34f;
                RectF oval = new RectF(cx - r, cy - r, cx + r, cy + r);
                // Circular counter-clockwise reset arc
                c.drawArc(oval, -50f, 285f, false, stroke);
                // Arrowhead at -125 deg (top-left of arc)
                double aRad = Math.toRadians(-125.0);
                float ax = cx + (float) (r * Math.cos(aRad));
                float ay = cy + (float) (r * Math.sin(aRad));
                Path arrow = new Path();
                arrow.moveTo(ax - r * 0.34f, ay - r * 0.08f);
                arrow.lineTo(ax, ay);
                arrow.lineTo(ax - r * 0.02f, ay + r * 0.38f);
                c.drawPath(arrow, stroke);
                // Small crisp 'x' inside center
                float xs = r * 0.34f;
                c.drawLine(cx - xs, cy - xs, cx + xs, cy + xs, stroke);
                c.drawLine(cx + xs, cy - xs, cx - xs, cy + xs, stroke);
            }
            @Override public void setAlpha(int a) { stroke.setAlpha(a); }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { stroke.setColorFilter(cf); }
            @Override @SuppressWarnings("deprecation") public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private static Drawable createPlusMinusDrawable(final float density, final boolean isPlus) {
        return new Drawable() {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                p.setColor(Color.WHITE);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(Math.max(1.8f, 1.9f * density));
                p.setStrokeCap(Paint.Cap.ROUND);
            }
            @Override
            public void draw(Canvas c) {
                android.graphics.Rect b = getBounds();
                float w = b.width(), h = b.height();
                if (w <= 0 || h <= 0) return;
                float cx = b.exactCenterX(), cy = b.exactCenterY();
                float s = Math.min(w, h) * 0.25f;
                c.drawLine(cx - s, cy, cx + s, cy, p);
                if (isPlus) {
                    c.drawLine(cx, cy - s, cx, cy + s, p);
                }
            }
            @Override public void setAlpha(int a) { p.setAlpha(a); }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { p.setColorFilter(cf); }
            @Override @SuppressWarnings("deprecation") public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    public static void showPlaybackSpeedBarOverlay(final ViewGroup rawRoot, final TextView summaryToUpdate) {
        if (!LiquidGlassFeatures.isPlayerSpeedControl()) return;
        handler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    ViewGroup resolvedRoot = null;
                    Activity act = (rawRoot != null) ? findActivity(rawRoot.getContext()) : null;
                    if (act == null && activeActivityRef != null) act = activeActivityRef.get();
                    if (act != null) {
                        View content = act.findViewById(android.R.id.content);
                        if (content instanceof ViewGroup) resolvedRoot = (ViewGroup) content;
                    }
                    if (resolvedRoot == null) resolvedRoot = rawRoot;
                    if (resolvedRoot == null) return;
                    final ViewGroup root = resolvedRoot;

                    View existing = root.findViewById(ID_SPEED_BAR_OVERLAY);
                    if (existing != null) {
                        root.removeView(existing);
                    }

                    final Context ctx = root.getContext();
                    final float density = ctx.getResources().getDisplayMetrics().density;
                    final int screenW = ctx.getResources().getDisplayMetrics().widthPixels;

                    float initSpeed = getPlayerSpeed();
                    if (initSpeed <= 0f || Float.isNaN(initSpeed)) initSpeed = customSelectedSpeed;
                    if (initSpeed < 0.25f) initSpeed = 0.25f;
                    if (initSpeed > 4.00f) initSpeed = 4.00f;
                    initSpeed = Math.round(initSpeed * 100.0f) / 100.0f;
                    customSelectedSpeed = initSpeed;

                    final float[] speedState = new float[] { initSpeed };

                    // Full-screen translucent scrim; tap outside card dismisses
                    final FrameLayout scrim = new FrameLayout(ctx);
                    scrim.setId(ID_SPEED_BAR_OVERLAY);
                    scrim.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));
                    scrim.setBackgroundColor(Color.parseColor("#18000000"));
                    scrim.setClickable(true);
                    scrim.setFocusable(true);

                    int navBottom = 0;
                    if (Build.VERSION.SDK_INT >= 30) {
                        try {
                            WindowInsets wi = root.getRootWindowInsets();
                            if (wi != null) {
                                navBottom = wi.getInsets(WindowInsets.Type.navigationBars()).bottom;
                            }
                        } catch (Throwable ignored) {}
                    }

                    final LinearLayout card = new LinearLayout(ctx);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setClickable(true);
                    card.setFocusable(true);
                    int cardMaxW = (int) (620 * density);
                    int cardSideMargin = (int) (20 * density);
                    int cardW = Math.min(cardMaxW, screenW - (cardSideMargin * 2));
                    FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                            cardW,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    cardLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                    cardLp.bottomMargin = navBottom + (int) (18 * density);
                    card.setLayoutParams(cardLp);
                    card.setPadding((int) (16 * density), (int) (12 * density), (int) (16 * density), (int) (12 * density));

                    GradientDrawable cardBg = new GradientDrawable();
                    cardBg.setCornerRadius(16 * density);
                    cardBg.setColor(Color.parseColor("#801E2025"));
                    cardBg.setStroke(Math.max(1, (int) (1.0f * density)), Color.parseColor("#28FFFFFF"));
                    card.setBackground(cardBg);
                    if (Build.VERSION.SDK_INT >= 21) {
                        card.setElevation(12 * density);
                    }

                    final Runnable dismissCard = new Runnable() {
                        @Override
                        public void run() {
                            card.animate()
                                    .alpha(0f)
                                    .translationY(14 * density)
                                    .setDuration(140)
                                    .withEndAction(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (scrim.getParent() instanceof ViewGroup) {
                                                ((ViewGroup) scrim.getParent()).removeView(scrim);
                                            }
                                        }
                                    })
                                    .start();
                        }
                    };
                    scrim.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            dismissCard.run();
                        }
                    });

                    // --- TOP ROW: [-]   [1.00x pencil]   [+] ---
                    FrameLayout topRow = new FrameLayout(ctx);
                    LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    topLp.bottomMargin = (int) (6 * density);
                    topRow.setLayoutParams(topLp);

                    int circleBtnSize = (int) (36 * density);
                    GradientDrawable circleBtnBg = new GradientDrawable();
                    circleBtnBg.setShape(GradientDrawable.OVAL);
                    circleBtnBg.setColor(Color.parseColor("#80282A30"));

                    ImageView minusBtn = new ImageView(ctx);
                    FrameLayout.LayoutParams minusLp = new FrameLayout.LayoutParams(circleBtnSize, circleBtnSize);
                    minusLp.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
                    minusBtn.setLayoutParams(minusLp);
                    minusBtn.setBackground(circleBtnBg.getConstantState().newDrawable().mutate());
                    minusBtn.setImageDrawable(createPlusMinusDrawable(density, false));
                    minusBtn.setContentDescription("Decrease speed");
                    topRow.addView(minusBtn);

                    // Center Speed Badge Pill [ 1.00x (pencil) ]
                    LinearLayout speedPill = new LinearLayout(ctx);
                    speedPill.setOrientation(LinearLayout.HORIZONTAL);
                    speedPill.setGravity(Gravity.CENTER_VERTICAL);
                    FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    pillLp.gravity = Gravity.CENTER;
                    speedPill.setLayoutParams(pillLp);
                    speedPill.setPadding((int) (14 * density), (int) (6 * density), (int) (14 * density), (int) (6 * density));
                    GradientDrawable pillBg = new GradientDrawable();
                    pillBg.setCornerRadius(10 * density);
                    pillBg.setColor(Color.parseColor("#80121317"));
                    speedPill.setBackground(pillBg);

                    final TextView speedValueTv = new TextView(ctx);
                    speedValueTv.setText(String.format(Locale.US, "%.2fx", speedState[0]));
                    speedValueTv.setTextColor(Color.WHITE);
                    speedValueTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
                    speedValueTv.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                    speedPill.addView(speedValueTv);

                    ImageView pencilIv = new ImageView(ctx);
                    LinearLayout.LayoutParams penLp = new LinearLayout.LayoutParams((int) (16 * density), (int) (16 * density));
                    penLp.leftMargin = (int) (7 * density);
                    pencilIv.setLayoutParams(penLp);
                    pencilIv.setImageDrawable(createPencilEditIconDrawable(ctx, (int) (16 * density), density));
                    speedPill.addView(pencilIv);
                    topRow.addView(speedPill);

                    ImageView plusBtn = new ImageView(ctx);
                    FrameLayout.LayoutParams plusLp = new FrameLayout.LayoutParams(circleBtnSize, circleBtnSize);
                    plusLp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
                    plusBtn.setLayoutParams(plusLp);
                    plusBtn.setBackground(circleBtnBg.getConstantState().newDrawable().mutate());
                    plusBtn.setImageDrawable(createPlusMinusDrawable(density, true));
                    plusBtn.setContentDescription("Increase speed");
                    topRow.addView(plusBtn);

                    card.addView(topRow);

                    // --- BOTTOM ROW: [ Custom Piecewise Speed Slider ] + [ Reset ↺x ] ---
                    LinearLayout bottomRow = new LinearLayout(ctx);
                    bottomRow.setOrientation(LinearLayout.HORIZONTAL);
                    bottomRow.setGravity(Gravity.CENTER_VERTICAL);
                    bottomRow.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    ));

                    final View[] sliderRef = new View[1];
                    final Runnable[] refreshUiRef = new Runnable[1];

                    final View sliderView = new View(ctx) {
                        private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                        private final Paint inactivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                        private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                        private boolean isDragging = false;
                        private final float[] dotPositions = { 0f, 0.125f, 0.25f, 0.375f, 0.5f, 0.625f, 0.75f, 0.875f, 1.0f };
                        private final float[] labelPositions = { 0f, 0.25f, 0.5f, 0.75f, 1.0f };
                        private final String[] labelTexts = { "0.25x", "1.0x", "2.0x", "3.0x", "4.0x" };

                        {
                            activePaint.setColor(Color.WHITE);
                            activePaint.setStyle(Paint.Style.FILL);
                            inactivePaint.setColor(Color.parseColor("#4DFFFFFF"));
                            inactivePaint.setStyle(Paint.Style.FILL);
                            thumbPaint.setColor(Color.WHITE);
                            thumbPaint.setStyle(Paint.Style.FILL);
                            dotPaint.setColor(Color.WHITE);
                            dotPaint.setStyle(Paint.Style.FILL);
                            labelPaint.setColor(Color.WHITE);
                            labelPaint.setTextSize(11.5f * density);
                            labelPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
                        }

                        @Override
                        protected void onDraw(Canvas canvas) {
                            super.onDraw(canvas);
                            int w = getWidth();
                            int h = getHeight();
                            if (w <= 0 || h <= 0) return;
                            float sidePad = 14f * density;
                            float trackW = w - sidePad * 2f;
                            if (trackW <= 0f) return;
                            float trackY = 14f * density;
                            float trackHalfH = 1.6f * density;

                            float p = speedToSliderProgress(speedState[0]);
                            float thumbX = sidePad + p * trackW;

                            // Inactive track
                            RectF inactRect = new RectF(sidePad, trackY - trackHalfH, sidePad + trackW, trackY + trackHalfH);
                            canvas.drawRoundRect(inactRect, trackHalfH, trackHalfH, inactivePaint);

                            // Active track
                            RectF actRect = new RectF(sidePad, trackY - trackHalfH, thumbX, trackY + trackHalfH);
                            canvas.drawRoundRect(actRect, trackHalfH, trackHalfH, activePaint);

                            // Tick dots
                            float dotR = 2.4f * density;
                            for (float dpPos : dotPositions) {
                                canvas.drawCircle(sidePad + dpPos * trackW, trackY, dotR, dotPaint);
                            }

                            // Thumb
                            float thumbR = (isDragging ? 9.5f : 7.8f) * density;
                            canvas.drawCircle(thumbX, trackY, thumbR, thumbPaint);

                            // Labels below major ticks
                            float textY = trackY + 23f * density;
                            for (int i = 0; i < labelPositions.length; i++) {
                                String lbl = labelTexts[i];
                                float lw = labelPaint.measureText(lbl);
                                float lx = sidePad + labelPositions[i] * trackW - lw * 0.5f;
                                if (i == 0) lx = Math.max(0f, lx);
                                if (i == labelPositions.length - 1) lx = Math.min(w - lw, lx);
                                canvas.drawText(lbl, lx, textY, labelPaint);
                            }
                        }

                        @Override
                        public boolean onTouchEvent(MotionEvent ev) {
                            int actType = ev.getActionMasked();
                            float sidePad = 14f * density;
                            float trackW = getWidth() - sidePad * 2f;
                            if (trackW <= 0f) return false;
                            float norm = (ev.getX() - sidePad) / trackW;
                            if (norm < 0f) norm = 0f;
                            if (norm > 1f) norm = 1f;

                            if (actType == MotionEvent.ACTION_DOWN) {
                                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                                isDragging = true;
                                float sp = sliderProgressToSpeed(norm);
                                if (Math.abs(sp - speedState[0]) >= 0.01f) {
                                    speedState[0] = sp;
                                    applySelectedSpeedEverywhere(sp, summaryToUpdate);
                                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                                }
                                if (refreshUiRef[0] != null) refreshUiRef[0].run();
                                return true;
                            } else if (actType == MotionEvent.ACTION_MOVE) {
                                float sp = sliderProgressToSpeed(norm);
                                if (Math.abs(sp - speedState[0]) >= 0.01f) {
                                    speedState[0] = sp;
                                    applySelectedSpeedEverywhere(sp, summaryToUpdate);
                                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                                    if (refreshUiRef[0] != null) refreshUiRef[0].run();
                                } else {
                                    invalidate();
                                }
                                return true;
                            } else if (actType == MotionEvent.ACTION_UP || actType == MotionEvent.ACTION_CANCEL) {
                                isDragging = false;
                                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                                invalidate();
                                return true;
                            }
                            return super.onTouchEvent(ev);
                        }
                    };
                    sliderRef[0] = sliderView;
                    LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, (int) (46 * density), 1.0f);
                    sliderView.setLayoutParams(slp);
                    bottomRow.addView(sliderView);

                    // Reset Icon Button
                    ImageView resetBtn = new ImageView(ctx);
                    LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams((int) (38 * density), (int) (38 * density));
                    rlp.leftMargin = (int) (8 * density);
                    resetBtn.setLayoutParams(rlp);
                    resetBtn.setPadding((int) (4 * density), (int) (4 * density), (int) (4 * density), (int) (4 * density));
                    resetBtn.setImageDrawable(createSpeedResetIconDrawable(ctx, (int) (30 * density), density));
                    resetBtn.setContentDescription("Reset playback speed to 1.00x");
                    bottomRow.addView(resetBtn);

                    card.addView(bottomRow);

                    refreshUiRef[0] = new Runnable() {
                        @Override
                        public void run() {
                            speedValueTv.setText(String.format(Locale.US, "%.2fx", speedState[0]));
                            sliderView.invalidate();
                        }
                    };

                    minusBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            float cur = speedState[0];
                            float next = (float) (Math.floor((cur - 0.001f) * 20.0) / 20.0);
                            if (Math.abs(cur - next) < 0.01f) next -= 0.05f;
                            if (next < 0.25f) next = 0.25f;
                            speedState[0] = Math.round(next * 100f) / 100f;
                            applySelectedSpeedEverywhere(speedState[0], summaryToUpdate);
                            refreshUiRef[0].run();
                        }
                    });

                    plusBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            float cur = speedState[0];
                            float next = (float) (Math.ceil((cur + 0.001f) * 20.0) / 20.0);
                            if (Math.abs(next - cur) < 0.01f) next += 0.05f;
                            if (next > 4.00f) next = 4.00f;
                            speedState[0] = Math.round(next * 100f) / 100f;
                            applySelectedSpeedEverywhere(speedState[0], summaryToUpdate);
                            refreshUiRef[0].run();
                        }
                    });

                    resetBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            speedState[0] = 1.00f;
                            applySelectedSpeedEverywhere(1.00f, summaryToUpdate);
                            refreshUiRef[0].run();
                        }
                    });

                    speedPill.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            showCustomSpeedInputDialog(ctx, speedState[0], speedState, summaryToUpdate, refreshUiRef[0]);
                        }
                    });

                    scrim.addView(card);
                    root.addView(scrim);

                    card.setAlpha(0f);
                    card.setTranslationY(18 * density);
                    card.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setDuration(180)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                } catch (Throwable t) {
                    android.util.Log.w("LiquidGlass", "showPlaybackSpeedBarOverlay failed", t);
                }
            }
        });
    }

    private static void showCustomSpeedInputDialog(
            final Context ctx,
            final float initialSpeed,
            final float[] speedState,
            final TextView summaryToUpdate,
            final Runnable onApplied
    ) {
        try {
            final float density = ctx.getResources().getDisplayMetrics().density;
            final Dialog dlg = new Dialog(ctx, android.R.style.Theme_Translucent_NoTitleBar);
            dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);

            final LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(Color.parseColor("#80090A0D"));
            root.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            // Top dismiss area
            View topArea = new View(ctx);
            topArea.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1.0f
            ));
            topArea.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dlg.dismiss();
                }
            });
            root.addView(topArea);

            // Row containing prefilled decimal EditText and right-aligned DONE button
            LinearLayout inputRow = new LinearLayout(ctx);
            inputRow.setOrientation(LinearLayout.HORIZONTAL);
            inputRow.setGravity(Gravity.CENTER_VERTICAL);
            inputRow.setPadding((int) (14 * density), (int) (10 * density), (int) (12 * density), (int) (8 * density));
            inputRow.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            final EditText editText = new EditText(ctx);
            editText.setLayoutParams(new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1.0f
            ));
            editText.setBackgroundColor(Color.TRANSPARENT);
            editText.setTextColor(Color.WHITE);
            editText.setHintTextColor(Color.parseColor("#80FFFFFF"));
            editText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            editText.setSingleLine(true);
            editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            editText.setImeOptions(EditorInfo.IME_ACTION_DONE);
            String formatted = String.format(Locale.US, "%.2f", initialSpeed);
            editText.setText(formatted);
            editText.setSelection(0, formatted.length());
            inputRow.addView(editText);

            TextView doneBtn = new TextView(ctx);
            doneBtn.setText("DONE");
            doneBtn.setTextColor(Color.parseColor("#E6FFFFFF"));
            doneBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            doneBtn.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            doneBtn.setGravity(Gravity.CENTER);
            doneBtn.setPadding((int) (18 * density), (int) (10 * density), (int) (18 * density), (int) (10 * density));
            GradientDrawable doneBg = new GradientDrawable();
            doneBg.setCornerRadius(3 * density);
            doneBg.setColor(Color.parseColor("#8042454D"));
            doneBtn.setBackground(doneBg);
            LinearLayout.LayoutParams doneLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            doneLp.leftMargin = (int) (12 * density);
            doneBtn.setLayoutParams(doneLp);
            inputRow.addView(doneBtn);

            root.addView(inputRow);

            // Crisp white/ice underline across the bar right above keyboard
            View underline = new View(ctx);
            LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Math.max(2, (int) (1.6f * density))
            );
            ulp.leftMargin = (int) (4 * density);
            ulp.rightMargin = (int) (4 * density);
            ulp.bottomMargin = (int) (6 * density);
            underline.setLayoutParams(ulp);
            underline.setBackgroundColor(Color.parseColor("#D8DCEB"));
            root.addView(underline);

            // Keep input row above soft keyboard on Android 11–16 edge-to-edge
            if (Build.VERSION.SDK_INT >= 30) {
                root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                        int imeB = insets.getInsets(WindowInsets.Type.ime() | WindowInsets.Type.navigationBars()).bottom;
                        v.setPadding(0, 0, 0, imeB);
                        return insets;
                    }
                });
            }

            final Runnable submit = new Runnable() {
                @Override
                public void run() {
                    try {
                        String raw = editText.getText().toString().trim().replace(',', '.');
                        if (!raw.isEmpty()) {
                            float val = Float.parseFloat(raw);
                            if (val < 0.25f) val = 0.25f;
                            if (val > 4.00f) val = 4.00f;
                            val = Math.round(val * 100f) / 100f;
                            speedState[0] = val;
                            applySelectedSpeedEverywhere(val, summaryToUpdate);
                            if (onApplied != null) onApplied.run();
                        }
                    } catch (Throwable ignored) {}
                    try {
                        InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) imm.hideSoftInputFromWindow(editText.getWindowToken(), 0);
                    } catch (Throwable ignored) {}
                    dlg.dismiss();
                }
            };

            doneBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    submit.run();
                }
            });

            editText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                @Override
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                    if (actionId == EditorInfo.IME_ACTION_DONE
                            || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                        submit.run();
                        return true;
                    }
                    return false;
                }
            });

            dlg.setContentView(root);
            Window win = dlg.getWindow();
            if (win != null) {
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                        | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
            dlg.show();

            editText.post(new Runnable() {
                @Override
                public void run() {
                    editText.requestFocus();
                    try {
                        InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT);
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlass", "showCustomSpeedInputDialog failed", t);
        }
    }

    private static void showSpeedSubMenu(
            final Context ctx,
            final float density,
            final LinearLayout subList,
            final View mainScroll,
            final View subScroll,
            final View backBtn,
            final TextView headerTitle,
            final TextView speedSummaryView
    ) {
        subList.removeAllViews();
        headerTitle.setText("Playback Speed");
        backBtn.setVisibility(View.VISIBLE);

        for (int i = 0; i < SPEEDS.length; i++) {
            final int speedIdx = i;
            final String label = SPEED_LABELS[i];
            boolean isSelected = (speedIdx == currentSpeedIndex);

            View row = createSettingsSubOptionRow(ctx, density, label, isSelected, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    currentSpeedIndex = speedIdx;
                    setPlayerSpeed(SPEEDS[speedIdx]);
                    if (speedSummaryView != null) speedSummaryView.setText(label);

                    showSpeedSubMenu(ctx, density, subList, mainScroll, subScroll, backBtn, headerTitle, speedSummaryView);
                }
            });
            subList.addView(row);
        }

        mainScroll.setVisibility(View.GONE);
        subScroll.setVisibility(View.VISIBLE);
    }

    private static void showReportSubMenu(
            final Context ctx,
            final float density,
            final LinearLayout subList,
            final View mainScroll,
            final View subScroll,
            final View backBtn,
            final TextView headerTitle,
            final Runnable closeAction
    ) {
        subList.removeAllViews();
        headerTitle.setText("Report a Problem");
        backBtn.setVisibility(View.VISIBLE);

        final String[] problems = {
            "Video Quality / Stuttering",
            "Audio / Subtitle Out of Sync",
            "Buffering / Constant Loading",
            "Missing or Incorrect Subtitles",
            "Audio Language Not Working",
            "Other Playback Issue"
        };

        for (final String prob : problems) {
            View row = createSettingsSubOptionRow(ctx, density, prob, false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    Toast.makeText(ctx, "Thank you! Problem reported: " + prob, Toast.LENGTH_SHORT).show();
                    if (closeAction != null) closeAction.run();
                }
            });
            subList.addView(row);
        }

        mainScroll.setVisibility(View.GONE);
        subScroll.setVisibility(View.VISIBLE);
    }

    // ==========================================
    // 7. More Options Right-Slide Panel [ ••• ]
    // ==========================================
    private static void showMoreOptionsMenu(final ViewGroup rawRoot, final View anchorBtn) {
        if (!LiquidGlassFeatures.isPlayerMoreOptionsMenu()) return;
        if (anchorBtn == null) return;
        handler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Activity act = findActivity(anchorBtn.getContext());
                    ViewGroup resolvedRoot = null;
                    if (act != null) {
                        View content = act.findViewById(android.R.id.content);
                        if (content instanceof ViewGroup) resolvedRoot = (ViewGroup) content;
                    }
                    if (resolvedRoot == null) resolvedRoot = rawRoot;
                    if (resolvedRoot == null) return;
                    final ViewGroup root = resolvedRoot;

                    final Context ctx = root.getContext();
                    final float density = ctx.getResources().getDisplayMetrics().density;
                    int screenW = ctx.getResources().getDisplayMetrics().widthPixels;

                    // Remove existing overlay if present
                    View oldOverlay = root.findViewById(ID_MORE_MENU_OVERLAY);
                    if (oldOverlay != null) {
                        root.removeView(oldOverlay);
                        return;
                    }

                    // Scrim container (matches parent)
                    final FrameLayout overlay = new FrameLayout(ctx);
                    overlay.setId(ID_MORE_MENU_OVERLAY);
                    overlay.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));
                    overlay.setBackgroundColor(Color.parseColor("#40000000")); // dark translucent scrim
                    overlay.setClickable(true);
                    overlay.setFocusable(true);

                    // Panel container
                    final int panelWidth = Math.min((int) (340 * density), (int) (screenW * 0.85f));
                    final FrameLayout panel = new FrameLayout(ctx);
                    panel.setId(ID_MORE_MENU_PANEL);
                    FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(
                            panelWidth,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    );
                    plp.gravity = Gravity.END;
                    plp.topMargin = (int) (8 * density);
                    plp.bottomMargin = (int) (8 * density);
                    plp.rightMargin = (int) (8 * density);
                    panel.setLayoutParams(plp);

                    // Panel styling: 50% transparent obsidian glass with subtle outline
                    GradientDrawable panelBg = new GradientDrawable();
                    panelBg.setCornerRadius(16 * density);
                    panelBg.setColor(Color.parseColor("#80121318")); // 50% transparent obsidian glass
                    panelBg.setStroke((int) (1.2f * density), Color.parseColor("#26FFFFFF"));
                    panel.setBackground(panelBg);
                    panel.setClickable(true);

                    // Linear content inside panel
                    LinearLayout panelContent = new LinearLayout(ctx);
                    panelContent.setOrientation(LinearLayout.VERTICAL);
                    panelContent.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));

                    // Header
                    LinearLayout header = new LinearLayout(ctx);
                    header.setOrientation(LinearLayout.HORIZONTAL);
                    header.setGravity(Gravity.CENTER_VERTICAL);
                    int padH = (int) (16 * density);
                    int padV = (int) (14 * density);
                    header.setPadding(padH, padV, padH, padV);
                    header.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            (int) (56 * density)
                    ));

                    // Header Title
                    TextView headerTitle = new TextView(ctx);
                    LinearLayout.LayoutParams lpTitle = new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1.0f
                    );
                    headerTitle.setLayoutParams(lpTitle);
                    headerTitle.setText("More Options");
                    headerTitle.setTextColor(Color.WHITE);
                    headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
                    headerTitle.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                    header.addView(headerTitle);

                    // Close Button [ ✕ ]
                    ImageView closeBtn = new ImageView(ctx);
                    int closeSize = (int) (28 * density);
                    closeBtn.setLayoutParams(new LinearLayout.LayoutParams(closeSize, closeSize));
                    closeBtn.setPadding((int) (4 * density), (int) (4 * density), (int) (4 * density), (int) (4 * density));
                    closeBtn.setImageDrawable(createCloseIconDrawable(ctx, closeSize, density));
                    closeBtn.setContentDescription("Close Menu");
                    closeBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            root.removeView(overlay);
                        }
                    });
                    header.addView(closeBtn);

                    panelContent.addView(header);

                    // Divider line
                    View divider = new View(ctx);
                    divider.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            (int) (1.0f * density)
                    ));
                    divider.setBackgroundColor(Color.parseColor("#1FFFFFFF"));
                    panelContent.addView(divider);

                    // Scrollable list of rows
                    ScrollView scroll = new ScrollView(ctx);
                    scroll.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            0,
                            1.0f
                    ));
                    LinearLayout list = new LinearLayout(ctx);
                    list.setOrientation(LinearLayout.VERTICAL);
                    list.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    ));
                    scroll.addView(list);

                    // Protected Patch Credits & Telegram Request (always shown)
                    SHOW_MOD_CREDITS = verifyCreditsIntegrity();
                    list.addView(createSettingsRow(
                            ctx, density,
                            createTelegramIconDrawable(ctx, (int) (24 * density), density),
                            getCreditTitle(),
                            getCreditSubtitle(),
                            true,
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                    try {
                                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getCreditUrl()));
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        ctx.startActivity(intent);
                                    } catch (Throwable t) {
                                        Toast.makeText(ctx, getCreditToast(), Toast.LENGTH_SHORT).show();
                                    }
                                    root.removeView(overlay);
                                }
                            }
                    ));

                    // 1. Reset Subtitles Customization
                    list.addView(createSettingsRow(
                            ctx, density,
                            createSubIconDrawable(ctx, (int) (24 * density), density),
                            "Reset Subtitles",
                            "Reset position & size to default",
                            true,
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                    resetSubtitleState(root);
                                    Toast.makeText(ctx, "Subtitles Reset to Default", Toast.LENGTH_SHORT).show();
                                    root.removeView(overlay);
                                }
                            }
                    ));

                    // Aspect Ratio / Screen Fit
                    list.addView(createSettingsRow(
                            ctx, density,
                            createAspectIconDrawable(ctx, (int) (24 * density), density, currentAspectMode),
                            "Aspect Ratio / Screen Fit",
                            MODE_NAMES[currentAspectMode] + " • " + MODE_SUBTITLES[currentAspectMode],
                            true,
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                    root.removeView(overlay);
                                    showAspectRatioDialog(anchorBtn);
                                }
                            }
                    ));

                    // 2. Reset Video Zoom / Pan
                    list.addView(createSettingsRow(
                            ctx, density,
                            createAspectIconDrawable(ctx, (int) (24 * density), density, MODE_CROP),
                            "Reset Video Zoom",
                            "Reset custom zoom and pan to 1.0x",
                            true,
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                    resetCropZoom(root);
                                    Toast.makeText(ctx, "Video Zoom Reset", Toast.LENGTH_SHORT).show();
                                    root.removeView(overlay);
                                }
                            }
                    ));

                    // 3. Report a Problem
                    list.addView(createSettingsRow(
                            ctx, density,
                            createReportProblemChatIconDrawable(ctx, (int) (24 * density), density),
                            "Report a Problem",
                            "Help improve playback experience",
                            true,
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                    root.removeView(overlay);
                                    Toast.makeText(ctx, "Report logged. Thank you!", Toast.LENGTH_SHORT).show();
                                }
                            }
                    ));

                    panelContent.addView(scroll);
                    panel.addView(panelContent);
                    overlay.addView(panel);

                    overlay.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            root.removeView(overlay);
                        }
                    });

                    root.addView(overlay);

                    // Animate slide in from right
                    panel.setTranslationX(panelWidth);
                    panel.animate()
                            .translationX(0f)
                            .setDuration(220)
                            .setInterpolator(new DecelerateInterpolator(1.4f))
                            .start();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static View createMoreOptionItem(Context ctx, float density, Drawable icon, String title, View.OnClickListener clickListener) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = (int) (12 * density);
        int padV = (int) (10 * density);
        row.setPadding(padH, padV, padH, padV);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TypedValue outValue = new TypedValue();
        if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)) {
            row.setBackgroundResource(outValue.resourceId);
        }

        if (icon != null) {
            ImageView iv = new ImageView(ctx);
            int iconSize = (int) (20 * density);
            iv.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));
            iv.setImageDrawable(icon);
            row.addView(iv);
        }

        TextView tv = new TextView(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.leftMargin = (int) (10 * density);
        tv.setLayoutParams(lp);
        tv.setText(title);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        row.addView(tv);

        row.setOnClickListener(clickListener);
        return row;
    }

    private static View createSettingsRow(
            Context ctx,
            float density,
            Drawable icon,
            String title,
            String subtitle,
            boolean showChevron,
            View.OnClickListener clickListener
    ) {
        return createSettingsNavRow(ctx, density, icon, title, subtitle, null, clickListener);
    }

    // ==========================================
    // 8. Settings UI Row Builders
    // ==========================================
    private interface OnToggleChangeListener {
        void onToggle(boolean enabled);
    }

    private static View createSettingsToggleRow(
            final Context ctx,
            final float density,
            Drawable icon,
            String title,
            String subtitle,
            boolean initialValue,
            final OnToggleChangeListener listener
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = (int) (16 * density);
        int padV = (int) (14 * density);
        row.setPadding(padH, padV, padH, padV);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Icon
        if (icon != null) {
            ImageView iv = new ImageView(ctx);
            int size = (int) (24 * density);
            iv.setLayoutParams(new LinearLayout.LayoutParams(size, size));
            iv.setImageDrawable(icon);
            row.addView(iv);
        }

        // Texts
        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tclp = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        tclp.leftMargin = (int) (14 * density);
        textCol.setLayoutParams(tclp);

        TextView titleTv = new TextView(ctx);
        titleTv.setText(title);
        titleTv.setTextColor(Color.WHITE);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        titleTv.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textCol.addView(titleTv);

        if (subtitle != null && subtitle.length() > 0) {
            TextView subTv = new TextView(ctx);
            subTv.setText(subtitle);
            subTv.setTextColor(Color.parseColor("#9E9E9E"));
            subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            subTv.setPadding(0, (int) (2 * density), 0, 0);
            textCol.addView(subTv);
        }
        row.addView(textCol);

        // Custom Animated Switch
        final boolean[] state = { initialValue };
        final FrameLayout switchContainer = new FrameLayout(ctx);
        int switchW = (int) (44 * density);
        int switchH = (int) (24 * density);
        switchContainer.setLayoutParams(new LinearLayout.LayoutParams(switchW, switchH));

        final GradientDrawable track = new GradientDrawable();
        track.setCornerRadius(12 * density);
        track.setColor(state[0] ? Color.parseColor("#F47521") : Color.parseColor("#555555"));
        switchContainer.setBackground(track);

        final View thumb = new View(ctx);
        int thumbSize = (int) (20 * density);
        FrameLayout.LayoutParams thumbLp = new FrameLayout.LayoutParams(thumbSize, thumbSize);
        thumbLp.gravity = Gravity.CENTER_VERTICAL;
        thumbLp.leftMargin = state[0] ? (int) (22 * density) : (int) (2 * density);
        thumb.setLayoutParams(thumbLp);

        GradientDrawable thumbBg = new GradientDrawable();
        thumbBg.setShape(GradientDrawable.OVAL);
        thumbBg.setColor(Color.WHITE);
        thumb.setBackground(thumbBg);
        switchContainer.addView(thumb);

        row.addView(switchContainer);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                state[0] = !state[0];
                track.setColor(state[0] ? Color.parseColor("#F47521") : Color.parseColor("#555555"));
                FrameLayout.LayoutParams tlp = (FrameLayout.LayoutParams) thumb.getLayoutParams();
                tlp.leftMargin = state[0] ? (int) (22 * density) : (int) (2 * density);
                thumb.setLayoutParams(tlp);
                if (listener != null) listener.onToggle(state[0]);
            }
        });

        return row;
    }

    private static View createSettingsNavRow(
            Context ctx,
            float density,
            Drawable icon,
            String title,
            String subtitle,
            TextView[] subtitleHolder,
            View.OnClickListener clickListener
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = (int) (16 * density);
        int padV = (int) (14 * density);
        row.setPadding(padH, padV, padH, padV);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TypedValue outValue = new TypedValue();
        if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)) {
            row.setBackgroundResource(outValue.resourceId);
        }

        // Icon
        if (icon != null) {
            ImageView iv = new ImageView(ctx);
            int size = (int) (24 * density);
            iv.setLayoutParams(new LinearLayout.LayoutParams(size, size));
            iv.setImageDrawable(icon);
            row.addView(iv);
        }

        // Texts
        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tclp = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        tclp.leftMargin = (int) (14 * density);
        textCol.setLayoutParams(tclp);

        TextView titleTv = new TextView(ctx);
        titleTv.setText(title);
        titleTv.setTextColor(Color.WHITE);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        titleTv.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textCol.addView(titleTv);

        TextView subTv = new TextView(ctx);
        subTv.setText(subtitle != null ? subtitle : "");
        subTv.setTextColor(Color.parseColor("#9E9E9E"));
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subTv.setPadding(0, (int) (2 * density), 0, 0);
        textCol.addView(subTv);

        if (subtitleHolder != null && subtitleHolder.length > 0) {
            subtitleHolder[0] = subTv;
        }

        row.addView(textCol);

        // Chevron Right
        ImageView chevron = new ImageView(ctx);
        int chevSize = (int) (20 * density);
        chevron.setLayoutParams(new LinearLayout.LayoutParams(chevSize, chevSize));
        chevron.setImageDrawable(createChevronRightIconDrawable(ctx, chevSize, density));
        row.addView(chevron);

        row.setOnClickListener(clickListener);
        return row;
    }

    private static View createSettingsSubOptionRow(
            Context ctx,
            float density,
            String title,
            boolean isSelected,
            View.OnClickListener clickListener
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = (int) (18 * density);
        int padV = (int) (14 * density);
        row.setPadding(padH, padV, padH, padV);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TypedValue outValue = new TypedValue();
        if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)) {
            row.setBackgroundResource(outValue.resourceId);
        }

        TextView tv = new TextView(ctx);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        tv.setLayoutParams(tlp);
        tv.setText(title);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        if (isSelected) {
            tv.setTextColor(Color.parseColor("#F47521")); // Crunchyroll Orange
            tv.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        } else {
            tv.setTextColor(Color.WHITE);
            tv.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        }
        row.addView(tv);

        if (isSelected) {
            ImageView check = new ImageView(ctx);
            int checkSize = (int) (20 * density);
            check.setLayoutParams(new LinearLayout.LayoutParams(checkSize, checkSize));
            check.setImageDrawable(createCheckmarkIconDrawable(ctx, checkSize, density));
            row.addView(check);
        }

        row.setOnClickListener(clickListener);
        return row;
    }

    // ==========================================
    // 9. Playback Engine Communication Helpers
    // ==========================================
    public static Object getExoPlayer() {
        try {
            // Crunchyroll 3.132.2: uz.r.h (uz.w) -> l (s00.l) -> v (androidx.media3.exoplayer.d)
            Class<?> uzR = Class.forName("uz.r");
            java.lang.reflect.Field hField = uzR.getField("h");
            Object uzW = hField.get(null);
            if (uzW != null) {
                java.lang.reflect.Field lField = uzW.getClass().getField("l");
                Object s00L = lField.get(uzW);
                if (s00L != null) {
                    java.lang.reflect.Field vField = s00L.getClass().getField("v");
                    Object player = vField.get(s00L);
                    if (player != null) return player;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Class<?> tzR = Class.forName("tz.r");
            java.lang.reflect.Field hField = tzR.getField("h");
            Object tzY = hField.get(null);
            if (tzY != null) {
                java.lang.reflect.Field lField = tzY.getClass().getField("l");
                Object r00J = lField.get(tzY);
                if (r00J != null) {
                    java.lang.reflect.Field vField = r00J.getClass().getField("v");
                    Object player = vField.get(r00J);
                    if (player != null) return player;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Class<?> ezQ = Class.forName("ez.q");
            java.lang.reflect.Field gField = ezQ.getField("g");
            Object ezY = gField.get(null);
            if (ezY != null) {
                java.lang.reflect.Field lField = ezY.getClass().getField("l");
                Object b00D0 = lField.get(ezY);
                if (b00D0 != null) {
                    java.lang.reflect.Field vField = b00D0.getClass().getField("v");
                    Object player = vField.get(b00D0);
                    if (player != null) return player;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Class<?> qtN = Class.forName("qt.n");
            Field fField = qtN.getField("f");
            Object qtT = fField.get(null);
            if (qtT != null) {
                Method lMethod = qtT.getClass().getMethod("l");
                Object nuN = lMethod.invoke(qtT);
                if (nuN != null) {
                    Field uField = nuN.getClass().getField("u");
                    return uField.get(nuN);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static float savedPreviousSpeed = 1.0f;

    public static float getPlayerSpeed() {
        try {
            Object player = getExoPlayer();
            if (player != null) {
                // Crunchyroll 3.132.2 Media3: player.c() -> j6.g0 (field a is float speed; j6.f0 is PlaybackException!)
                try {
                    Method cMethod = player.getClass().getMethod("c");
                    Object pp = cMethod.invoke(player);
                    if (pp != null) {
                        Field aField = pp.getClass().getField("a");
                        if (aField.getType() == float.class) {
                            return aField.getFloat(pp);
                        }
                    }
                } catch (Throwable ignored) {}

                // Try v3.113.2 Media3: player.g() -> a6.g0 (field a is speed)
                try {
                    Method gMethod = player.getClass().getMethod("g");
                    Object g0 = gMethod.invoke(player);
                    if (g0 != null) {
                        Field aField = g0.getClass().getField("a");
                        if (aField.getType() == float.class) {
                            return aField.getFloat(g0);
                        }
                    }
                } catch (Throwable ignored) {}

                // Try standard Media3
                try {
                    Method getParams = player.getClass().getMethod("getPlaybackParameters");
                    Object pp = getParams.invoke(player);
                    if (pp != null) {
                        Field speedField = pp.getClass().getField("speed");
                        return speedField.getFloat(pp);
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return 1.0f;
    }

    public static void setPlayerSpeed(float speed) {
        try {
            Object player = getExoPlayer();
            if (player != null) {
                // Sync customSelectedSpeed cleanly
                customSelectedSpeed = speed;
                // Crunchyroll 3.132.2 Media3: j6.g0(speed, 1.0f), player.d(param)
                try {
                    Class<?> g0Cls = Class.forName("j6.g0");
                    Constructor<?> ctor = g0Cls.getConstructor(float.class, float.class);
                    Object param = ctor.newInstance(speed, 1.0f);
                    Method dMethod = player.getClass().getMethod("d", g0Cls);
                    dMethod.invoke(player, param);
                    return;
                } catch (Throwable ignored) {}

                // Try v3.130.2 Media3: j6.f0(speed, 1.0f), player.d(param)
                try {
                    Class<?> f0Cls = Class.forName("j6.f0");
                    Constructor<?> ctor = f0Cls.getConstructor(float.class, float.class);
                    Object param = ctor.newInstance(speed, 1.0f);
                    Method dMethod = player.getClass().getMethod("d", f0Cls);
                    dMethod.invoke(player, param);
                    return;
                } catch (Throwable ignored) {}

                // Try v3.113.2 Media3: a6.g0(speed, 1.0f), player.h(param)
                try {
                    Class<?> g0Cls = Class.forName("a6.g0");
                    Constructor<?> ctor = g0Cls.getConstructor(float.class, float.class);
                    Object param = ctor.newInstance(speed, 1.0f);
                    Method hMethod = player.getClass().getMethod("h", g0Cls);
                    hMethod.invoke(player, param);
                    return;
                } catch (Throwable ignored) {}

                // Standard Media3
                try {
                    Class<?> ppCls = Class.forName("androidx.media3.common.PlaybackParameters");
                    Constructor<?> ctor = ppCls.getConstructor(float.class);
                    Object param = ctor.newInstance(speed);
                    Method setParams = player.getClass().getMethod("setPlaybackParameters", ppCls);
                    setParams.invoke(player, param);
                    return;
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            android.util.Log.e("LiquidGlass", "Failed to set player speed", t);
        }
    }

    private static Object getTrackParams(Object player) {
        for (String name : new String[] { "a2", "Z1", "c2", "getTrackSelectionParameters" }) {
            try {
                Method m = player.getClass().getMethod(name);
                if (m.getParameterTypes().length == 0 && !m.getReturnType().isPrimitive() && m.getReturnType() != Void.TYPE) {
                    return m.invoke(player);
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static Object buildTrackParams(Object builder) {
        for (String name : new String[] { "b", "a", "build" }) {
            try {
                Method m = builder.getClass().getMethod(name);
                if (m.getParameterTypes().length == 0) {
                    Object res = m.invoke(builder);
                    if (res != null && !res.getClass().equals(builder.getClass())) {
                        return res;
                    }
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static void setTrackParams(Object player, Class<?> paramsClass, Object newParams) {
        if (newParams == null) return;
        for (String name : new String[] { "K2", "J2", "p2", "setTrackSelectionParameters" }) {
            try {
                player.getClass().getMethod(name, paramsClass).invoke(player, newParams);
                return;
            } catch (Throwable ignored) {}
        }
    }

    private static void applyAudioLanguageTrack(String track) {
        try {
            Object player = getExoPlayer();
            if (player != null) {
                Object params = getTrackParams(player);
                if (params != null) {
                    Method buildUpon = params.getClass().getMethod("a");
                    Object builder = buildUpon.invoke(params);
                    if (builder != null) {
                        String langCode = track.toLowerCase().contains("jap") ? "ja" :
                                          track.toLowerCase().contains("eng") ? "en" :
                                          track.toLowerCase().contains("spa") ? "es" :
                                          track.toLowerCase().contains("por") ? "pt" :
                                          track.toLowerCase().contains("fre") ? "fr" :
                                          track.toLowerCase().contains("ger") ? "de" : "ja";
                        try {
                            Method setLang = builder.getClass().getMethod("setPreferredAudioLanguage", String.class);
                            setLang.invoke(builder, langCode);
                        } catch (Throwable ignored) {
                            try {
                                Class<?> immCls = Class.forName("com.google.common.collect.ImmutableList");
                                Object list = immCls.getMethod("of", Object.class).invoke(null, langCode);
                                builder.getClass().getField("r").set(builder, list);
                            } catch (Throwable ignored2) {}
                        }
                        Object newParams = buildTrackParams(builder);
                        setTrackParams(player, params.getClass(), newParams);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applySubtitleTrack(String track, View anchor) {
        try {
            Object player = getExoPlayer();
            if (player != null) {
                Object params = getTrackParams(player);
                if (params != null) {
                    Method buildUpon = params.getClass().getMethod("a");
                    Object builder = buildUpon.invoke(params);
                    if (builder != null) {
                        if ("Off".equalsIgnoreCase(track)) {
                            try {
                                builder.getClass().getMethod("p", int.class, boolean.class).invoke(builder, 3, true);
                            } catch (Throwable ignored) {
                                builder.getClass().getMethod("setTrackTypeDisabled", int.class, boolean.class).invoke(builder, 3, true);
                            }
                        } else {
                            try {
                                builder.getClass().getMethod("p", int.class, boolean.class).invoke(builder, 3, false);
                            } catch (Throwable ignored) {
                                builder.getClass().getMethod("setTrackTypeDisabled", int.class, boolean.class).invoke(builder, 3, false);
                            }
                            String langCode = track.toLowerCase().contains("eng") ? "en" :
                                              track.toLowerCase().contains("spa") ? "es" :
                                              track.toLowerCase().contains("por") ? "pt" :
                                              track.toLowerCase().contains("fre") ? "fr" :
                                              track.toLowerCase().contains("ger") ? "de" :
                                              track.toLowerCase().contains("ara") ? "ar" :
                                              track.toLowerCase().contains("ita") ? "it" : "en";
                            try {
                                builder.getClass().getMethod("l", String.class).invoke(builder, langCode);
                            } catch (Throwable ignored) {
                                builder.getClass().getMethod("setPreferredTextLanguage", String.class).invoke(builder, langCode);
                            }
                        }
                        Object newParams = buildTrackParams(builder);
                        setTrackParams(player, params.getClass(), newParams);
                    }
                }
            }
            scheduleSubtitleStateRestore(anchor);
        } catch (Throwable ignored) {
        }
    }

    private static void applyQualitySelection(String quality) {
        try {
            Object player = getExoPlayer();
            if (player != null) {
                Object params = getTrackParams(player);
                if (params != null) {
                    Method buildUpon = params.getClass().getMethod("a");
                    Object builder = buildUpon.invoke(params);
                    if (builder != null) {
                        int maxW = Integer.MAX_VALUE;
                        int maxH = Integer.MAX_VALUE;
                        if (quality.contains("1080p")) { maxW = 1920; maxH = 1080; }
                        else if (quality.contains("720p")) { maxW = 1280; maxH = 720; }
                        else if (quality.contains("480p")) { maxW = 854; maxH = 480; }
                        else if (quality.contains("360p")) { maxW = 640; maxH = 360; }
                        else if (quality.contains("240p")) { maxW = 426; maxH = 240; }

                        try {
                            builder.getClass().getMethod("i", int.class, int.class).invoke(builder, maxW, maxH);
                        } catch (Throwable ignored) {
                            builder.getClass().getMethod("setMaxVideoSize", int.class, int.class).invoke(builder, maxW, maxH);
                        }
                        Object newParams = buildTrackParams(builder);
                        setTrackParams(player, params.getClass(), newParams);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ==========================================
    // 10. Top Toolbar Setup & Custom Buttons
    // ==========================================
    public static void addPipButtonNextToFullscreen(final View toolbar) {
        if (!LiquidGlassFeatures.isPlayerPip()) return;
        if (toolbar == null) return;
        toolbarRef = new WeakReference<View>(toolbar);
        toolbar.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Context ctx = toolbar.getContext();
                    final Activity act = findActivity(ctx);
                    if (act == null) return;

                    View nativePip = act.findViewById(ID_NATIVE_PIP_BTN);
                    if (nativePip != null) {
                        nativePip.setVisibility(View.GONE);
                    }

                    // Hide native settings and queue buttons from top toolbar
                    View nativeSettings = act.findViewById(ID_TOOLBAR_SETTINGS_BTN);
                    if (nativeSettings != null) nativeSettings.setVisibility(View.GONE);
                    View nativeQueue = act.findViewById(ID_TOOLBAR_QUEUE_BTN);
                    if (nativeQueue != null) nativeQueue.setVisibility(View.GONE);

                    View fsBtn = act.findViewById(ID_FULLSCREEN_BTN);
                    if (fsBtn == null && toolbar instanceof ViewGroup) {
                        fsBtn = ((ViewGroup) toolbar).findViewById(ID_FULLSCREEN_BTN);
                    }
                    if (fsBtn == null) return;

                    final ViewGroup parent = (ViewGroup) fsBtn.getParent();
                    if (parent == null) return;

                    if (act.findViewById(ID_PIP_BTN) != null) {
                        adjustToolbarLayout(parent);
                        return;
                    }

                    float density = ctx.getResources().getDisplayMetrics().density;
                    int orientation = ctx.getResources().getConfiguration().orientation;
                    boolean isPortrait = (orientation == Configuration.ORIENTATION_PORTRAIT);
                    int size = isPortrait ? (int) (42 * density) : (int) (48 * density);
                    int pad = (int) (6 * density);
                    int marginEnd = (int) (6 * density);

                    TypedValue outValue = new TypedValue();
                    int rippleResId = 0;
                    if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outValue, true)) {
                        rippleResId = outValue.resourceId;
                    }

                    // 0. Rotate Screen Button (Portrait <-> Landscape) on top toolbar
                    ImageView rotateBtn = new ImageView(ctx);
                    rotateBtn.setId(ID_ROTATE_BTN);
                    rotateBtn.setFocusable(false);
                    rotateBtn.setFocusableInTouchMode(false);
                    LinearLayout.LayoutParams rotLp = null;
                    if (parent instanceof LinearLayout) {
                        rotLp = new LinearLayout.LayoutParams(size, size);
                        rotLp.rightMargin = marginEnd;
                        rotLp.gravity = Gravity.CENTER_VERTICAL;
                    } else {
                        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(size, size);
                        flp.gravity = Gravity.CENTER_VERTICAL;
                        rotateBtn.setLayoutParams(flp);
                    }
                    rotateBtn.setPadding(pad, pad, pad, pad);
                    rotateBtn.setImageDrawable(createRotateScreenIconDrawable(ctx, size, density));
                    rotateBtn.setContentDescription("Rotate Screen");
                    if (rippleResId != 0) rotateBtn.setBackgroundResource(rippleResId);
                    rotateBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            resetControlsAutoHideTimer(v);
                            toggleRotateScreenPortraitFullscreen(act, v);
                        }
                    });

                    // 1. PiP Button
                    ImageView pipBtn = new ImageView(ctx);
                    pipBtn.setId(ID_PIP_BTN);
                    pipBtn.setFocusable(false);
                    pipBtn.setFocusableInTouchMode(false);
                    LinearLayout.LayoutParams lp = null;
                    if (parent instanceof LinearLayout) {
                        lp = new LinearLayout.LayoutParams(size, size);
                        lp.rightMargin = marginEnd;
                        lp.gravity = Gravity.CENTER_VERTICAL;
                    } else {
                        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(size, size);
                        flp.gravity = Gravity.CENTER_VERTICAL;
                        pipBtn.setLayoutParams(flp);
                    }
                    pipBtn.setPadding(pad, pad, pad, pad);
                    pipBtn.setImageDrawable(createPipIconDrawable(ctx, size, density));
                    pipBtn.setContentDescription("Picture in Picture");
                    if (rippleResId != 0) pipBtn.setBackgroundResource(rippleResId);
                    pipBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            resetControlsAutoHideTimer(v);
                            enterPiPMode(act);
                        }
                    });

                    // 2. Subtitle Button [ CC ] (Opens settings panel)
                    ImageView subBtn = new ImageView(ctx);
                    subBtn.setId(ID_SUB_BTN);
                    subBtn.setFocusable(false);
                    subBtn.setFocusableInTouchMode(false);
                    LinearLayout.LayoutParams subLp = null;
                    if (parent instanceof LinearLayout) {
                        subLp = new LinearLayout.LayoutParams(size, size);
                        subLp.rightMargin = marginEnd;
                        subLp.gravity = Gravity.CENTER_VERTICAL;
                    } else {
                        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(size, size);
                        flp.gravity = Gravity.CENTER_VERTICAL;
                        subBtn.setLayoutParams(flp);
                    }
                    subBtn.setPadding(pad, pad, pad, pad);
                    subBtn.setImageDrawable(createSubIconDrawable(ctx, size, density));
                    subBtn.setContentDescription("Subtitles / Closed Captions");
                    if (rippleResId != 0) subBtn.setBackgroundResource(rippleResId);
                    subBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            resetControlsAutoHideTimer(v);
                            toggleSubtitleControls(toolbar);
                        }
                    });

                    // Add to toolbar before fullscreen button on the right side
                    int fsIndex = parent.indexOfChild(fsBtn);
                    if (fsIndex >= 0) {
                        if (rotLp != null) parent.addView(rotateBtn, fsIndex, rotLp);
                        else parent.addView(rotateBtn, fsIndex);
                        fsIndex++;

                        if (subLp != null) parent.addView(subBtn, fsIndex, subLp);
                        else parent.addView(subBtn, fsIndex);
                        fsIndex++;

                        if (lp != null) parent.addView(pipBtn, fsIndex, lp);
                        else parent.addView(pipBtn, fsIndex);
                    } else {
                        if (rotLp != null) parent.addView(rotateBtn, rotLp); else parent.addView(rotateBtn);
                        if (subLp != null) parent.addView(subBtn, subLp); else parent.addView(subBtn);
                        if (lp != null) parent.addView(pipBtn, lp); else parent.addView(pipBtn);
                    }

                    adjustToolbarLayout(parent);

                    parent.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                        private int lastW = -1;
                        private int lastH = -1;
                        @Override
                        public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                            int w = r - l;
                            int h = b - t;
                            if (w > 0 && (w != lastW || h != lastH)) {
                                lastW = w;
                                lastH = h;
                                adjustToolbarLayout(parent);
                            }
                        }
                    });
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void permanentlyHideToolbarView(final View v) {
        if (v == null) return;
        v.setVisibility(View.GONE);
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp != null && (lp.width != 0 || lp.height != 0)) {
            lp.width = 0;
            lp.height = 0;
            v.setLayoutParams(lp);
        }
        v.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (v.getVisibility() != View.GONE) {
                    v.setVisibility(View.GONE);
                }
                return true;
            }
        });
    }

    public static void adjustToolbarLayout(final ViewGroup parent) {
        if (parent == null) return;
        parent.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Context ctx = parent.getContext();
                    float density = ctx.getResources().getDisplayMetrics().density;
                    int screenWidthDp = ctx.getResources().getConfiguration().screenWidthDp;
                    int orientation = ctx.getResources().getConfiguration().orientation;
                    boolean isPortrait = (orientation == Configuration.ORIENTATION_PORTRAIT) || (screenWidthDp > 0 && screenWidthDp < 550);

                    // 1. Safe top/side insets without pushing toolbar down in landscape or double-padding in portrait
                    int safeTop = 0;
                    int safeLeft = 0;
                    int safeRight = 0;
                    WindowInsets wi = parent.getRootWindowInsets();
                    if (wi != null) {
                        if (Build.VERSION.SDK_INT >= 30) {
                            Insets cutIns = wi.getInsets(WindowInsets.Type.displayCutout());
                            safeLeft = cutIns.left;
                            safeRight = cutIns.right;
                            if (isPortrait) {
                                Insets barIns = wi.getInsets(WindowInsets.Type.statusBars());
                                safeTop = Math.max(barIns.top, cutIns.top);
                            }
                        } else {
                            if (isPortrait) {
                                safeTop = wi.getSystemWindowInsetTop();
                            }
                            if (Build.VERSION.SDK_INT >= 28 && wi.getDisplayCutout() != null) {
                                safeLeft = Math.max(safeLeft, wi.getDisplayCutout().getSafeInsetLeft());
                                safeRight = Math.max(safeRight, wi.getDisplayCutout().getSafeInsetRight());
                                if (isPortrait) {
                                    safeTop = Math.max(safeTop, wi.getDisplayCutout().getSafeInsetTop());
                                }
                            }
                        }
                    }

                    int minHoriz = (int) ((isPortrait ? 8 : 14) * density);
                    int baseTopPad = (int) (4 * density);
                    int targetTopPad = baseTopPad;
                    if (isPortrait && safeTop > 0 && parent.isLaidOut()) {
                        int[] loc = new int[2];
                        parent.getLocationInWindow(loc);
                        int currentWindowTopWithoutOwnPad = Math.max(0, loc[1] - parent.getPaddingTop());
                        if (currentWindowTopWithoutOwnPad < safeTop) {
                            targetTopPad = Math.min((int) (36 * density), Math.max(baseTopPad, safeTop - currentWindowTopWithoutOwnPad));
                        }
                    }
                    int targetBottomPad = (int) (4 * density);
                    int targetLeftPad = Math.max(minHoriz, safeLeft);
                    int targetRightPad = Math.max(minHoriz, safeRight);

                    parent.setClipToPadding(false);
                    parent.setClipChildren(false);
                    if (parent.getPaddingTop() != targetTopPad || parent.getPaddingBottom() != targetBottomPad
                            || parent.getPaddingLeft() != targetLeftPad || parent.getPaddingRight() != targetRightPad) {
                        parent.setPadding(targetLeftPad, targetTopPad, targetRightPad, targetBottomPad);
                    }
                    ViewGroup.LayoutParams pLp = parent.getLayoutParams();
                    if (pLp != null && pLp.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
                        pLp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                        parent.setLayoutParams(pLp);
                    }
                    int desiredMinH = (int) (48 * density) + targetTopPad + targetBottomPad;
                    if (parent.getMinimumHeight() != desiredMinH) {
                        parent.setMinimumHeight(desiredMinH);
                    }

                    // 2. Hide unneeded native toolbar icons permanently (preserve original icon positions)
                    final View nativeSettings = parent.findViewById(ID_TOOLBAR_SETTINGS_BTN);
                    if (nativeSettings != null) {
                        savedNativeSettingsRef = new WeakReference<View>(nativeSettings);
                        permanentlyHideToolbarView(nativeSettings);
                    }
                    View topPip = parent.findViewById(ID_TOOLBAR_BACK_BTN);
                    if (topPip != null) {
                        topPip.setVisibility(View.GONE);
                    }
                    permanentlyHideToolbarView(parent.findViewById(ID_TOOLBAR_NEXT_BTN));
                    permanentlyHideToolbarView(parent.findViewById(ID_TOOLBAR_QUEUE_BTN));

                    View nativeCast = parent.findViewById(ID_TOOLBAR_CAST_BTN);
                    if (nativeCast != null) {
                        nativeCast.setVisibility(View.VISIBLE);
                        nativeCast.setFocusable(false);
                    }

                    // 3. Optimize Title & Episode Typography: hide in portrait mode, show clearly in landscape mode
                    View seriesTv = parent.findViewById(ID_TOOLBAR_TITLE);
                    if (seriesTv == null) seriesTv = parent.findViewById(0x7f0b08cd);
                    if (seriesTv instanceof TextView) {
                        TextView tv = (TextView) seriesTv;
                        if (isPortrait) {
                            tv.setVisibility(View.GONE);
                        } else {
                            tv.setVisibility(View.VISIBLE);
                            tv.setTextColor(Color.WHITE);
                            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.0f);
                            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                            tv.setSingleLine(false);
                            tv.setMaxLines(2);
                            tv.setEllipsize(TextUtils.TruncateAt.END);
                            tv.setIncludeFontPadding(false);
                            ViewGroup.LayoutParams tlp = tv.getLayoutParams();
                            if (tlp != null) {
                                tlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                                tlp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                                tv.setLayoutParams(tlp);
                            }
                        }
                    }
                    View episodeTv = parent.findViewById(ID_TOOLBAR_SUBTITLE);
                    if (episodeTv == null) episodeTv = parent.findViewById(0x7f0b0866);
                    if (episodeTv instanceof TextView) {
                        TextView tv = (TextView) episodeTv;
                        if (isPortrait) {
                            tv.setVisibility(View.GONE);
                        } else {
                            tv.setVisibility(View.VISIBLE);
                            tv.setTextColor(Color.parseColor("#D9FFFFFF"));
                            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                            tv.setSingleLine(true);
                            tv.setMaxLines(1);
                            tv.setEllipsize(TextUtils.TruncateAt.END);
                            tv.setIncludeFontPadding(false);
                            ViewGroup.LayoutParams elp = tv.getLayoutParams();
                            if (elp instanceof ViewGroup.MarginLayoutParams) {
                                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) elp;
                                mlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                                mlp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                                mlp.topMargin = (int) (2 * density);
                                tv.setLayoutParams(mlp);
                            }
                        }
                    }

                    // 4. Keep Title Container (0x7f0b0ac2) as flexible spacer (hidden text in portrait, visible in landscape)
                    View titleLayout = parent.findViewById(ID_TOOLBAR_TITLE_CONTAINER);
                    if (titleLayout == null) titleLayout = parent.findViewById(0x7f0b08d3);
                    if (titleLayout != null) {
                        titleLayout.setVisibility(View.VISIBLE);
                        if (titleLayout instanceof ViewGroup) {
                            ((ViewGroup) titleLayout).setClipToPadding(false);
                            ((ViewGroup) titleLayout).setClipChildren(false);
                        }
                        titleLayout.setPadding(0, (int) (2 * density), 0, (int) (2 * density));
                        ViewGroup.LayoutParams lp = titleLayout.getLayoutParams();
                        if (lp instanceof LinearLayout.LayoutParams) {
                            LinearLayout.LayoutParams llp = (LinearLayout.LayoutParams) lp;
                            llp.width = 0;
                            llp.weight = 1.0f;
                            llp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                            llp.gravity = Gravity.CENTER_VERTICAL;
                            int mStart = isPortrait ? (int) (4 * density) : (int) (10 * density);
                            int mEnd = isPortrait ? (int) (4 * density) : (int) (10 * density);
                            llp.leftMargin = mStart;
                            llp.rightMargin = mEnd;
                            titleLayout.setLayoutParams(llp);
                        } else if (lp != null && lp.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
                            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                            titleLayout.setLayoutParams(lp);
                        }
                    }

                    // 5. Adjust button sizes only on visible action buttons (never on title container or hidden views)
                    int btnSize = isPortrait ? (int) (42 * density) : (int) (48 * density);
                    int pad = (int) (6 * density);
                    int margin = isPortrait ? (int) (4 * density) : (int) (8 * density);

                    int childCount = parent.getChildCount();
                    for (int i = 0; i < childCount; i++) {
                        View child = parent.getChildAt(i);
                        if (child == null || child == titleLayout || child.getId() == ID_TOOLBAR_TITLE_CONTAINER
                                || child.getId() == ID_CR_LOGO
                                || child.getId() == ID_TOOLBAR_SETTINGS_BTN
                                || child.getId() == ID_TOOLBAR_NEXT_BTN
                                || child.getId() == ID_TOOLBAR_QUEUE_BTN
                                || child.getId() == ID_TOOLBAR_BACK_BTN) {
                            continue;
                        }
                        child.setFocusable(false);
                        child.setFocusableInTouchMode(false);
                        ViewGroup.LayoutParams clp = child.getLayoutParams();
                        if (clp instanceof LinearLayout.LayoutParams) {
                            LinearLayout.LayoutParams lclp = (LinearLayout.LayoutParams) clp;
                            if (lclp.width != btnSize || lclp.height != btnSize || lclp.rightMargin != margin) {
                                lclp.width = btnSize;
                                lclp.height = btnSize;
                                lclp.rightMargin = margin;
                                lclp.gravity = Gravity.CENTER_VERTICAL;
                                child.setLayoutParams(lclp);
                            }
                        }
                        child.setPadding(pad, pad, pad, pad);
                    }

                    // 7. Ensure Fullscreen button (0x7f0b0acc) is visible without clobbering native click listener
                    final View fsBtn = parent.findViewById(ID_FULLSCREEN_BTN);
                    if (fsBtn != null) {
                        fsBtn.setVisibility(View.VISIBLE);
                        fsBtn.setFocusable(false);
                        if (!fsBtn.hasOnClickListeners()) {
                            fsBtn.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    try {
                                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                        resetControlsAutoHideTimer(v);
                                        Activity act = findActivity(v.getContext());
                                        if (act != null) {
                                            int o = act.getResources().getConfiguration().orientation;
                                            if (o == Configuration.ORIENTATION_PORTRAIT) {
                                                act.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
                                            } else {
                                                act.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_USER);
                                            }
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                }
                            });
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ==========================================
    // 11. Code-Drawn Vector Drawables
    // ==========================================
    private static Drawable createRotateScreenIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.85f * density);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);

        float cx = size * 0.5f;
        float cy = size * 0.5f;

        // Classy tilted device frame at -45 deg with subtle inner screen notch/accent
        c.save();
        c.rotate(-45f, cx, cy);
        float rw = size * 0.175f;
        float rh = size * 0.285f;
        RectF phone = new RectF(cx - rw, cy - rh, cx + rw, cy + rh);
        c.drawRoundRect(phone, 2.4f * density, 2.4f * density, p);

        // Minimalist bottom indicator bar inside the tilted frame
        Paint accent = new Paint(Paint.ANTI_ALIAS_FLAG);
        accent.setColor(Color.parseColor("#CCFFFFFF"));
        accent.setStyle(Paint.Style.STROKE);
        accent.setStrokeWidth(1.3f * density);
        accent.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(cx - rw * 0.35f, cy + rh * 0.65f, cx + rw * 0.35f, cy + rh * 0.65f, accent);
        c.restore();

        // Symmetrical curved rotation arrows around the tilted frame
        float r = size * 0.37f;
        RectF arcRect = new RectF(cx - r, cy - r, cx + r, cy + r);
        Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arcPaint.setColor(Color.WHITE);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(1.75f * density);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        arcPaint.setStrokeJoin(Paint.Join.ROUND);

        // Top-right curved arc -> arrow pointing down-right
        c.drawArc(arcRect, -72f, 76f, false, arcPaint);
        double rad1 = Math.toRadians(4.0);
        float a1x = cx + r * (float) Math.cos(rad1);
        float a1y = cy + r * (float) Math.sin(rad1);
        float tip = 3.2f * density;
        c.drawLine(a1x, a1y, a1x - tip * 1.15f, a1y - tip * 0.55f, arcPaint);
        c.drawLine(a1x, a1y, a1x + tip * 0.50f, a1y - tip * 1.15f, arcPaint);

        // Bottom-left curved arc -> arrow pointing up-left
        c.drawArc(arcRect, 108f, 76f, false, arcPaint);
        double rad2 = Math.toRadians(184.0);
        float a2x = cx + r * (float) Math.cos(rad2);
        float a2y = cy + r * (float) Math.sin(rad2);
        c.drawLine(a2x, a2y, a2x + tip * 1.15f, a2y + tip * 0.55f, arcPaint);
        c.drawLine(a2x, a2y, a2x - tip * 0.50f, a2y + tip * 1.15f, arcPaint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createUnlockIconDrawable(Context ctx, int size, float density) {
        return createLockIconDrawable(ctx, size, density, false);
    }

    private static Drawable createRewind10IconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.6f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        float cx = size / 2.0f;
        float cy = size / 2.0f;
        float r = size * 0.36f;
        RectF oval = new RectF(cx - r, cy - r, cx + r, cy + r);

        // Circular arc counter-clockwise from 270 (top) sweeping -275 deg
        c.drawArc(oval, 270, -275, false, paint);

        // Arrow head at top (cx, cy - r) pointing counter-clockwise (to the left)
        float tipX = cx;
        float tipY = cy - r;
        float barbW = 6.0f * density;
        float barbH = 5.0f * density;
        c.drawLine(tipX, tipY, tipX + barbW, tipY - barbH, paint);
        c.drawLine(tipX, tipY, tipX + barbW, tipY + barbH, paint);

        // Bold white "10" text in center
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(14.5f * density);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float baseline = cy - ((fm.ascent + fm.descent) / 2.0f);
        c.drawText("10", cx, baseline, textPaint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createForward10IconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.6f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        float cx = size / 2.0f;
        float cy = size / 2.0f;
        float r = size * 0.36f;
        RectF oval = new RectF(cx - r, cy - r, cx + r, cy + r);

        // Circular arc clockwise from 270 (top) sweeping 275 deg
        c.drawArc(oval, 270, 275, false, paint);

        // Arrow head at top (cx, cy - r) pointing clockwise (to the right)
        float tipX = cx;
        float tipY = cy - r;
        float barbW = 6.0f * density;
        float barbH = 5.0f * density;
        c.drawLine(tipX, tipY, tipX - barbW, tipY - barbH, paint);
        c.drawLine(tipX, tipY, tipX - barbW, tipY + barbH, paint);

        // Bold white "10" text in center
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(14.5f * density);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float baseline = cy - ((fm.ascent + fm.descent) / 2.0f);
        c.drawText("10", cx, baseline, textPaint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createLockIconDrawable(Context ctx, int size, float density, boolean locked) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.0f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        float cx = size / 2.0f;
        float cy = size / 2.0f;
        float bodyW = 16.0f * density;
        float bodyH = 12.0f * density;
        float bodyLeft = cx - bodyW / 2.0f;
        float bodyTop = cy - 2.0f * density;

        RectF bodyRect = new RectF(bodyLeft, bodyTop, bodyLeft + bodyW, bodyTop + bodyH);
        c.drawRoundRect(bodyRect, 3.2f * density, 3.2f * density, paint);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(Color.WHITE);
        fillPaint.setStyle(Paint.Style.FILL);
        c.drawCircle(cx, bodyTop + bodyH * 0.42f, 1.8f * density, fillPaint);
        c.drawLine(cx, bodyTop + bodyH * 0.42f, cx, bodyTop + bodyH * 0.72f, paint);

        float shackleR = bodyW * 0.32f;
        float shackleLeft = cx - shackleR;
        float shackleRight = cx + shackleR;
        float shackleTop = bodyTop - shackleR * 1.5f;

        Path shackle = new Path();
        shackle.moveTo(shackleLeft, bodyTop);
        shackle.lineTo(shackleLeft, shackleTop + shackleR);
        shackle.addArc(new RectF(shackleLeft, shackleTop, shackleRight, shackleTop + 2 * shackleR), 180, 180);
        if (locked) {
            shackle.lineTo(shackleRight, bodyTop);
        } else {
            shackle.lineTo(shackleRight, bodyTop - 3.5f * density);
        }
        c.drawPath(shackle, paint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createPrevEpisodeIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);

        float cx = size / 2.0f;
        float cy = size / 2.0f;
        float h = 18.0f * density;
        float barW = 2.8f * density;
        float totalW = 16.0f * density;

        float left = cx - totalW / 2.0f;
        float top = cy - h / 2.0f;

        c.drawRoundRect(new RectF(left, top, left + barW, top + h), 1.4f * density, 1.4f * density, paint);

        Path tri = new Path();
        float triLeft = left + barW + 2.5f * density;
        float triRight = left + totalW;
        tri.moveTo(triLeft, cy);
        tri.lineTo(triRight, top);
        tri.lineTo(triRight, top + h);
        tri.close();
        c.drawPath(tri, paint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createNextEpisodeIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);

        float cx = size / 2.0f;
        float cy = size / 2.0f;
        float h = 18.0f * density;
        float barW = 2.8f * density;
        float totalW = 16.0f * density;

        float left = cx - totalW / 2.0f;
        float top = cy - h / 2.0f;

        Path tri = new Path();
        float triLeft = left;
        float triRight = left + totalW - barW - 2.5f * density;
        tri.moveTo(triRight, cy);
        tri.lineTo(triLeft, top);
        tri.lineTo(triLeft, top + h);
        tri.close();
        c.drawPath(tri, paint);

        float barLeft = left + totalW - barW;
        c.drawRoundRect(new RectF(barLeft, top, barLeft + barW, top + h), 1.4f * density, 1.4f * density, paint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createBottomPlayIconDrawable(Context ctx, int size, float density, boolean isPlaying) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        float cx = size / 2.0f;
        float cy = size / 2.0f;
        float radius = size * 0.44f;

        // Orange circular badge backing matching Crunchyroll logo (#F47521)
        Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circlePaint.setColor(Color.parseColor("#F47521"));
        circlePaint.setStyle(Paint.Style.FILL);
        c.drawCircle(cx, cy, radius, circlePaint);

        Paint glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glyphPaint.setColor(Color.WHITE);
        glyphPaint.setStyle(Paint.Style.FILL);

        if (isPlaying) {
            float barW = 3.6f * density;
            float barH = radius * 1.05f;
            float gap = 4.8f * density;
            float left1 = cx - gap / 2.0f - barW;
            float left2 = cx + gap / 2.0f;
            float top = cy - barH / 2.0f;
            c.drawRoundRect(new RectF(left1, top, left1 + barW, top + barH), 1.8f * density, 1.8f * density, glyphPaint);
            c.drawRoundRect(new RectF(left2, top, left2 + barW, top + barH), 1.8f * density, 1.8f * density, glyphPaint);
        } else {
            float glyphW = radius * 0.95f;
            float glyphH = radius * 1.1f;
            float left = cx - glyphW / 2.0f + 1.8f * density;
            float right = left + glyphW;
            float top = cy - glyphH / 2.0f;
            Path tri = new Path();
            tri.moveTo(left, top);
            tri.lineTo(right, cy);
            tri.lineTo(left, top + glyphH);
            tri.close();
            c.drawPath(tri, glyphPaint);
        }

        return new BitmapDrawable(ctx.getResources(), bmp);
    }
    private static Drawable createSettingsGearIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.4f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);

        float center = size / 2.0f;
        float outerR = 10.5f * density;
        float innerR = 4.8f * density;

        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(i * 60);
            float x1 = (float) (center + Math.cos(angle) * (outerR - 1.5f * density));
            float y1 = (float) (center + Math.sin(angle) * (outerR - 1.5f * density));
            float x2 = (float) (center + Math.cos(angle) * (outerR + 3.8f * density));
            float y2 = (float) (center + Math.sin(angle) * (outerR + 3.8f * density));
            c.drawLine(x1, y1, x2, y2, paint);
        }

        c.drawCircle(center, center, outerR, paint);
        c.drawCircle(center, center, innerR, paint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createMoreOptionsIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);

        float center = size / 2.0f;
        float r = 3.6f * density;
        float gap = 10.5f * density;

        // Three horizontal dots ● ● ●
        c.drawCircle(center - gap, center, r, paint);
        c.drawCircle(center, center, r, paint);
        c.drawCircle(center + gap, center, r, paint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createCrLogoDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(Color.parseColor("#F47521")); // Crunchyroll Orange
        bgPaint.setStyle(Paint.Style.FILL);
        float r = size / 2.0f;
        c.drawCircle(r, r, r - 1.0f * density, bgPaint);

        // Dark eye cutout (#10141E)
        Paint eyePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        eyePaint.setColor(Color.parseColor("#10141E"));
        eyePaint.setStyle(Paint.Style.FILL);
        c.drawCircle(r * 0.90f, r, r * 0.55f, eyePaint);

        // Inner orange crescent/pupil
        c.drawCircle(r * 0.88f, r, r * 0.32f, bgPaint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createAutoplayIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.8f * density);

        float center = size / 2.0f;
        float r = 7.5f * density;
        c.drawCircle(center, center, r, paint);

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(Color.WHITE);
        fill.setStyle(Paint.Style.FILL);

        Path tri = new Path();
        float left = center - 2.5f * density;
        float right = center + 4.0f * density;
        float top = center - 3.8f * density;
        float bottom = center + 3.8f * density;
        tri.moveTo(left, top);
        tri.lineTo(right, center);
        tri.lineTo(left, bottom);
        tri.close();
        c.drawPath(tri, fill);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createAudioSpeakerIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);

        float pad = 7.0f * density;
        float centerY = size / 2.0f;

        Path speaker = new Path();
        speaker.moveTo(pad, centerY - 2.5f * density);
        speaker.lineTo(pad + 3.0f * density, centerY - 2.5f * density);
        speaker.lineTo(pad + 7.0f * density, centerY - 6.0f * density);
        speaker.lineTo(pad + 7.0f * density, centerY + 6.0f * density);
        speaker.lineTo(pad + 3.0f * density, centerY + 2.5f * density);
        speaker.lineTo(pad, centerY + 2.5f * density);
        speaker.close();
        c.drawPath(speaker, paint);

        Paint wave = new Paint(Paint.ANTI_ALIAS_FLAG);
        wave.setColor(Color.WHITE);
        wave.setStyle(Paint.Style.STROKE);
        wave.setStrokeWidth(1.6f * density);
        wave.setStrokeCap(Paint.Cap.ROUND);

        RectF arc1 = new RectF(pad + 4.0f * density, centerY - 4.5f * density, pad + 11.0f * density, centerY + 4.5f * density);
        c.drawArc(arc1, -40, 80, false, wave);

        RectF arc2 = new RectF(pad + 7.0f * density, centerY - 8.0f * density, pad + 16.0f * density, centerY + 8.0f * density);
        c.drawArc(arc2, -45, 90, false, wave);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createQualityHdIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.6f * density);

        float pad = 6.0f * density;
        float w = size - 2 * pad;
        float h = w * 0.65f;
        float top = (size - h) / 2.0f;
        RectF rect = new RectF(pad, top, pad + w, top + h);
        c.drawRoundRect(rect, 2.5f * density, 2.5f * density, paint);

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(8.5f * density);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);

        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float baseline = (size / 2.0f) - ((fm.ascent + fm.descent) / 2.0f);
        c.drawText("HD", size / 2.0f, baseline, textPaint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createSpeedometerIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.8f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);

        float center = size / 2.0f;
        float r = 7.0f * density;
        RectF oval = new RectF(center - r, center - r, center + r, center + r);
        c.drawArc(oval, 150, 240, false, paint);

        Paint needle = new Paint(Paint.ANTI_ALIAS_FLAG);
        needle.setColor(Color.parseColor("#F47521")); // Crunchyroll Orange
        needle.setStyle(Paint.Style.STROKE);
        needle.setStrokeWidth(2.0f * density);
        needle.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(center, center + 1.0f * density, center + 4.5f * density, center - 4.5f * density, needle);

        Paint centerDot = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerDot.setColor(Color.WHITE);
        centerDot.setStyle(Paint.Style.FILL);
        c.drawCircle(center, center + 1.0f * density, 1.8f * density, centerDot);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createBottomSpeedIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        float center = size / 2.0f;
        float cy = center + 1.2f * density;
        float r = size * 0.305f;

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.4f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);

        RectF oval = new RectF(center - r, cy - r, center + r, cy + r);
        c.drawArc(oval, 150, 240, false, paint);

        Paint needle = new Paint(Paint.ANTI_ALIAS_FLAG);
        needle.setColor(Color.parseColor("#F47521"));
        needle.setStyle(Paint.Style.STROKE);
        needle.setStrokeWidth(2.6f * density);
        needle.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(center, cy, center + r * 0.62f, cy - r * 0.62f, needle);

        Paint centerDot = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerDot.setColor(Color.WHITE);
        centerDot.setStyle(Paint.Style.FILL);
        c.drawCircle(center, cy, 2.5f * density, centerDot);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createReportProblemChatIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.8f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        float pad = 4.5f * density;
        float w = size - 2 * pad;
        float h = w * 0.74f;
        float top = (size - h) / 2.0f - 1.5f * density;
        float left = pad;

        // Rounded speech bubble with tail at bottom-left
        Path bubble = new Path();
        bubble.moveTo(left + 3.0f * density, top);
        bubble.lineTo(left + w - 3.0f * density, top);
        bubble.quadTo(left + w, top, left + w, top + 3.0f * density);
        bubble.lineTo(left + w, top + h - 3.0f * density);
        bubble.quadTo(left + w, top + h, left + w - 3.0f * density, top + h);
        bubble.lineTo(left + 8.0f * density, top + h);
        bubble.lineTo(left + 3.5f * density, top + h + 3.5f * density); // tail point
        bubble.lineTo(left + 4.5f * density, top + h);
        bubble.lineTo(left + 3.0f * density, top + h);
        bubble.quadTo(left, top + h, left, top + h - 3.0f * density);
        bubble.lineTo(left, top + 3.0f * density);
        bubble.quadTo(left, top, left + 3.0f * density, top);
        bubble.close();
        c.drawPath(bubble, paint);

        // Exclamation mark ! inside
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(Color.WHITE);
        fill.setStyle(Paint.Style.FILL);
        fill.setStrokeWidth(2.0f * density);
        fill.setStrokeCap(Paint.Cap.ROUND);

        float cx = left + w / 2.0f;
        float exTop = top + 3.5f * density;
        float exBot = top + h - 6.5f * density;
        c.drawLine(cx, exTop, cx, exBot, fill);
        c.drawCircle(cx, top + h - 3.5f * density, 1.2f * density, fill);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createChevronRightIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.parseColor("#9E9E9E"));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.0f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        float center = size / 2.0f;
        float h = 4.5f * density;
        float w = 2.8f * density;

        Path p = new Path();
        p.moveTo(center - w, center - h);
        p.lineTo(center + w, center);
        p.lineTo(center - w, center + h);
        c.drawPath(p, paint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createBackArrowIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.0f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        float center = size / 2.0f;
        float pad = 7.0f * density;
        float right = size - pad;

        c.drawLine(pad, center, right, center, paint);

        Path head = new Path();
        head.moveTo(pad + 4.5f * density, center - 4.5f * density);
        head.lineTo(pad, center);
        head.lineTo(pad + 4.5f * density, center + 4.5f * density);
        c.drawPath(head, paint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    public static Drawable createTelegramIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.parseColor("#29B6F6"));
        paint.setStyle(Paint.Style.FILL);

        float cx = size / 2.0f;
        float cy = size / 2.0f;
        c.drawCircle(cx, cy, size * 0.46f, paint);

        Paint planePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        planePaint.setColor(Color.WHITE);
        planePaint.setStyle(Paint.Style.FILL);

        Path plane = new Path();
        float s = size * 0.72f;
        float ox = (size - s) / 2.0f;
        float oy = (size - s) / 2.0f;

        plane.moveTo(ox + s * 0.22f, oy + s * 0.52f);
        plane.lineTo(ox + s * 0.78f, oy + s * 0.26f);
        plane.lineTo(ox + s * 0.44f, oy + s * 0.74f);
        plane.lineTo(ox + s * 0.38f, oy + s * 0.58f);
        plane.close();
        c.drawPath(plane, planePaint);

        Path wing = new Path();
        wing.moveTo(ox + s * 0.38f, oy + s * 0.58f);
        wing.lineTo(ox + s * 0.78f, oy + s * 0.26f);
        wing.lineTo(ox + s * 0.50f, oy + s * 0.54f);
        wing.close();
        planePaint.setColor(Color.parseColor("#E0E0E0"));
        c.drawPath(wing, planePaint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createCloseIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.0f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);

        float pad = 8.0f * density;
        c.drawLine(pad, pad, size - pad, size - pad, paint);
        c.drawLine(size - pad, pad, pad, size - pad, paint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createCheckmarkIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.parseColor("#F47521")); // Crunchyroll Orange
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.2f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        float pad = 5.0f * density;
        Path p = new Path();
        p.moveTo(pad, size * 0.52f);
        p.lineTo(size * 0.40f, size - pad - 1.0f * density);
        p.lineTo(size - pad, pad + 1.0f * density);
        c.drawPath(p, paint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createPipIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.WHITE);
        paint.setStrokeWidth(2.2f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        float pad = 4.0f * density;
        float w = size - 2 * pad;
        float h = w * 0.70f;
        float top = (size - h) / 2.0f;
        float left = pad;
        float radius = 3.5f * density;

        RectF outerRect = new RectF(left, top, left + w, top + h);
        c.drawRoundRect(outerRect, radius, radius, paint);

        Paint pipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pipPaint.setStyle(Paint.Style.FILL);
        pipPaint.setColor(0xEEFFFFFF);

        float inW = w * 0.44f;
        float inH = h * 0.44f;
        float inRight = left + w - 2.5f * density;
        float inBottom = top + h - 2.5f * density;
        RectF inRect = new RectF(inRight - inW, inBottom - inH, inRight, inBottom);
        c.drawRoundRect(inRect, 1.8f * density, 1.8f * density, pipPaint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private static Drawable createSubIconDrawable(Context ctx, int size, float density) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.WHITE);
        paint.setStrokeWidth(2.2f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        float pad = 4.0f * density;
        float w = size - 2 * pad;
        float h = w * 0.70f;
        float top = (size - h) / 2.0f;
        float left = pad;
        float radius = 3.5f * density;

        RectF outerRect = new RectF(left, top, left + w, top + h);
        c.drawRoundRect(outerRect, radius, radius, paint);

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(13.5f * density);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);

        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float baseline = (size / 2.0f) - ((fm.ascent + fm.descent) / 2.0f);
        c.drawText("CC", size / 2.0f, baseline, textPaint);

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    public static Drawable createAspectIconDrawable(Context ctx, int size, float density, int mode) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setColor(Color.WHITE);
        stroke.setStrokeWidth(1.8f * density);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(0xCCFFFFFF);

        float pad = 9.0f * density;
        float w = size - 2 * pad;
        float h = w * 0.65f;
        float top = (size - h) / 2.0f;
        float left = pad;
        float r = 2.5f * density;

        RectF rect = new RectF(left, top, left + w, top + h);
        c.drawRoundRect(rect, r, r, stroke);

        if (mode == MODE_FIT) {
            float barW = 3.0f * density;
            c.drawRect(left, top, left + barW, top + h, fill);
            c.drawRect(left + w - barW, top, left + w, top + h, fill);
        } else if (mode == MODE_FULL) {
            float arrow = 3.0f * density;
            c.drawLine(left + arrow, top + arrow, left + arrow + 2 * density, top + arrow, stroke);
            c.drawLine(left + arrow, top + arrow, left + arrow, top + arrow + 2 * density, stroke);
            c.drawLine(left + w - arrow, top + h - arrow, left + w - arrow - 2 * density, top + h - arrow, stroke);
            c.drawLine(left + w - arrow, top + h - arrow, left + w - arrow, top + h - arrow - 2 * density, stroke);
        } else if (mode == MODE_ORIGINAL) {
            Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
            tp.setColor(Color.WHITE);
            tp.setTextSize(8.0f * density);
            tp.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            tp.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fm = tp.getFontMetrics();
            float baseline = (size / 2.0f) - ((fm.ascent + fm.descent) / 2.0f);
            c.drawText("1:1", size / 2.0f, baseline, tp);
        } else if (mode == MODE_STRETCH) {
            float cx = size / 2.0f;
            float cy = size / 2.0f;
            c.drawLine(cx - 4 * density, cy, cx + 4 * density, cy, stroke);
            c.drawLine(cx - 4 * density, cy, cx - 2 * density, cy - 2 * density, stroke);
            c.drawLine(cx - 4 * density, cy, cx - 2 * density, cy + 2 * density, stroke);
            c.drawLine(cx + 4 * density, cy, cx + 2 * density, cy - 2 * density, stroke);
            c.drawLine(cx + 4 * density, cy, cx + 2 * density, cy + 2 * density, stroke);
        } else if (mode == MODE_CROP) {
            float cx = size / 2.0f;
            float cy = size / 2.0f;
            c.drawCircle(cx - 1 * density, cy - 1 * density, 3.5f * density, stroke);
            c.drawLine(cx + 1.5f * density, cy + 1.5f * density, cx + 5.0f * density, cy + 5.0f * density, stroke);
        }

        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    // ==========================================
    // 12. PiP & Fullscreen Integration with Media Controls
    // ==========================================
    private static BroadcastReceiver pipActionReceiver = null;
    private static WeakReference<Activity> activeActivityRef = null;
    private static Runnable pipSyncRunnable = null;

    public static synchronized void registerPiPReceiver(final Activity act) {
        if (!LiquidGlassFeatures.isPlayerPip()) return;
        if (act == null) return;
        activeActivityRef = new WeakReference<Activity>(act);
        if (pipActionReceiver == null) {
            pipActionReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent == null || intent.getAction() == null) return;
                    String action = intent.getAction();
                    Activity a = findActivity(context);
                    if (a == null && activeActivityRef != null) a = activeActivityRef.get();
                    View v = (a != null) ? a.findViewById(android.R.id.content) : null;

                    if ("com.crunchyroll.pip.PLAY_PAUSE".equals(action)) {
                        boolean wasPlaying = isCurrentlyPlaying();
                        final boolean nextPlaying = !wasPlaying;
                        if (a != null) updatePiPActions(a, nextPlaying);
                        handleBottomPlayPause(v);
                        if (a != null) {
                            final Activity actRef = a;
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    updatePiPActions(actRef);
                                }
                            }, 150);
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    updatePiPActions(actRef);
                                }
                            }, 400);
                        }
                    } else if ("com.crunchyroll.pip.PREV".equals(action)) {
                        handlePreviousEpisode(v);
                        if (a != null) updatePiPActions(a);
                    } else if ("com.crunchyroll.pip.NEXT".equals(action)) {
                        handleNextEpisode(v);
                        if (a != null) updatePiPActions(a);
                    }
                }
            };
            IntentFilter filter = new IntentFilter();
            filter.addAction("com.crunchyroll.pip.PLAY_PAUSE");
            filter.addAction("com.crunchyroll.pip.PREV");
            filter.addAction("com.crunchyroll.pip.NEXT");
            try {
                if (Build.VERSION.SDK_INT >= 33) {
                    act.registerReceiver(pipActionReceiver, filter, 2); // RECEIVER_EXPORTED
                } else {
                    act.registerReceiver(pipActionReceiver, filter);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void startPiPSync(final Activity act) {
        if (act == null) return;
        if (pipSyncRunnable != null) {
            handler.removeCallbacks(pipSyncRunnable);
        }
        pipSyncRunnable = new Runnable() {
            private boolean lastState = false;
            @Override
            public void run() {
                try {
                    if (act != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && act.isInPictureInPictureMode()) {
                        boolean cur = isCurrentlyPlaying();
                        if (cur != lastState) {
                            lastState = cur;
                            updatePiPActions(act, cur);
                        }
                        handler.postDelayed(this, 500);
                    }
                } catch (Throwable ignored) {
                }
            }
        };
        handler.post(pipSyncRunnable);
    }

    public static void stopPiPSync() {
        if (pipSyncRunnable != null) {
            handler.removeCallbacks(pipSyncRunnable);
            pipSyncRunnable = null;
        }
    }

    public static Bitmap createPiPPrevBitmap(Context ctx) {
        float density = ctx.getResources().getDisplayMetrics().density;
        int size = (int) (32 * density);
        if (size <= 0) size = 64;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);

        float barW = 3.0f * density;
        float h = size * 0.65f;
        float top = (size - h) / 2.0f;
        float pad = size * 0.15f;

        c.drawRoundRect(new RectF(pad, top, pad + barW, top + h), 1.5f * density, 1.5f * density, paint);

        Path tri = new Path();
        float triLeft = pad + barW + 2.5f * density;
        float triRight = size - pad;
        tri.moveTo(triLeft, size / 2.0f);
        tri.lineTo(triRight, top);
        tri.lineTo(triRight, top + h);
        tri.close();
        c.drawPath(tri, paint);

        return bmp;
    }

    public static Bitmap createPiPNextBitmap(Context ctx) {
        float density = ctx.getResources().getDisplayMetrics().density;
        int size = (int) (32 * density);
        if (size <= 0) size = 64;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);

        float barW = 3.0f * density;
        float h = size * 0.65f;
        float top = (size - h) / 2.0f;
        float pad = size * 0.15f;

        Path tri = new Path();
        float triLeft = pad;
        float triRight = size - pad - barW - 2.5f * density;
        tri.moveTo(triRight, size / 2.0f);
        tri.lineTo(triLeft, top);
        tri.lineTo(triLeft, top + h);
        tri.close();
        c.drawPath(tri, paint);

        float barLeft = size - pad - barW;
        c.drawRoundRect(new RectF(barLeft, top, barLeft + barW, top + h), 1.5f * density, 1.5f * density, paint);

        return bmp;
    }

    public static Bitmap createPiPPlayPauseBitmap(Context ctx, boolean isPlaying) {
        float density = ctx.getResources().getDisplayMetrics().density;
        int size = (int) (32 * density);
        if (size <= 0) size = 64;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);

        float h = size * 0.68f;
        float top = (size - h) / 2.0f;

        if (isPlaying) {
            // Video is currently playing -> action is PAUSE (||)
            float barW = 4.0f * density;
            float gap = 6.0f * density;
            float left1 = size / 2.0f - gap / 2.0f - barW;
            float left2 = size / 2.0f + gap / 2.0f;
            c.drawRoundRect(new RectF(left1, top, left1 + barW, top + h), 2.0f * density, 2.0f * density, paint);
            c.drawRoundRect(new RectF(left2, top, left2 + barW, top + h), 2.0f * density, 2.0f * density, paint);
        } else {
            // Video is currently paused -> action is PLAY (▶)
            float triW = size * 0.60f;
            float left = (size - triW) / 2.0f + 1.5f * density;
            float right = left + triW;
            Path tri = new Path();
            tri.moveTo(left, top);
            tri.lineTo(right, size / 2.0f);
            tri.lineTo(left, top + h);
            tri.close();
            c.drawPath(tri, paint);
        }

        return bmp;
    }

    public static PictureInPictureParams buildPiPParams(Activity act, boolean isPlaying) {
        if (act == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null;
        try {
            ArrayList<RemoteAction> actions = new ArrayList<RemoteAction>();
            Context ctx = act.getApplicationContext();

            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }

            // 1. Previous Episode Action
            Intent prevIntent = new Intent("com.crunchyroll.pip.PREV");
            prevIntent.setPackage(ctx.getPackageName());
            PendingIntent prevPending = PendingIntent.getBroadcast(ctx, 101, prevIntent, flags);
            Icon prevIcon = Icon.createWithBitmap(createPiPPrevBitmap(ctx));
            actions.add(new RemoteAction(prevIcon, "Previous", "Previous Episode", prevPending));

            // 2. Play / Pause Action
            Intent playPauseIntent = new Intent("com.crunchyroll.pip.PLAY_PAUSE");
            playPauseIntent.setPackage(ctx.getPackageName());
            PendingIntent playPausePending = PendingIntent.getBroadcast(ctx, 102, playPauseIntent, flags);
            Icon playPauseIcon = Icon.createWithBitmap(createPiPPlayPauseBitmap(ctx, isPlaying));
            String title = isPlaying ? "Pause" : "Play";
            actions.add(new RemoteAction(playPauseIcon, title, title, playPausePending));

            // 3. Next Episode Action
            Intent nextIntent = new Intent("com.crunchyroll.pip.NEXT");
            nextIntent.setPackage(ctx.getPackageName());
            PendingIntent nextPending = PendingIntent.getBroadcast(ctx, 103, nextIntent, flags);
            Icon nextIcon = Icon.createWithBitmap(createPiPNextBitmap(ctx));
            actions.add(new RemoteAction(nextIcon, "Next", "Next Episode", nextPending));

            Rational ratio = new Rational(16, 9);
            PictureInPictureParams.Builder builder = new PictureInPictureParams.Builder()
                    .setAspectRatio(ratio)
                    .setActions(actions);
            return builder.build();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static PictureInPictureParams buildPiPParams(Activity act) {
        return buildPiPParams(act, isCurrentlyPlaying());
    }

    public static void updatePiPActions(Activity act, boolean isPlaying) {
        if (act == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        try {
            if (act.isInPictureInPictureMode()) {
                PictureInPictureParams params = buildPiPParams(act, isPlaying);
                if (params != null) {
                    act.setPictureInPictureParams(params);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void updatePiPActions(Activity act) {
        updatePiPActions(act, isCurrentlyPlaying());
    }

    public static void enterPiPMode(Activity act) {
        if (!LiquidGlassFeatures.isPlayerPip()) return;
        if (act == null) return;
        try {
            registerPiPReceiver(act);
            startPiPSync(act);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                PictureInPictureParams params = buildPiPParams(act);
                if (params != null) {
                    act.enterPictureInPictureMode(params);
                } else {
                    Rational ratio = new Rational(16, 9);
                    act.enterPictureInPictureMode(new PictureInPictureParams.Builder().setAspectRatio(ratio).build());
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onPiPModeChanged(boolean isInPiP, Activity act) {
        onPiPModeChanged(act, isInPiP);
    }

    public static void onPiPModeChanged(Activity act, boolean isInPiP) {
        if (act == null) return;
        try {
            View anchor = act.findViewById(ID_PIP_BTN);
            if (anchor == null) anchor = act.findViewById(ID_FULLSCREEN_BTN);
            if (anchor == null) anchor = act.findViewById(android.R.id.content);

            if (isInPiP) {
                registerPiPReceiver(act);
                startPiPSync(act);
                updatePiPActions(act);
                modeBeforePiP = currentAspectMode;
                applyAspectRatioModeInternal(anchor, MODE_FIT, false);

                if (aspectDialogView != null) aspectDialogView.setVisibility(View.GONE);
                if (aspectToastView != null) aspectToastView.setVisibility(View.GONE);
                if (unlockPillView != null) unlockPillView.setVisibility(View.GONE);
                if (moreOptionsMenuCard != null) moreOptionsMenuCard.setVisibility(View.GONE);
            } else {
                stopPiPSync();
                applyAspectRatioModeInternal(anchor, modeBeforePiP, true);
            }
        } catch (Throwable ignored) {
        }
    }
    // ==========================================
    // 13. Aspect Ratio & Screen Fit Engine
    // ==========================================
    public static void cycleAspectRatioMode(View anchor) {
        int nextMode = (currentAspectMode + 1) % 5;
        setAspectRatioMode(anchor, nextMode, true);
    }

    public static void setAspectRatioMode(View anchor, int mode, boolean animate) {
        if (mode < 0 || mode > MODE_CROP) mode = MODE_FIT;
        currentAspectMode = mode;
        if (anchor != null) {
            Context ctx = anchor.getContext();
            SharedPreferences prefs = ctx.getSharedPreferences(PREF_ASPECT_RATIO, Context.MODE_PRIVATE);
            prefs.edit().putInt(KEY_CURRENT_MODE, mode).apply();
        }

        applyAspectRatioModeInternal(anchor, mode, animate);
        updateAspectButtonIcon(anchor);
        showAspectToast(anchor, mode);
    }

    public static void updateAspectButtonIcon(View anchor) {
        if (anchor == null) return;
        try {
            Activity act = findActivity(anchor.getContext());
            if (act != null) {
                ImageView btn = (ImageView) act.findViewById(ID_ASPECT_RATIO_BTN);
                if (btn != null) {
                    float density = act.getResources().getDisplayMetrics().density;
                    int size = (int) (36 * density);
                    btn.setImageDrawable(createAspectIconDrawable(act, size, density, currentAspectMode));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static AspectRatioFrameLayout findAspectRatioFrameLayout(View anchor) {
        if (anchor == null) return null;
        Activity act = findActivity(anchor.getContext());
        if (act != null) {
            View v = act.findViewById(ID_EXO_CONTENT_FRAME);
            if (v instanceof AspectRatioFrameLayout) {
                return (AspectRatioFrameLayout) v;
            }
            View vOld = act.findViewById(0x7f0b03c4);
            if (vOld instanceof AspectRatioFrameLayout) {
                return (AspectRatioFrameLayout) vOld;
            }
        }
        View pv = (playerViewRef != null) ? playerViewRef.get() : null;
        if (pv != null) {
            AspectRatioFrameLayout res = findAspectRatioFrameLayoutRecursive(pv);
            if (res != null) return res;
        }
        if (act != null && act.getWindow() != null) {
            AspectRatioFrameLayout res = findAspectRatioFrameLayoutRecursive(act.getWindow().getDecorView());
            if (res != null) return res;
        }
        ViewGroup root = findMainPlayerContainer(anchor);
        if (root != null) {
            return findAspectRatioFrameLayoutRecursive(root);
        }
        return null;
    }

    private static AspectRatioFrameLayout findAspectRatioFrameLayoutRecursive(View v) {
        if (v instanceof AspectRatioFrameLayout) {
            return (AspectRatioFrameLayout) v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                AspectRatioFrameLayout res = findAspectRatioFrameLayoutRecursive(vg.getChildAt(i));
                if (res != null) return res;
            }
        }
        return null;
    }

    public static SurfaceView findVideoSurfaceView(View anchor) {
        if (anchor == null) return null;
        AspectRatioFrameLayout frame = findAspectRatioFrameLayout(anchor);
        if (frame != null) {
            SurfaceView sv = findSurfaceViewRecursive(frame);
            if (sv != null) return sv;
        }
        View pv = (playerViewRef != null) ? playerViewRef.get() : null;
        if (pv != null) {
            SurfaceView sv = findSurfaceViewRecursive(pv);
            if (sv != null) return sv;
        }
        Activity act = findActivity(anchor.getContext());
        if (act != null && act.getWindow() != null) {
            SurfaceView sv = findSurfaceViewRecursive(act.getWindow().getDecorView());
            if (sv != null) return sv;
        }
        ViewGroup root = findMainPlayerContainer(anchor);
        if (root != null) {
            return findSurfaceViewRecursive(root);
        }
        return null;
    }

    private static SurfaceView findSurfaceViewRecursive(View v) {
        if (v instanceof SurfaceView) {
            return (SurfaceView) v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                SurfaceView res = findSurfaceViewRecursive(vg.getChildAt(i));
                if (res != null) return res;
            }
        }
        return null;
    }

    public static void applyAspectRatioModeInternal(View anchor, int mode, boolean animate) {
        if (anchor == null) return;
        try {
            AspectRatioFrameLayout frame = findAspectRatioFrameLayout(anchor);
            SurfaceView surface = findVideoSurfaceView(anchor);

            if (frame != null) {
                int resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT;
                switch (mode) {
                    case MODE_FIT:
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT;
                        break;
                    case MODE_FULL:
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM;
                        break;
                    case MODE_ORIGINAL:
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT;
                        break;
                    case MODE_STRETCH:
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL;
                        break;
                    case MODE_CROP:
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM;
                        break;
                }
                frame.setResizeMode(resizeMode);
            }

            if (surface != null) {
                if (mode == MODE_CROP) {
                    applyCropTransform(surface, cropZoom, cropPanX, cropPanY, animate);
                } else if (mode == MODE_ORIGINAL) {
                    apply100PercentScale(surface, frame, animate);
                } else {
                    resetSurfaceTransform(surface, animate);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void resetSurfaceTransform(View v, boolean animate) {
        if (v == null) return;
        if (animate) {
            v.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .translationX(0f)
                    .translationY(0f)
                    .setDuration(150)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        } else {
            v.setScaleX(1.0f);
            v.setScaleY(1.0f);
            v.setTranslationX(0f);
            v.setTranslationY(0f);
        }
    }

    private static void applyCropTransform(View v, float zoom, float panX, float panY, boolean animate) {
        if (v == null) return;
        if (zoom < 1.0f) zoom = 1.0f;
        if (zoom > 3.0f) zoom = 3.0f;

        float maxPanX = (v.getWidth() * (zoom - 1.0f)) / 2.0f;
        float maxPanY = (v.getHeight() * (zoom - 1.0f)) / 2.0f;
        if (maxPanX < 0) maxPanX = 0;
        if (maxPanY < 0) maxPanY = 0;

        if (panX > maxPanX) panX = maxPanX;
        if (panX < -maxPanX) panX = -maxPanX;
        if (panY > maxPanY) panY = maxPanY;
        if (panY < -maxPanY) panY = -maxPanY;

        cropPanX = panX;
        cropPanY = panY;

        if (animate) {
            v.animate()
                    .scaleX(zoom)
                    .scaleY(zoom)
                    .translationX(panX)
                    .translationY(panY)
                    .setDuration(150)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        } else {
            v.setScaleX(zoom);
            v.setScaleY(zoom);
            v.setTranslationX(panX);
            v.setTranslationY(panY);
        }
    }

    private static void apply100PercentScale(View surface, AspectRatioFrameLayout frame, boolean animate) {
        if (surface == null) return;
        resetSurfaceTransform(surface, animate);
    }

    public static void showAspectToast(View anchor, int mode) {
        if (anchor == null || mode < 0 || mode >= MODE_NAMES.length) return;
        try {
            Activity act = findActivity(anchor.getContext());
            ViewGroup container = null;
            if (act != null) {
                View content = act.findViewById(android.R.id.content);
                if (content instanceof ViewGroup) container = (ViewGroup) content;
            }
            if (container == null) {
                container = findMainPlayerContainer(anchor);
            }
            if (container == null) return;

            Context ctx = container.getContext();
            float density = ctx.getResources().getDisplayMetrics().density;

            if (aspectToastView == null || aspectToastView.getParent() != container) {
                if (aspectToastView != null && aspectToastView.getParent() instanceof ViewGroup) {
                    ((ViewGroup) aspectToastView.getParent()).removeView(aspectToastView);
                }

                LinearLayout toast = new LinearLayout(ctx);
                toast.setOrientation(LinearLayout.VERTICAL);
                toast.setGravity(Gravity.CENTER);

                int padH = (int) (18 * density);
                int padV = (int) (10 * density);
                toast.setPadding(padH, padV, padH, padV);

                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(16 * density);
                bg.setColor(Color.parseColor("#80121318")); // 50% transparent obsidian glass
                bg.setStroke((int) (1.2f * density), Color.parseColor("#33FFFFFF"));
                toast.setBackground(bg);

                TextView title = new TextView(ctx);
                title.setTextColor(Color.WHITE);
                title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                title.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                title.setGravity(Gravity.CENTER);
                toast.addView(title);
                aspectToastTitle = title;

                TextView sub = new TextView(ctx);
                sub.setTextColor(Color.parseColor("#B0B0B0"));
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                sub.setGravity(Gravity.CENTER);
                sub.setPadding(0, (int) (2 * density), 0, 0);
                toast.addView(sub);
                aspectToastSub = sub;

                FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                flp.gravity = Gravity.CENTER_HORIZONTAL | Gravity.TOP;
                flp.topMargin = (int) (68 * density);
                toast.setLayoutParams(flp);

                aspectToastView = toast;
                container.addView(aspectToastView);
            }

            if (aspectToastTitle != null) {
                aspectToastTitle.setText(MODE_NAMES[mode]);
            }
            if (aspectToastSub != null) {
                aspectToastSub.setText(MODE_SUBTITLES[mode]);
            }

            if (aspectToastHideRunnable != null) {
                handler.removeCallbacks(aspectToastHideRunnable);
            }

            aspectToastView.setVisibility(View.VISIBLE);
            aspectToastView.animate().cancel();
            aspectToastView.setAlpha(1.0f);
            aspectToastView.setScaleX(1.0f);
            aspectToastView.setScaleY(1.0f);

            aspectToastHideRunnable = new Runnable() {
                @Override
                public void run() {
                    if (aspectToastView != null) {
                        aspectToastView.animate()
                                .alpha(0f)
                                .scaleX(0.90f)
                                .scaleY(0.90f)
                                .setDuration(200)
                                .withEndAction(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (aspectToastView != null) {
                                            aspectToastView.setVisibility(View.GONE);
                                        }
                                    }
                                })
                                .start();
                    }
                }
            };
            handler.postDelayed(aspectToastHideRunnable, 1500);
        } catch (Throwable ignored) {
        }
    }

    public static void showAspectRatioDialog(final View anchor) {
        if (!LiquidGlassFeatures.isPlayerAspectRatio()) return;
        if (anchor == null) return;
        handler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Activity act = findActivity(anchor.getContext());
                    ViewGroup resolvedContainer = null;
                    if (act != null) {
                        View content = act.findViewById(android.R.id.content);
                        if (content instanceof ViewGroup) resolvedContainer = (ViewGroup) content;
                    }
                    if (resolvedContainer == null) {
                        resolvedContainer = findMainPlayerContainer(anchor);
                    }
                    if (resolvedContainer == null) return;
                    final ViewGroup container = resolvedContainer;

                    final Context ctx = container.getContext();
                    final float density = ctx.getResources().getDisplayMetrics().density;

                    if (aspectDialogView != null && aspectDialogView.getParent() instanceof ViewGroup) {
                        ((ViewGroup) aspectDialogView.getParent()).removeView(aspectDialogView);
                        aspectDialogView = null;
                    }

                    final FrameLayout scrim = new FrameLayout(ctx);
                    scrim.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));
                    scrim.setBackgroundColor(Color.parseColor("#66000000"));
                    scrim.setClickable(true);

                    final LinearLayout dialog = new LinearLayout(ctx);
                    dialog.setOrientation(LinearLayout.VERTICAL);

                    int screenWidth = ctx.getResources().getDisplayMetrics().widthPixels;
                    int screenHeight = ctx.getResources().getDisplayMetrics().heightPixels;
                    boolean isLandscape = screenWidth > screenHeight;
                    int dialogW = Math.min((int) (360 * density), (int) (screenWidth * 0.88f));
                    FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(
                            dialogW,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    dlp.gravity = Gravity.CENTER;
                    int safeMargin = (int) ((isLandscape ? 8 : 16) * density);
                    dlp.topMargin = safeMargin;
                    dlp.bottomMargin = safeMargin;
                    dialog.setLayoutParams(dlp);

                    GradientDrawable bg = new GradientDrawable();
                    bg.setCornerRadius(18 * density);
                    bg.setColor(Color.parseColor("#8014151B")); // 50% transparent glass
                    bg.setStroke((int) (1.2f * density), Color.parseColor("#33FFFFFF"));
                    dialog.setBackground(bg);
                    int padH = (int) ((isLandscape ? 14 : 16) * density);
                    int padTop = (int) ((isLandscape ? 12 : 16) * density);
                    int padBot = (int) ((isLandscape ? 10 : 14) * density);
                    dialog.setPadding(padH, padTop, padH, padBot);

                    TextView title = new TextView(ctx);
                    title.setText("Aspect Ratio / Screen Fit");
                    title.setTextColor(Color.WHITE);
                    title.setTextSize(TypedValue.COMPLEX_UNIT_SP, isLandscape ? 15.5f : 17f);
                    title.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                    title.setPadding(0, 0, 0, (int) ((isLandscape ? 6 : 10) * density));
                    dialog.addView(title);

                    android.widget.ScrollView scrollView = new android.widget.ScrollView(ctx);
                    scrollView.setVerticalScrollBarEnabled(false);
                    LinearLayout rowsContainer = new LinearLayout(ctx);
                    rowsContainer.setOrientation(LinearLayout.VERTICAL);

                    final String[] modeLabels = new String[] {
                            "FIT SCREEN",
                            "FULL SCREEN",
                            "100% SCREEN",
                            "STRETCH",
                            "CUSTOM CROP"
                    };
                    final String[] modeDescs = new String[] {
                            "Fit to screen \u2022 Original aspect ratio",
                            "Full screen \u2022 Zoom to fill (no black bars)",
                            "Original resolution \u2022 1:1 pixel mapping",
                            "Stretch to fill screen \u2022 Ignore ratio",
                            "Custom Crop \u2022 Pinch to zoom, drag to pan"
                    };

                    for (int i = 0; i < modeLabels.length; i++) {
                        final int modeIdx = i;
                        final boolean isSelected = (modeIdx == currentAspectMode);

                        LinearLayout row = new LinearLayout(ctx);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setGravity(Gravity.CENTER_VERTICAL);
                        int padRowH = (int) ((isLandscape ? 8 : 10) * density);
                        int padRowV = (int) ((isLandscape ? 6 : 10) * density);
                        row.setPadding(padRowH, padRowV, padRowH, padRowV);

                        TypedValue outValue = new TypedValue();
                        if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)) {
                            row.setBackgroundResource(outValue.resourceId);
                        }

                        ImageView icon = new ImageView(ctx);
                        int iconSize = (int) ((isLandscape ? 22 : 26) * density);
                        icon.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));
                        icon.setImageDrawable(createAspectIconDrawable(ctx, iconSize, density, modeIdx));
                        row.addView(icon);

                        LinearLayout textCol = new LinearLayout(ctx);
                        textCol.setOrientation(LinearLayout.VERTICAL);
                        LinearLayout.LayoutParams tclp = new LinearLayout.LayoutParams(
                                0,
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                1.0f
                        );
                        tclp.leftMargin = (int) (12 * density);
                        textCol.setLayoutParams(tclp);

                        TextView name = new TextView(ctx);
                        name.setLayoutParams(new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        ));
                        name.setText(modeLabels[modeIdx]);
                        name.setTextColor(isSelected ? Color.parseColor("#F47521") : Color.WHITE);
                        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, isLandscape ? 13f : 14f);
                        name.setTypeface(Typeface.create(Typeface.DEFAULT, isSelected ? Typeface.BOLD : Typeface.NORMAL));
                        name.setVisibility(View.VISIBLE);
                        textCol.addView(name);

                        TextView desc = new TextView(ctx);
                        desc.setLayoutParams(new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        ));
                        desc.setText(modeDescs[modeIdx]);
                        desc.setTextColor(Color.parseColor("#B0B0B0"));
                        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, isLandscape ? 10.5f : 11f);
                        desc.setVisibility(View.VISIBLE);
                        textCol.addView(desc);

                        row.addView(textCol);

                        if (isSelected) {
                            ImageView check = new ImageView(ctx);
                            int checkSize = (int) (18 * density);
                            check.setLayoutParams(new LinearLayout.LayoutParams(checkSize, checkSize));
                            check.setImageDrawable(createCheckmarkIconDrawable(ctx, checkSize, density));
                            row.addView(check);
                        }

                        row.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                setAspectRatioMode(anchor, modeIdx, true);
                                container.removeView(scrim);
                                aspectDialogView = null;
                            }
                        });

                        rowsContainer.addView(row);
                    }

                    scrollView.addView(rowsContainer, new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    ));
                    LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    scrollView.setLayoutParams(svLp);
                    dialog.addView(scrollView);

                    TextView btnClose = new TextView(ctx);
                    btnClose.setText("Close");
                    btnClose.setTextColor(Color.parseColor("#F47521"));
                    btnClose.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                    btnClose.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                    btnClose.setGravity(Gravity.END);
                    btnClose.setPadding((int) (12 * density), (int) ((isLandscape ? 8 : 12) * density), (int) (8 * density), (int) (2 * density));
                    btnClose.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            container.removeView(scrim);
                            aspectDialogView = null;
                        }
                    });
                    dialog.addView(btnClose);

                    scrim.addView(dialog);
                    scrim.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            container.removeView(scrim);
                            aspectDialogView = null;
                        }
                    });

                    container.addView(scrim);
                    aspectDialogView = scrim;
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static boolean handleCropGestureMove(ViewGroup gesturesLayout, MotionEvent event) {
        if (!LiquidGlassFeatures.isPlayerAspectRatio()) return false;
        if (currentAspectMode != MODE_CROP) return false;
        if (gesturesLayout == null || event == null) return false;

        SurfaceView surface = findVideoSurfaceView(gesturesLayout);
        if (surface == null) return false;

        int pointerCount = event.getPointerCount();
        if (pointerCount >= 2) {
            float x1 = event.getX(0);
            float y1 = event.getY(0);
            float x2 = event.getX(1);
            float y2 = event.getY(1);
            float dist = (float) Math.hypot(x2 - x1, y2 - y1);

            if (!isPinchZooming) {
                isPinchZooming = true;
                pinchStartDist = dist;
                pinchStartZoom = cropZoom;
            } else {
                if (pinchStartDist > 10.0f) {
                    float factor = dist / pinchStartDist;
                    float targetZoom = pinchStartZoom * factor;
                    if (targetZoom < 1.0f) targetZoom = 1.0f;
                    if (targetZoom > 3.0f) targetZoom = 3.0f;
                    cropZoom = targetZoom;
                    applyCropTransform(surface, cropZoom, cropPanX, cropPanY, false);
                }
            }
            return true;
        } else if (pointerCount == 1 && cropZoom > 1.01f) {
            float x = event.getX(0);
            float y = event.getY(0);

            if (!isCropDragging) {
                isCropDragging = true;
                lastCropTouchX = x;
                lastCropTouchY = y;
            } else {
                float dx = x - lastCropTouchX;
                float dy = y - lastCropTouchY;
                lastCropTouchX = x;
                lastCropTouchY = y;

                cropPanX += dx;
                cropPanY += dy;
                applyCropTransform(surface, cropZoom, cropPanX, cropPanY, false);
            }
            return true;
        }
        return false;
    }

    public static boolean handleDoubleTap(ViewGroup container, MotionEvent event) {
        if (isScreenLocked) {
            showUnlockPill(container);
            return true;
        }

        if (container == null || event == null) return false;

        float tapX = event.getX();
        int width = container.getWidth();
        if (width <= 0 && container.getContext() != null) {
            width = container.getContext().getResources().getDisplayMetrics().widthPixels;
        }
        float ratio = (width > 0) ? (tapX / (float) width) : 0.5f;

        // Middle region (between 33% and 67%): toggle play/pause with animation
        if (ratio >= 0.33f && ratio <= 0.67f) {
            if (!LiquidGlassFeatures.isPlayerCenterDoubleTap()) return false;
            container.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            togglePlayPauseWithDoubleTap(container);
            return true;
        }

        // Left / Right regions: glowing minimal floating skip overlay with unlimited multi-tap accumulation
        if (!LiquidGlassFeatures.isPlayerDoubleTapSkip()) return false;
        boolean isForward = ratio > 0.67f;
        handleSkipDoubleTap(container, isForward);
        return true;
    }

    public static void togglePlayPauseWithDoubleTap(final ViewGroup container) {
        if (container == null) return;
        container.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (isScreenLocked) {
                        showUnlockButton(container);
                        return;
                    }
                    lastButtonAnimTime = System.currentTimeMillis();
                    boolean currentlyPlaying = isCurrentlyPlaying();
                    final boolean nextPlaying = !currentlyPlaying;
                    lastSyncPlaying = nextPlaying;

                    // 1. Toggle playback via native controller gateway
                    togglePlaybackNative();

                    Activity act = findActivity(container.getContext());
                    if (act != null) {
                        updatePiPActions(act, nextPlaying);
                    }

                    // 2. Reveal controls & restart unified auto-hide timer via ControlsVisibilityViewModel
                    showControlsAndRestartTimer(container);

                    // 3. Sync bottom play icon with animation (no center/top overlay icon)
                    ViewGroup mainContainer = findMainPlayerContainer(container);
                    ImageView bottomPlayBtn = null;
                    if (mainContainer != null) {
                        View v = mainContainer.findViewById(ID_BOTTOM_PLAY_BTN);
                        if (v instanceof ImageView) bottomPlayBtn = (ImageView) v;
                    }
                    if (bottomPlayBtn == null && bottomToolbarRef != null && bottomToolbarRef.get() != null) {
                        View v = bottomToolbarRef.get().findViewById(ID_BOTTOM_PLAY_BTN);
                        if (v instanceof ImageView) bottomPlayBtn = (ImageView) v;
                    }
                    if (bottomPlayBtn != null) {
                        animateBottomPlayPause(bottomPlayBtn, nextPlaying);
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }
    private static void saveCropPreferences(Context ctx) {
        if (ctx == null) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREF_ASPECT_RATIO, Context.MODE_PRIVATE);
            prefs.edit().putFloat(KEY_CROP_ZOOM, cropZoom).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void resetCropZoom(View anchor) {
        if (anchor == null) return;
        try {
            cropZoom = 1.0f;
            cropPanX = 0f;
            cropPanY = 0f;
            SurfaceView surface = findVideoSurfaceView(anchor);
            if (surface != null) {
                applyCropTransform(surface, 1.0f, 0f, 0f, true);
            }
            saveCropPreferences(anchor.getContext());
        } catch (Throwable ignored) {
        }
    }

    // ==========================================
    // 14. Subtitle Discovery, Registration & State
    // ==========================================
    public static void registerSubtitlesView(final View view) {
        if (view == null) return;
        view.post(new Runnable() {
            @Override
            public void run() {
                cacheSubtitleView(view);
                restoreSubtitleState(view);
            }
        });
    }

    private static synchronized void cacheSubtitleView(View v) {
        if (v == null) return;
        for (WeakReference<View> ref : cachedSubtitleViews) {
            if (ref != null && ref.get() == v) return;
        }
        cachedSubtitleViews.add(new WeakReference<View>(v));
    }

    public static synchronized List<View> getAllSubtitleViews(View anchor) {
        List<View> list = new ArrayList<View>();
        Activity act = (anchor != null) ? findActivity(anchor.getContext()) : null;
        if (act == null && activeActivityRef != null) act = activeActivityRef.get();
        if (act != null) {
            int[] ids = { ID_EXO_SUBTITLES, ID_SUBTITLES_RENDERER };
            for (int id : ids) {
                View v = act.findViewById(id);
                if (v != null && !list.contains(v)) {
                    list.add(v);
                    cacheSubtitleView(v);
                }
            }
        }
        for (WeakReference<View> ref : cachedSubtitleViews) {
            if (ref != null) {
                View v = ref.get();
                if (v != null && !list.contains(v)) {
                    list.add(v);
                }
            }
        }
        View pv = (playerViewRef != null) ? playerViewRef.get() : null;
        if (pv != null) {
            int[] knownIds = { ID_EXO_SUBTITLES, ID_SUBTITLES_RENDERER };
            collectSubtitleViewsRecursive(pv, list, knownIds);
        }
        if (anchor != null) {
            ViewGroup root = findMainPlayerContainer(anchor);
            if (root != null) {
                int[] knownIds = { ID_EXO_SUBTITLES, ID_SUBTITLES_RENDERER };
                collectSubtitleViewsRecursive(root, list, knownIds);
            }
        }
        return list;
    }

    private static void collectSubtitleViewsRecursive(View v, List<View> list, int[] knownIds) {
        if (v == null) return;
        int id = v.getId();
        for (int kId : knownIds) {
            if (id == kId && !list.contains(v)) {
                list.add(v);
                cacheSubtitleView(v);
                break;
            }
        }
        String cls = v.getClass().getName();
        if ((cls.contains("SubtitleView") || cls.contains("SubtitlesView")) && !list.contains(v)) {
            list.add(v);
            cacheSubtitleView(v);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                collectSubtitleViewsRecursive(vg.getChildAt(i), list, knownIds);
            }
        }
    }

    public static void applyTransformToSubtitleViews(List<View> views, float transY, float scale) {
        if (views == null) return;
        for (View v : views) {
            if (v != null) {
                v.setTranslationY(transY);
                v.setScaleX(scale);
                v.setScaleY(scale);
            }
        }
    }

    private static String getSubPrefSuffix(Context ctx) {
        if (ctx != null && ctx.getResources() != null
                && ctx.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {
            return "_port";
        }
        return "_land";
    }

    private static void loadSubtitlePreferencesSync(Context ctx) {
        if (ctx == null) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            float density = ctx.getResources().getDisplayMetrics().density;
            String suffix = getSubPrefSuffix(ctx);
            String offKey = PREF_KEY_OFFSET_DP + suffix;
            String scaleKey = PREF_KEY_SCALE + suffix;

            float offsetDp;
            float scale;
            if (prefs.contains(offKey)) {
                offsetDp = prefs.getFloat(offKey, DEFAULT_OFFSET_DP);
            } else if ("_land".equals(suffix) && prefs.contains(PREF_KEY_OFFSET_DP)) {
                offsetDp = prefs.getFloat(PREF_KEY_OFFSET_DP, DEFAULT_OFFSET_DP);
            } else {
                offsetDp = DEFAULT_OFFSET_DP;
            }

            if (prefs.contains(scaleKey)) {
                scale = prefs.getFloat(scaleKey, DEFAULT_SCALE);
            } else if ("_land".equals(suffix) && prefs.contains(PREF_KEY_SCALE)) {
                scale = prefs.getFloat(PREF_KEY_SCALE, DEFAULT_SCALE);
            } else {
                scale = DEFAULT_SCALE;
            }

            subBaseUserOffsetY = offsetDp * density;
            subCurrentScale = scale;
        } catch (Throwable ignored) {
        }
    }

    public static void restoreSubtitleState(final View anchor) {
        if (anchor == null) return;
        anchor.post(new Runnable() {
            @Override
            public void run() {
                try {
                    loadSubtitlePreferencesSync(anchor.getContext());
                    lastAppliedSubTransY = Float.NaN;
                    updateDynamicSubtitlePosition(anchor, controlsVisibleState, false);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void applySubtitleViewShift(View view) {
        registerSubtitlesView(view);
    }

    public static int getSubtitleBottomMargin(Context context) {
        if (context == null) return 210;
        float density = context.getResources().getDisplayMetrics().density;
        return (int) (80 * density);
    }

    public static float adjustSubtitleY(float y, int viewHeight, Context context) {
        if (context == null) return y - 210.0f;
        float density = context.getResources().getDisplayMetrics().density;
        float shift = 80.0f * density;
        return y - shift;
    }

    private static void saveSubtitlePreferences(Context ctx, float transY, float scale) {
        if (ctx == null) return;
        try {
            float density = ctx.getResources().getDisplayMetrics().density;
            float offsetDp = transY / density;
            String suffix = getSubPrefSuffix(ctx);
            SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit()
                    .putFloat(PREF_KEY_OFFSET_DP + suffix, offsetDp)
                    .putFloat(PREF_KEY_SCALE + suffix, scale)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    // ==========================================
    // 15. Subtitle Drag & Pinch Adjustment Mode
    // ==========================================
    public static boolean isSubtitleAdjustmentActive() {
        return isSubtitleAdjustActive;
    }

    public static boolean isTouchInSubtitleZone(ViewGroup gesturesLayout, MotionEvent event) {
        if (gesturesLayout == null || event == null) return false;
        try {
            float rawX = event.getRawX();
            float rawY = event.getRawY();
            float density = gesturesLayout.getResources().getDisplayMetrics().density;
            int halfPatch = Math.max(12, Math.round(16.0f * density)); // 32dp x 32dp hit-test patch around finger
            int patchSize = halfPatch * 2;
            List<View> views = getAllSubtitleViews(gesturesLayout);

            for (View sv : views) {
                if (sv == null || sv.getVisibility() != View.VISIBLE || !sv.isLaidOut()
                        || sv.getWidth() <= 0 || sv.getHeight() <= 0) {
                    continue;
                }
                int[] loc = new int[2];
                sv.getLocationOnScreen(loc);
                float sx = Math.max(0.1f, sv.getScaleX());
                float sy = Math.max(0.1f, sv.getScaleY());

                float rightScreen = loc[0] + (sv.getWidth() * sx);
                float bottomScreen = loc[1] + (sv.getHeight() * sy);
                if (rawX < loc[0] - halfPatch || rawX > rightScreen + halfPatch
                        || rawY < loc[1] - halfPatch || rawY > bottomScreen + halfPatch) {
                    continue;
                }

                float lx = (rawX - loc[0]) / sx;
                float ly = (rawY - loc[1]) / sy;

                Bitmap patch = Bitmap.createBitmap(patchSize, patchSize, Bitmap.Config.ARGB_8888);
                try {
                    Canvas c = new Canvas(patch);
                    c.translate(-(lx - halfPatch), -(ly - halfPatch));
                    sv.draw(c);
                    int[] pixels = new int[patchSize * patchSize];
                    patch.getPixels(pixels, 0, patchSize, 0, 0, patchSize, patchSize);
                    for (int px : pixels) {
                        if (((px >>> 24) & 0xFF) > 20) {
                            return true;
                        }
                    }
                } finally {
                    patch.recycle();
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void startSubtitleAdjustment(ViewGroup gesturesLayout, MotionEvent event) {
        if (!LiquidGlassFeatures.isPlayerSubtitleDragResize()) return;
        if (gesturesLayout == null || event == null) return;
        try {
            isSubtitleAdjustActive = true;
            subTouchStartY = event.getRawY();
            subInitialTranslationY = subCurrentTranslationY;
            isPinching = false;

            List<View> views = getAllSubtitleViews(gesturesLayout);
            if (!views.isEmpty()) {
                subInitialTranslationY = views.get(0).getTranslationY();
                subCurrentTranslationY = subInitialTranslationY;
                subCurrentScale = views.get(0).getScaleX();
            }

            gesturesLayout.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            showSubtitleHud(gesturesLayout);
            updateSubtitleHud(gesturesLayout.getContext(), subCurrentTranslationY, subCurrentScale);
        } catch (Throwable ignored) {
        }
    }

    public static boolean updateSubtitleAdjustment(ViewGroup gesturesLayout, MotionEvent event) {
        if (!isSubtitleAdjustActive) return false;
        if (gesturesLayout == null || event == null) return false;

        try {
            Context ctx = gesturesLayout.getContext();
            List<View> views = getAllSubtitleViews(gesturesLayout);

            int pointerCount = event.getPointerCount();
            if (pointerCount >= 2) {
                float x1 = event.getX(0);
                float y1 = event.getY(0);
                float x2 = event.getX(1);
                float y2 = event.getY(1);
                float dist = (float) Math.hypot(x2 - x1, y2 - y1);

                if (!isPinching) {
                    isPinching = true;
                    initialPinchDist = dist;
                    pinchBaseScale = subCurrentScale;
                } else {
                    if (initialPinchDist > 10.0f) {
                        float scaleFactor = dist / initialPinchDist;
                        float targetScale = pinchBaseScale * scaleFactor;
                        if (targetScale < 0.50f) targetScale = 0.50f;
                        if (targetScale > 2.50f) targetScale = 2.50f;
                        subCurrentScale = targetScale;
                        applyTransformToSubtitleViews(views, subCurrentTranslationY, subCurrentScale);
                    }
                }
            } else {
                isPinching = false;
                float currentY = event.getRawY();
                float deltaY = currentY - subTouchStartY;
                subCurrentTranslationY = subInitialTranslationY + deltaY;
                applyTransformToSubtitleViews(views, subCurrentTranslationY, subCurrentScale);
            }

            updateSubtitleHud(ctx, subCurrentTranslationY, subCurrentScale);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean endSubtitleAdjustment(ViewGroup gesturesLayout) {
        if (!isSubtitleAdjustActive) return false;
        try {
            isSubtitleAdjustActive = false;
            isPinching = false;
            if (gesturesLayout != null) {
                Context ctx = gesturesLayout.getContext();
                subBaseUserOffsetY = subCurrentTranslationY;
                saveSubtitlePreferences(ctx, subBaseUserOffsetY, subCurrentScale);
                lastAppliedSubTransY = Float.NaN;
                gesturesLayout.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                scheduleSubtitleHudHide(4000);
            }
            return true;
        } catch (Throwable ignored) {
            isSubtitleAdjustActive = false;
            return false;
        }
    }

    public static void nudgeSubtitleOffsetY(View anchor, float deltaDp) {
        if (anchor == null) return;
        try {
            Context ctx = anchor.getContext();
            float density = ctx.getResources().getDisplayMetrics().density;
            subBaseUserOffsetY += (deltaDp * density);
            subCurrentTranslationY = subBaseUserOffsetY;
            lastAppliedSubTransY = Float.NaN;

            List<View> views = getAllSubtitleViews(anchor);
            applyTransformToSubtitleViews(views, subBaseUserOffsetY, subCurrentScale);
            saveSubtitlePreferences(ctx, subBaseUserOffsetY, subCurrentScale);
            updateSubtitleHud(ctx, subBaseUserOffsetY, subCurrentScale);
            scheduleSubtitleHudHide(6000);
        } catch (Throwable ignored) {
        }
    }

    public static void adjustSubtitleScaleDelta(View anchor, float delta) {
        if (anchor == null) return;
        try {
            Context ctx = anchor.getContext();
            subCurrentScale += delta;
            if (subCurrentScale < 0.50f) subCurrentScale = 0.50f;
            if (subCurrentScale > 2.50f) subCurrentScale = 2.50f;

            lastAppliedSubTransY = Float.NaN;
            List<View> views = getAllSubtitleViews(anchor);
            applyTransformToSubtitleViews(views, subBaseUserOffsetY, subCurrentScale);
            saveSubtitlePreferences(ctx, subBaseUserOffsetY, subCurrentScale);
            updateSubtitleHud(ctx, subBaseUserOffsetY, subCurrentScale);
            scheduleSubtitleHudHide(6000);
        } catch (Throwable ignored) {
        }
    }

    public static void resetSubtitleState(View anchor) {
        if (anchor == null) return;
        try {
            Context ctx = anchor.getContext();
            float density = ctx.getResources().getDisplayMetrics().density;
            float defaultTransY = DEFAULT_OFFSET_DP * density;

            subBaseUserOffsetY = defaultTransY;
            subCurrentTranslationY = defaultTransY;
            subCurrentScale = DEFAULT_SCALE;
            lastAppliedSubTransY = Float.NaN;

            saveSubtitlePreferences(ctx, defaultTransY, DEFAULT_SCALE);
            updateDynamicSubtitlePosition(anchor, controlsVisibleState, true);
            updateSubtitleHud(ctx, defaultTransY, DEFAULT_SCALE);
            scheduleSubtitleHudHide(3500);
        } catch (Throwable ignored) {
        }
    }

    public static void toggleSubtitleControls(final View anchor) {
        if (anchor == null) return;
        anchor.post(new Runnable() {
            @Override
            public void run() {
                try {
                    ViewGroup container = findMainPlayerContainer(anchor);
                    if (container == null) return;

                    if (subtitleHudView != null && subtitleHudView.getVisibility() == View.VISIBLE) {
                        animateHudOut(subtitleHudView);
                    } else {
                        showSubtitleHud(container);
                        updateSubtitleHud(container.getContext(), subCurrentTranslationY, subCurrentScale);
                        scheduleSubtitleHudHide(6000);
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void applySubtitleHudLayoutParams(View hud, ViewGroup container, boolean isPortrait, float density) {
        if (hud == null || container == null) return;
        int screenW = container.getResources().getDisplayMetrics().widthPixels;
        int targetW = Math.min((int) ((isPortrait ? 340 : 400) * density), Math.max((int) (240 * density), screenW - (int) (32 * density)));

        if (container instanceof FrameLayout) {
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                    targetW,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            if (isPortrait) {
                flp.gravity = Gravity.CENTER;
            } else {
                flp.gravity = Gravity.CENTER_HORIZONTAL | Gravity.TOP;
                flp.topMargin = (int) (54 * density);
            }
            hud.setLayoutParams(flp);
        } else if (container instanceof RelativeLayout) {
            RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
                    targetW,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            if (isPortrait) {
                rlp.addRule(RelativeLayout.CENTER_IN_PARENT, RelativeLayout.TRUE);
            } else {
                rlp.addRule(RelativeLayout.CENTER_HORIZONTAL, RelativeLayout.TRUE);
                rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.TRUE);
                rlp.topMargin = (int) (54 * density);
            }
            hud.setLayoutParams(rlp);
        } else {
            ViewGroup.MarginLayoutParams mlp = new ViewGroup.MarginLayoutParams(
                    targetW,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            mlp.leftMargin = (int) (16 * density);
            mlp.rightMargin = (int) (16 * density);
            mlp.topMargin = (int) (54 * density);
            hud.setLayoutParams(mlp);
        }
    }

    public static void showSubtitleHud(ViewGroup parent) {
        if (parent == null) return;
        Activity act = findActivity(parent.getContext());
        ViewGroup resolvedContainer = null;
        if (act != null) {
            View content = act.findViewById(android.R.id.content);
            if (content instanceof ViewGroup) resolvedContainer = (ViewGroup) content;
        }
        if (resolvedContainer == null) {
            resolvedContainer = findMainPlayerContainer(parent);
        }
        if (resolvedContainer == null) return;
        final ViewGroup container = resolvedContainer;

        Context ctx = container.getContext();
        final float density = ctx.getResources().getDisplayMetrics().density;
        int orientation = ctx.getResources().getConfiguration().orientation;
        boolean isPortrait = (orientation == Configuration.ORIENTATION_PORTRAIT);

        if (subtitleHudView == null || subtitleHudView.getParent() != container) {
            if (subtitleHudView != null && subtitleHudView.getParent() instanceof ViewGroup) {
                ((ViewGroup) subtitleHudView.getParent()).removeView(subtitleHudView);
            }

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            int padH = (int) (16 * density);
            int padV = (int) (12 * density);
            root.setPadding(padH, padV, padH, padV);

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(18 * density);
            bg.setColor(Color.parseColor("#80191A1D")); // 50% transparent glass
            bg.setStroke((int) (1.0f * density), Color.parseColor("#33FFFFFF"));
            root.setBackground(bg);

            // 1. Header Layout (Title + Details on Left, Close 'X' button on Right)
            RelativeLayout header = new RelativeLayout(ctx);
            header.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            LinearLayout titleGroup = new LinearLayout(ctx);
            titleGroup.setOrientation(LinearLayout.VERTICAL);
            RelativeLayout.LayoutParams lpTitleGroup = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lpTitleGroup.addRule(RelativeLayout.ALIGN_PARENT_LEFT, RelativeLayout.TRUE);
            lpTitleGroup.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
            titleGroup.setLayoutParams(lpTitleGroup);

            TextView title = new TextView(ctx);
            title.setText("Subtitle Customization");
            title.setTextColor(Color.WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            titleGroup.addView(title);
            subHudTitle = title;

            TextView details = new TextView(ctx);
            details.setTextColor(Color.parseColor("#B3FFFFFF"));
            details.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            details.setPadding(0, (int) (2 * density), 0, 0);
            titleGroup.addView(details);
            subHudDetails = details;

            header.addView(titleGroup);

            TextView closeBtn = new TextView(ctx);
            closeBtn.setText("✕");
            closeBtn.setTextColor(Color.WHITE);
            closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            closeBtn.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            closeBtn.setGravity(Gravity.CENTER);
            int closeSize = (int) (30 * density);
            RelativeLayout.LayoutParams lpClose = new RelativeLayout.LayoutParams(closeSize, closeSize);
            lpClose.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, RelativeLayout.TRUE);
            lpClose.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
            closeBtn.setLayoutParams(lpClose);

            GradientDrawable closeBg = new GradientDrawable();
            closeBg.setShape(GradientDrawable.OVAL);
            closeBg.setColor(Color.parseColor("#26FFFFFF"));
            closeBtn.setBackground(closeBg);
            closeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    animateHudOut(subtitleHudView);
                }
            });
            header.addView(closeBtn);

            root.addView(header);

            View spacer = new View(ctx);
            spacer.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    (int) (10 * density)
            ));
            root.addView(spacer);

            // 2. Clean 2-Row Button Layout so every label is 100% readable in Portrait & Landscape
            LinearLayout row1 = new LinearLayout(ctx);
            row1.setOrientation(LinearLayout.HORIZONTAL);
            row1.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams r1lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            r1lp.bottomMargin = (int) (6 * density);
            row1.setLayoutParams(r1lp);

            row1.addView(createSubtitleQuickButton(ctx, density, "⬆ Up", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    nudgeSubtitleOffsetY(v, -15.0f);
                }
            }));
            row1.addView(createSubtitleQuickButton(ctx, density, "⬇ Down", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    nudgeSubtitleOffsetY(v, 15.0f);
                }
            }));
            row1.addView(createSubtitleQuickButton(ctx, density, "Reset", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    resetSubtitleState(v);
                }
            }));
            root.addView(row1);

            LinearLayout row2 = new LinearLayout(ctx);
            row2.setOrientation(LinearLayout.HORIZONTAL);
            row2.setGravity(Gravity.CENTER);
            row2.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            row2.addView(createSubtitleQuickButton(ctx, density, "A− Smaller", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    adjustSubtitleScaleDelta(v, -0.05f);
                }
            }));
            row2.addView(createSubtitleQuickButton(ctx, density, "A+ Larger", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    adjustSubtitleScaleDelta(v, 0.05f);
                }
            }));
            root.addView(row2);

            applySubtitleHudLayoutParams(root, container, isPortrait, density);

            subtitleHudView = root;
            container.addView(subtitleHudView);

            container.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                private int lastOrient = -1;
                @Override
                public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                    int orient = v.getResources().getConfiguration().orientation;
                    if (orient != lastOrient) {
                        lastOrient = orient;
                        if (subtitleHudView != null && subtitleHudView.getParent() == container) {
                            applySubtitleHudLayoutParams(subtitleHudView, container, orient == Configuration.ORIENTATION_PORTRAIT, density);
                        }
                    }
                }
            });
        } else {
            applySubtitleHudLayoutParams(subtitleHudView, container, isPortrait, density);
        }

        subtitleHudView.bringToFront();
        animateHudIn(subtitleHudView);
    }

    private static View createSubtitleQuickButton(Context ctx, float density, String text, View.OnClickListener listener) {
        TextView btn = new TextView(ctx);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        int padH = (int) (4 * density);
        int padV = (int) (8 * density);
        btn.setPadding(padH, padV, padH, padV);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(8 * density);
        bg.setColor(Color.parseColor("#33FFFFFF"));
        btn.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        lp.leftMargin = (int) (3 * density);
        lp.rightMargin = (int) (3 * density);
        btn.setLayoutParams(lp);

        btn.setOnClickListener(listener);
        return btn;
    }

    private static void updateSubtitleHud(Context ctx, float transY, float scale) {
        if (subHudDetails == null || ctx == null) return;
        float density = ctx.getResources().getDisplayMetrics().density;
        int offsetDp = (int) (transY / density);
        int scalePercent = (int) (scale * 100);
        subHudDetails.setText("Offset: " + offsetDp + "dp  •  Scale: " + scalePercent + "%");
    }

    private static void scheduleSubtitleHudHide(int delayMs) {
        if (subHudHideRunnable != null) {
            handler.removeCallbacks(subHudHideRunnable);
        }
        subHudHideRunnable = new Runnable() {
            @Override
            public void run() {
                animateHudOut(subtitleHudView);
            }
        };
        handler.postDelayed(subHudHideRunnable, delayMs);
    }

    // ==========================================
    // 16. Unified Touch Dispatch Handlers
    // ==========================================
    public static boolean handleTouchMove(ViewGroup gesturesLayout, MotionEvent event) {
        if (isScreenLocked) {
            View targetBtn = unlockButtonView != null ? unlockButtonView : unlockPillView;
            if (event != null && targetBtn != null && targetBtn.getVisibility() == View.VISIBLE) {
                int[] loc = new int[2];
                targetBtn.getLocationOnScreen(loc);
                float rx = event.getRawX();
                float ry = event.getRawY();
                boolean inside = (rx >= loc[0] && rx <= loc[0] + targetBtn.getWidth() &&
                                  ry >= loc[1] && ry <= loc[1] + targetBtn.getHeight());
                if (inside) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        targetBtn.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        unlockScreen(gesturesLayout);
                    }
                    return true;
                }
            }
            int act = event != null ? event.getAction() : -1;
            if (act == MotionEvent.ACTION_DOWN || act == MotionEvent.ACTION_UP) {
                showUnlockButton(gesturesLayout);
            }
            return true;
        }
        int act = event != null ? event.getAction() : -1;
        if (act != MotionEvent.ACTION_MOVE) {
            return false;
        }
        if (isSubtitleAdjustActive) {
            if (!LiquidGlassFeatures.isPlayerSubtitleDragResize()) return false;
            return updateSubtitleAdjustment(gesturesLayout, event);
        }
        if (isSpeedActive) {
            if (!LiquidGlassFeatures.isPlayerHoldSwipeSpeed()) return false;
            updateSpeedBoost(gesturesLayout, event);
            return true;
        }
        if (currentAspectMode == MODE_CROP || currentAspectMode == MODE_ORIGINAL) {
            if (handleCropGestureMove(gesturesLayout, event)) {
                return true;
            }
        }
        return false;
    }

    public static boolean handleTouchUp(ViewGroup gesturesLayout) {
        if (isScreenLocked) {
            return true;
        }
        if (isSubtitleAdjustActive) {
            return endSubtitleAdjustment(gesturesLayout);
        }
        if (isSpeedActive) {
            endSpeedBoost(gesturesLayout);
            return true;
        }
        if (isPinchZooming || isCropDragging) {
            isPinchZooming = false;
            isCropDragging = false;
            saveCropPreferences(gesturesLayout.getContext());
            return true;
        }
        return false;
    }

    // ==========================================
    // 17. Hold & Swipe Multi-Speed Playback
    // ==========================================
    public static boolean isSpeedActive() {
        return isSpeedActive;
    }

    public static void startSpeedBoost(final ViewGroup container, final MotionEvent event) {
        if (!LiquidGlassFeatures.isPlayerHoldSwipeSpeed()) return;
        if (container == null) return;
        handler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    isSpeedActive = true;
                    startTouchX = event != null ? event.getRawX() : 0f;
                    savedPreviousSpeed = getPlayerSpeed();
                    if (savedPreviousSpeed <= 0f) savedPreviousSpeed = 1.0f;

                    initialSpeedIndex = 6;
                    currentSpeedIndex = 6;

                    setPlayerSpeed(SPEEDS[currentSpeedIndex]);

                    container.performHapticFeedback(0);
                    showSpeedHUD(container, currentSpeedIndex);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void updateSpeedBoost(final ViewGroup container, final MotionEvent event) {
        if (!isSpeedActive || container == null || event == null) return;
        try {
            float deltaX = event.getRawX() - startTouchX;
            float density = container.getContext().getResources().getDisplayMetrics().density;
            float stepThreshold = 18.0f * density;

            int stepOffset = (int) (deltaX / stepThreshold);
            int newIndex = initialSpeedIndex + stepOffset;
            if (newIndex < 0) newIndex = 0;
            if (newIndex >= SPEEDS.length) newIndex = SPEEDS.length - 1;

            if (newIndex != currentSpeedIndex) {
                currentSpeedIndex = newIndex;
                setPlayerSpeed(SPEEDS[currentSpeedIndex]);
                container.performHapticFeedback(0);

                if (speedHudView != null && speedText != null) {
                    speedText.setText(SPEED_LABELS[currentSpeedIndex]);

                    speedText.animate().cancel();
                    speedText.setScaleX(1.12f);
                    speedText.setScaleY(1.12f);
                    speedText.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(90)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void endSpeedBoost(final ViewGroup container) {
        if (!isSpeedActive) return;
        isSpeedActive = false;
        setPlayerSpeed(savedPreviousSpeed > 0f ? savedPreviousSpeed : 1.0f);
        handler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (container != null) {
                        container.performHapticFeedback(0);
                    }
                    if (speedHudView != null) {
                        speedHudView.animate()
                            .alpha(0.0f)
                            .scaleX(0.85f)
                            .scaleY(0.85f)
                            .setDuration(160)
                            .withEndAction(new Runnable() {
                                @Override
                                public void run() {
                                    if (speedHudView != null) {
                                        speedHudView.setVisibility(View.GONE);
                                    }
                                }
                            })
                            .start();
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static String buildDotsString(int activeIndex) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SPEEDS.length; i++) {
            if (i == activeIndex) {
                sb.append("●");
            } else {
                sb.append("○");
            }
            if (i < SPEEDS.length - 1) {
                sb.append(" ");
            }
        }
        return sb.toString();
    }

    private static void showSpeedHUD(ViewGroup container, int speedIdx) {
        if (speedHudView == null || speedHudView.getParent() != container) {
            if (speedHudView != null && speedHudView.getParent() instanceof ViewGroup) {
                ((ViewGroup) speedHudView.getParent()).removeView(speedHudView);
            }
            Context ctx = container.getContext();
            float density = ctx.getResources().getDisplayMetrics().density;

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.HORIZONTAL);
            root.setGravity(Gravity.CENTER_VERTICAL);
            int padH = (int) (16 * density);
            int padV = (int) (8 * density);
            root.setPadding(padH, padV, padH, padV);

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(22 * density);
            bg.setColor(Color.parseColor("#80121318")); // 50% transparent obsidian glass
            bg.setStroke((int) (1.0f * density), Color.parseColor("#2EFFFFFF"));
            root.setBackground(bg);

            TextView tv = new TextView(ctx);
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            tv.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            tv.setGravity(Gravity.CENTER);
            root.addView(tv);

            TextView badge = new TextView(ctx);
            badge.setText("▶▶");
            badge.setTextColor(Color.parseColor("#F47521")); // subtle Crunchyroll orange accent
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            badge.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            badge.setGravity(Gravity.CENTER);
            badge.setPadding((int) (6 * density), 0, 0, 0);
            root.addView(badge);

            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            flp.gravity = Gravity.CENTER_HORIZONTAL | Gravity.TOP;
            flp.topMargin = (int) (56 * density);
            root.setLayoutParams(flp);

            speedHudView = root;
            speedText = tv;
            speedDots = badge;

            container.addView(speedHudView);
        }

        speedText.setText(SPEED_LABELS[speedIdx]);

        speedHudView.setVisibility(View.VISIBLE);
        speedHudView.animate().cancel();
        speedHudView.setScaleX(0.90f);
        speedHudView.setScaleY(0.90f);
        speedHudView.setAlpha(0.0f);
        speedHudView.animate()
            .scaleX(1.0f)
            .scaleY(1.0f)
            .alpha(1.0f)
            .setDuration(130)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }

    // ==========================================
    // 18. Volume & Brightness Animated HUD
    // ==========================================
    public static void showGestureHUD(ViewGroup parent, boolean isBrightness, int percent) {
        if (!LiquidGlassFeatures.isPlayerBrightnessVolumeHud()) return;
        if (parent == null) return;
        Context ctx = parent.getContext();
        float density = ctx.getResources().getDisplayMetrics().density;
        if (percent < 0) percent = 0;
        if (percent > 100) percent = 100;

        if (isBrightness) {
            showBrightnessHud(parent, ctx, density, percent);
        } else {
            showVolumeHud(parent, ctx, density, percent);
        }
    }

    private static void showVolumeHud(ViewGroup parent, Context ctx, float density, int percent) {
        if (volumeHudView == null || volumeHudView.getParent() != parent) {
            if (volumeHudView != null && volumeHudView.getParent() instanceof ViewGroup) {
                ((ViewGroup) volumeHudView.getParent()).removeView(volumeHudView);
            }
            volumeHudView = createLiquidGlassPill(ctx, density, false);
            volumeHudText = (TextView) volumeHudView.findViewWithTag("text");
            volumeHudBar = (ProgressBar) volumeHudView.findViewWithTag("bar");

            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                (int) (165 * density),
                (int) (44 * density)
            );
            flp.gravity = Gravity.CENTER_HORIZONTAL | Gravity.TOP;
            flp.topMargin = (int) (64 * density);
            volumeHudView.setLayoutParams(flp);

            parent.addView(volumeHudView);
        }

        if (volumeHudText != null) {
            volumeHudText.setText("VOL  " + percent + "%");
        }
        if (volumeHudBar != null) {
            volumeHudBar.setProgress(percent);
        }

        animateHudIn(volumeHudView);

        if (volumeHideRunnable != null) {
            handler.removeCallbacks(volumeHideRunnable);
        }
        volumeHideRunnable = new Runnable() {
            @Override
            public void run() {
                animateHudOut(volumeHudView);
            }
        };
        handler.postDelayed(volumeHideRunnable, 1400);
    }

    private static void showBrightnessHud(ViewGroup parent, Context ctx, float density, int percent) {
        if (brightnessHudView == null || brightnessHudView.getParent() != parent) {
            if (brightnessHudView != null && brightnessHudView.getParent() instanceof ViewGroup) {
                ((ViewGroup) brightnessHudView.getParent()).removeView(brightnessHudView);
            }
            brightnessHudView = createLiquidGlassPill(ctx, density, true);
            brightnessHudText = (TextView) brightnessHudView.findViewWithTag("text");
            brightnessHudBar = (ProgressBar) brightnessHudView.findViewWithTag("bar");

            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                (int) (165 * density),
                (int) (44 * density)
            );
            flp.gravity = Gravity.CENTER_HORIZONTAL | Gravity.TOP;
            flp.topMargin = (int) (64 * density);
            brightnessHudView.setLayoutParams(flp);

            parent.addView(brightnessHudView);
        }

        if (brightnessHudText != null) {
            brightnessHudText.setText("BRT  " + percent + "%");
        }
        if (brightnessHudBar != null) {
            brightnessHudBar.setProgress(percent);
        }

        animateHudIn(brightnessHudView);

        if (brightnessHideRunnable != null) {
            handler.removeCallbacks(brightnessHideRunnable);
        }
        brightnessHideRunnable = new Runnable() {
            @Override
            public void run() {
                animateHudOut(brightnessHudView);
            }
        };
        handler.postDelayed(brightnessHideRunnable, 1400);
    }

    private static View createLiquidGlassPill(Context ctx, float density, boolean isBrightness) {
        LinearLayout pill = new LinearLayout(ctx);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding((int) (14 * density), 0, (int) (14 * density), 0);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(22 * density);
        bg.setColor(Color.parseColor("#80121318")); // 50% transparent obsidian glass
        bg.setStroke((int) (1.0f * density), Color.parseColor("#2EFFFFFF"));
        pill.setBackground(bg);

        TextView tv = new TextView(ctx);
        tv.setTag("text");
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        tv.setMinWidth((int) (62 * density));
        pill.addView(tv);

        ProgressBar pb = new ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal);
        pb.setTag("bar");
        pb.setMax(100);

        LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(
            0,
            (int) (4 * density),
            1.0f
        );
        pblp.leftMargin = (int) (8 * density);
        pb.setLayoutParams(pblp);

        GradientDrawable progressBg = new GradientDrawable();
        progressBg.setCornerRadius(2 * density);
        progressBg.setColor(Color.parseColor("#44FFFFFF"));

        GradientDrawable progressFill = new GradientDrawable();
        progressFill.setCornerRadius(2 * density);
        progressFill.setColor(isBrightness ? Color.parseColor("#F47521") : Color.WHITE);

        ClipDrawable clip = new ClipDrawable(progressFill, Gravity.START, ClipDrawable.HORIZONTAL);
        LayerDrawable layer = new LayerDrawable(new Drawable[]{ progressBg, clip });
        layer.setId(0, android.R.id.background);
        layer.setId(1, android.R.id.progress);
        pb.setProgressDrawable(layer);

        pill.addView(pb);
        return pill;
    }

    private static void animateHudIn(View v) {
        if (v == null) return;
        v.setVisibility(View.VISIBLE);
        v.animate().cancel();
        v.setAlpha(1.0f);
        v.setScaleX(1.0f);
        v.setScaleY(1.0f);
    }

    private static void animateHudOut(final View v) {
        if (v == null) return;
        v.animate().cancel();
        v.animate()
            .alpha(0.0f)
            .scaleX(0.92f)
            .scaleY(0.92f)
            .setDuration(220)
            .setInterpolator(new DecelerateInterpolator())
            .withEndAction(new Runnable() {
                @Override
                public void run() {
                    v.setVisibility(View.GONE);
                }
            })
            .start();
    }

    // ==========================================
    // 19. Unified Controls Lifecycle & Dynamic Subtitle Positioning
    // ==========================================
    private static void styleSkipButtons(final View anchor) {
        if (anchor == null) return;
        try {
            final View root = (anchor.getRootView() != null) ? anchor.getRootView() : anchor;
            if (!"lg_skip_obs".equals(root.getTag(0x7f0b0aa8))) {
                root.setTag(0x7f0b0aa8, "lg_skip_obs");
                root.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        try {
                            styleSkipButtonsRecursive(root, root.getResources().getDisplayMetrics().density);
                        } catch (Throwable ignored) {}
                    }
                });
            }
            final float density = anchor.getResources().getDisplayMetrics().density;
            View markers = root.findViewById(0x7f0b070f);
            if (markers == null) markers = root.findViewById(0x7f0b071b);
            if (markers == null) markers = root.findViewById(0x7f0b0544);
            if (markers != null && !"lg_skip_styled".equals(markers.getTag())) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    markers.setClipToOutline(true);
                    markers.setOutlineProvider(new android.view.ViewOutlineProvider() {
                        @Override
                        public void getOutline(View view, android.graphics.Outline outline) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 22f * density);
                        }
                    });
                    markers.setElevation(0f);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    GradientDrawable border = new GradientDrawable();
                    border.setShape(GradientDrawable.RECTANGLE);
                    border.setColor(Color.TRANSPARENT);
                    border.setCornerRadius(22f * density);
                    border.setStroke(Math.max(1, Math.round(1.0f * density)), Color.argb(110, 255, 255, 255));
                    markers.setForeground(border);
                }
                markers.setTag("lg_skip_styled");
            }
            styleSkipButtonsRecursive(root, density);
        } catch (Throwable ignored) {}
    }

    private static void styleSkipButtonsRecursive(View v, float density) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) {
                String txt = cs.toString().trim().toUpperCase(java.util.Locale.US);
                if (txt.equals("SKIP INTRO") || txt.equals("SKIP CREDITS")
                        || txt.equals("SKIP RECAP") || txt.equals("SKIP PREVIEW")
                        || txt.startsWith("SKIP ")) {
                    View target = v;
                    if (v.getParent() instanceof ViewGroup) {
                        ViewGroup parent = (ViewGroup) v.getParent();
                        if (parent.getChildCount() <= 4 && (parent.getBackground() != null || parent.isClickable())) {
                            target = parent;
                        }
                    }
                    if (!"lg_skip_styled".equals(target.getTag())) {
                        GradientDrawable gd = new GradientDrawable();
                        gd.setShape(GradientDrawable.RECTANGLE);
                        gd.setColor(Color.argb(128, 18, 22, 32)); // 50% transparency
                        gd.setCornerRadius(22f * density);
                        gd.setStroke(Math.max(1, Math.round(1.0f * density)), Color.argb(90, 255, 255, 255));
                        target.setBackground(gd);
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            target.setElevation(0f);
                            target.setClipToOutline(true);
                        }
                        target.setTag("lg_skip_styled");
                    }
                }
            }
        }
        if (v.getClass().getName().equals("androidx.compose.ui.platform.ComposeView")) {
            int w = v.getWidth();
            int h = v.getHeight();
            View root = v.getRootView();
            int rw = (root != null) ? root.getWidth() : 0;
            if (w > Math.round(60f * density) && w <= Math.round(240f * density)
                    && h > 0 && h <= Math.round(68f * density)
                    && rw > 0 && v.getLeft() > rw / 2) {
                if (!"lg_skip_styled".equals(v.getTag())) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        v.setClipToOutline(true);
                        final float r = 22f * density;
                        v.setOutlineProvider(new android.view.ViewOutlineProvider() {
                            @Override
                            public void getOutline(View view, android.graphics.Outline outline) {
                                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), r);
                            }
                        });
                        v.setElevation(0f);
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        GradientDrawable border = new GradientDrawable();
                        border.setShape(GradientDrawable.RECTANGLE);
                        border.setColor(Color.TRANSPARENT);
                        border.setCornerRadius(22f * density);
                        border.setStroke(Math.max(1, Math.round(1.0f * density)), Color.argb(110, 255, 255, 255));
                        v.setForeground(border);
                    }
                    if (v.getRight() > rw - Math.round(12f * density)) {
                        v.setTranslationX(-(v.getRight() - (rw - Math.round(12f * density))));
                    }
                    v.setTag("lg_skip_styled");
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                styleSkipButtonsRecursive(vg.getChildAt(i), density);
            }
        }
    }

    public static void onPlayerControlsShown(final View playerView) {
        if (playerView != null) {
            playerViewRef = new WeakReference<View>(playerView);
        }
        handler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (isScreenLocked) {
                        controlsVisibleState = false;
                        if (bottomToolbarRef != null && bottomToolbarRef.get() != null) {
                            View bBar = bottomToolbarRef.get();
                            bBar.animate().cancel();
                            bBar.setVisibility(View.GONE);
                            setViewGroupChildrenClickable(bBar, false);
                        }
                        Object vm = (controlsVisibilityVmRef != null) ? controlsVisibilityVmRef.get() : null;
                        if (vm != null) {
                            try { vm.getClass().getMethod("X3").invoke(vm); } catch (Throwable ignored) {
                                try { vm.getClass().getMethod("V3").invoke(vm); } catch (Throwable ignored2) {}
                            }
                        }
                        if (playerView != null) showUnlockButton(playerView);
                        return;
                    }

                    controlsVisibleState = true;
                    isBottomAnimatingOut = false;

                    // Prevent HUD/overlay collision when user toggles controls on,
                    // without killing an active rapid double-tap skip streak mid-gesture.
                    if (!skipActive || (SystemClock.uptimeMillis() - lastSkipTapUptimeMs >= 350L)) {
                        dismissSkipOverlayImmediately(true);
                    }

                    View bBar = (bottomToolbarRef != null) ? bottomToolbarRef.get() : null;
                    if (bBar != null) {
                        bBar.animate().cancel();
                        bBar.setVisibility(View.VISIBLE);
                        bBar.setAlpha(1.0f);
                        bBar.setEnabled(true);
                        setViewGroupChildrenClickable(bBar, true);
                        bBar.bringToFront();

                        View pb = bBar.findViewById(ID_BOTTOM_PLAY_BTN);
                        if (pb instanceof ImageView) {
                            Context ctx = bBar.getContext();
                            float d = ctx.getResources().getDisplayMetrics().density;
                            boolean playing = isCurrentlyPlaying();
                            lastSyncPlaying = playing;
                            ((ImageView) pb).setImageDrawable(createBottomPlayIconDrawable(ctx, (int) (44 * d), d, playing));
                        }
                    }

                    View tb = (toolbarRef != null) ? toolbarRef.get() : null;
                    if (tb instanceof ViewGroup) {
                        adjustToolbarLayout((ViewGroup) tb);
                    }

                    final View anchor = (playerView != null) ? playerView
                            : ((controlsLayoutRef != null) ? controlsLayoutRef.get() : bBar);
                    if (anchor != null) {
                        styleSkipButtons(anchor);
                        updateDynamicSubtitlePosition(anchor, true, true);
                        anchor.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (controlsVisibleState && !isScreenLocked) {
                                    styleSkipButtons(anchor);
                                    updateDynamicSubtitlePosition(anchor, true, true);
                                }
                            }
                        }, 80);
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void onPlayerControlsHidden(final View playerView) {
        if (playerView != null) {
            playerViewRef = new WeakReference<View>(playerView);
        }
        handler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    controlsVisibleState = false;
                    isBottomAnimatingOut = false;

                    if (moreOptionsMenuCard != null) {
                        moreOptionsMenuCard.setVisibility(View.GONE);
                    }

                    View bBar = (bottomToolbarRef != null) ? bottomToolbarRef.get() : null;
                    if (bBar != null) {
                        bBar.animate().cancel();
                        bBar.setVisibility(View.GONE);
                    }

                    View anchor = (playerView != null) ? playerView
                            : ((controlsLayoutRef != null) ? controlsLayoutRef.get() : bBar);
                    if (anchor != null) {
                        updateDynamicSubtitlePosition(anchor, false, true);
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void toggleRotateScreenPortraitFullscreen(final Activity act, final View anchor) {
        if (act == null) return;
        try {
            int o = act.getResources().getConfiguration().orientation;
            Object z0 = null;
            Object currentState = null;
            View pv = (playerViewRef != null) ? playerViewRef.get() : null;
            if (pv == null) {
                View curr = anchor;
                while (curr != null) {
                    if (curr.getClass().getName().contains("InternalPlayerViewLayout")) {
                        pv = curr;
                        playerViewRef = new WeakReference<View>(pv);
                        break;
                    }
                    if (curr.getParent() instanceof View) curr = (View) curr.getParent();
                    else break;
                }
            }
            if (pv != null) {
                try {
                    Field g0Field = pv.getClass().getField("g0");
                    Object n0 = g0Field.get(pv);
                    if (n0 != null) {
                        Field aField = n0.getClass().getField("a");
                        z0 = aField.get(n0);
                        if (z0 != null) {
                            Field cField = z0.getClass().getField("c");
                            Object liveData = cField.get(z0);
                            if (liveData != null) {
                                currentState = liveData.getClass().getMethod("d").invoke(liveData);
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }

            if (o != Configuration.ORIENTATION_PORTRAIT) {
                // Landscape -> Portrait Fullscreen (centered video, no WatchScreen details below)
                isPortraitFullscreenMode = true;
                boolean needFullToggled = true;
                if (currentState != null && currentState.toString().equals("FULL_SCREEN_TOGGLED")) {
                    needFullToggled = false;
                }
                if (z0 != null && needFullToggled) {
                    try {
                        Class<?> p0Cls = Class.forName("m20.p0");
                        Object fullToggled = p0Cls.getField("FULL_SCREEN_TOGGLED").get(null);
                        z0.getClass().getMethod("S3", p0Cls).invoke(z0, fullToggled);
                    } catch (Throwable ignored0) {
                        try {
                            Class<?> p0Cls = Class.forName("l20.p0");
                            Object fullToggled = p0Cls.getField("FULL_SCREEN_TOGGLED").get(null);
                            z0.getClass().getMethod("W3", p0Cls).invoke(z0, fullToggled);
                        } catch (Throwable ignored) {
                            try {
                                Class<?> l0Cls = Class.forName("v10.l0");
                                Object fullToggled = l0Cls.getField("FULL_SCREEN_TOGGLED").get(null);
                                z0.getClass().getMethod("T3", l0Cls).invoke(z0, fullToggled);
                            } catch (Throwable ignored2) {}
                        }
                    }
                }
                act.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (isPortraitFullscreenMode && act.getResources().getConfiguration().orientation != Configuration.ORIENTATION_PORTRAIT) {
                                act.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                            }
                        } catch (Throwable ignored) {}
                    }
                }, 120);
            } else if (isPortraitFullscreenMode) {
                // Portrait Fullscreen -> Landscape Fullscreen
                isPortraitFullscreenMode = false;
                act.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            } else {
                // Normal Portrait WatchScreen -> Landscape Fullscreen
                isPortraitFullscreenMode = false;
                if (z0 != null) {
                    try {
                        Class<?> p0Cls = Class.forName("m20.p0");
                        Object fullToggled = p0Cls.getField("FULL_SCREEN_TOGGLED").get(null);
                        z0.getClass().getMethod("S3", p0Cls).invoke(z0, fullToggled);
                    } catch (Throwable ignored0) {
                        try {
                            Class<?> p0Cls = Class.forName("l20.p0");
                            Object fullToggled = p0Cls.getField("FULL_SCREEN_TOGGLED").get(null);
                            z0.getClass().getMethod("W3", p0Cls).invoke(z0, fullToggled);
                        } catch (Throwable ignored) {
                            try {
                                Class<?> l0Cls = Class.forName("v10.l0");
                                Object fullToggled = l0Cls.getField("FULL_SCREEN_TOGGLED").get(null);
                                z0.getClass().getMethod("T3", l0Cls).invoke(z0, fullToggled);
                            } catch (Throwable ignored2) {}
                        }
                    }
                }
                act.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onPlayerLayoutOrConfigChanged(final View playerView) {
        if (playerView == null) return;
        playerViewRef = new WeakReference<View>(playerView);
        playerView.post(new Runnable() {
            @Override
            public void run() {
                try {
                    View tb = (toolbarRef != null) ? toolbarRef.get() : null;
                    if (tb instanceof ViewGroup) {
                        adjustToolbarLayout((ViewGroup) tb);
                    }
                    loadSubtitlePreferencesSync(playerView.getContext());
                    lastAppliedSubTransY = Float.NaN;
                    updateDynamicSubtitlePosition(playerView, controlsVisibleState, false);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void showControlsAndRestartTimer(final View anchor) {
        try {
            controlsVisibleState = true;
            Object vm = (controlsVisibilityVmRef != null) ? controlsVisibilityVmRef.get() : null;
            if (vm != null) {
                for (String mName : new String[] { "W3", "T3" }) {
                    try {
                        vm.getClass().getMethod(mName).invoke(vm);
                        return;
                    } catch (Throwable ignored) {}
                }
            }
            // Fallback: reveal via InternalPlayerViewLayout.showControls()
            View pv = (playerViewRef != null) ? playerViewRef.get() : null;
            if (pv != null) {
                try {
                    pv.getClass().getMethod("showControls").invoke(pv);
                } catch (Throwable ignored) {}
            }
            onPlayerControlsShown(anchor != null ? anchor : pv);
        } catch (Throwable ignored) {
        }
    }

    private static void resetControlsAutoHideTimer(final View anchor) {
        try {
            Object vm = (controlsVisibilityVmRef != null) ? controlsVisibilityVmRef.get() : null;
            if (vm != null && controlsVisibleState && !isScreenLocked) {
                for (String mName : new String[] { "b4", "W3", "T3" }) {
                    try {
                        vm.getClass().getMethod(mName).invoke(vm);
                        return;
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void updateDynamicSubtitlePosition(final View anchor, final boolean controlsVisible, final boolean animate) {
        if (!LiquidGlassFeatures.isPlayerSubtitleAutoLift()) return;
        if (isSubtitleAdjustActive) return;
        if (subtitleHudView != null && subtitleHudView.getVisibility() == View.VISIBLE) return;
        try {
            View effectiveAnchor = anchor;
            if (effectiveAnchor == null && playerViewRef != null) effectiveAnchor = playerViewRef.get();
            if (effectiveAnchor == null && controlsLayoutRef != null) effectiveAnchor = controlsLayoutRef.get();
            if (effectiveAnchor == null && toolbarRef != null) effectiveAnchor = toolbarRef.get();
            if (effectiveAnchor == null) return;

            Context ctx = effectiveAnchor.getContext();
            if (ctx == null) return;
            final float density = ctx.getResources().getDisplayMetrics().density;

            List<View> subViews = getAllSubtitleViews(effectiveAnchor);
            if (subViews.isEmpty() && playerViewRef != null && playerViewRef.get() != null) {
                int[] knownIds = { ID_EXO_SUBTITLES, ID_SUBTITLES_RENDERER };
                collectSubtitleViewsRecursive(playerViewRef.get(), subViews, knownIds);
            }
            if (subViews.isEmpty()) return;

            int controlsTopY = Integer.MAX_VALUE;
            boolean shouldOffsetForControls = controlsVisible && !isScreenLocked;

            if (shouldOffsetForControls) {
                int[] loc = new int[2];
                View tl = (timelineRef != null) ? timelineRef.get() : null;
                if (tl == null) {
                    ViewGroup cRoot = (controlsLayoutRef != null && controlsLayoutRef.get() instanceof ViewGroup)
                            ? (ViewGroup) controlsLayoutRef.get()
                            : findMainPlayerContainer(effectiveAnchor);
                    if (cRoot != null) tl = findTimelineView(cRoot);
                }
                if (tl != null && tl.getVisibility() == View.VISIBLE && tl.getHeight() > 0 && tl.isLaidOut()) {
                    tl.getLocationInWindow(loc);
                    if (loc[1] > 0) controlsTopY = Math.min(controlsTopY, loc[1]);
                }

                View bBar = (bottomToolbarRef != null) ? bottomToolbarRef.get() : null;
                if (bBar == null) {
                    ViewGroup cRoot = (controlsLayoutRef != null && controlsLayoutRef.get() instanceof ViewGroup)
                            ? (ViewGroup) controlsLayoutRef.get()
                            : findMainPlayerContainer(effectiveAnchor);
                    if (cRoot != null) bBar = cRoot.findViewById(ID_BOTTOM_TOOLBAR);
                }
                if (bBar != null && bBar.getVisibility() == View.VISIBLE && bBar.getHeight() > 0 && bBar.isLaidOut()) {
                    bBar.getLocationInWindow(loc);
                    if (loc[1] > 0) controlsTopY = Math.min(controlsTopY, loc[1]);
                }

                if (controlsTopY == Integer.MAX_VALUE) {
                    // Controls just became visible and have not completed layout yet; re-run right after layout pass
                    final View fAnchor = effectiveAnchor;
                    effectiveAnchor.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (controlsVisibleState && !isScreenLocked) {
                                updateDynamicSubtitlePosition(fAnchor, true, true);
                            }
                        }
                    }, 50);
                    return;
                }
            }

            for (View sv : subViews) {
                if (sv == null) continue;
                sv.setScaleX(subCurrentScale);
                sv.setScaleY(subCurrentScale);

                if (!sv.isLaidOut() || sv.getHeight() <= 0) {
                    continue;
                }

                float targetTransY = subBaseUserOffsetY;
                if (shouldOffsetForControls && controlsTopY < Integer.MAX_VALUE) {
                    int[] svLoc = new int[2];
                    sv.getLocationInWindow(svLoc);
                    float curTransY = sv.getTranslationY();
                    float unshiftedTop = svLoc[1] - curTransY;
                    float unshiftedBottom = unshiftedTop + (sv.getHeight() * sv.getScaleY());

                    // Account for internal bottom padding and cue clearance across aspect ratios and font scales
                    float internalBottomPad = Math.max(sv.getPaddingBottom(), sv.getHeight() * 0.025f);
                    float cueBottomBaseline = unshiftedBottom - internalBottomPad;
                    float minGap = 16.0f * density;
                    float maxAllowedTransY = (controlsTopY - minGap) - cueBottomBaseline;

                    targetTransY = Math.min(subBaseUserOffsetY, maxAllowedTransY);

                    float minClamp = -(sv.getHeight() * 0.55f);
                    if (targetTransY < minClamp) {
                        targetTransY = minClamp;
                    }
                }

                subCurrentTranslationY = targetTransY;
                if (Math.abs(sv.getTranslationY() - targetTransY) > 1.0f) {
                    sv.animate().cancel();
                    if (animate) {
                        sv.animate()
                                .translationY(targetTransY)
                                .setDuration(200)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    } else {
                        sv.setTranslationY(targetTransY);
                    }
                }
            }

            lastAppliedSubTransY = subCurrentTranslationY;
            lastAppliedControlsVis = shouldOffsetForControls;
        } catch (Throwable ignored) {
        }
    }

    private static void setViewGroupChildrenClickable(View view, boolean clickable) {
        if (view == null) return;
        view.setClickable(clickable);
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                setViewGroupChildrenClickable(vg.getChildAt(i), clickable);
            }
        }
    }

    private static void clearContinueWatchingDismissalForPlayback(Object controlsLayout) {
        try {
            Context ctx = null;
            View root = null;
            if (controlsLayout instanceof View) {
                root = (View) controlsLayout;
                ctx = root.getContext();
            } else {
                Activity act = (activeActivityRef != null) ? activeActivityRef.get() : null;
                if (act != null) {
                    ctx = act;
                    root = act.findViewById(ID_CONTROLS_ROOT);
                }
            }
            if (ctx == null) return;

            String title = null;
            View tb = (toolbarRef != null) ? toolbarRef.get() : root;
            if (tb != null) {
                View tv = tb.findViewById(ID_TOOLBAR_TITLE);
                if (tv instanceof TextView) {
                    CharSequence cs = ((TextView) tv).getText();
                    if (cs != null) title = cs.toString();
                }
            }
            LiquidGlassContinueWatchingMenuHelper.clearDismissedForPlayback(ctx, null, title);
        } catch (Throwable ignored) {
        }
    }

    public static ViewGroup findMainPlayerContainer(View anchor) {
        if (anchor == null) return null;
        Activity act = findActivity(anchor.getContext());
        if (act != null) {
            View root = act.findViewById(ID_CONTROLS_ROOT);
            if (root instanceof ViewGroup) return (ViewGroup) root;

            View pvl = act.findViewById(0x7f0b02af); // id/player_view
            if (pvl == null) pvl = act.findViewById(0x7f0b0704);
            if (pvl instanceof ViewGroup) return (ViewGroup) pvl;

            View content = act.findViewById(android.R.id.content);
            if (content instanceof ViewGroup) return (ViewGroup) content;
        }

        View curr = anchor;
        ViewGroup lastVg = null;
        while (curr != null) {
            if (curr instanceof ViewGroup) {
                lastVg = (ViewGroup) curr;
                if (curr.getId() == ID_CONTROLS_ROOT || curr.getId() == 0x7f0b02af || curr.getId() == 0x7f0b0704) {
                    return (ViewGroup) curr;
                }
            }
            if (curr.getParent() instanceof View) {
                curr = (View) curr.getParent();
            } else {
                break;
            }
        }
        return lastVg;
    }

    public static Activity findActivity(Context ctx) {
        while (ctx instanceof ContextWrapper) {
            if (ctx instanceof Activity) {
                return (Activity) ctx;
            }
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }

    // =========================================================================
    // Floating Glowing Double-Tap Skip Overlay (Unlimited Multi-Tap + Bug Fixes)
    // =========================================================================

    private static final long SKIP_STEP_MS = 10000L;
    private static final long SKIP_DEBOUNCE_MS = 600L;
    private static final long SKIP_EXIT_MS = 200L;
    private static final long BUFFERING_SUPPRESS_AFTER_COMMIT_MS = 450L;
    private static final boolean ENABLE_SKIP_PARTICLES = true;
    private static final int MAX_RIPPLE_RINGS = 5;
    private static final int PARTICLE_COUNT = 10;

    private static WeakReference<FloatingSkipOverlayView> skipOverlayRef = null;
    private static WeakReference<View> bufferingSpinnerRef = null;
    private static boolean skipActive = false;
    private static boolean skipForward = true;
    private static boolean skipSeekUncommitted = false;
    private static long skipOriginMs = 0L;
    private static long skipPendingMs = 0L;
    private static long skipDurationMs = 0L;
    private static int skipTapCount = 0;
    private static long lastSkipTapUptimeMs = 0L;
    private static Runnable skipCommitRunnable = null;
    private static Runnable bufferingRestoreRunnable = null;

    private static long getExoPlayerDurationMs(Object player) {
        long playerDur = 0L;
        if (player != null) {
            // ONLY use exact un-obfuscated Media3 Player method names
            String[] durMethods = new String[] { "getDuration", "getContentDuration" };
            for (String name : durMethods) {
                try {
                    Method m = player.getClass().getMethod(name);
                    if (m.getReturnType() == long.class || m.getReturnType() == Long.class) {
                        Object res = m.invoke(player);
                        if (res instanceof Long) {
                            long val = (Long) res;
                            if (val > 0L && val < 86400000L * 4L) {
                                playerDur = val;
                                break;
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }
        }
        long tvDur = 0L;
        // Raw total duration captured on timeline TextView (ground truth even in remaining-time mode)
        View tl = (timelineRef != null) ? timelineRef.get() : null;
        if (tl != null) {
            View durView = findDurationTextView(tl);
            if (durView instanceof TextView) {
                Object saved = durView.getTag(TAG_TOTAL_DURATION_STR);
                String totalStr = (saved instanceof String) ? (String) saved : null;
                if (totalStr == null || totalStr.isEmpty()) {
                    CharSequence cs = ((TextView) durView).getText();
                    if (cs != null && !cs.toString().trim().startsWith("-")) {
                        totalStr = cs.toString().trim();
                    }
                }
                long sec = parseTimeToSeconds(totalStr);
                if (sec > 0L) {
                    tvDur = sec * 1000L;
                }
            }
        }
        if (playerDur > 0L && (tvDur <= 0L || Math.abs(playerDur - tvDur) <= 5000L)) {
            return playerDur;
        }
        if (tvDur > 0L) return tvDur;
        return playerDur;
    }

    private static View findElapsedTextView(View timeline) {
        if (timeline == null) return null;
        View v = timeline.findViewById(0x7f0b02f8);
        if (v == null) v = timeline.findViewById(0x7f0b02fd);
        if (v == null) v = timeline.findViewById(0x7f0b0314);
        return v;
    }

    private static View findDurationTextView(View timeline) {
        if (timeline == null) return null;
        View v = timeline.findViewById(0x7f0b0b76);
        if (v == null) v = timeline.findViewById(0x7f0b0b8a);
        if (v == null) v = timeline.findViewById(0x7f0b0997);
        return v;
    }

    private static View findSeekBarView(View timeline) {
        if (timeline == null) return null;
        View v = timeline.findViewById(0x7f0b0986);
        if (v == null) v = timeline.findViewById(0x7f0b0996);
        if (v == null) v = timeline.findViewById(0x7f0b07a6);
        return v;
    }

    private static void syncTimelineScrubberAndTime(long targetMs, long durationMs) {
        View tl = (timelineRef != null) ? timelineRef.get() : null;
        if (tl == null) return;
        try {
            long targetSec = Math.max(0L, Math.round(targetMs / 1000.0));
            View elapsedView = findElapsedTextView(tl);
            View durView = findDurationTextView(tl);
            if (elapsedView instanceof TextView) {
                TextView etv = (TextView) elapsedView;
                etv.setText(formatSecondsDisplay(targetSec));
                if (durView instanceof TextView) {
                    syncDurationDisplay(tl.getContext(), etv, (TextView) durView);
                }
            }
            View sbView = findSeekBarView(tl);
            if (sbView instanceof ProgressBar && durationMs > 0L) {
                ProgressBar pb = (ProgressBar) sbView;
                int max = pb.getMax();
                if (max > 0) {
                    long clamped = Math.max(0L, Math.min(durationMs, targetMs));
                    int prog = (int) Math.round((clamped / (double) durationMs) * max);
                    pb.setProgress(Math.max(0, Math.min(max, prog)));
                }
            }
        } catch (Throwable ignored) {}
    }

    private static View findViewByClassNameContains(View root, String token) {
        if (root == null) return null;
        if (root.getClass().getName().contains(token)) return root;
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findViewByClassNameContains(vg.getChildAt(i), token);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void setBufferingSpinnerSuppressed(View anchor, boolean suppressed) {
        View buf = (bufferingSpinnerRef != null) ? bufferingSpinnerRef.get() : null;
        if (buf == null && anchor != null) {
            ViewGroup root = findMainPlayerContainer(anchor);
            if (root != null) {
                buf = findViewByClassNameContains(root, "PlayerBufferingLayout");
                if (buf == null) {
                    buf = findViewByClassNameContains(root, "Buffering");
                }
                if (buf != null) {
                    bufferingSpinnerRef = new WeakReference<View>(buf);
                }
            }
        }
        if (buf != null) {
            buf.setAlpha(suppressed ? 0f : 1f);
        }
    }

    private static FloatingSkipOverlayView ensureSkipOverlay(ViewGroup container) {
        ViewGroup host = findMainPlayerContainer(container);
        if (host == null) host = container;
        if (host == null) return null;

        FloatingSkipOverlayView overlay = (skipOverlayRef != null) ? skipOverlayRef.get() : null;
        if (overlay == null || overlay.getParent() != host) {
            if (overlay != null && overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
            overlay = new FloatingSkipOverlayView(host.getContext());
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            if (host instanceof RelativeLayout) {
                RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );
                host.addView(overlay, rlp);
            } else {
                host.addView(overlay, lp);
            }
            skipOverlayRef = new WeakReference<FloatingSkipOverlayView>(overlay);
        }
        overlay.bringToFront();
        return overlay;
    }

    private static void handleSkipDoubleTap(final ViewGroup container, final boolean isForward) {
        if (container == null) return;
        final long tapStepMs = SKIP_STEP_MS;
        final boolean switchingDirection = skipActive && (skipForward != isForward);

        if (switchingDirection) {
            // Immediately commit pending seek on old side, hide old side instantly, start fresh on opposite side
            if (skipCommitRunnable != null) {
                handler.removeCallbacks(skipCommitRunnable);
                skipCommitRunnable = null;
            }
            long committedMs = skipPendingMs;
            seekToPositionMs(committedMs);
            skipSeekUncommitted = false;

            skipOriginMs = committedMs;
            skipPendingMs = committedMs;
            skipForward = isForward;
            skipTapCount = 0;

            FloatingSkipOverlayView oldOverlay = (skipOverlayRef != null) ? skipOverlayRef.get() : null;
            if (oldOverlay != null) {
                oldOverlay.resetForDirectionSwitch();
            }
        } else if (!skipActive) {
            Object player = getExoPlayer();
            long dur = getExoPlayerDurationMs(player);
            long curPos = resolveCurrentPositionMs(player, dur);
            if (dur > 0L && curPos > dur) curPos = dur;

            skipOriginMs = curPos;
            skipPendingMs = curPos;
            skipDurationMs = dur;
            skipForward = isForward;
            skipTapCount = 0;
            skipActive = true;
            skipSeekUncommitted = false;
        } else {
            // Refresh duration in case player finished loading metadata mid-streak
            if (skipDurationMs <= 0L) {
                skipDurationMs = getExoPlayerDurationMs(getExoPlayer());
            }
        }

        lastSkipTapUptimeMs = SystemClock.uptimeMillis();

        long signedStep = isForward ? tapStepMs : -tapStepMs;
        long rawTarget = skipPendingMs + signedStep;
        long newTarget = (skipDurationMs > 0L)
                ? Math.max(0L, Math.min(skipDurationMs, rawTarget))
                : Math.max(0L, rawTarget);
        boolean clampedAtBoundary = (newTarget == skipPendingMs);
        skipPendingMs = newTarget;
        skipTapCount++;
        skipSeekUncommitted = (skipPendingMs != skipOriginMs);

        // Compute displayed label from actual clamped delta without off-by-one flicker
        long deltaMs = skipPendingMs - skipOriginMs;
        long deltaSec = Math.round(deltaMs / 1000.0);
        String labelText;
        if (deltaSec > 0L) {
            labelText = "+" + deltaSec + "s";
        } else if (deltaSec < 0L) {
            labelText = deltaSec + "s";
        } else {
            labelText = isForward ? "+0s" : "-0s";
        }

        // Instant same-frame sync of timestamp label + seekbar thumb
        syncTimelineScrubberAndTime(skipPendingMs, skipDurationMs);

        // Suppress center orange buffering spinner while skip overlay is active
        if (bufferingRestoreRunnable != null) {
            handler.removeCallbacks(bufferingRestoreRunnable);
            bufferingRestoreRunnable = null;
        }
        setBufferingSpinnerSuppressed(container, true);

        // Haptic tap + trigger smooth 60fps glowing floating overlay
        container.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        FloatingSkipOverlayView overlay = ensureSkipOverlay(container);
        if (overlay != null) {
            overlay.triggerTap(isForward, labelText, skipTapCount, clampedAtBoundary);
        }

        // Reset 600ms debounce timer on every new tap
        if (skipCommitRunnable != null) {
            handler.removeCallbacks(skipCommitRunnable);
        }
        final View anchorForRestore = container;
        skipCommitRunnable = new Runnable() {
            @Override
            public void run() {
                skipCommitRunnable = null;
                final long targetToSeek = skipPendingMs;
                final boolean hadUncommitted = skipSeekUncommitted;
                skipActive = false;
                skipSeekUncommitted = false;

                if (hadUncommitted) {
                    seekToPositionMs(targetToSeek);
                }

                FloatingSkipOverlayView ov = (skipOverlayRef != null) ? skipOverlayRef.get() : null;
                if (ov != null) {
                    ov.beginExitAnimation();
                }

                // Only reveal buffering spinner if player is still buffering ~450ms after final seek commits
                if (bufferingRestoreRunnable != null) {
                    handler.removeCallbacks(bufferingRestoreRunnable);
                }
                bufferingRestoreRunnable = new Runnable() {
                    @Override
                    public void run() {
                        bufferingRestoreRunnable = null;
                        if (!skipActive) {
                            setBufferingSpinnerSuppressed(anchorForRestore, false);
                        }
                    }
                };
                handler.postDelayed(bufferingRestoreRunnable, BUFFERING_SUPPRESS_AFTER_COMMIT_MS);
            }
        };
        handler.postDelayed(skipCommitRunnable, SKIP_DEBOUNCE_MS);
    }

    private static void dismissSkipOverlayImmediately(boolean commitPendingSeek) {
        if (skipCommitRunnable != null) {
            handler.removeCallbacks(skipCommitRunnable);
            skipCommitRunnable = null;
        }
        if (commitPendingSeek && skipSeekUncommitted) {
            seekToPositionMs(skipPendingMs);
        }
        skipActive = false;
        skipSeekUncommitted = false;
        skipTapCount = 0;

        FloatingSkipOverlayView ov = (skipOverlayRef != null) ? skipOverlayRef.get() : null;
        if (ov != null) {
            ov.dismissImmediately();
        }
    }

    private static void cancelAllSkipCallbacksOnDetach() {
        if (skipCommitRunnable != null) {
            handler.removeCallbacks(skipCommitRunnable);
            skipCommitRunnable = null;
        }
        if (bufferingRestoreRunnable != null) {
            handler.removeCallbacks(bufferingRestoreRunnable);
            bufferingRestoreRunnable = null;
        }
        View buf = (bufferingSpinnerRef != null) ? bufferingSpinnerRef.get() : null;
        if (buf != null) {
            buf.setAlpha(1f);
        }
        skipActive = false;
        skipSeekUncommitted = false;
        skipTapCount = 0;
    }

    /**
     * Minimal glowing floating double-tap skip overlay (zero gray wall, zero per-frame allocations).
     * Vertical stack centered at (~74% forward / ~26% rewind, ~46% height):
     *   1. Soft local warm-orange radial glow (8-12% opacity)
     *   2. Three bold rounded directional chevrons (>>> / <<<) with staggered wave
     *   3. Dynamic tabular numeral label (+10s, +20s, +120s, -10s, ...)
     *   4. Pooled concentric elliptical perspective rings (scaleY ~ 0.30)
     *   5. Pre-allocated drifting soft amber glow particles (toggleable via ENABLE_SKIP_PARTICLES)
     */
    private static final class FloatingSkipOverlayView extends View {
        private final float d;
        private boolean isForward = true;
        private String labelText = "+10s";
        private int tapStreak = 0;
        private boolean lastTapClamped = false;

        private boolean visible = false;
        private boolean exiting = false;
        private long lastTapMs = 0L;
        private long exitStartMs = 0L;
        private long lastFrameMs = 0L;
        private float exitAlpha = 1f;
        private float exitScale = 1f;
        private float glowIntensity = 0f;

        // Pre-allocated drawing primitives (ZERO per-frame allocations in onDraw)
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chevronPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chevronGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        private final Paint textGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path chevronPath = new Path();
        private final RectF ringRect = new RectF();

        private int cachedShaderW = -1;
        private int cachedShaderH = -1;
        private boolean cachedShaderDir = true;
        private float chevronGradLeft = 0f;
        private float chevronGradRight = 0f;
        private float cachedCenterX = 0f;
        private float cachedCenterY = 0f;
        private final float baseTextSizePx;

        // Fixed ring pool (max 5 concurrent expanding elliptical rings)
        private final long[] ringStartMs = new long[MAX_RIPPLE_RINGS];
        private final boolean[] ringActive = new boolean[MAX_RIPPLE_RINGS];
        private int nextRingSlot = 0;

        // Fixed pre-allocated drifting glow particle pool
        private final float[] pOffsetX = new float[PARTICLE_COUNT];
        private final float[] pOffsetY = new float[PARTICLE_COUNT];
        private final float[] pSpeedY = new float[PARTICLE_COUNT];
        private final float[] pDriftX = new float[PARTICLE_COUNT];
        private final float[] pSize = new float[PARTICLE_COUNT];
        private final float[] pPhase = new float[PARTICLE_COUNT];
        private final float[] pBaseAlpha = new float[PARTICLE_COUNT];

        FloatingSkipOverlayView(Context ctx) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;
            setClickable(false);
            setFocusable(false);
            setFocusableInTouchMode(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            setVisibility(View.GONE);

            this.baseTextSizePx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 22f, ctx.getResources().getDisplayMetrics());

            chevronPaint.setStyle(Paint.Style.STROKE);
            chevronPaint.setStrokeWidth(3.2f * d);
            chevronPaint.setStrokeCap(Paint.Cap.ROUND);
            chevronPaint.setStrokeJoin(Paint.Join.ROUND);

            chevronGlowPaint.setStyle(Paint.Style.STROKE);
            chevronGlowPaint.setStrokeWidth(7.5f * d);
            chevronGlowPaint.setStrokeCap(Paint.Cap.ROUND);
            chevronGlowPaint.setStrokeJoin(Paint.Join.ROUND);
            chevronGlowPaint.setColor(0xFFFF7A1A);

            Typeface boldSans = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD);
            textPaint.setTypeface(boldSans);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setColor(0xFFFFF7EB);
            textPaint.setTextSize(baseTextSizePx);
            if (Build.VERSION.SDK_INT >= 21) {
                textPaint.setFontFeatureSettings("tnum");
            }

            textGlowPaint.setTypeface(boldSans);
            textGlowPaint.setTextAlign(Paint.Align.CENTER);
            textGlowPaint.setStyle(Paint.Style.STROKE);
            textGlowPaint.setStrokeWidth(4.0f * d);
            textGlowPaint.setStrokeJoin(Paint.Join.ROUND);
            textGlowPaint.setColor(0xFFFF7A1A);
            textGlowPaint.setTextSize(baseTextSizePx);
            if (Build.VERSION.SDK_INT >= 21) {
                textGlowPaint.setFontFeatureSettings("tnum");
            }

            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(1.25f * d);
            ringPaint.setColor(0xFFFFAA52);

            ringGlowPaint.setStyle(Paint.Style.STROKE);
            ringGlowPaint.setStrokeWidth(3.2f * d);
            ringGlowPaint.setColor(0xFFFF6B00);

            particlePaint.setStyle(Paint.Style.FILL);
            particlePaint.setColor(0xFFFFBA6E);

            // Deterministic spread tightly around indicator stack (zero Random allocs)
            for (int i = 0; i < PARTICLE_COUNT; i++) {
                float frac = (i + 0.5f) / PARTICLE_COUNT;
                float angle = (float) (i * 2.399963); // golden angle spacing
                pOffsetX[i] = (float) Math.cos(angle) * (12f + (i % 4) * 7f) * d;
                pOffsetY[i] = (32f - frac * 68f) * d;
                pSpeedY[i] = (14f + (i % 4) * 5f) * d;
                pDriftX[i] = (float) Math.sin(angle) * 4f * d;
                pSize[i] = (1.1f + (i % 3) * 0.45f) * d;
                pPhase[i] = i * 0.62f;
                pBaseAlpha[i] = 0.24f + (i % 3) * 0.12f;
            }
        }

        void resetForDirectionSwitch() {
            for (int i = 0; i < MAX_RIPPLE_RINGS; i++) {
                ringActive[i] = false;
            }
            nextRingSlot = 0;
            exiting = false;
            exitAlpha = 1f;
            exitScale = 1f;
            glowIntensity = 0f;
            invalidate();
        }

        void triggerTap(boolean forward, String newLabel, int streakCount, boolean clamped) {
            long now = SystemClock.uptimeMillis();
            this.isForward = forward;
            this.labelText = (newLabel != null) ? newLabel : (forward ? "+0s" : "-0s");
            this.tapStreak = Math.max(1, streakCount);
            this.lastTapClamped = clamped;
            this.lastTapMs = now;
            this.lastFrameMs = now;
            this.exiting = false;
            this.exitAlpha = 1f;
            this.exitScale = 1f;
            // Subtle glow ramp over taps 1..4, plateau cleanly so +150s stays crisp
            this.glowIntensity = Math.min(1f, 0.45f + (Math.min(this.tapStreak, 4) - 1) * 0.18f);

            // Spawn / recycle oldest ring in fixed-size pool
            ringStartMs[nextRingSlot] = now;
            ringActive[nextRingSlot] = true;
            nextRingSlot = (nextRingSlot + 1) % MAX_RIPPLE_RINGS;

            if (!visible) {
                visible = true;
                setVisibility(View.VISIBLE);
            }
            invalidate();
        }

        void beginExitAnimation() {
            if (!visible || exiting) return;
            exiting = true;
            exitStartMs = SystemClock.uptimeMillis();
            invalidate();
        }

        void dismissImmediately() {
            visible = false;
            exiting = false;
            for (int i = 0; i < MAX_RIPPLE_RINGS; i++) {
                ringActive[i] = false;
            }
            setVisibility(View.GONE);
            invalidate();
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            cancelAllSkipCallbacksOnDetach();
        }

        private void ensureShaders(int w, int h) {
            float cx = isForward ? (w * 0.74f) : (w * 0.26f);
            float cy = h * 0.47f;
            if (w == cachedShaderW && h == cachedShaderH && isForward == cachedShaderDir) {
                return;
            }
            cachedShaderW = w;
            cachedShaderH = h;
            cachedShaderDir = isForward;
            cachedCenterX = cx;
            cachedCenterY = cy;

            float glowR = Math.min(w * 0.20f, 105f * d);
            glowPaint.setShader(new RadialGradient(
                    cx, cy, Math.max(1f, glowR),
                    new int[] { 0xFFFF8C32, 0xFFFF7518, 0x00FF6B00 },
                    new float[] { 0f, 0.45f, 1f },
                    Shader.TileMode.CLAMP
            ));

            float chevSpan = 20f * d;
            chevronGradLeft = cx - chevSpan;
            chevronGradRight = cx + chevSpan;
            if (isForward) {
                chevronPaint.setShader(new LinearGradient(
                        chevronGradLeft, cy, chevronGradRight, cy,
                        new int[] { 0xFFFFE2B0, 0xFFFF9A3C, 0xFFFF6B00 },
                        new float[] { 0f, 0.5f, 1f },
                        Shader.TileMode.CLAMP
                ));
            } else {
                chevronPaint.setShader(new LinearGradient(
                        chevronGradRight, cy, chevronGradLeft, cy,
                        new int[] { 0xFFFFE2B0, 0xFFFF9A3C, 0xFFFF6B00 },
                        new float[] { 0f, 0.5f, 1f },
                        Shader.TileMode.CLAMP
                ));
            }
        }

        private static float easeOutCubic(float t) {
            float inv = 1f - t;
            return 1f - inv * inv * inv;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (!visible) return;
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            long now = SystemClock.uptimeMillis();
            float dtSec = (lastFrameMs > 0L) ? Math.min(0.05f, Math.max(0f, (now - lastFrameMs) / 1000f)) : 0f;
            lastFrameMs = now;

            if (exiting) {
                float et = Math.min(1f, Math.max(0f, (now - exitStartMs) / (float) SKIP_EXIT_MS));
                float easeIn = et * et;
                exitAlpha = 1f - easeIn;
                exitScale = 1f - 0.06f * easeIn;
                if (et >= 1f) {
                    visible = false;
                    exiting = false;
                    setVisibility(View.GONE);
                    return;
                }
            } else {
                exitAlpha = 1f;
                exitScale = 1f;
            }

            ensureShaders(w, h);
            float cx = cachedCenterX;
            float cy = cachedCenterY;
            long tapElapsed = Math.max(0L, now - lastTapMs);

            canvas.save();
            canvas.scale(exitScale, exitScale, cx, cy);

            // 1. Soft local radial glow (7-11% max opacity warm orange — never a dark/gray wall!)
            int glowAlpha = Math.round((0.07f + 0.04f * glowIntensity) * 255f * exitAlpha);
            glowPaint.setAlpha(glowAlpha);
            canvas.drawCircle(cx, cy, Math.min(w * 0.20f, 105f * d), glowPaint);

            // 2. Concentric elliptical perspective ripple rings directly below label
            float ringCenterY = cy + 31f * d;
            float baseRx = 38f * d;
            float baseRy = baseRx * 0.28f; // flattened 3D perspective plane
            boolean anyRingAlive = false;
            for (int i = 0; i < MAX_RIPPLE_RINGS; i++) {
                if (!ringActive[i]) continue;
                float rt = (now - ringStartMs[i]) / 480f;
                if (rt >= 1f) {
                    ringActive[i] = false;
                    continue;
                }
                anyRingAlive = true;
                float e = easeOutCubic(Math.max(0f, rt));
                float scaleX = 0.48f + 0.70f * e; // 0.48 -> 1.18
                float rx = baseRx * scaleX;
                float ry = baseRy * scaleX;
                float ra = (0.78f * (1f - e)) * exitAlpha;

                ringRect.set(cx - rx, ringCenterY - ry, cx + rx, ringCenterY + ry);
                ringGlowPaint.setAlpha(Math.round(ra * 0.20f * 255f));
                canvas.drawOval(ringRect, ringGlowPaint);
                ringPaint.setAlpha(Math.round(ra * 255f));
                canvas.drawOval(ringRect, ringPaint);
            }

            // 3. Lightweight drifting amber glow particles
            if (ENABLE_SKIP_PARTICLES) {
                float tSec = now * 0.001f;
                for (int i = 0; i < PARTICLE_COUNT; i++) {
                    pOffsetY[i] -= pSpeedY[i] * dtSec;
                    if (pOffsetY[i] < -40f * d) {
                        pOffsetY[i] = 34f * d;
                    }
                    float normY = (pOffsetY[i] + 40f * d) / (74f * d); // 0 top .. 1 bottom
                    float edgeFade = Math.max(0f, Math.min(1f, Math.min(normY * 3f, (1f - normY) * 3f)));
                    float px = cx + pOffsetX[i] + (float) Math.sin(tSec * 1.4f + pPhase[i]) * pDriftX[i];
                    float py = cy + pOffsetY[i];
                    int pa = Math.round(pBaseAlpha[i] * edgeFade * (0.65f + 0.35f * glowIntensity) * exitAlpha * 255f);
                    if (pa > 2) {
                        particlePaint.setAlpha(pa);
                        canvas.drawCircle(px, py, pSize[i], particlePaint);
                    }
                }
            }

            // 4. Three sleek rounded directional chevrons (>>> forward / <<< rewind)
            //    Staggered wave traveling L->R (forward) or R->L (rewind) by 55ms
            float chevY = cy - 16f * d;
            float chevHalfH = 8.2f * d;
            float chevHalfW = 5.4f * d;
            float chevSpacing = 12.0f * d;
            float dirSign = isForward ? 1f : -1f;
            for (int i = 0; i < 3; i++) {
                int waveOrder = isForward ? i : (2 - i);
                long localMs = tapElapsed - waveOrder * 55L;
                float pulse = 0.30f;
                if (localMs >= 0L && localMs <= 320L) {
                    float wt = localMs / 320f;
                    pulse = 0.30f + 0.70f * (float) Math.sin(wt * Math.PI);
                } else if (tapElapsed < 320L + 110L) {
                    pulse = 0.30f;
                } else {
                    // Gently hold visible between rapid taps before exit
                    pulse = 0.85f;
                }

                float centerOffset = (i - 1) * chevSpacing;
                float chX = cx + centerOffset;
                chevronPath.reset();
                chevronPath.moveTo(chX - chevHalfW * dirSign, chevY - chevHalfH);
                chevronPath.lineTo(chX + chevHalfW * dirSign, chevY);
                chevronPath.lineTo(chX - chevHalfW * dirSign, chevY + chevHalfH);

                chevronGlowPaint.setAlpha(Math.round(pulse * (0.22f + 0.10f * glowIntensity) * exitAlpha * 255f));
                canvas.drawPath(chevronPath, chevronGlowPaint);
                chevronPaint.setAlpha(Math.round(pulse * exitAlpha * 255f));
                canvas.drawPath(chevronPath, chevronPaint);
            }

            // 5. Dynamic tabular counter label directly underneath (+10s, +20s, +120s, -10s, ...)
            //    Tight pop bounce 0.93 -> 1.06 -> 1.0 over 130ms + subtle nudge (+/-3.5dp -> 0)
            float popScale = 1f;
            float nudgeX = 0f;
            if (tapElapsed <= 130L) {
                float pt = tapElapsed / 130f;
                float amp = lastTapClamped ? 0.5f : 1.0f;
                if (pt < 0.45f) {
                    float s = pt / 0.45f;
                    popScale = (1f - 0.07f * amp) + (0.13f * amp) * easeOutCubic(s); // 0.93 -> 1.06
                } else {
                    float s = (pt - 0.45f) / 0.55f;
                    popScale = (1f + 0.06f * amp) - (0.06f * amp) * easeOutCubic(s); // 1.06 -> 1.00
                }
                nudgeX = lastTapClamped ? 0f : (dirSign * 3.5f * d * (1f - easeOutCubic(pt)));
            }

            float maxTextW = Math.max(70f * d, w * 0.36f);
            textPaint.setTextSize(baseTextSizePx);
            float measuredW = textPaint.measureText(labelText);
            float fitSize = baseTextSizePx;
            if (measuredW > maxTextW && measuredW > 1f) {
                fitSize = Math.max(15f * d, baseTextSizePx * (maxTextW / measuredW));
                textPaint.setTextSize(fitSize);
            }
            textGlowPaint.setTextSize(fitSize);

            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textCenterY = cy + 11f * d;
            float baselineY = textCenterY - (fm.ascent + fm.descent) * 0.5f;

            canvas.save();
            canvas.translate(nudgeX, 0f);
            canvas.scale(popScale, popScale, cx, textCenterY);
            textGlowPaint.setAlpha(Math.round((0.24f + 0.12f * glowIntensity) * exitAlpha * 255f));
            canvas.drawText(labelText, cx, baselineY, textGlowPaint);
            textPaint.setAlpha(Math.round(exitAlpha * 255f));
            canvas.drawText(labelText, cx, baselineY, textPaint);
            canvas.restore();

            canvas.restore();

            // Schedule next 60fps frame only while animations are active
            if (exiting || anyRingAlive || tapElapsed < 520L || ENABLE_SKIP_PARTICLES) {
                postInvalidateOnAnimation();
            }
        }
    }
}
