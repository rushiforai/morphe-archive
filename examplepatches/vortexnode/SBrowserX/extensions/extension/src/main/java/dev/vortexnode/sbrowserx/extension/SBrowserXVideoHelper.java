package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class SBrowserXVideoHelper {
    private static final String EXTRA_SPEED_TAG_PREFIX = "sbx_speed_";
    private static final double[] EXTRA_SPEEDS = {2.5, 3.0, 4.0};
    private static final int[] SEEK_STEPS = {5, 10, 15, 30};
    private static final int MENU_ID_DOUBLE_TAP_STEP = 0x7F0B9901;
    private static final int MENU_ID_DOWNLOAD_VIDEO  = 0x7F0B9902;
    private static final int MENU_ID_EXTERNAL_PLAYER = 0x7F0B9903;
    private static final int MENU_ID_CAPTURE_FRAME   = 0x7F0B9904;
    private static final int MENU_ID_LOOP_VIDEO      = 0x7F0B9905;
    private static final int MENU_ID_SLEEP_TIMER     = 0x7F0B9906;

    private static volatile boolean sLoopEnabled = false;
    private static volatile String sLoopVideoKey = "";
    private static volatile long sLastLoopRestartMs = 0L;
    private static Runnable sLoopWatchRunnable = null;
    private static volatile long sSleepDeadlineMs = 0L;
    private static volatile boolean sSleepAtVideoEnd = false;
    private static Runnable sSleepRunnable = null;
    private static Runnable sSleepTickRunnable = null;
    private static Runnable sSleepEndWatchRunnable = null;
    private static WeakReference<Object> sSleepControllerRef = new WeakReference<>(null);
    private static WeakReference<android.widget.ImageView> sLoopBtnRef = new WeakReference<>(null);
    private static WeakReference<LinearLayout> sSleepBtnRef = new WeakReference<>(null);
    private static WeakReference<android.widget.ImageView> sSleepIconRef = new WeakReference<>(null);
    private static WeakReference<TextView> sSleepTextRef = new WeakReference<>(null);
    private static WeakReference<LinearLayout> sBottomBarRef = new WeakReference<>(null);
    private static volatile boolean sPillMuted = false;

    private static final Handler sMainHandler = new Handler(Looper.getMainLooper());
    private static Runnable sPendingLongPress;
    private static boolean sLongPressActive = false;
    private static double sSavedPlaybackRate = 1.0;
    private static float sDownX = 0f;
    private static float sDownY = 0f;
    private static WeakReference<Object> sActiveControllerRef = new WeakReference<>(null);
    private static WeakReference<View> sSpeedBadgeRef = new WeakReference<>(null);
    private static final ThreadLocal<Double> sPreservedHighRate = new ThreadLocal<>();

    private SBrowserXVideoHelper() {}

    // -------------------------------------------------------------------------
    // 1. Show Video Assistant on muted videos (MediaHandler + MAManager)
    // -------------------------------------------------------------------------
    public static boolean isClientEffectivelyMuted(Object client) {
        if (client == null) return true;
        try {
            boolean muted = Boolean.TRUE.equals(client.getClass().getMethod("isMuted").invoke(client));
            if (!muted) return false;
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null && !SBrowserXPrefs.isVaShowMutedEnabled(ctx)) {
                return true;
            }
            // Skip tiny decorative/ad GIFs (< 180px)
            try {
                int w = (Integer) client.getClass().getMethod("getVideoWidth").invoke(client);
                int h = (Integer) client.getClass().getMethod("getVideoHeight").invoke(client);
                if ((w > 0 && w < 180) || (h > 0 && h < 180)) {
                    return true;
                }
            } catch (Throwable ignored) {}
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static volatile WeakReference<Object> sActiveMAManagerRef = new WeakReference<>(null);
    private static volatile boolean sForcePortraitNextFullscreen = false;
    private static volatile boolean sForceLandscapeNextFullscreen = false;
    private static volatile long sAutoEnterPipDeadlineMs = 0L;
    private static volatile long sBlockAutoPauseUntilMs = 0L;
    private static WeakReference<Object> sAutoPipMainCtrlRef = new WeakReference<>(null);

    private static volatile long sAutoPipRequestedUntilMs = 0L;
    private static volatile boolean sInPipSession = false;
    private static volatile long sUserPipPauseAllowedUntilMs = 0L;
    private static volatile boolean sPipIsPlaying = true;
    private static volatile boolean sUserPausedInPip = false;
    private static final String ACTION_PIP_PLAY_PAUSE = "dev.vortexnode.sbrowserx.PIP_PLAY_PAUSE";
    private static final String ACTION_PIP_REWIND     = "dev.vortexnode.sbrowserx.PIP_REWIND";
    private static final String ACTION_PIP_FORWARD    = "dev.vortexnode.sbrowserx.PIP_FORWARD";
    private static WeakReference<Activity> sActivePipActivityRef = new WeakReference<>(null);
    private static volatile boolean sPipReceiverRegistered = false;

    public static boolean isExperimentalPipEnabled() {
        Context ctx = SBrowserXPrefs.getAppContext();
        return ctx != null && SBrowserXPrefs.isVaExperimentalPipEnabled(ctx);
    }

    public static boolean shouldIgnoreAudioFocusLossInPip(int focusChange) {
        if (focusChange >= 0) return false;
        if (!sInPipSession && !isAutoEnterPipRequested()) return false;
        Context ctx = SBrowserXPrefs.getAppContext();
        return ctx != null && SBrowserXPrefs.isVaPipIgnoreAudioFocusEnabled(ctx);
    }

    public static boolean shouldBlockAutoPauseForPip() {
        if (!isExperimentalPipEnabled()) return false;
        if (sUserPausedInPip || (sUserPipPauseAllowedUntilMs > 0L && System.currentTimeMillis() < sUserPipPauseAllowedUntilMs)) {
            return false;
        }
        return sInPipSession || (sBlockAutoPauseUntilMs > 0L && System.currentTimeMillis() < sBlockAutoPauseUntilMs);
    }

    public static void onMediaSessionAction(int action) {
        if (!sInPipSession) return;
        android.util.Log.i("SBrowserXPip", "onMediaSessionAction action=" + action);
        if (action == 1 || action == 7) { // PAUSE or STOP
            sUserPausedInPip = true;
            sPipIsPlaying = false;
            sUserPipPauseAllowedUntilMs = System.currentTimeMillis() + 3600000L;
            sBlockAutoPauseUntilMs = 0L;
            Activity act = sActivePipActivityRef.get();
            if (act != null) {
                evalInlineVideoJs(act, "window.__sbxPipUserPaused=true;window.__sbxAllowPipPauseUntil=Date.now()+3600000;");
                sMainHandler.post(() -> updatePipParamsForActiveSession(act));
            }
        } else if (action == 0) { // PLAY
            sUserPausedInPip = false;
            sPipIsPlaying = true;
            sUserPipPauseAllowedUntilMs = 0L;
            sBlockAutoPauseUntilMs = System.currentTimeMillis() + 3600000L;
            Activity act = sActivePipActivityRef.get();
            if (act != null) {
                evalInlineVideoJs(act, "window.__sbxPipUserPaused=false;window.__sbxAllowPipPauseUntil=0;window.__sbxPipAutoPlayUntil=Date.now()+3600000;");
                sMainHandler.post(() -> updatePipParamsForActiveSession(act));
            }
        }
    }

    public static void onMediaSessionStateChanged(boolean isControllable, boolean isSuspended) {
        if (sInPipSession) {
            android.util.Log.i("SBrowserXPip", "mediaSessionStateChanged controllable=" + isControllable
                    + " suspended=" + isSuspended
                    + " userPauseAllowed=" + (System.currentTimeMillis() < sUserPipPauseAllowedUntilMs));
        }
    }

    public static boolean isAutoEnterPipRequested() {
        if (!isExperimentalPipEnabled()) return false;
        return sInPipSession || (sAutoPipRequestedUntilMs > 0L && System.currentTimeMillis() < sAutoPipRequestedUntilMs);
    }

    public static boolean adjustBackgroundPlayForPip(boolean enabled) {
        return isAutoEnterPipRequested() ? true : enabled;
    }

    public static int adjustWebContentsVisibilityForPip(int visibility) {
        if (visibility != 2 && isAutoEnterPipRequested()) {
            return 2; // org.chromium.content_public.browser.Visibility.VISIBLE
        }
        return visibility;
    }

    private static void setEngineBackgroundPlayForPip(final Activity act, final boolean enable) {
        try {
            Class<?> bphCls = Class.forName("com.sec.android.app.sbrowser.media.common.BackgroundPlayHandler");
            Object inst = bphCls.getMethod("getInstance").invoke(null);
            if (inst != null) {
                if (enable) {
                    bphCls.getMethod("setBackgroundPlayEnabled", boolean.class).invoke(inst, true);
                } else if (act != null) {
                    bphCls.getMethod("update", Activity.class).invoke(inst, act);
                }
            }
        } catch (Throwable t) {
            android.util.Log.w("SBrowserXPip", "BackgroundPlayHandler err", t);
        }
        try {
            if (enable) {
                Class<?> prefCls = Class.forName("com.sec.terrace.browser.prefs.TinPrefServiceBridge");
                prefCls.getMethod("setBackgroundPlayEnabled", boolean.class).invoke(null, true);
            }
        } catch (Throwable t) {
            android.util.Log.w("SBrowserXPip", "TinPrefServiceBridge err", t);
        }
        try {
            Object terrace = resolveActiveTerraceForPip(act);
            boolean pvOk = false;
            boolean bgOk = false;
            boolean ovOk = false;
            if (terrace != null) {
                try {
                    terrace.getClass().getMethod("setHasPersistentVideo", boolean.class).invoke(terrace, enable);
                    pvOk = true;
                } catch (Throwable ignored) {}
                try {
                    terrace.getClass().getMethod("setBackgroundPlayAllowed", boolean.class).invoke(terrace, enable);
                    bgOk = true;
                } catch (Throwable ignored) {}

            }
            android.util.Log.i("SBrowserXPip", "setEngineBackgroundPlayForPip enable=" + enable
                    + " terrace=" + (terrace != null) + " pv=" + pvOk + " bg=" + bgOk + " ov=" + ovOk);
        } catch (Throwable t) {
            android.util.Log.w("SBrowserXPip", "terrace bgPlay err", t);
        }
    }

    public static int resolveVAViewWidth(Object maButtonView, int stockWidth) {
        if (maButtonView == null) return stockWidth;
        try {
            Object vaObj = getFieldRecursive(maButtonView, "mVAView");
            if (vaObj instanceof ViewGroup) {
                ViewGroup vaView = (ViewGroup) vaObj;
                if (vaView.findViewWithTag("sbx_pill_dl") == null) {
                    styleMediaAssistantPill(maButtonView);
                }
                int w = vaView.getWidth();
                if (w <= 0) {
                    vaView.measure(
                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                    );
                    w = vaView.getMeasuredWidth();
                }
                if (w > stockWidth) return w;
            }
        } catch (Throwable ignored) {}
        return stockWidth;
    }
    private static volatile int sAutoEnterPipAspectW = 16;
    private static volatile int sAutoEnterPipAspectH = 9;

    public static boolean handleShowInternalWithMuted(Object maManager) {
        if (maManager == null) return false;
        sActiveMAManagerRef = new WeakReference<>(maManager);
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null && !SBrowserXPrefs.isVaShowMutedEnabled(ctx)) {
                return false;
            }
            Class<?> cls = maManager.getClass();
            Field fMediaInfo = cls.getDeclaredField("mMediaInfo");
            fMediaInfo.setAccessible(true);
            Object mediaInfo = fMediaInfo.get(maManager);
            if (mediaInfo == null) return false;

            boolean isMuted = Boolean.TRUE.equals(mediaInfo.getClass().getMethod("isMuted").invoke(mediaInfo));
            if (!isMuted) return false;

            Field fGestureOnly = cls.getDeclaredField("isGestureOnlyEnabled");
            fGestureOnly.setAccessible(true);
            if (fGestureOnly.getBoolean(maManager)) return true;

            int w = (Integer) mediaInfo.getClass().getMethod("getVideoWidth").invoke(mediaInfo);
            int h = (Integer) mediaInfo.getClass().getMethod("getVideoHeight").invoke(mediaInfo);
            if ((w > 0 && w < 180) || (h > 0 && h < 180)) return true;

            Field fCtrl = cls.getDeclaredField("mController");
            fCtrl.setAccessible(true);
            Object ctrl = fCtrl.get(maManager);
            if (ctrl != null) {
                ctrl.getClass().getMethod("showVAView").invoke(ctrl);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // 2. Long-Press Speed-Up (2.0x) in Fullscreen Player
    // -------------------------------------------------------------------------
    private static volatile Class<?> sGlCachedClass;
    private static volatile Field sGlControllerField;
    private static volatile Field sGlActivityField;
    private static volatile Class<?> sCtrlCachedClass;
    private static volatile Method sCtrlIsLocked;
    private static volatile Method sCtrlIsLiveTextVisible;
    private static volatile Method sCtrlIsRatePopupShowing;
    private static volatile Method sCtrlIsPlaying;
    private static volatile Method sCtrlGetPlaybackRate;
    private static volatile Method sCtrlSetPlaybackRate;

    private static void ensureGestureListenerFields(Class<?> glCls) throws NoSuchFieldException {
        if (sGlCachedClass == glCls && sGlControllerField != null && sGlActivityField != null) return;
        Field fCtrl = glCls.getDeclaredField("mController");
        fCtrl.setAccessible(true);
        Field fAct = glCls.getDeclaredField("mActivity");
        fAct.setAccessible(true);
        sGlControllerField = fCtrl;
        sGlActivityField = fAct;
        sGlCachedClass = glCls;
    }

    private static void ensureControllerMethods(Class<?> ctrlCls) {
        if (sCtrlCachedClass == ctrlCls) return;
        try { sCtrlIsLocked = ctrlCls.getMethod("isLocked"); } catch (Throwable ignored) { sCtrlIsLocked = null; }
        try { sCtrlIsLiveTextVisible = ctrlCls.getMethod("isLiveTextViewVisible"); } catch (Throwable ignored) { sCtrlIsLiveTextVisible = null; }
        try { sCtrlIsRatePopupShowing = ctrlCls.getMethod("isPlaybackRatePopupShowing"); } catch (Throwable ignored) { sCtrlIsRatePopupShowing = null; }
        try { sCtrlIsPlaying = ctrlCls.getMethod("isPlaying"); } catch (Throwable ignored) { sCtrlIsPlaying = null; }
        try { sCtrlGetPlaybackRate = ctrlCls.getMethod("getPlaybackRate"); } catch (Throwable ignored) { sCtrlGetPlaybackRate = null; }
        try { sCtrlSetPlaybackRate = ctrlCls.getMethod("setPlaybackRate", double.class); } catch (Throwable ignored) { sCtrlSetPlaybackRate = null; }
        sCtrlCachedClass = ctrlCls;
    }

    public static boolean onFullscreenTouchEvent(Object gestureListener, MotionEvent event) {
        if (gestureListener == null || event == null) return false;
        try {
            Context appCtx = SBrowserXPrefs.getAppContext();
            if (appCtx != null && !SBrowserXPrefs.isVaLongPressSpeedEnabled(appCtx)) {
                return false;
            }

            ensureGestureListenerFields(gestureListener.getClass());
            final Object controller = sGlControllerField.get(gestureListener);
            if (controller == null) return false;

            final Activity activity = (Activity) sGlActivityField.get(gestureListener);

            int action = event.getActionMasked();

            if (action == MotionEvent.ACTION_DOWN) {
                cancelPendingLongPress();
                if (sLongPressActive) {
                    endLongPressSpeed(controller);
                }
                if (event.getPointerCount() != 1) return false;

                ensureControllerMethods(controller.getClass());
                if (sCtrlIsLocked == null || sCtrlIsLiveTextVisible == null
                        || sCtrlIsRatePopupShowing == null || sCtrlIsPlaying == null
                        || sCtrlGetPlaybackRate == null || sCtrlSetPlaybackRate == null) {
                    return false;
                }
                if (Boolean.TRUE.equals(sCtrlIsLocked.invoke(controller))) return false;
                if (Boolean.TRUE.equals(sCtrlIsLiveTextVisible.invoke(controller))) return false;
                if (Boolean.TRUE.equals(sCtrlIsRatePopupShowing.invoke(controller))) return false;
                if (!Boolean.TRUE.equals(sCtrlIsPlaying.invoke(controller))) return false;

                sDownX = event.getX();
                sDownY = event.getY();
                sActiveControllerRef = new WeakReference<>(controller);

                final double boostRate = (appCtx != null) ? SBrowserXPrefs.getVaLongPressSpeedRate(appCtx) : 2.0;
                sPendingLongPress = new Runnable() {
                    @Override
                    public void run() {
                        sPendingLongPress = null;
                        try {
                            Object ctrl = sActiveControllerRef.get();
                            if (ctrl == null) return;
                            ensureControllerMethods(ctrl.getClass());
                            if (sCtrlIsLocked == null || sCtrlIsPlaying == null
                                    || sCtrlGetPlaybackRate == null || sCtrlSetPlaybackRate == null) {
                                return;
                            }
                            if (Boolean.TRUE.equals(sCtrlIsLocked.invoke(ctrl))) return;
                            if (!Boolean.TRUE.equals(sCtrlIsPlaying.invoke(ctrl))) return;

                            double current = (Double) sCtrlGetPlaybackRate.invoke(ctrl);
                            if (current <= 0.0) current = 1.0;
                            sSavedPlaybackRate = current;
                            double target = (boostRate > current) ? boostRate : Math.min(4.0, current * 2.0);
                            sCtrlSetPlaybackRate.invoke(ctrl, target);
                            sLongPressActive = true;

                            if (activity != null && !activity.isFinishing()) {
                                View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
                                if (decor != null) {
                                    decor.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                                }
                                showSpeedPill(activity, target);
                            }
                        } catch (Throwable ignored) {}
                    }
                };
                sMainHandler.postDelayed(sPendingLongPress, 380L);
                return false;
            }

            if (action == MotionEvent.ACTION_POINTER_DOWN) {
                cancelPendingLongPress();
                return false;
            }

            if (action == MotionEvent.ACTION_MOVE) {
                if (sLongPressActive) return true;
                if (sPendingLongPress != null) {
                    float slop = (activity != null)
                            ? ViewConfiguration.get(activity).getScaledTouchSlop() * 1.4f
                            : 32f;
                    if (Math.abs(event.getX() - sDownX) > slop || Math.abs(event.getY() - sDownY) > slop) {
                        cancelPendingLongPress();
                    }
                }
                return false;
            }

            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                cancelPendingLongPress();
                if (sLongPressActive) {
                    endLongPressSpeed(controller);
                    return true;
                }
                return false;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static void cancelPendingLongPress() {
        if (sPendingLongPress != null) {
            sMainHandler.removeCallbacks(sPendingLongPress);
            sPendingLongPress = null;
        }
    }

    private static void endLongPressSpeed(Object controller) {
        sLongPressActive = false;
        try {
            if (controller != null) {
                double restore = (sSavedPlaybackRate > 0.0) ? sSavedPlaybackRate : 1.0;
                controller.getClass().getMethod("setPlaybackRate", double.class).invoke(controller, restore);
            }
        } catch (Throwable ignored) {}
        hideSpeedPill();
    }

    private static void showSpeedPill(Activity activity, double rate) {
        try {
            hideSpeedPill();
            if (activity == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;

            float d = activity.getResources().getDisplayMetrics().density;
            TextView pill = new TextView(activity);
            pill.setText(String.format(java.util.Locale.US, ">> %.1fx", rate));
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            pill.setGravity(Gravity.CENTER);
            int padH = Math.round(16f * d);
            int padV = Math.round(7f * d);
            pill.setPadding(padH, padV, padH, padV);

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(20f * d);
            bg.setColor(0xCC18181A);
            bg.setStroke(Math.max(1, Math.round(1f * d)), 0x38FFFFFF);
            pill.setBackground(bg);
            pill.setElevation(6f * d);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL
            );
            lp.topMargin = Math.round(28f * d);
            pill.setAlpha(0f);
            root.addView(pill, lp);
            pill.animate().alpha(1f).setDuration(120L).start();
            sSpeedBadgeRef = new WeakReference<View>(pill);
        } catch (Throwable ignored) {}
    }

    private static void hideSpeedPill() {
        try {
            final View pill = sSpeedBadgeRef.get();
            sSpeedBadgeRef = new WeakReference<>(null);
            if (pill != null) {
                pill.animate().alpha(0f).setDuration(100L).withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (pill.getParent() instanceof ViewGroup) {
                                ((ViewGroup) pill.getParent()).removeView(pill);
                            }
                        } catch (Throwable ignored) {}
                    }
                }).start();
            }
        } catch (Throwable ignored) {}
    }

    // -------------------------------------------------------------------------
    // 3. Extended Playback Speeds (2.5x, 3.0x, 4.0x) with HorizontalScrollView
    // -------------------------------------------------------------------------
    public static void beforeSetInitialSpeed(Object rateView) {
        sPreservedHighRate.set(null);
        if (rateView == null) return;
        try {
            Object controller = getFieldRecursive(rateView, "mController");
            if (controller == null) return;
            double rate = (Double) controller.getClass().getMethod("getPlaybackRate").invoke(controller);
            if (rate > 2.05) {
                sPreservedHighRate.set(rate);
            }
        } catch (Throwable ignored) {}
    }

    public static void enhancePlaybackRateView(final Object rateView) {
        if (rateView == null) return;
        try {
            final Object controller = getFieldRecursive(rateView, "mController");
            final Object groupObj = getFieldRecursive(rateView, "mPlaybackSpeedRadioGroup");
            final Object panelObj = getFieldRecursive(rateView, "mPlaybackRateView");
            if (controller == null || !(groupObj instanceof RadioGroup)) return;
            final RadioGroup group = (RadioGroup) groupObj;
            Context ctx = group.getContext();
            float d = ctx.getResources().getDisplayMetrics().density;

            // Expand outer panel width so all 11 speeds fit cleanly in landscape and scroll smoothly in portrait
            if (panelObj instanceof View) {
                View panel = (View) panelObj;
                ViewGroup.LayoutParams plp = panel.getLayoutParams();
                if (plp != null) {
                    int desiredW = Math.round(476f * d);
                    int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
                    plp.width = Math.min(desiredW, screenW - Math.round(24f * d));
                    panel.setLayoutParams(plp);
                }
            }

            // Wrap RadioGroup inside a HorizontalScrollView once so buttons never clip on narrow screens
            if (!(group.getParent() instanceof HorizontalScrollView) && group.getParent() instanceof ViewGroup) {
                ViewGroup oldParent = (ViewGroup) group.getParent();
                int idx = oldParent.indexOfChild(group);
                ViewGroup.LayoutParams oldLp = group.getLayoutParams();
                oldParent.removeView(group);

                HorizontalScrollView hsv = new HorizontalScrollView(ctx);
                hsv.setHorizontalScrollBarEnabled(false);
                hsv.setOverScrollMode(View.OVER_SCROLL_NEVER);
                hsv.setFillViewport(true);

                FrameLayout.LayoutParams glp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );
                hsv.addView(group, glp);
                oldParent.addView(hsv, idx, oldLp);
            }

            // Find template RadioButton to clone One UI font/colors/sizing
            RadioButton template = null;
            int btnW = Math.round(42f * d);
            int btnH = Math.round(40f * d);
            for (int i = 0; i < group.getChildCount(); i++) {
                View ch = group.getChildAt(i);
                if (ch instanceof RadioButton) {
                    ViewGroup.LayoutParams clp = ch.getLayoutParams();
                    if (clp instanceof LinearLayout.LayoutParams) {
                        LinearLayout.LayoutParams llp = (LinearLayout.LayoutParams) clp;
                        llp.width = btnW;
                        llp.height = (llp.height > 0) ? llp.height : btnH;
                        llp.weight = 0f;
                        ch.setLayoutParams(llp);
                    }
                    if (!(ch.getTag() instanceof String && ((String) ch.getTag()).startsWith(EXTRA_SPEED_TAG_PREFIX))) {
                        template = (RadioButton) ch;
                    }
                }
            }
            if (template == null) return;

            final Method mHighlight = rateView.getClass().getMethod("highlightSelectedSpeedButton", RadioButton.class);
            final Field fCurrentSpeed = rateView.getClass().getDeclaredField("mCurrentSpeed");
            fCurrentSpeed.setAccessible(true);

            // Inject 2.5, 3.0, 4.0 buttons once
            if (group.findViewWithTag(EXTRA_SPEED_TAG_PREFIX + "2.5") == null) {
                for (final double spd : EXTRA_SPEEDS) {
                    final RadioButton rb = new RadioButton(ctx);
                    rb.setId(View.generateViewId());
                    rb.setTag(EXTRA_SPEED_TAG_PREFIX + spd);
                    rb.setText(String.format(java.util.Locale.US, "%.1f", spd));
                    rb.setButtonDrawable(null);
                    rb.setGravity(Gravity.CENTER);
                    rb.setTextSize(TypedValue.COMPLEX_UNIT_PX, template.getTextSize());
                    rb.setTextColor(template.getTextColors());
                    rb.setTypeface(template.getTypeface());
                    if (template.getBackground() != null && template.getBackground().getConstantState() != null) {
                        rb.setBackground(template.getBackground().getConstantState().newDrawable(ctx.getResources()).mutate());
                    }
                    RadioGroup.LayoutParams lp = new RadioGroup.LayoutParams(btnW, btnH);
                    lp.gravity = Gravity.CENTER_VERTICAL;

                    group.addView(rb, lp);
                }
            }

            // Restore >2.0x speed if stock switch reset it to 1.0x
            Double preserved = sPreservedHighRate.get();
            sPreservedHighRate.set(null);
            double activeRate = (preserved != null && preserved > 2.05)
                    ? preserved
                    : (Double) controller.getClass().getMethod("getPlaybackRate").invoke(controller);
            if (activeRate > 2.05) {
                controller.getClass().getMethod("setPlaybackRate", double.class).invoke(controller, activeRate);
                RadioButton match = null;
                double bestDiff = 999.0;
                for (double spd : EXTRA_SPEEDS) {
                    View v = group.findViewWithTag(EXTRA_SPEED_TAG_PREFIX + spd);
                    if (v instanceof RadioButton) {
                        double diff = Math.abs(activeRate - spd);
                        if (diff < bestDiff) {
                            bestDiff = diff;
                            match = (RadioButton) v;
                        }
                    }
                }
                if (match != null) {
                    group.clearCheck();
                    match.setChecked(true);
                    fCurrentSpeed.set(rateView, match);
                    mHighlight.invoke(rateView, match);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static boolean onSpeedRadioChecked(Object listenerObj, RadioGroup group, int checkedId) {
        if (listenerObj == null || group == null || checkedId == View.NO_ID) return false;
        try {
            View v = group.findViewById(checkedId);
            if (!(v instanceof RadioButton)) return false;
            Object tag = v.getTag();
            if (!(tag instanceof String) || !((String) tag).startsWith(EXTRA_SPEED_TAG_PREFIX)) {
                // Switching back to a stock speed (0.25..2.0): strip "x" from previously selected extra button if any
                try {
                    Field fOuter = listenerObj.getClass().getDeclaredField("this$0");
                    fOuter.setAccessible(true);
                    Object rateView = fOuter.get(listenerObj);
                    if (rateView != null) {
                        Field fCur = rateView.getClass().getDeclaredField("mCurrentSpeed");
                        fCur.setAccessible(true);
                        Object prev = fCur.get(rateView);
                        if (prev instanceof RadioButton) {
                            Object pTag = ((RadioButton) prev).getTag();
                            if (pTag instanceof String && ((String) pTag).startsWith(EXTRA_SPEED_TAG_PREFIX)) {
                                String raw = ((String) pTag).substring(EXTRA_SPEED_TAG_PREFIX.length());
                                ((RadioButton) prev).setText(raw);
                            }
                        }
                    }
                } catch (Throwable ignored) {}
                return false;
            }

            double spd = Double.parseDouble(((String) tag).substring(EXTRA_SPEED_TAG_PREFIX.length()));
            Field fOuter = listenerObj.getClass().getDeclaredField("this$0");
            fOuter.setAccessible(true);
            Object rateView = fOuter.get(listenerObj);
            if (rateView == null) return true;

            Object controller = getFieldRecursive(rateView, "mController");
            if (controller == null) return true;

            Field fCur = rateView.getClass().getDeclaredField("mCurrentSpeed");
            fCur.setAccessible(true);
            Object prevObj = fCur.get(rateView);
            if (prevObj instanceof RadioButton && prevObj != v) {
                RadioButton prev = (RadioButton) prevObj;
                Context ctx = group.getContext();
                int rippleId = ctx.getResources().getIdentifier("media_ripple_effect_white", "drawable", ctx.getPackageName());
                if (rippleId != 0) {
                    prev.setBackground(ctx.getDrawable(rippleId));
                } else {
                    prev.setBackground(null);
                }
                prev.setTypeface(Typeface.DEFAULT);
                CharSequence pt = prev.getText();
                if (pt != null) {
                    String s = pt.toString();
                    if (s.endsWith("x")) {
                        prev.setText(s.substring(0, s.length() - 1));
                    }
                }
            }

            RadioButton rb = (RadioButton) v;
            fCur.set(rateView, rb);
            controller.getClass().getMethod("setPlaybackRate", double.class).invoke(controller, spd);
            rateView.getClass().getMethod("highlightSelectedSpeedButton", RadioButton.class).invoke(rateView, rb);
            return true;
        } catch (Throwable ignored) {
            return true;
        }
    }

    // -------------------------------------------------------------------------
    // 4. Configurable Double-Tap Seek Step (Settings Dialog + Fullscreen Menu)
    // -------------------------------------------------------------------------
    private static volatile int sCachedSeekSec = -1;

    public static int getDoubleTapSeekSec(Context ctx) {
        int cached = sCachedSeekSec;
        if (cached == 5 || cached == 10 || cached == 15 || cached == 30) {
            return cached;
        }
        Context c = (ctx != null) ? ctx : SBrowserXPrefs.getAppContext();
        int sec = (c != null) ? SBrowserXPrefs.getVaDoubleTapSeekSec(c) : 10;
        if (sec != 5 && sec != 10 && sec != 15 && sec != 30) sec = 10;
        sCachedSeekSec = sec;
        return sec;
    }

    public static int getDoubleTapSeekMs() {
        try {
            return getDoubleTapSeekSec(null) * 1000;
        } catch (Throwable ignored) {
            return 10000;
        }
    }

    public static int adjustSeekStepMs(int originalMs) {
        try {
            int ms = getDoubleTapSeekMs();
            return (originalMs < 0) ? -ms : ms;
        } catch (Throwable ignored) {
            return originalMs;
        }
    }

    public static void updateDoubleTapSeekLabel(Object animView) {
        if (!(animView instanceof View)) return;
        try {
            Context ctx = ((View) animView).getContext();
            if (ctx == null) return;
            int sec = getDoubleTapSeekSec(ctx);
            if (sec < 3 || sec > 60) sec = 10;

            Resources res = ctx.getResources();
            int pluralsId = res.getIdentifier("media_player_seek_sec", "plurals", ctx.getPackageName());
            String text = (pluralsId != 0)
                    ? res.getQuantityString(pluralsId, sec, sec)
                    : (sec + "s");

            Field fBwd = animView.getClass().getDeclaredField("mBwdText");
            fBwd.setAccessible(true);
            Object bwd = fBwd.get(animView);
            if (bwd instanceof TextView) ((TextView) bwd).setText(text);

            Field fFwd = animView.getClass().getDeclaredField("mFwdText");
            fFwd.setAccessible(true);
            Object fwd = fFwd.get(animView);
            if (fwd instanceof TextView) ((TextView) fwd).setText(text);
        } catch (Throwable ignored) {}
    }

    public static void showDoubleTapStepDialog(final Context ctx, final Runnable onChanged) {
        if (ctx == null) return;
        try {
            int current = getDoubleTapSeekSec(ctx);
            int checkedIdx = 1;
            CharSequence[] labels = new CharSequence[SEEK_STEPS.length];
            for (int i = 0; i < SEEK_STEPS.length; i++) {
                labels[i] = SEEK_STEPS[i] + " " + SBrowserXVideoLocales.get(SBrowserXVideoLocales.SEC_UNIT);
                if (SEEK_STEPS[i] == current) checkedIdx = i;
            }
            AlertDialog.Builder b = new AlertDialog.Builder(ctx);
            b.setTitle(SBrowserXVideoLocales.get(SBrowserXVideoLocales.DTAP_TITLE));
            b.setSingleChoiceItems(labels, checkedIdx, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (which >= 0 && which < SEEK_STEPS.length) {
                        sCachedSeekSec = SEEK_STEPS[which];
                        SBrowserXPrefs.setVaDoubleTapSeekSec(ctx, SEEK_STEPS[which]);
                        if (onChanged != null) onChanged.run();
                    }
                    dialog.dismiss();
                }
            });
            b.setNegativeButton(SBrowserXVideoLocales.get(SBrowserXVideoLocales.BTN_CANCEL), null);
            b.show();
        } catch (Throwable ignored) {}
    }

    private static void upsertMenuItem(Menu menu, int id, int order, String title) {
        MenuItem existing = menu.findItem(id);
        if (existing != null) {
            existing.setTitle(title);
            existing.setVisible(true);
        } else {
            menu.add(Menu.NONE, id, order, title);
        }
    }

    public static void injectFullscreenMoreMenuItems(Object moreMenuObj) {
        if (moreMenuObj == null) return;
        try {
            Object ctrlObj = getFieldRecursive(moreMenuObj, "mController");
            if (ctrlObj != null) syncActiveController(ctrlObj);
            Field fPopup = moreMenuObj.getClass().getDeclaredField("mMoreMenu");
            fPopup.setAccessible(true);
            Object popupObj = fPopup.get(moreMenuObj);
            if (!(popupObj instanceof PopupMenu)) return;
            Menu menu = ((PopupMenu) popupObj).getMenu();
            if (menu == null) return;

            Context ctx = SBrowserXPrefs.getAppContext();
            int sec = getDoubleTapSeekSec(ctx);

            upsertMenuItem(menu, MENU_ID_DOWNLOAD_VIDEO, 100,
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.MENU_DOWNLOAD));
            upsertMenuItem(menu, MENU_ID_EXTERNAL_PLAYER, 101,
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.MENU_EXT_PLAYER));
            upsertMenuItem(menu, MENU_ID_CAPTURE_FRAME, 102,
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.MENU_CAPTURE));
            upsertMenuItem(menu, MENU_ID_LOOP_VIDEO, 103,
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.MENU_LOOP_PREFIX)
                            + SBrowserXVideoLocales.get(sLoopEnabled ? SBrowserXVideoLocales.STATE_ON : SBrowserXVideoLocales.STATE_OFF));

            String sleepLabel;
            long remMs = sSleepDeadlineMs - System.currentTimeMillis();
            if (sSleepAtVideoEnd) {
                sleepLabel = SBrowserXVideoLocales.get(SBrowserXVideoLocales.MENU_SLEEP_PREFIX)
                        + SBrowserXVideoLocales.get(SBrowserXVideoLocales.SLEEP_END_LABEL);
            } else if (sSleepDeadlineMs > 0 && remMs > 0) {
                long remMin = Math.max(1L, (remMs + 59999L) / 60000L);
                sleepLabel = SBrowserXVideoLocales.get(SBrowserXVideoLocales.MENU_SLEEP_PREFIX)
                        + remMin + " " + SBrowserXVideoLocales.get(SBrowserXVideoLocales.MIN_UNIT);
            } else {
                sleepLabel = SBrowserXVideoLocales.get(SBrowserXVideoLocales.MENU_SLEEP_PREFIX)
                        + SBrowserXVideoLocales.get(SBrowserXVideoLocales.STATE_OFF);
            }
            upsertMenuItem(menu, MENU_ID_SLEEP_TIMER, 104, sleepLabel);
            upsertMenuItem(menu, MENU_ID_DOUBLE_TAP_STEP, 105,
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.MENU_DTAP_PREFIX)
                            + sec + " " + SBrowserXVideoLocales.get(SBrowserXVideoLocales.SEC_SHORT));
        } catch (Throwable ignored) {}
    }

    public static boolean handleFullscreenMoreMenuClick(Object moreMenuObj, MenuItem item) {
        if (moreMenuObj == null || item == null) return false;
        int id = item.getItemId();
        if (id != MENU_ID_DOUBLE_TAP_STEP && id != MENU_ID_DOWNLOAD_VIDEO && id != MENU_ID_EXTERNAL_PLAYER
                && id != MENU_ID_CAPTURE_FRAME && id != MENU_ID_LOOP_VIDEO && id != MENU_ID_SLEEP_TIMER) {
            return false;
        }
        try {
            Object controller = getFieldRecursive(moreMenuObj, "mController");
            Activity act = (controller != null)
                    ? (Activity) controller.getClass().getMethod("getActivity").invoke(controller)
                    : null;
            if (act == null || act.isFinishing()) return true;

            if (id == MENU_ID_DOUBLE_TAP_STEP) {
                showDoubleTapStepDialog(act, null);
                return true;
            }
            if (id == MENU_ID_DOWNLOAD_VIDEO) {
                handleDownloadVideo(act, controller);
                return true;
            }
            if (id == MENU_ID_EXTERNAL_PLAYER) {
                handleOpenExternalPlayer(act, controller);
                return true;
            }
            if (id == MENU_ID_CAPTURE_FRAME) {
                handleCaptureFrame(act, controller);
                return true;
            }
            if (id == MENU_ID_LOOP_VIDEO) {
                sLoopEnabled = !sLoopEnabled;
                if (controller != null) sLoopVideoKey = buildVideoSessionKey(controller);
                if (sLoopEnabled) { sSleepAtVideoEnd = false; stopSleepEndWatcher(); ensureLoopWatcher(); } else { stopLoopWatcher(); }
                refreshDynamicButtons();
                Toast.makeText(act,
                        SBrowserXVideoLocales.get(sLoopEnabled ? SBrowserXVideoLocales.TOAST_LOOP_ON : SBrowserXVideoLocales.TOAST_LOOP_OFF),
                        Toast.LENGTH_SHORT).show();
                return true;
            }
            if (id == MENU_ID_SLEEP_TIMER) {
                showSleepTimerDialog(act, controller);
                return true;
            }
        } catch (Throwable ignored) {}
        return true;
    }

    // -------------------------------------------------------------------------
    // 5. Phase 2: Top Contrast Scrim, Download, External Player, Capture, Loop, Sleep Timer
    // -------------------------------------------------------------------------
    public static void applyTopScrimGradient(Object topViewObj) {
        if (topViewObj == null) return;
        try {
            Object layoutObj = getFieldRecursive(topViewObj, "mTopLayout");
            if (layoutObj instanceof View) {
                View topView = (View) layoutObj;
                ViewGroup.LayoutParams lp = topView.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                    if (mlp.topMargin > 0) {
                        topView.setPadding(
                                topView.getPaddingLeft(),
                                topView.getPaddingTop() + mlp.topMargin,
                                topView.getPaddingRight(),
                                topView.getPaddingBottom()
                        );
                        mlp.topMargin = 0;
                        topView.setLayoutParams(mlp);
                    }
                }
                GradientDrawable scrim = new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{0xB8000000, 0x58000000, 0x00000000}
                );
                topView.setBackground(scrim);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean onUpdateTopViewBg(Object topViewObj, boolean shouldHide) {
        if (shouldHide || topViewObj == null) return false;
        applyTopScrimGradient(topViewObj);
        return true;
    }

    private static final String BOTTOM_OVERLAY_TAG = "sbx_va_bottom_overlay";
    private static final String BOTTOM_BAR_TAG = "sbx_va_bottom_bar";

    private static android.graphics.Paint createOneUiStrokePaint(float density, int color) {
        android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(android.graphics.Paint.Style.STROKE);
        p.setStrokeWidth(1.85f * density);
        p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
        return p;
    }

    private static Bitmap buildOneUiDownloadIcon(float density) {
        int size = Math.max(48, Math.round(24f * density));
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        android.graphics.Paint p = createOneUiStrokePaint(density, Color.WHITE);

        float cx = size * 0.5f;
        float topY = size * 0.16f;
        float tipY = size * 0.62f;
        float arm = size * 0.20f;
        c.drawLine(cx, topY, cx, tipY, p);
        c.drawLine(cx - arm, tipY - arm, cx, tipY, p);
        c.drawLine(cx + arm, tipY - arm, cx, tipY, p);

        float trayL = size * 0.18f;
        float trayR = size * 0.82f;
        float trayTop = size * 0.65f;
        float trayBot = size * 0.83f;
        android.graphics.Path tray = new android.graphics.Path();
        tray.moveTo(trayL, trayTop);
        tray.lineTo(trayL, trayBot);
        tray.lineTo(trayR, trayBot);
        tray.lineTo(trayR, trayTop);
        c.drawPath(tray, p);
        return bmp;
    }

    private static Bitmap buildOneUiCaptureIcon(float density) {
        int size = Math.max(48, Math.round(24f * density));
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        android.graphics.Paint p = createOneUiStrokePaint(density, Color.WHITE);

        // Camera body with top bump
        android.graphics.RectF body = new android.graphics.RectF(
                size * 0.14f, size * 0.28f, size * 0.86f, size * 0.80f);
        float r = size * 0.10f;
        c.drawRoundRect(body, r, r, p);

        // Top viewfinder trapezoid
        android.graphics.Path top = new android.graphics.Path();
        top.moveTo(size * 0.34f, size * 0.28f);
        top.lineTo(size * 0.40f, size * 0.18f);
        top.lineTo(size * 0.60f, size * 0.18f);
        top.lineTo(size * 0.66f, size * 0.28f);
        c.drawPath(top, p);

        // Center lens circle
        c.drawCircle(size * 0.50f, size * 0.54f, size * 0.14f, p);
        return bmp;
    }

    private static Bitmap buildOneUiLoopIcon(float density, boolean active) {
        int size = Math.max(48, Math.round(24f * density));
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        int color = Color.WHITE;
        android.graphics.Paint p = createOneUiStrokePaint(density, color);
        if (active) {
            p.setStrokeWidth(2.0f * density);
        }

        // Top rounded loop path (left -> right with arrow)
        float l = size * 0.18f;
        float r = size * 0.82f;
        float t = size * 0.26f;
        float b = size * 0.74f;
        float cr = size * 0.14f;

        android.graphics.Path topArc = new android.graphics.Path();
        topArc.moveTo(l, size * 0.46f);
        topArc.lineTo(l, t + cr);
        topArc.quadTo(l, t, l + cr, t);
        topArc.lineTo(r - size * 0.06f, t);
        c.drawPath(topArc, p);

        // Top-right arrowhead
        float arr = size * 0.12f;
        float tipR = r - size * 0.04f;
        c.drawLine(tipR - arr, t - arr * 0.85f, tipR, t, p);
        c.drawLine(tipR - arr, t + arr * 0.85f, tipR, t, p);

        // Bottom rounded loop path (right -> left with arrow)
        android.graphics.Path botArc = new android.graphics.Path();
        botArc.moveTo(r, size * 0.54f);
        botArc.lineTo(r, b - cr);
        botArc.quadTo(r, b, r - cr, b);
        botArc.lineTo(l + size * 0.06f, b);
        c.drawPath(botArc, p);

        // Bottom-left arrowhead
        float tipL = l + size * 0.04f;
        c.drawLine(tipL + arr, b - arr * 0.85f, tipL, b, p);
        c.drawLine(tipL + arr, b + arr * 0.85f, tipL, b, p);

        // When active, draw crisp "1" indicator right in the center
        if (active) {
            android.graphics.Paint tp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            tp.setColor(Color.WHITE);
            tp.setTypeface(Typeface.DEFAULT_BOLD);
            tp.setTextAlign(android.graphics.Paint.Align.CENTER);
            tp.setTextSize(size * 0.34f);
            android.graphics.Paint.FontMetrics fm = tp.getFontMetrics();
            float textY = size * 0.50f - (fm.ascent + fm.descent) * 0.5f;
            c.drawText("1", size * 0.50f, textY, tp);
        }
        return bmp;
    }

    private static Bitmap buildOneUiSleepIcon(float density, int color) {
        int size = Math.max(48, Math.round(24f * density));
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        android.graphics.Paint p = createOneUiStrokePaint(density, color);

        // Clock face
        float cx = size * 0.50f;
        float cy = size * 0.54f;
        float rad = size * 0.30f;
        c.drawCircle(cx, cy, rad, p);

        // Top alarm bells / crown
        c.drawLine(size * 0.22f, size * 0.26f, size * 0.32f, size * 0.18f, p);
        c.drawLine(size * 0.78f, size * 0.26f, size * 0.68f, size * 0.18f, p);

        // Clock hands (12 -> center -> 4)
        c.drawLine(cx, cy - rad * 0.55f, cx, cy, p);
        c.drawLine(cx, cy, cx + rad * 0.45f, cy + rad * 0.25f, p);
        return bmp;
    }

    private static GradientDrawable buildActivePillBg(float density, float radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(0xE60381FE);
        gd.setCornerRadius(radiusDp * density);
        return gd;
    }

    private static void applyRippleBg(View v, Context ctx) {
        int rippleId = ctx.getResources().getIdentifier("media_ripple_effect_white", "drawable", ctx.getPackageName());
        if (rippleId != 0) {
            v.setBackground(ctx.getDrawable(rippleId));
        } else {
            v.setBackground(null);
        }
    }

    private static void scheduleSleepTick() {
        if (sSleepTickRunnable != null) {
            sMainHandler.removeCallbacks(sSleepTickRunnable);
            sSleepTickRunnable = null;
        }
        if (sSleepDeadlineMs <= System.currentTimeMillis()) return;
        sSleepTickRunnable = new Runnable() {
            @Override
            public void run() {
                refreshDynamicButtons();
                if (sSleepDeadlineMs > System.currentTimeMillis()) {
                    sMainHandler.postDelayed(this, 15000L);
                } else {
                    sSleepTickRunnable = null;
                }
            }
        };
        sMainHandler.postDelayed(sSleepTickRunnable, 15000L);
    }

    private static int getStockButtonSize(Context ctx) {
        float d = ctx.getResources().getDisplayMetrics().density;
        int id = ctx.getResources().getIdentifier(
                "media_player_bottom_controller_sub_button_size", "dimen", ctx.getPackageName());
        if (id != 0) {
            try {
                int px = ctx.getResources().getDimensionPixelSize(id);
                if (px > 0) return px;
            } catch (Throwable ignored) {}
        }
        return Math.round(24f * d);
    }

    private static int getStockButtonGap(Context ctx) {
        float d = ctx.getResources().getDisplayMetrics().density;
        int id = ctx.getResources().getIdentifier(
                "media_player_feature_button_margin_end", "dimen", ctx.getPackageName());
        if (id != 0) {
            try {
                int px = ctx.getResources().getDimensionPixelSize(id);
                if (px > 0) return px;
            } catch (Throwable ignored) {}
        }
        return Math.round(22f * d);
    }

    private static String buildVideoSessionKey(Object controllerObj) {
        if (controllerObj == null) return "";
        try {
            Object info = getMediaInfoFromController(controllerObj);
            String videoUrl = safeStr(info, "getVideoUrl");
            String pageUrl = safeStr(info, "getPageUrl");
            if (pageUrl.isEmpty()) pageUrl = safeStr(controllerObj, "getPageUrl");
            String title = safeStr(info, "getTitle");
            String base = !videoUrl.isEmpty() ? videoUrl : pageUrl;
            if (base.isEmpty() && title.isEmpty()) return "";
            return base + "|" + title;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void syncActiveController(Object controllerObj) {
        if (controllerObj == null) return;
        // Keep Sleep Timer global across videos (like YouTube/Spotify): always point to current active controller
        sSleepControllerRef = new WeakReference<>(controllerObj);
        // Reset per-video Loop when user switches to a different video URL/title (preserve across rotation of same video)
        String key = buildVideoSessionKey(controllerObj);
        if (!key.isEmpty()) {
            if (!sLoopVideoKey.isEmpty() && !sLoopVideoKey.equals(key)) {
                if (sLoopEnabled) {
                    sLoopEnabled = false;
                    stopLoopWatcher();
                }
            }
            sLoopVideoKey = key;
        }
    }

    private static void refreshDynamicButtons() {
        try {
            // 1. Loop button
            android.widget.ImageView loopBtn = sLoopBtnRef.get();
            if (loopBtn != null && loopBtn.getContext() != null) {
                Context ctx = loopBtn.getContext();
                float d = ctx.getResources().getDisplayMetrics().density;
                int stockSize = getStockButtonSize(ctx);
                int stockGap = getStockButtonGap(ctx);
                loopBtn.setImageBitmap(buildOneUiLoopIcon(d, sLoopEnabled));
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) loopBtn.getLayoutParams();
                if (sLoopEnabled) {
                    loopBtn.setBackground(buildActivePillBg(d, 12f));
                    int pad = Math.round(2f * d);
                    loopBtn.setPadding(pad, pad, pad, pad);
                    lp.width = stockSize + Math.round(4f * d);
                    lp.height = stockSize;
                } else {
                    applyRippleBg(loopBtn, ctx);
                    loopBtn.setPadding(0, 0, 0, 0);
                    lp.width = stockSize;
                    lp.height = stockSize;
                }
                lp.setMarginEnd(stockGap);
                loopBtn.setLayoutParams(lp);
            }

            // 2. Sleep timer button (dynamic pill with remaining minutes inside, preserving exact stock gap)
            LinearLayout sleepBtn = sSleepBtnRef.get();
            android.widget.ImageView sleepIcon = sSleepIconRef.get();
            TextView sleepText = sSleepTextRef.get();
            if (sleepBtn != null && sleepIcon != null && sleepText != null && sleepBtn.getContext() != null) {
                Context ctx = sleepBtn.getContext();
                float d = ctx.getResources().getDisplayMetrics().density;
                int stockSize = getStockButtonSize(ctx);
                int stockGap = getStockButtonGap(ctx);
                boolean isRu = "ru".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage());
                long remMs = sSleepDeadlineMs - System.currentTimeMillis();
                boolean active = sSleepAtVideoEnd || (sSleepDeadlineMs > 0L && remMs > 0L);

                LinearLayout.LayoutParams btnLp = (LinearLayout.LayoutParams) sleepBtn.getLayoutParams();
                if (active) {
                    String badgeTxt = sSleepAtVideoEnd
                            ? SBrowserXVideoLocales.get(SBrowserXVideoLocales.SLEEP_END_BADGE)
                            : (Math.max(1L, (remMs + 59999L) / 60000L) + SBrowserXVideoLocales.get(SBrowserXVideoLocales.MIN_SHORT));
                    sleepBtn.setBackground(buildActivePillBg(d, 12f));
                    int padH = Math.round(7f * d);
                    sleepBtn.setPadding(padH, 0, padH, 0);
                    btnLp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                    btnLp.height = stockSize;

                    LinearLayout.LayoutParams iconLp = (LinearLayout.LayoutParams) sleepIcon.getLayoutParams();
                    int smallIcon = Math.round(14f * d);
                    iconLp.width = smallIcon;
                    iconLp.height = smallIcon;
                    iconLp.setMarginEnd(Math.round(3f * d));
                    sleepIcon.setLayoutParams(iconLp);
                    sleepIcon.setPadding(0, 0, 0, 0);
                    sleepIcon.setImageBitmap(buildOneUiSleepIcon(d, Color.WHITE));

                    sleepText.setText(badgeTxt);
                    sleepText.setVisibility(View.VISIBLE);
                } else {
                    applyRippleBg(sleepBtn, ctx);
                    sleepBtn.setPadding(0, 0, 0, 0);
                    btnLp.width = stockSize;
                    btnLp.height = stockSize;

                    LinearLayout.LayoutParams iconLp = (LinearLayout.LayoutParams) sleepIcon.getLayoutParams();
                    iconLp.width = stockSize;
                    iconLp.height = stockSize;
                    iconLp.setMarginEnd(0);
                    sleepIcon.setLayoutParams(iconLp);
                    sleepIcon.setPadding(0, 0, 0, 0);
                    sleepIcon.setImageBitmap(buildOneUiSleepIcon(d, Color.WHITE));

                    sleepText.setVisibility(View.GONE);
                }
                btnLp.setMarginEnd(stockGap);
                sleepBtn.setLayoutParams(btnLp);
            }

            LinearLayout bar = sBottomBarRef.get();
            if (bar != null) {
                bar.requestLayout();
            }
        } catch (Throwable ignored) {}
    }

    private static void positionBottomBar(ViewGroup bottomLayout, LinearLayout bar, View stretchBtn, View lockBtn) {
        if (bottomLayout == null || bar == null) return;
        try {
            Context ctx = bottomLayout.getContext();
            if (ctx == null) return;
            int orientation = ctx.getResources().getConfiguration().orientation;
            if (orientation != android.content.res.Configuration.ORIENTATION_LANDSCAPE) {
                bar.setVisibility(View.GONE);
                return;
            }
            bar.setVisibility(View.VISIBLE);

            if (!(bar.getParent() instanceof View)) return;
            View overlay = (View) bar.getParent();
            int overlayW = overlay.getWidth();
            int overlayH = overlay.getHeight();
            if (overlayW <= 0 || overlayH <= 0) return;

            int stockSize = getStockButtonSize(ctx);
            int stockGap = getStockButtonGap(ctx);

            // Find the leftmost visible stock button on the bottom-right row
            int anchorLeft = Integer.MAX_VALUE;
            View anchorView = null;
            String[] stockIds = {
                    "media_player_feature_stretch_button",
                    "media_player_feature_popup_button",
                    "media_player_play_speed_text",
                    "media_player_feature_rotate_button",
                    "media_player_feature_lock_button"
            };
            String pkg = ctx.getPackageName();
            for (String name : stockIds) {
                int resId = ctx.getResources().getIdentifier(name, "id", pkg);
                if (resId == 0) continue;
                View v = bottomLayout.findViewById(resId);
                if (v != null && v.getVisibility() == View.VISIBLE && v.getWidth() > 0 && v.getLeft() > 0) {
                    if (v.getLeft() < anchorLeft) {
                        anchorLeft = v.getLeft();
                        anchorView = v;
                    }
                }
            }
            if (anchorView == null && stretchBtn != null && stretchBtn.getVisibility() == View.VISIBLE && stretchBtn.getLeft() > 0) {
                anchorLeft = stretchBtn.getLeft();
                anchorView = stretchBtn;
            }
            if (anchorView == null && lockBtn != null && lockBtn.getLeft() > 0) {
                anchorLeft = lockBtn.getLeft();
                anchorView = lockBtn;
            }

            if (anchorView != null) {
                // Exact horizontal gap equal to stock media_player_feature_button_margin_end (22dp)
                int rightMargin = Math.max(0, (overlay.getRight() - anchorLeft) + stockGap);

                // Exact vertical center alignment in overlay coordinates (avoids double paddingBottom!)
                int barH = bar.getHeight() > 0 ? bar.getHeight() : stockSize;
                int anchorCenterInOverlay = (anchorView.getTop() - overlay.getTop()) + (anchorView.getHeight() / 2);
                int topMargin = Math.max(0, anchorCenterInOverlay - (barH / 2));

                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) bar.getLayoutParams();
                if (lp.rightMargin != rightMargin || lp.topMargin != topMargin || lp.bottomMargin != 0) {
                    lp.rightMargin = rightMargin;
                    lp.topMargin = topMargin;
                    lp.bottomMargin = 0;
                    bar.setLayoutParams(lp);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void syncBottomFeatureBar(final Object featureViewObj) {
        if (featureViewObj == null) return;
        try {
            Object bottomObj = getFieldRecursive(featureViewObj, "mBottomLayout");
            Object stretchObj = getFieldRecursive(featureViewObj, "mStretchButton");
            Object lockObj = getFieldRecursive(featureViewObj, "mLockButton");
            Object controllerObj = getFieldRecursive(featureViewObj, "mController");
            if (!(bottomObj instanceof ViewGroup) || controllerObj == null) return;

            syncActiveController(controllerObj);

            final ViewGroup bottomLayout = (ViewGroup) bottomObj;
            bottomLayout.setClipChildren(false);
            bottomLayout.setClipToPadding(false);
            final View stretchBtn = (stretchObj instanceof View) ? (View) stretchObj : null;
            final View lockBtn = (lockObj instanceof View) ? (View) lockObj : null;
            final Context ctx = bottomLayout.getContext();
            if (ctx == null) return;

            View existingOverlay = bottomLayout.findViewWithTag(BOTTOM_OVERLAY_TAG);
            LinearLayout bar;
            if (existingOverlay instanceof FrameLayout) {
                View b = existingOverlay.findViewWithTag(BOTTOM_BAR_TAG);
                if (b instanceof LinearLayout) {
                    bar = (LinearLayout) b;
                    sBottomBarRef = new WeakReference<>(bar);
                    refreshDynamicButtons();
                    positionBottomBar(bottomLayout, bar, stretchBtn, lockBtn);
                    final LinearLayout fBar = bar;
                    bottomLayout.post(new Runnable() {
                        @Override
                        public void run() {
                            positionBottomBar(bottomLayout, fBar, stretchBtn, lockBtn);
                        }
                    });
                    return;
                }
            }

            float d = ctx.getResources().getDisplayMetrics().density;
            int stockSize = getStockButtonSize(ctx);
            int stockGap = getStockButtonGap(ctx);
            boolean isRu = "ru".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage());

            FrameLayout overlay = new FrameLayout(ctx);
            overlay.setTag(BOTTOM_OVERLAY_TAG);
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setClipChildren(false);
            overlay.setClipToPadding(false);

            bar = new LinearLayout(ctx);
            bar.setTag(BOTTOM_BAR_TAG);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setClipChildren(false);
            bar.setClipToPadding(false);

            final Object fCtrl = controllerObj;

            // 1. Capture frame button
            android.widget.ImageView captureBtn = new android.widget.ImageView(ctx);
            captureBtn.setImageBitmap(buildOneUiCaptureIcon(d));
            captureBtn.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
            captureBtn.setClickable(true);
            captureBtn.setFocusable(true);
            captureBtn.setContentDescription(isRu ? "Скриншот кадра" : "Capture frame");
            applyRippleBg(captureBtn, ctx);
            captureBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Activity act = (Activity) fCtrl.getClass().getMethod("getActivity").invoke(fCtrl);
                        if (act != null && !act.isFinishing()) {
                            handleCaptureFrame(act, fCtrl);
                        }
                    } catch (Throwable ignored) {}
                }
            });
            LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(stockSize, stockSize);
            capLp.setMarginEnd(stockGap);
            bar.addView(captureBtn, capLp);

            // 2. Loop video button (dynamic active state)
            android.widget.ImageView loopBtn = new android.widget.ImageView(ctx);
            loopBtn.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
            loopBtn.setClickable(true);
            loopBtn.setFocusable(true);
            loopBtn.setContentDescription(isRu ? "Повтор видео" : "Loop video");
            loopBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    sLoopEnabled = !sLoopEnabled;
                    sLoopVideoKey = buildVideoSessionKey(fCtrl);
                    if (sLoopEnabled) { sSleepAtVideoEnd = false; stopSleepEndWatcher(); ensureLoopWatcher(); } else { stopLoopWatcher(); }
                    refreshDynamicButtons();
                    try {
                        Activity act = (Activity) fCtrl.getClass().getMethod("getActivity").invoke(fCtrl);
                        if (act != null && !act.isFinishing()) {
                            Toast.makeText(act,
                                    SBrowserXVideoLocales.get(sLoopEnabled ? SBrowserXVideoLocales.TOAST_LOOP_ON : SBrowserXVideoLocales.TOAST_LOOP_OFF),
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {}
                }
            });
            LinearLayout.LayoutParams loopLp = new LinearLayout.LayoutParams(stockSize, stockSize);
            loopLp.setMarginEnd(stockGap);
            bar.addView(loopBtn, loopLp);
            sLoopBtnRef = new WeakReference<>(loopBtn);

            // 3. Sleep timer button (dynamic pill with remaining minutes inside when active)
            LinearLayout sleepBtn = new LinearLayout(ctx);
            sleepBtn.setOrientation(LinearLayout.HORIZONTAL);
            sleepBtn.setGravity(Gravity.CENTER);
            sleepBtn.setClickable(true);
            sleepBtn.setFocusable(true);
            sleepBtn.setContentDescription(isRu ? "Таймер сна" : "Sleep timer");

            android.widget.ImageView sleepIcon = new android.widget.ImageView(ctx);
            sleepIcon.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
            sleepBtn.addView(sleepIcon, new LinearLayout.LayoutParams(stockSize, stockSize));

            TextView sleepText = new TextView(ctx);
            sleepText.setTextColor(Color.WHITE);
            sleepText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            sleepText.setTypeface(Typeface.DEFAULT_BOLD);
            sleepText.setSingleLine(true);
            sleepText.setVisibility(View.GONE);
            sleepBtn.addView(sleepText, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            sleepBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Activity act = (Activity) fCtrl.getClass().getMethod("getActivity").invoke(fCtrl);
                        if (act != null && !act.isFinishing()) {
                            showSleepTimerDialog(act, fCtrl);
                        }
                    } catch (Throwable ignored) {}
                }
            });
            LinearLayout.LayoutParams sleepLp = new LinearLayout.LayoutParams(stockSize, stockSize);
            sleepLp.setMarginEnd(stockGap);
            bar.addView(sleepBtn, sleepLp);
            sSleepBtnRef = new WeakReference<>(sleepBtn);
            sSleepIconRef = new WeakReference<>(sleepIcon);
            sSleepTextRef = new WeakReference<>(sleepText);

            // 5. Download video button
            android.widget.ImageView dlBtn = new android.widget.ImageView(ctx);
            dlBtn.setImageBitmap(buildOneUiDownloadIcon(d));
            dlBtn.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
            dlBtn.setClickable(true);
            dlBtn.setFocusable(true);
            dlBtn.setContentDescription(isRu ? "Скачать видео" : "Download video");
            applyRippleBg(dlBtn, ctx);
            dlBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Activity act = (Activity) fCtrl.getClass().getMethod("getActivity").invoke(fCtrl);
                        if (act != null && !act.isFinishing()) {
                            handleDownloadVideo(act, fCtrl);
                        }
                    } catch (Throwable ignored) {}
                }
            });
            LinearLayout.LayoutParams dlLp = new LinearLayout.LayoutParams(stockSize, stockSize);
            bar.addView(dlBtn, dlLp);

            FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
            overlay.addView(bar, barLp);

            bottomLayout.addView(overlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            sBottomBarRef = new WeakReference<>(bar);
            refreshDynamicButtons();

            final LinearLayout fBar = bar;
            bottomLayout.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                    positionBottomBar(bottomLayout, fBar, stretchBtn, lockBtn);
                }
            });
            fBar.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                    if ((b - t) != (ob - ot)) {
                        positionBottomBar(bottomLayout, fBar, stretchBtn, lockBtn);
                    }
                }
            });
            bottomLayout.post(new Runnable() {
                @Override
                public void run() {
                    positionBottomBar(bottomLayout, fBar, stretchBtn, lockBtn);
                }
            });
        } catch (Throwable ignored) {}
    }

    private static void stopLoopWatcher() {
        if (sLoopWatchRunnable != null) {
            sMainHandler.removeCallbacks(sLoopWatchRunnable);
            sLoopWatchRunnable = null;
        }
    }

    private static void ensureLoopWatcher() {
        stopLoopWatcher();
        if (!sLoopEnabled) return;
        sLoopWatchRunnable = new Runnable() {
            @Override
            public void run() {
                if (!sLoopEnabled) {
                    sLoopWatchRunnable = null;
                    return;
                }
                try {
                    Object ctrl = sSleepControllerRef.get();
                    if (ctrl != null) {
                        boolean playing = Boolean.TRUE.equals(ctrl.getClass().getMethod("isPlaying").invoke(ctrl));
                        if (playing) {
                            int pos = (Integer) ctrl.getClass().getMethod("getCurrentPosition").invoke(ctrl);
                            int dur = (Integer) ctrl.getClass().getMethod("getDuration").invoke(ctrl);
                            // Jump back to 0 slightly before natural end so YouTube JS never fires 'ended' / exitFullscreen
                            if (dur > 2000 && pos >= dur - 450) {
                                long now = System.currentTimeMillis();
                                if (now - sLastLoopRestartMs >= 1000L) {
                                    sLastLoopRestartMs = now;
                                    ctrl.getClass().getMethod("seekTo", int.class).invoke(ctrl, 0);
                                    ctrl.getClass().getMethod("startVideo").invoke(ctrl);
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {}
                if (sLoopEnabled) {
                    sMainHandler.postDelayed(this, 250L);
                } else {
                    sLoopWatchRunnable = null;
                }
            }
        };
        sMainHandler.postDelayed(sLoopWatchRunnable, 250L);
    }

    private static void restartVideoFromStart(final Object controller) {
        if (controller == null) return;
        long now = System.currentTimeMillis();
        if (now - sLastLoopRestartMs < 1200L) return;
        sLastLoopRestartMs = now;
        sMainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!sLoopEnabled) return;
                try {
                    controller.getClass().getMethod("seekTo", int.class).invoke(controller, 0);
                    controller.getClass().getMethod("startVideo").invoke(controller);
                } catch (Throwable ignored) {}
            }
        }, 80L);
    }

    public static boolean handleVideoCompletedForLoop(Object controller) {
        if (!sLoopEnabled || controller == null) return false;
        restartVideoFromStart(controller);
        return true;
    }

    private static void stopSleepEndWatcher() {
        if (sSleepEndWatchRunnable != null) {
            sMainHandler.removeCallbacks(sSleepEndWatchRunnable);
            sSleepEndWatchRunnable = null;
        }
    }

    private static void fireSleepAtVideoEnd(Object controller) {
        if (!sSleepAtVideoEnd) return;
        sSleepAtVideoEnd = false;
        stopSleepEndWatcher();
        refreshDynamicButtons();
        try {
            if (controller != null) {
                controller.getClass().getMethod("togglePlayback", boolean.class).invoke(controller, false);
                Activity a = (Activity) controller.getClass().getMethod("getActivity").invoke(controller);
                if (a != null && !a.isFinishing()) {
                    Toast.makeText(a,
                            SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_SLEEP_END_PAUSED),
                            Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void ensureSleepEndWatcher() {
        stopSleepEndWatcher();
        if (!sSleepAtVideoEnd) return;
        sSleepEndWatchRunnable = new Runnable() {
            @Override
            public void run() {
                if (!sSleepAtVideoEnd) {
                    sSleepEndWatchRunnable = null;
                    return;
                }
                try {
                    Object ctrl = sSleepControllerRef.get();
                    if (ctrl != null) {
                        boolean playing = Boolean.TRUE.equals(ctrl.getClass().getMethod("isPlaying").invoke(ctrl));
                        if (playing) {
                            int pos = (Integer) ctrl.getClass().getMethod("getCurrentPosition").invoke(ctrl);
                            int dur = (Integer) ctrl.getClass().getMethod("getDuration").invoke(ctrl);
                            // Pause right before natural end so YouTube autoplay never jumps to the next video
                            if (dur > 2000 && pos >= dur - 450) {
                                fireSleepAtVideoEnd(ctrl);
                                return;
                            }
                        }
                    }
                } catch (Throwable ignored) {}
                if (sSleepAtVideoEnd) {
                    sMainHandler.postDelayed(this, 250L);
                } else {
                    sSleepEndWatchRunnable = null;
                }
            }
        };
        sMainHandler.postDelayed(sSleepEndWatchRunnable, 250L);
    }

    public static void onVideoPlaybackStateChangedForLoop(Object controller, boolean isPaused) {
        if (!isPaused || controller == null) return;
        try {
            int pos = (Integer) controller.getClass().getMethod("getCurrentPosition").invoke(controller);
            int dur = (Integer) controller.getClass().getMethod("getDuration").invoke(controller);
            if (dur > 1000 && pos >= dur - 1200) {
                if (sSleepAtVideoEnd) {
                    fireSleepAtVideoEnd(controller);
                    return;
                }
                if (sLoopEnabled) {
                    restartVideoFromStart(controller);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static Object getMediaInfoFromController(Object controller) {
        if (controller == null) return null;
        try {
            Object videoView = getFieldRecursive(controller, "mVideoView");
            if (videoView != null) {
                return videoView.getClass().getMethod("getMediaInfo").invoke(videoView);
            }
        } catch (Throwable ignored) {}
        try {
            Object mi = getFieldRecursive(controller, "mMediaInfo");
            if (mi != null) return mi;
        } catch (Throwable ignored) {}
        try {
            return controller.getClass().getMethod("getMediaInfo").invoke(controller);
        } catch (Throwable ignored) {}
        return null;
    }

    private static String safeStr(Object obj, String method) {
        if (obj == null) return "";
        try {
            Object r = obj.getClass().getMethod(method).invoke(obj);
            return (r instanceof String) ? ((String) r).trim() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void handleDownloadVideo(Activity act, Object controller) {
        boolean isRu = "ru".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage());
        try {
            Object info = getMediaInfoFromController(controller);
            String videoUrl = safeStr(info, "getVideoUrl");
            String pageUrl = safeStr(info, "getPageUrl");
            if (pageUrl.isEmpty()) pageUrl = safeStr(controller, "getPageUrl");
            String cookies = safeStr(info, "getCookies");
            String title = safeStr(info, "getTitle");
            boolean isMse = false;
            try {
                if (info != null) isMse = Boolean.TRUE.equals(info.getClass().getMethod("isMSE").invoke(info));
            } catch (Throwable ignored) {}

            boolean hasDirectUrl = !isMse && (videoUrl.startsWith("http://") || videoUrl.startsWith("https://"));
            String targetUrl = hasDirectUrl ? videoUrl : pageUrl;
            if (targetUrl.isEmpty()) {
                Toast.makeText(act, SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_DL_UNAVAILABLE), Toast.LENGTH_SHORT).show();
                return;
            }

            // If user configured an external downloader (1DM / ADM / Seal), send directly there
            if (SBrowserXPrefs.isExternalDownloaderEnabled(act)) {
                String extPkg = SBrowserXPrefs.getExternalDownloaderPackage(act);
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl));
                if (extPkg != null && !extPkg.isEmpty()) intent.setPackage(extPkg);
                if (!cookies.isEmpty()) intent.putExtra("cookie", cookies);
                if (!pageUrl.isEmpty()) intent.putExtra("referer", pageUrl);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try {
                    act.startActivity(intent);
                    return;
                } catch (Throwable ignored) {}
            }

            if (hasDirectUrl) {
                DownloadManager dm = (DownloadManager) act.getSystemService(Context.DOWNLOAD_SERVICE);
                if (dm != null) {
                    DownloadManager.Request req = new DownloadManager.Request(Uri.parse(videoUrl));
                    String safeName = (title.isEmpty() ? "video" : title.replaceAll("[^a-zA-Z0-9а-яА-Я._ -]", "_"));
                    if (safeName.length() > 64) safeName = safeName.substring(0, 64);
                    if (!safeName.toLowerCase(java.util.Locale.ROOT).endsWith(".mp4")
                            && !safeName.toLowerCase(java.util.Locale.ROOT).endsWith(".webm")) {
                        safeName = safeName + ".mp4";
                    }
                    req.setTitle(safeName);
                    req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName);
                    if (!cookies.isEmpty()) req.addRequestHeader("Cookie", cookies);
                    if (!pageUrl.isEmpty()) req.addRequestHeader("Referer", pageUrl);
                    dm.enqueue(req);
                    Toast.makeText(act, SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_DL_STARTED), Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Stream/MSE video without external downloader enabled: show polished One UI dialog
            final String fPageUrl = pageUrl;
            final String fTitle = title;
            final boolean fIsRu = isRu;
            showOneUiActionDialog(
                    act,
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.DLG_STREAM_TITLE),
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.DLG_STREAM_MSG),
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.BTN_COPY),
                    new Runnable() {
                        @Override
                        public void run() {
                            copyTextToClipboard(act, fPageUrl, SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_LINK_COPIED));
                        }
                    },
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.BTN_SHARE),
                    new Runnable() {
                        @Override
                        public void run() {
                            try {
                                Intent share = new Intent(Intent.ACTION_SEND);
                                share.setType("text/plain");
                                share.putExtra(Intent.EXTRA_TEXT, fPageUrl);
                                share.putExtra(Intent.EXTRA_SUBJECT, fTitle);
                                act.startActivity(Intent.createChooser(share,
                                        SBrowserXVideoLocales.get(SBrowserXVideoLocales.CHOOSER_DOWNLOADER)));
                            } catch (Throwable ignored) {}
                        }
                    },
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.BTN_CANCEL)
            );
        } catch (Throwable t) {
            Toast.makeText(act, SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_DL_FAILED), Toast.LENGTH_SHORT).show();
        }
    }

    private static void handleOpenExternalPlayer(Activity act, Object controller) {
        boolean isRu = "ru".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage());
        try {
            Object info = getMediaInfoFromController(controller);
            String videoUrl = safeStr(info, "getVideoUrl");
            String pageUrl = safeStr(info, "getPageUrl");
            if (pageUrl.isEmpty()) pageUrl = safeStr(controller, "getPageUrl");
            String cookies = safeStr(info, "getCookies");
            String title = safeStr(info, "getTitle");
            boolean isMse = false;
            try {
                if (info != null) isMse = Boolean.TRUE.equals(info.getClass().getMethod("isMSE").invoke(info));
            } catch (Throwable ignored) {}

            // Pause browser playback before handing off
            try { controller.getClass().getMethod("togglePlayback", boolean.class).invoke(controller, false); } catch (Throwable ignored) {}

            if (!isMse && (videoUrl.startsWith("http://") || videoUrl.startsWith("https://"))) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.parse(videoUrl), "video/*");
                if (!title.isEmpty()) intent.putExtra("title", title);
                java.util.ArrayList<String> hdrs = new java.util.ArrayList<>();
                if (!pageUrl.isEmpty()) { hdrs.add("Referer"); hdrs.add(pageUrl); }
                if (!cookies.isEmpty()) { hdrs.add("Cookie"); hdrs.add(cookies); }
                if (!hdrs.isEmpty()) {
                    intent.putExtra("headers", hdrs.toArray(new String[0]));
                }
                act.startActivity(Intent.createChooser(intent,
                        SBrowserXVideoLocales.get(SBrowserXVideoLocales.CHOOSER_EXT_PLAYER)));
            } else if (!pageUrl.isEmpty()) {
                final String fPageUrl = pageUrl;
                final boolean fIsRu = isRu;
                showOneUiActionDialog(
                        act,
                        SBrowserXVideoLocales.get(SBrowserXVideoLocales.DLG_EXT_TITLE),
                        SBrowserXVideoLocales.get(SBrowserXVideoLocales.DLG_EXT_MSG),
                        SBrowserXVideoLocales.get(SBrowserXVideoLocales.BTN_COPY),
                        new Runnable() {
                            @Override
                            public void run() {
                                copyTextToClipboard(act, fPageUrl, SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_LINK_COPIED));
                            }
                        },
                        SBrowserXVideoLocales.get(SBrowserXVideoLocales.BTN_OPEN),
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(fPageUrl));
                                    act.startActivity(Intent.createChooser(intent,
                                            SBrowserXVideoLocales.get(SBrowserXVideoLocales.CHOOSER_OTHER_APP)));
                                } catch (Throwable ignored) {}
                            }
                        },
                        SBrowserXVideoLocales.get(SBrowserXVideoLocales.BTN_CANCEL)
                );
            } else {
                Toast.makeText(act, SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_EXT_UNAVAILABLE), Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable t) {
            Toast.makeText(act, SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_EXT_NONE), Toast.LENGTH_SHORT).show();
        }
    }

    private static void handleCaptureFrame(final Activity act, Object controller) {
        final boolean isRu = "ru".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage());
        try {
            java.util.function.Consumer<Bitmap> cb = new java.util.function.Consumer<Bitmap>() {
                @Override
                public void accept(final Bitmap bmp) {
                    if (bmp == null) {
                        sMainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(act, SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_FRAME_FAILED), Toast.LENGTH_SHORT).show();
                            }
                        });
                        return;
                    }
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            final boolean ok = saveBitmapToGallery(act, bmp);
                            sMainHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(act,
                                            SBrowserXVideoLocales.get(ok ? SBrowserXVideoLocales.TOAST_FRAME_SAVED : SBrowserXVideoLocales.TOAST_FRAME_FAILED),
                                            Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    }).start();
                }
            };
            try {
                controller.getClass().getMethod("getVideoCapture", java.util.function.Consumer.class).invoke(controller, cb);
            } catch (Throwable t) {
                Object bmpObj = controller.getClass().getMethod("getVideoCapture").invoke(controller);
                cb.accept(bmpObj instanceof Bitmap ? (Bitmap) bmpObj : null);
            }
        } catch (Throwable t) {
            Toast.makeText(act, SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_FRAME_FAILED), Toast.LENGTH_SHORT).show();
        }
    }

    private static boolean saveBitmapToGallery(Context ctx, Bitmap bmp) {
        try {
            String name = "SBrowserX_Frame_" + System.currentTimeMillis() + ".png";
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            if (Build.VERSION.SDK_INT >= 29) {
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SBrowserX");
                cv.put(MediaStore.Images.Media.IS_PENDING, 1);
            }
            Uri uri = ctx.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) return false;
            try (java.io.OutputStream os = ctx.getContentResolver().openOutputStream(uri)) {
                if (os == null) return false;
                bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
            }
            if (Build.VERSION.SDK_INT >= 29) {
                cv.clear();
                cv.put(MediaStore.Images.Media.IS_PENDING, 0);
                ctx.getContentResolver().update(uri, cv, null, null);
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void copyTextToClipboard(Activity act, String text, String toastMsg) {
        try {
            android.content.ClipboardManager cm =
                    (android.content.ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(android.content.ClipData.newPlainText("video_url", text));
                Toast.makeText(act, toastMsg, Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {}
    }

    private static TextView createOneUiPillButton(
            Context ctx, float d, String text, int fillColor, int borderColor, int textColor) {
        TextView btn = new TextView(ctx);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        btn.setTypeface(Typeface.create("sec-600", Typeface.BOLD));
        btn.setGravity(Gravity.CENTER);
        btn.setMaxLines(1);
        btn.setEllipsize(android.text.TextUtils.TruncateAt.END);
        if (Build.VERSION.SDK_INT >= 26) {
            btn.setAutoSizeTextTypeUniformWithConfiguration(11, 14, 1, TypedValue.COMPLEX_UNIT_SP);
        }
        int padH = Math.round(14f * d);
        int padV = Math.round(11f * d);
        btn.setPadding(padH, padV, padH, padV);
        btn.setClickable(true);
        btn.setFocusable(true);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fillColor);
        bg.setCornerRadius(22f * d);
        if (borderColor != 0) {
            bg.setStroke(Math.max(1, Math.round(1f * d)), borderColor);
        }
        btn.setBackground(bg);
        return btn;
    }

    private static void showOneUiActionDialog(
            final Activity act,
            String title,
            String message,
            String secondaryLabel,
            final Runnable secondaryAction,
            String primaryLabel,
            final Runnable primaryAction,
            String cancelLabel) {
        try {
            final android.app.Dialog dialog = new android.app.Dialog(act);
            dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(
                        new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            }

            float d = act.getResources().getDisplayMetrics().density;
            int nightMode = act.getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            boolean isDark = (nightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES);

            int cardBg = isDark ? 0xFF222328 : 0xFFFCFCFF;
            int cardBorder = isDark ? 0x26FFFFFF : 0x18000000;
            int titleColor = isDark ? 0xFFF5F6FA : 0xFF14161A;
            int msgColor = isDark ? 0xFFC4C8D4 : 0xFF4A4F5C;

            // Emerald tinted pill for "Copy link"
            int copyFill = isDark ? 0x3010B981 : 0x1A059669;
            int copyBorder = isDark ? 0x7A34D399 : 0x55059669;
            int copyText = isDark ? 0xFF34D399 : 0xFF047857;

            // One UI Blue solid pill for primary action ("Send to downloader" / "Open in app")
            int primaryFill = 0xFF0381FE;
            int primaryText = Color.WHITE;

            // Coral-red tinted pill for "Cancel"
            int cancelFill = isDark ? 0x30EF4444 : 0x18DC2626;
            int cancelBorder = isDark ? 0x7AF87171 : 0x55DC2626;
            int cancelText = isDark ? 0xFFF87171 : 0xFFDC2626;

            LinearLayout card = new LinearLayout(act);
            card.setOrientation(LinearLayout.VERTICAL);
            int pad = Math.round(22f * d);
            card.setPadding(pad, pad, pad, pad);

            GradientDrawable cardBgDrawable = new GradientDrawable();
            cardBgDrawable.setColor(cardBg);
            cardBgDrawable.setCornerRadius(26f * d);
            cardBgDrawable.setStroke(Math.max(1, Math.round(1f * d)), cardBorder);
            card.setBackground(cardBgDrawable);

            // Title
            TextView tvTitle = new TextView(act);
            tvTitle.setText(title);
            tvTitle.setTextColor(titleColor);
            tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            tvTitle.setTypeface(Typeface.create("sec-600", Typeface.BOLD));
            card.addView(tvTitle, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Message
            TextView tvMsg = new TextView(act);
            tvMsg.setText(message);
            tvMsg.setTextColor(msgColor);
            tvMsg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            tvMsg.setLineSpacing(Math.round(3f * d), 1.0f);
            LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            msgLp.topMargin = Math.round(10f * d);
            msgLp.bottomMargin = Math.round(20f * d);
            card.addView(tvMsg, msgLp);

            // Top row: Secondary (Emerald) + Primary (One UI Blue)
            LinearLayout topRow = new LinearLayout(act);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView btnSecondary = createOneUiPillButton(act, d, secondaryLabel, copyFill, copyBorder, copyText);
            btnSecondary.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    if (secondaryAction != null) secondaryAction.run();
                }
            });
            LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            secLp.setMarginEnd(Math.round(10f * d));
            topRow.addView(btnSecondary, secLp);

            TextView btnPrimary = createOneUiPillButton(act, d, primaryLabel, primaryFill, 0, primaryText);
            btnPrimary.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    if (primaryAction != null) primaryAction.run();
                }
            });
            LinearLayout.LayoutParams priLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            topRow.addView(btnPrimary, priLp);

            card.addView(topRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Bottom row: full-width Coral-Red Cancel pill
            TextView btnCancel = createOneUiPillButton(act, d, cancelLabel, cancelFill, cancelBorder, cancelText);
            btnCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
            LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cancelLp.topMargin = Math.round(10f * d);
            card.addView(btnCancel, cancelLp);

            int screenW = act.getResources().getDisplayMetrics().widthPixels;
            int maxW = Math.min(Math.round(380f * d), Math.round(screenW * 0.90f));
            dialog.setContentView(card, new ViewGroup.LayoutParams(maxW, ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog.setCanceledOnTouchOutside(true);
            dialog.show();
        } catch (Throwable ignored) {}
    }

    private static void showSleepTimerDialog(final Activity act, final Object controller) {
        try {
            final boolean isRu = "ru".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage());
            final int[] mins = {0, -1, 5, 15, 30, 45, 60};
            CharSequence[] labels = new CharSequence[mins.length];
            labels[0] = SBrowserXVideoLocales.get(SBrowserXVideoLocales.SLEEP_TURN_OFF);
            labels[1] = SBrowserXVideoLocales.get(SBrowserXVideoLocales.SLEEP_AT_END);
            for (int i = 2; i < mins.length; i++) {
                labels[i] = mins[i] + " " + SBrowserXVideoLocales.get(SBrowserXVideoLocales.MINUTES_UNIT);
            }
            AlertDialog.Builder b = new AlertDialog.Builder(act);
            b.setTitle(SBrowserXVideoLocales.get(SBrowserXVideoLocales.SLEEP_TITLE));
            b.setItems(labels, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (sSleepRunnable != null) {
                        sMainHandler.removeCallbacks(sSleepRunnable);
                        sSleepRunnable = null;
                    }
                    if (sSleepTickRunnable != null) {
                        sMainHandler.removeCallbacks(sSleepTickRunnable);
                        sSleepTickRunnable = null;
                    }
                    stopSleepEndWatcher();

                    int m = mins[which];
                    if (m == 0) {
                        sSleepDeadlineMs = 0L;
                        sSleepAtVideoEnd = false;
                        refreshDynamicButtons();
                        Toast.makeText(act, SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_SLEEP_OFF), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (m == -1) {
                        sSleepDeadlineMs = 0L;
                        sSleepAtVideoEnd = true;
                        sSleepControllerRef = new WeakReference<>(controller);
                        if (sLoopEnabled) {
                            sLoopEnabled = false;
                            stopLoopWatcher();
                        }
                        refreshDynamicButtons();
                        ensureSleepEndWatcher();
                        Toast.makeText(act,
                                SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_SLEEP_SET_END),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    sSleepAtVideoEnd = false;
                    sSleepDeadlineMs = System.currentTimeMillis() + (m * 60000L);
                    sSleepControllerRef = new WeakReference<>(controller);
                    sSleepRunnable = new Runnable() {
                        @Override
                        public void run() {
                            sSleepDeadlineMs = 0L;
                            sSleepRunnable = null;
                            if (sSleepTickRunnable != null) {
                                sMainHandler.removeCallbacks(sSleepTickRunnable);
                                sSleepTickRunnable = null;
                            }
                            refreshDynamicButtons();
                            try {
                                Object ctrl = sSleepControllerRef.get();
                                if (ctrl != null) {
                                    ctrl.getClass().getMethod("togglePlayback", boolean.class).invoke(ctrl, false);
                                    Activity a = (Activity) ctrl.getClass().getMethod("getActivity").invoke(ctrl);
                                    if (a != null && !a.isFinishing()) {
                                        Toast.makeText(a, SBrowserXVideoLocales.get(SBrowserXVideoLocales.TOAST_SLEEP_PAUSED), Toast.LENGTH_SHORT).show();
                                    }
                                }
                            } catch (Throwable ignored) {}
                        }
                    };
                    sMainHandler.postDelayed(sSleepRunnable, m * 60000L);
                    refreshDynamicButtons();
                    scheduleSleepTick();
                    Toast.makeText(act,
                            SBrowserXVideoLocales.format(SBrowserXVideoLocales.TOAST_SLEEP_SET_MIN, m),
                            Toast.LENGTH_SHORT).show();
                }
            });
            b.setNegativeButton(SBrowserXVideoLocales.get(SBrowserXVideoLocales.BTN_CANCEL), null);
            b.show();
        } catch (Throwable ignored) {}
    }

    private static final java.util.WeakHashMap<Object, Boolean> sBrightnessAppliedControllers = new java.util.WeakHashMap<>();
    private static volatile boolean sApplyingSavedBrightness = false;

    public static void onBrightnessOverridden(Object controller, int brightness) {
        if (controller == null || sApplyingSavedBrightness || brightness < 0) return;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null && SBrowserXPrefs.isVaRememberBrightnessEnabled(ctx)) {
                SBrowserXPrefs.setVaSavedBrightness(ctx, brightness);
            }
        } catch (Throwable ignored) {}
    }

    private static void setAutoEnterPipEnabled(Activity act, boolean enable) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        if (Build.VERSION.SDK_INT < 31) return;
        try {
            int vw = sAutoEnterPipAspectW > 0 ? sAutoEnterPipAspectW : 16;
            int vh = sAutoEnterPipAspectH > 0 ? sAutoEnterPipAspectH : 9;
            try {
                Object ctrl = sAutoPipMainCtrlRef.get();
                if (ctrl != null) {
                    Object videoViewObj = getFieldRecursive(ctrl, "mVideoView");
                    if (videoViewObj != null) {
                        int w = (Integer) videoViewObj.getClass().getMethod("getVideoWidth").invoke(videoViewObj);
                        int h = (Integer) videoViewObj.getClass().getMethod("getVideoHeight").invoke(videoViewObj);
                        if (w > 0 && h > 0) {
                            vw = w;
                            vh = h;
                            sAutoEnterPipAspectW = vw;
                            sAutoEnterPipAspectH = vh;
                        }
                    }
                }
            } catch (Throwable ignored) {}
            android.util.Rational ratio = safePipRational(vw, vh);
            android.app.PictureInPictureParams.Builder builder = new android.app.PictureInPictureParams.Builder()
                    .setAspectRatio(ratio);
            builder.setActions(buildPipActions(act, !sUserPausedInPip));
            if (enable) {
                android.graphics.Rect srcRect = resolvePipSourceRectHint(act, ratio);
                if (srcRect != null) {
                    builder.setSourceRectHint(srcRect);
                }
            }
            builder.getClass().getMethod("setSeamlessResizeEnabled", boolean.class).invoke(builder, true);
            builder.getClass().getMethod("setAutoEnterEnabled", boolean.class).invoke(builder, enable);
            act.setPictureInPictureParams(builder.build());
        } catch (Throwable ignored) {}
    }

    public static void onMainControllerDestroyed(Object mainController) {
        if (mainController == null) return;
        try {
            if (sAutoPipMainCtrlRef.get() == mainController) {
                sAutoPipMainCtrlRef = new WeakReference<>(null);
            }
        } catch (Throwable ignored) {}
    }

    public static void onMainControllerViewInitialized(final Object mainController) {
        if (mainController == null) return;
        sAutoPipMainCtrlRef = new WeakReference<>(mainController);
        if (sAutoEnterPipDeadlineMs > 0L && System.currentTimeMillis() < sAutoEnterPipDeadlineMs) {
            sAutoEnterPipDeadlineMs = 0L;
            final int aw = sAutoEnterPipAspectW;
            final int ah = sAutoEnterPipAspectH;
            try {
                Object actObj = getFieldRecursive(mainController, "mActivity");
                if (!(actObj instanceof Activity)) {
                    try { actObj = mainController.getClass().getMethod("getActivity").invoke(mainController); } catch (Throwable ignored) {}
                }
                if (actObj instanceof Activity) {
                    final Activity act = (Activity) actObj;
                    sMainHandler.postDelayed(() -> triggerNativePipOnActivity(act, aw, ah), 320L);
                }
            } catch (Throwable ignored) {}
        }
        if (sForceLandscapeNextFullscreen) {
            sForceLandscapeNextFullscreen = false;
            try {
                Object actObj = getFieldRecursive(mainController, "mActivity");
                if (!(actObj instanceof Activity)) {
                    try { actObj = mainController.getClass().getMethod("getActivity").invoke(mainController); } catch (Throwable ignored) {}
                }
                if (actObj instanceof Activity) {
                    final Activity act = (Activity) actObj;
                    new Handler(Looper.getMainLooper()).post(() -> {
                        try {
                            if (!act.isFinishing()) {
                                act.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
                            }
                        } catch (Throwable ignored) {}
                    });
                }
            } catch (Throwable ignored) {}
        } else if (sForcePortraitNextFullscreen) {
            sForcePortraitNextFullscreen = false;
            try {
                Object actObj = getFieldRecursive(mainController, "mActivity");
                if (!(actObj instanceof Activity)) {
                    try { actObj = mainController.getClass().getMethod("getActivity").invoke(mainController); } catch (Throwable ignored) {}
                }
                if (actObj instanceof Activity) {
                    final Activity act = (Activity) actObj;
                    new Handler(Looper.getMainLooper()).post(() -> {
                        try {
                            if (!act.isFinishing()) {
                                act.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT);
                            }
                        } catch (Throwable ignored) {}
                    });
                }
            } catch (Throwable ignored) {}
        }
        try {
            synchronized (sBrightnessAppliedControllers) {
                if (sBrightnessAppliedControllers.containsKey(mainController)) return;
                sBrightnessAppliedControllers.put(mainController, Boolean.TRUE);
            }
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null || !SBrowserXPrefs.isVaRememberBrightnessEnabled(ctx)) return;
            final int saved = SBrowserXPrefs.getVaSavedBrightness(ctx);
            if (saved < 0) return;

            final java.lang.ref.WeakReference<Object> ctrlRef = new java.lang.ref.WeakReference<>(mainController);
            sMainHandler.postDelayed(() -> {
                Object ctrl = ctrlRef.get();
                if (ctrl == null) return;
                try {
                    Context c2 = SBrowserXPrefs.getAppContext();
                    if (c2 == null || !SBrowserXPrefs.isVaRememberBrightnessEnabled(c2)) return;
                    int maxB = 255;
                    try {
                        Object maxObj = ctrl.getClass().getMethod("getMaxBrightnessSetting").invoke(ctrl);
                        if (maxObj instanceof Integer && (Integer) maxObj > 0) maxB = (Integer) maxObj;
                    } catch (Throwable ignored) {}
                    int clamped = Math.max(0, Math.min(maxB, saved));
                    sApplyingSavedBrightness = true;
                    try {
                        ctrl.getClass().getMethod("setBrightness", int.class).invoke(ctrl, clamped);
                    } finally {
                        sApplyingSavedBrightness = false;
                    }
                } catch (Throwable ignored) {}
            }, 150L);
        } catch (Throwable ignored) {}
    }

    // -------------------------------------------------------------------------
    // 11. Media Assistant One UI 8.5 Glass Pill & Unlock YouTube PiP
    // -------------------------------------------------------------------------
    private static volatile int sPopupVideoItemId = -1;

    public static void registerPopupVideoItem(Object itemObj) {
        if (itemObj == null) return;
        try {
            Object idObj = itemObj.getClass().getMethod("id").invoke(itemObj);
            if (idObj instanceof Integer) {
                sPopupVideoItemId = (Integer) idObj;
            }
        } catch (Throwable ignored) {}
    }

    public static boolean shouldForceEnableMediaAssistantItem(Object maController, int itemId) {
        if (!isExperimentalPipEnabled() || maController == null) return false;
        if (sPopupVideoItemId == -1 || itemId != sPopupVideoItemId) return false;
        try {
            Object delegate = getFieldRecursive(maController, "mDelegate");
            if (delegate != null) {
                Object mediaInfo = delegate.getClass().getMethod("getMediaInfo").invoke(delegate);
                if (mediaInfo == null) return false;
            }
            return true;
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean shouldForceEnablePopupVideo(Object featurePopupObj) {
        if (!isExperimentalPipEnabled() || featurePopupObj == null) return false;
        try {
            Object controller = getFieldRecursive(featurePopupObj, "mController");
            if (controller != null) {
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean tryStartPopupUnblocked(Object maManager) {
        if (!isExperimentalPipEnabled() || maManager == null) return false;
        sActiveMAManagerRef = new WeakReference<>(maManager);
        try {
            Object actObj = getFieldRecursive(maManager, "mActivity");
            Object mediaObj = getFieldRecursive(maManager, "mMediaInfo");
            if (!(actObj instanceof Activity) || mediaObj == null) return false;
            final Activity act = (Activity) actObj;
            if (act.isFinishing() || act.isDestroyed()) return false;

            boolean isMse = false;
            try {
                isMse = Boolean.TRUE.equals(mediaObj.getClass().getMethod("isMSE").invoke(mediaObj));
            } catch (Throwable ignored) {}
            String videoUrl = safeStr(mediaObj, "getVideoUrl");
            String pageUrl = safeStr(mediaObj, "getPageUrl");
            boolean isYoutube = pageUrl.contains("youtube.com") || pageUrl.contains("youtu.be");

            // For MSE/blob/YouTube streams, external MediaPopupPlayer shows "Go to web page?" dialog.
            // Enter fullscreen cleanly and trigger native Android/Chromium PiP as soon as fullscreen initializes.
            try {
                boolean tinPip = false;
                try {
                    Class<?> tp = Class.forName("com.sec.terrace.content.browser.pip.TinPictureInPicture");
                    tinPip = Boolean.TRUE.equals(tp.getMethod("isEnabled", Context.class).invoke(null, act));
                } catch (Throwable ignored) {}
                boolean tinAct = false;
                try {
                    Class<?> tpa = Class.forName("com.sec.terrace.content.browser.pip.TinPictureInPictureActivity");
                    tinAct = act.getPackageManager().resolveActivity(new android.content.Intent(act, tpa), 0) != null;
                } catch (Throwable ignored) {}
                android.util.Log.i("SBrowserXPip", "tryStartPopupUnblocked isMse=" + isMse
                        + " isYoutube=" + isYoutube + " tinPip=" + tinPip + " tinAct=" + tinAct);
            } catch (Throwable ignored) {}
            if (isMse || isYoutube || videoUrl.isEmpty() || videoUrl.startsWith("blob:") || videoUrl.contains(".m3u8")) {
                try {
                    int vw = 16;
                    int vh = 9;
                    try {
                        int w = (Integer) mediaObj.getClass().getMethod("getVideoWidth").invoke(mediaObj);
                        int h = (Integer) mediaObj.getClass().getMethod("getVideoHeight").invoke(mediaObj);
                        if (w > 0 && h > 0) {
                            vw = w;
                            vh = h;
                        }
                    } catch (Throwable ignored) {}
                    sAutoEnterPipAspectW = vw;
                    sAutoEnterPipAspectH = vh;
                    sAutoEnterPipDeadlineMs = System.currentTimeMillis() + 2500L;
                    mediaObj.getClass().getMethod("requestFullscreen").invoke(mediaObj);
                    final int fVw = vw;
                    final int fVh = vh;
                    sMainHandler.postDelayed(() -> {
                        if (sAutoEnterPipDeadlineMs > 0L) {
                            sAutoEnterPipDeadlineMs = 0L;
                            triggerNativePipOnActivity(act, fVw, fVh);
                        }
                    }, 700L);
                    return true;
                } catch (Throwable ignored) {
                    sAutoEnterPipDeadlineMs = 0L;
                }
            }

            Class<?> maUtilsCls = Class.forName(
                    "com.sec.android.app.sbrowser.media.assistant.common.MAUtils",
                    false,
                    maManager.getClass().getClassLoader());
            Object maUtilsInstance = maUtilsCls.getDeclaredField("INSTANCE").get(null);
            Class<?> mediaInfoCls = Class.forName(
                    "com.sec.android.app.sbrowser.media.common.MediaInfo",
                    false,
                    maManager.getClass().getClassLoader());
            maUtilsCls.getMethod("startPopup", Activity.class, mediaInfoCls, boolean.class)
                    .invoke(maUtilsInstance, act, mediaObj, false);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static android.util.Rational safePipRational(int w, int h) {
        if (w <= 0 || h <= 0) return new android.util.Rational(16, 9);
        float ratio = (float) w / (float) h;
        if (ratio > 2.35f) return new android.util.Rational(235, 100);
        if (ratio < 0.45f) return new android.util.Rational(45, 100);
        return new android.util.Rational(w, h);
    }

    private static Object resolveActiveTerraceForPip(Activity act) {
        try {
            Object mgr = sActiveMAManagerRef.get();
            if (mgr != null) {
                Object t = getFieldRecursive(mgr, "mTerrace");
                if (t != null) return t;
            }
        } catch (Throwable ignored) {}
        try {
            Object ctrl = sAutoPipMainCtrlRef.get();
            if (ctrl != null) {
                Object t = ctrl.getClass().getMethod("getTerrace").invoke(ctrl);
                if (t != null) return t;
            }
        } catch (Throwable ignored) {}
        try {
            if (act != null) {
                Object t = act.getClass().getMethod("getActiveTerrace").invoke(act);
                if (t != null) return t;
            }
        } catch (Throwable ignored) {}
        try {
            if (act != null) {
                Object tab = act.getClass().getMethod("getCurrentTab").invoke(act);
                if (tab != null) {
                    Object t = tab.getClass().getMethod("getTerrace").invoke(tab);
                    if (t != null) return t;
                }
            }
        } catch (Throwable ignored) {}
        try {
            if (act != null) {
                Object tab = act.getClass().getMethod("getActiveTab").invoke(act);
                if (tab != null) {
                    Object t = tab.getClass().getMethod("getTerrace").invoke(tab);
                    if (t != null) return t;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static void evalInlineVideoJs(Activity act, String js) {
        try {
            Object terrace = resolveActiveTerraceForPip(act);
            if (terrace == null) return;
            Class<?> cbCls = Class.forName("com.sec.terrace.TerraceJavaScriptCallback");
            terrace.getClass().getMethod("evaluateJavaScript", String.class, cbCls).invoke(terrace, js, null);
        } catch (Throwable ignored) {}
    }

    private static final String JS_FIND_ACTIVE_VIDEO =
        "var vids=Array.prototype.slice.call(document.querySelectorAll('video'));"
        + "var v=null,best=0;"
        + "for(var i=0;i<vids.length;i++){var c=vids[i],r=c.getBoundingClientRect();"
        + "if(r.width>40&&r.height>40){var sc=(!c.paused?1000000:0)+(r.width*r.height);"
        + "if(sc>best){best=sc;v=c;}}}if(!v&&vids.length>0)v=vids[0];";

    private static void ensurePipReceiverRegistered(Activity act) {
        if (act == null || sPipReceiverRegistered) return;
        try {
            Context appCtx = act.getApplicationContext();
            if (appCtx == null) return;
            android.content.BroadcastReceiver receiver = new android.content.BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    String actName = (intent != null) ? intent.getAction() : null;
                    android.util.Log.i("SBrowserXPip", "onReceive action=" + actName);
                    if (ACTION_PIP_PLAY_PAUSE.equals(actName)) {
                        togglePipPlayPauseFromAction();
                    } else if (ACTION_PIP_REWIND.equals(actName)) {
                        seekPipByAction(-1);
                    } else if (ACTION_PIP_FORWARD.equals(actName)) {
                        seekPipByAction(1);
                    }
                }
            };
            android.content.IntentFilter filter = new android.content.IntentFilter();
            filter.addAction(ACTION_PIP_PLAY_PAUSE);
            filter.addAction(ACTION_PIP_REWIND);
            filter.addAction(ACTION_PIP_FORWARD);
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    appCtx.getClass().getMethod("registerReceiver",
                            android.content.BroadcastReceiver.class,
                            android.content.IntentFilter.class,
                            int.class).invoke(appCtx, receiver, filter, 4); // RECEIVER_NOT_EXPORTED
                } catch (Throwable t) {
                    android.util.Log.w("SBrowserXPip", "registerReceiver(flags) fallback", t);
                    appCtx.registerReceiver(receiver, filter);
                }
            } else {
                appCtx.registerReceiver(receiver, filter);
            }
            sPipReceiverRegistered = true;
            android.util.Log.i("SBrowserXPip", "PipReceiver registered");
        } catch (Throwable t) {
            android.util.Log.w("SBrowserXPip", "ensurePipReceiverRegistered err", t);
        }
    }

    private static void togglePipPlayPauseFromAction() {
        Activity act = sActivePipActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        boolean pauseNow = sPipIsPlaying;
        android.util.Log.i("SBrowserXPip", "togglePipPlayPauseFromAction pauseNow=" + pauseNow);
        if (pauseNow) {
            sUserPausedInPip = true;
            sPipIsPlaying = false;
            sUserPipPauseAllowedUntilMs = System.currentTimeMillis() + 3600000L;
            sBlockAutoPauseUntilMs = 0L;
            evalInlineVideoJs(act, "(function(){try{"
                    + "window.__sbxPipUserPaused=true;"
                    + "window.__sbxPipAutoPlayUntil=0;"
                    + "window.__sbxAllowPipPauseUntil=Date.now()+3600000;"
                    + JS_FIND_ACTIVE_VIDEO
                    + "if(v&&!v.paused)v.pause();"
                    + "}catch(e){}})();");
            try {
                Object ctrl = sAutoPipMainCtrlRef.get();
                if (ctrl != null) {
                    try {
                        ctrl.getClass().getMethod("pauseVideo").invoke(ctrl);
                    } catch (Throwable t1) {
                        ctrl.getClass().getMethod("togglePlayback", boolean.class).invoke(ctrl, false);
                    }
                }
            } catch (Throwable ignored) {}
            try {
                Object mgr = sActiveMAManagerRef.get();
                Object mediaInfo = getMediaInfoFromController(mgr);
                if (mediaInfo != null) {
                    try { mediaInfo.getClass().getMethod("pause").invoke(mediaInfo); } catch (Throwable ignored) {}
                }
            } catch (Throwable ignored) {}
            try {
                Object terrace = resolveActiveTerraceForPip(act);
                if (terrace != null) {
                    Object ms = terrace.getClass().getMethod("getMediaSession").invoke(terrace);
                    if (ms != null) ms.getClass().getMethod("suspend").invoke(ms);
                }
            } catch (Throwable ignored) {}
        } else {
            sUserPausedInPip = false;
            sPipIsPlaying = true;
            sUserPipPauseAllowedUntilMs = 0L;
            sBlockAutoPauseUntilMs = System.currentTimeMillis() + 3600000L;
            evalInlineVideoJs(act, "(function(){try{"
                    + "window.__sbxPipUserPaused=false;"
                    + "window.__sbxAllowPipPauseUntil=0;"
                    + "window.__sbxPipAutoPlayUntil=Date.now()+3600000;"
                    + JS_FIND_ACTIVE_VIDEO
                    + "if(v&&v.paused)v.play();"
                    + "}catch(e){}})();");
            try {
                Object ctrl = sAutoPipMainCtrlRef.get();
                if (ctrl != null) {
                    try {
                        ctrl.getClass().getMethod("startVideo").invoke(ctrl);
                    } catch (Throwable t1) {
                        ctrl.getClass().getMethod("togglePlayback", boolean.class).invoke(ctrl, true);
                    }
                }
            } catch (Throwable ignored) {}
            try {
                Object mgr = sActiveMAManagerRef.get();
                Object mediaInfo = getMediaInfoFromController(mgr);
                if (mediaInfo != null) {
                    try { mediaInfo.getClass().getMethod("play").invoke(mediaInfo); } catch (Throwable ignored) {}
                }
            } catch (Throwable ignored) {}
            try {
                Object terrace = resolveActiveTerraceForPip(act);
                if (terrace != null) {
                    Object ms = terrace.getClass().getMethod("getMediaSession").invoke(terrace);
                    if (ms != null) ms.getClass().getMethod("resume").invoke(ms);
                }
            } catch (Throwable ignored) {}
        }
        updatePipParamsForActiveSession(act);
    }

    private static Bitmap buildPipPlayIcon() {
        int size = 64;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        p.setStyle(android.graphics.Paint.Style.FILL);
        android.graphics.Path path = new android.graphics.Path();
        path.moveTo(size * 0.30f, size * 0.22f);
        path.lineTo(size * 0.78f, size * 0.50f);
        path.lineTo(size * 0.30f, size * 0.78f);
        path.close();
        c.drawPath(path, p);
        return bmp;
    }

    private static Bitmap buildPipPauseIcon() {
        int size = 64;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        p.setStyle(android.graphics.Paint.Style.FILL);
        float r = size * 0.05f;
        c.drawRoundRect(new android.graphics.RectF(size * 0.26f, size * 0.22f, size * 0.42f, size * 0.78f), r, r, p);
        c.drawRoundRect(new android.graphics.RectF(size * 0.58f, size * 0.22f, size * 0.74f, size * 0.78f), r, r, p);
        return bmp;
    }

    private static void seekPipByAction(int direction) {
        final Activity act = sActivePipActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        int stepSec = getDoubleTapSeekSec(act);
        int delta = direction * stepSec;
        android.util.Log.i("SBrowserXPip", "seekPipByAction delta=" + delta);
        boolean handledNatively = false;
        try {
            Object ctrl = sAutoPipMainCtrlRef.get();
            if (ctrl != null) {
                int pos = (Integer) ctrl.getClass().getMethod("getCurrentPosition").invoke(ctrl);
                int dur = (Integer) ctrl.getClass().getMethod("getDuration").invoke(ctrl);
                if (dur > 0) {
                    int target = pos + (delta * 1000);
                    if (target < 0) target = 0;
                    if (target > dur) target = dur;
                    ctrl.getClass().getMethod("seekTo", int.class).invoke(ctrl, target);
                    handledNatively = true;
                }
            }
        } catch (Throwable ignored) {}
        if (!handledNatively) {
            evalInlineVideoJs(act, "(function(){try{" + JS_FIND_ACTIVE_VIDEO
                    + "if(v){var t=v.currentTime+(" + delta + ");"
                    + "if(t<0)t=0;if(isFinite(v.duration)&&t>v.duration)t=v.duration;"
                    + "v.currentTime=t;"
                    + "if(!window.__sbxPipUserPaused&&v.paused){try{v.play();}catch(e){}}}"
                    + "}catch(e){}})();");
        }
        if (!sUserPausedInPip) {
            sMainHandler.postDelayed(() -> ensurePlayingInPip(act), 100L);
        }
    }

    private static Bitmap buildPipSeekIcon(boolean forward) {
        int size = 64;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        p.setStyle(android.graphics.Paint.Style.FILL);
        android.graphics.Path path = new android.graphics.Path();
        if (forward) {
            path.moveTo(size * 0.18f, size * 0.25f);
            path.lineTo(size * 0.50f, size * 0.50f);
            path.lineTo(size * 0.18f, size * 0.75f);
            path.close();
            path.moveTo(size * 0.50f, size * 0.25f);
            path.lineTo(size * 0.82f, size * 0.50f);
            path.lineTo(size * 0.50f, size * 0.75f);
            path.close();
        } else {
            path.moveTo(size * 0.50f, size * 0.25f);
            path.lineTo(size * 0.18f, size * 0.50f);
            path.lineTo(size * 0.50f, size * 0.75f);
            path.close();
            path.moveTo(size * 0.82f, size * 0.25f);
            path.lineTo(size * 0.50f, size * 0.50f);
            path.lineTo(size * 0.82f, size * 0.75f);
            path.close();
        }
        c.drawPath(path, p);
        return bmp;
    }

    private static android.app.RemoteAction buildPipPlayPauseAction(Activity act, boolean isPlaying) {
        Intent intent = new Intent(ACTION_PIP_PLAY_PAUSE).setPackage(act.getPackageName());
        int flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE;
        android.app.PendingIntent pi = android.app.PendingIntent.getBroadcast(act, 9101, intent, flags);
        String label = isPlaying ? "Pause" : "Play";
        Bitmap bmp = isPlaying ? buildPipPauseIcon() : buildPipPlayIcon();
        android.graphics.drawable.Icon icon = android.graphics.drawable.Icon.createWithBitmap(bmp);
        return new android.app.RemoteAction(icon, label, label, pi);
    }

    private static java.util.List<android.app.RemoteAction> buildPipActions(Activity act, boolean isPlaying) {
        int flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE;
        Intent rwIntent = new Intent(ACTION_PIP_REWIND).setPackage(act.getPackageName());
        android.app.PendingIntent rwPi = android.app.PendingIntent.getBroadcast(act, 9102, rwIntent, flags);
        android.app.RemoteAction rwAct = new android.app.RemoteAction(
                android.graphics.drawable.Icon.createWithBitmap(buildPipSeekIcon(false)),
                "Rewind", "Rewind", rwPi);

        Intent ffIntent = new Intent(ACTION_PIP_FORWARD).setPackage(act.getPackageName());
        android.app.PendingIntent ffPi = android.app.PendingIntent.getBroadcast(act, 9103, ffIntent, flags);
        android.app.RemoteAction ffAct = new android.app.RemoteAction(
                android.graphics.drawable.Icon.createWithBitmap(buildPipSeekIcon(true)),
                "Forward", "Forward", ffPi);

        return java.util.Arrays.asList(rwAct, buildPipPlayPauseAction(act, isPlaying), ffAct);
    }

    private static View resolvePipVideoView(Object videoViewObj) {
        if (videoViewObj == null) return null;
        if (videoViewObj instanceof View) return (View) videoViewObj;
        try {
            Object v = videoViewObj.getClass().getMethod("getView").invoke(videoViewObj);
            if (v instanceof View) return (View) v;
        } catch (Throwable ignored) {}
        return null;
    }

    private static android.graphics.Rect fitRectToAspect(int left, int top, int w, int h, android.util.Rational ratio) {
        if (w <= 10 || h <= 10) return null;
        float targetRatio = (ratio != null && ratio.getDenominator() > 0)
                ? (float) ratio.getNumerator() / (float) ratio.getDenominator()
                : (16f / 9f);
        float boxRatio = (float) w / (float) h;
        if (Math.abs(boxRatio - targetRatio) <= 0.02f) {
            return new android.graphics.Rect(left, top, left + w, top + h);
        }
        if (boxRatio > targetRatio) {
            int tw = Math.max(10, Math.round(h * targetRatio));
            int l = left + (w - tw) / 2;
            return new android.graphics.Rect(l, top, l + tw, top + h);
        } else {
            int th = Math.max(10, Math.round(w / targetRatio));
            int t = top + (h - th) / 2;
            return new android.graphics.Rect(left, t, left + w, t + th);
        }
    }

    private static android.graphics.Rect resolvePipSourceRectHint(Activity act, android.util.Rational ratio) {
        float targetRatio = (ratio != null && ratio.getDenominator() > 0)
                ? (float) ratio.getNumerator() / (float) ratio.getDenominator()
                : (16f / 9f);
        try {
            Object ctrl = sAutoPipMainCtrlRef.get();
            if (ctrl != null) {
                Object videoViewObj = getFieldRecursive(ctrl, "mVideoView");
                if (videoViewObj != null) {
                    try {
                        android.graphics.Rect r = new android.graphics.Rect();
                        videoViewObj.getClass().getMethod("getVideoRect", android.graphics.Rect.class).invoke(videoViewObj, r);
                        if (!r.isEmpty() && r.width() > 10 && r.height() > 10) {
                            float rr = (float) r.width() / (float) r.height();
                            if (Math.abs(rr - targetRatio) <= 0.03f) {
                                return r;
                            }
                            android.graphics.Rect fitted = fitRectToAspect(r.left, r.top, r.width(), r.height(), ratio);
                            if (fitted != null) return fitted;
                        }
                    } catch (Throwable ignored) {}
                    View vv = resolvePipVideoView(videoViewObj);
                    if (vv != null) {
                        int[] loc = new int[2];
                        vv.getLocationOnScreen(loc);
                        android.graphics.Rect fitted = fitRectToAspect(loc[0], loc[1], vv.getWidth(), vv.getHeight(), ratio);
                        if (fitted != null) return fitted;
                    }
                }
            }
        } catch (Throwable ignored) {}
        try {
            if (act != null && act.getWindow() != null) {
                View decor = act.getWindow().getDecorView();
                if (decor != null) {
                    int[] loc = new int[2];
                    decor.getLocationOnScreen(loc);
                    android.graphics.Rect fitted = fitRectToAspect(loc[0], loc[1], decor.getWidth(), decor.getHeight(), ratio);
                    if (fitted != null) return fitted;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static volatile int sLastPipRelayoutW = 0;
    private static volatile int sLastPipRelayoutH = 0;

    public static void onActivityPipModeChanged(Object actObj, boolean inPip) {
        if (!(actObj instanceof Activity)) return;
        final Activity act = (Activity) actObj;
        if (!isExperimentalPipEnabled()) {
            if (!inPip && sInPipSession) {
                rollbackFailedPipEntry(act);
            }
            return;
        }
        android.util.Log.i("SBrowserXPip", "onActivityPipModeChanged(" + inPip + ")");
        sInPipSession = inPip;
        setEngineBackgroundPlayForPip(act, inPip);
        if (!inPip) {
            if (sPipResizeRelayoutRunnable != null) {
                sMainHandler.removeCallbacks(sPipResizeRelayoutRunnable);
                sPipResizeRelayoutRunnable = null;
            }
            sLastPipRelayoutW = 0;
            sLastPipRelayoutH = 0;
            sAutoPipRequestedUntilMs = 0L;
            sBlockAutoPauseUntilMs = 0L;
            sUserPausedInPip = false;
            sPipIsPlaying = true;
            sUserPipPauseAllowedUntilMs = 0L;
            sActivePipActivityRef = new WeakReference<>(null);
            try {
                Object terrace = resolveActiveTerraceForPip(act);
                if (terrace != null) {
                    Class<?> cbCls = Class.forName("com.sec.terrace.TerraceJavaScriptCallback");
                    terrace.getClass().getMethod("evaluateJavaScript", String.class, cbCls)
                            .invoke(terrace, "window.__sbxPipUserPaused=false;window.__sbxPipUntil=0;window.__sbxPipAutoPlayUntil=0;window.__sbxAllowPipPauseUntil=0;", null);
                }
            } catch (Throwable ignored) {}
        } else {
            sLastPipRelayoutW = 0;
            sLastPipRelayoutH = 0;
            sActivePipActivityRef = new WeakReference<>(act);
            ensurePipReceiverRegistered(act);
            dismissPillPopup();
            sBlockAutoPauseUntilMs = System.currentTimeMillis() + 3600000L;
            forcePipVideoRelayout(act);
            injectPipKeepPlayingJs(act, true);
            updatePipParamsForActiveSession(act);
            sMainHandler.postDelayed(() -> updatePipParamsForActiveSession(act), 100L);
            sMainHandler.postDelayed(() -> forcePipVideoRelayout(act), 80L);
            sMainHandler.postDelayed(() -> forcePipVideoRelayout(act), 250L);
            sMainHandler.postDelayed(() -> forcePipVideoRelayout(act), 450L);
            sMainHandler.postDelayed(() -> forcePipVideoRelayout(act), 750L);
            sMainHandler.postDelayed(() -> ensurePlayingInPip(act), 180L);
            sMainHandler.postDelayed(() -> ensurePlayingInPip(act), 600L);
        }
    }

    private static void injectPipKeepPlayingJs(Activity act, boolean installVisibilityGuard) {
        try {
            Object terrace = resolveActiveTerraceForPip(act);
            android.util.Log.i("SBrowserXPip", "injectPipKeepPlayingJs terraceFound=" + (terrace != null) + " guard=" + installVisibilityGuard);
            if (terrace == null) return;
            String js = installVisibilityGuard
                    ? "(function(){try{"
                      + "window.__sbxPipUserPaused=false;"
                      + "window.__sbxPipUntil=Date.now()+3600000;"
                      + "window.__sbxPipAutoPlayUntil=Date.now()+3600000;"
                      + "if(!window.__sbxPipVisPatched){"
                      + "window.__sbxPipVisPatched=true;"
                      + "var blk=function(e){if(Date.now()<window.__sbxPipUntil){e.stopImmediatePropagation();}};"
                      + "document.addEventListener('visibilitychange',blk,true);"
                      + "document.addEventListener('webkitvisibilitychange',blk,true);"
                      + "document.addEventListener('blur',blk,true);"
                      + "document.addEventListener('focusout',blk,true);"
                      + "window.addEventListener('pagehide',blk,true);"
                      + "window.addEventListener('blur',blk,true);"
                      + "window.addEventListener('focusout',blk,true);"
                      + "var patchProp=function(obj,prop,val){"
                      + "try{var d=Object.getOwnPropertyDescriptor(obj,prop);"
                      + "var og=d&&d.get;"
                      + "Object.defineProperty(obj,prop,{get:function(){if(Date.now()<window.__sbxPipUntil)return val;return og?og.call(this):val;},configurable:true});"
                      + "}catch(e){}};"
                      + "patchProp(Document.prototype,'hidden',false);"
                      + "patchProp(Document.prototype,'webkitHidden',false);"
                      + "patchProp(Document.prototype,'visibilityState','visible');"
                      + "patchProp(Document.prototype,'webkitVisibilityState','visible');"
                      + "patchProp(document,'hidden',false);"
                      + "patchProp(document,'webkitHidden',false);"
                      + "patchProp(document,'visibilityState','visible');"
                      + "patchProp(document,'webkitVisibilityState','visible');"
                      + "try{var ohf=Document.prototype.hasFocus;"
                      + "Document.prototype.hasFocus=function(){if(Date.now()<window.__sbxPipUntil)return true;return ohf?ohf.call(this):true;};"
                      + "document.hasFocus=Document.prototype.hasFocus;}catch(e){}"
                      + "try{if(navigator.mediaSession&&navigator.mediaSession.setActionHandler&&!navigator.mediaSession.__sbxPatched){"
                      + "navigator.mediaSession.__sbxPatched=true;"
                      + "var osah=navigator.mediaSession.setActionHandler.bind(navigator.mediaSession);"
                      + "navigator.mediaSession.setActionHandler=function(actName,fn){"
                      + "if(actName==='pause'&&typeof fn==='function'){"
                      + "var w=function(){window.__sbxAllowPipPauseUntil=Date.now()+1500;return fn.apply(this,arguments);};"
                      + "return osah(actName,w);}"
                      + "return osah(actName,fn);};}}catch(e){}"
                      + "try{if(!HTMLMediaElement.prototype.__sbxPipPausePatched){"
                      + "HTMLMediaElement.prototype.__sbxPipPausePatched=true;"
                      + "var op=HTMLMediaElement.prototype.pause;"
                      + "HTMLMediaElement.prototype.pause=function(){"
                      + "if(Date.now()<window.__sbxPipUntil&&!window.__sbxPipUserPaused&&!(Date.now()<(window.__sbxAllowPipPauseUntil||0))){"
                      + "try{console.info('[SBX-PIP] blocked JS pause');}catch(e){}"
                      + "return;}"
                      + "return op.apply(this,arguments);};}}catch(e){}"
                      + "}"
                      + JS_FIND_ACTIVE_VIDEO
                      + "if(v){"
                      + "try{console.info('[SBX-PIP] hooked video paused='+v.paused+' w='+v.videoWidth+' h='+v.videoHeight);}catch(e){}"
                      + "if(!v.__sbxPipHooked){v.__sbxPipHooked=true;v.addEventListener('pause',function(){"
                      + "if(Date.now()<window.__sbxPipAutoPlayUntil&&!window.__sbxPipUserPaused&&!(Date.now()<(window.__sbxAllowPipPauseUntil||0))){"
                      + "setTimeout(function(){try{if(v.paused&&!window.__sbxPipUserPaused)v.play();}catch(e){}},40);}},true);}"
                      + "if(v.paused&&!window.__sbxPipUserPaused)try{v.play();}catch(e){}"
                      + "}"
                      + "}catch(e){}})();"
                    : "(function(){try{" + JS_FIND_ACTIVE_VIDEO + "if(v&&v.paused&&!window.__sbxPipUserPaused)v.play();}catch(e){}})();";
            Class<?> cbCls = Class.forName("com.sec.terrace.TerraceJavaScriptCallback");
            terrace.getClass().getMethod("evaluateJavaScript", String.class, cbCls).invoke(terrace, js, null);
        } catch (Throwable ignored) {}
    }

    private static void ensurePlayingInPip(final Activity act) {
        if (sUserPausedInPip || act == null || act.isFinishing() || act.isDestroyed()) return;
        try {
            if (Build.VERSION.SDK_INT >= 24 && !act.isInPictureInPictureMode()) return;
            Object ctrl = sAutoPipMainCtrlRef.get();
            if (ctrl != null) {
                boolean playing = Boolean.TRUE.equals(ctrl.getClass().getMethod("isPlaying").invoke(ctrl));
                if (!playing) {
                    try {
                        ctrl.getClass().getMethod("startVideo").invoke(ctrl);
                    } catch (Throwable t1) {
                        ctrl.getClass().getMethod("togglePlayback", boolean.class).invoke(ctrl, true);
                    }
                }
            }
            Object mgr = sActiveMAManagerRef.get();
            Object mediaInfo = getMediaInfoFromController(mgr);
            if (mediaInfo != null) {
                try { mediaInfo.getClass().getMethod("play").invoke(mediaInfo); } catch (Throwable ignored) {}
            }
            injectPipKeepPlayingJs(act, false);
        } catch (Throwable ignored) {}
    }

    private static android.app.PictureInPictureParams buildPipParams(Activity act, int vw, int vh, boolean isPlaying, boolean includeSourceRect) {
        android.util.Rational ratio = safePipRational(vw, vh);
        android.app.PictureInPictureParams.Builder builder = new android.app.PictureInPictureParams.Builder()
                .setAspectRatio(ratio);
        try {
            if (act != null) {
                builder.setActions(buildPipActions(act, isPlaying));
                if (includeSourceRect) {
                    android.graphics.Rect srcRect = resolvePipSourceRectHint(act, ratio);
                    if (srcRect != null) {
                        builder.setSourceRectHint(srcRect);
                    }
                }
            }
        } catch (Throwable t) {
            android.util.Log.w("SBrowserXPip", "buildPipParams err", t);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                builder.getClass().getMethod("setSeamlessResizeEnabled", boolean.class).invoke(builder, true);
            } catch (Throwable ignored) {}
        }
        return builder.build();
    }

    private static void updatePipParamsForActiveSession(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        if (Build.VERSION.SDK_INT < 26) return;
        try {
            act.setPictureInPictureParams(buildPipParams(act, sAutoEnterPipAspectW, sAutoEnterPipAspectH, sPipIsPlaying, false));
        } catch (Throwable t) {
            android.util.Log.w("SBrowserXPip", "updatePipParamsForActiveSession err", t);
        }
    }

    private static void zeroMarginsAndPadding(View v, boolean matchParent) {
        if (v == null) return;
        try {
            v.setMinimumWidth(0);
            v.setMinimumHeight(0);
            if (v.getPaddingLeft() != 0 || v.getPaddingTop() != 0
                    || v.getPaddingRight() != 0 || v.getPaddingBottom() != 0) {
                v.setPadding(0, 0, 0, 0);
            }
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                boolean changed = mlp.leftMargin != 0 || mlp.topMargin != 0
                        || mlp.rightMargin != 0 || mlp.bottomMargin != 0;
                if (changed) {
                    mlp.setMargins(0, 0, 0, 0);
                }
                if (matchParent && (mlp.width != ViewGroup.LayoutParams.MATCH_PARENT
                        || mlp.height != ViewGroup.LayoutParams.MATCH_PARENT)) {
                    mlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                    mlp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                    changed = true;
                }
                if (changed) {
                    v.setLayoutParams(mlp);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static boolean onActivityUserLeaveHint(Object actObj) {
        if (!isExperimentalPipEnabled() || !(actObj instanceof Activity)) return false;
        Activity act = (Activity) actObj;
        try {
            if (Build.VERSION.SDK_INT >= 24 && act.isInPictureInPictureMode()) return false;
            Object ctrl = sAutoPipMainCtrlRef.get();
            if (ctrl == null) return false;
            Object mainViewObj = getFieldRecursive(ctrl, "mMainView");
            if (!(mainViewObj instanceof View)) return false;
            View mv = (View) mainViewObj;
            if (!mv.isAttachedToWindow() || mv.getVisibility() != View.VISIBLE) return false;
            boolean playing = false;
            try {
                playing = Boolean.TRUE.equals(ctrl.getClass().getMethod("isPlaying").invoke(ctrl));
            } catch (Throwable ignored) {}
            if (!playing) return false;
            int vw = sAutoEnterPipAspectW > 0 ? sAutoEnterPipAspectW : 16;
            int vh = sAutoEnterPipAspectH > 0 ? sAutoEnterPipAspectH : 9;
            try {
                Object videoViewObj = getFieldRecursive(ctrl, "mVideoView");
                if (videoViewObj != null) {
                    int w = (Integer) videoViewObj.getClass().getMethod("getVideoWidth").invoke(videoViewObj);
                    int h = (Integer) videoViewObj.getClass().getMethod("getVideoHeight").invoke(videoViewObj);
                    if (w > 0 && h > 0) {
                        vw = w;
                        vh = h;
                    }
                }
            } catch (Throwable ignored) {}
            sAutoEnterPipAspectW = vw;
            sAutoEnterPipAspectH = vh;
            boolean entered = triggerNativePipOnActivity(act, vw, vh);
            android.util.Log.i("SBrowserXPip", "onActivityUserLeaveHint trigger=" + entered);
            return entered;
        } catch (Throwable ignored) {}
        return false;
    }

    private static Runnable sPipResizeRelayoutRunnable = null;

    private static void scheduleDebouncedPipRelayout(final Activity act, long delayMs) {
        if (act == null || !sInPipSession) return;
        if (sPipResizeRelayoutRunnable != null) {
            sMainHandler.removeCallbacks(sPipResizeRelayoutRunnable);
        }
        sPipResizeRelayoutRunnable = () -> forcePipVideoRelayout(act);
        sMainHandler.postDelayed(sPipResizeRelayoutRunnable, delayMs);
    }

    public static void onMainViewConfigurationChanged() {
        if (!sInPipSession) return;
        final Activity act = sActivePipActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        scheduleDebouncedPipRelayout(act, 60L);
    }

    private static WeakReference<View> sPipResizeListenerViewRef = new WeakReference<>(null);

    private static void attachPipResizeListenerIfNeeded(final Activity act, final View mv) {
        if (act == null || mv == null) return;
        if (sPipResizeListenerViewRef.get() == mv) return;
        sPipResizeListenerViewRef = new WeakReference<>(mv);
        mv.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (!sInPipSession) return;
            if ((r - l) != (or - ol) || (b - t) != (ob - ot)) {
                scheduleDebouncedPipRelayout(act, 50L);
            }
        });
    }

    private static void forcePipVideoRelayout(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed() || !sInPipSession) return;
        try {
            if (Build.VERSION.SDK_INT >= 24 && !act.isInPictureInPictureMode()) return;
            Object ctrl = sAutoPipMainCtrlRef.get();
            if (ctrl == null) return;
            try { ctrl.getClass().getMethod("hideMainView", boolean.class).invoke(ctrl, false); } catch (Throwable ignored) {}

            int curW = 0;
            int curH = 0;
            Object mainViewObj = getFieldRecursive(ctrl, "mMainView");
            if (mainViewObj instanceof View) {
                View mv = (View) mainViewObj;
                attachPipResizeListenerIfNeeded(act, mv);
                curW = mv.getWidth();
                curH = mv.getHeight();
                zeroMarginsAndPadding(mv, true);
                Object innerMain = getFieldRecursive(mv, "mMainLayout");
                if (innerMain instanceof View) {
                    zeroMarginsAndPadding((View) innerMain, true);
                }
            }

            Object videoViewObj = getFieldRecursive(ctrl, "mVideoView");
            if (videoViewObj != null) {
                View vv = resolvePipVideoView(videoViewObj);
                if (vv != null) {
                    zeroMarginsAndPadding(vv, true);
                    if (vv instanceof ViewGroup) {
                        ViewGroup vg = (ViewGroup) vv;
                        for (int i = 0; i < vg.getChildCount(); i++) {
                            View child = vg.getChildAt(i);
                            if (child != null) {
                                zeroMarginsAndPadding(child, true);
                            }
                        }
                    }
                }
                try {
                    int ratioMode = (Integer) ctrl.getClass().getMethod("getVideoRatioMode").invoke(ctrl);
                    videoViewObj.getClass().getMethod("changeVideoRatio", int.class).invoke(videoViewObj, ratioMode);
                } catch (Throwable ignored) {}
            }

            if (curW > 0 && curH > 0) {
                sLastPipRelayoutW = curW;
                sLastPipRelayoutH = curH;
            }
        } catch (Throwable ignored) {}
    }

    private static void rollbackFailedPipEntry(final Activity act) {
        sInPipSession = false;
        sAutoPipRequestedUntilMs = 0L;
        sBlockAutoPauseUntilMs = 0L;
        sUserPausedInPip = false;
        sPipIsPlaying = true;
        sUserPipPauseAllowedUntilMs = 0L;
        sLastPipRelayoutW = 0;
        sLastPipRelayoutH = 0;
        sActivePipActivityRef = new WeakReference<>(null);
        setEngineBackgroundPlayForPip(act, false);
        try {
            Object terrace = resolveActiveTerraceForPip(act);
            if (terrace != null) {
                Class<?> cbCls = Class.forName("com.sec.terrace.TerraceJavaScriptCallback");
                terrace.getClass().getMethod("evaluateJavaScript", String.class, cbCls)
                        .invoke(terrace, "window.__sbxPipUserPaused=false;window.__sbxPipUntil=0;window.__sbxPipAutoPlayUntil=0;window.__sbxAllowPipPauseUntil=0;", null);
            }
        } catch (Throwable ignored) {}
    }

    private static boolean triggerNativePipOnActivity(final Activity act, final int vw, final int vh) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return false;
        try {
            if (Build.VERSION.SDK_INT >= 24 && act.isInPictureInPictureMode()) return true;
        } catch (Throwable ignored) {}
        dismissPillPopup();
        sInPipSession = true;
        sUserPausedInPip = false;
        sPipIsPlaying = true;
        sUserPipPauseAllowedUntilMs = 0L;
        sActivePipActivityRef = new WeakReference<>(act);
        ensurePipReceiverRegistered(act);
        sAutoPipRequestedUntilMs = System.currentTimeMillis() + 5000L;
        sBlockAutoPauseUntilMs = System.currentTimeMillis() + 3600000L;
        setEngineBackgroundPlayForPip(act, true);
        injectPipKeepPlayingJs(act, true);
        if (Build.VERSION.SDK_INT >= 26) {
            boolean entered = false;
            try {
                entered = act.enterPictureInPictureMode(buildPipParams(act, vw, vh, true, true));
                android.util.Log.i("SBrowserXPip", "enterPictureInPictureMode direct=" + entered);
            } catch (Throwable t) {
                android.util.Log.w("SBrowserXPip", "enterPictureInPictureMode err", t);
            }
            if (!entered) {
                rollbackFailedPipEntry(act);
                return false;
            }
            sMainHandler.postDelayed(() -> ensurePlayingInPip(act), 180L);
            sMainHandler.postDelayed(() -> ensurePlayingInPip(act), 600L);
            return true;
        }
        rollbackFailedPipEntry(act);
        return false;
    }

    private static WeakReference<android.widget.PopupWindow> sPillPopupRef = new WeakReference<>(null);
    private static WeakReference<LinearLayout> sCustomPillViewRef = new WeakReference<>(null);
    private static WeakReference<Object> sPillOwnerRef = new WeakReference<>(null);
    private static WeakReference<ViewGroup> sStockVaViewRef = new WeakReference<>(null);
    private static int sLastPopupX = Integer.MIN_VALUE;
    private static int sLastPopupY = Integer.MIN_VALUE;
    private static int sLastPopupW = 0;
    private static int sLastPopupH = 0;
    private static boolean sLastPillNight = false;
    private static boolean sHasUserPillPos = false;
    private static int sUserPillX = 0;
    private static int sUserPillY = 0;
    private static int sUserPillScreenW = 0;
    private static android.graphics.Rect sLastValidVideoRect = null;
    private static boolean sPillUpdatePending = false;
    private static Runnable sPillUpdateRunnable = null;
    private static final int[] PILL_TIMEOUT_OPTIONS = {1, 3, 5, 8, 10, 0};
    private static volatile int sCachedPillTimeoutSec = -1;
    private static volatile boolean sPillAutoHiddenForCurrentShow = false;
    private static volatile boolean sResetAutoHideOnNextShow = false;
    private static final Runnable sPillAutoHideRunnable = new Runnable() {
        @Override
        public void run() {
            sPillAutoHiddenForCurrentShow = true;
            dismissPillPopupInternal(false);
        }
    };
    private static final Runnable sPillDismissRunnable = new Runnable() {
        @Override
        public void run() {
            dismissPillPopup();
        }
    };
    private static final int TAG_PILL_ATTACH_LISTENER = 0x7F0B9912;

    public static int getPillTimeoutSec(Context ctx) {
        int cached = sCachedPillTimeoutSec;
        if (cached == 1 || cached == 3 || cached == 5 || cached == 8 || cached == 10 || cached == 0) {
            return cached;
        }
        Context c = (ctx != null) ? ctx : SBrowserXPrefs.getAppContext();
        int sec = (c != null) ? SBrowserXPrefs.getVaPillTimeoutSec(c) : 3;
        if (sec != 1 && sec != 3 && sec != 5 && sec != 8 && sec != 10 && sec != 0) sec = 3;
        sCachedPillTimeoutSec = sec;
        return sec;
    }

    public static void showPillTimeoutDialog(final Context ctx, final Runnable onChanged) {
        if (ctx == null) return;
        try {
            int current = getPillTimeoutSec(ctx);
            int checkedIdx = 1;
            CharSequence[] labels = new CharSequence[PILL_TIMEOUT_OPTIONS.length];
            for (int i = 0; i < PILL_TIMEOUT_OPTIONS.length; i++) {
                labels[i] = SBrowserXVideoLocales.getPillTimeoutSummary(PILL_TIMEOUT_OPTIONS[i]);
                if (PILL_TIMEOUT_OPTIONS[i] == current) checkedIdx = i;
            }
            AlertDialog.Builder b = new AlertDialog.Builder(ctx);
            b.setTitle(SBrowserXVideoLocales.getPillTimeoutTitle());
            b.setSingleChoiceItems(labels, checkedIdx, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (which >= 0 && which < PILL_TIMEOUT_OPTIONS.length) {
                        sCachedPillTimeoutSec = PILL_TIMEOUT_OPTIONS[which];
                        SBrowserXPrefs.setVaPillTimeoutSec(ctx, PILL_TIMEOUT_OPTIONS[which]);
                        if (onChanged != null) onChanged.run();
                    }
                    dialog.dismiss();
                }
            });
            b.setNegativeButton(SBrowserXVideoLocales.get(SBrowserXVideoLocales.BTN_CANCEL), null);
            b.show();
        } catch (Throwable ignored) {}
    }

    private static void scheduleCustomPillAutoHide(Context ctx) {
        sMainHandler.removeCallbacks(sPillAutoHideRunnable);
        int sec = getPillTimeoutSec(ctx);
        if (sec > 0) {
            sMainHandler.postDelayed(sPillAutoHideRunnable, sec * 1000L);
        }
    }

    private static boolean isVideoAssistantPrefEnabled() {
        try {
            Class<?> maUtilsCls = Class.forName("com.sec.android.app.sbrowser.media.assistant.common.MAUtils");
            Object res = maUtilsCls.getMethod("isVideoAssistantEnabled").invoke(null);
            if (res instanceof Boolean) return (Boolean) res;
        } catch (Throwable ignored) {}
        return true;
    }

    public static void scheduleDismissPillPopup() {
        sMainHandler.removeCallbacks(sPillDismissRunnable);
        sMainHandler.postDelayed(sPillDismissRunnable, 350L);
    }

    public static void dismissPillPopup() {
        dismissPillPopupInternal(true);
    }

    private static void dismissPillPopupInternal(boolean resetAutoHiddenState) {
        sMainHandler.removeCallbacks(sPillDismissRunnable);
        sMainHandler.removeCallbacks(sPillAutoHideRunnable);
        if (sPillUpdateRunnable != null) {
            sMainHandler.removeCallbacks(sPillUpdateRunnable);
        }
        sPillUpdatePending = false;
        if (resetAutoHiddenState) {
            sPillAutoHiddenForCurrentShow = false;
            sResetAutoHideOnNextShow = false;
        }
        try {
            android.widget.PopupWindow p = sPillPopupRef.get();
            if (p != null && p.isShowing()) {
                p.dismiss();
            }
        } catch (Throwable ignored) {}
        sLastPopupX = Integer.MIN_VALUE;
        sLastPopupY = Integer.MIN_VALUE;
        sLastPopupW = 0;
        sLastPopupH = 0;
    }

    public static void onHideVAViewCalled(final Object maButtonView) {
        scheduleDismissPillPopup();
    }

    public static void styleMediaAssistantPillWithRect(Object maButtonView, android.graphics.Rect videoRect) {
        if (videoRect != null && videoRect.height() > 0 && videoRect.bottom > 0) {
            sLastValidVideoRect = new android.graphics.Rect(videoRect);
        }
        sPillAutoHiddenForCurrentShow = false;
        sResetAutoHideOnNextShow = true;
        styleMediaAssistantPill(maButtonView);
    }

    public static void styleMediaAssistantPill(Object maButtonView) {
        if (maButtonView == null) return;
        try {
            if (sPillAutoHiddenForCurrentShow) {
                return;
            }
            if (!isVideoAssistantPrefEnabled() || sInPipSession) {
                dismissPillPopup();
                return;
            }
            Object actObj = getFieldRecursive(maButtonView, "mActivity");
            if (!(actObj instanceof Activity)) return;
            final Activity act = (Activity) actObj;
            if (act.isFinishing() || act.isDestroyed()) {
                dismissPillPopup();
                return;
            }
            if (Build.VERSION.SDK_INT >= 24 && act.isInPictureInPictureMode()) {
                dismissPillPopup();
                return;
            }

            // Silence stock MAButtonView visually (we render our own standalone blurred pill)
            Object vaObj = getFieldRecursive(maButtonView, "mVAView");
            if (vaObj instanceof ViewGroup) {
                sStockVaViewRef = new WeakReference<>((ViewGroup) vaObj);
            }
            Object btnMain = getFieldRecursive(maButtonView, "mButtonMainView");
            if (btnMain instanceof View) {
                ((View) btnMain).setAlpha(0f);
                ((View) btnMain).setClickable(false);
                ((View) btnMain).setVisibility(View.INVISIBLE);
            }
            Object mainLayoutObj = getFieldRecursive(maButtonView, "mMainLayout");
            if (mainLayoutObj instanceof View) {
                View ml = (View) mainLayoutObj;
                ml.setAlpha(0f);
                ml.setClickable(false);
                if (!Boolean.TRUE.equals(ml.getTag(TAG_PILL_ATTACH_LISTENER))) {
                    ml.setTag(TAG_PILL_ATTACH_LISTENER, Boolean.TRUE);
                    ml.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                        @Override
                        public void onViewAttachedToWindow(View v) {}

                        @Override
                        public void onViewDetachedFromWindow(View v) {
                            dismissPillPopup();
                        }
                    });
                }
            }

            final float d = act.getResources().getDisplayMetrics().density;
            sMainHandler.removeCallbacks(sPillDismissRunnable);
            sPillOwnerRef = new WeakReference<>(maButtonView);
            if (sPillUpdateRunnable != null) {
                sMainHandler.removeCallbacks(sPillUpdateRunnable);
            }
            android.widget.PopupWindow curPopup = sPillPopupRef.get();
            long delayMs = (curPopup != null && curPopup.isShowing()) ? 40L : 95L;
            sPillUpdateRunnable = () -> {
                sPillUpdatePending = false;
                showOrUpdateCustomPillPopup(maButtonView, act, d, 0);
            };
            sPillUpdatePending = true;
            sMainHandler.postDelayed(sPillUpdateRunnable, delayMs);
        } catch (Throwable t) {
            android.util.Log.w("SBrowserXPill", "styleMediaAssistantPill error", t);
        }
    }

    private static void clickStockPillChild(int index) {
        try {
            ViewGroup stockVa = sStockVaViewRef.get();
            if (stockVa != null && index >= 0 && index < stockVa.getChildCount()) {
                View ch = stockVa.getChildAt(index);
                if (ch != null) {
                    ch.performClick();
                }
            }
        } catch (Throwable ignored) {}
    }

    private static final class DraggablePillLayout extends LinearLayout {
        private final int mTouchSlop;
        private float mDownRawX;
        private float mDownRawY;
        private int mStartPopupX;
        private int mStartPopupY;
        private boolean mDragging;

        DraggablePillLayout(Context context) {
            super(context);
            mTouchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                mDownRawX = ev.getRawX();
                mDownRawY = ev.getRawY();
                mStartPopupX = sLastPopupX;
                mStartPopupY = sLastPopupY;
                mDragging = false;
                sMainHandler.removeCallbacks(sPillAutoHideRunnable);
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (Math.hypot(ev.getRawX() - mDownRawX, ev.getRawY() - mDownRawY) > mTouchSlop) {
                    mDragging = true;
                    return true;
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (!mDragging) {
                    scheduleCustomPillAutoHide(getContext());
                }
                mDragging = false;
            }
            return super.onInterceptTouchEvent(ev);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                mDownRawX = ev.getRawX();
                mDownRawY = ev.getRawY();
                mStartPopupX = sLastPopupX;
                mStartPopupY = sLastPopupY;
                sMainHandler.removeCallbacks(sPillAutoHideRunnable);
                return true;
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (!mDragging && Math.hypot(ev.getRawX() - mDownRawX, ev.getRawY() - mDownRawY) > mTouchSlop) {
                    mDragging = true;
                }
                if (mDragging) {
                    android.widget.PopupWindow popup = sPillPopupRef.get();
                    Context ctx = getContext();
                    if (popup != null && popup.isShowing() && ctx instanceof Activity) {
                        Activity act = (Activity) ctx;
                        View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
                        if (decor != null) {
                            android.graphics.Rect visFrame = new android.graphics.Rect();
                            decor.getWindowVisibleDisplayFrame(visFrame);
                            float d = act.getResources().getDisplayMetrics().density;
                            int marginSide = Math.round(8f * d);
                            int minX = visFrame.left + marginSide;
                            int maxX = Math.max(minX, visFrame.right - marginSide - getWidth());
                            int minY = visFrame.top + marginSide;
                            int maxY = Math.max(minY, visFrame.bottom - marginSide - getHeight());
                            int newX = Math.max(minX, Math.min(maxX, mStartPopupX + Math.round(ev.getRawX() - mDownRawX)));
                            int newY = Math.max(minY, Math.min(maxY, mStartPopupY + Math.round(ev.getRawY() - mDownRawY)));
                            popup.update(newX, newY, getWidth(), getHeight());
                            sLastPopupX = newX;
                            sLastPopupY = newY;
                            sUserPillX = newX;
                            sUserPillY = newY;
                            sUserPillScreenW = visFrame.width();
                            sHasUserPillPos = true;
                        }
                    }
                }
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                mDragging = false;
                scheduleCustomPillAutoHide(getContext());
                return true;
            }
            return super.onTouchEvent(ev);
        }
    }

    private static LinearLayout buildCustomPillView(final Activity act, final boolean night, final float d) {
        LinearLayout pill = new DraggablePillLayout(act);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        int padH = Math.round(8f * d);
        int padV = Math.round(7f * d);
        pill.setPadding(padH, padV, padH, padV);
        pill.setClipToPadding(false);

        boolean isRu = "ru".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage());

        View btnFs = createOneUiPillButton(act, null, night, d, buildOneUiFullscreenIcon(d),
                isRu ? "Полный экран" : "Full screen");
        btnFs.setOnClickListener(v -> {
            try {
                sForcePortraitNextFullscreen = false;
                sForceLandscapeNextFullscreen = true;
                Object mgr = sActiveMAManagerRef.get();
                Object mediaInfo = getMediaInfoFromController(mgr);
                if (mediaInfo != null) {
                    mediaInfo.getClass().getMethod("requestFullscreen").invoke(mediaInfo);
                } else {
                    clickStockPillChild(0);
                }
            } catch (Throwable t) {
                sForcePortraitNextFullscreen = false;
                sForceLandscapeNextFullscreen = true;
                clickStockPillChild(0);
            }
        });
        pill.addView(btnFs);

        final View btnFf = createOneUiPillButton(act, null, night, d, buildOneUiFastForwardIcon(d),
                isRu ? "Перемотка вперёд" : "Fast forward");
        final boolean[] ffHoldTriggered = {false};
        final Runnable ffHoldRunnable = () -> {
            ffHoldTriggered[0] = true;
            sMainHandler.removeCallbacks(sPillAutoHideRunnable);
            btnFf.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            btnFf.animate().scaleX(1.12f).scaleY(1.12f).setDuration(90L).start();
            double boost = SBrowserXPrefs.getVaLongPressSpeedRate(act);
            if (boost < 1.5) boost = 2.0;
            String js = "(function(){try{" + JS_FIND_ACTIVE_VIDEO
                    + "if(v){if(!window.__sbxPillSavedRate)window.__sbxPillSavedRate=v.playbackRate||1.0;"
                    + "v.playbackRate=" + boost + ";}"
                    + "}catch(e){}})();";
            evalInlineVideoJs(act, js);
        };
        btnFf.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                ffHoldTriggered[0] = false;
                sMainHandler.removeCallbacks(ffHoldRunnable);
                sMainHandler.postDelayed(ffHoldRunnable, 350L);
                return false;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                sMainHandler.removeCallbacks(ffHoldRunnable);
                if (ffHoldTriggered[0]) {
                    ffHoldTriggered[0] = false;
                    v.animate().scaleX(1f).scaleY(1f).setDuration(90L).start();
                    evalInlineVideoJs(act, "(function(){try{" + JS_FIND_ACTIVE_VIDEO
                            + "if(v&&window.__sbxPillSavedRate){v.playbackRate=window.__sbxPillSavedRate;window.__sbxPillSavedRate=0;}"
                            + "}catch(e){}})();");
                    scheduleCustomPillAutoHide(act);
                    return true;
                }
            }
            return false;
        });
        btnFf.setOnClickListener(v -> {
            int stepSec = getDoubleTapSeekSec(act);
            String js = "(function(){try{" + JS_FIND_ACTIVE_VIDEO
                    + "if(v){var t=v.currentTime+" + stepSec + ";"
                    + "if(isFinite(v.duration)&&t>v.duration)t=v.duration;"
                    + "v.currentTime=t;}"
                    + "}catch(e){}})();";
            evalInlineVideoJs(act, js);
            scheduleCustomPillAutoHide(act);
        });
        pill.addView(btnFf);

        View btnMute = createOneUiPillButton(act, null, night, d, buildOneUiMuteIcon(d, sPillMuted),
                SBrowserXVideoLocales.getMuteLabel());
        btnMute.setTag("sbx_pill_mute");
        btnMute.setOnClickListener(v -> {
            sPillMuted = !sPillMuted;
            if (v instanceof android.widget.ImageButton) {
                ((android.widget.ImageButton) v).setImageBitmap(buildOneUiMuteIcon(d, sPillMuted));
            }
            String js = "(function(){try{" + JS_FIND_ACTIVE_VIDEO
                    + "if(v){v.muted=" + (sPillMuted ? "true" : "false")
                    + ";if(!v.muted&&v.volume===0)v.volume=1;}}catch(e){}})();";
            evalInlineVideoJs(act, js);
            try {
                Object mgr = sActiveMAManagerRef.get();
                Object mediaInfo = getMediaInfoFromController(mgr);
                if (mediaInfo != null) {
                    mediaInfo.getClass().getMethod("setMuted", boolean.class).invoke(mediaInfo, sPillMuted);
                }
            } catch (Throwable ignored) {}
            scheduleCustomPillAutoHide(act);
        });
        pill.addView(btnMute);

        View btnDl = createOneUiPillButton(act, null, night, d, buildOneUiDownloadIcon(d),
                isRu ? "Скачать видео" : "Download video");
        btnDl.setTag("sbx_pill_dl");
        btnDl.setOnClickListener(v -> {
            try {
                Object mgr = sActiveMAManagerRef.get();
                if (mgr != null) {
                    handleDownloadVideo(act, mgr);
                }
            } catch (Throwable ignored) {}
        });
        pill.addView(btnDl);

        View btnPort = createOneUiPillButton(act, null, night, d, buildOneUiPortraitFullscreenIcon(d, Color.WHITE),
                isRu ? "Вертикальный полный экран" : "Portrait fullscreen");
        btnPort.setOnClickListener(v -> {
            try {
                sForceLandscapeNextFullscreen = false;
                sForcePortraitNextFullscreen = true;
                Object mgr = sActiveMAManagerRef.get();
                Object mediaInfo = getMediaInfoFromController(mgr);
                if (mediaInfo != null) {
                    mediaInfo.getClass().getMethod("requestFullscreen").invoke(mediaInfo);
                }
            } catch (Throwable ignored) {}
        });
        pill.addView(btnPort);

        View btnPip = createOneUiPillButton(act, null, night, d, buildOneUiPipIcon(d),
                isRu ? "Картинка в картинке" : "Picture-in-Picture");
        btnPip.setTag("sbx_pill_pip");
        btnPip.setOnClickListener(v -> {
            if (!isCurrentMediaPipSupportedInPill()) return;
            try {
                Object mgr = sActiveMAManagerRef.get();
                if (isExperimentalPipEnabled() && mgr != null && tryStartPopupUnblocked(mgr)) {
                    return;
                }
            } catch (Throwable ignored) {}
            clickStockPillChild(2);
        });
        pill.addView(btnPip);
        updatePillPipButtonState(pill, night);

        return pill;
    }

    private static boolean isCurrentMediaPipSupportedInPill() {
        if (isExperimentalPipEnabled()) return true;
        try {
            Object mgr = sActiveMAManagerRef.get();
            Object mediaObj = getFieldRecursive(mgr, "mMediaInfo");
            if (mediaObj == null) return false;
            boolean isMse = false;
            try {
                isMse = Boolean.TRUE.equals(mediaObj.getClass().getMethod("isMSE").invoke(mediaObj));
            } catch (Throwable ignored) {}
            String videoUrl = safeStr(mediaObj, "getVideoUrl");
            String pageUrl = safeStr(mediaObj, "getPageUrl");
            boolean isYoutube = pageUrl.contains("youtube.com") || pageUrl.contains("youtu.be");
            if (isMse || isYoutube || videoUrl.isEmpty() || videoUrl.startsWith("blob:") || videoUrl.contains(".m3u8")) {
                return false;
            }
            return true;
        } catch (Throwable ignored) {}
        return false;
    }

    private static void updatePillPipButtonState(LinearLayout pillView, boolean night) {
        if (pillView == null) return;
        try {
            View btnPip = pillView.findViewWithTag("sbx_pill_pip");
            if (btnPip == null) return;
            boolean active = isCurrentMediaPipSupportedInPill();
            btnPip.setEnabled(active);
            btnPip.setClickable(active);
            btnPip.setAlpha(active ? 1.0f : 0.55f);
            if (btnPip.getBackground() instanceof GradientDrawable) {
                ((GradientDrawable) btnPip.getBackground()).setColor(
                        active ? 0xFF0381FE : (night ? 0xFF55555C : 0xFF8E8E93)
                );
            }
        } catch (Throwable ignored) {}
    }

    private static void showOrUpdateCustomPillPopup(final Object maButtonView, final Activity act, final float d, final int attempt) {
        try {
            if (!isVideoAssistantPrefEnabled() || sInPipSession || act.isFinishing() || act.isDestroyed()) {
                dismissPillPopup();
                return;
            }
            if (Build.VERSION.SDK_INT >= 24 && act.isInPictureInPictureMode()) {
                dismissPillPopup();
                return;
            }
            Object mainLayoutObj = getFieldRecursive(maButtonView, "mMainLayout");
            Object btnMainObj = getFieldRecursive(maButtonView, "mButtonMainView");
            View hostView = (mainLayoutObj instanceof View) ? (View) mainLayoutObj
                    : ((btnMainObj instanceof View) ? (View) btnMainObj : null);
            if (hostView != null && !hostView.isAttachedToWindow()) {
                if (attempt < 2) {
                    sMainHandler.postDelayed(() -> showOrUpdateCustomPillPopup(maButtonView, act, d, attempt + 1), 80L);
                    return;
                }
                dismissPillPopup();
                return;
            }
            View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
            if (decor == null || decor.getWindowToken() == null) {
                if (attempt < 2) {
                    sMainHandler.postDelayed(() -> showOrUpdateCustomPillPopup(maButtonView, act, d, attempt + 1), 80L);
                }
                return;
            }

            boolean night = (act.getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                    == android.content.res.Configuration.UI_MODE_NIGHT_YES;

            LinearLayout pillView = sCustomPillViewRef.get();
            android.widget.PopupWindow popup = sPillPopupRef.get();
            if (pillView == null || popup == null || pillView.getContext() != act || night != sLastPillNight) {
                dismissPillPopup();
                pillView = buildCustomPillView(act, night, d);
                popup = new android.widget.PopupWindow(
                        pillView,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        false
                );
                popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0x00000000));
                popup.setTouchable(true);
                popup.setOutsideTouchable(false);
                popup.setClippingEnabled(false);
                popup.setElevation(0f);
                sCustomPillViewRef = new WeakReference<>(pillView);
                sPillPopupRef = new WeakReference<>(popup);
                sLastPillNight = night;
            }

            updatePillPipButtonState(pillView, night);
            pillView.measure(
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            );
            int pillW = pillView.getMeasuredWidth();
            int pillH = pillView.getMeasuredHeight();
            if (pillW <= 0 || pillH <= 0) return;

            if (!popup.isShowing()) {
                SBrowserXHooks.applyPillWindowBlur(pillView, night, pillH / 2f);
            }

            android.graphics.Rect visFrame = new android.graphics.Rect();
            decor.getWindowVisibleDisplayFrame(visFrame);
            if (visFrame.width() <= 0 || visFrame.height() <= 0) return;

            int marginSide = Math.round(12f * d);
            int bottomReserve = Math.round(72f * d);
            int x = Math.max(visFrame.left + marginSide, visFrame.right - marginSide - pillW);
            int minY = visFrame.top + marginSide;
            int maxY = Math.max(minY, visFrame.bottom - bottomReserve - pillH);

            android.graphics.Rect vr = null;
            Object rectObj = getFieldRecursive(maButtonView, "mLastVideoRect");
            if (rectObj instanceof android.graphics.Rect && ((android.graphics.Rect) rectObj).height() > 0 && ((android.graphics.Rect) rectObj).bottom > 0) {
                vr = (android.graphics.Rect) rectObj;
                sLastValidVideoRect = new android.graphics.Rect(vr);
            } else if (sLastValidVideoRect != null && sLastValidVideoRect.height() > 0 && sLastValidVideoRect.bottom > 0) {
                vr = sLastValidVideoRect;
            }
            if (vr == null) return;

            int y = vr.bottom + Math.round(12f * d);
            if (y < minY) y = minY;
            if (y > maxY) y = maxY;

            if (sHasUserPillPos && visFrame.width() == sUserPillScreenW) {
                int dragMargin = Math.round(8f * d);
                int dragMaxX = Math.max(visFrame.left + dragMargin, visFrame.right - dragMargin - pillW);
                int dragMaxY = Math.max(visFrame.top + dragMargin, visFrame.bottom - dragMargin - pillH);
                x = Math.max(visFrame.left + dragMargin, Math.min(dragMaxX, sUserPillX));
                y = Math.max(visFrame.top + dragMargin, Math.min(dragMaxY, sUserPillY));
            } else if (sHasUserPillPos && visFrame.width() != sUserPillScreenW) {
                sHasUserPillPos = false;
            }

            int jitterThresh = Math.round(48f * d);
            if (popup.isShowing()) {
                if (Math.abs(x - sLastPopupX) >= jitterThresh
                        || Math.abs(y - sLastPopupY) >= jitterThresh
                        || Math.abs(pillW - sLastPopupW) >= Math.round(4f * d)
                        || Math.abs(pillH - sLastPopupH) >= Math.round(4f * d)) {
                    popup.update(x, y, pillW, pillH);
                    sLastPopupX = x;
                    sLastPopupY = y;
                    sLastPopupW = pillW;
                    sLastPopupH = pillH;
                }
                if (sResetAutoHideOnNextShow) {
                    sResetAutoHideOnNextShow = false;
                    scheduleCustomPillAutoHide(act);
                }
            } else {
                popup.setWidth(pillW);
                popup.setHeight(pillH);
                popup.showAtLocation(decor, Gravity.TOP | Gravity.START, x, y);
                sLastPopupX = x;
                sLastPopupY = y;
                sLastPopupW = pillW;
                sLastPopupH = pillH;
                sResetAutoHideOnNextShow = false;
                scheduleCustomPillAutoHide(act);
            }
        } catch (Throwable t) {
            android.util.Log.w("SBrowserXPill", "showOrUpdateCustomPillPopup error", t);
        }
    }

    private static Bitmap buildOneUiMuteIcon(float density, boolean muted) {
        int size = Math.max(48, Math.round(24f * density));
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        android.graphics.Paint p = createOneUiStrokePaint(density, Color.WHITE);
        // Speaker body
        android.graphics.Path sp = new android.graphics.Path();
        sp.moveTo(size * 0.22f, size * 0.40f);
        sp.lineTo(size * 0.36f, size * 0.40f);
        sp.lineTo(size * 0.54f, size * 0.24f);
        sp.lineTo(size * 0.54f, size * 0.76f);
        sp.lineTo(size * 0.36f, size * 0.60f);
        sp.lineTo(size * 0.22f, size * 0.60f);
        sp.close();
        c.drawPath(sp, p);
        if (muted) {
            c.drawLine(size * 0.66f, size * 0.38f, size * 0.82f, size * 0.62f, p);
            c.drawLine(size * 0.82f, size * 0.38f, size * 0.66f, size * 0.62f, p);
        } else {
            android.graphics.RectF r1 = new android.graphics.RectF(size * 0.56f, size * 0.36f, size * 0.74f, size * 0.64f);
            c.drawArc(r1, -55f, 110f, false, p);
            android.graphics.RectF r2 = new android.graphics.RectF(size * 0.62f, size * 0.26f, size * 0.86f, size * 0.74f);
            c.drawArc(r2, -55f, 110f, false, p);
        }
        return bmp;
    }

    private static Bitmap buildOneUiFullscreenIcon(float density) {
        int size = Math.max(48, Math.round(24f * density));
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        android.graphics.Paint p = createOneUiStrokePaint(density, Color.WHITE);
        float w = size;
        c.drawLine(w * 0.25f, w * 0.75f, w * 0.75f, w * 0.25f, p);
        c.drawLine(w * 0.50f, w * 0.25f, w * 0.75f, w * 0.25f, p);
        c.drawLine(w * 0.75f, w * 0.25f, w * 0.75f, w * 0.50f, p);
        c.drawLine(w * 0.25f, w * 0.50f, w * 0.25f, w * 0.75f, p);
        c.drawLine(w * 0.25f, w * 0.75f, w * 0.50f, w * 0.75f, p);
        return bmp;
    }

    private static Bitmap buildOneUiFastForwardIcon(float density) {
        int size = Math.max(48, Math.round(24f * density));
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        p.setStyle(android.graphics.Paint.Style.FILL);
        float w = size;
        android.graphics.Path path1 = new android.graphics.Path();
        path1.moveTo(w * 0.16f, w * 0.28f);
        path1.lineTo(w * 0.50f, w * 0.50f);
        path1.lineTo(w * 0.16f, w * 0.72f);
        path1.close();
        c.drawPath(path1, p);
        android.graphics.Path path2 = new android.graphics.Path();
        path2.moveTo(w * 0.50f, w * 0.28f);
        path2.lineTo(w * 0.84f, w * 0.50f);
        path2.lineTo(w * 0.50f, w * 0.72f);
        path2.close();
        c.drawPath(path2, p);
        return bmp;
    }

    private static Bitmap buildOneUiPipIcon(float density) {
        int size = Math.max(48, Math.round(24f * density));
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        android.graphics.Paint p = createOneUiStrokePaint(density, Color.WHITE);
        float w = size;
        android.graphics.RectF outer = new android.graphics.RectF(w * 0.16f, w * 0.22f, w * 0.84f, w * 0.78f);
        c.drawRoundRect(outer, w * 0.10f, w * 0.10f, p);
        android.graphics.Paint fill = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        fill.setColor(Color.WHITE);
        fill.setStyle(android.graphics.Paint.Style.FILL);
        android.graphics.RectF inner = new android.graphics.RectF(w * 0.26f, w * 0.32f, w * 0.50f, w * 0.52f);
        c.drawRoundRect(inner, w * 0.04f, w * 0.04f, fill);
        return bmp;
    }

    private static Bitmap buildOneUiPortraitFullscreenIcon(float density, int color) {
        int size = Math.max(48, Math.round(24f * density));
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        android.graphics.Paint p = createOneUiStrokePaint(density, color);
        float w = size;
        android.graphics.RectF rect = new android.graphics.RectF(w * 0.28f, w * 0.16f, w * 0.72f, w * 0.84f);
        c.drawRoundRect(rect, w * 0.08f, w * 0.08f, p);
        c.drawLine(w * 0.50f, w * 0.30f, w * 0.50f, w * 0.70f, p);
        c.drawLine(w * 0.41f, w * 0.38f, w * 0.50f, w * 0.29f, p);
        c.drawLine(w * 0.59f, w * 0.38f, w * 0.50f, w * 0.29f, p);
        c.drawLine(w * 0.41f, w * 0.62f, w * 0.50f, w * 0.71f, p);
        c.drawLine(w * 0.59f, w * 0.62f, w * 0.50f, w * 0.71f, p);
        return bmp;
    }

    private static View createOneUiPillButton(Context ctx, View sampleChild, boolean night, float d, Bitmap iconBmp, String desc) {
        int btnW = Math.round(36f * d);
        int btnH = Math.round(36f * d);
        int marginStart = Math.round(4f * d);
        int marginEnd = Math.round(4f * d);
        android.widget.ImageButton btn = new android.widget.ImageButton(ctx);
        btn.setImageBitmap(iconBmp);
        btn.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
        int pad = Math.round(6f * d);
        btn.setPadding(pad, pad, pad, pad);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0xFF0381FE);
        btn.setBackground(circle);
        btn.setContentDescription(desc);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(btnW, btnH);
        lp.gravity = Gravity.CENTER_VERTICAL;
        lp.setMarginStart(marginStart);
        lp.setMarginEnd(marginEnd);
        btn.setLayoutParams(lp);
        return btn;
    }

    private static Object getFieldRecursive(Object target, String fieldName) {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }
}
