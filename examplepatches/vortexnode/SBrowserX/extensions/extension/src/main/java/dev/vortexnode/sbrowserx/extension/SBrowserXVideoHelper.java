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

    public static boolean handleShowInternalWithMuted(Object maManager) {
        if (maManager == null) return false;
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
    public static boolean onFullscreenTouchEvent(Object gestureListener, MotionEvent event) {
        if (gestureListener == null || event == null) return false;
        try {
            Context appCtx = SBrowserXPrefs.getAppContext();
            if (appCtx != null && !SBrowserXPrefs.isVaLongPressSpeedEnabled(appCtx)) {
                return false;
            }

            Class<?> glCls = gestureListener.getClass();
            Field fCtrl = glCls.getDeclaredField("mController");
            fCtrl.setAccessible(true);
            final Object controller = fCtrl.get(gestureListener);
            if (controller == null) return false;

            Field fAct = glCls.getDeclaredField("mActivity");
            fAct.setAccessible(true);
            final Activity activity = (Activity) fAct.get(gestureListener);

            int action = event.getActionMasked();

            if (action == MotionEvent.ACTION_DOWN) {
                cancelPendingLongPress();
                if (sLongPressActive) {
                    endLongPressSpeed(controller);
                }
                if (event.getPointerCount() != 1) return false;

                if (Boolean.TRUE.equals(controller.getClass().getMethod("isLocked").invoke(controller))) return false;
                if (Boolean.TRUE.equals(controller.getClass().getMethod("isLiveTextViewVisible").invoke(controller))) return false;
                if (Boolean.TRUE.equals(controller.getClass().getMethod("isPlaybackRatePopupShowing").invoke(controller))) return false;
                if (!Boolean.TRUE.equals(controller.getClass().getMethod("isPlaying").invoke(controller))) return false;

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
                            if (Boolean.TRUE.equals(ctrl.getClass().getMethod("isLocked").invoke(ctrl))) return;
                            if (!Boolean.TRUE.equals(ctrl.getClass().getMethod("isPlaying").invoke(ctrl))) return;

                            double current = (Double) ctrl.getClass().getMethod("getPlaybackRate").invoke(ctrl);
                            if (current <= 0.0) current = 1.0;
                            sSavedPlaybackRate = current;
                            double target = (boostRate > current) ? boostRate : Math.min(4.0, current * 2.0);
                            ctrl.getClass().getMethod("setPlaybackRate", double.class).invoke(ctrl, target);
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
                GradientDrawable scrim = new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{0xB8000000, 0x58000000, 0x00000000}
                );
                ((View) layoutObj).setBackground(scrim);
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

            // 4. Download video button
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

    public static void onMainControllerViewInitialized(final Object mainController) {
        if (mainController == null) return;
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
